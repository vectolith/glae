/* GLÆ showcase enhancements v1.0.0: usage snippets with copy, deep links, sticky
   group filter chips, keyboard focus order, search count and back to top. Loads last. */
(function () {
  var main = document.getElementById("main");
  if (!main) return;

  var cards = Array.prototype.slice.call(main.querySelectorAll("article.comp"));
  if (!cards.length) return;

  // Canonical descriptions from the specs, so cards never drift from the contract.
  if (window.GL_DESCRIPTIONS) {
    cards.forEach(function (card) {
      var h = card.querySelector("h3");
      var name = h ? h.textContent.trim() : "";
      var text = name && window.GL_DESCRIPTIONS[name];
      if (!text) return;
      var p = card.querySelector(".desc");
      if (p) p.textContent = text;
    });
  }

  // Wire the interactive controls that the earlier passes leave to the page.
  (function () {
    var send = document.getElementById("send");
    if (send) send.addEventListener("click", function () {
      var f = document.getElementById("field");
      if (f) { f.value = ""; f.focus(); }
    });
    var chip = document.getElementById("accountchip");
    if (chip) chip.addEventListener("click", function () {
      var open = chip.classList.toggle("open");
      chip.style.borderColor = open ? "var(--line-strong)" : "";
      chip.setAttribute("aria-expanded", open ? "true" : "false");
    });
  })();

  function slug(s) {
    return String(s).toLowerCase().replace(/[^a-z0-9]+/g, "-").replace(/^-+|-+$/g, "");
  }
  function el(tag, cls, text) {
    var n = document.createElement(tag);
    if (cls) n.className = cls;
    if (text != null) n.textContent = text;
    return n;
  }
  function copyText(text) {
    if (navigator.clipboard && navigator.clipboard.writeText) return navigator.clipboard.writeText(text).catch(function () {});
    try {
      var ta = document.createElement("textarea");
      ta.value = text; ta.setAttribute("readonly", ""); ta.style.position = "fixed"; ta.style.opacity = "0";
      document.body.appendChild(ta); ta.select(); document.execCommand("copy"); ta.remove();
    } catch (e) {}
    return Promise.resolve();
  }

  var style = document.createElement("style");
  style.textContent = [
    ".skip{position:absolute;left:-999px;top:8px;z-index:50;padding:10px 16px;border-radius:999px;background:var(--accent);color:var(--on-accent);font-weight:600;font-size:12px;text-decoration:none}",
    ".skip:focus{left:16px}",
    "html{scroll-behavior:smooth}@media (prefers-reduced-motion:reduce){html{scroll-behavior:auto}}",
    "#main:focus{outline:none}",
    "a:focus-visible,button:focus-visible,input:focus-visible,textarea:focus-visible,summary:focus-visible,[tabindex]:focus-visible{outline:2px solid var(--ink);outline-offset:2px}",
    ".glindex{position:sticky;top:10px;z-index:20;display:flex;gap:6px;overflow-x:auto;padding:6px;margin:14px 0 4px;border-radius:999px;scrollbar-width:none;-webkit-overflow-scrolling:touch}",
    ".glindex::-webkit-scrollbar{display:none}",
    ".glindex button{flex:none;display:inline-flex;align-items:center;height:30px;padding:0 12px;border-radius:999px;border:0;background:none;color:var(--mute);font-family:var(--font-heading);font-size:11px;font-weight:600;cursor:pointer;white-space:nowrap}",
    ".glindex button.on,.glindex button.here,.glindex button:hover{color:var(--paper);background:var(--ink)}",
    ".glcount{margin:8px 2px 0;font-size:11px;color:var(--mute);min-height:14px}",
    ".comp{position:relative}",
    ".comp .anchor{margin-left:auto;display:inline-flex;align-items:center;gap:4px;min-height:28px;padding:0 8px;border-radius:999px;border:1px solid var(--line);background:none;color:var(--mute);font-family:var(--font-heading);font-size:10px;font-weight:600;text-decoration:none;cursor:pointer}",
    ".comp .anchor:hover{color:var(--ink);border-color:var(--line-strong)}",
    ".comp:target{scroll-margin-top:80px}",
    ".comp.flash{box-shadow:0 0 0 1px var(--ink),0 0 0 5px color-mix(in srgb,var(--ink) 8%,transparent);border-radius:18px}",
    ".usage{margin-top:10px;border-top:1px solid var(--line);padding-top:8px}",
    ".usage summary{cursor:pointer;font-family:var(--font-heading);font-size:10.5px;font-weight:600;letter-spacing:.06em;color:var(--mute);text-transform:uppercase;min-height:28px;display:flex;align-items:center}",
    ".usage summary:hover{color:var(--ink)}",
    ".usage-grid{display:grid;grid-template-columns:1fr 1fr;gap:8px;margin-top:8px}",
    "@media (max-width:720px){.usage-grid{grid-template-columns:1fr}}",
    ".usage-col{min-width:0;border:1px solid var(--line);border-radius:12px;background:color-mix(in srgb,var(--ink) 3%,transparent);overflow:hidden}",
    ".usage-head{display:flex;align-items:center;justify-content:space-between;gap:8px;padding:6px 8px 6px 10px;border-bottom:1px solid var(--line);font-family:var(--font-heading);font-size:10px;font-weight:600;letter-spacing:.08em;color:var(--mute);text-transform:uppercase}",
    ".copybtn{display:inline-flex;align-items:center;gap:4px;min-height:28px;padding:0 10px;border-radius:999px;border:1px solid var(--line);background:var(--surface-2);color:var(--ink);font-family:var(--font-heading);font-size:10px;font-weight:600;cursor:pointer}",
    ".copybtn:hover{border-color:var(--line-strong)}",
    ".copybtn.done{background:var(--accent);color:var(--on-accent);border-color:transparent}",
    ".usage pre{margin:0;padding:10px;overflow-x:auto;font-family:ui-monospace,\"SF Mono\",Menlo,monospace;font-size:11px;line-height:1.5;color:var(--body);white-space:pre;tab-size:2}",
    ".totop{position:fixed;right:18px;bottom:22px;z-index:25;display:none;align-items:center;justify-content:center;width:44px;height:44px;border-radius:999px;border:1px solid var(--glass-edge);background:var(--glass-fill);box-shadow:var(--glass-sheen),var(--glass-shadow);color:var(--ink);text-decoration:none;font-size:16px}",
    ".totop.show{display:flex}",
    ".comp.hide{display:none}.group.hide{display:none}"
  ].join("\n");
  document.head.appendChild(style);

  var seen = {};
  function uniqueId(base) {
    if (!seen[base]) { seen[base] = 1; return base; }
    seen[base] += 1; return base + "-" + seen[base];
  }

  // Skip link and top anchor
  var page = document.querySelector(".page") || document.body;
  page.id = page.id || "top";
  var skip = el("a", "skip", "Skip to components");
  skip.href = "#main";
  document.body.insertBefore(skip, document.body.firstChild);
  main.setAttribute("tabindex", "-1");

  // Enhance each card: anchor, snippet block
  cards.forEach(function (card) {
    var h = card.querySelector("h3");
    var name = h ? h.textContent.trim() : "";
    if (!name) return;
    var id = uniqueId(slug(name));
    card.id = id;

    var descEl = card.querySelector(".desc");
    card.dataset.search = name.toLowerCase();
    card.dataset.desc = (descEl ? descEl.textContent : "").toLowerCase();

    var head = card.querySelector(".chead");
    if (head) {
      var anchor = el("a", "anchor", "#");
      anchor.href = "#" + id;
      anchor.setAttribute("aria-label", "Link to " + name);
      anchor.title = "Copy link to " + name;
      anchor.addEventListener("click", function (ev) {
        ev.preventDefault();
        var url = location.href.split("#")[0] + "#" + id;
        if (history.replaceState) history.replaceState(null, "", "#" + id); else location.hash = id;
        copyText(url);
        anchor.textContent = "Copied";
        clearTimeout(anchor._t);
        anchor._t = setTimeout(function () { anchor.textContent = "#"; }, 1400);
        var target = document.getElementById(id);
        if (target && target.scrollIntoView) target.scrollIntoView({ block: "start" });
      });
      head.appendChild(anchor);
    }

    var snippets = window.GL_SNIPPETS && window.GL_SNIPPETS[name];
    if (snippets) {
      var details = el("details", "usage");
      details.appendChild(el("summary", "", "Usage"));
      var grid = el("div", "usage-grid");
      [["SwiftUI", snippets.swift, "swift"], ["Compose", snippets.kotlin, "kotlin"]].forEach(function (row) {
        var col = el("div", "usage-col");
        var uhead = el("div", "usage-head");
        uhead.appendChild(el("span", "", row[0]));
        var btn = el("button", "copybtn", "Copy");
        btn.type = "button";
        btn.setAttribute("aria-label", "Copy " + row[0] + " usage for " + name);
        btn.addEventListener("click", function () {
          copyText(row[1]).then(function () {
            btn.textContent = "Copied";
            btn.classList.add("done");
            clearTimeout(btn._t);
            btn._t = setTimeout(function () { btn.textContent = "Copy"; btn.classList.remove("done"); }, 1500);
          });
        });
        uhead.appendChild(btn);
        col.appendChild(uhead);
        var pre = el("pre");
        var code = el("code", "", row[1]);
        code.setAttribute("data-lang", row[2]);
        pre.appendChild(code);
        col.appendChild(pre);
        grid.appendChild(col);
      });
      details.appendChild(grid);
      card.appendChild(details);
    }
  });

  // Sticky group filter chips
  var groups = Array.prototype.slice.call(main.querySelectorAll("section.group"));
  var index = el("nav", "glass glindex");
  index.id = "glindex";
  index.setAttribute("aria-label", "Filter components by group");
  var activeGroup = null;
  var allChip = el("button", "on", "All");
  allChip.type = "button";
  allChip.dataset.target = "";
  allChip.setAttribute("aria-pressed", "true");
  allChip.addEventListener("click", function () {
    activeGroup = null;
    syncChips();
    applyFilter();
  });
  index.appendChild(allChip);
  groups.forEach(function (g, i) {
    var h2 = g.querySelector("h2");
    var label = h2 ? h2.textContent.replace(/\d+\s*$/, "").trim() : "Group " + (i + 1);
    var gid = uniqueId("group-" + slug(label));
    g.id = gid;
    var chipBtn = el("button", "", label);
    chipBtn.type = "button";
    chipBtn.dataset.target = gid;
    chipBtn.setAttribute("aria-pressed", "false");
    chipBtn.addEventListener("click", function () {
      activeGroup = activeGroup === gid ? null : gid;
      syncChips();
      applyFilter();
    });
    index.appendChild(chipBtn);
  });
  function syncChips() {
    Array.prototype.forEach.call(index.querySelectorAll("button"), function (b) {
      var on = (!b.dataset.target && activeGroup === null) || (b.dataset.target && b.dataset.target === activeGroup);
      b.classList.toggle("on", on);
      b.setAttribute("aria-pressed", on ? "true" : "false");
      b.classList.remove("here");
    });
  }
  var header = document.querySelector(".sitehead");
  if (header && header.parentNode) header.parentNode.insertBefore(index, header.nextSibling);
  else main.parentNode.insertBefore(index, main);

  var countEl = el("div", "glcount");
  countEl.id = "glcount";
  countEl.setAttribute("role", "status");
  countEl.setAttribute("aria-live", "polite");
  if (index.parentNode) index.parentNode.insertBefore(countEl, index.nextSibling);

  function visibleCount() {
    return cards.filter(function (c) { return !c.classList.contains("hide"); }).length;
  }
  function updateCount() {
    var total = cards.length, shown = visibleCount();
    countEl.textContent = shown === total ? total + " components" : shown + " of " + total + " components";
  }
  updateCount();
  syncChips();

  // Search and group filter: keyboard shortcut, clear on Escape, live count
  var finder = document.getElementById("finder");
  function applyFilter() {
    var term = finder ? finder.value.trim().toLowerCase() : "";
    groups.forEach(function (g) {
      var matches = 0, shown = 0;
      var inGroup = !activeGroup || activeGroup === g.id;
      g.querySelectorAll("article.comp").forEach(function (card) {
        var hay = (card.dataset.search || "") + " " + (card.dataset.desc || "");
        var matched = !term || hay.indexOf(term) !== -1;
        if (matched) matches += 1;
        var ok = matched && inGroup;
        card.classList.toggle("hide", !ok);
        if (ok) shown += 1;
      });
      g.classList.toggle("hide", shown === 0);
      var chip = index.querySelector('button[data-target="' + g.id + '"]');
      if (chip) chip.classList.toggle("hide", matches === 0);
    });
    updateCount();
  }
  if (finder) {
    finder.addEventListener("input", applyFilter);
    finder.setAttribute("aria-controls", "main");
  }
  document.addEventListener("keydown", function (ev) {
    var tag = (ev.target && ev.target.tagName) || "";
    var typing = tag === "INPUT" || tag === "TEXTAREA" || (ev.target && ev.target.isContentEditable);
    if (ev.key === "/" && !typing && finder) {
      ev.preventDefault(); finder.focus(); finder.select();
    } else if (ev.key === "Escape" && document.activeElement === finder) {
      finder.value = ""; applyFilter(); finder.blur();
    }
  });

  // Active group highlight in the index while no chip filter is selected
  if ("IntersectionObserver" in window) {
    var links = Array.prototype.slice.call(index.querySelectorAll("button[data-target]")).filter(function (b) {
      return b.dataset.target;
    });
    var io = new IntersectionObserver(function (entries) {
      if (activeGroup) return;
      entries.forEach(function (en) {
        if (!en.isIntersecting) return;
        links.forEach(function (l) { l.classList.toggle("here", l.dataset.target === en.target.id); });
      });
    }, { rootMargin: "-80px 0px -70% 0px", threshold: 0 });
    groups.forEach(function (g) { io.observe(g); });
  }

  // Deep links
  function openHash() {
    var raw = location.hash ? location.hash.slice(1) : "";
    if (!raw) return;
    var id;
    try { id = decodeURIComponent(raw); } catch (e) { id = raw; }
    var target = document.getElementById(id) || document.getElementById(slug(id));
    if (!target) return;
    var card = target.closest ? target.closest("article.comp") : null;
    if (card && activeGroup) {
      activeGroup = null;
      syncChips();
      applyFilter();
    }
    if (card) {
      var details = card.querySelector("details.usage");
      if (details) details.open = true;
      card.classList.add("flash");
      setTimeout(function () { card.classList.remove("flash"); }, 1800);
    }
    if (target.scrollIntoView) target.scrollIntoView({ block: "start" });
  }
  window.addEventListener("hashchange", openHash);
  openHash();

  // Back to top
  var totop = el("a", "totop", "↑");
  totop.href = "#top";
  totop.setAttribute("aria-label", "Back to top");
  totop.title = "Back to top";
  document.body.appendChild(totop);
  function onScroll() {
    var y = window.pageYOffset || document.documentElement.scrollTop || 0;
    totop.classList.toggle("show", y > 600);
  }
  window.addEventListener("scroll", onScroll, { passive: true });
  onScroll();
})();
