@file:OptIn(ExperimentalForeignApi::class)

package com.neonbites.app

import com.neonbites.app.Bench.ok
import com.neonbites.apple.*
import kotlin.math.*
import kotlin.test.Test
import kotlinx.cinterop.*
import platform.Foundation.*

/**
 * Lets the iPhone's own sound code play every song and every effect into a recording and listens to
 * it. tests/listen.py compares the recordings with the original files.
 */
class SoundTest {
    private fun loud(a: FloatArray, from: Double = 0.0, to: Double = 1e9): Double {
        var s = 0.0
        var n = 0
        for (i in (from * 88200).toInt() until min(a.size, (min(to, 1e4) * 88200).toInt())) {
            s += a[i] * a[i]
            n++
        }
        return sqrt(s / max(1, n))
    }

    private fun quietest(a: FloatArray, step: Double = 0.05) =
        (0 until (a.size / 88200.0 / step).toInt()).minOf { loud(a, it * step, (it + 1) * step) }

    private fun keep(name: String, a: FloatArray) {
        val n = a.size * 2
        val b = ByteArray(44 + n)
        fun put(at: Int, v: Int, k: Int) {
            for (i in 0 until k) b[at + i] = (v shr (8 * i)).toByte()
        }
        "RIFF".encodeToByteArray().copyInto(b)
        put(4, 36 + n, 4)
        "WAVEfmt ".encodeToByteArray().copyInto(b, 8)
        put(16, 16, 4)
        put(20, 1, 2)
        put(22, 2, 2)
        put(24, 44100, 4)
        put(28, 176400, 4)
        put(32, 4, 2)
        put(34, 16, 2)
        "data".encodeToByteArray().copyInto(b, 36)
        put(40, n, 4)
        for (i in a.indices) put(44 + i * 2, (a[i].coerceIn(-1f, 1f) * 32767).toInt(), 2)
        b.usePinned {
            NSData.dataWithBytes(it.addressOf(0), b.size.toULong())
                .writeToFile(System.getenv("SHOTS") + "/sound_$name.wav", true)
        }
    }

    private fun waitFor(what: () -> Boolean): Boolean {
        var n = 0
        while (!what() && n++ < 800) Thread.sleep(25)
        return what()
    }

    @Test
    fun listen() {
        files = System.getenv("FILES")!!
        val s = Sounds(record = true)
        ok("gets ready", waitFor { s.ready })
        ok("engine runs", s.works)
        val songs =
            File(files, "music/songs")
                .listFiles()!!
                .map { "song_" + it.name.removeSuffix(".m4a") }
                .sorted()
        ok("17 songs", songs.size == 17, songs.size)
        ok("silence at first", loud(s.listenFor(0.5)) == 0.0)
        for (n in songs + listOf("beach", "rush", "fry")) {
            s.loop(n, 1f)
            ok("$n loads", waitFor { s.loaded(n) })
            val a = s.listenFor(8.0)
            keep(n, a)
            ok("$n is heard", loud(a) > 0.01, loud(a))
            // the game never plays music louder than Sfx.MUSIC
            val peak = a.maxOf { abs(it) } * com.neonbites.engine.Sfx.MUSIC
            ok("$n never too loud", peak <= 1.0, peak)
            s.loop(n, 0.5f)
            s.listenFor(0.3)
            val h = s.listenFor(2.0)
            ok("$n half as loud", h.maxOf { abs(it) } <= 0.55f && loud(h) > 0.002, loud(h))
            s.loop(n, 0f)
            s.listenFor(0.05)
            ok("$n off at once", loud(s.listenFor(1.0)) < 1e-4)
            s.loop(n, 1f)
            ok("$n on again", loud(s.listenFor(4.0)) > 0.01)
            s.loop(n, 0f)
            s.listenFor(0.1)
        }
        // starting again at the end: the recording goes on past it
        for ((n, len) in listOf("fry" to 3.0, "rush" to 25.95, "song_beach" to 50.53)) {
            s.loop(n, 1f)
            waitFor { s.loaded(n) }
            val a = s.listenFor(len + 6)
            keep("${n}_repeats", a)
            ok(
                "$n goes on after the end",
                loud(a, len + 1, len + 5) > 0.01,
                loud(a, len + 1, len + 5),
            )
            s.loop(n, 0f)
            s.listenFor(0.1)
        }
        // another song: the first one stops; the sea goes on next to a song
        s.loop("song_taco", 1f)
        waitFor { s.loaded("song_taco") }
        s.listenFor(1.0)
        s.loop("song_ramen", 1f)
        waitFor { s.loaded("song_ramen") }
        ok("one song at a time", !s.loaded("song_taco") && s.loaded("song_ramen"))
        s.loop("song_ramen", 0f)
        // leaving the app and coming back
        s.loop("song_pizza", 1f)
        waitFor { s.loaded("song_pizza") }
        s.listenFor(1.0)
        s.hold(true)
        ok("quiet in the background", !s.works)
        s.play("coin", 1f, 1f)
        s.hold(false)
        ok("goes on after coming back", s.works && loud(s.listenFor(4.0)) > 0.01)
        s.loop("song_pizza", 0f)
        s.listenFor(0.1)
        val short = File(files, "snd").listFiles()!!.map { it.name.removeSuffix(".wav") }.sorted()
        ok("25 effects", short.size == 25, short.size)
        for (n in short) {
            s.play(n, 1f, 1f)
            val a = s.listenFor(2.0)
            keep("fx_$n", a)
            ok("$n is heard", loud(a) > 0.0005, loud(a))
            s.stopEffects()
            s.listenFor(0.2)
        }
        repeat(30) { s.play("coin", 0.5f, 0.8f + it * 0.03f) }
        ok("many at once", loud(s.listenFor(0.5)) > 0.001)
        s.stopEffects()
        s.listenFor(0.1)
        ok("effects stop at once", loud(s.listenFor(0.5)) < 1e-4)
        Bench.end("iPhone sound")
    }
}
