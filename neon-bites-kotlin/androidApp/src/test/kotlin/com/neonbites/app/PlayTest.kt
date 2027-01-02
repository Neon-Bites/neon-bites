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

/** Listens to what the phone is told to play. */
class Ears(p: AndroidPlatform) : Platform by p {
    val loud = HashMap<String, Double>(); val heard = ArrayList<String>()
    override fun play(name: String, volume: Double, rate: Double) { heard.add(name) }
    override fun loop(name: String, volume: Double) { if (volume > 0) loud[name] = volume else loud.remove(name) }
}

@RunWith(RobolectricTestRunner::class) @Config(sdk = [34], application = android.app.Application::class)
class PlayTest {
    private fun kitchen(shop: String = "hotdog", level: Double = 1.0): Game { App.go("title"); Save.data["owned"] = CONFIG.SHOPS.keys(); Save.switchShop(shop); App.startLevel(level); val g = App.game!!; g.introT = 0.0; g.spawnT = 99.0; g.gullT = 99.0; return g }
    private val MX get() = num(UI.mapX); private val MY get() = num(UI.mapY); private val MZ get() = num(UI.mapZ)

    @Test fun buy() {
        Bench.start(); booted(); ok("new player sees welcome", App.screen == "welcome", App.screen)
        for (k in CONFIG.SHOPS.keys()) {
            val id = str(k); if (id == "hotdog") continue
            val sh = CONFIG.SHOPS.o(id); fresh(); Save.data["coins"] = sh.d("cost"); App.go("title"); App.openMap(); UI.mapZ = 1.0; UI.centerMap(id); UI.build(null); wait(0.05)
            val m = sh.o("map"); tap((m.d("x") - MX) * MZ, (m.d("y") - 50 - MY) * MZ); ok("card opens $id", UI.shopCard?.s("id") == id); wait(0.05)
            button("BUY FOR"); ok("bought $id", Save.owns(id) && Save.data["shop"] == id && num(Save.data["coins"]) == 0.0, toJson(Save.data)); wait(0.05)
            button("START COOKING"); wait(0.1); ok("plays $id", App.screen == "playing" && same(CONFIG.shop()["main"], sh["main"]), App.screen)
        }
        fresh(); Save.data["coins"] = 100.0; App.go("title"); App.openMap(); UI.centerMap("donut"); UI.openCard("donut"); ok("too poor", (UI.buttons[0] as Obj)["disabled"] == true); UI.closeCard()
        val x0 = MX; val y0 = MY; press(480.0, 200.0); for (i in 0..5) { move(480.0 - i * 20, 200.0 - i * 10); step() }; lift(380.0, 150.0); ok("map drags both ways", MX != x0 && MY != y0 && UI.shopCard == null)
        wait(2.0); val z0 = MZ; press(400.0, 270.0); press(560.0, 270.0, 1); for (i in 0..5) { move(560.0 + i * 12, 270.0, 1); step() }; ok("pinch zooms", MZ > z0, "$z0 ${MZ}")
        lift(620.0, 270.0, 1); for (i in 0..2) { move(400.0 + i * 14, 270.0); step() }; lift(428.0, 270.0); val at = MX to MY; wait(0.4); ok("map stays put after a pinch", at == MX to MY)
        // the spot between the fingers must stay under the fingers
        UI.setZoom(1.0, 480.0, 270.0); UI.centerMap("ramen"); UI.build(null); val wx = MX + 480 / MZ; val wy = MY + 270 / MZ; var off = 0.0
        for (z in listOf(1.05, 1.1, 1.2, 1.3, 1.2, 1.1)) { UI.setZoom(z, 480.0, 270.0); off = maxOf(off, abs(MX + 480 / MZ - wx), abs(MY + 270 / MZ - wy)) }; ok("shops do not wander while zooming", off < 0.01, off)
        App.go("title"); Save.data["coins"] = 100.0; App.go("upgrades"); wait(0.05); val b = UI.buttons[0] as Obj; tap(b.d("x") + b.d("w") / 2, b.d("y") + b.d("h") / 2); ok("bought upgrade", num(Save.data["coins"]) < 100, toJson(Save.data))
        Bench.end("buy")
    }

    @Test fun saveAndBack() {
        Bench.start(); booted(); fresh(); Save.data["coins"] = 2300.0; App.go("title"); App.openMap(); UI.openCard("pizza"); wait(0.05); button("BUY FOR"); Save.data.o("stars")["3"] = 2.0; Save.write()
        val f = File(RuntimeEnvironment.getApplication().filesDir, "save.json"); ok("file", f.exists()); val text = f.readText(); val kept = num(Save.data["coins"])
        Bench.start(save = text); booted(); ok("title or gift, not welcome", App.screen == "title" || App.screen == "daily", App.screen); ok("coins", num(Save.data["coins"]) == kept, Save.data["coins"]); ok("pizza kept", Save.owns("pizza") && Save.data["shop"] == "pizza"); ok("stars kept", num(Save.data.o("stars")["3"]) == 2.0)
        App.startLevel(1.0); wait(0.3); ok("plays", App.screen == "playing"); game.back(); ok("back pauses", App.screen == "paused", App.screen); game.back(); ok("back to title", App.screen == "title", App.screen)
        App.openMap(); UI.openCard("taco"); game.back(); ok("back closes the card", App.screen == "map" && UI.shopCard == null); game.back(); ok("and leaves the map", App.screen == "title"); var left = false; Bench.phone.onQuit = { left = true }; game.back(); ok("back on the title leaves the app", left)
        // the app goes to the background in the middle of dragging
        val g = kitchen(); (g.stations[0] as CookStation).let { s -> val k = s.slots!![0] as CookSlot; k.tap(g, null, null); var n = 0; while (k.state != "done" && n++ < 1200) { if (k.state == "flip") k.tap(g, null, null); step() }; press(num(k.x), num(k.y)); move(400.0, 300.0); step(); ok("holds food", g.hands.count == 1, "${k.state} ${g.hands.count}") }
        game.pause(); ok("paused and let go", App.screen == "paused" && g.hands.count == 0); game.draw(Bench.ctx); lift(400.0, 300.0); step(); button("RESUME"); ok("goes on", App.screen == "playing", App.screen)
        // broken or half written files must never stop the game from starting
        for ((name, t) in listOf("empty" to "", "half" to text.take(text.length / 2), "nonsense" to "%%&&", "list" to "[1,2]", "number" to "5", "null" to "null", "empty record" to "{}", "strange" to """{"coins":"abc","owned":5,"stars":null,"shop":"nowhere"}""")) try {
            Bench.start(save = t); booted(); App.go("title"); wait(0.1); game.draw(Bench.ctx); App.openMap(); wait(0.1); game.draw(Bench.ctx); App.startLevel(1.0); wait(1.0); game.draw(Bench.ctx); ok("$name save plays", App.screen == "playing") } catch (e: Throwable) { ok("$name save", false, "$e ${e.stackTrace.take(4)}") }
        Bench.end("save and back")
    }

