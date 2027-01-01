# Made by tools/convert.js from the game code. Change the game there, not here.
class_name SkinArt
extends RefCounted

static var OUT
static var food
static var THEMES
static var OUT_2
static var DEFAULT
static var F
static var ICON

static func setup():
	pass
	OUT = "#5a2e12"
	var _t1 = func(ctx = null, o = null):
		var c = (o.get("cook") if o.get("cook") != null else 1.0)
		var mid = ("#2a1a14" if G.t(o.get("burnt")) else Art.lerpColor("#f48a92", "#8a4521", c))
		var dark = ("#0d0806" if G.t(o.get("burnt")) else Art.lerpColor("#c85e68", "#4a200c", c))
		ell(ctx, 0.0, 4.0, 40.0, 25.0, dark)
		ell(ctx, 0.0, 0.0, 40.0, 24.0, rad(ctx, 0.0, 0.0, 44.0, [[0.0, mid], [1.0, dark]], -10.0, -10.0), OUT)
		if ((c > 0.5) and (not G.t(o.get("burnt")))):
			ctx.strokeStyle = "rgba(40,15,5,.75)"
			ctx.lineWidth = 4.0
			ctx.lineCap = "round"
			for dx in [-16.0, 0.0, 16.0]:
				ctx.beginPath()
				ctx.moveTo((dx - 7.0), -12.0)
				ctx.lineTo((dx + 7.0), 12.0)
				ctx.stroke()
		shine(ctx, -14.0, -10.0, 12.0, 5.0, (0.1 if G.t(o.get("burnt")) else 0.35))
	var _t2 = func(ctx_2 = null):
		ell(ctx_2, 0.0, 12.0, 42.0, 14.0, lin(ctx_2, 0.0, 0.0, 0.0, 26.0, [[0.0, "#ffd08a"], [1.0, "#d98a3a"]]), OUT)
		shine(ctx_2, -14.0, 7.0, 14.0, 4.0, 0.4)
	var _t4 = func(ctx_3 = null, o_2 = null):
		var full = (o_2.get("patty") != false)
		var tops = (o_2.get("tops") if G.t(o_2.get("tops")) else ["cheese", "lettuce", "tomato"])
		ell(ctx_3, 0.0, 24.0, 43.0, 13.0, lin(ctx_3, 0.0, 12.0, 0.0, 38.0, [[0.0, "#ffcf8a"], [1.0, "#c9792e"]]), OUT)
		if G.t(full):
			ell(ctx_3, 0.0, 13.0, 45.0, 12.0, rad(ctx_3, 0.0, 13.0, 46.0, [[0.0, "#8f4a22"], [1.0, "#4a1f0a"]], -8.0, -4.0), OUT)
		if G.includes(tops, "cheese"):
			ctx_3.fillStyle = lin(ctx_3, 0.0, 0.0, 0.0, 20.0, [[0.0, "#ffe066"], [1.0, "#ffb300"]])
			ctx_3.beginPath()
			ctx_3.moveTo(-40.0, 4.0)
			ctx_3.lineTo(40.0, 4.0)
			ctx_3.lineTo(30.0, 18.0)
			ctx_3.lineTo(16.0, 8.0)
			ctx_3.lineTo(2.0, 20.0)
			ctx_3.lineTo(-12.0, 8.0)
			ctx_3.lineTo(-28.0, 17.0)
			ctx_3.closePath()
			ctx_3.fill()
		if G.includes(tops, "tomato"):
			for dx_2 in [-20.0, 18.0]:
				ell(ctx_3, dx_2, 0.0, 17.0, 6.0, lin(ctx_3, 0.0, -6.0, 0.0, 6.0, [[0.0, "#ff6b5a"], [1.0, "#d42a1c"]]), OUT, 1.5)
		if G.includes(tops, "lettuce"):
			ctx_3.fillStyle = "#4ccf3a"
			ctx_3.beginPath()
			var i = 0.0
			while (i <= 12.0):
				var x = (-46.0 + (i * 7.66))
				var y = (-5.0 + (5.0 if G.t(fmod(i, 2.0)) else 0.0))
				if G.t(i):
					ctx_3.lineTo(x, y)
				else:
					ctx_3.moveTo(x, y)
				# next
				i += 1.0
			ctx_3.lineTo(40.0, 2.0)
			ctx_3.lineTo(-40.0, 2.0)
			ctx_3.closePath()
			ctx_3.fill()
		if (not G.t(full)):
			shine(ctx_3, -14.0, 20.0, 14.0, 4.0, 0.4)
			return
		ctx_3.beginPath()
		ctx_3.ellipse(0.0, -6.0, 44.0, 32.0, 0.0, PI, 0.0)
		ctx_3.closePath()
		ctx_3.fillStyle = rad(ctx_3, -10.0, -24.0, 56.0, [[0.0, "#ffc36b"], [0.6, "#e8902f"], [1.0, "#b8601a"]])
		ctx_3.fill()
		ctx_3.lineWidth = 2.5
		ctx_3.strokeStyle = OUT
		ctx_3.stroke()
		ctx_3.fillStyle = "#fff4d6"
		for _t3 in [[-20.0, -20.0], [-4.0, -30.0], [14.0, -22.0], [-8.0, -14.0], [26.0, -12.0], [4.0, -18.0]]:
			var sx = G.at(_t3, 0)
			var sy = G.at(_t3, 1)
			ctx_3.beginPath()
			ctx_3.ellipse(sx, sy, 3.2, 1.8, 0.5, 0.0, 7.0)
			ctx_3.fill()
		shine(ctx_3, -18.0, -26.0, 13.0, 6.0, 0.55)
	var _t5 = func(ctx_4 = null, o_3 = null):
		var c_2 = (o_3.get("cook") if o_3.get("cook") != null else 1.0)
		var top = ("#3a2416" if G.t(o_3.get("burnt")) else Art.lerpColor("#fff5c4", "#ffd23a", c_2))
		var bot = ("#1c120a" if G.t(o_3.get("burnt")) else Art.lerpColor("#f2df9a", "#e8960c", c_2))
		for i_2 in range(0, G.up(8.0)):
			ctx_4.save()
			ctx_4.translate((-26.0 + (i_2 * 7.5)), (-6.0 - (fmod(i_2, 3.0) * 4.0)))
			ctx_4.rotate(((i_2 - 3.5) * 0.07))
			ctx_4.fillStyle = lin(ctx_4, 0.0, -28.0, 0.0, 8.0, [[0.0, top], [1.0, bot]])
			ctx_4.fillRect(-4.0, -28.0, 8.0, 36.0)
			ctx_4.strokeStyle = "rgba(120,60,0,.5)"
			ctx_4.lineWidth = 1.5
			ctx_4.strokeRect(-4.0, -28.0, 8.0, 36.0)
			ctx_4.restore()
		if G.t(o_3.get("basket")):
			return
		ctx_4.beginPath()
		ctx_4.moveTo(-33.0, -4.0)
		ctx_4.lineTo(33.0, -4.0)
		ctx_4.lineTo(25.0, 36.0)
		ctx_4.lineTo(-25.0, 36.0)
		ctx_4.closePath()
		ctx_4.save()
		ctx_4.clip()
		var i_3 = -4.0
		while (i_3 < 5.0):
			ctx_4.fillStyle = ("#ffffff" if G.t(fmod(i_3, 2.0)) else "#e8262a")
			ctx_4.fillRect((i_3 * 9.0), -10.0, 9.0, 50.0)
			# next
			i_3 += 1.0
		ctx_4.fillStyle = lin(ctx_4, -33.0, 0.0, 33.0, 0.0, [[0.0, "rgba(0,0,0,.18)"], [0.4, "rgba(255,255,255,.2)"], [1.0, "rgba(0,0,0,.25)"]])
		ctx_4.fillRect(-40.0, -10.0, 80.0, 50.0)
		ctx_4.restore()
		ctx_4.lineWidth = 2.5
		ctx_4.strokeStyle = "#7a1010"
		ctx_4.stroke()
		if G.t(o_3.get("crispy")):
			Sprites.Art_text(ctx_4, "✦", 28.0, -34.0, 20.0, "#ffd23f", "center", 8.0)
	var _t6 = func(ctx_5 = null, o_4 = null):
		var fill = (o_4.get("fill") if o_4.get("fill") != null else 1.0)
		ctx_5.beginPath()
		ctx_5.moveTo(-24.0, -30.0)
		ctx_5.lineTo(24.0, -30.0)
		ctx_5.lineTo(18.0, 34.0)
		ctx_5.lineTo(-18.0, 34.0)
		ctx_5.closePath()
		ctx_5.save()
		ctx_5.clip()
		ctx_5.fillStyle = "rgba(220,240,255,.5)"
		ctx_5.fillRect(-30.0, -32.0, 60.0, 70.0)
		var fl = G.i(CONFIG.FLAVORS, (o_4.get("flavor") if G.t(o_4.get("flavor")) else "cola"))
		ctx_5.fillStyle = lin(ctx_5, 0.0, -30.0, 0.0, 34.0, [[0.0, fl.get("color")], [1.0, fl.get("dark")]])
		ctx_5.fillRect(-30.0, (34.0 - (62.0 * fill)), 60.0, (62.0 * fill))
		if (fill > 0.2):
			ell(ctx_5, 0.0, ((34.0 - (62.0 * fill)) + 2.0), 26.0, 3.0, "rgba(255,230,200,.7)")
		ctx_5.fillStyle = lin(ctx_5, -24.0, 0.0, 24.0, 0.0, [[0.0, "#d81e1e"], [0.35, "#ff5a4a"], [1.0, "#a00c0c"]])
		ctx_5.fillRect(-30.0, 4.0, 60.0, 20.0)
		ctx_5.restore()
		ctx_5.lineWidth = 2.5
		ctx_5.strokeStyle = "#6a1a10"
		ctx_5.stroke()
		ctx_5.fillStyle = "rgba(255,255,255,.55)"
		ctx_5.fillRect(-17.0, -24.0, 5.0, 50.0)
		if (fill >= 1.0):
			Art.rr(ctx_5, -27.0, -37.0, 54.0, 9.0, 4.0)
			ctx_5.fillStyle = lin(ctx_5, 0.0, -37.0, 0.0, -28.0, [[0.0, "#ffffff"], [1.0, "#c9d6e0"]])
			ctx_5.fill()
			ctx_5.stroke()
			ctx_5.strokeStyle = "#ff4f9a"
			ctx_5.lineWidth = 5.0
			ctx_5.lineCap = "round"
			ctx_5.beginPath()
			ctx_5.moveTo(6.0, -37.0)
			ctx_5.lineTo(14.0, -58.0)
			ctx_5.stroke()
	var _t7 = func(ctx_6 = null, o_5 = null):
		if o_5 == null: o_5 = {}
		ctx_6.strokeStyle = "#c98a4a"
		ctx_6.lineWidth = 5.0
		ctx_6.lineCap = "round"
		ctx_6.beginPath()
		ctx_6.moveTo(10.0, -10.0)
		ctx_6.lineTo(46.0, -48.0)
		ctx_6.moveTo(20.0, -6.0)
		ctx_6.lineTo(54.0, -40.0)
		ctx_6.stroke()
		ell(ctx_6, 0.0, -4.0, 44.0, 14.0, rad(ctx_6, 0.0, -4.0, 46.0, [[0.0, "#ffb35a"], [1.0, "#d9731a"]], -10.0, -4.0), OUT)
		Art_noodles(ctx_6, -6.0, -4.0, 26.0, false)
		var tops_2 = (o_5.get("tops") if G.t(o_5.get("tops")) else ["egg", "nori"])
		var at = {"egg": [16.0, -8.0], "nori": [-30.0, -14.0], "pork": [0.0, -12.0]}
		for tp in ["nori", "pork", "egg"]:
			if G.includes(tops_2, tp):
				Sprites.Art_topping(ctx_6, tp, G.i(G.i(at, tp), 0.0), G.i(G.i(at, tp), 1.0), 0.75)
		ell(ctx_6, -16.0, -10.0, 7.0, 4.0, "#ff8fb1", OUT, 1.0)
		ctx_6.beginPath()
		ctx_6.moveTo(-45.0, -4.0)
		ctx_6.lineTo(45.0, -4.0)
		ctx_6.quadraticCurveTo(42.0, 36.0, 0.0, 36.0)
		ctx_6.quadraticCurveTo(-42.0, 36.0, -45.0, -4.0)
		ctx_6.fillStyle = lin(ctx_6, -45.0, 0.0, 45.0, 0.0, [[0.0, "#a8101a"], [0.35, "#ff4a4a"], [1.0, "#8a0a12"]])
		ctx_6.fill()
		ctx_6.lineWidth = 2.5
		ctx_6.strokeStyle = "#5a0a0a"
		ctx_6.stroke()
		ctx_6.strokeStyle = "#fff"
		ctx_6.lineWidth = 2.5
		ctx_6.beginPath()
		ctx_6.moveTo(-34.0, 12.0)
		ctx_6.lineTo(34.0, 12.0)
		ctx_6.stroke()
		shine(ctx_6, -26.0, 6.0, 8.0, 4.0, 0.5)
	food = {"patty": _t1, "bun": _t2, "burger": _t4, "fries": _t5, "soda": _t6, "ramen": _t7}
	var _t10 = func(ctx_7 = null, o_6 = null):
		var c_3 = (o_6.get("cook") if o_6.get("cook") != null else 1.0)
		ell(ctx_7, 0.0, 0.0, 42.0, 30.0, ("#3a2214" if G.t(o_6.get("burnt")) else Art.lerpColor("#f6e2b0", "#d98a3a", c_3)), OUT)
		ell(ctx_7, 0.0, -1.0, 35.0, 24.0, ("#5a2010" if G.t(o_6.get("burnt")) else "#e8402a"))
		ell(ctx_7, 0.0, -2.0, 31.0, 21.0, ("#6a4a20" if G.t(o_6.get("burnt")) else rad(ctx_7, 0.0, -2.0, 32.0, [[0.0, "#fff2a0"], [1.0, Art.lerpColor("#fff6d0", "#ffc94a", c_3)]], -6.0, -4.0)))
		var tops_3 = (o_6.get("tops") if G.t(o_6.get("tops")) else ["pepperoni"])
		var spots = {"pepperoni": [[-14.0, -8.0], [10.0, -10.0], [-2.0, 6.0], [18.0, 6.0]], "mushroom": [[-20.0, 4.0], [4.0, -14.0], [20.0, -4.0]], "olive": [[-6.0, -4.0], [12.0, 10.0], [-14.0, 12.0], [22.0, -12.0]]}
		if (not G.t(o_6.get("burnt"))):
			for tp_2 in tops_3:
				for _t8 in (G.i(spots, tp_2) if G.t(G.i(spots, tp_2)) else []):
					var px = G.at(_t8, 0)
					var py = G.at(_t8, 1)
					Sprites.Art_topping(ctx_7, tp_2, px, py, 0.5)
		ctx_7.fillStyle = "#3a9a3a"
		for _t9 in [[-6.0, 12.0], [14.0, -16.0]]:
			var px_2 = G.at(_t9, 0)
			var py_2 = G.at(_t9, 1)
			ctx_7.fillRect(px_2, py_2, 4.0, 3.0)
		shine(ctx_7, -18.0, -14.0, 10.0, 4.0, 0.4)
	var _t11 = func(ctx_8 = null, o_7 = null):
		var c_4 = (o_7.get("cook") if o_7.get("cook") != null else 1.0)
		for dx_3 in [-16.0, 0.0, 16.0]:
			ctx_8.save()
			ctx_8.translate(dx_3, 0.0)
			ctx_8.rotate((dx_3 * 0.01))
			Art.rr(ctx_8, -9.0, -22.0, 18.0, 40.0, 7.0)
			ctx_8.fillStyle = ("#2a1a10" if G.t(o_7.get("burnt")) else lin(ctx_8, 0.0, -22.0, 0.0, 18.0, [[0.0, Art.lerpColor("#fff0c0", "#ffc860", c_4)], [1.0, Art.lerpColor("#f2d090", "#c07020", c_4)]]))
			ctx_8.fill()
			ctx_8.lineWidth = 2.0
			ctx_8.strokeStyle = OUT
			ctx_8.stroke()
			ctx_8.fillStyle = "#4caf3a"
			ctx_8.fillRect(-4.0, -12.0, 3.0, 3.0)
			ctx_8.fillRect(2.0, -2.0, 3.0, 3.0)
			ctx_8.restore()
		shine(ctx_8, -18.0, -14.0, 3.0, 8.0, 0.4)
	var _t13 = func(ctx_9 = null):
		ell(ctx_9, 0.0, -4.0, 44.0, 14.0, "#f6d36a", OUT)
		ctx_9.strokeStyle = "#ffe58a"
		ctx_9.lineWidth = 3.0
		for i_4 in range(0, G.up(6.0)):
			ctx_9.beginPath()
			ctx_9.ellipse((-4.0 + (fmod(i_4, 3.0) * 6.0)), -6.0, (30.0 - (i_4 * 3.0)), (9.0 - i_4), (i_4 * 0.4), 0.0, (PI * 1.6))
			ctx_9.stroke()
		ell(ctx_9, 0.0, -8.0, 18.0, 7.0, "#e0402a")
		for _t12 in [[-14.0, -10.0], [12.0, -8.0], [0.0, -14.0]]:
			var mx = G.at(_t12, 0)
			var my = G.at(_t12, 1)
			ell(ctx_9, mx, my, 6.0, 5.0, rad(ctx_9, mx, my, 7.0, [[0.0, "#a86030"], [1.0, "#5a2a10"]], -2.0, -2.0))
		ctx_9.beginPath()
		ctx_9.moveTo(-45.0, -4.0)
		ctx_9.lineTo(45.0, -4.0)
		ctx_9.quadraticCurveTo(42.0, 34.0, 0.0, 34.0)
		ctx_9.quadraticCurveTo(-42.0, 34.0, -45.0, -4.0)
		ctx_9.fillStyle = lin(ctx_9, -45.0, 0.0, 45.0, 0.0, [[0.0, "#d8e2ea"], [0.35, "#ffffff"], [1.0, "#9aa8b6"]])
		ctx_9.fill()
		ctx_9.lineWidth = 2.5
		ctx_9.strokeStyle = "#4a5464"
		ctx_9.stroke()
		ctx_9.strokeStyle = "#2e9a4a"
		ctx_9.lineWidth = 3.0
		ctx_9.beginPath()
		ctx_9.moveTo(-34.0, 10.0)
		ctx_9.lineTo(34.0, 10.0)
		ctx_9.stroke()
	var _t15 = func(ctx_10 = null, o_8 = null):
		var c_5 = (o_8.get("cook") if o_8.get("cook") != null else 1.0)
		ctx_10.beginPath()
		ctx_10.arc(0.0, 14.0, 40.0, PI, 0.0)
		ctx_10.fillStyle = "#5ac83a"
		ctx_10.fill()
		ctx_10.beginPath()
		ctx_10.arc(0.0, 18.0, 34.0, (PI * 1.05), (PI * 1.95))
		ctx_10.fillStyle = ("#3a1a10" if G.t(o_8.get("burnt")) else Art.lerpColor("#c86a6a", "#7a3a1a", c_5))
		ctx_10.lineTo(0.0, 18.0)
		ctx_10.fill()
		ell(ctx_10, 0.0, -8.0, 24.0, 8.0, "#7a3a1a")
		var tops_4 = (o_8.get("tops") if G.t(o_8.get("tops")) else ["salsa", "guac"])
		var _t14 = func(tp_3, k):
			return Sprites.Art_topping(ctx_10, tp_3, (-14.0 + (k * 14.0)), (-12.0 - (fmod(k, 2.0) * 4.0)), 0.6)
		G.forEach(tops_4, _t14)
		ctx_10.beginPath()
		ctx_10.arc(0.0, 18.0, 42.0, PI, 0.0)
		ctx_10.arc(0.0, 18.0, 30.0, 0.0, PI, true)
		ctx_10.closePath()
		ctx_10.fillStyle = ("#2a1a10" if G.t(o_8.get("burnt")) else lin(ctx_10, 0.0, -24.0, 0.0, 18.0, [[0.0, Art.lerpColor("#fff0b0", "#ffd25a", c_5)], [1.0, Art.lerpColor("#f0d080", "#d8962a", c_5)]]))
		ctx_10.fill()
		ctx_10.lineWidth = 2.5
		ctx_10.strokeStyle = OUT
		ctx_10.stroke()
		shine(ctx_10, -24.0, -6.0, 4.0, 9.0, 0.45)
	var _t16 = func(ctx_11 = null, o_9 = null):
		var c_6 = (o_9.get("cook") if o_9.get("cook") != null else 1.0)
		for i_5 in range(0, G.up(3.0)):
			ctx_11.save()
			ctx_11.translate((-14.0 + (i_5 * 14.0)), -8.0)
			ctx_11.rotate(((i_5 - 1.0) * 0.22))
			Art.rr(ctx_11, -6.0, -30.0, 12.0, 52.0, 6.0)
			ctx_11.fillStyle = ("#2a1a10" if G.t(o_9.get("burnt")) else lin(ctx_11, -6.0, 0.0, 6.0, 0.0, [[0.0, Art.lerpColor("#f2d8a0", "#b8641a", c_6)], [0.5, Art.lerpColor("#fff0c8", "#e8a040", c_6)], [1.0, Art.lerpColor("#e0c080", "#8a4410", c_6)]]))
			ctx_11.fill()
			ctx_11.lineWidth = 2.0
			ctx_11.strokeStyle = OUT
			ctx_11.stroke()
			ctx_11.strokeStyle = "rgba(90,40,10,.4)"
			ctx_11.lineWidth = 1.5
			ctx_11.beginPath()
			ctx_11.moveTo(0.0, -26.0)
			ctx_11.lineTo(0.0, 18.0)
			ctx_11.stroke()
			ctx_11.fillStyle = "#fff8"
			for k_2 in range(0, G.up(4.0)):
				ctx_11.fillRect((-3.0 + (fmod(k_2, 2.0) * 3.0)), (-22.0 + (k_2 * 10.0)), 2.0, 2.0)
			ctx_11.restore()
		if G.t(o_9.get("basket")):
			return
		ctx_11.beginPath()
		ctx_11.moveTo(-30.0, 4.0)
		ctx_11.lineTo(30.0, 4.0)
		ctx_11.lineTo(22.0, 36.0)
		ctx_11.lineTo(-22.0, 36.0)
		ctx_11.closePath()
		ctx_11.fillStyle = lin(ctx_11, -30.0, 0.0, 30.0, 0.0, [[0.0, "#1a8a4a"], [0.4, "#3ad07a"], [1.0, "#126a3a"]])
		ctx_11.fill()
		ctx_11.lineWidth = 2.5
		ctx_11.strokeStyle = "#0a4a24"
		ctx_11.stroke()
	var _t18 = func(ctx_12 = null, o_10 = null):
		var c_7 = (o_10.get("cook") if o_10.get("cook") != null else 1.0)
		for _t17 in [[-20.0, 4.0, -0.2], [0.0, -4.0, 0.0], [20.0, 4.0, 0.2]]:
			var gx = G.at(_t17, 0)
			var gy = G.at(_t17, 1)
			var rot = G.at(_t17, 2)
			ctx_12.save()
			ctx_12.translate(gx, gy)
			ctx_12.rotate(rot)
			ctx_12.beginPath()
			ctx_12.moveTo(-16.0, 8.0)
			ctx_12.quadraticCurveTo(-16.0, -20.0, 0.0, -20.0)
			ctx_12.quadraticCurveTo(16.0, -20.0, 16.0, 8.0)
			ctx_12.closePath()
			ctx_12.fillStyle = ("#2a1a10" if G.t(o_10.get("burnt")) else lin(ctx_12, 0.0, -20.0, 0.0, 8.0, [[0.0, "#fff8ea"], [1.0, Art.lerpColor("#f2e6c8", "#d88a2a", c_7)]]))
			ctx_12.fill()
			ctx_12.lineWidth = 2.0
			ctx_12.strokeStyle = OUT
			ctx_12.stroke()
			ctx_12.strokeStyle = "rgba(90,46,18,.5)"
			ctx_12.lineWidth = 1.5
			var k_3 = -2.0
			while (k_3 <= 2.0):
				ctx_12.beginPath()
				ctx_12.moveTo((k_3 * 5.0), -18.0)
				ctx_12.lineTo((k_3 * 4.0), -12.0)
				ctx_12.stroke()
				# next
				k_3 += 1.0
			ctx_12.restore()
		shine(ctx_12, -6.0, -14.0, 5.0, 3.0, 0.5)
	var _t19 = func(ctx_13 = null, o_11 = null):
		var c_8 = (o_11.get("cook") if o_11.get("cook") != null else 1.0)
		ctx_13.beginPath()
		ctx_13.moveTo(0.0, -32.0)
		ctx_13.quadraticCurveTo(10.0, -30.0, 30.0, 10.0)
		ctx_13.quadraticCurveTo(34.0, 26.0, 16.0, 26.0)
		ctx_13.lineTo(-16.0, 26.0)
		ctx_13.quadraticCurveTo(-34.0, 26.0, -30.0, 10.0)
		ctx_13.quadraticCurveTo(-10.0, -30.0, 0.0, -32.0)
		ctx_13.closePath()
		ctx_13.fillStyle = ("#8a7a60" if G.t(o_11.get("burnt")) else rad(ctx_13, 0.0, -4.0, 40.0, [[0.0, "#ffffff"], [1.0, Art.lerpColor("#e8e8f0", "#e6e0d0", c_8)]], -8.0, -10.0))
		ctx_13.fill()
		ctx_13.lineWidth = 2.5
		ctx_13.strokeStyle = "#6a6a7a"
		ctx_13.stroke()
		Art.rr(ctx_13, -14.0, 4.0, 28.0, 22.0, 3.0)
		ctx_13.fillStyle = "#1f3a2a"
		ctx_13.fill()
		shine(ctx_13, -10.0, -14.0, 6.0, 4.0, 0.7)
	var _t20 = func(ctx_14 = null, o_12 = null):
		var c_9 = (o_12.get("cook") if o_12.get("cook") != null else 1.0)
		var tops_5 = (o_12.get("tops") if G.t(o_12.get("tops")) else ["ketchup", "mustard"])
		ell(ctx_14, 0.0, 8.0, 44.0, 16.0, lin(ctx_14, 0.0, -8.0, 0.0, 24.0, [[0.0, "#ffd08a"], [1.0, "#c9792e"]]), OUT)
		Art.rr(ctx_14, -42.0, -8.0, 84.0, 18.0, 9.0)
		ctx_14.fillStyle = ("#2a1208" if G.t(o_12.get("burnt")) else lin(ctx_14, 0.0, -8.0, 0.0, 10.0, [[0.0, Art.lerpColor("#f4a0a0", "#d8603a", c_9)], [1.0, Art.lerpColor("#d88080", "#8a2a12", c_9)]]))
		ctx_14.fill()
		ctx_14.lineWidth = 2.0
		ctx_14.strokeStyle = OUT
		ctx_14.stroke()
		ell(ctx_14, -16.0, -4.0, 14.0, 3.0, "rgba(255,255,255,.35)")
		if (not G.t(o_12.get("burnt"))):
			ctx_14.lineCap = "round"
			ctx_14.lineWidth = 4.0
			if G.includes(tops_5, "ketchup"):
				ctx_14.strokeStyle = "#d8201a"
				ctx_14.beginPath()
				var i_6 = 0.0
				while (i_6 <= 8.0):
					ctx_14.lineTo((-34.0 + (i_6 * 8.5)), (-2.0 + (-4.0 if G.t(fmod(i_6, 2.0)) else 2.0)))
					# next
					i_6 += 1.0
				ctx_14.stroke()
			if G.includes(tops_5, "mustard"):
				ctx_14.strokeStyle = "#ffd21a"
				ctx_14.beginPath()
				var i_7 = 0.0
				while (i_7 <= 8.0):
					ctx_14.lineTo((-34.0 + (i_7 * 8.5)), (2.0 + (2.0 if G.t(fmod(i_7, 2.0)) else -4.0)))
					# next
					i_7 += 1.0
				ctx_14.stroke()
			if G.includes(tops_5, "onion"):
				for i_8 in range(0, G.up(6.0)):
					ell(ctx_14, (-26.0 + (i_8 * 10.0)), -8.0, 3.5, 2.5, "#fff4e8", "#c8a8d8", 1.0)
	var _t21 = func(ctx_15 = null, o_13 = null):
		var c_10 = (o_13.get("cook") if o_13.get("cook") != null else 1.0)
		var tops_6 = (o_13.get("tops") if G.t(o_13.get("tops")) else ["pinkglaze", "sprinkles"])
		ell(ctx_15, 0.0, 0.0, 40.0, 30.0, ("#2a1608" if G.t(o_13.get("burnt")) else rad(ctx_15, -8.0, -8.0, 44.0, [[0.0, Art.lerpColor("#fff0c8", "#f0b060", c_10)], [1.0, Art.lerpColor("#e8c890", "#b8681a", c_10)]])), OUT)
		if (not G.t(o_13.get("burnt"))):
			var glaze = ("#6a3a1a" if G.includes(tops_6, "chocolate") else ("#ff8ac8" if G.includes(tops_6, "pinkglaze") else null))
			if G.t(glaze):
				ctx_15.beginPath()
				var i_9 = 0.0
				while (i_9 <= 16.0):
					var a = (((i_9 / 16.0) * PI) * 2.0)
					var rr = (32.0 + (3.0 if G.t(fmod(i_9, 2.0)) else -1.0))
					ctx_15.lineTo((cos(a) * rr), (((sin(a) * rr) * 0.72) - 2.0))
					# next
					i_9 += 1.0
				ctx_15.fillStyle = glaze
				ctx_15.fill()
			if (G.includes(tops_6, "chocolate") and G.includes(tops_6, "pinkglaze")):
				ctx_15.strokeStyle = "#ff8ac8"
				ctx_15.lineWidth = 3.0
				ctx_15.beginPath()
				ctx_15.moveTo(-26.0, -10.0)
				ctx_15.lineTo(-10.0, 6.0)
				ctx_15.moveTo(4.0, -16.0)
				ctx_15.lineTo(24.0, 4.0)
				ctx_15.stroke()
			if G.includes(tops_6, "sprinkles"):
				var cols = ["#ff3b6b", "#22c4ff", "#ffe14d", "#39d97a", "#ffffff"]
				for i_10 in range(0, G.up(16.0)):
					var a_2 = (i_10 * 2.4)
					var rr_2 = (18.0 + (fmod(i_10, 3.0) * 5.0))
					ctx_15.save()
					ctx_15.translate((cos(a_2) * rr_2), (((sin(a_2) * rr_2) * 0.7) - 2.0))
					ctx_15.rotate(a_2)
					ctx_15.fillStyle = G.i(cols, fmod(i_10, 5.0))
					ctx_15.fillRect(-3.0, -1.0, 6.0, 2.5)
					ctx_15.restore()
			shine(ctx_15, -18.0, -14.0, 9.0, 4.0, 0.5)
		ell(ctx_15, 0.0, -1.0, 11.0, 8.0, "#00000000", OUT, 2.0)
		ell(ctx_15, 0.0, -1.0, 10.0, 7.0, "rgba(90,46,18,.55)")
	var _t22 = func(ctx_16 = null, o_14 = null):
		var tops_7 = (o_14.get("tops") if G.t(o_14.get("tops")) else ["salmon", "avocado"])
		ell(ctx_16, 0.0, 14.0, 46.0, 14.0, "#3a2414")
		for dx_4 in [-24.0, 0.0, 24.0]:
			ell(ctx_16, dx_4, 6.0, 13.0, 6.0, "#1f3a2a")
			Art.rr(ctx_16, (dx_4 - 13.0), -10.0, 26.0, 16.0, 4.0)
			ctx_16.fillStyle = "#1f3a2a"
			ctx_16.fill()
			ell(ctx_16, dx_4, -10.0, 13.0, 6.0, "#fbfbf4", "#1f3a2a", 2.0)
			if G.includes(tops_7, "salmon"):
				ell(ctx_16, (dx_4 - 3.0), -10.0, 5.0, 3.0, "#ff8a5a")
			if G.includes(tops_7, "avocado"):
				ell(ctx_16, (dx_4 + 4.0), -9.0, 3.5, 2.5, "#8ac83a")
			if G.includes(tops_7, "roe"):
				for k_4 in range(0, G.up(4.0)):
					Art.circle(ctx_16, ((dx_4 - 4.0) + (k_4 * 3.0)), (-12.0 + (fmod(k_4, 2.0) * 2.0)), 1.8, "#ff5a1a")
	var _t24 = func(ctx_17 = null):
		ell(ctx_17, 0.0, -4.0, 44.0, 14.0, rad(ctx_17, 0.0, -4.0, 46.0, [[0.0, "#d8402a"], [1.0, "#8a1a10"]], -10.0, -4.0), OUT)
		for _t23 in [[-20.0, -6.0], [-6.0, -10.0], [10.0, -4.0], [22.0, -8.0], [0.0, 0.0]]:
			var bx = G.at(_t23, 0)
			var by = G.at(_t23, 1)
			ell(ctx_17, bx, by, 5.0, 3.5, "#5a1a10")
		ell(ctx_17, 8.0, -8.0, 12.0, 5.0, "#fff6e0")
		ctx_17.fillStyle = "#3a9a3a"
		ctx_17.fillRect(-14.0, -12.0, 4.0, 3.0)
		ctx_17.fillRect(18.0, -4.0, 4.0, 3.0)
		ctx_17.beginPath()
		ctx_17.moveTo(-45.0, -4.0)
		ctx_17.lineTo(45.0, -4.0)
		ctx_17.quadraticCurveTo(42.0, 34.0, 0.0, 34.0)
		ctx_17.quadraticCurveTo(-42.0, 34.0, -45.0, -4.0)
		ctx_17.fillStyle = lin(ctx_17, -45.0, 0.0, 45.0, 0.0, [[0.0, "#c86a1a"], [0.35, "#ffb04a"], [1.0, "#9a4a0a"]])
		ctx_17.fill()
		ctx_17.lineWidth = 2.5
		ctx_17.strokeStyle = "#5a2a0a"
		ctx_17.stroke()
		ctx_17.fillStyle = "#fff"
		var i_11 = -3.0
		while (i_11 <= 3.0):
			ctx_17.fillRect(((i_11 * 10.0) - 2.0), 10.0, 4.0, 4.0)
			# next
			i_11 += 1.0
		shine(ctx_17, -26.0, 6.0, 8.0, 4.0, 0.5)
	G.o_assign(food, {"pizza": _t10, "garlic": _t11, "pasta": _t13, "taco": _t15, "churros": _t16, "gyoza": _t18, "onigiri": _t19, "hotdog": _t20, "donut": _t21, "sushi": _t22, "chili": _t24})
	THEMES = {"steel": {"top": ["#f6f9fc", "#c2cbd6"], "well": ["#7f8b9b", "#c9d1db"], "front": ["#8792a2", "#4a5464"], "edge": "#3e4756", "trim": "#ffffff"}, "stone": {"top": ["#f6f0e8", "#d8cfc2"], "well": ["#6a5a4e", "#8a7868"], "front": ["#b0502e", "#6e2a14"], "edge": "#4a1e0e", "trim": "#f2d0a0"}, "tile": {"top": ["#fff6e0", "#f0d9a8"], "well": ["#3a7a8a", "#6ab0c0"], "front": ["#1f5aa8", "#123a72"], "edge": "#0e2a52", "trim": "#ffd23a"}, "wood": {"top": ["#d8a46a", "#a8703a"], "well": ["#3a2416", "#5a3a22"], "front": ["#6a3a1a", "#3a1e0a"], "edge": "#2a1408", "trim": "#e8c27a"}}
	Art.THEMES = THEMES
	OUT_2 = "#5a2e12"
	DEFAULT = {"crepe": ["strawberry", "chocsauce"], "waffle": ["berries", "cream"], "kebab": ["onion", "tomato"], "dumpling": ["soy", "scallion"], "pho": ["basil", "lime"], "curry": ["naan", "coriander"], "fishchips": ["lemon", "peas"], "bbq": ["bbqsauce", "pickle"], "paella": ["shrimp", "lemon"], "icecream": ["cherry", "sprinkles"]}
	var _t26 = func(ctx_18 = null, o_15 = null):
		ctx_18.beginPath()
		ctx_18.moveTo(-40.0, 20.0)
		ctx_18.quadraticCurveTo(-30.0, -26.0, 0.0, -30.0)
		ctx_18.quadraticCurveTo(30.0, -26.0, 40.0, 20.0)
		ctx_18.closePath()
		ctx_18.fillStyle = cookCol(o_15, "#fff2cc", "#e8b060")
		ctx_18.fill()
		ctx_18.lineWidth = 2.5
		ctx_18.strokeStyle = OUT_2
		ctx_18.stroke()
		ctx_18.fillStyle = "rgba(160,90,20,.35)"
		for _t25 in [[-18.0, 4.0], [10.0, -10.0], [20.0, 10.0], [-4.0, -18.0]]:
			var x_2 = G.at(_t25, 0)
			var y_2 = G.at(_t25, 1)
			ctx_18.beginPath()
			ctx_18.arc(x_2, y_2, 3.0, 0.0, 7.0)
			ctx_18.fill()
		garnish(ctx_18, o_15, "crepe", [[-12.0, -6.0], [12.0, -4.0], [0.0, 8.0]])
	var _t27 = func(ctx_19 = null, o_16 = null):
		Art.rr(ctx_19, -38.0, -30.0, 76.0, 60.0, 10.0)
		ctx_19.fillStyle = cookCol(o_16, "#fff0b0", "#e8a030")
		ctx_19.fill()
		ctx_19.lineWidth = 2.5
		ctx_19.strokeStyle = OUT_2
		ctx_19.stroke()
		ctx_19.strokeStyle = "rgba(120,60,10,.45)"
		ctx_19.lineWidth = 3.0
		var i_12 = -2.0
		while (i_12 <= 2.0):
			ctx_19.beginPath()
			ctx_19.moveTo((i_12 * 13.0), -28.0)
			ctx_19.lineTo((i_12 * 13.0), 28.0)
			ctx_19.stroke()
			ctx_19.beginPath()
			ctx_19.moveTo(-36.0, (i_12 * 11.0))
			ctx_19.lineTo(36.0, (i_12 * 11.0))
			ctx_19.stroke()
			# next
			i_12 += 1.0
		garnish(ctx_19, o_16, "waffle", [[-14.0, -8.0], [12.0, -10.0], [0.0, 10.0]], 0.6)
	var _t28 = func(ctx_20 = null, o_17 = null):
		ctx_20.beginPath()
		ctx_20.moveTo(-30.0, -30.0)
		ctx_20.lineTo(30.0, -30.0)
		ctx_20.lineTo(10.0, 34.0)
		ctx_20.lineTo(-10.0, 34.0)
		ctx_20.closePath()
		ctx_20.fillStyle = "#f2dca8"
		ctx_20.fill()
		ctx_20.lineWidth = 2.5
		ctx_20.strokeStyle = OUT_2
		ctx_20.stroke()
		ell_2(ctx_20, 0.0, -22.0, 26.0, 10.0, cookCol(o_17, "#d88070", "#7a3a1a"), OUT_2, 2.0)
		for x_3 in [-14.0, 0.0, 14.0]:
			ell_2(ctx_20, x_3, -24.0, 6.0, 4.0, cookCol(o_17, "#e8a090", "#9a4a20"))
		garnish(ctx_20, o_17, "kebab", [[-12.0, -30.0], [12.0, -30.0], [0.0, -18.0]], 0.5)
	var _t30 = func(ctx_21 = null, o_18 = null):
		ell_2(ctx_21, 0.0, 14.0, 44.0, 14.0, "#c8a060", "#6a4a20")
		for _t29 in [[-20.0, 0.0], [0.0, -8.0], [20.0, 0.0]]:
			var x_4 = G.at(_t29, 0)
			var y_3 = G.at(_t29, 1)
			ctx_21.beginPath()
			ctx_21.moveTo((x_4 - 15.0), (y_3 + 8.0))
			ctx_21.quadraticCurveTo((x_4 - 15.0), (y_3 - 16.0), x_4, (y_3 - 16.0))
			ctx_21.quadraticCurveTo((x_4 + 15.0), (y_3 - 16.0), (x_4 + 15.0), (y_3 + 8.0))
			ctx_21.closePath()
			ctx_21.fillStyle = ("#6a5a4a" if G.t(o_18.get("burnt")) else lin(ctx_21, 0.0, (y_3 - 16.0), 0.0, (y_3 + 8.0), [[0.0, "#ffffff"], [1.0, "#efe6d6"]]))
			ctx_21.fill()
			ctx_21.lineWidth = 2.0
			ctx_21.strokeStyle = "#8a7a60"
			ctx_21.stroke()
		garnish(ctx_21, o_18, "dumpling", [[-24.0, 14.0], [24.0, 14.0], [0.0, 10.0]], 0.5)
	var _t31 = func(ctx_22 = null, o_19 = null):
		ell_2(ctx_22, 0.0, -4.0, 44.0, 14.0, rad(ctx_22, 0.0, -4.0, 46.0, [[0.0, "#f0c070"], [1.0, "#c08030"]], -10.0, -4.0), OUT_2)
		ctx_22.strokeStyle = "#fff6dc"
		ctx_22.lineWidth = 3.0
		for i_13 in range(0, G.up(5.0)):
			ctx_22.beginPath()
			ctx_22.ellipse((-4.0 + (i_13 * 2.0)), -4.0, (26.0 - (i_13 * 4.0)), (7.0 - i_13), 0.2, 0.0, (PI * 1.5))
			ctx_22.stroke()
		garnish(ctx_22, o_19, "pho", [[-18.0, -8.0], [16.0, -8.0], [0.0, -2.0]], 0.6)
		bowl(ctx_22, "#2a7a3a", "#5ad06a", "#1a5a2a")
	var _t33 = func(ctx_23 = null, o_20 = null):
		ell_2(ctx_23, 0.0, -4.0, 44.0, 14.0, rad(ctx_23, 0.0, -4.0, 46.0, [[0.0, "#ffb030"], [1.0, "#d86a10"]], -10.0, -4.0), OUT_2)
		ell_2(ctx_23, 18.0, -6.0, 16.0, 7.0, "#fffaf0")
		for _t32 in [[-20.0, -6.0], [-6.0, -2.0], [-14.0, -10.0]]:
			var x_5 = G.at(_t32, 0)
			var y_4 = G.at(_t32, 1)
			ell_2(ctx_23, x_5, y_4, 5.0, 4.0, "#a85020")
		garnish(ctx_23, o_20, "curry", [[-30.0, -14.0], [-4.0, -8.0], [10.0, -2.0]], 0.55)
		bowl(ctx_23, "#c8a050", "#f0d080", "#8a6a20")
	var _t34 = func(ctx_24 = null, o_21 = null):
		ctx_24.beginPath()
		ctx_24.moveTo(-40.0, -6.0)
		ctx_24.lineTo(40.0, -6.0)
		ctx_24.lineTo(30.0, 34.0)
		ctx_24.lineTo(-30.0, 34.0)
		ctx_24.closePath()
		ctx_24.fillStyle = "#f4f0e0"
		ctx_24.fill()
		ctx_24.lineWidth = 2.0
		ctx_24.strokeStyle = "#8a8a7a"
		ctx_24.stroke()
		for i_14 in range(0, G.up(6.0)):
			ctx_24.fillStyle = cookCol(o_21, "#fff5c4", "#f0b030")
			ctx_24.fillRect((10.0 + (i_14 * 5.0)), (-28.0 + (fmod(i_14, 2.0) * 4.0)), 5.0, 26.0)
		ctx_24.beginPath()
		ctx_24.ellipse(-10.0, -10.0, 26.0, 13.0, -0.2, 0.0, 7.0)
		ctx_24.fillStyle = cookCol(o_21, "#fff0b0", "#d8902a")
		ctx_24.fill()
		ctx_24.lineWidth = 2.0
		ctx_24.strokeStyle = OUT_2
		ctx_24.stroke()
		garnish(ctx_24, o_21, "fishchips", [[-24.0, -16.0], [-4.0, -22.0], [20.0, 8.0]], 0.5)
	var _t35 = func(ctx_25 = null, o_22 = null):
		Art.rr(ctx_25, -42.0, -8.0, 84.0, 30.0, 8.0)
		ctx_25.fillStyle = "#c8905a"
		ctx_25.fill()
		ctx_25.lineWidth = 2.0
		ctx_25.strokeStyle = OUT_2
		ctx_25.stroke()
		Art.rr(ctx_25, -34.0, -24.0, 68.0, 26.0, 12.0)
		ctx_25.fillStyle = cookCol(o_22, "#d88070", "#6a2a10")
		ctx_25.fill()
		ctx_25.lineWidth = 2.5
		ctx_25.strokeStyle = "#3a1206"
		ctx_25.stroke()
		ctx_25.strokeStyle = "#fff4e0"
		ctx_25.lineWidth = 4.0
		for x_6 in [-20.0, -6.0, 8.0, 22.0]:
			ctx_25.beginPath()
			ctx_25.moveTo(x_6, -26.0)
			ctx_25.lineTo(x_6, -30.0)
			ctx_25.stroke()
		garnish(ctx_25, o_22, "bbq", [[-14.0, -12.0], [24.0, 8.0], [-26.0, 8.0]], 0.55)
	var _t37 = func(ctx_26 = null, o_23 = null):
		ell_2(ctx_26, 0.0, 4.0, 46.0, 26.0, "#3a3a3a", "#111")
		for x_7 in [-50.0, 50.0]:
			ctx_26.fillStyle = "#3a3a3a"
			ctx_26.fillRect((x_7 - 6.0), 0.0, 12.0, 6.0)
		ell_2(ctx_26, 0.0, 2.0, 40.0, 21.0, ("#5a3a10" if G.t(o_23.get("burnt")) else rad(ctx_26, 0.0, 0.0, 40.0, [[0.0, "#ffd23a"], [1.0, "#f0a010"]])))
		ctx_26.fillStyle = "#e8402a"
		for _t36 in [[-20.0, 6.0], [14.0, -6.0], [24.0, 10.0], [-8.0, -10.0]]:
			var x_8 = G.at(_t36, 0)
			var y_5 = G.at(_t36, 1)
			ctx_26.fillRect(x_8, y_5, 6.0, 3.0)
		garnish(ctx_26, o_23, "paella", [[-16.0, -2.0], [16.0, 4.0], [0.0, 12.0]], 0.6)
	var _t39 = func(ctx_27 = null, o_24 = null):
		ctx_27.beginPath()
		ctx_27.moveTo(-36.0, 0.0)
		ctx_27.lineTo(36.0, 0.0)
		ctx_27.lineTo(26.0, 34.0)
		ctx_27.lineTo(-26.0, 34.0)
		ctx_27.closePath()
		ctx_27.fillStyle = lin(ctx_27, -36.0, 0.0, 36.0, 0.0, [[0.0, "#c8e8ff"], [0.4, "#ffffff"], [1.0, "#9ac8e8"]])
		ctx_27.fill()
		ctx_27.lineWidth = 2.5
		ctx_27.strokeStyle = "#4a7a9a"
		ctx_27.stroke()
		var c_11 = (o_24.get("cook") if o_24.get("cook") != null else 1.0)
		var melt = o_24.get("burnt")
		for _t38 in [[-14.0, -8.0, "#ffb0d0"], [14.0, -8.0, "#fff4dc"], [0.0, -24.0, "#a8e0ff"]]:
			var x_9 = G.at(_t38, 0)
			var y_6 = G.at(_t38, 1)
			var col = G.at(_t38, 2)
			ell_2(ctx_27, x_9, (y_6 + (10.0 if G.t(melt) else 0.0)), (17.0 * (0.6 + (0.4 * c_11))), ((8.0 if G.t(melt) else 15.0) * (0.6 + (0.4 * c_11))), col, "rgba(0,0,0,.25)", 1.5)
		garnish(ctx_27, o_24, "icecream", [[0.0, -40.0], [-12.0, -14.0], [12.0, -18.0]], 0.55)
	F = {"crepe": _t26, "waffle": _t27, "kebab": _t28, "dumpling": _t30, "pho": _t31, "curry": _t33, "fishchips": _t34, "bbq": _t35, "paella": _t37, "icecream": _t39}
	ICON = {"strawberry": ["berry", "#e8262a", "#ffe14d"], "banana": ["slice", "#fff3a0", "#e8c62a"], "chocsauce": ["drizzle", "#5a2a10", "#3a1a08"], "berries": ["dots", "#4a3ac8", "#e8262a"], "cream": ["swirl", "#ffffff", "#d8dee8"], "syrup": ["drizzle", "#d8901a", "#a8600a"], "chilli": ["pepper", "#e8201a", "#3a9a3a"], "soy": ["drop", "#3a1a08", "#1a0a04"], "chillioil": ["drop", "#e8401a", "#a8200a"], "scallion": ["rings", "#5ad04a", "#2a8a1a"], "basil": ["leaf", "#3aa83a", "#1a6a1a"], "lime": ["slice", "#9ae04a", "#4a9a1a"], "beef": ["strip", "#a8505a", "#6a2a2a"], "naan": ["flat", "#f0d090", "#c08a3a"], "coriander": ["leaf", "#4ac84a", "#2a8a2a"], "yogurt": ["swirl", "#fffaf0", "#e8e0d0"], "lemon": ["slice", "#fff07a", "#e8c62a"], "peas": ["dots", "#6ad04a", "#3a9a2a"], "tartar": ["swirl", "#f4f0d8", "#c8c0a0"], "bbqsauce": ["drizzle", "#6a1a0a", "#3a0a04"], "coleslaw": ["shred", "#f4f0e0", "#e8a050"], "pickle": ["slice", "#7ab03a", "#4a7a1a"], "shrimp": ["shrimp", "#ff8a5a", "#d8502a"], "mussel": ["shell", "#2a2a4a", "#ff9a5a"], "cherry": ["cherry", "#d8101a", "#3a9a3a"]}

