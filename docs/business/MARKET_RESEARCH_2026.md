# Aya — 2026 EdTech Market Research & AI/ML Opportunity Report

> Prepared: 2026-12-15 · Brand: **Aya** (`aya.shamik.app`) · Scope: Aya School OS (excludes Scholastic Council)

---

## 1. What Changed Since 2020 (Why 2020 Assumptions Are Obsolete)

When you built Aya in 2017–2020, schools were still buying "digital filing cabinets" (basic attendance + fee receipts + a clunky native app). By 2026, four structural shifts have reshaped the market:

1. **NEP 2020 + APAAR ID / UDISE+ Compliance (India):** Schools must track competency-based learning, Holistic Progress Cards (HPC), and national student IDs (APAAR / UDISE+). Legacy ERPs that only print percentage marksheets are being replaced.
2. **WhatsApp-First Parent Expectations:** Parents uninstall clunky school apps. In 2026, winning school platforms deliver fee reminders, attendance alerts, homework, and bus notifications directly over **WhatsApp** (with multilingual AI Q&A), keeping the mobile app for deeper academic/teacher/student workflows.
3. **Shift from Static ERP to AI-Native School OS:** AI is now expected to cut 40–60% of teacher & admin busywork (auto-grading, question paper creation, lesson plans, timetable generation, predictive fee-default & dropout nudges).
4. **India DPDP Act & Student Data Privacy:** Schools are increasingly sensitive to student data privacy, consent, and ensuring student records are not used to train external AI models.

---

## 2. Competitor & Pricing Teardown (2025–2026)

### A. K-12 School ERP & School OS Players

| Player | Target Segment | Core Strength | 2025–2026 Pricing | Weakness / Gap Aya Can Exploit |
|---|---|---|---|---|
| **Entab (CampusCare)** | Large premium CBSE/ICSE schools | Deep admin/compliance, strong North India presence | Custom enterprise (₹50k–₹3L+/yr) | Heavy legacy UI, slow onboarding, weak modern AI copilot |
| **Fedena** | Mid-to-large schools, multi-campus | Modular, customizable, open-source roots | ₹150–₹300/student/yr or ₹50k–₹1L+/yr | Dated UX, requires IT setup, AI bolted on rather than native |
| **Teachmint** | Hybrid K-12 & coaching institutes | Virtual classroom + smartboards (Teachmint X) + EduAI | Quote-based enterprise / hardware bundle | Pivoted heavily toward hardware (smart panels), less focus on lean software-only schools |
| **LEAD School** | Affordable Private Schools (Tier 2–4) | Full managed academic stack (curriculum + books + training + OS) | High bundled per-student partnership fee | Locks school into LEAD curriculum; overkill for schools that want software control |
| **Toddle** | Elite IB / Cambridge / progressive schools | World-class teacher collaboration, portfolios, AI curriculum tools | Premium per-student USD/INR pricing | Too expensive & IB-specific for mainstream Indian private schools |
| **Budget ERPs** | Small/rural schools | Low sticker price | ₹21–₹100/student/yr | Hidden add-on costs (SMS, setup, customization), terrible UX, zero AI |

### B. Coaching & Test-Prep SaaS Players

| Player | Target Segment | 2025–2026 Pricing | Key AI / Product Angle |
|---|---|---|---|
| **Classplus** | Local tutors & test-prep centers | ~₹29,999/yr (₹39,999 for 2 yrs) | Branded Android app, test series, AI lead-gen |
| **Graphy** | Creators & scaling educators | ₹24,999–₹99,999/yr + 5–10% sales cut | AI website builder, AI sales/tutoring agents |

### Hidden TCO Traps Buyers Hate in 2026
Principals are tired of low teaser prices followed by surprise bills for:
1. One-time data migration / Excel import fees
2. Bulk SMS & WhatsApp Business API packs
3. Payment gateway MDR (1.2%–2%)
4. Custom report card formatting per state/CBSE board

**Transparent all-in pricing** is a genuine positioning weapon for Aya.

---

## 3. Target Segment Evaluation — Where Can a Solo Founder Win?

| Segment | Sales Cycle | Price / Willingness to Pay | Competition | Fit With Aya's 2020 DNA | Verdict |
|---|---|---|---|---|---|
| **1. Mid-size Independent K-12 Private Schools (300–2,000 students, Tier 1/2 India)** | Medium (2–6 weeks, Principal/Trustee decision) | High stickiness (₹150–₹250/student/yr = ₹75k–₹3L/school/yr) | Crowded with dated legacy ERPs (Entab, Fedena, local vendors) | **Strongest** — your 330-table schema, 10 roles, attendance/fees/exams/timetable/HR were built for this exact buyer | **TOP PICK** |
| **2. Coaching & Test-Prep Institutes (50–1,000 students)** | Fast (1–2 weeks, Owner decision) | Medium (₹25k–₹60k/yr), higher churn | Very crowded (Classplus, Graphy, Teachmint) | Medium — overlaps with `AyaExam` & `AyaLectureQuiz`, wastes 70% of your school ERP depth | Good secondary wedge |
| **3. Colleges / Higher-Ed** | Very Slow (3–12 months, committee/tender) | High but bureaucratic | Entrenched enterprise ERPs | Partial | Avoid for v1 |
| **4. Direct-to-Teacher SaaS** | Instant (self-serve) | Very Low in India (₹0–₹500/mo) | Free tools (ChatGPT, Google Classroom) | Weak fit for ERP core | Use only as **free lead magnet** (e.g., free AI Question Paper Generator at `aya.shamik.app/tools`) |