    /** opening the app must never wait for a picture, and the bar must not finish before the pictures are there */
    @Test fun opening() {
        Bench.start(); val real = Bench.phone; var waits = 0; var early = 0; real.patient = true
        Host.os = object : Platform by real { override fun pic(name: String): Pic? { if (App.loading != null) waits++; return real.pic(name) } }
        val t0 = System.nanoTime(); Bench.game = Shell(); Bench.size(960, 540); val made = (System.nanoTime() - t0) / 1000000; var k = 0
        while (App.screen == "loading" && k++ < 2000) { step(); if (k % 10 == 1) game.draw(Bench.ctx); if (App.screen != "loading" && real.warmed() < 1.0) early++; Thread.sleep(4) }
        ok("no waiting for pictures", waits == 0, waits); ok("all pictures are there when the bar is full", early == 0 && App.screen == "welcome", App.screen); println("ready to draw after $made ms, loading took ${k / 60.0} s of game time")
        Bench.end("opening")
    }

    @Test fun sound() {
        Bench.start(); val ears = Ears(Bench.phone); Host.os = ears; Sfx.muted = false; Sfx.musicOff = false; Sfx.musicVol = 0.7; Sfx.soundVol = 0.7; booted(); fresh(); App.go("title")
        Sfx.musicOff = true; step(); step(); Sfx.musicOff = false          // the game only passes on changes, and the test before this one may have left the music on
        wait(1.0); val on = { n: String -> (ears.loud[n] ?: 0.0) > 0 }
        ok("menu music", on("beach") && ears.loud.keys.none { it.startsWith("song_") }, ears.loud)
        var g = kitchen(); wait(1.5); ok("kitchen music", on("song_hotdog") && !on("beach"), ears.loud); ok("no frying yet", !on("fry"))
        ((g.stations[0] as CookStation).slots!![0] as CookSlot).tap(g, null, null); wait(0.5); ok("frying", on("fry")); App.go("paused"); wait(1.0); ok("quieter in pause", ears.loud["song_hotdog"]!! < 0.2 && !on("fry"), ears.loud)
        button("SETTINGS"); wait(0.6); tap(660.0, 220.0); step(); step(); ok("music off at once", Sfx.musicOff && !on("song_hotdog") && Save.data["musicOff"] == true, ears.loud)
        tap(660.0, 220.0); step(); step(); ok("back at once", abs((ears.loud["song_hotdog"] ?: 0.0) - 0.168) < 0.01 || abs((ears.loud["song_hotdog"] ?: 0.0) - 0.42) < 0.01, ears.loud)
        press(507.0, 222.0); move(400.0, 230.0); move(378.0, 260.0); wait(0.1); ok("slider follows", abs(Sfx.musicVol - 0.25) < 0.01, Sfx.musicVol); lift(378.0, 260.0); ok("kept", num(Save.data["musicVol"]) == Sfx.musicVol)
        tap(306.0, 332.0); wait(0.1); ok("sound slider to nothing", Sfx.muted && !Sfx.musicOff); ears.heard.clear(); Sfx.play("coin"); ok("silent", ears.heard.isEmpty()); tap(660.0, 330.0); wait(0.1); ok("on again is audible", !Sfx.muted && Sfx.soundVol == 0.7); game.back(); ok("back to pause", App.screen == "paused")
        App.go("playing"); g.time = 5.0; wait(1.5); ok("rush music", on("rush") && !on("song_hotdog"), ears.loud)
        for (k in CONFIG.SHOPS.keys()) { g = kitchen(str(k)); wait(1.5); ok("song $k", on("song_$k") && ears.loud.keys.count { it.startsWith("song_") } == 1, ears.loud) }
        val files = RuntimeEnvironment.getApplication().assets; val wavs = files.list("snd")!!.toSet(); val songs = files.list("snd/songs")!!.toSet()
        for (k in CONFIG.SHOPS.keys()) ok("file of song $k", "$k.ogg" in songs); for (k in listOf("beach", "rush", "fry")) ok("file $k", "$k.ogg" in wavs)
        for (n in listOf("tap", "nope", "sizzle", "flip", "ding", "place", "pour", "squish", "trash", "serve", "coin", "cash", "burn", "cold", "gull", "angry", "fever", "win", "lose", "award", "door", "star", "tick", "critic", "whoosh")) ok("file $n", "$n.wav" in wavs)
        Bench.end("sound")
    }

