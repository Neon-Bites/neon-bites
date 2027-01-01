// Made by tools/convert.js from the game code. Change the game there, not here.
@file:Suppress("ALL", "UNCHECKED_CAST")

package com.neonbites.game

import com.neonbites.engine.*
import kotlin.math.*

object SkinArt {
    lateinit var OUT: String
    lateinit var food: Obj
    lateinit var THEMES: Obj
    lateinit var OUT2: String
    lateinit var DEFAULT: Obj
    lateinit var F: Obj
    lateinit var ICON: Obj

    fun setup() {
        OUT = "#5a2e12"
        food = obj("patty" to { ctx_: Ctx, o_: Obj ->
            var ctx: Ctx = ctx_
            var o: Obj = o_
            var c: Double = ((o["cook"] as Double?) ?: 1.0)
            val mid: String = (if (((o["burnt"] as Boolean?) == true)) "#2a1a14" else Art.lerpColor("#f48a92", "#8a4521", c))
            val dark: String = (if (((o["burnt"] as Boolean?) == true)) "#0d0806" else Art.lerpColor("#c85e68", "#4a200c", c))
            SkinArt.ell(ctx, 0.0, 4.0, 40.0, 25.0, dark, null)
            SkinArt.ell(ctx, 0.0, 0.0, 40.0, 24.0, SkinArt.rad(ctx, 0.0, 0.0, 44.0, arr(arr(0.0, mid), arr(1.0, dark)), -10.0, -10.0), SkinArt.OUT)
            if (((c > 0.5) && !((o["burnt"] as Boolean?) == true))) {
                ctx.strokeStyle = "rgba(40,15,5,.75)"
                ctx.lineWidth = 4.0
                ctx.lineCap = "round"
                for (_dx in arr(-16.0, 0.0, 16.0)) {
                    val dx = num(_dx)
                    ctx.beginPath()
                    ctx.moveTo((dx - 7.0), -12.0)
                    ctx.lineTo((dx + 7.0), 12.0)
                    ctx.stroke()
                }
            }
            SkinArt.shine(ctx, -14.0, -10.0, 12.0, 5.0, (if (((o["burnt"] as Boolean?) == true)) 0.1 else 0.35))
        }, "bun" to { ctx_: Ctx, _u1: Obj ->
            var ctx: Ctx = ctx_
            SkinArt.ell(ctx, 0.0, 12.0, 42.0, 14.0, SkinArt.lin(ctx, 0.0, 0.0, 0.0, 26.0, arr(arr(0.0, "#ffd08a"), arr(1.0, "#d98a3a"))), SkinArt.OUT)
            SkinArt.shine(ctx, -14.0, 7.0, 14.0, 4.0, 0.4)
        }, "burger" to f@{ ctx_: Ctx, o_: Obj ->
            var ctx: Ctx = ctx_
            var o: Obj = o_
            val full: Boolean = ((o["patty"] as Boolean?) != false)
            val tops: Arr = ((o["tops"] as Arr?) ?: arr("cheese", "lettuce", "tomato"))
            SkinArt.ell(ctx, 0.0, 24.0, 43.0, 13.0, SkinArt.lin(ctx, 0.0, 12.0, 0.0, 38.0, arr(arr(0.0, "#ffcf8a"), arr(1.0, "#c9792e"))), SkinArt.OUT)
            if (full) {
                SkinArt.ell(ctx, 0.0, 13.0, 45.0, 12.0, SkinArt.rad(ctx, 0.0, 13.0, 46.0, arr(arr(0.0, "#8f4a22"), arr(1.0, "#4a1f0a")), -8.0, -4.0), SkinArt.OUT)
            }
            if (tops.has("cheese")) {
                ctx.fillStyle = SkinArt.lin(ctx, 0.0, 0.0, 0.0, 20.0, arr(arr(0.0, "#ffe066"), arr(1.0, "#ffb300")))
                ctx.beginPath()
                ctx.moveTo(-40.0, 4.0)
                ctx.lineTo(40.0, 4.0)
                ctx.lineTo(30.0, 18.0)
                ctx.lineTo(16.0, 8.0)
                ctx.lineTo(2.0, 20.0)
                ctx.lineTo(-12.0, 8.0)
                ctx.lineTo(-28.0, 17.0)
                ctx.closePath()
                ctx.fill()
            }
            if (tops.has("tomato")) {
                for (_dx in arr(-20.0, 18.0)) {
                    val dx = num(_dx)
                    SkinArt.ell(ctx, dx, 0.0, 17.0, 6.0, SkinArt.lin(ctx, 0.0, -6.0, 0.0, 6.0, arr(arr(0.0, "#ff6b5a"), arr(1.0, "#d42a1c"))), SkinArt.OUT, 1.5)
                }
            }
            if (tops.has("lettuce")) {
                ctx.fillStyle = "#4ccf3a"
                ctx.beginPath()
                for (_i in 0 .. 12) {
                    val i = _i.toDouble()
                    val x: Double = (-46.0 + (i * 7.66))
                    val y: Double = (-5.0 + (if (truthy((i % 2.0))) 5.0 else 0.0))
                    if (truthy(i)) {
                        ctx.lineTo(x, y)
                    } else {
                        ctx.moveTo(x, y)
                    }
                }
                ctx.lineTo(40.0, 2.0)
                ctx.lineTo(-40.0, 2.0)
                ctx.closePath()
                ctx.fill()
            }
            if (!full) {
                SkinArt.shine(ctx, -14.0, 20.0, 14.0, 4.0, 0.4)
                return@f
            }
            ctx.beginPath()
            ctx.ellipse(0.0, -6.0, 44.0, 32.0, 0.0, PI, 0.0)
            ctx.closePath()
            ctx.fillStyle = SkinArt.rad(ctx, -10.0, -24.0, 56.0, arr(arr(0.0, "#ffc36b"), arr(0.6, "#e8902f"), arr(1.0, "#b8601a")))
            ctx.fill()
            ctx.lineWidth = 2.5
            ctx.strokeStyle = SkinArt.OUT
            ctx.stroke()
            ctx.fillStyle = "#fff4d6"
            for (_t16 in arr(arr(-20.0, -20.0), arr(-4.0, -30.0), arr(14.0, -22.0), arr(-8.0, -14.0), arr(26.0, -12.0), arr(4.0, -18.0))) {
                val _t17 = (_t16 as Arr)
                val sx: Double = _t17.d(0)
                val sy: Double = _t17.d(1)
                ctx.beginPath()
                ctx.ellipse(sx, sy, 3.2, 1.8, 0.5, 0.0, 7.0)
                ctx.fill()
            }
            SkinArt.shine(ctx, -18.0, -26.0, 13.0, 6.0, 0.55)
            Unit
        }, "fries" to f@{ ctx_: Ctx, o_: Obj ->
            var ctx: Ctx = ctx_
            var o: Obj = o_
            var c: Double = ((o["cook"] as Double?) ?: 1.0)
            val top: String = (if (((o["burnt"] as Boolean?) == true)) "#3a2416" else Art.lerpColor("#fff5c4", "#ffd23a", c))
            val bot: String = (if (((o["burnt"] as Boolean?) == true)) "#1c120a" else Art.lerpColor("#f2df9a", "#e8960c", c))
            for (_i in 0 until 8) {
                val i = _i.toDouble()
                ctx.save()
                ctx.translate((-26.0 + (i * 7.5)), (-6.0 - ((i % 3.0) * 4.0)))
                ctx.rotate(((i - 3.5) * 0.07))
                ctx.fillStyle = SkinArt.lin(ctx, 0.0, -28.0, 0.0, 8.0, arr(arr(0.0, top), arr(1.0, bot)))
                ctx.fillRect(-4.0, -28.0, 8.0, 36.0)
                ctx.strokeStyle = "rgba(120,60,0,.5)"
                ctx.lineWidth = 1.5
                ctx.strokeRect(-4.0, -28.0, 8.0, 36.0)
                ctx.restore()
            }
            if (((o["basket"] as Boolean?) == true)) {
                return@f
            }
            ctx.beginPath()
            ctx.moveTo(-33.0, -4.0)
            ctx.lineTo(33.0, -4.0)
            ctx.lineTo(25.0, 36.0)
            ctx.lineTo(-25.0, 36.0)
            ctx.closePath()
            ctx.save()
            ctx.clip()
            run {
                var i: Double = -4.0
                while ((i < 5.0)) {
                    run body@{
                        ctx.fillStyle = (if (truthy((i % 2.0))) "#ffffff" else "#e8262a")
                        ctx.fillRect((i * 9.0), -10.0, 9.0, 50.0)
                    }
                    i += 1.0
                }
            }
            ctx.fillStyle = SkinArt.lin(ctx, -33.0, 0.0, 33.0, 0.0, arr(arr(0.0, "rgba(0,0,0,.18)"), arr(0.4, "rgba(255,255,255,.2)"), arr(1.0, "rgba(0,0,0,.25)")))
            ctx.fillRect(-40.0, -10.0, 80.0, 50.0)
            ctx.restore()
            ctx.lineWidth = 2.5
            ctx.strokeStyle = "#7a1010"
            ctx.stroke()
            if (((o["crispy"] as Boolean?) == true)) {
                Sprites.Art_text(ctx, "✦", 28.0, -34.0, 20.0, "#ffd23f", "center", 8.0)
            }
            Unit
        }, "soda" to { ctx_: Ctx, o_: Obj ->
            var ctx: Ctx = ctx_
            var o: Obj = o_
            val fill: Double = ((o["fill"] as Double?) ?: 1.0)
            ctx.beginPath()
            ctx.moveTo(-24.0, -30.0)
            ctx.lineTo(24.0, -30.0)
            ctx.lineTo(18.0, 34.0)
            ctx.lineTo(-18.0, 34.0)
            ctx.closePath()
            ctx.save()
            ctx.clip()
            ctx.fillStyle = "rgba(220,240,255,.5)"
            ctx.fillRect(-30.0, -32.0, 60.0, 70.0)
            val fl: Obj? = (CONFIG.FLAVORS[(o["flavor"] as String?).let { _t21 -> if (truthy(_t21)) _t21!! else "cola" }] as Obj?)
            ctx.fillStyle = SkinArt.lin(ctx, 0.0, -30.0, 0.0, 34.0, arr(arr(0.0, fl!!.s("color")), arr(1.0, fl!!.s("dark"))))
            ctx.fillRect(-30.0, (34.0 - (62.0 * fill)), 60.0, (62.0 * fill))
            if ((fill > 0.2)) {
                SkinArt.ell(ctx, 0.0, ((34.0 - (62.0 * fill)) + 2.0), 26.0, 3.0, "rgba(255,230,200,.7)", null)
            }
            ctx.fillStyle = SkinArt.lin(ctx, -24.0, 0.0, 24.0, 0.0, arr(arr(0.0, "#d81e1e"), arr(0.35, "#ff5a4a"), arr(1.0, "#a00c0c")))
            ctx.fillRect(-30.0, 4.0, 60.0, 20.0)
            ctx.restore()
            ctx.lineWidth = 2.5
            ctx.strokeStyle = "#6a1a10"
            ctx.stroke()
            ctx.fillStyle = "rgba(255,255,255,.55)"
            ctx.fillRect(-17.0, -24.0, 5.0, 50.0)
            if ((fill >= 1.0)) {
                Art.rr(ctx, -27.0, -37.0, 54.0, 9.0, 4.0)
                ctx.fillStyle = SkinArt.lin(ctx, 0.0, -37.0, 0.0, -28.0, arr(arr(0.0, "#ffffff"), arr(1.0, "#c9d6e0")))
                ctx.fill()
                ctx.stroke()
                ctx.strokeStyle = "#ff4f9a"
                ctx.lineWidth = 5.0
                ctx.lineCap = "round"
                ctx.beginPath()
                ctx.moveTo(6.0, -37.0)
                ctx.lineTo(14.0, -58.0)
                ctx.stroke()
            }
        }, "ramen" to { ctx_: Ctx, o_: Obj ->
            var ctx: Ctx = ctx_
            var o: Obj = o_
            ctx.strokeStyle = "#c98a4a"
            ctx.lineWidth = 5.0
            ctx.lineCap = "round"
            ctx.beginPath()
            ctx.moveTo(10.0, -10.0)
            ctx.lineTo(46.0, -48.0)
            ctx.moveTo(20.0, -6.0)
            ctx.lineTo(54.0, -40.0)
            ctx.stroke()
            SkinArt.ell(ctx, 0.0, -4.0, 44.0, 14.0, SkinArt.rad(ctx, 0.0, -4.0, 46.0, arr(arr(0.0, "#ffb35a"), arr(1.0, "#d9731a")), -10.0, -4.0), SkinArt.OUT)
            SkinArt.Art_noodles(ctx, -6.0, -4.0, 26.0, false)
            val tops: Arr = ((o["tops"] as Arr?) ?: arr("egg", "nori"))
            val at: Obj = obj("egg" to arr(16.0, -8.0), "nori" to arr(-30.0, -14.0), "pork" to arr(0.0, -12.0))
            for (_tp in arr("nori", "pork", "egg")) {
                val tp = (_tp as String)
                if (tops.has(tp)) {
                    Sprites.Art_topping(ctx, tp, (at[tp] as Arr?)!!.d(0), (at[tp] as Arr?)!!.d(1), 0.75)
                }
            }
            SkinArt.ell(ctx, -16.0, -10.0, 7.0, 4.0, "#ff8fb1", SkinArt.OUT, 1.0)
            ctx.beginPath()
            ctx.moveTo(-45.0, -4.0)
            ctx.lineTo(45.0, -4.0)
            ctx.quadraticCurveTo(42.0, 36.0, 0.0, 36.0)
            ctx.quadraticCurveTo(-42.0, 36.0, -45.0, -4.0)
            ctx.fillStyle = SkinArt.lin(ctx, -45.0, 0.0, 45.0, 0.0, arr(arr(0.0, "#a8101a"), arr(0.35, "#ff4a4a"), arr(1.0, "#8a0a12")))
            ctx.fill()
            ctx.lineWidth = 2.5
            ctx.strokeStyle = "#5a0a0a"
            ctx.stroke()
            ctx.strokeStyle = "#fff"
            ctx.lineWidth = 2.5
            ctx.beginPath()
            ctx.moveTo(-34.0, 12.0)
            ctx.lineTo(34.0, 12.0)
            ctx.stroke()
            SkinArt.shine(ctx, -26.0, 6.0, 8.0, 4.0, 0.5)
        })
        SkinArt.food["pizza"] = { ctx_: Ctx, o_: Obj ->
            var ctx: Ctx = ctx_
            var o: Obj = o_
            var c: Double = ((o["cook"] as Double?) ?: 1.0)
            SkinArt.ell(ctx, 0.0, 0.0, 42.0, 30.0, (if (((o["burnt"] as Boolean?) == true)) "#3a2214" else Art.lerpColor("#f6e2b0", "#d98a3a", c)), SkinArt.OUT)
            SkinArt.ell(ctx, 0.0, -1.0, 35.0, 24.0, (if (((o["burnt"] as Boolean?) == true)) "#5a2010" else "#e8402a"), null)
            SkinArt.ell(ctx, 0.0, -2.0, 31.0, 21.0, (if (((o["burnt"] as Boolean?) == true)) "#6a4a20" else SkinArt.rad(ctx, 0.0, -2.0, 32.0, arr(arr(0.0, "#fff2a0"), arr(1.0, Art.lerpColor("#fff6d0", "#ffc94a", c))), -6.0, -4.0)), null)
            val tops: Arr = ((o["tops"] as Arr?) ?: arr("pepperoni"))
            val spots: Obj = obj("pepperoni" to arr(arr(-14.0, -8.0), arr(10.0, -10.0), arr(-2.0, 6.0), arr(18.0, 6.0)), "mushroom" to arr(arr(-20.0, 4.0), arr(4.0, -14.0), arr(20.0, -4.0)), "olive" to arr(arr(-6.0, -4.0), arr(12.0, 10.0), arr(-14.0, 12.0), arr(22.0, -12.0)))
            if (!((o["burnt"] as Boolean?) == true)) {
                for (_tp in tops) {
                    val tp = _tp
                    for (_t22 in ((spots[str(tp)] as Arr?) ?: arr())) {
                        val _t23 = (_t22 as Arr)
                        val px: Double = _t23.d(0)
                        val py: Double = _t23.d(1)
                        Sprites.Art_topping(ctx, tp, px, py, 0.5)
                    }
                }
            }
            ctx.fillStyle = "#3a9a3a"
            for (_t24 in arr(arr(-6.0, 12.0), arr(14.0, -16.0))) {
                val _t25 = (_t24 as Arr)
                val px: Double = _t25.d(0)
                val py: Double = _t25.d(1)
                ctx.fillRect(px, py, 4.0, 3.0)
            }
            SkinArt.shine(ctx, -18.0, -14.0, 10.0, 4.0, 0.4)
        }
        SkinArt.food["garlic"] = { ctx_: Ctx, o_: Obj ->
            var ctx: Ctx = ctx_
            var o: Obj = o_
            var c: Double = ((o["cook"] as Double?) ?: 1.0)
            for (_dx in arr(-16.0, 0.0, 16.0)) {
                val dx = num(_dx)
                ctx.save()
                ctx.translate(dx, 0.0)
                ctx.rotate((dx * 0.01))
                Art.rr(ctx, -9.0, -22.0, 18.0, 40.0, 7.0)
                ctx.fillStyle = (if (((o["burnt"] as Boolean?) == true)) "#2a1a10" else SkinArt.lin(ctx, 0.0, -22.0, 0.0, 18.0, arr(arr(0.0, Art.lerpColor("#fff0c0", "#ffc860", c)), arr(1.0, Art.lerpColor("#f2d090", "#c07020", c)))))
                ctx.fill()
                ctx.lineWidth = 2.0
                ctx.strokeStyle = SkinArt.OUT
                ctx.stroke()
                ctx.fillStyle = "#4caf3a"
                ctx.fillRect(-4.0, -12.0, 3.0, 3.0)
                ctx.fillRect(2.0, -2.0, 3.0, 3.0)
                ctx.restore()
            }
            SkinArt.shine(ctx, -18.0, -14.0, 3.0, 8.0, 0.4)
        }
        SkinArt.food["pasta"] = { ctx_: Ctx, _u1: Obj ->
            var ctx: Ctx = ctx_
            SkinArt.ell(ctx, 0.0, -4.0, 44.0, 14.0, "#f6d36a", SkinArt.OUT)
            ctx.strokeStyle = "#ffe58a"
            ctx.lineWidth = 3.0
            for (_i in 0 until 6) {
                val i = _i.toDouble()
                ctx.beginPath()
                ctx.ellipse((-4.0 + ((i % 3.0) * 6.0)), -6.0, (30.0 - (i * 3.0)), (9.0 - i), (i * 0.4), 0.0, (PI * 1.6))
                ctx.stroke()
            }
            SkinArt.ell(ctx, 0.0, -8.0, 18.0, 7.0, "#e0402a", null)
            for (_t26 in arr(arr(-14.0, -10.0), arr(12.0, -8.0), arr(0.0, -14.0))) {
                val _t27 = (_t26 as Arr)
                val mx: Double = _t27.d(0)
                val my: Double = _t27.d(1)
                SkinArt.ell(ctx, mx, my, 6.0, 5.0, SkinArt.rad(ctx, mx, my, 7.0, arr(arr(0.0, "#a86030"), arr(1.0, "#5a2a10")), -2.0, -2.0), null)
            }
            ctx.beginPath()
            ctx.moveTo(-45.0, -4.0)
            ctx.lineTo(45.0, -4.0)
            ctx.quadraticCurveTo(42.0, 34.0, 0.0, 34.0)
            ctx.quadraticCurveTo(-42.0, 34.0, -45.0, -4.0)
            ctx.fillStyle = SkinArt.lin(ctx, -45.0, 0.0, 45.0, 0.0, arr(arr(0.0, "#d8e2ea"), arr(0.35, "#ffffff"), arr(1.0, "#9aa8b6")))
            ctx.fill()
            ctx.lineWidth = 2.5
            ctx.strokeStyle = "#4a5464"
            ctx.stroke()
            ctx.strokeStyle = "#2e9a4a"
            ctx.lineWidth = 3.0
            ctx.beginPath()
            ctx.moveTo(-34.0, 10.0)
            ctx.lineTo(34.0, 10.0)
            ctx.stroke()
        }
        SkinArt.food["taco"] = { ctx_: Ctx, o_: Obj ->
            var ctx: Ctx = ctx_
            var o: Obj = o_
            var c: Double = ((o["cook"] as Double?) ?: 1.0)
            ctx.beginPath()
            ctx.arc(0.0, 14.0, 40.0, PI, 0.0)
            ctx.fillStyle = "#5ac83a"
            ctx.fill()
            ctx.beginPath()
            ctx.arc(0.0, 18.0, 34.0, (PI * 1.05), (PI * 1.95))
            ctx.fillStyle = (if (((o["burnt"] as Boolean?) == true)) "#3a1a10" else Art.lerpColor("#c86a6a", "#7a3a1a", c))
            ctx.lineTo(0.0, 18.0)
            ctx.fill()
            SkinArt.ell(ctx, 0.0, -8.0, 24.0, 8.0, "#7a3a1a", null)
            val tops: Arr = ((o["tops"] as Arr?) ?: arr("salsa", "guac"))
            tops.forEach { _tp, _k ->
                val tp = _tp
                val k = num(_k)
                Sprites.Art_topping(ctx, tp, (-14.0 + (k * 14.0)), (-12.0 - ((k % 2.0) * 4.0)), 0.6)
            }
            ctx.beginPath()
            ctx.arc(0.0, 18.0, 42.0, PI, 0.0)
            ctx.arc(0.0, 18.0, 30.0, 0.0, PI, true)
            ctx.closePath()
            ctx.fillStyle = (if (((o["burnt"] as Boolean?) == true)) "#2a1a10" else SkinArt.lin(ctx, 0.0, -24.0, 0.0, 18.0, arr(arr(0.0, Art.lerpColor("#fff0b0", "#ffd25a", c)), arr(1.0, Art.lerpColor("#f0d080", "#d8962a", c)))))
            ctx.fill()
            ctx.lineWidth = 2.5
            ctx.strokeStyle = SkinArt.OUT
            ctx.stroke()
            SkinArt.shine(ctx, -24.0, -6.0, 4.0, 9.0, 0.45)
        }
        SkinArt.food["churros"] = f@{ ctx_: Ctx, o_: Obj ->
            var ctx: Ctx = ctx_
            var o: Obj = o_
            var c: Double = ((o["cook"] as Double?) ?: 1.0)
            for (_i in 0 until 3) {
                val i = _i.toDouble()
                ctx.save()
                ctx.translate((-14.0 + (i * 14.0)), -8.0)
                ctx.rotate(((i - 1.0) * 0.22))
                Art.rr(ctx, -6.0, -30.0, 12.0, 52.0, 6.0)
                ctx.fillStyle = (if (((o["burnt"] as Boolean?) == true)) "#2a1a10" else SkinArt.lin(ctx, -6.0, 0.0, 6.0, 0.0, arr(arr(0.0, Art.lerpColor("#f2d8a0", "#b8641a", c)), arr(0.5, Art.lerpColor("#fff0c8", "#e8a040", c)), arr(1.0, Art.lerpColor("#e0c080", "#8a4410", c)))))
                ctx.fill()
                ctx.lineWidth = 2.0
                ctx.strokeStyle = SkinArt.OUT
                ctx.stroke()
                ctx.strokeStyle = "rgba(90,40,10,.4)"
                ctx.lineWidth = 1.5
                ctx.beginPath()
                ctx.moveTo(0.0, -26.0)
                ctx.lineTo(0.0, 18.0)
                ctx.stroke()
                ctx.fillStyle = "#fff8"
                for (_k in 0 until 4) {
                    val k = _k.toDouble()
                    ctx.fillRect((-3.0 + ((k % 2.0) * 3.0)), (-22.0 + (k * 10.0)), 2.0, 2.0)
                }
                ctx.restore()
            }
            if (((o["basket"] as Boolean?) == true)) {
                return@f
            }
            ctx.beginPath()
            ctx.moveTo(-30.0, 4.0)
            ctx.lineTo(30.0, 4.0)
            ctx.lineTo(22.0, 36.0)
            ctx.lineTo(-22.0, 36.0)
            ctx.closePath()
            ctx.fillStyle = SkinArt.lin(ctx, -30.0, 0.0, 30.0, 0.0, arr(arr(0.0, "#1a8a4a"), arr(0.4, "#3ad07a"), arr(1.0, "#126a3a")))
            ctx.fill()
            ctx.lineWidth = 2.5
            ctx.strokeStyle = "#0a4a24"
            ctx.stroke()
            Unit
        }
        SkinArt.food["gyoza"] = { ctx_: Ctx, o_: Obj ->
            var ctx: Ctx = ctx_
            var o: Obj = o_
            var c: Double = ((o["cook"] as Double?) ?: 1.0)
            for (_t28 in arr(arr(-20.0, 4.0, -0.2), arr(0.0, -4.0, 0.0), arr(20.0, 4.0, 0.2))) {
                val _t29 = (_t28 as Arr)
                val gx: Double = _t29.d(0)
                val gy: Double = _t29.d(1)
                val rot: Double = _t29.d(2)
                ctx.save()
                ctx.translate(gx, gy)
                ctx.rotate(rot)
                ctx.beginPath()
                ctx.moveTo(-16.0, 8.0)
                ctx.quadraticCurveTo(-16.0, -20.0, 0.0, -20.0)
                ctx.quadraticCurveTo(16.0, -20.0, 16.0, 8.0)
                ctx.closePath()
                ctx.fillStyle = (if (((o["burnt"] as Boolean?) == true)) "#2a1a10" else SkinArt.lin(ctx, 0.0, -20.0, 0.0, 8.0, arr(arr(0.0, "#fff8ea"), arr(1.0, Art.lerpColor("#f2e6c8", "#d88a2a", c)))))
                ctx.fill()
                ctx.lineWidth = 2.0
                ctx.strokeStyle = SkinArt.OUT
                ctx.stroke()
                ctx.strokeStyle = "rgba(90,46,18,.5)"
                ctx.lineWidth = 1.5
                run {
                    var k: Double = -2.0
                    while ((k <= 2.0)) {
                        run body@{
                            ctx.beginPath()
                            ctx.moveTo((k * 5.0), -18.0)
                            ctx.lineTo((k * 4.0), -12.0)
                            ctx.stroke()
                        }
                        k += 1.0
                    }
                }
                ctx.restore()
            }
            SkinArt.shine(ctx, -6.0, -14.0, 5.0, 3.0, 0.5)
        }
        SkinArt.food["onigiri"] = { ctx_: Ctx, o_: Obj ->
            var ctx: Ctx = ctx_
            var o: Obj = o_
            var c: Double = ((o["cook"] as Double?) ?: 1.0)
            ctx.beginPath()
            ctx.moveTo(0.0, -32.0)
            ctx.quadraticCurveTo(10.0, -30.0, 30.0, 10.0)
            ctx.quadraticCurveTo(34.0, 26.0, 16.0, 26.0)
            ctx.lineTo(-16.0, 26.0)
            ctx.quadraticCurveTo(-34.0, 26.0, -30.0, 10.0)
            ctx.quadraticCurveTo(-10.0, -30.0, 0.0, -32.0)
            ctx.closePath()
            ctx.fillStyle = (if (((o["burnt"] as Boolean?) == true)) "#8a7a60" else SkinArt.rad(ctx, 0.0, -4.0, 40.0, arr(arr(0.0, "#ffffff"), arr(1.0, Art.lerpColor("#e8e8f0", "#e6e0d0", c))), -8.0, -10.0))
            ctx.fill()
            ctx.lineWidth = 2.5
            ctx.strokeStyle = "#6a6a7a"
            ctx.stroke()
            Art.rr(ctx, -14.0, 4.0, 28.0, 22.0, 3.0)
            ctx.fillStyle = "#1f3a2a"
            ctx.fill()
            SkinArt.shine(ctx, -10.0, -14.0, 6.0, 4.0, 0.7)
        }
        SkinArt.food["hotdog"] = { ctx_: Ctx, o_: Obj ->
            var ctx: Ctx = ctx_
            var o: Obj = o_
            var c: Double = ((o["cook"] as Double?) ?: 1.0)
            val tops: Arr = ((o["tops"] as Arr?) ?: arr("ketchup", "mustard"))
            SkinArt.ell(ctx, 0.0, 8.0, 44.0, 16.0, SkinArt.lin(ctx, 0.0, -8.0, 0.0, 24.0, arr(arr(0.0, "#ffd08a"), arr(1.0, "#c9792e"))), SkinArt.OUT)
            Art.rr(ctx, -42.0, -8.0, 84.0, 18.0, 9.0)
            ctx.fillStyle = (if (((o["burnt"] as Boolean?) == true)) "#2a1208" else SkinArt.lin(ctx, 0.0, -8.0, 0.0, 10.0, arr(arr(0.0, Art.lerpColor("#f4a0a0", "#d8603a", c)), arr(1.0, Art.lerpColor("#d88080", "#8a2a12", c)))))
            ctx.fill()
            ctx.lineWidth = 2.0
            ctx.strokeStyle = SkinArt.OUT
            ctx.stroke()
            SkinArt.ell(ctx, -16.0, -4.0, 14.0, 3.0, "rgba(255,255,255,.35)", null)
            if (!((o["burnt"] as Boolean?) == true)) {
                ctx.lineCap = "round"
                ctx.lineWidth = 4.0
                if (tops.has("ketchup")) {
                    ctx.strokeStyle = "#d8201a"
                    ctx.beginPath()
                    for (_i in 0 .. 8) {
                        val i = _i.toDouble()
                        ctx.lineTo((-34.0 + (i * 8.5)), (-2.0 + (if (truthy((i % 2.0))) -4.0 else 2.0)))
                    }
                    ctx.stroke()
                }
                if (tops.has("mustard")) {
                    ctx.strokeStyle = "#ffd21a"
                    ctx.beginPath()
                    for (_i in 0 .. 8) {
                        val i = _i.toDouble()
                        ctx.lineTo((-34.0 + (i * 8.5)), (2.0 + (if (truthy((i % 2.0))) 2.0 else -4.0)))
                    }
                    ctx.stroke()
                }
                if (tops.has("onion")) {
                    for (_i in 0 until 6) {
                        val i = _i.toDouble()
                        SkinArt.ell(ctx, (-26.0 + (i * 10.0)), -8.0, 3.5, 2.5, "#fff4e8", "#c8a8d8", 1.0)
                    }
                }
            }
        }
        SkinArt.food["donut"] = { ctx_: Ctx, o_: Obj ->
            var ctx: Ctx = ctx_
            var o: Obj = o_
            var c: Double = ((o["cook"] as Double?) ?: 1.0)
            val tops: Arr = ((o["tops"] as Arr?) ?: arr("pinkglaze", "sprinkles"))
            SkinArt.ell(ctx, 0.0, 0.0, 40.0, 30.0, (if (((o["burnt"] as Boolean?) == true)) "#2a1608" else SkinArt.rad(ctx, -8.0, -8.0, 44.0, arr(arr(0.0, Art.lerpColor("#fff0c8", "#f0b060", c)), arr(1.0, Art.lerpColor("#e8c890", "#b8681a", c))))), SkinArt.OUT)
            if (!((o["burnt"] as Boolean?) == true)) {
                val glaze: String? = (if (tops.has("chocolate")) "#6a3a1a" else (if (tops.has("pinkglaze")) "#ff8ac8" else (null as String?)))
                if (truthy(glaze)) {
                    ctx.beginPath()
                    for (_i in 0 .. 16) {
                        val i = _i.toDouble()
                        val a: Double = (((i / 16.0) * PI) * 2.0)
                        val rr: Double = (32.0 + (if (truthy((i % 2.0))) 3.0 else -1.0))
                        ctx.lineTo((cos(a) * rr), (((sin(a) * rr) * 0.72) - 2.0))
                    }
                    ctx.fillStyle = glaze!!
                    ctx.fill()
                }
                if ((tops.has("chocolate") && tops.has("pinkglaze"))) {
                    ctx.strokeStyle = "#ff8ac8"
                    ctx.lineWidth = 3.0
                    ctx.beginPath()
                    ctx.moveTo(-26.0, -10.0)
                    ctx.lineTo(-10.0, 6.0)
                    ctx.moveTo(4.0, -16.0)
                    ctx.lineTo(24.0, 4.0)
                    ctx.stroke()
                }
                if (tops.has("sprinkles")) {
                    val cols: Arr = arr("#ff3b6b", "#22c4ff", "#ffe14d", "#39d97a", "#ffffff")
                    for (_i in 0 until 16) {
                        val i = _i.toDouble()
                        val a: Double = (i * 2.4)
                        val rr: Double = (18.0 + ((i % 3.0) * 5.0))
                        ctx.save()
                        ctx.translate((cos(a) * rr), (((sin(a) * rr) * 0.7) - 2.0))
                        ctx.rotate(a)
                        ctx.fillStyle = (cols[(i % 5.0)] as String?)
                        ctx.fillRect(-3.0, -1.0, 6.0, 2.5)
                        ctx.restore()
                    }
                }
                SkinArt.shine(ctx, -18.0, -14.0, 9.0, 4.0, 0.5)
            }
            SkinArt.ell(ctx, 0.0, -1.0, 11.0, 8.0, "#00000000", SkinArt.OUT, 2.0)
            SkinArt.ell(ctx, 0.0, -1.0, 10.0, 7.0, "rgba(90,46,18,.55)", null)
        }
        SkinArt.food["sushi"] = { ctx_: Ctx, o_: Obj ->
            var ctx: Ctx = ctx_
            var o: Obj = o_
            val tops: Arr = ((o["tops"] as Arr?) ?: arr("salmon", "avocado"))
            SkinArt.ell(ctx, 0.0, 14.0, 46.0, 14.0, "#3a2414", null)
            for (_dx in arr(-24.0, 0.0, 24.0)) {
                val dx = num(_dx)
                SkinArt.ell(ctx, dx, 6.0, 13.0, 6.0, "#1f3a2a", null)
                Art.rr(ctx, (dx - 13.0), -10.0, 26.0, 16.0, 4.0)
                ctx.fillStyle = "#1f3a2a"
                ctx.fill()
                SkinArt.ell(ctx, dx, -10.0, 13.0, 6.0, "#fbfbf4", "#1f3a2a", 2.0)
                if (tops.has("salmon")) {
                    SkinArt.ell(ctx, (dx - 3.0), -10.0, 5.0, 3.0, "#ff8a5a", null)
                }
                if (tops.has("avocado")) {
                    SkinArt.ell(ctx, (dx + 4.0), -9.0, 3.5, 2.5, "#8ac83a", null)
                }
                if (tops.has("roe")) {
                    for (_k in 0 until 4) {
                        val k = _k.toDouble()
                        Art.circle(ctx, ((dx - 4.0) + (k * 3.0)), (-12.0 + ((k % 2.0) * 2.0)), 1.8, "#ff5a1a", null)
                    }
                }
            }
        }
        SkinArt.food["chili"] = { ctx_: Ctx, _u1: Obj ->
            var ctx: Ctx = ctx_
            SkinArt.ell(ctx, 0.0, -4.0, 44.0, 14.0, SkinArt.rad(ctx, 0.0, -4.0, 46.0, arr(arr(0.0, "#d8402a"), arr(1.0, "#8a1a10")), -10.0, -4.0), SkinArt.OUT)
            for (_t30 in arr(arr(-20.0, -6.0), arr(-6.0, -10.0), arr(10.0, -4.0), arr(22.0, -8.0), arr(0.0, 0.0))) {
                val _t31 = (_t30 as Arr)
                val bx: Double = _t31.d(0)
                val by: Double = _t31.d(1)
                SkinArt.ell(ctx, bx, by, 5.0, 3.5, "#5a1a10", null)
            }
            SkinArt.ell(ctx, 8.0, -8.0, 12.0, 5.0, "#fff6e0", null)
            ctx.fillStyle = "#3a9a3a"
            ctx.fillRect(-14.0, -12.0, 4.0, 3.0)
            ctx.fillRect(18.0, -4.0, 4.0, 3.0)
            ctx.beginPath()
            ctx.moveTo(-45.0, -4.0)
            ctx.lineTo(45.0, -4.0)
            ctx.quadraticCurveTo(42.0, 34.0, 0.0, 34.0)
            ctx.quadraticCurveTo(-42.0, 34.0, -45.0, -4.0)
            ctx.fillStyle = SkinArt.lin(ctx, -45.0, 0.0, 45.0, 0.0, arr(arr(0.0, "#c86a1a"), arr(0.35, "#ffb04a"), arr(1.0, "#9a4a0a")))
            ctx.fill()
            ctx.lineWidth = 2.5
            ctx.strokeStyle = "#5a2a0a"
            ctx.stroke()
            ctx.fillStyle = "#fff"
            run {
                var i: Double = -3.0
                while ((i <= 3.0)) {
                    ctx.fillRect(((i * 10.0) - 2.0), 10.0, 4.0, 4.0)
                    i += 1.0
                }
            }
            SkinArt.shine(ctx, -26.0, 6.0, 8.0, 4.0, 0.5)
        }
        THEMES = obj("steel" to obj("top" to arr("#f6f9fc", "#c2cbd6"), "well" to arr("#7f8b9b", "#c9d1db"), "front" to arr("#8792a2", "#4a5464"), "edge" to "#3e4756", "trim" to "#ffffff"), "stone" to obj("top" to arr("#f6f0e8", "#d8cfc2"), "well" to arr("#6a5a4e", "#8a7868"), "front" to arr("#b0502e", "#6e2a14"), "edge" to "#4a1e0e", "trim" to "#f2d0a0"), "tile" to obj("top" to arr("#fff6e0", "#f0d9a8"), "well" to arr("#3a7a8a", "#6ab0c0"), "front" to arr("#1f5aa8", "#123a72"), "edge" to "#0e2a52", "trim" to "#ffd23a"), "wood" to obj("top" to arr("#d8a46a", "#a8703a"), "well" to arr("#3a2416", "#5a3a22"), "front" to arr("#6a3a1a", "#3a1e0a"), "edge" to "#2a1408", "trim" to "#e8c27a"))
        Art.THEMES = SkinArt.THEMES
        OUT2 = "#5a2e12"
        DEFAULT = obj("crepe" to arr("strawberry", "chocsauce"), "waffle" to arr("berries", "cream"), "kebab" to arr("onion", "tomato"), "dumpling" to arr("soy", "scallion"), "pho" to arr("basil", "lime"), "curry" to arr("naan", "coriander"), "fishchips" to arr("lemon", "peas"), "bbq" to arr("bbqsauce", "pickle"), "paella" to arr("shrimp", "lemon"), "icecream" to arr("cherry", "sprinkles"))
        F = obj("crepe" to { ctx_: Ctx, o_: Obj ->
            var ctx: Ctx = ctx_
            var o: Obj = o_
            ctx.beginPath()
            ctx.moveTo(-40.0, 20.0)
            ctx.quadraticCurveTo(-30.0, -26.0, 0.0, -30.0)
            ctx.quadraticCurveTo(30.0, -26.0, 40.0, 20.0)
            ctx.closePath()
            ctx.fillStyle = SkinArt.cookCol(o, "#fff2cc", "#e8b060")
            ctx.fill()
            ctx.lineWidth = 2.5
            ctx.strokeStyle = SkinArt.OUT2
            ctx.stroke()
            ctx.fillStyle = "rgba(160,90,20,.35)"
            for (_t54 in arr(arr(-18.0, 4.0), arr(10.0, -10.0), arr(20.0, 10.0), arr(-4.0, -18.0))) {
                val _t55 = (_t54 as Arr)
                val x: Double = _t55.d(0)
                val y: Double = _t55.d(1)
                ctx.beginPath()
                ctx.arc(x, y, 3.0, 0.0, 7.0)
                ctx.fill()
            }
            SkinArt.garnish(ctx, o, "crepe", arr(arr(-12.0, -6.0), arr(12.0, -4.0), arr(0.0, 8.0)))
        }, "waffle" to { ctx_: Ctx, o_: Obj ->
            var ctx: Ctx = ctx_
            var o: Obj = o_
            Art.rr(ctx, -38.0, -30.0, 76.0, 60.0, 10.0)
            ctx.fillStyle = SkinArt.cookCol(o, "#fff0b0", "#e8a030")
            ctx.fill()
            ctx.lineWidth = 2.5
            ctx.strokeStyle = SkinArt.OUT2
            ctx.stroke()
            ctx.strokeStyle = "rgba(120,60,10,.45)"
            ctx.lineWidth = 3.0
            run {
                var i: Double = -2.0
                while ((i <= 2.0)) {
                    run body@{
                        ctx.beginPath()
                        ctx.moveTo((i * 13.0), -28.0)
                        ctx.lineTo((i * 13.0), 28.0)
                        ctx.stroke()
                        ctx.beginPath()
                        ctx.moveTo(-36.0, (i * 11.0))
                        ctx.lineTo(36.0, (i * 11.0))
                        ctx.stroke()
                    }
                    i += 1.0
                }
            }
            SkinArt.garnish(ctx, o, "waffle", arr(arr(-14.0, -8.0), arr(12.0, -10.0), arr(0.0, 10.0)), 0.6)
        }, "kebab" to { ctx_: Ctx, o_: Obj ->
            var ctx: Ctx = ctx_
            var o: Obj = o_
            ctx.beginPath()
            ctx.moveTo(-30.0, -30.0)
            ctx.lineTo(30.0, -30.0)
            ctx.lineTo(10.0, 34.0)
            ctx.lineTo(-10.0, 34.0)
            ctx.closePath()
            ctx.fillStyle = "#f2dca8"
            ctx.fill()
            ctx.lineWidth = 2.5
            ctx.strokeStyle = SkinArt.OUT2
            ctx.stroke()
            SkinArt.ell2(ctx, 0.0, -22.0, 26.0, 10.0, SkinArt.cookCol(o, "#d88070", "#7a3a1a"), SkinArt.OUT2, 2.0)
            for (_x in arr(-14.0, 0.0, 14.0)) {
                val x = num(_x)
                SkinArt.ell2(ctx, x, -24.0, 6.0, 4.0, SkinArt.cookCol(o, "#e8a090", "#9a4a20"), null)
            }
            SkinArt.garnish(ctx, o, "kebab", arr(arr(-12.0, -30.0), arr(12.0, -30.0), arr(0.0, -18.0)), 0.5)
        }, "dumpling" to { ctx_: Ctx, o_: Obj ->
            var ctx: Ctx = ctx_
            var o: Obj = o_
            SkinArt.ell2(ctx, 0.0, 14.0, 44.0, 14.0, "#c8a060", "#6a4a20")
            for (_t58 in arr(arr(-20.0, 0.0), arr(0.0, -8.0), arr(20.0, 0.0))) {
                val _t59 = (_t58 as Arr)
                val x: Double = _t59.d(0)
                val y: Double = _t59.d(1)
                ctx.beginPath()
                ctx.moveTo((x - 15.0), (y + 8.0))
                ctx.quadraticCurveTo((x - 15.0), (y - 16.0), x, (y - 16.0))
                ctx.quadraticCurveTo((x + 15.0), (y - 16.0), (x + 15.0), (y + 8.0))
                ctx.closePath()
                ctx.fillStyle = (if (((o["burnt"] as Boolean?) == true)) "#6a5a4a" else SkinArt.lin(ctx, 0.0, (y - 16.0), 0.0, (y + 8.0), arr(arr(0.0, "#ffffff"), arr(1.0, "#efe6d6"))))
                ctx.fill()
                ctx.lineWidth = 2.0
                ctx.strokeStyle = "#8a7a60"
                ctx.stroke()
            }
            SkinArt.garnish(ctx, o, "dumpling", arr(arr(-24.0, 14.0), arr(24.0, 14.0), arr(0.0, 10.0)), 0.5)
        }, "pho" to { ctx_: Ctx, o_: Obj ->
            var ctx: Ctx = ctx_
            var o: Obj = o_
            SkinArt.ell2(ctx, 0.0, -4.0, 44.0, 14.0, SkinArt.rad(ctx, 0.0, -4.0, 46.0, arr(arr(0.0, "#f0c070"), arr(1.0, "#c08030")), -10.0, -4.0), SkinArt.OUT2)
            ctx.strokeStyle = "#fff6dc"
            ctx.lineWidth = 3.0
            for (_i in 0 until 5) {
                val i = _i.toDouble()
                ctx.beginPath()
                ctx.ellipse((-4.0 + (i * 2.0)), -4.0, (26.0 - (i * 4.0)), (7.0 - i), 0.2, 0.0, (PI * 1.5))
                ctx.stroke()
            }
            SkinArt.garnish(ctx, o, "pho", arr(arr(-18.0, -8.0), arr(16.0, -8.0), arr(0.0, -2.0)), 0.6)
            SkinArt.bowl(ctx, "#2a7a3a", "#5ad06a", "#1a5a2a")
        }, "curry" to { ctx_: Ctx, o_: Obj ->
            var ctx: Ctx = ctx_
            var o: Obj = o_
            SkinArt.ell2(ctx, 0.0, -4.0, 44.0, 14.0, SkinArt.rad(ctx, 0.0, -4.0, 46.0, arr(arr(0.0, "#ffb030"), arr(1.0, "#d86a10")), -10.0, -4.0), SkinArt.OUT2)
            SkinArt.ell2(ctx, 18.0, -6.0, 16.0, 7.0, "#fffaf0", null)
            for (_t62 in arr(arr(-20.0, -6.0), arr(-6.0, -2.0), arr(-14.0, -10.0))) {
                val _t63 = (_t62 as Arr)
                val x: Double = _t63.d(0)
                val y: Double = _t63.d(1)
                SkinArt.ell2(ctx, x, y, 5.0, 4.0, "#a85020", null)
            }
            SkinArt.garnish(ctx, o, "curry", arr(arr(-30.0, -14.0), arr(-4.0, -8.0), arr(10.0, -2.0)), 0.55)
            SkinArt.bowl(ctx, "#c8a050", "#f0d080", "#8a6a20")
        }, "fishchips" to { ctx_: Ctx, o_: Obj ->
            var ctx: Ctx = ctx_
            var o: Obj = o_
            ctx.beginPath()
            ctx.moveTo(-40.0, -6.0)
            ctx.lineTo(40.0, -6.0)
            ctx.lineTo(30.0, 34.0)
            ctx.lineTo(-30.0, 34.0)
            ctx.closePath()
            ctx.fillStyle = "#f4f0e0"
            ctx.fill()
            ctx.lineWidth = 2.0
            ctx.strokeStyle = "#8a8a7a"
            ctx.stroke()
            for (_i in 0 until 6) {
                val i = _i.toDouble()
                ctx.fillStyle = SkinArt.cookCol(o, "#fff5c4", "#f0b030")
                ctx.fillRect((10.0 + (i * 5.0)), (-28.0 + ((i % 2.0) * 4.0)), 5.0, 26.0)
            }
            ctx.beginPath()
            ctx.ellipse(-10.0, -10.0, 26.0, 13.0, -0.2, 0.0, 7.0)
            ctx.fillStyle = SkinArt.cookCol(o, "#fff0b0", "#d8902a")
            ctx.fill()
            ctx.lineWidth = 2.0
            ctx.strokeStyle = SkinArt.OUT2
            ctx.stroke()
            SkinArt.garnish(ctx, o, "fishchips", arr(arr(-24.0, -16.0), arr(-4.0, -22.0), arr(20.0, 8.0)), 0.5)
        }, "bbq" to { ctx_: Ctx, o_: Obj ->
            var ctx: Ctx = ctx_
            var o: Obj = o_
            Art.rr(ctx, -42.0, -8.0, 84.0, 30.0, 8.0)
            ctx.fillStyle = "#c8905a"
            ctx.fill()
            ctx.lineWidth = 2.0
            ctx.strokeStyle = SkinArt.OUT2
            ctx.stroke()
            Art.rr(ctx, -34.0, -24.0, 68.0, 26.0, 12.0)
            ctx.fillStyle = SkinArt.cookCol(o, "#d88070", "#6a2a10")
            ctx.fill()
            ctx.lineWidth = 2.5
            ctx.strokeStyle = "#3a1206"
            ctx.stroke()
            ctx.strokeStyle = "#fff4e0"
            ctx.lineWidth = 4.0
            for (_x in arr(-20.0, -6.0, 8.0, 22.0)) {
                val x = num(_x)
                ctx.beginPath()
                ctx.moveTo(x, -26.0)
                ctx.lineTo(x, -30.0)
                ctx.stroke()
            }
            SkinArt.garnish(ctx, o, "bbq", arr(arr(-14.0, -12.0), arr(24.0, 8.0), arr(-26.0, 8.0)), 0.55)
        }, "paella" to { ctx_: Ctx, o_: Obj ->
            var ctx: Ctx = ctx_
            var o: Obj = o_
            SkinArt.ell2(ctx, 0.0, 4.0, 46.0, 26.0, "#3a3a3a", "#111")
            for (_x in arr(-50.0, 50.0)) {
                val x = num(_x)
                ctx.fillStyle = "#3a3a3a"
                ctx.fillRect((x - 6.0), 0.0, 12.0, 6.0)
            }
            SkinArt.ell2(ctx, 0.0, 2.0, 40.0, 21.0, (if (((o["burnt"] as Boolean?) == true)) "#5a3a10" else SkinArt.rad(ctx, 0.0, 0.0, 40.0, arr(arr(0.0, "#ffd23a"), arr(1.0, "#f0a010")))), null)
            ctx.fillStyle = "#e8402a"
            for (_t66 in arr(arr(-20.0, 6.0), arr(14.0, -6.0), arr(24.0, 10.0), arr(-8.0, -10.0))) {
                val _t67 = (_t66 as Arr)
                val x: Double = _t67.d(0)
                val y: Double = _t67.d(1)
                ctx.fillRect(x, y, 6.0, 3.0)
            }
            SkinArt.garnish(ctx, o, "paella", arr(arr(-16.0, -2.0), arr(16.0, 4.0), arr(0.0, 12.0)), 0.6)
        }, "icecream" to { ctx_: Ctx, o_: Obj ->
            var ctx: Ctx = ctx_
            var o: Obj = o_
            ctx.beginPath()
            ctx.moveTo(-36.0, 0.0)
            ctx.lineTo(36.0, 0.0)
            ctx.lineTo(26.0, 34.0)
            ctx.lineTo(-26.0, 34.0)
            ctx.closePath()
            ctx.fillStyle = SkinArt.lin(ctx, -36.0, 0.0, 36.0, 0.0, arr(arr(0.0, "#c8e8ff"), arr(0.4, "#ffffff"), arr(1.0, "#9ac8e8")))
            ctx.fill()
            ctx.lineWidth = 2.5
            ctx.strokeStyle = "#4a7a9a"
            ctx.stroke()
            var c: Double = ((o["cook"] as Double?) ?: 1.0)
            val melt: Boolean? = (o["burnt"] as Boolean?)
            for (_t70 in arr(arr(-14.0, -8.0, "#ffb0d0"), arr(14.0, -8.0, "#fff4dc"), arr(0.0, -24.0, "#a8e0ff"))) {
                val _t71 = (_t70 as Arr)
                val x: Double = _t71.d(0)
                val y: Double = _t71.d(1)
                val col: String = _t71.s(2)
                SkinArt.ell2(ctx, x, (y + (if ((melt == true)) 10.0 else 0.0)), (17.0 * (0.6 + (0.4 * c))), ((if ((melt == true)) 8.0 else 15.0) * (0.6 + (0.4 * c))), col, "rgba(0,0,0,.25)", 1.5)
            }
            SkinArt.garnish(ctx, o, "icecream", arr(arr(0.0, -40.0), arr(-12.0, -14.0), arr(12.0, -18.0)), 0.55)
        })
        ICON = obj("strawberry" to arr("berry", "#e8262a", "#ffe14d"), "banana" to arr("slice", "#fff3a0", "#e8c62a"), "chocsauce" to arr("drizzle", "#5a2a10", "#3a1a08"), "berries" to arr("dots", "#4a3ac8", "#e8262a"), "cream" to arr("swirl", "#ffffff", "#d8dee8"), "syrup" to arr("drizzle", "#d8901a", "#a8600a"), "chilli" to arr("pepper", "#e8201a", "#3a9a3a"), "soy" to arr("drop", "#3a1a08", "#1a0a04"), "chillioil" to arr("drop", "#e8401a", "#a8200a"), "scallion" to arr("rings", "#5ad04a", "#2a8a1a"), "basil" to arr("leaf", "#3aa83a", "#1a6a1a"), "lime" to arr("slice", "#9ae04a", "#4a9a1a"), "beef" to arr("strip", "#a8505a", "#6a2a2a"), "naan" to arr("flat", "#f0d090", "#c08a3a"), "coriander" to arr("leaf", "#4ac84a", "#2a8a2a"), "yogurt" to arr("swirl", "#fffaf0", "#e8e0d0"), "lemon" to arr("slice", "#fff07a", "#e8c62a"), "peas" to arr("dots", "#6ad04a", "#3a9a2a"), "tartar" to arr("swirl", "#f4f0d8", "#c8c0a0"), "bbqsauce" to arr("drizzle", "#6a1a0a", "#3a0a04"), "coleslaw" to arr("shred", "#f4f0e0", "#e8a050"), "pickle" to arr("slice", "#7ab03a", "#4a7a1a"), "shrimp" to arr("shrimp", "#ff8a5a", "#d8502a"), "mussel" to arr("shell", "#2a2a4a", "#ff9a5a"), "cherry" to arr("cherry", "#d8101a", "#3a9a3a"))
    }

