#!/usr/bin/env python3
"""Generate assets/showcase-data.js from the single sources of truth.

Reads:
  specs/components/*.json      component contract (name, description, tokens, states, variants)
  specs/tokens/core.tokens.json design tokens (used to validate every component token)
  specs/showcase/samples.json  ordered groups and the live sample markup for each component
  apple/adapter.json + android/adapter.json + platform sources (via gen_snippets)

Writes:
  assets/showcase-data.js      the page data for preview.html + showcase.js

Run with --check to fail when the generated file is stale (used by tests and CI).
"""
import json
import pathlib
import re
import sys

sys.dont_write_bytecode = True

ROOT = pathlib.Path(__file__).resolve().parent.parent
ASSETS = ROOT / "assets"
SPECS = ROOT / "specs" / "components"
TOKENS = ROOT / "specs" / "tokens" / "core.tokens.json"
SAMPLES = ROOT / "specs" / "showcase" / "samples.json"
ICONS = ROOT / "specs" / "icons" / "icons.json"
OUT = ASSETS / "showcase-data.js"
SPEC_URL = "https://github.com/vectolith/glae/blob/main/specs/components/"


def slug(text):
    return re.sub(r"-+", "-", re.sub(r"[^a-z0-9]+", "-", text.lower())).strip("-")


def load_json(path):
    return json.loads(path.read_text(encoding="utf-8"))


def icon_markup(icons, brands):
    """Inline SVG markup for the icon and brand maps, single currentColor tone."""
    icon_svg = {}
    for name, entry in icons.items():
        icon_svg[name] = (
            '<svg class="gl-ico" viewBox="0 0 24 24" fill="currentColor" aria-hidden="true">'
            '<path d="' + entry["path"] + '"/></svg>'
        )
    # Material Symbols paths live on the 0 -960 960 960 grid; normalise the viewBox.
    for name, entry in icons.items():
        icon_svg[name] = (
            '<svg class="gl-ico" viewBox="0 -960 960 960" fill="currentColor" aria-hidden="true">'
            '<path d="' + entry["path"] + '"/></svg>'
        )
    brand_svg = {}
    for bid, entry in brands.items():
        brand_svg[bid] = (
            '<svg class="gl-brand" viewBox="' + entry["viewBox"] + '" fill="currentColor" role="img" aria-label="'
            + entry["name"] + '"><path d="' + entry["path"] + '"/></svg>'
        )
    return icon_svg, brand_svg


def expand_tokens(html, icons_json, icon_svg, brand_svg, where):
    """Replace {{icon:name}} and {{brand:id}} tokens with real inline SVG."""
    def repl(m):
        kind, name = m.group(1), m.group(2)
        table = icons_json["icons"] if kind == "icon" else icons_json["brands"]
        if name not in table:
            raise SystemExit(f"{where}: unknown {kind} token {name}")
        return icon_svg[name] if kind == "icon" else brand_svg[name]
    return re.sub(r"\{\{(icon|brand):([A-Za-z0-9_]+)\}\}", repl, html)


def build_data():
    tokens = load_json(TOKENS)
    icons_json = load_json(ICONS)
    icon_svg, brand_svg = icon_markup(icons_json["icons"], icons_json["brands"])

    def has_token(key):
        group, _, leaf = key.partition(".")
        return leaf in tokens.get(group, {})

    specs = {}
    spec_files = sorted(SPECS.glob("*.json"))
    for path in spec_files:
        spec = load_json(path)
        for token in spec.get("tokens", []):
            if not has_token(token):
                raise SystemExit(f"{path.name}: unknown token {token}")
        specs[spec["name"]] = (spec, path.name)

    samples = load_json(SAMPLES)
    seen = set()
    groups = []
    for group in samples["groups"]:
        gid = slug(group["name"])
        entries = []
        for item in group["components"]:
            name = item["name"]
            if name in seen:
                raise SystemExit(f"duplicate sample or group entry: {name}")
            if name not in specs:
                raise SystemExit(f"sample {name} has no component spec")
            seen.add(name)
            spec, filename = specs[name]
            entries.append({
                "name": name,
                "id": slug(name),
                "description": spec["description"],
                "spec": "specs/components/" + filename,
                "specUrl": SPEC_URL + filename,
                "platforms": spec.get("platforms", []),
                "variants": spec.get("variants", []),
                "states": spec.get("states", []),
                "tokens": spec.get("tokens", []),
                "sample": expand_tokens(item["html"].strip(), icons_json, icon_svg, brand_svg, name),
            })
        groups.append({"name": group["name"], "id": gid, "components": entries})

    missing = sorted(set(specs) - seen)
    if missing:
        raise SystemExit("components missing a showcase sample: " + ", ".join(missing))

    sys.path.insert(0, str(pathlib.Path(__file__).resolve().parent))
    import gen_snippets
    snippets = gen_snippets.build_snippets()
    for group in groups:
        for comp in group["components"]:
            pair = snippets.get(comp["name"])
            if not pair:
                raise SystemExit(f"missing usage snippet for {comp['name']}")
            comp["swift"] = pair["swift"]
            comp["kotlin"] = pair["kotlin"]

    version_file = ROOT / "VERSION"
    version = version_file.read_text(encoding="utf-8").strip() if version_file.exists() else "1.0.0"
    return {
        "version": version,
        "componentCount": len(seen),
        "groupCount": len(groups),
        "tokenGroupCount": len([k for k in tokens if isinstance(tokens[k], dict)]),
        "groups": groups,
        "icons": icon_svg,
        "brands": brand_svg,
    }


def render(data):
    payload = json.dumps(data, ensure_ascii=False, separators=(",", ":")).replace("</", "<\\/")
    return (
        "/* Generated by tools/gen_showcase.py from specs/components, specs/tokens/core.tokens.json,\n"
        "   specs/showcase/samples.json, specs/icons/icons.json and the Swift/Compose signatures. Do not edit by hand. */\n"
        "var GL_SHOWCASE = " + payload + ";\n"
    )


def main():
    check = "--check" in sys.argv[1:]
    rendered = render(build_data())
    if check:
        current = OUT.read_text(encoding="utf-8") if OUT.exists() else ""
        if current != rendered:
            print("stale: assets/showcase-data.js does not match its sources; run python3 tools/gen_showcase.py", file=sys.stderr)
            return 1
        print("ok: assets/showcase-data.js is up to date")
        return 0
    OUT.write_text(rendered, encoding="utf-8")
    data = json.loads(rendered.split("var GL_SHOWCASE = ", 1)[1].rsplit(";\n", 1)[0].replace("<\\/", "</"))
    print(f"ok: {data['componentCount']} components in {data['groupCount']} groups -> assets/showcase-data.js")
    return 0


if __name__ == "__main__":
    sys.exit(main())
