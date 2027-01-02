// Made by tools/convert.js from the game code. Change the game there, not here.
@file:Suppress("ALL", "UNCHECKED_CAST")

package com.neonbites.game

import com.neonbites.engine.*
import kotlin.math.*

object UI {
    lateinit var buttons: Arr
    var openT: Double = 0.0
    var mouse: Arr? = null
    var press: Arr? = null
    lateinit var WIDE: Obj
    lateinit var SL: Obj
    lateinit var slide: String
    var awardTab: Double = 0.0
    var page: Double = 0.0
    lateinit var UPG_ICONS: Obj
    var mapX: Double = 0.0
    var mapY: Double = 0.0
    var mapZ: Double? = null
    var MAX_ZOOM: Double = 0.0
    var zoomGoal: Obj? = null
    var friend: Double = 0.0
    var signs: Double = 0.0
    var tapped: Obj? = null
    var shopCard: Obj? = null
    var mapGoal: Any? = null
    var mapT: Double = 0.0
    var age: Double? = null

    fun setup() {
        buttons = arr()
        openT = 0.0
        mouse = (null as Arr?)
        press = (null as Arr?)
        WIDE = obj("welcome" to 1.3, "tutdone" to 1.3, "settings" to 1.34, "confirmReset" to 1.34, "confirmQuit" to 1.34, "code" to 1.34, "levels" to 1.22, "title" to 1.05)
        SL = obj("x" to 306.0, "w" to 288.0, "music" to 222.0, "sound" to 332.0)
        slide = ""
        awardTab = 0.0
        page = 0.0
        UPG_ICONS = obj("speed" to "bolt", "server" to "main", "chef" to "flame", "plates" to "plate", "value" to "coin", "refill" to "soda", "patience" to "heart", "tips" to "jar", "nonstick" to "pan", "fever" to "flame", "keepwarm" to "clock", "autobin" to "trash", "pay" to "happy")
        mapX = 0.0
        mapY = 0.0
        mapZ = 1.0
        MAX_ZOOM = 2.2
        zoomGoal = (null as Obj?)
        friend = -1.0
        signs = 1.0
        tapped = (null as Obj?)
        shopCard = (null as Obj?)
        mapGoal = null
        mapT = 0.0
    }

    fun clock(sec: Double): String {
        val s: Double = ceil(sec)
        return "${str(floor((s / 60.0)))}:${str((s % 60.0)).padStart(2.0.toInt(), "0"[0])}"
    }

    fun btn(x: Double, y: Double, w: Double, h: Double, label: String, onTap: (() -> Unit)?, color_: String? = null, opts: Obj = obj()) {
        val color: String = color_ ?: CONFIG.COLORS.s("pink")
        UI.buttons.push(merged(obj("x" to x, "y" to y, "w" to w, "h" to h, "label" to label, "onTap" to onTap, "color" to color), opts))
    }

    fun barBtn(right: Double, w: Double, label: String, onTap: () -> Unit, opts: Obj) {
        val z: Double = CONFIG.barZoom()
        UI.btn((CONFIG.W - (right * z)), CONFIG.lift(7.0), (w * z), (40.0 * z), label, onTap, "#ff5a4a", opts)
    }

    fun zoom(): Double {
        if (arr("map", "playing", "tutorial", "loading").has(App.screen)) {
            return 1.0
        }
        val most: Double = (if (((App.screen == "levels") && (Save.data.d("unlocked") > 10.0))) 1.05 else (UI.WIDE[App.screen] as Double?).let { _t328 -> if (truthy(_t328)) num(_t328) else 1.03 })
        return minOf((1.0 + (num((CONFIG.VIEW["y"] as Double?)) * 0.004)), most)
    }

    fun px(x: Double?): Double {
        return ((CONFIG.W / 2.0) + ((num(x) - (CONFIG.W / 2.0)) / UI.zoom()))
    }

    fun py(y: Double?): Double {
        return ((CONFIG.H / 2.0) + ((num(y) - (CONFIG.H / 2.0)) / UI.zoom()))
    }

    fun render(ctx: Ctx, app: Any? = null, t: Double) {
        val POP: Arr = arr("levels", "upgrades", "regulars", "reviews", "code", "book", "cheats", "shop", "styles", "awards", "daily", "missions", "settings", "paused", "howto", "confirmReset", "confirmQuit", "results", "welcome", "tutdone")
        val age: Double = (maxOf(0.0, (now() - UI.openT)) / 1000.0)
        UI.age = age
        if (POP.has(App.screen)) {
            GUI.tint(ctx)
        }
        ctx.save()
        val z: Double = UI.zoom()
        if ((z > 1.0)) {
            ctx.translate((CONFIG.W / 2.0), (CONFIG.H / 2.0))
            ctx.scale(z, z)
            ctx.translate(((-CONFIG.W) / 2.0), ((-CONFIG.H) / 2.0))
        }
        if ((POP.has(App.screen) && (age < 0.3))) {
            val k: Double = ((age / 0.3) - 1.0)
            val s: Double = (0.8 + (0.2 * ((1.0 + (((2.7 * k) * k) * k)) + ((1.7 * k) * k))))
            ctx.globalAlpha = minOf(1.0, (age / 0.1))
            ctx.translate((CONFIG.W / 2.0), (CONFIG.H / 2.0))
            ctx.scale(s, s)
            ctx.translate(((-CONFIG.W) / 2.0), ((-CONFIG.H) / 2.0))
        }
        UI.drawScreen(ctx, null, t)
        UI.drawButtons(ctx, t)
        if ((((App.screen == "map") && (UI.mapT < 5.5)) && !(UI.shopCard != null))) {
            ctx.globalAlpha = minOf(1.0, ((5.5 - UI.mapT) * 1.5))
            Art.rr(ctx, 260.0, 66.0, 440.0, 34.0, 17.0)
            ctx.fillStyle = "rgba(80,34,6,.88)"
            ctx.fill()
            ctx.lineWidth = 3.0
            ctx.strokeStyle = "#ffb84a"
            ctx.stroke()
            GUI.fit(ctx, "Tap a restaurant to buy it. Drag to move. Pinch or scroll to zoom.", 480.0, 83.0, 17.5, 415.0, "#ffffff", "center", 0.0, 600.0)
        }
        ctx.restore()
        Secrets.drawParty(ctx)
        Secrets.drawPaper(ctx)
        Eggs.drawNote(ctx)
        val m: Arr? = UI.mouse
    }

    fun drawButtons(ctx: Ctx, t: Double) {
        val now: Double = now()
        val mouse: Arr? = (if ((UI.mouse != null)) arr(UI.px((UI.mouse!![0] as Double?)), UI.py((UI.mouse!![1] as Double?))) else null)
        val over: (Obj, Arr?) -> Boolean? = { b_: Obj, p_: Arr? ->
            var b: Obj = b_
            var p: Arr? = p_
            (if (((((p != null) && (num(p!![0]) >= num(b["x"]))) && (num(p!![0]) <= num(plus(b["x"], b["w"])))) && (num((p!![1] as Double?)) >= num((b["y"] as Double?))))) (num((p!![1] as Double?)) <= (num((b["y"] as Double?)) + num((b["h"] as Double?)))) else (if ((((p != null) && (num(p!![0]) >= num(b["x"]))) && (num(p!![0]) <= num(plus(b["x"], b["w"]))))) (num((p!![1] as Double?)) >= num((b["y"] as Double?))) else (if (((p != null) && (num(p!![0]) >= num(b["x"])))) (num(p!![0]) <= num(plus(b["x"], b["w"]))) else (if ((p != null)) (num(p!![0]) >= num(b["x"])) else null))))
        }
        for (_b in UI.buttons) {
            val b = (_b as Obj)
            if (((b["arrow"] as Arr?) != null)) {
                UI.drawArrow(ctx, b)
                continue
            }
            val squash: Boolean? = (if (((UI.press != null) && ((now - num((UI.press!![2] as Double?))) < 130.0))) over(b, UI.press!!) else (if ((UI.press != null)) ((now - num((UI.press!![2] as Double?))) < 130.0) else null))
            val hot: Boolean? = (if (!((b["disabled"] as Boolean?) == true)) over(b, mouse) else false)
            val k: Double = (if ((squash == true)) 0.92 else (if ((hot == true)) 1.035 else (if (((b["pulse"] as Boolean?) == true)) (1.0 + (0.02 * sin((t * 4.0)))) else 1.0)))
            ctx.save()
            ctx.translate((num(b["x"]) + (num(b["w"]) / 2.0)), (num((b["y"] as Double?)) + (num((b["h"] as Double?)) / 2.0)))
            ctx.scale(k, k)
            ctx.translate(((-(num(b["x"]))) - (num(b["w"]) / 2.0)), ((-(num((b["y"] as Double?)))) - (num((b["h"] as Double?)) / 2.0)))
            if (((b["draw"] as ((Ctx, Obj) -> Unit)?) != null)) {
                ((b["draw"] as ((Ctx, Obj) -> Unit)?)!!)(ctx, b)
            } else {
                GUI.Art_button(ctx, b["x"], (b["y"] as Double?), b["w"], (b["h"] as Double?), (b["label"] as String?), (b["size"] as Double?).let { _t330 -> if (truthy(_t330)) num(_t330) else 26.0 }, (b["color"] as String?), (b["disabled"] as Boolean?), b)
            }
            if ((((b["alert"] as Boolean?) == true) && (App.screen == "map"))) {
                UI.drawAlert(ctx, b, t)
            }
            ctx.restore()
        }
        if ((App.screen != "map")) {
            for (_b in UI.buttons) {
                val b = (_b as Obj)
                if (((b["alert"] as Boolean?) == true)) {
                    UI.drawAlert(ctx, b, t)
                }
            }
        }
    }

    fun drawAlert(ctx: Ctx, b: Obj, t: Double) {
        val s: Double = maxOf(17.0, minOf(26.0, (num((b["h"] as Double?)) * 0.55)))
        GUI.alert(ctx, (num(plus(b["x"], b["w"])) - 5.0), (num((b["y"] as Double?)) + 4.0), t, s)
    }

    fun hit(x: Any?, y: Double?): Obj? {
        val list: Arr = UI.buttons.slice().reverse().filter { _b, _ ->
            val b = (_b as Obj)
            (!((b["disabled"] as Boolean?) == true) || ((b["arrow"] as Arr?) != null))
        }
        val on: (Double) -> Obj? = { p_: Double ->
            var p: Double = p_
            (list.find { _b, _ ->
                val b = (_b as Obj)
                (((((!truthy(p) || ((b["pad"] as Boolean?) == true)) && (num(x) >= (num(b["x"]) - p))) && (num(x) <= num(plus(plus(b["x"], b["w"]), p)))) && (num(y) >= (num((b["y"] as Double?)) - p))) && (num(y) <= ((num((b["y"] as Double?)) + num((b["h"] as Double?))) + p)))
            } as Obj?)
        }
        return (on(0.0) ?: on(12.0))
    }

    fun tap(x: Any?, y: Double?): Boolean {
        val b: Obj? = UI.hit(x, y)
        if ((!(b != null) || ((b!!["arrow"] as Arr?) != null))) {
            return false
        }
        UI.press = arr(x, y, now())
        Sfx.play("tap", null)
        (b!!["onTap"] as (() -> Unit)?)!!()
        return true
    }

    fun drawArrow(ctx: Ctx, b: Obj) {
        val _t331 = (b["arrow"] as Arr?)!!
        val dx: Double = _t331.d(0)
        val dy: Double = _t331.d(1)
        val h: Obj? = App.hold
        val down: Boolean? = (if (((h != null) && !((b["disabled"] as Boolean?) == true))) (if (truthy(dx)) ((h!!["dx"] as Double?) == dx) else ((h!!["dy"] as Double?) == dy)) else (if ((h != null)) !((b["disabled"] as Boolean?) == true) else null))
        val k: Double = (if ((down == true)) 0.92 else 1.0)
        ctx.save()
        if (((b["disabled"] as Boolean?) == true)) {
            ctx.globalAlpha = 0.4
        }
        ctx.translate((num(b["x"]) + (num(b["w"]) / 2.0)), (num((b["y"] as Double?)) + (num((b["h"] as Double?)) / 2.0)))
        ctx.scale(k, k)
        GUI.Art_button(ctx, ((-(num(b["w"]))) / 2.0), ((-(num((b["h"] as Double?)))) / 2.0), b["w"], (b["h"] as Double?), "", 10.0, (b["color"] as String?), (b["disabled"] as Boolean?))
        ctx.translate(0.0, -3.0)
        ctx.rotate(atan2(dy, dx))
        ctx.beginPath()
        ctx.moveTo(13.0, 0.0)
        ctx.lineTo(-10.0, -17.0)
        ctx.lineTo(-10.0, 17.0)
        ctx.closePath()
        ctx.lineJoin = "round"
        ctx.lineWidth = 9.0
        ctx.strokeStyle = "#5a2a0a"
        ctx.stroke()
        ctx.lineWidth = 3.0
        ctx.fillStyle = "#ffffff"
        ctx.strokeStyle = ctx.fillStyle
        ctx.stroke()
        ctx.fill()
        ctx.restore()
    }

    fun hud(ctx: Ctx, g: Game, t: Double) {
        val z: Double = CONFIG.barZoom()
        ctx.save()
        ctx.translate(0.0, (-(num((CONFIG.VIEW["y"] as Double?)))))
        ctx.scale(z, z)
        UI.drawBar(ctx, g, t, (CONFIG.W / z))
        ctx.restore()
    }

