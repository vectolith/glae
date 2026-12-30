import os, sys

ROOT = "android/src/main/kotlin/com/vectolith/uiux"

def edit(fn, subs):
    p = os.path.join(ROOT, fn)
    s = open(p, encoding="utf-8").read()
    for old, new, cnt in subs:
        n = s.count(old)
        if n != cnt:
            raise SystemExit(f"{fn}: expected {cnt} of {old[:60]!r}, found {n}")
        s = s.replace(old, new)
    open(p, "w", encoding="utf-8").write(s)

for fn in ["Chat.kt","Chrome.kt","Components.kt","Components2.kt","Components3.kt",
           "Components4.kt","Components5.kt","Components6.kt","Overlays.kt","Rows.kt","ScrollShade.kt"]:
    edit(fn, [("import androidx.compose.foundation.layout.matchParentSize\n", "", 1)])

edit("AvatarStack.kt", [
    ("import androidx.compose.foundation.clickable\n",
     "import androidx.compose.foundation.clickable\nimport androidx.compose.foundation.focusable\n", 1),
])

edit("BookingCard.kt", [
    ('    when: String = "Fri, 3 Jan \u00b7 10:00",', '    whenText: String = "Fri, 3 Jan \u00b7 10:00",', 1),
    ("Text(when, color", "Text(whenText, color", 1),
])

edit("Calendar.kt", [
    ("val selected = date == selection", "val isSelected = date == selection", 1),
    ("if (selected) theme.accent else Color.Transparent", "if (isSelected) theme.accent else Color.Transparent", 1),
    ("if (today && !selected)", "if (today && !isSelected)", 1),
    ("semantics { contentDescription = date.toString(); if (selected) selected = true }",
     "semantics { contentDescription = date.toString(); this.selected = isSelected }", 1),
    ("if (selected) theme.onAccent else theme.ink", "if (isSelected) theme.onAccent else theme.ink", 1),
])

edit("Chrome.kt", [
    ("import androidx.compose.material3.Icon\n",
     "import androidx.compose.material.icons.Icons\nimport androidx.compose.material3.Icon\n", 1),
    ('        alignment = if (side == "right") Alignment.TopEnd else Alignment.TopStart,',
     '        contentAlignment = if (side == "right") Alignment.TopEnd else Alignment.TopStart,', 1),
])

edit("Components.kt", [
    ("import androidx.compose.animation.core.animateDpAsState\n",
     "import androidx.compose.animation.core.animateDpAsState\nimport androidx.compose.animation.core.animateFloat\n", 1),
])

edit("Components5.kt", [
    ("import androidx.compose.animation.core.animateFloatAsState\n",
     "import androidx.compose.animation.core.animateFloatAsState\nimport androidx.compose.animation.core.animateFloat\nimport androidx.compose.animation.core.rememberInfiniteTransition\n", 1),
])

edit("Components6.kt", [
    ("TextOverflow.MiddleEllipsis", "TextOverflow.Ellipsis", 2),
])

edit("DonutChart.kt", [
    ("import androidx.compose.foundation.Canvas\n",
     "import androidx.compose.foundation.Canvas\nimport androidx.compose.foundation.background\n", 1),
])

edit("FeedbackForm.kt", [
    ("message.isEmpty)", "message.isEmpty())", 4),
])

edit("FilterBar.kt", [
    ("                        selected = on\n", "                        this.selected = on\n", 1),
])

edit("GroupedList.kt", [
    ("                                    selected = on\n", "                                    this.selected = on\n", 1),
])

edit("MultiSelectList.kt", [
    ("import androidx.compose.ui.semantics.Role\n",
     "import androidx.compose.ui.semantics.Role\nimport androidx.compose.ui.semantics.contentDescription\n", 1),
    ("                                selected = on\n", "                                this.selected = on\n", 1),
])

edit("Icons.kt", [
    ("import androidx.compose.material.icons.rounded.Database\n",
     "import androidx.compose.material.icons.rounded.Storage\n", 1),
    ("import androidx.compose.material.icons.rounded.DeployedCode\n",
     "import androidx.compose.material.icons.rounded.ViewInAr\n", 1),
    ("val `container`: ImageVector get() = Icons.Rounded.DeployedCode",
     "val `container`: ImageVector get() = Icons.Rounded.ViewInAr", 1),
    ("val `database`: ImageVector get() = Icons.Rounded.Database",
     "val `database`: ImageVector get() = Icons.Rounded.Storage", 1),
])

edit("OTPField.kt", [
    ('onCodeChange(String(chars).replace(" ", "").take(length))',
     'onCodeChange(chars.joinToString("").replace(" ", "").take(length))', 1),
])

edit("PasswordField.kt", [
    ("import androidx.compose.material3.Text\n",
     "import androidx.compose.material3.Text\nimport androidx.compose.ui.text.font.FontWeight\n", 1),
])

edit("RangeSlider.kt", [
    ("        HStack {", "        Row {", 1),
])

edit("ReactionBar.kt", [
    ("                            selected = isOn\n", "                            this.selected = isOn\n", 1),
])

edit("SortMenu.kt", [
    ("                                selected = index == current\n", "                                this.selected = index == current\n", 1),
])

edit("SortableChipRow.kt", [
    ("                        selected = on\n", "                        this.selected = on\n", 1),
])

edit("StopwatchDisplay.kt", [
    ("            verticalAlignment = Alignment.CenterHorizontally,",
     "            horizontalAlignment = Alignment.CenterHorizontally,", 1),
])

print("android fixes applied")
