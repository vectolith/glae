# Contributing to GLÆ

GLÆ keeps one contract per component: a JSON spec, a SwiftUI view and a Jetpack Compose composable, all driven by the same design tokens. Changes go directly to `main`; pull requests are not required.

## Components by group

Components by group, as they appear on the showcase page.

| Group | Count | Components |
| --- | --- | --- |
| Surfaces & controls | 8 | GlassSurface, Button, Card, Toggle, Chip, Slider, Stepper, SegmentedControl |
| Inputs & forms | 10 | TextField, TextArea, SearchBar, Checkbox, Radio, DatePicker, CopyField, QRPanel, FileDrop, SwipeAction |
| Navigation | 14 | TopBar, BottomNav, PageHeader, SectionHeader, SegmentedTabs, Drawer, AccountChip, Footer, LineScroller, Breadcrumb, Pagination, Sidebar, SplitView, IndexScrubber |
| Overlays | 7 | Sheet, Alert, ActionSheet, Popover, ContextMenu, Banner, Toast |
| Feedback & status | 7 | Badge, VerifiedMark, ProgressLine, ProgressRing, LineLoader, Skeleton, EmptyState |
| Content & data | 12 | Chart, ListRow, ImageTile, StatTile, TokenIcon, Marquee, StepList, Checklist, Terminal, Avatar, AvatarStack, Wordmark |
| Chat | 4 | Composer, MessageBubble, TypingDots, Mascot |
| Selection & input | 7 | Select, DropdownMenu, NumberField, OTPField, PinPad, TagsInput, Rating |
| Actions & status | 4 | FloatingActionButton, Tooltip, StatusPill, Kbd |
| Planning & data | 5 | Calendar, KeyValueList, PageDots, DateChip, CountdownDisplay |
| Pickers & time | 4 | TimePicker, Timeline, PullToRefresh, ScrollShade |
| Interaction & feedback | 4 | FocusRing, ResizablePanel, WebViewFrame, SyncIndicator |
| Actions & messages | 3 | Snackbar, ConfirmDialog, OfflineBanner |
| People & content | 3 | NotificationItem, ProfileHeader, CodeBlock |
| Media, input & data | 12 | VideoPlayer, AudioRecorder, MapPinCard, CoachMark, MediaGallery, Table, DataGrid, TreeView, MarkdownView, SegmentedToggle, ScrollableTabs, SafeAreaInset |
| Forms & input | 11 | PasswordField, PhoneInput, CurrencyField, UnitField, RangeSlider, Combobox, MultiSelectList, WeekStrip, PasswordStrength, SignaturePad, CountryPicker |
| Chat & social | 12 | ReactionBar, MessageReactions, AttachmentTile, VoiceNoteBubble, LinkPreviewCard, ChatListItem, PhotoCarousel, ChatDateDivider, SystemMessageRow, ReadReceipt, ReplyPreview, PinnedBanner |
| Data display | 14 | BarChart, DonutChart, Sparkline, Heatmap, GoalRing, PriceRow, OrderStatusTracker, SettingsRow, PresenceDot, GaugeChart, FunnelChart, BulletChart, UptimeBar, CompositionBar |
| Feedback & system | 6 | ErrorState, RetryBanner, ConnectivityPill, LiveDot, WizardHeader, TimerRing |
| Pickers & filters | 6 | DateRangePicker, FilterBar, SortMenu, SortableChipRow, SearchSuggestionRow, ColorPicker |
| Layout & lists | 11 | StickyHeader, GroupedList, SectionFooter, Footnote, ToolbarBar, BottomActionBar, DragReorderList, FloatingPanel, KeyboardShortcutSheet, Accordion, KanbanColumn |
| Commerce | 9 | ProductCard, CartLine, CouponField, PaymentMethodRow, BrandMark, ReceiptCard, PlanCard, SubscriptionRow, UsageCard |
| Content & people | 7 | ReviewCard, StarSummary, NewsCard, EventCard, LeaderboardRow, ContactCard, PersonRow |
| Flows & feedback | 4 | QuoteBlock, InfoPanel, LoadingOverlay, ProgressSteps |
| Media & capture | 8 | ShareSheet, Lightbox, StoryViewer, StickerPicker, ImageCropper, MediaMosaic, CameraControls, VideoTrimmer |
| Learning & surveys | 7 | Flashcard, PollCard, QuizCard, RatingPrompt, SurveyScale, FeedbackForm, FormErrorSummary |
| Prompts & paywalls | 4 | UpdatePrompt, PaywallSheet, PaywallBanner, ComparisonTable |
| Travel & tracking | 5 | MapPreviewCard, TrackingCard, TripCard, BoardingPass, SeatMap |
| Tasks & files | 10 | NoteEditor, TaskRow, ReminderRow, FolderRow, FileCard, UploadProgress, StopwatchDisplay, StorageMeter, SubtaskList, DueDateChip |
| Money & assets | 11 | BalanceCard, TransactionRow, CurrencyPicker, ExchangeRateRow, AssetRow, AmountKeypad, InvoiceCard, BudgetMeter, TipSelector, CardFace, SplitBillRow |
| Shop & checkout | 10 | StoreCard, DealBadge, WishlistButton, SizeSelector, OrderItemRow, RefundStatus, AddressCard, ShippingOptionRow, PriceBreakdown, BundleCard |
| Comments & activity | 5 | FollowButton, CommentItem, MentionChip, HashtagChip, ThreadLine |
| Calls & voice | 5 | CallControls, CallParticipantTile, RecordingIndicator, VoiceWaveform, MissedCallRow |
| Meetings & booking | 6 | AgendaRow, MeetingLinkRow, AttendeeRow, TimeSlotGrid, BookingCard, AvailabilityGrid |
| Device & security | 7 | PermissionRow, SecurityKeyRow, TwoFactorRow, SessionRow, DeviceRow, RecoveryCodes, LoginAlert |
| Developer | 19 | DiffView, LogViewer, StackTraceBlock, JSONViewer, ApiEndpointRow, EnvVarRow, ApiKeyRow, IconGrid, CommandPalette, IssueRow, WebhookRow, RepoCard, InstallCommand, DependencyRow, OutlinePanel, TraceSpan, ReviewComment, PackageCard, CodeTabs |
| Git & CI | 7 | BranchSelector, CommitRow, PullRequestCard, PipelineSteps, TestResultRow, CoverageBar, BuildStatusBadge |
| Health & habits | 8 | WorkoutRow, StreakCalendar, WaterTracker, MedicationRow, HeartRateChart, SleepChart, MealRow, VaccineRow |

