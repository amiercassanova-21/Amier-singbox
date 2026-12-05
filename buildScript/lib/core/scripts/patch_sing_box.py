#!/usr/bin/env python3
"""Apply MeowBox compatibility edits to upstream sing-box Go sources."""

import sys
from pathlib import Path


def patch_box_go(repo_dir: Path) -> bool:
    path = repo_dir / "box.go"
    text = path.read_text(encoding="utf-8")
    old = "experimentalOptions.CacheFile.Enabled || options.PlatformLogWriter != nil"
    new = "experimentalOptions.CacheFile.Enabled"
    if old in text:
        path.write_text(text.replace(old, new), encoding="utf-8")
        print(f"  -> patched {path.name}")
        return True
    return False


def patch_default_dialer(repo_dir: Path) -> bool:
    path = repo_dir / "common/dialer/default.go"
    orig = path.read_text(encoding="utf-8")
    text = orig

    if "var DoNotSelectInterface" not in text:
        marker = "\nvar (\n"
        if marker not in text:
            raise RuntimeError(f"Expected 'var (' block in {path}")
        text = text.replace(marker, "\nvar DoNotSelectInterface = false\n\nvar (\n", 1)

    if "DoNotSelectInterface ||" not in text:
        v1 = "if d.networkStrategy == nil || !d.canUseNetworkStrategy.Load() {"
        v2 = "if d.networkStrategy == nil {"
        if v1 in text:
            text = text.replace(
                v1,
                "if DoNotSelectInterface || d.networkStrategy == nil || !d.canUseNetworkStrategy.Load() {",
            )
        elif v2 in text:
            text = text.replace(
                v2,
                "if DoNotSelectInterface || d.networkStrategy == nil {",
            )

    if text != orig:
        path.write_text(text, encoding="utf-8")
        print("  -> patched common/dialer/default.go")
        return True
    return False


def main() -> int:
    repo_dir = Path(sys.argv[1]) if len(sys.argv) > 1 else Path(".")
    patch_box_go(repo_dir)
    patch_default_dialer(repo_dir)
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
