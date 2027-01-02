// Made by tools/convert.js from the game code. Change the game there, not here.
@file:Suppress("ALL", "UNCHECKED_CAST")

package com.neonbites.game

import com.neonbites.engine.*
import kotlin.math.*

class Customer(slotIndex: Double?, x: Double?, order: Arr, patience: Double) : Entity() {
    var slot: Double? = null
    override var x: Any? = null
    var tx: Double? = null
    override var y: Double? = null
    override var order: Arr? = null
    override var who: Any? = null
    override var reg: Obj? = null
    override var hearts: Double? = null
    var patience: Double = 0.0
    var maxPatience: Double = 0.0
    override var state: String? = null
    override var food: Any? = null
    override var critic: Boolean? = null
    override var marks: Obj? = null
    override var says: Obj? = null
    override var stay: Double? = null
    var got: Obj? = null
    override var joy: Double? = null
    var no: Double = 0.0
    override var end: Double? = null
    var word: String? = null
    override var wordT: Double? = null
    var wordAge: Double = 0.0
    var asked: Double = 0.0
    lateinit var move: String
    var moveT: Double = 0.0
    override var rude: Any? = null
    override var gone_: String? = null
    override var line: String? = null
    override var nag: Double? = null
    override var sulk: Double? = null
    var flinch: Double = 0.0
    var happy: Boolean = false
    var t: Double = 0.0
    lateinit var look: Obj

    init {
        this.slot = slotIndex
        this.x = (if (truthy((num(slotIndex) % 2.0))) ((CONFIG.W + 80.0) + num(CONFIG.VIEW["x"])) else (-80.0 - num(CONFIG.VIEW["x"])))
        this.tx = x
        this.y = 330.0
        this.order = order.map { _o, _ ->
            val o = _o
            (if ((typeOf(o) == "string")) obj("id" to (o as String), "done" to false) else merged((o as Obj?), obj("done" to false)))
        }
        this.who = Regulars.deal()
        this.reg = (Regulars.LIST[num(this.who)] as Obj?)
        this.hearts = Regulars.hearts(this.who)
        this.patience = ((patience * (this.reg!!["patience"] as Double?).let { _t462 -> if (truthy(_t462)) num(_t462) else 1.0 }) * (1.0 + (0.08 * num(this.hearts))))
        this.maxPatience = this.patience
        this.state = "arriving"
        this.food = null
        this.critic = false
        this.marks = (null as Obj?)
        this.says = (null as Obj?)
        this.stay = 0.0
        this.got = (null as Obj?)
        this.joy = 0.0
        this.no = 0.0
        this.end = 0.0
        this.word = ""
        this.wordT = 0.0
        this.wordAge = 0.0
        this.asked = 0.0
        this.move = ""
        this.moveT = 0.0
        this.rude = false
        this.gone_ = ""
        this.line = ""
        this.nag = 0.0
        this.sulk = 0.0
        this.flinch = 0.0
        this.happy = false
        this.t = (random() * 10.0)
        this.look = obj("skin" to (pickOne(Customers.LOOKS.a("skins")) as String?), "hair" to (pickOne(Customers.LOOKS.a("hairs")) as String?), "shirt" to (pickOne(Customers.LOOKS.a("shirts")) as String?), "cap" to (pickOne(Customers.LOOKS.a("caps")) as String?), "who" to this.who)
    }

    override val frac: Double
        get() {
            return (this.patience / this.maxPatience)
        }

    override val complete: Boolean
        get() {
            return this.order!!.every { _o, _ ->
                val o = (_o as Obj)
                ((o["done"] as Boolean?) == true)
            }
        }

    val act: String?
        get() {
            if ((this.state == "waiting")) {
                return (if ((this.no > 0.0)) "shrug" else (if (((num(this.joy) > 0.0) && !truthy(this.rude))) "cheer" else (if ((this.moveT > 0.0)) this.move else "")))
            }
            if ((this.state == "refusing")) {
                return (if ((num(this.end) < Reviews.EAT)) "hold" else (if ((this.flinch > 0.0)) "shrug" else "cross"))
            }
            if ((this.state != "leaving")) {
                return ""
            }
            if (truthy(this.gone_)) {
                return (obj("paid" to "shrug", "kicked" to "fist", "ran" to "cheer")[this.gone_!!] as String?)
            }
            if (!this.happy) {
                return "fist"
            }
            if ((num(this.end) < Reviews.EAT)) {
                return "hold"
            }
            val s: Double = (if ((this.says != null)) this.says!!.d("stars") else 4.0)
            return (if ((s < 2.7)) "shrug" else (if (((s >= 4.0) && (num(this.stay) > 0.0))) "cheer" else "wave"))
        }

