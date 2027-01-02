# Made by tools/convert.js from the game code. Change the game there, not here.
class_name Secrets
extends RefCounted

static var LIST
static var TAPS
static var MOVES
static var party
static var spot
static var taps
static var tapT
static var step
static var ORDER
static var bite
static var biteT
static var paper
static var thing
static var bottleT
static var starT
static var COMBO
static var GULLS
static var DIG
static var bookPage
static var CHEATS
static var said
static var page
static var KEYS
static var MAX
static var text
static var note
static var good

static func setup():
	pass
	LIST = [{"id": "NEONBITES", "code": true, "name": "NEON BITES", "shells": 500.0, "item": "", "n": 0.0, "say": "500 shells!", "from": "On the receipt", "hint": "Cook a perfect shift and win all 3 stars."}, {"id": "JACKPOT", "code": true, "name": "JACKPOT", "shells": 0.0, "item": "mega", "n": 1.0, "say": "10x MONEY in your next shift!", "from": "Sky-high combo", "hint": "Serve quickly, again and again, and keep your combo going."}, {"id": "BEACHPARTY", "code": true, "name": "BEACH PARTY", "shells": 0.0, "item": "double", "n": 5.0, "say": "5 DOUBLE MONEY boosts!", "from": "Message in a bottle", "hint": "Something floats on the sea while you cook. Tap it!"}, {"id": "GOLDRUSH", "code": true, "name": "GOLD RUSH", "shells": 0.0, "item": "gold", "n": 5.0, "say": "5 GOLD RUSH boosts!", "from": "In the fountain", "hint": "What shines in the fountain in town? Keep tapping it."}, {"id": "CHILLOUT", "code": true, "name": "CHILL OUT", "shells": 0.0, "item": "calm", "n": 5.0, "say": "5 CALM CROWD boosts!", "from": "A friend whispers", "hint": "Friends share their secrets. Win a heart from a regular."}, {"id": "BIRDBRAIN", "code": true, "name": "BIRD BRAIN", "shells": 0.0, "item": "time", "n": 5.0, "say": "5 EXTRA TIME boosts!", "from": "From the seagulls", "hint": "Seagulls steal more than food. Keep chasing them away."}, {"id": "RECYCLE", "code": true, "name": "RECYCLE", "shells": 400.0, "item": "", "n": 0.0, "say": "400 shells!", "from": "Found in the trash", "hint": "Someone threw a note away. Dig in the trash can."}, {"id": "LOSTWALLET", "code": true, "name": "LOST WALLET", "shells": 800.0, "item": "", "n": 0.0, "say": "800 shells!", "from": "Dropped at the door", "hint": "Rude customers drop things when you kick them out."}, {"id": "FIVESTAR", "code": true, "name": "FIVE STAR", "shells": 1000.0, "item": "", "n": 0.0, "say": "1,000 shells!", "from": "From the food critic", "hint": "Impress the one with the notebook."}, {"id": "NIGHTOWL", "code": true, "name": "NIGHT OWL", "shells": 500.0, "item": "mega", "n": 1.0, "say": "500 shells and 10x MONEY!", "from": "A falling star", "hint": "Catch a falling star during Neon Rush."}, {"id": "logo", "code": false, "name": "KNOCK KNOCK", "shells": 300.0, "item": "", "n": 0.0, "say": "300 shells!", "from": "", "hint": "Knock on the big NEON BITES sign again and again."}, {"id": "drink", "code": false, "name": "SO THIRSTY", "shells": 0.0, "item": "time", "n": 5.0, "say": "5 EXTRA TIME boosts!", "from": "", "hint": "The drink on the start screen looks very tasty."}, {"id": "wheel", "code": false, "name": "FREE RIDE", "shells": 0.0, "item": "double", "n": 3.0, "say": "3 DOUBLE MONEY boosts!", "from": "", "hint": "Somebody should give the big wheel on the map a push."}, {"id": "steps", "code": false, "name": "OLD SCHOOL", "shells": 1000.0, "item": "mega", "n": 1.0, "say": "1,000 shells and 10x MONEY!", "from": "", "hint": "On the map: up, up, down, down, left, right, left, right."}, {"id": "cheats", "code": false, "name": "CHEAT MENU", "shells": 0.0, "item": "", "n": 0.0, "say": "", "from": "", "hint": "The food and the cola on the start screen hide a menu. Tap them in the right order."}]
	TAPS = 7.0
	MOVES = ["up", "up", "down", "down", "left", "right", "left", "right"]
	party = null
	spot = ""
	taps = 0.0
	tapT = 0.0
	step = 0.0
	ORDER = ["dog", "dog", "cola", "dog", "cola", "cola"]
	bite = 0.0
	biteT = 0.0
	paper = null
	thing = null
	bottleT = 0.0
	starT = 0.0
	COMBO = 5.0
	GULLS = 3.0
	DIG = 5.0
	bookPage = 0.0
	CHEATS = [{"key": "burn", "name": "NEVER BURN", "icon": "pan", "desc": "Food never gets ruined", "once": false}, {"key": "cook", "name": "INSTANT COOK", "icon": "bolt", "desc": "Everything is ready in a blink", "once": false}, {"key": "calm", "name": "ENDLESS PATIENCE", "icon": "heart", "desc": "Customers wait forever", "once": false}, {"key": "money", "name": "10x MONEY", "icon": "trophy", "desc": "Every order pays ten times as much", "once": false}, {"key": "fever", "name": "ALWAYS FEVER", "icon": "flame", "desc": "Double tips all shift long", "once": false}, {"key": "time", "name": "+60 SECONDS", "icon": "clock", "desc": "Every shift lasts a minute longer", "once": false}, {"key": "polite", "name": "NO RUDE GUESTS", "icon": "happy", "desc": "Everybody pays", "once": false}, {"key": "shells", "name": "+10,000 SHELLS", "icon": "coin", "desc": "As often as you like", "once": true}, {"key": "shops", "name": "ALL RESTAURANTS", "icon": "map", "desc": "The whole town is yours", "once": true}, {"key": "upgrades", "name": "MAX UPGRADES", "icon": "upgrade", "desc": "For the restaurant you are in", "once": true}, {"key": "stars", "name": "5 STAR NAME", "icon": "star", "desc": "For the restaurant you are in", "once": true}, {"key": "boosts", "name": "FULL BOOSTS", "icon": "gift", "desc": "9 of every boost", "once": true}, {"key": "server", "name": "AUTO SERVER", "icon": "main", "desc": "Dresses and serves, super fast", "once": false}, {"key": "chef", "name": "AUTO COOK", "icon": "pan", "desc": "Cooks every order, super fast", "once": false}, {"key": "combo", "name": "ENDLESS COMBO", "icon": "bolt", "desc": "Your combo never runs out", "once": false}, {"key": "tips", "name": "TRIPLE TIPS", "icon": "coin", "desc": "Tips are three times bigger", "once": false}, {"key": "self", "name": "SELF COOKING", "icon": "pan", "desc": "Food flips and stirs itself", "once": false}, {"key": "warm", "name": "MAGIC WARMER", "icon": "flame", "desc": "Food in it never goes off", "once": false}, {"key": "nogull", "name": "NO SEAGULLS", "icon": "trash", "desc": "Your food is safe from birds", "once": false}, {"key": "crowd", "name": "BUSY BEACH", "icon": "happy", "desc": "The queue is always full", "once": false}, {"key": "small", "name": "SMALL ORDERS", "icon": "plate", "desc": "Everyone wants just one thing", "once": false}, {"key": "night", "name": "NEON ALL DAY", "icon": "star", "desc": "Neon Rush lasts the whole shift", "once": false}, {"key": "reviews", "name": "HAPPY REVIEWS", "icon": "heart", "desc": "Served customers give 5 stars", "once": false}, {"key": "dance", "name": "DANCE PARTY", "icon": "music", "desc": "Customers cannot stand still", "once": false}, {"key": "friends", "name": "BEST FRIENDS", "icon": "gift", "desc": "With all regulars of this place", "once": true}, {"key": "levels", "name": "+5 LEVELS", "icon": "levels", "desc": "For the restaurant you are in", "once": true}]
	said = ""
	page = 0.0
	KEYS = ["QWERTYUIOP", "ASDFGHJKL", "ZXCVBNM"]
	MAX = 12.0
	text = ""
	note = ""
	good = false

