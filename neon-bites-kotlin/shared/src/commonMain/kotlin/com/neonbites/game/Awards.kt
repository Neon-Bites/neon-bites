// Made by tools/convert.js from the game code. Change the game there, not here.
@file:Suppress("ALL", "UNCHECKED_CAST")

package com.neonbites.game

import com.neonbites.engine.*
import kotlin.math.*

object Awards {
    lateinit var TIERS: Arr
    lateinit var LIST: Arr

    fun setup() {
        TIERS = arr(obj("key" to "easy", "name" to "EASY", "color" to "#4cc832", "shells" to 60.0), obj("key" to "medium", "name" to "MEDIUM", "color" to "#ffb31a", "shells" to 200.0, "prize" to "double"), obj("key" to "hard", "name" to "HARD", "color" to "#f0382e", "shells" to 1000.0, "prize" to "gold", "extra" to "double"))
        LIST = arr(obj("id" to "serve1", "tier" to 0.0, "name" to "First orders", "text" to "Serve 25 customers", "icon" to "happy", "n" to 25.0, "now" to { Awards.stat("served") }, "prize" to "time"), obj("id" to "five1", "tier" to 0.0, "name" to "Yummy!", "text" to "Get 10 five-star comments", "icon" to "star", "n" to 10.0, "now" to { Awards.stat("five") }, "prize" to "calm"), obj("id" to "fever1", "tier" to 0.0, "name" to "Heating up", "text" to "Start FEVER 3 times", "icon" to "flame", "n" to 3.0, "now" to { Awards.stat("fevers") }, "prize" to "cash"), obj("id" to "gull1", "tier" to 0.0, "name" to "Shoo!", "text" to "Chase away 3 seagulls", "icon" to "bolt", "n" to 3.0, "now" to { Awards.stat("gulls") }, "prize" to "time"), obj("id" to "upg1", "tier" to 0.0, "name" to "New gear", "text" to "Buy 3 upgrades", "icon" to "upgrade", "n" to 3.0, "now" to { Awards.upgrades() }, "prize" to "cash"), obj("id" to "level1", "tier" to 0.0, "name" to "Moving up", "text" to "Reach level 4", "icon" to "levels", "n" to 4.0, "now" to { Awards.level() }, "prize" to "calm"), obj("id" to "serve2", "tier" to 1.0, "name" to "Busy kitchen", "text" to "Serve 250 customers", "icon" to "happy", "n" to 250.0, "now" to { Awards.stat("served") }), obj("id" to "five2", "tier" to 1.0, "name" to "Crowd favourite", "text" to "Get 100 five-star comments", "icon" to "star", "n" to 100.0, "now" to { Awards.stat("five") }), obj("id" to "chal2", "tier" to 1.0, "name" to "Challenger", "text" to "Finish 10 shift challenges", "icon" to "check", "n" to 10.0, "now" to { Awards.stat("challenges") }), obj("id" to "critic2", "tier" to 1.0, "name" to "Top marks", "text" to "Impress the critic or the boss 3 times", "icon" to "help", "n" to 3.0, "now" to { Awards.stat("critic") }), obj("id" to "own2", "tier" to 1.0, "name" to "Small empire", "text" to "Own 4 restaurants", "icon" to "home", "n" to 4.0, "now" to { Save.data.a("owned").len }), obj("id" to "clean2", "tier" to 1.0, "name" to "Spotless", "text" to "3 shifts: nothing ruined, no walk-outs", "icon" to "pan", "n" to 3.0, "now" to { Awards.stat("clean") }), obj("id" to "serve3", "tier" to 2.0, "name" to "Living legend", "text" to "Serve 1500 customers", "icon" to "happy", "n" to 1500.0, "now" to { Awards.stat("served") }), obj("id" to "earn3", "tier" to 2.0, "name" to "Shell tycoon", "text" to "Earn 50000 shells from orders", "icon" to "coin", "n" to 50000.0, "now" to { Awards.stat("earned") }), obj("id" to "hard3", "tier" to 2.0, "name" to "Master chef", "text" to "3 stars on HARD, 10 times", "icon" to "star", "n" to 10.0, "now" to { Awards.stat("hard3") }), obj("id" to "fame3", "tier" to 2.0, "name" to "Talk of the town", "text" to "Make 5 restaurants FAMOUS", "icon" to "heart", "n" to 5.0, "now" to { 
            ((Save.data["rep"] as Obj?) ?: obj()).values().filter { _r, _ ->
                val r = num(_r)
                (r >= Reviews.TIERS.o(0).d("at"))
            }.len
        }), obj("id" to "friend3", "tier" to 2.0, "name" to "Best friends", "text" to "Be best friends with 6 regulars", "icon" to "heart", "n" to 6.0, "now" to { Regulars.best() }), obj("id" to "own3", "tier" to 2.0, "name" to "Owner of the beach", "text" to "Own 12 restaurants", "icon" to "home", "n" to 12.0, "now" to { Save.data.a("owned").len }))
    }

