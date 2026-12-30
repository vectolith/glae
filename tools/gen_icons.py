#!/usr/bin/env python3
"""Generate every platform icon and brand-mark asset from specs/icons/icons.json.

Reads the single shared map (semantic name -> SF Symbol, Material icon, Material Symbols path;
brand id -> real monochrome brand path) and writes:

  assets/brand/<id>.svg                         monochrome brand marks (currentColor)
  apple/Sources/VectolithUIUX/VLSymbol.swift    VLSymbol + VLIconView (SF Symbols)
  apple/Sources/VectolithUIUX/VLSVGPath.swift   SVG path parser for SwiftUI Path
  apple/Sources/VectolithUIUX/VLBrandMark.swift VLBrand + VLBrandMark (real brand paths)
  android/.../Icons.kt                          VLIcons semantic map (Material icons)
  android/.../BrandMark.kt                      VLBrand + VLBrandMark (ImageVector from paths)
  android/src/main/res/drawable/vl_brand_<id>.xml vector drawables for brand marks

Run with --check to fail when any generated file is stale.
"""
import json
import pathlib
import sys

ROOT = pathlib.Path(__file__).resolve().parent.parent
ICONS_JSON = ROOT / "specs" / "icons" / "icons.json"
BRAND_DIR = ROOT / "assets" / "brand"
APPLE = ROOT / "apple" / "Sources" / "VectolithUIUX"
ANDROID = ROOT / "android" / "src" / "main" / "kotlin" / "com" / "vectolith" / "uiux"
DRAWABLE = ROOT / "android" / "src" / "main" / "res" / "drawable"


def load():
    return json.loads(ICONS_JSON.read_text(encoding="utf-8"))


def lower_first(name):
    return name[0].lower() + name[1:]


def brand_svg(brand_id, b):
    return (
        '<svg xmlns="http://www.w3.org/2000/svg" viewBox="'
        + b["viewBox"]
        + '" fill="currentColor" role="img" aria-label="'
        + b["name"]
        + '"><title>'
        + b["name"]
        + '</title><path d="'
        + b["path"]
        + '"/></svg>\n'
    )


def drawable_xml(b):
    return (
        '<?xml version="1.0" encoding="utf-8"?>\n'
        '<vector xmlns:android="http://schemas.android.com/apk/res/android"\n'
        '    android:width="24dp"\n'
        '    android:height="24dp"\n'
        '    android:viewportWidth="' + b["viewBox"].split()[2] + '"\n'
        '    android:viewportHeight="' + b["viewBox"].split()[3] + '">\n'
        '    <path\n'
        '        android:fillColor="#FF000000"\n'
        '        android:pathData="' + b["path"] + '" />\n'
        '</vector>\n'
    )


def swift_symbol(icons):
    cases = sorted(icons)
    lines = []
    lines.append("import SwiftUI")
    lines.append("")
    lines.append("/// Semantic icon names shared by every GL\u00c6 platform. Each case maps to a real platform")
    lines.append("/// glyph: an SF Symbol on Apple, a Material icon on Android and a Material Symbols path in")
    lines.append("/// the web showcase. The names come from `specs/icons/icons.json`.")
    lines.append("public enum VLSymbol: String, CaseIterable, Sendable {")
    for name in cases:
        lines.append(f"    case `{name}` = \"{name}\"")
    lines.append("")
    lines.append("    /// The SF Symbol name for this icon.")
    lines.append("    public var sfName: String {")
    lines.append("        switch self {")
    for name in cases:
        lines.append(f"        case .{name}: return \"{icons[name]['sf']}\"")
    lines.append("        }")
    lines.append("    }")
    lines.append("")
    lines.append("    /// The Material icon class name on Android (for reference and parity checks).")
    lines.append("    public var materialName: String {")
    lines.append("        switch self {")
    for name in cases:
        lines.append(f"        case .{name}: return \"{icons[name]['material']}\"")
    lines.append("        }")
    lines.append("    }")
    lines.append("}")
    lines.append("")
    lines.append("/// Renders a semantic icon as the platform's own SF Symbol in the current theme ink.")
    lines.append("public struct VLIconView: View {")
    lines.append("    @Environment(\\.vlTheme) private var theme")
    lines.append("    private let symbol: VLSymbol")
    lines.append("    private let size: CGFloat")
    lines.append("    private let weight: Font.Weight")
    lines.append("    private let tint: Color?")
    lines.append("")
    lines.append("    public init(_ symbol: VLSymbol, size: CGFloat = VLIcon.medium, weight: Font.Weight = .semibold, tint: Color? = nil) {")
    lines.append("        self.symbol = symbol")
    lines.append("        self.size = size")
    lines.append("        self.weight = weight")
    lines.append("        self.tint = tint")
    lines.append("    }")
    lines.append("")
    lines.append("    public var body: some View {")
    lines.append("        Image(systemName: symbol.sfName)")
    lines.append("            .font(.system(size: size, weight: weight))")
    lines.append("            .foregroundStyle(tint ?? theme.ink)")
    lines.append("            .accessibilityHidden(true)")
    lines.append("    }")
    lines.append("}")
    lines.append("")
    return "\n".join(lines)


