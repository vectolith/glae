"""Shared parser and canonical API model for the Swift <-> Compose parity checker."""
import json
import pathlib
import re

ROOT = pathlib.Path(__file__).resolve().parent.parent
APPLE_ADAPTER = ROOT / "apple" / "adapter.json"
ANDROID_ADAPTER = ROOT / "android" / "adapter.json"
SPECS = ROOT / "specs" / "components"

# Swift Binding<T> <-> Kotlin value + callback pairs.  This is the one intentional
# difference between the two APIs: SwiftUI binds state, Compose lifts it with a callback.
# value=None marks a presentation binding that maps to a callback only on Android.
BINDINGS = {
    "ActionSheet": {"isPresented": (None, "onCancel")},
    "Alert": {"isPresented": (None, "onDismiss")},
    "AudioRecorder": {"elapsed": ("elapsed", "onElapsedChange")},
    "BottomNav": {"selection": ("selected", "onSelect")},
    "Calendar": {"selection": ("selection", "onSelect")},
    "Checkbox": {"isOn": ("checked", "onCheckedChange")},
    "Combobox": {"text": ("value", "onValueChange")},
    "Composer": {"text": ("text", "onTextChange")},
    "CouponField": {"code": ("code", "onCodeChange")},
    "CurrencyField": {"value": ("value", "onValueChange")},
    "DatePicker": {"date": ("date", "onSelect")},
    "NumberField": {"value": ("value", "onValueChange")},
    "OTPField": {"code": ("code", "onCodeChange")},
    "PageDots": {"page": ("page", "onPageChange")},
    "Pagination": {"page": ("page", "onChange")},
    "PasswordField": {"text": ("value", "onValueChange")},
    "PhoneInput": {"text": ("value", "onValueChange")},
    "PinPad": {"pin": ("pin", "onPinChange")},
    "Rating": {"value": ("value", "onChange")},
    "ResizablePanel": {"width": ("width", "onWidthChange")},
    "ScrollableTabs": {"selection": ("selected", "onSelect")},
    "SearchBar": {"text": ("value", "onValueChange")},
    "SegmentedControl": {"selection": ("selected", "onSelect")},
    "SegmentedTabs": {"selection": ("selected", "onSelect")},
    "SegmentedToggle": {"selection": ("selected", "onSelect")},
    "SettingsRow": {"isOn": ("checked", "onCheckedChange")},
    "Sheet": {"isPresented": (None, "onDismiss")},
    "Sidebar": {"selection": ("selection", "onSelect")},
    "Slider": {"value": ("value", "onValueChange")},
    "Stepper": {"value": ("value", "onValueChange")},
    "TagsInput": {"tags": ("tags", "onTagsChange")},
    "TextArea": {"text": ("value", "onValueChange")},
    "TextField": {"text": ("value", "onValueChange")},
    "TimePicker": {"hour": ("hour", "onChange"), "minute": ("minute", "onChange")},
    "Toggle": {"isOn": ("checked", "onCheckedChange")},
    "UnitField": {"value": ("value", "onValueChange")},
    "VideoPlayer": {"time": ("time", "onTimeChange")},
}

# Swift nested enum names that intentionally map to a shared Kotlin enum.
ENUM_ALIASES = {
    "GlassSurface": {"Style": "VLGlassStyle"},
    "StatusPill": {"Status": "VLStatus"},
    "SyncIndicator": {"State": "VLSyncState"},
    "Snackbar": {"State": "VLSnackbarState"},
    "OfflineBanner": {"State": "VLConnectivity"},
    "AttachmentTile": {"Kind": "VLAttachmentKind", "UploadState": "VLAttachmentState"},
    "PresenceDot": {"Status": "VLPresenceStatus"},
    "RetryBanner": {"Tone": "VLRetryTone"},
    "ConnectivityPill": {"State": "VLConnectionState"},
    "CouponField": {"Status": "VLCouponStatus"},
    "SubscriptionRow": {"Status": "VLSubscriptionStatus"},
}

CONTENT_LABELS = {"content", "leading", "trailing", "sidebar", "detail", "bar"}


def _skip_string(s, i):
    q = s[i]
    i += 1
    while i < len(s):
        if s[i] == "\\":
            i += 2
        elif s[i] == q:
            return i + 1
        else:
            i += 1
    return i


