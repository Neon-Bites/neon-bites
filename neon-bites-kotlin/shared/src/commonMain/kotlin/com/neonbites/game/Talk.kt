// Made by tools/convert.js from the game code. Change the game there, not here.
@file:Suppress("ALL", "UNCHECKED_CAST")

package com.neonbites.game

import com.neonbites.engine.*
import kotlin.math.*

object Talk {
    lateinit var HELLO: Arr
    lateinit var OWN: Arr
    lateinit var WAIT: Arr
    lateinit var HURRY: Arr
    lateinit var MORE: Arr
    lateinit var BRAVO: Arr
    lateinit var VIP: Arr
    lateinit var RUDE: Arr
    lateinit var R_HELLO: Arr
    lateinit var R_WAIT: Arr
    lateinit var R_NO: Arr
    lateinit var R_PAID: Arr
    lateinit var R_KICK: Arr
    lateinit var R_RUN: Arr
    var FROM: Double = 0.0
    var TIME: Double = 0.0
    var FEE: Double = 0.0
    lateinit var THIRSTY: Obj
    lateinit var COOL: Obj
    lateinit var DAY: Arr
    lateinit var EVENING: Arr
    var last: String? = null

    fun setup() {
        HELLO = arr("Hi there!", "Hello, chef!", "Something smells good!", "I'm so hungry!", "Lovely day today!", "Good to be back!")
        OWN = arr(arr("Hello, neighbour!", "I brought flowers!"), arr("Lifeguard on a break!", "All safe out there!"), arr("What a sunset today!", "No hurry at all!"), arr("Dude! Surf is up!", "Quick bite, dude!"), arr("Timer starts... now!", "Ready, set, cook!"), arr("Ah, the good old days!", "Take your time, dear."), arr("Just a normal customer!", "Smile for my blog!"), arr("Is it night yet?", "Good evening!"), arr("Drop the beat, chef!", "I love this rhythm!"), arr("Sorry I'm late!", "What time is it?"), arr("Party time!", "Let's celebrate!"), arr("Ahoy, chef!", "Arr, feed this sailor!"), arr("I counted my coins twice!", "Can I sit at the front?"), arr("Hello, sweetheart!", "What lovely manners!"), arr("I danced all the way here!", "Turn up the music!"), arr("Strong people need a break!", "I carried my chair here!"), arr("I have five minutes!", "Exam day today!"), arr("Rock and roll, chef!", "Loud enough for you?"), arr("I can count to a hundred!", "Look, I lost a tooth!"), arr("Nothing to report!", "Everything in order here?"), arr("Just a quick stop!", "Kilometre twenty!"), arr("Bravo, bravo!", "La la laaa!"), arr("My taxi is right outside!", "The meter is running!"), arr("Say hi to my viewers!", "We are live, chef!"), arr("Howdy, chef!", "My horse says hello!"), arr("So warm here! I love it!", "Where I live it snows."), arr("Boom, tap, boom!", "Feel that beat!"), arr("Simply fascinating!", "Is it Tuesday?"), arr("What beautiful colours!", "Please hold still!"), arr("Ding ding! Round one!", "The champ is here!"), arr("It is my birthday! Again!", "Did you bring balloons?"), arr("That is a good first line!", "I write everything down."), arr("Ahoy, landlubbers!", "Where is the treasure?"), arr("On my tiptoes!", "The show starts soon!"), arr("The light is perfect!", "Art takes time!"), arr("You may greet me!", "A table for a queen!"), arr("The fish are hiding!", "Slowly does it."), arr("Three, two, one, hello!", "The moon looks good today!"), arr("Did you know? Crabs dance!", "I am on page two hundred!"), arr("Game, set, match!", "Quick serve, please!"), arr("New high score!", "One more level!"), arr("Smell this flower!", "Good morning, sunshine!"), arr("Skål, my friend!", "The sea was wild today!"), arr("Colours, colours, colours!", "Style is everything!"), arr("Gooooal!", "What a match today!"), arr("Hocus pocus!", "The stars told me to come."), arr("Bow to the king!", "My castle has a tower!"), arr("A song for the chef!", "Olé, my friend!"), arr("Special delivery: me!", "Post for the chef!"), arr("My bees say hello!", "Sweet day, chef!"), arr("Good food needs time!", "That smells right!"), arr("I have questions!", "Nobody leave the room!"), arr("My bus is waiting!", "Next stop: lunch!"), arr("Clear skies today!", "Just landed, chef!"), arr("Engine is still warm!", "Zoom zoom, dear!"), arr("Nothing but net!", "Pass me a plate!"), arr("I smell like seagull, sorry!", "Be nice to animals!"), arr("Abracadabra!", "Nothing up my sleeve!"), arr("What a lovely wind!", "Look up, chef!"), arr("Anything dripping here?", "Quick lunch, chef!"), arr("The water is lovely!", "I saw an octopus!"), arr("Tick tock, chef!", "Right on time!"), arr("Who needs a repair?", "Hands are clean! Nearly."), arr("Use the bin, please!", "Spotless today!"))
        WAIT = arr("Is it ready yet?", "Almost done, chef?", "My tummy is rumbling!", "Still waiting here!", "Any minute now...")
        HURRY = arr("Hurry up, please!", "I can't wait much longer!", "Hello? My food!", "I'm about to leave!")
        MORE = arr("Yay! And the rest?", "Great! One more thing!", "Yum! Keep it coming!")
        BRAVO = arr("Bravo, chef!", "Good riddance!", "Finally some peace!", "Well done!")
        VIP = arr(arr("Impress me!", "My pen is ready.", "I expect the best."), arr("Show me how you work!", "I am watching you!", "Time is money!"))
        RUDE = arr(obj("name" to "Grumpy Gus", "color" to "#ff9a8a"), obj("name" to "Madam Snoot", "color" to "#ff9a8a"))
        R_HELLO = arr("Oi! Food! Now!", "Out of my way!", "What a dump!", "You there! Hurry!")
        R_WAIT = arr("Are you asleep?", "My cat cooks faster!", "Useless service!")
        R_NO = arr("I'm not paying!", "Pay? For THAT?", "Money? Ha! No.", "It was awful. No pay!")
        R_PAID = arr("Fine! Take it!", "Okay, okay! Here!", "Alright, stop shouting!")
        R_KICK = arr("Heeey! Put me down!", "You will regret this!", "Not my new shoes!")
        R_RUN = arr("Ha ha! Free food!", "Bye bye, loser!", "Catch me if you can!")
        FROM = 2.0
        TIME = 9.0
        FEE = 10.0
        THIRSTY = obj("I'm so hungry!" to "I'm so thirsty!", "Something smells good!" to "A cold drink, please!", "Quick bite, dude!" to "Quick drink, dude!", "Ready, set, cook!" to "Ready, set, pour!", "Arr, feed this sailor!" to "Arr, a thirsty sailor!", "My tummy is rumbling!" to "My mouth is so dry!", "Hello? My food!" to "Hello? My drink!", "Oi! Food! Now!" to "Oi! Drink! Now!", "My cat cooks faster!" to "My cat pours faster!", "Ha ha! Free food!" to "Ha ha! Free drinks!", "Finally! I was starving." to "Finally! I was so thirsty.", "Still no food? Bye!" to "Still no drink? Bye!", "Good food, smoky kitchen!" to "Good drink, smoky kitchen!", "Good food, sticky kitchen!" to "Good drink, sticky kitchen!", "Good food, messy kitchen!" to "Good drink, messy kitchen!")
        COOL = obj("icecream" to obj("Something smells good!" to "Everything looks so good!", "Ready, set, cook!" to "Ready, set, scoop!", "My cat cooks faster!" to "My cat scoops faster!"), "sushi" to obj("Something smells good!" to "Everything looks so good!", "Ready, set, cook!" to "Ready, set, roll!", "My cat cooks faster!" to "My cat rolls faster!"))
        DAY = arr("Lovely day today!", "Good morning, sunshine!", "Is it night yet?", "The light is perfect!")
        EVENING = arr("Good evening!", "What a sunset today!")
        last = ""
    }

