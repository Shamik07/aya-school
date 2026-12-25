# Aya Tanaji Ideas Ledger (Approved Builds & Future Backlog)

> **Purpose:** Single living ledger tracking **approved 200% upgrades** (ready for build after blueprints finish) and **future / moonshot ideas** surfaced across Buckets 0–9.
> **Design System:** [DESIGN.md](../../DESIGN.md)
> **Guardrail:** All ideas must respect **one screen, one objective, one intent** and strict **under-18 child safety** (zero consumer Gemini API, zero camera biometrics, zero auto-started background GPS).

---

## 1. Approved for Build

| ID | Bucket | Idea | Effort | Impact | Summary |
|---|---|---|---|---|---|
| `B0-1` | Bucket 0 | **Role-Adaptive Mobile Bottom Nav + 1-Tap Avatar Context Pill** | `S–M` | Pitch-Winner | Moves `Today`/`Overview` to Tab 0 on `<600px`, trims generic tabs to 4–5 role-specific tabs, and puts Child/Role/School switching in 1 tap from any viewport. |
| `B0-3` | Bucket 0 | **Junior Kids Grown-Up Gate + Safe-Call Fix** | `S` | High | Fixes broken Mom/Dad call resolution inside `JuniorKidsHomeView`, removes `?? 1` fallbacks and `FittedBox(fit: BoxFit.fill)`, and gates `Switch`/`Exit`/external links behind a parental PIN. |
| `B1-1` | Bucket 1 | **Exception-First 10-Second Roll Call** | `S` | Pitch-Winner | Pre-fills approved leaves and morning homeroom absences, defaults remaining students to Present, confirms in 1 CTA (`Confirm 38 Present, 2 Absent`) with `Undo`. |
| `B1-2` | Bucket 1 | **1-Click Teacher Substitution Finder** | `M` | Pitch-Winner | Connects `Leave/Absent -> Ranked Free Teachers -> timetable_daily override + Notice` to resolve uncovered periods live at 7:45 AM. |
| `B1-3` | Bucket 1 | **WhatsApp-Ready Notice Broadcast + Live Read-Receipt Pulse** | `M` | Pitch-Winner | Adds `Seen 94/120`, `Remind Unseen`, urgent `Acknowledge`, and 1-tap WhatsApp summary share card. |
| `B2-1` | Bucket 2 | **1-Screen SpeedGrader Workstation** | `M` | Pitch-Winner | Inline native PDF left + tabular marks, 1-tap feedback chips, `j/k` & `⌘↵` next-student advance. |
| `B2-2` | Bucket 2 | **1-Tap Post-Class Pulse at Session Exit** | `S` | Pitch-Winner | `"Did today's lesson click?"` (`Got it / Need help` + optional doubt) right inside Live Session exit. |
| `B4-1` | Bucket 4 | **Spaced-Review Flashcards** | `S` | Pitch-Winner | 5-stage review schedule, swipe `Still Learning`/`Got It`, `Space` + `←/→` + `S`/`G` shortcuts (`150ms` flip). |
| `B4-2` | Bucket 4 | **Interactive Video Pop-Quiz Timeline Studio** | `M` | Pitch-Winner | Draggable quiz stops directly on scrubber + `mm:ss` stepping + 2-pane/3-pane studio. |
| `B4-3` | Bucket 4 | **Daily Streak & Kind Class Leaderboard** | `S` | Pitch-Winner | Effort streak + 1 free freeze/week + Top 3 podium + no public bottom ranks + `"Keep my score private"` toggle. |
| `B4-4` | Bucket 4 | **Kid-Safe Illustrated Storybook & On-Device Audio Reader** | `M` | Pitch-Winner | `#FAF9F6` cream spread, offline vector art, OS-native TTS (`flutter_tts` / Web `SpeechSynthesis`, zero cloud AI). |
| `B4-5` | Bucket 4 | **Quiz "Zero-Panic" Focus Arena** | `S` | High | `A–D` keys, Practice Mode (no timer), 3-heart HUD, and `"Practice missed questions"`. |
| `B4-6` | Bucket 4 | **One-Tap Content-to-Class Linker + Cleanup** | `S` | High | Assign library items to classes in 1 tap; retires 4 GIF classes + 2 dead stubs + `activity_settings` clone. |
| `B4-M1` | Bucket 4 | **Moonshot: Deterministic "5-Minute Daily Quest"** | `L` | Pitch-Winner | 3 due flashcards + 2 weak-chapter quiz Qs + 1 short video clip, deterministic with zero AI. |
| `B4-M2` | Bucket 4 | **Moonshot: Offline Classroom "Quiz Live!" Host Mode** | `L` | Pitch-Winner | Teacher projects QR/PIN for live team rounds over local/low-bandwidth sync (zero AI/biometrics). |
| `B5-2` | Bucket 5 | **Bulk CSV Roster Importer + Sibling Deduplicator** | `M` | Pitch-Winner | Deterministic mapper with preview merges siblings under one Family Profile by phone/email, assigns roll numbers, and invites 1,000+ users in minutes. |
| `B5-5` | Bucket 5 | **Public QR-Verified Certificate & TC Portal** | `S` | Pitch-Winner | Generated TC/Bonafide/80C/Experience PDFs embed a signed QR opening a zero-login status page with verified file match, Original/Duplicate count, and revocation state. |
| `B6-1` | Bucket 6 | **Zero-MDR UPI QR + Optional Gateway Checkout** | `M` | Pitch-Winner | Invoice-tagged UPI QR/link works with zero-fee school UPI or optional BYO Razorpay/Cashfree, using `fee_student_id + client_tx_id` idempotency keys and backoff retry to prevent double-charges. |
| `B6-4` | Bucket 6 | **1-Click Attendance-Synced Payroll & NEFT Export** | `M` | Pitch-Winner | Replaces 20-checkbox forms with dynamic templates, pulls deterministic LOP from leaves, calculates EPF/ESI/PT/TDS, locks months atomically, and exports bank NEFT CSV + PDF payslips. |
| `B7-1` | Bucket 7 | **Unified Work Hub & Checklist Templates** | `S` | Pitch-Winner | Merges Task/Project tabs into one status board, fixes the steps NPE crash with inline drag-reorder checkboxes, adds reusable Checklist Templates, and turns `Who's Free` into a 1-tap workload balancer. |
| `B7-2` | Bucket 7 | **Per-Job Applicants Board & Demo Scorecard** | `M` | Pitch-Winner | Replaces flat hiring tabs with per-job boards (`Applied -> Shortlisted -> Interviewing -> Offer -> Hired`), native PDF resumes (retiring `gview` and inverted GZip), demo rubrics, and confirmed `Hire to Staff`. |
| `B8-1` | Bucket 8 | **Kid-Safe Messenger & Quiet Hours** | `M` | Pitch-Winner | Unifies class broadcasts and chats with deterministic isolation (no adult/guest/alumni-to-minor DMs, faculty-moderated student rooms), Teacher Quiet Hours (`7 PM–7 AM` queue), and an M3 Group Info sheet. |
| `B8-2` | Bucket 8 | **Campus Magazine & Editorial Studio** | `M` | Pitch-Winner | Turns 6-FAB `NewsRead` and 3-screen forms into a swipeable magazine with docked comments, inline block composer, and 1-tap Faculty Review; fixes Guest `CampusBuzz` crash (PII-free). |
| `B9-1` | Bucket 9 | **Live Web Microsite & Fee Estimator** | `M` | Pitch-Winner | Turns 17-tab `SchoolActivity` into a shareable `aya.shamik.app/s/<slug>` site + 5-section profile, merges 5 people editors, fixes 6 crashes, and adds an installment estimator + `Ask Admissions`. |
| `B9-3` | Bucket 9 | **Bus Roll Call & Vehicle-Only ETA** | `M` | Pitch-Winner | Fixes `SchoolBusFragment` NPE, replaces `REMOVE` with `Boarded/Dropped/Absent` roll call, and uses opt-in bus/attendant GPS only (zero child GPS) for deterministic stop-milestone parent ETAs. |

