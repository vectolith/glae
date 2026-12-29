/* Page enhancements: usage snippets with copy, deep links, sticky group index,
   keyboard focus order, search count and back to top. Loads after every other pass. */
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
      chip.style.borderColor = open ? "rgba(255,255,255,.55)" : "";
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
    ".skip{position:absolute;left:-999px;top:8px;z-index:50;padding:10px 16px;border-radius:999px;background:var(--ink);color:var(--paper);font-weight:600;font-size:12px;text-decoration:none}",
    ".skip:focus{left:16px}",
    "html{scroll-behavior:smooth}@media (prefers-reduced-motion:reduce){html{scroll-behavior:auto}}",
    "#main:focus{outline:none}",
    "a:focus-visible,button:focus-visible,input:focus-visible,textarea:focus-visible,summary:focus-visible,[tabindex]:focus-visible{outline:2px solid var(--ink);outline-offset:2px}",
    ".glindex{position:sticky;top:10px;z-index:20;display:flex;gap:6px;overflow-x:auto;padding:6px;margin:14px 0 4px;border-radius:999px;scrollbar-width:none;-webkit-overflow-scrolling:touch}",
    ".glindex::-webkit-scrollbar{display:none}",
    ".glindex a{flex:none;display:inline-flex;align-items:center;height:30px;padding:0 12px;border-radius:999px;color:var(--mute);font-family:var(--font-heading);font-size:11px;font-weight:600;text-decoration:none;white-space:nowrap}",
    ".glindex a.on,.glindex a:hover{color:var(--paper);background:var(--ink)}",
    ".glcount{margin:8px 2px 0;font-size:11px;color:var(--mute);min-height:14px}",
    ".comp{position:relative}",
    ".comp .anchor{margin-left:auto;display:inline-flex;align-items:center;gap:4px;min-height:28px;padding:0 8px;border-radius:999px;border:1px solid var(--line);background:none;color:var(--mute);font-family:var(--font-heading);font-size:10px;font-weight:600;text-decoration:none;cursor:pointer}",
    ".comp .anchor:hover{color:var(--ink);border-color:rgba(255,255,255,.45)}",
    ".comp:target{scroll-margin-top:80px}",
    ".comp.flash{box-shadow:0 0 0 1px var(--ink),0 0 0 5px rgba(255,255,255,.08);border-radius:18px}",
    ".usage{margin-top:10px;border-top:1px solid var(--line);padding-top:8px}",
    ".usage summary{cursor:pointer;font-family:var(--font-heading);font-size:10.5px;font-weight:600;letter-spacing:.06em;color:var(--mute);text-transform:uppercase;min-height:28px;display:flex;align-items:center}",
    ".usage summary:hover{color:var(--ink)}",
    ".usage-grid{display:grid;grid-template-columns:1fr 1fr;gap:8px;margin-top:8px}",
    "@media (max-width:720px){.usage-grid{grid-template-columns:1fr}}",
    ".usage-col{min-width:0;border:1px solid var(--line);border-radius:12px;background:rgba(255,255,255,.03);overflow:hidden}",
    ".usage-head{display:flex;align-items:center;justify-content:space-between;gap:8px;padding:6px 8px 6px 10px;border-bottom:1px solid var(--line);font-family:var(--font-heading);font-size:10px;font-weight:600;letter-spacing:.08em;color:var(--mute);text-transform:uppercase}",
    ".copybtn{display:inline-flex;align-items:center;gap:4px;min-height:28px;padding:0 10px;border-radius:999px;border:1px solid var(--line);background:var(--surface-2);color:var(--ink);font-family:var(--font-heading);font-size:10px;font-weight:600;cursor:pointer}",
    ".copybtn:hover{border-color:rgba(255,255,255,.5)}",
    ".copybtn.done{background:var(--ink);color:var(--paper);border-color:transparent}",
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

  // Sticky group index
  var groups = Array.prototype.slice.call(main.querySelectorAll("section.group"));
  var index = el("nav", "glass glindex");
  index.id = "glindex";
  index.setAttribute("aria-label", "Component groups");
  groups.forEach(function (g, i) {
    var h2 = g.querySelector("h2");
    var label = h2 ? h2.textContent.replace(/\d+\s*$/, "").trim() : "Group " + (i + 1);
    var gid = uniqueId("group-" + slug(label));
    g.id = gid;
    var link = el("a", "", label);
    link.href = "#" + gid;
    link.dataset.target = gid;
    index.appendChild(link);
  });
  var header = document.querySelector(".sitehead");
  if (header && header.parentNode)ÛÚXY\‹œ\™[›ÙKš[œÙ\™Y›Ü™J[™^XY\‹›™^ÚX›[™ÊNßBˆ[ÙHXZ[‹œ\™[›ÙKš[œÙ\™Y›Ü™J[™^XZ[ŠNÂ‚ˆ˜\ˆÛİ[[H[
™]ˆ‹™ÛÛİ[ŠNÂˆÛİ[[šYH™ÛÛİ[ÂˆÛİ[[œÙ]]šX]Jœ›ÛH‹œİ]\ÈŠNÂˆÛİ[[œÙ]]šX]J˜\šXK[]™H‹œÛ]HŠNÂˆYˆ
[™^œ\™[›ÙJH[™^œ\™[›ÙKš[œÙ\™Y›Ü™JÛİ[[[™^›™^ÚX›[™ÊNÂ‚ˆ[˜İ[Ûˆš\ÚX›PÛİ[

HÂˆ™]\›ˆØ\™Ë™š[\Š[˜İ[Ûˆ
ÊHÈ™]\›ˆXË˜Û\ÜÓ\İ˜ÛÛZ[œÊšYHŠNÈJK›[™İÂˆBˆ[˜İ[Ûˆ\]PÛİ[

HÂˆ˜\ˆİ[HØ\™Ë›[™İÚİÛˆHš\ÚX›PÛİ[

NÂˆÛİ[[^ÛÛ[HÚİÛˆOOHİ[Èİ[
ÈˆÛÛ\Û™[ÈˆˆÚİÛˆ
ÈˆÙˆˆ
Èİ[
ÈˆÛÛ\Û™[ÈÂˆBˆ\]PÛİ[

NÂ‚ˆËÈÙX\˜ÚˆÙ^X›Ø\™ÚÜİ]ÛX\ˆÛˆ\ØØ\K]™HÛİ[ˆ˜\ˆš[™\ˆHØİ[Y[™Ù][[Y[RY
™š[™\ˆŠNÂˆ[˜İ[Ûˆ\Qš[\Š
HÂˆ˜\ˆ\›HHš[™\ˆÈš[™\‹˜[YKš[J
KÓİÙ\Ø\ÙJ
HˆˆÂˆÜ›İ\Ë™›Ü‘XXÚ
[˜İ[Ûˆ
ÊHÂˆ˜\ˆÚİÛˆHÂˆËœ]Y\TÙ[XİÜ[
˜\XÛK˜ÛÛ\ŠK™›Ü‘XXÚ
[˜İ[Ûˆ
Ø\™
HÂˆ˜\ˆ^HH
Ø\™™]\Ù]œÙX\˜ÚˆŠH
Èˆˆ
È
Ø\™™]\Ù]™\ØÈˆŠNÂˆ˜\ˆÚÈH]\›H^Kš[™^ÙŠ\›JHOOHLNÂˆØ\™˜Û\ÜÓ\İÙÙÛJšYH‹[ÚÊNÂˆYˆ
ÚÊHÚÛˆ
ÏHNÂˆJNÂˆË˜Û\ÜÓ\İÙÙÛJšYH‹ÚÛˆOOH
NÂˆ˜\ˆ[šÈH[™^œ]Y\TÙ[XİÜŠ
	ØVÙ]K]\™Ù]H‰È
ÈËšY
È	È—IÊJNÂˆYˆ
[šÊH[šË˜Û\ÜÓ\İÙÙÛJšYH‹ÚÛˆOOH
NÂˆJNÂˆBˆYˆ
š[™\ŠHÂˆš[™\‹˜Y]™[\İ[™\Šš[œ]‹\Qš[\ŠNÂˆš[™\‹œÙ]]šX]J˜\šXKXÛÛ›ÛÈ‹›XZ[ˆŠNÂˆBˆØİ[Y[˜Y]™[\İ[™\ŠšÙ^YİÛˆ‹[˜İ[Ûˆ
]ŠHÂˆ˜\ˆYÈH
]‹\™Ù]	‰ˆ]‹\™Ù]YÓ˜[YJHˆÂˆ˜\ˆ\[™ÈHYÈOOH’S”UˆYÈOOH•VT‘PHˆ
]‹\™Ù]	‰ˆ]‹\™Ù]š\ĞÛÛ[Y]X›JNÂˆYˆ
]‹šÙ^HOOH‹Èˆ	‰ˆ]\[™È	‰ˆš[™\ŠHÂˆ]‹œ™]™[Y˜][

NÈš[™\‹™›Øİ\Ê
NÈš[™\‹œÙ[Xİ

NÂˆH[ÙHYˆ
]‹šÙ^HOOH‘\ØØ\Hˆ	‰ˆØİ[Y[˜Xİ]™Q[[Y[OOHš[™\ŠHÂˆš[™\‹˜[YHHˆÈ\Qš[\Š
NÈš[™\‹˜›\Š
NÂˆBˆJNÂ‚ˆËÈXİ]™HÜ›İ\YÚYÚ[ˆH[™^ˆYˆ
’[\œÙXİ[Û“ØœÙ\™\ˆˆ[ˆÚ[™İÊHÂˆ˜\ˆ[šÜÈH\œ˜^Kœ›İİ\KœÛXÙK˜Ø[
[™^œ]Y\TÙ[XİÜ[
˜HŠJNÂˆ˜\ˆ[ÈH™]È[\œÙXİ[Û“ØœÙ\™\Š[˜İ[Ûˆ
[šY\ÊHÂˆ[šY\Ë™›Ü‘XXÚ
[˜İ[Ûˆ
[ŠHÂˆYˆ
Y[‹š\Ò[\œÙXİ[™ÊH™]\›Âˆ[šÜË™›Ü‘XXÚ
[˜İ[Ûˆ

HÈ˜Û\ÜÓ\İÙÙÛJ›Ûˆ‹™]\Ù]\™Ù]OOH[‹\™Ù]šY
NÈJNÂˆJNÂˆKÈ›ÛİX\™Ú[ˆ‹NMÌ	H‹™\ÚÛˆJNÂˆÜ›İ\Ë™›Ü‘XXÚ
[˜İ[Ûˆ
ÊHÈ[Ë›ØœÙ\™JÊNÈJNÂˆB‚ˆËÈY\[šÜÂˆ[˜İ[ÛˆÜ[’\Ú

HÂˆ˜\ˆ˜]ÈHØØ][Û‹š\ÚÈØØ][Û‹š\ÚœÛXÙJJHˆˆÂˆYˆ
\˜]ÊH™]\›Âˆ˜\ˆYÂˆHÈYHXÛÙUT’PÛÛ\Û™[
˜]ÊNÈHØ]Ú
JHÈYH˜^ÎÈBˆ˜\ˆ\™Ù]HØİ[Y[™Ù][[Y[RY
Y
HØİ[Y[™Ù][[Y[RY
ÛYÊY
JNÂˆYˆ
]\™Ù]
H™]\›Âˆ˜\ˆØ\™H\™Ù]˜ÛÜÙ\İÈ\™Ù]˜ÛÜÙ\İ
˜\XÛK˜ÛÛ\ŠHˆ[ÂˆYˆ
Ø\™
HÂˆ˜\ˆ]Z[ÈHØ\™œ]Y\TÙ[XİÜŠ™]Z[Ë\ØYÙHŠNÂˆYˆ
]Z[ÊH]Z[Ë›Ü[ˆHYNÂˆØ\™˜Û\ÜÓ\İ˜Y
™›\ÚŠNÂˆÙ][Y[İ]
[˜İ[Ûˆ

HÈØ\™˜Û\ÜÓ\İœ™[[İ™J™›\ÚŠNÈKN
NÂˆBˆYˆ
\™Ù]œØÜ›Û[ÕšY]ÊH\™Ù]œØÜ›Û[ÕšY]ÊÈ›ØÚÎˆœİ\ˆJNÂˆBˆÚ[™İË˜Y]™[\İ[™\Šš\ÚÚ[™ÙH‹Ü[’\Ú
NÂˆÜ[’\Ú

NÂ‚ˆËÈ˜XÚÈÈÜˆ˜\ˆİÜH[
˜H‹İÜ‹¸¡¤HŠNÂˆİÜš™YˆHˆİÜÂˆİÜœÙ]]šX]J˜\šXK[X™[‹˜XÚÈÈÜŠNÂˆİÜ]HH˜XÚÈÈÜÂˆØİ[Y[˜›ÙK˜\[™Ú[
İÜ
NÂˆ[˜İ[ÛˆÛ”ØÜ›Û

HÂˆ˜\ˆHHÚ[™İËœYÙVSÙ™œÙ]Øİ[Y[™Øİ[Y[[[Y[œØÜ›ÛÜÂˆİÜ˜Û\ÜÓ\İÙÙÛJœÚİÈ‹HˆŒ
NÂˆBˆÚ[™İË˜Y]™[\İ[™\ŠœØÜ›Û‹Û”ØÜ›ÛÈ\ÜÚ]™NˆYHJNÂˆÛ”ØÜ›Û

NÂŸJJ
NÂ