# `aya` CLI (`tools/aya-cli`)

Single-binary operator and AI-agent CLI for Aya self-hosting diagnostics, lifecycle orchestration, and progressive OpenAPI 3.1 discovery.

Licensed under `AGPL-3.0-only`.

## Install

### Pre-Built Binary (Zero Rust Required)

Once an `aya-cli-v*` release tag is published via `.github/workflows/release-cli.yml`:

```sh
# macOS / Linux (verifies SHA-256 checksum automatically)
curl -fsSL https://aya.shamik.app/install.sh | sh
```

```powershell
# Windows (PowerShell)
irm https://aya.shamik.app/install.ps1 | iex
```

Optional overrides: `AYA_VERSION=aya-cli-v0.3.1` and `AYA_INSTALL_DIR=$HOME/.local/bin`.

### From Source (Local Checkout)

```sh
cargo install --path tools/aya-cli --locked
aya --help
```

### Publishing a Release

```sh
git tag aya-cli-v0.3.1
git push origin aya-cli-v0.3.1
```

GitHub Actions cross-compiles 5 targets (`aarch64-apple-darwin`, `x86_64-apple-darwin`, `x86_64-unknown-linux-musl`, `aarch64-unknown-linux-musl`, `x86_64-pc-windows-msvc`), publishes archives + `SHA256SUMS.txt` + installers to GitHub Releases.

## Terminal Styling (`NO_COLOR` & Agent Safety)

Interactive TTY sessions render Aya's **Chalk & Timber** palette (`#D8A575` brass crest, colored `PASS`/`WARN`/`FAIL` badges, colored HTTP methods, and `Next →` hints). Styling automatically turns off when stdout is piped, `--json` is passed, `TERM=dumb`, or `NO_COLOR` is set to any non-empty value.

## Build & Verify

```sh
make check-aya-cli
# or directly:
cd tools/aya-cli && cargo build --release --locked
```

## Global Flags & Exit Codes

- `--json` (global): emit strictly one valid JSON payload on `stdout` (progress and child script logs go to `stderr`).
- Exit codes:
  - `0`: success (`ok: true`, including `warn` checks)
  - `1`: operational or HTTP/API failure (`ok: false`, `4xx`/`5xx`, binary declined, oversized JSON, non-JSON HTML response)
  - `2`: invalid CLI arguments, SSRF/URL rejection, missing confirmation (`--yes` / `--confirm`), plaintext `http://` Bearer refusal, or invalid path/header/body input

## Environment Variables

- `AYA_API_BASE_URL`: default base URL for `aya api call` when `--base-url` is omitted (trailing `/api/v1/health`, `/api/v1`, or `/app` is normalized automatically).
- `AYA_TOKEN`: default Bearer token env var for `aya api call` (override variable name via `--token-env <NAME>`). Tokens are never passed on CLI argv.

## `Report` JSON Envelope

`doctor`, `health`, `status`, `up`, `migrate`, `export`, `restore`, and `reset-demo` emit:

```json
{
  "command": "health",
  "ok": true,
  "checks": [
    {
      "name": "api_health",
      "status": "pass",
      "detail": "service=aya-php db=ok version=1.0.0",
      "latency_ms": 42
    }
  ]
}
```

- `status`: `"pass" | "warn" | "fail"`
- `ok`: `!checks.iter().any(|c| c.status == "fail")` (`"warn"` keeps `ok: true` and exits `0`).

## `aya api` JSON Payloads

Unlike `Report` commands, `aya api` subcommands emit OpenAPI-oriented JSON payloads under `--json`:

