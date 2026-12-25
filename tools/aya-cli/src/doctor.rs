use std::collections::BTreeMap;
use std::fmt;
use std::fs::{self, File};
use std::io::{BufRead, BufReader};
use std::path::{Path, PathBuf};
use std::process::Command;

use crate::report::{Check, Report};

const MIN_COMPOSE_VERSION: (u64, u64, u64) = (2, 24, 0);

#[derive(Debug, Clone, PartialEq, Eq)]
pub enum EnvParseError {
    Io { kind: std::io::ErrorKind },
    InvalidLine { line: usize, reason: &'static str },
    InvalidKey { line: usize },
}

impl fmt::Display for EnvParseError {
    fn fmt(&self, f: &mut fmt::Formatter<'_>) -> fmt::Result {
        match self {
            Self::Io { kind } => write!(f, "failed to read .env ({kind:?})"),
            Self::InvalidLine { line, reason } => write!(f, "line {line}: {reason}"),
            Self::InvalidKey { line } => write!(f, "line {line}: invalid variable name"),
        }
    }
}

impl std::error::Error for EnvParseError {}

/// Strictly read-only pure-Rust `.env` parser.
/// Never echoes raw line content or secret values in errors.
pub fn parse_env(path: &Path) -> Result<BTreeMap<String, String>, EnvParseError> {
    let file = File::open(path).map_err(|e| EnvParseError::Io { kind: e.kind() })?;
    let reader = BufReader::new(file);
    let mut map = BTreeMap::new();

    for (idx, line_res) in reader.lines().enumerate() {
        let line_no = idx + 1;
        let raw_line = line_res.map_err(|e| EnvParseError::Io { kind: e.kind() })?;
        let line = raw_line.trim_end_matches('\r');
        let trimmed_start = line.trim_start_matches([' ', '\t']);
        if trimmed_start.is_empty() || trimmed_start.starts_with('#') {
            continue;
        }

        let Some((key_raw, val_raw)) = trimmed_start.split_once('=') else {
            return Err(EnvParseError::InvalidLine {
                line: line_no,
                reason: "expected KEY=VALUE",
            });
        };

        let key = key_raw.trim_end_matches([' ', '\t']);
        if !is_valid_env_key(key) {
            return Err(EnvParseError::InvalidKey { line: line_no });
        }

        let value = strip_env_value(val_raw);
        map.insert(key.to_string(), value);
    }

    Ok(map)
}

pub fn is_valid_env_key(key: &str) -> bool {
    let mut bytes = key.bytes();
    let Some(first) = bytes.next() else {
        return false;
    };
    if !(first.is_ascii_alphabetic() || first == b'_') {
        return false;
    }
    bytes.all(|b| b.is_ascii_alphanumeric() || b == b'_')
}

fn strip_env_value(raw: &str) -> String {
    let trimmed = raw.trim_matches([' ', '\t']);
    if trimmed.len() >= 2
        && ((trimmed.starts_with('"') && trimmed.ends_with('"'))
            || (trimmed.starts_with('\'') && trimmed.ends_with('\'')))
    {
        trimmed[1..trimmed.len() - 1].to_string()
    } else {
        trimmed.to_string()
    }
}

pub fn is_placeholder_value(val: &str) -> bool {
    let trimmed = val.trim();
    trimmed.is_empty() || trimmed.starts_with("replace_with_")
}

#[derive(Debug, Clone, Copy, Default)]
pub struct ValidateOptions {
    pub external_db: bool,
    pub allow_generated_secret_placeholders: bool,
    pub with_demo_flag: bool,
    pub allow_prod_demo: bool,
}

pub fn validate_env(env: &BTreeMap<String, String>, external_db: bool) -> Vec<Check> {
    validate_env_with_options(
        env,
        ValidateOptions {
            external_db,
            ..ValidateOptions::default()
        },
    )
}

pub fn validate_env_with_options(
    env: &BTreeMap<String, String>,
    opts: ValidateOptions,
) -> Vec<Check> {
    let mut checks = Vec::new();

    // 1. Mode-specific required keys (rule codes only; zero secret values).
    let required: &[&str] = if opts.external_db {
        &[
            "AYA_DB_HOST",
            "AYA_DB_NAME",
            "AYA_DB_USER",
            "AYA_DB_PASS",
            "AYA_AUTH_SECRET",
        ]
    } else {
        &[
            "AYA_DB_NAME",
            "AYA_DB_USER",
            "AYA_DB_PASS",
            "MYSQL_ROOT_PASSWORD",
            "AYA_AUTH_SECRET",
        ]
    };

    let mut hard_issues = Vec::new();
    let mut soft_issues = Vec::new();
    for key in required {
        let code = match env.get(*key) {
            None => Some("missing_key"),
            Some(v) if v.trim().is_empty() => Some("missing_key"),
            Some(v) if v.trim().starts_with("replace_with_") => Some("placeholder_value"),
            Some(_) => None,
        };
        if let Some(code) = code {
            let is_auto_gen_secret = !opts.external_db
                && matches!(
                    *key,
                    "AYA_AUTH_SECRET" | "AYA_DB_PASS" | "MYSQL_ROOT_PASSWORD"
                );
            if opts.allow_generated_secret_placeholders && is_auto_gen_secret {
                soft_issues.push(format!("{key}:{code}"));
            } else {
                hard_issues.push(format!("{key}:{code}"));
            }
        }
    }

    if !opts.external_db
        && let Some(db_host) = env.get("AYA_DB_HOST")
    {
        let h = db_host.trim();
        if !h.is_empty() && h != "mysql" {
            hard_issues.push("AYA_DB_HOST:external_host_without_flag".to_string());
        }
    }

    if !hard_issues.is_empty() {
        checks.push(Check::fail("env_required_keys", hard_issues.join(", ")));
    } else if !soft_issues.is_empty() {
        checks.push(Check::warn(
            "env_required_keys",
            format!("setup.sh will auto-generate: {}", soft_issues.join(", ")),
        ));
    } else {
        let mode = if opts.external_db {
            "external-db"
        } else {
            "local-db"
        };
        checks.push(Check::pass(
            "env_required_keys",
            format!("all required {mode} keys present"),
        ));
    }

    // 2. AYA_AUTH_SECRET byte length >= 32
    match env.get("AYA_AUTH_SECRET") {
        Some(secret) if !is_placeholder_value(secret) => {
            if secret.len() < 32 {
                checks.push(Check::fail(
                    "auth_secret_length",
                    format!(
                        "AYA_AUTH_SECRET length {} bytes < required 32 bytes",
                        secret.len()
                    ),
                ));
            } else {
                checks.push(Check::pass(
                    "auth_secret_length",
                    "AYA_AUTH_SECRET length >= 32 bytes",
                ));
            }
        }
        _ => {
            if !opts.external_db && opts.allow_generated_secret_placeholders {
                checks.push(Check::warn(
                    "auth_secret_length",
                    "AYA_AUTH_SECRET not yet generated (setup.sh will generate >= 32 bytes)",
                ));
            } else {
                checks.push(Check::fail(
                    "auth_secret_length",
                    "AYA_AUTH_SECRET: missing_or_placeholder",
                ));
            }
        }
    }

    // 3. Fail-closed AYA_ENV default ("production") vs AYA_SEED_DEMO=true
    let aya_env = env
        .get("AYA_ENV")
        .map(String::as_str)
        .map(str::trim)
        .filter(|s| !s.is_empty())
        .unwrap_or("production");
    let env_seed_demo = env
        .get("AYA_SEED_DEMO")
        .is_some_and(|v| v.trim().eq_ignore_ascii_case("true"));
    let effective_seed_demo = opts.with_demo_flag || env_seed_demo;

    if effective_seed_demo && aya_env.eq_ignore_ascii_case("production") && !opts.allow_prod_demo {
        checks.push(Check::fail(
            "env_demo_guard",
            "AYA_SEED_DEMO=true is unsafe under AYA_ENV=production (demo super-admin password is public; use AYA_ENV=staging or --allow-prod-demo)",
        ));
    } else if effective_seed_demo {
        checks.push(Check::warn(
            "env_demo_guard",
            format!("AYA_SEED_DEMO=true active under AYA_ENV={aya_env}; disable before real school records"),
        ));
    } else {
        checks.push(Check::pass(
            "env_demo_guard",
            format!("AYA_ENV={aya_env}, AYA_SEED_DEMO=false"),
        ));
    }

    // 4. AYA_IMAGE_TAG check
    match env
        .get("AYA_IMAGE_TAG")
        .map(String::as_str)
        .map(str::trim)
        .filter(|s| !s.is_empty())
    {
        None | Some("latest") => {
            checks.push(Check::warn(
                "image_tag",
                "AYA_IMAGE_TAG is unset or 'latest'; pin a release tag for reproducible deploys",
            ));
        }
        Some(tag) => {
            checks.push(Check::pass("image_tag", format!("AYA_IMAGE_TAG={tag}")));
        }
    }

    checks
}

pub fn check_docker_compose() -> Check {
    let docker_out = match Command::new("docker").arg("--version").output() {
        Ok(out) => out,
        Err(err) => {
            return Check::fail(
                "docker_compose",
                format!("docker binary not executable ({})", err.kind()),
            );
        }
    };
    if !docker_out.status.success() {
        return Check::fail("docker_compose", "docker --version exited non-zero");
    }

    let compose_out = match Command::new("docker")
        .args(["compose", "version", "--short"])
        .output()
    {
        Ok(out) => out,
        Err(err) => {
            return Check::fail(
                "docker_compose",
                format!("failed to run docker compose version ({})", err.kind()),
            );
        }
    };
    if !compose_out.status.success() {
        return Check::fail(
            "docker_compose",
            "docker compose plugin unavailable (install Docker Compose >= 2.24.0)",
        );
    }

    let raw = String::from_utf8_lossy(&compose_out.stdout);
    let Some((maj, min, patch)) = parse_compose_version(&raw) else {
        return Check::fail(
            "docker_compose",
            "could not parse docker compose version output",
        );
    };

    if (maj, min, patch) < MIN_COMPOSE_VERSION {
        return Check::fail(
            "docker_compose",
            format!(
                "docker compose {maj}.{min}.{patch} < required {}.{}.{}",
                MIN_COMPOSE_VERSION.0, MIN_COMPOSE_VERSION.1, MIN_COMPOSE_VERSION.2
            ),
        );
    }

    Check::pass(
        "docker_compose",
        format!("docker compose v{maj}.{min}.{patch}"),
    )
}

pub fn parse_compose_version(raw: &str) -> Option<(u64, u64, u64)> {
    for token in raw.split_whitespace() {
        let cleaned = token.trim_start_matches('v');
        let core = cleaned.split(['-', '+']).next().unwrap_or(cleaned);
        let mut parts = core.split('.');
        let (Some(a), Some(b)) = (parts.next(), parts.next()) else {
            continue;
        };
        let c = parts.next().unwrap_or("0");
        if let (Ok(maj), Ok(min), Ok(pat)) = (a.parse::<u64>(), b.parse::<u64>(), c.parse::<u64>())
        {
            return Some((maj, min, pat));
        }
    }
    None
}

pub fn check_env_permissions(path: &Path) -> Check {
    let meta = match fs::metadata(path) {
        Ok(m) => m,
        Err(err) => {
            return Check::fail(
                "env_permissions",
                format!("cannot stat .env ({})", err.kind()),
            );
        }
    };

    #[cfg(unix)]
    {
        use std::os::unix::fs::PermissionsExt;
        let mode = meta.permissions().mode() & 0o777;
        if mode & 0o077 == 0 {
            Check::pass("env_permissions", format!("mode {mode:04o} (restricted)"))
        } else {
            Check::warn(
                "env_permissions",
                format!(
                    "mode {mode:04o} exposes .env to group/others; run: chmod 600 {}",
                    path.display()
                ),
            )
        }
    }

    #[cfg(not(unix))]
    {
        let _ = meta;
        Check::pass("env_permissions", "non-unix platform; skipped")
    }
}

pub fn resolve_doctor_dir(dir: Option<&Path>) -> PathBuf {
    if let Some(p) = dir {
        return p.to_path_buf();
    }
    let default_self_host = Path::new("deploy/self-host");
    if default_self_host.join("compose.yaml").exists() || default_self_host.join(".env").exists() {
        default_self_host.to_path_buf()
    } else {
        PathBuf::from(".")
    }
}

pub fn run_doctor(dir: Option<&Path>, external_db: bool) -> Report {
    let target_dir = resolve_doctor_dir(dir);
    let mut checks = vec![check_docker_compose()];

    let env_path = target_dir.join(".env");
    if !env_path.exists() {
        checks.push(Check::fail(
            "env_file",
            format!("{} not found", env_path.display()),
        ));
        return Report::new("doctor", checks);
    }

    let env = match parse_env(&env_path) {
        Ok(parsed) => {
            checks.push(Check::pass(
                "env_file",
                format!("parsed {} ({} keys)", env_path.display(), parsed.len()),
            ));
            parsed
        }
        Err(err) => {
            checks.push(Check::fail("env_file", format!("parse error: {err}")));
            return Report::new("doctor", checks);
        }
    };

    checks.push(check_env_permissions(&env_path));
    checks.extend(validate_env(&env, external_db));

    Report::new("doctor", checks)
}

#[cfg(test)]
mod tests {
    use super::*;
    use crate::report::Status;
    use std::time::{SystemTime, UNIX_EPOCH};

