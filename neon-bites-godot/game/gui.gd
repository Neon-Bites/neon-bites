# Made by tools/convert.js from the game code. Change the game there, not here.
class_name GUI
extends RefCounted

static var INK
static var CREAM
static var TROUGH
static var ICONS
static var SHADES

static func setup():
	pass
	INK = "#5a2a0a"
	CREAM = "#fff3dc"
	TROUGH = "#6e330a"
	var _t2 = func(c = null):
		var ribs = [-1.0, -0.5, 0.0, 0.5, 1.0]
		poly(c, [[-9.0, 9.0], [9.0, 9.0], [11.0, 17.0], [-11.0, 17.0]])
		fs(c, "#ffb06a", 4.0)
		c.beginPath()
		c.moveTo(-5.0, 14.0)
		c.lineTo(-17.0, 1.0)
		for _t1 in [[-14.0, -9.0, -21.0, -5.0], [-5.0, -16.0, -12.0, -18.0], [5.0, -16.0, 0.0, -22.0], [14.0, -9.0, 12.0, -18.0], [17.0, 1.0, 21.0, -5.0]]:
			var x = G.at(_t1, 0)
			var y = G.at(_t1, 1)
			var qx = G.at(_t1, 2)
			var qy = G.at(_t1, 3)
			c.quadraticCurveTo(qx, qy, x, y)
		c.lineTo(5.0, 14.0)
		c.closePath()
		fs(c, SkinArt.lin(c, 0.0, -18.0, 0.0, 15.0, [[0.0, "#ffc2dc"], [0.5, "#ff7fb2"], [1.0, "#ff9a5c"]]), 4.0)
		c.beginPath()
		for k in ribs:
			c.moveTo((k * 3.0), 11.0)
			c.lineTo((k * 12.0), (-12.0 + (abs(k) * 9.0)))
		c.lineWidth = 2.0
		c.strokeStyle = "#d8437f"
		c.stroke()
		c.beginPath()
		c.ellipse(-8.0, -8.0, 4.6, 2.4, -0.8, 0.0, 7.0)
		c.fillStyle = "rgba(255,255,255,.85)"
		c.fill()
	var _t3 = func(c_2 = null, off = null):
		starPath(c_2)
		fs(c_2, ("#c9b494" if G.t(off) else SkinArt.lin(c_2, 0.0, -18.0, 0.0, 18.0, [[0.0, "#fff27a"], [0.55, "#ffc81e"], [1.0, "#ff9d0a"]])), 5.0, ("#9a7f5c" if G.t(off) else INK))
		if (not G.t(off)):
			c_2.beginPath()
			c_2.ellipse(-5.0, -4.0, 5.0, 2.6, -0.8, 0.0, 7.0)
			c_2.fillStyle = "rgba(255,255,255,.75)"
			c_2.fill()
	var _t4 = func(c_3 = null):
		Art.rr(c_3, -14.0, -15.0, 28.0, 33.0, 4.0)
		fs(c_3, "#c9661c", 4.0)
		Art.rr(c_3, -10.0, -10.0, 20.0, 24.0, 2.0)
		c_3.fillStyle = "#fff8e8"
		c_3.fill()
		Art.rr(c_3, -7.0, -19.0, 14.0, 8.0, 3.0)
		fs(c_3, "#ffc81e", 3.0)
		for y_2 in [-4.0, 3.0, 10.0]:
			c_3.beginPath()
			c_3.moveTo(-7.0, y_2)
			c_3.lineTo(-5.0, (y_2 + 2.0))
			c_3.lineTo(-2.0, (y_2 - 3.0))
			c_3.lineWidth = 2.5
			c_3.strokeStyle = "#2a9a1a"
			c_3.stroke()
			c_3.beginPath()
			c_3.moveTo(2.0, y_2)
			c_3.lineTo(7.0, y_2)
			c_3.strokeStyle = INK
			c_3.stroke()
	var _t5 = func(c_4 = null):
		Art.rr(c_4, -15.0, -4.0, 30.0, 21.0, 3.0)
		fs(c_4, "#ff4f86", 4.0)
		Art.rr(c_4, -18.0, -10.0, 36.0, 9.0, 3.0)
		fs(c_4, "#ff7aa8", 4.0)
		c_4.fillStyle = "#ffe14d"
		c_4.fillRect(-3.5, -9.0, 7.0, 25.0)
		for s in [-1.0, 1.0]:
			c_4.beginPath()
			c_4.ellipse((s * 7.0), -15.0, 6.5, 4.0, (s * 0.5), 0.0, 7.0)
			fs(c_4, "#ffc81e", 3.0)
	var _t6 = func(c_5 = null):
		for s_2 in [-1.0, 1.0]:
			c_5.beginPath()
			c_5.ellipse((s_2 * 11.0), -7.0, 7.0, 7.0, 0.0, 0.0, 7.0)
			c_5.lineWidth = 7.0
			c_5.strokeStyle = INK
			c_5.stroke()
			c_5.lineWidth = 3.0
			c_5.strokeStyle = "#ffc81e"
			c_5.stroke()
		Art.rr(c_5, -10.0, 13.0, 20.0, 6.0, 2.0)
		fs(c_5, "#c9661c", 3.5)
		Art.rr(c_5, -3.0, 4.0, 6.0, 10.0, 1.0)
		fs(c_5, "#ffb31a", 3.0)
		c_5.beginPath()
		c_5.moveTo(-12.0, -17.0)
		c_5.lineTo(12.0, -17.0)
		c_5.quadraticCurveTo(12.0, 6.0, 0.0, 7.0)
		c_5.quadraticCurveTo(-12.0, 6.0, -12.0, -17.0)
		c_5.closePath()
		fs(c_5, SkinArt.lin(c_5, 0.0, -17.0, 0.0, 8.0, [[0.0, "#fff27a"], [1.0, "#ffa814"]]), 4.0)
		c_5.beginPath()
		c_5.ellipse(-6.0, -9.0, 2.2, 5.0, 0.1, 0.0, 7.0)
		c_5.fillStyle = "rgba(255,255,255,.8)"
		c_5.fill()
	var _t7 = func(c_6 = null):
		for s_3 in [-1.0, 1.0]:
			c_6.beginPath()
			c_6.arc((s_3 * 10.0), -14.0, 5.5, 0.0, 7.0)
			fs(c_6, "#ffb81e", 3.0)
		c_6.beginPath()
		c_6.arc(0.0, 1.0, 15.5, 0.0, 7.0)
		fs(c_6, "#ff5a4a", 4.0)
		c_6.beginPath()
		c_6.arc(0.0, 1.0, 11.0, 0.0, 7.0)
		c_6.fillStyle = "#ffffff"
		c_6.fill()
		c_6.beginPath()
		c_6.moveTo(0.0, -6.0)
		c_6.lineTo(0.0, 1.0)
		c_6.lineTo(5.0, 4.0)
		c_6.lineWidth = 3.2
		c_6.strokeStyle = INK
		c_6.stroke()
	var _t8 = func(c_7 = null):
		c_7.beginPath()
		c_7.moveTo(1.0, -19.0)
		c_7.bezierCurveTo(4.0, -9.0, 16.0, -6.0, 14.0, 6.0)
		c_7.bezierCurveTo(13.0, 15.0, 6.0, 18.0, 0.0, 18.0)
		c_7.bezierCurveTo(-8.0, 18.0, -14.0, 13.0, -14.0, 5.0)
		c_7.bezierCurveTo(-14.0, -1.0, -10.0, -4.0, -9.0, -9.0)
		c_7.bezierCurveTo(-5.0, -7.0, -4.0, -5.0, -4.0, -2.0)
		c_7.bezierCurveTo(0.0, -7.0, 1.0, -12.0, 1.0, -19.0)
		c_7.closePath()
		fs(c_7, SkinArt.lin(c_7, 0.0, -18.0, 0.0, 18.0, [[0.0, "#ff4a2a"], [1.0, "#ff9a1a"]]), 4.0)
		c_7.beginPath()
		c_7.moveTo(1.0, -3.0)
		c_7.bezierCurveTo(3.0, 3.0, 8.0, 4.0, 7.0, 10.0)
		c_7.bezierCurveTo(6.0, 16.0, -6.0, 16.0, -7.0, 10.0)
		c_7.bezierCurveTo(-7.0, 6.0, -1.0, 4.0, 1.0, -3.0)
		c_7.closePath()
		c_7.fillStyle = "#ffe45a"
		c_7.fill()
	var _t9 = func(c_8 = null):
		c_8.beginPath()
		c_8.moveTo(0.0, 16.0)
		c_8.bezierCurveTo(-24.0, 0.0, -18.0, -17.0, -8.0, -15.0)
		c_8.bezierCurveTo(-3.0, -14.0, 0.0, -10.0, 0.0, -7.0)
		c_8.bezierCurveTo(0.0, -10.0, 3.0, -14.0, 8.0, -15.0)
		c_8.bezierCurveTo(18.0, -17.0, 24.0, 0.0, 0.0, 16.0)
		c_8.closePath()
		fs(c_8, SkinArt.lin(c_8, 0.0, -16.0, 0.0, 16.0, [[0.0, "#ff8a9a"], [1.0, "#f0284a"]]), 4.0)
		c_8.beginPath()
		c_8.ellipse(-8.0, -8.0, 4.0, 2.6, -0.7, 0.0, 7.0)
		c_8.fillStyle = "rgba(255,255,255,.8)"
		c_8.fill()
	var _t10 = func(c_9 = null):
		poly(c_9, [[4.0, -19.0], [-12.0, 3.0], [-2.0, 3.0], [-5.0, 19.0], [12.0, -5.0], [2.0, -5.0]])
		fs(c_9, SkinArt.lin(c_9, 0.0, -18.0, 0.0, 18.0, [[0.0, "#fff27a"], [1.0, "#ffa814"]]), 4.5)
	var _t11 = func(c_10 = null):
		c_10.beginPath()
		c_10.ellipse(0.0, 3.0, 19.0, 12.0, 0.0, 0.0, 7.0)
		fs(c_10, "#ffffff", 4.0)
		c_10.beginPath()
		c_10.ellipse(0.0, 2.0, 12.0, 7.0, 0.0, 0.0, 7.0)
		c_10.lineWidth = 2.5
		c_10.strokeStyle = "#6ab0e0"
		c_10.stroke()
	var _t12 = func(c_11 = null):
		c_11.beginPath()
		c_11.moveTo(8.0, 8.0)
		c_11.lineTo(18.0, 17.0)
		c_11.lineWidth = 9.0
		c_11.strokeStyle = INK
		c_11.lineCap = "round"
		c_11.stroke()
		c_11.lineWidth = 4.0
		c_11.strokeStyle = "#e8641c"
		c_11.stroke()
		c_11.beginPath()
		c_11.arc(-3.0, -3.0, 14.0, 0.0, 7.0)
		fs(c_11, "#4a5262", 4.0)
		c_11.beginPath()
		c_11.arc(-3.0, -3.0, 9.5, 0.0, 7.0)
		c_11.fillStyle = "#6a7488"
		c_11.fill()
		c_11.beginPath()
		c_11.arc(-3.0, -3.0, 7.0, 3.4, 4.6)
		c_11.lineWidth = 2.5
		c_11.strokeStyle = "rgba(255,255,255,.7)"
		c_11.stroke()
	var _t14 = func(c_12 = null):
		Art.rr(c_12, -13.0, -9.0, 26.0, 27.0, 7.0)
		fs(c_12, "#c8f0ff", 4.0)
		c_12.save()
		c_12.clip()
		for _t13 in [[-7.0, 14.0], [5.0, 14.0], [-1.0, 6.0], [9.0, 7.0], [-10.0, 5.0]]:
			var x_2 = G.at(_t13, 0)
			var y_3 = G.at(_t13, 1)
			c_12.beginPath()
			c_12.arc(x_2, y_3, 6.0, 0.0, 7.0)
			c_12.fillStyle = "#ff8fbc"
			c_12.fill()
			c_12.lineWidth = 1.6
			c_12.strokeStyle = "#c83a74"
			c_12.stroke()
		c_12.restore()
		Art.rr(c_12, -15.0, -16.0, 30.0, 8.0, 3.0)
		fs(c_12, "#ff6a4a", 3.5)
	var _t15 = func(c_13 = null):
		poly(c_13, [[-12.0, -7.0], [12.0, -7.0], [9.0, 17.0], [-9.0, 17.0]])
		fs(c_13, "#4cc05a", 4.0)
		c_13.beginPath()
		for x_3 in [-4.0, 4.0]:
			c_13.moveTo(x_3, -2.0)
			c_13.lineTo((x_3 * 0.8), 12.0)
		c_13.lineWidth = 2.5
		c_13.strokeStyle = "#2a7a34"
		c_13.stroke()
		Art.rr(c_13, -15.0, -14.0, 30.0, 7.0, 3.0)
		fs(c_13, "#7ae07a", 3.5)
	var _t16 = func(c_14 = null):
		c_14.beginPath()
		c_14.arc(0.0, 0.0, 17.0, 0.0, 7.0)
		fs(c_14, "#ffb03a", 4.0)
		c_14.fillStyle = INK
		for s_4 in [-1.0, 1.0]:
			c_14.beginPath()
			c_14.arc((s_4 * 6.0), -3.0, 2.6, 0.0, 7.0)
			c_14.fill()
		c_14.beginPath()
		c_14.arc(0.0, 12.0, 7.0, 3.9, 5.5)
		c_14.lineWidth = 3.0
		c_14.strokeStyle = INK
		c_14.stroke()
	var _t17 = func(c_15 = null):
		c_15.beginPath()
		c_15.arc(0.0, 0.0, 17.0, 0.0, 7.0)
		fs(c_15, "#ffd23f", 4.0)
		c_15.fillStyle = INK
		for s_5 in [-1.0, 1.0]:
			c_15.beginPath()
			c_15.arc((s_5 * 6.0), -4.0, 2.6, 0.0, 7.0)
			c_15.fill()
		c_15.beginPath()
		c_15.arc(0.0, 1.0, 9.0, 0.35, 2.8)
		c_15.lineWidth = 3.0
		c_15.strokeStyle = INK
		c_15.stroke()
	var _t18 = func(c_16 = null):
		c_16.beginPath()
		c_16.arc(0.0, -5.0, 8.0, PI, 0.0)
		c_16.lineTo(8.0, 2.0)
		c_16.moveTo(-8.0, -5.0)
		c_16.lineTo(-8.0, 2.0)
		c_16.lineCap = "round"
		c_16.lineWidth = 9.0
		c_16.strokeStyle = INK
		c_16.stroke()
		c_16.lineWidth = 4.0
		c_16.strokeStyle = "#e6edf4"
		c_16.stroke()
		Art.rr(c_16, -13.0, -2.0, 26.0, 19.0, 5.0)
		fs(c_16, "#ffc02a", 4.0)
		c_16.beginPath()
		c_16.arc(0.0, 6.0, 3.0, 0.0, 7.0)
		c_16.fillStyle = INK
		c_16.fill()
		c_16.fillRect(-1.3, 6.0, 2.6, 6.0)
	var _t20 = func(c_17 = null):
		for _t19 in G.entries(["#8ee07a", "#fff3c4", "#7ad0f4"]):
			var i = G.at(_t19, 0)
			var col = G.at(_t19, 1)
			var x_4 = (-18.0 + (i * 12.0))
			var d = (4.0 if G.t(fmod(i, 2.0)) else 0.0)
			poly(c_17, [[x_4, (-10.0 + d)], [(x_4 + 12.0), ((-10.0 + 4.0) - d)], [(x_4 + 12.0), ((14.0 + 4.0) - d)], [x_4, (14.0 + d)]])
			fs(c_17, col, 3.5)
		c_17.beginPath()
		c_17.moveTo(3.0, 9.0)
		c_17.bezierCurveTo(-7.0, -4.0, -6.0, -17.0, 3.0, -17.0)
		c_17.bezierCurveTo(12.0, -17.0, 13.0, -4.0, 3.0, 9.0)
		c_17.closePath()
		fs(c_17, "#ff4a4a", 3.5)
		c_17.beginPath()
		c_17.arc(3.0, -8.0, 3.2, 0.0, 7.0)
		c_17.fillStyle = "#ffffff"
		c_17.fill()
	var _t21 = func(c_18 = null):
		poly(c_18, [[0.0, -18.0], [16.0, -2.0], [7.0, -2.0], [7.0, 8.0], [-7.0, 8.0], [-7.0, -2.0], [-16.0, -2.0]])
		fs(c_18, SkinArt.lin(c_18, 0.0, -18.0, 0.0, 10.0, [[0.0, "#b8ff7a"], [1.0, "#4cc832"]]), 4.0)
		Art.rr(c_18, -7.0, 12.0, 14.0, 6.0, 2.0)
		fs(c_18, "#4cc832", 3.5)
	var _t22 = func(c_19 = null):
		c_19.beginPath()
		c_19.moveTo(-11.0, 18.0)
		c_19.lineTo(-11.0, -16.0)
		c_19.lineWidth = 8.0
		c_19.strokeStyle = INK
		c_19.lineCap = "round"
		c_19.stroke()
		c_19.lineWidth = 3.0
		c_19.strokeStyle = "#ffffff"
		c_19.stroke()
		c_19.beginPath()
		c_19.moveTo(-9.0, -16.0)
		c_19.bezierCurveTo(-2.0, -20.0, 6.0, -10.0, 17.0, -15.0)
		c_19.lineTo(17.0, 3.0)
		c_19.bezierCurveTo(6.0, 8.0, -2.0, -2.0, -9.0, 2.0)
		c_19.closePath()
		fs(c_19, "#ff5a6a", 3.5)
		c_19.save()
		c_19.translate(4.0, -6.0)
		c_19.scale(0.36, 0.36)
		starPath(c_19)
		c_19.fillStyle = "#ffffff"
		c_19.fill()
		c_19.restore()
	var _t24 = func(c_20 = null):
		var _t23 = func(c_21 = null):
			c_21.moveTo(14.0, 0.0)
			c_21.lineTo(-9.0, -14.0)
			c_21.lineTo(-9.0, 14.0)
			c_21.closePath()
		return solid(c_20, _t23)
	var _t26 = func(c_22 = null):
		var _t25 = func(c_23 = null):
			for x_5 in [-7.0, 7.0]:
				c_23.moveTo(x_5, -10.0)
				c_23.lineTo(x_5, 10.0)
		return line(c_22, _t25, 7.0)
	var _t29 = func(c_24 = null):
		var _t27 = func(c_25 = null):
			c_25.moveTo(-11.0, -1.0)
			c_25.lineTo(-11.0, 14.0)
			c_25.lineTo(11.0, 14.0)
			c_25.lineTo(11.0, -1.0)
			c_25.closePath()
		solid(c_24, _t27)
		var _t28 = func(c_26 = null):
			c_26.moveTo(0.0, -16.0)
			c_26.lineTo(17.0, 0.0)
			c_26.lineTo(-17.0, 0.0)
			c_26.closePath()
		solid(c_24, _t28)
		c_24.fillStyle = INK
		Art.rr(c_24, -4.0, 4.0, 8.0, 10.0, 2.0)
		c_24.fill()
	var _t31 = func(c_27 = null):
		var _t30 = func(c_28 = null):
			c_28.moveTo(14.0, 0.0)
			c_28.lineTo(-12.0, 0.0)
			c_28.moveTo(-2.0, -11.0)
			c_28.lineTo(-13.0, 0.0)
			c_28.lineTo(-2.0, 11.0)
		return line(c_27, _t30)
	var _t33 = func(c_29 = null):
		var _t32 = func(c_30 = null):
			c_30.moveTo(-5.0, -11.0)
			c_30.lineTo(6.0, 0.0)
			c_30.lineTo(-5.0, 11.0)
		return line(c_29, _t32, 7.0)
	var _t35 = func(c_31 = null):
		var _t34 = func(c_32 = null):
			c_32.moveTo(5.0, -11.0)
			c_32.lineTo(-6.0, 0.0)
			c_32.lineTo(5.0, 11.0)
		return line(c_31, _t34, 7.0)
	var _t39 = func(c_33 = null):
		var _t36 = func(c_34 = null):
			c_34.arc(0.0, 1.0, 12.0, 0.35, 5.0)
		var _t37 = func(c_35 = null):
			c_35.moveTo(16.0, -7.0)
			c_35.lineTo(3.0, -2.0)
			c_35.lineTo(4.0, -18.0)
			c_35.closePath()
		var d_2 = [_t36, _t37]
		c_33.lineCap = "round"
		c_33.lineJoin = c_33.lineCap
		for _t38 in [[11.0, INK], [5.0, "#ffffff"]]:
			var w = G.at(_t38, 0)
			var col_2 = G.at(_t38, 1)
			c_33.beginPath()
			G.c(G.i(d_2, 0.0), [c_33])
			c_33.lineWidth = w
			c_33.strokeStyle = col_2
			c_33.stroke()
			c_33.beginPath()
			G.c(G.i(d_2, 1.0), [c_33])
			c_33.lineWidth = (w - 4.0)
			c_33.stroke()
			c_33.fillStyle = col_2
			c_33.fill()
	var _t42 = func(c_36 = null):
		var _t40 = func(c_37 = null):
			c_37.arc(0.0, -6.0, 7.5, 3.4, 7.2)
			c_37.quadraticCurveTo(0.0, 1.0, 0.0, 5.0)
		line(c_36, _t40, 5.5)
		var _t41 = func(c_38 = null):
			c_38.moveTo(0.0, 14.0)
			c_38.lineTo(0.0, 14.1)
		line(c_36, _t41, 7.0)
	var _t44 = func(c_39 = null):
		var _t43 = func(c_40 = null):
			c_40.moveTo(-12.0, 0.0)
			c_40.lineTo(12.0, 0.0)
			c_40.moveTo(0.0, -12.0)
			c_40.lineTo(0.0, 12.0)
		return line(c_39, _t43, 7.0)
	var _t46 = func(c_41 = null):
		var _t45 = func(c_42 = null):
			c_42.moveTo(-12.0, 0.0)
			c_42.lineTo(12.0, 0.0)
		return line(c_41, _t45, 7.0)
	var _t48 = func(c_43 = null):
		var _t47 = func(c_44 = null):
			c_44.moveTo(-12.0, 1.0)
			c_44.lineTo(-3.0, 10.0)
			c_44.lineTo(13.0, -9.0)
		return line(c_43, _t47, 7.0)
	var _t50 = func(c_45 = null):
		var _t49 = func(c_46 = null):
			c_46.moveTo(-9.0, -9.0)
			c_46.lineTo(9.0, 9.0)
			c_46.moveTo(9.0, -9.0)
			c_46.lineTo(-9.0, 9.0)
		return line(c_45, _t49, 7.0)
	var _t53 = func(c_47 = null):
		var _t51 = func(c_48 = null):
			c_48.moveTo(-15.0, -5.0)
			c_48.lineTo(-8.0, -5.0)
			c_48.lineTo(1.0, -13.0)
			c_48.lineTo(1.0, 13.0)
			c_48.lineTo(-8.0, 5.0)
			c_48.lineTo(-15.0, 5.0)
			c_48.closePath()
		solid(c_47, _t51)
		var _t52 = func(c_49 = null):
			c_49.arc(2.0, 0.0, 7.0, -0.8, 0.8)
			c_49.moveTo((2.0 + (14.0 * cos(-0.8))), (14.0 * sin(-0.8)))
			c_49.arc(2.0, 0.0, 14.0, -0.8, 0.8)
		line(c_47, _t52, 3.5)
	var _t55 = func(c_50 = null):
		for _t54 in [[3.2, INK], [0.0, "#ffffff"]]:
			var d_3 = G.at(_t54, 0)
			var col_3 = G.at(_t54, 1)
			c_50.fillStyle = col_3
			for i_2 in range(0, G.up(8.0)):
				c_50.save()
				c_50.rotate(((i_2 * PI) / 4.0))
				Art.rr(c_50, (-4.0 - d_3), (-17.0 - d_3), (8.0 + (2.0 * d_3)), (12.0 + d_3), 2.0)
				c_50.fill()
				c_50.restore()
			c_50.beginPath()
			c_50.arc(0.0, 0.0, (12.0 + d_3), 0.0, 7.0)
			c_50.fill()
		c_50.beginPath()
		c_50.arc(0.0, 0.0, 5.5, 0.0, 7.0)
		c_50.fillStyle = INK
		c_50.fill()
	var _t59 = func(c_51 = null):
		var _t56 = func(c_52 = null):
			c_52.moveTo(-6.0, 11.0)
			c_52.lineTo(-6.0, -11.0)
			c_52.lineTo(11.0, -15.0)
			c_52.lineTo(11.0, 7.0)
		var d_4 = _t56
		var _t58 = func(r = null):
			for _t57 in [[-10.0, 11.0], [7.0, 7.0]]:
				var x_6 = G.at(_t57, 0)
				var y_4 = G.at(_t57, 1)
				c_51.beginPath()
				c_51.ellipse(x_6, y_4, r, (r * 0.8), -0.3, 0.0, 7.0)
				c_51.fill()
		var dots = _t58
		c_51.fillStyle = INK
		dots.call(8.5)
		line(c_51, d_4, 5.0)
		c_51.fillStyle = "#ffffff"
		dots.call(5.5)
	var _t61 = func(c_53 = null):
		G.c(ICONS.get("music"), [c_53])
		var _t60 = func(c_54 = null):
			c_54.moveTo(-14.0, -13.0)
			c_54.lineTo(15.0, 14.0)
		line(c_53, _t60, 4.0)
	var _t64 = func(c_55 = null):
		var _t62 = func(c_56 = null):
			c_56.moveTo(-15.0, -5.0)
			c_56.lineTo(-8.0, -5.0)
			c_56.lineTo(1.0, -13.0)
			c_56.lineTo(1.0, 13.0)
			c_56.lineTo(-8.0, 5.0)
			c_56.lineTo(-15.0, 5.0)
			c_56.closePath()
		solid(c_55, _t62)
		var _t63 = func(c_57 = null):
			c_57.moveTo(7.0, -5.0)
			c_57.lineTo(16.0, 5.0)
			c_57.moveTo(16.0, -5.0)
			c_57.lineTo(7.0, 5.0)
		line(c_55, _t63, 4.0)
	ICONS = {"coin": _t2, "star": _t3, "mission": _t4, "gift": _t5, "trophy": _t6, "clock": _t7, "flame": _t8, "heart": _t9, "bolt": _t10, "plate": _t11, "pan": _t12, "jar": _t14, "trash": _t15, "sad": _t16, "happy": _t17, "lock": _t18, "map": _t20, "upgrade": _t21, "levels": _t22, "play": _t24, "pause": _t26, "home": _t29, "back": _t31, "next": _t33, "prev": _t35, "retry": _t39, "help": _t42, "plus": _t44, "minus": _t46, "check": _t48, "close": _t50, "sound": _t53, "gear": _t55, "music": _t59, "nomusic": _t61, "mute": _t64}
	SHADES = {"#39ff88": "#4cc832", "#22e4ff": "#2aa8f0", "#ffe14d": "#ffb31a", "#ff2e88": "#ff4f86", "#ffffff": CREAM}

