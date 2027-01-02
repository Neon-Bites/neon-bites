# Made by tools/convert.js from the game code. Change the game there, not here.
class_name UI
extends RefCounted

static var buttons
static var openT
static var mouse
static var press
static var WIDE
static var SL
static var slide
static var awardTab
static var page
static var UPG_ICONS
static var mapX
static var mapY
static var mapZ
static var MAX_ZOOM
static var zoomGoal
static var friend
static var signs
static var tapped
static var shopCard
static var mapGoal
static var mapT
static var age

static func setup():
	pass
	buttons = []
	openT = 0.0
	mouse = null
	press = null
	WIDE = {"welcome": 1.3, "tutdone": 1.3, "settings": 1.34, "confirmReset": 1.34, "confirmQuit": 1.34, "code": 1.34, "levels": 1.22, "title": 1.05}
	SL = {"x": 306.0, "w": 288.0, "music": 222.0, "sound": 332.0}
	slide = ""
	awardTab = 0.0
	page = 0.0
	UPG_ICONS = {"speed": "bolt", "server": "main", "chef": "flame", "plates": "plate", "value": "coin", "refill": "soda", "patience": "heart", "tips": "jar", "nonstick": "pan", "fever": "flame", "keepwarm": "clock", "autobin": "trash", "pay": "happy"}
	mapX = 0.0
	mapY = 0.0
	mapZ = 1.0
	MAX_ZOOM = 2.2
	zoomGoal = null
	friend = -1.0
	signs = 1.0
	tapped = null
	shopCard = null
	mapGoal = null
	mapT = 0.0

static func clock(sec = null):
	var s = ceil(sec)
	return (G.s(floor((s / 60.0))) + ":" + G.s(G.padStart(G.s(fmod(s, 60.0)), 2.0, "0")))

static func btn(x = null, y = null, w = null, h = null, label = null, onTap = null, color = null, opts = null):
	if color == null: color = CONFIG.COLORS.get("pink")
	if opts == null: opts = {}
	buttons.append(G.merged([{"x": x, "y": y, "w": w, "h": h, "label": label, "onTap": onTap, "color": color}, opts]))

static func barBtn(right = null, w = null, label = null, onTap = null, opts = null):
	var z = CONFIG.barZoom()
	btn((CONFIG.W - (right * z)), CONFIG.lift(7.0), (w * z), (40.0 * z), label, onTap, "#ff5a4a", opts)

static func zoom():
	if G.includes(["map", "playing", "tutorial", "loading"], App.screen):
		return 1.0
	var most = (1.05 if ((App.screen == "levels") and (Save.data.get("unlocked") > 10.0)) else (G.i(WIDE, App.screen) if G.t(G.i(WIDE, App.screen)) else 1.03))
	return min((1.0 + (CONFIG.VIEW.get("y") * 0.004)), most)

static func px(x = null):
	return ((CONFIG.W / 2.0) + ((x - (CONFIG.W / 2.0)) / float(zoom())))

static func py(y = null):
	return ((CONFIG.H / 2.0) + ((y - (CONFIG.H / 2.0)) / float(zoom())))

static func render(ctx = null, app = null, t = null):
	var POP = ["levels", "upgrades", "regulars", "reviews", "code", "book", "cheats", "shop", "styles", "awards", "daily", "missions", "settings", "paused", "howto", "confirmReset", "confirmQuit", "results", "welcome", "tutdone"]
	var age_2 = (max(0.0, (G.now() - openT)) / 1000.0)
	age = age_2
	if G.includes(POP, App.screen):
		GUI.tint(ctx)
	ctx.save()
	var z = zoom()
	if (z > 1.0):
		ctx.translate((CONFIG.W / 2.0), (CONFIG.H / 2.0))
		ctx.scale(z, z)
		ctx.translate(((-CONFIG.W) / 2.0), ((-CONFIG.H) / 2.0))
	if (G.includes(POP, App.screen) and (age_2 < 0.3)):
		var k = ((age_2 / 0.3) - 1.0)
		var s = (0.8 + (0.2 * ((1.0 + (((2.7 * k) * k) * k)) + ((1.7 * k) * k))))
		ctx.globalAlpha = min(1.0, (age_2 / 0.1))
		ctx.translate((CONFIG.W / 2.0), (CONFIG.H / 2.0))
		ctx.scale(s, s)
		ctx.translate(((-CONFIG.W) / 2.0), ((-CONFIG.H) / 2.0))
	drawScreen(ctx, App, t)
	drawButtons(ctx, t)
	if (((App.screen == "map") and (mapT < 5.5)) and (not G.t(shopCard))):
		ctx.globalAlpha = min(1.0, ((5.5 - mapT) * 1.5))
		Art.rr(ctx, 260.0, 66.0, 440.0, 34.0, 17.0)
		ctx.fillStyle = "rgba(80,34,6,.88)"
		ctx.fill()
		ctx.lineWidth = 3.0
		ctx.strokeStyle = "#ffb84a"
		ctx.stroke()
		GUI.fit(ctx, "Tap a restaurant to buy it. Drag to move. Pinch or scroll to zoom.", 480.0, 83.0, 17.5, 415.0, "#ffffff", "center", 0.0, 600.0)
	ctx.restore()
	Secrets.drawParty(ctx)
	Secrets.drawPaper(ctx)
	Eggs.drawNote(ctx)
	var m = mouse

static func drawButtons(ctx = null, t = null):
	var now = G.now()
	var mouse_2 = ([px(G.i(mouse, 0.0)), py(G.i(mouse, 1.0))] if G.t(mouse) else mouse)
	var _t1 = func(b = null, p = null):
		return ((G.i(p, 1.0) <= (b.get("y") + b.get("h"))) if (((G.t(p) and (G.i(p, 0.0) >= b.get("x"))) and (G.i(p, 0.0) <= (b.get("x") + b.get("w")))) and (G.i(p, 1.0) >= b.get("y"))) else ((G.i(p, 1.0) >= b.get("y")) if ((G.t(p) and (G.i(p, 0.0) >= b.get("x"))) and (G.i(p, 0.0) <= (b.get("x") + b.get("w")))) else ((G.i(p, 0.0) <= (b.get("x") + b.get("w"))) if (G.t(p) and (G.i(p, 0.0) >= b.get("x"))) else ((G.i(p, 0.0) >= b.get("x")) if G.t(p) else p))))
	var over = _t1
	for b_2 in buttons:
		if G.t(b_2.get("arrow")):
			drawArrow(ctx, b_2)
			continue
		var squash = (over.call(b_2, press) if (G.t(press) and ((now - G.i(press, 2.0)) < 130.0)) else (((now - G.i(press, 2.0)) < 130.0) if G.t(press) else press))
		var hot = (over.call(b_2, mouse_2) if (not G.t(b_2.get("disabled"))) else (not G.t(b_2.get("disabled"))))
		var k = (0.92 if G.t(squash) else (1.035 if G.t(hot) else ((1.0 + (0.02 * sin((t * 4.0)))) if G.t(b_2.get("pulse")) else 1.0)))
		ctx.save()
		ctx.translate((b_2.get("x") + (b_2.get("w") / 2.0)), (b_2.get("y") + (b_2.get("h") / 2.0)))
		ctx.scale(k, k)
		ctx.translate(((-b_2.get("x")) - (b_2.get("w") / 2.0)), ((-b_2.get("y")) - (b_2.get("h") / 2.0)))
		if G.t(b_2.get("draw")):
			G.m(b_2, "draw", [ctx, b_2])
		else:
			GUI.Art_button(ctx, b_2.get("x"), b_2.get("y"), b_2.get("w"), b_2.get("h"), b_2.get("label"), (b_2.get("size") if G.t(b_2.get("size")) else 26.0), b_2.get("color"), b_2.get("disabled"), b_2)
		if (G.t(b_2.get("alert")) and (App.screen == "map")):
			drawAlert(ctx, b_2, t)
		ctx.restore()
	if (App.screen != "map"):
		for b_3 in buttons:
			if G.t(b_3.get("alert")):
				drawAlert(ctx, b_3, t)

static func drawAlert(ctx = null, b = null, t = null):
	var s = max(17.0, min(26.0, (b.get("h") * 0.55)))
	GUI.alert(ctx, ((b.get("x") + b.get("w")) - 5.0), (b.get("y") + 4.0), t, s)

static func hit(x = null, y = null):
	var _t2 = func(b, _p1):
		return ((not G.t(b.get("disabled"))) if (not G.t(b.get("disabled"))) else b.get("arrow"))
	var list = G.filter(G.reverse(G.slice(buttons)), _t2)
	var _t5 = func(p = null):
		var _t4 = func(b_2, _p3):
			return ((y <= ((b_2.get("y") + b_2.get("h")) + p)) if (((((not G.t(p)) or G.t(b_2.get("pad"))) and (x >= (b_2.get("x") - p))) and (x <= ((b_2.get("x") + b_2.get("w")) + p))) and (y >= (b_2.get("y") - p))) else ((y >= (b_2.get("y") - p)) if ((((not G.t(p)) or G.t(b_2.get("pad"))) and (x >= (b_2.get("x") - p))) and (x <= ((b_2.get("x") + b_2.get("w")) + p))) else ((x <= ((b_2.get("x") + b_2.get("w")) + p)) if (((not G.t(p)) or G.t(b_2.get("pad"))) and (x >= (b_2.get("x") - p))) else ((x >= (b_2.get("x") - p)) if ((not G.t(p)) or G.t(b_2.get("pad"))) else ((not G.t(p)) if (not G.t(p)) else b_2.get("pad"))))))
		return G.find(list, _t4)
	var on = _t5
	return (on.call(0.0) if G.t(on.call(0.0)) else on.call(12.0))

static func tap(x = null, y = null, _p1 = null, _p2 = null):
	var b = hit(x, y)
	if ((not G.t(b)) or G.t(b.get("arrow"))):
		return false
	press = [x, y, G.now()]
	Sfx.play("tap")
	G.c(b.get("onTap"), [])
	return true

static func drawArrow(ctx = null, b = null):
	var _t1 = b.get("arrow")
	var dx = G.at(_t1, 0)
	var dy = G.at(_t1, 1)
	var h = App.hold
	var down = ((G.eq(h.get("dx"), dx) if G.t(dx) else G.eq(h.get("dy"), dy)) if (G.t(h) and (not G.t(b.get("disabled")))) else ((not G.t(b.get("disabled"))) if G.t(h) else h))
	var k = (0.92 if G.t(down) else 1.0)
	ctx.save()
	if G.t(b.get("disabled")):
		ctx.globalAlpha = 0.4
	ctx.translate((b.get("x") + (b.get("w") / 2.0)), (b.get("y") + (b.get("h") / 2.0)))
	ctx.scale(k, k)
	GUI.Art_button(ctx, ((-b.get("w")) / 2.0), ((-b.get("h")) / 2.0), b.get("w"), b.get("h"), "", 10.0, b.get("color"), b.get("disabled"))
	ctx.translate(0.0, -3.0)
	ctx.rotate(atan2(dy, dx))
	ctx.beginPath()
	ctx.moveTo(13.0, 0.0)
	ctx.lineTo(-10.0, -17.0)
	ctx.lineTo(-10.0, 17.0)
	ctx.closePath()
	ctx.lineJoin = "round"
	ctx.lineWidth = 9.0
	ctx.strokeStyle = "#5a2a0a"
	ctx.stroke()
	ctx.lineWidth = 3.0
	ctx.fillStyle = "#ffffff"
	ctx.strokeStyle = ctx.fillStyle
	ctx.stroke()
	ctx.fill()
	ctx.restore()

static func hud(ctx = null, g = null, t = null):
	var z = CONFIG.barZoom()
	ctx.save()
	ctx.translate(0.0, (-CONFIG.VIEW.get("y")))
	ctx.scale(z, z)
	drawBar(ctx, g, t, (CONFIG.W / float(z)))
	ctx.restore()

