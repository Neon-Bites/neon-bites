// Made by tools/convert.js from the game code. Change the game there, not here.
@file:Suppress("ALL", "UNCHECKED_CAST")

package com.neonbites.game

import com.neonbites.engine.*
import kotlin.math.*

class Gull(plate: Plate) : Entity() {
    var side: Double = 0.0
    override var x: Any? = null
    var sx: Any? = null
    override var y: Double? = null
    var sy: Double? = null
    lateinit var plate: Plate
    var t: Double = 0.0
    override var state: String? = null
    var dir: Double = 0.0
    var vy: Double? = null
    var vx: Double? = null
    var loot: Obj? = null

    init {
        this.side = (if ((num(plate.x) < (CONFIG.W / 2.0))) 1.0 else -1.0)
        this.x = (if ((this.side > 0.0)) ((CONFIG.W + 60.0) + num(CONFIG.VIEW["x"])) else (-60.0 - num(CONFIG.VIEW["x"])))
        this.sx = this.x
        this.y = 110.0
        this.sy = this.y
        this.plate = plate
        this.t = 0.0
        this.state = "in"
        this.dir = (-this.side)
    }

    val gone: Boolean
        get() {
            return ((this.state == "out") && (((num(this.y) < (-80.0 - num((CONFIG.VIEW["y"] as Double?)))) || (num(this.x) < (-120.0 - num(CONFIG.VIEW["x"])))) || (num(this.x) > ((CONFIG.W + 120.0) + num(CONFIG.VIEW["x"])))))
        }

    fun hit(x: Any?, y: Double?): Boolean {
        return ((this.state == "in") && (hypot((num(x) - num(this.x)), (num(y) - num(this.y))) < 46.0))
    }

    fun shoo(game: Game) {
        Awards.add("gulls")
        if ((Awards.stat("gulls") >= Secrets.GULLS)) {
            Secrets.clue("BIRDBRAIN")
        }
        this.state = "out"
        this.vy = -260.0
        this.vx = (this.dir * -330.0)
        this.dir *= -1.0
        val r: Double = (CONFIG.GULL.d("reward") * (if ((game.twist == "gulls")) 3.0 else 1.0))
        game.earned += r
        Save.data["coins"] = plus(Save.data["coins"], r)
        Save.write()
        Sfx.play("gull", null)
        FX.puff(this.x, this.y, "#ffffff", 6.0, 6.0, 30.0)
        FX.coins(this.x, this.y, 80.0, 27.0, 2.0)
        FX.float("SHOO! +${CONFIG.CURRENCY}${str(r)}", this.x, (num(this.y) - 30.0), "#5dff8a", 26.0)
    }

    override fun update(dt: Double, game: Game?) {
        this.t += dt
        if ((this.state == "out")) {
            this.x = num(this.x) + (num(this.vx) * dt)
            this.y = num(this.y) + (num(this.vy) * dt)
            return
        }
        if ((!(Gull.food(this.plate) == true) && (game!!.twist != "gulls"))) {
            val p: Plate? = (game!!.plates.find { _x, _y -> truthy(Gull.food((_x as Plate))) } as Plate?)
            if (!(p != null)) {
                this.state = "out"
                this.vx = (this.dir * 260.0)
                this.vy = -200.0
                return
            }
            this.plate = p!!
        }
        val k: Double = minOf(1.0, (this.t / CONFIG.GULL.d("flight")))
        val tx: Any? = this.plate.x
        val ty: Double = (num(this.plate.y) - 34.0)
        this.x = (num(this.sx) + ((num(tx) - num(this.sx)) * minOf(1.0, (k * 1.25))))
        this.y = ((num(this.sy) + ((ty - num(this.sy)) * maxOf(0.0, ((k - 0.55) / 0.45)))) + (sin((this.t * 4.0)) * 7.0))
        if ((k >= 1.0)) {
            this.state = "out"
            this.vx = (this.dir * 300.0)
            this.vy = -230.0
            if (!(Gull.food(this.plate) == true)) {
                return
            }
            this.loot = this.plate.dish
            this.plate.dish = (null as Obj?)
            Sfx.play("gull", null)
            FX.float("STOLEN!", tx, (ty - 20.0), "#ff5a4a", 28.0)
            game!!.stolen += 1.0
        }
    }

