# Made by tools/convert.js from the game code. Change the game there, not here.
class_name Customer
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
var slot
var tx
var order
var food
var got
var word
var wordAge
var move
var moveT
var line
var happy
var look

func _init(slotIndex = null, x = null, order = null, patience = null):
	self.slot = slotIndex
	self.x = (((CONFIG.W + 80.0) + CONFIG.VIEW.get("x")) if G.t(fmod(slotIndex, 2.0)) else (-80.0 - CONFIG.VIEW.get("x")))
	self.tx = x
	self.y = 330.0
	var _t2 = func(o, _p1):
		return ({"id": o, "done": false} if (G.type(o) == "string") else G.merged([o, {"done": false}]))
	self.order = G.map(order, _t2)
	self.who = Regulars.deal()
	self.reg = G.i(Regulars.LIST, self.who)
	self.hearts = Regulars.hearts(self.who)
	self.patience = ((patience * (self.reg.get("patience") if G.t(self.reg.get("patience")) else 1.0)) * (1.0 + (0.08 * self.hearts)))
	self.maxPatience = self.patience
	self.state = "arriving"
	self.food = null
	self.critic = false
	self.marks = null
	self.says = null
	self.stay = 0.0
	self.got = null
	self.joy = 0.0
	self.no = 0.0
	self.end = 0.0
	self.word = ""
	self.wordT = 0.0
	self.wordAge = 0.0
	self.asked = 0.0
	self.move = ""
	self.moveT = 0.0
	self.rude = false
	self.gone_ = ""
	self.line = ""
	self.nag = 0.0
	self.sulk = 0.0
	self.flinch = 0.0
	self.happy = false
	self.t = (randf() * 10.0)
	self.look = {"skin": Customers.pick(Customers.LOOKS.get("skins")), "hair": Customers.pick(Customers.LOOKS.get("hairs")), "shirt": Customers.pick(Customers.LOOKS.get("shirts")), "cap": Customers.pick(Customers.LOOKS.get("caps")), "who": self.who}

var frac:
	get:
		return (self.patience / float(self.maxPatience))

var complete:
	get:
		var _t2 = func(o, _p1):
			return o.get("done")
		return G.every(self.order, _t2)

static func fits(o = null, id = null, spec = null):
	if spec == null: spec = {}
	if (G.t(o.get("done")) or (not G.eq(o.get("id"), id))):
		return false
	if (G.t(o.get("flavor")) and (not G.eq(o.get("flavor"), spec.get("flavor")))):
		return false
	if G.t(o.get("tops")):
		return G.eq(G.join(G.sort(G.slice(o.get("tops")))), G.join(G.sort(G.slice((spec.get("tops") if G.t(spec.get("tops")) else [])))))
	return true

func wants(id = null, spec = null):
	var _t2 = func(o, _p1):
		return Customer.fits(o, id, spec)
	return ((self.state == "waiting") and G.some(self.order, _t2))

func give(id = null, spec = null):
	var _t2 = func(o, _p1):
		return Customer.fits(o, id, spec)
	var o_2 = G.find(self.order, _t2)
	if (not G.t(o_2)):
		return
	o_2.done = true
	self.joy = 0.8
	if ((not G.t(self.complete)) and (not G.t(self.rude))):
		Talk.more(self)
	self.no = 0.0
	self.got = {"id": id, "flavor": (spec.get("flavor") if G.t(spec) else spec), "tops": o_2.get("tops")}
	var q = Reviews.quality(id, (spec if G.t(spec) else {}))
	if (q != null):
		self.food = (q if (self.food == null) else min(self.food, q))

func speak(text = null, secs = null):
	self.word = Talk.fit(self, text)
	self.wordT = secs
	self.wordAge = 0.0

func gesture(move = null, secs = null):
	self.move = move
	self.moveT = secs