static func lin(_ctx = null, x0 = null, y0 = null, x1 = null, y1 = null, stops = null):
	var g := Canvas.Grad.new(); g.a = Vector2(x0, y0); g.b = Vector2(x1, y1); g.stops = stops
	return g

static func rad(_ctx = null, x = null, y = null, r = null, stops = null, _fx = null, _fy = null):
	var g := Canvas.Grad.new(); g.radial = true; g.a = Vector2(x, y); g.r = r; g.r0 = r * 0.05; g.stops = stops
	return g

static func ell(ctx = null, x = null, y = null, rx = null, ry = null, fill = null, stroke = null, lw = null):
	if lw == null: lw = 2.5
	ctx.beginPath()
	ctx.ellipse(x, y, rx, ry, 0.0, 0.0, (PI * 2.0))
	if G.t(fill):
		ctx.fillStyle = fill
		ctx.fill()
	if G.t(stroke):
		ctx.lineWidth = lw
		ctx.strokeStyle = stroke
		ctx.stroke()

static func shine(ctx = null, x = null, y = null, rx = null, ry = null, a = null):
	if a == null: a = 0.55
	return ell(ctx, x, y, rx, ry, ("rgba(255,255,255," + G.s(a) + ")"))

static func Art_food(ctx = null, id = null, x = null, y = null, s = null, opts = null):
	if s == null: s = 1.0
	if opts == null: opts = {}
	var img = G.i(Art.images, id)
	if G.t(img):
		var w = (90.0 * s)
		ctx.drawImage(img, (x - (w / 2.0)), (y - (w / 2.0)), w, w)
		return
	if (not G.t(G.i(food, id))):
		return
	ctx.save()
	ctx.translate(x, y)
	ctx.scale(s, s)
	ctx.lineJoin = "round"
	G.c(G.i(food, id), [ctx, opts])
	ctx.restore()

