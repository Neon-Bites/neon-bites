# Made by tools/convert.js from the game code. Change the game there, not here.
class_name Tutorial
extends RefCounted

static var GIFT
static var TRIAL
static var MOVES
static var real
static var phase
static var i
static var t
static var nudge
static var g
static var c
static var steps
static var count
static var queue
static var next_
static var idle
static var tip
static var say_
static var result
static var gift

static func setup():
	pass
	GIFT = 80.0
	TRIAL = {"time": 90.0, "target": 30.0, "patience": 45.0, "together": 2.0, "orders": [[1.0, [{"id": "hotdog", "tops": ["mustard"]}]], [2.0, [{"id": "soda", "flavor": "orange"}, {"id": "hotdog", "tops": ["ketchup"]}]], [5.0, [{"id": "hotdog", "tops": ["ketchup", "mustard"]}]], [10.0, [{"id": "hotdog", "tops": ["ketchup"]}, {"id": "soda", "flavor": "cola"}]]]}
	MOVES = [["talk", 2.2], ["wave", 7.0], ["point", 3.2], ["tap", 6.5], ["drag", 3.4], ["wait", 3.0], ["cheer", 8.0], ["worry", 5.0]]
	real = null
	phase = "lesson"
	i = 0.0
	t = 0.0
	nudge = 0.0

static func isNew():
	var d = Save.data
	return (((((not G.t(d.get("tut"))) and (d.get("unlocked") == 1.0)) and (G.n(d.get("owned")) == 1.0)) and (not G.t(d.get("coins")))) and (not G.t(G.n(G.o_keys(d.get("stars"))))))

static func start(onlyTrial = null):
	var own = Save.data
	var practice = {"coins": 0.0, "unlocked": 1.0, "stars": {}, "upg": {}, "shopUpg": {}, "difficulty": "normal", "shop": "hotdog", "owned": ["hotdog"], "prog": {}, "pals": {}}
	var _t1 = func(d = null):
		Save.data = d
		Sprites.CONFIG_useShop(d.get("shop"))
	var use = _t1
	use.call(practice)
	use.call(own)
	var _t2 = func():
		real = own
		Save.locked = true
		Save.data = practice
		if G.t(onlyTrial):
			beginTrial()
		else:
			begin()
	App.soon(_t2)

static func customer(g_2 = null, who = null, slot = null, order = null, patience = null):
	var c_2 = Customer.new(slot, G.i(g_2.get("slotX"), slot), order, patience)
	c_2.get("look").who = who
	c_2.who = c_2.get("look").get("who")
	c_2.reg = G.i(Regulars.LIST, who)
	c_2.hearts = 0.0
	c_2.patience = patience
	c_2.maxPatience = c_2.get("patience")
	g_2.get("customers").append(c_2)
	return c_2

static func begin(_p1 = null):
	App.game = Game.new(1.0)
	g = App.game
	var g_2 = g
	g_2.introT = 0.0
	c = customer(g_2, 0.0, 0.0, [{"id": "hotdog", "tops": ["ketchup"]}, {"id": "soda", "flavor": "cola"}], 30.0)
	phase = "lesson"
	i = 0.0
	t = 0.0
	steps = script_(g_2, c)
	App.go("tutorial")

static func parts(g_2 = null):
	var _t2 = func(s, _p1):
		return (s.get("def").get("id") == "drinks")
	var drinks = G.find(g_2.get("stations"), _t2)
	var _t4 = func(s_2, _p3):
		return s_2.get("bins")
	var _t6 = func(s_3, _p5):
		return (s_3.get("def").get("kind") == "trash")
	return {"grill": G.i(g_2.get("stations"), 0.0).get("slots"), "pour": drinks.get("slots"), "rack": G.i(g_2.get("racks"), 0.0), "bins": G.find(g_2.get("stations"), _t4).get("bins"), "trash": G.find(g_2.get("stations"), _t6).get("def"), "w": g_2.get("warmer")}

static func onSlot(s = null):
	return [((s.get("x") - s.get("r")) - 4.0), ((s.get("y") - s.get("r")) - 2.0), ((s.get("r") * 2.0) + 8.0), ((s.get("r") * 2.0) + 4.0)]

static func onRoll(s = null):
	return [((s.get("x") - s.get("r")) - 8.0), ((s.get("y") - s.get("r")) - 26.0), ((s.get("r") * 2.0) + 16.0), ((s.get("r") * 2.0) + 28.0)]

static func onPlate(p = null):
	return [(p.get("x") - 60.0), (p.get("y") - 46.0), 120.0, 92.0]

static func onBin(b = null):
	return [b.get("x"), (b.get("y") - 6.0), b.get("w"), b.get("h")]

static func onWho(c_2 = null):
	return [(c_2.get("x") - 62.0), 60.0, 124.0, 188.0]

static func onTrash(d = null):
	return [d.get("x"), d.get("y"), d.get("w"), d.get("h")]

static func onCup(r = null, i_2 = null):
	return [(G.i(r.get("spots"), i_2).get("x") - 27.0), (r.get("y") + 22.0), 54.0, 82.0]