static func mix(a = null, b = null, k = null):
	return Art.lerpColor(a, b, k)

static func gloss(ctx = null, c = null, y = null, h = null):
	return SkinArt.lin(ctx, 0.0, y, 0.0, (y + h), [[0.0, mix(c, "#ffffff", 0.4)], [0.5, c], [0.54, mix(c, "#000000", 0.05)], [1.0, mix(c, "#7a3000", 0.16)]])

static func fs(c = null, fill = null, lw = null, line_2 = null):
	if lw == null: lw = 3.5
	if line_2 == null: line_2 = INK
	c.lineCap = "round"
	c.lineJoin = c.lineCap
	if G.t(fill):
		c.fillStyle = fill
	c.lineWidth = lw
	c.strokeStyle = line_2
	c.stroke()
	if G.t(fill):
		c.fill()

static func poly(c = null, pts = null):
	c.beginPath()
	var _t2 = func(_t1, i):
		var x = G.at(_t1, 0)
		var y = G.at(_t1, 1)
		return (c.lineTo(x, y) if G.t(i) else c.moveTo(x, y))
	G.forEach(pts, _t2)
	c.closePath()

static func starPath(c = null, R = null, r = null):
	if R == null: R = 18.0
	if r == null: r = 8.6
	c.beginPath()
	for i in range(0, G.up(10.0)):
		var a = (((-PI) / 2.0) + ((i * PI) / 5.0))
		var q = (r if G.t(fmod(i, 2.0)) else R)
		c.lineTo((q * cos(a)), ((q * sin(a)) + 1.0))
	c.closePath()

