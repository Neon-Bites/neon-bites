// Made by tools/convert.js from the game code. Change the game there, not here.
@file:Suppress("ALL", "UNCHECKED_CAST")

package com.neonbites.game

import com.neonbites.engine.*
import kotlin.math.*

object Secrets {
    lateinit var LIST: Arr
    var TAPS: Double = 0.0
    lateinit var MOVES: Arr
    var party: Obj? = null
    lateinit var spot: String
    var taps: Double = 0.0
    var tapT: Double = 0.0
    var step: Double = 0.0
    lateinit var ORDER: Arr
    var bite: Double = 0.0
    var biteT: Double = 0.0
    var paper: Obj? = null
    var thing: Obj? = null
    var bottleT: Double = 0.0
    var starT: Double = 0.0
    var COMBO: Double = 0.0
    var GULLS: Double = 0.0
    var DIG: Double = 0.0
    var bookPage: Double = 0.0
    lateinit var CHEATS: Arr
    lateinit var said: String
    var page: Double = 0.0
    lateinit var KEYS: Arr
    var MAX: Double = 0.0
    lateinit var text: String
    lateinit var note: String
    var good: Boolean = false

    fun setup() {
        LIST = arr(obj("id" to "NEONBITES", "code" to true, "name" to "NEON BITES", "shells" to 500.0, "item" to "", "n" to 0.0, "say" to "500 shells!", "from" to "On the receipt", "hint" to "Cook a perfect shift and win all 3 stars."), obj("id" to "JACKPOT", "code" to true, "name" to "JACKPOT", "shells" to 0.0, "item" to "mega", "n" to 1.0, "say" to "10x MONEY in your next shift!", "from" to "Sky-high combo", "hint" to "Serve quickly, again and again, and keep your combo going."), obj("id" to "BEACHPARTY", "code" to true, "name" to "BEACH PARTY", "shells" to 0.0, "item" to "double", "n" to 5.0, "say" to "5 DOUBLE MONEY boosts!", "from" to "Message in a bottle", "hint" to "Something floats on the sea while you cook. Tap it!"), obj("id" to "GOLDRUSH", "code" to true, "name" to "GOLD RUSH", "shells" to 0.0, "item" to "gold", "n" to 5.0, "say" to "5 GOLD RUSH boosts!", "from" to "In the fountain", "hint" to "What shines in the fountain in town? Keep tapping it."), obj("id" to "CHILLOUT", "code" to true, "name" to "CHILL OUT", "shells" to 0.0, "item" to "calm", "n" to 5.0, "say" to "5 CALM CROWD boosts!", "from" to "A friend whispers", "hint" to "Friends share their secrets. Win a heart from a regular."), obj("id" to "BIRDBRAIN", "code" to true, "name" to "BIRD BRAIN", "shells" to 0.0, "item" to "time", "n" to 5.0, "say" to "5 EXTRA TIME boosts!", "from" to "From the seagulls", "hint" to "Seagulls steal more than food. Keep chasing them away."), obj("id" to "RECYCLE", "code" to true, "name" to "RECYCLE", "shells" to 400.0, "item" to "", "n" to 0.0, "say" to "400 shells!", "from" to "Found in the trash", "hint" to "Someone threw a note away. Dig in the trash can."), obj("id" to "LOSTWALLET", "code" to true, "name" to "LOST WALLET", "shells" to 800.0, "item" to "", "n" to 0.0, "say" to "800 shells!", "from" to "Dropped at the door", "hint" to "Rude customers drop things when you kick them out."), obj("id" to "FIVESTAR", "code" to true, "name" to "FIVE STAR", "shells" to 1000.0, "item" to "", "n" to 0.0, "say" to "1,000 shells!", "from" to "From the food critic", "hint" to "Impress the one with the notebook."), obj("id" to "NIGHTOWL", "code" to true, "name" to "NIGHT OWL", "shells" to 500.0, "item" to "mega", "n" to 1.0, "say" to "500 shells and 10x MONEY!", "from" to "A falling star", "hint" to "Catch a falling star during Neon Rush."), obj("id" to "logo", "code" to false, "name" to "KNOCK KNOCK", "shells" to 300.0, "item" to "", "n" to 0.0, "say" to "300 shells!", "from" to "", "hint" to "Knock on the big NEON BITES sign again and again."), obj("id" to "drink", "code" to false, "name" to "SO THIRSTY", "shells" to 0.0, "item" to "time", "n" to 5.0, "say" to "5 EXTRA TIME boosts!", "from" to "", "hint" to "The drink on the start screen looks very tasty."), obj("id" to "wheel", "code" to false, "name" to "FREE RIDE", "shells" to 0.0, "item" to "double", "n" to 3.0, "say" to "3 DOUBLE MONEY boosts!", "from" to "", "hint" to "Somebody should give the big wheel on the map a push."), obj("id" to "steps", "code" to false, "name" to "OLD SCHOOL", "shells" to 1000.0, "item" to "mega", "n" to 1.0, "say" to "1,000 shells and 10x MONEY!", "from" to "", "hint" to "On the map: up, up, down, down, left, right, left, right."), obj("id" to "cheats", "code" to false, "name" to "CHEAT MENU", "shells" to 0.0, "item" to "", "n" to 0.0, "say" to "", "from" to "", "hint" to "The food and the cola on the start screen hide a menu. Tap them in the right order."))
        TAPS = 7.0
        MOVES = arr("up", "up", "down", "down", "left", "right", "left", "right")
        party = (null as Obj?)
        spot = ""
        taps = 0.0
        tapT = 0.0
        step = 0.0
        ORDER = arr("dog", "dog", "cola", "dog", "cola", "cola")
        bite = 0.0
        biteT = 0.0
        paper = (null as Obj?)
        thing = (null as Obj?)
        bottleT = 0.0
        starT = 0.0
        COMBO = 5.0
        GULLS = 3.0
        DIG = 5.0
        bookPage = 0.0
        CHEATS = arr(obj("key" to "burn", "name" to "NEVER BURN", "icon" to "pan", "desc" to "Food never gets ruined", "once" to false), obj("key" to "cook", "name" to "INSTANT COOK", "icon" to "bolt", "desc" to "Everything is ready in a blink", "once" to false), obj("key" to "calm", "name" to "ENDLESS PATIENCE", "icon" to "heart", "desc" to "Customers wait forever", "once" to false), obj("key" to "money", "name" to "10x MONEY", "icon" to "trophy", "desc" to "Every order pays ten times as much", "once" to false), obj("key" to "fever", "name" to "ALWAYS FEVER", "icon" to "flame", "desc" to "Double tips all shift long", "once" to false), obj("key" to "time", "name" to "+60 SECONDS", "icon" to "clock", "desc" to "Every shift lasts a minute longer", "once" to false), obj("key" to "polite", "name" to "NO RUDE GUESTS", "icon" to "happy", "desc" to "Everybody pays", "once" to false), obj("key" to "shells", "name" to "+10,000 SHELLS", "icon" to "coin", "desc" to "As often as you like", "once" to true), obj("key" to "shops", "name" to "ALL RESTAURANTS", "icon" to "map", "desc" to "The whole town is yours", "once" to true), obj("key" to "upgrades", "name" to "MAX UPGRADES", "icon" to "upgrade", "desc" to "For the restaurant you are in", "once" to true), obj("key" to "stars", "name" to "5 STAR NAME", "icon" to "star", "desc" to "For the restaurant you are in", "once" to true), obj("key" to "boosts", "name" to "FULL BOOSTS", "icon" to "gift", "desc" to "9 of every boost", "once" to true), obj("key" to "server", "name" to "AUTO SERVER", "icon" to "main", "desc" to "Dresses and serves, super fast", "once" to false), obj("key" to "chef", "name" to "AUTO COOK", "icon" to "pan", "desc" to "Cooks every order, super fast", "once" to false), obj("key" to "combo", "name" to "ENDLESS COMBO", "icon" to "bolt", "desc" to "Your combo never runs out", "once" to false), obj("key" to "tips", "name" to "TRIPLE TIPS", "icon" to "coin", "desc" to "Tips are three times bigger", "once" to false), obj("key" to "self", "name" to "SELF COOKING", "icon" to "pan", "desc" to "Food flips and stirs itself", "once" to false), obj("key" to "warm", "name" to "MAGIC WARMER", "icon" to "flame", "desc" to "Food in it never goes off", "once" to false), obj("key" to "nogull", "name" to "NO SEAGULLS", "icon" to "trash", "desc" to "Your food is safe from birds", "once" to false), obj("key" to "crowd", "name" to "BUSY BEACH", "icon" to "happy", "desc" to "The queue is always full", "once" to false), obj("key" to "small", "name" to "SMALL ORDERS", "icon" to "plate", "desc" to "Everyone wants just one thing", "once" to false), obj("key" to "night", "name" to "NEON ALL DAY", "icon" to "star", "desc" to "Neon Rush lasts the whole shift", "once" to false), obj("key" to "reviews", "name" to "HAPPY REVIEWS", "icon" to "heart", "desc" to "Served customers give 5 stars", "once" to false), obj("key" to "dance", "name" to "DANCE PARTY", "icon" to "music", "desc" to "Customers cannot stand still", "once" to false), obj("key" to "friends", "name" to "BEST FRIENDS", "icon" to "gift", "desc" to "With all regulars of this place", "once" to true), obj("key" to "levels", "name" to "+5 LEVELS", "icon" to "levels", "desc" to "For the restaurant you are in", "once" to true))
        said = ""
        page = 0.0
        KEYS = arr("QWERTYUIOP", "ASDFGHJKL", "ZXCVBNM")
        MAX = 12.0
        text = ""
        note = ""
        good = false
    }

