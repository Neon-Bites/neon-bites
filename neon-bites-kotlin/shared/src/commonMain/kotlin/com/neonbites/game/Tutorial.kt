// Made by tools/convert.js from the game code. Change the game there, not here.
@file:Suppress("ALL", "UNCHECKED_CAST")

package com.neonbites.game

import com.neonbites.engine.*
import kotlin.math.*

object Tutorial {
    var GIFT: Double = 0.0
    lateinit var TRIAL: Obj
    lateinit var MOVES: Arr
    var real: Obj? = null
    lateinit var phase: String
    var i: Double = 0.0
    var t: Double = 0.0
    var nudge: Double = 0.0
    var g: Game? = null
    var c: Customer? = null
    var steps: Arr? = null
    var count: Double? = null
    var queue: Arr? = null
    var next_: Double? = null
    var idle: Double? = null
    var tip: Obj? = null
    var say_: Obj? = null
    var result: Obj? = null
    var gift: Double? = null

    fun setup() {
        GIFT = 80.0
        TRIAL = obj("time" to 90.0, "target" to 30.0, "patience" to 45.0, "together" to 2.0, "orders" to arr(arr(1.0, arr(obj("id" to "hotdog", "tops" to arr("mustard")))), arr(2.0, arr(obj("id" to "soda", "flavor" to "orange"), obj("id" to "hotdog", "tops" to arr("ketchup")))), arr(5.0, arr(obj("id" to "hotdog", "tops" to arr("ketchup", "mustard")))), arr(10.0, arr(obj("id" to "hotdog", "tops" to arr("ketchup")), obj("id" to "soda", "flavor" to "cola")))))
        MOVES = arr(arr("talk", 2.2), arr("wave", 7.0), arr("point", 3.2), arr("tap", 6.5), arr("drag", 3.4), arr("wait", 3.0), arr("cheer", 8.0), arr("worry", 5.0))
        real = (null as Obj?)
        phase = "lesson"
        i = 0.0
        t = 0.0
        nudge = 0.0
    }

    fun isNew(): Boolean {
        val d: Obj = Save.data
        return ((((!((d["tut"] as Boolean?) == true) && (d.d("unlocked") == 1.0)) && (d.a("owned").len == 1.0)) && !(truthy(d["coins"]))) && !(truthy(d.o("stars").keys().len)))
    }

    fun start(onlyTrial: Boolean?) {
        val own: Obj = Save.data
        val practice: Obj = obj("coins" to 0.0, "unlocked" to 1.0, "stars" to obj(), "upg" to obj(), "shopUpg" to obj(), "difficulty" to "normal", "shop" to "hotdog", "owned" to arr("hotdog"), "prog" to obj(), "pals" to obj())
        val use: (Obj) -> Unit = { d_: Obj ->
            var d: Obj = d_
            Save.data = d
            Sprites.CONFIG_useShop((d["shop"] as String?))
        }
        use(practice)
        use(own)
        App.soon({ 
            Tutorial.real = own
            Save.locked = true
            Save.data = practice
            if ((onlyTrial == true)) {
                Tutorial.beginTrial()
            } else {
                Tutorial.begin()
            }
        }, null)
    }

    fun customer(g: Game?, who: Double, slot: Double, order: Arr, patience: Double): Customer {
        val c: Customer = Customer(slot, ((g!!.slotX)!![slot] as Double?), order, patience)
        c.look["who"] = who
        c.who = c.look["who"]
        c.reg = (Regulars.LIST[who] as Obj?)
        c.hearts = 0.0
        c.patience = patience
        c.maxPatience = c.patience
        g!!.customers.push(c)
        return c
    }

    fun begin() {
        val g: Game? = run { 
App.game = Game(1.0)
Tutorial.g = App.game
; Tutorial.g }
        g!!.introT = 0.0
        Tutorial.c = Tutorial.customer(g, 0.0, 0.0, arr(obj("id" to "hotdog", "tops" to arr("ketchup")), obj("id" to "soda", "flavor" to "cola")), 30.0)
        Tutorial.phase = "lesson"
        Tutorial.i = 0.0
        Tutorial.t = 0.0
        Tutorial.steps = Tutorial.script(g, Tutorial.c)
        App.go("tutorial")
    }

    fun parts(g: Game?): Obj {
        val drinks: Entity? = (g!!.stations.find { _s, _ ->
            val s = (_s as Entity)
            (s.def!!.s("id") == "drinks")
        } as Entity?)
        return obj("grill" to (g!!.stations[0] as Entity?)!!.slots, "pour" to drinks!!.slots, "rack" to (g!!.racks[0] as Rack?), "bins" to (g!!.stations.find { _s, _ ->
            val s = (_s as Entity)
            (s.bins != null)
        } as Entity?)!!.bins, "trash" to (g!!.stations.find { _s, _ ->
            val s = (_s as Entity)
            (s.def!!.s("kind") == "trash")
        } as Entity?)!!.def, "w" to g!!.warmer)
    }

    fun onSlot(s: Any?): Arr {
        return arr(((num(prop(s, "x")) - num(prop(s, "r"))) - 4.0), ((num((prop(s, "y") as Double?)) - num(prop(s, "r"))) - 2.0), ((num(prop(s, "r")) * 2.0) + 8.0), ((num(prop(s, "r")) * 2.0) + 4.0))
    }

    fun onRoll(s: Any?): Arr {
        return arr(((num(prop(s, "x")) - num(prop(s, "r"))) - 8.0), ((num((prop(s, "y") as Double?)) - num(prop(s, "r"))) - 26.0), ((num(prop(s, "r")) * 2.0) + 16.0), ((num(prop(s, "r")) * 2.0) + 28.0))
    }

    fun onPlate(p: Plate?): Arr {
        return arr((num(p!!.x) - 60.0), (num(p!!.y) - 46.0), 120.0, 92.0)
    }

    fun onBin(b: Obj?): Arr {
        return arr(b!!["x"], (num((b!!["y"] as Double?)) - 6.0), b!!["w"], (b!!["h"] as Double?))
    }

    fun onWho(c: Customer?): Arr {
        return arr((num(c!!.x) - 62.0), 60.0, 124.0, 188.0)
    }

    fun onTrash(d: Obj?): Arr {
        return arr(d!!["x"], (d!!["y"] as Double?), d!!["w"], (d!!["h"] as Double?))
    }

