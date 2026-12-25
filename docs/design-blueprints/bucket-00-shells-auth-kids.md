# Bucket 0 Blueprint — Role Shells, Auth, Onboarding & Junior Kids OS

> **Design System:** [DESIGN.md](../../DESIGN.md)
> **Atlas Sources:** `00-role-shells.md` (7 Activities, 4 Fragments, 31 PNGs) + `01-auth-and-onboarding.md` (16 Activities, 4 Fragments, 11 PNGs)
> **Status:** Draft v1.1 — Round 2 Verified (Ready for Approval)
> **Coverage Check:** `23 / 23` Activities + `8 / 8` Fragments accounted for (`100%`).

---

## 1. JIT Screen Consolidation Map (`23 Activities + 8 Fragments` -> `6 Routes + 3 Shared Sheets/Banners`)

Legacy Android scattered Bucket 0 across 31 classes with redundant splash hops, dead stubs, crashing role adapters, and full-screen pickers.

### 1.1 `00-role-shells.md` (7 Activities + 4 Fragments)

| # | Legacy Class | Type | New Destination | Disposition | Key Fix / Modernization |
|---:|---|---|---|---|---|
| 1 | `MainActivity` | Activity | `RoleHomeShell` (route) | **Redesigned** | Replaces 20–27 item drawers & 6–8 scrollable tabs with role-adaptive `<600` bottom bar (`4–5` tabs), `600–1199` `72px` compact rail, `>=1200` collapsible `248px↔64px` grouped sidebar. Kills gender-split themes and auto-started `GpsService`. |
| 2 | `MainKidsActivity` | Activity | `JuniorKidsHome` (route) | **Redesigned** | Illustration-first visual launcher (no letter circles, no clipped Mom/Dad tiles, no Skype fallback). Adds **Grown-Up Gate** (PIN/biometric/hold-math) for `Switch`/`Exit`/external calls. Zero consumer Gemini / camera biometrics. |
| 3 | `AccountSelectionActivity` | Activity | `ContextSwitcherSheet` (sheet/popover) | **Merged** | Unified 1-tap switcher showing Roles, Children, and Campuses with distinct icons (fixes duplicate `G`/`G` and `S`/`S` circles) and unread dots. Zero logout hop. |
| 4 | `AccountStudentSelectionActivity` | Activity | `ContextSwitcherSheet` + Top-bar Child Pill | **Merged** | Child switcher visible on **all** viewports (`<600`, `600–1199`, `>=1200`). Replaces blank white empty state with skeleton loader or `"No child linked yet"` guidance. |
| 5 | `AccountSchoolSelectionActivity` | Activity | `ContextSwitcherSheet` + Sidebar Header Popover | **Merged** | Shows school logo, city, and live KPI badge per campus inline without leaving the shell. |
| 6 | `DashboardActivity` | Activity | `RoleHomeShell` (`Overview` / `Today`) | **Merged** | Fixes empty legacy shell stub (`28` drawer refs). Single unified responsive dashboard route. |
| 7 | `BaseActivity` | Activity | — | **Retired** | Unused legacy template superclass removed. |
| 8 | `OverviewFragment` | Fragment | `Today / Overview` tab 0 | **Redesigned** | Kills raw template keys (`usingAyaSince_1`), trailing hyphens (`Exams today -`), overlapping FABs, and destructive `"Stop all notifications"` toggle on home. |
| 9 | `DashboardFragment` | Fragment | `Dashboard` zone (merged into `Overview`) | **Merged** | Kills contradictory `"3 Online users"` donut (vs `128` legend sum). Replaced by compact tabular KPI strip + Action Queue. |
| 10 | `NotificationsFragment` | Fragment | `Alerts / Notifications` feed & tab | **Redesigned** | Consolidates `8` per-role `notifications_*` tables into one indexed `notifications` feed with swipe/hover dismiss, unread dots, filter chips (`All`/`Unread`/`Urgent`), and deep links. |
| 11 | `ErrorFragment` | Fragment | — | **Retired** | Eliminated by type-safe `enum`/sealed tab definitions (`GuardianTypeB` case-1 bug permanently fixed). |

### 1.2 `01-auth-and-onboarding.md` (16 Activities + 4 Fragments)

