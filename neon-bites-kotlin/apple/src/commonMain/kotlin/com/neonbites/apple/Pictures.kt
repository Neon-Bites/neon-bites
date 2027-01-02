package com.neonbites.apple

import com.neonbites.engine.Pic
import org.jetbrains.skia.*

/** A picture, or a piece of one (from x, y), perhaps drawn in other colours. No copies are made. */
class SkiaPic(
    val img: Image,
    val look: ColorFilter? = null,
    val x: Int = 0,
    val y: Int = 0,
    w: Int = img.width,
    h: Int = img.height,
) : Pic(w.toDouble(), h.toDouble())

/**
 * Opens the pictures of the game. read: the bytes of a file, null if it is not there. later: does
 * work in the background and hands the result back on the main thread.
 */
class Pictures(
    val names: List<String>,
    private val read: (String) -> ByteArray?,
    private val later: (() -> SkiaPic?, (SkiaPic?) -> Unit) -> Unit,
) {
    private class Slot {
        var done = false
        var pic: SkiaPic? = null
    }

    private val have = names.toHashSet()
    private val slots = HashMap<String, Slot>()

    private fun open(name: String): SkiaPic? =
        try {
            read(name)?.let { bytes ->
                val packed = Image.makeFromEncoded(bytes)
                // unpacked here, not while the game draws
                val b = Bitmap()
                b.allocPixels(ImageInfo.makeN32Premul(packed.width, packed.height))
                Canvas(b).drawImage(packed, 0f, 0f)
                packed.close()
                b.setImmutable()
                SkiaPic(Image.makeFromBitmap(b))
            }
        } catch (e: Exception) {
            null
        }

    private fun ask(name: String): Slot =
        slots.getOrPut(name) {
            Slot().also { s ->
                later({ open(name) }) { p ->
                    if (!s.done) {
                        s.pic = p
                        s.done = true
                    }
                }
            }
        }

    fun now(name: String): SkiaPic? {
        if (name !in have) return null
        val s = ask(name)
        if (!s.done) {
            s.pic = open(name)
            s.done = true
        }
        return s.pic
    }

    fun ifReady(name: String): SkiaPic? = if (name !in have) null else ask(name).pic

    fun warm(list: List<String>) {
        for (n in list) if (n in have) ask(n)
    }

    fun forget(list: List<String>) {
        for (n in list) slots.remove(n)
    }

    fun warmed(): Double =
        if (slots.isEmpty()) 1.0 else slots.values.count { it.done }.toDouble() / slots.size

    /* every colour becomes the same mix of red, green and blue: a grey as light as the colour was */
    private val greyMix = floatArrayOf(0.213f, 0.715f, 0.072f, 0f, 0f)
    private val keepAlpha = floatArrayOf(0f, 0f, 0f, 1f, 0f)
    private val greyLook =
        ColorFilter.makeMatrix(ColorMatrix(*greyMix, *greyMix, *greyMix, *keepAlpha))

    fun tint(p: Pic, x: Double, y: Double, w: Double, h: Double, color: Int): Pic =
        (p as SkiaPic).let {
            SkiaPic(
                it.img,
                ColorFilter.makeBlend(color, BlendMode.SRC_ATOP),
                it.x + x.toInt(),
                it.y + y.toInt(),
                w.toInt(),
                h.toInt(),
            )
        }

    fun grey(p: Pic): Pic =
        (p as SkiaPic).let {
            SkiaPic(it.img, greyLook, it.x, it.y, it.width.toInt(), it.height.toInt())
        }
}
