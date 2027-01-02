// Made by tools/convert.js from the game code. Change the game there, not here.
@file:Suppress("ALL", "UNCHECKED_CAST")

package com.neonbites.game

import com.neonbites.engine.*
import kotlin.math.*

class CookSlot(station: CookStation, x: Double, y: Double, flavor: String?) : Entity() {
    lateinit var st: CookStation
    override var def: Obj? = null
    var flavor: String? = null
    override var x: Any? = null
    override var y: Double? = null
    var r: Double = 0.0
    override var lid: Double? = null
    override var state: String? = null
    var t: Double = 0.0
    var byChef: Boolean = false
    override var grab: Boolean? = null
    var held: Double = 0.0
    var flipped: Boolean = false
    var flipT: Any? = null
    var shakeShown: Boolean = false
    var crispy: Boolean = false
    var shakeT: Double = 0.0
    var stirShown: Boolean = false
    var stirred: Boolean = false
    var stirT: Double = 0.0
    var flipAnim: Double? = null
    override var dish: Obj? = null

    init {
        this.st = station
        this.def = station.def
        this.flavor = flavor
        this.x = x
        this.y = y
        this.r = (station.def!!["r"] as Double?).let { _t418 -> if (truthy(_t418)) num(_t418) else 50.0 }
        this.lid = 0.0
        this.clear()
    }

    val cookTime: Double
        get() {
            return (if (Secrets.on("cook")) 0.25 else (((if (Secrets.on("chef")) 0.3 else 1.0) * num(this.def!!["cookTime"])) * num(((CONFIG.UPGRADES.o("speed")["mult"] as Arr?)!![Save.upg("speed")] as Double?))))
        }

    val progress: Double
        get() {
            return (this.t / this.cookTime)
        }

    val burnTime: Double
        get() {
            return ((num(this.def!!["burnTime"]) * CONFIG.diff().d("burn")) * num(((CONFIG.UPGRADES.o("nonstick")["mult"] as Arr?)!![Save.upg("nonstick")] as Double?)))
        }

    val warn: Boolean
        get() {
            return (((this.state == "done") && !same(this.def!!["burnTime"], Double.POSITIVE_INFINITY)) && (this.held > (this.burnTime * 0.55)))
        }

    fun clear() {
        this.state = "empty"
        this.t = 0.0
        this.byChef = false
        this.grab = false
        this.held = 0.0
        this.flipped = false
        this.flipT = 0.0
        this.shakeShown = false
        this.crispy = false
        this.shakeT = 0.0
        this.stirShown = false
        this.stirred = false
        this.stirT = 0.0
    }

    fun start(chef_: Boolean?) {
        val chef: Boolean = chef_ ?: false
        this.clear()
        this.byChef = chef
        this.state = "cooking"
        Sfx.play((if (((this.def!!.s("id") == "drinks") || ((this.def!!["wet"] as Boolean?) == true))) "pour" else (if (((this.def!!["smoke"] as Boolean?) == true)) "place" else (if (same(this.def!!["produces"], "icecream")) "squish" else "sizzle"))), null)
    }