static func script_(g_2 = null, c_2 = null):
	var P = parts(g_2)
	var slot = G.i(P.get("grill"), 1.0)
	var _t2 = func(s, _p1):
		return ((not G.t(s.get("flavor"))) or (s.get("flavor") == "cola"))
	var _t4 = func(s_2, _p3):
		return ((not G.t(s_2.get("flavor"))) or (s_2.get("flavor") == "cola"))
	var cup = (G.find(P.get("pour"), _t2) if G.t(G.find(P.get("pour"), _t4)) else G.i(P.get("pour"), 0.0))
	var rack = P.get("rack")
	var plate = G.i(g_2.get("plates"), 0.0)
	var w = P.get("w")
	var _t6 = func(b, _p5):
		return (b.get("id") == "ketchup")
	var bin = G.find(P.get("bins"), _t6)
	var _t7 = func():
		return onSlot(slot)
	var grill = _t7
	var _t8 = func():
		return onSlot(cup)
	var pour = _t8
	var _t9 = func():
		return [(c_2.get("x") - 62.0), 62.0, 124.0, 68.0]
	var _t10 = func():
		return [(c_2.get("x") - 48.0), 128.0, 96.0, 26.0]
	var _t11 = func():
		return (slot.get("state") != "empty")
	var _t12 = func():
		return (slot.get("state") == "flip")
	var _t13 = func():
		return onRoll(slot)
	var _t14 = func():
		return (slot.get("state") != "flip")
	var _t15 = func():
		return (slot.get("state") == "done")
	var _t16 = func():
		return onPlate(plate)
	var _t17 = func():
		return (not (not G.t(plate.get("dish"))))
	var _t18 = func():
		return onBin(bin)
	var _t19 = func():
		return onPlate(plate)
	var _t20 = func():
		return (G.includes(plate.get("dish").get("tops"), "ketchup") if G.t(plate.get("dish")) else plate.get("dish"))
	var _t21 = func():
		return onPlate(plate)
	var _t22 = func():
		return onWho(c_2)
	var _t23 = func():
		return (not G.t(plate.get("dish")))
	var _t24 = func():
		return (cup.get("state") != "empty")
	var _t25 = func():
		return (cup.get("state") == "done")
	var _t26 = func():
		return [rack.get("x"), rack.get("y"), rack.get("w"), rack.get("h")]
	var _t27 = func():
		return G.some(rack.get("cups"), func(_p0, _p1): return G.t(_p0))
	var _t28 = func():
		return onCup(rack, 0.0)
	var _t29 = func():
		return onWho(c_2)
	var _t30 = func():
		return (not G.some(rack.get("cups"), func(_p0, _p1): return G.t(_p0)))
	var _t31 = func():
		return [58.0, 6.0, 386.0, 44.0]
	var _t32 = func():
		return [446.0, 6.0, 440.0, 44.0]
	var _t33 = func():
		return [w.get("x"), (w.get("y") - 22.0), w.get("w"), (w.get("h") + 24.0)]
	var _t34 = func():
		return [P.get("trash").get("x"), P.get("trash").get("y"), P.get("trash").get("w"), P.get("trash").get("h")]
	return [{"pose": "wave", "text": "Hi, I'm Chef Pip! I'll help you cook your first order. Then you can try it by yourself!"}, {"text": "Here is Rosie. The bubble shows the order: a hot dog with ketchup, and a cola.", "at": _t9}, {"pose": "worry", "text": "This bar is Rosie's patience. If it runs out, Rosie leaves without paying!", "at": _t10}, {"text": "Tap the grill to start cooking a hot dog.", "at": grill, "tap": true, "until": _t11}, {"pose": "wait", "text": "Sizzling! Wait for it...", "at": grill, "run": true, "until": _t12}, {"text": "Now tap ROLL! If you wait too long, the food burns.", "at": _t13, "tap": true, "until": _t14}, {"pose": "wait", "text": "Nearly done...", "at": grill, "run": true, "until": _t15}, {"text": "It is ready! Drag it onto a plate.", "at": grill, "to": _t16, "until": _t17}, {"text": "Rosie wants ketchup. Drag the ketchup onto the hot dog.", "at": _t18, "to": _t19, "until": _t20}, {"text": "Perfect! Now drag the hot dog to Rosie.", "at": _t21, "to": _t22, "until": _t23}, {"text": "Now the cola. Tap the machine to pour one.", "at": pour, "tap": true, "until": _t24}, {"pose": "wait", "text": "Pouring...", "at": pour, "run": true, "until": _t25}, {"text": "Drag the full cup onto the drinks rack. Drinks can wait there.", "at": pour, "to": _t26, "until": _t27}, {"text": "Now drag the cup to Rosie.", "at": _t28, "to": _t29, "until": _t30}, {"pose": "cheer", "text": "Rosie paid! Fill the shell bar before the clock runs out. More shells means more stars.", "at": _t31}, {"pose": "talk", "text": "Customers tell you what they think. Fast, hot food gets good reviews. A good name brings more customers and bigger tips!"}, {"text": "Serve fast to fill the HEAT bar. When it is full, all tips are doubled for a while!", "at": _t32}, {"pose": "drag", "text": "Plates full? Drag food into the warmer. If it goes cold, tap REHEAT. That only works once!", "at": _t33}, {"pose": "drag", "text": "Made a mistake? Drag the food into the trash.", "at": _t34}]

static func step():
	return G.i(steps, i)

