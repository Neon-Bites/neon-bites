# Made by tools/convert.js from the game code. Change the game there, not here.
class_name Sprites
extends RefCounted

static var SHOP_ORDER
static var USUAL
static var TOPS
static var SHOP_OF
static var LIFT
static var imgs
static var burntCache
static var NAMES
static var ACTS
static var oldLight
static var greyHouses
static var warm
static var soft

static func setup():
	pass
	SHOP_ORDER = ["hotdog", "donut", "pizza", "beach", "taco", "ramen", "sushi", "crepe", "waffle", "kebab", "dumpling", "pho", "curry", "fishchips", "bbq", "paella", "icecream"]
	USUAL = {"hotdog": 3.0, "donut": 6.0, "pizza": 1.0, "beach": 7.0, "taco": 3.0, "ramen": 3.0, "sushi": 3.0, "crepe": 5.0, "waffle": 3.0, "kebab": 3.0, "dumpling": 5.0, "pho": 3.0, "curry": 3.0, "fishchips": 3.0, "bbq": 5.0, "paella": 5.0, "icecream": 5.0}
	var _t2 = func(s, _p1):
		return s.get("toppings")
	var _t3 = func(m, t):
		return (m if G.includes(m, t) else (m + [t]))
	TOPS = G.sort(G.reduce(G.flatMap(G.o_values(CONFIG.SHOPS), _t2), _t3, []))
	var _t6 = func(_t4, _p5):
		var id = G.at(_t4, 0)
		var s_2 = G.at(_t4, 1)
		return [s_2.get("main"), id]
	SHOP_OF = G.o_fromEntries(G.map(G.o_entries(CONFIG.SHOPS), _t6))
	SHOP_OF.bun = "beach"
	SHOP_OF.patty = SHOP_OF.get("bun")
	LIFT = {"beach": 8.0, "kebab": 7.0, "hotdog": -1.0, "taco": 5.0, "crepe": 6.0, "pizza": 4.0, "waffle": 8.0, "bbq": 9.0, "donut": 3.0, "fishchips": 3.0, "icecream": 3.0}
	imgs = {}
	G.forEach(["menu", "beach", "icons", "tops", "cups", "plate", "guide"], func(_p0, _p1): return img(_p0))
	burntCache = {}
	NAMES = {"sourcream": "SOUR CREAM", "pinkglaze": "PINK GLAZE", "chocsauce": "CHOC SAUCE", "chillioil": "CHILLI OIL", "bbqsauce": "BBQ SAUCE"}
	ACTS = ["hold", "cheer", "wave", "shrug", "fist", "cross"]
	oldLight = Art_lighting
	greyHouses = {}
	warm = null
	soft = {}

static func img(name = null):
	if name == null: return null
	var i = imgs.get(name)
	if i == null:
		i = Pic.open(name)
		imgs[name] = i
	return i if i.width > 0 else null

static func Art_loaded(_town = null):
	return 1.0

static func Art_needTown():
	pass

static func barName():
	var n = CONFIG.diff().get("toppings")
	var s = Save.data.get("shop")
	return (("bar_" + G.s(s)) if (n == 3.0) else (("bar_" + G.s(s) + "_2") if (n == 2.0) else ("bar_buns" if (s == "beach") else null)))

static func styled(piece_2 = null, plain = null):
	return (Styles.worn(piece_2) if G.t(Styles.worn(piece_2)) else plain)

static func cookName(n = null):
	return ("cook_" + G.s(Save.data.get("shop")) + "_" + G.s(n) + G.s((("_" + G.s(Styles.worn("stove"))) if G.t(Styles.worn("stove")) else "")))

static func drinksName():
	return ("drinks_" + G.s(styled("drinks", CONFIG.THEME)) + "_" + G.s(G.i(["2", "2", "2m", "3"], CONFIG.diff().get("flavors"))))

static func boxName(look = null):
	return (("warmer_" + G.s(Save.data.get("shop")) + G.s((("_" + G.s(look)) if G.t(look) else ""))) if G.t(CONFIG.coldBox()) else ("warmer_" + G.s((look if G.t(look) else CONFIG.THEME))))

static func keeperName():
	return boxName(Styles.worn("box"))

