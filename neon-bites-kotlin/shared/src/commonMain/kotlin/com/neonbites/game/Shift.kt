// Made by tools/convert.js from the game code. Change the game there, not here.
@file:Suppress("ALL", "UNCHECKED_CAST")

package com.neonbites.game

import com.neonbites.engine.*
import kotlin.math.*

object Shift {
    lateinit var CRITIC: Obj
    var FACE: Double = 0.0
    lateinit var VIPS: Arr
    lateinit var CHALLENGES: Arr

    fun setup() {
        CRITIC = obj("fromLevel" to 3.0, "chance" to 0.6, "reviews" to 5.0, "inTime" to 0.4)
        FACE = 92.0
        VIPS = arr(obj("name" to "FOOD CRITIC", "who" to "The food critic", "here" to "THE FOOD CRITIC IS HERE!"), obj("name" to "THE BOSS", "who" to "The boss", "here" to "THE BOSS IS HERE!"))
        CHALLENGES = arr(obj("key" to "happy", "text" to { n_: Double ->
            var n: Double = n_
            "Get ${str(n)} five-star comments"
        }, "need" to { lv_: Double ->
            var lv: Double = lv_
            (3.0 + minOf(5.0, floor((lv / 3.0))))
        }, "now" to { g_: Game ->
            var g: Game = g_
            g.reviews.filter { _r, _ ->
                val r = (_r as Obj)
                (r.d("stars") >= 4.5)
            }.len
        }), obj("key" to "burn", "text" to { _u0: Double -> CONFIG.ruin()!!.s("task") }, "last" to { g_: Game? ->
            var g: Game? = g_
            ((g!!.burnt == 0.0) && (g!!.served >= 6.0))
        }), obj("key" to "combo", "text" to { n_: Double ->
            var n: Double = n_
            "Reach combo x${str(n)}"
        }, "need" to { lv_: Double ->
            var lv: Double = lv_
            (if ((lv < 4.0)) 1.2 else (if ((lv < 9.0)) 1.4 else 1.6))
        }, "now" to { g_: Game ->
            var g: Game = g_
            g.bestMult
        }), obj("key" to "stay", "text" to { _u0: Double -> "Nobody walks out" }, "last" to { g_: Game? ->
            var g: Game? = g_
            ((g!!.lost == 0.0) && (g!!.served >= 6.0))
        }), obj("key" to "fever", "text" to { n_: Double ->
            var n: Double = n_
            (if ((n > 1.0)) "Start FEVER ${str(n)} times" else "Start FEVER once")
        }, "need" to { lv_: Double ->
            var lv: Double = lv_
            (if ((lv < 6.0)) 1.0 else 2.0)
        }, "now" to { g_: Game ->
            var g: Game = g_
            g.fevers
        }), obj("key" to "serve", "text" to { n_: Double ->
            var n: Double = n_
            "Serve ${str(n)} customers"
        }, "need" to { lv_: Double ->
            var lv: Double = lv_
            (10.0 + minOf(10.0, lv))
        }, "now" to { g_: Game ->
            var g: Game = g_
            g.served
        }))
    }

    fun reward(lv: Double): Double {
        return minOf(100.0, (15.0 + (lv * 5.0)))
    }

    fun begin(game: Game?) {
        val lv: Double = game!!.level
        val C: Obj? = (Shift.CHALLENGES[(((lv - 1.0) + CONFIG.shopOrder((Save.data["shop"] as String?))) % Shift.CHALLENGES.len)] as Obj?)
        val n: Double = (if (((C!!["need"] as ((Double) -> Double)?) != null)) ((C!!["need"] as ((Double) -> Double)?)!!)(lv) else 0.0)
        game!!.challenge = obj("key" to C!!.s("key"), "text" to (C!!["text"] as (Double) -> String)(n), "n" to n, "reward" to Shift.reward(lv), "done" to false)
        game!!.criticT = (if (((lv >= Shift.CRITIC.d("fromLevel")) && (random() < Shift.CRITIC.d("chance")))) (game!!.time * (0.35 + (random() * 0.3))) else 0.0)
    }

    fun kind(game: Game?): Obj? {
        return (Shift.CHALLENGES.find { _c, _ ->
            val c = (_c as Obj)
            (c.s("key") == (game!!.challenge)!!.s("key"))
        } as Obj?)
    }

