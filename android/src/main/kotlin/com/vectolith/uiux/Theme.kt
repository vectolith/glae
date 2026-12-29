package com.vectolith.uiux

import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.graphics.Color

/** Black and white palette shared with the Apple implementation. */
object VLColor {
    val black = Color(0xFF050505)
    val surface = Color(0xFF0B0B0C)
    val surface2 = Color(0xFF141416)
    val white = Color(0xFFF5F5F3)
    val body = Color(0xFFD0D0CE)
    val mute = Color(0xFFA1A1A0)
    val faint = Color(0xFF777776)
    val line = Color(0x1AFFFFFF)
    val lineStrong = Color(0x38FFFFFF)
    val danger = Color(0xFFFF7777)
    val syntaxPlain = Color(0xFFF5F5F3)
    val syntaxKeyword = Color(0xFFFFFFFF)
    val syntaxString = Color(0xFFD6D6D3)
    val syntaxNumber = Color(0xFFB9B9B6)
    val syntaxType = Color(0xFFE4E4E1)
    val syntaxComment = Color(0xFF7E7E7C)
    val syntaxPunctuation = Color(0xFF9A9A98)
    val syntaxPrompt = Color(0xFF6F6F6D)
    val syntaxSuccess = Color(0xFFD0D0CE)
    val syntaxError = Color(0xFFFF7777)
}

object VLRadius {
    const val small = 4
    const val medium = 10
    const val large = 14
    const val card = 16
    const val pill = 999
}

object VLSpace {
    const val s1 = 4
    const val s2 = 8
    const val s3 = 12
    const val s4 = 16
    const val s6 = 24
    const val s8 = 32
}

object VLMotion {
    const val fast = 120
    const val normal = 180
    val easing = CubicBezierEasing(0.2f, 0f, 0f, 1f)
    const val loop = 18000
}

object VLTypography {
    const val display = 28
    const val title = 20
    const val body = 14
    const val caption = 12
    const val numeric = 14
}

object VLIcon {
    const val small = 12
    const val medium = 16
    const val large = 20
    const val xlarge = 24
}

object VLOpacity {
    const val disabled = 0.45f
    const val scrim = 0.65f
    const val thumb = 0.55f
}

object VLStroke {
    const val hairline = 1
    const val underline = 2
}

object VLElevation {
    const val s0 = 0
    const val s1 = 4
    const val s2 = 10
    const val s3 = 16
}

object VLFocus {
    const val width = 2
    const val offset = 3
}

object VLZ {
    const val header = 50
    const val bottomNav = 40
    const val sheetScrim = 60
    const val sheet = 61
    const val dialog = 70
}

object VLGlass {
    const val blur = 14
    const val scrollThumbAlpha = 0.55f
    val fill: List<Color> = listOf(Color(0x12FFFFFF), Color(0x08FFFFFF))
    val edge = Color(0x1FFFFFFF)
    val sheen = Color(0x24FFFFFF)
}


/**
 * Semantic colour roles for every GLÆ component. The default theme is the black and white
 * palette; a consumer app overrides any role it wants and provides it once with
 * `CompositionLocalProvider(LocalVLTheme provides myTheme) { ... }`.
 */
data class VLTheme(
    // Surfaces
    val canvas: Color = VLColor.black,
    val surface: Color = VLColor.surface,
    val surfaceRaised: Color = VLColor.surface2,
    // Text and icons
    val ink: Color = VLColor.white,
    val inkBody: Color = VLColor.body,
    val inkMuted: Color = VLColor.mute,
    val inkFaint: Color = VLColor.faint,
    // Lines
    val line: Color = VLColor.line,
    val lineStrong: Color = VLColor.lineStrong,
    // Interactive accent
    val accent: Color = VLColor.white,
    val onAccent: Color = VLColor.black,
    val danger: Color = VLColor.danger,
    val onDanger: Color = VLColor.white,
    // Overlays and fixed-contrast surfaces
    val scrim: Color = Color.Black,
    val qrBackground: Color = VLColor.white,
    val qrForeground: Color = VLColor.black,
    // Liquid Glass
    val glassFillTop: Color = Color.White.copy(alpha = 0.07f),
    val glassFillBottom: Color = Color.White.copy(alpha = 0.03f),
    val glassFillHoverTop: Color = Color.White.copy(alpha = 0.11f),
    val glassFillHoverBottom: Color = Color.White.copy(alpha = 0.05f),
    val glassEdge: Color = Color.White.copy(alpha = 0.12f),
    val glassSheen: Color = Color.White.copy(alpha = 0.14f),
    val glassShadow: Color = Color.Black,
    // Syntax highlights
    val syntaxPlain: Color = VLColor.syntaxPlain,
    val syntaxKeyword: Color = VLColor.syntaxKeyword,
    val syntaxString: Color = VLColor.syntaxString,
    val syntaxNumber: Color = VLColor.syntaxNumber,
    val syntaxType: Color = VLColor.syntaxType,
    val syntaxComment: Color = VLColor.syntaxComment,
    val syntaxPunctuation: Color = VLColor.syntaxPunctuation,
    val syntaxPrompt: Color = VLColor.syntaxPrompt,
    val syntaxSuccess: Color = VLColor.syntaxSuccess,
    val syntaxError: Color = VLColor.syntaxError,
) {
    companion object {
        /** The black and white Liquid Glass theme every component uses when no other theme is provided. */
        val BlackAndWhite = VLTheme()
        val Default = BlackAndWhite
    }
}

/** Provides the active GLÆ colour theme to every component below it. Defaults to black and white. */
val LocalVLTheme = compositionLocalOf { VLTheme.BlackAndWhite }

/** The active GLÆ theme inside a composable. */
val vlTheme: VLTheme
    @Composable @ReadOnlyComposable get() = LocalVLTheme.current
