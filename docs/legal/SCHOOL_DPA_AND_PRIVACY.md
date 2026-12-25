# Aya School Data Processing Agreement (DPA) & Privacy Notice

> **Status:** Draft template for hosted free-tier onboarding (`aya.shamik.app`). Review with qualified legal counsel before formal execution with large institutions.
>
> **Regulatory Alignment:** Designed for India's **Digital Personal Data Protection (DPDP) Act, 2023**, including **Section 9** protections for children under 18.

---

## 1. Roles & Responsibilities

- **School = Data Fiduciary:** The enrolling school (represented by its Principal or authorized School Admin) determines *why* and *how* student, parent, and staff records are collected. The school is responsible for obtaining **verifiable parental/guardian consent** before entering any child's personal data into Aya.
- **Aya (`aya.shamik.app`) = Data Processor:** Aya processes school data solely to provide the requested school management and learning features (attendance, timetable, notices, fees, exams, documents, and messaging) according to the school's instructions.
- **Homeschool & Direct `Aya Learn` Users:** Only **adults (18+, parents or legal guardians)** may create accounts and manage child learner profiles. Direct `<18` self-registration with personal data is prohibited.

---

## 2. Hard Child-Safety & Privacy Guarantees

Under DPDP Section 9(3) and Aya's core social-service charter, the official Aya hosted service commits to:

1. **Zero Advertisements:** No ad networks, retargeting pixels, or sponsored placements on any student, parent, teacher, or school screen.
2. **Zero Behavioral Monitoring or Tracking:** No cross-app profiling, session replay, or autocapture analytics on under-18 student or parent accounts.
3. **Zero Child Camera Biometrics:** No facial-recognition attendance or biometric scanning of children.
4. **No Consumer AI APIs on Under-18 Flows:** The free hosted tier serves pre-cached, reviewed curriculum content only. Consumer AI APIs are disabled for under-18 learners.
5. **No Data Resale:** Student, parent, and staff data is never sold, rented, or traded with third parties.
6. **Minimal Telemetry:** Only privacy-safe, non-PII operational events (e.g., error codes, route latency, aggregate feature counts) are logged. Tokens, passwords, and personal contact fields are scrubbed before error reporting.

---

## 3. Data Storage, Security & Residency

- **Encryption:** HTTPS/TLS is enforced in transit for all API and web traffic. Passwords are stored as modern salted hashes (never plaintext). Session tokens are stored hashed server-side.
- **Tenant Isolation:** Every hosted school's records are scoped by `school_id` with deny-by-default role-based access control (RBAC).
- **Data Residency:** Indian school data on the hosted tier is targeted for India cloud regions (`ap-mumbai-1` / `ap-hyderabad-1`). Schools with strict on-premise or jurisdictional mandates should use the free **Self-Host Kit** (`deploy/self-host/`).
- **Backups:** Encrypted/isolated database backups protect against accidental loss. Schools can request or run a full data export (SQL/CSV + DMS files) at any time with zero lock-in.

---

## 4. Data Retention & Right to Erasure

- **Soft-Deleted Documents (DMS):** When a document is deleted, it is immediately hidden from users (`is_deleted = 1`) and **permanently purged from disk/object storage within 30 days**.
- **Student / Account Erasure:** Upon a verified School Admin or guardian erasure request, personal data and linked DMS files are permanently deleted within 30 days (or immediately when triggered by an authorized admin purge).
- **School Offboarding:** Schools leaving the hosted service may export their complete dataset and request permanent tenant deletion.

---

## 5. Best-Effort Free Hosting Notice

The hosted micro-school tier at `aya.shamik.app` is provided **free of charge as a social service** on a best-effort basis without a financial uptime SLA. Schools requiring guaranteed uptime SLAs, dedicated support, or isolated infrastructure may either:

- Self-host Aya free forever using [`deploy/self-host/`](../../deploy/self-host/), or
- Arrange a dedicated managed instance (see [`SERVICES.md`](../project/SERVICES.md)).

---

## 6. Grievance Officer & Privacy Contact

To exercise rights under the DPDP Act 2023 (access, correction, erasure, or grievance redressal):

- **Grievance Contact:** *(Replace before public launch, e.g., `support@shamik.app`)*
- **Maintainer:** Shamik Chodankar
- **Response Target:** Acknowledge within 72 hours; resolve verified requests within 30 days.