    val gone: Boolean
        get() {
            return ((this.state == "leaving") && ((num(this.x) < (-120.0 - num(CONFIG.VIEW["x"]))) || (num(this.x) > ((CONFIG.W + 120.0) + num(CONFIG.VIEW["x"])))))
        }

    fun wants(id: Any?, spec: Obj?): Boolean {
        return ((this.state == "waiting") && this.order!!.some { _o, _ ->
            val o = (_o as Obj)
            Customer.fits(o, id, spec)
        })
    }

    override fun give(id: Any?, spec: Obj?): Any? {
        val o: Obj? = (this.order!!.find { _o, _ ->
            val o = (_o as Obj)
            Customer.fits(o, id, spec)
        } as Obj?)
        if (!(o != null)) {
            return null
        }
        o!!["done"] = true
        this.joy = 0.8
        if ((!this.complete && !truthy(this.rude))) {
            Talk.more(this)
        }
        this.no = 0.0
        this.got = obj("id" to id, "flavor" to (if ((spec != null)) (spec!!["flavor"] as String?) else null), "tops" to (o!!["tops"] as Arr?))
        val q: Double? = Reviews.quality(id, (spec ?: obj()))
        if ((q != null)) {
            this.food = (if ((this.food == null)) num(q) else minOf(num(this.food), num(q)))
        }
        return null
    }

    fun speak(text: String?, secs: Double) {
        this.word = Talk.fit(this, text)
        this.wordT = secs
        this.wordAge = 0.0
    }

    fun gesture(move: String, secs: Double) {
        this.move = move
        this.moveT = secs
    }

    fun munch(a: Double?, b: Double?) {
        if ((((this.got != null) && !same(this.got!!["id"], "soda")) && (((num(a) < 0.3) && (num(b) >= 0.3)) || ((num(a) < 0.62) && (num(b) >= 0.62))))) {
            Sfx.play("squish", 1.35)
            FX.puff(this.x, 206.0, "#ffe0a0", 3.0, 3.0, 8.0)
        }
    }

    fun acting(dt: Double) {
        val a: Double? = this.end
        val b: Double? = run { this.end = num(this.end) + dt; this.end }
        val at: (Double) -> Boolean = { s_: Double ->
            var s: Double = s_
            ((num(a) < s) && (num(b) >= s))
        }
        if (truthy(this.gone_)) {
            return
        }
        if (this.happy) {
            this.munch(a, b)
            if ((at(Reviews.EAT) && (this.act == "cheer"))) {
                FX.hearts(this.x, 150.0, (if (((this.says != null) && (this.says!!.d("stars") >= 4.5))) 6.0 else 3.0))
            }
        } else {
            for (_s in arr(0.1, 0.45, 0.8, 1.15, 1.5)) {
                val s = num(_s)
                if (at(s)) {
                    for (_d in arr(-34.0, 34.0)) {
                        val d = num(_d)
                        FX.puff((num(this.x) + d), 176.0, "#ffffff", 2.0, 6.0, 34.0)
                    }
                }
            }
        }
    }

    fun tick(dt: Double) {
        this.joy = maxOf(0.0, (num(this.joy) - dt))
        this.no = maxOf(0.0, (this.no - dt))
        this.moveT = maxOf(0.0, (this.moveT - dt))
        this.wordT = maxOf(0.0, (num(this.wordT) - dt))
        this.wordAge += dt
    }

    override fun update(dt: Double, game: Game?) {
        this.t += dt
        this.tick(dt)
        if ((this.state == "leaving")) {
            this.acting(dt)
        }
        if ((this.state == "arriving")) {
            this.x = num(this.x) + (sign((num(this.tx) - num(this.x))) * minOf(abs((num(this.tx) - num(this.x))), (600.0 * dt)))
            if ((abs((num(this.x) - num(this.tx))) < 1.0)) {
                this.state = "waiting"
                Talk.hello(this, game)
            }
        } else if ((this.state == "waiting")) {
            if (!Secrets.on("calm")) {
                this.patience -= dt
            }
            Talk.waiting(this)
            if ((this.patience <= 0.0)) {
                this.leave(false)
                game!!.onCustomerLeft(this)
            }
        } else if ((this.state == "refusing")) {
            Talk.update(dt, game, this)
        } else if ((num(this.stay) > 0.0)) {
            this.stay = num(this.stay) - dt
        } else {
            this.x = num(this.x) + ((((if (this.happy) 1.0 else -1.0) * (if (truthy((num(this.slot) % 2.0))) 1.0 else -1.0)) * (if ((this.gone_ == "kicked")) 900.0 else 760.0)) * dt)
        }
    }

