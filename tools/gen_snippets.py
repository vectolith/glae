#!/usr/bin/env python3
"""Build the SwiftUI and Compose usage snippets for every component from the public
initialisers in apple/ and the composable signatures in android/. Used by tools/gen_showcase.py."""
import re, json, pathlib

ROOT = pathlib.Path(__file__).resolve().parent.parent
ap=json.loads((ROOT/'apple/adapter.json').read_text())['components']
an=json.loads((ROOT/'android/adapter.json').read_text())['components']
specs=[json.loads(p.read_text())['name'] for p in sorted((ROOT/'specs/components').glob('*.json'))]

def split_top(s, sep=','):
    out=[]; depth=0; cur=''; i=0; instr=False
    while i<len(s):
        c=s[i]
        if c=='"': instr=not instr
        if not instr:
            prev = s[i-1] if i > 0 else ''
            if c in '(<[{': depth+=1
            elif c in ')>]}' or (c=='>' and prev!='-'):
                if depth > 0: depth-=1
            if c==sep and depth==0:
                out.append(cur.strip()); cur=''; i+=1; continue
        cur+=c; i+=1
    if cur.strip(): out.append(cur.strip())
    return out

def swift_params(n):
    f=ROOT/'apple'/ap[n]; s=f.read_text()
    m=re.search(r'public struct VL'+re.escape(n)+r'\b[\s\S]*?public init\(([\s\S]*?)\)\s*(?:\{|where)', s)
    if not m: return None
    return split_top(' '.join(m.group(1).split()))

def has_default(p):
    # default at top-level '='
    depth=0; instr=False
    for i,c in enumerate(p):
        if c=='"': instr=not instr
        if instr: continue
        prev = p[i-1] if i > 0 else ''
        if c in '(<[{': depth+=1
        elif c in ')>]}' or (c=='>' and prev!='-'):
            if depth > 0: depth-=1
        elif c=='=' and depth==0: return True
    return False

def swift_ph(label, typ):
    t=typ.strip()
    l=label.lower()
    if t.startswith('Binding<'):
        inner=t[8:-1]
        return {'Bool':'.constant(false)','String':'.constant("")','Int':'.constant(0)','Double':'.constant(0.5)','CGFloat':'.constant(160)','Date':'.constant(Date())'}.get(inner, '.constant('+swift_ph(label,inner)+')')
    if t.endswith('...'): return '"⌘", "K"'
    if t.startswith('['):
        inner=t[1:-1]
        if inner=='Double': return '[24, 31, 28, 42, 38]'
        if inner=='Int': return '[24, 31, 28]'
        if inner=='String': return '["One", "Two"]'
        return '[]'
    if t in ('String','String?','String!'):
        q='nil' if t.endswith('?') else None
        if q: return q
        if any(k in l for k in ('code',)): return '"let button = VLButton(\\"Continue\\") { }"'
        if 'url' in l: return '"https://example.com"'
        if 'address' in l: return '"0x7F4A…3A2C"'
        if 'handle' in l: return '"@studio"'
        if 'initial' in l or 'symbol' in l or 'key' in l: return '"G"'
        if 'eyebrow' in l: return '"OVERVIEW"'
        if 'message' in l or 'body' in l or 'hint' in l: return '"A short note about this item."'
        if 'name' in l: return '"GLÆ Studio"'
        if 'placeholder' in l: return '"Write a message"'
        if 'time' in l: return '"2m"'
        if 'duration' in l: return '"0:24"'
        if 'domain' in l: return '"example.com"'
        if 'amount' in l: return '"$24.00"'
        if 'currency' in l: return '"$"'
        if 'unit' in l: return '"kg"'
        if 'value' in l or 'text' in l: return '"Continue"'
        return '"Title"'
    if t in ('Bool',): return 'true' if any(k in l for k in ('open','focused','selected','isOn','checked','active','enabled')) and 'enabled' not in l else 'false'
    if t.startswith('URL'): return 'URL(string: "https://example.com")' + ('' if t.endswith('?') else '!')
    if t in ('Int','Int?','CGFloat','Double','Double?','Float'):
        return '0.6' if 'value' in l and 'Double' in t else ('0.5' if t.startswith('Double') else ('160' if 'CGFloat' in t else '1'))
    if '->' in t:
        inner = t[t.find('(')+1:t.find(')')] if '(' in t and ')' in t else ''
        return '{ _, _ in }' if inner.count(',') >= 1 else '{ }'
    if t == 'Reason': return '.noResults'
    if t == 'State': return '.synced'
    if t in ('Item','Item.ID','Item.ID?'): return 'nil'
    if t.endswith('Item'): return '[]'
    return 'false'

