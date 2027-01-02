// Made by tools/convert.js from the game code. Change the game there, not here.
@file:Suppress("ALL", "UNCHECKED_CAST")

package com.neonbites.game

import com.neonbites.engine.*
import kotlin.math.*

object Eggs {
    lateinit var LIST: Arr
    var note: Obj? = null
    lateinit var spot: String
    var taps: Double = 0.0
    var tapT: Double = 0.0
    var guest: Obj? = null
    var next: String? = null
    var nextT: Double = 0.0
    var ufoT: Double = 0.0
    lateinit var BALL: Arr
    var hopT: Double = 0.0
    lateinit var X: Arr

    fun setup() {
        LIST = arr(obj("id" to "crab", "name" to "CRAB DANCE", "fun" to "DISCO LIGHTS", "shells" to 200.0, "hint" to "Did you know? Crabs dance! Tap one on the sand."), obj("id" to "ufo", "name" to "WE COME IN PEACE", "fun" to "MOON GRAVITY", "shells" to 500.0, "hint" to "Who flies over the beach at night? Tap it three times."), obj("id" to "cold", "name" to "BRRR!", "fun" to "SNOW DAY", "shells" to 200.0, "hint" to "Ice cream shop: knock on the sign of the FREEZER."), obj("id" to "year", "name" to "HAPPY NEW YEAR!", "fun" to "FIREWORKS", "shells" to 500.0, "hint" to "Cook during Neon Rush on the last or first day of a year."), obj("id" to "duck", "name" to "QUACK!", "fun" to "", "shells" to 250.0, "hint" to "Somebody lost a bath toy. It floats on the sea."), obj("id" to "dolphin", "name" to "HIGH FIVE!", "fun" to "", "shells" to 300.0, "hint" to "Something jumps out of the water. Be quick!"), obj("id" to "chest", "name" to "BURIED TREASURE", "fun" to "", "shells" to 750.0, "hint" to "X marks the spot, on an empty beach of the map. Dig!"), obj("id" to "ball", "name" to "KEEP IT UP!", "fun" to "", "shells" to 150.0, "hint" to "There is a beach ball on the start screen. Bounce it!"))
        note = (null as Obj?)
        spot = ""
        taps = 0.0
        tapT = 0.0
        guest = (null as Obj?)
        next = ""
        nextT = 0.0
        ufoT = 0.0
        BALL = arr(525.0, 325.0)
        hopT = -9.0
        X = arr(140.0, 1072.0)
    }

    fun has(id: String): Boolean {
        return !(!(truthy((((Save.data["eggs"] as Obj?) ?: obj())[id] as Double?))))
    }

    fun found(): Double {
        return Eggs.LIST.filter { _e, _ ->
            val e = (_e as Obj)
            Eggs.has(e.s("id"))
        }.len
    }

    fun on(id: String): Boolean {
        return !(!(((((Save.data["fun"] as Obj?) ?: obj())[id] as Boolean?) == true)))
    }

    fun flip(id: String) {
        val f: Obj? = run { Save.data["fun"] = ((Save.data["fun"] as Obj?) ?: obj()); (Save.data["fun"] as Obj?) }
        f!![id] = !((f!![id] as Boolean?) == true)
        Save.write()
        UI.build(null)
    }

    fun win(id: String): Boolean {
        if ((Save.locked || Eggs.has(id))) {
            return false
        }
        val e: Obj? = (Eggs.LIST.find { _q, _ ->
            val q = (_q as Obj)
            (q.s("id") == id)
        } as Obj?)
        val all: Obj? = run { Save.data["eggs"] = ((Save.data["eggs"] as Obj?) ?: obj()); (Save.data["eggs"] as Obj?) }
        all!![id] = 1.0
        Save.data["coins"] = plus(Save.data["coins"], e!!.d("shells"))
        Save.write()
        Sfx.play("award", null)
        if ((App.screen == "playing")) {
            Eggs.note = obj("id" to id, "t" to now())
        } else {
            Secrets.party = obj("name" to e!!.s("name"), "say" to Eggs.prize(e), "t" to now(), "on" to App.screen)
            UI.build(null)
        }
        return true
    }

    fun prize(e: Obj?): String {
        return "${GUI.num2(e!!.d("shells"))} shells${(if (truthy(e!!.s("fun"))) " and ${e!!.s("fun")}" else "")}!"
    }

    fun knock(id: String, need: Double): Boolean {
        val now: Double = now()
        Eggs.taps = (if (((Eggs.spot == id) && ((now - Eggs.tapT) < 1200.0))) (Eggs.taps + 1.0) else 1.0)
        Eggs.spot = id
        Eggs.tapT = now
        if ((Eggs.taps >= need)) {
            Eggs.taps = 0.0
            return true
        }
        Sfx.play("ding", (0.8 + (0.1 * Eggs.taps)))
        return false
    }