    override fun leave(happy: Boolean): Any? {
        this.state = "leaving"
        this.happy = happy
        this.wordT = 0.0
        return null
    }

    override fun draw(ctx: Ctx, t: Double, _p2: Game?) {
        val S: Double = 0.62
        ctx.save()
        if ((this.gone_ == "kicked")) {
            val e: Double? = this.end
            val d: Double = (if (truthy((num(this.slot) % 2.0))) -1.0 else 1.0)
            ctx.translate(num(this.x), (200.0 - (sin((minOf(1.0, (num(e) / 0.8)) * PI)) * 95.0)))
            ctx.rotate(((d * num(e)) * -9.0))
            ctx.translate((-num(this.x)), -200.0)
        }
        ctx.translate(num(this.x), (60.0 - (100.0 * S)))
        ctx.scale(S, S)
        ctx.translate((-num(this.x)), 0.0)
        this.drawBody(ctx, t)
        ctx.restore()
    }

    fun drawName(ctx: Ctx) {
        if (((num(this.wordT) <= 0.0) && ((this.state == "waiting") || (this.state == "refusing")))) {
            Sprites.Art_text(ctx, this.reg!!.s("name"), this.x, 241.0, 12.5, (if (truthy(this.rude)) (this.reg!!["color"] as String?) else (if (((this.critic == true) || (this.hearts == 3.0))) "#ffe45a" else "#ffffff")), "center", 3.0, 900.0)
        }
    }

    fun drawSays(ctx: Ctx) {
        Talk.drawWord(ctx, this)
        Talk.drawPanel(ctx, this, this.t)
        if ((!(this.says != null) || (num(this.stay) <= 0.0))) {
            return
        }
        val S: Double = 0.62
        ctx.save()
        ctx.translate(num(this.x), (60.0 - (100.0 * S)))
        ctx.scale(S, S)
        ctx.translate((-num(this.x)), 0.0)
        if ((this.marks != null)) {
            Shift.drawMarks(ctx, this)
        } else {
            Reviews.drawBubble(ctx, this)
        }
        ctx.restore()
    }

    fun drawEating(ctx: Ctx, bob: Double) {
        val e: Double? = this.end
        val g: Obj? = this.got
        val soda: Boolean = same(g!!["id"], "soda")
        val up: Double = maxOf(0.0, sin((((num(e) - 0.12) / 0.32) * PI)))
        val bites: Double = (if ((num(e) < 0.3)) 0.0 else (if ((num(e) < 0.62)) 1.0 else 2.0))
        ctx.save()
        ctx.translate(num(this.x), (((num(this.y) + 56.0) + bob) - (up * 26.0)))
        if (soda) {
            ctx.rotate((-0.35 * up))
        }
        val k: Double? = (if (soda) 0.62 else (arr(0.62, 0.45, 0.26)[bites] as Double?))
        Sprites.Art_food(ctx, g!!["id"], 0.0, 0.0, k, obj("flavor" to (g!!["flavor"] as String?), "tops" to (g!!["tops"] as Arr?)))
        ctx.restore()
    }

