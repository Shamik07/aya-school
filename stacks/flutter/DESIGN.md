---
name: Aya Flutter Material 3 Design System
description: Production Material 3 theme, responsive shell, and shared presentation primitives for Aya Web & Mobile.
colors:
  seed-forest: "#14533D"
  light-surface: "#FAF9F6"
  dark-surface: "#101417"
  light-card: "#FFFFFF"
rounded:
  control: "12px"
  card: "16px"
  sheet: "20px"
spacing:
  grid-unit: "8px"
  compact-inset: "16px"
  wide-inset: "24px"
  button-horizontal: "20px"
breakpoints:
  compact-max: "719px"
  medium-min: "720px"
  expanded-min: "1024px"
  content-max-width: "1040px"
components:
  button-filled:
    rounded: "{rounded.control}"
  button-outlined:
    rounded: "{rounded.control}"
  text-field:
    rounded: "{rounded.control}"
    padding: "16px"
  search-bar:
    rounded: "{rounded.control}"
  chip:
    rounded: "{rounded.control}"
  segmented-button:
    rounded: "{rounded.control}"
  card:
    rounded: "{rounded.card}"
  dialog:
    rounded: "{rounded.sheet}"
  bottom-sheet:
    top-rounded: "{rounded.sheet}"
---

## Overview

Aya's Flutter client (`stacks/flutter/`) and shared presentation package (`packages/aya_ui/`) implement a unified Material 3 design system across web (`app.aya.shamik.app`) and mobile (Android/iOS). Every color, surface elevation, shape, and typography role is derived from `AppTheme` so feature screens stay consistent and dark-mode safe without raw hex colors.

**The Single-Source Token Rule.** Feature views under `lib/features/**` must read colors and text styles from `Theme.of(context).colorScheme` and `Theme.of(context).textTheme` rather than hardcoding `Color(...)` or `Colors.*` literals (enforced by `scripts/check-guardrails.ts`).

## Colors & Contrast

- **Seed & Surfaces:** `ColorScheme.fromSeed` uses Aya Forest (`#14533D`) as the seed color, paired with warm off-white `#FAF9F6` (`Brightness.light`) and deep slate `#101417` (`Brightness.dark`).
- **Surface Hierarchy:** Cards and controls use Material 3 surface container tokens (`surfaceContainerLowest` for light cards/inputs, `surfaceContainerLow` for navigation surfaces and dark cards, `surfaceContainerHigh` for dialogs and dark search bars, `surfaceContainerHighest` for neutral badges and dark filled fields).
- **Container & Accent Roles:** Active navigation indicators, metric icon badges, and floating action buttons use `primaryContainer` / `onPrimaryContainer`. Selected filter chips, segmented controls, and file type icons use `secondaryContainer` / `onSecondaryContainer`.
- **Accessibility:** All foreground/background pairs (`onSurface` on `surface`, `onSurfaceVariant` on `surface` and `surfaceContainer*`, `onPrimaryContainer` on `primaryContainer`, `onSecondaryContainer` on `secondaryContainer`, `onErrorContainer` on `errorContainer`, and `onInverseSurface` on `inverseSurface`) maintain WCAG AA contrast >= 4.5:1 across both light and dark modes.

## Typography

`AppTheme` pairs `Typography.material2021().black` (`Brightness.light`) and `Typography.material2021().white` (`Brightness.dark`), applying `scheme.onSurface` to display/body text and `scheme.onSurfaceVariant` to secondary caption roles (`bodySmall`, `labelSmall`) and subtitles. Use Material text theme roles (`headlineSmall`, `titleLarge`, `titleMedium`, `titleSmall`, `bodyLarge`, `bodyMedium`, `bodySmall`, `labelLarge`, `labelMedium`) instead of custom font scales.

## Layout & Responsive Breakpoints

All spacing follows an **8pt grid** (`4px` micro-gaps, `8px` inline gaps, `12px` wrap/list gaps, `16px` compact padding, `24px` wide padding).

- **Content Width (`AppPageScaffold`):** Centers primary page content up to `1040px` (configurable within `960px`–`1120px`), with `16px` insets on compact widths (`< 720px`) and `24px` insets on medium/wide widths (`>= 720px`).
- **Navigation Shell Breakpoints:**
  - `< 720px` (Compact): Material 3 `NavigationBar` with 5 primary destinations (`Attendance` at index `0`, `Notices`, `Timetable`, `Documents`, `Workspace`).
  - `720px–1023px` (Medium): Material 3 `NavigationRail` (`labelType: NavigationRailLabelType.all`) exposing `Attendance` (index `0`), `Notices`, `Timetable`, `Documents`, `Overview`, `School Ops`, `Learning`, and `Settings`.
  - `>= 1024px` (Expanded): Extended Material 3 `NavigationRail` with the same ordered destinations and multi-column `LayoutBuilder` grids (`1` column `< 600px`, `2` columns `600px–959px`, `3` columns `>= 960px`).
