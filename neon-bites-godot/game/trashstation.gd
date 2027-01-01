# Made by tools/convert.js from the game code. Change the game there, not here.
class_name TrashStation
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
var def
var lid

func _init(def = null):
	self.def = def
	self.lid = 0.0

func update(dt = null, _p1 = null, _p2 = null):
	self.lid = max(0.0, (self.lid - (dt * 3.0)))

func draw(ctx = null, t = null, game = null):
	if self.drawPic(ctx, t, game) != false: return
	var d = self.def
	var C = CONFIG.COLORS
	SkinArt.Art_tray_2(ctx, d.get("x"), d.get("y"), d.get("w"), d.get("h"), d.get("label"), "#3a9a4a")
	var cx = (d.get("x") + (d.get("w") / 2.0))
	var cy = ((d.get("y") + (d.get("h") / 2.0)) + 6.0)
	ctx.beginPath()
	ctx.moveTo((cx - 28.0), (cy - 28.0))
	ctx.lineTo((cx + 28.0), (cy - 28.0))
	ctx.lineTo((cx + 22.0), (cy + 42.0))
	ctx.lineTo((cx - 22.0), (cy + 42.0))
	ctx.closePath()
	ctx.fillStyle = SkinArt.lin(ctx, (cx - 28.0), 0.0, (cx + 28.0), 0.0, [[0.0, "#2f8a3a"], [0.4, "#5fd06a"], [1.0, "#246a2c"]])
	ctx.fill()
	ctx.lineWidth = 2.5
	ctx.strokeStyle = "#1a4a20"
	ctx.stroke()
	for dx in [-10.0, 0.0, 10.0]:
		ctx.strokeStyle = "rgba(0,0,0,.25)"
		ctx.lineWidth = 3.0
		ctx.beginPath()
		ctx.moveTo((cx + dx), (cy - 18.0))
		ctx.lineTo((cx + (dx * 0.8)), (cy + 34.0))
		ctx.stroke()
	ctx.save()
	ctx.translate((cx - 32.0), (cy - 30.0))
	ctx.rotate(((-self.lid) * 0.8))
	Art.rr(ctx, 0.0, -10.0, 64.0, 12.0, 6.0)
	ctx.fillStyle = "#3fa84a"
	ctx.fill()
	ctx.lineWidth = 2.0
	ctx.strokeStyle = "#1a4a20"
	ctx.stroke()
	ctx.restore()

func tap(x = null, y = null, game = null, _p1 = null):
	var d = self.def
	if ((((x < d.get("x")) or (x > (d.get("x") + d.get("w")))) or (y < d.get("y"))) or (y > (d.get("y") + d.get("h")))):
		return false
	self.lid = 1.0
	Sfx.play("tap")
	FX.float_("DRAG FOOD IN HERE", (d.get("x") + (d.get("w") / 2.0)), (d.get("y") + 10.0), "#ffffff", 18.0)
	return true

func drawPic(ctx = null, t = null, game = null):
	var d = self.def
	if (not G.t(Sprites.piece(ctx, Sprites.trashName((1.0 if (self.lid > 0.0) else 0.0)), d))):
		return false
	Sprites.tag(ctx, d.get("label"), (d.get("x") + (d.get("w") / 2.0)), ((d.get("y") + d.get("h")) - 21.0), "#2f9a45", true)

