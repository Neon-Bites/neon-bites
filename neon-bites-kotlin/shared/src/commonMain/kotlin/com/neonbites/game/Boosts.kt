// Made by tools/convert.js from the game code. Change the game there, not here.
@file:Suppress("ALL", "UNCHECKED_CAST")

package com.neonbites.game

import com.neonbites.engine.*
import kotlin.math.*

object Boosts {
    var MAX: Double = 0.0
    lateinit var ITEMS: Arr
    lateinit var PRIZES: Arr
    lateinit var MEGA: Obj
    var OPEN: Boolean = false
    lateinit var PACKS: Arr

    fun setup() {
        MAX = 9.0
        ITEMS = arr(obj("key" to "time", "name" to "EXTRA TIME", "icon" to "clock", "desc" to "30 seconds longer", "say" to "+30 SECONDS", "cost" to 0.4, "sec" to 30.0), obj("key" to "cash", "name" to "MONEY BOOST", "icon" to "coin", "desc" to "every order pays +50%", "say" to "ORDERS PAY +50%", "cost" to 0.8, "pay" to 1.5), obj("key" to "calm", "name" to "CALM CROWD", "icon" to "heart", "desc" to "customers wait 40% longer", "say" to "CALM CUSTOMERS", "cost" to 0.4, "patience" to 1.4))
        PRIZES = arr(obj("key" to "double", "name" to "DOUBLE MONEY", "icon" to "coin", "desc" to "2x money for one whole shift", "say" to "2x MONEY", "pay" to 2.0), obj("key" to "gold", "name" to "GOLD RUSH", "icon" to "star", "desc" to "3x money for 60 seconds, from your first sale", "say" to "3x MONEY, 60s", "pay" to 3.0, "sec" to 60.0))
        MEGA = obj("key" to "mega", "name" to "10x MONEY", "icon" to "trophy", "desc" to "10x money for one whole shift", "say" to "10x MONEY", "pay" to 10.0)
        OPEN = false
        PACKS = arr(obj("name" to "HANDFUL OF SHELLS", "shells" to 1000.0), obj("name" to "BUCKET OF SHELLS", "shells" to 5000.0), obj("name" to "TREASURE CHEST", "shells" to 15000.0))
    }

    fun item(key: String?): Obj? {
        return (if ((key == "mega")) Boosts.MEGA else ((Boosts.ITEMS.find { _b, _ ->
            val b = (_b as Obj)
            (b.s("key") == key)
        } as Obj?) ?: Boosts.prize(key)))
    }

    fun prize(key: String?): Obj? {
        return (Boosts.PRIZES.find { _b, _ ->
            val b = (_b as Obj)
            (b.s("key") == key)
        } as Obj?)
    }

    fun toggle(key: String) {
        Save.data["armed"] = (if ((((Save.data["armed"] as String?) == key) || !(truthy(Boosts.have(key))))) "" else key)
        Save.write()
    }

    fun have(key: String?): Double {
        return (((Save.data["boosts"] as Obj?) ?: obj())[str(key)] as Double?).let { _t231 -> if (truthy(_t231)) num(_t231) else 0.0 }
    }

    fun cost(b: Obj): Double {
        val d: Obj = CONFIG.diff()
        return maxOf(20.0, (floor(((((((CONFIG.targetFor(Save.data.d("unlocked")) / CONFIG.EARN) * d.d("target")) * d.d("time")) / 60.0) * num((b["cost"] as Double?))) / 5.0) + 0.5) * 5.0))
    }

    fun canBuy(b: Obj): Boolean {
        return ((Boosts.have(b.s("key")) < Boosts.MAX) && (num(Save.data["coins"]) >= Boosts.cost(b)))
    }

    fun set(key: String?, n: Double) {
        val s: Obj? = run { Save.data["boosts"] = ((Save.data["boosts"] as Obj?) ?: obj()); (Save.data["boosts"] as Obj?) }
        s!![str(key)] = n
    }

    fun buy(b: Obj): Boolean {
        if (!Boosts.canBuy(b)) {
            return false
        }
        Save.data["coins"] = num(Save.data["coins"]) - Boosts.cost(b)
        Boosts.set(b.s("key"), (Boosts.have(b.s("key")) + 1.0))
        Save.write()
        return true
    }

