package com.neonbites.apple

import com.neonbites.engine.*
import com.neonbites.engine.color as colorOf
import kotlin.math.*
import org.jetbrains.skia.*
import org.jetbrains.skia.shaper.Shaper

/* the steps of a shape */
private const val MOVE = 1
private const val LINE = 2
private const val QUAD = 3
private const val CUBIC = 4
private const val CLOSE = 5
private const val OVAL = 6
private const val BOX = 7

/* what a shape is when it has only one part */
private const val ONE_OVAL = 1
private const val ONE_BOX = 2

/** adds a number to the fingerprint of a shape */
private fun mix(key: Long, x: Long): Long {
    val k = (key xor x) * 1099511628211L
    return k xor (k ushr 29)
}

private const val EMPTY = -3750763034362895579L

private const val BLACK = -0x1000000

/**
 * Puts the game's drawing on a Skia canvas. The same steps as AndroidCtx, because Android draws
 * with Skia too.
 */
class SkiaCtx(private val fonts: Fonts) : Ctx() {
    lateinit var canvas: Canvas
    private var base = 0
    private val fill =
        Paint().apply {
            isAntiAlias = true
            isDither = true
        }
    private val line =
        Paint().apply {
            isAntiAlias = true
            isDither = true
            mode = PaintMode.STROKE
        }
    private val image = Paint().apply { isAntiAlias = true }
    private val letters = Paint().apply { isAntiAlias = true }
    private val smooth = FilterMipmap(FilterMode.LINEAR, MipmapMode.LINEAR)

    /* a path that is one oval or one box is drawn as that: much faster than a free shape */
    private class Box(
        var left: Float = 0f,
        var top: Float = 0f,
        var right: Float = 0f,
        var bottom: Float = 0f,
    ) {
        fun set(l: Float, t: Float, r: Float, b: Float) {
            left = l
            top = t
            right = r
            bottom = b
        }
    }

    private var parts = 0
    private var only = 0
    private val box = Box()
    private var rx = 0f
    private var ry = 0f
    private val tmp = Box()

    override fun onBegin(s: Double, x: Double, y: Double) {
        base = canvas.save()
        canvas.translate(x.toFloat(), y.toFloat())
        canvas.scale(s.toFloat(), s.toFloat())
    }

    override fun onEnd() {
        canvas.restoreToCount(base)
    }

    override fun onSave() {
        canvas.save()
    }

    override fun onRestore() {
        canvas.restore()
    }

    override fun onTranslate(x: Double, y: Double) {
        canvas.translate(x.toFloat(), y.toFloat())
    }

    override fun onScale(x: Double, y: Double) {
        canvas.scale(x.toFloat(), y.toFloat())
    }

    override fun onRotate(r: Double) {
        canvas.rotate((r * 180 / PI).toFloat())
    }

    /* A free shape is written down first and only made when it is new. The same shape in the next
    frame is the same Path, so the graphics chip can reuse its work. */
    private var ops = ByteArray(256)
    private var nOps = 0
    private var nums = FloatArray(1024)
    private var nNums = 0
    private var mark = 0L
    private val made = HashMap<Long, Path>()

    private fun op(o: Int) {
        if (nOps == ops.size) ops = ops.copyOf(nOps * 2)
        ops[nOps++] = o.toByte()
        mark = mix(mark, o.toLong())
    }

    private fun num(x: Float) {
        if (nNums == nums.size) nums = nums.copyOf(nNums * 2)
        nums[nNums++] = x
        mark = mix(mark, x.toRawBits().toLong())
    }

    private fun num(x: Double) = num(x.toFloat())

    private fun shape(shift: Mat?, evenOdd: Boolean = false): Path {
        var key = mark * 2 + (if (evenOdd) 1 else 0)
        if (shift != null) {
            for (q in doubleArrayOf(shift.a, shift.b, shift.c, shift.d, shift.e, shift.f)) {
                key = mix(key, q.toFloat().toRawBits().toLong())
            }
        }
        return made[key]
            ?: build().also {
                if (evenOdd) it.fillMode = PathFillMode.EVEN_ODD
                if (shift != null) it.transform(matrix(shift))
                if (made.size > 800) made.clear()
                made[key] = it
            }
    }