static func drawBar(ctx = null, g = null, t = null, W = null):
	var V = CONFIG.VIEW
	var row = 27.0
	var ex = ((V.get("x") + 30.0) if (V.get("x") > 0.0) else 0.0)
	var _t1 = func(d = null, y = null, h = null, r = null):
		return Art.rr(ctx, (d - ex), y, ((W - (2.0 * d)) + (2.0 * ex)), h, r)
	var bar = _t1
	var _t2 = func():
		bar.call(6.0, 5.0, 44.0, 20.0)
		ctx.fillStyle = "#e07a14"
		ctx.fill()
	GUI.shade(ctx, 8.0, 3.0, _t2)
	bar.call(6.0, 5.0, 44.0, 20.0)
	ctx.fillStyle = SkinArt.lin(ctx, 0.0, 5.0, 0.0, 49.0, [[0.0, "#ffd27a"], [0.5, "#ffa53a"], [0.54, "#f89428"], [1.0, "#e67818"]])
	ctx.fill()
	bar.call(10.0, 8.5, 37.0, 16.0)
	ctx.lineWidth = 2.0
	ctx.strokeStyle = "rgba(255,255,255,.5)"
	ctx.stroke()
	bar.call(6.0, 5.0, 44.0, 20.0)
	ctx.lineWidth = 3.5
	ctx.strokeStyle = GUI.INK
	ctx.stroke()
	ctx.beginPath()
	ctx.arc(32.0, row, 21.0, 0.0, 7.0)
	ctx.fillStyle = GUI.gloss(ctx, "#2a9cf0", 6.0, 42.0)
	ctx.fill()
	ctx.lineWidth = 3.5
	ctx.strokeStyle = GUI.INK
	ctx.stroke()
	ctx.beginPath()
	ctx.arc(32.0, row, 17.0, 0.0, 7.0)
	ctx.lineWidth = 2.0
	ctx.strokeStyle = "rgba(255,255,255,.6)"
	ctx.stroke()
	Sprites.Art_text(ctx, "LEVEL", 32.0, (row - 9.0), 8.5, "#ffffff", "center", 2.0, 900.0)
	GUI.fit(ctx, (G.s(g.get("level"))), 32.0, (row + 5.0), 21.0, 28.0, "#ffffff", "center", 4.0)
	var was = (g.get("shown") if G.t(g.get("shown")) else 0.0)
	g.shown = (g.get("earned") if (abs((g.get("earned") - was)) < 0.6) else (was + ((g.get("earned") - was) * 0.14)))
	var x0 = 80.0
	var bw = 232.0
	var S = CONFIG.starsAt
	var q = (g.get("shown") / float(g.get("target")))
	var full = (((q / float(G.i(S, 0.0))) * 0.62) if (q < G.i(S, 0.0)) else ((0.62 + ((0.19 * (q - G.i(S, 0.0))) / float((G.i(S, 1.0) - G.i(S, 0.0))))) if (q < G.i(S, 1.0)) else (0.81 + ((0.19 * (q - G.i(S, 1.0))) / float((G.i(S, 2.0) - G.i(S, 1.0)))))))
	var pass_ = (g.get("earned") >= g.get("target"))
	GUI.bar(ctx, x0, (row - 13.0), bw, 26.0, full, ("#4cc832" if G.t(pass_) else "#ffb81e"))
	GUI.icon(ctx, "coin", x0, row, (18.0 * (1.12 if (not G.eq(g.get("shown"), g.get("earned"))) else 1.0)))
	Sprites.Art_text(ctx, GUI.num(g.get("shown")), (x0 + 26.0), (row + 1.0), 19.0, "#ffffff", "left", 4.0, 900.0)
	var tx = ((x0 + 32.0) + GUI.width(ctx, GUI.num(g.get("shown")), 19.0))
	if (tx < (x0 + 112.0)):
		GUI.fit(ctx, ("/ " + G.s(GUI.num(g.get("target")))), tx, (row + 2.0), 14.0, ((x0 + 122.0) - tx), "#ffe9c4", "left", 3.0)
	var _t3 = func(k, i):
		var on = (g.get("earned") >= (k * g.get("target")))
		GUI.icon(ctx, "star", ((x0 + 2.0) + ((bw - 12.0) * G.i([0.62, 0.81, 1.0], i))), (row - 1.0), ((13.0 + sin(((t * 5.0) + i))) if G.t(on) else 11.0), (not G.t(on)))
	G.forEach(CONFIG.starsAt, _t3)
	Boosts.drawSign(ctx, t, g)
	var low = (g.get("time") < 15.0)
	var beat = ((1.0 + (0.08 * sin((t * 12.0)))) if G.t(low) else 1.0)
	GUI.bar(ctx, 346.0, (row - 13.0), 92.0, 26.0, (1.0 if (G.t(low) or G.t(g.get("rush"))) else 0.0), ("#e8382c" if G.t(low) else "#d8309a"))
	GUI.icon(ctx, "clock", 348.0, row, (18.0 * beat))
	Sprites.Art_text(ctx, clock(g.get("time")), 400.0, (row + 1.0), 19.0, "#ffffff", "center", 4.0, 900.0)
	var gx = 468.0
	var gw = ((W - 76.0) - gx)
	var hot = (g.get("fever") > 0.0)
	var grad = SkinArt.lin(ctx, gx, 0.0, (gx + gw), 0.0, ([[0.0, "#ff4fa0"], [fmod((t * 0.7), 1.0), "#ffd23f"], [1.0, "#ff4fa0"]] if G.t(hot) else [[0.0, "#ffd23f"], [0.6, "#ff8a1a"], [1.0, "#ff3a3a"]]))
	GUI.bar(ctx, gx, (row - 13.0), gw, 26.0, (g.get("heat") / 100.0), grad)
	GUI.icon(ctx, "flame", (gx + 2.0), (row - 1.0), ((21.0 + (2.0 * sin((t * 12.0)))) if G.t(hot) else 18.0))
	var combo = (g.get("combo") > 0.0)
	var mid = ((gx + ((gw - (96.0 if G.t(combo) else 0.0)) / 2.0)) + 8.0)
	GUI.fit(ctx, (("FEVER! DOUBLE TIPS  " + G.s(ceil(g.get("fever"))) + "s") if G.t(hot) else "HEAT"), mid, (row + 1.0), (17.0 if G.t(hot) else 15.0), (gw - (140.0 if G.t(combo) else 50.0)), "#ffffff", "center", 4.0)
	if G.t(combo):
		var mult = min(g.get("comboMax"), (1.0 + (g.get("combo") * g.get("comboStep"))))
		var cx = ((gx + gw) - 94.0)
		var k_2 = max(0.0, min(1.0, (g.get("comboT") / float(CONFIG.COMBO_WINDOW))))
		Art.rr(ctx, cx, (row - 12.0), 92.0, 24.0, 12.0)
		ctx.fillStyle = GUI.gloss(ctx, "#ff4f9a", (row - 12.0), 24.0)
		ctx.fill()
		ctx.lineWidth = 2.5
		ctx.strokeStyle = GUI.INK
		ctx.stroke()
		GUI.fit(ctx, ("COMBO x" + G.s(G.replace(G.toFixed(mult, 2.0), "0$", ""))), (cx + 46.0), (row - 1.0), 14.0, 82.0, "#ffffff", "center", 3.0)
		ctx.fillStyle = "#ffe45a"
		ctx.fillRect((cx + 12.0), (row + 7.0), (68.0 * k_2), 2.5)

