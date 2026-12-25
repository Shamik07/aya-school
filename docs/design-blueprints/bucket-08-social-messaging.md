# Bucket 8 Blueprint — Campus Social & Messaging (Clubs, Events, Polls, Campus News, Chat, Admissions Enquiries & Help)

> **Design System:** [DESIGN.md](../../DESIGN.md) (v1.1, Approved)
> **Atlas Sources:** `25-social-clubs-and-events.md` (11 Activities, 11 Fragments, 16 PNGs) + `26-discuss-and-campus-news.md` (14 Activities, 5 Fragments, 16 PNGs) + `27-chat-contacts-and-support.md` (12 Activities, 5 Fragments, 13 PNGs) — total `45` PNGs.
> **Status:** Draft v1.1 — Round 2 Verified (Ready for Approval)
> **Coverage Check:** `37 / 37` Activities + `21 / 21` Fragments = `58 / 58` classes (`100%`).

---

## 1. JIT Screen Consolidation Map (`37 Activities + 21 Fragments` -> `3 URL-Synced Views`)

Legacy Android scattered campus community and messaging across 58 classes, 4 deterministic crashes (`EventItinerariesSubItem:194`, `CreateEditViewEventImageActivity:1193`, `NewsCampusBuzzViewFragment` `ClassCastException`, `EnquiryChatActivity:402/2045`), 10-tab `ReviewDiscuss`, 8-tab `EnquiriesActivity`, 6-FAB chat settings, 6-FAB `NewsReadActivity`, checkbox polls, raw `after_id=`/`chatLastSeen_1` leaks, and personal founder naming (`ClientShamik*`). Aya consolidates them into **3 URL-synced workspace routes** inside the persistent rail/sidebar (`>=600px`): **Messages & Contacts** (`/app/:role/messages`), **Campus Community** (`/app/:role/community`), and **Help & Support** (`/app/:role/help`).

*Plain UI language rule:* Never expose internal ERP, DMS, or founder terms in visible UI labels. Use **`Messages`** (`School Groups` / `Direct Messages` deduped — never `FIXED CHATS`/`YOUR CHATS`; **`New Message`** / **`Send File`** instead of `New Chat Thread` / `Send Staged Attachment Now`), **`Campus`** (`News` | `Events` | `Clubs` | `Polls & Q&A`), **`Reported Posts`** / **`Reported (12)`** / **`Most reported`** (not `ReviewDiscuss` / `Mod(12)` / `flagCount`), **`Text & photo blocks`** (not `MD/Image`), **`Send reminder`** (not `Broadcast Rem.`), **`Guest list · Download`** (not `Sortable Table + CSV`), **`Start admission`** (not `Convert->Admit`), **`Photos`** (not `DMS photo gallery` / `DMS Document #`), **`Ask Admissions`** (not `"Support request"` copied into Enquiries), **`Aya Support`** (`Urgent` / `Billing` / `General` — not `ClientShamik` / `Founder Support` / `SLA`), **`Help Center`** (`Quick guides`), **`My clubs` / `Explore`**, **`Save` / `Saved`**, warm event copy (`"Annual Day · Sat, Dec 21, 9 AM"`, `"Happening now: Science Fair"`, `"I'm going"` / `"Going ✓"`, `"Schedule"`), warm poll copy (`"Tap to vote"`, `"42 votes · Ends Fri"`, `"12 replies"`, `"Teacher's answer"`), and replace raw `after_id=`, `Prime ID`, and `Linked Entity ID` inputs with searchable name pickers.

### 1.1 `25-social-clubs-and-events.md` (11 Activities + 11 Fragments = 22)

