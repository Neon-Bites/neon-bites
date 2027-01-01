class_name Canvas
extends RefCounted
## Drawing layer: the same commands the game code uses (paths, gradients, text, pictures), sent straight to Godot's renderer.

class Grad:
	var radial := false
	var a := Vector2.ZERO
	var b := Vector2.ZERO
	var r := 1.0
	var r0 := 0.0
	var stops := []
	func addColorStop(o, c): stops.append([float(o), c])

const N := 128
static var _cols := {}
static var _texs := {}
static var _unit := {}
static var _fan := {}
static var _width := {}
static var lilita: Font
static var fredoka: Font

var fillStyle = "#000000"
var strokeStyle = "#000000"
var lineWidth = 1.0
var lineCap = "butt"
var lineJoin = "miter"
var globalAlpha = 1.0
var globalCompositeOperation = "source-over"
var shadowColor = "#00000000"
var shadowBlur = 0.0
var shadowOffsetY = 0.0
var font = "16px"
var textAlign = "left"
var textBaseline = "alphabetic"
var filter = ""

## Every shape, picture and word is a Godot canvas item that is kept from frame to frame. Drawing the same thing again only
## places it (transform, fade, order); it is rebuilt only when its look changes. That keeps phones fast.
class Item:
	var rid: RID
	var x := Transform2D.IDENTITY
	var a := 1.0
	var at := -1
	var on := true
	var stamp := 0
class Look:
	var stamp := 0
	var n := 0
	var items: Array[Item] = []

var _root: RID
var _looks := {}            # what it looks like -> its items
var _free: Array[RID] = []
var _loose: Array[RID] = [] # rebuilt every frame: small moving rectangles and clipped shapes
var _loose_n := 0
var _loose_on := false
var _now := 1
var _seen: Array[Item] = []
var _last: Array[Item] = []
var _order := 0
var _ci: RID
var _mats := {}
var _x := Transform2D.IDENTITY
var _st := []
var _subs: Array = []       # finished parts of the path: [points, closed, convex]
var _p := PackedVector2Array()
var _px := Transform2D.IDENTITY   # where the path's own coordinates are
var _new := true
var _closed := false
var _convex := false
var _bends := false         # has corners made with lineTo
var _clip = null            # on-screen outline, or null
var built := 0

func _init(root: RID):
	_root = root
	for m in [["multiply", CanvasItemMaterial.BLEND_MODE_MUL], ["lighter", CanvasItemMaterial.BLEND_MODE_ADD]]:
		var k := CanvasItemMaterial.new(); k.blend_mode = m[1]; _mats[m[0]] = k

func begin(x: Transform2D):
	_last = _seen; _seen = []; _now += 1; _order = 0; built = 0
	for i in _loose_n: RenderingServer.canvas_item_clear(_loose[i])
	_loose_n = 0; _loose_on = false
	if _now % 90 == 0: _tidy()
	_x = x; _px = x; _st.clear(); _clip = null; _subs = []; _p = PackedVector2Array(); _new = true; globalAlpha = 1.0; globalCompositeOperation = "source-over"; shadowBlur = 0.0; shadowOffsetY = 0.0; lineCap = "butt"
	if _texs.size() > 500: _texs.clear(); _quick.clear()
	if _cols.size() > 4000: _cols.clear()
## after drawing: hide what was on screen a frame ago but was not drawn again, so nothing old is ever shown
func finish():
	for i in _last: if i.stamp != _now and i.on: i.on = false; RenderingServer.canvas_item_set_visible(i.rid, false)
	_last = []
func _tidy():
	for k in _looks.keys():
		var l: Look = _looks[k]
		if _now - l.stamp > 60:
			for i in l.items: RenderingServer.canvas_item_clear(i.rid); RenderingServer.canvas_item_set_visible(i.rid, false); i.stamp = -1; _free.append(i.rid)
			_looks.erase(k)
func _make() -> RID:
	if _free.size(): var f: RID = _free.pop_back(); RenderingServer.canvas_item_set_visible(f, true); return f
	var q := RenderingServer.canvas_item_create(); RenderingServer.canvas_item_set_parent(q, _root); RenderingServer.canvas_item_set_default_texture_filter(q, RenderingServer.CANVAS_ITEM_TEXTURE_FILTER_LINEAR_WITH_MIPMAPS); return q