    fun has(id: String): Boolean {
        return !(!(truthy((((Save.data["secrets"] as Obj?) ?: obj())[id] as Double?))))
    }

    fun found(): Double {
        return Secrets.LIST.filter { _s, _ ->
            val s = (_s as Obj)
            Secrets.has(s.s("id"))
        }.len
    }

    fun win(s: Obj) {
        val all: Obj? = run { Save.data["secrets"] = ((Save.data["secrets"] as Obj?) ?: obj()); (Save.data["secrets"] as Obj?) }
        all!![s.s("id")] = 1.0
        if (truthy(s.d("shells"))) {
            Save.data["coins"] = plus(Save.data["coins"], s.d("shells"))
        }
        if (truthy(s.s("item"))) {
            Boosts.set(s.s("item"), (Boosts.have(s.s("item")) + s.d("n")))
            if (((Boosts.prize(s.s("item")) != null) && !(truthy((Save.data["armed"] as String?))))) {
                Save.data["armed"] = s.s("item")
            }
        }
        Save.write()
        Sfx.play("award", null)
        Secrets.party = obj("name" to s.s("name"), "say" to s.s("say"), "t" to now(), "on" to App.screen)
        UI.build(null)
    }

    fun knock(id: String): Boolean {
        val s: Obj? = (Secrets.LIST.find { _q, _ ->
            val q = (_q as Obj)
            (q.s("id") == id)
        } as Obj?)
        val now: Double = now()
        if ((!(s != null) || Secrets.has(id))) {
            return false
        }
        Secrets.taps = (if (((Secrets.spot == id) && ((now - Secrets.tapT) < 900.0))) (Secrets.taps + 1.0) else 1.0)
        Secrets.spot = id
        Secrets.tapT = now
        if ((Secrets.taps >= Secrets.TAPS)) {
            Secrets.taps = 0.0
            Secrets.win(s!!)
        } else if ((Secrets.taps > 1.0)) {
            Sfx.play("ding", (0.8 + (0.1 * Secrets.taps)))
        }
        return true
    }

