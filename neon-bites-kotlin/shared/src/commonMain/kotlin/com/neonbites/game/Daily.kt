// Made by tools/convert.js from the game code. Change the game there, not here.
@file:Suppress("ALL", "UNCHECKED_CAST")

package com.neonbites.game

import com.neonbites.engine.*
import kotlin.math.*

object Daily {
    lateinit var GIFTS: Arr
    lateinit var TWISTS: Arr

    fun setup() {
        GIFTS = arr(obj("shells" to 100.0, "item" to ""), obj("shells" to 0.0, "item" to "time"), obj("shells" to 250.0, "item" to ""), obj("shells" to 0.0, "item" to "calm"), obj("shells" to 500.0, "item" to ""), obj("shells" to 0.0, "item" to "cash"), obj("shells" to 1000.0, "item" to "double"))
        TWISTS = arr(obj("key" to "gulls", "name" to "SEAGULL PARTY", "desc" to "Seagulls everywhere! Shoo them off for 15 shells each.", "icon" to "bolt"), obj("key" to "night", "name" to "NEON NIGHT", "desc" to "It is Neon Rush all shift long: everyone pays 50% more.", "icon" to "star"), obj("key" to "feast", "name" to "HUNGRY CROWD", "desc" to "Everyone orders three things, but they wait longer.", "icon" to "plate"), obj("key" to "turbo", "name" to "TURBO KITCHEN", "desc" to "", "icon" to "flame"), obj("key" to "dry", "name" to "NO DRINKS TODAY", "desc" to "The drinks truck broke down. They only want food!", "icon" to "happy"), obj("key" to "rich", "name" to "BIG SPENDERS", "desc" to "Tips are four times as big, but nobody likes to wait.", "icon" to "coin"))
    }

    fun day(): Double = floor((Host.unixSeconds() / 60.0 + Host.zoneMinutes()) / 1440.0)

    fun taken(): Double {
        return (Save.data["giftN"] as Double?).let { _t262 -> if (truthy(_t262)) num(_t262) else 0.0 }
    }

    fun ready(): Boolean {
        val last: Double = (Save.data["giftDay"] as Double?).let { _t264 -> if (truthy(_t264)) num(_t264) else 0.0 }
        val now: Double = Daily.day()
        return ((now > last) || (now < (last - 1.0)))
    }

    fun claim(): Boolean {
        if (!Daily.ready()) {
            return false
        }
        val g: Obj? = (Daily.GIFTS[(Daily.taken() % 7.0)] as Obj?)
        Save.data["coins"] = plus(Save.data["coins"], g!!.d("shells"))
        if (truthy(g!!.s("item"))) {
            Boosts.set(g!!.s("item"), (Boosts.have(g!!.s("item")) + 1.0))
        }
        if (((g!!.s("item") == "double") && !(truthy((Save.data["armed"] as String?))))) {
            Save.data["armed"] = "double"
        }
        Save.data["giftN"] = (Daily.taken() + 1.0)
        Save.data["giftDay"] = Daily.day()
        Save.write()
        return true
    }

    fun twist(): Obj? {
        return (Daily.TWISTS[(Daily.day() % Daily.TWISTS.len)] as Obj?)
    }

    fun done(): Boolean {
        return ((Save.data["specialDay"] as Double?) == Daily.day())
    }

    fun prize(): Double {
        val d: Obj = CONFIG.diff()
        return minOf(1500.0, (floor(((((CONFIG.targetFor(Save.data.d("unlocked")) * d.d("target")) * d.d("time")) / 60.0) / 10.0) + 0.5) * 10.0))
    }

    fun news(): Boolean {
        return (Daily.ready() || (!Daily.done() && (Save.data.d("unlocked") > 1.0)))
    }

    fun begin(game: Game?) {
        val T: Obj? = Daily.twist()
        game!!.twist = T!!.s("key")
        game!!.twistName = T!!.s("name")
        game!!.twistPrize = (if (Daily.done()) 0.0 else Daily.prize())
        if ((T!!.s("key") == "gulls")) {
            game!!.gullT = 6.0
        }
    }

    fun finish(game: Game?) {
        if (((!(truthy(game!!.twist)) || !(truthy(game!!.twistPrize))) || (game!!.earned < game!!.target))) {
            return
        }
        Save.data["specialDay"] = Daily.day()
        Save.data["coins"] = plus(Save.data["coins"], game!!.twistPrize)
        game!!.twistWon = true
        Awards.add("specials")
    }

    fun patience(game: Game): Double {
        return (if ((game.twist == "feast")) 1.5 else (if ((game.twist == "rich")) 0.75 else 1.0))
    }

    fun spot(i: Double): Double {
        return (45.0 + (i * 125.0))
    }