    fun need(): Double {
        return (obj("easy" to 3.0, "normal" to 4.0, "hard" to 5.0)[Save.data.s("difficulty")] as Double?).let { _t246 -> if (truthy(_t246)) num(_t246) else 4.0 }
    }

    fun fit(c: Entity?, line: String?): String? {
        val left: Arr = (c!!.order)!!.filter { _o, _ ->
            val o = (_o as Obj)
            !((o["done"] as Boolean?) == true)
        }
        val all: Arr? = (if (truthy(left.len)) left else c!!.order)
        if (all!!.every { _o, _ ->
            val o = (_o as Obj)
            same(o["id"], "soda")
        }) {
            return (Talk.THIRSTY[str(line)] as String?).let { _t247 -> if (truthy(_t247)) _t247 else line }
        }
        return ((((Talk.COOL[str((Save.data["shop"] as String?))] as Obj?) ?: obj())[str(line)] as String?)).let { _t248 -> if (truthy(_t248)) _t248 else line }
    }

    fun pick(list: Arr): String? {
        val l: Arr = list.filter { _x, _ ->
            val x = (_x as String)
            (x != Talk.last)
        }
        return run { Talk.last = (if (truthy(l.len)) (l[floor((random() * l.len))] as String?) else list.s(0)); Talk.last }
    }

