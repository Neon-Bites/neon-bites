# Made by tools/convert.js from the game code. Change the game there, not here.
class_name Reviews
extends RefCounted

static var START
static var PULL
static var FRESH
static var COLD
static var STAY
static var EAT
static var TIERS
static var LINES
static var last
static var KEEP
static var ADVICE
static var page
static var ROWS

static func setup():
	pass
	START = 3.0
	PULL = 0.07
	FRESH = 9.0
	COLD = 24.0
	STAY = 1.9
	EAT = 0.9
	TIERS = [{"at": 4.4, "name": "FAMOUS", "color": "#a050e8", "spawn": 0.8, "tips": 1.5, "desc": "lots more customers, tips +50%"}, {"at": 3.7, "name": "POPULAR", "color": "#3cb828", "spawn": 0.9, "tips": 1.25, "desc": "more customers, tips +25%"}, {"at": 2.7, "name": "NICE PLACE", "color": "#f09a1a", "spawn": 1.0, "tips": 1.0, "desc": "good reviews bring more customers"}, {"at": 1.9, "name": "QUIET", "color": "#e0641c", "spawn": 1.15, "tips": 0.75, "desc": "fewer customers, smaller tips"}, {"at": 0.0, "name": "AVOIDED", "color": "#e8382c", "spawn": 1.3, "tips": 0.5, "desc": "few customers, tiny tips"}]
	LINES = {"best": ["Fast AND piping hot!", "Wow, hot and so quick!", "Best service on the beach!", "Perfect! I'll tell my friends!"], "bestCool": ["Fast AND super fresh!", "Wow, fresh and so quick!", "Best service on the beach!", "Perfect! I'll tell my friends!"], "fast": ["That was fast!", "Wow, no waiting at all!", "Speedy service!", "Here already? Amazing!"], "hot": ["Mmm, nice and hot!", "Fresh off the heat. Yum!", "Piping hot, just how I like it!", "Hot and tasty!"], "hotCool": ["Mmm, so fresh!", "Made just for me. Yum!", "Lovely and fresh!", "Fresh and tasty!"], "ok": ["Pretty good, thanks!", "Not bad at all.", "Tasty! A bit quicker next time?", "Nice little place."], "slowHot": ["Slow, but nice and hot!", "Worth the wait... just about.", "Hot food, long wait."], "slowCool": ["Slow, but nice and fresh!", "Worth the wait... just about.", "Fresh food, long wait."], "slow": ["That took ages...", "The service was so slow!", "I nearly gave up waiting.", "Finally! I was starving."], "cold": ["My food was cold!", "Brr, this went cold.", "How long was this sitting there?"], "coldCool": ["This is not very fresh.", "It was all warm!", "How long was this sitting there?"], "again": ["Was this reheated?", "Tastes a bit warmed up...", "Hmm, not very fresh."], "againCool": ["Has this been here a while?", "Tastes a bit old...", "Hmm, not very fresh."], "smoke": ["Is something burning?", "Good food, smoky kitchen!", "Cough! What is that smell?"], "smokeMelt": ["Is something melting?", "Good food, sticky kitchen!", "Oh no, what a puddle!"], "smokeSoggy": ["Is something overcooked?", "Good food, messy kitchen!", "Oh dear, what is in that pot?"], "left": ["Too slow! I'm leaving!", "I waited forever!", "I'm going somewhere else!", "Still no food? Bye!"]}
	last = ""
	KEEP = 30.0
	ADVICE = [{"key": "wait", "kinds": ["slow", "slowHot", "left"], "icon": "clock", "name": "They wait too long", "count": "said it was slow, or left", "how": "Never let the kitchen stand still, and serve the most impatient customer first.", "upg": "speed"}, {"key": "cold", "kinds": ["cold"], "icon": "plate", "name": "Food sits on the plate too long", "count": "got old food", "how": "Hand food over as soon as it is on the plate.", "upg": "plates"}, {"key": "again", "kinds": ["again"], "icon": "flame", "name": "They notice old food", "count": "got food that was kept too long", "how": "", "upg": "keepwarm"}, {"key": "smoke", "kinds": ["smoke"], "icon": "pan", "name": "", "count": "", "how": "", "upg": "nonstick"}, {"key": "ok", "kinds": ["ok", "hot", "fast"], "icon": "star", "name": "Nearly perfect", "count": "were almost fully happy", "how": "Be quick AND serve it fresh: that is what gets you 5 stars.", "upg": "patience"}]
	page = 0.0
	ROWS = 4.0