    fun title(x: Double, y: Double) {
        if (((((x > 160.0) && (x < 440.0)) && (y > 40.0)) && (y < 258.0))) {
            Secrets.knock("logo")
        } else if (((((x > 352.0) && (x < 424.0)) && (y > 380.0)) && (y < 486.0))) {
            if (!Secrets.menu("cola")) {
                Secrets.knock("drink")
            }
        } else if (((((x > 180.0) && (x < 322.0)) && (y > 374.0)) && (y < 490.0))) {
            Secrets.spot = ""
            Secrets.menu("dog")
        }
    }

    fun menu(what: String): Boolean {
        val now: Double = now()
        if (((now - Secrets.biteT) > 2000.0)) {
            Secrets.bite = 0.0
        }
        Secrets.biteT = now
        Secrets.bite = (if ((what == (Secrets.ORDER[Secrets.bite] as String?))) (Secrets.bite + 1.0) else (if ((what == "dog")) (if ((Secrets.bite == 2.0)) 2.0 else 1.0) else 0.0))
        if ((Secrets.bite > 1.0)) {
            Sfx.play("ding", (0.8 + (0.1 * Secrets.bite)))
        }
        if ((Secrets.bite < Secrets.ORDER.len)) {
            return false
        }
        Secrets.bite = 0.0
        val all: Obj? = run { Save.data["secrets"] = ((Save.data["secrets"] as Obj?) ?: obj()); (Save.data["secrets"] as Obj?) }
        all!!["cheats"] = 1.0
        Save.write()
        Sfx.play("award", null)
        Secrets.said = ""
        Secrets.page = 0.0
        App.go("cheats")
        return true
    }

    fun map(x: Any?, y: Double?): Boolean {
        val mx: Double = (UI.mapX + (num(x) / num(UI.mapZ)))
        val my: Double = (UI.mapY + (num(y) / num(UI.mapZ)))
        return (((((abs((mx - 264.0)) < 90.0) && (my > 70.0)) && (my < 270.0)) && Secrets.knock("wheel")) || (((abs((mx - 840.0)) < 85.0) && (abs((my - 345.0)) < 85.0)) && Secrets.dig("GOLDRUSH")))
    }

    fun move(dx: Double, dy: Double) {
        val m: String = (if ((dy < 0.0)) "up" else (if ((dy > 0.0)) "down" else (if ((dx < 0.0)) "left" else "right")))
        val s: Obj? = (Secrets.LIST.find { _q, _ ->
            val q = (_q as Obj)
            (q.s("id") == "steps")
        } as Obj?)
        Secrets.step = (if ((m == (Secrets.MOVES[Secrets.step] as String?))) (Secrets.step + 1.0) else (if ((m == "up")) (if ((Secrets.step == 2.0)) 2.0 else 1.0) else 0.0))
        if ((Secrets.step < Secrets.MOVES.len)) {
            return
        }
        Secrets.step = 0.0
        if (((s != null) && !Secrets.has("steps"))) {
            Secrets.win(s!!)
        }
    }

    fun noted(id: String): Boolean {
        return !(!(truthy((((Save.data["notes"] as Obj?) ?: obj())[id] as Double?))))
    }

    fun hidden(id: String): Boolean {
        return ((!Save.locked && !Secrets.has(id)) && !Secrets.noted(id))
    }

    fun news(): Boolean {
        return Secrets.LIST.some { _s, _ ->
            val s = (_s as Obj)
            ((s.b("code") && Secrets.noted(s.s("id"))) && !(Secrets.has(s.s("id"))))
        }
    }

    fun clue(id: String): Boolean {
        if (!Secrets.hidden(id)) {
            return false
        }
        val s: Obj? = (Secrets.LIST.find { _q, _ ->
            val q = (_q as Obj)
            (q.s("id") == id)
        } as Obj?)
        val all: Obj? = run { Save.data["notes"] = ((Save.data["notes"] as Obj?) ?: obj()); (Save.data["notes"] as Obj?) }
        all!![id] = 1.0
        Save.write()
        Sfx.play("critic", null)
        Secrets.paper = obj("from" to s!!.s("from"), "code" to s!!.s("id"), "t" to now())
        return true
    }

    fun dig(id: String): Boolean {
        if (!Secrets.hidden(id)) {
            return false
        }
        val now: Double = now()
        Secrets.taps = (if (((Secrets.spot == id) && ((now - Secrets.tapT) < 1200.0))) (Secrets.taps + 1.0) else 1.0)
        Secrets.spot = id
        Secrets.tapT = now
        if ((Secrets.taps >= Secrets.DIG)) {
            Secrets.taps = 0.0
            Secrets.clue(id)
        } else {
            Sfx.play("ding", (0.8 + (0.1 * Secrets.taps)))
        }
        return true
    }

    fun begin(game: Game?) {
        Secrets.thing = (null as Obj?)
        Secrets.bottleT = (if (((game!!.level >= 2.0) && Secrets.hidden("BEACHPARTY"))) (game!!.time * (0.45 + (random() * 0.35))) else 0.0)
        Secrets.starT = (if (Secrets.hidden("NIGHTOWL")) (14.0 + (random() * 8.0)) else 0.0)
    }