static func beginTrial():
	var R = TRIAL
	App.game = Game.new(1.0)
	g = App.game
	var g_2 = g
	G.o_assign(g_2, {"introT": 0.0, "time": R.get("time"), "target": R.get("target"), "spawnT": 1000000000.0, "gullT": 1000000000.0})
	phase = "ready"
	t = 0.0
	count = 3.0
	queue = G.slice(R.get("orders"))
	next_ = 0.3
	idle = 0.0
	tip = null
	say_ = null
	var _t1 = func(fn = null, then = null):
		G.si(g_2.get("hooks"), fn, then)
	var on = _t1
	var _t2 = func(c_2 = null):
		return say(Customers.pick([(G.s(c_2.get("reg").get("name")) + " loved it!"), "Great job!", "Yum! You are fast!"]), "cheer")
	on.call("pay", _t2)
	var _t3 = func():
		return say("Oh no, it burned! Tap it to clear it away.", "worry", 3.0)
	on.call("onBurn", _t3)
	var _t4 = func():
		return say("That customer left. Never mind, keep going!", "worry", 3.0)
	on.call("onCustomerLeft", _t4)
	App.go("tutorial")

static func say(text = null, pose = null, secs = null):
	if pose == null: pose = "talk"
	if secs == null: secs = 2.2
	say_ = {"text": text, "pose": pose, "secs": secs}

static func updateTrial(dt = null):
	var g_2 = g
	var R = TRIAL
	t += dt
	nudge = 0.0
	if (phase == "ready"):
		return
	if (phase == "count"):
		var was = ceil(count)
		count -= (dt * 1.25)
		if (ceil(count) < was):
			Sfx.play(("win" if (count <= 0.0) else "ding"))
		if (count <= 0.0):
			phase = "trial"
			FX.float_("GO!", (CONFIG.W / 2.0), 230.0, "#ffe14d", 70.0, 1.2)
			say("Your turn! Look at the order and cook it.", "point", 3.5)
		return
	var rushed = g_2.get("rush")
	g_2.update(dt)
	if (G.t(g_2.get("rush")) and (not G.t(rushed))):
		say("", "cheer", 2.2)
	if G.t(say_):
		say_.secs -= dt
		if (say_.get("secs") <= 0.0):
			say_ = null
	var _t2 = func(c_2, _p1):
		return (c_2.get("state") != "leaving")
	var here = G.filter(g_2.get("customers"), _t2)
	var room = (R.get("together") if G.t((g_2.get("served") + g_2.get("lost"))) else 1.0)
	if G.t(G.n(queue)):
		if (G.n(here) < room):
			next_ -= dt
			if (next_ <= 0.0):
				var _t6 = func(s, _p3):
					var _t5 = func(c_3, _p4):
						return G.eq(c_3.get("slot"), s)
					return (not G.some(g_2.get("customers"), _t5))
				var slot = G.find([0.0, 1.0], _t6)
				if (slot != null):
					var _t7 = G.shift(queue)
					var who = G.at(_t7, 0)
					var order = G.at(_t7, 1)
					customer(g_2, who, slot, order, R.get("patience"))
					next_ = 1.4
	idle += dt
	var h = hint()
	tip = (h if ((G.t(h) and (not G.t(G.n(g_2.get("hands"))))) and (idle > (0.6 if G.t(h.get("now")) else 1.6))) else null)
	if (G.t(g_2.get("over")) or ((not G.t(G.n(queue))) and (not G.t(G.n(g_2.get("customers")))))):
		end(true, true)

