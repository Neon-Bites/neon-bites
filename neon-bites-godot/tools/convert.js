/* Turns the game code in ../neon-bites/js into Godot scripts (GDScript) in ./game.
   Rules, menus, map and tutorial are converted; drawing, sound, touch and saving are hand-written in ./native. */
const fs = require('fs'), path = require('path'), acorn = require('acorn'), walk = require('acorn-walk');
const SRC = path.join(__dirname, '../../neon-bites/js/'), OUT = path.join(__dirname, '../game/');
const FILES = [['config', 'CONFIG'], ['save', 'Save'], ['art', 'Art'], ['skin', 'SkinArt'], ['fx', 'FX'], ['regulars', 'Regulars'], ['reviews', 'Reviews'], ['talk', 'Talk'], ['boosts', 'Boosts'], ['styles', 'Styles'], ['secrets', 'Secrets'], ['eggs', 'Eggs'], ['shift', 'Shift'], ['awards', 'Awards'], ['daily', 'Daily'], ['missions', 'Missions'], ['neon', 'Neon'], ['entities/station', 'Stations'],
  ['entities/plate', 'Plates'], ['entities/customer', 'Customers'], ['sprites', 'Sprites'], ['game', 'Games'], ['gui', 'GUI'], ['tips', 'Tips'], ['tutorial', 'Tutorial'], ['ui', 'UI'], ['main', 'App']];
const { PATCH, NATIVE, EXTRA } = require('./native_parts.js');
const CTX = new Set('save restore translate scale rotate beginPath moveTo lineTo closePath arc ellipse rect roundRect quadraticCurveTo bezierCurveTo fill stroke clip fillRect strokeRect fillText strokeText measureText drawImage createLinearGradient createRadialGradient addColorStop'.split(' '));
const CTXP = new Set('fillStyle strokeStyle lineWidth lineCap lineJoin globalAlpha globalCompositeOperation shadowColor shadowBlur shadowOffsetY font textAlign textBaseline filter'.split(' '));
const HELP = { map: 2, filter: 2, forEach: 2, find: 2, findIndex: 2, some: 2, every: 2, flatMap: 2, reduce: 2, sort: 2, includes: 0, indexOf: 0, slice: 0, splice: 0, concat: 0, join: 0, push: 0, pop: 0, shift: 0, reverse: 0, at: 0, has: 0, entries: 0, toUpperCase: 0, toLowerCase: 0, startsWith: 0, split: 0, padStart: 0, charCodeAt: 0, toFixed: 0, replace: 0 };
const BAD = new Set(('if elif else for while match when break continue pass return class class_name extends is in as self super signal func static const enum var breakpoint preload await yield assert void PI TAU INF NAN and or not true false null ' +
  'abs ceil floor round min max clamp sin cos tan sign pow exp log sqrt fmod lerp str len range print load int float bool String Array Dictionary Color Rect2 Vector2 Node Input Time wrap type_string char ord hash seed get set call free connect notification script tr snapped step_decimals ease remap wrapf wrapi randf randi').split(' '));
