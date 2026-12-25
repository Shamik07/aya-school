# Aya Versioning & Tagging Policy

`aya.version.json` at the repo root is the **single source of truth** for Aya's release version, monotonic build number, and API protocol level.

```json
{
  "version": "1.0.0",
  "build": 100,
  "apiProtocol": 1
}
```

## Managed Manifests

Run `bun scripts/version.ts` to inspect, verify, sync, or bump every aligned file together:

| File | Format | Role |
|---|---|---|
| `aya.version.json` | JSON (`version`, `build`, `apiProtocol`) | Source of truth |
| `stacks/flutter/pubspec.yaml` | `version: <semver>+<build>` | Android `versionName`/`versionCode`, iOS/macOS bundle version, Windows product version |
| `site/package.json` | `"version": "<semver>"` | Product landing site (`aya.shamik.app`) |
| `stacks/web/react/package.json` | `"version": "<semver>"` | React web client |
| `stacks/backend/php/src/Config/AppConfig.php` | `$appVersion = '<semver>'` | API `/health` version response |

## Commands

```bash
bun scripts/version.ts status          # Show current versions and drift
bun scripts/version.ts check           # Exit non-zero if any manifest drifts
bun scripts/version.ts sync            # Align all manifests from aya.version.json
bun scripts/version.ts bump patch      # Bump 1.0.0 -> 1.0.1 and build +1
bun scripts/version.ts bump minor      # Bump 1.0.x -> 1.1.0 and build +1
bun scripts/version.ts bump major      # Bump 1.x.y -> 2.0.0 and build +1
bun scripts/version.ts set 1.2.0       # Set exact SemVer and build +1
```

## Git Tagging Scheme

| Tag Pattern | Triggered Workflow / Meaning |
|---|---|
| `vX.Y.Z` | Full coordinated Aya platform release (site + API + apps) |
| `app-vX.Y.Z` | Flutter client release (`release-apps.yml`: Android APK, Windows ZIP, macOS DMG, Linux tar.gz, Web tar.gz) |
| `api-vX.Y.Z` | Backend API milestone release |
| `aya-cli-vX.Y.Z` | `tools/aya-cli` release (`release-cli.yml`) |

## Build Numbers & Store Upgrades

- `build` is strictly monotonic (never decreases, never resets on major/minor bumps).
- Android `versionCode` and Apple `CFBundleVersion` read from `pubspec.yaml`'s `+<build>` suffix, ensuring smooth in-place upgrades.

## Database Migrations & OpenAPI Protocol

- **Database migrations** (`stacks/db/mysql/migrations/`): sequential zero-padded SQL files (`001_...sql`, `002_...sql`, ...). Never edit an applied migration; add a new numbered migration instead.
- **OpenAPI protocol** (`apiProtocol` in `aya.version.json` + `spec/openapi/aya-v1.yaml`): increment `apiProtocol` only on breaking HTTP/JSON contract changes that require a coordinated client/server upgrade. Additive fields and endpoints keep the same `apiProtocol`.

## Release Artifact Naming

Both `scripts/build-app-releases.sh` and `.github/workflows/release-apps.yml` emit:

- **Versioned archives** (for immutable release history):
  - `aya-android-<version>.apk`
  - `aya-windows-x64-<version>.zip`
  - `aya-macos-<arch>-<version>.dmg`
  - `aya-linux-<arch>-<version>.tar.gz`
  - `aya-web-<version>.tar.gz`
- **Stable unversioned aliases** (for `aya.shamik.app` download buttons pointing at `/releases/latest/download/...`):
  - `aya-android.apk`
  - `aya-windows-x64.zip`
  - `aya-macos.dmg`
  - `aya-linux-x64.tar.gz`
  - `aya-web.tar.gz`
- `SHA256SUMS.txt` covering all uploaded release files.
