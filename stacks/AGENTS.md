# Stacks Coding Guide (`stacks/`)

Read root [AGENTS.md](../AGENTS.md) first, then follow the rules for the specific stack you are editing and [STYLE.md](../STYLE.md) for formatting and linting.

## Stack Routing Table

| Stack Path | Layer & Role | Verification Command |
| :--- | :--- | :--- |
| `stacks/db/mysql/` | MySQL 8.4 LTS schema, strict-mode migrations & zero-PII demo seed | Docker boot + migration/seed smoke check |
| `stacks/db/postgres/` | PostgreSQL 18 schema & migrations (Wave 2) | Postgres integration tests |
| `stacks/backend/php/` | PHP 8.4-FPM + Slim 4 HTTP/JSON API | `make check-php` + PHPStan + HTTP smoke tests |
| `stacks/backend/rust/` | Rust Axum/Tonic single-binary API | `make check-rust` |
| `stacks/backend/fastapi/` | FastAPI + `google-genai` API & AI services | `make check-fastapi` |
| `stacks/flutter/` | Flutter 3.44 + Stacked 3.5 + `aya_ui` (Web + Mobile APK/iOS) | `make check-flutter` + `flutter build web` |
| `stacks/web/react/` | React 19 + Vite 8 + Tailwind v4 PWA | `make check-web-react` |
| `stacks/mobile/android-native/` | Native Android (Java 17, SDK 35, Gradle 8.10+) | `make check-android` + Android Lint |

## Universal Stack Guardrails

1. **Pure HTTP/JSON Decoupling (`AYA_API_BASE_URL`):** Clients (`flutter`, `web/react`, `mobile/android-native`) must never hardcode backend hostnames or backend-specific hacks; route all calls through `AYA_API_BASE_URL` matching `spec/openapi/`.
2. **Layer Boundaries & Semantic Design Tokens:** Keep transport clients out of UI views. Use semantic theme tokens (`DESIGN.md`, `aya_ui`, CSS variables) rather than scattered raw hex colors, with designed empty states and skeleton loaders on data screens.
3. **Zero PII & Zero Secret Leakage:** Never log credentials, tokens, OTPs, or student PII. Ban raw `console.*` / `print()` in production client code and disable raw SQL/stack-trace error output in production backends.
4. **Parameterized SQL & Guard Clauses:** All database writes and queries must use parameterized prepared statements and early-return guard validation at trust boundaries.
