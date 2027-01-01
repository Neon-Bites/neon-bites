package com.neonbites.engine

import kotlin.math.*

class Metrics(val width: Double)

/** A colour fade, along a line or outwards from a point. */
class Grad(val radial: Boolean, val x0: Double, val y0: Double, val x1: Double, val y1: Double, val r0: Double) {
    var colors = IntArray(4); var at = FloatArray(4); var n = 0
    fun addColorStop(p: Double, c: String) { if (n == colors.size) { colors = colors.copyOf(n * 2); at = at.copyOf(n * 2) }; colors[n] = color(c); at[n++] = p.toFloat() }
    fun fill(stops: Arr): Grad { for (s in stops) { s as Arr; addColorStop(s.d(0), s.s(1)) }; return this }
    /** the radius of a round one is kept in x1 */
    val key: Long get() { var h = if (radial) 7L else 3L; for (v in doubleArrayOf(x0, y0, x1, y1, r0)) h = h * 1000003L + round(v * 50.0).toLong(); for (i in 0 until n) h = (h * 1000003L + colors[i]) * 1000003L + (at[i] * 200f).toInt(); return h }
}

private val known = HashMap<String, Int>()
/** "#rgb", "#rrggbb", "#rrggbbaa", "rgb(...)" or "rgba(...)" -> 0xAARRGGBB */
fun color(s: String): Int { known[s]?.let { return it }; if (known.size > 4000) known.clear(); return read(s).also { known[s] = it } }
private fun read(s: String): Int {
    if (s.startsWith("rgb")) { val v = s.substring(s.indexOf('(') + 1, s.length - 1).split(','); fun c(i: Int) = v[i].trim().toDouble().roundToInt().coerceIn(0, 255)
        val a = if (v.size > 3) (v[3].trim().toDouble().coerceIn(0.0, 1.0) * 255).roundToInt() else 255; return (a shl 24) or (c(0) shl 16) or (c(1) shl 8) or c(2) }
    var h = s.substring(1); if (h.length < 6) h = h.map { "$it$it" }.joinToString("")
    val rgb = h.take(6).toInt(16); return ((if (h.length == 8) h.substring(6).toInt(16) else 255) shl 24) or rgb
}

/** Where things land on the screen: x' = a x + c y + e, y' = b x + d y + f */
class Mat(var a: Double = 1.0, var b: Double = 0.0, var c: Double = 0.0, var d: Double = 1.0, var e: Double = 0.0, var f: Double = 0.0) {
    fun set(o: Mat) { a = o.a; b = o.b; c = o.c; d = o.d; e = o.e; f = o.f }
    fun same(o: Mat) = a == o.a && b == o.b && c == o.c && d == o.d && e == o.e && f == o.f
    fun x(px: Double, py: Double) = a * px + c * py + e
    fun y(px: Double, py: Double) = b * px + d * py + f
    /** goes from what `from` draws in to what this one draws in */
    fun fromOther(from: Mat): Mat { val k = a * d - b * c; val q = if (abs(k) < 1e-12) 0.0 else 1 / k; val ia = d * q; val ib = -b * q; val ic = -c * q; val id = a * q; val ie = (c * f - d * e) * q; val jf = (b * e - a * f) * q
        return Mat(ia * from.a + ic * from.b, ib * from.a + id * from.b, ia * from.c + ic * from.d, ib * from.c + id * from.d, ia * from.e + ic * from.f + ie, ib * from.e + id * from.f + jf) }
}

/** The drawing surface: styles, saved states and paths. The last step, putting pixels on the screen, is done by each phone system. */
abstract class Ctx {
    var fillStyle: Any? = "#000000"
    var strokeStyle: Any? = "#000000"
    var lineWidth = 1.0
    var lineCap = "butt"
    var lineJoin = "miter"
    var globalAlpha = 1.0
    var globalCompositeOperation = "source-over"
    var shadowColor = "#00000000"
    var shadowBlur = 0.0
    var shadowOffsetY = 0.0
    var font = "16px"
    var textAlign = "left"
    var textBaseline = "alphabetic"
    var filter = ""

