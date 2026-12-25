use std::collections::BTreeMap;
use std::fmt;
use std::fs;
use std::io::{BufRead, BufReader, Read, Write};
use std::path::{Path, PathBuf};
use std::process::{Command, Stdio};
use std::thread;

use crate::doctor::{self, ValidateOptions};
use crate::health;
use crate::net;
use crate::report::{Check, Report, Status};

const MAX_CAPTURED_LINES: usize = 256;
const MAX_LINE_BYTES: usize = 4096;

#[derive(Debug, Clone, PartialEq, Eq)]
pub struct OpsUsageError(pub String);

impl fmt::Display for OpsUsageError {
    fn fmt(&self, f: &mut fmt::Formatter<'_>) -> fmt::Result {
        f.write_str(&self.0)
    }
}

impl std::error::Error for OpsUsageError {}

#[derive(Debug, Clone)]
pub struct UpArgs {
    pub dir: Option<PathBuf>,
    pub ghcr: bool,
    pub external_db: bool,
    pub domain: Option<String>,
    pub with_demo: bool,
    pub allow_prod_demo: bool,
    pub wait_secs: u64,
    pub dry_run: bool,
}

pub fn resolve_deploy_dir(arg: Option<&Path>) -> Result<PathBuf, OpsUsageError> {
    if let Some(p) = arg {
        if has_deploy_markers(p) {
            return Ok(p.to_path_buf());
        }
        return Err(OpsUsageError(format!(
            "deploy directory '{}' must contain compose.yaml and setup.sh",
            p.display()
        )));
    }

    for candidate in [Path::new("deploy/self-host"), Path::new(".")] {
        if has_deploy_markers(candidate) {
            return Ok(candidate.to_path_buf());
        }
    }

    Err(OpsUsageError(
        "could not locate deploy/self-host (compose.yaml + setup.sh); pass --dir <path>"
            .to_string(),
    ))
}

fn has_deploy_markers(dir: &Path) -> bool {
    dir.join("compose.yaml").is_file() && dir.join("setup.sh").is_file()
}

pub fn validate_domain(host: &str) -> Result<(), OpsUsageError> {
    if host.is_empty() {
        return Err(OpsUsageError("domain cannot be empty".to_string()));
    }
    if host.contains("://") || host.contains('/') || host.chars().any(char::is_whitespace) {
        return Err(OpsUsageError(format!(
            "domain '{host}' must be a bare RFC-1123 hostname or :port (no scheme, path, or spaces)"
        )));
    }
    if let Some(port_str) = host.strip_prefix(':') {
        let port: u16 = port_str
            .parse()
            .map_err(|_| OpsUsageError(format!("invalid port in domain '{host}'")))?;
        if port == 0 {
            return Err(OpsUsageError(format!("invalid port 0 in domain '{host}'")));
        }
        return Ok(());
    }
    if host.len() > 253 {
        return Err(OpsUsageError(format!(
            "domain '{host}' exceeds 253 characters"
        )));
    }
    for label in host.split('.') {
        if label.is_empty() || label.len() > 63 {
            return Err(OpsUsageError(format!(
                "domain '{host}' has invalid label length"
            )));
        }
        let bytes = label.as_bytes();
        if !bytes[0].is_ascii_alphanumeric() || !bytes[bytes.len() - 1].is_ascii_alphanumeric() {
            return Err(OpsUsageError(format!(
                "domain '{host}' labels must start and end with alphanumeric characters"
            )));
        }
        if !bytes
            .iter()
            .all(|b| b.is_ascii_alphanumeric() || *b == b'-')
        {
            return Err(OpsUsageError(format!(
                "domain '{host}' contains invalid hostname characters"
            )));
        }
    }
    Ok(())
}

