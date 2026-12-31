#!/usr/bin/env python3
"""Every component spec must be implemented by both the Apple and Android packages
and the two public APIs must match the spec contract parameter for parameter.

Checks adapter entries and files, the VL<Name> declarations, the Apple contract
tests and the Android Gradle module, then compares names, order, canonical types,
required/optional defaults, callback naming and documented Binding/value+callback
idioms against the spec's api block.
"""
import json
import pathlib
import re
import sys

sys.dont_write_bytecode = True

ROOT = pathlib.Path(__file__).resolve().parent.parent
sys.path.insert(0, str(ROOT / "tools"))
import parity_lib as P  # noqa: E402

SPECS = ROOT / "specs" / "components"
ADAPTERS = {"apple": ROOT / "apple", "android": ROOT / "android"}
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

    sources = P.load_sources()
    checked = 0
    for path in sorted(SPECS.glob("*.json")):
        spec = json.loads(path.read_text())
        name = spec["name"]
        checked += 1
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
            pattern = rf"struct\s+VL{re.escape(name)}\b" if platform == "apple" else rf"fun\s+VL{re.escape(name)}\b"
            if not re.search(pattern, text):
                errors.append(f"{name}: {platform} file {entry} does not declare VL{name}")
        if f"VL{name}.self" not in apple_tests:
            errors.append(f"{name}: missing from apple contract tests")
        data = sources.get(name)
        if data is None:
            errors.append(f"{name}: source mapping missing from adapter")
            continue
        api, errs = P.analyse(name, data)
        errors.extend(f"{name}: {e}" for e in errs)
        if api is None:
            continue
        if "api" not in spec:
            errors.append(f"{name}: spec is missing api block (run tools/gen_api_specs.py)")
        elif spec["api"] != api:
            errors.append(f"{name}: spec api block does not match the Swift/Compose sources (run tools/gen_api_specs.py)")
        expected_names = [p["name"] for p in api["params"]]
        for platform, adapter in adapters.items():
            declared = adapter.get("api", {}).get(name)
            if declared != expected_names:
                errors.append(f"{name}: {platform} adapter api map does not match spec params")

    if errors:
        print("\n".join(errors))
        return 1
    print(f"ok: apple and android match the spec api contract for {checked} components (names, order, types, defaults, callbacks)")
    return 0


if __name__ == "__main__":
    sys.exit(main())