static func Art_topping(ctx = null, id = null, x = null, y = null, s = null):
	if s == null: s = 1.0
	ctx.save()
	ctx.translate(x, y)
	ctx.scale(s, s)
	if (id == "cheese"):
		ctx.fillStyle = lin(ctx, 0.0, -12.0, 0.0, 12.0, [[0.0, "#ffe066"], [1.0, "#ffb300"]])
		ctx.fillRect(-12.0, -12.0, 24.0, 24.0)
		ctx.strokeStyle = "#c98a00"
		ctx.lineWidth = 2.0
		ctx.strokeRect(-12.0, -12.0, 24.0, 24.0)
		ell(ctx, -4.0, -3.0, 3.0, 3.0, "#f2a900")
		ell(ctx, 5.0, 5.0, 2.5, 2.5, "#f2a900")
	if (id == "lettuce"):
		ctx.fillStyle = "#4ccf3a"
		ctx.beginPath()
		var i = 0.0
		while (i <= 10.0):
			var a = (((i / 10.0) * PI) * 2.0)
			var r = (13.0 + (3.0 if G.t(fmod(i, 2.0)) else 0.0))
			ctx.lineTo((cos(a) * r), ((sin(a) * r) * 0.7))
			# next
			i += 1.0
		ctx.fill()
		ctx.strokeStyle = "#2a8a1a"
		ctx.lineWidth = 1.5
		ctx.stroke()
	if (id == "pepperoni"):
		ell(ctx, 0.0, 0.0, 13.0, 13.0, rad(ctx, -3.0, -3.0, 14.0, [[0.0, "#e8443a"], [1.0, "#a01818"]]), "#6a0a0a", 2.0)
		ell(ctx, -4.0, -3.0, 2.5, 2.0, "#ffb0a0")
		ell(ctx, 5.0, 4.0, 2.0, 2.0, "#ffb0a0")
	if (id == "mushroom"):
		ctx.beginPath()
		ctx.arc(0.0, 0.0, 13.0, PI, 0.0)
		ctx.closePath()
		ctx.fillStyle = "#c8a07a"
		ctx.fill()
		ctx.strokeStyle = "#6a4a2a"
		ctx.lineWidth = 2.0
		ctx.stroke()
		ctx.fillStyle = "#f0e0c8"
		ctx.fillRect(-4.0, 0.0, 8.0, 11.0)
		ctx.strokeRect(-4.0, 0.0, 8.0, 11.0)
	if (id == "olive"):
		ell(ctx, 0.0, 0.0, 12.0, 10.0, "#2a2a2a", "#000", 2.0)
		ell(ctx, 0.0, 0.0, 4.0, 3.5, "#c8402a")
		ell(ctx, -5.0, -4.0, 3.0, 2.0, "rgba(255,255,255,.5)")
	if (id == "salsa"):
		ell(ctx, 0.0, 0.0, 13.0, 11.0, "#e0301a", "#8a1a0a", 2.0)
		for _t1 in [[-5.0, -3.0], [4.0, 2.0], [-1.0, 5.0]]:
			var a_2 = G.at(_t1, 0)
			var b = G.at(_t1, 1)
			ell(ctx, a_2, b, 2.5, 2.0, "#ffe0a0")
		ctx.fillStyle = "#3a9a3a"
		ctx.fillRect(3.0, -6.0, 4.0, 3.0)
	if (id == "guac"):
		ell(ctx, 0.0, 0.0, 13.0, 11.0, rad(ctx, -3.0, -3.0, 14.0, [[0.0, "#b8f070"], [1.0, "#5aa02a"]]), "#2a6a1a", 2.0)
		ell(ctx, 3.0, 2.0, 2.0, 2.0, "#2a6a1a")
	if (id == "sourcream"):
		ctx.beginPath()
		ctx.moveTo(-13.0, 8.0)
		ctx.quadraticCurveTo(-12.0, -6.0, 0.0, -13.0)
		ctx.quadraticCurveTo(12.0, -6.0, 13.0, 8.0)
		ctx.closePath()
		ctx.fillStyle = "#ffffff"
		ctx.fill()
		ctx.strokeStyle = "#9aa8b6"
		ctx.lineWidth = 2.0
		ctx.stroke()
	if (id == "egg"):
		ell(ctx, 0.0, 0.0, 13.0, 11.0, "#fffaf0", "#8a7a60", 2.0)
		ell(ctx, 0.0, 0.0, 6.5, 6.0, rad(ctx, 0.0, 0.0, 7.0, [[0.0, "#ffd23a"], [1.0, "#ff8a00"]]))
	if (id == "nori"):
		ctx.fillStyle = "#1f3a2a"
		ctx.fillRect(-9.0, -13.0, 18.0, 26.0)
		ctx.strokeStyle = "#0a1a10"
		ctx.lineWidth = 2.0
		ctx.strokeRect(-9.0, -13.0, 18.0, 26.0)
		ctx.strokeStyle = "#3a6a4a"
		ctx.beginPath()
		ctx.moveTo(-5.0, -8.0)
		ctx.lineTo(-5.0, 8.0)
		ctx.stroke()
	if (id == "pork"):
		ell(ctx, 0.0, 0.0, 13.0, 11.0, "#f2c8a0", "#8a4a2a", 2.0)
		ell(ctx, 0.0, 0.0, 8.0, 6.5, "#e8a080")
		ell(ctx, 0.0, 0.0, 3.5, 3.0, "#f8e0d0")
	if ((id == "ketchup") or (id == "mustard")):
		var col = ("#d8201a" if (id == "ketchup") else "#ffd21a")
		Art.rr(ctx, -8.0, -12.0, 16.0, 24.0, 5.0)
		ctx.fillStyle = col
		ctx.fill()
		ctx.lineWidth = 2.0
		ctx.strokeStyle = "rgba(0,0,0,.4)"
		ctx.stroke()
		ctx.fillStyle = "#fff"
		ctx.fillRect(-3.0, -18.0, 6.0, 7.0)
	if (id == "onion"):
		ell(ctx, 0.0, 0.0, 12.0, 10.0, "#fff4e8", "#a888c8", 2.0)
		ell(ctx, 0.0, 0.0, 7.0, 6.0, null, "#a888c8", 1.5)
		ell(ctx, 0.0, 0.0, 3.0, 2.5, null, "#a888c8", 1.2)
	if (id == "chocolate"):
		Art.rr(ctx, -11.0, -9.0, 22.0, 18.0, 3.0)
		ctx.fillStyle = "#6a3a1a"
		ctx.fill()
		ctx.strokeStyle = "#3a1a08"
		ctx.lineWidth = 2.0
		ctx.stroke()
		ctx.beginPath()
		ctx.moveTo(0.0, -9.0)
		ctx.lineTo(0.0, 9.0)
		ctx.moveTo(-11.0, 0.0)
		ctx.lineTo(11.0, 0.0)
		ctx.stroke()
	if (id == "pinkglaze"):
		ell(ctx, 0.0, 2.0, 13.0, 9.0, "#ff8ac8", "#c8408a", 2.0)
		ell(ctx, -4.0, -1.0, 4.0, 2.0, "rgba(255,255,255,.6)")
	if (id == "sprinkles"):
		var cols = ["#ff3b6b", "#22c4ff", "#ffe14d", "#39d97a"]
		for i_2 in range(0, G.up(8.0)):
			ctx.save()
			ctx.translate((-8.0 + (fmod(i_2, 4.0) * 5.5)), (-4.0 + (floor((i_2 / 4.0)) * 8.0)))
			ctx.rotate(i_2)
			ctx.fillStyle = G.i(cols, fmod(i_2, 4.0))
			ctx.fillRect(-4.0, -1.5, 8.0, 3.0)
			ctx.restore()
	if (id == "salmon"):
		ell(ctx, 0.0, 0.0, 13.0, 8.0, "#ff8a5a", "#c8502a", 2.0)
		ctx.strokeStyle = "#ffd0b0"
		ctx.lineWidth = 1.5
		for k in [-5.0, 0.0, 5.0]:
			ctx.beginPath()
			ctx.moveTo((k - 2.0), -6.0)
			ctx.lineTo((k + 2.0), 6.0)
			ctx.stroke()
	if (id == "avocado"):
		ell(ctx, 0.0, 0.0, 10.0, 13.0, "#c8e87a", "#3a6a1a", 2.0)
		ell(ctx, 0.0, 3.0, 5.0, 5.0, "#8a5a2a")
	if (id == "roe"):
		for i_3 in range(0, G.up(7.0)):
			Art.circle(ctx, (-7.0 + (fmod(i_3, 4.0) * 4.5)), (-3.0 + (floor((i_3 / 4.0)) * 6.0)), 3.0, "#ff5a1a", "#b8300a", 1.0)
	if (id == "tomato"):
		ell(ctx, 0.0, 0.0, 13.0, 13.0, rad(ctx, 0.0, 0.0, 14.0, [[0.0, "#ff7a6a"], [1.0, "#d42a1c"]]), "#8a1a10", 2.0)
		ell(ctx, -4.0, 0.0, 3.0, 4.0, "#ffd0c0")
		ell(ctx, 4.0, 0.0, 3.0, 4.0, "#ffd0c0")
	ctx.restore()