## put the thing with this look on screen. true = it is new: draw it into _ci now
func _op(k: Vector4i, x: Transform2D, a: float) -> bool:
	_loose_on = false
	if globalCompositeOperation != "source-over": k.w += 1 if globalCompositeOperation == "multiply" else 2
	var l: Look = _looks.get(k)
	if l == null: l = Look.new(); _looks[k] = l
	if l.stamp != _now: l.stamp = _now; l.n = 0
	var i: Item; var fresh := l.n == l.items.size()
	if fresh:
		i = Item.new(); i.rid = _make(); l.items.append(i); built += 1
		RenderingServer.canvas_item_set_material(i.rid, _mats[globalCompositeOperation].get_rid() if _mats.has(globalCompositeOperation) else RID())
		i.x = x; RenderingServer.canvas_item_set_transform(i.rid, x); i.a = a; RenderingServer.canvas_item_set_modulate(i.rid, Color(1, 1, 1, a))
	else:
		i = l.items[l.n]
		if not i.on: i.on = true; RenderingServer.canvas_item_set_visible(i.rid, true)
		if i.x != x: i.x = x; RenderingServer.canvas_item_set_transform(i.rid, x)
		if i.a != a: i.a = a; RenderingServer.canvas_item_set_modulate(i.rid, Color(1, 1, 1, a))
	l.n += 1; i.stamp = _now; _seen.append(i)
	if i.at != _order: i.at = _order; RenderingServer.canvas_item_set_draw_index(i.rid, _order)
	_order += 1; _ci = i.rid; return fresh
func _open_loose():
	if _loose_on: return
	if _loose_n == _loose.size():
		var q := _make(); _loose.append(q)          # may be a used one: back to plain
		RenderingServer.canvas_item_set_transform(q, Transform2D.IDENTITY); RenderingServer.canvas_item_set_modulate(q, Color.WHITE)
	_ci = _loose[_loose_n]; _loose_n += 1; _loose_on = globalCompositeOperation == "source-over"
	RenderingServer.canvas_item_set_material(_ci, _mats[globalCompositeOperation].get_rid() if _mats.has(globalCompositeOperation) else RID())
	RenderingServer.canvas_item_set_draw_index(_ci, _order); _order += 1
func free_items():
	for k in _looks: for i in _looks[k].items: RenderingServer.free_rid(i.rid)
	for q in _loose + _free: RenderingServer.free_rid(q)
	_looks.clear(); _loose.clear(); _free.clear()

func save(): _st.append([_x, fillStyle, strokeStyle, lineWidth, lineCap, lineJoin, globalAlpha, globalCompositeOperation, shadowColor, shadowBlur, shadowOffsetY, font, textAlign, textBaseline, _clip])
func restore():
	if _st.is_empty(): return
	var s: Array = _st.pop_back()
	_x = s[0]; fillStyle = s[1]; strokeStyle = s[2]; lineWidth = s[3]; lineCap = s[4]; lineJoin = s[5]; globalAlpha = s[6]; globalCompositeOperation = s[7]
	shadowColor = s[8]; shadowBlur = s[9]; shadowOffsetY = s[10]; font = s[11]; textAlign = s[12]; textBaseline = s[13]; _clip = s[14]
func translate(x, y): _x = _x.translated_local(Vector2(x, y))
func scale(x, y): _x = _x.scaled_local(Vector2(x, y))
func rotate(a): _x = _x.rotated_local(a)
## shapes are built close to their on-screen size, in steps, so a pulsing button does not need rebuilding
static func _size(x: Transform2D) -> float: return pow(2.0, roundf(log(maxf(sqrt(absf(x.determinant())), 0.01)) * 2.8854) / 2.0)