static func floorName():
	return ("floor_" + G.s(styled("counter", CONFIG.THEME)))

static func trashName(open = null):
	return ("trash_" + G.s(styled("bin", CONFIG.THEME)) + "_" + G.s(open))

static func Art_kitchen():
	var _t2 = func(n, _p1):
		return (not (not G.t(n)))
	var _t4 = func(i, _p3):
		return [("person" + G.s(i)), ("acts" + G.s(i))]
	return G.concat(G.filter([("food_" + G.s(Save.data.get("shop"))), cookName(G.n(G.i(CONFIG.STATIONS, 0.0).get("slots"))), barName(), floorName(), drinksName(), ("rack_" + G.s(styled("drinks", CONFIG.THEME))), keeperName(), trashName(0.0), trashName(1.0)], _t2), G.flatMap(G.concat(Regulars.here(), [90.0, 91.0, 92.0, 93.0]), _t4))

static func CONFIG_useShop(id = null):
	CONFIG.useShop(id)
	for n in Art_kitchen():
		img(n)

static func burn(im = null, sx = null, sy = null, h = null, shop = null):
	return Pic.burnt(im, Rect2i(int(sx), int(sy), 260, int(h)), Color(0.804, 0.549, 0.47, 0.45) if shop == "icecream" else Color(0.094, 0.055, 0.04, 0.74))

static func shadow(ctx = null, x = null, y = null, rx = null, ry = null, a = null):
	if a == null: a = 0.28
	var g = ctx.createRadialGradient(0.0, 0.0, 0.0, 0.0, 0.0, 1.0)
	g.addColorStop(0.0, ("rgba(60,25,5," + G.s(a) + ")"))
	g.addColorStop(0.65, ("rgba(60,25,5," + G.s((a * 0.75)) + ")"))
	g.addColorStop(1.0, "rgba(60,25,5,0)")
	ctx.save()
	ctx.translate(x, y)
	ctx.scale(rx, ry)
	ctx.fillStyle = g
	ctx.beginPath()
	ctx.arc(0.0, 0.0, 1.0, 0.0, 7.0)
	ctx.fill()
	ctx.restore()

static func cell(ctx = null, shop = null, n = null, x = null, y = null, s = null, burnt = null):
	var im = img(("food_" + G.s(shop)))
	if (not G.t(im)):
		return false
	var h = (300.0 if (shop == "icecream") else 260.0)
	var a = (0.72 if (shop == "icecream") else 0.64)
	var sx = (fmod(n, 5.0) * 260.0)
	var sy = (floor((n / 5.0)) * h)
	if G.t(burnt):
		var k = (G.s(shop) + G.s(n))
		if (not G.t(G.i(burntCache, k))):
			G.si(burntCache, k, burn(im, sx, sy, h, shop))
		im = G.i(burntCache, k)
		sy = 0.0
		sx = sy
	var q = (0.62 if (G.t(burnt) and (shop == "icecream")) else 1.0)
	ctx.drawImage(im, sx, sy, 260.0, h, (x - (65.0 * s)), (y - ((((h / 2.0) * a) * s) * q)), (130.0 * s), (((h / 2.0) * s) * q))
	return true

static func maskOf(shop = null, tops = null):
	var _t1 = func(m, t):
		return (int(m) | int((int(1.0) << int(G.indexOf(G.i(CONFIG.SHOPS, shop).get("toppings"), t)))))
	return (G.reduce(tops, _t1, 0.0) if G.t(tops) else G.i(USUAL, shop))

