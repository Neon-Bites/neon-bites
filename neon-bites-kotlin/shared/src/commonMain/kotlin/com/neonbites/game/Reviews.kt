// Made by tools/convert.js from the game code. Change the game there, not here.
@file:Suppress("ALL", "UNCHECKED_CAST")

package com.neonbites.game

import com.neonbites.engine.*
import kotlin.math.*

object Reviews {
    var START: Double = 0.0
    var PULL: Double = 0.0
    var FRESH: Double = 0.0
    var COLD: Double = 0.0
    var STAY: Double = 0.0
    var EAT: Double = 0.0
    lateinit var TIERS: Arr
    lateinit var LINES: Obj
    var last: String? = null
    var KEEP: Double = 0.0
    lateinit var ADVICE: Arr
    var page: Double = 0.0
    var ROWS: Double = 0.0

    fun setup() {
        START = 3.0
        PULL = 0.07
        FRESH = 9.0
        COLD = 24.0
        STAY = 1.9
        EAT = 0.9
        TIERS = arr(obj("at" to 4.4, "name" to "FAMOUS", "color" to "#a050e8", "spawn" to 0.8, "tips" to 1.5, "desc" to "lots more customers, tips +50%"), obj("at" to 3.7, "name" to "POPULAR", "color" to "#3cb828", "spawn" to 0.9, "tips" to 1.25, "desc" to "more customers, tips +25%"), obj("at" to 2.7, "name" to "NICE PLACE", "color" to "#f09a1a", "spawn" to 1.0, "tips" to 1.0, "desc" to "good reviews bring more customers"), obj("at" to 1.9, "name" to "QUIET", "color" to "#e0641c", "spawn" to 1.15, "tips" to 0.75, "desc" to "fewer customers, smaller tips"), obj("at" to 0.0, "name" to "AVOIDED", "color" to "#e8382c", "spawn" to 1.3, "tips" to 0.5, "desc" to "few customers, tiny tips"))
        LINES = obj("best" to arr("Fast AND piping hot!", "Wow, hot and so quick!", "Best service on the beach!", "Perfect! I'll tell my friends!"), "bestCool" to arr("Fast AND super fresh!", "Wow, fresh and so quick!", "Best service on the beach!", "Perfect! I'll tell my friends!"), "fast" to arr("That was fast!", "Wow, no waiting at all!", "Speedy service!", "Here already? Amazing!"), "hot" to arr("Mmm, nice and hot!", "Fresh off the heat. Yum!", "Piping hot, just how I like it!", "Hot and tasty!"), "hotCool" to arr("Mmm, so fresh!", "Made just for me. Yum!", "Lovely and fresh!", "Fresh and tasty!"), "ok" to arr("Pretty good, thanks!", "Not bad at all.", "Tasty! A bit quicker next time?", "Nice little place."), "slowHot" to arr("Slow, but nice and hot!", "Worth the wait... just about.", "Hot food, long wait."), "slowCool" to arr("Slow, but nice and fresh!", "Worth the wait... just about.", "Fresh food, long wait."), "slow" to arr("That took ages...", "The service was so slow!", "I nearly gave up waiting.", "Finally! I was starving."), "cold" to arr("My food was cold!", "Brr, this went cold.", "How long was this sitting there?"), "coldCool" to arr("This is not very fresh.", "It was all warm!", "How long was this sitting there?"), "again" to arr("Was this reheated?", "Tastes a bit warmed up...", "Hmm, not very fresh."), "againCool" to arr("Has this been here a while?", "Tastes a bit old...", "Hmm, not very fresh."), "smoke" to arr("Is something burning?", "Good food, smoky kitchen!", "Cough! What is that smell?"), "smokeMelt" to arr("Is something melting?", "Good food, sticky kitchen!", "Oh no, what a puddle!"), "smokeSoggy" to arr("Is something overcooked?", "Good food, messy kitchen!", "Oh dear, what is in that pot?"), "left" to arr("Too slow! I'm leaving!", "I waited forever!", "I'm going somewhere else!", "Still no food? Bye!"))
        last = ""
        KEEP = 30.0
        ADVICE = arr(obj("key" to "wait", "kinds" to arr("slow", "slowHot", "left"), "icon" to "clock", "name" to "They wait too long", "count" to "said it was slow, or left", "how" to "Never let the kitchen stand still, and serve the most impatient customer first.", "upg" to "speed"), obj("key" to "cold", "kinds" to arr("cold"), "icon" to "plate", "name" to "Food sits on the plate too long", "count" to "got old food", "how" to "Hand food over as soon as it is on the plate.", "upg" to "plates"), obj("key" to "again", "kinds" to arr("again"), "icon" to "flame", "name" to "They notice old food", "count" to "got food that was kept too long", "how" to "", "upg" to "keepwarm"), obj("key" to "smoke", "kinds" to arr("smoke"), "icon" to "pan", "name" to "", "count" to "", "how" to "", "upg" to "nonstick"), obj("key" to "ok", "kinds" to arr("ok", "hot", "fast"), "icon" to "star", "name" to "Nearly perfect", "count" to "were almost fully happy", "how" to "Be quick AND serve it fresh: that is what gets you 5 stars.", "upg" to "patience"))
        page = 0.0
        ROWS = 4.0
    }

