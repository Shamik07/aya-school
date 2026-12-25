mod api;
mod doctor;
mod health;
mod net;
mod ops;
mod report;
mod status;
mod style;
mod tui;

use std::path::PathBuf;
use std::process::ExitCode;

use clap::{CommandFactory, FromArgMatches, Parser, Subcommand};
use clap_complete::{Shell, generate};

const VERSION_WITH_SPEC: &str = concat!(
    env!("CARGO_PKG_VERSION"),
    " (spec ",
    env!("AYA_SPEC_VERSION"),
    " #",
    env!("AYA_SPEC_HASH"),
    ")"
);

#[derive(Debug, Parser)]
#[command(
    name = "aya",
    version = VERSION_WITH_SPEC,
    about = "Operator and AI-agent CLI for Aya self-hosting and OpenAPI discovery"
)]
struct Cli {
    /// Emit machine-readable JSON on stdout
    #[arg(long, global = true)]
    json: bool,

    #[command(subcommand)]
    command: Commands,
}

#[derive(Debug, Subcommand)]
enum Commands {
    /// Run strictly read-only host and .env diagnostics
    Doctor {
        /// Path to deploy/self-host directory
        #[arg(long)]
        dir: Option<PathBuf>,
        /// Validate against external managed MySQL requirements
        #[arg(long)]
        external_db: bool,
    },
    /// Probe /api/v1/health and /app/ endpoints
    Health {
        /// Base URL of the Aya server (or set AYA_API_BASE_URL)
        #[arg(long, alias = "base-url")]
        url: Option<String>,
        /// Per-request timeout in seconds
        #[arg(long, default_value_t = 10)]
        timeout_secs: u64,
        /// Retry window in seconds with exponential backoff and jitter
        #[arg(long, default_value_t = 0)]
        wait_secs: u64,
    },
    /// Inspect Docker Compose container status for an Aya project
    Status {
        /// Docker Compose project name
        #[arg(long, default_value = "aya-selfhost")]
        project: String,
        /// Tolerate missing local mysql container
        #[arg(long)]
        external_db: bool,
    },
    /// Discover and call Aya OpenAPI endpoints
    Api {
        #[command(subcommand)]
        subcommand: ApiCommands,
    },
    /// Bootstrap or update Aya self-host stack via setup.sh and verify health
    Up {
        /// Path to deploy/self-host directory
        #[arg(long)]
        dir: Option<PathBuf>,
        /// Use pre-built GHCR images (includes bundled /app/ Web UI)
        #[arg(long)]
        ghcr: bool,
        /// Use external managed MySQL 8.4 (requires pre-populated .env)
        #[arg(long)]
        external_db: bool,
        /// Configure AYA_DOMAIN (bare RFC-1123 hostname or :port)
        #[arg(long)]
        domain: Option<String>,
        /// Enable AYA_SEED_DEMO=true (requires non-production AYA_ENV or --allow-prod-demo)
        #[arg(long)]
        with_demo: bool,
        /// Explicitly allow --with-demo when effective AYA_ENV=production
        #[arg(long)]
        allow_prod_demo: bool,
        /// Health wait timeout in seconds after setup.sh completes
        #[arg(long, default_value_t = 60)]
        wait_secs: u64,
        /// Print planned setup.sh invocation and target health URL without disk writes
        #[arg(long)]
        dry_run: bool,
    },
    /// Run idempotent SQL migrations via migrate.sh
    Migrate {
        /// Path to deploy/self-host directory
        #[arg(long)]
        dir: Option<PathBuf>,
        /// Report pending/applied migrations without modifying the database
        #[arg(long)]
        dry_run: bool,
        /// Run migrations against external managed MySQL
        #[arg(long)]
        external_db: bool,
    },
    /// Export local MySQL database + DMS archive via export-school.sh
    Export {
        /// Path to deploy/self-host directory
        #[arg(long)]
        dir: Option<PathBuf>,
    },
    /// Restore a school export archive via restore-school.sh
    Restore {
        /// Path to deploy/self-host directory
        #[arg(long)]
        dir: Option<PathBuf>,
        /// Path to aya-export-*.tar.gz archive
        archive: PathBuf,
        /// Confirm destructive overwrite of database and DMS files
        #[arg(long)]
        yes: bool,
    },
    /// Reset demo school_id=1 data via reset-demo-school.sh
    ResetDemo {
        /// Path to deploy/self-host directory
        #[arg(long)]
        dir: Option<PathBuf>,
        /// Confirm demo seed replay (sets AYA_ALLOW_DEMO_RESET=true on child only)
        #[arg(long)]
        confirm: bool,
        /// Explicitly allow reset-demo when effective AYA_ENV=production
        #[arg(long)]
        allow_prod_demo: bool,
    },
    /// Open interactive Chalk & Timber dashboard (Health, Stack, API Explorer)
    Tui {
        /// Optional base URL to monitor (or set AYA_API_BASE_URL)
        #[arg(long, alias = "base-url")]
        url: Option<String>,
        /// Docker Compose project name
        #[arg(long, default_value = "aya-selfhost")]
        project: String,
        /// Path to deploy/self-host directory
        #[arg(long)]
        dir: Option<PathBuf>,
        /// Validate against external managed MySQL requirements
        #[arg(long)]
        external_db: bool,
    },
    /// Generate shell completions (bash, zsh, fish, powershell, elvish)
    Completions {
        /// Target shell
        shell: Shell,
    },
}