# ---------- colours ----------
static func col(c) -> Color:
	var q = _cols.get(c)
	if q != null: return q
	var k := Color.BLACK; var s: String = c
	if s.begins_with("rgb"):
		var v := s.substr(s.find("(") + 1).trim_suffix(")").split(",")
		k = Color(float(v[0]) / 255.0, float(v[1]) / 255.0, float(v[2]) / 255.0, clampf(float(v[3]), 0.0, 1.0) if v.size() > 3 else 1.0)
	else: k = Color.html(s)
	_cols[c] = k; return k
func createLinearGradient(x0, y0, x1, y1): var g := Grad.new(); g.a = Vector2(x0, y0); g.b = Vector2(x1, y1); return g
func createRadialGradient(_x0, _y0, r0, x, y, r): var g := Grad.new(); g.radial = true; g.a = Vector2(x, y); g.r = r; g.r0 = r0; return g
## the gradient as a small texture; fading ones share a texture and fade through the shape's own colour
func _tex(g: Grad, alpha: float) -> Array:
	if globalCompositeOperation != "multiply":
		var h := g.stops.hash() * 2 + int(g.radial); var f = _quick.get(h)
		if f == null:
			if _quick.size() > 3000: _quick.clear()
			f = _slow_tex(g, 1.0); _quick[h] = f
		return [f[0], f[1] * alpha]
	return _slow_tex(g, alpha)
static var _quick := {}
func _slow_tex(g: Grad, alpha: float) -> Array:
	var top := 0.004; var key := "r" if g.radial else "l"; var cs := []
	for s in g.stops: var c := col(s[1]); cs.append(c); top = maxf(top, c.a)
	var mul: bool = globalCompositeOperation == "multiply"
	if mul: top = 1.0; key = "m" + str(roundi(alpha * 40.0))
	if g.radial: key += str(snappedf(g.r0 / g.r, 0.01))
	for i in cs.size():
		var c: Color = cs[i]; c.a = snappedf(c.a / top, 0.02)
		if mul: c = Color.WHITE.lerp(Color(c, 1.0), roundf(alpha * 40.0) / 40.0)
		cs[i] = c; key += str(snappedf(g.stops[i][0], 0.01)) + c.to_html()
	var q = _texs.get(key)
	if q == null:
		var gr := Gradient.new(); var off := PackedFloat32Array(); var cc := PackedColorArray()
		for i in cs.size(): off.append(lerpf(g.r0 / g.r, 1.0, g.stops[i][0]) if g.radial else g.stops[i][0]); cc.append(cs[i])
		gr.offsets = off; gr.colors = cc
		var gt := GradientTexture2D.new(); gt.gradient = gr
		if g.radial: gt.width = 96; gt.height = 96; gt.fill = GradientTexture2D.FILL_RADIAL; gt.fill_from = Vector2(0.5, 0.5); gt.fill_to = Vector2(1.0, 0.5)
		else: gt.width = N; gt.height = 1; gt.fill_to = Vector2(1.0, 0.0)
		q = ImageTexture.create_from_image(gt.get_image()); _texs[key] = q
	return [q, 1.0 if mul else top * alpha]

# ---------- paths ----------
func beginPath(): _subs = []; _p = PackedVector2Array(); _closed = false; _convex = false; _bends = false; _new = true
func _end():
	if _p.size() > 0: _subs.append([_p, _closed, _convex])
	_p = PackedVector2Array(); _closed = false; _convex = false
func _at(x, y) -> Vector2:         # into the path's own coordinates
	if _new: _px = _x; _new = false; return Vector2(x, y)
	return Vector2(x, y) if _x == _px else _px.affine_inverse() * (_x * Vector2(x, y))
func moveTo(x, y): _end(); _p.append(_at(x, y))
func lineTo(x, y):
	_bends = true
	if _closed: var f := _p[0]; _end(); _p.append(f)
	var q := _at(x, y); var n := _p.size()
	if n == 0 or _p[n - 1].distance_squared_to(q) > 0.0001: _p.append(q)
func closePath():
	if _p.size() > 2 and _p[0].distance_squared_to(_p[_p.size() - 1]) < 0.003: _p.remove_at(_p.size() - 1)
	_closed = true
