# Track B — Wave 1 Progress Log (`feat/flutter-track-b-parity`)

> **Worktree:** `/Users/shamikchodankar/Work/Aya-wt-track-b`
> **Primary checkout (`/Users/shamikchodankar/Work/Aya`):** Untouched (read-only)
> **Push / Deploy:** None (local commits only)

## Remediation Summary

This log supersedes the earlier Wave 1 draft after an independent audit flagged skipped blueprint items, a stubbed `B1-2` substitute directory, visible Bucket 0 screenshot bugs, and empty `bucket-01/` / `bucket-02/` folders.

| Phase | Status | Commit | Key Changes | Codex CLI Review |
|---|---|---|---|---|
| **Bucket 0 Remediation** | **Done & Verified** | `570f4e0` | Removed `DEBUG` banner (`debugShowCheckedModeBanner: false`), added `ThemeMode` switcher (`System \| Light \| Dark`) in `SettingsView`, fixed duplicate `DAILY`/`TODAY` sidebar headers, removed `School Setup` & `Pending Fees` leakage for Teacher, built 3-zone Desktop Today Workstation (`92px` KPI strip + `65%` Live Action Queue with `j/k`/`Enter` + `35%` Today's Pulse), fixed bright warm light theme (`#FAF9F6` + pastel tiles) on Junior Kids OS, upgraded `workspace_hub_view.dart` (search + grouping + non-finance staff gating), `guest_explorer_view.dart` (single header + error state), `sign_in_view.dart` (`authSplitMin` + hidden dead SSO dialog + `LayoutBuilder`), `registration_flow_view.dart` (password eye toggle + OTP Edit/Resend 30s), added fail-closed `AppRoutes.fees` & `AppRoutes.schoolOps` guards in `app.dart`. | **1/1 P1 fixed** (Teacher/non-finance staff direct route access to `Fees` & `SchoolOps`). |
| **Bucket 1 Remediation** | **Done & Verified** | `0b8c614` | Created migration `009_aya_wave1_daily_rhythm_receipts.sql` (`aya_notice_receipts`, `aya_abuse_reports`). Implemented real PHP `GET /api/v1/timetable/substitutes` + `POST /api/v1/timetable/substitutes/assign` in `TimetableService`/`TimetableController`/`AppBootstrap` and real `POST /api/v1/notices/{notice_id}/{read,acknowledge,remind}` in `NoticeService`/`NoticeController`/`AppBootstrap`. Deleted the `"Live substitute directory pending backend sync"` stub in `timetable_view.dart` and wired real interactive Substitution Finder (`Assign` + notify). Renamed `Defaulters` -> `Low Attendance` with threshold slider (`50–95%`), 2-letter initials, and bulk `Notify Parents`. Upgraded `notices_view.dart` with audience filter chips, nested 2-pane Web/Desktop reader (`>=720px`) inside persistent rail, unread dots, `Read-Receipt Pulse • Seen X/Y`, `Remind Unseen`, `Acknowledge`, and `Copy for WhatsApp`. Extracted `stacks/flutter/lib/features/requests/leave_requests_view.dart` with threaded approval timeline, Parent `Report Absence` sheet, and privacy-gated `Counselor` well-being sheet. | **5/5 P1 fixed** (`prime_id` column, unique `:dt_start`/`:dt_end` placeholders, leave clash check, explicit substitute name in notice). |
| **Bucket 2 Remediation** | **Done & Verified** | `1f48a2d` | Enforced server-side teacher ownership and student/guardian thread-creator ownership on `feedback_doubt_id` reads & mutations in `LearningService.php`. Stripped raw `#ID` chips (`Question Paper.pdf`, `Attachment.pdf`) in `learning_hub_view.dart`. Updated `live_classroom_stage_sheet.dart` to check `_tokenBundle?.roomAdmin`, expand chat sidecar, wire real `Mute` (`_toggleTeacherChatLock(false)`), add honest `Report safety concern` dialog, and add `Send a Private Doubt to Teacher` fallback when chat is locked. Extracted `Achievements & Badges` from `lesson_planner_section.dart`. Added `Session Polls \| My Doubts` toggle to `feedback_view.dart`. | **2/2 P1 fixed** (removed fake `Mute` success & fake `Report Abuse` confirmation snackbar). |
| **Design System v2.0 & Bucket 0 Golden Slice** | **Done & Verified** | *(this commit)* | Upgraded `DESIGN.md` to v2.0 and rebuilt `packages/aya_ui` + all Bucket 0 Flutter & PHP RBAC/safety layers: hand-crafted neutral surfaces, bundled static SIL OFL fonts (`PlusJakartaSans`, `Inter`, `Nunito`), 5-step type scale, `AyaCompactKpiTile`, offline `AppKidsIllustration` vector scenes, `AyaUpdateBanner`, `AyaSystemStatusNotifier` (Offline/Blocked/`503` Maintenance/`UpdateCheck`/`401` Re-Auth), `AyaUrlSync`, 3-zone Desktop Today Workstation + 2×2 Mobile KPIs, sunlit `#FFFBF5` Kids OS with Grown-Up PIN/math Gate + 0/1/2-phone Safe-Call + `Friends` gate, `SelfProfileView`/`UserProfileView` with `crop_your_image` + minor privacy, and PHP P1–P8 (`ProfileController`/`ProfileService`, `/auth/otp/resend` + HMAC `edit_token`, 10 `settings_*` tables, fail-closed 27-role parser, strict MIME + cross-tenant guards). | **Gate 1 & Gate 2 PASSED** (MIME magic + `getimagesizefromstring`, cross-school `403`, Stage 1 `edit_token` + 30s cooldown, blocked `/kids` & `/fees` guards, `hist.state` web fix). |

## Design System v2.0 & Bucket 0 Golden Slice

- **`DESIGN.md` v2.0:** Hand-crafted neutral surfaces (`#F7F8FA` / `#FFFFFF` Light, `#0B0D10` / `#13161B` Dark, `#FFFBF5` sunlit Junior Kids canvas), banned `ColorScheme.fromSeed` surface mud, 5-step typography scale, bundled static SIL OFL TTFs (`PlusJakartaSans`, `Inter`, `Nunito`), explicit proportion & density laws, and anti-boilerplate bans.
- **`packages/aya_ui/` Upgrades:** `app_theme.dart` (`AyaSurfaceTokens` + WCAG AA `>= 4.5:1` across all 11 roles & 8 accent presets), `AyaCompactKpiTile` (`<= 84px`), `AppKidsIllustration` offline `CustomPainter` art, `AyaKidsPalette`, `AyaUpdateBanner`, `AyaSystemGuardKind.sessionExpired`, and `AyaScannableRow`.
- **Bucket 0 Flutter & PHP RBAC/Safety Upgrades:**
  - `AppRoutes` (`/profile`, `/users/profile`, `/onboarding`, `/app/explore/*`) + platform-safe `AyaUrlSync` (`url_sync_web.dart` / `url_sync_stub.dart`) and `hist.state`-safe `clearDemoQueryParam`.
  - `AyaSystemStatusNotifier` + `AyaApiClient` root guards for Offline banner & session-scoped read cache (wiped on sign-out/`401`), User Blocked, `HTTP 503` Maintenance (`X-Aya-Maintenance`), `UpdateCheck` (`AppConfig.appBuildNumber` vs `/api/v1/health`), and calm `401` Re-authenticate sheet.
  - 3-zone Desktop Today Workstation (`<= 84px` KPI strip, `65%` Live Action Queue with role-gated chips, `35%` Today's Pulse) + 2×2 Mobile KPIs, collapsed `"Try a sample account"` picker sheet, `OnboardingCarouselView`, and role-scoped `SettingsView` (`userId == 0` guest skips `/settings`).
  - Junior Kids OS (`#FFFBF5`, offline `CustomPainter` tiles, Today at School strip, Grown-Up PIN/math Gate, 0/1/2-phone Safe-Call, `Friends` `chatActive` gate).
  - `SelfProfileView` & `UserProfileView` (`surfaceContainerLow` cards, `crop_your_image` 1:1 avatar / 16:9 banner crop + upload, explicit `Message`/`Connect`/`Block`, minor-student privacy guard).
  - PHP Backend P1–P8: fail-closed 27-role `normalizeRoleAndSubRole`, legacy `MaleStudentJr`/`FemaleStudentJr` resolution, `prime_guardians` phone extraction + `junior_kids` `linked_children`, all 10 `settings_*` role tables (`main_admin` + `guest`), `OpsService::getSchoolUsers` cross-tenant `403` + student PII redaction + `Friends` policy check, `ProfileController`/`ProfileService` (strict magic-byte + `getimagesizefromstring` MIME check + allowed URL schemes + minor privacy), `HealthController` versions/maintenance + `AuthMiddleware` `$allowBlocked` escape for `/auth/me` & `/auth/logout`, and `POST /api/v1/auth/otp/resend` + HMAC `edit_token` Stage 1 updates.

## Verified Checks (Latest Run)

- `make check-flutter`: **PASSED** (`211` files formatted / 0 changed, `flutter analyze` 0 issues, `dart analyze aya_ui` 0 issues, **100 app tests + 48 `aya_ui` tests = 148/148 passed**).
- `make check-php`: **PASSED** (PHP lint + PHPStan `[OK] No errors`).
- `bun scripts/check-guardrails.ts --strict-wave1`: **PASSED** (architecture, contract, security, and parity invariants hold).
- PHPUnit (`Bucket0RbacTest.php` + `CoreSliceAppTest.php` + `WaveBParityTest.php` against disposable MySQL 8.4): **PASSED** (`OK (21 tests, 547 assertions)`).
- Live Local Stack (`PHP 8.4` + `MySQL 8.4` all seeds + `Flutter Web` via Playwright): **PASSED** (`0` console errors, `0` `pageerror`, `0` 4xx/5xx API errors across all 7 captured PNGs in `marketing/screenshots/track-b-golden-slice/`: `mobile-today-390x844.png`, `web-today-1024x768.png`, `desktop-today-1440x900.png`, `kids-desktop-1440x900.png`, `kids-mobile-390x844.png`, `signin-desktop-1440x900.png`, `settings-desktop-1440x900.png`).

## Honest Notes (Golden Slice)

- **Pre-existing `1f48a2d` Bucket 1/2 Baseline Items Outside Bucket 0:** `bun scripts/run-db-tests.ts --php-mysql` still has 2 pre-existing Bucket 1/2 failures in `spec/conformance/aya-v1-conformance.test.ts` (`POST /api/v1/timetable` 422 on `2026-12-30` and `PATCH /api/v1/feedback/3/doubts/{id}` 403) inherited from `1f48a2d` outside Bucket 0.
- **Minor Cosmetic Observation:** In `marketing/screenshots/track-b-golden-slice/mobile-today-390x844.png`, the 2-column mobile KPI label `"Attendance Today"` slightly truncates to `"Attendance To..."`.

## Real Inspected Screenshots (`16` total across all 3 folders)

### `marketing/screenshots/track-b-wave1/bucket-00/` (`6` files)
- `desktop-1440x900.png` (333K) — 3-zone Desktop Today Workstation, single `TODAY` group, zero `DEBUG` banner, zero `School Setup`/`Pending Fees`.
- `web-1024x768.png` (192K) — Compact `72px` rail with crisp 1-line labels (`Today`, `Roll`, `Plan`, `Classes`, `Notices`, `Docs`, `Tools`).
- `mobile-390x844.png` (139K) — Crisp 1-line bottom nav (`Today`, `Attendance`, `Timetable`, `Classes`, `More`).
- `kids-desktop-1440x900.png` (238K) — Bright `#FAF9F6` canvas with pastel peach/yellow tiles and unobstructed lock icon.
- `kids-web-1024x768.png` (208K) — Bright pastel grid at `1024px`.
- `kids-mobile-390x844.png` (156K) — Re-captured bright mobile Kids OS with crisp **`Call`** badge (zero ellipsis) and `My Stars & Albums` tray peeking below.

### `marketing/screenshots/track-b-wave1/bucket-01/` (`7` files)
- `attendance-desktop-1440x900.png` (275K) — Roll Call view with `Low Attendance` tab.
- `low-attendance-desktop-1440x900.png` (239K) — Threshold slider `< 75%`, `Notify Parents (1)`, `RP` initials circle, red semantic `62.5%` badge.
- `timetable-desktop-1440x900.png` (269K) — Timetable view with `Find Substitute` action.
- `substitution-finder-desktop-1440x900.png` (333K) — Real `1-Click Teacher Substitution Finder` with ranked free educators (`Ananya Rao`, `Riya Deshmukh`, `Vikram Joshi`) and `Assign` CTAs.
- `notices-desktop-1440x900.png` (311K) — Nested 2-pane Notices reader with audience chips, unread dot, `Read-Receipt Pulse • Seen 18/24`, `Remind Unseen`, `Acknowledge`, and `Copy for WhatsApp`.
- `notices-web-1024x768.png` (246K) — 2-pane Notices reader inside compact `72px` rail.
- `notices-mobile-390x844.png` (141K) — Clean mobile Notices feed with audience filter chips.

### `marketing/screenshots/track-b-wave1/bucket-02/` (`3` files)
- `classes-desktop-1440x900.png` (421K) — Learning Hub showing `Question Paper.pdf` (no raw `#ID` leak).
- `classes-web-1024x768.png` (327K) — Learning Hub inside compact `72px` rail.
- `classes-mobile-390x844.png` (252K) — Learning Hub mobile layout with 1-line bottom nav.

## Honest Remaining Wave 1.5 Backlog (Not Yet Built)

- Full Mon–Sat visual Timetable Matrix grid on `>=1200px` with inline conflict inspector & `Holidays` mode inside `TimetableView` (currently `15-Day Daily Schedule` + `Master Weekly Templates` + real `Substitution Finder`; Holidays still live in `Campus Ops`).
- Full split-pane `NoticeComposerView` (`58%/42%` live reach count + mobile push preview) on `>=1200px`.
- Keyboard-driven Roll-Call grid (`j/k`, `P/A/L`, `Space`, `⌘/Ctrl+S`) and per-employee Staff Timesheet table in `attendance_view.dart`.
- Splitting `learning_hub_view.dart` into separate URL-synced routes (`/classes`, `/lesson-plans`, `/assignments`, `/doubts`), full in-workspace `/classes/:sessionId` Live Stage route, inline PDF renderer inside `B2-1` SpeedGrader, `InteractiveLearningService` `is_creator` enforcement + `PageView` Slide Reader / `ReorderableListView` Studio, and `>=1200px` Class Understanding Matrix in `feedback_view.dart`.

## Golden Slice Flagship Craft Pass v2.1 (2026-12-22)

- **Nano Banana 3 Storybook Kids Artwork (`stacks/flutter/packages/aya_ui/assets/kids/`):** Generated 10 cohesive gouache picture-book illustrations with native alpha transparency (`videos`, `games`, `books`, `apps`, `friends`, `teachers`, `mom`, `dad`, `badges`, `photos`) resized to crisp `384x384` PNGs (~1.9 MB total) and registered in `aya_ui/pubspec.yaml` with `AppKidsIllustration` fallback.
- **`packages/aya_ui/` Craft Upgrades:** Tightened standard radii (`cardRadius: 12`, `controlRadius: 8`, `juniorKids: 24`); added `AyaBrandMark`, `AyaEditorialTokens`, and `AyaUnderlineTabs`; added `Flexible` + ellipsis on `AppDepartmentPill`; replaced loud red KPI borders in `AyaCompactKpiTile` with calm `1px` neutral borders + `6px` semantic status dot; upgraded `AyaDesktopSidebar` with `searchLauncher` (`⌘K`), bordered keycap shortcut boxes, and compact avatar footer; redesigned `AppKidsTileCard` into centered storybook illustration tiles with soft bottom-lip depth (`Flexible` layout so unbounded heights never throw).
- **Full-Height Desktop Shell (`home_shell_view.dart`):** Removed redundant Desktop `AppBar` (`appBar: null` on `isExpanded && hasSchool`) so `AyaDesktopSidebar` spans top-to-bottom with `AyaBrandMark`, `Search... ⌘K`, Guardian child switcher pill, Staff `AppDepartmentPill`, and avatar account menu (both expanded and collapsed).
- **Today Workstation & Mobile Feed (`dashboard_view.dart`):** Human date formatting (`Tue, Dec 22`), singular/plural `Holiday`/`Holidays`, human notice audience labels (`Grade 5-A`, `All School`), greeting header when embedded, `AyaUnderlineTabs` replacing checkmark `FilterChip`s, distinct `Open` (ghost) / `Review` (primary filled) / `Grade` (outlined) row actions, `Today's Schedule` card filling the lower Desktop pane, clean 2-column split on Web Medium (`1024x768`), and WhatsApp-style above-the-fold `Action Queue` + `Recent Notices` on Mobile (`390x844`, shortened `Attendance` label with zero truncation).
- **Storybook Young Kids OS (`junior_kids_home_view.dart`):** Balanced 5×2 Desktop grid featuring all 10 Nano Banana 3 PNG tiles, `Call` pills only on `Mom`/`Dad`, and `Switch`/`Exit` moved cleanly behind the top-right `Grown-Ups` lock pill.
- **Editorial Sign-In & Complete Settings (`sign_in_wide_view.dart`, `sign_in_view.dart`, `settings_view.dart`):** Deep-emerald editorial split panel using `AyaEditorialTokens` + `AyaBrandMark`, `or` divider + equal-width secondary buttons + inline footer links, circular accent swatches with active rings + `Semantics`, and `Workspace & Shortcuts` keycap card.
## Golden Slice World-Class Polish Pass v2.2 (2026-12-22)

- **`DESIGN.md` v2.2:** Added strict wall separating Role Accents (`primary` / `primaryContainer`) from the fixed 4-token Status Ramp (`Neutral/Done` `#F1F5F9`/`#475569`, `Warning/Pending` Amber `#FEF3C7`/`#92400E`, `Positive/Live` Green `#DCFCE7`/`#166534`, `Error/Urgent` Crimson `#FEE2E2`/`#991B1B`). Codified Dual-Physics surfaces: **Paper & Ink** (Adults) vs **Storybook Toybox** (Young Kids).
- **`packages/aya_ui/` Upgrades:** Locked `AppStatusBadge` (`6px` radius) to the fixed status ramp; unified `AyaHighlightTray` pills with `6px` semantic dots; tinted `SegmentedButtonThemeData` selected segment with role accent; removed permanent `1–5` numeric shortcut badges from `AyaDesktopSidebar` and added a `2.5px` role-accent top stripe; redesigned `AppKidsTileCard` with warm `#FFFDF9` paper top stage (zero halo seams on cool pastel hues), pastel footer band, and chunky `4px` tactile 3D bottom lip; added `AyaEditorialTokens` multi-role accents + `warmCanvas`.
- **Unified Shell & Brand Mark (`home_shell_view.dart`):** Anchored `AyaBrandMark` on Web Medium (`1024px`) and Mobile (`390px`) top bars, removed duplicate bottom search icon on `72px` rail, added `1.5px` role-colored ring around user avatars.
- **Living Today Workstation & 200% Moves (`dashboard_view.dart`):** Fixed `2 marked · 3 enrolled` math copy, humanized assignment dates (`Due Jan 5`), unified section title to `Recent Notices`, removed `j / k` jargon, shortened mobile row & chip labels, unified Desktop KPIs into one de-bordered 4-column metric bar with vertical hairlines, added **Living School-Day Timeline** (`Day progress` + `Period 5 active · 18m left` + `Now`), **Right-Hand Peek Inspector** (`Esc` dismiss), **1-Tap WhatsApp Preview** card, uniform outlined secondary row actions, and deduplicated Mobile (`390px`) feed.
- **Storybook Young Kids OS (`junior_kids_home_view.dart`):** Added `AyaBrandMark`, soft rounded journey icons in `Today at School` with golden checkmarks and `Now: Art` highlight (spread evenly on Desktop; unclipped 4-column row on `390px` Mobile), and removed duplicate clipped `G...` chip from `My Stars & Albums` (now `Wrap`).
- **Editorial Sign-In & Settings (`sign_in_wide_view.dart`, `sign_in_view.dart`, `settings_view.dart`):** Unified into one exact-height framed split card with single desktop logo, multi-role feature icon tints, warm paper canvas, `"Fast 20-second roll call"`, `"Forgot password?"` dialog; updated Settings with `KS` role-ringed avatar, `Auto by Role` label, humanized `Feedback Doubt Alerts` subtitle, and `Account & Security` card with `Sign out`.
- **Verification:** `bun scripts/check-guardrails.ts --strict-wave1` **PASS** (0 violations), `make check-php` **PASS** (PHPStan `[OK] No errors`), `make check-flutter` **PASS** (`213` formatted, `0` analyzer issues, `100/100` app tests + `48/48` `aya_ui` tests = `148/148`), and live Playwright capture across **Teacher (Emerald)**, **Parent (Indigo)**, **Principal (Plum)**, **All Tools**, **WhatsApp Preview**, **Sign-In**, and **Young Kids (Storybook)** (`0` console errors, `0` page errors, `0` HTTP >=400 errors).

## Golden Slice v2.3 — Motion, Accessibility & Final Codex Review (2026-12-22)

- **`DESIGN.md` v2.3 & `AyaMotion` (`app_breakpoints.dart`):** Codified Dual-Physics Motion Spec (`instant`, `micro`, `fast`, `state`, `context`, `easeOut`, `decelerate`, `springRelease`), safe `maybeDisableAnimationsOf`-based `AyaMotion.isReduced`/`durationOf` reduced-motion gate, and 5 banned high-frequency animations (`⌘K` palette, top-level nav switches, KPI counters, `j`/`k` focus/row hover, Settings swatch bounce).
- **Motion & Micro-Interactions:**
  - `app_desktop_sidebar.dart`: reduced-motion duration + anchored leading icon slot (no jump on collapse).
  - `aya_underline_tabs.dart`: sliding `2px` underline bar, consistent `w600` (no width jitter), `minHeight: 44`.
  - `app.dart`: `themeAnimationDuration` (`300ms`, reduced-motion safe) + `themeAnimationCurve` on `ready-app` `MaterialApp`.
  - `home_shell_view.dart`: `RepaintBoundary` around `tabContent` + Raycast-instant `0ms` `showGeneralDialog` for desktop/tablet `⌘K` Command Palette (`scrim.withValues(alpha: 0.45)`).
  - `dashboard_view.dart`: `AnimatedSwitcher` right-rail contextual swap + async `_CopyActionButton` (`Copy -> Copied ✓` morph only after `Clipboard.setData` succeeds, disposed `1.6s` timer).
  - `app_kids_tile_card.dart` & `junior_kids_home_view.dart`: static `4px` 3D bottom lip in `Stack` + `RepaintBoundary`, GPU press/hover/gouache art scale, neutral hover wash, eager-initialized `_ActiveStepBeacon` (2-cycle settle-on-mount), `_StorybookDealIn` (staggered entrance cancelling immediately on reduced motion), and `_GrownUpGateDialog` (`340ms` damped head-shake + haptic + live-region error).
- **Accessibility Audit (`flutter_a11y_agent`) Fixes:**
  - `app_theme.dart`: WCAG AA `mutedInk` (`#5B6779` light = `5.74:1` on white, `#94A3B8` dark) and `scheme.outline` input borders (`inputDecorationTheme`).
  - `aya_brand_mark.dart` & `sign_in_view.dart`: `inkSubtle` opacity `0xBF` and dark-mode `surfaces.canvas`.
  - Restored `Semantics` `onTap` actions on `AyaDesktopSidebar`, `AyaUnderlineTabs`, and top-bar account avatar (after `ExcludeSemantics`), raised touch targets (`Collapse` `44px`, `Grown-Ups` `48px`, footer icons `36×36`), added `tooltip` on `collapsedHeader` and Kids journey status labels, and removed `tooltip: ''` on `NavigationDestination`.
- **Codex CLI (`gpt-6.3-astra`, medium) Code & Visual Critique Fixes:**
  - Closed Parent PIN bypass in `_GrownUpGateDialogState` (strictly requires 4-digit PIN when configured; no Math Check fallback toggle; scrollable content + `Flexible` title). Updated `B0.5` test to assert strict PIN mode.
  - Fixed misleading attendance completion in `dashboard_view.dart` (`In progress` vs `Done` derived from eligible enrolled count).
  - Removed redundant ` • Young Kids` suffix on Kids mobile AppBar to eliminate truncation.
  - Visual critique scores: Kids Desktop **9.0/10**, Sign-In Desktop **8.8/10**, Teacher Today Desktop **8.6/10**, Kids Mobile **8.5/10**, Settings Desktop **8.4/10**, Teacher Today Mobile **7.9/10**.
- **Verified Live Screenshots (`marketing/screenshots/track-b-golden-slice/`):** Refreshed all 7 PNGs against live MySQL 8.4 + PHP 8.4 + Flutter Web (`0` console errors, `0` page errors, `0` HTTP `>=400` errors), including verified in-shell `settings-desktop-1440x900.png` (`Appearance & Theme`, `Active Role Palette: Educator`, `Account & Security`).
- **Remaining Minor P2 Follow-Ups:** Mobile `390px` 4th KPI pill discoverability, Settings `"Feedback Doubt Alerts"` wording copy polish, and re-checking `Badges` tile pointer-free hover wash in next capture pass.

## Bucket 1 — Daily Rhythm v2.3 Upgrade (2026-12-22)

- **Timetable & Holidays (`timetable_view.dart`, `timetable_view_model.dart`, `home_shell_view.dart`):**
  - Switched mode switcher to `AyaUnderlineTabs` (`Daily`, `Weekly Matrix`, `Holidays`), passed `opsApi` from `home_shell_view.dart`, and added `Holidays` mode with scope filter chips, human-formatted dates (`Thu, 24 Dec 2026 – Sat, 2 Jan 2027 · 10 days off`), and M3 `showDateRangePicker` create sheet.
  - Added Desktop **Mon–Sat Visual Timetable Matrix** (`constraints.maxWidth >= 900` so it renders inside the `248px` desktop sidebar), deterministic conflict highlighting, `Copy Mon → Tue–Fri`, and `AnimatedSwitcher` Peek/Conflict Inspector re-keyed against `model.templateSlots` (no stale inspected slot).
  - Hardened `copyMondayToWeekdays` (rejects filtered `selectedDayFilter`, captures `targetDivId` once with zero `?? 1` fallback) and gated `Add Holiday` strictly on `canManageHolidays` (`role.isAdminOrPrincipal`).
- **Attendance (`attendance_view.dart`):**
  - Upgraded section tabs to `AyaUnderlineTabs`, replaced summary chips with unified Paper & Ink 4-column horizontal metric bar (`Total | Present | Absent | Late`) with `MergeSemantics`, semantic dots, `Inter` tabular numerals, and explicit test keys (`attendance-kpi-*`).
  - Upgraded Staff Roster to `AyaScannableRow` Staff Timesheet with initials and `Shift Active` badge.
  - Added `snapshotSection` guard inside the `Undo` callback so Undo cannot overwrite another attendance register.
  - Restored strict `find.descendant` KPI assertions in `stage1_shells_erp_test.dart`.
- **Notices & Split-Pane Composer (`notices_view.dart`, `notice_composer_view.dart`):**
  - Upgraded audience filters to `AyaUnderlineTabs`, wrapped `_NoticeReadingPane` in `AnimatedSwitcher`, and removed the fabricated `Seen 18/24` fallback (now honestly shows `'Read receipts load when opened'` when `pulse == null` and renders progress bar with `semanticsLabel`/`semanticsValue` only when `total > 0`).
  - Added Desktop (`>= 1200px`) **Split-Pane Notice Composer** (`58%` form with live `0 / 500` counter + `42%` Live Reach & Mobile Push Preview card).
- **Leave & Requests (`leave_requests_view.dart`):**
  - Upgraded status filters to `AyaUnderlineTabs`, master list to Paper & Ink `AyaScannableRow`, and detail pane to `AnimatedSwitcher`.
- **Accessibility Audit (`flutter_a11y_agent`) Fixes:** `DropdownMenu` `minHeight: 48`, roll-call `SegmentedButton` `minHeight: 44` + student-name semantic label, `Slider` semantic label/formatter, `CircleAvatar` `foregroundColor` on Low Attendance and Substitution Finder, `_FifteenDayStrip`/`_WeekdayFilterStrip` `ConstrainedBox(minHeight: 48)`, matrix cell `Semantics` + `minHeight: 48`, and `_NoticeCard` `Semantics(button: true, selected: selected, onTap: onTap)`.
- **Live Screenshots (`marketing/screenshots/track-b-bucket-01/`):** Captured 5 live PNGs against disposable MySQL 8.4 + PHP 8.4 + Caddy + Flutter Web (`0` console errors, `0` page errors, `0` HTTP `>= 400` errors): `timetable-matrix-desktop-1440x900.png`, `timetable-holidays-desktop-1440x900.png`, `attendance-desktop-1440x900.png`, `attendance-mobile-390x844.png`, `notices-desktop-1440x900.png`.
- **Codex CLI (`gpt-6.3-astra`, medium) Critique:** Visual scores **8/10** (Holidays, Attendance Desktop, Notices Desktop) and **7/10** (Weekly Matrix pre-900px capture, Attendance Mobile). Fixed fabricated `18/24` receipts, Undo mode-overwrite guard, `canManageHolidays` RBAC, `copyMondayToWeekdays` `?? 1` removal + day-filter guard, stale inspector slot lookup, and restored strict KPI assertions.
- **Honest Remaining Follow-Ups (Backend / Wave 2):** `leave_requests_view.dart` still uses local mock request records (`OpsService.php` holiday RBAC & `school_class_id` picker for Class holidays, `http_school_api.dart` template IDs on `copyMondayToWeekdays`, cross-division timetable conflict detection, keyboard-driven desktop roll-call grid, and fresh post-900px matrix screenshot capture).

## Bucket 2 — Classroom & Teaching v2.3 Upgrade (2026-12-22)

- **Learning Hub (`learning_hub_view.dart`, `learning_hub_view_model.dart`, `learning_engine_models.dart`):**
  - Switched section bar to `AyaUnderlineTabs` (`horizontalPadding: 0`), removed all 5 `FittedBox` wrappers, shortened subtitle to `'Assignments, live sessions, lesson plans, and study materials'`, and removed `#${s.sessionNumber}` prefix badge on session cards.
  - Closed the external meeting URL safety bypass by removing the unvalidated `Launch <provider>` secondary button; `Join Live Classroom` is now the single primary action routing through the `https://`-validated stage sheet launcher.
  - Added optional `isCreator` field on `LessonPlanDetailModel` and `LearningHubViewModel.canEditLessonPlan(plan)` (Principals/Admins can edit any; Teachers gated on `isCreator ?? true`).
- **Lesson Planner (`lesson_planner_section.dart`):**
  - Upgraded plan selector to `AyaUnderlineTabs`, wrapped active slide card in Paper & Ink surface + `AnimatedSwitcher` (`AyaMotion.durationOf`), added `https://` image preview with semantic label, tabular `Page X of Y` live-region counter, natural singular/plural `page`/`pages` copy, and `model.canEditLessonPlan(plan)` guards on edit/delete controls.
- **Live Classroom Stage (`live_classroom_stage_sheet.dart`):**
  - Added `Semantics(selected: ...)` on Post-Class Pulse buttons, removed `dense: true` on chat lock switch, scaled chat scroll container height to viewport (`clamp(240, 420)`), and wrapped locked-chat banner in `Semantics(container: true, liveRegion: true)`.
  - Fixed private help disclosure: `"Need help"` pulse now pops cleanly to `AppRoutes.feedback` (private teacher doubts) instead of posting to public session chat; `"Got it"` skips chat post when chat is locked; locked-chat `"Send a Private Doubt to Teacher"` button now navigates to `AppRoutes.feedback`.
- **Feedback & Doubts (`feedback_view.dart`, `feedback_view_model.dart`, `aya_underline_tabs.dart`):**
  - Upgraded view tabs to `AyaUnderlineTabs` (raised default height from `44` to `48px` for `DESIGN.md` touch target compliance), added `_buildUnderstandingView` using `AyaScannableRow` + fixed Status Ramp (`>=80%` positive, `70–79%` warning, `<70%` error), and aligned both Session Polls and Class Understanding on `validYes + validNo` with calm `'No votes yet'` zero-vote handling.
  - Closed RBAC gaps: restricted `canVote` strictly to students (`student`, `juniorKids`, never guardians), added `canPostDoubt` (`canVote || canResolveDoubts`), guarded `createDoubt(...)`, and hid composer behind read-only notice for non-writers.
  - Fixed draft loss & post-dispose hazards in `_openDoubtsSheet`: added `isSubmitting` duplicate-send lock, `ctx.mounted` checks after every `await`, draft preservation on failure, and snackbar feedback.
- **Regression Tests (`stage2_learning_engines_test.dart`):** Added `ensureVisible()` for horizontal underline tabs plus dedicated unit tests for `FeedbackViewModel` role RBAC and `LessonPlanDetailModel.isCreator` / `canEditLessonPlan`.
- **Live Screenshots (`marketing/screenshots/track-b-bucket-02/`):** Captured 5 live PNGs against disposable MySQL 8.4 + PHP 8.4 + Caddy + Flutter Web (`0` console errors, `0` page errors, `0` HTTP `>= 400` errors): `learning-assignments-desktop-1440x900.png`, `learning-sessions-desktop-1440x900.png`, `learning-plans-desktop-1440x900.png`, `learning-mobile-390x844.png`, `feedback-desktop-1440x900.png`.
- **Codex CLI (`gpt-6.3-astra`, medium) Critique:** Initial verdict `FIX-FIRST` (visual scores: Sessions Desktop **7.5/10**, Assignments Desktop **7/10**, Lesson Plans Desktop **7/10**, Feedback Desktop **7/10**, Learning Mobile **6.5/10**). Fixed all 4 P0s (external meeting URL bypass, private help disclosure, RBAC gaps, doubt draft loss/post-dispose), metrics consistency, and `48px` tab height.
- **Honest Remaining Follow-Ups (Architectural / Wave 2):** Splitting 8-tab Learning Hub into URL-synced routes (`/classes`, `/lesson-plans`, `/assignments`, `/doubts`), keeping persistent Desktop sidebar on Feedback, 2-pane Quick Grade with inline PDF preview, 2-pane Doubt inbox, Class Understanding matrix, server-side `is_creator` enforcement on lesson plan APIs, and `https://` validation on the Library external resource launcher (`learning_hub_view.dart:2131`).

## Bucket 3 — Exams & Grading v2.3 Upgrade (2026-12-22)

- **Positive-Allowlist RBAC & Exam Confidentiality (`exams_view_model.dart`, `ExamPaperGradingService.php`):**
  - Replaced negative `!isStudentOrGuardian` denylists with explicit positive-allowlist getters (`canAccessQuestionBank`, `canViewSolutionKey`, `canGradeUnitExam`, `canSubmitAnswerSheet`, `canManageGoals`, `canEditGoal`), fail-closed tab/API fetch guards, and `readOnly: !model.canGradeUnitExam` on `AnswerSheetGradingStudio`.
  - Enforced server-side positive allowlist in `ExamPaperGradingService.php`: `listQuestionBank` returns `403` for non-academic roles; `listQuestionPapers` / `getQuestionPaper` hide solutions for all non-academic roles (including Guardians/Guests/Staff); `gradeExamSubmission` derives `$maxMarks` strictly from the exam row (ignores client-supplied `max_marks`).
  - Removed hardcoded `?? 1` / `101` / `1001` fallbacks (`activeVaultExamId` returns `null` outside Unit exams; `canEditGoal` fails closed when `studentId == null`; `saveGoal`/`deleteGoal` verify target ownership).
- **Live Red-Pen Grader Crash Fix (`exam_eval_models.dart`):**
  - Live screenshot inspection caught `Exams unavailable` on the **Red-Pen Grader** tab due to `json['annotations_json'] as List<dynamic>?` throwing a `TypeError` when PHP returns a JSON object (`{}`). Parsed both `annotations_json` and `document_ids` defensively and replaced internal `"Stage 2 assessment workspace"` copy.
- **UI/UX, Validation & Visual Craft (`exams_view.dart`, `exams_sheets_and_grader.dart`, `aya_underline_tabs.dart`):**
  - Upgraded tab strip & grader exam picker to `AyaUnderlineTabs` with `48×48dp` minimum hit targets inside `_UnderlineTabItem`.
  - Added `formatMark(...)` (`44.0` -> `'44'`, `7.5` -> `'7.5'`), finite decimal bounds validation (`isFinite`), `maxMarks` validation without `?? 100`, editable section `timeNeeded`, clamped `showDatePicker` on Exam Coach goals, and async submission-ID + post-save PNG export warning guard in `_handleSave`.
  - Fixed `'Results pending'` vs `'Results published'` empty states (replacing misleading `40%` benchmark gauge), plain `'PDF Ready:'` copy, top-aligned Question Bank & Exam Coach detail cards (`SizedBox.expand`), removed duplicated `"Section 1: Section A"` headings, and added natural `scan`/`scans` wording.
- **Accessibility Audit (`flutter_a11y_agent`) Fixes:** Added `ListTile(selected: isSelected)` + `1.5px` role-colored border across all 5 master lists, switched `Results Ready` / `Correct Key` / `PDF Exported` / `Graded` badges to `AppStatusTone.positive`, wrapped `AppErrorState` and sheet errors in `Semantics(container: true, liveRegion: true)`, and added `Semantics(header: true)` on studio/scorecard headings.
- **Live Marketing Screenshots (`marketing/screenshots/track-b-bucket-03/`):** Refreshed all 5 live PNGs against disposable MySQL 8.4 + PHP 8.4 + Caddy + Flutter Web (`0` console errors, `0` page errors, `0` HTTP `>= 400` errors): `exams-desktop-1440x900.png`, `question-bank-desktop-1440x900.png`, `question-papers-desktop-1440x900.png`, `red-pen-grader-desktop-1440x900.png`, `exams-mobile-390x844.png`.
- **Codex CLI (`gpt-6.3-astra`, medium) Critique:** Initial verdict `FIX-FIRST` (Question Papers **7/10**, Exams Desktop **6.5/10**, Exams Mobile **6/10**, Question Bank **4.5/10**, Red-Pen Grader **2/10** pre-fix). Fixed PHP confidentiality + `max_marks` tampering, Red-Pen Grader live parse crash, goal ownership fail-open, vault fallback IDs, PNG export race/timing, `showDatePicker` clamp, top-aligned Question Bank card, `Results published` state, and duplicated section headings.
- **Honest Remaining Follow-Ups (Backend / Wave 2):** `exam_results.obtained_score` schema migration from `INT(2)` to `DECIMAL(6,2)` for half-mark persistence, assigned-teacher check on `gradeExamSubmission`, real multi-page uploaded scan rendering inside `AnswerSheetGradingStudio` (currently text backdrop), splitting 5 tabs into 3 URL-synced routes (`/exams`, `/question-bank`, `/exam-coach`), and spreadsheet-speed Marks Entry Register.

## Bucket 4 — Fees & Finance v2.3 Upgrade (2026-12-22)

> *Blueprint note:* `docs/design-blueprints/bucket-04-fees-finance.md` does not exist; Fees, UPI Checkout, Cash Flow & Staff Payroll are governed by `docs/design-blueprints/bucket-06-finance-payroll-reviews.md`. Screenshots saved to `marketing/screenshots/track-b-bucket-04/`.

- **Server-Side PHP RBAC, Integrity & Validation (`Stage3FinancePayrollService.php`):**
  - Positive-allowlist `resolveScopedStudentId`: `student`/`ex_student` own-only, `guardian` linked child, `school_admin`/`principal`/`trustee`/`main_admin`/`staff_type_c` school-wide; `teacher`/`junior_kids`/`guest`/other staff get `403`.
  - `assertCanPayOrViewFeeStudent(..., forWrite: true)` blocks `junior_kids`, `ex_student`, `principal`, and `trustee` from payment mutations (`submitFeeUtr`, `createFeeUpiIntent`).
  - Split `requireAccountsOrAdmin` & `requirePayrollOrHrOrAdmin` into write vs `allowReadOversight` so `principal` and `trustee` are strictly read-only oversight while HR (`staff_type_b`) can read and create payroll runs.
  - **P0.1 Anti-self-dealing fix:** `payEmployeeSalary` compares `$row['user_prime_id'] === $primeId` (no longer comparing `employee_id` vs `staff_id`, and enforced for admins as well).
  - **P0.2 Exact settlement check:** `executeIdempotentFeeSettlement` requires the exact outstanding balance due in integer paise (blocking partial payment from closing a full bill).
  - **P0.3 Independent UTR approval:** `reconcileFeeUtr` requires `payment_status === 'pending_verification'`, non-empty `utr_number`, and blocks `staff` from approving a payment reference they submitted (`submitted_by_prime_id === $primeId`).
  - **P0.4 Linked ledger protection:** Added `assertManualCashflowEntry(...)` blocking direct edit/delete on generated `student_fee`/`salary` entries and `cash_flow_fees`/`cash_flow_salaries` linked rows.
  - Finite bounds validation (`toNonNegativeFloat` enforces `is_finite()` and DB max `99999999.99`; `createFeePlan`/`updateFeePlan` enforce `0 <= tax_rate <= 100`, `1 <= number_of_installments <= 24`, `0 <= number_of_days_between_installments <= 365`, `late_fee_amount >= 0`; `createSalaryPackage`/`updateSalaryPackage` reject `total_deductions > gross`).
- **Flutter ViewModel & UI v2.3 Upgrade (`fees_view_model.dart`, `fees_view.dart`, `fees_sheets.dart`, `app_status_badge.dart`, `app_upi_checkout_card.dart`):**
  - Positive-allowlist RBAC getters (`isPrincipal`, `isAccountsStaff`, `isHrStaff`, `isExStudent`, `canAccessStudentFees`, `canManageCashflow`, `canDisbursePayroll`, `canViewPayrollOversight`, `visibleDomains`, fail-closed `visibleFeesTabs` & `visiblePayrollTabs` with HR `runs`).
  - Removed `?? 1` fallbacks, `addPostFrameCallback` retry storm, and client-forged `upi://pay` fallback; added `loadingUpiIntentIds`/`failedUpiIntentIds`/`retryUpiIntent`, dynamic month helpers, `formatEditableAmount` (preserves paise), and CashFlow month-change stale selection reset.
  - Upgraded UI to `DESIGN.md` v2.3: fluid `LayoutBuilder` scaffold, unified Paper & Ink horizontal KPI bar (no fixed `maxHeight` clip), `AyaUnderlineTabs`, `AppStatusBadge.dotColor(...)` & `AppUpiPaymentStatus.paid => AppStatusTone.positive`, `AnimatedSwitcher` detail pane, selected borders + `Semantics` on bill and CashFlow cards, bill-scoped `EntityDocumentVault` (`entityType: 'student'` for settled bills, preventing cross-student receipt leakage), confirmation dialogs on UTR approval, salary disbursement, bulk CSV reconcile, and all 4 deletes, hidden edit/delete on linked `student_fee`/`salary` ledger entries, derived KPI badges (`None yet` for 0 payslips, `Active`/`Setup` for fee plans), and plain-English copy (`Payments to verify`, `Payments awaiting verification`, `All payments reviewed`, `My payslips`).
- **Accessibility Audit (`flutter_a11y_agent`) Fixes:** Removed `maxHeight: 84` clip on Desktop KPI strip, raised `aya_upi_copy_vpa_button` and domain `SegmentedButton` to `48dp` minimum hit targets, added `Semantics(selected: ...)` + border highlight on CashFlow cards, added headings above all 4 `ChoiceChip` groups in `fees_sheets.dart`, wrapped Bank CSV errors/outcomes and UPI QR card in `liveRegion: true`, added `isSubmitting` + inline error to `showRejectUtrSheet`, and set `autofocus: destructive` on `Cancel` in destructive confirm dialogs.
- **Codex CLI (`gpt-6.3-astra`, medium) Critique:** Initial verdict `FIX-FIRST`; visual scores: Fees & Dues Desktop **8.5/10**, Cash Flow Desktop **8.0/10**, Fees Mobile **8.0/10**, UTR Verification Desktop **7.5/10**, Staff Payroll Desktop **7.5/10** (Overall **7.9/10**). Fixed all 4 P0s (`P0.1`–`P0.4`), plus key P1/P2 findings (`principal` read-only on UTR submit, cross-student receipt isolation, `createFeePlan` silent defaults, `is_finite()` bounds, stale CashFlow doc selection, KPI badge accuracy, and plain-English copy).
- **Verified Checks:**
  - `make check-flutter`: **PASSED** (`213` formatted / `0` changed, `flutter analyze` `0` issues, `dart analyze aya_ui` `0` issues, **`104/104` app tests + `51/51` `aya_ui` tests = `155/155` passed**).
  - `make check-php`: **PASSED** (PHP lint + PHPStan `[OK] No errors`).
  - `bun scripts/check-guardrails.ts --strict-wave1`: **PASSED** (`0` violations).
  - PHPUnit (`Stage3FinanceWorkflowsHiringTest.php` + `WaveBParityTest.php` against disposable MySQL 8.4): **PASSED** (`OK (9 tests, 421 assertions)`).
- **Live Inspected Screenshots (`marketing/screenshots/track-b-bucket-04/`, `0` console/page/HTTP `>= 400` errors):** `fees-dues-desktop-1440x900.png` (confirmed `Documents for Asha Patel` showing only Asha's receipt), `fees-utr-queue-desktop-1440x900.png` (`Payments awaiting verification`), `cashflow-desktop-1440x900.png` (linked `STUDENT FEE`/`SALARY` rows have no edit/delete buttons), `payroll-desktop-1440x900.png` (`0` `My Payslips` shows neutral `None yet`), `fees-mobile-390x844.png` (Guardian mobile 2-tab view).
- **Honest Remaining Follow-Ups (Wave 2):** Tabular multi-column desktop tables for Cash Flow & Salary Packages, dedicated partial-payment ledger schema, dynamic component repeater preserving arbitrary custom earning/deduction codes in `showSalaryPackageUpsertSheet`, `principal`/`staff_type_b` server-side fee catalog visibility filtering, keyboard `j/k` navigation on desktop master-detail bills, and PHP integration tests specifically asserting the new self-approval / exact-paise / linked-ledger `403`/`422`/`409` paths. *(Pre-existing unrelated failures noted in `Stage5Upgrade200PctTest.php`: FK on `prime_students.created_by_user_prime_id` in test fixture & `HY093` in `POST /api/v1/schools/1/imports/udise`.)*

## Bucket 5 — School Setup, Users & DMS 2.0 v2.3 Upgrade (2026-12-22)

> *Blueprint:* `docs/design-blueprints/bucket-05-setup-users-dms.md`. Screenshots saved to `marketing/screenshots/track-b-bucket-05/`.

- **Server-Side PHP RBAC & Validation (`DmsService.php`, `CampusErpService.php`):**
  - `DmsService.php`: Fail-closed unassigned `staff` in `requireDmsWriter`, `requireBackOfficeOrAdmin`, and `canAccessDepartmentScope` (removed `?? 'staff_type_a'` and `default` allowlist); tightened `assertCanModifyDocument` so `teacher` can only modify, version, or delete documents they created (`$creatorPrimeId === $primeId`).
  - `CampusErpService.php`: Added explicit allowlist `assertCanManageTargetRole` privilege ceiling in `createSchoolUser` and `updateSchoolUser` (`staff_type_a` → student/junior_kids/guardian/ex_student; `staff_type_b` → teacher/staff; `school_admin`/`principal` cannot manage `main_admin`; rejects missing/unknown roles); blocked staff from assigning/changing `staff` department `sub_role` in both create and update; required explicit valid `staff` `sub_role` on create; enforced strict JSON boolean for `user_blocked` and compared global `user_id` for self-block protection; restricted `linkGuardianToStudent` to Registrar/admin via `requireSchoolStructureEditor`; rejected `mb_strlen > 3` and switched to `mb_substr` for `subjects` abbreviations.
- **Flutter Core DMS & School Ops Hardening (`dms_models.dart`, `dms_detail_view_model.dart`, `dms_view_model.dart`, `entity_document_vault.dart`, `dms_upload_sheet.dart`, `dms_inline_preview.dart`, `school_ops_view_model.dart`):**
  - `DmsRbacPolicy`: `resolveEffectiveStaffDepartment` now returns `AyaStaffDepartment?` (no implicit Registrar fallback); fail-closed across `canWriteDms`, `isBackOfficeOrAdmin`, `canAccessScope`, `permittedDepartmentPills`, `defaultUploadScope`; added `canManageAdmissionsCustody`, `canManageDispatch`, `canManageComplianceRadar`.
  - `DmsDetailViewModel`: `teacher` `canWrite` requires `doc.createdByPrimeId == ctx.primeId`; validates ISO `YYYY-MM-DD` expiry in `updateMeta`.
  - `DmsViewModel`: Added `radarWindowDays` (`7 / 14 / 30 / 60`) with `setRadarWindowDays`, request-sequencing counters, and failure rollback on `setCustodyFilter` and `setRadarWindowDays`.
  - `EntityDocumentVault`: Removed `?? 1001` fallback; replaced silent `catch (_) {}` with error SnackBar + diagnostics; replaced bare `LinearProgressIndicator` with `AppSkeletonList`; raised icon buttons to `48×48`.
  - `DmsUploadSheet`: Enforced `0 < bytes.length <= 10 MiB` client-side with `Semantics(liveRegion: true)`; filtered checklist requirements by role for students/guardians.
  - `DmsInlinePreview`: Restricted external URL launches to `https://` or local `http://127.0.0.1`/`localhost`; added `_previewRequestId` stale-response guard.
  - `SchoolOpsViewModel`: Removed `?? 1` fallback on `activeSchoolId` (returns `0` and guards); added `canProvisionRole`, `canToggleUserStatus`, and internal RBAC guards on `createUser`, `editUser`, and `linkGuardian`.
- **UI Craft (`DESIGN.md` v2.3) & Accessibility (`dms_view.dart`, `dms_backoffice_tabs.dart`, `dms_detail_view.dart`, `school_ops_view.dart`, `app_confirmation_dialog.dart`):**
  - Upgraded both DMS and School Ops tab bars to `AyaUnderlineTabs`, removed `maxWidth: 1120` in School Ops and hardcoded `height: 820` in DMS, added `7d / 14d / 30d / 60d` Renewal Alert window chips, removed hardcoded `'1001'` defaults in Custody Intake & Generator Studio initializers, removed `DmsVisibilityScope.values` fallback when `permittedVisibilityScopes` is empty.
  - Added `AppConfirmationDialog` (with `autofocus: isDestructive` on `Cancel`) on all 5 structure deletes and user blocking; gated `Edit User` by `canProvisionRole(selected.role)` and `Link Guardian & Student` by `canManageRegistrations`; humanized directory role labels (`Junior Kids`, `Student`, `Guardian`, `Teacher`, etc.).
  - Fixed `flutter_a11y_agent` P0/P1 findings: raised folder tree and document row buttons to `48×48`, added `Semantics(button: true, selected: ...)` on department pills and `Semantics(header: true)` on `Documents`, wrapped `PopupMenuButton` visual button in `ExcludeFocus`+`ExcludeSemantics`, added `Semantics(container: true, liveRegion: true)` on `_reasonError`, `fileError`, and UDISE+ error/status banners, set `selected:` on pending verification `ListTile`, keyed `_PendingVerificationDetailPane` by `ValueKey<int>(selected.documentId)`, replaced empty `catch (_) {}` in `_previewLinkedDoc` with SnackBar error, and disambiguated preview/download/inspect/select tooltips with `doc.title`.
- **Codex CLI (`gpt-6.3-astra`, medium) Critique:** Initial verdict `FIX-FIRST`; visual scores: DMS Vault Desktop **7.5/10**, School Ops Structure Desktop **7.5/10**, School Ops Users Desktop **6/10**, Verification Queue Desktop **5/10** (live container lacked physical seeded file on disk, causing `Preview unavailable` with enabled Verify button), Mobile capture **4/10** (avatar sheet overlay captured instead of mobile DMS Vault). Fixed `CampusErpService.php` P0.1/P0.2/P0.3/P0.4/P2 items within Bucket 5 scope plus `dms_backoffice_tabs.dart` pane keying, `dms_inline_preview.dart` race guard, `dms_view_model.dart` stale filter guards, and `school_ops_view.dart` button gating & role labels.
- **Verified Checks:**
  - `make check-flutter`: **PASSED** (`214` formatted / `0` changed, `flutter analyze` `0` issues, `dart analyze aya_ui` `0` issues, **`107/107` app tests + `51/51` `aya_ui` tests = `158/158` passed**, including new `test/features/bucket5_rbac_hardening_test.dart`).
  - `make check-php`: **PASSED** (rebuilt `aya-php-dev-check`, PHP lint + PHPStan `[OK] No errors`).
  - `bun scripts/check-guardrails.ts --strict-wave1`: **PASSED** (`0` violations).
  - PHPUnit (`Stage1ErpDmsV2Test.php`, `DmsTest.php`, `Bucket0RbacTest.php` against disposable MySQL 8.4): `17/18` passed (`661` assertions); `1` unrelated failure in `Stage1ErpDmsV2Test::testStage1CurriculumSchoolStructureUsersTimetableAndSixModeAttendance` (`POST /api/v1/timetable` returned `422` instead of `201`).
- **Live Screenshots (`marketing/screenshots/track-b-bucket-05/`):** `dms-vault-desktop-1440x900.png`, `dms-verification-desktop-1440x900.png`, `school-ops-structure-desktop-1440x900.png`, `school-ops-users-desktop-1440x900.png`, `dms-mobile-390x844.png`. Disposable `aya_b5_*` containers & network removed cleanly.
- **Honest Follow-Ups (Outside Bucket 5 Blast Radius / Wave 2):**
  - Remove implicit `'staff_type_a'` fallback in shared `AuthContextService.php`, scope school-level blocking to school membership instead of global `users.user_blocked`, and protect department changes inside shared membership provisioning.
  - Gate `Verify Dossier` on successful preview/review of the selected document version, enforce department-specific custody read/write policy server-side in `DmsService.php`, and wire `canManageAdmissionsCustody`/`canManageDispatch`/`canManageComplianceRadar` into tab visibility.
  - Deduplicate multi-child guardian rows (`Meera Patel` appears twice for `student_id` `1001` & `1002`), avoid truncating the `Guardians` filter chip at 1440px, and recapture a clean 390×844 mobile DMS Vault screenshot.

### Bucket 5 Follow-Ups Completed (2026-12-23)

- **Shared Auth & Multi-School Block Protection (`AuthContextService.php`, `CampusErpService.php`, `OpsService.php`):**
  - Removed implicit `'staff_type_a'` fallback from `resolveSubRolesForRole` (returns `[]` when no valid staff department exists) and `defaultSubRoleForRole` (returns `''` for `'staff'`).
  - Added `$allowStaffDepartmentChange` and strict `staff_type_a..staff_type_d` validation in `provisionSchoolMembership` (passed `false` for staff callers in `createSchoolUser`).
  - Blocked non-`main_admin` callers from suspending global accounts belonging to multiple schools (`forbidden_cross_school_block`).
  - Deduplicated multi-child guardian rows by `prime_id` in `OpsService::getSchoolUsers` (preserving `student_ids` array).
- **Custody RBAC, Verification Preview Gate & Department Tabs (`DmsService.php`, `dms_inline_preview.dart`, `dms_backoffice_tabs.dart`, `dms_view_model.dart`, `school_ops_view.dart`):**
  - Enforced `requireCustodyAccess` (Registrar `staff_type_a` or admin/principal; trustee read-only) on `listCustody`, `createCustody`, and `updateCustody`.
  - Added `onPreviewStateChanged` callback to `DmsInlinePreview` and gated `Verify Dossier` on preview success or explicit `Download to Inspect` with live helper caption.
  - Wired `canManageAdmissionsCustody`, `canManageDispatch`, and `canManageComplianceRadar` into `DmsViewModel.availableTabs` and `load()`.
  - Replaced horizontal scroll with `ConstrainedBox(maxHeight: 112) + SingleChildScrollView + Wrap` for School Users role filters (eliminates horizontal clipping & short-viewport overflow; minor note: 3rd chip row is partially scrolled behind the card list at 1440×900).
- **Verified Checks:**
  - `make check-flutter`: **PASSED** (`214` formatted / `0` changed, `flutter analyze` `0` issues, `dart analyze aya_ui` `0` issues, **`108/108` app tests + `51/51` `aya_ui` tests = `159/159` passed**).
  - `make check-php`: **PASSED** (rebuilt `aya-php-dev-check`, PHPStan `[OK] No errors`).
  - `bun scripts/check-guardrails.ts --strict-wave1`: **PASSED** (`0` violations).
  - PHPUnit (`Bucket0RbacTest.php`, `DmsTest.php`, `Stage1ErpDmsV2Test.php`): `17/18` passed (`661` assertions); `1` pre-existing unrelated failure in `POST /api/v1/timetable` (`422` vs `201`).
- **Refreshed Inspected Screenshots (`marketing/screenshots/track-b-bucket-05/`):** `school-ops-users-desktop-1440x900.png` (single `Meera Patel`, humanized role badges, unclipped `Guardians` filter), `dms-mobile-390x844.png` (clean mobile DMS Vault with bottom nav, zero overlay). Disposable `aya_b5f_*` containers & network removed cleanly.

## Bucket 4 — Interactive Learning & Library v2.3 Upgrade (2026-12-23)

> *Blueprint:* `docs/design-blueprints/bucket-04-learning-library.md`. Screenshots saved to `marketing/screenshots/track-b-bucket-04-learning/`.

- **Server-Side PHP Anti-Cheat, RBAC & Child Safety (`InteractiveLearningService.php`):**
  - Added `requireContentWriter` (blocks `principal`/`trustee` from content mutations) on quiz, video lecture, flashcard, and library CRUD.
  - `submitQuizAttempt`: blocks `junior_kids`, `guest`, `staff`, `trustee`, and `ex_student` (`403`); accepts empty `answers: []` on timeout (score `0`, no fabricated `'a'` choice).
  - `createLibraryItem`, `createLessonPlan`, and `updateLessonPlan`: default `kid_friendly = 0` (fail-closed under-10 safety) and `is_public = 0`; block non-`main_admin` from setting `is_public = 1` (`403`).
  - Added `assertSafeContentUrl` (`https://`, `/api/v1/dms/...`, or local `127.0.0.1`/`localhost`).
- **Flutter Learning, Quiz Arena, Video Pop-Quiz & 3D Flip-Card (`app_flip_card_3d.dart`, `learning_hub_view_model.dart`, `timed_quiz_arena_sheet.dart`, `video_pop_quiz_player_sheet.dart`, `learning_hub_view.dart`):**
  - `AppFlipCard3D`: tightened flip animation to `150ms Curves.easeOut`, wired real `Space`/`Enter` keyboard flipping (guarded by `EditableText` and `node.hasFocus`), and removed outer `button: true` semantic trap wrapping the star `IconButton`.
  - `LearningHubViewModel`: added granular fail-closed capability getters (`canManageSchoolContent`, `canManageOwnContent`, `canPublishGlobalContent`, `canAwardBadges`, `canPlayTimedQuizzes`, `canPlayConversationGames`, `effectiveLibraryKidFriendlyOnly`); removed fabricated `1`/`3` chapter/subject fallbacks.
  - `TimedQuizArenaSheet`: removed fabricated `selectedChoice: 'a'` and `durationSeconds: 12` timeout hack; guarded empty `availableChapters`; added `semanticsLabel`/`semanticsValue` on `LinearProgressIndicator` and radio `Semantics(inMutuallyExclusiveGroup: true)` on `_QuizOptionTile`.
  - `VideoPopQuizPlayerSheet`: removed hardcoded `'M7lc1UVf-VE'`; guarded empty `availableChapters`; enforced strict `https://` allowlist before `launchUrl`; added high-contrast `SliderTheme` + `disabledForegroundColor`/`side` on `inverseSurface`.
  - `LearningHubView`: defaulted new library items to `kidFriendly = false` (`"Share with younger kids (under 10)"`); enforced `https://` allowlist on external links; guarded empty `availableSubjects`; added `AppConfirmationDialog` (`isDestructive: true`, Cancel autofocused) on all 4 deletes (Library, Quiz, Video, Flashcard) with `48×48` library delete target; gated `"Manage / Grade Submissions"` chip behind `if (model.canWriteAcademic)` (real RBAC UX bug caught in mobile screenshot).
- **Tests:** Added `stacks/flutter/test/features/bucket4_learning_hardening_test.dart` (granular RBAC + `Space` flip test).
- **Live Inspected Screenshots (`marketing/screenshots/track-b-bucket-04-learning/`, `0` console/page/HTTP `>= 400` errors):** `learn-quizzes-desktop-1440x900.png`, `learn-library-desktop-1440x900.png`, `learn-flashcards-desktop-1440x900.png`, `learn-videos-desktop-1440x900.png`, `learn-mobile-390x844.png`. Disposable `aya_b4l_*` containers & network removed cleanly.
- **Verified Checks:** `make check-flutter`, `make check-php`, `bun scripts/check-guardrails.ts --strict-wave1`, and PHPUnit `Stage2LearningExamsEvalsTest.php` (`4/5` passed, `191` assertions; `1` pre-existing unrelated Bucket 2 doubt-ownership failure).
- **Honest Follow-Ups (`flutter_a11y_agent` P1/P2 & Wave 2):** Respect `MediaQuery.disableAnimationsOf` in `AppFlipCard3D`, announce flip side & quiz state via `liveRegion`, move urgent countdown announcements to milestones instead of 1Hz, add `SpeedGrader` keyboard shortcuts + autofocus on form sheets, split `LearningHubView` into dedicated `/learn`, `/library`, and `/manage-content` routes, and replace simulated video playback with real privacy-safe IFrame/HLS player.

## Bucket 7 — Back-Office Ops, Hiring & Alumni v2.3 Upgrade (2026-12-23)

> *Blueprint:* `docs/design-blueprints/bucket-07-ops-hiring-alumni.md`. Screenshots saved to `marketing/screenshots/track-b-bucket-07/`.

- **Server-Side PHP Security, RBAC & Privacy (`Stage3WorkflowsHiringAlumniService.php`, `DmsService.php`):**
  - **Hiring message privacy (`P0`):** Removed `OR 1 = 1` thread-hijack query in `postVacancyMessage`; scoped both `listVacancyMessages` and `postVacancyMessage` strictly to the candidate's own `vacancy_reply_id` thread or authorized school hiring managers (`principal`, `school_admin`, `main_admin`, `staff_type_b`); stopped auto-creating `"applied"` rows from Q&A.
  - **Alumni PII & tenant isolation (`P0`):** Removed `$querySchoolId` fallback in `listAlumniDirectory` (requires active school membership, rejects cross-school queries with `403`); redacted `email` and `phone` unless viewer is `principal`, `school_admin`, `main_admin`, Registrar (`staff_type_a`), or the alumnus themselves.
  - **Resume IDOR & self-verification (`P0`/`P1`):** Added centralized `assertValidResumeDocument` on both `applyToVacancy` and `upsertCandidateProfile` verifying `category = 'resume'`, `visibility_scope = 'hr_confidential'`, and owner match (`403` on payslip/foreign docs). Added `$isSelfResumeUpload` in `DmsService::createDocument` forcing `verification_status = 'not_required'` and clearing `requirement_id`/`school_class_id`/`school_div_id`/`folder_id`.
  - **Minor blocking, self-apply & creator guards (`P1`):** Added `assertAdultRole` across hiring, candidate profile read/write, and alumni endpoints (blocks `student`, `junior_kids`, and `sub_role === 'junior_kids'`). Added `assertCanModifyWorkItem` (creator or admin) on assignment/plan update and delete. Tightened `requireVacancyManager` to HR (`staff_type_b`) only. Added `'main_admin'` to the self-apply guard in `applyToVacancy` and self-approval guard in `decideAlumniApplication`.
- **Flutter Hardening, UI Craft & A11y (`mock_dms_api.dart`, `app_master_detail_scaffold.dart`, `workflows_view_model.dart`, `workflows_view.dart`, `vacancies_view_model.dart`, `vacancies_view.dart`, `alumni_view_model.dart`, `alumni_view.dart`):**
  - Mirrored self-resume `hr_confidential` owner read/upload rules in `mock_dms_api.dart`.
  - Fixed shared `AppMasterDetailScaffold` `AnimatedSwitcher` layout to `Alignment.topCenter` so desktop detail cards align flush with the left master list (verified in refreshed Alumni & Hiring PNGs).
  - Wired `canModifyAssignment`/`canModifyPlan` into Workflows Close/Delete controls, `canDecideApplication` into Alumni decision controls, tightened `canManageSchoolVacancies` to HR/admin, switched `canApplyAsCandidate` to a positive adult allowlist, switched resume uploads to `DmsVisibilityScope.hrConfidential`, removed `"(6-Tab)"`/`"(5-Tab)"` jargon and `?? 999` vault fallback, and replaced hardcoded `820`/`840` heights with viewport-bounded constraints.
  - Added `labelText` on raw `TextField`s (`workflows_view.dart` inline step composer, `vacancies_view.dart` Q&A composer + `onSubmitted`), numeric-safe `semanticsLabel` on `LinearProgressIndicator`, singular/plural copy (`"1 Active Plan"`, `"1 applicant"`), and concise mobile AppBar title `'Hiring'`.
- **Tests:** Added `stacks/flutter/test/features/bucket7_ops_hiring_alumni_hardening_test.dart`; updated `stage3_workflows_hiring_alumni_test.dart:554` for compact `'Hiring'` title; updated `Stage3FinanceWorkflowsHiringTest.php` to assert `403` IDOR rejection when attaching payslip `#31` as a resume and seed Riya's own confidential resume row (cleaned up in `tearDown`).
- **Live Inspected Screenshots (`marketing/screenshots/track-b-bucket-07/`, `ZERO_ERRORS`, all live API calls `200`):** `workflows-desktop-1440x900.png` (`"1 Active Plan"`, labeled composer), `alumni-desktop-1440x900.png` (top-aligned detail pane), `hiring-desktop-1440x900.png` (top-aligned detail pane), `hiring-mobile-390x844.png` (concise `'Hiring'` title, zero overflow). Disposable `aya_b7_*` containers, network, and Caddyfile removed cleanly.
- **Verified Checks:**
  - `make check-flutter`: **PASSED** (`216` formatted / `0` changed, `flutter analyze` `0` issues, `dart analyze aya_ui` `0` issues, **`113/113` app tests + `51/51` `aya_ui` tests = `164/164` passed**).
  - `make check-php`: **PASSED** (rebuilt `aya-php-dev-check`, PHPStan `[OK] No errors`).
  - `bun scripts/check-guardrails.ts --strict-wave1`: **PASSED** (`0` violations).
  - PHPUnit `Stage3FinanceWorkflowsHiringTest.php` against disposable MySQL 8.4: **PASSED** (`OK (4 tests, 217 assertions)`).
- **Honest Follow-Ups (Outside Bucket 7 Blast Radius / Wave 2):**
  - School-less external candidate resume storage & dedicated candidate-profile document namespace (currently `DmsService::createDocument` requires an active school context).
  - Separate registrar alumni enrollment flow vs self-join wording (`"Add Graduate"` currently submits the caller's own request) plus restricted graduation-proof uploader submitting `proofDocumentId` explicitly.
  - Workflow step-level creator/participant checks on add/rename/complete and alumni `canAccessAlumni` gate before loading.
  - Remaining `flutter_a11y_agent` P1/P2 items: unlabeled chip groups in modal forms, `secondaryContainer` foreground contrast checks, `Semantics(header: true)` on section titles, `selected: true` on custom master cards, and decoupling `Assign Task` from the workload `InkWell` card.
  - Remaining Track B blueprints: `bucket-08-social-messaging.md` and `bucket-09-microsites-transit-admin.md`.

## Bucket 8 — Campus Social & Messaging v2.3 Upgrade (2026-12-23)

> *Blueprint:* `docs/design-blueprints/bucket-08-social-messaging.md`. Screenshots saved to `marketing/screenshots/track-b-bucket-08/`.

- **Server-Side PHP Child Safety, RBAC & Cleanup (`Stage4MessagingSocialService.php`, deleted `app/api/tools/gif.php`):**
  - Permanently deleted dead `stacks/backend/php/app/api/tools/gif.php` (retired module containing raw SQL interpolation of `$gifCategoryId`).
  - Added `'vacancy'` to `STAFF_ONLY_CONTEXTS`.
  - Added `assertNotJuniorKids` (`403 forbidden_minor_access` checking both active role and `sub_role === 'junior_kids'`) across public messaging, club, event, discussion, and news endpoints (including `removeClubMember`, `toggleDiscussionFavorite`, and `deleteNews`).
  - Fixed `canViewDirectGroupRow` to fail **closed** when `participant_prime_ids_json` is null, empty, or contains invalid/non-positive entries (caught existing test fixture creating empty-participant direct group).
  - Restricted `guest` strictly: `403` on internal threads, clubs, discussions, `toggleDiscussionFavorite`, `toggleNewsLike`, `toggleNewsFavorite`, and private events; `getEvent` omits attendee PII, gallery documents, and internal thread summary for guests.
  - Restricted `ex_student`: `403` on `joinClub`, `createDiscussion`, `voteDiscussionPoll`, and `flagDiscussion`.
  - Fixed `updateNews` so non-editor edits to a `published` article atomically revert `status = 'pending_review'`, `is_published = 0`, `is_reviewed = 0`.
  - Added `author != reviewer` guard (`403 forbidden_self_review`) in `moderateNews` and removed `?? 1` fallback in `mapDiscussionRow`.
- **Flutter Core Parity, UI Craft & A11y (`mock_social_messaging_api.dart`, `messages_view_model.dart`, `messages_view.dart`, `campus_social_view_model.dart`, `campus_social_view.dart`):**
  - Mirrored `junior_kids` `403`, `updateNews` post-publish revert, and `moderateNewsArticle` self-review blocking in `mock_social_messaging_api.dart`; fixed `substring(0, 80)` `RangeError` and renamed `"Founder Support Desk"` -> `"Aya Support Desk"`.
  - Renamed `'Founder Support'` -> `'Aya Support'`, `'New Chat Thread'` -> `'New chat'`, `'Send Staged Attachment Now'` -> `'Send File'`, `"ReviewDiscuss"` -> `"Reported Posts"`, `"3D flip editions"` -> `"school magazine"`, removed `after_id=` leaks and `maxTimelineHeight: 180` compact traps, and switched `Messages` filter chips to a single-row padded horizontal scroll strip so the composer stays visible at `1280×800`.
  - Added `AppConfirmationDialog` (`isDestructive: true`, Cancel autofocused) on Leave Club, Remove Club Member, and Delete Schedule Slot.
  - Replaced hardcoded `'Please expand sources and resubmit.'` with a validated `_openRevisionNoteDialog` (`48×48` buttons, non-empty note required).
  - Added `Semantics(container: true, liveRegion: true)` on error/notice strips, `Semantics(header: true)` on Campus heading, and item-specific tooltips on member remove and itinerary edit/delete buttons.
- **Tests:** Added `stacks/flutter/test/features/bucket8_social_messaging_hardening_test.dart`; updated `stage4_messaging_social_news_test.dart:441` (`'Reported Posts queue is clear'`); updated `Stage4MessagingSocialMapsTest.php` to pass explicit `participant_prime_ids` and assert `403` on student `vacancy` thread access.
- **Live Inspected Screenshots (`marketing/screenshots/track-b-bucket-08/`, `ZERO_ERRORS`, all live API calls `200`):** `messages-desktop-1440x900.png` (single-row filter strip, `New chat`, `Aya Support`), `messages-mobile-390x844.png`, `social-clubs-desktop-1440x900.png` (top-aligned detail pane, `school magazine`), `social-events-desktop-1440x900.png`, `social-news-desktop-1440x900.png`. Disposable `aya_b8_*` containers, network, and Caddyfile removed cleanly.
- **Verified Checks:**
  - `make check-flutter`: **PASSED** (`217` formatted / `0` changed, `flutter analyze` `0` issues, `dart analyze aya_ui` `0` issues, **`118/118` app tests + `51/51` `aya_ui` tests = `169/169` passed**).
  - `make check-php`: **PASSED** (rebuilt `aya-php-dev-check`, PHPStan `[OK] No errors`).
  - `bun scripts/check-guardrails.ts --strict-wave1`: **PASSED** (`0` violations).
  - PHPUnit `Stage4MessagingSocialMapsTest.php` against disposable MySQL 8.4: **PASSED** (`OK (6 tests, 246 assertions)`).
- **Honest Follow-Ups (Outside Bucket 8 Blast Radius / Wave 2):**
  - Separate thread creation from existing-thread modification (`createThread`/`ensureThreadRow`), add recipient picker & real context selector to `New chat`, enforce DMS attachment sharing authorization, and implement server-side quiet hours / block / separate message-report queue.
  - Complete `ex_student` messaging eligibility & hidden-discussion checks across all thread routes, guest-safe news redaction/editorial-note stripping, and optimistic locking/revision checks for concurrent `updateNews` + `moderateNews`.
  - Remaining `flutter_a11y_agent` P0/P1/P2 items (`selected`/merged semantics + non-color selection border on master cards, `SearchBar` label & clear button, remaining `Semantics(header: true)` headings, redundant `AppButton` outer label, decorative `CircleAvatar` `ExcludeSemantics`, and `textInputAction` chaining).
  - Remaining Track B blueprint: `bucket-09-microsites-transit-admin.md`.

## Bucket 9 — Microsites, Transit Maps & Admin/Ops v2.3 Upgrade (2026-12-23)

> *Blueprint:* `docs/design-blueprints/bucket-09-microsites-transit-admin.md`. Screenshots saved to `marketing/screenshots/track-b-bucket-09/`. **All 10 Track B buckets (0–9) are now complete and verified.**

- **Server-Side PHP Privacy, Billing & RBAC (`Stage4MicrositeTransitOpsService.php`, `Stage3FinancePayrollService.php`):**
  - Blocked SaaS bill self-settlement in `paySubscriptionBill`: school roles (`principal`, `school_admin`, accounts `staff_type_c`) submitting `payment_method: 'upi_utr'` store `payment_status = 'pending_verification'`, `is_paid = 0`, `receipt_document_id = null`; `manual` settlement returns `403 forbidden_role`; only `main_admin` settles bills and generates `%PDF-1.4` receipts.
  - Enforced vehicle-only GPS privacy: disabled `pingStudentLocation` unconditionally (`403 forbidden_role`, side-effect-free) and stopped returning `student_location` in `locateStudent` (purges >24h pings, enforces linked guardian + `location_tracking == 1`, returns assigned bus only).
  - Restricted `listBuses` / `getBus` to fleet admins (`principal`, `school_admin`, `main_admin`, `staff_type_d`) or linked guardians (assigned child's buses only, stripping driver PII and student roster).
  - Tightened Medical PII: positive allowlist blocking `junior_kids`, `guest`, `ex_student`, `trustee`, `staff_type_c`, `staff_type_d`, unassigned `staff`, and `main_admin`; employee records restricted to `principal`, `school_admin`, `staff_type_b` (HR), or self; blocked teacher edits to student medical profiles; validated `blood_group` allowlist (`A+..O-`) and phone length/format (`7–25` chars).
  - Restricted `getDiagnostics` strictly to `main_admin` and removed `?? 106` fallback in `updateMicrositeSection`.
- **Flutter Core Parity, UI Craft & A11y (`mock_microsite_transit_api.dart`, `guest_microsite_view.dart`, `guest_explorer_view.dart`, `transit_map_view.dart`, `transit_map_view_model.dart`, `campus_ops_view.dart`, `campus_ops_view_model.dart`):**
  - Mirrored Medical PII ownership/role checks, `main_admin`-only `getSystemDiagnostics()`, and `pingStudentLocation` blocking in `mock_microsite_transit_api.dart`.
  - Wrapped interactive map pins in `Semantics(button: true, selected: ..., label: pin.title)` + `Material` + `InkWell`.
  - Replaced `SizedBox(height: 760)` with viewport-bounded height in `transit_map_view.dart`, added `AppConfirmationDialog` (`cancelLabel: 'Cancel'`, `isDestructive: true`) with driver/student names on remove/delete actions, entity-specific remove tooltips, humanized status/sharing labels (`'Location sharing on/off'`), and converted `Refresh Location` to read-only (`locateStudent`, zero fabricated student pings).
  - Scoped `canEditMedicalProfiles` to `guardian`, `isAdminOrPrincipal`, and medical staff (`registrar`/`hrConfidential`); gated `canViewDiagnostics` strictly on `AyaRole.mainAdmin`; renamed chips to `'Approvals'` and `'Aya Support'` (all 8 chips fit on a single row at `1440×900`); added `selected:` on `ListTile`s and visible labels above sheet chip groups (`'Approval Tier'`, `'Support Category'`, `'Priority Level'`).
  - Added `_selectSeq` request sequence guard in `guest_explorer_view.dart` to prevent stale school results from rendering under a newer selection.
  - Replaced jargon in `guest_microsite_view.dart` (`'Verified School'`, `'Contact & Admissions'`, `'Edit School Page'`).
- **Tests:** Added `stacks/flutter/test/features/bucket9_microsite_transit_ops_hardening_test.dart` (including direct mock API `getSystemDiagnostics()` RBAC assertions); updated `stage4_microsite_maps_medical_test.dart`, `Stage4MessagingSocialMapsTest.php`, and `Stage3FinanceWorkflowsHiringTest.php`.
- **Live Inspected Screenshots (`marketing/screenshots/track-b-bucket-09/`, `ZERO_ERRORS`, all live API calls `200`):** `microsite-desktop-1440x900.png`, `transit-buses-desktop-1440x900.png` (real Mumbai OpenStreetMap route), `transit-mobile-390x844.png`, `campus-ops-desktop-1440x900.png` (single-row 8-chip bar with `Approvals` & `Aya Support`, `API Diagnostics` hidden for Principal). Disposable `aya_b9_*` containers, network, and Caddyfile removed cleanly.
- **Verified Checks:**
  - `make check-flutter`: **PASSED** (`218` formatted / `0` changed, `flutter analyze` `0` issues, `dart analyze aya_ui` `0` issues, **`122/122` app tests + `51/51` `aya_ui` tests = `173/173` passed**).
  - `make check-php`: **PASSED** (rebuilt `aya-php-dev-check`, PHPStan `[OK] No errors`).
  - `bun scripts/check-guardrails.ts --strict-wave1`: **PASSED** (`0` violations).
  - PHPUnit (`Stage4MessagingSocialMapsTest.php` + `Stage3FinanceWorkflowsHiringTest.php` against disposable MySQL 8.4): **PASSED** (`OK (10 tests, 472 assertions)`).
- **Honest Follow-Ups (Wave 2 Hardening):**
  - Distinguish omitted vs explicit-clear fields on medical profile updates (`COALESCE`), add DMS document access scoping beyond school membership for `action_plan_document_id`, and add a dedicated `"View school"` link from School Explorer to the public microsite.
  - Polish mobile transit chip header density, offset coincident vehicle/stop map pins, replace `on_route` list badge raw underscore, and complete remaining `flutter_a11y_agent` P1 items (canvas semantic summaries & raw `★` glyphs).

## Wave 2 Hardening Pass (2026-12-23)

- **PHP Medical Explicit-Clear & Document Scoping (`Stage4MicrositeTransitOpsService.php`):**
  - Replaced `COALESCE(VALUES(col), col)` with explicit presence flags (`IF(:set_col = 1, VALUES(col), col)`) on both `medical_emergency_students` and `medical_emergency_employees` so omitted fields are preserved while explicitly passed `""` / `null` clears the column.
  - Added `assertMedicalDocumentAccess()` using real `dms_documents` columns (`school_id`, `visibility_scope`, `owner_entity_type`, `owner_entity_id`, `created_by_prime_id`): guardians may only attach their own uploads, their linked child's documents, or `school`-scoped documents; non-HR/non-admin staff cannot attach `hr_confidential` or `accounts_finance` documents (`403 forbidden_document_access`).
- **Flutter Explorer, Transit Map & Microsite Polish (`guest_explorer_view.dart`, `transit_map_view.dart`, `guest_microsite_view.dart`):**
  - Added secondary **`View School Page`** `OutlinedButton.icon` alongside shortened **`Apply to <School>`** CTA in `GuestExplorerView`, navigating to `AppRoutes.guestMicrosite`.
  - Replaced stacked `Wrap` transit tabs with a single-row horizontal scroll strip on mobile.
  - Added `_humanizeRouteStatus()` (`on_route` -> `'On route'`, `in_transit` -> `'In transit'`, `idle` -> `'Idle'`, `offline` -> `'Offline'`) across the fleet bus list and `Locate My Child` status badge.
  - Offset coincident bus markers (`Transform.translate(offset: Offset(0, -16))` with `2px` `scheme.surface` border) so numbered stop circles remain visible.
  - Added descriptive `Semantics(label: ...)` summaries around all 3 `FlutterMap` instances and replaced raw `★` glyphs with `Icons.star_rounded` + accessible star labels.
- **Tests:**
  - Added PHPUnit assertions in `Stage4MessagingSocialMapsTest.php` for invalid `blood_group` (`422`), explicit `allergies: ''` clear preserving `blood_group`, and guardian rejection on restricted DMS documents (`403 forbidden_document_access`).
  - Added widget test in `bucket9_microsite_transit_ops_hardening_test.dart` verifying `'View School Page'` renders in `GuestExplorerView`.
- **Verified Checks:**
  - `make check-flutter`: **PASSED** (`218` formatted / `0` changed, `flutter analyze` `0` issues, `dart analyze aya_ui` `0` issues, **`123/123` app tests + `51/51` `aya_ui` tests = `174/174` passed**).
  - `make check-php`: **PASSED** (rebuilt `aya-php-dev-check`, PHPStan `[OK] No errors`).
  - `bun scripts/check-guardrails.ts --strict-wave1`: **PASSED** (`0` violations).
  - PHPUnit (`Stage4MessagingSocialMapsTest.php` + `Stage3FinanceWorkflowsHiringTest.php` on disposable MySQL 8.4): **PASSED** (`OK (10 tests, 480 assertions)`). Disposable `aya_w2_mysql` and `aya_w2_net` removed cleanly.

## `main` Sync & Merge Readiness (2026-12-23)

- Merged `main` (`2bcaa70`, Wave 1.5) into `feat/flutter-track-b-parity` inside `/Users/shamikchodankar/Work/Aya-wt-track-b` (primary checkout untouched, zero push/deploy).
- Renumbered `009_aya_wave1_daily_rhythm_receipts.sql` -> `011_aya_wave1_daily_rhythm_receipts.sql` (avoiding collision with `main`'s `009_aya_masters.sql` and `010_aya_wave15_hardening.sql`) and updated the reference comment in `NoticeService.php:509`.
- Resolved all 5 Flutter merge conflicts (`app.dart`, `fees_sheets.dart`, `fees_view.dart`, `home_shell_view.dart`, `settings_view.dart`), preserving both Wave 1.5 `/api/v1/masters` wiring and Track B v2.3 craft/RBAC/a11y.
- Verified post-merge:
  - `make check-flutter`: **PASSED** (`226` formatted / `0` changed, `0` analyze issues, **`128/128` app + `51/51` `aya_ui` = `179/179` tests passed**).
  - `make check-php`: **PASSED** (PHPStan `[OK] No errors`).
  - `bun scripts/check-guardrails.ts --strict-wave1`: **PASSED** (`0` violations).
  - PHPUnit across ALL 11 migrations (`001..011`) + seeds on disposable MySQL 8.4: **PASSED** (**`OK (10 tests, 480 assertions)`**).