def swift_brand(icons, brands):
    lines = []
    lines.append("import SwiftUI")
    lines.append("")
    lines.append("/// Real, universally recognised brand marks, drawn in one monochrome theme tone.")
    lines.append("/// Paths come from `specs/icons/icons.json` on a tight 24-grid viewBox.")
    lines.append("public enum VLBrand: String, CaseIterable, Sendable, Identifiable {")
    for bid in brands:
        lines.append(f"    case {bid} = \"{bid}\"")
    lines.append("")
    lines.append("    public var id: String { rawValue }")
    lines.append("")
    lines.append("    /// The brand's display name.")
    lines.append("    public var displayName: String {")
    lines.append("        switch self {")
    for bid, b in brands.items():
        lines.append(f"        case .{bid}: return \"{b['name']}\"")
    lines.append("        }")
    lines.append("    }")
    lines.append("")
    lines.append("    /// Width divided by height of the mark's tight viewBox.")
    lines.append("    public var aspectRatio: CGFloat {")
    lines.append("        switch self {")
    for bid, b in brands.items():
        lines.append(f"        case .{bid}: return {b['aspect']}")
    lines.append("        }")
    lines.append("    }")
    lines.append("")
    lines.append("    /// Tight viewBox width and height on the 24px source grid.")
    lines.append("    public var viewBox: CGSize {")
    lines.append("        switch self {")
    for bid, b in brands.items():
        w, h = b["box"][2], b["box"][3]
        lines.append(f"        case .{bid}: return CGSize(width: {w}, height: {h})")
    lines.append("        }")
    lines.append("    }")
    lines.append("")
    lines.append("    /// Normalized SVG path data on the tight viewBox.")
    lines.append("    public var pathData: String {")
    lines.append("        switch self {")
    for bid, b in brands.items():
        lines.append(f"        case .{bid}: return \"{b['path']}\"")
    lines.append("        }")
    lines.append("    }")
    lines.append("}")
    lines.append("")
    lines.append("/// Monochrome brand mark for payment cards and sign-in providers, tinted with the theme ink.")
    lines.append("public struct VLBrandMark: View {")
    lines.append("    @Environment(\\.vlTheme) private var theme")
    lines.append("    @Environment(\\.isEnabled) private var isEnabled")
    lines.append("    private let brand: VLBrand")
    lines.append("    private let height: CGFloat")
    lines.append("    private let tint: Color?")
    lines.append("    private let muted: Bool")
    lines.append("    private let labelled: Bool")
    lines.append("")
    lines.append("    public init(_ brand: VLBrand, height: CGFloat = 20, tint: Color? = nil, muted: Bool = false, labelled: Bool = true) {")
    lines.append("        self.brand = brand")
    lines.append("        self.height = height")
    lines.append("        self.tint = tint")
    lines.append("        self.muted = muted")
    lines.append("        self.labelled = labelled")
    lines.append("    }")
    lines.append("")
    lines.append("    public var body: some View {")
    lines.append("        let ink = tint ?? (muted ? theme.inkMuted : theme.ink)")
    lines.append("        let vb = brand.viewBox")
    lines.append("        VLSVGPath.shape(brand.pathData, viewBox: vb)")
    lines.append("            .fill(ink)")
    lines.append("            .frame(width: max(height * brand.aspectRatio, 1), height: height)")
    lines.append("            .opacity(isEnabled ? 1 : VLOpacity.disabled)")
    lines.append("            .accessibilityElement(children: .ignore)")
    lines.append("            .accessibilityLabel(labelled ? brand.displayName : \"\")")
    lines.append("            .accessibilityHidden(!labelled)")
    lines.append("    }")
    lines.append("}")
    lines.append("")
    return "\n".join(lines)


