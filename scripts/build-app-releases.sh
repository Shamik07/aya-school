#!/usr/bin/env bash
# Non-destructive release packaging helper for the Aya Flutter client.
#
# Targets: macos | linux | android | web | all | windows
#
# Versioning:
#   Reads root `aya.version.json` as the single source of truth (falling back
#   to `stacks/flutter/pubspec.yaml` only if missing). Emits both versioned
#   archives and stable unversioned aliases matching `release-apps.yml` plus
#   `SHA256SUMS.txt`.
#
# Note on Windows (.exe):
#   Flutter does NOT support cross-compiling Windows desktop apps from macOS
#   or Linux (including Linux Docker containers with Wine or clang-cl). Run the
#   `windows` build on a Windows host with Visual Studio Build Tools or via
#   .github/workflows/release-apps.yml (`windows-latest`).
#
# Note on Android signing:
#   applicationId is `app.shamik.aya`. Gradle reads release signing credentials
#   from env vars (AYA_KEYSTORE_PATH, AYA_KEYSTORE_PASSWORD, AYA_KEY_ALIAS,
#   AYA_KEY_PASSWORD) or root `keystore.properties`, falling back to debug
#   signing only when neither is configured.
#
# Note on macOS signing:
#   Local/CI .dmg builds created by this script are unsigned unless Developer ID
#   signing and notarization are configured in Xcode. Users may need Gatekeeper
#   approval (System Settings -> Privacy & Security -> Open Anyway).

set -euo pipefail

SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
REPO_ROOT="$(cd "${SCRIPT_DIR}/.." && pwd)"
FLUTTER_DIR="${REPO_ROOT}/stacks/flutter"
VERSION_JSON="${REPO_ROOT}/aya.version.json"
DEFAULT_OUT_DIR="${REPO_ROOT}/dist/app-releases"
DEFAULT_API_BASE_URL="https://aya.shamik.app"

OUT_DIR="${OUT_DIR:-$DEFAULT_OUT_DIR}"
API_BASE_URL="${AYA_API_BASE_URL:-$DEFAULT_API_BASE_URL}"
WEB_SAME_ORIGIN="${AYA_WEB_SAME_ORIGIN:-true}"
VERSION_OVERRIDE=""
VIA_DOCKER=false
LINUX_DOCKER_IMAGE="${AYA_LINUX_DOCKER_IMAGE:-ubuntu:24.04}"
DRY_RUN=false

usage() {
  cat <<'EOF'
Usage: scripts/build-app-releases.sh [options] <target>

Targets:
  macos      Build macOS release .app and package into a .dmg (macOS host only)
  linux      Build Linux release bundle and package into a .tar.gz (Linux host or --via-docker)
  android    Build Android release APK (uses keystore.properties / env vars when present)
  web        Build Flutter Web release bundle and package into a .tar.gz
  all        Build all targets supported on the current host (macos/linux, android, web)
  windows    Print instructions for building Windows .exe on a Windows host or GitHub Actions

Options:
  --out-dir <path>         Output directory (default: dist/app-releases)
  --version <ver>          Override version string used in archive names (default: aya.version.json)
  --api-base-url <url>     API origin passed via --dart-define=AYA_API_BASE_URL (default: https://aya.shamik.app)
  --web-same-origin <bool> Use --dart-define=AYA_SAME_ORIGIN=true for web builds (default: true)
  --via-docker             Run the linux target inside Docker (requires a running Docker daemon)
  --dry-run                Print planned commands without building
  -h, --help               Show this help message
EOF
}

log() {
  printf '[build-app-releases] %s\n' "$*"
}

warn() {
  printf '[build-app-releases] WARNING: %s\n' "$*" >&2
}

die() {
  printf '[build-app-releases] ERROR: %s\n' "$*" >&2
  exit 1
}

detect_flutter() {
  if command -v fvm >/dev/null 2>&1; then
    FLUTTER_CMD=(fvm flutter)
  elif command -v flutter >/dev/null 2>&1; then
    FLUTTER_CMD=(flutter)
  else
    die "Neither 'fvm' nor 'flutter' was found in PATH."
  fi
}

read_app_version() {
  if [[ -f "$VERSION_JSON" ]]; then
    local ver
    ver="$(sed -n 's/.*"version"[[:space:]]*:[[:space:]]*"\([^"]*\)".*/\1/p' "$VERSION_JSON" | head -n 1 | tr -d '\r')"
    if [[ -n "$ver" ]]; then
      printf '%s' "$ver"
      return 0
    fi
  fi

  local pubspec="${FLUTTER_DIR}/pubspec.yaml"
  [[ -f "$pubspec" ]] || die "Missing both ${VERSION_JSON} and ${pubspec}"
  local raw
  raw="$(sed -n 's/^version:[[:space:]]*//p' "$pubspec" | head -n 1 | tr -d '\r' | xargs)"
  [[ -n "$raw" ]] || die "Could not read version from ${pubspec}"
  printf '%s' "${raw%%+*}"
}

detect_arch() {
  case "$(uname -m)" in
    arm64|aarch64) printf 'arm64' ;;
    x86_64|amd64) printf 'x64' ;;
    *) uname -m ;;
  esac
}

