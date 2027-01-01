package com.neonbites.app

import android.graphics.*
import com.neonbites.app.Bench.wait
import com.neonbites.engine.*
import com.neonbites.game.*
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/** How much work one picture is: number of drawing commands of each kind, and the time to give them. */
class Counter(b: Bitmap) : Canvas(b) {
    val n = java.util.TreeMap<String, Int>(); private fun c(k: String, p: Paint?) { n.merge(k, 1, Int::plus); if (p != null && p.shadowLayerRadius > 0f) n.merge("shadow $k", 1, Int::plus); if (p?.shader != null) n.merge("with gradient", 1, Int::plus) }
    override fun drawPath(q: Path, p: Paint) = c(if (p.style == Paint.Style.STROKE) "line path" else "path", p)
    override fun drawOval(o: RectF, p: Paint) = c("oval", p)
    override fun drawRoundRect(r: RectF, x: Float, y: Float, p: Paint) = c("box", p)
    override fun drawRect(r: RectF, p: Paint) = c("rect", p)
    override fun drawRect(a: Float, b: Float, d: Float, e: Float, p: Paint) = c("rect", p)
    override fun drawText(t: String, x: Float, y: Float, p: Paint) = c(if (p.style == Paint.Style.STROKE) "outline text" else "text", p)
    override fun drawBitmap(b: Bitmap, s: Rect?, d: RectF, p: Paint?) = c("picture", null)
    override fun drawCircle(x: Float, y: Float, r: Float, p: Paint) = c("cloud", p)
    override fun clipPath(p: Path): Boolean { c("clip", null); return true }
}
@RunWith(RobolectricTestRunner::class) @Config(sdk = [34], application = android.app.Application::class)
class SpeedTest {
    private fun measure(name: String) {
        val c = Counter(Bitmap.createBitmap(8, 8, Bitmap.Config.ARGB_8888)); val keep = Bench.ctx.canvas; Bench.ctx.canvas = c; repeat(400) { Bench.game.draw(Bench.ctx) }; c.n.clear(); Bench.ctx.asked = 0; Bench.ctx.fresh = 0; repeat(120) { Bench.step(); Bench.game.draw(Bench.ctx) }; val re = "${Bench.ctx.asked / 120} free shapes a frame, new ${Bench.ctx.fresh / 120.0}"; c.n.clear(); Bench.game.draw(Bench.ctx)
        val l = LongArray(200) { val t = System.nanoTime(); Bench.game.draw(Bench.ctx); System.nanoTime() - t }.sorted(); println("$name: $re ${c.n}   ${l[100] / 1000} us"); Bench.ctx.canvas = keep
    }
    @Test fun speed() {
        Bench.start(); Bench.booted(); Bench.fresh(); Save.data["owned"] = CONFIG.SHOPS.keys(); Save.data["coins"] = 900.0; App.go("title"); wait(1.0); measure("title"); App.openMap(); wait(1.0); measure("map"); App.go("upgrades"); wait(1.0); measure("upgrades")
        for (id in listOf("hotdog", "ramen", "beach")) { Save.data["difficulty"] = "hard"; Save.switchShop(id); App.startLevel(9.0); val g = App.game!!; g.introT = 0.0; g.gullT = 99.0; repeat(5) { g.spawnT = 0.0; g.update(0.016, null) }
            for (s in g.stations) if (s is CookStation) for (k in s.slots!!) (k as CookSlot).tap(g, null, null); wait(2.0); measure("$id day"); Bench.shot("speed_$id"); g.time = 20.0; wait(2.0); measure("$id night") }
        Bench.end("speed")
    }
}