    fun begin(game: Game?) {
        if (Secrets.on("time")) {
            game!!.time += 60.0
        }
        val mega: Boolean = (Boosts.have("mega") > 0.0)
        val armed: String = (Save.data["armed"] as String?).let { _t233 -> if (truthy(_t233)) _t233!! else "" }
        val big: Boolean = (mega || ((armed != "") && (Boosts.have(armed) > 0.0)))
        if (mega) {
            game!!.perks.push("mega")
        } else if (big) {
            game!!.perks.push(armed)
        }
        Boosts.ITEMS.filter { _b, _ ->
            val b = (_b as Obj)
            ((Boosts.have(b.s("key")) > 0.0) && !(big && (b.s("key") == "cash")))
        }.forEach { _b, _ ->
            val b = (_b as Obj)
            game!!.perks.push(b.s("key"))
            if (truthy((b["sec"] as Double?))) {
                game!!.time += num((b["sec"] as Double?))
            }
        }
    }

    fun use(game: Game) {
        if (game.perksUsed) {
            return
        }
        game.perksUsed = true
        for (_k in game.perks) {
            val k = (_k as String)
            Boosts.set(k, maxOf(0.0, (Boosts.have(k) - 1.0)))
        }
        if (game.perks.has("gold")) {
            game.goldT = (Boosts.prize("gold")!!["sec"] as Double?)
        }
        if ((truthy((Save.data["armed"] as String?)) && !(truthy(Boosts.have((Save.data["armed"] as String?)!!))))) {
            Save.data["armed"] = ""
        }
    }

    fun pay(game: Game): Double? {
        val on: (String) -> Boolean = { k_: String ->
            var k: String = k_
            game.perks.has(k)
        }
        return (if ((Secrets.on("money") || on("mega"))) (Boosts.MEGA["pay"] as Double?) else (if (on("double")) (Boosts.prize("double")!!["pay"] as Double?) else (if ((on("gold") && (num(game.goldT) > 0.0))) (Boosts.prize("gold")!!["pay"] as Double?) else (if (on("cash")) (Boosts.item("cash")!!["pay"] as Double?) else 1.0))))
    }

    fun drawRain(ctx: Ctx, t: Double, game: Game) {
        if ((num(Boosts.pay(game)) < 2.0)) {
            return
        }
        val V: Obj = CONFIG.VIEW
        val w: Double = (CONFIG.W + (2.0 * maxOf(0.0, num(V["x"]))))
        val n: Double = floor((w / 60.0) + 0.5)
        for (_i in 0 until upTo(n)) {
            val i = _i.toDouble()
            val x: Double = (((i * 137.0) % w) - maxOf(0.0, num(V["x"])))
            val y: Double = (40.0 + (((i * 83.0) + (t * (60.0 + ((i % 4.0) * 22.0)))) % 230.0))
            ctx.save()
            ctx.translate(x, y)
            ctx.rotate((sin(((t * 2.0) + i)) * 0.7))
            GUI.icon(ctx, (if (truthy((i % 3.0))) "coin" else "star"), 0.0, 0.0, (9.0 + ((i % 3.0) * 2.0)), null)
            ctx.restore()
        }
    }

    fun drawSign(ctx: Ctx, t: Double, game: Game) {
        val gold: Boolean = game.perks.has("gold")
        val k: Double? = Boosts.pay(game)
        if ((num(k) < 2.0)) {
            return
        }
        val x: Double = 80.0
        val y: Double = 48.0
        val s: String = (if (gold) "3x MONEY  ${str(ceil(num(game.goldT)))}s" else "${str(k)}x MONEY")
        Art.rr(ctx, x, y, 120.0, 20.0, 10.0)
        ctx.fillStyle = GUI.gloss(ctx, "#ffc81e", y, 20.0)
        ctx.fill()
        ctx.lineWidth = 2.5
        ctx.strokeStyle = GUI.INK
        ctx.stroke()
        GUI.fit(ctx, s, (x + 60.0), (y + 10.5), (14.0 + (0.6 * sin((t * 8.0)))), 108.0, "#ffffff", "center", 4.0)
    }
}
