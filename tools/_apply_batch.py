import pathlib, re

root = pathlib.Path('android/src/main/kotlin/com/vectolith/uiux')
for f in root.glob('*.kt'):
    s = f.read_text()
    ns = re.sub(r'@Composable\s*\n((?:enum class[^\n]*\n)+)(\s*\n)fun ',
                lambda m: m.group(1) + m.group(2) + '@Composable\nfun ', s)
    if ns != s:
        f.write_text(ns)

p = pathlib.Path('apple/Sources/VectolithUIUX/VLTwoFactorRow.swift')
s = p.read_text()
s = s.replace('@Environment(\\.isEnabled) private var (isEnabled && enabled)', '@Environment(\\.isEnabled) private var isEnabled')
p.write_text(s)

p = root / 'Controls.kt'
s = p.read_text()
if 'import androidx.compose.runtime.mutableStateOf' not in s:
    s = s.replace('import androidx.compose.runtime.getValue\n', 'import androidx.compose.runtime.getValue\nimport androidx.compose.runtime.mutableStateOf\nimport androidx.compose.runtime.setValue\n', 1)
    p.write_text(s)

p = root / 'ConfirmDialog.kt'
s = p.read_text()
s = s.replace('VLGlassSurface(VLGlassStyle.Surface, modifier.widthIn(', 'VLGlassSurface(VLGlassStyle.Surface, Modifier.widthIn(')
p.write_text(s)

p = root / 'DropdownMenu.kt'
s = p.read_text()
s = s.replace('    enabled: Boolean = true,\n) {\n    val theme = LocalVLTheme.current\n    var open', '    enabled: Boolean = true,\n    modifier: Modifier = Modifier,\n) {\n    val theme = LocalVLTheme.current\n    var open', 1)
p.write_text(s)

p = root / 'Select.kt'
s = p.read_text()
s = s.replace('    error: String? = null,\n    enabled: Boolean = true,\n) {', '    error: String? = null,\n    enabled: Boolean = true,\n    modifier: Modifier = Modifier,\n) {', 1)
p.write_text(s)

p = root / 'IconGrid.kt'
s = p.read_text()
s = s.replace('contentDescription = "Icon $name"', 'contentDescription = "Icon ${item.name}"')
s = s.replace('VLIconView(vector, tint = if (active) theme.onAccent else theme.ink, size = VLIcon.large.dp)', 'VLIconView(item.icon, tint = if (active) theme.onAccent else theme.ink, size = VLIcon.large.dp)')
s = s.replace('Text(name, color = if (active) theme.onAccent else theme.inkMuted', 'Text(item.name, color = if (active) theme.onAccent else theme.inkMuted')
p.write_text(s)

p = root / 'LineScroller.kt'
s = p.read_text()
if 'import androidx.compose.foundation.layout.Column' not in s:
    s = s.replace('import androidx.compose.foundation.layout.Box\n', 'import androidx.compose.foundation.layout.Box\nimport androidx.compose.foundation.layout.Column\n', 1)
    p.write_text(s)

p = root / 'Components4.kt'
s = p.read_text()
if 'import androidx.compose.foundation.layout.fillMaxSize' not in s:
    s = s.replace('import androidx.compose.foundation.layout.fillMaxWidth\n', 'import androidx.compose.foundation.layout.fillMaxSize\nimport androidx.compose.foundation.layout.fillMaxWidth\n', 1)
    p.write_text(s)