static func line(c = null, draw = null, w = null):
	if w == null: w = 6.0
	c.lineCap = "round"
	c.lineJoin = c.lineCap
	for _t1 in [[(w + 6.0), INK], [w, "#ffffff"]]:
		var lw = G.at(_t1, 0)
		var col = G.at(_t1, 1)
		c.beginPath()
		G.c(draw, [c])
		c.lineWidth = lw
		c.strokeStyle = col
		c.stroke()

static func solid(c = null, draw = null, fill = null):
	if fill == null: fill = "#ffffff"
	c.beginPath()
	G.c(draw, [c])
	fs(c, fill, 6.0)

static func icon(ctx = null, name = null, x = null, y = null, r = null, off = null):
	if r == null: r = 14.0
	ctx.save()
	ctx.translate(x, y)
	ctx.scale((r / 20.0), (r / 20.0))
	G.c(G.i(ICONS, name), [ctx, off])
	ctx.restore()

static func num(n = null):
	var s = (G.s(floor(n + 0.5)))
	var out = ""
	while (G.n(s) > 3.0):
		out = ("," + G.s(G.slice(s, -3.0)) + G.s(out))
		s = G.slice(s, 0.0, -3.0)
	return (s + out)

static func width(ctx = null, s = null, size = null, weight = null):
	if weight == null: weight = 900.0
	ctx.save()
	ctx.font = ((G.s(size) + "px \"Lilita One\", \"Trebuchet MS\", sans-serif") if (weight >= 700.0) else ("600 " + G.s(size) + "px \"Fredoka\", \"Trebuchet MS\", sans-serif"))
	var bits = G.split((G.s(s)), CONFIG.CURRENCY)
	var w = (ctx.measureText(G.join(bits, "")).get("width") + (((G.n(bits) - 1.0) * size) * 1.2))
	ctx.restore()
	return w