func quadraticCurveTo(cx, cy, x, y):
	var c := _at(cx, cy); var b := _at(x, y)
	if _p.is_empty(): _p.append(c)
	var a := _p[_p.size() - 1]; var n := clampi(int(sqrt((a.distance_to(c) + c.distance_to(b)) * _px.x.length()) * 0.8), 3, 18)
	for i in range(1, n + 1): var t := float(i) / n; _p.append(a.lerp(c, t).lerp(c.lerp(b, t), t))
func bezierCurveTo(cx, cy, dx, dy, x, y):
	var c := _at(cx, cy); var d := _at(dx, dy); var b := _at(x, y)
	if _p.is_empty(): _p.append(c)
	var a := _p[_p.size() - 1]; var n := clampi(int(sqrt((a.distance_to(c) + c.distance_to(d) + d.distance_to(b)) * _px.x.length()) * 0.8), 4, 22)
	for i in range(1, n + 1): _p.append(a.bezier_interpolate(c, d, b, float(i) / n))
static func _arc(a0: float, a1: float, n: int) -> PackedVector2Array:
	var k := Vector3(a0, a1, n); var q = _unit.get(k)
	if q == null:
		q = PackedVector2Array(); var full := absf(a1 - a0) >= TAU - 0.0001
		for i in (n if full else n + 1): q.append(Vector2.from_angle(a0 + (a1 - a0) * i / n))
		if _unit.size() > 1500: _unit.clear()
		_unit[k] = q
	return q
func arc(x, y, r, a0, a1, ccw = false): ellipse(x, y, r, r, 0.0, a0, a1, ccw)
func ellipse(x, y, rx, ry, rot, a0, a1, ccw = false):
	var full: bool = absf(a1 - a0) >= TAU - 0.0001
	if full: a1 = a0 + TAU
	elif ccw and a1 > a0: a1 -= TAU
	elif not ccw and a1 < a0: a1 += TAU
	var o := Vector2(x, y); var s := _size(_x)
	if _new and full: _px = _x.translated_local(o); _new = false; o = Vector2.ZERO      # a circle is the same shape wherever it is
	elif _new: _px = _x; _new = false
	var n := clampi(int(sqrt(maxf(maxf(rx, ry) * s, 0.5)) * 5.0 * absf(a1 - a0) / TAU) + 2, 3, 72)
	var t := Transform2D(rot, Vector2(maxf(rx, 0.001), maxf(ry, 0.001)), 0.0, o)
	if o != Vector2.ZERO and _px != _x: t = _px.affine_inverse() * _x * t
	var pts: PackedVector2Array = t * _arc(a0, a1, n)
	if full: _end(); _p = pts; _closed = true; _convex = true
	elif _p.is_empty(): _p = pts; _convex = true
	else: _p.append_array(pts); _convex = false
func rect(x, y, w, h): roundRect(x, y, w, h, 0.0)
static var _boxes := {}
func roundRect(x, y, w, h, r):
	var o := Vector2(x, y); var first := _new; var sc := _size(_x); var k := Vector4(w, h, r, sc); var q = _boxes.get(k)
	if first: _px = _x.translated_local(o); _new = false
	else: _end()
	_closed = true; _convex = true
	if q == null:
		var rr := minf(float(r), minf(absf(w), absf(h)) / 2.0)
		if rr < 0.05: q = PackedVector2Array([Vector2.ZERO, Vector2(w, 0), Vector2(w, h), Vector2(0, h)])
		else:
			var n := clampi(int(sqrt(rr * sc) * 1.4) + 1, 2, 14); var i := 0; var v := Vector2(rr, rr); var a := PackedVector2Array(); q = PackedVector2Array()
			for at: Vector2 in [Vector2(rr, rr), Vector2(w - rr, rr), Vector2(w - rr, h - rr), Vector2(rr, h - rr)]:
				a.append_array(Transform2D(0.0, v, 0.0, at) * _arc(PI + i * PI / 2, PI * 1.5 + i * PI / 2, n)); i += 1
			for b in a: if q.is_empty() or q[q.size() - 1].distance_squared_to(b) > 0.0004: q.append(b)      # pills: no point twice
			if q[0].distance_squared_to(q[q.size() - 1]) < 0.0004: q.remove_at(q.size() - 1)
		if _boxes.size() > 1500: _boxes.clear()
		_boxes[k] = q
	_p = q if first else (_px.affine_inverse() * _x).translated_local(o) * (q as PackedVector2Array)
