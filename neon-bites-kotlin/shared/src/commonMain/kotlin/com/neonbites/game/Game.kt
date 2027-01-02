// Made by tools/convert.js from the game code. Change the game there, not here.
@file:Suppress("ALL", "UNCHECKED_CAST")

package com.neonbites.game

import com.neonbites.engine.*
import kotlin.math.*

class Game(level: Double) : Entity() {
    var level: Double = 0.0
    var shown: Double? = null
    var earned: Double = 0.0
    var target: Double = 0.0
    var time: Double = 0.0
    var rush: Boolean = false
    var fever: Double = 0.0
    var heat: Double = 0.0
    var combo: Double = 0.0
    var comboT: Double = 0.0
    var introT: Double = 0.0
    var challenge: Obj? = null
    lateinit var perks: Arr
    lateinit var diff: Obj
    lateinit var twist: String
    lateinit var twistName: String
    lateinit var ratings: Arr
    lateinit var reviews: Arr
    lateinit var told: Arr
    var criticT: Double = 0.0
    var fevers: Double = 0.0
    var bestMult: Double = 0.0
    var twistPrize: Double = 0.0
    var twistWon: Boolean = false
    var goldT: Double? = null
    var perksUsed: Boolean = false
    var boost: Double = 0.0
    var rudeT: Double = 0.0
    var kicked: Double = 0.0
    var dodged: Double = 0.0
    lateinit var hooks: Obj
    lateinit var hands: Arr
    lateinit var trips: Arr
    var serverT: Double? = null
    var chefT: Double? = null
    var crumbs: Double = 0.0
    var served: Double = 0.0
    var lost: Double = 0.0
    var burnt: Double = 0.0
    var wasted: Double = 0.0
    lateinit var menu: Arr
    lateinit var stations: Arr
    lateinit var plates: Arr
    lateinit var racks: Arr
    lateinit var warmer: Warmer
    lateinit var customers: Arr
    var spawnT: Double = 0.0
    var over: Boolean = false
    var night: Double = 0.0
    var gull: Gull? = null
    var stolen: Double = 0.0
    var gullT: Double = 0.0
    var slotX: Arr? = null
    var rep0: Double = 0.0

    init {
        this.level = level
        Sprites.CONFIG_useShop((Save.data["shop"] as String?))
        this.diff = CONFIG.diff()
        this.time = this.diff.d("time")
        this.target = floor((((CONFIG.targetFor(level) * this.diff.d("target")) * this.time) / 60.0) + 0.5)
        this.ratings = arr()
        this.reviews = arr()
        this.rep0 = Reviews.rep(null)
        this.told = arr(Reviews.tier(null)!!.s("name"))
        this.challenge = (null as Obj?)
        this.criticT = 0.0
        this.fevers = 0.0
        this.bestMult = 1.0
        this.twist = ""
        this.twistName = ""
        this.twistPrize = 0.0
        this.twistWon = false
        this.goldT = 0.0
        this.perks = arr()
        this.perksUsed = false
        this.earned = 0.0
        this.boost = 0.0
        this.combo = 0.0
        this.comboT = 0.0
        this.heat = 0.0
        this.fever = 0.0
        this.rudeT = -1.0
        this.kicked = 0.0
        this.dodged = 0.0
        this.hooks = obj()
        this.hands = arr()
        this.trips = arr()
        this.serverT = 0.0
        this.chefT = 0.0
        this.crumbs = 0.0
        this.served = 0.0
        this.lost = 0.0
        this.burnt = 0.0
        this.wasted = 0.0
        this.menu = CONFIG.menuFor(level)
        this.stations = CONFIG.STATIONS.map { _x, _y -> Stations.makeStation((_x as Obj)) }
        for (_s in this.stations) {
            val s = (_s as Entity)
            val food: Any? = (if ((s.def!!.s("kind") == "cook")) s.def!!["produces"] else (if (((s.def!!["gives"] as String?) == "bun")) "burger" else (null as String?)))
            s.active = (!truthy(food) || this.menu.has((if (same(food, "patty")) "burger" else food)))
        }
        val n: Double = (CONFIG.BASE_PLATES + Save.upg("plates"))
        val pw: Double = ((CONFIG.PLATE_AREA_W - 8.0) / n)
        this.plates = gen(n) { _, _i ->
            val i = num(_i)
            Plate(((CONFIG.PLATE_X + 8.0) + (pw * (i + 0.5))), CONFIG.PLATE_Y, minOf(58.0, (pw / 2.0)))
        }
        this.racks = CONFIG.RACKS.values().map { _def, _ ->
            val def = (_def as Obj)
            Rack(def)
        }
        this.warmer = Warmer((CONFIG.PLATE_X + 306.0))
        this.customers = arr()
        this.spawnT = 0.6
        this.introT = CONFIG.INTRO
        this.over = false
        this.rush = false
        this.night = 0.0
        this.gull = (null as Gull?)
        this.stolen = 0.0
        val _t465 = CONFIG.GULL.a("first")
        val ga: Double = _t465.d(0)
        val gb: Double = _t465.d(1)
        this.gullT = (ga + (random() * (gb - ga)))
        this.slotX = (CONFIG.CUSTOMER_X[str(this.diff.d("customers"))] as Arr?)
        FX.reset()
    }

    val dusk: Double
        get() {
            return maxOf(0.0, minOf(1.0, (((1.0 - (this.time / this.diff.d("time"))) - 0.4) / maxOf(0.1, (0.55 - (CONFIG.RUSH.d("time") / this.diff.d("time")))))))
        }

    val comboStep: Double
        get() {
            return (CONFIG.COMBO_STEP * (1.0 + (0.5 * Save.upg("combo"))))
        }

    val comboMax: Double
        get() {
            return (CONFIG.COMBO_MAX + (0.3 * Save.upg("combo")))
        }

    val feverTime: Double
        get() {
            return (CONFIG.FEVER_TIME + (4.0 * Save.upg("fever")))
        }

    val rating: Double
        get() {
            return (if (truthy(this.ratings.len)) (num(this.ratings.reduce(0.0) { _a, _b ->
                val a = num(_a)
                val b = num(_b)
                (a + b)
            }) / this.ratings.len) else 0.0)
        }