static func rep(id = null):
	return (G.i((Save.data.get("rep") if G.t(Save.data.get("rep")) else {}), (id if G.t(id) else Save.data.get("shop"))) if G.t(G.i((Save.data.get("rep") if G.t(Save.data.get("rep")) else {}), (id if G.t(id) else Save.data.get("shop")))) else START)

static func tier(id = null):
	var r = rep(id)
	var _t2 = func(t, _p1):
		return (r >= t.get("at"))
	return G.find(TIERS, _t2)

static func quality(id = null, spec = null):
	if (id == "soda"):
		return null
	var age = (spec.get("age") if G.t(spec.get("age")) else 0.0)
	return (-1.5 if (age >= COLD) else (-0.8 if G.t(spec.get("again")) else (0.0 if (G.t(spec.get("kept")) or (age > FRESH)) else 0.5)))

static func judge(wait = null, food = null, combo = null, smoke = null):
	var stars_2 = max(1.0, min(5.0, ((((2.3 + (2.2 * wait)) + (0.2 if (food == null) else food)) + (0.3 if G.t(combo) else 0.0)) - (0.4 if G.t(smoke) else 0.0))))
	var fresh = (food == 0.5)
	var quick = (wait >= 0.65)
	var slow = (wait < 0.35)
	var kind = ("cold" if G.eq(food, -1.5) else (("slowHot" if G.t(fresh) else "slow") if G.t(slow) else ("again" if G.eq(food, -0.8) else ("smoke" if G.t(smoke) else (("best" if G.t(fresh) else "fast") if G.t(quick) else ("hot" if G.t(fresh) else "ok"))))))
	return {"stars": stars_2, "kind": kind}

static func line(kind = null):
	if ((kind == "smoke") and (CONFIG.ruinKind() != "burn")):
		kind = ("smokeMelt" if (CONFIG.ruinKind() == "melt") else "smokeSoggy")
	var cool = G.i({"best": "bestCool", "hot": "hotCool", "slowHot": "slowCool", "cold": "coldCool", "again": "againCool"}, kind)
	var _t2 = func(l, _p1):
		return (not G.eq(l, last))
	var list = G.filter(G.i(LINES, (cool if (G.t(cool) and G.t(CONFIG.servedCold())) else kind)), _t2)
	last = G.i(list, floor((randf() * G.n(list))))
	return last

static func add(game = null, c = null, r = null):
	var text = (r.get("text") if G.t(r.get("text")) else Talk.fit(c, line(r.get("kind"))))
	var was = tier()
	var n = (Shift.CRITIC.get("reviews") if G.t(c.get("critic")) else (c.get("reg").get("review") if G.t(c.get("reg").get("review")) else 1.0))
	c.says = {"text": text, "stars": r.get("stars")}
	c.stay = STAY
	game.get("reviews").append({"name": (c.get("reg").get("who") if G.t(c.get("critic")) else c.get("reg").get("name")), "text": text, "stars": r.get("stars"), "kind": r.get("kind")})
	Save.data.rep = (Save.data.get("rep") if G.t(Save.data.get("rep")) else {})
	var rep_2 = Save.data.get("rep")
	var id = Save.data.get("shop")
	for i in range(0, G.up(n)):
		game.get("ratings").append(r.get("stars"))
		G.si(rep_2, id, (rep(id) + ((r.get("stars") - rep(id)) * PULL)))
	keep(id, {"w": c.get("who"), "n": (c.get("reg").get("who") if G.t(c.get("critic")) else c.get("reg").get("name")), "t": text, "s": r.get("stars"), "k": r.get("kind")})
	if (r.get("stars") >= 4.5):
		Awards.add("five")
	if (G.t(c.get("critic")) and G.t(r.get("text"))):
		Shift.verdict(game, c, r)
	else:
		if G.t(c.get("critic")):
			Shift.left(c)
	var now = tier()
	if ((not G.eq(now, was)) and (not G.includes(game.get("told"), now.get("name")))):
		game.get("told").append(now.get("name"))
		var up = (now.get("at") > was.get("at"))
		Sfx.play(("win" if G.t(up) else "lose"))
		FX.float_((("REPUTATION UP: " + G.s(now.get("name")) + "!") if G.t(up) else ("REPUTATION DOWN: " + G.s(now.get("name")))), (CONFIG.W / 2.0), 366.0, ("#ffe14d" if G.t(up) else "#ff8a7a"), 27.0, 2.4)
		FX.float_(now.get("desc"), (CONFIG.W / 2.0), 396.0, "#ffffff", 20.0, 2.4)

