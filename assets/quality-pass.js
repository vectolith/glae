/* Quality pass: live interactive samples and spec-matched descriptions for the 25
   production-grade components. Runs after every other pass, so it replaces their demos. */
(function () {
  var main = document.getElementById("main"); if (!main) return;

  var cards = Array.prototype.slice.call(main.querySelectorAll("article.comp"));
  function card(n) { return cards.filter(function (c) { var h = c.querySelector("h3"); return h && h.textContent.trim() === n; })[0]; }
  function demo(n) { var c = card(n); return c ? c.querySelector(".demo") : null; }
  function desc(n, text) { var c = card(n); var p = c && c.querySelector(".desc"); if (p) p.textContent = text; }
  function toast(msg) {
    if (window.__polish && window.__polish.toast) { window.__polish.toast(msg); return; }
    var t = document.querySelector(".gtoast");
    if (!t) { t = document.createElement("div"); t.className = "gtoast"; t.setAttribute("role", "status"); t.style.cssText = "position:fixed;left:50%;bottom:22px;transform:translateX(-50%);z-index:99;padding:10px 16px;border-radius:999px;background:var(--glass-fill);border:1px solid var(--glass-edge);font-size:12px;font-weight:600;color:var(--ink)"; document.body.appendChild(t); }
    t.textContent = msg; t.hidden = false; clearTimeout(t._h);
    t._h = setTimeout(function () { t.hidden = true; }, 1500);
  }
  function copy(text) { if (navigator.clipboard) navigator.clipboard.writeText(text).catch(function () {}); }
  var IC = {
    search: '<svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8" stroke-linecap="round"><circle cx="11" cy="11" r="6.5"/><path d="M16 16l4.5 4.5"/></svg>',
    tray: '<svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.7" stroke-linecap="round" stroke-linejoin="round"><path d="M4 13l2-7h12l2 7v5H4z"/><path d="M4 13h5l1 3h4l1-3h5"/></svg>',
    clock: '<svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.7" stroke-linecap="round" stroke-linejoin="round"><circle cx="12" cy="12" r="9"/><path d="M12 7.5V12l3 2"/></svg>',
    inbox: '<svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.7" stroke-linecap="round" stroke-linejoin="round"><path d="M4 12l2.5-7h11L20 12v6H4z"/><path d="M4 12h5l1 2.5h4l1-2.5h5"/></svg>',
    plus: '<svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round"><path d="M12 5v14M5 12h14"/></svg>',
    compass: '<svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8" stroke-linecap="round" stroke-linejoin="round"><circle cx="12" cy="12" r="9"/><path d="M15.5 8.5l-2 5-5 2 2-5z"/></svg>',
    check: '<svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="3" stroke-linecap="round" stroke-linejoin="round"><path d="M5 12.5l4.5 4.5L19 7.5"/></svg>',
    copy: '<svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><rect x="9" y="9" width="11" height="11" rx="2"/><path d="M5 15V6a2 2 0 012-2h9"/></svg>',
    warn: '<svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><circle cx="12" cy="12" r="9"/><path d="M12 7.5v5.8"/><circle cx="12" cy="16.4" r=".9" fill="currentColor" stroke="none"/></svg>',
    info: '<svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round"><circle cx="12" cy="12" r="9"/><path d="M12 11v5.5"/><circle cx="12" cy="7.8" r=".9" fill="currentColor" stroke="none"/></svg>',
    ok: '<svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><circle cx="12" cy="12" r="9"/><path d="M8 12.5l2.8 2.8L16 9.5"/></svg>',
    x: '<svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round"><path d="M8 8l8 8M16 8l-8 8"/></svg>',
    share: '<svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><path d="M12 3v12"/><path d="M7.5 7.5L12 3l4.5 4.5"/><path d="M5 14v5h14v-5"/></svg>',
    up: '<svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><path d="M12 19V5"/><path d="M6 11l6-6 6 6"/></svg>',
    seal: '<svg viewBox="0 0 24 24" fill="currentColor"><path d="M23 12l-2.44-2.79.34-3.69-3.61-.82-1.89-3.2L12 2.96 8.6 1.5 6.71 4.69 3.1 5.5l.34 3.7L1 12l2.44 2.79-.34 3.7 3.61.82L8.6 22.5l3.4-1.47 3.4 1.46 1.89-3.19 3.61-.82-.34-3.69L23 12zm-12.91 4.72l-3.8-3.81 1.48-1.48 2.32 2.33 5.85-5.87 1.48 1.48-7.33 7.35z"/></svg>',
    sealOutline: '<svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8" stroke-linejoin="round"><path d="M23 12l-2.44-2.79.34-3.69-3.61-.82-1.89-3.2L12 2.96 8.6 1.5 6.71 4.69 3.1 5.5l.34 3.7L1 12l2.44 2.79-.34 3.7 3.61.82L8.6 22.5l3.4-1.47 3.4 1.46 1.89-3.19 3.61-.82-.34-3.69L23 12zm-12.91 4.72l-3.8-3.81 1.48-1.48 2.32 2.33 5.85-5.87 1.48 1.48-7.33 7.35z"/></svg>',
    glyph: '<svg viewBox="0 0 24 24" fill="currentColor"><path d="M23 12l-2.44-2.79.34-3.69-3.61-.82-1.89-3.2L12 2.96 8.6 1.5 6.71 4.69 3.1 5.5l.34 3.7L1 12l2.44 2.79-.34 3.7 3.61.82L8.6 22.5l3.4-1.47 3.4 1.46 1.89-3.19 3.61-.82-.34-3.69L23 12zm-12.91 4.72l-3.8-3.81 1.48-1.48 2.32 2.33 5.85-5.87 1.48 1.48-7.33 7.35z"/></svg>'
  };
  function qr(value) {
    var n = 25, seed = 2166136261, i;
    for (i = 0; i < value.length; i++) { seed ^= value.charCodeAt(i); seed = Math.imul(seed, 16777619); }
    function finder(r, c) {
      var inTL = r < 7 && c < 7, inTR = r < 7 && c >= n - 7, inBL = r >= n - 7 && c < 7;
      if (!inTL && !inTR && !inBL) return null;
      var rr = r >= n - 7 ? r - (n - 7) : r, cc = c >= n - 7 ? c - (n - 7) : c;
      return rr === 0 || rr === 6 || cc === 0 || cc === 6 || (rr >= 2 && rr <= 4 && cc >= 2 && cc <= 4);
    }
    var rects = "";
    for (var r = 0; r < n; r++) for (var c = 0; c < n; c++) {
      var f = finder(r, c), on;
      if (f !== null) on = f;
      else { var x = (seed ^ Math.imul(r + 1, 73856093) ^ Math.imul(c + 1, 19349663)) >>> 0; x ^= x >>> 13; x = Math.imul(x, 1274126177) >>> 0; x ^= x >>> 16; on = (x & 1) === 1; }
      if (on) rects += '<rect x="' + c + '" y="' + r + '" width="1.05" height="1.05" fill="var(--paper)"/>';
    }
    return '<svg viewBox="0 0 ' + n + ' ' + n + '" shape-rendering="crispEdges">' + rects + "</svg>";
  }

  // ---- AvatarStack
  (function () {
    var d = demo("AvatarStack"); if (!d) return;
    desc("AvatarStack", "Overlapping circular avatars with a count badge for the people beyond the visible limit; supports compact sizing, pressed, focused, disabled and empty states.");
    d.innerHTML = '<div class="qp-col">' +
      '<div class="qp-avrow" id="qpav" role="group" aria-label="People"></div>' +
      '<div class="qp-row"><button class="qp-btn" id="qpavmode">Compact</button><button class="qp-btn" id="qpavoff" aria-pressed="false">Disable</button><button class="qp-btn" id="qpavempty" aria-pressed="false">Empty</button></div></div>';
    var names = ["Ava", "Liam", "Mia", "Noah", "Zoe", "Eli"];
    var max = 3, disabled = false, sel = -1;
    var empty = false;
    function draw() {
      var host = document.getElementById("qpav");
      host.className = "qp-avrow" + (max === 2 ? " compact" : "");
      host.style.opacity = disabled ? ".45" : "";
      if (empty) {
        host.innerHTML = '<span class="qp-cap" aria-label="No people">No people</span>';
        return;
      }
      var html = "";
      names.slice(0, max).forEach(function (n, i) {
        html += '<button class="qp-av" data-i="' + i + '" aria-pressed="' + (sel === i) + '" aria-label="' + n + ', person ' + (i + 1) + ' of ' + names.length + '"' + (disabled ? " disabled" : "") + '><span class="in">' + n[0] + '</span></button>';
      });
      var over = names.length - max;
      html += '<span class="qp-avmore"><b aria-label="' + over + ' more">+' + over + '</b></span>';
      host.innerHTML = html;
      Array.prototype.forEach.call(host.querySelectorAll(".qp-av"), function (b) {
        b.addEventListener("click", function () { sel = Number(b.dataset.i); draw(); toast("Selected " + names[sel]); });
      });
    }
    document.getElementById("qpavmode").addEventListener("click", function (e) { max = max === 3 ? 2 : 3; e.currentTarget.textContent = max === 3 ? "Compact" : "Default"; draw(); });
    document.getElementById("qpavoff").addEventListener("click", function (e) { disabled = !disabled; e.currentTarget.classList.toggle("on", disabled); e.currentTarget.setAttribute("aria-pressed", String(disabled)); draw(); });
    document.getElementById("qpavempty").addEventListener("click", function (e) { empty = !empty; e.currentTarget.classList.toggle("on", empty); e.currentTarget.setAttribute("aria-pressed", String(empty)); draw(); });
    draw();
  })();

  // ---- Badge
  (function () {
    var d = demo("Badge"); if (!d) return;
    desc("Badge", "Small count or status pill over a dark edge in count, status and dot variants, with danger and muted tones and truncation past 99.");
    d.innerHTML = '<div class="qp-col"><div class="qp-row" id="qpbadges"></div>' +
      '<div class="qp-row"><button class="qp-btn" id="qpbadgeplus">Add one</button><span class="qp-cap" id="qpbadgecap">Count 12</span></div></div>';
    var n = 12;
    function draw() {
      var shown = n > 99 ? "99+" : String(n);
      document.getElementById("qpbadges").innerHTML =
        '<span class="qp-badge" aria-label="' + n + ' new items">' + shown + '</span>' +
        '<span class="qp-badge status">New</span>' +
        '<span class="qp-badge danger" aria-label="' + n + ' errors">' + shown + '</span>' +
        '<span class="qp-badge muted">Muted</span>' +
        '<span class="qp-badge dot" aria-label="Active"></span>' +
        '<span class="qp-badge off" aria-disabled="true">Off</span>';
      document.getElementById("qpbadgecap").textContent = n > 99 ? "Count " + n + " (shown 99+)" : "Count " + n;
    }
    document.getElementById("qpbadgeplus").addEventListener("click", function () { n += 13; if (n > 140) n = 104; draw(); });
    draw();
  })();

  // ---- Banner
  (function () {
    var d = demo("Banner"); if (!d) return;
    desc("Banner", "Inline glass notice across the width: leading icon, title, one line of body text, an optional action with loading state and a 44pt dismiss control.");
    d.innerHTML = '<div class="qp-col"><div class="glass qp-banner" id="qpbanner" role="status">' +
      '<span class="qp-bic">' + IC.warn + '</span>' +
      '<div class="qp-btxt"><b>Storage is full</b><small>New items stay on this device until you free up space.</small></div>' +
      '<button class="qp-bact" id="qpbact">Resume</button>' +
      '<button class="qp-bx" id="qpbx" aria-label="Dismiss">' + IC.x + '</button></div>' +
      '<div id="qpbback"></div></div>';
    var banner = document.getElementById("qpbanner"), act = document.getElementById("qpbact"), back = document.getElementById("qpbback");
    var done = false;
    act.addEventListener("click", function () {
      if (done) { toast("Backup resumed"); return; }
      act.disabled = true; act.innerHTML = '<i class="qp-spin"></i>Resuming';
      act.setAttribute("aria-busy", "true");
      setTimeout(function () {
        done = true;
        act.removeAttribute("aria-busy");
        banner.querySelector(".qp-bic").innerHTML = IC.ok;
        banner.querySelector("b").textContent = "Backup resumed";
        banner.querySelector("small").textContent = "Everything is syncing again.";
        act.disabled = false; act.textContent = "Done";
      }, 900);
    });
    document.getElementById("qpbx").addEventListener("click", function () {
      banner.classList.add("dismissed");
      back.innerHTML = '<button class="qp-btn" id="qpbreshow">Show banner</button>';
      document.getElementById("qpbreshow").addEventListener("click", function () { banner.classList.remove("dismissed"); back.innerHTML = ""; });
    });
  })();

  // ---- Card
  (function () {
    var d = demo("Card"); if (!d) return;
    desc("Card", "Content card on the black canvas with a hairline border or the Liquid Glass surface; interactive cards show pressed, focused, selected, disabled and loading states.");
    d.innerHTML = '<div class="qp-col"><div class="glass card">' +
      '<div class="thumb"></div><p>Design draft, 24 × 36 in. Updated on 12 Jan.</p></div>' +
      '<div class="qp-cardgrid">' +
      '<button class="qp-cmini" id="qpcardsel" aria-pressed="false"><b>Selectable</b><span>Tap to select</span></button>' +
      '<button class="qp-cmini" disabled><b>Disabled</b><span>Unavailable</span></button>' +
      '<button class="qp-cmini loading" id="qpcardload" aria-label="Load card"><i class="qp-spin"></i></button>' +
      '<div class="qp-cmini"><b>Default</b><span>Hairline card</span></div></div></div>';
    var sel = document.getElementById("qpcardsel");
    sel.addEventListener("click", function () {
      var on = sel.getAttribute("aria-pressed") !== "true";
      sel.setAttribute("aria-pressed", String(on)); sel.querySelector("span").textContent = on ? "Selected" : "Tap to select";
    });
    var ld = document.getElementById("qpcardload");
    ld.addEventListener("click", function () {
      ld.classList.remove("loading"); ld.innerHTML = "<b>Loaded</b><span>Content ready</span>";
      toast("Card loaded");
    });
  })();

  // ---- Checklist
  (function () {
    var d = demo("Checklist"); if (!d) return;
    desc("Checklist", "Tick list: a check circle beside each item, filled white when done and a hairline ring when not; each row is a 44pt toggle with pressed, focused and disabled states and an empty state.");
    d.innerHTML = '<div class="qp-col"><div class="glass card qp-check" id="qpcheck" style="align-items:stretch"></div>' +
      '<div class="qp-row"><button class="qp-btn" id="qpcheckemptybtn">Empty state</button><button class="qp-btn" id="qpcheckoff" aria-pressed="false">Disable</button></div></div>';
    var items = [["Create an account", true], ["Verify your email", true], ["Set a display name", false], ["Finish setup", false]];
    var empty = false, disabled = false;
    function draw() {
      var host = document.getElementById("qpcheck");
      if (empty) { host.innerHTML = '<span class="qp-checkempty">Nothing to do</span>'; return; }
      host.innerHTML = items.map(function (it, i) {
        return '<button role="checkbox" aria-checked="' + it[1] + '" data-i="' + i + '"' + (disabled ? " disabled" : "") + '>' +
          '<span class="circ">' + IC.check + '</span><span class="txt">' + it[0] + '</span></button>';
      }).join("");
      Array.prototype.forEach.call(host.querySelectorAll("button"), function (b) {
        b.addEventListener("click", function () { var i = Number(b.dataset.i); items[i][1] = !items[i][1]; draw(); });
      });
    }
    document.getElementById("qpcheckemptybtn").addEventListener("click", function (e) { empty = !empty; e.currentTarget.textContent = empty ? "Show items" : "Empty state"; draw(); });
    document.getElementById("qpcheckoff").addEventListener("click", function (e) { disabled = !disabled; e.currentTarget.classList.toggle("on", disabled); e.currentTarget.setAttribute("aria-pressed", String(disabled)); draw(); });
    draw();
  })();

  // ---- CopyField
  (function () {
    var d = demo("CopyField"); if (!d) return;
    desc("CopyField", "Glass capsule holding a monospaced value with a 44pt copy control; copying switches the icon to a check and announces the copied state, with disabled and error states.");
    var val = "GLÆ-7F4A-1C2E-9B08-D3F5";
    d.innerHTML = '<div class="qp-col">' +
      '<div class="glass qp-copy" id="qpcopy"><code>' + val + '</code><button id="qpcopybtn" aria-label="Copy"><span>' + IC.copy + '</span></button></div>' +
      '<div class="qp-inline"><code>' + val + '</code><button id="qpinlinebtn" aria-label="Copy inline">' + IC.copy + '</button></div>' +
      '<div class="qp-row"><button class="qp-btn" id="qpcopyerr" aria-pressed="false">Error</button><button class="qp-btn" id="qpcopyoff" aria-pressed="false">Disable</button></div></div>';
    var off = false;
    function wire(btn, box, inline) {
      btn.addEventListener("click", function () {
        if (btn.disabled) return;
        copy(val);
        btn.innerHTML = inline ? IC.check : '<span>' + IC.check + '</span>';
        btn.setAttribute("aria-label", "Copied");
        if (box) box.setAttribute("data-copied", "true");
        toast("Copied");
        setTimeout(function () { btn.innerHTML = inline ? IC.copy : '<span>' + IC.copy + '</span>'; btn.setAttribute("aria-label", "Copy"); if (box) box.removeAttribute("data-copied"); }, 1600);
      });
    }
    wire(document.getElementById("qpcopybtn"), document.getElementById("qpcopy"), false);
    wire(document.getElementById("qpinlinebtn"), null, true);
    document.getElementById("qpcopyerr").addEventListener("click", function (e) {
      var on = e.currentTarget.getAttribute("aria-pressed") !== "true";
      e.currentTarget.setAttribute("aria-pressed", String(on)); e.currentTarget.classList.toggle("on", on);
      var box = document.getElementById("qpcopy"); box.classList.toggle("err", on);
      document.getElementById("qpcopybtn").disabled = on || off;
    });
    document.getElementById("qpcopyoff").addEventListener("click", function (e) {
      var on = e.currentTarget.getAttribute("aria-pressed") !== "true";
      e.currentTarget.setAttribute("aria-pressed", String(on)); e.currentTarget.classList.toggle("on", on);
      off = on;
      document.getElementById("qpcopy").style.opacity = on ? ".45" : "";
      document.getElementById("qpcopybtn").disabled = on || document.getElementById("qpcopyerr").getAttribute("aria-pressed") === "true";
    });
  })();

  // ---- Drawer
  (function () {
    var d = demo("Drawer"); if (!d) return;
    desc("Drawer", "Side drawer over a scrim: glass panel sliding in from the leading or trailing edge with a title, a 44pt close control and modal accessibility.");
    d.innerHTML = '<div class="qp-col"><div class="qp-dstage closed" id="qpdstage"><div class="qp-scrim" id="qpdscrim"></div>' +
      '<div class="glass qp-panel" role="dialog" aria-modal="true" aria-label="Menu"><div class="qp-dhead">Menu<button class="qp-dclose" id="qpdclose" aria-label="Close menu">' + IC.x + '</button></div>' +
      '<a class="on" href="#" onclick="return false">Home</a><a href="#" onclick="return false">Library</a><a href="#" onclick="return false">Activity</a><a href="#" onclick="return false">Settings</a></div>' +
      '<button class="qp-reopen" id="qpdopen">Open menu</button></div>' +
      '<div class="qp-row"><button class="qp-btn" id="qpdsidemode">Right side</button></div></div>';
    var st = document.getElementById("qpdstage"), open = document.getElementById("qpdopen");
    function set(v) { st.classList.toggle("closed", !v); if (v) document.getElementById("qpdclose").focus(); else open.focus(); }
    open.addEventListener("click", function () { set(true); });
    document.getElementById("qpdclose").addEventListener("click", function () { set(false); });
    document.getElementById("qpdscrim").addEventListener("click", function () { set(false); });
    st.addEventListener("keydown", function (e) { if (e.key === "Escape") set(false); });
    document.getElementById("qpdsidemode").addEventListener("click", function (e) {
      var right = st.classList.toggle("right");
      e.currentTarget.textContent = right ? "Left side" : "Right side";
    });
  })();

  // ---- EmptyState
  (function () {
    var d = demo("EmptyState"); if (!d) return;
    desc("EmptyState", "Empty list state: an icon that matches the reason (magnifier-slash no results, tray no items, clock no activity, inbox nothing new), one muted line and a 44pt glass button with its own icon carrying pressed, focused, loading and disabled states.");
    var reasons = [
      { icon: '<svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.6" stroke-linecap="round"><circle cx="11" cy="11" r="6.5"/><path d="M16 16l4.5 4.5"/><path d="M4 4l16 16"/></svg>', text: "No results", cta: "Explore", act: IC.compass },
      { icon: IC.tray, text: "No items yet", cta: "Create", act: IC.plus },
      { icon: IC.clock, text: "No activity", cta: "Refresh", act: IC.compass },
      { icon: IC.inbox, text: "You're all caught up", cta: "Refresh", act: IC.compass }
    ];
    d.innerHTML = '<div class="qp-empty" id="qpempty"><span class="ic"></span><p></p><button class="qp-btn qp-empt" id="qpemptcta"></button></div>' +
      '<div class="qp-row"><button class="qp-btn" id="qpemptynext">Next reason</button></div>';
    var i = 0;
    function draw() {
      var r = reasons[i];
      var host = document.getElementById("qpempty");
      host.querySelector(".ic").innerHTML = r.icon;
      host.querySelector("p").textContent = r.text;
      var cta = document.getElementById("qpemptcta");
      cta.innerHTML = r.act + r.cta; cta.disabled = false;
    }
    document.getElementById("qpemptynext").addEventListener("click", function () { i = (i + 1) % reasons.length; draw(); });
    document.getElementById("qpemptcta").addEventListener("click", function (e) {
      var b = e.currentTarget, r = reasons[i];
      b.disabled = true; b.innerHTML = '<i class="qp-spin"></i>' + r.cta;
      setTimeout(function () { b.disabled = false; b.innerHTML = r.act + r.cta; toast(r.cta + " tapped"); }, 800);
    });
    draw();
  })();

  // ---- Footer
  (function () {
    var d = demo("Footer"); if (!d) return;
    desc("Footer", "Footer line centred under the content: a muted legal line, an optional note and an optional link action with a 44pt target, above a hairline.");
    d.innerHTML = '<div class="qp-col"><div class="qp-footer"><p>© 2027 GLÆ</p><small>Prices in USD · Updated just now</small>' +
      '<button id="qpfootlink">Privacy</button></div>' +
      '<div class="qp-footer compact"><p>© 2027 GLÆ</p><button id="qpfootlink2" disabled>Privacy</button></div>' +
      '<div class="qp-row"><button class="qp-btn" id="qpfootoff" aria-pressed="false">Disable link</button></div></div>';
    document.getElementById("qpfootlink").addEventListener("click", function () { toast("Privacy"); });
    document.getElementById("qpfootoff").addEventListener("click", function (e) {
      var on = e.currentTarget.getAttribute("aria-pressed") !== "true";
      e.currentTarget.setAttribute("aria-pressed", String(on)); e.currentTarget.classList.toggle("on", on);
      var b = document.getElementById("qpfootlink"); b.disabled = on;
    });
  })();

  // ---- LineLoader
  (function () {
    var d = demo("LineLoader"); if (!d) return;
    desc("LineLoader", "Immersive lined loading: a row of vertical lines breathing in sequence, paused statically under reduced motion, with a loading label and a done state.");
    d.innerHTML = '<div class="qp-col"><div class="qp-loader" id="qploader" role="status" aria-label="Loading"></div>' +
      '<div class="qp-row"><button class="qp-btn" id="qplpause" aria-pressed="false">Pause</button><button class="qp-btn" id="qpldone" aria-pressed="false">Done</button></div></div>';
    var host = document.getElementById("qploader");
    for (var k = 0; k < 12; k++) { var el = document.createElement("i"); el.style.animationDelay = (k * 70) + "ms"; host.appendChild(el); }
    document.getElementById("qplpause").addEventListener("click", function (e) {
      var on = host.classList.toggle("paused");
      e.currentTarget.setAttribute("aria-pressed", String(on)); e.currentTarget.classList.toggle("on", on);
      host.setAttribute("aria-label", on ? "Paused" : "Loading");
      host.classList.remove("done"); document.getElementById("qpldone").classList.remove("on");
    });
    document.getElementById("qpldone").addEventListener("click", function (e) {
      var on = host.classList.toggle("done");
      host.classList.remove("paused");
      e.currentTarget.setAttribute("aria-pressed", String(on)); e.currentTarget.classList.toggle("on", on);
      host.setAttribute("aria-label", on ? "Done" : "Loading");
    });
  })();

  // ---- Marquee
  (function () {
    var d = demo("Marquee"); if (!d) return;
    desc("Marquee", "Infinite scrolling strip: the content is duplicated and scrolls horizontally on a continuous loop, paused by a 44pt tap or when reduced motion is on.");
    var items = ["Version 2.4 <b>Shipped</b>", "New components <b>12</b>", "Docs <b>Updated</b>", "Build time <b>&#8595; 18%</b>", "Dark mode <b>Refined</b>", "Community <b>+240</b>"]
      .map(function (s) { return "<span>" + s + "</span>"; }).join("");
    d.innerHTML = '<div class="qp-col"><div class="glass qp-marquee" id="qpmq" role="button" tabindex="0" aria-pressed="false" aria-label="Scrolling content, running">' +
      '<div class="track">' + items + items + items + items + '</div></div>' +
      '<div class="qp-row"><span class="qp-cap" id="qpmqcap">Running · tap to pause</span><button class="qp-btn" id="qpmqslow" aria-pressed="false">Slow</button></div></div>';
    var box = document.getElementById("qpmq"), cap = document.getElementById("qpmqcap");
    function toggle() {
      var p = box.classList.toggle("paused");
      box.setAttribute("aria-pressed", String(p)); box.setAttribute("aria-label", "Scrolling content, " + (p ? "paused" : "running"));
      cap.textContent = (p ? "Paused" : "Running") + " · tap to " + (p ? "resume" : "pause");
    }
    box.addEventListener("click", toggle);
    box.addEventListener("keydown", function (e) { if (e.key === " " || e.key === "Enter") { e.preventDefault(); toggle(); } });
    document.getElementById("qpmqslow").addEventListener("click", function (e) {
      var s = box.classList.toggle("slow");
      e.currentTarget.setAttribute("aria-pressed", String(s)); e.currentTarget.classList.toggle("on", s);
    });
  })();

  // ---- PageHeader
  (function () {
    var d = demo("PageHeader"); if (!d) return;
    desc("PageHeader", "Page header: an uppercase eyebrow, a large title, an optional one-paragraph lead and optional back and trailing actions with 44pt targets, plus a loading placeholder.");
    d.innerHTML = '<div class="qp-header" id="qphdr"><div class="qp-hrow"><button class="qp-back" id="qpback">‹ Back</button><button class="qp-act" id="qpact">Edit</button></div>' +
      '<span class="eyebrow">Overview</span><h1>Good evening</h1><p>Your work, activity and updates in one place.</p></div>' +
      '<div class="qp-row"><button class="qp-btn" id="qphload" aria-pressed="false">Loading</button><button class="qp-btn" id="qphoff" aria-pressed="false">Disable</button></div>';
    var hdr = document.getElementById("qphdr"), loading = false, disabled = false, saved = hdr.innerHTML;
    function draw() {
      if (loading) {
        hdr.innerHTML = '<div class="qp-hrow"><button class="qp-back" disabled>‹ Back</button><button class="qp-act" disabled>Edit</button></div>' +
          '<div class="qp-col" aria-label="Loading"><div class="qp-sk-line" style="width:72px"></div><div class="qp-sk-line" style="width:190px;height:24px"></div><div class="qp-sk-line" style="width:240px;height:12px"></div></div>';
      } else {
        hdr.innerHTML = saved;
        document.getElementById("qpback").addEventListener("click", function () { toast("Back"); });
        document.getElementById("qpact").addEventListener("click", function () { toast("Edit"); });
        if (disabled) Array.prototype.forEach.call(hdr.querySelectorAll("button"), function (b) { b.disabled = true; });
      }
      hdr.style.opacity = disabled ? ".45" : "";
    }
    document.getElementById("qphload").addEventListener("click", function (e) {
      loading = !loading; e.currentTarget.classList.toggle("on", loading); e.currentTarget.setAttribute("aria-pressed", String(loading)); draw();
    });
    document.getElementById("qphoff").addEventListener("click", function (e) {
      disabled = !disabled; e.currentTarget.classList.toggle("on", disabled); e.currentTarget.setAttribute("aria-pressed", String(disabled)); draw();
    });
    draw();
  })();

  // ---- Popover
  (function () {
    var d = demo("Popover"); if (!d) return;
    desc("Popover", "Small Liquid Glass bubble with an arrow, one line of text and an optional 44pt action; opens and closes with the shared motion tokens.");
    d.innerHTML = '<div class="qp-popwrap"><button class="qp-btn" id="qppoptoggle" aria-expanded="true" aria-controls="qppop">Price alerts</button>' +
      '<div class="qp-pop" id="qppop"><svg class="parrow" viewBox="0 0 14 7" aria-hidden="true"><path d="M0 7L7 0l7 7z" fill="var(--vl-theme-glass-fill-top)"/></svg>' +
      '<div class="glass qp-popbody"><b>Price alerts are on</b><small>We\'ll tell you when this item moves.</small>' +
      '<button id="qppopact">Turn off</button></div></div></div>';
    var pop = document.getElementById("qppop"), tog = document.getElementById("qppoptoggle");
    function show(v) { pop.hidden = !v; tog.setAttribute("aria-expanded", String(v)); }
    tog.addEventListener("click", function () { show(pop.hidden); });
    document.getElementById("qppopact").addEventListener("click", function () {
      pop.querySelector("b").textContent = "Price alerts are off";
      pop.querySelector("small").textContent = "You won't get notified about this item.";
      document.getElementById("qppopact").hidden = true;
      toast("Alerts turned off");
    });
  })();

  // ---- QRPanel
  (function () {
    var d = demo("QRPanel"); if (!d) return;
    desc("QRPanel", "Receive panel: a QR block in a rounded light square, the short address in monospace below and two 44pt glass buttons with share and copy icons; copy confirms in place and a missing address shows an error state.");
    var addr = "GLÆ-7F4A-1C2E-9B08-D3F5";
    d.innerHTML = '<div class="qp-col"><div class="glass qp-qrpanel" id="qpqrpanel">' +
      '<div class="qr" id="qpqr" aria-label="QR code for ' + addr + '"></div><code id="qpqrshort">GLÆ-7F4A…D3F5</code>' +
      '<div class="qacts"><button id="qpqrshare">' + IC.share + 'Share</button><button id="qpqrcopy">' + IC.copy + '<span>Copy</span></button></div></div>' +
      '<div class="qp-row"><button class="qp-btn" id="qpqrerr" aria-pressed="false">Empty</button><button class="qp-btn" id="qpqrload" aria-pressed="false">Loading</button></div></div>';
    var panel = document.getElementById("qpqrpanel"), qrEl = document.getElementById("qpqr"), sh = document.getElementById("qpqrshort"), cp = document.getElementById("qpqrcopy"), shr = document.getElementById("qpqrshare");
    qrEl.innerHTML = qr(addr);
    cp.addEventListener("click", function () {
      copy(addr); cp.innerHTML = IC.check + "<span>Copied</span>";
      setTimeout(function () { cp.innerHTML = IC.copy + "<span>Copy</span>"; }, 1600);
    });
    shr.addEventListener("click", function () { toast("Share opened"); });
    function state(kind) {
      if (kind === "err") {
        panel.classList.add("err"); qrEl.innerHTML = IC.warn; qrEl.style.color = "var(--paper)";
        qrEl.setAttribute("aria-label", "No address to show"); sh.textContent = "No address to show"; sh.style.color = "var(--vl-theme-danger)";
        cp.disabled = true; shr.disabled = true;
      } else if (kind === "loading") {
        panel.classList.remove("err"); qrEl.innerHTML = '<i class="qp-spin"></i>'; qrEl.style.color = "var(--paper)";
        qrEl.setAttribute("aria-label", "Loading QR code"); sh.textContent = "Loading…"; sh.style.color = "";
        cp.disabled = true; shr.disabled = true;
      } else {
        panel.classList.remove("err"); qrEl.innerHTML = qr(addr); qrEl.style.color = "";
        qrEl.setAttribute("aria-label", "QR code for " + addr); sh.textContent = "GLÆ-7F4A…D3F5"; sh.style.color = "";
        cp.disabled = false; shr.disabled = false;
      }
    }
    document.getElementById("qpqrerr").addEventListener("click", function (e) {
      var on = e.currentTarget.getAttribute("aria-pressed") !== "true";
      e.currentTarget.setAttribute("aria-pressed", String(on)); e.currentTarget.classList.toggle("on", on);
      var l = document.getElementById("qpqrload");
      if (on) { l.setAttribute("aria-pressed", "false"); l.classList.remove("on"); state("err"); }
      else state("default");
    });
    document.getElementById("qpqrload").addEventListener("click", function (e) {
      var on = e.currentTarget.getAttribute("aria-pressed") !== "true";
      e.currentTarget.setAttribute("aria-pressed", String(on)); e.currentTarget.classList.toggle("on", on);
      var er = document.getElementById("qpqrerr");
      if (on) { er.setAttribute("aria-pressed", "false"); er.classList.remove("on"); state("loading"); }
      else state("default");
    });
  })();

  // ---- ScrollShade
  (function () {
    var d = demo("ScrollShade"); if (!d) return;
    desc("ScrollShade", "Soft black gradient fade on the top and/or bottom edge of a scroll area to signal more content; hidden when there is nothing to scroll.");
    var rows = "";
    [["Studio Plan", "↑ 12%", "$142"], ["Draft 01", "↓ 4%", "$86"], ["Notes", "↑ 3%", "$54"], ["Field Study", "↑ 1%", "$38"], ["Archive", "0.0%", "$21"], ["Index", "↑ 2%", "$17"]].forEach(function (r) {
      rows += '<div class="glass row"><span class="sq"></span><span class="meta"><b>' + r[0] + '</b><small class="num">' + r[1] + '</small></span><span class="val num">' + r[2] + '</span></div>';
    });
    d.innerHTML = '<div class="qp-shadebox"><div class="qp-shadepane" id="qpshade" tabindex="0" aria-label="Scrollable list">' + rows + '</div>' +
      '<div class="qp-fade top" id="qpshadetop" aria-hidden="true"></div><div class="qp-fade bottom" id="qpshadefoot" aria-hidden="true"></div></div>';
    var box = document.getElementById("qpshade"), top = document.getElementById("qpshadetop"), bot = document.getElementById("qpshadefoot");
    function update() {
      var max = box.scrollHeight - box.clientHeight;
      top.classList.toggle("on", box.scrollTop > 2);
      bot.classList.toggle("on", box.scrollTop < max - 2);
    }
    box.addEventListener("scroll", update); update();
  })();

  // ---- SectionHeader
  (function () {
    var d = demo("SectionHeader"); if (!d) return;
    desc("SectionHeader", "Uppercase caption above a group of rows, with an optional trailing 44pt action and a hairline under it, carrying header semantics.");
    d.innerHTML = '<div class="qp-sechead" role="heading" aria-level="2"><span>RECENT</span><button id="qpshact">See all</button></div>' +
      '<div class="qp-row"><button class="qp-btn" id="qpshoff" aria-pressed="false">Disable action</button><button class="qp-btn" id="qpshno" aria-pressed="false">No action</button></div>';
    document.getElementById("qpshact").addEventListener("click", function () { toast("Showing all"); });
    document.getElementById("qpshoff").addEventListener("click", function (e) {
      var on = e.currentTarget.getAttribute("aria-pressed") !== "true";
      e.currentTarget.setAttribute("aria-pressed", String(on)); e.currentTarget.classList.toggle("on", on);
      document.getElementById("qpshact").disabled = on;
    });
    document.getElementById("qpshno").addEventListener("click", function (e) {
      var on = e.currentTarget.getAttribute("aria-pressed") !== "true";
      e.currentTarget.setAttribute("aria-pressed", String(on)); e.currentTarget.classList.toggle("on", on);
      document.getElementById("qpshact").hidden = on;
    });
  })();

  // ---- Sheet
  (function () {
    var d = demo("Sheet"); if (!d) return;
    desc("Sheet", "Liquid Glass bottom sheet over a scrim, with a grabber, a title row, a 44pt close control and modal accessibility.");
    d.innerHTML = '<div class="qp-sstage closed" id="qpsstage"><div class="qp-scrim" id="qpscrim"></div>' +
      '<div class="glass qp-sheet" role="dialog" aria-modal="true" aria-label="Share this item"><i class="grab" aria-hidden="true"></i>' +
      '<div class="qp-dhead">Share this item<button class="qp-dclose" id="qpsclose" aria-label="Close sheet">' + IC.x + '</button></div>' +
      '<p style="margin:4px 0 0;font-size:11.5px;color:var(--mute)">Anyone with the link can view it.</p></div>' +
      '<button class="qp-reopen" id="qpsopen">Open sheet</button></div>';
    var st = document.getElementById("qpsstage"), op = document.getElementById("qpsopen");
    function set(v) { st.classList.toggle("closed", !v); if (v) document.getElementById("qpsclose").focus(); else op.focus(); }
    op.addEventListener("click", function () { set(true); });
    document.getElementById("qpsclose").addEventListener("click", function () { set(false); });
    document.getElementById("qpscrim").addEventListener("click", function () { set(false); });
    st.addEventListener("keydown", function (e) { if (e.key === "Escape") set(false); });
  })();

  // ---- Skeleton
  (function () {
    var d = demo("Skeleton"); if (!d) return;
    desc("Skeleton", "Loading placeholder rows: outlined glass cards holding a square block and two bars of uneven length, gently pulsing; pauses under reduced motion and exposes a loading label.");
    d.innerHTML = '<div class="qp-col" id="qpskel" role="status" aria-label="Loading">' +
      '<div class="skeleton"><div class="skrow"><span class="block"></span><span class="bars"><span style="width:110px"></span><span style="width:64px"></span></span></div>' +
      '<div class="skrow"><span class="block"></span><span class="bars"><span style="width:92px"></span><span style="width:52px"></span></span></div></div>' +
      '<div class="qp-skelcard"><div class="qp-block"></div><div class="qp-sk" style="width:70%"></div><div class="qp-sk" style="width:45%"></div></div></div>' +
      '<div class="qp-row"><button class="qp-btn" id="qpskelpause" aria-pressed="false">Pause</button></div>';
    document.getElementById("qpskelpause").addEventListener("click", function (e) {
      var host = document.getElementById("qpskel");
      var on = host.classList.toggle("qp-paused");
      host.setAttribute("aria-label", on ? "Paused" : "Loading");
      e.currentTarget.setAttribute("aria-pressed", String(on)); e.currentTarget.classList.toggle("on", on);
    });
  })();

  // ---- StatTile
  (function () {
    var d = demo("StatTile"); if (!d) return;
    desc("StatTile", "Stat tile: a small label over a tabular value on the glass surface, with an optional trend line, loading placeholder and interactive pressed, focused and disabled states.");
    d.innerHTML = '<div class="qp-col"><div class="stats">' +
      '<button class="qp-stat" id="qpstat1"><small>Total value</small><b>$1,284.30</b><span class="delta">↗ 2.4%</span></button>' +
      '<div class="qp-stat accent"><small>Items</small><b>24</b><span class="delta">↗ 3</span></div>' +
      '<div class="qp-stat" aria-label="Loading"><small>Activity</small><span class="qp-bar"></span></div>' +
      '<button class="qp-stat" disabled><small>Disabled</small><b>$0.00</b></button></div>' +
      '<div class="qp-row"><button class="qp-btn" id="qpstatacc" aria-pressed="false">Accent</button><button class="qp-btn" id="qpstatdown" aria-pressed="false">Down trend</button></div></div>';
    var s1 = document.getElementById("qpstat1");
    s1.addEventListener("click", function () {
      var on = s1.classList.toggle("accent");
      s1.setAttribute("aria-pressed", String(on));
      toast("Stat tapped");
    });
    document.getElementById("qpstatacc").addEventListener("click", function (e) {
      var on = s1.classList.toggle("accent");
      e.currentTarget.setAttribute("aria-pressed", String(on)); e.currentTarget.classList.toggle("on", on);
    });
    document.getElementById("qpstatdown").addEventListener("click", function (e) {
      var on = e.currentTarget.getAttribute("aria-pressed") !== "true";
      e.currentTarget.setAttribute("aria-pressed", String(on)); e.currentTarget.classList.toggle("on", on);
      var dEl = s1.querySelector(".delta");
      dEl.textContent = on ? "↘ 1.8%" : "↗ 2.4%"; dEl.classList.toggle("down", on);
    });
  })();

  // ---- StepList
  (function () {
    var d = demo("StepList"); if (!d) return;
    desc("StepList", "Numbered steps: a circled index beside a title and a short body, one per row, with active, done and disabled states and 44pt rows.");
    var steps = [["Create an account", "Sign up with an email address."], ["Verify your email", "Tap the link we send you."], ["Set a display name", "Choose how you appear in the app."], ["Finish setup", "You're ready to go."]];
    var active = 1, done = [true, false, false, false], plain = false, disabled = false;
    d.innerHTML = '<div class="glass card" style="display:flex;flex-direction:column;align-items:stretch"><div class="qp-steps" id="qpsteps"></div></div>' +
      '<div class="qp-row"><button class="qp-btn" id="qpstepplain" aria-pressed="false">Plain</button><button class="qp-btn" id="qpstepoff" aria-pressed="false">Disable</button></div>';
    function draw() {
      var host = document.getElementById("qpsteps");
      host.className = "qp-steps" + (plain ? " plain" : "");
      host.innerHTML = steps.map(function (s, i) {
        var state = done[i] ? "done" : (i === active ? "active" : "default");
        var n = done[i] ? IC.check : (i + 1);
        return '<button class="qp-step" data-i="' + i + '" data-state="' + state + '" aria-label="Step ' + (i + 1) + ' of ' + steps.length + ', ' + s[0] + '" aria-current="' + (i === active ? "step" : "false") + '"' + (disabled ? " disabled" : "") + '>' +
          '<span class="n">' + n + '</span><span><b>' + s[0] + '</b><small>' + s[1] + '</small></span></button>';
      }).join("");
      Array.prototype.forEach.call(host.querySelectorAll(".qp-step"), function (b) {
        b.addEventListener("click", function () {
          var i = Number(b.dataset.i);
          done[i] = true; active = Math.min(i + 1, steps.length - 1);
          if (i === steps.length - 1) active = null;
          draw();
        });
      });
    }
    document.getElementById("qpstepplain").addEventListener("click", function (e) { plain = !plain; e.currentTarget.classList.toggle("on", plain); e.currentTarget.setAttribute("aria-pressed", String(plain)); draw(); });
    document.getElementById("qpstepoff").addEventListener("click", function (e) { disabled = !disabled; e.currentTarget.classList.toggle("on", disabled); e.currentTarget.setAttribute("aria-pressed", String(disabled)); draw(); });
    draw();
  })();

  // ---- Toast
  (function () {
    var d = demo("Toast"); if (!d) return;
    desc("Toast", "Small floating glass capsule confirming an action, a leading icon plus one short line: check-in-circle for copied, x-in-circle for failure, arrow-up for sent; optional 44pt action and dismiss controls.");
    d.innerHTML = '<div class="qp-col"><div class="qp-toaststage"><div class="qp-toast" id="qptoast" role="status" hidden></div></div>' +
      '<div class="qp-row"><button class="qp-btn" id="qptoastok">Copied</button><button class="qp-btn" id="qptoasterr">Failed</button><button class="qp-btn" id="qptoastsent">Sent</button></div></div>';
    var t = document.getElementById("qptoast"), timer;
    function show(kind, text) {
      clearTimeout(timer);
      t.className = "qp-toast" + (kind === "error" ? " err" : "");
      var ic = kind === "error" ? '<svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round"><circle cx="12" cy="12" r="9"/><path d="M9 9l6 6M15 9l-6 6"/></svg>' :
        kind === "sent" ? IC.up :
        '<svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><circle cx="12" cy="12" r="9"/><path d="M8 12.5l2.8 2.8L16 9.5"/></svg>';
      t.innerHTML = ic + "<span>" + text + "</span>" + (kind === "error" ? '<button id="qptoastretry">Retry</button>' : "") + '<button class="qx" id="qptoastx" aria-label="Dismiss">' + IC.x + '</button>';
      t.hidden = false;
      document.getElementById("qptoastx").addEventListener("click", function () { t.hidden = true; });
      var r = document.getElementById("qptoastretry");
      if (r) r.addEventListener("click", function () { show("success", "Copied"); });
      timer = setTimeout(function () { t.hidden = true; }, 2600);
    }
    document.getElementById("qptoastok").addEventListener("click", function () { show("success", "Copied"); });
    document.getElementById("qptoasterr").addEventListener("click", function () { show("error", "Failed"); });
    document.getElementById("qptoastsent").addEventListener("click", function () { show("sent", "Sent"); });
  })();

  // ---- TokenIcon
  (function () {
    var d = demo("TokenIcon"); if (!d) return;
    desc("TokenIcon", "Round icon with an initial and an optional badge at the bottom corner; supports compact and large sizes with pressed, focused, selected and disabled states.");
    d.innerHTML = '<div class="qp-col"><div class="qp-tokens" id="qptokens"></div>' +
      '<div class="qp-row"><button class="qp-btn" id="qptokoff" aria-pressed="false">Disable</button></div></div>';
    var sel = [false, false, false, false], disabled = false;
    var spec = [["G", null, ""], ["L", "B", ""], ["A", null, "compact"], ["M", "Æ", "large"]];
    function draw() {
      var host = document.getElementById("qptokens");
      host.innerHTML = spec.map(function (s, i) {
        return '<button class="qp-token ' + s[2] + '" data-i="' + i + '" aria-pressed="' + sel[i] + '" aria-label="' + s[0] + (s[1] ? ", badge " + s[1] : "") + (sel[i] ? ", selected" : "") + '"' + (disabled ? " disabled" : "") + '>' +
          '<span class="main">' + s[0] + '</span>' + (s[1] ? '<span class="badge">' + s[1] + '</span>' : "") + '</button>';
      }).join("");
      Array.prototype.forEach.call(host.querySelectorAll(".qp-token"), function (b) {
        b.addEventListener("click", function () { var i = Number(b.dataset.i); sel[i] = !sel[i]; draw(); });
      });
    }
    document.getElementById("qptokoff").addEventListener("click", function (e) { disabled = !disabled; e.currentTarget.classList.toggle("on", disabled); e.currentTarget.setAttribute("aria-pressed", String(disabled)); draw(); });
    draw();
  })();

  // ---- TypingDots
  (function () {
    var d = demo("TypingDots"); if (!d) return;
    desc("TypingDots", "Three dots that fade in sequence while the assistant is replying, static under reduced motion and announced as typing.");
    d.innerHTML = '<div class="typing qp-typing" id="qptyping" role="status" aria-label="Typing"><i></i><i></i><i></i></div>' +
      '<div class="qp-row"><button class="qp-btn" id="qptypause" aria-pressed="false">Pause</button></div>';
    document.getElementById("qptypause").addEventListener("click", function (e) {
      var on = document.getElementById("qptyping").classList.toggle("paused");
      document.getElementById("qptyping").setAttribute("aria-label", on ? "Typing paused" : "Typing");
      e.currentTarget.classList.toggle("on", on); e.currentTarget.setAttribute("aria-pressed", String(on));
    });
  })();

  // ---- VerifiedMark
  (function () {
    var d = demo("VerifiedMark"); if (!d) return;
    desc("VerifiedMark", "Seal with a check marking a verified account or asset, in solid and outline variants with muted, pressed and disabled states.");
    d.innerHTML = '<div class="qp-seals"><button class="qp-sealbtn" id="qpseal1" aria-label="Verified"><span class="qp-seal">' + IC.seal + '</span></button>' +
      '<span class="qp-seal" role="img" aria-label="Verified">' + IC.sealOutline + '</span>' +
      '<span class="qp-seal muted" role="img" aria-label="Verified, muted">' + IC.seal + '</span>' +
      '<span class="qp-seal off" role="img" aria-label="Verified, disabled">' + IC.seal + '</span></div>' +
      '<div class="qp-row"><button class="qp-btn" id="qpsealoff" aria-pressed="false">Disable</button></div>';
    document.getElementById("qpseal1").addEventListener("click", function () { toast("Verified"); });
    document.getElementById("qpsealoff").addEventListener("click", function (e) {
      var on = e.currentTarget.getAttribute("aria-pressed") !== "true";
      e.currentTarget.setAttribute("aria-pressed", String(on)); e.currentTarget.classList.toggle("on", on);
      document.getElementById("qpseal1").disabled = on;
    });
  })();

  // ---- Wordmark
  (function () {
    var d = demo("Wordmark"); if (!d) return;
    desc("Wordmark", "Product wordmark: an optional glyph beside the name in the heading face, with compact sizing and interactive pressed, focused and disabled states.");
    d.innerHTML = '<div class="qp-marks"><button class="qp-mark qp-markbutton" id="qpmk1">GLÆ' + IC.glyph + '</button>' +
      '<span class="qp-mark">GLÆ</span>' +
      '<button class="qp-mark qp-markbutton compact" id="qpmk2">GLÆ' + IC.glyph + '</button></div>' +
      '<div class="qp-row"><button class="qp-btn" id="qpmkoff" aria-pressed="false">Disable</button></div>';
    document.getElementById("qpmk1").addEventListener("click", function () { toast("GLÆ"); });
    document.getElementById("qpmk2").addEventListener("click", function () { toast("GLÆ"); });
    document.getElementById("qpmkoff").addEventListener("click", function (e) {
      var on = e.currentTarget.getAttribute("aria-pressed") !== "true";
      e.currentTarget.setAttribute("aria-pressed", String(on)); e.currentTarget.classList.toggle("on", on);
      document.getElementById("qpmk1").disabled = on; document.getElementById("qpmk2").disabled = on;
    });
  })();
})();
