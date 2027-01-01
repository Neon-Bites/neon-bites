// Made by tools/convert.js from the game code. Change the game there, not here.
@file:Suppress("ALL", "UNCHECKED_CAST")

package com.neonbites.game

import com.neonbites.engine.*
import kotlin.math.*

object Missions {
    lateinit var KINDS: Arr
    lateinit var PAY: Arr
    lateinit var MODES: Arr
    lateinit var RANKS: Arr
    var STEP: Double = 0.0
    var up: Obj? = null
    lateinit var back: String
    lateinit var tab: String

    fun setup() {
        KINDS = arr(obj("k" to "served", "icon" to "happy", "n" to arr(15.0, 40.0, 80.0), "text" to { m_: Obj ->
            var m: Obj = m_
            "Serve ${str((m["n"] as Double?))} customers"
        }), obj("k" to "food", "icon" to "plate", "n" to arr(10.0, 25.0, 50.0), "text" to { m_: Obj ->
            var m: Obj = m_
            "${str((CONFIG.SHOPS[str((m["shop"] as String?))] as Obj?)!!["name"])}: sell ${str((m["n"] as Double?))} dishes"
        }), obj("k" to "five", "icon" to "star", "n" to arr(5.0, 15.0, 35.0), "text" to { m_: Obj ->
            var m: Obj = m_
            "Get ${str((m["n"] as Double?))} five-star comments"
        }), obj("k" to "drinks", "icon" to "soda", "n" to arr(10.0, 25.0, 50.0), "text" to { m_: Obj ->
            var m: Obj = m_
            "Serve ${str((m["n"] as Double?))} drinks"
        }), obj("k" to "quick", "icon" to "clock", "n" to arr(8.0, 20.0, 40.0), "text" to { m_: Obj ->
            var m: Obj = m_
            "Serve ${str((m["n"] as Double?))} customers super fast"
        }), obj("k" to "friend", "icon" to "heart", "n" to arr(1.0, 3.0, 5.0), "text" to { m_: Obj ->
            var m: Obj = m_
            "${str((CONFIG.SHOPS[str((m["shop"] as String?))] as Obj?)!!["name"])}: serve ${(Regulars.LIST[num((m["who"] as Double?))] as Obj?)!!.s("name")}${(if (((m["n"] as Double?) == 1.0)) "" else " ${str((m["n"] as Double?))} times")}"
        }), obj("k" to "earned", "icon" to "coin", "n" to arr(2.0, 5.0, 12.0), "text" to { m_: Obj ->
            var m: Obj = m_
            "Earn ${GUI.num2((m["n"] as Double?))} shells from orders"
        }), obj("k" to "fevers", "icon" to "flame", "n" to arr(2.0, 5.0, 12.0), "text" to { m_: Obj ->
            var m: Obj = m_
            "Start FEVER ${str((m["n"] as Double?))} times"
        }), obj("k" to "gulls", "icon" to "bolt", "n" to arr(2.0, 5.0, 10.0), "text" to { m_: Obj ->
            var m: Obj = m_
            "Chase away ${str((m["n"] as Double?))} seagulls"
        }), obj("k" to "wins", "icon" to "levels", "n" to arr(1.0, 3.0, 6.0), "text" to { m_: Obj ->
            var m: Obj = m_
            (if (((m["n"] as Double?) == 1.0)) "Reach the goal of a shift" else "Reach the goal in ${str((m["n"] as Double?))} shifts")
        }), obj("k" to "stars", "icon" to "star", "n" to arr(2.0, 6.0, 12.0), "text" to { m_: Obj ->
            var m: Obj = m_
            "Win ${str((m["n"] as Double?))} stars"
        }), obj("k" to "stay", "icon" to "sad", "n" to arr(1.0, 2.0, 4.0), "text" to { m_: Obj ->
            var m: Obj = m_
            (if (((m["n"] as Double?) == 1.0)) "A shift where nobody walks out" else "${str((m["n"] as Double?))} shifts where nobody walks out")
        }), obj("k" to "challenges", "icon" to "check", "n" to arr(1.0, 3.0, 6.0), "text" to { m_: Obj ->
            var m: Obj = m_
            (if (((m["n"] as Double?) == 1.0)) "Finish a shift challenge" else "Finish ${str((m["n"] as Double?))} shift challenges")
        }))
        PAY = arr(0.25, 0.6, 1.5)
        MODES = arr(obj("d" to "easy", "name" to "EASY", "color" to "#4cc832", "more" to 1.0, "many" to 1.0, "points" to 1.0, "gifts" to arr(arr(), arr(), arr("time", "calm"))), obj("d" to "normal", "name" to "MEDIUM", "color" to "#ffb31a", "more" to 1.5, "many" to 1.25, "points" to 2.0, "gifts" to arr(arr(), arr("time", "calm"), arr("cash"))), obj("d" to "hard", "name" to "HARD", "color" to "#f0382e", "more" to 2.5, "many" to 1.5, "points" to 3.0, "gifts" to arr(arr("time", "calm"), arr("cash"), arr("double", "gold"))))
        RANKS = arr(obj("name" to "DISHWASHER", "at" to 0.0, "gift" to ""), obj("name" to "KITCHEN HELPER", "at" to 2.0, "gift" to "time"), obj("name" to "LINE COOK", "at" to 6.0, "gift" to "calm"), obj("name" to "GRILL COOK", "at" to 14.0, "gift" to "cash"), obj("name" to "SOUS CHEF", "at" to 26.0, "gift" to "double"), obj("name" to "HEAD CHEF", "at" to 44.0, "gift" to "double"), obj("name" to "MASTER CHEF", "at" to 70.0, "gift" to "gold"), obj("name" to "BEACH LEGEND", "at" to 110.0, "gift" to "gold"))
        STEP = 0.02
        up = (null as Obj?)
        back = "title"
        tab = "normal"
    }

