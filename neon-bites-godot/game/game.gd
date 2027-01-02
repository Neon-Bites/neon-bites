# Made by tools/convert.js from the game code. Change the game there, not here.
class_name Game
extends RefCounted

var life
var x
var y
var sx
var sy
var says
var stay
var asked
var rude
var who
var reg
var hearts
var state
var end
var joy
var nag
var sulk
var wordT
var flinch
var gone_
var done
var critic
var marks
var width
var height
var active
var no
var t
var patience
var maxPatience
var introT
var customers
var shown
var level
var diff
var time
var target
var ratings
var reviews
var rep0
var told
var challenge
var criticT
var fevers
var bestMult
var twist
var twistName
var twistPrize
var twistWon
var goldT
var perks
var perksUsed
var earned
var boost
var combo
var comboT
var heat
var fever
var rudeT
var kicked
var dodged
var hands
var trips
var serverT
var chefT
var crumbs
var served
var lost
var burnt
var wasted
var menu
var stations
var plates
var racks
var warmer
var spawnT
var over
var rush
var night
var gull
var stolen
var gullT
var slotX
var hooks = {}

func _init(level = null):
	self.level = level
	Sprites.CONFIG_useShop(Save.data.get("shop"))
	self.diff = CONFIG.diff()
	self.time = self.diff.get("time")
	self.target = floor((((CONFIG.targetFor(level) * self.diff.get("target")) * self.time) / 60.0) + 0.5)
	self.ratings = []
	self.reviews = []
	self.rep0 = Reviews.rep()
	self.told = [Reviews.tier().get("name")]
	self.challenge = null
	self.criticT = 0.0
	self.fevers = 0.0
	self.bestMult = 1.0
	self.twist = ""
	self.twistName = ""
	self.twistPrize = 0.0
	self.twistWon = false
	self.goldT = 0.0
	self.perks = []
	self.perksUsed = false
	self.earned = 0.0
	self.boost = 0.0
	self.combo = 0.0
	self.comboT = 0.0
	self.heat = 0.0
	self.fever = 0.0
	self.rudeT = -1.0
	self.kicked = 0.0
	self.dodged = 0.0
	self.hands = []
	self.trips = []
	self.serverT = 0.0
	self.chefT = 0.0
	self.crumbs = 0.0
	self.served = 0.0
	self.lost = 0.0
	self.burnt = 0.0
	self.wasted = 0.0
	self.menu = CONFIG.menuFor(level)
	self.stations = G.map(CONFIG.STATIONS, func(_p0, _p1): return Stations.makeStation(_p0))
	for s in self.stations:
		var food = (s.get("def").get("produces") if (s.get("def").get("kind") == "cook") else ("burger" if (s.get("def").get("gives") == "bun") else null))
		s.active = ((not G.t(food)) or G.includes(self.menu, ("burger" if (food == "patty") else food)))
	var n = (CONFIG.BASE_PLATES + Save.upg("plates"))
	var pw = ((CONFIG.PLATE_AREA_W - 8.0) / float(n))
	var _t1 = func(_u, i):
		return Plate.new(((CONFIG.PLATE_X + 8.0) + (pw * (i + 0.5))), CONFIG.PLATE_Y, min(58.0, (pw / 2.0)))
	self.plates = G.gen(n, _t1)
	var _t3 = func(def, _p2):
		return Rack.new(def)
	self.racks = G.map(G.o_values(CONFIG.RACKS), _t3)
	self.warmer = Warmer.new((CONFIG.PLATE_X + 306.0))
	self.customers = []
	self.spawnT = 0.6
	self.introT = CONFIG.INTRO
	self.over = false
	self.rush = false
	self.night = 0.0
	self.gull = null
	self.stolen = 0.0
	var _t4 = CONFIG.GULL.get("first")
	var ga = G.at(_t4, 0)
	var gb = G.at(_t4, 1)
	self.gullT = (ga + (randf() * (gb - ga)))
	self.slotX = G.i(CONFIG.CUSTOMER_X, self.diff.get("customers"))
	FX.reset()

