# Made by tools/convert.js from the game code. Change the game there, not here.
class_name Eggs
extends RefCounted

static var LIST
static var note
static var spot
static var taps
static var tapT
static var guest
static var next
static var nextT
static var ufoT
static var BALL
static var hopT
static var X

static func setup():
	pass
	LIST = [{"id": "crab", "name": "CRAB DANCE", "fun": "DISCO LIGHTS", "shells": 200.0, "hint": "Did you know? Crabs dance! Tap one on the sand."}, {"id": "ufo", "name": "WE COME IN PEACE", "fun": "MOON GRAVITY", "shells": 500.0, "hint": "Who flies over the beach at night? Tap it three times."}, {"id": "cold", "name": "BRRR!", "fun": "SNOW DAY", "shells": 200.0, "hint": "Ice cream shop: knock on the sign of the FREEZER."}, {"id": "year", "name": "HAPPY NEW YEAR!", "fun": "FIREWORKS", "shells": 500.0, "hint": "Cook during Neon Rush on the last or first day of a year."}, {"id": "duck", "name": "QUACK!", "fun": "", "shells": 250.0, "hint": "Somebody lost a bath toy. It floats on the sea."}, {"id": "dolphin", "name": "HIGH FIVE!", "fun": "", "shells": 300.0, "hint": "Something jumps out of the water. Be quick!"}, {"id": "chest", "name": "BURIED TREASURE", "fun": "", "shells": 750.0, "hint": "X marks the spot, on an empty beach of the map. Dig!"}, {"id": "ball", "name": "KEEP IT UP!", "fun": "", "shells": 150.0, "hint": "There is a beach ball on the start screen. Bounce it!"}]
	note = null
	spot = ""
	taps = 0.0
	tapT = 0.0
	guest = null
	next = ""
	nextT = 0.0
	ufoT = 0.0
	BALL = [525.0, 325.0]
	hopT = -9.0
	X = [140.0, 1072.0]

static func has(id = null, _p1 = null):
	return (not (not G.t(G.i((Save.data.get("eggs") if G.t(Save.data.get("eggs")) else {}), id))))

static func found():
	var _t2 = func(e, _p1):
		return has(e.get("id"))
	return G.n(G.filter(LIST, _t2))

static func on(id = null):
	return (not (not G.t(G.i((Save.data.get("fun") if G.t(Save.data.get("fun")) else {}), id))))

static func flip(id = null):
	Save.data.fun = (Save.data.get("fun") if G.t(Save.data.get("fun")) else {})
	var f = Save.data.get("fun")
	G.si(f, id, (not G.t(G.i(f, id))))
	Save.write()
	UI.build(App)

static func win(id = null):
	if (G.t(Save.locked) or has(id)):
		return false
	var _t2 = func(q, _p1):
		return G.eq(q.get("id"), id)
	var e = G.find(LIST, _t2)
	Save.data.eggs = (Save.data.get("eggs") if G.t(Save.data.get("eggs")) else {})
	var all = Save.data.get("eggs")
	G.si(all, id, 1.0)
	Save.data.coins += e.get("shells")
	Save.write()
	Sfx.play("award")
	if (App.screen == "playing"):
		note = {"id": id, "t": G.now()}
	else:
		Secrets.party = {"name": e.get("name"), "say": prize(e), "t": G.now(), "on": App.screen}
		UI.build(App)
	return true

static func prize(e = null):
	return (G.s(GUI.num(e.get("shells"))) + " shells" + G.s(((" and " + G.s(e.get("fun"))) if G.t(e.get("fun")) else "")) + "!")

static func knock(id = null, need = null):
	var now = G.now()
	taps = ((taps + 1.0) if (G.eq(spot, id) and ((now - tapT) < 1200.0)) else 1.0)
	spot = id
	tapT = now
	if (taps >= need):
		taps = 0.0
		return true
	Sfx.play("ding", (0.8 + (0.1 * taps)))
	return false

static func begin(game = null):
	guest = null
	note = null
	var all = ["crab", "duck", "dolphin"]
	var _t2 = func(k, _p1):
		return (not has(k))
	var fresh = G.filter(all, _t2)
	var l = (fresh if G.t(G.n(fresh)) else all)
	next = G.i(l, floor((randf() * G.n(l))))
	nextT = ((game.get("time") * (0.45 + (randf() * 0.35))) if (randf() < (0.75 if G.t(G.n(fresh)) else 0.4)) else 0.0)
	ufoT = (25.0 if (randf() < (0.15 if has("ufo") else 0.45)) else 0.0)

