// Made by tools/convert.js from the game code. Change the game there, not here.
@file:Suppress("ALL", "UNCHECKED_CAST")

package com.neonbites.game

import com.neonbites.engine.*
import kotlin.math.*

object Neon {
    lateinit var P: String
    lateinit var B: String
    lateinit var Y: String
    lateinit var G: String
    var S: Double = 0.0
    var nightSky: Pic? = null
    var tubes: Pic? = null

    fun setup() {
        CONFIG.RUSH = obj("time" to 30.0, "pay" to 1.5)
        CONFIG.GULL = obj("fromLevel" to 2.0, "first" to arr(16.0, 30.0), "every" to arr(24.0, 40.0), "flight" to 4.0, "reward" to 5.0)
        P = "#ff3fa8"
        B = "#35e6ff"
        Y = "#ffe14d"
        G = "#5dff8a"
        S = 1.5
        nightSky = (null as Pic?)
        tubes = (null as Pic?)
    }

    fun text(c: Ctx, s: String, x: Double, y: Double, size: Double, col: String) {
        c.font = "${str(size)}px \"Lilita One\", \"Trebuchet MS\", sans-serif"
        c.textAlign = "center"
        c.textBaseline = "middle"
        c.lineJoin = "round"
        for (_t268 in arr(arr(14.0, 0.12), arr(9.0, 0.2), arr(5.0, 0.45))) {
            val _t269 = (_t268 as Arr)
            val w: Double = _t269.d(0)
            val a: Double = _t269.d(1)
            c.globalAlpha = a
            c.lineWidth = w
            c.strokeStyle = col
            c.strokeText(s, x, y)
        }
        c.globalAlpha = 1.0
        c.lineWidth = 2.5
        c.strokeStyle = col
        c.strokeText(s, x, y)
        c.fillStyle = "#ffffff"
        c.fillText(s, x, y)
    }

    fun paintSky(im: Any? = null): Pic? = Sprites.img("night_sky")

    fun paintTubes(): Pic? = Sprites.img("night_tubes")

    fun strip(ctx: Ctx, k: Double, f: () -> Unit) {
        ctx.save()
        ctx.globalAlpha = k
        f()
        ctx.restore()
    }

    fun sky(ctx: Ctx, t: Double, dusk: Double, night: Double) {
        CONFIG.cover(ctx, 150.0, { Neon.paintedSky(ctx, t, dusk, night) })
    }

    fun paintedSky(ctx: Ctx, t: Double, dusk: Double, night: Double) {
        val W: Double = CONFIG.W
        val H: Double = 258.0
        if ((dusk > 0.0)) {
            Neon.strip(ctx, (dusk * (1.0 - night)), { 
                ctx.globalCompositeOperation = "multiply"
                ctx.fillStyle = SkinArt.lin(ctx, 0.0, 0.0, 0.0, H, arr(arr(0.0, "#ff9a86"), arr(0.45, "#ffb45e"), arr(1.0, "#ffcf9a")))
                ctx.fillRect(0.0, 0.0, W, H)
            })
        }
        if ((night <= 0.0)) {
            return
        }
        val im: Pic? = Sprites.img("beach")
        if ((!(Neon.nightSky != null) && (im != null))) {
            Neon.nightSky = Neon.paintSky(im!!)
        }
        Neon.strip(ctx, night, { 
            if ((Neon.nightSky != null)) {
                ctx.drawImage(Neon.nightSky!!, 0.0, 0.0, W, H)
            } else {
                ctx.fillStyle = "rgba(50,30,130,.7)"
                ctx.fillRect(0.0, 0.0, W, H)
            }
        })
        Neon.strip(ctx, night, { 
            ctx.fillStyle = "#ffffff"
            for (_i in 0 until 40) {
                val i = _i.toDouble()
                ctx.globalAlpha = (night * (0.4 + (0.6 * abs(sin(((t * 1.5) + (i * 2.1)))))))
                ctx.fillRect(((i * 137.5) % W), (50.0 + ((i * 23.0) % 52.0)), 2.0, 2.0)
            }
            arr(Neon.P, Neon.B, Neon.Y, Neon.G).forEach { _col, _i ->
                val col = (_col as String)
                val i = num(_i)
                for (_j in 0 until 5) {
                    val j = _j.toDouble()
                    ctx.globalAlpha = ((night * 0.4) * (0.6 + (0.4 * sin((((t * 3.0) + i) + j)))))
                    ctx.fillStyle = col
                    val w: Double = (46.0 - (j * 6.0))
                    ctx.fillRect((((210.0 + (i * 180.0)) - (w / 2.0)) + (sin(((t * 2.0) + j)) * 5.0)), (118.0 + (j * 9.0)), w, 3.0)
                }
            }
        })
    }