    private fun build(): Path {
        val p = Path()
        var i = 0
        val f = nums
        for (k in 0 until nOps) when (ops[k].toInt()) {
            MOVE -> {
                p.moveTo(f[i], f[i + 1])
                i += 2
            }
            LINE -> {
                p.lineTo(f[i], f[i + 1])
                i += 2
            }
            QUAD -> {
                p.quadTo(f[i], f[i + 1], f[i + 2], f[i + 3])
                i += 4
            }
            CUBIC -> {
                p.cubicTo(f[i], f[i + 1], f[i + 2], f[i + 3], f[i + 4], f[i + 5])
                i += 6
            }
            CLOSE -> p.closePath()
            OVAL -> {
                p.addOval(Rect(f[i], f[i + 1], f[i + 2], f[i + 3]))
                i += 4
            }
            BOX -> {
                if (f[i + 4] > 0f)
                    p.addRRect(
                        RRect.makeLTRB(f[i], f[i + 1], f[i + 2], f[i + 3], f[i + 4], f[i + 5])
                    )
                else p.addRect(Rect(f[i], f[i + 1], f[i + 2], f[i + 3]))
                i += 6
            }
        }
        return p
    }

    override fun pathReset() {
        nOps = 0
        nNums = 0
        mark = EMPTY
        parts = 0
        only = 0
    }

    private fun open() {
        if (parts == 1 && only != 0) addOnly()
        parts += 2
        only = 0
    }

    private fun addOnly() {
        op(if (only == ONE_OVAL) OVAL else BOX)
        num(box.left)
        num(box.top)
        num(box.right)
        num(box.bottom)
        if (only == ONE_BOX) {
            num(rx)
            num(ry)
        }
        only = 0
    }

    override fun pathMove(x: Double, y: Double) {
        open()
        op(MOVE)
        num(x)
        num(y)
    }

    override fun pathLine(x: Double, y: Double) {
        open()
        op(LINE)
        num(x)
        num(y)
    }

    override fun pathQuad(cx: Double, cy: Double, x: Double, y: Double) {
        open()
        op(QUAD)
        num(cx)
        num(cy)
        num(x)
        num(y)
    }

    override fun pathCubic(cx: Double, cy: Double, dx: Double, dy: Double, x: Double, y: Double) {
        open()
        op(CUBIC)
        num(cx)
        num(cy)
        num(dx)
        num(dy)
        num(x)
        num(y)
    }

    override fun pathClose() {
        if (only == 0) op(CLOSE)
    }

    override fun pathOval(x: Double, y: Double, rx: Double, ry: Double) {
        val first = parts == 0
        if (!first) open()
        parts++
        box.set((x - rx).toFloat(), (y - ry).toFloat(), (x + rx).toFloat(), (y + ry).toFloat())
        only = ONE_OVAL
        if (!first) addOnly()
    }

    override fun pathBox(x: Double, y: Double, w: Double, h: Double, r: Double) {
        val first = parts == 0
        if (!first) open()
        parts++
        box.set(x.toFloat(), y.toFloat(), (x + w).toFloat(), (y + h).toFloat())
        rx = r.toFloat()
        ry = rx
        only = ONE_BOX
        if (!first) addOnly()
    }

    private fun matrix(m: Mat) =
        Matrix33(
            m.a.toFloat(),
            m.c.toFloat(),
            m.e.toFloat(),
            m.b.toFloat(),
            m.d.toFloat(),
            m.f.toFloat(),
            0f,
            0f,
            1f,
        )