| # | Legacy Class | Type | New Destination | Disposition | Key Fix / Modernization |
|---:|---|---|---|---|---|
| 12 | `SplashActivity` | Activity | `SplashRouter` (native splash) | **Merged** | Replaces dual-splash hop with platform native splash (`<300ms`). Debug demo intent hook preserved strictly in debug builds. |
| 13 | `AayaaSplashActivity` | Activity | `SplashRouter` (native splash) | **Merged** | Rebrands legacy `Aayaa` to **Aya**; removes artificial timer delay and chalkboard wallpaper. |
| 14 | `LoginActivity` | Activity | `AuthFlow` (route) | **Redesigned** | Single focused card (`Email/Phone + Password` or `Continue with Google` only when enabled — never a dead-end dialog). Quiet `"Register · Browse as Guest"` row. Collapses demo chips into 1 `"Try a sample account"` pill -> `LiveDemoPickerSheet`. Removes noisy `"Internet connection found"` toast. |
| 15 | `XintroActivity` | Activity | `OnboardingCarousel` (optional 3-slide route) | **Redesigned** | Replaces broken vendored 7-slide `RotatingTransformer` carousel with 3 offline-bundled slides (`Teach. Learn. Manage.`). |
| 16 | `IntroFragment` | Fragment | `OnboardingCarousel` | **Merged** | Consolidated into 3 unified slide cards. |
| 17 | `SimpleIntroFragment` | Fragment | `OnboardingCarousel` | **Merged** | Consolidated into 3 unified slide cards. |
| 18 | `ImageOnlyIntroFragment` | Fragment | `OnboardingCarousel` | **Merged** | Consolidated into 3 unified slide cards. |
| 19 | `OtpUserApprovalActivity` | Activity | `AuthFlow` (inline Step 2) | **Merged** | Plain-English `"Verify your phone or email"` step with Back / `"Change email or phone"` / `"Resend code (30s)"` + password visibility toggle. |
| 20 | `OtpActivity` | Activity | `AuthFlow` (inline Step 2) | **Merged** | Aya-hosted 6-digit verification code input (zero Firebase `AuthUI` offline crash). |
| 21 | `AccountLoadingActivity` | Activity | Inline skeleton loaders | **Retired** | Eliminates blocking startup preloader & eager startup GPS prompt. Home shell renders immediately with skeletons. |
| 22 | `UserBlockedActivity` | Activity | `SystemGuard` (`blocked`) | **Redesigned** | Plain reason + school admin contact + **Switch Account / Sign Out** escape hatches (never traps multi-role users). |
| 23 | `SystemDownActivity` | Activity | `SystemGuard` (`maintenance`) | **Wired** | Wired to `HTTP 503` / `X-Aya-Maintenance` with calm maintenance message and retry ETA. |
| 24 | `UpdateCheckActivity` | Activity | `SystemGuard` (`update`) | **Redesigned** | `optional` = dismissible top banner; `mandatory` = blocking update sheet. |
| 25 | `CouldNotReachServerErrorActivity` | Activity | `OfflineBanner` (non-blocking) | **Redesigned** | Replaces full-screen lockout with slim top banner (`"You're offline — showing saved info"`) + read-only session-scoped cache + `Retry`. |
| 26 | `SettingsActivity` | Activity | `ProfileAndSettings` (route) | **Redesigned** | Clear `"Settings"` header (never `"Settings & Billing / founder CRM"` for parents/teachers) + back arrow. |
| 27 | `SettingsFragment` | Fragment | `ProfileAndSettings` | **Redesigned** | Consolidates `10` per-role `settings_*` tables into `user_settings`. Adds **`System` / `Light` / `Dark`** `SegmentedButton` (renames vague `"Normal theme"`). Visible `SwitchListTile` rows (never blank white box, never raw `typeId`). |
| 28 | `SelfUserProfileActivity` | Activity | `ProfileAndSettings` (Profile section) | **Redesigned** | Fixes critical black-on-dark-chalkboard WCAG failure by placing all fields on solid `surfaceContainerLow` card with explicit `"Edit profile"` / `"Save"` button and `"Add photo"` picker. |
| 29 | `UserProfileViewActivity` | Activity | `UserProfileSheet / Route` | **Redesigned** | Replaces unlabeled floating `fab_add`/`fab_accept`/`fab_reject` with explicit text CTAs (`Message`, `Connect`, `Block`). Hides email/contact/chat controls for minor students unless policy enables them. |
| 30 | `ImageCropResultActivity` | Activity | Inline photo crop sheet | **Merged** | Single-hop photo picker + crop sheet (`1:1` avatar / `16:9` banner) replacing 2-hop UCrop round-trip. |
| 31 | `WebActivity` | Activity | System Custom Tabs / external browser | **Retired** | Uses `CustomTabsIntent` / `url_launcher` for security, TLS chrome, and cookie isolation. |