def swift_snippet(n):
    params=swift_params(n)
    if params is None: return 'VL'+n+'()'
    args=[]
    for p in params:
        if has_default(p): continue
        p=p.strip()
        if not p: continue
        # strip attributes
        p2=re.sub(r'@\w+(\([^)]*\))?\s*','',p)
        m=re.match(r'(_\s+)?(\w+)\s*:\s*(.+)$', p2)
        if not m:
            # e.g. '_ keys: String...'
            continue
        pos,hasp,label,typ = True, '', None, None
        # redo parse robustly
        colon=p2.find(':')
        left=p2[:colon].strip(); typ=p2[colon+1:].strip()
        parts=left.split()
        if parts[0]=='_':
            label=None; name=parts[1] if len(parts)>1 else 'value'
        else:
            label=parts[0]; name=parts[0]
        ph=swift_ph(name, typ)
        if label is None:
            args.append(ph)
        else:
            args.append(f'{label}: {ph}')
    return f'VL{n}(' + ', '.join(args) + ')'

def kotlin_params(n):
    f=ROOT/'android'/an[n]; s=f.read_text()
    # find @Composable ... fun VLName(  (may have annotations/line breaks)
    m=re.search(r'fun\s+VL'+re.escape(n)+r'\s*\(', s)
    if not m: return None
    i=m.end()+ -1  # at '('
    depth=0; j=i; instr=False
    while j < len(s):
        c=s[j]
        if c=='"': instr=not instr
        if not instr:
            if c=='(': depth+=1
            elif c==')':
                depth-=1
                if depth==0: break
        j+=1
    return split_top(' '.join(s[i+1:j].split()))

def kotlin_ph(label, typ):
    t=typ.strip()
    l=label.lower()
    if t=='String':
        if 'initial' in l or 'symbol' in l: return '"G"'
        if 'eyebrow' in l: return '"OVERVIEW"'
        if 'time' in l: return '"2m"'
        if 'duration' in l: return '"0:24"'
        if 'domain' in l: return '"example.com"'
        if 'amount' in l: return '"$24.00"'
        if 'currency' in l: return '"$"'
        if 'unit' in l: return '"kg"'
        if 'code' in l: return '"let button = VLButton(\\"Continue\\") { }"'
        if 'url' in l: return '"https://example.com"'
        if 'address' in l: return '"0x7F4A…3A2C"'
        if 'handle' in l: return '"@studio"'
        if 'name' in l and 'file' not in l: return '"GLÆ Studio"'
        if 'placeholder' in l: return '"Write a message"'
        if any(k in l for k in ('title','label','text','value','message')): return '"Title"'
        return '"Title"'
    if t=='Boolean': return 'true' if any(k in l for k in ('selected','checked','open','visible','expanded')) else 'false'
    if t in ('Int','Long'):
        if any(k in l for k in ('count','total')): return '3'
        return '0'
    if t in ('Float',): return '0.6f'
    if t in ('Float?',): return '0.6f'
    if t in ('Int?',): return '0'
    if t == 'LocalDate': return 'LocalDate.now()'
    if t == 'YearMonth': return 'YearMonth.now()'
    if t in ('Double',): return '0.5'
    if t.endswith('Dp') or t=='Dp': return '0.dp'
    if t.startswith('List<'):
        inner=t[5:-1]
        if inner=='String': return 'listOf("One", "Two")'
        if inner=='Int': return 'listOf(24, 31, 28)'
        if inner=='Double': return 'listOf(24.0, 31.0, 28.0, 42.0, 38.0)'
        return 'emptyList()'
    if t.startswith('ScrollState'): return 'rememberScrollState()'
    if t in ('Bool',): return 'true' if any(k in l for k in ('open','focused','selected','isOn','checked','active','enabled')) and 'enabled' not in l else 'false'
    if t.startswith('URL'): return 'java.net.URI("https://example.com").toURL().toString()'
    if t == 'VLConnectivity': return 'VLConnectivity.Online'
    if t.startswith('VL') and '.' not in t:
        return take_enum_case(t)
    if '->' in t:
        inner = t[t.find('(')+1:t.find(')')] if '(' in t and ')' in t else ''
        return '{ _, _ in }' if inner.count(',') >= 1 else '{ }'
    if t.endswith('State') or t=='State': return 'state'
    if t=='Modifier': return 'Modifier'
    return 'TODO()'

def take_enum_case(t):
    return {'VLGlassStyle':'VLGlassStyle.Surface','VLButtonVariant':'VLButtonVariant.Primary','VLEmptyStateReason':'VLEmptyStateReason.NoResults','VLSyncState':'VLSyncState.Synced','VLToastKind':'VLToastKind.Copied'}.get(t, t+'.Default')

def kotlin_snippet(n):
    params=kotlin_params(n)
    if params is None: return 'VL'+n+'()'
    args=[]
    for p in params:
        if has_default(p): continue
        p=p.strip()
        if not p: continue
        colon=p.find(':')
        if colon<0: continue
        left=p[:colon].strip(); typ=p[colon+1:].strip()
        name=left.split()[-1]
        ph=kotlin_ph(name, typ)
        if n=='EmptyState' and name=='reason': ph='"noResults"'
        args.append(f'{name} = {ph}')
    return f'VL{n}(' + ', '.join(args) + ')'

def build_snippets():
    out = {}
    for n in specs:
        out[n] = {'swift': swift_snippet(n), 'kotlin': kotlin_snippet(n)}
    return out


def main():
    import gen_showcase
    gen_showcase.main()


if __name__ == '__main__':
    main()