    fun update(dt: Double, game: Game) {
        if (Save.locked) {
            return
        }
        val ex: Any? = CONFIG.VIEW["x"]
        val q: Obj? = Secrets.thing
        if ((q != null)) {
            q!!["t"] = q!!.d("t") + dt
            q!!["x"] = num(q!!["x"]) + ((if ((q!!.s("kind") == "star")) 210.0 else 62.0) * dt)
            if ((q!!.s("kind") == "star")) {
                q!!["y"] = num((q!!["y"] as Double?)) + (14.0 * dt)
            }
            if ((num(q!!["x"]) > ((CONFIG.W + 60.0) + num(ex)))) {
                Secrets.thing = (null as Obj?)
            }
            return
        }
        if (((Secrets.bottleT > 0.0) && (game.time <= Secrets.bottleT))) {
            Secrets.bottleT = 0.0
            if (Secrets.hidden("BEACHPARTY")) {
                Secrets.thing = obj("kind" to "bottle", "x" to (-50.0 - num(ex)), "y" to 176.0, "t" to 0.0)
            }
        } else if ((((Secrets.starT > 0.0) && game.rush) && (game.time <= Secrets.starT))) {
            Secrets.starT = 0.0
            if (Secrets.hidden("NIGHTOWL")) {
                Secrets.thing = obj("kind" to "star", "x" to (-50.0 - num(ex)), "y" to 84.0, "t" to 0.0)
                Sfx.play("star", null)
            }
        }
    }

    fun tapThing(game: Game, x: Any?, y: Double?): Boolean {
        if (Save.locked) {
            return false
        }
        val q: Obj? = Secrets.thing
        if (((q != null) && (hypot((num(x) - num(q!!["x"])), (num(y) - num((q!!["y"] as Double?)))) < 48.0))) {
            val bottle: Boolean = (q!!.s("kind") == "bottle")
            FX.puff(q!!["x"], (q!!["y"] as Double?), (if (bottle) "#ffffff" else "#ffe14d"), 10.0, 8.0, 50.0)
            Secrets.thing = (null as Obj?)
            Secrets.clue((if (bottle) "BEACHPARTY" else "NIGHTOWL"))
            return true
        }
        val T: Obj? = (game.stations.find { _s, _ ->
            val s = (_s as Entity)
            (s.def!!.s("kind") == "trash")
        } as Entity?)!!.def
        if ((((((num(x) > num(T!!["x"])) && (num(x) < num(plus(T!!["x"], T!!["w"])))) && (num(y) > num((T!!["y"] as Double?)))) && (num(y) < (num((T!!["y"] as Double?)) + num((T!!["h"] as Double?))))) && Secrets.hidden("RECYCLE"))) {
            game.trashFly((num(T!!["x"]) + (num(T!!["w"]) / 2.0)), (num((T!!["y"] as Double?)) + 40.0))
            Secrets.dig("RECYCLE")
            return true
        }
        return false
    }

    fun drawThing(ctx: Ctx, kind: String) {
        val q: Obj? = Secrets.thing
        if (((!(q != null) || (q!!.s("kind") != kind)) || Save.locked)) {
            return
        }
        CONFIG.at2(ctx, q!!["x"], (q!!["y"] as Double?), { Secrets.paintThing(ctx, kind, q!!) })
    }

    fun paintThing(ctx: Ctx, kind: String, q: Obj) {
        ctx.save()
        ctx.lineJoin = "round"
        ctx.lineCap = "round"
        if ((kind == "star")) {
            ctx.translate(num(q["x"]), num((q["y"] as Double?)))
            for (_i in 1 until 9) {
                val i = _i.toDouble()
                ctx.globalAlpha = (0.5 - (i * 0.055))
                ctx.beginPath()
                ctx.arc(((-i) * 14.0), ((-i) * 2.4), (11.0 - i), 0.0, 7.0)
                ctx.fillStyle = (if (truthy((i % 2.0))) "#ffe14d" else "#ffffff")
                ctx.fill()
            }
            ctx.globalAlpha = 1.0
            ctx.rotate((q.d("t") * 5.0))
            GUI.icon(ctx, "star", 0.0, 0.0, 21.0, null)
        } else {
            ctx.translate(num(q["x"]), (num((q["y"] as Double?)) + (sin((q.d("t") * 2.6)) * 4.0)))
            ctx.save()
            ctx.rotate((-0.95 + (sin((q.d("t") * 1.9)) * 0.14)))
            ctx.beginPath()
            ctx.moveTo(-9.0, 20.0)
            ctx.lineTo(-9.0, -6.0)
            ctx.quadraticCurveTo(-9.0, -13.0, -4.5, -16.0)
            ctx.lineTo(-4.5, -26.0)
            ctx.lineTo(4.5, -26.0)
            ctx.lineTo(4.5, -16.0)
            ctx.quadraticCurveTo(9.0, -13.0, 9.0, -6.0)
            ctx.lineTo(9.0, 20.0)
            ctx.quadraticCurveTo(0.0, 25.0, -9.0, 20.0)
            ctx.closePath()
            ctx.fillStyle = "#8fe8b0"
            ctx.fill()
            ctx.lineWidth = 3.0
            ctx.strokeStyle = GUI.INK
            ctx.stroke()
            Art.rr(ctx, -4.5, -9.0, 9.0, 26.0, 3.0)
            ctx.fillStyle = "#fff3d0"
            ctx.fill()
            ctx.lineWidth = 1.5
            ctx.strokeStyle = "#c98a4a"
            ctx.stroke()
            ctx.fillStyle = "#e8402a"
            ctx.fillRect(-4.5, 1.0, 9.0, 4.0)
            Art.rr(ctx, -4.0, -33.0, 8.0, 9.0, 2.0)
            ctx.fillStyle = "#c98a4a"
            ctx.fill()
            ctx.lineWidth = 2.5
            ctx.strokeStyle = GUI.INK
            ctx.stroke()
            ctx.beginPath()
            ctx.moveTo(-5.5, 12.0)
            ctx.lineTo(-5.5, -4.0)
            ctx.lineWidth = 2.5
            ctx.strokeStyle = "rgba(255,255,255,.8)"
            ctx.stroke()
            ctx.restore()
            for (_t253 in arr(arr(25.0, 0.9), arr(36.0, 0.5))) {
                val _t254 = (_t253 as Arr)
                val r: Double = _t254.d(0)
                val a: Double = _t254.d(1)
                ctx.beginPath()
                ctx.ellipse(0.0, 14.0, r, 5.0, 0.0, 0.1, (PI - 0.1))
                ctx.lineWidth = 3.0
                ctx.strokeStyle = "rgba(255,255,255,${str(a)})"
                ctx.stroke()
            }
        }
        ctx.restore()
    }