pub fn run_up(args: &UpArgs) -> Result<Report, OpsUsageError> {
    let deploy_dir = resolve_deploy_dir(args.dir.as_deref())?;
    if let Some(ref domain) = args.domain {
        validate_domain(domain)?;
    }

    let env_path = deploy_dir.join(".env");
    if args.external_db && !env_path.exists() {
        return Err(OpsUsageError(format!(
            "--external-db requires an existing {} (copy .env.example to .env, chmod 600 .env, and set AYA_DB_* + AYA_AUTH_SECRET)",
            env_path.display()
        )));
    }

    let existing_env =
        if env_path.exists() {
            Some(doctor::parse_env(&env_path).map_err(|e| {
                OpsUsageError(format!("failed to parse {}: {e}", env_path.display()))
            })?)
        } else {
            None
        };

    // Evaluate effective AYA_ENV and AYA_SEED_DEMO before any setup.sh invocation.
    let env_aya_env = std::env::var("AYA_ENV")
        .ok()
        .map(|s| s.trim().to_string())
        .filter(|s| !s.is_empty());
    let file_aya_env = existing_env
        .as_ref()
        .and_then(|m| m.get("AYA_ENV"))
        .map(|s| s.trim().to_string())
        .filter(|s| !s.is_empty());
    let effective_env = env_aya_env
        .or(file_aya_env)
        .unwrap_or_else(|| "production".to_string());

    let file_seed_demo = existing_env
        .as_ref()
        .and_then(|m| m.get("AYA_SEED_DEMO"))
        .is_some_and(|v| v.trim().eq_ignore_ascii_case("true"));
    let effective_seed_demo = args.with_demo || file_seed_demo;

    if effective_seed_demo
        && effective_env.eq_ignore_ascii_case("production")
        && !args.allow_prod_demo
    {
        return Err(OpsUsageError(
            "refusing --with-demo / AYA_SEED_DEMO=true under AYA_ENV=production; use AYA_ENV=staging or pass --allow-prod-demo".to_string(),
        ));
    }

    let mut checks = Vec::new();
    if !args.dry_run {
        let docker_check = doctor::check_docker_compose();
        let docker_failed = docker_check.status == Status::Fail;
        checks.push(docker_check);
        if docker_failed {
            return Ok(Report::new("up", checks));
        }
    }

    if let Some(ref env_map) = existing_env {
        let mut val_map = env_map.clone();
        // Honor caller's AYA_ENV override in validate_env_with_options
        val_map.insert("AYA_ENV".to_string(), effective_env.clone());
        let env_checks = doctor::validate_env_with_options(
            &val_map,
            ValidateOptions {
                external_db: args.external_db,
                allow_generated_secret_placeholders: !args.external_db,
                with_demo_flag: args.with_demo,
                allow_prod_demo: args.allow_prod_demo,
            },
        );
        let has_fail = env_checks.iter().any(|c| c.status == Status::Fail);
        checks.extend(env_checks);
        if has_fail {
            return Ok(Report::new("up", checks));
        }
    } else {
        checks.push(Check::pass(
            "env_preflight",
            format!(
                "{} does not exist yet (setup.sh will create it atomically)",
                env_path.display()
            ),
        ));
    }

    let setup_args = build_setup_args(args);
    let planned_health_url =
        compute_target_health_base(args.domain.as_deref(), existing_env.as_ref());

    if args.dry_run {
        checks.push(Check::pass(
            "dry_run",
            format!(
                "planned: bash {} {} (target health: {}/api/v1/health)",
                deploy_dir.join("setup.sh").display(),
                if setup_args.is_empty() {
                    "<default>".to_string()
                } else {
                    setup_args.join(" ")
                },
                planned_health_url
            ),
        ));
        return Ok(Report::new("up", checks));
    }

    let setup_script = deploy_dir.join("setup.sh");
    let mut cmd = Command::new("bash");
    cmd.arg(&setup_script)
        .args(&setup_args)
        .env_remove("AYA_ALLOW_DEMO_RESET")
        .current_dir(&deploy_dir);

    let outcome = run_command_captured(cmd, "setup");
    let setup_ok = outcome.success;
    checks.push(Check {
        name: "setup".to_string(),
        status: if setup_ok { Status::Pass } else { Status::Fail },
        detail: outcome.summary,
        latency_ms: None,
    });

    if !setup_ok {
        return Ok(Report::new("up", checks));
    }

    // Re-read .env written by setup.sh (single .env writer invariant) to get final AYA_DOMAIN.
    let updated_env = doctor::parse_env(&env_path).ok();
    let final_base_url = compute_target_health_base(args.domain.as_deref(), updated_env.as_ref());
    let is_https_real_domain = final_base_url.starts_with("https://");

    match health::run_health(&final_base_url, 10, args.wait_secs) {
        Ok(h_report) => {
            for mut hc in h_report.checks {
                if hc.status == Status::Fail
                    && is_pending_tls_or_dns(&hc.detail, is_https_real_domain)
                {
                    hc.status = Status::Warn;
                    hc.detail = format!("{} (pending DNS/TLS propagation)", hc.detail);
                }
                checks.push(hc);
            }
        }
        Err(err) => {
            checks.push(Check::fail(
                "health",
                format!("failed to probe {final_base_url}: {err}"),
            ));
        }
    }

    Ok(Report::new("up", checks))
}