static func build(app = null, _p1 = null):
	buttons = []
	var C = CONFIG.COLORS
	var W = CONFIG.W
	var H = CONFIG.H
	var col = 600.0
	var cw = 300.0
	var _t2 = App.screen
	if _t2 == "title":
		Awards.check()
		var _t3 = func():
			return App.loadLevel(Save.data.get("unlocked"))
		btn(col, 78.0, cw, 84.0, "PLAY", _t3, C.get("green"), {"size": 40.0, "icon": "play", "iconSize": 22.0, "sub": ("LEVEL " + G.s(Save.data.get("unlocked"))), "pulse": true})
		var _t4 = func():
			return App.openMap()
		var _t5 = func():
			return App.go("upgrades")
		var _t6 = func():
			page = floor(((Save.data.get("unlocked") - 1.0) / 12.0))
			App.go("levels")
		var _t8 = func(_t7, i):
			var l = G.at(_t7, 0)
			var icon = G.at(_t7, 1)
			var c = G.at(_t7, 2)
			var f = G.at(_t7, 3)
			var alert = G.at(_t7, 4)
			return btn((col + (i * 103.0)), 174.0, 94.0, 92.0, l, f, c, {"size": 17.0, "icon": icon, "tile": true, "alert": alert})
		G.forEach([["MAP", "map", C.get("yellow"), _t4, canBuyShop()], ["UPGRADES", "upgrade", C.get("cyan"), _t5, canUpgrade()], ["LEVELS", "levels", "#a86af0", _t6]], _t8)
		var _t11 = func(_t9, i_2):
			var k = G.at(_t9, 0)
			var d = G.at(_t9, 1)
			var on = G.eq(CONFIG.diff(), d)
			var _t10 = func():
				Save.data.difficulty = k
				Sprites.CONFIG_useShop(Save.data.get("shop"))
				Save.write()
				build(App)
			btn(((col + 14.0) + (i_2 * 92.0)), 312.0, 88.0, 38.0, d.get("label"), _t10, (G.i([C.get("green"), C.get("yellow"), C.get("red")], i_2) if G.t(on) else "#ffffff"), {"size": 17.0})
		G.forEach(G.o_entries(CONFIG.DIFFICULTY), _t11)
		var _t12 = func():
			return App.go("shop")
		btn(col, 402.0, 90.0, 52.0, "SHOP", _t12, "#ff8a1a", {"size": 20.0, "icon": "coin", "iconSize": 13.0})
		var _t13 = func():
			return Styles.open(App)
		btn((col + 96.0), 402.0, 96.0, 52.0, "STYLES", _t13, "#a86af0", {"size": 18.0, "icon": "star", "iconSize": 12.0, "alert": (not G.t(Save.data.get("styled")))})
		var _t14 = func():
			friend = -1.0
			App.go("regulars")
		btn((col + 198.0), 402.0, 102.0, 52.0, "REGULARS", _t14, C.get("pink"), {"size": 15.0, "icon": "heart", "iconSize": 11.0, "alert": Regulars.news()})
		var _t15 = func():
			Awards.check()
			App.go("awards")
		btn(col, 462.0, 162.0, 46.0, "ACHIEVEMENTS", _t15, C.get("yellow"), {"size": 17.0, "icon": "trophy", "iconSize": 13.0, "alert": Awards.ready()})
		var _t16 = func():
			return Tutorial.start()
		btn((col + 170.0), 462.0, 130.0, 46.0, "TUTORIAL", _t16, C.get("cyan"), {"size": 19.0, "icon": "help"})
		var _t17 = func():
			return Reviews.open(App)
		btn(169.0, 336.0, 262.0, 34.0, "WHAT CUSTOMERS THINK", _t17, "#ffffff", {"draw": drawNothing})
		var _t18 = func():
			return openSettings(App)
		btn(24.0, 478.0, 54.0, 54.0, "", _t18, C.get("cyan"), {"icon": "gear", "round": true, "alert": Secrets.news()})
		var _t19 = func():
			return Missions.open(App, "title")
		btn(24.0, 354.0, 130.0, 52.0, "MISSIONS", _t19, "#12a8a0", {"size": 17.0, "icon": "mission", "iconSize": 15.0, "alert": Missions.anyReady()})
		var _t20 = func():
			return App.go("daily")
		btn(24.0, 414.0, 130.0, 52.0, "TODAY", _t20, "#a86af0", {"size": 22.0, "icon": "gift", "iconSize": 17.0, "alert": Daily.news()})
		var _t21 = func():
			return App.go("confirmReset")
		btn(90.0, 485.0, 104.0, 42.0, "RESET", _t21, "#ffffff", {"size": 17.0, "icon": "retry"})
	elif _t2 == "map":
		if G.t(shopCard):
			buildCard(App)
		else:
			var V = CONFIG.VIEW
			var ex = CONFIG.edgeX()
			var top = (-V.get("y"))
			var low = (H + V.get("y"))
			setSigns()
			for _t22 in shopList():
				var id = G.at(_t22, 0)
				var sh = G.at(_t22, 1)
				if (not G.t(signLevel(id, sh))):
					continue
				var own = Save.owns(id)
				var cur = G.eq(Save.data.get("shop"), id)
				var can = (Save.data.get("coins") >= sh.get("cost"))
				var k_2 = tagScale()
				var x = (((sh.get("map").get("x") - mapX) * mapZ) - (54.0 * k_2))
				var y = ((((sh.get("map").get("y") - mapY) * mapZ) + (27.0 * mapZ)) + (39.0 * k_2))
				if (((((x < ((-108.0 * k_2) - V.get("x"))) or (x > (W + V.get("x")))) or (y < ((-36.0 * k_2) - V.get("y")))) or (y > (H + V.get("y")))) or ((y < (62.0 - V.get("y"))) and ((x < (310.0 - ex)) or (x > ((W - 300.0) + ex))))):
					continue
				var label = ("HERE" if G.t(cur) else ("GO" if G.t(own) else (G.s(("BUY " if G.t(can) else "")) + G.s(CONFIG.CURRENCY) + G.s(GUI.num(sh.get("cost"))))))
				var _t23 = func():
					if G.t(own):
						if (not G.t(cur)):
							Save.switchShop(id)
						App.go("title")
					else:
						openCard(id)
				btn(x, y, (108.0 * k_2), (34.0 * k_2), label, _t23, (C.get("green") if G.t(cur) else (C.get("cyan") if G.t(own) else (C.get("yellow") if G.t(can) else "#b5a999"))), {"size": (18.0 * k_2), "alert": (can if (not G.t(own)) else (not G.t(own))), "pad": true})
			var _t24 = func():
				return App.go("title")
			btn((20.0 - ex), (low - 64.0), 150.0, 50.0, "BACK", _t24, "#ffffff", {"size": 21.0, "icon": "back"})
			var _t25 = func(x_2 = null, y_2 = null, w = null, h = null, dx = null, dy = null, end = null):
				return btn(x_2, y_2, w, h, "", null, C.get("yellow"), {"arrow": [dx, dy], "disabled": end})
			var arrow = _t25
			var _t26 = clampMap(-1000000000.0, -1000000000.0)
			var x0 = G.at(_t26, 0)
			var y0 = G.at(_t26, 1)
			var _t27 = clampMap(1000000000.0, 1000000000.0)
			var x1 = G.at(_t27, 0)
			var y1 = G.at(_t27, 1)
			arrow.call((10.0 - ex), 228.0, 60.0, 84.0, -1.0, 0.0, (mapX <= (x0 + 0.01)))
			arrow.call(((W - 70.0) + ex), 228.0, 60.0, 84.0, 1.0, 0.0, (mapX >= (x1 - 0.01)))
			arrow.call(((W / 2.0) - 42.0), (top + 8.0), 84.0, 56.0, 0.0, -1.0, (mapY <= (y0 + 0.01)))
			arrow.call(((W / 2.0) - 42.0), (low - 64.0), 84.0, 56.0, 0.0, 1.0, (mapY >= (y1 - 0.01)))
			var goal = nextShop()
			if G.t(goal):
				var _t28 = func():
					return openCard(goal)
				btn((180.0 - ex), (low - 62.0), 248.0, 48.0, "", _t28, C.get("yellow"), {"draw": drawGoal, "goal": goal, "alert": (Save.data.get("coins") >= G.i(CONFIG.SHOPS, goal).get("cost"))})
			var z = (zoomGoal if G.t(zoomGoal) else {"z": mapZ}).get("z")
			var _t29 = func():
				return zoomMap((1.0 / 1.35))
			btn(((W - 148.0) + ex), (low - 68.0), 64.0, 56.0, "", _t29, C.get("cyan"), {"icon": "minus", "disabled": (z <= (minZoom() + 0.001))})
			var _t30 = func():
				return zoomMap(1.35)
			btn(((W - 78.0) + ex), (low - 68.0), 64.0, 56.0, "", _t30, C.get("cyan"), {"icon": "plus", "disabled": (z >= (MAX_ZOOM - 0.001))})
	elif _t2 == "welcome":
		var _t31 = func():
			return Tutorial.start()
		btn(436.0, 346.0, 198.0, 58.0, "SHOW ME HOW", _t31, C.get("green"), {"size": 21.0, "icon": "play", "pulse": true})
		var _t32 = func():
			return Tutorial.skip()
		btn(646.0, 346.0, 100.0, 58.0, "SKIP", _t32, "#ffffff", {"size": 21.0})
	elif _t2 == "tutorial":
		var _t33 = func():
			return Tutorial.skip()
		barBtn(66.0, 56.0, "SKIP", _t33, {"size": (16.0 * CONFIG.barZoom())})
	elif _t2 == "tutdone":
		var _t34 = func():
			return App.loadLevel(Save.data.get("unlocked"))
		btn(426.0, 332.0, 328.0, 54.0, ("PLAY LEVEL " + G.s(Save.data.get("unlocked"))), _t34, C.get("green"), {"size": 24.0, "icon": "play", "pulse": true})
		var _t35 = func():
			return Tutorial.start(true)
		btn(426.0, 394.0, 166.0, 48.0, "TRIAL AGAIN", _t35, C.get("yellow"), {"size": 18.0, "icon": "retry"})
		var _t36 = func():
			return App.go("title")
		btn(600.0, 394.0, 154.0, 48.0, "MAIN MENU", _t36, "#ffffff", {"size": 18.0, "icon": "home"})
	elif _t2 == "daily":
		Daily.build(UI, App)
	elif _t2 == "missions":
		Missions.build(UI, App)
	elif _t2 == "reviews":
		Reviews.build(UI, App)
	elif _t2 == "code":
		Secrets.build(UI, App)
	elif _t2 == "book":
		Secrets.buildBook(UI, App)
	elif _t2 == "cheats":
		Secrets.buildCheats(UI, App)
	elif _t2 == "styles":
		Styles.build(UI, App)
	elif _t2 == "awards":
		var _t38 = func(T, i_3):
			var _t37 = func():
				awardTab = i_3
				build(App)
			return btn((168.0 + (i_3 * 212.0)), 88.0, 200.0, 38.0, T.get("name"), _t37, (T.get("color") if G.eq(i_3, awardTab) else "#ffffff"), {"size": 20.0, "alert": (Awards.readyIn(i_3) if (not G.eq(i_3, awardTab)) else (not G.eq(i_3, awardTab)))})
		G.forEach(Awards.TIERS, _t38)
		var _t40 = func(a, _p39):
			return G.eq(a.get("tier"), awardTab)
		var _t42 = func(a_2, i_4):
			if (Awards.state(a_2) == 1.0):
				var _t41 = func():
					if G.t(Awards.claim(a_2)):
						Sfx.play("award")
						build(App)
				btn(((42.0 + (fmod(i_4, 3.0) * 296.0)) + 12.0), ((134.0 + (floor((i_4 / 3.0)) * 122.0)) + 76.0), 262.0, 34.0, "GET PRIZE", _t41, C.get("green"), {"size": 19.0, "icon": "trophy", "pulse": true})
		G.forEach(G.filter(Awards.LIST, _t40), _t42)
		var _t44 = func(b, i_5):
			var on_2 = G.eq(Save.data.get("armed"), b.get("key"))
			var _t43 = func():
				Boosts.toggle(b.get("key"))
				build(App)
			btn(((42.0 + (i_5 * 443.0)) + 332.0), 394.0, 90.0, 40.0, ("ON" if G.t(on_2) else "USE"), _t43, (C.get("green") if G.t(on_2) else C.get("yellow")), {"size": 20.0, "disabled": (not G.t(Boosts.have(b.get("key"))))})
		G.forEach(Boosts.PRIZES, _t44)
		var _t45 = func():
			return App.go("title")
		btn(370.0, 478.0, 220.0, 52.0, "BACK", _t45, "#ffffff", {"size": 23.0, "icon": "back"})
	elif _t2 == "shop":
		var _t47 = func(b_2, i_6):
			var full = (Boosts.have(b_2.get("key")) >= Boosts.MAX)
			var _t46 = func():
				if G.t(Boosts.buy(b_2)):
					Sfx.play("cash")
					build(App)
			btn((78.0 + (i_6 * 280.0)), 288.0, 244.0, 42.0, ("FULL" if G.t(full) else GUI.num(Boosts.cost(b_2))), _t46, C.get("green"), {"disabled": (not G.t(Boosts.canBuy(b_2))), "size": 24.0, "icon": ("check" if G.t(full) else "coin")})
		G.forEach(Boosts.ITEMS, _t47)
		var _t48 = func():
			return App.go("title")
		btn(370.0, 404.0, 220.0, 52.0, "BACK", _t48, "#ffffff", {"size": 23.0, "icon": "back"})
	elif _t2 == "regulars":
		if (friend >= 0.0):
			var _t49 = func():
				friend = -1.0
				build(App)
			btn(370.0, 444.0, 220.0, 52.0, "BACK", _t49, "#ffffff", {"size": 23.0, "icon": "back"})
		else:
			var _t51 = func(i_7, k_3):
				var r = G.i(Regulars.LIST, i_7)
				if G.t(Regulars.visits(i_7)):
					var _t50 = func():
						friend = i_7
						Regulars.read(i_7)
						build(App)
					btn((42.0 + (fmod(k_3, 3.0) * 296.0)), (76.0 + (floor((k_3 / 3.0)) * 96.0)), 286.0, 90.0, r.get("name"), _t50, "#ffffff", {"draw": drawNothing, "alert": Regulars.fresh(i_7)})
			G.forEach(Regulars.here(), _t51)
			var _t52 = func():
				return App.go("title")
			btn(370.0, 478.0, 220.0, 52.0, "BACK", _t52, "#ffffff", {"size": 23.0, "icon": "back"})
	elif _t2 == "confirmReset":
		var _t53 = func():
			Save.reset()
			App.go("title")
		btn(300.0, 318.0, 172.0, 60.0, "ERASE", _t53, C.get("red"), {"size": 24.0, "icon": "trash"})
		var _t54 = func():
			return App.go("title")
		btn(488.0, 318.0, 172.0, 60.0, "KEEP", _t54, C.get("green"), {"size": 24.0, "icon": "check"})
	elif _t2 == "levels":
		var pages = max(1.0, ceil(((Save.data.get("unlocked") + 2.0) / 12.0)))
		page = max(0.0, min((pages - 1.0), page))
		for i_8 in range(0, G.up(12.0)):
			var lv = (((page * 12.0) + i_8) + 1.0)
			var x_3 = (126.0 + (fmod(i_8, 6.0) * 120.0))
			var y_3 = (128.0 + (floor((i_8 / 6.0)) * 146.0))
			var open = (lv <= Save.data.get("unlocked"))
			var _t55 = func():
				return App.loadLevel(lv)
			btn(x_3, y_3, 108.0, 128.0, (G.s(lv)), _t55, (C.get("green") if G.eq(lv, Save.data.get("unlocked")) else "#ffb31a"), {"disabled": (not G.t(open)), "stars": (G.i(Save.data.get("stars"), lv) if G.t(G.i(Save.data.get("stars"), lv)) else 0.0), "draw": drawLevel, "pulse": G.eq(lv, Save.data.get("unlocked"))})
		if (page > 0.0):
			var _t56 = func():
				page -= 1.0
				build(App)
			btn(34.0, 240.0, 56.0, 56.0, "", _t56, C.get("cyan"), {"icon": "prev", "round": true})
		if (page < (pages - 1.0)):
			var _t57 = func():
				page += 1.0
				build(App)
			btn((W - 90.0), 240.0, 56.0, 56.0, "", _t57, C.get("cyan"), {"icon": "next", "round": true})
		var _t58 = func():
			return App.go("title")
		btn(380.0, 456.0, 200.0, 54.0, "BACK", _t58, "#ffffff", {"size": 24.0, "icon": "back"})
	elif _t2 == "playing":
		var _t59 = func():
			return App.go("paused")
		barBtn(60.0, 48.0, "", _t59, {"icon": "pause"})
	elif _t2 == "paused":
		var _t60 = func():
			return App.go("playing")
		btn(330.0, 184.0, 300.0, 66.0, "RESUME", _t60, C.get("green"), {"size": 30.0, "icon": "play", "pulse": true})
		var _t61 = func():
			return App.loadLevel(App.game.get("level"), (App.game.get("twist") != ""))
		btn(330.0, 260.0, 300.0, 52.0, "RESTART LEVEL", _t61, C.get("yellow"), {"size": 22.0, "icon": "retry"})
		var _t62 = func():
			return App.go("howto")
		btn(330.0, 322.0, 300.0, 52.0, "HOW TO PLAY", _t62, C.get("cyan"), {"size": 22.0, "icon": "help"})
		var _t63 = func():
			return openSettings(App)
		btn(330.0, 384.0, 146.0, 52.0, "SETTINGS", _t63, "#a86af0", {"size": 18.0, "icon": "gear"})
		var _t64 = func():
			return App.go("confirmQuit")
		btn(484.0, 384.0, 146.0, 52.0, "MAIN MENU", _t64, C.get("pink"), {"size": 18.0, "icon": "home"})
	elif _t2 == "settings":
		var _t65 = func():
			Save.flipMusic()
			build(App)
		btn(618.0, 196.0, 92.0, 48.0, ("OFF" if G.t(Sfx.musicOff) else "ON"), _t65, ("#ffffff" if G.t(Sfx.musicOff) else C.get("green")), {"size": 22.0})
		var _t66 = func():
			Save.flipSound()
			build(App)
			Sfx.play("ding")
		btn(618.0, 306.0, 92.0, 48.0, ("OFF" if G.t(Sfx.muted) else "ON"), _t66, ("#ffffff" if G.t(Sfx.muted) else C.get("green")), {"size": 22.0})
		var _t67 = func():
			return App.go(App.from)
		btn((254.0 if (App.from == "title") else 370.0), 410.0, 220.0, 54.0, "BACK", _t67, "#ffffff", {"size": 24.0, "icon": "back"})
		if (App.from == "title"):
			var _t68 = func():
				return Secrets.open(App)
			btn(486.0, 410.0, 220.0, 54.0, "SECRET CODE", _t68, "#a86af0", {"size": 21.0, "icon": "lock", "alert": Secrets.news()})
	elif _t2 == "confirmQuit":
		var _t69 = func():
			return App.go("title")
		btn(262.0, 318.0, 210.0, 60.0, "MAIN MENU", _t69, C.get("pink"), {"size": 22.0, "icon": "home"})
		var _t70 = func():
			return App.go("paused")
		btn(488.0, 318.0, 210.0, 60.0, "KEEP PLAYING", _t70, C.get("green"), {"size": 21.0, "icon": "play"})
	elif _t2 == "howto":
		var _t71 = func():
			return App.go("paused")
		btn(380.0, 474.0, 200.0, 52.0, "BACK", _t71, "#ffffff", {"size": 24.0, "icon": "back"})
	elif _t2 == "results":
		var g = App.game
		var won = (g.get("earned") >= g.get("target"))
		var y_4 = (112.0 if G.t(won) else 142.0)
		if G.t(won):
			var _t72 = func():
				return App.loadLevel((g.get("level") + 1.0))
			btn(622.0, y_4, 264.0, 76.0, "NEXT LEVEL", _t72, C.get("green"), {"size": 28.0, "icon": "play", "pulse": true})
			y_4 += 90.0
		var _t73 = func():
			return App.loadLevel(g.get("level"), ((g.get("twist") != "") and (not G.t(won))))
		btn(622.0, y_4, 264.0, 64.0, "PLAY AGAIN", _t73, C.get("yellow"), {"size": 24.0, "icon": "retry", "pulse": (not G.t(won))})
		y_4 += 78.0
		var _t74 = func():
			return App.go("upgrades")
		btn(622.0, y_4, 264.0, 64.0, "UPGRADES", _t74, C.get("cyan"), {"size": 24.0, "icon": "upgrade", "alert": canUpgrade()})
		y_4 += 78.0
		var prize = Missions.anyReady()
		var _t75 = func():
			return App.go("title")
		btn(622.0, y_4, (128.0 if G.t(prize) else 264.0), 54.0, ("MENU" if G.t(prize) else "MAIN MENU"), _t75, "#ffffff", {"size": 20.0, "icon": "home", "alert": (canBuyShop() if G.t(canBuyShop()) else Awards.ready())})
		if G.t(prize):
			var _t76 = func():
				return Missions.open(App, "results")
			btn(758.0, y_4, 128.0, 54.0, "MISSION", _t76, "#12a8a0", {"size": 16.0, "icon": "mission", "iconSize": 13.0, "alert": true, "pulse": true})
	elif _t2 == "upgrades":
		var _t80 = func(_t77, i_9):
			var key = G.at(_t77, 0)
			var u = G.at(_t77, 1)
			var lvl = Save.upg(key)
			var max_ = (lvl >= G.n(u.get("costs")))
			var cost = G.i(u.get("costs"), lvl)
			if (G.t(max_) or G.t(CONFIG.barred(key))):
				return
			var _t78 = upgSpot(i_9)
			var x_4 = G.at(_t78, 0)
			var y_5 = G.at(_t78, 1)
			var w_2 = G.at(_t78, 2)
			var _t79 = func():
				Save.data.coins -= cost
				Save.setUpg(key, (lvl + 1.0))
				Sfx.play("cash")
				build(App)
			btn(((x_4 + w_2) - 122.0), (y_5 + 40.0), 114.0, 30.0, GUI.num(cost), _t79, C.get("green"), {"disabled": (Save.data.get("coins") < cost), "size": 20.0, "icon": "coin", "alert": (Save.data.get("coins") >= cost)})
		G.forEach(CONFIG.shopUpgrades(), _t80)
		var _t81 = func():
			return (App.go("results") if (G.t(App.game) and G.t(App.game.get("over"))) else App.go("title"))
		btn(370.0, 478.0, 220.0, 52.0, ("CONTINUE" if (G.t(App.game) and G.t(App.game.get("over"))) else "BACK"), _t81, "#ffffff", {"size": 23.0, "icon": ("play" if (G.t(App.game) and G.t(App.game.get("over"))) else "back")})

static func openSettings(app = null):
	App.from = App.screen
	App.go("settings")

static func grab(x = null, y = null):
	var S = SL
	if ((x < (S.get("x") - 22.0)) or (x > ((S.get("x") + S.get("w")) + 16.0))):
		return false
	slide = ("music" if (abs((y - S.get("music"))) < 26.0) else ("sound" if (abs((y - S.get("sound"))) < 26.0) else ""))
	if (not G.t(slide)):
		return false
	slideTo(x)
	return true

static func slideTo(x = null):
	var S = SL
	Save.setVol((slide == "music"), (floor((max(0.0, min(1.0, ((x - S.get("x")) / float(S.get("w"))))) * 20.0) + 0.5) / 20.0))
	build(App)

static func letGo(_p1 = null, _p2 = null, _p3 = null):
	if (not G.t(slide)):
		return
	if (slide == "sound"):
		Sfx.play("ding")
	slide = ""
	Save.keepSound()