    fun onCup(r: Rack?, i: Double): Arr {
        return arr((num((r!!.spots[i] as Obj?)!!["x"]) - 27.0), (num(r!!.y) + 22.0), 54.0, 82.0)
    }

    fun script(g: Game?, c: Customer?): Arr {
        val P: Obj = Tutorial.parts(g)
        val slot: Any? = (P["grill"] as Arr?)!![1]
        val cup: Any? = ((P["pour"] as Arr?)!!.find { _s, _ ->
            val s = _s
            (!(truthy((prop(s, "flavor") as String?))) || ((prop(s, "flavor") as String?)!! == "cola"))
        }).let { _t311 -> if (truthy(_t311)) _t311 else (P["pour"] as Arr?)!![0] }
        val rack: Rack? = (P["rack"] as Rack?)
        val plate: Plate? = (g!!.plates[0] as Plate?)
        val w: Any? = P["w"]
        val bin: Obj? = ((P["bins"] as Arr?)!!.find { _b, _ ->
            val b = (_b as Obj)
            (b.s("id") == "ketchup")
        } as Obj?)
        val grill: () -> Arr = { Tutorial.onSlot(slot) }
        val pour: () -> Arr = { Tutorial.onSlot(cup) }
        return arr(obj("pose" to "wave", "text" to "Hi, I'm Chef Pip! I'll help you cook your first order. Then you can try it by yourself!"), obj("text" to "Here is Rosie. The bubble shows the order: a hot dog with ketchup, and a cola.", "at" to { arr((num(c!!.x) - 62.0), 62.0, 124.0, 68.0) }), obj("pose" to "worry", "text" to "This bar is Rosie's patience. If it runs out, Rosie leaves without paying!", "at" to { arr((num(c!!.x) - 48.0), 128.0, 96.0, 26.0) }), obj("text" to "Tap the grill to start cooking a hot dog.", "at" to grill, "tap" to true, "until" to { ((prop(slot, "state") as String?) != "empty") }), obj("pose" to "wait", "text" to "Sizzling! Wait for it...", "at" to grill, "run" to true, "until" to { ((prop(slot, "state") as String?) == "flip") }), obj("text" to "Now tap ROLL! If you wait too long, the food burns.", "at" to { Tutorial.onRoll(slot) }, "tap" to true, "until" to { ((prop(slot, "state") as String?) != "flip") }), obj("pose" to "wait", "text" to "Nearly done...", "at" to grill, "run" to true, "until" to { ((prop(slot, "state") as String?) == "done") }), obj("text" to "It is ready! Drag it onto a plate.", "at" to grill, "to" to { Tutorial.onPlate(plate) }, "until" to { !(!(plate!!.dish != null)) }), obj("text" to "Rosie wants ketchup. Drag the ketchup onto the hot dog.", "at" to { Tutorial.onBin(bin) }, "to" to { Tutorial.onPlate(plate) }, "until" to { (if ((plate!!.dish != null)) ((plate!!.dish)!!["tops"] as Arr?)!!.has("ketchup") else null) }), obj("text" to "Perfect! Now drag the hot dog to Rosie.", "at" to { Tutorial.onPlate(plate) }, "to" to { Tutorial.onWho(c) }, "until" to { !(plate!!.dish != null) }), obj("text" to "Now the cola. Tap the machine to pour one.", "at" to pour, "tap" to true, "until" to { ((prop(cup, "state") as String?) != "empty") }), obj("pose" to "wait", "text" to "Pouring...", "at" to pour, "run" to true, "until" to { ((prop(cup, "state") as String?) == "done") }), obj("text" to "Drag the full cup onto the drinks rack. Drinks can wait there.", "at" to pour, "to" to { arr(rack!!.x, rack!!.y, rack!!.w, rack!!.h) }, "until" to { (rack!!.cups as Arr).some { _x, _ -> truthy(_x) } }), obj("text" to "Now drag the cup to Rosie.", "at" to { Tutorial.onCup(rack, 0.0) }, "to" to { Tutorial.onWho(c) }, "until" to { !((rack!!.cups as Arr).some { _x, _ -> truthy(_x) }) }), obj("pose" to "cheer", "text" to "Rosie paid! Fill the shell bar before the clock runs out. More shells means more stars.", "at" to { arr(58.0, 6.0, 386.0, 44.0) }), obj("pose" to "talk", "text" to "Customers tell you what they think. Fast, hot food gets good reviews. A good name brings more customers and bigger tips!"), obj("text" to "Serve fast to fill the HEAT bar. When it is full, all tips are doubled for a while!", "at" to { arr(446.0, 6.0, 440.0, 44.0) }), obj("pose" to "drag", "text" to "Plates full? Drag food into the warmer. If it goes cold, tap REHEAT. That only works once!", "at" to { arr(prop(w, "x"), (num((prop(w, "y") as Double?)) - 22.0), prop(w, "w"), (num((prop(w, "h") as Double?)) + 24.0)) }), obj("pose" to "drag", "text" to "Made a mistake? Drag the food into the trash.", "at" to { arr((P["trash"] as Obj?)!!["x"], ((P["trash"] as Obj?)!!["y"] as Double?), (P["trash"] as Obj?)!!["w"], ((P["trash"] as Obj?)!!["h"] as Double?)) }))
    }

    fun step(): Obj? {
        return (Tutorial.steps!![Tutorial.i] as Obj?)
    }

    fun beginTrial() {
        val R: Obj = Tutorial.TRIAL
        val g: Game? = run { 
App.game = Game(1.0)
Tutorial.g = App.game
; Tutorial.g }
        g!!.introT = 0.0
        g!!.time = R.d("time")
        g!!.target = R.d("target")
        g!!.spawnT = 1000000000.0
        g!!.gullT = 1000000000.0
        Tutorial.phase = "ready"
        Tutorial.t = 0.0
        Tutorial.count = 3.0
        Tutorial.queue = R.a("orders").slice()
        Tutorial.next_ = 0.3
        Tutorial.idle = 0.0
        Tutorial.tip = (null as Obj?)
        Tutorial.say_ = (null as Obj?)
        val on: (String, (Entity?) -> Unit) -> Unit = { fn_: String, then_: (Entity?) -> Unit ->
            var fn: String = fn_
            var then: (Entity?) -> Unit = then_
            g!!.hooks[fn] = then
        }
        on("pay", { c_: Entity? ->
            var c: Entity? = c_
            Tutorial.say((pickOne(arr("${(c!!.reg)!!.s("name")} loved it!", "Great job!", "Yum! You are fast!")) as String?), "cheer")
        })
        on("onBurn", { _u0: Entity? -> Tutorial.say("Oh no, it burned! Tap it to clear it away.", "worry", 3.0) })
        on("onCustomerLeft", { _u0: Entity? -> Tutorial.say("That customer left. Never mind, keep going!", "worry", 3.0) })
        App.go("tutorial")
    }