#[derive(Debug, Subcommand)]
enum ApiCommands {
    /// List operations from the embedded OpenAPI 3.1 contract
    List {
        /// Filter by exact OpenAPI tag (case-insensitive)
        #[arg(long)]
        tag: Option<String>,
        /// Filter by HTTP method (GET, POST, ...)
        #[arg(long)]
        method: Option<String>,
        /// Substring search across operationId, path, summary, and tags
        #[arg(long)]
        search: Option<String>,
    },
    /// Describe parameters, request schema, and resolved responses for an operation
    Describe {
        /// OpenAPI operationId (e.g. getHealth, login, updateSchoolClass)
        operation_id: String,
    },
    /// Call an OpenAPI operation with SSRF, auth, path, and size guards
    Call {
        /// OpenAPI operationId
        operation_id: String,
        /// Server base URL (or set AYA_API_BASE_URL)
        #[arg(long, alias = "url")]
        base_url: Option<String>,
        /// Path parameter substitution (KEY=VALUE)
        #[arg(long = "param")]
        params: Vec<String>,
        /// Query parameter (KEY=VALUE)
        #[arg(long = "query")]
        queries: Vec<String>,
        /// Request header declared in operation header_params (KEY=VALUE)
        #[arg(long = "header")]
        headers: Vec<String>,
        /// JSON request body: inline JSON, @file, or - for stdin
        #[arg(long)]
        body: Option<String>,
        /// Multipart form field (KEY=VALUE or KEY=@file, up to 10 MiB total)
        #[arg(long = "form")]
        forms: Vec<String>,
        /// Save binary (or 2xx) response body to a file path (up to 25 MiB)
        #[arg(long)]
        out: Option<PathBuf>,
        /// Allow --out to overwrite an existing file
        #[arg(long)]
        force: bool,
        /// Environment variable holding Bearer token
        #[arg(long, default_value = "AYA_TOKEN")]
        token_env: String,
        /// Allow plaintext http:// for authenticated or credential calls on non-loopback hosts
        #[arg(long)]
        allow_insecure_http: bool,
        /// Print redacted request details with zero network calls
        #[arg(long)]
        dry_run: bool,
        /// Request timeout in seconds
        #[arg(long, default_value_t = 15)]
        timeout_secs: u64,
    },
}

