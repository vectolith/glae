/* Copy generalisation pass: replaces product-specific sample wording left in the early
   showcase data with neutral copy, and refreshes component descriptions to match the specs. */
(function () {
  var main = document.getElementById("main");
  if (!main) return;

  var swaps = [
    ["Connect a wallet", "Create an account"],
    ["Link the account holding your collection.", "Sign up with an email address."],
    ["Add a passkey", "Verify your email"],
    ["Confirm payouts with Face ID instead of a seed phrase.", "Tap the link we send you."],
    ["Fund your account", "Set a display name"],
    ["Move funds in to start listing.", "Choose how you appear in the app."],
    ["Publish your first listing", "Publish your first page"],
    ["Your Dune Print listing is live. Want me to share it?", "Your page is live. Want me to share it?"],
    ["Item removed from collection", "Item removed"],
    ["Item restored to collection", "Item restored"],
    ["Maya liked your listing", "Maya liked your post"],
    ["Night Harbor is getting attention.", "It's getting some attention."],
    ["Remove Dune Print?", "Delete this item?"],
    ["It will be taken out of your collection. This can't be undone.", "It will be removed for good. This can't be undone."],
    ["Remove from collection", "Delete"],
    ["$ sync collection", "$ build project"],
    ["24 items synced \u00b7 1.2s", "Build finished \u00b7 1.2s"],
    ["Night Harbor print, 24 \u00d7 36 in. Added to the collection on 12 Jan.", "Design draft, 24 \u00d7 36 in. Updated on 12 Jan."],
    ["Add a note to this collection...", "Add a note..."],
    ["Search collection", "Search items"],
    ["Your collection, activity and payouts in one place.", "Your work, activity and updates in one place."],
    ["0x7F4A\u20263A2C", "@maya.chen"],
    ["Night Harbor", "Studio Plan"],
    ["Dune Print", "Draft 01"]
  ];
  var exact = { "Collection": "Recent" };

  function fix(text) {
    var out = text;
    swaps.forEach(function (p) { out = out.split(p[0]).join(p[1]); });
    if (exact[out]) out = exact[out];
    return out;
  }

  function walk(node) {
    if (node.nodeType === 3) {
      var next = fix(node.nodeValue);
      if (next !== node.nodeValue) node.nodeValue = next;
      return;
    }
    if (node.nodeType !== 1) return;
    for (var i = 0; i < node.childNodes.length; i++) walk(node.childNodes[i]);
    ["placeholder", "aria-label", "title"].forEach(function (a) {
      if (node.hasAttribute && node.hasAttribute(a)) {
        var v = node.getAttribute(a), n = fix(v);
        if (n !== v) node.setAttribute(a, n);
      }
    });
  }
  walk(main);

  var descs = {
    EmptyState: "Empty list state: an icon that matches the reason (magnifier-slash no results, tray no items, clock no activity, inbox nothing new), one muted line, one glass button with its own icon (compass for explore, plus for create).",
    TokenIcon: "Round icon with an initial and an optional badge at the bottom corner.",
    Marquee: "Infinite scrolling strip: the content is duplicated and scrolls horizontally on a continuous loop, paused when reduced motion is on.",
    ListRow: "Row for an item or setting: leading icon, name, subtitle and trailing value.",
    AccountChip: "Account chip: glass capsule with an avatar, a short handle and a chevron.",
    Terminal: "Terminal panel: monospaced log lines on the dark surface inside a hairline rounded box, with token-based tones for prompt, command, output, success and error lines."
  };
  Array.prototype.forEach.call(main.querySelectorAll("article.comp"), function (card) {
    var h = card.querySelector("h3");
    if (!h) return;
    var d = descs[h.textContent.trim()];
    if (d) { var p = card.querySelector(".desc"); if (p) p.textContent = d; }
  });

  // Marquee content: neutral status items instead of market tickers.
  var track = document.getElementById("marquee");
  if (track) {
    var items = ["Version 2.4 <b>Shipped</b>", "New components <b>12</b>", "Docs <b>Updated</b>", "Build time <b>&#8595; 18%</b>", "Dark mode <b>Refined</b>", "Community <b>+240</b>"]
      .map(function (s) { return "<span>" + s + "</span>"; }).join("");
    track.innerHTML = items + items + items + items;
  }
})();
