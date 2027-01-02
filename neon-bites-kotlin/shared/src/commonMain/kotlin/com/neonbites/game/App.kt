// Made by tools/convert.js from the game code. Change the game there, not here.
@file:Suppress("ALL", "UNCHECKED_CAST")

package com.neonbites.game

import com.neonbites.engine.*
import kotlin.math.*

object App {
    lateinit var screen: String
    var game: Game? = null
    var t: Double = 0.0
    var loading: Obj? = null
    var wait: Obj? = null
    var stars: Double = 0.0
    lateinit var from: String
    var drag: Obj? = null
    var hold: Obj? = null
    lateinit var zoom: Obj

    fun setup() {
        screen = "title"
        game = (null as Game?)
        t = 0.0
        loading = (null as Obj?)
        wait = (null as Obj?)
        stars = 0.0
        from = "title"
        drag = (null as Obj?)
        hold = (null as Obj?)
        zoom = obj("start" to f@{ 
            if (((App.screen != "map") || (UI.shopCard != null))) {
                return@f false
            }
            App.hold = (null as Obj?)
            App.drag = App.hold
            UI.zoomGoal = (null as Obj?)
            UI.mapGoal = UI.zoomGoal
            return@f true
        }, "pinch" to f@{ k_: Any?, x_: Any?, y_: Any?, dx_: Any?, dy_: Any? ->
            var k: Any? = k_
            var x: Any? = x_
            var y: Any? = y_
            var dx: Any? = dx_
            var dy: Any? = dy_
            if ((App.screen != "map")) {
                return@f
            }
            UI.panMap((-num(dx)), (-num(dy)))
            UI.setZoom((num(UI.mapZ) * num(k)), x, (y as Double?))
            UI.build(null)
            Unit
        }, "end" to { x_: Any?, y_: Any? ->
            var x: Any? = x_
            var y: Any? = y_
            if ((App.screen == "map")) {
                App.drag = obj("x" to x, "y" to (y as Double?), "lx" to (x as Double?), "ly" to (y as Double?), "vx" to 0.0, "vy" to 0.0, "time" to now(), "moved" to 99.0, "far" to true, "slop" to 0.0, "still" to true)
            }
        })
    }

    fun go(screen: String) {
        if ((screen != App.screen)) {
            UI.openT = now()
        }
        App.screen = screen
        App.hold = (null as Obj?)
        if ((App.game != null)) {
            App.game!!.dropAll()
        }
        UI.build(null)
    }

    fun load(then: Any?) {
        val secs: Double = (1.8 + (random() * 1.2))
        val some: (Double) -> Arr = { n_: Double ->
            var n: Double = n_
            gen(n) { _, _ -> (0.08 + (random() * 0.84)) }.sort { _a, _b ->
                val a = num(_a)
                val b = num(_b)
                (a - b)
            }
        }
        val at: Arr = some(5.0)
        val to: Arr = some(5.0)
        App.loading = obj("t" to 0.0, "secs" to secs, "shown" to 0.0, "then" to then, "tip" to Tips.pick(), "steps" to arr(arr(0.0, 0.0)).concat(at.map { _x, _i ->
            val x = num(_x)
            val i = num(_i)
            arr((x * secs), (to[i] as Double?))
        }).concat(arr(arr(secs, 1.0))))
        App.go("loading")
    }

    fun loadStep(dt: Double) {
        val L: Obj? = App.loading
        L!!["t"] = L!!.d("t") + dt
        val i: Double = L!!.a("steps").findIndex { _t394, _ ->
            val _t395 = (_t394 as Arr)
            val t: Double = _t395.d(0)
            (t > L!!.d("t"))
        }
        val ready: Boolean = ((Sprites.Art_loaded(null) >= 1.0) || (L!!.d("t") > 12.0))
        var k: Double = (if ((i < 0.0)) 1.0 else 0.0)
        if ((i > 0.0)) {
            val _t396 = (L!!.a("steps")[(i - 1.0)] as Arr?)!!
            val t0: Double = _t396.d(0)
            val v0: Double? = (_t396[1] as Double?)
            val _t397 = (L!!.a("steps")[i] as Arr?)!!
            val t1: Double = _t397.d(0)
            val v1: Double? = (_t397[1] as Double?)
            k = (num(v0) + (((num(v1) - num(v0)) * (L!!.d("t") - t0)) / maxOf(0.001, (t1 - t0))))
        }
        L!!["shown"] = maxOf(L!!.d("shown"), (if (ready) k else minOf(k, 0.97)))
        if ((L!!.d("shown") >= 1.0)) {
            App.loading = (null as Obj?)
            Sprites.Art_needTown()
            callAny(L!!["then"])
        }
    }

    fun soon(then: () -> Unit, town: Boolean?) {
        if ((Sprites.Art_loaded(town) >= 1.0)) {
            then()
        } else {
            App.wait = obj("then" to then, "town" to town, "t" to 0.0)
        }
    }

    fun waitStep(dt: Double) {
        val w: Obj? = App.wait
        w!!["t"] = w!!.d("t") + dt
        if (((Sprites.Art_loaded((w!!["town"] as Boolean?)) >= 1.0) || (w!!.d("t") > 4.0))) {
            App.wait = (null as Obj?)
            (w!!["then"] as () -> Unit)()
        }
    }