static func drawSettings(ctx = null, TX = null):
	GUI.box(ctx, 216.0, 118.0, 528.0, 270.0, "SETTINGS", "#a050e8")
	var S = SL
	for _t1 in [["MUSIC", "music", S.get("music"), Sfx.musicVol, Sfx.musicOff, "music", "nomusic"], ["SOUND EFFECTS", "sound", S.get("sound"), Sfx.soundVol, Sfx.muted, "sound", "mute"]]:
		var name = G.at(_t1, 0)
		var key = G.at(_t1, 1)
		var y = G.at(_t1, 2)
		var v = G.at(_t1, 3)
		var off = G.at(_t1, 4)
		var on = G.at(_t1, 5)
		var no = G.at(_t1, 6)
		ctx.beginPath()
		ctx.arc(262.0, (y - 6.0), 24.0, 0.0, 7.0)
		ctx.fillStyle = GUI.gloss(ctx, ("#b5a999" if G.t(off) else "#2a9cf0"), (y - 30.0), 48.0)
		ctx.fill()
		ctx.lineWidth = 3.0
		ctx.strokeStyle = GUI.INK
		ctx.stroke()
		GUI.icon(ctx, (no if G.t(off) else on), 262.0, (y - 6.0), 15.0)
		Sprites.Art_text(ctx, name, S.get("x"), (y - 32.0), 19.0, "#d8560e", "left", 0.0, 900.0)
		Sprites.Art_text(ctx, ("OFF" if G.t(off) else (G.s(floor((v * 100.0) + 0.5)) + "%")), (S.get("x") + S.get("w")), (y - 32.0), 19.0, ("#a07a50" if G.t(off) else TX), "right", 0.0, 900.0)
		var k = (0.0 if G.t(off) else v)
		GUI.bar(ctx, (S.get("x") - 8.0), (y - 9.0), (S.get("w") + 16.0), 18.0, (((k * S.get("w")) + 8.0) / float((S.get("w") + 16.0))), ("#b5a999" if G.t(off) else "#4cc832"))
		var x = (S.get("x") + (k * S.get("w")))
		var r = (18.0 if G.eq(slide, key) else 16.0)
		ctx.beginPath()
		ctx.arc(x, y, r, 0.0, 7.0)
		ctx.fillStyle = GUI.gloss(ctx, "#ffb31a", (y - r), (2.0 * r))
		ctx.fill()
		ctx.lineWidth = 3.5
		ctx.strokeStyle = GUI.INK
		ctx.stroke()

static func upgSpot(i = null):
	return [((164.0 + ((i - 12.0) * 346.0)) if (i > 11.0) else (42.0 + (fmod(i, 3.0) * 296.0))), (73.0 + (floor((i / 3.0)) * 77.0)), 286.0]

static func drawLevel(ctx = null, b = null):
	GUI.Art_button(ctx, b.get("x"), b.get("y"), b.get("w"), b.get("h"), "", 10.0, b.get("color"), b.get("disabled"))
	var cx = (b.get("x") + (b.get("w") / 2.0))
	if G.t(b.get("disabled")):
		GUI.icon(ctx, "lock", cx, (b.get("y") + 48.0), 26.0)
		Sprites.Art_text(ctx, b.get("label"), cx, (b.get("y") + 96.0), 24.0, "#ffffff", "center", 5.0, 900.0)
		return
	Sprites.Art_text(ctx, b.get("label"), cx, (b.get("y") + 50.0), 48.0, "#ffffff", "center", 8.0, 900.0)
	Art.rr(ctx, (b.get("x") + 9.0), (b.get("y") + 84.0), (b.get("w") - 18.0), 30.0, 15.0)
	ctx.fillStyle = "rgba(90,42,10,.35)"
	ctx.fill()
	for i in range(0, G.up(3.0)):
		GUI.icon(ctx, "star", (cx + ((i - 1.0) * 28.0)), (b.get("y") + 99.0), 13.0, (i >= b.get("stars")))

static func drawScreen(ctx = null, app = null, t = null):
	var W = CONFIG.W
	var INK = GUI.INK
	var age_2 = age
	var TX = "#6a3410"
	var left = 300.0
	var _t1 = func(f = null):
		var z = zoom()
		ctx.save()
		ctx.translate((W / 2.0), (CONFIG.H / 2.0))
		ctx.scale((1.0 / float(z)), (1.0 / float(z)))
		ctx.translate(((-W) / 2.0), (((-CONFIG.H) / 2.0) - CONFIG.VIEW.get("y")))
		G.c(f, [])
		ctx.restore()
	var corner = _t1
	var _t3 = func():
		var _t2 = func():
			return GUI.chip(ctx, (W - 176.0), 12.0, 156.0, "coin", GUI.num(Save.data.get("coins")))
		return corner.call(_t2)
	var coins = _t3
	var _t4 = App.screen
	if _t4 == "title":
		var sh = CONFIG.shop()
		var d = CONFIG.diff()
		Eggs.drawBall(ctx)
		GUI.logo(ctx, left, (104.0 + (sin((t * 1.6)) * 4.0)), t)
		var w = max(300.0, (GUI.width(ctx, G.toUpperCase(sh.get("name")), 30.0) + 70.0), (GUI.width(ctx, sh.get("tagline"), 18.0, 600.0) + 50.0))
		var _t5 = func():
			Art.rr(ctx, (left - (w / 2.0)), 268.0, w, 74.0, 18.0)
			ctx.fillStyle = "#c9661c"
			ctx.fill()
		GUI.shade(ctx, 8.0, 4.0, _t5)
		Art.rr(ctx, (left - (w / 2.0)), 268.0, w, 74.0, 18.0)
		ctx.fillStyle = SkinArt.lin(ctx, 0.0, 268.0, 0.0, 342.0, [[0.0, "#ffc65c"], [1.0, "#e67818"]])
		ctx.fill()
		ctx.lineWidth = 3.5
		ctx.strokeStyle = INK
		ctx.stroke()
		Art.rr(ctx, ((left - (w / 2.0)) + 6.0), 274.0, (w - 12.0), 36.0, 12.0)
		ctx.fillStyle = GUI.gloss(ctx, sh.get("color"), 274.0, 36.0)
		ctx.fill()
		Sprites.Art_text(ctx, G.toUpperCase(sh.get("name")), left, 293.0, 27.0, "#ffffff", "center", 7.0, 900.0)
		Sprites.Art_text(ctx, sh.get("tagline"), left, 326.0, 17.5, "#5a2408", "center", 0.0, 600.0)
		for _t6 in [[(left - 50.0), 70.0], [(left + 88.0), 40.0]]:
			var x = G.at(_t6, 0)
			var rx = G.at(_t6, 1)
			ctx.beginPath()
			ctx.ellipse(x, 456.0, rx, 12.0, 0.0, 0.0, 7.0)
			ctx.fillStyle = "rgba(90,50,10,.28)"
			ctx.fill()
		Sprites.Art_food(ctx, sh.get("main"), (left - 50.0), 424.0, 1.18)
		Sprites.Art_food(ctx, "soda", (left + 88.0), 430.0, 1.1)
		Reviews.drawPill(ctx, left, 353.0)
		coins.call()
		var _t8 = func():
			var _t7 = func(a, b):
				return (a + b)
			return GUI.chip(ctx, (W - 304.0), 12.0, 112.0, "star", G.reduce(G.o_values(Save.data.get("stars")), _t7, 0.0))
		corner.call(_t8)
		var _t9 = func():
			Art.rr(ctx, 600.0, 278.0, 300.0, 112.0, 20.0)
			ctx.fillStyle = "#c9661c"
			ctx.fill()
		GUI.shade(ctx, 8.0, 4.0, _t9)
		Art.rr(ctx, 600.0, 278.0, 300.0, 112.0, 20.0)
		ctx.fillStyle = SkinArt.lin(ctx, 0.0, 278.0, 0.0, 390.0, [[0.0, "#ffc65c"], [1.0, "#e67818"]])
		ctx.fill()
		ctx.lineWidth = 3.5
		ctx.strokeStyle = INK
		ctx.stroke()
		Sprites.Art_text(ctx, "DIFFICULTY", 750.0, 296.0, 17.0, "#ffffff", "center", 5.0, 900.0)
		Sprites.Art_text(ctx, (G.s(d.get("customers")) + " customers · " + G.s(((G.s(d.get("toppings")) + " toppings · " + G.s(d.get("flavors")) + " drinks") if G.t(d.get("toppings")) else "no toppings · 1 drink"))), 750.0, 362.0, 15.0, "#5a2408", "center", 0.0, 600.0)
		Sprites.Art_text(ctx, (("+" + G.s(floor(((d.get("pay") - 1.0) * 100.0) + 0.5)) + "% shells  ·  " + G.s(("best" if (Save.data.get("difficulty") == "hard") else "better")) + " missions") if (d.get("pay") > 1.0) else "Normal pay  ·  easy missions"), 750.0, 379.0, 15.0, "#ffffff", "center", 4.0, 900.0)
	elif _t4 == "confirmReset":
		GUI.box(ctx, 250.0, 150.0, 460.0, 256.0, "START OVER?")
		GUI.icon(ctx, "sad", (W / 2.0), 222.0, 24.0)
		Sprites.Art_text(ctx, "This erases all your shells, shops and stars.", (W / 2.0), 272.0, 19.0, TX, "center", 0.0, 600.0)
	elif _t4 == "confirmQuit":
		GUI.box(ctx, 232.0, 150.0, 496.0, 256.0, "LEAVE THIS SHIFT?", "#2a9cf0")
		Sprites.Art_text(ctx, "You keep the shells you earned,", (W / 2.0), 232.0, 20.0, TX, "center", 0.0, 600.0)
		Sprites.Art_text(ctx, "but this level won't count.", (W / 2.0), 260.0, 20.0, TX, "center", 0.0, 600.0)
	elif _t4 == "map":
		drawMap(ctx, t)
	elif _t4 == "loading":
		drawLoading(ctx, t)
	elif _t4 == "welcome":
		Tutorial.drawWelcome(ctx, t, TX)
	elif _t4 == "tutorial":
		Tutorial.draw(ctx, t)
	elif _t4 == "tutdone":
		Tutorial.drawDone(ctx, t, TX)
	elif _t4 == "settings":
		drawSettings(ctx, TX)
	elif _t4 == "daily":
		Daily.draw(ctx, t, TX)
		coins.call()
	elif _t4 == "missions":
		Missions.draw(ctx, t, TX)
		coins.call()
	elif _t4 == "reviews":
		Reviews.draw(ctx, t, TX)
		coins.call()
	elif _t4 == "code":
		Secrets.draw(ctx, t, TX)
		coins.call()
	elif _t4 == "book":
		Secrets.drawBook(ctx, t, TX)
		coins.call()
	elif _t4 == "cheats":
		Secrets.drawCheats(ctx, t, TX)
		coins.call()
	elif _t4 == "awards":
		drawAwards(ctx, TX)
		coins.call()
	elif _t4 == "styles":
		Styles.draw(ctx, t, TX)
		coins.call()
	elif _t4 == "shop":
		drawShop(ctx, TX)
		coins.call()
	elif _t4 == "regulars":
		drawRegulars(ctx, t, TX)
		coins.call()
	elif _t4 == "levels":
		GUI.box(ctx, 98.0, 58.0, 764.0, 374.0, "LEVELS", "#a050e8")
		coins.call()
		Sprites.Art_text(ctx, CONFIG.shop().get("name"), 126.0, 108.0, 20.0, TX, "left", 0.0, 900.0)
		var _t10 = func(a_2, b_2):
			return (a_2 + b_2)
		var got = G.reduce(G.o_values(Save.data.get("stars")), _t10, 0.0)
		GUI.icon(ctx, "star", 786.0, 107.0, 13.0)
		Sprites.Art_text(ctx, (G.s(got)), 806.0, 108.0, 20.0, TX, "left", 0.0, 900.0)
	elif _t4 == "paused":
		var g = App.game
		GUI.box(ctx, 296.0, 72.0, 368.0, 388.0, "PAUSED", "#2a9cf0")
		if G.t(g.get("challenge")):
			drawChallenge(ctx, g, 296.0, 472.0, 368.0)
			Missions.drawSmall(ctx, 24.0, 170.0, TX)
		GUI.chip(ctx, 326.0, 132.0, 86.0, "levels", g.get("level"))
		GUI.chip(ctx, 424.0, 132.0, 92.0, "clock", clock(g.get("time")))
		GUI.chip(ctx, 528.0, 132.0, 106.0, "coin", (G.s(GUI.num(g.get("earned"))) + "/" + G.s(GUI.num(g.get("target")))))
	elif _t4 == "howto":
		GUI.box(ctx, 24.0, 36.0, 912.0, 426.0, "HOW TO PLAY", "#2a9cf0")
		var _t12 = func(d_2, _p11):
			return ((d_2.get("kind") == "cook") and (d_2.get("id") != "drinks"))
		var _t14 = func(d_3, _p13):
			return [d_3.get("label"), (("Tap to " + G.s(("smoke" if G.t(d_3.get("smoke")) else "start")) + ". Tap " + G.s((d_3.get("flipLabel") if G.t(d_3.get("flipLabel")) else "FLIP!")) + " halfway or it " + G.s(CONFIG.ruin().get("verb")) + ".") if (d_3.get("twist") == "flip") else ("Tap to start. Tap " + G.s((d_3.get("stirLabel") if G.t(d_3.get("stirLabel")) else "STIR!")) + " or it may " + G.s(("get stuck" if G.t(d_3.get("overLabel")) else "boil over")) + ".")), "main"]
		var cook = G.map(G.filter(CONFIG.STATIONS, _t12), _t14)
		var burger = (CONFIG.shop().get("main") == "burger")
		var custom = CONFIG.customOrders()
		var _t16 = func(_t15, i):
			var h = G.at(_t15, 0)
			var d_4 = G.at(_t15, 1)
			var ic = G.at(_t15, 2)
			var x_2 = (48.0 + (floor((i / 4.0)) * 436.0))
			var y = (82.0 + (fmod(i, 4.0) * 90.0))
			GUI.card(ctx, x_2, y, 428.0, 80.0)
			badge(ctx, (x_2 + 42.0), (y + 40.0), ic)
			Sprites.Art_text(ctx, h, (x_2 + 84.0), (y + 27.0), 21.0, "#d8560e", "left", 0.0, 900.0)
			GUI.fit(ctx, d_4, (x_2 + 84.0), (y + 54.0), 16.5, 332.0, TX, "left", 0.0, 600.0)
		G.forEach((cook + [(["BURGERS", "Drag a bun onto a plate, then drag a patty onto it.", "plate"] if G.t(burger) else ["PLATES", "Drag finished food onto a plate.", "plate"]), ["TOPPINGS", ("Drag exactly the toppings shown onto the food." if G.t(custom) else "Play on MEDIUM or HARD to add toppings!"), "topping"], ["DRINKS", ("Tap to pour. Drag the right flavour over." if G.t(custom) else "Tap to pour. Drag the cup to a customer."), "soda"], ["SERVE", "Drag finished food to the customer who wants it.", "happy"], [CONFIG.keeper(), ("Food goes off! Tap " + G.s(CONFIG.reheatWord()) + " once, or bin it."), "clock"], ["TRASH", "Drag food you do not want into the trash.", "trash"], ["HEAT", "Serve fast to fill it. Full = Double Tips!", "flame"]]), _t16)
	elif _t4 == "results":
		drawResults(ctx, App.game, t, age_2, TX)
	elif _t4 == "upgrades":
		GUI.box(ctx, 24.0, 40.0, 912.0, 428.0, "UPGRADES", "#2a9cf0")
		coins.call()
		var _t17 = func():
			Art.rr(ctx, 24.0, 6.0, 230.0, 28.0, 14.0)
			ctx.fillStyle = CONFIG.shop().get("color")
			ctx.fill()
		GUI.shade(ctx, 5.0, 2.0, _t17)
		Art.rr(ctx, 24.0, 6.0, 230.0, 28.0, 14.0)
		ctx.lineWidth = 3.0
		ctx.strokeStyle = INK
		ctx.stroke()
		GUI.fit(ctx, (G.s(CONFIG.shop().get("name")) + " only"), 139.0, 20.5, 17.0, 208.0, "#ffffff", "center", 5.0)
		var _t20 = func(_t18, i_2):
			var key = G.at(_t18, 0)
			var u = G.at(_t18, 1)
			var lvl = Save.upg(key)
			var n = G.n(u.get("costs"))
			var _t19 = upgSpot(i_2)
			var x_3 = G.at(_t19, 0)
			var y_2 = G.at(_t19, 1)
			var cw = G.at(_t19, 2)
			var sp = (not (not G.t(u.get("key"))))
			var shut = CONFIG.barred(key)
			ctx.globalAlpha = (0.5 if G.t(shut) else 1.0)
			GUI.card(ctx, x_3, y_2, cw, 73.0, sp)
			badge(ctx, (x_3 + 34.0), (y_2 + 29.0), ("star" if G.t(sp) else G.i(UPG_ICONS, key)))
			GUI.fit(ctx, G.replace(u.get("name"), "★ ", ""), (x_3 + 72.0), (y_2 + 15.0), 17.5, (cw - 82.0), ("#a83a08" if G.t(sp) else "#d8560e"), "left")
			GUI.fit(ctx, u.get("desc"), (x_3 + 72.0), (y_2 + 31.0), 14.0, (cw - 94.0), TX, "left", 0.0, 600.0)
			for k in range(0, G.up(n)):
				var w_2 = min(40.0, ((138.0 - ((n - 1.0) * 4.0)) / float(n)))
				var px_2 = ((x_3 + 14.0) + (k * (w_2 + 4.0)))
				Art.rr(ctx, px_2, (y_2 + 55.0), w_2, 12.0, 5.0)
				ctx.fillStyle = (GUI.gloss(ctx, "#4cc832", (y_2 + 55.0), 13.0) if (k < lvl) else "#e8d3ae")
				ctx.fill()
				ctx.lineWidth = 2.0
				ctx.strokeStyle = ("#2a7a1a" if (k < lvl) else "#c9a873")
				ctx.stroke()
			ctx.globalAlpha = 1.0
			if G.t(shut):
				GUI.icon(ctx, "lock", ((x_3 + cw) - 94.0), (y_2 + 55.0), 10.0)
				Sprites.Art_text(ctx, "NOT PICKED", ((x_3 + cw) - 46.0), (y_2 + 56.0), 13.0, "#8a5a2a", "center", 0.0, 900.0)
			if (lvl >= n):
				var mx = ((x_3 + cw) - 106.0)
				Art.rr(ctx, mx, (y_2 + 41.0), 92.0, 28.0, 14.0)
				ctx.fillStyle = GUI.gloss(ctx, "#ffb81e", (y_2 + 41.0), 28.0)
				ctx.fill()
				ctx.lineWidth = 3.0
				ctx.strokeStyle = INK
				ctx.stroke()
				GUI.icon(ctx, "check", (mx + 22.0), (y_2 + 55.0), 10.0)
				Sprites.Art_text(ctx, "MAX", (mx + 58.0), (y_2 + 56.0), 18.0, "#ffffff", "center", 5.0, 900.0)
		G.forEach(CONFIG.shopUpgrades(), _t20)
		var _t21 = func():
			ctx.beginPath()
			ctx.arc(480.0, 417.0, 25.0, 0.0, 7.0)
			ctx.fillStyle = "#ff4f86"
			ctx.fill()
		GUI.shade(ctx, 4.0, 2.0, _t21)
		ctx.beginPath()
		ctx.arc(480.0, 417.0, 25.0, 0.0, 7.0)
		ctx.lineWidth = 3.0
		ctx.strokeStyle = INK
		ctx.stroke()
		Sprites.Art_text(ctx, "OR", 480.0, 418.0, 20.0, "#ffffff", "center", 5.0, 900.0)
		GUI.fit(ctx, "PICK ONE", 92.0, 411.0, 17.0, 116.0, "#a83a08", "center")
		GUI.fit(ctx, "for good!", 92.0, 428.0, 13.0, 116.0, TX, "center", 0.0, 600.0)