fn main() -> ExitCode {
    let mut cmd = Cli::command();
    if style::use_color_stdout() {
        cmd = cmd.before_help(style::brand_header());
    }
    let matches = cmd.get_matches();
    let cli = match Cli::from_arg_matches(&matches) {
        Ok(cli) => cli,
        Err(err) => err.exit(),
    };
    let json = cli.json;
    let code = match cli.command {
        Commands::Doctor { dir, external_db } => {
            let report = doctor::run_doctor(dir.as_deref(), external_db);
            report.print(json);
            report.exit_code()
        }
        Commands::Health {
            url,
            timeout_secs,
            wait_secs,
        } => {
            let resolved_url = match url.or_else(|| std::env::var("AYA_API_BASE_URL").ok()) {
                Some(u) if !u.trim().is_empty() => u,
                _ => {
                    return ExitCode::from(
                        u8::try_from(report::emit_usage_error(
                            "health",
                            "missing --url (or AYA_API_BASE_URL env var)",
                            json,
                        ))
                        .unwrap_or(2),
                    );
                }
            };
            match health::run_health(&resolved_url, timeout_secs, wait_secs) {
                Ok(report) => {
                    report.print(json);
                    report.exit_code()
                }
                Err(err) => report::emit_usage_error("health", &err.to_string(), json),
            }
        }
        Commands::Status {
            project,
            external_db,
        } => match status::run_status(&project, external_db) {
            Ok(report) => {
                report.print(json);
                report.exit_code()
            }
            Err(err) => report::emit_usage_error("status", &err.to_string(), json),
        },
        Commands::Api { subcommand } => match subcommand {
            ApiCommands::List {
                tag,
                method,
                search,
            } => api::run_list(tag.as_deref(), method.as_deref(), search.as_deref(), json),
            ApiCommands::Describe { operation_id } => api::run_describe(&operation_id, json),
            ApiCommands::Call {
                operation_id,
                base_url,
                params,
                queries,
                headers,
                body,
                forms,
                out,
                force,
                token_env,
                allow_insecure_http,
                dry_run,
                timeout_secs,
            } => api::run_call(&api::CallArgs {
                operation_id,
                base_url,
                params,
                queries,
                headers,
                body,
                forms,
                out,
                force,
                token_env,
                allow_insecure_http,
                dry_run,
                timeout_secs,
                json,
            }),
        },
        Commands::Up {
            dir,
            ghcr,
            external_db,
            domain,
            with_demo,
            allow_prod_demo,
            wait_secs,
            dry_run,
        } => match ops::run_up(&ops::UpArgs {
            dir,
            ghcr,
            external_db,
            domain,
            with_demo,
            allow_prod_demo,
            wait_secs,
            dry_run,
        }) {
            Ok(report) => {
                report.print(json);
                report.exit_code()
            }
            Err(err) => report::emit_usage_error("up", &err.to_string(), json),
        },
        Commands::Migrate {
            dir,
            dry_run,
            external_db,
        } => match ops::run_migrate(dir.as_deref(), dry_run, external_db) {
            Ok(report) => {
                report.print(json);
                report.exit_code()
            }
            Err(err) => report::emit_usage_error("migrate", &err.to_string(), json),
        },
        Commands::Export { dir } => match ops::run_export(dir.as_deref()) {
            Ok(report) => {
                report.print(json);
                report.exit_code()
            }
            Err(err) => report::emit_usage_error("export", &err.to_string(), json),
        },
        Commands::Restore { dir, archive, yes } => {
            match ops::run_restore(dir.as_deref(), &archive, yes) {
                Ok(report) => {
                    report.print(json);
                    report.exit_code()
                }
                Err(err) => report::emit_usage_error("restore", &err.to_string(), json),
            }
        }
        Commands::ResetDemo {
            dir,
            confirm,
            allow_prod_demo,
        } => match ops::run_reset_demo(dir.as_deref(), confirm, allow_prod_demo) {
            Ok(report) => {
                report.print(json);
                report.exit_code()
            }
            Err(err) => report::emit_usage_error("reset-demo", &err.to_string(), json),
        },
        Commands::Tui {
            url,
            project,
            dir,
            external_db,
        } => tui::run_tui(url.as_deref(), &project, dir.as_deref(), external_db, json),
        Commands::Completions { shell } => {
            let mut cmd = Cli::command();
            generate(shell, &mut cmd, "aya", &mut std::io::stdout());
            report::EXIT_OK
        }
    };

    ExitCode::from(u8::try_from(code).unwrap_or(1))
}
