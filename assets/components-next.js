var NEXT_GROUPS=[["Actions & messages",[["Snackbar","snackbar.component.json","Bottom action bar that confirms an action or reports one, with a short message, an optional action and a dismiss control.","\n<div id=\"nsnackwrap\">\n  <div class=\"glass skbar\" id=\"nsnack\">\n    <span class=\"skmsg\" id=\"nsnackmsg\">Item removed from collection</span>\n    <button class=\"skact\" id=\"nsnackact\">Undo</button>\n    <button class=\"skx\" id=\"nsnackx\" aria-label=\"Dismiss\">&#10005;</button>\n  </div>\n</div>\n"],["ConfirmDialog","confirm-dialog.component.json","Modal dialog over a scrim that asks the user to confirm a choice: title, message, a primary or destructive confirm button and cancel.","\n<div class=\"scrimbox\">\n  <div class=\"glass cfdlg\" id=\"ncfd\">\n    <b id=\"ncfdt\">Delete this draft?</b>\n    <p>It will be removed for good. This can't be undone.</p>\n    <button class=\"cfgo danger\" id=\"ncfok\">Delete</button>\n    <button class=\"cfcancel\" id=\"ncfcancel\">Cancel</button>\n  </div>\n  <small class=\"cfnote\" id=\"ncfnote\"></small>\n</div>\n"],["OfflineBanner","offline-banner.component.json","Inline banner under the header when the device is offline, with a status line, the time of the last sync and a retry action.","\n<div class=\"glass offban\" id=\"noff\">\n  <span class=\"offic\" aria-hidden=\"true\">&#8760;</span>\n  <div class=\"offtxt\"><b>You're offline</b><small>Last synced 2 min ago</small></div>\n  <button class=\"offretry\" id=\"noffretry\">Retry</button>\n</div>\n"]]],["People & content",[["NotificationItem","notification-item.component.json","Row for one notification: leading avatar or icon, title, one or two lines of body, a timestamp, an unread dot and an optional trailing action.","\n<div class=\"nlist\">\n  <div class=\"nrow unread\">\n    <span class=\"nav\">M</span>\n    <div class=\"nmain\"><div class=\"nhead\"><b>Maya liked your listing</b><span class=\"ndot\" aria-hidden=\"true\"></span><small>2m</small></div><p>Night Harbor is getting attention.</p></div>\n  </div>\n  <div class=\"nrow\">\n    <span class=\"nav\">S</span>\n    <div class=\"nmain\"><div class=\"nhead\"><b>Payout sent</b><small>1h</small></div><p>$142.00 is on its way to your account.</p><button class=\"naction\">View receipt</button></div>\n  </div>\n</div>\n"],["ProfileHeader","profile-header.component.json","Profile header: avatar, name with an optional verified mark, handle, a short bio, a row of stats and primary and secondary actions.","\n<div class=\"phead\">\n  <div class=\"ptop\"><span class=\"pav\">G</span><div><div class=\"pname\"><b>GLÆ Studio</b><span class=\"pver\" aria-label=\"Verified\">&#10003;</span></div><small>@glaestudio</small></div></div>\n  <p class=\"pbio\">Prints and objects from the night side of the city.</p>\n  <div class=\"pstats\"><span><b>24</b><small>Items</small></span><span><b>1.2k</b><small>Followers</small></span><span><b>86</b><small>Following</small></span></div>\n  <div class=\"pacts\"><button class=\"pprim\" id=\"nfollow\">Follow</button><button class=\"psec\">Message</button></div>\n</div>\n"],["CodeBlock","code-block.component.json","Monospaced code panel with a language label, optional line numbers, horizontal scroll and a copy control that confirms with a check.","\n<div class=\"cblock\" id=\"ncode\">\n  <div class=\"cheadrow\"><span>SWIFT</span><button class=\"ccopy\" id=\"ncodecopy\" aria-label=\"Copy code\">&#10697;</button></div>\n  <pre class=\"ccode\">let button = VLButton(\"Continue\") {\n  submit()\n}\nbutton.loading = true</pre>\n</div>\n"]]]];

