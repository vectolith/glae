/* GLÆ showcase theme switcher: swaps the theme roles between the default
   Black and White and the example themes Ocean and Sunset. */
(function () {
  var root = document.documentElement;
  var buttons = Array.prototype.slice.call(document.querySelectorAll(".themeswitch button"));
  if (!buttons.length) return;

  function apply(name) {
    var known = buttons.some(function (b) { return b.dataset.theme === name; });
    if (!known) name = "bw";
    if (name === "bw") root.removeAttribute("data-theme");
    else root.setAttribute("data-theme", name);
    buttons.forEach(function (b) {
      var on = b.dataset.theme === name;
      b.classList.toggle("on", on);
      b.setAttribute("aria-pressed", on ? "true" : "false");
    });
  }

  buttons.forEach(function (b) {
    b.addEventListener("click", function () {
      apply(b.dataset.theme);
      try { localStorage.setItem("glae-theme", b.dataset.theme); } catch (e) {}
    });
  });

  var saved = "bw";
  try { saved = localStorage.getItem("glae-theme") || "bw"; } catch (e) {}
  apply(saved);
})();