    fun rep(id: String?): Double {
        return ((((Save.data["rep"] as Obj?) ?: obj())[str((if (truthy(id)) id else (Save.data["shop"] as String?)))] as Double?)).let { _t230 -> if (truthy(_t230)) num(_t230) else Reviews.START }
    }

    fun tier(id: String?): Obj? {
        val r: Double = Reviews.rep(id)
        return (Reviews.TIERS.find { _t, _ ->
            val t = (_t as Obj)
            (r >= t.d("at"))
        } as Obj?)
    }

    fun quality(id: Any?, spec: Obj?): Double? {
        if (same(id, "soda")) {
            return (null as Double?)
        }
        val age: Double = (spec!!["age"] as Double?).let { _t232 -> if (truthy(_t232)) num(_t232) else 0.0 }
        return (if ((age >= Reviews.COLD)) -1.5 else (if (((spec!!["again"] as Boolean?) == true)) -0.8 else (if ((((spec!!["kept"] as Boolean?) == true) || (age > Reviews.FRESH))) 0.0 else 0.5)))
    }

    fun judge(wait: Double?, food: Any?, combo: Boolean, smoke: Boolean): Obj {
        val stars: Double = maxOf(1.0, minOf(5.0, ((((2.3 + (2.2 * num(wait))) + num((if ((food == null)) 0.2 else food))) + (if (combo) 0.3 else 0.0)) - (if (smoke) 0.4 else 0.0))))
        val fresh: Boolean = same(food, 0.5)
        val quick: Boolean = (num(wait) >= 0.65)
        val slow: Boolean = (num(wait) < 0.35)
        val kind: String = (if (same(food, -1.5)) "cold" else (if (slow) (if (fresh) "slowHot" else "slow") else (if (same(food, -0.8)) "again" else (if (smoke) "smoke" else (if (quick) (if (fresh) "best" else "fast") else (if (fresh) "hot" else "ok"))))))
        return obj("stars" to stars, "kind" to kind)
    }

    fun line(kind_: String): String? {
        var kind: String = kind_
        if (((kind == "smoke") && (CONFIG.ruinKind() != "burn"))) {
            kind = (if ((CONFIG.ruinKind() == "melt")) "smokeMelt" else "smokeSoggy")
        }
        val cool: String? = (obj("best" to "bestCool", "hot" to "hotCool", "slowHot" to "slowCool", "cold" to "coldCool", "again" to "againCool")[kind] as String?)
        val list: Arr = ((Reviews.LINES[(if ((truthy(cool) && CONFIG.servedCold())) cool!! else kind)] as Arr?))!!.filter { _l, _ ->
            val l = (_l as String)
            (l != Reviews.last)
        }
        return run { Reviews.last = (list[floor((random() * list.len))] as String?); Reviews.last }
    }

