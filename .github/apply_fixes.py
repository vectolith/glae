import os

ROOT = "android/src/main/kotlin/com/vectolith/uiux"

def edit(path, subs):
    s = open(path, encoding="utf-8").read()
    for old, new, cnt in subs:
        n = s.count(old)
        if n != cnt:
            raise SystemExit(f"{path}: expected {cnt} of {old[:60]!r}, found {n}")
        s = s.replace(old, new)
    open(path, "w", encoding="utf-8").write(s)

edit(os.path.join(ROOT, "Components4.kt"), [
    ("import androidx.compose.material3.Icon\n",
     "import androidx.compose.material.icons.Icons\nimport androidx.compose.material3.Icon\n", 1),
])

edit("specs/icons/icons.json", [
    ('"material": "DeployedCode"', '"material": "ViewInAr"', 1),
    ('"material": "Database"', '"material": "Storage"', 1),
])

print("round 2 fixes applied")