    fun say(text: String?, pose: String = "talk", secs: Double = 2.2) {
        Tutorial.say_ = obj("text" to text, "pose" to pose, "secs" to secs)
    }

    fun updateTrial(dt: Double) {
        val g: Game? = Tutorial.g
        val R: Obj = Tutorial.TRIAL
        Tutorial.t += dt
        Tutorial.nudge = 0.0
        if ((Tutorial.phase == "ready")) {
            return
        }
        if ((Tutorial.phase == "count")) {
            val was: Double = ceil(num(Tutorial.count))
            Tutorial.count = num(Tutorial.count) - (dt * 1.25)
            if ((ceil(num(Tutorial.count)) < was)) {
                Sfx.play((if ((num(Tutorial.count) <= 0.0)) "win" else "ding"), null)
            }
            if ((num(Tutorial.count) <= 0.0)) {
                Tutorial.phase = "trial"
                FX.float("GO!", (CONFIG.W / 2.0), 230.0, "#ffe14d", 70.0, 1.2)
                Tutorial.say("Your turn! Look at the order and cook it.", "point", 3.5)
            }
            return
        }
        val rushed: Boolean = g!!.rush
        g!!.update(dt, null)
        if ((g!!.rush && !rushed)) {
            Tutorial.say("", "cheer", 2.2)
        }
        if (((Tutorial.say_ != null) && (num(run { Tutorial.say_!!["secs"] = Tutorial.say_!!.d("secs") - dt; (Tutorial.say_!!["secs"] as Double?) }) <= 0.0))) {
            Tutorial.say_ = (null as Obj?)
        }
        val here: Arr = g!!.customers.filter { _c, _ ->
            val c = (_c as Customer)
            (c.state != "leaving")
        }
        val room: Double = (if (truthy((g!!.served + g!!.lost))) R.d("together") else 1.0)
        if (((truthy(len(Tutorial.queue)) && (here.len < room)) && (num(run { Tutorial.next_ = num(Tutorial.next_) - dt; Tutorial.next_ }) <= 0.0))) {
            val slot: Double? = (arr(0.0, 1.0).find { _s, _ ->
                val s = num(_s)
                !(g!!.customers.some { _c, _ ->
                    val c = (_c as Customer)
                    (c.slot == s)
                })
            } as Double?)
            if ((slot != null)) {
                val _t312 = (Tutorial.queue!!.shift() as Arr?)!!
                val who: Double = _t312.d(0)
                val order: Arr = _t312.a(1)
                Tutorial.customer(g, who, num(slot), order, R.d("patience"))
                Tutorial.next_ = 1.4
            }
        }
        Tutorial.idle = num(Tutorial.idle) + dt
        val h: Obj? = Tutorial.hint()
        Tutorial.tip = (if ((((h != null) && !(truthy(g!!.hands.len))) && (num(Tutorial.idle) > (if (((h!!["now"] as Boolean?) == true)) 0.6 else 1.6)))) h!! else (null as Obj?))
        if ((g!!.over || (!(truthy(len(Tutorial.queue))) && !(truthy(g!!.customers.len))))) {
            Tutorial.end(true)
        }
    }