var NEXT_CSS="\n.skbar{display:flex;align-items:center;gap:12px;min-height:56px;padding:8px 16px;border-radius:16px}\n.skmsg{flex:1;min-width:0;font-size:12.5px;line-height:1.4;color:var(--ink)}\n.skact{flex:none;min-height:44px;padding:0 16px;border-radius:999px;border:0;background:var(--ink);color:var(--paper);font-family:var(--font-heading);font-size:12px;font-weight:600;cursor:pointer}\n.skx{flex:none;width:44px;height:44px;border-radius:999px;border:0;background:none;color:var(--mute);font-size:12px;cursor:pointer}\n.skbar.gone{display:none}\n.skreshow{min-height:44px;padding:0 16px;border-radius:999px;border:1px dashed var(--line);background:none;color:var(--mute);font-family:var(--font-heading);font-size:12px;font-weight:600;cursor:pointer}\n.scrimbox{position:relative;display:flex;flex-direction:column;align-items:center;gap:8px;padding:14px;border-radius:16px;background:rgba(0,0,0,.65);border:1px solid var(--line)}\n.cfdlg{display:flex;flex-direction:column;gap:10px;width:100%;max-width:300px;padding:16px;border-radius:16px}\n.cfdlg b{font-family:var(--font-heading);font-size:15px;font-weight:600}\n.cfdlg p{margin:0;font-size:11.5px;line-height:1.5;color:var(--body)}\n.cfgo{min-height:44px;border-radius:999px;border:0;background:var(--ink);color:var(--paper);font-family:var(--font-heading);font-size:12px;font-weight:600;cursor:pointer}\n.cfgo.danger{background:#ff7777;color:var(--paper)}\n.cfcancel{min-height:44px;border-radius:999px;border:1px solid var(--line);background:rgba(255,255,255,.06);color:var(--mute);font-family:var(--font-heading);font-size:12px;font-weight:600;cursor:pointer}\n.cfnote{min-height:14px;font-size:10.5px;color:var(--mute)}\n.cfdlg.gone{display:none}\n.offban{display:flex;align-items:center;gap:12px;min-height:44px;padding:6px 12px;border-radius:999px}\n.offic{font-size:15px;color:#ff7777;font-weight:600}\n.offtxt{flex:1;min-width:0;line-height:1.25}\n.offtxt b{display:block;font-size:11.5px;font-weight:600}\n.offtxt small{font-size:10.5px;color:var(--mute)}\n.offretry{flex:none;min-height:44px;padding:0 14px;border-radius:999px;border:0;background:var(--ink);color:var(--paper);font-family:var(--font-heading);font-size:11px;font-weight:600;cursor:pointer}\n.offban.connecting .offic{animation:nspinc 1s linear infinite;color:var(--ink)}\n@keyframes nspinc{to{transform:rotate(360deg)}}\n.nlist{display:flex;flex-direction:column;gap:8px}\n.nrow{display:flex;gap:12px;padding:12px;border-radius:14px;border:1px solid var(--line);background:var(--surface)}\n.nav{width:36px;height:36px;border-radius:999px;background:var(--surface-2);border:1px solid var(--line);display:grid;place-items:center;font-family:var(--font-heading);font-size:13px;font-weight:600;flex:none}\n.nmain{flex:1;min-width:0}\n.nhead{display:flex;align-items:center;gap:8px}\n.nhead b{font-size:12.5px;font-weight:600}\n.nhead small{margin-left:auto;font-family:var(--font-heading);font-variant-numeric:tabular-nums;font-size:10.5px;color:var(--mute)}\n.ndot{width:8px;height:8px;border-radius:999px;background:var(--ink);flex:none}\n.nmain p{margin:2px 0 0;font-size:11px;line-height:1.45;color:var(--body)}\n.naction{margin-top:6px;min-height:44px;padding:0 12px;border-radius:999px;border:1px solid var(--line);background:rgba(255,255,255,.08);color:var(--ink);font-family:var(--font-heading);font-size:11px;font-weight:600;cursor:pointer}\n.phead{display:flex;flex-direction:column;gap:12px}\n.ptop{display:flex;align-items:center;gap:12px}\n.pav{width:64px;height:64px;border-radius:999px;background:var(--surface-2);border:1px solid var(--line);display:grid;place-items:center;font-family:var(--font-heading);font-size:20px;font-weight:700;flex:none}\n.pname{display:flex;align-items:center;gap:6px}\n.pname b{font-family:var(--font-heading);font-size:19px;font-weight:600}\n.pver{font-size:14px;line-height:1}\n.ptop small{font-size:11px;color:var(--mute)}\n.pbio{margin:0;font-size:12px;line-height:1.5;color:var(--body)}\n.pstats{display:flex;gap:16px}\n.pstats span{display:flex;flex-direction:column;gap:2px}\n.pstats b{font-family:var(--font-heading);font-variant-numeric:tabular-nums;font-size:13px;font-weight:600}\n.pstats small{font-size:10.5px;color:var(--mute)}\n.pacts{display:flex;gap:8px}\n.pprim,.psec{flex:1;min-height:44px;border-radius:999px;font-family:var(--font-heading);font-size:12px;font-weight:600;cursor:pointer}\n.pprim{border:0;background:var(--ink);color:var(--paper)}\n.psec{border:1px solid var(--line);background:rgba(255,255,255,.08);color:var(--ink)}\n.bnav{display:inline-flex;align-items:center;gap:4px;padding:6px;border-radius:999px;align-self:flex-start}\n.bnav button{display:flex;flex-direction:column;align-items:center;justify-content:center;gap:2px;min-width:44px;min-height:44px;padding:6px 8px;border-radius:999px;border:0;background:none;color:var(--mute);font-family:var(--font-body);font-size:10px;line-height:1.1;cursor:pointer}\n.bnav button.on{color:var(--ink);background:rgba(255,255,255,.10)}\n.bnav button.on span{font-weight:600}\n.bnav svg{width:16px;height:16px}\n.bnav .bicon{position:relative;display:grid;place-items:center}\n.bnav .bbadge{position:absolute;top:-5px;right:-9px;min-width:15px;height:15px;padding:0 4px;border-radius:999px;background:var(--ink);color:var(--paper);font-family:var(--font-heading);font-size:9px;font-weight:700;font-style:normal;display:grid;place-items:center}\n.bnav .bdot{position:absolute;top:-2px;right:-3px;width:7px;height:7px;border-radius:999px;background:var(--ink)}\n.bnav.icononly button{padding:6px}\n.cblock{border-radius:16px;background:var(--paper);border:1px solid var(--line);overflow:hidden}\n.cheadrow{display:flex;align-items:center;justify-content:space-between;padding:8px 8px 0 12px}\n.cheadrow span{font-family:var(--font-heading);font-size:10.5px;font-weight:600;letter-spacing:.12em;color:var(--mute)}\n.ccopy{width:44px;height:44px;border-radius:999px;border:1px solid var(--line);background:rgba(255,255,255,.08);color:var(--ink);font-size:12px;cursor:pointer}\n.ccopy.on{background:var(--ink);color:var(--paper);border-color:transparent}\n.ccode{margin:0;padding:0 12px 12px;overflow-x:auto;font-family:ui-monospace,\"SF Mono\",Menlo,monospace;font-size:11.5px;line-height:1.6;color:var(--ink)}\n";

