// Made by tools/convert.js from the game code. Change the game there, not here.
@file:Suppress("ALL", "UNCHECKED_CAST")

package com.neonbites.game

import com.neonbites.engine.*
import kotlin.math.*

object Sprites {
    lateinit var SHOP_ORDER: Arr
    lateinit var USUAL: Obj
    lateinit var TOPS: Arr
    lateinit var SHOP_OF: Obj
    lateinit var LIFT: Obj
    lateinit var imgs: Obj
    lateinit var burntCache: Obj
    lateinit var NAMES: Obj
    lateinit var ACTS: Arr
    lateinit var oldLight: (Ctx, Boolean) -> Unit
    lateinit var greyHouses: Obj
    var warm: Any? = null
    lateinit var soft: Obj

    fun setup() {
        SHOP_ORDER = arr("hotdog", "donut", "pizza", "beach", "taco", "ramen", "sushi", "crepe", "waffle", "kebab", "dumpling", "pho", "curry", "fishchips", "bbq", "paella", "icecream")
        USUAL = obj("hotdog" to 3.0, "donut" to 6.0, "pizza" to 1.0, "beach" to 7.0, "taco" to 3.0, "ramen" to 3.0, "sushi" to 3.0, "crepe" to 5.0, "waffle" to 3.0, "kebab" to 3.0, "dumpling" to 5.0, "pho" to 3.0, "curry" to 3.0, "fishchips" to 3.0, "bbq" to 5.0, "paella" to 5.0, "icecream" to 5.0)
        TOPS = (CONFIG.SHOPS.values().flatMap { _s, _ ->
            val s = (_s as Obj)
            s["toppings"]
        }.reduce(arr()) { _m, _t ->
            val m = (_m as Arr)
            val t = _t
            (if (m.has(t)) m else m.concat(arr(t)))
        } as Arr).sort()
        SHOP_OF = fromEntries(CONFIG.SHOPS.entries().map { _t68, _ ->
            val _t69 = (_t68 as Arr)
            val id: String = _t69.s(0)
            val s: Obj = _t69.o(1)
            arr(s["main"], id)
        })
        Sprites.SHOP_OF["bun"] = "beach"
        Sprites.SHOP_OF["patty"] = (Sprites.SHOP_OF["bun"] as String?)
        LIFT = obj("beach" to 8.0, "kebab" to 7.0, "hotdog" to -1.0, "taco" to 5.0, "crepe" to 6.0, "pizza" to 4.0, "waffle" to 8.0, "bbq" to 9.0, "donut" to 3.0, "fishchips" to 3.0, "icecream" to 3.0)
        imgs = obj()
        burntCache = obj()
        NAMES = obj("sourcream" to "SOUR CREAM", "pinkglaze" to "PINK GLAZE", "chocsauce" to "CHOC SAUCE", "chillioil" to "CHILLI OIL", "bbqsauce" to "BBQ SAUCE")
        ACTS = arr("hold", "cheer", "wave", "shrug", "fist", "cross")
        oldLight = { _a0: Ctx, _a1: Boolean -> Sprites.Art_lighting(_a0, _a1) }
        greyHouses = obj()
        warm = null
        soft = obj()
    }

    fun img(name: String): Pic? = if (App.loading != null) Host.os.picIfReady(name) else Host.pic(name)         // the loading screen never waits

    fun Art_loaded(town: Any? = null): Double = if (App.loading != null) Host.os.warmed() else 1.0

    fun Art_needTown() {}

    fun barName(): String? {
        val n: Double = CONFIG.diff().d("toppings")
        val s: String? = (Save.data["shop"] as String?)
        return (if ((n == 3.0)) ("bar_" + str(s)) else (if ((n == 2.0)) "bar_${str(s)}_2" else (if ((s == "beach")) "bar_buns" else (null as String?))))
    }

    fun styled(piece: String, plain: Any?): Any? {
        return Styles.worn(piece).let { _t271 -> if (truthy(_t271)) _t271 else plain }
    }