    fun inShift(): Boolean {
        return (arr("paused", "howto", "confirmQuit").has(App.screen) || ((App.screen == "settings") && (App.from == "paused")))
    }

    fun sound() {
        val s: String = App.screen
        val g: Game? = App.game
        val on: Boolean = ((s == "playing") || (s == "tutorial"))
        val paused: Boolean = App.inShift()
        Sfx.music((if (((g != null) && (on || paused))) (if (g!!.rush) "rush" else ("song_" + str((Save.data["shop"] as String?)))) else "beach"), (paused && (s != "settings")))
        Sfx.fry((((!(!(g != null)) && on) && !CONFIG.servedCold()) && g!!.stations.some { _x, _ ->
            val x = (_x as Entity)
            ((((x.slots != null) && (x.def!!.s("id") != "drinks")) && !((x.def!!["wet"] as Boolean?) == true)) && x.slots!!.some { _k, _ ->
                val k = _k
                (((prop(k, "state") as String?) == "cooking") || ((prop(k, "state") as String?) == "flip"))
            })
        }))
        if ((s != "results")) {
            App.stars = 0.0
            return
        }
        if (((App.stars < CONFIG.starsFor(g!!.earned, g!!.target)) && (num(UI.age) > (0.5 + (App.stars * 0.28))))) {
            Sfx.play("star", (1.0 + (0.12 * App.stars)))
            App.stars += 1.0
        }
    }

    fun loadLevel(lv: Double, special: Boolean = false) {
        App.soon({ App.startLevel(lv, special) }, null)
    }

    fun openMap() {
        Sprites.Art_needTown()
        App.soon({ 
            UI.centerMap((Save.data["shop"] as String?))
            App.go("map")
        }, true)
    }

    fun startLevel(lv: Double, special: Boolean = false) {
        App.game = Game(lv)
        Boosts.begin(App.game)
        Shift.begin(App.game)
        Talk.begin(App.game)
        Secrets.begin(App.game)
        Eggs.begin(App.game)
        if (special) {
            Daily.begin(App.game)
        }
        App.go("playing")
    }

    fun finishLevel() {
        val g: Game? = App.game
        val stars: Double = CONFIG.starsFor(g!!.earned, g!!.target)
        if ((stars > 0.0)) {
            Save.data.o("stars")[str(g!!.level)] = maxOf((Save.data.o("stars")[str(g!!.level)] as Double?).let { _t398 -> if (truthy(_t398)) num(_t398) else 0.0 }, stars)
            Save.data["unlocked"] = maxOf(Save.data.d("unlocked"), (g!!.level + 1.0))
            Sfx.play("win", null)
        } else {
            Sfx.play("lose", null)
        }
        Shift.finish(g)
        Daily.finish(g)
        Awards.finish(g)
        Missions.finish(g)
        if (truthy(g!!.ratings.len)) {
            Save.data["bestRating"] = maxOf((Save.data["bestRating"] as Double?).let { _t399 -> if (truthy(_t399)) num(_t399) else 0.0 }, g!!.rating)
        }
        Save.write()
        App.go("results")
        if ((stars == 3.0)) {
            Secrets.clue("NEONBITES")
        }
    }

    fun arrow(dx: Double, dy: Double) {
        if (((App.screen != "map") || (UI.shopCard != null))) {
            return
        }
        App.hold = (if ((truthy(dx) || truthy(dy))) obj("dx" to dx, "dy" to dy, "t" to 0.0) else (null as Obj?))
        if (((App.hold != null) && UI.slideMap((dx * 300.0), (dy * 220.0)))) {
            Sfx.play("tap", null)
        }
    }

    fun move(x: Double?, y: Double?, sx: Double?, sy: Double?, id: Double = 0.0) {
        if ((truthy(UI.slide) && (x != null))) {
            UI.slideTo(UI.px(num(x)))
            return
        }
        if ((((x != null) && ((App.screen == "playing") || (App.screen == "tutorial"))) && (App.game != null))) {
            App.game!!.moveHand(num(x), CONFIG.unlift(y), id)
            return
        }
        if (((App.screen != "map") || (UI.shopCard != null))) {
            return
        }
        if ((sx != null)) {
            UI.panMap(num(sx), sy)
            UI.build(null)
            return
        }
        val d: Obj? = App.drag
        if (!(d != null)) {
            return
        }
        val dx: Double = (num(x) - num((d!!["lx"] as Double?)))
        val dy: Double = (num(y) - num((d!!["ly"] as Double?)))
        val now: Double = now()
        val dt: Double = maxOf(1.0, (now - num((d!!["time"] as Double?))))
        d!!["lx"] = x
        d!!["ly"] = y
        d!!["time"] = now
        d!!["moved"] = maxOf(num((d!!["moved"] as Double?)), hypot((num(x) - num(d!!["x"])), (num(y) - num((d!!["y"] as Double?)))))
        val k: Double = minOf(1.0, (dt / 50.0))
        d!!["vx"] = d!!.d("vx") + (((dx / dt) - num((d!!["vx"] as Double?))) * k)
        d!!["vy"] = d!!.d("vy") + (((dy / dt) - num((d!!["vy"] as Double?))) * k)
        if (((d!!["far"] as Boolean?) == true)) {
            UI.panMap((-dx), (-dy))
            UI.build(null)
        } else if ((num((d!!["moved"] as Double?)) > num((d!!["slop"] as Double?)))) {
            d!!["far"] = true
            UI.panMap((num(d!!["x"]) - num(x)), (num((d!!["y"] as Double?)) - num(y)))
            UI.build(null)
        }
    }