    override fun update(dt: Double, _p1: Game?) {
        FX.update(dt)
        if (((this.introT <= 0.0) && !this.over)) {
            Secrets.update(dt, this)
            Eggs.update(dt, this)
        }
        this.stations.forEach { _s, _ ->
            val s = (_s as Entity)
            s.update((if ((this.twist == "turbo")) (dt * 1.7) else dt), this)
        }
        this.plates.forEach { _p, _ ->
            val p = (_p as Plate)
            p.update(dt, null)
        }
        this.racks.forEach { _r, _ ->
            val r = (_r as Rack)
            r.update(dt, null)
        }
        this.warmer.update(dt, this)
        this.tickHands(dt)
        this.tickServer(dt)
        this.tickChef(dt)
        if ((this.introT > 0.0)) {
            this.introT -= dt
            return
        }
        if (this.over) {
            return
        }
        if ((((this.time <= 6.0) && (ceil(this.time) != ceil((this.time - dt)))) && (this.time > dt))) {
            Sfx.play("tick", (if ((this.time < 3.0)) 1.25 else 1.0))
        }
        this.time -= dt
        this.goldT = maxOf(0.0, (num(this.goldT) - dt))
        if (!Secrets.on("combo")) {
            this.comboT = maxOf(0.0, (this.comboT - dt))
        }
        if ((this.comboT == 0.0)) {
            this.combo = 0.0
        }
        if (Secrets.on("fever")) {
            this.fever = this.feverTime
        }
        if ((this.fever > 0.0)) {
            this.fever -= dt
            this.heat = (100.0 * maxOf(0.0, (this.fever / this.feverTime)))
            if ((random() < (dt * 10.0))) {
                FX.puff((random() * CONFIG.W), CONFIG.H, (CONFIG.COLORS.s("pink") + "88"), 1.0, 6.0, 220.0)
            }
        }
        if ((!this.rush && (((this.time <= CONFIG.RUSH.d("time")) || (this.twist == "night")) || Secrets.on("night")))) {
            this.rush = true
            Sfx.play("whoosh", null)
            FX.flash = 0.45
            FX.flashColor = Neon.B
            FX.float("NEON RUSH!", (CONFIG.W / 2.0), 215.0, Neon.P, 56.0, 2.0)
            FX.float("EVERYONE PAYS ${str(floor(((CONFIG.RUSH.d("pay") - 1.0) * 100.0) + 0.5))}% MORE", (CONFIG.W / 2.0), 262.0, "#ffffff", 24.0, 2.0)
        }
        if (this.rush) {
            this.night = minOf(1.0, (this.night + (dt / 1.2)))
        }
        if ((this.gull != null)) {
            this.gull!!.update(dt, this)
            if (this.gull!!.gone) {
                this.gull = (null as Gull?)
            }
        } else if (((!Secrets.on("nogull") && ((this.level >= CONFIG.GULL.d("fromLevel")) || (this.twist == "gulls"))) && (run { this.gullT -= dt; this.gullT } <= 0.0))) {
            val party: Boolean = (this.twist == "gulls")
            val p: Plate? = (pickOne((if (party) this.plates else this.plates.filter { _x, _y -> truthy(Gull.food((_x as Plate))) })) as Plate?)
            if (((!(p != null) || (this.time < 6.0)) || (!party && this.customers.some { _c, _ ->
                val c = (_c as Customer)
                (((c.reg!!["gull"] as Boolean?) == true) && (c.state != "leaving"))
            }))) {
                this.gullT = 2.0
            } else {
                this.gull = Gull(p!!)
                Sfx.play("gull", null)
                val _t466 = CONFIG.GULL.a("every")
                val a: Double = _t466.d(0)
                val b: Double = _t466.d(1)
                this.gullT = ((a + (random() * (b - a))) * (if (party) 0.15 else 1.0))
            }
        }
        this.spawnT -= dt
        val used: Arr = this.customers.filter { _c, _ ->
            val c = (_c as Customer)
            (c.state != "leaving")
        }.map { _c, _ ->
            val c = (_c as Customer)
            c.slot
        }.slice()
        if ((((this.spawnT <= 0.0) && (used.len < len(this.slotX))) && (this.time > 4.0))) {
            val free: Arr = this.slotX!!.map { _, _i ->
                val i = num(_i)
                i
            }.filter { _i, _ ->
                val i = num(_i)
                (!used.has(i) && !(this.customers.some { _c, _ ->
                    val c = (_c as Customer)
                    (c.slot == i)
                }))
            }
            if (truthy(free.len)) {
                val slot: Double? = (free[floor((random() * free.len))] as Double?)
                this.customers.push(Customer(slot, (this.slotX!![num(slot)] as Double?), this.makeOrder(), ((((CONFIG.patienceFor(this.level) * Daily.patience(this)) * this.diff.d("patience")) * num(((CONFIG.UPGRADES.o("patience")["mult"] as Arr?)!![Save.upg("patience")] as Double?))) * num((if (this.perks.has("calm")) (Boosts.item("calm")!!["patience"] as Double?) else 1.0)))))
                Sfx.play("door", (0.94 + (random() * 0.12)))
                Shift.arrive(this, (this.customers[(this.customers.len - 1.0)] as Customer?))
                Talk.arrive(this, (this.customers[(this.customers.len - 1.0)] as Customer?))
                val _t467 = CONFIG.SPAWN_DELAY
                val a: Double = _t467.d(0)
                val b: Double = _t467.d(1)
                this.spawnT = (((a + (random() * (b - a))) * Reviews.tier(null)!!.d("spawn")) * (if (Secrets.on("crowd")) 0.2 else 1.0))
            }
        }
        Shift.check(this)
        Missions.check(this)
        this.customers.forEach { _c, _ ->
            val c = (_c as Customer)
            c.update(dt, this)
        }
        this.customers = this.customers.filter { _c, _ ->
            val c = (_c as Customer)
            !c.gone
        }
        if ((this.time <= 0.0)) {
            this.time = 0.0
            this.over = true
        }
    }

    fun makeOrder(): Arr {
        val menu: Arr = this.menu
        val n: Double = (if (Secrets.on("small")) 1.0 else (if ((this.twist == "feast")) 3.0 else (1.0 + floor((random() * CONFIG.maxItemsFor(this.level))))))
        val custom: Boolean = CONFIG.customOrders()
        val pick: (Any?) -> Unit = { a_: Any? ->
            var a: Any? = a_
            at(a, floor((random() * len(a))))
        }
        return gen(n) f@{ _, _ ->
            val id: String? = (if ((random() < (if ((this.twist == "dry")) 1.0 else ((CONFIG.shop()["foodShare"] as Double?) ?: 0.66)))) (menu[0] as String?) else "soda")
            if (!custom) {
                return@f id
            }
            if ((same(id, CONFIG.shop()["main"]) && truthy(len(CONFIG.TOPPINGS)))) {
                var tops: Arr = (CONFIG.TOPPINGS as Arr).filter { _, _ -> (random() < 0.5) }
                if (!truthy(tops.len)) {
                    tops = arr((pickOne((CONFIG.TOPPINGS as Arr)) as String?))
                }
                return@f obj("id" to id, "tops" to tops)
            }
            if ((id == "soda")) {
                return@f obj("id" to id!!, "flavor" to (pickOne(CONFIG.flavorList()) as String?))
            }
            return@f id
        }
    }

    override fun tap(x: Any?, y: Double?, id_: Any?): Boolean? {
        val id: Any? = id_ ?: 0.0
        if (((this.gull != null) && this.gull!!.hit(x, y))) {
            this.gull!!.shoo(this)
            return null
        }
        if (((Talk.tap(this, x, y) || Secrets.tapThing(this, x, y)) || Eggs.tap(this, x, y))) {
            return null
        }
        for (_o in this.hands) {
            val o = (_o as Obj?)
            if (same(o!!["id"], id)) {
                o!!["back"] = (o!!.d("back")).let { _t468 -> if (truthy(_t468)) _t468 else 0.01 }
            }
        }
        for (_o in this.hands) {
            val o = (_o as Obj?)
            if (((truthy(o!!.d("back")) && (o!!.s("from") != "bin")) && !this.gone(o))) {
                putAny(this.held(o), "grab", false)
            }
        }
        this.hands = this.hands.filter { _o, _ ->
            val o = (_o as Obj?)
            !(truthy(o!!.d("back")))
        }
        val h: Obj? = this.grabAt(x, y)
        if ((h != null)) {
            h!!["id"] = id
            h!!["x"] = x
            h!!["sx"] = h!!["x"]
            h!!["y"] = y
            h!!["sy"] = (h!!["y"] as Double?)
            if ((h!!.s("from") != "bin")) {
                putAny(this.held(h!!), "grab", true)
            }
            this.hands.push(h!!)
            Sfx.play("tap", null)
            return null
        }
        for (_s in this.stations) {
            val s = (_s as Entity)
            val d: Obj? = s.def
            if (((((!(s.active == true) && (num(x) > num(d!!["x"]))) && (num(x) < num(plus(d!!["x"], d!!["w"])))) && (num(y) > num((d!!["y"] as Double?)))) && (num(y) < (num((d!!["y"] as Double?)) + num((d!!["h"] as Double?)))))) {
                this.nope(s)
                return null
            }
            if (((s.active == true) && (s.tap(x, y, this) == true))) {
                return null
            }
        }
        return null
    }

    fun hand(from: String, box: Any?, i: Double, item: Any?, opts: Obj?, hx: Any?, hy: Double?): Obj {
        return obj("id" to 0.0, "from" to from, "box" to box, "i" to i, "item" to item, "opts" to opts, "hx" to hx, "hy" to hy, "sx" to hx, "sy" to hy, "x" to hx, "y" to hy, "far" to 0.0, "back" to 0.0)
    }