func update(dt = null, _p1 = null, _p2 = null):
	FX.update(dt)
	if ((self.introT <= 0.0) and (not G.t(self.over))):
		Secrets.update(dt, self)
		Eggs.update(dt, self)
	var _t4 = func(s, _p3):
		return s.update(((dt * 1.7) if (self.twist == "turbo") else dt), self)
	G.forEach(self.stations, _t4)
	var _t6 = func(p, _p5):
		return p.update(dt)
	G.forEach(self.plates, _t6)
	var _t8 = func(r, _p7):
		return r.update(dt)
	G.forEach(self.racks, _t8)
	self.warmer.update(dt, self)
	self.tickHands(dt)
	self.tickServer(dt)
	self.tickChef(dt)
	if (self.introT > 0.0):
		self.introT -= dt
		return
	if G.t(self.over):
		return
	if (((self.time <= 6.0) and (not G.eq(ceil(self.time), ceil((self.time - dt))))) and (self.time > dt)):
		Sfx.play("tick", (1.25 if (self.time < 3.0) else 1.0))
	self.time -= dt
	self.goldT = max(0.0, (self.goldT - dt))
	if (not G.t(Secrets.on("combo"))):
		self.comboT = max(0.0, (self.comboT - dt))
	if (self.comboT == 0.0):
		self.combo = 0.0
	if G.t(Secrets.on("fever")):
		self.fever = self.feverTime
	if (self.fever > 0.0):
		self.fever -= dt
		self.heat = (100.0 * max(0.0, (self.fever / float(self.feverTime))))
		if (randf() < (dt * 10.0)):
			FX.puff((randf() * CONFIG.W), CONFIG.H, (G.s(CONFIG.COLORS.get("pink")) + "88"), 1.0, 6.0, 220.0)
	if ((not G.t(self.rush)) and (((self.time <= CONFIG.RUSH.get("time")) or (self.twist == "night")) or G.t(Secrets.on("night")))):
		self.rush = true
		Sfx.play("whoosh")
		FX.flash = 0.45
		FX.flashColor = Neon.B
		FX.float_("NEON RUSH!", (CONFIG.W / 2.0), 215.0, Neon.P, 56.0, 2.0)
		FX.float_(("EVERYONE PAYS " + G.s(floor(((CONFIG.RUSH.get("pay") - 1.0) * 100.0) + 0.5)) + "% MORE"), (CONFIG.W / 2.0), 262.0, "#ffffff", 24.0, 2.0)
	if G.t(self.rush):
		self.night = min(1.0, (self.night + (dt / 1.2)))
	if G.t(self.gull):
		self.gull.update(dt, self)
		if G.t(self.gull.get("gone")):
			self.gull = null
	else:
		if (not G.t(Secrets.on("nogull"))):
			if ((self.level >= CONFIG.GULL.get("fromLevel")) or (self.twist == "gulls")):
				self.gullT -= dt
				if (self.gullT <= 0.0):
					var party = (self.twist == "gulls")
					var p_2 = Customers.pick((self.plates if G.t(party) else G.filter(self.plates, func(_p0, _p1): return Gull.food(_p0))))
					var _t10 = func(c, _p9):
						return ((c.get("state") != "leaving") if G.t(c.get("reg").get("gull")) else c.get("reg").get("gull"))
					if (((not G.t(p_2)) or (self.time < 6.0)) or ((not G.t(party)) and G.some(self.customers, _t10))):
						self.gullT = 2.0
					else:
						self.gull = Gull.new(p_2)
						Sfx.play("gull")
						var _t11 = CONFIG.GULL.get("every")
						var a = G.at(_t11, 0)
						var b = G.at(_t11, 1)
						self.gullT = ((a + (randf() * (b - a))) * (0.15 if G.t(party) else 1.0))
	self.spawnT -= dt
	var _t13 = func(c_2, _p12):
		return (c_2.get("state") != "leaving")
	var _t15 = func(c_3, _p14):
		return c_3.get("slot")
	var used = G.slice(G.map(G.filter(self.customers, _t13), _t15))
	if (((self.spawnT <= 0.0) and (G.n(used) < G.n(self.slotX))) and (self.time > 4.0)):
		var _t16 = func(_u, i):
			return i
		var _t20 = func(i_2, _p17):
			var _t19 = func(c_4, _p18):
				return G.eq(c_4.get("slot"), i_2)
			return ((not G.has(used, i_2)) and (not G.some(self.customers, _t19)))
		var free_ = G.filter(G.map(self.slotX, _t16), _t20)
		if G.t(G.n(free_)):
			var slot = G.i(free_, floor((randf() * G.n(free_))))
			self.customers.append(Customer.new(slot, G.i(self.slotX, slot), self.makeOrder(), ((((CONFIG.patienceFor(self.level) * Daily.patience(self)) * self.diff.get("patience")) * G.i(CONFIG.UPGRADES.get("patience").get("mult"), Save.upg("patience"))) * (Boosts.item("calm").get("patience") if G.includes(self.perks, "calm") else 1.0))))
			Sfx.play("door", (0.94 + (randf() * 0.12)))
			Shift.arrive(self, G.i(self.customers, (G.n(self.customers) - 1.0)))
			Talk.arrive(self, G.i(self.customers, (G.n(self.customers) - 1.0)))
			var _t21 = CONFIG.SPAWN_DELAY
			var a_2 = G.at(_t21, 0)
			var b_2 = G.at(_t21, 1)
			self.spawnT = (((a_2 + (randf() * (b_2 - a_2))) * Reviews.tier().get("spawn")) * (0.2 if G.t(Secrets.on("crowd")) else 1.0))
	Shift.check(self)
	Missions.check(self)
	var _t23 = func(c_5, _p22):
		return c_5.update(dt, self)
	G.forEach(self.customers, _t23)
	var _t25 = func(c_6, _p24):
		return (not G.t(c_6.get("gone")))
	self.customers = G.filter(self.customers, _t25)
	if (self.time <= 0.0):
		self.time = 0.0
		self.over = true

func makeOrder():
	var menu = self.menu
	var n = (1.0 if G.t(Secrets.on("small")) else (3.0 if (self.twist == "feast") else (1.0 + floor((randf() * CONFIG.maxItemsFor(self.level))))))
	var custom = CONFIG.customOrders()
	var _t1 = func(a = null):
		return G.i(a, floor((randf() * G.n(a))))
	var pick_ = _t1
	var _t7 = func(_p2, _p3):
		var id = (G.i(menu, 0.0) if (randf() < (1.0 if (self.twist == "dry") else (CONFIG.shop().get("foodShare") if CONFIG.shop().get("foodShare") != null else 0.66))) else "soda")
		if (not G.t(custom)):
			return id
		if (G.eq(id, CONFIG.shop().get("main")) and G.t(G.n(CONFIG.TOPPINGS))):
			var _t6 = func(_p4, _p5):
				return (randf() < 0.5)
			var tops = G.filter(CONFIG.TOPPINGS, _t6)
			if (not G.t(G.n(tops))):
				tops = [pick_.call(CONFIG.TOPPINGS)]
			return {"id": id, "tops": tops}
		if (id == "soda"):
			return {"id": id, "flavor": pick_.call(CONFIG.flavorList())}
		return id
	return G.gen(n, _t7)

func tap(x = null, y = null, id = null, _p1 = null):
	if id == null: id = 0.0
	if (G.t(self.gull) and G.t(self.gull.hit(x, y))):
		self.gull.shoo(self)
		return
	if ((G.t(Talk.tap(self, x, y)) or G.t(Secrets.tapThing(self, x, y))) or G.t(Eggs.tap(self, x, y))):
		return
	for o in self.hands:
		if G.eq(o.get("id"), id):
			o.back = (o.get("back") if G.t(o.get("back")) else 0.01)
	for o_2 in self.hands:
		if ((G.t(o_2.get("back")) and (o_2.get("from") != "bin")) and (not G.t(self.gone(o_2)))):
			self.held(o_2).grab = false
	var _t3 = func(o_3, _p2):
		return (not G.t(o_3.get("back")))
	self.hands = G.filter(self.hands, _t3)
	var h = self.grabAt(x, y)
	if G.t(h):
		h.id = id
		h.x = x
		h.sx = h.get("x")
		h.y = y
		h.sy = h.get("y")
		if (h.get("from") != "bin"):
			self.held(h).grab = true
		self.hands.append(h)
		Sfx.play("tap")
		return
	for s in self.stations:
		var d = s.get("def")
		if (((((not G.t(s.get("active"))) and (x > d.get("x"))) and (x < (d.get("x") + d.get("w")))) and (y > d.get("y"))) and (y < (d.get("y") + d.get("h")))):
			self.nope(s)
			return
		if (G.t(s.get("active")) and G.t(s.tap(x, y, self))):
			return

func hand(from = null, box = null, i = null, item = null, opts = null, hx = null, hy = null):
	return {"id": 0.0, "from": from, "box": box, "i": i, "item": item, "opts": opts, "hx": hx, "hy": hy, "sx": hx, "sy": hy, "x": hx, "y": hy, "far": 0.0, "back": 0.0}

