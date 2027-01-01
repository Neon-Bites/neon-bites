// Made by tools/convert.js from the game code. Change the game there, not here.
@file:Suppress("ALL", "UNCHECKED_CAST")

package com.neonbites.game

import com.neonbites.engine.*
import kotlin.math.*

object Art {
    lateinit var C: Obj
    lateinit var images: Obj
    lateinit var THEMES: Obj

    fun setup() {
        C = CONFIG.COLORS
        images = obj()
    }

    fun rr(ctx: Ctx, x: Any?, y: Double?, w: Any?, h: Double?, r: Double) {
        ctx.beginPath()
        ctx.roundRect(num(x), num(y), num(w), num(h), r)
    }

    fun panel(ctx: Ctx, x: Any?, y: Double?, w: Any?, h: Double?, r: Double, fill: String?, stroke: String?, glow: Double = 0.0) {
        ctx.save()
        if (truthy(glow)) {
            ctx.shadowColor = stroke!!
            ctx.shadowBlur = glow
        }
        Art.rr(ctx, x, y, w, h, r)
        ctx.fillStyle = fill
        ctx.fill()
        if (truthy(stroke)) {
            ctx.lineWidth = 3.0
            ctx.strokeStyle = stroke!!
            ctx.stroke()
        }
        ctx.restore()
    }

    fun circle(ctx: Ctx, x: Any?, y: Double?, r: Double, fill: String?, stroke: String?, lw: Double = 3.0) {
        ctx.beginPath()
        ctx.arc(num(x), num(y), r, 0.0, (PI * 2.0))
        if (truthy(fill)) {
            ctx.fillStyle = fill!!
            ctx.fill()
        }
        if (truthy(stroke)) {
            ctx.lineWidth = lw
            ctx.strokeStyle = stroke!!
            ctx.stroke()
        }
    }

    fun ellipse(ctx: Ctx, x: Double, y: Double, rx: Double, ry: Double, fill: String, stroke: Any?, lw: Double = 3.0) {
        ctx.beginPath()
        ctx.ellipse(x, y, rx, ry, 0.0, 0.0, (PI * 2.0))
        if (truthy(fill)) {
            ctx.fillStyle = fill
            ctx.fill()
        }
        if (truthy(stroke)) {
            ctx.lineWidth = lw
            ctx.strokeStyle = stroke
            ctx.stroke()
        }
    }

    fun lerpColor(a: Any?, b: String, t: Double): String {
        val pa: Double = hex(str(cutAny(a, 1.0)))
        val pb: Double = hex(b.cut(1.0))
        val ch: (Double) -> Arr = { s_: Double ->
            var s: Double = s_
            arr(((s.toInt() shr 16.0.toInt()).toDouble().toInt() and 255.0.toInt()).toDouble(), ((s.toInt() shr 8.0.toInt()).toDouble().toInt() and 255.0.toInt()).toDouble(), (s.toInt() and 255.0.toInt()).toDouble())
        }
        val A: Arr = ch(pa)
        val B: Arr = ch(pb)
        return "rgb(${A.map { _v, _i ->
            val v = num(_v)
            val i = num(_i)
            floor((v + ((num((B[i] as Double?)) - v) * t)) + 0.5)
        }.join(",")})"
    }

    fun ring(ctx: Ctx, x: Any?, y: Double?, r: Double, p: Double, color: String) {
        ctx.save()
        ctx.lineWidth = 7.0
        ctx.lineCap = "round"
        ctx.strokeStyle = "#ffffff22"
        ctx.beginPath()
        ctx.arc(num(x), num(y), r, 0.0, (PI * 2.0))
        ctx.stroke()
        ctx.strokeStyle = color
        ctx.shadowColor = color
        ctx.shadowBlur = 10.0
        ctx.beginPath()
        ctx.arc(num(x), num(y), r, ((-PI) / 2.0), (((-PI) / 2.0) + ((PI * 2.0) * minOf(1.0, p))))
        ctx.stroke()
        ctx.restore()
    }
}