    fun cookName(n: Double): String {
        return "cook_${str((Save.data["shop"] as String?))}_${str(n)}${(if (truthy(Styles.worn("stove"))) ("_" + Styles.worn("stove")) else "")}"
    }

    fun drinksName(): String {
        return "drinks_${str(Sprites.styled("drinks", CONFIG.THEME))}_${str((arr("2", "2", "2m", "3")[CONFIG.diff().d("flavors")] as String?))}"
    }

    fun boxName(look: String): String {
        return (if (truthy(CONFIG.coldBox())) "warmer_${str((Save.data["shop"] as String?))}${(if (truthy(look)) ("_" + look) else "")}" else "warmer_${str((if (truthy(look)) look else CONFIG.THEME))}")
    }

    fun keeperName(): String {
        return Sprites.boxName(Styles.worn("box"))
    }

    fun floorName(): String {
        return ("floor_" + str(Sprites.styled("counter", CONFIG.THEME)))
    }

    fun trashName(open: Double): String {
        return "trash_${str(Sprites.styled("bin", CONFIG.THEME))}_${str(open)}"
    }

    fun Art_kitchen(): Arr {
        return arr(("food_" + str((Save.data["shop"] as String?))), Sprites.cookName(len((CONFIG.STATIONS.o(0)["slots"] as Arr?))), Sprites.barName(), Sprites.floorName(), Sprites.drinksName(), ("rack_" + str(Sprites.styled("drinks", CONFIG.THEME))), Sprites.keeperName(), Sprites.trashName(0.0), Sprites.trashName(1.0)).filter { _n, _ ->
            val n = (_n as String?)
            !(!truthy(n))
        }.concat(Regulars.here().concat(arr(48.0, 49.0)).flatMap { _i, _ ->
            val i = num(_i)
            arr(("person" + str(i)), ("acts" + str(i)))
        })
    }

    fun CONFIG_useShop(id: String?) {
        CONFIG.useShop(id)
        for (_n in Sprites.Art_kitchen()) {
            val n = (_n as String?)
            Sprites.img(n!!)
        }
    }

    fun burn(im: Pic, sx: Double, sy: Double, h: Double, shop: String): Pic? = if (shop == "icecream") Host.tint(im, sx, sy, 260.0, h, "rgba(205,140,120,.45)") else Host.tint(im, sx, sy, 260.0, h, "rgba(24,14,10,.74)")

    fun shadow(ctx: Ctx, x: Double, y: Double, rx: Double, ry: Double, a: Double = 0.28) {
        val g: Grad = ctx.createRadialGradient(0.0, 0.0, 0.0, 0.0, 0.0, 1.0)
        g.addColorStop(0.0, "rgba(60,25,5,${str(a)})")
        g.addColorStop(0.65, "rgba(60,25,5,${str((a * 0.75))})")
        g.addColorStop(1.0, "rgba(60,25,5,0)")
        ctx.save()
        ctx.translate(x, y)
        ctx.scale(rx, ry)
        ctx.fillStyle = g
        ctx.beginPath()
        ctx.arc(0.0, 0.0, 1.0, 0.0, 7.0)
        ctx.fill()
        ctx.restore()
    }

    fun cell(ctx: Ctx, shop: String?, n: Double?, x: Any?, y: Double, s: Double, burnt: Boolean?): Boolean {
        var im: Pic? = Sprites.img(("food_" + str(shop)))
        if (!(im != null)) {
            return false
        }
        val h: Double = (if ((shop == "icecream")) 300.0 else 260.0)
        val a: Double = (if ((shop == "icecream")) 0.72 else 0.64)
        var sx: Double = ((num(n) % 5.0) * 260.0)
        var sy: Double = (floor((num(n) / 5.0)) * h)
        if ((burnt == true)) {
            val k: String = "${str(shop)}${str(n)}"
            if (!((Sprites.burntCache[k] as Pic?) != null)) {
                Sprites.burntCache[k] = Sprites.burn(im!!, sx, sy, h, shop!!)
            }
            im = (Sprites.burntCache[k] as Pic?)
            sy = 0.0
            sx = sy
        }
        val q: Double = (if (((burnt == true) && (shop == "icecream"))) 0.62 else 1.0)
        ctx.drawImage(im!!, sx, sy, 260.0, h, (num(x) - (65.0 * s)), (y - ((((h / 2.0) * a) * s) * q)), (130.0 * s), (((h / 2.0) * s) * q))
        return true
    }