static func Art_food(ctx = null, id = null, x = null, y = null, s = null, o = null):
	if s == null: s = 1.0
	if o == null: o = {}
	if (CONFIG.tall > 1.0):
		var _t1 = func():
			return Art_food(ctx, id, x, y, s, o)
		CONFIG.keep(ctx, x, (y + (20.0 * s)), _t1)
		return
	if (id == "soda"):
		var im = img("cups")
		if (not G.t(im)):
			return SkinArt.Art_food_2(ctx, id, x, y, s, o)
		var k = (s * 1.12)
		var f = (o.get("fill") if o.get("fill") != null else 1.0)
		var gy = (y + (32.0 * s))
		var col = G.i({"cola": 1.0, "orange": 2.0, "lemon": 3.0}, (o.get("flavor") if G.t(o.get("flavor")) else "cola"))
		var top = (gy - (92.4 * k))
		var _t2 = func(c = null, from = null):
			ctx.drawImage(im, (c * 160.0), (220.0 * from), 160.0, (220.0 * (1.0 - from)), (x - (40.0 * k)), (top + ((110.0 * k) * from)), (80.0 * k), ((110.0 * k) * (1.0 - from)))
		var cup = _t2
		if (f >= 1.0):
			return cup.call(col, 0.0)
		cup.call(0.0, 0.0)
		if (f > 0.02):
			cup.call(col, (0.9 - (0.5 * f)))
		return
	var shop = G.i(SHOP_OF, id)
	if (not G.t(shop)):
		return SkinArt.Art_food_2(ctx, id, x, y, s, o)
	var n = (9.0 if (id == "patty") else (10.0 if (id == "bun") else ((10.0 + maskOf("beach", (o.get("tops") if G.t(o.get("tops")) else []))) if ((id == "burger") and (o.get("patty") == false)) else maskOf(shop, o.get("tops")))))
	if (not G.t(img(("food_" + G.s(shop))))):
		var ic = img("icons")
		var i = G.indexOf(SHOP_ORDER, shop)
		if (not G.t(ic)):
			return SkinArt.Art_food_2(ctx, id, x, y, s, o)
		ctx.drawImage(ic, (fmod(i, 5.0) * 170.0), (floor((i / 5.0)) * 170.0), 170.0, 170.0, (x - (65.0 * s)), (y - (62.0 * s)), (130.0 * s), (130.0 * s))
		return
	cell(ctx, shop, n, x, (y + (20.0 * s)), (s * 1.06), o.get("burnt"))

static func Art_topping(ctx = null, id = null, x = null, y = null, s = null):
	if s == null: s = 1.0
	var im = img("tops")
	var i = G.indexOf(TOPS, id)
	if ((not G.t(im)) or (i < 0.0)):
		return SkinArt.Art_topping_2(ctx, id, x, y, s)
	var w = (50.0 * s)
	ctx.drawImage(im, (fmod(i, 8.0) * 96.0), (floor((i / 8.0)) * 96.0), 96.0, 96.0, (x - (w / 2.0)), (y - (w * 0.56)), w, w)

static func Art_plate(ctx = null, x = null, y = null, hi = null):
	var im = img("plate")
	if (not G.t(im)):
		return SkinArt.Art_plate(ctx, x, y, hi)
	ctx.drawImage(im, (x - 65.0), (y - 60.5), 130.0, 110.0)
	if G.t(hi):
		ctx.beginPath()
		ctx.ellipse(x, (y - 3.0), 56.0, 38.0, 0.0, 0.0, 7.0)
		ctx.lineWidth = 5.0
		ctx.strokeStyle = hi
		ctx.stroke()

static func piece(ctx = null, name = null, d = null, dx = null):
	if dx == null: dx = 0.0
	var im = img(name)
	if (not G.t(im)):
		return false
	var pt = (14.0 if (d.get("h") > 120.0) else 38.0)
	shadow(ctx, ((d.get("x") + dx) + (d.get("w") / 2.0)), (d.get("y") + d.get("h")), (d.get("w") * 0.54), 11.0, 0.24)
	ctx.drawImage(im, ((d.get("x") + dx) - 14.0), (d.get("y") - pt), (d.get("w") + 28.0), ((d.get("h") + 14.0) + pt))
	return true