SWIFT_PATH = r'''import SwiftUI

/// Parses SVG path data into a SwiftUI `Path` inside a viewBox, scaled to fit its frame —
/// the shared geometry behind `VLBrandMark`, so Apple draws the same brand paths as the web
/// showcase and Android.
public enum VLSVGPath {
    public struct Shape: SwiftUI.Shape {
        let pathData: String
        let viewBox: CGSize

        public func path(in rect: CGRect) -> Path {
            guard viewBox.width > 0, viewBox.height > 0 else { return Path() }
            let scale = min(rect.width / viewBox.width, rect.height / viewBox.height)
            let dx = rect.minX + (rect.width - viewBox.width * scale) / 2
            let dy = rect.minY + (rect.height - viewBox.height * scale) / 2
            var p = VLSVGPath.parse(pathData, scale: scale, dx: dx, dy: dy)
            return p
        }
    }

    public static func shape(_ pathData: String, viewBox: CGSize) -> Shape {
        Shape(pathData: pathData, viewBox: viewBox)
    }

    public static func path(_ pathData: String, in rect: CGRect, viewBox: CGSize) -> Path {
        shape(pathData, viewBox: viewBox).path(in: rect)
    }

    /// Tokenizes commands and numbers, then builds the path with absolute and relative commands,
    /// smooth curves, arcs (sampled to short cubics) and close paths.
    public static func parse(_ d: String, scale: CGFloat, dx: CGFloat, dy: CGFloat) -> Path {
        var path = Path()
        let chars = Array(d)
        var i = 0
        func skip() {
            while i < chars.count, chars[i] == " " || chars[i] == "\n" || chars[i] == "\t" || chars[i] == "," { i += 1 }
        }
        func isCommand(_ c: Character) -> Bool { c.isLetter }
        func readNumber() -> CGFloat {
            skip()
            var s = ""
            if i < chars.count, chars[i] == "+" || chars[i] == "-" { s.append(chars[i]); i += 1 }
            var dot = false
            while i < chars.count {
                let c = chars[i]
                if c.isNumber { s.append(c); i += 1 }
                else if c == "." && !dot { dot = true; s.append(c); i += 1 }
                else if c == "e" || c == "E" { s.append(c); i += 1; if i < chars.count, chars[i] == "+" || chars[i] == "-" { s.append(chars[i]); i += 1 } }
                else { break }
            }
            return CGFloat(Double(s) ?? 0)
        }
        func readFlag() -> CGFloat {
            skip()
            let c = chars[i]
            i += 1
            return c == "1" ? 1 : 0
        }
        func point(_ x: CGFloat, _ y: CGFloat) -> CGPoint { CGPoint(x: dx + x * scale, y: dy + y * scale) }
        func readCmd() -> Character? {
            skip()
            if i < chars.count, isCommand(chars[i]) { let c = chars[i]; i += 1; return c }
            return nil
        }
        var cmd = readCmd()
        var cx: CGFloat = 0, cy: CGFloat = 0, sx: CGFloat = 0, sy: CGFloat = 0
        var lastCtrl: CGPoint? = nil
        var lastCmd = ""
        while let current = cmd {
            var first = true
            var active = current
            while true {
                let c = active
                if c == "Z" || c == "z" {
                    path.closeSubpath(); cx = sx; cy = sy; break
                } else if c == "M" || c == "m" {
                    var x = readNumber(), y = readNumber()
                    if c == "m" { x += cx; y += cy }
                    if first {
                        cx = x; cy = y; sx = x; sy = y
                        path.move(to: point(x, y))
                        active = c == "m" ? "l" : "L"
                        first = false
                    } else {
                        path.addLine(to: point(x, y)); cx = x; cy = y
                    }
                    lastCmd = "M"
                } else if c == "L" || c == "l" {
                    var x = readNumber(), y = readNumber()
                    if c == "l" { x += cx; y += cy }
                    path.addLine(to: point(x, y)); cx = x; cy = y; lastCmd = "L"
                } else if c == "H" || c == "h" {
                    var x = readNumber()
                    if c == "h" { x += cx }
                    cx = x
                    path.addLine(to: point(cx, cy)); lastCmd = "L"
                } else if c == "V" || c == "v" {
                    var y = readNumber()
                    if c == "v" { y += cy }
                    cy = y
                    path.addLine(to: point(cx, cy)); lastCmd = "L"
                } else if c == "C" || c == "c" {
                    var x1 = readNumber(), y1 = readNumber(), x2 = readNumber(), y2 = readNumber(), x = readNumber(), y = readNumber()
                    if c == "c" { x1 += cx; y1 += cy; x2 += cx; y2 += cy; x += cx; y += cy }
                    path.addCurve(to: point(x, y), control1: point(x1, y1), control2: point(x2, y2))
                    lastCtrl = CGPoint(x: x2, y: y2); cx = x; cy = y; lastCmd = "C"
                } else if c == "S" || c == "s" {
                    var x2 = readNumber(), y2 = readNumber(), x = readNumber(), y = readNumber()
                    if c == "s" { x2 += cx; y2 += cy; x += cx; y += cy }
                    let x1: CGFloat
                    let y1: CGFloat
                    if lastCmd == "C", let lc = lastCtrl { x1 = 2 * cx - lc.x; y1 = 2 * cy - lc.y } else { x1 = cx; y1 = cy }
                    path.addCurve(to: point(x, y), control1: point(x1, y1), control2: point(x2, y2))
                    lastCtrl = CGPoint(x: x2, y: y2); cx = x; cy = y; lastCmd = "C"
                } else if c == "Q" || c == "q" {
                    var x1 = readNumber(), y1 = readNumber(), x = readNumber(), y = readNumber()
                    if c == "q" { x1 += cx; y1 += cy; x += cx; y += cy }
                    path.addQuadCurve(to: point(x, y), control: point(x1, y1))
                    lastCtrl = CGPoint(x: x1, y: y1); cx = x; cy = y; lastCmd = "Q"
                } else if c == "T" || c == "t" {
                    var x = readNumber(), y = readNumber()
                    if c == "t" { x += cx; y += cy }
                    let x1: CGFloat
                    let y1: CGFloat
                    if lastCmd == "Q", let lc = lastCtrl { x1 = 2 * cx - lc.x; y1 = 2 * cy - lc.y } else { x1 = cx; y1 = cy }
                    path.addQuadCurve(to: point(x, y), control: point(x1, y1))
                    lastCtrl = CGPoint(x: x1, y: y1); cx = x; cy = y; lastCmd = "Q"
                } else if c == "A" || c == "a" {
                    let rx = readNumber(), ry = readNumber(), rot = readNumber()
                    let large = readFlag(), sweep = readFlag()
                    var x = readNumber(), y = readNumber()
                    if c == "a" { x += cx; y += cy }
                    addArc(to: &path, from: point(cx, cy), to: point(x, y), rx: rx * scale, ry: ry * scale, rotation: rot, large: large == 1, sweep: sweep == 1)
                    cx = x; cy = y; lastCmd = "A"
                }
                skip()
                if i >= chars.count || isCommand(chars[i]) { break }
            }
            cmd = readCmd()
        }
        return path
    }

    /// SVG arc converted to 24 short cubic segments through its elliptical centre form.
    private static func addArc(to path: inout Path, from p0: CGPoint, to p1: CGPoint, rx: CGFloat, ry: CGFloat, rotation: CGFloat, large: Bool, sweep: Bool) {
        guard rx != 0, ry != 0, p0 != p1 else { path.addLine(to: p1); return }
        let phi = rotation * .pi / 180
        let cosPhi = cos(phi), sinPhi = sin(phi)
        let dx = (p0.x - p1.x) / 2, dy = (p0.y - p1.y) / 2
        let x1 = cosPhi * dx + sinPhi * dy
        let y1 = -sinPhi * dx + cosPhi * dy
        var rx = abs(rx), ry = abs(ry)
        let lambda = (x1 * x1) / (rx * rx) + (y1 * y1) / (ry * ry)
        if lambda > 1 { rx *= sqrt(lambda); ry *= sqrt(lambda) }
        let num = rx * rx * ry * ry - rx * rx * y1 * y1 - ry * ry * x1 * x1
        let den = rx * rx * y1 * y1 + ry * ry * x1 * x1
        let coef = (den == 0 ? 0 : sqrt(max(0, num / den))) * ((large == sweep) ? -1 : 1)
        let cxp = coef * rx * y1 / ry
        let cyp = -coef * ry * x1 / rx
        let cx = cosPhi * cxp - sinPhi * cyp + (p0.x + p1.x) / 2
        let cy = sinPhi * cxp + cosPhi * cyp + (p0.y + p1.y) / 2
        func angle(_ ux: CGFloat, _ uy: CGFloat, _ vx: CGFloat, _ vy: CGFloat) -> CGFloat {
            atan2(ux * vy - uy * vx, ux * vx + uy * vy)
        }
        let t1 = angle(1, 0, (x1 - cxp) / rx, (y1 - cyp) / ry)
        var dt = angle((x1 - cxp) / rx, (y1 - cyp) / ry, (-x1 - cxp) / rx, (-y1 - cyp) / ry)
        if !sweep && dt > 0 { dt -= 2 * .pi }
        if sweep && dt < 0 { dt += 2 * .pi }
        let steps = 24
        for k in 1...steps {
            let t = t1 + dt * CGFloat(k) / CGFloat(steps)
            let x = cosPhi * rx * cos(t) - sinPhi * ry * sin(t) + cx
            let y = sinPhi * rx * cos(t) + cosPhi * ry * sin(t) + cy
            path.addLine(to: CGPoint(x: x, y: y))
        }
    }
}
'''