static func has(id = null, _p1 = null):
	return (not (not G.t(G.i((Save.data.get("secrets") if G.t(Save.data.get("secrets")) else {}), id))))

static func found():
	var _t2 = func(s, _p1):
		return has(s.get("id"))
	return G.n(G.filter(LIST, _t2))

static func win(s = null):
	Save.data.secrets = (Save.data.get("secrets") if G.t(Save.data.get("secrets")) else {})
	var all = Save.data.get("secrets")
	G.si(all, s.get("id"), 1.0)
	if G.t(s.get("shells")):
		Save.data.coins += s.get("shells")
	if G.t(s.get("item")):
		Boosts.set_(s.get("item"), (Boosts.have(s.get("item")) + s.get("n")))
		if (G.t(Boosts.prize(s.get("item"))) and (not G.t(Save.data.get("armed")))):
			Save.data.armed = s.get("item")
	Save.write()
	Sfx.play("award")
	party = {"name": s.get("name"), "say": s.get("say"), "t": G.now(), "on": App.screen}
	UI.build(App)

static func knock(id = null, _p1 = null):
	var _t3 = func(q, _p2):
		return G.eq(q.get("id"), id)
	var s = G.find(LIST, _t3)
	var now = G.now()
	if ((not G.t(s)) or has(id)):
		return false
	taps = ((taps + 1.0) if (G.eq(spot, id) and ((now - tapT) < 900.0)) else 1.0)
	spot = id
	tapT = now
	if (taps >= TAPS):
		taps = 0.0
		win(s)
	else:
		if (taps > 1.0):
			Sfx.play("ding", (0.8 + (0.1 * taps)))
	return true

static func title(x = null, y = null):
	if ((((x > 160.0) and (x < 440.0)) and (y > 40.0)) and (y < 258.0)):
		knock("logo")
	else:
		if ((((x > 352.0) and (x < 424.0)) and (y > 380.0)) and (y < 486.0)):
			if (not G.t(menu("cola"))):
				knock("drink")
		else:
			if ((((x > 180.0) and (x < 322.0)) and (y > 374.0)) and (y < 490.0)):
				spot = ""
				menu("dog")

