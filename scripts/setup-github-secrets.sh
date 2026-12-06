#!/usr/bin/env bash
set -euo pipefail

# Mengunggah konfigurasi Firebase (app/google-services.json) dan debug keystore
# ke GitHub Actions Secrets secara otomatis menggunakan GitHub CLI (gh).
#
# Prasyarat:
#   1. Sudah login GitHub CLI: gh auth login
#   2. Jalankan dari root project (atau di dalam folder project yang punya app/google-services.json)
#
# Pemakaian:
#   bash scripts/setup-github-secrets.sh [owner/repo]

REPO_ARG="${1:-}"

if ! command -v gh >/dev/null 2>&1; then
  echo "Error: GitHub CLI (gh) belum terpasang. Pasang dari https://cli.github.com/"
  exit 1
fi

if [ ! -f "app/google-services.json" ]; then
  echo "Error: File app/google-services.json tidak ditemukan di direktori saat ini."
  exit 1
fi

GH_REPO_FLAG=()
if [ -n "$REPO_ARG" ]; then
  GH_REPO_FLAG=(--repo "$REPO_ARG")
fi

echo "Mengunggah GOOGLE_SERVICES_JSON dan GOOGLE_SERVICES_JSON_BASE64..."
gh secret set GOOGLE_SERVICES_JSON "${GH_REPO_FLAG[@]}" < app/google-services.json

if command -v base64 >/dev/null 2>&1; then
  GS_B64="$(base64 < app/google-services.json | tr -d '\r\n')"
  printf '%s' "$GS_B64" | gh secret set GOOGLE_SERVICES_JSON_BASE64 "${GH_REPO_FLAG[@]}"
fi

if [ -f "debug.keystore.base64" ]; then
  echo "Mengunggah DEBUG_KEYSTORE_BASE64..."
  tr -d '[:space:]' < debug.keystore.base64 | gh secret set DEBUG_KEYSTORE_BASE64 "${GH_REPO_FLAG[@]}"
fi

echo "Selesai! Secret GitHub berhasil diperbarui."
echo "Jalankan ulang workflow 'Android APK Build' di tab Actions atau push commit baru."