func grabAt(x = null, y = null):
	for r in self.racks:
		var i = r.spotAt(x, y)
		if ((i >= 0.0) and (not G.t(G.i(r.get("cups"), i).get("grab")))):
			return self.hand("rack", r, i, r.get("item"), G.i(r.get("cups"), i), G.i(r.get("spots"), i).get("x"), G.i(r.get("spots"), i).get("y"))
	var W = self.warmer
	var k = W.spotAt(x, y)
	if (((k >= 0.0) and (not G.t(G.i(W.get("items"), k).get("grab")))) and (G.i(W.get("items"), k).get("state") != "reheating")):
		return self.hand("warmer", W, k, G.i(W.get("items"), k).get("item"), G.i(W.get("items"), k).get("opts"), G.i(W.get("spots"), k).get("x"), G.i(W.get("spots"), k).get("y"))
	for p in self.plates:
		if ((G.t(p.get("dish")) and (not G.t(p.get("dish").get("grab")))) and G.t(p.hit(x, y))):
			return self.hand("plate", p, 0.0, p.get("dish").get("id"), p.get("dish"), p.get("x"), p.get("y"))
	for s in self.stations:
		if (not G.t(s.get("active"))):
			continue
		if (s.get("def").get("kind") == "cook"):
			var q = s.nearest(x, y)
			if ((G.t(q) and (q.get("state") == "done")) and (not G.t(q.get("grab")))):
				return self.hand("slot", q, 0.0, s.get("def").get("produces"), {"flavor": q.get("flavor"), "crispy": q.get("crispy")}, q.get("x"), q.get("y"))
		if (s.get("def").get("kind") == "source"):
			var b = s.binAt(x, y)
			if G.t(b):
				return self.hand("bin", s, 0.0, b.get("id"), {}, (b.get("x") + (b.get("w") / 2.0)), (b.get("y") + (b.get("h") / 2.0)))
	return null

func held(h = null):
	if (h.get("from") == "plate"):
		return h.get("box").get("dish")
	if (h.get("from") == "rack"):
		return G.i(h.get("box").get("cups"), h.get("i"))
	if (h.get("from") == "warmer"):
		return G.i(h.get("box").get("items"), h.get("i"))
	return h.get("box")

func gone(h = null):
	if (h.get("from") == "bin"):
		return false
	var q = self.held(h)
	return (((not G.t(q)) or (not G.t(q.get("grab")))) or ((h.get("from") == "slot") and (q.get("state") != "done")))

func spec(h = null):
	if ((h.get("from") == "plate") or (h.get("from") == "rack")):
		return h.get("opts")
	var tops = ([] if (G.t(CONFIG.customOrders()) and G.eq(h.get("item"), CONFIG.shop().get("main"))) else null)
	if (h.get("from") == "warmer"):
		return G.merged([h.get("opts"), {"tops": tops, "age": 0.0, "kept": true, "again": (not (not G.t(G.i(h.get("box").get("items"), h.get("i")).get("reheated"))))}])
	return G.merged([h.get("opts"), {"tops": tops, "age": 0.0, "kept": false, "again": false}])

func targets(h = null):
	var out = []
	var top = G.includes(CONFIG.TOPPINGS, h.get("item"))
	var part = (top if G.t(top) else (h.get("item") == "bun"))
	var state = (G.i(h.get("box").get("items"), h.get("i")).get("state") if (h.get("from") == "warmer") else "hot")
	var _t1 = func(kind = null, at = null, r = null):
		out.append({"kind": kind, "at": at, "r": r})
	var add = _t1
	if (state == "hot"):
		if (((not G.t(part)) and (h.get("item") != "patty")) and (not ((h.get("from") == "plate") and (not G.t(h.get("box").get("ready")))))):
			var spec = self.spec(h)
			for c in self.customers:
				if G.t(c.wants(h.get("item"), spec)):
					add.call("customer", c, self.custRect(c))
		if ((h.get("from") != "plate") and (h.get("item") != "soda")):
			for p in self.plates:
				if G.t(p.takes(h.get("item"))):
					add.call("plate", p, [((p.get("x") - p.get("halfW")) + 3.0), (p.get("y") - 44.0), ((p.get("halfW") * 2.0) - 6.0), 88.0])
	if (h.get("from") == "slot"):
		var _t3 = func(r_2, _p2):
			return G.eq(r_2.get("item"), h.get("item"))
		var rack = G.find(self.racks, _t3)
		if G.t(rack):
			if G.includes(rack.get("cups"), null):
				add.call("rack", rack, [rack.get("x"), rack.get("y"), rack.get("w"), rack.get("h")])
		else:
			if G.includes(self.warmer.get("items"), null):
				add.call("warmer", self.warmer, [self.warmer.get("x"), (self.warmer.get("y") - 20.0), self.warmer.get("w"), (self.warmer.get("h") + 20.0)])
	if (not G.t(part)):
		var _t5 = func(s, _p4):
			return (s.get("def").get("kind") == "trash")
		var T = G.find(self.stations, _t5)
		add.call("trash", T, [T.get("def").get("x"), T.get("def").get("y"), T.get("def").get("w"), T.get("def").get("h")])
	return out

func custRect(c = null):
	var w = (128.0 * CONFIG.folkZoom())
	return [(c.get("x") - (w / 2.0)), 58.0, w, 194.0]

func targetAt(h = null, x = null, y = null):
	var best = null
	var near = 1000000000.0
	for q in self.targets(h):
		var _t1 = q.get("r")
		var a = G.at(_t1, 0)
		var b = G.at(_t1, 1)
		var w = G.at(_t1, 2)
		var k = G.at(_t1, 3)
		var m = 16.0
		if ((((x < (a - m)) or (x > ((a + w) + m))) or (y < (b - m))) or (y > ((b + k) + m))):
			continue
		var d = (sqrt(((x - a) - (w / 2.0)) * ((x - a) - (w / 2.0)) + ((y - b) - (k / 2.0)) * ((y - b) - (k / 2.0))) / float((w + k)))
		if (d < near):
			near = d
			best = q
	return best

func moveHand(x = null, y = null, id = null):
	if id == null: id = 0.0
	var _t2 = func(q, _p1):
		return (G.eq(q.get("id"), id) and (not G.t(q.get("back"))))
	var h = G.find(self.hands, _t2)
	if (not G.t(h)):
		return
	h.x = x
	h.y = y
	h.far = max(h.get("far"), sqrt((x - h.get("sx")) * (x - h.get("sx")) + (y - h.get("sy")) * (y - h.get("sy"))))

func letGo(x = null, y = null, id = null):
	if id == null: id = 0.0
	var _t2 = func(q, _p1):
		return (G.eq(q.get("id"), id) and (not G.t(q.get("back"))))
	var h = G.find(self.hands, _t2)
	if (not G.t(h)):
		return
	if ((x == null) or G.t(self.gone(h))):
		h.back = 0.01
		return
	self.moveHand(x, y, id)
	var tapped = (h.get("far") < 16.0)
	var q_2 = (null if G.t(tapped) else self.targetAt(h, x, y))
	if G.t(q_2):
		var _t4 = func(o, _p3):
			return (not G.eq(o, h))
		self.hands = G.filter(self.hands, _t4)
		self.drop(h, q_2)
		return
	h.back = 0.01
	if (((h.get("from") == "warmer") and G.t(tapped)) and (G.i(h.get("box").get("items"), h.get("i")).get("state") == "cold")):
		h.get("box").reheat(h.get("i"))
		Sfx.play(("cold" if G.t(CONFIG.coldBox()) else "sizzle"))
		return
	Sfx.play("nope")
	var word = self.whyNot(h, x, y)
	if G.t(word):
		FX.float_(word, max(110.0, min((CONFIG.W - 110.0), x)), (212.0 if (y < 262.0) else (y - 40.0)), "#ff5a4a", 20.0)