    override fun update(dt: Double, game: Game?) {
        val d: Obj? = this.def
        this.shakeT = maxOf(0.0, (this.shakeT - dt))
        if ((num(this.flipAnim) > 0.0)) {
            this.flipAnim = num(this.flipAnim) - dt
        }
        if (((d!!["smoke"] as Boolean?) == true)) {
            val shut: Boolean = ((this.state == "cooking") && !(num(this.flipAnim) > 0.0))
            if ((!shut && (num(this.lid) >= 1.0))) {
                FX.puff(this.x, (num((d!!["y"] as Double?)) + 42.0), "#cfc8c4", 6.0, 13.0, 46.0)
            }
            this.lid = maxOf(0.0, minOf(1.0, (num(this.lid) + ((if (shut) 5.0 else -5.0) * dt))))
        }
        if ((this.state == "cooking")) {
            if (((same(d!!["twist"], "flip") && !this.flipped) && (this.progress >= 0.5))) {
                this.state = "flip"
                this.flipT = d!!["flipWindow"]
                return
            }
            if (same(d!!["twist"], "shake")) {
                this.shakeShown = ((!this.crispy && (this.progress > 0.35)) && (this.progress < 0.75))
            }
            if ((same(d!!["twist"], "stir") && !this.stirred)) {
                if ((!this.stirShown && (this.progress >= num((d!!["stirAt"] as Double?))))) {
                    this.stirShown = true
                    this.stirT = (num(d!!["stirWindow"]) * CONFIG.diff().d("burn"))
                }
                if ((this.stirShown && (truthy(Save.upg("autostir")) || Secrets.on("self")))) {
                    this.tap(game, null, null)
                }
                if (this.stirShown) {
                    if (!Secrets.on("burn")) {
                        this.stirT -= dt
                    }
                    if ((this.stirT <= 0.0)) {
                        this.stirShown = false
                        this.t = maxOf(0.0, (this.t - (this.cookTime * 0.35)))
                        FX.puff(this.x, (num(this.y) - 10.0), "#ffffffaa", 8.0, 10.0, 70.0)
                        FX.float((d!!["overLabel"] as String?).let { _t420 -> if (truthy(_t420)) _t420!! else "BOILED OVER!" }, this.x, (num(this.y) - 60.0), CONFIG.COLORS.s("red"), 20.0)
                        Sfx.play("nope", null)
                        game!!.onBoilOver()
                    }
                }
            }
            this.t += dt
            if (((((random() < (dt * 3.0)) && (d!!.s("id") != "drinks")) && !((d!!["smoke"] as Boolean?) == true)) && !same(d!!["produces"], "icecream"))) {
                FX.puff(this.x, (num(this.y) - 20.0), "#ffffff55", 1.0, 6.0, 30.0)
            }
            if ((this.t >= this.cookTime)) {
                this.state = "done"
                this.held = 0.0
                this.stirShown = false
                Sfx.play("ding", null)
            }
        } else if ((this.state == "flip")) {
            if ((truthy(Save.upg("autoflip")) || Secrets.on("self"))) {
                this.tap(game, null, null)
                return
            }
            if ((!Secrets.on("burn") || (num(this.flipT) > (num(this.def!!["flipWindow"]) - 0.5)))) {
                this.flipT = num(this.flipT) - (dt * (1.0 / CONFIG.diff().d("burn")))
            }
            if ((num(this.flipT) <= 0.0)) {
                this.burn(game)
            }
        } else if ((this.state == "done")) {
            if ((this.grab == true)) {
                return
            }
            if (!Secrets.on("burn")) {
                this.held += dt
            }
            if (((truthy(Save.upg("autopeel")) && (d!!.s("id") != "drinks")) && game!!.deliverToPlate(d!!["produces"], obj("flavor" to this.flavor)))) {
                this.clear()
                return
            }
            if (((this.warn && !same(d!!["produces"], "icecream")) && (random() < (dt * 8.0)))) {
                FX.puff(this.x, (num(this.y) - 20.0), "#cfcfcf", 1.0, 9.0, 50.0)
            }
            if ((this.held >= this.burnTime)) {
                this.burn(game)
            }
        } else if ((this.state == "burnt")) {
            if (((CONFIG.ruinKind() == "burn") && (random() < (dt * 6.0)))) {
                FX.puff(this.x, (num(this.y) - 20.0), "#2b2b2b", 1.0, 12.0, 45.0)
            }
        }
    }

    fun burn(game: Game?) {
        this.state = "burnt"
        if ((CONFIG.ruinKind() == "burn")) {
            Sfx.play("burn", null)
        } else {
            Sfx.play("squish", 0.6)
        }
        FX.burnHit()
        game!!.onBurn()
    }

