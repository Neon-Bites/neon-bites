package com.neonbites.app

import android.content.Context
import android.graphics.*
import android.os.Build
import android.os.SystemClock
import com.neonbites.engine.Pic
import com.neonbites.engine.Platform
import java.io.File
import java.util.TimeZone
import java.util.concurrent.Callable
import java.util.concurrent.Executors
import java.util.concurrent.Future

/** A picture, or a piece of one (from x, y), perhaps drawn in other colours. No copies are made. */
class AndroidPic(val bmp: Bitmap, val look: ColorFilter? = null, val x: Int = 0, val y: Int = 0, w: Int = bmp.width, h: Int = bmp.height) : Pic(w.toDouble(), h.toDouble())

/** Pictures, sounds, the save file and the clock of an Android phone. */
class AndroidPlatform(private val app: Context, private val soft: Boolean = false) : Platform {
    val fonts = Fonts(app.assets)
    val sounds = Sounds(app)
    var onQuit = {}
    private val names = app.assets.list("img")!!.filter { it.endsWith(".webp") }.map { it.removeSuffix(".webp") }
    private val have = names.toHashSet()
    private val pics = HashMap<String, Future<AndroidPic?>>()
    private val pool = Executors.newFixedThreadPool(3) { r -> Thread(r, "pictures").apply { priority = Thread.NORM_PRIORITY - 1; isDaemon = true } }

    private fun open(name: String): AndroidPic? = try {
        val o = BitmapFactory.Options(); if (Build.VERSION.SDK_INT >= 28 && !soft) o.inPreferredConfig = Bitmap.Config.HARDWARE       // lives in the graphics memory only
        app.assets.open("img/$name.webp").use { BitmapFactory.decodeStream(it, null, o) }?.let { it.setHasMipMap(true); AndroidPic(it) }
    } catch (e: Exception) { null }
    private fun ask(name: String) = pics.getOrPut(name) { pool.submit(Callable { open(name) }) }
    override fun pic(name: String): Pic? = if (name !in have) null else ask(name).get()
    override fun picIfReady(name: String): Pic? = if (name !in have) null else ask(name).let { if (it.isDone) it.get() else null }
    override fun pictures(): List<String> = names
    override fun warm(names: List<String>) { for (n in names) if (n in have) ask(n) }
    override fun forget(names: List<String>) { for (n in names) pics.remove(n) }
    var patient = !soft                        // most tests do not wait for pictures
    override fun warmed(): Double = if (!patient || pics.isEmpty()) 1.0 else pics.values.count { it.isDone }.toDouble() / pics.size

    private val greyLook = ColorMatrixColorFilter(ColorMatrix().apply { setSaturation(0f) })
    override fun tint(p: Pic, x: Double, y: Double, w: Double, h: Double, color: String): Pic = (p as AndroidPic).let { AndroidPic(it.bmp, PorterDuffColorFilter(com.neonbites.engine.color(color), PorterDuff.Mode.SRC_ATOP), it.x + x.toInt(), it.y + y.toInt(), w.toInt(), h.toInt()) }
    override fun grey(p: Pic): Pic = (p as AndroidPic).let { AndroidPic(it.bmp, greyLook, it.x, it.y, it.width.toInt(), it.height.toInt()) }

    /** the same place as before the app was rebuilt in Kotlin, so the player's progress carries on */
    private val file = File(app.filesDir, "save.json")
    override fun readSave(): String? = try { file.readText() } catch (e: Exception) { null }
    override fun writeSave(text: String) { try { val t = File(app.filesDir, "save.tmp"); t.writeText(text); if (!t.renameTo(file)) file.writeText(text) } catch (e: Exception) { android.util.Log.w("NeonBites", "could not save", e) } }

    var clock = -1.0; var date = -1.0          // tests set their own time
    override fun millis() = if (clock >= 0) clock else SystemClock.elapsedRealtimeNanos() / 1e6
    override fun unixSeconds() = if (date >= 0) date else System.currentTimeMillis() / 1000.0
    override fun zoneMinutes() = TimeZone.getDefault().getOffset(System.currentTimeMillis()) / 60000.0
    override fun play(name: String, volume: Double, rate: Double) = sounds.play(name, volume.toFloat(), rate.toFloat())
    override fun stopEffects() = sounds.stopEffects()
    override fun loop(name: String, volume: Double) = sounds.loop(name, volume.toFloat())
    override fun quit() = onQuit()
}