static func fit(ctx = null, s = null, x = null, y = null, size = null, max_ = null, color = null, align = null, glow = null, weight = null):
	if align == null: align = "center"
	if glow == null: glow = 0.0
	if weight == null: weight = 900.0
	var w = width(ctx, s, size, weight)
	Sprites.Art_text(ctx, s, x, y, (((size * max_) / float(w)) if (w > max_) else size), color, align, glow, weight)

static func wrap_(ctx = null, s = null, x = null, y = null, size = null, max_ = null, lh = null, color = null, align = null):
	if align == null: align = "left"
	var out = [""]
	for w in G.split(s, " "):
		var n = G.i(out, (G.n(out) - 1.0))
		var q = (((G.s(n) + " ") + G.s(w)) if G.t(n) else w)
		if (G.t(n) and (width(ctx, q, size, 600.0) > max_)):
			out.append(w)
		else:
			G.si(out, (G.n(out) - 1.0), q)
	var _t1 = func(l, i):
		return Sprites.Art_text(ctx, l, x, (y + ((i - ((G.n(out) - 1.0) / 2.0)) * lh)), size, color, align, 0.0, 600.0)
	G.forEach(out, _t1)

static func shade(ctx = null, blur = null, dy = null, f = null):
	ctx.save()
	ctx.shadowColor = "rgba(50,20,0,.45)"
	ctx.shadowBlur = blur
	ctx.shadowOffsetY = dy
	G.c(f, [])
	ctx.restore()