    private class State { val m = Mat(); var fill: Any? = null; var stroke: Any? = null; var lw = 1.0; var cap = ""; var join = ""; var alpha = 1.0; var op = ""; var sc = ""; var sb = 0.0; var so = 0.0; var font = ""; var ta = ""; var tb = "" }
    private val states = ArrayList<State>(); private var depth = 0
    val m = Mat()
    fun save() {
        if (depth == states.size) states.add(State()); val s = states[depth++]
        s.m.set(m); s.fill = fillStyle; s.stroke = strokeStyle; s.lw = lineWidth; s.cap = lineCap; s.join = lineJoin; s.alpha = globalAlpha; s.op = globalCompositeOperation; s.sc = shadowColor; s.sb = shadowBlur; s.so = shadowOffsetY; s.font = font; s.ta = textAlign; s.tb = textBaseline
        onSave()
    }
    fun restore() {
        if (depth == 0) return; val s = states[--depth]
        m.set(s.m); fillStyle = s.fill; strokeStyle = s.stroke; lineWidth = s.lw; lineCap = s.cap; lineJoin = s.join; globalAlpha = s.alpha; globalCompositeOperation = s.op; shadowColor = s.sc; shadowBlur = s.sb; shadowOffsetY = s.so; font = s.font; textAlign = s.ta; textBaseline = s.tb
        onRestore()
    }
    /** a new frame: scale `s`, with the 960 x 540 layout starting at (x, y) */
    fun begin(s: Double, x: Double, y: Double) {
        while (depth > 0) restore()
        m.set(Mat(s, 0.0, 0.0, s, x, y)); fillStyle = "#000000"; strokeStyle = "#000000"; lineWidth = 1.0; lineCap = "butt"; lineJoin = "miter"; globalAlpha = 1.0; globalCompositeOperation = "source-over"; shadowBlur = 0.0; shadowOffsetY = 0.0
        onBegin(s, x, y)
    }
    fun end() { while (depth > 0) restore(); onEnd() }
    fun translate(x: Double, y: Double) { m.e += m.a * x + m.c * y; m.f += m.b * x + m.d * y; onTranslate(x, y) }
    fun scale(x: Double, y: Double) { m.a *= x; m.b *= x; m.c *= y; m.d *= y; onScale(x, y) }
    fun rotate(r: Double) { val c = cos(r); val s = sin(r); val a = m.a; val b = m.b; m.a = a * c + m.c * s; m.b = b * c + m.d * s; m.c = m.c * c - a * s; m.d = m.d * c - b * s; onRotate(r) }

    /* ---------- paths: kept in the coordinates that were in use when the path began ---------- */
    private val pm = Mat(); private var fresh = true; private var moved = false; private var lx = 0.0; private var ly = 0.0; private var hasPoint = false
    private var to: Mat? = null
    fun beginPath() { fresh = true; hasPoint = false; pathReset() }
    private fun ready() { if (fresh) { pm.set(m); fresh = false; to = null; moved = false } else if (!pm.same(m)) { to = pm.fromOther(m); moved = true } else moved = false }
    private fun px(x: Double, y: Double) = if (moved) to!!.x(x, y) else x
    private fun py(x: Double, y: Double) = if (moved) to!!.y(x, y) else y
    fun moveTo(x: Double, y: Double) { ready(); lx = px(x, y); ly = py(x, y); pathMove(lx, ly); hasPoint = true }
    fun lineTo(x: Double, y: Double) { if (!hasPoint) { moveTo(x, y); return }; ready(); pathLine(px(x, y), py(x, y)) }
    fun closePath() { if (hasPoint) pathClose() }
    fun quadraticCurveTo(cx: Double, cy: Double, x: Double, y: Double) { if (!hasPoint) moveTo(cx, cy); ready(); pathQuad(px(cx, cy), py(cx, cy), px(x, y), py(x, y)) }
    fun bezierCurveTo(cx: Double, cy: Double, dx: Double, dy: Double, x: Double, y: Double) { if (!hasPoint) moveTo(cx, cy); ready(); pathCubic(px(cx, cy), py(cx, cy), px(dx, dy), py(dx, dy), px(x, y), py(x, y)) }
    fun arc(x: Double, y: Double, r: Double, a0: Double, a1: Double, ccw: Boolean = false) = ellipse(x, y, r, r, 0.0, a0, a1, ccw)
    fun ellipse(x: Double, y: Double, rx: Double, ry: Double, rot: Double, a0: Double, a1: Double, ccw: Boolean = false) {
        ready(); val full = abs(a1 - a0) >= 2 * PI - 0.0001
        if (full && rot == 0.0 && !moved) { pathOval(x, y, abs(rx), abs(ry)); hasPoint = true; return }
        var end = a1; if (full) end = a0 + 2 * PI else if (ccw && end > a0) end -= 2 * PI else if (!ccw && end < a0) end += 2 * PI
        val n = max(1, ceil(abs(end - a0) / (PI / 2) - 1e-9).toInt()); val st = (end - a0) / n; val k = 4.0 / 3.0 * tan(st / 4); val cr = cos(rot); val sr = sin(rot)
        fun ex(u: Double, v: Double) = x + u * rx * cr - v * ry * sr
        fun ey(u: Double, v: Double) = y + u * rx * sr + v * ry * cr
        var a = a0; val sx = ex(cos(a), sin(a)); val sy = ey(cos(a), sin(a)); if (full || !hasPoint) moveTo(sx, sy) else lineTo(sx, sy)
        repeat(n) { val b = a + st; val c0 = cos(a); val s0 = sin(a); val c1 = cos(b); val s1 = sin(b)
            val u0 = c0 - k * s0; val v0 = s0 + k * c0; val u1 = c1 + k * s1; val v1 = s1 - k * c1
            bezierCurveTo(ex(u0, v0), ey(u0, v0), ex(u1, v1), ey(u1, v1), ex(c1, s1), ey(c1, s1)); a = b }
        if (full) closePath()
    }
    fun rect(x: Double, y: Double, w: Double, h: Double) = roundRect(x, y, w, h, 0.0)
    fun roundRect(x: Double, y: Double, w: Double, h: Double, r: Double) {
        ready(); val q = max(0.0, min(r, min(abs(w), abs(h)) / 2)); if (!moved && w >= 0 && h >= 0) { pathBox(x, y, w, h, q); hasPoint = true; return }
        moveTo(x + q, y); lineTo(x + w - q, y); quadraticCurveTo(x + w, y, x + w, y + q); lineTo(x + w, y + h - q); quadraticCurveTo(x + w, y + h, x + w - q, y + h); lineTo(x + q, y + h); quadraticCurveTo(x, y + h, x, y + h - q); lineTo(x, y + q); quadraticCurveTo(x, y, x + q, y); closePath()
    }
    /** null when the path lies in the coordinates in use now, else how to bring it there */
    private fun shift(): Mat? = if (fresh || pm.same(m)) null else m.fromOther(pm)
    fun fill(rule: Any? = null) { if (globalAlpha > 0.002) doFill(shift(), rule == "evenodd") }
    fun stroke() { if (globalAlpha > 0.002) doStroke(shift()) }
    fun clip() = doClip(shift())
    fun fillRect(x: Double, y: Double, w: Double, h: Double) { if (globalAlpha > 0.002) doRect(x, y, w, h, false) }
    fun strokeRect(x: Double, y: Double, w: Double, h: Double) { if (globalAlpha > 0.002) doRect(x, y, w, h, true) }
    fun fillText(s: Any?, x: Double, y: Double) { if (globalAlpha > 0.002) doText(str(s), x, y, false) }
    fun strokeText(s: Any?, x: Double, y: Double) { if (globalAlpha > 0.002) doText(str(s), x, y, true) }
    fun measureText(s: Any?): Metrics = Metrics(textWidth(str(s)))
    fun createLinearGradient(x0: Double, y0: Double, x1: Double, y1: Double) = Grad(false, x0, y0, x1, y1, 0.0)
    fun createRadialGradient(@Suppress("UNUSED_PARAMETER") fx: Double, @Suppress("UNUSED_PARAMETER") fy: Double, r0: Double, x: Double, y: Double, r: Double) = Grad(true, x, y, r, 0.0, r0)
    fun drawImage(p: Pic, x: Double, y: Double, w: Double = p.width, h: Double = p.height) { if (globalAlpha > 0.002) doImage(p, 0.0, 0.0, p.width, p.height, x, y, w, h) }
    fun drawImage(p: Pic, sx: Double, sy: Double, sw: Double, sh: Double, x: Double, y: Double, w: Double, h: Double) { if (globalAlpha > 0.002) doImage(p, sx, sy, sw, sh, x, y, w, h) }