### Recommended Wedge for Aya in 2026
**Target:** Independent English-medium K-12 Private Schools (300–1,500 students) in Tier 1 & Tier 2 Indian cities (starting with warm founder network / Mumbai-Thane-Goa-Pune belt).
**Core Hook:** **"The AI-Native School OS that replaces 4 legacy tools and saves teachers 6+ hours/week — with zero hidden fees."**
**Free Top-of-Funnel Wedge:** Offer a free, no-login-friction **AI Question Paper & Worksheet Generator** on `aya.shamik.app` (aligned to CBSE/ICSE/Maharashtra State Board) that pulls teachers and principals into Aya organically.

---

## 4. High-Leverage AI/ML Features (Your 200% Pitch Differentiators)

Built cleanly on your `Kankal` `fastapi` (Gemini) service with strict **Human-in-the-Loop** guardrails (AI drafts, teacher approves):

### Tier 1 — Ship in v1 Pitch (Highest "Whoa!" Factor in a Principal Demo)
1. **AI Exam & Question Paper Studio (Teacher Copilot):**
   - Upload syllabus/chapter PDF or pick Board + Grade + Chapter -> generates balanced question papers (MCQs, short answer, long answer, Bloom's taxonomy difficulty split) + answer key + printable PDF/DOCX in 30 seconds.
   - *Directly builds on your legacy PHPWord + AyaExam/AyaLectureQuiz vision.*
2. **Snap-to-Grade AI Rubric Evaluator (Handwritten & Digital):**
   - Teacher snaps a photo of a handwritten answer sheet -> Gemini multimodal OCR reads it, grades against the rubric, highlights conceptual gaps per student, and drafts personalized feedback. Teacher reviews & approves with 1 tap.
   - *Replaces your 2019 BERT/LSTM research idea with 10x better accuracy at near-zero engineering cost.*
3. **WhatsApp-First Multilingual Parent Assistant:**
   - Parents message the school's WhatsApp bot in English, Hindi, or Marathi: *"What is Rohan's attendance this month?"*, *"When is the unit test?"*, *"Send fee receipt."*
   - Eliminates 70% of school front-desk phone calls and solves the "parents won't install another app" problem.

### Tier 2 — Post-Pilot Expansion
4. **NEP 2020 Holistic Progress Card (HPC) Auto-Drafter:** Combines attendance, quiz trends, and teacher tags into warm, personalized qualitative student remarks in 1 click.
5. **Predictive Fee-Default & Absenteeism Radar:** Flags students with 3+ unexcused absences or likely fee delays early, triggering polite automated nudges.
6. **AI Timetable Conflict Resolver:** Generates clash-free substitution and weekly timetables when teachers take leave (leveraging your existing timetable & leave tables).

---

## 5. Recommended 3-Stage Modernization Strategy

1. **Stage 1 (Now — Local Docker Revival & Audit):** Boot `aya-php` + `MySQL 8.0` + `Caddy` in ARM64 Docker locally, verify the 330-table schema and live API responses, and write baseline smoke/contract tests.
2. **Stage 2 (Pitch-Ready `aya.shamik.app` on `Kankal`):** Launch a sharp `aya.shamik.app` SaaS landing page + **Free AI Question Paper Studio** (FastAPI Gemini) + clean React 19 Admin/Teacher portal & Flutter mobile app for the **4 core pilot modules** (Attendance, Fees, Exams/AI Grading, Parent/WhatsApp Comms) on Oracle Cloud ARM64.
3. **Stage 3 (Post-Pilot Hardening & Rust gRPC Migration):** Incrementally migrate high-traffic legacy PHP endpoints to `Kankal`'s Rust gRPC + PostgreSQL (with automated contract tests guaranteeing zero regressions) only for modules paying schools actually use.

---

## 6. Proposed Transparent Pricing Model (Draft for Validation)

- **Free Tool (Lead Magnet):** AI Question Paper & Worksheet Generator (up to 10 papers/month per teacher — captures school leads).
- **Starter School Plan:** ₹99/student/year (min ₹35,000/yr) — Core OS (Attendance, Fees, Timetable, Parent Comms, Flutter App, Web Admin).
- **AI Pro School Plan (Target Tier):** ₹199/student/year (min ₹65,000/yr) — Everything in Starter + AI Question Paper Studio, AI Rubric Grading, NEP Progress Card Drafter, WhatsApp Parent Bot.
- **Zero-Surprise Guarantee:** Free Excel migration, transparent WhatsApp pass-through at Meta rates, zero hidden report-card fees.