    fun hint(): Obj? {
        val g: Game? = Tutorial.g
        val P: Obj = Tutorial.parts(g)
        val all: Arr = g!!.customers.filter { _c, _ ->
            val c = (_c as Customer)
            (c.state == "waiting")
        }.sort { _a, _b ->
            val a = (_a as Customer)
            val b = (_b as Customer)
            (a.patience - b.patience)
        }.flatMap { _c, _ ->
            val c = (_c as Customer)
            c.order!!.filter { _o, _ ->
                val o = (_o as Obj)
                !((o["done"] as Boolean?) == true)
            }
        }
        val dogs: Arr = all.filter { _o, _ ->
            val o = (_o as Obj)
            same(o["id"], "hotdog")
        }
        val sodas: Arr = all.filter { _o, _ ->
            val o = (_o as Obj)
            same(o["id"], "soda")
        }
        val fits: (Plate) -> Boolean = { q_: Plate ->
            var q: Plate = q_
            dogs.some { _o, _ ->
                val o = (_o as Obj)
                Customer.fits(o, "hotdog", obj("tops" to (q.dish!!["tops"] as Arr?)))
            }
        }
        val h: (String, Arr, Arr?, Boolean?) -> Obj = { text_: String, at_: Arr, to_: Arr?, now_: Boolean? ->
            var text: String = text_
            var at: Arr = at_
            var to: Arr? = to_
            var now: Boolean? = now_
            obj("text" to text, "at" to at, "to" to to, "now" to now)
        }
        val who: (String, Obj?) -> Arr = { id_: String, spec_: Obj? ->
            var id: String = id_
            var spec: Obj? = spec_
            Tutorial.onWho((g!!.customers.find { _c, _ ->
                val c = (_c as Customer)
                c.wants(id, spec)
            } as Customer?))
        }
        var s: Any? = null
        if (truthy(run { s = (P["grill"] as Arr?)!!.find { _k, _ ->
    val k = _k
    ((prop(k, "state") as String?) == "flip")
}; s })) {
            return h("Quick, tap ROLL!", Tutorial.onRoll(s), (null as Arr?), true)
        }
        if (truthy(run { s = (P["grill"] as Arr?)!!.find { _k, _ ->
    val k = _k
    ((prop(k, "state") as String?) == "burnt")
}; s })) {
            return h("That one is burnt. Tap it to clear the grill.", Tutorial.onSlot(s), null, null)
        }
        for (_q in g!!.plates) {
            val q = (_q as Plate)
            if (((q.dish != null) && fits(q))) {
                return h("This one is ready. Drag it to the customer!", Tutorial.onPlate(q), who("hotdog", q.dish!!), null)
            }
        }
        for (_i in 0 until upTo(len((P["rack"] as Rack?)!!.cups))) {
            val i = _i.toDouble()
            if ((((at((P["rack"] as Rack?)!!.cups, i) as Obj?) != null) && sodas.some { _o, _ ->
                val o = (_o as Obj)
                ((o["flavor"] as String?) == ((at((P["rack"] as Rack?)!!.cups, i) as Obj?)!!["flavor"] as String?))
            })) {
                return h("Drag the drink to the customer.", Tutorial.onCup((P["rack"] as Rack?), i), who("soda", (at((P["rack"] as Rack?)!!.cups, i) as Obj?)), null)
            }
        }
        for (_q in g!!.plates) {
            val q = (_q as Plate)
            if ((q.dish != null)) {
                val o: Obj? = (dogs.find { _o, _ ->
                    val o = (_o as Obj)
                    (q.dish!!["tops"] as Arr?)!!.every { _z, _ ->
                        val z = _z
                        (o["tops"] as Arr?)!!.has(z)
                    }
                } as Obj?)
                val m: Any? = (if ((o != null)) (o!!["tops"] as Arr?)!!.find { _z, _ ->
                    val z = _z
                    !((q.dish!!["tops"] as Arr?)!!.has(z))
                } else null)
                if (truthy(m)) {
                    return h("This order needs ${str(m)}. Drag it onto the hot dog!", Tutorial.onBin(((P["bins"] as Arr?)!!.find { _b, _ ->
                        val b = (_b as Obj)
                        same(b.s("id"), m)
                    } as Obj?)), Tutorial.onPlate(q), null)
                }
            }
        }
        if ((truthy(run { s = (P["grill"] as Arr?)!!.find { _k, _ ->
    val k = _k
    ((prop(k, "state") as String?) == "done")
}; s }) && g!!.plates.some { _p, _ ->
            val p = (_p as Plate)
            !(p.dish != null)
        })) {
            return h("Cooked! Drag the hot dog onto a plate.", Tutorial.onSlot(s), Tutorial.onPlate((g!!.plates.find { _p, _ ->
                val p = (_p as Plate)
                !(p.dish != null)
            } as Plate?)), null)
        }
        if ((truthy(dogs.len) && g!!.plates.every { _p, _ ->
            val p = (_p as Plate)
            (p.dish != null)
        })) {
            return h("Those toppings are wrong. Drag it into the trash.", Tutorial.onPlate((g!!.plates[0] as Plate?)), Tutorial.onTrash((P["trash"] as Obj?)), null)
        }
        if (truthy(run { s = (P["pour"] as Arr?)!!.find { _k, _ ->
    val k = _k
    (((prop(k, "state") as String?) == "done") && sodas.some { _o, _ ->
        val o = (_o as Obj)
        ((o["flavor"] as String?) == (prop(k, "flavor") as String?))
    })
}; s })) {
            return h("The drink is ready. Drag it to the customer!", Tutorial.onSlot(s), who("soda", obj("flavor" to (prop(s, "flavor") as String?))), null)
        }
        val made: Double = ((P["grill"] as Arr?)!!.filter { _k, _ ->
            val k = _k
            ((prop(k, "state") as String?) != "empty")
        }.len + g!!.plates.filter { _p, _ ->
            val p = (_p as Plate)
            ((p.dish != null) && dogs.some { _o, _ ->
                val o = (_o as Obj)
                (p.dish!!["tops"] as Arr?)!!.every { _z, _ ->
                    val z = _z
                    (o["tops"] as Arr?)!!.has(z)
                }
            })
        }.len)
        if (((dogs.len > made) && truthy(run { s = (P["grill"] as Arr?)!!.find { _k, _ ->
    val k = _k
    ((prop(k, "state") as String?) == "empty")
}; s }))) {
            return h("Someone wants a hot dog. Tap the grill!", Tutorial.onSlot(s), null, null)
        }
        if (truthy(run { s = (P["pour"] as Arr?)!!.find { _k, _ ->
    val k = _k
    (((prop(k, "state") as String?) == "empty") && sodas.some { _o, _ ->
        val o = (_o as Obj)
        ((o["flavor"] as String?) == (prop(k, "flavor") as String?))
    })
}; s })) {
            return h("Someone wants ${(if (((prop(s, "flavor") as String?) == "cola")) "a cola" else "an orange drink")}. Tap the machine!", Tutorial.onSlot(s), null, null)
        }
        return (null as Obj?)
    }

    fun update(dt: Double) {
        if ((Tutorial.phase != "lesson")) {
            Tutorial.updateTrial(dt)
            return
        }
        val g: Game? = Tutorial.g
        val s: Obj? = Tutorial.step()
        Tutorial.t += dt
        Tutorial.nudge = maxOf(0.0, (Tutorial.nudge - (dt * 3.0)))
        g!!.tickHands(dt)
        FX.update(dt)
        if (((s!!["run"] as Boolean?) == true)) {
            g!!.stations.forEach { _x, _ ->
                val x = (_x as Entity)
                x.update(dt, g)
            }
        }
        g!!.plates.forEach { _p, _ ->
            val p = (_p as Plate)
            p.update(dt, null)
            if ((p.dish != null)) {
                p.dish!!["age"] = 0.0
            }
        }
        g!!.racks.forEach { _r, _ ->
            val r = (_r as Rack)
            r.update(dt, null)
        }
        for (_c in g!!.customers) {
            val c = (_c as Customer)
            if ((c.state == "waiting")) {
                c.t += dt
                c.tick(dt)
            } else {
                c.update(dt, g)
            }
        }
        g!!.customers = g!!.customers.filter { _c, _ ->
            val c = (_c as Customer)
            !c.gone
        }
        if ((((s!!["until"] as (() -> Boolean?)?) != null) && (((s!!["until"] as (() -> Boolean?)?)!!)() == true))) {
            Tutorial.next()
        }
    }

    fun next() {
        Tutorial.t = 0.0
        if ((run { Tutorial.i += 1.0; Tutorial.i } >= len(Tutorial.steps))) {
            Tutorial.i -= 1.0
            Tutorial.beginTrial()
        }
    }

