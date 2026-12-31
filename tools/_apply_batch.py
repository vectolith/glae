import re, json, pathlib, sys

ROOT = pathlib.Path('.')
def adapters():
    return (json.loads((ROOT/'apple/adapter.json').read_text())['components'],
            json.loads((ROOT/'android/adapter.json').read_text())['components'])
AA, AN = adapters()
def swp(n): return ROOT/'apple'/AA[n]
def ktp(n): return ROOT/'android'/AN[n]
def rd(p): return p.read_text()
def wr(p,s): p.write_text(s)
def rep(s,old,new,count=1):
    if old not in s: raise Exception('MISSING: '+old[:90])
    return s.replace(old,new,count)

def match_kind(s,i,o,c):
    depth=0; instr=False; esc=False
    while i<len(s):
        ch=s[i]
        if instr:
            if esc: esc=False
            elif ch=='\\': esc=True
            elif ch=='"': instr=False
            i+=1; continue
        if ch=='"': instr=True; i+=1; continue
        if ch=='/' and i+1<len(s) and s[i+1]=='/':
            j=s.find('\n',i); i=len(s) if j<0 else j; continue
        if ch=='/' and i+1<len(s) and s[i+1]=='*':
            j=s.find('*/',i+2); i=len(s) if j<0 else j+2; continue
        if ch==o: depth+=1
        elif ch==c:
            depth-=1
            if depth==0: return i
        i+=1
    return -1

def func_span(t,name):
    m=re.search(r'fun\s+VL'+re.escape(name)+r'\s*\(',t)
    if not m: raise Exception('no fun '+name)
    po=m.end()-1; pc=match_kind(t,po,'(',')')
    k=pc+1
    while k<len(t) and t[k]!='{': k+=1
    be=match_kind(t,k,'{','}')
    return m.start(),be
def in_func(t,name,fn):
    a,b=func_span(t,name)
    return t[:a]+fn(t[a:b+1])+t[b+1:]
def rename_in_func(t,name,old,new):
    def fn(seg):
        pat=re.compile(r'(?<![\w.])'+re.escape(old)+r'(?![\w])')
        out=[];last=0;i=0;instr=False;esc=False
        while i<len(seg):
            c=seg[i]
            if instr:
                if esc: esc=False
                elif c=='\\': esc=True
                elif c=='"': instr=False
                i+=1; continue
            if c=='"': instr=True;i+=1;continue
            if c=='/' and i+1<len(seg) and seg[i+1]=='/':
                j=seg.find('\n',i); i=len(seg) if j<0 else j; continue
            m=pat.match(seg,i)
            if m and not (i>0 and (seg[i-1].isalnum() or seg[i-1] in '._')):
                if re.match(r'\s*=(?!=)',seg[m.end():]):
                    i=m.end(); continue
                out.append(seg[last:i]); out.append(new); i=m.end(); last=i; continue
            i+=1
        out.append(seg[last:])
        return ''.join(out)
    return in_func(t,name,fn)
def add_import(t, imp):
    line='import '+imp
    if line in t: return t
    lines=t.splitlines(); idx=0
    for i,l in enumerate(lines):
        if l.startswith('package '): idx=i+1; break
    lines.insert(idx,line)
    return '\n'.join(lines)+('\n' if t.endswith('\n') else '')