    /** hot dog and cola in the right order open the cheat menu; every cheat works and can be switched off */
    @Test fun cheats() {
        Bench.start(1920, 1080); booted(); fresh(); App.go("title"); wait(0.3)
        val order = { o: String -> for (c in o) { if (c == 'd') tap(250.0, 424.0) else tap(388.0, 430.0); wait(0.15) } }
        order("dcdcdc"); ok("wrong order", App.screen == "title", App.screen); wait(2.2); order("ddcdcc"); ok("opens", App.screen == "cheats", App.screen); wait(0.6)
        for (i in 0 until 12) { val at = Secrets.spotOf(i.toDouble()) as Arr; tap(num(at[0]) + 235, num(at[1]) + 56); wait(0.05) }; Bench.shot("cheats")
        ok("shells", Save.data.d("coins") == 10000.0, Save.data["coins"]); ok("all restaurants", Save.data.a("owned").len == 17.0, Save.data.a("owned").len); ok("5 stars", num(Reviews.rep(null)) == 5.0); ok("boosts", Boosts.have("gold") == 9.0 && Boosts.have("calm") == 9.0)
        Save.write(); Save.load(); ok("cheats kept", Secrets.on("burn") && Secrets.on("money"))
        val g = kitchen("beach"); g.introT = 0.0; val k = (g.stations[0] as CookStation).slots!![0] as CookSlot; k.tap(g, null, null); wait(15.0); if (k.state == "flip") { k.tap(g, null, null); wait(15.0) }
        ok("never burns", k.state == "done", k.state); ok("nobody leaves", num(g.lost) == 0.0); ok("fever", num(g.fever) > 0.0); ok("10x", num(Boosts.pay(g)) == 10.0)
        for (c in Secrets.CHEATS) if ((c as Obj)["once"] != true) Secrets.cheat(c); ok("all off", !Secrets.on("burn") && !Secrets.on("cook") && num(Boosts.pay(kitchen("hotdog"))) < 10.0); App.go("cheats"); game.back(); ok("back", App.screen == "title"); Bench.end("cheats")
    }
    /** codes with the screen keys and a real keyboard, and the hidden actions */
    @Test fun secrets() {
        Bench.start(1920, 1080); booted(); fresh(); App.go("title"); wait(0.3); val coins = { Save.data.d("coins") }
        val quick = { x: Double, y: Double -> repeat(7) { tap(x, y); wait(0.1) } }
        quick(300.0, 150.0); ok("logo", coins() == 300.0, coins()); Bench.shot("secret_found"); quick(300.0, 150.0); ok("only once", coins() == 300.0); wait(1.0)
        quick(388.0, 430.0); ok("drink", Boosts.have("time") == 5.0)
        tap(51.0, 505.0); wait(0.3); button("SECRET CODE"); wait(0.3); ok("code window", App.screen == "code", App.screen)
        for (c in "NEONBITES") button("$c"); button("USE CODE"); ok("NEONBITES", coins() == 800.0, coins())
        for (c in "JACKPOTT") ok("typed $c", game.type("$c")); game.type("Backspace"); game.type("Enter"); ok("JACKPOT", Boosts.have("mega") == 1.0); wait(4.0); Bench.shot("secret_code")
        for (c in "NOPE") game.type("$c"); game.type("Enter"); ok("wrong code", Secrets.note.startsWith("That"), Secrets.note)
        for ((c, k) in listOf("BEACHPARTY" to "double", "GOLDRUSH" to "gold", "CHILLOUT" to "calm")) { for (l in c) game.type("$l"); game.type("Enter"); ok(c, Boosts.have(k) == 5.0, Boosts.have(k)) }
        game.back(); ok("back to settings", App.screen == "settings"); game.back(); ok("letters do nothing elsewhere", !game.type("A"))
        App.openMap(); wait(0.3); UI.setZoom(1.0, 480.0, 270.0); UI.mapX = 0.0; UI.mapY = 0.0; UI.build(null); quick(264.0, 200.0); wait(0.5); ok("wheel", Boosts.have("double") == 8.0); ok("wheel does not zoom", MZ == 1.0, MZ)
        val c0 = coins(); for ((x, y) in listOf(0 to -1, 0 to -1, 0 to 1, 0 to 1, -1 to 0, 1 to 0, -1 to 0, 1 to 0)) { game.arrowKey(x, y); game.arrows(x, y); wait(0.1); game.arrows(0, 0) }; ok("steps", coins() == c0 + 1000.0, coins())
        Save.write(); Save.load(); ok("all found and kept", num(Secrets.found()).toInt() == 9, Secrets.found())
        App.go("title"); App.loadLevel(1.0); wait(1.0); ok("10x money runs", num(Boosts.pay(App.game!!)) == 10.0, Boosts.pay(App.game!!)); Bench.end("secrets")
    }
    /** surprises: visitors, the treasure, the ball and the switches; and a damaged save repairs itself */
    @Test fun eggs() {
        Bench.start(1920, 1080); booted(); fresh(); Save.data["owned"] = CONFIG.SHOPS.keys(); Save.data["coins"] = 0.0; App.go("title"); wait(0.3); repeat(8) { tap(525.0, 325.0); wait(0.15) }; ok("ball", Eggs.has("ball") && Save.data.d("coins") == 150.0, Save.data["coins"])
        App.openMap(); wait(0.6); UI.setZoom(1.0, 480.0, 270.0); UI.mapX = 0.0; UI.mapY = 9999.0; UI.panMap(0.0, 0.0); UI.build(null); wait(0.5); repeat(5) { tap((num(Eggs.X!![0]) - num(UI.mapX)) * num(UI.mapZ), (num(Eggs.X!![1]) - num(UI.mapY)) * num(UI.mapZ)); wait(0.12) }; ok("chest", Eggs.has("chest")); Bench.shot("egg_chest")
        val g = kitchen("hotdog"); g.introT = 0.0; g.spawnT = 99.0; wait(0.2); fun who() = Eggs.guest as Obj
        for (k in listOf("crab", "duck", "dolphin")) { Eggs.note = null; Eggs.send(k); who()["x"] = 400.0; if (k == "dolphin") who()["t"] = 0.35; wait(0.1); tap(num(who()["x"]), num(who()["y"]) - (if (k == "dolphin") num(Eggs.leap(who())) else 0.0)); wait(0.25); ok(k, Eggs.has(k)); Bench.shot("egg_$k"); Eggs.guest = null }
        g.time = 29.9; Eggs.ufoT = 0.0; wait(1.5); Eggs.send("ufo"); who()["x"] = 300.0; repeat(3) { tap(num(who()["x"]), num(who()["y"])); wait(0.15) }; ok("ufo", Eggs.has("ufo")); Bench.shot("egg_ufo"); Eggs.guest = null
        ok("new year", Eggs.newYear(20818.0) && Eggs.newYear(20819.0) && !Eggs.newYear(20817.0) && !Eggs.newYear(20820.0))
        val i = kitchen("icecream"); i.introT = 0.0; i.spawnT = 0.0; wait(0.3); val w = i.warmer!!; repeat(5) { tap(num(w.x) + num(w.w) / 2, num(w.y) + num(w.h) - 11); wait(0.12) }; ok("cold", Eggs.has("cold"))
        for (k in listOf("crab", "ufo", "cold", "year")) if (!Eggs.on(k)) Eggs.flip(k); wait(3.0, true); Bench.shot("egg_fun"); Save.data.o("eggs")["year"] = 1.0
        Secrets.open(App); App.go("book"); wait(0.3); button("SURPRISES"); wait(0.3); Bench.shot("egg_book"); tap(425.0, 108.0); wait(0.1); ok("switch", !Eggs.on("crab")); ok("all", num(Eggs.found()) == 8.0, Eggs.found()); Save.reset(); ok("reset", num(Eggs.found()) == 0.0 && !Eggs.on("ufo"))
        Bench.start(save = """{"coins":null,"owned":["hotdog","mars"],"shop":"mars","difficulty":"insane","stars":null,"tut":true}"""); booted(); ok("repaired", num(Save.data["coins"]) == 0.0 && Save.data["difficulty"] == "normal" && Save.data["shop"] == "hotdog", Save.data["shop"]); App.go("title"); wait(0.2); game.draw(Bench.ctx); App.openMap(); wait(0.2); game.draw(Bench.ctx); App.startLevel(1.0); wait(1.0); game.draw(Bench.ctx); ok("and plays", App.screen == "playing")
        Bench.end("eggs")
    }
    /** every code is hidden somewhere: do the thing, find the note, use it from the code book; and the second page of cheats */
    @Test fun clues() {
        Bench.start(1920, 1080); booted(); fresh(); App.go("title"); val noted = { id: String -> Secrets.noted(id) }
        App.startLevel(2.0); val g = App.game!!; g.introT = 0.0; Secrets.bottleT = num(g.time) - 0.05; wait(0.5)
        val at = { val q = Secrets.thing as Obj; num(q["x"]) to num(q["y"]) }; ok("bottle comes", Secrets.thing != null); (Secrets.thing as Obj)["x"] = 300.0; Bench.shot("clue_bottle"); var (x, y) = at(); tap(x, y); ok("bottle", noted("BEACHPARTY")); wait(0.6); Bench.shot("clue_paper"); wait(0.5)
        val T = (g.stations.toList().first { it is TrashStation } as TrashStation).def!!; repeat(5) { ok("not yet", !noted("RECYCLE")); tap(num(T["x"]) + num(T["w"]) / 2, num(T["y"]) + num(T["h"]) / 2); wait(0.1) }; ok("trash", noted("RECYCLE"))
        g.time = 20.0; Secrets.starT = 20.0; wait(0.8); ok("star comes", Secrets.thing != null); (Secrets.thing as Obj)["x"] = 420.0; Bench.shot("clue_star"); val p = at(); tap(p.first, p.second); ok("star", noted("NIGHTOWL"))
        g.earned = 100000.0; g.over = true; wait(0.6); ok("receipt", App.screen == "results" && noted("NEONBITES"), App.screen); wait(0.5); Bench.shot("clue_receipt")
        App.go("title"); App.openMap(); wait(0.5); UI.setZoom(1.0, 480.0, 270.0); UI.mapX = 400.0; UI.mapY = 80.0; UI.build(null); repeat(5) { tap(440.0, 265.0); wait(0.1) }; ok("fountain", noted("GOLDRUSH") && UI.shopCard == null)
        for (id in listOf("JACKPOT", "CHILLOUT", "BIRDBRAIN", "LOSTWALLET", "FIVESTAR")) ok("clue $id", Secrets.clue(id) && !Secrets.clue(id)); Save.write(); Save.load(); ok("kept", noted("GOLDRUSH") && Secrets.news())
        App.go("title"); wait(0.2); tap(51.0, 505.0); wait(0.3); button("SECRET CODE"); wait(0.3); button("CODE BOOK"); wait(0.5); ok("book", App.screen == "book", App.screen); Bench.shot("code_book"); val c0 = Save.data.d("coins")
        for (i in 0 until 10) { val a = Secrets.bookSpot(i.toDouble()) as Arr; tap(num(a[0]) + 384, num(a[1]) + 34); wait(0.05) }; ok("all paid", Save.data.d("coins") - c0 == 3200.0, Save.data.d("coins") - c0); ok("all used", !Secrets.news()); game.back(); ok("back to the codes", App.screen == "code")
        App.go("cheats"); wait(0.4); button("MORE CHEATS"); wait(0.1); for (i in 0 until 12) { val a = Secrets.spotOf(i.toDouble()) as Arr; tap(num(a[0]) + 235, num(a[1]) + 56); wait(0.05) }; Bench.shot("cheats2")
        ok("ten on", listOf("combo", "tips", "self", "warm", "nogull", "crowd", "small", "night", "reviews", "dance").all { Secrets.on(it) }); ok("friends", Secrets.spent("friends")); ok("levels", Save.data.d("unlocked") >= 6.0, Save.data["unlocked"])
        for (id in listOf("beach", "ramen")) { val k = kitchen(id); k.introT = 0.0; k.spawnT = 0.0; val s = (k.stations[0] as CookStation).slots!![0] as CookSlot; k.warmer!!.add(CONFIG.shop().s("main"), obj()); s.tap(k, null, null); var done = false; repeat(110) { wait(0.1); if (s.state == "done") done = true }
            ok("cooks itself $id", done, s.state); ok("warmer $id", ((k.warmer!!.items!![0]) as Obj)["state"] == "hot"); ok("neon $id", k.rush); ok("busy $id", num(k.customers.len) >= num(k.slotX!!.len) - 1, k.customers.len); ok("one thing $id", k.customers.all { num((it as Customer).order!!.len) == 1.0 }); Bench.shot("dance_$id") }
        App.go("title"); App.go("cheats"); wait(0.4); button("ALL OFF"); ok("all off", !Secrets.anyOn()); Bench.end("clues")
    }
    /** new people per restaurant, kitchen styles, and what orders pay */
    @Test fun styles() {
        Bench.start(1920, 1080); booted(); fresh(); Save.data["shop"] = "hotdog"; Save.data["owned"] = arr("hotdog", "sushi"); Save.data["pals"] = null; Save.data["heard"] = null; Save.data["friends"] = obj("0" to 9.0, "5" to 16.0, "6" to 4.0); CONFIG.useShop("hotdog")
        ok("old hearts", Regulars.visits(0.0) == 9.0 && Regulars.hearts(5.0) == 3.0 && Regulars.best() == 2.0, Regulars.best())
        val shops = (Regulars.SHOPS as Arr).map { str(it) }; val teams = shops.map { s -> Regulars.here(s).map { num(it).toInt() } }
        ok("64 people", teams.flatten().toSet().size == 64 && Regulars.LIST.count == 64 && Talk.OWN.count == 64); ok("no neighbours share", teams.zipWithNext().all { (a, b) -> a.none { it in b } }); ok("twelve each", teams.all { it.toSet().size == 12 })
        for (i in 0..49) ok("picture $i", Host.pic("person$i") != null && Host.pic("acts$i") != null)
        Save.data["coins"] = 20000.0; Styles.open(null); wait(0.6); Bench.shot("styles_stove"); val gold = Styles.LOOKS[4] as Obj
        ok("buy", Styles.buy("stove", gold) && num(Save.data["coins"]) == 17000.0 && Styles.worn("stove") == "gold"); ok("not twice", !Styles.buy("stove", gold)); for (p in listOf("box", "drinks", "counter", "bin")) Styles.buy(p, gold); ok("30 percent", kotlin.math.abs(Styles.pay() - 1.3) < 1e-9, Styles.pay())
        fun paid(up: Double, worn: Boolean): Double { Save.data["shopUpg"] = obj("hotdog" to obj("pay" to up)); Save.data["worn"] = obj("hotdog" to (if (worn) obj("stove" to "gold", "box" to "gold", "drinks" to "gold", "counter" to "gold", "bin" to "gold") else obj())); App.startLevel(1.0); val g = App.game!!; g.introT = 0.0; val c = Customer(0.0, 480.0, arr("hotdog", "soda"), 50.0); c.reg = obj("name" to "x"); c.hearts = 0.0; c.state = "waiting"; c.critic = true; g.customers!!.push(c); g.pay0(c, false); return g.earned }
        val a = paid(0.0, false); val b = paid(5.0, false); val c = paid(5.0, true); ok("pays more", b > a && c > b, "$a $b $c")
        App.game!!.spawnT = 0.0; wait(4.0); Bench.shot("styles_gold")
        Save.data.a("owned").push("donut"); Save.switchShop("donut"); ok("fresh start", Regulars.here().all { Regulars.hearts(num(it)) == 0.0 } && Styles.worn("stove") == "" && Save.upg("pay") == 0.0 && num(Save.data["coins"]) > 0); App.go("regulars"); wait(0.5); Bench.shot("styles_new"); App.startLevel(4.0); App.game!!.introT = 0.0; wait(6.0); Bench.shot("styles_donut")
        for (s in shops) { Save.data["shop"] = s; CONFIG.useShop(s); for (n in listOf(4, 6)) for (l in listOf("candy", "galaxy", "neon", "gold")) if (Host.pic("cook_${s}_$n") != null) ok("cook $s $n $l", Host.pic("cook_${s}_${n}_$l") != null) }
        for (l in listOf("candy", "galaxy", "neon", "gold")) for (n in listOf("warmer_$l", "warmer_sushi_$l", "warmer_icecream_$l", "drinks_${l}_2", "drinks_${l}_2m", "drinks_${l}_3", "rack_$l", "trash_${l}_0", "trash_${l}_1", "floor_$l")) ok(n, Host.pic(n) != null)
        Bench.end("styles")
    }
    /** freezer and fridge, words for drinks, and flips without waiting */
    @Test fun cold() {
        Bench.start(1920, 1080); booted(); fresh(); val want = mapOf("icecream" to ("FREEZER" to 27.0), "sushi" to ("FRIDGE" to 27.0), "hotdog" to ("WARMER" to 18.0))
        for ((id, w) in want) { val g = kitchen(id, 3.0); g.introT = 0.0; g.spawnT = 0.0; g.warmer!!.add(CONFIG.shop().s("main"), obj()); val it0 = g.warmer!!.items!![0] as Obj; ok("name $id", CONFIG.keeper() == w.first, CONFIG.keeper()); ok("lasts $id", num(it0["max"]) == w.second, it0["max"]); wait(2.5); Bench.shot("cold_$id") }
        val drink = Customer(0.0, 100.0, arr("soda"), 50.0); drink.speak("I'm so hungry!", 1.0); ok("thirsty", drink.word == "I'm so thirsty!", drink.word); val eater = Customer(0.0, 100.0, arr("hotdog"), 50.0); eater.speak("I'm so hungry!", 1.0); ok("still hungry", eater.word == "I'm so hungry!", eater.word)
        for (id in listOf("beach", "ramen")) { Save.data["cheats"] = obj("self" to true); val k = kitchen(id); val s = (k.stations[0] as CookStation).slots!![0] as CookSlot; s.tap(k, null, null); var t = 0.0; while (s.state != "done" && t < 20) { s.update(1 / 60.0, k); t += 1 / 60.0 }; ok("no waiting $id", t < num(s.cookTime) + 0.1, t) }
        Bench.end("cold")
    }
    /** the stars under the name open what customers think; the comments stay per restaurant and after closing the app */
    @Test fun comments() {
        Bench.start(1920, 1080); booted(); fresh(); App.go("title"); wait(0.5); tap(260.0, 353.0); wait(0.8); ok("stars open the window", App.screen == "reviews", App.screen); ok("no comments yet", Reviews.said().len == 0.0); Bench.shot("comments_none"); game.back(); ok("back button", App.screen == "title")
        kitchen("donut"); App.go("title"); App.loadLevel(1.0); wait(100.0); ok("customers left unhappy", Reviews.said().len > 0, Reviews.said().len); App.go("title"); wait(0.3); tap(260.0, 353.0); wait(0.8); ok("opens again", App.screen == "reviews"); Bench.shot("comments_some")
        ok("biggest problem is the wait", Reviews.advice().len > 0 && (Reviews.advice()[0] as Obj)["key"] == "wait"); val n = Reviews.said().len
        Save.write(); Save.load(); ok("kept after loading", Reviews.said().len == n); button("UPGRADES"); wait(0.3); ok("to the upgrades", App.screen == "upgrades")
        Save.switchShop("hotdog"); ok("each restaurant has its own", Reviews.said().len == 0.0); Bench.end("comments")
    }
    /** every way to zoom; whatever is under the mouse or finger must stay there */
    @Test fun zoom() {
        Bench.start(1920, 1080); booted(); fresh(); App.go("title"); App.openMap(); UI.setZoom(1.0, 480.0, 270.0); UI.centerMap("ramen"); wait(0.1)
        val under = { x: Double, y: Double -> (MX + x / MZ) to (MY + y / MZ) }; fun near(a: Pair<Double, Double>, b: Pair<Double, Double>) = abs(a.first - b.first) < 0.5 && abs(a.second - b.second) < 0.5
        var p = under(600.0, 300.0); game.wheel(1.0, Bench.sx(600.0), Bench.sy(300.0)); wait(1.0); ok("wheel up = closer", abs(MZ - 1.22) < 0.01, MZ); ok("spot under the mouse stays", near(p, under(600.0, 300.0)))
        game.wheel(-1.0, Bench.sx(600.0), Bench.sy(300.0)); wait(1.0); ok("wheel down = back", abs(MZ - 1.0) < 0.01, MZ)
        repeat(12) { game.wheel(1.0, Bench.sx(480.0), Bench.sy(270.0)) }; wait(1.5); ok("closest", MZ == UI.MAX_ZOOM, MZ); Bench.shot("zoom_in")
        repeat(20) { game.wheel(-1.0, Bench.sx(480.0), Bench.sy(270.0)) }; wait(1.5); ok("whole town", abs(MZ - num(UI.minZoom())) < 0.001, MZ); Bench.shot("zoom_out")
        UI.setZoom(1.0, 480.0, 270.0); UI.centerMap("ramen"); UI.build(null); game.key(true); wait(1.0); ok("plus key", abs(MZ - 1.35) < 0.01, MZ); game.key(false); wait(1.0); ok("minus key", abs(MZ - 1.0) < 0.01, MZ)
        // double tap on empty ground
        var spot: Pair<Double, Double>? = null; for (x in 100..800 step 20) for (y in 120..420 step 20) if (spot == null && UI.hit(x.toDouble(), y.toDouble()) == null) { val (mx, my) = under(x.toDouble(), y.toDouble()); if (CONFIG.SHOPS.values().none { s -> val m = (s as Obj).o("map"); abs(mx - m.d("x")) < 130 && my > m.d("y") - 200 && my < m.d("y") + 150 }) spot = x.toDouble() to y.toDouble() }
        val (gx, gy) = spot!!; p = under(gx, gy); tap(gx, gy); wait(0.1); tap(gx, gy); wait(1.0); ok("double tap = closer", abs(MZ - 1.5) < 0.02 && UI.shopCard == null, MZ); ok("spot under the finger stays", near(p, under(gx, gy)))
        val z = MZ; tap(gx, gy); wait(1.0); tap(gx, gy); wait(1.0); ok("two slow taps do nothing", MZ == z, MZ)
        val x0 = MX; UI.setZoom(1.0, 480.0, 270.0); game.arrows(1, 0); wait(0.6); game.arrows(0, 0); ok("arrow key moves the map", MX != x0)
        UI.openCard("taco"); wait(1.0); val c = MZ; game.wheel(3.0, 500.0, 500.0); wait(0.5); ok("no zooming behind an open card", MZ == c); App.go("title"); game.wheel(1.0, 500.0, 500.0); game.key(true); wait(0.1); ok("nothing on other screens", App.screen == "title")
        Bench.end("zoom")
    }
    @Test fun burnt() { Bench.start(); booted(); fresh(); for (id in listOf("donut", "icecream")) { val g = kitchen(id); for (k in (g.stations[0] as CookStation).slots!!) (k as CookSlot).tap(g, null, null); wait(16.0); ok("burnt $id", ((g.stations[0] as CookStation).slots!![0] as CookSlot).state == "burnt"); Bench.shot("burnt_$id") }; Bench.end("burnt") }
    @Test fun shapes() { for ((w, h) in listOf(2400 to 1080, 2048 to 1536, 2560 to 1080, 1280 to 720)) { Bench.start(w, h); booted(); fresh(); Save.data["coins"] = 700.0; App.go("title"); wait(1.0); Bench.shot("w${w}_title"); App.openMap(); wait(0.5); Bench.shot("w${w}_map"); val g = kitchen("burger", 9.0); repeat(3) { g.spawnT = 0.0; g.update(0.016, null) }; wait(2.0); Bench.shot("w${w}_play") }; Bench.end("shapes") }

