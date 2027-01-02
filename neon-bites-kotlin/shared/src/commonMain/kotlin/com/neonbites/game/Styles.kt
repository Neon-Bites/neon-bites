// Made by tools/convert.js from the game code. Change the game there, not here.
@file:Suppress("ALL", "UNCHECKED_CAST")

package com.neonbites.game

import com.neonbites.engine.*
import kotlin.math.*

object Styles {
    lateinit var LOOKS: Arr
    lateinit var PIECES: Arr
    var piece: Double = 0.0

    fun setup() {
        LOOKS = arr(obj("key" to "", "name" to "CLASSIC", "cost" to 0.0, "pay" to 0.0, "color" to "#b5793a"), obj("key" to "candy", "name" to "CANDY", "cost" to 250.0, "pay" to 0.01, "color" to "#ff6fae"), obj("key" to "galaxy", "name" to "GALAXY", "cost" to 600.0, "pay" to 0.02, "color" to "#7a4ae0"), obj("key" to "neon", "name" to "NEON", "cost" to 1400.0, "pay" to 0.04, "color" to "#12a8c8"), obj("key" to "gold", "name" to "ROYAL GOLD", "cost" to 3000.0, "pay" to 0.06, "color" to "#e8a010"))
        PIECES = arr(obj("key" to "stove", "name" to "STOVE", "icon" to "flame"), obj("key" to "box", "name" to "", "icon" to "clock"), obj("key" to "drinks", "name" to "DRINKS", "icon" to "jar"), obj("key" to "counter", "name" to "COUNTER", "icon" to "plate"), obj("key" to "bin", "name" to "TRASH CAN", "icon" to "trash"))
        piece = 0.0
    }

    fun title(p: Obj): String {
        return (if ((p.s("key") == "box")) CONFIG.keeper() else (if (((p.s("key") == "stove") && ((Save.data["shop"] as String?) == "icecream"))) "MACHINE" else p.s("name")))
    }

    fun worn(piece: String): String {
        return ((((((Save.data["worn"] as Obj?) ?: obj())[str((Save.data["shop"] as String?))] as Obj?) ?: obj())[piece] as String?)).let { _t252 -> if (truthy(_t252)) _t252!! else "" }
    }

    fun has(piece: String, look: String): Boolean {
        return ((look == "") || !(!(truthy((((((Save.data["looks"] as Obj?) ?: obj())[str((Save.data["shop"] as String?))] as Obj?) ?: obj())["${piece}_${look}"] as Double?)))))
    }

    fun cost(look: Obj): Double {
        val su: Obj? = (CONFIG.SHOP_UPGRADES[str((Save.data["shop"] as String?))] as Obj?)
        return (floor(((look.d("cost") * su!!.d("costMult")) / 10.0) + 0.5) * 10.0)
    }

    fun use(piece: String, look: String) {
        val w: Obj? = run { Save.data["worn"] = ((Save.data["worn"] as Obj?) ?: obj()); (Save.data["worn"] as Obj?) }
        val s: Obj? = run { w!![str((Save.data["shop"] as String?))] = ((w!![str((Save.data["shop"] as String?))] as Obj?) ?: obj()); (w!![str((Save.data["shop"] as String?))] as Obj?) }
        s!![piece] = look
        Save.write()
    }

    fun buy(piece: String, look: Obj): Boolean {
        val price: Double = Styles.cost(look)
        if ((Styles.has(piece, look.s("key")) || (num(Save.data["coins"]) < price))) {
            return false
        }
        val l: Obj? = run { Save.data["looks"] = ((Save.data["looks"] as Obj?) ?: obj()); (Save.data["looks"] as Obj?) }
        val s: Obj? = run { l!![str((Save.data["shop"] as String?))] = ((l!![str((Save.data["shop"] as String?))] as Obj?) ?: obj()); (l!![str((Save.data["shop"] as String?))] as Obj?) }
        Save.data["coins"] = num(Save.data["coins"]) - price
        s!!["${piece}_${look.s("key")}"] = 1.0
        Styles.use(piece, look.s("key"))
        return true
    }

    fun bonus(piece: String): Double {
        return (Styles.LOOKS.find { _l, _ ->
            val l = (_l as Obj)
            (l.s("key") == Styles.worn(piece))
        } as Obj?)!!.d("pay")
    }

    fun pay(): Double {
        var n: Double = 1.0
        for (_p in Styles.PIECES) {
            val p = (_p as Obj)
            n += Styles.bonus(p.s("key"))
        }
        return n
    }

    fun percent(n: Double): Double {
        return floor((n * 100.0) + 0.5)
    }

    fun open(app: Any? = null) {
        Styles.piece = 0.0
        if (!(truthy((Save.data["styled"] as Double?)))) {
            Save.data["styled"] = 1.0
            Save.write()
        }
        App.go("styles")
    }