    fun drawPaper(ctx: Ctx) {
        val p: Obj? = Secrets.paper
        if (!(p != null)) {
            return
        }
        val age: Double = ((now() - p!!.d("t")) / 1000.0)
        if ((((age > 5.0) || (age < 0.0)) || arr("code", "book").has(App.screen))) {
            Secrets.paper = (null as Obj?)
            return
        }
        if ((Secrets.party != null)) {
            return
        }
        val play: Boolean = (App.screen == "playing")
        val k: Double = minOf(1.0, (age / 0.25))
        val x: Double = (if (play) 672.0 else 480.0)
        val y: Double = (if (play) CONFIG.lift(31.0) else 60.0)
        val s: Double = (((if (play) 0.92 else 1.25) * (0.6 + (0.4 * k))) * (1.0 + (0.12 * sin((k * PI)))))
        ctx.save()
        ctx.globalAlpha = maxOf(0.0, minOf(1.0, (age / 0.1), ((5.0 - age) / 0.4)))
        ctx.translate(x, y)
        ctx.rotate((if (play) 0.0 else -0.015))
        ctx.scale(s, s)
        GUI.shade(ctx, 9.0, 4.0, { 
            Art.rr(ctx, -222.0, -29.0, 444.0, 58.0, 9.0)
            ctx.fillStyle = "#c98a4a"
            ctx.fill()
        })
        Art.rr(ctx, -222.0, -29.0, 444.0, 58.0, 9.0)
        ctx.fillStyle = "#fff6d8"
        ctx.fill()
        ctx.lineWidth = 3.5
        ctx.strokeStyle = GUI.INK
        ctx.stroke()
        GUI.icon(ctx, "lock", -194.0, 0.0, 17.0, null)
        GUI.fit(ctx, p!!.s("from"), -166.0, -13.0, 15.0, 190.0, "#8a2ac8", "left", 0.0, 900.0)
        GUI.fit(ctx, "Use it in SETTINGS > SECRET CODE", -166.0, 11.0, 13.0, 190.0, "#5a2e12", "left", 0.0, 600.0)
        Art.rr(ctx, 32.0, -21.0, 180.0, 42.0, 8.0)
        ctx.fillStyle = "#ffe07a"
        ctx.fill()
        ctx.lineWidth = 2.0
        ctx.strokeStyle = "#c98a4a"
        ctx.stroke()
        GUI.fit(ctx, p!!.s("code"), 122.0, 1.0, 25.0, 166.0, "#d8560e", "center")
        ctx.restore()
    }

    fun use(id: String) {
        Secrets.text = id
        Secrets.enter()
        UI.build(null)
    }

    fun bookSpot(i: Double): Arr {
        return arr((42.0 + ((i % 2.0) * 443.0)), (74.0 + (floor((i / 2.0)) * 72.0)))
    }

    fun codes(): Arr {
        return Secrets.LIST.filter { _s, _ ->
            val s = (_s as Obj)
            s.b("code")
        }
    }

    fun buildBook(ui: Any?, app: Any? = null) {
        if (truthy(Secrets.bookPage)) {
            Eggs.build(ui, null)
        } else {
            Secrets.codes().forEach { _s, _i ->
                val s = (_s as Obj)
                val i = num(_i)
                val _t255 = Secrets.bookSpot(i)
                val x: Double = _t255.d(0)
                val y: Double = _t255.d(1)
                if ((Secrets.noted(s.s("id")) && !(Secrets.has(s.s("id"))))) {
                    UI.btn((x + 344.0), (y + 15.0), 80.0, 38.0, "USE", { Secrets.use(s.s("id")) }, "#39ff88", obj("size" to 20.0, "pulse" to true))
                }
            }
        }
        UI.btn(250.0, 478.0, 220.0, 52.0, "BACK", { App.go("code") }, "#ffffff", obj("size" to 23.0, "icon" to "back"))
        UI.btn(490.0, 478.0, 220.0, 52.0, (if (truthy(Secrets.bookPage)) "CODES" else "SURPRISES"), { 
            Secrets.bookPage = (1.0 - Secrets.bookPage)
            UI.build(null)
        }, "#ff8a1a", obj("size" to 21.0, "icon" to (if (truthy(Secrets.bookPage)) "lock" else "star")))
    }