fn build_setup_args(args: &UpArgs) -> Vec<String> {
    let mut out = Vec::new();
    if args.ghcr {
        out.push("--ghcr".to_string());
    }
    if args.external_db {
        out.push("--external-db".to_string());
    }
    if let Some(ref domain) = args.domain {
        out.push("--domain".to_string());
        out.push(domain.clone());
    }
    if args.with_demo {
        out.push("--with-demo".to_string());
    }
    if args.allow_prod_demo {
        out.push("--allow-prod-demo".to_string());
    }
    out
}

fn compute_target_health_base(
    domain_override: Option<&str>,
    env: Option<&BTreeMap<String, String>>,
) -> String {
    let domain = domain_override
        .map(str::trim)
        .filter(|s| !s.is_empty())
        .or_else(|| {
            env.and_then(|m| m.get("AYA_DOMAIN"))
                .map(String::as_str)
                .map(str::trim)
                .filter(|s| !s.is_empty())
        })
        .unwrap_or(":80");

    if let Some(port) = domain.strip_prefix(':') {
        if port == "80" {
            let http_port = env
                .and_then(|m| m.get("AYA_HTTP_PORT"))
                .map(String::as_str)
                .map(str::trim)
                .filter(|s| !s.is_empty())
                .unwrap_or("80");
            if http_port == "80" {
                "http://127.0.0.1".to_string()
            } else {
                format!("http://127.0.0.1:{http_port}")
            }
        } else {
            format!("http://127.0.0.1:{port}")
        }
    } else if net::is_loopback_host(domain) {
        format!("http://{domain}")
    } else {
        format!("https://{domain}")
    }
}

fn is_pending_tls_or_dns(detail: &str, is_https_real_domain: bool) -> bool {
    let d = detail.to_ascii_lowercase();
    if d.contains("tls error") {
        return true;
    }
    is_https_real_domain
        && (d.contains("dns host not found")
            || d.contains("connection failed")
            || d.contains("timed out"))
}

pub fn run_migrate(
    dir: Option<&Path>,
    dry_run: bool,
    external_db: bool,
) -> Result<Report, OpsUsageError> {
    let deploy_dir = resolve_deploy_dir(dir)?;
    let script = deploy_dir.join("migrate.sh");
    if !script.is_file() {
        return Err(OpsUsageError(format!("{} not found", script.display())));
    }

    let mut cmd = Command::new("bash");
    cmd.arg(&script)
        .env_remove("AYA_ALLOW_DEMO_RESET")
        .current_dir(&deploy_dir);
    if dry_run {
        cmd.arg("--dry-run");
    }
    if external_db {
        cmd.arg("--external-db");
    }

    let outcome = run_command_captured(cmd, "migrate");
    let check = if outcome.success {
        Check::pass("migrate", outcome.summary)
    } else {
        Check::fail("migrate", outcome.summary)
    };
    Ok(Report::new("migrate", vec![check]))
}