const mn = n => BAD.has(n) ? n + '_' : n;
const cut = a => a.filter(Boolean);
/* ---------- read ---------- */
const mods = FILES.map(([f, cls]) => {
  let s = fs.readFileSync(SRC + f + '.js', 'utf8');
  for (const [a, b] of PATCH[f] || []) { const n = s.split(a).length - 1; if (n !== 1) throw new Error(`patch for ${f} found ${n} times: ${a.slice(0, 90)}`); s = s.replace(a, () => b); }
  return { f, cls, s, ast: acorn.parse(s, { ecmaVersion: 2022, locations: true }), funcs: [], vars: new Map(), setup: [], used: new Set() };
});
const global = new Map();         // JS name -> {k:'mod'|'fn'|'var'|'class', ...}
const members = {};               // singleton -> member -> {k:'fn'|'var'|'get', mod, name}
const classes = {};               // JS class -> {mod, methods:Map, getters:Set, statics:Set, extra:[[name, fnNode, scope, mod]]}
const RES = new Set([...BAD, 'G', 'Canvas', ...FILES.map(f => f[1])]);
const uniq = (m, n) => { let q = RES.has(n) ? n + '_' : n, i = 2; while (m.used.has(q)) q = n + '_' + i++; m.used.add(q); return q; };
/* biggest number of arguments any method name is defined or called with: every version accepts that many */
const arity = {}, propFns = new Set(), ctxish = new Set(['ctx', 'c', 'g', 'b', 'q']);
for (const m of mods) walk.full(m.ast, n => {
  if (n.type === 'MethodDefinition') arity[n.key.name] = Math.max(arity[n.key.name] || 0, n.value.params.length);
  if (n.type === 'CallExpression' && n.callee.type === 'MemberExpression' && !n.callee.computed) { const k = n.callee.property.name; if (!n.arguments.some(a => a.type === 'SpreadElement')) arity[k] = Math.max(arity[k] || 0, n.arguments.length); }
});
for (const m of mods) walk.fullAncestor(m.ast, (n, a) => { if (n.type !== 'Property' || n.computed || !['ArrowFunctionExpression', 'FunctionExpression'].includes(n.value.type)) return; const d = a[a.length - 3]; if (d && (d.type === 'VariableDeclarator' && a.length < 6 || d.type === 'ReturnStatement' && a.length < 12 && ['gui', 'neon'].includes(m.f))) return; propFns.add(n.key.name || n.key.value); });
/* ---------- output helper ---------- */
class Fn {                        // one function being written
  constructor(mod, parent, cls) { this.mod = mod; this.parent = parent; this.cls = cls; this.lines = []; this.ind = 1; this.names = parent ? parent.names : new Set(); this.tmp = parent ? parent.tmp : { n: 0 }; }
  put(l) { this.lines.push('\t'.repeat(this.ind) + l); }
}
const isFn = n => n && (n.type === 'ArrowFunctionExpression' || n.type === 'FunctionExpression');
/* ---------- scopes for local names ---------- */
class Scope { constructor(up, fn) { this.up = up; this.fn = fn; this.m = new Map(); } find(n) { for (let s = this; s; s = s.up) if (s.m.has(n)) return s.m.get(n); return null; } }
const patNames = p => !p ? [] : p.type === 'Identifier' ? [p.name] : p.type === 'ArrayPattern' ? p.elements.flatMap(patNames) : p.type === 'ObjectPattern' ? p.properties.flatMap(q => patNames(q.value)) : p.type === 'AssignmentPattern' ? patNames(p.left) : p.type === 'RestElement' ? patNames(p.argument) : [];
/* does a nested function use `name`, and is it changed after it was made? Then it lives in a one-item list, so both see changes. */
function needsBox(body, name, declNode, isLoop) {
  let cap = false, sets = 0, early = false; const from = declNode ? declNode.end : 0;
  const go = (n, depth) => { if (!n || typeof n.type !== 'string') return;
    if (isFn(n) || n.type === 'FunctionDeclaration') { if (n.params.flatMap(patNames).includes(name)) return; depth++; }
    if (n.type === 'Identifier' && n.name === name && depth > 0) { cap = true; if (n.start < from) early = true; }
    if ((n.type === 'AssignmentExpression' && patNames(n.left).includes(name)) || (n.type === 'UpdateExpression' && n.argument.name === name)) sets++;
    for (const k in n) { if (k === 'type' || k === 'loc') continue; const v = n[k];
      if (n.type === 'MemberExpression' && k === 'property' && !n.computed) continue; if (n.type === 'Property' && k === 'key' && !n.computed && !n.shorthand) continue;
      if (Array.isArray(v)) v.forEach(x => go(x, depth)); else if (v && typeof v === 'object') go(v, depth); } };
  go(body, 0); return cap && (early || (!isLoop && sets > 0));
}
const err = (F, n, msg) => { throw new Error(`${F.mod.f}:${n.loc.start.line}:${n.loc.start.column} ${msg}: ${F.mod.s.slice(n.start, n.start + 110)}`); };
const Q = s => JSON.stringify(s).replace(/\\u([0-9a-f]{4})/g, '\\u$1');
const local = (F, sc, name, boxed) => { if (name === '_') name = '_u'; let q = RES.has(name) || global.has(name) ? name + '_' : name, i = 2; while (F.names.has(q) || F.mod.used.has(q)) q = name.replace(/_$/, '') + '_' + i++; F.names.add(q); sc.m.set(name === '_u' ? '_' : name, { k: 'loc', gd: boxed ? q + '[0]' : q, raw: q, boxed }); return q; };
const temp = F => { const q = '_t' + (++F.tmp.n); return q; };
/* ---------- types (just enough) ---------- */
const BOOLOPS = new Set(['===', '!==', '==', '!=', '<', '>', '<=', '>=', 'instanceof']);
const isBool = n => n.type === 'Literal' && typeof n.value === 'boolean' || n.type === 'BinaryExpression' && BOOLOPS.has(n.operator) || n.type === 'UnaryExpression' && n.operator === '!' || n.type === 'LogicalExpression' && n.operator !== '??' && isBool(n.left) && isBool(n.right) || n.type === 'CallExpression' && n.callee.type === 'MemberExpression' && ['some', 'every', 'includes', 'startsWith', 'has', 'test', 'owns', 'isNew'].includes(n.callee.property.name);
const isStr = n => n.type === 'Literal' && typeof n.value === 'string' || n.type === 'TemplateLiteral' || n.type === 'BinaryExpression' && n.operator === '+' && (isStr(n.left) || isStr(n.right));
const ref = (F, r) => r.S || (r.k === 'loc' ? r.gd : (r.mod.cls === F.mod.cls && !F.cls ? '' : r.mod.cls + '.') + r.name);
/* ---------- expressions ---------- */
function T(F, sc, n) { if (isBool(n)) return E(F, sc, n);
  if (n.type === 'LogicalExpression' && n.operator !== '??') return `(${T(F, sc, n.left)} ${n.operator === '&&' ? 'and' : 'or'} ${T(F, sc, n.right)})`;
  if (n.type === 'ConditionalExpression') return `(${T(F, sc, n.consequent)} if ${T(F, sc, n.test)} else ${T(F, sc, n.alternate)})`;
  return `G.t(${E(F, sc, n)})`; }