    fun mode(d: String): Obj? {
        return (Missions.MODES.find { _q, _ ->
            val q = (_q as Obj)
            (q.s("d") == d)
        } as Obj?)
    }

    fun kind(m: Obj): Obj? {
        return (Missions.KINDS.find { _q, _ ->
            val q = (_q as Obj)
            (q.s("k") == m.s("k"))
        } as Obj?)
    }

    fun text(m: Obj): String {
        return (Missions.kind(m)!!["text"] as (Obj) -> String)(m)
    }

    fun count(m: Obj?): Double {
        return Awards.stat("${(if ((m!!.s("k") == "friend")) "friend_${str((m!!["who"] as Double?))}" else (if ((m!!.s("k") == "food")) "food_${str((m!!["shop"] as String?))}" else m!!.s("k")))}@${m!!.s("d")}")
    }

    fun have(m: Obj?): Double {
        return maxOf(0.0, minOf(num((m!!["n"] as Double?)), (Missions.count(m) - m!!.d("from"))))
    }

    fun isDone(m: Obj?): Boolean {
        return (Missions.have(m) >= num((m!!["n"] as Double?)))
    }

    fun goal(d: String): Double {
        val D: Obj? = (CONFIG.DIFFICULTY[d] as Obj?)
        return (((CONFIG.targetFor(Save.data.d("unlocked")) * D!!.d("target")) * D!!.d("time")) / 60.0)
    }

    fun fresh(d: String, k: String, size: Double): Obj {
        val q: Obj? = (Missions.KINDS.find { _z, _ ->
            val z = (_z as Obj)
            (z.s("k") == k)
        } as Obj?)
        val M: Obj? = Missions.mode(d)
        val own: Arr = Save.data.a("owned")
        val G: Arr? = (M!!.a("gifts")[size] as Arr?)
        val pay: Double = (floor((((Missions.goal(d) * num((Missions.PAY[size] as Double?))) * M!!.d("more")) / 10.0) + 0.5) * 10.0)
        val m: Obj = obj("d" to d, "k" to k, "size" to size, "n" to (q!!.a("n")[size] as Double?), "from" to 0.0, "pay" to maxOf(20.0, minOf((3000.0 * M!!.d("more")), pay)), "gift" to (if (truthy(len(G))) (G!![floor((random() * len(G)))] as String?) else ""), "shop" to (own[floor((random() * own.len))] as String?), "who" to 0.0, "told" to false)
        m["who"] = (Regulars.here((m["shop"] as String?))[floor((random() * 8.0))] as Double?)
        if ((k == "earned")) {
            m["n"] = (floor(((Missions.goal(d) * num((q!!.a("n")[size] as Double?))) / 50.0) + 0.5) * 50.0)
        } else if ((q!!.a("n").d(0) >= 5.0)) {
            m["n"] = (floor(((num((m["n"] as Double?)) * M!!.d("many")) / 5.0) + 0.5) * 5.0)
        }
        m["from"] = Missions.count(m)
        return m
    }