pub fn run_export(dir: Option<&Path>) -> Result<Report, OpsUsageError> {
    let deploy_dir = resolve_deploy_dir(dir)?;
    let script = deploy_dir.join("export-school.sh");
    if !script.is_file() {
        return Err(OpsUsageError(format!("{} not found", script.display())));
    }

    let mut cmd = Command::new("bash");
    cmd.arg(&script)
        .env_remove("AYA_ALLOW_DEMO_RESET")
        .current_dir(&deploy_dir);

    let outcome = run_command_captured(cmd, "export");
    let check = if outcome.success {
        Check::pass("export", outcome.summary)
    } else {
        Check::fail("export", outcome.summary)
    };
    Ok(Report::new("export", vec![check]))
}

pub fn run_restore(dir: Option<&Path>, archive: &Path, yes: bool) -> Result<Report, OpsUsageError> {
    let deploy_dir = resolve_deploy_dir(dir)?;
    if !yes {
        return Err(OpsUsageError(
            "restore overwrites database and DMS files; re-run with --yes to confirm".to_string(),
        ));
    }
    let canonical_archive = fs::canonicalize(archive).map_err(|e| {
        OpsUsageError(format!(
            "archive '{}' not accessible: {e}",
            archive.display()
        ))
    })?;
    if !canonical_archive.is_file() {
        return Err(OpsUsageError(format!(
            "archive '{}' is not a regular file",
            canonical_archive.display()
        )));
    }

    let script = deploy_dir.join("restore-school.sh");
    if !script.is_file() {
        return Err(OpsUsageError(format!("{} not found", script.display())));
    }

    let mut cmd = Command::new("bash");
    cmd.arg(&script)
        .arg(&canonical_archive)
        .arg("--yes")
        .env_remove("AYA_ALLOW_DEMO_RESET")
        .current_dir(&deploy_dir);

    let outcome = run_command_captured(cmd, "restore");
    let check = if outcome.success {
        Check::pass("restore", outcome.summary)
    } else {
        Check::fail("restore", outcome.summary)
    };
    Ok(Report::new("restore", vec![check]))
}

pub fn prepare_reset_demo_command(deploy_dir: &Path, confirm: bool) -> Command {
    let script = deploy_dir.join("reset-demo-school.sh");
    let mut cmd = Command::new("bash");
    cmd.arg(&script).current_dir(deploy_dir);
    if confirm {
        cmd.env("AYA_ALLOW_DEMO_RESET", "true");
    } else {
        cmd.env_remove("AYA_ALLOW_DEMO_RESET");
    }
    cmd
}

pub fn run_reset_demo(
    dir: Option<&Path>,
    confirm: bool,
    allow_prod_demo: bool,
) -> Result<Report, OpsUsageError> {
    let deploy_dir = resolve_deploy_dir(dir)?;
    let cmd = prepare_reset_demo_command(&deploy_dir, confirm);
    if !confirm {
        return Err(OpsUsageError(
            "reset-demo replays demo seeds and modifies demo school data; re-run with --confirm"
                .to_string(),
        ));
    }

    // Match `aya up --with-demo`: fail closed under effective AYA_ENV=production.
    let env_path = deploy_dir.join(".env");
    let env_aya_env = std::env::var("AYA_ENV")
        .ok()
        .map(|s| s.trim().to_string())
        .filter(|s| !s.is_empty());
    let file_aya_env = if env_path.exists() {
        doctor::parse_env(&env_path)
            .ok()
            .and_then(|m| m.get("AYA_ENV").cloned())
            .map(|s| s.trim().to_string())
            .filter(|s| !s.is_empty())
    } else {
        None
    };
    let effective_env = env_aya_env
        .or(file_aya_env)
        .unwrap_or_else(|| "production".to_string());
    if effective_env.eq_ignore_ascii_case("production") && !allow_prod_demo {
        return Err(OpsUsageError(
            "refusing reset-demo under AYA_ENV=production; use AYA_ENV=staging or pass --allow-prod-demo"
                .to_string(),
        ));
    }

    let script = deploy_dir.join("reset-demo-school.sh");
    if !script.is_file() {
        return Err(OpsUsageError(format!("{} not found", script.display())));
    }

    let outcome = run_command_captured(cmd, "reset-demo");
    let check = if outcome.success {
        Check::pass("reset_demo", outcome.summary)
    } else {
        Check::fail("reset_demo", outcome.summary)
    };
    Ok(Report::new("reset-demo", vec![check]))
}

