var EXTRA_GROUPS=[["Selection & input",[["Select","select.component.json","Form field that opens a single-choice list, showing the current value with a chevron and one selected row.","\n<div style=\"display:flex;flex-direction:column;gap:6px\">\n  <span style=\"font-size:11px;color:var(--mute)\">Network</span>\n  <div class=\"glass\" style=\"display:flex;align-items:center;justify-content:space-between;height:44px;padding:0 14px;border-radius:999px;cursor:pointer\">\n    <span style=\"font-size:12px\">Mainnet</span><span style=\"color:var(--mute);font-size:10px\">&#9662;</span>\n  </div>\n  <div style=\"font-size:10.5px;color:var(--vl-theme-danger)\">Pick a network to continue</div>\n</div>\n"],["DropdownMenu","dropdown-menu.component.json","Anchor button that opens a floating Liquid Glass menu of actions with one checkmark on the active item.","\n<div style=\"position:relative\">\n  <button class=\"btn\" id=\"xmenubtn\" style=\"height:40px;padding:0 18px;font-size:9px\" aria-expanded=\"false\">Sort by &#9662;</button>\n  <div id=\"xmenu\" class=\"glass\" style=\"display:none;position:absolute;top:46px;left:0;z-index:20;min-width:170px;border-radius:16px;padding:4px 0\">\n    <button class=\"xmenu-item on\">Recent first</button>\n    <button class=\"xmenu-item\">Name</button>\n    <button class=\"xmenu-item\">Price</button>\n  </div>\n</div>\n"],["NumberField","number-field.component.json","Numeric input with optional minus and plus step buttons, tabular digits and clamped range.","\n<div class=\"control\">\n  <span class=\"ct\">Quantity</span>\n  <span class=\"stepper\">\n    <button id=\"xnumminus\" aria-label=\"Decrease quantity\">&minus;</button>\n    <span class=\"num\" id=\"xnumval\">1</span>\n    <button id=\"xnumplus\" aria-label=\"Increase quantity\">+</button>\n  </span>\n</div>\n"],["OTPField","otp-field.component.json","Row of single-digit boxes for one-time codes with auto-advance focus and a paste caret highlight.","\n<div class=\"otprow\" id=\"xotp\" style=\"display:flex;gap:8px\" aria-label=\"Verification code\">\n  <input class=\"otpbox\" inputmode=\"numeric\" maxlength=\"1\" aria-label=\"Digit 1 of 6\" />\n  <input class=\"otpbox\" inputmode=\"numeric\" maxlength=\"1\" aria-label=\"Digit 2 of 6\" />\n  <input class=\"otpbox\" inputmode=\"numeric\" maxlength=\"1\" aria-label=\"Digit 3 of 6\" />\n  <input class=\"otpbox\" inputmode=\"numeric\" maxlength=\"1\" aria-label=\"Digit 4 of 6\" />\n  <input class=\"otpbox\" inputmode=\"numeric\" maxlength=\"1\" aria-label=\"Digit 5 of 6\" />\n  <input class=\"otpbox\" inputmode=\"numeric\" maxlength=\"1\" aria-label=\"Digit 6 of 6\" />\n</div>\n"],["PinPad","pin-pad.component.json","Numeric keypad with masked PIN dots and a backspace key for passcode entry.","\n<div style=\"display:flex;flex-direction:column;align-items:center;gap:12px\">\n  <div style=\"display:flex;gap:8px\" id=\"xpindots\" aria-label=\"PIN, 0 of 4 digits entered\">\n    <span class=\"pindot\"></span><span class=\"pindot\"></span><span class=\"pindot\"></span><span class=\"pindot\"></span>\n  </div>\n  <div class=\"pinpad\" id=\"xpinpad\">\n    <button>1</button><button>2</button><button>3</button>\n    <button>4</button><button>5</button><button>6</button>\n    <button>7</button><button>8</button><button>9</button>\n    <span></span><button>0</button><button aria-label=\"Delete digit\">&#9003;</button>\n  </div>\n</div>\n"],["TagsInput","tags-input.component.json","Glass field holding removable label chips with an inline text input and a clear-all control.","\n<div class=\"glass\" style=\"border-radius:16px;padding:12px;display:flex;gap:8px;flex-wrap:wrap;align-items:center\" id=\"xtags\">\n  <span class=\"tagchip\">design <button aria-label=\"Remove design\">&times;</button></span>\n  <span class=\"tagchip\">ios <button aria-label=\"Remove ios\">&times;</button></span>\n  <input id=\"xtaginput\" placeholder=\"Add a tag\" style=\"background:none;border:0;outline:0;color:var(--ink);font-size:12px;min-width:90px\" />\n</div>\n"],["Rating","rating.component.json","Row of star buttons for a 1-to-5 rating with keyboard and screen-reader adjustable value.","\n<div style=\"display:flex;gap:2px;align-items:center\" id=\"xrating\" role=\"radiogroup\" aria-label=\"Rating\">\n  <button class=\"starbtn on\" aria-label=\"1 star\">&#9733;</button>\n  <button class=\"starbtn on\" aria-label=\"2 stars\">&#9733;</button>\n  <button class=\"starbtn on\" aria-label=\"3 stars\">&#9733;</button>\n  <button class=\"starbtn\" aria-label=\"4 stars\">&#9734;</button>\n  <button class=\"starbtn\" aria-label=\"5 stars\">&#9734;</button>\n</div>\n"]]],["Actions & status",[["FloatingActionButton","floating-action-button.component.json","Round glass action button pinned to the corner with an icon, optional label and pressed scale.","\n<div style=\"display:flex;justify-content:flex-end;gap:10px\">\n  <button class=\"fab\" aria-label=\"Add item\">+</button>\n</div>\n"],["Tooltip","tooltip.component.json","Small dark bubble with an arrow that names a control, opened on long-press or focus and dismissed on tap-away.","\n<div style=\"display:flex;justify-content:center;padding-top:6px\">\n  <div class=\"tooltip-bubble\">Copies the address</div>\n</div>\n"],["StatusPill","status-pill.component.json","Tiny capsule with a leading dot and a short state label for live, pending, error and neutral states.","\n<div style=\"display:flex;gap:8px;flex-wrap:wrap\">\n  <span class=\"statuspill live\"><i></i>Live</span>\n  <span class=\"statuspill pending\"><i></i>Pending</span>\n  <span class=\"statuspill error\"><i></i>Error</span>\n</div>\n"],["Kbd","kbd.component.json","Small keycap glyph naming a keyboard shortcut, inline beside text with a hairline edge and soft key shadow.","\n<div style=\"display:flex;gap:8px;align-items:center;font-size:12px;color:var(--mute)\">\n  <span class=\"kbd\">&#8984;</span><span class=\"kbd\">K</span>\n  <span style=\"margin-left:6px\">Search</span>\n</div>\n"]]],["Planning & data",[["Calendar","calendar.component.json","Month grid of days with one selected day filled white, today outlined, and previous/next month controls.","\n<div class=\"cal\" style=\"padding:0\">\n  <div class=\"cmonth\" style=\"padding:0 0 4px\"><span id=\"xcalmonth\">January 2027</span><span class=\"nav\"><button id=\"xcalprev\" aria-label=\"Previous month\">&#8249;</button><button id=\"xcalnext\" aria-label=\"Next month\">&#8250;</button></span></div>\n  <div class=\"grid\" id=\"xcalgrid\"></div>\n</div>\n"],["KeyValueList","key-value-list.component.json","Stacked glass card of label and value rows with hairline dividers, tabular numerals and copy affordance on long-press.","\n<div class=\"glass\" style=\"border-radius:16px;overflow:hidden\">\n  <div class=\"kvrow\"><span>Network</span><b>Mainnet</b></div>\n  <div class=\"kvrow\"><span>Fee</span><b class=\"num\">0.0025</b></div>\n  <div class=\"kvrow\"><span>Status</span><b>Confirmed</b></div>\n</div>\n"],["PageDots","page-dots.component.json","Row of small dots marking the active page, with the current dot elongated; tappable when more than one page.","\n<div style=\"display:flex;gap:4px;align-items:center\" id=\"xdots\" aria-label=\"Page navigation\">\n  <button class=\"pdot\" aria-label=\"Page 1 of 4\"></button>\n  <button class=\"pdot on\" aria-label=\"Page 2 of 4\"></button>\n  <button class=\"pdot\" aria-label=\"Page 3 of 4\"></button>\n  <button class=\"pdot\" aria-label=\"Page 4 of 4\"></button>\n</div>\n"]]]];
var EXTRA_CSS="\n.wheelopt{background:none;border:0;color:var(--mute);font-family:var(--font-heading);font-size:12px;padding:4px 10px;border-radius:999px;cursor:pointer;min-height:28px}\n.wheelopt.on{background:var(--accent);color:var(--on-accent);font-weight:600}\n.xmenu-item{display:block;width:100%;border:0;background:none;text-align:left;padding:9px 14px;color:var(--ink);font-family:var(--font-body);font-size:11.5px;cursor:pointer}\n.xmenu-item.on{font-weight:600}\n.xmenu-item.on::after{content:\"\\2713\";float:right}\n.pindot{width:10px;height:10px;border-radius:999px;border:1px solid var(--line);display:inline-block}\n.pindot.on{background:var(--ink);border-color:transparent}\n.pinpad{display:grid;grid-template-columns:repeat(3,44px);gap:8px}\n.pinpad button{height:44px;border-radius:999px;border:1px solid var(--glass-edge);background:var(--glass-fill);color:var(--ink);font-family:var(--font-heading);font-size:15px;font-weight:600;cursor:pointer}\n.pinpad button:active{transform:scale(.95)}\n.otpbox{width:38px;height:46px;border-radius:10px;border:1px solid var(--line);background:color-mix(in srgb,var(--ink) 4%,transparent);color:var(--ink);text-align:center;font-family:var(--font-heading);font-size:17px;font-weight:600;outline:0}\n.otpbox:focus{border-color:var(--ink)}\n.starbtn{background:none;border:0;padding:0;width:44px;height:44px;color:var(--mute);font-size:20px;cursor:pointer}\n.starbtn.on{color:var(--ink)}\n.tagchip{display:inline-flex;align-items:center;gap:4px;height:26px;padding:0 10px;border-radius:999px;background:var(--accent);color:var(--on-accent);font-size:11px;font-weight:600}\n.tagchip button{background:none;border:0;color:inherit;font-size:13px;line-height:1;cursor:pointer;padding:0 0 0 2px}\n.pdot{width:44px;height:28px;border:0;background:none;padding:0;position:relative;cursor:pointer}\n.pdot::after{content:\"\";position:absolute;left:50%;top:50%;transform:translate(-50%,-50%);width:8px;height:8px;border-radius:999px;background:color-mix(in srgb,var(--mute) 55%,transparent);transition:width 180ms cubic-bezier(.2,0,0,1)}\n.pdot.on::after{width:22px;background:var(--ink)}\n.tooltip-bubble{display:inline-flex;align-items:center;height:30px;padding:0 12px;border-radius:10px;background:var(--surface);border:1px solid var(--line);box-shadow:0 10px 30px rgba(0,0,0,0.42);font-size:11px;color:var(--ink)}\n.fab{width:56px;height:56px;border-radius:999px;border:1px solid var(--glass-edge);background:var(--glass-fill);box-shadow:var(--glass-sheen),var(--glass-shadow);color:var(--ink);font-size:24px;line-height:1;cursor:pointer;transition:transform 120ms cubic-bezier(.2,0,0,1)}\n.fab:active{transform:scale(.94)}\n.kbd{display:inline-grid;place-items:center;min-width:24px;height:24px;padding:0 6px;border-radius:4px;background:color-mix(in srgb,var(--ink) 6%,transparent);border:1px solid var(--line);font-family:var(--font-heading);font-size:11px;font-weight:600;color:var(--body)}\n.statuspill{display:inline-flex;align-items:center;gap:6px;height:26px;padding:0 10px;border-radius:999px;border:1px solid var(--line);background:color-mix(in srgb,var(--ink) 6%,transparent);font-family:var(--font-heading);font-size:11px;font-weight:600;color:var(--ink)}\n.statuspill i{width:6px;height:6px;border-radius:999px;background:var(--mute);display:block}\n.statuspill.live i{background:var(--ink)}\n.statuspill.error{color:var(--vl-theme-danger);border-color:color-mix(in srgb,var(--vl-theme-danger) 50%,transparent)}\n.statuspill.error i{background:var(--vl-theme-danger)}\n.kvrow{display:flex;align-items:center;justify-content:space-between;min-height:44px;padding:0 16px;border-top:1px solid var(--line);font-size:12px}\n.kvrow:first-child{border-top:0}\n.kvrow span{color:var(--mute)}\n.kvrow b{font-weight:600;font-family:var(--font-heading)}\n";