    fun lin(ctx: Ctx, x0: Double, y0: Double, x1: Double, y1: Double, stops: Arr): Grad = Grad(false, x0, y0, x1, y1, 0.0).fill(stops)

    fun rad(ctx: Ctx, x: Double, y: Double, r: Double, stops: Arr, fx: Double? = null, fy: Double? = null): Grad = Grad(true, x, y, r, 0.0, r * 0.05).fill(stops)

    fun ell(ctx: Ctx, x: Double, y: Double, rx: Double, ry: Double, fill: Any?, stroke: String?, lw: Double = 2.5) {
        ctx.beginPath()
        ctx.ellipse(x, y, rx, ry, 0.0, 0.0, (PI * 2.0))
        if (truthy(fill)) {
            ctx.fillStyle = fill
            ctx.fill()
        }
        if (truthy(stroke)) {
            ctx.lineWidth = lw
            ctx.strokeStyle = stroke!!
            ctx.stroke()
        }
    }

    fun shine(ctx: Ctx, x: Double, y: Double, rx: Double, ry: Double, a: Double = 0.55) {
        SkinArt.ell(ctx, x, y, rx, ry, "rgba(255,255,255,${str(a)})", null)
    }

    fun Art_food(ctx: Ctx, id: Any?, x: Double, y: Double?, s: Double = 1.0, opts: Obj = obj()) {
        val img: Any? = Art.images[str(id)]
        if (truthy(img)) {
            val w: Double = (90.0 * s)
            ctx.drawImage((img as Pic), (x - (w / 2.0)), (num(y) - (w / 2.0)), w, w)
            return
        }
        if (!(((SkinArt.food[str(id)] as ((Ctx, Obj) -> Unit)?) != null))) {
            return
        }
        ctx.save()
        ctx.translate(x, num(y))
        ctx.scale(s, s)
        ctx.lineJoin = "round"
        (SkinArt.food[str(id)] as ((Ctx, Obj) -> Unit)?)!!(ctx, opts)
        ctx.restore()
    }

