# Made by tools/convert.js from the game code. Change the game there, not here.
class_name Neon
extends RefCounted

static var P
static var B
static var Y
static var G_
static var S
static var nightSky
static var tubes

static func setup():
	pass
	CONFIG.RUSH = {"time": 30.0, "pay": 1.5}
	CONFIG.GULL = {"fromLevel": 2.0, "first": [16.0, 30.0], "every": [24.0, 40.0], "flight": 4.0, "reward": 5.0}
	P = "#ff3fa8"
	B = "#35e6ff"
	Y = "#ffe14d"
	G_ = "#5dff8a"
	S = 1.5
	nightSky = null
	tubes = null

static func tube(c = null, path = null, col = null, w = null):
	if w == null: w = 3.0
	c.lineJoin = "round"
	c.lineCap = c.lineJoin
	for _t1 in [[6.0, 0.1], [4.0, 0.16], [2.4, 0.35], [1.3, 1.0]]:
		var k = G.at(_t1, 0)
		var a = G.at(_t1, 1)
		c.beginPath()
		G.c(path, [c])
		c.globalAlpha = a
		c.lineWidth = (w * k)
		c.strokeStyle = col
		c.stroke()
	c.beginPath()
	G.c(path, [c])
	c.globalAlpha = 0.9
	c.lineWidth = (w * 0.45)
	c.strokeStyle = "#ffffff"
	c.stroke()
	c.globalAlpha = 1.0

static func text(c = null, s = null, x = null, y = null, size = null, col = null, _p1 = null, _p2 = null, _p3 = null):
	c.font = (G.s(size) + "px \"Lilita One\", \"Trebuchet MS\", sans-serif")
	c.textAlign = "center"
	c.textBaseline = "middle"
	c.lineJoin = "round"
	for _t4 in [[14.0, 0.12], [9.0, 0.2], [5.0, 0.45]]:
		var w = G.at(_t4, 0)
		var a = G.at(_t4, 1)
		c.globalAlpha = a
		c.lineWidth = w
		c.strokeStyle = col
		c.strokeText(s, x, y)
	c.globalAlpha = 1.0
	c.lineWidth = 2.5
	c.strokeStyle = col
	c.strokeText(s, x, y)
	c.fillStyle = "#ffffff"
	c.fillText(s, x, y)

static func sheet(_h = null, _f = null):
	return null

static func paintSky(_im = null):
	return Sprites.img("night_sky")

static func paintTubes():
	return Sprites.img("night_tubes")

static func strip(ctx = null, k = null, f = null):
	ctx.save()
	ctx.globalAlpha = k
	G.c(f, [])
	ctx.restore()

static func sky(ctx = null, t = null, dusk = null, night = null):
	var _t1 = func():
		return paintedSky(ctx, t, dusk, night)
	CONFIG.cover(ctx, 150.0, _t1)

static func paintedSky(ctx = null, t = null, dusk = null, night = null):
	var W = CONFIG.W
	var H = 258.0
	if (dusk > 0.0):
		var _t1 = func():
			ctx.globalCompositeOperation = "multiply"
			ctx.fillStyle = SkinArt.lin(ctx, 0.0, 0.0, 0.0, H, [[0.0, "#ff9a86"], [0.45, "#ffb45e"], [1.0, "#ffcf9a"]])
			ctx.fillRect(0.0, 0.0, W, H)
		strip(ctx, (dusk * (1.0 - night)), _t1)
	if (night <= 0.0):
		return
	var im = Sprites.img("beach")
	if ((not G.t(nightSky)) and G.t(im)):
		nightSky = paintSky(im)
	var _t2 = func():
		if G.t(nightSky):
			ctx.drawImage(nightSky, 0.0, 0.0, W, H)
		else:
			ctx.fillStyle = "rgba(50,30,130,.7)"
			ctx.fillRect(0.0, 0.0, W, H)
	strip(ctx, night, _t2)
	var _t4 = func():
		ctx.fillStyle = "#ffffff"
		for i in range(0, G.up(40.0)):
			ctx.globalAlpha = (night * (0.4 + (0.6 * abs(sin(((t * 1.5) + (i * 2.1)))))))
			ctx.fillRect(fmod((i * 137.5), W), (50.0 + fmod((i * 23.0), 52.0)), 2.0, 2.0)
		var _t3 = func(col, i_2):
			for j in range(0, G.up(5.0)):
				ctx.globalAlpha = ((night * 0.4) * (0.6 + (0.4 * sin((((t * 3.0) + i_2) + j)))))
				ctx.fillStyle = col
				var w = (46.0 - (j * 6.0))
				ctx.fillRect((((210.0 + (i_2 * 180.0)) - (w / 2.0)) + (sin(((t * 2.0) + j)) * 5.0)), (118.0 + (j * 9.0)), w, 3.0)
		G.forEach([P, B, Y, G_], _t3)
	strip(ctx, night, _t4)