    fun maskOf(shop: String, tops: Arr?): Double? {
        return (if ((tops != null)) num(tops!!.reduce(0.0) { _m, _t ->
            val m = num(_m)
            val t = _t
            (m.toInt() or (1.0.toInt() shl ((CONFIG.SHOPS[shop] as Obj?)!!["toppings"] as Arr).indexOf(t).toInt()).toDouble().toInt()).toDouble()
        }) else (Sprites.USUAL[shop] as Double?))
    }

    fun Art_food(ctx: Ctx, id: Any?, x: Double, y: Double?, s_: Double? = null, o: Obj = obj()) {
        val s: Double = s_ ?: 1.0
        if ((CONFIG.tall > 1.0)) {
            CONFIG.keep(ctx, x, (num(y) + (20.0 * s)), { Sprites.Art_food(ctx, id, x, y, s, o) })
            return
        }
        if (same(id, "soda")) {
            val im: Pic? = Sprites.img("cups")
            if (!(im != null)) {
                SkinArt.Art_food2(ctx, id, x, y, s, o)
                return
            }
            val k: Double = (s * 1.12)
            val f: Double = ((o["fill"] as Double?) ?: 1.0)
            val gy: Double = (num(y) + (32.0 * s))
            val col: Double? = (obj("cola" to 1.0, "orange" to 2.0, "lemon" to 3.0)[(o["flavor"] as String?).let { _t273 -> if (truthy(_t273)) _t273!! else "cola" }] as Double?)
            val top: Double = (gy - (92.4 * k))
            val cup: (Double?, Double) -> Unit = { c_: Double?, from_: Double ->
                var c: Double? = c_
                var from: Double = from_
                ctx.drawImage(im!!, (num(c) * 160.0), (220.0 * from), 160.0, (220.0 * (1.0 - from)), (x - (40.0 * k)), (top + ((110.0 * k) * from)), (80.0 * k), ((110.0 * k) * (1.0 - from)))
            }
            if ((f >= 1.0)) {
                cup(col, 0.0)
                return
            }
            cup(0.0, 0.0)
            if ((f > 0.02)) {
                cup(col, (0.9 - (0.5 * f)))
            }
            return
        }
        val shop: String? = (Sprites.SHOP_OF[str(id)] as String?)
        if (!truthy(shop)) {
            SkinArt.Art_food2(ctx, id, x, y, s, o)
            return
        }
        val n: Double? = (if (same(id, "patty")) 9.0 else (if (same(id, "bun")) 10.0 else (if ((same(id, "burger") && ((o["patty"] as Boolean?) == false))) (10.0 + num(Sprites.maskOf("beach", ((o["tops"] as Arr?) ?: arr())))) else Sprites.maskOf(shop!!, (o["tops"] as Arr?)))))
        if (!(Sprites.img(("food_" + shop!!)) != null)) {
            val ic: Pic? = Sprites.img("icons")
            val i: Double = Sprites.SHOP_ORDER.indexOf(shop!!)
            if (!(ic != null)) {
                SkinArt.Art_food2(ctx, id, x, y, s, o)
                return
            }
            ctx.drawImage(ic!!, ((i % 5.0) * 170.0), (floor((i / 5.0)) * 170.0), 170.0, 170.0, (x - (65.0 * s)), (num(y) - (62.0 * s)), (130.0 * s), (130.0 * s))
            return
        }
        Sprites.cell(ctx, shop!!, n, x, (num(y) + (20.0 * s)), (s * 1.06), (o["burnt"] as Boolean?))
    }

