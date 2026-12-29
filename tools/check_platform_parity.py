#!/usr/bin/env python3
"""Every component spec must be implemented by both the Apple and Android packages.

Checks the adapter entry exists, the file exists, the file declares the matching
`VL<Name>` view/composable, the Apple test target covers the type, and the
Android Gradle module is present so the sources can actually be consumed.
"""
import json
import pathlib
import re
import sys

ROOT = pathlib.Path(__file__).resolve().parent.parent
SPECS = ROOT / "specs" / "components"
ADAPTERS = {
    "apple": ROOT / "apple",
    "android": ROOT / "android",
}
APPLE_TESTS = ROOT / "apple" / "Tests" / "VectolithUIUXTests" / "VLContractTests.swift"
ANDROID_MODULE = [
    ROOT / "android" / "build.gradle.kts",
    ROOT / "android" / "settings.gradle.kts",
]


def main():
    errors = []
    adapters = {name: json.loads((p / "adapter.json").read_text()) for name, p in ADAPTERS.items()}
    apple_tests = APPLE_TESTS.read_text() if APPLE_TESTS.exists() else ""
    if not APPLE_TESTS.exists():
        errors.append(f"apple tests missing ({APPLE_TESTS.relative_to(ROOT)})")
    for path in ANDROID_MODULE:
        if not path.exists():
            errors.append(f"android module file missing ({path.relative_to(ROOT)})")
    for path in sorted(SPECS.glob("*.json")):
        spec = json.loads(path.read_text())
        name = spec["name"]
        for platform, adapter in adapters.items():
            entry = adapter["components"].get(name)
            if not entry:
                errors.append(f"{name}: not implemented on {platform}")
                continue
            target = ADAPTERS[platform] / entry
            if not target.exists():
                errors.append(f"{name}: {platform} file missing ({entry})")
                continue
            text = target.read_text()
            if platform == "apple":
                pattern = rf"struct\s+VL{re.escape(name)}\b"
            else:
                pattern = rf"fun\s+VL{re.escape(name)}\b"
            if not re.search(pattern, text):
                errors.append(f"{name}: {platform} file {entry} does not declare VL{name}")
        if f"VL{name}.self" not in apple_tests:
            errors.append(f"{name}: missing from apple contract tests")
    if errors:
        print("\n".join(errors))
        return 1
    print("ok: apple and android implement and declare every component spec")
    return 0


if __name__ == "__main__":
    sys.exit(main())