#[derive(Debug)]
struct CommandOutcome {
    success: bool,
    summary: String,
}

fn run_command_captured(mut cmd: Command, label: &str) -> CommandOutcome {
    cmd.stdout(Stdio::piped()).stderr(Stdio::piped());
    let mut child = match cmd.spawn() {
        Ok(c) => c,
        Err(err) => {
            return CommandOutcome {
                success: false,
                summary: format!("failed to spawn {label}: {}", err.kind()),
            };
        }
    };

    let stdout = child.stdout.take();
    let stderr = child.stderr.take();

    let out_handle = thread::spawn(move || read_and_tee_lines(stdout));
    let err_handle = thread::spawn(move || read_and_tee_lines(stderr));

    let status = child.wait();
    let out_lines = out_handle.join().unwrap_or_default();
    let err_lines = err_handle.join().unwrap_or_default();

    let success = status.as_ref().is_ok_and(|s| s.success());
    let summary = summarize_captured_output(label, success, &out_lines, &err_lines);

    CommandOutcome { success, summary }
}

fn read_and_tee_lines<R: Read>(reader_opt: Option<R>) -> Vec<String> {
    let Some(reader) = reader_opt else {
        return Vec::new();
    };
    let mut lines = Vec::new();
    let buf = BufReader::new(reader);
    for line_res in buf.lines() {
        let Ok(raw) = line_res else {
            break;
        };
        let sanitized = net::strip_control_chars(&raw, MAX_LINE_BYTES);
        {
            let mut err_out = std::io::stderr().lock();
            let _ = writeln!(err_out, "{sanitized}");
        }
        if !sanitized.trim().is_empty() {
            if lines.len() >= MAX_CAPTURED_LINES {
                lines.remove(0);
            }
            lines.push(sanitized);
        }
    }
    lines
}

pub fn summarize_captured_output(
    label: &str,
    success: bool,
    stdout_lines: &[String],
    stderr_lines: &[String],
) -> String {
    if !success {
        if let Some(err_line) = stderr_lines
            .iter()
            .rev()
            .find(|l| l.contains("[ERROR]") || l.contains("ERROR:") || l.contains("ABORTED"))
        {
            return net::strip_control_chars(err_line.trim(), 240);
        }
        if let Some(last_err) = stderr_lines.last() {
            return net::strip_control_chars(last_err.trim(), 240);
        }
        if let Some(last_out) = stdout_lines.last() {
            return net::strip_control_chars(last_out.trim(), 240);
        }
        return format!("{label} exited non-zero");
    }

    for marker in [
        "[export] done:",
        "[migrate] complete",
        "[migrate]",
        "[restore] done",
        "[reset-demo] OK",
        "[setup]",
    ] {
        if let Some(hit) = stdout_lines
            .iter()
            .chain(stderr_lines.iter())
            .rev()
            .find(|l| l.contains(marker))
        {
            return net::strip_control_chars(hit.trim(), 240);
        }
    }

    stdout_lines
        .last()
        .or_else(|| stderr_lines.last())
        .map(|s| net::strip_control_chars(s.trim(), 240))
        .unwrap_or_else(|| format!("{label} completed"))
}

#[cfg(test)]
mod tests {
    use super::*;
    use std::time::{SystemTime, UNIX_EPOCH};