static func menu(what = null):
	var now = G.now()
	if ((now - biteT) > 2000.0):
		bite = 0.0
	biteT = now
	bite = ((bite + 1.0) if G.eq(what, G.i(ORDER, bite)) else ((2.0 if (bite == 2.0) else 1.0) if (what == "dog") else 0.0))
	if (bite > 1.0):
		Sfx.play("ding", (0.8 + (0.1 * bite)))
	if (bite < G.n(ORDER)):
		return false
	bite = 0.0
	Save.data.secrets = (Save.data.get("secrets") if G.t(Save.data.get("secrets")) else {})
	var all = Save.data.get("secrets")
	all.cheats = 1.0
	Save.write()
	Sfx.play("award")
	said = ""
	page = 0.0
	App.go("cheats")
	return true

static func map(x = null, y = null):
	var mx = (UI.mapX + (x / float(UI.mapZ)))
	var my = (UI.mapY + (y / float(UI.mapZ)))
	return ((knock("wheel") if (((abs((mx - 264.0)) < 90.0) and (my > 70.0)) and (my < 270.0)) else (((abs((mx - 264.0)) < 90.0) and (my > 70.0)) and (my < 270.0))) if ((((abs((mx - 264.0)) < 90.0) and (my > 70.0)) and (my < 270.0)) and G.t(knock("wheel"))) else (dig("GOLDRUSH") if ((abs((mx - 840.0)) < 85.0) and (abs((my - 345.0)) < 85.0)) else ((abs((mx - 840.0)) < 85.0) and (abs((my - 345.0)) < 85.0))))

static func move(dx = null, dy = null, _p1 = null, _p2 = null, _p3 = null):
	var m = ("up" if (dy < 0.0) else ("down" if (dy > 0.0) else ("left" if (dx < 0.0) else "right")))
	var _t5 = func(q, _p4):
		return (q.get("id") == "steps")
	var s = G.find(LIST, _t5)
	step = ((step + 1.0) if G.eq(m, G.i(MOVES, step)) else ((2.0 if (step == 2.0) else 1.0) if (m == "up") else 0.0))
	if (step < G.n(MOVES)):
		return
	step = 0.0
	if (G.t(s) and (not has("steps"))):
		win(s)

static func noted(id = null):
	return (not (not G.t(G.i((Save.data.get("notes") if G.t(Save.data.get("notes")) else {}), id))))

static func hidden(id = null):
	return (((not G.t(Save.locked)) and (not has(id))) and (not G.t(noted(id))))

static func news():
	var _t2 = func(s, _p1):
		return ((not has(s.get("id"))) if (G.t(s.get("code")) and G.t(noted(s.get("id")))) else (noted(s.get("id")) if G.t(s.get("code")) else s.get("code")))
	return G.some(LIST, _t2)

static func clue(id = null):
	if (not G.t(hidden(id))):
		return false
	var _t2 = func(q, _p1):
		return G.eq(q.get("id"), id)
	var s = G.find(LIST, _t2)
	Save.data.notes = (Save.data.get("notes") if G.t(Save.data.get("notes")) else {})
	var all = Save.data.get("notes")
	G.si(all, id, 1.0)
	Save.write()
	Sfx.play("critic")
	paper = {"from": s.get("from"), "code": s.get("id"), "t": G.now()}
	return true

static func dig(id = null):
	if (not G.t(hidden(id))):
		return false
	var now = G.now()
	taps = ((taps + 1.0) if (G.eq(spot, id) and ((now - tapT) < 1200.0)) else 1.0)
	spot = id
	tapT = now
	if (taps >= DIG):
		taps = 0.0
		clue(id)
	else:
		Sfx.play("ding", (0.8 + (0.1 * taps)))
	return true

static func begin(game = null):
	thing = null
	bottleT = ((game.get("time") * (0.45 + (randf() * 0.35))) if ((game.get("level") >= 2.0) and G.t(hidden("BEACHPARTY"))) else 0.0)
	starT = ((14.0 + (randf() * 8.0)) if G.t(hidden("NIGHTOWL")) else 0.0)

static func update(dt = null, game = null, _p1 = null):
	if G.t(Save.locked):
		return
	var ex = CONFIG.VIEW.get("x")
	var q = thing
	if G.t(q):
		q.t += dt
		q.x += ((210.0 if (q.get("kind") == "star") else 62.0) * dt)
		if (q.get("kind") == "star"):
			q.y += (14.0 * dt)
		if (q.get("x") > ((CONFIG.W + 60.0) + ex)):
			thing = null
		return
	if ((bottleT > 0.0) and (game.get("time") <= bottleT)):
		bottleT = 0.0
		if G.t(hidden("BEACHPARTY")):
			thing = {"kind": "bottle", "x": (-50.0 - ex), "y": 176.0, "t": 0.0}
	else:
		if (((starT > 0.0) and G.t(game.get("rush"))) and (game.get("time") <= starT)):
			starT = 0.0
			if G.t(hidden("NIGHTOWL")):
				thing = {"kind": "star", "x": (-50.0 - ex), "y": 84.0, "t": 0.0}
				Sfx.play("star")