    fun drawBody(ctx: Ctx, t: Double) {
        val C: Obj = CONFIG.COLORS
        val act: String? = this.act
        val hop: Double = (obj("cheer" to 13.0, "fist" to 7.0)[str(act)] as Double?).let { _t464 -> if (truthy(_t464)) num(_t464) else 0.0 }
        val walk: Boolean = ((this.state == "leaving") && (num(this.stay) <= 0.0))
        val bob: Double = (if (truthy(hop)) (abs(sin((this.t * (if ((act == "fist")) 13.0 else 9.0)))) * (-hop)) else (if (walk) (abs(sin((this.t * 14.0))) * -8.0) else (sin((this.t * 3.0)) * 3.0)))
        val mood: String = (if (truthy(this.rude)) (if (((this.gone_ == "ran") || ((this.state == "refusing") && (act == "hold")))) "happy" else "angry") else (if ((this.state == "leaving")) (if ((this.happy && !((this.says != null) && (this.says!!.d("stars") < 2.7)))) "happy" else (if (this.happy) "worried" else "angry")) else (if ((this.frac > 0.5)) "ok" else (if ((this.frac > 0.2)) "worried" else "angry"))))
        val sway: Double = (if ((act == "shrug")) (sin((this.t * 16.0)) * 5.0) else (if ((act == "wave")) (sin((this.t * 8.0)) * 2.0) else 0.0))
        val dance: Boolean = Secrets.on("dance")
        val moon: Boolean = (!dance && Eggs.on("ufo"))
        if (moon) {
            val q: Double = ((t * 0.9) + (num(this.slot) * 1.7))
            ctx.save()
            ctx.translate(num(this.x), (num(this.y) + 40.0))
            ctx.rotate((sin(q) * 0.22))
            ctx.translate((-num(this.x)), (((-num(this.y)) - 64.0) - (sin((q * 1.4)) * 22.0)))
        }
        if (dance) {
            val q: Double = ((t * 7.0) + (num(this.slot) * 1.3))
            ctx.save()
            ctx.translate((num(this.x) + (sin(q) * 16.0)), (num(this.y) + 60.0))
            ctx.rotate((sin(q) * 0.16))
            ctx.translate((-num(this.x)), (((-num(this.y)) - 60.0) - (abs(sin(q)) * 14.0)))
        }
        Sprites.Art_person(ctx, (num(this.x) + sway), (num(this.y) + bob), this.look, mood, t, act)
        if ((dance || moon)) {
            ctx.restore()
        }
        if (((act == "hold") && (this.got != null))) {
            this.drawEating(ctx, bob)
        }
        if (((this.critic == true) && !truthy(act))) {
            Shift.drawNotes(ctx, this.x, (num(this.y) + bob), t)
        }
        if ((this.state != "waiting")) {
            return
        }
        val n: Double = len(this.order)
        val step: Double = (if (this.order!!.some { _o, _ ->
            val o = (_o as Obj)
            ((o["tops"] as Arr?) != null)
        }) 82.0 else 56.0)
        val bw: Double = (40.0 + (n * step))
        val bx: Double = (num(this.x) - (bw / 2.0))
        val by: Double = 112.0
        val top: Double = 98.0
        ctx.save()
        ctx.shadowColor = "rgba(0,0,0,.25)"
        ctx.shadowBlur = 8.0
        ctx.shadowOffsetY = 3.0
        Art.rr(ctx, bx, top, bw, 110.0, 22.0)
        ctx.fillStyle = "#ffffff"
        ctx.fill()
        ctx.restore()
        ctx.beginPath()
        ctx.moveTo((num(this.x) - 12.0), (by + 95.0))
        ctx.lineTo(num(this.x), (by + 112.0))
        ctx.lineTo((num(this.x) + 12.0), (by + 95.0))
        ctx.fillStyle = "#fff"
        ctx.fill()
        Art.rr(ctx, bx, top, bw, 110.0, 22.0)
        ctx.lineWidth = (if ((this.critic == true)) 6.0 else 2.5)
        ctx.strokeStyle = (if ((this.critic == true)) "#ffb81e" else "#c9a070")
        ctx.stroke()
        this.order!!.forEach { _o, _i ->
            val o = (_o as Obj)
            val i = num(_i)
            val ix: Double = (((bx + 20.0) + (step / 2.0)) + (i * step))
            val iy: Double = (by + 43.0)
            ctx.globalAlpha = (if (((o["done"] as Boolean?) == true)) 0.35 else 1.0)
            Sprites.Art_food(ctx, o["id"], ix, (iy - (if (((o["tops"] as Arr?) != null)) 17.0 else 4.0)), (if (same(o["id"], "soda")) 0.62 else 0.6), obj("flavor" to (o["flavor"] as String?), "tops" to (o["tops"] as Arr?)))
            if (((o["tops"] as Arr?) != null)) {
                (o["tops"] as Arr?)!!.forEach { _tp, _k ->
                    val tp = _tp
                    val k = num(_k)
                    val tx: Double = (ix + ((k - (((o["tops"] as Arr?)!!.len - 1.0) / 2.0)) * (if (((o["tops"] as Arr?)!!.len > 2.0)) 22.0 else 26.0)))
                    Art.circle(ctx, tx, (iy + 33.0), 14.5, "#ffdf9e", "#a86a30", 2.0)
                    Sprites.Art_topping(ctx, tp, tx, (iy + 33.5), 0.66)
                }
            }
            ctx.globalAlpha = 1.0
            if (((o["done"] as Boolean?) == true)) {
                Sprites.Art_text(ctx, "✓", ix, iy, 34.0, C.s("green"), "center", 10.0)
            }
        }
        val f: Double = maxOf(0.0, this.frac)
        GUI.bar(ctx, (num(this.x) - 50.0), (by + 112.0), 110.0, 18.0, f, (if ((f > 0.5)) "#4cc832" else (if ((f > 0.2)) "#ffb81e" else "#f0382e")))
        if ((this.critic == true)) {
            val x: Double = ((num(this.x) - 47.0) + (104.0 * Shift.CRITIC.d("inTime")))
            ctx.fillStyle = "#ffffff"
            ctx.fillRect((x - 3.0), (by + 107.0), 6.0, 28.0)
            ctx.lineWidth = 2.0
            ctx.strokeStyle = GUI.INK
            ctx.strokeRect((x - 3.0), (by + 107.0), 6.0, 28.0)
        }
        val beat: Double = (1.0 + ((if ((f < 0.3)) 0.16 else 0.04) * sin((t * (if ((f < 0.3)) 14.0 else 5.0)))))
        GUI.icon(ctx, (if ((f > 0.2)) "heart" else "sad"), (num(this.x) - 52.0), (by + 121.0), (17.0 * beat), null)
    }