    fun tap(x: Double, y: Double, id: Double = 0.0) {
        if ((Tutorial.phase == "ready")) {
            if ((Tutorial.t > 0.35)) {
                Sfx.play("ding", null)
                Tutorial.phase = "count"
            }
            return
        }
        if ((Tutorial.phase == "count")) {
            return
        }
        if ((Tutorial.phase == "trial")) {
            Tutorial.idle = 0.0
            Tutorial.tip = (null as Obj?)
            Tutorial.g!!.tap(x, y, id)
            return
        }
        val s: Obj? = Tutorial.step()
        if (((s!!["run"] as Boolean?) == true)) {
            return
        }
        if ((!((s!!["tap"] as Boolean?) == true) && !(((s!!["to"] as (() -> Arr)?) != null)))) {
            if ((Tutorial.t > 0.35)) {
                Sfx.play("tap", null)
                Tutorial.next()
            }
            return
        }
        val _t313 = ((s!!["at"] as (() -> Arr)?)!!())!!
        val bx: Any? = _t313[0]
        val by: Double? = (_t313[1] as Double?)
        val w: Any? = _t313[2]
        val h: Double? = (_t313[3] as Double?)
        if (((((x >= num(bx)) && (x <= num(plus(bx, w)))) && (y >= num(by))) && (y <= (num(by) + num(h))))) {
            Tutorial.g!!.tap((num(bx) + (num(w) / 2.0)), (num(by) + (num(h) / 2.0)), id)
            if (((s!!["until"] as (() -> Boolean?)?)!!() == true)) {
                Tutorial.next()
            }
        } else {
            Tutorial.nudge = 1.0
            Sfx.play("nope", null)
        }
    }

    fun up(x: Double?, y: Double?, id: Double = 0.0) {
        if ((Tutorial.phase == "trial")) {
            Tutorial.idle = 0.0
            Tutorial.g!!.letGo(x, y, id)
            return
        }
        val s: Any? = (if ((Tutorial.phase == "lesson")) Tutorial.step() else false)
        if (((!truthy(s) || !(((prop(s, "to") as (() -> Arr)?) != null))) || !(Tutorial.g!!.hands.some { _h, _ ->
            val h = (_h as Obj?)
            (same(h!!["id"], id) && !(truthy(h!!.d("back"))))
        }))) {
            return
        }
        val _t314 = ((prop(s, "to") as (() -> Arr)?)!!)()
        val bx: Any? = _t314[0]
        val by: Double? = (_t314[1] as Double?)
        val w: Any? = _t314[2]
        val h: Double? = (_t314[3] as Double?)
        val on: Boolean = (((((x != null) && (num(x) >= (num(bx) - 20.0))) && (num(x) <= num(plus(plus(bx, w), 20.0)))) && (num(y) >= (num(by) - 20.0))) && (num(y) <= ((num(by) + num(h)) + 20.0)))
        if (on) {
            Tutorial.g!!.letGo((num(bx) + (num(w) / 2.0)), (num(by) + (num(h) / 2.0)), id)
        } else {
            Tutorial.g!!.letGo((null as Double?), (null as Double?), id)
            Tutorial.nudge = 1.0
        }
        if (((prop(s, "until") as (() -> Boolean?)?)!!() == true)) {
            Tutorial.next()
        }
    }

    fun end(finished: Boolean) {
        val g: Game? = Tutorial.g
        Tutorial.result = (if (finished) obj("earned" to g!!.earned, "served" to g!!.served, "won" to (g!!.earned >= g!!.target), "stars" to CONFIG.starsFor(g!!.earned, g!!.target)) else (null as Obj?))
        Save.data = Tutorial.real!!
        Save.locked = false
        Tutorial.real = (null as Obj?)
        App.game = (null as Game?)
        FX.reset()
        Sprites.CONFIG_useShop((Save.data["shop"] as String?))
        Tutorial.gift = (if ((finished && !((Save.data["tutGift"] as Boolean?) == true))) Tutorial.GIFT else 0.0)
        if (truthy(Tutorial.gift)) {
            Save.data["coins"] = plus(Save.data["coins"], num(Tutorial.gift))
            Save.data["tutGift"] = true
        }
        Save.data["tut"] = true
        Save.write()
        if (finished) {
            Sfx.play("win", null)
        }
        App.go((if (finished) "tutdone" else "title"))
    }

    fun skip() {
        if ((Tutorial.real != null)) {
            Tutorial.end(false)
        } else {
            Save.data["tut"] = true
            Save.write()
            App.go("title")
        }
    }

    fun guide(ctx: Ctx, x: Double, y: Double, s: Double, pose: String, t: Double, flip: Boolean?) {
        val im: Pic? = Sprites.img("guide")
        if (!(im != null)) {
            return
        }
        val col: Double = maxOf(0.0, Tutorial.MOVES.findIndex { _m, _ ->
            val m = (_m as Arr)
            (m.s(0) == pose)
        })
        val swing: Double = (0.5 - (0.5 * cos((t * (Tutorial.MOVES[col] as Arr?)!!.d(1)))))
        val row: Double = minOf(4.0, floor((swing * 5.0)))
        val hop: Double = (if ((pose == "cheer")) (swing * 9.0) else 0.0)
        val breathe: Double = (1.0 + (0.012 * sin((t * 2.6))))
        ctx.save()
        ctx.beginPath()
        ctx.rect((x - 260.0), (y - 400.0), 520.0, 400.0)
        ctx.clip()
        ctx.translate(x, ((y + 12.0) - hop))
        ctx.scale((if ((flip == true)) (-s) else s), (s * breathe))
        ctx.drawImage(im!!, (col * 480.0), (row * 378.0), 480.0, 378.0, -150.0, -236.0, 300.0, 236.0)
        ctx.restore()
    }