| # | Legacy Class | Type | New Destination | Disposition | Key Fix / Modernization |
|---:|---|---|---|---|---|
| 1 | `SocialActivity` | Activity | `Campus` + `Messages` | **Redesigned** | Splits 6 mixed tabs into dedicated WhatsApp (`Messages`) and Instagram (`Campus`) hubs. |
| 2 | `ClubsFragment` | Fragment | `Campus` -> `Clubs` | **Fixed & Merged** | Fixes `"Member / s"` wrap overlapping FAB; shows `28 members` pill + `My clubs / Explore`. |
| 3 | `ClubActivity` | Activity | `Club Hub` (`/app/:role/community/clubs/:id`) | **Redesigned** | Trims 6 tabs to `Overview & Photos | Events | Chat | Members` (with Faculty Mentor badge). |
| 4 | `ClubAboutFragment` | Fragment | `Club` -> `Overview & Photos` | **Merged** | Clean description + `Join club` / confirmed `Leave club`. |
| 5 | `ClubImagesFragment` | Fragment | `Club` -> `Overview & Photos` | **Merged** | Real photo thumbnails & lightbox (not `"DMS Document #"` rows). |
| 6 | `ClubMembersFragment` | Fragment | `Club` -> `Members` | **Merged** | Searchable name picker to add (no raw `Member Prime ID`); confirm on remove. |
| 7 | `ClubEventsFragment` | Fragment | `Club` -> `Events` | **Merged** | Scoped events list inside Club hub. |
| 8 | `ClubChatFragment` | Fragment | `Club` -> `Chat` | **Merged** | Single embedded moderated chat (removes duplicate Activity split). |
| 9 | `CreateEditViewClubActivity` | Activity | `Club Composer` sheet | **Merged** | Single `Save Club` CTA + confirm delete (zero stacked FABs). |
| 10 | `CreateEditViewClubImageActivity` | Activity | Inline photo upload | **Merged** | Multi-photo upload sheet directly inside `Photos`. |
| 11 | `ClubChatActivity` | Activity | `Club` -> `Chat` / `Messages` | **Merged** | Unified into contextual `Messages` thread panel. |
| 12 | `EventsFragment` | Fragment | `Campus` -> `Events` | **Fixed & Merged** | Fixes `Fr:`/`To:` raw timestamps & stacked FABs; M3 date badge + 1-tap `Going ✓`. |
| 13 | `EventActivity` | Activity | `Event Hub` (`/app/:role/community/events/:id`) | **Fixed & Redesigned** | **Kills `EventItinerariesSubItem:194` `Resources$NotFoundException` crashing Tabs 0–2.** |
| 14 | `EventAboutFragment` | Fragment | `Event` -> `About` | **Fixed & Merged** | Unblocked by itinerary crash fix; `Going / Interested / Declined` tally + **`Send reminder`**. |
| 15 | `EventItinerariesFragment` | Fragment | `Event` -> `Schedule` | **Fixed & Merged** | **Fixes `setText(getIterator())` integer crash.** Real start/end date & time pickers. |
| 16 | `EventImagesFragment` | Fragment | `Event` -> `Photos` | **Fixed & Merged** | Unblocked by crash fix; real photo grid + lightbox. |
| 17 | `EventAttendeesFragment` | Fragment | `Event` -> `Attendees` | **Merged** | **`Guest list · Download`** (minor PII strictly hidden from `Guest`!). |
| 18 | `CreateEditViewEventActivity` | Activity | `Unified Event Builder` | **Redesigned** | Merges Event + Schedule builder with real date/time pickers, entry fee, club link & confirm delete. |
| 19 | `CreateEditViewEventImageActivity` | Activity | Inline photo upload | **Fixed & Merged** | **Kills `setViews:1193` null crash in `create` mode.** |
| 20 | `CreateEditViewEventItineraryActivity` | Activity | Inline schedule row | **Merged** | Editable session row inside Event Builder (no manual `Sequence Order`). |
| 21 | `EventChatActivity` | Activity | `Event` -> `Chat` (`0` refs) | **Merged / Retired** | Dead standalone Activity; replaced by embedded Event thread. |
| 22 | `ContributeActivity` | Activity | — | **Retired** | Permanently excluded (`retired_excluded`); remove dead `R.id.contribute` menu item. |

### 1.2 `26-discuss-and-campus-news.md` (14 Activities + 5 Fragments = 19)

