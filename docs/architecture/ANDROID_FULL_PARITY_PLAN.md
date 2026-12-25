# Aya — 100% Native Android Parity Master Plan (Material 3 + Web/Mobile)

> **Status:** Approved via Interactive Architecture Interview (`/grill-me`, 2026-12-20)
> **Authority Baseline:** `stacks/mobile/android-native/` (`Ver Uday 1.33` — 2,160 Java files, 270 Activities, 207 Fragments, 42 ViewPager hubs, 92 Create/Edit/View workflows) + read-only `stable/aya` (221 Flutter views)
> **Target Surface:** `stacks/flutter/` (`flutter-web` on `app.aya.shamik.app` + `flutter-mobile` Android/iOS) backed strictly by shared REST/OpenAPI contracts (`spec/openapi/aya-v1.yaml` via `AYA_API_BASE_URL`)

---

## 1. Anti-Flattening Mandate

Earlier Wave 1/B work delivered only 14 consolidated Flutter overview screens while `stacks/mobile/android-native/` contains 477 UI units (270 Activities + 207 Fragments). **Read-only summary lists are never accepted as parity for CRUD forms or interactive engines.** Every stage below is gated by:

1. Real post-login Native Android reference screenshots (`marketing/screenshots/android-native/`).
2. Explicit per-workflow Create/Edit/View and interactive state acceptance tests in `spec/parity/ANDROID_100_PARITY_CHECKLIST.md`.
3. Live end-to-end verification across both Mobile (`<600px`) and Desktop/Tablet (`>=840px`) viewports.

---

## 2. Locked Product & Architectural Decisions (ADR-P01 through ADR-P11)