    fun grabAt(x: Any?, y: Double?): Obj? {
        for (_r in this.racks) {
            val r = (_r as Rack)
            val i: Double = r.spotAt(x, y)
            if (((i >= 0.0) && !((((at(r.cups, i) as Obj?)!!["grab"] as Boolean?) == true)))) {
                return this.hand("rack", r, i, r.item, (at(r.cups, i) as Obj?), (r.spots[i] as Obj?)!!["x"], ((r.spots[i] as Obj?)!!["y"] as Double?))
            }
        }
        val W: Warmer = this.warmer
        val k: Double = W.spotAt(x, y)
        if ((((k >= 0.0) && !(((W.items!![k] as Obj?)!!["grab"] as Boolean?) == true)) && (((W.items!![k] as Obj?)!!["state"] as String?) != "reheating"))) {
            return this.hand("warmer", W, k, (W.items!![k] as Obj?)!!["item"], ((W.items!![k] as Obj?)!!["opts"] as Obj?), (W.spots[k] as Obj?)!!["x"], ((W.spots[k] as Obj?)!!["y"] as Double?))
        }
        for (_p in this.plates) {
            val p = (_p as Plate)
            if ((((p.dish != null) && !((p.dish!!["grab"] as Boolean?) == true)) && p.hit(x, y))) {
                return this.hand("plate", p, 0.0, p.dish!!["id"], p.dish!!, p.x, p.y)
            }
        }
        for (_s in this.stations) {
            val s = (_s as Entity)
            if (!(s.active == true)) {
                continue
            }
            if ((s.def!!.s("kind") == "cook")) {
                val q: Any? = s.nearest(x, y)
                if (((truthy(q) && ((prop(q, "state") as String?) == "done")) && !((prop(q, "grab") as Boolean?) == true))) {
                    return this.hand("slot", q, 0.0, s.def!!["produces"], obj("flavor" to (prop(q, "flavor") as String?), "crispy" to (prop(q, "crispy") == true)), prop(q, "x"), (prop(q, "y") as Double?))
                }
            }
            if ((s.def!!.s("kind") == "source")) {
                val b: Obj? = s.binAt(x, y)
                if ((b != null)) {
                    return this.hand("bin", s, 0.0, b!!.s("id"), obj(), (num(b!!["x"]) + (num(b!!["w"]) / 2.0)), (num((b!!["y"] as Double?)) + (num((b!!["h"] as Double?)) / 2.0)))
                }
            }
        }
        return (null as Obj?)
    }

    fun held(h: Obj?): Any? {
        if ((h!!.s("from") == "plate")) {
            return (prop(h!!["box"], "dish") as Obj?)
        }
        if ((h!!.s("from") == "rack")) {
            return (at(prop(h!!["box"], "cups"), h!!.d("i")) as Obj?)
        }
        if ((h!!.s("from") == "warmer")) {
            return ((prop(h!!["box"], "items") as Arr?)!![h!!.d("i")] as Obj?)
        }
        return h!!["box"]
    }

    fun gone(h: Obj?): Boolean {
        if ((h!!.s("from") == "bin")) {
            return false
        }
        val q: Any? = this.held(h)
        return ((!truthy(q) || !((prop(q, "grab") as Boolean?) == true)) || ((h!!.s("from") == "slot") && ((prop(q, "state") as String?) != "done")))
    }

    fun spec(h: Obj?): Obj? {
        if (((h!!.s("from") == "plate") || (h!!.s("from") == "rack"))) {
            return (h!!["opts"] as Obj?)
        }
        val tops: Arr? = (if ((CONFIG.customOrders() && same(h!!["item"], CONFIG.shop()["main"]))) arr() else (null as Arr?))
        if ((h!!.s("from") == "warmer")) {
            return merged((h!!["opts"] as Obj?), obj("tops" to tops, "age" to 0.0, "kept" to true, "again" to !(!(((((prop(h!!["box"], "items") as Arr?)!![h!!.d("i")] as Obj?)!!["reheated"] as Boolean?) == true)))))
        }
        return merged((h!!["opts"] as Obj?), obj("tops" to tops, "age" to 0.0, "kept" to false, "again" to false))
    }

    fun targets(h: Obj?): Arr {
        val out: Arr = arr()
        val top: Boolean = (CONFIG.TOPPINGS as Arr).has(h!!["item"])
        val part: Boolean = (top || same(h!!["item"], "bun"))
        val state: String? = (if ((h!!.s("from") == "warmer")) (((prop(h!!["box"], "items") as Arr?)!![h!!.d("i")] as Obj?)!!["state"] as String?) else "hot")
        val add: (String, Entity?, Arr) -> Unit = { kind_: String, at_: Entity?, r_: Arr ->
            var kind: String = kind_
            var at: Entity? = at_
            var r: Arr = r_
            out.push(obj("kind" to kind, "at" to at, "r" to r))
        }
        if ((state == "hot")) {
            if (((!part && !same(h!!["item"], "patty")) && !(((h!!.s("from") == "plate") && !((prop(h!!["box"], "ready") as Boolean?) == true))))) {
                val spec: Obj? = this.spec(h)
                for (_c in this.customers) {
                    val c = (_c as Customer)
                    if (c.wants(h!!["item"], spec)) {
                        add("customer", c, this.custRect(c))
                    }
                }
            }
            if (((h!!.s("from") != "plate") && !same(h!!["item"], "soda"))) {
                for (_p in this.plates) {
                    val p = (_p as Plate)
                    if (p.takes(h!!["item"])) {
                        add("plate", p, arr(((num(p.x) - p.halfW) + 3.0), (num(p.y) - 44.0), ((p.halfW * 2.0) - 6.0), 88.0))
                    }
                }
            }
        }
        if ((h!!.s("from") == "slot")) {
            val rack: Rack? = (this.racks.find { _r, _ ->
                val r = (_r as Rack)
                same(r.item, h!!["item"])
            } as Rack?)
            if ((rack != null)) {
                if ((rack!!.cups as Arr).has(null)) {
                    add("rack", rack!!, arr(rack!!.x, rack!!.y, rack!!.w, rack!!.h))
                }
            } else if (this.warmer.items!!.has(null)) {
                add("warmer", this.warmer, arr(this.warmer.x, (num(this.warmer.y) - 20.0), this.warmer.w, (num(this.warmer.h) + 20.0)))
            }
        }
        if (!part) {
            val T: Entity? = (this.stations.find { _s, _ ->
                val s = (_s as Entity)
                (s.def!!.s("kind") == "trash")
            } as Entity?)
            add("trash", T, arr((T!!.def)!!["x"], ((T!!.def)!!["y"] as Double?), (T!!.def)!!["w"], ((T!!.def)!!["h"] as Double?)))
        }
        return out
    }

    fun custRect(c: Customer): Arr {
        val w: Double = (128.0 * CONFIG.folkZoom())
        return arr((num(c.x) - (w / 2.0)), 58.0, w, 194.0)
    }

    fun targetAt(h: Obj?, x: Any?, y: Double?): Obj? {
        var best: Obj? = (null as Obj?)
        var near: Double = 1000000000.0
        for (_q in this.targets(h)) {
            val q = (_q as Obj)
            val _t469 = q.a("r")
            val a: Any? = _t469[0]
            val b: Double? = (_t469[1] as Double?)
            val w: Any? = _t469[2]
            val k: Double? = (_t469[3] as Double?)
            val m: Double = 16.0
            if (((((num(x) < (num(a) - m)) || (num(x) > num(plus(plus(a, w), m)))) || (num(y) < (num(b) - m))) || (num(y) > ((num(b) + num(k)) + m)))) {
                continue
            }
            val d: Double = (hypot(((num(x) - num(a)) - (num(w) / 2.0)), ((num(y) - num(b)) - (num(k) / 2.0))) / num(plus(w, k)))
            if ((d < near)) {
                near = d
                best = q
            }
        }
        return best
    }

    fun moveHand(x: Double, y: Double?, id: Double) {
        val h: Obj? = (this.hands.find { _q, _ ->
            val q = (_q as Obj?)
            (same(q!!["id"], id) && !(truthy(q!!.d("back"))))
        } as Obj?)
        if (!(h != null)) {
            return
        }
        h!!["x"] = x
        h!!["y"] = y
        h!!["far"] = maxOf(h!!.d("far"), hypot((x - num(h!!["sx"])), (num(y) - num((h!!["sy"] as Double?)))))
    }

    fun letGo(x: Double?, y: Double?, id: Double) {
        val h: Obj? = (this.hands.find { _q, _ ->
            val q = (_q as Obj?)
            (same(q!!["id"], id) && !(truthy(q!!.d("back"))))
        } as Obj?)
        if (!(h != null)) {
            return
        }
        if (((x == null) || this.gone(h!!))) {
            h!!["back"] = 0.01
            return
        }
        this.moveHand(num(x), y, id)
        val tapped: Boolean = (h!!.d("far") < 16.0)
        val q: Obj? = (if (tapped) (null as Obj?) else this.targetAt(h!!, num(x), y))
        if ((q != null)) {
            this.hands = this.hands.filter { _o, _ ->
                val o = (_o as Obj?)
                (o != h!!)
            }
            this.drop(h!!, q!!)
            return
        }
        h!!["back"] = 0.01
        if ((((h!!.s("from") == "warmer") && tapped) && ((((prop(h!!["box"], "items") as Arr?)!![h!!.d("i")] as Obj?)!!["state"] as String?) == "cold"))) {
            (h!!["box"] as Entity).reheat(h!!.d("i"))
            Sfx.play((if (truthy(CONFIG.coldBox())) "cold" else "sizzle"), null)
            return
        }
        Sfx.play("nope", null)
        val word: String = this.whyNot(h!!, num(x), y)
        if (truthy(word)) {
            FX.float(word, maxOf(110.0, minOf((CONFIG.W - 110.0), num(x))), (if ((num(y) < 262.0)) 212.0 else (num(y) - 40.0)), "#ff5a4a", 20.0)
        }
    }