    fun Art_topping(ctx: Ctx, id: Any?, x: Double, y: Double, s: Double = 1.0) {
        val im: Pic? = Sprites.img("tops")
        val i: Double = Sprites.TOPS.indexOf(id)
        if ((!(im != null) || (i < 0.0))) {
            SkinArt.Art_topping2(ctx, id, x, y, s)
            return
        }
        val w: Double = (50.0 * s)
        ctx.drawImage(im!!, ((i % 8.0) * 96.0), (floor((i / 8.0)) * 96.0), 96.0, 96.0, (x - (w / 2.0)), (y - (w * 0.56)), w, w)
    }

    fun Art_plate(ctx: Ctx, x: Double, y: Double, hi: Any?) {
        val im: Pic? = Sprites.img("plate")
        if (!(im != null)) {
            SkinArt.Art_plate(ctx, x, y, hi)
            return
        }
        ctx.drawImage(im!!, (x - 65.0), (y - 60.5), 130.0, 110.0)
        if (truthy(hi)) {
            ctx.beginPath()
            ctx.ellipse(x, (y - 3.0), 56.0, 38.0, 0.0, 0.0, 7.0)
            ctx.lineWidth = 5.0
            ctx.strokeStyle = hi
            ctx.stroke()
        }
    }

    fun piece(ctx: Ctx, name: String?, d: Any?, dx: Double = 0.0): Boolean {
        val im: Pic? = Sprites.img(name!!)
        if (!(im != null)) {
            return false
        }
        val pt: Double = (if ((num((prop(d, "h") as Double?)) > 120.0)) 14.0 else 38.0)
        Sprites.shadow(ctx, ((num(prop(d, "x")) + dx) + (num(prop(d, "w")) / 2.0)), (num((prop(d, "y") as Double?)) + num((prop(d, "h") as Double?))), (num(prop(d, "w")) * 0.54), 11.0, 0.24)
        ctx.drawImage(im!!, ((num(prop(d, "x")) + dx) - 14.0), (num((prop(d, "y") as Double?)) - pt), (num(prop(d, "w")) + 28.0), ((num((prop(d, "h") as Double?)) + 14.0) + pt))
        return true
    }

    fun tag(ctx: Ctx, label: Any?, x_: Double, y: Double, color: Any?, centre: Boolean?) {
        var x: Double = x_
        if ((CONFIG.tall > 1.0)) {
            CONFIG.keep(ctx, (if ((centre == true)) x else (x + 20.0)), (y + 20.0), { Sprites.tag(ctx, label, x, y, color, centre) })
            return
        }
        ctx.font = "15px \"Lilita One\", \"Trebuchet MS\", sans-serif"
        val w: Double = (ctx.measureText(label).width + 20.0)
        if ((centre == true)) {
            x -= (w / 2.0)
        }
        Art.rr(ctx, x, y, w, 20.0, 10.0)
        ctx.fillStyle = SkinArt.lin(ctx, 0.0, y, 0.0, (y + 20.0), arr(arr(0.0, Art.lerpColor(color, "#ffffff", 0.35)), arr(0.5, color), arr(1.0, Art.lerpColor(color, "#000000", 0.18))))
        ctx.fill()
        ctx.lineWidth = 2.0
        ctx.strokeStyle = "#4a2408"
        ctx.stroke()
        Art.rr(ctx, (x + 5.0), (y + 3.0), (w - 10.0), 5.0, 2.5)
        ctx.fillStyle = "rgba(255,255,255,.35)"
        ctx.fill()
        Sprites.Art_text(ctx, label, (x + (w / 2.0)), (y + 11.0), 13.0, "#ffffff", "center", 0.0, 900.0)
    }

