
/* Terminal and CodeBlock tone pass: lines and code take the shared syntax colour roles.
   Also generalises leftover sample copy in StepList / Checklist / ListRow. */
(function () {
  var main = document.getElementById("main"); if (!main) return;
  function cssVar(n, fb) { var v = getComputedStyle(document.documentElement).getPropertyValue(n).trim(); return v || fb; }
  var C = {
    plain: cssVar("--vl-color-syntax-plain", "#f5f5f3"),
    keyword: cssVar("--vl-color-syntax-keyword", "#ffffff"),
    string: cssVar("--vl-color-syntax-string", "#d6d6d3"),
    number: cssVar("--vl-color-syntax-number", "#b9b9b6"),
    type: cssVar("--vl-color-syntax-type", "#e4e4e1"),
    comment: cssVar("--vl-color-syntax-comment", "#7e7e7c"),
    punct: cssVar("--vl-color-syntax-punctuation", "#9a9a98"),
    prompt: cssVar("--vl-color-syntax-prompt", "#6f6f6d"),
    success: cssVar("--vl-color-syntax-success", "#d0d0ce"),
    error: cssVar("--vl-color-syntax-error", "#ff7777")
  };
  function cards() { return Array.prototype.slice.call(main.querySelectorAll("article.comp")); }
  function card(n) { return cards().filter(function (c) { var h = c.querySelector("h3"); return h && h.textContent.trim() === n; })[0]; }
  function esc(s) { return s.replace(/&/g, "&amp;").replace(/</g, "&lt;").replace(/>/g, "&gt;"); }
  var KW = {"let":1,"var":1,"func":1,"return":1,"if":1,"else":1,"for":1,"in":1,"while":1,"struct":1,"class":1,"enum":1,"case":1,"switch":1,"guard":1,"import":1,"public":1,"private":1,"static":1,"true":1,"false":1,"nil":1,"try":1,"await":1,"async":1,"throw":1,"init":1,"self":1,"extension":1,"protocol":1,"const":1,"fun":1,"val":1};
  function hl(code) {
    var out = "", i = 0;
    while (i < code.length) {
      var ch = code[i];
      if (ch === '"') {
        var j = i + 1;
        while (j < code.length && code[j] !== '"' && code[j] !== "\n") j++;
        if (j < code.length && code[j] === '"') j++;
        out += '<span style="color:' + C.string + '">' + esc(code.slice(i, j)) + "</span>"; i = j;
      } else if (ch === "/" && code[i + 1] === "/") {
        var k = i; while (k < code.length && code[k] !== "\n") k++;
        out += '<span style="color:' + C.comment + '">' + esc(code.slice(i, k)) + "</span>"; i = k;
      } else if (/[0-9]/.test(ch)) {
        var m = i; while (m < code.length && /[0-9.]/.test(code[m])) m++;
        out += '<span style="color:' + C.number + '">' + esc(code.slice(i, m)) + "</span>"; i = m;
      } else if (/[A-Za-z_]/.test(ch)) {
        var n = i; while (n < code.length && /[A-Za-z0-9_]/.test(code[n])) n++;
        var w = code.slice(i, n);
        var col = KW[w] ? C.keyword : (/[A-Z]/.test(w[0]) ? C.type : C.plain);
        out += '<span style="color:' + col + '">' + esc(w) + "</span>"; i = n;
      } else if ("(){}[],.:;".indexOf(ch) >= 0) {
        out += '<span style="color:' + C.punct + '">' + esc(ch) + "</span>"; i++;
      } else { out += '<span style="color:' + C.plain + '">' + esc(ch) + "</span>"; i++; }
    }
    return out;
  }
  // Terminal
  var tc = card("Terminal");
  if (tc) {
    var d = tc.querySelector(".desc"); if (d) d.textContent = "Terminal panel: monospaced log lines on the dark surface inside a hairline rounded box, with token-based tones for the prompt, command, output, success and error lines.";
    var demo = tc.querySelector(".demo");
    if (demo) demo.innerHTML =
      '<div class="terminal" style="background:var(--paper)">' +
      '<div class="t" style="color:' + C.prompt + '">Terminal</div>' +
      '<div class="line" style="font-family:ui-monospace,Menlo,monospace;font-size:11.5px"><span style="color:' + C.prompt + '">$</span> <span style="color:' + C.plain + '">build library</span></div>' +
      '<div class="line" style="font-family:ui-monospace,Menlo,monospace;font-size:11.5px;color:' + C.punct + '">Compiling 12 components...</div>' +
      '<div class="line" style="font-family:ui-monospace,Menlo,monospace;font-size:11.5px;color:' + C.punct + '">Linking tokens</div>' +
      '<div class="line" style="font-family:ui-monospace,Menlo,monospace;font-size:11.5px;color:' + C.success + '">&#10003; Build finished in 1.2s</div>' +
      '<div class="line" style="font-family:ui-monospace,Menlo,monospace;font-size:11.5px;color:' + C.error + '">&#10007; 1 warning in Card</div>' +
      "</div>";
  }
  // CodeBlock
  var cc = card("CodeBlock");
  if (cc) {
    var d2 = cc.querySelector(".desc"); if (d2) d2.textContent = "Monospaced code panel with a language label, optional line numbers, horizontal scroll and a copy control that confirms with a check; keywords, strings, numbers, types, comments and punctuation take the shared syntax tokens.";
    var pre = cc.querySelector(".ccode");
    if (pre) {
      var src = "struct Button {\n  let title = \"Continue\" // label\n  var progress = 0.75\n  func tap() { run() }\n}";
      pre.innerHTML = hl(src);
      pre.setAttribute("style", "font-family:ui-monospace,Menlo,monospace;font-size:11.5px;line-height:1.5;white-space:pre");
    }
    var lang = cc.querySelector(".cheadrow span"); if (lang) lang.style.color = C.prompt;
  }
  // Sample copy generalisation
  var swaps = [["Connect a wallet", "Create an account"], ["Link the account holding your collection.", "Sign up with an email address."], ["Add a passkey", "Verify your email"], ["Confirm payouts with Face ID instead of a seed phrase.", "Tap the link we send you."], ["Fund your account", "Set a display name"], ["Move funds in to start listing.", "Choose how you appear in the app."], ["Publish your first listing", "Finish setup"]];
  cards().forEach(function (c) {
    var h = c.querySelector("h3"); if (!h) return;
    if (h.textContent.trim() === "ListRow") { var dd = c.querySelector(".desc"); if (dd) dd.textContent = "Row for a list item or setting: leading icon, name, subtitle and trailing value."; }
  });
  main.querySelectorAll(".steps *, .checklist *").forEach(function (el) {
    if (el.children.length) return;
    var t = el.textContent;
    swaps.forEach(function (p) { if (t === p[0]) el.textContent = p[1]; });
  });
})();
