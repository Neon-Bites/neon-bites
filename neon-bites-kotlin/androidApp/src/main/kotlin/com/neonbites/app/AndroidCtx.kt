package com.neonbites.app

import android.content.res.AssetManager
import android.graphics.*
import android.os.Build
import com.neonbites.engine.*
import com.neonbites.engine.color as colorOf
import kotlin.math.*

class Fonts(assets: AssetManager) {
    class Face(val type: Typeface, val size: Float, val drop: Float, val id: Char)       // drop: how far below its middle the text's base line is
    private val lilita = Typeface.createFromAsset(assets, "fonts/lilita.ttf")
    private val fredoka = Typeface.createFromAsset(assets, "fonts/fredoka.ttf")
    private val known = HashMap<String, Face>()
    /** "600 20px Fredoka" */
    fun face(s: String): Face = known[s] ?: run {
        if (known.size > 800) known.clear(); val size = s.split(' ').firstOrNull { it.endsWith("px") }?.dropLast(2)?.toFloatOrNull() ?: 16f
        (if ("Fredoka" in s) Face(fredoka, size, size * 0.369f, 'f') else Face(lilita, size, size * 0.3462f, 'l')).also { known[s] = it }
    }
}

/** Puts the game's drawing on an Android canvas, which the phone's graphics chip draws. */
class AndroidCtx(private val fonts: Fonts) : Ctx() {
    lateinit var canvas: Canvas
    private var base = 0
    private val fill = Paint(Paint.ANTI_ALIAS_FLAG or Paint.DITHER_FLAG)
    private val line = Paint(Paint.ANTI_ALIAS_FLAG or Paint.DITHER_FLAG).apply { style = Paint.Style.STROKE }
    private val image = Paint(Paint.FILTER_BITMAP_FLAG or Paint.ANTI_ALIAS_FLAG)
    private val letters = Paint(Paint.ANTI_ALIAS_FLAG or Paint.SUBPIXEL_TEXT_FLAG or Paint.LINEAR_TEXT_FLAG)
    private val multiply = PorterDuffXfermode(PorterDuff.Mode.MULTIPLY); private val lighter = PorterDuffXfermode(PorterDuff.Mode.ADD)
    private val mx = Matrix(); private val nine = FloatArray(9)
    /* a path that is one oval or one box is drawn as that: much faster than a free shape */
    private var parts = 0; private var only = 0; private val box = RectF(); private var rx = 0f; private var ry = 0f; private val tmp = RectF()

    override fun onBegin(s: Double, x: Double, y: Double) { base = canvas.save(); canvas.translate(x.toFloat(), y.toFloat()); canvas.scale(s.toFloat(), s.toFloat()) }
    override fun onEnd() = canvas.restoreToCount(base)
    override fun onSave() { canvas.save() }
    override fun onRestore() { canvas.restore() }
    override fun onTranslate(x: Double, y: Double) = canvas.translate(x.toFloat(), y.toFloat())
    override fun onScale(x: Double, y: Double) = canvas.scale(x.toFloat(), y.toFloat())
    override fun onRotate(r: Double) = canvas.rotate(Math.toDegrees(r).toFloat())