    fun drawBook(ctx: Ctx, t: Double, TX: String) {
        if (truthy(Secrets.bookPage)) {
            Eggs.draw(ctx, TX)
            return
        }
        GUI.box(ctx, 24.0, 40.0, 912.0, 428.0, "CODE BOOK", "#a050e8")
        Secrets.codes().forEach { _s, _i ->
            val s = (_s as Obj)
            val i = num(_i)
            val _t256 = Secrets.bookSpot(i)
            val x: Double = _t256.d(0)
            val y: Double = _t256.d(1)
            val used: Boolean = Secrets.has(s.s("id"))
            val got: Boolean = (used || Secrets.noted(s.s("id")))
            val ready: Boolean = (got && !used)
            GUI.card(ctx, x, y, 433.0, 68.0, ready)
            GUI.icon(ctx, (if (got) "star" else "lock"), (x + 30.0), (y + 34.0), 15.0, null)
            GUI.fit(ctx, (if (got) s.s("id") else "? ? ? ? ?"), (x + 58.0), (y + 20.0), 20.0, 270.0, (if (got) "#d8560e" else "#a08a68"), "left")
            GUI.fit(ctx, (if (got) "${s.s("from")}: ${s.s("say")}" else s.s("hint")), (x + 58.0), (y + 47.0), 14.5, (if (ready) 278.0 else (if (got) 300.0 else 364.0)), TX, "left", 0.0, 600.0)
            if (used) {
                GUI.icon(ctx, "check", (x + 384.0), (y + 26.0), 12.0, null)
                Sprites.Art_text(ctx, "USED", (x + 384.0), (y + 50.0), 13.0, "#2a8a1a", "center", 0.0, 900.0)
            }
        }
        val n: Double = Secrets.codes().filter { _s, _ ->
            val s = (_s as Obj)
            (Secrets.has(s.s("id")) || Secrets.noted(s.s("id")))
        }.len
        GUI.fit(ctx, (if ((n < 10.0)) "${str(n)} of 10 codes found. Just play, and keep your eyes open!" else "All found! Last secret, on the start screen: tap food, food, cola, food, cola, cola."), 480.0, 446.0, 17.0, 760.0, TX, "center", 0.0, 600.0)
    }

    fun cheatName(c: Obj): String {
        return (if ((c.s("key") == "warm")) "MAGIC ${CONFIG.keeper()}" else c.s("name"))
    }

    fun on(key: String): Boolean {
        return !(!(((((Save.data["cheats"] as Obj?) ?: obj())[key] as Boolean?) == true)))
    }

    fun spent(key: String): Boolean {
        if ((key == "shops")) {
            return CONFIG.SHOPS.keys().every { _id, _ ->
                val id = (_id as String)
                Save.owns(id)
            }
        }
        if ((key == "upgrades")) {
            return CONFIG.shopUpgrades().every { _t257, _ ->
                val _t258 = (_t257 as Arr)
                val k: String? = (_t258[0] as String?)
                val u: Obj = _t258.o(1)
                ((Save.upg(k) >= u.a("costs").len) || (truthy((u["not"] as String?)) && !(truthy(Save.upg(k)))))
            }
        }
        if ((key == "stars")) {
            return (Reviews.rep(null) >= 5.0)
        }
        if ((key == "friends")) {
            return Regulars.here().every { _i, _ ->
                val i = num(_i)
                (Regulars.hearts(i) >= 3.0)
            }
        }
        if ((key == "boosts")) {
            return Boosts.ITEMS.concat(Boosts.PRIZES).every { _b, _ ->
                val b = (_b as Obj)
                (Boosts.have(b.s("key")) >= Boosts.MAX)
            }
        }
        return false
    }

    fun cheat(c: Obj) {
        val d: Obj = Save.data
        if (!c.b("once")) {
            val all: Obj? = run { d["cheats"] = ((d["cheats"] as Obj?) ?: obj()); (d["cheats"] as Obj?) }
            all!![c.s("key")] = !((all!![c.s("key")] as Boolean?) == true)
            Secrets.said = "${Secrets.cheatName(c)} is ${(if (((all!![c.s("key")] as Boolean?) == true)) "ON" else "OFF")}"
        } else {
            if ((c.s("key") == "shells")) {
                d["coins"] = plus(d["coins"], 10000.0)
            }
            if ((c.s("key") == "shops")) {
                for (_id in CONFIG.SHOPS.keys()) {
                    val id = (_id as String)
                    if (!Save.owns(id)) {
                        d.a("owned").push(id)
                    }
                }
            }
            if ((c.s("key") == "upgrades")) {
                for (_t259 in CONFIG.shopUpgrades()) {
                    val _t260 = (_t259 as Arr)
                    val k: String? = (_t260[0] as String?)
                    val u: Obj = _t260.o(1)
                    if ((!(truthy((u["not"] as String?))) || truthy(Save.upg(k)))) {
                        Save.setUpg(k, u.a("costs").len)
                    }
                }
            }
            if ((c.s("key") == "stars")) {
                val rep: Obj? = run { d["rep"] = ((d["rep"] as Obj?) ?: obj()); (d["rep"] as Obj?) }
                rep!![str((d["shop"] as String?))] = 5.0
            }
            if ((c.s("key") == "boosts")) {
                for (_b in Boosts.ITEMS.concat(Boosts.PRIZES)) {
                    val b = (_b as Obj)
                    Boosts.set(b.s("key"), maxOf(Boosts.MAX, Boosts.have(b.s("key"))))
                }
            }
            if ((c.s("key") == "friends")) {
                val f: Obj? = Regulars.book()
                for (_i in Regulars.here()) {
                    val i = num(_i)
                    f!![str(i)] = maxOf(Regulars.visits(i), 15.0)
                }
            }
            if ((c.s("key") == "levels")) {
                d["unlocked"] = d.d("unlocked") + 5.0
            }
            Secrets.said = (if ((c.s("key") == "levels")) "Level ${str(d.d("unlocked"))} is open!" else (if ((c.s("key") == "shells")) "10,000 shells for you!" else "${c.s("name")}: done!"))
            Sfx.play("cash", null)
        }
        Save.write()
        UI.build(null)
    }

    fun spotOf(i: Double): Arr {
        return (if (truthy(Secrets.page)) arr((42.0 + ((i % 3.0) * 296.0)), (76.0 + (floor((i / 3.0)) * 89.0))) else arr((if ((i > 11.0)) (190.0 + ((i - 12.0) * 296.0)) else (42.0 + ((i % 3.0) * 296.0))), (73.0 + (floor((i / 3.0)) * 71.0))))
    }

    fun shown(): Arr {
        return (if (truthy(Secrets.page)) Secrets.CHEATS.slice(14.0) else Secrets.CHEATS.slice(0.0, 14.0))
    }

