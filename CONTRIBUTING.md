# Contributing to GLÆ

GLÆ keeps one contract per component: a JSON spec, a SwiftUI view and a Jetpack Compose composable, all driven by the same design tokens. Changes go directly to `main`; pull requests are not required.

## Adding a component

1. Add `specs/components/<name>.component.json` with `name`, `description`, `platforms` (`["apple", "android"]`), `variants`, `tokens` and `states`. The schema is `specs/schemas/component.schema.json`; every token must exist in `specs/tokens/core.tokens.json`.
2. Add `VL<Name>` in `apple/Sources/VectolithUIUX/VL<Name>.swift` (a `public struct VL<Name>: View`) and register it in `apple/adapter.json`. Add `VL<Name>.self` to `apple/Tests/VectolithUIUXTests/VLContractTests.swift`.
3. Add `VL<Name>` in `android/src/main/kotlin/com/vectolith/uiux/` (a `@Composable fun VL<Name>(…)`) and register it in `android/adapter.json` using the path under `src/main/kotlin/`.
4. Add the showcase sample and description in `assets/` (base groups in `showcase.js`, newer groups in `components-extra.js`, `components-more.js`, `next-groups.js`, `next-candidates.js` or `quality-pass.js`). The card description must equal the spec description, and every interactive control in the sample needs a handler.
5. Run `python3 tools/gen_snippets.py` to refresh `assets/snippets.js`.
6. Update `CHANGELOG.md`.

## Checks

```
python3 tools/validate_specs.py
python3 tools/check_platform_parity.py
python3 tools/check_token_drift.py
node --test tools/showcase.test.mjs
swift test --package-path apple   # manual workflow: .github/workflows/apple.yml
```

The three Python scripts need only the standard library. The Node test needs Node 20 or newer. The Swift tests need Xcode 26+ on macOS (iOS 26 / macOS 26).

## Building the Android library

`android/` is a Gradle library module (Android Gradle Plugin 8.7, Kotlin 2.0, Compose BOM 2024.12.01, minSdk 26, compileSdk 35). A consuming app can include it directly:

```kotlin
// settings.gradle.kts
include(":glae-android")
project(":glae-android").projectDir = file("../glae/android")
```

Or build it standalone from the `android/` folder with Gradle 8.9+ and an Android SDK.

## Style

- Black and white palette only: black canvas, white ink, greys for body text, one danger tone, syntax tones for code.
- Liquid Glass surfaces come from the `glass` tokens.
- Interactive controls are at least 44pt, carry accessibility labels and honour disabled, focused and pressed states.
- UI on the showcase page follows `assets/tokens.css`; no other brand names, GLÆ only.
- Keep the component contract shared: no platform-only variants that the spec does not describe.
