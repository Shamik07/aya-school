use std::fmt;
use std::io;
use std::net::{IpAddr, Ipv4Addr, Ipv6Addr, SocketAddr};
use std::sync::Arc;
use std::time::Duration;

use ureq::Agent;
use ureq::config::Config;
use ureq::http::{Response, Uri};
use ureq::tls::TlsConfig;
use ureq::unversioned::resolver::{DefaultResolver, ResolvedSocketAddrs, Resolver};
use ureq::unversioned::transport::DefaultConnector;
use ureq::{Body, Error as UreqError};

#[derive(Debug, Clone, PartialEq, Eq)]
pub enum NetError {
    InvalidUrl(String),
    BlockedSsrf(String),
    TooLarge { max_bytes: usize },
    Http(String),
}

impl fmt::Display for NetError {
    fn fmt(&self, f: &mut fmt::Formatter<'_>) -> fmt::Result {
        match self {
            Self::InvalidUrl(msg) => write!(f, "invalid URL: {msg}"),
            Self::BlockedSsrf(msg) => write!(f, "blocked SSRF target: {msg}"),
            Self::TooLarge { max_bytes } => {
                write!(f, "response body exceeded limit of {max_bytes} bytes")
            }
            Self::Http(msg) => write!(f, "HTTP error: {msg}"),
        }
    }
}

impl std::error::Error for NetError {}

#[derive(Debug, Clone, PartialEq, Eq)]
pub struct NormalizedUrl {
    pub scheme: String,
    pub host: String,
    pub port: Option<u16>,
    pub authority: String,
    pub base_url: String,
}

impl NormalizedUrl {
    pub fn with_stripped_api_suffix(&self) -> Result<Self, NetError> {
        let stripped = strip_api_suffix(&self.base_url);
        normalize_url(&stripped)
    }
}

pub fn strip_api_suffix(url: &str) -> String {
    let mut s = url.trim_end_matches('/').to_string();
    for suffix in ["/api/v1/health", "/api/v1", "/app"] {
        if let Some(prefix) = s.strip_suffix(suffix) {
            s = prefix.trim_end_matches('/').to_string();
            break;
        }
    }
    s
}

pub fn normalize_url(raw: &str) -> Result<NormalizedUrl, NetError> {
    if raw.is_empty() {
        return Err(NetError::InvalidUrl("URL must not be empty".to_string()));
    }
    if raw
        .chars()
        .any(|c| c == '\\' || c.is_ascii_whitespace() || c.is_control())
    {
        return Err(NetError::InvalidUrl(
            "URL contains whitespace, backslash, or control characters".to_string(),
        ));
    }

    let Some((scheme_raw, rest)) = raw.split_once("://") else {
        return Err(NetError::InvalidUrl(
            "URL must include http:// or https:// scheme".to_string(),
        ));
    };
    let scheme = scheme_raw.to_ascii_lowercase();
    if scheme != "http" && scheme != "https" {
        return Err(NetError::InvalidUrl(format!(
            "unsupported scheme '{scheme}' (expected http or https)"
        )));
    }

    // Strip query and fragment BEFORE extracting authority.
    let before_qf = match rest.find(['?', '#']) {
        Some(idx) => &rest[..idx],
        None => rest,
    };

    let (authority_raw, path_raw) = match before_qf.find('/') {
        Some(idx) => (&before_qf[..idx], &before_qf[idx..]),
        None => (before_qf, ""),
    };

    if authority_raw.is_empty() {
        return Err(NetError::InvalidUrl("URL missing host".to_string()));
    }
    if authority_raw.contains('@') {
        return Err(NetError::InvalidUrl(
            "URL userinfo ('@') is forbidden".to_string(),
        ));
    }

    let (host, port, authority) = parse_authority(authority_raw)?;

    if is_blocked_metadata_host(&host) {
        return Err(NetError::BlockedSsrf(format!(
            "metadata hostname '{host}' is forbidden"
        )));
    }
    if let Ok(ip) = host.parse::<IpAddr>()
        && is_blocked_ip(ip)
    {
        return Err(NetError::BlockedSsrf(format!(
            "IP address '{ip}' is in a blocked range"
        )));
    }

    let path = path_raw.trim_end_matches('/');
    let base_url = format!("{scheme}://{authority}{path}");

    Ok(NormalizedUrl {
        scheme,
        host,
        port,
        authority,
        base_url,
    })
}