static func ribbon(ctx = null, x = null, y = null, title = null, color = null, size = null):
	if color == null: color = "#f0423a"
	if size == null: size = 32.0
	var w = max(200.0, (width(ctx, title, size) + 76.0))
	var h = (size * 1.62)
	var dark = mix(color, "#4a1000", 0.4)
	for s in [-1.0, 1.0]:
		ctx.save()
		ctx.translate((x + ((s * w) / 2.0)), y)
		ctx.scale(s, 1.0)
		poly(ctx, [[-22.0, (((-h) / 2.0) + 12.0)], [34.0, (((-h) / 2.0) + 12.0)], [20.0, 8.0], [34.0, ((h / 2.0) + 12.0)], [-22.0, ((h / 2.0) + 12.0)]])
		fs(ctx, mix(color, "#7a1000", 0.22), 3.5)
		poly(ctx, [[-22.0, (h / 2.0)], [0.0, (h / 2.0)], [-22.0, ((h / 2.0) + 12.0)]])
		fs(ctx, dark, 3.0)
		ctx.restore()
	var _t1 = func():
		Art.rr(ctx, (x - (w / 2.0)), (y - (h / 2.0)), w, h, 10.0)
		ctx.fillStyle = color
		ctx.fill()
	shade(ctx, 8.0, 4.0, _t1)
	Art.rr(ctx, (x - (w / 2.0)), (y - (h / 2.0)), w, h, 10.0)
	ctx.fillStyle = gloss(ctx, color, (y - (h / 2.0)), h)
	ctx.fill()
	ctx.lineWidth = 3.5
	ctx.strokeStyle = INK
	ctx.stroke()
	Art.rr(ctx, ((x - (w / 2.0)) + 8.0), ((y - (h / 2.0)) + 5.0), (w - 16.0), (h * 0.24), (h * 0.12))
	ctx.fillStyle = "rgba(255,255,255,.32)"
	ctx.fill()
	Sprites.Art_text(ctx, title, x, (y + 1.0), size, "#ffffff", "center", 8.0, 900.0)