    private fun paintPath(shift: Mat?, p: Paint, evenOdd: Boolean = false) {
        if (only != 0) {
            if (shift == null) {
                shape(box, rx, ry, p)
                return
            }
            if (shift.b == 0.0 && shift.c == 0.0) {
                val x0 = (shift.a * box.left + shift.e).toFloat()
                val x1 = (shift.a * box.right + shift.e).toFloat()
                val y0 = (shift.d * box.top + shift.f).toFloat()
                val y1 = (shift.d * box.bottom + shift.f).toFloat()
                tmp.set(min(x0, x1), min(y0, y1), max(x0, x1), max(y0, y1))
                shape(tmp, rx * abs(shift.a).toFloat(), ry * abs(shift.d).toFloat(), p)
                return
            }
            addOnly()
            parts = 2
        }
        val path = shape(shift, evenOdd)
        cast(p) { canvas.drawPath(path, it) }
    }

    private fun shape(b: Box, rx: Float, ry: Float, p: Paint) {
        val kind = only
        val r =
            Rect(
                min(b.left, b.right),
                min(b.top, b.bottom),
                max(b.left, b.right),
                max(b.top, b.bottom),
            )
        cast(p) {
            if (kind == ONE_OVAL) canvas.drawOval(r, it)
            else if (rx > 0f)
                canvas.drawRRect(RRect.makeLTRB(r.left, r.top, r.right, r.bottom, rx, ry), it)
            else canvas.drawRect(r, it)
        }
    }

    /* ---------- shadows: the same shape, blurred and in one colour, underneath ---------- */
    private val dark = Paint().apply { isAntiAlias = true }
    private val blurs = HashMap<Int, MaskFilter>()

    private inline fun cast(p: Paint, draw: (Paint) -> Unit) {
        if (shadowBlur > 0.0) {
            val c = fade(colorOf(shadowColor), min(globalAlpha, 0.99))
            val k = (shadowBlur * 20).roundToInt()
            dark.color = c
            dark.mode = p.mode
            if (p === line) {
                dark.strokeWidth = p.strokeWidth
                dark.strokeCap = p.strokeCap
                dark.strokeJoin = p.strokeJoin
                dark.strokeMiter = p.strokeMiter
            }
            dark.maskFilter =
                blurs.getOrPut(k) {
                    MaskFilter.makeBlur(
                        FilterBlurMode.NORMAL,
                        max(0.1, shadowBlur * 0.5 + 0.5).toFloat(),
                    )
                }
            canvas.save()
            canvas.translate(0f, shadowOffsetY.toFloat())
            draw(dark)
            canvas.restore()
        }
        draw(p)
    }

    /* ---------- colours ---------- */
    private fun fade(c: Int, a: Double): Int =
        if (a >= 0.999) c
        else (((c ushr 24) * a).roundToInt().coerceIn(0, 255) shl 24) or (c and 0xffffff)

    /** for darkening: a see-through colour becomes a lighter solid one */
    private fun onWhite(c: Int, a: Double): Int {
        val k = (c ushr 24) / 255.0 * a
        fun part(at: Int): Int {
            val v = (c ushr at) and 255
            return (255.0 + (v - 255) * k).roundToInt().coerceIn(0, 255) shl at
        }
        return (255 shl 24) or part(16) or part(8) or part(0)
    }

    private val shaders = HashMap<Long, Shader>()

    private fun shader(g: Grad, dark: Boolean): Shader {
        val key = if (dark) g.key * 31 + (globalAlpha * 100).roundToInt() + 1 else g.key
        return shaders[key]
            ?: run {
                if (shaders.size > 1500) shaders.clear()
                val n = max(2, g.n)
                val c =
                    IntArray(n) {
                        val q = g.colors[min(it, max(0, g.n - 1))]
                        if (dark) onWhite(q, globalAlpha) else q
                    }
                val from = if (g.radial) (g.r0 / max(g.x1, 0.001)).toFloat() else 0f
                val p =
                    FloatArray(n) {
                        val q = if (it < g.n) g.at[it] else 1f
                        from + (1f - from) * q
                    }
                (if (g.radial)
                        Shader.makeRadialGradient(
                            g.x0.toFloat(),
                            g.y0.toFloat(),
                            max(g.x1, 0.001).toFloat(),
                            c,
                            p,
                        )
                    else
                        Shader.makeLinearGradient(
                            g.x0.toFloat(),
                            g.y0.toFloat(),
                            g.x1.toFloat(),
                            g.y1.toFloat(),
                            c,
                            p,
                        ))
                    .also { shaders[key] = it }
            }
    }