static func tag(ctx = null, label = null, x = null, y = null, color = null, centre = null):
	var _b_x = [x]
	if (CONFIG.tall > 1.0):
		var _t1 = func():
			return tag(ctx, label, _b_x[0], y, color, centre)
		CONFIG.keep(ctx, (_b_x[0] if G.t(centre) else (_b_x[0] + 20.0)), (y + 20.0), _t1)
		return
	ctx.font = "15px \"Lilita One\", \"Trebuchet MS\", sans-serif"
	var w = (ctx.measureText(label).get("width") + 20.0)
	if G.t(centre):
		_b_x[0] -= (w / 2.0)
	Art.rr(ctx, _b_x[0], y, w, 20.0, 10.0)
	ctx.fillStyle = SkinArt.lin(ctx, 0.0, y, 0.0, (y + 20.0), [[0.0, Art.lerpColor(color, "#ffffff", 0.35)], [0.5, color], [1.0, Art.lerpColor(color, "#000000", 0.18)]])
	ctx.fill()
	ctx.lineWidth = 2.0
	ctx.strokeStyle = "#4a2408"
	ctx.stroke()
	Art.rr(ctx, (_b_x[0] + 5.0), (y + 3.0), (w - 10.0), 5.0, 2.5)
	ctx.fillStyle = "rgba(255,255,255,.35)"
	ctx.fill()
	Art_text(ctx, label, (_b_x[0] + (w / 2.0)), (y + 11.0), 13.0, "#ffffff", "center", 0.0, 900.0)

static func Art_stylePic(ctx = null, piece_2 = null, look = null, x = null, y = null):
	var n = G.n(G.i(CONFIG.STATIONS, 0.0).get("slots"))
	var th = (look if G.t(look) else CONFIG.THEME)
	var im = img((("cook_" + G.s(Save.data.get("shop")) + "_" + G.s(n) + G.s((("_" + G.s(look)) if G.t(look) else ""))) if (piece_2 == "stove") else (boxName(look) if (piece_2 == "box") else (("drinks_" + G.s(th) + "_2") if (piece_2 == "drinks") else (("floor_" + G.s(th)) if (piece_2 == "counter") else ("trash_" + G.s(th) + "_0"))))))
	if (not G.t(im)):
		return
	if (piece_2 == "stove"):
		ctx.drawImage(im, 0.0, 0.0, (im.get("width") * 0.46), im.get("height"), (x - 91.0), (y - 66.0), 183.0, ((183.0 * im.get("height")) / float((im.get("width") * 0.46))))
	else:
		if (piece_2 == "counter"):
			ctx.drawImage(im, 0.0, 0.0, (im.get("width") * 0.3), (im.get("height") * 0.95), (x - 76.0), (y - 75.0), 152.0, 150.0)
		else:
			var w = (150.0 if (piece_2 == "drinks") else 140.0)
			ctx.drawImage(im, (x - (w / 2.0)), ((y - (((w * im.get("height")) / float(im.get("width"))) / 2.0)) + 2.0), w, ((w * im.get("height")) / float(im.get("width"))))

static func wrap_(_a = null, _b = null):
	pass

static func smoker(ctx = null, s = null, t = null, c = null):
	var d = s.get("def")
	var shut = ((s.get("state") == "cooking") and (not (s.get("flipAnim") > 0.0)))
	var x = s.get("x")
	var top = (d.get("y") - 8.0)
	if (s.get("lid") <= 0.0):
		return
	var im = img(cookName(G.n(s.get("st").get("slots"))))
	if (not G.t(im)):
		return
	var k = ((s.get("lid") * s.get("lid")) * (3.0 - (2.0 * s.get("lid"))))
	var q = (im.get("width") / float((d.get("w") + 28.0)))
	var sx = ((((x - 57.0) - d.get("x")) + 14.0) * q)
	var low = (65.0 * k)
	ctx.drawImage(im, sx, (6.0 * q), (114.0 * q), (24.0 * q), (x - 57.0), top, 114.0, (24.0 + low))
	ctx.drawImage(im, sx, (30.0 * q), (114.0 * q), (36.0 * q), (x - 57.0), ((top + 24.0) + low), 114.0, 36.0)
	if (k > 0.4):
		var wy = (top + 15.0)
		var wh = (8.0 + (45.0 * k))
		var g = (0.55 + (0.12 * sin(((t * 5.0) + x))))
		ctx.save()
		Art.rr(ctx, (x - 43.0), wy, 86.0, wh, 12.0)
		ctx.fillStyle = "#2a1410"
		ctx.fill()
		ctx.clip()
		ctx.fillStyle = SkinArt.lin(ctx, 0.0, wy, 0.0, (wy + wh), [[0.0, "rgba(255,120,30,0)"], [1.0, ("rgba(255,130,30," + G.s(g) + ")")]])
		ctx.fillRect((x - 43.0), wy, 86.0, wh)
		cell(ctx, "bbq", 8.0, x, ((wy + (wh / 2.0)) + 7.0), 0.88, false)
		ctx.save()
		ctx.globalAlpha *= c
		cell(ctx, "bbq", 9.0, x, ((wy + (wh / 2.0)) + 7.0), 0.88, false)
		ctx.restore()
		ctx.globalAlpha *= 0.4
		for i in range(0, G.up(3.0)):
			Art_puff(ctx, ((x - 50.0) + fmod(((t * 16.0) + (i * 36.0)), 104.0)), (((wy + 14.0) + (i * 11.0)) + (4.0 * sin(((t * 2.0) + (i * 2.0))))), 15.0, "#ece4de")
		ctx.restore()
		Art.rr(ctx, (x - 43.0), wy, 86.0, wh, 12.0)
		ctx.lineWidth = 3.5
		ctx.strokeStyle = GUI.INK
		ctx.stroke()
		ctx.beginPath()
		ctx.moveTo((x - 33.0), (wy + 17.0))
		ctx.lineTo((x - 24.0), (wy + 7.0))
		ctx.lineWidth = 4.0
		ctx.lineCap = "round"
		ctx.strokeStyle = "rgba(255,255,255,.6)"
		ctx.stroke()
		ctx.lineCap = "butt"
	if ((G.t(shut) and (s.get("lid") >= 1.0)) and (randf() < (24.0 * FX.live))):
		FX.puff(x, (top + 2.0), ("#d8d2ce" if (randf() < 0.5) else "#b8b0ac"), 1.0, 12.0, 36.0)