    fun add(game: Game, c: Entity?, r: Obj) {
        val text: String? = (r["text"] as String?).let { _t234 -> if (truthy(_t234)) _t234 else Talk.fit(c, Reviews.line(r.s("kind"))) }
        val was: Obj? = Reviews.tier(null)
        val n: Double = (if ((c!!.critic == true)) Shift.CRITIC.d("reviews") else ((c!!.reg)!!["review"] as Double?).let { _t238 -> if (truthy(_t238)) num(_t238) else 1.0 })
        c!!.says = obj("text" to text, "stars" to r.d("stars"))
        c!!.stay = Reviews.STAY
        game.reviews.push(obj("name" to (if ((c!!.critic == true)) (c!!.reg)!!["who"] else (c!!.reg)!!.s("name")), "text" to text, "stars" to r.d("stars"), "kind" to r.s("kind")))
        val rep: Obj? = run { Save.data["rep"] = ((Save.data["rep"] as Obj?) ?: obj()); (Save.data["rep"] as Obj?) }
        val id: String? = (Save.data["shop"] as String?)
        for (_i in 0 until upTo(n)) {
            val i = _i.toDouble()
            game.ratings.push(r.d("stars"))
            rep!![str(id)] = (Reviews.rep(id) + ((r.d("stars") - Reviews.rep(id)) * Reviews.PULL))
        }
        Reviews.keep(id, obj("w" to c!!.who, "n" to (if ((c!!.critic == true)) (c!!.reg)!!["who"] else (c!!.reg)!!.s("name")), "t" to text, "s" to r.d("stars"), "k" to r.s("kind")))
        if ((r.d("stars") >= 4.5)) {
            Awards.add("five")
        }
        if (((c!!.critic == true) && truthy((r["text"] as String?)))) {
            Shift.verdict(game, c, r)
        } else if ((c!!.critic == true)) {
            Shift.left(c)
        }
        val now: Obj? = Reviews.tier(null)
        if (((now != was) && !(game.told.has(now!!.s("name"))))) {
            game.told.push(now!!.s("name"))
            val up: Boolean = (now!!.d("at") > was!!.d("at"))
            Sfx.play((if (up) "win" else "lose"), null)
            FX.float((if (up) "REPUTATION UP: ${now!!.s("name")}!" else "REPUTATION DOWN: ${now!!.s("name")}"), (CONFIG.W / 2.0), 366.0, (if (up) "#ffe14d" else "#ff8a7a"), 27.0, 2.4)
            FX.float(now!!.s("desc"), (CONFIG.W / 2.0), 396.0, "#ffffff", 20.0, 2.4)
        }
    }

    fun color(s: Double): String {
        return (if ((s >= 3.8)) "#3cb828" else (if ((s >= 2.7)) "#f0a01a" else "#e8382c"))
    }

    fun stars(ctx: Ctx, x: Any?, y: Double, r: Double, size: Double, gap: Double) {
        for (_i in 0 until 5) {
            val i = _i.toDouble()
            val sx: Double = (num(x) + ((i - 2.0) * gap))
            val part: Double = maxOf(0.0, minOf(1.0, (r - i)))
            GUI.icon(ctx, "star", sx, y, size, true)
            if ((part >= 0.98)) {
                GUI.icon(ctx, "star", sx, y, size, null)
            } else if ((part > 0.02)) {
                ctx.save()
                ctx.beginPath()
                ctx.rect((sx - (size * 1.1)), (y - (size * 1.2)), ((size * 2.2) * part), (size * 2.4))
                ctx.clip()
                GUI.icon(ctx, "star", sx, y, size, null)
                ctx.restore()
            }
        }
    }

