#!/usr/bin/env python3
"""Validate bedrock-pack/ and package its contents into a Bedrock-compatible .zip pack.

Minecraft Bedrock requires manifest.json at the root of the archive (not nested
inside a subfolder). This script validates all JSON files, checks manifest UUIDs
and required files, and writes the .zip (plus an optional .mcpack copy).
"""

from __future__ import annotations

import argparse
import json
import re
import sys
import zipfile
from pathlib import Path

UUID_RE = re.compile(
    r"^[0-9a-f]{8}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{12}$"
)

EXCLUDE_NAMES = {"README.md", ".DS_Store", ".gitignore"}
EXCLUDE_DIRS = {"scripts", "dist", "build", "__pycache__"}


def validate_pack(pack_dir: Path) -> dict:
    manifest_path = pack_dir / "manifest.json"
    if not manifest_path.is_file():
        raise SystemExit(f"ERROR: Missing {manifest_path}")

    icon_path = pack_dir / "pack_icon.png"
    if not icon_path.is_file():
        raise SystemExit(f"ERROR: Missing {icon_path}")

    # Validate PNG signature
    with icon_path.open("rb") as f:
        sig = f.read(8)
    if sig != b"\x89PNG\r\n\x1a\n":
        raise SystemExit("ERROR: pack_icon.png is not a valid PNG file")

    # Validate every JSON file in pack (excluding scripts/dist/build)
    json_count = 0
    for path in sorted(pack_dir.rglob("*.json")):
        rel = path.relative_to(pack_dir)
        if any(part in EXCLUDE_DIRS for part in rel.parts):
            continue
        with path.open("r", encoding="utf-8") as f:
            json.load(f)
        json_count += 1

    with manifest_path.open("r", encoding="utf-8") as f:
        manifest = json.load(f)

    if manifest.get("format_version") != 2:
        raise SystemExit("ERROR: manifest.json format_version must be 2")

    header = manifest.get("header") or {}
    modules = manifest.get("modules") or []
    if not modules:
        raise SystemExit("ERROR: manifest.json must define at least one module")

    seen_uuids: set[str] = set()
    for label, entry in [("header", header)] + [
        (f"modules[{i}]", m) for i, m in enumerate(modules)
    ]:
        uid = entry.get("uuid", "")
        if not isinstance(uid, str) or not UUID_RE.match(uid):
            raise SystemExit(f"ERROR: Invalid lowercase UUID in {label}: {uid!r}")
        if uid in seen_uuids:
            raise SystemExit(f"ERROR: Duplicate UUID in manifest.json: {uid}")
        seen_uuids.add(uid)

        ver = entry.get("version")
        if (
            not isinstance(ver, list)
            or len(ver) != 3
            or not all(isinstance(n, int) and n >= 0 for n in ver)
        ):
            raise SystemExit(f"ERROR: Invalid version array in {label}: {ver!r}")

    min_eng = header.get("min_engine_version")
    if (
        not isinstance(min_eng, list)
        or len(min_eng) != 3
        or not all(isinstance(n, int) and n >= 0 for n in min_eng)
    ):
        raise SystemExit(
            f"ERROR: Invalid header.min_engine_version: {min_eng!r}"
        )

    print(
        f"Validated bedrock-pack: {json_count} JSON file(s), "
        f"version={'.'.join(map(str, header['version']))}, "
        f"min_engine_version={'.'.join(map(str, min_eng))}"
    )
    return manifest


def build_zip(pack_dir: Path, out_zip: Path, also_mcpack: bool) -> None:
    out_zip.parent.mkdir(parents=True, exist_ok=True)
    files_added: list[str] = []

    with zipfile.ZipFile(out_zip, "w", compression=zipfile.ZIP_DEFLATED) as zf:
        for path in sorted(pack_dir.rglob("*")):
            if not path.is_file():
                continue
            rel = path.relative_to(pack_dir)
            if rel.name in EXCLUDE_NAMES:
                continue
            if any(part in EXCLUDE_DIRS for part in rel.parts):
                continue
            arcname = rel.as_posix()
            zf.write(path, arcname)
            files_added.append(arcname)

    if "manifest.json" not in files_added:
        raise SystemExit("ERROR: manifest.json missing from archive root!")

    print(f"Built {out_zip} ({len(files_added)} files): {', '.join(files_added)}")

    if also_mcpack:
        mcpack_path = out_zip.with_suffix(".mcpack")
        mcpack_path.write_bytes(out_zip.read_bytes())
        print(f"Copied {mcpack_path}")


def main() -> int:
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument(
        "--pack-dir",
        type=Path,
        default=Path(__file__).resolve().parent.parent,
        help="Path to bedrock-pack directory",
    )
    parser.add_argument(
        "--output",
        type=Path,
        default=None,
        help="Output .zip path (defaults to dist/JavaBedrockCrossConnection-BedrockPack-<ver>.zip)",
    )
    parser.add_argument(
        "--mcpack",
        action="store_true",
        help="Also emit an identical .mcpack copy alongside the .zip",
    )
    args = parser.parse_args()

    manifest = validate_pack(args.pack_dir)
    version = ".".join(map(str, manifest["header"]["version"]))
    output = args.output or (
        args.pack_dir
        / "dist"
        / f"JavaBedrockCrossConnection-BedrockPack-{version}.zip"
    )
    build_zip(args.pack_dir, output, args.mcpack)
    return 0


if __name__ == "__main__":
    sys.exit(main())