sha256_file() {
  local file="$1"
  if command -v sha256sum >/dev/null 2>&1; then
    sha256sum "$file"
  elif command -v shasum >/dev/null 2>&1; then
    shasum -a 256 "$file"
  else
    die "Neither sha256sum nor shasum is available."
  fi
}

make_temp_dir() {
  mktemp -d "${TMPDIR:-/tmp}/aya-release.XXXXXX"
}

build_macos() {
  if [[ "$(uname -s)" != "Darwin" ]]; then
    warn "Skipping macos target: Flutter macOS builds require a macOS host with Xcode."
    return 1
  fi
  command -v hdiutil >/dev/null 2>&1 || die "hdiutil is required to package the macOS .dmg."

  local arch
  arch="$(detect_arch)"
  local dmg_name="aya-macos-${arch}-${APP_VERSION}.dmg"
  local dmg_path="${OUT_DIR}/${dmg_name}"
  local stable_dmg="${OUT_DIR}/aya-macos.dmg"
  local app_bundle="${FLUTTER_DIR}/build/macos/Build/Products/Release/Aya.app"

  log "Building macOS release (${arch}, version ${APP_VERSION})..."
  log "Unsigned build note: without Developer ID signing/notarization, users must allow it in System Settings -> Privacy & Security -> Open Anyway."

  if [[ "$DRY_RUN" == true ]]; then
    printf '[dry-run] (cd %s && %s build macos --release --dart-define=AYA_API_BASE_URL=%s)\n' \
      "$FLUTTER_DIR" "${FLUTTER_CMD[*]}" "$API_BASE_URL"
    printf '[dry-run] hdiutil create -volname "Aya" -srcfolder <stage> -ov -format UDZO %s\n' "$dmg_path"
    printf '[dry-run] cp %s %s\n' "$dmg_path" "$stable_dmg"
    return 0
  fi

  (
    cd "$FLUTTER_DIR"
    "${FLUTTER_CMD[@]}" pub get --enforce-lockfile
    "${FLUTTER_CMD[@]}" build macos --release \
      --dart-define="AYA_API_BASE_URL=${API_BASE_URL}"
  )

  if [[ ! -d "$app_bundle" ]]; then
    app_bundle="${FLUTTER_DIR}/build/macos/Build/Products/Release/flutter_aya.app"
  fi
  [[ -d "$app_bundle" ]] || die "Expected macOS app bundle not found at ${app_bundle}"

  local stage
  stage="$(make_temp_dir)"

  command cp -R "$app_bundle" "${stage}/Aya.app"
  ln -s /Applications "${stage}/Applications"

  mkdir -p "$OUT_DIR"
  command rm -f "$dmg_path" "$stable_dmg"
  if ! hdiutil create -volname "Aya" -srcfolder "$stage" -ov -format UDZO "$dmg_path" >/dev/null; then
    command rm -rf "$stage"
    die "Failed to create DMG at ${dmg_path}"
  fi
  command rm -rf "$stage"
  command cp -f "$dmg_path" "$stable_dmg"
  log "Created ${dmg_path} and ${stable_dmg}"
}