    fun list(d: String): Arr? {
        val J: Obj? = run { Save.data["jobs"] = ((Save.data["jobs"] as Obj?) ?: obj()); (Save.data["jobs"] as Obj?) }
        if (!((J!![d] as Arr?) != null)) {
            J!![d] = arr(Missions.fresh(d, "served", 0.0), Missions.fresh(d, "food", 0.0), Missions.fresh(d, "five", 1.0))
            val old: Any? = Save.data["mis"]
            if ((truthy(old) && (d == Save.data.s("difficulty")))) {
                (old as Arr).forEach { _m, _i ->
                    val m = _m
                    val i = num(_i)
                    val had: Double = (if (same(prop(m, "k"), "friend")) Regulars.visits((prop(m, "who") as Double?)) else Awards.stat((if (same(prop(m, "k"), "food")) "food_${str(prop(m, "shop"))}" else (prop(m, "k") as String))))
                    val f: Obj = Missions.fresh(d, (prop(m, "k") as String), num(prop(m, "size")))
                    f["n"] = (prop(m, "n") as Double?)
                    f["shop"] = (prop(m, "shop") as String?)
                    f["who"] = (prop(m, "who") as Double?)
                    f["pay"] = maxOf(f.d("pay"), num(prop(m, "pay")))
                    f["told"] = (prop(m, "told") == true)
                    f["from"] = 0.0
                    f["from"] = (Missions.count(f) - maxOf(0.0, (had - num(prop(m, "from")))))
                    (J!![d] as Arr?)!![i] = f
                }
                Save.data["mis"] = null
            }
        }
        (J!![d] as Arr?)!!.forEach f@{ _m, _i ->
            val m = (_m as Obj)
            val i = num(_i)
            if (((m.s("k") != "friend") || Regulars.here((m["shop"] as String?)).has((m["who"] as Double?)))) {
                return@f
            }
            val home: String? = (Save.data.a("owned").find { _s, _ ->
                val s = (_s as String?)
                Regulars.here(s).has((m["who"] as Double?))
            } as String?)
            if (truthy(home)) {
                m["shop"] = home!!
            } else {
                (J!![d] as Arr?)!![i] = Missions.fresh(d, "friend", m.d("size"))
            }
            Unit
        }
        return (J!![d] as Arr?)
    }

    fun ready(d: String): Boolean {
        return Missions.list(d)!!.some { _m, _ ->
            val m = (_m as Obj)
            Missions.isDone(m)
        }
    }

    fun anyReady(): Boolean {
        return Missions.MODES.some { _M, _ ->
            val M = (_M as Obj)
            Missions.ready(M.s("d"))
        }
    }

    fun put(d: String, i: Double) {
        val L: Arr? = Missions.list(d)
        val avoid: Arr = L!!.map { _m, _ ->
            val m = (_m as Obj)
            m.s("k")
        }
        val kinds: Arr = Missions.KINDS.filter { _q, _ ->
            val q = (_q as Obj)
            (!(avoid.has(q.s("k"))) && ((q.s("k") != "gulls") || (Save.data.d("unlocked") >= CONFIG.GULL.d("fromLevel"))))
        }
        L!![i] = Missions.fresh(d, ((kinds[floor((random() * kinds.len))] as Obj?))!!.s("k"), i)
    }