static func newYear(day = null):
	var z = (day + 719468.0)
	var e = (z - (floor((z / 146097.0)) * 146097.0))
	var y = floor(((((e - floor((e / 1460.0))) + floor((e / 36524.0))) - floor((e / 146096.0))) / 365.0))
	var d = (e - (((365.0 * y) + floor((y / 4.0))) - floor((y / 100.0))))
	return ((d == 305.0) or (d == 306.0))

static func party(game = null):
	return (on("year") if G.t(on("year")) else (newYear(Daily.day()) if G.t(game.get("rush")) else game.get("rush")))

static func send(kind = null):
	var ex = CONFIG.VIEW.get("x")
	var at = G.i({"crab": [(-40.0 - ex), 229.0], "duck": [((CONFIG.W + 50.0) + ex), 180.0], "dolphin": [(150.0 + (randf() * 300.0)), 186.0], "ufo": [(-80.0 - ex), 104.0]}, kind)
	guest = {"kind": kind, "x": G.i(at, 0.0), "y": G.i(at, 1.0), "t": 0.0, "hit": 0.0, "dance": 0.0}
	if (kind == "ufo"):
		Sfx.play("whoosh", 0.6)

static func update(dt = null, game = null, _p1 = null):
	if G.t(Save.locked):
		return
	if (((G.t(game.get("rush")) and (game.get("night") >= 1.0)) and (not has("year"))) and G.t(newYear(Daily.day()))):
		win("year")
	var q = guest
	if G.t(q):
		q.t += dt
		q.dance = max(0.0, (q.get("dance") - dt))
		var ex = CONFIG.VIEW.get("x")
		if (q.get("kind") == "crab"):
			if (q.get("dance") <= 0.0):
				q.x += (62.0 * dt)
		if (q.get("kind") == "duck"):
			q.x -= (48.0 * dt)
		if (q.get("kind") == "dolphin"):
			q.x += (105.0 * dt)
		if (q.get("kind") == "ufo"):
			if (q.get("hit") >= 3.0):
				if (q.get("dance") <= 0.0):
					q.y -= (260.0 * dt)
			else:
				q.x += ((25.0 if (q.get("dance") > 0.0) else 80.0) * dt)
		if ((((q.get("x") > ((CONFIG.W + 100.0) + ex)) or (q.get("x") < (-100.0 - ex))) or (q.get("y") < (-90.0 - CONFIG.VIEW.get("y")))) or ((q.get("kind") == "dolphin") and (q.get("t") > 9.0))):
			guest = null
		return
	if ((nextT > 0.0) and (game.get("time") <= nextT)):
		nextT = 0.0
		send(next)
	else:
		if (((ufoT > 0.0) and G.t(game.get("rush"))) and (game.get("time") <= ufoT)):
			ufoT = 0.0
			send("ufo")

static func leap(q = null):
	var k = (fmod(q.get("t"), 1.8) / 1.1)
	return ((sin((k * PI)) * 78.0) if (k < 1.0) else -40.0)

static func tap(game = null, x = null, y = null, _p1 = null):
	if G.t(Save.locked):
		return false
	var q = guest
	if G.t(q):
		var up = (leap(q) if (q.get("kind") == "dolphin") else 0.0)
		if ((up >= 0.0) and (sqrt((x - q.get("x")) * (x - q.get("x")) + (y - (q.get("y") - up)) * (y - (q.get("y") - up))) < 46.0)):
			greet(game, q, up)
			return true
	var W = game.get("warmer")
	if ((((CONFIG.coldBox() == "FREEZER") and (not has("cold"))) and (abs(((x - W.get("x")) - (W.get("w") / 2.0))) < 60.0)) and (abs((((y - W.get("y")) - W.get("h")) + 11.0)) < 15.0)):
		FX.puff(x, y, "#ffffff", 3.0, 5.0, 30.0)
		if G.t(knock("cold", 5.0)):
			FX.puff(x, (y - 20.0), "#d8f4ff", 14.0, 12.0, 60.0)
			win("cold")
		return true
	return false