## Adding a component

1. Add `specs/components/<name>.component.json` with `name`, `description`, `platforms` (`["apple", "android"]`), `variants`, `tokens` and `states`. The schema is `specs/schemas/component.schema.json`; every token must exist in `specs/tokens/core.tokens.json`.
2. Add `VL<Name>` in `apple/Sources/VectolithUIUX/VL<Name>.swift` (a `public struct VL<Name>: View`) and register it in `apple/adapter.json`. Add `VL<Name>.self` to `apple/Tests/VectolithUIUXTests/VLContractTests.swift`.
3. Add `VL<Name>` in `android/src/main/kotlin/com/vectolith/uiux/` (a `@Composable fun VL<Name>(…)`) and register it in `android/adapter.json` using the path under `src/main/kotlin/`.
4. Add the component to a group in `specs/showcase/samples.json` with its live sample markup. The card description comes from the spec automatically; every interactive control in the sample needs a handler in `assets/showcase.js`.
5. Run `python3 tools/gen_showcase.py` to refresh `assets/showcase-data.js` (descriptions, tokens, states, SwiftUI and Compose usage snippets and samples). Commit the regenerated file.
6. Update `CHANGELOG.md`.

## API parity

Every component keeps one API across SwiftUI and Compose. Each spec carries an `api.params` list that is the contract: parameter names, order, canonical types, required/optional state, defaults and callback names must match on both platforms. `tools/check_platform_parity.py` rebuilds that list from the sources and fails CI on any drift.

- Swift closure labels and Compose callback parameters use the same `onX` names (`onTap`, `onSelect`, `onChange`). Content closures (`content`, `leading`, `trailing`, `sidebar`, `detail`, `bar`) are exempt.
- SwiftUI uses `Binding<T>` where Compose takes a value plus a callback. That is the one intentional idiom difference: the spec entry carries `"binding": true` and names the Compose callback in `"onChange"` (or the Swift parameter in `"apple"` when the names differ). Modal presentation bindings (`isPresented`) map to the Compose dismiss callback named in `"android"`.
- Platform-only parameters are listed under `api.platformOnly`; Android's explicit `enabled` parameter and `PullToRefresh.state` are the only current entries.
- Shared enum / value types use a nested Swift enum or a top-level `VL…` type on each platform; the canonical type is recorded in the spec.
- `python3 tools/gen_api_specs.py` refreshes every spec `api` block, both adapter `api` maps and this contract from the sources.

## Checks

```
python3 tools/validate_specs.py
python3 tools/check_platform_parity.py
python3 tools/check_token_drift.py
python3 tools/check_quality.py
python3 tools/gen_icons.py --check
python3 tools/gen_showcase.py --check
node --test tools/showcase.test.mjs
swiftc -parse apple/Sources/VectolithUIUX/*.swift   # Linux syntax check in ci.yml
swift test --package-path apple   # manual workflow: .github/workflows/apple.yml
```

The Python scripts and `tools/gen_showcase.py` need only the standard library. `tools/check_quality.py` enforces the source rules that are not visible in generated output: adapter hygiene, no literal colours or unguarded UIKit APIs, icons only from `specs/icons/icons.json`, no placeholder glyphs, Compose touch targets of at least 44dp, defined CSS variables and complete theme blocks, and matching component counts across the showcase, README and CONTRIBUTING. The Node test needs Node 20 or newer and fails if `assets/showcase-data.js` is stale. The Swift tests need Xcode 26+ on macOS (iOS 26 / macOS 26).

## Building the Android library

`android/` is a Gradle library module (Android Gradle Plugin 8.7, Kotlin 2.0, Compose BOM 2024.12.01, minSdk 26, compileSdk 35). A consuming app can include it directly:

```kotlin
// settings.gradle.kts
include(":glae-android")
project(":glae-android").projectDir = file("../glae/android")
```

Or build it standalone from the `android/` folder with Gradle 8.9+ and an Android SDK.

## Style

- Default palette is black and white: black canvas, white ink, greys for body text, one danger tone, syntax tones for code. Components paint with the `VLTheme` roles through `theme.*` / `LocalVLTheme.current` / `.vlTheme(_:)`, never with literal colours, so a consumer theme can override them. The showcase uses the matching `--vl-theme-*` variables from `assets/tokens.css`.
- Liquid Glass surfaces come from the `glass` tokens; on Apple they render through SwiftUI's native `glassEffect(_:in:)` (see `VLGlass.swift`), tinted by the theme's `glassFillTop` role.
- Interactive controls are at least 44pt, carry accessibility labels and honour disabled, focused and pressed states.
- UI on the showcase page follows `assets/tokens.css`; no other brand names, GLÆ only.
- Keep the component contract shared: no platform-only variants that the spec does not describe.