func whyNot(h = null, x = null, y = null):
	if (h.get("far") < 16.0):
		return "DRAG IT!"
	var _t2 = func(q, _p1):
		return (((q.get("state") == "waiting") and (abs((x - q.get("x"))) < 80.0)) and (y < 262.0))
	var c = G.find(self.customers, _t2)
	var state = (G.i(h.get("box").get("items"), h.get("i")).get("state") if (h.get("from") == "warmer") else "hot")
	if (state == "ruined"):
		return "THROW IT AWAY!"
	if (state == "cold"):
		return (G.s(CONFIG.reheatWord()) + " IT FIRST!")
	if (h.get("item") == "patty"):
		return "NEEDS A BUN!"
	if (not G.t(c)):
		return ""
	c.no = 0.7
	c.wordT = 0.0
	if (G.includes(CONFIG.TOPPINGS, h.get("item")) or (h.get("item") == "bun")):
		return "PUT IT ON A PLATE!"
	var _t4 = func(o, _p3):
		return ((not G.t(o.get("done"))) and (o.get("id") == "soda"))
	if ((h.get("item") == "soda") and G.some(c.get("order"), _t4)):
		return "WRONG DRINK!"
	var _t6 = func(o_2, _p5):
		return (o_2.get("tops") if ((not G.t(o_2.get("done"))) and G.eq(o_2.get("id"), h.get("item"))) else ((not G.t(o_2.get("done"))) and G.eq(o_2.get("id"), h.get("item"))))
	return ("CHECK THE TOPPINGS!" if G.some(c.get("order"), _t6) else "NOT MY ORDER!")

func drop(h = null, q = null):
	var spec = self.spec(h)
	if (q.get("kind") == "plate"):
		q.get("at").accept(h.get("item"), spec)
		Sfx.play(("squish" if G.includes(CONFIG.TOPPINGS, h.get("item")) else "place"))
	if (q.get("kind") == "rack"):
		q.get("at").accept(h.get("opts"))
		Sfx.play("place")
	if (q.get("kind") == "warmer"):
		q.get("at").add(h.get("item"), h.get("opts"))
		Sfx.play("place")
	if (q.get("kind") == "trash"):
		self.trashFly((q.get("at").get("def").get("x") + (q.get("at").get("def").get("w") / 2.0)), (q.get("at").get("def").get("y") + 40.0))
	if (h.get("from") == "slot"):
		h.get("box").empty()
	if (h.get("from") == "plate"):
		h.get("box").dish = null
	if (h.get("from") == "rack"):
		G.si(h.get("box").get("cups"), h.get("i"), null)
	if (h.get("from") == "warmer"):
		G.si(h.get("box").get("items"), h.get("i"), null)
	if (q.get("kind") == "customer"):
		q.get("at").give(h.get("item"), spec)
		Sfx.play("place")
		if G.t(q.get("at").get("complete")):
			self.pay(q.get("at"), (not (not G.t(h.get("opts").get("crispy")))))

func tickHands(dt = null):
	var _t2 = func(s, _p1):
		return (s.get("def").get("kind") == "trash")
	var T = G.find(self.stations, _t2)
	for h in self.hands:
		if G.t(h.get("back")):
			h.back += (dt * 6.0)
		else:
			if (((((h.get("from") != "bin") and (h.get("x") > T.get("def").get("x"))) and (h.get("x") < (T.get("def").get("x") + T.get("def").get("w")))) and (h.get("y") > T.get("def").get("y"))) and (h.get("y") < (T.get("def").get("y") + T.get("def").get("h")))):
				T.lid = 1.0
		if (((h.get("back") >= 1.0) and (not G.t(self.gone(h)))) and (h.get("from") != "bin")):
			self.held(h).grab = false
	var _t4 = func(h_2, _p3):
		return ((h_2.get("back") < 1.0) and (not G.t(self.gone(h_2))))
	self.hands = G.filter(self.hands, _t4)

func dropAll():
	for h in self.hands:
		if ((h.get("from") != "bin") and (not G.t(self.gone(h)))):
			self.held(h).grab = false
	self.hands = []
	self.trips = []

func tickChef(dt = null):
	var fast = Secrets.on("chef")
	var lvl = Save.upg("chef")
	if (((G.t(Save.locked) or G.t(self.over)) or (self.introT > 0.0)) or ((not G.t(fast)) and (not G.t(lvl)))):
		return
	var every = (0.1 if G.t(fast) else G.i(CONFIG.UPGRADES.get("chef").get("every"), lvl))
	self.chefT = (min(self.chefT, every) - dt)
	var empty = null
	var food = false
	for s in self.stations:
		if ((not G.t(s.get("active"))) or (s.get("def").get("kind") != "cook")):
			continue
		for q in s.get("slots"):
			if G.t(q.get("grab")):
				continue
			if (G.t(fast) or G.t(q.get("byChef"))):
				if (G.t(q.get("stirShown")) or G.t(q.get("shakeShown"))):
					q.tap(self)
				else:
					if ((q.get("state") == "flip") and (G.t(fast) or (q.get("flipT") < (s.get("def").get("flipWindow") - 1.0)))):
						q.tap(self)
					else:
						if (G.t(fast) and (q.get("state") == "burnt")):
							q.tap(self)
						else:
							if (((q.get("state") == "done") and (s.get("def").get("id") != "drinks")) and (G.t(fast) or G.t(q.get("warn")))):
								if G.t(self.deliverToPlate(s.get("def").get("produces"), {"flavor": q.get("flavor"), "crispy": q.get("crispy")})):
									q.empty()
			var eats = (s.get("def").get("id") != "drinks")
			if (((q.get("state") == "empty") and ((not G.t(empty)) or (G.t(eats) and (not G.t(food))))) and (self.wanted(s.get("def").get("produces"), q.get("flavor")) > 0.0)):
				empty = q
				food = eats
	if ((self.chefT > 0.0) or (not G.t(empty))):
		return
	self.chefT = every
	G.m(empty, "start", [true])