---

## 2. Future / Moonshot Backlog (Saved for Later Waves)

| ID | Bucket | Type | Idea | Effort | Impact | Notes |
|---|---|---|---|---|---|---|
| `B0-2` | Bucket 0 | Upgrade | **Aya Daily Pulse** | `M` | Pitch-Winner | Deterministic anomaly & parent digest card (`"Class 7B down 18%"` / `"Checked in 8:12 AM · 1 due · Fees clear"`) + 1-tap Copy WhatsApp Summary. Zero LLM API. |
| `B0-4` | Bucket 0 | Upgrade | **Desktop `Cmd/Ctrl+K` Command Palette + 3-Zone 8:30 AM Workstation** | `M` | Pitch-Winner | Thin KPI strip + Live Action Queue + Today's Pulse feed above the fold on `>=1200px`. |
| `B0-5` | Bucket 0 | Upgrade | **60-Second Zero-Friction Onboarding** | `M` | High | Email/Phone 6-digit code + Invite QR, retiring 9-screen legacy gauntlet and Firebase AuthUI. |
| `B0-M1` | Bucket 0 | Moonshot | **Pre-Reader "Today at School" Picture Strip + Local Read-Aloud** | `L` | Pitch-Winner | Tactile Junior Kids routine strip (`Circle Time -> Art -> Lunch -> Home`) with offline local audio labels. |
| `B1-4` | Bucket 1 | Upgrade | **Unified Campus Calendar + `.ics` Sync** | `M` | High | Overlays Timetable + Holidays + Exams + Approved Leaves with Google/Apple Calendar feed export. |
| `B1-5` | Bucket 1 | Upgrade | **Absence-Streak Early-Warning Radar** | `S` | High | Flags `3+ consecutive days` missed or trending `<75%` with empathetic `Message Parent` shortcut. |
| `B1-6` | Bucket 1 | Upgrade | **Atomic Leave-to-System Sync** | `S` | High | Approving leave auto-updates Roll Call, Substitution Finder, and Staff Timesheet. |
| `B1-M1` | Bucket 1 | Moonshot | **"Morning Brief" Deterministic Role Snapshot** | `L` | Pitch-Winner | 6:45 AM role-specific JIT brief generated deterministically with zero LLM and zero child PII exposure. |
| `B1-M2` | Bucket 1 | Moonshot | **Zero-Biometric Offline Classroom Check-In** | `L` | Pitch-Winner | Rotating signed QR/NFC badge tap for staff/senior check-in + offline idempotent queue (zero child camera biometrics). |
| `B2-3` | Bucket 2 | Upgrade | **Auto-Linked Teaching Loop (`Slide -> Live -> HW -> Doubt`)** | `M` | Pitch-Winner | Bidirectional IDs linking lesson slides, live sessions, homework, and student doubts. |
| `B2-4` | Bucket 2 | Upgrade | **Deterministic "Confused Topic Radar"** | `S` | Pitch-Winner | Zero-LLM ranking of chapters with highest `Need help` % & open doubts -> 1-tap `Schedule Recap`. |
| `B2-5` | Bucket 2 | Upgrade | **"Answer Once, Help Everyone" Anonymized Class FAQ** | `S` | High | Converts a resolved doubt into a zero-PII pinned FAQ card on the chapter slide. |
| `B2-6` | Bucket 2 | Upgrade | **Native Swipe Slide Reader & Drag-Reorder Composer** | `M` | High | Story-style `PageView` reader + inline `+ Page` / `Duplicate as Template` studio. |
| `B2-M1` | Bucket 2 | Moonshot | **"Replay My Class in 30 Seconds"** | `L` | Pitch-Winner | Deterministic 3:30 PM 3-card Story recap for parents/students (zero LLM, zero child PII). |
| `B2-M2` | Bucket 2 | Moonshot | **Offline Paper-to-Submission Smart Capture** | `L` | Pitch-Winner | On-device edge-detect + multi-page PDF stitch (zero cloud AI/biometrics) feeding SpeedGrader. |
| `B5-1` | Bucket 5 | Upgrade | **Board-in-a-Box Setup & 1-Click Year Rollover** | `M` | Pitch-Winner | Seed CBSE/ICSE/State classes, subjects, chapters, and doc rules in 60s; dry-run promote cohorts (`9A -> 10A`, `12 -> Alumni`) with atomic Undo. |
| `B5-3` | Bucket 5 | Upgrade | **Unified Directory, Org-Chart & Teacher Workload Matrix** | `M` | High | Replaces 19 fragmented user/assignment screens with one Role-Chip directory, Principal->HOD->Staff tree, and `Division × Subject` weekly-hours conflict grid. |
| `B5-4` | Bucket 5 | Upgrade | **Keyboard Verification Queue + Missing-Doc Chaser** | `S` | Pitch-Winner | Side-by-side PDF preview vs file (`V` approve, `R` reject + chip, `j`/`↓` next) with completeness `%` and 1-tap reminders for missing/rejected items. |
| `B5-6` | Bucket 5 | Upgrade | **Compliance & Expiry Traffic-Light Radar** | `S` | High | Principal/HR/Estate board turning expiring docs + requirements into Red/Amber/Green readiness for Bus Fitness/PUC, Fire NOCs, staff safety checks, and renewals (60/30/14/7-day windows). |
| `B5-M1` | Bucket 5 | Moonshot | **1-Click Board Inspection & CA Audit Binder** | `L` | Pitch-Winner | Deterministically compiles an indexed, checksum-manifested PDF/ZIP evidence binder from confidential vaults, office mail log, and audit logs per statutory checklist. |
| `B5-M2` | Bucket 5 | Moonshot | **QR Counter Self-Intake & Original Custody Rack Tracker** | `L` | Pitch-Winner | Parents upload admission docs via counter QR into Registrar staging; clerks print rack labels (e.g., `Cabinet B, Shelf 2`) with dual-confirmed handover receipts. |
| `B6-2` | Bucket 6 | Upgrade | **Instant 80C/GST Receipt PDF + Family Bundles** | `M` | Pitch-Winner | Combines sibling dues into one checkout with deterministic scholarship/sibling waivers, generating numbered QR-verified PDF receipts (tuition 80C + GST split, `en_IN` ₹) for 1-tap WhatsApp share. |
| `B6-3` | Bucket 6 | Upgrade | **Fee Aging Radar & Throttled Reminders** | `S` | High | Replaces raw pending lists with 0–15 / 16–30 / 31–60 / 60+ day aging buckets, class collection %, and 1-tap idempotent WhatsApp/push reminders skipping paid or waived accounts. |
| `B6-5` | Bucket 6 | Upgrade | **Auto-Posted Income/Expenses & Tally/CA Export** | `S` | High | Auto-posts collected fees and released payroll idempotently into monthly ledgers with single-`₹` charts, category budgets, and 1-click Tally XML/CA CSV export. |
| `B6-6` | Bucket 6 | Upgrade | **4-Pillar Evidence-Backed Appraisal Studio** | `M` | High | Collapses 11–13 evaluation tabs into `Academics / Attendance / Feedback / Goals`, fixes the review NPE crash, and pre-fills 10-metric staff forms with deterministic KPIs. |
| `B6-M1` | Bucket 6 | Moonshot | **Zero-MDR Bank Statement Auto-Reconciler** | `L` | Pitch-Winner | Drop any Indian bank CSV/MT940 statement; deterministic rules match payment reference, amount, and invoice tag to clear 500+ UPI/NEFT fees idempotently, saving ₹2–5L/year in gateway fees. |
| `B6-M2` | Bucket 6 | Moonshot | **Deterministic 12-Month Cash-Runway Simulator** | `L` | Pitch-Winner | Boardroom slider model projecting monthly surplus/deficit from fee installments, collection curves, payroll packages, and planned hires; 100% deterministic, zero AI. |
| `B6-7` | Bucket 6 | Upgrade | **Multi-Trust / Fee-Category Smart Routing & Silent Failover** | `M` | Pitch-Winner | Uses multi-profile `aya_school_payment_gateways` to route Tuition vs Transport/Mess fees to separate trust accounts and silently fail over to backup PG or Direct UPI on 5xx outages. |
| `B6-M3` | Bucket 6 | Moonshot | **"Aya Fee Autopilot" (BYO UPI AutoPay / eNACH)** | `L` | Pitch-Winner | Parents enable UPI AutoPay / eNACH once at admission via the school's own Razorpay/Cashfree/PhonePe account; principals see a "Guaranteed Cashflow" bar with auto-archived DMS PDF receipts and instant WhatsApp delivery. |
| `B7-3` | Bucket 7 | Upgrade | **1-Tap Interview Slots & Job Cards** | `S` | Pitch-Winner | Drops bookable interview slots inside recruitment chat (auto-`.ics`, zero double-booking) plus zero-login shareable Job Cards for WhatsApp teacher groups. |
| `B7-4` | Bucket 7 | Upgrade | **Deterministic Candidate Fit Ranker** | `S` | High | Scores applicants deterministically by subject, experience, qualification, radius, salary overlap, and verified school reviews with explainable pills (`5/5 Match · 3.2 km`), zero AI. |
| `B7-5` | Bucket 7 | Upgrade | **Auto-Verify Alumni & Minor Isolation** | `S` | Pitch-Winner | Merges `Year -> Section` trees, splits admin rules from applications, matches claims against historical rolls for 1-tap approval, and hard-isolates adult alumni from under-18 rosters and chats. |
| `B7-6` | Bucket 7 | Upgrade | **Opt-In Alumni Directory & Reunion Hub** | `M` | High | Privacy-first adult alumni directory (section, city, career), QR-verified Digital Alumni Card, and 1-tap Reunion RSVP with seat caps and zero-fee UPI ticketing. |
| `B7-M1` | Bucket 7 | Moonshot | **Deterministic "School Ops Autopilot"** | `L` | Pitch-Winner | Calendar-triggered Ready-made Checklists (PTM, Exam Duty, Fire Drill) auto-spawn Projects, assign low-load staff by role, escalate overdue steps (`T-24h`), and log completion audits. |
| `B7-M2` | Bucket 7 | Moonshot | **Verified Regional Guest & Sub Bench** | `L` | Pitch-Winner | Turns shortlisted teachers, reviewed guest faculty, and vetted adult alumni into a subject/rate/radius bench for 1-tap guest-lecture or sub dispatch (admin-moderated, adult-only, zero biometrics). |
| `B8-3` | Bucket 8 | Upgrade | **Event Cards, QR Pass & Builder** | `S` | Pitch-Winner | Fixes `EventItinerariesSubItem` and image crashes, merges Event + Itinerary forms, and adds M3 date badges, 1-tap RSVP, WhatsApp invites, and signed QR gate passes. |
| `B8-4` | Bucket 8 | Upgrade | **Unified Discuss, Polls & Auto-Flag** | `S` | Pitch-Winner | Replaces 10-category drilldowns and checkbox polls with filter chips, live single-choice poll bars, pinned `"Teacher's Answer"` cards, and a deterministic blocklist Reported Posts queue. |
| `B8-5` | Bucket 8 | Upgrade | **Club Hubs & Highlight Galleries** | `S` | High | Fixes member-count overlap and duplicate `ClubChat` into a clean hub (`Overview & Photos`, `Events`, `Moderated Chat`, `Members`) with Faculty Mentor badges and carousels. |
| `B8-6` | Bucket 8 | Upgrade | **Unified Admissions Inbox & Aya Support** | `M` | High | Collapses 8-tab Enquiries and fixes `EnquiryChat` NPE into a role-filtered admissions inbox (Open/Resolved, canned replies, 1-click Start admission), renames `ClientShamik*` to `PlatformSupport*` with auto-context, and links Help. |
| `B8-M1` | Bucket 8 | Moonshot | **Zero-Biometric Moment Albums & Yearbook** | `L` | Pitch-Winner | Deterministically compiles approved Event/Club galleries and Magazine stories into term Moment Albums and PDF Yearbooks, tagged by event/club only (zero biometrics, zero AI, parent opt-out). |
| `B8-M2` | Bucket 8 | Moonshot | **6 PM Parent Digest & Offline Sync** | `L` | Pitch-Winner | Bundles polls, events, and club updates into one zero-spam WhatsApp-ready daily card with deep-links, plus an offline outbox and idempotent sync for patchy Tier-2/3 networks. |
| `B9-2` | Bucket 9 | Upgrade | **Split Map/List Finder & Compare** | `S` | High | Replaces blocking GPS modal with Map/List split view, instant filter chips (`Near Me`, `Board`, `Verified`, `Bus`, `Fee`), and side-by-side 3-school comparison (fees, results, distance, reviews). |
| `B9-4` | Bucket 9 | Upgrade | **Red-Alert Infirmary Card & Log** | `S` | Pitch-Winner | Fixes `MedicalEmergencyList` role bug, pins Blood Group, critical allergies, and 1-tap Call Parent/Doctor on top, caches offline for outages, and logs clinic visits with parent alerts. |
| `B9-5` | Bucket 9 | Upgrade | **4-Step Tenant Wizard & Billing** | `M` | Pitch-Winner | Splits 70-widget `SubscriptionClient` into a 4-step wizard with draggable map geofence (replacing `P1..P4`), and condenses 70-field bills into live metered cards with grace countdown and idempotent UPI checkout. |
| `B9-6` | Bucket 9 | Upgrade | **Founder SLA Console & Web APM** | `S` | High | Merges 9-tab `ClientRequests`, 3-tab `ManageSchools`, and CRM reminders into one priority/churn inbox; moves `ApiActivity` to web-only `Main` health view and deletes dead `MapsActivity`. |
| `B9-M1` | Bucket 9 | Moonshot | **Zero-GPS Safe-Handover Pass** | `L` | Pitch-Winner | Rotating signed QR/PIN guardian pickup pass + offline attendant check-off + bus-only stop geofences (`Boarded -> Campus -> Handed Over`), zero child GPS or biometrics. |
| `B9-M2` | Bucket 9 | Moonshot | **5-Minute "Claim My School"** | `L` | Pitch-Winner | Principals tap `"Claim This School"` on any public `guest_schools` microsite, verify via OTP, auto-provision a trial tenant, and activate via UPI with zero manual onboarding. |
| `SITE-1` | Landing (`site/`) | Upgrade | **"Preview Your School's Own Receipt & Seal"** | `S–M` | Pitch-Winner | Pure client-side input (*"Type your school's name"*) rendering a Chalkbone Direct UPI Receipt + Report Card header with the Burnt Teak Pulli Kolam seal right in the browser (zero data leaves the device). |
| `SITE-2` | Landing (`site/`) | Upgrade | **1-Page Printable A4 Trustee Brief (`@media print`)** | `S` | High | Clean print stylesheet turns `site/` into a 1-page Chairman-ready PDF with pricing, 31 Mar 2027 pilot terms, DPDP facts, and exit guarantee (zero PDF library). |
| `SITE-3` | Landing (`site/`) | Upgrade | **Seamless Chalk & Timber App Handoff + Real Role Screenshots** | `M` | Pitch-Winner | Once `stacks/flutter/` adopts the Pulli Kolam crest and Chalk & Timber splash (`flutter_aya` / `#0175C2` cleanup), pair real live screenshots into the 5 Role Spotlight tabs so `Try Live Demo` feels like one continuous product. |
| `SITE-4` | Landing (`site/`) | Upgrade | **Bilingual EN / Hindi / Marathi Pack + WhatsApp Forward Kit** | `M` | High | Static client-side translation pack (zero CDN/API) + pure `wa.me/?text=` user-click share messages for teacher/principal WhatsApp groups. |
| `SITE-M1` | Landing (`site/`) | Moonshot | **Moonshot: `/ledger` "Aya Open Receipt" + "Fund 1 School for ₹3,000/yr"** | `M` | Pitch-Winner | Static JSON-backed public receipt showing every rupee collected vs bills, live 6-month reserve meter (auto price-cut trigger), `X / 15` Year-1 slots left, and a zero-fee GitHub Sponsors pledge tied to the D13 1:3 free-seat ratio (target: Track 10 Funding). |
| `DEMO-M1` | Live Demo (`app/`) | Moonshot | **Moonshot: "Your School in 60 Seconds" (Live Branded School Twin)** | `L` | Pitch-Winner | Session-only branding overlay on the Login/Guest demo where a principal enters School Name, City/Board (CBSE/ICSE/State), and optional Accent Color/Logo to generate a shareable branded preview link for their trustee WhatsApp group (zero backend writes, zero PII). Pairs with `SITE-1` and `B9-M2`. |