static func badge(ctx = null, x = null, y = null, name = null):
	ctx.beginPath()
	ctx.arc(x, y, 27.0, 0.0, 7.0)
	ctx.fillStyle = SkinArt.lin(ctx, 0.0, (y - 27.0), 0.0, (y + 27.0), [[0.0, "#ffe9b8"], [1.0, "#ffc870"]])
	ctx.fill()
	ctx.lineWidth = 3.0
	ctx.strokeStyle = "#d98a3a"
	ctx.stroke()
	if (name == "main"):
		Sprites.Art_food(ctx, CONFIG.shop().get("main"), x, y, 0.5)
	else:
		if (name == "soda"):
			Sprites.Art_food(ctx, "soda", x, (y + 1.0), 0.5)
		else:
			if (name == "topping"):
				Sprites.Art_topping(ctx, G.i(CONFIG.shop().get("toppings"), 0.0), x, y, 1.0)
			else:
				GUI.icon(ctx, name, x, y, 19.0)

static func drawAwards(ctx = null, TX = null):
	GUI.box(ctx, 24.0, 40.0, 912.0, 428.0, "ACHIEVEMENTS", "#a050e8")
	var T = G.i(Awards.TIERS, awardTab)
	var _t2 = func(a, _p1):
		return G.eq(a.get("tier"), awardTab)
	var _t5 = func(a_2, i):
		var x = (42.0 + (fmod(i, 3.0) * 296.0))
		var y = (134.0 + (floor((i / 3.0)) * 122.0))
		var s = Awards.state(a_2)
		var have = min(a_2.get("n"), G.c(a_2.get("now"), []))
		GUI.card(ctx, x, y, 286.0, 116.0, (s == 1.0))
		badge(ctx, (x + 36.0), (y + 37.0), a_2.get("icon"))
		GUI.fit(ctx, a_2.get("name"), (x + 72.0), (y + 18.0), 18.0, 204.0, "#d8560e", "left")
		GUI.fit(ctx, a_2.get("text"), (x + 72.0), (y + 38.0), 14.5, 204.0, TX, "left", 0.0, 600.0)
		var _t4 = func(k, _p3):
			return (" + " + G.s(Boosts.item(k).get("name")))
		GUI.fit(ctx, (G.s(CONFIG.CURRENCY) + G.s(GUI.num(T.get("shells"))) + G.s(G.join(G.map(Awards.gifts(a_2), _t4), ""))), (x + 72.0), (y + 58.0), 13.5, 204.0, "#8a3ac8", "left")
		if (s == 0.0):
			GUI.bar(ctx, (x + 14.0), (y + 81.0), 258.0, 24.0, (have / float(a_2.get("n"))), T.get("color"))
			Sprites.Art_text(ctx, (G.s(GUI.num(have)) + " / " + G.s(GUI.num(a_2.get("n")))), (x + 143.0), (y + 94.0), 15.0, "#ffffff", "center", 4.0, 900.0)
		if (s == 2.0):
			GUI.icon(ctx, "check", (x + 106.0), (y + 93.0), 11.0)
			Sprites.Art_text(ctx, "DONE", (x + 126.0), (y + 94.0), 19.0, "#2a8a1a", "left", 0.0, 900.0)
	G.forEach(G.filter(Awards.LIST, _t2), _t5)
	var _t6 = func(b, i_2):
		var x_2 = (42.0 + (i_2 * 443.0))
		var n = Boosts.have(b.get("key"))
		GUI.card(ctx, x_2, 384.0, 435.0, 62.0, (n > 0.0))
		GUI.icon(ctx, b.get("icon"), (x_2 + 32.0), 415.0, 19.0)
		Sprites.Art_text(ctx, (G.s(b.get("name")) + "  x" + G.s(n)), (x_2 + 62.0), 404.0, 19.0, "#d8560e", "left", 0.0, 900.0)
		GUI.fit(ctx, b.get("desc"), (x_2 + 62.0), 427.0, 14.5, 260.0, TX, "left", 0.0, 600.0)
	G.forEach(Boosts.PRIZES, _t6)

static func drawShop(ctx = null, TX = null):
	GUI.box(ctx, 24.0, 96.0, 912.0, 268.0, "SHOP", "#ff8a1a")
	Sprites.Art_text(ctx, "Boosts work in your next shift", 70.0, 135.0, 17.0, TX, "left", 0.0, 600.0)
	var _t1 = func(b, i):
		var x = (67.0 + (i * 280.0))
		var n = Boosts.have(b.get("key"))
		GUI.card(ctx, x, 154.0, (280.0 - 14.0), 190.0, (n > 0.0))
		badge(ctx, (x + 46.0), 198.0, b.get("icon"))
		GUI.fit(ctx, b.get("name"), (x + 84.0), 188.0, 21.0, 170.0, "#d8560e", "left")
		Sprites.Art_text(ctx, (("You have " + G.s(n)) if G.t(n) else "You have none"), (x + 84.0), 211.0, 15.5, ("#2a8a1a" if G.t(n) else "#a07a50"), "left", 0.0, 600.0)
		GUI.fit(ctx, b.get("desc"), (x + 133.0), 257.0, 18.0, 244.0, TX, "center", 0.0, 600.0)
	G.forEach(Boosts.ITEMS, _t1)

static func drawChallenge(ctx = null, g = null, x = null, y = null, w = null, end = null):
	var c = g.get("challenge")
	GUI.card(ctx, x, y, w, 52.0, c.get("done"))
	GUI.icon(ctx, ("check" if G.t(c.get("done")) else ("close" if G.t(end) else "levels")), (x + 26.0), (y + 26.0), 15.0)
	GUI.fit(ctx, (("CHALLENGE DONE" if G.t(c.get("done")) else "CHALLENGE MISSED") if G.t(end) else "CHALLENGE"), (x + 50.0), (y + 16.0), 14.0, (w - 136.0), "#d8560e", "left")
	GUI.fit(ctx, c.get("text"), (x + 50.0), (y + 36.0), 17.0, (w - 136.0), "#6a3410", "left", 0.0, 600.0)
	Sprites.Art_text(ctx, ("+" + G.s(CONFIG.CURRENCY) + G.s(c.get("reward"))), ((x + w) - 44.0), (y + 27.0), 20.0, ("#2a8a1a" if G.t(c.get("done")) else "#a07a50"), "center", 0.0, 900.0)

