package com.neonbites.app

import android.app.Application
import android.graphics.Bitmap
import android.graphics.Canvas
import com.neonbites.engine.*
import com.neonbites.game.*
import org.robolectric.RuntimeEnvironment
import java.io.File
import java.util.Collections

/** Plays the real game on this computer with Android's own drawing code. */
object Bench {
    val dir = File(System.getProperty("shots")!!).apply { mkdirs() }
    lateinit var phone: AndroidPlatform; lateinit var game: Shell; lateinit var ctx: AndroidCtx
    lateinit var bmp: Bitmap; var bad = 0; var n = 0; var W = 1920; var H = 1080
    fun start(w: Int = 1920, h: Int = 1080, save: String? = null) {
        val app = RuntimeEnvironment.getApplication(); if (save == null) File(app.filesDir, "save.json").delete() else File(app.filesDir, "save.json").writeText(save)
        phone = AndroidPlatform(app, soft = true); phone.clock = 1000.0; Host.os = phone; game = Shell(); ctx = AndroidCtx(phone.fonts); size(w, h)
    }
    fun size(w: Int, h: Int) { W = w; H = h; bmp = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888); ctx.canvas = Canvas(bmp); game.resize(w.toDouble(), h.toDouble()) }
    fun wait(t: Double, draw: Boolean = false) { var k = t; while (k > 0) { step(); if (draw) game.draw(ctx); k -= 1 / 60.0 } }
    fun step() { phone.clock += 1000 / 60.0; game.update(1 / 60.0) }
    fun booted() { var k = 0; while (App.screen == "loading" && k++ < 600) { step(); Thread.sleep(1) }; ok("loads", App.screen != "loading") }
    /** the same luck every time, so two pictures can be compared */
    private var luck = 7L
    fun sameLuck() { luck = 7L; dice = { luck = luck * 48271 % 2147483647; luck / 2147483647.0 } }
    fun shot(name: String) { if (dice != null) luck = 7L; bmp.eraseColor(0); game.draw(ctx); File(dir, "$name.png").outputStream().use { bmp.compress(Bitmap.CompressFormat.PNG, 100, it) } }
    fun ok(name: String, c: Boolean, x: Any? = "") { n++; if (!c) { bad++; println("FAIL $name ${str(x)}") } }
    private val s get() = minOf(W / 960.0, H / 540.0)
    fun sx(x: Double) = (W - 960 * s) / 2 + x * s
    fun sy(y: Double) = (H - 540 * s) / 2 + y * s
    fun press(x: Double, y: Double, id: Int = 0) = game.press(id, sx(x), sy(y))
    fun move(x: Double, y: Double, id: Int = 0) = game.move(id, sx(x), sy(y))
    fun lift(x: Double, y: Double, id: Int = 0) = game.lift(id, sx(x), sy(y))
    fun tap(x: Double, y: Double) { press(x, y); move(x + 1, y + 1); lift(x + 1, y + 1) }
    fun drag(a: Pair<Double, Double>, b: Pair<Double, Double>) { press(a.first, a.second); for (i in 1..4) move(a.first + (b.first - a.first) * i / 4, a.second + (b.second - a.second) * i / 4); lift(b.first, b.second) }
    fun button(l: String): Boolean {
        for (q in UI.buttons) { val b = q as Obj; if (str(b["label"]).startsWith(l) && b["disabled"] != true) { tap(b.d("x") + b.d("w") / 2, b.d("y") + b.d("h") / 2); return true } }
        ok("button $l", false, UI.buttons.map { b, _ -> (b as Obj)["label"] }); return false
    }
    fun fresh() { Save.reset(); Save.data["tut"] = true }
    fun end(name: String) { println("$name: $n checks, $bad failed" + (if (notThere.isEmpty()) "" else "   not there: $notThere")) }
}
