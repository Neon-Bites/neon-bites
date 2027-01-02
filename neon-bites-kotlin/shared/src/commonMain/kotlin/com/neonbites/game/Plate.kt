// Made by tools/convert.js from the game code. Change the game there, not here.
@file:Suppress("ALL", "UNCHECKED_CAST")

package com.neonbites.game

import com.neonbites.engine.*
import kotlin.math.*

class Plate(x: Double, y: Double, halfW: Double) : Entity() {
    override var x: Any? = null
    override var y: Double? = null
    var halfW: Double = 0.0
    override var dish: Obj? = null
    var pop: Double = 0.0
    var wiggle: Double = 0.0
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
        this.x = x
        this.y = y
        this.halfW = halfW
        this.dish = (null as Obj?)
        this.pop = 0.0
        this.wiggle = 0.0
    }

    override val ready: Boolean?
        get() {
            return (if ((this.dish != null)) (!same(this.dish!!["id"], "burger")).let { _t461 -> if (truthy(_t461)) _t461 else (this.dish!!["patty"] as Boolean?) } else null)
        }

    val old: Boolean?
        get() {
            return (if (((this.ready == true) && !same(this.dish!!["id"], "soda"))) (num((this.dish!!["age"] as Double?)) >= Reviews.COLD) else (if ((this.ready == true)) !same(this.dish!!["id"], "soda") else this.ready))
        }

    fun takes(item: Any?): Boolean {
        val d: Obj? = this.dish
        if (((d != null) && ((d!!["grab"] as Boolean?) == true))) {
            return false
        }
        if ((CONFIG.TOPPINGS as Arr).has(item)) {
            return !(!((((d != null) && ((d!!["tops"] as Arr?) != null)) && !((d!!["tops"] as Arr?)!!.has(item)))))
        }
        if (same(item, "patty")) {
            return !(!(((d != null) && same(d!!["id"], "burger")) && !((d!!["patty"] as Boolean?) == true)))
        }
        return !(d != null)
    }

    override fun accept(item: Any?, opts: Obj?): Boolean? {
        if (!this.takes(item)) {
            return false
        }
        if ((CONFIG.TOPPINGS as Arr).has(item)) {
            if ((((this.dish != null) && ((this.dish!!["tops"] as Arr?) != null)) && !((this.dish!!["tops"] as Arr?)!!.has(item)))) {
                (this.dish!!["tops"] as Arr?)!!.push(item)
                this.pop = 1.0
                return true
            }
            return false
        }
        if (same(item, "patty")) {
            if ((((this.dish != null) && same(this.dish!!["id"], "burger")) && !((this.dish!!["patty"] as Boolean?) == true))) {
                this.dish!!["patty"] = true
                this.dish!!["age"] = 0.0
                this.dish!!["kept"] = !(!((opts!!["kept"] as Boolean?) == true))
                this.dish!!["again"] = !(!((opts!!["again"] as Boolean?) == true))
                this.pop = 1.0
                return true
            }
            return false
        }
        if ((this.dish != null)) {
            return false
        }
        if (same(item, "bun")) {
            this.dish = obj("id" to "burger", "patty" to false, "tops" to (if (CONFIG.customOrders()) arr() else (null as Arr?)))
        } else {
            this.dish = obj("id" to item, "crispy" to !(!((opts!!["crispy"] as Boolean?) == true)), "tops" to (if ((CONFIG.customOrders() && same(item, CONFIG.shop()["main"]))) arr() else (null as Arr?)))
        }
        this.dish!!["age"] = 0.0
        this.dish!!["kept"] = !(!((opts!!["kept"] as Boolean?) == true))
        this.dish!!["again"] = !(!((opts!!["again"] as Boolean?) == true))
        this.dish!!["grab"] = false
        this.pop = 1.0
        return true
    }

    override fun update(dt: Double, _p1: Game?) {
        if ((this.ready == true)) {
            this.dish!!["age"] = this.dish!!.d("age") + dt
            if ((((Reviews.quality(this.dish!!["id"], this.dish) == 0.5) && !CONFIG.servedCold()) && (random() < (dt * 4.0)))) {
                FX.puff((num(this.x) + ((random() - 0.5) * 30.0)), (num(this.y) - 12.0), "#ffffff", 1.0, 5.0, 30.0)
            }
        }
        this.pop = maxOf(0.0, (this.pop - (dt * 4.0)))
        this.wiggle = maxOf(0.0, (this.wiggle - (dt * 3.0)))
    }

    override fun draw(ctx: Ctx, t: Double, game: Game?) {
        val x: Double = (num(this.x) + ((sin((t * 60.0)) * 6.0) * this.wiggle))
        val k: Double = minOf(1.0, (this.halfW / 52.0))
        ctx.save()
        ctx.translate(x, (num(this.y) + 26.0))
        ctx.scale(k, k)
        Sprites.Art_plate(ctx, 0.0, 0.0, null)
        ctx.restore()
        if ((!(this.dish != null) || ((this.dish!!["grab"] as Boolean?) == true))) {
            return
        }
        val s: Double = ((1.0 + (this.pop * 0.2)) * k)
        if (same(this.dish!!["id"], "burger")) {
            Sprites.Art_food(ctx, "burger", x, this.y, (s * 0.95), obj("patty" to (this.dish!!["patty"] as Boolean?), "tops" to (this.dish!!["tops"] as Arr?)))
        } else {
            Sprites.Art_food(ctx, this.dish!!["id"], x, this.y, (s * 0.85), obj("crispy" to (this.dish!!["crispy"] as Boolean?), "tops" to (this.dish!!["tops"] as Arr?)))
        }
        if ((this.ready == true)) {
            ctx.globalAlpha = (0.6 + (0.4 * sin((t * 6.0))))
            if (({ _a0: Ctx, _a1: Any?, _a2: Double, _a3: Double, _a4: Any?, _a5: Boolean? -> Sprites.tag(_a0, _a1, _a2, _a3, _a4, _a5) } != null)) {
                Sprites.tag(ctx, (if ((this.old == true)) (if (CONFIG.servedCold()) "NOT FRESH" else "COLD") else "READY"), x, (num(this.y) + 48.0), (if ((this.old == true)) "#2aa8f0" else "#3ab53a"), true)
            } else {
                Sprites.Art_text(ctx, "READY", x, (num(this.y) + 56.0), 14.0, "#1f8a3a", "center", 0.0)
            }
            ctx.globalAlpha = 1.0
        }
    }

    fun hit(x: Any?, y: Double?): Boolean {
        return (((abs((num(x) - num(this.x))) < this.halfW) && (num(y) > (num(this.y) - 60.0))) && (num(y) < (num(this.y) + 50.0)))
    }

    override fun put(name: String, v: Any?) { when (name) {
        "x" -> x = v
        "y" -> y = (v as Double?)
        "halfW" -> halfW = num(v)
        "dish" -> dish = (v as Obj?)
        "pop" -> pop = num(v)
        "wiggle" -> wiggle = num(v)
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
        "x" -> x
        "y" -> y
        "halfW" -> halfW
        "dish" -> dish
        "pop" -> pop
        "wiggle" -> wiggle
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
        "ready" -> ready
        "old" -> old
        else -> none("Plate", name)
    }
}