- **Adaptive Sheets (`AppAdaptiveSheet`):** Presents modal forms and context switchers as a `showModalBottomSheet` (`width < 720px`, with drag handle and keyboard inset padding) or a centered `showDialog` (`width >= 720px`).

## Elevation & Depth

Surfaces rely on tonal contrast and `1px` `outlineVariant` borders rather than drop shadows:
- `AppBarTheme`: `elevation: 0`, `scrolledUnderElevation: 0`, `surfaceTintColor: Colors.transparent`.
- `CardThemeData`: `elevation: 0`, `surfaceTintColor: Colors.transparent`, `1px` `outlineVariant` border.
- `DialogThemeData` / `BottomSheetThemeData`: `elevation: 0`, `surfaceTintColor: Colors.transparent`, `showDragHandle: true` on bottom sheets.
- `FloatingActionButtonThemeData`: subtle `1dp` resting elevation (`2dp` hover/focus).

## Shapes

- **12px (`rounded.control`):** `FilledButton`, `OutlinedButton`, `InputDecoration`, `SearchBar`, `SegmentedButton`, `Chip`, `ListTile`, `SnackBar`, icon containers (`AppMetricCard`, `AppFileTile`).
- **16px (`rounded.card`):** `Card`, `AppMetricCard`, `AppFileTile`, `FloatingActionButton`.
- **20px (`rounded.sheet`):** `Dialog`, `AlertDialog`, `BottomSheet` top corners (`AppAdaptiveSheet`).
- **999px (pill):** `AppStatusBadge`.

## Components (`package:aya_ui`)

- **`AppTheme`:** Material 3 light/dark `ThemeData` covering typography, `AppBar`, `NavigationBar`, `NavigationRail`, `NavigationDrawer`, `SearchBar`, `SegmentedButton`, `Chip`, `Dialog`, `BottomSheet`, `SnackBar`, `ListTile`, `Divider`, `FloatingActionButton`, `InputDecoration`, `FilledButton`, `OutlinedButton`, and `Card`.
- **`AppPageScaffold`:** Responsive centered page container (`960–1120px`), optional `title`/`subtitle`/`actions` header, `RefreshIndicator` pull-to-refresh, and optional `AppBar` / `FloatingActionButton`.
- **`AppSectionHeader`:** Semantic section heading with optional subtitle and trailing action.
- **`AppSearchFilterBar`:** Material 3 `SearchBar` with automatic clear affordance and optional `Wrap` slot for `FilterChip` / `ChoiceChip` controls.
- **`AppMetricCard`:** KPI summary card with `primaryContainer` icon badge, prominent value, label, optional subtitle, optional `AppStatusBadge`, and tap support.
- **`AppFileTile`:** Unified document/file card with MIME-resolved `secondaryContainer` icon, title, subtitle, version/size/date metadata, `AppStatusBadge`, and trailing actions.
- **`AppAdaptiveSheet`:** Consistent header + close affordance + scrollable body container with `AppAdaptiveSheet.show` switching between bottom sheet (`< 720px`) and dialog (`>= 720px`).
- **`AppButton`:** Filled or outlined Material button (`52px` min height) with optional leading icon, busy spinner, live semantic label, and full-width option.
- **`AppTextField`:** Material `TextFormField` with validation, autofill, keyboard actions, and obscured input support.
- **`AppStatusBadge`:** Pill badge across `neutral`, `primary`, `warning`, and `error` Material 3 container roles.
- **`AppConfirmationDialog`:** Alert confirmation dialog with destructive error-role styling option and `>= 48px` touch targets.
- **`AppLoadingIndicator`, `AppSkeletonList`, `AppEmptyState`, `AppErrorState`:** Consistent loading, skeleton, empty, and retryable error states for every data view.

## Do's and Don'ts

- **Do** use `Theme.of(context).colorScheme` and `textTheme` roles across all feature screens.
- **Do** keep `aya_ui` purely presentational: zero `package:stacked/`, `package:flutter_aya/`, routing, or logging (`print`/`debugPrint`/`dart:developer`).
- **Do** render `AppSkeletonList` during loading, `AppEmptyState` for empty lists, `AppErrorState` for failed loads, and floating `SnackBar` for transient action errors.
- **Don't** hardcode colors (`Color(0x...)`, `Colors.*`), routes (`MaterialPageRoute`), or backend URLs in feature views.
- **Don't** change the default `HomeShellView` tab index `0` (`Attendance`) or rename test-contract semantics.
