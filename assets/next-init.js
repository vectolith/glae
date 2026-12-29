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
    follow.style.background = on ? "color-mix(in srgb,var(--ink) 8%,transparent)" : "";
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
})();