    fun drawBubble(ctx: Ctx, c: Customer) {
        val age: Double = (Reviews.STAY - num(c.stay))
        val k: Double = maxOf(0.05, minOf(1.0, (age / 0.16)))
        val s: Obj? = c.says
        val w: Double = maxOf(178.0, minOf(288.0, (GUI.width(ctx, (s!!["text"] as String?), 23.0, 600.0) + 36.0)))
        val two: Boolean = (GUI.width(ctx, (s!!["text"] as String?), 23.0, 600.0) > 254.0)
        val h: Double = (if (two) 98.0 else 72.0)
        val y: Double = (208.0 - h)
        ctx.save()
        ctx.translate(num(c.x), 224.0)
        ctx.scale((k * (1.0 + (0.12 * sin((k * PI))))), (k * (1.0 + (0.12 * sin((k * PI))))))
        ctx.translate((-num(c.x)), -224.0)
        ctx.save()
        ctx.shadowColor = "rgba(0,0,0,.25)"
        ctx.shadowBlur = 8.0
        ctx.shadowOffsetY = 3.0
        Art.rr(ctx, (num(c.x) - (w / 2.0)), y, w, h, 22.0)
        ctx.fillStyle = "#ffffff"
        ctx.fill()
        ctx.restore()
        Art.rr(ctx, (num(c.x) - (w / 2.0)), y, w, h, 22.0)
        ctx.lineWidth = 4.0
        ctx.strokeStyle = Reviews.color(s!!.d("stars"))
        ctx.stroke()
        ctx.beginPath()
        ctx.moveTo((num(c.x) - 12.0), 205.0)
        ctx.lineTo(num(c.x), 224.0)
        ctx.lineTo((num(c.x) + 12.0), 205.0)
        ctx.fillStyle = "#ffffff"
        ctx.fill()
        ctx.stroke()
        ctx.fillRect((num(c.x) - 11.0), 200.0, 22.0, 6.0)
        Reviews.stars(ctx, c.x, (y + 20.0), floor(s!!.d("stars") + 0.5), 11.0, 26.0)
        GUI.wrap(ctx, (s!!["text"] as String?), c.x, (y + (if (two) 63.0 else 49.0)), 23.0, 254.0, 25.0, "#5a2e12", "center")
        ctx.restore()
    }

    fun keep(id: String?, note: Obj) {
        val all: Obj? = run { Save.data["said"] = ((Save.data["said"] as Obj?) ?: obj()); (Save.data["said"] as Obj?) }
        all!![str(id)] = arr(note).concat(((all!![str(id)] as Arr?) ?: arr())).slice(0.0, Reviews.KEEP)
    }

    fun said(): Arr {
        return ((((Save.data["said"] as Obj?) ?: obj())[str((Save.data["shop"] as String?))] as Arr?) ?: arr())
    }

    fun words(a: Obj, what: String): Any? {
        return (if ((a.s("key") == "smoke")) (CONFIG.ruin()!![what] as String?) else (if (((a.s("key") == "again") && (what == "how"))) "Take food out of the ${CONFIG.keeper().lowercase()} before it goes off." else a[what]))
    }

    fun hits(a: Obj): Double {
        return Reviews.said().filter { _q, _ ->
            val q = (_q as Obj)
            a.a("kinds").has(q.s("k"))
        }.len
    }

    fun advice(): Arr {
        val bad: Arr = Reviews.ADVICE.filter { _a, _ ->
            val a = (_a as Obj)
            ((a.s("key") != "ok") && (Reviews.hits(a) > 0.0))
        }.sort { _a, _b ->
            val a = (_a as Obj)
            val b = (_b as Obj)
            (Reviews.hits(b) - Reviews.hits(a))
        }
        val ok: Arr = Reviews.ADVICE.filter { _a, _ ->
            val a = (_a as Obj)
            ((a.s("key") == "ok") && (Reviews.hits(a) > 0.0))
        }
        return bad.concat(ok).slice(0.0, 3.0)
    }

    fun helps(a: Obj): String? {
        val u: Arr? = (CONFIG.shopUpgrades().find { _t241, _ ->
            val _t242 = (_t241 as Arr)
            val k: String? = (_t242[0] as String?)
            (k == a.s("upg"))
        } as Arr?)
        return (if (((u != null) && (Save.upg(a.s("upg")) < u!!.o(1).a("costs").len))) (u!!.o(1)["name"] as String?) else "")
    }

    fun open(app: Any? = null) {
        Reviews.page = 0.0
        App.go("reviews")
    }

