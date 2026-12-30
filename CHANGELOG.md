# Changelog

All notable changes to GLÆ are recorded here. The format follows [Keep a Changelog](https://keepachangelog.com/en/1.1.0/) and the project uses [Semantic Versioning](https://semver.org/).

## [Unreleased]

### Added

- 43 new general-purpose components, each with a JSON spec, a SwiftUI view, a Compose composable, a live showcase sample and usage snippets: BalanceCard, TransactionRow, CurrencyPicker, ExchangeRateRow, AssetRow (money and assets); StoreCard, DealBadge, WishlistButton, SizeSelector, OrderItemRow (shop and checkout); FollowButton, CommentItem, MentionChip, HashtagChip, ThreadLine (comments and activity); CallControls, CallParticipantTile, RecordingIndicator, VoiceWaveform, MissedCallRow (calls and voice); AgendaRow, MeetingLinkRow, AttendeeRow, TimeSlotGrid, BookingCard (meetings and booking); PermissionRow, SecurityKeyRow, TwoFactorRow, SessionRow, DeviceRow (device and security); DiffView, LogViewer, StackTraceBlock, JSONViewer, ApiEndpointRow, EnvVarRow, ApiKeyRow, IconGrid (developer); BranchSelector, CommitRow, PullRequestCard, PipelineSteps, TestResultRow (git and CI).
- 44 new developer icons in `specs/icons/icons.json` (147 semantic icons in total): terminal, code, data object, git branch, commit, merge, diff, bug, build, science, package, rocket, container, database, server, cloud, webhook, api, unlock, memory, wifi, network, fork, pipeline, checklist, unfold more and less, undo, redo, plus the earlier call, card, device and health icons — all real Material Symbols Rounded paths with SF Symbol and Material icon names.
- `BrandMark` component and shared icon system: `specs/icons/icons.json` is the single map of 104 semantic icons (SF Symbol name, Material icon, Material Symbols Rounded path) and 11 real monochrome brand marks (Visa, Mastercard, American Express, Discover, PayPal, Apple Pay, Google Pay, Apple, Google, GitHub, X); `tools/gen_icons.py` generates `VLSymbol`/`VLIconView`, `VLBrandMark` with the shared SVG paths, `VLIcons`/`VLBrandMark` for Compose, `assets/brand/*.svg` and Android vector drawables. Every placeholder glyph and hand-drawn icon across the SwiftUI views, Compose composables and showcase samples now uses the real platform icon or brand mark.
- 30 new general-purpose components, each with a JSON spec, a SwiftUI view, a Compose composable, a live showcase sample and usage snippets: ShareSheet, Lightbox, StoryViewer, StickerPicker, ImageCropper, MediaMosaic (media and capture); Flashcard, PollCard, QuizCard, RatingPrompt, SurveyScale, FeedbackForm, FormErrorSummary (learning and surveys); UpdatePrompt, PaywallSheet, PaywallBanner, ComparisonTable (prompts and paywalls); NoteEditor, TaskRow, ReminderRow, FolderRow, FileCard, UploadProgress, StopwatchDisplay (tasks and files); MapPreviewCard, TrackingCard, TripCard (travel and tracking); DragReorderList, FloatingPanel, KeyboardShortcutSheet (layout and lists).
- 30 new general-purpose components, each with a JSON spec, a SwiftUI view, a Compose composable, a live showcase sample and usage snippets: DateRangePicker, FilterBar, SortMenu, SortableChipRow, SearchSuggestionRow (pickers and filters); StickyHeader, GroupedList, SectionFooter, Footnote, ToolbarBar, BottomActionBar (layout and lists); ProductCard, CartLine, CouponField, PaymentMethodRow, ReceiptCard, PlanCard, SubscriptionRow, UsageCard (commerce); ReviewCard, StarSummary, NewsCard, EventCard, LeaderboardRow, ContactCard, PersonRow (content and people); QuoteBlock, InfoPanel, LoadingOverlay, ProgressSteps (flows and feedback).
- 30 new general-purpose components, each with a JSON spec, a SwiftUI view, a Compose composable, a live showcase sample and usage snippets: PasswordField, PhoneInput, CurrencyField, UnitField, RangeSlider, Combobox, MultiSelectList, WeekStrip (forms and input); ReactionBar, MessageReactions, AttachmentTile, VoiceNoteBubble, LinkPreviewCard, ChatListItem, PhotoCarousel (chat and social); BarChart, DonutChart, Sparkline, Heatmap, GoalRing, PriceRow, OrderStatusTracker, SettingsRow, PresenceDot (data display); ErrorState, RetryBanner, ConnectivityPill, LiveDot, WizardHeader, TimerRing (feedback and system).
- `VLPressableStyle` on Apple: a shared pressed-state button style using the theme motion token.
- `tools/gen_snippets.py` now understands generic angle brackets, multi-argument closures and integer arrays, so generated SwiftUI and Compose usage snippets skip defaulted closures and stay compilable; existing snippets were refreshed with the fix.
- Quality sweep fixes: Android `VLTextField`, `VLKbd`, `VLOTPField`, `VLStatusPill` and `VLQRPanel` use theme roles instead of literal colours, and Apple `VLSlider` and `VLToggle` use the theme glass shadow.
- Theme roles: 32 semantic colour roles in the `theme` group of `specs/tokens/core.tokens.json` (canvas, surfaces, ink, lines, accent, danger, scrim, QR, glass and syntax roles). Black and White stays the default theme.
- SwiftUI theming: `VLTheme` with `EnvironmentValues.vlTheme` and the `.vlTheme(_:)` view modifier in `VLTheme.swift`. Every `VL*` view now reads its colours from `@Environment(\.vlTheme)` instead of the fixed `VLColor` constants.
- Compose theming: `VLTheme`, `LocalVLTheme` and the `vlTheme` getter in `Theme.kt`. Every composable reads its colours from the active theme.
- Showcase theme control: `assets/preview.html` has a theme switcher (Black & white default, Ocean, Sunset); `assets/tokens.css` exposes the roles as `--vl-theme-*` custom properties plus the two example themes via `data-theme`. Showcase samples paint with the role variables, so the page recolours when the theme changes.
- `tools/check_token_drift.py` now checks the `theme` group against `VLTheme.swift` and `Theme.kt`, and `specs/schemas/design-token.schema.json` allows the `theme` group.

### Changed

- `TypingDots` redesigned as a rounded glass speech bubble with a small two-dot tail at the lower left: the three dots inside now animate in an iMessage-style sequence (opacity 0.35 → 1 with a small scale bump, staggered 0.2s per dot) on SwiftUI (native Liquid Glass in a combined bubble-and-tail shape, `withAnimation` repeatForever), Compose (`rememberInfiniteTransition`) and the showcase sample (CSS `@keyframes`); static only under reduced motion or when paused.
- Apple glass now uses SwiftUI's native Liquid Glass (`glassEffect(_:in:)`, iOS 26 / macOS 26) instead of hand-built materials: `VLGlassSurface` applies the native effect in the theme's tint and shape (with hairline edge and soft shadow), `VLGlass` exposes the tinted `Glass` configuration, and every glass component — cards, buttons, chips, fields, bars, sheets, alerts, action sheets, popovers, menus, toasts, banners and overlays — uses it. `.thinMaterial` and `.ultraThinMaterial` backdrops are gone from the Swift sources, and `GlassEffectContainer` groups related glass elements in bottom nav, sheets, alerts, action sheets, popovers, menus, toasts, snackbars, tooltips, steppers, pagination, OTP fields, chart range pills and the QR panel so they blend and morph natively.
- Showcase rebuilt as one system: `tools/gen_showcase.py` generates `assets/showcase-data.js` from the component specs, design tokens, `specs/showcase/samples.json` and the Swift/Compose signatures; `assets/preview.html` + `tokens.css` + `showcase.css` + `showcase.js` replace the stacked patch scripts. Cards show tokens and states, copyable SwiftUI and Compose usage, `#component-name` anchors, a sticky group index, live search count, theme switch and every interactive sample works. Duplicate `Navigation` groups merged; sample ids made unique.
- README trimmed to a short front page: badges, intro, what's inside, minimal SwiftUI and Compose examples, theming, checks and licence. The component group table and the step-by-step "Adding a component" guide moved to `CONTRIBUTING.md`, and the README points to `glae.pages.dev` for the full component list.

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