    fn temp_file_path(label: &str) -> PathBuf {
        let nanos = SystemTime::now()
            .duration_since(UNIX_EPOCH)
            .map(|d| d.as_nanos())
            .unwrap_or(0);
        std::env::temp_dir().join(format!(
            "aya-cli-doctor-{label}-{}-{nanos}.env",
            std::process::id()
        ))
    }

    #[test]
    fn parse_env_strips_quotes_skips_comments_and_never_leaks_secret_values_in_errors() {
        let path = temp_file_path("parse");
        let content = "\
# comment
AYA_DB_NAME='aya_production'
AYA_AUTH_SECRET=\"super_secret_do_not_leak_value_123456\"
AYA_DOMAIN = :80
";
        fs::write(&path, content).expect("write");
        let parsed = parse_env(&path).expect("parse ok");
        let _ = fs::remove_file(&path);

        assert_eq!(
            parsed.get("AYA_DB_NAME").map(String::as_str),
            Some("aya_production")
        );
        assert_eq!(
            parsed.get("AYA_AUTH_SECRET").map(String::as_str),
            Some("super_secret_do_not_leak_value_123456")
        );
        assert_eq!(parsed.get("AYA_DOMAIN").map(String::as_str), Some(":80"));

        let bad_path = temp_file_path("bad");
        fs::write(&bad_path, "AYA_AUTH_SECRET=ok\nBAD_SECRET_LINE_NO_EQUALS\n").expect("write");
        let err = parse_env(&bad_path).expect_err("must fail");
        let _ = fs::remove_file(&bad_path);
        let msg = err.to_string();
        assert!(msg.contains("line 2"));
        assert!(!msg.contains("BAD_SECRET_LINE_NO_EQUALS"));
    }