    fun win(game: Game?) {
        val c: Obj? = game!!.challenge
        c!!["done"] = true
        Awards.add("challenges")
        Save.data["coins"] = plus(Save.data["coins"], c!!.d("reward"))
        Sfx.play("award", null)
        if (!(game!!.over)) {
            FX.float("CHALLENGE DONE!  +${CONFIG.CURRENCY}${str(c!!.d("reward"))}", (CONFIG.W / 2.0), 330.0, "#b8ff7a", 30.0, 2.4)
        }
    }

    fun check(game: Game) {
        val c: Obj? = game.challenge
        if ((!(c != null) || c!!.b("done"))) {
            return
        }
        val k: Obj? = Shift.kind(game)
        if ((((k!!["now"] as ((Game) -> Double)?) != null) && (((k!!["now"] as ((Game) -> Double)?)!!)(game) >= c!!.d("n")))) {
            Shift.win(game)
        }
    }

    fun finish(game: Game?) {
        val c: Obj? = game!!.challenge
        if ((!(c != null) || c!!.b("done"))) {
            return
        }
        val k: Obj? = Shift.kind(game)
        if ((((k!!["last"] as ((Game?) -> Boolean)?) != null) && ((k!!["last"] as ((Game?) -> Boolean)?)!!)(game))) {
            Shift.win(game)
        }
    }

    fun arrive(game: Game, c: Customer?) {
        if ((!truthy(game.criticT) || (game.time > game.criticT))) {
            return
        }
        if ((c!!.order)!!.every { _o, _ ->
            val o = (_o as Obj)
            same(o["id"], "soda")
        }) {
            return
        }
        game.criticT = 0.0
        Shift.makeVip(c, floor((random() * Shift.VIPS.len)))
        Sfx.play("critic", null)
        FX.float(((c!!.reg)!!["here"] as String?), (CONFIG.W / 2.0), 318.0, "#ffe14d", 34.0, 2.6)
        FX.float("Serve good food, and in time!", (CONFIG.W / 2.0), 352.0, "#ffffff", 22.0, 2.6)
    }

    fun makeVip(c: Customer?, i: Double) {
        c!!.critic = true
        c!!.who = (Shift.FACE + i)
        c!!.look["who"] = (Shift.FACE + i)
        c!!.reg = (Shift.VIPS[i] as Obj?)
        c!!.hearts = 0.0
    }

    fun judge(c: Entity?, kind: String): Obj {
        val good: Boolean = ((c!!.food == null) || (num(c!!.food) >= 0.0))
        val quick: Boolean = (num(c!!.frac) >= Shift.CRITIC.d("inTime"))
        return obj("stars" to (if ((good && quick)) 5.0 else (if ((good || quick)) 3.0 else 1.5)), "kind" to kind, "text" to (if ((good && quick)) "Perfect!" else (if (good) "Too late!" else "Bad food!")), "good" to good, "quick" to quick)
    }

    fun verdict(game: Game, c: Entity?, r: Obj) {
        c!!.marks = obj("good" to (r["good"] as Boolean?), "quick" to (r["quick"] as Boolean?))
        c!!.stay = maxOf(num(c!!.stay), 3.2)
        val all: Boolean? = (if (((r["good"] as Boolean?) == true)) (r["quick"] as Boolean?) else (r["good"] as Boolean?))
        if ((all == true)) {
            Awards.add("critic")
            Secrets.clue("FIVESTAR")
            val gift: Double = (3.0 * Shift.reward(game.level))
            Save.data["coins"] = plus(Save.data["coins"], gift)
            Sfx.play("win", null)
            FX.float("${(c!!.reg)!!.s("name")} LOVED IT!  +${CONFIG.CURRENCY}${str(gift)}".replaceFirst("THE ", ""), (CONFIG.W / 2.0), 330.0, "#ffe14d", 29.0, 2.8)
        } else {
            FX.float((if (((r["good"] as Boolean?) == true)) "GOOD FOOD, BUT TOO LATE!" else (if (((r["quick"] as Boolean?) == true)) "IN TIME, BUT THE FOOD WAS BAD!" else "BAD FOOD, AND TOO LATE!")), (CONFIG.W / 2.0), 330.0, (if ((((r["good"] as Boolean?) == true) || ((r["quick"] as Boolean?) == true))) "#ffffff" else "#ff8a7a"), 29.0, 2.8)
        }
    }