func wanted(item = null, flavor = null):
	var id = ("burger" if (item == "patty") else item)
	var _t1 = func(o = null):
		return ((((not G.t(flavor)) or (not G.t(o))) or (not G.t(o.get("flavor")))) or G.eq(o.get("flavor"), flavor))
	var alike = _t1
	var n = 0.0
	for c in self.customers:
		if ((c.get("state") == "waiting") or (c.get("state") == "walkin")):
			for o_2 in c.get("order"):
				if ((G.eq(o_2.get("id"), id) and (not G.t(o_2.get("done")))) and G.t(alike.call(o_2))):
					n += 1.0
	for s in self.stations:
		if ((G.t(s.get("active")) and (s.get("def").get("kind") == "cook")) and G.eq(s.get("def").get("produces"), item)):
			for q in s.get("slots"):
				if (((q.get("state") != "empty") and (q.get("state") != "burnt")) and ((not G.t(flavor)) or G.eq(q.get("flavor"), flavor))):
					n -= 1.0
	for p in self.plates:
		if (G.t(p.get("ready")) and G.eq(p.get("dish").get("id"), id)):
			n -= 1.0
	for r in self.racks:
		if G.eq(r.get("item"), item):
			for c_2 in r.get("cups"):
				if (G.t(c_2) and G.t(alike.call(c_2))):
					n -= 1.0
	for e in self.warmer.get("items"):
		if ((G.t(e) and G.eq(e.get("item"), item)) and (e.get("state") != "ruined")):
			n -= 1.0
	return n

func tickServer(dt = null):
	var fast = Secrets.on("server")
	var lvl = Save.upg("server")
	for s in self.trips:
		if ((not G.includes(self.hands, s.get("load"))) or G.t(s.get("load").get("back"))):
			s.t = 9.0
			continue
		s.t += (dt / float((0.16 if G.t(fast) else 1.1)))
		var _t1 = s.get("aim").get("r")
		var x = G.at(_t1, 0)
		var y = G.at(_t1, 1)
		var w = G.at(_t1, 2)
		var k = G.at(_t1, 3)
		var e = min(1.0, s.get("t"))
		var p = ((e * e) * (3.0 - (2.0 * e)))
		s.get("load").x = (s.get("load").get("hx") + (((x + (w / 2.0)) - s.get("load").get("hx")) * p))
		s.get("load").y = (s.get("load").get("hy") + (((y + (k / 2.0)) - s.get("load").get("hy")) * p))
		if (s.get("t") < 1.0):
			continue
		s.t = 9.0
		var _t3 = func(o, _p2):
			return (G.eq(o.get("kind"), s.get("aim").get("kind")) and G.eq(o.get("at"), s.get("aim").get("at")))
		var q = G.find(self.targets(s.get("load")), _t3)
		if G.t(q):
			var _t5 = func(o_2, _p4):
				return (not G.eq(o_2, s.get("load")))
			self.hands = G.filter(self.hands, _t5)
			self.drop(s.get("load"), q)
		else:
			s.get("load").back = 0.01
	var _t7 = func(s_2, _p6):
		return (s_2.get("t") < 9.0)
	self.trips = G.filter(self.trips, _t7)
	if (((G.t(Save.locked) or G.t(self.over)) or (self.introT > 0.0)) or ((not G.t(fast)) and (not G.t(lvl)))):
		return
	self.serverT = (min(self.serverT, (0.05 if G.t(fast) else G.i(CONFIG.UPGRADES.get("server").get("every"), lvl))) - dt)
	if ((self.serverT > 0.0) or (G.n(self.trips) >= (6.0 if G.t(fast) else 1.0))):
		return
	var job = self.serverJob(fast)
	if (not G.t(job)):
		return
	self.serverT = (0.05 if G.t(fast) else G.i(CONFIG.UPGRADES.get("server").get("every"), lvl))
	job.get("load").id = -1.0
	if (job.get("load").get("from") != "bin"):
		self.held(job.get("load")).grab = true
	self.hands.append(job.get("load"))
	self.trips.append({"load": job.get("load"), "aim": job.get("aim"), "t": 0.0})

func serverFood():
	var out = []
	for p in self.plates:
		if (G.t(p.get("ready")) and (not G.t(p.get("dish").get("grab")))):
			out.append(self.hand("plate", p, 0.0, p.get("dish").get("id"), p.get("dish"), p.get("x"), p.get("y")))
	for r in self.racks:
		var _t1 = func(c, i):
			if (G.t(c) and (not G.t(c.get("grab")))):
				out.append(self.hand("rack", r, i, r.get("item"), c, G.i(r.get("spots"), i).get("x"), G.i(r.get("spots"), i).get("y")))
		G.forEach(r.get("cups"), _t1)
	var W = self.warmer
	var _t2 = func(e, i_2):
		if ((G.t(e) and (not G.t(e.get("grab")))) and (e.get("state") == "hot")):
			out.append(self.hand("warmer", W, i_2, e.get("item"), e.get("opts"), G.i(W.get("spots"), i_2).get("x"), G.i(W.get("spots"), i_2).get("y")))
	G.forEach(W.get("items"), _t2)
	for s in self.stations:
		if (G.t(s.get("active")) and (s.get("def").get("kind") == "cook")):
			for q in s.get("slots"):
				if ((q.get("state") == "done") and (not G.t(q.get("grab")))):
					out.append(self.hand("slot", q, 0.0, s.get("def").get("produces"), {"flavor": q.get("flavor"), "crispy": q.get("crispy")}, q.get("x"), q.get("y")))
	return out