static func drawResults(ctx = null, g = null, t = null, age_2 = null, TX = null):
	var W = CONFIG.W
	var H = CONFIG.H
	var won = (g.get("earned") >= g.get("target"))
	var stars = CONFIG.starsFor(g.get("earned"), g.get("target"))
	var cx = 322.0
	if G.t(won):
		for i in range(0, G.up(46.0)):
			var x = ((fmod((i * 211.0), (W + (2.0 * CONFIG.VIEW.get("x")))) - CONFIG.VIEW.get("x")) + (sin(((t * 2.0) + i)) * 16.0))
			var y = (fmod(((i * 97.0) + (t * (70.0 + (fmod(i, 5.0) * 18.0)))), (H + 40.0)) - 20.0)
			ctx.save()
			ctx.translate(x, y)
			ctx.rotate(((t * 3.0) + i))
			ctx.fillStyle = G.i(["#ff4f86", "#ffd23f", "#4cc832", "#2aa8f0", "#a86af0"], fmod(i, 5.0))
			ctx.fillRect(-5.0, -3.0, 10.0, 6.0)
			ctx.restore()
	GUI.box(ctx, 34.0, 44.0, 892.0, 468.0, ("SHIFT COMPLETE!" if G.t(won) else ("SO CLOSE!" if (g.get("earned") >= (g.get("target") * 0.7)) else "TRY AGAIN!")), ("#3cb828" if G.t(won) else "#f0423a"))
	for i_2 in range(0, G.up(3.0)):
		var x_2 = (cx + ((i_2 - 1.0) * 92.0))
		var y_2 = (131.0 if (i_2 == 1.0) else 136.0)
		var r = (40.0 if (i_2 == 1.0) else 36.0)
		var k = max(0.0, min(1.0, (((age_2 - 0.35) - (i_2 * 0.28)) / 0.22)))
		GUI.icon(ctx, "star", x_2, y_2, r, true)
		if ((i_2 < stars) and (k > 0.0)):
			ctx.save()
			ctx.globalAlpha = min(1.0, (k * 2.0))
			ctx.translate(x_2, y_2)
			ctx.rotate(((1.0 - k) * -0.9))
			GUI.icon(ctx, "star", 0.0, 0.0, (r * (1.0 + ((1.0 - k) * 1.1))))
			ctx.restore()
	var shown = floor((g.get("earned") * min(1.0, (age_2 / 0.9))) + 0.5)
	var sw = GUI.width(ctx, GUI.num(shown), 38.0)
	var gw = GUI.width(ctx, ("/ " + G.s(GUI.num(g.get("target")))), 20.0)
	var x0 = (cx - ((((48.0 + sw) + 10.0) + gw) / 2.0))
	GUI.icon(ctx, "coin", (x0 + 19.0), 199.0, 20.0)
	Sprites.Art_text(ctx, GUI.num(shown), (x0 + 48.0), 200.0, 38.0, "#ffffff", "left", 7.0, 900.0)
	Sprites.Art_text(ctx, ("/ " + G.s(GUI.num(g.get("target")))), ((x0 + 58.0) + sw), 204.0, 20.0, "#8a5a2a", "left", 0.0, 900.0)
	var need = ((ceil((g.get("target") * G.i(CONFIG.starsAt, stars))) - g.get("earned")) if (stars < 3.0) else 0.0)
	GUI.fit(ctx, (("Perfect shift!" if (stars == 3.0) else (G.s(CONFIG.CURRENCY) + G.s(GUI.num(need)) + " more for " + G.s(("your first star" if (stars == 0.0) else (G.s((stars + 1.0)) + " stars"))))) + (("  ·  " + G.s((G.i(CONFIG.diff().get("label"), 0.0) + G.toLowerCase(G.slice(CONFIG.diff().get("label"), 1.0)))) + " bonus +" + G.s(CONFIG.CURRENCY) + G.s(g.get("boost"))) if (g.get("boost") > 0.0) else "")), cx, 231.0, 17.0, 500.0, "#8a5a2a", "center", 0.0, 600.0)
	var _t2 = func(_t1, i_3):
		var ic = G.at(_t1, 0)
		var v = G.at(_t1, 1)
		var l = G.at(_t1, 2)
		var x_3 = (66.0 + (i_3 * 130.0))
		GUI.card(ctx, x_3, 248.0, 122.0, 62.0)
		GUI.icon(ctx, ic, (x_3 + 24.0), 270.0, 15.0)
		GUI.fit(ctx, (G.s(v)), (x_3 + 46.0), 271.0, 24.0, 70.0, "#d8560e", "left")
		Sprites.Art_text(ctx, l, (x_3 + 61.0), 297.0, 13.5, TX, "center", 0.0, 600.0)
	G.forEach([["happy", g.get("served"), "Served"], ["sad", g.get("lost"), "Walked out"], ["trash", (g.get("burnt") + g.get("wasted")), "Wasted"], ["coin", GUI.num(Save.data.get("coins")), "Wallet"]], _t2)
	if G.t(g.get("challenge")):
		drawChallenge(ctx, g, 622.0, 434.0, 264.0, true)
	if (G.t(g.get("twist")) and (G.t(g.get("twistWon")) or (not G.t(won)))):
		var y_3 = (70.0 if G.t(won) else 92.0)
		var px_2 = (672.0 if G.t(won) else 622.0)
		var pw = (886.0 - px_2)
		Art.rr(ctx, px_2, y_3, pw, 32.0, 16.0)
		ctx.fillStyle = GUI.gloss(ctx, ("#a050e8" if G.t(g.get("twistWon")) else "#b5a999"), y_3, 32.0)
		ctx.fill()
		ctx.lineWidth = 3.0
		ctx.strokeStyle = GUI.INK
		ctx.stroke()
		GUI.fit(ctx, ((G.s(g.get("twistName")) + "  +" + G.s(CONFIG.CURRENCY) + G.s(GUI.num(g.get("twistPrize")))) if G.t(g.get("twistWon")) else (G.s(g.get("twistName")) + ": not yet!")), (px_2 + (pw / 2.0)), (y_3 + 17.0), 17.0, (pw - 20.0), "#ffffff", "center", 4.0)
	var r_2 = g.get("rating")
	var any = G.n(g.get("ratings"))
	GUI.card(ctx, 66.0, 318.0, 512.0, 172.0)
	Sprites.Art_text(ctx, "CUSTOMER RATING", cx, 335.0, 16.0, "#d8560e", "center", 0.0, 900.0)
	Reviews.stars(ctx, cx, 363.0, r_2, 18.0, 42.0)
	var verdict = ("Nobody left a review" if (not G.t(any)) else ("LEGENDARY!" if (r_2 >= 4.5) else ("Excellent" if (r_2 >= 4.0) else ("Good" if (r_2 >= 3.0) else ("Needs work" if (r_2 >= 2.0) else "Disaster!")))))
	Sprites.Art_text(ctx, ((G.s(G.toFixed(r_2, 1.0)) + " / 5  ·  " + G.s(verdict)) if G.t(any) else verdict), cx, 394.0, 20.0, "#5a2e12", "center", 0.0, 900.0)
	if G.t(G.n(g.get("reviews"))):
		var q = G.i(g.get("reviews"), fmod(floor((age_2 / 2.4)), G.n(g.get("reviews"))))
		var k_2 = fmod(age_2, 2.4)
		ctx.save()
		ctx.globalAlpha = max(0.0, min(1.0, (k_2 / 0.25), ((2.4 - k_2) / 0.25)))
		GUI.fit(ctx, ("\"" + G.s(q.get("text")) + "\"  " + G.s(q.get("name"))), cx, 418.0, 17.0, 480.0, ("#c0301c" if (Reviews.color(q.get("stars")) == "#e8382c") else "#8a5a2a"), "center", 0.0, 600.0)
		ctx.restore()
		Sprites.Art_text(ctx, (G.s(any) + " review" + G.s(("" if (any == 1.0) else "s")) + G.s((("  ·  best ever " + G.s(G.toFixed(Save.data.get("bestRating"), 1.0))) if G.t(Save.data.get("bestRating")) else ""))), cx, 438.0, 13.5, "#a07a50", "center", 0.0, 600.0)
	var rep = Reviews.rep()
	var T = Reviews.tier()
	var up = (rep - g.get("rep0"))
	var move = (abs(up) >= 0.05)
	Art.rr(ctx, 80.0, 451.0, 484.0, 31.0, 15.0)
	ctx.fillStyle = "#ffeccb"
	ctx.fill()
	GUI.icon(ctx, "star", 98.0, 466.0, 11.0)
	Sprites.Art_text(ctx, G.toFixed(rep, 1.0), 114.0, 467.0, 18.0, "#5a2e12", "left", 0.0, 900.0)
	if G.t(move):
		var d = (-1.0 if (up > 0.0) else 1.0)
		ctx.beginPath()
		ctx.moveTo(152.0, (466.0 + (d * 7.0)))
		ctx.lineTo(144.0, (466.0 - (d * 5.0)))
		ctx.lineTo(160.0, (466.0 - (d * 5.0)))
		ctx.closePath()
		ctx.fillStyle = ("#3cb828" if (up > 0.0) else "#e8382c")
		ctx.fill()
	Sprites.Art_text(ctx, T.get("name"), 170.0, 467.0, 17.0, T.get("color"), "left", 0.0, 900.0)
	var tx = (180.0 + GUI.width(ctx, T.get("name"), 17.0))
	GUI.fit(ctx, T.get("desc"), tx, 467.0, 14.5, (552.0 - tx), "#8a5a2a", "left", 0.0, 600.0)

static func minZoom():
	var V = CONFIG.VIEW
	return max(((CONFIG.W + (2.0 * V.get("x"))) / float(CONFIG.MAP.get("W"))), ((CONFIG.H + (2.0 * V.get("y"))) / float(CONFIG.MAP.get("H"))))

static func tagScale():
	return max(0.75, min(1.25, mapZ))

static func clampZoom(z = null):
	return max(minZoom(), min(MAX_ZOOM, z))

static func setZoom(z = null, x = null, y = null):
	z = clampZoom(z)
	var mx = (mapX + (x / float(mapZ)))
	var my = (mapY + (y / float(mapZ)))
	mapZ = z
	var _t1 = clampMap((mx - (x / float(z))), (my - (y / float(z))))
	mapX = G.at(_t1, 0)
	mapY = G.at(_t1, 1)

static func drawNothing(ctx = null, b = null):
	pass

static func drawFriend(ctx = null, t = null, TX = null):
	var i = friend
	var r = G.i(Regulars.LIST, i)
	var h = Regulars.hearts(i)
	var n = Regulars.visits(i)
	var im = Sprites.img(("person" + G.s(i)))
	GUI.box(ctx, 150.0, 62.0, 660.0, 366.0, G.toUpperCase(r.get("name")), "#ff4f86")
	ctx.save()
	Art.rr(ctx, 178.0, 116.0, 176.0, 212.0, 16.0)
	ctx.fillStyle = SkinArt.lin(ctx, 0.0, 116.0, 0.0, 328.0, [[0.0, "#9ae4ff"], [1.0, "#ffe9b8"]])
	ctx.fill()
	ctx.clip()
	if G.t(im):
		ctx.drawImage(im, (255.0 if G.t(h) else 0.0), 0.0, 255.0, 350.0, 176.0, (118.0 + (sin((t * 2.0)) * 2.0)), 180.0, 247.0)
	ctx.restore()
	Art.rr(ctx, 178.0, 116.0, 176.0, 212.0, 16.0)
	ctx.lineWidth = 3.0
	ctx.strokeStyle = "#c98a4a"
	ctx.stroke()
	for k in range(0, G.up(3.0)):
		ctx.save()
		if (k >= h):
			ctx.globalAlpha = 0.28
		GUI.icon(ctx, "heart", (226.0 + (k * 40.0)), 350.0, (16.0 + (sin(((t * 4.0) + k)) if (k < h) else 0.0)))
		ctx.restore()
	GUI.wrap_(ctx, r.get("quirk"), 266.0, 388.0, 14.5, 176.0, 17.0, TX, "center")
	for k_2 in range(0, G.up(3.0)):
		var y = (112.0 + (k_2 * 98.0))
		GUI.card(ctx, 372.0, y, 412.0, 90.0, (k_2 < h))
		if (k_2 < h):
			GUI.wrap_(ctx, ("\"" + G.s(G.i(r.get("story"), k_2)) + "\""), 388.0, (y + 46.0), 15.5, 382.0, 19.0, TX)
		else:
			var more = (G.i(Regulars.STEPS, k_2) - n)
			GUI.icon(ctx, "lock", 410.0, (y + 45.0), 15.0)
			GUI.fit(ctx, ("Serve " + G.s(r.get("name")) + " " + G.s(more) + " more time" + G.s(("" if (more == 1.0) else "s")) + " to hear more"), 438.0, (y + 46.0), 16.0, 330.0, "#a08a68", "left", 0.0, 600.0)

static func drawRegulars(ctx = null, t = null, TX = null):
	if (friend >= 0.0):
		drawFriend(ctx, t, TX)
		return
	GUI.box(ctx, 24.0, 40.0, 912.0, 428.0, "MY REGULARS", "#ff4f86")
	var _t1 = func():
		Art.rr(ctx, 24.0, 6.0, 230.0, 28.0, 14.0)
		ctx.fillStyle = CONFIG.shop().get("color")
		ctx.fill()
	GUI.shade(ctx, 5.0, 2.0, _t1)
	Art.rr(ctx, 24.0, 6.0, 230.0, 28.0, 14.0)
	ctx.lineWidth = 3.0
	ctx.strokeStyle = GUI.INK
	ctx.stroke()
	GUI.fit(ctx, ("At " + G.s(CONFIG.shop().get("name"))), 139.0, 20.5, 17.0, 208.0, "#ffffff", "center", 5.0)
	var _t2 = func(i, at):
		var r = G.i(Regulars.LIST, i)
		var x = (42.0 + (fmod(at, 3.0) * 296.0))
		var y = (76.0 + (floor((at / 3.0)) * 96.0))
		var n = Regulars.visits(i)
		var h = Regulars.hearts(i)
		var next = G.i(Regulars.STEPS, h)
		var from = (G.i(Regulars.STEPS, (h - 1.0)) if G.t(h) else 0.0)
		GUI.card(ctx, x, y, 286.0, 90.0, (h == 3.0))
		ctx.save()
		Art.rr(ctx, (x + 7.0), (y + 7.0), 74.0, 76.0, 12.0)
		ctx.fillStyle = (SkinArt.lin(ctx, 0.0, y, 0.0, (y + 90.0), [[0.0, "#9ae4ff"], [1.0, "#ffe9b8"]]) if G.t(n) else "#d8c8ac")
		ctx.fill()
		ctx.clip()
		var im = Sprites.img(("person" + G.s(i)))
		if (G.t(n) and G.t(im)):
			ctx.drawImage(im, (255.0 if G.t(h) else 0.0), 0.0, 255.0, 350.0, (x + 5.0), (y + 4.0), 78.0, 107.0)
		ctx.restore()
		Art.rr(ctx, (x + 7.0), (y + 7.0), 74.0, 76.0, 12.0)
		ctx.lineWidth = 2.5
		ctx.strokeStyle = "#c98a4a"
		ctx.stroke()
		if (not G.t(n)):
			Sprites.Art_text(ctx, "?", (x + 44.0), (y + 46.0), 44.0, "#ffffff", "center", 6.0, 900.0)
			Sprites.Art_text(ctx, "Not met yet", (x + 92.0), (y + 30.0), 18.0, "#a08a68", "left", 0.0, 900.0)
			Sprites.Art_text(ctx, "Keep serving to meet everyone!", (x + 92.0), (y + 56.0), 13.0, "#a08a68", "left", 0.0, 600.0)
			return
		GUI.fit(ctx, r.get("name"), (x + 92.0), (y + 19.0), 19.0, 98.0, ("#a83a08" if (h == 3.0) else "#d8560e"), "left")
		for k in range(0, G.up(3.0)):
			ctx.save()
			if (k >= h):
				ctx.globalAlpha = 0.28
			GUI.icon(ctx, "heart", ((x + 208.0) + (k * 23.0)), (y + 19.0), (11.0 + ((sin(((t * 4.0) + k)) * 0.7) if (k < h) else 0.0)))
			ctx.restore()
		GUI.wrap_(ctx, r.get("quirk"), (x + 92.0), (y + 45.0), 13.5, 186.0, 15.0, TX)
		if (h < 3.0):
			GUI.bar(ctx, (x + 92.0), (y + 65.0), 184.0, 16.0, ((n - from) / float((next - from))), "#ff5a8a")
			Sprites.Art_text(ctx, (G.s((next - n)) + " more visit" + G.s(("" if ((next - n) == 1.0) else "s")) + " for a gift"), (x + 184.0), (y + 73.5), 11.5, "#ffffff", "center", 3.0, 900.0)
		else:
			Sprites.Art_text(ctx, "BEST FRIENDS!", (x + 184.0), (y + 73.0), 17.0, "#ff4f86", "center", 0.0, 900.0)
	G.forEach(Regulars.here(), _t2)