    fun up(x: Double?, y: Double?, id: Double = 0.0) {
        UI.letGo()
        val gy: Double? = (if ((y == null)) (null as Double?) else CONFIG.unlift(num(y)))
        if (((App.screen == "playing") && (App.game != null))) {
            App.game!!.letGo(x, gy, id)
        }
        if ((App.screen == "tutorial")) {
            Tutorial.up(x, gy, id)
        }
        val d: Obj? = App.drag
        App.drag = (null as Obj?)
        App.hold = (null as Obj?)
        if (((((d != null) && (x != null)) && !((d!!["far"] as Boolean?) == true)) && (App.screen == "map"))) {
            if (!(UI.tap(d!!["x"], (d!!["y"] as Double?)))) {
                if (UI.tapShop(d!!["x"], (d!!["y"] as Double?))) {
                    Sfx.play("tap", null)
                } else if ((!(Secrets.map(d!!["x"], (d!!["y"] as Double?))) && !(Eggs.map(d!!["x"], (d!!["y"] as Double?))))) {
                    UI.tapGround(d!!["x"], (d!!["y"] as Double?))
                }
            }
        } else if ((((((d != null) && !((d!!["still"] as Boolean?) == true)) && (x != null)) && (App.screen == "map")) && ((now() - num((d!!["time"] as Double?))) < 80.0))) {
            UI.slideMap(((-(num((d!!["vx"] as Double?)))) * 220.0), ((-(num((d!!["vy"] as Double?)))) * 220.0))
        }
    }

    fun tap(x: Double, y: Double, special: String?, id: Double = 0.0) {
        if (((App.screen == "loading") || (App.wait != null))) {
            return
        }
        if (((App.screen == "map") && !truthy(special))) {
            if ((UI.shopCard != null)) {
                if (((!UI.tap(x, y) && ((((x < 220.0) || (x > 740.0)) || (y < 60.0)) || (y > 478.0))) && !(((((x > 120.0) && (x < 840.0)) && (y > 226.0)) && (y < 318.0))))) {
                    UI.closeCard()
                }
                return
            }
            val b: Obj? = UI.hit(x, y)
            if (((b != null) && ((b!!["arrow"] as Arr?) != null))) {
                if (!((b!!["disabled"] as Boolean?) == true)) {
                    (b!!["arrow"] as Arr?)!!.let { _t400 -> App.arrow(_t400.d(0), _t400.d(1)) }
                }
                (b!!["arrow"] as Arr?)!!.let { _t401 -> Secrets.move(_t401.d(0), _t401.d(1)) }
                return
            }
            if (UI.buttons.some { _q, _ ->
                val q = (_q as Obj)
                (((((((q["disabled"] as Boolean?) == true) && truthy((q["icon"] as String?))) && (x >= num(q["x"]))) && (x <= (num(q["x"]) + num(q["w"])))) && (y >= num((q["y"] as Double?)))) && (y <= (num((q["y"] as Double?)) + num((q["h"] as Double?)))))
            }) {
                return
            }
            if ((!(b != null) || !(truthy((b!!["icon"] as String?))))) {
                UI.zoomGoal = (null as Obj?)
                UI.mapGoal = UI.zoomGoal
            }
            App.drag = obj("x" to x, "y" to y, "lx" to x, "ly" to y, "vx" to 0.0, "vy" to 0.0, "time" to now(), "moved" to 0.0, "far" to false, "slop" to (if ((b != null)) 30.0 else 18.0))
            return
        }
        if ((App.screen == "settings")) {
            if (truthy(special)) {
                App.go(App.from)
            } else if (!(UI.tap(UI.px(x), UI.py(y)))) {
                UI.grab(UI.px(x), UI.py(y))
            }
            return
        }
        if ((special == "pause")) {
            if ((App.screen == "playing")) {
                App.go("paused")
            } else if (arr("paused", "howto", "confirmQuit").has(App.screen)) {
                App.go("playing")
            }
            return
        }
        val mx: Double = UI.px(x)
        val my: Double = UI.py(y)
        val gy: Double = CONFIG.unlift(y)
        if (UI.tap(mx, my)) {
            return
        }
        if ((App.screen == "title")) {
            if (!Eggs.title(mx, my)) {
                Secrets.title(mx, my)
            }
            return
        }
        if ((App.screen == "tutorial")) {
            Tutorial.tap(x, gy, id)
            return
        }
        if (((App.screen == "playing") && (App.game!!.introT <= 0.0))) {
            App.game!!.tap(x, gy, id)
        }
    }
}
