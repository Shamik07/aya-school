# Aya Design System (`DESIGN.md`)

> **Status:** v2.3 — Dual-Physics Motion, Micro-Interactions & Role-Accent/Status Wall (Approved across Buckets 0–9)
> **Scope:** Unified `stacks/flutter/` codebase (`aya.shamik.app/app/` Web, Android Play Store APK, iOS, Desktop) backed by `packages/aya_ui/`.
> **Precedence:** Project guardrails in `AGENTS.md` override design advice. For visual and interaction rules, this file is the single source of truth across all 10 feature buckets (`docs/design-blueprints/`).

---

## 1. Product Design North Star: Just-in-Time (JIT) Simplicity

Legacy Android (`stacks/mobile/android-native/`) overwhelmed parents, students, teachers, and clerks with 276 Activities, 206 Fragments, 20–27 item drawers, and stacked full-width banners. Aya replaces data overload with **Just-in-Time (JIT) design**:

> **Show only what the user needs right now or can act on right now. Disclose everything else on demand.**

### Hard Simplicity & Proportion Laws (Enforced Across Buckets 0–9)

| Rule | Budget | Rationale |
|---|---|---|
| **One screen, one objective, one intent** | `1` primary headline + `1` primary filled CTA per screen/view | Users decide immediately without scanning competing buttons. |
| **3-Tier Progressive Disclosure** | **Tier 1 (Now Surface)** -> **Tier 2 (Contextual Sheet / Inspector)** -> **Tier 3 (Full Detail)** | Keeps daily lists calm while preserving 100% legacy power for those who drill in. |
| **Desktop KPI Strip (`>= 1200px`)** | Max `84px` height (`AyaBreakpoints.desktopKpiStripMaxHeight`) | Single horizontal row of compact tiles (`AyaCompactKpiTile`: icon well + short label + `Inter` tabular metric + inline delta/status pill). |
| **Mobile Scannable Rows (`< 600px`)** | `56px` min / `64px` target height, `40px` avatars or rounded-12 icon wells, max `3` data slots | Tight WhatsApp-grade rhythm (title, 1 combined subtitle, trailing badge or timestamp) without wall-of-text bloat. |
| **Typography Scale Cap** | Signature `5`-step scale (`28px / 20px / 15px / 13.5–14px / 12–11px`) | Strong visual hierarchy; stops competing headings and badges. |
| **Spacing Grid** | `8px` base unit (`4px` micro-gaps only inside badges/pills) | Crisp rhythm across mobile, web, and desktop. |
| **Young Kids OS Default** | Bright sunlit Light mode (`#FFFBF5` cream canvas) + offline custom vector artwork | Cheerful storybook tiles (`AyaKidsPalette`) regardless of global dark `ThemeMode`; zero `FittedBox(fit: BoxFit.fill)`. |
| **Plain Everyday Language** | Zero ERP jargon, zero ALL-CAPS banners, zero raw keys (`usingAyaSince_1`), zero trailing hyphens (`Exams today -`) | Parents say *Parent*, *Homework*, *Exams*, *Alerts* — never *Guardian Portal*, *E & R*, or *T & A*. |
| **No Silent Empty/Error Lies** | Every async view must distinguish **Loading (Skeleton)**, **Empty (purpose + 1 CTA)**, **Forbidden (`403`)**, **Offline**, and **Error (Retry)** | Never catch exceptions and display `"No items found"` or leave a blank white card. |
| **Zero Decorative Overload** | Hand-crafted neutral surfaces with `1px` hairlines (`#E5E7EB` / `#262C36`) and ambient `0 1px 2px` shadow on Light only | Content stays calm, fast to scan on low-cost phones, and free of `ColorScheme.fromSeed` surface mud. |

### Anti-Boilerplate Bans (Non-Negotiable)