    /** tablets: the bar sits at the very top, everything is bigger, and every touch still lands where the picture is */
    @Test fun tablet() {
        for ((w, h) in listOf(2048 to 1536, 2360 to 1640)) {
            Bench.start(w, h); booted(); fresh(); Save.data["coins"] = 9000.0; Save.data["difficulty"] = "easy"; val v = CONFIG.VIEW.d("y"); ok("room above", v > 60.0, v)
            val at = { x: Double, y: Double -> val z = num(UI.zoom()); tap(480 + (x - 480) * z, 270 + (y - 270) * z) }
            App.go("upgrades"); wait(0.5); Bench.shot("tab${w}_upgrades"); val i = CONFIG.shopUpgrades().map { u, _ -> str((u as Arr)[0]) }.let { l -> (0 until num(l.len).toInt()).first { l[it] == "server" } }
            val spot = UI.upgSpot(i.toDouble()) as Arr; at(num(spot[0]) + num(spot[2]) - 60, num(spot[1]) + 54); ok("buys the server", num(Save.upg("server")) == 1.0 && Save.data.d("coins") < 9000.0, Save.data["coins"]); Save.setUpg("server", 0.0)
            UI.openSettings(null); wait(0.5); val z = num(UI.zoom()); press(480 - 80 * z, 270 - 48 * z); move(480 - 30 * z, 270 - 45 * z); ok("slider", abs(Sfx.musicVol - 0.5) < 0.01, Sfx.musicVol); lift(480 - 30 * z, 270 - 45 * z)
            val g = kitchen(); App.go("playing"); ok("the bar is at the top", abs(num(CONFIG.lift(0.0)) + v) < 0.01); g.spawnT = 0.0; wait(0.1); g.spawnT = 99.0; wait(3.0); val c = g.customers[0] as Customer; c.order = arr(obj("id" to "hotdog", "done" to false))
            val s = (g.stations[0] as CookStation).slots!![0] as CookSlot; val sy = num(CONFIG.lift(num(s.y))); tap(num(s.x), sy); ok("the grill feels it", s.state == "cooking", s.state); s.state = "done"; s.held = 0.0; Bench.shot("tab${w}_play")
            Bench.drag(num(s.x) to sy, num(c.x) to num(CONFIG.lift(150.0))); ok("served by dragging", num(g.served) == 1.0, g.served)
            tap(960 - 36 * num(CONFIG.barZoom()), num(CONFIG.lift(27.0))); ok("pause button", App.screen == "paused", App.screen)
            var k = -60.0; while (k < 620) { ok("there and back $k", abs(num(CONFIG.unlift(num(CONFIG.lift(k)))) - k) < 0.01); k += 17 }
        }
        Bench.end("tablet")
    }