fn parse_authority(authority_raw: &str) -> Result<(String, Option<u16>, String), NetError> {
    if let Some(after_open) = authority_raw.strip_prefix('[') {
        let Some((ip_part, rest)) = after_open.split_once(']') else {
            return Err(NetError::InvalidUrl(
                "unclosed '[' in IPv6 authority".to_string(),
            ));
        };
        if ip_part.is_empty() {
            return Err(NetError::InvalidUrl("empty IPv6 host".to_string()));
        }
        let ipv6: Ipv6Addr = ip_part
            .parse()
            .map_err(|_| NetError::InvalidUrl("invalid IPv6 literal in authority".to_string()))?;
        let port = if rest.is_empty() {
            None
        } else if let Some(port_str) = rest.strip_prefix(':') {
            Some(parse_port(port_str)?)
        } else {
            return Err(NetError::InvalidUrl(
                "unexpected characters after IPv6 host".to_string(),
            ));
        };
        let host = ipv6.to_string();
        let formatted = match port {
            Some(p) => format!("[{host}]:{p}"),
            None => format!("[{host}]"),
        };
        return Ok((host, port, formatted));
    }

    if authority_raw.contains('[') || authority_raw.contains(']') {
        return Err(NetError::InvalidUrl(
            "unexpected bracket in host".to_string(),
        ));
    }

    let (host_raw, port) = match authority_raw.split_once(':') {
        Some((h, p)) => {
            if h.contains(':') || p.contains(':') {
                return Err(NetError::InvalidUrl(
                    "unbracketed IPv6 or multiple colons in authority".to_string(),
                ));
            }
            (h, Some(parse_port(p)?))
        }
        None => (authority_raw, None),
    };

    if host_raw.is_empty() {
        return Err(NetError::InvalidUrl("empty host".to_string()));
    }
    if !host_raw
        .bytes()
        .all(|b| b.is_ascii_alphanumeric() || matches!(b, b'.' | b'-' | b'_'))
    {
        return Err(NetError::InvalidUrl(
            "host contains unsupported characters".to_string(),
        ));
    }

    let host = host_raw.to_ascii_lowercase();
    let formatted = match port {
        Some(p) => format!("{host}:{p}"),
        None => host.clone(),
    };
    Ok((host, port, formatted))
}

fn parse_port(raw: &str) -> Result<u16, NetError> {
    if raw.is_empty() || !raw.bytes().all(|b| b.is_ascii_digit()) {
        return Err(NetError::InvalidUrl("invalid port number".to_string()));
    }
    let port: u16 = raw
        .parse()
        .map_err(|_| NetError::InvalidUrl("port out of range".to_string()))?;
    if port == 0 {
        return Err(NetError::InvalidUrl("port 0 is not allowed".to_string()));
    }
    Ok(port)
}

/// Syntactic check for loopback hosts (zero DNS lookups).
#[allow(dead_code)]
pub fn is_loopback_host(host: &str) -> bool {
    let trimmed = host.trim();
    let unbracketed = trimmed
        .strip_prefix('[')
        .and_then(|s| s.strip_suffix(']'))
        .unwrap_or(trimmed);
    let clean = unbracketed.trim_end_matches('.');
    if clean.eq_ignore_ascii_case("localhost") {
        return true;
    }
    match clean.parse::<IpAddr>() {
        Ok(IpAddr::V4(v4)) => v4.is_loopback(),
        Ok(IpAddr::V6(v6)) => {
            v6.is_loopback() || ipv6_to_ipv4_mapped(v6).is_some_and(|v4| v4.is_loopback())
        }
        Err(_) => false,
    }
}

pub fn is_blocked_metadata_host(host: &str) -> bool {
    let clean = host.trim_end_matches('.').to_ascii_lowercase();
    matches!(
        clean.as_str(),
        "metadata.google.internal"
            | "metadata.goog"
            | "instance-data"
            | "instance-data.ec2.internal"
    )
}

pub fn is_blocked_ip(ip: IpAddr) -> bool {
    match ip {
        IpAddr::V4(v4) => is_blocked_ipv4(v4),
        IpAddr::V6(v6) => {
            if let Some(mapped) = ipv6_to_ipv4_mapped(v6) {
                return is_blocked_ipv4(mapped);
            }
            if v6.is_unspecified() {
                return true;
            }
            let segs = v6.segments();
            // fe80::/10 link-local
            if (segs[0] & 0xffc0) == 0xfe80 {
                return true;
            }
            // fd00:ec2::254 AWS IPv6 IMDS
            if v6 == Ipv6Addr::new(0xfd00, 0x0ec2, 0, 0, 0, 0, 0, 0x0254) {
                return true;
            }
            false
        }
    }
}