build_linux_native() {
  local arch
  arch="$(detect_arch)"
  local archive_name="aya-linux-${arch}-${APP_VERSION}.tar.gz"
  local archive_path="${OUT_DIR}/${archive_name}"
  local stable_archive="${OUT_DIR}/aya-linux-${arch}.tar.gz"
  local bundle_dir="${FLUTTER_DIR}/build/linux/${arch}/release/bundle"

  log "Building Linux release (${arch}, version ${APP_VERSION})..."
  if [[ "$DRY_RUN" == true ]]; then
    printf '[dry-run] (cd %s && %s build linux --release --dart-define=AYA_API_BASE_URL=%s)\n' \
      "$FLUTTER_DIR" "${FLUTTER_CMD[*]}" "$API_BASE_URL"
    printf '[dry-run] tar -C %s -czf %s .\n' "$bundle_dir" "$archive_path"
    printf '[dry-run] cp %s %s\n' "$archive_path" "$stable_archive"
    return 0
  fi

  (
    cd "$FLUTTER_DIR"
    "${FLUTTER_CMD[@]}" pub get --enforce-lockfile
    "${FLUTTER_CMD[@]}" build linux --release \
      --dart-define="AYA_API_BASE_URL=${API_BASE_URL}"
  )

  [[ -d "$bundle_dir" ]] || die "Expected Linux bundle not found at ${bundle_dir}"

  mkdir -p "$OUT_DIR"
  command cp -f "${FLUTTER_DIR}/linux/runner/assets/aya.png" "${bundle_dir}/aya.png"
  command cp -f "${FLUTTER_DIR}/linux/runner/assets/aya.desktop" "${bundle_dir}/aya.desktop"
  tar -C "$bundle_dir" -czf "$archive_path" .
  command cp -f "$archive_path" "$stable_archive"
  log "Created ${archive_path} and ${stable_archive}"
}

build_linux_docker() {
  command -v docker >/dev/null 2>&1 || die "Docker is not installed. Install Docker or run this script on a Linux host."
  if ! docker info >/dev/null 2>&1; then
    die "Docker daemon is not running. Start Docker (or OrbStack) and retry, or build on a Linux host / GitHub Actions."
  fi

  local flutter_ver="3.44.6"
  if [[ -f "${FLUTTER_DIR}/.fvmrc" ]]; then
    local parsed
    parsed="$(sed -n 's/.*"flutter"[[:space:]]*:[[:space:]]*"\([^"]*\)".*/\1/p' "${FLUTTER_DIR}/.fvmrc" | head -n 1)"
    if [[ -n "$parsed" ]]; then
      flutter_ver="$parsed"
    fi
  fi

  local arch
  arch="$(detect_arch)"
  local archive_name="aya-linux-${arch}-${APP_VERSION}.tar.gz"
  local archive_path="${OUT_DIR}/${archive_name}"
  local stable_archive="${OUT_DIR}/aya-linux-${arch}.tar.gz"

  log "Building Linux release inside Docker (${LINUX_DOCKER_IMAGE}, arch=${arch}, Flutter ${flutter_ver})..."
  log "First run downloads Linux GTK build tools and Flutter SDK inside the container."

  if [[ "$DRY_RUN" == true ]]; then
    printf '[dry-run] docker run --rm -v %s:/workspace -w /workspace/stacks/flutter %s bash -lc "<install deps + flutter %s + build linux>"\n' \
      "$REPO_ROOT" "$LINUX_DOCKER_IMAGE" "$flutter_ver"
    printf '[dry-run] package bundle to %s and %s\n' "$archive_path" "$stable_archive"
    return 0
  fi

  mkdir -p "$OUT_DIR"
  docker run --rm \
    -e "AYA_API_BASE_URL=${API_BASE_URL}" \
    -e "AYA_APP_VERSION=${APP_VERSION}" \
    -e "FLUTTER_VERSION=${flutter_ver}" \
    -v "${REPO_ROOT}:/workspace" \
    -v "${OUT_DIR}:/out" \
    -w /workspace/stacks/flutter \
    "$LINUX_DOCKER_IMAGE" \
    bash -euo pipefail -c '
      export DEBIAN_FRONTEND=noninteractive
      apt-get update -qq
      apt-get install -y --no-install-recommends \
        ca-certificates curl git unzip xz-utils zip \
        clang cmake ninja-build pkg-config \
        libgtk-3-dev liblzma-dev libstdc++-12-dev
      if [[ ! -x /opt/flutter/bin/flutter ]]; then
        git clone --depth 1 --branch "${FLUTTER_VERSION}" https://github.com/flutter/flutter.git /opt/flutter
      fi
      export PATH="/opt/flutter/bin:${PATH}"
      git config --global --add safe.directory /opt/flutter
      git config --global --add safe.directory /workspace
      flutter config --enable-linux-desktop --no-analytics
      flutter pub get --enforce-lockfile
      flutter build linux --release --dart-define="AYA_API_BASE_URL=${AYA_API_BASE_URL}"
      case "$(uname -m)" in
        aarch64|arm64) arch="arm64" ;;
        x86_64|amd64) arch="x64" ;;
        *) arch="$(uname -m)" ;;
      esac
      tar -C "build/linux/${arch}/release/bundle" -czf "/out/aya-linux-${arch}-${AYA_APP_VERSION}.tar.gz" .
      cp "/out/aya-linux-${arch}-${AYA_APP_VERSION}.tar.gz" "/out/aya-linux-${arch}.tar.gz"
    '
  log "Created ${archive_path} and ${stable_archive}"
}