static func color(s = null):
	return ("#3cb828" if (s >= 3.8) else ("#f0a01a" if (s >= 2.7) else "#e8382c"))

static func stars(ctx = null, x = null, y = null, r = null, size = null, gap = null):
	for i in range(0, G.up(5.0)):
		var sx = (x + ((i - 2.0) * gap))
		var part = max(0.0, min(1.0, (r - i)))
		GUI.icon(ctx, "star", sx, y, size, true)
		if (part >= 0.98):
			GUI.icon(ctx, "star", sx, y, size)
		else:
			if (part > 0.02):
				ctx.save()
				ctx.beginPath()
				ctx.rect((sx - (size * 1.1)), (y - (size * 1.2)), ((size * 2.2) * part), (size * 2.4))
				ctx.clip()
				GUI.icon(ctx, "star", sx, y, size)
				ctx.restore()

static func drawBubble(ctx = null, c = null):
	var age = (STAY - c.get("stay"))
	var k = max(0.05, min(1.0, (age / 0.16)))
	var s = c.get("says")
	var w = max(178.0, min(288.0, (GUI.width(ctx, s.get("text"), 23.0, 600.0) + 36.0)))
	var two = (GUI.width(ctx, s.get("text"), 23.0, 600.0) > 254.0)
	var h = (98.0 if G.t(two) else 72.0)
	var y = (208.0 - h)
	ctx.save()
	ctx.translate(c.get("x"), 224.0)
	ctx.scale((k * (1.0 + (0.12 * sin((k * PI))))), (k * (1.0 + (0.12 * sin((k * PI))))))
	ctx.translate((-c.get("x")), -224.0)
	ctx.save()
	ctx.shadowColor = "rgba(0,0,0,.25)"
	ctx.shadowBlur = 8.0
	ctx.shadowOffsetY = 3.0
	Art.rr(ctx, (c.get("x") - (w / 2.0)), y, w, h, 22.0)
	ctx.fillStyle = "#ffffff"
	ctx.fill()
	ctx.restore()
	Art.rr(ctx, (c.get("x") - (w / 2.0)), y, w, h, 22.0)
	ctx.lineWidth = 4.0
	ctx.strokeStyle = color(s.get("stars"))
	ctx.stroke()
	ctx.beginPath()
	ctx.moveTo((c.get("x") - 12.0), 205.0)
	ctx.lineTo(c.get("x"), 224.0)
	ctx.lineTo((c.get("x") + 12.0), 205.0)
	ctx.fillStyle = "#ffffff"
	ctx.fill()
	ctx.stroke()
	ctx.fillRect((c.get("x") - 11.0), 200.0, 22.0, 6.0)
	stars(ctx, c.get("x"), (y + 20.0), floor(s.get("stars") + 0.5), 11.0, 26.0)
	GUI.wrap_(ctx, s.get("text"), c.get("x"), (y + (63.0 if G.t(two) else 49.0)), 23.0, 254.0, 25.0, "#5a2e12", "center")
	ctx.restore()

static func keep(id = null, note = null, _p1 = null, _p2 = null):
	Save.data.said = (Save.data.get("said") if G.t(Save.data.get("said")) else {})
	var all = Save.data.get("said")
	G.si(all, id, G.slice(([note] + (G.i(all, id) if G.t(G.i(all, id)) else [])), 0.0, KEEP))

static func said():
	return (G.i((Save.data.get("said") if G.t(Save.data.get("said")) else {}), Save.data.get("shop")) if G.t(G.i((Save.data.get("said") if G.t(Save.data.get("said")) else {}), Save.data.get("shop"))) else [])

static func words(a = null, what = null):
	return (G.i(CONFIG.ruin(), what) if (a.get("key") == "smoke") else (("Take food out of the " + G.s(G.toLowerCase(CONFIG.keeper())) + " before it goes off.") if ((a.get("key") == "again") and (what == "how")) else G.i(a, what)))