def kotlin_icons(icons):
    cases = sorted(icons)
    imports = sorted(
        {"androidx.compose.material.icons.Icons", "androidx.compose.ui.graphics.vector.ImageVector",
         "androidx.compose.runtime.Composable", "androidx.compose.material3.Icon",
         "androidx.compose.foundation.layout.size", "androidx.compose.ui.Modifier",
         "androidx.compose.ui.graphics.Color", "androidx.compose.ui.unit.Dp", "androidx.compose.ui.unit.dp"}
        | {"androidx.compose.material.icons.rounded." + icons[n]["material"] for n in cases}
    )
    lines = ["package com.vectolith.uiux", ""]
    for imp in imports:
        lines.append(f"import {imp}")
    lines.append("")
    lines.append("/** Semantic icon names shared by every GL\u00c6 platform, backed by real Material icons.")
    lines.append(" *  The same names exist as SF Symbols on Apple and Material Symbols on the web showcase;")
    lines.append(" *  the source of truth is specs/icons/icons.json. */")
    lines.append("object VLIcons {")
    for n in cases:
        lines.append(f"    val `{n}`: ImageVector get() = Icons.Rounded.{icons[n]['material']}")
    lines.append("}")
    lines.append("")
    lines.append("/** Draws a GL\u00c6 semantic icon (real Material icon) tinted with the given colour. */")
    lines.append("@Composable")
    lines.append("fun VLIconView(")
    lines.append("    icon: ImageVector,")
    lines.append("    tint: Color,")
    lines.append("    size: Dp = VLIcon.medium.dp,")
    lines.append("    modifier: Modifier = Modifier,")
    lines.append("    contentDescription: String? = null,")
    lines.append(") {")
    lines.append("    Icon(imageVector = icon, contentDescription = contentDescription, tint = tint, modifier = modifier.size(size))")
    lines.append("}")
    lines.append("")
    return "\n".join(lines)