def match_paren(s, i, o="(", c=")"):
    depth = 0
    while i < len(s):
        ch = s[i]
        if ch == '"':
            i = _skip_string(s, i)
            continue
        if ch == "/" and s[i:i + 2] == "//":
            j = s.find("\n", i)
            i = len(s) if j < 0 else j
            continue
        if s[i:i + 2] == "/*":
            j = s.find("*/", i + 2)
            i = len(s) if j < 0 else j + 2
            continue
        if ch == o:
            depth += 1
        elif ch == c:
            depth -= 1
            if depth == 0:
                return i
        i += 1
    return -1


def split_top(s, sep=","):
    out, depth, start, i = [], 0, 0, 0
    while i < len(s):
        ch = s[i]
        if ch == '"':
            i = _skip_string(s, i)
            continue
        if ch in "([{<":
            depth += 1
        elif ch in ")]}>":
            if ch == ">" and i > 0 and s[i - 1] in "-=":
                pass
            elif depth > 0:
                depth -= 1
        elif ch == sep and depth == 0:
            out.append(s[start:i].strip())
            start = i + 1
        i += 1
    tail = s[start:].strip()
    if tail:
        out.append(tail)
    return out


def split_default(s):
    depth, i = 0, 0
    while i < len(s):
        ch = s[i]
        if ch == '"':
            i = _skip_string(s, i)
            continue
        if ch in "([{<":
            depth += 1
        elif ch in ")]}>":
            if not (ch == ">" and i > 0 and s[i - 1] in "-=") and depth > 0:
                depth -= 1
        elif ch == "=" and depth == 0:
            prev = s[i - 1] if i else ""
            nxt = s[i + 1] if i + 1 < len(s) else ""
            if prev not in "=!><" and nxt != "=":
                return s[:i].strip(), s[i + 1:].strip()
        i += 1
    return s.strip(), None


def strip_attrs(s):
    return re.sub(r"^\s*(?:@\w+(?:\([^)]*\))?\s+)+", "", s).strip()


def swift_init_params(text, name):
    m = re.search(r"public\s+struct\s+VL" + re.escape(name) + r"\b", text)
    if not m:
        return None
    b = text.find("{", m.end())
    e = match_paren(text, b, "{", "}")
    i = b + 1
    params = []
    depth = 0
    while i < e:
        ch = text[i]
        if ch == '"':
            i = _skip_string(text, i)
            continue
        if ch == "{":
            depth += 1
        elif ch == "}":
            depth -= 1
        elif depth == 0:
            mi = re.match(r"public\s+(?:convenience\s+)?init\s*\(", text[i:])
            if mi:
                po = i + mi.end() - 1
                pc = match_paren(text, po, "(", ")")
                for raw in split_top(text[po + 1:pc]):
                    raw = strip_attrs(raw)
                    if not raw:
                        continue
                    decl, default = split_default(raw)
                    if ":" not in decl:
                        continue
                    left, typ = decl.split(":", 1)
                    parts = left.split()
                    if not parts:
                        continue
                    if parts[0] == "_" and len(parts) > 1:
                        label, pname = None, parts[1]
                    else:
                        label = parts[0]
                        pname = parts[-1]
                    params.append({"name": pname, "label": label, "type": typ.strip(), "default": default})
                return params
        i += 1
    return None


def kotlin_params(text, name):
    m = re.search(r"fun\s+VL" + re.escape(name) + r"\s*\(", text)
    if not m:
        return None
    po = m.end() - 1
    pc = match_paren(text, po, "(", ")")
    out = []
    for raw in split_top(text[po + 1:pc]):
        raw = strip_attrs(raw)
        if not raw:
            continue
        decl, default = split_default(raw)
        if ":" not in decl:
            continue
        left, typ = decl.split(":", 1)
        pname = left.strip().split()[-1]
        out.append({"name": pname, "type": typ.strip(), "default": default})
    return out


def _unwrap(t):
    t = t.strip()
    if t.startswith("(") and t.endswith(")"):
        e = match_paren(t, 0)
        if e == len(t) - 1:
            return t[1:-1].strip()
    return t