    fun begin(game: Game?) {
        Eggs.guest = (null as Obj?)
        Eggs.note = (null as Obj?)
        val all: Arr = arr("crab", "duck", "dolphin")
        val fresh: Arr = all.filter { _k, _ ->
            val k = (_k as String)
            !Eggs.has(k)
        }
        val l: Arr = (if (truthy(fresh.len)) fresh else all)
        Eggs.next = (l[floor((random() * l.len))] as String?)
        Eggs.nextT = (if ((random() < (if (truthy(fresh.len)) 0.75 else 0.4))) (game!!.time * (0.45 + (random() * 0.35))) else 0.0)
        Eggs.ufoT = (if ((random() < (if (Eggs.has("ufo")) 0.15 else 0.45))) 25.0 else 0.0)
    }

    fun newYear(day: Double): Boolean {
        val z: Double = (day + 719468.0)
        val e: Double = (z - (floor((z / 146097.0)) * 146097.0))
        val y: Double = floor(((((e - floor((e / 1460.0))) + floor((e / 36524.0))) - floor((e / 146096.0))) / 365.0))
        val d: Double = (e - (((365.0 * y) + floor((y / 4.0))) - floor((y / 100.0))))
        return ((d == 305.0) || (d == 306.0))
    }

    fun party(game: Game): Boolean {
        return (Eggs.on("year") || (game.rush && Eggs.newYear(Daily.day())))
    }

    fun send(kind: String?) {
        val ex: Any? = CONFIG.VIEW["x"]
        val at: Arr? = (obj("crab" to arr((-40.0 - num(ex)), 229.0), "duck" to arr(((CONFIG.W + 50.0) + num(ex)), 180.0), "dolphin" to arr((150.0 + (random() * 300.0)), 186.0), "ufo" to arr((-80.0 - num(ex)), 104.0))[str(kind)] as Arr?)
        Eggs.guest = obj("kind" to kind, "x" to at!!.d(0), "y" to at!!.d(1), "t" to 0.0, "hit" to 0.0, "dance" to 0.0)
        if ((kind == "ufo")) {
            Sfx.play("whoosh", 0.6)
        }
    }

    fun update(dt: Double, game: Game) {
        if (Save.locked) {
            return
        }
        if ((((game.rush && (game.night >= 1.0)) && !Eggs.has("year")) && Eggs.newYear(Daily.day()))) {
            Eggs.win("year")
        }
        val q: Obj? = Eggs.guest
        if ((q != null)) {
            q!!["t"] = q!!.d("t") + dt
            q!!["dance"] = maxOf(0.0, (q!!.d("dance") - dt))
            val ex: Any? = CONFIG.VIEW["x"]
            if (((q!!["kind"] as String?) == "crab")) {
                if ((q!!.d("dance") <= 0.0)) {
                    q!!["x"] = num(q!!["x"]) + (62.0 * dt)
                }
            }
            if (((q!!["kind"] as String?) == "duck")) {
                q!!["x"] = num(q!!["x"]) - (48.0 * dt)
            }
            if (((q!!["kind"] as String?) == "dolphin")) {
                q!!["x"] = num(q!!["x"]) + (105.0 * dt)
            }
            if (((q!!["kind"] as String?) == "ufo")) {
                if ((q!!.d("hit") >= 3.0)) {
                    if ((q!!.d("dance") <= 0.0)) {
                        q!!["y"] = num((q!!["y"] as Double?)) - (260.0 * dt)
                    }
                } else {
                    q!!["x"] = num(q!!["x"]) + ((if ((q!!.d("dance") > 0.0)) 25.0 else 80.0) * dt)
                }
            }
            if (((((num(q!!["x"]) > ((CONFIG.W + 100.0) + num(ex))) || (num(q!!["x"]) < (-100.0 - num(ex)))) || (num((q!!["y"] as Double?)) < (-90.0 - num((CONFIG.VIEW["y"] as Double?))))) || (((q!!["kind"] as String?) == "dolphin") && (q!!.d("t") > 9.0)))) {
                Eggs.guest = (null as Obj?)
            }
            return
        }
        if (((Eggs.nextT > 0.0) && (game.time <= Eggs.nextT))) {
            Eggs.nextT = 0.0
            Eggs.send(Eggs.next)
        } else if ((((Eggs.ufoT > 0.0) && game.rush) && (game.time <= Eggs.ufoT))) {
            Eggs.ufoT = 0.0
            Eggs.send("ufo")
        }
    }

    fun leap(q: Obj): Double {
        val k: Double = ((q.d("t") % 1.8) / 1.1)
        return (if ((k < 1.0)) (sin((k * PI)) * 78.0) else -40.0)
    }

    fun tap(game: Game, x: Any?, y: Double?): Boolean {
        if (Save.locked) {
            return false
        }
        val q: Obj? = Eggs.guest
        if ((q != null)) {
            val up: Double = (if (((q!!["kind"] as String?) == "dolphin")) Eggs.leap(q!!) else 0.0)
            if (((up >= 0.0) && (hypot((num(x) - num(q!!["x"])), (num(y) - (num((q!!["y"] as Double?)) - up))) < 46.0))) {
                Eggs.greet(game, q!!, up)
                return true
            }
        }
        val W: Warmer = game.warmer
        if (((((CONFIG.coldBox() == "FREEZER") && !Eggs.has("cold")) && (abs(((num(x) - num(W.x)) - (num(W.w) / 2.0))) < 60.0)) && (abs((((num(y) - num(W.y)) - num(W.h)) + 11.0)) < 15.0))) {
            FX.puff(x, y, "#ffffff", 3.0, 5.0, 30.0)
            if (Eggs.knock("cold", 5.0)) {
                FX.puff(x, (num(y) - 20.0), "#d8f4ff", 14.0, 12.0, 60.0)
                Eggs.win("cold")
            }
            return true
        }
        return false
    }

