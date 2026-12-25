#!/usr/bin/env bash
# Safe, dry-run-by-default sync helper from private Aya repo to a checked-out public aya-school clone.
# Usage:
#   ./scripts/sync-public.sh /path/to/aya-school-clone           # dry-run (default)
#   ./scripts/sync-public.sh /path/to/aya-school-clone --apply   # copy allowed tracked files
set -euo pipefail

DEST="${1:-}"
APPLY="${2:-}"

if [[ -z "$DEST" || ! -d "$DEST/.git" ]]; then
  echo "Usage: $0 <path-to-aya-school-git-clone> [--apply]" >&2
  exit 2
fi

SRC="$(git rev-parse --show-toplevel)"
RSYNC_FLAGS=(-av --delete --itemize-changes)
if [[ "$APPLY" != "--apply" ]]; then
  RSYNC_FLAGS+=(--dry-run)
  echo "[sync-public] DRY RUN — pass --apply to copy files."
fi

# Never export private infrastructure, launch prep, historical audits, archives, keys, or secrets.
rsync "${RSYNC_FLAGS[@]}" \
  --exclude='.git/' \
  --exclude='.env' \
  --exclude='.env.local' \
  --exclude='*.pem' \
  --exclude='*.ppk' \
  --exclude='*.jks' \
  --exclude='*.keystore' \
  --exclude='keystore.properties' \
  --exclude='google-services.json' \
  --exclude='legacy/' \
  --exclude='Aya photos/' \
  --exclude='deploy/sarthak-arm/' \
  --exclude='docs/launch/' \
  --exclude='docs/audit/' \
  --exclude='docs/project/TRACKER.md' \
  --exclude='marketing/screenshots/' \
  --exclude='.github/workflows/' \
  --exclude='scripts/release-macos.sh' \
  --exclude='node_modules/' \
  --exclude='vendor/' \
  --exclude='build/' \
  --exclude='.dart_tool/' \
  --exclude='.wrangler/' \
  "$SRC/" "$DEST/"

echo "[sync-public] Done. Next: review 'git -C $DEST diff', run 'gitleaks detect --no-git --source $DEST --redact', and run make check-*."