    fun Art_stylePic(ctx: Ctx, piece: String, look: String, x: Double, y: Double) {
        val n: Double = len((CONFIG.STATIONS.o(0)["slots"] as Arr?))
        val th: Any? = (if (truthy(look)) look else CONFIG.THEME)
        val im: Pic? = Sprites.img((if ((piece == "stove")) "cook_${str((Save.data["shop"] as String?))}_${str(n)}${(if (truthy(look)) ("_" + look) else "")}" else (if ((piece == "box")) Sprites.boxName(look) else (if ((piece == "drinks")) "drinks_${str(th)}_2" else (if ((piece == "counter")) ("floor_" + str(th)) else "trash_${str(th)}_0")))))
        if (!(im != null)) {
            return
        }
        if ((piece == "stove")) {
            ctx.drawImage(im!!, 0.0, 0.0, (im!!.width * 0.46), im!!.height, (x - 91.0), (y - 66.0), 183.0, ((183.0 * im!!.height) / (im!!.width * 0.46)))
        } else if ((piece == "counter")) {
            ctx.drawImage(im!!, 0.0, 0.0, (im!!.width * 0.3), (im!!.height * 0.95), (x - 76.0), (y - 75.0), 152.0, 150.0)
        } else {
            val w: Double = (if ((piece == "drinks")) 150.0 else 140.0)
            ctx.drawImage(im!!, (x - (w / 2.0)), ((y - (((w * im!!.height) / im!!.width) / 2.0)) + 2.0), w, ((w * im!!.height) / im!!.width))
        }
    }

    fun smoker(ctx: Ctx, s: CookSlot, t: Double, c: Double) {
        val d: Obj? = s.def
        val shut: Boolean = ((s.state == "cooking") && !(num(s.flipAnim) > 0.0))
        val x: Any? = s.x
        val top: Double = (num((d!!["y"] as Double?)) - 8.0)
        if ((num(s.lid) <= 0.0)) {
            return
        }
        val im: Pic? = Sprites.img(Sprites.cookName(len(s.st.slots)))
        if (!(im != null)) {
            return
        }
        val k: Double = ((num(s.lid) * num(s.lid)) * (3.0 - (2.0 * num(s.lid))))
        val q: Double = (im!!.width / (num(d!!["w"]) + 28.0))
        val sx: Double = ((((num(x) - 57.0) - num(d!!["x"])) + 14.0) * q)
        val low: Double = (65.0 * k)
        ctx.drawImage(im!!, sx, (6.0 * q), (114.0 * q), (24.0 * q), (num(x) - 57.0), top, 114.0, (24.0 + low))
        ctx.drawImage(im!!, sx, (30.0 * q), (114.0 * q), (36.0 * q), (num(x) - 57.0), ((top + 24.0) + low), 114.0, 36.0)
        if ((k > 0.4)) {
            val wy: Double = (top + 15.0)
            val wh: Double = (8.0 + (45.0 * k))
            val g: Double = (0.55 + (0.12 * sin(((t * 5.0) + num(x)))))
            ctx.save()
            Art.rr(ctx, (num(x) - 43.0), wy, 86.0, wh, 12.0)
            ctx.fillStyle = "#2a1410"
            ctx.fill()
            ctx.clip()
            ctx.fillStyle = SkinArt.lin(ctx, 0.0, wy, 0.0, (wy + wh), arr(arr(0.0, "rgba(255,120,30,0)"), arr(1.0, "rgba(255,130,30,${str(g)})")))
            ctx.fillRect((num(x) - 43.0), wy, 86.0, wh)
            Sprites.cell(ctx, "bbq", 8.0, x, ((wy + (wh / 2.0)) + 7.0), 0.88, false)
            ctx.save()
            ctx.globalAlpha *= c
            Sprites.cell(ctx, "bbq", 9.0, x, ((wy + (wh / 2.0)) + 7.0), 0.88, false)
            ctx.restore()
            ctx.globalAlpha *= 0.4
            for (_i in 0 until 3) {
                val i = _i.toDouble()
                Sprites.Art_puff(ctx, ((num(x) - 50.0) + (((t * 16.0) + (i * 36.0)) % 104.0)), (((wy + 14.0) + (i * 11.0)) + (4.0 * sin(((t * 2.0) + (i * 2.0))))), 15.0, "#ece4de")
            }
            ctx.restore()
            Art.rr(ctx, (num(x) - 43.0), wy, 86.0, wh, 12.0)
            ctx.lineWidth = 3.5
            ctx.strokeStyle = GUI.INK
            ctx.stroke()
            ctx.beginPath()
            ctx.moveTo((num(x) - 33.0), (wy + 17.0))
            ctx.lineTo((num(x) - 24.0), (wy + 7.0))
            ctx.lineWidth = 4.0
            ctx.lineCap = "round"
            ctx.strokeStyle = "rgba(255,255,255,.6)"
            ctx.stroke()
            ctx.lineCap = "butt"
        }
        if (((shut && (num(s.lid) >= 1.0)) && (random() < (24.0 * FX.live)))) {
            FX.puff(x, (top + 2.0), (if ((random() < 0.5)) "#d8d2ce" else "#b8b0ac"), 1.0, 12.0, 36.0)
        }
    }

