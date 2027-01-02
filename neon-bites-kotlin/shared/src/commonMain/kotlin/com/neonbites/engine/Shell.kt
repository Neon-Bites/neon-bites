package com.neonbites.engine

import com.neonbites.game.*
import kotlin.math.*

/** Starts the game, fits it to the screen, passes on touches and runs one frame at a time. The same on every phone. */
class Shell {
    private var s = 1.0; private var ox = 0.0; private var oy = 0.0; private var sw = 960.0; private var sh = 540.0
    private class Dot(var x: Double, var y: Double)
    private class Pinch(val d: Double, val x: Double, val y: Double)
    private val fingers = LinkedHashMap<Int, Dot>()
    private var pinch: Pinch? = null

    private val opening = listOf("logo", "guide", "food_beach", "food_pizza", "food_hotdog", "logo_shine")
    init {
        Host.os.warm(opening)      // the loading screen's own pictures come first
        for (f in listOf(CONFIG::setup, Save::setup, Art::setup, SkinArt::setup, FX::setup, Regulars::setup, Reviews::setup, Talk::setup, Boosts::setup, Styles::setup, Secrets::setup, Eggs::setup, Shift::setup, Awards::setup, Daily::setup, Missions::setup, Neon::setup, Stations::setup, Plates::setup, Customers::setup, Sprites::setup, Games::setup, GUI::setup, Tips::setup, Tutorial::setup, UI::setup, App::setup)) f()
        try { Save.load(); Save.data.o("stars"); CONFIG.shop() } catch (e: Exception) { Save.reset() }       // a damaged save file must never keep the game from starting
        App.load { App.go(if (Tutorial.isNew()) "welcome" else if (Daily.ready()) "daily" else "title") }
    }

    /** The 16:9 layout sits in the middle; longer phones and squarer tablets get extra scenery around it. */
    fun resize(w: Double, h: Double) {
        val W = CONFIG.W; val H = CONFIG.H; val V = CONFIG.VIEW; sw = w; sh = h; s = min(w / W, h / H)
        V["x"] = ((w / s - W) / 2).coerceIn(0.0, V.d("MAX_X")); V["y"] = ((h / s - H) / 2).coerceIn(0.0, V.d("MAX_Y"))
        ox = (w - W * s) / 2; oy = (h - H * s) / 2
        if (App.screen == "map") UI.setZoom(UI.mapZ, W / 2, H / 2)
        if (App.screen in listOf("map", "playing", "tutorial")) UI.build(null)          // their buttons sit at the edges
    }

    fun update(seconds: Double) {
        val dt = seconds.coerceIn(0.0, 0.05); App.t += dt; Sfx.dt = dt; runTimers(dt)
        pictures()
        if (App.wait != null) App.waitStep(dt)
        if (App.screen == "loading") App.loadStep(dt)
        if (App.screen == "tutorial") Tutorial.update(dt)
        if (App.screen == "map") UI.glideMap(dt, null)
        val g = App.game
        if (App.screen == "playing" && g != null) { g.update(dt, null); if (g.over) App.finishLevel() }
        App.sound()
    }

    /** Only the pictures of the shop being played are kept in memory, next to the ones every shop uses. */
    private var ready = ""
    private val kitchen = Regex("^(food|cook|bar|drinks|floor|rack|warmer|trash)_|^(person|acts)[0-9]")
    private val looks = Regex("_(candy|galaxy|neon|gold)(_|$)"); private val human = Regex("^(?:person|acts)([0-9]+)$")
    private fun pictures() {
        val shop = Save.data.s("shop"); val th = str(CONFIG.THEME); val busy = App.loading != null; val key = "$shop $th $busy ${toJson(Save.data["worn"])}"; if (key == ready) return; ready = key
        val folk = Regulars.here(shop).map { num(it).toInt() }; val worn = Sprites.Art_kitchen().map { str(it) }
        val (own, rest) = Host.os.pictures().filter { kitchen.containsMatchIn(it) }.partition { n -> val h = human.find(n); if (h != null) h.groupValues[1].toInt().let { it >= 48 || it in folk } else !looks.containsMatchIn(n) && (n == "bar_buns" || ("_$th" in n && !n.startsWith("food") && !n.startsWith("cook")) || "_$shop" in n) || n in worn }
        Host.os.forget(if (busy) rest - opening.toSet() else rest); Host.os.warm(own); Host.os.warm(Host.os.pictures().filter { !kitchen.containsMatchIn(it) })
    }