    /** the auto server: the cheat is fast and does it all, the upgrade is slow */
    @Test fun server() {
        Bench.start(); booted(); fresh()
        val shift = { shop: String, cheat: Boolean, level: Double ->
            val g = kitchen(shop, 5.0); Save.data["cheats"] = obj("self" to true, "server" to cheat); Save.setUpg("server", level); g.spawnT = 0.0; App.go("playing")
            var t = 0; while (t++ < 60 * 60 && !g.over) { for (st in g.stations) if (st is CookStation && st.active == true) for (q in st.slots!!) { val s = q as CookSlot; if (s.state == "empty" || s.state == "burnt") s.tap(g, null, null) }; g.update(1 / 60.0, null) }
            num(g.served) to num(g.lost)
        }
        for (k in CONFIG.SHOPS.keys()) { val (served, lost) = shift(str(k), true, 0.0); ok("fast server ${str(k)}", served >= 15 && lost == 0.0, "$served $lost") }
        Save.data["difficulty"] = "easy"; val none = shift("hotdog", false, 0.0).first; val slow = shift("hotdog", false, 1.0).first; val quick = shift("hotdog", false, 3.0).first; val cheat = shift("hotdog", true, 0.0).first
        ok("nobody serves without it", none == 0.0, none); ok("the upgrade is slow", slow in 1.0..8.0, slow); ok("the last step is still slower than the cheat", quick >= slow && quick < cheat, "$slow $quick $cheat"); println("served in a minute: $slow, $quick, cheat $cheat"); Bench.end("server")
    }