    fun whyNot(h: Obj, x: Double, y: Double?): String {
        if ((h.d("far") < 16.0)) {
            return "DRAG IT!"
        }
        val c: Customer? = (this.customers.find { _q, _ ->
            val q = (_q as Customer)
            (((q.state == "waiting") && (abs((x - num(q.x))) < 80.0)) && (num(y) < 262.0))
        } as Customer?)
        val state: String? = (if ((h.s("from") == "warmer")) (((prop(h["box"], "items") as Arr?)!![h.d("i")] as Obj?)!!["state"] as String?) else "hot")
        if ((state == "ruined")) {
            return "THROW IT AWAY!"
        }
        if ((state == "cold")) {
            return "${CONFIG.reheatWord()} IT FIRST!"
        }
        if (same(h["item"], "patty")) {
            return "NEEDS A BUN!"
        }
        if (!(c != null)) {
            return ""
        }
        c!!.no = 0.7
        c!!.wordT = 0.0
        if (((CONFIG.TOPPINGS as Arr).has(h["item"]) || same(h["item"], "bun"))) {
            return "PUT IT ON A PLATE!"
        }
        if ((same(h["item"], "soda") && (c!!.order)!!.some { _o, _ ->
            val o = (_o as Obj)
            (!((o["done"] as Boolean?) == true) && same(o["id"], "soda"))
        })) {
            return "WRONG DRINK!"
        }
        return (if ((c!!.order)!!.some { _o, _ ->
            val o = (_o as Obj)
            ((!((o["done"] as Boolean?) == true) && same(o["id"], h["item"])) && ((o["tops"] as Arr?) != null))
        }) "CHECK THE TOPPINGS!" else "NOT MY ORDER!")
    }

    fun drop(h: Obj?, q: Obj) {
        val spec: Obj? = this.spec(h)
        if ((q.s("kind") == "plate")) {
            (q["at"] as Entity?)!!.accept(h!!["item"], spec)
            Sfx.play((if ((CONFIG.TOPPINGS as Arr).has(h!!["item"])) "squish" else "place"), null)
        }
        if ((q.s("kind") == "rack")) {
            (q["at"] as Entity?)!!.accept((h!!["opts"] as Obj?), null)
            Sfx.play("place", null)
        }
        if ((q.s("kind") == "warmer")) {
            (q["at"] as Entity?)!!.add(h!!["item"], (h!!["opts"] as Obj?))
            Sfx.play("place", null)
        }
        if ((q.s("kind") == "trash")) {
            this.trashFly((num(((q["at"] as Entity?)!!.def)!!["x"]) + (num(((q["at"] as Entity?)!!.def)!!["w"]) / 2.0)), (num((((q["at"] as Entity?)!!.def)!!["y"] as Double?)) + 40.0))
        }
        if ((h!!.s("from") == "slot")) {
            (h!!["box"] as Entity).empty()
        }
        if ((h!!.s("from") == "plate")) {
            (h!!["box"] as Entity).dish = (null as Obj?)
        }
        if ((h!!.s("from") == "rack")) {
            (prop(h!!["box"], "cups") as Arr)[h!!.d("i")] = (null as Obj?)
        }
        if ((h!!.s("from") == "warmer")) {
            (prop(h!!["box"], "items") as Arr?)!![h!!.d("i")] = (null as Obj?)
        }
        if ((q.s("kind") == "customer")) {
            (q["at"] as Entity?)!!.give(h!!["item"], spec)
            Sfx.play("place", null)
            if (((q["at"] as Entity?)!!.complete == true)) {
                this.pay((q["at"] as Entity?), !(!(((h!!["opts"] as Obj?)!!["crispy"] as Boolean?) == true)))
            }
        }
    }

    fun tickHands(dt: Double) {
        val T: Entity? = (this.stations.find { _s, _ ->
            val s = (_s as Entity)
            (s.def!!.s("kind") == "trash")
        } as Entity?)
        for (_h in this.hands) {
            val h = (_h as Obj?)
            if (truthy(h!!.d("back"))) {
                h!!["back"] = h!!.d("back") + (dt * 6.0)
            } else if ((((((h!!.s("from") != "bin") && (num(h!!["x"]) > num((T!!.def)!!["x"]))) && (num(h!!["x"]) < num(plus((T!!.def)!!["x"], (T!!.def)!!["w"])))) && (num((h!!["y"] as Double?)) > num(((T!!.def)!!["y"] as Double?)))) && (num((h!!["y"] as Double?)) < (num(((T!!.def)!!["y"] as Double?)) + num(((T!!.def)!!["h"] as Double?)))))) {
                T!!.lid = 1.0
            }
            if ((((h!!.d("back") >= 1.0) && !this.gone(h)) && (h!!.s("from") != "bin"))) {
                putAny(this.held(h), "grab", false)
            }
        }
        this.hands = this.hands.filter { _h, _ ->
            val h = (_h as Obj?)
            ((h!!.d("back") < 1.0) && !this.gone(h))
        }
    }

    fun dropAll() {
        for (_h in this.hands) {
            val h = (_h as Obj?)
            if (((h!!.s("from") != "bin") && !this.gone(h))) {
                putAny(this.held(h), "grab", false)
            }
        }
        this.hands = arr()
        this.trips = arr()
    }

    fun tickChef(dt: Double) {
        val fast: Boolean = Secrets.on("chef")
        val lvl: Double = Save.upg("chef")
        if ((((Save.locked || this.over) || (this.introT > 0.0)) || (!fast && !truthy(lvl)))) {
            return
        }
        val every: Double? = (if (fast) 0.1 else ((CONFIG.UPGRADES.o("chef")["every"] as Arr?)!![lvl] as Double?))
        this.chefT = (minOf(num(this.chefT), num(every)) - dt)
        var empty: Any? = null
        var food: Boolean = false
        for (_s in this.stations) {
            val s = (_s as Entity)
            if ((!(s.active == true) || (s.def!!.s("kind") != "cook"))) {
                continue
            }
            for (_q in s.slots!!) {
                val q = _q
                if (((prop(q, "grab") as Boolean?) == true)) {
                    continue
                }
                if ((fast || (prop(q, "byChef") == true))) {
                    if (((prop(q, "stirShown") == true) || (prop(q, "shakeShown") == true))) {
                        (q as CookSlot).tap(this, null, null)
                    } else if ((((prop(q, "state") as String?) == "flip") && (fast || (num(prop(q, "flipT")) < (num(s.def!!["flipWindow"]) - 1.0))))) {
                        (q as CookSlot).tap(this, null, null)
                    } else if ((fast && ((prop(q, "state") as String?) == "burnt"))) {
                        (q as CookSlot).tap(this, null, null)
                    } else if (((((prop(q, "state") as String?) == "done") && (s.def!!.s("id") != "drinks")) && (fast || (prop(q, "warn") == true)))) {
                        if (this.deliverToPlate(s.def!!["produces"], obj("flavor" to (prop(q, "flavor") as String?), "crispy" to (prop(q, "crispy") == true)))) {
                            (q as CookSlot).empty()
                        }
                    }
                }
                val eats: Boolean = (s.def!!.s("id") != "drinks")
                if (((((prop(q, "state") as String?) == "empty") && (!truthy(empty) || (eats && !food))) && (this.wanted(s.def!!["produces"], (prop(q, "flavor") as String?)) > 0.0))) {
                    empty = q
                    food = eats
                }
            }
        }
        if (((num(this.chefT) > 0.0) || !truthy(empty))) {
            return
        }
        this.chefT = every
        (empty as CookSlot).start(true)
    }