def _closure_return_part(t):
    depth = 0
    for i, ch in enumerate(t):
        if ch in "(<[":
            depth += 1
        elif ch in ")>]":
            depth -= 1
        elif ch == "-" and i + 1 < len(t) and t[i + 1] == ">":
            return t[:i].strip(), t[i + 2:].strip()
    return None, None


def canon_swift(comp, t):
    t = strip_attrs(t)
    if t.endswith("..."):
        return "List<" + canon_swift(comp, t[:-3]) + ">"
    if t.endswith("?"):
        return canon_swift(comp, t[:-1]) + "?"
    t = _unwrap(t)
    if "->" in t:
        lhs, ret = _closure_return_part(t)
        if ret is None:
            return t
        ret_clean = strip_attrs(ret)
        if ret_clean not in ("Void",):
            return "content"
        inner = _unwrap(lhs)
        args = split_top(inner) if inner else []
        if not args:
            return "() -> Void"
        return "(" + ", ".join(canon_swift(comp, a) for a in args) + ") -> Void"
    if t.startswith("Binding<") and t.endswith(">"):
        return "Binding<" + canon_swift(comp, t[8:-1]) + ">"
    if t.startswith("[") and t.endswith("]"):
        inner = t[1:-1].strip()
        if inner.startswith("(") and inner.endswith(")"):
            parts = split_top(_unwrap(inner))
            if len(parts) == 2:
                return "List<Pair<" + ",".join(canon_swift(comp, x) for x in parts) + ">>"
        return "List<" + canon_swift(comp, inner) + ">"
    if t.startswith("Set<") and t.endswith(">"):
        return "Set<" + canon_swift(comp, t[4:-1]) + ">"
    for prefix in ("ClosedRange<", "Range<"):
        if t.startswith(prefix) and t.endswith(">"):
            return "Range<" + canon_swift(comp, t[len(prefix):-1]) + ">"
    if t == "CGFloat":
        return "Length"
    if t in ("Float", "Double"):
        return "Double"
    if t in ("Bool", "Boolean"):
        return "Bool"
    if t in ("Int", "String", "Date", "Color", "URL"):
        return t
    if t == "VLSymbol":
        return "Icon"
    if t in ENUM_ALIASES.get(comp, {}):
        return ENUM_ALIASES[comp][t]
    if t in ("Reason", "Action", "Status", "State", "Kind", "Tone", "Style"):
        return "VL" + comp + t
    if t.startswith("VL"):
        return t
    if t and t[0].isupper():
        return "VL" + comp + t
    return t


def canon_kotlin(comp, t):
    if "@Composable" in t or "Scope.() -> Unit" in t:
        return "content"
    raw = strip_attrs(t)
    t = re.sub(r"\s+", " ", raw).strip()
    if t.endswith("?"):
        return canon_kotlin(comp, t[:-1]) + "?"
    t = _unwrap(t)
    if "->" in t:
        lhs, ret = _closure_return_part(t)
        if ret is None or ret.strip() not in ("Unit", "Void"):
            return "content"
        inner = _unwrap(lhs)
        args = split_top(inner) if inner else []
        if not args:
            return "() -> Void"
        return "(" + ", ".join(canon_kotlin(comp, a) for a in args) + ") -> Void"
    if t.startswith("List<") and t.endswith(">"):
        return "List<" + canon_kotlin(comp, t[5:-1]) + ">"
    if t.startswith("Set<") and t.endswith(">"):
        return "Set<" + canon_kotlin(comp, t[4:-1]) + ">"
    if t.startswith("Pair<") and t.endswith(">"):
        parts = split_top(t[5:-1])
        if len(parts) == 2:
            return "Pair<" + ",".join(canon_kotlin(comp, x) for x in parts) + ">"
    if t == "IntRange":
        return "Range<Int>"
    for prefix in ("ClosedFloatingPointRange<", "ClosedRange<"):
        if t.startswith(prefix) and t.endswith(">"):
            return "Range<" + canon_kotlin(comp, t[len(prefix):-1]) + ">"
    if t == "Dp":
        return "Length"
    if t in ("Float", "Double"):
        return "Double"
    if t in ("Bool", "Boolean"):
        return "Bool"
    if t in ("Int", "String", "Color"):
        return t
    if t == "LocalDate":
        return "Date"
    if t == "ImageVector":
        return "Icon"
    if t == "URL":
        return "URL"
    return t