static func hint():
	var g_2 = g
	var P = parts(g_2)
	var _t2 = func(c_2, _p1):
		return (c_2.get("state") == "waiting")
	var _t3 = func(a, b):
		return (a.get("patience") - b.get("patience"))
	var _t7 = func(c_3, _p4):
		var _t6 = func(o, _p5):
			return (not G.t(o.get("done")))
		return G.filter(c_3.get("order"), _t6)
	var all = G.flatMap(G.sort(G.filter(g_2.get("customers"), _t2), _t3), _t7)
	var _t9 = func(o_2, _p8):
		return (o_2.get("id") == "hotdog")
	var dogs = G.filter(all, _t9)
	var _t11 = func(o_3, _p10):
		return (o_3.get("id") == "soda")
	var sodas = G.filter(all, _t11)
	var _t14 = func(q = null):
		var _t13 = func(o_4, _p12):
			return Customer.fits(o_4, "hotdog", {"tops": q.get("dish").get("tops")})
		return G.some(dogs, _t13)
	var fits = _t14
	var _t15 = func(text = null, at = null, to = null, now = null):
		return {"text": text, "at": at, "to": to, "now": now}
	var h = _t15
	var _t18 = func(id = null, spec = null):
		var _t17 = func(c_4, _p16):
			return c_4.wants(id, spec)
		return onWho(G.find(g_2.get("customers"), _t17))
	var who = _t18
	var s = null
	var _t20 = func(k, _p19):
		return (k.get("state") == "flip")
	s = G.find(P.get("grill"), _t20)
	if G.t(s):
		return h.call("Quick, tap ROLL!", onRoll(s), null, true)
	var _t22 = func(k_2, _p21):
		return (k_2.get("state") == "burnt")
	s = G.find(P.get("grill"), _t22)
	if G.t(s):
		return h.call("That one is burnt. Tap it to clear the grill.", onSlot(s))
	for q_2 in g_2.get("plates"):
		if (G.t(q_2.get("dish")) and G.t(fits.call(q_2))):
			return h.call("This one is ready. Drag it to the customer!", onPlate(q_2), who.call("hotdog", q_2.get("dish")))
	for i_2 in range(0, G.up(G.n(P.get("rack").get("cups")))):
		var _t24 = func(o_5, _p23):
			return G.eq(o_5.get("flavor"), G.i(P.get("rack").get("cups"), i_2).get("flavor"))
		if (G.t(G.i(P.get("rack").get("cups"), i_2)) and G.some(sodas, _t24)):
			return h.call("Drag the drink to the customer.", onCup(P.get("rack"), i_2), who.call("soda", G.i(P.get("rack").get("cups"), i_2)))
	for q_3 in g_2.get("plates"):
		if G.t(q_3.get("dish")):
			var _t28 = func(o_6, _p25):
				var _t27 = func(z, _p26):
					return G.includes(o_6.get("tops"), z)
				return G.every(q_3.get("dish").get("tops"), _t27)
			var o_7 = G.find(dogs, _t28)
			var _t30 = func(z_2, _p29):
				return (not G.includes(q_3.get("dish").get("tops"), z_2))
			var m = (G.find(o_7.get("tops"), _t30) if G.t(o_7) else o_7)
			if G.t(m):
				var _t32 = func(b_2, _p31):
					return G.eq(b_2.get("id"), m)
				return h.call(("This order needs " + G.s(m) + ". Drag it onto the hot dog!"), onBin(G.find(P.get("bins"), _t32)), onPlate(q_3))
	var _t34 = func(k_3, _p33):
		return (k_3.get("state") == "done")
	s = G.find(P.get("grill"), _t34)
	if G.t(s):
		var _t36 = func(p, _p35):
			return (not G.t(p.get("dish")))
		if G.some(g_2.get("plates"), _t36):
			var _t38 = func(p_2, _p37):
				return (not G.t(p_2.get("dish")))
			return h.call("Cooked! Drag the hot dog onto a plate.", onSlot(s), onPlate(G.find(g_2.get("plates"), _t38)))
	var _t40 = func(p_3, _p39):
		return p_3.get("dish")
	if (G.t(G.n(dogs)) and G.every(g_2.get("plates"), _t40)):
		return h.call("Those toppings are wrong. Drag it into the trash.", onPlate(G.i(g_2.get("plates"), 0.0)), onTrash(P.get("trash")))
	var _t44 = func(k_4, _p41):
		var _t43 = func(o_8, _p42):
			return G.eq(o_8.get("flavor"), k_4.get("flavor"))
		return ((k_4.get("state") == "done") and G.some(sodas, _t43))
	s = G.find(P.get("pour"), _t44)
	if G.t(s):
		return h.call("The drink is ready. Drag it to the customer!", onSlot(s), who.call("soda", {"flavor": s.get("flavor")}))
	var _t46 = func(k_5, _p45):
		return (k_5.get("state") != "empty")
	var _t52 = func(p_4, _p47):
		var _t51 = func(o_9, _p48):
			var _t50 = func(z_3, _p49):
				return G.includes(o_9.get("tops"), z_3)
			return G.every(p_4.get("dish").get("tops"), _t50)
		return (G.some(dogs, _t51) if G.t(p_4.get("dish")) else p_4.get("dish"))
	var made = (G.n(G.filter(P.get("grill"), _t46)) + G.n(G.filter(g_2.get("plates"), _t52)))
	if (G.n(dogs) > made):
		var _t54 = func(k_6, _p53):
			return (k_6.get("state") == "empty")
		s = G.find(P.get("grill"), _t54)
		if G.t(s):
			return h.call("Someone wants a hot dog. Tap the grill!", onSlot(s))
	var _t58 = func(k_7, _p55):
		var _t57 = func(o_10, _p56):
			return G.eq(o_10.get("flavor"), k_7.get("flavor"))
		return ((k_7.get("state") == "empty") and G.some(sodas, _t57))
	s = G.find(P.get("pour"), _t58)
	if G.t(s):
		return h.call(("Someone wants " + G.s(("a cola" if (s.get("flavor") == "cola") else "an orange drink")) + ". Tap the machine!"), onSlot(s))
	return null

static func update(dt = null, _p1 = null, _p2 = null):
	if (phase != "lesson"):
		return updateTrial(dt)
	var g_2 = g
	var s = step()
	t += dt
	nudge = max(0.0, (nudge - (dt * 3.0)))
	g_2.tickHands(dt)
	FX.update(dt)
	if G.t(s.get("run")):
		var _t4 = func(x, _p3):
			return x.update(dt, g_2)
		G.forEach(g_2.get("stations"), _t4)
	var _t6 = func(p, _p5):
		p.update(dt)
		if G.t(p.get("dish")):
			p.get("dish").age = 0.0
	G.forEach(g_2.get("plates"), _t6)
	var _t8 = func(r, _p7):
		return r.update(dt)
	G.forEach(g_2.get("racks"), _t8)
	for c_2 in g_2.get("customers"):
		if (c_2.get("state") == "waiting"):
			c_2.t += dt
			c_2.tick(dt)
		else:
			c_2.update(dt, g_2)
	var _t10 = func(c_3, _p9):
		return (not G.t(c_3.get("gone")))
	g_2.customers = G.filter(g_2.get("customers"), _t10)
	if (G.t(s.get("until")) and G.t(G.c(s.get("until"), []))):
		next()

static func next():
	t = 0.0
	i += 1.0
	if (i >= G.n(steps)):
		i -= 1.0
		beginTrial()

