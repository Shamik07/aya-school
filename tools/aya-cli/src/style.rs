use std::io::IsTerminal;

use crate::report::{Check, Status};

const RESET: &str = "\x1b[0m";
const BOLD: &str = "\x1b[1m";
const DIM: &str = "\x1b[2m";

// Aya Chalk & Timber palette (truecolor RGB, disabled when piped or NO_COLOR is set).
const BRASS: &str = "\x1b[38;2;216;165;117m"; // #D8A575
const CHALK: &str = "\x1b[38;2;245;239;230m"; // #F5EFE6
const SLATE_BG: &str = "\x1b[48;2;31;54;43m"; // #1F362B
const MUTED: &str = "\x1b[38;2;140;153;144m"; // soft slate gray
const GREEN: &str = "\x1b[38;2;111;207;151m";
const AMBER: &str = "\x1b[38;2;242;201;76m";
const RED: &str = "\x1b[38;2;235;111;101m";

pub fn use_color_stdout() -> bool {
    color_allowed(
        std::io::stdout().is_terminal(),
        std::env::var_os("NO_COLOR").as_deref(),
        std::env::var("TERM").ok().as_deref(),
    )
}

pub fn use_color_stderr() -> bool {
    color_allowed(
        std::io::stderr().is_terminal(),
        std::env::var_os("NO_COLOR").as_deref(),
        std::env::var("TERM").ok().as_deref(),
    )
}

fn color_allowed(is_tty: bool, no_color: Option<&std::ffi::OsStr>, term: Option<&str>) -> bool {
    if !is_tty {
        return false;
    }
    if no_color.is_some_and(|v| !v.is_empty()) {
        return false;
    }
    !matches!(term, Some("dumb"))
}

pub fn brand_header() -> String {
    let ver = env!("CARGO_PKG_VERSION");
    format!(
        "{BRASS}   ╭───╮{RESET}   {BOLD}{CHALK}Aya School CLI{RESET}  {SLATE_BG}{BRASS}{BOLD} v{ver} {RESET}\n\
         {BRASS}   │ ◆ │{RESET}   {MUTED}Teach. Learn. Manage.{RESET}\n\
         {BRASS}   ╰───╯{RESET}   {DIM}aya.shamik.app · AGPL-3.0{RESET}"
    )
}

pub fn status_badge(status: Status, color: bool) -> String {
    if !color {
        return format!("[{}]", status.label());
    }
    match status {
        Status::Pass => format!("{BOLD}{GREEN} PASS {RESET}"),
        Status::Warn => format!("{BOLD}{AMBER} WARN {RESET}"),
        Status::Fail => format!("{BOLD}{RED} FAIL {RESET}"),
    }
}

pub fn bold_chalk(text: &str, color: bool) -> String {
    if color {
        format!("{BOLD}{CHALK}{text}{RESET}")
    } else {
        text.to_string()
    }
}

pub fn muted(text: &str, color: bool) -> String {
    if color {
        format!("{MUTED}{text}{RESET}")
    } else {
        text.to_string()
    }
}

pub fn dim(text: &str, color: bool) -> String {
    if color {
        format!("{DIM}{text}{RESET}")
    } else {
        text.to_string()
    }
}

pub fn brass(text: &str, color: bool) -> String {
    if color {
        format!("{BRASS}{text}{RESET}")
    } else {
        text.to_string()
    }
}

pub fn error_prefix(command: &str, color: bool) -> String {
    if color {
        format!("{BOLD}{RED}error ({command}):{RESET}")
    } else {
        format!("error ({command}):")
    }
}

pub fn summary_line(command: &str, ok: bool, total: usize, color: bool) -> String {
    let rule = "──────────────────────────────────────────────────────";
    if !color {
        let state = if ok { "OK" } else { "FAILED" };
        return format!("aya {command}: {state}");
    }
    let noun = if total == 1 { "check" } else { "checks" };
    if ok {
        format!(
            "  {DIM}{rule}{RESET}\n  {BOLD}{GREEN}● OK{RESET}  {MUTED}All {total} {noun} passed · exit 0{RESET}"
        )
    } else {
        format!(
            "  {DIM}{rule}{RESET}\n  {BOLD}{RED}● Failed{RESET}  {MUTED}aya {command} reported failing checks · exit 1{RESET}"
        )
    }
}

pub fn method_label(method: &str, color: bool) -> String {
    let padded = format!("{method:<7}");
    if !color {
        return padded;
    }
    let tone = match method {
        "GET" => GREEN,
        "POST" => BRASS,
        "PUT" | "PATCH" => AMBER,
        "DELETE" => RED,
        _ => MUTED,
    };
    format!("{BOLD}{tone}{padded}{RESET}")
}

pub fn auth_badge(auth: &str, color: bool) -> String {
    if !color {
        return format!("[{auth}]");
    }
    if auth == "bearer" {
        format!("{BRASS}[bearer]{RESET}")
    } else {
        format!("{GREEN}[{auth}]{RESET}")
    }
}

pub fn next_hint(command: &str, checks: &[Check]) -> Option<&'static str> {
    if command == "doctor"
        && checks
            .iter()
            .any(|c| c.status == Status::Fail && c.name == "env_file")
    {
        return Some("aya up --dir deploy/self-host --ghcr");
    }
    if command == "status" && checks.iter().any(|c| c.status == Status::Fail) {
        return Some("aya up --dir deploy/self-host --ghcr");
    }
    if command == "health"
        && checks
            .iter()
            .any(|c| c.status == Status::Fail && c.name == "api_health")
    {
        return Some("aya status --project aya-selfhost");
    }
    None
}

#[cfg(test)]
mod tests {
    use super::*;
    use std::ffi::OsStr;

    #[test]
    fn color_disabled_for_non_tty_no_color_and_dumb_term() {
        assert!(!color_allowed(false, None, Some("xterm-256color")));
        assert!(!color_allowed(
            true,
            Some(OsStr::new("1")),
            Some("xterm-256color")
        ));
        assert!(!color_allowed(true, None, Some("dumb")));
        assert!(color_allowed(
            true,
            Some(OsStr::new("")),
            Some("xterm-256color")
        ));
        assert!(color_allowed(true, None, Some("xterm-256color")));
    }

    #[test]
    fn plain_helpers_emit_zero_ansi_escapes() {
        assert!(!status_badge(Status::Pass, false).contains('\x1b'));
        assert!(!method_label("GET", false).contains('\x1b'));
        assert!(!auth_badge("bearer", false).contains('\x1b'));
        assert!(!summary_line("health", true, 2, false).contains('\x1b'));
        assert_eq!(summary_line("health", true, 2, false), "aya health: OK");
    }

    #[test]
    fn next_hint_suggests_recovery_command() {
        let missing_env = vec![Check::fail("env_file", "missing")];
        assert_eq!(
            next_hint("doctor", &missing_env),
            Some("aya up --dir deploy/self-host --ghcr")
        );
        let healthy = vec![Check::pass("api_health", "ok")];
        assert_eq!(next_hint("health", &healthy), None);
    }
}