fn is_blocked_ipv4(v4: Ipv4Addr) -> bool {
    let octets = v4.octets();
    // 169.254.0.0/16 (link-local / cloud IMDS)
    if octets[0] == 169 && octets[1] == 254 {
        return true;
    }
    // 0.0.0.0/8 (unspecified / this network)
    if octets[0] == 0 {
        return true;
    }
    // 100.100.100.200/32 (Alibaba Cloud IMDS)
    if octets == [100, 100, 100, 200] {
        return true;
    }
    false
}

fn ipv6_to_ipv4_mapped(v6: Ipv6Addr) -> Option<Ipv4Addr> {
    let octets = v6.octets();
    if octets[..10] == [0; 10] && octets[10] == 0xff && octets[11] == 0xff {
        Some(Ipv4Addr::new(
            octets[12], octets[13], octets[14], octets[15],
        ))
    } else {
        None
    }
}

#[derive(Debug, Default)]
pub struct SsrfResolver;

impl Resolver for SsrfResolver {
    fn resolve(
        &self,
        uri: &Uri,
        config: &Config,
        timeout: ureq::unversioned::transport::NextTimeout,
    ) -> Result<ResolvedSocketAddrs, UreqError> {
        if let Some(authority) = uri.authority() {
            let host_raw = authority.host();
            let host = host_raw
                .strip_prefix('[')
                .and_then(|s| s.strip_suffix(']'))
                .unwrap_or(host_raw);
            if is_blocked_metadata_host(host) {
                return Err(UreqError::Io(io::Error::new(
                    io::ErrorKind::PermissionDenied,
                    "blocked SSRF metadata hostname",
                )));
            }
            if let Ok(ip) = host.parse::<IpAddr>()
                && is_blocked_ip(ip)
            {
                return Err(UreqError::Io(io::Error::new(
                    io::ErrorKind::PermissionDenied,
                    "blocked SSRF IP literal",
                )));
            }
        }

        let resolved = DefaultResolver::default().resolve(uri, config, timeout)?;
        validate_resolved_addrs(&resolved)?;
        Ok(resolved)
    }
}

fn validate_resolved_addrs(addrs: &[SocketAddr]) -> Result<(), UreqError> {
    for addr in addrs {
        if is_blocked_ip(addr.ip()) {
            return Err(UreqError::Io(io::Error::new(
                io::ErrorKind::PermissionDenied,
                "blocked SSRF resolved IP address",
            )));
        }
    }
    Ok(())
}

#[allow(deprecated)]
fn ring_crypto_provider() -> Arc<rustls::crypto::CryptoProvider> {
    Arc::new(rustls::crypto::ring::default_provider())
}

pub fn build_agent(timeout: Duration) -> Agent {
    let tls_config = TlsConfig::builder()
        .unversioned_rustls_crypto_provider(ring_crypto_provider())
        .build();
    let config = Config::builder()
        .tls_config(tls_config)
        .max_redirects(0)
        .http_status_as_error(false)
        .timeout_global(Some(timeout))
        .build();
    Agent::with_parts(config, DefaultConnector::default(), SsrfResolver)
}

pub fn read_bounded(response: &mut Response<Body>, max_bytes: usize) -> Result<Vec<u8>, NetError> {
    match response
        .body_mut()
        .with_config()
        .limit(max_bytes as u64)
        .read_to_vec()
    {
        Ok(bytes) => Ok(bytes),
        Err(UreqError::BodyExceedsLimit(_)) => Err(NetError::TooLarge { max_bytes }),
        Err(UreqError::Io(io_err))
            if io_err
                .get_ref()
                .and_then(|e| e.downcast_ref::<UreqError>())
                .is_some_and(|e| matches!(e, UreqError::BodyExceedsLimit(_))) =>
        {
            Err(NetError::TooLarge { max_bytes })
        }
        Err(err) => Err(NetError::Http(format_ureq_error(&err))),
    }
}