static func drawGoal(ctx = null, b = null):
	var s = G.i(CONFIG.SHOPS, b.get("goal"))
	var coins = Save.data.get("coins")
	var ready = (coins >= s.get("cost"))
	var _t1 = func():
		Art.rr(ctx, b.get("x"), b.get("y"), b.get("w"), b.get("h"), 16.0)
		ctx.fillStyle = "#c9661c"
		ctx.fill()
	GUI.shade(ctx, 7.0, 3.0, _t1)
	Art.rr(ctx, b.get("x"), b.get("y"), b.get("w"), b.get("h"), 16.0)
	ctx.fillStyle = SkinArt.lin(ctx, 0.0, b.get("y"), 0.0, (b.get("y") + b.get("h")), ([[0.0, "#a4f07a"], [1.0, "#3cb828"]] if G.t(ready) else [[0.0, "#ffc65c"], [1.0, "#e67818"]]))
	ctx.fill()
	ctx.lineWidth = 3.5
	ctx.strokeStyle = GUI.INK
	ctx.stroke()
	ctx.beginPath()
	ctx.arc((b.get("x") + 27.0), (b.get("y") + 24.0), 19.0, 0.0, 7.0)
	ctx.fillStyle = "#fff3dc"
	ctx.fill()
	ctx.lineWidth = 2.5
	ctx.strokeStyle = GUI.INK
	ctx.stroke()
	Sprites.Art_food(ctx, s.get("icon"), (b.get("x") + 27.0), (b.get("y") + 24.0), 0.36)
	GUI.fit(ctx, (("READY: " + G.s(s.get("name"))) if G.t(ready) else ("NEXT: " + G.s(s.get("name")))), (b.get("x") + 53.0), (b.get("y") + 14.0), 16.0, 184.0, "#ffffff", "left", 4.0)
	GUI.bar(ctx, (b.get("x") + 53.0), (b.get("y") + 24.0), 184.0, 18.0, (coins / float(s.get("cost"))), ("#4cc832" if G.t(ready) else "#ffc81e"))
	Sprites.Art_text(ctx, (G.s(GUI.num(min(coins, s.get("cost")))) + " / " + G.s(GUI.num(s.get("cost")))), (b.get("x") + 145.0), (b.get("y") + 33.5), 13.0, "#ffffff", "center", 3.0, 900.0)

static func canBuyShop():
	var _t3 = func(_t1, _p2):
		var id = G.at(_t1, 0)
		var s = G.at(_t1, 1)
		return ((not Save.owns(id)) and (Save.data.get("coins") >= s.get("cost")))
	return G.some(shopList(), _t3)

static func canUpgrade():
	var _t3 = func(_t1, _p2):
		var k = G.at(_t1, 0)
		var u = G.at(_t1, 1)
		return (((Save.upg(k) < G.n(u.get("costs"))) and (not G.t(CONFIG.barred(k)))) and (Save.data.get("coins") >= G.i(u.get("costs"), Save.upg(k))))
	return G.some(CONFIG.shopUpgrades(), _t3)

static func drawLoading(ctx = null, t = null):
	var W = CONFIG.W
	var H = CONFIG.H
	var low = (H + CONFIG.VIEW.get("y"))
	var L = App.loading
	var k = L.get("shown")
	var x0 = 270.0
	var bw = 420.0
	var y = 372.0
	var c = (W / 2.0)
	ctx.fillStyle = SkinArt.rad(ctx, c, 170.0, 640.0, [[0.0, "#ffe98a"], [0.55, "#ffb63a"], [1.0, "#f07a1e"]])
	CONFIG.fill(ctx)
	ctx.save()
	ctx.translate(c, 170.0)
	ctx.rotate((t * 0.08))
	ctx.fillStyle = "rgba(255,255,255,.17)"
	for i in range(0, G.up(14.0)):
		ctx.rotate((PI / 7.0))
		ctx.beginPath()
		ctx.moveTo(0.0, 0.0)
		ctx.lineTo(900.0, -90.0)
		ctx.lineTo(900.0, 90.0)
		ctx.fill()
	ctx.restore()
	var pop = (min(1.0, (L.get("t") / 0.35)) - 1.0)
	var s = (1.08 * (0.6 + (0.4 * ((1.0 + (((2.7 * pop) * pop) * pop)) + ((1.7 * pop) * pop)))))
	ctx.save()
	ctx.translate(c, (92.0 + (sin((t * 2.0)) * 4.0)))
	ctx.scale(s, s)
	GUI.logo(ctx, 0.0, 0.0, t)
	ctx.restore()
	Sprites.Art_text(ctx, "Cook fast. Serve hot. Light up the beach!", c, 312.0, 23.0, "#ffffff", "center", 5.0, 900.0)
	Tutorial.guide(ctx, 140.0, low, 1.15, "wave", t)
	var _t2 = func(_t1, i_2):
		var f = G.at(_t1, 0)
		var x = G.at(_t1, 1)
		var fy = G.at(_t1, 2)
		var fs = G.at(_t1, 3)
		return Sprites.Art_food(ctx, f, x, (fy + (sin(((t * 2.4) + (i_2 * 2.0))) * 6.0)), fs)
	G.forEach([["burger", 806.0, 214.0, 0.95], ["pizza", 872.0, 318.0, 0.95], ["hotdog", 800.0, 414.0, 1.0]], _t2)
	GUI.bar(ctx, x0, (y - 15.0), bw, 32.0, k, "#4cc832")
	Sprites.Art_text(ctx, ("Loading... " + G.s(floor((k * 100.0))) + "%"), c, (y + 1.0), 17.0, "#ffffff", "center", 4.0, 900.0)
	GUI.card(ctx, 250.0, 420.0, 460.0, 76.0)
	Sprites.Art_text(ctx, "TIP", c, 437.0, 15.0, "#d8560e", "center", 0.0, 900.0)
	GUI.wrap_(ctx, L.get("tip"), c, 467.0, 17.0, 430.0, 20.0, "#6a3410", "center")

static func setSigns():
	var z = mapZ
	var s = signs
	if (z >= 1.24):
		signs = 2.0
	else:
		if (z < 0.86):
			signs = 0.0
		else:
			if (((s != 0.0) or (z >= 0.94)) and ((s != 2.0) or (z < 1.16))):
				signs = 1.0

static func signLevel(id = null, sh = null):
	return (2.0 if (signs == 2.0) else (1.0 if ((((signs == 1.0) or Save.owns(id)) or (Save.data.get("coins") >= sh.get("cost"))) or G.eq(id, nextShop())) else 0.0))

static func nextShop():
	var _t3 = func(_t1, _p2):
		var id = G.at(_t1, 0)
		return (not Save.owns(id))
	var n = G.find(shopList(), _t3)
	return (G.i(n, 0.0) if G.t(n) else n)

static func zoomMap(f = null, x = null, y = null):
	if x == null: x = (CONFIG.W / 2.0)
	if y == null: y = (CONFIG.H / 2.0)
	mapGoal = null
	zoomGoal = {"z": clampZoom(((zoomGoal if G.t(zoomGoal) else {"z": mapZ}).get("z") * f)), "x": x, "y": y}
	build(App)

static func tapGround(x = null, y = null):
	var p = tapped
	var t = G.now()
	tapped = {"x": x, "y": y, "t": t}
	if ((((not G.t(p)) or ((t - p.get("t")) > 400.0)) or (abs((x - p.get("x"))) > 40.0)) or (abs((y - p.get("y"))) > 40.0)):
		return
	tapped = null
	zoomMap(((1.0 / float(mapZ)) if (mapZ > (MAX_ZOOM * 0.95)) else 1.5), x, y)

static func openCard(id = null, bought = null):
	if bought == null: bought = false
	var m = G.i(CONFIG.SHOPS, id).get("map")
	shopCard = {"id": id, "bought": bought, "t": G.now()}
	mapGoal = null
	App.drag = null
	App.hold = App.drag
	zoomGoal = {"z": max(1.0, mapZ), "cx": m.get("x"), "cy": (m.get("y") - 20.0)}
	build(App)

static func closeCard():
	shopCard = null
	build(App)

static func tapShop(x = null, y = null):
	var mx = (mapX + (x / float(mapZ)))
	var my = (mapY + (y / float(mapZ)))
	var far = (mapZ <= 0.9)
	var _t3 = func(_t1, _p2):
		var s = G.at(_t1, 1)
		return (((abs((mx - s.get("map").get("x"))) < (100.0 if G.t(far) else 85.0)) and (my > (s.get("map").get("y") - 160.0))) and (my < (s.get("map").get("y") + (60.0 if G.t(far) else 110.0))))
	var _t4 = func(a, b):
		return (G.i(b, 1.0).get("map").get("y") - G.i(a, 1.0).get("map").get("y"))
	var e = G.i(G.sort(G.filter(shopList(), _t3), _t4), 0.0)
	if (not G.t(e)):
		return false
	openCard(G.i(e, 0.0))
	return true

static func buildCard(app = null):
	var C = CONFIG.COLORS
	var _t1 = shopCard
	var id = _t1.get("id")
	var bought = _t1.get("bought")
	var sh = G.i(CONFIG.SHOPS, id)
	var own = Save.owns(id)
	var more = (sh.get("cost") - Save.data.get("coins"))
	var P = CONFIG.CURRENCY
	var _t2 = func():
		if (not G.eq(Save.data.get("shop"), id)):
			Save.switchShop(id)
		shopCard = null
		App.go("title")
	var cook = _t2
	if G.t(bought):
		var _t3 = func():
			shopCard = null
			App.loadLevel(Save.data.get("unlocked"))
		btn(244.0, 398.0, 268.0, 60.0, "START COOKING", _t3, C.get("green"), {"size": 24.0, "icon": "play", "pulse": true})
		var _t4 = func():
			return closeCard()
		btn(524.0, 398.0, 192.0, 60.0, "STAY ON MAP", _t4, "#ffffff", {"size": 20.0})
		return
	if G.t(own):
		btn(244.0, 398.0, 312.0, 60.0, "COOK HERE", cook, C.get("green"), {"size": 26.0, "icon": "play", "pulse": true})
	else:
		if (more > 0.0):
			btn(244.0, 398.0, 312.0, 60.0, ("YOU NEED " + G.s(P) + G.s(GUI.num(more)) + " MORE"), null, "#ffffff", {"size": 21.0, "icon": "lock", "disabled": true})
		else:
			var _t5 = func():
				if G.t(Save.buy(id)):
					Sfx.play("cash")
					Sfx.play("win")
					FX.flash = 0.3
					FX.flashColor = "#fff"
					openCard(id, true)
			btn(244.0, 398.0, 312.0, 60.0, ("BUY FOR " + G.s(GUI.num(sh.get("cost")))), _t5, C.get("green"), {"size": 26.0, "icon": "coin", "pulse": true})
	var _t6 = func():
		return closeCard()
	btn(568.0, 398.0, 148.0, 60.0, "CLOSE", _t6, "#ffffff", {"size": 21.0})
	var _t9 = func(_t7, _p8):
		var k = G.at(_t7, 0)
		return k
	var list = G.map(shopList(), _t9)
	var i = G.indexOf(list, id)
	if (i > 0.0):
		var _t10 = func():
			return openCard(G.i(list, (i - 1.0)))
		btn(134.0, 240.0, 64.0, 64.0, "", _t10, C.get("yellow"), {"icon": "prev", "round": true})
	if (i < (G.n(list) - 1.0)):
		var _t11 = func():
			return openCard(G.i(list, (i + 1.0)))
		btn(762.0, 240.0, 64.0, 64.0, "", _t11, C.get("yellow"), {"icon": "next", "round": true})

static func drawCard(ctx = null, t = null):
	var _t1 = shopCard
	var id = _t1.get("id")
	var bought = _t1.get("bought")
	var t0 = _t1.get("t")
	var sh = G.i(CONFIG.SHOPS, id)
	var own = Save.owns(id)
	var coins = Save.data.get("coins")
	var P = CONFIG.CURRENCY
	var TX = "#6a3410"
	var age_2 = ((G.now() - t0) / 1000.0)
	GUI.tint(ctx, 0.5)
	if G.t(bought):
		for i in range(0, G.up(46.0)):
			var x = ((fmod((i * 211.0), (CONFIG.W + (2.0 * CONFIG.VIEW.get("x")))) - CONFIG.VIEW.get("x")) + (sin(((t * 2.0) + i)) * 16.0))
			var y = (fmod(((i * 97.0) + (age_2 * (90.0 + (fmod(i, 5.0) * 18.0)))), 600.0) - 40.0)
			ctx.save()
			ctx.translate(x, y)
			ctx.rotate(((t * 3.0) + i))
			ctx.fillStyle = G.i(["#ff4f86", "#ffd23f", "#4cc832", "#2aa8f0", "#a86af0"], fmod(i, 5.0))
			ctx.fillRect(-5.0, -3.0, 10.0, 6.0)
			ctx.restore()
	GUI.box(ctx, 220.0, 76.0, 520.0, 402.0, ("IT'S YOURS!" if G.t(bought) else G.toUpperCase(sh.get("name"))), ("#3cb828" if G.t(bought) else sh.get("color")))
	Art.rr(ctx, 244.0, 126.0, 204.0, 214.0, 16.0)
	ctx.fillStyle = SkinArt.lin(ctx, 0.0, 126.0, 0.0, 340.0, [[0.0, "#8fdcff"], [0.62, "#d8f4ff"], [0.63, "#a8dc6a"], [1.0, "#6fbf3a"]])
	ctx.fill()
	ctx.lineWidth = 3.0
	ctx.strokeStyle = "#efc083"
	ctx.stroke()
	if (not G.t(Sprites.Art_shopHouse(ctx, id, 346.0, 278.0, true, ((0.86 + (0.03 * sin((t * 6.0)))) if G.t(bought) else 0.84)))):
		Sprites.Art_food(ctx, sh.get("icon"), 346.0, 240.0, 1.2)
	if G.t(bought):
		Sprites.Art_text(ctx, sh.get("name"), 590.0, 158.0, 24.0, "#d8560e", "center", 0.0, 900.0)
		GUI.wrap_(ctx, "You cook here now. You still own your other restaurants too!", 590.0, 212.0, 17.5, 240.0, 23.0, TX, "center")
		Sprites.Art_food(ctx, sh.get("main"), 590.0, 300.0, 0.75)
		GUI.icon(ctx, "coin", 440.0, 370.0, 15.0)
		Sprites.Art_text(ctx, ("You have " + G.s(GUI.num(coins)) + " left"), 462.0, 371.0, 18.0, TX, "left", 0.0, 600.0)
		return
	GUI.wrap_(ctx, (G.toUpperCase(G.i(sh.get("tagline"), 0.0)) + G.slice(sh.get("tagline"), 1.0)), 590.0, 150.0, 17.5, 244.0, 21.0, TX, "center")
	GUI.card(ctx, 464.0, 182.0, 252.0, 74.0)
	Sprites.Art_food(ctx, sh.get("main"), 502.0, 220.0, 0.5)
	Sprites.Art_text(ctx, "YOU COOK", 540.0, 202.0, 13.0, "#b08a5a", "left", 0.0, 900.0)
	GUI.fit(ctx, sh.get("food").get("name"), 540.0, 219.0, 19.0, 168.0, "#d8560e", "left")
	Sprites.Art_text(ctx, (G.s(P) + G.s(floor((sh.get("food").get("value") * CONFIG.EARN) + 0.5)) + " each"), 540.0, 240.0, 15.0, TX, "left", 0.0, 600.0)
	GUI.card(ctx, 464.0, 266.0, 252.0, 74.0)
	Sprites.Art_text(ctx, "HOW HARD?", 590.0, 285.0, 13.0, "#b08a5a", "center", 0.0, 900.0)
	var D = ["EASY", "MEDIUM", "HARD", "EXPERT", "MASTER", "LEGEND"]
	var n = (G.indexOf(D, sh.get("difficulty")) + 1.0)
	Sprites.Art_text(ctx, sh.get("difficulty"), 590.0, 304.0, 19.0, "#d8560e", "center", 0.0, 900.0)
	for i_2 in range(0, G.up(6.0)):
		Art.rr(ctx, (499.0 + (i_2 * 31.0)), 320.0, 27.0, 9.0, 4.5)
		ctx.fillStyle = (G.i(["#4cc832", "#a4d82a", "#ffc81e", "#ff9a1a", "#f0423a", "#a86af0"], (n - 1.0)) if (i_2 < n) else "#ead9bf")
		ctx.fill()
	if G.t(own):
		var T = Reviews.tier(id)
		Sprites.Art_text(ctx, "Your reputation", 262.0, 371.0, 18.0, TX, "left", 0.0, 600.0)
		Reviews.stars(ctx, 492.0, 369.0, Reviews.rep(id), 12.0, 27.0)
		Sprites.Art_text(ctx, T.get("name"), 640.0, 371.0, 19.0, T.get("color"), "center", 0.0, 900.0)
	else:
		GUI.bar(ctx, 244.0, 354.0, 472.0, 30.0, (coins / float(sh.get("cost"))), ("#4cc832" if (coins >= sh.get("cost")) else "#ffc81e"))
		Sprites.Art_text(ctx, ("Your shells: " + G.s(GUI.num(coins)) + "  /  Price: " + G.s(GUI.num(sh.get("cost")))), 480.0, 370.0, 17.0, "#ffffff", "center", 4.0, 900.0)