---

## 2. 11-Role + Sub-Tier Shell Matrix (Mobile / Web / Desktop)

Every role maps exhaustively via **fail-closed** resolution (unknown/empty role -> safe Unrecognized Role state, **never** `teacher` or `schoolAdmin`). Notice `Home`/`Today` is **always Tab 0** across every platform (fixing `HomeShellView` burying `Overview` at index 4).

| Role & Legacy Sub-Types | Plain Label | Mobile Bottom Bar (`<600px`, max 5 tabs) | Web Medium Rail (`600–1199px`, `72px`) | Desktop Expanded Sidebar (`>=1200px`, `248px↔64px`) | Legacy Defect Killed |
|---|---|---|---|---|---|
| **1. Junior Kids** (`MaleStudentJr`, `FemaleStudentJr`) | Young Kids | No bottom bar. `2×4` illustrated grid + horizontal `Badges / Photos` tray. PIN lock icon top-right. | Centered `4×3` illustrated canvas (`maxWidth: 960px`) + PIN-gated parent pill. | Centered `4×3` tactile board (`maxWidth: 1080px`) + optional daily picture strip + PIN-gated parent pill. | Letter circles, clipped `M`/`D`, no parental gate, `FittedBox(fit: BoxFit.fill)`. |
| **2. Student (Sr)** (`Student`, `Male/FemaleStudent`, `Male/FemaleStudentSr`) | Student | `Today` · `Tasks` · `Timetable` · `Alerts` · `More` | `Today`, `Tasks`, `Timetable`, `Exams`, `Learning`, `Alerts`, `More` | **Daily:** Today, Timetable, Alerts · **Study:** Tasks, Exams, Learning, Docs · **Campus:** Notices, Settings | Gender pink/blue theme; 27-item drawer; `T & A` / `E & R` jargon; scary `F` attendance circles. |
| **3a. Teacher Type A** (`Teacher`, `TeacherTypeA`) | Educator | `Today` · `Classes` · `Tasks` · `Alerts` · `More` | `Today`, `Classes`, `Attendance`, `Tasks`, `Exams`, `Alerts`, `More` | **Today:** Today, Attendance, Timetable · **Teaching:** Classes, Tasks, Doubts, Exams, Learning · **Campus:** Notices, Docs, Settings | Clipped `AS` tab across 7 tabs; 27-item drawer; `CLICK TO ENTER` shouting banners. |
| **3b. Teacher Type B** (`TeacherTypeB`) | Educator | `Today` · `Attendance` · `Tasks` · `Alerts` · `More` | Same as Type A minus homeroom `Classes` tab. | Same as Type A minus homeroom `Classes` group item. | Same as Type A. |
| **4a. Guardian Type A** (`Guardian`, `GuardianTypeA`) | Parent | `Today` · `Progress` · `Notices` · `Fees` · `More` *(+ Child Pill & `🔔` bell in AppBar; `Today` leads with Daily Pulse + Copy WhatsApp Summary)* | `Today`, `Progress`, `Timetable`, `Notices`, `Fees`, `Docs`, `More` *(+ Child Pill)* | **My Child:** Today, Progress, Attendance, Timetable · **School:** Notices, Fees, Docs, Alerts, Settings | Child switcher hidden `<720px`; `Parent Portal` jargon; blank `Select Student`. |
| **4b. Guardian Type B** (`GuardianTypeB`) | Parent | Same as Guardian Type A (scoped to enrolled ward permissions). | Same as Guardian Type A (scoped). | Same as Guardian Type A (scoped). | **Killed `ErrorFragment` tab-1 skip & null `Bundle` crash.** |
| **4c. Guardian Type C** (`GuardianTypeC`) | Parent | Mapped canonically to safe Guardian shell (`Today`, `Notices`, `Fees`, `Alerts`, `More`) — read-only where unsupported. | Same canonical mapping. | Same canonical mapping. | **Killed infinite `ACTION_MAIN` restart loop.** |
| **5a. Staff Type A** (`Staff`, `StaffTypeA` — *Registrar*) | Office Staff · Registrar | `Today` · `Attendance` · `Notices` · `Docs` · `More` | `Today`, `Attendance`, `Admissions`, `Notices`, `Docs`, `Alerts` | **Daily:** Today, Attendance, Notices, Holidays · **Registrar:** Admissions, Docs Vault, Student Records · **More:** Forms & Requests, Settings | **Killed `NoticeMySubItem.java:93` NPE.** Adds missing department scoping. |
| **5b. Staff Type B** (`StaffTypeB` — *HR*) | Office Staff · HR | `Today` · `HR` · `Leaves` · `Notices` · `More` | `Today`, `HR`, `Leaves`, `Reviews`, `Notices`, `Docs` | **Daily:** Today, Attendance, Notices, Holidays · **HR:** Staff Directory, Leaves, Evaluations, Docs Vault · **More:** Settings | **Killed `NoticeMySubItem` NPE.** Scopes confidential HR docs. |
| **5c. Staff Type C** (`StaffTypeC` — *Accounts*) | Office Staff · Accounts | `Today` · `Fees` · `Payroll` · `Notices` · `More` | `Today`, `Fees`, `Payroll`, `Cash Flow`, `Docs`, `Notices` | **Daily:** Today, Attendance, Notices · **Accounts:** Fees & Receipts, Payroll, Cash Flow, Docs Vault · **More:** Settings | **Killed `NoticeMySubItem` NPE.** Gives accounts-specific 8:30 AM queue. |
| **5d. Staff Type D** (`StaffTypeD` — *Buses & Safety*) | Office Staff · Buses & Safety | `Today` · `Buses` · `Tasks` · `Notices` · `More` | `Today`, `Buses & Safety`, `Tasks`, `Compliance Docs`, `Payroll`, `Notices` | **Daily:** Today, Attendance, Notices · **Buses & Safety:** Buses, Tasks, Compliance Docs, Leaves, HR, Payroll · **More:** Settings | **Killed `NoticeMySubItem` NPE.** Replaces 8 overflowing tabs & restores `Tasks` parity. |
| **6. Principal** (`Principal`) | Leadership | `Overview` · `Approvals` · `Academics` · `Alerts` · `More` | `Overview`, `Approvals`, `Timetable`, `Absentees`, `Exams`, `Docs`, `Alerts` | **Command:** Overview, Timetable, Absentees, Approvals · **Academics:** Exams, Learning, Evaluations · **Admin:** Staff, Notices, Docs, Settings | Empty `DashboardActivity`; truncated `NOTIFICA`; wrapped `Futur / e` pill; `chapterNumber_1` leak. |
| **7. School Admin** (`SchoolAdmin`) | School Admin | `Overview` · `Admin` · `People` · `Alerts` · `More` | `Overview`, `Attendance`, `Fees`, `People`, `Docs`, `Admin`, `Alerts` | **Command:** Overview, Live Pulse, Alerts · **Daily:** Attendance, Timetable, Admissions, Fees, Admin · **System:** People, Docs, Settings | `usingAyaSince_1` leak; gear FAB overlapping badge; `3 Online` vs `128` donut bug. |
| **8. Trustee** (`Trustee`) | Governance | `Overview` · `Finances` · `Absentees` · `Alerts` · `More` | `Overview`, `Finances`, `Exams`, `Absentees`, `Docs`, `Alerts` | **Governance:** Overview, Finance Summary, All Campuses · **Oversight:** Exams, Absentees, Compliance · **Comms:** Notices, Docs, Settings | Same stacked legacy mobile cards as School Admin. |
| **9. Ex-Student** (`ExStudent`, `ExStudentMale/Female`) | Alumni | `Feed` · `Events` · `Directory` · `Vault` · `More` | `Feed`, `Events`, `Directory`, `Results`, `Vault`, `Alerts` | **Community:** Feed, Events, Alumni Directory · **Records:** Past Results, Certificates Vault, Alerts, Settings | Gender pink/blue theme; stale ERP links. |
| **10. Guest** (`Guest`) | Explorer | `Explore` · `Saved` · `Open Jobs` · `Events` · `Sign in` | 2-pane `Explore` (school list + URL-synced microsite preview), `Saved`, `Open Jobs`, `Events` *(+ `Sign in` button in top bar)* | 2-pane `Explore` (`340px` filterable list + rich microsite preview), `Saved`, `Open Jobs`, `School News`, `Events` *(+ `Sign in` button in top bar)* | Duplicate `"Guest Explorer"` header; silent fetch error disguised as empty state; blank `-%` stats. |
| **11. Main** (`Main`) | Platform Admin | `Requests` · `Campuses` · `Alerts` · `More` | `Requests`, `Reminders`, `Schools`, `Overview`, `Alerts`, `Settings` | **Platform:** Client Requests, Reminders, Google Schools, Billing · **Tenants:** All Campuses Overview, Alerts · **System:** Audit Logs, Docs, Settings | `70%` blank canvas below 1 card; swallowed errors in Founder Console. |