    fun greet(game: Game, q: Obj, up: Double) {
        if (((q["kind"] as String?) == "crab")) {
            if ((q.d("dance") <= 0.0)) {
                q["dance"] = 3.0
                Sfx.play("fever", 1.3)
                Eggs.win("crab")
            }
        } else if (((q["kind"] as String?) == "duck")) {
            q["dance"] = 0.7
            Sfx.play("squish", 1.7)
            FX.float("QUACK!", q["x"], (num((q["y"] as Double?)) - 34.0), "#ffe14d", 26.0, 1.0)
            Eggs.win("duck")
        } else if (((q["kind"] as String?) == "dolphin")) {
            Sfx.play("pour", 1.4)
            FX.puff(q["x"], (num((q["y"] as Double?)) - up), "#bff0ff", 9.0, 7.0, 50.0)
            FX.float("HIGH FIVE!", q["x"], ((num((q["y"] as Double?)) - up) - 20.0), "#ffffff", 26.0, 1.0)
            Eggs.win("dolphin")
        } else if ((((q["kind"] as String?) == "ufo") && (q.d("hit") < 3.0))) {
            q["hit"] = q.d("hit") + 1.0
            q["dance"] = 0.5
            Sfx.play("whoosh", (1.0 + (0.25 * q.d("hit"))))
            if ((q.d("hit") == 3.0)) {
                q["dance"] = 1.6
                FX.coins(q["x"], (num((q["y"] as Double?)) + 50.0), 80.0, 27.0, 10.0)
                Eggs.win("ufo")
            }
        }
    }

    fun title(x: Double, y: Double): Boolean {
        if ((hypot((x - Eggs.BALL.d(0)), (y - Eggs.BALL.d(1))) > 34.0)) {
            return false
        }
        Eggs.hopT = now()
        if (Eggs.has("ball")) {
            Sfx.play("tap", 1.4)
        } else if (Eggs.knock("ball", 8.0)) {
            Eggs.win("ball")
        }
        return true
    }

    fun map(x: Any?, y: Double?): Boolean {
        if ((Eggs.has("chest") || (hypot(((UI.mapX + (num(x) / num(UI.mapZ))) - Eggs.X.d(0)), ((UI.mapY + (num(y) / num(UI.mapZ))) - Eggs.X.d(1))) > 40.0))) {
            return false
        }
        if (Eggs.knock("chest", 5.0)) {
            Eggs.win("chest")
        }
        return true
    }

    fun drawX(ctx: Ctx, x: Double, y: Double, z: Double?) {
        ctx.save()
        ctx.translate(x, y)
        ctx.scale(num(z), num(z))
        ctx.lineCap = "round"
        ctx.lineJoin = "round"
        if (!Eggs.has("chest")) {
            val n: Double = (if (((Eggs.spot == "chest") && ((now() - Eggs.tapT) < 1200.0))) Eggs.taps else 0.0)
            if (truthy(n)) {
                ctx.beginPath()
                ctx.ellipse(0.0, 2.0, (13.0 + (n * 3.0)), (7.0 + (n * 1.6)), 0.0, 0.0, 7.0)
                ctx.fillStyle = "#b98a4e"
                ctx.fill()
            }
            for (_t263 in arr(arr(8.0, "#fff3d0"), arr(4.5, "#d8281e"))) {
                val _t264 = (_t263 as Arr)
                val w: Double = _t264.d(0)
                val c: String = _t264.s(1)
                ctx.beginPath()
                ctx.moveTo(-10.0, -7.0)
                ctx.lineTo(10.0, 7.0)
                ctx.moveTo(10.0, -7.0)
                ctx.lineTo(-10.0, 7.0)
                ctx.lineWidth = w
                ctx.strokeStyle = c
                ctx.stroke()
            }
        } else {
            ctx.lineWidth = 2.5
            ctx.strokeStyle = GUI.INK
            Art.rr(ctx, -17.0, -20.0, 34.0, 18.0, 7.0)
            ctx.fillStyle = "#a8602a"
            ctx.fill()
            ctx.stroke()
            ctx.beginPath()
            ctx.ellipse(0.0, -3.0, 14.0, 6.0, 0.0, 0.0, 7.0)
            ctx.fillStyle = "#ffd23f"
            ctx.fill()
            ctx.stroke()
            Art.rr(ctx, -17.0, -2.0, 34.0, 17.0, 3.0)
            ctx.fillStyle = "#c87a38"
            ctx.fill()
            ctx.stroke()
            Art.rr(ctx, -4.0, -4.0, 8.0, 9.0, 2.0)
            ctx.fillStyle = "#ffd23f"
            ctx.fill()
            ctx.stroke()
        }
        ctx.restore()
    }