def kotlin_brand(brands):
    lines = ["package com.vectolith.uiux", ""]
    lines += [
        "import androidx.compose.foundation.Image",
        "import androidx.compose.foundation.layout.aspectRatio",
        "import androidx.compose.foundation.layout.height",
        "import androidx.compose.material3.LocalContentColor",
        "import androidx.compose.runtime.Composable",
        "import androidx.compose.runtime.remember",
        "import androidx.compose.ui.Modifier",
        "import androidx.compose.ui.draw.alpha",
        "import androidx.compose.ui.graphics.Color",
        "import androidx.compose.ui.graphics.ColorFilter",
        "import androidx.compose.ui.graphics.SolidColor",
        "import androidx.compose.ui.graphics.vector.ImageVector",
        "import androidx.compose.ui.graphics.vector.addPathNodes",
        "import androidx.compose.ui.semantics.contentDescription",
        "import androidx.compose.ui.semantics.semantics",
        "import androidx.compose.ui.unit.Dp",
        "import androidx.compose.ui.unit.dp",
        "",
        "/** Real, universally recognised brand marks, drawn in one monochrome tone. */",
        "enum class VLBrand(val displayName: String, val aspect: Float, val viewBoxWidth: Float, val viewBoxHeight: Float, val pathData: String) {",
    ]
    for i, (bid, b) in enumerate(brands.items()):
        w, h = b["box"][2], b["box"][3]
        sep = "," if i < len(brands) - 1 else ";"
        lines.append(
            f'    {bid.upper()}("{b["name"]}", {b["aspect"]}f, {w}f, {h}f, "{b["path"]}"){sep}'
        )
    lines += [
        "}",
        "",
        "/** ImageVectors built from the shared brand paths, one per brand. */",
        "object VLBrandVectors {",
        "    fun vector(brand: VLBrand): ImageVector = ImageVector.Builder(",
        "        name = \"VLBrand_\" + brand.name,",
        "        defaultWidth = 24.dp,",
        "        defaultHeight = 24.dp,",
        "        viewportWidth = brand.viewBoxWidth,",
        "        viewportHeight = brand.viewBoxHeight,",
        "    ).addPath(",
        "        pathData = addPathNodes(brand.pathData),",
        "        fill = SolidColor(Color.Black),",
        "    ).build()",
        "",
        "    private val cache = mutableMapOf<VLBrand, ImageVector>()",
        "",
        "    fun cached(brand: VLBrand): ImageVector = cache.getOrPut(brand) { vector(brand) }",
        "}",
        "",
        "/** Monochrome brand mark for payment cards and sign-in providers, tinted with the theme ink. */",
        "@Composable",
        "fun VLBrandMark(",
        "    brand: VLBrand,",
        "    modifier: Modifier = Modifier,",
        "    height: Dp = 20.dp,",
        "    tint: Color? = null,",
        "    muted: Boolean = false,",
        "    labelled: Boolean = true,",
        "    enabled: Boolean = true,",
        ") {",
        "    val theme = LocalVLTheme.current",
        "    val ink = tint ?: if (muted) theme.inkMuted else theme.ink",
        "    val vector = remember(brand) { VLBrandVectors.cached(brand) }",
        "    Image(",
        "        imageVector = vector,",
        "        contentDescription = if (labelled) brand.displayName else null,",
        "        colorFilter = ColorFilter.tint(ink),",
        "        modifier = modifier",
        "            .height(height)",
        "            .aspectRatio(brand.aspect)",
        "            .alpha(if (enabled) 1f else VLOpacity.disabled)",
        "            .semantics { if (labelled) contentDescription = brand.displayName },",
        "    )",
        "}",
        "",
    ]
    return "\n".join(lines)