def _split_pair_kotlin(item):
    depth = 0
    i = 0
    while i < len(item):
        ch = item[i]
        if ch == '"':
            i = _skip_string(item, i); continue
        if ch in "([{<": depth += 1
        elif ch in ")]}>":
            if not (ch == ">" and i > 0 and item[i - 1] in "-=") and depth > 0: depth -= 1
        if depth == 0 and item[i:i+4] == " to ":
            return item[:i].strip(), item[i+4:].strip()
        i += 1
    return None

def _unescape_swift_string(r):
    import re as _re
    r = _re.sub(r"\\u\{([0-9a-fA-F]+)\}", lambda m: chr(int(m.group(1), 16)), r)
    try:
        return json.loads('"' + r + '"')
    except Exception:
        return r

_CONSTANTS = {
    "VLMotion.loop": "18", "VLMotion.fast": "0.12", "VLMotion.normal": "0.2",
    "VLRadius.medium": "10", "VLRadius.card": "16", "VLRadius.small": "4", "VLRadius.large": "20",
}

def canon_default(comp, platform, raw):
    if raw is None:
        return None
    r = raw.strip()
    if r.startswith("{"):
        return "closure"
    if platform == "apple":
        for k, v in _CONSTANTS.items():
            if r == k:
                return float(v) if "." in v else int(v)
        if r == "nil":
            return None
        if r.startswith("."):
            return "enum:" + r[1:].split("(")[0].lower()
        if r in ("true", "false"):
            return True if r == "true" else False
        if r.startswith('"') and r.endswith('"'):
            return _unescape_swift_string(r[1:-1])
        if r.startswith("[") and r.endswith("]"):
            inner = r[1:-1].strip()
            if not inner:
                return []
            return [canon_default(comp, "apple", x) for x in split_top(inner)]
        if r.startswith("(") and r.endswith(")"):
            parts = split_top(_unwrap(r))
            if len(parts) == 2:
                return "pair(" + str(canon_default(comp, "apple", parts[0])) + "," + str(canon_default(comp, "apple", parts[1])) + ")"
        mrange = re.fullmatch(r"(-?[0-9.]+)\.\.\.?(-?[0-9.]+)", r.replace(" ", ""))
        if mrange:
            return f"range({float(mrange.group(1)):g},{float(mrange.group(2)):g})"
        if r.startswith("VLIconGridItem(") and r.endswith(")"):
            inner = r[len("VLIconGridItem("):-1]
            nm = re.search(r'name\s*:\s*"([^"]*)"', inner)
            ic = re.search(r'icon\s*:\s*\.(\w+)', inner)
            if nm and ic:
                return f"item({nm.group(1)},{ic.group(1).lower()})"
        m = re.fullmatch(r"-?\d+(?:\.\d+)?", r)
        if m:
            return float(r) if "." in r else int(r)
        if r == ".constant(false)" or r == ".constant(true)":
            return "enum:" + r.split("(")[1].rstrip(")")
        return r
    # kotlin
    if r == "null":
        return None
    if r in ("true", "false"):
        return True if r == "true" else False
    pr = _split_pair_kotlin(r)
    if pr:
        return "pair(" + str(canon_default(comp, "kotlin", pr[0])) + "," + str(canon_default(comp, "kotlin", pr[1])) + ")"
    if r.startswith('"') and r.endswith('"'):
        try:
            return json.loads(r)
        except Exception:
            return r[1:-1]
    if r in ("emptyList()", "listOf()", "emptySet()", "setOf()"):
        return []
    if r.startswith("listOf(") and r.endswith(")"):
        return [canon_default(comp, "kotlin", x) for x in split_top(r[7:-1])]
    if r.startswith("setOf(") and r.endswith(")"):
        return [canon_default(comp, "kotlin", x) for x in split_top(r[6:-1])]
    if r.startswith("VLIconGridItem(") and r.endswith(")"):
        parts = split_top(r[len("VLIconGridItem("):-1])
        if len(parts) >= 2:
            nm = canon_default(comp, "kotlin", parts[0])
            ic = re.search(r"VLIcons\.`?(\w+)`?", parts[1])
            if ic:
                return f"item({nm},{ic.group(1).lower()})"
    pr = _split_pair_kotlin(r)
    if pr:
        return "pair(" + str(canon_default(comp, "kotlin", pr[0])) + "," + str(canon_default(comp, "kotlin", pr[1])) + ")"
    if r.endswith("f") and re.fullmatch(r"-?\d+(?:\.\d+)?f", r):
        return float(r[:-1])
    if re.fullmatch(r"-?\d+(?:\.\d+)?\.dp", r):
        n = r[:-3]
        return float(n) if "." in n else int(n)
    if r.endswith(".dp") and r[:-3] in _CONSTANTS:
        v = _CONSTANTS[r[:-3]]
        return float(v) if "." in v else int(v)
    if re.fullmatch(r"-?\d+(?:\.\d+)?[Ll]?", r):
        s2 = r.rstrip("Ll")
        return float(s2) if "." in s2 else int(s2)
    mrange = re.fullmatch(r"(-?[0-9.]+)f?\.\.\.?(-?[0-9.]+)f?", r.replace(" ", ""))
    if mrange:
        a, b = float(mrange.group(1)), float(mrange.group(2))
        return f"range({a:g},{b:g})"
    if r.startswith("VLIcons."):
        nm = r[8:].strip("`")
        return "enum:" + nm.lower()
    if r.startswith("VL") and "." in r:
        return "enum:" + r.split(".")[-1].lower()
    if re.fullmatch(r"[A-Za-z_][A-Za-z0-9_]*(\.[A-Za-z_][A-Za-z0-9_]*)+", r):
        return "enum:" + r.split(".")[-1].lower()
    return r
