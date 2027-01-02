// Made by tools/convert.js from the game code. Change the game there, not here.
@file:Suppress("ALL", "UNCHECKED_CAST")

package com.neonbites.game

import com.neonbites.engine.*
import kotlin.math.*

object FX {
    lateinit var parts: Arr
    lateinit var texts: Arr
    var shake: Double = 0.0
    var flash: Double = 0.0
    lateinit var flashColor: String
    var live: Double = 0.0

    fun setup() {
        parts = arr()
        texts = arr()
        shake = 0.0
        flash = 0.0
        flashColor = "#ff3b3b"
        live = 0.0
    }

    fun reset() {
        FX.parts = arr()
        FX.texts = arr()
        FX.shake = 0.0
        FX.flash = 0.0
    }

    fun puff(x: Any?, y: Double?, color: String, n: Double = 1.0, size: Double = 10.0, up: Double = 40.0) {
        for (_i in 0 until upTo(n)) {
            val i = _i.toDouble()
            FX.parts.push(obj("x" to (num(x) + ((random() - 0.5) * 30.0)), "y" to y, "vx" to ((random() - 0.5) * 20.0), "vy" to ((-up) - (random() * 30.0)), "life" to 0.0, "max" to (0.9 + (random() * 0.5)), "size" to (size + (random() * 8.0)), "color" to color, "kind" to "puff"))
        }
    }

    fun coins(fromX: Any?, fromY: Double?, toX: Double, toY: Double, n: Double = 6.0) {
        for (_i in 0 until upTo(n)) {
            val i = _i.toDouble()
            FX.parts.push(obj("x" to (num(fromX) + ((random() - 0.5) * 40.0)), "y" to (num(fromY) + ((random() - 0.5) * 20.0)), "sx" to 0.0, "sy" to 0.0, "tx" to toX, "ty" to toY, "life" to ((-i) * 0.05), "max" to 0.7, "kind" to "coin"))
        }
    }

    fun hearts(x: Any?, y: Double, n: Double) {
        for (_i in 0 until upTo(n)) {
            val i = _i.toDouble()
            FX.parts.push(obj("x" to (num(x) + ((if (truthy((i % 2.0))) 1.0 else -1.0) * (40.0 + (random() * 22.0)))), "y" to (y + (random() * 40.0)), "vx" to ((random() - 0.5) * 14.0), "vy" to (-26.0 - (random() * 22.0)), "life" to ((-i) * 0.09), "max" to 1.0, "size" to (7.0 + (random() * 4.0)), "kind" to "heart"))
        }
    }

    fun float(str: String?, x: Any?, y: Double, color: String = CONFIG.COLORS.s("yellow"), size: Double = 34.0, max: Double = 1.2) {
        FX.texts.push(obj("str" to str, "x" to x, "y" to y, "color" to color, "size" to size, "life" to 0.0, "max" to max))
    }

    fun burnHit() {
        FX.shake = 14.0
        FX.flash = 0.55
        FX.flashColor = CONFIG.COLORS.s("red")
    }

    fun update(dt: Double) {
        FX.live += dt
        FX.shake = maxOf(0.0, (FX.shake - (dt * 40.0)))
        FX.flash = maxOf(0.0, (FX.flash - (dt * 1.5)))
        for (_p in FX.parts) {
            val p = (_p as Obj)
            p["life"] = p.d("life") + dt
            if ((p.s("kind") == "puff")) {
                p["x"] = num(p["x"]) + (num((p["vx"] as Double?)) * dt)
                p["y"] = num((p["y"] as Double?)) + (num((p["vy"] as Double?)) * dt)
            } else if ((p.s("kind") == "heart")) {
                p["x"] = num(p["x"]) + (num((p["vx"] as Double?)) * dt)
                p["y"] = num((p["y"] as Double?)) + (num((p["vy"] as Double?)) * dt)
            } else if (((p.s("kind") == "coin") && (p.d("life") > 0.0))) {
                if (!(truthy(p["sx"]))) {
                    p["sx"] = p["x"]
                    p["sy"] = (p["y"] as Double?)
                }
                val k: Double = minOf(1.0, (p.d("life") / p.d("max")))
                val e: Double = (k * k)
                p["x"] = (num(p["sx"]) + ((num((p["tx"] as Double?)) - num(p["sx"])) * e))
                p["y"] = ((num((p["sy"] as Double?)) + ((num((p["ty"] as Double?)) - num((p["sy"] as Double?))) * e)) - (sin((k * PI)) * 80.0))
            }
        }
        FX.parts = FX.parts.filter { _p, _ ->
            val p = (_p as Obj)
            (p.d("life") < p.d("max"))
        }
        for (_t in FX.texts) {
            val t = (_t as Obj)
            t["life"] = t.d("life") + dt
            t["y"] = num((t["y"] as Double?)) - ((60.0 / t.d("max")) * dt)
        }
        FX.texts = FX.texts.filter { _t, _ ->
            val t = (_t as Obj)
            (t.d("life") < t.d("max"))
        }
    }

    fun draw(ctx: Ctx) {
        FX.live = 0.0
        val big: Double = CONFIG.folkZoom()
        for (_p in FX.parts) {
            val p = (_p as Obj)
            val k: Double = maxOf(0.0, (p.d("life") / p.d("max")))
            if ((p.s("kind") == "puff")) {
                ctx.globalAlpha = ((1.0 - k) * 0.7)
                Sprites.Art_puff(ctx, num(p["x"]), CONFIG.lift((p["y"] as Double?)), ((num((p["size"] as Double?)) * (1.0 + k)) * big), (p["color"] as String?)!!)
            } else if ((p.s("kind") == "heart")) {
                ctx.globalAlpha = (if ((p.d("life") > 0.0)) minOf(1.0, ((1.0 - k) * 2.0)) else 0.0)
                GUI.icon(ctx, "heart", p["x"], CONFIG.lift((p["y"] as Double?)), (num((p["size"] as Double?)) * big), null)
            } else if ((p.d("life") > 0.0)) {
                ctx.globalAlpha = 1.0
                GUI.icon(ctx, "coin", p["x"], CONFIG.lift((p["y"] as Double?)), (14.0 * big), null)
            }
        }
        ctx.globalAlpha = 1.0
        for (_t in FX.texts) {
            val t = (_t as Obj)
            ctx.globalAlpha = (1.0 - maxOf(0.0, (((t.d("life") - t.d("max")) + 0.6) / 0.6)))
            Sprites.Art_text(ctx, (t["str"] as String?), t["x"], CONFIG.lift((t["y"] as Double?)), (t.d("size") * CONFIG.barZoom()), t.s("color"), "center", 14.0)
        }
        ctx.globalAlpha = 1.0
    }

    fun drawFlash(ctx: Ctx) {
        if ((FX.flash <= 0.0)) {
            return
        }
        ctx.globalAlpha = (FX.flash * 0.5)
        ctx.fillStyle = FX.flashColor
        CONFIG.fill(ctx)
        ctx.globalAlpha = 1.0
    }
}