    /* A free shape is written down first and only made when it is new. The same shape in the next frame is the same Path, so the graphics chip can reuse its work. */
    private var ops = ByteArray(256); private var nOps = 0; private var nums = FloatArray(1024); private var nNums = 0; private var mark = 0L
    private val made = HashMap<Long, Path>(); var asked = 0; var fresh = 0
    private fun op(o: Int) { if (nOps == ops.size) ops = ops.copyOf(nOps * 2); ops[nOps++] = o.toByte(); mark = (mark xor o.toLong()) * 1099511628211L; mark = mark xor (mark ushr 29) }
    private fun num(x: Float) { if (nNums == nums.size) nums = nums.copyOf(nNums * 2); nums[nNums++] = x; mark = (mark xor x.toRawBits().toLong()) * 1099511628211L; mark = mark xor (mark ushr 29) }
    private fun num(x: Double) = num(x.toFloat())
    private fun shape(shift: Mat?, evenOdd: Boolean = false): Path {
        var key = mark * 2 + (if (evenOdd) 1 else 0)
        if (shift != null) { for (q in doubleArrayOf(shift.a, shift.b, shift.c, shift.d, shift.e, shift.f)) { key = (key xor q.toFloat().toRawBits().toLong()) * 1099511628211L; key = key xor (key ushr 29) } }
        asked++; return made[key] ?: build().also { if (evenOdd) it.fillType = Path.FillType.EVEN_ODD; if (shift != null) it.transform(matrix(shift)); if (made.size > 800) made.clear(); made[key] = it; fresh++ }
    }
    private fun build(): Path {
        val p = Path(); var i = 0; val f = nums; val r = RectF()
        for (k in 0 until nOps) when (ops[k].toInt()) {
            1 -> { p.moveTo(f[i], f[i + 1]); i += 2 }
            2 -> { p.lineTo(f[i], f[i + 1]); i += 2 }
            3 -> { p.quadTo(f[i], f[i + 1], f[i + 2], f[i + 3]); i += 4 }
            4 -> { p.cubicTo(f[i], f[i + 1], f[i + 2], f[i + 3], f[i + 4], f[i + 5]); i += 6 }
            5 -> p.close()
            6 -> { r.set(f[i], f[i + 1], f[i + 2], f[i + 3]); p.addOval(r, Path.Direction.CW); i += 4 }
            7 -> { r.set(f[i], f[i + 1], f[i + 2], f[i + 3]); if (f[i + 4] > 0f) p.addRoundRect(r, f[i + 4], f[i + 5], Path.Direction.CW) else p.addRect(r, Path.Direction.CW); i += 6 }
        }
        return p
    }
    override fun pathReset() { nOps = 0; nNums = 0; mark = -3750763034362895579L; parts = 0; only = 0 }
    private fun open() { if (parts == 1 && only != 0) addOnly(); parts += 2; only = 0 }
    private fun addOnly() { op(if (only == 1) 6 else 7); num(box.left); num(box.top); num(box.right); num(box.bottom); if (only == 2) { num(rx); num(ry) }; only = 0 }
    override fun pathMove(x: Double, y: Double) { open(); op(1); num(x); num(y) }
    override fun pathLine(x: Double, y: Double) { open(); op(2); num(x); num(y) }
    override fun pathQuad(cx: Double, cy: Double, x: Double, y: Double) { open(); op(3); num(cx); num(cy); num(x); num(y) }
    override fun pathCubic(cx: Double, cy: Double, dx: Double, dy: Double, x: Double, y: Double) { open(); op(4); num(cx); num(cy); num(dx); num(dy); num(x); num(y) }
    override fun pathClose() { if (only == 0) op(5) }
    override fun pathOval(x: Double, y: Double, rx: Double, ry: Double) { val first = parts == 0; if (!first) open(); parts++; box.set((x - rx).toFloat(), (y - ry).toFloat(), (x + rx).toFloat(), (y + ry).toFloat()); only = 1; if (!first) addOnly() }
    override fun pathBox(x: Double, y: Double, w: Double, h: Double, r: Double) { val first = parts == 0; if (!first) open(); parts++; box.set(x.toFloat(), y.toFloat(), (x + w).toFloat(), (y + h).toFloat()); rx = r.toFloat(); ry = rx; only = 2; if (!first) addOnly() }

    private fun matrix(m: Mat): Matrix { nine[0] = m.a.toFloat(); nine[1] = m.c.toFloat(); nine[2] = m.e.toFloat(); nine[3] = m.b.toFloat(); nine[4] = m.d.toFloat(); nine[5] = m.f.toFloat(); nine[6] = 0f; nine[7] = 0f; nine[8] = 1f; mx.setValues(nine); return mx }
    private fun paintPath(shift: Mat?, p: Paint, evenOdd: Boolean = false) {
        if (only != 0) {
            if (shift == null) { shape(box, rx, ry, p); return }
            if (shift.b == 0.0 && shift.c == 0.0) {
                val x0 = (shift.a * box.left + shift.e).toFloat(); val x1 = (shift.a * box.right + shift.e).toFloat(); val y0 = (shift.d * box.top + shift.f).toFloat(); val y1 = (shift.d * box.bottom + shift.f).toFloat()
                tmp.set(min(x0, x1), min(y0, y1), max(x0, x1), max(y0, y1)); shape(tmp, rx * abs(shift.a).toFloat(), ry * abs(shift.d).toFloat(), p); return
            }
            addOnly(); parts = 2
        }
        canvas.drawPath(shape(shift, evenOdd), p)
    }
    private fun shape(b: RectF, rx: Float, ry: Float, p: Paint) { if (only == 1) canvas.drawOval(b, p) else if (rx > 0f) canvas.drawRoundRect(b, rx, ry, p) else canvas.drawRect(b, p) }