pub fn format_ureq_error(err: &UreqError) -> String {
    match err {
        UreqError::Timeout(_) => "request timed out".to_string(),
        UreqError::HostNotFound => "DNS host not found".to_string(),
        UreqError::TooManyRedirects => "HTTP redirect refused".to_string(),
        UreqError::RedirectFailed => "HTTP redirect failed".to_string(),
        UreqError::Tls(msg) => format!("TLS error: {msg}"),
        UreqError::Io(io_err) => {
            if io_err.kind() == io::ErrorKind::PermissionDenied {
                "connection blocked by SSRF policy".to_string()
            } else {
                format!("I/O error ({:?})", io_err.kind())
            }
        }
        UreqError::ConnectionFailed => "connection failed".to_string(),
        UreqError::BodyExceedsLimit(limit) => format!("body exceeded {limit} bytes"),
        other => strip_control_chars(&other.to_string(), 160),
    }
}

pub fn strip_control_chars(input: &str, max_chars: usize) -> String {
    input
        .chars()
        .filter(|c| !c.is_control() || *c == ' ')
        .take(max_chars)
        .collect()
}

#[cfg(test)]
mod tests {
    use super::*;
    use std::io::{Read as _, Write as _};
    use std::net::TcpListener;
    use std::thread;

    #[test]
    fn normalize_url_strips_query_fragment_and_trailing_slash() {
        let n = normalize_url("HTTPS://Aya.Shamik.App:8443/sub/?foo=1#bar").expect("valid");
        assert_eq!(n.scheme, "https");
        assert_eq!(n.host, "aya.shamik.app");
        assert_eq!(n.port, Some(8443));
        assert_eq!(n.base_url, "https://aya.shamik.app:8443/sub");
    }

    #[test]
    fn normalize_url_handles_ipv6_brackets_and_rejects_userinfo_and_control_chars() {
        let v6 = normalize_url("http://[::1]:8080/").expect("valid v6");
        assert_eq!(v6.host, "::1");
        assert_eq!(v6.port, Some(8080));
        assert_eq!(v6.base_url, "http://[::1]:8080");

        assert!(normalize_url("http://user:pass@127.0.0.1:8080").is_err());
        assert!(normalize_url("http://127.0.0.1/bad\nline").is_err());
        assert!(normalize_url("http://127.0.0.1\\bad").is_err());
        assert!(normalize_url("ftp://127.0.0.1").is_err());
    }

    #[test]
    fn strip_api_suffix_avoids_double_prefix() {
        assert_eq!(
            strip_api_suffix("https://aya.shamik.app/api/v1/health/"),
            "https://aya.shamik.app"
        );
        assert_eq!(
            strip_api_suffix("https://aya.shamik.app/api/v1/"),
            "https://aya.shamik.app"
        );
        assert_eq!(
            strip_api_suffix("https://aya.shamik.app/app/"),
            "https://aya.shamik.app"
        );
        assert_eq!(
            strip_api_suffix("https://aya.shamik.app/my-app"),
            "https://aya.shamik.app/my-app"
        );
    }

    #[test]
    fn loopback_host_check_is_syntactic() {
        assert!(is_loopback_host("localhost"));
        assert!(is_loopback_host("LOCALHOST."));
        assert!(is_loopback_host("127.0.0.1"));
        assert!(is_loopback_host("127.0.1.5"));
        assert!(is_loopback_host("::1"));
        assert!(is_loopback_host("[::1]"));
        assert!(is_loopback_host("::ffff:127.0.0.1"));
        assert!(!is_loopback_host("192.168.1.10"));
        assert!(!is_loopback_host("aya.shamik.app"));
    }