    fun build(ui: Any?, app: Any? = null) {
        val n: Double = (Daily.taken() % 7.0)
        if (Daily.ready()) {
            UI.btn((Daily.spot(n) + 8.0), 222.0, 104.0, 38.0, "OPEN", { 
                if (Daily.claim()) {
                    Sfx.play("award", null)
                    FX.flash = 0.3
                    FX.flashColor = "#ffe14d"
                    UI.build(null)
                }
            }, "#4cc832", obj("size" to 21.0, "pulse" to true))
        }
        UI.btn(652.0, 362.0, 248.0, 62.0, "PLAY", { App.loadLevel(Save.data.d("unlocked"), true) }, "#4cc832", obj("size" to 28.0, "icon" to "play", "sub" to (if (Daily.done()) "just for fun" else ""), "pulse" to (!Daily.done() && !Daily.ready())))
        UI.btn(370.0, 478.0, 220.0, 52.0, "BACK", { App.go("title") }, "#ffffff", obj("size" to 23.0, "icon" to "back"))
    }

    fun draw(ctx: Ctx, t: Double, TX: String) {
        GUI.box(ctx, 24.0, 40.0, 912.0, 428.0, "TODAY", "#a050e8")
        val ready: Boolean = Daily.ready()
        val n: Double = (Daily.taken() % 7.0)
        val all: Boolean = ((!ready && (n == 0.0)) && (Daily.taken() > 0.0))
        Daily.GIFTS.forEach { _g, _i ->
            val g = (_g as Obj)
            val i = num(_i)
            val x: Double = Daily.spot(i)
            val got: Boolean = ((i < n) || all)
            val now: Boolean = ((i == n) && ready)
            GUI.card(ctx, x, 92.0, 120.0, 176.0, now)
            Sprites.Art_text(ctx, "GIFT ${str((i + 1.0))}", (x + 60.0), 110.0, 16.0, "#d8560e", "center", 0.0, 900.0)
            ctx.save()
            if (got) {
                ctx.globalAlpha = 0.45
            }
            val b: Obj? = (if (truthy(g.s("item"))) Boosts.item(g.s("item")) else (null as Obj?))
            val wob: Double = (if (now) (sin((t * 5.0)) * 0.08) else 0.0)
            ctx.translate((x + 60.0), 154.0)
            ctx.rotate(wob)
            ctx.beginPath()
            ctx.arc(0.0, 0.0, 30.0, 0.0, 7.0)
            ctx.fillStyle = SkinArt.lin(ctx, 0.0, -30.0, 0.0, 30.0, arr(arr(0.0, "#ffe9b8"), arr(1.0, "#ffc870")))
            ctx.fill()
            ctx.lineWidth = 3.0
            ctx.strokeStyle = "#d98a3a"
            ctx.stroke()
            GUI.icon(ctx, (if ((i == 6.0)) "gift" else (if ((b != null)) b!!.s("icon") else "coin")), 0.0, 0.0, 21.0, null)
            ctx.restore()
            if (truthy(g.d("shells"))) {
                Sprites.Art_text(ctx, "${CONFIG.CURRENCY}${GUI.num2(g.d("shells"))}", (x + 60.0), (if ((b != null)) 194.0 else 202.0), 18.0, TX, "center", 0.0, 900.0)
            }
            if ((b != null)) {
                GUI.fit(ctx, b!!.s("name"), (x + 60.0), (if (truthy(g.d("shells"))) 212.0 else 202.0), 14.5, 108.0, "#8a3ac8")
            }
            if (got) {
                GUI.icon(ctx, "check", (x + 60.0), 241.0, 13.0, null)
            } else if (!now) {
                Sprites.Art_text(ctx, (if ((i == n)) "tomorrow" else "later"), (x + 60.0), 242.0, 14.5, "#a08a68", "center", 0.0, 600.0)
            }
        }
        Sprites.Art_text(ctx, "One gift every day. If you miss a day, you lose nothing.", 480.0, 286.0, 15.5, "#8a5a2a", "center", 0.0, 600.0)
        val T: Obj? = Daily.twist()
        val done: Boolean = Daily.done()
        GUI.card(ctx, 45.0, 306.0, 870.0, 140.0, !done)
        UI.badge(ctx, 100.0, 376.0, T!!.s("icon"))
        Sprites.Art_text(ctx, "TODAY'S SPECIAL SHIFT", 146.0, 330.0, 15.0, "#8a5a2a", "left", 0.0, 900.0)
        GUI.fit(ctx, T!!.s("name"), 146.0, 356.0, 27.0, 480.0, "#d8560e", "left")
        GUI.fit(ctx, (if ((T!!.s("key") == "turbo")) CONFIG.ruin()!!.s("turbo") else T!!.s("desc")), 146.0, 385.0, 16.5, 490.0, TX, "left", 0.0, 600.0)
        if (done) {
            GUI.icon(ctx, "check", 156.0, 418.0, 11.0, null)
            Sprites.Art_text(ctx, "Prize won! A new special comes tomorrow.", 176.0, 419.0, 16.0, "#2a8a1a", "left", 0.0, 900.0)
        } else {
            GUI.fit(ctx, "Reach the goal of level ${str(Save.data.d("unlocked"))} to win ${CONFIG.CURRENCY}${GUI.num2(Daily.prize())}", 146.0, 419.0, 17.0, 490.0, "#8a3ac8", "left")
        }
    }
}