func clip():
	_end(); if _subs.is_empty(): return
	var c: PackedVector2Array = _px * (_subs[0][0] as PackedVector2Array)
	_clip = c if _clip == null else _first(Geometry2D.intersect_polygons(c, _clip))
func _first(a: Array) -> PackedVector2Array: return a[0] if a.size() > 0 else PackedVector2Array()

# ---------- filling ----------
static func fan(n: int) -> PackedInt32Array:
	var q = _fan.get(n)
	if q == null:
		q = PackedInt32Array()
		for i in range(1, n - 1): q.append(0); q.append(i); q.append(i + 1)
		_fan[n] = q
	return q
## [colour, texture or null, drawing coordinates -> texture]. `to` takes drawing coordinates to the ones the gradient was given in
func _style(s, to: Transform2D, a: float) -> Array:
	if s is Grad:
		var q := _tex(s, a); var m: Transform2D
		if s.radial: m = Transform2D(Vector2(0.5 / s.r, 0), Vector2(0, 0.5 / s.r), Vector2(0.5, 0.5) - s.a * 0.5 / s.r)
		else:
			var d: Vector2 = s.b - s.a; var l := maxf(d.length_squared(), 0.0001); var k := (N - 1.0) / N
			m = Transform2D(Vector2(d.x / l * k, 0), Vector2(d.y / l * k, 0), Vector2(-s.a.dot(d) / l * k + 0.5 / N, 0.5))
		return [Color(1, 1, 1, q[1]), q[0], m * to]
	var c := col(s)
	if globalCompositeOperation == "multiply": return [Color.WHITE.lerp(Color(c, 1.0), c.a * a), null]
	c.a *= a; return [c, null]
## a number for how a colour or gradient looks on this shape
func _look(s) -> int:
	if s is Grad:
		var a: Vector2 = s.a; var b: Vector2 = s.b
		if _px != _x: var t := _px.affine_inverse() * _x; a = t * a; b = t * b
		return [s.stops, a.snapped(Vector2(0.02, 0.02)), b.snapped(Vector2(0.02, 0.02)), s.r, s.r0].hash()
	return hash(s)
func _poly(pts: PackedVector2Array, convex: bool, st: Array):
	var n := pts.size()
	if n < 3: return
	var idx := fan(n) if convex or n == 3 else Geometry2D.triangulate_polygon(pts)
	if idx.is_empty(): idx = fan(n)
	if st[1] == null: RenderingServer.canvas_item_add_triangle_array(_ci, idx, pts, PackedColorArray([st[0]]))
	else: RenderingServer.canvas_item_add_triangle_array(_ci, idx, pts, PackedColorArray([st[0]]), st[2] * pts, PackedInt32Array(), PackedFloat32Array(), st[1].get_rid())
func _shape() -> int:
	if _subs.is_empty(): return hash(_p)
	return [_subs, _p, _closed].hash()
func _parts() -> Array:
	var l := _subs.duplicate(); if _p.size() > 0: l.append([_p, _closed, _convex])
	return l
func fill(rule = null):
	if rule == "evenodd": _holes(_parts()); return
	if _clip != null:
		_open_loose(); _loose_on = false; var sc := _style(fillStyle, _x.affine_inverse(), globalAlpha)
		for s in _parts(): if s[0].size() > 2: for q in Geometry2D.intersect_polygons(_px * (s[0] as PackedVector2Array), _clip): _poly(q, false, sc)
		return
	if globalAlpha < 0.003 or (_p.size() < 3 and _subs.is_empty()): return
	var z := _size(_px); var mul: bool = globalCompositeOperation == "multiply"; var sh: bool = shadowBlur > 0.0
	var k := Vector4i(_shape(), _look(fillStyle), hash(Vector4(z, shadowBlur, shadowOffsetY, globalAlpha if mul else 1.0)) + (hash(shadowColor) if sh else 0), 0)
	if not _op(k, _px.scaled_local(Vector2(1.0 / z, 1.0 / z)), 1.0 if mul else float(globalAlpha)): return
	var up := Transform2D(0.0, Vector2(z, z), 0.0, Vector2.ZERO); var st := _style(fillStyle, _x.affine_inverse() * _px * up.affine_inverse(), globalAlpha if mul else 1.0)
	for s in _parts():
		var pts: PackedVector2Array = up * (s[0] as PackedVector2Array)
		if pts.size() < 3: continue
		if sh: _soft(pts, z)
		if st[0].a <= 0.002: continue
		_poly(pts, s[2], st)
		if st[1] == null and st[0].a > 0.3: pts.append(pts[0]); RenderingServer.canvas_item_add_polyline(_ci, pts, PackedColorArray([Color(st[0], st[0].a * 0.6)]), 0.6, true)