static func greet(game = null, q = null, up = null):
	if (q.get("kind") == "crab"):
		if (q.get("dance") <= 0.0):
			q.dance = 3.0
			Sfx.play("fever", 1.3)
			win("crab")
	else:
		if (q.get("kind") == "duck"):
			q.dance = 0.7
			Sfx.play("squish", 1.7)
			FX.float_("QUACK!", q.get("x"), (q.get("y") - 34.0), "#ffe14d", 26.0, 1.0)
			win("duck")
		else:
			if (q.get("kind") == "dolphin"):
				Sfx.play("pour", 1.4)
				FX.puff(q.get("x"), (q.get("y") - up), "#bff0ff", 9.0, 7.0, 50.0)
				FX.float_("HIGH FIVE!", q.get("x"), ((q.get("y") - up) - 20.0), "#ffffff", 26.0, 1.0)
				win("dolphin")
			else:
				if ((q.get("kind") == "ufo") and (q.get("hit") < 3.0)):
					q.hit += 1.0
					q.dance = 0.5
					Sfx.play("whoosh", (1.0 + (0.25 * q.get("hit"))))
					if (q.get("hit") == 3.0):
						q.dance = 1.6
						FX.coins(q.get("x"), (q.get("y") + 50.0), 80.0, 27.0, 10.0)
						win("ufo")

static func title(x = null, y = null):
	if (sqrt((x - G.i(BALL, 0.0)) * (x - G.i(BALL, 0.0)) + (y - G.i(BALL, 1.0)) * (y - G.i(BALL, 1.0))) > 34.0):
		return false
	hopT = G.now()
	if has("ball"):
		Sfx.play("tap", 1.4)
	else:
		if G.t(knock("ball", 8.0)):
			win("ball")
	return true

static func map(x = null, y = null):
	if (has("chest") or (sqrt(((UI.mapX + (x / float(UI.mapZ))) - G.i(X, 0.0)) * ((UI.mapX + (x / float(UI.mapZ))) - G.i(X, 0.0)) + ((UI.mapY + (y / float(UI.mapZ))) - G.i(X, 1.0)) * ((UI.mapY + (y / float(UI.mapZ))) - G.i(X, 1.0))) > 40.0)):
		return false
	if G.t(knock("chest", 5.0)):
		win("chest")
	return true

static func drawX(ctx = null, x = null, y = null, z = null):
	ctx.save()
	ctx.translate(x, y)
	ctx.scale(z, z)
	ctx.lineCap = "round"
	ctx.lineJoin = "round"
	if (not has("chest")):
		var n = (taps if ((spot == "chest") and ((G.now() - tapT) < 1200.0)) else 0.0)
		if G.t(n):
			ctx.beginPath()
			ctx.ellipse(0.0, 2.0, (13.0 + (n * 3.0)), (7.0 + (n * 1.6)), 0.0, 0.0, 7.0)
			ctx.fillStyle = "#b98a4e"
			ctx.fill()
		for _t1 in [[8.0, "#fff3d0"], [4.5, "#d8281e"]]:
			var w = G.at(_t1, 0)
			var c = G.at(_t1, 1)
			ctx.beginPath()
			ctx.moveTo(-10.0, -7.0)
			ctx.lineTo(10.0, 7.0)
			ctx.moveTo(10.0, -7.0)
			ctx.lineTo(-10.0, 7.0)
			ctx.lineWidth = w
			ctx.strokeStyle = c
			ctx.stroke()
	else:
		ctx.lineWidth = 2.5
		ctx.strokeStyle = GUI.INK
		Art.rr(ctx, -17.0, -20.0, 34.0, 18.0, 7.0)
		ctx.fillStyle = "#a8602a"
		ctx.fill()
		ctx.stroke()
		ctx.beginPath()
		ctx.ellipse(0.0, -3.0, 14.0, 6.0, 0.0, 0.0, 7.0)
		ctx.fillStyle = "#ffd23f"
		ctx.fill()
		ctx.stroke()
		Art.rr(ctx, -17.0, -2.0, 34.0, 17.0, 3.0)
		ctx.fillStyle = "#c87a38"
		ctx.fill()
		ctx.stroke()
		Art.rr(ctx, -4.0, -4.0, 8.0, 9.0, 2.0)
		ctx.fillStyle = "#ffd23f"
		ctx.fill()
		ctx.stroke()
	ctx.restore()

static func ink(ctx = null, fill = null, w = null):
	if w == null: w = 3.0
	ctx.lineWidth = w
	ctx.strokeStyle = GUI.INK
	ctx.stroke()
	ctx.fillStyle = fill
	ctx.fill()

static func dot(ctx = null, x = null, y = null, r = null, color = null):
	ctx.beginPath()
	ctx.arc(x, y, r, 0.0, 7.0)
	ctx.fillStyle = color
	ctx.fill()