    fun wanted(item: Any?, flavor: String?): Double {
        val id: Any? = (if (same(item, "patty")) "burger" else item)
        val alike: (Obj) -> Boolean = { o_: Obj ->
            var o: Obj = o_
            (((!truthy(flavor) || !(o != null)) || !(truthy((o["flavor"] as String?)))) || ((o["flavor"] as String?)!! == flavor!!))
        }
        var n: Double = 0.0
        for (_c in this.customers) {
            val c = (_c as Customer)
            if (((c.state == "waiting") || (c.state == "walkin"))) {
                for (_o in c.order!!) {
                    val o = (_o as Obj)
                    if (((same(o["id"], id) && !((o["done"] as Boolean?) == true)) && alike(o))) {
                        n += 1.0
                    }
                }
            }
        }
        for (_s in this.stations) {
            val s = (_s as Entity)
            if ((((s.active == true) && (s.def!!.s("kind") == "cook")) && same(s.def!!["produces"], item))) {
                for (_q in s.slots!!) {
                    val q = _q
                    if (((((prop(q, "state") as String?) != "empty") && ((prop(q, "state") as String?) != "burnt")) && (!truthy(flavor) || ((prop(q, "flavor") as String?) == flavor!!)))) {
                        n -= 1.0
                    }
                }
            }
        }
        for (_p in this.plates) {
            val p = (_p as Plate)
            if (((p.ready == true) && same(p.dish!!["id"], id))) {
                n -= 1.0
            }
        }
        for (_r in this.racks) {
            val r = (_r as Rack)
            if (same(r.item, item)) {
                for (_c in (r.cups as Arr)) {
                    val c = (_c as Obj?)
                    if (((c != null) && alike(c!!))) {
                        n -= 1.0
                    }
                }
            }
        }
        for (_e in this.warmer.items!!) {
            val e = (_e as Obj?)
            if ((((e != null) && same(e!!["item"], item)) && ((e!!["state"] as String?) != "ruined"))) {
                n -= 1.0
            }
        }
        return n
    }

    fun tickServer(dt: Double) {
        val fast: Boolean = Secrets.on("server")
        val lvl: Double = Save.upg("server")
        for (_s in this.trips) {
            val s = (_s as Obj)
            if ((!(this.hands.has((s["load"] as Obj?))) || truthy((s["load"] as Obj?)!!.d("back")))) {
                s["t"] = 9.0
                continue
            }
            s["t"] = s.d("t") + (dt / (if (fast) 0.16 else 1.1))
            val _t470 = s.o("aim").a("r")
            val x: Any? = _t470[0]
            val y: Double? = (_t470[1] as Double?)
            val w: Any? = _t470[2]
            val k: Double? = (_t470[3] as Double?)
            val e: Double = minOf(1.0, s.d("t"))
            val p: Double = ((e * e) * (3.0 - (2.0 * e)))
            (s["load"] as Obj?)!!["x"] = (num((s["load"] as Obj?)!!["hx"]) + (((num(x) + (num(w) / 2.0)) - num((s["load"] as Obj?)!!["hx"])) * p))
            (s["load"] as Obj?)!!["y"] = (num(((s["load"] as Obj?)!!["hy"] as Double?)) + (((num(y) + (num(k) / 2.0)) - num(((s["load"] as Obj?)!!["hy"] as Double?))) * p))
            if ((s.d("t") < 1.0)) {
                continue
            }
            s["t"] = 9.0
            val q: Obj? = (this.targets((s["load"] as Obj?)).find { _o, _ ->
                val o = (_o as Obj)
                ((o.s("kind") == s.o("aim").s("kind")) && ((o["at"] as Entity?) == (s.o("aim")["at"] as Entity?)))
            } as Obj?)
            if ((q != null)) {
                this.hands = this.hands.filter { _o, _ ->
                    val o = (_o as Obj?)
                    (o != (s["load"] as Obj?))
                }
                this.drop((s["load"] as Obj?), q!!)
            } else {
                (s["load"] as Obj?)!!["back"] = 0.01
            }
        }
        this.trips = this.trips.filter { _s, _ ->
            val s = (_s as Obj)
            (s.d("t") < 9.0)
        }
        if ((((Save.locked || this.over) || (this.introT > 0.0)) || (!fast && !truthy(lvl)))) {
            return
        }
        this.serverT = (minOf(num(this.serverT), num((if (fast) 0.05 else ((CONFIG.UPGRADES.o("server")["every"] as Arr?)!![lvl] as Double?)))) - dt)
        if (((num(this.serverT) > 0.0) || (this.trips.len >= (if (fast) 6.0 else 1.0)))) {
            return
        }
        val job: Obj? = this.serverJob(fast)
        if (!(job != null)) {
            return
        }
        this.serverT = (if (fast) 0.05 else ((CONFIG.UPGRADES.o("server")["every"] as Arr?)!![lvl] as Double?))
        (job!!["load"] as Obj?)!!["id"] = -1.0
        if (((job!!["load"] as Obj?)!!.s("from") != "bin")) {
            putAny(this.held((job!!["load"] as Obj?)), "grab", true)
        }
        this.hands.push((job!!["load"] as Obj?))
        this.trips.push(obj("load" to (job!!["load"] as Obj?), "aim" to job!!.o("aim"), "t" to 0.0))
    }

    fun serverFood(): Arr {
        val out: Arr = arr()
        for (_p in this.plates) {
            val p = (_p as Plate)
            if (((p.ready == true) && !((p.dish!!["grab"] as Boolean?) == true))) {
                out.push(this.hand("plate", p, 0.0, p.dish!!["id"], p.dish, p.x, p.y))
            }
        }
        for (_r in this.racks) {
            val r = (_r as Rack)
            (r.cups as Arr).forEach { _c, _i ->
                val c = (_c as Obj?)
                val i = num(_i)
                if (((c != null) && !((c!!["grab"] as Boolean?) == true))) {
                    out.push(this.hand("rack", r, i, r.item, c!!, (r.spots[i] as Obj?)!!["x"], ((r.spots[i] as Obj?)!!["y"] as Double?)))
                }
            }
        }
        val W: Warmer = this.warmer
        W.items!!.forEach { _e, _i ->
            val e = (_e as Obj?)
            val i = num(_i)
            if ((((e != null) && !((e!!["grab"] as Boolean?) == true)) && ((e!!["state"] as String?) == "hot"))) {
                out.push(this.hand("warmer", W, i, e!!["item"], (e!!["opts"] as Obj?), (W.spots[i] as Obj?)!!["x"], ((W.spots[i] as Obj?)!!["y"] as Double?)))
            }
        }
        for (_s in this.stations) {
            val s = (_s as Entity)
            if (((s.active == true) && (s.def!!.s("kind") == "cook"))) {
                for (_q in s.slots!!) {
                    val q = _q
                    if ((((prop(q, "state") as String?) == "done") && !((prop(q, "grab") as Boolean?) == true))) {
                        out.push(this.hand("slot", q, 0.0, s.def!!["produces"], obj("flavor" to (prop(q, "flavor") as String?), "crispy" to (prop(q, "crispy") == true)), prop(q, "x"), (prop(q, "y") as Double?)))
                    }
                }
            }
        }
        return out
    }

    fun serverJob(fast: Boolean): Obj? {
        val food: Arr = this.serverFood()
        val busy: (Entity) -> Boolean = { at_: Entity ->
            var at: Entity = at_
            this.trips.some { _s, _ ->
                val s = (_s as Obj)
                ((s.o("aim")["at"] as Entity?) == at)
            }
        }
        val people: Arr = this.customers.filter { _c, _ ->
            val c = (_c as Customer)
            (c.state == "waiting")
        }.sort { _a, _b ->
            val a = (_a as Customer)
            val b = (_b as Customer)
            (a.frac - b.frac)
        }
        for (_c in people) {
            val c = (_c as Customer)
            if (busy(c)) {
                continue
            }
            for (_h in food) {
                val h = (_h as Obj)
                val q: Obj? = (this.targets(h).find { _o, _ ->
                    val o = (_o as Obj)
                    ((o.s("kind") == "customer") && same((o["at"] as Entity?), c))
                } as Obj?)
                if ((q != null)) {
                    return obj("load" to h, "aim" to q!!)
                }
            }
        }
        if (!fast) {
            return (null as Obj?)
        }
        val main: Any? = CONFIG.shop()["main"]
        val onto: (Obj?, Plate) -> Obj? = f@{ h_: Obj?, p_: Plate ->
            var h: Obj? = h_
            var p: Plate = p_
            val q: Obj? = (if ((h != null)) (this.targets(h!!).find { _o, _ ->
                val o = (_o as Obj)
                ((o.s("kind") == "plate") && same((o["at"] as Entity?), p))
            } as Obj?) else null)
            return@f (if ((q != null)) obj("load" to h, "aim" to q!!) else (null as Obj?))
        }
        val orders: Arr = arr()
        for (_c in people) {
            val c = (_c as Customer)
            for (_o in c.order!!) {
                val o = (_o as Obj)
                if ((!((o["done"] as Boolean?) == true) && same(o["id"], main))) {
                    orders.push(o)
                }
            }
        }
        for (_p in this.plates) {
            val p = (_p as Plate)
            val d: Obj? = p.dish
            if ((!(d != null) || !same(d!!["id"], main))) {
                continue
            }
            val i: Double = orders.findIndex { _o, _ ->
                val o = (_o as Obj)
                (!((d!!["tops"] as Arr?) != null) || (((o["tops"] as Arr?) != null) && (d!!["tops"] as Arr?)!!.every { _k, _ ->
                    val k = _k
                    (o["tops"] as Arr?)!!.has(k)
                }))
            }
            if ((i < 0.0)) {
                continue
            }
            val o: Obj? = (orders[i] as Obj?)
            orders.splice(i, 1.0)
            if ((((d!!["grab"] as Boolean?) == true) || busy(p))) {
                continue
            }
            var h: Obj? = (null as Obj?)
            if (!(p.ready == true)) {
                h = (food.find { _f, _ ->
                    val f = (_f as Obj)
                    same(f["item"], "patty")
                } as Obj?)
            } else if (((d!!["tops"] as Arr?) != null)) {
                h = this.serverBin((o!!["tops"] as Arr?)!!.find { _k, _ ->
                    val k = _k
                    !((d!!["tops"] as Arr?)!!.has(k))
                })
            }
            val job: Obj? = onto(h, p)
            if ((job != null)) {
                return job!!
            }
        }
        val empty: Plate? = (this.plates.find { _p, _ ->
            val p = (_p as Plate)
            (!(p.dish != null) && !busy(p))
        } as Plate?)
        if ((!(empty != null) || (this.plates.filter { _p, _ ->
            val p = (_p as Plate)
            (!(p.dish != null) && busy(p))
        }.len >= orders.len))) {
            return (null as Obj?)
        }
        if (!same(main, "burger")) {
            return onto((food.find { _f, _ ->
                val f = (_f as Obj)
                (same(f["item"], main) && (f.s("from") != "plate"))
            } as Obj?), empty!!)
        }
        return (if (food.some { _f, _ ->
            val f = (_f as Obj)
            same(f["item"], "patty")
        }) onto(this.serverBin("bun"), empty!!) else (null as Obj?))
    }