| # | Legacy Class | Type | New Destination | Disposition | Key Fix / Modernization |
|---:|---|---|---|---|---|
| 23 | `DiscussCategoryFragment` | Fragment | `Campus` -> `Polls & Q&A` | **Merged** | Replaces nested category drilldown with single-row topic filter chips. |
| 24 | `DiscussFragment` | Fragment | `Polls & Q&A` feed | **Merged** | Shared inside Clubs, Events & School tabs. |
| 25 | `DiscussListActivity` | Activity | `Polls & Q&A` feed | **Fixed & Merged** | Fixes 3-line wrapped timestamp next to trash icon; single-choice radio poll bars (not 5 `CheckBox`es). |
| 26 | `DiscussMyActivity` | Activity | `Polls & Q&A` (`Mine` chip) | **Merged** | Unified scope filter. |
| 27 | `DiscussFavActivity` | Activity | `Polls & Q&A` (`Saved` chip) | **Retired & Replaced** | `0` Java refs orphaned Activity; replaced by `Saved` chip. |
| 28 | `CreateEditViewDiscussActivity` | Activity | `New Poll / Post` sheet | **Merged** | Dynamic `+ Add option` (2–5) + native end date/time picker. |
| 29 | `DiscussCommentsChatActivity` | Activity | Docked Comments / Detail pane | **Merged** | Highlights server-verified **`Teacher's answer`** badge + threaded replies. |
| 30 | `ReviewDiscuss` | Activity | `Reported Posts` queue | **Redesigned** | Collapses **10 redundant tabs** into 1 queue sorted by **`Most reported`** + category chip. |
| 31 | `ReviewDiscussFragment` | Fragment | `Reported Posts` queue | **Merged** | Same unified moderation list (`Approve` / `Hide` / `Block` with confirm). |
| 32 | `NewsSchoolNewsViewFragment` | Fragment | `Campus` -> `News` | **Fixed & Merged** | Removes 3 corner FABs covering bottom card avatar/footer. |
| 33 | `NewsCampusBuzzViewFragment` | Fragment | `Campus` -> `News` (`Public`) | **Fixed & Merged** | **Kills `ClassCastException` crash on `Guest` `MainActivity` Tab 4** (strictly PII-free). |
| 34 | `NewsReadActivity` | Activity | Swipe Article Reader | **Redesigned** | **Replaces 6 floating FABs** & slow 3D flip (`150ms` restraint) with docked bar (`Like | Comments | Save | 1/N`). |
| 35 | `NewsPagesListActivity` | Activity | Inline block list | **Merged** | Integrated directly inside **`Text & photo blocks`** Article Composer. |
| 36 | `NewsYourArticlesActivity` | Activity | `News` (`Drafts` chip) | **Merged** | Adds `My Drafts` & edit-and-resubmit (`published` edit reverts to `pending_review`!). |
| 37 | `NewsReviewArticlesActivity` | Activity | `News` (`Review` chip) | **Fixed & Merged** | Custom **page-level (`1/N`)** revision notes (kills hardcoded `"Please expand sources..."`) + keeps `Review` filter active after publish. |
| 38 | `NewsFavArticlesActivity` | Activity | `News` (`Saved` chip) | **Merged** | Unified scope chip. |
| 39 | `CreateEditViewNewsActivity` | Activity | Article Composer | **Redesigned** | Inline **`Text & photo blocks`** + live preview + clean Editorial Review bar. |
| 40 | `CreateEditViewNewsPageActivity` | Activity | Inline image/text block | **Merged** | Eliminates separate per-page Activity. |
| 41 | `NewsChatActivity` | Activity | Docked Comments sheet | **Merged** | Opens inside Article Reader (no full-screen Firebase Activity). |

### 1.3 `27-chat-contacts-and-support.md` (12 Activities + 5 Fragments = 17)

| # | Legacy Class | Type | New Destination | Disposition | Key Fix / Modernization |
|---:|---|---|---|---|---|
| 42 | `ChatListFragment` | Fragment | `Messages` (`School Groups | Direct`) | **Fixed & Merged** | Dedupes `FIXED CHATS`/`YOUR CHATS`; fixes `"chatLastSeen_1"`; full-height chat (kills `180px` compact trap). |
| 43 | `ContactFragment` | Fragment | `Messages` -> `Contacts` | **Merged** | Verified school directory unified with People search. |
| 44 | `ChatActivity` | Activity | `Messages` thread pane | **Merged** | Full-height timeline + inline file preview + Mute/Report/Block. |
| 45 | `ChatUsersListActivity` | Activity | `Group Info` sheet -> `Members` | **Merged** | Searchable multi-select picker (no raw `Prime ID`). |
| 46 | `CreateEditViewChatActivity` | Activity | `Group Info` / `New Message` sheet | **Fixed & Redesigned** | **Kills 6-FAB cluster**; clean `Mute`, `Add people`, `Report`, `Block`, `Leave group` sheet. |
| 47 | `EnquiriesActivity` | Activity | `Messages` -> `Admissions` | **Redesigned** | Collapses **8 role tabs** into 1 inbox (`Open (N) | Resolved`, priority sort, **`Start admission`** confirm). |
| 48 | `EnquiriesFragment` | Fragment | `Admissions` inbox list | **Merged** | Grants **`StaffTypeA` (Admissions)** full access (fixes legacy exclusion). |
| 49 | `EnquiriesMyActivity` | Activity | `Messages` -> `Ask Admissions` | **Merged** | **Unblocks `Guest` prospective-parent enquiries** (fixes Flutter live block). |
| 50 | `EnquiriesMyFragment` | Fragment | — | **Retired** | Unused helper wrapper. |
| 51 | `EnquiriesMySchoolFragment` | Fragment | Microsite `Ask Admissions` | **Merged** | Connects Guest school profile (Bucket 9) directly to Admissions Inbox. |
| 52 | `CreateEditViewEnquiryActivity` | Activity | `Ask Admissions` sheet | **Fixed & Merged** | **Fixes `"Support request has image"` copy-paste** -> `"Attach photo (optional)"`. |
| 53 | `EnquiryChatActivity` | Activity | `Admissions` thread pane | **Fixed & Merged** | **Kills deterministic NPE (`L402/1005/2045` on `recyclerViewBottomBar`).** |
| 54 | `HelpActivity` | Activity | `Help Center` (`/app/:role/help`) | **Merged** | Searchable Quick Guides + FAQs (schema-gated until `help` table migration lands). |
| 55 | `CreateEditViewHelpActivity` | Activity | `Help Center` editor (`Main` only) | **Merged** | Exclusive `Main` authoring drawer. |
| 56 | `ClientShamikActivity` | Activity | `Aya Support` (`/app/:role/help/tickets`) | **Redesigned** | Renamed `PlatformSupport*` (removes founder name); auto-attaches version & school context. |
| 57 | `CreateEditClientShamikActivity` | Activity | `Contact Aya Support` sheet | **Merged** | Clear priority chips (`Urgent`, `Billing`, `General`). |
| 58 | `ClientShamikChatActivity` | Activity | `Aya Support` thread pane | **Merged** | Same unified thread panel with Close/Reopen. |