    fun drawBar(ctx: Ctx, g: Game, t: Double, W: Double) {
        val V: Obj = CONFIG.VIEW
        val row: Double = 27.0
        val ex: Double = (if ((num(V["x"]) > 0.0)) (num(V["x"]) + 30.0) else 0.0)
        val bar: (Double, Double, Double, Double) -> Unit = { d_: Double, y_: Double, h_: Double, r_: Double ->
            var d: Double = d_
            var y: Double = y_
            var h: Double = h_
            var r: Double = r_
            Art.rr(ctx, (d - ex), y, ((W - (2.0 * d)) + (2.0 * ex)), h, r)
        }
        GUI.shade(ctx, 8.0, 3.0, { 
            bar(6.0, 5.0, 44.0, 20.0)
            ctx.fillStyle = "#e07a14"
            ctx.fill()
        })
        bar(6.0, 5.0, 44.0, 20.0)
        ctx.fillStyle = SkinArt.lin(ctx, 0.0, 5.0, 0.0, 49.0, arr(arr(0.0, "#ffd27a"), arr(0.5, "#ffa53a"), arr(0.54, "#f89428"), arr(1.0, "#e67818")))
        ctx.fill()
        bar(10.0, 8.5, 37.0, 16.0)
        ctx.lineWidth = 2.0
        ctx.strokeStyle = "rgba(255,255,255,.5)"
        ctx.stroke()
        bar(6.0, 5.0, 44.0, 20.0)
        ctx.lineWidth = 3.5
        ctx.strokeStyle = GUI.INK
        ctx.stroke()
        ctx.beginPath()
        ctx.arc(32.0, row, 21.0, 0.0, 7.0)
        ctx.fillStyle = GUI.gloss(ctx, "#2a9cf0", 6.0, 42.0)
        ctx.fill()
        ctx.lineWidth = 3.5
        ctx.strokeStyle = GUI.INK
        ctx.stroke()
        ctx.beginPath()
        ctx.arc(32.0, row, 17.0, 0.0, 7.0)
        ctx.lineWidth = 2.0
        ctx.strokeStyle = "rgba(255,255,255,.6)"
        ctx.stroke()
        Sprites.Art_text(ctx, "LEVEL", 32.0, (row - 9.0), 8.5, "#ffffff", "center", 2.0, 900.0)
        GUI.fit(ctx, "${str(g.level)}", 32.0, (row + 5.0), 21.0, 28.0, "#ffffff", "center", 4.0)
        val was: Double = (if (truthy(g.shown)) num(g.shown) else 0.0)
        g.shown = (if ((abs((g.earned - was)) < 0.6)) g.earned else (was + ((g.earned - was) * 0.14)))
        val x0: Double = 80.0
        val bw: Double = 232.0
        val S: Arr = CONFIG.starsAt
        val q: Double = (num(g.shown) / g.target)
        val full: Double = (if ((q < S.d(0))) ((q / S.d(0)) * 0.62) else (if ((q < S.d(1))) (0.62 + ((0.19 * (q - S.d(0))) / (S.d(1) - S.d(0)))) else (0.81 + ((0.19 * (q - S.d(1))) / (S.d(2) - S.d(1))))))
        val pass: Boolean = (g.earned >= g.target)
        GUI.bar(ctx, x0, (row - 13.0), bw, 26.0, full, (if (pass) "#4cc832" else "#ffb81e"))
        GUI.icon(ctx, "coin", x0, row, (18.0 * (if ((g.shown != g.earned)) 1.12 else 1.0)), null)
        Sprites.Art_text(ctx, GUI.num2(g.shown), (x0 + 26.0), (row + 1.0), 19.0, "#ffffff", "left", 4.0, 900.0)
        val tx: Double = ((x0 + 32.0) + GUI.width(ctx, GUI.num2(g.shown), 19.0))
        if ((tx < (x0 + 112.0))) {
            GUI.fit(ctx, "/ ${GUI.num2(g.target)}", tx, (row + 2.0), 14.0, ((x0 + 122.0) - tx), "#ffe9c4", "left", 3.0)
        }
        CONFIG.starsAt.forEach { _k, _i ->
            val k = num(_k)
            val i = num(_i)
            val on: Boolean = (g.earned >= (k * g.target))
            GUI.icon(ctx, "star", ((x0 + 2.0) + ((bw - 12.0) * num((arr(0.62, 0.81, 1.0)[i] as Double?)))), (row - 1.0), (if (on) (13.0 + sin(((t * 5.0) + i))) else 11.0), !on)
        }
        Boosts.drawSign(ctx, t, g)
        val low: Boolean = (g.time < 15.0)
        val beat: Double = (if (low) (1.0 + (0.08 * sin((t * 12.0)))) else 1.0)
        GUI.bar(ctx, 346.0, (row - 13.0), 92.0, 26.0, (if ((low || g.rush)) 1.0 else 0.0), (if (low) "#e8382c" else "#d8309a"))
        GUI.icon(ctx, "clock", 348.0, row, (18.0 * beat), null)
        Sprites.Art_text(ctx, UI.clock(g.time), 400.0, (row + 1.0), 19.0, "#ffffff", "center", 4.0, 900.0)
        val gx: Double = 468.0
        val gw: Double = ((W - 76.0) - gx)
        val hot: Boolean = (g.fever > 0.0)
        val grad: Grad = SkinArt.lin(ctx, gx, 0.0, (gx + gw), 0.0, (if (hot) arr(arr(0.0, "#ff4fa0"), arr(((t * 0.7) % 1.0), "#ffd23f"), arr(1.0, "#ff4fa0")) else arr(arr(0.0, "#ffd23f"), arr(0.6, "#ff8a1a"), arr(1.0, "#ff3a3a"))))
        GUI.bar(ctx, gx, (row - 13.0), gw, 26.0, (g.heat / 100.0), grad)
        GUI.icon(ctx, "flame", (gx + 2.0), (row - 1.0), (if (hot) (21.0 + (2.0 * sin((t * 12.0)))) else 18.0), null)
        val combo: Boolean = (g.combo > 0.0)
        val mid: Double = ((gx + ((gw - (if (combo) 96.0 else 0.0)) / 2.0)) + 8.0)
        GUI.fit(ctx, (if (hot) "FEVER! DOUBLE TIPS  ${str(ceil(g.fever))}s" else "HEAT"), mid, (row + 1.0), (if (hot) 17.0 else 15.0), (gw - (if (combo) 140.0 else 50.0)), "#ffffff", "center", 4.0)
        if (combo) {
            val mult: Double = minOf(g.comboMax, (1.0 + (g.combo * g.comboStep)))
            val cx: Double = ((gx + gw) - 94.0)
            val k: Double = maxOf(0.0, minOf(1.0, (g.comboT / CONFIG.COMBO_WINDOW)))
            Art.rr(ctx, cx, (row - 12.0), 92.0, 24.0, 12.0)
            ctx.fillStyle = GUI.gloss(ctx, "#ff4f9a", (row - 12.0), 24.0)
            ctx.fill()
            ctx.lineWidth = 2.5
            ctx.strokeStyle = GUI.INK
            ctx.stroke()
            GUI.fit(ctx, "COMBO x${fixed(mult, 2.0).replace(Regex("0\$"), "")}", (cx + 46.0), (row - 1.0), 14.0, 82.0, "#ffffff", "center", 3.0)
            ctx.fillStyle = "#ffe45a"
            ctx.fillRect((cx + 12.0), (row + 7.0), (68.0 * k), 2.5)
        }
    }

