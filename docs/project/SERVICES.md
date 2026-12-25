# Aya School — At-Cost Hosting, Free Seats & Open Books (`SERVICES.md`)

> **Core Principle:** Aya School is open-source software with **no profit target**, **no per-student rent**, **no ads**, and **no student data resale**. Self-hosting is free forever. Hosted access on `aya.shamik.app` is priced strictly to keep the servers running.

---

## 1. Two Ways to Run Aya School

| Offering | **Run It Yourself (`deploy/self-host/`)** | **We Run It for You (`aya.shamik.app`)** |
|---|---|---|
| **Price** | **Free forever** (`AGPL-3.0-only`) | **₹3,000 per school per year** (₹250/month) |
| **School size** | Any size | Up to 2,000 students |
| **Pilot period** | N/A | **Free until 31 March 2027** (FY 2027–28 starts 1 April 2027) |
| **What is included** | Complete open-source code, Docker Compose setup, migration & export scripts, community docs | All school modules, unlimited staff/parent/student logins, Web & Android app, `250 MB` document storage (expandable at pass-through cost), daily off-box backups, 1-click full export |
| **Support** | Docs & GitHub Discussions | Email (`support@shamik.app`) & GitHub Discussions, **2-working-day reply target**. No phone support and no sales calls. |
| **Data ownership** | 100% on your own server | 100% owned by your school; export SQL/CSV + documents any day |

### Bring Your Own Cloud (AWS, GCP, Azure, Oracle Cloud Credits)

| Path | Price | Scope Boundary |
|---|---|---|
| **Self-serve on your cloud** (`./setup.sh --ghcr` + `DEPLOY_AGENT.md`) | **₹0 forever** | Docs, scripts, pre-built GHCR images, and GitHub Discussions. Zero access to your cloud account. |
| **Guided setup call** (first 10 pilot schools) | **₹0** | Counts inside the existing **first-10 guided setup cap** (one screen-share session; we never hold long-term root keys). |
| **Done-for-you install** (post-pilot, optional) | **₹5,000 one-time fee** | One-time setup inside your cloud account using scoped temporary access. Ongoing multi-cloud ops are never bundled into the ₹3,000/year hosted plan. |

---

## 2. Free Hosted Seats (D13)

Hosted access on `aya.shamik.app` is **free on request** for:
- **Government schools**
- **Registered NGO / charitable schools**
- **Small schools with fewer than 100 enrolled students**

To keep server funding healthy without relying on a maintainer's personal card, free hosted seats are capped at **1 free school for every 3 paying schools**. Renewal is a simple annual email confirmation to `support@shamik.app`.

---

## 3. Why ₹3,000/Year & The Open-Books Rule (D12)

- **At-cost math:** Once Aya School runs on its own dedicated Mumbai ARM server, the cash cost per hosted school is roughly **₹2,100–₹2,200/year** (compute, backups, storage, domain). The **₹3,000/year** flat contribution covers that cash cost plus a **25% safety reserve** for unexpected spikes, backup disks, or app-store fees.
- **Donated founder time:** Maintainer time is donated, not priced into the hosting fee.
- **Annual February reprice (Open Books):** Every February, before April renewals, we publish the actual year's server bills, hosting receipts, sponsor income, and reserve balance on `aya.shamik.app` and in this repository.
  - **If the reserve exceeds 6 months of running costs:** we lower the annual hosting price or open more free seats.
  - **If cloud costs rise:** we raise the price only by the actual cost increase, with 30 days' advance notice.
- **No gateway cuts or billing harassment:** Annual hosting is paid once a year by UPI or bank transfer. If a renewal is unpaid 30 days after the due date, the school's account switches to **read-only mode**. **Data is never deleted for non-payment, and full export always works.**
- **WhatsApp & SMS pass-through:** Push notifications and email alerts are included. WhatsApp and SMS alerts run strictly on your school's own provider credentials (**BYO-Key**) at your provider's direct rate (₹0 markup from Aya School).

---

## 4. Year-1 Capacity & Maintainer Boundaries (D14)

Because maintainer time is donated, we publish hard boundaries up front so schools know exactly what to expect:

- **15-school hosted cap until September 2027:** Hosted onboarding on `aya.shamik.app` is capped at 15 schools for Year 1. Additional schools join a public waitlist or self-host immediately.
- **Guided setup for first 10 pilot schools:** Free hands-on onboarding help for our first 10 pilot schools. After 10 schools, we will publish whether guided setup remains free, becomes self-serve, or is supported by a grant-funded helper.
- **4 hours/week maintainer triage cap:** Issues, support emails, and PR reviews are batched into two weekly triage windows (Tuesday and Friday), targeting a **2-working-day reply** for hosted schools.
- **Live-stack-first PR scope:** Community pull requests targeting the live stack (`PHP 8.4`, `MySQL 8.4`, `Flutter`, `site/`, `deploy/self-host/`) are reviewed first.

---

## 5. Hard Cost Circuit-Breakers

- **DMS Storage Quota:** `250 MB` per hosted school (expandable at pass-through object-storage cost) and `20 MB` total on the public demo school. Soft-deleted files are permanently purged after 30 days.
- **Zero-Cost Traffic Absorption:** The product site and Flutter Web static bundle are served from Cloudflare Pages so launch traffic spikes do not overload the API server.
- **Pre-Cached Curriculum Only:** No consumer AI APIs are called on under-18 student flows.
- **Rate Limits & Verification:** Login endpoints are rate-limited, and every hosted school signs the School DPA before tenant activation.

---

## 6. Transparent Infrastructure Cost Baseline (Open-Books Template)

Actual monthly bills and receipts are published here each February:

| Line Item | Provider | Estimated Annual Cost | Notes |
|---|---|---|---|
| Domain renewal (`shamik.app`, amortized) | Registrar | ~₹1,020/yr | Shared domain |
| Web frontend hosting | Cloudflare Pages | ₹0 | Free tier |
| Document storage (`<10 GB`) | Cloudflare R2 (`APAC`) | ₹0 | Free tier; pass-through above 10 GB |
| Dedicated Mumbai server (at 5+ schools) | Oracle Cloud Mumbai (`ap-mumbai-1`, 1–2 OCPU ARM) | ~₹16,356 – ₹31,400/yr | Shared host while under 5 schools |
| **Per-school cash cost (dedicated box)** | | **~₹2,100 – ₹2,200/yr** | **Covered by ₹3,000/yr + 25% reserve** |

---

## 7. Sponsors, Grants & CSR Path

Every rupee from hosting, sponsorships, and grants goes in strict order to: (1) servers, storage, and domain; (2) a 6-month operating reserve; and (3) funding a part-time support helper or student maintainer stipend so the project never depends on one person.

- **GitHub Sponsors:** Personal account (`0%` platform fee) for parents, alumni, and developers who want to fund free school seats.
- **Open-Source Grants:** Target **FOSS United India** project grants and **Digital Public Goods Alliance (DPGA)** listing once pilot schools are live.
- **CSR (Year 2+):** Partner with a registered Indian education NGO holding 12A, 80G, and MCA Form CSR-1 as fiscal sponsor rather than incorporating a separate nonprofit in Year 1.
