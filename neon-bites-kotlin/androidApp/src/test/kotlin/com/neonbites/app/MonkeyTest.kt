package com.neonbites.app

import com.neonbites.app.Bench.booted
import com.neonbites.app.Bench.button
import com.neonbites.app.Bench.drag
import com.neonbites.app.Bench.fresh
import com.neonbites.app.Bench.game
import com.neonbites.app.Bench.lift
import com.neonbites.app.Bench.move
import com.neonbites.app.Bench.ok
import com.neonbites.app.Bench.press
import com.neonbites.app.Bench.step
import com.neonbites.app.Bench.tap
import com.neonbites.app.Bench.wait
import com.neonbites.engine.*
import com.neonbites.game.*
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import java.io.File
import kotlin.math.abs
import kotlin.random.Random

@RunWith(RobolectricTestRunner::class) @Config(sdk = [34], application = android.app.Application::class)
class MonkeyTest {
    /** wild tapping and dragging with up to three fingers, everything drawn, on different screen shapes */
    private fun monkey(seed: Int, w: Int, h: Int) {
        Bench.start(w, h); booted(); fresh(); val r = Random(seed); Save.data["owned"] = CONFIG.SHOPS.keys(); Save.data["coins"] = 5000.0; val log = ArrayDeque<String>(); val seen = HashMap<String, Int>()
        try { for (i in 0 until 2000) {
            seen.merge(App.screen, 1, Int::plus)
            if (i % 200 == 0) { Save.data["difficulty"] = listOf("easy", "normal", "hard")[r.nextInt(3)]; Save.switchShop(str(CONFIG.SHOPS.keys()[r.nextInt(17)])); App.startLevel(1.0 + r.nextInt(20)); App.game!!.introT = 0.0 }
            val x = r.nextDouble(-60.0, 1020.0); val y = r.nextDouble(-20.0, 560.0); val f = r.nextInt(3); val what = r.nextInt(12)
            log.addLast("$what ${x.toInt()} ${y.toInt()} $f"); if (log.size > 6) log.removeFirst()
            when (what) { 0, 1, 2 -> tap(x, y); 3, 4 -> press(x, y, f); 5, 6 -> move(x, y, f); 7 -> lift(x, y, f); 8 -> { val b = UI.buttons; if (b.count > 0 && r.nextInt(4) == 0) { val q = b[r.nextInt(b.count)] as Obj; if (q["disabled"] != true) tap(q.d("x") + 3, q.d("y") + 3) } }
                9 -> { val g = App.game; if (g != null && App.screen == "playing" && g.customers.count > 0) { val c = g.customers[r.nextInt(g.customers.count)] as Customer; drag(100.0 + r.nextInt(700) to 300.0, num(c.x) to 150.0) } }
                10 -> if (r.nextInt(30) == 0) game.back(); 11 -> if (r.nextInt(40) == 0) game.pause() }
            repeat(1 + r.nextInt(6)) { step() }; if (i % 10 == 0) { game.draw(Bench.ctx); val d = Bench.bmp.getPixel(Bench.W / 2, Bench.H / 2); if (d ushr 24 != 255) ok("something is drawn", false, "$i ${App.screen}") }
            val c = num(Save.data["coins"]); if (c.isNaN() || c < 0) { ok("coins make sense", false, c); break }
        }; ok("survives", true) } catch (e: Throwable) { ok("monkey $seed on ${App.screen}", false, "$e\n${log.joinToString()}\n" + e.stackTrace.take(9).joinToString("\n")) }
        Bench.end("monkey $seed $w x $h ${seen.toSortedMap()}")
    }
    @Test fun m1() = monkey(1, 1200, 540)
    @Test fun m2() = monkey(2, 960, 540)
    @Test fun m3() = monkey(3, 1024, 768)
    @Test fun m4() = monkey(4, 1280, 576)
    @Test fun m5() = monkey(5, 1170, 540)
    @Test fun m6() = monkey(6, 800, 480)
}
