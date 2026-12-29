// Contract tests for the showcase data: run the page's render scripts with a
// minimal DOM shim and check every card against its spec.
import test from "node:test";
import assert from "node:assert/strict";
import fs from "node:fs";
import path from "node:path";
import vm from "node:vm";
import { fileURLToPath } from "node:url";

const root = path.resolve(path.dirname(fileURLToPath(import.meta.url)), "..");
const assets = path.join(root, "assets");
const specsDir = path.join(root, "specs", "components");

const scriptOrder = [
  "showcase.js",
  "components-extra.js",
  "components-more.js",
  "next-groups.js",
  "next-css.js",
  "next-init.js",
  "next-polish1.js",
  "next-polish2.js",
  "last-tone.js",
  "generalise.js",
  "next-candidates.js",
  "quality-pass.js",
  "snippets.js",
  "descriptions.js",
];

function makeDom() {
  const captured = [];
  function makeEl() {
    let html = "";
    const style = new Proxy({}, {
      get: (t, k) => (k === "setProperty" ? () => {} : (k in t ? t[k] : "")),
      set: (t, k, v) => { t[k] = v; return true; },
    });
    return {
      get innerHTML() { return html; },
      set innerHTML(v) { html = String(v); captured.push(html); },
      textContent: "", className: "", hidden: false, disabled: false, value: "",
      dataset: {}, children: [], style,
      classList: { add() {}, remove() {}, toggle() { return true; }, contains() { return false; } },
      setAttribute() {}, getAttribute() { return null; }, removeAttribute() {},
      appendChild() {}, remove() {}, addEventListener() {}, removeEventListener() {},
      querySelector() { return makeEl(); }, querySelectorAll() { return []; }, closest() { return null; },
      focus() {}, click() {}, insertBefore() {}, contains() { return false; },
      scrollIntoView() {}, getBoundingClientRect() { return { left: 0, top: 0, width: 100, height: 100 }; },
    };
  }
  const main = makeEl();
  const document = {
    getElementById: (id) => (id === "main" ? main : makeEl()),
    createElement: () => makeEl(),
    head: makeEl(), body: makeEl(), documentElement: makeEl(),
    querySelector: () => makeEl(), querySelectorAll: () => [],
    addEventListener() {}, write() {}, readyState: "complete",
  };
  const ctx = {
    document,
    navigator: { clipboard: { writeText: () => Promise.resolve() } },
    console,
    setTimeout: () => 0, clearTimeout() {}, setInterval: () => 0,
    getComputedStyle: () => ({ getPropertyValue: () => "" }),
    requestAnimationFrame: () => 0,
    localStorage: { getItem: () => null, setItem() {} },
    IntersectionObserver: function () { return { observe() {}, disconnect() {} }; },
    ResizeObserver: function () { return { observe() {}, disconnect() {} }; },
  };
  ctx.window = ctx;
  ctx.globalThis = ctx;
  const context = vm.createContext(ctx);
  for (const f of scriptOrder) {
    vm.runInContext(fs.readFileSync(path.join(assets, f), "utf8"), context, { filename: f, timeout: 8000 });
  }
  return { html: captured.join("\n"), context, captured };
}

const specs = {};
for (const f of fs.readdirSync(specsDir)) {
  if (!f.endsWith(".json")) continue;
  const spec = JSON.parse(fs.readFileSync(path.join(specsDir, f), "utf8"));
  specs[spec.name] = spec;
}

const { html, context } = makeDom();
const cardRe = /<article class="comp"[^>]*><div class="chead"><h3>([^<]+)<\/h3>[\s\S]*?<p class="desc">([\s\S]*?)<\/p><div class="demo">([\s\S]*?)<\/article>/g;
const cards = [...html.matchAll(cardRe)].map((m) => ({ name: m[1], desc: m[2], demo: m[3] }));

