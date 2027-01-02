# Made by tools/convert.js from the game code. Change the game there, not here.
class_name Warmer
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
var w
var h
var items
var spots
var wiggle

func _init(x = null):
	self.x = x
	self.y = 262.0
	self.w = 140.0
	self.h = 114.0
	self.items = [null, null, null]
	var _t1 = func(_u, i):
		return {"x": ((self.x + 24.0) + (i * 46.0)), "y": (self.y + 70.0)}
	self.spots = G.map(self.items, _t1)
	self.wiggle = 0.0

func add(item = null, opts = null, _p1 = null):
	var i = G.indexOf(self.items, null)
	if (i < 0.0):
		self.wiggle = 1.0
		return false
	G.si(self.items, i, {"item": item, "opts": G.merged([opts]), "grab": false})
	self.set_(i, "hot", (CONFIG.WARMER.get("fresh") * self.keep))
	return true

var keep:
	get:
		return (G.i(CONFIG.UPGRADES.get("keepwarm").get("mult"), Save.upg("keepwarm")) * (CONFIG.WARMER.get("box") if G.t(CONFIG.coldBox()) else 1.0))

func set_(i = null, state = null, secs = null):
	G.o_assign(G.i(self.items, i), {"state": state, "t": secs, "max": secs})

func reheat(i = null):
	G.i(self.items, i).reheated = true
	self.set_(i, "reheating", CONFIG.WARMER.get("reheat"))

func spotAt(x = null, y = null):
	var _t1 = func(s, i):
		return ((abs((y - s.get("y"))) < 50.0) if (G.t(G.i(self.items, i)) and (abs((x - s.get("x"))) < 23.0)) else ((abs((x - s.get("x"))) < 23.0) if G.t(G.i(self.items, i)) else G.i(self.items, i)))
	return G.findIndex(self.spots, _t1)

func hit(x = null, y = null):
	return ((((x > self.x) and (x < (self.x + self.w))) and (y > self.y)) and (y < (self.y + self.h)))

func update(dt = null, game = null, _p1 = null):
	self.wiggle = max(0.0, (self.wiggle - (dt * 3.0)))
	var _t3 = func(e, i):
		if ((not G.t(e)) or ((e.get("state") == "hot") and G.t(Secrets.on("warm")))):
			return
		e.t -= dt
		if (e.get("t") > 0.0):
			return
		var s = G.i(self.spots, i)
		var W = CONFIG.WARMER
		var _t2 = func(w = null, c = null):
			return FX.float_(w, s.get("x"), (self.y + 14.0), c, 18.0)
		var word = _t2
		if (e.get("state") == "reheating"):
			self.set_(i, "hot", (W.get("again") * self.keep))
			Sfx.play("ding")
			word.call("READY!", "#ff9a1a")
		else:
			if ((e.get("state") == "hot") and (not G.t(e.get("reheated")))):
				self.set_(i, "cold", W.get("cold"))
				Sfx.play("cold")
			else:
				if (e.get("state") != "ruined"):
					self.set_(i, "ruined", (0.9 if G.t(Save.upg("autobin")) else INF))
					game.wasted += 1.0
					if (CONFIG.ruinKind() == "burn"):
						Sfx.play("burn")
					else:
						Sfx.play("squish", 0.6)
					word.call("RUINED!", "#ff5a4a")
				else:
					G.si(self.items, i, null)
					game.trashFly(s.get("x"), s.get("y"))
	G.forEach(self.items, _t3)

func look(e = null):
	return G.merged([e.get("opts"), {"cook": 1.0, "burnt": (e.get("state") == "ruined")}])

func drawMarks(ctx = null, t = null, ox = null):
	var _t3 = func(e, i):
		if ((not G.t(e)) or G.t(e.get("grab"))):
			return
		var x = (G.i(self.spots, i).get("x") + ox)
		var y = (self.y + 36.0)
		var k = (e.get("t") / float(e.get("max")))
		var _t1 = func(s = null, c = null, size = null, beat = null):
			var q = (1.0 + (beat * sin((t * 9.0))))
			ctx.save()
			ctx.translate(x, y)
			ctx.scale(q, q)
			Art.rr(ctx, -22.0, -8.0, 44.0, 16.0, 8.0)
			ctx.fillStyle = GUI.gloss(ctx, c, -8.0, 16.0)
			ctx.fill()
			ctx.lineWidth = 2.0
			ctx.strokeStyle = GUI.INK
			ctx.stroke()
			GUI.fit(ctx, s, 0.0, 0.5, size, 38.0, "#ffffff", "center", 2.5)
			ctx.restore()
		var pill = _t1
		var id = Save.data.get("shop")
		var _t2 = func():
			for j in range(0, G.up(3.0)):
				ctx.save()
				ctx.translate(((x - 13.0) + (j * 13.0)), (((self.y + 62.0) + (fmod(j, 2.0) * 14.0)) + (sin(((t * 2.0) + j)) * 2.0)))
				ctx.rotate(((t * 0.5) + j))
				ctx.strokeStyle = "#dff6ff"
				ctx.lineCap = "round"
				ctx.lineWidth = 2.0
				ctx.beginPath()
				for a in range(0, G.up(3.0)):
					var q_2 = ((a * PI) / 3.0)
					ctx.moveTo((-5.0 * cos(q_2)), (-5.0 * sin(q_2)))
					ctx.lineTo((5.0 * cos(q_2)), (5.0 * sin(q_2)))
				ctx.shadowColor = "#1a6ac0"
				ctx.shadowBlur = 3.0
				ctx.stroke()
				ctx.restore()
		var flakes = _t2
		if (e.get("state") == "cold"):
			if ((id != "icecream") and (id != "sushi")):
				flakes.call()
			pill.call(CONFIG.reheatWord(), "#2aa8f0", 11.0, 0.06)
			GUI.bar(ctx, (x - 20.0), (y + 10.0), 40.0, 8.0, k, ("#7ad0ff" if (k > 0.4) else "#f0382e"))
		else:
			if (e.get("state") == "ruined"):
				pill.call("BIN IT", "#f0382e", 11.0, 0.03)
			else:
				if (e.get("state") == "reheating"):
					GUI.bar(ctx, (x - 20.0), (y - 4.0), 40.0, 9.0, (1.0 - k), "#ff8a1a")
					if (id == "icecream"):
						flakes.call()
					else:
						GUI.icon(ctx, ("star" if (id == "sushi") else "flame"), x, (self.y + 72.0), (10.0 + (1.5 * sin((t * 14.0)))))
				else:
					GUI.bar(ctx, (x - 20.0), (y - 4.0), 40.0, 9.0, k, ("#4cc832" if (k > 0.5) else ("#ffb81e" if (k > 0.25) else "#f0382e")))
	G.forEach(self.items, _t3)