build_linux() {
  if [[ "$(uname -s)" == "Linux" ]]; then
    build_linux_native
  elif [[ "$VIA_DOCKER" == true ]]; then
    build_linux_docker
  else
    warn "Skipping linux target on $(uname -s). Re-run with --via-docker (requires running Docker daemon) or use a Linux host / .github/workflows/release-apps.yml."
    return 1
  fi
}

build_android() {
  local apk_name="aya-android-${APP_VERSION}.apk"
  local apk_dest="${OUT_DIR}/${apk_name}"
  local stable_apk="${OUT_DIR}/aya-android.apk"
  local apk_src="${FLUTTER_DIR}/build/app/outputs/flutter-apk/app-release.apk"

  if [[ -n "${AYA_KEYSTORE_PATH:-}" || -f "${REPO_ROOT}/keystore.properties" ]]; then
    log "Android release signing config detected."
  else
    warn "No AYA_KEYSTORE_PATH or root keystore.properties found; Gradle will fall back to debug signing."
  fi
  log "Building Android release APK (version ${APP_VERSION})..."

  if [[ "$DRY_RUN" == true ]]; then
    printf '[dry-run] (cd %s && %s build apk --release --dart-define=AYA_API_BASE_URL=%s)\n' \
      "$FLUTTER_DIR" "${FLUTTER_CMD[*]}" "$API_BASE_URL"
    printf '[dry-run] cp %s %s\n' "$apk_src" "$apk_dest"
    printf '[dry-run] cp %s %s\n' "$apk_dest" "$stable_apk"
    return 0
  fi

  (
    cd "$FLUTTER_DIR"
    "${FLUTTER_CMD[@]}" pub get --enforce-lockfile
    "${FLUTTER_CMD[@]}" build apk --release \
      --dart-define="AYA_API_BASE_URL=${API_BASE_URL}"
  )

  [[ -f "$apk_src" ]] || die "Expected Android APK not found at ${apk_src}"

  mkdir -p "$OUT_DIR"
  command cp -f "$apk_src" "$apk_dest"
  command cp -f "$apk_dest" "$stable_apk"
  log "Created ${apk_dest} and ${stable_apk}"
}

build_web() {
  local archive_name="aya-web-${APP_VERSION}.tar.gz"
  local archive_path="${OUT_DIR}/${archive_name}"
  local stable_archive="${OUT_DIR}/aya-web.tar.gz"
  local web_dir="${FLUTTER_DIR}/build/web"
  local dart_define_arg

  if [[ "$WEB_SAME_ORIGIN" == "true" ]]; then
    dart_define_arg="--dart-define=AYA_SAME_ORIGIN=true"
  else
    dart_define_arg="--dart-define=AYA_API_BASE_URL=${API_BASE_URL}"
  fi

  log "Building Web release (version ${APP_VERSION}, ${dart_define_arg})..."

  if [[ "$DRY_RUN" == true ]]; then
    printf '[dry-run] (cd %s && %s build web --release %s)\n' \
      "$FLUTTER_DIR" "${FLUTTER_CMD[*]}" "$dart_define_arg"
    printf '[dry-run] tar -C %s -czf %s .\n' "$web_dir" "$archive_path"
    printf '[dry-run] cp %s %s\n' "$archive_path" "$stable_archive"
    return 0
  fi

  (
    cd "$FLUTTER_DIR"
    "${FLUTTER_CMD[@]}" pub get --enforce-lockfile
    "${FLUTTER_CMD[@]}" build web --release "$dart_define_arg"
  )

  [[ -d "$web_dir" ]] || die "Expected Web build directory not found at ${web_dir}"

  mkdir -p "$OUT_DIR"
  tar -C "$web_dir" -czf "$archive_path" .
  command cp -f "$archive_path" "$stable_archive"
  log "Created ${archive_path} and ${stable_archive}"
}

