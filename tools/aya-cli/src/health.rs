use std::thread;
use std::time::{Duration, Instant, SystemTime, UNIX_EPOCH};

use serde::Deserialize;

use crate::net::{self, NetError};
use crate::report::{Check, Report};

const HEALTH_BODY_LIMIT: usize = 64 * 1024;
const INITIAL_BACKOFF_MS: u64 = 200;
const MAX_BACKOFF_MS: u64 = 4_000;

#[derive(Debug, Deserialize)]
struct HealthResponse {
    status: String,
    service: String,
    db: String,
    version: String,
}

pub fn run_health(url: &str, timeout_secs: u64, wait_secs: u64) -> Result<Report, NetError> {
    if timeout_secs == 0 {
        return Err(NetError::InvalidUrl(
            "--timeout-secs must be >= 1".to_string(),
        ));
    }

    let normalized = net::normalize_url(url)?.with_stripped_api_suffix()?;
    let base = &normalized.base_url;
    let agent = net::build_agent(Duration::from_secs(timeout_secs));

    let api_url = format!("{base}/api/v1/health");
    let app_url = format!("{base}/app/");

    let api_check = probe_api_health_with_wait(&agent, &api_url, wait_secs);
    let app_check = probe_web_app(&agent, &app_url);

    Ok(Report::new("health", vec![api_check, app_check]))
}

fn probe_api_health_with_wait(agent: &ureq::Agent, api_url: &str, wait_secs: u64) -> Check {
    let deadline = if wait_secs > 0 {
        Some(Instant::now() + Duration::from_secs(wait_secs))
    } else {
        None
    };

    let mut backoff_ms = INITIAL_BACKOFF_MS;
    let mut attempt: u32 = 0;

    loop {
        attempt += 1;
        let (check, transient) = probe_api_health_once(agent, api_url);
        if check.status != crate::report::Status::Fail || !transient {
            return check;
        }

        let Some(dl) = deadline else {
            return check;
        };
        let now = Instant::now();
        if now >= dl {
            return Check::fail(
                "api_health",
                format!(
                    "{} (timed out after {attempt} attempts over {wait_secs}s)",
                    check.detail
                ),
            );
        }

        let jitter = jitter_ms(backoff_ms, attempt);
        let sleep_dur = Duration::from_millis(backoff_ms.saturating_add(jitter)).min(dl - now);
        if !sleep_dur.is_zero() {
            thread::sleep(sleep_dur);
        }
        backoff_ms = (backoff_ms.saturating_mul(2)).min(MAX_BACKOFF_MS);
    }
}

fn probe_api_health_once(agent: &ureq::Agent, api_url: &str) -> (Check, bool) {
    let start = Instant::now();
    let mut resp = match agent.get(api_url).call() {
        Ok(r) => r,
        Err(err) => {
            let transient = matches!(
                err,
                ureq::Error::Io(_) | ureq::Error::Timeout(_) | ureq::Error::ConnectionFailed
            );
            return (
                Check::fail("api_health", net::format_ureq_error(&err))
                    .with_latency(elapsed_ms(start)),
                transient,
            );
        }
    };

    let status = resp.status().as_u16();
    let latency = elapsed_ms(start);
    let body = match net::read_bounded(&mut resp, HEALTH_BODY_LIMIT) {
        Ok(b) => b,
        Err(err) => {
            return (
                Check::fail("api_health", format!("HTTP {status}: {err}")).with_latency(latency),
                false,
            );
        }
    };

    if status != 200 {
        let transient = status == 503 || status == 502 || status == 504;
        return (
            Check::fail("api_health", format!("HTTP {status} from /api/v1/health"))
                .with_latency(latency),
            transient,
        );
    }

    let parsed: HealthResponse = match serde_json::from_slice(&body) {
        Ok(v) => v,
        Err(_) => {
            return (
                Check::fail(
                    "api_health",
                    "invalid JSON payload from /api/v1/health".to_string(),
                )
                .with_latency(latency),
                false,
            );
        }
    };

    if parsed.status != "ok"
        || parsed.db != "ok"
        || parsed.service.trim().is_empty()
        || parsed.version.trim().is_empty()
    {
        return (
            Check::fail(
                "api_health",
                "HealthResponse validation failed (expected status=ok, db=ok, non-empty service and version)",
            )
            .with_latency(latency),
            false,
        );
    }

    (
        Check::pass(
            "api_health",
            format!(
                "service={} db={} version={}",
                net::strip_control_chars(parsed.service.trim(), 64),
                parsed.db,
                net::strip_control_chars(parsed.version.trim(), 64)
            ),
        )
        .with_latency(latency),
        false,
    )
}