| ID | Decision Area | Locked Choice |
|---|---|---|
| **ADR-P01** | **Feature Perimeter** | **Full Product Parity:** Port 100% of real Native Android modules (including valuable former "Bucket 4" modules: Campus Social, Clubs, Events, Forum Polls, News, Contextual Chats, Staff `Assign`/`Plan` Workflows, Teacher `Vacancies` & Candidate Resumes, `Alumni`, `School Bus` & `Locate My Child`, `Guest` Microsites, and `Main` Super-Admin). Retire **only** dead/unsafe stubs (`gif.php` custom GIF CMS, `contribute.php` 97-line stub, `temporary/*` scripts, HTTP cron routes, and `DetectorActivity`/TFLite child camera biometrics). |
| **ADR-P02** | **11 Role Shells & M3 Role Accents** | Preserve all **11 role experiences & sub-tiers**: **Junior Kids 12-tile visual OS** (`MainKidsActivity`), Senior `Student`, `Teacher` (`TypeA` Class Teacher vs `TypeB` Subject Teacher), `Guardian` (`Type A/B/C`), `Staff` (`Type A` General, `Type B` HR/Leaves/Eval, `Type C` Payroll, `Type D` Full Admin), `Principal`, `SchoolAdmin`, `Trustee`, `ExStudent` (Alumni), Public `Guest` explorer, and `Main` Founder Super-Admin console. Each role gets a distinct **Material 3 semantic seed accent** so active context is unmistakable, replacing legacy gender-split student colors (`MaleStudent`/`FemaleStudent`) with an inclusive Student accent (plus user-selectable accent in Settings). |
| **ADR-P03** | **30 Domain Hubs + Adaptive M3 Master-Detail** | Keep all **30 recognizable domain hubs** and all **92 Create/Edit/View workflows** intact. Render as **single-objective screens/steppers on Mobile (`<600px`)** and **2-pane Material 3 Master-Detail / right-hand inspector + breadcrumb trees on Web/Tablet (`>=840px`)**. |
| **ADR-P04** | **Unified 12-Context Messaging Engine** | Replace direct Firebase Realtime DB coupling across Android's 12 chat screens (`Chat`, `Lecture Doubts`, `Live Session Chat`, `Enquiry Chat`, `Club Chat`, `Event Chat`, `News Comments`, `Discuss Comments`, `Assign Chat`, `Plan Chat`, `Vacancies Chat`, `Support/Founder Chat`) with one self-hosted **Contextual Thread API** (`/api/v1/threads/{context_type}/{context_id}/messages` with `after_id` delta-sync) + one reusable M3 Thread widget, enforcing tenant isolation and `chatActive` child-safety controls. |
| **ADR-P05** | **Live Video Classrooms, Video Pop-Quizzes & Kids Calling** | Replace legacy `jitsi-meet-sdk` (2–4 GB server RAM if self-hosted) with a 2-tier 0-`hosted-server`-RAM architecture: **(1)** External meeting URLs (`Google Meet` / `Zoom` / external `Jitsi` via `url_launcher`, \$0 & 0 RAM) + **(2)** **LiveKit (`livekit_client`, Apache-2.0 open-source, 50 GB/mo free tier, 0 `hosted-server` RAM)** for embedded in-app live classrooms paired side-by-side with Session Chat & Period Roll-Call; build the full **Interactive Video Player with Timestamped Pop-Quiz overlays & leaderboard** (`youtube_player_iframe` + HLS from R2); modernize Junior Kids 1-tap `Mom`/`Dad` tiles to `tel:`, WhatsApp, or instant LiveKit/room call. |
| **ADR-P06** | **5 Native Interactive Learning & Exam Grading Engines** | Build all 5 engines natively in Flutter (Web + Mobile), 100% deterministic and free of consumer Gemini API on child flows: **(1)** Timed Quiz Gameplay + audio cues + Leaderboards, **(2)** 3D Flip-Card Flashcard decks + Favorites, **(3)** Playable Conversation Game + builder + leaderboard, **(4)** Question Bank + Multi-Section Question/Solution Paper Generator (PDF/print export + exam attachment), and **(5)** `CustomPainter` Canvas Red-Pen Handwritten Answer-Sheet Markup & Marks Grader backed by Unified DMS. Tag content by `App Structure` chapter for seamless `Aya Learn` Marble Mastery Graph integration. |
| **ADR-P07** | **\$0 Maps (`flutter_map`), Bus Fleet & Opt-In Child Location** | Replace billed Google Maps SDK with **\$0 `flutter_map` (OpenStreetMap / MapLibre tiles, optional custom tile override)** across `Guest Map of Schools`, `School Microsite Location`, `School Bus` fleet/driver/student CRUD, and `Locate My Child` (strictly **opt-in per Guardian**, off by default, verified RBAC, 24-hour rolling `location_log` retention). |
| **ADR-P08** | **Direct UPI (Mobile Deep-Link + Web QR) & Fee/Bill Receipts** | Port Android's zero-commission **Direct School UPI (`receiverUpiId`, `gstin`, `lateFeeApplied`)** + **Manual Counter Collection (`collectedMethod`)** idempotently across Student Fees and School SaaS Subscription Bills, adding **automatic Dynamic UPI QR Codes on Desktop Web**, 1-tap `upi://pay` on Mobile, UTR verification, auto-archived DMS PDF receipts, and a pluggable Razorpay/Stripe webhook hook. |
| **ADR-P09** | **4-Stage Registration, OTP, Admin Approval & Android Demo Unlock** | Add credential-free Demo/API Role Sign-In to Native Android `LoginActivity` (debug/demo builds) to unlock emulator inspection and post-login screenshot capture across all 11 roles; port **Instant Guest Mode + 4-Stage Self-Registration + Pluggable Email/SMS OTP + School Admin Approval Queue + Google OAuth / Password Sign-In** to `/api/v1/auth/*` and Flutter. |
| **ADR-P10** | **Full School & Back-Office DMS 2.0 + Cloudflare R2 (\$0 Free Tier)** | Upgrade DMS v1 into the **8-pillar School & Back-Office DMS 2.0** serving Academic roles **and** School Backend Staff (`StaffTypeA` Front-Desk/Registrar, `StaffTypeB` HR, `StaffTypeC` Accounts/Vendors, `StaffTypeD` Estate/Transport/Ops, `Exam Cell`): **(1)** Nested folder tree + batch multi-file scan upload, **(2)** Inline **`pdfrx` PDF & zoomable image previewer**, **(3)** **Department-scoped Back-Office RBAC** (`admissions_office`, `hr_confidential`, `accounts_finance`, `operations_compliance`, `exam_confidential`), **(4)** **Checklists, Batch Verification Queue, Missing-Doc Follow-ups & Physical Original Custody Register** (`dms_physical_custody`), **(5)** **Statutory Inward/Outward Dispatch ("Dak") Register** (`dms_dispatch_register`), **(6)** **1-Click Certificate, HR Letter & Finance Voucher Generator** (with Original vs Duplicate TC tracking), **(7)** **Compliance & Expiry Radar** (Bus RC/Insurance/Fitness/Driver Licenses, Fire/Building NOCs, Board Affiliation, POCSO/Police checks, AMCs), and **(8)** **Embedded `<EntityDocumentVault />`** across Student, Staff, `CashFlow` Vendor Bills, `SchoolBus`, Leave/HR Requests, Admissions, Resumes, Exams, Fees, and Galleries — backed by **Cloudflare R2 (`aya-dms`)**. |
| **ADR-P11** | **5-Stage Gated Execution** | Deliver in 5 verified stages (Stages 0 -> 4) rather than a single monolithic pass, starting immediately with Stage 0 visual truth & infrastructure. |
| **ADR-P12** | **Client Engineering Focus & 2026 Library Stack** | Focus all new feature, DMS 2.0, and 2026 library engineering (`pdfrx`, `livekit_client`, `youtube_player_iframe`, `crop_your_image`, `pro_image_editor`/`CustomPainter`, `flutter_map`, `qr_flutter`, `fl_chart`, `flutter_secure_storage`, `google_sign_in` v7+ OIDC) on **Flutter (`flutter-web` + `flutter-mobile` Android/iOS)**, while applying the **6 surgical SDK 35 / Play Store safety fixes** to `stacks/mobile/android-native/` (purging dead Google/Firebase SDKs, `TrollActivity`/`SoundMeter` toxic permissions, `<queries>`, `LoginActivity` `SDK_INT` bug, and Scoped Storage). |