    fun anyOn(): Boolean {
        return Secrets.CHEATS.some { _c, _ ->
            val c = (_c as Obj)
            (!c.b("once") && Secrets.on(c.s("key")))
        }
    }

    fun allOff() {
        Save.data["cheats"] = obj()
        Secrets.said = "All cheats are OFF"
        Save.write()
        UI.build(null)
    }

    fun buildCheats(ui: Any?, app: Any? = null) {
        Secrets.shown().forEach { _c, _i ->
            val c = (_c as Obj)
            val i = num(_i)
            val _t261 = Secrets.spotOf(i)
            val x: Double = _t261.d(0)
            val y: Double = _t261.d(1)
            val on: Boolean = (!c.b("once") && Secrets.on(c.s("key")))
            val spent: Boolean = (c.b("once") && Secrets.spent(c.s("key")))
            UI.btn((x + 194.0), (y + (if (truthy(Secrets.page)) 38.0 else 28.0)), 82.0, (if (truthy(Secrets.page)) 36.0 else 33.0), (if (c.b("once")) (if (spent) "DONE" else "GET") else (if (on) "ON" else "OFF")), { Secrets.cheat(c) }, (if (c.b("once")) "#ffe14d" else (if (on) "#39ff88" else "#ffffff")), obj("size" to 19.0, "disabled" to spent))
        }
        UI.btn(138.0, 478.0, 220.0, 52.0, "ALL OFF", { Secrets.allOff() }, "#ff2e88", obj("size" to 23.0, "disabled" to !Secrets.anyOn()))
        UI.btn(370.0, 478.0, 220.0, 52.0, "BACK", { 
            Secrets.page = 0.0
            App.go("title")
        }, "#ffffff", obj("size" to 23.0, "icon" to "back"))
        UI.btn(602.0, 478.0, 220.0, 52.0, (if (truthy(Secrets.page)) "FIRST PAGE" else "MORE CHEATS"), { 
            Secrets.page = (1.0 - Secrets.page)
            Secrets.said = ""
            UI.build(null)
        }, "#a86af0", obj("size" to 21.0))
    }

    fun drawCheats(ctx: Ctx, t: Double, TX: String) {
        GUI.box(ctx, 24.0, 40.0, 912.0, 428.0, "CHEAT MENU", "#7a2ac0")
        Secrets.shown().forEach { _c, _i ->
            val c = (_c as Obj)
            val i = num(_i)
            val _t262 = Secrets.spotOf(i)
            val x: Double = _t262.d(0)
            val y: Double = _t262.d(1)
            GUI.card(ctx, x, y, 286.0, (if (truthy(Secrets.page)) 82.0 else 66.0), (!c.b("once") && Secrets.on(c.s("key"))))
            UI.badge(ctx, (x + 36.0), (y + (if (truthy(Secrets.page)) 41.0 else 33.0)), c.s("icon"))
            GUI.fit(ctx, Secrets.cheatName(c), (x + 72.0), (y + (if (truthy(Secrets.page)) 20.0 else 15.0)), 18.0, 204.0, "#8a2ac8", "left")
            GUI.wrap(ctx, c.s("desc"), (x + 72.0), (y + (if (truthy(Secrets.page)) 54.0 else 43.0)), 14.0, 118.0, 16.0, TX)
        }
        GUI.fit(ctx, (if (truthy(Secrets.said)) Secrets.said else "Page ${str((Secrets.page + 1.0))} of 2. Cheats stay on until you switch them off."), 480.0, 446.0, 17.0, 700.0, (if (truthy(Secrets.said)) "#2a8a1a" else TX), "center", 0.0, 600.0)
    }

    fun open(app: Any? = null) {
        Secrets.bookPage = 0.0
        Secrets.text = ""
        Secrets.note = ""
        Secrets.good = false
        App.go("code")
    }

    fun key(k: String): Boolean {
        if ((App.screen != "code")) {
            return false
        }
        val up: String = k.uppercase()
        if ((k == "Backspace")) {
            Secrets.text = Secrets.text.cut(0.0, maxOf(0.0, (Secrets.text.len - 1.0)))
        } else if ((k == "Enter")) {
            Secrets.enter()
        } else if (((up.len == 1.0) && "ABCDEFGHIJKLMNOPQRSTUVWXYZ".contains(up))) {
            if ((Secrets.text.len < Secrets.MAX)) {
                Secrets.text = Secrets.text + up
            }
            Secrets.note = ""
        } else {
            return false
        }
        UI.build(null)
        return true
    }

    fun enter() {
        if (!truthy(Secrets.text)) {
            return
        }
        val s: Obj? = (Secrets.LIST.find { _q, _ ->
            val q = (_q as Obj)
            (q.b("code") && (q.s("id") == Secrets.text))
        } as Obj?)
        Secrets.good = false
        if (!(s != null)) {
            Secrets.note = "That is not a secret code."
            Sfx.play("nope", null)
        } else if (Secrets.has(s!!.s("id"))) {
            Secrets.note = "You already used this code."
            Sfx.play("nope", null)
        } else {
            Secrets.good = true
            Secrets.note = "${s!!.s("name")}: ${s!!.s("say")}"
            Secrets.win(s!!)
        }
        Secrets.text = ""
    }