## a big shape with rectangles cut out
func _holes(list: Array):
	_open_loose(); _loose_on = false; var xs := []; var ys := []; var st := _style(fillStyle, _x.affine_inverse(), globalAlpha); var rs := []
	for s in list:
		var pts: PackedVector2Array = _px * (s[0] as PackedVector2Array); var r := Rect2(pts[0], Vector2.ZERO)
		for v in pts: r = r.expand(v)
		rs.append(r); xs.append(r.position.x); xs.append(r.end.x); ys.append(r.position.y); ys.append(r.end.y)
	xs.sort(); ys.sort()
	for j in ys.size() - 1: for i in xs.size() - 1:
		var q := Rect2(xs[i], ys[j], xs[i + 1] - xs[i], ys[j + 1] - ys[j])
		if q.size.x < 0.01 or q.size.y < 0.01: continue
		var hit := false; var first := true
		for r in rs:
			if first: hit = r.has_point(q.get_center()); first = false
			elif r.has_point(q.get_center()): hit = false
		if hit: RenderingServer.canvas_item_add_rect(_ci, q, st[0])
func _soft(pts: PackedVector2Array, k: float):
	var n := pts.size(); var c := col(shadowColor)
	if n < 3 or c.a < 0.01: return
	var b: float = shadowBlur * k * 0.62; var dy := Vector2(0, shadowOffsetY * k); var area := 0.0
	for i in n: area += pts[i].cross(pts[(i + 1) % n])
	var sg := 1.0 if area > 0.0 else -1.0; var v := PackedVector2Array(); var cs := PackedColorArray(); var idx := PackedInt32Array(); v.resize(n * 2); cs.resize(n * 2); var z := Color(c, 0.0)
	for i in n:
		var a := pts[i - 1] if i > 0 else pts[n - 1]; var d := (pts[(i + 1) % n] - a).normalized(); var o := Vector2(d.y, -d.x) * sg
		v[i] = pts[i] + dy - o * b * 0.45; v[n + i] = pts[i] + dy + o * b; cs[i] = c; cs[n + i] = z
		var j := (i + 1) % n; idx.append_array([i, n + i, j, j, n + i, n + j])
	idx.append_array(fan(n)); RenderingServer.canvas_item_add_triangle_array(_ci, idx, v, cs)
func fillRect(x, y, w, h):
	if _clip == null and not fillStyle is Grad and absf(_x.x.y) < 0.0001 and globalCompositeOperation == "source-over":
		_open_loose(); RenderingServer.canvas_item_add_rect(_ci, Rect2(_x * Vector2(x, y), Vector2(w * _x.x.x, h * _x.y.y)).abs(), _style(fillStyle, _x, globalAlpha)[0]); return
	var a := [_subs, _p, _px, _new, _closed, _convex]; beginPath(); rect(x, y, w, h); var sh = shadowBlur; shadowBlur = 0.0; fill(); shadowBlur = sh
	_subs = a[0]; _p = a[1]; _px = a[2]; _new = a[3]; _closed = a[4]; _convex = a[5]
