// Made by tools/convert.js from the game code. Change the game there, not here.
@file:Suppress("ALL", "UNCHECKED_CAST")

package com.neonbites.game

import com.neonbites.engine.*
import kotlin.math.*

class Warmer(x: Double) : Entity() {
    override var x: Any? = null
    override var y: Double? = null
    override var w: Any? = null
    override var h: Double? = null
    override var items: Arr? = null
    lateinit var spots: Arr
    var wiggle: Double = 0.0
    override var grab: Boolean? = null
    override var says: Obj? = null
    override var stay: Double? = null
    override var state: String? = null
    override var end: Double? = null
    override var joy: Double? = null
    override var nag: Double? = null
    override var sulk: Double? = null
    override var wordT: Double? = null
    override var line: String? = null
    override var marks: Obj? = null
    override var dish: Obj? = null

    init {
        this.x = x
        this.y = 262.0
        this.w = 140.0
        this.h = 114.0
        this.items = arr((null as Obj?), (null as Obj?), (null as Obj?))
        this.spots = this.items!!.map { _, _i ->
            val i = num(_i)
            obj("x" to ((num(this.x) + 24.0) + (i * 46.0)), "y" to (num(this.y) + 70.0))
        }
        this.wiggle = 0.0
    }

    val keep: Double
        get() {
            return (num(((CONFIG.UPGRADES.o("keepwarm")["mult"] as Arr?)!![Save.upg("keepwarm")] as Double?)) * (if (truthy(CONFIG.coldBox())) CONFIG.WARMER.d("box") else 1.0))
        }

    override fun add(item: Any?, opts: Obj?): Boolean? {
        val i: Double = this.items!!.indexOf(null)
        if ((i < 0.0)) {
            this.wiggle = 1.0
            return false
        }
        this.items!![i] = obj("item" to item, "opts" to merged(opts), "grab" to false)
        this.set(i, "hot", (CONFIG.WARMER.d("fresh") * this.keep))
        return true
    }

    fun set(i: Double, state: String, secs: Double) {
        (this.items!![i] as Obj?)!!["state"] = state
        (this.items!![i] as Obj?)!!["t"] = secs
        (this.items!![i] as Obj?)!!["max"] = secs
    }

    override fun reheat(i: Double): Any? {
        (this.items!![i] as Obj?)!!["reheated"] = true
        this.set(i, "reheating", CONFIG.WARMER.d("reheat"))
        return null
    }

    fun spotAt(x: Any?, y: Double?): Double {
        return this.spots.findIndex { _s, _i ->
            val s = (_s as Obj)
            val i = num(_i)
            ((((this.items!![i] as Obj?) != null) && (abs((num(x) - num(s["x"]))) < 23.0)) && (abs((num(y) - num((s["y"] as Double?)))) < 50.0))
        }
    }

    override fun update(dt: Double, game: Game?) {
        this.wiggle = maxOf(0.0, (this.wiggle - (dt * 3.0)))
        this.items!!.forEach f@{ _e, _i ->
            val e = (_e as Obj?)
            val i = num(_i)
            if ((!(e != null) || (((e!!["state"] as String?) == "hot") && Secrets.on("warm")))) {
                return@f
            }
            if ((num(run { e!!["t"] = e!!.d("t") - dt; (e!!["t"] as Double?) }) > 0.0)) {
                return@f
            }
            val s: Obj? = (this.spots[i] as Obj?)
            val W: Obj = CONFIG.WARMER
            val word: (String, String) -> Unit = { w_: String, c_: String ->
                var w: String = w_
                var c: String = c_
                FX.float(w, s!!["x"], (num(this.y) + 14.0), c, 18.0)
            }
            if (((e!!["state"] as String?) == "reheating")) {
                this.set(i, "hot", (W.d("again") * this.keep))
                Sfx.play("ding", null)
                word("READY!", "#ff9a1a")
            } else if ((((e!!["state"] as String?) == "hot") && !((e!!["reheated"] as Boolean?) == true))) {
                this.set(i, "cold", W.d("cold"))
                Sfx.play("cold", null)
            } else if (((e!!["state"] as String?) != "ruined")) {
                this.set(i, "ruined", (if (truthy(Save.upg("autobin"))) 0.9 else Double.POSITIVE_INFINITY))
                game!!.wasted += 1.0
                if ((CONFIG.ruinKind() == "burn")) {
                    Sfx.play("burn", null)
                } else {
                    Sfx.play("squish", 0.6)
                }
                word("RUINED!", "#ff5a4a")
            } else {
                this.items!![i] = (null as Obj?)
                game!!.trashFly(s!!["x"], (s!!["y"] as Double?))
            }
            Unit
        }
    }

    fun look(e: Obj): Obj {
        return merged((e["opts"] as Obj?), obj("cook" to 1.0, "burnt" to ((e["state"] as String?) == "ruined")))
    }