def load_sources():
    aa = json.loads(APPLE_ADAPTER.read_text())["components"]
    an = json.loads(ANDROID_ADAPTER.read_text())["components"]
    out = {}
    for spec_path in sorted(SPECS.glob("*.json")):
        spec = json.loads(spec_path.read_text())
        name = spec["name"]
        sw = (ROOT / "apple" / aa[name]).read_text()
        kt = (ROOT / "android" / an[name]).read_text()
        out[name] = {
            "spec_path": spec_path,
            "spec": spec,
            "swift": sw,
            "kotlin": kt,
            "swift_params": swift_init_params(sw, name),
            "kotlin_params": kotlin_params(kt, name),
        }
    return out


def analyse(name, data):
    """Return canonical api model and a list of mismatch strings for one component."""
    errs = []
    sw_params = data["swift_params"]
    kt_params = data["kotlin_params"]
    if sw_params is None:
        return None, ["missing public init"]
    if kt_params is None:
        return None, ["missing Kotlin composable"]
    binds = BINDINGS.get(name, {})
    cb_names = set()
    for b in binds.values():
        if b[0] is not None and b[1]:
            cb_names.add(b[1])
    kt_by_name = {p["name"]: p for p in kt_params}
    # Check bound callbacks exist and remove them from Kotlin sequence
    for sp_name, (value, cb) in binds.items():
        if value is not None and value not in kt_by_name:
            errs.append(f"binding {sp_name}: Android value param {value} missing")
        if cb is not None and cb not in kt_by_name:
            errs.append(f"binding {sp_name}: Android callback {cb} missing")
        if value is None and cb is None:
            errs.append(f"binding {sp_name}: no Android equivalent")
    kt_core = [p for p in kt_params if p["name"] != "modifier" and p["name"] not in cb_names]
    # platform-only: Android enabled absent on Swift, plus Android state on PullToRefresh
    sw_names = set(p["name"] for p in sw_params)
    platform_only = {"apple": [], "android": []}
    kt_filtered = []
    for p in kt_core:
        if p["name"] == "enabled" and "enabled" not in sw_names:
            platform_only["android"].append({
                "name": "enabled", "type": canon_kotlin(name, p["type"]),
                "required": p["default"] is None,
                "default": canon_default(name, "kotlin", p["default"]),
                "note": "Android exposes enabled explicitly; Apple uses SwiftUI .disabled().",
            })
            continue
        if name == "PullToRefresh" and p["name"] == "state":
            platform_only["android"].append({
                "name": "state", "type": canon_kotlin(name, p["type"]),
                "required": p["default"] is None,
                "default": canon_default(name, "kotlin", p["default"]),
                "note": "Android PullToRefresh state holder; Apple uses native refreshable.",
            })
            continue
        kt_filtered.append(p)
    sw_names_seq = []
    sw_map = {}
    for p in sw_params:
        if p["name"] in binds:
            b = binds[p["name"]]
            canonical = b[0] if b[0] is not None else b[1]
        else:
            canonical = p["name"]
        sw_names_seq.append(canonical)
        sw_map[canonical] = p
    kt_names_seq = [p["name"] for p in kt_filtered]
    if sw_names_seq != kt_names_seq:
        errs.append(f"parameter order/names Apple={sw_names_seq} Android={kt_names_seq}")
    kt_map = {p["name"]: p for p in kt_filtered}
    params = []
    notes = []
    if binds:
        notes.append("Apple uses SwiftUI Binding<T>; Android uses a value plus onChange callback.")
    for canonical in sw_names_seq:
        sp = sw_map[canonical]
        is_bind = sp["name"] in binds
        if canonical not in kt_map:
            errs.append(f"{canonical}: missing on Android")
            continue
        kp = kt_map[canonical]
        st = canon_swift(name, sp["type"])
        if is_bind:
            b = binds[sp["name"]]
            mb = re.fullmatch(r"Binding<(.+)>(\??)", st)
            if mb:
                st = mb.group(1) + mb.group(2)
            if b[0] is None:
                st = "Bool"
        kt = canon_kotlin(name, kp["type"])
        # required / default
        sw_default = canon_default(name, "apple", sp["default"])
        kt_default = canon_default(name, "kotlin", kp["default"])
        if (sp["default"] is None) != (kp["default"] is None):
            errs.append(f"{canonical}: required mismatch Apple={sp['default']} Android={kp['default']}")
        presentation = is_bind and binds[sp["name"]][0] is None
        if presentation:
            if kt != "() -> Void":
                errs.append(f"{canonical}: presentation binding must map to () -> Void callback on Android ({kp['type']})")
        elif st != kt:
            errs.append(f"{canonical}: type Apple={st} ({sp['type']}) Android={kt} ({kp['type']})")
        if sp["default"] is not None and kp["default"] is not None and sw_default != kt_default:
            errs.append(f"{canonical}: default Apple={sw_default} Android={kt_default}")
        presentation = is_bind and binds[sp["name"]][0] is None
        entry_type = st
        mb = re.fullmatch(r"Binding<(.+)>(\??)", entry_type)
        if mb:
            entry_type = mb.group(1) + mb.group(2)
        if presentation:
            entry_type = "Bool"
        entry = {
            "name": sp["name"] if presentation else canonical,
            "type": entry_type,
            "required": sp["default"] is None,
        }
        if sp["default"] is not None:
            entry["default"] = sw_default
        if presentation:
            entry["binding"] = True
            entry["android"] = binds[sp["name"]][1]
        else:
            if is_bind and sp["name"] != canonical:
                entry["apple"] = sp["name"]
            if is_bind:
                entry["binding"] = True
                b = binds[sp["name"]]
                if b[1]:
                    entry["onChange"] = b[1]
                    cbp = kt_by_name.get(b[1])
                    if cbp is not None:
                        ct = canon_kotlin(name, cbp["type"])
                        if "->" not in ct and ct != "content":
                            errs.append(f"{b[1]}: binding callback is not a function ({cbp['type']})")
        params.append(entry)
    # Swift-only extras
    for p in sw_params:
        if p["name"] in binds:
            continue
        if p["name"] not in kt_map:
            errs.append(f"{p['name']}: only on Apple")
    # label conventions: Swift callbacks onX; Kotlin callbacks onX; content closures
    for sp in sw_params:
        t = canon_swift(name, sp["type"])
        if "->" in t or t == "content":
            if t != "content" and not sp["name"].startswith("on"):
                errs.append(f"Apple callback {sp['name']} should start with on")
    for kp in kt_core:
        t = canon_kotlin(name, kp["type"])
        if "->" in t or t == "content":
            if t != "content" and not kp["name"].startswith("on") and kp["name"] not in CONTENT_LABELS:
                errs.append(f"Android callback {kp['name']} should start with on")
    api = {"params": params}
    if notes:
        api["notes"] = notes
    if platform_only["apple"] or platform_only["android"]:
        api["platformOnly"] = platform_only
    return api, errs