    fun sunset(ctx: Ctx, k: Double) {
        if ((k > 0.0)) {
            Neon.strip(ctx, (k * 0.6), { 
                val V: Obj = CONFIG.VIEW
                ctx.globalCompositeOperation = "multiply"
                ctx.fillStyle = SkinArt.lin(ctx, 0.0, 252.0, 0.0, CONFIG.H, arr(arr(0.0, "#ffb878"), arr(1.0, "#ffd2a0")))
                ctx.fillRect((-(num(V["x"]))), 252.0, (CONFIG.W + (2.0 * num(V["x"]))), ((CONFIG.H - 252.0) + num((V["y"] as Double?))))
            })
        }
    }

    fun glow(ctx: Ctx, t: Double, night: Double) {
        if ((night <= 0.0)) {
            return
        }
        if (!(Neon.tubes != null)) {
            Neon.tubes = Neon.paintTubes()
        }
        val W: Double = CONFIG.W
        val V: Obj = CONFIG.VIEW
        val FW: Double = (W + (2.0 * num(V["x"])))
        Neon.strip(ctx, night, { 
            ctx.fillStyle = "rgba(58,28,140,.24)"
            ctx.fillRect((-(num(V["x"]))), 252.0, FW, ((CONFIG.H - 252.0) + num((V["y"] as Double?))))
        })
        Neon.strip(ctx, (night * (0.92 + (0.08 * sin((t * 9.0))))), { 
            ctx.drawImage(Neon.tubes!!, 0.0, 0.0, (W * Neon.S), (30.0 * Neon.S), (-(num(V["x"]))), 236.0, FW, 30.0)
            ctx.drawImage(Neon.tubes!!, 0.0, (30.0 * Neon.S), (W * Neon.S), (30.0 * Neon.S), (-(num(V["x"]))), 363.0, FW, 30.0)
        })
    }

    fun bulbs(ctx: Ctx, t: Double, night: Double) {
        if ((night <= 0.0)) {
            return
        }
        val W: Double = CONFIG.W
        val out: Double = ceil((num(CONFIG.VIEW["x"]) / 40.0))
        Neon.strip(ctx, night, { 
            val y: (Double) -> Double = { x_: Double ->
                var x: Double = x_
                (53.0 + (8.0 * abs(sin((((x / W) * PI) * 4.0)))))
            }
            ctx.beginPath()
            run {
                var x: Double = ((-out) * 40.0)
                while ((x <= (W + (out * 40.0)))) {
                    ctx.lineTo(x, y(x))
                    x += 20.0
                }
            }
            ctx.lineWidth = 2.0
            ctx.strokeStyle = "#2a1650"
            ctx.stroke()
            run {
                var i: Double = (-out)
                while ((i < (24.0 + out))) {
                    run body@{
                        val x: Double = (20.0 + (i * 40.0))
                        if ((abs((x - (W / 2.0))) < 112.0)) {
                            return@body
                        }
                        val col: String? = (arr(Neon.P, Neon.B, Neon.Y, Neon.G)[((i + 40.0) % 4.0)] as String?)
                        val on: Double = (0.65 + (0.35 * sin(((t * 5.0) + (i * 1.6)))))
                        ctx.globalAlpha = ((night * on) * 0.35)
                        Art.circle(ctx, x, (y(x) + 5.0), 10.0, col, null)
                        ctx.globalAlpha = night
                        Art.circle(ctx, x, (y(x) + 5.0), 4.0, col, "#ffffff", 1.0)
                    }
                    i += 1.0
                }
            }
            Art.rr(ctx, ((W / 2.0) - 100.0), 47.0, 200.0, 20.0, 10.0)
            ctx.fillStyle = "rgba(34,14,74,.92)"
            ctx.fill()
            ctx.lineWidth = 2.0
            ctx.strokeStyle = Neon.B
            ctx.stroke()
            Neon.text(ctx, "NEON RUSH  +${str(floor(((CONFIG.RUSH.d("pay") - 1.0) * 100.0) + 0.5))}% PAY", (W / 2.0), 57.5, 13.5, Neon.P)
        })
    }
}