static func brush(ctx = null, x = null, y = null, p = null):
	ctx.save()
	ctx.translate(((x - 38.0) + (76.0 * p)), ((y - 6.0) + (7.0 * sin((p * 19.0)))))
	ctx.rotate(0.5)
	Art.rr(ctx, -4.0, -50.0, 8.0, 36.0, 4.0)
	ctx.lineWidth = 5.0
	ctx.strokeStyle = GUI.INK
	ctx.stroke()
	ctx.fillStyle = "#e0a050"
	ctx.fill()
	Art.rr(ctx, -10.0, -18.0, 20.0, 18.0, 5.0)
	ctx.stroke()
	ctx.fillStyle = "#7a1a0a"
	ctx.fill()
	Art.rr(ctx, -10.0, -18.0, 20.0, 7.0, 3.0)
	ctx.fillStyle = "#f4f0e6"
	ctx.fill()
	ctx.restore()

static func Art_counter(ctx = null, y = null, h = null):
	var im = img(floorName())
	if (not G.t(im)):
		return SkinArt.Art_counter(ctx, y, h)
	floorPic(ctx, im, (y - 10.0), ((CONFIG.H - y) + 10.0))

static func floorPic(ctx = null, im = null, y = null, h = null):
	var V = CONFIG.VIEW
	var W = CONFIG.W
	var px = (im.get("width") / float(W))
	var ph = (im.get("height") / float(h))
	var m = ceil(V.get("x"))
	var n = ceil(V.get("y"))
	ctx.drawImage(im, 0.0, y, W, h)
	if G.t(m):
		for _t1 in [[0.0, 0.0], [(W - m), (2.0 * W)]]:
			var sx = G.at(_t1, 0)
			var x = G.at(_t1, 1)
			ctx.save()
			ctx.translate(x, 0.0)
			ctx.scale(-1.0, 1.0)
			ctx.drawImage(im, (sx * px), 0.0, (m * px), im.get("height"), ((W - m) if G.t(x) else 0.0), y, (m + 0.5), h)
			ctx.restore()
	if G.t(n):
		ctx.save()
		ctx.translate(0.0, (2.0 * (y + h)))
		ctx.scale(1.0, -1.0)
		ctx.drawImage(im, 0.0, ((h - n) * ph), im.get("width"), (n * ph), (-m), ((y + h) - n), (W + (2.0 * m)), (n + 0.5))
		ctx.restore()

static func Art_floor(ctx = null, y = null):
	if (not G.t(img(floorName()))):
		SkinArt.Art_floor(ctx, y)

