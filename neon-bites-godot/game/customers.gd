# Made by tools/convert.js from the game code. Change the game there, not here.
class_name Customers
extends RefCounted

static var LOOKS

static func setup():
	pass
	LOOKS = {"skins": ["#ffd7b5", "#f1b98a", "#c98a5a", "#8d5a3b", "#5e3b26"], "hairs": ["#1b1b2f", "#ff2e88", "#22e4ff", "#ffe14d", "#7a3dff", "#3b2416"], "shirts": ["#ff2e88", "#22e4ff", "#39ff88", "#ffb35c", "#8a4fff", "#ff5a36"], "caps": [null, null, "#ff2e88", "#22e4ff", "#ffe14d"]}

static func pick(a = null):
	return G.i(a, floor((randf() * G.n(a))))