var act:
	get:
		if (self.state == "waiting"):
			return ("shrug" if (self.no > 0.0) else ("cheer" if ((self.joy > 0.0) and (not G.t(self.rude))) else (self.move if (self.moveT > 0.0) else "")))
		if (self.state == "refusing"):
			return ("hold" if (self.end < Reviews.EAT) else ("shrug" if (self.flinch > 0.0) else "cross"))
		if (self.state != "leaving"):
			return ""
		if G.t(self.gone_):
			return G.i({"paid": "shrug", "kicked": "fist", "ran": "cheer"}, self.gone_)
		if (not G.t(self.happy)):
			return "fist"
		if (self.end < Reviews.EAT):
			return "hold"
		var s = (self.says.get("stars") if G.t(self.says) else 4.0)
		return ("shrug" if (s < 2.7) else ("cheer" if ((s >= 4.0) and (self.stay > 0.0)) else "wave"))

func munch(a = null, b = null):
	if ((G.t(self.got) and (self.got.get("id") != "soda")) and (((a < 0.3) and (b >= 0.3)) or ((a < 0.62) and (b >= 0.62)))):
		Sfx.play("squish", 1.35)
		FX.puff(self.x, 206.0, "#ffe0a0", 3.0, 3.0, 8.0)

func acting(dt = null):
	var a = self.end
	self.end += dt
	var b = self.end
	var _t1 = func(s = null):
		return ((a < s) and (b >= s))
	var at = _t1
	if G.t(self.gone_):
		return
	if G.t(self.happy):
		self.munch(a, b)
		if (G.t(at.call(Reviews.EAT)) and (self.act == "cheer")):
			FX.hearts(self.x, 150.0, (6.0 if (G.t(self.says) and (self.says.get("stars") >= 4.5)) else 3.0))
	else:
		for s_2 in [0.1, 0.45, 0.8, 1.15, 1.5]:
			if G.t(at.call(s_2)):
				for d in [-34.0, 34.0]:
					FX.puff((self.x + d), 176.0, "#ffffff", 2.0, 6.0, 34.0)

func tick(dt = null):
	self.joy = max(0.0, (self.joy - dt))
	self.no = max(0.0, (self.no - dt))
	self.moveT = max(0.0, (self.moveT - dt))
	self.wordT = max(0.0, (self.wordT - dt))
	self.wordAge += dt

func update(dt = null, game = null, _p1 = null):
	self.t += dt
	self.tick(dt)
	if (self.state == "leaving"):
		self.acting(dt)
	if (self.state == "arriving"):
		self.x += (sign((self.tx - self.x)) * min(abs((self.tx - self.x)), (600.0 * dt)))
		if (abs((self.x - self.tx)) < 1.0):
			self.state = "waiting"
			Talk.hello(self, game)
	else:
		if (self.state == "waiting"):
			if (not G.t(Secrets.on("calm"))):
				self.patience -= dt
			Talk.waiting(self)
			if (self.patience <= 0.0):
				self.leave(false)
				game.onCustomerLeft(self)
		else:
			if (self.state == "refusing"):
				Talk.update(dt, game, self)
			else:
				if (self.stay > 0.0):
					self.stay -= dt
				else:
					self.x += ((((1.0 if G.t(self.happy) else -1.0) * (1.0 if G.t(fmod(self.slot, 2.0)) else -1.0)) * (900.0 if (self.gone_ == "kicked") else 760.0)) * dt)

func leave(happy = null):
	self.state = "leaving"
	self.happy = happy
	self.wordT = 0.0

var gone:
	get:
		return ((self.state == "leaving") and ((self.x < (-120.0 - CONFIG.VIEW.get("x"))) or (self.x > ((CONFIG.W + 120.0) + CONFIG.VIEW.get("x")))))

func draw(ctx = null, t = null, _p1 = null):
	var S = 0.62
	ctx.save()
	if (self.gone_ == "kicked"):
		var e = self.end
		var d = (-1.0 if G.t(fmod(self.slot, 2.0)) else 1.0)
		ctx.translate(self.x, (200.0 - (sin((min(1.0, (e / 0.8)) * PI)) * 95.0)))
		ctx.rotate(((d * e) * -9.0))
		ctx.translate((-self.x), -200.0)
	ctx.translate(self.x, (60.0 - (100.0 * S)))
	ctx.scale(S, S)
	ctx.translate((-self.x), 0.0)
	self.drawBody(ctx, t)
	ctx.restore()