---

## 2. 11-Role + Sub-Tier RBAC Matrix (Positive Allowlist — Fail-Closed)

Covers all **27 verbatim legacy `USER_SUB_ACCOUNT_TYPE` strings** (`DESIGN.md` §5.1). **Strict fail-closed rule:** Default is **`403 Forbidden` / hidden**.
- **Server-Side Child Safety:** `JuniorKids` MUST receive **server-side `403`** across ALL Bucket 8 API endpoints (not just Flutter route gating). `Guest` is restricted to **`is_public == 1 && status == 'published'`** PII-free events/news (no like/fav write, so drafts never leak), own `Ask Admissions` enquiries, `Help Center`, and `Aya Support` — **never** club rosters, minor attendee lists, school `Discuss`, or internal chats (fail closed when `participant_prime_ids_json` is empty!). Adult `ExStudent` is **blocked server-side (`403`)** from DM'ing minors, joining student clubs, or posting in minor `Discuss` channels.
- **Editorial Authority:** `is_teacher_answer` is server-verified (`Teacher`/`Principal`/`SchoolAdmin`). If `STUDENT_CAN_REVIEW_NEWS=1`, server MUST enforce `author != reviewer`. Editing a `published` student article reverts status to `pending_review`.

| Role & Verbatim Legacy Sub-Types | Messages & Admissions (`/messages`) | Campus: Events, Clubs, Polls & News (`/community`) | Help & Aya Support (`/help`) |
|---|---|---|---|
| **1. Junior Kids** (`MaleStudentJr`, `FemaleStudentJr`) | **Server-side `403`** | **Server-side `403`** | **Server-side `403`** |
| **2. Student (Sr)** (`Student`, `MaleStudent`, `FemaleStudent`, `MaleStudentSr`, `FemaleStudentSr`) | School groups, approved class/teacher DMs (quiet hours enforced; no Guest/ExStudent DMs) | Join clubs, RSVP events, vote polls, read News, submit News Drafts (**re-review on edit**; no self-approve) | `Help Center` (read) & `Aya Support` |
| **3a–3b. Teacher A/B** (`Teacher`, `TeacherTypeA`, `TeacherTypeB`) | Full school chat & Contacts (Teacher Quiet Hours `7 PM–7 AM`) | Coordinate Events/Clubs; **`Teacher's Answer`**; review/publish News (`author != reviewer`) | `Help Center` (read) |
| **4a–4c. Guardian A–C** (`Guardian`, `GuardianTypeA`, `GuardianTypeB`, `GuardianTypeC`) | Class/teacher chat, Contacts, own `Ask Admissions` (unifies unwired `GuardianTypeC`) | View/RSVP events, clubs, vote polls, read News | `Help Center` (read) & `Aya Support` |
| **5. Generic Staff** (`Staff`) | School chat & Contacts | View Events/Clubs/Polls/News | `Help Center` (read) |
| **5a. Staff Type A — Admissions** (`StaffTypeA`) | **Full `Admissions` Inbox** (fixes legacy exclusion) + school chat | View/coordinate Events & News | `Help Center` (read) |
| **5b–5d. Staff Type B–D** (`StaffTypeB`, `StaffTypeC`, `StaffTypeD`) | School chat & Contacts | View/coordinate Events, Clubs & News | `Help Center` (read) |
| **6. Principal** (`Principal`) | Full moderated chat & Contacts oversight | Full Events/Clubs, `Teacher's Answer`, News publish & `Reported Posts` | `Help Center` (read) |
| **7. School Admin** (`SchoolAdmin`) | Moderated chat/Contacts oversight + full `Admissions` Inbox + `Aya Support` | Full CRUD + `Reported Posts` queue + News publish | `Help Center` (read) & `Aya Support` |
| **8. Trustee** (`Trustee`) | Read-only Admissions oversight + `Aya Support` | Read-only oversight | `Help Center` (read) & `Aya Support` |
| **9. Ex-Student** (`ExStudent`, `ExStudentMale`, `ExStudentFemale`) | **Adult-only** alumni chats (`403` on minor DMs) | Public/alumni events only (**`403` on student clubs & minor `Discuss`**) | `Help Center` (read) |
| **10. Guest** (`Guest`) | **Own `Ask Admissions` only** + `Aya Support` (`403` on all internal chats) | **`is_public == 1 && status == 'published'`** PII-free Events & News only (no like/fav write, **`403` on club rosters/attendees/`Discuss`**) | `Help Center` (read) & `Aya Support` |
| **11. Main** (`Main`) | **Read-only** tenant-scoped audit (minor DM bodies masked unless escalated) | **Read-only** tenant-scoped audit | **Exclusive `Help Center` guide CRUD** + Platform Support queue (Bucket 9) |