    fun ink(ctx: Ctx, fill: String, w: Double = 3.0) {
        ctx.lineWidth = w
        ctx.strokeStyle = GUI.INK
        ctx.stroke()
        ctx.fillStyle = fill
        ctx.fill()
    }

    fun dot(ctx: Ctx, x: Double, y: Double, r: Double, color: String?) {
        ctx.beginPath()
        ctx.arc(x, y, r, 0.0, 7.0)
        ctx.fillStyle = color
        ctx.fill()
    }

    fun drawBall(ctx: Ctx) {
        val age: Double = ((now() - Eggs.hopT) / 1000.0)
        if (((age < 0.0) || (age > 0.75))) {
            return
        }
        val _t265 = Eggs.BALL
        val x: Double = _t265.d(0)
        val y: Double = _t265.d(1)
        val h: Double = (sin(((age / 0.75) * PI)) * 95.0)
        ctx.save()
        ctx.beginPath()
        ctx.ellipse(x, y, 17.0, 16.0, 0.0, 0.0, 7.0)
        ctx.fillStyle = "#dcd5c6"
        ctx.fill()
        ctx.beginPath()
        ctx.ellipse(x, (y + 11.0), (13.0 - (h * 0.05)), 4.0, 0.0, 0.0, 7.0)
        ctx.fillStyle = "rgba(90,60,20,.25)"
        ctx.fill()
        ctx.translate(x, (y - h))
        ctx.rotate((age * 9.0))
        ctx.lineJoin = "round"
        for (_i in 0 until 6) {
            val i = _i.toDouble()
            ctx.beginPath()
            ctx.moveTo(0.0, 0.0)
            ctx.arc(0.0, 0.0, 14.0, ((i * PI) / 3.0), (((i + 1.0) * PI) / 3.0))
            ctx.closePath()
            ctx.fillStyle = (arr("#ff4a4a", "#ffffff", "#2aa8f0", "#ffffff", "#ffc82a", "#ffffff")[i] as String?)
            ctx.fill()
        }
        ctx.beginPath()
        ctx.arc(0.0, 0.0, 14.0, 0.0, 7.0)
        ctx.lineWidth = 2.0
        ctx.strokeStyle = GUI.INK
        ctx.stroke()
        Eggs.dot(ctx, 0.0, 0.0, 3.0, "#ffffff")
        ctx.restore()
    }

    fun drawBack(ctx: Ctx, t: Double, game: Game) {
        if (Eggs.party(game)) {
            Eggs.fireworks(ctx, t)
        }
        if (Eggs.on("crab")) {
            Eggs.disco(ctx, t)
        }
        val q: Obj? = Eggs.guest
        if (((q != null) && ((q!!["kind"] as String?) != "ufo"))) {
            CONFIG.at2(ctx, q!!["x"], (q!!["y"] as Double?), { Eggs.drawGuest(ctx, q!!) })
        }
    }

    fun drawFront(ctx: Ctx, t: Double) {
        val q: Obj? = Eggs.guest
        if (((q != null) && ((q!!["kind"] as String?) == "ufo"))) {
            CONFIG.at2(ctx, q!!["x"], (q!!["y"] as Double?), { Eggs.drawGuest(ctx, q!!) })
        }
        if (Eggs.on("cold")) {
            Eggs.snow(ctx, t)
        }
    }

    fun drawGuest(ctx: Ctx, q: Obj) {
        ctx.save()
        ctx.lineJoin = "round"
        ctx.lineCap = "round"
        if (((q["kind"] as String?) == "crab")) {
            Eggs.crab(ctx, q)
        } else if (((q["kind"] as String?) == "duck")) {
            Eggs.duck(ctx, q)
        } else if (((q["kind"] as String?) == "dolphin")) {
            Eggs.dolphin(ctx, q)
        } else {
            Eggs.ufo(ctx, q)
        }
        ctx.restore()
    }