    fun Art_topping(ctx: Ctx, id: Any?, x: Double, y: Double, s: Double = 1.0) {
        ctx.save()
        ctx.translate(x, y)
        ctx.scale(s, s)
        if (same(id, "cheese")) {
            ctx.fillStyle = SkinArt.lin(ctx, 0.0, -12.0, 0.0, 12.0, arr(arr(0.0, "#ffe066"), arr(1.0, "#ffb300")))
            ctx.fillRect(-12.0, -12.0, 24.0, 24.0)
            ctx.strokeStyle = "#c98a00"
            ctx.lineWidth = 2.0
            ctx.strokeRect(-12.0, -12.0, 24.0, 24.0)
            SkinArt.ell(ctx, -4.0, -3.0, 3.0, 3.0, "#f2a900", null)
            SkinArt.ell(ctx, 5.0, 5.0, 2.5, 2.5, "#f2a900", null)
        }
        if (same(id, "lettuce")) {
            ctx.fillStyle = "#4ccf3a"
            ctx.beginPath()
            for (_i in 0 .. 10) {
                val i = _i.toDouble()
                val a: Double = (((i / 10.0) * PI) * 2.0)
                val r: Double = (13.0 + (if (truthy((i % 2.0))) 3.0 else 0.0))
                ctx.lineTo((cos(a) * r), ((sin(a) * r) * 0.7))
            }
            ctx.fill()
            ctx.strokeStyle = "#2a8a1a"
            ctx.lineWidth = 1.5
            ctx.stroke()
        }
        if (same(id, "pepperoni")) {
            SkinArt.ell(ctx, 0.0, 0.0, 13.0, 13.0, SkinArt.rad(ctx, -3.0, -3.0, 14.0, arr(arr(0.0, "#e8443a"), arr(1.0, "#a01818"))), "#6a0a0a", 2.0)
            SkinArt.ell(ctx, -4.0, -3.0, 2.5, 2.0, "#ffb0a0", null)
            SkinArt.ell(ctx, 5.0, 4.0, 2.0, 2.0, "#ffb0a0", null)
        }
        if (same(id, "mushroom")) {
            ctx.beginPath()
            ctx.arc(0.0, 0.0, 13.0, PI, 0.0)
            ctx.closePath()
            ctx.fillStyle = "#c8a07a"
            ctx.fill()
            ctx.strokeStyle = "#6a4a2a"
            ctx.lineWidth = 2.0
            ctx.stroke()
            ctx.fillStyle = "#f0e0c8"
            ctx.fillRect(-4.0, 0.0, 8.0, 11.0)
            ctx.strokeRect(-4.0, 0.0, 8.0, 11.0)
        }
        if (same(id, "olive")) {
            SkinArt.ell(ctx, 0.0, 0.0, 12.0, 10.0, "#2a2a2a", "#000", 2.0)
            SkinArt.ell(ctx, 0.0, 0.0, 4.0, 3.5, "#c8402a", null)
            SkinArt.ell(ctx, -5.0, -4.0, 3.0, 2.0, "rgba(255,255,255,.5)", null)
        }
        if (same(id, "salsa")) {
            SkinArt.ell(ctx, 0.0, 0.0, 13.0, 11.0, "#e0301a", "#8a1a0a", 2.0)
            for (_t192 in arr(arr(-5.0, -3.0), arr(4.0, 2.0), arr(-1.0, 5.0))) {
                val _t193 = (_t192 as Arr)
                val a: Double = _t193.d(0)
                val b: Double = _t193.d(1)
                SkinArt.ell(ctx, a, b, 2.5, 2.0, "#ffe0a0", null)
            }
            ctx.fillStyle = "#3a9a3a"
            ctx.fillRect(3.0, -6.0, 4.0, 3.0)
        }
        if (same(id, "guac")) {
            SkinArt.ell(ctx, 0.0, 0.0, 13.0, 11.0, SkinArt.rad(ctx, -3.0, -3.0, 14.0, arr(arr(0.0, "#b8f070"), arr(1.0, "#5aa02a"))), "#2a6a1a", 2.0)
            SkinArt.ell(ctx, 3.0, 2.0, 2.0, 2.0, "#2a6a1a", null)
        }
        if (same(id, "sourcream")) {
            ctx.beginPath()
            ctx.moveTo(-13.0, 8.0)
            ctx.quadraticCurveTo(-12.0, -6.0, 0.0, -13.0)
            ctx.quadraticCurveTo(12.0, -6.0, 13.0, 8.0)
            ctx.closePath()
            ctx.fillStyle = "#ffffff"
            ctx.fill()
            ctx.strokeStyle = "#9aa8b6"
            ctx.lineWidth = 2.0
            ctx.stroke()
        }
        if (same(id, "egg")) {
            SkinArt.ell(ctx, 0.0, 0.0, 13.0, 11.0, "#fffaf0", "#8a7a60", 2.0)
            SkinArt.ell(ctx, 0.0, 0.0, 6.5, 6.0, SkinArt.rad(ctx, 0.0, 0.0, 7.0, arr(arr(0.0, "#ffd23a"), arr(1.0, "#ff8a00"))), null)
        }
        if (same(id, "nori")) {
            ctx.fillStyle = "#1f3a2a"
            ctx.fillRect(-9.0, -13.0, 18.0, 26.0)
            ctx.strokeStyle = "#0a1a10"
            ctx.lineWidth = 2.0
            ctx.strokeRect(-9.0, -13.0, 18.0, 26.0)
            ctx.strokeStyle = "#3a6a4a"
            ctx.beginPath()
            ctx.moveTo(-5.0, -8.0)
            ctx.lineTo(-5.0, 8.0)
            ctx.stroke()
        }
        if (same(id, "pork")) {
            SkinArt.ell(ctx, 0.0, 0.0, 13.0, 11.0, "#f2c8a0", "#8a4a2a", 2.0)
            SkinArt.ell(ctx, 0.0, 0.0, 8.0, 6.5, "#e8a080", null)
            SkinArt.ell(ctx, 0.0, 0.0, 3.5, 3.0, "#f8e0d0", null)
        }
        if ((same(id, "ketchup") || same(id, "mustard"))) {
            val col: String = (if (same(id, "ketchup")) "#d8201a" else "#ffd21a")
            Art.rr(ctx, -8.0, -12.0, 16.0, 24.0, 5.0)
            ctx.fillStyle = col
            ctx.fill()
            ctx.lineWidth = 2.0
            ctx.strokeStyle = "rgba(0,0,0,.4)"
            ctx.stroke()
            ctx.fillStyle = "#fff"
            ctx.fillRect(-3.0, -18.0, 6.0, 7.0)
        }
        if (same(id, "onion")) {
            SkinArt.ell(ctx, 0.0, 0.0, 12.0, 10.0, "#fff4e8", "#a888c8", 2.0)
            SkinArt.ell(ctx, 0.0, 0.0, 7.0, 6.0, null, "#a888c8", 1.5)
            SkinArt.ell(ctx, 0.0, 0.0, 3.0, 2.5, null, "#a888c8", 1.2)
        }
        if (same(id, "chocolate")) {
            Art.rr(ctx, -11.0, -9.0, 22.0, 18.0, 3.0)
            ctx.fillStyle = "#6a3a1a"
            ctx.fill()
            ctx.strokeStyle = "#3a1a08"
            ctx.lineWidth = 2.0
            ctx.stroke()
            ctx.beginPath()
            ctx.moveTo(0.0, -9.0)
            ctx.lineTo(0.0, 9.0)
            ctx.moveTo(-11.0, 0.0)
            ctx.lineTo(11.0, 0.0)
            ctx.stroke()
        }
        if (same(id, "pinkglaze")) {
            SkinArt.ell(ctx, 0.0, 2.0, 13.0, 9.0, "#ff8ac8", "#c8408a", 2.0)
            SkinArt.ell(ctx, -4.0, -1.0, 4.0, 2.0, "rgba(255,255,255,.6)", null)
        }
        if (same(id, "sprinkles")) {
            val cols: Arr = arr("#ff3b6b", "#22c4ff", "#ffe14d", "#39d97a")
            for (_i in 0 until 8) {
                val i = _i.toDouble()
                ctx.save()
                ctx.translate((-8.0 + ((i % 4.0) * 5.5)), (-4.0 + (floor((i / 4.0)) * 8.0)))
                ctx.rotate(i)
                ctx.fillStyle = (cols[(i % 4.0)] as String?)
                ctx.fillRect(-4.0, -1.5, 8.0, 3.0)
                ctx.restore()
            }
        }
        if (same(id, "salmon")) {
            SkinArt.ell(ctx, 0.0, 0.0, 13.0, 8.0, "#ff8a5a", "#c8502a", 2.0)
            ctx.strokeStyle = "#ffd0b0"
            ctx.lineWidth = 1.5
            for (_k in arr(-5.0, 0.0, 5.0)) {
                val k = num(_k)
                ctx.beginPath()
                ctx.moveTo((k - 2.0), -6.0)
                ctx.lineTo((k + 2.0), 6.0)
                ctx.stroke()
            }
        }
        if (same(id, "avocado")) {
            SkinArt.ell(ctx, 0.0, 0.0, 10.0, 13.0, "#c8e87a", "#3a6a1a", 2.0)
            SkinArt.ell(ctx, 0.0, 3.0, 5.0, 5.0, "#8a5a2a", null)
        }
        if (same(id, "roe")) {
            for (_i in 0 until 7) {
                val i = _i.toDouble()
                Art.circle(ctx, (-7.0 + ((i % 4.0) * 4.5)), (-3.0 + (floor((i / 4.0)) * 6.0)), 3.0, "#ff5a1a", "#b8300a", 1.0)
            }
        }
        if (same(id, "tomato")) {
            SkinArt.ell(ctx, 0.0, 0.0, 13.0, 13.0, SkinArt.rad(ctx, 0.0, 0.0, 14.0, arr(arr(0.0, "#ff7a6a"), arr(1.0, "#d42a1c"))), "#8a1a10", 2.0)
            SkinArt.ell(ctx, -4.0, 0.0, 3.0, 4.0, "#ffd0c0", null)
            SkinArt.ell(ctx, 4.0, 0.0, 3.0, 4.0, "#ffd0c0", null)
        }
        ctx.restore()
    }

