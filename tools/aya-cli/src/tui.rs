use std::io::{self, IsTerminal};
use std::path::{Path, PathBuf};
use std::sync::mpsc::{self, Receiver, TryRecvError};
use std::thread;
use std::time::Duration;

use crossterm::event::{self, Event, KeyCode, KeyEventKind};
use crossterm::execute;
use crossterm::terminal::{
    EnterAlternateScreen, LeaveAlternateScreen, disable_raw_mode, enable_raw_mode,
};
use ratatui::backend::CrosstermBackend;
use ratatui::layout::{Constraint, Direction, Layout};
use ratatui::style::{Color, Modifier, Style};
use ratatui::text::{Line, Span};
use ratatui::widgets::{Block, Borders, List, ListItem, ListState, Paragraph, Tabs, Wrap};
use ratatui::{Frame, Terminal};

use crate::api::{self, TuiApiEntry};
use crate::doctor;
use crate::health;
use crate::report::{EXIT_OK, Report, Status, emit_usage_error};
use crate::status;

// Aya Chalk & Timber palette (matching style.rs and site/src/index.css).
const SLATEBOARD: Color = Color::Rgb(31, 54, 43); // #1F362B
const CHALK: Color = Color::Rgb(245, 239, 230); // #F5EFE6
const BRASS: Color = Color::Rgb(216, 165, 117); // #D8A575
const MUTED: Color = Color::Rgb(140, 153, 144);
const GREEN: Color = Color::Rgb(111, 207, 151);
const AMBER: Color = Color::Rgb(242, 201, 76);
const RED: Color = Color::Rgb(235, 111, 101);

#[derive(Debug, Clone, Copy, PartialEq, Eq)]
enum Tab {
    Health,
    Stack,
    Api,
}

impl Tab {
    fn index(self) -> usize {
        match self {
            Self::Health => 0,
            Self::Stack => 1,
            Self::Api => 2,
        }
    }

    fn next(self) -> Self {
        match self {
            Self::Health => Self::Stack,
            Self::Stack => Self::Api,
            Self::Api => Self::Health,
        }
    }
}

struct RefreshSnapshot {
    health_report: Option<Report>,
    doctor_report: Report,
    status_report: Option<Report>,
}

fn restore_terminal() {
    let _ = disable_raw_mode();
    let _ = execute!(io::stdout(), LeaveAlternateScreen);
}

struct TerminalGuard;

impl Drop for TerminalGuard {
    fn drop(&mut self) {
        restore_terminal();
    }
}

struct AppState {
    tab: Tab,
    url: Option<String>,
    project: String,
    dir: Option<PathBuf>,
    external_db: bool,
    health_report: Option<Report>,
    doctor_report: Option<Report>,
    status_report: Option<Report>,
    refresh_rx: Option<Receiver<RefreshSnapshot>>,
    api_entries: Vec<TuiApiEntry>,
    api_state: ListState,
    search: String,
    searching: bool,
    detail_text: String,
}

impl AppState {
    fn new(url: Option<String>, project: String, dir: Option<PathBuf>, external_db: bool) -> Self {
        let api_entries = api::tui_list_operations("");
        let mut api_state = ListState::default();
        if !api_entries.is_empty() {
            api_state.select(Some(0));
        }
        let mut state = Self {
            tab: if url.is_some() { Tab::Health } else { Tab::Api },
            url,
            project,
            dir,
            external_db,
            health_report: None,
            doctor_report: None,
            status_report: None,
            refresh_rx: None,
            api_entries,
            api_state,
            search: String::new(),
            searching: false,
            detail_text: String::new(),
        };
        state.update_detail();
        state.start_refresh();
        state
    }

    fn start_refresh(&mut self) {
        if self.refresh_rx.is_some() {
            return;
        }
        let (tx, rx) = mpsc::channel();
        let url = self.url.clone();
        let project = self.project.clone();
        let dir = self.dir.clone();
        let external_db = self.external_db;
        thread::spawn(move || {
            let health_report = url
                .as_deref()
                .and_then(|u| health::run_health(u, 8, 0).ok());
            let doctor_report = doctor::run_doctor(dir.as_deref(), external_db);
            let status_report = status::run_status(&project, external_db).ok();
            let _ = tx.send(RefreshSnapshot {
                health_report,
                doctor_report,
                status_report,
            });
        });
        self.refresh_rx = Some(rx);
    }