    fun give(key: String) {
        Boosts.set(key, (Boosts.have(key) + 1.0))
        if (((Boosts.prize(key) != null) && !(truthy((Save.data["armed"] as String?))))) {
            Save.data["armed"] = key
        }
    }

    fun claim(d: String, i: Double): Boolean {
        val m: Obj? = (Missions.list(d)!![i] as Obj?)
        if (!Missions.isDone(m)) {
            return false
        }
        val was: Double = Missions.rank()
        Save.data["coins"] = plus(Save.data["coins"], m!!.d("pay"))
        if (truthy((m!!["gift"] as String?))) {
            Missions.give((m!!["gift"] as String?)!!)
        }
        Save.data["misN"] = (Missions.total() + Missions.mode(d)!!.d("points"))
        Missions.up = (null as Obj?)
        if ((Missions.rank() > was)) {
            Missions.up = (Missions.RANKS[Missions.rank()] as Obj?)
            Missions.give(Missions.up!!.s("gift"))
        }
        Missions.put(d, i)
        Save.write()
        return true
    }

    fun canSwap(): Boolean {
        return ((Save.data["swapDay"] as Double?) != Daily.day())
    }

    fun swap(d: String, i: Double): Boolean {
        if ((!Missions.canSwap() || Missions.isDone((Missions.list(d)!![i] as Obj?)))) {
            return false
        }
        Save.data["swapDay"] = Daily.day()
        Missions.put(d, i)
        Save.write()
        return true
    }

    fun total(): Double {
        return (Save.data["misN"] as Double?).let { _t259 -> if (truthy(_t259)) num(_t259) else 0.0 }
    }

    fun rank(): Double {
        var r: Double = 0.0
        Missions.RANKS.forEach { _R, _i ->
            val R = (_R as Obj)
            val i = num(_i)
            if ((Missions.total() >= R.d("at"))) {
                r = i
            }
        }
        return r
    }

    fun pay(): Double {
        return (1.0 + (Missions.STEP * Missions.rank()))
    }

    fun served(c: Entity?) {
        for (_o in (c!!.order)!!) {
            val o = (_o as Obj)
            if (((o["id"] as String?) == "soda")) {
                Awards.add("drinks")
            } else {
                Awards.add(("food_" + str((Save.data["shop"] as String?))))
            }
        }
        if ((num(c!!.frac) > 0.6)) {
            Awards.add("quick")
        }
        if ((!(c!!.critic == true) && !(truthy(c!!.rude)))) {
            Awards.add("friend_${str(c!!.who)}")
        }
    }

    fun finish(g: Game?) {
        val s: Double = CONFIG.starsFor(g!!.earned, g!!.target)
        Awards.add("stars", s)
        if ((s > 0.0)) {
            Awards.add("wins")
        }
        if ((!(truthy(g!!.lost)) && (g!!.served >= 6.0))) {
            Awards.add("stay")
        }
        Missions.check(g)
    }

    fun check(g: Game?) {
        if (Save.locked) {
            return
        }
        for (_m in (Missions.list(Save.data.s("difficulty")))!!) {
            val m = (_m as Obj)
            if ((!m.b("told") && Missions.isDone(m))) {
                m["told"] = true
                if (!(g!!.over)) {
                    Sfx.play("award", null)
                    FX.float("MISSION DONE!", (CONFIG.W / 2.0), 400.0, "#7af0ff", 32.0, 2.6)
                    FX.float(Missions.text(m), (CONFIG.W / 2.0), 432.0, "#ffffff", 21.0, 2.6)
                }
            }
        }
    }

    fun open(app: Any? = null, back: String) {
        Missions.back = back
        Missions.tab = Save.data.s("difficulty")
        if (!Missions.ready(Missions.tab)) {
            for (_M in Missions.MODES) {
                val M = (_M as Obj)
                if (Missions.ready(M.s("d"))) {
                    Missions.tab = M.s("d")
                }
            }
        }
        App.go("missions")
    }

