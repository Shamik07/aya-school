use serde::Serialize;
use std::io::Write;

use crate::style;

pub const EXIT_OK: i32 = 0;
pub const EXIT_FAIL: i32 = 1;
pub const EXIT_USAGE: i32 = 2;

#[derive(Debug, Clone, Copy, PartialEq, Eq, Serialize)]
#[serde(rename_all = "lowercase")]
pub enum Status {
    Pass,
    Warn,
    Fail,
}

impl Status {
    pub fn label(self) -> &'static str {
        match self {
            Self::Pass => "PASS",
            Self::Warn => "WARN",
            Self::Fail => "FAIL",
        }
    }
}

#[derive(Debug, Clone, PartialEq, Eq, Serialize)]
pub struct Check {
    pub name: String,
    pub status: Status,
    pub detail: String,
    #[serde(skip_serializing_if = "Option::is_none")]
    pub latency_ms: Option<u64>,
}

impl Check {
    pub fn pass(name: impl Into<String>, detail: impl Into<String>) -> Self {
        Self {
            name: name.into(),
            status: Status::Pass,
            detail: detail.into(),
            latency_ms: None,
        }
    }

    pub fn warn(name: impl Into<String>, detail: impl Into<String>) -> Self {
        Self {
            name: name.into(),
            status: Status::Warn,
            detail: detail.into(),
            latency_ms: None,
        }
    }

    pub fn fail(name: impl Into<String>, detail: impl Into<String>) -> Self {
        Self {
            name: name.into(),
            status: Status::Fail,
            detail: detail.into(),
            latency_ms: None,
        }
    }

    pub fn with_latency(mut self, latency_ms: u64) -> Self {
        self.latency_ms = Some(latency_ms);
        self
    }
}

#[derive(Debug, Clone, PartialEq, Eq, Serialize)]
pub struct Report {
    pub command: String,
    pub ok: bool,
    pub checks: Vec<Check>,
}

impl Report {
    pub fn new(command: impl Into<String>, checks: Vec<Check>) -> Self {
        let ok = !checks.iter().any(|c| c.status == Status::Fail);
        Self {
            command: command.into(),
            ok,
            checks,
        }
    }

    pub fn exit_code(&self) -> i32 {
        if self.ok { EXIT_OK } else { EXIT_FAIL }
    }

    pub fn print(&self, json: bool) {
        if json {
            match serde_json::to_string(self) {
                Ok(line) => {
                    let mut out = std::io::stdout().lock();
                    let _ = writeln!(out, "{line}");
                }
                Err(err) => {
                    let mut out = std::io::stderr().lock();
                    let _ = writeln!(out, "failed to serialize report: {err}");
                }
            }
            return;
        }

        let color = style::use_color_stdout();
        let mut out = std::io::stdout().lock();
        let name_width = self
            .checks
            .iter()
            .map(|c| c.name.len())
            .max()
            .unwrap_or(0)
            .min(28);

        for check in &self.checks {
            if color {
                let badge = style::status_badge(check.status, true);
                let padded_name = format!("{:<width$}", check.name, width = name_width);
                let name = style::bold_chalk(&padded_name, true);
                match check.latency_ms {
                    Some(ms) => {
                        let lat = style::dim(&format!("{ms}ms"), true);
                        let _ = writeln!(out, "  {badge}  {name}  {}  {lat}", check.detail);
                    }
                    None => {
                        let _ = writeln!(out, "  {badge}  {name}  {}", check.detail);
                    }
                }
            } else {
                match check.latency_ms {
                    Some(ms) => {
                        let _ = writeln!(
                            out,
                            "[{}] {}: {} ({ms}ms)",
                            check.status.label(),
                            check.name,
                            check.detail
                        );
                    }
                    None => {
                        let _ = writeln!(
                            out,
                            "[{}] {}: {}",
                            check.status.label(),
                            check.name,
                            check.detail
                        );
                    }
                }
            }
        }
        let _ = writeln!(
            out,
            "{}",
            style::summary_line(&self.command, self.ok, self.checks.len(), color)
        );
        if color && let Some(hint) = style::next_hint(&self.command, &self.checks) {
            let _ = writeln!(
                out,
                "  {} {}",
                style::dim("Next →", true),
                style::brass(hint, true)
            );
        }
    }
}

pub fn emit_usage_error(command: &str, message: &str, json: bool) -> i32 {
    if json {
        let report = Report::new(command, vec![Check::fail("args", message)]);
        report.print(true);
    } else {
        let color = style::use_color_stderr();
        let mut err = std::io::stderr().lock();
        let _ = writeln!(err, "{} {message}", style::error_prefix(command, color));
    }
    EXIT_USAGE
}

#[cfg(test)]
mod tests {
    use super::*;

    #[test]
    fn report_ok_allows_warn_and_fails_on_fail() {
        let warn_only = Report::new(
            "doctor",
            vec![Check::pass("a", "ok"), Check::warn("b", "heads up")],
        );
        assert!(warn_only.ok);
        assert_eq!(warn_only.exit_code(), EXIT_OK);

        let with_fail = Report::new(
            "doctor",
            vec![
                Check::pass("a", "ok"),
                Check::warn("b", "heads up"),
                Check::fail("c", "bad"),
            ],
        );
        assert!(!with_fail.ok);
        assert_eq!(with_fail.exit_code(), EXIT_FAIL);
    }

    #[test]
    fn report_serializes_expected_json_shape() {
        let report = Report::new(
            "health",
            vec![
                Check::pass("api_health", "ok").with_latency(12),
                Check::warn("web_app", "503"),
            ],
        );
        let value = serde_json::to_value(&report).expect("json serialize");
        assert_eq!(value["command"], "health");
        assert_eq!(value["ok"], true);
        assert_eq!(value["checks"][0]["status"], "pass");
        assert_eq!(value["checks"][0]["latency_ms"], 12);
        assert_eq!(value["checks"][1]["status"], "warn");
        assert!(value["checks"][1].get("latency_ms").is_none());
    }
}