    fun crab(ctx: Ctx, q: Obj) {
        val d: Boolean = (q.d("dance") > 0.0)
        val w: Double = sin((q.d("t") * (if (d) 14.0 else 18.0)))
        val R: String = "#f0503a"
        if (d) {
            for (_i in 0 until 3) {
                val i = _i.toDouble()
                val k: Double = (((q.d("t") * 0.9) + (i / 3.0)) % 1.0)
                ctx.globalAlpha = (1.0 - k)
                GUI.icon(ctx, "music", ((num(q["x"]) + ((i - 1.0) * 34.0)) + (sin(((q.d("t") * 5.0) + i)) * 5.0)), ((num((q["y"] as Double?)) - 26.0) - (k * 46.0)), 11.0, null)
            }
        }
        ctx.globalAlpha = 1.0
        ctx.translate((num(q["x"]) + (if (d) (sin((q.d("t") * 7.0)) * 12.0) else 0.0)), (num((q["y"] as Double?)) - (if (d) (abs(w) * 7.0) else 0.0)))
        if (d) {
            ctx.rotate((sin((q.d("t") * 7.0)) * 0.18))
        }
        for (_s in arr(-1.0, 1.0)) {
            val s = num(_s)
            for (_i in 0 until 3) {
                val i = _i.toDouble()
                ctx.beginPath()
                ctx.moveTo((s * 13.0), 3.0)
                ctx.lineTo((s * (22.0 + (i * 2.0))), (3.0 + (i * 3.0)))
                ctx.lineTo((s * (24.0 - (i * 3.0))), (12.0 + ((if (truthy((i % 2.0))) w else (-w)) * 2.0)))
                ctx.lineWidth = 3.5
                ctx.strokeStyle = "#8a2216"
                ctx.stroke()
            }
            val cy: Double = (if (d) (-20.0 - ((w * s) * 6.0)) else -9.0)
            ctx.beginPath()
            ctx.moveTo((s * 15.0), -2.0)
            ctx.lineTo((s * 25.0), (cy + 7.0))
            ctx.lineWidth = 5.0
            ctx.strokeStyle = "#8a2216"
            ctx.stroke()
            ctx.beginPath()
            ctx.arc((s * 26.0), cy, 7.5, 0.0, 7.0)
            Eggs.ink(ctx, R, 2.5)
            ctx.beginPath()
            ctx.moveTo((s * 26.0), cy)
            ctx.lineTo((s * 23.0), (cy - 10.0))
            ctx.lineTo((s * 30.0), (cy - 10.0))
            ctx.closePath()
            ctx.fillStyle = "#8a2216"
            ctx.fill()
            ctx.beginPath()
            ctx.moveTo((s * 6.0), -8.0)
            ctx.lineTo((s * 7.0), -16.0)
            ctx.lineWidth = 3.5
            ctx.strokeStyle = "#8a2216"
            ctx.stroke()
        }
        ctx.beginPath()
        ctx.ellipse(0.0, 0.0, 20.0, 12.0, 0.0, 0.0, 7.0)
        Eggs.ink(ctx, R)
        ctx.beginPath()
        ctx.ellipse(-5.0, -5.0, 9.0, 3.5, -0.2, 0.0, 7.0)
        ctx.fillStyle = "rgba(255,255,255,.4)"
        ctx.fill()
        for (_s in arr(-1.0, 1.0)) {
            val s = num(_s)
            ctx.beginPath()
            ctx.arc((s * 7.0), -18.0, 5.5, 0.0, 7.0)
            Eggs.ink(ctx, "#ffffff", 2.5)
            Eggs.dot(ctx, ((s * 7.0) + 1.0), -18.0, 2.5, "#1a0a04")
        }
        ctx.beginPath()
        ctx.arc(0.0, 1.0, 6.0, 0.3, (PI - 0.3))
        ctx.lineWidth = 2.5
        ctx.strokeStyle = "#5a140c"
        ctx.stroke()
    }

    fun rings(ctx: Ctx, x: Any?, y: Double, r: Double) {
        for (_t266 in arr(arr(1.0, 0.9), arr(1.5, 0.5))) {
            val _t267 = (_t266 as Arr)
            val k: Double = _t267.d(0)
            val a: Double = _t267.d(1)
            ctx.beginPath()
            ctx.ellipse(num(x), y, (r * k), 5.0, 0.0, 0.1, (PI - 0.1))
            ctx.lineWidth = 3.0
            ctx.strokeStyle = "rgba(255,255,255,${str(a)})"
            ctx.stroke()
        }
    }

    fun duck(ctx: Ctx, q: Obj) {
        val k: Double = (q.d("dance") / 0.7)
        val j: Double = (if ((q.d("dance") > 0.0)) (sin((k * PI)) * 24.0) else 0.0)
        val Y: String = "#ffd42a"
        Eggs.rings(ctx, q["x"], (num((q["y"] as Double?)) + 15.0), 25.0)
        ctx.translate(num(q["x"]), ((num((q["y"] as Double?)) + (sin((q.d("t") * 2.4)) * 3.0)) - j))
        ctx.rotate((sin((q.d("t") * 1.8)) * 0.1))
        ctx.beginPath()
        ctx.moveTo(-22.0, 0.0)
        ctx.quadraticCurveTo(-24.0, 17.0, 0.0, 17.0)
        ctx.quadraticCurveTo(26.0, 17.0, 29.0, -7.0)
        ctx.quadraticCurveTo(18.0, 1.0, 6.0, -4.0)
        ctx.quadraticCurveTo(-10.0, -9.0, -22.0, 0.0)
        ctx.closePath()
        Eggs.ink(ctx, Y)
        ctx.beginPath()
        ctx.arc(-11.0, -13.0, 12.5, 0.0, 7.0)
        Eggs.ink(ctx, Y)
        ctx.beginPath()
        ctx.ellipse(-8.0, -2.0, 9.0, 5.0, 0.0, 0.0, 7.0)
        ctx.fillStyle = Y
        ctx.fill()
        ctx.beginPath()
        ctx.ellipse(-25.0, -10.0, 7.5, (if ((j > 2.0)) 6.0 else 4.0), 0.0, 0.0, 7.0)
        Eggs.ink(ctx, "#ff8a1e", 2.5)
        Eggs.dot(ctx, -14.0, -17.0, 3.0, "#1a0a04")
        Eggs.dot(ctx, -13.0, -18.0, 1.0, "#ffffff")
        ctx.beginPath()
        ctx.ellipse(10.0, 6.0, 8.0, 4.5, -0.3, 0.0, 7.0)
        ctx.fillStyle = "#f0b010"
        ctx.fill()
        ctx.beginPath()
        ctx.ellipse(-7.0, -20.0, 4.0, 2.4, 0.5, 0.0, 7.0)
        ctx.fillStyle = "rgba(255,255,255,.7)"
        ctx.fill()
    }