    fun bubble(ctx: Ctx, x: Double, y: Double, w: Double, h: Double, side: Double, text: String, o: Obj = obj()) {
        val ex: Double = (if ((side < 0.0)) x else (x + w))
        val my: Double = (y + (h * 0.55))
        val path: () -> Unit = { 
            ctx.beginPath()
            ctx.moveTo((ex - (side * 6.0)), (my - 15.0))
            ctx.lineTo((ex + (side * 24.0)), (my + 4.0))
            ctx.lineTo((ex - (side * 6.0)), (my + 15.0))
        }
        ctx.save()
        ctx.lineJoin = "round"
        ctx.strokeStyle = GUI.INK
        ctx.lineWidth = 7.0
        Art.rr(ctx, x, y, w, h, 18.0)
        ctx.stroke()
        path()
        ctx.closePath()
        ctx.stroke()
        ctx.fillStyle = "#fffaf0"
        Art.rr(ctx, x, y, w, h, 18.0)
        ctx.fill()
        path()
        ctx.fill()
        ctx.restore()
        if (truthy((o["head"] as String?))) {
            Art.rr(ctx, (x + 14.0), (y - 13.0), (GUI.width(ctx, (o["head"] as String?)!!, 16.0) + 24.0), 26.0, 13.0)
            ctx.fillStyle = "#ff4f86"
            ctx.fill()
            ctx.lineWidth = 3.0
            ctx.strokeStyle = GUI.INK
            ctx.stroke()
            Sprites.Art_text(ctx, (o["head"] as String?)!!, (x + 26.0), (y + 1.0), 16.0, "#ffffff", "left", 4.0, 900.0)
        }
        if (truthy((o["count"] as String?))) {
            Sprites.Art_text(ctx, (o["count"] as String?)!!, ((x + w) - 16.0), (y + 17.0), 13.0, "#b08a5a", "right", 0.0, 900.0)
        }
        GUI.wrap(ctx, text, (x + 20.0), ((y + (h / 2.0)) + (if (truthy(o["more"])) -4.0 else 3.0)), (o["size"] as Double?).let { _t316 -> if (truthy(_t316)) num(_t316) else 20.0 }, (w - 40.0), 24.0, "#5a2e12")
        if (truthy(o["more"])) {
            Sprites.Art_text(ctx, o["more"], ((x + w) - 16.0), (((y + h) - 15.0) + (sin((Tutorial.t * 5.0)) * 1.5)), 14.0, "#2a8ad8", "right", 0.0, 900.0)
        }
    }

    fun hand(ctx: Ctx, x: Double, y: Double, up: Boolean, t: Double) {
        val d: Double = (6.0 + (6.0 * sin((t * 7.0))))
        ctx.save()
        ctx.translate(x, y)
        if (!up) {
            ctx.scale(1.0, -1.0)
        }
        ctx.translate(0.0, d)
        ctx.rotate(-0.18)
        val parts: Arr = arr(arr(-6.0, 0.0, 13.0, 36.0, 6.5), arr(-13.0, 22.0, 34.0, 30.0, 11.0), arr(-20.0, 24.0, 14.0, 20.0, 7.0))
        ctx.lineWidth = 7.0
        ctx.strokeStyle = GUI.INK
        for (_p in parts) {
            val p = (_p as Arr)
            p.let { _t317 -> Art.rr(ctx, _t317[0], (_t317[1] as Double?), _t317[2], (_t317[3] as Double?), _t317.d(4)) }
            ctx.stroke()
        }
        ctx.fillStyle = "#ffffff"
        for (_p in parts) {
            val p = (_p as Arr)
            p.let { _t318 -> Art.rr(ctx, _t318[0], (_t318[1] as Double?), _t318[2], (_t318[3] as Double?), _t318.d(4)) }
            ctx.fill()
        }
        ctx.lineWidth = 2.5
        ctx.strokeStyle = "#c9b7a4"
        ctx.beginPath()
        ctx.moveTo(8.0, 28.0)
        ctx.lineTo(8.0, 38.0)
        ctx.moveTo(15.0, 29.0)
        ctx.lineTo(15.0, 38.0)
        ctx.stroke()
        Art.rr(ctx, -12.0, 50.0, 32.0, 10.0, 4.0)
        ctx.fillStyle = "#ff4f86"
        ctx.fill()
        ctx.lineWidth = 3.0
        ctx.strokeStyle = GUI.INK
        ctx.stroke()
        ctx.restore()
    }

    fun seen(r: Arr): Arr {
        val q: Arr = CONFIG.liftRect(r)
        if (((num((r[1] as Double?)) >= 200.0) || (num((r[1] as Double?)) < 50.0))) {
            val z: Double = (if ((num((r[1] as Double?)) < 50.0)) CONFIG.barZoom() else 1.0)
            return arr((num(q[0]) * z), q.d(1), (num(q[2]) * z), q.d(3))
        }
        val z: Double = CONFIG.folkZoom()
        return arr((num(q[0]) - ((num(q[2]) * (z - 1.0)) / 2.0)), q.d(1), (num(q[2]) * z), q.d(3))
    }

    fun spot(ctx: Ctx, r: Arr, t: Double) {
        val p: Double = (3.0 + (2.0 * sin((t * 6.0))))
        val x: Any? = r[0]
        val y: Double? = (r[1] as Double?)
        val w: Any? = r[2]
        val h: Double? = (r[3] as Double?)
        Art.rr(ctx, (num(x) - p), (num(y) - p), plus(w, (p * 2.0)), (num(h) + (p * 2.0)), 12.0)
        ctx.lineWidth = 8.0
        ctx.strokeStyle = GUI.INK
        ctx.stroke()
        ctx.lineWidth = 4.5
        ctx.strokeStyle = "#ffe14d"
        ctx.stroke()
    }

    fun pointAt(ctx: Ctx, r: Arr, t: Double) {
        val x: Any? = r[0]
        val y: Double? = (r[1] as Double?)
        val w: Any? = r[2]
        val h: Double? = (r[3] as Double?)
        val low: Boolean = ((num(y) + (num(h) / 2.0)) > 400.0)
        Tutorial.hand(ctx, ((num(x) + (num(w) * 0.62)) + ((sin((t * 50.0)) * 6.0) * Tutorial.nudge)), (if (low) (num(y) + 18.0) else ((num(y) + num(h)) - 22.0)), !low, t)
    }

    fun pointTo(ctx: Ctx, a: Arr, b: Arr, t: Double) {
        val k: Double = ((t * 0.6) % 1.0)
        val e: Double = minOf(1.0, (k * 1.35))
        val q: Double = ((e * e) * (3.0 - (2.0 * e)))
        val x0: Double = (num(a[0]) + (num(a[2]) / 2.0))
        val y0: Double = (num((a[1] as Double?)) + (num((a[3] as Double?)) / 2.0))
        val x1: Double = (num(b[0]) + (num(b[2]) / 2.0))
        val y1: Double = (num((b[1] as Double?)) + (num((b[3] as Double?)) / 2.0))
        val n: Double = maxOf(3.0, floor((hypot((x1 - x0), (y1 - y0)) / 17.0) + 0.5))
        for (_i in 1 until upTo(n)) {
            val i = _i.toDouble()
            ctx.beginPath()
            ctx.arc((x0 + (((x1 - x0) * i) / n)), (y0 + (((y1 - y0) * i) / n)), 4.0, 0.0, 7.0)
            ctx.lineWidth = 4.0
            ctx.strokeStyle = GUI.INK
            ctx.stroke()
            ctx.fillStyle = "#ffe14d"
            ctx.fill()
        }
        Tutorial.hand(ctx, ((x0 + ((x1 - x0) * q)) + ((sin((t * 50.0)) * 6.0) * Tutorial.nudge)), ((y0 + ((y1 - y0) * q)) - 6.0), true, 0.0)
    }