func serverJob(fast = null):
	var food = self.serverFood()
	var _t3 = func(at = null):
		var _t2 = func(s, _p1):
			return G.eq(s.get("aim").get("at"), at)
		return G.some(self.trips, _t2)
	var busy = _t3
	var _t5 = func(c, _p4):
		return (c.get("state") == "waiting")
	var _t6 = func(a, b):
		return (a.get("frac") - b.get("frac"))
	var people = G.sort(G.filter(self.customers, _t5), _t6)
	for c_2 in people:
		if G.t(busy.call(c_2)):
			continue
		for h in food:
			var _t8 = func(o, _p7):
				return ((o.get("kind") == "customer") and G.eq(o.get("at"), c_2))
			var q = G.find(self.targets(h), _t8)
			if G.t(q):
				return {"load": h, "aim": q}
	if (not G.t(fast)):
		return null
	var main = CONFIG.shop().get("main")
	var _t11 = func(h_2 = null, p = null):
		var _t10 = func(o_2, _p9):
			return ((o_2.get("kind") == "plate") and G.eq(o_2.get("at"), p))
		var q_2 = (G.find(self.targets(h_2), _t10) if G.t(h_2) else h_2)
		return ({"load": h_2, "aim": q_2} if G.t(q_2) else null)
	var onto = _t11
	var orders = []
	for c_3 in people:
		for o_3 in c_3.get("order"):
			if ((not G.t(o_3.get("done"))) and G.eq(o_3.get("id"), main)):
				orders.append(o_3)
	for p_2 in self.plates:
		var d = p_2.get("dish")
		if ((not G.t(d)) or (not G.eq(d.get("id"), main))):
			continue
		var _t15 = func(o_4, _p12):
			var _t14 = func(k, _p13):
				return G.includes(o_4.get("tops"), k)
			return ((not G.t(d.get("tops"))) if (not G.t(d.get("tops"))) else (G.every(d.get("tops"), _t14) if G.t(o_4.get("tops")) else o_4.get("tops")))
		var i = G.findIndex(orders, _t15)
		if (i < 0.0):
			continue
		var o_5 = G.i(orders, i)
		G.splice(orders, i, 1.0)
		if (G.t(d.get("grab")) or G.t(busy.call(p_2))):
			continue
		var h_3 = null
		if (not G.t(p_2.get("ready"))):
			var _t17 = func(f, _p16):
				return (f.get("item") == "patty")
			h_3 = G.find(food, _t17)
		else:
			if G.t(d.get("tops")):
				var _t19 = func(k_2, _p18):
					return (not G.includes(d.get("tops"), k_2))
				h_3 = self.serverBin(G.find(o_5.get("tops"), _t19))
		var job = onto.call(h_3, p_2)
		if G.t(job):
			return job
	var _t21 = func(p_3, _p20):
		return ((not G.t(p_3.get("dish"))) and (not G.t(busy.call(p_3))))
	var empty = G.find(self.plates, _t21)
	var _t23 = func(p_4, _p22):
		return (busy.call(p_4) if (not G.t(p_4.get("dish"))) else (not G.t(p_4.get("dish"))))
	if ((not G.t(empty)) or (G.n(G.filter(self.plates, _t23)) >= G.n(orders))):
		return null
	if (main != "burger"):
		var _t25 = func(f_2, _p24):
			return (G.eq(f_2.get("item"), main) and (f_2.get("from") != "plate"))
		return onto.call(G.find(food, _t25), empty)
	var _t27 = func(f_3, _p26):
		return (f_3.get("item") == "patty")
	return (onto.call(self.serverBin("bun"), empty) if G.some(food, _t27) else null)

func serverBin(id = null):
	if (not G.t(id)):
		return null
	for s in self.stations:
		if ((not G.t(s.get("active"))) or (s.get("def").get("kind") != "source")):
			continue
		var d = s.get("def")
		var _t2 = func(k, _p1):
			return G.eq(k.get("id"), id)
		var _t4 = func(k_2, _p3):
			return G.eq(k_2.get("id"), id)
		var b = (G.find(s.get("bins"), _t2) if G.t(G.find(s.get("bins"), _t4)) else (s.binAt((d.get("x") + 20.0), (d.get("y") + 40.0)) if G.eq(d.get("gives"), id) else null))
		if G.t(b):
			return self.hand("bin", s, 0.0, b.get("id"), {}, (b.get("x") + (b.get("w") / 2.0)), (b.get("y") + (b.get("h") / 2.0)))
	return null

func drawHands(ctx = null, t = null, plain = null):
	if plain == null: plain = false
	if (not G.t(plain)):
		for h in self.hands:
			if ((G.t(h.get("back")) or (h.get("far") < 6.0)) or G.t(self.gone(h))):
				continue
			var on = self.targetAt(h, h.get("x"), h.get("y"))
			for q in self.targets(h):
				var hit = (G.eq(on.get("at"), q.get("at")) if G.t(on) else on)
				var p = (4.0 if G.t(hit) else (1.5 * sin((t * 7.0))))
				var _t1 = CONFIG.liftRect(q.get("r"))
				var x = G.at(_t1, 0)
				var y = G.at(_t1, 1)
				var w = G.at(_t1, 2)
				var k = G.at(_t1, 3)
				var col = ("#ff6a5a" if (q.get("kind") == "trash") else "#5dff6a")
				ctx.save()
				Art.rr(ctx, (x - p), (y - p), (w + (p * 2.0)), (k + (p * 2.0)), 16.0)
				ctx.globalAlpha = (0.24 if G.t(hit) else 0.12)
				ctx.fillStyle = col
				ctx.fill()
				ctx.globalAlpha = (1.0 if G.t(hit) else 0.75)
				ctx.lineWidth = (8.0 if G.t(hit) else 5.0)
				ctx.strokeStyle = "rgba(60,25,5,.55)"
				ctx.stroke()
				ctx.lineWidth = (5.0 if G.t(hit) else 3.0)
				ctx.strokeStyle = col
				ctx.stroke()
				ctx.restore()
	for h_2 in self.hands:
		if G.t(self.gone(h_2)):
			continue
		var k_2 = ((h_2.get("back") * h_2.get("back")) if G.t(h_2.get("back")) else 0.0)
		var x_2 = (h_2.get("x") + ((h_2.get("hx") - h_2.get("x")) * k_2))
		var y_2 = ((h_2.get("y") - (18.0 * (1.0 - k_2))) + ((h_2.get("hy") - h_2.get("y")) * k_2))
		var _t2 = func():
			if G.includes(CONFIG.TOPPINGS, h_2.get("item")):
				Sprites.Art_topping(ctx, h_2.get("item"), x_2, y_2, 1.7)
			else:
				if (h_2.get("item") == "soda"):
					Sprites.Art_food(ctx, "soda", x_2, (y_2 - 12.0), 0.8, {"flavor": h_2.get("opts").get("flavor")})
				else:
					if (h_2.get("from") == "plate"):
						Sprites.Art_food(ctx, h_2.get("item"), x_2, y_2, 0.9, {"patty": (h_2.get("opts").get("patty") if (h_2.get("item") == "burger") else null), "crispy": h_2.get("opts").get("crispy"), "tops": h_2.get("opts").get("tops")})
					else:
						Sprites.Art_food(ctx, h_2.get("item"), x_2, y_2, 0.9, {"tops": ([] if G.t(CONFIG.customOrders()) else null), "cook": 1.0, "burnt": ((h_2.get("from") == "warmer") and (G.i(h_2.get("box").get("items"), h_2.get("i")).get("state") == "ruined"))})
		CONFIG.at(ctx, x_2, y_2, _t2)

func deliverToPlate(item = null, opts = null):
	for p in self.plates:
		if G.t(p.accept(item, opts)):
			Sfx.play("place")
			return true
	if G.includes(self.warmer.get("items"), null):
		self.warmer.add(item, opts)
		Sfx.play("place")
		FX.float_(("KEPT COLD" if G.t(CONFIG.coldBox()) else "KEPT WARM"), (self.warmer.get("x") + 70.0), (self.warmer.get("y") + 20.0), ("#2aa8f0" if G.t(CONFIG.coldBox()) else "#ff9a1a"), 18.0)
		return true
	return false

