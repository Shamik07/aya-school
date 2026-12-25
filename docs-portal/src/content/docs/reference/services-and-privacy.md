---
title: At-Cost Hosting & DPDP Privacy Schedule
description: Aya School's ₹3,000/year open-books hosting model, free government/NGO seats, and DPDP Act 2023 child-safety guardrails.
---

> **Core Principle:** Aya School is open-source software with **no profit target**, **no per-student rent**, **no ads**, and **no student data resale**. Self-hosting is free forever. Hosted access on `aya.shamik.app` is priced strictly to keep the servers running.

---

## 1. Two Ways to Run Aya School

| Offering | **Run It Yourself (`deploy/self-host/`)** | **We Run It for You (`aya.shamik.app`)** |
|---|---|---|
| **Price** | **Free forever** (`AGPL-3.0-only`) | **₹3,000 per school per year** (₹250/month) |
| **School size** | Any size | Up to 2,000 students |
| **Pilot period** | N/A | **Free until 31 March 2027** (FY 2027–28 starts 1 April 2027) |
| **What is included** | Complete open-source code, [Docker Compose setup](/reference/self-hosting/), migration & export scripts, community docs | All school modules, unlimited staff/parent/student logins, Web & Android app, `250 MB` document storage (expandable at pass-through cost), daily off-box backups, 1-click full export |
| **Support** | Docs & [GitHub Discussions](https://github.com/Shamik07/aya-school/discussions) | Email (`support@shamik.app`) & GitHub Discussions, **2-working-day reply target**. No phone support and no sales calls. |
| **Data ownership** | 100% on your own server | 100% owned by your school; export SQL/CSV + documents any day |

---

## 2. Free Hosted Seats

Hosted access on `aya.shamik.app` is **free on request** for:
- **Government schools**
- **Registered NGO / charitable schools**
- **Small schools with fewer than 100 enrolled students**

To keep server funding healthy without relying on a maintainer's personal card, free hosted seats are capped at **1 free school for every 3 paying schools**. Renewal is a simple annual email confirmation to `support@shamik.app`.

---

## 3. Why ₹3,000/Year & The Open-Books Rule

- **At-cost math:** Once Aya School runs on its own dedicated Mumbai ARM server, the cash cost per hosted school is roughly **₹2,100–₹2,200/year** (compute, backups, storage, domain). The **₹3,000/year** flat contribution covers that cash cost plus a **25% safety reserve** for unexpected spikes, backup disks, or app-store fees.
- **Donated founder time:** Maintainer time is donated, not priced into the hosting fee.
- **Annual February reprice (Open Books):** Every February, before April renewals, we publish the actual year's server bills, hosting receipts, sponsor income, and reserve balance on `aya.shamik.app` and in [`SERVICES.md`](https://github.com/Shamik07/aya-school/blob/main/docs/project/SERVICES.md).
  - **If the reserve exceeds 6 months of running costs:** we lower the annual hosting price or open more free seats.
  - **If cloud costs rise:** we raise the price only by the actual cost increase, with 30 days' advance notice.
- **No gateway cuts or billing harassment:** Annual hosting is paid once a year by UPI or bank transfer. If a renewal is unpaid 30 days after the due date, the school's account switches to **read-only mode**. **Data is never deleted for non-payment, and full export always works.**
- **WhatsApp & SMS pass-through:** Push notifications and email alerts are included. WhatsApp and SMS alerts run strictly on your school's own provider credentials (**BYO-Key**) at your provider's direct rate (₹0 markup from Aya School).

---

## 4. Year-1 Capacity & Maintainer Boundaries

- **15-school hosted cap until September 2027:** Hosted onboarding on `aya.shamik.app` is capped at 15 schools for Year 1. Additional schools join a public waitlist or self-host immediately.
- **Guided setup for first 10 pilot schools:** Free hands-on onboarding help for our first 10 pilot schools.
- **4 hours/week maintainer triage cap:** Issues, support emails, and PR reviews are batched into two weekly triage windows (Tuesday and Friday), targeting a **2-working-day reply** for hosted schools.
- **Hard cost circuit-breakers:** `250 MB` DMS quota per hosted school (`20 MB` on the public demo school), soft-deleted files purged after 30 days, static assets served from Cloudflare Pages (`₹0` spike cost), and zero consumer AI APIs on under-18 student flows.

---

## School DPA & DPDP Act 2023 Privacy Schedule

> **Regulatory Alignment:** Drafted for India's **Digital Personal Data Protection (DPDP) Act, 2023**, **DPDP Rules, 2025** (G.S.R. 846(E), notified 13 November 2025), and **CERT-In Directions dated 28 April 2022** under Section 70B(6) of the Information Technology Act, 2000.
> **Full Legal Text:** [`docs/legal/SCHOOL_DPA_AND_PRIVACY.md`](https://github.com/Shamik07/aya-school/blob/main/docs/legal/SCHOOL_DPA_AND_PRIVACY.md)

### Roles & Child Consent (DPDP Sections 8 & 9, Rule 10)

1. **School as Data Fiduciary:** The School determines the purpose and means of processing student, parent, teacher, and staff personal data, delivers privacy notices (DPDP Section 5, Rule 3), and obtains **Verifiable Parental Consent (VPC)** before uploading any personal data of a child under 18 (or confirms applicability of the Fourth Schedule educational/child-safety exemption under DPDP Rule 12).
2. **Aya School as Data Processor:** Aya School processes personal data strictly on the School's documented instructions. Direct under-18 self-registration is prohibited.

### Hard Child-Safety & Privacy Guarantees (DPDP Section 9(3))

- **Zero Advertisements:** No ad networks, retargeting pixels, or sponsored content on any screen.
- **Zero Behavioral Tracking or Profiling:** No cross-site tracking, session replay, or behavioral profiling of students or families.
- **Zero Child Camera Biometrics:** No facial-recognition attendance, eye-tracking, or biometric scanning of children.
- **No Consumer AI APIs on Under-18 Flows:** Consumer AI APIs are disabled across all under-18 accessible flows.
- **No Data Resale:** School, student, parent, and staff data is never sold, rented, or traded.
- **Minimal Operational Telemetry:** Only non-PII operational metrics (`school_id`, `role`, route, status, latency) are recorded.

### Data Residency, Retention & Breach Notification

- **Database & App Server:** Stored and processed in **Mumbai, India** (Oracle Cloud Infrastructure, `ap-mumbai-1`).
- **Uploaded Documents (DMS):** Stored in **Cloudflare R2 (`APAC` region)** via encrypted API gateway. Schools requiring 100% single-jurisdiction on-premise storage can run [Self-Hosted Aya](/reference/self-hosting/) free forever.
- **Erasure & Security Logs:** Soft-deleted documents and verified erasure requests purge within **30 days**. Minimal security and access logs are retained in Mumbai for **at least 1 year** per DPDP Rules 6 & 8 and CERT-In 180-day ICT mandates.
- **Breach Notice:** Processor-to-School notice within **24 hours** (target **12 hours**), DPBI cooperation (Rule 7 initial intimation + 72-hour detailed report), and CERT-In **6-hour** initial incident reporting.
- **Grievance & Privacy Contact:** Shamik Chodankar — `support@shamik.app` (72-hour acknowledgment target, 30-day resolution).
