// Made by tools/convert.js from the game code. Change the game there, not here.
@file:Suppress("ALL", "UNCHECKED_CAST")

package com.neonbites.game

import com.neonbites.engine.*
import kotlin.math.*

class Rack(def: Obj) : Entity() {
    override var cups: Any? = null
    override var x: Any? = null
    override var w: Any? = null
    override var y: Double? = null
    override var h: Double? = null
    lateinit var spots: Arr
    var wiggle: Double = 0.0
    var item: String? = null
    var label: String? = null
    var color: String? = null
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
    override var dish: Obj? = null

    init {
        this.also { it.assign(def) }
        this.cups = filled(num(def["cups"]), null)
        this.spots = (this.cups as Arr).map { _, _i ->
            val i = num(_i)
            obj("x" to (num(this.x) + ((num(this.w) / num(def["cups"])) * (i + 0.5))), "y" to (num(this.y) + (num(this.h) * 0.58)))
        }
        this.wiggle = 0.0
    }

    override fun accept(opts_: Any?, _p1: Obj?): Boolean? {
        val opts: Any? = opts_ ?: obj()
        val i: Double = (this.cups as Arr).indexOf(null)
        if ((i < 0.0)) {
            return false
        }
        (this.cups as Arr)[i] = obj("flavor" to (prop(opts, "flavor") as String?), "grab" to false)
        return true
    }

    fun spotAt(x: Any?, y: Double?): Double {
        return this.spots.findIndex { _s, _i ->
            val s = (_s as Obj)
            val i = num(_i)
            ((((at(this.cups, i) as Obj?) != null) && (abs((num(x) - num(s["x"]))) < ((num(this.w) / len(this.cups)) / 2.0))) && (abs((num(y) - num((s["y"] as Double?)))) < 55.0))
        }
    }

    override fun update(dt: Double, _p1: Game?) {
        this.wiggle = maxOf(0.0, (this.wiggle - (dt * 3.0)))
    }

    override fun draw(ctx: Ctx, t: Double, game: Game?) {
        if (drawPic(ctx, t, game) != false) return
        val ox: Double = ((sin((t * 60.0)) * 5.0) * this.wiggle)
        SkinArt.Art_tray(ctx, (num(this.x) + ox), this.y, this.w, this.h, this.label, this.color)
        this.spots.forEach { _s, _i ->
            val s = (_s as Obj)
            val i = num(_i)
            Art.ellipse(ctx, (num(s["x"]) + ox), (num((s["y"] as Double?)) + 30.0), 20.0, 6.0, "rgba(0,0,0,.18)", null)
            if ((((at(this.cups, i) as Obj?) != null) && !((((at(this.cups, i) as Obj?)!!["grab"] as Boolean?) == true)))) {
                Sprites.Art_food(ctx, this.item, (num(s["x"]) + ox), (num((s["y"] as Double?)) + 4.0), (if ((this.item == "fries")) 0.5 else 0.55), obj("flavor" to ((at(this.cups, i) as Obj?)!!["flavor"] as String?)))
            }
        }
    }

    fun drawPic(ctx: Ctx, t: Double, game: Game?): Boolean? {
        val ox: Double = ((sin((t * 60.0)) * 5.0) * this.wiggle)
        if (!(Sprites.piece(ctx, ("rack_" + str(Sprites.styled("drinks", CONFIG.THEME))), this, ox))) {
            return false
        }
        this.spots.forEach { _s, _i ->
            val s = (_s as Obj)
            val i = num(_i)
            if ((((at(this.cups, i) as Obj?) != null) && !((((at(this.cups, i) as Obj?)!!["grab"] as Boolean?) == true)))) {
                Sprites.Art_food(ctx, this.item, (num(s["x"]) + ox), (num(this.y) + 60.0), 0.72, obj("flavor" to ((at(this.cups, i) as Obj?)!!["flavor"] as String?)))
            }
        }
        Sprites.tag(ctx, this.label, ((num(this.x) + (num(this.w) / 2.0)) + ox), ((num(this.y) + num(this.h)) - 21.0), this.color, true)
        return null
    }

    override fun put(name: String, v: Any?) { when (name) {
        "cups" -> cups = v
        "x" -> x = v
        "w" -> w = v
        "y" -> y = (v as Double?)
        "h" -> h = (v as Double?)
        "spots" -> spots = (v as Arr)
        "wiggle" -> wiggle = num(v)
        "item" -> item = (v as String?)
        "label" -> label = (v as String?)
        "color" -> color = (v as String?)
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
        "dish" -> dish = (v as Obj?)
        else -> super.put(name, v) } }

    override fun prop(name: String): Any? = when (name) {
        "cups" -> cups
        "x" -> x
        "w" -> w
        "y" -> y
        "h" -> h
        "spots" -> spots
        "wiggle" -> wiggle
        "item" -> item
        "label" -> label
        "color" -> color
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
        "dish" -> dish
        else -> none("Rack", name)
    }
}