    fun build(app: Any? = null) {
        UI.buttons = arr()
        val C: Obj = CONFIG.COLORS
        val W: Double = CONFIG.W
        val H: Double = CONFIG.H
        val col: Double = 600.0
        val cw: Double = 300.0
        when (App.screen) {
            "title" -> {
                Awards.check(null)
                UI.btn(col, 78.0, cw, 84.0, "PLAY", { App.loadLevel(Save.data.d("unlocked")) }, C.s("green"), obj("size" to 40.0, "icon" to "play", "iconSize" to 22.0, "sub" to "LEVEL ${str(Save.data.d("unlocked"))}", "pulse" to true))
                arr(arr("MAP", "map", C.s("yellow"), { App.openMap() }, UI.canBuyShop()), arr("UPGRADES", "upgrade", C.s("cyan"), { App.go("upgrades") }, UI.canUpgrade()), arr("LEVELS", "levels", "#a86af0", { 
                    UI.page = floor(((Save.data.d("unlocked") - 1.0) / 12.0))
                    App.go("levels")
                })).forEach { _t332, _i ->
                    val _t333 = (_t332 as Arr)
                    val l: String = _t333.s(0)
                    val icon: String = _t333.s(1)
                    val c: String = _t333.s(2)
                    val f: () -> Unit = (_t333[3] as () -> Unit)
                    val alert: Boolean? = (_t333[4] as Boolean?)
                    val i = num(_i)
                    UI.btn((col + (i * 103.0)), 174.0, 94.0, 92.0, l, f, c, obj("size" to 17.0, "icon" to icon, "tile" to true, "alert" to alert))
                }
                CONFIG.DIFFICULTY.entries().forEach { _t334, _i ->
                    val _t335 = (_t334 as Arr)
                    val k: String = _t335.s(0)
                    val d: Obj = _t335.o(1)
                    val i = num(_i)
                    val on: Boolean = (CONFIG.diff() == d)
                    UI.btn(((col + 14.0) + (i * 92.0)), 312.0, 88.0, 38.0, d.s("label"), { 
                        Save.data["difficulty"] = k
                        Sprites.CONFIG_useShop((Save.data["shop"] as String?))
                        Save.write()
                        UI.build(null)
                    }, (if (on) (arr(C.s("green"), C.s("yellow"), C.s("red"))[i] as String?) else "#ffffff"), obj("size" to 17.0))
                }
                UI.btn(col, 402.0, 90.0, 52.0, "SHOP", { App.go("shop") }, "#ff8a1a", obj("size" to 20.0, "icon" to "coin", "iconSize" to 13.0))
                UI.btn((col + 96.0), 402.0, 96.0, 52.0, "STYLES", { Styles.open(null) }, "#a86af0", obj("size" to 18.0, "icon" to "star", "iconSize" to 12.0, "alert" to !(truthy((Save.data["styled"] as Double?)))))
                UI.btn((col + 198.0), 402.0, 102.0, 52.0, "REGULARS", { 
                    UI.friend = -1.0
                    App.go("regulars")
                }, C.s("pink"), obj("size" to 15.0, "icon" to "heart", "iconSize" to 11.0, "alert" to Regulars.news()))
                UI.btn(col, 462.0, 162.0, 46.0, "ACHIEVEMENTS", { 
                    Awards.check(null)
                    App.go("awards")
                }, C.s("yellow"), obj("size" to 17.0, "icon" to "trophy", "iconSize" to 13.0, "alert" to Awards.ready()))
                UI.btn((col + 170.0), 462.0, 130.0, 46.0, "TUTORIAL", { Tutorial.start(null) }, C.s("cyan"), obj("size" to 19.0, "icon" to "help"))
                UI.btn(169.0, 336.0, 262.0, 34.0, "WHAT CUSTOMERS THINK", { Reviews.open(null) }, "#ffffff", obj("draw" to { _a0: Ctx, _a1: Obj -> UI.drawNothing(_a0, _a1) }))
                UI.btn(24.0, 478.0, 54.0, 54.0, "", { UI.openSettings(null) }, C.s("cyan"), obj("icon" to "gear", "round" to true, "alert" to Secrets.news()))
                UI.btn(24.0, 354.0, 130.0, 52.0, "MISSIONS", { Missions.open(null, "title") }, "#12a8a0", obj("size" to 17.0, "icon" to "mission", "iconSize" to 15.0, "alert" to Missions.anyReady()))
                UI.btn(24.0, 414.0, 130.0, 52.0, "TODAY", { App.go("daily") }, "#a86af0", obj("size" to 22.0, "icon" to "gift", "iconSize" to 17.0, "alert" to Daily.news()))
                UI.btn(90.0, 485.0, 104.0, 42.0, "RESET", { App.go("confirmReset") }, "#ffffff", obj("size" to 17.0, "icon" to "retry"))
            }
            "map" -> {
                if ((UI.shopCard != null)) {
                    UI.buildCard(null)
                } else {
                    val V: Obj = CONFIG.VIEW
                    val ex: Double = CONFIG.edgeX()
                    val top: Double = (-(num((V["y"] as Double?))))
                    val low: Double = (H + num((V["y"] as Double?)))
                    UI.setSigns()
                    for (_t336 in UI.shopList()) {
                        val _t337 = (_t336 as Arr)
                        val id: String = _t337.s(0)
                        val sh: Obj = _t337.o(1)
                        if (!(truthy(UI.signLevel(id, sh)))) {
                            continue
                        }
                        val own: Boolean = Save.owns(id)
                        val cur: Boolean = ((Save.data["shop"] as String?) == id)
                        val can: Boolean = (num(Save.data["coins"]) >= num(sh["cost"]))
                        val k: Double = UI.tagScale()
                        val x: Double = (((num((sh["map"] as Obj?)!!["x"]) - UI.mapX) * num(UI.mapZ)) - (54.0 * k))
                        val y: Double = ((((num(((sh["map"] as Obj?)!!["y"] as Double?)) - UI.mapY) * num(UI.mapZ)) + (27.0 * num(UI.mapZ))) + (39.0 * k))
                        if ((((((x < ((-108.0 * k) - num(V["x"]))) || (x > (W + num(V["x"])))) || (y < ((-36.0 * k) - num((V["y"] as Double?))))) || (y > (H + num((V["y"] as Double?))))) || ((y < (62.0 - num((V["y"] as Double?)))) && ((x < (310.0 - ex)) || (x > ((W - 300.0) + ex)))))) {
                            continue
                        }
                        val label: String = (if (cur) "HERE" else (if (own) "GO" else "${(if (can) "BUY " else "")}${CONFIG.CURRENCY}${GUI.num2(sh["cost"])}"))
                        UI.btn(x, y, (108.0 * k), (34.0 * k), label, { 
                            if (own) {
                                if (!cur) {
                                    Save.switchShop(id)
                                }
                                App.go("title")
                            } else {
                                UI.openCard(id)
                            }
                        }, (if (cur) C.s("green") else (if (own) C.s("cyan") else (if (can) C.s("yellow") else "#b5a999"))), obj("size" to (18.0 * k), "alert" to (!own && can), "pad" to true))
                    }
                    UI.btn((20.0 - ex), (low - 64.0), 150.0, 50.0, "BACK", { App.go("title") }, "#ffffff", obj("size" to 21.0, "icon" to "back"))
                    val arrow: (Double, Double, Double, Double, Double, Double, Boolean) -> Unit = { x_: Double, y_: Double, w_: Double, h_: Double, dx_: Double, dy_: Double, end_: Boolean ->
                        var x: Double = x_
                        var y: Double = y_
                        var w: Double = w_
                        var h: Double = h_
                        var dx: Double = dx_
                        var dy: Double = dy_
                        var end: Boolean = end_
                        UI.btn(x, y, w, h, "", (null as (() -> Unit)?), C.s("yellow"), obj("arrow" to arr(dx, dy), "disabled" to end))
                    }
                    val _t338 = UI.clampMap(-1000000000.0, -1000000000.0)
                    val x0: Double = _t338.d(0)
                    val y0: Double = _t338.d(1)
                    val _t339 = UI.clampMap(1000000000.0, 1000000000.0)
                    val x1: Double = _t339.d(0)
                    val y1: Double = _t339.d(1)
                    arrow((10.0 - ex), 228.0, 60.0, 84.0, -1.0, 0.0, (UI.mapX <= (x0 + 0.01)))
                    arrow(((W - 70.0) + ex), 228.0, 60.0, 84.0, 1.0, 0.0, (UI.mapX >= (x1 - 0.01)))
                    arrow(((W / 2.0) - 42.0), (top + 8.0), 84.0, 56.0, 0.0, -1.0, (UI.mapY <= (y0 + 0.01)))
                    arrow(((W / 2.0) - 42.0), (low - 64.0), 84.0, 56.0, 0.0, 1.0, (UI.mapY >= (y1 - 0.01)))
                    val goal: String? = UI.nextShop()
                    if (truthy(goal)) {
                        UI.btn((180.0 - ex), (low - 62.0), 248.0, 48.0, "", { UI.openCard(goal!!) }, C.s("yellow"), obj("draw" to { _a0: Ctx, _a1: Obj -> UI.drawGoal(_a0, _a1) }, "goal" to goal!!, "alert" to (num(Save.data["coins"]) >= num((CONFIG.SHOPS[goal!!] as Obj?)!!["cost"]))))
                    }
                    val z: Double? = ((UI.zoomGoal ?: obj("z" to UI.mapZ))["z"] as Double?)
                    UI.btn(((W - 148.0) + ex), (low - 68.0), 64.0, 56.0, "", { UI.zoomMap((1.0 / 1.35)) }, C.s("cyan"), obj("icon" to "minus", "disabled" to (num(z) <= (UI.minZoom() + 0.001))))
                    UI.btn(((W - 78.0) + ex), (low - 68.0), 64.0, 56.0, "", { UI.zoomMap(1.35) }, C.s("cyan"), obj("icon" to "plus", "disabled" to (num(z) >= (UI.MAX_ZOOM - 0.001))))
                }
            }
            "welcome" -> {
                UI.btn(436.0, 346.0, 198.0, 58.0, "SHOW ME HOW", { Tutorial.start(null) }, C.s("green"), obj("size" to 21.0, "icon" to "play", "pulse" to true))
                UI.btn(646.0, 346.0, 100.0, 58.0, "SKIP", { Tutorial.skip() }, "#ffffff", obj("size" to 21.0))
            }
            "tutorial" -> {
                UI.barBtn(66.0, 56.0, "SKIP", { Tutorial.skip() }, obj("size" to (16.0 * CONFIG.barZoom())))
            }
            "tutdone" -> {
                UI.btn(426.0, 332.0, 328.0, 54.0, "PLAY LEVEL ${str(Save.data.d("unlocked"))}", { App.loadLevel(Save.data.d("unlocked")) }, C.s("green"), obj("size" to 24.0, "icon" to "play", "pulse" to true))
                UI.btn(426.0, 394.0, 166.0, 48.0, "TRIAL AGAIN", { Tutorial.start(true) }, C.s("yellow"), obj("size" to 18.0, "icon" to "retry"))
                UI.btn(600.0, 394.0, 154.0, 48.0, "MAIN MENU", { App.go("title") }, "#ffffff", obj("size" to 18.0, "icon" to "home"))
            }
            "daily" -> {
                Daily.build(null, null)
            }
            "missions" -> {
                Missions.build(null, null)
            }
            "reviews" -> {
                Reviews.build(null, null)
            }
            "code" -> {
                Secrets.build(null, null)
            }
            "book" -> {
                Secrets.buildBook(null, null)
            }
            "cheats" -> {
                Secrets.buildCheats(null, null)
            }
            "styles" -> {
                Styles.build(null, null)
            }
            "awards" -> {
                Awards.TIERS.forEach { _T, _i ->
                    val T = (_T as Obj)
                    val i = num(_i)
                    UI.btn((168.0 + (i * 212.0)), 88.0, 200.0, 38.0, T.s("name"), { 
                        UI.awardTab = i
                        UI.build(null)
                    }, (if ((i == UI.awardTab)) T.s("color") else "#ffffff"), obj("size" to 20.0, "alert" to ((i != UI.awardTab) && Awards.readyIn(i))))
                }
                Awards.LIST.filter { _a, _ ->
                    val a = (_a as Obj)
                    (a.d("tier") == UI.awardTab)
                }.forEach { _a, _i ->
                    val a = (_a as Obj)
                    val i = num(_i)
                    if ((Awards.state(a) == 1.0)) {
                        UI.btn(((42.0 + ((i % 3.0) * 296.0)) + 12.0), ((134.0 + (floor((i / 3.0)) * 122.0)) + 76.0), 262.0, 34.0, "GET PRIZE", { 
                            if (Awards.claim(a)) {
                                Sfx.play("award", null)
                                UI.build(null)
                            }
                        }, C.s("green"), obj("size" to 19.0, "icon" to "trophy", "pulse" to true))
                    }
                }
                Boosts.PRIZES.forEach { _b, _i ->
                    val b = (_b as Obj)
                    val i = num(_i)
                    val on: Boolean = ((Save.data["armed"] as String?) == b.s("key"))
                    UI.btn(((42.0 + (i * 443.0)) + 332.0), 394.0, 90.0, 40.0, (if (on) "ON" else "USE"), { 
                        Boosts.toggle(b.s("key"))
                        UI.build(null)
                    }, (if (on) C.s("green") else C.s("yellow")), obj("size" to 20.0, "disabled" to !(truthy(Boosts.have(b.s("key"))))))
                }
                UI.btn(370.0, 478.0, 220.0, 52.0, "BACK", { App.go("title") }, "#ffffff", obj("size" to 23.0, "icon" to "back"))
            }
            "shop" -> {
                Boosts.ITEMS.forEach { _b, _i ->
                    val b = (_b as Obj)
                    val i = num(_i)
                    val full: Boolean = (Boosts.have(b.s("key")) >= Boosts.MAX)
                    UI.btn((78.0 + (i * 280.0)), 288.0, 244.0, 42.0, (if (full) "FULL" else GUI.num2(Boosts.cost(b))), { 
                        if (Boosts.buy(b)) {
                            Sfx.play("cash", null)
                            UI.build(null)
                        }
                    }, C.s("green"), obj("disabled" to !Boosts.canBuy(b), "size" to 24.0, "icon" to (if (full) "check" else "coin")))
                }
                UI.btn(370.0, 404.0, 220.0, 52.0, "BACK", { App.go("title") }, "#ffffff", obj("size" to 23.0, "icon" to "back"))
            }
            "regulars" -> {
                if ((UI.friend >= 0.0)) {
                    UI.btn(370.0, 444.0, 220.0, 52.0, "BACK", { 
                        UI.friend = -1.0
                        UI.build(null)
                    }, "#ffffff", obj("size" to 23.0, "icon" to "back"))
                } else {
                    Regulars.here().forEach { _i, _k ->
                        val i = num(_i)
                        val k = num(_k)
                        val r: Obj? = (Regulars.LIST[i] as Obj?)
                        if (truthy(Regulars.visits(i))) {
                            UI.btn((42.0 + ((k % 3.0) * 296.0)), (76.0 + (floor((k / 3.0)) * 96.0)), 286.0, 90.0, r!!.s("name"), { 
                                UI.friend = i
                                Regulars.read(i)
                                UI.build(null)
                            }, "#ffffff", obj("draw" to { _a0: Ctx, _a1: Obj -> UI.drawNothing(_a0, _a1) }, "alert" to Regulars.fresh(i)))
                        }
                    }
                    UI.btn(370.0, 478.0, 220.0, 52.0, "BACK", { App.go("title") }, "#ffffff", obj("size" to 23.0, "icon" to "back"))
                }
            }
            "confirmReset" -> {
                UI.btn(300.0, 318.0, 172.0, 60.0, "ERASE", { 
                    Save.reset()
                    App.go("title")
                }, C.s("red"), obj("size" to 24.0, "icon" to "trash"))
                UI.btn(488.0, 318.0, 172.0, 60.0, "KEEP", { App.go("title") }, C.s("green"), obj("size" to 24.0, "icon" to "check"))
            }
            "levels" -> {
                val pages: Double = maxOf(1.0, ceil(((Save.data.d("unlocked") + 2.0) / 12.0)))
                UI.page = maxOf(0.0, minOf((pages - 1.0), UI.page))
                for (_i in 0 until 12) {
                    val i = _i.toDouble()
                    val lv: Double = (((UI.page * 12.0) + i) + 1.0)
                    val x: Double = (126.0 + ((i % 6.0) * 120.0))
                    val y: Double = (128.0 + (floor((i / 6.0)) * 146.0))
                    val open: Boolean = (lv <= Save.data.d("unlocked"))
                    UI.btn(x, y, 108.0, 128.0, "${str(lv)}", { App.loadLevel(lv) }, (if ((lv == Save.data.d("unlocked"))) C.s("green") else "#ffb31a"), obj("disabled" to !open, "stars" to (Save.data.o("stars")[str(lv)] as Double?).let { _t343 -> if (truthy(_t343)) num(_t343) else 0.0 }, "draw" to { _a0: Ctx, _a1: Obj -> UI.drawLevel(_a0, _a1) }, "pulse" to (lv == Save.data.d("unlocked"))))
                }
                if ((UI.page > 0.0)) {
                    UI.btn(34.0, 240.0, 56.0, 56.0, "", { 
                        UI.page -= 1.0
                        UI.build(null)
                    }, C.s("cyan"), obj("icon" to "prev", "round" to true))
                }
                if ((UI.page < (pages - 1.0))) {
                    UI.btn((W - 90.0), 240.0, 56.0, 56.0, "", { 
                        UI.page += 1.0
                        UI.build(null)
                    }, C.s("cyan"), obj("icon" to "next", "round" to true))
                }
                UI.btn(380.0, 456.0, 200.0, 54.0, "BACK", { App.go("title") }, "#ffffff", obj("size" to 24.0, "icon" to "back"))
            }
            "playing" -> {
                UI.barBtn(60.0, 48.0, "", { App.go("paused") }, obj("icon" to "pause"))
            }
            "paused" -> {
                UI.btn(330.0, 184.0, 300.0, 66.0, "RESUME", { App.go("playing") }, C.s("green"), obj("size" to 30.0, "icon" to "play", "pulse" to true))
                UI.btn(330.0, 260.0, 300.0, 52.0, "RESTART LEVEL", { App.loadLevel(App.game!!.level, (App.game!!.twist != "")) }, C.s("yellow"), obj("size" to 22.0, "icon" to "retry"))
                UI.btn(330.0, 322.0, 300.0, 52.0, "HOW TO PLAY", { App.go("howto") }, C.s("cyan"), obj("size" to 22.0, "icon" to "help"))
                UI.btn(330.0, 384.0, 146.0, 52.0, "SETTINGS", { UI.openSettings(null) }, "#a86af0", obj("size" to 18.0, "icon" to "gear"))
                UI.btn(484.0, 384.0, 146.0, 52.0, "MAIN MENU", { App.go("confirmQuit") }, C.s("pink"), obj("size" to 18.0, "icon" to "home"))
            }
            "settings" -> {
                UI.btn(618.0, 196.0, 92.0, 48.0, (if (Sfx.musicOff) "OFF" else "ON"), { 
                    Save.flipMusic()
                    UI.build(null)
                }, (if (Sfx.musicOff) "#ffffff" else C.s("green")), obj("size" to 22.0))
                UI.btn(618.0, 306.0, 92.0, 48.0, (if (Sfx.muted) "OFF" else "ON"), { 
                    Save.flipSound()
                    UI.build(null)
                    Sfx.play("ding", null)
                }, (if (Sfx.muted) "#ffffff" else C.s("green")), obj("size" to 22.0))
                UI.btn((if ((App.from == "title")) 254.0 else 370.0), 410.0, 220.0, 54.0, "BACK", { App.go(App.from) }, "#ffffff", obj("size" to 24.0, "icon" to "back"))
                if ((App.from == "title")) {
                    UI.btn(486.0, 410.0, 220.0, 54.0, "SECRET CODE", { Secrets.open(null) }, "#a86af0", obj("size" to 21.0, "icon" to "lock", "alert" to Secrets.news()))
                }
            }
            "confirmQuit" -> {
                UI.btn(262.0, 318.0, 210.0, 60.0, "MAIN MENU", { App.go("title") }, C.s("pink"), obj("size" to 22.0, "icon" to "home"))
                UI.btn(488.0, 318.0, 210.0, 60.0, "KEEP PLAYING", { App.go("paused") }, C.s("green"), obj("size" to 21.0, "icon" to "play"))
            }
            "howto" -> {
                UI.btn(380.0, 474.0, 200.0, 52.0, "BACK", { App.go("paused") }, "#ffffff", obj("size" to 24.0, "icon" to "back"))
            }
            "results" -> {
                val g: Game? = App.game
                val won: Boolean = (g!!.earned >= g!!.target)
                var y: Double = (if (won) 112.0 else 142.0)
                if (won) {
                    UI.btn(622.0, y, 264.0, 76.0, "NEXT LEVEL", { App.loadLevel((g!!.level + 1.0)) }, C.s("green"), obj("size" to 28.0, "icon" to "play", "pulse" to true))
                    y += 90.0
                }
                UI.btn(622.0, y, 264.0, 64.0, "PLAY AGAIN", { App.loadLevel(g!!.level, ((g!!.twist != "") && !won)) }, C.s("yellow"), obj("size" to 24.0, "icon" to "retry", "pulse" to !won))
                y += 78.0
                UI.btn(622.0, y, 264.0, 64.0, "UPGRADES", { App.go("upgrades") }, C.s("cyan"), obj("size" to 24.0, "icon" to "upgrade", "alert" to UI.canUpgrade()))
                y += 78.0
                val prize: Boolean = Missions.anyReady()
                UI.btn(622.0, y, (if (prize) 128.0 else 264.0), 54.0, (if (prize) "MENU" else "MAIN MENU"), { App.go("title") }, "#ffffff", obj("size" to 20.0, "icon" to "home", "alert" to (UI.canBuyShop() || Awards.ready())))
                if (prize) {
                    UI.btn(758.0, y, 128.0, 54.0, "MISSION", { Missions.open(null, "results") }, "#12a8a0", obj("size" to 16.0, "icon" to "mission", "iconSize" to 13.0, "alert" to true, "pulse" to true))
                }
            }
            "upgrades" -> {
                CONFIG.shopUpgrades().forEach f@{ _t344, _i ->
                    val _t345 = (_t344 as Arr)
                    val key: String? = (_t345[0] as String?)
                    val u: Obj = _t345.o(1)
                    val i = num(_i)
                    val lvl: Double = Save.upg(key)
                    val max: Boolean = (lvl >= u.a("costs").len)
                    val cost: Double? = (u.a("costs")[lvl] as Double?)
                    if ((max || CONFIG.barred(key))) {
                        return@f
                    }
                    val _t346 = UI.upgSpot(i)
                    val x: Double = _t346.d(0)
                    var y: Double = _t346.d(1)
                    val w: Double = _t346.d(2)
                    UI.btn(((x + w) - 122.0), (y + 40.0), 114.0, 30.0, GUI.num2(cost), { 
                        Save.data["coins"] = num(Save.data["coins"]) - num(cost)
                        Save.setUpg(key, (lvl + 1.0))
                        Sfx.play("cash", null)
                        UI.build(null)
                    }, C.s("green"), obj("disabled" to (num(Save.data["coins"]) < num(cost)), "size" to 20.0, "icon" to "coin", "alert" to (num(Save.data["coins"]) >= num(cost))))
                    Unit
                }
                UI.btn(370.0, 478.0, 220.0, 52.0, (if (((App.game != null) && App.game!!.over)) "CONTINUE" else "BACK"), { 
                    if (((App.game != null) && App.game!!.over)) {
                        App.go("results")
                    } else {
                        App.go("title")
                    }
                }, "#ffffff", obj("size" to 23.0, "icon" to (if (((App.game != null) && App.game!!.over)) "play" else "back")))
            }
        }
    }

    fun openSettings(app: Any? = null) {
        App.from = App.screen
        App.go("settings")
    }

    fun grab(x: Double, y: Double): Boolean {
        val S: Obj = UI.SL
        if (((x < (num(S["x"]) - 22.0)) || (x > num(plus(plus(S["x"], S["w"]), 16.0))))) {
            return false
        }
        UI.slide = (if ((abs((y - S.d("music"))) < 26.0)) "music" else (if ((abs((y - S.d("sound"))) < 26.0)) "sound" else ""))
        if (!truthy(UI.slide)) {
            return false
        }
        UI.slideTo(x)
        return true
    }

    fun slideTo(x: Double) {
        val S: Obj = UI.SL
        Save.setVol((UI.slide == "music"), (floor((maxOf(0.0, minOf(1.0, ((x - num(S["x"])) / num(S["w"])))) * 20.0) + 0.5) / 20.0))
        UI.build(null)
    }

    fun letGo() {
        if (!truthy(UI.slide)) {
            return
        }
        if ((UI.slide == "sound")) {
            Sfx.play("ding", null)
        }
        UI.slide = ""
        Save.keepSound()
    }