    fun hello(c: Customer, game: Game?) {
        val list: Arr? = (if (truthy(c.rude)) Talk.R_HELLO else (if ((c.critic == true)) (Talk.VIP[(num(c.who) - Shift.FACE)] as Arr?) else (if (((random() < 0.5) && ((Talk.OWN[num(c.who)] as Arr?) != null))) (Talk.OWN[num(c.who)] as Arr?) else Talk.HELLO)))
        val late: Boolean = (game!!.rush || (game!!.dusk > 0.5))
        c.speak(Talk.pick(list!!.filter { _l, _ ->
            val l = (_l as String)
            (!((if (late) Talk.DAY else Talk.EVENING).has(l)) && ((l != "Good to be back!") || (Regulars.visits(c.who) > 0.0)))
        }), 1.7)
        c.gesture((if (truthy(c.rude)) "fist" else "wave"), 1.3)
    }

    fun more(c: Customer) {
        val one: Boolean = (c.order!!.filter { _o, _ ->
            val o = (_o as Obj)
            !((o["done"] as Boolean?) == true)
        }.len == 1.0)
        c.speak(Talk.pick(Talk.MORE.filter { _l, _ ->
            val l = (_l as String)
            (one || (l != "Great! One more thing!"))
        }), 1.4)
    }

    fun waiting(c: Customer) {
        if (((c.asked == 0.0) && (c.frac < 0.58))) {
            c.asked = 1.0
            c.speak(Talk.pick((if (truthy(c.rude)) Talk.R_WAIT else Talk.WAIT)), 1.7)
            c.gesture((if (truthy(c.rude)) "fist" else "cross"), 1.7)
        }
        if (((c.asked == 1.0) && (c.frac < 0.24))) {
            c.asked = 2.0
            c.speak(Talk.pick((if (truthy(c.rude)) Talk.R_WAIT else Talk.HURRY)), 1.8)
            c.gesture("fist", 1.8)
        }
    }

    fun drawWord(ctx: Ctx, c: Customer) {
        if (((num(c.wordT) <= 0.0) || !truthy(c.word))) {
            return
        }
        val k: Double = minOf(1.0, (num(c.wordT) / 0.12), maxOf(0.1, (c.wordAge / 0.12)))
        val w: Double = minOf(188.0, (GUI.width(ctx, c.word!!, 14.5) + 24.0))
        val z: Double = CONFIG.folkZoom()
        val half: Double = ((w / 2.0) + (4.0 / z))
        val x: Double = (num(c.x) + maxOf((half - ((num(c.x) + num(CONFIG.VIEW["x"])) / z)), minOf(((((CONFIG.W + num(CONFIG.VIEW["x"])) - num(c.x)) / z) - half), 0.0)))
        val y: Double = 251.0
        ctx.save()
        ctx.translate(x, y)
        ctx.scale(k, k)
        ctx.beginPath()
        ctx.moveTo(-9.0, -9.0)
        ctx.lineTo(0.0, -22.0)
        ctx.lineTo(9.0, -9.0)
        ctx.closePath()
        ctx.lineWidth = 5.0
        ctx.lineJoin = "round"
        ctx.strokeStyle = (if (truthy(c.rude)) "#c8281e" else GUI.INK)
        ctx.stroke()
        Art.rr(ctx, ((-w) / 2.0), -14.0, w, 28.0, 14.0)
        ctx.stroke()
        ctx.fillStyle = (if (truthy(c.rude)) "#ffe4de" else "#fffaf0")
        ctx.fill()
        ctx.beginPath()
        ctx.moveTo(-8.0, -10.0)
        ctx.lineTo(0.0, -20.0)
        ctx.lineTo(8.0, -10.0)
        ctx.closePath()
        ctx.fill()
        GUI.fit(ctx, c.word!!, 0.0, 1.0, 14.5, (w - 18.0), (if (truthy(c.rude)) "#b81e14" else "#5a2e12"), "center")
        ctx.restore()
    }

