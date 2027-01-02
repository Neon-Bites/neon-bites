# Made by tools/convert.js from the game code. Change the game there, not here.
class_name CookStation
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
var slots

func _init(def = null):
	self.def = def
	var _t3 = func(_t1, _p2):
		var x = G.at(_t1, 0)
		var y = G.at(_t1, 1)
		var flavor = G.at(_t1, 2)
		return CookSlot.new(self, x, y, flavor)
	self.slots = G.map(def.get("slots"), _t3)

func update(dt = null, game = null, _p1 = null):
	var _t3 = func(s, _p2):
		return s.update(dt, game)
	G.forEach(self.slots, _t3)

func draw(ctx = null, t = null, _p1 = null):
	if self.drawPic(ctx, t, _p1) != false: return
	var d = self.def
	SkinArt.Art_tray(ctx, d.get("x"), d.get("y"), d.get("w"), d.get("h"), d.get("label"), d.get("color"))
	var _t3 = func(s, _p2):
		return G.m(s, "draw", [ctx, t])
	G.forEach(self.slots, _t3)

func nearest(x = null, y = null):
	var best = null
	for s in self.slots:
		if (G.t(s.hit(x, y)) and ((not G.t(best)) or (sqrt((x - s.get("x")) * (x - s.get("x")) + (y - s.get("y")) * (y - s.get("y"))) < sqrt((x - best.get("x")) * (x - best.get("x")) + (y - best.get("y")) * (y - best.get("y")))))):
			best = s
	return best

func tap(x = null, y = null, game = null, _p1 = null):
	var s = self.nearest(x, y)
	if G.t(s):
		s.tap(game)
	return (s != null)

func drawPic(ctx = null, t = null, _p1 = null):
	var d = self.def
	var drinks = (d.get("id") == "drinks")
	var name = (Sprites.drinksName() if G.t(drinks) else Sprites.cookName(G.n(self.slots)))
	if ((not G.t(Sprites.img(name))) or ((not G.t(drinks)) and (not G.t(Sprites.img(("food_" + G.s(Save.data.get("shop")))))))):
		return false
	Sprites.piece(ctx, name, d)
	Sprites.tag(ctx, d.get("label"), (d.get("x") + (d.get("w") / 2.0)), ((d.get("y") + d.get("h")) - 21.0), d.get("color"), true)
	var _t4 = func(s, _p2):
		if ((CONFIG.tall > 1.0) and (not G.t(d.get("smoke")))):
			var _t3 = func():
				return s.drawArt(ctx, t)
			CONFIG.keep(ctx, s.get("x"), (s.get("y") + 20.0), _t3)
		else:
			s.drawArt(ctx, t)
	G.forEach(self.slots, _t4)

