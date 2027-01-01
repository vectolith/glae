#!/usr/bin/env python3
"""Temporary quality-pass applier: writes payload files and edits, adds the shared scaled-font
modifier, converts legacy Apple font sizes, then refreshes docs. Removes itself."""
import base64
import glob
import json
import pathlib
import re
import sys
import zlib

ROOT = pathlib.Path(__file__).resolve().parent.parent
APP = ROOT / "apple" / "Sources" / "VectolithUIUX"


def split_top(s):
    out, depth, cur = [], 0, ""
    for c in s:
        if c in "([{":
            depth += 1
        elif c in ")]}":
            depth -= 1
        if c == "," and depth == 0:
            out.append(cur)
            cur = ""
        else:
            cur += c
    if cur.strip():
        out.append(cur)
    return out


_SIMPLE = re.compile(r"^[0-9.\s+\-*/()]*$")


def simple(expr):
    e = re.sub(r"VLTypography\.\w+", "1", expr)
    e = re.sub(r"VLIcon\.\w+", "1", e)
    return bool(_SIMPLE.match(e)) and any(ch.isdigit() for ch in e)


def convert_fonts(text):
    out, i, n, count = [], 0, len(text), 0
    needle = ".font(.system(size:"
    while True:
        j = text.find(needle, i)
        if j < 0:
            out.append(text[i:])
            break
        out.append(text[i:j])
        k = j + len(needle)
        depth, m = 2, k
        while m < n and depth > 0:
            if text[m] == "(":
                depth += 1
            elif text[m] == ")":
                depth -= 1
            m += 1
        call = text[j:m]
        inner = text[k:m - 2]
        args = [a.strip() for a in split_top(inner)]
        size = args[0]
        rest = args[1:]
        if simple(size) and all(a.startswith("weight:") or a.startswith("design:") for a in rest):
            out.append(".vlFont(" + size + "".join(", " + r for r in rest) + ")")
            count += 1
        else:
            out.append(call)
        i = m
    return "".join(out), count


def add_import(text, imports):
    lines = text.split("\n")
    for imp in imports:
        if imp in lines:
            continue
        idx = None
        for i, l in enumerate(lines):
            if l.startswith("import androidx.compose.ui.Modifier"):
                idx = i
                break
        if idx is None:
            for i, l in enumerate(lines):
                if l.startswith("import androidx.compose"):
                    idx = i
        if idx is None:
            idx = 1
        lines.insert(idx + 1, imp)
    return "\n".join(lines)


def main():
    parts = sorted(glob.glob(str(ROOT / "tools" / "_batch_*.part")))
    if not parts:
        print("no batch payload")
        return 1
    blob = "".join(pathlib.Path(p).read_text(encoding="utf-8").strip() for p in parts)
    data = json.loads(zlib.decompress(base64.b64decode(blob)).decode("utf-8"))
    for rel, content in data.get("files", {}).items():
        target = ROOT / rel
        target.parent.mkdir(parents=True, exist_ok=True)
        target.write_text(content, encoding="utf-8")
    theme = APP / "VLTheme.swift"
    t = theme.read_text()
    if "struct VLFontModifier" not in t:
        theme.write_text(t.rstrip("\n") + "\n" + data["theme"])
    total, files = 0, 0
    for p in sorted(APP.glob("VL*.swift")):
        new, c = convert_fonts(p.read_text())
        if c:
            p.write_text(new)
            total += c
            files += 1
    touched = set()
    for rel, old, new in data.get("edits", []):
        p = ROOT / rel
        s = p.read_text()
        assert s.count(old) == 1, (rel, old[:60])
        p.write_text(s.replace(old, new, 1))
        touched.add(rel)
    for rel, imports in data.get("imports", {}).items():
        p = ROOT / rel
        p.write_text(add_import(p.read_text(), imports))
    s = json.loads((ROOT / "specs" / "showcase" / "samples.json").read_text())
    groups = s["groups"]
    count = sum(len(g["components"]) for g in groups)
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
    r = re.sub(r"components-\d+-", f"components-{count}-", r)
    r = re.sub(r"^\d+ components(,\s)", f"{count} components\\1", r, count=1, flags=re.M)
    r = re.sub(r"Current version: [0-9.]+", f"Current version: {version}", r)
    rp.write_text(r)
    pp = ROOT / "assets" / "preview.html"
    pv = pp.read_text()
    pv = re.sub(r"\d+ components", f"{count} components", pv)
    pv = re.sub(r'id="version">[0-9.]+', f'id="version">{version}', pv)
    pp.write_text(pv)
    tp = ROOT / "apple" / "Tests" / "VectolithUIUXTests" / "VLContractTests.swift"
    tp.write_text(re.sub(r"XCTAssertEqual\(types\.count, \d+\)", f"XCTAssertEqual(types.count, {count})", tp.read_text()))
    for p in parts:
        pathlib.Path(p).unlink()
    pathlib.Path(__file__).unlink()
    print("quality pass applied:", total, "fonts in", files, "files;", len(touched), "accessibility files;", count, "components")


if __name__ == "__main__":
    sys.exit(main())
