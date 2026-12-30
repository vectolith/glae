import SwiftUI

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