    fun build(ui: Any?, app: Any? = null) {
        val pages: Double = ceil((Reviews.said().len / Reviews.ROWS))
        if ((pages > 1.0)) {
            UI.btn(330.0, 151.0, 48.0, 32.0, "", { 
                Reviews.page -= 1.0
                UI.build(null)
            }, "#22e4ff", obj("icon" to "prev", "disabled" to (Reviews.page <= 0.0), "pad" to true))
            UI.btn(428.0, 151.0, 48.0, 32.0, "", { 
                Reviews.page += 1.0
                UI.build(null)
            }, "#22e4ff", obj("icon" to "next", "disabled" to (Reviews.page >= (pages - 1.0)), "pad" to true))
        }
        UI.btn(254.0, 478.0, 220.0, 52.0, "BACK", { App.go("title") }, "#ffffff", obj("size" to 23.0, "icon" to "back"))
        UI.btn(486.0, 478.0, 220.0, 52.0, "UPGRADES", { App.go("upgrades") }, "#22e4ff", obj("size" to 23.0, "icon" to "upgrade", "alert" to UI.canUpgrade()))
    }

    fun draw(ctx: Ctx, t: Double, TX: String) {
        val list: Arr = Reviews.said()
        val rep: Double = Reviews.rep(null)
        val T: Obj? = Reviews.tier(null)
        val i: Double = Reviews.TIERS.indexOf(T)
        val RED: String = "#d8560e"
        GUI.box(ctx, 24.0, 40.0, 912.0, 428.0, "WHAT CUSTOMERS THINK", "#f0901a")
        GUI.card(ctx, 42.0, 72.0, 876.0, 70.0, false)
        GUI.fit(ctx, CONFIG.shop()["name"], 60.0, 92.0, 21.0, 200.0, RED, "left")
        Sprites.Art_text(ctx, T!!.s("name"), 60.0, 120.0, 18.0, T!!.s("color"), "left", 0.0, 900.0)
        Reviews.stars(ctx, 350.0, 107.0, rep, 15.0, 34.0)
        Sprites.Art_text(ctx, fixed(rep, 1.0), 450.0, 108.0, 27.0, RED, "left", 0.0, 900.0)
        if ((i > 0.0)) {
            val up: Obj? = (Reviews.TIERS[(i - 1.0)] as Obj?)
            GUI.bar(ctx, 520.0, 82.0, 380.0, 22.0, ((rep - T!!.d("at")) / (up!!.d("at") - T!!.d("at"))), up!!.s("color"))
            Sprites.Art_text(ctx, "${fixed(maxOf(0.1, (up!!.d("at") - rep)), 1.0)} more stars to ${up!!.s("name")}", 710.0, 93.5, 14.5, "#ffffff", "center", 4.0, 900.0)
            GUI.fit(ctx, "${up!!.s("name")}: ${up!!.s("desc")}", 710.0, 123.0, 15.0, 376.0, TX, "center", 0.0, 600.0)
        } else {
            Sprites.Art_text(ctx, "The best name in town!", 710.0, 95.0, 19.0, T!!.s("color"), "center", 0.0, 900.0)
            GUI.fit(ctx, "You get ${T!!.s("desc")}", 710.0, 121.0, 15.0, 376.0, TX, "center", 0.0, 600.0)
        }
        Sprites.Art_text(ctx, "THEY SAID", 46.0, 168.0, 19.0, RED, "left", 0.0, 900.0)
        if (!truthy(list.len)) {
            GUI.card(ctx, 42.0, 190.0, 434.0, 262.0, false)
            GUI.icon(ctx, "happy", 259.0, 268.0, 30.0, null)
            Sprites.Art_text(ctx, "No comments yet", 259.0, 326.0, 22.0, RED, "center", 0.0, 900.0)
            GUI.wrap(ctx, "Play a shift here and read what your customers say about it.", 259.0, 364.0, 16.0, 340.0, 21.0, TX, "center")
        } else {
            val good: Double = list.filter { _q, _ ->
                val q = (_q as Obj)
                (q.d("s") >= 3.8)
            }.len
            val bad: Double = list.filter { _q, _ ->
                val q = (_q as Obj)
                (q.d("s") < 2.7)
            }.len
            arr(arr("happy", good), arr("", ((list.len - good) - bad)), arr("sad", bad)).forEach { _t243, _k ->
                val _t244 = (_t243 as Arr)
                val icon: String = _t244.s(0)
                val n: Double = _t244.d(1)
                val k = num(_k)
                if (truthy(icon)) {
                    GUI.icon(ctx, icon, (162.0 + (k * 56.0)), 167.0, 10.0, null)
                } else {
                    Reviews.drawSoSo(ctx, (162.0 + (k * 56.0)), 167.0, 10.0)
                }
                Sprites.Art_text(ctx, "${str(n)}", (177.0 + (k * 56.0)), 168.0, 17.0, TX, "left", 0.0, 900.0)
            }
            val pages: Double = ceil((list.len / Reviews.ROWS))
            if ((pages > 1.0)) {
                Sprites.Art_text(ctx, "${str((Reviews.page + 1.0))}/${str(pages)}", 403.0, 168.0, 16.0, TX, "center", 0.0, 900.0)
            }
            list.slice((Reviews.page * Reviews.ROWS), ((Reviews.page + 1.0) * Reviews.ROWS)).forEach { _q, _k ->
                val q = (_q as Obj)
                val k = num(_k)
                Reviews.drawNote(ctx, q, 42.0, (190.0 + (k * 66.0)), TX)
            }
        }
        val tips: Arr = (if (truthy(list.len)) Reviews.advice() else Reviews.ADVICE.filter { _a, _ ->
            val a = (_a as Obj)
            arr("wait", "cold", "smoke").has(a.s("key"))
        })
        Sprites.Art_text(ctx, (if (truthy(list.len)) "WHAT COULD BE BETTER" else "HOW TO GET 5 STARS"), 488.0, 168.0, 19.0, RED, "left", 0.0, 900.0)
        if (!truthy(tips.len)) {
            GUI.card(ctx, 484.0, 190.0, 434.0, 262.0, true)
            GUI.icon(ctx, "trophy", 701.0, 262.0, (32.0 + sin((t * 3.0))), null)
            Sprites.Art_text(ctx, "Nothing at all!", 701.0, 322.0, 24.0, "#2a8a1a", "center", 0.0, 900.0)
            GUI.wrap(ctx, "Everybody loved it. Keep serving fast and fresh.", 701.0, 360.0, 16.0, 340.0, 21.0, TX, "center")
        }
        tips.forEach { _a, _k ->
            val a = (_a as Obj)
            val k = num(_k)
            val y: Double = (190.0 + (k * 88.0))
            val n: Double = Reviews.hits(a)
            val help: String? = Reviews.helps(a)
            GUI.card(ctx, 484.0, y, 434.0, 84.0, false)
            UI.badge(ctx, 520.0, (y + 42.0), a.s("icon"))
            GUI.fit(ctx, (if (truthy(list.len)) Reviews.words(a, "name") else (arr("Be quick", "Serve it fresh", CONFIG.ruin()!!.s("short"))[k] as String?)), 556.0, (y + 17.0), 18.0, 350.0, (if ((a.s("key") == "ok")) "#2a8a1a" else "#c0301c"), "left")
            val how: Any? = Reviews.words(a, "how")
            val lines: Double = (if ((GUI.width(ctx, how, 14.0, 600.0) > 350.0)) 2.0 else 1.0)
            GUI.wrap(ctx, how, 556.0, (y + (if ((lines == 2.0)) 44.0 else 38.0)), 14.0, 350.0, 16.0, TX)
            val foot: String = arr((if (truthy(list.len)) "${str(n)} of ${str(list.len)} ${str(Reviews.words(a, "count"))}" else ""), (if (truthy(help)) "Helps: ${help!!}" else "")).filter { _s, _ ->
                val s = (_s as String)
                truthy(s)
            }.join("  ·  ")
            if (truthy(foot)) {
                GUI.fit(ctx, foot, 556.0, (y + (if ((lines == 2.0)) 72.0 else 62.0)), 13.0, 350.0, "#8a3ac8", "left")
            }
        }
    }

