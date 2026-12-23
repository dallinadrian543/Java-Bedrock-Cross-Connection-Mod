#!/usr/bin/env bash
set -euo pipefail

ROOT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
GITMODULES="$ROOT_DIR/.gitmodules"

if [ ! -f "$GITMODULES" ]; then
  echo "No .gitmodules file found at $GITMODULES"
  exit 1
fi

git config -f "$GITMODULES" --get-regexp '^submodule\..*\.path$' | while read -r key rel_path; do
  name="${key#submodule.}"
  name="${name%.path}"
  url="$(git config -f "$GITMODULES" --get "submodule.$name.url")"
  branch="$(git config -f "$GITMODULES" --get "submodule.$name.branch" || true)"
  target="$ROOT_DIR/$rel_path"

  if [ -e "$target/.git" ]; then
    echo "Updating nested submodules: $rel_path"
    git -C "$target" submodule update --init --recursive --depth 1
  else
    echo "Cloning $rel_path from $url${branch:+ (branch: $branch)}"
    rm -rf "$target"
    mkdir -p "$(dirname "$target")"
    if [ -n "$branch" ]; then
      git clone --depth 1 --branch "$branch" --recurse-submodules --shallow-submodules "$url" "$target"
    else
      git clone --depth 1 --recurse-submodules --shallow-submodules "$url" "$target"
    fi
  fi
done

bash "$ROOT_DIR/scripts/apply_patches.sh"