    fun left(c: Entity?) {
        FX.float("${(if (same(c!!.who, Shift.FACE)) "THE CRITIC" else "THE BOSS")} LEFT WITHOUT FOOD!", (CONFIG.W / 2.0), 330.0, "#ff8a7a", 29.0, 2.8)
    }

    fun drawMarks(ctx: Ctx, c: Customer) {
        val x: Any? = c.x
        val M: Obj? = c.marks
        val all: Boolean? = (if (((M!!["good"] as Boolean?) == true)) (M!!["quick"] as Boolean?) else (M!!["good"] as Boolean?))
        ctx.beginPath()
        ctx.moveTo((num(x) - 14.0), 206.0)
        ctx.lineTo(num(x), 226.0)
        ctx.lineTo((num(x) + 14.0), 206.0)
        ctx.fillStyle = "#ffffff"
        ctx.fill()
        Art.rr(ctx, (num(x) - 112.0), 92.0, 224.0, 116.0, 20.0)
        ctx.fillStyle = "#ffffff"
        ctx.fill()
        ctx.lineWidth = 5.0
        ctx.strokeStyle = (if ((all == true)) "#ffb81e" else GUI.INK)
        ctx.stroke()
        val row: (Double, Boolean?, String) -> Unit = { y_: Double, ok_: Boolean?, text_: String ->
            var y: Double = y_
            var ok: Boolean? = ok_
            var text: String = text_
            Art.circle(ctx, (num(x) - 86.0), y, 18.0, (if ((ok == true)) "#4cc832" else "#f0382e"), GUI.INK, 3.0)
            GUI.icon(ctx, (if ((ok == true)) "check" else "close"), (num(x) - 86.0), y, 11.0, null)
            GUI.fit(ctx, text, (num(x) - 62.0), (y + 1.0), 25.0, 164.0, (if ((ok == true)) "#2a8a1a" else "#d8281e"), "left")
        }
        row(125.0, (M!!["good"] as Boolean?), (if (((M!!["good"] as Boolean?) == true)) "GOOD FOOD" else "BAD FOOD"))
        row(175.0, (M!!["quick"] as Boolean?), (if (((M!!["quick"] as Boolean?) == true)) "IN TIME" else "TOO LATE"))
    }

    fun drawNotes(ctx: Ctx, x: Any?, y: Double, t: Double) {
        ctx.save()
        ctx.translate((num(x) + 62.0), (y + 34.0))
        ctx.rotate(0.12)
        Art.rr(ctx, -19.0, -25.0, 38.0, 50.0, 5.0)
        ctx.fillStyle = "#ffffff"
        ctx.fill()
        ctx.lineWidth = 4.0
        ctx.strokeStyle = GUI.INK
        ctx.stroke()
        Art.rr(ctx, -19.0, -25.0, 38.0, 12.0, 5.0)
        ctx.fillStyle = "#f0423a"
        ctx.fill()
        ctx.stroke()
        ctx.beginPath()
        for (_k in arr(-4.0, 5.0, 14.0)) {
            val k = num(_k)
            ctx.moveTo(-11.0, k)
            ctx.lineTo((if ((k == 14.0)) 2.0 else 11.0), k)
        }
        ctx.lineWidth = 3.0
        ctx.strokeStyle = "#9ab0c8"
        ctx.stroke()
        ctx.translate((12.0 + (5.0 * sin((t * 9.0)))), 8.0)
        ctx.rotate(0.6)
        Art.rr(ctx, -4.0, -26.0, 8.0, 26.0, 2.0)
        ctx.fillStyle = "#ffc81e"
        ctx.fill()
        ctx.lineWidth = 3.0
        ctx.strokeStyle = GUI.INK
        ctx.stroke()
        ctx.beginPath()
        ctx.moveTo(-4.0, 0.0)
        ctx.lineTo(4.0, 0.0)
        ctx.lineTo(0.0, 8.0)
        ctx.closePath()
        ctx.fillStyle = GUI.INK
        ctx.fill()
        ctx.restore()
    }