    fun serverBin(id: Any?): Obj? {
        if (!truthy(id)) {
            return (null as Obj?)
        }
        for (_s in this.stations) {
            val s = (_s as Entity)
            if ((!(s.active == true) || (s.def!!.s("kind") != "source"))) {
                continue
            }
            val d: Obj? = s.def
            val b: Obj? = ((s.bins!!.find { _k, _ ->
                val k = (_k as Obj)
                same(k.s("id"), id)
            } as Obj?) ?: (if (same((d!!["gives"] as String?), id)) s.binAt((num(d!!["x"]) + 20.0), (num((d!!["y"] as Double?)) + 40.0)) else (null as Obj?)))
            if ((b != null)) {
                return this.hand("bin", s, 0.0, b!!.s("id"), obj(), (num(b!!["x"]) + (num(b!!["w"]) / 2.0)), (num((b!!["y"] as Double?)) + (num((b!!["h"] as Double?)) / 2.0)))
            }
        }
        return (null as Obj?)
    }

    fun drawHands(ctx: Ctx, t: Double, plain_: Boolean?) {
        val plain: Boolean = plain_ ?: false
        if (!plain) {
            for (_h in this.hands) {
                val h = (_h as Obj?)
                if (((truthy(h!!.d("back")) || (h!!.d("far") < 6.0)) || this.gone(h))) {
                    continue
                }
                val on: Obj? = this.targetAt(h, h!!["x"], (h!!["y"] as Double?))
                for (_q in this.targets(h)) {
                    val q = (_q as Obj)
                    val hit: Boolean? = (if ((on != null)) ((on!!["at"] as Entity?) == (q["at"] as Entity?)) else null)
                    val p: Double = (if ((hit == true)) 4.0 else (1.5 * sin((t * 7.0))))
                    val _t471 = CONFIG.liftRect(q.a("r"))
                    val x: Any? = _t471[0]
                    val y: Double = _t471.d(1)
                    val w: Any? = _t471[2]
                    val k: Double = _t471.d(3)
                    val col: String = (if ((q.s("kind") == "trash")) "#ff6a5a" else "#5dff6a")
                    ctx.save()
                    Art.rr(ctx, (num(x) - p), (y - p), plus(w, (p * 2.0)), (k + (p * 2.0)), 16.0)
                    ctx.globalAlpha = (if ((hit == true)) 0.24 else 0.12)
                    ctx.fillStyle = col
                    ctx.fill()
                    ctx.globalAlpha = (if ((hit == true)) 1.0 else 0.75)
                    ctx.lineWidth = (if ((hit == true)) 8.0 else 5.0)
                    ctx.strokeStyle = "rgba(60,25,5,.55)"
                    ctx.stroke()
                    ctx.lineWidth = (if ((hit == true)) 5.0 else 3.0)
                    ctx.strokeStyle = col
                    ctx.stroke()
                    ctx.restore()
                }
            }
        }
        for (_h in this.hands) {
            val h = (_h as Obj?)
            if (this.gone(h)) {
                continue
            }
            val k: Double = (if (truthy(h!!.d("back"))) (h!!.d("back") * h!!.d("back")) else 0.0)
            val x: Double = (num(h!!["x"]) + ((num(h!!["hx"]) - num(h!!["x"])) * k))
            val y: Double = ((num((h!!["y"] as Double?)) - (18.0 * (1.0 - k))) + ((num((h!!["hy"] as Double?)) - num((h!!["y"] as Double?))) * k))
            CONFIG.at2(ctx, x, y, { 
                if ((CONFIG.TOPPINGS as Arr).has(h!!["item"])) {
                    Sprites.Art_topping(ctx, h!!["item"], x, y, 1.7)
                } else if (same(h!!["item"], "soda")) {
                    Sprites.Art_food(ctx, "soda", x, (y - 12.0), 0.8, obj("flavor" to ((h!!["opts"] as Obj?)!!["flavor"] as String?)))
                } else if ((h!!.s("from") == "plate")) {
                    Sprites.Art_food(ctx, h!!["item"], x, y, 0.9, obj("patty" to (if (same(h!!["item"], "burger")) ((h!!["opts"] as Obj?)!!["patty"] as Boolean?) else (null as Boolean?)), "crispy" to ((h!!["opts"] as Obj?)!!["crispy"] as Boolean?), "tops" to ((h!!["opts"] as Obj?)!!["tops"] as Arr?)))
                } else {
                    Sprites.Art_food(ctx, h!!["item"], x, y, 0.9, obj("tops" to (if (CONFIG.customOrders()) arr() else (null as Arr?)), "cook" to 1.0, "burnt" to ((h!!.s("from") == "warmer") && ((((prop(h!!["box"], "items") as Arr?)!![h!!.d("i")] as Obj?)!!["state"] as String?) == "ruined"))))
                }
            })
        }
    }

    fun deliverToPlate(item: Any?, opts: Obj): Boolean {
        for (_p in this.plates) {
            val p = (_p as Plate)
            if ((p.accept(item, opts) == true)) {
                Sfx.play("place", null)
                return true
            }
        }
        if (this.warmer.items!!.has(null)) {
            this.warmer.add(item, opts)
            Sfx.play("place", null)
            FX.float((if (truthy(CONFIG.coldBox())) "KEPT COLD" else "KEPT WARM"), (num(this.warmer.x) + 70.0), (num(this.warmer.y) + 20.0), (if (truthy(CONFIG.coldBox())) "#2aa8f0" else "#ff9a1a"), 18.0)
            return true
        }
        return false
    }

    fun pay(c: Entity?, crispy: Boolean) {
        this.pay0(c, crispy)
        if (((this.hooks["pay"] as ((Entity?) -> Unit)?) != null)) {
            ((this.hooks["pay"] as ((Entity?) -> Unit)?)!!)(c)
        }
    }