    override fun tap(game: Any?, _p1: Double?, _p2: Any?): Boolean? {
        when (this.state) {
            "empty" -> {
                this.start(null)
            }
            "flip" -> {
                this.flipAnim = (if (((this.def!!["smoke"] as Boolean?) == true)) 0.6 else 0.35)
                this.flipped = true
                this.state = "cooking"
                Sfx.play("flip", null)
                FX.float((this.def!!["flipLabel"] as String?).let { _t422 -> if (truthy(_t422)) _t422!! else "FLIP!" }, this.x, (num(this.y) - 50.0), CONFIG.COLORS.s("cyan"), 26.0)
            }
            "cooking" -> {
                if (this.stirShown) {
                    this.stirred = true
                    this.stirShown = false
                    Sfx.play("flip", null)
                    FX.float((this.def!!["stirred"] as String?).let { _t424 -> if (truthy(_t424)) _t424!! else "STIRRED!" }, this.x, (num(this.y) - 50.0), CONFIG.COLORS.s("pink"), 22.0)
                } else {
                    if (this.shakeShown) {
                        this.crispy = true
                        this.shakeShown = false
                        this.shakeT = 0.4
                        Sfx.play("flip", null)
                        FX.float("CRISPY!", this.x, (num(this.y) - 50.0), CONFIG.COLORS.s("yellow"), 24.0)
                    }
                }
            }
            "burnt" -> {
                (game as Game).trashFly(this.x, this.y)
                this.clear()
            }
        }
        return null
    }

    override fun empty(): Any? {
        this.clear()
        if ((same(this.def!!["twist"], "autorefill") && (Save.upg("refill") > 0.0))) {
            this.start(null)
        }
        return null
    }