    fun decor(ctx: Ctx, t: Double, night: Double) {
        val at: Double = Reviews.tier(null)!!.d("at")
        val W: Double = CONFIG.W
        val ex: Double = maxOf(0.0, num(CONFIG.VIEW["x"]))
        if (((at >= 3.7) && (night < 1.0))) {
            val y: (Double) -> Double = { x_: Double ->
                var x: Double = x_
                (53.0 + (13.0 * abs(sin(((x / 192.0) * PI)))))
            }
            val gold: Boolean = (at >= 4.4)
            val n: Double = ceil((ex / 32.0))
            val cols: Arr = arr("#ff4f86", "#ffd23f", "#4cc832", "#2aa8f0", "#a86af0")
            ctx.save()
            ctx.globalAlpha = (1.0 - night)
            ctx.beginPath()
            run {
                var i: Double = ((-n) * 2.0)
                while ((i <= (60.0 + (n * 2.0)))) {
                    ctx.lineTo((i * 16.0), y((i * 16.0)))
                    i += 1.0
                }
            }
            ctx.lineWidth = 3.0
            ctx.strokeStyle = GUI.INK
            ctx.stroke()
            run {
                var i: Double = (-n)
                while ((i < (30.0 + n))) {
                    run body@{
                        val x: Double = (16.0 + (i * 32.0))
                        val q: Double = y(x)
                        if ((gold && ((i % 2.0) == 0.0))) {
                            GUI.icon(ctx, "star", x, (q + 10.0), (11.0 + sin(((t * 4.0) + i))), null)
                        } else {
                            ctx.beginPath()
                            ctx.moveTo((x - 9.0), q)
                            ctx.lineTo((x + 9.0), q)
                            ctx.lineTo(x, (q + 19.0))
                            ctx.closePath()
                            ctx.fillStyle = (cols[((i + 100.0) % 5.0)] as String?)
                            ctx.fill()
                            ctx.lineWidth = 2.0
                            ctx.stroke()
                        }
                    }
                    i += 1.0
                }
            }
            ctx.restore()
        }
        if ((at < 2.7)) {
            for (_s in (if ((at < 1.9)) arr(-1.0, 1.0) else arr(1.0))) {
                val s = num(_s)
                val x: Double = (if ((s > 0.0)) (W + ex) else (-ex))
                ctx.beginPath()
                for (_r in arr(22.0, 42.0, 62.0)) {
                    val r = num(_r)
                    ctx.moveTo((x - (s * r)), 50.0)
                    ctx.quadraticCurveTo((x - ((s * r) * 0.45)), (50.0 + (r * 0.45)), x, (50.0 + r))
                }
                for (_t270 in arr(arr(72.0, 12.0), arr(50.0, 50.0), arr(12.0, 72.0))) {
                    val _t271 = (_t270 as Arr)
                    val a: Double = _t271.d(0)
                    val b: Double = _t271.d(1)
                    ctx.moveTo(x, 50.0)
                    ctx.lineTo((x - (s * a)), (50.0 + b))
                }
                ctx.lineWidth = 3.0
                ctx.strokeStyle = "rgba(255,255,255,.95)"
                ctx.stroke()
            }
        }
    }

    fun flies(ctx: Ctx, t: Double) {
        if ((Reviews.tier(null)!!.d("at") >= 1.9)) {
            return
        }
        for (_i in 0 until 3) {
            val i = _i.toDouble()
            val x: Double = ((480.0 + (330.0 * sin(((t * (0.5 + (i * 0.13))) + (i * 2.0))))) + (14.0 * sin(((t * 9.0) + i))))
            val y: Double = (262.0 + (34.0 * sin(((t * (0.9 + (i * 0.2))) + i))))
            ctx.fillStyle = "rgba(255,255,255,.8)"
            for (_s in arr(-1.0, 1.0)) {
                val s = num(_s)
                ctx.beginPath()
                ctx.ellipse((x + (s * 4.0)), (y - 4.0), 5.0, (2.6 + sin((t * 60.0))), (s * 0.5), 0.0, 7.0)
                ctx.fill()
            }
            ctx.beginPath()
            ctx.arc(x, y, 4.0, 0.0, 7.0)
            ctx.fillStyle = "#2a1a10"
            ctx.fill()
        }
    }
}