func stroke():
	var s1 = strokeStyle if not strokeStyle is Grad else strokeStyle.stops[0][1]; var c := col(s1)
	if c.a * globalAlpha <= 0.002 or (_p.is_empty() and _subs.is_empty()): return
	if _clip != null:
		_open_loose(); _loose_on = false; c.a *= globalAlpha
		for s in _parts():
			var e: PackedVector2Array = _px * (s[0] as PackedVector2Array); if s[1]: e.append(e[0])
			for q in Geometry2D.intersect_polyline_with_polygon(e, _clip): _line(q, false, maxf(lineWidth * _size(_px), 0.6), c)
		return
	var z := _size(_px); var k := Vector4i(_shape(), hash(s1), hash(Vector4(z, lineWidth, shadowBlur, (1 if lineCap == "round" else 0) + (2 if lineJoin == "round" else 0) + (4 if _closed else 0))), 8)
	if not _op(k, _px.scaled_local(Vector2(1.0 / z, 1.0 / z)), globalAlpha): return
	var w: float = maxf(lineWidth * z, 0.6); var up := Transform2D(0.0, Vector2(z, z), 0.0, Vector2.ZERO); var list := _parts()
	if shadowBlur > 0.0:
		for s in list: _line(up * (s[0] as PackedVector2Array), s[1], w + shadowBlur * z * 0.9, Color(c, c.a * 0.3))
	for s in list: _line(up * (s[0] as PackedVector2Array), s[1], w, c)
func _line(pts: PackedVector2Array, closed: bool, w: float, c: Color):
	var n := pts.size()
	if n == 0: return
	if n == 1 or (n == 2 and pts[0].distance_squared_to(pts[1]) < 0.3): _dot(pts[0], w, c); return
	var e := pts.duplicate()
	if closed: e.append(pts[0])
	RenderingServer.canvas_item_add_polyline(_ci, e, PackedColorArray([c]), w, true)
	if w > 2.5 and c.a > 0.97 and (lineCap == "round" or lineJoin == "round"):
		if not closed and lineCap == "round": _dot(e[0], w, c); _dot(e[e.size() - 1], w, c)
		if _bends: for i in range(0 if closed else 1, n if closed else n - 1):          # round corners
			var a := pts[i] - pts[i - 1]; var b := pts[(i + 1) % n] - pts[i]
			if absf(a.angle_to(b)) > 0.5: _dot(pts[i], w, c)
func _dot(at: Vector2, w: float, c: Color):
	var n := clampi(int(sqrt(w) * 4.0), 8, 32); var q := Transform2D(0.0, Vector2(w, w) * 0.5, 0.0, at) * _arc(0.0, TAU, n)
	RenderingServer.canvas_item_add_triangle_array(_ci, fan(q.size()), q, PackedColorArray([c]))
	q.append(q[0]); RenderingServer.canvas_item_add_polyline(_ci, q, PackedColorArray([Color(c, c.a * 0.6)]), 0.6, true)
func strokeRect(x, y, w, h): beginPath(); rect(x, y, w, h); stroke()

# ---------- pictures ----------
func drawImage(im, a, b, c = null, d = null, e = null, f = null, g = null, h = null):
	var src := Rect2(0, 0, im.width, im.height); var x = a; var y = b; var w = c; var hh = d
	if e != null: src = Rect2(a, b, c, d); x = e; y = f; w = g; hh = h
	elif c == null: w = im.width; hh = im.height
	if _clip == null:
		if globalAlpha < 0.003: return
		if _op(Vector4i(im.tex.get_instance_id() & 0x7fffffff, hash(src), 0, 16), _x.translated_local(Vector2(x, y)).scaled_local(Vector2(w / src.size.x, hh / src.size.y)), globalAlpha):          # only its place changes when it grows
			RenderingServer.canvas_item_add_texture_rect_region(_ci, Rect2(Vector2.ZERO, src.size), im.tex.get_rid(), src)
		return
	_open_loose(); _loose_on = false
	var pts := _x * PackedVector2Array([Vector2(x, y), Vector2(x + w, y), Vector2(x + w, y + hh), Vector2(x, y + hh)])
	var to := Transform2D(Vector2(src.size.x / w / im.width, 0), Vector2(0, src.size.y / hh / im.height), Vector2(src.position.x / im.width - x * src.size.x / w / im.width, src.position.y / im.height - y * src.size.y / hh / im.height)) * _x.affine_inverse()
	for q in Geometry2D.intersect_polygons(pts, _clip): _poly(q, false, [Color(1, 1, 1, globalAlpha), im.tex, to])