static func Art_noodles(ctx = null, x = null, y = null, r = null, soggy = null):
	ctx.save()
	ctx.lineWidth = 3.2
	ctx.lineCap = "round"
	for k in range(0, G.up(4.0)):
		ctx.strokeStyle = ("#d9cfa0" if G.t(soggy) else ("#ffe07a" if G.t(fmod(k, 2.0)) else "#ffd04a"))
		ctx.beginPath()
		var i = 0.0
		while (i <= 12.0):
			var px = ((x - r) + (((2.0 * r) * i) / 12.0))
			var py = (((y - 7.0) + (k * 5.0)) + (sin(((i * 1.4) + k)) * 4.0))
			if G.t(i):
				ctx.lineTo(px, py)
			else:
				ctx.moveTo(px, py)
			# next
			i += 1.0
		ctx.stroke()
	ctx.restore()

static func Art_person(ctx = null, x = null, y = null, look = null, mood = null, t = null):
	ctx.save()
	ctx.translate(x, y)
	ell(ctx, 0.0, 94.0, 46.0, 10.0, "rgba(0,0,0,.18)")
	Art.rr(ctx, -42.0, 26.0, 84.0, 72.0, 28.0)
	ctx.fillStyle = lin(ctx, -42.0, 0.0, 42.0, 0.0, [[0.0, look.get("shirt")], [0.4, Art.lerpColor(look.get("shirt"), "#ffffff", 0.3)], [1.0, Art.lerpColor(look.get("shirt"), "#000000", 0.25)]])
	ctx.fill()
	ctx.lineWidth = 2.5
	ctx.strokeStyle = OUT
	ctx.stroke()
	ctx.beginPath()
	ctx.arc(0.0, -10.0, 40.0, 0.0, (PI * 2.0))
	ctx.fillStyle = rad(ctx, 0.0, -10.0, 44.0, [[0.0, Art.lerpColor(look.get("skin"), "#ffffff", 0.25)], [1.0, Art.lerpColor(look.get("skin"), "#000000", 0.18)]], -12.0, -14.0)
	ctx.fill()
	ctx.stroke()
	ctx.fillStyle = look.get("hair")
	ctx.beginPath()
	ctx.arc(0.0, -14.0, 41.0, (PI * 1.05), (PI * 1.95))
	ctx.closePath()
	ctx.fill()
	ctx.stroke()
	shine(ctx, -12.0, -36.0, 12.0, 5.0, 0.25)
	if G.t(look.get("cap")):
		ell(ctx, 0.0, -40.0, 56.0, 12.0, lin(ctx, 0.0, -52.0, 0.0, -28.0, [[0.0, "#fff3c4"], [1.0, "#e6c070"]]), OUT)
		ctx.beginPath()
		ctx.ellipse(0.0, -44.0, 30.0, 24.0, 0.0, PI, 0.0)
		ctx.fillStyle = "#ffe8a0"
		ctx.fill()
		ctx.stroke()
		ctx.fillStyle = look.get("cap")
		ctx.fillRect(-30.0, -50.0, 60.0, 7.0)
	var eyeY = -6.0
	if (mood == "happy"):
		ctx.lineWidth = 3.5
		ctx.strokeStyle = "#2a1408"
		for ex in [-14.0, 14.0]:
			ctx.beginPath()
			ctx.arc(ex, (eyeY + 3.0), 6.0, (PI * 1.1), (PI * 1.9))
			ctx.stroke()
	else:
		for ex_2 in [-14.0, 14.0]:
			ell(ctx, ex_2, eyeY, 5.5, 6.5, "#2a1408")
			ell(ctx, (ex_2 + 1.5), (eyeY - 2.0), 1.8, 1.8, "#fff")
		if (mood == "angry"):
			ctx.lineWidth = 3.5
			ctx.strokeStyle = "#2a1408"
			ctx.beginPath()
			ctx.moveTo(-22.0, -20.0)
			ctx.lineTo(-8.0, -14.0)
			ctx.moveTo(22.0, -20.0)
			ctx.lineTo(8.0, -14.0)
			ctx.stroke()
	for cx in [-26.0, 26.0]:
		ell(ctx, cx, 6.0, 7.0, 4.0, "rgba(255,110,110,.35)")
	ctx.lineWidth = 3.5
	ctx.strokeStyle = "#2a1408"
	ctx.beginPath()
	if (mood == "happy"):
		ctx.arc(0.0, 8.0, 11.0, (0.15 * PI), (0.85 * PI))
		ctx.fillStyle = "#c0392b"
		ctx.fill()
	else:
		if (mood == "ok"):
			ctx.arc(0.0, 6.0, 8.0, (0.25 * PI), (0.75 * PI))
		else:
			ctx.arc(0.0, 22.0, 9.0, (1.2 * PI), (1.8 * PI))
	ctx.stroke()
	if ((mood == "angry") and (sin((t * 12.0)) > 0.0)):
		Sprites.Art_text(ctx, "💢", 34.0, -44.0, 26.0, "#ff3b3b")
	ctx.restore()

