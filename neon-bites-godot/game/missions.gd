# Made by tools/convert.js from the game code. Change the game there, not here.
class_name Missions
extends RefCounted

static var KINDS
static var PAY
static var MODES
static var RANKS
static var STEP
static var up
static var back
static var tab

static func setup():
	pass
	var _t1 = func(m = null):
		return ("Serve " + G.s(m.get("n")) + " customers")
	var _t2 = func(m_2 = null):
		return (G.s(G.i(CONFIG.SHOPS, m_2.get("shop")).get("name")) + ": sell " + G.s(m_2.get("n")) + " dishes")
	var _t3 = func(m_3 = null):
		return ("Get " + G.s(m_3.get("n")) + " five-star comments")
	var _t4 = func(m_4 = null):
		return ("Serve " + G.s(m_4.get("n")) + " drinks")
	var _t5 = func(m_5 = null):
		return ("Serve " + G.s(m_5.get("n")) + " customers super fast")
	var _t6 = func(m_6 = null):
		return (G.s(G.i(CONFIG.SHOPS, m_6.get("shop")).get("name")) + ": serve " + G.s(G.i(Regulars.LIST, m_6.get("who")).get("name")) + G.s(("" if (m_6.get("n") == 1.0) else (" " + G.s(m_6.get("n")) + " times"))))
	var _t7 = func(m_7 = null):
		return ("Earn " + G.s(GUI.num(m_7.get("n"))) + " shells from orders")
	var _t8 = func(m_8 = null):
		return ("Start FEVER " + G.s(m_8.get("n")) + " times")
	var _t9 = func(m_9 = null):
		return ("Chase away " + G.s(m_9.get("n")) + " seagulls")
	var _t10 = func(m_10 = null):
		return ("Reach the goal of a shift" if (m_10.get("n") == 1.0) else ("Reach the goal in " + G.s(m_10.get("n")) + " shifts"))
	var _t11 = func(m_11 = null):
		return ("Win " + G.s(m_11.get("n")) + " stars")
	var _t12 = func(m_12 = null):
		return ("A shift where nobody walks out" if (m_12.get("n") == 1.0) else (G.s(m_12.get("n")) + " shifts where nobody walks out"))
	var _t13 = func(m_13 = null):
		return ("Finish a shift challenge" if (m_13.get("n") == 1.0) else ("Finish " + G.s(m_13.get("n")) + " shift challenges"))
	KINDS = [{"k": "served", "icon": "happy", "n": [15.0, 40.0, 80.0], "text": _t1}, {"k": "food", "icon": "plate", "n": [10.0, 25.0, 50.0], "text": _t2}, {"k": "five", "icon": "star", "n": [5.0, 15.0, 35.0], "text": _t3}, {"k": "drinks", "icon": "soda", "n": [10.0, 25.0, 50.0], "text": _t4}, {"k": "quick", "icon": "clock", "n": [8.0, 20.0, 40.0], "text": _t5}, {"k": "friend", "icon": "heart", "n": [1.0, 3.0, 5.0], "text": _t6}, {"k": "earned", "icon": "coin", "n": [2.0, 5.0, 12.0], "text": _t7}, {"k": "fevers", "icon": "flame", "n": [2.0, 5.0, 12.0], "text": _t8}, {"k": "gulls", "icon": "bolt", "n": [2.0, 5.0, 10.0], "text": _t9}, {"k": "wins", "icon": "levels", "n": [1.0, 3.0, 6.0], "text": _t10}, {"k": "stars", "icon": "star", "n": [2.0, 6.0, 12.0], "text": _t11}, {"k": "stay", "icon": "sad", "n": [1.0, 2.0, 4.0], "text": _t12}, {"k": "challenges", "icon": "check", "n": [1.0, 3.0, 6.0], "text": _t13}]
	PAY = [0.25, 0.6, 1.5]
	MODES = [{"d": "easy", "name": "EASY", "color": "#4cc832", "more": 1.0, "many": 1.0, "points": 1.0, "gifts": [[], [], ["time", "calm"]]}, {"d": "normal", "name": "MEDIUM", "color": "#ffb31a", "more": 1.5, "many": 1.25, "points": 2.0, "gifts": [[], ["time", "calm"], ["cash"]]}, {"d": "hard", "name": "HARD", "color": "#f0382e", "more": 2.5, "many": 1.5, "points": 3.0, "gifts": [["time", "calm"], ["cash"], ["double", "gold"]]}]
	RANKS = [{"name": "DISHWASHER", "at": 0.0, "gift": ""}, {"name": "KITCHEN HELPER", "at": 2.0, "gift": "time"}, {"name": "LINE COOK", "at": 6.0, "gift": "calm"}, {"name": "GRILL COOK", "at": 14.0, "gift": "cash"}, {"name": "SOUS CHEF", "at": 26.0, "gift": "double"}, {"name": "HEAD CHEF", "at": 44.0, "gift": "double"}, {"name": "MASTER CHEF", "at": 70.0, "gift": "gold"}, {"name": "BEACH LEGEND", "at": 110.0, "gift": "gold"}]
	STEP = 0.02
	up = null
	back = "title"
	tab = "normal"