---

## 3. Side-by-Side 3-Platform Layout Blueprints

*Shared tokens:* `8px` grid (`4px` micro-gap), `16/12/20px` radii, max `5` font sizes, `150ms ease-out` (retires slow 3D flip), `minTouchTargetHeight: 52px` (including chips & dropdowns), `1` primary headline + `1` primary filled CTA, `<=3` data slots/row, `FontFeature.tabularFigures()`, flat master rows (`outlineVariant` dividers).

**Async State Contract (all 3 views):**
- **Loading:** Shimmer skeleton rows/cards matching final layout.
- **Empty / Empty Search:** **`"No messages yet. Say hello to your class."`** + **`New message`** (or contextual 1 CTA).
- **Offline:** Slim non-blocking top banner + outbox queue + **`Retry`**.
- **Session Expired (`401`):** Silent token refresh -> re-auth sheet preserving draft messages/articles/polls.
- **Cache Scope & Sign-Out:** Scoped to `(userId, schoolId, role, studentId)` and wiped on sign-out.
- **System Guards:** `UpdateCheck` (optional banner vs mandatory blocking sheet), `503` maintenance, `UserBlocked` (with **`Switch Account / Sign Out`** escape hatch), warm `403` (**`"This section is for school staff and older students. Ask your school office if you need access."`** + **`Go back`**), and Error + **`Try again`** (**`"Couldn't load updates. Check your connection and try again."`**).

### 3.1 Mobile Compact (`<600px`) — WhatsApp + Instagram

*Standard `56dp` top bar keeps `Context Pill`, `Bell`, and `Avatar`; `+ New` / `+ Post` sits in the inline header row below.*

```text
Messages (<600px):                 Campus (<600px):
+-------------------------------+  +-------------------------------+
| [School v]          [Bell](Av)|  | [School v]          [Bell](Av)| 56dp
| Messages              [+ New] |  | Campus               [+ Post] |
| (All)(Chats)(Admissions) →    |  | [News][Events][Clubs][Polls&Q]|
| [ Search people or chats... ] |  | (Happening now: Science Fair) |
|-------------------------------|  |-------------------------------|
| (RD) Grade 10 Math      10:42 |  | [ 16:9 Cover Photo    LIVE  ] |
|      Homework shared      (2) |  | Annual Science Fair           |
|-------------------------------|  | Sat, Dec 21, 9 AM · Main Hall |
| (PP) Priya Patel · Tour  Yest |  | [ Going ✓ (42) ]              |
|      Open · Admissions        |  +-------------------------------+
+-------------------------------+  | Poll · Academics          2h  |
| Home Learn Campus [Msg] More  |  | Best Math revision slot?      |
+-------------------------------+  | (o) Thu 4 PM [██████░░] 68%   |
Swipe R: Mark Read | L: Mute       | [Teacher's answer]·12 replies |
(Help lives in More / /help)       +-------------------------------+
```

- **Open Chat Thread (`<600px`):** Full-height `Scaffold` (`resizeToAvoidBottomInset: true`, safe-area bottom composer, optional Teacher Quiet Hours slim banner — **NO `180px` timeline box**).
- **Group Info Sheet (`<600px`):** Clean rows for `Mute`, `Add people`, **`Report`**, `Block`, and `Leave group`.
- **News Reader + Docked Bar (`<600px`):** Swipeable pages with docked `52px`-target bottom bar (`Like | Comments sheet | Save | 1/N`). Prospective `Guest` parents get a single prominent **`Ask Admissions`** CTA.

