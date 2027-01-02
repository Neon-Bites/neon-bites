# Made by tools/convert.js from the game code. Change the game there, not here.
class_name Gull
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
var side
var plate
var dir
var vy
var vx
var loot

func _init(plate = null):
	self.side = (1.0 if (plate.get("x") < (CONFIG.W / 2.0)) else -1.0)
	self.x = (((CONFIG.W + 60.0) + CONFIG.VIEW.get("x")) if (self.side > 0.0) else (-60.0 - CONFIG.VIEW.get("x")))
	self.sx = self.x
	self.y = 110.0
	self.sy = self.y
	self.plate = plate
	self.t = 0.0
	self.state = "in"
	self.dir = (-self.side)

static func food(p = null, _p1 = null, _p2 = null, _p3 = null, _p4 = null, _p5 = null):
	return ((not G.t(p.get("dish").get("grab"))) if (G.t(p.get("dish")) and (p.get("dish").get("patty") != false)) else ((p.get("dish").get("patty") != false) if G.t(p.get("dish")) else p.get("dish")))

func hit(x = null, y = null):
	return ((self.state == "in") and (sqrt((x - self.x) * (x - self.x) + (y - self.y) * (y - self.y)) < 46.0))

func shoo(game = null):
	Awards.add("gulls")
	if (Awards.stat("gulls") >= Secrets.GULLS):
		Secrets.clue("BIRDBRAIN")
	self.state = "out"
	self.vy = -260.0
	self.vx = (self.dir * -330.0)
	self.dir *= -1.0
	var r = (CONFIG.GULL.get("reward") * (3.0 if (game.get("twist") == "gulls") else 1.0))
	game.earned += r
	Save.data.coins += r
	Save.write()
	Sfx.play("gull")
	FX.puff(self.x, self.y, "#ffffff", 6.0, 6.0, 30.0)
	FX.coins(self.x, self.y, 80.0, 27.0, 2.0)
	FX.float_(("SHOO! +" + G.s(CONFIG.CURRENCY) + G.s(r)), self.x, (self.y - 30.0), "#5dff8a", 26.0)

func update(dt = null, game = null, _p1 = null):
	self.t += dt
	if (self.state == "out"):
		self.x += (self.vx * dt)
		self.y += (self.vy * dt)
		return
	if ((not G.t(Gull.food(self.plate))) and (game.get("twist") != "gulls")):
		var p = G.find(game.get("plates"), func(_p0, _p1): return Gull.food(_p0))
		if (not G.t(p)):
			self.state = "out"
			self.vx = (self.dir * 260.0)
			self.vy = -200.0
			return
		self.plate = p
	var k = min(1.0, (self.t / float(CONFIG.GULL.get("flight"))))
	var tx = self.plate.get("x")
	var ty = (self.plate.get("y") - 34.0)
	self.x = (self.sx + ((tx - self.sx) * min(1.0, (k * 1.25))))
	self.y = ((self.sy + ((ty - self.sy) * max(0.0, ((k - 0.55) / 0.45)))) + (sin((self.t * 4.0)) * 7.0))
	if (k >= 1.0):
		self.state = "out"
		self.vx = (self.dir * 300.0)
		self.vy = -230.0
		if (not G.t(Gull.food(self.plate))):
			return
		self.loot = self.plate.get("dish")
		self.plate.dish = null
		Sfx.play("gull")
		FX.float_("STOLEN!", tx, (ty - 20.0), "#ff5a4a", 28.0)
		game.stolen += 1.0

var gone:
	get:
		return ((self.state == "out") and (((self.y < (-80.0 - CONFIG.VIEW.get("y"))) or (self.x < (-120.0 - CONFIG.VIEW.get("x")))) or (self.x > ((CONFIG.W + 120.0) + CONFIG.VIEW.get("x")))))