    fun Art_noodles(ctx: Ctx, x: Double, y: Double?, r: Double, soggy: Boolean) {
        ctx.save()
        ctx.lineWidth = 3.2
        ctx.lineCap = "round"
        for (_k in 0 until 4) {
            val k = _k.toDouble()
            ctx.strokeStyle = (if (soggy) "#d9cfa0" else (if (truthy((k % 2.0))) "#ffe07a" else "#ffd04a"))
            ctx.beginPath()
            for (_i in 0 .. 12) {
                val i = _i.toDouble()
                val px: Double = ((x - r) + (((2.0 * r) * i) / 12.0))
                val py: Double = (((num(y) - 7.0) + (k * 5.0)) + (sin(((i * 1.4) + k)) * 4.0))
                if (truthy(i)) {
                    ctx.lineTo(px, py)
                } else {
                    ctx.moveTo(px, py)
                }
            }
            ctx.stroke()
        }
        ctx.restore()
    }

    fun Art_person(ctx: Ctx, x: Double, y: Double, look: Obj, mood: String, t: Double) {
        ctx.save()
        ctx.translate(x, y)
        SkinArt.ell(ctx, 0.0, 94.0, 46.0, 10.0, "rgba(0,0,0,.18)", null)
        Art.rr(ctx, -42.0, 26.0, 84.0, 72.0, 28.0)
        ctx.fillStyle = SkinArt.lin(ctx, -42.0, 0.0, 42.0, 0.0, arr(arr(0.0, (look["shirt"] as String?)), arr(0.4, Art.lerpColor((look["shirt"] as String?), "#ffffff", 0.3)), arr(1.0, Art.lerpColor((look["shirt"] as String?), "#000000", 0.25))))
        ctx.fill()
        ctx.lineWidth = 2.5
        ctx.strokeStyle = SkinArt.OUT
        ctx.stroke()
        ctx.beginPath()
        ctx.arc(0.0, -10.0, 40.0, 0.0, (PI * 2.0))
        ctx.fillStyle = SkinArt.rad(ctx, 0.0, -10.0, 44.0, arr(arr(0.0, Art.lerpColor((look["skin"] as String?), "#ffffff", 0.25)), arr(1.0, Art.lerpColor((look["skin"] as String?), "#000000", 0.18))), -12.0, -14.0)
        ctx.fill()
        ctx.stroke()
        ctx.fillStyle = (look["hair"] as String?)
        ctx.beginPath()
        ctx.arc(0.0, -14.0, 41.0, (PI * 1.05), (PI * 1.95))
        ctx.closePath()
        ctx.fill()
        ctx.stroke()
        SkinArt.shine(ctx, -12.0, -36.0, 12.0, 5.0, 0.25)
        if (truthy((look["cap"] as String?))) {
            SkinArt.ell(ctx, 0.0, -40.0, 56.0, 12.0, SkinArt.lin(ctx, 0.0, -52.0, 0.0, -28.0, arr(arr(0.0, "#fff3c4"), arr(1.0, "#e6c070"))), SkinArt.OUT)
            ctx.beginPath()
            ctx.ellipse(0.0, -44.0, 30.0, 24.0, 0.0, PI, 0.0)
            ctx.fillStyle = "#ffe8a0"
            ctx.fill()
            ctx.stroke()
            ctx.fillStyle = (look["cap"] as String?)!!
            ctx.fillRect(-30.0, -50.0, 60.0, 7.0)
        }
        val eyeY: Double = -6.0
        if ((mood == "happy")) {
            ctx.lineWidth = 3.5
            ctx.strokeStyle = "#2a1408"
            for (_ex in arr(-14.0, 14.0)) {
                val ex = num(_ex)
                ctx.beginPath()
                ctx.arc(ex, (eyeY + 3.0), 6.0, (PI * 1.1), (PI * 1.9))
                ctx.stroke()
            }
        } else {
            for (_ex in arr(-14.0, 14.0)) {
                val ex = num(_ex)
                SkinArt.ell(ctx, ex, eyeY, 5.5, 6.5, "#2a1408", null)
                SkinArt.ell(ctx, (ex + 1.5), (eyeY - 2.0), 1.8, 1.8, "#fff", null)
            }
            if ((mood == "angry")) {
                ctx.lineWidth = 3.5
                ctx.strokeStyle = "#2a1408"
                ctx.beginPath()
                ctx.moveTo(-22.0, -20.0)
                ctx.lineTo(-8.0, -14.0)
                ctx.moveTo(22.0, -20.0)
                ctx.lineTo(8.0, -14.0)
                ctx.stroke()
            }
        }
        for (_cx in arr(-26.0, 26.0)) {
            val cx = num(_cx)
            SkinArt.ell(ctx, cx, 6.0, 7.0, 4.0, "rgba(255,110,110,.35)", null)
        }
        ctx.lineWidth = 3.5
        ctx.strokeStyle = "#2a1408"
        ctx.beginPath()
        if ((mood == "happy")) {
            ctx.arc(0.0, 8.0, 11.0, (0.15 * PI), (0.85 * PI))
            ctx.fillStyle = "#c0392b"
            ctx.fill()
        } else if ((mood == "ok")) {
            ctx.arc(0.0, 6.0, 8.0, (0.25 * PI), (0.75 * PI))
        } else {
            ctx.arc(0.0, 22.0, 9.0, (1.2 * PI), (1.8 * PI))
        }
        ctx.stroke()
        if (((mood == "angry") && (sin((t * 12.0)) > 0.0))) {
            Sprites.Art_text(ctx, "💢", 34.0, -44.0, 26.0, "#ff3b3b")
        }
        ctx.restore()
    }