    fun stat(k: String): Double {
        return (((Save.data["stat"] as Obj?) ?: obj())[k] as Double?).let { _t272 -> if (truthy(_t272)) num(_t272) else 0.0 }
    }

    fun add(k: String, n: Double = 1.0) {
        val s: Obj? = run { Save.data["stat"] = ((Save.data["stat"] as Obj?) ?: obj()); (Save.data["stat"] as Obj?) }
        val q: String = "${k}@${Save.data.s("difficulty")}"
        s!![k] = ((s!![k] as Double?).let { _t274 -> if (truthy(_t274)) num(_t274) else 0.0 } + n)
        s!![q] = ((s!![q] as Double?).let { _t276 -> if (truthy(_t276)) num(_t276) else 0.0 } + n)
    }

    fun upgrades(): Double {
        var n: Double = 0.0
        for (_shop in ((Save.data["shopUpg"] as Obj?) ?: obj()).values()) {
            val shop = (_shop as Obj)
            for (_lv in shop.values()) {
                val lv = num(_lv)
                n += lv
            }
        }
        return n
    }

    fun level(): Double {
        var n: Double = Save.data.d("unlocked")
        for (_p in Save.data.o("prog").values()) {
            val p = (_p as Obj)
            n = maxOf(n, p.d("unlocked"))
        }
        return n
    }

    fun state(a: Obj): Double {
        return (((Save.data["awards"] as Obj?) ?: obj())[a.s("id")] as Double?).let { _t277 -> if (truthy(_t277)) num(_t277) else 0.0 }
    }

    fun mark(a: Obj, v: Double) {
        val s: Obj? = run { Save.data["awards"] = ((Save.data["awards"] as Obj?) ?: obj()); (Save.data["awards"] as Obj?) }
        s!![a.s("id")] = v
    }

    fun check(game: Game?) {
        if (Save.locked) {
            return
        }
        for (_a in Awards.LIST) {
            val a = (_a as Obj)
            if ((!(truthy(Awards.state(a))) && ((a["now"] as () -> Double)() >= a.d("n")))) {
                Awards.mark(a, 1.0)
                if (((game != null) && !(game!!.over))) {
                    Sfx.play("award", null)
                    FX.float("ACHIEVEMENT: ${a.s("name")}!", (CONFIG.W / 2.0), 440.0, "#ffe14d", 28.0, 2.6)
                }
            }
        }
    }

    fun ready(): Boolean {
        return Awards.LIST.some { _a, _ ->
            val a = (_a as Obj)
            (Awards.state(a) == 1.0)
        }
    }

    fun readyIn(tier: Double): Boolean {
        return Awards.LIST.some { _a, _ ->
            val a = (_a as Obj)
            ((a.d("tier") == tier) && (Awards.state(a) == 1.0))
        }
    }

    fun gifts(a: Obj): Arr {
        val T: Obj? = (Awards.TIERS[a.d("tier")] as Obj?)
        return arr((a["prize"] as String?).let { _t279 -> if (truthy(_t279)) _t279 else (T!!["prize"] as String?) }, (T!!["extra"] as String?)).filter { _k, _ ->
            val k = (_k as String?)
            truthy(k)
        }
    }

    fun claim(a: Obj): Boolean {
        if ((Awards.state(a) != 1.0)) {
            return false
        }
        Awards.mark(a, 2.0)
        Save.data["coins"] = plus(Save.data["coins"], (Awards.TIERS[a.d("tier")] as Obj?)!!.d("shells"))
        for (_k in Awards.gifts(a)) {
            val k = (_k as String?)
            Boosts.set(k, (Boosts.have(k) + 1.0))
            if (((Boosts.prize(k) != null) && !(truthy((Save.data["armed"] as String?))))) {
                Save.data["armed"] = k
            }
        }
        Save.write()
        return true
    }

    fun finish(g: Game?) {
        if (((((g!!.earned >= g!!.target) && (g!!.served >= 10.0)) && !(truthy(g!!.burnt))) && !(truthy(g!!.lost)))) {
            Awards.add("clean")
        }
        if (((Save.data.s("difficulty") == "hard") && (CONFIG.starsFor(g!!.earned, g!!.target) == 3.0))) {
            Awards.add("hard3")
        }
        Awards.check(g)
    }
}
