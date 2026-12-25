# aya_ui

A Material 3 presentation package for Aya. It contains no routing,
application state, authentication, service, or network behavior.

```dart
import 'package:aya_ui/aya_ui.dart';
import 'package:flutter/material.dart';

MaterialApp(
  theme: AppTheme.light,
  darkTheme: AppTheme.dark,
  home: const MyScreen(),
)
```

Core primitives:
- `AppTheme`: Material 3 light (`#FAF9F6`) and dark (`#101417`) themes seeded with `#14533D`.
- `AppPageScaffold`: Responsive centered container (`960–1120px`), header, pull-to-refresh, and 8pt-grid padding.
- `AppSectionHeader`: Semantic section heading with optional subtitle and trailing action.
- `AppSearchFilterBar`: Material 3 `SearchBar` with optional filter `Wrap` slot.
- `AppMetricCard`: KPI summary card with icon badge, value, label, and optional `AppStatusBadge`.
- `AppFileTile`: Document/file card with MIME icon, metadata, `AppStatusBadge`, and trailing actions.
- `AppAdaptiveSheet`: Modal bottom sheet (`< 720px`) or dialog (`>= 720px`) with header and close affordance.
- `AppButton`, `AppTextField`, `AppStatusBadge`, `AppConfirmationDialog`, `AppLoadingIndicator`, `AppSkeletonList`, `AppEmptyState`, and `AppErrorState`.

Run the example app in Chrome from this directory with:

```sh
cd example
fvm flutter run -d chrome -t lib/main.dart
```

## Widgetbook

The example also has a separate Widgetbook entry point for inspecting each
component state in isolation. From `example/`, run:

```sh
fvm flutter pub get
fvm flutter run -d chrome -t lib/widgetbook.dart
```

Build Widgetbook with `fvm flutter build web -t lib/widgetbook.dart`.