static func mode(d = null):
	var _t2 = func(q, _p1):
		return G.eq(q.get("d"), d)
	return G.find(MODES, _t2)

static func kind(m = null):
	var _t2 = func(q, _p1):
		return G.eq(q.get("k"), m.get("k"))
	return G.find(KINDS, _t2)

static func text(m = null, _p1 = null, _p2 = null, _p3 = null, _p4 = null, _p5 = null, _p6 = null, _p7 = null, _p8 = null):
	return G.c(kind(m).get("text"), [m])

static func count(m = null):
	return Awards.stat((G.s((("friend_" + G.s(m.get("who"))) if (m.get("k") == "friend") else (("food_" + G.s(m.get("shop"))) if (m.get("k") == "food") else m.get("k")))) + "@" + G.s(m.get("d"))))

static func have(m = null):
	return max(0.0, min(m.get("n"), (count(m) - m.get("from"))))

static func isDone(m = null):
	return (have(m) >= m.get("n"))

static func goal(d = null):
	var D = G.i(CONFIG.DIFFICULTY, d)
	return (((CONFIG.targetFor(Save.data.get("unlocked")) * D.get("target")) * D.get("time")) / 60.0)

static func fresh(d = null, k = null, size = null):
	var _t2 = func(z, _p1):
		return G.eq(z.get("k"), k)
	var q = G.find(KINDS, _t2)
	var M = mode(d)
	var own = Save.data.get("owned")
	var G_ = G.i(M.get("gifts"), size)
	var pay_2 = (floor((((goal(d) * G.i(PAY, size)) * M.get("more")) / 10.0) + 0.5) * 10.0)
	var m = {"d": d, "k": k, "size": size, "n": G.i(q.get("n"), size), "from": 0.0, "pay": max(20.0, min((3000.0 * M.get("more")), pay_2)), "gift": (G.i(G_, floor((randf() * G.n(G_)))) if G.t(G.n(G_)) else ""), "shop": G.i(own, floor((randf() * G.n(own)))), "who": 0.0, "told": false}
	m.who = G.i(Regulars.here(m.get("shop")), floor((randf() * 8.0)))
	if (k == "earned"):
		m.n = (floor(((goal(d) * G.i(q.get("n"), size)) / 50.0) + 0.5) * 50.0)
	else:
		if (G.i(q.get("n"), 0.0) >= 5.0):
			m.n = (floor(((m.get("n") * M.get("many")) / 5.0) + 0.5) * 5.0)
	m.from = count(m)
	return m