static func sunset(ctx = null, k = null):
	if (k > 0.0):
		var _t1 = func():
			var V = CONFIG.VIEW
			ctx.globalCompositeOperation = "multiply"
			ctx.fillStyle = SkinArt.lin(ctx, 0.0, 252.0, 0.0, CONFIG.H, [[0.0, "#ffb878"], [1.0, "#ffd2a0"]])
			ctx.fillRect((-V.get("x")), 252.0, (CONFIG.W + (2.0 * V.get("x"))), ((CONFIG.H - 252.0) + V.get("y")))
		strip(ctx, (k * 0.6), _t1)

static func glow(ctx = null, t = null, night = null):
	if (night <= 0.0):
		return
	if (not G.t(tubes)):
		tubes = paintTubes()
	var W = CONFIG.W
	var V = CONFIG.VIEW
	var FW = (W + (2.0 * V.get("x")))
	var _t1 = func():
		ctx.fillStyle = "rgba(58,28,140,.24)"
		ctx.fillRect((-V.get("x")), 252.0, FW, ((CONFIG.H - 252.0) + V.get("y")))
	strip(ctx, night, _t1)
	var _t2 = func():
		ctx.drawImage(tubes, 0.0, 0.0, (W * S), (30.0 * S), (-V.get("x")), 236.0, FW, 30.0)
		ctx.drawImage(tubes, 0.0, (30.0 * S), (W * S), (30.0 * S), (-V.get("x")), 363.0, FW, 30.0)
	strip(ctx, (night * (0.92 + (0.08 * sin((t * 9.0))))), _t2)

static func bulbs(ctx = null, t = null, night = null):
	if (night <= 0.0):
		return
	var W = CONFIG.W
	var out = ceil((CONFIG.VIEW.get("x") / 40.0))
	var _t2 = func():
		var _t1 = func(x = null):
			return (53.0 + (8.0 * abs(sin((((x / float(W)) * PI) * 4.0)))))
		var y = _t1
		ctx.beginPath()
		var x_2 = ((-out) * 40.0)
		while (x_2 <= (W + (out * 40.0))):
			ctx.lineTo(x_2, y.call(x_2))
			# next
			x_2 += 20.0
		ctx.lineWidth = 2.0
		ctx.strokeStyle = "#2a1650"
		ctx.stroke()
		var i = (-out)
		while (i < (24.0 + out)):
			var x_3 = (20.0 + (i * 40.0))
			if (abs((x_3 - (W / 2.0))) < 112.0):
				i += 1.0
				continue
			var col = G.i([P, B, Y, G_], fmod((i + 40.0), 4.0))
			var on = (0.65 + (0.35 * sin(((t * 5.0) + (i * 1.6)))))
			ctx.globalAlpha = ((night * on) * 0.35)
			Art.circle(ctx, x_3, (y.call(x_3) + 5.0), 10.0, col)
			ctx.globalAlpha = night
			Art.circle(ctx, x_3, (y.call(x_3) + 5.0), 4.0, col, "#ffffff", 1.0)
			# next
			i += 1.0
		Art.rr(ctx, ((W / 2.0) - 100.0), 47.0, 200.0, 20.0, 10.0)
		ctx.fillStyle = "rgba(34,14,74,.92)"
		ctx.fill()
		ctx.lineWidth = 2.0
		ctx.strokeStyle = B
		ctx.stroke()
		text(ctx, ("NEON RUSH  +" + G.s(floor(((CONFIG.RUSH.get("pay") - 1.0) * 100.0) + 0.5)) + "% PAY"), (W / 2.0), 57.5, 13.5, P)
	strip(ctx, night, _t2)

