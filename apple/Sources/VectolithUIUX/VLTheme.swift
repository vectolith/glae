import SwiftUI

/// Black and white palette shared with the Android implementation.
public enum VLColor {
    public static let black = Color(red: 5/255, green: 5/255, blue: 5/255)
    public static let surface = Color(red: 11/255, green: 11/255, blue: 12/255)
    public static let surface2 = Color(red: 20/255, green: 20/255, blue: 22/255)
    public static let white = Color(red: 245/255, green: 245/255, blue: 243/255)
    public static let body = Color(red: 208/255, green: 208/255, blue: 206/255)
    public static let mute = Color(red: 161/255, green: 161/255, blue: 160/255)
    public static let faint = Color(red: 119/255, green: 119/255, blue: 118/255)
    public static let line = Color.white.opacity(0.10)
    public static let lineStrong = Color.white.opacity(0.22)
    public static let danger = Color(red: 1.0, green: 119/255, blue: 119/255)
    public static let syntaxPlain = Color(red: 245/255, green: 245/255, blue: 243/255)
    public static let syntaxKeyword = Color(red: 255/255, green: 255/255, blue: 255/255)
    public static let syntaxString = Color(red: 214/255, green: 214/255, blue: 211/255)
    public static let syntaxNumber = Color(red: 185/255, green: 185/255, blue: 182/255)
    public static let syntaxType = Color(red: 228/255, green: 228/255, blue: 225/255)
    public static let syntaxComment = Color(red: 126/255, green: 126/255, blue: 124/255)
    public static let syntaxPunctuation = Color(red: 154/255, green: 154/255, blue: 152/255)
    public static let syntaxPrompt = Color(red: 111/255, green: 111/255, blue: 109/255)
    public static let syntaxSuccess = Color(red: 208/255, green: 208/255, blue: 206/255)
    public static let syntaxError = Color(red: 255/255, green: 119/255, blue: 119/255)
}

/// Semantic colour roles for every GLÆ component. The default theme is the black and white
/// palette; a consumer app overrides any role it wants and applies it once with `.vlTheme(_:)`.
public struct VLTheme: Equatable {
    // Surfaces
    public var canvas: Color
    public var surface: Color
    public var surfaceRaised: Color
    // Text and icons
    public var ink: Color
    public var inkBody: Color
    public var inkMuted: Color
    public var inkFaint: Color
    // Lines
    public var line: Color
    public var lineStrong: Color
    // Interactive accent
    public var accent: Color
    public var onAccent: Color
    public var danger: Color
    public var onDanger: Color
    // Overlays and fixed-contrast surfaces
    public var scrim: Color
    public var qrBackground: Color
    public var qrForeground: Color
    // Liquid Glass
    public var glassFillTop: Color
    public var glassFillBottom: Color
    public var glassFillHoverTop: Color
    public var glassFillHoverBottom: Color
    public var glassEdge: Color
    public var glassSheen: Color
    public var glassShadow: Color
    // Syntax highlights
    public var syntaxPlain: Color
    public var syntaxKeyword: Color
    public var syntaxString: Color
    public var syntaxNumber: Color
    public var syntaxType: Color
    public var syntaxComment: Color
    public var syntaxPunctuation: Color
    public var syntaxPrompt: Color
    public var syntaxSuccess: Color
    public var syntaxError: Color

    public init(
        canvas: Color = VLColor.black,
        surface: Color = VLColor.surface,
        surfaceRaised: Color = VLColor.surface2,
        ink: Color = VLColor.white,
        inkBody: Color = VLColor.body,
        inkMuted: Color = VLColor.mute,
        inkFaint: Color = VLColor.faint,
        line: Color = VLColor.line,
        lineStrong: Color = VLColor.lineStrong,
        accent: Color = VLColor.white,
        onAccent: Color = VLColor.black,
        danger: Color = VLColor.danger,
        onDanger: Color = VLColor.white,
        scrim: Color = Color.black,
        qrBackground: Color = VLColor.white,
        qrForeground: Color = VLColor.black,
        glassFillTop: Color = Color.white.opacity(0.07),
        glassFillBottom: Color = Color.white.opacity(0.03),
        glassFillHoverTop: Color = Color.white.opacity(0.11),
        glassFillHoverBottom: Color = Color.white.opacity(0.05),
        glassEdge: Color = Color.white.opacity(0.12),
        glassSheen: Color = Color.white.opacity(0.14),
        glassShadow: Color = Color.black,
        syntaxPlain: Color = VLColor.syntaxPlain,
        syntaxKeyword: Color = VLColor.syntaxKeyword,
        syntaxString: Color = VLColor.syntaxString,
        syntaxNumber: Color = VLColor.syntaxNumber,
        syntaxType: Color = VLColor.syntaxType,
        syntaxComment: Color = VLColor.syntaxComment,
        syntaxPunctuation: Color = VLColor.syntaxPunctuation,
        syntaxPrompt: Color = VLColor.syntaxPrompt,
        syntaxSuccess: Color = VLColor.syntaxSuccess,
        syntaxError: Color = VLColor.syntaxError
    ) {
        self.canvas = canvas
        self.surface = surface
        self.surfaceRaised = surfaceRaised
        self.ink = ink
        self.inkBody = inkBody
        self.inkMuted = inkMuted
        self.inkFaint = inkFaint
        self.line = line
        self.lineStrong = lineStrong
        self.accent = accent
        self.onAccent = onAccent
        self.danger = danger
        self.onDanger = onDanger
        self.scrim = scrim
        self.qrBackground = qrBackground
        self.qrForeground = qrForeground
        self.glassFillTop = glassFillTop
        self.glassFillBottom = glassFillBottom
        self.glassFillHoverTop = glassFillHoverTop
        self.glassFillHoverBottom = glassFillHoverBottom
        self.glassEdge = glassEdge
        self.glassSheen = glassSheen
        self.glassShadow = glassShadow
        self.syntaxPlain = syntaxPlain
        self.syntaxKeyword = syntaxKeyword
        self.syntaxString = syntaxString
        self.syntaxNumber = syntaxNumber
        self.syntaxType = syntaxType
        self.syntaxComment = syntaxComment
        self.syntaxPunctuation = syntaxPunctuation
        self.syntaxPrompt = syntaxPrompt
        self.syntaxSuccess = syntaxSuccess
        self.syntaxError = syntaxError
    }