static func list(d = null):
	Save.data.jobs = (Save.data.get("jobs") if G.t(Save.data.get("jobs")) else {})
	var J = Save.data.get("jobs")
	if (not G.t(G.i(J, d))):
		G.si(J, d, [fresh(d, "served", 0.0), fresh(d, "food", 0.0), fresh(d, "five", 1.0)])
		var old = Save.data.get("mis")
		if (G.t(old) and G.eq(d, Save.data.get("difficulty"))):
			var _t1 = func(m, i):
				var had = (Regulars.visits(m.get("who")) if (m.get("k") == "friend") else Awards.stat((("food_" + G.s(m.get("shop"))) if (m.get("k") == "food") else m.get("k"))))
				var f = fresh(d, m.get("k"), m.get("size"))
				f.n = m.get("n")
				f.shop = m.get("shop")
				f.who = m.get("who")
				f.pay = max(f.get("pay"), m.get("pay"))
				f.told = m.get("told")
				f.from = 0.0
				f.from = (count(f) - max(0.0, (had - m.get("from"))))
				G.si(G.i(J, d), i, f)
			G.forEach(old, _t1)
			Save.data.mis = null
	var _t4 = func(m_2, i_2):
		if ((m_2.get("k") != "friend") or G.includes(Regulars.here(m_2.get("shop")), m_2.get("who"))):
			return
		var _t3 = func(s, _p2):
			return G.includes(Regulars.here(s), m_2.get("who"))
		var home = G.find(Save.data.get("owned"), _t3)
		if G.t(home):
			m_2.shop = home
		else:
			G.si(G.i(J, d), i_2, fresh(d, "friend", m_2.get("size")))
	G.forEach(G.i(J, d), _t4)
	return G.i(J, d)

static func ready(d = null):
	var _t2 = func(m, _p1):
		return isDone(m)
	return G.some(list(d), _t2)

static func anyReady():
	var _t2 = func(M, _p1):
		return ready(M.get("d"))
	return G.some(MODES, _t2)

static func put(d = null, i = null):
	var L = list(d)
	var _t2 = func(m, _p1):
		return m.get("k")
	var avoid = G.map(L, _t2)
	var _t4 = func(q, _p3):
		return ((not G.includes(avoid, q.get("k"))) and ((q.get("k") != "gulls") or (Save.data.get("unlocked") >= CONFIG.GULL.get("fromLevel"))))
	var kinds = G.filter(KINDS, _t4)
	G.si(L, i, fresh(d, G.i(kinds, floor((randf() * G.n(kinds)))).get("k"), i))

static func give(key = null, _p1 = null):
	Boosts.set_(key, (Boosts.have(key) + 1.0))
	if (G.t(Boosts.prize(key)) and (not G.t(Save.data.get("armed")))):
		Save.data.armed = key

static func claim(d = null, i = null):
	var m = G.i(list(d), i)
	if (not G.t(isDone(m))):
		return false
	var was = rank()
	Save.data.coins += m.get("pay")
	if G.t(m.get("gift")):
		give(m.get("gift"))
	Save.data.misN = (total() + mode(d).get("points"))
	up = null
	if (rank() > was):
		up = G.i(RANKS, rank())
		give(up.get("gift"))
	put(d, i)
	Save.write()
	return true

static func canSwap():
	return (not G.eq(Save.data.get("swapDay"), Daily.day()))

static func swap(d = null, i = null):
	if ((not G.t(canSwap())) or G.t(isDone(G.i(list(d), i)))):
		return false
	Save.data.swapDay = Daily.day()
	put(d, i)
	Save.write()
	return true

static func total():
	return (Save.data.get("misN") if G.t(Save.data.get("misN")) else 0.0)

static func rank():
	var r = [0.0]
	var _t1 = func(R, i):
		if (total() >= R.get("at")):
			r[0] = i
	G.forEach(RANKS, _t1)
	return r[0]

static func pay(_p1 = null, _p2 = null):
	return (1.0 + (STEP * rank()))

static func served(c = null):
	for o in c.get("order"):
		if (o.get("id") == "soda"):
			Awards.add("drinks")
		else:
			Awards.add(("food_" + G.s(Save.data.get("shop"))))
	if (c.get("frac") > 0.6):
		Awards.add("quick")
	if ((not G.t(c.get("critic"))) and (not G.t(c.get("rude")))):
		Awards.add(("friend_" + G.s(c.get("who"))))

static func finish(g = null):
	var s = CONFIG.starsFor(g.get("earned"), g.get("target"))
	Awards.add("stars", s)
	if (s > 0.0):
		Awards.add("wins")
	if ((not G.t(g.get("lost"))) and (g.get("served") >= 6.0)):
		Awards.add("stay")
	check(g)

