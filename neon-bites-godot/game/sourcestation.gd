# Made by tools/convert.js from the game code. Change the game there, not here.
class_name SourceStation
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
var def
var custom
var basketW
var bins

func _init(def = null):
	self.def = def
	self.custom = CONFIG.customOrders()
	var d = def
	self.basketW = ((120.0 if G.t(self.custom) else (d.get("w") - 30.0)) if G.t(d.get("gives")) else 0.0)
	var x0 = ((d.get("x") + 18.0) + ((self.basketW + 8.0) if G.t(self.basketW) else 0.0))
	var n = G.n(CONFIG.TOPPINGS)
	var bw = (((((d.get("x") + d.get("w")) - 18.0) - x0) - ((n - 1.0) * 8.0)) / float(n))
	var _t1 = func(id, i):
		return {"id": id, "x": (x0 + (i * (bw + 8.0))), "y": (d.get("y") + 30.0), "w": bw, "h": (d.get("h") - 40.0)}
	self.bins = (G.map(CONFIG.TOPPINGS, _t1) if G.t(self.custom) else [])

func update(_p1 = null, _p2 = null, _p3 = null):
	pass

func draw(ctx = null, _p1 = null, _p2 = null):
	if self.drawPic(ctx, _p1, _p2) != false: return
	var d = self.def
	SkinArt.Art_tray(ctx, d.get("x"), d.get("y"), d.get("w"), d.get("h"), d.get("label"), d.get("color"))
	var tx = (d.get("x") + 12.0)
	var ty = (d.get("y") + 30.0)
	var tw = (d.get("w") - 24.0)
	var th = (d.get("h") - 52.0)
	Art.rr(ctx, tx, ty, tw, th, 12.0)
	ctx.fillStyle = SkinArt.lin(ctx, 0.0, ty, 0.0, (ty + th), [[0.0, "#dfe5ec"], [1.0, "#9aa6b4"]])
	ctx.fill()
	ctx.lineWidth = 2.5
	ctx.strokeStyle = "#4a5464"
	ctx.stroke()
	var comps = []
	if G.t(d.get("gives")):
		comps.append({"id": "bun", "x": (tx + 6.0), "w": (self.basketW - 6.0)})
	for b in self.bins:
		comps.append({"id": b.get("id"), "x": b.get("x"), "w": b.get("w")})
	for c in comps:
		var cy = (ty + 6.0)
		var ch = (th - 12.0)
		Art.rr(ctx, c.get("x"), cy, c.get("w"), ch, 8.0)
		ctx.fillStyle = (SkinArt.lin(ctx, 0.0, cy, 0.0, (cy + ch), [[0.0, "#c88a4a"], [1.0, "#a8682a"]]) if (c.get("id") == "bun") else SkinArt.lin(ctx, 0.0, cy, 0.0, (cy + ch), [[0.0, "#5a6474"], [1.0, "#8a96a6"]]))
		ctx.fill()
		ctx.save()
		Art.rr(ctx, c.get("x"), cy, c.get("w"), ch, 8.0)
		ctx.clip()
		ctx.fillStyle = "rgba(0,0,0,.3)"
		ctx.fillRect(c.get("x"), cy, c.get("w"), 6.0)
		ctx.restore()
		var mx = (c.get("x") + (c.get("w") / 2.0))
		if (c.get("id") == "bun"):
			for i in range(0, G.up(3.0)):
				Sprites.Art_food(ctx, "bun", mx, (((cy + ch) - 26.0) - (i * 18.0)), min(0.9, (c.get("w") / 100.0)))
		else:
			var k = min(1.25, (c.get("w") / 80.0))
			var _t5 = func(_t3, _p4):
				var ox = G.at(_t3, 0)
				var oy = G.at(_t3, 1)
				return Sprites.Art_topping(ctx, c.get("id"), (mx + (ox * k)), (cy + (oy * (ch / 90.0))), (k * 0.95))
			G.forEach([[-14.0, 22.0], [14.0, 26.0], [0.0, 40.0], [-12.0, 50.0], [14.0, 52.0]], _t5)
	for c_2 in comps:
		Sprites.Art_text(ctx, ("BUNS" if (c_2.get("id") == "bun") else (G.i({"sourcream": "SOUR CREAM", "pinkglaze": "PINK GLAZE", "chocsauce": "CHOC SAUCE", "chillioil": "CHILLI OIL", "bbqsauce": "BBQ SAUCE"}, c_2.get("id")) if G.t(G.i({"sourcream": "SOUR CREAM", "pinkglaze": "PINK GLAZE", "chocsauce": "CHOC SAUCE", "chillioil": "CHILLI OIL", "bbqsauce": "BBQ SAUCE"}, c_2.get("id"))) else G.toUpperCase(c_2.get("id")))), (c_2.get("x") + (c_2.get("w") / 2.0)), ((ty + th) - 13.0), 11.0, "#ffffff", "center", 6.0)
	for i_2 in range(1, G.up(G.n(comps))):
		var x = (G.i(comps, i_2).get("x") - 4.0)
		Art.rr(ctx, (x - 2.0), (ty + 2.0), 4.0, (th - 4.0), 2.0)
		ctx.fillStyle = "#eef2f6"
		ctx.fill()

func binAt(x = null, y = null):
	var d = self.def
	var _t2 = func(b, _p1):
		return ((((x >= b.get("x")) and (x <= (b.get("x") + b.get("w")))) and (y >= b.get("y"))) and (y <= (b.get("y") + b.get("h"))))
	var b_2 = G.find(self.bins, _t2)
	if G.t(b_2):
		return b_2
	if ((((G.t(d.get("gives")) and (x >= d.get("x"))) and (x <= ((d.get("x") + 12.0) + self.basketW))) and (y >= d.get("y"))) and (y <= (d.get("y") + d.get("h")))):
		return {"id": d.get("gives"), "x": (d.get("x") + 12.0), "y": (d.get("y") + 30.0), "w": self.basketW, "h": (d.get("h") - 40.0)}
	return null

func tap(_p1 = null, _p2 = null, _p3 = null, _p4 = null):
	return false

func drawPic(ctx = null, _p1 = null, _p2 = null):
	var d = self.def
	if (not G.t(Sprites.piece(ctx, Sprites.barName(), d))):
		return false
	Sprites.tag(ctx, d.get("label"), (d.get("x") + 8.0), (d.get("y") + 1.0), d.get("color"))
	var _t3 = func(s = null, x = null):
		return Sprites.Art_text(ctx, s, x, (d.get("y") + 147.5), 11.0, "#ffffff", "center", 0.0, 900.0)
	var label = _t3
	if G.t(d.get("gives")):
		label.call("BUNS", ((d.get("x") + 75.0) if G.t(self.custom) else (d.get("x") + (d.get("w") / 2.0))))
	var _t5 = func(b, _p4):
		return label.call((G.i(Sprites.NAMES, b.get("id")) if G.t(G.i(Sprites.NAMES, b.get("id"))) else G.toUpperCase(b.get("id"))), (b.get("x") + (b.get("w") / 2.0)))
	G.forEach(self.bins, _t5)