static func hits(a = null):
	var _t2 = func(q, _p1):
		return G.includes(a.get("kinds"), q.get("k"))
	return G.n(G.filter(said(), _t2))

static func advice():
	var _t2 = func(a, _p1):
		return ((a.get("key") != "ok") and (hits(a) > 0.0))
	var _t3 = func(a_2, b):
		return (hits(b) - hits(a_2))
	var bad = G.sort(G.filter(ADVICE, _t2), _t3)
	var _t5 = func(a_3, _p4):
		return ((a_3.get("key") == "ok") and (hits(a_3) > 0.0))
	var ok = G.filter(ADVICE, _t5)
	return G.slice(G.concat(bad, ok), 0.0, 3.0)

static func helps(a = null):
	var _t3 = func(_t1, _p2):
		var k = G.at(_t1, 0)
		return G.eq(k, a.get("upg"))
	var u = G.find(CONFIG.shopUpgrades(), _t3)
	return (G.i(u, 1.0).get("name") if (G.t(u) and (Save.upg(a.get("upg")) < G.n(G.i(u, 1.0).get("costs")))) else "")

static func open(app = null, _p1 = null):
	page = 0.0
	App.go("reviews")

static func build(ui = null, app = null):
	var pages = ceil((G.n(said()) / float(ROWS)))
	if (pages > 1.0):
		var _t1 = func():
			page -= 1.0
			UI.build(App)
		UI.btn(330.0, 151.0, 48.0, 32.0, "", _t1, "#22e4ff", {"icon": "prev", "disabled": (page <= 0.0), "pad": true})
		var _t2 = func():
			page += 1.0
			UI.build(App)
		UI.btn(428.0, 151.0, 48.0, 32.0, "", _t2, "#22e4ff", {"icon": "next", "disabled": (page >= (pages - 1.0)), "pad": true})
	var _t3 = func():
		return App.go("title")
	UI.btn(254.0, 478.0, 220.0, 52.0, "BACK", _t3, "#ffffff", {"size": 23.0, "icon": "back"})
	var _t4 = func():
		return App.go("upgrades")
	UI.btn(486.0, 478.0, 220.0, 52.0, "UPGRADES", _t4, "#22e4ff", {"size": 23.0, "icon": "upgrade", "alert": UI.canUpgrade()})