const lookup = (F, sc, name) => sc.find(name) || F.mod.vars.get(name) || global.get(name);
function single(F, sc, n) {        // `this` in a singleton, or its name -> the singleton's name
  if (n.type === 'ThisExpression') { for (let s = sc; s; s = s.up) if (s.self !== undefined) return s.self; return null; }
  if (n.type === 'Identifier') { const l = sc.find(n.name); if (l) return l.S || null; if (members[n.name]) return n.name; } return null;
}
const memb = (F, S, p) => { const r = members[S][p]; return r && r; };
function num(v) { const s = String(v); return /[.e]/.test(s) ? s.replace(/e\+?/, 'e') : s + '.0'; }
function E(F, sc, n) {
  switch (n.type) {
    case 'Literal': return n.regex ? Q(n.regex.pattern) : typeof n.value === 'number' ? num(n.value) : typeof n.value === 'string' ? Q(n.value) : String(n.value);
    case 'TemplateLiteral': return '(' + cut(n.quasis.flatMap((q, i) => [q.value.cooked && Q(q.value.cooked), n.expressions[i] && `G.s(${E(F, sc, n.expressions[i])})`])).join(' + ') + ')';
    case 'Identifier': { if (n.name === 'undefined') return 'null'; if (n.name === 'Infinity') return 'INF'; const r = lookup(F, sc, n.name); if (!r) err(F, n, 'unknown name ' + n.name); return ref(F, r); }
    case 'ThisExpression': { const s = single(F, sc, n); return s || 'self'; }
    case 'ArrayExpression': { if (!n.elements.some(e => e.type === 'SpreadElement')) return `[${n.elements.map(e => E(F, sc, e)).join(', ')}]`;
      const parts = []; let cur = []; for (const e of n.elements) if (e.type === 'SpreadElement') { if (cur.length) parts.push(`[${cur.join(', ')}]`); cur = []; parts.push(E(F, sc, e.argument)); } else cur.push(E(F, sc, e)); if (cur.length) parts.push(`[${cur.join(', ')}]`);
      return parts.length === 1 ? `G.slice(${parts[0]})` : `(${parts.join(' + ')})`; }
    case 'ObjectExpression': { const parts = []; let cur = []; const flush = () => { if (cur.length) parts.push(`{${cur.join(', ')}}`); cur = []; };
      for (const p of n.properties) { if (p.type === 'SpreadElement') { flush(); parts.push(E(F, sc, p.argument)); continue; } const k = p.computed ? `G.s(${E(F, sc, p.key)})` : Q(String(p.key.name ?? p.key.value)); cur.push(`${k}: ${E(F, sc, p.value)}`); }
      flush(); return parts.length === 0 ? '{}' : parts.length === 1 && n.properties[0].type !== 'SpreadElement' ? parts[0] : `G.merged([${parts.join(', ')}])`; }
    case 'FunctionExpression': case 'ArrowFunctionExpression': return lambda(F, sc, n);
    case 'UnaryExpression': if (n.operator === '!') return `(not ${T(F, sc, n.argument)})`; if (n.operator === '-') return n.argument.type === 'Literal' ? '-' + E(F, sc, n.argument) : `(-${E(F, sc, n.argument)})`; if (n.operator === '+') return `G.num(${E(F, sc, n.argument)})`; err(F, n, 'unary');
    case 'BinaryExpression': return binary(F, sc, n);
    case 'LogicalExpression': { if (isBool(n)) return `(${E(F, sc, n.left)} ${n.operator === '&&' ? 'and' : 'or'} ${E(F, sc, n.right)})`;
      const a = E(F, sc, n.left), b = E(F, sc, n.right); return n.operator === '&&' ? `(${b} if ${T(F, sc, n.left)} else ${a})` : n.operator === '||' ? `(${a} if ${T(F, sc, n.left)} else ${b})` : `(${a} if ${a} != null else ${b})`; }
    case 'ConditionalExpression': return `(${E(F, sc, n.consequent)} if ${T(F, sc, n.test)} else ${E(F, sc, n.alternate)})`;
    case 'MemberExpression': return member(F, sc, n);
    case 'ChainExpression': err(F, n, 'optional chain');
    case 'CallExpression': return call(F, sc, n);
    case 'NewExpression': { const c = n.callee.name; if (c === 'Set') return `G.slice(${n.arguments.length ? E(F, sc, n.arguments[0]) : '[]'})`; if (!classes[c]) err(F, n, 'new'); return `${c}.new(${n.arguments.map(a => E(F, sc, a)).join(', ')})`; }
    case 'AssignmentExpression': case 'UpdateExpression': { if (n.type === 'UpdateExpression' && !n.prefix) err(F, n, 'x++ as a value'); stmtExpr(F, sc, n); return E(F, sc, n.type === 'UpdateExpression' ? n.argument : n.left); }
  } err(F, n, 'expression ' + n.type);
}
function binary(F, sc, n) {
  const o = n.operator;
  if (n.left.type === 'UnaryExpression' && n.left.operator === 'typeof') return `(G.type(${E(F, sc, n.left.argument)}) ${o === '===' ? '==' : '!='} ${E(F, sc, n.right)})`;
  if (o === 'instanceof') return `(${E(F, sc, n.left)} is ${n.right.name})`;
  const a = E(F, sc, n.left), b = E(F, sc, n.right);
  if (o === '+' && (isStr(n.left) || isStr(n.right))) return `(${isStr(n.left) ? a : `G.s(${a})`} + ${isStr(n.right) ? b : `G.s(${b})`})`;
  if (o === '===' || o === '!==') { const easy = x => ['null', 'true', 'false'].includes(x), lit = m => m.type === 'Literal' && typeof m.value === 'number'; const e = easy(a) || easy(b) || lit(n.left) || lit(n.right) || isStr(n.left) || isStr(n.right) ? `(${a} == ${b})` : `G.eq(${a}, ${b})`; return o === '===' ? e : e[0] === '(' ? `(${a} != ${b})` : `(not ${e})`; }
  if (o === '/') return `(${a} / ${n.right.type === 'Literal' ? b : `float(${b})`})`;
  if (o === '%') return `fmod(${a}, ${b})`;
  if (['>>', '&', '|', '<<'].includes(o)) return `(int(${a}) ${o} int(${b}))`;
  return `(${a} ${o} ${b})`;
}
function member(F, sc, n) {
  if (n.object.type === 'Identifier' && !sc.find(n.object.name)) { const o = n.object.name, p = n.property.name; if (o === 'Math' && p === 'PI') return 'PI'; }
  if (n.computed) { const S = single(F, sc, n.object); if (S) err(F, n, 'computed member of ' + S); return `G.i(${E(F, sc, n.object)}, ${E(F, sc, n.property)})`; }
  const p = n.property.name, S = single(F, sc, n.object);
  if (S) { const r = members[S][p]; if (!r) err(F, n, `unknown member ${S}.${p}`); return ref(F, r) + (r.k === 'get' ? '()' : ''); }
  if (n.object.type === 'Identifier' && !sc.find(n.object.name) && classes[n.object.name]) return `${n.object.name}.${p}`;
  if (n.object.type === 'ThisExpression') return 'self.' + p;
  const o = E(F, sc, n.object); if (p === 'length') return `G.n(${o})`; if (CTXP.has(p)) return `${o}.${p}`; if (p === 'size' && n.object.type === 'Identifier' && ['fingers', 'used'].includes(n.object.name)) return `G.n(${o})`;
  return `${o}.get(${Q(p)})`;
}
/* a function given to map/filter/...: must take exactly k arguments */
function cb(F, sc, n, k) {
  if (isFn(n)) return lambda(F, sc, n, k);
  const ps = Array.from({ length: k }, (_, i) => '_p' + i).join(', ');
  if (n.type === 'Identifier' && n.name === 'Boolean') return `func(${ps}): return G.t(_p0)`;
  const f = E(F, sc, n), r = n.type === 'Identifier' ? lookup(F, sc, n.name) : null;
  if (r && r.k === 'fn' || n.type === 'MemberExpression' && single(F, sc, n.object)) return `func(${ps}): return ${f}(_p0)`;
  return n.type === 'MemberExpression' && classes[n.object.name] ? `func(${ps}): return ${f}(_p0)` : f;
}
function call(F, sc, n) {
  const c = n.callee, A = n.arguments, sp = A.some(a => a.type === 'SpreadElement'), args = () => A.map(a => E(F, sc, a));
  const list = () => E(F, sc, { type: 'ArrayExpression', elements: A, loc: n.loc });
  if (isFn(c)) { const f = lambda(F, sc, c), t = temp(F); F.put(`var ${t} = ${f}`); return `${t}.call(${args().join(', ')})`; }
  if (c.type === 'Identifier') { const r = lookup(F, sc, c.name);
    if (c.name === 'parseInt') return `G.hex(${E(F, sc, A[0])})`; if (c.name === 'String') return `G.s(${E(F, sc, A[0])})`; if (c.name === 'setTimeout') return `G.later(${E(F, sc, A[0])}, ${E(F, sc, A[1])})`; if (!r) err(F, n, 'unknown function');
    if (r.k === 'fn') return sp ? `${ref(F, r)}.callv(${list()})` : `${ref(F, r)}(${args().join(', ')})`;
    return r.exact ? `${ref(F, r)}.call(${args().join(', ')})` : `G.c(${ref(F, r)}, ${list()})`; }
  if (c.type !== 'MemberExpression') err(F, n, 'call');
  const p = c.property.name, O = c.object, gname = O.type === 'Identifier' && !sc.find(O.name) ? O.name : null;
  if (c.computed) return `G.c(${E(F, sc, c)}, ${list()})`;
  if (gname === 'Math') { const a = args();
    switch (p) { case 'round': return `floor(${a[0]} + 0.5)`; case 'random': return 'randf()'; case 'hypot': return `sqrt(${A.map(x => { const e = E(F, sc, x); return `${e} * ${e}`; }).join(' + ')})`;
      case 'min': case 'max': if (sp) return `G.${p}_of(${list()})`; return a.length === 1 ? a[0] : `${p}(${a.join(', ')})`; default: return `${p}(${a.join(', ')})`; } }
  if (gname === 'performance') return 'G.now()';
  if (gname === 'Object') { if (p === 'assign' && A[0].type !== 'ThisExpression') { const S = single(F, sc, A[0]); if (S) err(F, n, 'assign to singleton'); } return `G.o_${p}(${args().join(', ')})`; }
  if (gname === 'Array') { const n0 = A[0].type === 'ObjectExpression' ? E(F, sc, A[0].properties[0].value) : null; if (!n0) err(F, n, 'Array.from'); return `G.gen(${n0}, ${cb(F, sc, A[1], 2)})`; }
  if (O.type === 'CallExpression' && O.callee.name === 'Array' && p === 'fill') return `G.filled(${E(F, sc, O.arguments[0])}, ${args()[0]})`;
  if (O.type === 'Literal' && O.regex && p === 'test') return `G.re(${Q((O.regex.flags.includes('i') ? '(?i)' : '') + O.regex.pattern)}, ${args()[0]})`;
  const S = single(F, sc, O);
  if (p === 'call' && O.type === 'Identifier') { const r = lookup(F, sc, O.name); if (r && r.k === 'fn') return `${ref(F, r)}(${A.slice(A[0].type === 'ThisExpression' ? 1 : 0).map(a => E(F, sc, a)).join(', ')})`; }
  if (S) { const r = members[S][p]; if (!r) err(F, n, `unknown method ${S}.${p}`); if (r.k === 'fn') return sp ? `${ref(F, r)}.callv(${list()})` : `${ref(F, r)}(${args().join(', ')})`; return `G.c(${ref(F, r)}, ${list()})`; }
  if (gname && classes[gname]) return `${gname}.${p}(${args().join(', ')})`;
  if (O.type === 'ThisExpression') return sp ? `self.${mn(p)}.callv(${list()})` : `self.${mn(p)}(${args().join(', ')})`;
  const o = E(F, sc, O), oName = O.type === 'Identifier' ? O.name : '';
  if (CTX.has(p) && ctxish.has(oName)) return sp ? `${o}.${p}.callv(${list()})` : `${o}.${p}(${args().join(', ')})`;
  const cls = methodNames.has(p);
  if (p in HELP && !cls && !(p === 'at' && !A.length)) { const k = HELP[p]; if (p === 'push') return `${o}.append(${args()[0]})`; return `G.${p}(${[o, ...A.map((a, i) => k && i === 0 ? cb(F, sc, a, k) : E(F, sc, a))].join(', ')})`; }
  if (cls && !propFns.has(p)) return `${o}.${mn(p)}(${args().join(', ')})`;
  if (cls) return `G.m(${o}, ${Q(mn(p))}, ${list()})`;
  return `G.c(${o}.get(${Q(p)}), ${list()})`;
}
/* ---------- functions ---------- */
function params(F, sc, ps, k, bodyNode) {     // -> [names], lines to run first
  const out = [], first = [];
  ps.forEach(p => { let d = null, t = p; if (t.type === 'AssignmentPattern') { d = t.right; t = t.left; }
    if (t.type === 'Identifier') { const box = needsBox(bodyNode, t.name, null), q = local(F, sc, t.name, false); out.push(q); if (t.name === 'app') { sc.m.set('app', { k: 'loc', S: 'App' }); return; }
      if (d) first.push(() => F.put(`if ${q} == null: ${q} = ${E(F, sc, d)}`)); if (box) { first.push(() => { const b = '_b_' + q; F.put(`var ${b} = [${q}]`); }); sc.m.set(t.name, { k: 'loc', gd: `_b_${q}[0]`, raw: q }); } }
    else { const q = temp(F); out.push(q); first.push(() => destruct(F, sc, t, q, bodyNode)); } });
  while (out.length < (k || 0)) out.push('_p' + (F.tmp.n = F.tmp.n + 1)); return [out, first];
}
function lambda(F, sc, n, k) {
  const L = new Fn(F.mod, F, F.cls); L.ind = F.ind + 1; const s2 = new Scope(sc, L);
  const [ps, first] = params(L, s2, n.params, k, n.body); first.forEach(f => f()); body(L, s2, n);
  const t = temp(F); F.put(`var ${t} = func(${ps.map(p => k ? p : p + ' = null').join(', ')}):`); F.lines.push(...(L.lines.length ? L.lines : ['\t'.repeat(L.ind) + 'pass'])); return t;
}
function body(F, sc, n) {
  if (n.body.type === 'BlockStatement') { block(F, sc, n.body.body, n.body); return; }
  if (['AssignmentExpression', 'UpdateExpression'].includes(n.body.type) || n.body.type === 'LogicalExpression' && /Assign|Update/.test(n.body.right.type)) { stmtExpr(F, sc, n.body); return; }
  if (n.body.type === 'CallExpression' && isVoid(F, sc, n.body)) { F.put(E(F, sc, n.body)); return; }
  F.put(`return ${E(F, sc, n.body)}`);
}
const VOID = new Set([...CTX, 'push'].filter(x => !['measureText', 'createLinearGradient', 'createRadialGradient'].includes(x)));
const isVoid = (F, sc, n) => n.callee.type === 'MemberExpression' && !n.callee.computed && (VOID.has(n.callee.property.name) && ctxish.has(n.callee.object.name) || n.callee.property.name === 'forEach');
/* ---------- statements ---------- */
function block(F, sc, list, node) {
  // functions and constants used by functions that come before them
  for (const s of list) if (s.type === 'FunctionDeclaration') err(F, s, 'nested function declaration');
  const n0 = F.lines.length; for (const s of list) S_(F, sc, s, node); if (F.lines.length === n0) F.put('pass');
}
const sub = (F, sc, s) => { F.ind++; const q = new Scope(sc, F), n0 = F.lines.length; if (s.type === 'BlockStatement') block(F, q, s.body, s); else S_(F, q, s, s); if (F.lines.length === n0) F.put('pass'); F.ind--; };
function destruct(F, sc, p, src, scopeNode, isDecl = true) {
  const one = (t, v) => { if (!t) return; let d = null; if (t.type === 'AssignmentPattern') { d = t.right; t = t.left; }
    if (t.type === 'Identifier') { if (!isDecl) { setTo(F, sc, t, '=', v); return; } const box = needsBox(scopeNode, t.name, p), q = local(F, sc, t.name, box); if (d) { const x = temp(F); F.put(`var ${x} = ${v}`); v = `(${x} if ${x} != null else ${E(F, sc, d)})`; } F.put(`var ${q} = ${box ? `[${v}]` : v}`); }
    else if (t.type === 'MemberExpression') setTo(F, sc, t, '=', v);
    else { const x = temp(F); F.put(`var ${x} = ${v}`); destruct(F, sc, t, x, scopeNode, isDecl); } };
  if (p.type === 'ArrayPattern') p.elements.forEach((e, i) => { if (e && e.type === 'RestElement') one(e.argument, `G.slice(${src}, ${i})`); else one(e, `G.at(${src}, ${i})`); });
  else p.properties.forEach(q => one(q.value, `${src}.get(${Q(q.key.name)})`));
}
function decl(F, sc, d, scopeNode, isLoop) {
  if (d.id.type !== 'Identifier') { if (d.id.type === 'ArrayPattern' && d.init.type === 'ArrayExpression' && !d.init.elements.some(e => e.type === 'SpreadElement')) { const vs = d.init.elements.map(e => E(F, sc, e)); d.id.elements.forEach((e, i) => destruct(F, sc, { type: 'ArrayPattern', elements: [e], end: d.end }, `[${vs[i]}]`, scopeNode)); return; }
    let v = E(F, sc, d.init); if (d.init.type !== 'Identifier') { const x = temp(F); F.put(`var ${x} = ${v}`); v = x; } destruct(F, sc, d.id, v, scopeNode); return; }
  if (d.init && d.init.type === 'ThisExpression') { const S = single(F, sc, d.init); if (S) { sc.m.set(d.id.name, { k: 'loc', S }); return; } }
  const box = needsBox(scopeNode, d.id.name, d, isLoop);
  if (box) { const v = isFn(d.init) || !d.init ? null : E(F, sc, d.init), q = local(F, sc, d.id.name, true); F.put(`var ${q} = [${v || 'null'}]`); if (isFn(d.init)) F.put(`${q}[0] = ${lambda(F, sc, d.init)}`); return; }
  const v = d.init ? E(F, sc, d.init) : 'null'; const q = local(F, sc, d.id.name, false); F.put(`var ${q} = ${v}`);
  if (isFn(d.init) && !d.init.params.some(x => x.type === 'RestElement')) sc.m.get(d.id.name).exact = d.init.params.length >= maxCall(scopeNode, d.id.name);
}
const maxCall = (node, name) => { let k = 0; walk.full(node, n => { if (n.type === 'CallExpression' && n.callee.name === name) k = Math.max(k, n.arguments.length); }); return k; };
function setTo(F, sc, t, op, v) {
  if (t.type === 'Identifier') { const r = lookup(F, sc, t.name); if (!r) err(F, t, 'assign to unknown'); F.put(`${ref(F, r)} ${op} ${v}`); return; }
  if (t.type !== 'MemberExpression') err(F, t, 'assign target');
  if (t.computed) { const o = E(F, sc, t.object), k = E(F, sc, t.property); F.put(op === '=' ? `G.si(${o}, ${k}, ${v})` : `G.si(${o}, ${k}, G.i(${o}, ${k}) ${op[0]} ${v})`); return; }
  const S = single(F, sc, t.object), p = t.property.name;
  if (S) { const r = members[S][p]; if (!r) err(F, t, `set unknown ${S}.${p}`); F.put(`${ref(F, r)} ${op} ${v}`); return; }
  F.put(`${t.object.type === 'ThisExpression' ? 'self' : E(F, sc, t.object)}.${p} ${op} ${v}`);
}
function stmtExpr(F, sc, n) {
  switch (n.type) {
    case 'AssignmentExpression': {
      if (n.left.type === 'ArrayPattern') { const x = temp(F); F.put(`var ${x} = ${E(F, sc, n.right)}`); destruct(F, sc, n.left, x, null, false); return; }
      let v; if (n.right.type === 'AssignmentExpression') { stmtExpr(F, sc, n.right); v = E(F, sc, n.right.left); if (n.right.left.type === 'MemberExpression' && CTXP.has(n.right.left.property.name) === false && 0) v = v; } else v = E(F, sc, n.right);
      if (n.operator === '+=' && isStr(n.right)) v = v; setTo(F, sc, n.left, n.operator, v); return; }
    case 'UpdateExpression': setTo(F, sc, n.argument, n.operator[0] + '=', '1.0'); return;
    case 'LogicalExpression': F.put(`if ${n.operator === '&&' ? T(F, sc, n.left) : 'not ' + T(F, sc, n.left)}:`); F.ind++; stmtExpr(F, sc, n.right); F.ind--; return;
    case 'ConditionalExpression': F.put(`if ${T(F, sc, n.test)}:`); F.ind++; stmtExpr(F, sc, n.consequent); F.ind--; F.put('else:'); F.ind++; stmtExpr(F, sc, n.alternate); F.ind--; return;
    case 'SequenceExpression': n.expressions.forEach(e => stmtExpr(F, sc, e)); return;
    case 'CallExpression': { const m = n.callee.property; if (n.callee.type === 'MemberExpression' && m.name === 'push' && n.arguments.length > 1) { const o = E(F, sc, n.callee.object); n.arguments.forEach(a => F.put(`${o}.append(${E(F, sc, a)})`)); return; } F.put(E(F, sc, n)); return; }
    default: err(F, n, 'statement ' + n.type);
  }
}
const hasSet = n => { let q = false; walk.simple(n, { AssignmentExpression() { q = true; }, UpdateExpression() { q = true; } }); return q; };
const directSet = n => n.type === 'AssignmentExpression' || n.type === 'BinaryExpression' && (directSet(n.left) || directSet(n.right)) || n.type === 'UpdateExpression' || n.type === 'LogicalExpression' && (directSet(n.left) || directSet(n.right));
const chain = n => n.type === 'LogicalExpression' && n.operator === '&&' ? [...chain(n.left), ...chain(n.right)] : [n];
const PURE = n => { let ok = true; walk.full(n, x => { if (x.type === 'CallExpression' || x.type === 'AssignmentExpression') ok = false; }); return ok; };
function S_(F, sc, n, node) {
  switch (n.type) {
    case 'EmptyStatement': return;
    case 'ExpressionStatement': stmtExpr(F, sc, n.expression); return;
    case 'VariableDeclaration': n.declarations.forEach(d => decl(F, sc, d, node)); return;
    case 'ReturnStatement': if (!n.argument) { F.put('return'); return; } F.put(`return ${E(F, sc, n.argument)}`); return;
    case 'BlockStatement': n.body.forEach(s => S_(F, sc, s, n)); return;
    case 'IfStatement': {
      const c = chain(n.test); if (c.length > 1 && c.some(directSet)) { if (n.alternate) err(F, n, 'assignment inside if/else'); const ind = F.ind; for (const t of c) { F.put(`if ${T(F, sc, t)}:`); F.ind++; } F.ind--; sub(F, sc, n.consequent); F.ind = ind; return; }
      F.put(`if ${T(F, sc, n.test)}:`); sub(F, sc, n.consequent); if (n.alternate) { F.put('else:'); sub(F, sc, n.alternate); } return; }
    case 'WhileStatement': F.put(`while ${T(F, sc, n.test)}:`); sub(F, sc, n.body); return;
    case 'ForOfStatement': { const it = E(F, sc, n.right), d = n.left.declarations[0].id, s2 = new Scope(sc, F); if (d.type === 'Identifier') { const box = needsBox(n.body, d.name, null) && hasAssign(n.body, d.name); if (box) err(F, n, 'boxed loop'); const q = local(F, s2, d.name); F.put(`for ${q} in ${it}:`); sub(F, s2, n.body); return; }
      const x = temp(F); F.put(`for ${x} in ${it}:`); F.ind++; destruct(F, s2, d, x, n.body); F.ind--; sub(F, s2, n.body); return; }
    case 'ForStatement': { const s2 = new Scope(sc, F), ds = n.init.declarations, i = ds[0].id.name;
      const simple = ds.length === 1 && ds[0].init.type === 'Literal' && Number.isInteger(ds[0].init.value) && n.test.type === 'BinaryExpression' && n.test.operator === '<' && n.test.left.name === i && n.update.type === 'UpdateExpression' && n.update.operator === '++' && PURE(n.test.right) && !hasAssign(n.body, i);
      if (simple) { const b = E(F, s2, n.test.right), q = local(F, s2, i); F.put(`for ${q} in range(${ds[0].init.value}, G.up(${b})):`); sub(F, s2, n.body); return; }
      ds.forEach(d => decl(F, s2, d, n, true)); F.put(`while ${T(F, s2, n.test)}:`); s2.next = n.update; sub(F, s2, n.body); F.ind++; F.put('# next'); stmtExpr(F, s2, n.update); F.ind--; return; }
    case 'ContinueStatement': { for (let s = sc; s && s.fn === F; s = s.up) if (s.next) { stmtExpr(F, s, s.next); break; } F.put('continue'); return; }
    case 'SwitchStatement': { const v = temp(F); F.put(`var ${v} = ${E(F, sc, n.discriminant)}`); let keys = [], first = true, def = null;
      for (const c of n.cases) { if (c.test) keys.push(E(F, sc, c.test)); if (!c.consequent.length) continue; let b = c.consequent; if (b.length === 1 && b[0].type === 'BlockStatement') b = b[0].body; const last = b[b.length - 1]; const ends = last && (last.type === 'BreakStatement' || last.type === 'ReturnStatement'); if (!ends && c !== n.cases[n.cases.length - 1]) err(F, c, 'fall-through');
        F.put(c.test ? `${first ? 'if' : 'elif'} ${keys.map(k => `${v} == ${k}`).join(' or ')}:` : 'else:'); first = false; keys = []; sub(F, sc, { type: 'BlockStatement', body: noBreak(b), start: c.start, end: c.end, loc: c.loc }); } return; }
    case 'TryStatement': err(F, n, 'try'); case 'BreakStatement': { F.put('break'); return; }
  } err(F, n, 'statement ' + n.type);
}
/* `if (x) { ...; break; } rest` inside a case -> if / else */
function noBreak(b) { b = b.filter(x => x.type !== 'BreakStatement'); const i = b.findIndex(x => x.type === 'IfStatement' && !x.alternate && (x.consequent.type === 'BreakStatement' || x.consequent.type === 'BlockStatement' && x.consequent.body.at(-1)?.type === 'BreakStatement')); if (i < 0) return b;
  const f = b[i], wrap = (l, n) => ({ type: 'BlockStatement', body: l, start: n.start, end: n.end, loc: n.loc }), rest = noBreak(b.slice(i + 1)); return [...b.slice(0, i), { ...f, consequent: wrap(f.consequent.body ? f.consequent.body.slice(0, -1) : [], f), alternate: rest.length ? wrap(rest, f) : null }]; }