    fun drawSoSo(ctx: Ctx, x: Double, y: Double, s: Double) {
        ctx.beginPath()
        ctx.arc(x, y, s, 0.0, 7.0)
        ctx.fillStyle = "#ffd23f"
        ctx.fill()
        ctx.lineWidth = (s * 0.16)
        ctx.strokeStyle = GUI.INK
        ctx.stroke()
        ctx.fillStyle = GUI.INK
        for (_d in arr(-0.34, 0.34)) {
            val d = num(_d)
            ctx.beginPath()
            ctx.arc((x + (d * s)), (y - (s * 0.2)), (s * 0.13), 0.0, 7.0)
            ctx.fill()
        }
        ctx.beginPath()
        ctx.moveTo((x - (s * 0.4)), (y + (s * 0.35)))
        ctx.lineTo((x + (s * 0.4)), (y + (s * 0.35)))
        ctx.stroke()
    }

    fun drawNote(ctx: Ctx, q: Obj, x: Double, y: Double, TX: String) {
        val im: Pic? = Sprites.img(("person" + str(q["w"])))
        val mood: Double = (if ((q.d("s") >= 3.8)) 1.0 else (if ((q.d("s") >= 2.7)) 0.0 else (if ((q.s("k") == "left")) 3.0 else 2.0)))
        GUI.card(ctx, x, y, 434.0, 62.0, false)
        ctx.save()
        Art.rr(ctx, (x + 7.0), (y + 6.0), 50.0, 50.0, 10.0)
        ctx.fillStyle = SkinArt.lin(ctx, 0.0, y, 0.0, (y + 62.0), arr(arr(0.0, "#9ae4ff"), arr(1.0, "#ffe9b8")))
        ctx.fill()
        ctx.clip()
        if ((im != null)) {
            ctx.drawImage(im!!, ((mood * 255.0) + 38.0), 45.0, 180.0, 180.0, (x + 7.0), (y + 6.0), 50.0, 50.0)
        }
        ctx.restore()
        Art.rr(ctx, (x + 7.0), (y + 6.0), 50.0, 50.0, 10.0)
        ctx.lineWidth = 2.5
        ctx.strokeStyle = Reviews.color(q.d("s"))
        ctx.stroke()
        GUI.fit(ctx, q["n"], (x + 70.0), (y + 19.0), 17.0, 210.0, "#d8560e", "left")
        Reviews.stars(ctx, (x + 372.0), (y + 18.0), floor(q.d("s") + 0.5), 9.0, 22.0)
        GUI.fit(ctx, "\"${str((q["t"] as String?))}\"", (x + 70.0), (y + 43.0), 16.0, 352.0, TX, "left", 0.0, 600.0)
    }