static func tapThing(game = null, x = null, y = null):
	if G.t(Save.locked):
		return false
	var q = thing
	if (G.t(q) and (sqrt((x - q.get("x")) * (x - q.get("x")) + (y - q.get("y")) * (y - q.get("y"))) < 48.0)):
		var bottle = (q.get("kind") == "bottle")
		FX.puff(q.get("x"), q.get("y"), ("#ffffff" if G.t(bottle) else "#ffe14d"), 10.0, 8.0, 50.0)
		thing = null
		clue(("BEACHPARTY" if G.t(bottle) else "NIGHTOWL"))
		return true
	var _t2 = func(s, _p1):
		return (s.get("def").get("kind") == "trash")
	var T = G.find(game.get("stations"), _t2).get("def")
	if (((((x > T.get("x")) and (x < (T.get("x") + T.get("w")))) and (y > T.get("y"))) and (y < (T.get("y") + T.get("h")))) and G.t(hidden("RECYCLE"))):
		game.trashFly((T.get("x") + (T.get("w") / 2.0)), (T.get("y") + 40.0))
		dig("RECYCLE")
		return true
	return false

static func drawThing(ctx = null, kind = null):
	var q = thing
	if (((not G.t(q)) or (not G.eq(q.get("kind"), kind))) or G.t(Save.locked)):
		return
	var _t1 = func():
		return paintThing(ctx, kind, q)
	CONFIG.at(ctx, q.get("x"), q.get("y"), _t1)

static func paintThing(ctx = null, kind = null, q = null):
	ctx.save()
	ctx.lineJoin = "round"
	ctx.lineCap = "round"
	if (kind == "star"):
		ctx.translate(q.get("x"), q.get("y"))
		for i in range(1, G.up(9.0)):
			ctx.globalAlpha = (0.5 - (i * 0.055))
			ctx.beginPath()
			ctx.arc(((-i) * 14.0), ((-i) * 2.4), (11.0 - i), 0.0, 7.0)
			ctx.fillStyle = ("#ffe14d" if G.t(fmod(i, 2.0)) else "#ffffff")
			ctx.fill()
		ctx.globalAlpha = 1.0
		ctx.rotate((q.get("t") * 5.0))
		GUI.icon(ctx, "star", 0.0, 0.0, 21.0)
	else:
		ctx.translate(q.get("x"), (q.get("y") + (sin((q.get("t") * 2.6)) * 4.0)))
		ctx.save()
		ctx.rotate((-0.95 + (sin((q.get("t") * 1.9)) * 0.14)))
		ctx.beginPath()
		ctx.moveTo(-9.0, 20.0)
		ctx.lineTo(-9.0, -6.0)
		ctx.quadraticCurveTo(-9.0, -13.0, -4.5, -16.0)
		ctx.lineTo(-4.5, -26.0)
		ctx.lineTo(4.5, -26.0)
		ctx.lineTo(4.5, -16.0)
		ctx.quadraticCurveTo(9.0, -13.0, 9.0, -6.0)
		ctx.lineTo(9.0, 20.0)
		ctx.quadraticCurveTo(0.0, 25.0, -9.0, 20.0)
		ctx.closePath()
		ctx.fillStyle = "#8fe8b0"
		ctx.fill()
		ctx.lineWidth = 3.0
		ctx.strokeStyle = GUI.INK
		ctx.stroke()
		Art.rr(ctx, -4.5, -9.0, 9.0, 26.0, 3.0)
		ctx.fillStyle = "#fff3d0"
		ctx.fill()
		ctx.lineWidth = 1.5
		ctx.strokeStyle = "#c98a4a"
		ctx.stroke()
		ctx.fillStyle = "#e8402a"
		ctx.fillRect(-4.5, 1.0, 9.0, 4.0)
		Art.rr(ctx, -4.0, -33.0, 8.0, 9.0, 2.0)
		ctx.fillStyle = "#c98a4a"
		ctx.fill()
		ctx.lineWidth = 2.5
		ctx.strokeStyle = GUI.INK
		ctx.stroke()
		ctx.beginPath()
		ctx.moveTo(-5.5, 12.0)
		ctx.lineTo(-5.5, -4.0)
		ctx.lineWidth = 2.5
		ctx.strokeStyle = "rgba(255,255,255,.8)"
		ctx.stroke()
		ctx.restore()
		for _t1 in [[25.0, 0.9], [36.0, 0.5]]:
			var r = G.at(_t1, 0)
			var a = G.at(_t1, 1)
			ctx.beginPath()
			ctx.ellipse(0.0, 14.0, r, 5.0, 0.0, 0.1, (PI - 0.1))
			ctx.lineWidth = 3.0
			ctx.strokeStyle = ("rgba(255,255,255," + G.s(a) + ")")
			ctx.stroke()
	ctx.restore()