    fun build(ui: Any?, app: Any? = null) {
        Secrets.KEYS.forEach { _row, _r ->
            val row = (_row as String)
            val r = num(_r)
            row.splitArr("").forEach { _c, _i ->
                val c = (_c as String)
                val i = num(_i)
                UI.btn(((((480.0 - (row.len * 29.0)) + (i * 58.0)) + 3.0) - (if ((r == 2.0)) 29.0 else 0.0)), (152.0 + (r * 54.0)), 52.0, 48.0, c, { Secrets.key(c) }, "#ffffff", obj("size" to 24.0))
            }
        }
        UI.btn(657.0, 260.0, 106.0, 48.0, "DELETE", { Secrets.key("Backspace") }, "#ff8a1a", obj("size" to 18.0, "disabled" to !truthy(Secrets.text)))
        UI.btn(370.0, 478.0, 220.0, 52.0, "CODE BOOK", { App.go("book") }, "#a86af0", obj("size" to 21.0, "icon" to "star", "alert" to Secrets.news()))
        UI.btn(140.0, 478.0, 220.0, 52.0, "BACK", { App.go("settings") }, "#ffffff", obj("size" to 23.0, "icon" to "back"))
        UI.btn(600.0, 478.0, 220.0, 52.0, "USE CODE", { Secrets.key("Enter") }, "#39ff88", obj("size" to 23.0, "icon" to "check", "disabled" to !truthy(Secrets.text)))
    }

    fun draw(ctx: Ctx, t: Double, TX: String) {
        GUI.box(ctx, 150.0, 40.0, 660.0, 428.0, "SECRET CODE", "#a050e8")
        Art.rr(ctx, 250.0, 84.0, 460.0, 54.0, 16.0)
        ctx.fillStyle = "#fffaf0"
        ctx.fill()
        ctx.lineWidth = 3.5
        ctx.strokeStyle = "#c98a4a"
        ctx.stroke()
        if (truthy(Secrets.text)) {
            val w: Double = minOf(420.0, GUI.width(ctx, Secrets.text, 32.0))
            GUI.fit(ctx, Secrets.text, 480.0, 112.0, 32.0, 420.0, "#d8560e", "center")
            if (((t % 1.0) < 0.55)) {
                ctx.fillStyle = "#d8560e"
                ctx.fillRect(((480.0 + (w / 2.0)) + 5.0), 96.0, 3.0, 30.0)
            }
        } else {
            Sprites.Art_text(ctx, "Type a code", 480.0, 112.0, 22.0, "#c0a880", "center", 0.0, 600.0)
        }
        if (truthy(Secrets.note)) {
            GUI.fit(ctx, Secrets.note, 480.0, 334.0, 21.0, 600.0, (if (Secrets.good) "#2a8a1a" else "#c0301c"), "center")
        }
        val n: Double = Secrets.LIST.len
        val left: Arr = Secrets.LIST.filter { _s, _ ->
            val s = (_s as Obj)
            !(Secrets.has(s.s("id")))
        }
        GUI.card(ctx, 180.0, 354.0, 600.0, 96.0, false)
        Sprites.Art_text(ctx, "SECRETS FOUND  ${str(Secrets.found())} / ${str(n)}", 200.0, 379.0, 19.0, "#d8560e", "left", 0.0, 900.0)
        Secrets.LIST.forEach { _s, _i ->
            val s = (_s as Obj)
            val i = num(_i)
            GUI.icon(ctx, "star", (482.0 + (i * 20.0)), 378.0, 9.0, !(Secrets.has(s.s("id"))))
        }
        val hint: String = (if (truthy(left.len)) ((left[(floor((t / 5.0)) % left.len)] as Obj?))!!.s("hint") else "You found every secret. Amazing!")
        GUI.fit(ctx, hint, 480.0, 422.0, 17.0, 570.0, TX, "center", 0.0, 600.0)
    }

    fun drawParty(ctx: Ctx) {
        val p: Obj? = Secrets.party
        if (!(p != null)) {
            return
        }
        val age: Double = ((now() - p!!.d("t")) / 1000.0)
        if ((((age > 3.6) || (age < 0.0)) || (p!!.s("on") != App.screen))) {
            Secrets.party = (null as Obj?)
            return
        }
        val k: Double = minOf(1.0, (age / 0.25))
        val s: Double = ((0.6 + (0.4 * k)) * (1.0 + (0.1 * sin((k * PI)))))
        ctx.save()
        ctx.globalAlpha = maxOf(0.0, minOf(1.0, (age / 0.1), ((3.6 - age) / 0.4)))
        ctx.translate(480.0, 230.0)
        ctx.scale(s, s)
        ctx.translate(-480.0, -230.0)
        for (_i in 0 until 16) {
            val i = _i.toDouble()
            val a: Double = ((i * 0.3927) + (age * 0.5))
            val r: Double = ((150.0 + (70.0 * minOf(1.0, (age * 2.0)))) + ((i % 2.0) * 34.0))
            GUI.icon(ctx, (if (truthy((i % 2.0))) "star" else "coin"), (480.0 + ((cos(a) * r) * 1.6)), (230.0 + ((sin(a) * r) * 0.72)), 15.0, null)
        }
        GUI.shade(ctx, 14.0, 6.0, { 
            Art.rr(ctx, 250.0, 156.0, 460.0, 148.0, 26.0)
            ctx.fillStyle = "#7a2ac0"
            ctx.fill()
        })
        Art.rr(ctx, 250.0, 156.0, 460.0, 148.0, 26.0)
        ctx.fillStyle = SkinArt.lin(ctx, 0.0, 156.0, 0.0, 304.0, arr(arr(0.0, "#c07aff"), arr(1.0, "#7a2ac0")))
        ctx.fill()
        ctx.lineWidth = 5.0
        ctx.strokeStyle = GUI.INK
        ctx.stroke()
        Sprites.Art_text(ctx, "SECRET FOUND!", 480.0, 186.0, 24.0, "#ffe14d", "center", 6.0, 900.0)
        GUI.fit(ctx, p!!.s("name"), 480.0, 226.0, 38.0, 420.0, "#ffffff", "center", 8.0)
        GUI.fit(ctx, p!!.s("say"), 480.0, 272.0, 24.0, 420.0, "#ffffff", "center", 5.0)
        ctx.restore()
    }
}
