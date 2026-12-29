

/* Generalisation and interactivity polish: generic BottomNav sample and live demos for
   interactive components. Runs after every group is mounted. */
(function () {
  var main = document.getElementById("main"); if (!main) return;
  var css = document.createElement("style");
  css.textContent = ".gnav{display:inline-flex;gap:4px;padding:6px;border-radius:999px;position:static;transform:none}" +
    ".gnav button{display:flex;flex-direction:column;align-items:center;justify-content:center;gap:2px;min-width:52px;min-height:44px;padding:4px 10px;background:none;border:0;border-radius:999px;color:var(--mute);cursor:pointer;font-family:var(--font-heading);font-size:10px;font-weight:600}" +
    ".gnav button .ic{position:relative;display:grid;place-items:center}" +
    ".gnav button svg{width:18px;height:18px;display:block}" +
    ".gnav button.on{color:var(--ink);background:color-mix(in srgb,var(--ink) 12%,transparent)}" +
    ".gnav button[disabled]{opacity:.45;cursor:default}" +
    ".gnav .gbadge{position:absolute;top:-5px;right:-10px;min-width:15px;height:15px;padding:0 4px;display:grid;place-items:center;border-radius:999px;background:var(--surface-2);border:1px solid var(--line);font-size:9px;font-weight:700;color:var(--ink)}" +
    ".gnav .gdot{position:absolute;top:-2px;right:-4px;width:6px;height:6px;border-radius:999px;background:var(--ink)}" +
    ".gnav-row{display:flex;flex-direction:column;gap:10px;align-items:center}" +
    ".gcap{font-size:11px;color:var(--mute)}" +
    ".gtoast{position:fixed;left:50%;bottom:22px;transform:translateX(-50%);z-index:99;padding:10px 16px;border-radius:999px;background:var(--glass-fill);border:1px solid var(--glass-edge);box-shadow:var(--glass-sheen),var(--glass-shadow);backdrop-filter:blur(14px);-webkit-backdrop-filter:blur(14px);font-size:12px;font-weight:600;color:var(--ink)}" +
    ".gsheetstage{position:relative;height:170px;border-radius:16px;background:color-mix(in srgb,var(--vl-theme-scrim) 60%,transparent);overflow:hidden}" +
    ".gsheetstage .sheet{position:absolute;left:0;right:0;bottom:0;height:auto;padding:18px 14px 16px;border-radius:20px 20px 0 0}" +
    ".gsheetstage .gsheetclose{position:absolute;right:6px;top:6px;min-width:44px;min-height:44px;border:0;background:none;color:var(--mute);cursor:pointer;font-size:12px}" +
    ".gopen{min-height:44px;padding:0 16px;border-radius:999px;border:1px solid var(--line);background:none;color:var(--ink);font-family:var(--font-heading);font-size:12px;font-weight:600;cursor:pointer}" +
    ".ck{cursor:pointer;user-select:none}";
  document.head.appendChild(css);

  var cards = Array.prototype.slice.call(main.querySelectorAll("article.comp"));
  function card(n) { return cards.filter(function (c) { var h = c.querySelector("h3"); return h && h.textContent.trim() === n; })[0]; }
  function demo(n) { var c = card(n); return c ? c.querySelector(".demo") : null; }
  function toast(msg) {
    var t = document.querySelector(".gtoast");
    if (!t) { t = document.createElement("div"); t.className = "gtoast"; t.setAttribute("role", "status"); document.body.appendChild(t); }
    t.textContent = msg; t.hidden = false; clearTimeout(t._h);
    t._h = setTimeout(function () { t.hidden = true; }, 1500);
  }

  // BottomNav: general navigation pill for any app
  var nd = demo("BottomNav");
  if (nd) {
    var c = card("BottomNav");
    if (c && c.querySelector(".desc")) c.querySelector(".desc").textContent = "Floating Liquid Glass navigation pill for any app: 2 or more destinations with icons, optional labels, count badges or dots, one active item, disabled items and press feedback.";
    var ic = {
      home: '<svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.7" stroke-linecap="round" stroke-linejoin="round"><path d="M3 10.5L12 3l9 7.5"/><path d="M5.5 9.5V20h13V9.5"/></svg>',
      search: '<svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8" stroke-linecap="round"><circle cx="11" cy="11" r="6.5"/><path d="M16 16l4.5 4.5"/></svg>',
      lib: '<svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.7" stroke-linecap="round" stroke-linejoin="round"><rect x="3" y="4" width="7" height="16" rx="1.5"/><rect x="14" y="4" width="7" height="16" rx="1.5"/></svg>',
      bell: '<svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.7" stroke-linecap="round" stroke-linejoin="round"><path d="M6 16V11a6 6 0 0112 0v5l2 2H4z"/><path d="M10 21h4"/></svg>',
      user: '<svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.7" stroke-linecap="round" stroke-linejoin="round"><circle cx="12" cy="8" r="3.5"/><path d="M5 20c0-3.4 3.1-5.5 7-5.5s7 2.1 7 5.5"/></svg>'
    };
    nd.innerHTML = '<div class="gnav-row"><div class="glass gnav" id="gnav" role="tablist" aria-label="Primary navigation">' +
      '<button class="on" role="tab" aria-selected="true" data-l="Home"><span class="ic">' + ic.home + '</span>Home</button>' +
      '<button role="tab" aria-selected="false" data-l="Search"><span class="ic">' + ic.search + '</span>Search</button>' +
      '<button role="tab" aria-selected="false" data-l="Library"><span class="ic">' + ic.lib + '<span class="gbadge">12</span></span>Library</button>' +
      '<button role="tab" aria-selected="false" data-l="Alerts"><span class="ic">' + ic.bell + '<span class="gdot"></span></span>Alerts</button>' +
      '<button role="tab" aria-selected="false" data-l="Profile"><span class="ic">' + ic.user + '</span>Profile</button></div>' +
      '<div class="glass gnav" id="gnavmini" role="tablist" aria-label="Icon-only navigation">' +
      '<button class="on" role="tab" aria-selected="true" aria-label="Home">' + ic.home + '</button>' +
      '<button role="tab" aria-selected="false" aria-label="Search">' + ic.search + '</button>' +
      '<button role="tab" aria-selected="false" aria-label="Library" disabled>' + ic.lib + '</button></div>' +
      '<span class="gcap" id="gnavcap">Selected: Home</span></div>';
    var g = document.getElementById("gnav");
    g.querySelectorAll("button").forEach(function (b) {
      b.addEventListener("click", function () {
        g.querySelectorAll("button").forEach(function (x) { x.classList.remove("on"); x.setAttribute("aria-selected", "false"); });
        b.classList.add("on"); b.setAttribute("aria-selected", "true");
        document.getElementById("gnavcap").textContent = "Selected: " + b.dataset.l;
      });
    });
    var gm = document.getElementById("gnavmini");
    gm.querySelectorAll("button").forEach(function (b) {
      b.addEventListener("click", function () {
        if (b.disabled) return;
        gm.querySelectorAll("button").forEach(function (x) { x.classList.remove("on"); x.setAttribute("aria-selected", "false"); });
        b.classList.add("on"); b.setAttribute("aria-selected", "true");
      });
    });
  }

  // Button: press confirms
  var bd = demo("Button");
  if (bd) bd.querySelectorAll("button:not([disabled])").forEach(function (b) { b.addEventListener("click", function () { toast(b.textContent.trim()); }); });

  // TextField / Composer: send clears the field and confirms
  [["TextField"], ["Composer"]].forEach(function (p) {
    var d = demo(p[0]); if (!d) return;
    var input = d.querySelector("input"), send = d.querySelector(".send");
    if (input && send) send.addEventListener("click", function () {
      if (!input.value.trim()) { input.focus(); return; }
      toast("Sent: " + input.value.trim().slice(0, 24)); input.value = "";
    });
  });

  // ContextMenu: actions respond
  var cd = demo("ContextMenu");
  if (cd) {
    var cm = cd.querySelector(".ctxmenu"), cap = document.createElement("span");
    if (cm) {
      cap.className = "gcap"; cap.textContent = "Choose an action"; cd.appendChild(cap);
      cm.querySelectorAll("button").forEach(function (b) {
        b.addEventListener("click", function () {
          cm.querySelectorAll("button").forEach(function (x) { x.style.background = "none"; });
          b.style.background = "color-mix(in srgb,var(--ink) 10%,transparent)"; cap.textContent = "Selected: " + b.textContent.trim();
        });
      });
    }
  }
  window.__polish = { demo: demo, card: card, toast: toast };
})();
