# Made by tools/convert.js from the game code. Change the game there, not here.
class_name CookSlot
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
var st
var def
var flavor
var r
var lid
var byChef
var grab
var held
var flipped
var flipT
var shakeShown
var crispy
var shakeT
var stirShown
var stirred
var stirT
var flipAnim = 0.0

func _init(station = null, x = null, y = null, flavor = null):
	self.st = station
	self.def = station.get("def")
	self.flavor = flavor
	self.x = x
	self.y = y
	self.r = (station.get("def").get("r") if G.t(station.get("def").get("r")) else 50.0)
	self.lid = 0.0
	self.clear()

func clear():
	self.state = "empty"
	self.t = 0.0
	self.byChef = false
	self.grab = false
	self.held = 0.0
	self.flipped = false
	self.flipT = 0.0
	self.shakeShown = false
	self.crispy = false
	self.shakeT = 0.0
	self.stirShown = false
	self.stirred = false
	self.stirT = 0.0

var cookTime:
	get:
		return (0.25 if G.t(Secrets.on("cook")) else (((0.3 if G.t(Secrets.on("chef")) else 1.0) * self.def.get("cookTime")) * G.i(CONFIG.UPGRADES.get("speed").get("mult"), Save.upg("speed"))))

var progress:
	get:
		return (self.t / float(self.cookTime))

var burnTime:
	get:
		return ((self.def.get("burnTime") * CONFIG.diff().get("burn")) * G.i(CONFIG.UPGRADES.get("nonstick").get("mult"), Save.upg("nonstick")))

var warn:
	get:
		return (((self.state == "done") and (not G.eq(self.def.get("burnTime"), INF))) and (self.held > (self.burnTime * 0.55)))

func start(chef = null):
	if chef == null: chef = false
	self.clear()
	self.byChef = chef
	self.state = "cooking"
	Sfx.play(("pour" if ((self.def.get("id") == "drinks") or G.t(self.def.get("wet"))) else ("place" if G.t(self.def.get("smoke")) else ("squish" if (self.def.get("produces") == "icecream") else "sizzle"))))

