#!/usr/bin/env python3
"""Temporary batch applier: writes the new component files, showcase sample, CSS and JS
from tools/_batch_*.part, then refreshes docs and contract test counts. Removes itself."""
import base64
import glob
import json
import pathlib
import re
import sys
import zlib

ROOT = pathlib.Path(__file__).resolve().parent.parent


def main():
    parts = sorted(glob.glob(str(ROOT / "tools" / "_batch_*.part")))
    if not parts:
        print("no batch payload")
        return 1
    blob = "".join(pathlib.Path(p).read_text(encoding="utf-8").strip() for p in parts)
    data = json.loads(zlib.decompress(base64.b64decode(blob)).decode("utf-8"))
    for rel, content in data["files"].items():
        target = ROOT / rel
        target.parent.mkdir(parents=True, exist_ok=True)
        target.write_text(content, encoding="utf-8")
    for plat, adapter_rel in (("apple", "apple/adapter.json"), ("android", "android/adapter.json")):
        adapter = json.loads((ROOT / adapter_rel).read_text())
        for name, entry in data["adapters"].items():
            adapter["components"][name] = entry[plat]
        (ROOT / adapter_rel).write_text(json.dumps(adapter, ensure_ascii=False, indent=4) + "\n")
    sp = ROOT / "specs" / "showcase" / "samples.json"
    s = json.loads(sp.read_text())
    for item in data["samples"]:
        for g in s["groups"]:
            if g["name"] == item["group"]:
                g["components"] = [c for c in g["components"] if c["name"] != item["name"]]
                g["components"].append({"name": item["name"], "html": item["html"]})
    sp.write_text(json.dumps(s, indent=1, ensure_ascii=False) + "\n")
    cp = ROOT / "assets" / "showcase.css"
    css = cp.read_text()
    if data["css"].strip() and data["css"].strip() not in css:
        cp.write_text(css.rstrip("\n") + "\n" + data["css"].strip("\n") + "\n")
    jp = ROOT / "assets" / "showcase.js"
    js = jp.read_text()
    if data["js"].strip() and data["js"].strip() not in js:
        marker = "\n\n  render();\n  wirePageFeatures();"
        assert marker in js
        jp.write_text(js.replace(marker, "\n" + data["js"].strip("\n") + "\n" + marker, 1))
    tp = ROOT / "apple" / "Tests" / "VectolithUIUXTests" / "VLContractTests.swift"
    t = tp.read_text()
    marker = "        ]\n        XCTAssertEqual(types.count"
    add = "".join(f"        VL{n}.self,\n" for n in data["tests"] if f"VL{n}.self," not in t)
    if add:
        assert marker in t
        tp.write_text(t.replace(marker, add + marker, 1))
    ch = ROOT / "CHANGELOG.md"
    ct = ch.read_text()
    if data["changelog"].strip() and data["changelog"].strip() not in ct:
        m = "## [Unreleased]\n\n### Added\n\n"
        assert m in ct
        ch.write_text(ct.replace(m, m + data["changelog"].strip() + "\n", 1))
    groups = s["groups"]
    total = sum(len(g["components"]) for g in groups)
    docp = ROOT / "CONTRIBUTING.md"
    doc = docp.read_text()
    rows = ["| Group | Count | Components |", "| --- | --- | --- |"]
    for g in groups:
        rows.append("| " + g["name"] + " | " + str(len(g["components"])) + " | " + ", ".join(c["name"] for c in g["components"]) + " |")
    start = doc.index("| Group | Count | Components |")
    end = doc.index("\n\n## Adding a component", start)
    docp.write_text(doc[:start] + "\n".join(rows) + doc[end:])
    version = (ROOT / "VERSION").read_text(encoding="utf-8").strip()
    rp = ROOT / "README.md"
    r = rp.read_text()
    r = re.sub(r"components-\d+-", f"components-{total}-", r)
    r = re.sub(r"^\d+ components(,\s)", f"{total} components\\1", r, count=1, flags=re.M)
    r = re.sub(r"Current version: [0-9.]+", f"Current version: {version}", r)
    rp.write_text(r)
    pp = ROOT / "assets" / "preview.html"
    pv = pp.read_text()
    pv = re.sub(r"\d+ components", f"{total} components", pv)
    pv = re.sub(r'id="version">[0-9.]+', f'id="version">{version}', pv)
    pp.write_text(pv)
    c = tp.read_text()
    c = re.sub(r"XCTAssertEqual\(types\.count, \d+\)", f"XCTAssertEqual(types.count, {total})", c)
    tp.write_text(c)
    for p in parts:
        pathlib.Path(p).unlink()
    pathlib.Path(__file__).unlink()
    print("applied", len(data["files"]), "files;", total, "components")
    return 0


if __name__ == "__main__":
    sys.exit(main())