    fun build(ui: Any?, app: Any? = null) {
        val C: Obj = CONFIG.COLORS
        val P: Obj? = (Styles.PIECES[Styles.piece] as Obj?)
        Styles.PIECES.forEach { _p, _i ->
            val p = (_p as Obj)
            val i = num(_i)
            UI.btn((44.0 + (i * 176.0)), 84.0, 168.0, 42.0, Styles.title(p), { 
                Styles.piece = i
                UI.build(null)
            }, (if ((i == Styles.piece)) C.s("yellow") else "#ffffff"), obj("size" to 18.0, "icon" to (if ((Styles.title(p) == "MACHINE")) "bolt" else p.s("icon")), "iconSize" to 13.0))
        }
        Styles.LOOKS.forEach f@{ _l, _i ->
            val l = (_l as Obj)
            val i = num(_i)
            val on: Boolean = (Styles.worn(P!!.s("key")) == l.s("key"))
            val have: Boolean = Styles.has(P!!.s("key"), l.s("key"))
            val price: Double = Styles.cost(l)
            val x: Double = (52.0 + (i * 176.0))
            if (on) {
                return@f
            }
            if (have) {
                UI.btn(x, 368.0, 152.0, 40.0, "USE", { 
                    Styles.use(P!!.s("key"), l.s("key"))
                    Sfx.play("place", null)
                    UI.build(null)
                }, C.s("cyan"), obj("size" to 21.0))
            } else {
                UI.btn(x, 368.0, 152.0, 40.0, GUI.num2(price), { 
                    if (Styles.buy(P!!.s("key"), l)) {
                        Sfx.play("cash", null)
                        UI.build(null)
                    }
                }, C.s("green"), obj("size" to 21.0, "icon" to "coin", "disabled" to (num(Save.data["coins"]) < price)))
            }
            Unit
        }
        UI.btn(370.0, 478.0, 220.0, 52.0, "BACK", { App.go("title") }, "#ffffff", obj("size" to 23.0, "icon" to "back"))
    }

    fun draw(ctx: Ctx, t: Double, TX: String) {
        val P: Obj? = (Styles.PIECES[Styles.piece] as Obj?)
        GUI.box(ctx, 24.0, 40.0, 912.0, 428.0, "STYLES", "#ff4fa0")
        GUI.shade(ctx, 5.0, 2.0, { 
            Art.rr(ctx, 24.0, 6.0, 230.0, 28.0, 14.0)
            ctx.fillStyle = CONFIG.shop()["color"]
            ctx.fill()
        })
        Art.rr(ctx, 24.0, 6.0, 230.0, 28.0, 14.0)
        ctx.lineWidth = 3.0
        ctx.strokeStyle = GUI.INK
        ctx.stroke()
        GUI.fit(ctx, "${str(CONFIG.shop()["name"])} only", 139.0, 20.5, 17.0, 208.0, "#ffffff", "center", 5.0)
        Styles.LOOKS.forEach { _l, _i ->
            val l = (_l as Obj)
            val i = num(_i)
            val x: Double = (44.0 + (i * 176.0))
            val on: Boolean = (Styles.worn(P!!.s("key")) == l.s("key"))
            GUI.card(ctx, x, 138.0, 168.0, 278.0, on)
            GUI.fit(ctx, l.s("name"), (x + 84.0), 157.0, 20.0, 150.0, l.s("color"), "center")
            ctx.save()
            Art.rr(ctx, (x + 8.0), 172.0, 152.0, 150.0, 12.0)
            ctx.fillStyle = SkinArt.lin(ctx, 0.0, 172.0, 0.0, 322.0, arr(arr(0.0, "#9ae4ff"), arr(1.0, "#ffe9b8")))
            ctx.fill()
            ctx.clip()
            Sprites.Art_stylePic(ctx, P!!.s("key"), l.s("key"), (x + 84.0), (247.0 + (if (on) (sin((t * 3.0)) * 2.0) else 0.0)))
            ctx.restore()
            Art.rr(ctx, (x + 8.0), 172.0, 152.0, 150.0, 12.0)
            ctx.lineWidth = 2.5
            ctx.strokeStyle = (if (on) "#4cc832" else "#c98a4a")
            ctx.stroke()
            Sprites.Art_text(ctx, (if ((l.d("pay") > 0.0)) "+${str(Styles.percent(l.d("pay")))}% shells" else "normal pay"), (x + 84.0), 344.0, 17.0, (if ((l.d("pay") > 0.0)) "#2a8a1a" else TX), "center", 0.0, 900.0)
            if (on) {
                GUI.icon(ctx, "check", (x + 50.0), 388.0, 12.0, null)
                Sprites.Art_text(ctx, "IN USE", (x + 98.0), 389.0, 19.0, "#2a8a1a", "center", 0.0, 900.0)
            }
        }
        Sprites.Art_text(ctx, "Your styles here: every order pays +${str(Styles.percent((Styles.pay() - 1.0)))}%", 480.0, 441.0, 19.0, TX, "center", 0.0, 900.0)
    }
}