> **All `More` overflow sheets (`<600px`) and `All tools (⌘K)` palette (`>=600px`)** organize remaining Bucket 1–9 modules under 3 plain headings (**Daily**, **People & Learning**, **Admin & Setup**) with a live search box and subtle unread badges. Never push a full-screen route that hides the `NavigationRail` / `AyaDesktopSidebar` on `>=600px`.

---

## 3. Side-by-Side Layout Blueprints (Mobile / Web / Desktop)

### 3.1 Universal Role Home Shell (`Today` / `Overview`)

**Mobile Compact (`<600px`) — WhatsApp / Instagram JIT (Educator example):**
```text
┌─────────────────────────────────────────┐
│ [Sunrise Public ▾]               (Avtr) │  ← 56dp AppBar (Parents: [Child ▾]  🔔 (Avtr))
├─────────────────────────────────────────┤
│ (Live)  (Attend ✓)  (2 Due)  (Break 3d) │  ← "Right Now" story tray (max 8; hidden if 0)
├─────────────────────────────────────────┤
│  PRIMARY OBJECTIVE (1 card, 1 CTA)      │
│  Period 3 • Science (Grade 8B)  In 12m  │
│  [          Start Live Class          ] │
├─────────────────────────────────────────┤
│  ○ Submit 8B Attendance     Due 10 AM › │  ← ≤3 data slots; swipe right=done, left=later
│  ○ Leave Request: Mr. Patel Pending   › │
│  ○ Annual Day Circular      2h ago    › │
├─────────────────────────────────────────┤
│ [Today] [Classes] [Tasks] [Alerts] [••] │  ← Role-adapted 4–5 tab NavigationBar
└─────────────────────────────────────────┘
```