test("showcase renders one card per component spec", () => {
  assert.equal(cards.length, Object.keys(specs).length, "card count matches spec count");
  const names = cards.map((c) => c.name);
  assert.equal(new Set(names).size, names.length, "no duplicate cards");
  for (const name of Object.keys(specs)) {
    assert.ok(names.includes(name), `missing showcase card for ${name}`);
  }
  for (const name of names) {
    assert.ok(specs[name], `card ${name} has no spec`);
  }
});

test("every card description matches its spec", () => {
  for (const card of cards) {
    const expected = specs[card.name].description.replace(/\s+/g, " ").trim();
    const applied = (context.GL_DESCRIPTIONS && context.GL_DESCRIPTIONS[card.name]) || card.desc;
    const actual = applied.replace(/\s+/g, " ").trim();
    assert.equal(actual, expected, `description mismatch for ${card.name}`);
  }
});

test("every card has a live sample", () => {
  for (const card of cards) {
    assert.ok(card.demo.replace(/\s+/g, "").length > 20, `empty sample for ${card.name}`);
  }
});

test("every interactive control in a sample has a handler", () => {
  const allJs = scriptOrder
    .concat(["enhance.js"])
    .map((f) => fs.readFileSync(path.join(assets, f), "utf8"))
    .join("\n");
  const unhandled = [];
  for (const card of cards) {
    const ids = [...card.demo.matchAll(/<(?:button|input|textarea|select)[^>]*\bid="([^"]+)"/g)].map((m) => m[1]);
    for (const id of new Set(ids)) {
      const escaped = id.replace(/[-/\\^$*+?.()|[\]{}]/g, "\\$&");
      const re = new RegExp(`["'#]${escaped}["']`);
      if (!re.test(allJs)) unhandled.push(`${card.name} #${id}`);
    }
  }
  assert.deepEqual(unhandled, [], `interactive controls without handlers: ${unhandled.join(", ")}`);
});

test("every component has SwiftUI and Compose usage snippets", () => {
  const snippets = context.GL_SNIPPETS;
  assert.ok(snippets, "GL_SNIPPETS is defined in snippets.js");
  for (const name of Object.keys(specs)) {
    const s = snippets[name];
    assert.ok(s, `missing snippet for ${name}`);
    assert.ok(s.swift.includes(`VL${name}(`), `Swift snippet for ${name} calls VL${name}`);
    assert.ok(s.kotlin.includes(`VL${name}(`), `Compose snippet for ${name} calls VL${name}`);
    assert.ok(s.swift.split("(").length === s.swift.split(")").length, `Swift snippet for ${name} has balanced parens`);
    assert.ok(s.kotlin.split("(").length === s.kotlin.split(")").length, `Compose snippet for ${name} has balanced parens`);
  }
});

test("descriptions file covers every spec and matches it", () => {
  assert.ok(context.GL_DESCRIPTIONS, "GL_DESCRIPTIONS is defined in descriptions.js");
  assert.equal(Object.keys(context.GL_DESCRIPTIONS).length, Object.keys(specs).length);
  for (const name of Object.keys(specs)) {
    assert.equal(context.GL_DESCRIPTIONS[name], specs[name].description, `description file mismatch for ${name}`);
  }
});

test("page loads snippets and enhancements after the component passes", () => {
  const page = fs.readFileSync(path.join(assets, "preview.html"), "utf8");
  assert.ok(page.includes('<script src="components-next.js"></script>'), "preview.html loads components-next.js");
  const next = fs.readFileSync(path.join(assets, "components-next.js"), "utf8");
  const order = ["quality-pass.js", "snippets.js", "descriptions.js", "enhance.js"];
  let last = -1;
  for (const src of order) {
    const at = next.indexOf(`src="${src}"`);
    assert.ok(at >= 0, `components-next.js loads ${src}`);
    assert.ok(at > last, `${src} loads in order`);
    last = at;
  }
  const enhance = fs.readFileSync(path.join(assets, "enhance.js"), "utf8");
  for (const feature of ["glindex", "totop", "hashchange", "copyText", "IntersectionObserver", "GL_DESCRIPTIONS"]) {
    assert.ok(enhance.includes(feature), `enhance.js wires ${feature}`);
  }
});