    fun begin(game: Game?) {
        game!!.rudeT = (if (((game!!.level >= Talk.FROM) && !Secrets.on("polite"))) ((game!!.time - 14.0) - (random() * 20.0)) else -1.0)
    }

    fun arrive(game: Game, c: Customer?) {
        if (((((game.rudeT < 0.0) || (game.time > game.rudeT)) || (c!!.critic == true)) || game.customers.some { _o, _ ->
            val o = (_o as Customer)
            ((o != c) && truthy(o.rude))
        })) {
            return
        }
        game.rudeT = ((game.time - 32.0) - (random() * 26.0))
        if ((game.rudeT < 12.0)) {
            game.rudeT = -1.0
        }
        Talk.make(c, floor((random() * Talk.RUDE.len)))
    }

    fun make(c: Customer?, i: Double) {
        c!!.rude = true
        c!!.who = (90.0 + i)
        c!!.look["who"] = (90.0 + i)
        c!!.reg = (Talk.RUDE[i] as Obj?)
        c!!.hearts = 0.0
    }

    fun refuse(game: Game, c: Entity?) {
        c!!.state = "refusing"
        c!!.end = 0.0
        c!!.joy = 0.0
        c!!.nag = 0.0
        c!!.sulk = Talk.TIME
        c!!.wordT = 0.0
        c!!.line = Talk.pick(Talk.R_NO)
    }

    fun update(dt: Double, game: Game?, c: Customer) {
        val was: Double? = c.end
        c.end = num(c.end) + dt
        c.munch(was, c.end)
        if ((num(c.end) < Reviews.EAT)) {
            return
        }
        if ((num(was) < Reviews.EAT)) {
            Sfx.play("angry", null)
            if (!(truthy(Save.data["rude"]))) {
                FX.float("Tap PAY UP! fast, or KICK them OUT!", (CONFIG.W / 2.0), 400.0, "#ffffff", 26.0, 3.0)
                Save.data["rude"] = 1.0
            }
        }
        c.sulk = num(c.sulk) - dt
        c.nag = maxOf(0.0, (num(c.nag) - (dt * 0.7)))
        c.flinch = maxOf(0.0, (c.flinch - dt))
        if ((num(c.sulk) > 0.0)) {
            return
        }
        c.leave(false)
        c.gone_ = "ran"
        c.stay = 0.7
        c.speak(Talk.pick(Talk.R_RUN), 1.6)
        game!!.dodged += 1.0
        game!!.combo = 0.0
        game!!.comboT = 0.0
        Sfx.play("nope", null)
        FX.float("RAN OFF WITHOUT PAYING!", (CONFIG.W / 2.0), 372.0, "#ff7a6a", 28.0, 2.0)
    }

    fun rects(c: Customer): Obj {
        return obj("pay" to arr((num(c.x) - 86.0), 90.0, 84.0, 44.0), "kick" to arr((num(c.x) + 2.0), 90.0, 84.0, 44.0))
    }

    fun tap(game: Game, x: Any?, y: Double?): Boolean {
        for (_c in game.customers) {
            val c = (_c as Customer)
            if (((c.state != "refusing") || (num(c.end) < Reviews.EAT))) {
                continue
            }
            val R: Obj = Talk.rects(c)
            val px: Double = (num(c.x) + ((num(x) - num(c.x)) / CONFIG.folkZoom()))
            val on: (Arr) -> Boolean = { r_: Arr ->
                var r: Arr = r_
                ((((px >= (r.d(0) - 1.0)) && (px <= ((r.d(0) + r.d(2)) + 1.0))) && (num(y) >= (r.d(1) - 8.0))) && (num(y) <= ((r.d(1) + r.d(3)) + 14.0)))
            }
            if (on(R.a("pay"))) {
                Talk.nagging(game, c)
                return true
            }
            if (on(R.a("kick"))) {
                Talk.kick(game, c)
                return true
            }
        }
        return false
    }

    fun nagging(game: Game, c: Customer) {
        c.nag = num(c.nag) + 1.0
        c.flinch = 0.16
        Sfx.play("ding", (0.8 + (0.1 * num(c.nag))))
        FX.puff(c.x, 150.0, "#ffffff", 2.0, 5.0, 30.0)
        if ((num(c.nag) < (Talk.need() - 0.5))) {
            return
        }
        c.gone_ = "paid"
        Sfx.play("cash", null)
        game.pay(c, false)
        c.speak(Talk.pick(Talk.R_PAID), 1.7)
        c.stay = 1.2
        c.end = Reviews.EAT
    }

