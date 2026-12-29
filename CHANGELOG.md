# Changelog

All notable changes to GLÆ are recorded here. The format follows [Keep a Changelog](https://keepachangelog.com/en/1.1.0/) and the project uses [Semantic Versioning](https://semver.org/).

## [1.0.0] - 2026-12-29

First tagged release: 101 components shared by one JSON contract, a SwiftUI package and a Jetpack Compose library, with a live showcase at [glae.pages.dev](https://glae.pages.dev).

### Added

- Android Gradle library module: `android/build.gradle.kts`, `android/settings.gradle.kts` and `android/gradle.properties`, namespace `com.vectolith.uiux`, minSdk 26, compileSdk 35, Compose BOM 2024.12.01, Material 3 and Material icons. Sources stay in `android/src/main/kotlin`.
- Showcase usage snippets for all 101 components in SwiftUI and Compose, generated from the real initialisers by `tools/gen_snippets.py`, with copy buttons.
- Showcase page enhancements in `assets/enhance.js`: shareable `#component-name` anchors with copy-link, sticky group index, deep-link highlighting, keyboard focus styles, `/` search shortcut with live result count, skip link and back-to-top.
- `tools/showcase.test.mjs` (node:test): checks every spec has a card, every card description matches its spec, every interactive sample control has a handler, snippets cover every component, and the page loads the scripts in order.
- Swift contract tests covering every `VL<Name>` type, the design tokens and a construction smoke test.
- `tools/check_platform_parity.py` now checks that each adapter file declares `VL<Name>` on both platforms, that the Apple tests cover every type and that the Android module exists.
- Documentation: `CONTRIBUTING.md`, `SECURITY.md`, `.gitignore`, `.gitattributes` and this changelog.
- CI: Python checks and Node showcase tests run on every push; the macOS Swift build/test job lives in a separate manual workflow so blocked macOS runners never fail `main`.

### Changed

- Showcase card descriptions now match their component specs word for word.
- Component names follow the `VL<Name>` contract everywhere: LineScroller is now `VLLineScroller` in Swift and Compose.
- Interactive TextField and AccountChip samples now have handlers.
- README Android section documents the Gradle module.
- Apple minimum platforms raised to iOS 26 and macOS 26 (from iOS 17 and macOS 14), matching the Liquid Glass design target; the manual Apple workflow runs on `macos-26`.
