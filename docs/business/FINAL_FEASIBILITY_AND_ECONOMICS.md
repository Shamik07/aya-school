# Aya — Open-Source Feasibility, Unit Economics & India Distribution (Final Research Pass)

> Prepared: 2026-12-16 · Closes out the Discovery & Research phase before planning/building.

---

## 1. Open-Source AI EdTech Repo Reality Check (Solo Founder on `Kankal`)

| Repo | License | Real Tech Stack & Footprint | Verdict for Aya |
|---|---|---|---|
| **`withmarbleapp/os-taxonomy`** | ODbL 1.0 / CC BY-SA | Pure JSON (`topics`, `dependencies`, India NCERT alignments) | **ADOPT DIRECTLY** (already cloned & integrated into `Aya Learn`) |
| **`HKUDS/DeepTutor`** | Apache 2.0 | Python FastAPI + Next.js, 8–16 GB RAM, "Trace Forest" learner memory + RAG | **PATTERN-BORROW into `code/fastapi/`** — reuse its persistent learner-memory & error-notebook architecture inside `Kankal`'s FastAPI instead of hosting a second 16 GB stack |
| **`THU-MAIC/OpenMAIC`** | MIT | Next.js + Postgres + Kokoro TTS + isolated container rendering | **DEFER TO V2 / BORROW KOKORO TTS** — multi-agent container rendering is heavy for v1; great blueprint for v2 interactive science labs |
| **`pretzelai/openlingo`** | MIT | Next.js 16 + React 19 + Postgres 16 + Bun + Cloudflare R2 + Whisper/TTS | **PATTERN-BORROW** — adopt its **Cloudflare R2 audio caching** & spaced-repetition pattern for spoken English/Hindi inside `Aya Learn` |
| **`HarleyCoops/Math-To-Manim`** | MIT | Python + Manim + Blender EEVEE + Google GenAI SDK | **OFFLINE CONTENT / MARKETING ENGINE** — use locally to generate viral NCERT math/physics explainer reels for YouTube/Instagram distribution (never run Blender in live user requests) |
| **`open-spaced-repetition/ts-fsrs` (and Rust/Py `fsrs`)** | MIT | Tiny TypeScript/Rust/Python FSRS spaced-repetition scheduler | **ADOPT DIRECTLY (v1)** — replaces SM-2; powers daily mastery review intervals on every Marble concept node at zero infra cost |
| **`AI4Bharat` (`Indic-TTS`, `IndicTrans2`, `IndicConformer`)** | MIT / Open (IIT Madras) | Neural TTS, translation, and ASR across 20+ Indian languages | **ADOPT FOR INDIC LAYER** — enables Marathi, Hindi, and regional audio lessons & voice doubt-asking |
| **`Khan/perseus`** | MIT | Khan Academy's interactive math/science exercise renderer | **ADOPT IN V1.5** — interactive step-by-step STEM widgets, graphing, and dynamic hints |
| **`oppia/oppia` & `learningequality/kolibri`** | Apache 2.0 / MIT | Misconception-branching lessons (Oppia) & offline-first sync (Kolibri) | **PATTERN-BORROW ONLY** — borrow Oppia's misconception branching for Socratic tutoring and Kolibri's offline sync for rural micro-schools |

---

## 2. Unit Economics: Can Aya Stay Anti-Predatory AND Profitable?

### A. Infrastructure Cost (Oracle Cloud Ampere Free Tier)
- **0 to ~1,000 active users:** **$0/month** on Oracle Cloud ARM64 Free Tier (4 OCPUs, 24 GB RAM, 200 GB storage) running Caddy + Postgres + Rust + FastAPI + Cloudflare R2 free tier (10 GB storage, zero egress fees).
- **At 10,000 active users:** ~₹8,000–₹15,000/month ($100–$180/mo) on scaled ARM64 VMs + managed Postgres/R2.

### B. AI API Cost per Active Child (Gemini Flash / Flash-Lite, 2026 Rates)
- **Rates (2026):**
  - **Gemini Flash-Lite:** ~$0.25–$0.30 / 1M input tokens, ~$1.50–$2.50 / 1M output tokens.
  - **Gemini Flash (3.8):** $0.75 / 1M input ($1.50 in 2027), $3.75 / 1M output ($7.50 in 2027), **$0.075 / 1M cached input**.
- **Usage per active child/month:** ~30 study sessions (chapter transform + Socratic tutor + mastery check) ≈ 150k input + 60k output tokens -> **~$0.15–$0.25/child/month (₹13–₹22/month)** on Flash-Lite + context caching.
- **Caching multiplier:** Caching generated Learn-Your-Way chapters in Postgres/R2 by `(topicId, level, lens)` eliminates ~80% of repeat chapter generation calls across learners.

### C. WhatsApp Business API Cost (India INR Rates, Per Delivered Message)
- **Utility / Service / Auth:** **₹0.115 / delivered message** (first 1,000 service messages/month free per number).
- **Marketing:** **₹0.8631 / delivered message** (avoid marketing blasts; stick to utility alerts & parent-initiated Q&A).
- **Cost per parent/month:** 30 utility alerts (attendance, fees, notices) = **₹3.45/parent/month** (~₹41/year).

