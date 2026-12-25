use std::fmt;
use std::process::Command;

use serde::{Deserialize, Serialize};

use crate::net;
use crate::report::{Check, Report};

#[derive(Debug, Clone, PartialEq, Eq)]
pub struct InvalidProjectError(pub String);

impl fmt::Display for InvalidProjectError {
    fn fmt(&self, f: &mut fmt::Formatter<'_>) -> fmt::Result {
        write!(
            f,
            "invalid --project '{}' (expected ^[a-z0-9][a-z0-9_-]{{0,62}}$)",
            net::strip_control_chars(&self.0, 64)
        )
    }
}

impl std::error::Error for InvalidProjectError {}

pub fn validate_project_name(project: &str) -> Result<(), InvalidProjectError> {
    let bytes = project.as_bytes();
    if bytes.is_empty() || bytes.len() > 63 {
        return Err(InvalidProjectError(project.to_string()));
    }
    let first = bytes[0];
    if !(first.is_ascii_lowercase() || first.is_ascii_digit()) {
        return Err(InvalidProjectError(project.to_string()));
    }
    if !bytes[1..]
        .iter()
        .all(|b| b.is_ascii_lowercase() || b.is_ascii_digit() || *b == b'_' || *b == b'-')
    {
        return Err(InvalidProjectError(project.to_string()));
    }
    Ok(())
}

#[derive(Debug, Clone, PartialEq, Eq, Serialize)]
pub struct ContainerStatus {
    pub name: String,
    pub state: String,
    pub health: String,
    pub ports: Vec<String>,
}

#[derive(Debug, Clone, PartialEq, Eq)]
struct ParsedContainer {
    service: String,
    summary: ContainerStatus,
}

#[derive(Debug, Deserialize)]
struct RawPublisher {
    #[serde(rename = "URL", default)]
    url: String,
    #[serde(rename = "TargetPort", default)]
    target_port: u16,
    #[serde(rename = "PublishedPort", default)]
    published_port: u16,
    #[serde(rename = "Protocol", default)]
    protocol: String,
}

#[derive(Debug, Deserialize)]
struct RawComposePsItem {
    #[serde(rename = "Name", alias = "name", default)]
    name: String,
    #[serde(rename = "Service", alias = "service", default)]
    service: String,
    #[serde(rename = "State", alias = "state", default)]
    state: String,
    #[serde(rename = "Health", alias = "health", default)]
    health: String,
    #[serde(rename = "Ports", alias = "ports", default)]
    ports: Option<String>,
    #[serde(rename = "Publishers", alias = "publishers", default)]
    publishers: Vec<RawPublisher>,
}

impl From<RawComposePsItem> for ParsedContainer {
    fn from(raw: RawComposePsItem) -> Self {
        let mut ports: Vec<String> = Vec::new();
        if !raw.publishers.is_empty() {
            for p in &raw.publishers {
                if p.published_port > 0 {
                    let proto = if p.protocol.is_empty() {
                        "tcp"
                    } else {
                        &p.protocol
                    };
                    let entry = if p.url.is_empty() {
                        format!("{}->{}/{proto}", p.published_port, p.target_port)
                    } else {
                        format!("{}:{}->{}/{proto}", p.url, p.published_port, p.target_port)
                    };
                    if !ports.contains(&entry) {
                        ports.push(entry);
                    }
                }
            }
        } else if let Some(ports_str) = &raw.ports {
            for part in ports_str.split(',') {
                let trimmed = part.trim();
                if !trimmed.is_empty() {
                    ports.push(trimmed.to_string());
                }
            }
        }

        let name = if raw.name.is_empty() {
            raw.service.clone()
        } else {
            raw.name
        };

        Self {
            service: raw.service,
            summary: ContainerStatus {
                name,
                state: raw.state,
                health: raw.health,
                ports,
            },
        }
    }
}

