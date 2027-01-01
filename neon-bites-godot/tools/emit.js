const C = require('./convert.js'), fs = require('fs'), walk = require(process.cwd() + '/tools/node_modules/acorn-walk');
const { mods, jobs, classes, members, writeFn, Fn, Scope, params, body, E, S_, destruct, arity, methodNames, NATIVE, EXTRA, OUT } = C;
fs.mkdirSync(OUT, { recursive: true }); for (const f of fs.readdirSync(OUT)) if (f.endsWith('.gd')) fs.unlinkSync(OUT + f);
const HEAD = '# Made by tools/convert.js from the game code. Change the game there, not here.\n', used = new Set(); let bad = 0;
const guard = f => { try { return f(); } catch (e) { bad++; console.log('  ' + e.message.split('\n')[0] + (/^\w+[\w/]*:\d/.test(e.message) ? '' : ' @ ' + e.stack.split('\n')[1])); return ''; } };
const mn = n => C.mods && ['set', 'get', 'call', 'free', 'load', 'match', 'print'].includes(n) ? n + '_' : n;
/* properties set on "some object": a class may need them */
const loose = new Set(); for (const m of mods) walk.full(m.ast, n => { if (n.type === 'AssignmentExpression' || n.type === 'UpdateExpression') { const t = n.left || n.argument; if (t.type === 'MemberExpression' && !t.computed && t.object.type === 'Identifier' && /^(c|g|s|p|r)$/.test(t.object.name)) loose.add(t.property.name); } });
const CTXP = /^(fillStyle|strokeStyle|line|global|shadow|font|text|filter)/;
for (const [name, c] of Object.entries(classes)) guard(() => {
  const all = [...c.items.map(d => ({ k: d.key.name, fn: d.value, kind: d.kind, st: d.static, m: c.mod })), ...c.extra.map(([k, fn, m]) => ({ k, fn, kind: 'method', m }))];
  const props = new Set([...loose].filter(p => !CTXP.test(p))); for (const a of all) walk.full(a.fn, n => { if (n.type === 'MemberExpression' && n.object.type === 'ThisExpression' && !n.computed) props.add(n.property.name); });
  if (name === 'Rack') ['id', 'label', 'color', 'item', 'cups', 'x', 'y', 'w', 'h'].forEach(p => props.add(p));
  const has = new Set(all.map(a => a.k)); let out = HEAD + `class_name ${name}\nextends RefCounted\n\n`;
  for (const p of props) if (!has.has(p)) out += `var ${p}${EXTRA.defaults[p] ? ' = ' + EXTRA.defaults[p] : ''}\n`; if (name === 'Game') out += 'var hooks = {}\n';
  out += '\n';
  for (const a of all) guard(() => { const F = new Fn(a.m, null, name), sc = new Scope(null, F); a.m.vars = a.m.scopeAt(a.fn.start);
    let nm = a.k === 'constructor' ? '_init' : mn(a.k); if (a.k === 'draw' && c.extra.some(x => x[0] === 'drawPic')) { F.put('if self.drawPic(ctx, t, game) != false: return'); F.names.add('ctx'); }
    if (a.kind === 'get') { F.ind = 2; body(F, sc, a.fn); out += `var ${a.k}:\n\tget:\n${F.lines.join('\n')}\n\n`; return; }
    const pic = F.lines.length; if (pic) F.names.clear();
    const [ps, first] = params(F, sc, a.fn.params, a.k === 'constructor' ? 0 : a.k === 'drawPic' ? 3 : arity[a.k] || 0, a.fn.body);
    if (pic) F.lines[0] = `\tif self.drawPic(${ps.slice(0, 3).concat(['null', 'null', 'null']).slice(0, 3).join(', ')}) != false: return`;
    first.forEach(f => f()); body(F, sc, a.fn); const pl = ps.map(p => p + ' = null').join(', '), hook = name === 'Game' && EXTRA.hooks.includes(a.k);
    out += `${a.st ? 'static ' : ''}func ${nm}${hook ? '_base' : ''}(${pl}):\n${F.lines.join('\n') || '\tpass'}\n\n`;
    if (hook) out += `func ${nm}(${pl}):\n\tvar r = self.${nm}_base(${ps.join(', ')})\n\tif hooks.has("${nm}"): G.c(hooks["${nm}"], [${ps.join(', ')}])\n\treturn r\n\n`; });
  fs.writeFileSync(OUT + name.toLowerCase() + '.gd', out);
});
for (const m of mods) guard(() => {
  let out = HEAD + `class_name ${m.cls}\nextends RefCounted\n\n` + m.statics.map(s => `static var ${s}\n`).join('') + '\n';
  const F = new Fn(m, null, null); F.put('pass');
  for (const s of m.setup) guard(() => { const n = s.stmt || s.node || s.destr; if (!n) { F.put(`${s.set} = null`); return; } m.vars = m.scopeAt(n.start); const sc = new Scope(null, F); sc.self = s.self || undefined;
    if (s.set) F.put(`${s.set} = ${E(F, sc, s.node)}`); else if (s.destr) { const t = C.temp(F); F.put(`var ${t} = ${E(F, sc, s.destr.init)}`); destruct(F, sc, s.destr.id, t, null, false); } else S_(F, sc, s.stmt, s.stmt); });
  out += `static func setup():\n${F.lines.join('\n')}\n\n`;
  for (const j of jobs) if (j.mod === m) guard(() => { const k = m.cls + '.' + j.name; if (NATIVE[k]) { used.add(k); out += NATIVE[k] + '\n'; return; } out += writeFn(m, j.name, j.node, j.self) + '\n'; });
  fs.writeFileSync(OUT + m.cls.toLowerCase() + '.gd', out);
});
for (const k in NATIVE) if (!used.has(k)) { bad++; console.log('  hand-written part not used: ' + k); }
console.log(bad ? `${bad} problems` : `converted ${jobs.length} functions and ${Object.keys(classes).length} classes`); process.exitCode = bad ? 1 : 0;