    fun build(ui: Any?, app: Any? = null) {
        Missions.MODES.forEach { _M, _i ->
            val M = (_M as Obj)
            val i = num(_i)
            UI.btn((45.0 + (i * 134.0)), 154.0, 126.0, 36.0, M.s("name"), { 
                Missions.tab = M.s("d")
                UI.build(null)
            }, (if ((M.s("d") == Missions.tab)) M.s("color") else "#ffffff"), obj("size" to 19.0, "alert" to ((M.s("d") != Missions.tab) && Missions.ready(M.s("d")))))
        }
        Missions.list(Missions.tab)!!.forEach { _m, _i ->
            val m = (_m as Obj)
            val i = num(_i)
            val y: Double = (196.0 + (i * 86.0))
            if (Missions.isDone(m)) {
                UI.btn(722.0, (y + 38.0), 176.0, 38.0, "GET PRIZE", { 
                    if (Missions.claim(Missions.tab, i)) {
                        Sfx.play((if ((Missions.up != null)) "win" else "award"), null)
                        FX.flash = 0.3
                        FX.flashColor = "#ffe14d"
                        UI.build(null)
                    }
                }, "#4cc832", obj("size" to 20.0, "pulse" to true))
            } else if (Missions.canSwap()) {
                UI.btn(759.0, (y + 42.0), 102.0, 32.0, "SWAP", { 
                    if (Missions.swap(Missions.tab, i)) {
                        Sfx.play("tap", null)
                        UI.build(null)
                    }
                }, "#ffffff", obj("size" to 16.0, "icon" to "retry"))
            }
        }
        UI.btn(370.0, 478.0, 220.0, 52.0, "BACK", { 
            Missions.up = (null as Obj?)
            App.go(Missions.back)
        }, "#ffffff", obj("size" to 23.0, "icon" to "back"))
    }