    override fun draw(ctx: Ctx, t: Double, _p2: Game?) {
        val C: Obj = CONFIG.COLORS
        val d: Obj? = this.def
        val shakeX: Double = (if ((this.shakeT > 0.0)) (sin((t * 80.0)) * 5.0) else 0.0)
        val hot: Boolean = (this.state != "empty")
        val base: Any? = (d!!["base"]).let { _t426 -> if (truthy(_t426)) _t426 else d!!.s("id") }
        if ((d!!.s("id") != "drinks")) {
            ctx.save()
            ctx.fillStyle = "rgba(0,0,0,.3)"
            ctx.beginPath()
            ctx.ellipse((num(this.x) + 4.0), ((num(this.y) + this.r) + 2.0), (this.r + 6.0), 9.0, 0.0, 0.0, 7.0)
            ctx.fill()
            ctx.restore()
        }
        if (same(base, "oven")) {
            Art.rr(ctx, (num(this.x) - 54.0), (num(this.y) - 56.0), 108.0, 108.0, 16.0)
            ctx.fillStyle = SkinArt.lin(ctx, 0.0, (num(this.y) - 56.0), 0.0, (num(this.y) + 52.0), arr(arr(0.0, "#c8603a"), arr(1.0, "#8a3a1e")))
            ctx.fill()
            ctx.lineWidth = 2.5
            ctx.strokeStyle = "#4a1a0a"
            ctx.stroke()
            ctx.strokeStyle = "rgba(60,20,8,.45)"
            ctx.lineWidth = 1.5
            run {
                var yy: Double = (num(this.y) - 44.0)
                while ((yy < (num(this.y) + 50.0))) {
                    run body@{
                        ctx.beginPath()
                        ctx.moveTo((num(this.x) - 52.0), yy)
                        ctx.lineTo((num(this.x) + 52.0), yy)
                        ctx.stroke()
                    }
                    yy += 14.0
                }
            }
            ctx.beginPath()
            ctx.moveTo((num(this.x) - 44.0), (num(this.y) + 44.0))
            ctx.lineTo((num(this.x) - 44.0), (num(this.y) - 8.0))
            ctx.arc(num(this.x), (num(this.y) - 8.0), 44.0, PI, 0.0)
            ctx.lineTo((num(this.x) + 44.0), (num(this.y) + 44.0))
            ctx.closePath()
            val glow: Double = (if (hot) (0.75 + (0.25 * sin((t * 8.0)))) else 0.3)
            ctx.fillStyle = SkinArt.rad(ctx, num(this.x), (num(this.y) + 30.0), 70.0, arr(arr(0.0, "rgba(255,200,80,${str(glow)})"), arr(0.5, "rgba(220,80,20,${str(glow)})"), arr(1.0, "#2a0e06")))
            ctx.fill()
            ctx.lineWidth = 3.0
            ctx.strokeStyle = "#3a1206"
            ctx.stroke()
            if (hot) {
                for (_i in 0 until 3) {
                    val i = _i.toDouble()
                    Art.circle(ctx, ((num(this.x) - 20.0) + (i * 20.0)), ((num(this.y) + 38.0) - (((t * 40.0) + (i * 9.0)) % 14.0)), 5.0, "rgba(255,170,40,.8)", null)
                }
            }
        } else if (same(base, "grill")) {
            Art.rr(ctx, (num(this.x) - 56.0), (num(this.y) - 52.0), 112.0, 104.0, 14.0)
            ctx.fillStyle = SkinArt.lin(ctx, 0.0, (num(this.y) - 52.0), 0.0, (num(this.y) + 52.0), arr(arr(0.0, "#4a4f58"), arr(1.0, "#22252b")))
            ctx.fill()
            ctx.lineWidth = 2.5
            ctx.strokeStyle = "#15171b"
            ctx.stroke()
            ctx.lineWidth = 4.0
            run {
                var i: Double = -3.0
                while ((i <= 3.0)) {
                    run body@{
                        ctx.strokeStyle = (if (hot) "rgba(255,${str((120.0 + (40.0 * sin(((t * 6.0) + i)))))},40,.55)" else "rgba(255,255,255,.12)")
                        ctx.beginPath()
                        ctx.moveTo((num(this.x) - 48.0), (num(this.y) + (i * 13.0)))
                        ctx.lineTo((num(this.x) + 48.0), (num(this.y) + (i * 13.0)))
                        ctx.stroke()
                    }
                    i += 1.0
                }
            }
        } else if (same(base, "fryer")) {
            Art.rr(ctx, (num(this.x) - 54.0), (num(this.y) - 46.0), 108.0, 92.0, 12.0)
            ctx.fillStyle = SkinArt.lin(ctx, 0.0, (num(this.y) - 46.0), 0.0, (num(this.y) + 46.0), arr(arr(0.0, "#dfe5ec"), arr(1.0, "#7d8898")))
            ctx.fill()
            ctx.lineWidth = 2.5
            ctx.strokeStyle = "#4a5464"
            ctx.stroke()
            Art.rr(ctx, (num(this.x) - 46.0), (num(this.y) - 36.0), 92.0, 72.0, 8.0)
            ctx.fillStyle = SkinArt.lin(ctx, 0.0, (num(this.y) - 36.0), 0.0, (num(this.y) + 36.0), arr(arr(0.0, (if (hot) "#ffcf4a" else "#e8c46a")), arr(1.0, (if (hot) "#d98a00" else "#a8862a"))))
            ctx.fill()
            if (hot) {
                for (_i in 0 until 5) {
                    val i = _i.toDouble()
                    Art.circle(ctx, ((num(this.x) - 34.0) + (((i * 23.0) + (t * 40.0)) % 68.0)), ((num(this.y) + 26.0) - (((t * 30.0) + (i * 13.0)) % 50.0)), 3.0, "rgba(255,255,255,.6)", null)
                }
            }
            ctx.strokeStyle = "#3a3f48"
            ctx.lineWidth = 4.0
            ctx.beginPath()
            ctx.moveTo(num(this.x), (num(this.y) - 36.0))
            ctx.lineTo(num(this.x), (num(this.y) - 54.0))
            ctx.stroke()
        } else if ((same(base, "pot") || same(base, "ramen"))) {
            ctx.beginPath()
            ctx.arc(num(this.x), num(this.y), (this.r + 4.0), 0.0, (PI * 2.0))
            ctx.fillStyle = SkinArt.rad(ctx, num(this.x), num(this.y), (this.r + 6.0), arr(arr(0.0, "#9aa6b4"), arr(0.8, "#e8eef4"), arr(1.0, "#6a7684")))
            ctx.fill()
            ctx.lineWidth = 2.5
            ctx.strokeStyle = "#4a5464"
            ctx.stroke()
            val liquid: String = (if ((this.state == "empty")) "#7fb0d0" else (if ((this.state == "burnt")) "#c8b88a" else Art.lerpColor("#8fd0ff", "#f0a040", minOf(1.0, this.progress))))
            Art.circle(ctx, this.x, this.y, (this.r - 5.0), liquid, null)
            for (_sx in arr(-1.0, 1.0)) {
                val sx = num(_sx)
                Art.rr(ctx, ((num(this.x) + (sx * (this.r + 2.0))) - 8.0), (num(this.y) - 5.0), 16.0, 10.0, 5.0)
                ctx.fillStyle = "#5a6474"
                ctx.fill()
            }
        } else {
            Art.rr(ctx, (num(this.x) - 24.0), (num(this.y) - 70.0), 48.0, 28.0, 10.0)
            ctx.fillStyle = SkinArt.lin(ctx, (num(this.x) - 24.0), 0.0, (num(this.x) + 24.0), 0.0, arr(arr(0.0, "#b0101a"), arr(0.35, "#ff4a4a"), arr(1.0, "#8a0a12")))
            ctx.fill()
            ctx.lineWidth = 2.0
            ctx.strokeStyle = "#5a0a0a"
            ctx.stroke()
            if ((CONFIG.customOrders() && truthy(this.flavor))) {
                val f: Obj? = (CONFIG.FLAVORS[this.flavor!!] as Obj?)
                Art.circle(ctx, this.x, (num(this.y) - 56.0), 9.0, f!!.s("color"), "#ffffff", 2.0)
            } else {
                Art.circle(ctx, (num(this.x) - 10.0), (num(this.y) - 64.0), 4.0, "rgba(255,255,255,.7)", null)
            }
            ctx.fillStyle = "#3a3f48"
            ctx.fillRect((num(this.x) - 5.0), (num(this.y) - 44.0), 10.0, 10.0)
            Art.rr(ctx, (num(this.x) - 30.0), (num(this.y) + 34.0), 60.0, 9.0, 4.0)
            ctx.fillStyle = SkinArt.lin(ctx, 0.0, (num(this.y) + 34.0), 0.0, (num(this.y) + 43.0), arr(arr(0.0, "#e8eef4"), arr(1.0, "#7d8898")))
            ctx.fill()
        }
        val fx: Double = (num(this.x) + shakeX)
        if ((this.state == "empty")) {
            Sprites.Art_text(ctx, (if ((d!!.s("id") == "drinks")) "POUR" else (d!!["startLabel"] as String?).let { _t430 -> if (truthy(_t430)) _t430!! else "TAP" }), this.x, this.y, 18.0, (if (same(base, "grill")) "#ffffff88" else "#00000066"))
            return
        }
        if ((this.grab == true)) {
            return
        }
        val burnt: Boolean = (this.state == "burnt")
        if (same(d!!["produces"], "patty")) {
            Sprites.Art_food(ctx, "patty", fx, this.y, 1.0, obj("cook" to minOf(1.0, this.progress), "burnt" to burnt))
        }
        if (same(d!!["produces"], "fries")) {
            Sprites.Art_food(ctx, "fries", fx, (num(this.y) + 10.0), 0.9, obj("cook" to minOf(1.0, this.progress), "burnt" to burnt, "basket" to true))
        }
        if (same(d!!["produces"], "soda")) {
            Sprites.Art_food(ctx, "soda", fx, this.y, 0.62, obj("fill" to (if ((this.state == "cooking")) this.progress else 1.0), "flavor" to this.flavor))
        }
        if (!(arr("patty", "fries", "soda", "ramen").has(d!!["produces"]))) {
            val c: Double = (if ((this.state == "cooking")) minOf(1.0, this.progress) else 1.0)
            if (((this.state != "cooking") || (c > 0.15))) {
                ctx.save()
                ctx.globalAlpha = (0.45 + (0.55 * c))
                Sprites.Art_food(ctx, d!!["produces"], fx, (num(this.y) + (if (same(base, "fryer")) 6.0 else 0.0)), (if (same(base, "pot")) 0.75 else 0.85), obj("cook" to c, "burnt" to burnt, "basket" to same(base, "fryer")))
                ctx.restore()
            }
            if (((same(base, "pot") && (this.state == "cooking")) && (random() < (18.0 * FX.live)))) {
                FX.puff(this.x, (num(this.y) - 10.0), "#ffffff40", 1.0, 5.0, 40.0)
            }
        }
        if (same(d!!["produces"], "ramen")) {
            if ((this.state == "done")) {
                Sprites.Art_food(ctx, "ramen", fx, this.y, 0.75)
            } else if (((this.progress > 0.25) || burnt)) {
                SkinArt.Art_noodles(ctx, fx, this.y, (this.r - 12.0), burnt)
            }
            if (((this.state == "cooking") && (random() < (18.0 * FX.live)))) {
                FX.puff(this.x, (num(this.y) - 10.0), "#ffffff40", 1.0, 5.0, 40.0)
            }
        }
        if ((this.state == "cooking")) {
            Art.ring(ctx, this.x, this.y, (this.r + 6.0), this.progress, C.s("green"))
        }
        if ((this.state == "flip")) {
            Art.ring(ctx, this.x, this.y, (this.r + 6.0), (num(this.flipT) / num(d!!["flipWindow"])), C.s("cyan"))
            val pulse: Double = (1.0 + (sin((t * 14.0)) * 0.08))
            ctx.save()
            ctx.translate(num(this.x), (num(this.y) - 66.0))
            ctx.scale(pulse, pulse)
            Art.panel(ctx, -42.0, -18.0, 84.0, 36.0, 18.0, C.s("cyan"), C.s("white"), 16.0)
            Sprites.Art_text(ctx, (d!!["flipLabel"] as String?).let { _t432 -> if (truthy(_t432)) _t432!! else "FLIP!" }, 0.0, 1.0, 22.0, C.s("ink"))
            ctx.restore()
        }
        if (this.stirShown) {
            val pulse: Double = (1.0 + (sin((t * 14.0)) * 0.08))
            ctx.save()
            ctx.translate(num(this.x), (num(this.y) - 58.0))
            ctx.scale(pulse, pulse)
            Art.panel(ctx, -40.0, -17.0, 80.0, 34.0, 17.0, C.s("pink"), C.s("white"), 16.0)
            Sprites.Art_text(ctx, (d!!["stirLabel"] as String?).let { _t434 -> if (truthy(_t434)) _t434!! else "STIR!" }, 0.0, 1.0, 20.0, C.s("ink"))
            ctx.restore()
            Art.ring(ctx, this.x, this.y, (this.r + 10.0), (this.stirT / (num(d!!["stirWindow"]) * CONFIG.diff().d("burn"))), C.s("pink"))
        }
        if (this.shakeShown) {
            ctx.save()
            ctx.translate(num(this.x), (num(this.y) - 66.0))
            ctx.rotate((sin((t * 20.0)) * 0.1))
            Art.panel(ctx, -48.0, -18.0, 96.0, 36.0, 18.0, C.s("yellow"), C.s("white"), 16.0)
            Sprites.Art_text(ctx, "SHAKE!", 0.0, 1.0, 20.0, C.s("ink"))
            ctx.restore()
        }
        if ((this.state == "done")) {
            val left: Double = (if (same(d!!["burnTime"], Double.POSITIVE_INFINITY)) 1.0 else (1.0 - (this.held / this.burnTime)))
            if (!same(d!!["burnTime"], Double.POSITIVE_INFINITY)) {
                Art.ring(ctx, this.x, this.y, (this.r + 6.0), left, (if (this.warn) C.s("red") else C.s("yellow")))
            }
            Sprites.Art_text(ctx, "✓", (num(this.x) + (this.r * 0.75)), (num(this.y) - (this.r * 0.8)), 26.0, C.s("green"), "center", 12.0)
        }
        if (burnt) {
            Sprites.Art_text(ctx, (d!!["burntLabel"] as String?).let { _t436 -> if (truthy(_t436)) _t436!! else "BURNT" }, this.x, ((num(this.y) + this.r) - 8.0), 17.0, C.s("red"), "center", 10.0)
        }
    }