    fn make_temp_deploy_dir(label: &str) -> PathBuf {
        let nanos = SystemTime::now()
            .duration_since(UNIX_EPOCH)
            .map(|d| d.as_nanos())
            .unwrap_or(0);
        let dir = std::env::temp_dir().join(format!(
            "aya-cli-ops-{label}-{}-{nanos}",
            std::process::id()
        ));
        fs::create_dir_all(&dir).expect("mkdir");
        fs::write(dir.join("compose.yaml"), "services: {}\n").expect("compose");
        fs::write(dir.join("setup.sh"), "#!/usr/bin/env bash\nexit 0\n").expect("setup");
        dir
    }

    #[test]
    fn resolve_deploy_dir_finds_markers_and_rejects_invalid() {
        let dir = make_temp_deploy_dir("resolve");
        assert_eq!(resolve_deploy_dir(Some(&dir)).expect("ok"), dir);

        let empty = std::env::temp_dir();
        assert!(resolve_deploy_dir(Some(&empty)).is_err());

        let _ = fs::remove_dir_all(&dir);
    }

    #[test]
    fn validate_domain_enforces_rfc1123_and_port() {
        assert!(validate_domain("aya.myschool.edu.in").is_ok());
        assert!(validate_domain("localhost").is_ok());
        assert!(validate_domain(":80").is_ok());
        assert!(validate_domain(":8080").is_ok());

        assert!(validate_domain("").is_err());
        assert!(validate_domain("https://aya.example.org").is_err());
        assert!(validate_domain("aya.example.org/app").is_err());
        assert!(validate_domain("-bad.example.org").is_err());
        assert!(validate_domain("bad-.example.org").is_err());
        assert!(validate_domain(":0").is_err());
    }

    #[test]
    fn up_dry_run_never_writes_env_and_enforces_single_env_writer_invariant() {
        let dir = make_temp_deploy_dir("dryrun");
        let args = UpArgs {
            dir: Some(dir.clone()),
            ghcr: true,
            external_db: false,
            domain: Some("school.example.org".to_string()),
            with_demo: false,
            allow_prod_demo: false,
            wait_secs: 5,
            dry_run: true,
        };

        let report = run_up(&args).expect("dry-run succeeds");
        assert!(report.ok);
        assert!(
            !dir.join(".env").exists(),
            "aya up --dry-run must never create .env"
        );
        let dry_check = report
            .checks
            .iter()
            .find(|c| c.name == "dry_run")
            .expect("dry_run check");
        assert!(dry_check.detail.contains("--ghcr"));
        assert!(
            dry_check
                .detail
                .contains("https://school.example.org/api/v1/health")
        );

        // --with-demo without AYA_ENV=staging or --allow-prod-demo fails closed
        let mut demo_args = args.clone();
        demo_args.with_demo = true;
        assert!(run_up(&demo_args).is_err());

        // --external-db without .env fails closed
        let mut ext_args = args;
        ext_args.external_db = true;
        assert!(run_up(&ext_args).is_err());

        let _ = fs::remove_dir_all(&dir);
    }

    #[test]
    fn up_preflight_allows_placeholder_secrets_in_local_mode_but_fails_short_secret() {
        let dir = make_temp_deploy_dir("preflight");
        fs::write(
            dir.join(".env"),
            "AYA_DB_NAME=aya\nAYA_DB_USER=aya\nAYA_DB_PASS=replace_with_strong_random_secret\nMYSQL_ROOT_PASSWORD=replace_with_strong_random_secret\nAYA_AUTH_SECRET=replace_with_at_least_32_byte_random_secret\n",
        )
        .expect("write .env");

        let args = UpArgs {
            dir: Some(dir.clone()),
            ghcr: false,
            external_db: false,
            domain: None,
            with_demo: false,
            allow_prod_demo: false,
            wait_secs: 5,
            dry_run: true,
        };
        let report = run_up(&args).expect("placeholder secrets warn, not fail");
        assert!(report.ok);
        assert!(
            report
                .checks
                .iter()
                .any(|c| c.name == "env_required_keys" && c.status == Status::Warn)
        );

        // Short non-placeholder secret fails preflight
        fs::write(
            dir.join(".env"),
            "AYA_DB_NAME=aya\nAYA_DB_USER=aya\nAYA_DB_PASS=ok\nMYSQL_ROOT_PASSWORD=ok\nAYA_AUTH_SECRET=too_short\n",
        )
        .expect("write short .env");
        let bad_report = run_up(&args).expect("returns fail report");
        assert!(!bad_report.ok);
        assert!(
            bad_report
                .checks
                .iter()
                .any(|c| c.name == "auth_secret_length" && c.status == Status::Fail)
        );

        let _ = fs::remove_dir_all(&dir);
    }

