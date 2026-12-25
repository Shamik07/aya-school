# Contributing to Aya

Thank you for helping keep **Aya** free, safe, and open for schools everywhere.

## How to Contribute

1. **Fork & branch:** Create a topic branch from `main` (for example, `feat/notice-filter` or `fix/attendance-tz`).
2. **Keep changes focused:** Limit each pull request to one logical change. Follow existing conventions in [`STYLE.md`](STYLE.md) and [`DESIGN.md`](DESIGN.md).
3. **Contract-first rule:** All Web and Mobile clients communicate strictly via `AYA_API_BASE_URL` against [`spec/openapi/`](spec/openapi/). If you change an API route or payload, update the OpenAPI spec and conformance tests in the same PR.
4. **Never commit secrets or real PII:** Only synthetic, zero-PII demo fixtures belong in this repository. Never commit `.env`, keys, keystores, or real student records.
5. **Run local checks before opening a PR:**
   - `make check-guardrails`
   - `make check-contracts`
   - Stack-specific checks you touched (`make check-php`, `make check-flutter`, `make check-web-react`, `make check-rust`, `make check-fastapi`, `make check-android`).

## Licensing of Contributions

By submitting a pull request, you agree that your contribution is licensed under the same license as the directory it modifies (see [`LICENSING.md`](docs/legal/LICENSING.md)):

- `stacks/`, `site/`, `deploy/`: **`AGPL-3.0-only`** ([`LICENSE`](LICENSE))
- `spec/`, `.agents/skills/`: **`Apache-2.0`** ([`spec/LICENSE`](spec/LICENSE))