func draw(ctx = null, t = null, game = null):
	if self.drawPic(ctx, t, game) != false: return
	var ox = ((sin((t * 60.0)) * 5.0) * self.wiggle)
	var x = (self.x + ox)
	var y = self.y
	var cold = (CONFIG.coldBox() != "")
	SkinArt.Art_tray(ctx, x, y, self.w, self.h, CONFIG.keeper(), ("#2a9cf0" if G.t(cold) else "#ff7a1a"))
	Art.rr(ctx, (x + 10.0), (y + 28.0), (self.w - 20.0), 10.0, 5.0)
	ctx.fillStyle = SkinArt.lin(ctx, 0.0, (y + 28.0), 0.0, (y + 38.0), [[0.0, "#c4ccd6"], [1.0, "#5a6474"]])
	ctx.fill()
	var g = (0.35 + (0.1 * sin((t * 4.0))))
	ctx.fillStyle = SkinArt.lin(ctx, 0.0, (y + 38.0), 0.0, ((y + self.h) - 18.0), [[0.0, (("rgba(150,220,255," + G.s((g + 0.2)) + ")") if G.t(cold) else ("rgba(255,150,40," + G.s((g + 0.2)) + ")"))], [1.0, ("rgba(120,200,255,0)" if G.t(cold) else "rgba(255,120,20,0)")]])
	ctx.fillRect((x + 12.0), (y + 38.0), (self.w - 24.0), (self.h - 56.0))
	for i in range(0, G.up(3.0)):
		Art.circle(ctx, ((x + 30.0) + (i * 40.0)), (y + 38.0), 4.0, ("#d8f6ff" if G.t(cold) else ("rgba(255," + G.s((180.0 + (40.0 * sin(((t * 6.0) + i))))) + ",80,.95)")))
	var _t1 = func(s, i_2):
		Art.ellipse(ctx, (s.get("x") + ox), (s.get("y") + 22.0), 20.0, 5.0, "rgba(0,0,0,.2)")
		var e = G.i(self.items, i_2)
		if (G.t(e) and (not G.t(e.get("grab")))):
			Sprites.Art_food(ctx, e.get("item"), (s.get("x") + ox), (s.get("y") + 2.0), (0.5 if (e.get("item") == "patty") else 0.5), self.look(e))
	G.forEach(self.spots, _t1)
	self.drawMarks(ctx, t, ox)

func drawPic(ctx = null, t = null, game = null):
	var ox = ((sin((t * 60.0)) * 5.0) * self.wiggle)
	if (not G.t(Sprites.piece(ctx, Sprites.keeperName(), self, ox))):
		return false
	var x = (self.x + ox)
	var y = self.y
	var cold = (CONFIG.coldBox() != "")
	var _t1 = func(s, i):
		var e = G.i(self.items, i)
		if (G.t(e) and (not G.t(e.get("grab")))):
			Sprites.Art_food(ctx, e.get("item"), (s.get("x") + ox), (y + 70.0), (0.46 if (e.get("item") == "hotdog") else 0.52), G.merged([{"tops": ([] if G.t(CONFIG.customOrders()) else null)}, self.look(e)]))
	G.forEach(self.spots, _t1)
	var g = (0.4 + (0.08 * sin((t * 4.0))))
	ctx.save()
	ctx.globalCompositeOperation = "lighter"
	for i_2 in range(0, G.up(3.0)):
		var lx = ((x + 24.0) + (i_2 * 46.0))
		ctx.fillStyle = SkinArt.lin(ctx, 0.0, (y + 2.0), 0.0, (y + 92.0), [[0.0, (("rgba(190,235,255," + G.s((g * 0.7)) + ")") if G.t(cold) else ("rgba(255,190,80," + G.s(g) + ")"))], [1.0, ("rgba(160,220,255,0)" if G.t(cold) else "rgba(255,150,40,0)")]])
		ctx.beginPath()
		ctx.moveTo((lx - 8.0), (y + 2.0))
		ctx.lineTo((lx + 8.0), (y + 2.0))
		ctx.lineTo((lx + 24.0), (y + 92.0))
		ctx.lineTo((lx - 24.0), (y + 92.0))
		ctx.fill()
	ctx.restore()
	self.drawMarks(ctx, t, ox)
	Sprites.tag(ctx, CONFIG.keeper(), (x + (self.w / 2.0)), ((y + self.h) - 21.0), ("#2a9cf0" if G.t(cold) else "#ff7a1a"), true)

