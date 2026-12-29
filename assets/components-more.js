var MORE_GROUPS=[["Pickers & time",[["TimePicker","time-picker.component.json","Wheel-style hour and minute selector in one glass panel, with 12/24-hour mode and a tappable AM/PM capsule.","\n<div class=\"glass tp\" id=\"mtp\">\n  <div class=\"tpwheel\" id=\"mtphour\" role=\"listbox\" aria-label=\"Hour\">\n    <button role=\"option\" data-v=\"9\">09</button>\n    <button role=\"option\" class=\"on\" data-v=\"10\" aria-selected=\"true\">10</button>\n    <button role=\"option\" data-v=\"11\">11</button>\n  </div>\n  <span class=\"tpsep\" aria-hidden=\"true\">:</span>\n  <div class=\"tpwheel\" id=\"mtpmin\" role=\"listbox\" aria-label=\"Minute\">\n    <button role=\"option\" data-v=\"25\">25</button>\n    <button role=\"option\" class=\"on\" data-v=\"30\" aria-selected=\"true\">30</button>\n    <button role=\"option\" data-v=\"35\">35</button>\n  </div>\n  <button class=\"tpampm\" id=\"mtpampm\" aria-label=\"AM or PM, currently AM\">AM</button>\n</div>\n"],["Timeline","timeline.component.json","Vertical event rail with dots, titles, timestamps and optional descriptions; the active step fills white.","\n<div class=\"tl\" aria-label=\"Order progress\">\n  <div class=\"tlev done\"><span class=\"tldot\"></span><div><b>Order placed</b><small>Today, 9:02 AM</small></div></div>\n  <div class=\"tlev done\"><span class=\"tldot\"></span><div><b>Packed</b><small>Today, 11:40 AM</small></div></div>\n  <div class=\"tlev active\"><span class=\"tldot\"></span><div><b>Out for delivery</b><small>Today, 2:15 PM</small></div></div>\n  <div class=\"tlev\"><span class=\"tldot\"></span><div><b>Delivered</b><small>Expected 6:00 PM</small></div></div>\n</div>\n"],["PullToRefresh","pull-to-refresh.component.json","Scroll container that triggers a refresh when pulled past a threshold, with a rotating arrow and a refresh spinner.","\n<div class=\"ptr\" id=\"mptr\" aria-label=\"Pull to refresh\">\n  <div class=\"ptrhead\" id=\"mptrhead\" role=\"button\" tabindex=\"0\"><span class=\"ptrarrow\" id=\"mptrarrow\" aria-hidden=\"true\">&#8595;</span><span id=\"mptrlabel\">Pull down to refresh</span></div>\n  <div class=\"ptrlist\">\n    <div class=\"glass row\"><span class=\"sq\"></span><span class=\"meta\"><b>Item Title</b><small class=\"num\">&#8593; 12%</small></span><span class=\"val num\">$142</span></div>\n    <div class=\"glass row\"><span class=\"sq\"></span><span class=\"meta\"><b>Night Harbor</b><small class=\"num\">&#8595; 4%</small></span><span class=\"val num\">$86</span></div>\n  </div>\n</div>\n"],["ScrollShade","scroll-shade.component.json","Soft black gradient fade on the top and/or bottom edge of a scroll area to signal more content.","\n<div class=\"shadebox\">\n  <div class=\"shadefade top\" aria-hidden=\"true\"></div>\n  <div class=\"shadepane\" tabindex=\"0\" aria-label=\"Scrollable list\">\n    <div class=\"glass row\"><span class=\"sq\"></span><span class=\"meta\"><b>Item Title</b><small class=\"num\">&#8593; 12%</small></span><span class=\"val num\">$142</span></div>\n    <div class=\"glass row\"><span class=\"sq\"></span><span class=\"meta\"><b>Night Harbor</b><small class=\"num\">&#8595; 4%</small></span><span class=\"val num\">$86</span></div>\n    <div class=\"glass row\"><span class=\"sq\"></span><span class=\"meta\"><b>Dune Print</b><small class=\"num\">&#8593; 3%</small></span><span class=\"val num\">$54</span></div>\n    <div class=\"glass row\"><span class=\"sq\"></span><span class=\"meta\"><b>Field Study</b><small class=\"num\">&#8593; 1%</small></span><span class=\"val num\">$38</span></div>\n  </div>\n  <div class=\"shadefade bottom\" aria-hidden=\"true\"></div>\n</div>\n"]]],["Navigation",[["Breadcrumb","breadcrumb.component.json","Horizontal path trail of tappable ancestors ending in the current page, separated by chevrons.","\n<nav class=\"crumbs\" aria-label=\"Breadcrumb\">\n  <button>Home</button><span aria-hidden=\"true\">&#8250;</span>\n  <button>Collection</button><span aria-hidden=\"true\">&#8250;</span>\n  <span class=\"cur\" aria-current=\"page\">Night Harbor</span>\n</nav>\n"],["Pagination","pagination.component.json","Page stepper with previous/next buttons, numbered page pills and a status label; the current page is filled white.","\n<div class=\"pager\" id=\"mpager\" role=\"navigation\" aria-label=\"Pagination\">\n  <button class=\"parrow\" data-dir=\"prev\" aria-label=\"Previous page\">&#8249;</button>\n  <button class=\"ppill on\" data-page=\"1\" aria-current=\"page\">1</button>\n  <button class=\"ppill\" data-page=\"2\">2</button>\n  <button class=\"ppill\" data-page=\"3\">3</button>\n  <button class=\"parrow\" data-dir=\"next\" aria-label=\"Next page\">&#8250;</button>\n</div>\n"],["Sidebar","sidebar.component.json","Vertical glass navigation rail with icon and label rows, a filled white active row and an optional title.","\n<div class=\"glass sbar\" id=\"mside\">\n  <span class=\"sbtitle\">Workspace</span>\n  <button class=\"on\" aria-current=\"page\"><svg viewBox=\"0 0 24 24\" fill=\"none\" stroke=\"currentColor\" stroke-width=\"1.8\" stroke-linecap=\"round\" stroke-linejoin=\"round\"><path d=\"M3 10.5L12 3l9 7.5\"/><path d=\"M5.5 9.5V20h13V9.5\"/></svg>Home</button>\n  <button><svg viewBox=\"0 0 24 24\" fill=\"none\" stroke=\"currentColor\" stroke-width=\"1.8\" stroke-linecap=\"round\" stroke-linejoin=\"round\"><rect x=\"3\" y=\"3\" width=\"7\" height=\"7\" rx=\"1.5\"/><rect x=\"14\" y=\"3\" width=\"7\" height=\"7\" rx=\"1.5\"/><rect x=\"3\" y=\"14\" width=\"7\" height=\"7\" rx=\"1.5\"/><rect x=\"14\" y=\"14\" width=\"7\" height=\"7\" rx=\"1.5\"/></svg>Collection<span class=\"sbbadge\">12</span></button>\n  <button><svg viewBox=\"0 0 24 24\" fill=\"none\" stroke=\"currentColor\" stroke-width=\"1.8\" stroke-linecap=\"round\" stroke-linejoin=\"round\"><circle cx=\"12\" cy=\"12\" r=\"3\"/><path d=\"M19.4 15a1.7 1.7 0 00.3 1.9l.1.1a2 2 0 11-2.8 2.8l-.1-.1a1.7 1.7 0 00-1.9-.3 1.7 1.7 0 00-1 1.5V21a2 2 0 11-4 0v-.1a1.7 1.7 0 00-1.1-1.5 1.7 1.7 0 00-1.9.3l-.1.1a2 2 0 11-2.8-2.8l.1-.1a1.7 1.7 0 00.3-1.9 1.7 1.7 0 00-1.5-1H3a2 2 0 110-4h.1a1.7 1.7 0 001.5-1.1 1.7 1.7 0 00-.3-1.9l-.1-.1a2 2 0 112.8-2.8l.1.1a1.7 1.7 0 001.9.3h.1a1.7 1.7 0 001-1.5V3a2 2 0 114 0v.1a1.7 1.7 0 001 1.5h.1a1.7 1.7 0 001.9-.3l.1-.1a2 2 0 112.8 2.8l-.1.1a1.7 1.7 0 00-.3 1.9v.1a1.7 1.7 0 001.5 1H21a2 2 0 110 4h-.1a1.7 1.7 0 00-1.5 1z\"/></svg>Settings</button>\n</div>\n"],["SplitView","split-view.component.json","Two-pane layout with a sidebar and detail area separated by a hairline divider; collapses to a single column on compact width.","\n<div class=\"split\">\n  <div class=\"splitpane\">\n    <div class=\"glass row\"><span class=\"sq\" style=\"width:26px;height:26px\"></span><span class=\"meta\"><b>Inbox</b><small>12 unread</small></span></div>\n    <div class=\"glass row\"><span class=\"sq\" style=\"width:26px;height:26px\"></span><span class=\"meta\"><b>Drafts</b><small>3 saved</small></span></div>\n    <div class=\"glass row\"><span class=\"sq\" style=\"width:26px;height:26px\"></span><span class=\"meta\"><b>Sent</b><small>Last: Mon</small></span></div>\n  </div>\n  <div class=\"splitline\" aria-hidden=\"true\"></div>\n  <div class=\"splitmain\"><b>Inbox</b><p>Pick a conversation to read it here.</p></div>\n</div>\n"]]],["Interaction & feedback",[["FocusRing","focus-ring.component.json","High-contrast outline around a control to show keyboard focus, offset from the control by the focus token.","\n<div class=\"focusdemo\">\n  <button class=\"btn\" style=\"font-size:12px;height:40px\">Save</button>\n  <span class=\"focuswrap\"><button class=\"btn\" style=\"font-size:12px;height:40px\">Continue</button></span>\n  <small>Keyboard focus</small>\n</div>\n"],["ResizablePanel","resizable-panel.component.json","Panel with a draggable vertical handle that resizes a bound width between a minimum and a maximum.","\n<div class=\"rpanel\" id=\"mrpanel\">\n  <div class=\"rcontent\" id=\"mrcontent\">Panel</div>\n  <div class=\"rhandle\" id=\"mrhandle\" role=\"separator\" aria-orientation=\"vertical\" aria-label=\"Resize panel\" aria-valuemin=\"90\" aria-valuemax=\"240\" aria-valuenow=\"150\" tabindex=\"0\"></div>\n  <div class=\"rrest\">Detail area</div>\n</div>\n"],["WebViewFrame","webview-frame.component.json","Container that hosts a web view for a URL with a loading bar, error message and retry control.","\n<div class=\"wvframe\" id=\"mwv\">\n  <div class=\"wvbar\" id=\"mwvbar\" aria-hidden=\"true\"></div>\n  <div class=\"wvpage\" id=\"mwvpage\">\n    <span class=\"wvurl\">example.com</span>\n    <div class=\"wvline\" style=\"width:70%\"></div>\n    <div class=\"wvline\" style=\"width:52%\"></div>\n    <div class=\"wvline\" style=\"width:60%\"></div>\n  </div>\n  <div class=\"wverr\" id=\"mwverr\" hidden>\n    <b>Could not load page</b>\n    <small>example.com</small>\n    <button id=\"mwvretry\">Retry</button>\n  </div>\n</div>\n"],["SyncIndicator","sync-indicator.component.json","Compact sync status row with a state glyph (spinning while syncing) and an optional detail line.","\n<div class=\"syncbox\">\n  <div class=\"syncrow\"><span class=\"syncspin\" aria-hidden=\"true\"></span><div><b>Syncing&#8230;</b><small>24 items</small></div></div>\n  <div class=\"syncrow\"><svg viewBox=\"0 0 24 24\" fill=\"none\" stroke=\"currentColor\" stroke-width=\"2\" stroke-linecap=\"round\" stroke-linejoin=\"round\"><circle cx=\"12\" cy=\"12\" r=\"9\"/><path d=\"M8 12.5l2.8 2.8L16 9.5\"/></svg><div><b>Synced</b><small>2 min ago</small></div></div>\n  <div class=\"syncrow\"><svg viewBox=\"0 0 24 24\" fill=\"none\" stroke=\"currentColor\" stroke-width=\"2\" stroke-linecap=\"round\" stroke-linejoin=\"round\"><path d=\"M3 3l18 18\"/><path d=\"M8.5 4.5a9 9 0 0111 11\"/><path d=\"M4.5 8.5a9 9 0 000 7\"/><circle cx=\"12\" cy=\"19\" r=\"1\" fill=\"currentColor\" stroke=\"none\"/></svg><div><b>Offline</b><small>Changes saved locally</small></div></div>\n  <div class=\"syncrow err\"><svg viewBox=\"0 0 24 24\" fill=\"none\" stroke=\"currentColor\" stroke-width=\"2\" stroke-linecap=\"round\"><circle cx=\"12\" cy=\"12\" r=\"9\"/><path d=\"M12 7.5v5.5\"/><circle cx=\"12\" cy=\"16.2\" r=\"1\" fill=\"currentColor\" stroke=\"none\"/></svg><div><b>Sync failed</b><small>Tap to retry</small></div></div>\n</div>\n"]]]];