    fun hit(x: Any?, y: Double?): Boolean {
        return (hypot((num(x) - num(this.x)), (num(y) - num(this.y))) < (this.r + 14.0))
    }

    fun drawArt(ctx: Ctx, t: Double) {
        val C: Obj = CONFIG.COLORS
        val d: Obj? = this.def
        val shop: String? = (Save.data["shop"] as String?)
        val base: Any? = (d!!["base"]).let { _t438 -> if (truthy(_t438)) _t438 else d!!.s("id") }
        val drinks: Boolean = (d!!.s("id") == "drinks")
        val sx: Double = (if ((this.shakeT > 0.0)) (sin((t * 80.0)) * 5.0) else 0.0)
        val x: Double = (num(this.x) + sx)
        val y: Double? = this.y
        val burnt: Boolean = (this.state == "burnt")
        val cooking: Boolean = ((this.state == "cooking") || (this.state == "flip"))
        val hot: Boolean = (arr("grill", "oven", "pot").has(base) || !(!(truthy(d!!["stirWindow"]))))
        val word: (String, Double, Double, String) -> Unit = { s_: String, yy_: Double, size_: Double, col_: String ->
            var s: String = s_
            var yy: Double = yy_
            var size: Double = size_
            var col: String = col_
            Sprites.Art_text(ctx, s, this.x, yy, size, col, "center", 6.0, 900.0)
        }
        if ((this.state == "empty")) {
            this.lid = 0.0
            ctx.globalAlpha = (0.6 + (0.25 * sin(((t * 3.0) + num(this.x)))))
            word((if (drinks) "POUR" else (d!!["startLabel"] as String?).let { _t442 -> if (truthy(_t442)) _t442!! else "TAP" }), (num(y) + (if (drinks) -4.0 else 4.0)), (if (drinks) 14.0 else 19.0), "#ffffff")
            ctx.globalAlpha = 1.0
            return
        }
        if ((this.grab == true)) {
            return
        }
        if (drinks) {
            Sprites.Art_food(ctx, "soda", x, (num(y) - 18.0), 0.72, obj("fill" to (if ((this.state == "cooking")) this.progress else 1.0), "flavor" to this.flavor))
        } else {
            val c: Double = (if (((this.state == "done") || burnt)) 1.0 else minOf(1.0, this.progress))
            val gy: Double = ((num(y) + 4.0) - ((Sprites.LIFT[str(shop)] as Double?) ?: 15.0))
            if (((hot && cooking) && !same(base, "pot"))) {
                val g: Double = (0.32 + (0.12 * sin(((t * 9.0) + num(this.x)))))
                val r: Grad = SkinArt.rad(ctx, 0.0, 0.0, 1.0, arr(arr(0.0, "rgba(255,190,60,${str(g)})"), arr(0.6, "rgba(255,110,20,${str((g * 0.7))})"), arr(1.0, "rgba(255,80,0,0)")))
                ctx.save()
                ctx.globalCompositeOperation = "lighter"
                ctx.translate(num(this.x), gy)
                ctx.scale(58.0, 40.0)
                ctx.fillStyle = r
                ctx.beginPath()
                ctx.arc(0.0, 0.0, 1.0, 0.0, 7.0)
                ctx.fill()
                ctx.restore()
            }
            val bubble: Double = (if (cooking) (sin(((t * 10.0) + num(this.x))) * 0.8) else 0.0)
            val hop: Double = (if (((num(this.flipAnim) > 0.0) && !((d!!["smoke"] as Boolean?) == true))) (sin(((1.0 - (num(this.flipAnim) / 0.35)) * PI)) * 22.0) else 0.0)
            Sprites.cell(ctx, shop, 8.0, x, ((gy + bubble) - hop), 1.0, burnt)
            if ((c > 0.0)) {
                ctx.save()
                ctx.globalAlpha *= c
                Sprites.cell(ctx, shop, 9.0, x, ((gy + bubble) - hop), 1.0, burnt)
                ctx.restore()
            }
            if (((d!!["smoke"] as Boolean?) == true)) {
                if ((num(this.flipAnim) > 0.0)) {
                    Sprites.brush(ctx, this.x, gy, (1.0 - (num(this.flipAnim) / 0.6)))
                }
                Sprites.smoker(ctx, this, t, c)
            }
            if ((((shop != "icecream") && !(((d!!["smoke"] as Boolean?) == true) && cooking)) && (random() < ((if (cooking) 8.0 else (if (burnt) 12.0 else 2.4)) * FX.live)))) {
                FX.puff(this.x, (gy - 14.0), (if ((burnt && (CONFIG.ruinKind() == "burn"))) "#4a4038" else "#ffffff"), 1.0, (if (burnt) 9.0 else 6.0), 34.0)
            }
        }
        val ring: (Double, String, Double?) -> Unit = { p_: Double, col_: String, r_: Double? ->
            var p: Double = p_
            var col: String = col_
            var r: Double = r_ ?: this.r
            CONFIG.keep(ctx, this.x, y, { Art.ring(ctx, this.x, (num(y) - (if (drinks) 8.0 else 6.0)), r, p, col) })
        }
        val prompt: (String, String) -> Unit = { s_: String, col_: String ->
            var s: String = s_
            var col: String = col_
            CONFIG.keep(ctx, this.x, y, { 
                val k: Double = (1.0 + (sin((t * 14.0)) * 0.08))
                ctx.save()
                ctx.translate(num(this.x), (num(y) - 58.0))
                ctx.scale(k, k)
                GUI.Art_button(ctx, -46.0, -18.0, 92.0, 36.0, s, 21.0, col, null)
                ctx.restore()
            })
        }
        if ((this.state == "cooking")) {
            ring(this.progress, C.s("green"), null)
        }
        if ((this.state == "flip")) {
            ring((num(this.flipT) / num(d!!["flipWindow"])), C.s("cyan"), null)
            prompt((d!!["flipLabel"] as String?).let { _t444 -> if (truthy(_t444)) _t444!! else "FLIP!" }, "#22b8ff")
        }
        if (this.stirShown) {
            ring((this.stirT / (num(d!!["stirWindow"]) * CONFIG.diff().d("burn"))), C.s("pink"), (this.r + 6.0))
            prompt((d!!["stirLabel"] as String?).let { _t446 -> if (truthy(_t446)) _t446!! else "STIR!" }, "#ff4f9a")
        }
        if ((this.state == "done")) {
            if (!same(d!!["burnTime"], Double.POSITIVE_INFINITY)) {
                ring((1.0 - (this.held / this.burnTime)), (if (this.warn) C.s("red") else C.s("yellow")), null)
            }
            val bx: Double = (num(this.x) + (this.r * 0.75))
            val by: Double = (num(y) - (this.r * 0.8))
            Art.circle(ctx, bx, by, 12.0, "#3ac53a", "#ffffff", 2.5)
            Sprites.Art_text(ctx, "✓", bx, (by + 1.0), 16.0, "#ffffff")
        }
        if (burnt) {
            word((d!!["burntLabel"] as String?).let { _t448 -> if (truthy(_t448)) _t448!! else "BURNT" }, ((num(y) + this.r) - 20.0), 18.0, "#ff5a4a")
        }
    }