pub fn run_status(project: &str, external_db: bool) -> Result<Report, InvalidProjectError> {
    validate_project_name(project)?;

    let output = match Command::new("docker")
        .args(["compose", "-p", project, "ps", "--format", "json"])
        .output()
    {
        Ok(out) => out,
        Err(err) => {
            return Ok(Report::new(
                "status",
                vec![Check::fail(
                    "docker_compose",
                    format!("failed to execute docker compose ({})", err.kind()),
                )],
            ));
        }
    };

    if !output.status.success() {
        let stderr_raw = String::from_utf8_lossy(&output.stderr);
        let stderr_clean = net::strip_control_chars(stderr_raw.trim(), 240);
        let detail = if stderr_clean.is_empty() {
            format!("docker compose ps exited with {}", output.status)
        } else {
            format!("docker compose ps failed: {stderr_clean}")
        };
        return Ok(Report::new(
            "status",
            vec![Check::fail("docker_compose", detail)],
        ));
    }

    let stdout = String::from_utf8_lossy(&output.stdout);
    Ok(evaluate_ps_output(&stdout, project, external_db))
}

fn evaluate_ps_output(stdout: &str, project: &str, external_db: bool) -> Report {
    let trimmed = stdout.trim();
    if trimmed.is_empty() {
        return Report::new(
            "status",
            vec![Check::fail(
                "containers",
                format!("no containers running for project '{project}'"),
            )],
        );
    }

    let containers = match parse_compose_ps_internal(trimmed) {
        Ok(c) => c,
        Err(msg) => {
            return Report::new("status", vec![Check::fail("docker_compose_json", msg)]);
        }
    };

    if containers.is_empty() {
        return Report::new(
            "status",
            vec![Check::fail(
                "containers",
                format!("no containers found for project '{project}'"),
            )],
        );
    }

    let mut checks = Vec::new();
    for c in &containers {
        let detail = serde_json::to_string(&c.summary).unwrap_or_else(|_| {
            format!(
                "{{\"name\":\"{}\",\"state\":\"{}\",\"health\":\"{}\"}}",
                c.summary.name, c.summary.state, c.summary.health
            )
        });
        let check_name = format!("container:{}", c.summary.name);
        let state_lc = c.summary.state.to_ascii_lowercase();
        let health_lc = c.summary.health.to_ascii_lowercase();

        if state_lc != "running" || health_lc == "unhealthy" {
            checks.push(Check::fail(check_name, detail));
        } else if health_lc == "starting" {
            checks.push(Check::warn(check_name, detail));
        } else {
            checks.push(Check::pass(check_name, detail));
        }
    }

    let required_services: &[&str] = if external_db {
        &["php", "gateway"]
    } else {
        &["mysql", "php", "gateway"]
    };

    for svc in required_services {
        let present = containers.iter().any(|c| matches_service(c, svc));
        if !present {
            checks.push(Check::fail(
                format!("service:{svc}"),
                format!("required service '{svc}' is not running"),
            ));
        }
    }

    Report::new("status", checks)
}

fn matches_service(c: &ParsedContainer, svc: &str) -> bool {
    if c.service.eq_ignore_ascii_case(svc) {
        return true;
    }
    let name_lc = c.summary.name.to_ascii_lowercase();
    name_lc == svc
        || name_lc.contains(&format!("-{svc}-"))
        || name_lc.ends_with(&format!("-{svc}"))
        || name_lc.contains(&format!("_{svc}_"))
}

fn parse_compose_ps_internal(raw: &str) -> Result<Vec<ParsedContainer>, String> {
    let trimmed = raw.trim();
    if trimmed.is_empty() {
        return Ok(Vec::new());
    }

    if trimmed.starts_with('[') {
        let items: Vec<RawComposePsItem> = serde_json::from_str(trimmed)
            .map_err(|e| format!("invalid docker compose JSON array: {e}"))?;
        return Ok(items.into_iter().map(ParsedContainer::from).collect());
    }

    let mut out = Vec::new();
    for (idx, line) in trimmed.lines().enumerate() {
        let l = line.trim();
        if l.is_empty() {
            continue;
        }
        let item: RawComposePsItem = serde_json::from_str(l)
            .map_err(|e| format!("invalid docker compose NDJSON on line {}: {e}", idx + 1))?;
        out.push(ParsedContainer::from(item));
    }
    Ok(out)
}

