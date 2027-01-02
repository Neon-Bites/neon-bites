# Made by tools/convert.js from the game code. Change the game there, not here.
class_name Awards
extends RefCounted

static var TIERS
static var LIST

static func setup():
	pass
	TIERS = [{"key": "easy", "name": "EASY", "color": "#4cc832", "shells": 60.0}, {"key": "medium", "name": "MEDIUM", "color": "#ffb31a", "shells": 200.0, "prize": "double"}, {"key": "hard", "name": "HARD", "color": "#f0382e", "shells": 1000.0, "prize": "gold", "extra": "double"}]
	var _t1 = func():
		return stat("served")
	var _t2 = func():
		return stat("five")
	var _t3 = func():
		return stat("fevers")
	var _t4 = func():
		return stat("gulls")
	var _t5 = func():
		return upgrades()
	var _t6 = func():
		return level()
	var _t7 = func():
		return stat("served")
	var _t8 = func():
		return stat("five")
	var _t9 = func():
		return stat("challenges")
	var _t10 = func():
		return stat("critic")
	var _t11 = func():
		return G.n(Save.data.get("owned"))
	var _t12 = func():
		return stat("clean")
	var _t13 = func():
		return stat("served")
	var _t14 = func():
		return stat("earned")
	var _t15 = func():
		return stat("hard3")
	var _t18 = func():
		var _t17 = func(r, _p16):
			return (r >= G.i(Reviews.TIERS, 0.0).get("at"))
		return G.n(G.filter(G.o_values((Save.data.get("rep") if G.t(Save.data.get("rep")) else {})), _t17))
	var _t19 = func():
		return Regulars.best()
	var _t20 = func():
		return G.n(Save.data.get("owned"))
	LIST = [{"id": "serve1", "tier": 0.0, "name": "First orders", "text": "Serve 25 customers", "icon": "happy", "n": 25.0, "now": _t1, "prize": "time"}, {"id": "five1", "tier": 0.0, "name": "Yummy!", "text": "Get 10 five-star comments", "icon": "star", "n": 10.0, "now": _t2, "prize": "calm"}, {"id": "fever1", "tier": 0.0, "name": "Heating up", "text": "Start FEVER 3 times", "icon": "flame", "n": 3.0, "now": _t3, "prize": "cash"}, {"id": "gull1", "tier": 0.0, "name": "Shoo!", "text": "Chase away 3 seagulls", "icon": "bolt", "n": 3.0, "now": _t4, "prize": "time"}, {"id": "upg1", "tier": 0.0, "name": "New gear", "text": "Buy 3 upgrades", "icon": "upgrade", "n": 3.0, "now": _t5, "prize": "cash"}, {"id": "level1", "tier": 0.0, "name": "Moving up", "text": "Reach level 4", "icon": "levels", "n": 4.0, "now": _t6, "prize": "calm"}, {"id": "serve2", "tier": 1.0, "name": "Busy kitchen", "text": "Serve 250 customers", "icon": "happy", "n": 250.0, "now": _t7}, {"id": "five2", "tier": 1.0, "name": "Crowd favourite", "text": "Get 100 five-star comments", "icon": "star", "n": 100.0, "now": _t8}, {"id": "chal2", "tier": 1.0, "name": "Challenger", "text": "Finish 10 shift challenges", "icon": "check", "n": 10.0, "now": _t9}, {"id": "critic2", "tier": 1.0, "name": "Top marks", "text": "Impress the critic or the boss 3 times", "icon": "help", "n": 3.0, "now": _t10}, {"id": "own2", "tier": 1.0, "name": "Small empire", "text": "Own 4 restaurants", "icon": "home", "n": 4.0, "now": _t11}, {"id": "clean2", "tier": 1.0, "name": "Spotless", "text": "3 shifts: nothing ruined, no walk-outs", "icon": "pan", "n": 3.0, "now": _t12}, {"id": "serve3", "tier": 2.0, "name": "Living legend", "text": "Serve 1500 customers", "icon": "happy", "n": 1500.0, "now": _t13}, {"id": "earn3", "tier": 2.0, "name": "Shell tycoon", "text": "Earn 50000 shells from orders", "icon": "coin", "n": 50000.0, "now": _t14}, {"id": "hard3", "tier": 2.0, "name": "Master chef", "text": "3 stars on HARD, 10 times", "icon": "star", "n": 10.0, "now": _t15}, {"id": "fame3", "tier": 2.0, "name": "Talk of the town", "text": "Make 5 restaurants FAMOUS", "icon": "heart", "n": 5.0, "now": _t18}, {"id": "friend3", "tier": 2.0, "name": "Best friends", "text": "Be best friends with 6 regulars", "icon": "heart", "n": 6.0, "now": _t19}, {"id": "own3", "tier": 2.0, "name": "Owner of the beach", "text": "Own 12 restaurants", "icon": "home", "n": 12.0, "now": _t20}]

