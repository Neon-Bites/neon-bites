// Made by tools/convert.js from the game code. Change the game there, not here.
@file:Suppress("ALL", "UNCHECKED_CAST")

package com.neonbites.game

import com.neonbites.engine.*
import kotlin.math.*

class SourceStation(def: Obj) : Entity() {
    override var def: Obj? = null
    var custom: Boolean = false
    var basketW: Double = 0.0
    override var bins: Arr? = null
    override var active: Boolean? = null
    override var lid: Double? = null
    override var dish: Obj? = null
    override var grab: Boolean? = null
    override var says: Obj? = null
    override var stay: Double? = null
    override var state: String? = null
    override var end: Double? = null
    override var joy: Double? = null
    override var nag: Double? = null
    override var sulk: Double? = null
    override var wordT: Double? = null
    override var line: String? = null
    override var marks: Obj? = null

    init {
        this.def = def
        this.custom = CONFIG.customOrders()
        val d: Obj = def
        this.basketW = (if (truthy((d["gives"] as String?))) (if (this.custom) 120.0 else (num(d["w"]) - 30.0)) else 0.0)
        val x0: Double = ((num(d["x"]) + 18.0) + (if (truthy(this.basketW)) (this.basketW + 8.0) else 0.0))
        val n: Double = len(CONFIG.TOPPINGS)
        val bw: Double = ((((num(plus(d["x"], d["w"])) - 18.0) - x0) - ((n - 1.0) * 8.0)) / n)
        this.bins = (if (this.custom) (CONFIG.TOPPINGS as Arr).map { _id, _i ->
            val id = (_id as String)
            val i = num(_i)
            obj("id" to id, "x" to (x0 + (i * (bw + 8.0))), "y" to (num((d["y"] as Double?)) + 30.0), "w" to bw, "h" to (num((d["h"] as Double?)) - 40.0))
        } else arr())
    }

    override fun update(_p0: Double, _p1: Game?) {

    }

    override fun draw(ctx: Ctx, _p1: Double, _p2: Game?) {
        if (drawPic(ctx) != false) return
        val d: Obj? = this.def
        SkinArt.Art_tray(ctx, d!!["x"], (d!!["y"] as Double?), d!!["w"], (d!!["h"] as Double?), d!!["label"], d!!["color"])
        val tx: Double = (num(d!!["x"]) + 12.0)
        val ty: Double = (num((d!!["y"] as Double?)) + 30.0)
        val tw: Double = (num(d!!["w"]) - 24.0)
        val th: Double = (num((d!!["h"] as Double?)) - 52.0)
        Art.rr(ctx, tx, ty, tw, th, 12.0)
        ctx.fillStyle = SkinArt.lin(ctx, 0.0, ty, 0.0, (ty + th), arr(arr(0.0, "#dfe5ec"), arr(1.0, "#9aa6b4")))
        ctx.fill()
        ctx.lineWidth = 2.5
        ctx.strokeStyle = "#4a5464"
        ctx.stroke()
        val comps: Arr = arr()
        if (truthy((d!!["gives"] as String?))) {
            comps.push(obj("id" to "bun", "x" to (tx + 6.0), "w" to (this.basketW - 6.0)))
        }
        for (_b in this.bins!!) {
            val b = (_b as Obj)
            comps.push(obj("id" to b.s("id"), "x" to b["x"], "w" to b["w"]))
        }
        for (_c in comps) {
            val c = (_c as Obj)
            val cy: Double = (ty + 6.0)
            val ch: Double = (th - 12.0)
            Art.rr(ctx, c["x"], cy, c["w"], ch, 8.0)
            ctx.fillStyle = (if ((c.s("id") == "bun")) SkinArt.lin(ctx, 0.0, cy, 0.0, (cy + ch), arr(arr(0.0, "#c88a4a"), arr(1.0, "#a8682a"))) else SkinArt.lin(ctx, 0.0, cy, 0.0, (cy + ch), arr(arr(0.0, "#5a6474"), arr(1.0, "#8a96a6"))))
            ctx.fill()
            ctx.save()
            Art.rr(ctx, c["x"], cy, c["w"], ch, 8.0)
            ctx.clip()
            ctx.fillStyle = "rgba(0,0,0,.3)"
            ctx.fillRect(num(c["x"]), cy, num(c["w"]), 6.0)
            ctx.restore()
            val mx: Double = (num(c["x"]) + (num(c["w"]) / 2.0))
            if ((c.s("id") == "bun")) {
                for (_i in 0 until 3) {
                    val i = _i.toDouble()
                    Sprites.Art_food(ctx, "bun", mx, (((cy + ch) - 26.0) - (i * 18.0)), minOf(0.9, (num(c["w"]) / 100.0)))
                }
            } else {
                val k: Double = minOf(1.25, (num(c["w"]) / 80.0))
                arr(arr(-14.0, 22.0), arr(14.0, 26.0), arr(0.0, 40.0), arr(-12.0, 50.0), arr(14.0, 52.0)).forEach { _t451, _ ->
                    val _t452 = (_t451 as Arr)
                    val ox: Double = _t452.d(0)
                    val oy: Double = _t452.d(1)
                    Sprites.Art_topping(ctx, c.s("id"), (mx + (ox * k)), (cy + (oy * (ch / 90.0))), (k * 0.95))
                }
            }
        }
        for (_c in comps) {
            val c = (_c as Obj)
            Sprites.Art_text(ctx, (if ((c.s("id") == "bun")) "BUNS" else (obj("sourcream" to "SOUR CREAM", "pinkglaze" to "PINK GLAZE", "chocsauce" to "CHOC SAUCE", "chillioil" to "CHILLI OIL", "bbqsauce" to "BBQ SAUCE")[c.s("id")] as String?).let { _t456 -> if (truthy(_t456)) _t456!! else c.s("id").uppercase() }), (num(c["x"]) + (num(c["w"]) / 2.0)), ((ty + th) - 13.0), 11.0, "#ffffff", "center", 6.0)
        }
        for (_i in 1 until upTo(comps.len)) {
            val i = _i.toDouble()
            val x: Double = (num((comps[i] as Obj?)!!["x"]) - 4.0)
            Art.rr(ctx, (x - 2.0), (ty + 2.0), 4.0, (th - 4.0), 2.0)
            ctx.fillStyle = "#eef2f6"
            ctx.fill()
        }
    }