#[cfg(test)]
mod tests {
    use super::*;
    use crate::report::Status;

    #[test]
    fn validate_project_name_enforces_regex() {
        assert!(validate_project_name("aya-selfhost").is_ok());
        assert!(validate_project_name("a").is_ok());
        assert!(validate_project_name("aya_01-prod").is_ok());

        assert!(validate_project_name("").is_err());
        assert!(validate_project_name("-aya").is_err());
        assert!(validate_project_name("_aya").is_err());
        assert!(validate_project_name("Aya").is_err());
        assert!(validate_project_name("aya;rm -rf").is_err());
        assert!(validate_project_name(&"a".repeat(64)).is_err());
    }

    #[test]
    fn parses_json_array_and_strips_extra_fields() {
        let input = r#"[
          {
            "Name": "aya-selfhost-mysql-1",
            "Service": "mysql",
            "State": "running",
            "Health": "healthy",
            "Command": "docker-entrypoint.sh mysqld --secret-flag",
            "Labels": "com.docker.compose.project=aya-selfhost",
            "Publishers": [{"URL": "127.0.0.1", "TargetPort": 3306, "PublishedPort": 0, "Protocol": "tcp"}]
          },
          {
            "Name": "aya-selfhost-php-1",
            "Service": "php",
            "State": "running",
            "Health": "",
            "Publishers": []
          },
          {
            "Name": "aya-selfhost-gateway-1",
            "Service": "gateway",
            "State": "running",
            "Health": "healthy",
            "Publishers": [{"URL": "0.0.0.0", "TargetPort": 80, "PublishedPort": 80, "Protocol": "tcp"}]
          }
        ]"#;

        let report = evaluate_ps_output(input, "aya-selfhost", false);
        assert!(report.ok);
        assert_eq!(report.checks.len(), 3);
        let serialized = serde_json::to_string(&report).expect("json");
        assert!(!serialized.contains("docker-entrypoint.sh"));
        assert!(!serialized.contains("com.docker.compose.project"));
        assert!(serialized.contains("0.0.0.0:80->80/tcp"));
    }

    #[test]
    fn parses_ndjson_and_handles_external_db_flag() {
        let ndjson = concat!(
            r#"{"Name":"aya-selfhost-php-1","Service":"php","State":"running","Health":"","Ports":""}"#,
            "\n",
            r#"{"Name":"aya-selfhost-gateway-1","Service":"gateway","State":"running","Health":"healthy","Ports":"0.0.0.0:80->80/tcp, 0.0.0.0:443->443/tcp"}"#,
            "\n"
        );

        let local_report = evaluate_ps_output(ndjson, "aya-selfhost", false);
        assert!(!local_report.ok);
        assert!(
            local_report
                .checks
                .iter()
                .any(|c| c.name == "service:mysql" && c.status == Status::Fail)
        );

        let ext_report = evaluate_ps_output(ndjson, "aya-selfhost", true);
        assert!(ext_report.ok);
    }

    #[test]
    fn handles_empty_stdout_and_unhealthy_container() {
        let empty = evaluate_ps_output("   \n", "aya-selfhost", false);
        assert!(!empty.ok);
        assert_eq!(empty.checks[0].name, "containers");

        let unhealthy = r#"[{"Name":"aya-selfhost-gateway-1","Service":"gateway","State":"running","Health":"unhealthy"}]"#;
        let report = evaluate_ps_output(unhealthy, "aya-selfhost", true);
        assert!(!report.ok);
        assert_eq!(report.checks[0].status, Status::Fail);
    }
}