static func stat(k = null):
	return (G.i((Save.data.get("stat") if G.t(Save.data.get("stat")) else {}), k) if G.t(G.i((Save.data.get("stat") if G.t(Save.data.get("stat")) else {}), k)) else 0.0)

static func add(k = null, n = null, _p1 = null):
	if n == null: n = 1.0
	Save.data.stat = (Save.data.get("stat") if G.t(Save.data.get("stat")) else {})
	var s = Save.data.get("stat")
	var q = (G.s(k) + "@" + G.s(Save.data.get("difficulty")))
	G.si(s, k, ((G.i(s, k) if G.t(G.i(s, k)) else 0.0) + n))
	G.si(s, q, ((G.i(s, q) if G.t(G.i(s, q)) else 0.0) + n))

static func upgrades():
	var n = 0.0
	for shop in G.o_values((Save.data.get("shopUpg") if G.t(Save.data.get("shopUpg")) else {})):
		for lv in G.o_values(shop):
			n += lv
	return n

static func level():
	var n = Save.data.get("unlocked")
	for p in G.o_values((Save.data.get("prog") if G.t(Save.data.get("prog")) else {})):
		n = max(n, p.get("unlocked"))
	return n

static func state(a = null):
	return (G.i((Save.data.get("awards") if G.t(Save.data.get("awards")) else {}), a.get("id")) if G.t(G.i((Save.data.get("awards") if G.t(Save.data.get("awards")) else {}), a.get("id"))) else 0.0)

static func mark(a = null, v = null):
	Save.data.awards = (Save.data.get("awards") if G.t(Save.data.get("awards")) else {})
	var s = Save.data.get("awards")
	G.si(s, a.get("id"), v)

static func check(game = null):
	if G.t(Save.locked):
		return
	for a in LIST:
		if ((not G.t(state(a))) and (G.c(a.get("now"), []) >= a.get("n"))):
			mark(a, 1.0)
			if (G.t(game) and (not G.t(game.get("over")))):
				Sfx.play("award")
				FX.float_(("ACHIEVEMENT: " + G.s(a.get("name")) + "!"), (CONFIG.W / 2.0), 440.0, "#ffe14d", 28.0, 2.6)

static func ready(_p1 = null):
	var _t3 = func(a, _p2):
		return (state(a) == 1.0)
	return G.some(LIST, _t3)

static func readyIn(tier = null):
	var _t2 = func(a, _p1):
		return (G.eq(a.get("tier"), tier) and (state(a) == 1.0))
	return G.some(LIST, _t2)

static func gifts(a = null):
	var T = G.i(TIERS, a.get("tier"))
	var _t2 = func(k, _p1):
		return k
	return G.filter([(a.get("prize") if G.t(a.get("prize")) else T.get("prize")), T.get("extra")], _t2)

static func claim(a = null, _p1 = null):
	if (state(a) != 1.0):
		return false
	mark(a, 2.0)
	Save.data.coins += G.i(TIERS, a.get("tier")).get("shells")
	for k in gifts(a):
		Boosts.set_(k, (Boosts.have(k) + 1.0))
		if (G.t(Boosts.prize(k)) and (not G.t(Save.data.get("armed")))):
			Save.data.armed = k
	Save.write()
	return true

static func finish(g = null):
	if ((((g.get("earned") >= g.get("target")) and (g.get("served") >= 10.0)) and (not G.t(g.get("burnt")))) and (not G.t(g.get("lost")))):
		add("clean")
	if ((Save.data.get("difficulty") == "hard") and (CONFIG.starsFor(g.get("earned"), g.get("target")) == 3.0)):
		add("hard3")
	check(g)