    fun drawMarks(ctx: Ctx, t: Double, ox: Double) {
        this.items!!.forEach f@{ _e, _i ->
            val e = (_e as Obj?)
            val i = num(_i)
            if ((!(e != null) || ((e!!["grab"] as Boolean?) == true))) {
                return@f
            }
            val x: Double = (num((this.spots[i] as Obj?)!!["x"]) + ox)
            val y: Double = (num(this.y) + 36.0)
            val k: Double = (num((e!!["t"] as Double?)) / num((e!!["max"] as Double?)))
            val pill: (String, String, Double, Double) -> Unit = { s_: String, c_: String, size_: Double, beat_: Double ->
                var s: String = s_
                var c: String = c_
                var size: Double = size_
                var beat: Double = beat_
                val q: Double = (1.0 + (beat * sin((t * 9.0))))
                ctx.save()
                ctx.translate(x, y)
                ctx.scale(q, q)
                Art.rr(ctx, -22.0, -8.0, 44.0, 16.0, 8.0)
                ctx.fillStyle = GUI.gloss(ctx, c, -8.0, 16.0)
                ctx.fill()
                ctx.lineWidth = 2.0
                ctx.strokeStyle = GUI.INK
                ctx.stroke()
                GUI.fit(ctx, s, 0.0, 0.5, size, 38.0, "#ffffff", "center", 2.5)
                ctx.restore()
            }
            val id: String? = (Save.data["shop"] as String?)
            val flakes: () -> Unit = { 
                for (_j in 0 until 3) {
                    val j = _j.toDouble()
                    ctx.save()
                    ctx.translate(((x - 13.0) + (j * 13.0)), (((num(this.y) + 62.0) + ((j % 2.0) * 14.0)) + (sin(((t * 2.0) + j)) * 2.0)))
                    ctx.rotate(((t * 0.5) + j))
                    ctx.strokeStyle = "#dff6ff"
                    ctx.lineCap = "round"
                    ctx.lineWidth = 2.0
                    ctx.beginPath()
                    for (_a in 0 until 3) {
                        val a = _a.toDouble()
                        val q: Double = ((a * PI) / 3.0)
                        ctx.moveTo((-5.0 * cos(q)), (-5.0 * sin(q)))
                        ctx.lineTo((5.0 * cos(q)), (5.0 * sin(q)))
                    }
                    ctx.shadowColor = "#1a6ac0"
                    ctx.shadowBlur = 3.0
                    ctx.stroke()
                    ctx.restore()
                }
            }
            if (((e!!["state"] as String?) == "cold")) {
                if (((id != "icecream") && (id != "sushi"))) {
                    flakes()
                }
                pill(CONFIG.reheatWord(), "#2aa8f0", 11.0, 0.06)
                GUI.bar(ctx, (x - 20.0), (y + 10.0), 40.0, 8.0, k, (if ((k > 0.4)) "#7ad0ff" else "#f0382e"))
            } else if (((e!!["state"] as String?) == "ruined")) {
                pill("BIN IT", "#f0382e", 11.0, 0.03)
            } else if (((e!!["state"] as String?) == "reheating")) {
                GUI.bar(ctx, (x - 20.0), (y - 4.0), 40.0, 9.0, (1.0 - k), "#ff8a1a")
                if ((id == "icecream")) {
                    flakes()
                } else {
                    GUI.icon(ctx, (if ((id == "sushi")) "star" else "flame"), x, (num(this.y) + 72.0), (10.0 + (1.5 * sin((t * 14.0)))), null)
                }
            } else {
                GUI.bar(ctx, (x - 20.0), (y - 4.0), 40.0, 9.0, k, (if ((k > 0.5)) "#4cc832" else (if ((k > 0.25)) "#ffb81e" else "#f0382e")))
            }
            Unit
        }
    }

    override fun draw(ctx: Ctx, t: Double, game: Game?) {
        if (drawPic(ctx, t, game) != false) return
        val ox: Double = ((sin((t * 60.0)) * 5.0) * this.wiggle)
        val x: Double = (num(this.x) + ox)
        val y: Double? = this.y
        val cold: Boolean = (CONFIG.coldBox() != "")
        SkinArt.Art_tray(ctx, x, y, this.w, this.h, CONFIG.keeper(), (if (cold) "#2a9cf0" else "#ff7a1a"))
        Art.rr(ctx, (x + 10.0), (num(y) + 28.0), (num(this.w) - 20.0), 10.0, 5.0)
        ctx.fillStyle = SkinArt.lin(ctx, 0.0, (num(y) + 28.0), 0.0, (num(y) + 38.0), arr(arr(0.0, "#c4ccd6"), arr(1.0, "#5a6474")))
        ctx.fill()
        val g: Double = (0.35 + (0.1 * sin((t * 4.0))))
        ctx.fillStyle = SkinArt.lin(ctx, 0.0, (num(y) + 38.0), 0.0, ((num(y) + num(this.h)) - 18.0), arr(arr(0.0, (if (cold) "rgba(150,220,255,${str((g + 0.2))})" else "rgba(255,150,40,${str((g + 0.2))})")), arr(1.0, (if (cold) "rgba(120,200,255,0)" else "rgba(255,120,20,0)"))))
        ctx.fillRect((x + 12.0), (num(y) + 38.0), (num(this.w) - 24.0), (num(this.h) - 56.0))
        for (_i in 0 until 3) {
            val i = _i.toDouble()
            Art.circle(ctx, ((x + 30.0) + (i * 40.0)), (num(y) + 38.0), 4.0, (if (cold) "#d8f6ff" else "rgba(255,${str((180.0 + (40.0 * sin(((t * 6.0) + i)))))},80,.95)"), null)
        }
        this.spots.forEach { _s, _i ->
            val s = (_s as Obj)
            val i = num(_i)
            Art.ellipse(ctx, (num(s["x"]) + ox), (num((s["y"] as Double?)) + 22.0), 20.0, 5.0, "rgba(0,0,0,.2)", null)
            val e: Obj? = (this.items!![i] as Obj?)
            if (((e != null) && !((e!!["grab"] as Boolean?) == true))) {
                Sprites.Art_food(ctx, e!!["item"], (num(s["x"]) + ox), (num((s["y"] as Double?)) + 2.0), (if (same(e!!["item"], "patty")) 0.5 else 0.5), this.look(e!!))
            }
        }
        this.drawMarks(ctx, t, ox)
    }

