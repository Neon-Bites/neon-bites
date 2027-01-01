# Made by tools/convert.js from the game code. Change the game there, not here.
class_name Styles
extends RefCounted

static var LOOKS
static var PIECES
static var piece

static func setup():
	pass
	LOOKS = [{"key": "", "name": "CLASSIC", "cost": 0.0, "pay": 0.0, "color": "#b5793a"}, {"key": "candy", "name": "CANDY", "cost": 250.0, "pay": 0.01, "color": "#ff6fae"}, {"key": "galaxy", "name": "GALAXY", "cost": 600.0, "pay": 0.02, "color": "#7a4ae0"}, {"key": "neon", "name": "NEON", "cost": 1400.0, "pay": 0.04, "color": "#12a8c8"}, {"key": "gold", "name": "ROYAL GOLD", "cost": 3000.0, "pay": 0.06, "color": "#e8a010"}]
	PIECES = [{"key": "stove", "name": "STOVE", "icon": "flame"}, {"key": "box", "name": "", "icon": "clock"}, {"key": "drinks", "name": "DRINKS", "icon": "jar"}, {"key": "counter", "name": "COUNTER", "icon": "plate"}, {"key": "bin", "name": "TRASH CAN", "icon": "trash"}]
	piece = 0.0

static func title(p = null, _p1 = null):
	return (CONFIG.keeper() if (p.get("key") == "box") else ("MACHINE" if ((p.get("key") == "stove") and (Save.data.get("shop") == "icecream")) else p.get("name")))

static func worn(piece_2 = null):
	return (G.i((G.i((Save.data.get("worn") if G.t(Save.data.get("worn")) else {}), Save.data.get("shop")) if G.t(G.i((Save.data.get("worn") if G.t(Save.data.get("worn")) else {}), Save.data.get("shop"))) else {}), piece_2) if G.t(G.i((G.i((Save.data.get("worn") if G.t(Save.data.get("worn")) else {}), Save.data.get("shop")) if G.t(G.i((Save.data.get("worn") if G.t(Save.data.get("worn")) else {}), Save.data.get("shop"))) else {}), piece_2)) else "")

static func has(piece_2 = null, look = null):
	return ((look == "") or (not (not G.t(G.i((G.i((Save.data.get("looks") if G.t(Save.data.get("looks")) else {}), Save.data.get("shop")) if G.t(G.i((Save.data.get("looks") if G.t(Save.data.get("looks")) else {}), Save.data.get("shop"))) else {}), (G.s(piece_2) + "_" + G.s(look)))))))

static func cost(look = null):
	var su = G.i(CONFIG.SHOP_UPGRADES, Save.data.get("shop"))
	return (floor(((look.get("cost") * su.get("costMult")) / 10.0) + 0.5) * 10.0)

static func use(piece_2 = null, look = null):
	Save.data.worn = (Save.data.get("worn") if G.t(Save.data.get("worn")) else {})
	var w = Save.data.get("worn")
	G.si(w, Save.data.get("shop"), (G.i(w, Save.data.get("shop")) if G.t(G.i(w, Save.data.get("shop"))) else {}))
	var s = G.i(w, Save.data.get("shop"))
	G.si(s, piece_2, look)
	Save.write()

static func buy(piece_2 = null, look = null):
	var price = cost(look)
	if (has(piece_2, look.get("key")) or (Save.data.get("coins") < price)):
		return false
	Save.data.looks = (Save.data.get("looks") if G.t(Save.data.get("looks")) else {})
	var l = Save.data.get("looks")
	G.si(l, Save.data.get("shop"), (G.i(l, Save.data.get("shop")) if G.t(G.i(l, Save.data.get("shop"))) else {}))
	var s = G.i(l, Save.data.get("shop"))
	Save.data.coins -= price
	G.si(s, (G.s(piece_2) + "_" + G.s(look.get("key"))), 1.0)
	use(piece_2, look.get("key"))
	return true

static func bonus(piece_2 = null):
	var _t2 = func(l, _p1):
		return G.eq(l.get("key"), worn(piece_2))
	return G.find(LOOKS, _t2).get("pay")

static func pay(_p1 = null, _p2 = null):
	var n = 1.0
	for p in PIECES:
		n += bonus(p.get("key"))
	return n

static func percent(n = null):
	return floor((n * 100.0) + 0.5)

static func open(app = null, _p1 = null):
	piece = 0.0
	if (not G.t(Save.data.get("styled"))):
		Save.data.styled = 1.0
		Save.write()
	App.go("styles")