    fun drawSettings(ctx: Ctx, TX: String) {
        GUI.box(ctx, 216.0, 118.0, 528.0, 270.0, "SETTINGS", "#a050e8")
        val S: Obj = UI.SL
        for (_t347 in arr(arr("MUSIC", "music", S.d("music"), Sfx.musicVol, Sfx.musicOff, "music", "nomusic"), arr("SOUND EFFECTS", "sound", S.d("sound"), Sfx.soundVol, Sfx.muted, "sound", "mute"))) {
            val _t348 = (_t347 as Arr)
            val name: String = _t348.s(0)
            val key: String = _t348.s(1)
            val y: Double = _t348.d(2)
            val v: Double = _t348.d(3)
            val off: Boolean = _t348.b(4)
            val on: String = _t348.s(5)
            val no: String = _t348.s(6)
            ctx.beginPath()
            ctx.arc(262.0, (y - 6.0), 24.0, 0.0, 7.0)
            ctx.fillStyle = GUI.gloss(ctx, (if (off) "#b5a999" else "#2a9cf0"), (y - 30.0), 48.0)
            ctx.fill()
            ctx.lineWidth = 3.0
            ctx.strokeStyle = GUI.INK
            ctx.stroke()
            GUI.icon(ctx, (if (off) no else on), 262.0, (y - 6.0), 15.0, null)
            Sprites.Art_text(ctx, name, S["x"], (y - 32.0), 19.0, "#d8560e", "left", 0.0, 900.0)
            Sprites.Art_text(ctx, (if (off) "OFF" else "${str(floor((v * 100.0) + 0.5))}%"), plus(S["x"], S["w"]), (y - 32.0), 19.0, (if (off) "#a07a50" else TX), "right", 0.0, 900.0)
            val k: Double = (if (off) 0.0 else v)
            GUI.bar(ctx, (num(S["x"]) - 8.0), (y - 9.0), plus(S["w"], 16.0), 18.0, (((k * num(S["w"])) + 8.0) / num(plus(S["w"], 16.0))), (if (off) "#b5a999" else "#4cc832"))
            val x: Double = (num(S["x"]) + (k * num(S["w"])))
            val r: Double = (if ((UI.slide == key)) 18.0 else 16.0)
            ctx.beginPath()
            ctx.arc(x, y, r, 0.0, 7.0)
            ctx.fillStyle = GUI.gloss(ctx, "#ffb31a", (y - r), (2.0 * r))
            ctx.fill()
            ctx.lineWidth = 3.5
            ctx.strokeStyle = GUI.INK
            ctx.stroke()
        }
    }

    fun upgSpot(i: Double): Arr {
        return arr((if ((i > 11.0)) (164.0 + ((i - 12.0) * 346.0)) else (42.0 + ((i % 3.0) * 296.0))), (73.0 + (floor((i / 3.0)) * 77.0)), 286.0)
    }

    fun drawLevel(ctx: Ctx, b: Obj) {
        GUI.Art_button(ctx, b["x"], (b["y"] as Double?), b["w"], (b["h"] as Double?), "", 10.0, (b["color"] as String?), (b["disabled"] as Boolean?))
        val cx: Double = (num(b["x"]) + (num(b["w"]) / 2.0))
        if (((b["disabled"] as Boolean?) == true)) {
            GUI.icon(ctx, "lock", cx, (num((b["y"] as Double?)) + 48.0), 26.0, null)
            Sprites.Art_text(ctx, (b["label"] as String?), cx, (num((b["y"] as Double?)) + 96.0), 24.0, "#ffffff", "center", 5.0, 900.0)
            return
        }
        Sprites.Art_text(ctx, (b["label"] as String?), cx, (num((b["y"] as Double?)) + 50.0), 48.0, "#ffffff", "center", 8.0, 900.0)
        Art.rr(ctx, (num(b["x"]) + 9.0), (num((b["y"] as Double?)) + 84.0), (num(b["w"]) - 18.0), 30.0, 15.0)
        ctx.fillStyle = "rgba(90,42,10,.35)"
        ctx.fill()
        for (_i in 0 until 3) {
            val i = _i.toDouble()
            GUI.icon(ctx, "star", (cx + ((i - 1.0) * 28.0)), (num((b["y"] as Double?)) + 99.0), 13.0, (i >= num((b["stars"] as Double?))))
        }
    }

    fun drawScreen(ctx: Ctx, app: Any? = null, t: Double) {
        val W: Double = CONFIG.W
        val INK: String = GUI.INK
        val age: Double? = UI.age
        val TX: String = "#6a3410"
        val left: Double = 300.0
        val corner: (() -> Unit) -> Unit = { f_: () -> Unit ->
            var f: () -> Unit = f_
            val z: Double = UI.zoom()
            ctx.save()
            ctx.translate((W / 2.0), (CONFIG.H / 2.0))
            ctx.scale((1.0 / z), (1.0 / z))
            ctx.translate(((-W) / 2.0), (((-CONFIG.H) / 2.0) - num((CONFIG.VIEW["y"] as Double?))))
            f()
            ctx.restore()
        }
        val coins: () -> Unit = { corner({ GUI.chip(ctx, (W - 176.0), 12.0, 156.0, "coin", GUI.num2(Save.data["coins"])) }) }
        when (App.screen) {
            "title" -> {
                val sh: Obj = CONFIG.shop()
                val d: Obj = CONFIG.diff()
                Eggs.drawBall(ctx)
                GUI.logo(ctx, left, (104.0 + (sin((t * 1.6)) * 4.0)), t)
                val w: Double = maxOf(300.0, (GUI.width(ctx, str(sh["name"]).uppercase(), 30.0) + 70.0), (GUI.width(ctx, sh["tagline"], 18.0, 600.0) + 50.0))
                GUI.shade(ctx, 8.0, 4.0, { 
                    Art.rr(ctx, (left - (w / 2.0)), 268.0, w, 74.0, 18.0)
                    ctx.fillStyle = "#c9661c"
                    ctx.fill()
                })
                Art.rr(ctx, (left - (w / 2.0)), 268.0, w, 74.0, 18.0)
                ctx.fillStyle = SkinArt.lin(ctx, 0.0, 268.0, 0.0, 342.0, arr(arr(0.0, "#ffc65c"), arr(1.0, "#e67818")))
                ctx.fill()
                ctx.lineWidth = 3.5
                ctx.strokeStyle = INK
                ctx.stroke()
                Art.rr(ctx, ((left - (w / 2.0)) + 6.0), 274.0, (w - 12.0), 36.0, 12.0)
                ctx.fillStyle = GUI.gloss(ctx, sh["color"], 274.0, 36.0)
                ctx.fill()
                Sprites.Art_text(ctx, str(sh["name"]).uppercase(), left, 293.0, 27.0, "#ffffff", "center", 7.0, 900.0)
                Sprites.Art_text(ctx, sh["tagline"], left, 326.0, 17.5, "#5a2408", "center", 0.0, 600.0)
                for (_t349 in arr(arr((left - 50.0), 70.0), arr((left + 88.0), 40.0))) {
                    val _t350 = (_t349 as Arr)
                    val x: Double = _t350.d(0)
                    val rx: Double = _t350.d(1)
                    ctx.beginPath()
                    ctx.ellipse(x, 456.0, rx, 12.0, 0.0, 0.0, 7.0)
                    ctx.fillStyle = "rgba(90,50,10,.28)"
                    ctx.fill()
                }
                Sprites.Art_food(ctx, sh["main"], (left - 50.0), 424.0, 1.18)
                Sprites.Art_food(ctx, "soda", (left + 88.0), 430.0, 1.1)
                Reviews.drawPill(ctx, left, 353.0)
                coins()
                corner({ 
                    GUI.chip(ctx, (W - 304.0), 12.0, 112.0, "star", num(Save.data.o("stars").values().reduce(0.0) { _a, _b ->
                        val a = num(_a)
                        val b = num(_b)
                        (a + b)
                    }))
                })
                GUI.shade(ctx, 8.0, 4.0, { 
                    Art.rr(ctx, 600.0, 278.0, 300.0, 112.0, 20.0)
                    ctx.fillStyle = "#c9661c"
                    ctx.fill()
                })
                Art.rr(ctx, 600.0, 278.0, 300.0, 112.0, 20.0)
                ctx.fillStyle = SkinArt.lin(ctx, 0.0, 278.0, 0.0, 390.0, arr(arr(0.0, "#ffc65c"), arr(1.0, "#e67818")))
                ctx.fill()
                ctx.lineWidth = 3.5
                ctx.strokeStyle = INK
                ctx.stroke()
                Sprites.Art_text(ctx, "DIFFICULTY", 750.0, 296.0, 17.0, "#ffffff", "center", 5.0, 900.0)
                Sprites.Art_text(ctx, "${str(d.d("customers"))} customers · ${(if (truthy(d.d("toppings"))) "${str(d.d("toppings"))} toppings · ${str(d.d("flavors"))} drinks" else "no toppings · 1 drink")}", 750.0, 362.0, 15.0, "#5a2408", "center", 0.0, 600.0)
                Sprites.Art_text(ctx, (if ((d.d("pay") > 1.0)) "+${str(floor(((d.d("pay") - 1.0) * 100.0) + 0.5))}% shells  ·  ${(if ((Save.data.s("difficulty") == "hard")) "best" else "better")} missions" else "Normal pay  ·  easy missions"), 750.0, 379.0, 15.0, "#ffffff", "center", 4.0, 900.0)
            }
            "confirmReset" -> {
                GUI.box(ctx, 250.0, 150.0, 460.0, 256.0, "START OVER?", null)
                GUI.icon(ctx, "sad", (W / 2.0), 222.0, 24.0, null)
                Sprites.Art_text(ctx, "This erases all your shells, shops and stars.", (W / 2.0), 272.0, 19.0, TX, "center", 0.0, 600.0)
            }
            "confirmQuit" -> {
                GUI.box(ctx, 232.0, 150.0, 496.0, 256.0, "LEAVE THIS SHIFT?", "#2a9cf0")
                Sprites.Art_text(ctx, "You keep the shells you earned,", (W / 2.0), 232.0, 20.0, TX, "center", 0.0, 600.0)
                Sprites.Art_text(ctx, "but this level won't count.", (W / 2.0), 260.0, 20.0, TX, "center", 0.0, 600.0)
            }
            "map" -> {
                UI.drawMap(ctx, t)
            }
            "loading" -> {
                UI.drawLoading(ctx, t)
            }
            "welcome" -> {
                Tutorial.drawWelcome(ctx, t, TX)
            }
            "tutorial" -> {
                Tutorial.draw(ctx, t)
            }
            "tutdone" -> {
                Tutorial.drawDone(ctx, t, TX)
            }
            "settings" -> {
                UI.drawSettings(ctx, TX)
            }
            "daily" -> {
                Daily.draw(ctx, t, TX)
                coins()
            }
            "missions" -> {
                Missions.draw(ctx, t, TX)
                coins()
            }
            "reviews" -> {
                Reviews.draw(ctx, t, TX)
                coins()
            }
            "code" -> {
                Secrets.draw(ctx, t, TX)
                coins()
            }
            "book" -> {
                Secrets.drawBook(ctx, t, TX)
                coins()
            }
            "cheats" -> {
                Secrets.drawCheats(ctx, t, TX)
                coins()
            }
            "awards" -> {
                UI.drawAwards(ctx, TX)
                coins()
            }
            "styles" -> {
                Styles.draw(ctx, t, TX)
                coins()
            }
            "shop" -> {
                UI.drawShop(ctx, TX)
                coins()
            }
            "regulars" -> {
                UI.drawRegulars(ctx, t, TX)
                coins()
            }
            "levels" -> {
                GUI.box(ctx, 98.0, 58.0, 764.0, 374.0, "LEVELS", "#a050e8")
                coins()
                Sprites.Art_text(ctx, CONFIG.shop()["name"], 126.0, 108.0, 20.0, TX, "left", 0.0, 900.0)
                val got: Double = num(Save.data.o("stars").values().reduce(0.0) { _a, _b ->
                    val a = num(_a)
                    val b = num(_b)
                    (a + b)
                })
                GUI.icon(ctx, "star", 786.0, 107.0, 13.0, null)
                Sprites.Art_text(ctx, "${str(got)}", 806.0, 108.0, 20.0, TX, "left", 0.0, 900.0)
            }
            "paused" -> {
                val g: Game? = App.game
                GUI.box(ctx, 296.0, 72.0, 368.0, 388.0, "PAUSED", "#2a9cf0")
                if ((g!!.challenge != null)) {
                    UI.drawChallenge(ctx, g, 296.0, 472.0, 368.0, null)
                    Missions.drawSmall(ctx, 24.0, 170.0, TX)
                }
                GUI.chip(ctx, 326.0, 132.0, 86.0, "levels", g!!.level)
                GUI.chip(ctx, 424.0, 132.0, 92.0, "clock", UI.clock(g!!.time))
                GUI.chip(ctx, 528.0, 132.0, 106.0, "coin", "${GUI.num2(g!!.earned)}/${GUI.num2(g!!.target)}")
            }
            "howto" -> {
                GUI.box(ctx, 24.0, 36.0, 912.0, 426.0, "HOW TO PLAY", "#2a9cf0")
                val cook: Arr = CONFIG.STATIONS.filter { _d, _ ->
                    val d = (_d as Obj)
                    ((d.s("kind") == "cook") && (d.s("id") != "drinks"))
                }.map f@{ _d, _ ->
                    val d = (_d as Obj)
                    return@f arr(d["label"], (if (same(d["twist"], "flip")) "Tap to ${(if (((d["smoke"] as Boolean?) == true)) "smoke" else "start")}. Tap ${(d["flipLabel"] as String?).let { _t365 -> if (truthy(_t365)) _t365!! else "FLIP!" }} halfway or it ${CONFIG.ruin()!!.s("verb")}." else "Tap to start. Tap ${(d["stirLabel"] as String?).let { _t366 -> if (truthy(_t366)) _t366!! else "STIR!" }} or it may ${(if (truthy((d["overLabel"] as String?))) "get stuck" else "boil over")}."), "main")
                }
                val burger: Boolean = same(CONFIG.shop()["main"], "burger")
                val custom: Boolean = CONFIG.customOrders()
                cook.concat(arr((if (burger) arr("BURGERS", "Drag a bun onto a plate, then drag a patty onto it.", "plate") else arr("PLATES", "Drag finished food onto a plate.", "plate")), arr("TOPPINGS", (if (custom) "Drag exactly the toppings shown onto the food." else "Play on MEDIUM or HARD to add toppings!"), "topping"), arr("DRINKS", (if (custom) "Tap to pour. Drag the right flavour over." else "Tap to pour. Drag the cup to a customer."), "soda"), arr("SERVE", "Drag finished food to the customer who wants it.", "happy"), arr(CONFIG.keeper(), "Food goes off! Tap ${CONFIG.reheatWord()} once, or bin it.", "clock"), arr("TRASH", "Drag food you do not want into the trash.", "trash"), arr("HEAT", "Serve fast to fill it. Full = Double Tips!", "flame"))).forEach { _t367, _i ->
                    val _t368 = (_t367 as Arr)
                    val h: Any? = _t368[0]
                    val d: String = _t368.s(1)
                    val ic: String = _t368.s(2)
                    val i = num(_i)
                    val x: Double = (48.0 + (floor((i / 4.0)) * 436.0))
                    val y: Double = (82.0 + ((i % 4.0) * 90.0))
                    GUI.card(ctx, x, y, 428.0, 80.0, null)
                    UI.badge(ctx, (x + 42.0), (y + 40.0), ic)
                    Sprites.Art_text(ctx, h, (x + 84.0), (y + 27.0), 21.0, "#d8560e", "left", 0.0, 900.0)
                    GUI.fit(ctx, d, (x + 84.0), (y + 54.0), 16.5, 332.0, TX, "left", 0.0, 600.0)
                }
            }
            "results" -> {
                UI.drawResults(ctx, App.game, t, age, TX)
            }
            "upgrades" -> {
                GUI.box(ctx, 24.0, 40.0, 912.0, 428.0, "UPGRADES", "#2a9cf0")
                coins()
                GUI.shade(ctx, 5.0, 2.0, { 
                    Art.rr(ctx, 24.0, 6.0, 230.0, 28.0, 14.0)
                    ctx.fillStyle = CONFIG.shop()["color"]
                    ctx.fill()
                })
                Art.rr(ctx, 24.0, 6.0, 230.0, 28.0, 14.0)
                ctx.lineWidth = 3.0
                ctx.strokeStyle = INK
                ctx.stroke()
                GUI.fit(ctx, "${str(CONFIG.shop()["name"])} only", 139.0, 20.5, 17.0, 208.0, "#ffffff", "center", 5.0)
                CONFIG.shopUpgrades().forEach { _t369, _i ->
                    val _t370 = (_t369 as Arr)
                    val key: String? = (_t370[0] as String?)
                    val u: Obj = _t370.o(1)
                    val i = num(_i)
                    val lvl: Double = Save.upg(key)
                    val n: Double = u.a("costs").len
                    val _t371 = UI.upgSpot(i)
                    val x: Double = _t371.d(0)
                    val y: Double = _t371.d(1)
                    val cw: Double = _t371.d(2)
                    val sp: Boolean = !(!(truthy((u["key"] as String?))))
                    val shut: Boolean = CONFIG.barred(key)
                    ctx.globalAlpha = (if (shut) 0.5 else 1.0)
                    GUI.card(ctx, x, y, cw, 73.0, sp)
                    UI.badge(ctx, (x + 34.0), (y + 29.0), (if (sp) "star" else (UI.UPG_ICONS[str(key)] as String?)))
                    GUI.fit(ctx, str((u["name"] as String?)).replaceFirst("★ ", ""), (x + 72.0), (y + 15.0), 17.5, (cw - 82.0), (if (sp) "#a83a08" else "#d8560e"), "left")
                    GUI.fit(ctx, (u["desc"] as String?), (x + 72.0), (y + 31.0), 14.0, (cw - 94.0), TX, "left", 0.0, 600.0)
                    for (_k in 0 until upTo(n)) {
                        val k = _k.toDouble()
                        val w: Double = minOf(40.0, ((138.0 - ((n - 1.0) * 4.0)) / n))
                        val px: Double = ((x + 14.0) + (k * (w + 4.0)))
                        Art.rr(ctx, px, (y + 55.0), w, 12.0, 5.0)
                        ctx.fillStyle = (if ((k < lvl)) GUI.gloss(ctx, "#4cc832", (y + 55.0), 13.0) else "#e8d3ae")
                        ctx.fill()
                        ctx.lineWidth = 2.0
                        ctx.strokeStyle = (if ((k < lvl)) "#2a7a1a" else "#c9a873")
                        ctx.stroke()
                    }
                    ctx.globalAlpha = 1.0
                    if (shut) {
                        GUI.icon(ctx, "lock", ((x + cw) - 94.0), (y + 55.0), 10.0, null)
                        Sprites.Art_text(ctx, "NOT PICKED", ((x + cw) - 46.0), (y + 56.0), 13.0, "#8a5a2a", "center", 0.0, 900.0)
                    }
                    if ((lvl >= n)) {
                        val mx: Double = ((x + cw) - 106.0)
                        Art.rr(ctx, mx, (y + 41.0), 92.0, 28.0, 14.0)
                        ctx.fillStyle = GUI.gloss(ctx, "#ffb81e", (y + 41.0), 28.0)
                        ctx.fill()
                        ctx.lineWidth = 3.0
                        ctx.strokeStyle = INK
                        ctx.stroke()
                        GUI.icon(ctx, "check", (mx + 22.0), (y + 55.0), 10.0, null)
                        Sprites.Art_text(ctx, "MAX", (mx + 58.0), (y + 56.0), 18.0, "#ffffff", "center", 5.0, 900.0)
                    }
                }
                GUI.shade(ctx, 4.0, 2.0, { 
                    ctx.beginPath()
                    ctx.arc(480.0, 417.0, 25.0, 0.0, 7.0)
                    ctx.fillStyle = "#ff4f86"
                    ctx.fill()
                })
                ctx.beginPath()
                ctx.arc(480.0, 417.0, 25.0, 0.0, 7.0)
                ctx.lineWidth = 3.0
                ctx.strokeStyle = INK
                ctx.stroke()
                Sprites.Art_text(ctx, "OR", 480.0, 418.0, 20.0, "#ffffff", "center", 5.0, 900.0)
                GUI.fit(ctx, "PICK ONE", 92.0, 411.0, 17.0, 116.0, "#a83a08", "center")
                GUI.fit(ctx, "for good!", 92.0, 428.0, 13.0, 116.0, TX, "center", 0.0, 600.0)
            }
        }
    }