### 3.2 Web Medium (`600–1199px`) — WhatsApp Web 2-Pane Split

*Persistent `72px` compact icon-only `NavigationRail`. Strictly 2-pane via `LayoutBuilder >= 720px` (`>=792px` viewport; single-pane push below `792px`). **Never show a 3rd column `<1440px`.** Actions that occupy the `360px` column on wide desktops (`Start admission`, `Open/Resolved`, `Send reminder`, `Approve/Hide/Block`) live in the **detail header or `⋯` sheet** on 2-pane widths.*

**Deep-Link URL Contracts** *(preserve `?school=<id>` for multi-campus & `&student=<id>` strictly on Guardian views; `Back` closes `?sheet=` then clears `:id`)*:
- `/app/:role/messages/:tab(chats|contacts|enquiries|support)/:id?school=<id>[&student=<id>][&status=open|resolved&sort=priority&filter=<ctx>&q=<t>&sheet=new-chat|group-info|new-enquiry]`
- `/app/:role/community/:tab(events|clubs|discuss|news)/:id?school=<id>[&student=<id>][&sub=about|schedule|photos|attendees|members|chat&category=<c>&sort=most-reported&filter=mine|saved|flagged|review&q=<t>&sheet=create|edit|comments]`
- `/app/:role/help/:tab(guides|tickets)/:id?school=<id>[&student=<id>][&filter=urgent|billing|general&q=<t>&sheet=new-ticket|edit-guide]`

**Keyboard Shortcuts** *(`1–5` global rail only; suppressed inside `EditableText`)*: `Cmd/Ctrl+K` palette, `/` search, `j/k` or `↑/↓` row nav (unsaved-note guard in News Review!), `Enter` open detail, **`Cmd/Ctrl+Enter` send chat/comment inside `EditableText`**, `Esc` close sheet -> restore swapped right pane (`1200–1439px`) -> clear search -> clear `:id`.

### 3.3 Desktop Expanded (`>=1200px`) — Messaging, Newsroom & Events

*Persistent collapsible `248↔64px` `AyaDesktopSidebar` (`Cmd/Ctrl+B`). Fluid `maxWidth: null`. On **`1200–1439px`**, strictly **2 panes** (inspector swaps right pane; `Esc` restores). **3-pane (`220px` + `>=560px` + `360px`) opens ONLY at `>=1440px`** (or `>=1256px` with collapsed `64px` sidebar — align `DESIGN.md` §3 accordingly).*

**A. WhatsApp Desktop Messaging & Admissions Inbox**
```text
+----+-------+-------------------------+---------------+
|Nav |List220| Live Thread >=560       | Inspect 360   |
|248/|Chat|Ad| Title + Mute / Info     | Group/Enquiry |
|64  |Sup|Dir|-------------------------| Mute|Rpt|Block|
|    |Open(6)| Message Timeline        | Open/Resolved |
|    |Row    | Inline File Preview     | Start admissn |
|    |Row    |-------------------------| Members +Add  |
|    |Row    | [Attach|Emoji|Send]     | Shared Photos |
+----+-------+-------------------------+---------------+
```
*Admissions guardrail:* Shows `Open (N)` count, auto-advance/stay choice on resolve, and **confirmation + field-mapping note** on `Start admission` (auto-resolves enquiry upon confirmation).

**B. Campus Newsroom & Reported Posts Studio**
```text
+----+-------+-------------------------+---------------+
|Nav |Q 220  | Studio >=560            | Inspect 360   |
|248/|News|  | Text & photo blocks     | Editorial Bar |
|64  |Rpt(12)| Composer | Live Preview | Page 1/N Note |
|    |Most   | -or- Reported Post +    |---------------|
|    |reportd| Teacher's Answer / Poll | Flag Reasons  |
|    |Chips  | (stays in Review queue) |Appr|Hide|Block|
+----+-------+-------------------------+---------------+
```
*Editorial/moderation guardrails:* Custom revision notes attach to a **specific page (`1/N`)** with an unsaved-note guard on `j/k`. Destructive **`Hide`** and **`Block`** require confirmation.

**C. Clubs & Events Builder Console**
```text
+----+-------+-------------------------+---------------+
|Nav |List220| Builder / Table >=560   | Inspect 360   |
|248/|Events | Event + Real Date/Time  | RSVP Summary  |
|64  |Clubs  | Schedule Sessions (Fee) | Send reminder |
|    |[+New] |-------------------------| Quick Chat /  |
|    |Event A| Attendees / Members     | Photo Lightbox|
|    |Club B | Guest list · Download   | Club Link     |
+----+-------+-------------------------+---------------+
```
*`Send reminder` guardrail:* Requires confirmation dialog showing recipient counts (`Going` / `Interested`), enforces quiet hours, and uses an idempotency key to prevent double-blasts.