    override fun put(name: String, v: Any?) { when (name) {
        "st" -> st = (v as CookStation)
        "def" -> def = (v as Obj?)
        "flavor" -> flavor = (v as String?)
        "x" -> x = v
        "y" -> y = (v as Double?)
        "r" -> r = num(v)
        "lid" -> lid = (v as Double?)
        "state" -> state = (v as String?)
        "t" -> t = num(v)
        "byChef" -> byChef = (v == true)
        "grab" -> grab = (v as Boolean?)
        "held" -> held = num(v)
        "flipped" -> flipped = (v == true)
        "flipT" -> flipT = v
        "shakeShown" -> shakeShown = (v == true)
        "crispy" -> crispy = (v == true)
        "shakeT" -> shakeT = num(v)
        "stirShown" -> stirShown = (v == true)
        "stirred" -> stirred = (v == true)
        "stirT" -> stirT = num(v)
        "flipAnim" -> flipAnim = (v as Double?)
        "dish" -> dish = (v as Obj?)
        else -> super.put(name, v) } }

    override fun prop(name: String): Any? = when (name) {
        "st" -> st
        "def" -> def
        "flavor" -> flavor
        "x" -> x
        "y" -> y
        "r" -> r
        "lid" -> lid
        "state" -> state
        "t" -> t
        "byChef" -> byChef
        "grab" -> grab
        "held" -> held
        "flipped" -> flipped
        "flipT" -> flipT
        "shakeShown" -> shakeShown
        "crispy" -> crispy
        "shakeT" -> shakeT
        "stirShown" -> stirShown
        "stirred" -> stirred
        "stirT" -> stirT
        "flipAnim" -> flipAnim
        "dish" -> dish
        "cookTime" -> cookTime
        "progress" -> progress
        "burnTime" -> burnTime
        "warn" -> warn
        else -> none("CookSlot", name)
    }
}
