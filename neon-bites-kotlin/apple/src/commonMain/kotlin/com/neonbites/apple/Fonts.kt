package com.neonbites.apple

import org.jetbrains.skia.*

/** The two typefaces of the game, in every size it asks for. */
class Fonts(lilita: ByteArray, fredoka: ByteArray) {
    /** drop: how far below its middle the text's base line is */
    class Face(val type: Typeface, val size: Float, val drop: Float, val id: Char) {
        val font =
            Font(type, size).apply {
                isSubpixel = true
                isLinearMetrics = true
                hinting = FontHinting.NONE
                edging = FontEdging.ANTI_ALIAS
            }
    }

    private val lilita = FontMgr.default.makeFromData(Data.makeFromBytes(lilita))!!
    private val fredoka = FontMgr.default.makeFromData(Data.makeFromBytes(fredoka))!!
    private val known = HashMap<String, Face>()

    /** "600 20px Fredoka" */
    fun face(s: String): Face =
        known[s]
            ?: run {
                if (known.size > 800) known.clear()
                val size =
                    s.split(' ').firstOrNull { it.endsWith("px") }?.dropLast(2)?.toFloatOrNull()
                        ?: 16f
                (if ("Fredoka" in s) Face(fredoka, size, size * 0.369f, 'f')
                    else Face(lilita, size, size * 0.3462f, 'l'))
                    .also { known[s] = it }
            }
}
