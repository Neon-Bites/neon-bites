# Made by tools/convert.js from the game code. Change the game there, not here.
class_name FX
extends RefCounted

static var parts
static var texts
static var shake
static var flash
static var flashColor
static var live

static func setup():
	pass
	parts = []
	texts = []
	shake = 0.0
	flash = 0.0
	flashColor = "#ff3b3b"
	live = 0.0

static func reset():
	parts = []
	texts = []
	shake = 0.0
	flash = 0.0

static func puff(x = null, y = null, color = null, n = null, size = null, up = null):
	if n == null: n = 1.0
	if size == null: size = 10.0
	if up == null: up = 40.0
	for i in range(0, G.up(n)):
		parts.append({"x": (x + ((randf() - 0.5) * 30.0)), "y": y, "vx": ((randf() - 0.5) * 20.0), "vy": ((-up) - (randf() * 30.0)), "life": 0.0, "max": (0.9 + (randf() * 0.5)), "size": (size + (randf() * 8.0)), "color": color, "kind": "puff"})

static func coins(fromX = null, fromY = null, toX = null, toY = null, n = null):
	if n == null: n = 6.0
	for i in range(0, G.up(n)):
		parts.append({"x": (fromX + ((randf() - 0.5) * 40.0)), "y": (fromY + ((randf() - 0.5) * 20.0)), "sx": 0.0, "sy": 0.0, "tx": toX, "ty": toY, "life": ((-i) * 0.05), "max": 0.7, "kind": "coin"})

static func hearts(x = null, y = null, n = null):
	for i in range(0, G.up(n)):
		parts.append({"x": (x + ((1.0 if G.t(fmod(i, 2.0)) else -1.0) * (40.0 + (randf() * 22.0)))), "y": (y + (randf() * 40.0)), "vx": ((randf() - 0.5) * 14.0), "vy": (-26.0 - (randf() * 22.0)), "life": ((-i) * 0.09), "max": 1.0, "size": (7.0 + (randf() * 4.0)), "kind": "heart"})

static func float_(str_ = null, x = null, y = null, color = null, size = null, max_ = null):
	if color == null: color = CONFIG.COLORS.get("yellow")
	if size == null: size = 34.0
	if max_ == null: max_ = 1.2
	texts.append({"str": str_, "x": x, "y": y, "color": color, "size": size, "life": 0.0, "max": max_})

static func burnHit():
	shake = 14.0
	flash = 0.55
	flashColor = CONFIG.COLORS.get("red")

static func update(dt = null, _p1 = null, _p2 = null):
	live += dt
	shake = max(0.0, (shake - (dt * 40.0)))
	flash = max(0.0, (flash - (dt * 1.5)))
	for p in parts:
		p.life += dt
		if (p.get("kind") == "puff"):
			p.x += (p.get("vx") * dt)
			p.y += (p.get("vy") * dt)
		else:
			if (p.get("kind") == "heart"):
				p.x += (p.get("vx") * dt)
				p.y += (p.get("vy") * dt)
			else:
				if ((p.get("kind") == "coin") and (p.get("life") > 0.0)):
					if (not G.t(p.get("sx"))):
						p.sx = p.get("x")
						p.sy = p.get("y")
					var k = min(1.0, (p.get("life") / float(p.get("max"))))
					var e = (k * k)
					p.x = (p.get("sx") + ((p.get("tx") - p.get("sx")) * e))
					p.y = ((p.get("sy") + ((p.get("ty") - p.get("sy")) * e)) - (sin((k * PI)) * 80.0))
	var _t4 = func(p_2, _p3):
		return (p_2.get("life") < p_2.get("max"))
	parts = G.filter(parts, _t4)
	for t in texts:
		t.life += dt
		t.y -= ((60.0 / float(t.get("max"))) * dt)
	var _t6 = func(t_2, _p5):
		return (t_2.get("life") < t_2.get("max"))
	texts = G.filter(texts, _t6)

static func draw(ctx = null, _p1 = null, _p2 = null):
	live = 0.0
	var big = CONFIG.folkZoom()
	for p in parts:
		var k = max(0.0, (p.get("life") / float(p.get("max"))))
		if (p.get("kind") == "puff"):
			ctx.globalAlpha = ((1.0 - k) * 0.7)
			Sprites.Art_puff(ctx, p.get("x"), CONFIG.lift(p.get("y")), ((p.get("size") * (1.0 + k)) * big), p.get("color"))
		else:
			if (p.get("kind") == "heart"):
				ctx.globalAlpha = (min(1.0, ((1.0 - k) * 2.0)) if (p.get("life") > 0.0) else 0.0)
				GUI.icon(ctx, "heart", p.get("x"), CONFIG.lift(p.get("y")), (p.get("size") * big))
			else:
				if (p.get("life") > 0.0):
					ctx.globalAlpha = 1.0
					GUI.icon(ctx, "coin", p.get("x"), CONFIG.lift(p.get("y")), (14.0 * big))
	ctx.globalAlpha = 1.0
	for t in texts:
		ctx.globalAlpha = (1.0 - max(0.0, (((t.get("life") - t.get("max")) + 0.6) / 0.6)))
		Sprites.Art_text(ctx, t.get("str"), t.get("x"), CONFIG.lift(t.get("y")), (t.get("size") * CONFIG.barZoom()), t.get("color"), "center", 14.0)
	ctx.globalAlpha = 1.0

static func drawFlash(ctx = null):
	if (flash <= 0.0):
		return
	ctx.globalAlpha = (flash * 0.5)
	ctx.fillStyle = flashColor
	CONFIG.fill(ctx)
	ctx.globalAlpha = 1.0

