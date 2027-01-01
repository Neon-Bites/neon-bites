package com.neonbites.engine

/** One picture. Each phone system makes its own kind (see AndroidPic). */
abstract class Pic(val width: Double, val height: Double)

/** Everything the game needs from the phone. Android implements this; an iPhone version only has to do the same. */
interface Platform {
    fun pic(name: String): Pic?
    /** the picture if it is here already, without waiting for it */
    fun picIfReady(name: String): Pic?
    /** the names of all pictures; get some ready in the background; let go of some; how far that is, 0 to 1 */
    fun pictures(): List<String>
    fun warm(names: List<String>)
    fun forget(names: List<String>)
    fun warmed(): Double
    /** a piece of a picture with a see-through colour over it (burnt food) */
    fun tint(p: Pic, x: Double, y: Double, w: Double, h: Double, color: String): Pic?
    fun grey(p: Pic): Pic
    fun readSave(): String?
    fun writeSave(text: String)
    fun millis(): Double
    fun unixSeconds(): Double
    fun zoneMinutes(): Double
    fun play(name: String, volume: Double, rate: Double)
    fun stopEffects()
    /** how loud a repeating sound is right now; 0 stops it */
    fun loop(name: String, volume: Double)
    fun quit()
}

object Host {
    lateinit var os: Platform
    fun running(): Platform? = if (::os.isInitialized) os else null
    fun pic(name: String): Pic? = os.pic(name)
    fun tint(p: Pic, x: Double, y: Double, w: Double, h: Double, color: String) = os.tint(p, x, y, w, h, color)
    fun grey(p: Pic) = os.grey(p)
    fun readSave() = os.readSave()
    fun writeSave(text: String) = os.writeSave(text)
    fun unixSeconds() = os.unixSeconds()
    fun zoneMinutes() = os.zoneMinutes()
}

/** Which sounds play and how loud. The phone only has to play them. */
object Sfx {
    var muted = false
    var musicOff = false
    var musicVol = 0.7                 // the sliders in SETTINGS, 0 to 1
    var soundVol = 0.7
    const val MUSIC = 0.6              // loudness with the slider at 100%
    const val FRY = 0.23
    private var last = -1.0
    private var lastFry = -1.0
    private val loops = HashMap<String, Double>()
    internal var dt = 0.0
    fun unlock() {}
    fun play(name: String, rate: Double? = null) { if (!muted) Host.os.play(name, soundVol, rate ?: 1.0) }
    /** towards a loudness: slowly between two songs, at once when the player moves a slider or switches it off */
    private fun loop(name: String, to: Double, now: Boolean) {
        val v = loops[name] ?: 0.0; if (to == 0.0 && v == 0.0) return
        val n = if (now) to else if (v < to) minOf(to, v + 0.75 * dt) else maxOf(to, v - 0.75 * dt)
        if (n <= 0.0) loops.remove(name) else loops[name] = n
        if (n != v) Host.os.loop(name, n)
    }
    /** called every frame with what should be playing; quiet = the game is paused */
    fun music(track: String, quiet: Boolean = false) {
        val v = if (musicOff) 0.0 else musicVol * MUSIC; val now = v != last; last = v
        for (t in loops.keys + track) if (t != "fry") loop(t, if (t == track) v * (if (quiet) 0.4 else 1.0) else 0.0, now || v == 0.0)
    }
    fun fry(on: Boolean) {
        if (muted) Host.os.stopEffects()
        val v = if (muted) 0.0 else soundVol * FRY; val now = v != lastFry; lastFry = v
        loop("fry", if (on) v else 0.0, now || v == 0.0)
    }
}