static func tap(x = null, y = null, id = null, _p1 = null):
	if id == null: id = 0.0
	if (phase == "ready"):
		if (t > 0.35):
			Sfx.play("ding")
			phase = "count"
		return
	if (phase == "count"):
		return
	if (phase == "trial"):
		idle = 0.0
		tip = null
		g.tap(x, y, id)
		return
	var s = step()
	if G.t(s.get("run")):
		return
	if ((not G.t(s.get("tap"))) and (not G.t(s.get("to")))):
		if (t > 0.35):
			Sfx.play("tap")
			next()
		return
	var _t2 = G.c(s.get("at"), [])
	var bx = G.at(_t2, 0)
	var by = G.at(_t2, 1)
	var w = G.at(_t2, 2)
	var h = G.at(_t2, 3)
	if ((((x >= bx) and (x <= (bx + w))) and (y >= by)) and (y <= (by + h))):
		g.tap((bx + (w / 2.0)), (by + (h / 2.0)), id)
		if G.t(G.c(s.get("until"), [])):
			next()
	else:
		nudge = 1.0
		Sfx.play("nope")

static func up(x = null, y = null, id = null):
	if id == null: id = 0.0
	if (phase == "trial"):
		idle = 0.0
		g.letGo(x, y, id)
		return
	var s = (step() if (phase == "lesson") else (phase == "lesson"))
	var _t2 = func(h, _p1):
		return (G.eq(h.get("id"), id) and (not G.t(h.get("back"))))
	if (((not G.t(s)) or (not G.t(s.get("to")))) or (not G.some(g.get("hands"), _t2))):
		return
	var _t3 = G.c(s.get("to"), [])
	var bx = G.at(_t3, 0)
	var by = G.at(_t3, 1)
	var w = G.at(_t3, 2)
	var h_2 = G.at(_t3, 3)
	var on = (((((x != null) and (x >= (bx - 20.0))) and (x <= ((bx + w) + 20.0))) and (y >= (by - 20.0))) and (y <= ((by + h_2) + 20.0)))
	if G.t(on):
		g.letGo((bx + (w / 2.0)), (by + (h_2 / 2.0)), id)
	else:
		g.letGo(null, null, id)
		nudge = 1.0
	if G.t(G.c(s.get("until"), [])):
		next()

static func end(finished = null, _p1 = null):
	var g_2 = g
	result = ({"earned": g_2.get("earned"), "served": g_2.get("served"), "won": (g_2.get("earned") >= g_2.get("target")), "stars": CONFIG.starsFor(g_2.get("earned"), g_2.get("target"))} if G.t(finished) else null)
	Save.data = real
	Save.locked = false
	real = null
	App.game = null
	FX.reset()
	Sprites.CONFIG_useShop(Save.data.get("shop"))
	gift = (GIFT if (G.t(finished) and (not G.t(Save.data.get("tutGift")))) else 0.0)
	if G.t(gift):
		Save.data.coins += gift
		Save.data.tutGift = true
	Save.data.tut = true
	Save.write()
	if G.t(finished):
		Sfx.play("win")
	App.go(("tutdone" if G.t(finished) else "title"))

static func skip():
	if G.t(real):
		end(false)
	else:
		Save.data.tut = true
		Save.write()
		App.go("title")

static func guide(ctx = null, x = null, y = null, s = null, pose = null, t_2 = null, flip = null):
	var im = Sprites.img("guide")
	if (not G.t(im)):
		return
	var _t2 = func(m, _p1):
		return G.eq(G.i(m, 0.0), pose)
	var col = max(0.0, G.findIndex(MOVES, _t2))
	var swing = (0.5 - (0.5 * cos((t_2 * G.i(G.i(MOVES, col), 1.0)))))
	var row = min(4.0, floor((swing * 5.0)))
	var hop = ((swing * 9.0) if (pose == "cheer") else 0.0)
	var breathe = (1.0 + (0.012 * sin((t_2 * 2.6))))
	ctx.save()
	ctx.beginPath()
	ctx.rect((x - 260.0), (y - 400.0), 520.0, 400.0)
	ctx.clip()
	ctx.translate(x, ((y + 12.0) - hop))
	ctx.scale(((-s) if G.t(flip) else s), (s * breathe))
	ctx.drawImage(im, (col * 480.0), (row * 378.0), 480.0, 378.0, -150.0, -236.0, 300.0, 236.0)
	ctx.restore()

static func bubble(ctx = null, x = null, y = null, w = null, h = null, side = null, text = null, o = null):
	if o == null: o = {}
	var ex = (x if (side < 0.0) else (x + w))
	var my = (y + (h * 0.55))
	var _t1 = func():
		ctx.beginPath()
		ctx.moveTo((ex - (side * 6.0)), (my - 15.0))
		ctx.lineTo((ex + (side * 24.0)), (my + 4.0))
		ctx.lineTo((ex - (side * 6.0)), (my + 15.0))
	var path = _t1
	ctx.save()
	ctx.lineJoin = "round"
	ctx.strokeStyle = GUI.INK
	ctx.lineWidth = 7.0
	Art.rr(ctx, x, y, w, h, 18.0)
	ctx.stroke()
	path.call()
	ctx.closePath()
	ctx.stroke()
	ctx.fillStyle = "#fffaf0"
	Art.rr(ctx, x, y, w, h, 18.0)
	ctx.fill()
	path.call()
	ctx.fill()
	ctx.restore()
	if G.t(o.get("head")):
		Art.rr(ctx, (x + 14.0), (y - 13.0), (GUI.width(ctx, o.get("head"), 16.0) + 24.0), 26.0, 13.0)
		ctx.fillStyle = "#ff4f86"
		ctx.fill()
		ctx.lineWidth = 3.0
		ctx.strokeStyle = GUI.INK
		ctx.stroke()
		Sprites.Art_text(ctx, o.get("head"), (x + 26.0), (y + 1.0), 16.0, "#ffffff", "left", 4.0, 900.0)
	if G.t(o.get("count")):
		Sprites.Art_text(ctx, o.get("count"), ((x + w) - 16.0), (y + 17.0), 13.0, "#b08a5a", "right", 0.0, 900.0)
	GUI.wrap_(ctx, text, (x + 20.0), ((y + (h / 2.0)) + (-4.0 if G.t(o.get("more")) else 3.0)), (o.get("size") if G.t(o.get("size")) else 20.0), (w - 40.0), 24.0, "#5a2e12")
	if G.t(o.get("more")):
		Sprites.Art_text(ctx, o.get("more"), ((x + w) - 16.0), (((y + h) - 15.0) + (sin((t * 5.0)) * 1.5)), 14.0, "#2a8ad8", "right", 0.0, 900.0)