static func box(ctx = null, x = null, y = null, w = null, h = null, title = null, color = null):
	var _t1 = func():
		Art.rr(ctx, x, y, w, h, 28.0)
		ctx.fillStyle = "#c9661c"
		ctx.fill()
	shade(ctx, 22.0, 9.0, _t1)
	Art.rr(ctx, x, y, w, h, 28.0)
	ctx.fillStyle = SkinArt.lin(ctx, 0.0, y, 0.0, (y + h), [[0.0, "#ffc65c"], [0.35, "#ffa533"], [1.0, "#e67818"]])
	ctx.fill()
	ctx.lineWidth = 4.0
	ctx.strokeStyle = INK
	ctx.stroke()
	Art.rr(ctx, (x + 5.0), (y + 5.0), (w - 10.0), (h - 10.0), 24.0)
	ctx.lineWidth = 2.5
	ctx.strokeStyle = "rgba(255,255,255,.5)"
	ctx.stroke()
	Art.rr(ctx, (x + 13.0), (y + 13.0), (w - 26.0), (h - 26.0), 18.0)
	ctx.fillStyle = SkinArt.lin(ctx, 0.0, y, 0.0, (y + h), [[0.0, "#fff8e8"], [1.0, "#ffe8c0"]])
	ctx.fill()
	ctx.lineWidth = 3.0
	ctx.strokeStyle = "#c8701a"
	ctx.stroke()
	if G.t(title):
		ribbon(ctx, (x + (w / 2.0)), (y + 6.0), title, color)