static func drawBall(ctx = null):
	var age = ((G.now() - hopT) / 1000.0)
	if ((age < 0.0) or (age > 0.75)):
		return
	var _t1 = BALL
	var x = G.at(_t1, 0)
	var y = G.at(_t1, 1)
	var h = (sin(((age / 0.75) * PI)) * 95.0)
	ctx.save()
	ctx.beginPath()
	ctx.ellipse(x, y, 17.0, 16.0, 0.0, 0.0, 7.0)
	ctx.fillStyle = "#dcd5c6"
	ctx.fill()
	ctx.beginPath()
	ctx.ellipse(x, (y + 11.0), (13.0 - (h * 0.05)), 4.0, 0.0, 0.0, 7.0)
	ctx.fillStyle = "rgba(90,60,20,.25)"
	ctx.fill()
	ctx.translate(x, (y - h))
	ctx.rotate((age * 9.0))
	ctx.lineJoin = "round"
	for i in range(0, G.up(6.0)):
		ctx.beginPath()
		ctx.moveTo(0.0, 0.0)
		ctx.arc(0.0, 0.0, 14.0, ((i * PI) / 3.0), (((i + 1.0) * PI) / 3.0))
		ctx.closePath()
		ctx.fillStyle = G.i(["#ff4a4a", "#ffffff", "#2aa8f0", "#ffffff", "#ffc82a", "#ffffff"], i)
		ctx.fill()
	ctx.beginPath()
	ctx.arc(0.0, 0.0, 14.0, 0.0, 7.0)
	ctx.lineWidth = 2.0
	ctx.strokeStyle = GUI.INK
	ctx.stroke()
	dot(ctx, 0.0, 0.0, 3.0, "#ffffff")
	ctx.restore()

static func drawBack(ctx = null, t = null, game = null):
	if G.t(party(game)):
		fireworks(ctx, t)
	if G.t(on("crab")):
		disco(ctx, t)
	var q = guest
	if (G.t(q) and (q.get("kind") != "ufo")):
		var _t1 = func():
			return drawGuest(ctx, q)
		CONFIG.at(ctx, q.get("x"), q.get("y"), _t1)

static func drawFront(ctx = null, t = null):
	var q = guest
	if (G.t(q) and (q.get("kind") == "ufo")):
		var _t1 = func():
			return drawGuest(ctx, q)
		CONFIG.at(ctx, q.get("x"), q.get("y"), _t1)
	if G.t(on("cold")):
		snow(ctx, t)

static func drawGuest(ctx = null, q = null):
	ctx.save()
	ctx.lineJoin = "round"
	ctx.lineCap = "round"
	if (q.get("kind") == "crab"):
		crab(ctx, q)
	else:
		if (q.get("kind") == "duck"):
			duck(ctx, q)
		else:
			if (q.get("kind") == "dolphin"):
				dolphin(ctx, q)
			else:
				ufo(ctx, q)
	ctx.restore()

static func crab(ctx = null, q = null):
	var d = (q.get("dance") > 0.0)
	var w = sin((q.get("t") * (14.0 if G.t(d) else 18.0)))
	var R = "#f0503a"
	if G.t(d):
		for i in range(0, G.up(3.0)):
			var k = fmod(((q.get("t") * 0.9) + (i / 3.0)), 1.0)
			ctx.globalAlpha = (1.0 - k)
			GUI.icon(ctx, "music", ((q.get("x") + ((i - 1.0) * 34.0)) + (sin(((q.get("t") * 5.0) + i)) * 5.0)), ((q.get("y") - 26.0) - (k * 46.0)), 11.0)
	ctx.globalAlpha = 1.0
	ctx.translate((q.get("x") + ((sin((q.get("t") * 7.0)) * 12.0) if G.t(d) else 0.0)), (q.get("y") - ((abs(w) * 7.0) if G.t(d) else 0.0)))
	if G.t(d):
		ctx.rotate((sin((q.get("t") * 7.0)) * 0.18))
	for s in [-1.0, 1.0]:
		for i_2 in range(0, G.up(3.0)):
			ctx.beginPath()
			ctx.moveTo((s * 13.0), 3.0)
			ctx.lineTo((s * (22.0 + (i_2 * 2.0))), (3.0 + (i_2 * 3.0)))
			ctx.lineTo((s * (24.0 - (i_2 * 3.0))), (12.0 + ((w if G.t(fmod(i_2, 2.0)) else (-w)) * 2.0)))
			ctx.lineWidth = 3.5
			ctx.strokeStyle = "#8a2216"
			ctx.stroke()
		var cy = ((-20.0 - ((w * s) * 6.0)) if G.t(d) else -9.0)
		ctx.beginPath()
		ctx.moveTo((s * 15.0), -2.0)
		ctx.lineTo((s * 25.0), (cy + 7.0))
		ctx.lineWidth = 5.0
		ctx.strokeStyle = "#8a2216"
		ctx.stroke()
		ctx.beginPath()
		ctx.arc((s * 26.0), cy, 7.5, 0.0, 7.0)
		ink(ctx, R, 2.5)
		ctx.beginPath()
		ctx.moveTo((s * 26.0), cy)
		ctx.lineTo((s * 23.0), (cy - 10.0))
		ctx.lineTo((s * 30.0), (cy - 10.0))
		ctx.closePath()
		ctx.fillStyle = "#8a2216"
		ctx.fill()
		ctx.beginPath()
		ctx.moveTo((s * 6.0), -8.0)
		ctx.lineTo((s * 7.0), -16.0)
		ctx.lineWidth = 3.5
		ctx.strokeStyle = "#8a2216"
		ctx.stroke()
	ctx.beginPath()
	ctx.ellipse(0.0, 0.0, 20.0, 12.0, 0.0, 0.0, 7.0)
	ink(ctx, R)
	ctx.beginPath()
	ctx.ellipse(-5.0, -5.0, 9.0, 3.5, -0.2, 0.0, 7.0)
	ctx.fillStyle = "rgba(255,255,255,.4)"
	ctx.fill()
	for s_2 in [-1.0, 1.0]:
		ctx.beginPath()
		ctx.arc((s_2 * 7.0), -18.0, 5.5, 0.0, 7.0)
		ink(ctx, "#ffffff", 2.5)
		dot(ctx, ((s_2 * 7.0) + 1.0), -18.0, 2.5, "#1a0a04")
	ctx.beginPath()
	ctx.arc(0.0, 1.0, 6.0, 0.3, (PI - 0.3))
	ctx.lineWidth = 2.5
	ctx.strokeStyle = "#5a140c"
	ctx.stroke()