- `aya api list [--tag <tag>] [--method <METHOD>] [--search <text>] [--json]` -> JSON array of `{ "operation_id", "method", "path", "auth", "tags", "summary" }`.
- `aya api describe <operationId> [--json]` -> JSON object `{ "operation_id", "method", "path", "auth", "tags", "summary", "content_type", "path_params", "query_params", "header_params", "request_body_schema", "responses" }` with `#/components/...` `$ref`s resolved (recursion-stack cycle guard at depth 8).
- `aya api call <operationId> ... [--dry-run] [--json]`:
  - `--dry-run` -> `{ "dry_run": true, "operation_id", "method", "url", "headers", "body_bytes", "body" }` (`Authorization` redacted as `Bearer <redacted>`).
  - JSON response -> `{ "status", "ok", "content_type", "body" }` (`204`/`304`/empty -> `"body": null`).
  - Binary `Content-Type` declined before draining -> `{ "status", "ok": false, "content_type", "content_length", "binary_declined": true }` (exit `1`).
  - Non-JSON / HTML response -> `{ "status", "ok": false, "content_type", "body_preview" }` (control-stripped, max 512 chars, exit `1`).

## Commands

| Command | Purpose |
| --- | --- |
| `aya doctor [--dir <path>] [--external-db] [--json]` | Strictly read-only Docker Compose, `.env` permissions (`0600`), required keys, `AYA_AUTH_SECRET >= 32` bytes, and `AYA_ENV` / `AYA_SEED_DEMO` checks |
| `aya health --url <base> [--timeout-secs 10] [--wait-secs 0] [--json]` | Probes `/api/v1/health` (`HealthResponse`) and `/app/` (`503` -> `warn`), with SSRF protection and exponential backoff + jitter |
| `aya status [--project aya-selfhost] [--external-db] [--json]` | Runs `docker compose -p <project> ps --format json` and projects `{name, state, health, ports}` |
| `aya api call <opId> [--base-url <url>] [--body <json\|@file\|->] [--form <k=v\|k=@file>] [--out <file> [--force]]` | Guarded HTTP calls against the indexed `spec/openapi/aya-v1.yaml` (incl. `multipart/form-data` up to 10 MiB and binary downloads up to 25 MiB) |
| `aya up [--dir <path>] [--ghcr] [--external-db] [--domain <host>] [--with-demo] [--allow-prod-demo] [--wait-secs 60] [--dry-run] [--json]` | Read-only pre-flight + delegates `.env`/Compose/migrations to `deploy/self-host/setup.sh` + post-boot health wait |
| `aya migrate [--dir <path>] [--dry-run] [--external-db] [--json]` | Thin wrapper around `deploy/self-host/migrate.sh` |
| `aya export [--dir <path>] [--json]` | Thin wrapper around `deploy/self-host/export-school.sh` |
| `aya restore [--dir <path>] <archive> [--yes] [--json]` | Canonicalizes `<archive>`, requires `--yes`, and delegates to `deploy/self-host/restore-school.sh` |
| `aya reset-demo [--dir <path>] [--confirm] [--allow-prod-demo] [--json]` | Requires `--confirm` (removes `AYA_ALLOW_DEMO_RESET` otherwise), fails closed under `AYA_ENV=production` without `--allow-prod-demo`, and delegates to `deploy/self-host/reset-demo-school.sh` |
| `aya tui [--url <base>] [--project aya-selfhost] [--dir <path>] [--external-db]` | Interactive Chalk & Timber Ratatui dashboard (`1 Health`, `2 Stack`, `3 API Explorer`) with non-blocking background refresh |
| `aya completions <bash\|zsh\|fish\|powershell\|elvish>` | Prints shell completion script to stdout |

## v0.3 Highlights

- Chalk & Timber PTY styling on `aya api describe` with aligned parameter tables.
- `--form k=v` / `k=@file` RFC 7578 `multipart/form-data` uploads (10 MiB cap, sensitive field redaction on `--dry-run`).
- `--out <file>` / `--force` atomic binary downloads (25 MiB cap, refuses non-2xx and accidental overwrite).
- `AYA_ENV=production` fail-closed guard on `aya reset-demo --confirm` (override with `--allow-prod-demo`).
- Interactive Ratatui `aya tui` dashboard (Health, Stack, API Explorer with live `/` search).
