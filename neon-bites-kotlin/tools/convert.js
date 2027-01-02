/* Turns the game code in ../neon-bites/js into Kotlin (shared/src/commonMain/kotlin/com/neonbites/game).
   It works out the type of every variable, field and function first (Double, String, Plate, ...), so the result is ordinary typed Kotlin.
   Drawing, sound, touch and saving are written by hand: see engine/ and androidApp/. */
const fs = require('fs'), path = require('path'), acorn = require('acorn'), walk = require('acorn-walk');
const SRC = path.join(__dirname, '../../neon-bites/js/'), OUT = path.join(__dirname, '../shared/src/commonMain/kotlin/com/neonbites/game/');
const { FILES, PATCH, NATIVE, NCLASS, SEEDS, MEMBERS, NEVERNULL } = require('./parts.js');
const singles = new Set('CONFIG Save Sfx Art FX Regulars Reviews Talk Boosts Styles Secrets Eggs Shift Awards Daily Missions Neon GUI Tips Tutorial UI App'.split(' '));
const KW = new Set('as break class continue do else false for fun if in interface is null object package return super this throw true try typealias typeof val var when while it'.split(' '));
const kn = n => KW.has(n) ? n + '_' : n, Q = s => JSON.stringify(s).replace(/\$/g, '\\$');
/* ================= types ================= */
let changed = false, iter = 0;
const allSt = [];
class St { constructor() { this.f = new Map(); this.star = new Cell(); this.all = new Cell(); this.dyn = false; this.lits = new Map(); this.p = this; allSt.push(this); } }
const sfind = s => { while (s.p !== s) s = s.p; return s; };
class FnS { constructor() { this.ps = []; this.ret = new Cell(); this.p = this; } }
class Cell { constructor() { this.k = new Set(); this.cls = new Set(); this.arr = this.ob = this.fn = null; } }
const eqs = [];
const eq = (a, b) => { if (a !== b) { eqs.push([a, b]); flow(a, b); flow(b, a); } };
const add = (c, k) => { if (!c.k.has(k) && !(k === 'N' && c.noN)) { if (c.trace === k) console.log(new Error().stack.split('\n').slice(2, 9).join('\n')); c.k.add(k); changed = true; } return c; };
const addC = (c, k) => { if (!c.cls.has(k)) { c.cls.add(k); changed = true; } return c; };
function unifySt(a, b) { a = sfind(a); b = sfind(b); if (a === b) return; changed = true; b.p = a;
  for (const [k, c] of b.f) if (a.f.has(k)) eq(a.f.get(k), c); else a.f.set(k, c);
  for (const [n, s] of b.lits) a.lits.set(n, s); a.dyn = a.dyn || b.dyn; eq(a.star, b.star); eq(a.all, b.all); }
function unifyFn(a, b) { a = sfind(a); b = sfind(b); if (a === b) return; changed = true; b.p = a; b.ps.forEach((c, i) => { if (a.ps[i]) eq(a.ps[i], c); else a.ps[i] = c; }); eq(a.ret, b.ret); }
function flow(a, b, noN) { if (a === b) return; for (const k of a.k) if (!(noN && k === 'N')) add(b, k); for (const k of a.cls) addC(b, k);
  if (a.arr) { if (!b.arr) { b.arr = a.arr; changed = true; } else unifySt(a.arr, b.arr); }
  if (a.ob) { if (!b.ob) { b.ob = a.ob; changed = true; } else unifySt(a.ob, b.ob); }
  if (a.fn) { if (!b.fn) { b.fn = a.fn; changed = true; } else unifyFn(a.fn, b.fn); } }
const sfield = (s, k) => { s = sfind(s); let c = s.f.get(k); if (!c) { c = new Cell(); s.f.set(k, c); changed = true; } return c; };
const missing = (s, k) => { s = sfind(s); if (!s.lits.size) return true; for (const l of s.lits.values()) if (!l.has(k)) return true; return false; };
const elems = s => { s = sfind(s); if (!s.dyn) { s.dyn = true; changed = true; } return s.all; };
function tick() { for (const s of allSt) if (s.p === s) { for (const c of s.f.values()) { flow(s.star, c); if (s.dyn) flow(c, s.all); } if (s.dyn) flow(s.star, s.all); } for (const [a, b] of eqs) { flow(a, b); flow(b, a); } }
const mk = (...k) => { const c = new Cell(); for (const x of k) if (/^[DSBN]$/.test(x)) c.k.add(x); else c.cls.add(x); return c; };
const cD = mk('D'), cS = mk('S'), cB = mk('B'), cN = mk('N'), cAny = mk('D', 'S', 'B', 'N');
const kinds = c => { const r = []; if (c.k.has('D')) r.push('Double'); if (c.k.has('S')) r.push('String'); if (c.k.has('B')) r.push('Boolean'); for (const x of c.cls) r.push(x); if (c.arr) r.push('Arr'); if (c.ob) r.push('Obj'); if (c.fn) r.push('fn'); return r; };
const isGame = c => c.cls.size > 1 && kinds(c).length === c.cls.size && [...c.cls].every(x => classes[x]);
let depth = 0;
const fnType = f => { f = sfind(f); if (depth > 3) return '() -> Unit'; depth++; const r = `(${f.ps.map(p => kt(p)).join(', ')}) -> ${kr(f.ret)}`; depth--; return r; };
function base(c) { const k = kinds(c); return k.length === 1 ? k[0] === 'fn' ? fnType(c.fn) : k[0] : isGame(c) ? 'Entity' : null; }
function kt(c) { const b = base(c); if (!b) return 'Any?'; return c.k.has('N') ? (b.includes('->') ? `(${b})?` : b + '?') : b; }
const kr = c => kinds(c).length || c.k.has('N') ? kt(c) : 'Unit';
const P1 = s => /^[\w.]+(\([\w., "]*\))?(\[[\w." ]*\])?$/.test(s) || /^\((?:[^()]|\((?:[^()]|\([^()]*\))*\))*\)$/.test(s) ? s : `(${s})`;
/* a value of type `from` where type `to` is needed */
function conv(code, ft, tt) {
  if (ft === tt || tt === 'Any?' || tt === 'Unit') return code; const nn = tt.replace(/\?$/, ''), fnn = ft.replace(/\?$/, '');
  if (tt === ft + '?' || ft !== 'Any?' && tt.endsWith('?') && tt === (ft.includes('->') && !ft.endsWith('?') ? `(${ft})?` : ft + '?')) return code;
  if (tt === 'Double') return `num(${code})`; if (tt === 'Boolean') return `(${code} == true)`;
  if (ft === tt + '?' || ft === `(${tt})?`) return P1(code) + '!!';
  if (tt === 'Entity' && classes[ft]) return code; if (tt === 'Entity?' && classes[fnn]) return code;
  if (code === 'null') return `(null as ${tt})`; return `(${code} as ${tt})`; }
const to = (code, from, tc) => conv(code, kt(from), kt(tc));
/* ================= reading the game ================= */
const mods = FILES.map(([f, cls]) => { let s = fs.readFileSync(SRC + f + '.js', 'utf8');
  for (const [a, b] of PATCH[f] || []) { if (a instanceof RegExp) { if (!a.test(s)) throw new Error(`patch for ${f} not found: ${a}`); s = s.replace(a, b); continue; } const n = s.split(a).length - 1; if (n !== 1) throw new Error(`patch for ${f} found ${n} times: ${a.slice(0, 90)}`); s = s.replace(a, () => b); }
  return { f, cls, s, ast: acorn.parse(s, { ecmaVersion: 2022, locations: true }), vars: new Map(), setup: [], statics: [], used: new Set('num str truthy same at prop len plus arr obj fixed matches random later now filled gen merged hex upTo typeOf putAny callAny fromEntries setup'.split(' ')) }; });
const global = new Map(), members = {}, classes = {}, jobs = [];
const uniq = (m, n) => { let q = kn(n), i = 2; while (m.used.has(q)) q = n + i++; m.used.add(q); return q; };
const isFn = n => n && (n.type === 'ArrowFunctionExpression' || n.type === 'FunctionExpression');
const patNames = p => !p ? [] : p.type === 'Identifier' ? [p.name] : p.type === 'ArrayPattern' ? p.elements.flatMap(patNames) : p.type === 'ObjectPattern' ? p.properties.flatMap(q => patNames(q.value)) : p.type === 'AssignmentPattern' ? patNames(p.left) : p.type === 'RestElement' ? patNames(p.argument) : [];
const addFn = (m, name, node, self) => { const j = { k: 'fn', mod: m, name, node, self, live: false }; jobs.push(j); return j; };
const mvar = (m, n) => { const r = { k: 'var', mod: m, name: uniq(m, n), c: new Cell() }; m.statics.push(r); return r; };
const setMember = (S, p, r) => { (members[S] = members[S] || {})[p] = r; };
function objMembers(m, S, obj) { for (const p of obj.properties) { const k = p.key.name ?? p.key.value;
    if (p.kind === 'get') { const j = addFn(m, uniq(m, k), p.value, S); j.get = true; setMember(S, k, j); }
    else if (isFn(p.value)) setMember(S, k, addFn(m, uniq(m, k), p.value, S));
    else if (p.shorthand || p.value.type === 'Identifier' && m.vars.has(p.value.name)) setMember(S, k, m.vars.get(p.value.name));
    else { const r = mvar(m, k); setMember(S, k, r); m.setup.push({ set: r, node: p.value, self: S }); } } }
function classOf(m, n) { const C = classes[n.id.name] = { mod: m, name: n.id.name, meth: {}, get: {}, stat: {}, fields: new Map(), ctor: null, inCtor: new Set() };
  for (const d of n.body.body) { const k = d.key.name, j = { k: 'm', cls: C, mod: m, name: kn(k), node: d.value, live: false }; if (d.kind === 'constructor') { C.ctor = j; j.live = true; } else if (d.static) { C.stat[k] = j; j.stat = true; } else if (d.kind === 'get') { C.get[k] = j; j.get = true; } else C.meth[k] = j; }
  const seen = new Set(), dig = node => walk.full(node, x => { if (x.type === 'MemberExpression' && x.object.type === 'ThisExpression' && !x.computed) { const p = x.property.name; if (C.meth[p] && !seen.has(p)) { seen.add(p); dig(C.meth[p].node); } } if (x.type === 'AssignmentExpression' && x.left.type === 'MemberExpression' && x.left.object.type === 'ThisExpression') C.inCtor.add(x.left.property.name); if (x.type === 'AssignmentExpression' && x.right.type === 'AssignmentExpression') 0; });
  dig(C.ctor.node); global.set(n.id.name, { k: 'class', C }); }
