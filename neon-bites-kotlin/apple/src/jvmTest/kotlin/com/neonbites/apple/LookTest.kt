package com.neonbites.apple

import com.neonbites.engine.*
import com.neonbites.game.*
import java.io.File
import org.jetbrains.skia.*
import org.junit.Assert.assertEquals
import org.junit.Test

/**
 * Plays the game with the iPhone's drawing code on this computer and makes the same pictures as
 * Android's ShotsTest. tests/compare.py then compares them.
 */
class LookTest : Platform {
    private val assets = File(System.getProperty("assets")!!)
    private val dir = File(System.getProperty("shots")!!).apply { mkdirs() }
    private val pics =
        Pictures(
            File(assets, "img")
                .list()!!
                .filter { it.endsWith(".webp") }
                .map { it.removeSuffix(".webp") },
            { File(assets, "img/$it.webp").readBytes() },
            { work, done -> done(work()) },
        )
    private var clock = 1000.0
    private var saved: String? = null

    override fun pic(name: String) = pics.now(name)

    override fun picIfReady(name: String) = pics.ifReady(name)

    override fun pictures() = pics.names

    override fun warm(names: List<String>) {}

    override fun forget(names: List<String>) = pics.forget(names)

    override fun warmed() = 1.0

    override fun tint(p: Pic, x: Double, y: Double, w: Double, h: Double, color: String) =
        pics.tint(p, x, y, w, h, color(color))

    override fun grey(p: Pic) = pics.grey(p)

    override fun readSave() = saved

    override fun writeSave(text: String) {
        saved = text
    }

    override fun millis() = clock

    override fun unixSeconds() = System.currentTimeMillis() / 1000.0

    override fun zoneMinutes() = 0.0

    override fun play(name: String, volume: Double, rate: Double) {}

    override fun stopEffects() {}

    override fun loop(name: String, volume: Double) {}

    override fun quit() {}

    private var luck = 7L
    private lateinit var game: Shell
    private lateinit var ctx: SkiaCtx
    private lateinit var page: Surface
    private var n = 0

    private fun wait(t: Double) {
        var k = t
        while (k > 0) {
            clock += 1000 / 60.0
            game.update(1 / 60.0)
            k -= 1 / 60.0
        }
    }

    private fun shot(name: String) {
        luck = 7L
        page.canvas.clear(0)
        game.draw(ctx)
        File(dir, "$name.png")
            .writeBytes(page.makeImageSnapshot().encodeToData(EncodedImageFormat.PNG)!!.bytes)
        n++
    }

    @Test
    fun shots() {
        dice = {
            luck = luck * 48271 % 2147483647
            luck / 2147483647.0
        }
        Host.os = this
        game = Shell()
        ctx =
            SkiaCtx(
                Fonts(
                    File(assets, "fonts/lilita.ttf").readBytes(),
                    File(assets, "fonts/fredoka.ttf").readBytes(),
                )
            )
        page = Surface.makeRasterN32Premul(1920, 1080)
        ctx.canvas = page.canvas
        game.resize(1920.0, 1080.0)
        wait(1.0)
        shot("loading")
        var k = 0
        while (App.screen == "loading" && k++ < 600) wait(1 / 60.0)
        assertEquals("welcome", App.screen)
        wait(0.6)
        shot("welcome")
        Save.data["tut"] = true
        Save.data["coins"] = 700.0
        App.go("title")
        wait(0.8)
        shot("title")
        App.openMap()
        wait(0.8)
        shot("map")
        UI.openCard("pizza")
        wait(0.9)
        shot("card")
        UI.closeCard()
        for (s in
            listOf(
                "upgrades",
                "levels",
                "regulars",
                "shop",
                "awards",
                "daily",
                "missions",
                "settings",
                "howto",
            )) {
            App.go(s)
            wait(0.6)
            shot(s)
        }
        App.startLevel(8.0)
        val g = App.game!!
        g.introT = 0.0
        repeat(4) {
            g.spawnT = 0.0
            g.update(0.016, null)
        }
        for (st in (g.stations[0] as CookStation).slots!!) (st as CookSlot).tap(g, null, null)
        wait(1.6)
        shot("play")
        g.time = 25.0
        wait(1.8)
        shot("rush")
        App.go("paused")
        wait(0.5)
        shot("paused")
        App.go("playing")
        g.time = 0.01
        wait(1.0)
        shot("results")
        /* a long iPhone: 2556 x 1179, with the camera in the first 177 dots from the left or the right */
        page = Surface.makeRasterN32Premul(2556, 1179)
        ctx.canvas = page.canvas
        game.resize(2556.0, 1179.0)
        for (w in listOf("title", "map")) {
            if (w == "map") App.openMap() else App.go(w)
            wait(0.8)
            shot("long_$w")
        }
        App.startLevel(8.0)
        App.game!!.introT = 0.0
        wait(1.5)
        shot("long_play")
        println("iPhone pictures: $n made")
    }
}
