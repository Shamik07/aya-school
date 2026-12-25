# Aya Tanaji Design Blueprints — Master Roadmap

> **Purpose:** Platform-native, Just-in-Time (JIT) UX blueprints covering 100% of Aya's legacy Android surface (`docs/android-atlas/`, 276 Activities + 206 Fragments + 108 `createEditView/` forms) before refactoring `stacks/flutter/`.
> **Design System Source of Truth:** [DESIGN.md](../../DESIGN.md)
> **Ideas & Moonshots Ledger:** [IDEAS_LEDGER.md](IDEAS_LEDGER.md)
> **Target Stack:** Unified `stacks/flutter/` (`aya.shamik.app/app/` Web, Android Play Store APK, iOS, Desktop)
> **Branch:** `feat/design-tanaji-blueprints`

## Tanaji Squad (8 Parallel Personas Per Bucket)

- **3 Platform UX Designers (Same `DESIGN.md`, Native Platform UX):**
  1. Mobile UX Designer (WhatsApp / Instagram JIT Specialist, `<600px`)
  2. Web App UX Designer (Browser-First Specialist, `600–1199px`)
  3. Desktop Workstation UX Designer (Power-User Specialist, `>=1200px`)
- **3 Platform Layman Consumers:**
  4. Mobile Layman Consumer (Parent / Student / Teacher)
  5. Web Layman Consumer (Casual Laptop / Chromebook User)
  6. Desktop Layman Consumer (School Clerk / Principal / Accountant)
- **2 Guardrail & Vision Personas:**
  7. The Fool / Red-Team Edge-Case & RBAC Hunter
  8. Unreasonably Ambitious (200% Product Vision)

*Execution cadence:* All 8 personas run in Round 1 -> Draft blueprint -> Focused 5-persona pressure test in Round 2 (early-exit before Round 3 if clean).

---

## 10-Bucket Sequential Roadmap

| Bucket | Blueprint Doc | Atlas Docs Covered | Primary Users | Mental Model Reference | Status |
|---|---|---|---|---|---|
| **0. Foundation** | [bucket-00-shells-auth-kids.md](bucket-00-shells-auth-kids.md) + [DESIGN.md](../../DESIGN.md) | `00-role-shells`, `01-auth-and-onboarding` (42 PNGs) | All 11 roles, First-Time Buyer | WhatsApp/Instagram nav grammar, WhatsApp Web/Linear, Kids visual launcher | **Approved** |
| **1. Daily Rhythm** | [bucket-01-daily-rhythm.md](bucket-01-daily-rhythm.md) | `06-timetable-and-holidays`, `07-attendance`, `08-notices-and-requests` (27 PNGs) | Teachers, Students, Parents, Clerks | Today-first JIT feed, WhatsApp notice threads, 1-tap attendance grid | **Approved** |
| **2. Classroom & Teaching Flow** | [bucket-02-classroom-teaching.md](bucket-02-classroom-teaching.md) | `09-desk-lectures-and-sessions`, `10-lesson-plans`, `11-assignments-and-submissions`, `12-feedback-and-doubts` (28 PNGs) | Teachers, Students, Parents | Live session stage, WhatsApp doubt threads, split-pane grading | **Approved** |
| **3. Exams & Red-Pen Grading** | [bucket-03-exams-grading.md](bucket-03-exams-grading.md) | `13-exams-and-results`, `14-question-bank-and-paper-builder`, `15-answer-sheet-editor-and-exam-coach` (39 PNGs) | Teachers, Students, Exam Cell | Clean mobile scorecards; desktop 2-pane paper builder & Red-Pen canvas | **Approved** |
| **4. Interactive Learning & Library** | [bucket-04-learning-library.md](bucket-04-learning-library.md) | `16-quizzes-and-video-pop-quizzes`, `17-flashcards-and-conversation-games`, `18-library-and-manage-content` (39 PNGs) | Students, Kids, Teachers | Instagram Stories/Reels swipe rhythm for cards, quizzes, kids media | **Approved** |
| **5. School Setup, Users & DMS 2.0** | [bucket-05-setup-users-dms.md](bucket-05-setup-users-dms.md) | `02-app-structure-curriculum`, `03-school-structure`, `04-manage-users-and-school-users`, `05-documents-and-dms-baseline` (66 PNGs) | School Admin, Principal, `StaffTypeA/B` | Mobile wizards; desktop data tables & 3-pane DMS PDF vault | **Approved** |
| **6. Finance, Payroll & Reviews** | [bucket-06-finance-payroll-reviews.md](bucket-06-finance-payroll-reviews.md) | `19-evaluations-and-performance`, `20-fees-and-upi-checkout`, `21-finances-and-payroll` (33 PNGs) | `StaffTypeC/B`, Trustee, Parents | 1-tap UPI fee card on mobile; desktop ledger, payroll & reconciliation | **Approved** |
| **7. Back-Office Ops, Hiring & Alumni** | [bucket-07-ops-hiring-alumni.md](bucket-07-ops-hiring-alumni.md) | `22-staff-workflow-assign-and-plan`, `23-vacancies-and-applications`, `24-alumni-management` (38 PNGs) | `StaffTypeA-D`, Principal, Alumni | WhatsApp task threads on mobile; desktop Kanban & hiring ATS pipeline | **Approved** |
| **8. Campus Social & Messaging** | [bucket-08-social-messaging.md](bucket-08-social-messaging.md) | `25-social-clubs-and-events`, `26-discuss-and-campus-news`, `27-chat-contacts-and-support` (45 PNGs) | Students, Parents, Alumni, Guests | Direct WhatsApp (chat/clubs/enquiries) + Instagram (events/news/polls) | **Approved** |
| **9. Microsites, Transit & Super-Admin** | [bucket-09-microsites-transit-admin.md](bucket-09-microsites-transit-admin.md) | `28-guest-school-microsites`, `29-bus-fleet-location-and-medical`, `30-super-admin-console` (62 PNGs) | Guests, `StaffTypeD`, Parents, Founder | Instagram-style public school profile, live map split view, SaaS console | **Approved** |

**Total Coverage:** `31` Atlas specs (`00`–`30`), `419` captured screenshots, `276` Activities, `206` Fragments, `108` `createEditView/` forms.