static func palm(ctx = null, x = null, y = null, h = null, lean = null, t = null):
	ctx.save()
	ctx.translate(x, y)
	ctx.strokeStyle = "#9a6a3a"
	ctx.lineWidth = 9.0
	ctx.lineCap = "round"
	ctx.beginPath()
	ctx.moveTo(0.0, 0.0)
	ctx.quadraticCurveTo((lean * 0.4), ((-h) * 0.6), lean, (-h))
	ctx.stroke()
	ctx.translate(lean, (-h))
	var sway = (sin(((t * 0.8) + x)) * 0.05)
	for i in range(0, G.up(7.0)):
		var a = ((((-PI) / 2.0) + ((i - 3.0) * 0.5)) + sway)
		ctx.save()
		ctx.rotate((a + (PI / 2.0)))
		ctx.fillStyle = ("#2f9a3a" if G.t(fmod(i, 2.0)) else "#3fbf4a")
		ctx.beginPath()
		ctx.moveTo(0.0, 0.0)
		ctx.quadraticCurveTo(22.0, -24.0, 6.0, -58.0)
		ctx.quadraticCurveTo(-10.0, -26.0, 0.0, 0.0)
		ctx.fill()
		ctx.restore()
	ctx.restore()

static func umbrella(ctx = null, x = null, y = null, r = null, c1 = null, c2 = null):
	ctx.strokeStyle = "#ddd"
	ctx.lineWidth = 3.0
	ctx.beginPath()
	ctx.moveTo(x, y)
	ctx.lineTo(x, (y + (r * 1.4)))
	ctx.stroke()
	for i in range(0, G.up(6.0)):
		ctx.beginPath()
		ctx.moveTo(x, y)
		ctx.arc(x, (y + (r * 0.35)), r, (PI + ((i * PI) / 6.0)), (PI + (((i + 1.0) * PI) / 6.0)))
		ctx.closePath()
		ctx.fillStyle = (c1 if G.t(fmod(i, 2.0)) else c2)
		ctx.fill()

