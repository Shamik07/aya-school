# Security Policy

Aya handles school operations, staff workflows, and under-18 student safety. We treat security and privacy reports as top priority.

## Reporting a Vulnerability

**Do not open a public GitHub issue for security vulnerabilities.**

Instead, please report privately via **GitHub Security Advisories** on this repository (`Security` -> `Report a vulnerability`).

Include:
- Affected component (for example, `stacks/backend/php`, `stacks/flutter`, `deploy/self-host`).
- Steps to reproduce or proof of concept.
- Potential impact (especially RBAC bypass, cross-school data access, or child-safety exposure).

We aim to acknowledge reports within **48 hours** and share a remediation plan or patch timeline shortly after.

## Safety & Privacy Boundaries

- **Zero real PII:** This public repository contains only synthetic demo seeds. No real student records or credentials are stored in source control.
- **Under-18 protection:** Consumer generative AI APIs and camera biometrics are disabled for child-facing flows. Student-level GPS pings are disabled in favor of vehicle-only telemetry with guardian opt-in.
- **Strict multi-tenant isolation:** Every API endpoint enforces school scoping and role-based access control server-side.