    fun brush(ctx: Ctx, x: Any?, y: Double, p: Double) {
        ctx.save()
        ctx.translate(((num(x) - 38.0) + (76.0 * p)), ((y - 6.0) + (7.0 * sin((p * 19.0)))))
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
    }

    fun Art_counter(ctx: Ctx, y: Double, h: Double) {
        val im: Pic? = Sprites.img(Sprites.floorName())
        if (!(im != null)) {
            SkinArt.Art_counter(ctx, y, h)
            return
        }
        Sprites.floorPic(ctx, im!!, (y - 10.0), ((CONFIG.H - y) + 10.0))
    }

    fun floorPic(ctx: Ctx, im: Pic, y: Double, h: Double) {
        val V: Obj = CONFIG.VIEW
        val W: Double = CONFIG.W
        val px: Double = (im.width / W)
        val ph: Double = (im.height / h)
        val m: Double = ceil(num(V["x"]))
        val n: Double = ceil(num((V["y"] as Double?)))
        ctx.drawImage(im, 0.0, y, W, h)
        if (truthy(m)) {
            for (_t274 in arr(arr(0.0, 0.0), arr((W - m), (2.0 * W)))) {
                val _t275 = (_t274 as Arr)
                val sx: Double = _t275.d(0)
                val x: Double = _t275.d(1)
                ctx.save()
                ctx.translate(x, 0.0)
                ctx.scale(-1.0, 1.0)
                ctx.drawImage(im, (sx * px), 0.0, (m * px), im.height, (if (truthy(x)) (W - m) else 0.0), y, (m + 0.5), h)
                ctx.restore()
            }
        }
        if (truthy(n)) {
            ctx.save()
            ctx.translate(0.0, (2.0 * (y + h)))
            ctx.scale(1.0, -1.0)
            ctx.drawImage(im, 0.0, ((h - n) * ph), im.width, (n * ph), (-m), ((y + h) - n), (W + (2.0 * m)), (n + 0.5))
            ctx.restore()
        }
    }

    fun Art_floor(ctx: Ctx, y: Double) {
        if (!(Sprites.img(Sprites.floorName()) != null)) {
            SkinArt.Art_floor(ctx, y)
        }
    }