static func Art_beach(ctx = null, t = null, bottom = null, fever = null):
	var W = CONFIG.W
	ctx.fillStyle = lin(ctx, 0.0, 0.0, 0.0, (bottom * 0.45), [[0.0, ("#ff8ac8" if G.t(fever) else "#3fb6ff")], [1.0, ("#ffd0e8" if G.t(fever) else "#bfeaff")]])
	ctx.fillRect(0.0, 0.0, W, (bottom * 0.45))
	for _t1 in [[90.0, 120.0, 1.0], [400.0, 90.0, 0.8], [260.0, 150.0, 0.6]]:
		var cx = G.at(_t1, 0)
		var cy = G.at(_t1, 1)
		var s = G.at(_t1, 2)
		var dx = (fmod((cx + ((t * 6.0) * s)), (W + 160.0)) - 80.0)
		for _t2 in [[-30.0, 0.0, 22.0], [0.0, -12.0, 28.0], [30.0, 0.0, 22.0]]:
			var ox = G.at(_t2, 0)
			var oy = G.at(_t2, 1)
			var r = G.at(_t2, 2)
			ell(ctx, (dx + (ox * s)), (cy + (oy * s)), (r * s), ((r * s) * 0.85), "rgba(255,255,255,.95)")
	ctx.fillStyle = "#5fbf6a"
	ctx.beginPath()
	ctx.moveTo(0.0, (bottom * 0.45))
	var x = 0.0
	while (x <= W):
		ctx.lineTo(x, (((bottom * 0.45) - 18.0) - (sin((x * 0.012)) * 18.0)))
		# next
		x += 30.0
	ctx.lineTo(W, (bottom * 0.45))
	ctx.fill()
	ctx.fillStyle = lin(ctx, 0.0, (bottom * 0.45), 0.0, (bottom * 0.62), [[0.0, "#18b4d8"], [1.0, "#7fe3e8"]])
	ctx.fillRect(0.0, (bottom * 0.45), W, (bottom * 0.17))
	ctx.strokeStyle = "rgba(255,255,255,.7)"
	ctx.lineWidth = 2.0
	for i in range(0, G.up(9.0)):
		var sx = fmod(((i * 67.0) + (t * 12.0)), W)
		var sy = ((bottom * 0.48) + (fmod(i, 3.0) * 12.0))
		ctx.beginPath()
		ctx.moveTo(sx, sy)
		ctx.lineTo((sx + 18.0), sy)
		ctx.stroke()
	ctx.fillStyle = lin(ctx, 0.0, (bottom * 0.62), 0.0, bottom, [[0.0, "#ffe9b0"], [1.0, "#f2cf86"]])
	ctx.fillRect(0.0, (bottom * 0.62), W, (bottom * 0.38))
	ctx.fillStyle = "rgba(255,255,255,.55)"
	ctx.beginPath()
	ctx.moveTo(0.0, (bottom * 0.62))
	var x_2 = 0.0
	while (x_2 <= W):
		ctx.lineTo(x_2, (((bottom * 0.62) + 4.0) + (sin(((x_2 * 0.05) + (t * 1.5))) * 3.0)))
		# next
		x_2 += 20.0
	ctx.lineTo(W, (bottom * 0.62))
	ctx.fill()
	umbrella(ctx, 110.0, (bottom * 0.6), 30.0, "#ff5a4a", "#ffffff")
	umbrella(ctx, 360.0, (bottom * 0.58), 26.0, "#2fa8ff", "#ffffff")
	palm(ctx, 22.0, (bottom * 0.98), (bottom * 0.62), 30.0, t)
	palm(ctx, (W - 18.0), (bottom * 0.98), (bottom * 0.7), -36.0, t)
	if (W > 700.0):
		umbrella(ctx, 620.0, (bottom * 0.6), 28.0, "#ffd23f", "#ffffff")
		umbrella(ctx, 860.0, (bottom * 0.62), 24.0, "#3fbf4a", "#ffffff")

static func Art_tray(ctx = null, x = null, y = null, w = null, h = null, label = null, color = null):
	ctx.save()
	ctx.shadowColor = "rgba(0,0,0,.35)"
	ctx.shadowBlur = 8.0
	ctx.shadowOffsetY = 4.0
	Art.rr(ctx, x, y, w, h, 18.0)
	ctx.fillStyle = lin(ctx, 0.0, y, 0.0, (y + h), [[0.0, "#f4f7fa"], [0.5, "#c4ccd6"], [1.0, "#8a96a6"]])
	ctx.fill()
	ctx.restore()
	Art.rr(ctx, x, y, w, h, 18.0)
	ctx.lineWidth = 2.5
	ctx.strokeStyle = "#5a6474"
	ctx.stroke()
	Art.rr(ctx, (x + 8.0), (y + 26.0), (w - 16.0), (h - 34.0), 12.0)
	ctx.fillStyle = lin(ctx, 0.0, (y + 26.0), 0.0, (y + h), [[0.0, "#8a96a6"], [1.0, "#c9d1db"]])
	ctx.fill()
	ctx.font = "800 13px \"Trebuchet MS\", system-ui, sans-serif"
	var tw = (ctx.measureText(label).get("width") + 18.0)
	Art.rr(ctx, (x + 10.0), (y + 5.0), tw, 18.0, 9.0)
	ctx.fillStyle = color
	ctx.fill()
	ctx.lineWidth = 1.5
	ctx.strokeStyle = "rgba(0,0,0,.35)"
	ctx.stroke()
	Sprites.Art_text(ctx, label, ((x + 10.0) + (tw / 2.0)), (y + 14.5), 13.0, "#ffffff")