static func rings(ctx = null, x = null, y = null, r = null):
	for _t1 in [[1.0, 0.9], [1.5, 0.5]]:
		var k = G.at(_t1, 0)
		var a = G.at(_t1, 1)
		ctx.beginPath()
		ctx.ellipse(x, y, (r * k), 5.0, 0.0, 0.1, (PI - 0.1))
		ctx.lineWidth = 3.0
		ctx.strokeStyle = ("rgba(255,255,255," + G.s(a) + ")")
		ctx.stroke()

static func duck(ctx = null, q = null):
	var k = (q.get("dance") / 0.7)
	var j = ((sin((k * PI)) * 24.0) if (q.get("dance") > 0.0) else 0.0)
	var Y = "#ffd42a"
	rings(ctx, q.get("x"), (q.get("y") + 15.0), 25.0)
	ctx.translate(q.get("x"), ((q.get("y") + (sin((q.get("t") * 2.4)) * 3.0)) - j))
	ctx.rotate((sin((q.get("t") * 1.8)) * 0.1))
	ctx.beginPath()
	ctx.moveTo(-22.0, 0.0)
	ctx.quadraticCurveTo(-24.0, 17.0, 0.0, 17.0)
	ctx.quadraticCurveTo(26.0, 17.0, 29.0, -7.0)
	ctx.quadraticCurveTo(18.0, 1.0, 6.0, -4.0)
	ctx.quadraticCurveTo(-10.0, -9.0, -22.0, 0.0)
	ctx.closePath()
	ink(ctx, Y)
	ctx.beginPath()
	ctx.arc(-11.0, -13.0, 12.5, 0.0, 7.0)
	ink(ctx, Y)
	ctx.beginPath()
	ctx.ellipse(-8.0, -2.0, 9.0, 5.0, 0.0, 0.0, 7.0)
	ctx.fillStyle = Y
	ctx.fill()
	ctx.beginPath()
	ctx.ellipse(-25.0, -10.0, 7.5, (6.0 if (j > 2.0) else 4.0), 0.0, 0.0, 7.0)
	ink(ctx, "#ff8a1e", 2.5)
	dot(ctx, -14.0, -17.0, 3.0, "#1a0a04")
	dot(ctx, -13.0, -18.0, 1.0, "#ffffff")
	ctx.beginPath()
	ctx.ellipse(10.0, 6.0, 8.0, 4.5, -0.3, 0.0, 7.0)
	ctx.fillStyle = "#f0b010"
	ctx.fill()
	ctx.beginPath()
	ctx.ellipse(-7.0, -20.0, 4.0, 2.4, 0.5, 0.0, 7.0)
	ctx.fillStyle = "rgba(255,255,255,.7)"
	ctx.fill()