    override fun binAt(x: Any?, y: Double?): Obj? {
        val d: Obj? = this.def
        val b: Obj? = (this.bins!!.find { _b, _ ->
            val b = (_b as Obj)
            ((((num(x) >= num(b["x"])) && (num(x) <= num(plus(b["x"], b["w"])))) && (num(y) >= num((b["y"] as Double?)))) && (num(y) <= (num((b["y"] as Double?)) + num((b["h"] as Double?)))))
        } as Obj?)
        if ((b != null)) {
            return b!!
        }
        if (((((truthy((d!!["gives"] as String?)) && (num(x) >= num(d!!["x"]))) && (num(x) <= ((num(d!!["x"]) + 12.0) + this.basketW))) && (num(y) >= num((d!!["y"] as Double?)))) && (num(y) <= (num((d!!["y"] as Double?)) + num((d!!["h"] as Double?)))))) {
            return obj("id" to (d!!["gives"] as String?)!!, "x" to (num(d!!["x"]) + 12.0), "y" to (num((d!!["y"] as Double?)) + 30.0), "w" to this.basketW, "h" to (num((d!!["h"] as Double?)) - 40.0))
        }
        return (null as Obj?)
    }

    override fun tap(_p0: Any?, _p1: Double?, _p2: Any?): Boolean? {
        return false
    }

    fun drawPic(ctx: Ctx): Boolean? {
        val d: Obj? = this.def
        if (!(Sprites.piece(ctx, Sprites.barName(), d))) {
            return false
        }
        Sprites.tag(ctx, d!!["label"], (num(d!!["x"]) + 8.0), (num((d!!["y"] as Double?)) + 1.0), d!!["color"], null)
        val label: (String, Double) -> Unit = { s_: String, x_: Double ->
            var s: String = s_
            var x: Double = x_
            Sprites.Art_text(ctx, s, x, (num((d!!["y"] as Double?)) + 147.5), 11.0, "#ffffff", "center", 0.0, 900.0)
        }
        if (truthy((d!!["gives"] as String?))) {
            label("BUNS", (if (this.custom) (num(d!!["x"]) + 75.0) else (num(d!!["x"]) + (num(d!!["w"]) / 2.0))))
        }
        this.bins!!.forEach { _b, _ ->
            val b = (_b as Obj)
            label((Sprites.NAMES[b.s("id")] as String?).let { _t460 -> if (truthy(_t460)) _t460!! else b.s("id").uppercase() }, (num(b["x"]) + (num(b["w"]) / 2.0)))
        }
        return null
    }

    override fun put(name: String, v: Any?) { when (name) {
        "def" -> def = (v as Obj?)
        "custom" -> custom = (v == true)
        "basketW" -> basketW = num(v)
        "bins" -> bins = (v as Arr?)
        "active" -> active = (v as Boolean?)
        "lid" -> lid = (v as Double?)
        "dish" -> dish = (v as Obj?)
        "grab" -> grab = (v as Boolean?)
        "says" -> says = (v as Obj?)
        "stay" -> stay = (v as Double?)
        "state" -> state = (v as String?)
        "end" -> end = (v as Double?)
        "joy" -> joy = (v as Double?)
        "nag" -> nag = (v as Double?)
        "sulk" -> sulk = (v as Double?)
        "wordT" -> wordT = (v as Double?)
        "line" -> line = (v as String?)
        "marks" -> marks = (v as Obj?)
        else -> super.put(name, v) } }

    override fun prop(name: String): Any? = when (name) {
        "def" -> def
        "custom" -> custom
        "basketW" -> basketW
        "bins" -> bins
        "active" -> active
        "lid" -> lid
        "dish" -> dish
        "grab" -> grab
        "says" -> says
        "stay" -> stay
        "state" -> state
        "end" -> end
        "joy" -> joy
        "nag" -> nag
        "sulk" -> sulk
        "wordT" -> wordT
        "line" -> line
        "marks" -> marks
        else -> none("SourceStation", name)
    }
}