function moduleBody(m, list) {
  for (const n of list) {
    if (n.type === 'FunctionDeclaration') { if (m.f === 'main') continue; const r = addFn(m, uniq(m, n.id.name), n, null); m.vars.set(n.id.name, r); global.set(n.id.name, r); continue; }
    if (n.type === 'ClassDeclaration') { classOf(m, n); continue; }
    if (n.type === 'VariableDeclaration') for (const d of n.declarations) { const name = d.id.name;
      if (!name) { m.setup.push({ destr: d }); for (const q of patNames(d.id)) m.vars.set(q, mvar(m, q)); continue; }
      if (singles.has(name)) { members[name] = members[name] || {}; global.set(name, { k: 'mod', S: name });
        if (d.init.type === 'ObjectExpression') objMembers(m, name, d.init);
        else { const b = d.init.callee.body.body, ret = b[b.length - 1]; const old = m.vars; m.vars = new Map(old); (m.zones = m.zones || []).push({ a: d.init.callee.start, b: d.init.callee.end, v: m.vars }); moduleBody(m, b.slice(0, -1)); objMembers(m, name, ret.argument); m.vars = old; } continue; }
      let r; if (isFn(d.init)) r = addFn(m, uniq(m, name), d.init, null);
      else if (d.init && d.init.type === 'MemberExpression' && !d.init.computed && members[d.init.object.name] && members[d.init.object.name][d.init.property.name]?.k === 'fn') r = members[d.init.object.name][d.init.property.name];     // const oldFood = Art.food
      else { r = mvar(m, name); m.setup.push({ set: r, node: d.init, self: null }); }
      m.vars.set(name, r); if (list === m.ast.body) global.set(name, r); }
    else if (n.type === 'ExpressionStatement') { const e = n.expression;
      if (e.type === 'CallExpression' && isFn(e.callee) && !e.arguments.length) { const old = m.vars; m.vars = new Map(old); (m.zones = m.zones || []).push({ a: e.callee.start, b: e.callee.end, v: m.vars }); moduleBody(m, e.callee.body.body); m.vars = old; continue; }
      if (e.type === 'CallExpression' && e.callee.name === 'wrap' && classes[e.arguments[0].name]) { const C = classes[e.arguments[0].name]; C.meth.drawPic = { k: 'm', cls: C, mod: m, name: 'drawPic', node: e.arguments[1], live: false }; continue; }
      if (e.type === 'AssignmentExpression' && e.left.type === 'MemberExpression' && !e.left.computed) { const o = e.left.object, p = e.left.property.name;
        if (o.type === 'MemberExpression' && o.property.name === 'prototype') { const C = classes[o.object.name]; C.meth[p] = { k: 'm', cls: C, mod: m, name: p, node: e.right, live: false }; continue; }
        if (members[o.name]) { if (isFn(e.right)) { setMember(o.name, p, addFn(m, uniq(m, members[o.name][p] || m.cls !== o.name ? `${o.name}_${p}` : p), e.right, o.name)); continue; }
          if (e.right.type === 'Identifier' && m.vars.get(e.right.name)?.k === 'fn') { setMember(o.name, p, m.vars.get(e.right.name)); continue; }
          if (!members[o.name][p]) setMember(o.name, p, mvar(mods.find(x => x.cls === o.name) || m, p)); } }
      m.setup.push({ stmt: n }); }
    else m.setup.push({ stmt: n });
  } }
members.Sfx = {}; global.set('Sfx', { k: 'mod', S: 'Sfx' });
for (const m of mods) moduleBody(m, m.f === 'main' ? m.ast.body.filter(n => n.type === 'VariableDeclaration' && n.declarations[0].id.name === 'App') : m.ast.body);
for (const m of mods) { m.root = m.vars; m.scopeAt = pos => { let z = null; for (const q of m.zones || []) if (pos >= q.a && pos <= q.b && (!z || q.a >= z.a)) z = q; return z ? z.v : m.root; }; }
const tcell = t => { const c = new Cell(); for (const x of t.split('|')) if (x === '*') for (const k of 'DSBN') c.k.add(k); else if (/^[DSBN]$/.test(x)) c.k.add(x); else if (x === 'Obj') c.ob = new St(); else if (x === 'Arr') c.arr = new St(); else if (x) c.cls.add(x); return c; };
for (const [k, t] of Object.entries(MEMBERS)) { const [S, p] = k.split('.'); if (t.startsWith('(')) { const [a, r] = t.slice(1).split(')'); setMember(S, p, { k: 'fn', mod: { cls: S }, name: p, nat: true, live: true, f: Object.assign(mkF(a ? a.split(',').map(tcell) : [], tcell(r)), { fixed: true }) }); } else { if (members[S][p]) { flow(tcell(t), members[S][p].c); continue; } const M = mods.find(x => x.cls === S); const r = M ? mvar(M, p) : { k: 'var', mod: { cls: S }, name: p, c: new Cell() }; flow(tcell(t), r.c); setMember(S, p, r); } }
for (const m of mods) walk.fullAncestor(m.ast, (n, anc) => { if (n.type !== 'AssignmentExpression' && n.type !== 'UpdateExpression') return; const each = t => { if (t.type === 'ArrayPattern') return t.elements.forEach(each); if (t.type !== 'MemberExpression' || t.computed) return; let S = null;
    if (t.object.type === 'Identifier' && members[t.object.name]) S = t.object.name;
    else if (t.object.type === 'ThisExpression') { if (anc.some(a => a.type === 'ClassBody')) return; const d = anc.find(a => a.type === 'VariableDeclarator' && singles.has(a.id.name)); S = d && d.id.name; }
    if (S && !members[S][t.property.name]) { const r = mvar(mods.find(x => x.cls === S), t.property.name); r.c.k.add('N'); setMember(S, t.property.name, r); } }; each(n.left || n.argument); });
function mkF(ps, ret, fixed) { const f = new FnS(); f.ps = ps; f.ret = ret; return f; }
/* ================= functions being written ================= */
class Fn { constructor(mod, cls) { this.mod = mod; this.cls = cls; this.lines = []; this.ind = 2; this.n = 0; } put(l) { this.lines.push('    '.repeat(this.ind) + l); } }
class Scope { constructor(up) { this.up = up; this.m = new Map(); this.facts = new Map(); this.self = up ? up.self : undefined; this.ret = up ? up.ret : null; this.kill = new Set(); } find(n) { for (let s = this; s; s = s.up) if (s.m.has(n)) return s.m.get(n); return null; }
  fact(t) { for (let s = this; s; s = s.up) { if (s.facts.has(t)) return s.facts.get(t); if (s.kill.has(t)) return null; } return null; } }
let tmpN = 0; const temp = () => '_t' + (++tmpN);
const err = (F, n, msg) => { throw new Error(`${F.mod.f}:${n.loc.start.line}:${n.loc.start.column} ${msg}: ${F.mod.s.slice(n.start, n.start + 110)}`); };
const cellOf = n => n._c || (n._c = new Cell());
const lookup = (F, sc, name) => sc.find(name) || F.vars.get(name) || F.mod.root.get(name) || global.get(name);
const live = j => { if (!j.live) { j.live = true; changed = true; } return j; };
const fnOf = j => { if (j.f) return sfind(j.f); j.f = j.node._f || (j.node._f = new FnS()); j.f.own = j.node.params.length; j.node.params.forEach((p, i) => { if (!j.f.ps[i]) j.f.ps[i] = new Cell(); }); return sfind(j.f); };
function single(F, sc, n) { if (n.type === 'ThisExpression') return sc.self === undefined ? null : sc.self;
  if (n.type === 'Identifier') { const l = sc.find(n.name); if (l) return l.S || null; const g = lookup(F, sc, n.name); return g && g.k === 'mod' ? g.S : null; } return null; }
/* ================= narrowing: inside `if (x)` x is not null ================= */
const simple = n => n.type === 'Identifier' || n.type === 'ThisExpression' || n.type === 'MemberExpression' && !n.computed && simple(n.object);
const text = (F, n) => F.mod.s.slice(n.start, n.end);
function facts(F, n, yes, out = []) {
  if (n.type === 'UnaryExpression' && n.operator === '!') return facts(F, n.argument, !yes, out);
  if (n.type === 'LogicalExpression' && n.operator === (yes ? '&&' : '||')) { facts(F, n.left, yes, out); facts(F, n.right, yes, out); return out; }
  if (yes && simple(n)) out.push([text(F, n), 'yes']);
  if (n.type === 'BinaryExpression') { const pos = ['===', '=='].includes(n.operator) ? yes : ['!==', '!='].includes(n.operator) ? !yes : null, r = n.right;
    if (pos === null) { if (n.operator === 'instanceof' && yes && simple(n.left)) out.push([text(F, n.left), 'C:' + r.name]); return out; }
    if (n.left.type === 'UnaryExpression' && n.left.operator === 'typeof' && simple(n.left.argument)) out.push([text(F, n.left.argument), (pos ? 'is ' : 'no ') + r.value]);
    else if (simple(n.left) && (r.type === 'Literal' && r.value === null || r.type === 'Identifier' && r.name === 'undefined')) { if (!pos) out.push([text(F, n.left), 'yes']); }
    else if (pos && simple(n.left) && r.type === 'Literal') out.push([text(F, n.left), 'yes']); }
  return out; }
const scopeWith = (sc, fs_) => { const s = new Scope(sc); for (const [t, f] of fs_) s.facts.set(t, f); return s; };
function narrow(F, sc, n, code, c) { if (!simple(n)) return [code, c]; const f = sc.fact(text(F, n)); if (!f) return [code, c];
  const m = n._n = n._n || {}; const r = m[f] || (m[f] = new Cell());
  if (f === 'yes') flow(c, r, true); else if (f.startsWith('C:')) addC(r, f.slice(2));
  else { const [w, t] = f.split(' '), K = { string: 'S', number: 'D' }[t]; if (!K) return [code, c]; if (w === 'is') { if (c.k.has(K)) add(r, K); } else { const d = new Cell(); for (const k of c.k) if (k !== K) d.k.add(k); d.cls = c.cls; d.arr = c.arr; d.ob = c.ob; d.fn = c.fn; flow(d, r); } }
  return [to(code, c, r), r]; }
