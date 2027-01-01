# Made by tools/convert.js from the game code. Change the game there, not here.
class_name Rack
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
var cups
var spots
var w
var h
var wiggle
var label
var color
var item
var id

func _init(def = null):
	G.o_assign(self, def)
	self.cups = G.filled(def.get("cups"), null)
	var _t1 = func(_u, i):
		return {"x": (self.x + ((self.w / float(def.get("cups"))) * (i + 0.5))), "y": (self.y + (self.h * 0.58))}
	self.spots = G.map(self.cups, _t1)
	self.wiggle = 0.0

func accept(opts = null, _p1 = null):
	if opts == null: opts = {}
	var i = G.indexOf(self.cups, null)
	if (i < 0.0):
		return false
	G.si(self.cups, i, {"flavor": opts.get("flavor"), "grab": false})
	return true

func spotAt(x = null, y = null):
	var _t1 = func(s, i):
		return ((abs((y - s.get("y"))) < 55.0) if (G.t(G.i(self.cups, i)) and (abs((x - s.get("x"))) < ((self.w / float(G.n(self.cups))) / 2.0))) else ((abs((x - s.get("x"))) < ((self.w / float(G.n(self.cups))) / 2.0)) if G.t(G.i(self.cups, i)) else G.i(self.cups, i)))
	return G.findIndex(self.spots, _t1)

func hit(x = null, y = null):
	return ((((x > self.x) and (x < (self.x + self.w))) and (y > self.y)) and (y < (self.y + self.h)))

func update(dt = null, _p1 = null, _p2 = null):
	self.wiggle = max(0.0, (self.wiggle - (dt * 3.0)))

func draw(ctx = null, t = null, game = null):
	if self.drawPic(ctx, t, game) != false: return
	var C = CONFIG.COLORS
	var ox = ((sin((t * 60.0)) * 5.0) * self.wiggle)
	SkinArt.Art_tray_2(ctx, (self.x + ox), self.y, self.w, self.h, self.label, self.color)
	var _t1 = func(s, i):
		Art.ellipse(ctx, (s.get("x") + ox), (s.get("y") + 30.0), 20.0, 6.0, "rgba(0,0,0,.18)")
		if (G.t(G.i(self.cups, i)) and (not G.t(G.i(self.cups, i).get("grab")))):
			Sprites.Art_food(ctx, self.item, (s.get("x") + ox), (s.get("y") + 4.0), (0.5 if (self.item == "fries") else 0.55), {"flavor": G.i(self.cups, i).get("flavor")})
	G.forEach(self.spots, _t1)

func drawPic(ctx = null, t = null, game = null):
	var ox = ((sin((t * 60.0)) * 5.0) * self.wiggle)
	if (not G.t(Sprites.piece(ctx, ("rack_" + G.s(Sprites.styled("drinks", CONFIG.THEME))), self, ox))):
		return false
	var _t1 = func(s, i):
		if (G.t(G.i(self.cups, i)) and (not G.t(G.i(self.cups, i).get("grab")))):
			Sprites.Art_food(ctx, self.item, (s.get("x") + ox), (self.y + 60.0), 0.72, {"flavor": G.i(self.cups, i).get("flavor")})
	G.forEach(self.spots, _t1)
	Sprites.tag(ctx, self.label, ((self.x + (self.w / 2.0)) + ox), ((self.y + self.h) - 21.0), self.color, true)