---

## 2.5 Approved 2026 Modern Library Mapping (`stacks/flutter/` + `stacks/backend/php/`)

| Capability | Retired Android Tech | Approved 2026 Stack |
|---|---|---|
| **Live Classrooms** | `jitsi-meet-sdk:5.1.0` | External room URLs (`url_launcher`) + **LiveKit (`livekit_client`, Apache-2.0)** with backend-signed room JWTs |
| **Document Preview** | `http://docs.google.com/gview` WebView | **`pdfrx` (PDFium, MIT)** + Flutter `InteractiveViewer` / `Image.memory` |
| **Document Storage** | `firebase-storage:19.1.1` | **Unified DMS 2.0 (`/api/v1/dms/*`)** on **Cloudflare R2 (`aya-dms`)** + `LocalDiskStorageAdapter` |
| **Answer Markup & Crop** | `photoeditor:0.3.3` + `ucrop:2.2.0` | **`pro_image_editor` / `aya_ui` `CustomPainter` stroke canvas** + **`crop_your_image`** (pure Dart, 0 `.so`) |
| **Video & Pop-Quizzes** | `YouTubeAndroidPlayerApi.jar` (2013) | **`youtube_player_iframe` (`^5.2+`)** (`youtube-nocookie.com`) + **`media_kit` / HLS on R2** |
| **Auth & Google Login** | `play-services-auth:17.0.0` (`GoogleApiClient`) | **`/api/v1/auth/*` Bearer Sessions** + **`POST /api/v1/auth/oidc`** (`google_sign_in` v7+ Credential Manager / GIS) + `flutter_secure_storage` |
| **Maps & Transit** | `play-services-maps:17.0.0` + `GoogleDirection` | **`flutter_map` (`^8.x`) / MapLibre** + **OpenFreeMap / Protomaps PMTiles** (\$0) |
| **UPI Fee Checkout** | Unverified `upi://pay` `onActivityResult` | **NPCI `upi://pay` QR (`qr_flutter`) + mobile deep-link -> `pending_verification` + 12-digit UTR Admin reconciliation** (+ optional Razorpay/Cashfree webhook) |
| **Charts & Gauges** | `FitChart:1.1.2` (2016) | **`fl_chart` (MIT)** + `aya_ui` radial progress primitives |

---

## 3. Five-Stage Execution Roadmap

### Stage 0 — Visual Benchmark, Master Checklist & Cloudflare R2 Cutover (Active Now)
- Unlock credential-free 11-role Demo/API Sign-In in Native Android (`LoginActivity` debug/demo showcase drawer/picker populating `SharedPreferences` + role fixtures across `Junior Kids`, `Student`, `Teacher A/B`, `Guardian A`, `Staff D`, `Principal`, `SchoolAdmin`, `Trustee`, `ExStudent`, `Guest`, `Main`).
- Boot local Android emulator, traverse post-login Native Android role homes and domain hubs, and capture real reference screenshots into `marketing/screenshots/android-native/`.
- Provision Cloudflare R2 bucket (`aya-dms`) and wire `S3CompatibleStorageAdapter` on `hosted-server` (or document exact token step if Cloudflare account R2 activation is gated in dashboard).
- Lock `spec/parity/ANDROID_100_PARITY_CHECKLIST.md` as the completion gate for Stages 1–4.