    protected abstract fun onBegin(s: Double, x: Double, y: Double)
    protected abstract fun onEnd()
    protected abstract fun onSave()
    protected abstract fun onRestore()
    protected abstract fun onTranslate(x: Double, y: Double)
    protected abstract fun onScale(x: Double, y: Double)
    protected abstract fun onRotate(r: Double)
    protected abstract fun pathReset()
    protected abstract fun pathMove(x: Double, y: Double)
    protected abstract fun pathLine(x: Double, y: Double)
    protected abstract fun pathQuad(cx: Double, cy: Double, x: Double, y: Double)
    protected abstract fun pathCubic(cx: Double, cy: Double, dx: Double, dy: Double, x: Double, y: Double)
    protected abstract fun pathOval(x: Double, y: Double, rx: Double, ry: Double)
    protected abstract fun pathBox(x: Double, y: Double, w: Double, h: Double, r: Double)
    protected abstract fun pathClose()
    protected abstract fun doFill(shift: Mat?, evenOdd: Boolean)
    protected abstract fun doStroke(shift: Mat?)
    protected abstract fun doClip(shift: Mat?)
    protected abstract fun doRect(x: Double, y: Double, w: Double, h: Double, line: Boolean)
    protected abstract fun doText(s: String, x: Double, y: Double, line: Boolean)
    protected abstract fun textWidth(s: String): Double
    protected abstract fun doImage(p: Pic, sx: Double, sy: Double, sw: Double, sh: Double, x: Double, y: Double, w: Double, h: Double)
    /** a soft round cloud (steam, smoke) */
    abstract fun puff(x: Double, y: Double, r: Double, c: String)
    /** a slanted band of light moving over a picture */
    abstract fun sweep(p: Pic, x: Double, y: Double, w: Double, h: Double, at: Double)
}