def outputs():
    data = load()
    icons = data["icons"]
    brands = data["brands"]
    out = {}
    for bid, b in brands.items():
        out[f"assets/brand/{bid}.svg"] = brand_svg(bid, b)
        out[f"android/src/main/res/drawable/vl_brand_{bid}.xml"] = drawable_xml(b)
    out["apple/Sources/VectolithUIUX/VLSymbol.swift"] = swift_symbol(icons)
    out["apple/Sources/VectolithUIUX/VLSVGPath.swift"] = SWIFT_PATH
    out["apple/Sources/VectolithUIUX/VLBrandMark.swift"] = swift_brand(icons, brands)
    out["android/src/main/kotlin/com/vectolith/uiux/Icons.kt"] = kotlin_icons(icons)
    out["android/src/main/kotlin/com/vectolith/uiux/BrandMark.kt"] = kotlin_brand(brands)
    return out


def main():
    check = "--check" in sys.argv[1:]
    stale = []
    for rel, content in outputs().items():
        path = ROOT / rel
        if check:
            current = path.read_text(encoding="utf-8") if path.exists() else None
            if current != content:
                stale.append(rel)
        else:
            path.parent.mkdir(parents=True, exist_ok=True)
            path.write_text(content, encoding="utf-8")
    if check:
        if stale:
            print("stale generated icon files: " + ", ".join(stale), file=sys.stderr)
            return 1
        data = load()
        print(f"ok: {len(data['icons'])} icons and {len(data['brands'])} brands match every platform")
        return 0
    data = load()
    print(f"ok: generated {len(outputs())} files for {len(data['icons'])} icons and {len(data['brands'])} brands")
    return 0


if __name__ == "__main__":
    sys.exit(main())