static func Art_plate(ctx = null, x = null, y = null, highlight = null):
	ell(ctx, x, (y + 4.0), 54.0, 17.0, "rgba(0,0,0,.2)")
	ell(ctx, x, y, 54.0, 17.0, lin(ctx, 0.0, (y - 17.0), 0.0, (y + 17.0), [[0.0, "#ffffff"], [1.0, "#d6e2ee"]]), (highlight if G.t(highlight) else "#2f7fd8"), (4.0 if G.t(highlight) else 3.0))
	ell(ctx, x, (y - 1.0), 38.0, 11.0, lin(ctx, 0.0, (y - 11.0), 0.0, (y + 11.0), [[0.0, "#e8f0f8"], [1.0, "#ffffff"]]))

static func Art_counter(ctx = null, y = null, h = null):
	var W = CONFIG.W
	ctx.fillStyle = lin(ctx, 0.0, y, 0.0, (y + h), [[0.0, "#d8925a"], [1.0, "#a8602e"]])
	ctx.fillRect(0.0, y, W, h)
	ctx.strokeStyle = "rgba(90,40,10,.25)"
	ctx.lineWidth = 2.0
	for i in range(1, G.up(5.0)):
		ctx.beginPath()
		ctx.moveTo(0.0, (y + ((i * h) / 5.0)))
		ctx.bezierCurveTo((W * 0.3), ((y + ((i * h) / 5.0)) + 6.0), (W * 0.6), ((y + ((i * h) / 5.0)) - 6.0), W, (y + ((i * h) / 5.0)))
		ctx.stroke()
	ctx.fillStyle = lin(ctx, 0.0, (y - 10.0), 0.0, (y + 6.0), [[0.0, "#ffffff"], [1.0, "#9aa6b4"]])
	ctx.fillRect(0.0, (y - 8.0), W, 12.0)

static func theme():
	return (G.i(THEMES, CONFIG.THEME) if G.t(G.i(THEMES, CONFIG.THEME)) else THEMES.get("steel"))

static func Art_tray_2(ctx = null, x = null, y = null, w = null, h = null, label = null, color = null):
	var T = theme()
	var fh = 18.0
	var top = (h - fh)
	ctx.save()
	ctx.fillStyle = "rgba(0,0,0,.22)"
	ctx.filter = "blur(6px)"
	ctx.beginPath()
	ctx.ellipse((x + (w / 2.0)), ((y + h) + 2.0), (w / 2.0), 8.0, 0.0, 0.0, 7.0)
	ctx.fill()
	ctx.restore()
	Art.rr(ctx, x, (y + 10.0), w, (h - 10.0), 16.0)
	ctx.fillStyle = lin(ctx, 0.0, (y + top), 0.0, (y + h), [[0.0, G.i(T.get("front"), 0.0)], [1.0, G.i(T.get("front"), 1.0)]])
	ctx.fill()
	ctx.lineWidth = 2.5
	ctx.strokeStyle = T.get("edge")
	ctx.stroke()
	if (CONFIG.THEME == "tile"):
		var tx = (x + 8.0)
		while (tx < ((x + w) - 14.0)):
			Art.rr(ctx, tx, ((y + top) + 3.0), 15.0, 12.0, 2.0)
			ctx.fillStyle = ("#f4f0e6" if G.t(fmod((int((tx / 18.0)) | int(0.0)), 2.0)) else "#ffd23a")
			ctx.fill()
			ctx.fillStyle = "#1f5aa8"
			ctx.beginPath()
			ctx.arc((tx + 7.5), ((y + top) + 9.0), 3.0, 0.0, 7.0)
			ctx.fill()
			# next
			tx += 18.0
	else:
		if (CONFIG.THEME == "stone"):
			ctx.strokeStyle = "rgba(60,20,8,.5)"
			ctx.lineWidth = 1.5
			var bx = (x + 6.0)
			while (bx < ((x + w) - 6.0)):
				ctx.beginPath()
				ctx.moveTo(bx, ((y + top) + 2.0))
				ctx.lineTo(bx, ((y + h) - 2.0))
				ctx.stroke()
				# next
				bx += 26.0
		else:
			for hx in [(x + (w * 0.25)), (x + (w * 0.75))]:
				Art.rr(ctx, (hx - 18.0), ((y + top) + 6.0), 36.0, 5.0, 2.5)
				ctx.fillStyle = T.get("trim")
				ctx.fill()
	Art.rr(ctx, x, y, w, top, 16.0)
	ctx.fillStyle = lin(ctx, 0.0, y, 0.0, (y + top), [[0.0, G.i(T.get("top"), 0.0)], [1.0, G.i(T.get("top"), 1.0)]])
	ctx.fill()
	ctx.lineWidth = 2.5
	ctx.strokeStyle = T.get("edge")
	ctx.stroke()
	Art.rr(ctx, (x + 3.0), (y + 2.0), (w - 6.0), 6.0, 3.0)
	ctx.fillStyle = "rgba(255,255,255,.55)"
	ctx.fill()
	if (CONFIG.THEME == "wood"):
		ctx.strokeStyle = "rgba(70,30,8,.25)"
		ctx.lineWidth = 1.5
		for i in range(1, G.up(6.0)):
			var gy = ((y + 6.0) + ((i * (top - 10.0)) / 6.0))
			ctx.beginPath()
			ctx.moveTo((x + 6.0), gy)
			ctx.bezierCurveTo((x + (w * 0.3)), (gy + 3.0), (x + (w * 0.7)), (gy - 3.0), ((x + w) - 6.0), gy)
			ctx.stroke()
	else:
		if (CONFIG.THEME == "stone"):
			ctx.strokeStyle = "rgba(120,100,90,.25)"
			ctx.lineWidth = 1.2
			for i_2 in range(0, G.up(4.0)):
				ctx.beginPath()
				ctx.moveTo(((x + 20.0) + ((i_2 * w) / 4.0)), (y + 4.0))
				ctx.quadraticCurveTo(((x + 40.0) + ((i_2 * w) / 4.0)), (y + (top / 2.0)), ((x + 10.0) + ((i_2 * w) / 4.0)), ((y + top) - 4.0))
				ctx.stroke()
	Art.rr(ctx, (x + 8.0), (y + 26.0), (w - 16.0), (top - 32.0), 12.0)
	ctx.fillStyle = lin(ctx, 0.0, (y + 26.0), 0.0, ((y + top) - 6.0), [[0.0, G.i(T.get("well"), 0.0)], [1.0, G.i(T.get("well"), 1.0)]])
	ctx.fill()
	ctx.save()
	Art.rr(ctx, (x + 8.0), (y + 26.0), (w - 16.0), (top - 32.0), 12.0)
	ctx.clip()
	ctx.fillStyle = "rgba(0,0,0,.28)"
	ctx.fillRect(x, (y + 26.0), w, 7.0)
	ctx.restore()
	ctx.font = "800 13px \"Trebuchet MS\", system-ui, sans-serif"
	var tw = (ctx.measureText(label).get("width") + 18.0)
	Art.rr(ctx, (x + 10.0), (y + 5.0), tw, 18.0, 9.0)
	ctx.fillStyle = color
	ctx.fill()
	ctx.lineWidth = 1.5
	ctx.strokeStyle = "rgba(0,0,0,.35)"
	ctx.stroke()
	Sprites.Art_text(ctx, label, ((x + 10.0) + (tw / 2.0)), (y + 14.5), 13.0, "#ffffff")

static func Art_counter_2(ctx = null, y = null, h = null):
	var W = CONFIG.W
	var th = CONFIG.THEME
	var c = (G.i({"steel": ["#d8925a", "#a8602e"], "stone": ["#f4eee6", "#cfc4b6"], "tile": ["#f8e2b0", "#e0b870"], "wood": ["#9a5a2a", "#5a2e12"]}, th) if G.t(G.i({"steel": ["#d8925a", "#a8602e"], "stone": ["#f4eee6", "#cfc4b6"], "tile": ["#f8e2b0", "#e0b870"], "wood": ["#9a5a2a", "#5a2e12"]}, th)) else ["#d8925a", "#a8602e"])
	ctx.fillStyle = lin(ctx, 0.0, y, 0.0, (y + h), [[0.0, G.i(c, 0.0)], [1.0, G.i(c, 1.0)]])
	ctx.fillRect(0.0, y, W, h)
	ctx.strokeStyle = ("rgba(130,110,100,.22)" if (th == "stone") else "rgba(60,25,5,.25)")
	ctx.lineWidth = 2.0
	for i in range(1, G.up(5.0)):
		ctx.beginPath()
		ctx.moveTo(0.0, (y + ((i * h) / 5.0)))
		ctx.bezierCurveTo((W * 0.3), ((y + ((i * h) / 5.0)) + 6.0), (W * 0.6), ((y + ((i * h) / 5.0)) - 6.0), W, (y + ((i * h) / 5.0)))
		ctx.stroke()
	if (th == "tile"):
		var x = 0.0
		while (x < W):
			ctx.fillStyle = ("#1f5aa8" if G.t(fmod((x / 40.0), 2.0)) else "#e8402a")
			ctx.fillRect(x, ((y + h) - 10.0), 40.0, 10.0)
			# next
			x += 40.0
	var lip = (G.i({"steel": ["#ffffff", "#9aa6b4"], "stone": ["#ffffff", "#b8ab9a"], "tile": ["#ffd23a", "#c8901a"], "wood": ["#e8c27a", "#8a5a2a"]}, th) if G.t(G.i({"steel": ["#ffffff", "#9aa6b4"], "stone": ["#ffffff", "#b8ab9a"], "tile": ["#ffd23a", "#c8901a"], "wood": ["#e8c27a", "#8a5a2a"]}, th)) else ["#ffffff", "#9aa6b4"])
	ctx.fillStyle = lin(ctx, 0.0, (y - 10.0), 0.0, (y + 6.0), [[0.0, G.i(lip, 0.0)], [1.0, G.i(lip, 1.0)]])
	ctx.fillRect(0.0, (y - 8.0), W, 12.0)
	ctx.fillStyle = "rgba(0,0,0,.18)"
	ctx.fillRect(0.0, (y + 4.0), W, 5.0)

static func Art_floor(ctx = null, y = null):
	var W = CONFIG.W
	var H = CONFIG.H
	var th = CONFIG.THEME
	if (th == "wood"):
		ctx.fillStyle = lin(ctx, 0.0, y, 0.0, H, [[0.0, "#7a4a26"], [1.0, "#4a2a14"]])
		ctx.fillRect(0.0, y, W, (H - y))
		ctx.strokeStyle = "rgba(0,0,0,.3)"
		ctx.lineWidth = 2.0
		var yy = y
		while (yy < H):
			ctx.beginPath()
			ctx.moveTo(0.0, yy)
			ctx.lineTo(W, yy)
			ctx.stroke()
			var xx = (fmod((yy / 22.0), 2.0) * 60.0)
			while (xx < W):
				ctx.beginPath()
				ctx.moveTo(xx, yy)
				ctx.lineTo(xx, (yy + 22.0))
				ctx.stroke()
				# next
				xx += 120.0
			# next
			yy += 22.0
	else:
		if (th == "stone"):
			var yy_2 = y
			var r = 0.0
			while (yy_2 < H):
				var xx_2 = ((-fmod(r, 2.0)) * 40.0)
				while (xx_2 < W):
					ctx.fillStyle = ("#c87a52" if G.t(fmod(((xx_2 / 80.0) + r), 2.0)) else "#b0623e")
					ctx.fillRect(xx_2, yy_2, 80.0, 40.0)
					ctx.strokeStyle = "#7a3a1e"
					ctx.lineWidth = 2.0
					ctx.strokeRect(xx_2, yy_2, 80.0, 40.0)
					# next
					xx_2 += 80.0
				# next
				yy_2 += 40.0
				r += 1.0
		else:
			if (th == "tile"):
				var yy_3 = y
				var r_2 = 0.0
				while (yy_3 < H):
					var xx_3 = 0.0
					var c = 0.0
					while (xx_3 < W):
						ctx.fillStyle = ("#f4f0e6" if G.t(fmod((r_2 + c), 2.0)) else "#3a7ac8")
						ctx.fillRect(xx_3, yy_3, 36.0, 36.0)
						ctx.fillStyle = ("#e8402a" if G.t(fmod((r_2 + c), 2.0)) else "#ffd23a")
						ctx.beginPath()
						ctx.arc((xx_3 + 18.0), (yy_3 + 18.0), 5.0, 0.0, 7.0)
						ctx.fill()
						# next
						xx_3 += 36.0
						c += 1.0
					# next
					yy_3 += 36.0
					r_2 += 1.0
			else:
				ctx.fillStyle = lin(ctx, 0.0, y, 0.0, H, [[0.0, "#cfe6f0"], [1.0, "#9cc4d4"]])
				ctx.fillRect(0.0, y, W, (H - y))
				ctx.strokeStyle = "rgba(255,255,255,.6)"
				ctx.lineWidth = 2.0
				var yy_4 = y
				while (yy_4 < H):
					ctx.beginPath()
					ctx.moveTo(0.0, yy_4)
					ctx.lineTo(W, yy_4)
					ctx.stroke()
					# next
					yy_4 += 32.0
				var x = 0.0
				while (x < W):
					ctx.beginPath()
					ctx.moveTo(x, y)
					ctx.lineTo(x, H)
					ctx.stroke()
					# next
					x += 32.0
	ctx.fillStyle = lin(ctx, 0.0, y, 0.0, (y + 30.0), [[0.0, "rgba(0,0,0,.35)"], [1.0, "rgba(0,0,0,0)"]])
	ctx.fillRect(0.0, y, W, 30.0)