### Stage 1 — 11 Role Shells, M3 Role Accents, 4-Stage Onboarding & Core Campus ERP CRUD
- Role-aware shell engine (`11` roles + sub-tiers, role seed colors, **Junior Kids 12-tile visual grid**, **Guest explorer shell**, **`Main` Super-Admin shell**).
- Instant Guest Mode + 4-Stage Self-Registration + OTP Verification + School Admin Approval Queue.
- Full CRUD for **7-level `App Structure` Curriculum** (`Stream -> Course -> Year -> Sem -> Unit -> Subject -> Chapter`).
- Full CRUD for **`School Structure`** (`Classes`, `Divisions`, `Division Monitors`, `Classrooms`, `Teacher-Class-Division-Subject` allocations).
- Full CRUD for **11-Role `Manage Users` & `School Users`** + Parent-Student linking + **Embedded Student/Staff DMS Document Vaults** (with Admin Verification toggle).
- Full CRUD for **Timetable** (15-day daily + master template builder) and **6-Mode Attendance** (including Hourly Staff + Attendance Wand).

### Stage 2 — Interactive Learning, Live Classrooms, Exam Paper Generator, Canvas Grader & 360° Evaluations
- **Timed Quiz Gameplay Engine** (audio cues, instant scoring, subject/chapter decks, `QuizLeaderBoard`).
- **Interactive Video Lecture Player + Timestamped Pop-Quizzes** + `PopQuizLeaderBoard` + `Library` 4-tab media viewers & `Manage Content` CRUD.
- **3D Flip-Card Flashcard Study Engine** + Favorites + **Playable Conversation Games** + builder + leaderboard.
- **Live Classrooms & Session Planner** (Jitsi Meet embed/launch + custom room URLs + Live Session Chat + Multi-Page Lesson Planner CRUD).
- **3-Tier Exam Center CRUD** (Unit, Main/Term, Practice) + **Question Bank & Multi-Section Question/Solution Paper PDF Generator** + **Canvas Red-Pen Handwritten Answer-Sheet Markup Grader** (`AnswerImageEditor` parity) + **Exam Coach Goals CRUD** + **4-Tab Assignment Giving/Submission/Grading** + **Smile-Rating Feedback** + **360-Degree Student/Teacher/Staff Evaluations**.

### Stage 3 — Fees + Direct UPI/QR Checkout, Payroll, SaaS Billing, Staff Workflows, Hiring & Alumni
- **6-Tab Fees CRUD + Direct School UPI Checkout** (1-tap `upi://pay` on mobile + Dynamic UPI QR on web + Manual Counter Collection + GSTIN/late-fee + DMS PDF receipts).
- **Monthly Cashflow CRUD & 4-Tab Staff Payroll** (Salary Packages, Monthly Runs, Employee Salaries, My Payslips) + **SaaS Subscriptions & Client Billing**.
- **Staff `Workflow` Hub** (Multi-step `Assign` tasks + `Plan` projects + unassigned staff + contextual chats).
- **Teacher `Vacancies` / Hire Tutor (6-tab) & `Applications` Candidate Resume Portal (5-tab + DMS resume)** + **`Alumni Management`**.

### Stage 4 — Unified 12-Context Messaging, Campus Social, 14-Tab Guest School Microsites & `flutter_map` Transit
- **Shared 12-Context Thread API & M3 Chat Widget** wired across Direct/Group Chat, Doubts, Live Sessions, Enquiries, Clubs, Events, News, Discuss, Assign, Plan, Vacancies, and Support/Founder Desk.
- **Campus Social Hub:** `Clubs` (5-tab), `Events` (4-tab + itineraries), `Discuss` Forum Polls & Flagged Moderation (`ReviewDiscuss`), and `Campus Buzz / School News` Flip-Reader + Student Article submission/review.
- **14-Tab Public Guest School Microsite & 10 CMS Editors** + **\$0 `flutter_map` Public Map of Schools, School Bus Fleet CRUD, and Opt-In `Locate My Child`** + **Medical Emergency detailed profiles**.
- Full side-by-side Native Android vs Flutter M3 visual gallery, conformance gate, and production deploy to `hosted-server` & Cloudflare Pages.