func drawName(ctx = null):
	if ((self.wordT <= 0.0) and ((self.state == "waiting") or (self.state == "refusing"))):
		Sprites.Art_text(ctx, self.reg.get("name"), self.x, 241.0, 12.5, (self.reg.get("color") if G.t(self.rude) else ("#ffe45a" if (G.t(self.critic) or (self.hearts == 3.0)) else "#ffffff")), "center", 3.0, 900.0)

func drawSays(ctx = null):
	Talk.drawWord(ctx, self)
	Talk.drawPanel(ctx, self, self.t)
	if ((not G.t(self.says)) or (self.stay <= 0.0)):
		return
	var S = 0.62
	ctx.save()
	ctx.translate(self.x, (60.0 - (100.0 * S)))
	ctx.scale(S, S)
	ctx.translate((-self.x), 0.0)
	if G.t(self.marks):
		Shift.drawMarks(ctx, self)
	else:
		Reviews.drawBubble(ctx, self)
	ctx.restore()

func drawEating(ctx = null, bob = null):
	var e = self.end
	var g = self.got
	var soda = (g.get("id") == "soda")
	var up = max(0.0, sin((((e - 0.12) / 0.32) * PI)))
	var bites = (0.0 if (e < 0.3) else (1.0 if (e < 0.62) else 2.0))
	ctx.save()
	ctx.translate(self.x, (((self.y + 56.0) + bob) - (up * 26.0)))
	if G.t(soda):
		ctx.rotate((-0.35 * up))
	var k = (0.62 if G.t(soda) else G.i([0.62, 0.45, 0.26], bites))
	Sprites.Art_food(ctx, g.get("id"), 0.0, 0.0, k, {"flavor": g.get("flavor"), "tops": g.get("tops")})
	ctx.restore()