var MORE_CSS="\n.tp{display:flex;align-items:center;justify-content:center;gap:8px;padding:12px 16px;border-radius:16px}\n.tpwheel{display:flex;flex-direction:column;gap:4px}\n.tpwheel button{min-height:38px;padding:0 14px;border-radius:999px;border:0;background:none;color:var(--ink);font-family:var(--font-heading);font-variant-numeric:tabular-nums;font-size:16px;font-weight:600;cursor:pointer}\n.tpwheel button.on{background:var(--accent);color:var(--on-accent)}\n.tpsep{color:var(--mute);font-size:18px;font-weight:600}\n.tpampm{min-width:44px;min-height:44px;border-radius:999px;background:var(--accent);color:var(--on-accent);border:0;font-family:var(--font-heading);font-size:12px;font-weight:600;cursor:pointer}\n.tl{display:flex;flex-direction:column}\n.tlev{display:flex;gap:12px;position:relative;padding-bottom:16px}\n.tlev:last-child{padding-bottom:0}\n.tlev::before{content:\"\";position:absolute;left:4px;top:14px;bottom:0;width:1px;background:var(--line)}\n.tlev:last-child::before{display:none}\n.tldot{width:9px;height:9px;border-radius:999px;background:var(--surface-2);border:1px solid var(--line-strong);margin-top:5px;flex:none;position:relative;z-index:1}\n.tlev.done .tldot,.tlev.active .tldot{background:var(--ink);border-color:transparent}\n.tlev b{display:block;font-size:12px;font-weight:600}\n.tlev small{font-size:10.5px;color:var(--mute)}\n.ptrhead{display:flex;align-items:center;justify-content:center;gap:6px;min-height:32px;color:var(--mute);font-size:11px;cursor:pointer;user-select:none}\n.ptrarrow{display:inline-block;font-size:12px;transition:transform 160ms cubic-bezier(.2,0,0,1)}\n.ptr.ready .ptrarrow{transform:rotate(180deg)}\n.ptrlist{display:flex;flex-direction:column;gap:8px}\n.ptrspin{width:12px;height:12px;border-radius:999px;border:1.5px solid var(--line);border-top-color:var(--ink);animation:mptspin .8s linear infinite}\n@keyframes mptspin{to{transform:rotate(360deg)}}\n@keyframes mldspin{to{transform:rotate(360deg)}}\n.shadebox{position:relative;border-radius:14px;overflow:hidden}\n.shadefade{position:absolute;left:0;right:0;height:26px;pointer-events:none;z-index:2}\n.shadefade.top{top:0;background:linear-gradient(180deg,color-mix(in srgb,var(--paper) 92%,transparent),transparent)}\n.shadefade.bottom{bottom:0;background:linear-gradient(0deg,color-mix(in srgb,var(--paper) 92%,transparent),transparent)}\n.shadepane{max-height:126px;overflow-y:auto;scrollbar-width:none;display:flex;flex-direction:column;gap:8px;padding:22px 0}\n.shadepane::-webkit-scrollbar{display:none}\n.crumbs{display:flex;align-items:center;gap:2px;flex-wrap:wrap}\n.crumbs button{min-height:44px;padding:0 8px;background:none;border:0;color:var(--body);font-family:var(--font-body);font-size:11px;cursor:pointer}\n.crumbs span{color:var(--mute);font-size:12px;padding:0 2px}\n.crumbs .cur{color:var(--ink);font-weight:600;padding:0 8px}\n.pager{display:flex;align-items:center;gap:4px}\n.parrow{width:44px;height:44px;border-radius:999px;background:color-mix(in srgb,var(--ink) 6%,transparent);border:1px solid var(--line);color:var(--ink);font-size:16px;line-height:1;cursor:pointer}\n.parrow:disabled{opacity:.45;cursor:default}\n.ppill{min-width:44px;height:44px;border-radius:999px;border:0;background:none;color:var(--ink);font-family:var(--font-heading);font-variant-numeric:tabular-nums;font-size:12px;font-weight:600;cursor:pointer}\n.ppill.on{background:var(--accent);color:var(--on-accent)}\n.sbar{display:flex;flex-direction:column;gap:4px;padding:8px;border-radius:16px;width:100%;max-width:230px}\n.sbtitle{font-size:10.5px;font-weight:600;color:var(--mute);padding:4px 12px 0}\n.sbar button{display:flex;align-items:center;gap:8px;min-height:44px;padding:0 12px;border-radius:10px;border:0;background:none;color:var(--ink);font-family:var(--font-body);font-size:13px;text-align:left;cursor:pointer}\n.sbar button svg{width:16px;height:16px;flex:none}\n.sbar button.on{background:var(--accent);color:var(--on-accent);font-weight:600}\n.sbbadge{margin-left:auto;font-family:var(--font-heading);font-variant-numeric:tabular-nums;font-size:10.5px;font-weight:600;padding:2px 6px;border-radius:999px;background:color-mix(in srgb,var(--ink) 8%,transparent)}\n.sbar button.on .sbbadge{background:color-mix(in srgb,var(--vl-theme-scrim) 15%,transparent)}\n.split{display:flex;height:150px;border-radius:16px;overflow:hidden;border:1px solid var(--line);background:var(--surface)}\n.splitpane{width:46%;padding:8px;display:flex;flex-direction:column;gap:6px;overflow:auto;scrollbar-width:none}\n.splitpane::-webkit-scrollbar{display:none}\n.splitline{width:1px;background:var(--line);flex:none}\n.splitmain{flex:1;padding:14px;font-size:11px;line-height:1.5;color:var(--mute)}\n.splitmain b{display:block;color:var(--ink);font-size:12px;margin-bottom:4px}\n.splitmain p{margin:0}\n.focusdemo{display:flex;align-items:center;gap:14px;flex-wrap:wrap}\n.focusdemo small{font-size:10.5px;color:var(--mute)}\n.focuswrap{display:inline-block;border-radius:999px;box-shadow:0 0 0 3px var(--paper),0 0 0 5px var(--ink)}\n.rpanel{display:flex;align-items:stretch;height:110px;border-radius:14px;overflow:hidden;background:var(--surface);border:1px solid var(--line)}\n.rcontent{width:150px;flex:none;display:grid;place-items:center;background:var(--glass-fill);font-size:11px;color:var(--ink)}\n.rhandle{width:2px;flex:none;background:color-mix(in srgb,var(--ink) 35%,transparent);margin:0 8px;cursor:col-resize;touch-action:none}\n.rhandle.drag,.rhandle:focus-visible{background:var(--ink);outline:none}\n.rrest{flex:1;display:grid;place-items:center;font-size:11px;color:var(--mute)}\n.wvframe{position:relative;min-height:150px;border-radius:16px;border:1px solid var(--line);overflow:hidden;background:var(--surface);display:flex;flex-direction:column;cursor:pointer}\n.wvbar{height:3px;background:var(--ink);width:100%;transition:width .7s ease}\n.wvpage{padding:14px;display:flex;flex-direction:column;gap:8px;flex:1}\n.wvurl{font-family:var(--font-heading);font-size:10.5px;color:var(--mute)}\n.wvline{height:8px;border-radius:999px;background:var(--line)}\n.wverr{position:absolute;inset:0;background:color-mix(in srgb,var(--surface) 94%,transparent);display:flex;flex-direction:column;align-items:center;justify-content:center;gap:8px;cursor:default}\n.wverr b{font-size:12px}\n.wverr small{font-size:10.5px;color:var(--mute)}\n.wverr button{min-height:44px;padding:0 16px;border-radius:999px;border:0;background:var(--accent);color:var(--on-accent);font-family:var(--font-heading);font-size:11px;font-weight:600;cursor:pointer}\n.syncbox{display:flex;flex-direction:column;gap:2px}\n.syncrow{display:flex;align-items:center;gap:8px;min-height:44px;padding:0 12px}\n.syncrow svg,.syncspin{width:16px;height:16px;flex:none}\n.syncrow b{display:block;font-size:12px;font-weight:600}\n.syncrow small{font-size:10.5px;color:var(--mute)}\n.syncrow.err{color:var(--vl-theme-danger)}\n.syncspin{border-radius:999px;border:1.5px solid var(--line);border-top-color:var(--ink);animation:syncspin .9s linear infinite}\n@keyframes syncspin{to{transform:rotate(360deg)}}\n";