    /** the auto cook: with both cheats nobody has to touch anything; server or cook, never both */
    @Test fun chef() {
        Bench.start(); booted(); fresh(); val all = { Save.data["coins"] = 99999.0; App.go("upgrades"); wait(0.3) }
        val shift = { shop: String, cheats: Obj, level: Double ->
            val g = kitchen(shop, 5.0); Save.data["cheats"] = cheats; Save.setUpg("server", 0.0); Save.setUpg("chef", level); g.spawnT = 0.0; App.go("playing")
            var t = 0; while (t++ < 60 * 60 && !g.over) g.update(1 / 60.0, null); Triple(num(g.served), num(g.lost), num(g.burnt))
        }
        for (k in CONFIG.SHOPS.keys()) { val r = shift(str(k), obj("server" to true, "chef" to true), 0.0); ok("runs itself ${str(k)}", r.first >= 15 && r.second == 0.0 && r.third == 0.0, r) }
        Save.data["difficulty"] = "easy"; val none = shift("hotdog", obj("server" to true), 0.0).first; val slow = shift("hotdog", obj("server" to true), 1.0).first; val cheat = shift("hotdog", obj("server" to true, "chef" to true), 0.0).first
        ok("nobody cooks without it", none == 0.0, none); ok("the upgrade is slow", slow in 1.0..8.0 && slow < cheat, "$slow $cheat"); println("cooked in a minute: $slow, cheat $cheat")
        for ((a, b) in listOf("server" to "chef", "chef" to "server")) {
            fresh(); Save.data["cheats"] = obj(); all(); val keys = CONFIG.shopUpgrades().map { u, _ -> str((u as Arr)[0]) }; val at = { key: String -> val i = (0 until num(keys.len).toInt()).first { keys[it] == key }; val q = UI.upgSpot(i.toDouble()) as Arr; tap(num(q[0]) + num(q[2]) - 60, num(q[1]) + 54); wait(0.2) }
            at(a); ok("bought $a", num(Save.upg(a)) == 1.0); val had = Save.data.d("coins"); at(b); ok("$b can not be bought any more", num(Save.upg(b)) == 0.0 && Save.data.d("coins") == had); at(a); ok("$a goes on", num(Save.upg(a)) == 2.0); Bench.shot("pick_$a")
            Save.switchShop("hotdog"); Secrets.cheat(Secrets.CHEATS.find { c, _ -> (c as Obj).s("key") == "upgrades" } as Obj); ok("max upgrades keeps the choice", num(Save.upg(a)) == 3.0 && num(Save.upg(b)) == 0.0, "${Save.upg(a)} ${Save.upg(b)}")
        }
        Bench.end("chef")
    }