static func check(g = null):
	if G.t(Save.locked):
		return
	for m in list(Save.data.get("difficulty")):
		if ((not G.t(m.get("told"))) and G.t(isDone(m))):
			m.told = true
			if (not G.t(g.get("over"))):
				Sfx.play("award")
				FX.float_("MISSION DONE!", (CONFIG.W / 2.0), 400.0, "#7af0ff", 32.0, 2.6)
				FX.float_(text(m), (CONFIG.W / 2.0), 432.0, "#ffffff", 21.0, 2.6)

static func open(app = null, back_2 = null):
	back = back_2
	tab = Save.data.get("difficulty")
	if (not G.t(ready(tab))):
		for M in MODES:
			if G.t(ready(M.get("d"))):
				tab = M.get("d")
	App.go("missions")

static func build(ui = null, app = null):
	var _t2 = func(M, i):
		var _t1 = func():
			tab = M.get("d")
			G.c(ui.get("build"), [App])
		return G.c(ui.get("btn"), [(45.0 + (i * 134.0)), 154.0, 126.0, 36.0, M.get("name"), _t1, (M.get("color") if G.eq(M.get("d"), tab) else "#ffffff"), {"size": 19.0, "alert": (ready(M.get("d")) if (not G.eq(M.get("d"), tab)) else (not G.eq(M.get("d"), tab)))}])
	G.forEach(MODES, _t2)
	var _t5 = func(m, i_2):
		var y = (196.0 + (i_2 * 86.0))
		if G.t(isDone(m)):
			var _t3 = func():
				if G.t(claim(tab, i_2)):
					Sfx.play(("win" if G.t(up) else "award"))
					FX.flash = 0.3
					FX.flashColor = "#ffe14d"
					G.c(ui.get("build"), [App])
			G.c(ui.get("btn"), [722.0, (y + 38.0), 176.0, 38.0, "GET PRIZE", _t3, "#4cc832", {"size": 20.0, "pulse": true}])
		else:
			if G.t(canSwap()):
				var _t4 = func():
					if G.t(swap(tab, i_2)):
						Sfx.play("tap")
						G.c(ui.get("build"), [App])
				G.c(ui.get("btn"), [759.0, (y + 42.0), 102.0, 32.0, "SWAP", _t4, "#ffffff", {"size": 16.0, "icon": "retry"}])
	G.forEach(list(tab), _t5)
	var _t6 = func():
		up = null
		App.go(back)
	G.c(ui.get("btn"), [370.0, 478.0, 220.0, 52.0, "BACK", _t6, "#ffffff", {"size": 23.0, "icon": "back"}])