static func dolphin(ctx = null, q = null):
	var up = leap(q)
	var k = (fmod(q.get("t"), 1.8) / 1.1)
	if ((k < 0.25) or ((k > 0.8) and (k < 1.2))):
		rings(ctx, q.get("x"), (q.get("y") + 6.0), 24.0)
	if (up < 0.0):
		return
	Art.rr(ctx, (q.get("x") - 90.0), (q.get("y") - 170.0), 180.0, 178.0, 2.0)
	ctx.clip()
	ctx.translate(q.get("x"), ((q.get("y") - up) + 14.0))
	ctx.rotate((-1.0 + (k * 2.0)))
	var B = "#4a9ae0"
	ctx.beginPath()
	ctx.moveTo(-34.0, 2.0)
	ctx.lineTo(-50.0, -9.0)
	ctx.lineTo(-46.0, 3.0)
	ctx.lineTo(-52.0, 13.0)
	ctx.closePath()
	ink(ctx, B)
	ctx.beginPath()
	ctx.moveTo(-4.0, -14.0)
	ctx.quadraticCurveTo(-10.0, -28.0, -18.0, -28.0)
	ctx.quadraticCurveTo(-14.0, -20.0, -16.0, -10.0)
	ctx.closePath()
	ink(ctx, B)
	ctx.beginPath()
	ctx.moveTo(-38.0, 2.0)
	ctx.quadraticCurveTo(-14.0, -22.0, 16.0, -14.0)
	ctx.quadraticCurveTo(28.0, -10.0, 32.0, -2.0)
	ctx.lineTo(45.0, 1.0)
	ctx.quadraticCurveTo(45.0, 6.0, 31.0, 7.0)
	ctx.quadraticCurveTo(2.0, 20.0, -38.0, 2.0)
	ctx.closePath()
	ink(ctx, B)
	ctx.beginPath()
	ctx.moveTo(30.0, 6.0)
	ctx.quadraticCurveTo(2.0, 18.0, -26.0, 5.0)
	ctx.quadraticCurveTo(4.0, 8.0, 30.0, 6.0)
	ctx.closePath()
	ctx.fillStyle = "#e4f4ff"
	ctx.fill()
	ctx.beginPath()
	ctx.moveTo(4.0, 9.0)
	ctx.quadraticCurveTo(0.0, 24.0, -10.0, 24.0)
	ctx.quadraticCurveTo(-8.0, 14.0, -6.0, 9.0)
	ctx.closePath()
	ink(ctx, "#3a86cc", 2.5)
	dot(ctx, 21.0, -4.0, 3.0, "#1a0a04")
	dot(ctx, 22.0, -5.0, 1.0, "#ffffff")

static func ufo(ctx = null, q = null):
	var gone = (q.get("hit") >= 3.0)
	var x = q.get("x")
	var y = (q.get("y") + (sin((q.get("t") * 3.0)) * 6.0))
	if (G.t(gone) and (q.get("dance") > 0.0)):
		ctx.beginPath()
		ctx.moveTo((x - 16.0), (y + 10.0))
		ctx.lineTo((x - 48.0), (y + 120.0))
		ctx.lineTo((x + 48.0), (y + 120.0))
		ctx.lineTo((x + 16.0), (y + 10.0))
		ctx.closePath()
		ctx.fillStyle = SkinArt.lin(ctx, 0.0, y, 0.0, (y + 120.0), [[0.0, "rgba(160,255,140,.75)"], [1.0, "rgba(160,255,140,0)"]])
		ctx.fill()
	ctx.translate(x, y)
	ctx.rotate(((sin((q.get("t") * 2.0)) * 0.08) + ((sin((q.get("t") * 40.0)) * 0.12) if ((q.get("dance") > 0.0) and (not G.t(gone))) else 0.0)))
	ctx.beginPath()
	ctx.arc(0.0, -6.0, 19.0, PI, 0.0)
	ctx.closePath()
	ink(ctx, "#bff4ff")
	ctx.beginPath()
	ctx.ellipse(0.0, -11.0, 9.0, 10.0, 0.0, 0.0, 7.0)
	ctx.fillStyle = "#6ee04a"
	ctx.fill()
	for s in [-1.0, 1.0]:
		ctx.beginPath()
		ctx.ellipse((s * 4.0), -12.0, 2.6, 4.0, (s * 0.3), 0.0, 7.0)
		ctx.fillStyle = "#1a0a04"
		ctx.fill()
	ctx.beginPath()
	ctx.ellipse(0.0, 0.0, 42.0, 12.0, 0.0, 0.0, 7.0)
	ink(ctx, "#a86af0")
	ctx.beginPath()
	ctx.ellipse(0.0, -4.0, 34.0, 5.0, 0.0, 0.0, 7.0)
	ctx.fillStyle = "rgba(255,255,255,.35)"
	ctx.fill()
	var i = -2.0
	while (i < 3.0):
		dot(ctx, (i * 15.0), (3.0 - abs(i)), 3.6, G.i(["#ffe14d", "#5dff8a", "#ff7ac0"], fmod(((i + 2.0) + floor((q.get("t") * 6.0))), 3.0)))
		# next
		i += 1.0