static func Art_person(ctx = null, x = null, y = null, look = null, mood = null, t = null, act = null):
	if act == null: act = ""
	var im = img(("person" + G.s(look.get("who"))))
	var am = (img(("acts" + G.s(look.get("who")))) if G.t(act) else null)
	if (not G.t(im)):
		return SkinArt.Art_person(ctx, x, y, look, mood, t)
	var k = (1.0 + (sin(((t * 2.2) + look.get("who"))) * 0.006))
	shadow(ctx, (x + 44.0), (y + 96.0), 74.0, 20.0, 0.34)
	ctx.save()
	ctx.translate(x, (y + 114.0))
	ctx.scale(1.0, k)
	if (mood == "angry"):
		ctx.rotate((sin((t * 22.0)) * (0.035 if G.t(am) else 0.012)))
	if G.t(am):
		ctx.drawImage(am, (G.indexOf(ACTS, act) * 357.0), 0.0, 357.0, 360.0, -105.0, -211.7, 210.0, 211.7)
	else:
		ctx.drawImage(im, (G.i({"ok": 0.0, "happy": 1.0, "worried": 2.0, "angry": 3.0}, mood) * 255.0), 0.0, 255.0, 350.0, -75.0, -206.0, 150.0, 206.0)
	ctx.restore()
	if (mood == "angry"):
		var q = (1.0 + (0.18 * sin((t * 12.0))))
		ctx.save()
		ctx.translate((x + 50.0), (y - 62.0))
		ctx.scale(q, q)
		ctx.lineCap = "round"
		for _t1 in [[9.0, "#ffffff"], [5.0, "#f0302a"]]:
			var w = G.at(_t1, 0)
			var c = G.at(_t1, 1)
			for _t2 in [[1.0, 1.0], [-1.0, 1.0], [1.0, -1.0], [-1.0, -1.0]]:
				var sx = G.at(_t2, 0)
				var sy = G.at(_t2, 1)
				ctx.beginPath()
				ctx.moveTo((sx * 13.0), (sy * 4.5))
				ctx.quadraticCurveTo((sx * 4.5), (sy * 4.5), (sx * 4.5), (sy * 13.0))
				ctx.lineWidth = w
				ctx.strokeStyle = c
				ctx.stroke()
		ctx.restore()

static func Art_beach(ctx = null, t = null, bottom = null, fever = null):
	var play = (bottom < 300.0)
	var im = img(("beach" if G.t(play) else "menu"))
	if (not G.t(im)):
		return SkinArt.Art_beach(ctx, t, bottom, fever)
	var W = CONFIG.W
	var hz = (bottom * 0.44)
	var sh = ((bottom * 0.64) if G.t(play) else (bottom * 0.535))
	ctx.drawImage(im, 0.0, 0.0, W, bottom)
	ctx.fillStyle = "#ffffff"
	for i in range(0, G.up(34.0)):
		var a = sin(((t * 2.4) + (i * 1.7)))
		if (a <= 0.2):
			continue
		ctx.globalAlpha = (a * 0.75)
		ctx.fillRect(fmod(((i * 173.3) + (sin(((t * 0.3) + i)) * 8.0)), W), ((hz + 3.0) + ((fmod((i * 37.0), 100.0) / 100.0) * ((sh - hz) - 6.0))), (5.0 + (fmod(i, 4.0) * 2.0)), 1.6)
	ctx.globalAlpha = 1.0
	if G.t(fever):
		ctx.fillStyle = SkinArt.lin(ctx, 0.0, 0.0, 0.0, bottom, [[0.0, "rgba(255,60,170,.42)"], [1.0, "rgba(255,170,60,.25)"]])
		ctx.fillRect(0.0, 0.0, W, bottom)

static func Art_beach_2(ctx = null, t = null, bottom = null, fever = null):
	var _t1 = func():
		return Art_beach(ctx, t, bottom, fever)
	CONFIG.cover(ctx, (150.0 if (bottom < 300.0) else (bottom / 2.0)), _t1)

static func Art_lighting(ctx = null, fever = null):
	if (not G.t(img("beach"))):
		G.c(oldLight.get("call"), [Art, ctx, fever])