    fun kick(game: Game, c: Customer) {
        c.leave(false)
        c.gone_ = "kicked"
        c.stay = 0.0
        c.end = 0.0
        c.speak(Talk.pick(Talk.R_KICK), 1.6)
        game.kicked += 1.0
        Secrets.clue("LOSTWALLET")
        Sfx.play("whoosh", null)
        FX.puff(c.x, 200.0, "#ffffff", 10.0, 9.0, 50.0)
        FX.shake = 7.0
        FX.float("KICKED OUT!", c.x, 300.0, "#ffe14d", 32.0, 1.5)
        var first: Boolean = true
        for (_o in game.customers) {
            val o = (_o as Customer)
            if (((o.state == "waiting") && !truthy(o.rude))) {
                o.joy = 1.0
                o.patience = minOf(o.maxPatience, (o.patience + (o.maxPatience * 0.15)))
                if (first) {
                    o.speak(Talk.pick(Talk.BRAVO), 1.5)
                }
                first = false
            }
        }
    }

    fun drawPanel(ctx: Ctx, c: Customer, t: Double) {
        if (((c.state != "refusing") || (num(c.end) < Reviews.EAT))) {
            return
        }
        val k: Double = minOf(1.0, (((num(c.end) - Reviews.EAT) / 0.15) + 0.1))
        val R: Obj = Talk.rects(c)
        val left: Double = maxOf(0.0, ceil(((Talk.need() - 0.5) - num(c.nag))))
        ctx.save()
        ctx.translate(num(c.x), 156.0)
        ctx.scale(k, k)
        ctx.translate((-num(c.x)), -156.0)
        ctx.lineJoin = "round"
        ctx.beginPath()
        ctx.moveTo((num(c.x) - 11.0), 146.0)
        ctx.lineTo(num(c.x), 163.0)
        ctx.lineTo((num(c.x) + 11.0), 146.0)
        ctx.closePath()
        ctx.lineWidth = 7.0
        ctx.strokeStyle = "#c8281e"
        ctx.stroke()
        Art.rr(ctx, (num(c.x) - 91.0), 59.0, 182.0, 90.0, 15.0)
        ctx.stroke()
        ctx.fillStyle = "#ffe4de"
        ctx.fill()
        ctx.beginPath()
        ctx.moveTo((num(c.x) - 10.0), 145.0)
        ctx.lineTo(num(c.x), 160.0)
        ctx.lineTo((num(c.x) + 10.0), 145.0)
        ctx.closePath()
        ctx.fill()
        GUI.fit(ctx, c.line, c.x, 75.0, 17.0, 168.0, "#b81e14", "center")
        val button: (Arr, String, String, String, Double) -> Unit = { r_: Arr, color_: String, label_: String, sub_: String, pop_: Double ->
            var r: Arr = r_
            var color: String = color_
            var label: String = label_
            var sub: String = sub_
            var pop: Double = pop_
            val x: Double = r.d(0)
            val y: Double = r.d(1)
            val w: Double = r.d(2)
            val h: Double = r.d(3)
            ctx.save()
            ctx.translate((x + (w / 2.0)), (y + (h / 2.0)))
            ctx.scale(pop, pop)
            Art.rr(ctx, (((-w) / 2.0) + 1.0), ((-h) / 2.0), (w - 2.0), h, 11.0)
            ctx.lineWidth = 5.0
            ctx.strokeStyle = GUI.INK
            ctx.stroke()
            ctx.fillStyle = GUI.gloss(ctx, color, ((-h) / 2.0), h)
            ctx.fill()
            Sprites.Art_text(ctx, label, 0.0, -7.0, 15.5, "#ffffff", "center", 5.0, 900.0)
            Sprites.Art_text(ctx, sub, 0.0, 11.0, 12.0, "#ffffff", "center", 4.0, 900.0)
            ctx.restore()
        }
        button(R.a("pay"), "#35b52a", "PAY UP!", (if ((left > 1.0)) "tap ${str(left)} times" else "once more!"), (if ((c.flinch > 0.0)) 0.92 else (1.0 + (0.03 * sin((t * 9.0))))))
        button(R.a("kick"), "#e8402a", "KICK OUT", "no money", 1.0)
        GUI.bar(ctx, (num(c.x) - 80.0), 138.0, 160.0, 8.0, (num(c.sulk) / Talk.TIME), "#ff8a2a")
        ctx.restore()
    }
}