---

## 3. Proposed (Pending User Pick)

| ID | Bucket | Type | Idea | Effort | Impact | Notes |
|---|---|---|---|---|---|---|
| `B3-1` | Bucket 3 | Upgrade | **Auto-Summing Red-Pen Mark Stamps + Rapid Queue** | `M` | Pitch-Winner | Numeric stamps (`+0.5`, `+1`, `+2`, `−0.5`) auto-total into Marks + `Save & Next (⌘↵)` across real multi-page scans. |
| `B3-2` | Bucket 3 | Upgrade | **1-Click Exam Blueprint -> Balanced Paper & Instant PDFs** | `M` | Pitch-Winner | Deterministic solver (`Easy/Med/Hard` mix, freshness) + Question Paper & Confidential Answer Key PDFs + 1-tap swap. |
| `B3-3` | Bucket 3 | Upgrade | **Smart Deterministic Study Tips (School-Approved Packs)** | `S` | Pitch-Winner | Zero-LLM template library matched to weak chapters & performance band (`"Next 2 Best Actions"`). |
| `B3-4` | Bucket 3 | Upgrade | **NEP 2020 Holistic Progress Card** | `M` | Pitch-Winner | Horizontal `Lowest — Avg — You — High` bar + term growth `+7.5%` + competency tags + PTM-ready PDF share. |
| `B3-5` | Bucket 3 | Upgrade | **Unified Performance Tier Matrix** | `S` | High | Merges `15.2` + `15.7` into auto-saving Subject/Exam tier roster with dynamic chapters. |
| `B3-M1` | Bucket 3 | Moonshot | **1-Click Shuffled Set A / B / C Paper Factory** | `L` | Pitch-Winner | Deterministic shuffled question & MCQ option order + 1-page Master Answer Key matrix (zero biometrics/AI). |
| `B3-M2` | Bucket 3 | Moonshot | **"Mistake-to-Mastery" Closed-Loop Flywheel** | `L` | Pitch-Winner | Chapter-tagged red-pen stamp -> 3 fresh practice Qs from bank -> calm parent PTM summary (zero cloud AI). |