static func Art_town(ctx = null, mx = null, my = null, z = null):
	if z == null: z = 1.0
	var M = CONFIG.MAP
	var tw = (M.get("TW") * z)
	var th = (M.get("TH") * z)
	ctx.fillStyle = "#4fc4ec"
	CONFIG.fill(ctx)
	var r = 0.0
	while ((r * M.get("TH")) < M.get("H")):
		var c = 0.0
		while ((c * M.get("TW")) < M.get("W")):
			var x = ((c * tw) - (mx * z))
			var y = ((r * th) - (my * z))
			var im = (img(("town_" + G.s(c) + "_" + G.s(r))) if ((((x < ((CONFIG.W + 200.0) + CONFIG.VIEW.get("x"))) and (x > (((-tw) - 200.0) - CONFIG.VIEW.get("x")))) and (y < ((CONFIG.H + 200.0) + CONFIG.VIEW.get("y")))) and (y > (((-th) - 200.0) - CONFIG.VIEW.get("y")))) else ((((x < ((CONFIG.W + 200.0) + CONFIG.VIEW.get("x"))) and (x > (((-tw) - 200.0) - CONFIG.VIEW.get("x")))) and (y < ((CONFIG.H + 200.0) + CONFIG.VIEW.get("y")))) and (y > (((-th) - 200.0) - CONFIG.VIEW.get("y")))))
			if G.t(im):
				ctx.drawImage(im, x, y, (tw + (1.5 * z)), (th + (1.5 * z)))
			# next
			c += 1.0
		# next
		r += 1.0

static func greyHouse(id = null):
	if not greyHouses.has(id):
		var im = img("house_" + id)
		if im == null: return null
		greyHouses[id] = Pic.grey(im)
	return greyHouses[id]

static func Art_warmMap():
	pass

static func Art_shopHouse(ctx = null, id = null, x = null, y = null, own = null, zoom = null):
	if zoom == null: zoom = 1.0
	var im = (img(("house_" + G.s(id))) if G.t(own) else greyHouse(id))
	if (not G.t(im)):
		return false
	var z = (CONFIG.MAP.get("ZOOM") * zoom)
	ctx.drawImage(im, (x - (140.0 * z)), (y - (225.0 * z)), (280.0 * z), (310.0 * z))
	return true

static func Art_text(ctx = null, str_ = null, x = null, y = null, size = null, color = null, align = null, glow = null, weight = null):
	if align == null: align = "center"
	if glow == null: glow = 0.0
	if weight == null: weight = 800.0
	if (CONFIG.tall > 1.0):
		var _t1 = func():
			return Art_text(ctx, str_, x, y, size, color, align, glow, weight)
		CONFIG.keep(ctx, x, y, _t1)
		return
	if G.includes((G.s(str_)), CONFIG.CURRENCY):
		var at = [(x - (GUI.width(ctx, str_, size, weight) * (0.5 if (align == "center") else (1.0 if (align == "right") else 0.0))))]
		var _t2 = func(part, i):
			if G.t(i):
				GUI.icon(ctx, "coin", (at[0] + (size * 0.53)), (y - (size * 0.03)), (size * 0.56))
				at[0] += (size * 1.2)
			if G.t(part):
				Art_text(ctx, part, at[0], y, size, color, "left", glow, weight)
				at[0] += GUI.width(ctx, part, size, weight)
		G.forEach(G.split((G.s(str_)), CONFIG.CURRENCY), _t2)
		return
	ctx.save()
	ctx.font = ((G.s(size) + "px \"Lilita One\", \"Trebuchet MS\", sans-serif") if (weight >= 700.0) else ("600 " + G.s(size) + "px \"Fredoka\", \"Trebuchet MS\", sans-serif"))
	ctx.textAlign = align
	ctx.textBaseline = "middle"
	if (G.t(glow) or ((size >= 20.0) and G.re("(?i)^#f{3,}", color))):
		ctx.lineJoin = "round"
		ctx.lineWidth = max(3.0, (size * 0.17))
		ctx.strokeStyle = "#4a2408"
		ctx.strokeText(str_, x, (y + (size * 0.05)))
		ctx.strokeText(str_, x, y)
	ctx.fillStyle = color
	ctx.fillText(str_, x, y)
	ctx.restore()

static func Art_puff(ctx = null, x = null, y = null, r = null, color = null):
	ctx.puff(x, y, r * 1.5, color.substr(0, 7))

