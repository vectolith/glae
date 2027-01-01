/* GLÆ showcase: renders every card from assets/showcase-data.js, wires the page
   features and every interactive sample. No other page scripts are needed. */
(function () {
  "use strict";
  var DATA = window.GL_SHOWCASE;
  if (!DATA) return;

  var ICONS = DATA.icons || {};
  function I(name, cls) {
    var svg = ICONS[name] || "";
    if (!svg) return "";
    return cls ? svg.replace('class="gl-ico"', 'class="gl-ico ' + cls + '"') : svg;
  }
  var SEAL_PATH = "M23 12l-2.44-2.79.34-3.69-3.61-.82-1.89-3.2L12 2.96 8.6 1.5 6.71 4.69 3.1 5.5l.34 3.7L1 12l2.44 2.79-.34 3.7 3.61.82L8.6 22.5l3.4-1.47 3.4 1.46 1.89-3.19 3.61-.82-.34-3.69L23 12zm-12.91 4.72l-3.8-3.81 1.48-1.48 2.32 2.33 5.85-5.87 1.48 1.48-7.33 7.35z";
  var IC = {
    check: I("check"), copy: I("copy"), warn: I("warning"), ok: I("checkCircle"), x: I("close"),
    share: I("share"), up: I("upload"),
    seal: '<svg viewBox="0 0 24 24" fill="currentColor" aria-hidden="true"><path d="' + SEAL_PATH + '"/></svg>',
    sealOutline: '<svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8" stroke-linejoin="round" aria-hidden="true"><path d="' + SEAL_PATH + '"/></svg>',
    glyph: '<svg viewBox="0 0 24 24" fill="currentColor" aria-hidden="true"><path d="' + SEAL_PATH + '"/></svg>',
    tray: I("inbox"), clock: I("clock"), inbox: I("inbox"), plus: I("add"), compass: I("explore")
  };

  function esc(s) {
    return String(s).replace(/&/g, "&amp;").replace(/</g, "&lt;").replace(/>/g, "&gt;").replace(/"/g, "&quot;");
  }
  function copyText(text) {
    if (navigator.clipboard && navigator.clipboard.writeText) {
      return navigator.clipboard.writeText(text).catch(function () {});
    }
    try {
      var ta = document.createElement("textarea");
      ta.value = text;
      ta.setAttribute("readonly", "");
      ta.style.position = "fixed";
      ta.style.opacity = "0";
      document.body.appendChild(ta);
      ta.select();
      document.execCommand("copy");
      ta.remove();
    } catch (e) {}
    return Promise.resolve();
  }
  var toastTimer;
  function toast(msg) {
    var t = document.getElementById("gtoast");
    if (!t) {
      t = document.createElement("div");
      t.id = "gtoast";
      t.className = "gtoast";
      t.setAttribute("role", "status");
      t.setAttribute("aria-live", "polite");
      document.body.appendChild(t);
    }
    t.textContent = msg;
    t.hidden = false;
    clearTimeout(toastTimer);
    toastTimer = setTimeout(function () { t.hidden = true; }, 1800);
  }
  function fmtTime(s) {
    s = Math.max(0, Math.floor(s));
    return Math.floor(s / 60) + ":" + ("0" + (s % 60)).slice(-2);
  }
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
      else {
        var x = (seed ^ Math.imul(r + 1, 73856093) ^ Math.imul(c + 1, 19349663)) >>> 0;
        x ^= x >>> 13; x = Math.imul(x, 1274126177) >>> 0; x ^= x >>> 16;
        on = (x & 1) === 1;
      }
      if (on) rects += '<rect x="' + c + '" y="' + r + '" width="1.05" height="1.05" fill="var(--paper)"/>';
    }
    return '<svg viewBox="0 0 ' + n + ' ' + n + '" shape-rendering="crispEdges" aria-hidden="true">' + rects + "</svg>";
  }

  var main = document.getElementById("main");
  var cards = Object.create(null);
  var groups = [];

  function buildCard(comp, group) {
    var article = document.createElement("article");
    article.className = "comp";
    article.id = comp.id;
    article.dataset.name = comp.name;
    article.dataset.group = group.id;

    var tokens = (comp.tokens || []).map(function (t) { return '<span class="mchip">' + esc(t) + "</span>"; }).join("");
    var states = (comp.states || []).map(function (s) { return '<span class="mchip state">' + esc(s) + "</span>"; }).join("");
    article.innerHTML =
      '<div class="chead"><h3>' + esc(comp.name) + "</h3>" +
      '<button type="button" class="anchor" aria-label="Copy link to ' + esc(comp.name) + '" title="Copy link to ' + esc(comp.name) + '">#</button>' +
      '<a class="speclink" href="' + esc(comp.specUrl) + '" target="_blank" rel="noopener">Spec</a></div>' +
      '<p class="desc">' + esc(comp.description) + "</p>" +
      '<div class="meta-chips" aria-label="Design tokens and states">' +
      (tokens ? '<span class="mlabel">Tokens</span>' + tokens : "") +
      (states ? '<span class="mlabel">States</span>' + states : "") +
      "</div>" +
      '<div class="demo"></div>' +
      '<details class="usage"><summary>SwiftUI &amp; Compose usage</summary>' +
      '<div class="usage-grid">' +
      '<div class="usage-col" data-lang="swift"><div class="usage-head"><span>SwiftUI</span><button type="button" class="copybtn" aria-label="Copy SwiftUI usage for ' + esc(comp.name) + '">Copy</button></div><pre><code></code></pre></div>' +
      '<div class="usage-col" data-lang="kotlin"><div class="usage-head"><span>Compose</span><button type="button" class="copybtn" aria-label="Copy Compose usage for ' + esc(comp.name) + '">Copy</button></div><pre><code></code></pre></div>' +
      "</div></details>";

    article.querySelector(".demo").innerHTML = comp.sample;
    article.querySelectorAll(".usage-col").forEach(function (col) {
      var code = col.getAttribute("data-lang") === "swift" ? comp.swift : comp.kotlin;
      col.querySelector("code").textContent = code;
      var btn = col.querySelector(".copybtn");
      btn.addEventListener("click", function () {
        copyText(code).then(function () {
          btn.textContent = "Copied";
          btn.classList.add("done");
          clearTimeout(btn._t);
          btn._t = setTimeout(function () { btn.textContent = "Copy"; btn.classList.remove("done"); }, 1500);
        });
      });
    });

    var anchor = article.querySelector(".anchor");
    anchor.addEventListener("click", function () {
      var url = location.href.split("#")[0] + "#" + comp.id;
      try { history.replaceState(null, "", "#" + comp.id); } catch (e) {}
      copyText(url);
      anchor.textContent = "Copied";
      clearTimeout(anchor._t);
      anchor._t = setTimeout(function () { anchor.textContent = "#"; }, 1400);
      article.classList.add("flash");
      setTimeout(function () { article.classList.remove("flash"); }, 1400);
      toast("Link copied");
    });

    article.dataset.search = [
      comp.name, comp.description, group.name, comp.spec,
      (comp.tokens || []).join(" "), (comp.states || []).join(" "), (comp.variants || []).join(" ")
    ].join(" ").toLowerCase();

    cards[comp.name] = article;
    return article;
  }

  function render() {
    var countBadge = document.getElementById("badge-count");
    if (countBadge) countBadge.textContent = DATA.componentCount + " components";
    var footCount = document.getElementById("foot-count");
    if (footCount) footCount.textContent = DATA.componentCount + " components";
    var ver = document.getElementById("version");
    if (ver) ver.textContent = DATA.version;

    DATA.groups.forEach(function (group) {
      var section = document.createElement("section");
      section.className = "group";
      section.id = group.id;
      section.dataset.group = group.id;
      var h2 = document.createElement("h2");
      h2.innerHTML = esc(group.name) + " <em>" + group.components.length + "</em>";
      section.appendChild(h2);
      var grid = document.createElement("div");
      grid.className = "grid";
      group.components.forEach(function (comp) {
        grid.appendChild(buildCard(comp, group));
      });
      section.appendChild(grid);
      main.appendChild(section);
      groups.push({ id: group.id, name: group.name, el: section });
    });

    var index = document.getElementById("glindex");
    var allBtn = document.createElement("button");
    allBtn.type = "button";
    allBtn.textContent = "All";
    allBtn.dataset.target = "";
    allBtn.setAttribute("aria-pressed", "true");
    index.appendChild(allBtn);
    groups.forEach(function (g) {
      var b = document.createElement("button");
      b.type = "button";
      b.textContent = g.name;
      b.dataset.target = g.id;
      b.setAttribute("aria-pressed", "false");
      index.appendChild(b);
    });
  }

  var activeGroup = null;
  var indexEl, countEl, finder;

  function syncChips() {
    indexEl.querySelectorAll("button").forEach(function (b) {
      var on = (!b.dataset.target && activeGroup === null) || (b.dataset.target && b.dataset.target === activeGroup);
      b.classList.toggle("on", on);
      b.setAttribute("aria-pressed", on ? "true" : "false");
    });
  }

  function applyFilter() {
    var term = finder ? finder.value.trim().toLowerCase() : "";
    var shown = 0;
    groups.forEach(function (g) {
      var visible = 0;
      var inGroup = !activeGroup || activeGroup === g.id;
      g.el.querySelectorAll("article.comp").forEach(function (card) {
        var match = !term || card.dataset.search.indexOf(term) !== -1;
        var ok = match && inGroup;
        card.classList.toggle("hide", !ok);
        if (ok) visible += 1;
      });
      g.el.classList.toggle("hide", visible === 0);
      shown += visible;
    });
    var total = DATA.componentCount;
    countEl.textContent = shown === total ? total + " components" : shown + " of " + total + " components";
  }

  function wirePageFeatures() {
    indexEl = document.getElementById("glindex");
    countEl = document.getElementById("glcount");
    finder = document.getElementById("finder");

    indexEl.addEventListener("click", function (ev) {
      var btn = ev.target.closest("button");
      if (!btn) return;
      var t = btn.dataset.target;
      if (!t) activeGroup = null;
      else activeGroup = (activeGroup === t ? null : t);
      syncChips();
      applyFilter();
      if (activeGroup) {
        var g = groups.filter(function (x) { return x.id === activeGroup; })[0];
        if (g && g.el.scrollIntoView) g.el.scrollIntoView({ block: "start" });
      }
    });
    if (finder) {
      finder.addEventListener("input", applyFilter);
      finder.setAttribute("aria-controls", "main");
    }
    document.addEventListener("keydown", function (ev) {
      var tag = (ev.target && ev.target.tagName) || "";
      var typing = tag === "INPUT" || tag === "TEXTAREA" || tag === "SELECT" || (ev.target && ev.target.isContentEditable);
      if (ev.key === "/" && !typing && finder) {
        ev.preventDefault();
        finder.focus();
        finder.select();
      } else if (ev.key === "Escape" && document.activeElement === finder) {
        finder.value = "";
        applyFilter();
        finder.blur();
      }
    });

    // Theme switcher: Black & white default, Ocean and Sunset examples.
    var root = document.documentElement;
    var themeBtns = Array.prototype.slice.call(document.querySelectorAll(".themeswitch button"));
    function applyTheme(name) {
      var known = themeBtns.some(function (b) { return b.dataset.theme === name; });
      if (!known) name = "bw";
      if (name === "bw") root.removeAttribute("data-theme");
      else root.setAttribute("data-theme", name);
      themeBtns.forEach(function (b) {
        var on = b.dataset.theme === name;
        b.classList.toggle("on", on);
        b.setAttribute("aria-pressed", on ? "true" : "false");
      });
    }
    themeBtns.forEach(function (b) {
      b.addEventListener("click", function () {
        applyTheme(b.dataset.theme);
        try { localStorage.setItem("glae-theme", b.dataset.theme); } catch (e) {}
      });
    });
    var saved = "bw";
    try { saved = localStorage.getItem("glae-theme") || "bw"; } catch (e) {}
    applyTheme(saved);

    // Scroll spy on the sticky index when no group filter is active.
    if ("IntersectionObserver" in window) {
      var chips = Array.prototype.slice.call(indexEl.querySelectorAll("button[data-target]")).filter(function (b) { return b.dataset.target; });
      var io = new IntersectionObserver(function (entries) {
        if (activeGroup) return;
        entries.forEach(function (en) {
          if (!en.isIntersecting) return;
          chips.forEach(function (c) { c.classList.toggle("here", c.dataset.target === en.target.id); });
        });
      }, { rootMargin: "-70px 0px -70% 0px", threshold: 0 });
      groups.forEach(function (g) { io.observe(g.el); });
    }

    function openHash() {
      var raw = location.hash ? location.hash.slice(1) : "";
      if (!raw) return;
      var id;
      try { id = decodeURIComponent(raw); } catch (e) { id = raw; }
      var target = document.getElementById(id);
      if (!target || !target.classList.contains("comp")) return;
      if (activeGroup) {
        activeGroup = null;
        syncChips();
      }
      if (finder && finder.value) finder.value = "";
      applyFilter();
      var details = target.querySelector("details.usage");
      if (details) details.open = true;
      target.classList.add("flash");
      setTimeout(function () { target.classList.remove("flash"); }, 1800);
      if (target.scrollIntoView) target.scrollIntoView({ block: "start" });
    }
    window.addEventListener("hashchange", openHash);
    openHash();
  }

  // ---------------------------------------------------------------- samples
  var HANDLERS = {
    Button: function (card, demo) {
      demo.querySelectorAll("button.btn:not([disabled])").forEach(function (b) {
        b.addEventListener("click", function () { toast(b.textContent.trim()); });
      });
    },
    Card: function (card, demo) {
      var sel = demo.querySelector("#qpcardsel");
      if (sel) sel.addEventListener("click", function () {
        var on = sel.getAttribute("aria-pressed") !== "true";
        sel.setAttribute("aria-pressed", String(on));
        sel.querySelector("span").textContent = on ? "Selected" : "Tap to select";
      });
      var ld = demo.querySelector("#qpcardload");
      if (ld) ld.addEventListener("click", function () {
        ld.classList.remove("loading");
        ld.innerHTML = "<b>Loaded</b><span>Content ready</span>";
        ld.removeAttribute("aria-label");
        toast("Card loaded");
      });
    },
    Toggle: function (card, demo) {
      var t = demo.querySelector("#toggle-switch");
      if (!t) return;
      t.setAttribute("role", "switch");
      t.setAttribute("tabindex", "0");
      t.setAttribute("aria-checked", String(!t.classList.contains("off")));
      function flip() {
        var off = t.classList.toggle("off");
        t.setAttribute("aria-checked", String(!off));
      }
      t.addEventListener("click", flip);
      t.addEventListener("keydown", function (e) { if (e.key === " " || e.key === "Enter") { e.preventDefault(); flip(); } });
    },
    Chip: function (card, demo) {
      var chips = Array.prototype.slice.call(demo.querySelectorAll("#filters .fchip"));
      function sync() { chips.forEach(function (c) { c.setAttribute("aria-pressed", String(c.classList.contains("on"))); }); }
      chips.forEach(function (b) {
        b.addEventListener("click", function () {
          chips.forEach(function (x) { x.classList.remove("on"); });
          b.classList.add("on");
          sync();
        });
      });
      sync();
    },
    Slider: function (card, demo) {
      var slider = demo.querySelector("#slider-input");
      var out = demo.querySelector("#sliderval");
      if (!slider || !out) return;
      function draw() {
        slider.style.setProperty("--p", slider.value + "%");
        out.textContent = "$" + slider.value;
      }
      slider.addEventListener("input", draw);
      draw();
    },
    Stepper: function (card, demo) {
      var countEl = demo.querySelector("#count");
      var minus = demo.querySelector("#minus");
      var plus = demo.querySelector("#plus");
      if (!countEl || !minus || !plus) return;
      var n = Number(countEl.textContent) || 2;
      function draw() {
        countEl.textContent = String(n);
        minus.disabled = n <= 1;
        plus.disabled = n >= 9;
      }
      minus.addEventListener("click", function () { n = Math.max(1, n - 1); draw(); });
      plus.addEventListener("click", function () { n = Math.min(9, n + 1); draw(); });
      draw();
    },
    SegmentedControl: function (card, demo) {
      var buttons = Array.prototype.slice.call(demo.querySelectorAll("#seg button"));
      buttons.forEach(function (b) {
        b.setAttribute("aria-pressed", String(b.classList.contains("on")));
        b.addEventListener("click", function () {
          buttons.forEach(function (x) { x.classList.remove("on"); x.setAttribute("aria-pressed", "false"); });
          b.classList.add("on");
          b.setAttribute("aria-pressed", "true");
        });
      });
    },
    TextField: function (card, demo) {
      var input = demo.querySelector("#field");
      var send = demo.querySelector("#send");
      if (!input || !send) return;
      send.addEventListener("click", function () {
        if (!input.value.trim()) { input.focus(); return; }
        toast("Sent: " + input.value.trim().slice(0, 24));
        input.value = "";
        input.focus();
      });
      input.addEventListener("keydown", function (e) { if (e.key === "Enter") send.click(); });
    },
    TextArea: function (card, demo) {
      var note = demo.querySelector("#note");
      var countEl = demo.querySelector("#notecount");
      if (!note || !countEl) return;
      note.setAttribute("maxlength", "140");
      function draw() { countEl.textContent = note.value.length + "/140"; }
      note.addEventListener("input", draw);
      draw();
    },
    SearchBar: function (card, demo) {
      var bar = demo.querySelector("#searchbar-demo");
      var input = demo.querySelector("#search");
      var clear = demo.querySelector("#clear");
      if (!bar || !input || !clear) return;
      input.addEventListener("input", function () { bar.classList.toggle("has-text", input.value.length > 0); });
      clear.addEventListener("click", function () {
        input.value = "";
        bar.classList.remove("has-text");
        input.focus();
      });
    },
    Checkbox: function (card, demo) {
      demo.querySelectorAll(".checkrow").forEach(function (row) {
        row.setAttribute("role", "checkbox");
        row.setAttribute("tabindex", "0");
        row.setAttribute("aria-checked", String(row.classList.contains("on")));
        function flip() {
          row.classList.toggle("on");
          row.setAttribute("aria-checked", String(row.classList.contains("on")));
        }
        row.addEventListener("click", flip);
        row.addEventListener("keydown", function (e) { if (e.key === " " || e.key === "Enter") { e.preventDefault(); flip(); } });
      });
    },
    Radio: function (card, demo) {
      var rows = Array.prototype.slice.call(demo.querySelectorAll("#sorting .checkrow"));
      rows.forEach(function (row) {
        row.setAttribute("role", "radio");
        row.setAttribute("tabindex", "0");
        row.setAttribute("aria-checked", String(row.classList.contains("on")));
        function pick() {
          rows.forEach(function (x) { x.classList.remove("on"); x.setAttribute("aria-checked", "false"); });
          row.classList.add("on");
          row.setAttribute("aria-checked", "true");
        }
        row.addEventListener("click", pick);
        row.addEventListener("keydown", function (e) { if (e.key === " " || e.key === "Enter") { e.preventDefault(); pick(); } });
      });
    },
    DatePicker: function (card, demo) {
      var grid = demo.querySelector("#calgrid");
      var monthEl = demo.querySelector("#calmonth");
      var dayEl = demo.querySelector("#dateday");
      if (!grid || !monthEl || !dayEl) return;
      var months = ["January", "February", "March", "April", "May", "June", "July", "August", "September", "October", "November", "December"];
      var weekdays = ["Sun", "Mon", "Tue", "Wed", "Thu", "Fri", "Sat"];
      var year = 2027, month = 0, selected = new Date(2027, 0, 1);
      function draw() {
        var first = new Date(year, month, 1);
        var days = new Date(year, month + 1, 0).getDate();
        monthEl.textContent = months[month] + " " + year;
        dayEl.textContent = weekdays[selected.getDay()] + ", " + months[selected.getMonth()].slice(0, 3) + " " + selected.getDate();
        var html = ["S", "M", "T", "W", "T", "F", "S"].map(function (d) { return '<span class="wd">' + d + "</span>"; }).join("");
        for (var i = 0; i < first.getDay(); i++) html += '<span class="blank"></span>';
        for (var d = 1; d <= days; d++) {
          var on = selected.getFullYear() === year && selected.getMonth() === month && selected.getDate() === d;
          html += '<button type="button" class="' + (on ? "on" : "") + '" data-day="' + d + '">' + d + "</button>";
        }
        grid.innerHTML = html;
        grid.querySelectorAll("button").forEach(function (b) {
          b.addEventListener("click", function () { selected = new Date(year, month, Number(b.dataset.day)); draw(); });
        });
      }
      demo.querySelector("#prevmonth").addEventListener("click", function () { month -= 1; if (month < 0) { month = 11; year -= 1; } draw(); });
      demo.querySelector("#nextmonth").addEventListener("click", function () { month += 1; if (month > 11) { month = 0; year += 1; } draw(); });
      draw();
    },
    CopyField: function (card, demo) {
      var val = "GLÆ-7F4A-1C2E-9B08-D3F5";
      var box = demo.querySelector("#qpcopy");
      var errBtn = demo.querySelector("#qpcopyerr");
      var offBtn = demo.querySelector("#qpcopyoff");
      var mainBtn = demo.querySelector("#qpcopybtn");
      var off = false;
      function wire(btn, inline) {
        if (!btn) return;
        btn.addEventListener("click", function () {
          if (btn.disabled) return;
          copyText(val);
          btn.innerHTML = inline ? IC.check : "<span>" + IC.check + "</span>";
          btn.setAttribute("aria-label", "Copied");
          if (box) box.setAttribute("data-copied", "true");
          toast("Copied");
          setTimeout(function () {
            btn.innerHTML = inline ? IC.copy : "<span>" + IC.copy + "</span>";
            btn.setAttribute("aria-label", "Copy");
            if (box) box.removeAttribute("data-copied");
          }, 1600);
        });
      }
      wire(mainBtn, false);
      wire(demo.querySelector("#qpinlinebtn"), true);
      function syncMain() {
        if (mainBtn) mainBtn.disabled = off || (errBtn && errBtn.getAttribute("aria-pressed") === "true");
      }
      if (errBtn && box) errBtn.addEventListener("click", function () {
        var on = errBtn.getAttribute("aria-pressed") !== "true";
        errBtn.setAttribute("aria-pressed", String(on));
        errBtn.classList.toggle("on", on);
        box.classList.toggle("err", on);
        syncMain();
      });
      if (offBtn) offBtn.addEventListener("click", function () {
        var on = offBtn.getAttribute("aria-pressed") !== "true";
        offBtn.setAttribute("aria-pressed", String(on));
        offBtn.classList.toggle("on", on);
        off = on;
        if (box) box.style.opacity = on ? ".45" : "";
        syncMain();
      });
    },
    QRPanel: function (card, demo) {
      var addr = "GLÆ-7F4A-1C2E-9B08-D3F5";
      var panel = demo.querySelector("#qpqrpanel");
      var qrEl = demo.querySelector("#qpqr");
      var shortEl = demo.querySelector("#qpqrshort");
      var cp = demo.querySelector("#qpqrcopy");
      var shr = demo.querySelector("#qpqrshare");
      var errBtn = demo.querySelector("#qpqrerr");
      var loadBtn = demo.querySelector("#qpqrload");
      if (!panel || !qrEl) return;
      function state(kind) {
        if (kind === "err") {
          panel.classList.add("err");
          qrEl.innerHTML = IC.warn;
          qrEl.style.color = "var(--paper)";
          qrEl.setAttribute("aria-label", "No address to show");
          shortEl.textContent = "No address to show";
          shortEl.style.color = "var(--vl-theme-danger)";
          cp.disabled = true; shr.disabled = true;
        } else if (kind === "loading") {
          panel.classList.remove("err");
          qrEl.innerHTML = '<i class="qp-spin"></i>';
          qrEl.style.color = "var(--paper)";
          qrEl.setAttribute("aria-label", "Loading QR code");
          shortEl.textContent = "Loading…";
          shortEl.style.color = "";
          cp.disabled = true; shr.disabled = true;
        } else {
          panel.classList.remove("err");
          qrEl.innerHTML = qr(addr);
          qrEl.style.color = "";
          qrEl.setAttribute("aria-label", "QR code for " + addr);
          shortEl.textContent = "GLÆ-7F4A…D3F5";
          shortEl.style.color = "";
          cp.disabled = false; shr.disabled = false;
        }
      }
      cp.addEventListener("click", function () {
        copyText(addr);
        cp.innerHTML = IC.check + "<span>Copied</span>";
        setTimeout(function () { cp.innerHTML = IC.copy + "<span>Copy</span>"; }, 1600);
      });
      shr.addEventListener("click", function () { toast("Share opened"); });
      if (errBtn) errBtn.addEventListener("click", function () {
        var on = errBtn.getAttribute("aria-pressed") !== "true";
        errBtn.setAttribute("aria-pressed", String(on));
        errBtn.classList.toggle("on", on);
        if (loadBtn) { loadBtn.setAttribute("aria-pressed", "false"); loadBtn.classList.remove("on"); }
        state(on ? "err" : "default");
      });
      if (loadBtn) loadBtn.addEventListener("click", function () {
        var on = loadBtn.getAttribute("aria-pressed") !== "true";
        loadBtn.setAttribute("aria-pressed", String(on));
        loadBtn.classList.toggle("on", on);
        if (errBtn) { errBtn.setAttribute("aria-pressed", "false"); errBtn.classList.remove("on"); }
        state(on ? "loading" : "default");
      });
    },
    SwipeAction: function (card, demo) {
      var swipe = demo.querySelector("#swipe");
      var row = demo.querySelector("#swiperow");
      var act = demo.querySelector("#swipeact");
      if (!swipe || !row || !act) return;
      row.addEventListener("click", function () { swipe.classList.toggle("open"); });
      act.addEventListener("click", function () { swipe.classList.remove("open"); toast("Removed"); });
    },
    BottomNav: function (card, demo) {
      var g = demo.querySelector("#gnav");
      var gm = demo.querySelector("#gnavmini");
      var cap = demo.querySelector("#gnavcap");
      if (g) g.querySelectorAll("button").forEach(function (b) {
        b.addEventListener("click", function () {
          g.querySelectorAll("button").forEach(function (x) { x.classList.remove("on"); x.setAttribute("aria-selected", "false"); });
          b.classList.add("on");
          b.setAttribute("aria-selected", "true");
          if (cap) cap.textContent = "Selected: " + b.dataset.l;
        });
      });
      if (gm) gm.querySelectorAll("button").forEach(function (b) {
        b.addEventListener("click", function () {
          if (b.disabled) return;
          gm.querySelectorAll("button").forEach(function (x) { x.classList.remove("on"); x.setAttribute("aria-selected", "false"); });
          b.classList.add("on");
          b.setAttribute("aria-selected", "true");
        });
      });
    },
    PageHeader: function (card, demo) {
      var hdr = demo.querySelector("#qphdr");
      if (!hdr) return;
      var loading = false, disabled = false, saved = hdr.innerHTML;
      function draw() {
        if (loading) {
          hdr.innerHTML = '<div class="qp-hrow"><button type="button" class="qp-back" disabled>' + I("chevronLeft") + ' Back</button><button type="button" class="qp-act" disabled>Edit</button></div>' +
            '<div class="qp-col" aria-label="Loading"><div class="qp-sk-line" style="width:72px"></div><div class="qp-sk-line" style="width:190px;height:24px"></div><div class="qp-sk-line" style="width:240px;height:12px"></div></div>';
        } else {
          hdr.innerHTML = saved;
          hdr.querySelector("#qpback").addEventListener("click", function () { toast("Back"); });
          hdr.querySelector("#qpact").addEventListener("click", function () { toast("Edit"); });
          if (disabled) hdr.querySelectorAll("button").forEach(function (b) { b.disabled = true; });
        }
        hdr.style.opacity = disabled ? ".45" : "";
      }
      var loadBtn = demo.querySelector("#qphload");
      var offBtn = demo.querySelector("#qphoff");
      if (loadBtn) loadBtn.addEventListener("click", function (e) {
        loading = !loading;
        e.currentTarget.classList.toggle("on", loading);
        e.currentTarget.setAttribute("aria-pressed", String(loading));
        draw();
      });
      if (offBtn) offBtn.addEventListener("click", function (e) {
        disabled = !disabled;
        e.currentTarget.classList.toggle("on", disabled);
        e.currentTarget.setAttribute("aria-pressed", String(disabled));
        draw();
      });
      draw();
    },
    SectionHeader: function (card, demo) {
      var act = demo.querySelector("#qpshact");
      var off = demo.querySelector("#qpshoff");
      var no = demo.querySelector("#qpshno");
      if (act) act.addEventListener("click", function () { toast("Showing all"); });
      if (off) off.addEventListener("click", function (e) {
        var on = off.getAttribute("aria-pressed") !== "true";
        off.setAttribute("aria-pressed", String(on));
        off.classList.toggle("on", on);
        if (act) act.disabled = on;
      });
      if (no) no.addEventListener("click", function (e) {
        var on = no.getAttribute("aria-pressed") !== "true";
        no.setAttribute("aria-pressed", String(on));
        no.classList.toggle("on", on);
        if (act) act.hidden = on;
      });
    },
    SegmentedTabs: function (card, demo) {
      var buttons = Array.prototype.slice.call(demo.querySelectorAll("#tabs button"));
      buttons.forEach(function (b) {
        b.setAttribute("aria-pressed", String(b.classList.contains("on")));
        b.addEventListener("click", function () {
          buttons.forEach(function (x) { x.classList.remove("on"); x.setAttribute("aria-pressed", "false"); });
          b.classList.add("on");
          b.setAttribute("aria-pressed", "true");
        });
      });
    },
    Drawer: function (card, demo) {
      var st = demo.querySelector("#qpdstage");
      var open = demo.querySelector("#qpdopen");
      var close = demo.querySelector("#qpdclose");
      var scrim = demo.querySelector("#qpdscrim");
      var side = demo.querySelector("#qpdsidemode");
      if (!st || !open || !close) return;
      function set(v) {
        st.classList.toggle("closed", !v);
        if (v) close.focus(); else open.focus();
      }
      open.addEventListener("click", function () { set(true); });
      close.addEventListener("click", function () { set(false); });
      if (scrim) scrim.addEventListener("click", function () { set(false); });
      st.addEventListener("keydown", function (e) { if (e.key === "Escape") set(false); });
      if (side) side.addEventListener("click", function (e) {
        var right = st.classList.toggle("right");
        e.currentTarget.textContent = right ? "Left side" : "Right side";
      });
      var links = Array.prototype.slice.call(st.querySelectorAll(".qp-panel a"));
      links.forEach(function (a) {
        a.addEventListener("click", function (e) {
          e.preventDefault();
          links.forEach(function (x) { x.classList.remove("on"); });
          a.classList.add("on");
        });
      });
    },
    AccountChip: function (card, demo) {
      var chip = demo.querySelector("#accountchip-btn");
      var menu = demo.querySelector(".ctxmenu");
      if (!chip || !menu) return;
      chip.addEventListener("click", function () {
        menu.hidden = !menu.hidden;
        chip.setAttribute("aria-expanded", String(!menu.hidden));
      });
      menu.querySelectorAll("button").forEach(function (b) {
        b.addEventListener("click", function () {
          menu.hidden = true;
          chip.setAttribute("aria-expanded", "false");
          toast(b.textContent.trim());
        });
      });
    },
    Footer: function (card, demo) {
      var link = demo.querySelector("#qpfootlink");
      var off = demo.querySelector("#qpfootoff");
      if (link) link.addEventListener("click", function () { toast("Privacy"); });
      if (off) off.addEventListener("click", function (e) {
        var on = off.getAttribute("aria-pressed") !== "true";
        off.setAttribute("aria-pressed", String(on));
        off.classList.toggle("on", on);
        if (link) link.disabled = on;
      });
    },
    Pagination: function (card, demo) {
      var pager = demo.querySelector("#mpager");
      if (!pager) return;
      var page = 1, total = 3;
      var prev = pager.querySelector('[data-dir="prev"]');
      var next = pager.querySelector('[data-dir="next"]');
      function draw() {
        pager.querySelectorAll(".ppill").forEach(function (p) {
          var on = Number(p.dataset.page) === page;
          p.classList.toggle("on", on);
          if (on) p.setAttribute("aria-current", "page"); else p.removeAttribute("aria-current");
        });
        prev.disabled = page <= 1;
        next.disabled = page >= total;
      }
      prev.addEventListener("click", function () { page = Math.max(1, page - 1); draw(); });
      next.addEventListener("click", function () { page = Math.min(total, page + 1); draw(); });
      pager.querySelectorAll(".ppill").forEach(function (p) {
        p.addEventListener("click", function () { page = Number(p.dataset.page); draw(); });
      });
      draw();
    },
    Sidebar: function (card, demo) {
      var side = demo.querySelector("#mside");
      if (!side) return;
      side.querySelectorAll("button").forEach(function (b) {
        b.addEventListener("click", function () {
          side.querySelectorAll("button").forEach(function (x) { x.classList.remove("on"); x.removeAttribute("aria-current"); });
          b.classList.add("on");
          b.setAttribute("aria-current", "page");
        });
      });
    },
    Sheet: function (card, demo) {
      var st = demo.querySelector("#qpsstage");
      var open = demo.querySelector("#qpsopen");
      var close = demo.querySelector("#qpsclose");
      var scrim = demo.querySelector("#qpscrim");
      if (!st || !open || !close) return;
      function set(v) { st.classList.toggle("closed", !v); if (v) close.focus(); else open.focus(); }
      open.addEventListener("click", function () { set(true); });
      close.addEventListener("click", function () { set(false); });
      if (scrim) scrim.addEventListener("click", function () { set(false); });
      st.addEventListener("keydown", function (e) { if (e.key === "Escape") set(false); });
    },
    Alert: function (card, demo) {
      var alert = demo.querySelector("#alert-dialog");
      if (!alert) return;
      function close(msg) {
        alert.hidden = true;
        var re = document.createElement("button");
        re.type = "button";
        re.className = "gopen";
        re.textContent = "Show alert";
        re.addEventListener("click", function () { alert.hidden = false; re.remove(); });
        demo.appendChild(re);
        toast(msg);
      }
      var keep = demo.querySelector("#alertkeep");
      var remove = demo.querySelector("#alertremove");
      if (keep) keep.addEventListener("click", function () { close("Kept item"); });
      if (remove) remove.addEventListener("click", function () { close("Removed item"); });
    },
    ActionSheet: function (card, demo) {
      var group = demo.querySelector("#sheetgroup");
      var cancel = demo.querySelector("#sheetcancel");
      if (!group) return;
      group.querySelectorAll(".actionsheet button").forEach(function (b) {
        b.addEventListener("click", function () { toast(b.textContent.trim()); });
      });
      if (cancel) cancel.addEventListener("click", function () {
        group.hidden = true;
        var re = document.createElement("button");
        re.type = "button";
        re.className = "gopen";
        re.textContent = "Show actions";
        re.addEventListener("click", function () { group.hidden = false; re.remove(); });
        demo.appendChild(re);
      });
    },
    Popover: function (card, demo) {
      var pop = demo.querySelector("#qppop");
      var tog = demo.querySelector("#qppoptoggle");
      var act = demo.querySelector("#qppopact");
      if (!pop || !tog) return;
      function show(v) { pop.hidden = !v; tog.setAttribute("aria-expanded", String(v)); }
      tog.addEventListener("click", function () { show(pop.hidden); });
      if (act) act.addEventListener("click", function () {
        var b = pop.querySelector("b"); if (b) b.textContent = "Price alerts are off";
        var s = pop.querySelector("small"); if (s) s.textContent = "You won't get notified about this item.";
        act.hidden = true;
        toast("Alerts turned off");
      });
    },
    ContextMenu: function (card, demo) {
      var cm = demo.querySelector(".ctxmenu");
      if (!cm) return;
      var cap = document.createElement("span");
      cap.className = "gcap";
      cap.textContent = "Choose an action";
      demo.appendChild(cap);
      cm.querySelectorAll("button").forEach(function (b) {
        b.addEventListener("click", function () {
          cm.querySelectorAll("button").forEach(function (x) { x.style.background = "none"; });
          b.style.background = "color-mix(in srgb,var(--ink) 10%,transparent)";
          cap.textContent = "Selected: " + b.textContent.trim();
        });
      });
    },
    Banner: function (card, demo) {
      var banner = demo.querySelector("#qpbanner");
      var act = demo.querySelector("#qpbact");
      var back = demo.querySelector("#qpbback");
      var bx = demo.querySelector("#qpbx");
      if (!banner || !act) return;
      var done = false;
      act.addEventListener("click", function () {
        if (done) { toast("Backup resumed"); return; }
        act.disabled = true;
        act.innerHTML = '<i class="qp-spin"></i>Resuming';
        act.setAttribute("aria-busy", "true");
        setTimeout(function () {
          done = true;
          act.removeAttribute("aria-busy");
          var bic = banner.querySelector(".qp-bic"); if (bic) bic.innerHTML = IC.ok;
          var b = banner.querySelector("b"); if (b) b.textContent = "Backup resumed";
          var sm = banner.querySelector("small"); if (sm) sm.textContent = "Everything is syncing again.";
          act.disabled = false;
          act.textContent = "Done";
        }, 900);
      });
      if (bx) bx.addEventListener("click", function () {
        banner.classList.add("dismissed");
        back.innerHTML = '<button type="button" class="qp-btn" id="qpbreshow">Show banner</button>';
        back.querySelector("#qpbreshow").addEventListener("click", function () {
          banner.classList.remove("dismissed");
          back.innerHTML = "";
        });
      });
    },
    Toast: function (card, demo) {
      var t = demo.querySelector("#qptoast");
      if (!t) return;
      var timer;
      function show(kind, text) {
        clearTimeout(timer);
        t.className = "qp-toast" + (kind === "error" ? " err" : "");
        var ic = kind === "error"
          ? '<svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" aria-hidden="true"><circle cx="12" cy="12" r="9"/><path d="M9 9l6 6M15 9l-6 6"/></svg>'
          : kind === "sent" ? IC.up : IC.ok;
        t.innerHTML = ic + "<span>" + esc(text) + "</span>" +
          (kind === "error" ? '<button type="button" id="qptoastretry">Retry</button>' : "") +
          '<button type="button" class="qx" id="qptoastx" aria-label="Dismiss">' + IC.x + "</button>";
        t.hidden = false;
        t.querySelector("#qptoastx").addEventListener("click", function () { t.hidden = true; });
        var r = t.querySelector("#qptoastretry");
        if (r) r.addEventListener("click", function () { show("success", "Copied"); });
        timer = setTimeout(function () { t.hidden = true; }, 2600);
      }
      demo.querySelector("#qptoastok").addEventListener("click", function () { show("success", "Copied"); });
      demo.querySelector("#qptoasterr").addEventListener("click", function () { show("error", "Failed"); });
      demo.querySelector("#qptoastsent").addEventListener("click", function () { show("sent", "Sent"); });
    },
    Badge: function (card, demo) {
      var host = demo.querySelector("#qpbadges");
      var cap = demo.querySelector("#qpbadgecap");
      var plus = demo.querySelector("#qpbadgeplus");
      if (!host || !cap || !plus) return;
      var n = 12;
      function draw() {
        var shown = n > 99 ? "99+" : String(n);
        host.innerHTML =
          '<span class="qp-badge" aria-label="' + n + ' new items">' + shown + "</span>" +
          '<span class="qp-badge status">New</span>' +
          '<span class="qp-badge danger" aria-label="' + n + ' errors">' + shown + "</span>" +
          '<span class="qp-badge muted">Muted</span>' +
          '<span class="qp-badge dot" aria-label="Active"></span>' +
          '<span class="qp-badge off" aria-disabled="true">Off</span>';
        cap.textContent = n > 99 ? "Count " + n + " (shown 99+)" : "Count " + n;
      }
      plus.addEventListener("click", function () { n += 13; if (n > 140) n = 104; draw(); });
      draw();
    },
    VerifiedMark: function (card, demo) {
      var seal1 = demo.querySelector("#qpseal1");
      var off = demo.querySelector("#qpsealoff");
      if (seal1) seal1.addEventListener("click", function () { toast("Verified"); });
      if (off) off.addEventListener("click", function () {
        var on = off.getAttribute("aria-pressed") !== "true";
        off.setAttribute("aria-pressed", String(on));
        off.classList.toggle("on", on);
        if (seal1) seal1.disabled = on;
      });
    },
    LineLoader: function (card, demo) {
      var host = demo.querySelector("#qploader");
      var pause = demo.querySelector("#qplpause");
      var done = demo.querySelector("#qpldone");
      if (!host) return;
      if (pause) pause.addEventListener("click", function (e) {
        var on = host.classList.toggle("paused");
        pause.setAttribute("aria-pressed", String(on));
        pause.classList.toggle("on", on);
        host.setAttribute("aria-label", on ? "Paused" : "Loading");
        host.classList.remove("done");
        if (done) done.classList.remove("on");
      });
      if (done) done.addEventListener("click", function (e) {
        var on = host.classList.toggle("done");
        host.classList.remove("paused");
        done.setAttribute("aria-pressed", String(on));
        done.classList.toggle("on", on);
        host.setAttribute("aria-label", on ? "Done" : "Loading");
      });
    },
    Skeleton: function (card, demo) {
      var host = demo.querySelector("#qpskel");
      var btn = demo.querySelector("#qpskelpause");
      if (!host || !btn) return;
      btn.addEventListener("click", function () {
        var on = host.classList.toggle("qp-paused");
        host.setAttribute("aria-label", on ? "Paused" : "Loading");
        btn.setAttribute("aria-pressed", String(on));
        btn.classList.toggle("on", on);
      });
    },
    EmptyState: function (card, demo) {
      var host = demo.querySelector("#qpempty");
      var cta = demo.querySelector("#qpemptcta");
      var next = demo.querySelector("#qpemptynext");
      if (!host || !cta || !next) return;
      var reasons = [
        { icon: '<svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.6" stroke-linecap="round" aria-hidden="true"><circle cx="11" cy="11" r="6.5"/><path d="M16 16l4.5 4.5"/><path d="M4 4l16 16"/></svg>', text: "No results", cta: "Explore", act: IC.compass },
        { icon: IC.tray, text: "No items yet", cta: "Create", act: IC.plus },
        { icon: IC.clock, text: "No activity", cta: "Refresh", act: IC.compass },
        { icon: IC.inbox, text: "You're all caught up", cta: "Refresh", act: IC.compass }
      ];
      var i = 0;
      function draw() {
        var r = reasons[i];
        var ic = host.querySelector(".ic"); if (ic) ic.innerHTML = r.icon;
        var p = host.querySelector("p"); if (p) p.textContent = r.text;
        cta.innerHTML = r.act + r.cta;
        cta.disabled = false;
      }
      next.addEventListener("click", function () { i = (i + 1) % reasons.length; draw(); });
      cta.addEventListener("click", function () {
        var r = reasons[i];
        cta.disabled = true;
        cta.innerHTML = '<i class="qp-spin"></i>' + r.cta;
        setTimeout(function () { cta.disabled = false; cta.innerHTML = r.act + r.cta; toast(r.cta + " tapped"); }, 800);
      });
      draw();
    },
    Chart: function (card, demo) {
      var host = demo.querySelector("#chart-graph");
      var ranges = demo.querySelectorAll("#ranges button");
      if (!host || !ranges.length) return;
      var series = {
        "1D": [0.22, 0.30, 0.26, 0.38, 0.34, 0.46, 0.42, 0.55, 0.50, 0.64, 0.60, 0.72, 0.68, 0.82],
        "1W": [0.30, 0.36, 0.32, 0.44, 0.52, 0.48, 0.58, 0.54, 0.66, 0.62, 0.70, 0.78, 0.74, 0.86],
        "1M": [0.18, 0.26, 0.24, 0.34, 0.40, 0.36, 0.48, 0.44, 0.56, 0.52, 0.60, 0.58, 0.66, 0.72]
      };
      function draw(range) {
        var data = series[range] || series["1D"];
        var w = 100, h = 100;
        var pts = data.map(function (v, i) { return [i / (data.length - 1) * w, h - v * 82 - 9]; });
        var line = pts.map(function (p, i) { return (i ? "L" : "M") + p[0].toFixed(1) + "," + p[1].toFixed(1); }).join(" ");
        var area = line + " L" + w + "," + h + " L0," + h + " Z";
        var last = pts[pts.length - 1];
        host.innerHTML = '<svg viewBox="0 0 100 100" preserveAspectRatio="none" aria-hidden="true"><path d="' + area + '" fill="var(--ink)" fill-opacity="0.08"/><path d="' + line + '" fill="none" stroke="var(--ink)" stroke-width="1" vector-effect="non-scaling-stroke"/></svg>' +
          '<span style="position:absolute;left:' + (last[0] - 1.4) + "%;top:" + (last[1] - 1.4) + '%;width:7px;height:7px;border-radius:999px;background:var(--ink)"></span>';
      }
      ranges.forEach(function (b) {
        b.setAttribute("aria-pressed", String(b.classList.contains("on")));
        b.addEventListener("click", function () {
          ranges.forEach(function (x) { x.classList.remove("on"); x.setAttribute("aria-pressed", "false"); });
          b.classList.add("on");
          b.setAttribute("aria-pressed", "true");
          draw(b.textContent.trim());
        });
      });
      draw("1D");
    },
    StatTile: function (card, demo) {
      var s1 = demo.querySelector("#qpstat1");
      var acc = demo.querySelector("#qpstatacc");
      var down = demo.querySelector("#qpstatdown");
      if (s1) s1.addEventListener("click", function () {
        var on = s1.classList.toggle("accent");
        s1.setAttribute("aria-pressed", String(on));
        toast("Stat tapped");
      });
      if (acc) acc.addEventListener("click", function () {
        var on = s1.classList.toggle("accent");
        acc.setAttribute("aria-pressed", String(on));
        acc.classList.toggle("on", on);
      });
      if (down) down.addEventListener("click", function () {
        var on = down.getAttribute("aria-pressed") !== "true";
        down.setAttribute("aria-pressed", String(on));
        down.classList.toggle("on", on);
        var d = s1.querySelector(".delta");
        if (d) { d.innerHTML = on ? I("arrowDownRight") + " 1.8%" : I("arrowUpRight") + " 2.4%"; d.classList.toggle("down", on); }
      });
    },
    TokenIcon: function (card, demo) {
      var host = demo.querySelector("#qptokens");
      var off = demo.querySelector("#qptokoff");
      if (!host) return;
      var spec = [["G", null, ""], ["L", "B", ""], ["A", null, "compact"], ["M", "Æ", "large"]];
      var sel = [false, false, false, false];
      var disabled = false;
      function draw() {
        host.innerHTML = spec.map(function (s, i) {
          return '<button type="button" class="qp-token ' + s[2] + '" data-i="' + i + '" aria-pressed="' + sel[i] + '" aria-label="' + s[0] + (s[1] ? ", badge " + s[1] : "") + (sel[i] ? ", selected" : "") + '"' + (disabled ? " disabled" : "") + ">" +
            '<span class="main">' + s[0] + "</span>" + (s[1] ? '<span class="badge">' + s[1] + "</span>" : "") + "</button>";
        }).join("");
        host.querySelectorAll(".qp-token").forEach(function (b) {
          b.addEventListener("click", function () { var i = Number(b.dataset.i); sel[i] = !sel[i]; draw(); });
        });
      }
      if (off) off.addEventListener("click", function () {
        disabled = !disabled;
        off.classList.toggle("on", disabled);
        off.setAttribute("aria-pressed", String(disabled));
        draw();
      });
      draw();
    },
    Marquee: function (card, demo) {
      var box = demo.querySelector("#qpmq");
      var cap = demo.querySelector("#qpmqcap");
      var slow = demo.querySelector("#qpmqslow");
      if (!box) return;
      function toggle() {
        var p = box.classList.toggle("paused");
        box.setAttribute("aria-pressed", String(p));
        box.setAttribute("aria-label", "Scrolling content, " + (p ? "paused" : "running"));
        if (cap) cap.textContent = (p ? "Paused" : "Running") + " · tap to " + (p ? "resume" : "pause");
      }
      box.addEventListener("click", toggle);
      box.addEventListener("keydown", function (e) { if (e.key === " " || e.key === "Enter") { e.preventDefault(); toggle(); } });
      if (slow) slow.addEventListener("click", function () {
        var s = box.classList.toggle("slow");
        slow.setAttribute("aria-pressed", String(s));
        slow.classList.toggle("on", s);
      });
    },
    StepList: function (card, demo) {
      var host = demo.querySelector("#qpsteps");
      var plainBtn = demo.querySelector("#qpstepplain");
      var offBtn = demo.querySelector("#qpstepoff");
      if (!host) return;
      var steps = [["Create an account", "Sign up with an email address."], ["Verify your email", "Tap the link we send you."], ["Set a display name", "Choose how you appear in the app."], ["Finish setup", "You're ready to go."]];
      var active = 1, done = [true, false, false, false], plain = false, disabled = false;
      function draw() {
        host.className = "qp-steps" + (plain ? " plain" : "");
        host.innerHTML = steps.map(function (s, i) {
          var state = done[i] ? "done" : (i === active ? "active" : "default");
          var n = done[i] ? IC.check : (i + 1);
          return '<button type="button" class="qp-step" data-i="' + i + '" data-state="' + state + '" aria-label="Step ' + (i + 1) + " of " + steps.length + ", " + s[0] + '" aria-current="' + (i === active ? "step" : "false") + '"' + (disabled ? " disabled" : "") + ">" +
            '<span class="n">' + n + "</span><span><b>" + s[0] + "</b><small>" + s[1] + "</small></span></button>";
        }).join("");
        host.querySelectorAll(".qp-step").forEach(function (b) {
          b.addEventListener("click", function () {
            var i = Number(b.dataset.i);
            done[i] = true;
            active = Math.min(i + 1, steps.length - 1);
            if (i === steps.length - 1) active = null;
            draw();
          });
        });
      }
      if (plainBtn) plainBtn.addEventListener("click", function () { plain = !plain; plainBtn.classList.toggle("on", plain); plainBtn.setAttribute("aria-pressed", String(plain)); draw(); });
      if (offBtn) offBtn.addEventListener("click", function () { disabled = !disabled; offBtn.classList.toggle("on", disabled); offBtn.setAttribute("aria-pressed", String(disabled)); draw(); });
      draw();
    },
    Checklist: function (card, demo) {
      var host = demo.querySelector("#qpcheck");
      var emptyBtn = demo.querySelector("#qpcheckemptybtn");
      var offBtn = demo.querySelector("#qpcheckoff");
      if (!host) return;
      var items = [["Create an account", true], ["Verify your email", true], ["Set a display name", false], ["Finish setup", false]];
      var empty = false, disabled = false;
      function draw() {
        if (empty) { host.innerHTML = '<span class="qp-checkempty">Nothing to do</span>'; return; }
        host.innerHTML = items.map(function (it, i) {
          return '<button type="button" role="checkbox" aria-checked="' + it[1] + '" data-i="' + i + '"' + (disabled ? " disabled" : "") + ">" +
            '<span class="circ">' + IC.check + '</span><span class="txt">' + it[0] + "</span></button>";
        }).join("");
        host.querySelectorAll("button").forEach(function (b) {
          b.addEventListener("click", function () { var i = Number(b.dataset.i); items[i][1] = !items[i][1]; draw(); });
        });
      }
      if (emptyBtn) emptyBtn.addEventListener("click", function () { empty = !empty; emptyBtn.textContent = empty ? "Show items" : "Empty state"; draw(); });
      if (offBtn) offBtn.addEventListener("click", function () { disabled = !disabled; offBtn.classList.toggle("on", disabled); offBtn.setAttribute("aria-pressed", String(disabled)); draw(); });
      draw();
    },
    AvatarStack: function (card, demo) {
      var host = demo.querySelector("#qpav");
      var mode = demo.querySelector("#qpavmode");
      var off = demo.querySelector("#qpavoff");
      var emptyBtn = demo.querySelector("#qpavempty");
      if (!host) return;
      var names = ["Ava", "Liam", "Mia", "Noah", "Zoe", "Eli"];
      var max = 3, disabled = false, sel = -1, empty = false;
      function draw() {
        host.className = "qp-avrow" + (max === 2 ? " compact" : "");
        host.style.opacity = disabled ? ".45" : "";
        if (empty) { host.innerHTML = '<span class="qp-cap" aria-label="No people">No people</span>'; return; }
        var html = "";
        names.slice(0, max).forEach(function (n, i) {
          html += '<button type="button" class="qp-av" data-i="' + i + '" aria-pressed="' + (sel === i) + '" aria-label="' + n + ", person " + (i + 1) + " of " + names.length + '"' + (disabled ? " disabled" : "") + '><span class="in">' + n[0] + "</span></button>";
        });
        var over = names.length - max;
        html += '<span class="qp-avmore"><b aria-label="' + over + ' more">+' + over + "</b></span>";
        host.innerHTML = html;
        host.querySelectorAll(".qp-av").forEach(function (b) {
          b.addEventListener("click", function () { sel = Number(b.dataset.i); draw(); toast("Selected " + names[sel]); });
        });
      }
      if (mode) mode.addEventListener("click", function () { max = max === 3 ? 2 : 3; mode.textContent = max === 3 ? "Compact" : "Default"; draw(); });
      if (off) off.addEventListener("click", function () { disabled = !disabled; off.classList.toggle("on", disabled); off.setAttribute("aria-pressed", String(disabled)); draw(); });
      if (emptyBtn) emptyBtn.addEventListener("click", function () { empty = !empty; emptyBtn.classList.toggle("on", empty); emptyBtn.setAttribute("aria-pressed", String(empty)); draw(); });
      draw();
    },
    Avatar: function (card, demo) {
      var avatar = demo.querySelector("#avatar-pattern");
      if (!avatar) return;
      function hash(n) { var x = Math.sin(n * 12.9898) * 43758.5453; return x - Math.floor(x); }
      var seed = 1;
      function draw() {
        avatar.innerHTML = "";
        for (var i = 0; i < 25; i++) {
          var r = hash(i + seed * 31);
          var cell = document.createElement("i");
          if (r > 0.62) {
            cell.style.background = "color-mix(in srgb,var(--ink) " + ((0.55 + r * 0.45) * 100).toFixed(0) + "%,transparent)";
            if (r > 0.85) cell.className = "r";
          }
          avatar.appendChild(cell);
        }
      }
      avatar.setAttribute("role", "button");
      avatar.setAttribute("tabindex", "0");
      avatar.setAttribute("aria-label", "Avatar pattern, press to change");
      function next() { seed += 1; draw(); }
      avatar.addEventListener("click", next);
      avatar.addEventListener("keydown", function (e) { if (e.key === " " || e.key === "Enter") { e.preventDefault(); next(); } });
      draw();
    },
    Wordmark: function (card, demo) {
      var m1 = demo.querySelector("#qpmk1");
      var m2 = demo.querySelector("#qpmk2");
      var off = demo.querySelector("#qpmkoff");
      if (m1) m1.addEventListener("click", function () { toast("GLÆ"); });
      if (m2) m2.addEventListener("click", function () { toast("GLÆ"); });
      if (off) off.addEventListener("click", function () {
        var on = off.getAttribute("aria-pressed") !== "true";
        off.setAttribute("aria-pressed", String(on));
        off.classList.toggle("on", on);
        if (m1) m1.disabled = on;
        if (m2) m2.disabled = on;
      });
    },
    Composer: function (card, demo) {
      var input = demo.querySelector("input");
      var send = demo.querySelector(".send");
      if (!input || !send) return;
      send.addEventListener("click", function () {
        if (!input.value.trim()) { input.focus(); return; }
        toast("Sent: " + input.value.trim().slice(0, 24));
        input.value = "";
        input.focus();
      });
      input.addEventListener("keydown", function (e) { if (e.key === "Enter") send.click(); });
    },
    TypingDots: function (card, demo) {
      var t = demo.querySelector("#qptyping");
      var pause = demo.querySelector("#qptypause");
      if (!t || !pause) return;
      pause.addEventListener("click", function () {
        var on = t.classList.toggle("paused");
        t.setAttribute("aria-label", on ? "Typing paused" : "Typing");
        pause.classList.toggle("on", on);
        pause.setAttribute("aria-pressed", String(on));
      });
    },
    DropdownMenu: function (card, demo) {
      var btn = demo.querySelector("#xmenubtn");
      var menu = demo.querySelector("#xmenu");
      if (!btn || !menu) return;
      btn.addEventListener("click", function () {
        var open = menu.style.display !== "none" && menu.style.display !== "";
        menu.style.display = open ? "none" : "block";
        btn.setAttribute("aria-expanded", String(!open));
      });
      menu.querySelectorAll(".xmenu-item").forEach(function (item) {
        item.addEventListener("click", function () {
          menu.querySelectorAll(".xmenu-item").forEach(function (x) { x.classList.remove("on"); });
          item.classList.add("on");
          menu.style.display = "none";
          btn.setAttribute("aria-expanded", "false");
          toast("Sorted by " + item.textContent.trim());
        });
      });
    },
    NumberField: function (card, demo) {
      var valEl = demo.querySelector("#xnumval");
      var minus = demo.querySelector("#xnumminus");
      var plus = demo.querySelector("#xnumplus");
      if (!valEl || !minus || !plus) return;
      var val = Number(valEl.textContent) || 1;
      function draw() {
        valEl.textContent = String(val);
        minus.disabled = val <= 1;
        plus.disabled = val >= 9;
      }
      minus.addEventListener("click", function () { val = Math.max(1, val - 1); draw(); });
      plus.addEventListener("click", function () { val = Math.min(9, val + 1); draw(); });
      draw();
    },
    OTPField: function (card, demo) {
      var boxes = Array.prototype.slice.call(demo.querySelectorAll("#xotp .otpbox"));
      boxes.forEach(function (box, i) {
        box.addEventListener("input", function () {
          box.value = box.value.replace(/\D/g, "").slice(0, 1);
          if (box.value && boxes[i + 1]) boxes[i + 1].focus();
        });
        box.addEventListener("keydown", function (e) {
          if (e.key === "Backspace" && !box.value && boxes[i - 1]) boxes[i - 1].focus();
        });
      });
    },
    PinPad: function (card, demo) {
      var dots = Array.prototype.slice.call(demo.querySelectorAll("#xpindots .pindot"));
      var pad = demo.querySelector("#xpinpad");
      if (!pad) return;
      var pin = "";
      function drawPin() {
        dots.forEach(function (d, i) { d.classList.toggle("on", i < pin.length); });
        var host = demo.querySelector("#xpindots");
        if (host) host.setAttribute("aria-label", "PIN, " + pin.length + " of 4 digits entered");
      }
      pad.querySelectorAll("button").forEach(function (b) {
        b.addEventListener("click", function () {
          var del = b.getAttribute("aria-label") === "Delete digit";
          var t = b.textContent.trim();
          if (del) pin = pin.slice(0, -1);
          else if (/^[0-9]$/.test(t) && pin.length < 4) pin += t;
          drawPin();
        });
      });
      drawPin();
    },
    TagsInput: function (card, demo) {
      var host = demo.querySelector("#xtags");
      var input = demo.querySelector("#xtaginput");
      if (!host || !input) return;
      function bindRemove(btn) {
        btn.addEventListener("click", function () { btn.parentElement.remove(); });
      }
      host.querySelectorAll(".tagchip button").forEach(bindRemove);
      input.addEventListener("keydown", function (e) {
        if (e.key !== "Enter") return;
        e.preventDefault();
        var t = input.value.trim();
        if (!t) return;
        var chip = document.createElement("span");
        chip.className = "tagchip";
        chip.textContent = t + " ";
        var b = document.createElement("button");
        b.setAttribute("aria-label", "Remove " + t);
        b.innerHTML = "&times;";
        bindRemove(b);
        chip.appendChild(b);
        host.insertBefore(chip, input);
        input.value = "";
      });
    },
    Rating: function (card, demo) {
      var stars = Array.prototype.slice.call(demo.querySelectorAll("#xrating .starbtn"));
      var rating = 3;
      function draw() {
        stars.forEach(function (s, i) {
          s.classList.toggle("on", i < rating);
          s.innerHTML = i < rating ? I("star") : I("starOutline");
          s.setAttribute("aria-pressed", String(i < rating));
        });
      }
      stars.forEach(function (s, i) {
        s.addEventListener("click", function () { rating = i + 1; draw(); });
      });
      draw();
    },
    FloatingActionButton: function (card, demo) {
      var fab = demo.querySelector(".fab");
      var acts = null;
      demo.querySelectorAll("div").forEach(function (d) { if (d.querySelector(".gopen") && !acts) acts = d; });
      if (!fab || !acts) return;
      fab.addEventListener("click", function () {
        var open = acts.hidden;
        acts.hidden = !open;
        fab.setAttribute("aria-expanded", String(open));
        fab.setAttribute("aria-label", open ? "Close actions" : "Add item");
        fab.innerHTML = open ? I("close") : I("add");
      });
      acts.querySelectorAll("button").forEach(function (b) {
        b.addEventListener("click", function () { toast(b.textContent.trim()); });
      });
    },
    Calendar: function (card, demo) {
      var grid = demo.querySelector("#xcalgrid");
      var label = demo.querySelector("#xcalmonth");
      if (!grid || !label) return;
      var months = ["January", "February", "March", "April", "May", "June", "July", "August", "September", "October", "November", "December"];
      var y = 2027, m = 0, sel = 12;
      function draw() {
        label.textContent = months[m] + " " + y;
        var first = new Date(y, m, 1), days = new Date(y, m + 1, 0).getDate();
        var html = ["S", "M", "T", "W", "T", "F", "S"].map(function (d) { return '<span class="wd">' + d + "</span>"; }).join("");
        for (var i = 0; i < first.getDay(); i++) html += '<span class="blank"></span>';
        for (var d = 1; d <= days; d++) html += '<button type="button" class="' + (d === sel ? "on" : "") + '" data-day="' + d + '">' + d + "</button>";
        grid.innerHTML = html;
        grid.querySelectorAll("button").forEach(function (b) {
          b.addEventListener("click", function () { sel = Number(b.dataset.day); draw(); });
        });
      }
      demo.querySelector("#xcalprev").addEventListener("click", function () { m -= 1; if (m < 0) { m = 11; y -= 1; } draw(); });
      demo.querySelector("#xcalnext").addEventListener("click", function () { m += 1; if (m > 11) { m = 0; y += 1; } draw(); });
      draw();
    },
    PageDots: function (card, demo) {
      var dots = Array.prototype.slice.call(demo.querySelectorAll("#xdots .pdot"));
      dots.forEach(function (d) {
        d.addEventListener("click", function () {
          dots.forEach(function (x) { x.classList.remove("on"); x.removeAttribute("aria-current"); });
          d.classList.add("on");
          d.setAttribute("aria-current", "true");
        });
      });
    },
    TimePicker: function (card, demo) {
      ["#mtphour", "#mtpmin"].forEach(function (sel) {
        var wheel = demo.querySelector(sel);
        if (!wheel) return;
        wheel.querySelectorAll("button").forEach(function (b) {
          b.addEventListener("click", function () {
            wheel.querySelectorAll("button").forEach(function (x) { x.classList.remove("on"); x.removeAttribute("aria-selected"); });
            b.classList.add("on");
            b.setAttribute("aria-selected", "true");
          });
        });
      });
      var ampm = demo.querySelector("#mtpampm");
      if (ampm) ampm.addEventListener("click", function () {
        var next = ampm.textContent.trim() === "AM" ? "PM" : "AM";
        ampm.textContent = next;
        ampm.setAttribute("aria-label", "AM or PM, currently " + next);
      });
    },
    FocusRing: function (card, demo) {
      demo.querySelectorAll("button").forEach(function (b) {
        b.addEventListener("click", function () { toast(b.textContent.trim()); });
      });
    },
    ResizablePanel: function (card, demo) {
      var handle = demo.querySelector("#mrhandle");
      var content = demo.querySelector("#mrcontent");
      if (!handle || !content) return;
      var dragging = false, startX = 0, startW = 150;
      function setWidth(w) {
        var clamped = Math.min(240, Math.max(90, Math.round(w)));
        content.style.width = clamped + "px";
        handle.setAttribute("aria-valuenow", String(clamped));
      }
      handle.addEventListener("pointerdown", function (e) {
        dragging = true;
        startX = e.clientX;
        startW = content.getBoundingClientRect().width || 150;
        handle.classList.add("drag");
        if (handle.setPointerCapture) handle.setPointerCapture(e.pointerId);
        e.preventDefault();
      });
      handle.addEventListener("pointermove", function (e) { if (dragging) setWidth(startW + (e.clientX - startX)); });
      function endDrag() { dragging = false; handle.classList.remove("drag"); }
      handle.addEventListener("pointerup", endDrag);
      handle.addEventListener("pointercancel", endDrag);
      handle.addEventListener("keydown", function (e) {
        var w = content.getBoundingClientRect().width || 150;
        if (e.key === "ArrowLeft") { setWidth(w - 20); e.preventDefault(); }
        if (e.key === "ArrowRight") { setWidth(w + 20); e.preventDefault(); }
      });
    },
    WebViewFrame: function (card, demo) {
      var wv = demo.querySelector("#mwv");
      var bar = demo.querySelector("#mwvbar");
      var err = demo.querySelector("#mwverr");
      var retry = demo.querySelector("#mwvretry");
      var page = demo.querySelector("#mwvpage");
      if (!wv || !bar || !err || !retry || !page) return;
      function load() {
        err.hidden = true;
        bar.style.transition = "none";
        bar.style.width = "0";
        void bar.offsetWidth;
        bar.style.transition = "width .7s ease";
        bar.style.width = "100%";
        page.setAttribute("aria-label", "Loading page");
        setTimeout(function () { bar.style.width = "0"; bar.style.transition = "none"; page.setAttribute("aria-label", "Page loaded"); }, 760);
      }
      page.addEventListener("click", function () { err.hidden = false; });
      retry.addEventListener("click", function (e) { e.stopPropagation(); load(); });
    },
    PullToRefresh: function (card, demo) {
      var ptr = demo.querySelector("#mptr");
      var head = demo.querySelector("#mptrhead");
      var label = demo.querySelector("#mptrlabel");
      var arrow = demo.querySelector("#mptrarrow");
      if (!ptr || !head) return;
      var refreshing = false;
      function run() {
        if (refreshing) return;
        refreshing = true;
        ptr.classList.add("ready");
        label.textContent = "Release to refresh";
        var spin = document.createElement("span");
        spin.className = "ptrspin";
        spin.setAttribute("aria-label", "Refreshing");
        setTimeout(function () {
          arrow.style.display = "none";
          head.insertBefore(spin, head.firstChild);
          label.textContent = "Refreshing…";
          setTimeout(function () {
            spin.remove();
            arrow.style.display = "";
            ptr.classList.remove("ready");
            label.textContent = "Pull down to refresh";
            refreshing = false;
          }, 1200);
        }, 260);
      }
      head.addEventListener("click", run);
      head.addEventListener("keydown", function (e) { if (e.key === "Enter" || e.key === " ") { e.preventDefault(); run(); } });
    },
    ScrollShade: function (card, demo) {
      var box = demo.querySelector("#qpshade");
      var top = demo.querySelector("#qpshadetop");
      var bot = demo.querySelector("#qpshadefoot");
      if (!box || !top || !bot) return;
      function update() {
        var max = box.scrollHeight - box.clientHeight;
        top.classList.toggle("on", box.scrollTop > 2);
        bot.classList.toggle("on", box.scrollTop < max - 2);
      }
      box.addEventListener("scroll", update);
      update();
    },
    LineScroller: function (card, demo) {
      var box = demo.querySelector("#scrollbox");
      var strip = demo.querySelector("#lineticks");
      if (!box || !strip) return;
      var lines = strip.querySelectorAll("i");
      var timer;
      function update() {
        var max = Math.max(box.scrollHeight - box.clientHeight, 1);
        var p = Math.min(1, Math.max(0, box.scrollTop / max));
        var active = Math.round(p * (Math.max(lines.length, 1) - 1));
        lines.forEach(function (el, i) { el.classList.toggle("on", i === active); });
      }
      box.addEventListener("scroll", function () {
        strip.classList.add("on");
        update();
        clearTimeout(timer);
        timer = setTimeout(function () { strip.classList.remove("on"); }, 900);
      });
      update();
    },
    Snackbar: function (card, demo) {
      var wrap = demo.querySelector("#nsnackwrap");
      var snack = demo.querySelector("#nsnack");
      var msg = demo.querySelector("#nsnackmsg");
      var act = demo.querySelector("#nsnackact");
      var x = demo.querySelector("#nsnackx");
      if (!snack || !wrap) return;
      if (act) act.addEventListener("click", function () { msg.textContent = "Item restored"; act.remove(); });
      if (x) x.addEventListener("click", function () {
        snack.classList.add("gone");
        var again = document.createElement("button");
        again.type = "button";
        again.className = "skreshow";
        again.textContent = "Show snackbar";
        again.addEventListener("click", function () { again.remove(); snack.classList.remove("gone"); });
        wrap.appendChild(again);
      });
    },
    ConfirmDialog: function (card, demo) {
      var dlg = demo.querySelector("#ncfd");
      var ok = demo.querySelector("#ncfok");
      var cancel = demo.querySelector("#ncfcancel");
      var note = demo.querySelector("#ncfnote");
      if (!dlg || !ok || !cancel) return;
      ok.addEventListener("click", function () { dlg.classList.add("gone"); if (note) note.textContent = "Confirmed: draft deleted"; });
      cancel.addEventListener("click", function () { dlg.classList.add("gone"); if (note) note.textContent = "Cancelled: draft kept"; });
    },
    OfflineBanner: function (card, demo) {
      var off = demo.querySelector("#noff");
      var retry = demo.querySelector("#noffretry");
      if (!off || !retry) return;
      var busy = false;
      retry.addEventListener("click", function () {
        if (busy) return;
        busy = true;
        off.classList.add("connecting");
        var ic = off.querySelector(".offic"); if (ic) ic.innerHTML = I("refresh");
        var b = off.querySelector(".offtxt b"); if (b) b.textContent = "Reconnecting…";
        retry.style.display = "none";
        setTimeout(function () {
          off.classList.remove("connecting");
          if (ic) ic.innerHTML = I("wifiOff");
          if (b) b.textContent = "You're offline";
          var sm = off.querySelector(".offtxt small"); if (sm) sm.textContent = "Last synced just now";
          retry.style.display = "";
          busy = false;
        }, 1400);
      });
    },
    NotificationItem: function (card, demo) {
      demo.querySelectorAll(".nrow").forEach(function (row) {
        row.addEventListener("click", function () {
          row.classList.toggle("unread");
          var dot = row.querySelector(".ndot");
          if (dot) dot.style.display = row.classList.contains("unread") ? "inline-block" : "none";
        });
      });
      var act = demo.querySelector(".naction");
      if (act) act.addEventListener("click", function (e) { e.stopPropagation(); toast("Receipt opened"); });
    },
    ProfileHeader: function (card, demo) {
      var follow = demo.querySelector("#nfollow");
      if (follow) follow.addEventListener("click", function () {
        var on = follow.classList.toggle("following");
        follow.textContent = on ? "Following" : "Follow";
        follow.style.background = on ? "color-mix(in srgb,var(--ink) 8%,transparent)" : "";
        follow.style.color = on ? "var(--ink)" : "";
      });
      var msg = demo.querySelector(".psec");
      if (msg) msg.addEventListener("click", function () { toast("Message opened"); });
    },
    CodeBlock: function (card, demo) {
      var code = demo.querySelector("#ncode");
      var btn = demo.querySelector("#ncodecopy");
      if (!code || !btn) return;
      btn.addEventListener("click", function () {
        var text = code.querySelector(".ccode").textContent;
        copyText(text);
        btn.classList.add("on");
        btn.innerHTML = I("check");
        btn.setAttribute("aria-label", "Copied");
        setTimeout(function () {
          btn.classList.remove("on");
          btn.innerHTML = I("copy");
          btn.setAttribute("aria-label", "Copy code");
        }, 1600);
      });
    },
    VideoPlayer: function (card, demo) {
      var root = demo.querySelector("#vpf");
      if (!root) return;
      var scrub = demo.querySelector("#vpscrub");
      var timeEl = demo.querySelector("#vptime");
      var toggle = demo.querySelector("#vptoggle");
      var big = demo.querySelector("#vpbig");
      var mute = demo.querySelector("#vpmute");
      var playing = false, tick = null, total = 120;
      function paint() {
        timeEl.textContent = fmtTime(scrub.value);
        var ended = Number(scrub.value) >= total;
        toggle.innerHTML = playing ? I("pause") : (ended ? I("refresh") : I("play"));
        toggle.setAttribute("aria-label", playing ? "Pause" : (ended ? "Replay" : "Play"));
        big.innerHTML = playing ? "" : (ended ? I("refresh") : I("play"));
        big.style.visibility = playing ? "hidden" : "visible";
      }
      function stop() { playing = false; clearInterval(tick); tick = null; paint(); }
      function play() {
        if (Number(scrub.value) >= total) scrub.value = 0;
        playing = true; paint();
        tick = setInterval(function () {
          scrub.value = Math.min(total, Number(scrub.value) + 0.5);
          paint();
          if (Number(scrub.value) >= total) stop();
        }, 250);
      }
      toggle.addEventListener("click", function () { if (playing) stop(); else play(); });
      big.addEventListener("click", function () { if (playing) stop(); else play(); });
      scrub.addEventListener("input", paint);
      mute.addEventListener("click", function () {
        var on = mute.getAttribute("aria-pressed") === "true";
        mute.setAttribute("aria-pressed", on ? "false" : "true");
        mute.textContent = on ? "Sound" : "Muted";
      });
      paint();
    },
    AudioRecorder: function (card, demo) {
      var root = demo.querySelector("#arf");
      if (!root) return;
      var meter = demo.querySelector("#armeter");
      var clockEl = demo.querySelector("#arclock");
      var status = demo.querySelector("#arstatus");
      var mainBtn = demo.querySelector("#armain");
      var pauseBtn = demo.querySelector("#arpause");
      var bars = meter ? meter.querySelectorAll("i") : [];
      var phase = "idle", secs = 0, tick = null;
      function paint() {
        clockEl.textContent = fmtTime(secs);
        status.textContent = phase === "recording" ? "Recording" : phase === "paused" ? "Paused" : phase === "finished" ? "Recording saved" : "Tap to record";
        status.style.color = phase === "recording" ? "var(--vl-theme-danger)" : "";
        mainBtn.classList.toggle("on", phase === "recording" || phase === "paused");
        mainBtn.innerHTML = phase === "recording" || phase === "paused" ? I("stop") : I("record");
        mainBtn.setAttribute("aria-label", phase === "recording" || phase === "paused" ? "Stop recording" : "Record");
        pauseBtn.hidden = !(phase === "recording" || phase === "paused");
        pauseBtn.innerHTML = phase === "paused" ? I("play") : I("pause");
        pauseBtn.setAttribute("aria-label", phase === "paused" ? "Resume recording" : "Pause recording");
        Array.prototype.forEach.call(bars, function (b, idx) {
          b.style.height = (phase === "recording" ? 8 + Math.random() * 24 : 8 + (idx % 5) * 3) + "px";
          b.style.background = phase === "recording" ? "var(--ink)" : "var(--line)";
        });
      }
      function run() { if (tick) clearInterval(tick); tick = setInterval(function () { if (phase === "recording") secs += 1; paint(); }, 1000); }
      mainBtn.addEventListener("click", function () {
        if (phase === "idle" || phase === "finished") { secs = 0; phase = "recording"; run(); }
        else { phase = "finished"; if (tick) { clearInterval(tick); tick = null; } }
        paint();
      });
      pauseBtn.addEventListener("click", function () { phase = phase === "recording" ? "paused" : "recording"; paint(); });
      paint();
    },
    MapPinCard: function (card, demo) {
      var btn = demo.querySelector("#mpdir");
      if (btn) btn.addEventListener("click", function () { toast("Opening directions to Riverside Park"); });
    },
    CoachMark: function (card, demo) {
      var root = demo.querySelector("#cm");
      if (!root) return;
      var steps = [["Search everything", "Type a name or a word to filter the list."], ["Sort any table", "Tap a column header to toggle the order."], ["Star the ones you use", "Pinned components stay at the top."]];
      var dots = demo.querySelector("#cmdots");
      var stepEl = demo.querySelector("#cmstep");
      var title = demo.querySelector("#cmtitle");
      var msg = demo.querySelector("#cmmsg");
      var next = demo.querySelector("#cmnext");
      var skip = demo.querySelector("#cmskip");
      var ptr = demo.querySelector("#cmptr");
      var i = 0;
      function paint() {
        stepEl.textContent = "Step " + (i + 1) + " of " + steps.length;
        title.textContent = steps[i][0];
        msg.textContent = steps[i][1];
        dots.innerHTML = steps.map(function (_, k) { return '<i class="' + (k <= i ? "on" : "") + '"></i>'; }).join("");
        next.textContent = i === steps.length - 1 ? "Done" : "Next";
        ptr.className = "cmp " + (i % 2 === 0 ? "top" : "bottom");
      }
      function showAgain() {
        if (demo.querySelector("#cmshow")) return;
        var b = document.createElement("button");
        b.type = "button";
        b.id = "cmshow";
        b.className = "gopen";
        b.textContent = "Show tour again";
        b.addEventListener("click", function () { b.remove(); root.classList.remove("shut"); i = 0; paint(); });
        demo.appendChild(b);
      }
      next.addEventListener("click", function () {
        if (i === steps.length - 1) { root.classList.add("shut"); toast("Tour complete"); showAgain(); }
        else i += 1;
        paint();
      });
      skip.addEventListener("click", function () { root.classList.add("shut"); showAgain(); });
      paint();
    },
    MediaGallery: function (card, demo) {
      var strip = demo.querySelector("#mgstrip");
      var count = demo.querySelector("#mgcount");
      if (!strip || !count) return;
      var items = ["Beach photo", "Draft sketch", "Cover image"];
      function paint() {
        strip.innerHTML = "";
        items.forEach(function (name, idx) {
          var t = document.createElement("div");
          t.className = "mgt";
          t.textContent = name.charAt(0).toUpperCase();
          var b = document.createElement("button");
          b.type = "button";
          b.className = "mgx";
          b.setAttribute("aria-label", "Remove " + name);
          b.innerHTML = I("close");
          b.addEventListener("click", function (e) { e.stopPropagation(); items.splice(idx, 1); paint(); });
          t.appendChild(b);
          strip.appendChild(t);
        });
        var add = document.createElement("button");
        add.type = "button";
        add.className = "mgt mgadd";
        add.setAttribute("aria-label", "Add media");
        add.innerHTML = I("add");
        add.addEventListener("click", function () { items.push("Photo " + (items.length + 1)); paint(); });
        strip.appendChild(add);
        count.textContent = items.length + (items.length === 1 ? " item" : " items");
      }
      paint();
    },
    Table: function (card, demo) {
      var root = demo.querySelector("#tbl");
      if (!root) return;
      var cols = ["Project", "Owner", "Score"];
      var rows = [["Atlas", "Mina", "48"], ["Beacon", "Theo", "92"], ["Cinder", "Ada", "67"]];
      var sortCol = -1, asc = true, sel = -1;
      function paint() {
        var order = rows.map(function (_, i) { return i; });
        if (sortCol >= 0) {
          order.sort(function (a, b) {
            var l = rows[a][sortCol], r = rows[b][sortCol];
            var ln = parseFloat(l), rn = parseFloat(r);
            var c = !isNaN(ln) && !isNaN(rn) ? ln - rn : l.localeCompare(r, undefined, { sensitivity: "base" });
            return asc ? c : -c;
          });
        }
        var h = '<div class="tr head">';
        cols.forEach(function (name, idx) {
          var on = sortCol === idx;
          h += '<button type="button" class="th' + (on ? " on" : "") + '" data-c="' + idx + '">' + name + (on ? " " + (asc ? I("arrowUp") : I("arrowDown")) : "") + "</button>";
        });
        h += "</div>";
        order.forEach(function (ri) {
          h += '<div class="tr' + (sel === ri ? " on" : "") + '" data-r="' + ri + '">';
          rows[ri].forEach(function (v) { h += '<button type="button" class="td">' + v + "</button>"; });
          h += "</div>";
        });
        root.innerHTML = h;
        root.querySelectorAll(".th").forEach(function (b) {
          b.addEventListener("click", function () {
            var c = Number(b.getAttribute("data-c"));
            if (sortCol === c) { if (asc) asc = false; else sortCol = -1; } else { sortCol = c; asc = true; }
            paint();
          });
        });
        root.querySelectorAll(".tr[data-r]").forEach(function (row) {
          row.addEventListener("click", function () { var r = Number(row.getAttribute("data-r")); sel = sel === r ? -1 : r; paint(); });
        });
      }
      paint();
    },
    DataGrid: function (card, demo) {
      var root = demo.querySelector("#dg");
      if (!root) return;
      var cols = ["Region", "Q1", "Q2", "Q3"];
      var rows = [["North", "42", "51", "60"], ["South", "38", "44", "41"], ["East", "47", "49", "55"], ["West", "33", "39", "45"], ["Central", "40", "46", "52"]];
      var sel = "";
      function paint() {
        var h = '<div class="tr head" style="border-top:0">';
        cols.forEach(function (c, i) { h += '<span class="dh' + (i === 0 ? " first" : "") + '">' + c + "</span>"; });
        h += '</div><div class="dgrows">';
        rows.forEach(function (r, ri) {
          h += '<div class="tr" style="border-top:1px solid var(--line)">';
          r.forEach(function (v, ci) {
            var key = ri + ":" + ci;
            h += '<button type="button" class="dc' + (ci === 0 ? " first" : "") + (sel === key ? " on" : "") + '" data-k="' + key + '">' + v + "</button>";
          });
          h += "</div>";
        });
        h += "</div>";
        root.innerHTML = h;
        root.querySelectorAll(".dc").forEach(function (b) {
          b.addEventListener("click", function () { var k = b.getAttribute("data-k"); sel = sel === k ? "" : k; paint(); });
        });
      }
      paint();
    },
    TreeView: function (card, demo) {
      var root = demo.querySelector("#tv");
      if (!root) return;
      var tree = [{ n: "src", c: [{ n: "components", c: [{ n: "button.ts" }, { n: "card.ts" }] }, { n: "styles", c: [{ n: "tokens.css" }] }] }, { n: "docs", c: [{ n: "readme.md" }] }];
      var open = { src: true, components: true }, sel = "";
      function paint() {
        var h = "";
        function walk(nodes, depth) {
          nodes.forEach(function (node) {
            var leaf = !node.c || !node.c.length;
            var isOpen = !!open[node.n];
            h += '<div class="tvr' + (sel === node.n ? " on" : "") + '" data-n="' + node.n + '" style="padding-left:' + (12 + depth * 16) + 'px">' +
              (leaf ? '<span class="tvleaf">' + I("file") + '</span>' : '<button type="button" class="tvc" data-t="' + node.n + '" aria-label="' + (isOpen ? "Collapse " : "Expand ") + node.n + '">' + (isOpen ? I("chevronDown") : I("chevronRight")) + "</button>") +
              node.n + "</div>";
            if (!leaf && isOpen) walk(node.c, depth + 1);
          });
        }
        walk(tree, 0);
        root.innerHTML = h;
        root.querySelectorAll(".tvc").forEach(function (b) {
          b.addEventListener("click", function (e) { e.stopPropagation(); var n = b.getAttribute("data-t"); open[n] = !open[n]; paint(); });
        });
        root.querySelectorAll(".tvr").forEach(function (row) {
          row.addEventListener("click", function () { sel = row.getAttribute("data-n"); paint(); });
        });
      }
      paint();
    },
    MarkdownView: function (card, demo) {
      var link = demo.querySelector("#mdlink");
      if (link) link.addEventListener("click", function (e) { e.preventDefault(); toast("Link: full changelog"); });
    },
    SegmentedToggle: function (card, demo) {
      var buttons = Array.prototype.slice.call(demo.querySelectorAll("#sgt button"));
      buttons.forEach(function (b) {
        b.addEventListener("click", function () {
          buttons.forEach(function (x) { x.classList.remove("on"); x.setAttribute("aria-selected", "false"); });
          b.classList.add("on");
          b.setAttribute("aria-selected", "true");
        });
      });
    },
    ScrollableTabs: function (card, demo) {
      var root = demo.querySelector("#sct");
      if (!root) return;
      var tabs = [["All", ""], ["Surfaces", "14"], ["Controls", "18"], ["Navigation", "9"], ["Content", "16"], ["Media", "12"], ["Data", "11"], ["Charts", "4"], ["Overlays", "10"], ["Forms", "8"]];
      var sel = 0;
      function paint() {
        root.innerHTML = tabs.map(function (t, i) {
          return '<button type="button" class="' + (i === sel ? "on" : "") + '" data-i="' + i + '" aria-selected="' + (i === sel) + '"><span>' + t[0] + (t[1] ? " <b>" + t[1] + "</b>" : "") + '</span><span class="ul"></span></button>';
        }).join("");
        root.querySelectorAll("button").forEach(function (b) {
          b.addEventListener("click", function () {
            sel = Number(b.getAttribute("data-i"));
            paint();
            var active = root.querySelector('[data-i="' + sel + '"]');
            if (active && active.scrollIntoView) active.scrollIntoView({ inline: "center", block: "nearest", behavior: "smooth" });
          });
        });
      }
      paint();
    },
    SafeAreaInset: function (card, demo) {
      var btn = demo.querySelector("#saidel");
      if (!btn) return;
      btn.addEventListener("click", function () {
        toast("Deleted 3 items");
        var span = demo.querySelector(".saibar span");
        if (span) span.textContent = "0 items selected";
      });
    },
    Select: function (card, demo) {
      var trigger = demo.querySelector("#seltrigger");
      var menu = demo.querySelector("#selmenu");
      var value = demo.querySelector("#selvalue");
      var err = demo.querySelector("#selerr");
      if (!trigger || !menu || !value) return;
      var opts = Array.prototype.slice.call(menu.querySelectorAll(".sel-opt"));
      trigger.addEventListener("click", function () {
        menu.hidden = !menu.hidden;
        trigger.setAttribute("aria-expanded", String(!menu.hidden));
      });
      opts.forEach(function (b) {
        b.addEventListener("click", function () {
          opts.forEach(function (x) { x.classList.remove("on"); x.setAttribute("aria-selected", "false"); });
          b.classList.add("on");
          b.setAttribute("aria-selected", "true");
          value.textContent = b.textContent.trim();
          menu.hidden = true;
          trigger.setAttribute("aria-expanded", "false");
          if (err) err.hidden = true;
        });
      });
    },
    PasswordField: function (card, demo) {
      var input = demo.querySelector("#nx-pw-input");
      var eye = demo.querySelector('[data-nx="pw-eye"]');
      if (!input || !eye) return;
      eye.addEventListener("click", function () {
        var show = input.type === "password";
        input.type = show ? "text" : "password";
        eye.setAttribute("aria-pressed", String(show));
        eye.setAttribute("aria-label", show ? "Hide password" : "Show password");
        eye.innerHTML = show ? I("visibilityOff") : I("visibility");
      });
    },
    PhoneInput: function (card, demo) {
      var input = demo.querySelector("#nx-phone");
      var code = demo.querySelector('[data-nx="phone-code"]');
      var note = demo.querySelector('[data-nx="phone-note"]');
      if (!input || !code) return;
      var codes = [["+1", "United States"], ["+44", "United Kingdom"], ["+234", "Nigeria"]];
      var idx = 0;
      function format(v) {
        var d = v.replace(/\D/g, "").slice(0, 10);
        if (d.length > 6) return "(" + d.slice(0, 3) + ") " + d.slice(3, 6) + "-" + d.slice(6);
        if (d.length > 3) return "(" + d.slice(0, 3) + ") " + d.slice(3);
        if (d.length > 0) return "(" + d;
        return "";
      }
      code.addEventListener("click", function () {
        idx = (idx + 1) % codes.length;
        code.innerHTML = codes[idx][0] + " " + I("chevronDown");
        code.setAttribute("aria-label", "Country code " + codes[idx][0]);
        if (note) note.textContent = codes[idx][1] + " · tap the code to change";
      });
      input.addEventListener("input", function () { input.value = format(input.value); });
    },
    CurrencyField: function (card, demo) {
      var input = demo.querySelector("#nx-amt");
      if (!input) return;
      input.addEventListener("input", function () {
        input.value = input.value.replace(/[^0-9.]/g, "").replace(/(\..*)\./g, "$1");
      });
      input.addEventListener("blur", function () {
        var n = parseFloat(input.value);
        input.value = isNaN(n) ? "0.00" : n.toFixed(2);
      });
    },
    UnitField: function (card, demo) {
      var input = demo.querySelector("#nx-unitval");
      var btn = demo.querySelector('[data-nx="unitbtn"]');
      if (!input || !btn) return;
      var unit = "kg";
      btn.addEventListener("click", function () {
        var n = parseFloat(input.value) || 0;
        if (unit === "kg") { unit = "lb"; input.value = (n * 2.20462).toFixed(1); }
        else { unit = "kg"; input.value = (n / 2.20462).toFixed(1); }
        btn.innerHTML = unit + " " + I("chevronDown");
        btn.setAttribute("aria-label", "Unit " + unit);
      });
    },
    RangeSlider: function (card, demo) {
      var lo = demo.querySelector("#nx-rlo");
      var hi = demo.querySelector("#nx-rhi");
      var fill = demo.querySelector('[data-nx="rangefill"]');
      var out = demo.querySelector('[data-nx="rangeval"]');
      if (!lo || !hi || !fill || !out) return;
      function draw() {
        var a = parseInt(lo.value, 10), b = parseInt(hi.value, 10);
        if (a > b - 5) {
          if (document.activeElement === lo) { a = Math.max(0, b - 5); lo.value = a; }
          else { b = Math.min(100, a + 5); hi.value = b; }
        }
        fill.style.left = a + "%";
        fill.style.right = (100 - b) + "%";
        out.textContent = "$" + a + " – $" + b;
      }
      lo.addEventListener("input", draw);
      hi.addEventListener("input", draw);
      draw();
    },
    Combobox: function (card, demo) {
      var input = demo.querySelector("#nx-combo");
      var menu = demo.querySelector('[data-nx="combo-menu"]');
      var toggle = demo.querySelector('[data-nx="combo-toggle"]');
      var note = demo.querySelector('[data-nx="combo-note"]');
      if (!input || !menu || !toggle) return;
      var opts = Array.prototype.slice.call(menu.querySelectorAll(".nx-option"));
      function filter() {
        var q = input.value.trim().toLowerCase(), shown = 0;
        opts.forEach(function (b) {
          var match = !q || b.textContent.toLowerCase().indexOf(q) !== -1;
          b.hidden = !match;
          if (match) shown += 1;
        });
        if (note) note.textContent = q ? (shown ? shown + " match" + (shown === 1 ? "" : "es") : "No matches") : opts.length + " options";
      }
      function open(v) {
        menu.hidden = !v;
        toggle.setAttribute("aria-expanded", String(v));
        toggle.setAttribute("aria-label", v ? "Hide options" : "Show options");
        toggle.innerHTML = v ? I("chevronUp") : I("chevronDown");
      }
      input.addEventListener("input", function () { filter(); open(true); });
      input.addEventListener("focus", function () { filter(); open(true); });
      toggle.addEventListener("click", function () { filter(); open(menu.hidden); });
      opts.forEach(function (b) {
        b.addEventListener("click", function () {
          input.value = b.getAttribute("data-val") || b.textContent;
          filter();
          open(false);
          input.focus();
        });
      });
      filter();
      open(false);
    },
    MultiSelectList: function (card, demo) {
      var rows = Array.prototype.slice.call(demo.querySelectorAll(".nx-checkrow"));
      var count = demo.querySelector('[data-nx="ms-count"]');
      function sync() {
        var n = 0;
        rows.forEach(function (r) {
          var on = r.getAttribute("aria-pressed") === "true";
          r.classList.toggle("on", on);
          r.querySelector(".nx-box").innerHTML = on ? I("check") : "";
          if (on) n += 1;
        });
        if (count) count.textContent = n + " of " + rows.length + " selected";
      }
      rows.forEach(function (r) {
        r.addEventListener("click", function () {
          r.setAttribute("aria-pressed", r.getAttribute("aria-pressed") === "true" ? "false" : "true");
          sync();
        });
      });
      sync();
    },
    WeekStrip: function (card, demo) {
      var days = Array.prototype.slice.call(demo.querySelectorAll(".nx-day"));
      days.forEach(function (d) {
        d.addEventListener("click", function () {
          days.forEach(function (x) { x.classList.remove("on"); x.setAttribute("aria-pressed", "false"); });
          d.classList.add("on");
          d.setAttribute("aria-pressed", "true");
        });
      });
    },
    ReactionBar: function (card, demo) {
      var btns = Array.prototype.slice.call(demo.querySelectorAll(".nx-emoji"));
      var note = demo.querySelector('[data-nx="rebar-note"]');
      btns.forEach(function (b) {
        b.addEventListener("click", function () {
          var on = b.getAttribute("aria-pressed") !== "true";
          btns.forEach(function (x) { x.setAttribute("aria-pressed", "false"); });
          if (on) b.setAttribute("aria-pressed", "true");
          if (note) note.textContent = on ? "Reacted: " + b.getAttribute("aria-label") : "Tap a reaction";
        });
      });
    },
    MessageReactions: function (card, demo) {
      var chips = Array.prototype.slice.call(demo.querySelectorAll(".nx-rchip"));
      chips.forEach(function (chip) {
        chip.addEventListener("click", function () {
          var on = chip.getAttribute("aria-pressed") !== "true";
          var count = chip.querySelector('[data-nx="rcount"]');
          var n = parseInt(count.textContent, 10) || 0;
          chip.setAttribute("aria-pressed", String(on));
          chip.classList.toggle("on", on);
          count.textContent = String(Math.max(0, n + (on ? 1 : -1)));
        });
      });
    },
    AttachmentTile: function (card, demo) {
      var tile = demo.querySelector('[data-nx="attach"]');
      var btn = demo.querySelector('[data-nx="attach-remove"]');
      if (!tile || !btn) return;
      btn.addEventListener("click", function () {
        tile.remove();
        toast("Attachment removed");
      });
    },
    VoiceNoteBubble: function (card, demo) {
      var btn = demo.querySelector('[data-nx="vplay"]');
      var bars = Array.prototype.slice.call(demo.querySelectorAll('[data-nx="wave"] i'));
      var dur = demo.querySelector('[data-nx="vdur"]');
      if (!btn || !bars.length) return;
      var playing = false, step = 0, timer = null;
      function paint() {
        bars.forEach(function (b, i) { b.classList.toggle("on", i <= step); });
      }
      function stop() {
        playing = false;
        clearInterval(timer);
        timer = null;
        btn.innerHTML = I("play");
        btn.setAttribute("aria-pressed", "false");
        btn.setAttribute("aria-label", "Play voice message");
      }
      btn.addEventListener("click", function () {
        if (playing) {
          clearInterval(timer);
          timer = null;
          playing = false;
          btn.innerHTML = I("play");
          btn.setAttribute("aria-pressed", "false");
          btn.setAttribute("aria-label", "Play voice message");
          return;
        }
        playing = true;
        btn.innerHTML = I("pause");
        btn.setAttribute("aria-pressed", "true");
        btn.setAttribute("aria-label", "Pause voice message");
        timer = setInterval(function () {
          step += 1;
          if (step >= bars.length) {
            stop();
            step = 0;
            paint();
            if (dur) dur.textContent = "0:24";
            return;
          }
          paint();
          var left = Math.max(0, Math.round(24 - 24 * (step / bars.length)));
          if (dur) dur.textContent = "0:" + ("0" + left).slice(-2);
        }, 300);
        paint();
      });
    },
    LinkPreviewCard: function (card, demo) {
      var link = demo.querySelector(".nx-link");
      if (!link) return;
      link.addEventListener("click", function () { toast("Opening example.com"); });
    },
    ChatListItem: function (card, demo) {
      var rows = Array.prototype.slice.call(demo.querySelectorAll(".nx-chatrow"));
      rows.forEach(function (r) {
        r.addEventListener("click", function () {
          rows.forEach(function (x) { x.classList.remove("on"); x.setAttribute("aria-pressed", "false"); });
          r.classList.add("on");
          r.setAttribute("aria-pressed", "true");
          var badge = r.querySelector('[data-nx="unread"]');
          if (badge) badge.remove();
        });
      });
    },
    PhotoCarousel: function (card, demo) {
      var wrap = demo.querySelector('[data-nx="carousel"]');
      var counter = demo.querySelector('[data-nx="counter"]');
      var dots = Array.prototype.slice.call(demo.querySelectorAll('[data-nx="dots"] i'));
      var prev = demo.querySelector('[data-nx="carprev"]');
      var next = demo.querySelector('[data-nx="carnext"]');
      if (!wrap || !counter) return;
      var i = 0, total = 3;
      function draw() {
        wrap.setAttribute("data-i", String(i));
        counter.textContent = (i + 1) + " / " + total;
        dots.forEach(function (d, k) { d.classList.toggle("on", k === i); });
      }
      if (prev) prev.addEventListener("click", function () { i = (i - 1 + total) % total; draw(); });
      if (next) next.addEventListener("click", function () { i = (i + 1) % total; draw(); });
      draw();
    },
    BarChart: function (card, demo) {
      var bars = Array.prototype.slice.call(demo.querySelectorAll('[data-nx="bar"]'));
      var note = demo.querySelector('[data-nx="barnote"]');
      bars.forEach(function (b) {
        b.addEventListener("click", function () {
          bars.forEach(function (x) { x.classList.remove("on"); });
          b.classList.add("on");
          if (note) note.textContent = b.getAttribute("aria-label");
        });
      });
    },
    GoalRing: function (card, demo) {
      var ring = demo.querySelector('[data-nx="goalring"]');
      var val = demo.querySelector('[data-nx="goalval"]');
      var up = demo.querySelector('[data-nx="goalup"]');
      var dn = demo.querySelector('[data-nx="goaldn"]');
      if (!ring || !val) return;
      var p = 68;
      function draw() {
        ring.style.setProperty("--p", String(p));
        val.innerHTML = p >= 100 ? I("check") : p + "%";
      }
      if (up) up.addEventListener("click", function () { p = Math.min(100, p + 8); draw(); });
      if (dn) dn.addEventListener("click", function () { p = Math.max(0, p - 8); draw(); });
      draw();
    },
    OrderStatusTracker: function (card, demo) {
      var steps = Array.prototype.slice.call(demo.querySelectorAll(".nx-tstep"));
      var note = demo.querySelector('[data-nx="trackernote"]');
      var btn = demo.querySelector('[data-nx="tadvance"]');
      if (!steps.length || !btn) return;
      var cur = 1;
      function draw() {
        steps.forEach(function (s, i) {
          s.classList.toggle("done", i < cur);
          s.classList.toggle("active", i === cur);
          s.classList.remove("failed");
          var mark = s.querySelector("i");
          mark.innerHTML = i <= cur ? (i < cur ? I("check") : String(i + 1)) : String(i + 1);
        });
        if (note) note.textContent = "Step " + (cur + 1) + " of " + steps.length + ": " + steps[cur].querySelector("small").textContent;
        btn.disabled = cur >= steps.length - 1;
      }
      btn.addEventListener("click", function () {
        if (cur < steps.length - 1) { cur += 1; draw(); }
      });
      draw();
    },
    SettingsRow: function (card, demo) {
      var sw = demo.querySelector(".nx-switch");
      if (!sw) return;
      sw.addEventListener("click", function () {
        var on = sw.getAttribute("aria-checked") !== "true";
        sw.setAttribute("aria-checked", String(on));
        sw.classList.toggle("on", on);
      });
    },
    ErrorState: function (card, demo) {
      var btn = demo.querySelector('[data-nx="retry"]');
      if (!btn) return;
      btn.addEventListener("click", function () {
        if (btn.disabled) return;
        btn.disabled = true;
        var old = btn.textContent;
        btn.textContent = "Retrying…";
        setTimeout(function () {
          btn.disabled = false;
          btn.textContent = old;
          toast("Feed reloaded");
        }, 900);
      });
    },
    RetryBanner: function (card, demo) {
      var banner = demo.querySelector('[data-nx="banner"]');
      var retry = demo.querySelector('[data-nx="bretry"]');
      var dismiss = demo.querySelector('[data-nx="bdismiss"]');
      if (!banner || !retry) return;
      retry.addEventListener("click", function () {
        if (retry.disabled) return;
        retry.disabled = true;
        var old = retry.textContent;
        retry.textContent = "Retrying…";
        setTimeout(function () {
          retry.disabled = false;
          retry.textContent = old;
          toast("Sync resumed");
        }, 900);
      });
      if (dismiss) dismiss.addEventListener("click", function () { banner.hidden = true; });
    },
    ConnectivityPill: function (card, demo) {
      var pill = demo.querySelector('[data-nx="conn"]');
      if (!pill) return;
      var states = ["online", "weak", "offline"];
      var labels = { online: "Online", weak: "Weak signal", offline: "Offline" };
      var i = 0;
      pill.addEventListener("click", function () {
        i = (i + 1) % states.length;
        var s = states[i];
        pill.setAttribute("data-state", s);
        pill.setAttribute("aria-label", "Connection status: " + labels[s]);
        pill.querySelector("span").textContent = labels[s];
      });
    },
    LiveDot: function (card, demo) {
      var wrap = demo.querySelector('[data-nx="live"]');
      var btn = demo.querySelector('[data-nx="livetoggle"]');
      if (!wrap || !btn) return;
      var on = true;
      btn.addEventListener("click", function () {
        on = !on;
        wrap.classList.toggle("paused", !on);
        wrap.querySelector("span").textContent = on ? "LIVE" : "PAUSED";
        btn.textContent = on ? "Pause" : "Play";
        btn.setAttribute("aria-pressed", String(on));
      });
    },
    WizardHeader: function (card, demo) {
      var back = demo.querySelector('[data-nx="wback"]');
      var close = demo.querySelector('[data-nx="wclose"]');
      var step = demo.querySelector('[data-nx="wstep"]');
      var title = demo.querySelector('[data-nx="wtitle"]');
      var bars = Array.prototype.slice.call(demo.querySelectorAll('[data-nx="wbars"] i'));
      if (!back || !step || !title) return;
      var titles = ["Account", "Shipping address", "Payment", "Review"];
      var cur = 1;
      function draw() {
        step.textContent = "STEP " + (cur + 1) + " OF " + titles.length;
        title.textContent = titles[cur];
        bars.forEach(function (b, i) { b.classList.toggle("on", i <= cur); });
      }
      back.addEventListener("click", function () {
        cur = (cur - 1 + titles.length) % titles.length;
        draw();
      });
      if (close) close.addEventListener("click", function () { toast("Wizard closed"); });
      draw();
    },
    TimerRing: function (card, demo) {
      var btn = demo.querySelector('[data-nx="tplay"]');
      var time = demo.querySelector('[data-nx="ttime"]');
      var arc = demo.querySelector('[data-nx="tarc"]');
      if (!btn || !time || !arc) return;
      var total = 25 * 60, left = total, running = false, timer = null;
      var circ = 2 * Math.PI * 52;
      function draw() {
        var m = Math.floor(left / 60), s = left % 60;
        time.textContent = m + ":" + ("0" + s).slice(-2);
        var frac = left / total;
        arc.setAttribute("stroke-dasharray", circ.toFixed(1));
        arc.setAttribute("stroke-dashoffset", (circ * (1 - frac)).toFixed(1));
      }
      function stop() {
        running = false;
        clearInterval(timer);
        timer = null;
        btn.innerHTML = I("play");
        btn.setAttribute("aria-label", "Start timer");
      }
      btn.addEventListener("click", function () {
        if (running) { stop(); return; }
        if (left <= 0) left = total;
        running = true;
        btn.innerHTML = I("pause");
        btn.setAttribute("aria-label", "Pause timer");
        timer = setInterval(function () {
          left -= 1;
          if (left <= 0) { left = 0; draw(); stop(); return; }
          draw();
        }, 1000);
        draw();
      });
      draw();
    }
  };

  // Breadcrumb re-wiring helper (declared after use is fine at call time).
  function wireCrumbs(crumbs) {
    crumbs.querySelectorAll("button").forEach(function (b) {
      if (b._wired) return;
      b._wired = true;
      b.addEventListener("click", function () {
        var cur = crumbs.querySelector(".cur");
        if (!cur) return;
        var span = document.createElement("span");
        span.className = "cur";
        span.setAttribute("aria-current", "page");
        span.textContent = b.textContent.trim();
        var btn = document.createElement("button");
        btn.type = "button";
        btn.textContent = cur.textContent.trim();
        b.replaceWith(span);
        cur.replaceWith(btn);
        wireCrumbs(crumbs);
      });
    });
  }

  // Override Breadcrumb entry to use the shared re-wiring helper.
  HANDLERS.Breadcrumb = function (card, demo) {
    var crumbs = demo.querySelector(".crumbs");
    if (crumbs) wireCrumbs(crumbs);
  };

HANDLERS.DateRangePicker = function (card, demo) {
      var days = Array.prototype.slice.call(demo.querySelectorAll('[data-g3="drp-day"]'));
      var summary = demo.querySelector('[data-g3="drp-summary"]');
      var start = null, end = null;
      function draw() {
        days.forEach(function (d) {
          var n = Number(d.textContent);
          var sel = n === start || n === end;
          var mid = start !== null && end !== null && n > start && n < end;
          d.classList.toggle("on", sel);
          d.classList.toggle("mid", mid);
          d.setAttribute("aria-pressed", String(sel));
        });
        if (summary) {
          summary.textContent = start === null ? "Select a start date" : (end === null ? "Jan " + start + " – …" : "Jan " + start + " – " + end);
        }
      }
      days.forEach(function (d) {
        d.addEventListener("click", function () {
          var n = Number(d.textContent);
          if (start !== null && end === null && n !== start) {
            end = Math.max(start, n);
            start = Math.min(start, n);
          } else {
            start = n;
            end = null;
          }
          draw();
        });
      });
      demo.querySelectorAll('[data-g3="drp-preset"]').forEach(function (b) {
        b.addEventListener("click", function () {
          start = 1;
          end = Number(b.getAttribute("data-days"));
          draw();
        });
      });
      draw();
    };
HANDLERS.FilterBar = function (card, demo) {
      var chips = Array.prototype.slice.call(demo.querySelectorAll('[data-g3="filterbar-chip"]'));
      chips.forEach(function (c) {
        c.addEventListener("click", function () {
          chips.forEach(function (o) {
            var on = o === c;
            o.classList.toggle("on", on);
            o.setAttribute("aria-pressed", String(on));
          });
        });
      });
    };
HANDLERS.SortMenu = function (card, demo) {
      var toggle = demo.querySelector('[data-g3="sm-toggle"]');
      var menu = demo.querySelector('[data-g3="sm-menu"]');
      var opts = Array.prototype.slice.call(demo.querySelectorAll('[data-g3="sm-opt"]'));
      var dir = demo.querySelector('[data-g3="sm-dir"]');
      if (!toggle || !menu || !dir) return;
      var asc = true;
      toggle.addEventListener("click", function () {
        menu.hidden = !menu.hidden;
        toggle.setAttribute("aria-expanded", String(!menu.hidden));
      });
      opts.forEach(function (o) {
        o.addEventListener("click", function () {
          opts.forEach(function (x) {
            x.classList.remove("on");
            x.textContent = x.textContent.replace(/\s+/g, " ").trim();
          });
          o.classList.add("on");
          var label = o.textContent.trim();
          o.innerHTML = label + ' <span aria-hidden="true">' + I("check") + "</span>";
          toggle.innerHTML = "Sort · " + label + " " + I("chevronDown");
          menu.hidden = true;
          toggle.setAttribute("aria-expanded", "false");
        });
      });
      dir.addEventListener("click", function () {
        asc = !asc;
        dir.innerHTML = (asc ? I("arrowUp") : I("arrowDown")) + (asc ? " Ascending" : " Descending");
      });
    };
HANDLERS.SortableChipRow = function (card, demo) {
      var chips = Array.prototype.slice.call(demo.querySelectorAll('[data-g3="sc-chip"]'));
      var dragIndex = null;
      chips.forEach(function (c, i) {
        c.addEventListener("click", function () {
          chips.forEach(function (o) { o.classList.remove("on"); o.setAttribute("aria-pressed", "false"); });
          c.classList.add("on");
          c.setAttribute("aria-pressed", "true");
        });
        c.addEventListener("dragstart", function (e) {
          dragIndex = i;
          if (e.dataTransfer) e.dataTransfer.effectAllowed = "move";
        });
        c.addEventListener("dragover", function (e) { e.preventDefault(); });
        c.addEventListener("drop", function (e) {
          e.preventDefault();
          if (dragIndex === null || dragIndex === i) return;
          var parent = c.parentNode;
          if (dragIndex < i) parent.insertBefore(chips[dragIndex], c.nextSibling);
          else parent.insertBefore(chips[dragIndex], c);
          dragIndex = null;
          toast("Reordered");
        });
        c.addEventListener("dragend", function () { dragIndex = null; });
      });
    };
HANDLERS.SearchSuggestionRow = function (card, demo) {
      var input = demo.querySelector("#g3-ss-input");
      var rows = Array.prototype.slice.call(demo.querySelectorAll('[data-g3="ssr-row"]'));
      if (!input) return;
      rows.forEach(function (row) {
        row.addEventListener("click", function () {
          input.value = row.getAttribute("data-value") || row.textContent.trim();
          toast("Searching " + input.value);
        });
      });
    };
HANDLERS.StickyHeader = function (card, demo) {
      var stage = demo.querySelector('[data-g3="stick-stage"]');
      var head = demo.querySelector('[data-g3="stick-head"]');
      var list = demo.querySelector('[data-g3="stick-list"]');
      var action = demo.querySelector('[data-g3="stick-action"]');
      if (stage && head && list) {
        list.addEventListener("scroll", function () {
          head.classList.toggle("condensed", list.scrollTop > 16);
        });
      }
      if (action) action.addEventListener("click", function () { toast("Filter activity"); });
    };
HANDLERS.GroupedList = function (card, demo) {
      var rows = Array.prototype.slice.call(demo.querySelectorAll('[data-g3="gl-row"]'));
      rows.forEach(function (r) {
        r.addEventListener("click", function () {
          rows.forEach(function (o) {
            var on = o === r;
            o.classList.toggle("on", on);
            o.setAttribute("aria-pressed", String(on));
            var mark = o.lastElementChild;
            if (mark) mark.innerHTML = on ? I("check") : I("chevronRight");
          });
        });
      });
    };
HANDLERS.SectionFooter = function (card, demo) {
      var text = demo.querySelector('[data-g3="sf-text"]');
      var toggle = demo.querySelector('[data-g3="sf-toggle"]');
      var action = demo.querySelector('[data-g3="sf-action"]');
      if (action) action.addEventListener("click", function () { toast("Opens the help article"); });
      if (text && toggle) {
        var err = false;
        toggle.addEventListener("click", function () {
          err = !err;
          text.classList.toggle("g3-err", err);
          text.textContent = err ? "This field is required." : "Used to personalise your feed.";
          toggle.textContent = err ? "Show note" : "Show error";
        });
      }
    };
HANDLERS.Footnote = function (card, demo) {
      var link = demo.querySelector('[data-g3="fn-link"]');
      if (link) link.addEventListener("click", function () { toast("Opening terms"); });
    };
HANDLERS.ToolbarBar = function (card, demo) {
      var back = demo.querySelector('[data-g3="tb-back"]');
      var acts = Array.prototype.slice.call(demo.querySelectorAll('[data-g3="tb-act"]'));
      if (back) back.addEventListener("click", function () { toast("Back"); });
      acts.forEach(function (a) {
        a.addEventListener("click", function () { toast(a.textContent.trim()); });
      });
    };
HANDLERS.BottomActionBar = function (card, demo) {
      var primary = demo.querySelector('[data-g3="bb-primary"]');
      var secondary = demo.querySelector('[data-g3="bb-secondary"]');
      if (secondary) secondary.addEventListener("click", function () { toast("Skipped"); });
      if (!primary) return;
      primary.addEventListener("click", function () {
        if (primary.disabled) return;
        primary.disabled = true;
        primary.textContent = "Working…";
        setTimeout(function () {
          primary.disabled = false;
          primary.textContent = "Continue";
          toast("Saved");
        }, 900);
      });
    };
HANDLERS.ProductCard = function (card, demo) {
      var add = demo.querySelector('[data-g3="pc-add"]');
      if (!add) return;
      var added = false;
      add.addEventListener("click", function () {
        added = !added;
        add.innerHTML = added ? "Added " + I("check") : "Add to cart";
        add.classList.toggle("primary", !added);
        toast(added ? "Added to cart" : "Removed from cart");
      });
    };
HANDLERS.CartLine = function (card, demo) {
      var qtyEl = demo.querySelector('[data-g3="cl-qty"]');
      var priceEl = demo.querySelector('[data-g3="cl-price"]');
      var line = demo.querySelector('[data-g3="cl-line"]');
      var inc = demo.querySelector('[data-g3="cl-inc"]');
      var dec = demo.querySelector('[data-g3="cl-dec"]');
      var remove = demo.querySelector('[data-g3="cl-remove"]');
      if (!qtyEl || !priceEl || !line) return;
      var qty = 1, unit = 48;
      function draw() {
        qtyEl.textContent = String(qty);
        priceEl.textContent = "$" + (unit * qty).toFixed(2);
        if (dec) dec.disabled = qty <= 1;
      }
      if (inc) inc.addEventListener("click", function () { qty = Math.min(99, qty + 1); draw(); });
      if (dec) dec.addEventListener("click", function () { qty = Math.max(1, qty - 1); draw(); });
      if (remove) remove.addEventListener("click", function () {
        line.hidden = true;
        toast("Removed from cart");
      });
      draw();
    };
HANDLERS.CouponField = function (card, demo) {
      var input = demo.querySelector("#g3-coupon-code");
      var apply = demo.querySelector('[data-g3="cp-apply"]');
      var msg = demo.querySelector('[data-g3="cp-msg"]');
      if (!input || !apply || !msg) return;
      input.addEventListener("input", function () {
        apply.disabled = input.value.trim().length === 0;
      });
      apply.addEventListener("click", function () {
        var code = input.value.trim().toUpperCase();
        if (code === "GLAE10") {
          msg.textContent = "10% off applied at checkout.";
          msg.classList.remove("g3-err");
          msg.classList.add("g3-ok");
          toast("Code applied");
        } else {
          msg.textContent = "That code isn't valid or has expired.";
          msg.classList.remove("g3-ok");
          msg.classList.add("g3-err");
        }
      });
    };
HANDLERS.PaymentMethodRow = function (card, demo) {
      var rows = Array.prototype.slice.call(demo.querySelectorAll('[data-g3="pm-row"]'));
      rows.forEach(function (r) {
        r.addEventListener("click", function () {
          if (r.disabled) return;
          rows.forEach(function (o) {
            var on = o === r;
            o.classList.toggle("on", on);
            o.setAttribute("aria-pressed", String(on));
          });
          toast("Payment method selected");
        });
      });
    };
HANDLERS.ReceiptCard = function (card, demo) {
      var share = demo.querySelector('[data-g3="rc-share"]');
      if (share) share.addEventListener("click", function () { toast("Receipt shared"); });
    };
HANDLERS.PlanCard = function (card, demo) {
      var btn = demo.querySelector('[data-g3="pl-select"]');
      if (!btn) return;
      var on = false;
      btn.addEventListener("click", function () {
        on = !on;
        btn.innerHTML = on ? "Selected " + I("check") : "Choose Pro";
        btn.classList.toggle("primary", !on);
        toast(on ? "Pro selected" : "Pro deselected");
      });
    };
HANDLERS.SubscriptionRow = function (card, demo) {
      var manage = demo.querySelector('[data-g3="sr-manage"]');
      var pill = demo.querySelector('[data-g3="sr-status"]');
      var detail = demo.querySelector('[data-g3="sr-detail"]');
      if (!manage || !pill || !detail) return;
      var active = true;
      manage.addEventListener("click", function () {
        active = !active;
        pill.textContent = active ? "ACTIVE" : "CANCELLED";
        pill.classList.toggle("danger", !active);
        detail.textContent = active ? "Renews Jan 12 · $4.99 / month" : "Ends Feb 12 · no further charges";
        toast(active ? "Subscription resumed" : "Subscription cancelled");
      });
    };
HANDLERS.UsageCard = function (card, demo) {
      var fill = demo.querySelector('[data-g3="us-fill"]');
      var amt = demo.querySelector('[data-g3="us-amt"]');
      var pct = demo.querySelector('[data-g3="us-pct"]');
      var add = demo.querySelector('[data-g3="us-add"]');
      var upgrade = demo.querySelector('[data-g3="us-upgrade"]');
      if (!fill || !amt || !pct) return;
      var used = 6.4, limit = 10;
      function draw() {
        var f = Math.min(1, used / limit);
        fill.style.width = (f * 100).toFixed(1) + "%";
        amt.textContent = used.toFixed(1) + " / " + limit.toFixed(1) + " GB";
        pct.textContent = Math.round(f * 100) + "% used" + (f >= 0.9 ? " · almost full" : "");
        pct.classList.toggle("g3-err", f >= 0.9);
      }
      if (add) add.addEventListener("click", function () { used = Math.min(limit, used + 1); draw(); });
      if (upgrade) upgrade.addEventListener("click", function () { toast("Upgrade options"); });
      draw();
    };
HANDLERS.ReviewCard = function (card, demo) {
      var btn = demo.querySelector('[data-g3="rv-helpful"]');
      var count = demo.querySelector('[data-g3="rv-count"]');
      if (!btn || !count) return;
      var n = 12, on = false;
      btn.addEventListener("click", function () {
        on = !on;
        n += on ? 1 : -1;
        count.textContent = String(n);
        btn.classList.toggle("primary", on);
        btn.setAttribute("aria-pressed", String(on));
      });
    };
HANDLERS.StarSummary = function (card, demo) {
      if (!demo.querySelector(".g3-stars")) return;
    };
HANDLERS.NewsCard = function (card, demo) {
      var btn = demo.querySelector('[data-g3="nc-bookmark"]');
      if (!btn) return;
      var saved = false;
      btn.addEventListener("click", function () {
        saved = !saved;
        btn.innerHTML = saved ? I("bookmark") : I("bookmarkBorder");
        btn.setAttribute("aria-pressed", String(saved));
        btn.setAttribute("aria-label", saved ? "Remove bookmark" : "Bookmark article");
        toast(saved ? "Bookmarked" : "Bookmark removed");
      });
    };
HANDLERS.EventCard = function (card, demo) {
      var btn = demo.querySelector('[data-g3="ev-rsvp"]');
      var count = demo.querySelector('[data-g3="ev-count"]');
      if (!btn || !count) return;
      var on = false, base = 48;
      btn.addEventListener("click", function () {
        on = !on;
        btn.innerHTML = on ? "Going " + I("check") : "RSVP";
        btn.classList.toggle("primary", !on);
        count.textContent = String(base + (on ? 1 : 0));
        toast(on ? "You're going" : "RSVP cancelled");
      });
    };
HANDLERS.LeaderboardRow = function (card, demo) {
      if (!demo.querySelector(".g3-lb")) return;
    };
HANDLERS.ContactCard = function (card, demo) {
      var toggle = demo.querySelector('[data-g3="cc-toggle"]');
      var details = demo.querySelector('[data-g3="cc-details"]');
      var email = demo.querySelector('[data-g3="cc-email"]');
      var call = demo.querySelector('[data-g3="cc-call"]');
      if (toggle && details) {
        var open = false;
        toggle.addEventListener("click", function () {
          open = !open;
          details.hidden = !open;
          toggle.innerHTML = open ? I("chevronUp") : I("chevronDown");
          toggle.setAttribute("aria-expanded", String(open));
          toggle.setAttribute("aria-label", open ? "Hide details" : "Show details");
        });
      }
      if (email) email.addEventListener("click", function () { toast("Email opened"); });
      if (call) call.addEventListener("click", function () { toast("Calling…"); });
    };
HANDLERS.PersonRow = function (card, demo) {
      var rows = Array.prototype.slice.call(demo.querySelectorAll('[data-g3="pr-row"]'));
      rows.forEach(function (r) {
        r.addEventListener("click", function (ev) {
          if (ev.target.closest("button")) return;
          r.classList.toggle("on");
        });
      });
      demo.querySelectorAll('[data-g3="pr-follow"]').forEach(function (b) {
        b.addEventListener("click", function () {
          var following = b.textContent.trim() === "Following";
          b.textContent = following ? "Follow" : "Following";
          b.classList.toggle("primary", !following);
        });
      });
    };
HANDLERS.QuoteBlock = function (card, demo) {
      var cite = demo.querySelector('[data-g3="qb-cite"]');
      if (!cite) return;
      cite.addEventListener("click", function () {
        cite.textContent = "Copied";
        toast("Quote copied");
        setTimeout(function () { cite.textContent = "Copy quote"; }, 1400);
      });
    };
HANDLERS.InfoPanel = function (card, demo) {
      var panel = demo.querySelector('[data-g3="ip-panel"]');
      var dismiss = demo.querySelector('[data-g3="ip-dismiss"]');
      var show = demo.querySelector('[data-g3="ip-show"]');
      var action = demo.querySelector('[data-g3="ip-action"]');
      if (action) action.addEventListener("click", function () { toast("Billing settings"); });
      if (!panel || !dismiss || !show) return;
      dismiss.addEventListener("click", function () {
        panel.hidden = true;
        show.hidden = false;
      });
      show.addEventListener("click", function () {
        panel.hidden = false;
        show.hidden = true;
      });
    };
HANDLERS.LoadingOverlay = function (card, demo) {
      var box = demo.querySelector('[data-g3="lo-box"]');
      var cancel = demo.querySelector('[data-g3="lo-cancel"]');
      var show = demo.querySelector('[data-g3="lo-show"]');
      if (!box || !cancel || !show) return;
      cancel.addEventListener("click", function () {
        box.hidden = true;
        show.hidden = false;
        toast("Upload cancelled");
      });
      show.addEventListener("click", function () {
        box.hidden = false;
        show.hidden = true;
      });
    };
HANDLERS.ProgressSteps = function (card, demo) {
      var steps = Array.prototype.slice.call(demo.querySelectorAll(".g3-step"));
      var lines = Array.prototype.slice.call(demo.querySelectorAll(".g3-stepline"));
      var next = demo.querySelector('[data-g3="ps-next"]');
      var fail = demo.querySelector('[data-g3="ps-fail"]');
      var cur = 1;
      function draw() {
        steps.forEach(function (s, i) {
          var dot = s.querySelector(".g3-stepdot");
          s.classList.toggle("done", i < cur);
          s.classList.toggle("current", i === cur);
          dot.innerHTML = i < cur ? I("check") : String(i + 1);
        });
        lines.forEach(function (l, i) { l.classList.toggle("on", i < cur); });
      }
      if (next) next.addEventListener("click", function () { cur = (cur + 1) % steps.length; draw(); });
      if (fail) fail.addEventListener("click", function () {
        var s = steps[cur];
        s.classList.toggle("err");
        toast(s.classList.contains("err") ? "Payment failed" : "Error cleared");
      });
      draw();
    };

HANDLERS.ShareSheet = function (card, demo) {
      var targets = Array.prototype.slice.call(demo.querySelectorAll('[data-g3="ss-target"]'));
      var status = demo.querySelector('[data-g3="ss-status"]');
      var copy = demo.querySelector('[data-g3="ss-copy"]');
      var cancel = demo.querySelector('[data-g3="ss-cancel"]');
      targets.forEach(function (t) {
        t.addEventListener("click", function () {
          targets.forEach(function (o) { o.classList.toggle("on", o === t); });
          if (status) status.textContent = "Shared to " + t.getAttribute("data-label");
        });
      });
      if (copy) copy.addEventListener("click", function () {
        if (status) status.textContent = "Link copied";
        toast("Link copied");
      });
      if (cancel) cancel.addEventListener("click", function () {
        targets.forEach(function (o) { o.classList.remove("on"); });
        if (status) status.textContent = "Cancelled";
      });
    };
HANDLERS.Lightbox = function (card, demo) {
      var stage = demo.querySelector('[data-g3="lb-stage"]');
      var glyph = demo.querySelector('[data-g3="lb-glyph"]');
      var count = demo.querySelector('[data-g3="lb-count"]');
      var prev = demo.querySelector('[data-g3="lb-prev"]');
      var next = demo.querySelector('[data-g3="lb-next"]');
      var close = demo.querySelector('[data-g3="lb-close"]');
      var reopen = demo.querySelector('[data-g3="lb-reopen"]');
      var glyphs = ["image", "camera", "videocam"], i = 0;
      function draw() {
        if (glyph) glyph.innerHTML = I(glyphs[i % glyphs.length]);
        if (count) count.textContent = (i + 1) + " / 3";
      }
      if (prev) prev.addEventListener("click", function () { i = (i + 2) % 3; draw(); });
      if (next) next.addEventListener("click", function () { i = (i + 1) % 3; draw(); });
      if (close && stage && reopen) close.addEventListener("click", function () { stage.hidden = true; reopen.hidden = false; });
      if (reopen && stage) reopen.addEventListener("click", function () { stage.hidden = false; reopen.hidden = true; });
      draw();
    };
HANDLERS.StoryViewer = function (card, demo) {
      var bars = Array.prototype.slice.call(demo.querySelectorAll('[data-g3="sv-bars"] i'));
      var cap = demo.querySelector('[data-g3="sv-caption"]');
      var pause = demo.querySelector('[data-g3="sv-pause"]');
      var next = demo.querySelector('[data-g3="sv-next"]');
      var close = demo.querySelector('[data-g3="sv-close"]');
      var caps = ["Morning light", "Studio desk", "New components"], i = 0, paused = false;
      function draw() {
        bars.forEach(function (b, n) { b.classList.toggle("on", n < i); });
        if (cap) cap.textContent = i >= caps.length ? "Story ended" : caps[i];
        if (pause) pause.textContent = paused ? "Play" : "Pause";
        if (next) next.disabled = i >= caps.length;
      }
      if (pause) pause.addEventListener("click", function () { paused = !paused; draw(); });
      if (next) next.addEventListener("click", function () { if (!paused && i < caps.length) { i += 1; draw(); } });
      if (close) close.addEventListener("click", function () { i = caps.length; draw(); });
      draw();
    };
HANDLERS.StickerPicker = function (card, demo) {
      var tabs = Array.prototype.slice.call(demo.querySelectorAll('[data-g3="sp-tab"]'));
      var cells = Array.prototype.slice.call(demo.querySelectorAll('[data-g3="sp-cell"]'));
      var status = demo.querySelector('[data-g3="sp-status"]');
      tabs.forEach(function (t) {
        t.addEventListener("click", function () {
          tabs.forEach(function (o) { o.classList.toggle("on", o === t); });
          if (status) status.textContent = t.textContent + " stickers";
        });
      });
      cells.forEach(function (c) {
        c.addEventListener("click", function () {
          cells.forEach(function (o) { o.classList.toggle("on", o === c); });
          if (status) status.textContent = "Selected: " + c.textContent;
        });
      });
    };
HANDLERS.ImageCropper = function (card, demo) {
      var frame = demo.querySelector('[data-g3="ic-frame"]');
      var chips = Array.prototype.slice.call(demo.querySelectorAll('[data-g3="ic-aspect"]'));
      var rotate = demo.querySelector('[data-g3="ic-rotate"]');
      var reset = demo.querySelector('[data-g3="ic-reset"]');
      var turned = false;
      function apply() {
        if (!frame) return;
        frame.style.transform = turned ? "rotate(90deg)" : "none";
      }
      chips.forEach(function (c) {
        c.addEventListener("click", function () {
          chips.forEach(function (o) { o.classList.toggle("on", o === c); });
          if (frame) frame.style.aspectRatio = c.getAttribute("data-ratio");
        });
      });
      if (rotate) rotate.addEventListener("click", function () { turned = !turned; apply(); });
      if (reset) reset.addEventListener("click", function () {
        turned = false;
        chips.forEach(function (o, n) { o.classList.toggle("on", n === 0); });
        if (frame) frame.style.aspectRatio = "1";
        apply();
      });
      apply();
    };
HANDLERS.MediaMosaic = function (card, demo) {
      var tiles = Array.prototype.slice.call(demo.querySelectorAll('[data-g3="mm-tile"]'));
      var status = demo.querySelector('[data-g3="mm-status"]');
      tiles.forEach(function (t) {
        t.addEventListener("click", function () {
          tiles.forEach(function (o) { o.classList.toggle("on", o === t); });
          if (status) status.textContent = "Tile " + t.textContent + " selected";
        });
      });
    };
HANDLERS.Flashcard = function (card, demo) {
      var tag = demo.querySelector('[data-g3="fc-tag"]');
      var text = demo.querySelector('[data-g3="fc-text"]');
      var reveal = demo.querySelector('[data-g3="fc-reveal"]');
      var actions = demo.querySelector('[data-g3="fc-actions"]');
      var again = demo.querySelector('[data-g3="fc-again"]');
      var know = demo.querySelector('[data-g3="fc-know"]');
      var q = "What does GLÆ stand for?", a = "A black-and-white Liquid Glass component library for SwiftUI and Compose.";
      function show(rev) {
        if (tag) tag.textContent = rev ? "ANSWER" : "QUESTION";
        if (text) text.textContent = rev ? a : q;
        if (reveal) reveal.hidden = rev;
        if (actions) actions.hidden = !rev;
        if (know) know.textContent = "Got it";
      }
      if (reveal) reveal.addEventListener("click", function () { show(true); });
      if (again) again.addEventListener("click", function () { show(false); });
      if (know) know.addEventListener("click", function () { know.innerHTML = "Got it " + I("check"); });
    };
HANDLERS.PollCard = function (card, demo) {
      var opts = Array.prototype.slice.call(demo.querySelectorAll('[data-g3="pc-opt"]'));
      var total = demo.querySelector('[data-g3="pc-total"]');
      var undo = demo.querySelector('[data-g3="pc-undo"]');
      var picked = -1;
      function votes() {
        return opts.map(function (o, n) { return Number(o.getAttribute("data-votes")) + (picked === n ? 1 : 0); });
      }
      function draw() {
        var v = votes(), sum = v.reduce(function (a, b) { return a + b; }, 0) || 1;
        opts.forEach(function (o, n) {
          var fill = o.querySelector(".g4-poll-fill"), pct = o.querySelector(".g4-poll-pct");
          o.classList.toggle("on", picked === n);
          if (picked >= 0) {
            if (fill) fill.style.width = (v[n] / sum * 100) + "%";
            if (pct) pct.textContent = Math.round(v[n] / sum * 100) + "%";
          } else {
            if (fill) fill.style.width = "0";
            if (pct) pct.textContent = "";
          }
        });
        if (total) total.textContent = (picked >= 0 ? "Thanks for voting · " : "") + sum + " votes";
        if (undo) undo.hidden = picked < 0;
      }
      opts.forEach(function (o, n) {
        o.addEventListener("click", function () { if (picked < 0) { picked = n; draw(); } });
      });
      if (undo) undo.addEventListener("click", function () { picked = -1; draw(); });
      draw();
    };
HANDLERS.QuizCard = function (card, demo) {
      var opts = Array.prototype.slice.call(demo.querySelectorAll('[data-g3="qc-opt"]'));
      var fb = demo.querySelector('[data-g3="qc-fb"]');
      var check = demo.querySelector('[data-g3="qc-check"]');
      var retry = demo.querySelector('[data-g3="qc-retry"]');
      var correct = 1, picked = -1, checked = false;
      function draw() {
        opts.forEach(function (o, n) {
          o.classList.toggle("on", picked === n);
          o.classList.toggle("ok", checked && n === correct);
          o.classList.toggle("bad", checked && picked === n && n !== correct);
          o.disabled = checked;
        });
        if (fb) {
          fb.hidden = !checked;
          fb.textContent = checked ? (picked === correct ? "Correct — nice work" : "Not quite — the answer is Toast") : "";
          fb.classList.toggle("g3-err", checked && picked !== correct);
        }
        if (check) check.hidden = checked;
        if (retry) retry.hidden = !checked;
      }
      opts.forEach(function (o, n) { o.addEventListener("click", function () { if (!checked) { picked = n; draw(); } }); });
      if (check) check.addEventListener("click", function () { if (picked >= 0) { checked = true; draw(); } });
      if (retry) retry.addEventListener("click", function () { picked = -1; checked = false; draw(); });
      draw();
    };
HANDLERS.RatingPrompt = function (card, demo) {
      var stars = Array.prototype.slice.call(demo.querySelectorAll('[data-g3="rp-star"]'));
      var q = demo.querySelector('[data-g3="rp-q"]');
      var submit = demo.querySelector('[data-g3="rp-submit"]');
      var later = demo.querySelector('[data-g3="rp-later"]');
      var rating = 0;
      function draw() {
        stars.forEach(function (s, n) { s.innerHTML = n < rating ? I("star") : I("starOutline"); s.classList.toggle("on", n < rating); });
        if (submit) submit.disabled = rating === 0;
      }
      stars.forEach(function (s, n) {
        s.addEventListener("click", function () { rating = n + 1; draw(); });
      });
      if (submit) submit.addEventListener("click", function () {
        if (!rating) return;
        if (q) q.textContent = "Thanks for rating " + rating + " of 5";
        stars.forEach(function (s) { s.hidden = true; });
        submit.hidden = true;
        if (later) later.hidden = true;
      });
      if (later) later.addEventListener("click", function () {
        if (q) q.textContent = "Prompt dismissed";
        stars.forEach(function (s) { s.hidden = true; });
        if (submit) submit.hidden = true;
        later.hidden = true;
      });
      draw();
    };
HANDLERS.SurveyScale = function (card, demo) {
      var cells = Array.prototype.slice.call(demo.querySelectorAll('[data-g3="ss2-cell"]'));
      var status = demo.querySelector('[data-g3="ss2-status"]');
      var skip = demo.querySelector('[data-g3="ss2-skip"]');
      var q = demo.querySelector('[data-g3="ss2-q"]');
      var row = demo.querySelector('[data-g3="ss2-row"]');
      cells.forEach(function (c) {
        c.addEventListener("click", function () {
          cells.forEach(function (o) { o.classList.toggle("on", o === c); });
          if (status) status.textContent = "Selected " + c.textContent + " of 5";
        });
      });
      if (skip) skip.addEventListener("click", function () {
        if (q) q.textContent = "Question skipped";
        if (row) row.hidden = true;
        skip.hidden = true;
        if (status) status.textContent = "";
      });
    };
HANDLERS.FeedbackForm = function (card, demo) {
      var cats = Array.prototype.slice.call(demo.querySelectorAll('[data-g3="ff-cat"]'));
      var msg = demo.querySelector('[data-g3="ff-msg"]');
      var count = demo.querySelector('[data-g3="ff-count"]');
      var err = demo.querySelector('[data-g3="ff-err"]');
      var send = demo.querySelector('[data-g3="ff-send"]');
      var limit = 120;
      cats.forEach(function (c) {
        c.addEventListener("click", function () { cats.forEach(function (o) { o.classList.toggle("on", o === c); }); });
      });
      function draw() {
        var n = msg ? msg.value.length : 0;
        if (count) count.textContent = n + " / " + limit;
        if (err) err.hidden = n > 0;
        if (send) send.disabled = n === 0;
      }
      if (msg) msg.addEventListener("input", function () {
        if (msg.value.length > limit) msg.value = msg.value.slice(0, limit);
        draw();
      });
      if (send) send.addEventListener("click", function () {
        if (!msg || !msg.value.trim()) { draw(); return; }
        toast("Feedback sent");
        if (msg) msg.disabled = true;
        if (send) { send.innerHTML = "Sent " + I("check"); send.disabled = true; }
      });
      draw();
    };
HANDLERS.FormErrorSummary = function (card, demo) {
      var rows = Array.prototype.slice.call(demo.querySelectorAll('[data-g3="fe-fix"]'));
      var title = demo.querySelector('[data-g3="fe-title"]');
      var list = demo.querySelector('[data-g3="fe-list"]');
      var dismiss = demo.querySelector('[data-g3="fe-dismiss"]');
      function draw() {
        var left = rows.filter(function (b) { return !b.disabled; }).length;
        if (title && list && !list.hidden) title.textContent = left === 0 ? "All errors resolved" : left + " fields need attention";
      }
      rows.forEach(function (b) {
        b.addEventListener("click", function () {
          var row = b.closest ? b.closest(".g4-fe-row") : null;
          if (row) row.classList.add("done");
          var small = row ? row.querySelector("small") : null;
          if (small) small.style.textDecoration = "line-through";
          b.innerHTML = I("check");
          b.disabled = true;
          draw();
        });
      });
      if (dismiss) dismiss.addEventListener("click", function () {
        if (list) list.hidden = true;
        if (title) title.textContent = "Errors dismissed";
        dismiss.hidden = true;
      });
      draw();
    };
HANDLERS.UpdatePrompt = function (card, demo) {
      var btn = demo.querySelector('[data-g3="up-update"]');
      var later = demo.querySelector('[data-g3="up-later"]');
      var bar = demo.querySelector('[data-g3="up-bar"]');
      var notes = demo.querySelector(".g4-up-notes");
      var head = demo.querySelector(".g4-update .g3-col");
      if (later) later.addEventListener("click", function () {
        if (notes) notes.hidden = true;
        if (bar) bar.hidden = true;
        if (btn) btn.hidden = true;
        later.hidden = true;
        if (head) head.innerHTML = "<b>Update postponed</b>";
      });
      if (btn) btn.addEventListener("click", function () {
        if (bar) bar.hidden = false;
        btn.textContent = "Downloading…";
        btn.disabled = true;
        setTimeout(function () { btn.innerHTML = "Update ready " + I("check"); toast("Update ready"); }, 700);
      });
    };
HANDLERS.PaywallSheet = function (card, demo) {
      var plans = Array.prototype.slice.call(demo.querySelectorAll('[data-g3="pw-plan"]'));
      var price = demo.querySelector('[data-g3="pw-price"]');
      var start = demo.querySelector('[data-g3="pw-start"]');
      var restore = demo.querySelector('[data-g3="pw-restore"]');
      var title = demo.querySelector('[data-g3="pw-title"]');
      plans.forEach(function (p) {
        p.addEventListener("click", function () {
          plans.forEach(function (o) { o.classList.toggle("on", o === p); });
          if (price) price.textContent = p.getAttribute("data-price");
        });
      });
      if (restore) restore.addEventListener("click", function () { toast("Purchases restored"); });
      if (start) start.addEventListener("click", function () {
        var active = plans.filter(function (p) { return p.classList.contains("on"); })[0];
        if (title) title.textContent = "Trial started — " + (active ? active.textContent.toLowerCase() : "annual") + " plan";
        plans.forEach(function (p) { p.hidden = true; });
        if (price) price.hidden = true;
        start.hidden = true;
        if (restore) restore.hidden = true;
      });
    };
HANDLERS.PaywallBanner = function (card, demo) {
      var box = demo.querySelector('[data-g3="pb-box"]');
      var upgrade = demo.querySelector('[data-g3="pb-upgrade"]');
      var dismiss = demo.querySelector('[data-g3="pb-dismiss"]');
      var show = demo.querySelector('[data-g3="pb-show"]');
      if (upgrade) upgrade.addEventListener("click", function () { toast("Upgrade sheet opened"); });
      if (dismiss && box && show) dismiss.addEventListener("click", function () { box.hidden = true; show.hidden = false; });
      if (show && box) show.addEventListener("click", function () { box.hidden = false; show.hidden = true; });
    };
HANDLERS.ComparisonTable = function (card, demo) {
      var plans = Array.prototype.slice.call(demo.querySelectorAll('[data-g3="ct-plan"]'));
      var cells = Array.prototype.slice.call(demo.querySelectorAll('.g4-cmp-cell'));
      plans.forEach(function (p, n) {
        p.addEventListener("click", function () {
          plans.forEach(function (o, i) { o.classList.toggle("on", i === n); });
          cells.forEach(function (c, i) {
            var col = i % plans.length;
            c.classList.toggle("on", col === n);
          });
        });
      });
    };
HANDLERS.MapPreviewCard = function (card, demo) {
      var frame = demo.querySelector('[data-g3="mp-frame"]');
      var more = demo.querySelector('[data-g3="mp-more"]');
      var dir = demo.querySelector('[data-g3="mp-dir"]');
      if (dir) dir.addEventListener("click", function () { toast("Opening directions"); });
      if (more && frame) more.addEventListener("click", function () {
        var on = frame.classList.toggle("tall");
        more.textContent = on ? "Less" : "Details";
      });
    };
HANDLERS.TrackingCard = function (card, demo) {
      var dots = Array.prototype.slice.call(demo.querySelectorAll(".g4-track-dot"));
      var eta = demo.querySelector('[data-g3="tc-eta"]');
      var pill = demo.querySelector('[data-g3="tc-pill"]');
      var adv = demo.querySelector('[data-g3="tc-advance"]');
      var cur = 2;
      function draw() {
        dots.forEach(function (d, n) { d.classList.toggle("on", n <= cur); });
        var done = cur >= dots.length - 1;
        if (eta) eta.textContent = done ? "Delivered" : "Arrives tomorrow by 6 pm";
        if (pill) { pill.textContent = done ? "DELIVERED" : "IN TRANSIT"; pill.classList.toggle("accent", done); }
        if (adv) adv.hidden = done;
      }
      if (adv) adv.addEventListener("click", function () { cur = Math.min(cur + 1, dots.length - 1); draw(); });
      draw();
    };
HANDLERS.TripCard = function (card, demo) {
      var details = demo.querySelector('[data-g3="tr-details"]');
      var more = demo.querySelector('[data-g3="tr-more"]');
      if (!details || !more) return;
      more.addEventListener("click", function () {
        details.hidden = !details.hidden;
        more.textContent = details.hidden ? "Show details" : "Hide details";
      });
    };
HANDLERS.NoteEditor = function (card, demo) {
      var body = demo.querySelector('[data-g3="ne-body"]');
      var count = demo.querySelector('[data-g3="ne-count"]');
      var saved = demo.querySelector('[data-g3="ne-saved"]');
      var save = demo.querySelector('[data-g3="ne-save"]');
      var discard = demo.querySelector('[data-g3="ne-discard"]');
      function draw() {
        if (!body || !count) return;
        var text = body.value.trim();
        var words = text.length ? text.split(/\s+/).length : 0;
        count.textContent = words + " words · " + body.value.length + " characters";
        if (save) save.disabled = body.value.length === 0;
        if (saved) saved.hidden = true;
      }
      if (body) body.addEventListener("input", draw);
      if (save) save.addEventListener("click", function () { if (saved) saved.hidden = false; });
      if (discard) discard.addEventListener("click", function () {
        if (body) body.value = "";
        if (saved) saved.hidden = true;
        draw();
      });
      draw();
    };
HANDLERS.TaskRow = function (card, demo) {
      var checks = Array.prototype.slice.call(demo.querySelectorAll('[data-g3="tr-check"]'));
      checks.forEach(function (b) {
        b.addEventListener("click", function () {
          var on = !b.classList.contains("on");
          b.classList.toggle("on", on);
          b.innerHTML = on ? I("checkCircle") : I("radioOutline");
          var row = b.parentNode;
          var title = row ? row.querySelector("b") : null;
          if (title) title.classList.toggle("done", on);
        });
      });
    };
HANDLERS.ReminderRow = function (card, demo) {
      var toggles = Array.prototype.slice.call(demo.querySelectorAll('[data-g3="rr-toggle"]'));
      toggles.forEach(function (t) {
        t.addEventListener("click", function () {
          var on = t.classList.toggle("on");
          t.setAttribute("aria-pressed", String(on));
        });
      });
    };
HANDLERS.FolderRow = function (card, demo) {
      var head = demo.querySelector('[data-g3="fr-toggle"]');
      var kids = demo.querySelector('[data-g3="fr-kids"]');
      var chev = demo.querySelector(".g4-folder-chev");
      if (!head || !kids) return;
      head.addEventListener("click", function () {
        kids.hidden = !kids.hidden;
        head.setAttribute("aria-expanded", String(!kids.hidden));
        if (chev) chev.innerHTML = kids.hidden ? I("chevronRight") : I("chevronDown");
      });
    };
HANDLERS.FileCard = function (card, demo) {
      var rows = Array.prototype.slice.call(demo.querySelectorAll('[data-g3="fc-file"]'));
      rows.forEach(function (r) {
        r.addEventListener("click", function () {
          var on = !r.classList.contains("on");
          r.classList.toggle("on", on);
          r.setAttribute("aria-pressed", String(on));
          var radio = r.querySelector(".g4-file-radio");
          if (radio) radio.innerHTML = on ? I("record") : I("radioOutline");
        });
      });
    };
HANDLERS.UploadProgress = function (card, demo) {
      var pause = demo.querySelector('[data-g3="up-pause"]');
      var cancel = demo.querySelector('[data-g3="up-cancel"]');
      var pct = demo.querySelector('[data-g3="up-pct"]');
      var pctEl = demo.querySelector('[data-g3="up-pct"]');
      var bar = demo.querySelector('[data-g3="up-progress"] i');
      var name = demo.querySelector(".g4-upload b");
      var paused = false;
      if (pause) pause.addEventListener("click", function () {
        paused = !paused;
        pause.textContent = paused ? "Resume" : "Pause";
        if (pctEl) pctEl.textContent = paused ? "Paused" : "62%";
      });
      if (cancel) cancel.addEventListener("click", function () {
        if (name) name.textContent = "Upload cancelled";
        if (pct) pct.hidden = true;
        if (bar) bar.style.width = "0";
        cancel.hidden = true;
        if (pause) { pause.textContent = "Retry"; pause.hidden = false; }
        toast("Upload cancelled");
      });
    };
HANDLERS.StopwatchDisplay = function (card, demo) {
      var time = demo.querySelector('[data-g3="sw-time"]');
      var toggle = demo.querySelector('[data-g3="sw-toggle"]');
      var lapB = demo.querySelector('[data-g3="sw-lap"]');
      var reset = demo.querySelector('[data-g3="sw-reset"]');
      var laps = demo.querySelector('[data-g3="sw-laps"]');
      var elapsed = 0, running = false, timer = null, lapTimes = [];
      function fmt(s) {
        var t = Math.round(s * 10);
        var m = Math.floor(t / 600), sec = Math.floor((t % 600) / 10);
        return ("0" + m).slice(-2) + ":" + ("0" + sec).slice(-2) + "." + (t % 10);
      }
      function draw() {
        if (time) time.textContent = fmt(elapsed);
        if (toggle) toggle.textContent = running ? "Stop" : (elapsed > 0 ? "Resume" : "Start");
        if (lapB) lapB.disabled = !running;
        if (reset) reset.disabled = elapsed === 0;
        if (laps) {
          laps.hidden = lapTimes.length === 0;
          laps.innerHTML = "";
          lapTimes.forEach(function (t, i) {
            var li = document.createElement("li");
            li.textContent = "Lap " + (lapTimes.length - i) + " · " + t;
            laps.appendChild(li);
          });
        }
      }
      if (toggle) toggle.addEventListener("click", function () {
        running = !running;
        clearInterval(timer);
        if (running) timer = setInterval(function () { elapsed += 0.1; draw(); }, 100);
        draw();
      });
      if (lapB) lapB.addEventListener("click", function () { if (running) { lapTimes.unshift(fmt(elapsed)); draw(); } });
      if (reset) reset.addEventListener("click", function () {
        running = false;
        clearInterval(timer);
        elapsed = 0;
        lapTimes = [];
        draw();
      });
      draw();
    };
HANDLERS.DragReorderList = function (card, demo) {
      var list = demo.querySelector('[data-g3="dragreorderlist"]');
      function rows() { return Array.prototype.slice.call(demo.querySelectorAll('[data-g3="dr-row"]')); }
      function wire() {
        var all = rows();
        all.forEach(function (r, i) {
          var up = r.querySelector('[data-g3="dr-up"]');
          var down = r.querySelector('[data-g3="dr-down"]');
          if (up) { up.disabled = i === 0; up.onclick = function () { if (i > 0) { list.insertBefore(r, all[i - 1]); wire(); } }; }
          if (down) { down.disabled = i === all.length - 1; down.onclick = function () { if (i < all.length - 1) { list.insertBefore(all[i + 1], r); wire(); } }; }
        });
      }
      wire();
    };
HANDLERS.FloatingPanel = function (card, demo) {
      var toggle = demo.querySelector('[data-g3="fp-toggle"]');
      var body = demo.querySelector('[data-g3="fp-body"]');
      if (!toggle || !body) return;
      toggle.addEventListener("click", function () {
        body.hidden = !body.hidden;
        toggle.innerHTML = body.hidden ? I("chevronUp") : I("chevronDown");
        toggle.setAttribute("aria-expanded", String(!body.hidden));
      });
    };
HANDLERS.KeyboardShortcutSheet = function (card, demo) {
      var tabs = Array.prototype.slice.call(demo.querySelectorAll('[data-g3="ks-tab"]'));
      var general = demo.querySelector('[data-g3="ks-general"]');
      var editing = demo.querySelector('[data-g3="ks-editing"]');
      tabs.forEach(function (t, n) {
        t.addEventListener("click", function () {
          tabs.forEach(function (o, i) { o.classList.toggle("on", i === n); });
          if (general) general.hidden = n !== 0;
          if (editing) editing.hidden = n !== 1;
        });
      });
    };
HANDLERS.BalanceCard = function (card, demo) {
      var eye = demo.querySelector('[data-g3="bc-eye"]');
      var amount = demo.querySelector('[data-g3="bc-amount"]');
      if (!eye || !amount) return;
      var hidden = false;
      eye.addEventListener("click", function () {
        hidden = !hidden;
        amount.textContent = hidden ? "••••••" : "$4,280.50";
        eye.innerHTML = I(hidden ? "visibilityOff" : "visibility");
        eye.setAttribute("aria-label", hidden ? "Show balance" : "Hide balance");
        eye.setAttribute("aria-pressed", String(hidden));
      });
    };

HANDLERS.TransactionRow = function (card, demo) {
      var rows = Array.prototype.slice.call(demo.querySelectorAll('[data-g3="tx-row"]'));
      rows.forEach(function (r) {
        r.addEventListener("click", function () {
          var on = r.getAttribute("aria-pressed") !== "true";
          rows.forEach(function (x) { x.classList.remove("on"); x.setAttribute("aria-pressed", "false"); });
          r.classList.toggle("on", on);
          r.setAttribute("aria-pressed", String(on));
          if (on) toast("Selected " + (r.querySelector("b") ? r.querySelector("b").textContent : "row"));
        });
      });
    };

HANDLERS.CurrencyPicker = function (card, demo) {
      var toggle = demo.querySelector('[data-g3="cp-toggle"]');
      var list = demo.querySelector('[data-g3="cp-list"]');
      var selected = demo.querySelector('[data-g3="cp-selected"]');
      var chev = demo.querySelector(".g5-cur-chev");
      var opts = Array.prototype.slice.call(demo.querySelectorAll('[data-g3="cp-opt"]'));
      if (!toggle || !list) return;
      toggle.addEventListener("click", function () {
        list.hidden = !list.hidden;
        toggle.setAttribute("aria-expanded", String(!list.hidden));
        if (chev) chev.innerHTML = I(list.hidden ? "chevronUpDown" : "chevronUp");
      });
      opts.forEach(function (o) {
        o.addEventListener("click", function () {
          opts.forEach(function (x) {
            x.classList.remove("on");
            var ck = x.querySelector(".gl-ico.check");
            if (ck) ck.remove();
          });
          o.classList.add("on");
          var mark = document.createElement("span");
          mark.className = "gl-ico check";
          mark.innerHTML = I("check");
          o.appendChild(mark.firstChild);
          if (selected) selected.textContent = o.getAttribute("data-label");
          list.hidden = true;
          toggle.setAttribute("aria-expanded", "false");
          if (chev) chev.innerHTML = I("chevronUpDown");
        });
      });
    };

HANDLERS.ExchangeRateRow = function (card, demo) {
      var swap = demo.querySelector('[data-g3="er-swap"]');
      var pair = demo.querySelector('[data-g3="er-pair"]');
      var rate = demo.querySelector('[data-g3="er-rate"]');
      if (!swap || !pair || !rate) return;
      var swapped = false;
      swap.addEventListener("click", function () {
        swapped = !swapped;
        pair.textContent = swapped ? "EUR / USD" : "USD / EUR";
        rate.textContent = swapped ? "1 EUR = 1.09 USD" : "1 USD = 0.92 EUR";
        swap.setAttribute("aria-label", swapped ? "Swap to USD to EUR" : "Swap to EUR to USD");
        swap.classList.toggle("on", swapped);
      });
    };

HANDLERS.AssetRow = function (card, demo) {
      var rows = Array.prototype.slice.call(demo.querySelectorAll('[data-g3="ar-row"]'));
      rows.forEach(function (r) {
        r.addEventListener("click", function () {
          var on = r.getAttribute("aria-pressed") !== "true";
          rows.forEach(function (x) { x.classList.remove("on"); x.setAttribute("aria-pressed", "false"); });
          r.classList.toggle("on", on);
          r.setAttribute("aria-pressed", String(on));
        });
      });
    };

HANDLERS.StoreCard = function (card, demo) {
      var rows = Array.prototype.slice.call(demo.querySelectorAll('[data-g3="sc-row"]'));
      rows.forEach(function (r) {
        r.addEventListener("click", function () {
          var on = r.getAttribute("aria-pressed") !== "true";
          rows.forEach(function (x) { x.classList.remove("on"); x.setAttribute("aria-pressed", "false"); });
          r.classList.toggle("on", on);
          r.setAttribute("aria-pressed", String(on));
        });
      });
    };

HANDLERS.DealBadge = function (card, demo) {
      var badges = Array.prototype.slice.call(demo.querySelectorAll('[data-g3="db-badge"]'));
      badges.forEach(function (b) {
        b.addEventListener("click", function () { toast(b.textContent.trim()); });
      });
    };

HANDLERS.WishlistButton = function (card, demo) {
      var buttons = Array.prototype.slice.call(demo.querySelectorAll('[data-g3="wb-btn"]'));
      buttons.forEach(function (b) {
        b.addEventListener("click", function () {
          var on = b.getAttribute("aria-pressed") !== "true";
          b.classList.toggle("on", on);
          b.setAttribute("aria-pressed", String(on));
          b.setAttribute("aria-label", on ? "Remove from wishlist" : "Save to wishlist");
          b.innerHTML = I(on ? "favorite" : "favoriteBorder");
          toast(on ? "Saved to wishlist" : "Removed from wishlist");
        });
      });
    };

HANDLERS.SizeSelector = function (card, demo) {
      var chips = Array.prototype.slice.call(demo.querySelectorAll('[data-g3="ss-chip"]'));
      chips.forEach(function (c) {
        c.setAttribute("aria-pressed", String(c.classList.contains("on")));
        if (c.disabled) return;
        c.addEventListener("click", function () {
          chips.forEach(function (x) { x.classList.remove("on"); x.setAttribute("aria-pressed", "false"); });
          c.classList.add("on");
          c.setAttribute("aria-pressed", "true");
        });
      });
    };

HANDLERS.OrderItemRow = function (card, demo) {
      var rows = Array.prototype.slice.call(demo.querySelectorAll('[data-g3="oi-row"]'));
      rows.forEach(function (r) {
        r.addEventListener("click", function () {
          var on = r.getAttribute("aria-pressed") !== "true";
          r.classList.toggle("on", on);
          r.setAttribute("aria-pressed", String(on));
        });
      });
    };

HANDLERS.FollowButton = function (card, demo) {
      var btn = demo.querySelector('[data-g3="fb-btn"]');
      if (!btn) return;
      var on = false;
      var label = btn.querySelector("span");
      function draw() {
        btn.classList.toggle("on", on);
        btn.setAttribute("aria-pressed", String(on));
        btn.setAttribute("aria-label", on ? "Following GLÆ Studio, tap to unfollow" : "Follow GLÆ Studio");
        if (label) label.textContent = on ? "Following" : "Follow";
        var icon = btn.querySelector(".gl-ico");
        if (icon) icon.outerHTML = I(on ? "check" : "personAdd");
      }
      btn.addEventListener("click", function () { on = !on; draw(); });
      draw();
    };

HANDLERS.CommentItem = function (card, demo) {
      var like = demo.querySelector('[data-g3="ci-like"]');
      var count = demo.querySelector('[data-g3="ci-count"]');
      var reply = demo.querySelector('[data-g3="ci-reply"]');
      var status = demo.querySelector('[data-g3="ci-status"]');
      var liked = false, n = 3;
      if (like) like.addEventListener("click", function () {
        liked = !liked;
        n += liked ? 1 : -1;
        if (count) count.textContent = String(n);
        like.classList.toggle("on", liked);
        like.setAttribute("aria-pressed", String(liked));
        like.setAttribute("aria-label", (liked ? "Unlike" : "Like") + " comment, " + n + " likes");
        var icon = like.querySelector(".gl-ico");
        if (icon) icon.outerHTML = I(liked ? "favorite" : "favoriteBorder");
      });
      if (reply && status) reply.addEventListener("click", function () {
        status.hidden = false;
        status.textContent = "Replying to Ada";
      });
    };

HANDLERS.MentionChip = function (card, demo) {
      var chips = Array.prototype.slice.call(demo.querySelectorAll('[data-g3="mc-chip"]'));
      chips.forEach(function (c) {
        c.addEventListener("click", function () {
          var on = !c.classList.contains("on");
          c.classList.toggle("on", on);
          c.setAttribute("aria-pressed", String(on));
          toast(on ? "Mentioned " + c.querySelector("span").textContent : "Removed mention");
        });
      });
    };

HANDLERS.HashtagChip = function (card, demo) {
      var chips = Array.prototype.slice.call(demo.querySelectorAll('[data-g3="hc-chip"]'));
      chips.forEach(function (c) {
        c.addEventListener("click", function () {
          var on = !c.classList.contains("on");
          c.classList.toggle("on", on);
          c.setAttribute("aria-pressed", String(on));
        });
      });
    };



HANDLERS.CallControls = function (card, demo) {
      var toggles = Array.prototype.slice.call(demo.querySelectorAll('[data-g3="cc-toggle"]'));
      var end = demo.querySelector('[data-g3="cc-end"]');
      var status = demo.querySelector('[data-g3="cc-status"]');
      toggles.forEach(function (b) {
        b.addEventListener("click", function () {
          var on = b.getAttribute("aria-pressed") !== "true";
          b.classList.toggle("on", on);
          b.setAttribute("aria-pressed", String(on));
          b.innerHTML = I(on ? b.getAttribute("data-on-icon") : b.getAttribute("data-off-icon"));
        });
      });
      if (end && status) end.addEventListener("click", function () {
        status.hidden = false;
        status.textContent = "Call ended";
        toast("Call ended");
      });
    };

HANDLERS.CallParticipantTile = function (card, demo) {
      var tiles = Array.prototype.slice.call(demo.querySelectorAll('[data-g3="pt-tile"]'));
      tiles.forEach(function (t) {
        t.addEventListener("click", function () {
          var muted = !t.classList.contains("muted");
          t.classList.toggle("muted", muted);
          var mic = t.querySelector(".g5-part-mic");
          if (mic) {
            mic.classList.toggle("muted", muted);
            mic.innerHTML = I(muted ? "micOff" : "mic");
          }
          var name = t.querySelector("b").textContent;
          t.setAttribute("aria-pressed", String(muted));
          t.setAttribute("aria-label", name + (muted ? ", muted" : ", unmuted"));
        });
      });
    };

HANDLERS.RecordingIndicator = function (card, demo) {
      var toggle = demo.querySelector('[data-g3="ri-toggle"]');
      var state = demo.querySelector('[data-g3="ri-state"]');
      var time = demo.querySelector('[data-g3="ri-time"]');
      if (!toggle || !state || !time) return;
      var secs = 12, on = true, timer = null;
      function fmt(s) { return ("0" + Math.floor(s / 60)).slice(-2) + ":" + ("0" + (s % 60)).slice(-2); }
      function draw() {
        time.textContent = fmt(secs);
        state.textContent = on ? "Recording" : "Paused";
        toggle.innerHTML = I(on ? "stop" : "record");
        toggle.setAttribute("aria-label", on ? "Stop recording" : "Start recording");
        toggle.classList.toggle("on", on);
      }
      function tick() {
        clearInterval(timer);
        if (on) timer = setInterval(function () { secs += 1; draw(); }, 1000);
      }
      toggle.addEventListener("click", function () { on = !on; draw(); tick(); });
      draw();
    };

HANDLERS.VoiceWaveform = function (card, demo) {
      var play = demo.querySelector('[data-g3="vw-play"]');
      var bars = demo.querySelector('[data-g3="vw-bars"]');
      if (!play || !bars) return;
      var items = Array.prototype.slice.call(bars.querySelectorAll("i"));
      var progress = 0.4, playing = false, timer = null;
      function draw() {
        items.forEach(function (b, i) { b.classList.toggle("on", i / Math.max(items.length - 1, 1) <= progress); });
        play.innerHTML = I(playing ? "pause" : "play");
        play.setAttribute("aria-label", playing ? "Pause voice note" : "Play voice note");
        bars.setAttribute("aria-valuenow", String(Math.round(progress * 100)));
        bars.setAttribute("aria-label", "Waveform, " + Math.round(progress * 100) + " percent played");
      }
      function tick() {
        clearInterval(timer);
        if (playing) timer = setInterval(function () {
          progress = Math.min(1, progress + 0.02);
          if (progress >= 1) { playing = false; clearInterval(timer); }
          draw();
        }, 120);
      }
      play.addEventListener("click", function () { playing = !playing; draw(); tick(); });
      bars.addEventListener("click", function (e) {
        var r = bars.getBoundingClientRect();
        progress = Math.min(1, Math.max(0, (e.clientX - r.left) / r.width));
        draw();
      });
      draw();
    };

HANDLERS.MissedCallRow = function (card, demo) {
      var call = demo.querySelector('[data-g3="mc-call"]');
      var detail = demo.querySelector('[data-g3="mc-detail"]');
      if (!call || !detail) return;
      var calling = false;
      call.addEventListener("click", function () {
        calling = !calling;
        detail.textContent = calling ? "Calling…" : "Missed · Today, 09:12";
        detail.classList.toggle("calling", calling);
        call.classList.toggle("on", calling);
        call.setAttribute("aria-label", calling ? "Cancel call to Ada" : "Call Ada back");
      });
    };

HANDLERS.AgendaRow = function (card, demo) {
      var rows = Array.prototype.slice.call(demo.querySelectorAll('[data-g3="ag-row"]'));
      rows.forEach(function (r) {
        r.addEventListener("click", function () {
          var on = r.getAttribute("aria-pressed") !== "true";
          rows.forEach(function (x) { x.classList.remove("current"); x.setAttribute("aria-pressed", "false"); });
          r.classList.toggle("current", on);
          r.setAttribute("aria-pressed", String(on));
          if (on) toast("Selected " + r.querySelector("b").textContent);
        });
      });
    };

HANDLERS.MeetingLinkRow = function (card, demo) {
      var btn = demo.querySelector('[data-g3="ml-copy"]');
      if (!btn) return;
      var copied = false;
      btn.addEventListener("click", function () {
        copied = true;
        btn.classList.add("on");
        btn.innerHTML = I("check") + "<span>Copied</span>";
        btn.setAttribute("aria-label", "Link copied");
        toast("Meeting link copied");
      });
    };

HANDLERS.AttendeeRow = function (card, demo) {
      var states = [
        { key: "accepted", label: "Accepted", icon: "checkCircle" },
        { key: "pending", label: "Pending", icon: "clock" },
        { key: "declined", label: "Declined", icon: "closeCircle" }
      ];
      var buttons = Array.prototype.slice.call(demo.querySelectorAll('[data-g3="at-rsvp"]'));
      buttons.forEach(function (b) {
        var i = 0;
        states.forEach(function (s, n) { if (s.key === b.getAttribute("data-state")) i = n; });
        function draw() {
          var s = states[i];
          b.setAttribute("data-state", s.key);
          b.classList.toggle("declined", s.key === "declined");
          b.innerHTML = I(s.icon) + "<span>" + s.label + "</span>";
        }
        b.addEventListener("click", function () { i = (i + 1) % states.length; draw(); });
        draw();
      });
    };

HANDLERS.TimeSlotGrid = function (card, demo) {
      var slots = Array.prototype.slice.call(demo.querySelectorAll('[data-g3="ts-slot"]'));
      slots.forEach(function (s) {
        if (s.disabled) return;
        s.addEventListener("click", function () {
          slots.forEach(function (x) { x.classList.remove("on"); x.setAttribute("aria-pressed", "false"); });
          s.classList.add("on");
          s.setAttribute("aria-pressed", "true");
          toast("Selected " + s.textContent.trim());
        });
      });
    };

HANDLERS.BookingCard = function (card, demo) {
      var status = demo.querySelector('[data-g3="bk-status"]');
      var resched = demo.querySelector('[data-g3="bk-resched"]');
      var cancel = demo.querySelector('[data-g3="bk-cancel"]');
      if (!status) return;
      function set(text, done) {
        status.textContent = text;
        status.classList.toggle("accent", text !== "Cancelled");
        if (resched) resched.disabled = done;
        if (cancel) cancel.disabled = done;
      }
      if (resched) resched.addEventListener("click", function () { set("Rescheduled", false); toast("Reschedule requested"); });
      if (cancel) cancel.addEventListener("click", function () { set("Cancelled", true); toast("Booking cancelled"); });
    };

HANDLERS.PermissionRow = function (card, demo) {
      var switches = Array.prototype.slice.call(demo.querySelectorAll('[data-g3="pr-switch"]'));
      switches.forEach(function (s) {
        s.addEventListener("click", function () {
          var on = !s.classList.contains("on");
          s.classList.toggle("on", on);
          s.setAttribute("aria-checked", String(on));
        });
      });
    };

HANDLERS.SecurityKeyRow = function (card, demo) {
      var btn = demo.querySelector('[data-g3="sk-remove"]');
      var detail = demo.querySelector('[data-g3="sk-detail"]');
      if (!btn || !detail) return;
      btn.addEventListener("click", function () {
        btn.disabled = true;
        btn.textContent = "Removed";
        detail.textContent = "Removed";
        detail.classList.add("g3-err");
        toast("Security key removed");
      });
    };

HANDLERS.TwoFactorRow = function (card, demo) {
      var btn = demo.querySelector('[data-g3="tf-toggle"]');
      var pill = demo.querySelector('[data-g3="tf-pill"]');
      if (!btn || !pill) return;
      var on = true;
      btn.addEventListener("click", function () {
        on = !on;
        pill.textContent = on ? "On" : "Off";
        pill.classList.toggle("accent", on);
        btn.textContent = on ? "Manage" : "Enable";
        toast(on ? "Two-factor on" : "Two-factor off");
      });
    };

HANDLERS.SessionRow = function (card, demo) {
      var btn = demo.querySelector('[data-g3="sr-out"]');
      var detail = demo.querySelector('[data-g3="sr-detail"]');
      if (!btn || !detail) return;
      btn.addEventListener("click", function () {
        btn.disabled = true;
        btn.textContent = "Signed out";
        detail.textContent = "Signed out";
        toast("Session signed out");
      });
    };

HANDLERS.DeviceRow = function (card, demo) {
      var btn = demo.querySelector('[data-g3="dr-trust"]');
      if (!btn) return;
      var on = true;
      btn.addEventListener("click", function () {
        on = !on;
        btn.classList.toggle("on", on);
        btn.setAttribute("aria-pressed", String(on));
        btn.innerHTML = I(on ? "verified" : "shield") + "<span>" + (on ? "Trusted" : "Trust") + "</span>";
      });
    };

HANDLERS.DiffView = function (card, demo) {
      var toggle = demo.querySelector('[data-g3="dv-toggle"]');
      var lines = demo.querySelector('[data-g3="dv-lines"]');
      if (!toggle || !lines) return;
      toggle.addEventListener("click", function () {
        lines.hidden = !lines.hidden;
        toggle.setAttribute("aria-expanded", String(!lines.hidden));
        var chev = toggle.querySelectorAll(".gl-ico");
        if (chev.length > 1) chev[chev.length - 1].outerHTML = I(lines.hidden ? "chevronRight" : "chevronDown");
      });
    };

HANDLERS.LogViewer = function (card, demo) {
      var chips = Array.prototype.slice.call(demo.querySelectorAll('[data-g3="lv-chip"]'));
      var lines = Array.prototype.slice.call(demo.querySelectorAll('[data-g3="lv-body"] code'));
      chips.forEach(function (c) {
        c.addEventListener("click", function () {
          chips.forEach(function (x) { x.classList.remove("on"); });
          c.classList.add("on");
          var level = c.getAttribute("data-level");
          lines.forEach(function (l) { l.hidden = !(level === "All" || l.getAttribute("data-level") === level); });
        });
      });
    };

HANDLERS.StackTraceBlock = function (card, demo) {
      var copy = demo.querySelector('[data-g3="st-copy"]');
      var toggle = demo.querySelector('[data-g3="st-toggle"]');
      var frames = demo.querySelector('[data-g3="st-frames"]');
      if (copy) copy.addEventListener("click", function () {
        copy.innerHTML = I("check");
        copy.setAttribute("aria-label", "Trace copied");
        toast("Stack trace copied");
      });
      if (toggle && frames) toggle.addEventListener("click", function () {
        frames.hidden = !frames.hidden;
        toggle.textContent = frames.hidden ? "Show 3 frames" : "Hide frames";
      });
    };

HANDLERS.JSONViewer = function (card, demo) {
      var head = demo.querySelector('[data-g3="jv-toggle"]');
      var body = demo.querySelector('[data-g3="jv-body"]');
      if (!head || !body) return;
      head.addEventListener("click", function () {
        body.hidden = !body.hidden;
        head.setAttribute("aria-expanded", String(!body.hidden));
        var icon = head.querySelector(".gl-ico");
        if (icon) icon.outerHTML = I(body.hidden ? "unfoldMore" : "unfoldLess");
      });
    };

HANDLERS.ApiEndpointRow = function (card, demo) {
      var rows = Array.prototype.slice.call(demo.querySelectorAll('[data-g3="ae-row"]'));
      rows.forEach(function (r) {
        r.addEventListener("click", function () {
          var c = r.querySelector(".g5-api-copy");
          if (c) c.innerHTML = I("check");
          toast("Path copied: " + r.querySelector("code").textContent);
        });
      });
    };

HANDLERS.EnvVarRow = function (card, demo) {
      var eye = demo.querySelector('[data-g3="ev-eye"]');
      var val = demo.querySelector('[data-g3="ev-val"]');
      var copy = demo.querySelector('[data-g3="ev-copy"]');
      if (!eye || !val) return;
      var shown = false;
      eye.addEventListener("click", function () {
        shown = !shown;
        val.textContent = shown ? "https://api.glae.dev" : "••••••••••";
        eye.innerHTML = I(shown ? "visibilityOff" : "visibility");
        eye.setAttribute("aria-label", shown ? "Hide API_URL" : "Reveal API_URL");
      });
      if (copy) copy.addEventListener("click", function () {
        copy.innerHTML = I("check");
        toast("API_URL copied");
      });
    };

HANDLERS.ApiKeyRow = function (card, demo) {
      var btn = demo.querySelector('[data-g3="ak-revoke"]');
      var pill = demo.querySelector('[data-g3="ak-pill"]');
      var detail = demo.querySelector('[data-g3="ak-detail"]');
      if (!btn || !pill) return;
      btn.addEventListener("click", function () {
        btn.disabled = true;
        btn.textContent = "Revoked";
        pill.textContent = "Revoked";
        pill.classList.remove("accent");
        if (detail) detail.textContent = "This key can no longer be used";
        toast("API key revoked");
      });
    };

HANDLERS.IconGrid = function (card, demo) {
      var tiles = Array.prototype.slice.call(demo.querySelectorAll('[data-g3="ig-tile"]'));
      var label = demo.querySelector('[data-g3="ig-sel"]');
      tiles.forEach(function (t) {
        t.addEventListener("click", function () {
          tiles.forEach(function (x) { x.classList.remove("on"); });
          t.classList.add("on");
          if (label) label.textContent = "Selected: " + t.getAttribute("data-name");
        });
      });
    };

HANDLERS.BranchSelector = function (card, demo) {
      var toggle = demo.querySelector('[data-g3="bs-toggle"]');
      var list = demo.querySelector('[data-g3="bs-list"]');
      var current = demo.querySelector('[data-g3="bs-current"]');
      var chev = demo.querySelector(".g5-branch-chev");
      var opts = Array.prototype.slice.call(demo.querySelectorAll('[data-g3="bs-opt"]'));
      if (!toggle || !list) return;
      toggle.addEventListener("click", function () {
        list.hidden = !list.hidden;
        toggle.setAttribute("aria-expanded", String(!list.hidden));
        if (chev) chev.innerHTML = I(list.hidden ? "chevronUpDown" : "chevronUp");
      });
      opts.forEach(function (o) {
        o.addEventListener("click", function () {
          opts.forEach(function (x) {
            x.classList.remove("on");
            var ck = x.querySelector(".gl-ico:last-child");
            if (x !== o && x.querySelectorAll(".gl-ico").length > 1) {
              var icons = x.querySelectorAll(".gl-ico");
              icons[icons.length - 1].remove();
            }
          });
          o.classList.add("on");
          if (o.querySelectorAll(".gl-ico").length < 2) {
            var s = document.createElement("span");
            s.innerHTML = I("check");
            o.appendChild(s.firstChild);
          }
          if (current) current.textContent = o.getAttribute("data-branch");
          list.hidden = true;
          toggle.setAttribute("aria-expanded", "false");
          if (chev) chev.innerHTML = I("chevronUpDown");
        });
      });
    };

HANDLERS.CommitRow = function (card, demo) {
      var buttons = Array.prototype.slice.call(demo.querySelectorAll('[data-g3="cm-copy"]'));
      buttons.forEach(function (b) {
        b.addEventListener("click", function () {
          b.innerHTML = I("check");
          toast("Commit hash copied");
        });
      });
    };

HANDLERS.PullRequestCard = function (card, demo) {
      var merge = demo.querySelector('[data-g3="pr-merge"]');
      var state = demo.querySelector('[data-g3="pr-state"]');
      if (!merge || !state) return;
      merge.addEventListener("click", function () {
        merge.disabled = true;
        merge.textContent = "Merged";
        merge.classList.remove("primary");
        state.textContent = "Merged";
        state.classList.remove("accent");
        toast("Pull request merged");
      });
    };

HANDLERS.PipelineSteps = function (card, demo) {
      var stepEls = Array.prototype.slice.call(demo.querySelectorAll(".g5-pipe-step"));
      var lines = Array.prototype.slice.call(demo.querySelectorAll(".g5-pipe-line"));
      var next = demo.querySelector('[data-g3="ps-next"]');
      var status = demo.querySelector('[data-g3="ps-status"]');
      var names = stepEls.map(function (s) { return s.querySelector("small").textContent; });
      var current = 2;
      function draw() {
        stepEls.forEach(function (s, i) {
          s.classList.toggle("done", i < current);
          s.classList.toggle("running", i === current);
          var dot = s.querySelector("i");
          if (i < current) dot.innerHTML = I("check");
          else if (i === current) dot.innerHTML = I("sync");
          else dot.innerHTML = "";
        });
        lines.forEach(function (l, i) { l.classList.toggle("done", i < current); });
        if (status) status.textContent = current < names.length ? names[current] + " · running" : "Pipeline done";
        if (next) next.textContent = current < names.length ? "Run next" : "Restart";
      }
      if (next) next.addEventListener("click", function () {
        current = current < names.length ? current + 1 : 0;
        draw();
      });
      draw();
    };

HANDLERS.TestResultRow = function (card, demo) {
      var rows = Array.prototype.slice.call(demo.querySelectorAll('[data-g3="tr-row"]'));
      var msg = demo.querySelector('[data-g3="tr-msg"]');
      rows.forEach(function (r) {
        var failed = r.querySelector(".g5-test-ico.err");
        if (!failed) return;
        r.addEventListener("click", function () {
          var open = r.getAttribute("aria-expanded") !== "true";
          r.setAttribute("aria-expanded", String(open));
          if (msg) msg.hidden = !open;
        });
      });
    };

HANDLERS.WorkoutRow = function (card, demo) {
      var btn = demo.querySelector("#hw-workout-toggle");
      var detail = demo.querySelector("#hw-workout-detail");
      var chev = demo.querySelector("#hw-workout-chev");
      if (!btn || !detail) return;
      btn.addEventListener("click", function () {
        var open = detail.hidden;
        detail.hidden = !open;
        btn.setAttribute("aria-expanded", String(open));
        if (chev) chev.innerHTML = open ? I("chevronUp") : I("chevronDown");
      });
    };

HANDLERS.StreakCalendar = function (card, demo) {
      var ids = ["hw-streak-0", "hw-streak-1", "hw-streak-2", "hw-streak-3", "hw-streak-4", "hw-streak-5", "hw-streak-6"];
      ids.forEach(function (id) {
        var b = demo.querySelector("#" + id);
        if (!b) return;
        b.addEventListener("click", function () {
          ids.forEach(function (other) {
            var el = demo.querySelector("#" + other);
            if (el) { el.classList.remove("picked"); el.setAttribute("aria-pressed", "false"); }
          });
          b.classList.add("picked");
          b.setAttribute("aria-pressed", "true");
        });
      });
    };

HANDLERS.WaterTracker = function (card, demo) {
      var count = 4, goal = 8;
      var minus = demo.querySelector("#hw-water-minus");
      var plus = demo.querySelector("#hw-water-plus");
      var label = demo.querySelector("#hw-water-count");
      var bars = Array.prototype.slice.call(demo.querySelectorAll("#hw-water-bar i"));
      function draw() {
        if (label) label.textContent = count + " of " + goal + " glasses";
        bars.forEach(function (b, i) { b.classList.toggle("on", i < count); });
        if (minus) minus.disabled = count <= 0;
        if (plus) plus.disabled = count >= goal;
      }
      if (minus) minus.addEventListener("click", function () { count = Math.max(0, count - 1); draw(); });
      if (plus) plus.addEventListener("click", function () { count = Math.min(goal, count + 1); draw(); });
      draw();
    };

HANDLERS.MedicationRow = function (card, demo) {
      var btn = demo.querySelector("#hw-med-take");
      if (!btn) return;
      btn.addEventListener("click", function () {
        var on = btn.classList.toggle("on");
        btn.setAttribute("aria-pressed", String(on));
        btn.innerHTML = (on ? I("check") : "") + "<span>" + (on ? "Taken" : "Take") + "</span>";
      });
    };

HANDLERS.HeartRateChart = function (card, demo) {
      var data = {
        "hw-hr-day": { bars: [38, 46, 42, 55, 76, 60, 44, 41], avg: "Avg 68 bpm", peak: "Peak 128 bpm" },
        "hw-hr-week": { bars: [40, 45, 44, 49, 56, 52, 46, 42], avg: "Avg 71 bpm", peak: "Peak 142 bpm" },
        "hw-hr-month": { bars: [40, 43, 44, 47, 50, 49, 45, 42], avg: "Avg 70 bpm", peak: "Peak 139 bpm" }
      };
      var bars = Array.prototype.slice.call(demo.querySelectorAll("#hw-hr-bars i"));
      var avg = demo.querySelector("#hw-hr-avg");
      var peak = demo.querySelector("#hw-hr-peak");
      Object.keys(data).forEach(function (id) {
        var b = demo.querySelector("#" + id);
        if (!b) return;
        b.addEventListener("click", function () {
          Object.keys(data).forEach(function (other) {
            var el = demo.querySelector("#" + other);
            if (el) { el.classList.toggle("on", other === id); el.setAttribute("aria-pressed", String(other === id)); }
          });
          data[id].bars.forEach(function (h, i) {
            if (bars[i]) {
              bars[i].style.height = h + "px";
              bars[i].classList.toggle("hot", h >= 60);
            }
          });
          if (avg) avg.textContent = data[id].avg;
          if (peak) peak.textContent = data[id].peak;
        });
      });
    };

HANDLERS.CommandPalette = function (card, demo) {
      var input = demo.querySelector("#hw-cmd-input");
      var list = demo.querySelector("#hw-cmd-list");
      var empty = demo.querySelector("#hw-cmd-empty");
      if (!input || !list) return;
      var items = Array.prototype.slice.call(list.querySelectorAll("[data-hw='cmd-item']"));
      function filter() {
        var q = input.value.trim().toLowerCase();
        var shown = 0;
        items.forEach(function (item) {
          var text = item.getAttribute("data-cmd").toLowerCase();
          var hit = !q || text.indexOf(q) >= 0;
          item.hidden = !hit;
          if (hit) shown += 1;
        });
        if (empty) empty.hidden = shown > 0;
        list.hidden = shown === 0;
      }
      input.addEventListener("input", filter);
      items.forEach(function (item) {
        item.addEventListener("click", function () {
          items.forEach(function (o) { o.classList.remove("on"); o.setAttribute("aria-pressed", "false"); });
          item.classList.add("on");
          item.setAttribute("aria-pressed", "true");
          toast(item.getAttribute("data-cmd"));
        });
      });
    };

HANDLERS.IssueRow = function (card, demo) {
      var btn = demo.querySelector("#hw-issue-toggle");
      var ico = demo.querySelector("#hw-issue-ico");
      var state = demo.querySelector("#hw-issue-state");
      if (!btn) return;
      btn.addEventListener("click", function () {
        var closed = btn.classList.toggle("closed");
        btn.setAttribute("aria-pressed", String(closed));
        if (ico) ico.innerHTML = closed ? I("checkCircle") : I("bug");
        if (state) state.textContent = "maya · " + (closed ? "Closed" : "Open");
      });
    };

HANDLERS.WebhookRow = function (card, demo) {
      var btn = demo.querySelector("#hw-hook-toggle");
      var pill = demo.querySelector("#hw-hook-pill");
      if (!btn) return;
      btn.addEventListener("click", function () {
        var on = btn.classList.toggle("on");
        btn.setAttribute("aria-checked", String(on));
        btn.setAttribute("aria-label", on ? "Pause deliveries" : "Enable deliveries");
        if (pill) pill.textContent = on ? "Active" : "Paused";
      });
    };

HANDLERS.RepoCard = function (card, demo) {
      var btn = demo.querySelector("#hw-repo-star");
      if (!btn) return;
      var base = 1240;
      btn.addEventListener("click", function () {
        var on = btn.classList.toggle("on");
        btn.setAttribute("aria-pressed", String(on));
        btn.innerHTML = I(on ? "star" : "starOutline") + '<span id="hw-repo-count">' + (base + (on ? 1 : 0)) + "</span>";
      });
    };

HANDLERS.InstallCommand = function (card, demo) {
      var map = { "hw-install-npm": "npm install glae", "hw-install-pnpm": "pnpm add glae", "hw-install-yarn": "yarn add glae" };
      var code = demo.querySelector("#hw-install-code");
      var copy = demo.querySelector("#hw-install-copy");
      Object.keys(map).forEach(function (id) {
        var b = demo.querySelector("#" + id);
        if (!b) return;
        b.addEventListener("click", function () {
          Object.keys(map).forEach(function (other) {
            var el = demo.querySelector("#" + other);
            if (el) { el.classList.toggle("on", other === id); el.setAttribute("aria-pressed", String(other === id)); }
          });
          if (code) code.textContent = map[id];
        });
      });
      if (copy) copy.addEventListener("click", function () {
        copy.innerHTML = I("check");
        toast("Command copied");
      });
    };

HANDLERS.DependencyRow = function (card, demo) {
      var btn = demo.querySelector("#hw-dep-update");
      var ver = demo.querySelector("#hw-dep-ver");
      if (!btn) return;
      btn.addEventListener("click", function () {
        if (ver) ver.textContent = "8.9 · build tool";
        btn.disabled = true;
        btn.classList.remove("primary");
        btn.innerHTML = I("checkCircle") + "<span>Up to date</span>";
      });
    };

HANDLERS.OutlinePanel = function (card, demo) {
      var rows = Array.prototype.slice.call(demo.querySelectorAll("[data-hw='ol-row']"));
      rows.forEach(function (row) {
        row.addEventListener("click", function () {
          rows.forEach(function (o) {
            o.classList.remove("on");
            o.setAttribute("aria-pressed", "false");
            var mark = o.querySelector(".hw-outline-mark");
            if (mark) mark.innerHTML = "";
          });
          row.classList.add("on");
          row.setAttribute("aria-pressed", "true");
          var mark = row.querySelector(".hw-outline-mark");
          if (mark) mark.innerHTML = I("check");
        });
      });
    };

HANDLERS.TraceSpan = function (card, demo) {
      var spans = Array.prototype.slice.call(demo.querySelectorAll("[data-hw='ts-span']"));
      spans.forEach(function (s) {
        s.addEventListener("click", function () {
          spans.forEach(function (o) { o.classList.remove("on"); o.setAttribute("aria-pressed", "false"); });
          s.classList.add("on");
          s.setAttribute("aria-pressed", "true");
          toast(s.getAttribute("data-op") + " · " + s.getAttribute("data-ms"));
        });
      });
    };

HANDLERS.ReviewComment = function (card, demo) {
      var btn = demo.querySelector("#hw-review-resolve");
      var body = demo.querySelector("#hw-review-body");
      if (!btn) return;
      btn.addEventListener("click", function () {
        var on = btn.classList.toggle("on");
        btn.setAttribute("aria-pressed", String(on));
        btn.textContent = on ? "Resolved" : "Resolve";
        if (body) body.classList.toggle("done", on);
      });
    };

HANDLERS.PackageCard = function (card, demo) {
      var btn = demo.querySelector("#hw-pkg-install");
      if (!btn) return;
      btn.addEventListener("click", function () {
        var on = btn.classList.toggle("on");
        btn.setAttribute("aria-pressed", String(on));
        btn.innerHTML = (on ? I("check") : "") + "<span>" + (on ? "Installed" : "Install") + "</span>";
      });
    };

HANDLERS.CoverageBar = function (card, demo) {
      var label = demo.querySelector("#hw-cov-label");
      var pct = demo.querySelector("#hw-cov-pct");
      var fill = demo.querySelector("#hw-cov-fill");
      var state = demo.querySelector("#hw-cov-state");
      var lines = demo.querySelector("#hw-cov-lines");
      var branches = demo.querySelector("#hw-cov-branches");
      if (!lines || !branches) return;
      function set(isBranches) {
        var value = isBranches ? 74 : 86;
        if (label) label.textContent = isBranches ? "Branches" : "Lines";
        if (pct) pct.textContent = value + "%";
        if (fill) fill.style.width = value + "%";
        if (state) {
          state.textContent = value >= 80 ? "On target" : "Below target";
          state.classList.toggle("bad", value < 80);
        }
        lines.classList.toggle("on", !isBranches);
        branches.classList.toggle("on", isBranches);
        lines.setAttribute("aria-pressed", String(!isBranches));
        branches.setAttribute("aria-pressed", String(isBranches));
      }
      lines.addEventListener("click", function () { set(false); });
      branches.addEventListener("click", function () { set(true); });
    };

HANDLERS.BuildStatusBadge = function (card, demo) {
      var btn = demo.querySelector("#hw-build-rerun");
      var status = demo.querySelector("#hw-build-status");
      var ico = demo.querySelector("#hw-build-ico");
      if (!btn || !status) return;
      btn.addEventListener("click", function () {
        if (btn.disabled) return;
        btn.disabled = true;
        btn.textContent = "Running";
        status.textContent = "Running";
        if (ico) ico.innerHTML = I("sync");
        setTimeout(function () {
          status.textContent = "Passed";
          if (ico) ico.innerHTML = I("checkCircle");
          btn.disabled = false;
          btn.textContent = "Rerun";
        }, 900);
      });
    };

HANDLERS.AmountKeypad = function (card, demo) {
      var display = demo.querySelector("#hw-pad-display");
      var grid = demo.querySelector("#hw-pad-grid");
      if (!display || !grid) return;
      var text = "24.00";
      function draw() { display.textContent = "$" + (text === "" ? "0" : text); }
      grid.addEventListener("click", function (e) {
        var key = e.target.closest ? e.target.closest("[data-key]") : null;
        if (!key) return;
        var k = key.getAttribute("data-key");
        if (k === "del") { if (text.length) text = text.slice(0, -1); }
        else if (k === ".") { if (text.indexOf(".") < 0) text = text === "" ? "0." : text + "."; }
        else {
          var parts = text.split(".");
          if (parts.length > 1) { if (parts[1].length < 2) text += k; }
          else if (text === "0") text = k;
          else if (text.length < 8) text += k;
        }
        draw();
      });
      draw();
    };

HANDLERS.InvoiceCard = function (card, demo) {
      var pay = demo.querySelector("#hw-inv-pay");
      var pill = demo.querySelector("#hw-inv-pill");
      var due = demo.querySelector("#hw-inv-due");
      if (!pay) return;
      pay.addEventListener("click", function () {
        pay.hidden = true;
        if (pill) { pill.textContent = "Paid"; pill.classList.add("accent"); }
        if (due) due.textContent = "Settled";
        toast("Invoice marked as paid");
      });
    };

HANDLERS.BudgetMeter = function (card, demo) {
      var cats = Array.prototype.slice.call(demo.querySelectorAll("[data-hw='bm-cat']"));
      var spentEl = demo.querySelector("#hw-budget-spent");
      var limitEl = demo.querySelector("#hw-budget-limit");
      var leftEl = demo.querySelector("#hw-budget-left");
      var fill = demo.querySelector("#hw-budget-fill");
      function draw(cat) {
        var spent = Number(cat.getAttribute("data-spent"));
        var limit = Number(cat.getAttribute("data-limit"));
        var pct = Math.min(100, Math.round(spent / limit * 100));
        if (spentEl) spentEl.textContent = "$" + spent;
        if (limitEl) limitEl.textContent = " of $" + limit;
        if (leftEl) leftEl.textContent = spent > limit ? "Over by $" + (spent - limit) : "$" + (limit - spent) + " left";
        if (fill) {
          fill.style.width = pct + "%";
          fill.classList.toggle("over", spent > limit);
        }
      }
      cats.forEach(function (cat) {
        cat.addEventListener("click", function () {
          cats.forEach(function (o) { o.classList.remove("on"); o.setAttribute("aria-pressed", "false"); });
          cat.classList.add("on");
          cat.setAttribute("aria-pressed", "true");
          draw(cat);
        });
      });
      if (cats[0]) draw(cats[0]);
    };

HANDLERS.TipSelector = function (card, demo) {
      var chips = Array.prototype.slice.call(demo.querySelectorAll("[data-tip]"));
      var amount = demo.querySelector("#hw-tip-amount");
      var total = demo.querySelector("#hw-tip-total");
      function draw(pct) {
        var tip = 48.5 * pct / 100;
        if (amount) amount.textContent = "$" + tip.toFixed(2);
        if (total) total.textContent = "$" + (48.5 + tip).toFixed(2);
      }
      chips.forEach(function (chip) {
        chip.addEventListener("click", function () {
          chips.forEach(function (o) { o.classList.remove("on"); o.setAttribute("aria-pressed", "false"); });
          chip.classList.add("on");
          chip.setAttribute("aria-pressed", "true");
          draw(Number(chip.getAttribute("data-tip")));
        });
      });
    };

HANDLERS.RefundStatus = function (card, demo) {
      var more = demo.querySelector("#hw-refund-more");
      var detail = demo.querySelector("#hw-refund-detail");
      if (!more || !detail) return;
      more.addEventListener("click", function () {
        var open = detail.hidden;
        detail.hidden = !open;
        more.textContent = open ? "Hide details" : "View details";
      });
    };

HANDLERS.AddressCard = function (card, demo) {
      var btn = demo.querySelector("#hw-address-set");
      var badge = demo.querySelector("#hw-address-badge");
      if (!btn) return;
      btn.addEventListener("click", function () {
        if (badge) badge.hidden = false;
        btn.hidden = true;
      });
    };

HANDLERS.ShippingOptionRow = function (card, demo) {
      var rows = Array.prototype.slice.call(demo.querySelectorAll("[data-hw='ship-row']"));
      rows.forEach(function (row) {
        row.addEventListener("click", function () {
          rows.forEach(function (o) { o.classList.remove("on"); o.setAttribute("aria-pressed", "false"); });
          row.classList.add("on");
          row.setAttribute("aria-pressed", "true");
        });
      });
    };

HANDLERS.PriceBreakdown = function (card, demo) {
      var btn = demo.querySelector("#hw-price-toggle");
      var rows = demo.querySelector("#hw-price-rows");
      var chev = demo.querySelector("#hw-price-chev");
      if (!btn || !rows) return;
      btn.addEventListener("click", function () {
        var open = rows.hidden;
        rows.hidden = !open;
        btn.setAttribute("aria-expanded", String(open));
        if (chev) chev.innerHTML = open ? I("chevronUp") : I("chevronDown");
      });
    };

HANDLERS.StorageMeter = function (card, demo) {
      var clear = demo.querySelector("#hw-storage-clear");
      var used = demo.querySelector("#hw-storage-used");
      var cacheBar = demo.querySelector("#hw-storage-cache-bar");
      var cacheRow = demo.querySelector("#hw-storage-cache-row");
      if (!clear) return;
      clear.addEventListener("click", function () {
        if (cacheBar) cacheBar.style.width = "0%";
        if (cacheRow) cacheRow.classList.add("off");
        if (used) used.textContent = "104 GB of 256 GB";
        clear.disabled = true;
        clear.textContent = "Cache cleared";
      });
    };

HANDLERS.SubtaskList = function (card, demo) {
      var items = Array.prototype.slice.call(demo.querySelectorAll("[data-hw='st-item']"));
      var count = demo.querySelector("#hw-subtasks-count");
      function draw() {
        var done = 0;
        items.forEach(function (item) {
          var on = item.classList.contains("on");
          if (on) done += 1;
          item.setAttribute("aria-pressed", String(on));
          var box = item.querySelector(".hw-subtask-box");
          if (box) box.innerHTML = on ? I("check") : "";
        });
        if (count) count.textContent = done + " of " + items.length + " done";
      }
      items.forEach(function (item) {
        item.addEventListener("click", function () { item.classList.toggle("on"); draw(); });
      });
      draw();
    };

HANDLERS.DueDateChip = function (card, demo) {
      var chip = demo.querySelector("#hw-due-chip");
      var label = demo.querySelector("#hw-due-label");
      var ico = demo.querySelector("#hw-due-ico");
      if (!chip) return;
      chip.addEventListener("click", function () {
        var done = chip.classList.toggle("done");
        chip.setAttribute("aria-pressed", String(done));
        if (label) label.textContent = done ? "Done" : "Due soon";
        if (ico) ico.innerHTML = I(done ? "checkCircle" : "calendar");
      });
    };

HANDLERS.SystemMessageRow = function (card, demo) {
      var btn = demo.querySelector("#hw-sysmsg-view");
      if (btn) btn.addEventListener("click", function () { toast("Group details opened"); });
    };

HANDLERS.ReadReceipt = function (card, demo) {
      var btn = demo.querySelector("#hw-receipt-cycle");
      var ico = demo.querySelector("#hw-receipt-ico");
      var state = demo.querySelector("#hw-receipt-state");
      if (!btn) return;
      var states = [["Sent", "check"], ["Delivered", "checkCircle"], ["Read", "verified"]];
      var i = 2;
      btn.addEventListener("click", function () {
        i = (i + 1) % states.length;
        if (state) state.textContent = states[i][0];
        if (ico) ico.innerHTML = I(states[i][1]);
        btn.setAttribute("aria-label", states[i][0] + " at 09:41");
      });
    };

HANDLERS.DateChip = function (card, demo) {
      var ids = ["hw-date-0", "hw-date-1", "hw-date-2"];
      ids.forEach(function (id) {
        var b = demo.querySelector("#" + id);
        if (!b) return;
        b.addEventListener("click", function () {
          ids.forEach(function (other) {
            var el = demo.querySelector("#" + other);
            if (el) { el.classList.remove("on"); el.setAttribute("aria-pressed", "false"); }
          });
          b.classList.add("on");
          b.setAttribute("aria-pressed", "true");
        });
      });
    };

HANDLERS.CountdownDisplay = function (card, demo) {
      var time = demo.querySelector("#hw-count-time");
      var fill = demo.querySelector("#hw-count-fill");
      var toggle = demo.querySelector("#hw-count-toggle");
      var reset = demo.querySelector("#hw-count-reset");
      if (!time || !toggle) return;
      var total = 300, left = 125, running = false, timer = null;
      function draw() {
        var m = Math.floor(left / 60), s = left % 60;
        time.textContent = m + ":" + (s < 10 ? "0" : "") + s;
        if (fill) fill.style.width = Math.round(left / total * 100) + "%";
        toggle.innerHTML = I(running ? "pause" : "play");
        toggle.setAttribute("aria-label", running ? "Pause countdown" : "Start countdown");
      }
      function stop() { if (timer) { clearInterval(timer); timer = null; } }
      toggle.addEventListener("click", function () {
        running = !running;
        stop();
        if (running) {
          timer = setInterval(function () {
            if (left > 0) left -= 1;
            if (left <= 0) { left = 0; running = false; stop(); }
            draw();
          }, 1000);
        }
        draw();
      });
      if (reset) reset.addEventListener("click", function () {
        running = false;
        stop();
        left = total;
        draw();
      });
      draw();
    };


HANDLERS.PasswordStrength = function (card, demo) {
      var steps = [
        { label: "Weak", bars: 1, met: [true, false, false, false] },
        { label: "Fair", bars: 2, met: [true, true, false, false] },
        { label: "Good", bars: 3, met: [true, true, true, false] },
        { label: "Strong", bars: 4, met: [true, true, true, true] }
      ];
      var step = 1;
      var label = demo.querySelector("#nb-pw-label");
      var bars = Array.prototype.slice.call(demo.querySelectorAll("#nb-pw-bars i"));
      var rows = Array.prototype.slice.call(demo.querySelectorAll("#nb-pw-req > span"));
      function draw() {
        var s = steps[step];
        if (label) { label.textContent = s.label; label.classList.toggle("bad", step === 0); }
        bars.forEach(function (b, i) { b.classList.toggle("on", i < s.bars); b.classList.toggle("bad", step === 0); });
        rows.forEach(function (r, i) {
          var ok = !!s.met[i];
          r.classList.toggle("ok", ok);
          var ico = r.querySelector(".gl-ico");
          if (ico) ico.outerHTML = I(ok ? "check" : "close", "gl-ico");
        });
      }
      var gen = demo.querySelector("#nb-pw-gen");
      if (gen) gen.addEventListener("click", function () { step = (step + 1) % steps.length; draw(); });
      draw();
    };

HANDLERS.SignaturePad = function (card, demo) {
      var box = demo.querySelector("#nb-sig-box");
      var status = demo.querySelector("#nb-sig-status");
      var hint = demo.querySelector("#nb-sig-hint");
      var stroke = demo.querySelector("#nb-sig-stroke");
      var clear = demo.querySelector("#nb-sig-clear");
      if (!box || !stroke) return;
      function draw(on) {
        stroke.hidden = !on;
        if (hint) hint.hidden = on;
        if (clear) clear.hidden = !on;
        if (status) status.textContent = on ? "Signed" : "Unsigned";
        box.setAttribute("aria-label", on ? "Signature pad, signed" : "Signature pad, empty");
      }
      box.addEventListener("click", function () { draw(true); });
      box.addEventListener("keydown", function (e) {
        if (e.key === "Enter" || e.key === " ") { e.preventDefault(); draw(true); }
      });
      if (clear) clear.addEventListener("click", function () { draw(false); });
      draw(false);
    };


HANDLERS.CountryPicker = function (card, demo) {
      var input = demo.querySelector("#nb-cp-search");
      var list = demo.querySelector("#nb-cp-list");
      var empty = demo.querySelector("#nb-cp-empty");
      if (!input || !list) return;
      var rows = Array.prototype.slice.call(list.querySelectorAll(".nb-cp-row"));
      function filter() {
        var q = input.value.trim().toLowerCase();
        var shown = 0;
        rows.forEach(function (r) {
          var hit = !q || r.getAttribute("data-search").indexOf(q) >= 0;
          r.hidden = !hit;
          if (hit) shown += 1;
        });
        if (empty) empty.hidden = shown > 0;
        list.hidden = shown === 0;
      }
      input.addEventListener("input", filter);
      rows.forEach(function (r) {
        r.addEventListener("click", function () {
          rows.forEach(function (o) { o.classList.toggle("on", o === r); });
        });
      });
    };


HANDLERS.ColorPicker = function (card, demo) {
      var grid = demo.querySelector("#nb-cpick-grid");
      var val = demo.querySelector("#nb-cpick-val");
      if (!grid) return;
      var swatches = Array.prototype.slice.call(grid.querySelectorAll(".nb-swatch"));
      swatches.forEach(function (s) {
        if (!s.querySelector(".nb-swatch-dot")) {
          var dot = document.createElement("span");
          dot.className = "nb-swatch-dot";
          dot.innerHTML = I("check");
          s.appendChild(dot);
        }
        s.addEventListener("click", function () {
          swatches.forEach(function (o) { o.classList.toggle("on", o === s); o.setAttribute("aria-pressed", String(o === s)); });
          if (val) val.textContent = s.getAttribute("data-hex");
        });
      });
    };


HANDLERS.CameraControls = function (card, demo) {
      var flash = demo.querySelector("#nb-cam-flash");
      var photo = demo.querySelector("#nb-cam-photo");
      var video = demo.querySelector("#nb-cam-video");
      var shutter = demo.querySelector("#nb-cam-shutter");
      var flip = demo.querySelector("#nb-cam-flip");
      var root = demo.querySelector(".nb-cam");
      var steps = ["Off", "Auto", "On"];
      var fi = 1, videoOn = false, front = false;
      if (flash) flash.addEventListener("click", function () {
        fi = (fi + 1) % steps.length;
        flash.innerHTML = I("bolt") + "<span>" + steps[fi] + "</span>";
        flash.setAttribute("aria-label", "Flash " + steps[fi]);
      });
      function setMode(on) {
        videoOn = on;
        if (photo) { photo.classList.toggle("on", !on); photo.setAttribute("aria-pressed", String(!on)); }
        if (video) { video.classList.toggle("on", on); video.setAttribute("aria-pressed", String(on)); }
        if (shutter) {
          shutter.classList.toggle("video", on);
          shutter.setAttribute("aria-label", on ? "Start recording" : "Take photo");
        }
      }
      if (photo) photo.addEventListener("click", function () { setMode(false); });
      if (video) video.addEventListener("click", function () { setMode(true); });
      if (flip) flip.addEventListener("click", function () {
        front = !front;
        flip.setAttribute("aria-label", front ? "Flip to back camera" : "Flip camera");
      });
      if (shutter) shutter.addEventListener("click", function () {
        if (!root) return;
        root.classList.add("shot");
        setTimeout(function () { root.classList.remove("shot"); }, 220);
      });
      setMode(false);
    };


HANDLERS.FunnelChart = function (card, demo) {
      var rows = Array.prototype.slice.call(demo.querySelectorAll(".nb-funnel-row"));
      var note = demo.querySelector("#nb-funnel-note");
      rows.forEach(function (r) {
        r.addEventListener("click", function () {
          var was = r.classList.contains("on");
          rows.forEach(function (o) { o.classList.remove("on"); });
          if (!was) {
            r.classList.add("on");
            if (note) note.textContent = r.getAttribute("data-text");
          } else if (note) {
            note.textContent = "Select a stage";
          }
        });
      });
    };

HANDLERS.UptimeBar = function (card, demo) {
      var row = demo.querySelector("#nb-uptime-row");
      var detail = demo.querySelector("#nb-uptime-detail");
      if (!row) return;
      var days = Array.prototype.slice.call(row.querySelectorAll(".nb-uptime-day"));
      days.forEach(function (d) {
        d.addEventListener("click", function () {
          days.forEach(function (o) { o.classList.remove("on"); });
          d.classList.add("on");
          row.classList.add("picked");
          if (detail) detail.textContent = d.getAttribute("data-label");
        });
      });
    };

HANDLERS.CompositionBar = function (card, demo) {
      var bar = demo.querySelector("#nb-comp-bar");
      var rows = Array.prototype.slice.call(demo.querySelectorAll("#nb-comp-legend .nb-comp-row"));
      if (!bar) return;
      var segs = Array.prototype.slice.call(bar.querySelectorAll("i"));
      rows.forEach(function (r, i) {
        r.addEventListener("click", function () {
          var was = r.classList.contains("on");
          rows.forEach(function (o) { o.classList.remove("on"); });
          segs.forEach(function (s) { s.classList.remove("on"); });
          if (!was) {
            r.classList.add("on");
            if (segs[i]) segs[i].classList.add("on");
            bar.classList.add("picked");
          } else {
            bar.classList.remove("picked");
          }
        });
      });
    };

HANDLERS.Accordion = function (card, demo) {
      var items = Array.prototype.slice.call(demo.querySelectorAll(".nb-acc-item"));
      items.forEach(function (item) {
        var head = item.querySelector(".nb-acc-head");
        var body = item.querySelector(".nb-acc-body");
        if (!head || !body) return;
        head.addEventListener("click", function () {
          var open = !item.classList.contains("on");
          items.forEach(function (other) {
            other.classList.remove("on");
            var h = other.querySelector(".nb-acc-head");
            var b = other.querySelector(".nb-acc-body");
            if (h) { h.setAttribute("aria-expanded", "false"); h.innerHTML = I("chevronDown") + "<span>" + h.querySelector("span").textContent + "</span>"; }
            if (b) b.hidden = true;
          });
          if (open) {
            item.classList.add("on");
            head.setAttribute("aria-expanded", "true");
            head.innerHTML = I("chevronUp") + "<span>" + head.querySelector("span").textContent + "</span>";
            body.hidden = false;
          }
        });
      });
    };


HANDLERS.CardFace = function (card, demo) {
      var btn = demo.querySelector("#nb-card-toggle");
      var state = demo.querySelector("#nb-card-state");
      var frozen = demo.querySelector("#nb-card-frozen");
      if (!btn || !frozen) return;
      btn.addEventListener("click", function () {
        var on = frozen.hidden;
        frozen.hidden = !on;
        if (state) state.textContent = on ? "Frozen" : "Active";
        btn.setAttribute("aria-pressed", String(on));
        btn.setAttribute("aria-label", on ? "Visa ending 4242, A. SHITTU, expires 08/29, frozen" : "Visa ending 4242, A. SHITTU, expires 08/29, active");
      });
    };

HANDLERS.SplitBillRow = function (card, demo) {
      var rows = Array.prototype.slice.call(demo.querySelectorAll("#nb-split-list .nb-split-row"));
      var count = demo.querySelector("#nb-split-count");
      function draw() {
        var paid = rows.filter(function (r) { return r.classList.contains("on"); }).length;
        if (count) count.textContent = paid === rows.length ? "Settled" : paid + " of " + rows.length + " paid";
      }
      rows.forEach(function (r) {
        r.addEventListener("click", function () {
          var on = !r.classList.contains("on");
          r.classList.toggle("on", on);
          var ico = r.querySelector(".nb-split-ico .gl-ico");
          if (ico) ico.outerHTML = I(on ? "checkCircle" : "radioOutline", "gl-ico");
          var small = r.querySelector("small");
          if (small) small.textContent = on ? "Paid" : "$28.00";
          draw();
        });
      });
      draw();
    };

HANDLERS.SeatMap = function (card, demo) {
      var readout = demo.querySelector("#nb-seat-readout");
      var seats = Array.prototype.slice.call(demo.querySelectorAll(".nb-seat:not([disabled])"));
      seats.forEach(function (s) {
        s.addEventListener("click", function () {
          seats.forEach(function (o) { o.classList.remove("on"); o.setAttribute("aria-pressed", "false"); });
          s.classList.add("on");
          s.setAttribute("aria-pressed", "true");
          if (readout) readout.textContent = "Seat " + s.getAttribute("data-seat");
        });
      });
    };

HANDLERS.MealRow = function (card, demo) {
      var btn = demo.querySelector("#nb-meal-log");
      if (!btn) return;
      btn.addEventListener("click", function () {
        var on = !btn.classList.contains("on");
        btn.classList.toggle("on", on);
        btn.setAttribute("aria-pressed", String(on));
        btn.innerHTML = I(on ? "check" : "add") + "<span>" + (on ? "Logged" : "Log") + "</span>";
        btn.setAttribute("aria-label", on ? "Lunch logged, tap to undo" : "Log Lunch");
      });
    };


HANDLERS.VideoTrimmer = function (card, demo) {
      var strip = demo.querySelector("#nb-trim-strip");
      var win = demo.querySelector("#nb-trim-window");
      var sel = demo.querySelector("#nb-trim-sel");
      var start = demo.querySelector("#nb-trim-start");
      var end = demo.querySelector("#nb-trim-end");
      if (!strip || !win || !start || !end) return;
      function draw() {
        var s = Number(start.value), e = Number(end.value);
        if (e < s + 8) { e = s + 8; if (e > 100) { e = 100; s = e - 8; start.value = String(s); } end.value = String(e); }
        win.style.left = s + "%";
        win.style.width = (e - s) + "%";
        var secs = Math.round(42 * (e - s) / 100);
        if (sel) sel.textContent = Math.floor(secs / 60) + ":" + (secs % 60 < 10 ? "0" : "") + (secs % 60);
      }
      start.addEventListener("input", draw);
      end.addEventListener("input", draw);
      draw();
    };

HANDLERS.IndexScrubber = function (card, demo) {
      var bubble = demo.querySelector("#nb-idx-bubble");
      var buttons = Array.prototype.slice.call(demo.querySelectorAll(".nb-idx-btn"));
      buttons.forEach(function (b) {
        b.addEventListener("click", function () {
          buttons.forEach(function (o) { o.classList.toggle("on", o === b); o.setAttribute("aria-pressed", String(o === b)); });
          if (bubble) bubble.textContent = b.getAttribute("data-letter");
        });
      });
    };

HANDLERS.ReplyPreview = function (card, demo) {
      var row = demo.querySelector("#nb-reply-row");
      var close = demo.querySelector("#nb-reply-close");
      var cleared = demo.querySelector("#nb-reply-cleared");
      if (!row || !close) return;
      close.addEventListener("click", function () {
        row.hidden = true;
        if (cleared) cleared.hidden = false;
      });
    };

HANDLERS.PinnedBanner = function (card, demo) {
      var btn = demo.querySelector("#nb-pin-toggle");
      var chev = demo.querySelector("#nb-pin-chev");
      if (!btn) return;
      btn.addEventListener("click", function () {
        var open = !btn.classList.contains("open");
        btn.classList.toggle("open", open);
        btn.setAttribute("aria-expanded", String(open));
        if (chev) chev.innerHTML = I(open ? "chevronUp" : "chevronDown");
      });
    };

HANDLERS.RecoveryCodes = function (card, demo) {
      var btn = demo.querySelector("#nb-codes-copy");
      if (!btn) return;
      btn.addEventListener("click", function () {
        btn.innerHTML = I("check") + "<span>Copied</span>";
        btn.setAttribute("aria-label", "Copied");
      });
    };

HANDLERS.LoginAlert = function (card, demo) {
      var actions = demo.querySelector("#nb-login-actions");
      var result = demo.querySelector("#nb-login-result");
      var ok = demo.querySelector("#nb-login-approve");
      var no = demo.querySelector("#nb-login-deny");
      if (!actions || !result) return;
      function settle(text) {
        actions.hidden = true;
        result.hidden = false;
        result.textContent = text;
      }
      if (ok) ok.addEventListener("click", function () { settle("Approved. Other sessions were signed out."); });
      if (no) no.addEventListener("click", function () { settle("Secured. Every session was signed out and a password reset is on its way."); });
    };

HANDLERS.CodeTabs = function (card, demo) {
      var tabs = [demo.querySelector("#nb-code-0"), demo.querySelector("#nb-code-1")];
      var panel = demo.querySelector("#nb-code-panel");
      var copy = demo.querySelector("#nb-code-copy");
      var codes = ["let button = VLButton(\"Continue\") { }", "VLButton(title = \"Continue\", onClick = { })"];
      if (!panel) return;
      tabs.forEach(function (t, i) {
        if (!t) return;
        t.addEventListener("click", function () {
          tabs.forEach(function (o, j) {
            if (!o) return;
            o.classList.toggle("on", j === i);
            o.setAttribute("aria-pressed", String(j === i));
          });
          panel.textContent = codes[i];
        });
      });
      if (copy) copy.addEventListener("click", function () {
        copy.innerHTML = I("check");
        copy.setAttribute("aria-label", "Copied");
      });
    };

HANDLERS.BundleCard = function (card, demo) {
      var btn = demo.querySelector("#nb-bundle-add");
      if (!btn) return;
      btn.addEventListener("click", function () {
        btn.innerHTML = I("check") + "<span>Added</span>";
        btn.setAttribute("aria-label", "Bundle added");
        btn.disabled = true;
      });
    };

HANDLERS.AvailabilityGrid = function (card, demo) {
      var count = demo.querySelector("#nb-avail-count");
      var cells = Array.prototype.slice.call(demo.querySelectorAll(".nb-avail-cell"));
      function draw() {
        var open = cells.filter(function (c) { return c.classList.contains("on"); }).length;
        if (count) count.textContent = open + " slots open this week";
      }
      cells.forEach(function (c) {
        c.addEventListener("click", function () {
          var on = !c.classList.contains("on");
          c.classList.toggle("on", on);
          c.setAttribute("aria-pressed", String(on));
          draw();
        });
      });
      draw();
    };

HANDLERS.KanbanColumn = function (card, demo) {
      var toggle = demo.querySelector("#nb-kanban-toggle");
      var cards = demo.querySelector("#nb-kanban-cards");
      var add = demo.querySelector("#nb-kanban-add");
      if (!toggle || !cards) return;
      toggle.addEventListener("click", function () {
        var hide = !cards.hidden;
        cards.hidden = hide;
        toggle.setAttribute("aria-expanded", String(!hide));
        toggle.setAttribute("aria-label", hide ? "Expand In progress" : "Collapse In progress");
        toggle.innerHTML = I(hide ? "chevronRight" : "chevronDown");
      });
      if (add) add.addEventListener("click", function () {
        var el = document.createElement("div");
        el.className = "nb-kanban-card";
        el.innerHTML = "<b>New card</b><small>Just added</small>";
        cards.appendChild(el);
      });
    };

HANDLERS.VaccineRow = function (card, demo) {
      var btn = demo.querySelector("#nb-vacc-btn");
      var ico = demo.querySelector("#nb-vacc-ico");
      if (!btn) return;
      btn.addEventListener("click", function () {
        btn.classList.add("done");
        btn.textContent = "Done";
        btn.disabled = true;
        if (ico) ico.innerHTML = I("checkCircle", "gl-ico");
      });
    };

HANDLERS.CodeTabs = function (card, demo) {
      var tabs = [demo.querySelector("#nb-code-0"), demo.querySelector("#nb-code-1")];
      var panel = demo.querySelector("#nb-code-panel");
      var copy = demo.querySelector("#nb-code-copy");
      var codes = ["let button = VLButton(\"Continue\") { }", "VLButton(title = \"Continue\", onClick = { })"];
      if (!panel) return;
      tabs.forEach(function (t, i) {
        if (!t) return;
        t.addEventListener("click", function () {
          tabs.forEach(function (o, j) {
            if (!o) return;
            o.classList.toggle("on", j === i);
            o.setAttribute("aria-pressed", String(j === i));
          });
          panel.textContent = codes[i];
        });
      });
      if (copy) copy.addEventListener("click", function () {
        copy.innerHTML = I("check");
        copy.setAttribute("aria-label", "Copied");
      });
    };

HANDLERS.BundleCard = function (card, demo) {
      var btn = demo.querySelector("#nb-bundle-add");
      if (!btn) return;
      btn.addEventListener("click", function () {
        btn.innerHTML = I("check") + "<span>Added</span>";
        btn.setAttribute("aria-label", "Bundle added");
        btn.disabled = true;
      });
    };

HANDLERS.AvailabilityGrid = function (card, demo) {
      var count = demo.querySelector("#nb-avail-count");
      var cells = Array.prototype.slice.call(demo.querySelectorAll(".nb-avail-cell"));
      function draw() {
        var open = cells.filter(function (c) { return c.classList.contains("on"); }).length;
        if (count) count.textContent = open + " slots open this week";
      }
      cells.forEach(function (c) {
        c.addEventListener("click", function () {
          var on = !c.classList.contains("on");
          c.classList.toggle("on", on);
          c.setAttribute("aria-pressed", String(on));
          draw();
        });
      });
      draw();
    };

HANDLERS.KanbanColumn = function (card, demo) {
      var toggle = demo.querySelector("#nb-kanban-toggle");
      var cards = demo.querySelector("#nb-kanban-cards");
      var add = demo.querySelector("#nb-kanban-add");
      if (!toggle || !cards) return;
      toggle.addEventListener("click", function () {
        var hide = !cards.hidden;
        cards.hidden = hide;
        toggle.setAttribute("aria-expanded", String(!hide));
        toggle.setAttribute("aria-label", hide ? "Expand In progress" : "Collapse In progress");
        toggle.innerHTML = I(hide ? "chevronRight" : "chevronDown");
      });
      if (add) add.addEventListener("click", function () {
        var el = document.createElement("div");
        el.className = "nb-kanban-card";
        el.innerHTML = "<b>New card</b><small>Just added</small>";
        cards.appendChild(el);
      });
    };

HANDLERS.VaccineRow = function (card, demo) {
      var btn = demo.querySelector("#nb-vacc-btn");
      var ico = demo.querySelector("#nb-vacc-ico");
      if (!btn) return;
      btn.addEventListener("click", function () {
        btn.classList.add("done");
        btn.textContent = "Done";
        btn.disabled = true;
        if (ico) ico.innerHTML = I("checkCircle", "gl-ico");
      });
    };


  render();
  wirePageFeatures();
  syncChips();
  applyFilter();

  // Wire every sample that has controls or live behaviour.
  Object.keys(HANDLERS).forEach(function (name) {
    var card = cards[name];
    if (!card) return;
    try {
      HANDLERS[name](card, card.querySelector(".demo"));
    } catch (e) {
      if (window.console && console.error) console.error("GLÆ sample " + name, e);
    }
  });
})();