    /* ---------- colours ---------- */
    private fun fade(c: Int, a: Double): Int = if (a >= 0.999) c else (((c ushr 24) * a).roundToInt().coerceIn(0, 255) shl 24) or (c and 0xffffff)
    /** for darkening: a see-through colour becomes a lighter solid one */
    private fun onWhite(c: Int, a: Double): Int {
        val k = (c ushr 24) / 255.0 * a
        fun part(at: Int): Int { val v = (c ushr at) and 255; return (255.0 + (v - 255) * k).roundToInt().coerceIn(0, 255) shl at }
        return (255 shl 24) or part(16) or part(8) or part(0)
    }
    private val shaders = HashMap<Long, Shader>()
    private fun shader(g: Grad, dark: Boolean): Shader {
        val key = if (dark) g.key * 31 + (globalAlpha * 100).roundToInt() + 1 else g.key
        return shaders[key] ?: run {
            if (shaders.size > 1500) shaders.clear()
            val n = max(2, g.n); val c = IntArray(n) { val q = g.colors[min(it, max(0, g.n - 1))]; if (dark) onWhite(q, globalAlpha) else q }; val from = if (g.radial) (g.r0 / max(g.x1, 0.001)).toFloat() else 0f
            val p = FloatArray(n) { val q = if (it < g.n) g.at[it] else 1f; from + (1f - from) * q }
            (if (g.radial) RadialGradient(g.x0.toFloat(), g.y0.toFloat(), max(g.x1, 0.001).toFloat(), c, p, Shader.TileMode.CLAMP) else LinearGradient(g.x0.toFloat(), g.y0.toFloat(), g.x1.toFloat(), g.y1.toFloat(), c, p, Shader.TileMode.CLAMP)).also { shaders[key] = it }
        }
    }
    private var shaded = false
    private fun dress(p: Paint, style: Any?) {
        val dark = globalCompositeOperation == "multiply"
        if (style is Grad) { p.shader = shader(style, dark); p.color = if (dark) -0x1000000 else fade(-0x1000000, globalAlpha) }
        else { p.shader = null; val c = colorOf(style as String); p.color = if (dark) onWhite(c, globalAlpha) else fade(c, globalAlpha) }
        p.xfermode = if (dark) multiply else if (globalCompositeOperation == "lighter") lighter else null
        if (shadowBlur > 0.0 && (Build.VERSION.SDK_INT >= 28 || !canvas.isHardwareAccelerated)) { p.setShadowLayer(max(0.1, shadowBlur * 0.866).toFloat(), 0f, shadowOffsetY.toFloat(), fade(colorOf(shadowColor), min(globalAlpha, 0.99))); shaded = true }
        else if (shaded) { fill.clearShadowLayer(); line.clearShadowLayer(); shaded = false }
    }
    private fun pen() {
        line.strokeWidth = lineWidth.toFloat(); line.strokeCap = if (lineCap == "round") Paint.Cap.ROUND else if (lineCap == "square") Paint.Cap.SQUARE else Paint.Cap.BUTT
        line.strokeJoin = if (lineJoin == "round") Paint.Join.ROUND else if (lineJoin == "bevel") Paint.Join.BEVEL else Paint.Join.MITER; line.strokeMiter = 10f
    }
    override fun doFill(shift: Mat?, evenOdd: Boolean) {
        if (parts == 0) return; dress(fill, fillStyle); paintPath(shift, fill, evenOdd)
    }
    override fun doStroke(shift: Mat?) { if (parts == 0 || lineWidth <= 0.0) return; dress(line, strokeStyle); pen(); paintPath(shift, line) }
    override fun doClip(shift: Mat?) { if (only != 0) { addOnly(); parts = 2 }; canvas.clipPath(shape(shift)) }
    override fun doRect(x: Double, y: Double, w: Double, h: Double, line: Boolean) { val p = if (line) this.line else fill; dress(p, if (line) strokeStyle else fillStyle); if (line) pen(); canvas.drawRect(x.toFloat(), y.toFloat(), (x + w).toFloat(), (y + h).toFloat(), p) }