1. `debugShowCheckedModeBanner: false` on **all** `MaterialApp` instances (config error, hydrating, ready).
2. **Zero** ellipsized `72px` Web `NavigationRail` labels (`...` or clipped text forbidden; `<= 8` char crisp 1-word labels).
3. **Zero** wrapping 2-line Mobile bottom `NavigationBar` tabs (`maxLines: 1`, `softWrap: false`, `NavigationDestinationLabelBehavior.alwaysShow`).
4. **Zero** duplicate sidebar section headers (every `RoleNavConfig` group name is distinct and non-redundant).
5. **Zero** role leakage (`Teacher` never sees `Pending Fees` or `School Setup`; non-Accounts `Staff` never sees `Fees & Cash Flow`; non-Admin never sees `"Settings & Billing"` or SaaS/CRM sections).
6. **Strict Wall Between Role Accent & Status Ramp:** Never use a Role Accent (e.g., Student Teal) for `Pending` or `Done` status badges. All 11 roles share one fixed Status Ramp: `Neutral / Done` (`#F1F5F9` / `#475569`), `Warning / Pending` (Amber `#FEF3C7` / `#92400E`), `Positive / Live` (Green `#DCFCE7` / `#166534`), and `Error / Urgent` (Crimson `#FEE2E2` / `#991B1B`).
7. **Dual-Physics Surface System ("Paper & Ink" vs "Storybook Toybox"):**
   - **Adult ("Paper & Ink"):** Avoid box-of-boxes border overload. Merge KPI strips into one unified horizontal metric bar with vertical hairlines; elevate only focal cards (`Action Queue`, `Aya Daily Pulse`); use `Right-Hand Peek Inspector` on Desktop (`>= 1200px`) for in-place triage without losing list context; hide permanent `1–5` numeric shortcut badges on the sidebar so nav links never mimic unread counts.
   - **Young Kids ("Storybook Toybox"):** Use warm sunlit paper (`#FFFDF9`) behind gouache illustrations with a pastel bottom footer band and chunky `4px` tactile 3D bottom lip (`border-b-4` press physics) so artwork shows zero halo seams on cool pastel hues. Keep all 4 `Today at School` stops unclipped on `390px` mobile with an active **"Now!"** highlight.

---

## 2. WhatsApp + Instagram Mental Model Library (Adapted for Aya)

Aya's audience uses **WhatsApp** and **Instagram** daily. We borrow their **interaction grammar** (zero learning curve, thumb-first clarity, immediate status feedback) wrapped inside Aya's crisp neutral surfaces and semantic role accents — not a literal green/pink clone.

| Aya Reusable Pattern | Familiar Reference | Where It Applies | Hard UX Rules |
|---|---|---|---|
| **1. "Right Now" Highlight Tray** | Instagram Stories row | Top of role home (`<600px` & compact Web) | Horizontal `40px`-high pills showing live, time-sensitive states (`Live Math`, `Check-in OK`, `2 Due`, `Holiday in 3d`). Max `8` items; hide tray when `0` live items. Tap opens Tier 2 sheet. Replaces stacked blue full-width banners. |
| **2. Scannable Action Row (`AyaScannableRow`)** | WhatsApp chat list | Notices, Homework, Requests, Approvals, Alerts, Contacts | Pure `40px` leading visual (avatar/tinted icon well, no extra text) + **`3` data slots max**: (1) short title, (2) 1 combined meta/status line, (3) trailing timestamp *or* status tag. `56–64px` rhythm. Unread dot is a pure state indicator. Hover shows inline actions on Web/Desktop. |
| **3. Context Switcher Sheet / Popover** | Instagram account switcher | Header School / Role / Child pill | **1 tap** from any screen opens all linked Children, Roles, and Campuses with unread dot counts. Selection closes the sheet, purges prior tenant/child cache, and resets `selectedTabIndex` to `0`. Zero logout required. |
| **4. Contextual Quick Sheet (`AppAdaptiveSheet`)** | WhatsApp bottom sheet / attachment tray | Quick create, quick approve, row preview, demo picker, filters | Bottom sheet on `<720px` (drag handle; content-fit or `60%`/`92%` snap detents); centered `1px`-bordered dialog or side inspector on `>=720px`. Consistent header + `1` primary CTA + `1` secondary text action. |
| **5. Clean Card-First Profile & Grid** | Instagram profile | Self Profile, User Profile, Public School Microsite, Kids Hub | Solid `surfaceContainerLow` (`#FFFFFF` / `#13161B`) card for all metadata/fields (never text over wallpapers). Explicit text CTAs (`Message`, `Connect`, `Block`) instead of unlabeled floating FAB circles. |
| **6. Story / Card Swipe Rhythm** | Instagram Stories / Reels | Flashcards, Quick Quizzes, First-Run Onboarding, Kids Media | One focused prompt per viewport, clean progress dots, big tap targets, optional local read-aloud for Junior Kids. |
| **7. Tactile Visual Launcher** | Kids-safe tile board | Junior Kids OS (`MaleStudentJr`, `FemaleStudentJr`) | Bright sunlit `#FFFBF5` cream canvas, crisp offline `CustomPainter` vector illustrations (`AppKidsIllustration`, never single-letter circles like `V`/`G`/`B`), `Nunito` typography, real parent photos for Mom/Dad, zero ERP drawers, PIN/math Grown-Up Gate. |

