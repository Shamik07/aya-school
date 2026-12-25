## Summary

<!-- Describe what this PR changes and why. -->

Closes #

## Area Touched

- [ ] **Live stack:** PHP backend (`stacks/backend/php/`)
- [ ] **Live stack:** Flutter Web / Mobile (`stacks/flutter/`)
- [ ] **Live stack:** MySQL schema / migrations (`stacks/db/mysql/`)
- [ ] **Live stack:** Landing site (`site/`)
- [ ] **Live stack:** Self-host setup (`deploy/self-host/`)
- [ ] Docs / OpenAPI spec (`spec/`, `docs/`)
- [ ] Reference port (`rust`, `fastapi`, `react`, `android-native`)

## Checklist

- [ ] **DCO 1.1:** Every commit is signed off (`git commit -s` -> `Signed-off-by: Real Name <email>`).
- [ ] **Contract-first:** `spec/openapi/` and conformance tests are updated if API routes or payloads changed.
- [ ] **Zero-PII & secrets:** Only synthetic demo data is used; no `.env`, keys, real student/staff records, or files from `legacy/` / `Aya photos/`.
- [ ] **Child-safety & licensing guardrails:** No consumer AI on under-18 flows, no child camera biometrics, no ads/tracking, and no AGPL-incompatible proprietary dependencies.
- [ ] **Local checks passed:** Ran `make check-guardrails`, `make check-contracts`, and the relevant stack check (`make check-php`, `make check-flutter`, `make check-site`, etc.).
- [ ] **Screenshots:** Attached before/after screenshots if UI changed.