**Web Medium (`600–1199px`) — WhatsApp Web / Notion 2-Pane:**
```text
┌─────────────────────────────────────────────────────────────────────────┐
│ 56px Top Bar: [🏫 Sunrise Public • Educator ▾]     [Search / ⌘K]  (🔔) │
├──────┬──────────────────────────┬───────────────────────────────────────┤
│ 72px │ Master Pane (280–340px)  │ Detail Pane (fluid, reading ≤ 720px)  │
│ Rail │ • Flat selectable rows   │ • URL-synced (/app/teacher/today/:id) │
│ [Ay] │ • Hover fill + actions   │ • Intrinsic-width primary CTA         │
│  ●   │ • Search + filter chips  │ • Empty state if nothing selected     │
│  ○   │ • ↑/↓/Enter keyboard nav │ • Esc clears selection                │
│ ──── │                          │                                       │
│ [⌘K] │                          │                                       │
│ [⚙]  │                          │                                       │
└──────┴──────────────────────────┴───────────────────────────────────────┘
```

**Desktop Expanded (`>=1200px`) — 3-Zone Office Workstation (8:30 AM Monday):**
```text
┌──────────────────────────────────────────────────────────────────────────────┐
│ [248px / 64px] │ Top Bar (56px): Overview   │ [Search student, receipt… ⌘K] │ [+ New] │ (🔔) │
│ Sidebar        ├─────────────────────────────────────────────────────────────┤
│ [Sunrise ▾]    │ Compact KPI Strip (1 row, 92px, tabular numerals, urgent tint)
│                │ [Present 94%] [Approvals 6] [Fees Overdue ₹1.2L] [2 Unmarked Classes]
│ COMMAND        ├────────────────────────────────────┬────────────────────────┤
│  Overview   [1]│ Live Action Queue (65%)            │ Today's Pulse (35%)    │
│  Approvals  [2]│ [Approvals] [Absentees] [Overdue]  │ [All] [Unread] [Urgent]│
│                │ ▸ Leave: Mr. Patel  Staff  [Approve]│ • Circular: Winter...  │
│ ACADEMICS      │ ▸ 7B Roll Call      Unmarked [Open]│ • Exam schedule v2...  │
│  Timetable  [3]│ ▸ 14 Due Fee Reminders     [Remind] │ • Bus 4 delay 8 min    │
│  Attendance [4]│ (↑/↓ or j/k, Enter inspect, Esc)   │                        │
│  Learning   [5]│                                    │ [All Modules (⌘K) ›]   │
│ ────────────── │                                    │                        │
│ [User · Switch · ⏻]│                                │                        │
│ [« Collapse ^B]│                                    │                        │
└──────────────────────────────────────────────────────────────────────────────┘
```
*First 10 seconds for `StaffTypeA–D`:* Each clerk reuses this 3-zone workstation with their own department queue pinned above the fold (**Registrar:** *New Admissions* · **Accounts:** *Receipts to Verify* · **HR:** *Pending Leaves* · **Buses & Safety:** *Bus & Safety Checks*). On `1200–1439px`, opening a row inspector replaces the `35%` `Today's Pulse` column (`Esc` restores it); true 3-column opens at `>=1440px` (or when sidebar is collapsed).