---

## 3. 3-Platform Native UX Contract (Same Language, Zero Mobile Handicap)

Mobile, Web, and Desktop **share one token system and component library (`aya_ui`)**, but each platform uses its **own native layout grammar**. Never stretch phone cards across a 24-inch monitor, and never cram desktop tables onto a 390px phone.

### Canonical Unified Breakpoints (`AyaBreakpoints`)

| Tier | Viewport Width | Target Devices | Navigation Chrome |
|---|---|---|---|
| **Compact (Mobile)** | `< 600px` | Phones (Android / iOS) | Role-tailored `NavigationBar` (`4–5` tabs max, `More` overflow, 1-line labels). No side drawer. No top-bar `Sign out` / `Switch` sprawl. |
| **Medium (Web / Tablet)** | `600px – 1199px` | Laptops, Chromebooks, split browser windows, tablets | Compact `72px` `NavigationRail` (`<= 8` char crisp labels, zero ellipsis, never extended `< 1200px`). Pinned `All tools (⌘K)` + `Settings` footer. |
| **Expanded (Desktop)** | `>= 1200px` | Office PCs, wide monitors, Macs | Collapsible grouped `AyaDesktopSidebar` (`248px` ↔ `64px` via `Cmd/Ctrl+B`, persisted). Fluid canvas (`maxWidth: null` for split views/tables; `maxWidth: 1600px` cap for reading/KPI strips). |

> **Migration Law (Nested Panes & Sub-Breakpoints):** Inside any content pane (such as `AppMasterDetailScaffold`), always decide 2-pane splits using **parent `LayoutBuilder` `constraints.maxWidth >= 720px`** (`AyaBreakpoints.splitDetailMin = 720`, leaving `>= 380–440px` for the detail pane beside a `280–340px` master pane) — **never** `MediaQuery.sizeOf(context).width`. Below `720px` content width, use single-pane push or sheet. Sub-layout constants live strictly inside `AyaBreakpoints`: `splitDetailMin = 720`, `authSplitMin = 760`, `wideInspectorMin = 1440`, `desktopKpiStripMaxHeight = 84`, `mobileRowMinHeight = 56`, `mobileRowTargetHeight = 64`, `mobileLeadingWellSize = 40`.

### Platform-by-Platform Layout Grammar