func update(dt = null, game = null, _p1 = null):
	var d = self.def
	self.shakeT = max(0.0, (self.shakeT - dt))
	if (self.flipAnim > 0.0):
		self.flipAnim -= dt
	if G.t(d.get("smoke")):
		var shut = ((self.state == "cooking") and (not (self.flipAnim > 0.0)))
		if ((not G.t(shut)) and (self.lid >= 1.0)):
			FX.puff(self.x, (d.get("y") + 42.0), "#cfc8c4", 6.0, 13.0, 46.0)
		self.lid = max(0.0, min(1.0, (self.lid + ((5.0 if G.t(shut) else -5.0) * dt))))
	if (self.state == "cooking"):
		if (((d.get("twist") == "flip") and (not G.t(self.flipped))) and (self.progress >= 0.5)):
			self.state = "flip"
			self.flipT = d.get("flipWindow")
			return
		if (d.get("twist") == "shake"):
			self.shakeShown = (((not G.t(self.crispy)) and (self.progress > 0.35)) and (self.progress < 0.75))
		if ((d.get("twist") == "stir") and (not G.t(self.stirred))):
			if ((not G.t(self.stirShown)) and (self.progress >= d.get("stirAt"))):
				self.stirShown = true
				self.stirT = (d.get("stirWindow") * CONFIG.diff().get("burn"))
			if (G.t(self.stirShown) and (G.t(Save.upg("autostir")) or G.t(Secrets.on("self")))):
				self.tap(game)
			if G.t(self.stirShown):
				if (not G.t(Secrets.on("burn"))):
					self.stirT -= dt
				if (self.stirT <= 0.0):
					self.stirShown = false
					self.t = max(0.0, (self.t - (self.cookTime * 0.35)))
					FX.puff(self.x, (self.y - 10.0), "#ffffffaa", 8.0, 10.0, 70.0)
					FX.float_((d.get("overLabel") if G.t(d.get("overLabel")) else "BOILED OVER!"), self.x, (self.y - 60.0), CONFIG.COLORS.get("red"), 20.0)
					Sfx.play("nope")
					game.onBoilOver()
		self.t += dt
		if ((((randf() < (dt * 3.0)) and (d.get("id") != "drinks")) and (not G.t(d.get("smoke")))) and (d.get("produces") != "icecream")):
			FX.puff(self.x, (self.y - 20.0), "#ffffff55", 1.0, 6.0, 30.0)
		if (self.t >= self.cookTime):
			self.state = "done"
			self.held = 0.0
			self.stirShown = false
			Sfx.play("ding")
	else:
		if (self.state == "flip"):
			if (G.t(Save.upg("autoflip")) or G.t(Secrets.on("self"))):
				self.tap(game)
				return
			if ((not G.t(Secrets.on("burn"))) or (self.flipT > (self.def.get("flipWindow") - 0.5))):
				self.flipT -= (dt * (1.0 / float(CONFIG.diff().get("burn"))))
			if (self.flipT <= 0.0):
				self.burn(game)
		else:
			if (self.state == "done"):
				if G.t(self.grab):
					return
				if (not G.t(Secrets.on("burn"))):
					self.held += dt
				if ((G.t(Save.upg("autopeel")) and (d.get("id") != "drinks")) and G.t(game.deliverToPlate(d.get("produces"), {"flavor": self.flavor}))):
					self.clear()
					return
				if ((G.t(self.warn) and (d.get("produces") != "icecream")) and (randf() < (dt * 8.0))):
					FX.puff(self.x, (self.y - 20.0), "#cfcfcf", 1.0, 9.0, 50.0)
				if (self.held >= self.burnTime):
					self.burn(game)
			else:
				if (self.state == "burnt"):
					if ((CONFIG.ruinKind() == "burn") and (randf() < (dt * 6.0))):
						FX.puff(self.x, (self.y - 20.0), "#2b2b2b", 1.0, 12.0, 45.0)

func burn(game = null):
	self.state = "burnt"
	if (CONFIG.ruinKind() == "burn"):
		Sfx.play("burn")
	else:
		Sfx.play("squish", 0.6)
	FX.burnHit()
	game.onBurn(self)

func tap(game = null, _p1 = null, _p2 = null, _p3 = null):
	var _t4 = self.state
	if _t4 == "empty":
		self.start()
	elif _t4 == "flip":
		self.flipAnim = (0.6 if G.t(self.def.get("smoke")) else 0.35)
		self.flipped = true
		self.state = "cooking"
		Sfx.play("flip")
		FX.float_((self.def.get("flipLabel") if G.t(self.def.get("flipLabel")) else "FLIP!"), self.x, (self.y - 50.0), CONFIG.COLORS.get("cyan"), 26.0)
	elif _t4 == "cooking":
		if G.t(self.stirShown):
			self.stirred = true
			self.stirShown = false
			Sfx.play("flip")
			FX.float_((self.def.get("stirred") if G.t(self.def.get("stirred")) else "STIRRED!"), self.x, (self.y - 50.0), CONFIG.COLORS.get("pink"), 22.0)
		else:
			if G.t(self.shakeShown):
				self.crispy = true
				self.shakeShown = false
				self.shakeT = 0.4
				Sfx.play("flip")
				FX.float_("CRISPY!", self.x, (self.y - 50.0), CONFIG.COLORS.get("yellow"), 24.0)
	elif _t4 == "burnt":
		game.trashFly(self.x, self.y, self.def.get("produces"))
		self.clear()

func empty():
	self.clear()
	if ((self.def.get("twist") == "autorefill") and (Save.upg("refill") > 0.0)):
		self.start()