    fn poll_refresh(&mut self) {
        let Some(ref rx) = self.refresh_rx else {
            return;
        };
        match rx.try_recv() {
            Ok(snap) => {
                self.health_report = snap.health_report;
                self.doctor_report = Some(snap.doctor_report);
                self.status_report = snap.status_report;
                self.refresh_rx = None;
            }
            Err(TryRecvError::Disconnected) => {
                self.refresh_rx = None;
            }
            Err(TryRecvError::Empty) => {}
        }
    }

    fn is_refreshing(&self) -> bool {
        self.refresh_rx.is_some()
    }

    fn apply_search(&mut self) {
        self.api_entries = api::tui_list_operations(&self.search);
        if self.api_entries.is_empty() {
            self.api_state.select(None);
        } else {
            self.api_state.select(Some(0));
        }
        self.update_detail();
    }

    fn move_selection(&mut self, delta: isize) {
        let len = self.api_entries.len();
        if len == 0 {
            return;
        }
        let cur = self.api_state.selected().unwrap_or(0) as isize;
        let next = (cur + delta).clamp(0, (len as isize) - 1) as usize;
        self.api_state.select(Some(next));
        self.update_detail();
    }

    fn update_detail(&mut self) {
        let Some(idx) = self.api_state.selected() else {
            self.detail_text = "No matching OpenAPI operations.".to_string();
            return;
        };
        let Some(entry) = self.api_entries.get(idx) else {
            self.detail_text = String::new();
            return;
        };
        self.detail_text = api::tui_describe(&entry.operation_id)
            .unwrap_or_else(|| "Unable to load operation details.".to_string());
    }
}

pub fn run_tui(
    url: Option<&str>,
    project: &str,
    dir: Option<&Path>,
    external_db: bool,
    json: bool,
) -> i32 {
    if json {
        return emit_usage_error(
            "tui",
            "aya tui is interactive; --json is not supported",
            true,
        );
    }
    if !io::stdout().is_terminal() {
        return emit_usage_error(
            "tui",
            "aya tui requires an interactive terminal (TTY)",
            false,
        );
    }

    let resolved_url = url
        .map(str::trim)
        .filter(|s| !s.is_empty())
        .map(str::to_string)
        .or_else(|| {
            std::env::var("AYA_API_BASE_URL")
                .ok()
                .map(|s| s.trim().to_string())
                .filter(|s| !s.is_empty())
        });

    let prev_hook = std::panic::take_hook();
    std::panic::set_hook(Box::new(move |info| {
        restore_terminal();
        prev_hook(info);
    }));

    if let Err(err) = enable_raw_mode() {
        return emit_usage_error("tui", &format!("failed to enable raw mode: {err}"), false);
    }
    let _guard = TerminalGuard;
    if let Err(err) = execute!(io::stdout(), EnterAlternateScreen) {
        return emit_usage_error("tui", &format!("failed to open alt screen: {err}"), false);
    }

    let backend = CrosstermBackend::new(io::stdout());
    let mut terminal = match Terminal::new(backend) {
        Ok(t) => t,
        Err(err) => {
            return emit_usage_error("tui", &format!("failed to init terminal: {err}"), false);
        }
    };

    let mut state = AppState::new(
        resolved_url,
        project.to_string(),
        dir.map(Path::to_path_buf),
        external_db,
    );

    loop {
        state.poll_refresh();
        if let Err(err) = terminal.draw(|f| draw_ui(f, &mut state)) {
            return emit_usage_error("tui", &format!("draw error: {err}"), false);
        }

        let Ok(ready) = event::poll(Duration::from_millis(120)) else {
            break;
        };
        if !ready {
            continue;
        }
        let Ok(Event::Key(key)) = event::read() else {
            continue;
        };
        if key.kind != KeyEventKind::Press {
            continue;
        }

        if state.searching {
            match key.code {
                KeyCode::Esc | KeyCode::Enter => {
                    state.searching = false;
                    state.apply_search();
                }
                KeyCode::Backspace => {
                    state.search.pop();
                    state.apply_search();
                }
                KeyCode::Char(c) => {
                    state.search.push(c);
                    state.apply_search();
                }
                _ => {}
            }
            continue;
        }

        match key.code {
            KeyCode::Char('q') | KeyCode::Esc => break,
            KeyCode::Char('1') => state.tab = Tab::Health,
            KeyCode::Char('2') => state.tab = Tab::Stack,
            KeyCode::Char('3') => state.tab = Tab::Api,
            KeyCode::Tab => state.tab = state.tab.next(),
            KeyCode::Char('r') => state.start_refresh(),
            KeyCode::Char('/') => {
                state.tab = Tab::Api;
                state.searching = true;
            }
            KeyCode::Down | KeyCode::Char('j') if state.tab == Tab::Api => {
                state.move_selection(1);
            }
            KeyCode::Up | KeyCode::Char('k') if state.tab == Tab::Api => {
                state.move_selection(-1);
            }
            _ => {}
        }
    }

    EXIT_OK
}