    private fun dress(p: Paint, style: Any?) {
        val dark = globalCompositeOperation == "multiply"
        if (style is Grad) {
            p.shader = shader(style, dark)
            p.color = if (dark) BLACK else fade(BLACK, globalAlpha)
        } else {
            p.shader = null
            val c = colorOf(style as String)
            p.color = if (dark) onWhite(c, globalAlpha) else fade(c, globalAlpha)
        }
        p.blendMode =
            if (dark) BlendMode.MULTIPLY
            else if (globalCompositeOperation == "lighter") BlendMode.PLUS else BlendMode.SRC_OVER
    }

    private fun pen() {
        line.strokeWidth = lineWidth.toFloat()
        line.strokeCap =
            if (lineCap == "round") PaintStrokeCap.ROUND
            else if (lineCap == "square") PaintStrokeCap.SQUARE else PaintStrokeCap.BUTT
        line.strokeJoin =
            if (lineJoin == "round") PaintStrokeJoin.ROUND
            else if (lineJoin == "bevel") PaintStrokeJoin.BEVEL else PaintStrokeJoin.MITER
        line.strokeMiter = 10f
    }

    override fun doFill(shift: Mat?, evenOdd: Boolean) {
        if (parts == 0) return
        dress(fill, fillStyle)
        paintPath(shift, fill, evenOdd)
    }

    override fun doStroke(shift: Mat?) {
        if (parts == 0 || lineWidth <= 0.0) return
        dress(line, strokeStyle)
        pen()
        paintPath(shift, line)
    }

    override fun doClip(shift: Mat?) {
        if (only != 0) {
            addOnly()
            parts = 2
        }
        canvas.clipPath(shape(shift), true)
    }

    override fun doRect(x: Double, y: Double, w: Double, h: Double, line: Boolean) {
        val p = if (line) this.line else fill
        dress(p, if (line) strokeStyle else fillStyle)
        if (line) pen()
        val r =
            Rect(
                min(x, x + w).toFloat(),
                min(y, y + h).toFloat(),
                max(x, x + w).toFloat(),
                max(y, y + h).toFloat(),
            )
        cast(p) { canvas.drawRect(r, it) }
    }

    /* ---------- lettering ---------- */
    private val shaper = Shaper.make()
    private val lines = HashMap<String, TextLine>()

    /** a word is laid out once and then kept */
    private fun lay(f: Fonts.Face, s: String): TextLine {
        val k = "${f.id}${f.size} $s"
        return lines[k]
            ?: run {
                if (lines.size > 1500) lines.clear()
                shaper.shapeLine(s, f.font).also { lines[k] = it }
            }
    }

    override fun textWidth(s: String) =
        if (s.isEmpty()) 0.0 else lay(fonts.face(font), s).width.toDouble()

    override fun doText(s: String, x: Double, y: Double, line: Boolean) {
        if (s.isEmpty()) return
        val f = fonts.face(font)
        val t = lay(f, s)
        val w = if (textAlign == "left") 0f else t.width
        val p = letters
        val st = if (line) strokeStyle else fillStyle
        if (st is Grad) {
            p.shader = shader(st, false)
            p.color = fade(BLACK, globalAlpha)
        } else {
            p.shader = null
            p.color = fade(colorOf(st as String), globalAlpha)
        }
        if (line) {
            p.mode = PaintMode.STROKE
            p.strokeWidth = lineWidth.toFloat()
            p.strokeJoin = PaintStrokeJoin.ROUND
        } else p.mode = PaintMode.FILL
        canvas.drawTextLine(
            t,
            x.toFloat() -
                (if (textAlign == "center") w / 2 else if (textAlign == "right") w else 0f),
            y.toFloat() + (if (textBaseline == "middle") f.drop else 0f),
            p,
        )
    }