    fun drawPill(ctx: Ctx, x: Double, y: Double) {
        val T: Obj? = Reviews.tier(null)
        val w: Double = 262.0
        Art.rr(ctx, (x - (w / 2.0)), (y - 14.0), w, 28.0, 14.0)
        ctx.fillStyle = "#fff6e0"
        ctx.fill()
        ctx.lineWidth = 3.0
        ctx.strokeStyle = GUI.INK
        ctx.stroke()
        Reviews.stars(ctx, (x - 71.0), y, Reviews.rep(null), 9.0, 21.0)
        Sprites.Art_text(ctx, T!!.s("name"), (x + 37.0), (y + 1.0), 16.0, T!!.s("color"), "center", 0.0, 900.0)
        ctx.beginPath()
        ctx.arc((x + 114.0), y, 10.0, 0.0, 7.0)
        ctx.fillStyle = "#2aa8f0"
        ctx.fill()
        ctx.lineWidth = 2.0
        ctx.strokeStyle = GUI.INK
        ctx.stroke()
        ctx.beginPath()
        ctx.moveTo((x + 111.0), (y - 5.0))
        ctx.lineTo((x + 117.0), y)
        ctx.lineTo((x + 111.0), (y + 5.0))
        ctx.lineWidth = 3.0
        ctx.strokeStyle = "#ffffff"
        ctx.stroke()
    }
}