static func shopList():
	var _t1 = func(a, b):
		return (G.i(a, 1.0).get("cost") - G.i(b, 1.0).get("cost"))
	return G.sort(G.o_entries(CONFIG.SHOPS), _t1)

static func clampMap(x = null, y = null):
	var M = CONFIG.MAP
	var z = mapZ
	var V = CONFIG.VIEW
	return [max((V.get("x") / float(z)), min((M.get("W") - ((CONFIG.W + V.get("x")) / float(z))), x)), max((V.get("y") / float(z)), min((M.get("H") - ((CONFIG.H + V.get("y")) / float(z))), y))]

static func panMap(dx = null, dy = null):
	zoomGoal = null
	mapGoal = zoomGoal
	var _t1 = clampMap((mapX + (dx / float(mapZ))), (mapY + (dy / float(mapZ))))
	mapX = G.at(_t1, 0)
	mapY = G.at(_t1, 1)

static func centerMap(id = null):
	var m = G.i(CONFIG.SHOPS, id).get("map")
	shopCard = null
	zoomGoal = shopCard
	mapGoal = zoomGoal
	mapT = 0.0
	var _t1 = clampMap((m.get("x") - ((CONFIG.W / 2.0) / float(mapZ))), (m.get("y") - (((CONFIG.H / 2.0) - 20.0) / float(mapZ))))
	mapX = G.at(_t1, 0)
	mapY = G.at(_t1, 1)

static func slideMap(dx = null, dy = null):
	var from = (mapGoal if G.t(mapGoal) else [mapX, mapY])
	var to = clampMap((G.i(from, 0.0) + (dx / float(mapZ))), (G.i(from, 1.0) + (dy / float(mapZ))))
	if (G.eq(G.i(to, 0.0), G.i(from, 0.0)) and G.eq(G.i(to, 1.0), G.i(from, 1.0))):
		return false
	zoomGoal = null
	mapGoal = to
	return true

static func glideMap(dt = null, app = null):
	mapT += dt
	var h = App.hold
	if G.t(h):
		h.t += dt
		if (h.get("t") > 0.3):
			slideMap(((h.get("dx") * 760.0) * dt), ((h.get("dy") * 760.0) * dt))
	var g = zoomGoal
	if G.t(g):
		var k = min(1.0, (dt * 9.0))
		var done = (abs(log((g.get("z") / float(mapZ)))) < 0.004)
		var z = (g.get("z") if G.t(done) else (mapZ * pow((g.get("z") / float(mapZ)), k)))
		if (g.get("cx") == null):
			setZoom(z, g.get("x"), g.get("y"))
		else:
			var W = CONFIG.W
			var H = CONFIG.H
			var x = (mapX + ((W / 2.0) / float(mapZ)))
			var y = (mapY + ((H / 2.0) / float(mapZ)))
			var q = (1.0 if G.t(done) else k)
			mapZ = z
			var _t1 = clampMap(((x + ((g.get("cx") - x) * q)) - ((W / 2.0) / float(z))), ((y + ((g.get("cy") - y) * q)) - ((H / 2.0) / float(z))))
			mapX = G.at(_t1, 0)
			mapY = G.at(_t1, 1)
		if G.t(done):
			zoomGoal = null
		build(App)
		return
	if (not G.t(mapGoal)):
		return
	var k_2 = min(1.0, (dt * 8.0))
	var dx = (G.i(mapGoal, 0.0) - mapX)
	var dy = (G.i(mapGoal, 1.0) - mapY)
	mapX += (dx * k_2)
	mapY += (dy * k_2)
	if (sqrt(dx * dx + dy * dy) < 0.6):
		var _t2 = mapGoal
		mapX = G.at(_t2, 0)
		mapY = G.at(_t2, 1)
		mapGoal = null
	build(App)

static func drawMap(ctx = null, t = null):
	var W = CONFIG.W
	var H = CONFIG.H
	var V = CONFIG.VIEW
	var coins = Save.data.get("coins")
	var shops = shopList()
	var _t3 = func(_t1, _p2):
		var id = G.at(_t1, 0)
		return (not Save.owns(id))
	var next = G.find(shops, _t3)
	var over = []
	Sprites.Art_warmMap()
	Sprites.Art_town(ctx, mapX, mapY, mapZ)
	Eggs.drawX(ctx, ((G.i(Eggs.X, 0.0) - mapX) * mapZ), ((G.i(Eggs.X, 1.0) - mapY) * mapZ), mapZ)
	var z = mapZ
	var k = tagScale()
	var _t4 = func(x = null, y = null, f = null):
		ctx.save()
		ctx.translate(x, y)
		ctx.scale(k, k)
		G.c(f, [])
		ctx.restore()
	var at = _t4
	var _t5 = func(a, b):
		return (G.i(a, 1.0).get("map").get("y") - G.i(b, 1.0).get("map").get("y"))
	for _t6 in G.sort(G.slice(shops), _t5):
		var id_2 = G.at(_t6, 0)
		var sh = G.at(_t6, 1)
		var x_2 = ((sh.get("map").get("x") - mapX) * z)
		var y_2 = ((sh.get("map").get("y") - mapY) * z)
		var own = Save.owns(id_2)
		var far = max(1.0, z)
		if ((((x_2 < ((-150.0 * far) - V.get("x"))) or (x_2 > ((W + (150.0 * far)) + V.get("x")))) or (y_2 < ((-130.0 * far) - V.get("y")))) or (y_2 > ((H + (230.0 * far)) + V.get("y")))):
			continue
		if (not G.t(Sprites.Art_shopHouse(ctx, id_2, x_2, y_2, own, z))):
			Sprites.Art_food(ctx, sh.get("icon"), x_2, (y_2 - (60.0 * z)), (0.8 * z))
		over.append([id_2, sh, x_2, y_2, own])
	for _t7 in over:
		var id_3 = G.at(_t7, 0)
		var sh_2 = G.at(_t7, 1)
		var x_3 = G.at(_t7, 2)
		var y_3 = G.at(_t7, 3)
		var own_2 = G.at(_t7, 4)
		var top = (y_3 + (136.0 * (k - z)))
		var bottom = (y_3 + (27.0 * (z - k)))
		var sign_ = signLevel(id_3, sh_2)
		if (not G.t(sign_)):
			GUI.icon(ctx, "lock", x_3, ((y_3 + (27.0 * z)) + 4.0), 12.0)
			continue
		var _t8 = func():
			Art.panel(ctx, -76.0, 40.0, 152.0, 24.0, 12.0, ("#fff1d6" if G.t(own_2) else "#e6e2dc"), "#6a3410", 0.0)
			GUI.fit(ctx, sh_2.get("name"), 0.0, 52.5, 16.0, 138.0, ("#8a3c08" if G.t(own_2) else "#5a5048"))
			if (sign_ < 2.0):
				return
			var dc = G.i({"EASY": "#39ff88", "MEDIUM": "#ffe14d", "HARD": "#ff9a1a", "EXPERT": "#ff3b6b", "MASTER": "#c04cff", "LEGEND": "#ffffff"}, sh_2.get("difficulty"))
			Art.panel(ctx, -34.0, 27.0, 68.0, 15.0, 8.0, dc, "#5a2a0a", 0.0)
			Sprites.Art_text(ctx, sh_2.get("difficulty"), 0.0, 35.0, 10.0, "#1a1030", "center", 0.0, 900.0)
		at.call(x_3, bottom, _t8)
		if G.eq(Save.data.get("shop"), id_3):
			var _t9 = func():
				var by = (-158.0 - (abs(sin((t * 4.0))) * 12.0))
				ctx.beginPath()
				ctx.moveTo(0.0, (by + 24.0))
				ctx.lineTo(-19.0, by)
				ctx.lineTo(-8.0, by)
				ctx.lineTo(-8.0, (by - 20.0))
				ctx.lineTo(8.0, (by - 20.0))
				ctx.lineTo(8.0, by)
				ctx.lineTo(19.0, by)
				ctx.closePath()
				ctx.lineJoin = "round"
				ctx.lineWidth = 7.0
				ctx.strokeStyle = "#ffffff"
				ctx.stroke()
				ctx.lineWidth = 3.0
				ctx.strokeStyle = "#1a6a1a"
				ctx.stroke()
				ctx.fillStyle = "#4cd038"
				ctx.fill()
			at.call(x_3, top, _t9)
		if (G.t(next) and G.eq(G.i(next, 0.0), id_3)):
			var _t10 = func():
				var by_2 = (-182.0 + (sin((t * 3.0)) * 3.0))
				var ready = (coins >= sh_2.get("cost"))
				Art.panel(ctx, -72.0, by_2, 144.0, 46.0, 14.0, ("#4cc832" if G.t(ready) else "#ff9a1a"), "#7a3408", 0.0)
				Sprites.Art_text(ctx, ("READY TO BUY!" if G.t(ready) else "NEXT SHOP"), 0.0, (by_2 + 14.0), 15.0, "#ffffff", "center", 4.0, 900.0)
				GUI.bar(ctx, -62.0, (by_2 + 23.0), 124.0, 18.0, (coins / float(sh_2.get("cost"))), "#ffc81e")
				Sprites.Art_text(ctx, (G.s(GUI.num(min(coins, sh_2.get("cost")))) + " / " + G.s(GUI.num(sh_2.get("cost")))), 0.0, (by_2 + 33.0), 12.0, "#ffffff", "center", 3.0, 900.0)
			at.call(x_3, top, _t10)
	GUI.ribbon(ctx, (158.0 - CONFIG.edgeX()), (36.0 - V.get("y")), "WORLD MAP", "#f0423a", 27.0)
	GUI.chip(ctx, ((W - 176.0) + CONFIG.edgeX()), (18.0 - V.get("y")), 156.0, "coin", GUI.num(coins))
	if G.t(shopCard):
		drawCard(ctx, t)

static func drawIntro(ctx = null, g = null):
	var W = CONFIG.W
	var age_2 = (CONFIG.INTRO - g.get("introT"))
	var k = (min(1.0, (age_2 / 0.25)) - 1.0)
	var s = (0.7 + (0.3 * ((1.0 + (((2.7 * k) * k) * k)) + ((1.7 * k) * k))))
	var out = min(1.0, (g.get("introT") / 0.2))
	ctx.save()
	ctx.globalAlpha = out
	ctx.fillStyle = "rgba(60,24,4,.45)"
	CONFIG.fill(ctx)
	var z = (s * CONFIG.folkZoom())
	ctx.translate((W / 2.0), 270.0)
	ctx.scale(z, z)
	ctx.translate(((-W) / 2.0), -270.0)
	GUI.box(ctx, 270.0, 176.0, 420.0, (246.0 if G.t(g.get("challenge")) else 190.0), ("LEVEL " + G.s(g.get("level"))), "#ff4f86")
	var _t1 = func(key, i):
		var b = Boosts.item(key)
		var x = ((W / 2.0) + ((i - ((G.n(g.get("perks")) - 1.0) / 2.0)) * 210.0))
		GUI.card(ctx, (x - 100.0), 434.0, 200.0, 42.0, true)
		GUI.icon(ctx, b.get("icon"), (x - 78.0), 455.0, 14.0)
		GUI.fit(ctx, b.get("say"), (x + 14.0), 456.0, 17.0, 150.0, "#a83a08")
	G.forEach(g.get("perks"), _t1)
	GUI.icon(ctx, "coin", 352.0, 252.0, 26.0)
	Sprites.Art_text(ctx, GUI.num(g.get("target")), 388.0, 253.0, 36.0, "#ffffff", "left", 7.0, 900.0)
	GUI.icon(ctx, "clock", 520.0, 252.0, 25.0)
	Sprites.Art_text(ctx, clock(g.get("time")), 554.0, 253.0, 36.0, "#ffffff", "left", 7.0, 900.0)
	var c = G.i({"EASY": "#4cc832", "MEDIUM": "#ffb31a", "HARD": "#f0382e"}, g.get("diff").get("label"))
	var pw = (300.0 if G.t(g.get("twist")) else 140.0)
	Art.rr(ctx, ((W / 2.0) - (pw / 2.0)), 300.0, pw, 36.0, 18.0)
	ctx.fillStyle = GUI.gloss(ctx, ("#a050e8" if G.t(g.get("twist")) else c), 300.0, 36.0)
	ctx.fill()
	ctx.lineWidth = 3.0
	ctx.strokeStyle = GUI.INK
	ctx.stroke()
	Sprites.Art_text(ctx, (g.get("twistName") if G.t(g.get("twist")) else g.get("diff").get("label")), (W / 2.0), 318.0, 20.0, "#ffffff", "center", 5.0, 900.0)
	if G.t(g.get("challenge")):
		drawChallenge(ctx, g, 296.0, 350.0, 368.0)
	ctx.restore()