static func hand(ctx = null, x = null, y = null, up_2 = null, t_2 = null, _p1 = null, _p2 = null):
	var d = (6.0 + (6.0 * sin((t_2 * 7.0))))
	ctx.save()
	ctx.translate(x, y)
	if (not G.t(up_2)):
		ctx.scale(1.0, -1.0)
	ctx.translate(0.0, d)
	ctx.rotate(-0.18)
	var parts_2 = [[-6.0, 0.0, 13.0, 36.0, 6.5], [-13.0, 22.0, 34.0, 30.0, 11.0], [-20.0, 24.0, 14.0, 20.0, 7.0]]
	ctx.lineWidth = 7.0
	ctx.strokeStyle = GUI.INK
	for p in parts_2:
		Art.rr.callv(([ctx] + p))
		ctx.stroke()
	ctx.fillStyle = "#ffffff"
	for p_2 in parts_2:
		Art.rr.callv(([ctx] + p_2))
		ctx.fill()
	ctx.lineWidth = 2.5
	ctx.strokeStyle = "#c9b7a4"
	ctx.beginPath()
	ctx.moveTo(8.0, 28.0)
	ctx.lineTo(8.0, 38.0)
	ctx.moveTo(15.0, 29.0)
	ctx.lineTo(15.0, 38.0)
	ctx.stroke()
	Art.rr(ctx, -12.0, 50.0, 32.0, 10.0, 4.0)
	ctx.fillStyle = "#ff4f86"
	ctx.fill()
	ctx.lineWidth = 3.0
	ctx.strokeStyle = GUI.INK
	ctx.stroke()
	ctx.restore()

static func seen(r = null):
	var q = CONFIG.liftRect(r)
	if ((G.i(r, 1.0) >= 200.0) or (G.i(r, 1.0) < 50.0)):
		var z = (CONFIG.barZoom() if (G.i(r, 1.0) < 50.0) else 1.0)
		return [(G.i(q, 0.0) * z), G.i(q, 1.0), (G.i(q, 2.0) * z), G.i(q, 3.0)]
	var z_2 = CONFIG.folkZoom()
	return [(G.i(q, 0.0) - ((G.i(q, 2.0) * (z_2 - 1.0)) / 2.0)), G.i(q, 1.0), (G.i(q, 2.0) * z_2), G.i(q, 3.0)]

static func spot(ctx = null, r = null, t_2 = null):
	var p = (3.0 + (2.0 * sin((t_2 * 6.0))))
	var x = G.at(r, 0)
	var y = G.at(r, 1)
	var w = G.at(r, 2)
	var h = G.at(r, 3)
	Art.rr(ctx, (x - p), (y - p), (w + (p * 2.0)), (h + (p * 2.0)), 12.0)
	ctx.lineWidth = 8.0
	ctx.strokeStyle = GUI.INK
	ctx.stroke()
	ctx.lineWidth = 4.5
	ctx.strokeStyle = "#ffe14d"
	ctx.stroke()

static func pointAt(ctx = null, r = null, t_2 = null):
	var x = G.at(r, 0)
	var y = G.at(r, 1)
	var w = G.at(r, 2)
	var h = G.at(r, 3)
	var low = ((y + (h / 2.0)) > 400.0)
	hand(ctx, ((x + (w * 0.62)) + ((sin((t_2 * 50.0)) * 6.0) * nudge)), ((y + 18.0) if G.t(low) else ((y + h) - 22.0)), (not G.t(low)), t_2)

static func pointTo(ctx = null, a = null, b = null, t_2 = null):
	var k = fmod((t_2 * 0.6), 1.0)
	var e = min(1.0, (k * 1.35))
	var q = ((e * e) * (3.0 - (2.0 * e)))
	var x0 = (G.i(a, 0.0) + (G.i(a, 2.0) / 2.0))
	var y0 = (G.i(a, 1.0) + (G.i(a, 3.0) / 2.0))
	var x1 = (G.i(b, 0.0) + (G.i(b, 2.0) / 2.0))
	var y1 = (G.i(b, 1.0) + (G.i(b, 3.0) / 2.0))
	var n = max(3.0, floor((sqrt((x1 - x0) * (x1 - x0) + (y1 - y0) * (y1 - y0)) / 17.0) + 0.5))
	for i_2 in range(1, G.up(n)):
		ctx.beginPath()
		ctx.arc((x0 + (((x1 - x0) * i_2) / float(n))), (y0 + (((y1 - y0) * i_2) / float(n))), 4.0, 0.0, 7.0)
		ctx.lineWidth = 4.0
		ctx.strokeStyle = GUI.INK
		ctx.stroke()
		ctx.fillStyle = "#ffe14d"
		ctx.fill()
	hand(ctx, ((x0 + ((x1 - x0) * q)) + ((sin((t_2 * 50.0)) * 6.0) * nudge)), ((y0 + ((y1 - y0) * q)) - 6.0), true, 0.0)