fn draw_ui(frame: &mut Frame<'_>, state: &mut AppState) {
    let layout = Layout::default()
        .direction(Direction::Vertical)
        .constraints([
            Constraint::Length(3),
            Constraint::Min(8),
            Constraint::Length(1),
        ])
        .split(frame.area());

    let titles = [" 1 Health ", " 2 Stack ", " 3 API Explorer "];
    let tabs = Tabs::new(titles)
        .block(
            Block::default()
                .borders(Borders::ALL)
                .border_style(Style::default().fg(BRASS))
                .style(Style::default().bg(SLATEBOARD))
                .title(Span::styled(
                    format!(" ◆ Aya School CLI v{} ", env!("CARGO_PKG_VERSION")),
                    Style::default().fg(CHALK).add_modifier(Modifier::BOLD),
                )),
        )
        .select(state.tab.index())
        .style(Style::default().fg(MUTED))
        .highlight_style(Style::default().fg(BRASS).add_modifier(Modifier::BOLD));
    frame.render_widget(tabs, layout[0]);

    match state.tab {
        Tab::Health => draw_health(frame, layout[1], state),
        Tab::Stack => draw_stack(frame, layout[1], state),
        Tab::Api => draw_api(frame, layout[1], state),
    }

    let footer_text = if state.searching {
        format!(" Filter: {}_  (Enter/Esc done)", state.search)
    } else if state.is_refreshing() {
        " Refreshing checks in background...  Tab/1-3 switch · ↑↓/jk move · / search · q quit"
            .to_string()
    } else {
        " Tab/1-3 switch · ↑↓/jk move · / search API · r refresh · q quit".to_string()
    };
    frame.render_widget(
        Paragraph::new(footer_text).style(Style::default().fg(MUTED)),
        layout[2],
    );
}

fn draw_health(frame: &mut Frame<'_>, area: ratatui::layout::Rect, state: &AppState) {
    let mut lines = Vec::new();
    match (&state.url, &state.health_report) {
        (None, _) => {
            lines.push(Line::from(Span::styled(
                "No --url provided (and AYA_API_BASE_URL is unset).",
                Style::default().fg(AMBER),
            )));
            lines.push(Line::from(Span::styled(
                "Launch with: aya tui --url https://aya.shamik.app",
                Style::default().fg(BRASS),
            )));
        }
        (Some(url), Some(report)) => {
            lines.push(Line::from(vec![
                Span::styled("Target: ", Style::default().fg(MUTED)),
                Span::styled(
                    url.as_str(),
                    Style::default().fg(CHALK).add_modifier(Modifier::BOLD),
                ),
            ]));
            lines.push(Line::from(""));
            lines.extend(report_lines(report));
        }
        (Some(url), None) if state.is_refreshing() => {
            lines.push(Line::from(Span::styled(
                format!("Probing {url}..."),
                Style::default().fg(BRASS),
            )));
        }
        (Some(url), None) => {
            lines.push(Line::from(Span::styled(
                format!("Failed to probe {url}."),
                Style::default().fg(RED),
            )));
        }
    }

    let block = Block::default()
        .borders(Borders::ALL)
        .border_style(Style::default().fg(MUTED))
        .title(Span::styled(" Health ", Style::default().fg(CHALK)));
    frame.render_widget(
        Paragraph::new(lines)
            .block(block)
            .wrap(Wrap { trim: false }),
        area,
    );
}

