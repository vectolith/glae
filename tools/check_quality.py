#!/usr/bin/env python3
"""Source-quality guards for GLÆ.

Checks the rules that used to be verified only by reading the code:

- repo hygiene: every platform source file is mapped in an adapter or is a known
  shared helper, spec file names match component names, no stray caches or empty files
- colour roles: no literal colours, no hand-built Material backdrops, no unguarded
  UIKit-only APIs (the Swift package targets iOS 26 and macOS 26)
- icons: every icon on both platforms comes from the shared map in specs/icons/icons.json
  (raw SF Symbol names must be symbols the map knows, Compose uses only VLIcons)
- placeholder glyphs: no text glyphs used as icons in the platform sources
- touch targets: no Compose clickable control sized under 44dp in its own modifier chain
- showcase and docs: every CSS variable used is defined, every theme role has a CSS
  variable in the default and example themes, and the counts in preview.html, README,
  CONTRIBUTING and VERSION match the generated showcase data
"""
import json
import pathlib
import re
import sys

ROOT = pathlib.Path(__file__).resolve().parent.parent
SPECS = ROOT / "specs" / "components"
APPLE_DIR = ROOT / "apple" / "Sources" / "VectolithUIUX"
ANDROID_DIR = ROOT / "android" / "src" / "main" / "kotlin" / "com" / "vectolith" / "uiux"
SHARED_APPLE = {"VLTheme.swift", "VLSymbol.swift", "VLGlass.swift", "VLPressableStyle.swift", "VLSVGPath.swift", "VLClipboard.swift"}
SHARED_ANDROID = {"Theme.kt", "Icons.kt", "VLSpinner.kt"}
PLACEHOLDER_GLYPHS = "✓★☆✕✗⌫◉▣⧉↗›‹▾▴▶▼◇●↑↓≡⌕↺◫▤∸☎✚◐☰⚠❚○▸⌃⌄−"
GLYPH_ALLOWED_FILES = {"VLStickerPicker.swift", "StickerPicker.kt"}  # the sticker set is content, not icons
SYSTEM_GEOMETRY = {("VLTooltip.swift", "arrowtriangle.down.fill")}  # tooltip pointer tail
CSS_PROPERTY_ALLOWLIST = {"--p"}  # set inline by the slider samples


LEGACY_SPEC_FILES = {"jsonviewer.component.json": "JSONViewer", "webview-frame.component.json": "WebViewFrame"}


def kebab(name):
    s = re.sub(r"(?<=[A-Z])(?=[A-Z][a-z])", "-", name)
    s = re.sub(r"(?<=[a-z0-9])(?=[A-Z])", "-", s)
    return s.lower()


def in_string(text, pos):
    line_start = text.rfind("\n", 0, pos) + 1
    return text[line_start:pos].count('"') % 2 == 1