---

## 4. Child Safety, Chat Isolation, Moderation & Schema Contract

1. **Server-Side Under-18 & Minor-PII Isolation:** Return **server-side `403`** for `junior_kids` across all Bucket 8 endpoints. Restrict `Guest` strictly to **`is_public == 1 && status == 'published'`** events/news (no like/fav write) + own outbound `Ask Admissions` enquiries — never club rosters, minor attendees, or internal chats (fail closed when `participant_prime_ids_json` is empty!). Block adult `ExStudent` from DM'ing minors, joining student clubs, **or posting in minor `Discuss` channels**. Add `vacancy` to PHP `STAFF_ONLY_CONTEXTS`.
2. **Chat Guardrails & Retired GIFs:** Server-enforced class quiet hours (`chat_has_time_limit` / Teacher Quiet Hours `7 PM–7 AM`), user Block/Mute, **`Report Message`** (routes to a moderator queue **distinct from `Reported Posts`**), and server-verified `is_teacher_answer`. **Permanently retire `/api/gif/listOfGifs`** (delete dead `stacks/backend/php/app/api/tools/gif.php:124`, which also interpolates `$gifCategoryId` directly into SQL). Zero consumer Gemini API on under-18 flows; zero child camera biometrics.
3. **Editorial & Moderation Integrity:** Editing a `published` student article MUST atomically revert status to `pending_review` (closes `updateNews:2102` bypass). Enforce `author != reviewer` server-side (even when `STUDENT_CAN_REVIEW_NEWS=1`). Require confirm dialogs on Leave Club, Remove Member, Delete Itinerary/Event/Club, Hide/Block, and `Send reminder`.
4. **Zero `?? 1` Fallbacks, Schema & Runtime Hygiene:** Ban all `fallback: 1` / `?? 1` defaults across Dart & PHP (`Stage4MessagingSocialService.php:2957`). Flag missing `help` table in `00_baseline_structure.sql` (schema-gated). Delete silent `Mock*Api` production fallbacks. Fix `mock_social_messaging_api.dart:1783` `substring(0, 80)` `RangeError`. Replace `platformDispatcher.views` with `LayoutBuilder` and remove `maxTimelineHeight: 180`.

---

## 5. Concrete Delta vs. Current `stacks/flutter/` & `stacks/backend/php/`

| File | Current Issue / Gap | Required Change After Approval |
|---|---|---|
| `stacks/backend/php/src/Service/Stage4MessagingSocialService.php` & `app/api/tools/gif.php` | Missing server-side `junior_kids` `403` (`L55, 109, 296, 507, 828, 909, 946, 1259, 1444, 1515, 1980, 2031`); `Guest` reads private clubs/events/minor attendees/Discuss & empty-participant threads (`L507, 909, 946, 1444, 2572`); unrestricted `ExStudent` (`L109, 296, 828, 1259, 1515`); `updateNews` post-publish bypass (`L2102`); `Guest` can like/fav (`L2244, 2290`); `STAFF_ONLY_CONTEXTS` omits `vacancy` (`L36–40`); `?? 1` fallback (`L2957`); dead `gif.php:124` (with SQL interpolation of `$gifCategoryId`). | Enforce server-side `junior_kids`/`Guest`/`ExStudent` isolation, `is_public == 1 && status == 'published'`, fail-closed empty participants, `published -> pending_review`, `author != reviewer`, quiet hours, block/mute/report, `is_teacher_answer`, delete `gif.php`, remove `?? 1`. |
| `lib/core/social_messaging/social_messaging_models.dart` & `mock_social_messaging_api.dart` | `fallback: 1` / `?? 1` (`models:59, 283, 574, 768, 1017`; `mock:62`); `_requireNotGuest` only (`mock:93`); `updateNews` bypass (`mock:2163`); `substring(0, 80)` `RangeError` (`mock:1783`). | Delete `?? 1` fallbacks; mirror server RBAC/re-review rules; guard `substring` length. |
| `lib/features/messages/messages_view.dart` & `messages_view_model.dart` | `"Founder Support"` (`L55`); silent mocks (`L63–71`); `physicalSize` (`L94–116`); 13-chip `Wrap` (`L277`); `384px` master (`L306`); **`maxTimelineHeight: 180`** (`L501–531`, *compact branch `maxWidth < 600 \|\| maxHeight < 480`*); `Send Staged Attachment Now` (`L576`); raw `Linked Entity ID` (`L696`); blocks `Guest` enquiries; `defaultContextEntityId: 1` (`vm:80`); swallowed errors (`vm:283, 315`). | Rename `Aya Support`; remove mocks & `: 1`; `LayoutBuilder` & `280–320px` flat master; full-height chat; unblock `Guest` `Ask Admissions`; add `Open (N)/Resolved` + `Start admission` + Group Info sheet (`Report`); surface errors. |
| `lib/features/campus_social/campus_social_view.dart` & `campus_social_view_model.dart` | Silent mocks (`L52–60`); `physicalSize` (`L75–96`); `344–352px` masters (`L326, 812, 1670`); unconfirmed Leave/Remove/Delete (`L584, 743, 1353`); `"ReviewDiscuss"` (`L1486`); single-col Discuss (`L1510`); hardcoded reject note & exits queue on publish (`L1866–1867`); `after_id=` leak (`L1991, 2063`); **`maxTimelineHeight: 180`** (`L2053–2107`, *compact branch*); raw `Member Prime ID` (`L2337, 2365`); manual `Sequence Order` (`L2509`); missing `junior_kids` check (`vm:126`); swallowed/narrow catches (`vm:320, 380, 410, 459, 1072, 1124, 1191`). | Remove mocks, `after_id=`, raw IDs & 3D flip; `LayoutBuilder` + 2-pane/3-pane; confirm deletes; unified `Reported Posts` (`Most reported`); custom page (`1/N`) revision notes & keep queue filter; real date/time pickers + `Send reminder` + photo thumbnails; surface all errors. |
| `packages/aya_ui/lib/src/app_master_detail_scaffold.dart` & `lib/app/app.dart` | `splitBreakpoint=840` (`L45`); `junior_kids` only route-gated (`app.dart:548–551`). | Align to `splitDetailMin (720)` / `wideInspectorMin (1440)` (`1256px` collapsed); pair route guards with server-side `403`. |