static func card(ctx = null, x = null, y = null, w = null, h = null, special = null):
	var _t1 = func():
		Art.rr(ctx, x, y, w, h, 14.0)
		ctx.fillStyle = ("#ffd45a" if G.t(special) else "#ffffff")
		ctx.fill()
	shade(ctx, 5.0, 2.0, _t1)
	Art.rr(ctx, x, y, w, h, 14.0)
	if G.t(special):
		ctx.fillStyle = SkinArt.lin(ctx, 0.0, y, 0.0, (y + h), [[0.0, "#ffee9a"], [1.0, "#ffc936"]])
		ctx.fill()
	ctx.lineWidth = 3.0
	ctx.strokeStyle = ("#e07a10" if G.t(special) else "#efc083")
	ctx.stroke()

static func bar(ctx = null, x = null, y = null, w = null, h = null, k = null, color = null):
	Art.rr(ctx, x, y, w, h, (h / 2.0))
	ctx.fillStyle = SkinArt.lin(ctx, 0.0, y, 0.0, (y + h), [[0.0, "#4e2204"], [1.0, "#8a4614"]])
	ctx.fill()
	var fw = (max(0.0, min(1.0, k)) * (w - 4.0))
	if (fw > 1.0):
		ctx.save()
		Art.rr(ctx, (x + 2.0), (y + 2.0), (w - 4.0), (h - 4.0), ((h - 4.0) / 2.0))
		ctx.clip()
		ctx.fillStyle = (gloss(ctx, color, y, h) if (G.type(color) == "string") else color)
		ctx.fillRect((x + 2.0), (y + 2.0), fw, (h - 4.0))
		ctx.fillStyle = "rgba(255,255,255,.35)"
		ctx.fillRect((x + 2.0), (y + 3.0), fw, (h * 0.26))
		ctx.restore()
	Art.rr(ctx, x, y, w, h, (h / 2.0))
	ctx.lineWidth = 2.5
	ctx.strokeStyle = INK
	ctx.stroke()

static func chip(ctx = null, x = null, y = null, w = null, name = null, value = null, color = null):
	if color == null: color = "#ffffff"
	var _t1 = func():
		Art.rr(ctx, x, y, w, 34.0, 17.0)
		ctx.fillStyle = TROUGH
		ctx.fill()
	shade(ctx, 5.0, 2.0, _t1)
	Art.rr(ctx, x, y, w, 34.0, 17.0)
	ctx.fillStyle = SkinArt.lin(ctx, 0.0, y, 0.0, (y + 34.0), [[0.0, "#5a2706"], [1.0, "#94501a"]])
	ctx.fill()
	ctx.lineWidth = 3.0
	ctx.strokeStyle = "#ffb84a"
	ctx.stroke()
	icon(ctx, name, (x + 16.0), (y + 17.0), 21.0)
	fit(ctx, (G.s(value)), ((x + 20.0) + ((w - 20.0) / 2.0)), (y + 18.0), 21.0, (w - 52.0), color, "center", 4.0)

static func tint(ctx = null, a = null):
	if a == null: a = 0.55
	ctx.fillStyle = SkinArt.rad(ctx, (CONFIG.W / 2.0), (CONFIG.H / 2.0), 620.0, [[0.0, ("rgba(80,36,8," + G.s((a - 0.12)) + ")")], [1.0, ("rgba(40,14,0," + G.s((a + 0.25)) + ")")]])
	CONFIG.fill(ctx)