    fun dolphin(ctx: Ctx, q: Obj) {
        val up: Double = Eggs.leap(q)
        val k: Double = ((q.d("t") % 1.8) / 1.1)
        if (((k < 0.25) || ((k > 0.8) && (k < 1.2)))) {
            Eggs.rings(ctx, q["x"], (num((q["y"] as Double?)) + 6.0), 24.0)
        }
        if ((up < 0.0)) {
            return
        }
        Art.rr(ctx, (num(q["x"]) - 90.0), (num((q["y"] as Double?)) - 170.0), 180.0, 178.0, 2.0)
        ctx.clip()
        ctx.translate(num(q["x"]), ((num((q["y"] as Double?)) - up) + 14.0))
        ctx.rotate((-1.0 + (k * 2.0)))
        val B: String = "#4a9ae0"
        ctx.beginPath()
        ctx.moveTo(-34.0, 2.0)
        ctx.lineTo(-50.0, -9.0)
        ctx.lineTo(-46.0, 3.0)
        ctx.lineTo(-52.0, 13.0)
        ctx.closePath()
        Eggs.ink(ctx, B)
        ctx.beginPath()
        ctx.moveTo(-4.0, -14.0)
        ctx.quadraticCurveTo(-10.0, -28.0, -18.0, -28.0)
        ctx.quadraticCurveTo(-14.0, -20.0, -16.0, -10.0)
        ctx.closePath()
        Eggs.ink(ctx, B)
        ctx.beginPath()
        ctx.moveTo(-38.0, 2.0)
        ctx.quadraticCurveTo(-14.0, -22.0, 16.0, -14.0)
        ctx.quadraticCurveTo(28.0, -10.0, 32.0, -2.0)
        ctx.lineTo(45.0, 1.0)
        ctx.quadraticCurveTo(45.0, 6.0, 31.0, 7.0)
        ctx.quadraticCurveTo(2.0, 20.0, -38.0, 2.0)
        ctx.closePath()
        Eggs.ink(ctx, B)
        ctx.beginPath()
        ctx.moveTo(30.0, 6.0)
        ctx.quadraticCurveTo(2.0, 18.0, -26.0, 5.0)
        ctx.quadraticCurveTo(4.0, 8.0, 30.0, 6.0)
        ctx.closePath()
        ctx.fillStyle = "#e4f4ff"
        ctx.fill()
        ctx.beginPath()
        ctx.moveTo(4.0, 9.0)
        ctx.quadraticCurveTo(0.0, 24.0, -10.0, 24.0)
        ctx.quadraticCurveTo(-8.0, 14.0, -6.0, 9.0)
        ctx.closePath()
        Eggs.ink(ctx, "#3a86cc", 2.5)
        Eggs.dot(ctx, 21.0, -4.0, 3.0, "#1a0a04")
        Eggs.dot(ctx, 22.0, -5.0, 1.0, "#ffffff")
    }

    fun ufo(ctx: Ctx, q: Obj) {
        val gone: Boolean = (q.d("hit") >= 3.0)
        val x: Any? = q["x"]
        val y: Double = (num((q["y"] as Double?)) + (sin((q.d("t") * 3.0)) * 6.0))
        if ((gone && (q.d("dance") > 0.0))) {
            ctx.beginPath()
            ctx.moveTo((num(x) - 16.0), (y + 10.0))
            ctx.lineTo((num(x) - 48.0), (y + 120.0))
            ctx.lineTo((num(x) + 48.0), (y + 120.0))
            ctx.lineTo((num(x) + 16.0), (y + 10.0))
            ctx.closePath()
            ctx.fillStyle = SkinArt.lin(ctx, 0.0, y, 0.0, (y + 120.0), arr(arr(0.0, "rgba(160,255,140,.75)"), arr(1.0, "rgba(160,255,140,0)")))
            ctx.fill()
        }
        ctx.translate(num(x), y)
        ctx.rotate(((sin((q.d("t") * 2.0)) * 0.08) + (if (((q.d("dance") > 0.0) && !gone)) (sin((q.d("t") * 40.0)) * 0.12) else 0.0)))
        ctx.beginPath()
        ctx.arc(0.0, -6.0, 19.0, PI, 0.0)
        ctx.closePath()
        Eggs.ink(ctx, "#bff4ff")
        ctx.beginPath()
        ctx.ellipse(0.0, -11.0, 9.0, 10.0, 0.0, 0.0, 7.0)
        ctx.fillStyle = "#6ee04a"
        ctx.fill()
        for (_s in arr(-1.0, 1.0)) {
            val s = num(_s)
            ctx.beginPath()
            ctx.ellipse((s * 4.0), -12.0, 2.6, 4.0, (s * 0.3), 0.0, 7.0)
            ctx.fillStyle = "#1a0a04"
            ctx.fill()
        }
        ctx.beginPath()
        ctx.ellipse(0.0, 0.0, 42.0, 12.0, 0.0, 0.0, 7.0)
        Eggs.ink(ctx, "#a86af0")
        ctx.beginPath()
        ctx.ellipse(0.0, -4.0, 34.0, 5.0, 0.0, 0.0, 7.0)
        ctx.fillStyle = "rgba(255,255,255,.35)"
        ctx.fill()
        run {
            var i: Double = -2.0
            while ((i < 3.0)) {
                Eggs.dot(ctx, (i * 15.0), (3.0 - abs(i)), 3.6, (arr("#ffe14d", "#5dff8a", "#ff7ac0")[(((i + 2.0) + floor((q.d("t") * 6.0))) % 3.0)] as String?))
                i += 1.0
            }
        }
    }