const forget = (F, sc, t) => { for (let s = sc; s; s = s.up) for (const k of s.facts.keys()) if (k === t || k.startsWith(t + '.')) s.facts.delete(k); };
/* ================= expressions: returns code, the type is in n._c ================= */
const num = v => { const s = String(v); return /[.e]/.test(s) ? s.replace('e+', 'e') : s + '.0'; };
const D = (F, sc, n) => { const c = E(F, sc, n); return conv(c, kt(n._t), 'Double'); };
const STR = (F, sc, n) => { const c = E(F, sc, n); return kt(n._t) === 'String' ? c : `str(${c})`; };
const EX = (F, sc, n, tc) => { const c = E(F, sc, n); if (n._void) return kt(tc) === 'Any?' || kt(tc).endsWith('?') ? `run { ${c}; null }` : c; return to(c, n._t, tc); };
const truth = (code, c) => { const t = kt(c); if (t === 'Boolean') return code; if (t === 'Boolean?') return `(${code} == true)`; if (/^(Double|String|Any)\??$/.test(t)) return `truthy(${code})`; return `(${code} != null)`; };
function T(F, sc, n) {
  if (n.type === 'LogicalExpression' && n.operator !== '??') { const a = T(F, sc, n.left); return `(${a} ${n.operator} ${T(F, scopeWith(sc, facts(F, n.left, n.operator === '&&')), n.right)})`; }
  if (n.type === 'UnaryExpression' && n.operator === '!') return '!' + P1(T(F, sc, n.argument)).replace(/^!/, '(!').replace(/^\(!(.*)$/, (m, a) => m.startsWith('(!') && !m.endsWith('))') && P1(m) !== m ? `(!${a})` : m);
  if (n.type === 'ConditionalExpression') return `(if (${T(F, sc, n.test)}) ${T(F, scopeWith(sc, facts(F, n.test, true)), n.consequent)} else ${T(F, scopeWith(sc, facts(F, n.test, false)), n.alternate)})`;
  const c = E(F, sc, n); return truth(c, n._t); }
function E(F, sc, n) { n._void = false; let code = E0(F, sc, n); n._t = cellOf(n); if (n._nar) { n._nar = false; }
  if (simple(n) && n.type !== 'ThisExpression' && !n._raw) { const [q, c] = narrow(F, sc, n, code, n._t); code = q; n._t = c; } return code; }
const fnCell = (n, j) => { const c = cellOf(n), f = fnOf(j); if (!c.fn) { c.fn = f; changed = true; } else unifyFn(f, c.fn); };
function wrapFn(j, ref) { live(j); const f = fnOf(j), ps = f.ps.map((p, i) => `_a${i}: ${kt(p)}`); return `{ ${ps.join(', ')}${ps.length ? ' -> ' : ''}${ref}(${f.ps.slice(0, f.own ?? 99).map((p, i) => `_a${i}`).join(', ')}) }`; }
const refOf = r => r.k === 'loc' ? r.name : `${r.mod.cls}.${r.name}`;
function read(F, sc, n, r) { const c = cellOf(n);
  if (r.k === 'loc') { flow(r.c, c); return r.name; }
  if (r.k === 'var') { flow(r.c, c); return refOf(r); }
  if (r.get) { live(r); flow(fnOf(r).ret, c); return refOf(r) + '()'; }
  if (r.k === 'fn') { fnCell(n, r); return wrapFn(r, refOf(r)); }
  err(F, n, 'value of ' + r.k); }
function E0(F, sc, n) { const c = cellOf(n);
  switch (n.type) {
    case 'Literal': if (n.value === null) { add(c, 'N'); return 'null'; } if (typeof n.value === 'number') { add(c, 'D'); return num(n.value); } if (typeof n.value === 'string') { add(c, 'S'); return Q(n.value); } if (n.regex) return Q((n.regex.flags.includes('i') ? '(?i)' : '') + n.regex.pattern); add(c, 'B'); return String(n.value);
    case 'TemplateLiteral': { add(c, 'S'); return '"' + n.quasis.map((q, i) => Q(q.value.cooked).slice(1, -1) + (n.expressions[i] ? '${' + STR(F, sc, n.expressions[i]) + '}' : '')).join('') + '"'; }
    case 'Identifier': { if (n.name === 'undefined') { add(c, 'N'); return 'null'; } if (n.name === 'Infinity') { add(c, 'D'); return 'Double.POSITIVE_INFINITY'; } const r = lookup(F, sc, n.name); if (!r) err(F, n, 'unknown name'); if (r.k === 'mod' || r.S) { add(c, 'N'); return 'null'; } return read(F, sc, n, r); }
    case 'ThisExpression': if (sc.self !== undefined) { add(c, 'N'); return 'null'; } addC(c, F.cls.name); return 'this';
    case 'ArrayExpression': return arr(F, sc, n, n.elements, c);
    case 'ObjectExpression': return objLit(F, sc, n, c);
    case 'FunctionExpression': case 'ArrowFunctionExpression': return lambda(F, sc, n);
    case 'UnaryExpression': if (n.operator === '!') { add(c, 'B'); return T(F, sc, n); } if (n.operator === '-') { add(c, 'D'); const a = D(F, sc, n.argument); return n.argument.type === 'Literal' ? '-' + a : `(-${P1(a)})`; } if (n.operator === '+') { add(c, 'D'); return `num(${E(F, sc, n.argument)})`; } err(F, n, 'unary');
    case 'BinaryExpression': return binary(F, sc, n, c);
    case 'LogicalExpression': return logical(F, sc, n, c);
    case 'ConditionalExpression': { const t = T(F, sc, n.test), s1 = scopeWith(sc, facts(F, n.test, true)), s2 = scopeWith(sc, facts(F, n.test, false)); E(F, s1, n.consequent); E(F, s2, n.alternate); const a = n.consequent, b = n.alternate;
      if (a._void && b._void) { n._void = true; return `(if (${t}) ${E(F, s1, a)} else ${E(F, s2, b)})`; }
      flow(a._t, c); flow(b._t, c); return `(if (${t}) ${EX(F, s1, a, c)} else ${EX(F, s2, b, c)})`; }
    case 'MemberExpression': return member(F, sc, n, c);
    case 'CallExpression': return call(F, sc, n, c);
    case 'NewExpression': { const k = n.callee.name; if (k === 'Set') { const a = n.arguments[0]; const q = E(F, sc, a); if (a._t.arr) newArr(n, elems(a._t.arr)); return `${to(q, a._t, mkArr)}.slice()`; }
      if (k === 'Map' || !classes[k]) err(F, n, 'new'); addC(c, k); return `${k}(${args(F, sc, fnOf(classes[k].ctor), n.arguments, null)})`; }
    case 'AssignmentExpression': case 'UpdateExpression': { if (n.type === 'UpdateExpression' && !n.prefix) err(F, n, 'x++ as a value'); const l = grab(F, () => stmtX(F, sc, n)), t = n.left || n.argument; const q = E(F, sc, t); flow(t._t, c); return `run { ${l}; ${to(q, t._t, c)} }`; }
  } err(F, n, 'expression ' + n.type); }
const mkArr = (() => { const c = new Cell(); c.arr = new St(); return c; })(), mkObj = (() => { const c = new Cell(); c.ob = new St(); return c; })();
function grab(F, f) { const old = F.lines, ind = F.ind; F.lines = []; F.ind = 0; f(); const r = F.lines; F.lines = old; F.ind = ind; return r.length > 1 ? '\n' + r.join('\n') + '\n' : (r[0] || ''); }
const stArr = (n, c) => { if (!c.arr) { c.arr = new St(); changed = true; } return sfind(c.arr); }, stObj = (n, c) => { if (!c.ob) { c.ob = new St(); changed = true; } return sfind(c.ob); };
const newArr = (n, el) => { const s = stArr(n, cellOf(n)); flow(el, s.star); return s; };
function arr(F, sc, n, list, c) { const s = stArr(n, c), parts = []; let cur = [], spread = list.some(e => e.type === 'SpreadElement'), small = !spread && list.length <= 9 && list.length > 0;
  if (small) { if (!s.lits.has(n)) { s.lits.set(n, new Set(list.map((_, i) => String(i)))); changed = true; } }
  else if (list.length && !s.lits.has(n)) { s.lits.set(n, new Set()); changed = true; }
  const flush = () => { if (cur.length) parts.push(`arr(${cur.join(', ')})`); cur = []; };
  list.forEach((e, i) => { if (e.type === 'SpreadElement') { flush(); const q = E(F, sc, e.argument); if (e.argument._t.arr) flow(elems(e.argument._t.arr), s.star); parts.push(to(q, e.argument._t, mkArr)); return; }
    const t = small ? sfield(s, String(i)) : s.star; E(F, sc, e); flow(e._t, t); cur.push(EX(F, sc, e, t)); }); flush();
  return !parts.length ? 'arr()' : !spread ? parts[0] : parts.length === 1 ? parts[0] + '.slice()' : parts[0] + parts.slice(1).map(p => `.concat(${p})`).join(''); }
const copyFields = (a, b, skip = new Set()) => { a = sfind(a); b = sfind(b); if (a === b) return; for (const [k, x] of [...a.f]) if (!skip.has(k)) flow(x, sfield(b, k)); flow(a.star, b.star); if (a.dyn) flow(a.all, b.star); };
function objLit(F, sc, n, c) { const s = stObj(n, c), own = new Set(), parts = []; let cur = []; const flush = () => { if (cur.length) parts.push(`obj(${cur.join(', ')})`); cur = []; };
  for (const p of n.properties) if (p.type !== 'SpreadElement' && !p.computed) own.add(String(p.key.name ?? p.key.value));
  const have = new Set(own);
  for (const p of n.properties) { if (p.type === 'SpreadElement') { flush(); const q = E(F, sc, p.argument), o = p.argument._t.ob; if (o) { copyFields(o, s, own); const r = sfind(o); if (r.lits.size) for (const k of r.f.keys()) if (!missing(r, k)) have.add(k); } parts.push(conv(q, kt(p.argument._t), kt(mkObj) + (p.argument._t.k.has('N') ? '?' : ''))); continue; }
    const t = p.computed ? s.star : sfield(s, String(p.key.name ?? p.key.value)), k = p.computed ? STR(F, sc, p.key) : Q(String(p.key.name ?? p.key.value)); E(F, sc, p.value); flow(p.value._t, t); cur.push(`${k} to ${EX(F, sc, p.value, t)}`); }
  flush(); const old = s.lits.get(n); if (!old) { s.lits.set(n, have); changed = true; } else if ([...old].some(k => !have.has(k)) || [...have].some(k => !old.has(k))) { if (iter < 25) { s.lits.set(n, have); changed = true; } }
  return !parts.length ? 'obj()' : parts.length === 1 && n.properties[0].type !== 'SpreadElement' ? parts[0] : `merged(${parts.join(', ')})`; }
const BOOLOPS = ['<', '>', '<=', '>='];
function binary(F, sc, n, c) { const o = n.operator, L = n.left, R = n.right;
  if (L.type === 'UnaryExpression' && L.operator === 'typeof') { add(c, 'B'); return `(typeOf(${E(F, sc, L.argument)}) ${o.slice(0, 2)} ${Q(R.value)})`; }
  if (o === 'instanceof') { add(c, 'B'); return `(${E(F, sc, L)} is ${R.name})`; }
  if (o === '===' || o === '!==') { add(c, 'B'); const a = E(F, sc, L), b = E(F, sc, R), ta = kt(L._t).replace(/\?$/, ''), tb = kt(R._t).replace(/\?$/, ''), k = o.slice(0, 2); if (a === 'null' || b === 'null' || ta === tb && ta !== 'Any') return `(${a} ${k} ${b})`; return `${k === '!=' ? '!' : ''}same(${a}, ${b})`; }
  if (BOOLOPS.includes(o)) { add(c, 'B'); return `(${D(F, sc, L)} ${o} ${D(F, sc, R)})`; }
  if (o === '+') { E(F, sc, L); E(F, sc, R); const s = x => x.k.has('S'), pure = x => kt(x).replace(/\?$/, '') === 'String';
    if (s(L._t) || s(R._t)) { add(c, 'S'); const mixed = x => s(x) && !pure(x); if ((mixed(L._t) || mixed(R._t)) && !pure(L._t) && !pure(R._t)) { add(c, 'D'); return `plus(${E(F, sc, L)}, ${E(F, sc, R)})`; } return `(${STR(F, sc, L)} + ${STR(F, sc, R)})`; } }
  add(c, 'D'); if (['>>', '&', '|', '<<'].includes(o)) return `(${D(F, sc, L)}.toInt() ${{ '>>': 'shr', '<<': 'shl', '&': 'and', '|': 'or' }[o]} ${D(F, sc, R)}.toInt()).toDouble()`;
  if (o === '**') return `${D(F, sc, L)}.pow(${D(F, sc, R)})`;
  return `(${D(F, sc, L)} ${o} ${D(F, sc, R)})`; }
function logical(F, sc, n, c) { const o = n.operator, a = E(F, sc, n.left), at = n.left._t, s2 = scopeWith(sc, o === '??' ? [] : facts(F, n.left, o === '&&')); let b = E(F, s2, n.right); const bt = n.right._t;
  if (n.right._void) { n._void = true; return `if (${o === '&&' ? '' : '!'}${P1(T(F, sc, n.left))}) { ${b} }`; }
  if (o === '&&') { const f = new Cell(); for (const k of at.k) f.k.add(k); flow(f, c); flow(bt, c); if (kt(c) === 'Boolean') return T(F, sc, n); const ks = [...at.k], no = ks.length === 1 && ks[0] === 'N' || !ks.length ? 'null' : ks.length === 1 ? { D: '0.0', S: '""', B: 'false' }[ks[0]] : to(a, at, c); return `(if (${T(F, sc, n.left)}) ${to(b, bt, c)} else ${no})`; }
  flow(at, c, true); flow(bt, c); if (o === '||' && kt(c) === 'Boolean' && kt(at).startsWith('Boolean') && kt(bt) === 'Boolean') return T(F, sc, n);
  const nn = new Cell(); flowQuiet(at, nn); if (o === '??' || !/^(Double|String|Any|Boolean)/.test(kt(at))) return at.k.has('N') || kt(at) === 'Any?' ? `(${kt(at) === 'Any?' ? `(${a} as ${kt(nn) === 'Any?' ? 'Any?' : kt(nn) + '?'})` : a} ?: ${to(b, bt, c)})` : to(a, at, c);
  if (/^[\w.]+$/.test(a)) return `(if (truthy(${a})) ${conv(a, kt(at), kt(c))} else ${to(b, bt, c)})`;
  const v = temp(); return `${P1(a)}.let { ${v} -> if (truthy(${v})) ${conv(v, kt(at), kt(c))} else ${to(b, bt, c)} }`; }
const flowQuiet = (a, b) => { const o = changed; flow(a, b, true); changed = o; };
/* reading o.p */
function fieldOf(F, n, oc, p, c, set) { // cells for a property on every kind of thing o can be
  const list = []; if (oc.ob) list.push(sfield(oc.ob, p)); const gc = [...oc.cls].filter(x => classes[x]);
  for (const k of gc) { const C = classes[k]; if (C.get[p]) { live(C.get[p]); list.push(fnOf(C.get[p]).ret); } else { let q = C.fields.get(p); if (!q) { if (gc.length > 1 && !set && !C.inCtor.has(p)) { if (c) add(c, 'N'); continue; } q = new Cell(); C.fields.set(p, q); if (!C.inCtor.has(p)) q.k.add('N'); changed = true; } list.push(q); } }
  if (gc.length > 1 || multi[p]) { if (multi[p]) for (const [k, C] of Object.entries(classes)) if ((C.fields.has(p) || C.get[p]) && !multi[p].on.has(k)) { multi[p].on.add(k); const q = C.fields.get(p) || (live(C.get[p]), fnOf(C.get[p]).ret); multi[p].qs.add(q); changed = true; } const e = multi[p] = multi[p] || { f: new Cell(), on: new Set(), qs: new Set() }; for (const k of gc) if (!e.on.has(k)) { e.on.add(k); changed = true; } if (set && !e.set) { e.set = true; changed = true; } for (const q of list) if (!e.qs.has(q)) { e.qs.add(q); changed = true; } for (const q of e.qs) { flow(q, e.f); if (e.set) flow(e.f, q); } if (gc.some(k => !classes[k].fields.has(p) && !classes[k].get[p])) add(e.f, 'N'); }
  return list; }
const multi = Object.create(null), multiM = Object.create(null);
const getr = { Double: 'd', String: 's', Boolean: 'b', Arr: 'a', Obj: 'o' };
const rd = (o, key, c) => { const t = kt(c); return t === 'Any?' ? `${o}[${key}]` : getr[t] ? `${o}.${getr[t]}(${key})` : `(${o}[${key}] as ${t})`; };
function member(F, sc, n, c) {
  if (n.object.type === 'Identifier' && !sc.find(n.object.name)) { const o = n.object.name, p = n.property.name; if (o === 'Math' && p === 'PI') { add(c, 'D'); return 'PI'; } }
  const S = single(F, sc, n.object);
  if (n.computed) { if (S) err(F, n, 'computed member of ' + S); const o = E(F, sc, n.object), oc = n.object._t, K = n.property, lit = K.type === 'Literal' ? String(K.value) : null, k = E(F, sc, K), kt_ = K._t;
    if (oc.arr) { if (lit) { const q = sfield(oc.arr, lit); flow(q, c); if (missing(oc.arr, lit)) add(c, 'N'); } else { flow(elems(oc.arr), c); add(c, 'N'); } }
    if (oc.ob) { if (lit) { flow(sfield(oc.ob, lit), c); if (missing(oc.ob, lit)) add(c, 'N'); } else { flow(elems(oc.ob), c); add(c, 'N'); } }
    if (oc.k.has('S')) { add(c, 'S'); add(c, 'N'); }
    const ks = kinds(oc); if (ks.length === 1 && ks[0] === 'Arr') return rd(to(o, oc, mkArr), lit !== null ? lit : conv(k, kt(kt_), 'Double'), c); if (ks.length === 1 && ks[0] === 'Obj') return rd(to(o, oc, mkObj), kt(kt_) === 'String' ? k : `str(${k})`, c);
    return conv(`at(${o}, ${k})`, 'Any?', kt(c)); }
  const p = n.property.name;
  if (S) { const r = members[S][p]; if (!r) err(F, n, `unknown member ${S}.${p}`); return read(F, sc, n, r); }
  if (n.object.type === 'Identifier' && !sc.find(n.object.name)) { const g = lookup(F, sc, n.object.name); if (g && g.k === 'class') { const j = g.C.stat[n.property.name]; fnCell(n, j); return wrapFn(j, `${n.object.name}.${j.name}`); } }
  const o = E(F, sc, n.object), oc = n.object._t, ks = kinds(oc);
  if (p === 'length' || p === 'size' && oc.arr) { if (oc.ob || oc.cls.size) err(F, n, 'length of object'); add(c, 'D'); return ks.length === 1 && !oc.k.has('N') ? `${o}.len` : `len(${o})`; }
  for (const k of oc.cls) if (NCLASS[k]) { const t = NCLASS[k][p]; if (!t) err(F, n, `no ${k}.${p}`); flow(tc(t), c); }
  if ([...oc.cls].some(k => NCLASS[k])) return `${o}.${p}`;
  for (const k of oc.cls) if (classes[k].meth[p] && !classes[k].fields.has(p)) { if (oc.cls.size > 1) err(F, n, 'method value'); fnCell(n, classes[k].meth[p]); return wrapFn(classes[k].meth[p], `${o}.${classes[k].meth[p].name}`); }
  for (const q of fieldOf(F, n, oc, p, c)) flow(q, c); if (oc.cls.size > 1 && multi[p]) flow(multi[p].f, c); if (oc.ob && missing(oc.ob, p)) add(c, 'N');
  if (oc.k.has('S') || oc.k.has('D') || oc.k.has('B')) add(c, 'N');
  if (!ks.length) return conv(`prop(${o}, ${Q(p)})`, 'Any?', kt(c));
  if (ks.length === 1 && ks[0] === 'Obj') return rd(to(o, oc, mkObj), Q(p), c);
  if (base(oc) && classes[base(oc)]) { const C = classes[base(oc)]; return `${oc.k.has('N') ? P1(o) + '!!' : o}.${C.get[p] ? C.get[p].name : kn(p)}`; }
  if (isGame(oc)) return conv(`${oc.k.has('N') ? P1(o) + '!!' : o}.${kn(p)}`, kt(multi[p].f), kt(c));
  return conv(`prop(${o}, ${Q(p)})`, 'Any?', kt(c)); }
const tcs = {}, tc = t => tcs[t] || (tcs[t] = tcell(t));
/* arguments for a call; missing ones are null, or left out when the function has a default */
function args(F, sc, f, A, j) { f = sfind(f);
  if (A.some(a => a.type === 'SpreadElement')) err(F, A[0], 'spread call');
  const out = []; const n = Math.max(f.ps.length, j ? 0 : A.length); for (let i = 0; i < n; i++) { const p = f.ps[i] || (f.ps[i] = new Cell()); if (i < A.length) { E(F, sc, A[i]); if (!f.fixed) flow(A[i]._t, p); out.push(EX(F, sc, A[i], p)); } else if (j && j.k === 'fn' && j.node && j.node.params[i] && j.node.params[i].type === 'AssignmentPattern') { if (kt(p).endsWith('?')) out.push('null'); } else { if (!f.fixed) add(p, 'N'); out.push('null'); } }
  while (j && j.k === 'fn' && out.length && out[out.length - 1] === 'null' && out.length > A.length && j.node && j.node.params[out.length - 1]?.type === 'AssignmentPattern') out.pop();
  return out.join(', '); }
function spreadCall(F, sc, f, A, ref) { f = sfind(f); const s = A[A.length - 1].argument, v = temp(), q = E(F, sc, s), st = s._t.arr, pre = A.slice(0, -1); const out = pre.map((a, i) => { E(F, sc, a); flow(a._t, f.ps[i]); return EX(F, sc, a, f.ps[i]); });
  for (let i = pre.length; i < f.ps.length; i++) { const k = String(i - pre.length), c = new Cell(); if (st) { flowInto(sfield(st, k), f.ps[i]); if (missing(st, k)) add(f.ps[i], 'N'); } out.push(rd(v, k, f.ps[i])); }
  return `${to(q, s._t, mkArr)}.let { ${v} -> ${ref}(${out.join(', ')}) }`; }
const flowInto = (a, b) => flow(a, b);
/* a small function handed to map, filter, ...: gets (item, index), typed by what is in the list */
function cb(F, sc, n, el, elC2, pred) { // el: cell of first arg, elC2: cell of the second
  let j = null; if (!isFn(n)) { if (n.type === 'Identifier' && n.name === 'Boolean') { n._ret = cB; return `{ _x, _ -> truthy(_x) }`; }
    const q = E(F, sc, n), f = n._t.fn; if (!f) { n._ret = new Cell(); return q; } const g = sfind(f); flow(el, g.ps[0] || (g.ps[0] = new Cell())); for (let i = 1; i < g.ps.length; i++) if (i === 1 && (g.own ?? 9) > 1) flow(elC2, g.ps[1]); else add(g.ps[i], 'N'); n._ret = g.ret; const nm = q.match(/^\{ .*-> ([\w.]+)\(.*\) \}$/);
    const tr = pred && kt(g.ret) !== 'Boolean'; return `{ _x, _y -> ${tr ? 'truthy(' : ''}${nm ? nm[1] : P1(q) + (n._t.k.has('N') ? '!!' : '')}(${g.ps.slice(0, nm ? g.own ?? 99 : 99).map((p, i) => i ? (i === 1 && (g.own ?? 9) > 1 ? conv('_y', 'Any?', kt(p)) : 'null') : conv('_x', 'Any?', kt(p))).join(', ')})${tr ? ')' : ''} }`; }
  const f = n._f || (n._f = new FnS()), L = new Fn(F.mod, F.cls), s2 = new Scope(sc); L.vars = F.vars; L.ind = F.ind + 1; s2.ret = f.ret; n._ret = f.ret; const names = ['_', '_'];
  n.params.slice(0, 2).forEach((p, i) => { f.ps[i] = f.ps[i] || new Cell(); const src = i ? elC2 : el; flow(src, f.ps[i]); const nm = p.type === 'Identifier' ? kn(p.name) : temp();
    if (p.type === 'Identifier' && p.name === '_') { names[i] = '_'; } else if (p.type === 'Identifier') { const assigned = hasAssign(n.body, p.name); names[i] = '_' + nm.replace(/^_+/, ''); L.put(`${assigned ? 'var' : 'val'} ${nm} = ${conv(names[i], 'Any?', kt(f.ps[i]))}`); s2.m.set(p.name, { k: 'loc', name: nm, c: f.ps[i] }); } else { names[i] = nm; destruct(L, s2, p, conv(nm, 'Any?', kt(f.ps[i])), f.ps[i]); } });
  return bodyOf(F, L, s2, n, names.join(', '), pred ? 2 : 1); }
function bodyOf(F, L, s2, n, head, helper) { // -> lambda text
  if (n.body.type === 'BlockStatement') { const hasRet = usesReturn(n.body); if (hasRet) L.at = '@f'; L.pred = helper === 2; block(L, s2, n.body.body, n.body); if (!hasRet) return finish(L, head, null);
    const v = L.pred || !!kinds(s2.ret).length || s2.ret.k.has('N'); if (v && !ends(n.body.body)) { if (!L.pred) add(s2.ret, 'N'); L.put(`return@f ${L.pred ? 'false' : 'null'}`); }
    return 'f@{' + finish(L, head, v ? null : 'Unit').slice(1); }
  const b = n.body; if (helper === 2) { const code = T(L, s2, b); if (!L.lines.length && !code.includes('\n')) return `{ ${head} -> ${code} }`; L.put(code); return finish(L, head, null); }
  E(L, s2, b); if (b._void || /^(Assignment|Update)Expression$/.test(b.type)) { stmtX(L, s2, b); return finish(L, head, null); }
  flow(b._t, s2.ret); const code = EX(L, s2, b, s2.ret); if (!L.lines.length && !code.includes('\n')) return `{ ${head}${head ? ' -> ' : ''}${code} }`; L.put(code); return finish(L, head, null); }
const finish = (L, head, end) => { if (end) L.put(end); if (L.lines.length === 1 && !L.lines[0].includes('\n')) return `{ ${head}${head ? ' -> ' : ''}${L.lines[0].trim()} }`; return `{ ${head}${head ? ' ->' : ''}\n${L.lines.join('\n')}\n${'    '.repeat(L.ind - 1)}}`; };
const usesReturn = b => { let q = false; const go = n => { if (!n || typeof n.type !== 'string' || isFn(n)) return; if (n.type === 'ReturnStatement') q = true; for (const k in n) { if (k[0] === '_' || k === 'loc') continue; const v = n[k]; if (Array.isArray(v)) v.forEach(go); else if (v && typeof v === 'object') go(v); } }; go(b); return q; };
const ends = l => { const s = l[l.length - 1]; if (!s) return false; if (s.type === 'ReturnStatement') return true; if (s.type === 'BlockStatement') return ends(s.body); if (s.type === 'IfStatement') return !!s.alternate && ends([s.consequent]) && ends([s.alternate]); return false; };
function lambda(F, sc, n) { const c = cellOf(n), f0 = n._f || (n._f = new FnS()); if (!c.fn) { c.fn = f0; changed = true; } const f = sfind(f0), L = new Fn(F.mod, F.cls), s2 = new Scope(sc); L.vars = F.vars; L.ind = F.ind + 1; s2.ret = f.ret;
  const heads = params(L, s2, n.params, f); while (heads.length < f.ps.length) heads.push(`_u${heads.length}: ${kt(f.ps[heads.length])}`); return bodyOf(F, L, s2, n, heads.join(', '), false); }
/* parameter list; first lines of the body fill in defaults */
function params(L, s2, ps, f, defaults) { const heads = []; const later = [];
  ps.forEach((p, i) => { const c = f.ps[i] || (f.ps[i] = new Cell()); let t = p, d = null; if (p.type === 'AssignmentPattern') { d = p.right; t = p.left; } if (p.type === 'RestElement') throw new Error(L.mod.f + ':' + p.loc.start.line + ' rest parameter');
    if (t.type !== 'Identifier') { const q = temp(); heads.push(`${q}: ${kt(c)}`); later.push(() => destruct(L, s2, t, q, c)); return; }
    const nm = kn(t.name), assigned = hasAssign(L.fnBody || p.__none || (ps._body), t.name); let inner = c;
    if (t.name === 'app') { heads.push(`${nm}: ${kt(c)} = null`); s2.m.set('app', { k: 'loc', S: 'App' }); return; }
    if (d) { inner = t._c2 = t._c2 || new Cell(); flow(c, inner, true); E(L, s2, d); flow(d._t, inner); }
    s2.m.set(t.name, { k: 'loc', name: nm, c: inner });
    const dc = d ? EX(L, s2, d, inner) : null;
    if (d && (c.k.has('N') || !defaults && kt(c) !== kt(inner))) { const vt = kt(c), nn = new Cell(); flowQuiet(c, nn); heads.push(`${nm}_: ${vt}${defaults ? ' = null' : ''}`); later.push(() => L.put(`${assigned ? 'var' : 'val'} ${nm}: ${kt(inner)} = ${kinds(c).length ? `${conv(vt === 'Any?' && kt(nn) !== 'Any?' ? `(${nm}_ as ${kt(nn)}?)` : `${nm}_`, vt === 'Any?' ? 'Any?' : vt, vt)} ?: ` : ''}${dc}`)); }
    else if (d) { heads.push(`${nm}${assigned ? '_' : ''}: ${kt(kinds(c).length ? c : inner)}${defaults ? ' = ' + dc : ''}`); if (assigned || kt(c) !== kt(inner) && kinds(c).length) later.push(() => L.put(`var ${nm}: ${kt(inner)} = ${nm}${assigned ? '_' : ''}`)); }
    else { heads.push(`${nm}${assigned ? '_' : ''}: ${kt(c)}`); if (assigned) later.push(() => L.put(`var ${nm}: ${kt(c)} = ${nm}_`)); } });
  later.forEach(f => f()); return heads; }
/* ================= calls ================= */
function callJob(F, sc, n, c, j, ref) { live(j); const f = fnOf(j), A = n.arguments; flow(f.ret, c); if (!kinds(f.ret).length && !f.ret.k.has('N')) n._void = true;
  if (A.some(a => a.type === 'SpreadElement')) return spreadCall(F, sc, f, A, ref);
  const own = j.node ? j.node.params.length : f.ps.length, extra = Math.max(j.name === 'draw' && j.cls && j.cls.meth.drawPic ? 3 : own, j.cls && multiM[j.name] && multiM[j.name].on.has(j.cls.name) ? multiM[j.name].n || 0 : 0); return `${ref}(${args(F, sc, { ...sfind(f), p: null, ps: sfind(f).ps, __proto__: null }.ps === undefined ? f : trim(f, Math.max(own, extra)), A.slice(0, Math.max(own, extra)), j)})`; }
const trim = (f, k) => { f = sfind(f); while (f.ps.length < k) f.ps.push(new Cell()); const g = { ps: f.ps.slice(0, k), fixed: f.fixed }; g.p = g; return g; };
function callVal(F, sc, n, c, code, fc) { const f0 = fc.fn; if (!f0) { n.arguments.forEach(a => E(F, sc, a.argument || a)); return `callAny(${code})`; } const f = sfind(f0), A = n.arguments; flow(f.ret, c); if (!kinds(f.ret).length && !f.ret.k.has('N')) n._void = true;
  A.forEach((a, i) => { if (!f.ps[i]) { f.ps[i] = new Cell(); changed = true; } }); const t = fnType(f), q = kt(fc) === t ? P1(code) : kt(fc) === `(${t})?` ? P1(code) + '!!' : `(${code} as ${t})`; if (A.some(a => a.type === 'SpreadElement')) return spreadCall(F, sc, f, A, q); return `${q}(${args(F, sc, f, A, null)})`; }
const a0 = (F, sc, n) => E(F, sc, n);
const MATH = { sin: 'sin', cos: 'cos', tan: 'tan', abs: 'abs', floor: 'floor', ceil: 'ceil', pow: 'pow', sqrt: 'sqrt', hypot: 'hypot', atan2: 'atan2', exp: 'exp', sign: 'sign', log: 'ln', trunc: 'truncate' };
function call(F, sc, n, c) { const k = n.callee, A = n.arguments;
  if (isFn(k)) { const f = E(F, sc, k); return callVal(F, sc, n, c, f, k._t); }
  if (k.type === 'Identifier') { if (k.name === 'parseInt') { add(c, 'D'); return `hex(${STR(F, sc, A[0])})`; } if (k.name === 'String') { add(c, 'S'); return STR(F, sc, A[0]); } if (k.name === 'Number') { add(c, 'D'); return D(F, sc, A[0]); }
    if (k.name === 'setTimeout') { n._void = true; const f = E(F, sc, A[0]); return `later(${D(F, sc, A[1])}) ${f}`; }
    const r = lookup(F, sc, k.name); if (!r) err(F, n, 'unknown function');
    if (k.name === 'pick') { const q = a0(F, sc, A[0]), t = A[0]._t; if (t.arr) flow(elems(t.arr), c); add(c, 'N'); return conv(`pickOne(${to(q, t, mkArr)})`, 'Any?', kt(c)); }
    if (r.k === 'fn') return callJob(F, sc, n, c, r, refOf(r)); const q = E(F, sc, k); return callVal(F, sc, n, c, q, k._t); }
  if (k.type !== 'MemberExpression') { const f = E(F, sc, k); return callVal(F, sc, n, c, f, k._t); }
  if (k.computed) { const f = E(F, sc, k); return callVal(F, sc, n, c, f, k._t); }
  const p = k.property.name, O = k.object, gname = O.type === 'Identifier' && !sc.find(O.name) ? O.name : null, a = i => E(F, sc, A[i]);
  if (gname === 'Math') { add(c, 'D'); if (p === 'random') return 'random()'; if (p === 'round') return `floor(${D(F, sc, A[0])} + 0.5)`; if (p === 'max' || p === 'min') { if (A.some(x => x.type === 'SpreadElement')) { const l = { type: 'ArrayExpression', elements: A, loc: n.loc, start: n.start, end: n.end, _c: n._l }; const q = E(F, sc, l); n._l = l._c; return `${q}.${p}()`; } return A.length === 1 ? D(F, sc, A[0]) : `${p}Of(${A.map(x => D(F, sc, x)).join(', ')})`; } if (!MATH[p]) err(F, n, 'Math'); if (p === 'pow') return `${P1(D(F, sc, A[0]))}.pow(${D(F, sc, A[1])})`; return `${MATH[p]}(${A.map(x => D(F, sc, x)).join(', ')})`; }
  if (gname === 'performance') { add(c, 'D'); return 'now()'; }
  if (gname === 'Object') { const o = a(0), oc = A[0]._t, O_ = to(o, oc, mkObj);
    if (p === 'keys') { newArr(n, cS); return `${O_}.keys()`; } if (p === 'values') { newArr(n, oc.ob ? elems(oc.ob) : new Cell()); return `${O_}.values()`; }
    if (p === 'entries') { pair(n, cS, oc.ob ? elems(oc.ob) : new Cell()); return `${O_}.entries()`; }
    if (p === 'fromEntries') { const s = stObj(n, c); if (oc.arr) { const e = elems(oc.arr); if (e.arr) flow(sfield(e.arr, '1'), s.star); } return `fromEntries(${to(o, oc, mkArr)})`; }
    if (p === 'assign') { const q = a(1), src = A[1]._t.ob; flow(oc, c); n._void = false; if (src) { if (oc.ob) copyFields(src, oc.ob); for (const x of oc.cls) for (const [f, fc] of [...sfind(src).f]) { let t = classes[x].fields.get(f); if (!t) { t = new Cell(); classes[x].fields.set(f, t); changed = true; classes[x].inCtor.add(f); if (missing(src, f)) add(t, 'N'); } flow(fc, t); } }
      if (oc.cls.size) { needSet.add([...oc.cls][0]); return `${o}.also { it.assign(${to(q, A[1]._t, mkObj)}) }`; } return `${O_}.assign(${to(q, A[1]._t, mkObj)})`; } err(F, n, 'Object'); }
  if (gname === 'Array') { const nn = A[0].properties[0].value, q = D(F, sc, nn), f = cb(F, sc, A[1], cN, cD); newArr(n, A[1]._ret); return `gen(${q}) ${f}`; }
  if (O.type === 'CallExpression' && O.callee.name === 'Array' && p === 'fill') { const v = a(0); newArr(n, A[0]._t); return `filled(${D(F, sc, O.arguments[0])}, ${v})`; }
  if (O.type === 'Literal' && O.regex && p === 'test') { add(c, 'B'); return `matches(${E(F, sc, O)}, ${STR(F, sc, A[0])})`; }
  if (p === 'call' && O.type === 'Identifier') { const r = lookup(F, sc, O.name); if (r && r.k === 'fn') { const m = { ...n, arguments: A.slice(1), _c: c }; const q = callJob(F, sc, m, c, r, refOf(r)); n._void = m._void; return q; } }
  const S = single(F, sc, O);
  if (S) { const r = members[S][p]; if (!r) err(F, n, `unknown method ${S}.${p}`); if (r.k === 'fn') return callJob(F, sc, n, c, r, refOf(r)); const q = E(F, sc, k); return callVal(F, sc, n, c, q, k._t); }
  if (gname) { const g = lookup(F, sc, gname); if (g && g.k === 'class') return callJob(F, sc, n, c, g.C.stat[p], `${gname}.${g.C.stat[p].name}`); }
  const o = E(F, sc, O), oc = O._t, nb = oc.k.has('N') ? P1(o) + '!!' : o, ks = kinds(oc);
  for (const x of oc.cls) if (NCLASS[x]) { if (oc.cls.size > 1 || oc.ob) err(F, n, 'mixed native'); const sig = NCLASS[x][p]; if (!sig) err(F, n, `no ${x}.${p}()`); const [ps, ret] = sig.slice(1).split(')'), pl = ps ? ps.split(',') : []; if (ret) flow(tc(ret), c); else n._void = true;
    if (A.some(z => z.type === 'SpreadElement')) { const f = { ps: pl.map(t => tc(t.replace('?', ''))) }; f.p = f; return spreadCall(F, sc, f, A, `${nb}.${kn(p)}`); }
    return `${nb}.${kn(p)}(${A.map((z, i) => { const q = E(F, sc, z), t = (pl[i] || '').replace('?', ''); return t === '*' || !t ? q : conv(q, kt(z._t), kt(tc(t))); }).join(', ')})`; }
  const gc = [...oc.cls]; if (gc.length && gc.some(x => classes[x].meth[p])) { const one = gc.length === 1 ? gc[0] : 'Entity', nb = kt(oc).replace('?', '') === one ? (oc.k.has('N') ? P1(o) + '!!' : o) : `(${o} as ${one})`;
    if (gc.length === 1) return callJob(F, sc, n, c, classes[gc[0]].meth[p], `${nb}.${classes[gc[0]].meth[p].name}`);
    const e = multiM[p] = multiM[p] || { f: new FnS(), on: new Set() }; let own = A.length; for (const x of gc) { const j = classes[x].meth[p]; if (j) { live(j); own = Math.max(own, j.node.params.length, p === 'draw' && classes[x].meth.drawPic ? 3 : 0); unifyFn(e.f, fnOf(j)); } } for (const x of Object.keys(classes)) { const j = classes[x].meth[p]; if (j) { live(j); own = Math.max(own, j.node.params.length); unifyFn(e.f, fnOf(j)); if (!e.on.has(x)) { e.on.add(x); changed = true; } } else if (gc.includes(x)) add(sfind(e.f).ret, 'N'); }
    e.n = Math.max(e.n || 0, own); const f = sfind(e.f); flow(f.ret, c); if (!kinds(f.ret).length && !f.ret.k.has('N')) n._void = true; return `${nb}.${kn(p)}(${args(F, sc, trim(f, e.n), A, null)})`; }
  if (oc.ob && (sfind(oc.ob).f.has(p) || !BUILT[p]) || gc.length) { const q = E(F, sc, k); return callVal(F, sc, n, c, q, k._t); }
  if (!BUILT[p]) { A.forEach((x, i) => a(i)); return `callAny(${o})`; }
  return built(F, sc, n, c, p, o, oc, A, a); }
const needSet = new Set();
function pair(n, a, b) { const s = stArr(n, cellOf(n)); if (!n._pair) { n._pair = new St(); n._pair.lits.set(n, new Set(['0', '1'])); const e = new Cell(); e.arr = n._pair; n._pe = e; changed = true; } flow(a, sfield(n._pair, '0')); flow(b, sfield(n._pair, '1')); flow(n._pe, s.star); }
const BUILT = Object.fromEntries('map filter forEach find findIndex some every flatMap reduce sort includes has indexOf slice splice concat join push pop shift reverse at entries toUpperCase toLowerCase startsWith endsWith split padStart charCodeAt toFixed replace trim test add'.split(' ').map(x => [x, 1]));
function built(F, sc, n, c, p, o, oc, A, a) { const S = !oc.arr && oc.k.has('S') || (['toUpperCase', 'toLowerCase', 'startsWith', 'split', 'padStart', 'charCodeAt', 'replace', 'trim', 'endsWith'].includes(p)), L = S ? null : to(o, oc, mkArr), s = S ? (kt(oc) === 'String' ? o : `str(${o})`) : null, el = oc.arr ? elems(oc.arr) : new Cell();
  const dbl = (i) => D(F, sc, A[i]);
  switch (p) {
    case 'map': { const f = cb(F, sc, A[0], el, cD); newArr(n, A[0]._ret); return `${L}.map ${f}`; }
    case 'filter': { const f = cb(F, sc, A[0], el, cD, true); newArr(n, el); return `${L}.filter ${f}`; }
    case 'forEach': { const f = cb(F, sc, A[0], el, cD); n._void = true; return `${L}.forEach ${f}`; }
    case 'find': { const f = cb(F, sc, A[0], el, cD, true); flow(el, c); add(c, 'N'); return conv(`${L}.find ${f}`, 'Any?', kt(c)); }
    case 'findIndex': { add(c, 'D'); return `${L}.findIndex ${cb(F, sc, A[0], el, cD, true)}`; }
    case 'some': case 'every': { add(c, 'B'); return `${L}.${p} ${cb(F, sc, A[0], el, cD, true)}`; }
    case 'flatMap': { const f = cb(F, sc, A[0], el, cD), r = A[0]._ret; const e = n._e = n._e || new Cell(); if (r.arr) flow(elems(r.arr), e); for (const k of r.k) if (k !== 'N') add(e, k); if (r.ob) { const x = new Cell(); x.ob = r.ob; flow(x, e); } newArr(n, e); return `${L}.flatMap ${f}`; }
    case 'reduce': { const i0 = A[1] ? E(F, sc, A[1]) : null; if (!A[1]) err(F, n, 'reduce'); flow(A[1]._t, c); const f = cb(F, sc, A[0], c, el); flow(A[0]._ret, c); return conv(`${L}.reduce(${i0}) ${f}`, 'Any?', kt(c)); }
    case 'sort': flow(oc, c); return A.length ? `${L}.sort ${cb(F, sc, A[0], el, el)}` : `${L}.sort()`;
    case 'includes': case 'has': add(c, 'B'); return S ? `${s}.contains(${STR(F, sc, A[0])})` : `${L}.has(${a(0)})`;
    case 'indexOf': add(c, 'D'); return S ? `${s}.indexOf(${STR(F, sc, A[0])}).toDouble()` : `${L}.indexOf(${a(0)})`;
    case 'slice': if (S) { add(c, 'S'); return `${s}.cut(${A.map((_, i) => dbl(i)).join(', ')})`; } if (oc.k.has('S')) { add(c, 'S'); newArr(n, el); return conv(`cutAny(${o}${A.map((_, i) => ', ' + dbl(i)).join('')})`, 'Any?', kt(c)); } newArr(n, el); return `${L}.slice(${A.map((_, i) => dbl(i)).join(', ')})`;
    case 'splice': { n._void = true; let x = ''; if (A[2]) { a(2); if (oc.arr) flow(A[2]._t, sfind(oc.arr).star); x = ', ' + a(2); } return `${L}.splice(${dbl(0)}, ${dbl(1)}${x})`; }
    case 'concat': { const q = E(F, sc, A[0]); newArr(n, el); if (A[0]._t.arr) newArr(n, elems(A[0]._t.arr)); return `${L}.concat(${to(q, A[0]._t, mkArr)})`; }
    case 'join': add(c, 'S'); return `${L}.join(${A.length ? STR(F, sc, A[0]) : ''})`;
    case 'push': case 'add': { n._void = true; if (A[0].type === 'SpreadElement') { const q = E(F, sc, A[0].argument); if (oc.arr && A[0].argument._t.arr) flow(elems(A[0].argument._t.arr), sfind(oc.arr).star); return `${L}.addAll(${q})`; } A.forEach((x, i) => { a(i); if (oc.arr) flow(x._t, sfind(oc.arr).star); }); return `${L}.push(${A.map((x, i) => oc.arr ? EX(F, sc, x, sfind(oc.arr).star) : a(i)).join(', ')})`; }
    case 'pop': case 'shift': flow(el, c); add(c, 'N'); return conv(`${L}.${p}()`, 'Any?', kt(c));
    case 'at': flow(el, c); add(c, 'N'); return conv(`${L}.at(${dbl(0)})`, 'Any?', kt(c));
    case 'reverse': flow(oc, c); return `${L}.reverse()`;
    case 'entries': pair(n, cD, el); return `${L}.entries()`;
    case 'toUpperCase': add(c, 'S'); return `${s}.uppercase()`; case 'toLowerCase': add(c, 'S'); return `${s}.lowercase()`; case 'trim': add(c, 'S'); return `${s}.trim()`;
    case 'startsWith': add(c, 'B'); return `${s}.startsWith(${STR(F, sc, A[0])})`; case 'endsWith': add(c, 'B'); return `${s}.endsWith(${STR(F, sc, A[0])})`;
    case 'split': newArr(n, cS); return `${s}.splitArr(${STR(F, sc, A[0])})`; case 'padStart': add(c, 'S'); return `${s}.padStart(${dbl(0)}.toInt(), ${STR(F, sc, A[1])}[0])`;
    case 'charCodeAt': add(c, 'D'); return `${s}[${dbl(0)}.toInt()].code.toDouble()`; case 'toFixed': add(c, 'S'); return `fixed(${conv(o, kt(oc), 'Double')}, ${dbl(0)})`;
    case 'replace': add(c, 'S'); if (A[0].type === 'Literal' && A[0].regex) return `${s}.replace(Regex(${a(0)}), ${STR(F, sc, A[1])})`; return `${s}.replaceFirst(${STR(F, sc, A[0])}, ${STR(F, sc, A[1])})`;
  } err(F, n, 'built-in ' + p); }
/* ================= statements ================= */
function block(F, sc, list) { let s = sc; for (const x of list) { S_(F, s, x); if (x.type === 'IfStatement' && !x.alternate && leaves(x.consequent)) s = scopeWith(s, facts(F, x.test, false)); } }
const leaves = n => n.type === 'BlockStatement' ? n.body.length > 0 && leaves(n.body[n.body.length - 1]) : ['ReturnStatement', 'ContinueStatement', 'BreakStatement'].includes(n.type);
const sub = (F, sc, s, head) => { F.put(head + ' {'); F.ind++; const q = new Scope(sc); if (s.type === 'BlockStatement') block(F, q, s.body); else S_(F, q, s); F.ind--; F.put('}'); };
const hasAssign = (node, name) => { if (!node) return true; let q = false; walk.full(node, n => { if (n.type === 'AssignmentExpression' && patNames(n.left).includes(name) || n.type === 'UpdateExpression' && n.argument.name === name) q = true; }); return q; };
function destruct(F, sc, p, src, pc, set) { // pc: type of the thing taken apart
  const one = (t, code, c) => { if (!t) return; let d = null; if (t.type === 'AssignmentPattern') { d = t.right; t = t.left; } const cc = t._d = t._d || new Cell(); flow(c, cc, !!d); if (d) { const q = E(F, sc, d); flow(d._t, cc); code = `(${conv(code, 'Any?', kt(c).endsWith('?') ? kt(c) : kt(c) + '?')} ?: ${to(q, d._t, cc)})`; if (kt(c) === 'Any?' && kt(cc) !== 'Any?') code = conv(code, 'Any?', kt(cc)); }
    if (set) { setTo(F, sc, t, '=', code, cc); return; }
    if (t.type === 'Identifier') { const nm = kn(t.name); F.put(`${hasAssignIn(sc, t.name) ? 'var' : 'val'} ${nm}: ${kt(cc)} = ${code}`); sc.m.set(t.name, { k: 'loc', name: nm, c: cc }); return; }
    const x = temp(); F.put(`val ${x} = ${code}`); destruct(F, sc, t, x, cc, set); };
  const get = (S, k) => { const c = (p._g = p._g || {})[k] = p._g[k] || new Cell(); if (S) { flow(sfield(S, k), c); if (missing(S, k)) add(c, 'N'); } return c; };
  if (p.type === 'ArrayPattern') { const q = conv(src, kt(pc), 'Arr'); let v = src; if (q !== src || !/^\w+$/.test(src)) { v = temp(); F.put(`val ${v} = ${q}`); } p.elements.forEach((e, i) => { if (!e) return; if (e.type === 'RestElement') { const c = (p._r = p._r || new Cell()), s = stArr(p, c); if (pc.arr) flow(elems(pc.arr), s.star); one(e.argument, `${v}.slice(${i}.0)`, c); return; } const c = get(pc.arr, String(i)); one(e, rd(v, i, c), c); }); }
  else { if (pc.cls.size) { for (const q of p.properties) { const c = (p._g = p._g || {})[q.key.name] = p._g[q.key.name] || new Cell(); for (const f of fieldOf(F, p, pc, q.key.name, c)) flow(f, c); one(q.value, `${src}.${q.key.name}`, c); } return; }
    const q = conv(src, kt(pc), 'Obj'); let v = src; if (q !== src || !/^\w+$/.test(src)) { v = temp(); F.put(`val ${v} = ${q}`); } p.properties.forEach(q => { const c = get(pc.ob, q.key.name); one(q.value, rd(v, Q(q.key.name), c), c); }); } }
const hasAssignIn = (sc, name) => { for (let s = sc; s; s = s.up) if (s.body) return hasAssign(s.body, name); return true; };
function decl(F, sc, d) {
  if (d.id.type !== 'Identifier') { const q = E(F, sc, d.init); destruct(F, sc, d.id, q, d.init._t); return; }
  if (d.init && (d.init.type === 'ThisExpression' || d.init.type === 'Identifier')) { const S = single(F, sc, d.init); if (S) { sc.m.set(d.id.name, { k: 'loc', S }); return; } }
  const nm = kn(d.id.name), c = d.id._d = d.id._d || new Cell(), r = { k: 'loc', name: nm, c }, vv = hasAssignIn(sc, d.id.name) ? 'var' : 'val';
  if (!d.init) { add(c, 'N'); sc.m.set(d.id.name, r); F.put(`var ${nm}: ${kt(c)} = null`); return; }
  let self = false; if (isFn(d.init)) walk.full(d.init.body, x => { if (x.type === 'Identifier' && x.name === d.id.name) self = true; });
  if (self) sc.m.set(d.id.name, r); E(F, sc, d.init); flow(d.init._t, c); const v = EX(F, sc, d.init, c); sc.m.set(d.id.name, r);
  if (self) { F.put(`lateinit var ${nm}: ${kt(c)}`); F.put(`${nm} = ${v}`); } else F.put(`${vv} ${nm}: ${kt(c)} = ${v}`); }
/* v: code of the new value, vc: its type */
function setTo(F, sc, t, op, v, vc) { const st = simple(t) ? text(F, t) : null;
  const put = (ref, c, w) => { flow(vc, c); if (op === '=') { F.put(w(to(v, vc, c))); return; }
    if (op === '+=' && (c.k.has('S') || vc.k.has('S'))) { add(c, 'S'); const pure = t => t.replace(/\?$/, '') === 'String'; if (!pure(kt(c)) && !pure(kt(vc))) { F.put(w(conv(`plus(${ref}, ${v})`, 'Any', kt(c)))); return; } F.put(w(`${kt(c) === 'String' ? ref : `str(${ref})`} + ${kt(vc) === 'String' ? v : `str(${v})`}`)); return; } add(c, 'D');
    const d = conv(v, kt(vc), 'Double'); if (kt(c) === 'Double' && w('x').startsWith(ref + ' = ')) F.put(`${ref} ${op} ${d}`); else F.put(w(`${conv(ref, kt(c), 'Double')} ${op[0]} ${d}`)); };
  if (st) forget(F, sc, st);
  if (t.type === 'Identifier') { const r = lookup(F, sc, t.name); if (!r || !r.c) err(F, t, 'assign to'); const q = refOf(r); put(q, r.c, x => `${q} = ${x}`); return; }
  if (t.type !== 'MemberExpression') err(F, t, 'assign target');
  const S = single(F, sc, t.object);
  if (S) { const r = members[S][t.property.name]; if (!r || !r.c) err(F, t, 'set'); const q = refOf(r); put(q, r.c, x => `${q} = ${x}`); return; }
  const o = E(F, sc, t.object), oc = t.object._t, nb = oc.k.has('N') ? P1(o) + '!!' : o, ks = kinds(oc);
  if (t.computed) { const K = t.property, k = E(F, sc, K), lit = K.type === 'Literal' ? String(K.value) : null, stt = oc.arr || oc.ob; if (!stt) { F.put(`putAny(${o}, ${k}, ${v})`); return; } const cell = lit ? sfield(stt, lit) : sfind(stt).star; const isA = !!oc.arr, key = isA ? conv(k, kt(K._t), 'Double') : kt(K._t) === 'String' ? k : `str(${k})`, b = to(o, oc, isA ? mkArr : mkObj); if (!lit && op !== '=') elems(stt); put(rd(b, key, cell), cell, x => `${b}[${key}] = ${x}`); return; }
  const p = t.property.name; for (const k of oc.cls) if (NCLASS[k]) { const ty = NCLASS[k][p]; if (!ty) err(F, t, `no ${k}.${p}`); F.put(`${nb}.${p} ${op} ${ty === '*' ? v : conv(v, kt(vc), kt(tc(ty)))}`); return; }
  if (!ks.length) { blur(F, t, op); F.put(`putAny(${o}, ${Q(p)}, ${v})`); return; }
  const list = fieldOf(F, t, oc, p, null, true); for (const c of list) flow(vc, c); if (op !== '=' && op !== '+=') for (const c of list) add(c, 'D');
  if (ks.length === 1 && ks[0] === 'Obj') { const c = list[0]; put(rd(nb, Q(p), c), c, x => `${nb}[${Q(p)}] = ${x}`); return; }
  if (oc.ob) { blur(F, t, op); F.put(`putAny(${o}, ${Q(p)}, ${v})`); needAll = true; return; }
  const c = list[0], q = kt(oc) === 'Any?' || kt(oc) === 'Any' ? `(${o} as Entity).${kn(p)}` : `${nb}.${kn(p)}`; put(q, c, x => `${q} = ${x}`); }
let needAll = false;
const blurred = new Set(); const blur = (F, t, op) => { if (op !== '=') blurred.add(`${F.name || ''} ${t.property.name || ''} ${op}`); };          // x.y += 1 where the type of x is not known: it would be written wrongly
function stmtX(F, sc, n) {
  switch (n.type) {
    case 'AssignmentExpression': {
      if (n.left.type === 'ArrayPattern') { const q = E(F, sc, n.right), v = temp(); F.put(`val ${v} = ${q}`); destruct(F, sc, n.left, v, n.right._t, true); return; }
      if (n.right.type === 'AssignmentExpression') { stmtX(F, sc, n.right); const q = E(F, sc, n.right.left); let v = q; if (!/^[\w.]+$/.test(q)) { v = q; } setTo(F, sc, n.left, n.operator, v, n.right.left._t); return; }
      const v = E(F, sc, n.right); if (n.right._void) { F.put(v); return; } setTo(F, sc, n.left, n.operator, v, n.right._t); return; }
    case 'UpdateExpression': setTo(F, sc, n.argument, n.operator[0] + '=', '1.0', cD); return;
    case 'LogicalExpression': { const t = T(F, sc, n.left); F.put(`if (${n.operator === '&&' ? t : '!' + P1(t)}) {`); F.ind++; stmtX(F, scopeWith(sc, facts(F, n.left, n.operator === '&&')), n.right); F.ind--; F.put('}'); return; }
    case 'ConditionalExpression': F.put(`if (${T(F, sc, n.test)}) {`); F.ind++; stmtX(F, scopeWith(sc, facts(F, n.test, true)), n.consequent); F.ind--; F.put('} else {'); F.ind++; stmtX(F, scopeWith(sc, facts(F, n.test, false)), n.alternate); F.ind--; F.put('}'); return;
    case 'SequenceExpression': n.expressions.forEach(e => stmtX(F, sc, e)); return;
    case 'CallExpression': if (n.callee.type === 'MemberExpression' && n.callee.property.name === 'assign' && n.callee.object.name === 'Object' && n.arguments[1].type === 'ObjectExpression') { const [t, o] = n.arguments; o.properties.forEach((p, i) => { const q = E(F, sc, p.value), m = (o._ts = o._ts || [])[i] = o._ts[i] || { type: 'MemberExpression', object: t, property: p.key, computed: false, start: 0, end: 0, loc: n.loc }; m._raw = true; const oldText = text; setTo(F, sc, m, '=', q, p.value._t); if (simple(t)) forget(F, sc, text(F, t) + '.' + p.key.name); }); return; }
      F.put(E(F, sc, n)); return;
    default: { const q = E(F, sc, n); if (!/^[\w."]+$/.test(q)) F.put(q); } } }
const chain = n => n.type === 'LogicalExpression' && n.operator === '&&' ? [...chain(n.left), ...chain(n.right)] : [n];
function S_(F, sc, n) {
  switch (n.type) {
    case 'EmptyStatement': return; case 'ExpressionStatement': stmtX(F, sc, n.expression); return;
    case 'VariableDeclaration': n.declarations.forEach(d => decl(F, sc, d)); return;
    case 'ReturnStatement': { if (F.pred) { F.put(`return@f ${n.argument ? T(F, sc, n.argument) : 'false'}`); return; } const has = kinds(sc.ret).length || sc.ret.k.has('N'); if (!n.argument) { if (has) add(sc.ret, 'N'); F.put(`return${F.at || ''}${has ? ' null' : ''}`); return; }
      const q = E(F, sc, n.argument); if (n.argument._void) { F.put(q); if (has) add(sc.ret, 'N'); F.put(`return${F.at || ''}${has ? ' null' : ''}`); return; } flow(n.argument._t, sc.ret); F.put(`return${F.at || ''} ${to(q, n.argument._t, sc.ret)}`); return; }
    case 'BlockStatement': { F.put('run {'); F.ind++; block(F, new Scope(sc), n.body); F.ind--; F.put('}'); return; }
    case 'IfStatement': { const t = T(F, sc, n.test); sub(F, scopeWith(sc, facts(F, n.test, true)), n.consequent, `if (${t})`); if (n.alternate) { const s2 = scopeWith(sc, facts(F, n.test, false)); F.lines.pop(); if (n.alternate.type === 'IfStatement') { const m = F.lines.length; S_(F, s2, n.alternate); F.lines[m] = '    '.repeat(F.ind) + '} else ' + F.lines[m].trim(); } else sub(F, s2, n.alternate, '} else'); } return; }
    case 'WhileStatement': sub(F, sc, n.body, `while (${T(F, sc, n.test)})`); return;
    case 'ForOfStatement': { const it = E(F, sc, n.right), el = n.right._t.arr ? elems(n.right._t.arr) : new Cell(), d = n.left.declarations[0].id, s2 = new Scope(sc), x = d.type === 'Identifier' ? '_' + kn(d.name).replace(/^_+/, '') : temp(); s2.body = n.body; F.put(`for (${x} in ${to(it, n.right._t, mkArr)}) {`); F.ind++; const c = n._e = n._e || new Cell(); flow(el, c);
      if (d.type === 'Identifier') { F.put(`${hasAssign(n.body, d.name) ? 'var' : 'val'} ${kn(d.name)} = ${conv(x, 'Any?', kt(c))}`); s2.m.set(d.name, { k: 'loc', name: kn(d.name), c }); } else destruct(F, s2, d, conv(x, 'Any?', kt(c)), c);
      const q = new Scope(s2); if (n.body.type === 'BlockStatement') block(F, q, n.body.body); else S_(F, q, n.body); F.ind--; F.put('}'); return; }
    case 'ForStatement': { const s2 = new Scope(sc); s2.body = n; const ds = n.init ? n.init.declarations : [], i = ds[0] && ds[0].id.name;
      const ok = ds.length === 1 && ds[0].init.type === 'Literal' && n.test.type === 'BinaryExpression' && ['<', '<='].includes(n.test.operator) && n.test.left.name === i && n.update.type === 'UpdateExpression' && n.update.operator === '++' && !hasAssign(n.body, i) && pure(n.test.right);
      if (ok) { const c = ds[0].id._d = ds[0].id._d || new Cell(); add(c, 'D'); const b = D(F, sc, n.test.right), nm = kn(i); s2.m.set(i, { k: 'loc', name: nm, c }); const m = n.test.right.type === 'Literal' && Number.isInteger(n.test.right.value) ? n.test.right.value : null; F.put(`for (_${nm} in ${ds[0].init.value} ${n.test.operator === '<' ? 'until' : '..'} ${m !== null ? m : n.test.operator === '<' ? `upTo(${b})` : `floor(${b}).toInt()`}) {`); F.ind++; F.put(`val ${nm} = _${nm}.toDouble()`); const q = new Scope(s2); if (n.body.type === 'BlockStatement') block(F, q, n.body.body); else S_(F, q, n.body); F.ind--; F.put('}'); return; }
      F.put('run {'); F.ind++; ds.forEach(d => decl(F, s2, d)); s2.next = n.update; s2.loop = true; F.put(`while (${T(F, s2, n.test)}) {`); F.ind++; const q = new Scope(s2); if (n.body.type === 'BlockStatement') { F.put('run body@{'); F.ind++; const s3 = new Scope(s2); s3.cont = true; block(F, s3, n.body.body); F.ind--; F.put('}'); } else S_(F, q, n.body); stmtX(F, s2, n.update); F.ind--; F.put('}'); F.ind--; F.put('}'); return; }
    case 'ContinueStatement': { for (let s = sc; s; s = s.up) { if (s.cont) { F.put('return@body'); return; } if (s.isFor) break; } F.put('continue'); return; }
    case 'BreakStatement': F.put('break'); return;
    case 'SwitchStatement': { const v = E(F, sc, n.discriminant); F.put(`when (${v}) {`); F.ind++; let keys = [], def = false;
      for (const c of n.cases) { if (c.test) keys.push(E(F, sc, c.test)); else def = true; if (!c.consequent.length) continue; let b = c.consequent; if (b.length === 1 && b[0].type === 'BlockStatement') b = b[0].body; const l = b[b.length - 1], e = l && ['BreakStatement', 'ReturnStatement'].includes(l.type); if (!e && c !== n.cases[n.cases.length - 1]) err(F, c, 'fall-through'); sub(F, sc, { type: 'BlockStatement', body: noBreak(b) }, (c.test ? keys.join(', ') : 'else') + ' ->'); keys = []; }
      F.ind--; F.put('}'); return; }
  } err(F, n, 'statement ' + n.type); }
const pure = n => { let ok = true; walk.full(n, x => { if (x.type === 'CallExpression' && !(x.callee.object && x.callee.object.name === 'Math') || x.type === 'AssignmentExpression') ok = false; }); return ok; };
function noBreak(b) { b = b.filter(x => x.type !== 'BreakStatement'); const i = b.findIndex(x => x.type === 'IfStatement' && !x.alternate && (x.consequent.type === 'BreakStatement' || x.consequent.type === 'BlockStatement' && x.consequent.body.at(-1)?.type === 'BreakStatement')); if (i < 0) return b;
  const f = b[i], wrap = (l, n) => ({ type: 'BlockStatement', body: l, start: n.start, end: n.end, loc: n.loc }), rest = noBreak(b.slice(i + 1)); const k = f._if || (f._if = { type: 'IfStatement', test: f.test, consequent: wrap(f.consequent.body ? f.consequent.body.slice(0, -1) : [], f), alternate: rest.length ? wrap(rest, f) : null, start: f.start, end: f.end, loc: f.loc }); return [...b.slice(0, i), k]; }
/* ================= writing ================= */
function doJob(j) { const f = fnOf(j), F = new Fn(j.mod, j.cls), sc = new Scope(null); F.vars = j.mod.scopeAt(j.node.start); sc.self = j.cls && !j.stat ? undefined : j.self === undefined ? null : j.self; if (j.cls && !j.stat) sc.self = undefined; sc.ret = f.ret; sc.body = j.node.body; F.fnBody = j.node.body;
  const own = j.node.params.length; let heads = params(F, sc, j.node.params, f, j.k === 'fn');
  const total = Math.max(own, j.cls && multiM[j.name] && multiM[j.name].on.has(j.cls.name) ? multiM[j.name].n || 0 : 0, j.name === 'draw' && j.cls && j.cls.meth.drawPic ? 3 : 0); if (j.cls) while (heads.length < total) { const i = heads.length; heads.push(`_p${i}: ${kt(f.ps[i] || (f.ps[i] = new Cell()))}`); }
  if (j.name === 'draw' && j.cls && j.cls.meth.drawPic) { const d = live(j.cls.meth.drawPic), g = fnOf(d); g.ps.forEach((c, i) => flow(f.ps[i], c)); const nm = heads.map(h => h.split(':')[0]); const r = truthy_(g.ret); F.put(`if (${kinds(g.ret).length ? `drawPic(${nm.slice(0, d.node.params.length).join(', ')}) != false` : `run { drawPic(${nm.slice(0, d.node.params.length).join(', ')}); true }`}) return`); }
  if (j.node.body.type === 'BlockStatement') { block(F, sc, j.node.body.body); if ((kinds(f.ret).length || f.ret.k.has('N')) && !ends(j.node.body.body)) { add(f.ret, 'N'); F.put('return null'); } }
  else { const b = j.node.body; E(F, sc, b); if (b._void || /^(Assignment|Update)Expression$/.test(b.type)) stmtX(F, sc, b); else { flow(b._t, f.ret); F.put(`return ${EX(F, sc, b, f.ret)}`); } }
  j.heads = heads; j.lines = F.lines; j.ret = kr(f.ret); }
const truthy_ = c => c;
function round() { tmpN = 0; bad.length = 0; blurred.clear();
  for (const m of mods) { const F = new Fn(m, null); m.F = F; for (const s of m.setup) guard(() => { const n = s.stmt || s.node || s.destr; if (!n) { add(s.set.c, 'N'); return; } F.vars = m.scopeAt(n.start); const sc = new Scope(null); sc.self = s.self || null; sc.ret = new Cell(); sc.body = m.ast;
      if (s.set) { E(F, sc, s.node); flow(s.node._t, s.set.c); F.put(`${s.set.name} = ${EX(F, sc, s.node, s.set.c)}`); } else if (s.destr) { const q = E(F, sc, s.destr.init), v = temp(); F.put(`val ${v} = ${q}`); destruct(F, sc, s.destr.id, v, s.destr.init._t, true); } else S_(F, sc, s.stmt); }); }
  for (const j of [...jobs, ...Object.values(classes).flatMap(C => [C.ctor, ...Object.values(C.meth), ...Object.values(C.get), ...Object.values(C.stat)])]) if (j.live && !j.natv) guard(() => doJob(j)); tick(); }
const bad = [], guard = f => { try { return f(); } catch (e) { bad.push(/^[\w/]+:\d/.test(e.message) ? e.message : e.stack.split('\n').slice(0, 4).join(' ')); } };
/* hand-written functions and where the outside calls in */
for (const [k, v] of Object.entries(NATIVE)) { const [M, p] = k.split('.'), j = jobs.find(j => j.mod.cls === M && j.name === p); if (!j) { console.log('hand-written part not used: ' + k); process.exitCode = 1; continue; } j.natv = v; j.f = mkF(v.ps.map(tcell), tcell(v.ret)); j.f.own = v.ps.length; j.f.fixed = true; }
const DBG = process.env.KDBG;
for (const k of NEVERNULL) { const [S, p] = k.split('.'); members[S][p].c.noN = true; }
if (DBG) { const [S, p, k] = DBG.split('.'); (members[S] || {})[p].c.trace = k; }
const start = () => { for (const [k, ps] of Object.entries(SEEDS)) { const [M, p] = k.split('.'); const j = classes[M] ? classes[M].meth[p] : members[M][p]; if (!j) { console.log('no ' + k); continue; } live(j); const f = fnOf(j); ps.forEach((t, i) => { f.ps[i] = f.ps[i] || new Cell(); flow(tc(t), f.ps[i]); }); } };
do { changed = false; start(); round(); iter++; } while (changed && iter < 80);
if (process.argv[2] === '-v') console.log('rounds', iter);
for (const b of blurred) bad.push('unclear type, would be written wrongly: ' + b);
if (bad.length) { for (const b of [...new Set(bad)]) console.log('  ' + b); console.log(`${bad.length} problems`); process.exit(1); }
fs.mkdirSync(OUT, { recursive: true }); for (const f of fs.readdirSync(OUT)) fs.unlinkSync(OUT + f);
const HEAD = '// Made by tools/convert.js from the game code. Change the game there, not here.\n@file:Suppress("ALL", "UNCHECKED_CAST")\n\npackage com.neonbites.game\n\nimport com.neonbites.engine.*\nimport kotlin.math.*\n\n';
const zero = c => { const t = kt(c); return t === 'Double' ? ' = 0.0' : t === 'Boolean' ? ' = false' : t.endsWith('?') ? ' = null' : ''; }, late = c => zero(c) ? '' : 'lateinit ';
let count = 0;
for (const m of mods) { let out = HEAD + `object ${m.cls} {\n` + m.statics.map(r => `    ${late(r.c)}var ${r.name}: ${kt(r.c)}${zero(r.c)}\n`).join('') + `\n    fun setup() {\n${m.F.lines.join('\n')}\n    }\n`;
  for (const j of jobs) if (j.mod === m && j.live) { count++; if (j.natv) { out += '\n' + j.natv.code.split('\n').map(l => '    ' + l).join('\n') + '\n'; continue; } if (j.lines) out += `\n    fun ${j.name}(${j.heads.join(', ')})${j.ret === 'Unit' ? '' : ': ' + j.ret} {\n${j.lines.join('\n')}\n    }\n`; }
  fs.writeFileSync(OUT + m.cls + '.kt', out + '}\n'); }
let ent = HEAD + '/** What cookers, plates, customers and the other things on screen have in common. */\nabstract class Entity : Thing() {\n';
for (const [p, e] of Object.entries(multi)) if (e.on.size) ent += `    open va${e.set ? 'r' : 'l'} ${kn(p)}: ${kt(e.f)}\n        get() = ${kt(e.f).endsWith('?') ? 'null' : `error("${p}")`}${e.set ? '\n        set(_) {}' : ''}\n`;
for (const [p, e] of Object.entries(multiM)) { const f = sfind(e.f); while (f.ps.length < e.n) f.ps.push(new Cell()); ent += `    open fun ${kn(p)}(${f.ps.slice(0, e.n).map((c, i) => `a${i}: ${kt(c)}`).join(', ')}): ${kr(f.ret)} ${kr(f.ret) === 'Unit' ? '{}' : kr(f.ret).endsWith('?') ? '= null' : `= error("${p}")`}\n`; }
fs.writeFileSync(OUT + 'Entity.kt', ent + '}\n');
for (const C of Object.values(classes)) { const ov = p => multi[p] && multi[p].on.has(C.name) ? 'override ' : '';
  let out = HEAD + `class ${C.name}(${C.ctor.heads.join(', ')}) : Entity() {\n`; for (const [p, c] of C.fields) out += `    ${ov(p)}${late(c)}var ${kn(p)}: ${kt(c)}${zero(c)}\n`;
  out += `\n    init {\n${C.ctor.lines.join('\n')}\n    }\n`;
  for (const j of Object.values(C.get)) if (j.live) { count++; out += `\n    ${ov(j.name)}val ${j.name}: ${j.ret}\n        get() {\n${j.lines.map(l => '    ' + l.replace(/\n/g, '\n    ')).join('\n')}\n        }\n`; }
  for (const j of Object.values(C.meth)) if (j.live) { count++; out += `\n    ${multiM[j.name] && multiM[j.name].on.has(C.name) ? 'override ' : ''}fun ${j.name}(${j.heads.join(', ')})${j.ret === 'Unit' ? '' : ': ' + j.ret} {\n${j.lines.join('\n')}\n    }\n`; }
  const st = Object.values(C.stat).filter(j => j.live); if (st.length) out += `\n    companion object {\n${st.map(j => `    fun ${j.name}(${j.heads.join(', ')})${j.ret === 'Unit' ? '' : ': ' + j.ret} {\n${j.lines.join('\n')}\n    }\n`).join('\n')}    }\n`;
  if (needAll || needSet.has(C.name)) out += `\n    override fun put(name: String, v: Any?) { when (name) {\n${[...C.fields].map(([p, c]) => `        ${Q(p)} -> ${kn(p)} = ${conv('v', 'Any?', kt(c))}`).join('\n')}\n        else -> super.put(name, v) } }\n`;
  out += `\n    override fun prop(name: String): Any? = when (name) {\n${[...new Set([...C.fields.keys(), ...Object.keys(C.get).filter(p => C.get[p].live)])].map(p => `        ${Q(p)} -> ${kn(p)}`).join('\n')}\n        else -> none(${Q(C.name)}, name)\n    }\n`;
  fs.writeFileSync(OUT + C.name + '.kt', out + '}\n'); }
 console.log(bad.length ? `${bad.length} problems` : `converted ${count} functions and ${Object.keys(classes).length} classes in ${iter} rounds`); process.exitCode = bad.length ? 1 : 0;
