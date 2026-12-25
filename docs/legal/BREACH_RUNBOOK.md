# Aya School — Security Incident & Breach Response Runbook

> **Public operational outline.** Keep personal phone numbers, server SSH details, and incident contact sheets in the private ops repository.
> **Aligned with:** [`SECURITY.md`](../../SECURITY.md) and [`SCHOOL_DPA_AND_PRIVACY.md`](SCHOOL_DPA_AND_PRIVACY.md) (§5).

---

## 1. Purpose & Legal Clocks

Hosted Aya School (`aya.shamik.app`) operates under two mandatory Indian reporting timelines:

| Obligation | Legal Basis | Deadline | Owner |
|---|---|---|---|
| **CERT-In initial cyber incident report** | CERT-In Directions, 28 Apr 2022 (Sec 70B(6), IT Act 2000; Annexure I) | **Within 6 hours** of noticing the incident | Aya School maintainer |
| **Processor-to-School breach notice** | [`SCHOOL_DPA_AND_PRIVACY.md`](SCHOOL_DPA_AND_PRIVACY.md) §5 | **Target 12 hours** (hard ceiling **24 hours**) | Aya School maintainer |
| **DPBI & Data Principal breach intimation** | DPDP Act 2023 & DPDP Rules 2025 (Rule 7) | **Initial notice without delay** (Rule 7(1)–(2)(a)); **detailed DPBI report within 72 hours** (Rule 7(2)(b)) | Affected School (with Aya forensic support) |

---

## 2. Severity Classification

- **Sev-1 (Confirmed or Strongly Suspected PII Breach):** Unauthorized access, export, modification, or disclosure of student, parent, or staff PII, DMS documents, session tokens, or cross-tenant data (`school_id` boundary crossed). **Triggers the full 6h CERT-In + 12–24h School + 72h DPBI clocks immediately.**
- **Sev-2 (Security Incident, No PII Exposure Confirmed):** DDoS, credential-stuffing spike, malware probe, or patched vulnerability with no evidence of unauthorized data access. Evaluate CERT-In Annexure I applicability within **4 hours** and preserve edge/API logs.

---

## 3. Clock-Driven Response Playbook

1. **`T+0` to `T+1h` — Contain & Preserve:**
   - Revoke compromised sessions, API tokens, or credentials.
   - Block offending IPs or routes at the Cloudflare WAF edge.
   - Snapshot database state and Mumbai server access logs **without altering forensic timestamps**.
2. **`T+1h` to `T+4h` — Scope & Triage:**
   - Identify affected `school_id`(s), tables, DMS paths, and time window.
   - Determine the entry vector and whether passwords, payment records, or under-18 child PII were accessed.
   - Confirm severity (`Sev-1` vs `Sev-2`).
3. **Before `T+6h` — CERT-In Initial Filing:**
   - Submit the mandatory initial report to `incident@cert-in.org.in` (or the CERT-In portal) for covered Annexure I incidents. **Do not wait for complete root-cause analysis.**
4. **Before `T+12h` (Hard Ceiling `T+24h`) — Notify Affected Schools:**
   - Email each affected School's Designated Contact using the template in Section 4.
5. **Before `T+72h` — DPBI Filing Support:**
   - Deliver updated forensic facts, affected record counts, mitigation evidence, and recommended family actions so each affected School completes its 72-hour DPBI report under DPDP Rule 7.
6. **`T+7d` — Post-Mortem & Public Advisory:**
   - Patch the root cause, rotate affected secrets, test backup restoration, and publish an anonymized GitHub Security Advisory if self-hosters must upgrade.

---

## 4. School Notification Email Template

```text
Subject: [Urgent] Aya School Security Notice — Incident Ref #<ID>

Dear <Principal / Designated Privacy Contact>,

We are writing to notify you of a confirmed security incident affecting your Aya School hosted account (<School Name>).

- Discovery timestamp (IST): <YYYY-MM-DD HH:MM IST>
- What happened (plain summary): <Brief factual description>
- Data categories potentially affected: <e.g., names, attendance, DMS files — note if passwords/tokens were excluded or rotated>
- Estimated number of affected records: <Count or "under active verification">
- Containment actions already taken: <Sessions revoked, route blocked, patch applied>
- CERT-In status: <Initial report filed at HH:MM IST / evaluation status>
- Recommended steps for your school & parents: <Password reset, watch for phishing, etc.>

We are continuing our investigation and will send a detailed forensic update within <24/48 hours> to support your DPDP Rule 7 reporting timeline (72 hours to the Data Protection Board of India).

Reply directly to this email or contact support@shamik.app with any questions.

Shamik Chodankar
Aya School — Grievance & Security Contact
support@shamik.app
```

---

## 5. Forensic & Logging Readiness Checklist

- [ ] NTP clock synchronization enabled on the Mumbai host (`ap-mumbai-1`, synced to NIC/NPL strata).
- [ ] Minimum **1-year** minimal security and access log retention active in Mumbai, India (timestamps, IP, school/account IDs, event status — exceeds CERT-In 180-day requirement).
- [ ] Cloudflare Worker `invocation_logs` disabled (`false`) in `wrangler.jsonc`.
- [ ] Automated encrypted backups tested with a monthly restore drill.
- [ ] Contact list of School Designated Privacy Emails stored securely outside the public repository.

---

## 6. Public Reporting Channel

Security researchers and community members should report vulnerabilities privately via **GitHub Security Advisories** on `github.com/Shamik07/aya-school` or email **`support@shamik.app`**. Do not open public issues with exploit details or real user data.