    /// The black and white Liquid Glass theme every component uses when no other theme is set.
    public static let blackAndWhite = VLTheme()
    public static let `default` = VLTheme.blackAndWhite
}

private struct VLThemeKey: EnvironmentKey {
    static let defaultValue = VLTheme.blackAndWhite
}

public extension EnvironmentValues {
    /// The active GLÆ colour theme. Defaults to `VLTheme.blackAndWhite`.
    var vlTheme: VLTheme {
        get { self[VLThemeKey.self] }
        set { self[VLThemeKey.self] = newValue }
    }
}

public extension View {
    /// Applies a GLÆ colour theme to this view and every GLÆ component inside it.
    /// Example: `.vlTheme(VLTheme(accent: .indigo, onAccent: .white))`
    func vlTheme(_ theme: VLTheme) -> some View {
        environment(\.vlTheme, theme)
    }
}

public enum VLRadius {
    public static let small: CGFloat = 4
    public static let medium: CGFloat = 10
    public static let large: CGFloat = 14
    public static let card: CGFloat = 16
    public static let pill: CGFloat = 999
}

public enum VLSpace {
    public static let s1: CGFloat = 4
    public static let s2: CGFloat = 8
    public static let s3: CGFloat = 12
    public static let s4: CGFloat = 16
    public static let s6: CGFloat = 24
    public static let s8: CGFloat = 32
}

public enum VLMotion {
    public static let fast: Double = 0.12
    public static let normal: Double = 0.18
    public static let easing = Animation.timingCurve(0.2, 0, 0, 1)
    public static let loop: Double = 18
}

public enum VLTypography {
    public static let display: CGFloat = 28
    public static let title: CGFloat = 20
    public static let body: CGFloat = 14
    public static let caption: CGFloat = 12
    public static let numeric: CGFloat = 14
}

public enum VLIcon {
    public static let small: CGFloat = 12
    public static let medium: CGFloat = 16
    public static let large: CGFloat = 20
    public static let xlarge: CGFloat = 24
}

public enum VLOpacity {
    public static let disabled: Double = 0.45
    public static let scrim: Double = 0.65
    public static let thumb: Double = 0.55
}

public enum VLStroke {
    public static let hairline: CGFloat = 1
    public static let underline: CGFloat = 2
}

public enum VLElevation {
    public static let s0: CGFloat = 0
    public static let s1: CGFloat = 4
    public static let s2: CGFloat = 10
    public static let s3: CGFloat = 16
}

public enum VLFocus {
    public static let width: CGFloat = 2
    public static let offset: CGFloat = 3
}

public enum VLZ {
    public static let header = 50
    public static let bottomNav = 40
    public static let sheetScrim = 60
    public static let sheet = 61
    public static let dialog = 70
}


/// System font that follows Dynamic Type: the base point size scales with the text style that fits
/// it, so legacy call sites keep their sizes at the default setting and grow with the user's.
public struct VLFontModifier: ViewModifier {
    @ScaledMetric private var size: CGFloat = 12
    private let weight: Font.Weight
    private let design: Font.Design

    public init(size: CGFloat, weight: Font.Weight = .regular, design: Font.Design = .default) {
        _size = ScaledMetric(wrappedValue: size, relativeTo: VLFontModifier.style(for: size))
        self.weight = weight
        self.design = design
    }

    private static func style(for size: CGFloat) -> Font.TextStyle {
        if size >= 24 { return .largeTitle }
        if size >= 17 { return .title3 }
        if size >= 13 { return .body }
        return .caption
    }

    public func body(content: Content) -> some View {
        content.font(.system(size: size, weight: weight, design: design))
    }
}

public extension View {
    /// Applies a system font whose size scales with Dynamic Type.
    func vlFont(_ size: CGFloat, weight: Font.Weight = .regular, design: Font.Design = .default) -> some View {
        modifier(VLFontModifier(size: size, weight: weight, design: design))
    }
}
