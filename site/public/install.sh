#!/usr/bin/env sh
set -eu

# Installer for the pre-built Aya CLI binary (`aya`).
# Usage:
#   curl -fsSL https://aya.shamik.app/install.sh | sh
#   # or direct from GitHub:
#   curl -fsSL https://github.com/Shamik07/aya-school/releases/latest/download/install.sh | sh
# Optional env overrides:
#   AYA_VERSION=aya-cli-v0.2.0   Install a specific release tag
#   AYA_INSTALL_DIR=$HOME/.local/bin
#   AYA_REPO=Shamik07/aya-school

REPO="${AYA_REPO:-Shamik07/aya-school}"
INSTALL_DIR="${AYA_INSTALL_DIR:-${HOME}/.local/bin}"
VERSION="${AYA_VERSION:-}"

need_cmd() {
  if ! command -v "$1" >/dev/null 2>&1; then
    echo "error: required command not found: $1" >&2
    exit 1
  fi
}

download() {
  url="$1"
  dest="$2"
  if command -v curl >/dev/null 2>&1; then
    curl -fsSL --proto '=https' --tlsv1.2 "$url" -o "$dest"
  elif command -v wget >/dev/null 2>&1; then
    wget -qO "$dest" --https-only --secure-protocol=TLSv1_2 "$url"
  else
    echo "error: curl or wget is required" >&2
    exit 1
  fi
}

detect_target() {
  os="$(uname -s)"
  arch="$(uname -m)"
  case "${os}:${arch}" in
    Darwin:arm64 | Darwin:aarch64) echo "aarch64-apple-darwin" ;;
    Darwin:x86_64) echo "x86_64-apple-darwin" ;;
    Linux:x86_64 | Linux:amd64) echo "x86_64-unknown-linux-musl" ;;
    Linux:aarch64 | Linux:arm64) echo "aarch64-unknown-linux-musl" ;;
    *)
      echo "error: unsupported platform: ${os}/${arch}" >&2
      exit 1
      ;;
  esac
}

resolve_latest_tag() {
  api_url="https://api.github.com/repos/${REPO}/releases?per_page=100"
  json_tmp="${WORK_DIR}/releases.json"
  download "$api_url" "$json_tmp"
  tag="$(tr ',' '\n' < "$json_tmp" | sed -n 's/.*"tag_name"[[:space:]]*:[[:space:]]*"\(aya-cli-v[^"]*\)".*/\1/p' | head -n 1)"
  if [ -z "$tag" ]; then
    echo "error: could not find an aya-cli-v* release in ${REPO}. Pass AYA_VERSION=aya-cli-vX.Y.Z explicitly." >&2
    exit 1
  fi
  echo "$tag"
}

verify_sha256() {
  archive_name="$1"
  sums_file="$2"
  expected="$(awk -v name="$archive_name" '$2 == name || $2 == "*" name { print $1; exit }' "$sums_file")"
  if [ -z "$expected" ]; then
    echo "error: missing checksum entry for ${archive_name} in SHA256SUMS.txt" >&2
    exit 1
  fi
  if command -v sha256sum >/dev/null 2>&1; then
    actual="$(sha256sum "${WORK_DIR}/${archive_name}" | awk '{ print $1 }')"
  elif command -v shasum >/dev/null 2>&1; then
    actual="$(shasum -a 256 "${WORK_DIR}/${archive_name}" | awk '{ print $1 }')"
  else
    echo "error: sha256sum or shasum is required to verify download integrity" >&2
    exit 1
  fi
  if [ "$actual" != "$expected" ]; then
    echo "error: SHA-256 mismatch for ${archive_name} (expected ${expected}, got ${actual})" >&2
    exit 1
  fi
}

need_cmd tar
WORK_DIR="$(mktemp -d)"
trap 'rm -rf "$WORK_DIR"' EXIT

case "$REPO" in
  *[!A-Za-z0-9._/-]* | */*/* | /* | */ | "")
    echo "error: invalid AYA_REPO (expected owner/repo, got: ${REPO})" >&2
    exit 1
    ;;
  */*) ;;
  *)
    echo "error: invalid AYA_REPO (expected owner/repo, got: ${REPO})" >&2
    exit 1
    ;;
esac

TARGET="$(detect_target)"
if [ -z "$VERSION" ]; then
  VERSION="$(resolve_latest_tag)"
fi

if ! printf '%s\n' "$VERSION" | grep -Eq '^aya-cli-v[0-9]+\.[0-9]+\.[0-9]+(-[A-Za-z0-9._-]+)?$'; then
  echo "error: invalid AYA_VERSION (expected aya-cli-vX.Y.Z, got: ${VERSION})" >&2
  exit 1
fi

ARCHIVE_NAME="aya-${TARGET}.tar.gz"
BASE_URL="https://github.com/${REPO}/releases/download/${VERSION}"

echo "Installing aya (${VERSION}, ${TARGET}) -> ${INSTALL_DIR}/aya"
download "${BASE_URL}/${ARCHIVE_NAME}" "${WORK_DIR}/${ARCHIVE_NAME}"
download "${BASE_URL}/SHA256SUMS.txt" "${WORK_DIR}/SHA256SUMS.txt"
verify_sha256 "$ARCHIVE_NAME" "${WORK_DIR}/SHA256SUMS.txt"

tar -xzf "${WORK_DIR}/${ARCHIVE_NAME}" -C "$WORK_DIR" aya
mkdir -p "$INSTALL_DIR"
tmp_bin="${INSTALL_DIR}/.aya.tmp.$$"
command cp "${WORK_DIR}/aya" "$tmp_bin"
chmod 755 "$tmp_bin"
command mv -f "$tmp_bin" "${INSTALL_DIR}/aya"

echo "Installed: $("${INSTALL_DIR}/aya" --version)"
case ":${PATH}:" in
  *":${INSTALL_DIR}:"*) ;;
  *)
    echo "note: add ${INSTALL_DIR} to your PATH:"
    echo "  export PATH=\"${INSTALL_DIR}:\$PATH\""
    ;;
esac
