#!/usr/bin/env bash
set -euo pipefail

ROOT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
PATCH_DIR="$ROOT_DIR/patches"

if [ ! -d "$PATCH_DIR" ]; then
  echo "No patches directory found at $PATCH_DIR"
  exit 0
fi

for patch_file in "$PATCH_DIR"/*.patch; do
  [ -f "$patch_file" ] || continue
  module_name="$(basename "$patch_file" .patch)"
  module_dir="$ROOT_DIR/modules/$module_name"

  if [ ! -d "$module_dir" ]; then
    echo "Skipping $module_name (module directory not present)"
    continue
  fi

  if git -C "$module_dir" apply --reverse --check "$patch_file" 2>/dev/null; then
    echo "Already applied: $module_name"
  else
    echo "Applying patch: $module_name"
    git -C "$module_dir" apply --whitespace=nowarn "$patch_file"
  fi
done