const hasAssign = (node, name) => { let q = false; walk.full(node, n => { if (n.type === 'AssignmentExpression' && patNames(n.left).includes(name) || n.type === 'UpdateExpression' && n.argument.name === name) q = true; }); return q; };
/* ---------- the files ---------- */
const jobs = [];                   // functions to write: {mod, name, node, self, scope, cls}
const versions = {};               // Art.food etc. can be replaced later by another file: the last one wins, older ones keep their number
const methodNames = new Set();
const addFn = (m, name, node, self) => { jobs.push({ mod: m, name, node, self }); return { k: 'fn', mod: m, name }; };
const setMember = (S, p, r) => { (members[S] = members[S] || {})[p] = r; };
function objMembers(m, S, obj) { for (const p of obj.properties) { const k = p.key.name ?? p.key.value;
    if (p.kind === 'get') { const q = uniq(m, k); addFn(m, q, p.value, S); setMember(S, k, { k: 'get', mod: m, name: q }); }
    else if (isFn(p.value)) { const q = uniq(m, k); setMember(S, k, addFn(m, q, p.value, S)); }
    else if (p.shorthand || p.value.type === 'Identifier' && m.vars.has(p.value.name)) setMember(S, k, m.vars.get(p.value.name));
    else { const q = uniq(m, k); m.statics.push(q); setMember(S, k, { k: 'var', mod: m, name: q }); m.setup.push({ set: q, node: p.value, self: S }); } } }
