# Made by tools/convert.js from the game code. Change the game there, not here.
class_name Plate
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
var width
var height
var active
var no
var patience
var maxPatience
var introT
var t
var customers
var shown
var halfW
var dish
var pop
var wiggle

func _init(x = null, y = null, halfW = null):
	if halfW == null: halfW = 58.0
	self.x = x
	self.y = y
	self.halfW = halfW
	self.dish = null
	self.pop = 0.0
	self.wiggle = 0.0

var ready:
	get:
		return (((self.dish.get("id") != "burger") if (self.dish.get("id") != "burger") else self.dish.get("patty")) if G.t(self.dish) else self.dish)

func takes(item = null):
	var d = self.dish
	if (G.t(d) and G.t(d.get("grab"))):
		return false
	if G.includes(CONFIG.TOPPINGS, item):
		return (not (not ((G.t(d) and G.t(d.get("tops"))) and (not G.includes(d.get("tops"), item)))))
	if (item == "patty"):
		return (not (not ((G.t(d) and (d.get("id") == "burger")) and (not G.t(d.get("patty"))))))
	return (not G.t(d))

func accept(item = null, opts = null):
	if (not G.t(self.takes(item))):
		return false
	if G.includes(CONFIG.TOPPINGS, item):
		if ((G.t(self.dish) and G.t(self.dish.get("tops"))) and (not G.includes(self.dish.get("tops"), item))):
			self.dish.get("tops").append(item)
			self.pop = 1.0
			return true
		return false
	if (item == "patty"):
		if ((G.t(self.dish) and (self.dish.get("id") == "burger")) and (not G.t(self.dish.get("patty")))):
			G.o_assign(self.dish, {"patty": true, "age": 0.0, "kept": (not (not G.t(opts.get("kept")))), "again": (not (not G.t(opts.get("again"))))})
			self.pop = 1.0
			return true
		return false
	if G.t(self.dish):
		return false
	if (item == "bun"):
		self.dish = {"id": "burger", "patty": false, "tops": ([] if G.t(CONFIG.customOrders()) else null)}
	else:
		self.dish = {"id": item, "crispy": (not (not G.t(opts.get("crispy")))), "tops": ([] if (G.t(CONFIG.customOrders()) and G.eq(item, CONFIG.shop().get("main"))) else null)}
	G.o_assign(self.dish, {"age": 0.0, "kept": (not (not G.t(opts.get("kept")))), "again": (not (not G.t(opts.get("again")))), "grab": false})
	self.pop = 1.0
	return true

var old:
	get:
		return ((self.dish.get("age") >= Reviews.COLD) if (G.t(self.ready) and (self.dish.get("id") != "soda")) else ((self.dish.get("id") != "soda") if G.t(self.ready) else self.ready))

func update(dt = null, _p1 = null, _p2 = null):
	if G.t(self.ready):
		self.dish.age += dt
		if (((Reviews.quality(self.dish.get("id"), self.dish) == 0.5) and (not G.t(CONFIG.servedCold()))) and (randf() < (dt * 4.0))):
			FX.puff((self.x + ((randf() - 0.5) * 30.0)), (self.y - 12.0), "#ffffff", 1.0, 5.0, 30.0)
	self.pop = max(0.0, (self.pop - (dt * 4.0)))
	self.wiggle = max(0.0, (self.wiggle - (dt * 3.0)))

func draw(ctx = null, t = null, game = null):
	var C = CONFIG.COLORS
	var x = (self.x + ((sin((t * 60.0)) * 6.0) * self.wiggle))
	var k = min(1.0, (self.halfW / 52.0))
	ctx.save()
	ctx.translate(x, (self.y + 26.0))
	ctx.scale(k, k)
	Sprites.Art_plate(ctx, 0.0, 0.0, null)
	ctx.restore()
	if ((not G.t(self.dish)) or G.t(self.dish.get("grab"))):
		return
	var s = ((1.0 + (self.pop * 0.2)) * k)
	if (self.dish.get("id") == "burger"):
		Sprites.Art_food(ctx, "burger", x, self.y, (s * 0.95), {"patty": self.dish.get("patty"), "tops": self.dish.get("tops")})
	else:
		Sprites.Art_food(ctx, self.dish.get("id"), x, self.y, (s * 0.85), {"crispy": self.dish.get("crispy"), "tops": self.dish.get("tops")})
	if G.t(self.ready):
		ctx.globalAlpha = (0.6 + (0.4 * sin((t * 6.0))))
		if G.t(Sprites.tag):
			Sprites.tag(ctx, (("NOT FRESH" if G.t(CONFIG.servedCold()) else "COLD") if G.t(self.old) else "READY"), x, (self.y + 48.0), ("#2aa8f0" if G.t(self.old) else "#3ab53a"), true)
		else:
			Sprites.Art_text(ctx, "READY", x, (self.y + 56.0), 14.0, "#1f8a3a", "center", 0.0)
		ctx.globalAlpha = 1.0

func hit(x = null, y = null):
	return (((abs((x - self.x)) < self.halfW) and (y > (self.y - 60.0))) and (y < (self.y + 50.0)))