    fun palm(ctx: Ctx, x: Double, y: Double, h: Double, lean: Double, t: Double) {
        ctx.save()
        ctx.translate(x, y)
        ctx.strokeStyle = "#9a6a3a"
        ctx.lineWidth = 9.0
        ctx.lineCap = "round"
        ctx.beginPath()
        ctx.moveTo(0.0, 0.0)
        ctx.quadraticCurveTo((lean * 0.4), ((-h) * 0.6), lean, (-h))
        ctx.stroke()
        ctx.translate(lean, (-h))
        val sway: Double = (sin(((t * 0.8) + x)) * 0.05)
        for (_i in 0 until 7) {
            val i = _i.toDouble()
            val a: Double = ((((-PI) / 2.0) + ((i - 3.0) * 0.5)) + sway)
            ctx.save()
            ctx.rotate((a + (PI / 2.0)))
            ctx.fillStyle = (if (truthy((i % 2.0))) "#2f9a3a" else "#3fbf4a")
            ctx.beginPath()
            ctx.moveTo(0.0, 0.0)
            ctx.quadraticCurveTo(22.0, -24.0, 6.0, -58.0)
            ctx.quadraticCurveTo(-10.0, -26.0, 0.0, 0.0)
            ctx.fill()
            ctx.restore()
        }
        ctx.restore()
    }