function classOf(m, n) { const C = classes[n.id.name] = { mod: m, name: n.id.name, items: [], getters: new Set(), names: new Set(), extra: [] }; for (const d of n.body.body) { const k = d.key.name; C.names.add(k); if (d.kind === 'get') C.getters.add(k); else if (k !== 'constructor' && !d.static) methodNames.add(k); C.items.push(d); } global.set(n.id.name, { k: 'class', S: n.id.name }); }
const singles = new Set('CONFIG Save Sfx Art FX Regulars Reviews Talk Boosts Styles Secrets Eggs Shift Awards Daily Missions Neon GUI Tips Tutorial UI App'.split(' '));
function moduleBody(m, list, self) {
  for (const n of list) {
    if (n.type === 'FunctionDeclaration') { if (m.f === 'main') continue; const r = addFn(m, uniq(m, n.id.name), n, null); m.vars.set(n.id.name, r); global.set(n.id.name, r); continue; }
    if (n.type === 'ClassDeclaration') { classOf(m, n); continue; }
    if (n.type === 'VariableDeclaration') for (const d of n.declarations) {
      const name = d.id.name;
      if (!name) { m.setup.push({ destr: d }); for (const q of patNames(d.id)) { const g = uniq(m, q); m.statics.push(g); m.vars.set(q, { k: 'var', mod: m, name: g }); } continue; }
      if (singles.has(name)) { members[name] = members[name] || {}; global.set(name, { k: 'mod', S: name });
        if (d.init.type === 'ObjectExpression') objMembers(m, name, d.init);
        else { const b = d.init.callee.body.body, ret = b[b.length - 1]; moduleBody(m, b.slice(0, -1)); objMembers(m, name, ret.argument); } continue; }
      let r; if (isFn(d.init)) r = addFn(m, uniq(m, name), d.init, null);
      else if (d.init && d.init.type === 'MemberExpression' && !d.init.computed && members[d.init.object.name] && members[d.init.object.name][d.init.property.name]?.k === 'fn') r = members[d.init.object.name][d.init.property.name];     // const oldFood = Art.food
      else { const g = uniq(m, name); m.statics.push(g); r = { k: 'var', mod: m, name: g }; m.setup.push({ set: g, node: d.init, self: null, vars: null }); }
      m.vars.set(name, r); if (list === m.ast.body) global.set(name, r); }
    else if (n.type === 'ExpressionStatement') { const e = n.expression;
      if (e.type === 'CallExpression' && isFn(e.callee) && !e.arguments.length) { const old = m.vars; m.vars = new Map(old); (m.zones = m.zones || []).push({ a: e.callee.start, b: e.callee.end, v: m.vars }); moduleBody(m, e.callee.body.body); m.vars = old; continue; }
      if (e.type === 'CallExpression' && e.callee.name === 'wrap' && classes[e.arguments[0].name]) { classes[e.arguments[0].name].extra.push(['drawPic', e.arguments[1], m]); continue; }
      if (e.type === 'AssignmentExpression' && e.left.type === 'MemberExpression' && !e.left.computed) { const o = e.left.object, p = e.left.property.name;
        if (o.type === 'MemberExpression' && o.property.name === 'prototype') { classes[o.object.name].extra.push([p, e.right, m]); classes[o.object.name].names.add(p); methodNames.add(p); continue; }
        if (members[o.name]) { if (isFn(e.right)) { setMember(o.name, p, addFn(m, uniq(m, members[o.name][p] || m.cls !== o.name ? `${o.name}_${p}` : p), e.right, o.name)); continue; }
          if (e.right.type === 'Identifier' && m.vars.get(e.right.name)?.k === 'fn') { setMember(o.name, p, m.vars.get(e.right.name)); continue; }
          if (!members[o.name][p]) { const M = mods.find(x => x.cls === o.name) || m, g = uniq(M, p); M.statics.push(g); setMember(o.name, p, { k: 'var', mod: M, name: g }); } } }
      m.setup.push({ stmt: n }); }
    else m.setup.push({ stmt: n });
  } }