    private val menus = setOf("title", "levels", "confirmReset", "upgrades", "map", "loading", "regulars", "reviews", "code", "book", "cheats", "shop", "styles", "awards", "daily", "missions", "welcome", "tutdone")
    fun draw(ctx: Ctx) {
        val g = App.game; ctx.begin(s, ox, oy); ctx.save()
        if (g != null && FX.shake > 0) ctx.translate((random() - 0.5) * FX.shake, (random() - 0.5) * FX.shake)
        if (g != null && !(App.screen == "settings" && App.from == "title") && (App.screen !in menus || (App.screen == "upgrades" && g.over))) {
            g.draw(ctx, App.t, g)
            if (App.screen == "tutorial" || App.screen == "playing") UI.hud(ctx, g, App.t)
            if (App.screen == "playing" && g.introT > 0) UI.drawIntro(ctx, g)
        } else Sprites.Art_beach2(ctx, App.t, CONFIG.H, false)
        FX.drawFlash(ctx); ctx.restore(); UI.render(ctx, null, App.t)
        if (ox > V("x") * s + 1 || oy > V("y") * s + 1) bars(ctx)
        ctx.end()
    }
    private fun V(k: String) = CONFIG.VIEW.d(k)
    private fun bars(ctx: Ctx) {        // very long or very square screens: tidy edges
        ctx.fillStyle = "#000000"; val x = V("x"); val y = V("y"); val far = 2000.0
        ctx.fillRect(-far, -far, far - x, 3 * far); ctx.fillRect(CONFIG.W + x, -far, far, 3 * far); ctx.fillRect(-far, -far, 3 * far, far - y); ctx.fillRect(-far, CONFIG.H + y, 3 * far, far)
    }

    /* ---------- touch: p is in screen pixels ---------- */
    private fun gx(x: Double) = (x - ox) / s
    private fun gy(y: Double) = (y - oy) / s
    private fun spread(): Pinch { val (a, b) = fingers.values.toList(); return Pinch(max(20.0, hypot(a.x - b.x, a.y - b.y)), (a.x + b.x) / 2, (a.y + b.y) / 2) }
    @Suppress("UNCHECKED_CAST") private val zoom get() = App.zoom
    fun press(id: Int, x: Double, y: Double) {
        fingers[id] = Dot(gx(x), gy(y))
        if (fingers.size == 2 && (zoom["start"] as () -> Boolean)()) { pinch = spread(); return }
        if (pinch != null) pinch = spread() else App.tap(gx(x), gy(y), null, id.toDouble())
    }
    fun move(id: Int, x: Double, y: Double) {
        fingers[id]?.let { if (it.x == gx(x) && it.y == gy(y)) return; it.x = gx(x); it.y = gy(y) } ?: return
        pinch?.let { p -> val n = spread(); (zoom["pinch"] as (Double, Double, Double, Double, Double) -> Unit)(n.d / p.d, n.x, n.y, n.x - p.x, n.y - p.y); pinch = n; return }
        App.move(gx(x), gy(y), null, null, id.toDouble())
    }
    fun lift(id: Int, x: Double, y: Double, cancelled: Boolean = false) {
        fingers.remove(id)
        if (pinch != null) { if (fingers.size < 2) { pinch = null; fingers.values.firstOrNull()?.let { (zoom["end"] as (Double, Double) -> Unit)(it.x, it.y) } } else pinch = spread() }
        else if (cancelled) App.up(null, null, id.toDouble()) else App.up(gx(x), gy(y), id.toDouble())
    }
    /** mouse wheel (up is closer) at a point, or + and - on a keyboard, which zoom around the middle */
    fun wheel(notches: Double, x: Double, y: Double) = zoomBy(1.22.pow(notches.coerceIn(-4.0, 4.0)), gx(x), gy(y))
    fun key(closer: Boolean) = zoomBy(if (closer) 1.35 else 1 / 1.35, CONFIG.W / 2, CONFIG.H / 2)
    private fun zoomBy(f: Double, x: Double, y: Double) { if (App.screen == "map" && UI.shopCard == null) UI.zoomMap(f, x, y) }
    /** the arrow keys that are held down move the map; 0, 0 when they are let go */
    fun arrows(dx: Int, dy: Int) = App.arrow(dx.toDouble(), dy.toDouble())
    /** one arrow key goes down */
    fun arrowKey(dx: Int, dy: Int) { if (App.screen == "map" && UI.shopCard == null) Secrets.move(dx.toDouble(), dy.toDouble()) }
    /** a letter, Backspace or Enter on a real keyboard; true if the game wanted it */
    fun type(key: String): Boolean = Secrets.key(key)
    /** the phone's back button */
    fun back() {
        when (App.screen) {
            "loading" -> {}
            "map" -> if (UI.shopCard != null) UI.closeCard() else App.go("title")
            "playing" -> App.go("paused")
            "title" -> Host.os.quit()
            "tutorial" -> Tutorial.skip()
            "settings" -> App.go(App.from)
            "code" -> App.go("settings")
            "book" -> App.go("code")
            else -> App.go("title")
        }
    }
    /** the app is no longer in front: let go of everything and pause */
    fun pause() { fingers.clear(); pinch = null; App.hold = null; UI.letGo(); App.game?.dropAll(); if (App.screen == "playing") App.go("paused") }
}