    override fun draw(ctx: Ctx, t: Double, _p2: Game?) {
        val I: String = GUI.INK
        val flap: Double = sin((this.t * (if ((this.state == "in")) 13.0 else 22.0)))
        val S: (String, Any?) -> Unit = { f_: String, w_: Any? ->
            var f: String = f_
            var w: Double = 3.0
            ctx.lineWidth = w
            ctx.strokeStyle = I
            ctx.stroke()
            ctx.fillStyle = f
            ctx.fill()
        }
        ctx.save()
        ctx.translate(num(this.x), num(this.y))
        ctx.lineCap = "round"
        ctx.lineJoin = ctx.lineCap
        if ((this.loot != null)) {
            Sprites.Art_food(ctx, this.loot!!["id"], 0.0, 30.0, 0.6, obj("tops" to (this.loot!!["tops"] as Arr?)))
        }
        ctx.scale(this.dir, 1.0)
        ctx.rotate((if ((this.state == "in")) 0.08 else -0.25))
        val wing: (Double, Boolean?) -> Unit = { x_: Double, far_: Boolean? ->
            var x: Double = x_
            var far: Boolean? = far_
            ctx.save()
            ctx.translate(x, -6.0)
            ctx.rotate((-0.25 - (flap * 0.75)))
            ctx.beginPath()
            ctx.moveTo(-12.0, 4.0)
            ctx.quadraticCurveTo(-26.0, -26.0, -40.0, -40.0)
            ctx.quadraticCurveTo(-4.0, -40.0, 13.0, 2.0)
            ctx.closePath()
            S((if ((far == true)) "#a9b4c4" else "#cfd8e4"), null)
            ctx.beginPath()
            ctx.moveTo(-40.0, -40.0)
            ctx.lineTo(-27.0, -26.0)
            ctx.lineTo(-22.0, -38.5)
            ctx.closePath()
            ctx.fillStyle = "#3a4252"
            ctx.fill()
            ctx.restore()
        }
        wing(6.0, true)
        ctx.beginPath()
        ctx.moveTo(-22.0, 2.0)
        ctx.lineTo(-42.0, -4.0)
        ctx.lineTo(-40.0, 8.0)
        ctx.closePath()
        S("#e8eef6", null)
        ctx.beginPath()
        ctx.ellipse(0.0, 3.0, 27.0, 15.0, 0.0, 0.0, 7.0)
        S("#ffffff", null)
        ctx.beginPath()
        ctx.arc(24.0, -9.0, 13.0, 0.0, 7.0)
        S("#ffffff", null)
        ctx.beginPath()
        ctx.ellipse(13.0, -1.0, 11.0, 9.0, 0.0, 0.0, 7.0)
        ctx.fillStyle = "#ffffff"
        ctx.fill()
        ctx.beginPath()
        ctx.moveTo(34.0, -13.0)
        ctx.quadraticCurveTo(52.0, -10.0, 51.0, 1.0)
        ctx.quadraticCurveTo(42.0, -3.0, 34.0, -4.0)
        ctx.closePath()
        S("#ffa51e", null)
        ctx.fillStyle = I
        ctx.beginPath()
        ctx.arc(27.0, -11.0, 3.2, 0.0, 7.0)
        ctx.fill()
        ctx.fillStyle = "#ffffff"
        ctx.beginPath()
        ctx.arc(28.0, -12.0, 1.1, 0.0, 7.0)
        ctx.fill()
        ctx.beginPath()
        ctx.moveTo(20.0, -18.0)
        ctx.lineTo(31.0, -14.5)
        ctx.lineWidth = 3.0
        ctx.strokeStyle = I
        ctx.stroke()
        ctx.beginPath()
        ctx.ellipse(-2.0, 9.0, 18.0, 5.0, 0.0, 0.0, 7.0)
        ctx.fillStyle = "rgba(150,170,200,.35)"
        ctx.fill()
        wing(-3.0, null)
        ctx.restore()
        if ((this.state == "in")) {
            val q: Double = (1.0 + (0.08 * sin((t * 10.0))))
            ctx.save()
            ctx.translate(num(this.x), (num(this.y) - 50.0))
            ctx.scale(q, q)
            Art.rr(ctx, -34.0, -12.0, 68.0, 24.0, 12.0)
            ctx.fillStyle = GUI.gloss(ctx, "#f0302a", -12.0, 24.0)
            ctx.fill()
            ctx.lineWidth = 3.0
            ctx.strokeStyle = I
            ctx.stroke()
            Sprites.Art_text(ctx, "TAP ME!", 0.0, 0.5, 15.0, "#ffffff", "center", 3.0, 900.0)
            ctx.restore()
        }
    }

    companion object {
    fun food(p: Plate): Boolean? {
        return (if (((p.dish != null) && ((p.dish!!["patty"] as Boolean?) != false))) !((p.dish!!["grab"] as Boolean?) == true) else (if ((p.dish != null)) ((p.dish!!["patty"] as Boolean?) != false) else null))
    }
    }

    override fun put(name: String, v: Any?) { when (name) {
        "side" -> side = num(v)
        "x" -> x = v
        "sx" -> sx = v
        "y" -> y = (v as Double?)
        "sy" -> sy = (v as Double?)
        "plate" -> plate = (v as Plate)
        "t" -> t = num(v)
        "state" -> state = (v as String?)
        "dir" -> dir = num(v)
        "vy" -> vy = (v as Double?)
        "vx" -> vx = (v as Double?)
        "loot" -> loot = (v as Obj?)
        else -> super.put(name, v) } }

    override fun prop(name: String): Any? = when (name) {
        "side" -> side
        "x" -> x
        "sx" -> sx
        "y" -> y
        "sy" -> sy
        "plate" -> plate
        "t" -> t
        "state" -> state
        "dir" -> dir
        "vy" -> vy
        "vx" -> vx
        "loot" -> loot
        "gone" -> gone
        else -> none("Gull", name)
    }
}
