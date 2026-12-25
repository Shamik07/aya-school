# Aya — Two-Pathway Strategy & Workspace Architecture

> Prepared: 2026-12-15 · Domain: `aya.shamik.app` · Inspired by Vidhi (`Work/LegalAI`) two-workspace model

## Core Thesis (Anti-Predatory EdTech)

Traditional Indian EdTech is crowded, noisy, and scarred by predatory sales tactics (Byju's, aggressive coaching cartels, hidden ERP fees). At the same time, parents and students are burning out on rigid factory-model schooling and moving toward **self-paced mastery, micro-schools, homeschooling, and verifiable certifications** (NIOS, CBSE Private, Cambridge IGCSE, skill portfolios).

Instead of competing head-on in the race-to-the-bottom ERP war, Aya splits into **two cohesive workspaces under one roof** (mirroring Vidhi's prove-value-first model):

---

## Workspace 1: `Aya Campus` (Traditional School & Micro-School OS — Free / Ultra-Low-Cost)

- **Positioning:** The honest, anti-predatory school operating system. Free for small schools/micro-schools/co-ops (or ultra-cheap flat tier with zero hidden fees).
- **Purpose:** Wins trust, institutional distribution, and real-world usage without fighting high-CAC enterprise sales wars.
- **Tech Path:**
  - Evaluate & test legacy `aya-php` (788 routes, 330 tables) in ARM64 Docker now.
  - Build out `aya-flutter` UI and gradually migrate high-value modules to `Kankal` (Rust gRPC + Postgres) later.

---

## Workspace 2: `Aya Learn` (Next-Gen AI/ML Mastery, Homeschool & Certification OS — Flagship)

Built on three open-research breakthroughs + `Kankal` (`web` React 19 + `fastapi` Gemini + `flutter`):

### 1. Open Concept Dependency Graph (`withmarbleapp/os-taxonomy`)
- **Source:** [github.com/withmarbleapp/os-taxonomy](https://github.com/withmarbleapp/os-taxonomy) (Lionel Mora / Marble — ODbL 1.0 / CC BY-SA 4.0).
- **What it gives Aya:** 1,912 concepts + 4,000+ prerequisite dependency edges aligned with **NCERT & CBSE** (plus US, UK, Australia, Canada).
- **In Aya Learn:** Every learner gets a live visual **Mastery Graph** showing what they have mastered, what prerequisite is blocking them, and their exact path to grade/exam readiness.

### 2. AI-Augmented Multimodal Textbooks (`arXiv:2509.13348` — Google LearnLM "Learn Your Way")
- **Source:** [arXiv:2509.13348](https://arxiv.org/abs/2509.13348) ("Towards an AI-Augmented Textbook").
- **What it gives Aya:** A proven two-step pipeline:
  1. **Personalize** NCERT / open textbook chapters to the learner's reading level and personal interests (sports, space, coding, music).
  2. **Transform** into multimodal views: immersive text, mind maps, audio lessons, narrated slides, illustrations, and embedded mastery checks.

### 3. Persistent Socratic Tutor (`HKUDS/DeepTutor` pattern)
- **Source:** Prof. Chao Huang / HKU Data Intelligence Lab (`HKUDS/DeepTutor`).
- **What it gives Aya:** RAG + Knowledge Graph memory that retains a student's misconceptions, learning pace, and mastery history across months — never resetting like a generic ChatGPT window.

### 4. Homeschooling & Certification Bridge (The Unmet Gap)
- Maps a learner's Marble Mastery Graph directly to recognized certification tracks:
  - **India:** NIOS (Class 10 / 12 Open Schooling), CBSE Private / NEP Holistic Progress Card.
  - **Global / Alternative:** Cambridge IGCSE private candidate, AP, and verifiable project/skill portfolios.
- Gives homeschooling parents a **daily calm dashboard** (15-min parent check-in, weekly mastery proof, zero curriculum guesswork).

---

## How the Two Workspaces Reinforce Each Other

| Dimension | Workspace 1: `Aya Campus` | Workspace 2: `Aya Learn` |
|---|---|---|
| **Audience** | Traditional schools, micro-schools, co-ops | Homeschooling families, independent learners, progressive teachers |
| **Pricing** | Free / ultra-cheap (trust & distribution wedge) | Fair transparent subscription (parents/learners pay for genuine mastery) |
| **Core Moat** | 330-table proven school workflows + zero predatory lock-in | Marble NCERT/CBSE Mastery Graph + Learn-Your-Way Textbooks + DeepTutor Memory |
| **Shared Foundation** | `Kankal` monorepo (`web`, `flutter`, `fastapi`, `rust`), Oracle Cloud ARM64 + Caddy (`aya.shamik.app`) | Same auth, AI engine, and Flutter/Web design system |

## Open-Source AI Education Building Blocks (Commercial-Friendly Licenses)

All 7 open-source references below can be combined or adapted inside `Aya Learn`:

| Project | License | Core Capability | Role in Aya Learn |
|---|---|---|---|
| **Marble (`withmarbleapp/os-taxonomy`)** | ODbL 1.0 / CC BY-SA 4.0 | 1,912 concepts + 4,000+ prerequisite edges (NCERT/CBSE + US/UK/AU/CA) | **v1 Core:** Visual Mastery Graph & prerequisite engine |
| **LearnLM *Learn Your Way* (`arXiv:2509.13348`)** | Research paper | 2-step AI textbook personalization + multimodal transforms (text, mind map, audio, slides, quiz) | **v1 Core:** AI-Augmented Chapter Transformer |
| **DeepTutor (`HKUDS/DeepTutor`)** | Apache 2.0 | RAG + Knowledge Graph 1-on-1 tutor, learning path, error-tracking notebook | **v1.5:** Persistent Socratic tutor & error notebook |
| **OpenMAIC (`THU-MAIC/OpenMAIC`)** | MIT | Multi-agent interactive classroom, 3D visuals, physics/chem sims, mini-games | **v2:** Interactive science/math labs |
| **VisualLearning Skill (`andrewalumkal/...`)** | MIT | Agent skill generating interactive HTML/SVG teaching simulations | **v1.5:** Interactive concept widgets inside chapters |
| **Math-To-Manim (`HarleyCoops/...`)** | MIT | AI math & physics animation video generation (Manim/Blender) | **Marketing + Content:** Explainer reels & visual lessons |
| **StoryCraft (`cn-vhql/...`)** | MIT | Bilingual AI picture book generator (ages 3–5, PDF export) | **Early Years Track:** Pre-K / KG personalized storybooks |
| **OpenLingo (`pretzelai/...`)** | MIT | AI language conversation, speaking/listening, spaced repetition (15+ langs) | **Language Track:** Spoken English / Hindi / regional practice |

## Next Build Milestone
- Pull `withmarbleapp/os-taxonomy` locally, scaffold `aya.shamik.app` from `Kankal` (`web` + `fastapi` + `flutter`), and ship the interactive **Aya Learn v1** prototype (live NCERT/CBSE Mastery Graph + Learn-Your-Way Chapter Transformer) while keeping `Aya Campus` (`docker/legacy/`) running cleanly alongside.