    fun umbrella(ctx: Ctx, x: Double, y: Double, r: Double, c1: String, c2: String) {
        ctx.strokeStyle = "#ddd"
        ctx.lineWidth = 3.0
        ctx.beginPath()
        ctx.moveTo(x, y)
        ctx.lineTo(x, (y + (r * 1.4)))
        ctx.stroke()
        for (_i in 0 until 6) {
            val i = _i.toDouble()
            ctx.beginPath()
            ctx.moveTo(x, y)
            ctx.arc(x, (y + (r * 0.35)), r, (PI + ((i * PI) / 6.0)), (PI + (((i + 1.0) * PI) / 6.0)))
            ctx.closePath()
            ctx.fillStyle = (if (truthy((i % 2.0))) c1 else c2)
            ctx.fill()
        }
    }

    fun Art_beach(ctx: Ctx, t: Double, bottom: Double, fever: Boolean) {
        val W: Double = CONFIG.W
        ctx.fillStyle = SkinArt.lin(ctx, 0.0, 0.0, 0.0, (bottom * 0.45), arr(arr(0.0, (if (fever) "#ff8ac8" else "#3fb6ff")), arr(1.0, (if (fever) "#ffd0e8" else "#bfeaff"))))
        ctx.fillRect(0.0, 0.0, W, (bottom * 0.45))
        for (_t194 in arr(arr(90.0, 120.0, 1.0), arr(400.0, 90.0, 0.8), arr(260.0, 150.0, 0.6))) {
            val _t195 = (_t194 as Arr)
            val cx: Double = _t195.d(0)
            val cy: Double = _t195.d(1)
            val s: Double = _t195.d(2)
            val dx: Double = (((cx + ((t * 6.0) * s)) % (W + 160.0)) - 80.0)
            for (_t196 in arr(arr(-30.0, 0.0, 22.0), arr(0.0, -12.0, 28.0), arr(30.0, 0.0, 22.0))) {
                val _t197 = (_t196 as Arr)
                val ox: Double = _t197.d(0)
                val oy: Double = _t197.d(1)
                val r: Double = _t197.d(2)
                SkinArt.ell(ctx, (dx + (ox * s)), (cy + (oy * s)), (r * s), ((r * s) * 0.85), "rgba(255,255,255,.95)", null)
            }
        }
        ctx.fillStyle = "#5fbf6a"
        ctx.beginPath()
        ctx.moveTo(0.0, (bottom * 0.45))
        run {
            var x: Double = 0.0
            while ((x <= W)) {
                ctx.lineTo(x, (((bottom * 0.45) - 18.0) - (sin((x * 0.012)) * 18.0)))
                x += 30.0
            }
        }
        ctx.lineTo(W, (bottom * 0.45))
        ctx.fill()
        ctx.fillStyle = SkinArt.lin(ctx, 0.0, (bottom * 0.45), 0.0, (bottom * 0.62), arr(arr(0.0, "#18b4d8"), arr(1.0, "#7fe3e8")))
        ctx.fillRect(0.0, (bottom * 0.45), W, (bottom * 0.17))
        ctx.strokeStyle = "rgba(255,255,255,.7)"
        ctx.lineWidth = 2.0
        for (_i in 0 until 9) {
            val i = _i.toDouble()
            val sx: Double = (((i * 67.0) + (t * 12.0)) % W)
            val sy: Double = ((bottom * 0.48) + ((i % 3.0) * 12.0))
            ctx.beginPath()
            ctx.moveTo(sx, sy)
            ctx.lineTo((sx + 18.0), sy)
            ctx.stroke()
        }
        ctx.fillStyle = SkinArt.lin(ctx, 0.0, (bottom * 0.62), 0.0, bottom, arr(arr(0.0, "#ffe9b0"), arr(1.0, "#f2cf86")))
        ctx.fillRect(0.0, (bottom * 0.62), W, (bottom * 0.38))
        ctx.fillStyle = "rgba(255,255,255,.55)"
        ctx.beginPath()
        ctx.moveTo(0.0, (bottom * 0.62))
        run {
            var x: Double = 0.0
            while ((x <= W)) {
                ctx.lineTo(x, (((bottom * 0.62) + 4.0) + (sin(((x * 0.05) + (t * 1.5))) * 3.0)))
                x += 20.0
            }
        }
        ctx.lineTo(W, (bottom * 0.62))
        ctx.fill()
        SkinArt.umbrella(ctx, 110.0, (bottom * 0.6), 30.0, "#ff5a4a", "#ffffff")
        SkinArt.umbrella(ctx, 360.0, (bottom * 0.58), 26.0, "#2fa8ff", "#ffffff")
        SkinArt.palm(ctx, 22.0, (bottom * 0.98), (bottom * 0.62), 30.0, t)
        SkinArt.palm(ctx, (W - 18.0), (bottom * 0.98), (bottom * 0.7), -36.0, t)
        if ((W > 700.0)) {
            SkinArt.umbrella(ctx, 620.0, (bottom * 0.6), 28.0, "#ffd23f", "#ffffff")
            SkinArt.umbrella(ctx, 860.0, (bottom * 0.62), 24.0, "#3fbf4a", "#ffffff")
        }
    }

