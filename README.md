# GLÆ

[![License: MIT](https://img.shields.io/badge/license-MIT-000000?style=flat-square)](LICENSE)
[![Components](https://img.shields.io/badge/components-101-000000?style=flat-square)](#components)
[![SwiftUI](https://img.shields.io/badge/SwiftUI-iOS%2026%20%7C%20macOS%2026-262624?style=flat-square)](apple/)
[![Jetpack Compose](https://img.shields.io/badge/Jetpack%20Compose-Android-262624?style=flat-square)](android/)
[![Showcase](https://img.shields.io/badge/showcase-glae.pages.dev-000000?style=flat-square)](https://glae.pages.dev)

GLÆ is a black and white component library in the Apple Liquid Glass style. Every component is defined once in a JSON spec and rendered twice: a SwiftUI view for Apple platforms and a Jetpack Compose composable for Android. Both sides are driven by the same design tokens, so the two platforms share one contract.

101 components. Live showcase with an interactive sample of every one: [glae.pages.dev](https://glae.pages.dev). Current version: 1.0.0 (see [CHANGELOG.md](CHANGELOG.md)).

## Components

Components by group, as they appear on the showcase page.

| Group | Count | Components |
| --- | --- | --- |
| Surfaces & controls | 8 | GlassSurface, Button, Card, Toggle, Chip, Slider, Stepper, SegmentedControl |
| Inputs & forms | 10 | TextField, TextArea, SearchBar, Checkbox, Radio, DatePicker, CopyField, QRPanel, FileDrop, SwipeAction |
| Selection & input | 7 | Select, DropdownMenu, NumberField, OTPField, PinPad, TagsInput, Rating |
| Pickers & time | 4 | TimePicker, Timeline, PullToRefresh, ScrollShade |
| Navigation | 13 | TopBar, BottomNav, PageHeader, SectionHeader, SegmentedTabs, Drawer, AccountChip, Footer, LineScroller, Breadcrumb, Pagination, Sidebar, SplitView |
| Overlays | 7 | Sheet, Alert, ActionSheet, Popover, ContextMenu, Banner, Toast |
| Feedback & status | 7 | Badge, VerifiedMark, ProgressLine, ProgressRing, LineLoader, Skeleton, EmptyState |
| Actions & status | 4 | FloatingActionButton, Tooltip, StatusPill, Kbd |
| Actions & messages | 3 | Snackbar, ConfirmDialog, OfflineBanner |
| Content & data | 12 | Chart, ListRow, ImageTile, StatTile, TokenIcon, Marquee, StepList, Checklist, Terminal, Avatar, AvatarStack, Wordmark |
| Planning & data | 3 | Calendar, KeyValueList, PageDots |
| Interaction & feedback | 4 | FocusRing, ResizablePanel, WebViewFrame, SyncIndicator |
| Chat | 4 | Composer, MessageBubble, TypingDots, Mascot |
| People & content | 3 | NotificationItem, ProfileHeader, CodeBlock |
| Media, input & data | 12 | VideoPlayer, AudioRecorder, MapPinCard, CoachMark, MediaGallery, Table, DataGrid, TreeView, MarkdownView, SegmentedToggle, ScrollableTabs, SafeAreaInset |

## How the pieces fit

```
specs/components/<name>.component.json      the contract for one component
specs/tokens/core.tokens.json               design tokens
specs/schemas/                              JSON schemas for specs and tokens
apple/adapter.json                          spec name -> Swift file
android/adapter.json                        spec name -> Kotlin file
apple/Sources/VectolithUIUX/VL*.swift       SwiftUI view per component
android/src/main/kotlin/com/vectolith/uiux/ Compose composable per component
assets/                                     showcase page, samples, tokens.css
tools/                                      validation and parity checks
```

A component spec lists the component's name, description, variants, the tokens it uses and its states:

```json
{"name":"Button","description":"Pill button on the Liquid Glass surface, black and white palette.","platforms":["apple","android"],"variants":["primary","secondary","ghost"],"tokens":["glass.fill","glass.edge","glass.sheen","color.white","color.black","radius.pill","motion.fast"],"states":["default","hover","pressed","disabled","focused","loading"]}
```

The two adapter files map each spec name to the file that implements it. Components are named `VL` plus the spec name on both platforms: `Button` is `VLButton` in `VLButton.swift` and `VLButton` in the package `com.vectolith.uiux`. One file can hold several components (`Components.kt`, `Forms.kt`, `Controls.kt` and others).

## Using it

### Apple (SwiftUI)

The Swift package is the `apple/` folder. `apple/Package.swift` declares the library product and module `VectolithUIUX`, for iOS 26 and macOS 26. The manifest is not at the repository root, so add the `apple/` folder as a local package, from Xcode (File > Add Package Dependencies > Add Local) or in `Package.swift`:

```swift
// Package.swift
dependencies: [
    .package(path: "../glae/apple")
],
targets: [
    .target(
        name: "MyApp",
        dependencies: [.product(name: "VectolithUIUX", package: "apple")]
    )
]
```

Then use the views and token constants directly:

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
                    .foregroundStyle(VLColor.white)
                VLTextField("Write a message", text: $message, onSend: { send(message) })
                VLButton("Continue", variant: .primary, loading: false) { send(message) }
            }
            .padding(VLSpace.s4)
        }
        .padding()
        .background(VLColor.black.ignoresSafeArea())
    }

    private func send(_ text: String) {
        // your code
    }
}
```

`VLGlassSurface` takes a style (`.surface`, `.bar`, `.pill`). `VLButton` takes a title, a variant (`.primary`, `.secondary`, `.ghost`), a `loading` flag and an action.

### Android (Jetpack Compose)

The Android sources are Kotlin files in `android/src/main/kotlin/com/vectolith/uiux`, package `com.vectolith.uiux`. The repository has a Gradle library module at `android/`: include it as a Gradle project (`include(":glae-android")` with `projectDir = file("../glae/android")`) or build it on its own. The components use Compose foundation, Material 3 and the Material icons.

```kotlin
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.vectolith.uiux.*

@Composable
fun WelcomeScreen() {
    var message by remember { mutableStateOf("") }
    Column(
        verticalArrangement = Arrangement.spacedBy(VLSpace.s4.dp),
        modifier = Modifier.fillMaxSize().background(VLColor.black).padding(16.dp),
    ) {
        VLTextField(
            placeholder = "Write a message",
            value = message,
            onValueChange = { message = it },
            onSend = { send(message) },
        )
        VLButton(title = "Continue", onClick = { send(message) })
    }
}

private fun send(text: String) {
    // your code
}
```

`VLGlassSurface(style, modifier) { }` takes a `VLGlassStyle` of `Surface`, `Bar` or `Pill`. `VLButton` takes `title`, `onClick`, and optional `variant` (`VLButtonVariant.Primary`, `Secondary`, `Ghost`), `loading` and `enabled`.

### Design tokens

All tokens live in `specs/tokens/core.tokens.json`, in the groups `color`, `glass`, `radius`, `space`, `motion`, `typography`, `icon`, `opacity`, `stroke`, `elevation`, `focus` and `z`. The palette is black and white: black canvas, white ink, greys for body and muted text, one danger tone, and syntax tones for code. The `glass` group holds the Liquid Glass fill, hover fill, edge, sheen, shadow and blur.

Each platform mirrors the tokens as constants with the same names:

| Token group | Swift (`VLTheme.swift`) | Compose (`Theme.kt`) |
| --- | --- | --- |
| color | `VLColor.black`, `VLColor.white`, `VLColor.line`, ... | `VLColor.black`, `VLColor.white`, `VLColor.line`, ... |
| radius | `VLRadius.card` (16), `VLRadius.pill` (999), ... | `VLRadius.card`, `VLRadius.pill`, ... |
| space | `VLSpace.s1` ... `VLSpace.s8` | `VLSpace.s1` ... `VLSpace.s8` |
| motion | `VLMotion.fast` (0.12s), `VLMotion.normal`, `VLMotion.easing` | `VLMotion.fast` (120ms), `VLMotion.normal`, `VLMotion.easing` |
| typography, icon, opacity, stroke, elevation, focus, z | `VLTypography`, `VLIcon`, `VLOpacity`, `VLStroke`, `VLElevation`, `VLFocus`, `VLZ` | same objects |

For web builds, `assets/tokens.css` mirrors the colour, glass, radius and motion tokens as CSS custom properties (`--vl-color-*`, `--vl-glass-*`, `--vl-radius-*`, `--vl-motion-*`).

## Checks

The Python checks (3.12, standard library only) and a Node test for the showcase data run in GitHub Actions (`.github/workflows/ci.yml`). The Swift package tests live in a separate manual workflow (`.github/workflows/apple.yml`) because macOS runners are not available on this account.

```
python3 tools/validate_specs.py
python3 tools/check_platform_parity.py
python3 tools/check_token_drift.py
node --test tools/showcase.test.mjs
swift test --package-path apple   # manual: .github/workflows/apple.yml
```

| Script | What it checks |
| --- | --- |
| `validate_specs.py` | `core.tokens.json` has the required sections; every component spec has `name`, `platforms`, `variants` and `tokens`; both `apple` and `android` are listed; every token a spec names exists in the tokens file |
| `check_platform_parity.py` | every component spec has an entry in `apple/adapter.json` and `android/adapter.json`, and the file each entry points to exists |
| `check_token_drift.py` | every token in `core.tokens.json` (groups `color`, `radius`, `motion`, `space`, `typography`, `icon`, `opacity`, `stroke`, `elevation`, `focus`, `z`) is present in `VLTheme.swift` and `Theme.kt` |
| `showcase.test.mjs` | every spec has a showcase card, every card's description matches its spec, every interactive sample has its handler, no duplicate ids, and the page's snippets and anchors cover every card |

The Apple package has an XCTest target, `apple/Tests/VectolithUIUXTests`, with contract checks on the palette, radii and token constants plus a compile-level smoke test that builds every `VL*` view.

## Adding a component

1. Add `specs/components/<name>.component.json` with `name`, `description`, `platforms` (both `apple` and `android`), `variants`, `tokens` and `states`. The schema is `specs/schemas/component.schema.json`.
2. Add the SwiftUI view `VL<Name>` under `apple/Sources/VectolithUIUX/` and register the spec name in `apple/adapter.json` with its path, for example `"Sources/VectolithUIUX/VL<Name>.swift"`.
3. Add the Compose composable `VL<Name>` under `android/src/main/kotlin/com/vectolith/uiux/` and register the spec name in `android/adapter.json` with its path under `src/main/kotlin/com/vectolith/uiux/`.
4. Add a sample for the showcase page in `assets/` so the component appears on the page with its description and a live sample.
5. Run `python3 tools/gen_snippets.py` to refresh the showcase usage snippets, add an entry to `CHANGELOG.md`, then run the checks above.

## Showcase page

`index.html` redirects to `assets/preview.html`. The page builds its cards from a set of scripts:

- `showcase.js` holds the base sample data for most groups.
- `components-extra.js`, `components-more.js` and `components-next.js` add the newer groups. `components-next.js` loads `next-groups.js`, the `next-*` and `last-tone.js` passes, `generalise.js` (neutral sample wording), `next-candidates.js` (the media, input and data components) and `quality-pass.js` (richer interactive samples).
- `assets/tokens.css` holds the CSS variables the samples use.

Every card shows the component name, a short description, an interactive sample, a copyable Swift and Compose snippet, and a Spec link to `specs/components/` on GitHub. Cards have shareable anchors (`#component-name`), the page has a search field, a sticky group index, keyboard focus order and a back-to-top button. The header count is computed from the cards on the page.

## Repository layout

```
.github/workflows/ci.yml    Python checks, showcase data tests, Swift build/test
specs/
  components/               101 component specs
  schemas/                  component.schema.json, design-token.schema.json
  tokens/core.tokens.json   design tokens
apple/
  Package.swift             VectolithUIUX library, iOS 26 / macOS 26
  adapter.json
  Sources/VectolithUIUX/    102 Swift files: 101 views plus VLTheme.swift
  Tests/VectolithUIUXTests/ contract and smoke tests
android/
  build.gradle.kts          Gradle library module (com.vectolith.uiux)
  settings.gradle.kts       standalone project wrapper
  adapter.json
  src/main/kotlin/com/vectolith/uiux/  63 Kotlin files
assets/                     showcase page (preview.html), sample scripts, tokens.css, CSS passes
index.html                  redirects to assets/preview.html
tools/                      validation, parity, token and showcase tests, snippet generator
CHANGELOG.md
CONTRIBUTING.md
SECURITY.md
LICENSE
README.md
```

## Licence

MIT. See [LICENSE](LICENSE). Copyright (c) 2026 Vectolith.