---

## 6. Ranked 200% Product Upgrades & Moonshots (Bucket 8 -> Logged in `IDEAS_LEDGER.md`)

| ID | Upgrade | Effort | Impact | Summary |
|---|---|---|---|---|
| `B8-1` | **Kid-Safe Messenger & Quiet Hours** | `M` | Pitch-Winner | Unifies class broadcasts and chats with deterministic isolation (no adult/guest/alumni-to-minor DMs, faculty-moderated student rooms), Teacher Quiet Hours (`7 PM–7 AM` queue), and an M3 Group Info sheet. |
| `B8-2` | **Campus Magazine & Editorial Studio** | `M` | Pitch-Winner | Turns 6-FAB `NewsRead` and 3-screen forms into a swipeable magazine with docked comments, inline **`Text & photo blocks`** composer, and 1-tap Faculty Review; fixes Guest `CampusBuzz` crash (PII-free). |
| `B8-3` | **Event Cards, QR Pass & Builder** | `S` | Pitch-Winner | Fixes `EventItinerariesSubItem` and image crashes, merges Event + Itinerary forms, and adds M3 date badges, 1-tap RSVP, WhatsApp invites, and signed QR gate passes. |
| `B8-4` | **Unified Discuss, Polls & Auto-Flag** | `S` | Pitch-Winner | Replaces 10-category drilldowns and checkbox polls with filter chips, live single-choice poll bars, pinned `"Teacher's Answer"` cards, and a deterministic blocklist **Reported Posts** queue. |
| `B8-5` | **Club Hubs & Highlight Galleries** | `S` | High | Fixes member-count overlap and duplicate `ClubChat` into a clean hub (`Overview & Photos`, `Events`, `Moderated Chat`, `Members`) with Faculty Mentor badges and carousels. |
| `B8-6` | **Unified Admissions Inbox & Aya Support** | `M` | High | Collapses 8-tab Enquiries and fixes `EnquiryChat` NPE into a role-filtered admissions inbox (`Open/Resolved`, canned replies, **`Start admission`**), renames `ClientShamik*` to `PlatformSupport*` with auto-context, and links Help. |
| `B8-M1` | **Moonshot: Zero-Biometric Moment Albums & Yearbook** | `L` | Pitch-Winner | Deterministically compiles approved Event/Club galleries and Magazine stories into term Moment Albums and PDF Yearbooks, tagged by event/club only (zero biometrics, zero AI, parent opt-out). |
| `B8-M2` | **Moonshot: 6 PM Parent Digest & Offline Sync** | `L` | Pitch-Winner | Bundles polls, events, and club updates into one zero-spam WhatsApp-ready daily card with deep-links, plus an offline outbox and idempotent sync for patchy Tier-2/3 networks. |

*Recommended top 2 to build first:* **`B8-1` (Kid-Safe Messenger & Quiet Hours)** and **`B8-2` (Campus Magazine & Editorial Studio)** — added to `IDEAS_LEDGER.md` under **Proposed (Pending User Pick)**.