    /** the food critic and the boss judge the food and the time */
    @Test fun vips() {
        Bench.start(); booted(); fresh()
        for (i in 0..1) for ((age, left, stars) in listOf(Triple(0.0, 25.0, 5.0), Triple(0.0, 5.0, 3.0), Triple(99.0, 25.0, 3.0), Triple(99.0, 5.0, 1.5))) {
            val g = kitchen("hotdog", 5.0); App.go("playing"); g.spawnT = 99.0; val c = Customer(1.0, num(g.slotX!![1]), arr("hotdog"), 30.0); c.x = c.tx; c.state = "waiting"; g.customers!!.push(c); Shift.makeVip(c, i.toDouble()); wait(0.5); Bench.shot("vip_$i"); val had = Save.data.d("coins")
            c.patience = left; c.give("hotdog", obj("age" to age)); g.pay(c, false); val got = Save.data.d("coins") - had - num(g.earned); val last = g.reviews[num(g.reviews.len).toInt() - 1] as Obj
            ok("stars $i $age $left", last.d("stars") == stars, last); ok("gift only for both $i $age $left", (got > 0.0) == (stars == 5.0), got); wait(0.9); Bench.shot("vip_${i}_${stars}_$left"); wait(5.0)
        }
        val g = kitchen("hotdog", 5.0); App.go("playing"); g.spawnT = 99.0; val c = Customer(1.0, num(g.slotX!![1]), arr("hotdog"), 30.0); c.x = c.tx; c.state = "waiting"; g.customers!!.push(c); Shift.makeVip(c, 1.0); c.patience = 0.1; wait(1.0); ok("left without food", num(g.lost) == 1.0)
        var came = 0; repeat(200) { Shift.begin(g); if (num(g.criticT) > 0) came++ }; ok("only sometimes", came in 85..155, came)
        val met = HashMap<Int, Int>(); val shops = CONFIG.SHOPS.keys(); for (k in shops) { val h = Regulars.here(str(k)); ok("twelve regulars ${str(k)}", num(h.len) == 12.0 && (0..11).map { num(h[it]) }.toSet().size == 12); for (j in 0..11) { val w = num(h[j]).toInt(); met[w] = (met[w] ?: 0) + 1 } }; ok("all 64 live somewhere", met.size == 64, met.size)
        for (j in 0..11) Regulars.book()!![str(num(Regulars.here("hotdog")[j]).toInt())] = 15.0; App.go("regulars"); wait(0.5); Bench.shot("regulars12"); tap(42 + 2 * 296 + 140.0, 76 + 3 * 96 + 45.0); wait(0.3); ok("opens the last one", num(UI.friend) == num(Regulars.here()[11]), UI.friend); Bench.shot("friend12"); UI.friend = -1.0
        Bench.end("vips")
    }
}