func draw(ctx = null, t = null, _p1 = null):
	var I = GUI.INK
	var flap = sin((self.t * (13.0 if (self.state == "in") else 22.0)))
	var _t2 = func(f = null, w = null):
		if w == null: w = 3.0
		ctx.lineWidth = w
		ctx.strokeStyle = I
		ctx.stroke()
		ctx.fillStyle = f
		ctx.fill()
	var S_2 = _t2
	ctx.save()
	ctx.translate(self.x, self.y)
	ctx.lineCap = "round"
	ctx.lineJoin = ctx.lineCap
	if G.t(self.loot):
		Sprites.Art_food(ctx, self.loot.get("id"), 0.0, 30.0, 0.6, {"tops": self.loot.get("tops")})
	ctx.scale(self.dir, 1.0)
	ctx.rotate((0.08 if (self.state == "in") else -0.25))
	var _t3 = func(x = null, far = null):
		ctx.save()
		ctx.translate(x, -6.0)
		ctx.rotate((-0.25 - (flap * 0.75)))
		ctx.beginPath()
		ctx.moveTo(-12.0, 4.0)
		ctx.quadraticCurveTo(-26.0, -26.0, -40.0, -40.0)
		ctx.quadraticCurveTo(-4.0, -40.0, 13.0, 2.0)
		ctx.closePath()
		S_2.call(("#a9b4c4" if G.t(far) else "#cfd8e4"))
		ctx.beginPath()
		ctx.moveTo(-40.0, -40.0)
		ctx.lineTo(-27.0, -26.0)
		ctx.lineTo(-22.0, -38.5)
		ctx.closePath()
		ctx.fillStyle = "#3a4252"
		ctx.fill()
		ctx.restore()
	var wing = _t3
	wing.call(6.0, true)
	ctx.beginPath()
	ctx.moveTo(-22.0, 2.0)
	ctx.lineTo(-42.0, -4.0)
	ctx.lineTo(-40.0, 8.0)
	ctx.closePath()
	S_2.call("#e8eef6")
	ctx.beginPath()
	ctx.ellipse(0.0, 3.0, 27.0, 15.0, 0.0, 0.0, 7.0)
	S_2.call("#ffffff")
	ctx.beginPath()
	ctx.arc(24.0, -9.0, 13.0, 0.0, 7.0)
	S_2.call("#ffffff")
	ctx.beginPath()
	ctx.ellipse(13.0, -1.0, 11.0, 9.0, 0.0, 0.0, 7.0)
	ctx.fillStyle = "#ffffff"
	ctx.fill()
	ctx.beginPath()
	ctx.moveTo(34.0, -13.0)
	ctx.quadraticCurveTo(52.0, -10.0, 51.0, 1.0)
	ctx.quadraticCurveTo(42.0, -3.0, 34.0, -4.0)
	ctx.closePath()
	S_2.call("#ffa51e")
	ctx.fillStyle = I
	ctx.beginPath()
	ctx.arc(27.0, -11.0, 3.2, 0.0, 7.0)
	ctx.fill()
	ctx.fillStyle = "#ffffff"
	ctx.beginPath()
	ctx.arc(28.0, -12.0, 1.1, 0.0, 7.0)
	ctx.fill()
	ctx.beginPath()
	ctx.moveTo(20.0, -18.0)
	ctx.lineTo(31.0, -14.5)
	ctx.lineWidth = 3.0
	ctx.strokeStyle = I
	ctx.stroke()
	ctx.beginPath()
	ctx.ellipse(-2.0, 9.0, 18.0, 5.0, 0.0, 0.0, 7.0)
	ctx.fillStyle = "rgba(150,170,200,.35)"
	ctx.fill()
	wing.call(-3.0)
	ctx.restore()
	if (self.state == "in"):
		var q = (1.0 + (0.08 * sin((t * 10.0))))
		ctx.save()
		ctx.translate(self.x, (self.y - 50.0))
		ctx.scale(q, q)
		Art.rr(ctx, -34.0, -12.0, 68.0, 24.0, 12.0)
		ctx.fillStyle = GUI.gloss(ctx, "#f0302a", -12.0, 24.0)
		ctx.fill()
		ctx.lineWidth = 3.0
		ctx.strokeStyle = I
		ctx.stroke()
		Sprites.Art_text(ctx, "TAP ME!", 0.0, 0.5, 15.0, "#ffffff", "center", 3.0, 900.0)
		ctx.restore()