static func rnd(n = null):
	var v = (sin(((n * 127.1) + 3.7)) * 43758.5)
	return (v - floor(v))

static func fireworks(ctx = null, t = null):
	ctx.save()
	for r in range(0, G.up(3.0)):
		var p = ((t / 1.7) + (r / 3.0))
		var n = ((floor(p) * 3.0) + r)
		var k = (p - floor(p))
		var x = (110.0 + (rnd(n) * 740.0))
		var y = (78.0 + (rnd((n + 0.5)) * 50.0))
		var col = G.i(["#ff4f9a", "#ffe14d", "#5dff8a", "#35e6ff", "#ff9a3a"], floor((rnd((n + 0.2)) * 5.0)))
		if (k < 0.3):
			ctx.globalAlpha = 0.9
			dot(ctx, x, (200.0 - (((200.0 - y) * k) / 0.3)), 2.5, "#fff2b0")
			continue
		var e = ((k - 0.3) / 0.7)
		var R = (58.0 * (1.0 - ((1.0 - e) * (1.0 - e))))
		for i in range(0, G.up(18.0)):
			var a = (i * 0.349)
			var m = (1.0 if G.t(fmod(i, 2.0)) else 0.6)
			ctx.globalAlpha = (1.0 - e)
			dot(ctx, (x + ((cos(a) * R) * m)), ((y + ((sin(a) * R) * m)) + ((e * e) * 16.0)), (3.2 - (e * 1.4)), (col if G.t(fmod(i, 2.0)) else "#ffffff"))
	ctx.restore()

static func disco(ctx = null, t = null):
	var x = 480.0
	var y = 84.0
	ctx.save()
	var _t1 = func(c, i):
		var a = ((PI / 2.0) + (sin(((t * 0.9) + (i * 1.05))) * 1.35))
		ctx.globalAlpha = 0.24
		ctx.beginPath()
		ctx.moveTo(x, y)
		ctx.lineTo((x + (cos((a - 0.09)) * 620.0)), (y + (sin((a - 0.09)) * 620.0)))
		ctx.lineTo((x + (cos((a + 0.09)) * 620.0)), (y + (sin((a + 0.09)) * 620.0)))
		ctx.closePath()
		ctx.fillStyle = c
		ctx.fill()
	G.forEach(["#ff4f9a", "#ffe14d", "#5dff8a", "#35e6ff", "#a86af0", "#ff9a3a"], _t1)
	ctx.globalAlpha = 1.0
	ctx.beginPath()
	ctx.moveTo(x, 40.0)
	ctx.lineTo(x, (y - 18.0))
	ctx.lineWidth = 3.0
	ctx.strokeStyle = GUI.INK
	ctx.stroke()
	ctx.beginPath()
	ctx.arc(x, y, 19.0, 0.0, 7.0)
	ink(ctx, "#c4cede")
	var r = -2.0
	while (r < 3.0):
		var c_2 = -2.0
		while (c_2 < 3.0):
			if (((r * r) + (c_2 * c_2)) < 7.0):
				ctx.fillStyle = G.i(["#ffffff", "#ff9ac8", "#9ae8ff", "#ffe98a"], fmod(((((r * 3.0) + c_2) + 12.0) + floor((t * 5.0))), 4.0))
				ctx.fillRect(((x + (c_2 * 6.6)) - 2.6), ((y + (r * 6.6)) - 2.6), 5.2, 5.2)
			# next
			c_2 += 1.0
		# next
		r += 1.0
	ctx.restore()