fn draw_stack(frame: &mut Frame<'_>, area: ratatui::layout::Rect, state: &AppState) {
    let cols = Layout::default()
        .direction(Direction::Horizontal)
        .constraints([Constraint::Percentage(50), Constraint::Percentage(50)])
        .split(area);

    let doctor_lines = state.doctor_report.as_ref().map_or_else(
        || {
            vec![Line::from(Span::styled(
                "Running doctor checks...",
                Style::default().fg(BRASS),
            ))]
        },
        report_lines,
    );
    let status_lines = state.status_report.as_ref().map_or_else(
        || {
            let msg = if state.is_refreshing() {
                "Loading container status..."
            } else {
                "Docker status unavailable."
            };
            vec![Line::from(Span::styled(msg, Style::default().fg(AMBER)))]
        },
        report_lines,
    );

    frame.render_widget(
        Paragraph::new(doctor_lines)
            .block(
                Block::default()
                    .borders(Borders::ALL)
                    .border_style(Style::default().fg(MUTED))
                    .title(Span::styled(
                        if state.external_db {
                            " Host & .env (external-db) "
                        } else {
                            " Host & .env (doctor) "
                        },
                        Style::default().fg(CHALK),
                    )),
            )
            .wrap(Wrap { trim: false }),
        cols[0],
    );
    frame.render_widget(
        Paragraph::new(status_lines)
            .block(
                Block::default()
                    .borders(Borders::ALL)
                    .border_style(Style::default().fg(MUTED))
                    .title(Span::styled(
                        format!(" Containers ({}) ", state.project),
                        Style::default().fg(CHALK),
                    )),
            )
            .wrap(Wrap { trim: false }),
        cols[1],
    );
}

fn draw_api(frame: &mut Frame<'_>, area: ratatui::layout::Rect, state: &mut AppState) {
    let cols = Layout::default()
        .direction(Direction::Horizontal)
        .constraints([Constraint::Percentage(52), Constraint::Percentage(48)])
        .split(area);

    let items: Vec<ListItem<'_>> = state
        .api_entries
        .iter()
        .map(|entry| {
            let method_color = match entry.method.as_str() {
                "GET" => GREEN,
                "POST" => BRASS,
                "DELETE" => RED,
                _ => AMBER,
            };
            ListItem::new(Line::from(vec![
                Span::styled(
                    format!("{:<7}", entry.method),
                    Style::default()
                        .fg(method_color)
                        .add_modifier(Modifier::BOLD),
                ),
                Span::styled(entry.operation_id.as_str(), Style::default().fg(CHALK)),
            ]))
        })
        .collect();

    let title = if state.search.is_empty() {
        format!(" OpenAPI ({}) ", state.api_entries.len())
    } else {
        format!(
            " OpenAPI ({}) — filter: {} ",
            state.api_entries.len(),
            state.search
        )
    };
    let list = List::new(items)
        .block(
            Block::default()
                .borders(Borders::ALL)
                .border_style(Style::default().fg(MUTED))
                .title(Span::styled(title, Style::default().fg(CHALK))),
        )
        .highlight_style(
            Style::default()
                .bg(SLATEBOARD)
                .fg(BRASS)
                .add_modifier(Modifier::BOLD),
        )
        .highlight_symbol("▸ ");
    frame.render_stateful_widget(list, cols[0], &mut state.api_state);

    let detail = Paragraph::new(state.detail_text.as_str())
        .block(
            Block::default()
                .borders(Borders::ALL)
                .border_style(Style::default().fg(MUTED))
                .title(Span::styled(" Details ", Style::default().fg(BRASS))),
        )
        .style(Style::default().fg(CHALK))
        .wrap(Wrap { trim: false });
    frame.render_widget(detail, cols[1]);
}

fn report_lines(report: &Report) -> Vec<Line<'static>> {
    report
        .checks
        .iter()
        .map(|c| {
            let (badge, fg) = match c.status {
                Status::Pass => ("PASS", GREEN),
                Status::Warn => ("WARN", AMBER),
                Status::Fail => ("FAIL", RED),
            };
            let mut spans = vec![
                Span::styled(
                    format!(" {badge} "),
                    Style::default().fg(fg).add_modifier(Modifier::BOLD),
                ),
                Span::styled(
                    format!("{}  ", c.name),
                    Style::default().fg(CHALK).add_modifier(Modifier::BOLD),
                ),
                Span::styled(c.detail.clone(), Style::default().fg(MUTED)),
            ];
            if let Some(ms) = c.latency_ms {
                spans.push(Span::styled(
                    format!("  {ms}ms"),
                    Style::default().fg(BRASS),
                ));
            }
            Line::from(spans)
        })
        .collect()
}

#[cfg(test)]
mod tests {
    use super::*;
    use crate::report::EXIT_USAGE;

    #[test]
    fn tui_rejects_json_flag() {
        assert_eq!(run_tui(None, "aya-selfhost", None, false, true), EXIT_USAGE);
    }
}
