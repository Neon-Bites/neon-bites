# Made by tools/convert.js from the game code. Change the game there, not here.
class_name Shift
extends RefCounted

static var CRITIC
static var CHALLENGES

static func setup():
	pass
	CRITIC = {"fromLevel": 3.0, "reviews": 5.0}
	var _t1 = func(n = null):
		return ("Get " + G.s(n) + " five-star comments")
	var _t2 = func(lv = null):
		return (3.0 + min(5.0, floor((lv / 3.0))))
	var _t5 = func(g = null):
		var _t4 = func(r, _p3):
			return (r.get("stars") >= 4.5)
		return G.n(G.filter(g.get("reviews"), _t4))
	var _t6 = func():
		return CONFIG.ruin().get("task")
	var _t7 = func(g_2 = null):
		return ((g_2.get("burnt") == 0.0) and (g_2.get("served") >= 6.0))
	var _t8 = func(n_2 = null):
		return ("Reach combo x" + G.s(n_2))
	var _t9 = func(lv_2 = null):
		return (1.2 if (lv_2 < 4.0) else (1.4 if (lv_2 < 9.0) else 1.6))
	var _t10 = func(g_3 = null):
		return g_3.get("bestMult")
	var _t11 = func():
		return "Nobody walks out"
	var _t12 = func(g_4 = null):
		return ((g_4.get("lost") == 0.0) and (g_4.get("served") >= 6.0))
	var _t13 = func(n_3 = null):
		return (("Start FEVER " + G.s(n_3) + " times") if (n_3 > 1.0) else "Start FEVER once")
	var _t14 = func(lv_3 = null):
		return (1.0 if (lv_3 < 6.0) else 2.0)
	var _t15 = func(g_5 = null):
		return g_5.get("fevers")
	var _t16 = func(n_4 = null):
		return ("Serve " + G.s(n_4) + " customers")
	var _t17 = func(lv_4 = null):
		return (10.0 + min(10.0, lv_4))
	var _t18 = func(g_6 = null):
		return g_6.get("served")
	CHALLENGES = [{"key": "happy", "text": _t1, "need": _t2, "now": _t5}, {"key": "burn", "text": _t6, "last": _t7}, {"key": "combo", "text": _t8, "need": _t9, "now": _t10}, {"key": "stay", "text": _t11, "last": _t12}, {"key": "fever", "text": _t13, "need": _t14, "now": _t15}, {"key": "serve", "text": _t16, "need": _t17, "now": _t18}]

static func reward(lv = null):
	return min(100.0, (15.0 + (lv * 5.0)))

static func begin(game = null):
	var lv = game.get("level")
	var C = G.i(CHALLENGES, fmod(((lv - 1.0) + CONFIG.shopOrder(Save.data.get("shop"))), G.n(CHALLENGES)))
	var n = (G.c(C.get("need"), [lv]) if G.t(C.get("need")) else 0.0)
	game.challenge = {"key": C.get("key"), "text": G.c(C.get("text"), [n]), "n": n, "reward": reward(lv), "done": false}
	game.criticT = ((game.get("time") * (0.35 + (randf() * 0.3))) if (lv >= CRITIC.get("fromLevel")) else 0.0)

static func kind(game = null):
	var _t2 = func(c, _p1):
		return G.eq(c.get("key"), game.get("challenge").get("key"))
	return G.find(CHALLENGES, _t2)

static func win(game = null):
	var c = game.get("challenge")
	c.done = true
	Awards.add("challenges")
	Save.data.coins += c.get("reward")
	Sfx.play("award")
	if (not G.t(game.get("over"))):
		FX.float_(("CHALLENGE DONE!  +" + G.s(CONFIG.CURRENCY) + G.s(c.get("reward"))), (CONFIG.W / 2.0), 330.0, "#b8ff7a", 30.0, 2.4)

static func check(game = null):
	var c = game.get("challenge")
	if ((not G.t(c)) or G.t(c.get("done"))):
		return
	var k = kind(game)
	if (G.t(k.get("now")) and (G.c(k.get("now"), [game]) >= c.get("n"))):
		win(game)

static func finish(game = null):
	var c = game.get("challenge")
	if ((not G.t(c)) or G.t(c.get("done"))):
		return
	var k = kind(game)
	if (G.t(k.get("last")) and G.t(G.c(k.get("last"), [game]))):
		win(game)

static func arrive(game = null, c = null):
	if ((not G.t(game.get("criticT"))) or (game.get("time") > game.get("criticT"))):
		return
	game.criticT = 0.0
	c.critic = true
	c.reg = {"name": "???"}
	c.hearts = 0.0
	Sfx.play("critic")
	FX.float_("Someone is taking notes...", (CONFIG.W / 2.0), 330.0, "#ffffff", 25.0, 2.4)

static func verdict(game = null, c = null, stars = null):
	if (stars >= 4.0):
		Awards.add("critic")
		Secrets.clue("FIVESTAR")
		var gift = (2.0 * reward(game.get("level")))
		Save.data.coins += gift
		Sfx.play("win")
		FX.float_(("THE FOOD CRITIC LOVED IT!  +" + G.s(CONFIG.CURRENCY) + G.s(gift)), (CONFIG.W / 2.0), 330.0, "#ffe14d", 29.0, 2.8)
	else:
		FX.float_(("THE FOOD CRITIC: \"It was fine.\"" if (stars >= 2.7) else "THE FOOD CRITIC HATED IT!"), (CONFIG.W / 2.0), 330.0, ("#ffffff" if (stars >= 2.7) else "#ff8a7a"), 29.0, 2.8)