func drawBody(ctx = null, t = null):
	var C = CONFIG.COLORS
	var act = self.act
	var hop = (G.i({"cheer": 13.0, "fist": 7.0}, act) if G.t(G.i({"cheer": 13.0, "fist": 7.0}, act)) else 0.0)
	var walk = ((self.state == "leaving") and (self.stay <= 0.0))
	var bob = ((abs(sin((self.t * (13.0 if (act == "fist") else 9.0)))) * (-hop)) if G.t(hop) else ((abs(sin((self.t * 14.0))) * -8.0) if G.t(walk) else (sin((self.t * 3.0)) * 3.0)))
	var mood = (("happy" if ((self.gone_ == "ran") or ((self.state == "refusing") and (act == "hold"))) else "angry") if G.t(self.rude) else (("happy" if (G.t(self.happy) and (not (G.t(self.says) and (self.says.get("stars") < 2.7)))) else ("worried" if G.t(self.happy) else "angry")) if (self.state == "leaving") else ("ok" if (self.frac > 0.5) else ("worried" if (self.frac > 0.2) else "angry"))))
	var sway = ((sin((self.t * 16.0)) * 5.0) if (act == "shrug") else ((sin((self.t * 8.0)) * 2.0) if (act == "wave") else 0.0))
	var dance = Secrets.on("dance")
	var moon = (Eggs.on("ufo") if (not G.t(dance)) else (not G.t(dance)))
	if G.t(moon):
		var q = ((t * 0.9) + (self.slot * 1.7))
		ctx.save()
		ctx.translate(self.x, (self.y + 40.0))
		ctx.rotate((sin(q) * 0.22))
		ctx.translate((-self.x), (((-self.y) - 64.0) - (sin((q * 1.4)) * 22.0)))
	if G.t(dance):
		var q_2 = ((t * 7.0) + (self.slot * 1.3))
		ctx.save()
		ctx.translate((self.x + (sin(q_2) * 16.0)), (self.y + 60.0))
		ctx.rotate((sin(q_2) * 0.16))
		ctx.translate((-self.x), (((-self.y) - 60.0) - (abs(sin(q_2)) * 14.0)))
	Sprites.Art_person(ctx, (self.x + sway), (self.y + bob), self.look, mood, t, act)
	if (G.t(dance) or G.t(moon)):
		ctx.restore()
	if ((act == "hold") and G.t(self.got)):
		self.drawEating(ctx, bob)
	if (G.t(self.critic) and (not G.t(act))):
		Shift.drawNotes(ctx, self.x, (self.y + bob), t)
	if (self.state != "waiting"):
		return
	var n = G.n(self.order)
	var _t2 = func(o, _p1):
		return o.get("tops")
	var step = (82.0 if G.some(self.order, _t2) else 56.0)
	var bw = (40.0 + (n * step))
	var bx = (self.x - (bw / 2.0))
	var by = 112.0
	var top = 98.0
	ctx.save()
	ctx.shadowColor = "rgba(0,0,0,.25)"
	ctx.shadowBlur = 8.0
	ctx.shadowOffsetY = 3.0
	Art.rr(ctx, bx, top, bw, 110.0, 22.0)
	ctx.fillStyle = "#ffffff"
	ctx.fill()
	ctx.restore()
	ctx.beginPath()
	ctx.moveTo((self.x - 12.0), (by + 95.0))
	ctx.lineTo(self.x, (by + 112.0))
	ctx.lineTo((self.x + 12.0), (by + 95.0))
	ctx.fillStyle = "#fff"
	ctx.fill()
	Art.rr(ctx, bx, top, bw, 110.0, 22.0)
	ctx.lineWidth = (6.0 if G.t(self.critic) else 2.5)
	ctx.strokeStyle = ("#ffb81e" if G.t(self.critic) else "#c9a070")
	ctx.stroke()
	var _t4 = func(o_2, i):
		var ix = (((bx + 20.0) + (step / 2.0)) + (i * step))
		var iy = (by + 43.0)
		ctx.globalAlpha = (0.35 if G.t(o_2.get("done")) else 1.0)
		Sprites.Art_food(ctx, o_2.get("id"), ix, (iy - (17.0 if G.t(o_2.get("tops")) else 4.0)), (0.62 if (o_2.get("id") == "soda") else 0.6), {"flavor": o_2.get("flavor"), "tops": o_2.get("tops")})
		if G.t(o_2.get("tops")):
			var _t3 = func(tp, k):
				var tx = (ix + ((k - ((G.n(o_2.get("tops")) - 1.0) / 2.0)) * (22.0 if (G.n(o_2.get("tops")) > 2.0) else 26.0)))
				Art.circle(ctx, tx, (iy + 33.0), 14.5, "#ffdf9e", "#a86a30", 2.0)
				Sprites.Art_topping(ctx, tp, tx, (iy + 33.5), 0.66)
			G.forEach(o_2.get("tops"), _t3)
		ctx.globalAlpha = 1.0
		if G.t(o_2.get("done")):
			Sprites.Art_text(ctx, "✓", ix, iy, 34.0, C.get("green"), "center", 10.0)
	G.forEach(self.order, _t4)
	var f = max(0.0, self.frac)
	GUI.bar(ctx, (self.x - 50.0), (by + 112.0), 110.0, 18.0, f, ("#4cc832" if (f > 0.5) else ("#ffb81e" if (f > 0.2) else "#f0382e")))
	if G.t(self.critic):
		var x = ((self.x - 47.0) + (104.0 * Shift.CRITIC.get("inTime")))
		ctx.fillStyle = "#ffffff"
		ctx.fillRect((x - 3.0), (by + 107.0), 6.0, 28.0)
		ctx.lineWidth = 2.0
		ctx.strokeStyle = GUI.INK
		ctx.strokeRect((x - 3.0), (by + 107.0), 6.0, 28.0)
	var beat = (1.0 + ((0.16 if (f < 0.3) else 0.04) * sin((t * (14.0 if (f < 0.3) else 5.0)))))
	GUI.icon(ctx, ("heart" if (f > 0.2) else "sad"), (self.x - 52.0), (by + 121.0), (17.0 * beat))