    fun Art_plate(ctx: Ctx, x: Double, y: Double, highlight: Any?) {
        SkinArt.ell(ctx, x, (y + 4.0), 54.0, 17.0, "rgba(0,0,0,.2)", null)
        SkinArt.ell(ctx, x, y, 54.0, 17.0, SkinArt.lin(ctx, 0.0, (y - 17.0), 0.0, (y + 17.0), arr(arr(0.0, "#ffffff"), arr(1.0, "#d6e2ee"))), (if (truthy(highlight)) (highlight as String) else "#2f7fd8"), (if (truthy(highlight)) 4.0 else 3.0))
        SkinArt.ell(ctx, x, (y - 1.0), 38.0, 11.0, SkinArt.lin(ctx, 0.0, (y - 11.0), 0.0, (y + 11.0), arr(arr(0.0, "#e8f0f8"), arr(1.0, "#ffffff"))), null)
    }

    fun theme(): Obj {
        return ((SkinArt.THEMES[str(CONFIG.THEME)] as Obj?) ?: SkinArt.THEMES.o("steel"))
    }

    fun Art_tray2(ctx: Ctx, x: Any?, y: Double?, w: Any?, h: Double?, label: Any?, color: Any?) {
        val T: Obj = SkinArt.theme()
        val fh: Double = 18.0
        val top: Double = (num(h) - fh)
        ctx.save()
        ctx.fillStyle = "rgba(0,0,0,.22)"
        ctx.filter = "blur(6px)"
        ctx.beginPath()
        ctx.ellipse((num(x) + (num(w) / 2.0)), ((num(y) + num(h)) + 2.0), (num(w) / 2.0), 8.0, 0.0, 0.0, 7.0)
        ctx.fill()
        ctx.restore()
        Art.rr(ctx, x, (num(y) + 10.0), w, (num(h) - 10.0), 16.0)
        ctx.fillStyle = SkinArt.lin(ctx, 0.0, (num(y) + top), 0.0, (num(y) + num(h)), arr(arr(0.0, T.a("front").s(0)), arr(1.0, T.a("front").s(1))))
        ctx.fill()
        ctx.lineWidth = 2.5
        ctx.strokeStyle = T.s("edge")
        ctx.stroke()
        if (same(CONFIG.THEME, "tile")) {
            run {
                var tx: Double = (num(x) + 8.0)
                while ((tx < ((num(x) + num(w)) - 14.0))) {
                    run body@{
                        Art.rr(ctx, tx, ((num(y) + top) + 3.0), 15.0, 12.0, 2.0)
                        ctx.fillStyle = (if (truthy((((tx / 18.0).toInt() or 0.0.toInt()).toDouble() % 2.0))) "#f4f0e6" else "#ffd23a")
                        ctx.fill()
                        ctx.fillStyle = "#1f5aa8"
                        ctx.beginPath()
                        ctx.arc((tx + 7.5), ((num(y) + top) + 9.0), 3.0, 0.0, 7.0)
                        ctx.fill()
                    }
                    tx += 18.0
                }
            }
        } else if (same(CONFIG.THEME, "stone")) {
            ctx.strokeStyle = "rgba(60,20,8,.5)"
            ctx.lineWidth = 1.5
            run {
                var bx: Double = (num(x) + 6.0)
                while ((bx < ((num(x) + num(w)) - 6.0))) {
                    run body@{
                        ctx.beginPath()
                        ctx.moveTo(bx, ((num(y) + top) + 2.0))
                        ctx.lineTo(bx, ((num(y) + num(h)) - 2.0))
                        ctx.stroke()
                    }
                    bx += 26.0
                }
            }
        } else {
            for (_hx in arr((num(x) + (num(w) * 0.25)), (num(x) + (num(w) * 0.75)))) {
                val hx = num(_hx)
                Art.rr(ctx, (hx - 18.0), ((num(y) + top) + 6.0), 36.0, 5.0, 2.5)
                ctx.fillStyle = T.s("trim")
                ctx.fill()
            }
        }
        Art.rr(ctx, x, y, w, top, 16.0)
        ctx.fillStyle = SkinArt.lin(ctx, 0.0, num(y), 0.0, (num(y) + top), arr(arr(0.0, T.a("top").s(0)), arr(1.0, T.a("top").s(1))))
        ctx.fill()
        ctx.lineWidth = 2.5
        ctx.strokeStyle = T.s("edge")
        ctx.stroke()
        Art.rr(ctx, (num(x) + 3.0), (num(y) + 2.0), (num(w) - 6.0), 6.0, 3.0)
        ctx.fillStyle = "rgba(255,255,255,.55)"
        ctx.fill()
        if (same(CONFIG.THEME, "wood")) {
            ctx.strokeStyle = "rgba(70,30,8,.25)"
            ctx.lineWidth = 1.5
            for (_i in 1 until 6) {
                val i = _i.toDouble()
                val gy: Double = ((num(y) + 6.0) + ((i * (top - 10.0)) / 6.0))
                ctx.beginPath()
                ctx.moveTo((num(x) + 6.0), gy)
                ctx.bezierCurveTo((num(x) + (num(w) * 0.3)), (gy + 3.0), (num(x) + (num(w) * 0.7)), (gy - 3.0), ((num(x) + num(w)) - 6.0), gy)
                ctx.stroke()
            }
        } else if (same(CONFIG.THEME, "stone")) {
            ctx.strokeStyle = "rgba(120,100,90,.25)"
            ctx.lineWidth = 1.2
            for (_i in 0 until 4) {
                val i = _i.toDouble()
                ctx.beginPath()
                ctx.moveTo(((num(x) + 20.0) + ((i * num(w)) / 4.0)), (num(y) + 4.0))
                ctx.quadraticCurveTo(((num(x) + 40.0) + ((i * num(w)) / 4.0)), (num(y) + (top / 2.0)), ((num(x) + 10.0) + ((i * num(w)) / 4.0)), ((num(y) + top) - 4.0))
                ctx.stroke()
            }
        }
        Art.rr(ctx, (num(x) + 8.0), (num(y) + 26.0), (num(w) - 16.0), (top - 32.0), 12.0)
        ctx.fillStyle = SkinArt.lin(ctx, 0.0, (num(y) + 26.0), 0.0, ((num(y) + top) - 6.0), arr(arr(0.0, T.a("well").s(0)), arr(1.0, T.a("well").s(1))))
        ctx.fill()
        ctx.save()
        Art.rr(ctx, (num(x) + 8.0), (num(y) + 26.0), (num(w) - 16.0), (top - 32.0), 12.0)
        ctx.clip()
        ctx.fillStyle = "rgba(0,0,0,.28)"
        ctx.fillRect(num(x), (num(y) + 26.0), num(w), 7.0)
        ctx.restore()
        ctx.font = "800 13px \"Trebuchet MS\", system-ui, sans-serif"
        val tw: Double = (ctx.measureText(label).width + 18.0)
        Art.rr(ctx, (num(x) + 10.0), (num(y) + 5.0), tw, 18.0, 9.0)
        ctx.fillStyle = color
        ctx.fill()
        ctx.lineWidth = 1.5
        ctx.strokeStyle = "rgba(0,0,0,.35)"
        ctx.stroke()
        Sprites.Art_text(ctx, label, ((num(x) + 10.0) + (tw / 2.0)), (num(y) + 14.5), 13.0, "#ffffff")
    }

    fun Art_counter2(ctx: Ctx, y: Double, h: Double) {
        val W: Double = CONFIG.W
        val th: Any? = CONFIG.THEME
        val c: Arr = ((obj("steel" to arr("#d8925a", "#a8602e"), "stone" to arr("#f4eee6", "#cfc4b6"), "tile" to arr("#f8e2b0", "#e0b870"), "wood" to arr("#9a5a2a", "#5a2e12"))[str(th)] as Arr?) ?: arr("#d8925a", "#a8602e"))
        ctx.fillStyle = SkinArt.lin(ctx, 0.0, y, 0.0, (y + h), arr(arr(0.0, c.s(0)), arr(1.0, c.s(1))))
        ctx.fillRect(0.0, y, W, h)
        ctx.strokeStyle = (if (same(th, "stone")) "rgba(130,110,100,.22)" else "rgba(60,25,5,.25)")
        ctx.lineWidth = 2.0
        for (_i in 1 until 5) {
            val i = _i.toDouble()
            ctx.beginPath()
            ctx.moveTo(0.0, (y + ((i * h) / 5.0)))
            ctx.bezierCurveTo((W * 0.3), ((y + ((i * h) / 5.0)) + 6.0), (W * 0.6), ((y + ((i * h) / 5.0)) - 6.0), W, (y + ((i * h) / 5.0)))
            ctx.stroke()
        }
        if (same(th, "tile")) {
            run {
                var x: Double = 0.0
                while ((x < W)) {
                    run body@{
                        ctx.fillStyle = (if (truthy(((x / 40.0) % 2.0))) "#1f5aa8" else "#e8402a")
                        ctx.fillRect(x, ((y + h) - 10.0), 40.0, 10.0)
                    }
                    x += 40.0
                }
            }
        }
        val lip: Arr = ((obj("steel" to arr("#ffffff", "#9aa6b4"), "stone" to arr("#ffffff", "#b8ab9a"), "tile" to arr("#ffd23a", "#c8901a"), "wood" to arr("#e8c27a", "#8a5a2a"))[str(th)] as Arr?) ?: arr("#ffffff", "#9aa6b4"))
        ctx.fillStyle = SkinArt.lin(ctx, 0.0, (y - 10.0), 0.0, (y + 6.0), arr(arr(0.0, lip.s(0)), arr(1.0, lip.s(1))))
        ctx.fillRect(0.0, (y - 8.0), W, 12.0)
        ctx.fillStyle = "rgba(0,0,0,.18)"
        ctx.fillRect(0.0, (y + 4.0), W, 5.0)
    }

    fun Art_floor(ctx: Ctx, y: Double) {
        val W: Double = CONFIG.W
        val H: Double = CONFIG.H
        val th: Any? = CONFIG.THEME
        if (same(th, "wood")) {
            ctx.fillStyle = SkinArt.lin(ctx, 0.0, y, 0.0, H, arr(arr(0.0, "#7a4a26"), arr(1.0, "#4a2a14")))
            ctx.fillRect(0.0, y, W, (H - y))
            ctx.strokeStyle = "rgba(0,0,0,.3)"
            ctx.lineWidth = 2.0
            run {
                var yy: Double = y
                while ((yy < H)) {
                    run body@{
                        ctx.beginPath()
                        ctx.moveTo(0.0, yy)
                        ctx.lineTo(W, yy)
                        ctx.stroke()
                        run {
                            var xx: Double = (((yy / 22.0) % 2.0) * 60.0)
                            while ((xx < W)) {
                                run body@{
                                    ctx.beginPath()
                                    ctx.moveTo(xx, yy)
                                    ctx.lineTo(xx, (yy + 22.0))
                                    ctx.stroke()
                                }
                                xx += 120.0
                            }
                        }
                    }
                    yy += 22.0
                }
            }
        } else if (same(th, "stone")) {
            run {
                var yy: Double = y
                var r: Double = 0.0
                while ((yy < H)) {
                    run {
                        var xx: Double = ((-(r % 2.0)) * 40.0)
                        while ((xx < W)) {
                            run body@{
                                ctx.fillStyle = (if (truthy((((xx / 80.0) + r) % 2.0))) "#c87a52" else "#b0623e")
                                ctx.fillRect(xx, yy, 80.0, 40.0)
                                ctx.strokeStyle = "#7a3a1e"
                                ctx.lineWidth = 2.0
                                ctx.strokeRect(xx, yy, 80.0, 40.0)
                            }
                            xx += 80.0
                        }
                    }
                    yy += 40.0
                    r += 1.0
                }
            }
        } else if (same(th, "tile")) {
            run {
                var yy: Double = y
                var r: Double = 0.0
                while ((yy < H)) {
                    run {
                        var xx: Double = 0.0
                        var c: Double = 0.0
                        while ((xx < W)) {
                            run body@{
                                ctx.fillStyle = (if (truthy(((r + c) % 2.0))) "#f4f0e6" else "#3a7ac8")
                                ctx.fillRect(xx, yy, 36.0, 36.0)
                                ctx.fillStyle = (if (truthy(((r + c) % 2.0))) "#e8402a" else "#ffd23a")
                                ctx.beginPath()
                                ctx.arc((xx + 18.0), (yy + 18.0), 5.0, 0.0, 7.0)
                                ctx.fill()
                            }
                            xx += 36.0
                            c += 1.0
                        }
                    }
                    yy += 36.0
                    r += 1.0
                }
            }
        } else {
            ctx.fillStyle = SkinArt.lin(ctx, 0.0, y, 0.0, H, arr(arr(0.0, "#cfe6f0"), arr(1.0, "#9cc4d4")))
            ctx.fillRect(0.0, y, W, (H - y))
            ctx.strokeStyle = "rgba(255,255,255,.6)"
            ctx.lineWidth = 2.0
            run {
                var yy: Double = y
                while ((yy < H)) {
                    run body@{
                        ctx.beginPath()
                        ctx.moveTo(0.0, yy)
                        ctx.lineTo(W, yy)
                        ctx.stroke()
                    }
                    yy += 32.0
                }
            }
            run {
                var x: Double = 0.0
                while ((x < W)) {
                    run body@{
                        ctx.beginPath()
                        ctx.moveTo(x, y)
                        ctx.lineTo(x, H)
                        ctx.stroke()
                    }
                    x += 32.0
                }
            }
        }
        ctx.fillStyle = SkinArt.lin(ctx, 0.0, y, 0.0, (y + 30.0), arr(arr(0.0, "rgba(0,0,0,.35)"), arr(1.0, "rgba(0,0,0,0)")))
        ctx.fillRect(0.0, y, W, 30.0)
    }