(function extraInit() {
  var main = document.getElementById("main");
  if (!main) return;
  var style = document.createElement("style");
  style.textContent = EXTRA_CSS;
  document.head.appendChild(style);

  EXTRA_GROUPS.forEach(function (group) {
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
  if (meta) meta.textContent = (main.querySelectorAll(".comp").length) + " components";

  (function () {
    var grid = document.getElementById("xcalgrid"), label = document.getElementById("xcalmonth");
    if (!grid) return;
    var months = ["January","February","March","April","May","June","July","August","September","October","November","December"];
    var y = 2027, m = 0, sel = 12;
    function draw() {
      label.textContent = months[m] + " " + y;
      var first = new Date(y, m, 1), days = new Date(y, m + 1, 0).getDate();
      var html = ["S","M","T","W","T","F","S"].map(function (d) { return '<span class="wd">' + d + '</span>'; }).join("");
      for (var i = 0; i < first.getDay(); i++) html += '<span class="blank"></span>';
      for (var d = 1; d <= days; d++) html += '<button class="' + (d === sel ? "on" : "") + '" data-day="' + d + '">' + d + '</button>';
      grid.innerHTML = html;
      Array.prototype.forEach.call(grid.querySelectorAll("button"), function (b) {
        b.addEventListener("click", function () { sel = Number(b.dataset.day); draw(); });
      });
    }
    document.getElementById("xcalprev").addEventListener("click", function () { m--; if (m < 0) { m = 11; y--; } draw(); });
    document.getElementById("xcalnext").addEventListener("click", function () { m++; if (m > 11) { m = 0; y++; } draw(); });
    draw();
  })();

  var mbtn = document.getElementById("xmenubtn"), menu = document.getElementById("xmenu");
  if (mbtn && menu) {
    mbtn.addEventListener("click", function () {
      var open = menu.style.display !== "none";
      menu.style.display = open ? "none" : "block";
      mbtn.setAttribute("aria-expanded", String(!open));
    });
    Array.prototype.forEach.call(menu.querySelectorAll(".xmenu-item"), function (item) {
      item.addEventListener("click", function () {
        Array.prototype.forEach.call(menu.querySelectorAll(".xmenu-item"), function (x) { x.classList.remove("on"); });
        item.classList.add("on");
        menu.style.display = "none";
      });
    });
  }

  var val = 1, valEl = document.getElementById("xnumval");
  function drawNum() { if (!valEl) return; valEl.textContent = val; document.getElementById("xnumminus").disabled = val <= 1; document.getElementById("xnumplus").disabled = val >= 9; }
  var nm = document.getElementById("xnumminus"), np = document.getElementById("xnumplus");
  if (nm) nm.addEventListener("click", function () { val = Math.max(1, val - 1); drawNum(); });
  if (np) np.addEventListener("click", function () { val = Math.min(9, val + 1); drawNum(); });
  drawNum();

  var pin = "", dots = document.querySelectorAll("#xpindots .pindot");
  var pad = document.getElementById("xpinpad");
  function drawPin() { Array.prototype.forEach.call(dots, function (d, i) { d.classList.toggle("on", i < pin.length); }); }
  if (pad) Array.prototype.forEach.call(pad.querySelectorAll("button"), function (b) {
    b.addEventListener("click", function () {
      if (b.textContent.trim() === "\u232b") pin = pin.slice(0, -1);
      else if (pin.length < 4) pin += b.textContent.trim();
      drawPin();
    });
  });
  drawPin();

  var otp = document.querySelectorAll("#xotp .otpbox");
  Array.prototype.forEach.call(otp, function (box, i) {
    box.addEventListener("input", function () {
      box.value = box.value.replace(/\D/g, "").slice(0, 1);
      if (box.value && otp[i + 1]) otp[i + 1].focus();
    });
    box.addEventListener("keydown", function (e) {
      if (e.key === "Backspace" && !box.value && otp[i - 1]) otp[i - 1].focus();
    });
  });

  var stars = document.querySelectorAll("#xrating .starbtn");
  var rating = 3;
  function drawStars() { Array.prototype.forEach.call(stars, function (s, i) { s.classList.toggle("on", i < rating); s.textContent = i < rating ? "\u2605" : "\u2606"; }); }
  Array.prototype.forEach.call(stars, function (s, i) { s.addEventListener("click", function () { rating = i + 1; drawStars(); }); });
  drawStars();

  var tagHost = document.getElementById("xtags"), tagInput = document.getElementById("xtaginput");
  function addTag(text) {
    var t = text.trim();
    if (!t) return;
    var chip = document.createElement("span");
    chip.className = "tagchip";
    chip.innerHTML = t + ' <button aria-label="Remove ' + t.replace(/"/g, "&quot;") + '">&times;</button>';
    tagHost.insertBefore(chip, tagInput);
    chip.querySelector("button").addEventListener("click", function () { chip.remove(); });
  }
  if (tagHost) {
    Array.prototype.forEach.call(tagHost.querySelectorAll(".tagchip button"), function (b) {
      b.addEventListener("click", function () { b.parentElement.remove(); });
    });
    tagInput.addEventListener("keydown", function (e) {
      if (e.key === "Enter") { e.preventDefault(); addTag(tagInput.value); tagInput.value = ""; }
    });
  }

  var dots2 = document.querySelectorAll("#xdots .pdot");
  Array.prototype.forEach.call(dots2, function (d2) {
    d2.addEventListener("click", function () {
      Array.prototype.forEach.call(dots2, function (x) { x.classList.remove("on"); });
      d2.classList.add("on");
    });
  });
})();
