package com.neonbites.app

import com.neonbites.app.Bench.booted
import com.neonbites.app.Bench.ok
import com.neonbites.app.Bench.shot
import com.neonbites.app.Bench.wait
import com.neonbites.engine.*
import com.neonbites.game.*
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class) @Config(sdk = [34], application = android.app.Application::class)
class ShotsTest {
    @Test fun shots() {
        Bench.sameLuck(); Bench.start(); wait(1.0); shot("loading"); booted(); wait(0.6); shot("welcome")
        Save.data["tut"] = true; Save.data["coins"] = 700.0; App.go("title"); wait(0.8); shot("title")
        App.openMap(); wait(0.8); shot("map"); UI.openCard("pizza"); wait(0.9); shot("card"); UI.closeCard()
        for (s in listOf("upgrades", "levels", "regulars", "shop", "awards", "daily", "missions", "settings", "howto")) { App.go(s); wait(0.6); shot(s) }
        App.startLevel(8.0); val g = App.game!!; g.introT = 0.0
        repeat(4) { g.spawnT = 0.0; g.update(0.016, null) }
        for (st in (g.stations[0] as CookStation).slots!!) (st as CookSlot).tap(g, null, null)
        wait(1.6); shot("play"); g.time = 25.0; wait(1.8); shot("rush"); App.go("paused"); wait(0.5); shot("paused"); App.go("playing"); g.time = 0.01; wait(1.0); shot("results")
        Bench.end("shots")
    }
}