static func build(ui = null, app = null):
	var C = CONFIG.COLORS
	var P = G.i(PIECES, piece)
	var _t2 = func(p, i):
		var _t1 = func():
			piece = i
			G.c(ui.get("build"), [App])
		return G.c(ui.get("btn"), [(44.0 + (i * 176.0)), 84.0, 168.0, 42.0, title(p), _t1, (C.get("yellow") if G.eq(i, piece) else "#ffffff"), {"size": 18.0, "icon": ("bolt" if (title(p) == "MACHINE") else p.get("icon")), "iconSize": 13.0}])
	G.forEach(PIECES, _t2)
	var _t5 = func(l, i_2):
		var on = G.eq(worn(P.get("key")), l.get("key"))
		var have = has(P.get("key"), l.get("key"))
		var price = cost(l)
		var x = (52.0 + (i_2 * 176.0))
		if G.t(on):
			return
		if G.t(have):
			var _t3 = func():
				use(P.get("key"), l.get("key"))
				Sfx.play("place")
				G.c(ui.get("build"), [App])
			G.c(ui.get("btn"), [x, 368.0, 152.0, 40.0, "USE", _t3, C.get("cyan"), {"size": 21.0}])
		else:
			var _t4 = func():
				if G.t(buy(P.get("key"), l)):
					Sfx.play("cash")
					G.c(ui.get("build"), [App])
			G.c(ui.get("btn"), [x, 368.0, 152.0, 40.0, GUI.num(price), _t4, C.get("green"), {"size": 21.0, "icon": "coin", "disabled": (Save.data.get("coins") < price)}])
	G.forEach(LOOKS, _t5)
	var _t6 = func():
		return App.go("title")
	G.c(ui.get("btn"), [370.0, 478.0, 220.0, 52.0, "BACK", _t6, "#ffffff", {"size": 23.0, "icon": "back"}])

static func draw(ctx = null, t = null, TX = null):
	var P = G.i(PIECES, piece)
	GUI.box(ctx, 24.0, 40.0, 912.0, 428.0, "STYLES", "#ff4fa0")
	var _t1 = func():
		Art.rr(ctx, 24.0, 6.0, 230.0, 28.0, 14.0)
		ctx.fillStyle = CONFIG.shop().get("color")
		ctx.fill()
	GUI.shade(ctx, 5.0, 2.0, _t1)
	Art.rr(ctx, 24.0, 6.0, 230.0, 28.0, 14.0)
	ctx.lineWidth = 3.0
	ctx.strokeStyle = GUI.INK
	ctx.stroke()
	GUI.fit(ctx, (G.s(CONFIG.shop().get("name")) + " only"), 139.0, 20.5, 17.0, 208.0, "#ffffff", "center", 5.0)
	var _t2 = func(l, i):
		var x = (44.0 + (i * 176.0))
		var on = G.eq(worn(P.get("key")), l.get("key"))
		GUI.card(ctx, x, 138.0, 168.0, 278.0, on)
		GUI.fit(ctx, l.get("name"), (x + 84.0), 157.0, 20.0, 150.0, l.get("color"), "center")
		ctx.save()
		Art.rr(ctx, (x + 8.0), 172.0, 152.0, 150.0, 12.0)
		ctx.fillStyle = SkinArt.lin(ctx, 0.0, 172.0, 0.0, 322.0, [[0.0, "#9ae4ff"], [1.0, "#ffe9b8"]])
		ctx.fill()
		ctx.clip()
		Sprites.Art_stylePic(ctx, P.get("key"), l.get("key"), (x + 84.0), (247.0 + ((sin((t * 3.0)) * 2.0) if G.t(on) else 0.0)))
		ctx.restore()
		Art.rr(ctx, (x + 8.0), 172.0, 152.0, 150.0, 12.0)
		ctx.lineWidth = 2.5
		ctx.strokeStyle = ("#4cc832" if G.t(on) else "#c98a4a")
		ctx.stroke()
		Sprites.Art_text(ctx, (("+" + G.s(percent(l.get("pay"))) + "% shells") if (l.get("pay") > 0.0) else "normal pay"), (x + 84.0), 344.0, 17.0, ("#2a8a1a" if (l.get("pay") > 0.0) else TX), "center", 0.0, 900.0)
		if G.t(on):
			GUI.icon(ctx, "check", (x + 50.0), 388.0, 12.0)
			Sprites.Art_text(ctx, "IN USE", (x + 98.0), 389.0, 19.0, "#2a8a1a", "center", 0.0, 900.0)
	G.forEach(LOOKS, _t2)
	Sprites.Art_text(ctx, ("Your styles here: every order pays +" + G.s(percent((pay() - 1.0))) + "%"), 480.0, 441.0, 19.0, TX, "center", 0.0, 900.0)