    fun Art_person(ctx: Ctx, x: Double, y: Double, look: Obj, mood: String, t: Double, act_: String? = null) {
        val act: String = act_ ?: ""
        val im: Pic? = Sprites.img(("person" + str((look["who"] as Double?))))
        val am: Pic? = (if (truthy(act)) Sprites.img(("acts" + str((look["who"] as Double?)))) else (null as Pic?))
        if (!(im != null)) {
            SkinArt.Art_person(ctx, x, y, look, mood, t)
            return
        }
        val k: Double = (1.0 + (sin(((t * 2.2) + num((look["who"] as Double?)))) * 0.006))
        Sprites.shadow(ctx, (x + 44.0), (y + 96.0), 74.0, 20.0, 0.34)
        ctx.save()
        ctx.translate(x, (y + 114.0))
        ctx.scale(1.0, k)
        if ((mood == "angry")) {
            ctx.rotate((sin((t * 22.0)) * (if ((am != null)) 0.035 else 0.012)))
        }
        if ((am != null)) {
            ctx.drawImage(am!!, (Sprites.ACTS.indexOf(act) * 357.0), 0.0, 357.0, 360.0, -105.0, -211.7, 210.0, 211.7)
        } else {
            ctx.drawImage(im!!, (num((obj("ok" to 0.0, "happy" to 1.0, "worried" to 2.0, "angry" to 3.0)[mood] as Double?)) * 255.0), 0.0, 255.0, 350.0, -75.0, -206.0, 150.0, 206.0)
        }
        ctx.restore()
        if ((mood == "angry")) {
            val q: Double = (1.0 + (0.18 * sin((t * 12.0))))
            ctx.save()
            ctx.translate((x + 50.0), (y - 62.0))
            ctx.scale(q, q)
            ctx.lineCap = "round"
            for (_t276 in arr(arr(9.0, "#ffffff"), arr(5.0, "#f0302a"))) {
                val _t277 = (_t276 as Arr)
                val w: Double = _t277.d(0)
                val c: String = _t277.s(1)
                for (_t278 in arr(arr(1.0, 1.0), arr(-1.0, 1.0), arr(1.0, -1.0), arr(-1.0, -1.0))) {
                    val _t279 = (_t278 as Arr)
                    val sx: Double = _t279.d(0)
                    val sy: Double = _t279.d(1)
                    ctx.beginPath()
                    ctx.moveTo((sx * 13.0), (sy * 4.5))
                    ctx.quadraticCurveTo((sx * 4.5), (sy * 4.5), (sx * 4.5), (sy * 13.0))
                    ctx.lineWidth = w
                    ctx.strokeStyle = c
                    ctx.stroke()
                }
            }
            ctx.restore()
        }
    }

    fun Art_beach(ctx: Ctx, t: Double, bottom: Double, fever: Boolean) {
        val play: Boolean = (bottom < 300.0)
        val im: Pic? = Sprites.img((if (play) "beach" else "menu"))
        if (!(im != null)) {
            SkinArt.Art_beach(ctx, t, bottom, fever)
            return
        }
        val W: Double = CONFIG.W
        val hz: Double = (bottom * 0.44)
        val sh: Double = (if (play) (bottom * 0.64) else (bottom * 0.535))
        ctx.drawImage(im!!, 0.0, 0.0, W, bottom)
        ctx.fillStyle = "#ffffff"
        for (_i in 0 until 34) {
            val i = _i.toDouble()
            val a: Double = sin(((t * 2.4) + (i * 1.7)))
            if ((a <= 0.2)) {
                continue
            }
            ctx.globalAlpha = (a * 0.75)
            ctx.fillRect((((i * 173.3) + (sin(((t * 0.3) + i)) * 8.0)) % W), ((hz + 3.0) + ((((i * 37.0) % 100.0) / 100.0) * ((sh - hz) - 6.0))), (5.0 + ((i % 4.0) * 2.0)), 1.6)
        }
        ctx.globalAlpha = 1.0
        if (fever) {
            ctx.fillStyle = SkinArt.lin(ctx, 0.0, 0.0, 0.0, bottom, arr(arr(0.0, "rgba(255,60,170,.42)"), arr(1.0, "rgba(255,170,60,.25)")))
            ctx.fillRect(0.0, 0.0, W, bottom)
        }
    }

    fun Art_beach2(ctx: Ctx, t: Double, bottom: Double, fever: Boolean) {
        CONFIG.cover(ctx, (if ((bottom < 300.0)) 150.0 else (bottom / 2.0)), { Sprites.Art_beach(ctx, t, bottom, fever) })
    }

    fun Art_lighting(ctx: Ctx, fever: Boolean) {

    }