static func snow(ctx = null, t = null):
	var W = (CONFIG.W + (2.0 * CONFIG.VIEW.get("x")))
	ctx.save()
	ctx.fillStyle = "#ffffff"
	for i in range(0, G.up(70.0)):
		var y = (50.0 + fmod(((rnd(i) * 206.0) + (t * (22.0 + (20.0 * rnd((i + 0.3)))))), 206.0))
		var x = (fmod((((rnd((i + 0.6)) * W) + (sin(((t * 0.8) + i)) * 20.0)) + (t * 9.0)), W) - CONFIG.VIEW.get("x"))
		ctx.globalAlpha = min(0.95, ((256.0 - y) / 30.0))
		ctx.beginPath()
		ctx.arc(x, CONFIG.lift(y), (1.6 + (2.0 * rnd((i + 0.9)))), 0.0, 7.0)
		ctx.fill()
	ctx.restore()

static func drawNote(ctx = null, _p1 = null, _p2 = null, _p3 = null, _p4 = null):
	var p = note
	if (not G.t(p)):
		return
	var age = ((G.now() - p.get("t")) / 1000.0)
	if (((age > 4.5) or (age < 0.0)) or (App.screen != "playing")):
		note = null
		return
	var _t6 = func(q, _p5):
		return G.eq(q.get("id"), p.get("id"))
	var e = G.find(LIST, _t6)
	var k = min(1.0, (age / 0.25))
	var s = ((0.92 * (0.6 + (0.4 * k))) * (1.0 + (0.12 * sin((k * PI)))))
	ctx.save()
	ctx.globalAlpha = max(0.0, min(1.0, (age / 0.1), ((4.5 - age) / 0.4)))
	ctx.translate(672.0, CONFIG.lift(31.0))
	ctx.scale(s, s)
	Art.rr(ctx, -222.0, -29.0, 444.0, 58.0, 18.0)
	ctx.fillStyle = GUI.gloss(ctx, "#a050e8", -29.0, 58.0)
	ctx.fill()
	ctx.lineWidth = 3.5
	ctx.strokeStyle = GUI.INK
	ctx.stroke()
	GUI.icon(ctx, "star", -192.0, 0.0, 19.0)
	GUI.fit(ctx, ("SURPRISE! " + G.s(e.get("name"))), -162.0, -11.0, 21.0, 365.0, "#ffe14d", "left", 5.0)
	GUI.fit(ctx, prize(e), -162.0, 13.0, 16.5, 365.0, "#ffffff", "left", 4.0)
	ctx.restore()

static func build(ui = null, app = null):
	var _t3 = func(e, i):
		var _t1 = Secrets.bookSpot(i)
		var x = G.at(_t1, 0)
		var y = G.at(_t1, 1)
		if (G.t(e.get("fun")) and has(e.get("id"))):
			var _t2 = func():
				return flip(e.get("id"))
			G.c(ui.get("btn"), [(x + 344.0), (y + 15.0), 80.0, 38.0, ("ON" if G.t(on(e.get("id"))) else "OFF"), _t2, ("#39ff88" if G.t(on(e.get("id"))) else "#ffffff"), {"size": 20.0}])
	G.forEach(LIST, _t3)

static func draw(ctx = null, TX = null, _p1 = null):
	GUI.box(ctx, 24.0, 40.0, 912.0, 428.0, "SURPRISES", "#ff8a1a")
	var _t3 = func(e, i):
		var _t2 = Secrets.bookSpot(i)
		var x = G.at(_t2, 0)
		var y = G.at(_t2, 1)
		var got = has(e.get("id"))
		GUI.card(ctx, x, y, 433.0, 68.0, (on(e.get("id")) if G.t(got) else got))
		GUI.icon(ctx, ("star" if G.t(got) else "help"), (x + 30.0), (y + 34.0), 15.0)
		GUI.fit(ctx, (e.get("name") if G.t(got) else "? ? ? ? ?"), (x + 58.0), (y + 20.0), 20.0, 270.0, ("#d8560e" if G.t(got) else "#a08a68"), "left")
		GUI.fit(ctx, ((("Switch: " + G.s(e.get("fun"))) if G.t(e.get("fun")) else prize(e)) if G.t(got) else e.get("hint")), (x + 58.0), (y + 47.0), 14.5, (278.0 if G.t(got) else 364.0), TX, "left", 0.0, 600.0)
		if (G.t(got) and (not G.t(e.get("fun")))):
			GUI.icon(ctx, "check", (x + 384.0), (y + 34.0), 13.0)
	G.forEach(LIST, _t3)
	var n = found()
	GUI.fit(ctx, ((G.s(n) + " of 8 surprises found.") if (n < 8.0) else "You found all the surprises. Amazing!"), 480.0, 404.0, 22.0, 760.0, "#d8560e", "center")
	GUI.fit(ctx, "Some unlock a switch that you can use as often as you like, just for fun.", 480.0, 436.0, 17.0, 760.0, TX, "center", 0.0, 600.0)

