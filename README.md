# GLÆ

Apple-style components: Liquid Glass surfaces, black and white palette, one contract shared by the Apple and Android implementations.

101 components: GlassSurface, Button, Card, TextField, Toggle, SegmentedControl, SegmentedTabs, BottomNav, Avatar, AvatarStack, Badge, VerifiedMark, LineLoader, ProgressLine, ProgressRing, LineScroller, ListRow, ImageTile, Sheet, Alert, ActionSheet, Popover, ContextMenu, Toast, Banner, EmptyState, Skeleton, Chip, SearchBar, Slider, Stepper, DatePicker, SwipeAction, SectionHeader, Checkbox, Radio, TextArea, CopyField, QRPanel, Chart, TopBar, Footer, Wordmark, PageHeader, Drawer, Marquee, StatTile, TokenIcon, AccountChip, FileDrop, StepList, Checklist, Composer, MessageBubble, TypingDots, Mascot, Terminal, Calendar, DropdownMenu, Select, NumberField, PinPad, OTPField, Rating, TagsInput, PageDots, Tooltip, FloatingActionButton, Kbd, StatusPill, KeyValueList, TimePicker, Timeline, PullToRefresh, ScrollShade, FocusRing, SyncIndicator, Breadcrumb, Pagination, Sidebar, SplitView, ResizablePanel, WebViewFrame, Snackbar, ConfirmDialog, NotificationItem, ProfileHeader, CodeBlock, OfflineBanner, VideoPlayer, AudioRecorder, MapPinCard, CoachMark, MediaGallery, Table, DataGrid, TreeView, MarkdownView, SegmentedToggle, ScrollableTabs, SafeAreaInset.


## Layout

- `specs/tokens/core.tokens.json`: the design tokens (colour, radius, motion, glass).
- `specs/components/*.json`: the component contract; renderings live in the consuming apps and the spec is the shared contract.
- `specs/schemas/`: JSON schemas the specs validate against.
- `apple/`: SwiftUI implementation.
- `android/`: Jetpack Compose implementation.
- `assets/`: `tokens.css`, `preview.html`, `showcase.js`, `components-extra.js`, `components-more.js`, `components-next.js`, and the `next-*.js` passes with `generalise.js`, the public showcase at glae.pages.dev that names every component, describes it and renders a live sample.
- `tools/`: validation and parity checks.

## Checks

```
python3 tools/validate_specs.py
python3 tools/check_platform_parity.py
python3 tools/check_token_drift.py
```
