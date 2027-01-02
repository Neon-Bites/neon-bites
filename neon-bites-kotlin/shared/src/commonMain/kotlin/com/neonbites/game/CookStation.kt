// Made by tools/convert.js from the game code. Change the game there, not here.
@file:Suppress("ALL", "UNCHECKED_CAST")

package com.neonbites.game

import com.neonbites.engine.*
import kotlin.math.*

class CookStation(def: Obj) : Entity() {
    override var def: Obj? = null
    override var slots: Arr? = null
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
        this.slots = (def["slots"] as Arr?)!!.map { _t449, _ ->
            val _t450 = (_t449 as Arr)
            val x: Double = _t450.d(0)
            val y: Double = _t450.d(1)
            val flavor: String? = (_t450[2] as String?)
            CookSlot(this, x, y, flavor)
        }
    }

    override fun update(dt: Double, game: Game?) {
        this.slots!!.forEach { _s, _ ->
            val s = _s
            (s as CookSlot).update(dt, game)
        }
    }

    override fun draw(ctx: Ctx, t: Double, _p2: Game?) {
        if (drawPic(ctx, t) != false) return
        val d: Obj? = this.def
        SkinArt.Art_tray(ctx, d!!["x"], (d!!["y"] as Double?), d!!["w"], (d!!["h"] as Double?), d!!["label"], d!!["color"])
        this.slots!!.forEach { _s, _ ->
            val s = _s
            (s as CookSlot).draw(ctx, t, null)
        }
    }

    override fun nearest(x: Any?, y: Double?): Any? {
        var best: Any? = null
        for (_s in this.slots!!) {
            val s = _s
            if (((s as CookSlot).hit(x, y) && (!truthy(best) || (hypot((num(x) - num(prop(s, "x"))), (num(y) - num((prop(s, "y") as Double?)))) < hypot((num(x) - num(prop(best, "x"))), (num(y) - num((prop(best, "y") as Double?)))))))) {
                best = s
            }
        }
        return best
    }

    override fun tap(x: Any?, y: Double?, game: Any?): Boolean? {
        val s: Any? = this.nearest(x, y)
        if (truthy(s)) {
            (s as CookSlot).tap(game, null, null)
        }
        return (s != null)
    }

    fun drawPic(ctx: Ctx, t: Double): Boolean? {
        val d: Obj? = this.def
        val drinks: Boolean = (d!!.s("id") == "drinks")
        val name: String = (if (drinks) Sprites.drinksName() else Sprites.cookName(len(this.slots)))
        if ((!(Sprites.img(name) != null) || (!drinks && !((Sprites.img(("food_" + str((Save.data["shop"] as String?)))) != null))))) {
            return false
        }
        Sprites.piece(ctx, name, d)
        Sprites.tag(ctx, d!!["label"], (num(d!!["x"]) + (num(d!!["w"]) / 2.0)), ((num((d!!["y"] as Double?)) + num((d!!["h"] as Double?))) - 21.0), d!!["color"], true)
        this.slots!!.forEach { _s, _ ->
            val s = _s
            if (((CONFIG.tall > 1.0) && !((d!!["smoke"] as Boolean?) == true))) {
                CONFIG.keep(ctx, prop(s, "x"), (num((prop(s, "y") as Double?)) + 20.0), { (s as CookSlot).drawArt(ctx, t) })
            } else {
                (s as CookSlot).drawArt(ctx, t)
            }
        }
        return null
    }

    override fun put(name: String, v: Any?) { when (name) {
        "def" -> def = (v as Obj?)
        "slots" -> slots = (v as Arr?)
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
        "slots" -> slots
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
        else -> none("CookStation", name)
    }
}