fn probe_web_app(agent: &ureq::Agent, app_url: &str) -> Check {
    let start = Instant::now();
    let mut resp = match agent.get(app_url).call() {
        Ok(r) => r,
        Err(err) => {
            return Check::fail("web_app", net::format_ureq_error(&err))
                .with_latency(elapsed_ms(start));
        }
    };

    let status = resp.status().as_u16();
    let latency = elapsed_ms(start);
    if let Err(err) = net::read_bounded(&mut resp, HEALTH_BODY_LIMIT) {
        return Check::fail("web_app", format!("HTTP {status}: {err}")).with_latency(latency);
    }

    match status {
        200..=299 => {
            Check::pass("web_app", format!("HTTP {status} from /app/")).with_latency(latency)
        }
        503 => Check::warn(
            "web_app",
            "HTTP 503 from /app/ (unbundled web UI in source-build mode)",
        )
        .with_latency(latency),
        _ => Check::fail("web_app", format!("HTTP {status} from /app/")).with_latency(latency),
    }
}

fn elapsed_ms(start: Instant) -> u64 {
    u64::try_from(start.elapsed().as_millis()).unwrap_or(u64::MAX)
}

fn jitter_ms(backoff_ms: u64, attempt: u32) -> u64 {
    let cap = (backoff_ms / 4).max(1);
    let nanos = SystemTime::now()
        .duration_since(UNIX_EPOCH)
        .map(|d| u64::from(d.subsec_nanos()))
        .unwrap_or(0);
    nanos.wrapping_add(u64::from(attempt).wrapping_mul(37)) % (cap + 1)
}

#[cfg(test)]
mod tests {
    use super::*;
    use crate::report::Status;
    use std::io::{Read as _, Write as _};
    use std::net::TcpListener;

    fn read_request_path(stream: &mut std::net::TcpStream) -> String {
        let mut buf = [0_u8; 1024];
        let n = stream.read(&mut buf).unwrap_or(0);
        let req = String::from_utf8_lossy(&buf[..n]);
        req.lines()
            .next()
            .and_then(|line| line.split_whitespace().nth(1))
            .unwrap_or("")
            .to_string()
    }

    #[test]
    fn health_passes_on_valid_api_and_200_app_and_strips_suffix() {
        let listener = TcpListener::bind("127.0.0.1:0").expect("bind");
        let addr = listener.local_addr().expect("addr");

        let handle = thread::spawn(move || {
            for _ in 0..2 {
                if let Ok((mut stream, _)) = listener.accept() {
                    let path = read_request_path(&mut stream);
                    let resp = if path == "/api/v1/health" {
                        let body =
                            r#"{"status":"ok","service":"aya-php","db":"ok","version":"1.0.0"}"#;
                        format!(
                            "HTTP/1.1 200 OK\r\nContent-Type: application/json\r\nContent-Length: {}\r\nConnection: close\r\n\r\n{}",
                            body.len(),
                            body
                        )
                    } else if path == "/app/" {
                        "HTTP/1.1 200 OK\r\nContent-Length: 2\r\nConnection: close\r\n\r\nok"
                            .to_string()
                    } else {
                        "HTTP/1.1 404 Not Found\r\nContent-Length: 0\r\nConnection: close\r\n\r\n"
                            .to_string()
                    };
                    let _ = stream.write_all(resp.as_bytes());
                }
            }
        });

        let report = run_health(&format!("http://{addr}/api/v1/health/"), 5, 0).expect("ok");
        assert!(report.ok);
        assert_eq!(report.checks[0].status, Status::Pass);
        assert_eq!(report.checks[1].status, Status::Pass);

        let _ = handle.join();
    }