func draw(ctx = null, t = null, _p1 = null):
	var C = CONFIG.COLORS
	var d = self.def
	var shakeX = ((sin((t * 80.0)) * 5.0) if (self.shakeT > 0.0) else 0.0)
	var hot = (self.state != "empty")
	var base = (d.get("base") if G.t(d.get("base")) else d.get("id"))
	if (d.get("id") != "drinks"):
		ctx.save()
		ctx.fillStyle = "rgba(0,0,0,.3)"
		ctx.beginPath()
		ctx.ellipse((self.x + 4.0), ((self.y + self.r) + 2.0), (self.r + 6.0), 9.0, 0.0, 0.0, 7.0)
		ctx.fill()
		ctx.restore()
	if (base == "oven"):
		Art.rr(ctx, (self.x - 54.0), (self.y - 56.0), 108.0, 108.0, 16.0)
		ctx.fillStyle = SkinArt.lin(ctx, 0.0, (self.y - 56.0), 0.0, (self.y + 52.0), [[0.0, "#c8603a"], [1.0, "#8a3a1e"]])
		ctx.fill()
		ctx.lineWidth = 2.5
		ctx.strokeStyle = "#4a1a0a"
		ctx.stroke()
		ctx.strokeStyle = "rgba(60,20,8,.45)"
		ctx.lineWidth = 1.5
		var yy = (self.y - 44.0)
		while (yy < (self.y + 50.0)):
			ctx.beginPath()
			ctx.moveTo((self.x - 52.0), yy)
			ctx.lineTo((self.x + 52.0), yy)
			ctx.stroke()
			# next
			yy += 14.0
		ctx.beginPath()
		ctx.moveTo((self.x - 44.0), (self.y + 44.0))
		ctx.lineTo((self.x - 44.0), (self.y - 8.0))
		ctx.arc(self.x, (self.y - 8.0), 44.0, PI, 0.0)
		ctx.lineTo((self.x + 44.0), (self.y + 44.0))
		ctx.closePath()
		var glow = ((0.75 + (0.25 * sin((t * 8.0)))) if G.t(hot) else 0.3)
		ctx.fillStyle = SkinArt.rad(ctx, self.x, (self.y + 30.0), 70.0, [[0.0, ("rgba(255,200,80," + G.s(glow) + ")")], [0.5, ("rgba(220,80,20," + G.s(glow) + ")")], [1.0, "#2a0e06"]])
		ctx.fill()
		ctx.lineWidth = 3.0
		ctx.strokeStyle = "#3a1206"
		ctx.stroke()
		if G.t(hot):
			for i in range(0, G.up(3.0)):
				Art.circle(ctx, ((self.x - 20.0) + (i * 20.0)), ((self.y + 38.0) - fmod(((t * 40.0) + (i * 9.0)), 14.0)), 5.0, "rgba(255,170,40,.8)")
	else:
		if (base == "grill"):
			Art.rr(ctx, (self.x - 56.0), (self.y - 52.0), 112.0, 104.0, 14.0)
			ctx.fillStyle = SkinArt.lin(ctx, 0.0, (self.y - 52.0), 0.0, (self.y + 52.0), [[0.0, "#4a4f58"], [1.0, "#22252b"]])
			ctx.fill()
			ctx.lineWidth = 2.5
			ctx.strokeStyle = "#15171b"
			ctx.stroke()
			ctx.lineWidth = 4.0
			var i_2 = -3.0
			while (i_2 <= 3.0):
				ctx.strokeStyle = (("rgba(255," + G.s((120.0 + (40.0 * sin(((t * 6.0) + i_2))))) + ",40,.55)") if G.t(hot) else "rgba(255,255,255,.12)")
				ctx.beginPath()
				ctx.moveTo((self.x - 48.0), (self.y + (i_2 * 13.0)))
				ctx.lineTo((self.x + 48.0), (self.y + (i_2 * 13.0)))
				ctx.stroke()
				# next
				i_2 += 1.0
		else:
			if (base == "fryer"):
				Art.rr(ctx, (self.x - 54.0), (self.y - 46.0), 108.0, 92.0, 12.0)
				ctx.fillStyle = SkinArt.lin(ctx, 0.0, (self.y - 46.0), 0.0, (self.y + 46.0), [[0.0, "#dfe5ec"], [1.0, "#7d8898"]])
				ctx.fill()
				ctx.lineWidth = 2.5
				ctx.strokeStyle = "#4a5464"
				ctx.stroke()
				Art.rr(ctx, (self.x - 46.0), (self.y - 36.0), 92.0, 72.0, 8.0)
				ctx.fillStyle = SkinArt.lin(ctx, 0.0, (self.y - 36.0), 0.0, (self.y + 36.0), [[0.0, ("#ffcf4a" if G.t(hot) else "#e8c46a")], [1.0, ("#d98a00" if G.t(hot) else "#a8862a")]])
				ctx.fill()
				if G.t(hot):
					for i_3 in range(0, G.up(5.0)):
						Art.circle(ctx, ((self.x - 34.0) + fmod(((i_3 * 23.0) + (t * 40.0)), 68.0)), ((self.y + 26.0) - fmod(((t * 30.0) + (i_3 * 13.0)), 50.0)), 3.0, "rgba(255,255,255,.6)")
				ctx.strokeStyle = "#3a3f48"
				ctx.lineWidth = 4.0
				ctx.beginPath()
				ctx.moveTo(self.x, (self.y - 36.0))
				ctx.lineTo(self.x, (self.y - 54.0))
				ctx.stroke()
			else:
				if ((base == "pot") or (base == "ramen")):
					ctx.beginPath()
					ctx.arc(self.x, self.y, (self.r + 4.0), 0.0, (PI * 2.0))
					ctx.fillStyle = SkinArt.rad(ctx, self.x, self.y, (self.r + 6.0), [[0.0, "#9aa6b4"], [0.8, "#e8eef4"], [1.0, "#6a7684"]])
					ctx.fill()
					ctx.lineWidth = 2.5
					ctx.strokeStyle = "#4a5464"
					ctx.stroke()
					var liquid = ("#7fb0d0" if (self.state == "empty") else ("#c8b88a" if (self.state == "burnt") else Art.lerpColor("#8fd0ff", "#f0a040", min(1.0, self.progress))))
					Art.circle(ctx, self.x, self.y, (self.r - 5.0), liquid)
					for sx in [-1.0, 1.0]:
						Art.rr(ctx, ((self.x + (sx * (self.r + 2.0))) - 8.0), (self.y - 5.0), 16.0, 10.0, 5.0)
						ctx.fillStyle = "#5a6474"
						ctx.fill()
				else:
					Art.rr(ctx, (self.x - 24.0), (self.y - 70.0), 48.0, 28.0, 10.0)
					ctx.fillStyle = SkinArt.lin(ctx, (self.x - 24.0), 0.0, (self.x + 24.0), 0.0, [[0.0, "#b0101a"], [0.35, "#ff4a4a"], [1.0, "#8a0a12"]])
					ctx.fill()
					ctx.lineWidth = 2.0
					ctx.strokeStyle = "#5a0a0a"
					ctx.stroke()
					if (G.t(CONFIG.customOrders()) and G.t(self.flavor)):
						var f = G.i(CONFIG.FLAVORS, self.flavor)
						Art.circle(ctx, self.x, (self.y - 56.0), 9.0, f.get("color"), "#ffffff", 2.0)
					else:
						Art.circle(ctx, (self.x - 10.0), (self.y - 64.0), 4.0, "rgba(255,255,255,.7)")
					ctx.fillStyle = "#3a3f48"
					ctx.fillRect((self.x - 5.0), (self.y - 44.0), 10.0, 10.0)
					Art.rr(ctx, (self.x - 30.0), (self.y + 34.0), 60.0, 9.0, 4.0)
					ctx.fillStyle = SkinArt.lin(ctx, 0.0, (self.y + 34.0), 0.0, (self.y + 43.0), [[0.0, "#e8eef4"], [1.0, "#7d8898"]])
					ctx.fill()
	var fx = (self.x + shakeX)
	if (self.state == "empty"):
		Sprites.Art_text(ctx, ("POUR" if (d.get("id") == "drinks") else (d.get("startLabel") if G.t(d.get("startLabel")) else "TAP")), self.x, self.y, 18.0, ("#ffffff88" if (base == "grill") else "#00000066"))
		return
	if G.t(self.grab):
		return
	var burnt = (self.state == "burnt")
	if (d.get("produces") == "patty"):
		Sprites.Art_food(ctx, "patty", fx, self.y, 1.0, {"cook": min(1.0, self.progress), "burnt": burnt})
	if (d.get("produces") == "fries"):
		Sprites.Art_food(ctx, "fries", fx, (self.y + 10.0), 0.9, {"cook": min(1.0, self.progress), "burnt": burnt, "basket": true})
	if (d.get("produces") == "soda"):
		Sprites.Art_food(ctx, "soda", fx, self.y, 0.62, {"fill": (self.progress if (self.state == "cooking") else 1.0), "flavor": self.flavor})
	if (not G.includes(["patty", "fries", "soda", "ramen"], d.get("produces"))):
		var c = (min(1.0, self.progress) if (self.state == "cooking") else 1.0)
		if ((self.state != "cooking") or (c > 0.15)):
			ctx.save()
			ctx.globalAlpha = (0.45 + (0.55 * c))
			Sprites.Art_food(ctx, d.get("produces"), fx, (self.y + (6.0 if (base == "fryer") else 0.0)), (0.75 if (base == "pot") else 0.85), {"cook": c, "burnt": burnt, "basket": (base == "fryer")})
			ctx.restore()
		if (((base == "pot") and (self.state == "cooking")) and (randf() < (18.0 * FX.live))):
			FX.puff(self.x, (self.y - 10.0), "#ffffff40", 1.0, 5.0, 40.0)
	if (d.get("produces") == "ramen"):
		if (self.state == "done"):
			Sprites.Art_food(ctx, "ramen", fx, self.y, 0.75)
		else:
			if ((self.progress > 0.25) or G.t(burnt)):
				SkinArt.Art_noodles(ctx, fx, self.y, (self.r - 12.0), burnt)
		if ((self.state == "cooking") and (randf() < (18.0 * FX.live))):
			FX.puff(self.x, (self.y - 10.0), "#ffffff40", 1.0, 5.0, 40.0)
	if (self.state == "cooking"):
		Art.ring(ctx, self.x, self.y, (self.r + 6.0), self.progress, C.get("green"))
	if (self.state == "flip"):
		Art.ring(ctx, self.x, self.y, (self.r + 6.0), (self.flipT / float(d.get("flipWindow"))), C.get("cyan"))
		var pulse = (1.0 + (sin((t * 14.0)) * 0.08))
		ctx.save()
		ctx.translate(self.x, (self.y - 66.0))
		ctx.scale(pulse, pulse)
		Art.panel(ctx, -42.0, -18.0, 84.0, 36.0, 18.0, C.get("cyan"), C.get("white"), 16.0)
		Sprites.Art_text(ctx, (d.get("flipLabel") if G.t(d.get("flipLabel")) else "FLIP!"), 0.0, 1.0, 22.0, C.get("ink"))
		ctx.restore()
	if G.t(self.stirShown):
		var pulse_2 = (1.0 + (sin((t * 14.0)) * 0.08))
		ctx.save()
		ctx.translate(self.x, (self.y - 58.0))
		ctx.scale(pulse_2, pulse_2)
		Art.panel(ctx, -40.0, -17.0, 80.0, 34.0, 17.0, C.get("pink"), C.get("white"), 16.0)
		Sprites.Art_text(ctx, (d.get("stirLabel") if G.t(d.get("stirLabel")) else "STIR!"), 0.0, 1.0, 20.0, C.get("ink"))
		ctx.restore()
		Art.ring(ctx, self.x, self.y, (self.r + 10.0), (self.stirT / float((d.get("stirWindow") * CONFIG.diff().get("burn")))), C.get("pink"))
	if G.t(self.shakeShown):
		ctx.save()
		ctx.translate(self.x, (self.y - 66.0))
		ctx.rotate((sin((t * 20.0)) * 0.1))
		Art.panel(ctx, -48.0, -18.0, 96.0, 36.0, 18.0, C.get("yellow"), C.get("white"), 16.0)
		Sprites.Art_text(ctx, "SHAKE!", 0.0, 1.0, 20.0, C.get("ink"))
		ctx.restore()
	if (self.state == "done"):
		var left = (1.0 if G.eq(d.get("burnTime"), INF) else (1.0 - (self.held / float(self.burnTime))))
		if (not G.eq(d.get("burnTime"), INF)):
			Art.ring(ctx, self.x, self.y, (self.r + 6.0), left, (C.get("red") if G.t(self.warn) else C.get("yellow")))
		Sprites.Art_text(ctx, "✓", (self.x + (self.r * 0.75)), (self.y - (self.r * 0.8)), 26.0, C.get("green"), "center", 12.0)
	if G.t(burnt):
		Sprites.Art_text(ctx, (d.get("burntLabel") if G.t(d.get("burntLabel")) else "BURNT"), self.x, ((self.y + self.r) - 8.0), 17.0, C.get("red"), "center", 10.0)