    fun ell2(ctx: Ctx, x: Double, y: Double, rx: Double, ry: Double, fill: Any?, stroke: String?, lw: Double = 2.5) {
        ctx.beginPath()
        ctx.ellipse(x, y, rx, ry, 0.0, 0.0, (PI * 2.0))
        if (truthy(fill)) {
            ctx.fillStyle = fill
            ctx.fill()
        }
        if (truthy(stroke)) {
            ctx.lineWidth = lw
            ctx.strokeStyle = stroke!!
            ctx.stroke()
        }
    }

    fun shine2(ctx: Ctx, x: Double, y: Double, rx: Double, ry: Double, a: Double = 0.5) {
        SkinArt.ell2(ctx, x, y, rx, ry, "rgba(255,255,255,${str(a)})", null)
    }

    fun garnish(ctx: Ctx, o: Obj, id: String, spots: Arr, s: Double = 0.55) {
        if (((o["burnt"] as Boolean?) == true)) {
            return
        }
        ((o["tops"] as Arr?) ?: (SkinArt.DEFAULT[id] as Arr?))!!.forEach { _tp, _k ->
            val tp = _tp
            val k = num(_k)
            val _t198 = (spots[(k % spots.len)] as Arr?)!!
            val x: Double = _t198.d(0)
            val y: Double = _t198.d(1)
            Sprites.Art_topping(ctx, tp, x, y, s)
        }
    }

    fun cookCol(o: Obj, raw: String, done: String): String {
        return (if (((o["burnt"] as Boolean?) == true)) "#2a1a10" else Art.lerpColor(raw, done, ((o["cook"] as Double?) ?: 1.0)))
    }

    fun bowl(ctx: Ctx, c1: String, c2: String, c3: String) {
        ctx.beginPath()
        ctx.moveTo(-45.0, -4.0)
        ctx.lineTo(45.0, -4.0)
        ctx.quadraticCurveTo(42.0, 34.0, 0.0, 34.0)
        ctx.quadraticCurveTo(-42.0, 34.0, -45.0, -4.0)
        ctx.fillStyle = SkinArt.lin(ctx, -45.0, 0.0, 45.0, 0.0, arr(arr(0.0, c1), arr(0.35, c2), arr(1.0, c3)))
        ctx.fill()
        ctx.lineWidth = 2.5
        ctx.strokeStyle = "rgba(0,0,0,.45)"
        ctx.stroke()
        SkinArt.shine2(ctx, -26.0, 6.0, 8.0, 4.0)
    }

    fun Art_food2(ctx: Ctx, id: Any?, x: Double, y: Double?, s: Double = 1.0, opts: Obj = obj()) {
        if (!(((SkinArt.F[str(id)] as ((Ctx, Obj) -> Unit)?) != null))) {
            SkinArt.Art_food(ctx, id, x, y, s, opts)
            return
        }
        ctx.save()
        ctx.translate(x, num(y))
        ctx.scale(s, s)
        ctx.lineJoin = "round"
        (SkinArt.F[str(id)] as ((Ctx, Obj) -> Unit)?)!!(ctx, opts)
        ctx.restore()
    }

    fun Art_topping2(ctx: Ctx, id: Any?, x: Double, y: Double, s: Double = 1.0) {
        val ic: Arr? = (SkinArt.ICON[str(id)] as Arr?)
        if (!(ic != null)) {
            SkinArt.Art_topping(ctx, id, x, y, s)
            return
        }
        val _t199 = ic!!
        val shape: String = _t199.s(0)
        val a: String = _t199.s(1)
        val b: String = _t199.s(2)
        ctx.save()
        ctx.translate(x, y)
        ctx.scale(s, s)
        ctx.lineJoin = "round"
        ctx.lineCap = "round"
        when (shape) {
            "berry" -> {
                ctx.beginPath()
                ctx.moveTo(0.0, 13.0)
                ctx.quadraticCurveTo(-14.0, 0.0, -9.0, -8.0)
                ctx.quadraticCurveTo(0.0, -12.0, 9.0, -8.0)
                ctx.quadraticCurveTo(14.0, 0.0, 0.0, 13.0)
                ctx.fillStyle = a
                ctx.fill()
                ctx.lineWidth = 2.0
                ctx.strokeStyle = "#7a0a0a"
                ctx.stroke()
                ctx.fillStyle = b
                for (_t200 in arr(arr(-4.0, -2.0), arr(4.0, 0.0), arr(0.0, 5.0), arr(-2.0, -6.0), arr(5.0, -6.0))) {
                    val _t201 = (_t200 as Arr)
                    val px: Double = _t201.d(0)
                    val py: Double = _t201.d(1)
                    ctx.fillRect(px, py, 2.0, 2.0)
                }
                ctx.fillStyle = "#3a9a3a"
                ctx.fillRect(-5.0, -13.0, 10.0, 4.0)
            }
            "slice" -> {
                SkinArt.ell2(ctx, 0.0, 0.0, 12.0, 12.0, b, "rgba(0,0,0,.35)", 2.0)
                SkinArt.ell2(ctx, 0.0, 0.0, 9.0, 9.0, a, null)
                ctx.strokeStyle = b
                ctx.lineWidth = 1.5
                for (_i in 0 until 6) {
                    val i = _i.toDouble()
                    ctx.beginPath()
                    ctx.moveTo(0.0, 0.0)
                    ctx.lineTo((cos(i) * 8.0), (sin(i) * 8.0))
                    ctx.stroke()
                }
            }
            "drizzle" -> {
                ctx.strokeStyle = a
                ctx.lineWidth = 5.0
                ctx.beginPath()
                for (_i in 0 .. 6) {
                    val i = _i.toDouble()
                    ctx.lineTo((-13.0 + (i * 4.3)), (if (truthy((i % 2.0))) -7.0 else 7.0))
                }
                ctx.stroke()
                ctx.strokeStyle = "rgba(255,255,255,.3)"
                ctx.lineWidth = 1.5
                ctx.stroke()
            }
            "dots" -> {
                for (_t202 in arr(arr(-6.0, -4.0), arr(5.0, -5.0), arr(0.0, 4.0), arr(-7.0, 6.0), arr(7.0, 5.0))) {
                    val _t203 = (_t202 as Arr)
                    val px: Double = _t203.d(0)
                    val py: Double = _t203.d(1)
                    SkinArt.ell2(ctx, px, py, 5.0, 5.0, a, b, 1.5)
                }
            }
            "swirl" -> {
                SkinArt.ell2(ctx, 0.0, 6.0, 13.0, 6.0, a, b, 2.0)
                SkinArt.ell2(ctx, 0.0, 0.0, 10.0, 5.0, a, b, 2.0)
                SkinArt.ell2(ctx, 0.0, -6.0, 6.0, 4.0, a, b, 2.0)
            }
            "pepper" -> {
                ctx.beginPath()
                ctx.moveTo(-12.0, -6.0)
                ctx.quadraticCurveTo(6.0, -10.0, 12.0, 10.0)
                ctx.quadraticCurveTo(-2.0, 2.0, -12.0, 2.0)
                ctx.closePath()
                ctx.fillStyle = a
                ctx.fill()
                ctx.lineWidth = 1.5
                ctx.strokeStyle = "#7a0a0a"
                ctx.stroke()
                ctx.fillStyle = b
                ctx.fillRect(-15.0, -7.0, 5.0, 5.0)
            }
            "drop" -> {
                ctx.beginPath()
                ctx.moveTo(0.0, -13.0)
                ctx.quadraticCurveTo(12.0, 4.0, 0.0, 12.0)
                ctx.quadraticCurveTo(-12.0, 4.0, 0.0, -13.0)
                ctx.fillStyle = a
                ctx.fill()
                ctx.lineWidth = 1.5
                ctx.strokeStyle = b
                ctx.stroke()
                SkinArt.ell2(ctx, -3.0, 2.0, 2.5, 4.0, "rgba(255,255,255,.4)", null)
            }
            "rings" -> {
                for (_t204 in arr(arr(-6.0, -3.0), arr(6.0, -3.0), arr(0.0, 6.0))) {
                    val _t205 = (_t204 as Arr)
                    val px: Double = _t205.d(0)
                    val py: Double = _t205.d(1)
                    SkinArt.ell2(ctx, px, py, 6.0, 5.0, null, b, 2.5)
                    SkinArt.ell2(ctx, px, py, 3.0, 2.5, a, null)
                }
            }
            "leaf" -> {
                for (_r in arr(-0.6, 0.6)) {
                    val r = num(_r)
                    ctx.save()
                    ctx.rotate(r)
                    ctx.beginPath()
                    ctx.moveTo(0.0, 12.0)
                    ctx.quadraticCurveTo(-9.0, 0.0, 0.0, -13.0)
                    ctx.quadraticCurveTo(9.0, 0.0, 0.0, 12.0)
                    ctx.fillStyle = a
                    ctx.fill()
                    ctx.strokeStyle = b
                    ctx.lineWidth = 1.5
                    ctx.stroke()
                    ctx.restore()
                }
            }
            "strip" -> {
                for (_dy in arr(-5.0, 4.0)) {
                    val dy = num(_dy)
                    Art.rr(ctx, -12.0, (dy - 3.0), 24.0, 7.0, 3.0)
                    ctx.fillStyle = a
                    ctx.fill()
                    ctx.strokeStyle = b
                    ctx.lineWidth = 1.5
                    ctx.stroke()
                }
            }
            "flat" -> {
                SkinArt.ell2(ctx, 0.0, 0.0, 13.0, 9.0, a, b, 2.0)
                for (_t206 in arr(arr(-5.0, -2.0), arr(4.0, 2.0), arr(0.0, -4.0))) {
                    val _t207 = (_t206 as Arr)
                    val px: Double = _t207.d(0)
                    val py: Double = _t207.d(1)
                    SkinArt.ell2(ctx, px, py, 2.5, 1.8, b, null)
                }
            }
            "shred" -> {
                ctx.strokeStyle = a
                ctx.lineWidth = 3.0
                for (_i in 0 until 6) {
                    val i = _i.toDouble()
                    ctx.beginPath()
                    ctx.moveTo((-10.0 + (i * 3.0)), -8.0)
                    ctx.lineTo((-6.0 + (i * 3.0)), 8.0)
                    ctx.stroke()
                }
                ctx.strokeStyle = b
                ctx.lineWidth = 2.0
                ctx.beginPath()
                ctx.moveTo(-8.0, 4.0)
                ctx.lineTo(8.0, -4.0)
                ctx.stroke()
            }
            "shrimp" -> {
                ctx.strokeStyle = a
                ctx.lineWidth = 7.0
                ctx.beginPath()
                ctx.arc(0.0, 0.0, 8.0, (PI * 0.2), (PI * 1.6))
                ctx.stroke()
                ctx.strokeStyle = b
                ctx.lineWidth = 1.5
                ctx.stroke()
            }
            "shell" -> {
                SkinArt.ell2(ctx, 0.0, 0.0, 7.0, 13.0, a, "#000", 1.5)
                SkinArt.ell2(ctx, 2.0, 0.0, 3.0, 8.0, b, null)
            }
            "cherry" -> {
                ctx.strokeStyle = b
                ctx.lineWidth = 2.0
                ctx.beginPath()
                ctx.moveTo(0.0, -2.0)
                ctx.quadraticCurveTo(2.0, -10.0, 8.0, -13.0)
                ctx.stroke()
                SkinArt.ell2(ctx, 0.0, 4.0, 9.0, 9.0, SkinArt.rad(ctx, -2.0, 2.0, 10.0, arr(arr(0.0, "#ff4a4a"), arr(1.0, a))), "#6a0a0a", 1.5)
                SkinArt.ell2(ctx, -3.0, 1.0, 2.5, 2.0, "rgba(255,255,255,.7)", null)
            }
        }
        ctx.restore()
    }
}