    #[test]
    fn ssrf_blocks_imds_unspecified_link_local_and_mapped_ipv6_while_allowing_lan_and_loopback() {
        // Blocked IPv4
        assert!(is_blocked_ip(IpAddr::V4(Ipv4Addr::new(169, 254, 169, 254))));
        assert!(is_blocked_ip(IpAddr::V4(Ipv4Addr::new(0, 0, 0, 0))));
        assert!(is_blocked_ip(IpAddr::V4(Ipv4Addr::new(0, 1, 2, 3))));
        assert!(is_blocked_ip(IpAddr::V4(Ipv4Addr::new(100, 100, 100, 200))));

        // Blocked IPv6 & IPv4-mapped IPv6
        assert!(is_blocked_ip("::".parse::<IpAddr>().expect("ip")));
        assert!(is_blocked_ip("fe80::1".parse::<IpAddr>().expect("ip")));
        assert!(is_blocked_ip(
            "fd00:ec2::254".parse::<IpAddr>().expect("ip")
        ));
        assert!(is_blocked_ip(
            "::ffff:169.254.169.254".parse::<IpAddr>().expect("ip")
        ));
        assert!(is_blocked_ip(
            "::ffff:100.100.100.200".parse::<IpAddr>().expect("ip")
        ));

        // Metadata hostnames
        assert!(is_blocked_metadata_host("metadata.google.internal"));
        assert!(is_blocked_metadata_host("METADATA.GOOG."));
        assert!(!is_blocked_metadata_host("aya.shamik.app"));

        // URL normalization rejects SSRF literals & metadata hosts immediately
        assert!(matches!(
            normalize_url("http://169.254.169.254/latest/meta-data"),
            Err(NetError::BlockedSsrf(_))
        ));
        assert!(matches!(
            normalize_url("http://0.0.0.0:8080"),
            Err(NetError::BlockedSsrf(_))
        ));
        assert!(matches!(
            normalize_url("http://100.100.100.200"),
            Err(NetError::BlockedSsrf(_))
        ));
        assert!(matches!(
            normalize_url("http://[fe80::1]:8080"),
            Err(NetError::BlockedSsrf(_))
        ));
        assert!(matches!(
            normalize_url("http://[fd00:ec2::254]"),
            Err(NetError::BlockedSsrf(_))
        ));
        assert!(matches!(
            normalize_url("http://[::]"),
            Err(NetError::BlockedSsrf(_))
        ));
        assert!(matches!(
            normalize_url("http://metadata.google.internal/computeMetadata/v1/"),
            Err(NetError::BlockedSsrf(_))
        ));

        // Loopback & normal LAN/public IPs remain allowed
        assert!(!is_blocked_ip(IpAddr::V4(Ipv4Addr::new(127, 0, 0, 1))));
        assert!(!is_blocked_ip("::1".parse::<IpAddr>().expect("ip")));
        assert!(!is_blocked_ip(IpAddr::V4(Ipv4Addr::new(192, 168, 1, 20))));
        assert!(!is_blocked_ip(IpAddr::V4(Ipv4Addr::new(10, 0, 0, 5))));
    }

    #[test]
    fn agent_does_not_follow_redirects_and_enforces_body_limit() {
        let listener = TcpListener::bind("127.0.0.1:0").expect("bind");
        let addr = listener.local_addr().expect("addr");

        let never_hit_listener = TcpListener::bind("127.0.0.1:0").expect("bind target");
        let never_hit_addr = never_hit_listener.local_addr().expect("target addr");
        never_hit_listener
            .set_nonblocking(true)
            .expect("set_nonblocking");

        let handle = thread::spawn(move || {
            for idx in 0..2 {
                if let Ok((mut stream, _)) = listener.accept() {
                    let mut buf = [0_u8; 512];
                    let _ = stream.read(&mut buf);
                    if idx == 0 {
                        let resp = format!(
                            "HTTP/1.1 302 Found\r\nLocation: http://{never_hit_addr}/evil\r\nContent-Length: 0\r\nConnection: close\r\n\r\n"
                        );
                        let _ = stream.write_all(resp.as_bytes());
                    } else {
                        let body = "0123456789abcdef";
                        let resp = format!(
                            "HTTP/1.1 200 OK\r\nContent-Length: {}\r\nConnection: close\r\n\r\n{}",
                            body.len(),
                            body
                        );
                        let _ = stream.write_all(resp.as_bytes());
                    }
                }
            }
        });

        let agent = build_agent(Duration::from_secs(2));
        let redirect_resp = agent
            .get(&format!("http://{addr}/redirect"))
            .call()
            .expect("302 returned directly without following");
        assert_eq!(redirect_resp.status().as_u16(), 302);
        assert!(
            matches!(
                never_hit_listener.accept(),
                Err(ref e) if e.kind() == io::ErrorKind::WouldBlock
            ),
            "redirect target must never be contacted"
        );

        let mut ok_resp = agent
            .get(&format!("http://{addr}/big"))
            .call()
            .expect("200 response");
        let too_big = read_bounded(&mut ok_resp, 8);
        assert!(matches!(too_big, Err(NetError::TooLarge { max_bytes: 8 })));

        // Direct agent call to metadata hostname is blocked by SsrfResolver even if normalize_url was bypassed.
        let ssrf_err = agent
            .get("http://metadata.google.internal/computeMetadata/v1/")
            .call()
            .expect_err("metadata hostname must be blocked by SsrfResolver");
        assert!(matches!(ssrf_err, UreqError::Io(_)));

        let _ = handle.join();
    }
}
