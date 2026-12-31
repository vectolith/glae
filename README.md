<img src="assets/logo.svg" alt="GLÆ" height="44">

[![License: MIT](https://img.shields.io/badge/license-MIT-000000?style=flat-square)](LICENSE)
[![Components](https://img.shields.io/badge/components-268-000000?style=flat-square)](#components)
[![SwiftUI](https://img.shields.io/badge/SwiftUI-iOS%2026%20%7C%20macOS%2026-262624?style=flat-square)](apple/)
[![Jetpack Compose](https://img.shields.io/badge/Jetpack%20Compose-Android-262624?style=flat-square)](android/)
[![Showcase](https://img.shields.io/badge/showcase-glae.pages.dev-000000?style=flat-square)](https://glae.pages.dev)

GLÆ is a component library in the Apple Liquid Glass style. Every component is defined once in a JSON spec and implemented twice from the same design tokens: a SwiftUI view for Apple platforms and a Jetpack Compose composable for Android. Black and white is the default theme; every colour a component paints goes through a semantic theme role you can override.

268 components, each with an interactive sample on the live showcase: [glae.pages.dev](https://glae.pages.dev). Current version: 1.0.0, see [CHANGELOG.md](CHANGELOG.md).

## Components

Every component, by group, is listed in [CONTRIBUTING.md](CONTRIBUTING.md#components-by-group). The live showcase at [glae.pages.dev](https://glae.pages.dev) has a sample, a spec link and SwiftUI and Compose usage for each one.

## What's inside

- `specs/components/` — one JSON spec per component: name, description, platforms, variants, tokens, states
- `specs/tokens/core.tokens.json` — design tokens, including the theme colour roles
- `apple/` — Swift package `VectolithUIUX` (iOS 26, macOS 26), one SwiftUI view per component
- `android/` — Gradle library module `com.vectolith.uiux`, one Compose composable per component
- `assets/` — the showcase page (`preview.html`, `showcase.css`, `showcase.js`, generated `showcase-data.js`) and `tokens.css`
- `specs/showcase/samples.json` — the ordered showcase groups and the live sample markup per component
- `tools/` — spec, parity, token-drift and showcase checks

## SwiftUI

`apple/` is a local Swift package (`Package.swift` is inside it), exposing the module `VectolithUIUX`. On iOS 26 and macOS 26 every glass surface uses SwiftUI's native Liquid Glass (`glassEffect(_:in:)`) tinted by the active theme, with `VLGlassSurface` as the shared wrapper and `GlassEffectContainer` grouping related glass elements. Add it from Xcode (File > Add Package Dependencies > Add Local) or in your `Package.swift`:

```swift
.package(path: "../glae/apple")
```

```swift
import SwiftUI
import VectolithUIUX

struct WelcomeView: View {
    @State private var message = ""

    var body: some View {
        VLGlassSurface(.surface) {
            VStack(alignment: .leading, spacing: VLSpace.s3) {
                Text("Welcome")
                    .font(.system(size: VLTypography.title, weight: .semibold))
                VLTextField("Write a message", text: $message, onSend: { send(message) })
                VLButton("Continue", variant: .primary, loading: false) { send(message) }
            }
            .padding(VLSpace.s4)
        }
    }
}
```

## Jetpack Compose

The Kotlin sources are in `android/src/main/kotlin/com/vectolith/uiux`, package `com.vectolith.uiux`. Include `android/` as a Gradle project (`project(":glae-android").projectDir = file("../glae/android")`) or build it standalone from `android/`.

```kotlin
CompositionLocalProvider(LocalVLTheme provides VLTheme()) {
    VLGlassSurface(VLGlassStyle.Surface) {
        Column(
            verticalArrangement = Arrangement.spacedBy(VLSpace.s4.dp),
            modifier = Modifier.padding(16.dp),
        ) {
            VLTextField("Write a message", message, onValueChange = { message = it })
            VLButton(title = "Continue", onClick = { send(message) })
        }
    }
}
```

## Theming

Components read their colours from `VLTheme` (Swift) and `VLTheme` via `LocalVLTheme` (Compose). The default is `VLTheme.blackAndWhite`. Override only the roles you want and apply the theme once:

```swift
VLGlassSurface(.surface) { … }
    .vlTheme(VLTheme(accent: .indigo, onAccent: .white))
```

```kotlin
CompositionLocalProvider(LocalVLTheme provides VLTheme(accent = Color(0xFF4FC3FF))) { … }
```

The roles are `canvas`, `surface`, `surfaceRaised`, `ink`, `inkBody`, `inkMuted`, `inkFaint`, `line`, `lineStrong`, `accent`, `onAccent`, `danger`, `onDanger`, `scrim`, `qrBackground`, `qrForeground`, the `glass*` roles and the `syntax*` roles; the defaults live in the `theme` group of `specs/tokens/core.tokens.json`. On the web, `assets/tokens.css` exposes the same roles as `--vl-theme-*` custom properties; the showcase has a theme control that previews two example themes, Ocean (`data-theme="ocean"`) and Sunset (`data-theme="sunset"`), with Black and White as the default.

## Checks

```
python3 tools/validate_specs.py
python3 tools/check_platform_parity.py
python3 tools/check_token_drift.py
python3 tools/check_quality.py
python3 tools/gen_icons.py --check
python3 tools/gen_showcase.py --check
node --test tools/showcase.test.mjs
swift test --package-path apple   # manual: .github/workflows/apple.yml
```

The first four validate the specs, tokens and source quality guards (no literal colours, shared icon map, no placeholder glyphs, touch targets, CSS variables and doc counts); the `--check` scripts catch stale generated files; the Node test checks the showcase data, interactive samples and that `assets/showcase-data.js` is in sync with its sources; the Swift tests check the contract and token constants. The Python scripts need only the standard library (Python 3.12) and the Node test needs Node 20 or newer. See [CONTRIBUTING.md](CONTRIBUTING.md#checks) for what each script checks.

## Contributing

Component groups, adding a component and the showcase layout are in [CONTRIBUTING.md](CONTRIBUTING.md). Changes go directly to `main`.

## Licence

MIT. See [LICENSE](LICENSE). Copyright (c) 2026 Vectolith.
