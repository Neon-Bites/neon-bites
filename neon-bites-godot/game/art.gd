# Made by tools/convert.js from the game code. Change the game there, not here.
class_name Art
extends RefCounted

static var C
static var images
static var THEMES

static func setup():
	pass
	C = CONFIG.COLORS
	images = {}

static func loadSprites():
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

static func text(ctx = null, str_ = null, x = null, y = null, size = null, color = null, align = null, glow = null, weight = null):
	if align == null: align = "center"
	if glow == null: glow = 0.0
	if weight == null: weight = 800.0
	ctx.save()
	ctx.font = (G.s(weight) + " " + G.s(size) + "px \"Trebuchet MS\", \"Arial Rounded MT Bold\", system-ui, sans-serif")
	ctx.textAlign = align
	ctx.textBaseline = "middle"
	if G.t(glow):
		ctx.shadowColor = color
		ctx.shadowBlur = glow
	ctx.fillStyle = color
	ctx.fillText(str_, x, y)
	ctx.restore()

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

static func food(ctx = null, id = null, x = null, y = null, s = null, opts = null):
	if s == null: s = 1.0
	if opts == null: opts = {}
	var img = G.i(images, id)
	if G.t(img):
		var w = (90.0 * s)
		ctx.drawImage(img, (x - (w / 2.0)), (y - (w / 2.0)), w, w)
		return
	var C_2 = C
	ctx.save()
	ctx.translate(x, y)
	ctx.scale(s, s)
	var _t1 = id
	if _t1 == "patty":
		var col = ("#1b1210" if G.t(opts.get("burnt")) else lerpColor("#ff7b8a", "#7a3d1f", (opts.get("cook") if opts.get("cook") != null else 1.0)))
		ellipse(ctx, 0.0, 0.0, 38.0, 24.0, col, C_2.get("ink"), 4.0)
		if (((opts.get("cook") if opts.get("cook") != null else 1.0) > 0.5) and (not G.t(opts.get("burnt")))):
			ctx.strokeStyle = "#3a1a0c"
			ctx.lineWidth = 4.0
			for dx in [-16.0, 0.0, 16.0]:
				ctx.beginPath()
				ctx.moveTo((dx - 8.0), -10.0)
				ctx.lineTo((dx + 8.0), 10.0)
				ctx.stroke()
	elif _t1 == "bun":
		ellipse(ctx, 0.0, 10.0, 42.0, 14.0, "#e9a04f", C_2.get("ink"), 4.0)
	elif _t1 == "burger":
		var full = (opts.get("patty") != false)
		ellipse(ctx, 0.0, 22.0, 42.0, 13.0, "#e9a04f", C_2.get("ink"), 4.0)
		if G.t(full):
			ellipse(ctx, 0.0, 10.0, 44.0, 12.0, "#6b3418", C_2.get("ink"), 4.0)
			ctx.fillStyle = "#ffd23f"
			ctx.beginPath()
			ctx.moveTo(-36.0, 2.0)
			ctx.lineTo(36.0, 2.0)
			ctx.lineTo(22.0, 16.0)
			ctx.lineTo(8.0, 6.0)
			ctx.lineTo(-10.0, 18.0)
			ctx.closePath()
			ctx.fill()
			ellipse(ctx, 0.0, 0.0, 44.0, 7.0, "#39d65a", null)
			ctx.beginPath()
			ctx.ellipse(0.0, -4.0, 42.0, 30.0, 0.0, PI, 0.0)
			ctx.closePath()
			ctx.fillStyle = "#f2b05a"
			ctx.fill()
			ctx.lineWidth = 4.0
			ctx.strokeStyle = C_2.get("ink")
			ctx.stroke()
			ctx.fillStyle = "#fff6d6"
			for _t2 in [[-18.0, -18.0], [0.0, -26.0], [16.0, -16.0], [-4.0, -12.0], [26.0, -8.0]]:
				var sx = G.at(_t2, 0)
				var sy = G.at(_t2, 1)
				ctx.beginPath()
				ctx.ellipse(sx, sy, 3.0, 2.0, 0.4, 0.0, 7.0)
				ctx.fill()
	elif _t1 == "fries":
		var col_2 = ("#2a1a12" if G.t(opts.get("burnt")) else lerpColor("#fff2b0", "#ffb800", (opts.get("cook") if opts.get("cook") != null else 1.0)))
		for i in range(0, G.up(7.0)):
			ctx.save()
			ctx.translate((-24.0 + (i * 8.0)), -8.0)
			ctx.rotate(((i - 3.0) * 0.08))
			ctx.fillStyle = col_2
			ctx.strokeStyle = C_2.get("ink")
			ctx.lineWidth = 2.5
			ctx.fillRect(-4.0, -26.0, 8.0, 34.0)
			ctx.strokeRect(-4.0, -26.0, 8.0, 34.0)
			ctx.restore()
		if (not G.t(opts.get("basket"))):
			ctx.beginPath()
			ctx.moveTo(-32.0, -4.0)
			ctx.lineTo(32.0, -4.0)
			ctx.lineTo(24.0, 34.0)
			ctx.lineTo(-24.0, 34.0)
			ctx.closePath()
			ctx.fillStyle = C_2.get("pink")
			ctx.fill()
			ctx.lineWidth = 4.0
			ctx.strokeStyle = C_2.get("ink")
			ctx.stroke()
			Sprites.Art_text(ctx, "★", 0.0, 15.0, 22.0, C_2.get("yellow"))
			if G.t(opts.get("crispy")):
				Sprites.Art_text(ctx, "✦", 26.0, -30.0, 20.0, C_2.get("yellow"), "center", 10.0)
	elif _t1 == "ramen":
		ctx.strokeStyle = "#c98a5a"
		ctx.lineWidth = 5.0
		ctx.lineCap = "round"
		ctx.beginPath()
		ctx.moveTo(10.0, -10.0)
		ctx.lineTo(44.0, -46.0)
		ctx.moveTo(20.0, -6.0)
		ctx.lineTo(52.0, -38.0)
		ctx.stroke()
		ellipse(ctx, 0.0, -4.0, 44.0, 14.0, "#e8913a", C_2.get("ink"), 4.0)
		SkinArt.Art_noodles(ctx, -6.0, -4.0, 26.0, false)
		circle(ctx, 16.0, -8.0, 9.0, "#fff6e0", C_2.get("ink"), 2.0)
		circle(ctx, 16.0, -8.0, 4.5, "#ffb800")
		ctx.fillStyle = "#1f4a2c"
		ctx.fillRect(-36.0, -18.0, 12.0, 18.0)
		ctx.beginPath()
		ctx.moveTo(-44.0, -4.0)
		ctx.lineTo(44.0, -4.0)
		ctx.quadraticCurveTo(40.0, 34.0, 0.0, 34.0)
		ctx.quadraticCurveTo(-40.0, 34.0, -44.0, -4.0)
		ctx.fillStyle = C_2.get("pink")
		ctx.fill()
		ctx.lineWidth = 4.0
		ctx.strokeStyle = C_2.get("ink")
		ctx.stroke()
		ctx.strokeStyle = "#ffffff"
		ctx.lineWidth = 3.0
		ctx.beginPath()
		ctx.moveTo(-30.0, 14.0)
		ctx.lineTo(30.0, 14.0)
		ctx.stroke()
	elif _t1 == "soda":
		var fill = (opts.get("fill") if opts.get("fill") != null else 1.0)
		ctx.beginPath()
		ctx.moveTo(-24.0, -30.0)
		ctx.lineTo(24.0, -30.0)
		ctx.lineTo(18.0, 34.0)
		ctx.lineTo(-18.0, 34.0)
		ctx.closePath()
		ctx.fillStyle = "#ffffff30"
		ctx.fill()
		ctx.save()
		ctx.clip()
		ctx.fillStyle = C_2.get("cyan")
		ctx.fillRect(-30.0, (34.0 - (64.0 * fill)), 60.0, (64.0 * fill))
		ctx.restore()
		ctx.lineWidth = 4.0
		ctx.strokeStyle = C_2.get("ink")
		ctx.stroke()
		if (fill >= 1.0):
			rr(ctx, -27.0, -36.0, 54.0, 9.0, 4.0)
			ctx.fillStyle = C_2.get("pink")
			ctx.fill()
			ctx.stroke()
			ctx.strokeStyle = C_2.get("yellow")
			ctx.lineWidth = 5.0
			ctx.beginPath()
			ctx.moveTo(6.0, -36.0)
			ctx.lineTo(14.0, -56.0)
			ctx.stroke()
	ctx.restore()