static func draw(ctx = null, t = null, TX = null):
	var list = said()
	var rep_2 = rep()
	var T = tier()
	var i = G.indexOf(TIERS, T)
	var RED = "#d8560e"
	GUI.box(ctx, 24.0, 40.0, 912.0, 428.0, "WHAT CUSTOMERS THINK", "#f0901a")
	GUI.card(ctx, 42.0, 72.0, 876.0, 70.0, false)
	GUI.fit(ctx, CONFIG.shop().get("name"), 60.0, 92.0, 21.0, 200.0, RED, "left")
	Sprites.Art_text(ctx, T.get("name"), 60.0, 120.0, 18.0, T.get("color"), "left", 0.0, 900.0)
	stars(ctx, 350.0, 107.0, rep_2, 15.0, 34.0)
	Sprites.Art_text(ctx, G.toFixed(rep_2, 1.0), 450.0, 108.0, 27.0, RED, "left", 0.0, 900.0)
	if (i > 0.0):
		var up = G.i(TIERS, (i - 1.0))
		GUI.bar(ctx, 520.0, 82.0, 380.0, 22.0, ((rep_2 - T.get("at")) / float((up.get("at") - T.get("at")))), up.get("color"))
		Sprites.Art_text(ctx, (G.s(G.toFixed(max(0.1, (up.get("at") - rep_2)), 1.0)) + " more stars to " + G.s(up.get("name"))), 710.0, 93.5, 14.5, "#ffffff", "center", 4.0, 900.0)
		GUI.fit(ctx, (G.s(up.get("name")) + ": " + G.s(up.get("desc"))), 710.0, 123.0, 15.0, 376.0, TX, "center", 0.0, 600.0)
	else:
		Sprites.Art_text(ctx, "The best name in town!", 710.0, 95.0, 19.0, T.get("color"), "center", 0.0, 900.0)
		GUI.fit(ctx, ("You get " + G.s(T.get("desc"))), 710.0, 121.0, 15.0, 376.0, TX, "center", 0.0, 600.0)
	Sprites.Art_text(ctx, "THEY SAID", 46.0, 168.0, 19.0, RED, "left", 0.0, 900.0)
	if (not G.t(G.n(list))):
		GUI.card(ctx, 42.0, 190.0, 434.0, 262.0, false)
		GUI.icon(ctx, "happy", 259.0, 268.0, 30.0)
		Sprites.Art_text(ctx, "No comments yet", 259.0, 326.0, 22.0, RED, "center", 0.0, 900.0)
		GUI.wrap_(ctx, "Play a shift here and read what your customers say about it.", 259.0, 364.0, 16.0, 340.0, 21.0, TX, "center")
	else:
		var _t2 = func(q, _p1):
			return (q.get("s") >= 3.8)
		var good = G.n(G.filter(list, _t2))
		var _t4 = func(q_2, _p3):
			return (q_2.get("s") < 2.7)
		var bad = G.n(G.filter(list, _t4))
		var _t6 = func(_t5, k):
			var icon = G.at(_t5, 0)
			var n = G.at(_t5, 1)
			if G.t(icon):
				GUI.icon(ctx, icon, (162.0 + (k * 56.0)), 167.0, 10.0)
			else:
				drawSoSo(ctx, (162.0 + (k * 56.0)), 167.0, 10.0)
			Sprites.Art_text(ctx, (G.s(n)), (177.0 + (k * 56.0)), 168.0, 17.0, TX, "left", 0.0, 900.0)
		G.forEach([["happy", good], ["", ((G.n(list) - good) - bad)], ["sad", bad]], _t6)
		var pages = ceil((G.n(list) / float(ROWS)))
		if (pages > 1.0):
			Sprites.Art_text(ctx, (G.s((page + 1.0)) + "/" + G.s(pages)), 403.0, 168.0, 16.0, TX, "center", 0.0, 900.0)
		var _t7 = func(q_3, k_2):
			return drawNote(ctx, q_3, 42.0, (190.0 + (k_2 * 66.0)), TX)
		G.forEach(G.slice(list, (page * ROWS), ((page + 1.0) * ROWS)), _t7)
	var _t9 = func(a, _p8):
		return G.includes(["wait", "cold", "smoke"], a.get("key"))
	var tips = (advice() if G.t(G.n(list)) else G.filter(ADVICE, _t9))
	Sprites.Art_text(ctx, ("WHAT COULD BE BETTER" if G.t(G.n(list)) else "HOW TO GET 5 STARS"), 488.0, 168.0, 19.0, RED, "left", 0.0, 900.0)
	if (not G.t(G.n(tips))):
		GUI.card(ctx, 484.0, 190.0, 434.0, 262.0, true)
		GUI.icon(ctx, "trophy", 701.0, 262.0, (32.0 + sin((t * 3.0))))
		Sprites.Art_text(ctx, "Nothing at all!", 701.0, 322.0, 24.0, "#2a8a1a", "center", 0.0, 900.0)
		GUI.wrap_(ctx, "Everybody loved it. Keep serving fast and fresh.", 701.0, 360.0, 16.0, 340.0, 21.0, TX, "center")
	var _t12 = func(a_2, k_3):
		var y = (190.0 + (k_3 * 88.0))
		var n_2 = hits(a_2)
		var help = helps(a_2)
		GUI.card(ctx, 484.0, y, 434.0, 84.0, false)
		UI.badge(ctx, 520.0, (y + 42.0), a_2.get("icon"))
		GUI.fit(ctx, (words(a_2, "name") if G.t(G.n(list)) else G.i(["Be quick", "Serve it fresh", CONFIG.ruin().get("short")], k_3)), 556.0, (y + 17.0), 18.0, 350.0, ("#2a8a1a" if (a_2.get("key") == "ok") else "#c0301c"), "left")
		var how = words(a_2, "how")
		var lines = (2.0 if (GUI.width(ctx, how, 14.0, 600.0) > 350.0) else 1.0)
		GUI.wrap_(ctx, how, 556.0, (y + (44.0 if (lines == 2.0) else 38.0)), 14.0, 350.0, 16.0, TX)
		var _t11 = func(s, _p10):
			return s
		var foot = G.join(G.filter([((G.s(n_2) + " of " + G.s(G.n(list)) + " " + G.s(words(a_2, "count"))) if G.t(G.n(list)) else ""), (("Helps: " + G.s(help)) if G.t(help) else "")], _t11), "  ·  ")
		if G.t(foot):
			GUI.fit(ctx, foot, 556.0, (y + (72.0 if (lines == 2.0) else 62.0)), 13.0, 350.0, "#8a3ac8", "left")
	G.forEach(tips, _t12)

