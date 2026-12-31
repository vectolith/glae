#!/usr/bin/env python3
"""Refresh the API contract block in every component spec, the adapter API maps,
the component schema, the parity note in CONTRIBUTING.md and the contract test
for the shared supporting item models.  Run after any Swift/Kotlin signature
change, then run tools/check_platform_parity.py."""
import json
import pathlib
import sys

sys.dont_write_bytecode = True

ROOT = pathlib.Path(__file__).resolve().parent.parent
sys.path.insert(0, str(ROOT / "tools"))
import parity_lib as P  # noqa: E402

CONTRIBUTING = ROOT / "CONTRIBUTING.md"
APPLE_TESTS = ROOT / "apple" / "Tests" / "VectolithUIUXTests" / "VLContractTests.swift"
SCHEMA = ROOT / "specs" / "schemas" / "component.schema.json"

PARITY_SECTION = """## API parity

Every component keeps one API across SwiftUI and Compose. Each spec carries an `api.params` list that is the contract: parameter names, order, canonical types, required/optional state, defaults and callback names must match on both platforms. `tools/check_platform_parity.py` rebuilds that list from the sources and fails CI on any drift.

- Swift closure labels and Compose callback parameters use the same `onX` names (`onTap`, `onSelect`, `onChange`). Content closures (`content`, `leading`, `trailing`, `sidebar`, `detail`, `bar`) are exempt.
- SwiftUI uses `Binding<T>` where Compose takes a value plus a callback. That is the one intentional idiom difference: the spec entry carries `"binding": true` and names the Compose callback in `"onChange"` (or the Swift parameter in `"apple"` when the names differ). Modal presentation bindings (`isPresented`) map to the Compose dismiss callback named in `"android"`.
- Platform-only parameters are listed under `api.platformOnly`; Android's explicit `enabled` parameter and `PullToRefresh.state` are the only current entries.
- Shared enum / value types use a nested Swift enum or a top-level `VL…` type on each platform; the canonical type is recorded in the spec.
- `python3 tools/gen_api_specs.py` refreshes every spec `api` block, both adapter `api` maps and this contract from the sources.

"""


def main():
    src = P.load_sources()
    errors = []
    apis = {}
    for name, data in src.items():
        api, errs = P.analyse(name, data)
        if errs:
            errors.extend(f"{name}: {e}" for e in errs)
            continue
        apis[name] = api
        spec = dict(data["spec"])
        spec["api"] = api
        data["spec_path"].write_text(json.dumps(spec, ensure_ascii=False, separators=(",", ":")) + "\n")
    if errors:
        print("\n".join(errors))
        return 1

    for path in (P.APPLE_ADAPTER, P.ANDROID_ADAPTER):
        adapter = json.loads(path.read_text())
        adapter["api"] = {name: [p["name"] for p in apis[name]["params"]] for name in sorted(apis)}
        path.write_text(json.dumps(adapter, ensure_ascii=False, indent=4) + "\n")

    schema = json.loads(SCHEMA.read_text())
    schema["properties"]["api"] = {
        "type": "object",
        "required": ["params"],
        "properties": {
            "params": {
                "type": "array",
                "items": {
                    "type": "object",
                    "required": ["name", "type", "required"],
                    "properties": {
                        "name": {"type": "string"},
                        "type": {"type": "string"},
                        "required": {"type": "boolean"},
                        "default": {},
                        "apple": {"type": "string"},
                        "android": {"type": "string"},
                        "onChange": {"type": "string"},
                        "binding": {"type": "boolean"},
                    },
                },
            },
            "notes": {"type": "array", "items": {"type": "string"}},
            "platformOnly": {
                "type": "object",
                "properties": {
                    "apple": {"type": "array", "items": {"type": "object"}},
                    "android": {"type": "array", "items": {"type": "object"}},
                },
            },
        },
    }
    SCHEMA.write_text(json.dumps(schema, ensure_ascii=False, indent=2) + "\n")

    doc = CONTRIBUTING.read_text()
    if "## API parity" not in doc:
        doc = doc.replace("## Checks", PARITY_SECTION + "## Checks", 1)
        CONTRIBUTING.write_text(doc)
    else:
        start = doc.index("## API parity")
        end = doc.index("## Checks", start)
        CONTRIBUTING.write_text(doc[:start] + PARITY_SECTION + doc[end:])

    tests = APPLE_TESTS.read_text()
    if 'VLIconGridItem(name: "terminal", icon: .terminal)' not in tests:
        marker = "        _ = VLEmptyState(reason: .noResults, message: \"No results\")\n"
        addition = (
            marker
            + "        _ = VLIconGridItem(name: \"terminal\", icon: .terminal)\n"
            + "        _ = VLNavItem(id: \"home\", title: \"Home\", icon: .home)\n"
        )
        if marker not in tests:
            print("contract tests: representative section not found")
            return 1
        tests = tests.replace(marker, addition, 1)
        APPLE_TESTS.write_text(tests)
    print(f"ok: refreshed api contract for {len(apis)} components")
    return 0


if __name__ == "__main__":
    sys.exit(main())