static func draw(ctx = null, t_2 = null, _p1 = null):
	if (phase != "lesson"):
		return drawTrial(ctx, t_2)
	var s = step()
	var W = CONFIG.W
	var H = CONFIG.H
	var V = CONFIG.VIEW
	var z = CONFIG.folkZoom()
	var holes = []
	var r = (G.c(s.get("at"), []) if G.t(s.get("at")) else s.get("at"))
	var to = (G.c(s.get("to"), []) if G.t(s.get("to")) else s.get("to"))
	var low = (((G.i(r, 1.0) + (G.i(r, 3.0) / 2.0)) > 180.0) if G.t(r) else r)
	var far = ((G.i(to, 1.0) > 200.0) if G.t(to) else to)
	var wide = (((G.i(r, 0.0) + G.i(r, 2.0)) > 760.0) if G.t(r) else r)
	var roof = ((G.i(r, 1.0) - 5.0) if G.t(r) else 0.0)
	if G.t(r):
		r = seen(r)
	if G.t(to):
		to = seen(to)
	if G.t(r):
		holes.append(r)
	if G.t(far):
		holes.append(to)
	if ((i > 2.0) and (c.get("state") == "waiting")):
		holes.append(seen([(c.get("x") - 66.0), 58.0, 132.0, 190.0]))
	ctx.save()
	ctx.beginPath()
	ctx.rect((-V.get("x")), (-V.get("y")), (W + (2.0 * V.get("x"))), (H + (2.0 * V.get("y"))))
	for _t2 in holes:
		var x = G.at(_t2, 0)
		var y = G.at(_t2, 1)
		var w = G.at(_t2, 2)
		var h = G.at(_t2, 3)
		ctx.moveTo((x + 10.0), y)
		ctx.lineTo(x, y)
		ctx.lineTo(x, (y + h))
		ctx.lineTo((x + w), (y + h))
		ctx.lineTo((x + w), y)
		ctx.closePath()
	ctx.fillStyle = "rgba(45,18,2,.55)"
	ctx.fill("evenodd")
	ctx.restore()
	var o = {"head": "CHEF PIP", "count": (G.s((i + 1.0)) + " / " + G.s(G.n(steps))), "more": ("Tap to continue" if (((not G.t(s.get("tap"))) and (not G.t(s.get("run")))) and (not G.t(s.get("to")))) else (((not G.t(s.get("tap"))) and (not G.t(s.get("run")))) and (not G.t(s.get("to")))))}
	var pose = (s.get("pose") if G.t(s.get("pose")) else ("drag" if G.t(s.get("to")) else ("tap" if G.t(s.get("tap")) else "point")))
	if G.t(low):
		var y_2 = min(250.0, (roof if G.t(wide) else 250.0))
		var k = (0.84 if (y_2 < 250.0) else 0.94)
		var flip = (G.i(r, 0.0) < 760.0)
		var _t3 = func():
			return guide(ctx, 848.0, y_2, k, pose, t_2, flip)
		CONFIG.at(ctx, 848.0, y_2, _t3)
		var left = max(262.0, (848.0 - (620.0 / float(z))))
		var _t4 = func():
			return bubble(ctx, left, (66.0 if (left > 300.0) else 82.0), (728.0 - left), (128.0 if (left > 300.0) else 112.0), 1.0, s.get("text"), o)
		CONFIG.at(ctx, 848.0, 250.0, _t4)
	else:
		guide(ctx, 176.0, (H + V.get("y")), (1.22 * z), pose, t_2, false)
		ctx.save()
		ctx.translate(322.0, (H + V.get("y")))
		ctx.scale(CONFIG.barZoom(), CONFIG.barZoom())
		ctx.translate(-322.0, (-H))
		bubble(ctx, 322.0, 330.0, 520.0, 124.0, -1.0, s.get("text"), o)
		ctx.restore()
	if G.t(r):
		spot(ctx, r, t_2)
		if G.t(s.get("tap")):
			pointAt(ctx, r, t_2)
		if G.t(to):
			spot(ctx, to, t_2)
			if (not G.t(G.n(g.get("hands")))):
				pointTo(ctx, r, to, t_2)
			else:
				g.drawHands(ctx, t_2, true)