### 3.2 Auth & 4-Step Zero-Friction Onboarding

- **Mobile (`<600px`):** Single centered `surfaceContainerLow` card: Aya mark + 1-line tagline + `Email or phone` + `Password` (with eye toggle) + **`Sign in`** filled CTA + `Continue with Google` *(only rendered when live SSO is configured; never a dead-end dialog)* + quiet row `Register · Browse as Guest` + 1 slim pill **`Try a sample account`** (opens `LiveDemoPickerSheet` with plain labels: `Parent`, `Young Kids`, etc.). Zero `"Internet connection found"` toast.
- **Web (`600–1199px`):** Split-card (`maxWidth: 880px`, `flex: 4` brand + `flex: 5` form) at `760–1199px`; single centered card (`maxWidth: 460px`) at `600–759px`. Button stacking driven by column `LayoutBuilder` (`<360px`), never `MediaQuery.sizeOf`.
- **Desktop (`>=1200px`):** Same calm split-card centered with generous whitespace; zero artificial splash delay.
- **Registration Stepper (Inline, Plain English):**
  - `Step 1 of 4: Your details` (show/hide password toggle)
  - `Step 2 of 4: Enter 6-digit code` (**Back / Edit email or phone** + **Resend code** with 30s countdown)
  - `Step 3 of 4: Choose your role` (distinct icons — zero duplicate `G`/`S` circles)
  - `Step 4 of 4: Choose your school` (real school names + city — never `School #1`)

### 3.3 Inline Context Switcher (`ContextSwitcherSheet` / Popover)

- Replaces `AccountSelectionActivity`, `AccountStudentSelectionActivity`, and `AccountSchoolSelectionActivity`.
- Lists **Linked Children** (for Parents), **Roles**, and **Schools** with avatar/logo, plain label (`Parent`, `Educator`, `Young Kids`), city/class subtitle, and unread badge dot.
- **Switch rules:** Atomic `switchContext` with lock & rollback on failure, purge prior tenant/child view caches, reset `selectedTabIndex` to `0`, and keep users on-shell with zero logout.

### 3.4 Junior Kids Visual OS (`JuniorKidsHome`)

- **Grid:** Mobile `2×4` primary illustration grid (`Videos`, `Games`, `Books`, `Apps`, `Friends`, `Teachers`, `Mom`, `Dad`) + horizontal `Badges / Photos` tray below (no bottom-edge clipping!). Web `4×3` (`maxWidth: 960px`); Desktop `4×3` (`maxWidth: 1080px`) with optional deterministic *"Today at School"* picture strip (`Circle Time -> Art -> Lunch -> Home`).
- **Art & Touch:** Crisp offline vector illustrations (retiring single-letter circles `V`/`G`/`B`/`A` and remote `tileUrl`), `>=56dp` mobile / `>=72px` web targets, zero `FittedBox(fit: BoxFit.fill)`. Real whitelisted photos for `Mom` and `Dad` (fixing the broken `_resolveVerifiedGuardianPhone()` check inside `JuniorKidsHomeView`).
- **Safety Gate:** Subtle top-right **Grown-Up Lock icon** requiring a 4-digit parent PIN, device biometric, or hold-and-math challenge before `Switch Account`, `Exit`, or any non-guardian external app handoff (`tel:`, `wa.me`, browser). Pre-verified `Mom`/`Dad` guardian calls use a calm 1-tap photo confirmation sheet (`"Call Mom?"`). Zero consumer Gemini API, zero camera biometrics, `Friends` gated on `chatActive > 0`.

### 3.5 Self Profile, User Profile & Unified Settings

