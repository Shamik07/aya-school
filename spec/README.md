# Aya Specification & Conformance (`spec/`)

Single source of truth decoupling every Aya Backend (`php`, `rust`, `fastapi`) from every Aya Web & Mobile Client (`flutter-web`, `react`, `android-native`, `flutter-mobile`).

- `spec/CONTRACT_AND_ENV.md` — Canonical `AYA_API_BASE_URL` semantics, backend/deploy env vars, CORS policy, error envelope, session/tenant invariants, and synthetic test fixture constants.
- `spec/openapi/` — Shared OpenAPI 3.1 HTTP/JSON contracts (`aya-v1.yaml`). Every client talks strictly to `AYA_API_BASE_URL` using these routes and payload schemas.
- `spec/conformance/` — Black-box HTTP conformance tests runnable against any `AYA_API_BASE_URL` (`bun test spec/conformance/aya-v1-conformance.test.ts`).
- `spec/ui-flows/` — End-to-end user journey checklists verifying 1:1 parity across Web and Mobile implementations (`wave1-core-slice.md`).