    fun Art_town(ctx: Ctx, mx: Double, my: Double, z_: Double? = null) {
        val z: Double = z_ ?: 1.0
        val M: Obj = CONFIG.MAP
        val tw: Double = (M.d("TW") * z)
        val th: Double = (M.d("TH") * z)
        ctx.fillStyle = "#4fc4ec"
        CONFIG.fill(ctx)
        run {
            var r: Double = 0.0
            while (((r * M.d("TH")) < M.d("H"))) {
                run {
                    var c: Double = 0.0
                    while (((c * M.d("TW")) < M.d("W"))) {
                        run body@{
                            val x: Double = ((c * tw) - (mx * z))
                            val y: Double = ((r * th) - (my * z))
                            val im: Any? = (if (((((x < ((CONFIG.W + 200.0) + num(CONFIG.VIEW["x"]))) && (x > (((-tw) - 200.0) - num(CONFIG.VIEW["x"])))) && (y < ((CONFIG.H + 200.0) + num((CONFIG.VIEW["y"] as Double?))))) && (y > (((-th) - 200.0) - num((CONFIG.VIEW["y"] as Double?)))))) Sprites.img("town_${str(c)}_${str(r)}") else false)
                            if (truthy(im)) {
                                ctx.drawImage((im as Pic), x, y, (tw + (1.5 * z)), (th + (1.5 * z)))
                            }
                        }
                        c += 1.0
                    }
                }
                r += 1.0
            }
        }
    }

    fun greyHouse(id: String): Pic? { if (greyHouses[id] == null) img("house_" + id)?.let { greyHouses[id] = Host.grey(it) }; return greyHouses[id] as Pic? }

    fun Art_warmMap() {}

    fun Art_shopHouse(ctx: Ctx, id: String?, x: Double, y: Double, own: Boolean, zoom_: Double? = null): Boolean {
        val zoom: Double = zoom_ ?: 1.0
        val im: Pic? = (if (own) Sprites.img(("house_" + str(id))) else Sprites.greyHouse(id!!))
        if (!(im != null)) {
            return false
        }
        val z: Double = (CONFIG.MAP.d("ZOOM") * zoom)
        ctx.drawImage(im!!, (x - (140.0 * z)), (y - (225.0 * z)), (280.0 * z), (310.0 * z))
        return true
    }

    fun Art_text(ctx: Ctx, str: Any?, x: Any?, y: Double?, size: Double, color: String?, align: String = "center", glow: Double = 0.0, weight: Double = 800.0) {
        if ((CONFIG.tall > 1.0)) {
            CONFIG.keep(ctx, x, y, { Sprites.Art_text(ctx, str, x, y, size, color, align, glow, weight) })
            return
        }
        if ("${str(str)}".contains(CONFIG.CURRENCY)) {
            var at: Double = (num(x) - (GUI.width(ctx, str, size, weight) * (if ((align == "center")) 0.5 else (if ((align == "right")) 1.0 else 0.0))))
            "${str(str)}".splitArr(CONFIG.CURRENCY).forEach { _part, _i ->
                val part = (_part as String)
                val i = num(_i)
                if (truthy(i)) {
                    GUI.icon(ctx, "coin", (at + (size * 0.53)), (num(y) - (size * 0.03)), (size * 0.56), null)
                    at += (size * 1.2)
                }
                if (truthy(part)) {
                    Sprites.Art_text(ctx, part, at, y, size, color, "left", glow, weight)
                    at += GUI.width(ctx, part, size, weight)
                }
            }
            return
        }
        ctx.save()
        ctx.font = (if ((weight >= 700.0)) "${str(size)}px \"Lilita One\", \"Trebuchet MS\", sans-serif" else "600 ${str(size)}px \"Fredoka\", \"Trebuchet MS\", sans-serif")
        ctx.textAlign = align
        ctx.textBaseline = "middle"
        if ((truthy(glow) || ((size >= 20.0) && matches("(?i)^#f{3,}", str(color))))) {
            ctx.lineJoin = "round"
            ctx.lineWidth = maxOf(3.0, (size * 0.17))
            ctx.strokeStyle = "#4a2408"
            ctx.strokeText(str, num(x), (num(y) + (size * 0.05)))
            ctx.strokeText(str, num(x), num(y))
        }
        ctx.fillStyle = color
        ctx.fillText(str, num(x), num(y))
        ctx.restore()
    }

    fun Art_puff(ctx: Ctx, x: Double, y: Double, r: Double, color: String) { ctx.puff(x, y, r * 1.5, color.take(7)) }
}