- **Self Profile:** Solid `surfaceContainerLow` card with full-contrast name, bio/status, avatar + banner pickers (`1:1` / `16:9` inline crop sheet), and explicit `"Edit profile"` / `"Save"` CTA.
- **User Profile:** Explicit text CTAs (`Message`, `Connect`, `Block`) instead of unlabeled FABs. Minor-student privacy guard hides email, phone, `Connect / Add Contact`, and direct chat unless enabled by school/guardian policy.
- **Settings:** Plain header **`"Settings"`** (never `"Settings & Billing / founder CRM"` for non-admin roles) + back arrow. Top **`System` | `Light` | `Dark`** `SegmentedButton` + **`Who's Who (Avatar Ring Colors)`** identity guide (Tier-1 compact `"Acting as"` row with live `AppRoleAvatar` + expandable Tier-2 6-person preview, replacing retired `AyaUserAccentPreset` swatches) + labeled `SwitchListTile` notification preferences with skeleton loader and proper empty state. Hide raw `typeId` keys. Billing/CRM sections appear strictly inside `Main` / `SchoolAdmin` Admin scope.

### 3.6 System Guard & Recovery States

- **Offline / Unreachable:** Non-blocking top strip (`"You're offline — showing saved info"`) + `Retry`. Scoped to active session/context, wiped on sign-out.
- **User Blocked:** Clear reason + school contact + **`Switch Account`** + **`Sign Out`** buttons.
- **System Maintenance (`HTTP 503`):** Calm maintenance card + retry ETA.
- **App Update:** `optional` dismissible banner vs `mandatory` blocking update sheet.

---

## 4. Concrete Delta vs. Current `stacks/flutter/` Implementation

| File | Current State | Required Change After Blueprint Approval |
|---|---|---|
| `packages/aya_ui/lib/src/app_role_palette.dart` | `fromRoleKey()` falls back to `teacher` and omits 6 legacy sub-types (`*Jr`, `*Sr`, `ExStudentMale/Female`). Role labels use `Junior Kids`, `Guardian`/`Family`, `Main Super-Admin`/`Founder Admin`. | Add exhaustive mapping for all **27 legacy `USER_SUB_ACCOUNT_TYPE` strings**; fail closed to unknown-role state (never `teacher`). Update display/badge labels (`Young Kids`, `Parent`, `Office Staff`, `School Admin`, `Platform Admin`). |
| `packages/aya_ui/lib/src/app_theme.dart` + new `app_breakpoints.dart` | No unified breakpoint constants; 6 values scattered across repo (`600/720/840/960/1024/1120`). | Export single `AyaBreakpoints` (`compact < 600`, `medium 600–1199`, `expanded >= 1200`, `splitDetailMin = 720`, `authSplitMin = 760`, `wideInspectorMin = 1440`). |
| `packages/aya_ui/lib/src/app_page_scaffold.dart` | `maxWidth` is non-nullable `final double maxWidth` and asserts `maxWidth >= 960 && maxWidth <= 1120` (caps desktop monitors). | Change to `final double? maxWidth`, guard the `ConstrainedBox`, and allow `null` (fluid desktop) or up to `1600px` for reading/KPI strips. |
| `packages/aya_ui/lib/src/app_master_detail_scaffold.dart` | Splits at `840` / inline tree at `1120`. | Align split decision to parent `LayoutBuilder` `constraints.maxWidth >= 720px` (zero `MediaQuery` checks inside nested panes; ensures `>= 380–440px` detail pane). |
| `lib/features/home/home_shell_view.dart` | Hardcodes generic 5-tab bar / 8-rail; `Overview` buried at index 4; `canSeeSchoolOps` defaults `true` when `active == null`; `_quickSelectMembership` defaults empty role to `schoolAdmin`; hides child switcher `<720px`; `AppBar` crowds `Switch` + `Sign out` + `Founder Console`; `_openFounderConsole` swallows errors; zero keyboard shortcuts; no URL-sync. | Replace with role-typed nav configs (Table in §2), `Overview`/`Today` as Tab 0, fail-closed permissions (`active == null` and missing `schoolId` — zero `?? 1` fallbacks repo-wide incl. `ContextSwitcherSheet` and `user_settings`), unified Context Pill (always visible incl. mobile child pill + `🔔` bell), collapsible `248px↔64px` `AyaDesktopSidebar` (`>=1200px`), `Cmd/Ctrl+K` palette + `CallbackShortcuts` (`↑/↓` + `j/k` + `1–5`), URL-synced routes + query params, reset `selectedTabIndex` on context switch, distinct error/403 handling. |
| `lib/features/home/workspace_hub_view.dart` | Flat 15–17 cards with `mainAxisExtent: 96`, `NeverScrollableScrollPhysics()`, no search/grouping; `Navigator.pushNamed` drops persistent rail. | Add live search, group into `Daily`/`People & Learning`/`Admin`, intrinsic-height cards, render inside persistent shell rail on `>=600px`. |
| `lib/features/home/guest_explorer_view.dart` | Duplicate `"Guest Explorer"` header; silent catch shows `"No aggregate board results"` on failure; blank `-%` stats; nested cards with no hover actions; ephemeral `_selectedSchool` state. | Single header, real inline error + `Retry`, plain-English result stats, flat hover rows with quick actions, URL-synced `/app/explore/:schoolId`. |
| `lib/features/dashboard/dashboard_view.dart` | Stacks 5 tall vertical bands (`_MorningFocusBanner` -> `176px` metric cards -> 16-tile grid -> notices -> assignments). | Desktop 3-zone layout above the fold: `92px` KPI strip (tabular numerals) + 65% Live Action Queue + 35% Pulse/Alerts feed. Drop duplicated launcher grid on `>=1200px`. |
| `lib/features/kids/junior_kids_home_view.dart` | No parental gate; `?? 1` schoolId fallbacks; broken `_resolveVerifiedGuardianPhone()`; fake `"invitation sent"` video snackbar; `FittedBox(fit: BoxFit.fill)`. | Add Grown-Up Gate, remove `?? 1`, resolve student-scoped guardian phone, remove fake snackbar, crisp vector illustrations, remove `FittedBox(fit: BoxFit.fill)`. |
| `lib/features/auth/sign_in_view.dart` & `registration_flow_view.dart` | Dead-end Google Sign-In dialog; duplicate demo headers; `"Guardian"`/`"Junior"` jargon; split hero cramps at `720–860px` (`MediaQuery < 440` bug); OTP Step 2 lacks Back / Edit / Resend; no password eye toggle; `"School #1"`. | Clean 1-card login, hide/badge disabled Google SSO, 1 `"Try a sample account"` pill, `LayoutBuilder` button stacking, Back/Edit/Resend + eye toggle, real school names, plain English. |
| `lib/features/settings/settings_view.dart` | Missing `System/Light/Dark` toggle; titled `"Settings & Billing / founder CRM"` for everyone; falls back to raw `typeId`. | Add `SegmentedButton` theme switcher, scope title/sections by role, hide raw `typeId`, add skeleton loader + empty state. |