static func drawSoSo(ctx = null, x = null, y = null, s = null):
	ctx.beginPath()
	ctx.arc(x, y, s, 0.0, 7.0)
	ctx.fillStyle = "#ffd23f"
	ctx.fill()
	ctx.lineWidth = (s * 0.16)
	ctx.strokeStyle = GUI.INK
	ctx.stroke()
	ctx.fillStyle = GUI.INK
	for d in [-0.34, 0.34]:
		ctx.beginPath()
		ctx.arc((x + (d * s)), (y - (s * 0.2)), (s * 0.13), 0.0, 7.0)
		ctx.fill()
	ctx.beginPath()
	ctx.moveTo((x - (s * 0.4)), (y + (s * 0.35)))
	ctx.lineTo((x + (s * 0.4)), (y + (s * 0.35)))
	ctx.stroke()

static func drawNote(ctx = null, q = null, x = null, y = null, TX = null):
	var im = Sprites.img(("person" + G.s(q.get("w"))))
	var mood = (1.0 if (q.get("s") >= 3.8) else (0.0 if (q.get("s") >= 2.7) else (3.0 if (q.get("k") == "left") else 2.0)))
	GUI.card(ctx, x, y, 434.0, 62.0, false)
	ctx.save()
	Art.rr(ctx, (x + 7.0), (y + 6.0), 50.0, 50.0, 10.0)
	ctx.fillStyle = SkinArt.lin(ctx, 0.0, y, 0.0, (y + 62.0), [[0.0, "#9ae4ff"], [1.0, "#ffe9b8"]])
	ctx.fill()
	ctx.clip()
	if G.t(im):
		ctx.drawImage(im, ((mood * 255.0) + 38.0), 45.0, 180.0, 180.0, (x + 7.0), (y + 6.0), 50.0, 50.0)
	ctx.restore()
	Art.rr(ctx, (x + 7.0), (y + 6.0), 50.0, 50.0, 10.0)
	ctx.lineWidth = 2.5
	ctx.strokeStyle = color(q.get("s"))
	ctx.stroke()
	GUI.fit(ctx, q.get("n"), (x + 70.0), (y + 19.0), 17.0, 210.0, "#d8560e", "left")
	stars(ctx, (x + 372.0), (y + 18.0), floor(q.get("s") + 0.5), 9.0, 22.0)
	GUI.fit(ctx, ("\"" + G.s(q.get("t")) + "\""), (x + 70.0), (y + 43.0), 16.0, 352.0, TX, "left", 0.0, 600.0)

static func drawPill(ctx = null, x = null, y = null):
	var T = tier()
	var w = 262.0
	Art.rr(ctx, (x - (w / 2.0)), (y - 14.0), w, 28.0, 14.0)
	ctx.fillStyle = "#fff6e0"
	ctx.fill()
	ctx.lineWidth = 3.0
	ctx.strokeStyle = GUI.INK
	ctx.stroke()
	stars(ctx, (x - 71.0), y, rep(), 9.0, 21.0)
	Sprites.Art_text(ctx, T.get("name"), (x + 37.0), (y + 1.0), 16.0, T.get("color"), "center", 0.0, 900.0)
	ctx.beginPath()
	ctx.arc((x + 114.0), y, 10.0, 0.0, 7.0)
	ctx.fillStyle = "#2aa8f0"
	ctx.fill()
	ctx.lineWidth = 2.0
	ctx.strokeStyle = GUI.INK
	ctx.stroke()
	ctx.beginPath()
	ctx.moveTo((x + 111.0), (y - 5.0))
	ctx.lineTo((x + 117.0), y)
	ctx.lineTo((x + 111.0), (y + 5.0))
	ctx.lineWidth = 3.0
	ctx.strokeStyle = "#ffffff"
	ctx.stroke()