    fun rnd(n: Double): Double {
        val v: Double = (sin(((n * 127.1) + 3.7)) * 43758.5)
        return (v - floor(v))
    }

    fun fireworks(ctx: Ctx, t: Double) {
        ctx.save()
        for (_r in 0 until 3) {
            val r = _r.toDouble()
            val p: Double = ((t / 1.7) + (r / 3.0))
            val n: Double = ((floor(p) * 3.0) + r)
            val k: Double = (p - floor(p))
            val x: Double = (110.0 + (Eggs.rnd(n) * 740.0))
            val y: Double = (78.0 + (Eggs.rnd((n + 0.5)) * 50.0))
            val col: String? = (arr("#ff4f9a", "#ffe14d", "#5dff8a", "#35e6ff", "#ff9a3a")[floor((Eggs.rnd((n + 0.2)) * 5.0))] as String?)
            if ((k < 0.3)) {
                ctx.globalAlpha = 0.9
                Eggs.dot(ctx, x, (200.0 - (((200.0 - y) * k) / 0.3)), 2.5, "#fff2b0")
                continue
            }
            val e: Double = ((k - 0.3) / 0.7)
            val R: Double = (58.0 * (1.0 - ((1.0 - e) * (1.0 - e))))
            for (_i in 0 until 18) {
                val i = _i.toDouble()
                val a: Double = (i * 0.349)
                val m: Double = (if (truthy((i % 2.0))) 1.0 else 0.6)
                ctx.globalAlpha = (1.0 - e)
                Eggs.dot(ctx, (x + ((cos(a) * R) * m)), ((y + ((sin(a) * R) * m)) + ((e * e) * 16.0)), (3.2 - (e * 1.4)), (if (truthy((i % 2.0))) col else "#ffffff"))
            }
        }
        ctx.restore()
    }

    fun disco(ctx: Ctx, t: Double) {
        val x: Double = 480.0
        val y: Double = 84.0
        ctx.save()
        arr("#ff4f9a", "#ffe14d", "#5dff8a", "#35e6ff", "#a86af0", "#ff9a3a").forEach { _c, _i ->
            val c = (_c as String)
            val i = num(_i)
            val a: Double = ((PI / 2.0) + (sin(((t * 0.9) + (i * 1.05))) * 1.35))
            ctx.globalAlpha = 0.24
            ctx.beginPath()
            ctx.moveTo(x, y)
            ctx.lineTo((x + (cos((a - 0.09)) * 620.0)), (y + (sin((a - 0.09)) * 620.0)))
            ctx.lineTo((x + (cos((a + 0.09)) * 620.0)), (y + (sin((a + 0.09)) * 620.0)))
            ctx.closePath()
            ctx.fillStyle = c
            ctx.fill()
        }
        ctx.globalAlpha = 1.0
        ctx.beginPath()
        ctx.moveTo(x, 40.0)
        ctx.lineTo(x, (y - 18.0))
        ctx.lineWidth = 3.0
        ctx.strokeStyle = GUI.INK
        ctx.stroke()
        ctx.beginPath()
        ctx.arc(x, y, 19.0, 0.0, 7.0)
        Eggs.ink(ctx, "#c4cede")
        run {
            var r: Double = -2.0
            while ((r < 3.0)) {
                run {
                    var c: Double = -2.0
                    while ((c < 3.0)) {
                        if ((((r * r) + (c * c)) < 7.0)) {
                            ctx.fillStyle = (arr("#ffffff", "#ff9ac8", "#9ae8ff", "#ffe98a")[(((((r * 3.0) + c) + 12.0) + floor((t * 5.0))) % 4.0)] as String?)
                            ctx.fillRect(((x + (c * 6.6)) - 2.6), ((y + (r * 6.6)) - 2.6), 5.2, 5.2)
                        }
                        c += 1.0
                    }
                }
                r += 1.0
            }
        }
        ctx.restore()
    }