(function nextInit() {
  var main = document.getElementById("main");
  if (!main) return;
  var style = document.createElement("style");
  style.textContent = NEXT_CSS;
  document.head.appendChild(style);

  NEXT_GROUPS.forEach(function (group) {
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

  // Snackbar
  var snack = document.getElementById("nsnack"), snackWrap = document.getElementById("nsnackwrap"), snackMsg = document.getElementById("nsnackmsg"), snackAct = document.getElementById("nsnackact"), snackX = document.getElementById("nsnackx");
  if (snack && snackWrap) {
    snackAct.addEventListener("click", function () {
      snackMsg.textContent = "Item restored to collection";
      snackAct.remove();
    });
    snackX.addEventListener("click", function () {
      snack.classList.add("gone");
      var again = document.createElement("button");
      again.className = "skreshow";
      again.textContent = "Show snackbar";
      again.addEventListener("click", function () { again.remove(); snack.classList.remove("gone"); });
      snackWrap.appendChild(again);
    });
  }

  // ConfirmDialog
  var cf = document.getElementById("ncfd"), cfOk = document.getElementById("ncfok"), cfCancel = document.getElementById("ncfcancel"), cfNote = document.getElementById("ncfnote");
  if (cf && cfOk && cfCancel) {
    cfOk.addEventListener("click", function () {
      cf.classList.add("gone");
      cfNote.textContent = "Confirmed: draft deleted";
    });
    cfCancel.addEventListener("click", function () {
      cf.classList.add("gone");
      cfNote.textContent = "Cancelled: draft kept";
    });
  }

  // OfflineBanner
  var off = document.getElementById("noff"), offRetry = document.getElementById("noffretry");
  if (off && offRetry) {
    var offBusy = false;
    offRetry.addEventListener("click", function () {
      if (offBusy) return;
      offBusy = true;
      off.classList.add("connecting");
      off.querySelector(".offic").innerHTML = "&#8635;";
      off.querySelector(".offtxt b").textContent = "Reconnecting\u2026";
      offRetry.style.display = "none";
      setTimeout(function () {
        off.classList.remove("connecting");
        off.querySelector(".offic").innerHTML = "&#8760;";
        off.querySelector(".offtxt b").textContent = "You're offline";
        off.querySelector(".offtxt small").textContent = "Last synced just now";
        offRetry.style.display = "";
        offBusy = false;
      }, 1400);
    });
  }

  // ProfileHeader follow toggle
  var follow = document.getElementById("nfollow");
  if (follow) follow.addEventListener("click", function () {
    var on = follow.classList.toggle("following");
    follow.textContent = on ? "Following" : "Follow";
    follow.style.background = on ? "rgba(255,255,255,.08)" : "";
    follow.style.color = on ? "var(--ink)" : "";
  });

  // CodeBlock copy
  var code = document.getElementById("ncode"), copyBtn = document.getElementById("ncodecopy");
  if (code && copyBtn) {
    copyBtn.addEventListener("click", function () {
      var text = code.querySelector(".ccode").textContent;
      if (navigator.clipboard) navigator.clipboard.writeText(text).catch(function () {});
      copyBtn.classList.add("on");
      copyBtn.innerHTML = "&#10003;";
      copyBtn.setAttribute("aria-label", "Copied");
      setTimeout(function () {
        copyBtn.classList.remove("on");
        copyBtn.innerHTML = "&#10697;";
        copyBtn.setAttribute("aria-label", "Copy code");
      }, 1600);
    });
  }

  // BottomNav: general tab bar sample replaces the earlier app-specific one
  var navCard = document.querySelector('.comp[data-search="bottomnav"]');
  if (navCard) {
    var navDesc = "Floating Liquid Glass tab bar for any app: 2 to 5 destinations plus an overflow menu, each with an icon and an optional label, count badge or notification dot, and one active item.";
    var navP = navCard.querySelector(".desc");
    if (navP) navP.textContent = navDesc;
    navCard.setAttribute("data-desc", navDesc.toLowerCase());
    var nsvg = function (d) { return '<svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.7" stroke-linecap="round" stroke-linejoin="round">' + d + '</svg>'; };
    var nHome = nsvg('<path d="M3 10.5L12 3l9 7.5"/><path d="M5.5 9.5V20h13V9.5"/>');
    var nSearch = nsvg('<circle cx="11" cy="11" r="6.5"/><path d="M16 16l4.5 4.5"/>');
    var nSaved = nsvg('<path d="M6 4h12v17l-6-4-6 4z"/>');
    var nBell = nsvg('<path d="M6 16V10a6 6 0 1112 0v6l1.5 2h-15z"/><path d="M10 21h4"/>');
    var nChart = nsvg('<path d="M4 19V5"/><path d="M4 19h16"/><path d="M8 15l4-5 3 3 4-6"/>');
    var nUser = nsvg('<circle cx="12" cy="8" r="3.4"/><path d="M5 20c0-3.4 3.1-5.5 7-5.5s7 2.1 7 5.5"/>');
    var navDemo = navCard.querySelector(".demo");
    if (navDemo) {
      navDemo.innerHTML =
        '<div class="glass bnav" id="nbnav" role="tablist" aria-label="Bottom navigation">' +
          '<button class="on" role="tab" aria-selected="true">' + nHome + '<span>Home</span></button>' +
          '<button role="tab" aria-selected="false" aria-label="Search, 3 new"><span class="bicon">' + nSearch + '<em class="bbadge">3</em></span><span>Search</span></button>' +
          '<button role="tab" aria-selected="false" aria-label="Saved, unread"><span class="bicon">' + nSaved + '<i class="bdot"></i></span><span>Saved</span></button>' +
          '<button role="tab" aria-selected="false">' + nBell + '<span>Alerts</span></button>' +
        '</div>' +
        '<div class="glass bnav icononly" id="nbnav2" role="tablist" aria-label="Icon-only bottom navigation">' +
          '<button class="on" role="tab" aria-selected="true" aria-label="Home">' + nHome + '</button>' +
          '<button role="tab" aria-selected="false" aria-label="Explore">' + nSearch + '</button>' +
          '<button role="tab" aria-selected="false" aria-label="Stats">' + nChart + '</button>' +
          '<button role="tab" aria-selected="false" aria-label="Profile">' + nUser + '</button>' +
          '<button role="tab" aria-selected="false" aria-label="More tabs">&#8230;</button>' +
        '</div>';
      [document.getElementById("nbnav"), document.getElementById("nbnav2")].forEach(function (bar) {
        if (!bar) return;
        Array.prototype.forEach.call(bar.querySelectorAll("button"), function (b) {
          b.addEventListener("click", function () {
            Array.prototype.forEach.call(bar.querySelectorAll("button"), function (x) { x.classList.remove("on"); x.setAttribute("aria-selected", "false"); });
            b.classList.add("on");
            b.setAttribute("aria-selected", "true");
          });
        });
      });
    }
  }
})();