static func drawPaper(ctx = null):
	var p = paper
	if (not G.t(p)):
		return
	var age = ((G.now() - p.get("t")) / 1000.0)
	if (((age > 5.0) or (age < 0.0)) or G.includes(["code", "book"], App.screen)):
		paper = null
		return
	if G.t(party):
		return
	var play = (App.screen == "playing")
	var k = min(1.0, (age / 0.25))
	var x = (672.0 if G.t(play) else 480.0)
	var y = (CONFIG.lift(31.0) if G.t(play) else 60.0)
	var s = (((0.92 if G.t(play) else 1.25) * (0.6 + (0.4 * k))) * (1.0 + (0.12 * sin((k * PI)))))
	ctx.save()
	ctx.globalAlpha = max(0.0, min(1.0, (age / 0.1), ((5.0 - age) / 0.4)))
	ctx.translate(x, y)
	ctx.rotate((0.0 if G.t(play) else -0.015))
	ctx.scale(s, s)
	var _t1 = func():
		Art.rr(ctx, -222.0, -29.0, 444.0, 58.0, 9.0)
		ctx.fillStyle = "#c98a4a"
		ctx.fill()
	GUI.shade(ctx, 9.0, 4.0, _t1)
	Art.rr(ctx, -222.0, -29.0, 444.0, 58.0, 9.0)
	ctx.fillStyle = "#fff6d8"
	ctx.fill()
	ctx.lineWidth = 3.5
	ctx.strokeStyle = GUI.INK
	ctx.stroke()
	GUI.icon(ctx, "lock", -194.0, 0.0, 17.0)
	GUI.fit(ctx, p.get("from"), -166.0, -13.0, 15.0, 190.0, "#8a2ac8", "left", 0.0, 900.0)
	GUI.fit(ctx, "Use it in SETTINGS > SECRET CODE", -166.0, 11.0, 13.0, 190.0, "#5a2e12", "left", 0.0, 600.0)
	Art.rr(ctx, 32.0, -21.0, 180.0, 42.0, 8.0)
	ctx.fillStyle = "#ffe07a"
	ctx.fill()
	ctx.lineWidth = 2.0
	ctx.strokeStyle = "#c98a4a"
	ctx.stroke()
	GUI.fit(ctx, p.get("code"), 122.0, 1.0, 25.0, 166.0, "#d8560e", "center")
	ctx.restore()

static func use(id = null, _p1 = null):
	text = id
	enter()
	UI.build(App)

static func bookSpot(i = null):
	return [(42.0 + (fmod(i, 2.0) * 443.0)), (74.0 + (floor((i / 2.0)) * 72.0))]

static func codes():
	var _t2 = func(s, _p1):
		return s.get("code")
	return G.filter(LIST, _t2)

static func buildBook(ui = null, app = null):
	if G.t(bookPage):
		Eggs.build(ui, App)
	else:
		var _t3 = func(s, i):
			var _t1 = bookSpot(i)
			var x = G.at(_t1, 0)
			var y = G.at(_t1, 1)
			if (G.t(noted(s.get("id"))) and (not has(s.get("id")))):
				var _t2 = func():
					return use(s.get("id"))
				G.c(ui.get("btn"), [(x + 344.0), (y + 15.0), 80.0, 38.0, "USE", _t2, "#39ff88", {"size": 20.0, "pulse": true}])
		G.forEach(codes(), _t3)
	var _t4 = func():
		return App.go("code")
	G.c(ui.get("btn"), [250.0, 478.0, 220.0, 52.0, "BACK", _t4, "#ffffff", {"size": 23.0, "icon": "back"}])
	var _t5 = func():
		bookPage = (1.0 - bookPage)
		G.c(ui.get("build"), [App])
	G.c(ui.get("btn"), [490.0, 478.0, 220.0, 52.0, ("CODES" if G.t(bookPage) else "SURPRISES"), _t5, "#ff8a1a", {"size": 21.0, "icon": ("lock" if G.t(bookPage) else "star")}])

static func drawBook(ctx = null, t = null, TX = null):
	if G.t(bookPage):
		Eggs.draw(ctx, TX)
		return
	GUI.box(ctx, 24.0, 40.0, 912.0, 428.0, "CODE BOOK", "#a050e8")
	var _t2 = func(s, i):
		var _t1 = bookSpot(i)
		var x = G.at(_t1, 0)
		var y = G.at(_t1, 1)
		var used = has(s.get("id"))
		var got = (used if G.t(used) else noted(s.get("id")))
		var ready = ((not G.t(used)) if G.t(got) else got)
		GUI.card(ctx, x, y, 433.0, 68.0, ready)
		GUI.icon(ctx, ("star" if G.t(got) else "lock"), (x + 30.0), (y + 34.0), 15.0)
		GUI.fit(ctx, (s.get("id") if G.t(got) else "? ? ? ? ?"), (x + 58.0), (y + 20.0), 20.0, 270.0, ("#d8560e" if G.t(got) else "#a08a68"), "left")
		GUI.fit(ctx, ((G.s(s.get("from")) + ": " + G.s(s.get("say"))) if G.t(got) else s.get("hint")), (x + 58.0), (y + 47.0), 14.5, (278.0 if G.t(ready) else (300.0 if G.t(got) else 364.0)), TX, "left", 0.0, 600.0)
		if G.t(used):
			GUI.icon(ctx, "check", (x + 384.0), (y + 26.0), 12.0)
			Sprites.Art_text(ctx, "USED", (x + 384.0), (y + 50.0), 13.0, "#2a8a1a", "center", 0.0, 900.0)
	G.forEach(codes(), _t2)
	var _t4 = func(s_2, _p3):
		return (has(s_2.get("id")) if has(s_2.get("id")) else noted(s_2.get("id")))
	var n = G.n(G.filter(codes(), _t4))
	GUI.fit(ctx, ((G.s(n) + " of 10 codes found. Just play, and keep your eyes open!") if (n < 10.0) else "All found! Last secret, on the start screen: tap food, food, cola, food, cola, cola."), 480.0, 446.0, 17.0, 760.0, TX, "center", 0.0, 600.0)