print_windows_instructions() {
  cat <<EOF
[build-app-releases] Windows (.exe) cannot be built on macOS or Linux.
Flutter's tool rejects 'flutter build windows' on non-Windows hosts:
  "build windows" only supported on Windows hosts.

Windows builds also use MSVC compiler flags in stacks/flutter/windows/CMakeLists.txt
(/W4 /WX /EHsc, _HAS_EXCEPTIONS=0), so Linux Docker + Wine/clang-cl workarounds are
unsupported and fragile.

To build the Windows release .exe zip:
  Option 1 (recommended): Run .github/workflows/release-apps.yml on GitHub Actions
    (uses windows-latest runner with Visual Studio Build Tools).
  Option 2 (Windows host): Run in PowerShell from the repo root:
    cd stacks\\flutter
    flutter pub get --enforce-lockfile
    flutter build windows --release --dart-define=AYA_API_BASE_URL=${API_BASE_URL}
    Compress-Archive -Path build\\windows\\x64\\runner\\Release\\* -DestinationPath ..\\..\\dist\\app-releases\\aya-windows-x64-${APP_VERSION}.zip -Force
    Copy-Item ..\\..\\dist\\app-releases\\aya-windows-x64-${APP_VERSION}.zip ..\\..\\dist\\app-releases\\aya-windows-x64.zip -Force

Unsigned Windows binaries trigger SmartScreen; users click "More info" -> "Run anyway".
EOF
}

write_checksums() {
  if [[ "$DRY_RUN" == true ]]; then
    printf '[dry-run] generate %s/SHA256SUMS.txt\n' "$OUT_DIR"
    return 0
  fi
  [[ -d "$OUT_DIR" ]] || return 0
  local files=()
  while IFS= read -r -d '' f; do
    files+=("$f")
  done < <(find "$OUT_DIR" -maxdepth 1 -type f \( -name 'aya-*.dmg' -o -name 'aya-*.tar.gz' -o -name 'aya-*.apk' -o -name 'aya-*.zip' \) -print0 | sort -z)

  if [[ ${#files[@]} -eq 0 ]]; then
    return 0
  fi

  (
    cd "$OUT_DIR"
    : > SHA256SUMS.txt
    for f in "${files[@]}"; do
      sha256_file "$(basename "$f")" >> SHA256SUMS.txt
    done
  )
  log "Updated ${OUT_DIR}/SHA256SUMS.txt"
}

TARGET=""
while [[ $# -gt 0 ]]; do
  case "$1" in
    --out-dir)
      [[ $# -ge 2 ]] || die "--out-dir requires a value"
      OUT_DIR="$2"
      shift 2
      ;;
    --version)
      [[ $# -ge 2 ]] || die "--version requires a value"
      VERSION_OVERRIDE="$2"
      shift 2
      ;;
    --api-base-url)
      [[ $# -ge 2 ]] || die "--api-base-url requires a value"
      API_BASE_URL="$2"
      shift 2
      ;;
    --web-same-origin)
      [[ $# -ge 2 ]] || die "--web-same-origin requires true or false"
      WEB_SAME_ORIGIN="$2"
      shift 2
      ;;
    --via-docker)
      VIA_DOCKER=true
      shift
      ;;
    --dry-run)
      DRY_RUN=true
      shift
      ;;
    -h|--help)
      usage
      exit 0
      ;;
    macos|linux|android|web|all|windows)
      [[ -z "$TARGET" ]] || die "Specify only one target (got '${TARGET}' and '$1')."
      TARGET="$1"
      shift
      ;;
    *)
      die "Unknown argument: $1 (use --help for usage)"
      ;;
  esac
done

[[ -n "$TARGET" ]] || {
  usage
  exit 1
}

APP_VERSION="${VERSION_OVERRIDE:-$(read_app_version)}"
detect_flutter

case "$TARGET" in
  macos)
    build_macos
    write_checksums
    ;;
  linux)
    build_linux
    write_checksums
    ;;
  android)
    build_android
    write_checksums
    ;;
  web)
    build_web
    write_checksums
    ;;
  windows)
    print_windows_instructions
    exit 1
    ;;
  all)
    if [[ "$(uname -s)" == "Darwin" ]]; then
      build_macos
      if [[ "$VIA_DOCKER" == true ]]; then
        build_linux
      else
        warn "Skipping linux in 'all' on macOS (pass --via-docker to build Linux in Docker)."
      fi
    elif [[ "$(uname -s)" == "Linux" ]]; then
      build_linux
      warn "Skipping macos in 'all' on Linux (macOS builds require a macOS host with Xcode)."
    fi
    build_android
    build_web
    print_windows_instructions
    write_checksums
    ;;
esac