    /* ---------- pictures ---------- */
    override fun doImage(
        p: Pic,
        sx: Double,
        sy: Double,
        sw: Double,
        sh: Double,
        x: Double,
        y: Double,
        w: Double,
        h: Double,
    ) {
        val a = p as SkiaPic
        val from =
            Rect(
                (a.x + sx.roundToInt()).toFloat(),
                (a.y + sy.roundToInt()).toFloat(),
                (a.x + (sx + sw).roundToInt()).toFloat(),
                (a.y + (sy + sh).roundToInt()).toFloat(),
            )
        image.colorFilter = a.look
        image.alpha = (globalAlpha * 255).roundToInt().coerceIn(0, 255)
        image.blendMode =
            if (globalCompositeOperation == "lighter") BlendMode.PLUS else BlendMode.SRC_OVER
        canvas.drawImageRect(
            a.img,
            from,
            Rect(x.toFloat(), y.toFloat(), (x + w).toFloat(), (y + h).toFloat()),
            smooth,
            image,
            true,
        )
    }

    private val soft = Paint().apply { isAntiAlias = true }
    private val clouds = HashMap<String, Shader>()

    override fun puff(x: Double, y: Double, r: Double, c: String) {
        if (r <= 0.0 || globalAlpha < 0.003) return
        val k = colorOf(c) and 0xffffff
        soft.shader =
            clouds.getOrPut(c) {
                Shader.makeRadialGradient(
                    0f,
                    0f,
                    1f,
                    intArrayOf((163 shl 24) or k, (95 shl 24) or k, k),
                    floatArrayOf(0f, 0.5f, 1f),
                )
            }
        soft.color = fade(BLACK, globalAlpha)
        canvas.save()
        canvas.translate(x.toFloat(), y.toFloat())
        canvas.scale(r.toFloat(), r.toFloat())
        canvas.drawCircle(0f, 0f, 1f, soft)
        canvas.restore()
    }

    private var shine: Shader? = null
    private val glow = Paint().apply { isAntiAlias = true }

    override fun sweep(p: Pic, x: Double, y: Double, w: Double, h: Double, at: Double) {
        val b = (p as SkiaPic).img
        val s =
            shine
                ?: b.makeShader(
                        FilterTileMode.CLAMP,
                        FilterTileMode.CLAMP,
                        SamplingMode.LINEAR,
                        Matrix33(
                            (w / b.width).toFloat(),
                            0f,
                            x.toFloat(),
                            0f,
                            (h / b.height).toFloat(),
                            y.toFloat(),
                            0f,
                            0f,
                            1f,
                        ),
                    )
                    .also { shine = it }
        val l = hypot(h, 48.0)
        val nx = h / l
        val ny = 48.0 / l
        val half = 30.0 * nx
        val my = y + h / 2
        val a = (0.75 * globalAlpha * 255).roundToInt() shl 24 or 0xffffff
        val band =
            Shader.makeLinearGradient(
                (at - nx * half).toFloat(),
                (my - ny * half).toFloat(),
                (at + nx * half).toFloat(),
                (my + ny * half).toFloat(),
                intArrayOf(0xffffff, a, 0xffffff),
                floatArrayOf(0f, 0.5f, 1f),
            )
        val both = Shader.makeBlend(BlendMode.DST_IN, s, band)
        glow.shader = both
        canvas.drawRect(
            Rect(
                (at - 56).coerceIn(x, x + w).toFloat(),
                y.toFloat(),
                (at + 56).coerceIn(x, x + w).toFloat(),
                (y + h).toFloat(),
            ),
            glow,
        )
        both.close()
        band.close()
    }
}