## a slanted band of light moving over a picture
func sweep(im, x, y, w, h, at):
	if im == null: return
	_open_loose(); _loose_on = false; var tl := 24.0; var v := PackedVector2Array(); var uv := PackedVector2Array(); var cs := PackedColorArray()
	for k in [[-30.0, 0.0], [0.0, 0.75 * globalAlpha], [30.0, 0.0]]:
		for q: Vector2 in [Vector2(at + k[0] + tl, y), Vector2(at + k[0] - tl, y + h)]: v.append(_x * q); uv.append(Vector2((q.x - x) / w, (q.y - y) / h)); cs.append(Color(1, 1, 1, k[1]))
	RenderingServer.canvas_item_add_triangle_array(_ci, PackedInt32Array([0, 1, 2, 2, 1, 3, 2, 3, 4, 4, 3, 5]), v, cs, uv, PackedInt32Array(), PackedFloat32Array(), im.tex.get_rid())
var _puff: Texture2D
func puff(x, y, r, c):
	if _puff == null: var g := Grad.new(); g.radial = true; g.stops = [[0.0, "#ffffffcc"], [0.5, "#ffffff77"], [1.0, "#ffffff00"]]; _puff = _tex(g, 1.0)[0]
	if _op(Vector4i(1, hash(c), 0, 24), _x.translated_local(Vector2(x - r, y - r)).scaled_local(Vector2(r, r) / 32.0), globalAlpha): RenderingServer.canvas_item_add_texture_rect(_ci, Rect2(0, 0, 64, 64), _puff.get_rid(), false, Color(col(c), 0.8))

# ---------- lettering ----------
static var _fonts := {}
static func _face(f: String) -> Array:       # [font, size]
	var q = _fonts.get(f)
	if q == null:
		var size := 16.0
		for w in f.split(" "): if w.ends_with("px"): size = float(w)
		q = [fredoka if "Fredoka" in f else lilita, size]; if _fonts.size() > 800: _fonts.clear()
		_fonts[f] = q
	return q
static func _w(f: Font, s: String) -> float:
	var k := s + ("a" if f == lilita else "b"); var q = _width.get(k)
	if q == null: q = f.get_string_size(s, HORIZONTAL_ALIGNMENT_LEFT, -1, 100).x / 100.0; if _width.size() > 3000: _width.clear()
	_width[k] = q; return q
func measureText(s): var f := _face(font); return {"width": _w(f[0], str(s)) * f[1]}
func _text(s, x, y, c: Color, outline: float):
	if c.a * globalAlpha <= 0.002: return
	s = str(s); var f := _face(font); var fo: Font = f[0]; var z := _size(_x); var px := maxi(1, roundi(f[1] * z)); var q: float = f[1] / px
	var w: float = _w(fo, s) * f[1]; x -= w / 2.0 if textAlign == "center" else w if textAlign == "right" else 0.0
	if textBaseline == "middle": y += (fo.get_ascent(100) - fo.get_descent(100)) / 200.0 * f[1] * (0.985 if fo == lilita else 1.0)
	var o := roundi(outline * z * OUT)
	if not _op(Vector4i(hash(s), c.to_rgba32() & 0x7fffffff, px * 1000 + o, 32 if fo == lilita else 40), _x * Transform2D(0.0, Vector2(q, q), 0.0, Vector2(x, y)), globalAlpha): return
	if outline > 0.0: fo.draw_string_outline(_ci, Vector2.ZERO, s, HORIZONTAL_ALIGNMENT_LEFT, -1, px, o, c)
	else: fo.draw_string(_ci, Vector2.ZERO, s, HORIZONTAL_ALIGNMENT_LEFT, -1, px, c)
const OUT := 2.0
func fillText(s, x, y): var c := col(fillStyle) if not fillStyle is Grad else col(fillStyle.stops[0][1]); _text(s, x, y, c, 0.0)
func strokeText(s, x, y): var c := col(strokeStyle); _text(s, x, y, c, lineWidth)