    companion object {
    fun fits(o: Obj, id: Any?, spec_: Obj?): Boolean {
        val spec: Obj = spec_ ?: obj()
        if ((((o["done"] as Boolean?) == true) || !same(o["id"], id))) {
            return false
        }
        if ((truthy((o["flavor"] as String?)) && ((o["flavor"] as String?)!! != (spec["flavor"] as String?)))) {
            return false
        }
        if (((o["tops"] as Arr?) != null)) {
            return ((o["tops"] as Arr?)!!.slice().sort().join() == ((spec["tops"] as Arr?) ?: arr()).slice().sort().join())
        }
        return true
    }
    }

    override fun put(name: String, v: Any?) { when (name) {
        "slot" -> slot = (v as Double?)
        "x" -> x = v
        "tx" -> tx = (v as Double?)
        "y" -> y = (v as Double?)
        "order" -> order = (v as Arr?)
        "who" -> who = v
        "reg" -> reg = (v as Obj?)
        "hearts" -> hearts = (v as Double?)
        "patience" -> patience = num(v)
        "maxPatience" -> maxPatience = num(v)
        "state" -> state = (v as String?)
        "food" -> food = v
        "critic" -> critic = (v as Boolean?)
        "marks" -> marks = (v as Obj?)
        "says" -> says = (v as Obj?)
        "stay" -> stay = (v as Double?)
        "got" -> got = (v as Obj?)
        "joy" -> joy = (v as Double?)
        "no" -> no = num(v)
        "end" -> end = (v as Double?)
        "word" -> word = (v as String?)
        "wordT" -> wordT = (v as Double?)
        "wordAge" -> wordAge = num(v)
        "asked" -> asked = num(v)
        "move" -> move = (v as String)
        "moveT" -> moveT = num(v)
        "rude" -> rude = v
        "gone_" -> gone_ = (v as String?)
        "line" -> line = (v as String?)
        "nag" -> nag = (v as Double?)
        "sulk" -> sulk = (v as Double?)
        "flinch" -> flinch = num(v)
        "happy" -> happy = (v == true)
        "t" -> t = num(v)
        "look" -> look = (v as Obj)
        else -> super.put(name, v) } }

    override fun prop(name: String): Any? = when (name) {
        "slot" -> slot
        "x" -> x
        "tx" -> tx
        "y" -> y
        "order" -> order
        "who" -> who
        "reg" -> reg
        "hearts" -> hearts
        "patience" -> patience
        "maxPatience" -> maxPatience
        "state" -> state
        "food" -> food
        "critic" -> critic
        "marks" -> marks
        "says" -> says
        "stay" -> stay
        "got" -> got
        "joy" -> joy
        "no" -> no
        "end" -> end
        "word" -> word
        "wordT" -> wordT
        "wordAge" -> wordAge
        "asked" -> asked
        "move" -> move
        "moveT" -> moveT
        "rude" -> rude
        "gone_" -> gone_
        "line" -> line
        "nag" -> nag
        "sulk" -> sulk
        "flinch" -> flinch
        "happy" -> happy
        "t" -> t
        "look" -> look
        "frac" -> frac
        "complete" -> complete
        "act" -> act
        "gone" -> gone
        else -> none("Customer", name)
    }
}
