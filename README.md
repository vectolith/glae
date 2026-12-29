# GLÆ

Apple-style components for Vectolith apps: Liquid Glass surfaces, black and white palette, one contract shared by the Apple and Android implementations.

57 components: GlassSurface, Button, Card, TextField, Toggle, SegmentedControl, SegmentedTabs, BottomNav, Avatar, AvatarStack, Badge, VerifiedMark, LineLoader, ProgressLine, ProgressRing, LineScroller, ListRow, ImageTile, Sheet, Alert, ActionSheet, Popover, ContextMenu, Toast, Banner, EmptyState, Skeleton, Chip, SearchBar, Slider, Stepper, DatePicker, SwipeAction, SectionHeader, Checkbox, Radio, TextArea, CopyField, QRPanel, Chart, TopBar, Footer, Wordmark, PageHeader, Drawer, Marquee, StatTile, TokenIcon, AccountChip, FileDrop, StepList, Checklist, Composer, MessageBubble, TypingDots, Mascot, Terminal.

## Layout

- `specs/tokens/core.tokens.json`: the design tokens (colour, radius, motion, glass).
- `specs/components/*.json`: the component contract. Web, React and React Native renderings live in the consuming apps (pluco and blud); the spec is the shared contract.
- `specs/schemas/`: JSON schemas the specs validate against.
- `apple/`: SwiftUI implementation.
- `android/`: Jetpack Compose implementation.
- `assets/`: `tokens.css` and `preview.html`, the page at glae.pages.dev that shows every component as app UI.
- `tools/`: validation and parity checks.

## Checks

```
python3 tools/validate_specs.py
python3 tools/check_platform_parity.py
python3 tools/check_token_drift.py
```