static func Art_button(ctx = null, x = null, y = null, w = null, h = null, label = null, size = null, color = null, off = null, o = null):
	if o == null: o = {}
	var c = ("#b5a999" if G.t(off) else (G.i(SHADES, color) if G.t(G.i(SHADES, color)) else color))
	var r = ((h / 2.0) if G.t(o.get("round")) else min(20.0, (h * 0.42)))
	var e = max(3.0, (h * 0.1))
	var pale = G.eq(c, CREAM)
	var _t1 = func():
		Art.rr(ctx, x, y, w, h, r)
		ctx.fillStyle = mix(c, "#5a2400", 0.45)
		ctx.fill()
	shade(ctx, 8.0, 4.0, _t1)
	Art.rr(ctx, x, y, w, (h - e), r)
	ctx.fillStyle = gloss(ctx, c, y, h)
	ctx.fill()
	Art.rr(ctx, (x + 4.0), (y + 3.5), (w - 8.0), ((h - e) - 7.0), max(2.0, (r - 4.0)))
	ctx.lineWidth = 2.0
	ctx.strokeStyle = "rgba(255,255,255,.45)"
	ctx.stroke()
	Art.rr(ctx, (x + (r * 0.5)), (y + (h * 0.08)), (w - r), (h * 0.24), (h * 0.12))
	ctx.fillStyle = "rgba(255,255,255,.36)"
	ctx.fill()
	Art.rr(ctx, x, y, w, h, r)
	ctx.lineWidth = max(2.5, min(3.8, (h * 0.065)))
	ctx.strokeStyle = INK
	ctx.stroke()
	var cy = ((y + ((h - e) / 2.0)) + 1.0)
	var col = ("#fff8ee" if G.t(off) else ("#7a3c10" if G.t(pale) else "#ffffff"))
	var g = (0.0 if G.t(pale) else 6.0)
	if G.t(o.get("tile")):
		icon(ctx, o.get("icon"), (x + (w / 2.0)), (y + (h * 0.36)), (h * 0.27))
		fit(ctx, label, (x + (w / 2.0)), (y + (h * 0.74)), size, (w - 12.0), col, "center", g)
		return
	if (not G.t(o.get("icon"))):
		if G.t(label):
			fit(ctx, label, (x + (w / 2.0)), cy, size, (w - 16.0), col, "center", g)
		return
	if (not G.t(label)):
		icon(ctx, o.get("icon"), (x + (w / 2.0)), cy, (h * 0.33))
		return
	var ir = (o.get("iconSize") if G.t(o.get("iconSize")) else min((h * 0.32), (size * 0.8)))
	var tw = min(width(ctx, label, size), ((w - (ir * 2.0)) - 30.0))
	var x0 = (x + ((((w - tw) - (ir * 2.0)) - 9.0) / 2.0))
	ctx.save()
	if G.t(off):
		ctx.globalAlpha = 0.75
	icon(ctx, o.get("icon"), (x0 + ir), cy, ir)
	ctx.restore()
	if G.t(o.get("sub")):
		fit(ctx, label, (((x0 + (ir * 2.0)) + 9.0) + (tw / 2.0)), (cy - (h * 0.13)), size, (tw + 2.0), col, "center", g)
		Sprites.Art_text(ctx, o.get("sub"), (((x0 + (ir * 2.0)) + 9.0) + (tw / 2.0)), (cy + (h * 0.24)), (size * 0.46), "#f4ffd8", "center", 4.0, 900.0)
	else:
		fit(ctx, label, (((x0 + (ir * 2.0)) + 9.0) + (tw / 2.0)), cy, size, (tw + 2.0), col, "center", g)

static func alert(ctx = null, x = null, y = null, t = null, size = null):
	if size == null: size = 24.0
	var q = ((size / 24.0) * (1.0 + (0.09 * sin((t * 6.0)))))
	ctx.save()
	ctx.translate(x, (y - (abs(sin((t * 3.0))) * 2.0)))
	ctx.scale(q, q)
	var _t1 = func():
		Art.rr(ctx, -12.0, -12.0, 24.0, 24.0, 7.0)
		ctx.fillStyle = "#e8281e"
		ctx.fill()
	shade(ctx, 4.0, 2.0, _t1)
	Art.rr(ctx, -12.0, -12.0, 24.0, 24.0, 7.0)
	ctx.fillStyle = gloss(ctx, "#f0302a", -12.0, 24.0)
	ctx.fill()
	ctx.lineWidth = 2.5
	ctx.strokeStyle = "#ffffff"
	ctx.stroke()
	Art.rr(ctx, -13.5, -13.5, 27.0, 27.0, 8.0)
	ctx.lineWidth = 1.5
	ctx.strokeStyle = INK
	ctx.stroke()
	ctx.fillStyle = "#ffffff"
	ctx.beginPath()
	ctx.moveTo(-3.0, -8.0)
	ctx.lineTo(3.0, -8.0)
	ctx.lineTo(1.8, 2.5)
	ctx.lineTo(-1.8, 2.5)
	ctx.closePath()
	ctx.fill()
	ctx.beginPath()
	ctx.arc(0.0, 6.5, 2.5, 0.0, 7.0)
	ctx.fill()
	ctx.restore()

static func logo(ctx = null, x = null, y = null, t = null):
	var im = Sprites.img("logo")
	if im == null: return
	# picture is 480 x 300 units with the sign centred like the drawn one
	ctx.save(); ctx.translate(x, y); ctx.drawImage(im, -240.0, -100.0, 480.0, 300.0)
	var k = fmod(t * 0.35, 1.6)
	if k < 1.0: ctx.sweep(Sprites.img("logo_shine"), -240.0, -100.0, 480.0, 300.0, -200.0 + k * 400.0)
	ctx.restore()