    fun pay0(c: Entity?, crispy: Boolean) {
        if ((truthy(c!!.rude) && !(truthy(c!!.gone_)))) {
            Talk.refuse(this, c)
            return
        }
        val C: Obj = CONFIG.COLORS
        val valueUp: Double = Save.upg("value")
        var base: Any? = (c!!.order)!!.reduce(0.0) { _s, _o ->
            val s = _s
            val o = (_o as Obj)
            plus(plus(plus(s, prop(CONFIG.FOODS[str(o["id"])], "value")), valueUp), (if (((o["tops"] as Arr?) != null)) (o["tops"] as Arr?)!!.len else 0.0))
        }
        if (crispy) {
            base = plus(base, 1.0)
        }
        val r: Obj? = c!!.reg
        val quick: Boolean = (num(c!!.frac) > 0.6)
        var tip: Double = ((floor((num(c!!.frac) * 4.0) + 0.5) + (if ((num(c!!.frac) > 0.3)) Save.upg("tips") else 0.0)) + num(c!!.hearts))
        tip *= ((r!!["tip"] as Double?).let { _t472 -> if (truthy(_t472)) num(_t472) else 1.0 } * num((if (quick) (r!!["fast"] as Double?) else false).let { _t473 -> if (truthy(_t473)) _t473 else 1.0 }))
        if ((this.twist == "rich")) {
            tip *= 4.0
        }
        tip = (if (truthy(c!!.rude)) Talk.FEE else floor((tip * Reviews.tier(null)!!.d("tips")) + 0.5))
        if (!(truthy(c!!.rude))) {
            val said: Obj = (if (Secrets.on("reviews")) Reviews.judge(1.0, (if ((c!!.food == null)) (null as Double?) else 0.5), true, false) else Reviews.judge(c!!.frac, c!!.food, (this.combo > 0.0), this.stations.some { _s, _ ->
                val s = (_s as Entity)
                ((s.slots != null) && s.slots!!.some { _k, _ ->
                    val k = _k
                    ((prop(k, "state") as String?) == "burnt")
                })
            }))
            Reviews.add(this, c, (if ((c!!.critic == true)) Shift.judge(c, said.s("kind")) else said))
        }
        if ((this.fever > 0.0)) {
            tip *= 2.0
        }
        if (Secrets.on("tips")) {
            tip *= 3.0
        }
        if ((this.comboT > 0.0)) {
            this.combo += 1.0
        } else {
            this.combo = 0.0
        }
        if (truthy((r!!["combo"] as Double?))) {
            this.combo += num((r!!["combo"] as Double?))
        }
        this.comboT = CONFIG.COMBO_WINDOW
        if ((this.combo >= Secrets.COMBO)) {
            Secrets.clue("JACKPOT")
        }
        Boosts.use(this)
        val mult: Double = minOf(this.comboMax, (1.0 + (this.combo * this.comboStep)))
        this.bestMult = maxOf(this.bestMult, mult)
        val plain: Double = ((((((((num(plus(base, tip)) * mult) * (r!!["pay"] as Double?).let { _t477 -> if (truthy(_t477)) num(_t477) else 1.0 }) * (if (this.rush) (CONFIG.RUSH.d("pay") * (r!!["night"] as Double?).let { _t479 -> if (truthy(_t479)) num(_t479) else 1.0 }) else 1.0)) * num(Boosts.pay(this))) * Missions.pay()) * CONFIG.EARN) * num(((CONFIG.UPGRADES.o("pay")["mult"] as Arr?)!![Save.upg("pay")] as Double?))) * Styles.pay())
        val exact: Double = ((plain * CONFIG.diff().d("pay")) + this.crumbs)
        val total: Double = floor(exact + 0.5)
        this.crumbs = (exact - total)
        this.boost += (total - floor(plain + 0.5))
        val gift: Double? = (if (((c!!.critic == true) || truthy(c!!.rude))) 0.0 else Regulars.visit(c!!.who))
        if (truthy(gift)) {
            Save.data["coins"] = plus(Save.data["coins"], num(gift))
            Secrets.clue("CHILLOUT")
        }
        this.earned += total
        Save.data["coins"] = plus(Save.data["coins"], total)
        Save.write()
        this.served += 1.0
        Awards.add("served")
        Awards.add("earned", total)
        Missions.served(c)
        Awards.check(this)
        c!!.leave(true)
        Sfx.play("serve", (1.0 + (0.05 * minOf(8.0, this.combo))))
        later(150.0) { Sfx.play("coin", null) }
        FX.float("+${CONFIG.CURRENCY}${GUI.num2(total)}", c!!.x, 312.0, C.s("yellow"), 38.0)
        if ((tip > 0.0)) {
            FX.float("${(if (truthy(c!!.rude)) "extra" else "tip")} ${CONFIG.CURRENCY}${GUI.num2(maxOf(1.0, floor((tip * CONFIG.EARN) + 0.5)))}${(if ((this.fever > 0.0)) " x2" else "")}", c!!.x, 341.0, C.s("green"), 22.0)
        }
        if ((this.combo > 0.0)) {
            FX.float("COMBO x${fixed(mult, 2.0).replace(Regex("0\$"), "")}", (CONFIG.W / 2.0), 372.0, C.s("pink"), 32.0)
        }
        FX.coins(c!!.x, 200.0, 80.0, 27.0, (if ((num(Boosts.pay(this)) >= 2.0)) 14.0 else 6.0))
        if (truthy(gift)) {
            Sfx.play("win", null)
            FX.float("${r!!.s("name")} gives you ${CONFIG.CURRENCY}${str(num(gift))}!", (CONFIG.W / 2.0), 300.0, "#ffd23f", 30.0, 2.2)
            FX.float((if ((Regulars.hearts(c!!.who) == 3.0)) "Best friends with ${r!!.s("name")}!" else (if ((c!!.food == null)) "${r!!.s("name")} likes it here!" else "${r!!.s("name")} likes your food!")), (CONFIG.W / 2.0), 334.0, "#ff8ac0", 24.0, 2.2)
        }
        if ((this.fever <= 0.0)) {
            this.heat += ((CONFIG.HEAT_PER_SERVE + (if ((num(c!!.frac) > 0.5)) CONFIG.HEAT_FAST_BONUS else 0.0)) * (r!!["heat"] as Double?).let { _t480 -> if (truthy(_t480)) num(_t480) else 1.0 })
            if ((this.heat >= 100.0)) {
                this.heat = 100.0
                this.fever = this.feverTime
                this.fevers += 1.0
                Awards.add("fevers")
                Sfx.play("fever", null)
                FX.float("FEVER! DOUBLE TIPS", (CONFIG.W / 2.0), 200.0, C.s("pink"), 38.0)
                FX.flash = 0.4
                FX.flashColor = C.s("pink")
            }
        }
    }

    fun onBurn() {
        this.onBurn0()
        if (((this.hooks["onBurn"] as ((Entity?) -> Unit)?) != null)) {
            ((this.hooks["onBurn"] as ((Entity?) -> Unit)?)!!)((null as Entity?))
        }
    }

    fun onBurn0() {
        this.burnt += 1.0
        this.combo = 0.0
        this.comboT = 0.0
        if ((this.fever <= 0.0)) {
            this.heat = maxOf(0.0, (this.heat - CONFIG.HEAT_BURN_PENALTY))
        }
    }

    fun onBoilOver() {
        if ((this.fever <= 0.0)) {
            this.heat = maxOf(0.0, (this.heat - 10.0))
        }
    }

    fun onCustomerLeft(c: Customer) {
        this.onCustomerLeft0(c)
        if (((this.hooks["onCustomerLeft"] as ((Entity?) -> Unit)?) != null)) {
            ((this.hooks["onCustomerLeft"] as ((Entity?) -> Unit)?)!!)(c)
        }
    }

    fun onCustomerLeft0(c: Customer) {
        this.lost += 1.0
        Reviews.add(this, c, obj("stars" to 1.0, "kind" to "left"))
        this.combo = 0.0
        this.comboT = 0.0
        Sfx.play("angry", null)
        if ((this.fever <= 0.0)) {
            this.heat = maxOf(0.0, (this.heat - CONFIG.HEAT_LEAVE_PENALTY))
        }
    }

    fun nope(thing: Entity) {
        Sfx.play("nope", null)
        if ((thing is Plate)) {
            (thing as Plate).wiggle = 1.0
        }
    }

    fun trashFly(x: Any?, y: Double?) {
        val tr: Entity? = (this.stations.find { _s, _ ->
            val s = (_s as Entity)
            (s.def!!.s("kind") == "trash")
        } as Entity?)
        FX.puff(x, y, "#555", 4.0, 10.0, 30.0)
        tr!!.lid = 1.0
        Sfx.play("trash", null)
    }