func hit(x = null, y = null):
	return (sqrt((x - self.x) * (x - self.x) + (y - self.y) * (y - self.y)) < (self.r + 14.0))

func drawArt(ctx = null, t = null):
	var C = CONFIG.COLORS
	var d = self.def
	var shop = Save.data.get("shop")
	var base = (d.get("base") if G.t(d.get("base")) else d.get("id"))
	var drinks = (d.get("id") == "drinks")
	var sx = ((sin((t * 80.0)) * 5.0) if (self.shakeT > 0.0) else 0.0)
	var x = (self.x + sx)
	var y = self.y
	var burnt = (self.state == "burnt")
	var cooking = ((self.state == "cooking") or (self.state == "flip"))
	var hot = (G.includes(["grill", "oven", "pot"], base) or (not (not G.t(d.get("stirWindow")))))
	var _t1 = func(s = null, yy = null, size = null, col = null):
		return Sprites.Art_text(ctx, s, self.x, yy, size, col, "center", 6.0, 900.0)
	var word = _t1
	if (self.state == "empty"):
		self.lid = 0.0
		ctx.globalAlpha = (0.6 + (0.25 * sin(((t * 3.0) + self.x))))
		word.call(("POUR" if G.t(drinks) else (d.get("startLabel") if G.t(d.get("startLabel")) else "TAP")), (y + (-4.0 if G.t(drinks) else 4.0)), (14.0 if G.t(drinks) else 19.0), "#ffffff")
		ctx.globalAlpha = 1.0
		return
	if G.t(self.grab):
		return
	if G.t(drinks):
		Sprites.Art_food(ctx, "soda", x, (y - 18.0), 0.72, {"fill": (self.progress if (self.state == "cooking") else 1.0), "flavor": self.flavor})
	else:
		var c = (1.0 if ((self.state == "done") or G.t(burnt)) else min(1.0, self.progress))
		var gy = ((y + 4.0) - (G.i(Sprites.LIFT, shop) if G.i(Sprites.LIFT, shop) != null else 15.0))
		if ((G.t(hot) and G.t(cooking)) and (base != "pot")):
			var g = (0.32 + (0.12 * sin(((t * 9.0) + self.x))))
			var r = SkinArt.rad(ctx, 0.0, 0.0, 1.0, [[0.0, ("rgba(255,190,60," + G.s(g) + ")")], [0.6, ("rgba(255,110,20," + G.s((g * 0.7)) + ")")], [1.0, "rgba(255,80,0,0)"]])
			ctx.save()
			ctx.globalCompositeOperation = "lighter"
			ctx.translate(self.x, gy)
			ctx.scale(58.0, 40.0)
			ctx.fillStyle = r
			ctx.beginPath()
			ctx.arc(0.0, 0.0, 1.0, 0.0, 7.0)
			ctx.fill()
			ctx.restore()
		var bubble = ((sin(((t * 10.0) + self.x)) * 0.8) if G.t(cooking) else 0.0)
		var hop = ((sin(((1.0 - (self.flipAnim / 0.35)) * PI)) * 22.0) if ((self.flipAnim > 0.0) and (not G.t(d.get("smoke")))) else 0.0)
		Sprites.cell(ctx, shop, 8.0, x, ((gy + bubble) - hop), 1.0, burnt)
		if (c > 0.0):
			ctx.save()
			ctx.globalAlpha *= c
			Sprites.cell(ctx, shop, 9.0, x, ((gy + bubble) - hop), 1.0, burnt)
			ctx.restore()
		if G.t(d.get("smoke")):
			if (self.flipAnim > 0.0):
				Sprites.brush(ctx, self.x, gy, (1.0 - (self.flipAnim / 0.6)))
			Sprites.smoker(ctx, self, t, c)
		if (((shop != "icecream") and (not (G.t(d.get("smoke")) and G.t(cooking)))) and (randf() < ((8.0 if G.t(cooking) else (12.0 if G.t(burnt) else 2.4)) * FX.live))):
			FX.puff(self.x, (gy - 14.0), ("#4a4038" if (G.t(burnt) and (CONFIG.ruinKind() == "burn")) else "#ffffff"), 1.0, (9.0 if G.t(burnt) else 6.0), 34.0)
	var _t3 = func(p = null, col_2 = null, r_2 = null):
		if r_2 == null: r_2 = self.r
		var _t2 = func():
			return Art.ring(ctx, self.x, (y - (8.0 if G.t(drinks) else 6.0)), r_2, p, col_2)
		return CONFIG.keep(ctx, self.x, y, _t2)
	var ring = _t3
	var _t5 = func(s_2 = null, col_3 = null):
		var _t4 = func():
			var k = (1.0 + (sin((t * 14.0)) * 0.08))
			ctx.save()
			ctx.translate(self.x, (y - 58.0))
			ctx.scale(k, k)
			GUI.Art_button(ctx, -46.0, -18.0, 92.0, 36.0, s_2, 21.0, col_3)
			ctx.restore()
		CONFIG.keep(ctx, self.x, y, _t4)
	var prompt = _t5
	if (self.state == "cooking"):
		ring.call(self.progress, C.get("green"))
	if (self.state == "flip"):
		ring.call((self.flipT / float(d.get("flipWindow"))), C.get("cyan"))
		prompt.call((d.get("flipLabel") if G.t(d.get("flipLabel")) else "FLIP!"), "#22b8ff")
	if G.t(self.stirShown):
		ring.call((self.stirT / float((d.get("stirWindow") * CONFIG.diff().get("burn")))), C.get("pink"), (self.r + 6.0))
		prompt.call((d.get("stirLabel") if G.t(d.get("stirLabel")) else "STIR!"), "#ff4f9a")
	if (self.state == "done"):
		if (not G.eq(d.get("burnTime"), INF)):
			ring.call((1.0 - (self.held / float(self.burnTime))), (C.get("red") if G.t(self.warn) else C.get("yellow")))
		var bx = (self.x + (self.r * 0.75))
		var by = (y - (self.r * 0.8))
		Art.circle(ctx, bx, by, 12.0, "#3ac53a", "#ffffff", 2.5)
		Sprites.Art_text(ctx, "✓", bx, (by + 1.0), 16.0, "#ffffff")
	if G.t(burnt):
		word.call((d.get("burntLabel") if G.t(d.get("burntLabel")) else "BURNT"), ((y + self.r) - 20.0), 18.0, "#ff5a4a")