static func draw(ctx = null, t = null, TX = null):
	GUI.box(ctx, 24.0, 40.0, 912.0, 428.0, "MISSIONS", "#12a8a0")
	var r = rank()
	var R = G.i(RANKS, r)
	var N = G.i(RANKS, (r + 1.0))
	var n = total()
	var M = mode(tab)
	var P = M.get("points")
	GUI.card(ctx, 45.0, 76.0, 870.0, 72.0, (up != null))
	UI.badge(ctx, 90.0, 112.0, "trophy")
	Sprites.Art_text(ctx, ("NEW CHEF RANK!" if G.t(up) else "YOUR CHEF RANK"), 134.0, 89.0, 13.0, "#8a5a2a", "left", 0.0, 900.0)
	GUI.fit(ctx, R.get("name"), 134.0, 111.0, 23.0, 250.0, "#d8560e", "left")
	Sprites.Art_text(ctx, (("+" + G.s(floor(((r * STEP) * 100.0) + 0.5)) + "% shells on every order") if G.t(r) else "Finish missions to move up"), 134.0, 134.0, 14.0, TX, "left", 0.0, 600.0)
	if G.t(N):
		GUI.fit(ctx, ("NEXT: " + G.s(N.get("name"))), 400.0, 89.0, 13.5, 330.0, "#8a5a2a", "left")
		GUI.bar(ctx, 400.0, 98.0, 330.0, 22.0, ((n - R.get("at")) / float((N.get("at") - R.get("at")))), "#12a8a0")
		Sprites.Art_text(ctx, (G.s((n - R.get("at"))) + " / " + G.s((N.get("at") - R.get("at"))) + " points"), 565.0, 110.0, 14.0, "#ffffff", "center", 4.0, 900.0)
		GUI.fit(ctx, ("Gift: " + G.s(Boosts.item(N.get("gift")).get("name")) + ", and " + G.s(floor((STEP * 100.0) + 0.5)) + "% better pay for good"), 400.0, 134.0, 14.0, 330.0, "#8a3ac8", "left")
	else:
		GUI.fit(ctx, ("Highest rank! " + G.s(GUI.num(n)) + " points."), 400.0, 112.0, 19.0, 330.0, "#8a3ac8", "left")
	if G.t(up):
		GUI.icon(ctx, "gift", 822.0, 101.0, (17.0 + (sin((t * 5.0)) * 1.5)))
		GUI.fit(ctx, ("You got " + G.s(Boosts.item(up.get("gift")).get("name"))), 822.0, 134.0, 14.0, 170.0, "#8a3ac8", "center")
	else:
		GUI.icon(ctx, "star", 776.0, 112.0, 14.0)
		Sprites.Art_text(ctx, (G.s(GUI.num(n)) + " point" + G.s(("" if (n == 1.0) else "s"))), 798.0, 113.0, 17.0, TX, "left", 0.0, 900.0)
	GUI.fit(ctx, ("Counts when you play on " + G.s(M.get("name")) + "  ·  +" + G.s(P) + " rank point" + G.s(("" if (P == 1.0) else "s")) + " each"), 458.0, 173.0, 16.0, 450.0, "#8a5a2a", "left", 0.0, 600.0)
	var _t1 = func(m, i):
		var y = (196.0 + (i * 86.0))
		var done = isDone(m)
		var h = have(m)
		GUI.card(ctx, 45.0, y, 870.0, 80.0, done)
		UI.badge(ctx, 90.0, (y + 40.0), kind(m).get("icon"))
		GUI.fit(ctx, text(m), 134.0, (y + 24.0), 20.0, 550.0, "#d8560e", "left")
		GUI.bar(ctx, 134.0, (y + 43.0), 550.0, 23.0, (h / float(m.get("n"))), M.get("color"))
		Sprites.Art_text(ctx, (G.s(GUI.num(h)) + " / " + G.s(GUI.num(m.get("n")))), 409.0, (y + 55.5), 15.0, "#ffffff", "center", 4.0, 900.0)
		GUI.fit(ctx, (G.s(CONFIG.CURRENCY) + G.s(GUI.num(m.get("pay"))) + G.s(((" + " + G.s(Boosts.item(m.get("gift")).get("name"))) if G.t(m.get("gift")) else ""))), 810.0, (y + (22.0 if (G.t(done) or G.t(canSwap())) else 41.0)), 18.0, 194.0, "#8a3ac8", "center")
	G.forEach(list(tab), _t1)

static func drawSmall(ctx = null, x = null, y = null, TX = null):
	var M = mode(Save.data.get("difficulty"))
	Sprites.Art_text(ctx, (G.s(M.get("name")) + " MISSIONS"), (x + 126.0), (y - 14.0), 20.0, "#ffffff", "center", 5.0, 900.0)
	var _t1 = func(m, i):
		var q = (y + (i * 74.0))
		var done = isDone(m)
		var h = have(m)
		GUI.card(ctx, x, q, 252.0, 66.0, done)
		var ic = ("check" if G.t(done) else kind(m).get("icon"))
		if (ic == "soda"):
			Sprites.Art_food(ctx, "soda", (x + 26.0), (q + 33.0), 0.42)
		else:
			GUI.icon(ctx, ic, (x + 26.0), (q + 32.0), 14.0)
		GUI.fit(ctx, text(m), (x + 50.0), (q + 21.0), 15.0, 192.0, TX, "left", 0.0, 600.0)
		GUI.bar(ctx, (x + 50.0), (q + 35.0), 192.0, 19.0, (h / float(m.get("n"))), M.get("color"))
		Sprites.Art_text(ctx, ("DONE!" if G.t(done) else (G.s(GUI.num(h)) + " / " + G.s(GUI.num(m.get("n"))))), (x + 146.0), (q + 45.5), 13.0, "#ffffff", "center", 3.0, 900.0)
	G.forEach(list(M.get("d")), _t1)