    fun draw(ctx: Ctx, t: Double) {
        if ((Tutorial.phase != "lesson")) {
            Tutorial.drawTrial(ctx, t)
            return
        }
        val s: Obj? = Tutorial.step()
        val W: Double = CONFIG.W
        val H: Double = CONFIG.H
        val V: Obj = CONFIG.VIEW
        val z: Double = CONFIG.folkZoom()
        val holes: Arr = arr()
        var r: Arr? = (if (((s!!["at"] as (() -> Arr)?) != null)) ((s!!["at"] as (() -> Arr)?)!!)() else null)
        var to: Arr? = (if (((s!!["to"] as (() -> Arr)?) != null)) ((s!!["to"] as (() -> Arr)?)!!)() else null)
        val low: Boolean? = (if ((r != null)) ((num((r!![1] as Double?)) + (num((r!![3] as Double?)) / 2.0)) > 180.0) else null)
        val far: Boolean? = (if ((to != null)) (num((to!![1] as Double?)) > 200.0) else null)
        val wide: Boolean? = (if ((r != null)) (num(plus(r!![0], r!![2])) > 760.0) else null)
        val roof: Double = (if ((r != null)) (num((r!![1] as Double?)) - 5.0) else 0.0)
        if ((r != null)) {
            r = Tutorial.seen(r!!)
        }
        if ((to != null)) {
            to = Tutorial.seen(to!!)
        }
        if ((r != null)) {
            holes.push(r!!)
        }
        if ((far == true)) {
            holes.push(to)
        }
        if (((Tutorial.i > 2.0) && (Tutorial.c!!.state == "waiting"))) {
            holes.push(Tutorial.seen(arr((num(Tutorial.c!!.x) - 66.0), 58.0, 132.0, 190.0)))
        }
        ctx.save()
        ctx.beginPath()
        ctx.rect((-(num(V["x"]))), (-(num((V["y"] as Double?)))), (W + (2.0 * num(V["x"]))), (H + (2.0 * num((V["y"] as Double?)))))
        for (_t319 in holes) {
            val _t320 = (_t319 as Arr?)!!
            val x: Any? = _t320[0]
            val y: Double? = (_t320[1] as Double?)
            val w: Any? = _t320[2]
            val h: Double? = (_t320[3] as Double?)
            ctx.moveTo((num(x) + 10.0), num(y))
            ctx.lineTo(num(x), num(y))
            ctx.lineTo(num(x), (num(y) + num(h)))
            ctx.lineTo(num(plus(x, w)), (num(y) + num(h)))
            ctx.lineTo(num(plus(x, w)), num(y))
            ctx.closePath()
        }
        ctx.fillStyle = "rgba(45,18,2,.55)"
        ctx.fill("evenodd")
        ctx.restore()
        val o: Obj = obj("head" to "CHEF PIP", "count" to "${str((Tutorial.i + 1.0))} / ${str(len(Tutorial.steps))}", "more" to (if (((!((s!!["tap"] as Boolean?) == true) && !((s!!["run"] as Boolean?) == true)) && !(((s!!["to"] as (() -> Arr)?) != null)))) "Tap to continue" else false))
        val pose: String = (s!!["pose"] as String?).let { _t322 -> if (truthy(_t322)) _t322!! else (if (((s!!["to"] as (() -> Arr)?) != null)) "drag" else (if (((s!!["tap"] as Boolean?) == true)) "tap" else "point")) }
        if ((low == true)) {
            val y: Double = minOf(250.0, (if ((wide == true)) roof else 250.0))
            val k: Double = (if ((y < 250.0)) 0.84 else 0.94)
            val flip: Boolean = (num(r!![0]) < 760.0)
            CONFIG.at2(ctx, 848.0, y, { Tutorial.guide(ctx, 848.0, y, k, pose, t, flip) })
            val left: Double = maxOf(262.0, (848.0 - (620.0 / z)))
            CONFIG.at2(ctx, 848.0, 250.0, { Tutorial.bubble(ctx, left, (if ((left > 300.0)) 66.0 else 82.0), (728.0 - left), (if ((left > 300.0)) 128.0 else 112.0), 1.0, s!!.s("text"), o) })
        } else {
            Tutorial.guide(ctx, 176.0, (H + num((V["y"] as Double?))), (1.22 * z), pose, t, false)
            ctx.save()
            ctx.translate(322.0, (H + num((V["y"] as Double?))))
            ctx.scale(CONFIG.barZoom(), CONFIG.barZoom())
            ctx.translate(-322.0, (-H))
            Tutorial.bubble(ctx, 322.0, 330.0, 520.0, 124.0, -1.0, s!!.s("text"), o)
            ctx.restore()
        }
        if ((r != null)) {
            Tutorial.spot(ctx, r!!, t)
            if (((s!!["tap"] as Boolean?) == true)) {
                Tutorial.pointAt(ctx, r!!, t)
            }
            if ((to != null)) {
                Tutorial.spot(ctx, to!!, t)
                if (!(truthy(Tutorial.g!!.hands.len))) {
                    Tutorial.pointTo(ctx, r!!, to!!, t)
                } else {
                    Tutorial.g!!.drawHands(ctx, t, true)
                }
            }
        }
    }

