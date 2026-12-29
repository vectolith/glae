(function () {
  var P = window.__polish, demo = P.demo, card = P.card, toast = P.toast;
  // Sheet: opens over a scrim, closes from the scrim or Close
  var sd = demo("Sheet");
  if (sd) {
    sd.innerHTML = '<div class="gsheetstage" id="gsheetstage" hidden><div class="glass sheet"><i></i>' +
      '<div style="font-family:var(--font-heading);font-size:13px;font-weight:600">Share this item</div>' +
      '<button class="gsheetclose" id="gsheetclose" aria-label="Close sheet">Close</button></div></div>' +
      '<button class="gopen" id="gsheetopen">Open sheet</button>';
    var st = document.getElementById("gsheetstage"), op = document.getElementById("gsheetopen");
    function sheet(open) { st.hidden = !open; op.hidden = open; }
    op.addEventListener("click", function () { sheet(true); });
    document.getElementById("gsheetclose").addEventListener("click", function () { sheet(false); });
    st.addEventListener("click", function (e) { if (e.target === st) sheet(false); });
  }

  // Toast: trigger from a button
  var td = demo("Toast");
  if (td) {
    var tb = document.createElement("button"); tb.className = "gopen"; tb.textContent = "Show toast";
    tb.addEventListener("click", function () { toast("Copied"); }); td.appendChild(tb);
  }

  // AccountChip: toggles an account menu
  var ad = demo("AccountChip");
  if (ad) {
    ad.style.flexDirection = "column"; ad.style.alignItems = "flex-start";
    var chip = ad.querySelector(".accountchip"), am = document.createElement("div");
    am.className = "glass ctxmenu"; am.hidden = true;
    am.innerHTML = '<button>Profile</button><button>Settings</button><button class="danger">Sign out</button>';
    ad.appendChild(am);
    if (chip) {
      chip.setAttribute("aria-expanded", "false");
      chip.addEventListener("click", function () { am.hidden = !am.hidden; chip.setAttribute("aria-expanded", String(!am.hidden)); });
    }
    am.querySelectorAll("button").forEach(function (b) {
      b.addEventListener("click", function () { am.hidden = true; chip.setAttribute("aria-expanded", "false"); toast(b.textContent.trim()); });
    });
  }

  // FloatingActionButton: expands its actions
  var fd = demo("FloatingActionButton");
  if (fd) {
    var fab = fd.querySelector(".fab"), acts = document.createElement("div");
    acts.hidden = true; acts.style.cssText = "display:flex;gap:8px;align-items:center";
    acts.innerHTML = '<button class="gopen">New item</button><button class="gopen">Upload</button>';
    fd.appendChild(acts);
    if (fab) {
      fab.setAttribute("aria-expanded", "false");
      fab.addEventListener("click", function () {
        var open = acts.hidden; acts.hidden = !open;
        fab.setAttribute("aria-expanded", String(open));
        fab.setAttribute("aria-label", open ? "Close actions" : "Add");
        fab.textContent = open ? "\u00d7" : "+";
      });
    }
    acts.querySelectorAll("button").forEach(function (b) { b.addEventListener("click", function () { toast(b.textContent.trim()); }); });
  }

  // Breadcrumb: tapping an ancestor makes it current
  var brd = demo("Breadcrumb");
  if (brd) {
    var crumbs = brd.querySelector(".crumbs");
    if (crumbs) crumbs.querySelectorAll("button").forEach(function (b) {
      b.addEventListener("click", function () {
        var cur = crumbs.querySelector(".cur");
        if (!cur) return;
        var span = document.createElement("span"); span.className = "cur"; span.textContent = b.textContent.trim();
        var btn = document.createElement("button"); btn.textContent = cur.textContent;
        b.replaceWith(span); cur.replaceWith(btn);
      });
    });
  }

  // NotificationItem: rows toggle read, action confirms
  var ntd = demo("NotificationItem");
  if (ntd) {
    ntd.querySelectorAll(".nrow").forEach(function (row) {
      row.style.cursor = "pointer";
      row.addEventListener("click", function () {
        row.classList.toggle("unread");
        var dot = row.querySelector(".ndot"); if (dot) dot.style.display = row.classList.contains("unread") ? "inline-block" : "none";
      });
    });
    var na = ntd.querySelector(".naction");
    if (na) na.addEventListener("click", function (e) { e.stopPropagation(); toast("Receipt opened"); });
  }

  // SectionHeader and EmptyState actions respond
  var shd = demo("SectionHeader");
  if (shd) { var shb = shd.querySelector("button"); if (shb) shb.addEventListener("click", function () { shb.textContent = "Showing all"; toast("Showing all"); }); }
  var ed = demo("EmptyState");
  if (ed) { var cta = ed.querySelector(".cta"); if (cta) cta.addEventListener("click", function () { toast("Exploring"); }); }

  // Checklist: every item toggles
  var ckd = demo("Checklist");
  if (ckd) ckd.querySelectorAll(".ck").forEach(function (row) {
    function toggle() { row.classList.toggle("done"); row.setAttribute("aria-checked", row.classList.contains("done") ? "true" : "false"); }
    row.setAttribute("role", "checkbox"); row.setAttribute("tabindex", "0");
    row.setAttribute("aria-checked", row.classList.contains("done") ? "true" : "false");
    row.addEventListener("click", toggle);
    row.addEventListener("keydown", function (e) { if (e.key === " " || e.key === "Enter") { e.preventDefault(); toggle(); } });
  });
})();