static func drawNotes(ctx = null, x = null, y = null, t = null):
	ctx.save()
	ctx.translate((x + 62.0), (y + 34.0))
	ctx.rotate(0.12)
	Art.rr(ctx, -19.0, -25.0, 38.0, 50.0, 5.0)
	ctx.fillStyle = "#ffffff"
	ctx.fill()
	ctx.lineWidth = 4.0
	ctx.strokeStyle = GUI.INK
	ctx.stroke()
	Art.rr(ctx, -19.0, -25.0, 38.0, 12.0, 5.0)
	ctx.fillStyle = "#f0423a"
	ctx.fill()
	ctx.stroke()
	ctx.beginPath()
	for k in [-4.0, 5.0, 14.0]:
		ctx.moveTo(-11.0, k)
		ctx.lineTo((2.0 if (k == 14.0) else 11.0), k)
	ctx.lineWidth = 3.0
	ctx.strokeStyle = "#9ab0c8"
	ctx.stroke()
	ctx.translate((12.0 + (5.0 * sin((t * 9.0)))), 8.0)
	ctx.rotate(0.6)
	Art.rr(ctx, -4.0, -26.0, 8.0, 26.0, 2.0)
	ctx.fillStyle = "#ffc81e"
	ctx.fill()
	ctx.lineWidth = 3.0
	ctx.strokeStyle = GUI.INK
	ctx.stroke()
	ctx.beginPath()
	ctx.moveTo(-4.0, 0.0)
	ctx.lineTo(4.0, 0.0)
	ctx.lineTo(0.0, 8.0)
	ctx.closePath()
	ctx.fillStyle = GUI.INK
	ctx.fill()
	ctx.restore()

static func decor(ctx = null, t = null, night = null):
	var at = Reviews.tier().get("at")
	var W = CONFIG.W
	var ex = max(0.0, CONFIG.VIEW.get("x"))
	if ((at >= 3.7) and (night < 1.0)):
		var _t1 = func(x = null):
			return (53.0 + (13.0 * abs(sin(((x / 192.0) * PI)))))
		var y = _t1
		var gold = (at >= 4.4)
		var n = ceil((ex / 32.0))
		var cols = ["#ff4f86", "#ffd23f", "#4cc832", "#2aa8f0", "#a86af0"]
		ctx.save()
		ctx.globalAlpha = (1.0 - night)
		ctx.beginPath()
		var i = ((-n) * 2.0)
		while (i <= (60.0 + (n * 2.0))):
			ctx.lineTo((i * 16.0), y.call((i * 16.0)))
			# next
			i += 1.0
		ctx.lineWidth = 3.0
		ctx.strokeStyle = GUI.INK
		ctx.stroke()
		var i_2 = (-n)
		while (i_2 < (30.0 + n)):
			var x_2 = (16.0 + (i_2 * 32.0))
			var q = y.call(x_2)
			if (G.t(gold) and (fmod(i_2, 2.0) == 0.0)):
				GUI.icon(ctx, "star", x_2, (q + 10.0), (11.0 + sin(((t * 4.0) + i_2))))
			else:
				ctx.beginPath()
				ctx.moveTo((x_2 - 9.0), q)
				ctx.lineTo((x_2 + 9.0), q)
				ctx.lineTo(x_2, (q + 19.0))
				ctx.closePath()
				ctx.fillStyle = G.i(cols, fmod((i_2 + 100.0), 5.0))
				ctx.fill()
				ctx.lineWidth = 2.0
				ctx.stroke()
			# next
			i_2 += 1.0
		ctx.restore()
	if (at < 2.7):
		for s in ([-1.0, 1.0] if (at < 1.9) else [1.0]):
			var x_3 = ((W + ex) if (s > 0.0) else (-ex))
			ctx.beginPath()
			for r in [22.0, 42.0, 62.0]:
				ctx.moveTo((x_3 - (s * r)), 50.0)
				ctx.quadraticCurveTo((x_3 - ((s * r) * 0.45)), (50.0 + (r * 0.45)), x_3, (50.0 + r))
			for _t2 in [[72.0, 12.0], [50.0, 50.0], [12.0, 72.0]]:
				var a = G.at(_t2, 0)
				var b = G.at(_t2, 1)
				ctx.moveTo(x_3, 50.0)
				ctx.lineTo((x_3 - (s * a)), (50.0 + b))
			ctx.lineWidth = 3.0
			ctx.strokeStyle = "rgba(255,255,255,.95)"
			ctx.stroke()

static func flies(ctx = null, t = null):
	if (Reviews.tier().get("at") >= 1.9):
		return
	for i in range(0, G.up(3.0)):
		var x = ((480.0 + (330.0 * sin(((t * (0.5 + (i * 0.13))) + (i * 2.0))))) + (14.0 * sin(((t * 9.0) + i))))
		var y = (262.0 + (34.0 * sin(((t * (0.9 + (i * 0.2))) + i))))
		ctx.fillStyle = "rgba(255,255,255,.8)"
		for s in [-1.0, 1.0]:
			ctx.beginPath()
			ctx.ellipse((x + (s * 4.0)), (y - 4.0), 5.0, (2.6 + sin((t * 60.0))), (s * 0.5), 0.0, 7.0)
			ctx.fill()
		ctx.beginPath()
		ctx.arc(x, y, 4.0, 0.0, 7.0)
		ctx.fillStyle = "#2a1a10"
		ctx.fill()