static func cheatName(c = null):
	return (("MAGIC " + G.s(CONFIG.keeper())) if (c.get("key") == "warm") else c.get("name"))

static func on(key_2 = null):
	return (not (not G.t(G.i((Save.data.get("cheats") if G.t(Save.data.get("cheats")) else {}), key_2))))

static func spent(key_2 = null):
	if (key_2 == "shops"):
		var _t2 = func(id, _p1):
			return Save.owns(id)
		return G.every(G.o_keys(CONFIG.SHOPS), _t2)
	if (key_2 == "upgrades"):
		var _t5 = func(_t3, _p4):
			var k = G.at(_t3, 0)
			var u = G.at(_t3, 1)
			return ((Save.upg(k) >= G.n(u.get("costs"))) if (Save.upg(k) >= G.n(u.get("costs"))) else ((not G.t(Save.upg(k))) if G.t(u.get("not")) else u.get("not")))
		return G.every(CONFIG.shopUpgrades(), _t5)
	if (key_2 == "stars"):
		return (Reviews.rep() >= 5.0)
	if (key_2 == "friends"):
		var _t7 = func(i, _p6):
			return (Regulars.hearts(i) >= 3.0)
		return G.every(Regulars.here(), _t7)
	if (key_2 == "boosts"):
		var _t9 = func(b, _p8):
			return (Boosts.have(b.get("key")) >= Boosts.MAX)
		return G.every(G.concat(Boosts.ITEMS, Boosts.PRIZES), _t9)
	return false

static func cheat(c = null):
	var d = Save.data
	if (not G.t(c.get("once"))):
		d.cheats = (d.get("cheats") if G.t(d.get("cheats")) else {})
		var all = d.get("cheats")
		G.si(all, c.get("key"), (not G.t(G.i(all, c.get("key")))))
		said = (G.s(cheatName(c)) + " is " + G.s(("ON" if G.t(G.i(all, c.get("key"))) else "OFF")))
	else:
		if (c.get("key") == "shells"):
			d.coins += 10000.0
		if (c.get("key") == "shops"):
			for id in G.o_keys(CONFIG.SHOPS):
				if (not Save.owns(id)):
					d.get("owned").append(id)
		if (c.get("key") == "upgrades"):
			for _t1 in CONFIG.shopUpgrades():
				var k = G.at(_t1, 0)
				var u = G.at(_t1, 1)
				if ((not G.t(u.get("not"))) or G.t(Save.upg(k))):
					Save.setUpg(k, G.n(u.get("costs")))
		if (c.get("key") == "stars"):
			d.rep = (d.get("rep") if G.t(d.get("rep")) else {})
			var rep = d.get("rep")
			G.si(rep, d.get("shop"), 5.0)
		if (c.get("key") == "boosts"):
			for b in G.concat(Boosts.ITEMS, Boosts.PRIZES):
				Boosts.set_(b.get("key"), max(Boosts.MAX, Boosts.have(b.get("key"))))
		if (c.get("key") == "friends"):
			var f = Regulars.book()
			for i in Regulars.here():
				G.si(f, i, max(Regulars.visits(i), 15.0))
		if (c.get("key") == "levels"):
			d.unlocked += 5.0
		said = (("Level " + G.s(d.get("unlocked")) + " is open!") if (c.get("key") == "levels") else ("10,000 shells for you!" if (c.get("key") == "shells") else (G.s(c.get("name")) + ": done!")))
		Sfx.play("cash")
	Save.write()
	UI.build(App)

static func spotOf(i = null):
	return ([(42.0 + (fmod(i, 3.0) * 296.0)), (76.0 + (floor((i / 3.0)) * 89.0))] if G.t(page) else [((190.0 + ((i - 12.0) * 296.0)) if (i > 11.0) else (42.0 + (fmod(i, 3.0) * 296.0))), (73.0 + (floor((i / 3.0)) * 71.0))])

static func shown():
	return (G.slice(CHEATS, 14.0) if G.t(page) else G.slice(CHEATS, 0.0, 14.0))

static func anyOn():
	var _t2 = func(c, _p1):
		return (on(c.get("key")) if (not G.t(c.get("once"))) else (not G.t(c.get("once"))))
	return G.some(CHEATS, _t2)

static func allOff():
	Save.data.cheats = {}
	said = "All cheats are OFF"
	Save.write()
	UI.build(App)