static func noodles(ctx = null, x = null, y = null, r = null, soggy = null):
	ctx.save()
	ctx.strokeStyle = ("#d9cfa0" if G.t(soggy) else "#ffe680")
	ctx.lineWidth = 3.0
	for k in range(0, G.up(3.0)):
		ctx.beginPath()
		var i = 0.0
		while (i <= 12.0):
			var px = ((x - r) + (((2.0 * r) * i) / 12.0))
			var py = (((y - 6.0) + (k * 6.0)) + (sin(((i * 1.4) + k)) * 4.0))
			if G.t(i):
				ctx.lineTo(px, py)
			else:
				ctx.moveTo(px, py)
			# next
			i += 1.0
		ctx.stroke()
	ctx.restore()

static func person(ctx = null, x = null, y = null, look = null, mood = null, t = null, _p1 = null):
	var C_2 = C
	ctx.save()
	ctx.translate(x, y)
	ellipse(ctx, 0.0, 92.0, 46.0, 10.0, "#00000055")
	panel(ctx, -42.0, 26.0, 84.0, 70.0, 26.0, look.get("shirt"), C_2.get("ink"))
	ctx.lineWidth = 3.0
	ctx.strokeStyle = C_2.get("ink")
	ctx.stroke()
	circle(ctx, 0.0, -10.0, 40.0, look.get("skin"), C_2.get("ink"), 4.0)
	ctx.fillStyle = look.get("hair")
	ctx.beginPath()
	ctx.arc(0.0, -14.0, 41.0, (PI * 1.05), (PI * 1.95))
	ctx.closePath()
	ctx.fill()
	if G.t(look.get("cap")):
		panel(ctx, -40.0, -52.0, 80.0, 18.0, 8.0, look.get("cap"), C_2.get("ink"))
		panel(ctx, 10.0, -40.0, 46.0, 9.0, 4.0, look.get("cap"), C_2.get("ink"))
	var eyeY = -6.0
	ctx.fillStyle = C_2.get("ink")
	if (mood == "happy"):
		ctx.lineWidth = 4.0
		ctx.strokeStyle = C_2.get("ink")
		for ex in [-14.0, 14.0]:
			ctx.beginPath()
			ctx.arc(ex, (eyeY + 3.0), 6.0, (PI * 1.1), (PI * 1.9))
			ctx.stroke()
	else:
		for ex_2 in [-14.0, 14.0]:
			ctx.beginPath()
			ctx.arc(ex_2, eyeY, 5.0, 0.0, 7.0)
			ctx.fill()
		if (mood == "angry"):
			ctx.lineWidth = 4.0
			ctx.strokeStyle = C_2.get("ink")
			ctx.beginPath()
			ctx.moveTo(-22.0, -20.0)
			ctx.lineTo(-8.0, -14.0)
			ctx.moveTo(22.0, -20.0)
			ctx.lineTo(8.0, -14.0)
			ctx.stroke()
	ctx.lineWidth = 4.0
	ctx.strokeStyle = C_2.get("ink")
	ctx.beginPath()
	if (mood == "happy"):
		ctx.arc(0.0, 8.0, 11.0, (0.15 * PI), (0.85 * PI))
	else:
		if (mood == "ok"):
			ctx.moveTo(-8.0, 14.0)
			ctx.lineTo(8.0, 14.0)
		else:
			ctx.arc(0.0, 22.0, 9.0, (1.2 * PI), (1.8 * PI))
	ctx.stroke()
	if ((mood == "angry") and (sin((t * 12.0)) > 0.0)):
		Sprites.Art_text(ctx, "💢", 34.0, -44.0, 26.0, C_2.get("red"))
	ctx.restore()

