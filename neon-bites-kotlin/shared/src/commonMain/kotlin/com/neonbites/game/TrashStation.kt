// Made by tools/convert.js from the game code. Change the game there, not here.
@file:Suppress("ALL", "UNCHECKED_CAST")

package com.neonbites.game

import com.neonbites.engine.*
import kotlin.math.*

class TrashStation(def: Obj) : Entity() {
    override var def: Obj? = null
    override var lid: Double? = null
    override var active: Boolean? = null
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
        this.lid = 0.0
    }

    override fun update(dt: Double, _p1: Game?) {
        this.lid = maxOf(0.0, (num(this.lid) - (dt * 3.0)))
    }

    override fun draw(ctx: Ctx, t: Double, game: Game?) {
        if (drawPic(ctx, t, game) != false) return
        val d: Obj? = this.def
        SkinArt.Art_tray(ctx, d!!["x"], (d!!["y"] as Double?), d!!["w"], (d!!["h"] as Double?), d!!["label"], "#3a9a4a")
        val cx: Double = (num(d!!["x"]) + (num(d!!["w"]) / 2.0))
        val cy: Double = ((num((d!!["y"] as Double?)) + (num((d!!["h"] as Double?)) / 2.0)) + 6.0)
        ctx.beginPath()
        ctx.moveTo((cx - 28.0), (cy - 28.0))
        ctx.lineTo((cx + 28.0), (cy - 28.0))
        ctx.lineTo((cx + 22.0), (cy + 42.0))
        ctx.lineTo((cx - 22.0), (cy + 42.0))
        ctx.closePath()
        ctx.fillStyle = SkinArt.lin(ctx, (cx - 28.0), 0.0, (cx + 28.0), 0.0, arr(arr(0.0, "#2f8a3a"), arr(0.4, "#5fd06a"), arr(1.0, "#246a2c")))
        ctx.fill()
        ctx.lineWidth = 2.5
        ctx.strokeStyle = "#1a4a20"
        ctx.stroke()
        for (_dx in arr(-10.0, 0.0, 10.0)) {
            val dx = num(_dx)
            ctx.strokeStyle = "rgba(0,0,0,.25)"
            ctx.lineWidth = 3.0
            ctx.beginPath()
            ctx.moveTo((cx + dx), (cy - 18.0))
            ctx.lineTo((cx + (dx * 0.8)), (cy + 34.0))
            ctx.stroke()
        }
        ctx.save()
        ctx.translate((cx - 32.0), (cy - 30.0))
        ctx.rotate(((-num(this.lid)) * 0.8))
        Art.rr(ctx, 0.0, -10.0, 64.0, 12.0, 6.0)
        ctx.fillStyle = "#3fa84a"
        ctx.fill()
        ctx.lineWidth = 2.0
        ctx.strokeStyle = "#1a4a20"
        ctx.stroke()
        ctx.restore()
    }

    override fun tap(x: Any?, y: Double?, game: Any?): Boolean? {
        val d: Obj? = this.def
        if (((((num(x) < num(d!!["x"])) || (num(x) > num(plus(d!!["x"], d!!["w"])))) || (num(y) < num((d!!["y"] as Double?)))) || (num(y) > (num((d!!["y"] as Double?)) + num((d!!["h"] as Double?)))))) {
            return false
        }
        this.lid = 1.0
        Sfx.play("tap", null)
        FX.float("DRAG FOOD IN HERE", (num(d!!["x"]) + (num(d!!["w"]) / 2.0)), (num((d!!["y"] as Double?)) + 10.0), "#ffffff", 18.0)
        return true
    }

    fun drawPic(ctx: Ctx, t: Double, game: Game?): Boolean? {
        val d: Obj? = this.def
        if (!(Sprites.piece(ctx, Sprites.trashName((if ((num(this.lid) > 0.0)) 1.0 else 0.0)), d))) {
            return false
        }
        Sprites.tag(ctx, d!!["label"], (num(d!!["x"]) + (num(d!!["w"]) / 2.0)), ((num((d!!["y"] as Double?)) + num((d!!["h"] as Double?))) - 21.0), "#2f9a45", true)
        return null
    }

    override fun put(name: String, v: Any?) { when (name) {
        "def" -> def = (v as Obj?)
        "lid" -> lid = (v as Double?)
        "active" -> active = (v as Boolean?)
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
        "lid" -> lid
        "active" -> active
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
        else -> none("TrashStation", name)
    }
}