    #[test]
    fn restore_requires_yes_and_canonicalizes_archive() {
        let dir = make_temp_deploy_dir("restore");
        let archive = dir.join("bundle.tar.gz");
        fs::write(&archive, b"fake").expect("write archive");
        fs::write(
            dir.join("restore-school.sh"),
            "#!/usr/bin/env bash\necho \"arg1=$1 arg2=$2\"\n",
        )
        .expect("write restore script");

        // Missing --yes refused
        let err = run_restore(Some(&dir), &archive, false).expect_err("requires --yes");
        assert!(err.to_string().contains("--yes"));

        // Non-existent archive refused
        let missing = dir.join("missing.tar.gz");
        assert!(run_restore(Some(&dir), &missing, true).is_err());

        // Relative archive canonicalized and passed with --yes
        let cwd = std::env::current_dir().expect("cwd");
        let rel = archive.strip_prefix(&cwd).unwrap_or(&archive);
        let report = run_restore(Some(&dir), rel, true).expect("runs");
        assert!(report.ok);
        let expected = fs::canonicalize(&archive).expect("canon");
        assert!(
            report.checks[0]
                .detail
                .contains(&expected.display().to_string())
        );
        assert!(report.checks[0].detail.contains("arg2=--yes"));

        let _ = fs::remove_dir_all(&dir);
    }

    #[test]
    fn reset_demo_requires_confirm_and_removes_env_when_unconfirmed() {
        let dir = make_temp_deploy_dir("reset");
        let unconfirmed = prepare_reset_demo_command(&dir, false);
        let envs: Vec<(&std::ffi::OsStr, Option<&std::ffi::OsStr>)> =
            unconfirmed.get_envs().collect();
        assert!(
            envs.iter()
                .any(|(k, v)| *k == "AYA_ALLOW_DEMO_RESET" && v.is_none()),
            "must call env_remove(AYA_ALLOW_DEMO_RESET) when confirm=false"
        );
        assert!(run_reset_demo(Some(&dir), false, false).is_err());
        // Production AYA_ENV fails closed even with confirm=true unless allow_prod_demo=true.
        assert!(run_reset_demo(Some(&dir), true, false).is_err());

        let confirmed = prepare_reset_demo_command(&dir, true);
        let confirmed_envs: Vec<(&std::ffi::OsStr, Option<&std::ffi::OsStr>)> =
            confirmed.get_envs().collect();
        assert!(
            confirmed_envs
                .iter()
                .any(|(k, v)| *k == "AYA_ALLOW_DEMO_RESET"
                    && *v == Some(std::ffi::OsStr::new("true")))
        );

        let _ = fs::remove_dir_all(&dir);
    }

    #[test]
    fn summarize_captured_output_extracts_script_summary_lines() {
        let out = vec![
            "[export] dumping MySQL database".to_string(),
            "[export] done: /tmp/exports/aya-export-20261224.tar.gz".to_string(),
        ];
        let summary = summarize_captured_output("export", true, &out, &[]);
        assert_eq!(
            summary,
            "[export] done: /tmp/exports/aya-export-20261224.tar.gz"
        );

        let err = vec!["[ERROR] missing migration".to_string()];
        let err_summary = summarize_captured_output("migrate", false, &[], &err);
        assert_eq!(err_summary, "[ERROR] missing migration");
    }
}