static func ell_2(ctx = null, x = null, y = null, rx = null, ry = null, fill = null, stroke = null, lw = null):
	if lw == null: lw = 2.5
	ctx.beginPath()
	ctx.ellipse(x, y, rx, ry, 0.0, 0.0, (PI * 2.0))
	if G.t(fill):
		ctx.fillStyle = fill
		ctx.fill()
	if G.t(stroke):
		ctx.lineWidth = lw
		ctx.strokeStyle = stroke
		ctx.stroke()

static func shine_2(ctx = null, x = null, y = null, rx = null, ry = null, a = null):
	if a == null: a = 0.5
	return ell_2(ctx, x, y, rx, ry, ("rgba(255,255,255," + G.s(a) + ")"))

static func garnish(ctx = null, o = null, id = null, spots = null, s = null):
	if s == null: s = 0.55
	if G.t(o.get("burnt")):
		return
	var _t2 = func(tp, k):
		var _t1 = G.i(spots, fmod(k, G.n(spots)))
		var x = G.at(_t1, 0)
		var y = G.at(_t1, 1)
		Sprites.Art_topping(ctx, tp, x, y, s)
	G.forEach((o.get("tops") if G.t(o.get("tops")) else G.i(DEFAULT, id)), _t2)

static func cookCol(o = null, raw = null, done = null):
	return ("#2a1a10" if G.t(o.get("burnt")) else Art.lerpColor(raw, done, (o.get("cook") if o.get("cook") != null else 1.0)))

static func bowl(ctx = null, c1 = null, c2 = null, c3 = null):
	ctx.beginPath()
	ctx.moveTo(-45.0, -4.0)
	ctx.lineTo(45.0, -4.0)
	ctx.quadraticCurveTo(42.0, 34.0, 0.0, 34.0)
	ctx.quadraticCurveTo(-42.0, 34.0, -45.0, -4.0)
	ctx.fillStyle = lin(ctx, -45.0, 0.0, 45.0, 0.0, [[0.0, c1], [0.35, c2], [1.0, c3]])
	ctx.fill()
	ctx.lineWidth = 2.5
	ctx.strokeStyle = "rgba(0,0,0,.45)"
	ctx.stroke()
	shine_2(ctx, -26.0, 6.0, 8.0, 4.0)

static func Art_food_2(ctx = null, id = null, x = null, y = null, s = null, opts = null):
	if s == null: s = 1.0
	if opts == null: opts = {}
	if (not G.t(G.i(F, id))):
		return Art_food(ctx, id, x, y, s, opts)
	ctx.save()
	ctx.translate(x, y)
	ctx.scale(s, s)
	ctx.lineJoin = "round"
	G.c(G.i(F, id), [ctx, opts])
	ctx.restore()

static func Art_topping_2(ctx = null, id = null, x = null, y = null, s = null):
	if s == null: s = 1.0
	var ic = G.i(ICON, id)
	if (not G.t(ic)):
		return Art_topping(ctx, id, x, y, s)
	var shape = G.at(ic, 0)
	var a = G.at(ic, 1)
	var b = G.at(ic, 2)
	ctx.save()
	ctx.translate(x, y)
	ctx.scale(s, s)
	ctx.lineJoin = "round"
	ctx.lineCap = "round"
	var _t1 = shape
	if _t1 == "berry":
		ctx.beginPath()
		ctx.moveTo(0.0, 13.0)
		ctx.quadraticCurveTo(-14.0, 0.0, -9.0, -8.0)
		ctx.quadraticCurveTo(0.0, -12.0, 9.0, -8.0)
		ctx.quadraticCurveTo(14.0, 0.0, 0.0, 13.0)
		ctx.fillStyle = a
		ctx.fill()
		ctx.lineWidth = 2.0
		ctx.strokeStyle = "#7a0a0a"
		ctx.stroke()
		ctx.fillStyle = b
		for _t2 in [[-4.0, -2.0], [4.0, 0.0], [0.0, 5.0], [-2.0, -6.0], [5.0, -6.0]]:
			var px = G.at(_t2, 0)
			var py = G.at(_t2, 1)
			ctx.fillRect(px, py, 2.0, 2.0)
		ctx.fillStyle = "#3a9a3a"
		ctx.fillRect(-5.0, -13.0, 10.0, 4.0)
	elif _t1 == "slice":
		ell_2(ctx, 0.0, 0.0, 12.0, 12.0, b, "rgba(0,0,0,.35)", 2.0)
		ell_2(ctx, 0.0, 0.0, 9.0, 9.0, a)
		ctx.strokeStyle = b
		ctx.lineWidth = 1.5
		for i in range(0, G.up(6.0)):
			ctx.beginPath()
			ctx.moveTo(0.0, 0.0)
			ctx.lineTo((cos(i) * 8.0), (sin(i) * 8.0))
			ctx.stroke()
	elif _t1 == "drizzle":
		ctx.strokeStyle = a
		ctx.lineWidth = 5.0
		ctx.beginPath()
		var i_2 = 0.0
		while (i_2 <= 6.0):
			ctx.lineTo((-13.0 + (i_2 * 4.3)), (-7.0 if G.t(fmod(i_2, 2.0)) else 7.0))
			# next
			i_2 += 1.0
		ctx.stroke()
		ctx.strokeStyle = "rgba(255,255,255,.3)"
		ctx.lineWidth = 1.5
		ctx.stroke()
	elif _t1 == "dots":
		for _t3 in [[-6.0, -4.0], [5.0, -5.0], [0.0, 4.0], [-7.0, 6.0], [7.0, 5.0]]:
			var px_2 = G.at(_t3, 0)
			var py_2 = G.at(_t3, 1)
			ell_2(ctx, px_2, py_2, 5.0, 5.0, a, b, 1.5)
	elif _t1 == "swirl":
		ell_2(ctx, 0.0, 6.0, 13.0, 6.0, a, b, 2.0)
		ell_2(ctx, 0.0, 0.0, 10.0, 5.0, a, b, 2.0)
		ell_2(ctx, 0.0, -6.0, 6.0, 4.0, a, b, 2.0)
	elif _t1 == "pepper":
		ctx.beginPath()
		ctx.moveTo(-12.0, -6.0)
		ctx.quadraticCurveTo(6.0, -10.0, 12.0, 10.0)
		ctx.quadraticCurveTo(-2.0, 2.0, -12.0, 2.0)
		ctx.closePath()
		ctx.fillStyle = a
		ctx.fill()
		ctx.lineWidth = 1.5
		ctx.strokeStyle = "#7a0a0a"
		ctx.stroke()
		ctx.fillStyle = b
		ctx.fillRect(-15.0, -7.0, 5.0, 5.0)
	elif _t1 == "drop":
		ctx.beginPath()
		ctx.moveTo(0.0, -13.0)
		ctx.quadraticCurveTo(12.0, 4.0, 0.0, 12.0)
		ctx.quadraticCurveTo(-12.0, 4.0, 0.0, -13.0)
		ctx.fillStyle = a
		ctx.fill()
		ctx.lineWidth = 1.5
		ctx.strokeStyle = b
		ctx.stroke()
		ell_2(ctx, -3.0, 2.0, 2.5, 4.0, "rgba(255,255,255,.4)")
	elif _t1 == "rings":
		for _t4 in [[-6.0, -3.0], [6.0, -3.0], [0.0, 6.0]]:
			var px_3 = G.at(_t4, 0)
			var py_3 = G.at(_t4, 1)
			ell_2(ctx, px_3, py_3, 6.0, 5.0, null, b, 2.5)
			ell_2(ctx, px_3, py_3, 3.0, 2.5, a)
	elif _t1 == "leaf":
		for r in [-0.6, 0.6]:
			ctx.save()
			ctx.rotate(r)
			ctx.beginPath()
			ctx.moveTo(0.0, 12.0)
			ctx.quadraticCurveTo(-9.0, 0.0, 0.0, -13.0)
			ctx.quadraticCurveTo(9.0, 0.0, 0.0, 12.0)
			ctx.fillStyle = a
			ctx.fill()
			ctx.strokeStyle = b
			ctx.lineWidth = 1.5
			ctx.stroke()
			ctx.restore()
	elif _t1 == "strip":
		for dy in [-5.0, 4.0]:
			Art.rr(ctx, -12.0, (dy - 3.0), 24.0, 7.0, 3.0)
			ctx.fillStyle = a
			ctx.fill()
			ctx.strokeStyle = b
			ctx.lineWidth = 1.5
			ctx.stroke()
	elif _t1 == "flat":
		ell_2(ctx, 0.0, 0.0, 13.0, 9.0, a, b, 2.0)
		for _t5 in [[-5.0, -2.0], [4.0, 2.0], [0.0, -4.0]]:
			var px_4 = G.at(_t5, 0)
			var py_4 = G.at(_t5, 1)
			ell_2(ctx, px_4, py_4, 2.5, 1.8, b)
	elif _t1 == "shred":
		ctx.strokeStyle = a
		ctx.lineWidth = 3.0
		for i_3 in range(0, G.up(6.0)):
			ctx.beginPath()
			ctx.moveTo((-10.0 + (i_3 * 3.0)), -8.0)
			ctx.lineTo((-6.0 + (i_3 * 3.0)), 8.0)
			ctx.stroke()
		ctx.strokeStyle = b
		ctx.lineWidth = 2.0
		ctx.beginPath()
		ctx.moveTo(-8.0, 4.0)
		ctx.lineTo(8.0, -4.0)
		ctx.stroke()
	elif _t1 == "shrimp":
		ctx.strokeStyle = a
		ctx.lineWidth = 7.0
		ctx.beginPath()
		ctx.arc(0.0, 0.0, 8.0, (PI * 0.2), (PI * 1.6))
		ctx.stroke()
		ctx.strokeStyle = b
		ctx.lineWidth = 1.5
		ctx.stroke()
	elif _t1 == "shell":
		ell_2(ctx, 0.0, 0.0, 7.0, 13.0, a, "#000", 1.5)
		ell_2(ctx, 2.0, 0.0, 3.0, 8.0, b)
	elif _t1 == "cherry":
		ctx.strokeStyle = b
		ctx.lineWidth = 2.0
		ctx.beginPath()
		ctx.moveTo(0.0, -2.0)
		ctx.quadraticCurveTo(2.0, -10.0, 8.0, -13.0)
		ctx.stroke()
		ell_2(ctx, 0.0, 4.0, 9.0, 9.0, rad(ctx, -2.0, 2.0, 10.0, [[0.0, "#ff4a4a"], [1.0, a]]), "#6a0a0a", 1.5)
		ell_2(ctx, -3.0, 1.0, 2.5, 2.0, "rgba(255,255,255,.7)")
	ctx.restore()