func pay_base(c = null, crispy = null):
	if (G.t(c.get("rude")) and (not G.t(c.get("gone_")))):
		Talk.refuse(self, c)
		return
	var C = CONFIG.COLORS
	var valueUp = Save.upg("value")
	var _t1 = func(s, o):
		return (((s + G.i(CONFIG.FOODS, o.get("id")).get("value")) + valueUp) + (G.n(o.get("tops")) if G.t(o.get("tops")) else 0.0))
	var base = G.reduce(c.get("order"), _t1, 0.0)
	if G.t(crispy):
		base += 1.0
	var r = c.get("reg")
	var quick = (c.get("frac") > 0.6)
	var tip = ((floor((c.get("frac") * 4.0) + 0.5) + (Save.upg("tips") if (c.get("frac") > 0.3) else 0.0)) + c.get("hearts"))
	tip *= ((r.get("tip") if G.t(r.get("tip")) else 1.0) * ((r.get("fast") if G.t(quick) else quick) if (G.t(quick) and G.t(r.get("fast"))) else 1.0))
	if (self.twist == "rich"):
		tip *= 4.0
	tip = (Talk.FEE if G.t(c.get("rude")) else floor((tip * Reviews.tier().get("tips")) + 0.5))
	if (not G.t(c.get("rude"))):
		var _t5 = func(s_2, _p2):
			var _t4 = func(k, _p3):
				return (k.get("state") == "burnt")
			return (G.some(s_2.get("slots"), _t4) if G.t(s_2.get("slots")) else s_2.get("slots"))
		var said = (Reviews.judge(1.0, (null if (c.get("food") == null) else 0.5), true, false) if G.t(Secrets.on("reviews")) else Reviews.judge(c.get("frac"), c.get("food"), (self.combo > 0.0), G.some(self.stations, _t5)))
		Reviews.add(self, c, (Shift.judge(c, said.get("kind")) if G.t(c.get("critic")) else said))
	if (self.fever > 0.0):
		tip *= 2.0
	if G.t(Secrets.on("tips")):
		tip *= 3.0
	if (self.comboT > 0.0):
		self.combo += 1.0
	else:
		self.combo = 0.0
	if G.t(r.get("combo")):
		self.combo += r.get("combo")
	self.comboT = CONFIG.COMBO_WINDOW
	if (self.combo >= Secrets.COMBO):
		Secrets.clue("JACKPOT")
	Boosts.use(self)
	var mult = min(self.comboMax, (1.0 + (self.combo * self.comboStep)))
	self.bestMult = max(self.bestMult, mult)
	var plain = (((((((((base + tip) * mult) * (r.get("pay") if G.t(r.get("pay")) else 1.0)) * ((CONFIG.RUSH.get("pay") * (r.get("night") if G.t(r.get("night")) else 1.0)) if G.t(self.rush) else 1.0)) * Boosts.pay(self)) * Missions.pay()) * CONFIG.EARN) * G.i(CONFIG.UPGRADES.get("pay").get("mult"), Save.upg("pay"))) * Styles.pay())
	var exact = ((plain * CONFIG.diff().get("pay")) + self.crumbs)
	var total = floor(exact + 0.5)
	self.crumbs = (exact - total)
	self.boost += (total - floor(plain + 0.5))
	var gift = (0.0 if (G.t(c.get("critic")) or G.t(c.get("rude"))) else Regulars.visit(c.get("who")))
	if G.t(gift):
		Save.data.coins += gift
		Secrets.clue("CHILLOUT")
	self.earned += total
	Save.data.coins += total
	Save.write()
	self.served += 1.0
	Awards.add("served")
	Awards.add("earned", total)
	Missions.served(c)
	Awards.check(self)
	c.leave(true)
	Sfx.play("serve", (1.0 + (0.05 * min(8.0, self.combo))))
	var _t6 = func():
		return Sfx.play("coin")
	G.later(_t6, 150.0)
	FX.float_(("+" + G.s(CONFIG.CURRENCY) + G.s(GUI.num(total))), c.get("x"), 312.0, C.get("yellow"), 38.0)
	if (tip > 0.0):
		FX.float_((G.s(("extra" if G.t(c.get("rude")) else "tip")) + " " + G.s(CONFIG.CURRENCY) + G.s(GUI.num(max(1.0, floor((tip * CONFIG.EARN) + 0.5)))) + G.s((" x2" if (self.fever > 0.0) else ""))), c.get("x"), 341.0, C.get("green"), 22.0)
	if (self.combo > 0.0):
		FX.float_(("COMBO x" + G.s(G.replace(G.toFixed(mult, 2.0), "0$", ""))), (CONFIG.W / 2.0), 372.0, C.get("pink"), 32.0)
	FX.coins(c.get("x"), 200.0, 80.0, 27.0, (14.0 if (Boosts.pay(self) >= 2.0) else 6.0))
	if G.t(gift):
		Sfx.play("win")
		FX.float_((G.s(r.get("name")) + " gives you " + G.s(CONFIG.CURRENCY) + G.s(gift) + "!"), (CONFIG.W / 2.0), 300.0, "#ffd23f", 30.0, 2.2)
		FX.float_((("Best friends with " + G.s(r.get("name")) + "!") if (Regulars.hearts(c.get("who")) == 3.0) else ((G.s(r.get("name")) + " likes it here!") if (c.get("food") == null) else (G.s(r.get("name")) + " likes your food!"))), (CONFIG.W / 2.0), 334.0, "#ff8ac0", 24.0, 2.2)
	if (self.fever <= 0.0):
		self.heat += ((CONFIG.HEAT_PER_SERVE + (CONFIG.HEAT_FAST_BONUS if (c.get("frac") > 0.5) else 0.0)) * (r.get("heat") if G.t(r.get("heat")) else 1.0))
		if (self.heat >= 100.0):
			self.heat = 100.0
			self.fever = self.feverTime
			self.fevers += 1.0
			Awards.add("fevers")
			Sfx.play("fever")
			FX.float_("FEVER! DOUBLE TIPS", (CONFIG.W / 2.0), 200.0, C.get("pink"), 38.0)
			FX.flash = 0.4
			FX.flashColor = C.get("pink")

func pay(c = null, crispy = null):
	var r = self.pay_base(c, crispy)
	if hooks.has("pay"): G.c(hooks["pay"], [c, crispy])
	return r

var dusk:
	get:
		return max(0.0, min(1.0, (((1.0 - (self.time / float(self.diff.get("time")))) - 0.4) / float(max(0.1, (0.55 - (CONFIG.RUSH.get("time") / float(self.diff.get("time")))))))))

var comboStep:
	get:
		return (CONFIG.COMBO_STEP * (1.0 + (0.5 * Save.upg("combo"))))

var comboMax:
	get:
		return (CONFIG.COMBO_MAX + (0.3 * Save.upg("combo")))

var feverTime:
	get:
		return (CONFIG.FEVER_TIME + (4.0 * Save.upg("fever")))