for (const m of mods) m.statics = [];
members.Sfx = Object.fromEntries(['play', 'unlock', 'music', 'fry'].map(k => [k, { k: 'fn', mod: { cls: 'Sfx' }, name: k }])); members.Sfx.muted = { k: 'var', mod: { cls: 'Sfx' }, name: 'muted' }; members.Sfx.musicOff = { k: 'var', mod: { cls: 'Sfx' }, name: 'musicOff' }; for (const k of ['musicVol', 'soundVol']) members.Sfx[k] = { k: 'var', mod: { cls: 'Sfx' }, name: k }; global.set('Sfx', { k: 'mod', S: 'Sfx' });
for (const m of mods) moduleBody(m, m.f === 'main' ? m.ast.body.filter(n => n.type === 'VariableDeclaration' && n.declarations[0].id.name === 'App') : m.ast.body);
/* every member a singleton is ever given */
for (const m of mods) walk.fullAncestor(m.ast, (n, anc) => { if (n.type !== 'AssignmentExpression' && n.type !== 'UpdateExpression') return; const t = n.left || n.argument; const each = t => { if (t.type === 'ArrayPattern') return t.elements.forEach(each); if (t.type !== 'MemberExpression' || t.computed) return; let S = null;
    if (t.object.type === 'Identifier' && members[t.object.name]) S = t.object.name;
    else if (t.object.type === 'ThisExpression') { if (anc.some(a => a.type === 'ClassBody')) return; const d = anc.find(a => a.type === 'VariableDeclarator' && singles.has(a.id.name)); S = d && d.id.name; }
    if (S && !members[S][t.property.name]) { const M = mods.find(x => x.cls === S), g = uniq(M, t.property.name); M.statics.push(g); setMember(S, t.property.name, { k: 'var', mod: M, name: g }); } }; each(t); });