    fun badge(ctx: Ctx, x: Double, y: Double, name: String?) {
        ctx.beginPath()
        ctx.arc(x, y, 27.0, 0.0, 7.0)
        ctx.fillStyle = SkinArt.lin(ctx, 0.0, (y - 27.0), 0.0, (y + 27.0), arr(arr(0.0, "#ffe9b8"), arr(1.0, "#ffc870")))
        ctx.fill()
        ctx.lineWidth = 3.0
        ctx.strokeStyle = "#d98a3a"
        ctx.stroke()
        if ((name == "main")) {
            Sprites.Art_food(ctx, CONFIG.shop()["main"], x, y, 0.5)
        } else if ((name == "soda")) {
            Sprites.Art_food(ctx, "soda", x, (y + 1.0), 0.5)
        } else if ((name == "topping")) {
            Sprites.Art_topping(ctx, (at(CONFIG.shop()["toppings"], 0.0) as String?), x, y, 1.0)
        } else {
            GUI.icon(ctx, name, x, y, 19.0, null)
        }
    }

    fun drawAwards(ctx: Ctx, TX: String) {
        GUI.box(ctx, 24.0, 40.0, 912.0, 428.0, "ACHIEVEMENTS", "#a050e8")
        val T: Obj? = (Awards.TIERS[UI.awardTab] as Obj?)
        Awards.LIST.filter { _a, _ ->
            val a = (_a as Obj)
            (a.d("tier") == UI.awardTab)
        }.forEach { _a, _i ->
            val a = (_a as Obj)
            val i = num(_i)
            val x: Double = (42.0 + ((i % 3.0) * 296.0))
            val y: Double = (134.0 + (floor((i / 3.0)) * 122.0))
            val s: Double = Awards.state(a)
            val have: Double = minOf(a.d("n"), (a["now"] as () -> Double)())
            GUI.card(ctx, x, y, 286.0, 116.0, (s == 1.0))
            UI.badge(ctx, (x + 36.0), (y + 37.0), a.s("icon"))
            GUI.fit(ctx, a.s("name"), (x + 72.0), (y + 18.0), 18.0, 204.0, "#d8560e", "left")
            GUI.fit(ctx, a.s("text"), (x + 72.0), (y + 38.0), 14.5, 204.0, TX, "left", 0.0, 600.0)
            GUI.fit(ctx, "${CONFIG.CURRENCY}${GUI.num2(T!!.d("shells"))}${Awards.gifts(a).map { _k, _ ->
                val k = (_k as String?)
                " + ${Boosts.item(k)!!.s("name")}"
            }.join("")}", (x + 72.0), (y + 58.0), 13.5, 204.0, "#8a3ac8", "left")
            if ((s == 0.0)) {
                GUI.bar(ctx, (x + 14.0), (y + 81.0), 258.0, 24.0, (have / a.d("n")), T!!.s("color"))
                Sprites.Art_text(ctx, "${GUI.num2(have)} / ${GUI.num2(a.d("n"))}", (x + 143.0), (y + 94.0), 15.0, "#ffffff", "center", 4.0, 900.0)
            }
            if ((s == 2.0)) {
                GUI.icon(ctx, "check", (x + 106.0), (y + 93.0), 11.0, null)
                Sprites.Art_text(ctx, "DONE", (x + 126.0), (y + 94.0), 19.0, "#2a8a1a", "left", 0.0, 900.0)
            }
        }
        Boosts.PRIZES.forEach { _b, _i ->
            val b = (_b as Obj)
            val i = num(_i)
            val x: Double = (42.0 + (i * 443.0))
            val n: Double = Boosts.have(b.s("key"))
            GUI.card(ctx, x, 384.0, 435.0, 62.0, (n > 0.0))
            GUI.icon(ctx, b.s("icon"), (x + 32.0), 415.0, 19.0, null)
            Sprites.Art_text(ctx, "${b.s("name")}  x${str(n)}", (x + 62.0), 404.0, 19.0, "#d8560e", "left", 0.0, 900.0)
            GUI.fit(ctx, b.s("desc"), (x + 62.0), 427.0, 14.5, 260.0, TX, "left", 0.0, 600.0)
        }
    }

    fun drawShop(ctx: Ctx, TX: String) {
        GUI.box(ctx, 24.0, 96.0, 912.0, 268.0, "SHOP", "#ff8a1a")
        Sprites.Art_text(ctx, "Boosts work in your next shift", 70.0, 135.0, 17.0, TX, "left", 0.0, 600.0)
        Boosts.ITEMS.forEach { _b, _i ->
            val b = (_b as Obj)
            val i = num(_i)
            val x: Double = (67.0 + (i * 280.0))
            val n: Double = Boosts.have(b.s("key"))
            GUI.card(ctx, x, 154.0, (280.0 - 14.0), 190.0, (n > 0.0))
            UI.badge(ctx, (x + 46.0), 198.0, b.s("icon"))
            GUI.fit(ctx, b.s("name"), (x + 84.0), 188.0, 21.0, 170.0, "#d8560e", "left")
            Sprites.Art_text(ctx, (if (truthy(n)) "You have ${str(n)}" else "You have none"), (x + 84.0), 211.0, 15.5, (if (truthy(n)) "#2a8a1a" else "#a07a50"), "left", 0.0, 600.0)
            GUI.fit(ctx, b.s("desc"), (x + 133.0), 257.0, 18.0, 244.0, TX, "center", 0.0, 600.0)
        }
    }

    fun drawChallenge(ctx: Ctx, g: Game?, x: Double, y: Double, w: Double, end: Boolean?) {
        val c: Obj? = g!!.challenge
        GUI.card(ctx, x, y, w, 52.0, c!!.b("done"))
        GUI.icon(ctx, (if (c!!.b("done")) "check" else (if ((end == true)) "close" else "levels")), (x + 26.0), (y + 26.0), 15.0, null)
        GUI.fit(ctx, (if ((end == true)) (if (c!!.b("done")) "CHALLENGE DONE" else "CHALLENGE MISSED") else "CHALLENGE"), (x + 50.0), (y + 16.0), 14.0, (w - 136.0), "#d8560e", "left")
        GUI.fit(ctx, c!!.s("text"), (x + 50.0), (y + 36.0), 17.0, (w - 136.0), "#6a3410", "left", 0.0, 600.0)
        Sprites.Art_text(ctx, "+${CONFIG.CURRENCY}${str(c!!.d("reward"))}", ((x + w) - 44.0), (y + 27.0), 20.0, (if (c!!.b("done")) "#2a8a1a" else "#a07a50"), "center", 0.0, 900.0)
    }

    fun drawResults(ctx: Ctx, g: Game?, t: Double, age: Double?, TX: String) {
        val W: Double = CONFIG.W
        val H: Double = CONFIG.H
        val won: Boolean = (g!!.earned >= g!!.target)
        val stars: Double = CONFIG.starsFor(g!!.earned, g!!.target)
        val cx: Double = 322.0
        if (won) {
            for (_i in 0 until 46) {
                val i = _i.toDouble()
                val x: Double = ((((i * 211.0) % (W + (2.0 * num(CONFIG.VIEW["x"])))) - num(CONFIG.VIEW["x"])) + (sin(((t * 2.0) + i)) * 16.0))
                val y: Double = ((((i * 97.0) + (t * (70.0 + ((i % 5.0) * 18.0)))) % (H + 40.0)) - 20.0)
                ctx.save()
                ctx.translate(x, y)
                ctx.rotate(((t * 3.0) + i))
                ctx.fillStyle = (arr("#ff4f86", "#ffd23f", "#4cc832", "#2aa8f0", "#a86af0")[(i % 5.0)] as String?)
                ctx.fillRect(-5.0, -3.0, 10.0, 6.0)
                ctx.restore()
            }
        }
        GUI.box(ctx, 34.0, 44.0, 892.0, 468.0, (if (won) "SHIFT COMPLETE!" else (if ((g!!.earned >= (g!!.target * 0.7))) "SO CLOSE!" else "TRY AGAIN!")), (if (won) "#3cb828" else "#f0423a"))
        for (_i in 0 until 3) {
            val i = _i.toDouble()
            val x: Double = (cx + ((i - 1.0) * 92.0))
            val y: Double = (if ((i == 1.0)) 131.0 else 136.0)
            val r: Double = (if ((i == 1.0)) 40.0 else 36.0)
            val k: Double = maxOf(0.0, minOf(1.0, (((num(age) - 0.35) - (i * 0.28)) / 0.22)))
            GUI.icon(ctx, "star", x, y, r, true)
            if (((i < stars) && (k > 0.0))) {
                ctx.save()
                ctx.globalAlpha = minOf(1.0, (k * 2.0))
                ctx.translate(x, y)
                ctx.rotate(((1.0 - k) * -0.9))
                GUI.icon(ctx, "star", 0.0, 0.0, (r * (1.0 + ((1.0 - k) * 1.1))), null)
                ctx.restore()
            }
        }
        val shown: Double = floor((g!!.earned * minOf(1.0, (num(age) / 0.9))) + 0.5)
        val sw: Double = GUI.width(ctx, GUI.num2(shown), 38.0)
        val gw: Double = GUI.width(ctx, "/ ${GUI.num2(g!!.target)}", 20.0)
        val x0: Double = (cx - ((((48.0 + sw) + 10.0) + gw) / 2.0))
        GUI.icon(ctx, "coin", (x0 + 19.0), 199.0, 20.0, null)
        Sprites.Art_text(ctx, GUI.num2(shown), (x0 + 48.0), 200.0, 38.0, "#ffffff", "left", 7.0, 900.0)
        Sprites.Art_text(ctx, "/ ${GUI.num2(g!!.target)}", ((x0 + 58.0) + sw), 204.0, 20.0, "#8a5a2a", "left", 0.0, 900.0)
        val need: Double = (if ((stars < 3.0)) (ceil((g!!.target * num((CONFIG.starsAt[stars] as Double?)))) - g!!.earned) else 0.0)
        GUI.fit(ctx, ((if ((stars == 3.0)) "Perfect shift!" else "${CONFIG.CURRENCY}${GUI.num2(need)} more for ${(if ((stars == 0.0)) "your first star" else "${str((stars + 1.0))} stars")}") + (if ((g!!.boost > 0.0)) "  ·  ${(str((at(CONFIG.diff().s("label"), 0.0) as String?)) + str(CONFIG.diff().s("label").cut(1.0)).lowercase())} bonus +${CONFIG.CURRENCY}${str(g!!.boost)}" else "")), cx, 231.0, 17.0, 500.0, "#8a5a2a", "center", 0.0, 600.0)
        arr(arr("happy", g!!.served, "Served"), arr("sad", g!!.lost, "Walked out"), arr("trash", (g!!.burnt + g!!.wasted), "Wasted"), arr("coin", GUI.num2(Save.data["coins"]), "Wallet")).forEach { _t372, _i ->
            val _t373 = (_t372 as Arr)
            val ic: String = _t373.s(0)
            val v: Any? = _t373[1]
            val l: String = _t373.s(2)
            val i = num(_i)
            val x: Double = (66.0 + (i * 130.0))
            GUI.card(ctx, x, 248.0, 122.0, 62.0, null)
            GUI.icon(ctx, ic, (x + 24.0), 270.0, 15.0, null)
            GUI.fit(ctx, "${str(v)}", (x + 46.0), 271.0, 24.0, 70.0, "#d8560e", "left")
            Sprites.Art_text(ctx, l, (x + 61.0), 297.0, 13.5, TX, "center", 0.0, 600.0)
        }
        if ((g!!.challenge != null)) {
            UI.drawChallenge(ctx, g, 622.0, 434.0, 264.0, true)
        }
        if ((truthy(g!!.twist) && (g!!.twistWon || !won))) {
            val y: Double = (if (won) 70.0 else 92.0)
            val px: Double = (if (won) 672.0 else 622.0)
            val pw: Double = (886.0 - px)
            Art.rr(ctx, px, y, pw, 32.0, 16.0)
            ctx.fillStyle = GUI.gloss(ctx, (if (g!!.twistWon) "#a050e8" else "#b5a999"), y, 32.0)
            ctx.fill()
            ctx.lineWidth = 3.0
            ctx.strokeStyle = GUI.INK
            ctx.stroke()
            GUI.fit(ctx, (if (g!!.twistWon) "${g!!.twistName}  +${CONFIG.CURRENCY}${GUI.num2(g!!.twistPrize)}" else "${g!!.twistName}: not yet!"), (px + (pw / 2.0)), (y + 17.0), 17.0, (pw - 20.0), "#ffffff", "center", 4.0)
        }
        val r: Double = g!!.rating
        val any: Double = g!!.ratings.len
        GUI.card(ctx, 66.0, 318.0, 512.0, 172.0, null)
        Sprites.Art_text(ctx, "CUSTOMER RATING", cx, 335.0, 16.0, "#d8560e", "center", 0.0, 900.0)
        Reviews.stars(ctx, cx, 363.0, r, 18.0, 42.0)
        val verdict: String = (if (!truthy(any)) "Nobody left a review" else (if ((r >= 4.5)) "LEGENDARY!" else (if ((r >= 4.0)) "Excellent" else (if ((r >= 3.0)) "Good" else (if ((r >= 2.0)) "Needs work" else "Disaster!")))))
        Sprites.Art_text(ctx, (if (truthy(any)) "${fixed(r, 1.0)} / 5  ·  ${verdict}" else verdict), cx, 394.0, 20.0, "#5a2e12", "center", 0.0, 900.0)
        if (truthy(g!!.reviews.len)) {
            val q: Obj? = (g!!.reviews[(floor((num(age) / 2.4)) % g!!.reviews.len)] as Obj?)
            val k: Double = (num(age) % 2.4)
            ctx.save()
            ctx.globalAlpha = maxOf(0.0, minOf(1.0, (k / 0.25), ((2.4 - k) / 0.25)))
            GUI.fit(ctx, "\"${str((q!!["text"] as String?))}\"  ${str(q!!["name"])}", cx, 418.0, 17.0, 480.0, (if ((Reviews.color(q!!.d("stars")) == "#e8382c")) "#c0301c" else "#8a5a2a"), "center", 0.0, 600.0)
            ctx.restore()
            Sprites.Art_text(ctx, "${str(any)} review${(if ((any == 1.0)) "" else "s")}${(if (truthy((Save.data["bestRating"] as Double?))) "  ·  best ever ${fixed(num((Save.data["bestRating"] as Double?)), 1.0)}" else "")}", cx, 438.0, 13.5, "#a07a50", "center", 0.0, 600.0)
        }
        val rep: Double = Reviews.rep(null)
        val T: Obj? = Reviews.tier(null)
        val up: Double = (rep - g!!.rep0)
        val move: Boolean = (abs(up) >= 0.05)
        Art.rr(ctx, 80.0, 451.0, 484.0, 31.0, 15.0)
        ctx.fillStyle = "#ffeccb"
        ctx.fill()
        GUI.icon(ctx, "star", 98.0, 466.0, 11.0, null)
        Sprites.Art_text(ctx, fixed(rep, 1.0), 114.0, 467.0, 18.0, "#5a2e12", "left", 0.0, 900.0)
        if (move) {
            val d: Double = (if ((up > 0.0)) -1.0 else 1.0)
            ctx.beginPath()
            ctx.moveTo(152.0, (466.0 + (d * 7.0)))
            ctx.lineTo(144.0, (466.0 - (d * 5.0)))
            ctx.lineTo(160.0, (466.0 - (d * 5.0)))
            ctx.closePath()
            ctx.fillStyle = (if ((up > 0.0)) "#3cb828" else "#e8382c")
            ctx.fill()
        }
        Sprites.Art_text(ctx, T!!.s("name"), 170.0, 467.0, 17.0, T!!.s("color"), "left", 0.0, 900.0)
        val tx: Double = (180.0 + GUI.width(ctx, T!!.s("name"), 17.0))
        GUI.fit(ctx, T!!.s("desc"), tx, 467.0, 14.5, (552.0 - tx), "#8a5a2a", "left", 0.0, 600.0)
    }

    fun minZoom(): Double {
        val V: Obj = CONFIG.VIEW
        return maxOf(((CONFIG.W + (2.0 * num(V["x"]))) / CONFIG.MAP.d("W")), ((CONFIG.H + (2.0 * num((V["y"] as Double?)))) / CONFIG.MAP.d("H")))
    }

    fun tagScale(): Double {
        return maxOf(0.75, minOf(1.25, num(UI.mapZ)))
    }

    fun clampZoom(z: Double?): Double {
        return maxOf(UI.minZoom(), minOf(UI.MAX_ZOOM, num(z)))
    }

    fun setZoom(z_: Double?, x: Any?, y: Double?) {
        var z: Double? = z_
        z = UI.clampZoom(z)
        val mx: Double = (UI.mapX + (num(x) / num(UI.mapZ)))
        val my: Double = (UI.mapY + (num(y) / num(UI.mapZ)))
        UI.mapZ = z
        val _t374 = UI.clampMap((mx - (num(x) / num(z))), (my - (num(y) / num(z))))
        UI.mapX = _t374.d(0)
        UI.mapY = _t374.d(1)
    }

    fun drawNothing(ctx: Ctx, b: Obj) {

    }

    fun drawFriend(ctx: Ctx, t: Double, TX: String) {
        val i: Double = UI.friend
        val r: Obj? = (Regulars.LIST[i] as Obj?)
        val h: Double = Regulars.hearts(i)
        val n: Double = Regulars.visits(i)
        val im: Pic? = Sprites.img(("person" + str(i)))
        GUI.box(ctx, 150.0, 62.0, 660.0, 366.0, r!!.s("name").uppercase(), "#ff4f86")
        ctx.save()
        Art.rr(ctx, 178.0, 116.0, 176.0, 212.0, 16.0)
        ctx.fillStyle = SkinArt.lin(ctx, 0.0, 116.0, 0.0, 328.0, arr(arr(0.0, "#9ae4ff"), arr(1.0, "#ffe9b8")))
        ctx.fill()
        ctx.clip()
        if ((im != null)) {
            ctx.drawImage(im!!, (if (truthy(h)) 255.0 else 0.0), 0.0, 255.0, 350.0, 176.0, (118.0 + (sin((t * 2.0)) * 2.0)), 180.0, 247.0)
        }
        ctx.restore()
        Art.rr(ctx, 178.0, 116.0, 176.0, 212.0, 16.0)
        ctx.lineWidth = 3.0
        ctx.strokeStyle = "#c98a4a"
        ctx.stroke()
        for (_k in 0 until 3) {
            val k = _k.toDouble()
            ctx.save()
            if ((k >= h)) {
                ctx.globalAlpha = 0.28
            }
            GUI.icon(ctx, "heart", (226.0 + (k * 40.0)), 350.0, (16.0 + (if ((k < h)) sin(((t * 4.0) + k)) else 0.0)), null)
            ctx.restore()
        }
        GUI.wrap(ctx, (r!!["quirk"] as String?), 266.0, 388.0, 14.5, 176.0, 17.0, TX, "center")
        for (_k in 0 until 3) {
            val k = _k.toDouble()
            val y: Double = (112.0 + (k * 98.0))
            GUI.card(ctx, 372.0, y, 412.0, 90.0, (k < h))
            if ((k < h)) {
                GUI.wrap(ctx, "\"${str(((r!!["story"] as Arr?)!![k] as String?))}\"", 388.0, (y + 46.0), 15.5, 382.0, 19.0, TX)
            } else {
                val more: Double = (num((Regulars.STEPS[k] as Double?)) - n)
                GUI.icon(ctx, "lock", 410.0, (y + 45.0), 15.0, null)
                GUI.fit(ctx, "Serve ${r!!.s("name")} ${str(more)} more time${(if ((more == 1.0)) "" else "s")} to hear more", 438.0, (y + 46.0), 16.0, 330.0, "#a08a68", "left", 0.0, 600.0)
            }
        }
    }

    fun drawRegulars(ctx: Ctx, t: Double, TX: String) {
        if ((UI.friend >= 0.0)) {
            UI.drawFriend(ctx, t, TX)
            return
        }
        GUI.box(ctx, 24.0, 40.0, 912.0, 428.0, "MY REGULARS", "#ff4f86")
        GUI.shade(ctx, 5.0, 2.0, { 
            Art.rr(ctx, 24.0, 6.0, 230.0, 28.0, 14.0)
            ctx.fillStyle = CONFIG.shop()["color"]
            ctx.fill()
        })
        Art.rr(ctx, 24.0, 6.0, 230.0, 28.0, 14.0)
        ctx.lineWidth = 3.0
        ctx.strokeStyle = GUI.INK
        ctx.stroke()
        GUI.fit(ctx, "At ${str(CONFIG.shop()["name"])}", 139.0, 20.5, 17.0, 208.0, "#ffffff", "center", 5.0)
        Regulars.here().forEach f@{ _i, _at ->
            val i = num(_i)
            val at = num(_at)
            val r: Obj? = (Regulars.LIST[i] as Obj?)
            val x: Double = (42.0 + ((at % 3.0) * 296.0))
            val y: Double = (76.0 + (floor((at / 3.0)) * 96.0))
            val n: Double = Regulars.visits(i)
            val h: Double = Regulars.hearts(i)
            val next: Double? = (Regulars.STEPS[h] as Double?)
            val from: Double? = (if (truthy(h)) (Regulars.STEPS[(h - 1.0)] as Double?) else 0.0)
            GUI.card(ctx, x, y, 286.0, 90.0, (h == 3.0))
            ctx.save()
            Art.rr(ctx, (x + 7.0), (y + 7.0), 74.0, 76.0, 12.0)
            ctx.fillStyle = (if (truthy(n)) SkinArt.lin(ctx, 0.0, y, 0.0, (y + 90.0), arr(arr(0.0, "#9ae4ff"), arr(1.0, "#ffe9b8"))) else "#d8c8ac")
            ctx.fill()
            ctx.clip()
            val im: Pic? = Sprites.img(("person" + str(i)))
            if ((truthy(n) && (im != null))) {
                ctx.drawImage(im!!, (if (truthy(h)) 255.0 else 0.0), 0.0, 255.0, 350.0, (x + 5.0), (y + 4.0), 78.0, 107.0)
            }
            ctx.restore()
            Art.rr(ctx, (x + 7.0), (y + 7.0), 74.0, 76.0, 12.0)
            ctx.lineWidth = 2.5
            ctx.strokeStyle = "#c98a4a"
            ctx.stroke()
            if (!truthy(n)) {
                Sprites.Art_text(ctx, "?", (x + 44.0), (y + 46.0), 44.0, "#ffffff", "center", 6.0, 900.0)
                Sprites.Art_text(ctx, "Not met yet", (x + 92.0), (y + 30.0), 18.0, "#a08a68", "left", 0.0, 900.0)
                Sprites.Art_text(ctx, "Keep serving to meet everyone!", (x + 92.0), (y + 56.0), 13.0, "#a08a68", "left", 0.0, 600.0)
                return@f
            }
            GUI.fit(ctx, r!!.s("name"), (x + 92.0), (y + 19.0), 19.0, 98.0, (if ((h == 3.0)) "#a83a08" else "#d8560e"), "left")
            for (_k in 0 until 3) {
                val k = _k.toDouble()
                ctx.save()
                if ((k >= h)) {
                    ctx.globalAlpha = 0.28
                }
                GUI.icon(ctx, "heart", ((x + 208.0) + (k * 23.0)), (y + 19.0), (11.0 + (if ((k < h)) (sin(((t * 4.0) + k)) * 0.7) else 0.0)), null)
                ctx.restore()
            }
            GUI.wrap(ctx, (r!!["quirk"] as String?), (x + 92.0), (y + 45.0), 13.5, 186.0, 15.0, TX)
            if ((h < 3.0)) {
                GUI.bar(ctx, (x + 92.0), (y + 65.0), 184.0, 16.0, ((n - num(from)) / (num(next) - num(from))), "#ff5a8a")
                Sprites.Art_text(ctx, "${str((num(next) - n))} more visit${(if (((num(next) - n) == 1.0)) "" else "s")} for a gift", (x + 184.0), (y + 73.5), 11.5, "#ffffff", "center", 3.0, 900.0)
            } else {
                Sprites.Art_text(ctx, "BEST FRIENDS!", (x + 184.0), (y + 73.0), 17.0, "#ff4f86", "center", 0.0, 900.0)
            }
            Unit
        }
    }

    fun drawGoal(ctx: Ctx, b: Obj) {
        val s: Obj? = (CONFIG.SHOPS[str((b["goal"] as String?))] as Obj?)
        val coins: Any? = Save.data["coins"]
        val ready: Boolean = (num(coins) >= num(s!!["cost"]))
        GUI.shade(ctx, 7.0, 3.0, { 
            Art.rr(ctx, b["x"], (b["y"] as Double?), b["w"], (b["h"] as Double?), 16.0)
            ctx.fillStyle = "#c9661c"
            ctx.fill()
        })
        Art.rr(ctx, b["x"], (b["y"] as Double?), b["w"], (b["h"] as Double?), 16.0)
        ctx.fillStyle = SkinArt.lin(ctx, 0.0, num((b["y"] as Double?)), 0.0, (num((b["y"] as Double?)) + num((b["h"] as Double?))), (if (ready) arr(arr(0.0, "#a4f07a"), arr(1.0, "#3cb828")) else arr(arr(0.0, "#ffc65c"), arr(1.0, "#e67818"))))
        ctx.fill()
        ctx.lineWidth = 3.5
        ctx.strokeStyle = GUI.INK
        ctx.stroke()
        ctx.beginPath()
        ctx.arc((num(b["x"]) + 27.0), (num((b["y"] as Double?)) + 24.0), 19.0, 0.0, 7.0)
        ctx.fillStyle = "#fff3dc"
        ctx.fill()
        ctx.lineWidth = 2.5
        ctx.strokeStyle = GUI.INK
        ctx.stroke()
        Sprites.Art_food(ctx, s!!["icon"], (num(b["x"]) + 27.0), (num((b["y"] as Double?)) + 24.0), 0.36)
        GUI.fit(ctx, (if (ready) "READY: ${str(s!!["name"])}" else "NEXT: ${str(s!!["name"])}"), (num(b["x"]) + 53.0), (num((b["y"] as Double?)) + 14.0), 16.0, 184.0, "#ffffff", "left", 4.0)
        GUI.bar(ctx, (num(b["x"]) + 53.0), (num((b["y"] as Double?)) + 24.0), 184.0, 18.0, (num(coins) / num(s!!["cost"])), (if (ready) "#4cc832" else "#ffc81e"))
        Sprites.Art_text(ctx, "${GUI.num2(minOf(num(coins), num(s!!["cost"])))} / ${GUI.num2(s!!["cost"])}", (num(b["x"]) + 145.0), (num((b["y"] as Double?)) + 33.5), 13.0, "#ffffff", "center", 3.0, 900.0)
    }

    fun canBuyShop(): Boolean {
        return UI.shopList().some { _t375, _ ->
            val _t376 = (_t375 as Arr)
            val id: String = _t376.s(0)
            val s: Obj = _t376.o(1)
            (!Save.owns(id) && (num(Save.data["coins"]) >= num(s["cost"])))
        }
    }

    fun canUpgrade(): Boolean {
        return CONFIG.shopUpgrades().some { _t377, _ ->
            val _t378 = (_t377 as Arr)
            val k: String? = (_t378[0] as String?)
            val u: Obj = _t378.o(1)
            (((Save.upg(k) < u.a("costs").len) && !CONFIG.barred(k)) && (num(Save.data["coins"]) >= num((u.a("costs")[Save.upg(k)] as Double?))))
        }
    }

    fun drawLoading(ctx: Ctx, t: Double) {
        val W: Double = CONFIG.W
        val H: Double = CONFIG.H
        val low: Double = (H + num((CONFIG.VIEW["y"] as Double?)))
        val L: Obj? = App.loading
        val k: Double = L!!.d("shown")
        val x0: Double = 270.0
        val bw: Double = 420.0
        val y: Double = 372.0
        val c: Double = (W / 2.0)
        ctx.fillStyle = SkinArt.rad(ctx, c, 170.0, 640.0, arr(arr(0.0, "#ffe98a"), arr(0.55, "#ffb63a"), arr(1.0, "#f07a1e")))
        CONFIG.fill(ctx)
        ctx.save()
        ctx.translate(c, 170.0)
        ctx.rotate((t * 0.08))
        ctx.fillStyle = "rgba(255,255,255,.17)"
        for (_i in 0 until 14) {
            val i = _i.toDouble()
            ctx.rotate((PI / 7.0))
            ctx.beginPath()
            ctx.moveTo(0.0, 0.0)
            ctx.lineTo(900.0, -90.0)
            ctx.lineTo(900.0, 90.0)
            ctx.fill()
        }
        ctx.restore()
        val pop: Double = (minOf(1.0, (L!!.d("t") / 0.35)) - 1.0)
        val s: Double = (1.08 * (0.6 + (0.4 * ((1.0 + (((2.7 * pop) * pop) * pop)) + ((1.7 * pop) * pop)))))
        ctx.save()
        ctx.translate(c, (92.0 + (sin((t * 2.0)) * 4.0)))
        ctx.scale(s, s)
        GUI.logo(ctx, 0.0, 0.0, t)
        ctx.restore()
        Sprites.Art_text(ctx, "Cook fast. Serve hot. Light up the beach!", c, 312.0, 23.0, "#ffffff", "center", 5.0, 900.0)
        Tutorial.guide(ctx, 140.0, low, 1.15, "wave", t, null)
        arr(arr("burger", 806.0, 214.0, 0.95), arr("pizza", 872.0, 318.0, 0.95), arr("hotdog", 800.0, 414.0, 1.0)).forEach { _t379, _i ->
            val _t380 = (_t379 as Arr)
            val f: String = _t380.s(0)
            val x: Double = _t380.d(1)
            val fy: Double = _t380.d(2)
            val fs: Double = _t380.d(3)
            val i = num(_i)
            Sprites.Art_food(ctx, f, x, (fy + (sin(((t * 2.4) + (i * 2.0))) * 6.0)), fs)
        }
        GUI.bar(ctx, x0, (y - 15.0), bw, 32.0, k, "#4cc832")
        Sprites.Art_text(ctx, "Loading... ${str(floor((k * 100.0)))}%", c, (y + 1.0), 17.0, "#ffffff", "center", 4.0, 900.0)
        GUI.card(ctx, 250.0, 420.0, 460.0, 76.0, null)
        Sprites.Art_text(ctx, "TIP", c, 437.0, 15.0, "#d8560e", "center", 0.0, 900.0)
        GUI.wrap(ctx, (L!!["tip"] as String?), c, 467.0, 17.0, 430.0, 20.0, "#6a3410", "center")
    }

    fun setSigns() {
        val z: Double? = UI.mapZ
        val s: Double = UI.signs
        if ((num(z) >= 1.24)) {
            UI.signs = 2.0
        } else if ((num(z) < 0.86)) {
            UI.signs = 0.0
        } else if ((((s != 0.0) || (num(z) >= 0.94)) && ((s != 2.0) || (num(z) < 1.16)))) {
            UI.signs = 1.0
        }
    }

    fun signLevel(id: String, sh: Obj): Double {
        return (if ((UI.signs == 2.0)) 2.0 else (if (((((UI.signs == 1.0) || Save.owns(id)) || (num(Save.data["coins"]) >= num(sh["cost"]))) || (id == UI.nextShop()))) 1.0 else 0.0))
    }

    fun nextShop(): String? {
        val n: Arr? = (UI.shopList().find { _t383, _ ->
            val _t384 = (_t383 as Arr)
            val id: String = _t384.s(0)
            !Save.owns(id)
        } as Arr?)
        return (if ((n != null)) n!!.s(0) else null)
    }

    fun zoomMap(f: Double, x_: Any? = null, y_: Double? = null) {
        val x: Any? = x_ ?: (CONFIG.W / 2.0)
        val y: Double = y_ ?: (CONFIG.H / 2.0)
        UI.mapGoal = null
        UI.zoomGoal = obj("z" to UI.clampZoom((num(((UI.zoomGoal ?: obj("z" to UI.mapZ))["z"] as Double?)) * f)), "x" to x, "y" to y)
        UI.build(null)
    }

    fun tapGround(x: Any?, y: Double?) {
        val p: Obj? = UI.tapped
        val t: Double = now()
        UI.tapped = obj("x" to x, "y" to y, "t" to t)
        if ((((!(p != null) || ((t - p!!.d("t")) > 400.0)) || (abs((num(x) - num(p!!["x"]))) > 40.0)) || (abs((num(y) - num((p!!["y"] as Double?)))) > 40.0))) {
            return
        }
        UI.tapped = (null as Obj?)
        UI.zoomMap((if ((num(UI.mapZ) > (UI.MAX_ZOOM * 0.95))) (1.0 / num(UI.mapZ)) else 1.5), x, y)
    }

    fun openCard(id: String?, bought: Boolean = false) {
        val m: Obj? = ((CONFIG.SHOPS[str(id)] as Obj?)!!["map"] as Obj?)
        UI.shopCard = obj("id" to id, "bought" to bought, "t" to now())
        UI.mapGoal = null
        App.drag = (null as Obj?)
        App.hold = App.drag
        UI.zoomGoal = obj("z" to maxOf(1.0, num(UI.mapZ)), "cx" to m!!["x"], "cy" to (num((m!!["y"] as Double?)) - 20.0))
        UI.build(null)
    }

    fun closeCard() {
        UI.shopCard = (null as Obj?)
        UI.build(null)
    }

    fun tapShop(x: Any?, y: Double?): Boolean {
        val mx: Double = (UI.mapX + (num(x) / num(UI.mapZ)))
        val my: Double = (UI.mapY + (num(y) / num(UI.mapZ)))
        val far: Boolean = (num(UI.mapZ) <= 0.9)
        val e: Arr? = (UI.shopList().filter { _t387, _ ->
            val _t388 = (_t387 as Arr)
            val s: Obj = _t388.o(1)
            (((abs((mx - num((s["map"] as Obj?)!!["x"]))) < (if (far) 100.0 else 85.0)) && (my > (num(((s["map"] as Obj?)!!["y"] as Double?)) - 160.0))) && (my < (num(((s["map"] as Obj?)!!["y"] as Double?)) + (if (far) 60.0 else 110.0))))
        }.sort { _a, _b ->
            val a = (_a as Arr)
            val b = (_b as Arr)
            (num(((b.o(1)["map"] as Obj?)!!["y"] as Double?)) - num(((a.o(1)["map"] as Obj?)!!["y"] as Double?)))
        }[0] as Arr?)
        if (!(e != null)) {
            return false
        }
        UI.openCard(e!!.s(0))
        return true
    }

    fun buildCard(app: Any? = null) {
        val C: Obj = CONFIG.COLORS
        val _t389 = UI.shopCard!!
        val id: String? = (_t389["id"] as String?)
        val bought: Boolean? = (_t389["bought"] as Boolean?)
        val sh: Obj? = (CONFIG.SHOPS[str(id)] as Obj?)
        val own: Boolean = Save.owns(id)
        val more: Double = (num(sh!!["cost"]) - num(Save.data["coins"]))
        val P: String = CONFIG.CURRENCY
        val cook: () -> Unit = { 
            if (((Save.data["shop"] as String?) != id)) {
                Save.switchShop(id)
            }
            UI.shopCard = (null as Obj?)
            App.go("title")
        }
        if ((bought == true)) {
            UI.btn(244.0, 398.0, 268.0, 60.0, "START COOKING", { 
                UI.shopCard = (null as Obj?)
                App.loadLevel(Save.data.d("unlocked"))
            }, C.s("green"), obj("size" to 24.0, "icon" to "play", "pulse" to true))
            UI.btn(524.0, 398.0, 192.0, 60.0, "STAY ON MAP", { UI.closeCard() }, "#ffffff", obj("size" to 20.0))
            return
        }
        if (own) {
            UI.btn(244.0, 398.0, 312.0, 60.0, "COOK HERE", cook, C.s("green"), obj("size" to 26.0, "icon" to "play", "pulse" to true))
        } else if ((more > 0.0)) {
            UI.btn(244.0, 398.0, 312.0, 60.0, "YOU NEED ${P}${GUI.num2(more)} MORE", (null as (() -> Unit)?), "#ffffff", obj("size" to 21.0, "icon" to "lock", "disabled" to true))
        } else {
            UI.btn(244.0, 398.0, 312.0, 60.0, "BUY FOR ${GUI.num2(sh!!["cost"])}", { 
                if (Save.buy(id)) {
                    Sfx.play("cash", null)
                    Sfx.play("win", null)
                    FX.flash = 0.3
                    FX.flashColor = "#fff"
                    UI.openCard(id, true)
                }
            }, C.s("green"), obj("size" to 26.0, "icon" to "coin", "pulse" to true))
        }
        UI.btn(568.0, 398.0, 148.0, 60.0, "CLOSE", { UI.closeCard() }, "#ffffff", obj("size" to 21.0))
        val list: Arr = UI.shopList().map { _t392, _ ->
            val _t393 = (_t392 as Arr)
            val k: String = _t393.s(0)
            k
        }
        val i: Double = list.indexOf(id)
        if ((i > 0.0)) {
            UI.btn(134.0, 240.0, 64.0, 64.0, "", { UI.openCard((list[(i - 1.0)] as String?)) }, C.s("yellow"), obj("icon" to "prev", "round" to true))
        }
        if ((i < (list.len - 1.0))) {
            UI.btn(762.0, 240.0, 64.0, 64.0, "", { UI.openCard((list[(i + 1.0)] as String?)) }, C.s("yellow"), obj("icon" to "next", "round" to true))
        }
    }

    fun drawCard(ctx: Ctx, t: Double) {
        val _t394 = UI.shopCard!!
        val id: String? = (_t394["id"] as String?)
        val bought: Boolean? = (_t394["bought"] as Boolean?)
        val t0: Double? = (_t394["t"] as Double?)
        val sh: Obj? = (CONFIG.SHOPS[str(id)] as Obj?)
        val own: Boolean = Save.owns(id)
        val coins: Any? = Save.data["coins"]
        val P: String = CONFIG.CURRENCY
        val TX: String = "#6a3410"
        val age: Double = ((now() - num(t0)) / 1000.0)
        GUI.tint(ctx, 0.5)
        if ((bought == true)) {
            for (_i in 0 until 46) {
                val i = _i.toDouble()
                val x: Double = ((((i * 211.0) % (CONFIG.W + (2.0 * num(CONFIG.VIEW["x"])))) - num(CONFIG.VIEW["x"])) + (sin(((t * 2.0) + i)) * 16.0))
                val y: Double = ((((i * 97.0) + (age * (90.0 + ((i % 5.0) * 18.0)))) % 600.0) - 40.0)
                ctx.save()
                ctx.translate(x, y)
                ctx.rotate(((t * 3.0) + i))
                ctx.fillStyle = (arr("#ff4f86", "#ffd23f", "#4cc832", "#2aa8f0", "#a86af0")[(i % 5.0)] as String?)
                ctx.fillRect(-5.0, -3.0, 10.0, 6.0)
                ctx.restore()
            }
        }
        GUI.box(ctx, 220.0, 76.0, 520.0, 402.0, (if ((bought == true)) "IT'S YOURS!" else str(sh!!["name"]).uppercase()), (if ((bought == true)) "#3cb828" else sh!!["color"]))
        Art.rr(ctx, 244.0, 126.0, 204.0, 214.0, 16.0)
        ctx.fillStyle = SkinArt.lin(ctx, 0.0, 126.0, 0.0, 340.0, arr(arr(0.0, "#8fdcff"), arr(0.62, "#d8f4ff"), arr(0.63, "#a8dc6a"), arr(1.0, "#6fbf3a")))
        ctx.fill()
        ctx.lineWidth = 3.0
        ctx.strokeStyle = "#efc083"
        ctx.stroke()
        if (!(Sprites.Art_shopHouse(ctx, id, 346.0, 278.0, true, (if ((bought == true)) (0.86 + (0.03 * sin((t * 6.0)))) else 0.84)))) {
            Sprites.Art_food(ctx, sh!!["icon"], 346.0, 240.0, 1.2)
        }
        if ((bought == true)) {
            Sprites.Art_text(ctx, sh!!["name"], 590.0, 158.0, 24.0, "#d8560e", "center", 0.0, 900.0)
            GUI.wrap(ctx, "You cook here now. You still own your other restaurants too!", 590.0, 212.0, 17.5, 240.0, 23.0, TX, "center")
            Sprites.Art_food(ctx, sh!!["main"], 590.0, 300.0, 0.75)
            GUI.icon(ctx, "coin", 440.0, 370.0, 15.0, null)
            Sprites.Art_text(ctx, "You have ${GUI.num2(coins)} left", 462.0, 371.0, 18.0, TX, "left", 0.0, 600.0)
            return
        }
        GUI.wrap(ctx, (str((at(sh!!["tagline"], 0.0) as String?)).uppercase() + str(cutAny(sh!!["tagline"], 1.0))), 590.0, 150.0, 17.5, 244.0, 21.0, TX, "center")
        GUI.card(ctx, 464.0, 182.0, 252.0, 74.0, null)
        Sprites.Art_food(ctx, sh!!["main"], 502.0, 220.0, 0.5)
        Sprites.Art_text(ctx, "YOU COOK", 540.0, 202.0, 13.0, "#b08a5a", "left", 0.0, 900.0)
        GUI.fit(ctx, prop(sh!!["food"], "name"), 540.0, 219.0, 19.0, 168.0, "#d8560e", "left")
        Sprites.Art_text(ctx, "${P}${str(floor((num(prop(sh!!["food"], "value")) * CONFIG.EARN) + 0.5))} each", 540.0, 240.0, 15.0, TX, "left", 0.0, 600.0)
        GUI.card(ctx, 464.0, 266.0, 252.0, 74.0, null)
        Sprites.Art_text(ctx, "HOW HARD?", 590.0, 285.0, 13.0, "#b08a5a", "center", 0.0, 900.0)
        val D: Arr = arr("EASY", "MEDIUM", "HARD", "EXPERT", "MASTER", "LEGEND")
        val n: Double = (D.indexOf(sh!!["difficulty"]) + 1.0)
        Sprites.Art_text(ctx, sh!!["difficulty"], 590.0, 304.0, 19.0, "#d8560e", "center", 0.0, 900.0)
        for (_i in 0 until 6) {
            val i = _i.toDouble()
            Art.rr(ctx, (499.0 + (i * 31.0)), 320.0, 27.0, 9.0, 4.5)
            ctx.fillStyle = (if ((i < n)) (arr("#4cc832", "#a4d82a", "#ffc81e", "#ff9a1a", "#f0423a", "#a86af0")[(n - 1.0)] as String?) else "#ead9bf")
            ctx.fill()
        }
        if (own) {
            val T: Obj? = Reviews.tier(id)
            Sprites.Art_text(ctx, "Your reputation", 262.0, 371.0, 18.0, TX, "left", 0.0, 600.0)
            Reviews.stars(ctx, 492.0, 369.0, Reviews.rep(id), 12.0, 27.0)
            Sprites.Art_text(ctx, T!!.s("name"), 640.0, 371.0, 19.0, T!!.s("color"), "center", 0.0, 900.0)
        } else {
            GUI.bar(ctx, 244.0, 354.0, 472.0, 30.0, (num(coins) / num(sh!!["cost"])), (if ((num(coins) >= num(sh!!["cost"]))) "#4cc832" else "#ffc81e"))
            Sprites.Art_text(ctx, "Your shells: ${GUI.num2(coins)}  /  Price: ${GUI.num2(sh!!["cost"])}", 480.0, 370.0, 17.0, "#ffffff", "center", 4.0, 900.0)
        }
    }

    fun shopList(): Arr {
        return CONFIG.SHOPS.entries().sort { _a, _b ->
            val a = (_a as Arr)
            val b = (_b as Arr)
            (num(a.o(1)["cost"]) - num(b.o(1)["cost"]))
        }
    }

    fun clampMap(x: Double, y: Double): Arr {
        val M: Obj = CONFIG.MAP
        val z: Double? = UI.mapZ
        val V: Obj = CONFIG.VIEW
        return arr(maxOf((num(V["x"]) / num(z)), minOf((M.d("W") - ((CONFIG.W + num(V["x"])) / num(z))), x)), maxOf((num((V["y"] as Double?)) / num(z)), minOf((M.d("H") - ((CONFIG.H + num((V["y"] as Double?))) / num(z))), y)))
    }

    fun panMap(dx: Double, dy: Double?) {
        UI.zoomGoal = (null as Obj?)
        UI.mapGoal = UI.zoomGoal
        val _t395 = UI.clampMap((UI.mapX + (dx / num(UI.mapZ))), (UI.mapY + (num(dy) / num(UI.mapZ))))
        UI.mapX = _t395.d(0)
        UI.mapY = _t395.d(1)
    }

    fun centerMap(id: String?) {
        val m: Obj? = ((CONFIG.SHOPS[str(id)] as Obj?)!!["map"] as Obj?)
        UI.shopCard = (null as Obj?)
        UI.zoomGoal = UI.shopCard
        UI.mapGoal = UI.zoomGoal
        UI.mapT = 0.0
        val _t396 = UI.clampMap((num(m!!["x"]) - ((CONFIG.W / 2.0) / num(UI.mapZ))), (num((m!!["y"] as Double?)) - (((CONFIG.H / 2.0) - 20.0) / num(UI.mapZ))))
        UI.mapX = _t396.d(0)
        UI.mapY = _t396.d(1)
    }

    fun slideMap(dx: Double, dy: Double): Boolean {
        val from: Any? = (if (truthy(UI.mapGoal)) UI.mapGoal else arr(UI.mapX, UI.mapY))
        val to: Arr = UI.clampMap((num((at(from, 0.0) as Double?)) + (dx / num(UI.mapZ))), (num((at(from, 1.0) as Double?)) + (dy / num(UI.mapZ))))
        if (((to.d(0) == (at(from, 0.0) as Double?)) && (to.d(1) == (at(from, 1.0) as Double?)))) {
            return false
        }
        UI.zoomGoal = (null as Obj?)
        UI.mapGoal = to
        return true
    }

    fun glideMap(dt: Double, app: Any? = null) {
        UI.mapT += dt
        val h: Obj? = App.hold
        if (((h != null) && (num(run { h!!["t"] = h!!.d("t") + dt; (h!!["t"] as Double?) }) > 0.3))) {
            UI.slideMap(((num((h!!["dx"] as Double?)) * 760.0) * dt), ((num((h!!["dy"] as Double?)) * 760.0) * dt))
        }
        val g: Obj? = UI.zoomGoal
        if ((g != null)) {
            val k: Double = minOf(1.0, (dt * 9.0))
            val done: Boolean = (abs(ln((num((g!!["z"] as Double?)) / num(UI.mapZ)))) < 0.004)
            val z: Double? = (if (done) (g!!["z"] as Double?) else (num(UI.mapZ) * (num((g!!["z"] as Double?)) / num(UI.mapZ)).pow(k)))
            if ((g!!["cx"] == null)) {
                UI.setZoom(z, g!!["x"], (g!!["y"] as Double?))
            } else {
                val W: Double = CONFIG.W
                val H: Double = CONFIG.H
                val x: Double = (UI.mapX + ((W / 2.0) / num(UI.mapZ)))
                val y: Double = (UI.mapY + ((H / 2.0) / num(UI.mapZ)))
                val q: Double = (if (done) 1.0 else k)
                UI.mapZ = z
                val _t397 = UI.clampMap(((x + ((num(g!!["cx"]) - x) * q)) - ((W / 2.0) / num(z))), ((y + ((num((g!!["cy"] as Double?)) - y) * q)) - ((H / 2.0) / num(z))))
                UI.mapX = _t397.d(0)
                UI.mapY = _t397.d(1)
            }
            if (done) {
                UI.zoomGoal = (null as Obj?)
            }
            UI.build(null)
            return
        }
        if (!truthy(UI.mapGoal)) {
            return
        }
        val k: Double = minOf(1.0, (dt * 8.0))
        val dx: Double = (num((at(UI.mapGoal, 0.0) as Double?)) - UI.mapX)
        val dy: Double = (num((at(UI.mapGoal, 1.0) as Double?)) - UI.mapY)
        UI.mapX += (dx * k)
        UI.mapY += (dy * k)
        if ((hypot(dx, dy) < 0.6)) {
            val _t398 = UI.mapGoal
            val _t399 = (_t398 as Arr)
            UI.mapX = _t399.d(0)
            UI.mapY = _t399.d(1)
            UI.mapGoal = null
        }
        UI.build(null)
    }

    fun drawMap(ctx: Ctx, t: Double) {
        val W: Double = CONFIG.W
        val H: Double = CONFIG.H
        val V: Obj = CONFIG.VIEW
        val coins: Any? = Save.data["coins"]
        val shops: Arr = UI.shopList()
        val next: Arr? = (shops.find { _t402, _ ->
            val _t403 = (_t402 as Arr)
            val id: String = _t403.s(0)
            !Save.owns(id)
        } as Arr?)
        val over: Arr = arr()
        Sprites.Art_warmMap()
        Sprites.Art_town(ctx, UI.mapX, UI.mapY, UI.mapZ)
        Eggs.drawX(ctx, ((Eggs.X.d(0) - UI.mapX) * num(UI.mapZ)), ((Eggs.X.d(1) - UI.mapY) * num(UI.mapZ)), UI.mapZ)
        val z: Double? = UI.mapZ
        val k: Double = UI.tagScale()
        val at: (Double, Double, () -> Unit) -> Unit = { x_: Double, y_: Double, f_: () -> Unit ->
            var x: Double = x_
            var y: Double = y_
            var f: () -> Unit = f_
            ctx.save()
            ctx.translate(x, y)
            ctx.scale(k, k)
            f()
            ctx.restore()
        }
        for (_t404 in shops.slice().sort { _a, _b ->
            val a = (_a as Arr)
            val b = (_b as Arr)
            (num(((a.o(1)["map"] as Obj?)!!["y"] as Double?)) - num(((b.o(1)["map"] as Obj?)!!["y"] as Double?)))
        }) {
            val _t405 = (_t404 as Arr)
            val id: String = _t405.s(0)
            val sh: Obj = _t405.o(1)
            val x: Double = ((num((sh["map"] as Obj?)!!["x"]) - UI.mapX) * num(z))
            val y: Double = ((num(((sh["map"] as Obj?)!!["y"] as Double?)) - UI.mapY) * num(z))
            val own: Boolean = Save.owns(id)
            val far: Double = maxOf(1.0, num(z))
            if (((((x < ((-150.0 * far) - num(V["x"]))) || (x > ((W + (150.0 * far)) + num(V["x"])))) || (y < ((-130.0 * far) - num((V["y"] as Double?))))) || (y > ((H + (230.0 * far)) + num((V["y"] as Double?)))))) {
                continue
            }
            if (!Sprites.Art_shopHouse(ctx, id, x, y, own, z)) {
                Sprites.Art_food(ctx, sh["icon"], x, (y - (60.0 * num(z))), (0.8 * num(z)))
            }
            over.push(arr(id, sh, x, y, own))
        }
        for (_t406 in over) {
            val _t407 = (_t406 as Arr)
            val id: String = _t407.s(0)
            val sh: Obj = _t407.o(1)
            val x: Double = _t407.d(2)
            val y: Double = _t407.d(3)
            val own: Boolean = _t407.b(4)
            val top: Double = (y + (136.0 * (k - num(z))))
            val bottom: Double = (y + (27.0 * (num(z) - k)))
            val sign: Double = UI.signLevel(id, sh)
            if (!truthy(sign)) {
                GUI.icon(ctx, "lock", x, ((y + (27.0 * num(z))) + 4.0), 12.0, null)
                continue
            }
            at(x, bottom, f@{ 
                Art.panel(ctx, -76.0, 40.0, 152.0, 24.0, 12.0, (if (own) "#fff1d6" else "#e6e2dc"), "#6a3410", 0.0)
                GUI.fit(ctx, sh["name"], 0.0, 52.5, 16.0, 138.0, (if (own) "#8a3c08" else "#5a5048"))
                if ((sign < 2.0)) {
                    return@f
                }
                val dc: String? = (obj("EASY" to "#39ff88", "MEDIUM" to "#ffe14d", "HARD" to "#ff9a1a", "EXPERT" to "#ff3b6b", "MASTER" to "#c04cff", "LEGEND" to "#ffffff")[str(sh["difficulty"])] as String?)
                Art.panel(ctx, -34.0, 27.0, 68.0, 15.0, 8.0, dc, "#5a2a0a", 0.0)
                Sprites.Art_text(ctx, sh["difficulty"], 0.0, 35.0, 10.0, "#1a1030", "center", 0.0, 900.0)
                Unit
            })
            if (((Save.data["shop"] as String?) == id)) {
                at(x, top, { 
                    val by: Double = (-158.0 - (abs(sin((t * 4.0))) * 12.0))
                    ctx.beginPath()
                    ctx.moveTo(0.0, (by + 24.0))
                    ctx.lineTo(-19.0, by)
                    ctx.lineTo(-8.0, by)
                    ctx.lineTo(-8.0, (by - 20.0))
                    ctx.lineTo(8.0, (by - 20.0))
                    ctx.lineTo(8.0, by)
                    ctx.lineTo(19.0, by)
                    ctx.closePath()
                    ctx.lineJoin = "round"
                    ctx.lineWidth = 7.0
                    ctx.strokeStyle = "#ffffff"
                    ctx.stroke()
                    ctx.lineWidth = 3.0
                    ctx.strokeStyle = "#1a6a1a"
                    ctx.stroke()
                    ctx.fillStyle = "#4cd038"
                    ctx.fill()
                })
            }
            if (((next != null) && (next!!.s(0) == id))) {
                at(x, top, { 
                    val by: Double = (-182.0 + (sin((t * 3.0)) * 3.0))
                    val ready: Boolean = (num(coins) >= num(sh["cost"]))
                    Art.panel(ctx, -72.0, by, 144.0, 46.0, 14.0, (if (ready) "#4cc832" else "#ff9a1a"), "#7a3408", 0.0)
                    Sprites.Art_text(ctx, (if (ready) "READY TO BUY!" else "NEXT SHOP"), 0.0, (by + 14.0), 15.0, "#ffffff", "center", 4.0, 900.0)
                    GUI.bar(ctx, -62.0, (by + 23.0), 124.0, 18.0, (num(coins) / num(sh["cost"])), "#ffc81e")
                    Sprites.Art_text(ctx, "${GUI.num2(minOf(num(coins), num(sh["cost"])))} / ${GUI.num2(sh["cost"])}", 0.0, (by + 33.0), 12.0, "#ffffff", "center", 3.0, 900.0)
                })
            }
        }
        GUI.ribbon(ctx, (158.0 - CONFIG.edgeX()), (36.0 - num((V["y"] as Double?))), "WORLD MAP", "#f0423a", 27.0)
        GUI.chip(ctx, ((W - 176.0) + CONFIG.edgeX()), (18.0 - num((V["y"] as Double?))), 156.0, "coin", GUI.num2(coins))
        if ((UI.shopCard != null)) {
            UI.drawCard(ctx, t)
        }
    }

    fun drawIntro(ctx: Ctx, g: Game) {
        val W: Double = CONFIG.W
        val age: Double = (CONFIG.INTRO - g.introT)
        val k: Double = (minOf(1.0, (age / 0.25)) - 1.0)
        val s: Double = (0.7 + (0.3 * ((1.0 + (((2.7 * k) * k) * k)) + ((1.7 * k) * k))))
        val out: Double = minOf(1.0, (g.introT / 0.2))
        ctx.save()
        ctx.globalAlpha = out
        ctx.fillStyle = "rgba(60,24,4,.45)"
        CONFIG.fill(ctx)
        val z: Double = (s * CONFIG.folkZoom())
        ctx.translate((W / 2.0), 270.0)
        ctx.scale(z, z)
        ctx.translate(((-W) / 2.0), -270.0)
        GUI.box(ctx, 270.0, 176.0, 420.0, (if ((g.challenge != null)) 246.0 else 190.0), "LEVEL ${str(g.level)}", "#ff4f86")
        g.perks.forEach { _key, _i ->
            val key = (_key as String)
            val i = num(_i)
            val b: Obj? = Boosts.item(key)
            val x: Double = ((W / 2.0) + ((i - ((g.perks.len - 1.0) / 2.0)) * 210.0))
            GUI.card(ctx, (x - 100.0), 434.0, 200.0, 42.0, true)
            GUI.icon(ctx, b!!.s("icon"), (x - 78.0), 455.0, 14.0, null)
            GUI.fit(ctx, b!!.s("say"), (x + 14.0), 456.0, 17.0, 150.0, "#a83a08")
        }
        GUI.icon(ctx, "coin", 352.0, 252.0, 26.0, null)
        Sprites.Art_text(ctx, GUI.num2(g.target), 388.0, 253.0, 36.0, "#ffffff", "left", 7.0, 900.0)
        GUI.icon(ctx, "clock", 520.0, 252.0, 25.0, null)
        Sprites.Art_text(ctx, UI.clock(g.time), 554.0, 253.0, 36.0, "#ffffff", "left", 7.0, 900.0)
        val c: String? = (obj("EASY" to "#4cc832", "MEDIUM" to "#ffb31a", "HARD" to "#f0382e")[g.diff.s("label")] as String?)
        val pw: Double = (if (truthy(g.twist)) 300.0 else 140.0)
        Art.rr(ctx, ((W / 2.0) - (pw / 2.0)), 300.0, pw, 36.0, 18.0)
        ctx.fillStyle = GUI.gloss(ctx, (if (truthy(g.twist)) "#a050e8" else c), 300.0, 36.0)
        ctx.fill()
        ctx.lineWidth = 3.0
        ctx.strokeStyle = GUI.INK
        ctx.stroke()
        Sprites.Art_text(ctx, (if (truthy(g.twist)) g.twistName else g.diff.s("label")), (W / 2.0), 318.0, 20.0, "#ffffff", "center", 5.0, 900.0)
        if ((g.challenge != null)) {
            UI.drawChallenge(ctx, g, 296.0, 350.0, 368.0, null)
        }
        ctx.restore()
    }
}