def main():
    errors = []
    specs = {}
    for path in sorted(SPECS.glob("*.json")):
        spec = json.loads(path.read_text(encoding="utf-8"))
        name = spec["name"]
        if path.name != f"{kebab(name)}.component.json" and LEGACY_SPEC_FILES.get(path.name) != name:
            errors.append(f"{path.name}: file name does not match component {name}")
        if name in specs:
            errors.append(f"{path.name}: duplicate component name {name}")
        specs[name] = spec

    apple_adapter = json.loads((ROOT / "apple" / "adapter.json").read_text(encoding="utf-8"))["components"]
    android_adapter = json.loads((ROOT / "android" / "adapter.json").read_text(encoding="utf-8"))["components"]

    apple_files = sorted(APPLE_DIR.glob("*.swift"))
    android_files = sorted(ANDROID_DIR.glob("*.kt"))

    # --- repo hygiene -------------------------------------------------------
    mapped_apple = {pathlib.Path(p).name for p in apple_adapter.values()}
    mapped_android = {pathlib.Path(p).name for p in android_adapter.values()}
    for path in apple_files:
        if path.name not in mapped_apple and path.name not in SHARED_APPLE:
            errors.append(f"stray Apple source {path.name}: map it in apple/adapter.json or add it to the shared helpers")
    for path in android_files:
        if path.name not in mapped_android and path.name not in SHARED_ANDROID:
            errors.append(f"stray Android source {path.name}: map it in android/adapter.json or add it to the shared helpers")
    for path in ROOT.rglob("*"):
        if ".git" in path.parts or "__pycache__" in path.parts:
            continue
        if path.is_file() and path.suffix in (".pyc", ".pyo"):
            errors.append(f"stray bytecode file committed: {path.relative_to(ROOT)}")
        if path.is_file() and path.stat().st_size == 0:
            errors.append(f"empty file committed: {path.relative_to(ROOT)}")

    icons_json = json.loads((ROOT / "specs" / "icons" / "icons.json").read_text(encoding="utf-8"))
    icon_names = set(icons_json["icons"])
    sf_names = {entry["sf"] for entry in icons_json["icons"].values()}

    vlsymbol_text = (APPLE_DIR / "VLSymbol.swift").read_text(encoding="utf-8")
    symbol_cases = set(re.findall(r"case\s+`?(\w+)`?\s*=", vlsymbol_text))

    # --- colours, materials, platform APIs ---------------------------------
    for path in apple_files:
        text = path.read_text(encoding="utf-8")
        if path.name != "VLTheme.swift":
            for m in re.finditer(r"\bColor\.(white|black)\b|Color\((?:red|hex|hsb):|\bUIColor\b", text):
                if in_string(text, m.start()):
                    continue
                line = text[: m.start()].count("\n") + 1
                errors.append(f"{path.name}:{line}: literal colour {m.group(0)}; use a VLTheme role")
            for m in re.finditer(r"\.(?:ultraThin|thin|regular|thick)Material\b", text):
                line = text[: m.start()].count("\n") + 1
                errors.append(f"{path.name}:{line}: hand-built Material backdrop; use native glassEffect/VLGlassSurface")
        if path.name != "VLClipboard.swift":
            for m in re.finditer(r"\b(?:UIPasteboard|UIImage|UIColor|UIApplication|UIDevice)\b", text):
                line = text[: m.start()].count("\n") + 1
                errors.append(f"{path.name}:{line}: UIKit-only API {m.group(0)}; guard it or use the cross-platform helper")
        if "UI" in path.name and "UIKit" in text and "#if" not in text:
            errors.append(f"{path.name}: UIKit import without a platform guard")

    for path in android_files:
        text = path.read_text(encoding="utf-8")
        if path.name != "Theme.kt":
            for m in re.finditer(r"Color\(0x[0-9A-Fa-f]+\)", text):
                line = text[: m.start()].count("\n") + 1
                errors.append(f"{path.name}:{line}: literal colour {m.group(0)}; use a VLTheme role")
            for m in re.finditer(r"\bColor\.(White|Black|Red|Green|Blue|Gray|Yellow)\b", text):
                line = text[: m.start()].count("\n") + 1
                if path.name == "BrandMark.kt" and "SolidColor(Color.Black)" in text.splitlines()[line - 1]:
                    continue  # base fill of the shared brand vector, tinted with the theme ink at draw time
                errors.append(f"{path.name}:{line}: literal colour {m.group(0)}; use a VLTheme role")
        for m in re.finditer(r"import androidx\.compose\.material3\.(Button|OutlinedButton|TextButton|Card|TextField|OutlinedTextField|Switch|Checkbox|RadioButton|Slider|AlertDialog|ModalBottomSheet|CircularProgressIndicator|LinearProgressIndicator|Badge|Divider|HorizontalDivider|VerticalDivider|Snackbar|TooltipBox|DropdownMenu|Surface)\b", text):
            errors.append(f"{path.name}: Material look-alike import {m.group(1)}; use a VL composable or VLSpinner")
        if path.name != "Icons.kt":
            for m in re.finditer(r"Icons\.(?:Filled|Rounded|Default|Outlined)\.", text):
                line = text[: m.start()].count("\n") + 1
                errors.append(f"{path.name}:{line}: direct Material icon; use VLIcons from the shared map")

    # --- icons from the shared map -----------------------------------------
    for path in apple_files:
        text = path.read_text(encoding="utf-8")
        for m in re.finditer(r'Image\(systemName:\s*"([^"]+)"', text):
            if (path.name, m.group(1)) in SYSTEM_GEOMETRY:
                continue
            if m.group(1) not in sf_names:
                line = text[: m.start()].count("\n") + 1
                errors.append(f"{path.name}:{line}: SF Symbol {m.group(1)!r} is not in specs/icons/icons.json")
        if path.name != "VLSymbol.swift":
            for m in re.finditer(r"VLIconView\(\s*\.(\w+)", text):
                if m.group(1) not in symbol_cases:
                    line = text[: m.start()].count("\n") + 1
                    errors.append(f"{path.name}:{line}: VLIconView symbol .{m.group(1)} is not in VLSymbol")
    for path in android_files:
        text = path.read_text(encoding="utf-8")
        for m in re.finditer(r"VLIcons\.`?(\w+)`?", text):
            if m.group(1) not in icon_names:
                line = text[: m.start()].count("\n") + 1
                errors.append(f"{path.name}:{line}: VLIcons.{m.group(1)} is not in specs/icons/icons.json")

    # --- placeholder glyphs ------------------------------------------------
    glyph_re = re.compile("[" + re.escape(PLACEHOLDER_GLYPHS) + "]")
    for path in apple_files + android_files:
        if path.name in GLYPH_ALLOWED_FILES:
            continue
        text = path.read_text(encoding="utf-8")
        for m in glyph_re.finditer(text):
            line = text[: m.start()].count("\n") + 1
            errors.append(f"{path.name}:{line}: placeholder glyph {m.group(0)!r} used as an icon; use VLIconView/VLIcons")

    # --- Compose touch targets --------------------------------------------
    for path in android_files:
        text = path.read_text(encoding="utf-8")
        for m in re.finditer(r"\.size\((\d+(?:\.\d+)?)\.dp\)", text):
            if float(m.group(1)) >= 44:
                continue
            window = text[m.end(): m.end() + 320]
            # stay inside the same modifier chain: stop at a blank line or a closing statement
            stop = re.search(r"\n\s*\n|\n\s*(?:\)|\}|val |var |if \(|Row\(|Column\(|Box\()", window)
            if stop:
                window = window[: stop.start()]
            if re.search(r"\.(?:clickable|toggleable|selectable|combinedClickable)\b", window):
                line = text[: m.start()].count("\n") + 1
                errors.append(f"{path.name}:{line}: clickable target under 44dp ({m.group(1)}dp)")

    # --- showcase tokens and docs -----------------------------------------
    css = "\n".join(p.read_text(encoding="utf-8") for p in sorted((ROOT / "assets").glob("*.css")))
    used_vars = set(re.findall(r"var\((--[\w-]+)", css))
    defined_vars = set(re.findall(r"(--[\w-]+)\s*:", css))
    for name in sorted(used_vars - defined_vars - CSS_PROPERTY_ALLOWLIST):
        errors.append(f"assets CSS uses undefined custom property {name}")

    tokens = json.loads((ROOT / "specs" / "tokens" / "core.tokens.json").read_text(encoding="utf-8"))
    tokens_css = (ROOT / "assets" / "tokens.css").read_text(encoding="utf-8")
    default_block = tokens_css.split('[data-theme="')[0]
    theme_blocks = {
        "default": default_block,
        "ocean": tokens_css.split('[data-theme="ocean"]', 1)[1].split("}", 1)[0],
        "sunset": tokens_css.split('[data-theme="sunset"]', 1)[1].split("}", 1)[0],
    }
    for role in tokens.get("theme", {}):
        var = "--vl-theme-" + kebab(role).replace("-", "-")
        for block_name, block in theme_blocks.items():
            if f"{var}:" not in block:
                errors.append(f"assets/tokens.css: theme {block_name} is missing {var} ({role})")

    data_src = (ROOT / "assets" / "showcase-data.js").read_text(encoding="utf-8")
    data = json.loads(data_src.split("var GL_SHOWCASE = ", 1)[1].rsplit(";\n", 1)[0].replace("<\\/", "</"))
    count = data["componentCount"]
    version = (ROOT / "VERSION").read_text(encoding="utf-8").strip()
    if data["version"] != version:
        errors.append(f"showcase-data version {data['version']} does not match VERSION {version}")
    if data["groupCount"] != len(data["groups"]):
        errors.append("showcase-data groupCount does not match its groups")
    preview = (ROOT / "assets" / "preview.html").read_text(encoding="utf-8")
    if f"{count} components" not in preview:
        errors.append(f"preview.html does not show {count} components")
    readme = (ROOT / "README.md").read_text(encoding="utf-8")
    if f"components-{count}-" not in readme:
        errors.append(f"README badge does not show {count} components")
    if f"{count} components" not in readme:
        errors.append(f"README does not mention {count} components")

    contributing = (ROOT / "CONTRIBUTING.md").read_text(encoding="utf-8")
    rows = re.findall(r"^\|\s*([^|]+?)\s*\|\s*(\d+)\s*\|\s*([^|]+?)\s*\|", contributing, re.M)
    groups = {g["name"]: [c["name"] for c in g["components"]] for g in data["groups"]}
    table_total = 0
    table_groups = {}
    for name, cnt, comps in rows:
        if name == "Group":
            continue
        table_total += int(cnt)
        table_groups[name] = [c.strip() for c in comps.split(",")]
    if table_total != count:
        errors.append(f"CONTRIBUTING group table totals {table_total}, expected {count}")
    if table_groups != groups:
        errors.append("CONTRIBUTING group table does not match specs/showcase/samples.json groups")

    changelog = (ROOT / "CHANGELOG.md").read_text(encoding="utf-8")
    if version not in changelog:
        errors.append(f"CHANGELOG.md does not mention version {version}")

    if errors:
        print("\n".join(errors))
        return 1
    print(f"ok: source quality guards pass ({len(specs)} components, {len(icon_names)} icons)")
    return 0


if __name__ == "__main__":
    sys.exit(main())