static func buildCheats(ui = null, app = null):
	var _t3 = func(c, i):
		var _t1 = spotOf(i)
		var x = G.at(_t1, 0)
		var y = G.at(_t1, 1)
		var on_2 = (on(c.get("key")) if (not G.t(c.get("once"))) else (not G.t(c.get("once"))))
		var spent_2 = (spent(c.get("key")) if G.t(c.get("once")) else c.get("once"))
		var _t2 = func():
			return cheat(c)
		G.c(ui.get("btn"), [(x + 194.0), (y + (38.0 if G.t(page) else 28.0)), 82.0, (36.0 if G.t(page) else 33.0), (("DONE" if G.t(spent_2) else "GET") if G.t(c.get("once")) else ("ON" if G.t(on_2) else "OFF")), _t2, ("#ffe14d" if G.t(c.get("once")) else ("#39ff88" if G.t(on_2) else "#ffffff")), {"size": 19.0, "disabled": spent_2}])
	G.forEach(shown(), _t3)
	var _t4 = func():
		return allOff()
	G.c(ui.get("btn"), [138.0, 478.0, 220.0, 52.0, "ALL OFF", _t4, "#ff2e88", {"size": 23.0, "disabled": (not G.t(anyOn()))}])
	var _t5 = func():
		page = 0.0
		App.go("title")
	G.c(ui.get("btn"), [370.0, 478.0, 220.0, 52.0, "BACK", _t5, "#ffffff", {"size": 23.0, "icon": "back"}])
	var _t6 = func():
		page = (1.0 - page)
		said = ""
		G.c(ui.get("build"), [App])
	G.c(ui.get("btn"), [602.0, 478.0, 220.0, 52.0, ("FIRST PAGE" if G.t(page) else "MORE CHEATS"), _t6, "#a86af0", {"size": 21.0}])

static func drawCheats(ctx = null, t = null, TX = null):
	GUI.box(ctx, 24.0, 40.0, 912.0, 428.0, "CHEAT MENU", "#7a2ac0")
	var _t2 = func(c, i):
		var _t1 = spotOf(i)
		var x = G.at(_t1, 0)
		var y = G.at(_t1, 1)
		GUI.card(ctx, x, y, 286.0, (82.0 if G.t(page) else 66.0), (on(c.get("key")) if (not G.t(c.get("once"))) else (not G.t(c.get("once")))))
		UI.badge(ctx, (x + 36.0), (y + (41.0 if G.t(page) else 33.0)), c.get("icon"))
		GUI.fit(ctx, cheatName(c), (x + 72.0), (y + (20.0 if G.t(page) else 15.0)), 18.0, 204.0, "#8a2ac8", "left")
		GUI.wrap_(ctx, c.get("desc"), (x + 72.0), (y + (54.0 if G.t(page) else 43.0)), 14.0, 118.0, 16.0, TX)
	G.forEach(shown(), _t2)
	GUI.fit(ctx, (said if G.t(said) else ("Page " + G.s((page + 1.0)) + " of 2. Cheats stay on until you switch them off.")), 480.0, 446.0, 17.0, 700.0, ("#2a8a1a" if G.t(said) else TX), "center", 0.0, 600.0)

static func open(app = null, _p1 = null):
	bookPage = 0.0
	text = ""
	note = ""
	good = false
	App.go("code")

static func key(k = null):
	if (App.screen != "code"):
		return false
	var up = G.toUpperCase(k)
	if (k == "Backspace"):
		text = G.slice(text, 0.0, max(0.0, (G.n(text) - 1.0)))
	else:
		if (k == "Enter"):
			enter()
		else:
			if ((G.n(up) == 1.0) and G.includes("ABCDEFGHIJKLMNOPQRSTUVWXYZ", up)):
				if (G.n(text) < MAX):
					text += up
				note = ""
			else:
				return false
	UI.build(App)
	return true

static func enter():
	if (not G.t(text)):
		return
	var _t2 = func(q, _p1):
		return (G.eq(q.get("id"), text) if G.t(q.get("code")) else q.get("code"))
	var s = G.find(LIST, _t2)
	good = false
	if (not G.t(s)):
		note = "That is not a secret code."
		Sfx.play("nope")
	else:
		if has(s.get("id")):
			note = "You already used this code."
			Sfx.play("nope")
		else:
			good = true
			note = (G.s(s.get("name")) + ": " + G.s(s.get("say")))
			win(s)
	text = ""

static func build(ui = null, app = null):
	var _t3 = func(row, r):
		var _t2 = func(c, i):
			var _t1 = func():
				key(c)
			return G.c(ui.get("btn"), [((((480.0 - (G.n(row) * 29.0)) + (i * 58.0)) + 3.0) - (29.0 if (r == 2.0) else 0.0)), (152.0 + (r * 54.0)), 52.0, 48.0, c, _t1, "#ffffff", {"size": 24.0}])
		G.forEach(G.split(row, ""), _t2)
	G.forEach(KEYS, _t3)
	var _t4 = func():
		key("Backspace")
	G.c(ui.get("btn"), [657.0, 260.0, 106.0, 48.0, "DELETE", _t4, "#ff8a1a", {"size": 18.0, "disabled": (not G.t(text))}])
	var _t5 = func():
		return App.go("book")
	G.c(ui.get("btn"), [370.0, 478.0, 220.0, 52.0, "CODE BOOK", _t5, "#a86af0", {"size": 21.0, "icon": "star", "alert": news()}])
	var _t6 = func():
		return App.go("settings")
	G.c(ui.get("btn"), [140.0, 478.0, 220.0, 52.0, "BACK", _t6, "#ffffff", {"size": 23.0, "icon": "back"}])
	var _t7 = func():
		key("Enter")
	G.c(ui.get("btn"), [600.0, 478.0, 220.0, 52.0, "USE CODE", _t7, "#39ff88", {"size": 23.0, "icon": "check", "disabled": (not G.t(text))}])