def swift_fixes():
    p=swp('Terminal'); s=rd(p)
    s=rep(s,'public init(_ raw: [String], title: String = "Terminal") {\n        self.lines = raw.map { text in','public init(lines: [String], title: String = "Terminal") {\n        self.lines = lines.map { text in')
    s2,n=re.subn(r'\n    public init\(_ lines: \[Line\], title: String = "Terminal"\) \{\n        self\.lines = lines\n        self\.title = title\n    \}\n','\n',s)
    if n!=1: raise Exception('Terminal second init not removed')
    wr(p,s2)
    p=swp('Button'); s=rd(p)
    s=rep(s,'    private let action: () -> Void','    private let onTap: () -> Void')
    s=rep(s,'    public init(_ title: String, variant: Variant = .primary, loading: Bool = false, action: @escaping () -> Void) {\n        self.title = title\n        self.variant = variant\n        self.loading = loading\n        self.action = action\n    }','''    public init(
        title: String,
        onTap: @escaping () -> Void,
        variant: Variant = .primary,
        loading: Bool = false
    ) {
        self.title = title
        self.onTap = onTap
        self.variant = variant
        self.loading = loading
    }''')
    s=rep(s,'Button(action: action)','Button(action: onTap)')
    wr(p,s)
    p=swp('Chip'); s=rd(p)
    s=rep(s,'    private let action: (() -> Void)?','    private let onTap: (() -> Void)?')
    s=rep(s,'    public init(_ title: String, icon: Icon = .tag, selected: Bool = false, action: (() -> Void)? = nil) {\n        self.title = title\n        self.icon = icon\n        self.selected = selected\n        self.action = action\n    }','''    public init(
        title: String,
        icon: Icon = .tag,
        selected: Bool = false,
        onTap: (() -> Void)? = nil
    ) {
        self.title = title
        self.icon = icon
        self.selected = selected
        self.onTap = onTap
    }''')
    s=rep(s,'            if let action {\n                Button(action: action) { label }.buttonStyle(.plain)','            if let onTap {\n                Button(action: onTap) { label }.buttonStyle(.plain)')
    s=s.replace('interactive: action != nil','interactive: onTap != nil')
    wr(p,s)
    p=swp('AccountChip'); s=rd(p)
    s=rep(s,'    private let action: () -> Void','    private let onAction: () -> Void')
    s=rep(s,'public init(_ address: String, open: Bool = false, action: @escaping () -> Void) {\n        self.address = address\n        self.open = open\n        self.action = action\n    }','''public init(address: String, open: Bool = false, onAction: @escaping () -> Void) {
        self.address = address
        self.open = open
        self.onAction = onAction
    }''')
    s=rep(s,'Button(action: action)','Button(action: onAction)')
    wr(p,s)
    p=swp('Popover'); s=rd(p)
    s=rep(s,'    private let action: (() -> Void)?','    private let onAction: (() -> Void)?')
    s=rep(s,'        action: (() -> Void)? = nil,','        onAction: (() -> Void)? = nil,')
    s=rep(s,'        self.action = action','        self.onAction = onAction')
    s=rep(s,'if let actionTitle, let action {','if let actionTitle, let onAction {')
    s=s.replace('action()','onAction()')
    wr(p,s)
    p=swp('Radio'); s=rd(p)
    s=rep(s,'    private let action: () -> Void','    private let onSelect: () -> Void')
    s=rep(s,'    public init(_ label: String, selected: Bool, action: @escaping () -> Void) {\n        self.label = label\n        self.selected = selected\n        self.action = action\n    }','''    public init(label: String, selected: Bool, onSelect: @escaping () -> Void) {
        self.label = label
        self.selected = selected
        self.onSelect = onSelect
    }''')
    s=rep(s,'Button(action: action)','Button(action: onSelect)')
    wr(p,s)
    p=swp('RangeSlider'); s=rd(p)
    s=rep(s,'    private let onChange: (Double, Double) -> Void','    private let onRangeChange: (Double, Double) -> Void')
    s=rep(s,'        onChange: @escaping (Double, Double) -> Void = { _, _ in }','        onRangeChange: @escaping (Double, Double) -> Void = { _, _ in }')
    s=rep(s,'        self.onChange = onChange','        self.onRangeChange = onRangeChange')
    s=s.replace('onChange(','onRangeChange(')
    wr(p,s)
    p=swp('SwipeAction'); s=rd(p)
    s=rep(s,'    private let action: () -> Void','    private let onAction: () -> Void')
    s=rep(s,'        action: @escaping () -> Void,','        onAction: @escaping () -> Void,')
    s=rep(s,'        self.action = action','        self.onAction = onAction')
    s=rep(s,'                    action()','                    onAction()')
    wr(p,s)
    p=swp('MultiSelectList'); s=rd(p)
    s=rep(s,'    private let onChange: ([String]) -> Void','    private let onSelectionChange: ([String]) -> Void')
    s=rep(s,'        onChange: @escaping ([String]) -> Void = { _ in }','        onSelectionChange: @escaping ([String]) -> Void = { _ in }')
    s=rep(s,'        self.onChange = onChange','        self.onSelectionChange = onSelectionChange')
    s=rep(s,'        onChange(next)','        onSelectionChange(next)')
    wr(p,s)
    p=swp('BookingCard'); s=rd(p)
    s=rep(s,'    private let when: String','    private let whenText: String')
    s=rep(s,'        when: String = "Fri, 3 Jan · 10:00",','        whenText: String = "Fri, 3 Jan · 10:00",')
    s=rep(s,'        self.when = when','        self.whenText = whenText')
    s=rep(s,'Text(when)','Text(whenText)')
    wr(p,s)
    p=swp('WeekStrip'); s=rd(p)
    s=rep(s,'        selected: Int,','        selectedIndex: Int,')
    s=rep(s,'        self.selectedIndex = selected','        self.selectedIndex = selectedIndex')
    wr(p,s)