    fun draw(ctx: Ctx, t: Double, TX: String) {
        GUI.box(ctx, 24.0, 40.0, 912.0, 428.0, "MISSIONS", "#12a8a0")
        val r: Double = Missions.rank()
        val R: Obj? = (Missions.RANKS[r] as Obj?)
        val N: Obj? = (Missions.RANKS[(r + 1.0)] as Obj?)
        val n: Double = Missions.total()
        val M: Obj? = Missions.mode(Missions.tab)
        val P: Double = M!!.d("points")
        GUI.card(ctx, 45.0, 76.0, 870.0, 72.0, (Missions.up != null))
        UI.badge(ctx, 90.0, 112.0, "trophy")
        Sprites.Art_text(ctx, (if ((Missions.up != null)) "NEW CHEF RANK!" else "YOUR CHEF RANK"), 134.0, 89.0, 13.0, "#8a5a2a", "left", 0.0, 900.0)
        GUI.fit(ctx, R!!.s("name"), 134.0, 111.0, 23.0, 250.0, "#d8560e", "left")
        Sprites.Art_text(ctx, (if (truthy(r)) "+${str(floor(((r * Missions.STEP) * 100.0) + 0.5))}% shells on every order" else "Finish missions to move up"), 134.0, 134.0, 14.0, TX, "left", 0.0, 600.0)
        if ((N != null)) {
            GUI.fit(ctx, "NEXT: ${N!!.s("name")}", 400.0, 89.0, 13.5, 330.0, "#8a5a2a", "left")
            GUI.bar(ctx, 400.0, 98.0, 330.0, 22.0, ((n - R!!.d("at")) / (N!!.d("at") - R!!.d("at"))), "#12a8a0")
            Sprites.Art_text(ctx, "${str((n - R!!.d("at")))} / ${str((N!!.d("at") - R!!.d("at")))} points", 565.0, 110.0, 14.0, "#ffffff", "center", 4.0, 900.0)
            GUI.fit(ctx, "Gift: ${(Boosts.item(N!!.s("gift")))!!.s("name")}, and ${str(floor((Missions.STEP * 100.0) + 0.5))}% better pay for good", 400.0, 134.0, 14.0, 330.0, "#8a3ac8", "left")
        } else {
            GUI.fit(ctx, "Highest rank! ${GUI.num2(n)} points.", 400.0, 112.0, 19.0, 330.0, "#8a3ac8", "left")
        }
        if ((Missions.up != null)) {
            GUI.icon(ctx, "gift", 822.0, 101.0, (17.0 + (sin((t * 5.0)) * 1.5)), null)
            GUI.fit(ctx, "You got ${(Boosts.item(Missions.up!!.s("gift")))!!.s("name")}", 822.0, 134.0, 14.0, 170.0, "#8a3ac8", "center")
        } else {
            GUI.icon(ctx, "star", 776.0, 112.0, 14.0, null)
            Sprites.Art_text(ctx, "${GUI.num2(n)} point${(if ((n == 1.0)) "" else "s")}", 798.0, 113.0, 17.0, TX, "left", 0.0, 900.0)
        }
        GUI.fit(ctx, "Counts when you play on ${M!!.s("name")}  ·  +${str(P)} rank point${(if ((P == 1.0)) "" else "s")} each", 458.0, 173.0, 16.0, 450.0, "#8a5a2a", "left", 0.0, 600.0)
        Missions.list(Missions.tab)!!.forEach { _m, _i ->
            val m = (_m as Obj)
            val i = num(_i)
            val y: Double = (196.0 + (i * 86.0))
            val done: Boolean = Missions.isDone(m)
            val h: Double = Missions.have(m)
            GUI.card(ctx, 45.0, y, 870.0, 80.0, done)
            UI.badge(ctx, 90.0, (y + 40.0), Missions.kind(m)!!.s("icon"))
            GUI.fit(ctx, Missions.text(m), 134.0, (y + 24.0), 20.0, 550.0, "#d8560e", "left")
            GUI.bar(ctx, 134.0, (y + 43.0), 550.0, 23.0, (h / num((m["n"] as Double?))), M!!.s("color"))
            Sprites.Art_text(ctx, "${GUI.num2(h)} / ${GUI.num2((m["n"] as Double?))}", 409.0, (y + 55.5), 15.0, "#ffffff", "center", 4.0, 900.0)
            GUI.fit(ctx, "${CONFIG.CURRENCY}${GUI.num2(m.d("pay"))}${(if (truthy((m["gift"] as String?))) " + ${(Boosts.item((m["gift"] as String?)!!))!!.s("name")}" else "")}", 810.0, (y + (if ((done || Missions.canSwap())) 22.0 else 41.0)), 18.0, 194.0, "#8a3ac8", "center")
        }
    }

    fun drawSmall(ctx: Ctx, x: Double, y: Double, TX: String) {
        val M: Obj? = Missions.mode(Save.data.s("difficulty"))
        Sprites.Art_text(ctx, "${M!!.s("name")} MISSIONS", (x + 126.0), (y - 14.0), 20.0, "#ffffff", "center", 5.0, 900.0)
        (Missions.list(M!!.s("d")))!!.forEach { _m, _i ->
            val m = (_m as Obj)
            val i = num(_i)
            val q: Double = (y + (i * 74.0))
            val done: Boolean = Missions.isDone(m)
            val h: Double = Missions.have(m)
            GUI.card(ctx, x, q, 252.0, 66.0, done)
            val ic: String = (if (done) "check" else Missions.kind(m)!!.s("icon"))
            if ((ic == "soda")) {
                Sprites.Art_food(ctx, "soda", (x + 26.0), (q + 33.0), 0.42)
            } else {
                GUI.icon(ctx, ic, (x + 26.0), (q + 32.0), 14.0, null)
            }
            GUI.fit(ctx, Missions.text(m), (x + 50.0), (q + 21.0), 15.0, 192.0, TX, "left", 0.0, 600.0)
            GUI.bar(ctx, (x + 50.0), (q + 35.0), 192.0, 19.0, (h / num((m["n"] as Double?))), M!!.s("color"))
            Sprites.Art_text(ctx, (if (done) "DONE!" else "${GUI.num2(h)} / ${GUI.num2((m["n"] as Double?))}"), (x + 146.0), (q + 45.5), 13.0, "#ffffff", "center", 3.0, 900.0)
        }
    }
}