(function moreInit() {
  var main = document.getElementById("main");
  if (!main) return;
  var style = document.createElement("style");
  style.textContent = MORE_CSS;
  document.head.appendChild(style);

  MORE_GROUPS.forEach(function (group) {
    var sec = document.createElement("section");
    sec.className = "group";
    sec.setAttribute("data-group", "");
    var html = '<h2>' + group[0] + ' <em>' + group[1].length + '</em></h2><div class="grid">';
    group[1].forEach(function (c) {
      html += '<article class="comp" data-search="' + c[0].toLowerCase() + '" data-desc="' + c[2].toLowerCase().replace(/"/g, "&quot;") + '">' +
        '<div class="chead"><h3>' + c[0] + '</h3><a class="speclink" href="https://github.com/vectolith/glae/blob/main/specs/components/' + c[1] + '" target="_blank" rel="noopener">Spec</a></div>' +
        '<p class="desc">' + c[2] + '</p><div class="demo">' + c[3] + '</div></article>';
    });
    html += '</div>';
    sec.innerHTML = html;
    main.appendChild(sec);
  });

  var meta = document.querySelector(".sitehead .meta span");
  if (meta) meta.textContent = main.querySelectorAll(".comp").length + " components";

  // TimePicker
  ["mtphour", "mtpmin"].forEach(function (id) {
    var wheel = document.getElementById(id);
    if (!wheel) return;
    Array.prototype.forEach.call(wheel.querySelectorAll("button"), function (b) {
      b.addEventListener("click", function () {
        Array.prototype.forEach.call(wheel.querySelectorAll("button"), function (x) { x.classList.remove("on"); x.removeAttribute("aria-selected"); });
        b.classList.add("on");
        b.setAttribute("aria-selected", "true");
      });
    });
  });
  var ampm = document.getElementById("mtpampm");
  if (ampm) ampm.addEventListener("click", function () {
    var next = ampm.textContent.trim() === "AM" ? "PM" : "AM";
    ampm.textContent = next;
    ampm.setAttribute("aria-label", "AM or PM, currently " + next);
  });

  // PullToRefresh: tap the header to simulate a pull past the threshold and a refresh
  var ptr = document.getElementById("mptr"), ptrHead = document.getElementById("mptrhead"), ptrLabel = document.getElementById("mptrlabel"), ptrArrow = document.getElementById("mptrarrow");
  if (ptr && ptrHead) {
    var refreshing = false;
    function runRefresh() {
      if (refreshing) return;
      refreshing = true;
      ptr.classList.add("ready");
      ptrLabel.textContent = "Release to refresh";
      var spin = document.createElement("span");
      spin.className = "ptrspin";
      spin.setAttribute("aria-label", "Refreshing");
      setTimeout(function () {
        ptrArrow.style.display = "none";
        ptrHead.insertBefore(spin, ptrHead.firstChild);
        ptrLabel.textContent = "Refreshing\u2026";
        setTimeout(function () {
          spin.remove();
          ptrArrow.style.display = "";
          ptr.classList.remove("ready");
          ptrLabel.textContent = "Pull down to refresh";
          refreshing = false;
        }, 1200);
      }, 260);
    }
    ptrHead.addEventListener("click", runRefresh);
    ptrHead.addEventListener("keydown", function (e) { if (e.key === "Enter" || e.key === " ") { e.preventDefault(); runRefresh(); } });
  }

  // Pagination
  var pager = document.getElementById("mpager");
  if (pager) {
    var page = 1, total = 3;
    var prev = pager.querySelector('[data-dir="prev"]'), next = pager.querySelector('[data-dir="next"]');
    function drawPager() {
      Array.prototype.forEach.call(pager.querySelectorAll(".ppill"), function (p) {
        var on = Number(p.dataset.page) === page;
        p.classList.toggle("on", on);
        if (on) p.setAttribute("aria-current", "page"); else p.removeAttribute("aria-current");
      });
      prev.disabled = page <= 1;
      next.disabled = page >= total;
    }
    prev.addEventListener("click", function () { page = Math.max(1, page - 1); drawPager(); });
    next.addEventListener("click", function () { page = Math.min(total, page + 1); drawPager(); });
    Array.prototype.forEach.call(pager.querySelectorAll(".ppill"), function (p) {
      p.addEventListener("click", function () { page = Number(p.dataset.page); drawPager(); });
    });
    drawPager();
  }

  // Sidebar
  var side = document.getElementById("mside");
  if (side) Array.prototype.forEach.call(side.querySelectorAll("button"), function (b) {
    b.addEventListener("click", function () {
      Array.prototype.forEach.call(side.querySelectorAll("button"), function (x) { x.classList.remove("on"); x.removeAttribute("aria-current"); });
      b.classList.add("on");
      b.setAttribute("aria-current", "page");
    });
  });

  // ResizablePanel
  var handle = document.getElementById("mrhandle"), content = document.getElementById("mrcontent");
  if (handle && content) {
    var dragging = false, startX = 0, startW = 150;
    function setWidth(w) {
      var clamped = Math.min(240, Math.max(90, Math.round(w)));
      content.style.width = clamped + "px";
      handle.setAttribute("aria-valuenow", String(clamped));
    }
    handle.addEventListener("pointerdown", function (e) {
      dragging = true; startX = e.clientX; startW = content.getBoundingClientRect().width;
      handle.classList.add("drag");
      if (handle.setPointerCapture) handle.setPointerCapture(e.pointerId);
      e.preventDefault();
    });
    handle.addEventListener("pointermove", function (e) { if (dragging) setWidth(startW + (e.clientX - startX)); });
    function endDrag() { dragging = false; handle.classList.remove("drag"); }
    handle.addEventListener("pointerup", endDrag);
    handle.addEventListener("pointercancel", endDrag);
    handle.addEventListener("keydown", function (e) {
      var w = content.getBoundingClientRect().width;
      if (e.key === "ArrowLeft") { setWidth(w - 20); e.preventDefault(); }
      if (e.key === "ArrowRight") { setWidth(w + 20); e.preventDefault(); }
    });
  }

  // WebViewFrame: tap to show the error state; Retry reloads through the loading bar
  var wv = document.getElementById("mwv"), wvBar = document.getElementById("mwvbar"), wvErr = document.getElementById("mwverr"), wvRetry = document.getElementById("mwvretry"), wvPage = document.getElementById("mwvpage");
  if (wv && wvBar && wvErr && wvRetry) {
    function loadFrame() {
      wvErr.hidden = true;
      wvBar.style.transition = "none";
      wvBar.style.width = "0";
      void wvBar.offsetWidth;
      wvBar.style.transition = "width .7s ease";
      wvBar.style.width = "100%";
      wvPage.setAttribute("aria-label", "Loading page");
      setTimeout(function () { wvBar.style.width = "0"; wvBar.style.transition = "none"; wvPage.setAttribute("aria-label", "Page loaded"); }, 760);
    }
    wvPage.addEventListener("click", function () { wvErr.hidden = false; });
    wvRetry.addEventListener("click", function (e) { e.stopPropagation(); loadFrame(); });
  }
})();