### D. Margin Reality Check
- **`Aya Campus` (Free for ≤25 students / Micro-Schools; ₹1/day = ₹30/mo or ₹99–₹150/yr for larger schools):** Near-zero infra cost; WhatsApp billed at transparent Meta pass-through (zero markup).
- **`Aya Learn` (e.g., ₹199–₹299/month per family or ₹1,999/year):** Against ~₹20/month AI cost, gross margin is **85–90%+** while staying **20x cheaper** than predatory coaching/EdTech subscriptions.

---

## 3. India Homeschool & Micro-School Distribution (First 20–50 Families Without Paid Ads)

The highest-density Indian homeschooling & micro-school hubs are directly in your geographic backyard:

1. **National Anchor:** **Swashikshan** (`swashikshan.org`, *India Learning - Swashikshan* Facebook group, and **SAM — Swashikshan Annual Meet**). Lead with the **free, honest India Homeschool & NIOS/IGCSE Guide** — never a sales pitch.
2. **Mumbai & Thane (Immediate Backyard):**
   - **Freebird Community and Learning Center (Thane)** — active anchor hub for alternative/homeschooling families.
   - **The Tribe Community** (Mumbai & Pune meetups, nature excursions, learning circles).
3. **Pune (India's #1 Homeschooling Density):**
   - Active WhatsApp & neighborhood co-ops across Kothrud, Aundh, Baner, Viman Nagar, and Koregaon Park (*Pune Homeschoolers*, *Pune Unschoolers Network*).
4. **Goa (Immediate Backyard):**
   - High density of unschooling, nature-based, and digital-nomad micro-pods (10–25 kids).
5. **Bangalore:**
   - **Aarohi Life Education** (open learning community near Hosur/Bangalore) + Indiranagar/Jayanagar/Whitefield parent pods.
6. **Micro-School Sweet Spot (15–25 Kids):**
   - Your 2020 brochure rule (**"Free for first 25 students"**) makes `Aya Campus` **100% free** for almost every Indian micro-school and homeschool co-op — turning co-op organizers into natural advocates for `Aya Learn`.
7. **Organic Content Funnel:**
   - Use `Math-To-Manim` locally to publish short, crisp NCERT visual explainer reels (YouTube Shorts / Instagram) linking back to the free interactive Marble Mastery Graph at `aya.shamik.app/learn`.

---

## 4. Bharatiya / Dharmic Education Movement & BORI (`BharatVidya`) Analysis

### What the Movement Is
1. **Bhandarkar Oriental Research Institute (BORI), Pune -> `BharatVidya` (`bharatvidya.in`):**
   - Founded in 1917 (28,000 ancient manuscripts, *Mahabharata Critical Edition*), BORI launched **BharatVidya** to bring scholarly, primary-source **Indian Knowledge Systems (IKS)** online — covering Vedas, Upanishads, Epics, Arthashastra, Chhatrapati Shivaji Maharaj's statecraft, Indian Mathematics & Astronomy, Temple Architecture, Ayurveda, and Sanskrit (including Marathi courses), with **NEP-compliant Academic Bank of Credits (ABC)** partnerships.
2. **Official NEP 2020 / NCERT NCF Frameworks:**
   - **Panchakosha Vikas** (*Taittiriya Upanishad* 5-layer holistic development: *Annamaya* physical, *Pranamaya* vital/energy, *Manomaya* emotional, *Vijnanamaya* intellectual, *Anandamaya* joy/creativity) is now embedded directly into NCERT's NCF-FS & NCF-SE.
   - **Panchapadi** (5-step learning cycle: *Adhiti* Engage -> *Bodha* Understand -> *Abhyasa* Practice -> *Prayoga* Apply in real life -> *Prasarana* Share/Teach) is NCERT's official lesson pedagogy.
3. **Grassroots Neo-Gurukuls & Dharmic Homeschoolers:**
   - Fast-growing network of families and small 15–25 kid Neo-Gurukuls blending modern STEM/AI with Sanskrit, Vedic Math, Yoga, Samskaras, and ecology.

### Recommendation: Should Aya Include It? **YES — Smartly & Non-Polarizingly**
1. **Use `Panchapadi` + `Panchakosha` as `Aya Learn`'s Native Pedagogy:** Structure every Learn-Your-Way chapter around the 5-step *Panchapadi* mastery flow and organize the **Holistic Progress Portfolio** around the 5 *Panchakosha* dimensions. This delights both mainstream CBSE/IGCSE parents and Bharatiya/Gurukul families while being 100% NEP 2020 compliant.
2. **Offer an Opt-In "Bharatiya Knowledge Systems (IKS)" Track:** Include Indian Math/Astronomy, Sanskrit, Itihasa, Nyaya (logic/debate), and Ecology as an elective track on the Marble graph, grounded in authentic scholarship (and explore partnering/linking with **BORI `BharatVidya`** rather than unverified internet lore).
3. **Serve Neo-Gurukuls via `Aya Campus`:** Free for ≤25 students fits Neo-Gurukuls and Dharmic micro-pods immediately.

---

## 5. Research Phase Complete — Next Real-World Step
Stop desk research here. Before building further:
1. Talk to **3–5 real parents, homeschoolers, or micro-school founders** (e.g., Thane/Mumbai/Pune/Goa networks) and show them the live Marble Mastery Graph + NIOS guide concept.
2. Run `/plan` to turn this complete research foundation into a crisp phased build roadmap.