def kotlin_fixes():
    p=ktp('Button'); t=rd(p); t=rename_in_func(t,'Button','onClick','onTap'); wr(p,t)
    p=ktp('Chip'); t=rd(p); t=rename_in_func(t,'Chip','onClick','onTap'); wr(p,t)
    p=ktp('AvatarStack'); t=rd(p); t=rename_in_func(t,'AvatarStack','onAvatarClick','onTap'); wr(p,t)
    p=ktp('OrderStatusTracker'); t=rd(p); t=rename_in_func(t,'OrderStatusTracker','currentIndex','current'); wr(p,t)
    p=ktp('Badge'); t=rd(p); t=rename_in_func(t,'Badge','contentLabel','accessibilityLabel'); wr(p,t)
    p=ktp('ProgressRing'); t=rd(p); t=add_import(t,'androidx.compose.ui.unit.Dp')
    t=in_func(t,'ProgressRing',lambda seg: seg.replace('size: Int = 64, stroke: Float = 6f','size: Dp = 64.dp, lineWidth: Dp = 6.dp').replace('Modifier.size(size.dp)','Modifier.size(size)').replace('val sw = stroke.dp.toPx()','val sw = lineWidth.toPx()'))
    wr(p,t)
    p=ktp('Avatar'); t=rd(p); t=add_import(t,'androidx.compose.ui.unit.Dp')
    t=in_func(t,'Avatar',lambda seg: seg.replace('size: Int = 32','size: Dp = 32.dp').replace('val cell = (size * 0.12f)','val cell = size * 0.12f').replace('Modifier.size(size.dp)','Modifier.size(size)').replace('fontSize = (size * 0.42).sp','fontSize = (size.value * 0.42f).sp'))
    wr(p,t)
    p=ktp('DataGrid'); t=rd(p); t=add_import(t,'androidx.compose.ui.unit.Dp')
    t=in_func(t,'DataGrid',lambda seg: seg.replace('height: Int = 240','height: Dp = 240.dp').replace('.height(height.dp)','.height(height)'))
    wr(p,t)
    p=ktp('FocusRing'); t=rd(p); t=add_import(t,'androidx.compose.ui.unit.Dp')
    t=in_func(t,'FocusRing',lambda seg: seg.replace('cornerRadius: Int = VLRadius.medium','cornerRadius: Dp = VLRadius.medium.dp').replace('(cornerRadius + VLFocus.offset).dp','cornerRadius + VLFocus.offset.dp').replace('cornerRadius.dp','cornerRadius'))
    wr(p,t)
    p=ktp('LineLoader'); t=rd(p); t=add_import(t,'androidx.compose.ui.unit.Dp')
    t=in_func(t,'LineLoader',lambda seg: seg.replace('height: Int = 16','height: Dp = 16.dp').replace('.height(height.dp)','.height(height)').replace('.height((height * level(index)).dp)','.height(height * level(index))').replace('.height((height * wave).dp)','.height(height * wave)'))
    wr(p,t)
    p=ktp('VerifiedMark'); t=rd(p); t=add_import(t,'androidx.compose.ui.unit.Dp')
    t=in_func(t,'VerifiedMark',lambda seg: seg.replace('size: Int = 14','size: Dp = 14.dp').replace('Modifier.size(size.dp)','Modifier.size(size)'))
    wr(p,t)
    for comp,old,new,local in [('BalanceCard','hiddenInitially','hidden','hiddenState'),('BranchSelector','expandedInitially','expanded','expandedState'),('CurrencyPicker','expandedInitially','expanded','expandedState'),('DiffView','collapsedInitially','collapsed','collapsedState'),('ExchangeRateRow','swappedInitially','swapped','swappedState'),('JSONViewer','expandedInitially','expanded','expandedState')]:
        p=ktp(comp); t=rd(p)
        def fn(seg,old=old,new=new,local=local):
            seg=seg.replace(old+':',new+':',1)
            seg=seg.replace('mutableStateOf('+old+')','mutableStateOf('+new+')')
            decl='var '+new+' by remember { mutableStateOf('+new+') }'
            if decl in seg:
                seg=seg.replace(decl,'var '+local+' by remember { mutableStateOf('+new+') }',1)
                idx=seg.find('var '+local)
                le=seg.find('\n',idx)
                pre=seg[:le]; post=seg[le:]
                post=re.sub(r'(?<![\w.])'+re.escape(new)+r'(?![\w])',local,post)
                seg=pre+post
            return seg
        t=in_func(t,comp,fn); wr(p,t)
    p=ktp('Marquee'); t=rd(p)
    def fn(seg):
        seg=seg.replace('durationMillis: Int = VLMotion.loop','duration: Float = VLMotion.loop / 1000f')
        seg=seg.replace('LaunchedEffect(paused, durationMillis)','LaunchedEffect(paused, duration)')
        seg=seg.replace('durationMillis <= 0','duration <= 0f')
        seg=seg.replace('delta * 1000f / durationMillis','delta / duration')
        return seg
    t=in_func(t,'Marquee',fn); wr(p,t)
    p=ktp('OfflineBanner'); t=rd(p)
    t=in_func(t,'OfflineBanner',lambda seg: re.sub(r'(state:\s*VLConnectivity)(\s*,)', r'\1 = VLConnectivity.Offline\2', seg, count=1)); wr(p,t)
    p=ktp('ProfileHeader'); t=rd(p); t=rep(t,'onPrimary: () -> Unit = {},','onPrimary: () -> Unit,'); wr(p,t)
    p=ktp('AccountChip'); t=rd(p)
    t=in_func(t,'AccountChip',lambda seg: seg.replace('action: () -> Unit = {}','onAction: () -> Unit').replace('onClick = action','onClick = onAction').replace('action()','onAction()'))
    wr(p,t)
    p=ktp('CopyField'); t=rd(p)
    def fn(seg):
        seg=seg.replace('onCopy: (() -> Unit)? = null','onCopy: ((String) -> Unit)? = null')
        seg=seg.replace('onCopy?.invoke()','onCopy?.invoke(value)')
        return seg
    t=in_func(t,'CopyField',fn); wr(p,t)

if __name__=='__main__':
    swift_fixes(); kotlin_fixes(); print('applied batch1')