var rating:
	get:
		var _t1 = func(a, b):
			return (a + b)
		return ((G.reduce(self.ratings, _t1, 0.0) / float(G.n(self.ratings))) if G.t(G.n(self.ratings)) else 0.0)

func onBurn_base(_p1 = null):
	self.burnt += 1.0
	self.combo = 0.0
	self.comboT = 0.0
	if (self.fever <= 0.0):
		self.heat = max(0.0, (self.heat - CONFIG.HEAT_BURN_PENALTY))

func onBurn(_p1 = null):
	var r = self.onBurn_base(_p1)
	if hooks.has("onBurn"): G.c(hooks["onBurn"], [_p1])
	return r

func onBoilOver():
	if (self.fever <= 0.0):
		self.heat = max(0.0, (self.heat - 10.0))

func onCustomerLeft_base(c = null):
	self.lost += 1.0
	Reviews.add(self, c, {"stars": 1.0, "kind": "left"})
	self.combo = 0.0
	self.comboT = 0.0
	Sfx.play("angry")
	if (self.fever <= 0.0):
		self.heat = max(0.0, (self.heat - CONFIG.HEAT_LEAVE_PENALTY))

func onCustomerLeft(c = null):
	var r = self.onCustomerLeft_base(c)
	if hooks.has("onCustomerLeft"): G.c(hooks["onCustomerLeft"], [c])
	return r

func nope(thing = null):
	Sfx.play("nope")
	if (thing is Plate):
		thing.wiggle = 1.0

func trashFly(x = null, y = null, _p1 = null):
	var _t3 = func(s, _p2):
		return (s.get("def").get("kind") == "trash")
	var tr_ = G.find(self.stations, _t3)
	FX.puff(x, y, "#555", 4.0, 10.0, 30.0)
	tr_.lid = 1.0
	Sfx.play("trash")

func draw(ctx = null, t = null, _p1 = null):
	var C = CONFIG.COLORS
	var W = CONFIG.W
	var H = CONFIG.H
	Sprites.Art_beach_2(ctx, t, 258.0, (self.fever > 0.0))
	var tint = CONFIG.shop().get("tint")
	if (G.t(tint) and (not (G.t(Sprites.img) and G.t(Sprites.img("beach"))))):
		ctx.fillStyle = tint
		ctx.fillRect(0.0, 0.0, W, 258.0)
	var night = self.night
	var dusk = self.dusk
	Neon.sky(ctx, t, dusk, night)
	Eggs.drawBack(ctx, t, self)
	Secrets.drawThing(ctx, "bottle")
	Boosts.drawRain(ctx, t, self)
	var hang = ((CONFIG.barEnd() - CONFIG.BAR) + (CONFIG.VIEW.get("y") * 0.09))
	ctx.save()
	ctx.translate(0.0, hang)
	Shift.decor(ctx, t, night)
	ctx.restore()
	var _t4 = func(c, _p2):
		var _t3 = func():
			return G.m(c, "draw", [ctx, t])
		return CONFIG.at(ctx, c.get("x"), CONFIG.DESK, _t3)
	G.forEach(self.customers, _t4)
	var _t5 = func():
		return self.drawKitchen(ctx, t)
	CONFIG.desk(ctx, _t5)
	var _t8 = func(c_2, _p6):
		var _t7 = func():
			return c_2.drawName(ctx)
		return CONFIG.at(ctx, c_2.get("x"), CONFIG.DESK, _t7)
	G.forEach(self.customers, _t8)
	var _t9 = func():
		Shift.flies(ctx, t)
		Sprites.Art_lighting(ctx, (self.fever > 0.0))
		Neon.sunset(ctx, (dusk * (1.0 - night)))
		Neon.glow(ctx, t, night)
	CONFIG.desk(ctx, _t9)
	ctx.save()
	ctx.translate(0.0, hang)
	Neon.bulbs(ctx, t, night)
	ctx.restore()
	Secrets.drawThing(ctx, "star")
	Eggs.drawFront(ctx, t)
	if G.t(self.gull):
		var _t10 = func():
			return G.m(self.gull, "draw", [ctx, t])
		CONFIG.at(ctx, self.gull.get("x"), self.gull.get("y"), _t10)
	self.drawHands(ctx, t)
	FX.draw(ctx)
	var _t13 = func(c_3, _p11):
		var _t12 = func():
			return c_3.drawSays(ctx)
		return CONFIG.at(ctx, c_3.get("x"), CONFIG.DESK, _t12)
	G.forEach(self.customers, _t13)
	if (self.fever > 0.0):
		ctx.save()
		ctx.lineWidth = 4.0
		ctx.strokeStyle = C.get("pink")
		ctx.shadowColor = C.get("pink")
		ctx.shadowBlur = (14.0 + (sin((t * 10.0)) * 6.0))
		ctx.strokeRect((2.0 - CONFIG.VIEW.get("x")), (2.0 - CONFIG.VIEW.get("y")), ((W - 4.0) + (2.0 * CONFIG.VIEW.get("x"))), ((H - 4.0) + (2.0 * CONFIG.VIEW.get("y"))))
		ctx.restore()

func drawKitchen(ctx = null, t = null):
	Sprites.Art_counter(ctx, 258.0, 120.0)
	Sprites.Art_floor(ctx, 378.0)
	var _t2 = func(c, _p1):
		return Sprites.shadow(ctx, (c.get("x") + 16.0), 262.0, 50.0, 9.0, 0.3)
	G.forEach(self.customers, _t2)
	var _t4 = func(p, _p3):
		return G.m(p, "draw", [ctx, t, self])
	G.forEach(self.plates, _t4)
	var _t6 = func(r, _p5):
		return G.m(r, "draw", [ctx, t, self])
	G.forEach(self.racks, _t6)
	G.m(self.warmer, "draw", [ctx, t, self])
	var _t8 = func(s, _p7):
		G.m(s, "draw", [ctx, t, self])
		if (not G.t(s.get("active"))):
			var d = s.get("def")
			Art.panel(ctx, d.get("x"), d.get("y"), d.get("w"), d.get("h"), 18.0, "rgba(40,50,70,.72)", null)
			var unlock = 2.0
			while ((unlock < 20.0) and (not G.includes(CONFIG.menuFor(unlock), ("burger" if (d.get("produces") == "patty") else d.get("produces"))))):
				unlock += 1.0
			Sprites.Art_text(ctx, ("LEVEL " + G.s(unlock)), (d.get("x") + (d.get("w") / 2.0)), (d.get("y") + (d.get("h") / 2.0)), 20.0, "#ffffff70")
	G.forEach(self.stations, _t8)
	Sprites.tag(ctx, CONFIG.keeper(), (self.warmer.get("x") + (self.warmer.get("w") / 2.0)), ((self.warmer.get("y") + self.warmer.get("h")) - 21.0), ("#2a9cf0" if G.t(CONFIG.coldBox()) else "#ff7a1a"), true)