    #[test]
    fn validate_env_checks_local_and_external_db_and_demo_guard_and_secret_len() {
        let mut env = BTreeMap::new();
        env.insert("AYA_DB_NAME".into(), "aya".into());
        env.insert("AYA_DB_USER".into(), "aya".into());
        env.insert("AYA_DB_PASS".into(), "secret_pass".into());
        env.insert("MYSQL_ROOT_PASSWORD".into(), "root_pass".into());
        env.insert("AYA_AUTH_SECRET".into(), "a".repeat(32));

        let checks = validate_env(&env, false);
        assert!(checks.iter().all(|c| c.status != Status::Fail));
        // Unset AYA_IMAGE_TAG produces a warn
        assert!(
            checks
                .iter()
                .any(|c| c.name == "image_tag" && c.status == Status::Warn)
        );

        // Short AYA_AUTH_SECRET fails without leaking value
        let mut short_env = env.clone();
        short_env.insert("AYA_AUTH_SECRET".into(), "short_secret_123".into());
        let short_checks = validate_env(&short_env, false);
        let len_check = short_checks
            .iter()
            .find(|c| c.name == "auth_secret_length")
            .expect("present");
        assert_eq!(len_check.status, Status::Fail);
        assert!(!len_check.detail.contains("short_secret_123"));

        // AYA_SEED_DEMO=true fails closed when AYA_ENV is unset (defaults to production)
        let mut demo_prod = env.clone();
        demo_prod.insert("AYA_SEED_DEMO".into(), "true".into());
        let demo_checks = validate_env(&demo_prod, false);
        let demo_guard = demo_checks
            .iter()
            .find(|c| c.name == "env_demo_guard")
            .expect("present");
        assert_eq!(demo_guard.status, Status::Fail);

        // AYA_ENV=staging + AYA_SEED_DEMO=true warns instead of failing
        demo_prod.insert("AYA_ENV".into(), "staging".into());
        let staging_checks = validate_env(&demo_prod, false);
        let staging_guard = staging_checks
            .iter()
            .find(|c| c.name == "env_demo_guard")
            .expect("present");
        assert_eq!(staging_guard.status, Status::Warn);

        // Local-db rejects external AYA_DB_HOST
        let mut host_mismatch = env.clone();
        host_mismatch.insert("AYA_DB_HOST".into(), "db.rds.amazonaws.com".into());
        let mismatch_checks = validate_env(&host_mismatch, false);
        assert!(
            mismatch_checks
                .iter()
                .any(|c| c.name == "env_required_keys" && c.status == Status::Fail)
        );

        // External-db requires AYA_DB_HOST and does not require MYSQL_ROOT_PASSWORD
        host_mismatch.remove("MYSQL_ROOT_PASSWORD");
        host_mismatch.insert("AYA_IMAGE_TAG".into(), "v1.2.0".into());
        let ext_checks = validate_env(&host_mismatch, true);
        assert!(ext_checks.iter().all(|c| c.status == Status::Pass));
    }

    #[test]
    fn parse_compose_version_handles_common_formats() {
        assert_eq!(parse_compose_version("v2.24.5\n"), Some((2, 24, 5)));
        assert_eq!(
            parse_compose_version("Docker Compose version v2.27.1-desktop.1"),
            Some((2, 27, 1))
        );
        assert_eq!(parse_compose_version("2.23.0"), Some((2, 23, 0)));
        assert_eq!(parse_compose_version("unknown"), None);
    }

    #[cfg(unix)]
    #[test]
    fn check_env_permissions_warns_on_world_readable_and_passes_on_0600() {
        use std::os::unix::fs::PermissionsExt;
        let path = temp_file_path("perms");
        fs::write(&path, "AYA_ENV=production\n").expect("write");

        fs::set_permissions(&path, fs::Permissions::from_mode(0o644)).expect("chmod 644");
        assert_eq!(check_env_permissions(&path).status, Status::Warn);

        fs::set_permissions(&path, fs::Permissions::from_mode(0o600)).expect("chmod 600");
        assert_eq!(check_env_permissions(&path).status, Status::Pass);

        let _ = fs::remove_file(&path);
    }
}