static func drawTrial(ctx = null, t_2 = null):
	var W = CONFIG.W
	var H = CONFIG.H
	var R = TRIAL
	if (phase == "trial"):
		var say_2 = ({"text": tip.get("text"), "pose": ("drag" if G.t(tip.get("to")) else "tap")} if (G.t(tip) and ((G.t(tip.get("now")) or (not G.t(say_))) or ((say_.get("pose") != "worry") and G.t(say_.get("text"))))) else say_)
		var near = ((G.i(tip.get("at"), 0.0) > 700.0) if G.t(tip) else tip)
		var _t1 = func():
			guide(ctx, 862.0, 226.0, 0.8, (say_2.get("pose") if G.t(say_2) else "talk"), t_2, (not G.t(near)))
			if (G.t(say_2) and G.t(say_2.get("text"))):
				bubble(ctx, 480.0, 78.0, 282.0, 92.0, 1.0, say_2.get("text"), {"head": "CHEF PIP", "size": 18.0})
		CONFIG.at(ctx, 862.0, 226.0, _t1)
		if G.t(tip):
			var from = seen(tip.get("at"))
			spot(ctx, from, t_2)
			if G.t(tip.get("to")):
				var to = seen(tip.get("to"))
				spot(ctx, to, t_2)
				pointTo(ctx, from, to, t_2)
			else:
				pointAt(ctx, from, t_2)
		return
	ctx.fillStyle = "rgba(45,18,2,.55)"
	CONFIG.fill(ctx)
	if (phase == "count"):
		var n = max(1.0, ceil(count))
		var f = (1.0 - (n - count))
		var k = (1.0 + ((0.5 * f) * f))
		ctx.save()
		ctx.translate((W / 2.0), 250.0)
		ctx.scale(k, k)
		Sprites.Art_text(ctx, (G.s(n)), 0.0, 0.0, 130.0, "#ffe14d", "center", 16.0, 900.0)
		ctx.restore()
		guide(ctx, 176.0, (H + CONFIG.VIEW.get("y")), 1.22, "cheer", t_2)
		return
	GUI.box(ctx, 316.0, 130.0, 520.0, 290.0, "TRIAL GAME", "#2a9cf0")
	guide(ctx, 176.0, (H + CONFIG.VIEW.get("y")), 1.22, "cheer", t_2)
	GUI.wrap_(ctx, "Now it's your turn! I'll point if you get stuck.", 576.0, 206.0, 21.0, 440.0, 26.0, "#6a3410", "center")
	var _t3 = func(_t2, i_2):
		var ic = G.at(_t2, 0)
		var v = G.at(_t2, 1)
		var l = G.at(_t2, 2)
		var x = (350.0 + (i_2 * 154.0))
		GUI.card(ctx, x, 252.0, 144.0, 84.0)
		GUI.icon(ctx, ic, (x + 34.0), 284.0, 20.0)
		GUI.fit(ctx, (G.s(v)), (x + 62.0), 285.0, 28.0, 76.0, "#d8560e", "left")
		Sprites.Art_text(ctx, l, (x + 72.0), 319.0, 15.0, "#6a3410", "center", 0.0, 600.0)
	G.forEach([["happy", G.n(R.get("orders")), "Customers"], ["coin", R.get("target"), "Goal"], ["clock", UI.clock(R.get("time")), "Time"]], _t3)
	Sprites.Art_text(ctx, "Tap to start!", 576.0, (378.0 + (sin((t_2 * 5.0)) * 2.0)), 26.0, "#ffffff", "center", 6.0, 900.0)

static func drawWelcome(ctx = null, t_2 = null, TX = null):
	GUI.box(ctx, 210.0, 130.0, 560.0, 300.0, "WELCOME!", "#ff4f86")
	guide(ctx, 318.0, 428.0, 1.12, "wave", t_2)
	Sprites.Art_text(ctx, "First time here?", 440.0, 204.0, 26.0, "#d8560e", "left", 0.0, 900.0)
	GUI.wrap_(ctx, "I'm Chef Pip! I'll show you how to cook, then you can play a trial game and win a gift.", 440.0, 268.0, 19.0, 300.0, 24.0, TX)

static func drawDone(ctx = null, t_2 = null, TX = null):
	var r = (result if G.t(result) else {})
	var x = 590.0
	GUI.box(ctx, 190.0, 96.0, 600.0, 366.0, ("YOU'RE READY!" if G.t(r.get("won")) else "NICE TRY!"), ("#3cb828" if G.t(r.get("won")) else "#2a9cf0"))
	guide(ctx, 306.0, 460.0, 1.2, ("cheer" if G.t(r.get("won")) else "talk"), t_2)
	for i_2 in range(0, G.up(3.0)):
		GUI.icon(ctx, "star", (x + ((i_2 - 1.0) * 62.0)), 170.0, (29.0 if (i_2 == 1.0) else 25.0), (i_2 >= r.get("stars")))
	Sprites.Art_text(ctx, ("You served " + G.s(r.get("served")) + " of " + G.s(G.n(TRIAL.get("orders"))) + " and earned " + G.s(CONFIG.CURRENCY) + G.s(r.get("earned"))), x, 216.0, 19.0, "#d8560e", "center", 0.0, 900.0)
	GUI.wrap_(ctx, ("Great cooking! From level 2 a seagull may steal your food. Tap it to scare it off!" if G.t(r.get("won")) else ("The goal was " + G.s(CONFIG.CURRENCY) + G.s(TRIAL.get("target")) + ". Try again, or start with level 1. You'll get faster!")), x, 258.0, 17.5, 340.0, 22.0, TX, "center")
	if G.t(gift):
		GUI.icon(ctx, "coin", 474.0, 306.0, 18.0)
		Sprites.Art_text(ctx, ("+" + G.s(gift)), 500.0, 307.0, 29.0, "#ffffff", "left", 6.0, 900.0)
		Sprites.Art_text(ctx, "for your first upgrade", 566.0, 309.0, 15.0, "#8a5a2a", "left", 0.0, 600.0)