for (const [S, p] of EXTRA.members) if (!members[S][p]) { const M = mods.find(x => x.cls === S), g = uniq(M, p); M.statics.push(g); setMember(S, p, { k: 'var', mod: M, name: g }); }
for (const m of mods) walk.full(m.ast, n => { if (n.type === 'Property' && !n.computed && n.value.type === 'MemberExpression' && methodNames.has(n.key.name) && members[n.value.object.name] || n.type === 'Property' && n.value.type === 'MemberExpression' && n.value.object.type === 'ThisExpression' && methodNames.has(n.key.name)) propFns.add(n.key.name); });
/* which IIFE-level names a function can see: rebuild by walking again, by position */
function writeFn(m, name, node, self, sig) {
  const F = new Fn(m, null, null), sc = new Scope(null, F); sc.self = self; m.vars = m.scopeAt(node.start);
  const [ps, first] = params(F, sc, node.params, arity[name] && !name.includes('_') ? arity[name] : 0, node.body); first.forEach(f => f()); body(F, sc, node);
  return `static func ${name}(${ps.map(p => p + ' = null').join(', ')}):\n${F.lines.length ? F.lines.join('\n') : '\tpass'}\n`;
}
/* IIFE scopes by position */
{ // second pass over the setup markers gives each IIFE its own name map
  for (const m of mods) { m.scopeAt = pos => { const z = (m.zones || []).find(z => pos >= z.a && pos <= z.b); return z ? z.v : m.root; }; m.root = m.vars; } }
module.exports = { mods, jobs, classes, members, global, writeFn, Fn, Scope, params, body, E, S_, local, destruct, temp, arity, methodNames, NATIVE, EXTRA, OUT, needsBox, uniq, patNames };
if (require.main === module) require('./emit.js');