    fun drawPic(ctx: Ctx, t: Double, game: Game?): Boolean? {
        val ox: Double = ((sin((t * 60.0)) * 5.0) * this.wiggle)
        if (!(Sprites.piece(ctx, Sprites.keeperName(), this, ox))) {
            return false
        }
        val x: Double = (num(this.x) + ox)
        val y: Double? = this.y
        val cold: Boolean = (CONFIG.coldBox() != "")
        this.spots.forEach { _s, _i ->
            val s = (_s as Obj)
            val i = num(_i)
            val e: Obj? = (this.items!![i] as Obj?)
            if (((e != null) && !((e!!["grab"] as Boolean?) == true))) {
                Sprites.Art_food(ctx, e!!["item"], (num(s["x"]) + ox), (num(y) + 70.0), (if (same(e!!["item"], "hotdog")) 0.46 else 0.52), merged(obj("tops" to (if (CONFIG.customOrders()) arr() else (null as Arr?))), this.look(e!!)))
            }
        }
        val g: Double = (0.4 + (0.08 * sin((t * 4.0))))
        ctx.save()
        ctx.globalCompositeOperation = "lighter"
        for (_i in 0 until 3) {
            val i = _i.toDouble()
            val lx: Double = ((x + 24.0) + (i * 46.0))
            ctx.fillStyle = SkinArt.lin(ctx, 0.0, (num(y) + 2.0), 0.0, (num(y) + 92.0), arr(arr(0.0, (if (cold) "rgba(190,235,255,${str((g * 0.7))})" else "rgba(255,190,80,${str(g)})")), arr(1.0, (if (cold) "rgba(160,220,255,0)" else "rgba(255,150,40,0)"))))
            ctx.beginPath()
            ctx.moveTo((lx - 8.0), (num(y) + 2.0))
            ctx.lineTo((lx + 8.0), (num(y) + 2.0))
            ctx.lineTo((lx + 24.0), (num(y) + 92.0))
            ctx.lineTo((lx - 24.0), (num(y) + 92.0))
            ctx.fill()
        }
        ctx.restore()
        this.drawMarks(ctx, t, ox)
        Sprites.tag(ctx, CONFIG.keeper(), (x + (num(this.w) / 2.0)), ((num(y) + num(this.h)) - 21.0), (if (cold) "#2a9cf0" else "#ff7a1a"), true)
        return null
    }

    override fun put(name: String, v: Any?) { when (name) {
        "x" -> x = v
        "y" -> y = (v as Double?)
        "w" -> w = v
        "h" -> h = (v as Double?)
        "items" -> items = (v as Arr?)
        "spots" -> spots = (v as Arr)
        "wiggle" -> wiggle = num(v)
        "grab" -> grab = (v as Boolean?)
        "says" -> says = (v as Obj?)
        "stay" -> stay = (v as Double?)
        "state" -> state = (v as String?)
        "end" -> end = (v as Double?)
        "joy" -> joy = (v as Double?)
        "nag" -> nag = (v as Double?)
        "sulk" -> sulk = (v as Double?)
        "wordT" -> wordT = (v as Double?)
        "line" -> line = (v as String?)
        "marks" -> marks = (v as Obj?)
        "dish" -> dish = (v as Obj?)
        else -> super.put(name, v) } }

    override fun prop(name: String): Any? = when (name) {
        "x" -> x
        "y" -> y
        "w" -> w
        "h" -> h
        "items" -> items
        "spots" -> spots
        "wiggle" -> wiggle
        "grab" -> grab
        "says" -> says
        "stay" -> stay
        "state" -> state
        "end" -> end
        "joy" -> joy
        "nag" -> nag
        "sulk" -> sulk
        "wordT" -> wordT
        "line" -> line
        "marks" -> marks
        "dish" -> dish
        "keep" -> keep
        else -> none("Warmer", name)
    }
}