---

## 5. Ranked 200% Product Upgrades & Moonshots (Bucket 0)

| Rank | Upgrade | Effort | Impact | Why It Wins |
|---:|---|---|---|---|
| **1** | **Role-Adaptive Mobile Bottom Nav + 1-Tap Avatar Context Pill** | **S–M** | **Pitch-Winner** | Instant visual transformation in a 2-minute phone demo: `Today` becomes Tab 0, crowding vanishes, and parents switch kids in 1 tap. |
| **2** | **"Aya Daily Pulse" (Deterministic Anomaly & Parent Digest + Copy WhatsApp Summary)** | **M** | **Pitch-Winner** | Zero LLM API, zero child PII risk: Principals see `"Class 7B down 18% vs 14-day average"`; Parents see `"Checked in 8:12 AM • 1 due • Fees clear"` with a 1-tap WhatsApp share snippet. |
| **3** | **Junior Kids Grown-Up Gate + Working Safe-Call & Illustrated Tactile Board** | **S** | **High** | Fixes a real child-safety demo risk (escaping Kids mode + broken Mom/Dad call) and makes Junior Kids screenshots flagship-grade. |
| **4** | **Desktop `Cmd/Ctrl+K` Command Palette + 3-Zone 8:30 AM Workstation** | **M** | **Pitch-Winner** | Differentiates Aya immediately against dated school ERPs in Principal/Trustee demos. |
| **5** | **60-Second Zero-Friction Onboarding (Email/Phone 6-Digit Code + Invite QR)** | **M** | **High** | Eliminates the 9-screen legacy onboarding gauntlet and removes Firebase AuthUI dependency. |
| **6** | **Moonshot: Pre-Reader "Today at School" Picture Strip + Local Read-Aloud** | **L** | **Pitch-Winner** | Turns Junior Kids OS into a category-defining early-learning board (`Circle Time -> Art -> Lunch -> Home`) with zero consumer Gemini or camera biometrics. |

**Recommended to build first once approved:** **#1** (Role-Adaptive Mobile Nav + 1-Tap Context Pill) and **#3** (Junior Kids Grown-Up Gate + Safe-Call Fix) — highest demo ROI and lowest risk before moving into Buckets 1–9.
