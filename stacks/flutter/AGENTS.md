# Flutter Workspace Rules (`flutter/`)

Read [PRODUCT.md](PRODUCT.md) and [DESIGN.md](DESIGN.md) before changing behavior or UI. Always invoke `fvm flutter` and `fvm dart` (pinned to Flutter `3.44.6` via `.fvmrc`).

## Layer Boundaries (Enforced by Dart Analyzer + `check-guardrails.ts`)

- `packages/aya_ui/`: Pure Material 3 presentation package with light and dark themes (`AppTheme.light` / `AppTheme.dark`) and Widgetbook showcase (`packages/aya_ui/example/`). Must NOT depend on `stacked`, app business logic, or navigation.
- `lib/features/**`: Stacked `BaseViewModel` + `StackedView` screens. Keep business logic and async state (including deletes and sign-out) inside ViewModels, not widget `build()` or view callbacks.
- `lib/app/app.dart`: Constructor-injected `AppServices` (`AuthApi`, `ItemsApi`, `Diagnostics`) and protected named routes (`AppRoutes`). Do not introduce `get_it` / `locator` unless a feature requires it.
- **Routing:** Use named routes (`Navigator.of(context).pushNamed(...)` with `AppRoutes`). Constructing `MaterialPageRoute`, `CupertinoPageRoute`, or `PageRouteBuilder` inside `lib/features/**` is banned.

## Design, State & Diagnostics

- **Tokens & grid:** Use `Theme.of(context).colorScheme` and `textTheme` roles; raw `Color(0x...)` and `Colors.*` (except `Colors.transparent`) are banned in `lib/features/**`. Snap spacing to the 8pt grid (`8`, `16`, `24`, `32`; `4`/`12` for tight internal padding).
- **Loading & errors:** Use `AppSkeletonList` for loading collections rather than bare spinners. Surface transient action failures via `SnackBar` without wiping already loaded data.
- **Backend mode:** Configured via `--dart-define=AYA_API_BASE_URL=https://api.aya.shamik.app` (REST/OpenAPI `/api/v1/*` with Bearer auth). Release builds fail closed if `AYA_API_BASE_URL` is absent; dev-only mocks require `--dart-define=AYA_USE_MOCK=true`.
- **Diagnostics:** Use `Diagnostics.record` / `recordError`. Raw `print`, `debugPrint`, `dart:developer`, and `stdout` are banned outside `lib/core/diagnostics/`.

## Verification

Run `make check-flutter` from repo root, or inside `flutter/`:
```sh
fvm dart format --output=none --set-exit-if-changed lib test integration_test packages/aya_ui/lib packages/aya_ui/test packages/aya_ui/example/lib
fvm flutter analyze && fvm dart analyze packages/aya_ui
fvm flutter test && fvm flutter test packages/aya_ui/test
```
