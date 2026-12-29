/* New components batch: eight media/input components and four data components, live on the page. */
(function () {
  var main = document.getElementById("main"); if (!main) return;
  var style = document.createElement("style");
  style.textContent = [
    ".vpf{display:flex;flex-direction:column;border:1px solid var(--line);border-radius:16px;overflow:hidden;background:var(--paper)}",
    ".vpstage{position:relative;aspect-ratio:16/9;display:grid;place-items:center;background:linear-gradient(135deg,var(--surface-2),var(--paper))}",
    ".vpbig{width:56px;height:56px;border-radius:999px;border:0;background:var(--accent);color:var(--on-accent);font-size:18px;cursor:pointer}",
    ".vptitle{position:absolute;left:12px;bottom:12px;padding:4px 12px;border-radius:999px;background:color-mix(in srgb,var(--vl-theme-scrim) 65%,transparent);font-size:11px;font-weight:600}",
    ".vpbar{display:flex;align-items:center;gap:8px;padding:8px}",
    ".vpbar button{min-width:44px;min-height:44px;border:0;background:none;color:var(--ink);font-size:12px;cursor:pointer}",
    ".vpnum{font-family:ui-monospace,Menlo,monospace;font-size:11px;color:var(--ink)}",
    ".vpscrub{flex:1;min-width:60px;accent-color:var(--accent)}",
    ".arf{display:flex;flex-direction:column;align-items:center;gap:14px;padding:16px;border:1px solid var(--line);border-radius:16px;background:var(--surface)}",
    ".armeter{display:flex;align-items:center;gap:3px;height:34px}.armeter i{width:3px;border-radius:999px;background:var(--line);display:block}",
    ".arclock{font-family:ui-monospace,Menlo,monospace;font-size:20px;font-weight:600}.arstatus{font-size:11px;color:var(--mute)}",
    ".arctl{display:flex;align-items:center;gap:24px}.arctl button{min-width:44px;min-height:44px;border-radius:999px;border:0;cursor:pointer}",
    ".arrec{width:56px;height:56px;background:var(--accent);color:var(--on-accent);font-size:16px}.arrec.on{background:var(--vl-theme-danger);color:var(--vl-theme-on-danger)}",
    ".arghost{background:color-mix(in srgb,var(--ink) 8%,transparent);color:var(--ink);border:1px solid var(--line)!important}",
    ".mp{display:flex;flex-direction:column;gap:12px;padding:12px;border:1px solid var(--line);border-radius:16px;background:var(--surface)}",
    ".mpmap{position:relative;height:120px;border-radius:10px;border:1px solid var(--line);background:var(--surface-2);display:grid;place-items:center;overflow:hidden}",
    ".mpmap svg{position:absolute;inset:0;width:100%;height:100%}.mppin{position:relative;font-size:12px;font-weight:600;padding:6px 10px;border-radius:999px;background:var(--accent);color:var(--on-accent)}",
    ".mprow{display:flex;align-items:center;gap:12px}.mprow b{display:block;font-size:14px}.mprow small{display:block;font-size:11px;color:var(--body)}.mpnum{font-family:ui-monospace,Menlo,monospace;color:var(--mute)}",
    ".mpdir{margin-left:auto;min-height:44px;padding:0 14px;border-radius:999px;border:0;background:var(--accent);color:var(--on-accent);font-family:var(--font-heading);font-size:11px;font-weight:600;cursor:pointer}",
    ".cm{display:flex;flex-direction:column;align-items:center;padding:10px}.cmb{max-width:320px;width:100%;padding:16px;border-radius:16px;border:1px solid var(--line);background:var(--surface-2);display:flex;flex-direction:column;gap:8px}",
    ".cmp{width:12px;height:12px;background:var(--surface-2);border:1px solid var(--line);transform:rotate(45deg)}.cmp.top{margin-bottom:-6px}.cmp.bottom{margin-top:-6px}",
    ".cmtop{display:flex;align-items:center;gap:8px;font-size:11px;font-weight:600;color:var(--mute)}.cmdots{margin-left:auto;display:flex;gap:5px}.cmdots i{width:6px;height:6px;border-radius:999px;background:var(--line);display:block}.cmdots i.on{background:var(--ink)}",
    ".cmb b{font-size:14px}.cmb p{margin:0;font-size:11.5px;color:var(--body);line-height:1.45}",
    ".cmact{display:flex;align-items:center}.cmact button{min-height:44px;border:0;background:none;color:var(--mute);font-family:var(--font-heading);font-size:11px;font-weight:600;cursor:pointer}",
    ".cmpill{min-width:76px;border-radius:999px;background:var(--accent);color:var(--on-accent)!important;padding:0 16px}.cm.shut{display:none}",
    ".mg{display:flex;flex-direction:column;gap:8px}.mgstrip{display:flex;gap:8px;overflow-x:auto}",
    ".mgt{position:relative;width:88px;height:88px;flex:none;border-radius:14px;border:1px solid var(--line);background:var(--surface-2);display:grid;place-items:center;font-size:18px;font-weight:600;color:var(--mute)}",
    ".mgx{position:absolute;top:4px;right:4px;width:28px;height:28px;border-radius:999px;border:1px solid var(--line);background:color-mix(in srgb,var(--vl-theme-scrim) 75%,transparent);color:var(--ink);font-size:11px;cursor:pointer}",
    ".mgadd{border-style:dashed;cursor:pointer;color:var(--ink)}.mgcount{font-family:ui-monospace,Menlo,monospace;font-size:11px;color:var(--mute)}",
    ".tbl{display:flex;flex-direction:column;border:1px solid var(--line);border-radius:16px;overflow:hidden;background:var(--surface)}",
    ".tr{display:flex;border-top:1px solid var(--line)}.tr.head{border-top:0}",
    ".th,.td{flex:1;min-height:44px;display:flex;align-items:center;gap:4px;padding:0 12px;font-size:12px;text-align:left;background:none;border:0;color:var(--body);cursor:default}",
    ".th{color:var(--mute);font-family:var(--font-heading);font-weight:600;font-size:11px;cursor:pointer}.th.on{color:var(--ink)}",
    ".tr.on{background:var(--surface-2)}.tr.on .td{color:var(--ink)}",
    ".dg .dh,.dg .dc{flex:1;min-height:44px;display:flex;align-items:center;justify-content:flex-end;padding:0 8px;font-family:ui-monospace,Menlo,monospace;font-size:12px;color:var(--body)}",
    ".dg .dh{justify-content:flex-end;font-family:var(--font-heading);font-size:11px;font-weight:600;color:var(--mute)}.dg .first{justify-content:flex-start!important}",
    ".dg .dc{cursor:pointer;border:0;background:none}.dg .dc.on{background:var(--surface-2);color:var(--ink)}",
    ".dg{display:flex;flex-direction:column;border:1px solid var(--line);border-radius:16px;overflow:hidden;background:var(--surface)}.dgrows{max-height:176px;overflow-y:auto}",
    ".tv{display:flex;flex-direction:column;border:1px solid var(--line);border-radius:14px;padding:6px 0;background:var(--surface)}",
    ".tvr{display:flex;align-items:center;gap:8px;min-height:44px;padding:0 12px;cursor:pointer;font-size:13px;color:var(--body)}.tvr.on{background:var(--surface-2);color:var(--ink);font-weight:600}",
    ".tvc{width:28px;height:44px;border:0;background:none;color:var(--mute);cursor:pointer;font-size:10px;flex:none}.tvleaf{width:28px;display:grid;place-items:center;color:var(--mute);font-size:10px;flex:none}",
    ".mdv{display:flex;flex-direction:column;gap:12px;padding:16px;border:1px solid var(--line);border-radius:16px;background:var(--paper)}",
    ".mdv h2{margin:0;font-size:20px}.mdv h3{margin:0;font-size:14px}.mdv p{margin:0;font-size:14px;color:var(--body);line-height:1.5}",
    ".mdv ul{margin:0;padding-left:18px;font-size:14px;color:var(--body)}.mdv blockquote{margin:0;padding-left:12px;border-left:2px solid var(--line);color:var(--mute);font-size:14px}",
    ".mdv code{font-family:ui-monospace,Menlo,monospace;background:var(--surface-2);padding:1px 4px;border-radius:4px;color:var(--ink)}.mdv a{color:var(--ink);text-decoration:underline;cursor:pointer}",
    ".sgt{display:flex;padding:3px;border-radius:999px;background:var(--surface-2);border:1px solid var(--line);max-width:260px}",
    ".sgt button{flex:1;min-height:44px;border-radius:999px;border:0;background:none;color:var(--mute);font-family:var(--font-heading);font-size:11px;font-weight:600;cursor:pointer}",
    ".sgt button.on{background:var(--accent);color:var(--on-accent)}",
    ".sct{display:flex;gap:24px;overflow-x:auto;padding-bottom:2px}",
    ".sct button{display:flex;flex-direction:column;align-items:center;gap:4px;min-height:44px;border:0;background:none;color:var(--mute);font-size:13px;cursor:pointer;white-space:nowrap;flex:none}",
    ".sct button b{font-size:11px;font-family:var(--font-heading);padding:1px 6px;border-radius:999px;background:var(--surface-2);color:var(--mute)}",
    ".sct button .ul{width:24px;height:2px;border-radius:999px;background:transparent}.sct button.on{color:var(--ink);font-weight:600}",
    ".sct button.on b{background:var(--accent);color:var(--on-accent)}.sct button.on .ul{background:var(--ink)}",
    ".sai{position:relative;height:190px;border:1px solid var(--line);border-radius:16px;overflow:hidden;display:flex;flex-direction:column;background:var(--surface)}",
    ".saicontent{flex:1;overflow-y:auto;padding:12px;font-size:12px;color:var(--body);line-height:1.6}",
    ".saibar{display:flex;align-items:center;gap:8px;padding:8px 12px;border-top:1px solid var(--line);background:color-mix(in srgb,var(--surface-2) 90%,transparent)}",
    ".saibar button{min-height:44px;border:0;background:var(--accent);color:var(--on-accent);border-radius:999px;padding:0 14px;font-family:var(--font-heading);font-size:11px;font-weight:600;cursor:pointer}",
    ".saibar span{flex:1;font-size:11px;color:var(--mute)}"
  ].join("");
  document.head.appendChild(style);

  var C = [
    ["VideoPlayer", "video-player.component.json", "Video player frame: a 16:9 stage with a centred play control, a scrubbable progress bar with elapsed and total time, and a mute toggle, on 44pt targets.",
      '<div class="vpf" id="vpf"><div class="vpstage"><button class="vpbig" id="vpbig" aria-label="Play">&#9654;</button><span class="vptitle">Launch video</span></div><div class="vpbar"><button id="vptoggle" aria-label="Play">&#9654;</button><span class="vpnum" id="vptime">0:00</span><input class="vpscrub" id="vpscrub" type="range" min="0" max="120" value="0" step="0.5" aria-label="Playback position"><span class="vpnum">2:00</span><button id="vpmute" aria-label="Mute" aria-pressed="false">Sound</button></div></div>'],
    ["AudioRecorder", "audio-recorder.component.json", "Audio recorder: a 56pt record control that becomes stop while recording, a level meter, an elapsed clock and pause and resume actions.",
      '<div class="arf" id="arf"><div class="armeter" id="armeter" aria-hidden="true"></div><b class="arclock" id="arclock">0:00</b><span class="arstatus" id="arstatus">Tap to record</span><div class="arctl"><button class="arghost" id="arpause" aria-label="Pause recording" hidden>&#10074;&#10074;</button><button class="arrec" id="armain" aria-label="Record">&#9679;</button></div></div>'],
    ["MapPinCard", "map-pin-card.component.json", "Place card: a map tile panel with a pin marker, then the place name, address and optional distance beside a directions button.",
      '<div class="mp"><div class="mpmap"><svg viewBox="0 0 400 120" preserveAspectRatio="none" aria-hidden="true"><path d="M100 0V120M200 0V120M300 0V120M0 40H400M0 80H400" stroke="var(--line)" fill="none"/></svg><span class="mppin">Pin</span></div><div class="mprow"><div><b>Riverside Park</b><small>123 River Road</small><small class="mpnum">1.2 km</small></div><button class="mpdir" id="mpdir">Directions</button></div></div>'],
    ["CoachMark", "coach-mark.component.json", "Onboarding callout pointing at a control: a bubble with a pointer, step counter, title, one line of body, step dots and skip and next actions.",
      '<div class="cm" id="cm"><div class="cmp top" id="cmptr"></div><div class="cmb" id="cmb"><div class="cmtop"><span id="cmstep">Step 1 of 3</span><span class="cmdots" id="cmdots"></span></div><b id="cmtitle">Search everything</b><p id="cmmsg">Type a name or a word to filter the list.</p><div class="cmact"><button id="cmskip">Skip</button><span style="flex:1"></span><button class="cmpill" id="cmnext">Next</button></div></div></div>'],
    ["MediaGallery", "media-gallery.component.json", "Media picker strip: square thumbnails with a remove control on each, an add tile and a count label.",
      '<div class="mg"><div class="mgstrip" id="mgstrip"></div><small class="mgcount" id="mgcount"></small></div>'],
    ["Table", "table.component.json", "Sortable table: a header row whose columns toggle ascending and descending order with a sort chevron, hairlines between rows, an optional selected row and an empty state.",
      '<div class="tbl" id="tbl"></div>'],
    ["DataGrid", "data-grid.component.json", "Data grid: a pinned header row over vertically scrollable rows on a shared column grid, numeric alignment for value columns and a selectable cell highlight.",
      '<div class="dg" id="dg"></div>'],
    ["TreeView", "tree-view.component.json", "Collapsible tree: nested rows with a disclosure chevron, indentation per depth, single selection and a leaf or branch icon on 44pt rows.",
      '<div class="tv" id="tv"></div>'],
    ["MarkdownView", "markdown-view.component.json", "Read-only markdown renderer: headings, paragraphs, lists, quotes, code spans and links in the type scale, with hairline rules and selectable text.",
      '<div class="mdv"><h2>Release notes</h2><p>Version 2.4 adds <b>12 components</b> and a faster <code>build</code> step. See the <a href="#" id="mdlink">full changelog</a>.</p><h3>Highlights</h3><ul><li>Sortable tables and data grids</li><li>Tree views with keyboard expand</li></ul><blockquote>Every component works in black and white.</blockquote></div>'],
    ["SegmentedToggle", "segmented-toggle.component.json", "Two-option toggle built as a two-segment pill: a white thumb slides to the active option, with optional leading icons and 44pt targets.",
      '<div class="sgt" id="sgt" role="tablist"><button class="on" role="tab" aria-selected="true">List</button><button role="tab" aria-selected="false">Grid</button></div>'],
    ["ScrollableTabs", "scrollable-tabs.component.json", "Horizontally scrolling tab strip: any number of tabs with an optional count badge on each, an underline on the active tab and 44pt targets.",
      '<div class="sct" id="sct"></div>'],
    ["SafeAreaInset", "safe-area-inset.component.json", "Safe area inset container: pins a glass bar to the bottom safe edge with a hairline separator, keeping scrolling content clear of it.",
      '<div class="sai"><div class="saicontent">Scrollable content stays clear of the pinned bar. Line one.<br>Line two.<br>Line three.<br>Line four.<br>Line five.<br>Line six.<br>Line seven.<br>Line eight.<br>Line nine.</div><div class="saibar"><span>3 items selected</span><button id="saidel">Delete</button></div></div>']
  ];

  var sec = document.createElement("section");
  sec.className = "group"; sec.setAttribute("data-group", "");
  var html = "<h2>Media, input &amp; data <em>" + C.length + "</em></h2><div class=\"grid\">";
  C.forEach(function (c) {
    html += '<article class="comp" data-search="' + c[0].toLowerCase() + '" data-desc="' + c[2].toLowerCase().replace(/"/g, "&quot;") + '">' +
      '<div class="chead"><h3>' + c[0] + '</h3><a class="speclink" href="https://github.com/vectolith/glae/blob/main/specs/components/' + c[1] + '" target="_blank" rel="noopener">Spec</a></div>' +
      '<p class="desc">' + c[2] + '</p><div class="demo">' + c[3] + '</div></article>';
  });
  html += "</div>";
  sec.innerHTML = html;
  main.appendChild(sec);
  var meta = document.querySelector(".sitehead .meta span");
  if (meta) meta.textContent = main.querySelectorAll(".comp").length + " components";

  function fmt(s) { s = Math.max(0, Math.floor(s)); return Math.floor(s / 60) + ":" + ("0" + (s % 60)).slice(-2); }
  function toast(msg) {
    var t = document.getElementById("candtoast");
    if (!t) { t = document.createElement("div"); t.id = "candtoast"; t.className = "gtoast"; document.body.appendChild(t); }
    t.textContent = msg; clearTimeout(window.__ct); window.__ct = setTimeout(function () { t.remove(); }, 1800);
  }

  // VideoPlayer
  (function () {
    var root = document.getElementById("vpf"); if (!root) return;
    var scrub = document.getElementById("vpscrub"), timeEl = document.getElementById("vptime"), toggle = document.getElementById("vptoggle"),
      big = document.getElementById("vpbig"), mute = document.getElementById("vpmute");
    var playing = false, tick = null, total = 120;
    function paint() {
      timeEl.textContent = fmt(scrub.value);
      var ended = Number(scrub.value) >= total;
      toggle.innerHTML = playing ? "&#10074;&#10074;" : (ended ? "&#8635;" : "&#9654;");
      toggle.setAttribute("aria-label", playing ? "Pause" : (ended ? "Replay" : "Play"));
      big.innerHTML = playing ? "" : (ended ? "&#8635;" : "&#9654;");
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
  })();

  // AudioRecorder
  (function () {
    var root = document.getElementById("arf"); if (!root) return;
    var meter = document.getElementById("armeter"), clockEl = document.getElementById("arclock"), status = document.getElementById("arstatus"),
      mainBtn = document.getElementById("armain"), pauseBtn = document.getElementById("arpause");
    for (var i = 0; i < 24; i++) {
      var bar = document.createElement("i"); bar.style.height = (8 + (i % 5) * 3) + "px"; meter.appendChild(bar);
    }
    var bars = meter.querySelectorAll("i");
    var phase = "idle", secs = 0, tick = null;
    function paint() {
      clockEl.textContent = fmt(secs);
      status.textContent = phase === "recording" ? "Recording" : phase === "paused" ? "Paused" : phase === "finished" ? "Recording saved" : "Tap to record";
      status.style.color = phase === "recording" ? "var(--vl-theme-danger)" : "";
      mainBtn.classList.toggle("on", phase === "recording" || phase === "paused");
      mainBtn.innerHTML = phase === "recording" || phase === "paused" ? "&#9632;" : "&#9679;";
      mainBtn.setAttribute("aria-label", phase === "recording" || phase === "paused" ? "Stop recording" : "Record");
      pauseBtn.hidden = !(phase === "recording" || phase === "paused");
      pauseBtn.innerHTML = phase === "paused" ? "&#9654;" : "&#10074;&#10074;";
      pauseBtn.setAttribute("aria-label", phase === "paused" ? "Resume recording" : "Pause recording");
      Array.prototype.forEach.call(bars, function (b, idx) {
        b.style.height = (phase === "recording" ? 8 + Math.random() * 24 : 8 + (idx % 5) * 3) + "px";
        b.style.background = phase === "recording" ? "var(--ink)" : "var(--line)";
      });
    }
    function run() { if (tick) clearInterval(tick); tick = setInterval(function () { if (phase === "recording") { secs += 1; } paint(); }, 1000); }
    mainBtn.addEventListener("click", function () {
      if (phase === "idle" || phase === "finished") { secs = 0; phase = "recording"; run(); }
      else { phase = "finished"; if (tick) { clearInterval(tick); tick = null; } }
      paint();
    });
    pauseBtn.addEventListener("click", function () { phase = phase === "recording" ? "paused" : "recording"; paint(); });
    paint();
  })();

  // MapPinCard
  (function () {
    var btn = document.getElementById("mpdir"); if (!btn) return;
    btn.addEventListener("click", function () { toast("Opening directions to Riverside Park"); });
  })();

  // CoachMark
  (function () {
    var root = document.getElementById("cm"); if (!root) return;
    var steps = [["Search everything", "Type a name or a word to filter the list."], ["Sort any table", "Tap a column header to toggle the order."], ["Star the ones you use", "Pinned components stay at the top."]];
    var dots = document.getElementById("cmdots"), stepEl = document.getElementById("cmstep"), title = document.getElementById("cmtitle"), msg = document.getElementById("cmmsg"),
      next = document.getElementById("cmnext"), skip = document.getElementById("cmskip"), ptr = document.getElementById("cmptr"), i = 0;
    function paint() {
      stepEl.textContent = "Step " + (i + 1) + " of " + steps.length;
      title.textContent = steps[i][0]; msg.textContent = steps[i][1];
      dots.innerHTML = steps.map(function (_, k) { return '<i class="' + (k <= i ? "on" : "") + '"></i>'; }).join("");
      next.textContent = i === steps.length - 1 ? "Done" : "Next";
      ptr.className = "cmp " + (i % 2 === 0 ? "top" : "bottom");
    }
    function showAgain() {
      var b = document.getElementById("cmshow");
      if (b) return;
      b = document.createElement("button"); b.id = "cmshow"; b.className = "gopen"; b.textContent = "Show tour again";
      b.addEventListener("click", function () { b.remove(); root.classList.remove("shut"); i = 0; paint(); });
      root.parentNode.appendChild(b);
    }
    next.addEventListener("click", function () {
      if (i === steps.length - 1) { root.classList.add("shut"); toast("Tour complete"); showAgain(); }
      else { i += 1; }
      paint();
    });
    skip.addEventListener("click", function () { root.classList.add("shut"); showAgain(); });
    paint();
  })();

  // MediaGallery
  (function () {
    var strip = document.getElementById("mgstrip"); if (!strip) return;
    var items = ["Beach photo", "Draft sketch", "Cover image"];
    var count = document.getElementById("mgcount");
    function paint() {
      strip.innerHTML = "";
      items.forEach(function (name, idx) {
        var t = document.createElement("div"); t.className = "mgt";
        t.innerHTML = name.charAt(0).toUpperCase() + '<button class="mgx" aria-label="Remove ' + name + '">&#10005;</button>';
        t.querySelector(".mgx").addEventListener("click", function (e) { e.stopPropagation(); items.splice(idx, 1); paint(); });
        strip.appendChild(t);
      });
      var add = document.createElement("button"); add.className = "mgt mgadd"; add.setAttribute("aria-label", "Add media"); add.innerHTML = "+";
      add.addEventListener("click", function () { items.push("Photo " + (items.length + 1)); paint(); });
      strip.appendChild(add);
      count.textContent = items.length + (items.length === 1 ? " item" : " items");
    }
    paint();
  })();

  // Table
  (function () {
    var root = document.getElementById("tbl"); if (!root) return;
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
        h += '<button class="th' + (on ? " on" : "") + '" data-c="' + idx + '">' + name + (on ? (asc ? " &#9650;" : " &#9660;") : "") + "</button>";
      });
      h += "</div>";
      order.forEach(function (ri) {
        h += '<div class="tr' + (sel === ri ? " on" : "") + '" data-r="' + ri + '">';
        rows[ri].forEach(function (v) { h += '<div class="td">' + v + "</div>"; });
        h += "</div>";
      });
      root.innerHTML = h;
      Array.prototype.forEach.call(root.querySelectorAll(".th"), function (b) {
        b.addEventListener("click", function () {
          var c = Number(b.getAttribute("data-c"));
          if (sortCol === c) { if (asc) asc = false; else sortCol = -1; } else { sortCol = c; asc = true; }
          paint();
        });
      });
      Array.prototype.forEach.call(root.querySelectorAll(".tr[data-r]"), function (row) {
        row.addEventListener("click", function () { var r = Number(row.getAttribute("data-r")); sel = sel === r ? -1 : r; paint(); });
      });
    }
    paint();
  })();

  // DataGrid
  (function () {
    var root = document.getElementById("dg"); if (!root) return;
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
          h += '<button class="dc' + (ci === 0 ? " first" : "") + (sel === key ? " on" : "") + '" data-k="' + key + '">' + v + "</button>";
        });
        h += "</div>";
      });
      h += "</div>";
      root.innerHTML = h;
      Array.prototype.forEach.call(root.querySelectorAll(".dc"), function (b) {
        b.addEventListener("click", function () { var k = b.getAttribute("data-k"); sel = sel === k ? "" : k; paint(); });
      });
    }
    paint();
  })();

  // TreeView
  (function () {
    var root = document.getElementById("tv"); if (!root) return;
    var tree = [{ n: "src", c: [{ n: "components", c: [{ n: "button.ts" }, { n: "card.ts" }] }, { n: "styles", c: [{ n: "tokens.css" }] }] }, { n: "docs", c: [{ n: "readme.md" }] }];
    var open = { src: true, components: true }, sel = "";
    function paint() {
      var h = "";
      function walk(nodes, depth) {
        nodes.forEach(function (node) {
          var leaf = !node.c || !node.c.length;
          var isOpen = !!open[node.n];
          h += '<div class="tvr' + (sel === node.n ? " on" : "") + '" data-n="' + node.n + '" style="padding-left:' + (12 + depth * 16) + 'px">' +
            (leaf ? '<span class="tvleaf">&#9671;</span>' : '<button class="tvc" data-t="' + node.n + '" aria-label="' + (isOpen ? "Collapse " : "Expand ") + node.n + '">' + (isOpen ? "&#9660;" : "&#9654;") + "</button>") +
            node.n + "</div>";
          if (!leaf && isOpen) walk(node.c, depth + 1);
        });
      }
      walk(tree, 0);
      root.innerHTML = h;
      Array.prototype.forEach.call(root.querySelectorAll(".tvc"), function (b) {
        b.addEventListener("click", function (e) { e.stopPropagation(); var n = b.getAttribute("data-t"); open[n] = !open[n]; paint(); });
      });
      Array.prototype.forEach.call(root.querySelectorAll(".tvr"), function (row) {
        row.addEventListener("click", function () { sel = row.getAttribute("data-n"); paint(); });
      });
    }
    paint();
  })();

  // MarkdownView link
  (function () {
    var link = document.getElementById("mdlink"); if (!link) return;
    link.addEventListener("click", function (e) { e.preventDefault(); toast("Link: full changelog"); });
  })();

  // SegmentedToggle
  (function () {
    var root = document.getElementById("sgt"); if (!root) return;
    var buttons = root.querySelectorAll("button");
    Array.prototype.forEach.call(buttons, function (b) {
      b.addEventListener("click", function () {
        Array.prototype.forEach.call(buttons, function (x) { x.classList.remove("on"); x.setAttribute("aria-selected", "false"); });
        b.classList.add("on"); b.setAttribute("aria-selected", "true");
      });
    });
  })();

  // ScrollableTabs
  (function () {
    var root = document.getElementById("sct"); if (!root) return;
    var tabs = [["All", ""], ["Surfaces", "14"], ["Controls", "18"], ["Navigation", "9"], ["Content", "16"], ["Media", "12"], ["Data", "11"], ["Charts", "4"], ["Overlays", "10"], ["Forms", "8"]];
    var sel = 0;
    function paint() {
      root.innerHTML = tabs.map(function (t, i) {
        return '<button class="' + (i === sel ? "on" : "") + '" data-i="' + i + '" aria-selected="' + (i === sel) + '"><span>' + t[0] + (t[1] ? ' <b>' + t[1] + "</b>" : "") + '</span><span class="ul"></span></button>';
      }).join("");
      Array.prototype.forEach.call(root.querySelectorAll("button"), function (b) {
        b.addEventListener("click", function () {
          sel = Number(b.getAttribute("data-i")); paint();
          var active = root.querySelector('[data-i="' + sel + '"]');
          if (active && active.scrollIntoView) active.scrollIntoView({ inline: "center", block: "nearest", behavior: "smooth" });
        });
      });
    }
    paint();
  })();

  // SafeAreaInset
  (function () {
    var btn = document.getElementById("saidel"); if (!btn) return;
    btn.addEventListener("click", function () { toast("Deleted 3 items"); });
  })();
})();
