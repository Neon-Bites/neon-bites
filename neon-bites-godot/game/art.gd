# Made by tools/convert.js from the game code. Change the game there, not here.
class_name Art
extends RefCounted


static func setup():
	pass

static func rr(ctx = null, x = null, y = null, w = null, h = null, r = null):
	ctx.beginPath()
	if G.t(ctx.get("roundRect")):
		ctx.roundRect(x, y, w, h, r)
	else:
		ctx.rect(x, y, w, h)

static func panel(ctx = null, x = null, y = null, w = null, h = null, r = null, fill = null, stroke = null, glow = null):
	if glow == null: glow = 0.0
	ctx.save()
	if G.t(glow):
		ctx.shadowColor = stroke
		ctx.shadowBlur = glow
	rr(ctx, x, y, w, h, r)
	ctx.fillStyle = fill
	ctx.fill()
	if G.t(stroke):
		ctx.lineWidth = 3.0
		ctx.strokeStyle = stroke
		ctx.stroke()
	ctx.restore()

static func circle(ctx = null, x = null, y = null, r = null, fill = null, stroke = null, lw = null):
	if lw == null: lw = 3.0
	ctx.beginPath()
	ctx.arc(x, y, r, 0.0, (PI * 2.0))
	if G.t(fill):
		ctx.fillStyle = fill
		ctx.fill()
	if G.t(stroke):
		ctx.lineWidth = lw
		ctx.strokeStyle = stroke
		ctx.stroke()

static func ellipse(ctx = null, x = null, y = null, rx = null, ry = null, fill = null, stroke = null, lw = null):
	if lw == null: lw = 3.0
	ctx.beginPath()
	ctx.ellipse(x, y, rx, ry, 0.0, 0.0, (PI * 2.0))
	if G.t(fill):
		ctx.fillStyle = fill
		ctx.fill()
	if G.t(stroke):
		ctx.lineWidth = lw
		ctx.strokeStyle = stroke
		ctx.stroke()

static func lerpColor(a = null, b = null, t = null):
	var pa = G.hex(G.slice(a, 1.0))
	var pb = G.hex(G.slice(b, 1.0))
	var _t1 = func(s = null):
		return [(int((int(s) >> int(16.0))) & int(255.0)), (int((int(s) >> int(8.0))) & int(255.0)), (int(s) & int(255.0))]
	var ch = _t1
	var A = ch.call(pa)
	var B = ch.call(pb)
	var _t2 = func(v, i):
		return floor((v + ((G.i(B, i) - v) * t)) + 0.5)
	return ("rgb(" + G.s(G.join(G.map(A, _t2), ",")) + ")")

static func ring(ctx = null, x = null, y = null, r = null, p = null, color = null):
	ctx.save()
	ctx.lineWidth = 7.0
	ctx.lineCap = "round"
	ctx.strokeStyle = "#ffffff22"
	ctx.beginPath()
	ctx.arc(x, y, r, 0.0, (PI * 2.0))
	ctx.stroke()
	ctx.strokeStyle = color
	ctx.shadowColor = color
	ctx.shadowBlur = 10.0
	ctx.beginPath()
	ctx.arc(x, y, r, ((-PI) / 2.0), (((-PI) / 2.0) + ((PI * 2.0) * min(1.0, p))))
	ctx.stroke()
	ctx.restore()