    fun snow(ctx: Ctx, t: Double) {
        val W: Double = (CONFIG.W + (2.0 * num(CONFIG.VIEW["x"])))
        ctx.save()
        ctx.fillStyle = "#ffffff"
        for (_i in 0 until 70) {
            val i = _i.toDouble()
            val y: Double = (50.0 + (((Eggs.rnd(i) * 206.0) + (t * (22.0 + (20.0 * Eggs.rnd((i + 0.3)))))) % 206.0))
            val x: Double = (((((Eggs.rnd((i + 0.6)) * W) + (sin(((t * 0.8) + i)) * 20.0)) + (t * 9.0)) % W) - num(CONFIG.VIEW["x"]))
            ctx.globalAlpha = minOf(0.95, ((256.0 - y) / 30.0))
            ctx.beginPath()
            ctx.arc(x, CONFIG.lift(y), (1.6 + (2.0 * Eggs.rnd((i + 0.9)))), 0.0, 7.0)
            ctx.fill()
        }
        ctx.restore()
    }

    fun drawNote(ctx: Ctx) {
        val p: Obj? = Eggs.note
        if (!(p != null)) {
            return
        }
        val age: Double = ((now() - p!!.d("t")) / 1000.0)
        if ((((age > 4.5) || (age < 0.0)) || (App.screen != "playing"))) {
            Eggs.note = (null as Obj?)
            return
        }
        val e: Obj? = (Eggs.LIST.find { _q, _ ->
            val q = (_q as Obj)
            (q.s("id") == p!!.s("id"))
        } as Obj?)
        val k: Double = minOf(1.0, (age / 0.25))
        val s: Double = ((0.92 * (0.6 + (0.4 * k))) * (1.0 + (0.12 * sin((k * PI)))))
        ctx.save()
        ctx.globalAlpha = maxOf(0.0, minOf(1.0, (age / 0.1), ((4.5 - age) / 0.4)))
        ctx.translate(672.0, CONFIG.lift(31.0))
        ctx.scale(s, s)
        Art.rr(ctx, -222.0, -29.0, 444.0, 58.0, 18.0)
        ctx.fillStyle = GUI.gloss(ctx, "#a050e8", -29.0, 58.0)
        ctx.fill()
        ctx.lineWidth = 3.5
        ctx.strokeStyle = GUI.INK
        ctx.stroke()
        GUI.icon(ctx, "star", -192.0, 0.0, 19.0, null)
        GUI.fit(ctx, "SURPRISE! ${e!!.s("name")}", -162.0, -11.0, 21.0, 365.0, "#ffe14d", "left", 5.0)
        GUI.fit(ctx, Eggs.prize(e), -162.0, 13.0, 16.5, 365.0, "#ffffff", "left", 4.0)
        ctx.restore()
    }

    fun build(ui: Any?, app: Any? = null) {
        Eggs.LIST.forEach { _e, _i ->
            val e = (_e as Obj)
            val i = num(_i)
            val _t268 = Secrets.bookSpot(i)
            val x: Double = _t268.d(0)
            val y: Double = _t268.d(1)
            if ((truthy(e.s("fun")) && Eggs.has(e.s("id")))) {
                UI.btn((x + 344.0), (y + 15.0), 80.0, 38.0, (if (Eggs.on(e.s("id"))) "ON" else "OFF"), { Eggs.flip(e.s("id")) }, (if (Eggs.on(e.s("id"))) "#39ff88" else "#ffffff"), obj("size" to 20.0))
            }
        }
    }

    fun draw(ctx: Ctx, TX: String) {
        GUI.box(ctx, 24.0, 40.0, 912.0, 428.0, "SURPRISES", "#ff8a1a")
        Eggs.LIST.forEach { _e, _i ->
            val e = (_e as Obj)
            val i = num(_i)
            val _t269 = Secrets.bookSpot(i)
            val x: Double = _t269.d(0)
            val y: Double = _t269.d(1)
            val got: Boolean = Eggs.has(e.s("id"))
            GUI.card(ctx, x, y, 433.0, 68.0, (got && Eggs.on(e.s("id"))))
            GUI.icon(ctx, (if (got) "star" else "help"), (x + 30.0), (y + 34.0), 15.0, null)
            GUI.fit(ctx, (if (got) e.s("name") else "? ? ? ? ?"), (x + 58.0), (y + 20.0), 20.0, 270.0, (if (got) "#d8560e" else "#a08a68"), "left")
            GUI.fit(ctx, (if (got) (if (truthy(e.s("fun"))) "Switch: ${e.s("fun")}" else Eggs.prize(e)) else e.s("hint")), (x + 58.0), (y + 47.0), 14.5, (if (got) 278.0 else 364.0), TX, "left", 0.0, 600.0)
            if ((got && !(truthy(e.s("fun"))))) {
                GUI.icon(ctx, "check", (x + 384.0), (y + 34.0), 13.0, null)
            }
        }
        val n: Double = Eggs.found()
        GUI.fit(ctx, (if ((n < 8.0)) "${str(n)} of 8 surprises found." else "You found all the surprises. Amazing!"), 480.0, 404.0, 22.0, 760.0, "#d8560e", "center")
        GUI.fit(ctx, "Some unlock a switch that you can use as often as you like, just for fun.", 480.0, 436.0, 17.0, 760.0, TX, "center", 0.0, 600.0)
    }
}