static func draw(ctx = null, t = null, TX = null):
	GUI.box(ctx, 150.0, 40.0, 660.0, 428.0, "SECRET CODE", "#a050e8")
	Art.rr(ctx, 250.0, 84.0, 460.0, 54.0, 16.0)
	ctx.fillStyle = "#fffaf0"
	ctx.fill()
	ctx.lineWidth = 3.5
	ctx.strokeStyle = "#c98a4a"
	ctx.stroke()
	if G.t(text):
		var w = min(420.0, GUI.width(ctx, text, 32.0))
		GUI.fit(ctx, text, 480.0, 112.0, 32.0, 420.0, "#d8560e", "center")
		if (fmod(t, 1.0) < 0.55):
			ctx.fillStyle = "#d8560e"
			ctx.fillRect(((480.0 + (w / 2.0)) + 5.0), 96.0, 3.0, 30.0)
	else:
		Sprites.Art_text(ctx, "Type a code", 480.0, 112.0, 22.0, "#c0a880", "center", 0.0, 600.0)
	if G.t(note):
		GUI.fit(ctx, note, 480.0, 334.0, 21.0, 600.0, ("#2a8a1a" if G.t(good) else "#c0301c"), "center")
	var n = G.n(LIST)
	var _t2 = func(s, _p1):
		return (not has(s.get("id")))
	var left = G.filter(LIST, _t2)
	GUI.card(ctx, 180.0, 354.0, 600.0, 96.0, false)
	Sprites.Art_text(ctx, ("SECRETS FOUND  " + G.s(found()) + " / " + G.s(n)), 200.0, 379.0, 19.0, "#d8560e", "left", 0.0, 900.0)
	var _t3 = func(s_2, i):
		return GUI.icon(ctx, "star", (482.0 + (i * 20.0)), 378.0, 9.0, (not has(s_2.get("id"))))
	G.forEach(LIST, _t3)
	var hint = (G.i(left, fmod(floor((t / 5.0)), G.n(left))).get("hint") if G.t(G.n(left)) else "You found every secret. Amazing!")
	GUI.fit(ctx, hint, 480.0, 422.0, 17.0, 570.0, TX, "center", 0.0, 600.0)

static func drawParty(ctx = null):
	var p = party
	if (not G.t(p)):
		return
	var age = ((G.now() - p.get("t")) / 1000.0)
	if (((age > 3.6) or (age < 0.0)) or (not G.eq(p.get("on"), App.screen))):
		party = null
		return
	var k = min(1.0, (age / 0.25))
	var s = ((0.6 + (0.4 * k)) * (1.0 + (0.1 * sin((k * PI)))))
	ctx.save()
	ctx.globalAlpha = max(0.0, min(1.0, (age / 0.1), ((3.6 - age) / 0.4)))
	ctx.translate(480.0, 230.0)
	ctx.scale(s, s)
	ctx.translate(-480.0, -230.0)
	for i in range(0, G.up(16.0)):
		var a = ((i * 0.3927) + (age * 0.5))
		var r = ((150.0 + (70.0 * min(1.0, (age * 2.0)))) + (fmod(i, 2.0) * 34.0))
		GUI.icon(ctx, ("star" if G.t(fmod(i, 2.0)) else "coin"), (480.0 + ((cos(a) * r) * 1.6)), (230.0 + ((sin(a) * r) * 0.72)), 15.0)
	var _t1 = func():
		Art.rr(ctx, 250.0, 156.0, 460.0, 148.0, 26.0)
		ctx.fillStyle = "#7a2ac0"
		ctx.fill()
	GUI.shade(ctx, 14.0, 6.0, _t1)
	Art.rr(ctx, 250.0, 156.0, 460.0, 148.0, 26.0)
	ctx.fillStyle = SkinArt.lin(ctx, 0.0, 156.0, 0.0, 304.0, [[0.0, "#c07aff"], [1.0, "#7a2ac0"]])
	ctx.fill()
	ctx.lineWidth = 5.0
	ctx.strokeStyle = GUI.INK
	ctx.stroke()
	Sprites.Art_text(ctx, "SECRET FOUND!", 480.0, 186.0, 24.0, "#ffe14d", "center", 6.0, 900.0)
	GUI.fit(ctx, p.get("name"), 480.0, 226.0, 38.0, 420.0, "#ffffff", "center", 8.0)
	GUI.fit(ctx, p.get("say"), 480.0, 272.0, 24.0, 420.0, "#ffffff", "center", 5.0)
	ctx.restore()