| Surface | Mobile Compact (`<600px`) | Web Medium (`600–1199px`) | Desktop Expanded (`>=1200px`) |
|---|---|---|---|
| **Top Bar** | `56dp`: Context/School pill (left; Parents show **Child Pill** left with school switcher inside the 1-tap sheet), `🔔` Bell with unread dot (for roles without an `Alerts` tab), Avatar (right → account/settings sheet). | `56px`: Unified Context Pill (left; + persistent Guardian Child Pill when Parent), `Search / ⌘K` trigger (center-right), `🔔` Bell (right). | `56px`: Breadcrumb / View title (left), Global Search `Cmd/Ctrl+K` (center), Quick `+ New`, Child/School pill if applicable, `🔔` Bell (right). |
| **Context Switching** | Bottom sheet (`ContextSwitcherSheet`) from top pill/avatar. | Anchored `320px` popover from header Context Pill. | Anchored popover in sidebar header (`248px` expanded or icon button when `64px` collapsed) + persistent Guardian child pill in top bar. |
| **List → Detail** | Single pane; tap row → Tier 2 bottom sheet or pushed detail with back button. | **WhatsApp Web / Notion 2-pane split** when content width `>= 720px` (`280–340px` flat selectable master + fluid detail `maxWidth: 720px` reading). Single-pane push below `720px`. URL-synced. | **2- or 3-pane workstation:** On `1200–1439px`, opening a row inspector **replaces the right `35%` `Today's Pulse` column** (`Esc` restores it). True 3rd column opens only at `>= 1440px` (or when sidebar is collapsed). URL-synced. |
| **Dashboard / Overview** | Tab 0 (`Today` / `Overview`): "Right Now" story tray + 1 primary objective card + `56–64px` scannable rows. | 2-column compact KPI strip + Action Queue + Recent Updates (fluid within `600–1199px`). | **3-zone above-the-fold layout:** Thin 1-row KPI strip (`<= 84px`, `Inter` tabular numerals) + `65%` **Live Action Queue** (role-scoped chips + inline CTA) + `35%` **Today's Pulse / Alerts**. |
| **Forms & Editors** | Stepper or bottom sheet (`1` section per screen, full-width primary button). | Centered card/drawer (`maxWidth: 640px`) preserving rail context. | Side-by-side editor + live preview (e.g., Question Paper, Notice, DMS PDF) inside persistent sidebar. |
| **Tables & Bulk Work** | Card/row feed + filter chips + bottom-sheet bulk actions. | Compact rows with inline hover actions + horizontal scroll fallback if >5 columns. | Full multi-column sortable/filterable data table (`Inter` tabular numerals), sticky header, checkbox bulk bar, CSV/PDF export. |
| **Keyboard Shortcuts** | Not required (touch/swipe first). | `↑/↓` or `j/k` list nav, `Enter` open, `Esc` close/clear, `/` search, `Cmd/Ctrl+K` palette, `1–5` first 5 visible rail items. | Same unified set + `Cmd/Ctrl+B` sidebar toggle (`1–5` binds to the first 5 visible items in the active role's sidebar order). Disabled while typing in `EditableText`. |
| **URL Routing** | Deep-link capable (`AppRoutes` named routes). | **Mandatory** URL-synced tabs + selected record ID (`/app/:role/:tab/:id`, public Guest exception `/app/explore/:schoolId`). Query params (`?school=<id>&student=<id>&filter=<key>&sheet=<name>`) preserve context on reload. | Same typed URL and query-param contract as Web; every sidebar item, sheet, and inspector record is bookmarkable and shareable. |

---

## 4. Shared Design Tokens (Grounded in `packages/aya_ui/`)

### 4.1 Hand-Crafted Neutral Surfaces (Ban `ColorScheme.fromSeed` Surface Tinting)

Do **not** let `ColorScheme.fromSeed` tint neutral canvases, cards, borders, or text inks. Build `ColorScheme` with explicit Chalk & Timber neutral surface/ink tokens (`AppTheme` + `AyaSurfaceTokens`) and lock non-Kids adult chrome to **Matte Chalkboard Green (`#1F362B`)** / **Chalk Sage (`#A3C2B0`)** with **Warm Teak/Timber (`#865B39` / `#D8A575`)** `tertiary`. Reserve role colors strictly for `AppRoleAvatar` rings and `AppRoleChip` badges.

| Token | Light Mode (Chalk & Timber) | Dark Mode (Chalkboard Night) | Young Kids OS (Light-Only Sunlit) | Usage |
|---|---|---|---|---|
| **Canvas (`surface`)** | `#FAF9F6` *(Warm Plaster)* | `#141715` | `#FFFBF5` | App background behind content (`scaffoldBackgroundColor` & `colorScheme.surface`) |
| **Elevated Card (`surfaceContainerLowest`)** | `#FFFFFF` | `#1B201C` | `#FFFFFF` | Primary cards, KPI tiles, auth/profile cards |
| **Grouped Container (`surfaceContainerLow`)** | `#FFFFFF` | `#1B201C` | `#FFFDF9` | Sidebar, rail, bottom bar, master-detail panels, profile/settings cards |
| **Subtle Tonal Fill (`surfaceContainer`)** | `#F5F1EB` | `#171B18` | `#FFF5E8` | Unselected chips, input fills, skeleton base |
| **Hover / Active Fill (`surfaceContainerHigh`)** | `#EDE7DC` | `#232925` *(container `#1E2420`)* | `#FFEAD5` | Row hover, dialogs, pressed/selected rows |
| **Highest Tonal Fill (`surfaceContainerHighest`)** | `#E4DDD1` | `#252C27` | `#FDE2C8` | Pressed tiles, sliders, progress tracks |
| **Hairline Border (`outlineVariant`)** | `#E0D6C7` (`1px`) | `#2E352F` (`1px`) | `#F3E2CE` (`1.5px`) | Card borders, split-pane dividers, `1px` list dividers |
| **Strong Border (`outline`)** | `#CBBFAF` | `#334155` | `#E2C9AE` | Outlined buttons, focused controls |
| **Ambient Shadow (`AyaSurfaceTokens.cardShadows`)** | `0 1px 2px rgba(15, 23, 42, 0.04)` (`Color(0x0A0F172A)`) | `none` (`1px` `#2E352F` hairline only) | `0 2px 6px rgba(184, 74, 20, 0.06)` | Subtle elevation on Light cards only; zero heavy drop shadows |
| **Primary Ink (`onSurface`)** | `#231C15` *(Espresso)* | `#F5EFE6` *(Plaster Cream)* | `#1E293B` | Headings, row titles, KPI figures |
| **Secondary Ink (`onSurfaceVariant`)** | `#5C5248` | `#B6ADA1` | `#475569` | Subtitles, metadata, field labels |
| **Muted Ink (`AyaSurfaceTokens.mutedInk`)** | `#5B6779` | `#94A3B8` | `#5B6779` | Placeholder text, timestamps, shortcut hints |

#### Young Kids OS Tile Palette (`AyaKidsPalette`, Light-Only)

| Tile Tone (`AppKidsTilePalette`) | Card BG | Border (`1.5px`) | Illustration Well BG | Ink / Accent |
|---|---|---|---|---|
| `peach` (Videos / Mom) | `#FFF3E8` | `#FED7AA` | `#FFEDD5` | `#C2410C` |
| `mint` (Games / Dad) | `#ECFDF5` | `#A7F3D0` | `#D1FAE5` | `#047857` |
| `sky` (Books / Teachers) | `#EFF6FF` | `#BFDBFE` | `#DBEAFE` | `#1D4ED8` |
| `sun` (Apps / Badges) | `#FEF9E7` | `#FDE68A` | `#FEF3C7` | `#B45309` |
| `berry` (Friends / Photos) | `#FDF2F8` | `#FBCFE8` | `#FCE7F3` | `#BE185D` |
| `lavender` (Switch / Exit) | `#F5F3FF` | `#DDD6FE` | `#EDE9FE` | `#6D28D9` |

*(Every `ColorScheme` foreground/background pair and all 6 `AyaRoleRingGroup` ring/fill/ink pairs MUST satisfy WCAG AA `>= 4.5:1` for text and `>= 3:1` for UI components across Light and Dark modes.)*

### 4.2 Signature 5-Step Typography Scale & Offline Font Pairing

Raw `Typography.material2021()` Roboto is retired. Static SIL OFL `.ttf` fonts are bundled offline inside `stacks/flutter/packages/aya_ui/assets/fonts/` (`package: 'aya_ui'`):
- **Display & Wordmark family:** `SchibstedGrotesk` (`400`, `500`, `600`, `700`) — applied via `AppTheme.displayTextStyle(...)` (`700`/`500` wordmark with `-0.02em` navbar tracking, `-0.03em` hero tracking)
- **Heading & UI family:** `PlusJakartaSans` (`400`, `500`, `600`, `700`)
- **Dense Data & Tabular Numerals family:** `Inter` (`400`, `500`, `600`, `700`) — applied via `AppTheme.tabular(...)` and `AppTheme.dataTextStyle(...)` with `FontFeature.tabularFigures()`
- **Young Kids OS family:** `Nunito` (`400`, `600`, `700`, `800`)

| Step | M3 Roles Mapped | Size | Weight | Line Height | Letter Spacing | Family |
|---|---|---|---|---|---|---|
| **1. Display / Hero** | `displaySmall`, `headlineMedium` | `28px` | `w700` | `34px` (`1.21`) | `-0.84` (`-0.03em`) | `PlusJakartaSans` (`Nunito` for Kids) |
| **2. Page / Section Title** | `headlineSmall`, `titleLarge` | `20px` | `w700` | `28px` (`1.40`) | `-0.40` (`-0.02em`) | `PlusJakartaSans` (`Nunito` for Kids) |
| **3. Card / Row Title** | `titleMedium`, `titleSmall`, `bodyLarge` | `15px` | `w600` (`w500` `bodyLarge`) | `22px` (`1.47`) | `-0.15` (`-0.01em`) | `PlusJakartaSans` (`Nunito` for Kids) |
| **4. Body / Meta** | `bodyMedium`, `labelLarge` | `14px` (`bodyMedium`) / `13.5px` (`labelLarge`) | `w400` / `w600` (`labelLarge`) | `20px` (`1.43–1.48`) | `0.0` | `PlusJakartaSans` (or `Inter` for data tables) |
| **5. Micro / Badge / Numeric** | `bodySmall`, `labelMedium`, `labelSmall` | `12px` (`11px` `labelSmall`) | `w500` / `w600` | `16px` (`1.33`) | `+0.12` (`+0.01em`) | `Inter` (tabular figures on KPIs, dates, fees, counts) |

*Max 5 active font sizes per screen (`28`, `20`, `15`, `13.5/14`, `12/11`).*

### 4.3 6 Role Ring Groups (`AyaRoleRingGroup` — Unified Adult Chrome)

Adult app chrome no longer repaints by role (`AyaRoleThemeId.seedColor` and user `AyaUserAccentPreset` overrides are retired). Non-Kids views share Aya's unified Chalk & Timber palette (`#1F362B` light / `#A3C2B0` dark, `#1A2E25` / `#D9EBE0` dark `primaryContainer`, Warm Teak/Timber `#865B39` / `#D8A575` `tertiary`). Young Kids OS (`juniorKids`) retains its sunlit `#FFFBF5` canvas and `#B84A14` accent.

Color identifies the **person** via `AppRoleAvatar` rings and `AppRoleChip` labels across **6 WCAG AA-verified `AyaRoleRingGroup`s** covering all 11 `AyaRoleThemeId` roles:

| Group (`AyaRoleRingGroup`) | Roles Included (`AyaRoleThemeId`) | Light Ring | Dark Ring | Light Fill / Ink | Dark Fill / Ink | Style Cue |
|---|---|---|---|---|---|---|
| **Leadership** (`leadership`) | `principal`, `schoolAdmin`, `trustee`, `mainAdmin` | `#2F3E46` | `#CBD5E1` | `#E7ECEF` / `#1E292E` | `#242E34` / `#F1F5F9` | Solid `2.5px` (`2.0px` at `radius <= 14`) |
| **Educator** (`educator`) | `teacher` | `#7E22CE` | `#C084FC` | `#F3E8FF` / `#581C87` | `#331B4B` / `#E9D5FF` | Solid `2.0px` |
| **Office Staff** (`officeStaff`) | `staff` | `#0F766E` | `#2DD4BF` | `#CCFBF1` / `#115E59` | `#133A37` / `#99F6E4` | Solid `2.0px` |
| **Parent** (`parent`) | `guardian` | `#36459B` | `#818CF8` | `#E0E7FF` / `#1E1B4B` | `#1E1B4B` / `#E0E7FF` | Solid `2.0px` |
| **Student** (`student`) | `student`, `juniorKids` | `#0369A1` | `#38BDF8` | `#E0F2FE` / `#075985` | `#0E3046` / `#BAE6FD` | Solid `2.0px` |
| **Alumni & Visitors** (`alumniGuest`) | `exStudent`, `guest` | `#64748B` | `#94A3B8` | `#F1F5F9` / `#334155` | `#1E293B` / `#E2E8F0` | Dashed `1.5px` (`solid` at `radius <= 14`) |

Every avatar pairs with a plain-English sub-role chip (`Principal`, `School Admin`, `Management`, `Platform Admin`, `Teacher`, `Office Staff`, `Parent`, `Student`, `Young Kids`, `Alumni`, `Visitor`) via `AppRoleChip`. Settings replaces the old swatch picker with a calm **Who's Who (Avatar Ring Colors)** section (compact Tier-1 active-role row + expandable Tier-2 6-person preview).

### 4.4 Back-Office Staff Department Pills (`AyaStaffDepartment`)

| Department | RBAC Scope | Light BG / FG | Dark BG / FG |
|---|---|---|---|
| **Registrar** (`StaffTypeA`) | `admissions_office` | `#E0ECF8` / `#123962` | `#16324F` / `#D6E8FA` |
| **HR Confidential** (`StaffTypeB`) | `hr_confidential` | `#F3E3F5` / `#521B5B` | `#42194A` / `#F5DCF8` |
| **Accounts & Finance** (`StaffTypeC`) | `accounts_finance` | `#DDF0E6` / `#10462E` | `#123B29` / `#D2F0E0` |
| **Transport & Compliance** (`StaffTypeD`) | `operations_compliance` | `#F9E9D2` / `#5E3706` | `#4A2C07` / `#FCE7C8` |
| **Exam Cell** | `exam_confidential` | `#FBE2E0` / `#691914` | `#521612` / `#FCDCD9` |

### 4.5 Geometry, Touch Targets & Motion

- **Corner Radii:** Standard `cardRadius: 16px`, `controlRadius: 12px`, `sheetRadius: 20px`. Junior Kids `cardRadius: 20px`, `controlRadius: 16px`.
- **Minimum Touch Targets:** Standard `48px–52px` (`minTouchTargetHeight: 52`). Junior Kids `56px` (Web/Chromebook `>= 72px`). **Ban `FittedBox(fit: BoxFit.fill)` on text or interactive cards** so aspect ratios never distort and OS font scaling stays intact.
- **Numerals:** Always apply `FontFeature.tabularFigures()` via `AppTheme.tabular` / `AppTheme.dataTextStyle` (`Inter`) on KPI counters, dates, fees, attendance %, and table numbers.
- **Contrast:** Strict **WCAG AA** (`>= 4.5:1` body text, `>= 3:1` large text and UI icons) in both Light and Dark modes.
- **Motion (`AyaMotion` Dual-Physics Spec):**
  - **Adult Productivity (Paper & Ink):** `instant (0ms)`, `micro (90ms)`, `fast (150ms)`, `state (180ms)`, `context (300ms)`. Primary curve `easeOut = Cubic(0.22, 1.0, 0.36, 1.0)`, `decelerate = Cubic(0.16, 1.0, 0.3, 1.0)`. Role-lens chrome morphing is retired; `themeAnimationDuration: 300ms` remains solely for Light/Dark `ThemeMode` and Young Kids OS transitions. Right-rail contextual swaps use `200ms in / 140ms out` fade + `6px` settle. Copy confirmation morphs icon/label over `160ms`.
  - **Young Kids OS (Storybook Toybox):** Static `4px` 3D lip with GPU-only `85ms` press-down (`dy: 3.5` + `HapticFeedback.lightImpact()`) and `220ms` `Curves.easeOutBack` release, subtle desktop hover lift (`dy: -1.5`), gouache art scale (`0.94` press / `1.06` hover), one-shot `~450ms` staggered deal-in wave on mount, `340ms` damped horizontal shake on Grown-Up Gate error, and a `RepaintBoundary`-isolated `2000ms` living beacon on `Now: Art`.
  - **Mandatory Reduced-Motion Gate:** Every animation must route through `AyaMotion.durationOf(context, ...)` (`MediaQuery.maybeDisableAnimationsOf(context) == true ? Duration.zero : normal`).
  - **5 Banned High-Frequency Animations (Always 0ms Instant):**
    1. `⌘K` Command Palette open/close, filtering, and `↑`/`↓` selection.
    2. Top-level sidebar / bottom-nav / `1–5` tab switches.
    3. KPI strip numbers on load or refresh (no count-up odometers).
    4. Action Queue `j`/`k` focus and `AyaScannableRow` hover fills.
    5. Settings `ThemeMode` / accent swatch bounce effects.
  - No rotating 3D carousels (`RotatingTransformer`) or artificial splash timers.
- **Zero Overlapping FABs:** Never float a FAB over trailing list badges or status counters. Prefer inline header actions or explicit text buttons (`Approve`, `Edit`, `New Notice`).

### 4.6 Standard Async, Guard & Feedback States

Every screen inherits the 5-state contract:

1. **Loading:** Role-matched skeleton placeholders (`AppSkeletonList` with neutral tonal bars inside `1px`-bordered `surfaceContainerLow` cards) — never a blank white box or bare full-screen spinner.
2. **Empty:** Designed icon + plain-English explanation of what belongs here + `1` primary CTA (`AppEmptyState`).
3. **Offline / Unreachable:** Slim **non-blocking top banner** (`AyaOfflineBanner`: `"You're offline — showing saved info"` + `"Retry"`). Cache is strictly scoped to active `(userId, schoolId, role, studentId)` and **wiped on sign-out**. Never show `"Internet connection found"` when online.
4. **Access Denied / Error:** Explicitly separate `403 Forbidden` (`AyaSystemGuardCard(forbidden)`) from `5xx` / network failure (`AppErrorState` with `Retry` button). Never silently render an empty state on error.
5. **Auth / System Guards:**
   - `UserBlocked`: Plain reason + school contact + **Switch Account / Sign Out** escape hatches (never trap multi-role users).
   - `SystemDown` (`HTTP 503` / `X-Aya-Maintenance`): Calm maintenance card + retry ETA.
   - `UpdateCheck`: `optional` = dismissible `AyaUpdateBanner`; `mandatory` = blocking `AyaSystemGuardCard(updateRequired)` with Play Store / reload action.
   - `SessionExpired` (`HTTP 401`): Silent token refresh first; on failure, calm re-auth sheet (`AyaSystemGuardKind.sessionExpired`) preserving non-sensitive draft input.

---

## 5. Safety, RBAC & Privacy Guardrails

1. **Fail-Closed Role Resolution (Non-Negotiable):** All **27 legacy `USER_SUB_ACCOUNT_TYPE` strings** map explicitly via one exhaustive table: `MaleStudentJr`, `FemaleStudentJr`, `Student`, `MaleStudent`, `FemaleStudent`, `MaleStudentSr`, `FemaleStudentSr`, `Teacher`, `TeacherTypeA`, `TeacherTypeB`, `Guardian`, `GuardianTypeA`, `GuardianTypeB`, `GuardianTypeC`, `Staff`, `StaffTypeA`, `StaffTypeB`, `StaffTypeC`, `StaffTypeD`, `Principal`, `SchoolAdmin`, `Trustee`, `ExStudent`, `ExStudentMale`, `ExStudentFemale`, `Guest`, `Main`. Unknown, empty, or null roles **never** default to `teacher` or `schoolAdmin` — `tryFromRoleKey` returns `null` (routing to a safe **Unrecognized Role / Sign Out** state) and `fromRoleKey` defaults to `guest`.
2. **Zero Cross-Tenant Fallback IDs:** Ban `?? 1` tenant/school ID defaults everywhere in client code. Missing `schoolId` aborts with a clear prompt or error state.
3. **Under-18 Child Safety (Hard Boundary):**
   - **Zero** consumer Gemini API calls on under-18 child flows.
   - **Zero** camera biometrics on children.
   - **Zero** auto-started background GPS tracking on login (location permission is opt-in strictly inside Bus/Check-in features).
   - **Parental Gate** (4-digit parent PIN, device biometric, or grown-up hold-and-math challenge) required before `Switch`, `Exit`, or any non-guardian external handoff (`tel:`, `wa.me`, browser) inside **Junior Kids OS**. Pre-verified `Mom`/`Dad` guardian calls (`guardianOnePhoneNumber`/`guardianTwoPhoneNumber`) use a calm **1-tap confirmation sheet** (`"Call Mom?"`) handling `0`, `1`, or `2` verified numbers cleanly.
   - **Minor Privacy:** Hide email, phone, `Add Contact`, and `Start Chat` controls on minor student profiles unless school/guardian policy explicitly enables them. Keep Kids `Friends` tile gated on `chatActive > 0`.
4. **Honest Demo / Unavailable Actions:** Never show fake success snackbars (e.g., `"invitation sent"`) or dead-end `"Sign in with Google"` dialogs. Hide or clearly badge disabled features (`Coming soon for your school`).

---

## 6. Blueprint Governance Checklist (For Buckets 1–9)

Every bucket blueprint (`docs/design-blueprints/bucket-01-*.md` .. `bucket-09-*.md`) must pass these checks before approval:

- [ ] **100% Atlas Mapping:** Every Activity, Fragment, and `createEditView/` form in its Atlas docs is accounted for (`Merged` / `Sheet` / `Detail` / `Fixed` / `Retired`).
- [ ] **JIT Budget Passed:** Mobile primary view <= `3` data points/row, `1` primary CTA, `<= 5` font sizes.
- [ ] **All 3 Platforms Designed:** Distinct native layouts for Compact (`<600px`), Medium (`600–1199px`), and Expanded (`>=1200px`) using `AyaBreakpoints`.
- [ ] **Zero Mobile Handicap on Web/Desktop:** Persistent rail/sidebar, URL-sync, hover/keyboard actions, no stretched phone cards.
- [ ] **Plain-English Copy Audit:** Zero ERP jargon, raw keys, or ambiguous single-letter badges.
- [ ] **Role & Sub-Tier RBAC Matrix:** Covers all 11 roles + `StaffTypeA-D` departments + fail-closed defaults.
- [ ] **Child Safety & 5-State Guard Check:** All under-18 rules and Loading/Empty/Offline/403/Error states defined.
- [ ] **Concrete Flutter Delta:** Lists exact existing files to update/reuse in `stacks/flutter/`.