    override fun draw(ctx: Ctx, t: Double, _p2: Game?) {
        val C: Obj = CONFIG.COLORS
        val W: Double = CONFIG.W
        val H: Double = CONFIG.H
        Sprites.Art_beach2(ctx, t, 258.0, (this.fever > 0.0))
        val tint: String? = (CONFIG.shop()["tint"] as String?)
        if ((truthy(tint) && !(({ _a0: String -> Sprites.img(_a0) } != null) && (Sprites.img("beach") != null)))) {
            ctx.fillStyle = tint!!
            ctx.fillRect(0.0, 0.0, W, 258.0)
        }
        val night: Double = this.night
        val dusk: Double = this.dusk
        Neon.sky(ctx, t, dusk, night)
        Eggs.drawBack(ctx, t, this)
        Secrets.drawThing(ctx, "bottle")
        Boosts.drawRain(ctx, t, this)
        val hang: Double = ((CONFIG.barEnd() - CONFIG.BAR) + (num((CONFIG.VIEW["y"] as Double?)) * 0.09))
        ctx.save()
        ctx.translate(0.0, hang)
        Shift.decor(ctx, t, night)
        ctx.restore()
        this.customers.forEach { _c, _ ->
            val c = (_c as Customer)
            CONFIG.at2(ctx, c.x, CONFIG.DESK, { c.draw(ctx, t, null) })
        }
        CONFIG.desk(ctx, { this.drawKitchen(ctx, t) })
        this.customers.forEach { _c, _ ->
            val c = (_c as Customer)
            CONFIG.at2(ctx, c.x, CONFIG.DESK, { c.drawName(ctx) })
        }
        CONFIG.desk(ctx, { 
            Shift.flies(ctx, t)
            Sprites.Art_lighting(ctx, (this.fever > 0.0))
            Neon.sunset(ctx, (dusk * (1.0 - night)))
            Neon.glow(ctx, t, night)
        })
        ctx.save()
        ctx.translate(0.0, hang)
        Neon.bulbs(ctx, t, night)
        ctx.restore()
        Secrets.drawThing(ctx, "star")
        Eggs.drawFront(ctx, t)
        if ((this.gull != null)) {
            CONFIG.at2(ctx, this.gull!!.x, this.gull!!.y, { this.gull!!.draw(ctx, t, null) })
        }
        this.drawHands(ctx, t, null)
        FX.draw(ctx)
        this.customers.forEach { _c, _ ->
            val c = (_c as Customer)
            CONFIG.at2(ctx, c.x, CONFIG.DESK, { c.drawSays(ctx) })
        }
        if ((this.fever > 0.0)) {
            ctx.save()
            ctx.lineWidth = 4.0
            ctx.strokeStyle = C.s("pink")
            ctx.shadowColor = C.s("pink")
            ctx.shadowBlur = (14.0 + (sin((t * 10.0)) * 6.0))
            ctx.strokeRect((2.0 - num(CONFIG.VIEW["x"])), (2.0 - num((CONFIG.VIEW["y"] as Double?))), ((W - 4.0) + (2.0 * num(CONFIG.VIEW["x"]))), ((H - 4.0) + (2.0 * num((CONFIG.VIEW["y"] as Double?)))))
            ctx.restore()
        }
    }

    fun drawKitchen(ctx: Ctx, t: Double) {
        Sprites.Art_counter(ctx, 258.0, 120.0)
        Sprites.Art_floor(ctx, 378.0)
        this.customers.forEach { _c, _ ->
            val c = (_c as Customer)
            Sprites.shadow(ctx, (num(c.x) + 16.0), 262.0, 50.0, 9.0, 0.3)
        }
        this.plates.forEach { _p, _ ->
            val p = (_p as Plate)
            p.draw(ctx, t, this)
        }
        this.racks.forEach { _r, _ ->
            val r = (_r as Rack)
            r.draw(ctx, t, this)
        }
        this.warmer.draw(ctx, t, this)
        this.stations.forEach { _s, _ ->
            val s = (_s as Entity)
            s.draw(ctx, t, this)
            if (!(s.active == true)) {
                val d: Obj? = s.def
                Art.panel(ctx, d!!["x"], (d!!["y"] as Double?), d!!["w"], (d!!["h"] as Double?), 18.0, "rgba(40,50,70,.72)", (null as String?))
                var unlock: Double = 2.0
                while (((unlock < 20.0) && !(CONFIG.menuFor(unlock).has((if (same(d!!["produces"], "patty")) "burger" else d!!["produces"]))))) {
                    unlock += 1.0
                }
                Sprites.Art_text(ctx, "LEVEL ${str(unlock)}", (num(d!!["x"]) + (num(d!!["w"]) / 2.0)), (num((d!!["y"] as Double?)) + (num((d!!["h"] as Double?)) / 2.0)), 20.0, "#ffffff70")
            }
        }
        Sprites.tag(ctx, CONFIG.keeper(), (num(this.warmer.x) + (num(this.warmer.w) / 2.0)), ((num(this.warmer.y) + num(this.warmer.h)) - 21.0), (if (truthy(CONFIG.coldBox())) "#2a9cf0" else "#ff7a1a"), true)
    }

    override fun put(name: String, v: Any?) { when (name) {
        "level" -> level = num(v)
        "shown" -> shown = (v as Double?)
        "earned" -> earned = num(v)
        "target" -> target = num(v)
        "time" -> time = num(v)
        "rush" -> rush = (v == true)
        "fever" -> fever = num(v)
        "heat" -> heat = num(v)
        "combo" -> combo = num(v)
        "comboT" -> comboT = num(v)
        "introT" -> introT = num(v)
        "challenge" -> challenge = (v as Obj?)
        "perks" -> perks = (v as Arr)
        "diff" -> diff = (v as Obj)
        "twist" -> twist = (v as String)
        "twistName" -> twistName = (v as String)
        "ratings" -> ratings = (v as Arr)
        "reviews" -> reviews = (v as Arr)
        "told" -> told = (v as Arr)
        "criticT" -> criticT = num(v)
        "fevers" -> fevers = num(v)
        "bestMult" -> bestMult = num(v)
        "twistPrize" -> twistPrize = num(v)
        "twistWon" -> twistWon = (v == true)
        "goldT" -> goldT = (v as Double?)
        "perksUsed" -> perksUsed = (v == true)
        "boost" -> boost = num(v)
        "rudeT" -> rudeT = num(v)
        "kicked" -> kicked = num(v)
        "dodged" -> dodged = num(v)
        "hooks" -> hooks = (v as Obj)
        "hands" -> hands = (v as Arr)
        "trips" -> trips = (v as Arr)
        "serverT" -> serverT = (v as Double?)
        "chefT" -> chefT = (v as Double?)
        "crumbs" -> crumbs = num(v)
        "served" -> served = num(v)
        "lost" -> lost = num(v)
        "burnt" -> burnt = num(v)
        "wasted" -> wasted = num(v)
        "menu" -> menu = (v as Arr)
        "stations" -> stations = (v as Arr)
        "plates" -> plates = (v as Arr)
        "racks" -> racks = (v as Arr)
        "warmer" -> warmer = (v as Warmer)
        "customers" -> customers = (v as Arr)
        "spawnT" -> spawnT = num(v)
        "over" -> over = (v == true)
        "night" -> night = num(v)
        "gull" -> gull = (v as Gull?)
        "stolen" -> stolen = num(v)
        "gullT" -> gullT = num(v)
        "slotX" -> slotX = (v as Arr?)
        "rep0" -> rep0 = num(v)
        else -> super.put(name, v) } }

    override fun prop(name: String): Any? = when (name) {
        "level" -> level
        "shown" -> shown
        "earned" -> earned
        "target" -> target
        "time" -> time
        "rush" -> rush
        "fever" -> fever
        "heat" -> heat
        "combo" -> combo
        "comboT" -> comboT
        "introT" -> introT
        "challenge" -> challenge
        "perks" -> perks
        "diff" -> diff
        "twist" -> twist
        "twistName" -> twistName
        "ratings" -> ratings
        "reviews" -> reviews
        "told" -> told
        "criticT" -> criticT
        "fevers" -> fevers
        "bestMult" -> bestMult
        "twistPrize" -> twistPrize
        "twistWon" -> twistWon
        "goldT" -> goldT
        "perksUsed" -> perksUsed
        "boost" -> boost
        "rudeT" -> rudeT
        "kicked" -> kicked
        "dodged" -> dodged
        "hooks" -> hooks
        "hands" -> hands
        "trips" -> trips
        "serverT" -> serverT
        "chefT" -> chefT
        "crumbs" -> crumbs
        "served" -> served
        "lost" -> lost
        "burnt" -> burnt
        "wasted" -> wasted
        "menu" -> menu
        "stations" -> stations
        "plates" -> plates
        "racks" -> racks
        "warmer" -> warmer
        "customers" -> customers
        "spawnT" -> spawnT
        "over" -> over
        "night" -> night
        "gull" -> gull
        "stolen" -> stolen
        "gullT" -> gullT
        "slotX" -> slotX
        "rep0" -> rep0
        "dusk" -> dusk
        "comboStep" -> comboStep
        "comboMax" -> comboMax
        "feverTime" -> feverTime
        "rating" -> rating
        else -> none("Game", name)
    }
}