    /* ---------- lettering ---------- */
    private val widths = HashMap<String, Float>()
    private fun width(f: Fonts.Face, s: String): Float { val k = f.id + s; return (widths[k] ?: run { if (widths.size > 3000) widths.clear(); letters.typeface = f.type; letters.textSize = 100f; letters.measureText(s).also { widths[k] = it } }) * f.size / 100f }
    override fun textWidth(s: String) = width(fonts.face(font), s).toDouble()
    override fun doText(s: String, x: Double, y: Double, line: Boolean) {
        if (s.isEmpty()) return; val f = fonts.face(font); val w = if (textAlign == "left") 0f else width(f, s); val p = letters
        p.typeface = f.type; p.textSize = f.size; val st = if (line) strokeStyle else fillStyle
        if (st is Grad) { p.shader = shader(st, false); p.color = fade(-0x1000000, globalAlpha) } else { p.shader = null; p.color = fade(colorOf(st as String), globalAlpha) }
        if (line) { p.style = Paint.Style.STROKE; p.strokeWidth = lineWidth.toFloat(); p.strokeJoin = Paint.Join.ROUND } else p.style = Paint.Style.FILL
        canvas.drawText(s, x.toFloat() - (if (textAlign == "center") w / 2 else if (textAlign == "right") w else 0f), y.toFloat() + (if (textBaseline == "middle") f.drop else 0f), p)
        p.style = Paint.Style.FILL
    }

    /* ---------- pictures ---------- */
    private val from = Rect()
    override fun doImage(p: Pic, sx: Double, sy: Double, sw: Double, sh: Double, x: Double, y: Double, w: Double, h: Double) {
        val a = p as AndroidPic; val b = a.bmp; from.set(a.x + sx.roundToInt(), a.y + sy.roundToInt(), a.x + (sx + sw).roundToInt(), a.y + (sy + sh).roundToInt()); image.colorFilter = a.look; tmp.set(x.toFloat(), y.toFloat(), (x + w).toFloat(), (y + h).toFloat())
        image.alpha = (globalAlpha * 255).roundToInt().coerceIn(0, 255); image.xfermode = if (globalCompositeOperation == "lighter") lighter else null
        canvas.drawBitmap(b, from, tmp, image)
    }
    private val soft = Paint(Paint.ANTI_ALIAS_FLAG); private val clouds = HashMap<String, Shader>()
    override fun puff(x: Double, y: Double, r: Double, c: String) {
        if (r <= 0.0 || globalAlpha < 0.003) return; val k = colorOf(c) and 0xffffff
        soft.shader = clouds.getOrPut(c) { RadialGradient(0f, 0f, 1f, intArrayOf((163 shl 24) or k, (95 shl 24) or k, k), floatArrayOf(0f, 0.5f, 1f), Shader.TileMode.CLAMP) }
        soft.color = fade(-0x1000000, globalAlpha); canvas.save(); canvas.translate(x.toFloat(), y.toFloat()); canvas.scale(r.toFloat(), r.toFloat()); canvas.drawCircle(0f, 0f, 1f, soft); canvas.restore()
    }
    private var shine: BitmapShader? = null; private val glow = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG)
    override fun sweep(p: Pic, x: Double, y: Double, w: Double, h: Double, at: Double) {
        val b = (p as AndroidPic).bmp; val s = shine ?: BitmapShader(b, Shader.TileMode.CLAMP, Shader.TileMode.CLAMP).also { shine = it; it.setLocalMatrix(Matrix().apply { setScale((w / b.width).toFloat(), (h / b.height).toFloat()); postTranslate(x.toFloat(), y.toFloat()) }) }
        val l = hypot(h, 48.0); val nx = h / l; val ny = 48.0 / l; val half = 30.0 * nx; val my = y + h / 2; val a = (0.75 * globalAlpha * 255).roundToInt() shl 24 or 0xffffff
        val band = LinearGradient((at - nx * half).toFloat(), (my - ny * half).toFloat(), (at + nx * half).toFloat(), (my + ny * half).toFloat(), intArrayOf(0xffffff, a, 0xffffff), null, Shader.TileMode.CLAMP)
        glow.shader = ComposeShader(s, band, PorterDuff.Mode.DST_IN); canvas.drawRect((at - 56).coerceIn(x, x + w).toFloat(), y.toFloat(), (at + 56).coerceIn(x, x + w).toFloat(), (y + h).toFloat(), glow)
    }
}