    fun drawTrial(ctx: Ctx, t: Double) {
        val W: Double = CONFIG.W
        val H: Double = CONFIG.H
        val R: Obj = Tutorial.TRIAL
        if ((Tutorial.phase == "trial")) {
            val say: Obj? = (if (((Tutorial.tip != null) && ((((Tutorial.tip!!["now"] as Boolean?) == true) || !(Tutorial.say_ != null)) || ((Tutorial.say_!!.s("pose") != "worry") && truthy((Tutorial.say_!!["text"] as String?)))))) obj("text" to Tutorial.tip!!.s("text"), "pose" to (if (((Tutorial.tip!!["to"] as Arr?) != null)) "drag" else "tap")) else Tutorial.say_)
            val near: Boolean? = (if ((Tutorial.tip != null)) (num(Tutorial.tip!!.a("at")[0]) > 700.0) else null)
            CONFIG.at2(ctx, 862.0, 226.0, { 
                Tutorial.guide(ctx, 862.0, 226.0, 0.8, (if ((say != null)) say!!.s("pose") else "talk"), t, !(near == true))
                if (((say != null) && truthy((say!!["text"] as String?)))) {
                    Tutorial.bubble(ctx, 480.0, 78.0, 282.0, 92.0, 1.0, (say!!["text"] as String?)!!, obj("head" to "CHEF PIP", "size" to 18.0))
                }
            })
            if ((Tutorial.tip != null)) {
                val from: Arr = Tutorial.seen(Tutorial.tip!!.a("at"))
                Tutorial.spot(ctx, from, t)
                if (((Tutorial.tip!!["to"] as Arr?) != null)) {
                    val to: Arr = Tutorial.seen((Tutorial.tip!!["to"] as Arr?)!!)
                    Tutorial.spot(ctx, to, t)
                    Tutorial.pointTo(ctx, from, to, t)
                } else {
                    Tutorial.pointAt(ctx, from, t)
                }
            }
            return
        }
        ctx.fillStyle = "rgba(45,18,2,.55)"
        CONFIG.fill(ctx)
        if ((Tutorial.phase == "count")) {
            val n: Double = maxOf(1.0, ceil(num(Tutorial.count)))
            val f: Double = (1.0 - (n - num(Tutorial.count)))
            val k: Double = (1.0 + ((0.5 * f) * f))
            ctx.save()
            ctx.translate((W / 2.0), 250.0)
            ctx.scale(k, k)
            Sprites.Art_text(ctx, "${str(n)}", 0.0, 0.0, 130.0, "#ffe14d", "center", 16.0, 900.0)
            ctx.restore()
            Tutorial.guide(ctx, 176.0, (H + num((CONFIG.VIEW["y"] as Double?))), 1.22, "cheer", t, null)
            return
        }
        GUI.box(ctx, 316.0, 130.0, 520.0, 290.0, "TRIAL GAME", "#2a9cf0")
        Tutorial.guide(ctx, 176.0, (H + num((CONFIG.VIEW["y"] as Double?))), 1.22, "cheer", t, null)
        GUI.wrap(ctx, "Now it's your turn! I'll point if you get stuck.", 576.0, 206.0, 21.0, 440.0, 26.0, "#6a3410", "center")
        arr(arr("happy", R.a("orders").len, "Customers"), arr("coin", R.d("target"), "Goal"), arr("clock", UI.clock(R.d("time")), "Time")).forEach { _t323, _i ->
            val _t324 = (_t323 as Arr)
            val ic: String = _t324.s(0)
            val v: Any? = _t324[1]
            val l: String = _t324.s(2)
            val i = num(_i)
            val x: Double = (350.0 + (i * 154.0))
            GUI.card(ctx, x, 252.0, 144.0, 84.0, null)
            GUI.icon(ctx, ic, (x + 34.0), 284.0, 20.0, null)
            GUI.fit(ctx, "${str(v)}", (x + 62.0), 285.0, 28.0, 76.0, "#d8560e", "left")
            Sprites.Art_text(ctx, l, (x + 72.0), 319.0, 15.0, "#6a3410", "center", 0.0, 600.0)
        }
        Sprites.Art_text(ctx, "Tap to start!", 576.0, (378.0 + (sin((t * 5.0)) * 2.0)), 26.0, "#ffffff", "center", 6.0, 900.0)
    }

    fun drawWelcome(ctx: Ctx, t: Double, TX: String) {
        GUI.box(ctx, 210.0, 130.0, 560.0, 300.0, "WELCOME!", "#ff4f86")
        Tutorial.guide(ctx, 318.0, 428.0, 1.12, "wave", t, null)
        Sprites.Art_text(ctx, "First time here?", 440.0, 204.0, 26.0, "#d8560e", "left", 0.0, 900.0)
        GUI.wrap(ctx, "I'm Chef Pip! I'll show you how to cook, then you can play a trial game and win a gift.", 440.0, 268.0, 19.0, 300.0, 24.0, TX)
    }

    fun drawDone(ctx: Ctx, t: Double, TX: String) {
        val r: Obj = (Tutorial.result ?: obj())
        val x: Double = 590.0
        GUI.box(ctx, 190.0, 96.0, 600.0, 366.0, (if (((r["won"] as Boolean?) == true)) "YOU'RE READY!" else "NICE TRY!"), (if (((r["won"] as Boolean?) == true)) "#3cb828" else "#2a9cf0"))
        Tutorial.guide(ctx, 306.0, 460.0, 1.2, (if (((r["won"] as Boolean?) == true)) "cheer" else "talk"), t, null)
        for (_i in 0 until 3) {
            val i = _i.toDouble()
            GUI.icon(ctx, "star", (x + ((i - 1.0) * 62.0)), 170.0, (if ((i == 1.0)) 29.0 else 25.0), (i >= num((r["stars"] as Double?))))
        }
        Sprites.Art_text(ctx, "You served ${str((r["served"] as Double?))} of ${str(Tutorial.TRIAL.a("orders").len)} and earned ${CONFIG.CURRENCY}${str((r["earned"] as Double?))}", x, 216.0, 19.0, "#d8560e", "center", 0.0, 900.0)
        GUI.wrap(ctx, (if (((r["won"] as Boolean?) == true)) "Great cooking! From level 2 a seagull may steal your food. Tap it to scare it off!" else "The goal was ${CONFIG.CURRENCY}${str(Tutorial.TRIAL.d("target"))}. Try again, or start with level 1. You'll get faster!"), x, 258.0, 17.5, 340.0, 22.0, TX, "center")
        if (truthy(Tutorial.gift)) {
            GUI.icon(ctx, "coin", 474.0, 306.0, 18.0, null)
            Sprites.Art_text(ctx, "+${str(num(Tutorial.gift))}", 500.0, 307.0, 29.0, "#ffffff", "left", 6.0, 900.0)
            Sprites.Art_text(ctx, "for your first upgrade", 566.0, 309.0, 15.0, "#8a5a2a", "left", 0.0, 600.0)
        }
    }
}