    #[test]
    fn health_warns_on_app_503_and_still_exits_ok() {
        let listener = TcpListener::bind("127.0.0.1:0").expect("bind");
        let addr = listener.local_addr().expect("addr");

        let handle = thread::spawn(move || {
            for _ in 0..2 {
                if let Ok((mut stream, _)) = listener.accept() {
                    let path = read_request_path(&mut stream);
                    let resp = if path == "/api/v1/health" {
                        let body =
                            r#"{"status":"ok","service":"aya-php","db":"ok","version":"1.0.0"}"#;
                        format!(
                            "HTTP/1.1 200 OK\r\nContent-Length: {}\r\nConnection: close\r\n\r\n{}",
                            body.len(),
                            body
                        )
                    } else {
                        "HTTP/1.1 503 Service Unavailable\r\nContent-Length: 11\r\nConnection: close\r\n\r\nsecret-leak".to_string()
                    };
                    let _ = stream.write_all(resp.as_bytes());
                }
            }
        });

        let report = run_health(&format!("http://{addr}"), 5, 0).expect("ok");
        assert!(report.ok);
        assert_eq!(report.checks[0].status, Status::Pass);
        assert_eq!(report.checks[1].status, Status::Warn);
        assert!(!report.checks[1].detail.contains("secret-leak"));

        let _ = handle.join();
    }

    #[test]
    fn health_fails_on_bad_health_payload_without_echoing_raw_body() {
        let listener = TcpListener::bind("127.0.0.1:0").expect("bind");
        let addr = listener.local_addr().expect("addr");

        let handle = thread::spawn(move || {
            for _ in 0..2 {
                if let Ok((mut stream, _)) = listener.accept() {
                    let path = read_request_path(&mut stream);
                    let resp = if path == "/api/v1/health" {
                        let body =
                            r#"{"status":"degraded","service":"aya","db":"down","version":""}"#;
                        format!(
                            "HTTP/1.1 200 OK\r\nContent-Length: {}\r\nConnection: close\r\n\r\n{}",
                            body.len(),
                            body
                        )
                    } else {
                        "HTTP/1.1 200 OK\r\nContent-Length: 2\r\nConnection: close\r\n\r\nok"
                            .to_string()
                    };
                    let _ = stream.write_all(resp.as_bytes());
                }
            }
        });

        let report = run_health(&format!("http://{addr}"), 5, 0).expect("ok");
        assert!(!report.ok);
        assert_eq!(report.checks[0].status, Status::Fail);
        assert!(!report.checks[0].detail.contains("degraded"));

        let _ = handle.join();
    }

    #[test]
    fn health_wait_retries_transient_503_until_ok() {
        let listener = TcpListener::bind("127.0.0.1:0").expect("bind");
        let addr = listener.local_addr().expect("addr");

        let handle = thread::spawn(move || {
            for idx in 0..3 {
                if let Ok((mut stream, _)) = listener.accept() {
                    let path = read_request_path(&mut stream);
                    let resp = if path == "/api/v1/health" && idx == 0 {
                        "HTTP/1.1 503 Service Unavailable\r\nContent-Length: 0\r\nConnection: close\r\n\r\n".to_string()
                    } else if path == "/api/v1/health" {
                        let body =
                            r#"{"status":"ok","service":"aya-php","db":"ok","version":"1.0.0"}"#;
                        format!(
                            "HTTP/1.1 200 OK\r\nContent-Length: {}\r\nConnection: close\r\n\r\n{}",
                            body.len(),
                            body
                        )
                    } else {
                        "HTTP/1.1 200 OK\r\nContent-Length: 2\r\nConnection: close\r\n\r\nok"
                            .to_string()
                    };
                    let _ = stream.write_all(resp.as_bytes());
                }
            }
        });

        let report = run_health(&format!("http://{addr}"), 5, 3).expect("ok");
        assert!(report.ok);
        assert_eq!(report.checks[0].status, Status::Pass);

        let _ = handle.join();
    }

    #[test]
    fn health_rejects_ssrf_url_before_connecting() {
        let err = run_health("http://169.254.169.254/latest/meta-data", 2, 0).expect_err("blocked");
        assert!(matches!(err, NetError::BlockedSsrf(_)));
    }
}
