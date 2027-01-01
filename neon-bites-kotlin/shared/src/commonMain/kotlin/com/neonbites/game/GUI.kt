// Made by tools/convert.js from the game code. Change the game there, not here.
@file:Suppress("ALL", "UNCHECKED_CAST")

package com.neonbites.game

import com.neonbites.engine.*
import kotlin.math.*

object GUI {
    lateinit var INK: String
    lateinit var CREAM: String
    lateinit var TROUGH: String
    lateinit var ICONS: Obj
    lateinit var SHADES: Obj

    fun setup() {
        INK = "#5a2a0a"
        CREAM = "#fff3dc"
        TROUGH = "#6e330a"
        ICONS = obj("coin" to { c_: Ctx, _u1: Boolean? ->
            var c: Ctx = c_
            val ribs: Arr = arr(-1.0, -0.5, 0.0, 0.5, 1.0)
            GUI.poly(c, arr(arr(-9.0, 9.0), arr(9.0, 9.0), arr(11.0, 17.0), arr(-11.0, 17.0)))
            GUI.fs(c, "#ffb06a", 4.0)
            c.beginPath()
            c.moveTo(-5.0, 14.0)
            c.lineTo(-17.0, 1.0)
            for (_t106 in arr(arr(-14.0, -9.0, -21.0, -5.0), arr(-5.0, -16.0, -12.0, -18.0), arr(5.0, -16.0, 0.0, -22.0), arr(14.0, -9.0, 12.0, -18.0), arr(17.0, 1.0, 21.0, -5.0))) {
                val _t107 = (_t106 as Arr)
                val x: Double = _t107.d(0)
                val y: Double = _t107.d(1)
                val qx: Double = _t107.d(2)
                val qy: Double = _t107.d(3)
                c.quadraticCurveTo(qx, qy, x, y)
            }
            c.lineTo(5.0, 14.0)
            c.closePath()
            GUI.fs(c, SkinArt.lin(c, 0.0, -18.0, 0.0, 15.0, arr(arr(0.0, "#ffc2dc"), arr(0.5, "#ff7fb2"), arr(1.0, "#ff9a5c"))), 4.0)
            c.beginPath()
            for (_k in ribs) {
                val k = num(_k)
                c.moveTo((k * 3.0), 11.0)
                c.lineTo((k * 12.0), (-12.0 + (abs(k) * 9.0)))
            }
            c.lineWidth = 2.0
            c.strokeStyle = "#d8437f"
            c.stroke()
            c.beginPath()
            c.ellipse(-8.0, -8.0, 4.6, 2.4, -0.8, 0.0, 7.0)
            c.fillStyle = "rgba(255,255,255,.85)"
            c.fill()
        }, "star" to { c_: Ctx, off_: Boolean? ->
            var c: Ctx = c_
            var off: Boolean? = off_
            GUI.starPath(c)
            GUI.fs(c, (if ((off == true)) "#c9b494" else SkinArt.lin(c, 0.0, -18.0, 0.0, 18.0, arr(arr(0.0, "#fff27a"), arr(0.55, "#ffc81e"), arr(1.0, "#ff9d0a")))), 5.0, (if ((off == true)) "#9a7f5c" else GUI.INK))
            if (!(off == true)) {
                c.beginPath()
                c.ellipse(-5.0, -4.0, 5.0, 2.6, -0.8, 0.0, 7.0)
                c.fillStyle = "rgba(255,255,255,.75)"
                c.fill()
            }
        }, "mission" to { c_: Ctx, _u1: Boolean? ->
            var c: Ctx = c_
            Art.rr(c, -14.0, -15.0, 28.0, 33.0, 4.0)
            GUI.fs(c, "#c9661c", 4.0)
            Art.rr(c, -10.0, -10.0, 20.0, 24.0, 2.0)
            c.fillStyle = "#fff8e8"
            c.fill()
            Art.rr(c, -7.0, -19.0, 14.0, 8.0, 3.0)
            GUI.fs(c, "#ffc81e", 3.0)
            for (_y in arr(-4.0, 3.0, 10.0)) {
                val y = num(_y)
                c.beginPath()
                c.moveTo(-7.0, y)
                c.lineTo(-5.0, (y + 2.0))
                c.lineTo(-2.0, (y - 3.0))
                c.lineWidth = 2.5
                c.strokeStyle = "#2a9a1a"
                c.stroke()
                c.beginPath()
                c.moveTo(2.0, y)
                c.lineTo(7.0, y)
                c.strokeStyle = GUI.INK
                c.stroke()
            }
        }, "gift" to { c_: Ctx, _u1: Boolean? ->
            var c: Ctx = c_
            Art.rr(c, -15.0, -4.0, 30.0, 21.0, 3.0)
            GUI.fs(c, "#ff4f86", 4.0)
            Art.rr(c, -18.0, -10.0, 36.0, 9.0, 3.0)
            GUI.fs(c, "#ff7aa8", 4.0)
            c.fillStyle = "#ffe14d"
            c.fillRect(-3.5, -9.0, 7.0, 25.0)
            for (_s in arr(-1.0, 1.0)) {
                val s = num(_s)
                c.beginPath()
                c.ellipse((s * 7.0), -15.0, 6.5, 4.0, (s * 0.5), 0.0, 7.0)
                GUI.fs(c, "#ffc81e", 3.0)
            }
        }, "trophy" to { c_: Ctx, _u1: Boolean? ->
            var c: Ctx = c_
            for (_s in arr(-1.0, 1.0)) {
                val s = num(_s)
                c.beginPath()
                c.ellipse((s * 11.0), -7.0, 7.0, 7.0, 0.0, 0.0, 7.0)
                c.lineWidth = 7.0
                c.strokeStyle = GUI.INK
                c.stroke()
                c.lineWidth = 3.0
                c.strokeStyle = "#ffc81e"
                c.stroke()
            }
            Art.rr(c, -10.0, 13.0, 20.0, 6.0, 2.0)
            GUI.fs(c, "#c9661c", 3.5)
            Art.rr(c, -3.0, 4.0, 6.0, 10.0, 1.0)
            GUI.fs(c, "#ffb31a", 3.0)
            c.beginPath()
            c.moveTo(-12.0, -17.0)
            c.lineTo(12.0, -17.0)
            c.quadraticCurveTo(12.0, 6.0, 0.0, 7.0)
            c.quadraticCurveTo(-12.0, 6.0, -12.0, -17.0)
            c.closePath()
            GUI.fs(c, SkinArt.lin(c, 0.0, -17.0, 0.0, 8.0, arr(arr(0.0, "#fff27a"), arr(1.0, "#ffa814"))), 4.0)
            c.beginPath()
            c.ellipse(-6.0, -9.0, 2.2, 5.0, 0.1, 0.0, 7.0)
            c.fillStyle = "rgba(255,255,255,.8)"
            c.fill()
        }, "clock" to { c_: Ctx, _u1: Boolean? ->
            var c: Ctx = c_
            for (_s in arr(-1.0, 1.0)) {
                val s = num(_s)
                c.beginPath()
                c.arc((s * 10.0), -14.0, 5.5, 0.0, 7.0)
                GUI.fs(c, "#ffb81e", 3.0)
            }
            c.beginPath()
            c.arc(0.0, 1.0, 15.5, 0.0, 7.0)
            GUI.fs(c, "#ff5a4a", 4.0)
            c.beginPath()
            c.arc(0.0, 1.0, 11.0, 0.0, 7.0)
            c.fillStyle = "#ffffff"
            c.fill()
            c.beginPath()
            c.moveTo(0.0, -6.0)
            c.lineTo(0.0, 1.0)
            c.lineTo(5.0, 4.0)
            c.lineWidth = 3.2
            c.strokeStyle = GUI.INK
            c.stroke()
        }, "flame" to { c_: Ctx, _u1: Boolean? ->
            var c: Ctx = c_
            c.beginPath()
            c.moveTo(1.0, -19.0)
            c.bezierCurveTo(4.0, -9.0, 16.0, -6.0, 14.0, 6.0)
            c.bezierCurveTo(13.0, 15.0, 6.0, 18.0, 0.0, 18.0)
            c.bezierCurveTo(-8.0, 18.0, -14.0, 13.0, -14.0, 5.0)
            c.bezierCurveTo(-14.0, -1.0, -10.0, -4.0, -9.0, -9.0)
            c.bezierCurveTo(-5.0, -7.0, -4.0, -5.0, -4.0, -2.0)
            c.bezierCurveTo(0.0, -7.0, 1.0, -12.0, 1.0, -19.0)
            c.closePath()
            GUI.fs(c, SkinArt.lin(c, 0.0, -18.0, 0.0, 18.0, arr(arr(0.0, "#ff4a2a"), arr(1.0, "#ff9a1a"))), 4.0)
            c.beginPath()
            c.moveTo(1.0, -3.0)
            c.bezierCurveTo(3.0, 3.0, 8.0, 4.0, 7.0, 10.0)
            c.bezierCurveTo(6.0, 16.0, -6.0, 16.0, -7.0, 10.0)
            c.bezierCurveTo(-7.0, 6.0, -1.0, 4.0, 1.0, -3.0)
            c.closePath()
            c.fillStyle = "#ffe45a"
            c.fill()
        }, "heart" to { c_: Ctx, _u1: Boolean? ->
            var c: Ctx = c_
            c.beginPath()
            c.moveTo(0.0, 16.0)
            c.bezierCurveTo(-24.0, 0.0, -18.0, -17.0, -8.0, -15.0)
            c.bezierCurveTo(-3.0, -14.0, 0.0, -10.0, 0.0, -7.0)
            c.bezierCurveTo(0.0, -10.0, 3.0, -14.0, 8.0, -15.0)
            c.bezierCurveTo(18.0, -17.0, 24.0, 0.0, 0.0, 16.0)
            c.closePath()
            GUI.fs(c, SkinArt.lin(c, 0.0, -16.0, 0.0, 16.0, arr(arr(0.0, "#ff8a9a"), arr(1.0, "#f0284a"))), 4.0)
            c.beginPath()
            c.ellipse(-8.0, -8.0, 4.0, 2.6, -0.7, 0.0, 7.0)
            c.fillStyle = "rgba(255,255,255,.8)"
            c.fill()
        }, "bolt" to { c_: Ctx, _u1: Boolean? ->
            var c: Ctx = c_
            GUI.poly(c, arr(arr(4.0, -19.0), arr(-12.0, 3.0), arr(-2.0, 3.0), arr(-5.0, 19.0), arr(12.0, -5.0), arr(2.0, -5.0)))
            GUI.fs(c, SkinArt.lin(c, 0.0, -18.0, 0.0, 18.0, arr(arr(0.0, "#fff27a"), arr(1.0, "#ffa814"))), 4.5)
        }, "plate" to { c_: Ctx, _u1: Boolean? ->
            var c: Ctx = c_
            c.beginPath()
            c.ellipse(0.0, 3.0, 19.0, 12.0, 0.0, 0.0, 7.0)
            GUI.fs(c, "#ffffff", 4.0)
            c.beginPath()
            c.ellipse(0.0, 2.0, 12.0, 7.0, 0.0, 0.0, 7.0)
            c.lineWidth = 2.5
            c.strokeStyle = "#6ab0e0"
            c.stroke()
        }, "pan" to { c_: Ctx, _u1: Boolean? ->
            var c: Ctx = c_
            c.beginPath()
            c.moveTo(8.0, 8.0)
            c.lineTo(18.0, 17.0)
            c.lineWidth = 9.0
            c.strokeStyle = GUI.INK
            c.lineCap = "round"
            c.stroke()
            c.lineWidth = 4.0
            c.strokeStyle = "#e8641c"
            c.stroke()
            c.beginPath()
            c.arc(-3.0, -3.0, 14.0, 0.0, 7.0)
            GUI.fs(c, "#4a5262", 4.0)
            c.beginPath()
            c.arc(-3.0, -3.0, 9.5, 0.0, 7.0)
            c.fillStyle = "#6a7488"
            c.fill()
            c.beginPath()
            c.arc(-3.0, -3.0, 7.0, 3.4, 4.6)
            c.lineWidth = 2.5
            c.strokeStyle = "rgba(255,255,255,.7)"
            c.stroke()
        }, "jar" to { c_: Ctx, _u1: Boolean? ->
            var c: Ctx = c_
            Art.rr(c, -13.0, -9.0, 26.0, 27.0, 7.0)
            GUI.fs(c, "#c8f0ff", 4.0)
            c.save()
            c.clip()
            for (_t110 in arr(arr(-7.0, 14.0), arr(5.0, 14.0), arr(-1.0, 6.0), arr(9.0, 7.0), arr(-10.0, 5.0))) {
                val _t111 = (_t110 as Arr)
                val x: Double = _t111.d(0)
                val y: Double = _t111.d(1)
                c.beginPath()
                c.arc(x, y, 6.0, 0.0, 7.0)
                c.fillStyle = "#ff8fbc"
                c.fill()
                c.lineWidth = 1.6
                c.strokeStyle = "#c83a74"
                c.stroke()
            }
            c.restore()
            Art.rr(c, -15.0, -16.0, 30.0, 8.0, 3.0)
            GUI.fs(c, "#ff6a4a", 3.5)
        }, "trash" to { c_: Ctx, _u1: Boolean? ->
            var c: Ctx = c_
            GUI.poly(c, arr(arr(-12.0, -7.0), arr(12.0, -7.0), arr(9.0, 17.0), arr(-9.0, 17.0)))
            GUI.fs(c, "#4cc05a", 4.0)
            c.beginPath()
            for (_x in arr(-4.0, 4.0)) {
                val x = num(_x)
                c.moveTo(x, -2.0)
                c.lineTo((x * 0.8), 12.0)
            }
            c.lineWidth = 2.5
            c.strokeStyle = "#2a7a34"
            c.stroke()
            Art.rr(c, -15.0, -14.0, 30.0, 7.0, 3.0)
            GUI.fs(c, "#7ae07a", 3.5)
        }, "sad" to { c_: Ctx, _u1: Boolean? ->
            var c: Ctx = c_
            c.beginPath()
            c.arc(0.0, 0.0, 17.0, 0.0, 7.0)
            GUI.fs(c, "#ffb03a", 4.0)
            c.fillStyle = GUI.INK
            for (_s in arr(-1.0, 1.0)) {
                val s = num(_s)
                c.beginPath()
                c.arc((s * 6.0), -3.0, 2.6, 0.0, 7.0)
                c.fill()
            }
            c.beginPath()
            c.arc(0.0, 12.0, 7.0, 3.9, 5.5)
            c.lineWidth = 3.0
            c.strokeStyle = GUI.INK
            c.stroke()
        }, "happy" to { c_: Ctx, _u1: Boolean? ->
            var c: Ctx = c_
            c.beginPath()
            c.arc(0.0, 0.0, 17.0, 0.0, 7.0)
            GUI.fs(c, "#ffd23f", 4.0)
            c.fillStyle = GUI.INK
            for (_s in arr(-1.0, 1.0)) {
                val s = num(_s)
                c.beginPath()
                c.arc((s * 6.0), -4.0, 2.6, 0.0, 7.0)
                c.fill()
            }
            c.beginPath()
            c.arc(0.0, 1.0, 9.0, 0.35, 2.8)
            c.lineWidth = 3.0
            c.strokeStyle = GUI.INK
            c.stroke()
        }, "lock" to { c_: Ctx, _u1: Boolean? ->
            var c: Ctx = c_
            c.beginPath()
            c.arc(0.0, -5.0, 8.0, PI, 0.0)
            c.lineTo(8.0, 2.0)
            c.moveTo(-8.0, -5.0)
            c.lineTo(-8.0, 2.0)
            c.lineCap = "round"
            c.lineWidth = 9.0
            c.strokeStyle = GUI.INK
            c.stroke()
            c.lineWidth = 4.0
            c.strokeStyle = "#e6edf4"
            c.stroke()
            Art.rr(c, -13.0, -2.0, 26.0, 19.0, 5.0)
            GUI.fs(c, "#ffc02a", 4.0)
            c.beginPath()
            c.arc(0.0, 6.0, 3.0, 0.0, 7.0)
            c.fillStyle = GUI.INK
            c.fill()
            c.fillRect(-1.3, 6.0, 2.6, 6.0)
        }, "map" to { c_: Ctx, _u1: Boolean? ->
            var c: Ctx = c_
            for (_t114 in arr("#8ee07a", "#fff3c4", "#7ad0f4").entries()) {
                val _t115 = (_t114 as Arr)
                val i: Double = _t115.d(0)
                val col: String = _t115.s(1)
                val x: Double = (-18.0 + (i * 12.0))
                val d: Double = (if (truthy((i % 2.0))) 4.0 else 0.0)
                GUI.poly(c, arr(arr(x, (-10.0 + d)), arr((x + 12.0), ((-10.0 + 4.0) - d)), arr((x + 12.0), ((14.0 + 4.0) - d)), arr(x, (14.0 + d))))
                GUI.fs(c, col, 3.5)
            }
            c.beginPath()
            c.moveTo(3.0, 9.0)
            c.bezierCurveTo(-7.0, -4.0, -6.0, -17.0, 3.0, -17.0)
            c.bezierCurveTo(12.0, -17.0, 13.0, -4.0, 3.0, 9.0)
            c.closePath()
            GUI.fs(c, "#ff4a4a", 3.5)
            c.beginPath()
            c.arc(3.0, -8.0, 3.2, 0.0, 7.0)
            c.fillStyle = "#ffffff"
            c.fill()
        }, "upgrade" to { c_: Ctx, _u1: Boolean? ->
            var c: Ctx = c_
            GUI.poly(c, arr(arr(0.0, -18.0), arr(16.0, -2.0), arr(7.0, -2.0), arr(7.0, 8.0), arr(-7.0, 8.0), arr(-7.0, -2.0), arr(-16.0, -2.0)))
            GUI.fs(c, SkinArt.lin(c, 0.0, -18.0, 0.0, 10.0, arr(arr(0.0, "#b8ff7a"), arr(1.0, "#4cc832"))), 4.0)
            Art.rr(c, -7.0, 12.0, 14.0, 6.0, 2.0)
            GUI.fs(c, "#4cc832", 3.5)
        }, "levels" to { c_: Ctx, _u1: Boolean? ->
            var c: Ctx = c_
            c.beginPath()
            c.moveTo(-11.0, 18.0)
            c.lineTo(-11.0, -16.0)
            c.lineWidth = 8.0
            c.strokeStyle = GUI.INK
            c.lineCap = "round"
            c.stroke()
            c.lineWidth = 3.0
            c.strokeStyle = "#ffffff"
            c.stroke()
            c.beginPath()
            c.moveTo(-9.0, -16.0)
            c.bezierCurveTo(-2.0, -20.0, 6.0, -10.0, 17.0, -15.0)
            c.lineTo(17.0, 3.0)
            c.bezierCurveTo(6.0, 8.0, -2.0, -2.0, -9.0, 2.0)
            c.closePath()
            GUI.fs(c, "#ff5a6a", 3.5)
            c.save()
            c.translate(4.0, -6.0)
            c.scale(0.36, 0.36)
            GUI.starPath(c)
            c.fillStyle = "#ffffff"
            c.fill()
            c.restore()
        }, "play" to { c_: Ctx, _u1: Boolean? ->
            var c: Ctx = c_
            GUI.solid(c, { c_: Ctx ->
                var c: Ctx = c_
                c.moveTo(14.0, 0.0)
                c.lineTo(-9.0, -14.0)
                c.lineTo(-9.0, 14.0)
                c.closePath()
            })
        }, "pause" to { c_: Ctx, _u1: Boolean? ->
            var c: Ctx = c_
            GUI.line(c, { c_: Ctx ->
                var c: Ctx = c_
                for (_x in arr(-7.0, 7.0)) {
                    val x = num(_x)
                    c.moveTo(x, -10.0)
                    c.lineTo(x, 10.0)
                }
            }, 7.0)
        }, "home" to { c_: Ctx, _u1: Boolean? ->
            var c: Ctx = c_
            GUI.solid(c, { c_: Ctx ->
                var c: Ctx = c_
                c.moveTo(-11.0, -1.0)
                c.lineTo(-11.0, 14.0)
                c.lineTo(11.0, 14.0)
                c.lineTo(11.0, -1.0)
                c.closePath()
            })
            GUI.solid(c, { c_: Ctx ->
                var c: Ctx = c_
                c.moveTo(0.0, -16.0)
                c.lineTo(17.0, 0.0)
                c.lineTo(-17.0, 0.0)
                c.closePath()
            })
            c.fillStyle = GUI.INK
            Art.rr(c, -4.0, 4.0, 8.0, 10.0, 2.0)
            c.fill()
        }, "back" to { c_: Ctx, _u1: Boolean? ->
            var c: Ctx = c_
            GUI.line(c, { c_: Ctx ->
                var c: Ctx = c_
                c.moveTo(14.0, 0.0)
                c.lineTo(-12.0, 0.0)
                c.moveTo(-2.0, -11.0)
                c.lineTo(-13.0, 0.0)
                c.lineTo(-2.0, 11.0)
            })
        }, "next" to { c_: Ctx, _u1: Boolean? ->
            var c: Ctx = c_
            GUI.line(c, { c_: Ctx ->
                var c: Ctx = c_
                c.moveTo(-5.0, -11.0)
                c.lineTo(6.0, 0.0)
                c.lineTo(-5.0, 11.0)
            }, 7.0)
        }, "prev" to { c_: Ctx, _u1: Boolean? ->
            var c: Ctx = c_
            GUI.line(c, { c_: Ctx ->
                var c: Ctx = c_
                c.moveTo(5.0, -11.0)
                c.lineTo(-6.0, 0.0)
                c.lineTo(5.0, 11.0)
            }, 7.0)
        }, "retry" to { c_: Ctx, _u1: Boolean? ->
            var c: Ctx = c_
            val d: Arr = arr({ c_: Ctx ->
                var c: Ctx = c_
                c.arc(0.0, 1.0, 12.0, 0.35, 5.0)
            }, { c_: Ctx ->
                var c: Ctx = c_
                c.moveTo(16.0, -7.0)
                c.lineTo(3.0, -2.0)
                c.lineTo(4.0, -18.0)
                c.closePath()
            })
            c.lineCap = "round"
            c.lineJoin = c.lineCap
            for (_t118 in arr(arr(11.0, GUI.INK), arr(5.0, "#ffffff"))) {
                val _t119 = (_t118 as Arr)
                val w: Double = _t119.d(0)
                val col: String = _t119.s(1)
                c.beginPath()
                (d[0] as (Ctx) -> Unit)(c)
                c.lineWidth = w
                c.strokeStyle = col
                c.stroke()
                c.beginPath()
                (d[1] as (Ctx) -> Unit)(c)
                c.lineWidth = (w - 4.0)
                c.stroke()
                c.fillStyle = col
                c.fill()
            }
        }, "help" to { c_: Ctx, _u1: Boolean? ->
            var c: Ctx = c_
            GUI.line(c, { c_: Ctx ->
                var c: Ctx = c_
                c.arc(0.0, -6.0, 7.5, 3.4, 7.2)
                c.quadraticCurveTo(0.0, 1.0, 0.0, 5.0)
            }, 5.5)
            GUI.line(c, { c_: Ctx ->
                var c: Ctx = c_
                c.moveTo(0.0, 14.0)
                c.lineTo(0.0, 14.1)
            }, 7.0)
        }, "plus" to { c_: Ctx, _u1: Boolean? ->
            var c: Ctx = c_
            GUI.line(c, { c_: Ctx ->
                var c: Ctx = c_
                c.moveTo(-12.0, 0.0)
                c.lineTo(12.0, 0.0)
                c.moveTo(0.0, -12.0)
                c.lineTo(0.0, 12.0)
            }, 7.0)
        }, "minus" to { c_: Ctx, _u1: Boolean? ->
            var c: Ctx = c_
            GUI.line(c, { c_: Ctx ->
                var c: Ctx = c_
                c.moveTo(-12.0, 0.0)
                c.lineTo(12.0, 0.0)
            }, 7.0)
        }, "check" to { c_: Ctx, _u1: Boolean? ->
            var c: Ctx = c_
            GUI.line(c, { c_: Ctx ->
                var c: Ctx = c_
                c.moveTo(-12.0, 1.0)
                c.lineTo(-3.0, 10.0)
                c.lineTo(13.0, -9.0)
            }, 7.0)
        }, "close" to { c_: Ctx, _u1: Boolean? ->
            var c: Ctx = c_
            GUI.line(c, { c_: Ctx ->
                var c: Ctx = c_
                c.moveTo(-9.0, -9.0)
                c.lineTo(9.0, 9.0)
                c.moveTo(9.0, -9.0)
                c.lineTo(-9.0, 9.0)
            }, 7.0)
        }, "sound" to { c_: Ctx, _u1: Boolean? ->
            var c: Ctx = c_
            GUI.solid(c, { c_: Ctx ->
                var c: Ctx = c_
                c.moveTo(-15.0, -5.0)
                c.lineTo(-8.0, -5.0)
                c.lineTo(1.0, -13.0)
                c.lineTo(1.0, 13.0)
                c.lineTo(-8.0, 5.0)
                c.lineTo(-15.0, 5.0)
                c.closePath()
            })
            GUI.line(c, { c_: Ctx ->
                var c: Ctx = c_
                c.arc(2.0, 0.0, 7.0, -0.8, 0.8)
                c.moveTo((2.0 + (14.0 * cos(-0.8))), (14.0 * sin(-0.8)))
                c.arc(2.0, 0.0, 14.0, -0.8, 0.8)
            }, 3.5)
        }, "gear" to { c_: Ctx, _u1: Boolean? ->
            var c: Ctx = c_
            for (_t122 in arr(arr(3.2, GUI.INK), arr(0.0, "#ffffff"))) {
                val _t123 = (_t122 as Arr)
                val d: Double = _t123.d(0)
                val col: String = _t123.s(1)
                c.fillStyle = col
                for (_i in 0 until 8) {
                    val i = _i.toDouble()
                    c.save()
                    c.rotate(((i * PI) / 4.0))
                    Art.rr(c, (-4.0 - d), (-17.0 - d), (8.0 + (2.0 * d)), (12.0 + d), 2.0)
                    c.fill()
                    c.restore()
                }
                c.beginPath()
                c.arc(0.0, 0.0, (12.0 + d), 0.0, 7.0)
                c.fill()
            }
            c.beginPath()
            c.arc(0.0, 0.0, 5.5, 0.0, 7.0)
            c.fillStyle = GUI.INK
            c.fill()
        }, "music" to { c_: Ctx, _u1: Boolean? ->
            var c: Ctx = c_
            val d: (Ctx) -> Unit = { c_: Ctx ->
                var c: Ctx = c_
                c.moveTo(-6.0, 11.0)
                c.lineTo(-6.0, -11.0)
                c.lineTo(11.0, -15.0)
                c.lineTo(11.0, 7.0)
            }
            val dots: (Double) -> Unit = { r_: Double ->
                var r: Double = r_
                for (_t130 in arr(arr(-10.0, 11.0), arr(7.0, 7.0))) {
                    val _t131 = (_t130 as Arr)
                    val x: Double = _t131.d(0)
                    val y: Double = _t131.d(1)
                    c.beginPath()
                    c.ellipse(x, y, r, (r * 0.8), -0.3, 0.0, 7.0)
                    c.fill()
                }
            }
            c.fillStyle = GUI.INK
            dots(8.5)
            GUI.line(c, d, 5.0)
            c.fillStyle = "#ffffff"
            dots(5.5)
        }, "nomusic" to { c_: Ctx, _u1: Boolean? ->
            var c: Ctx = c_
            (GUI.ICONS["music"] as (Ctx, Boolean?) -> Unit)(c, null)
            GUI.line(c, { c_: Ctx ->
                var c: Ctx = c_
                c.moveTo(-14.0, -13.0)
                c.lineTo(15.0, 14.0)
            }, 4.0)
        }, "mute" to { c_: Ctx, _u1: Boolean? ->
            var c: Ctx = c_
            GUI.solid(c, { c_: Ctx ->
                var c: Ctx = c_
                c.moveTo(-15.0, -5.0)
                c.lineTo(-8.0, -5.0)
                c.lineTo(1.0, -13.0)
                c.lineTo(1.0, 13.0)
                c.lineTo(-8.0, 5.0)
                c.lineTo(-15.0, 5.0)
                c.closePath()
            })
            GUI.line(c, { c_: Ctx ->
                var c: Ctx = c_
                c.moveTo(7.0, -5.0)
                c.lineTo(16.0, 5.0)
                c.moveTo(16.0, -5.0)
                c.lineTo(7.0, 5.0)
            }, 4.0)
        })
        SHADES = obj("#39ff88" to "#4cc832", "#22e4ff" to "#2aa8f0", "#ffe14d" to "#ffb31a", "#ff2e88" to "#ff4f86", "#ffffff" to GUI.CREAM)
    }

    fun mix(a: Any?, b: String, k: Double): String {
        return Art.lerpColor(a, b, k)
    }

    fun gloss(ctx: Ctx, c: Any?, y: Double?, h: Double?): Grad {
        return SkinArt.lin(ctx, 0.0, num(y), 0.0, (num(y) + num(h)), arr(arr(0.0, GUI.mix(c, "#ffffff", 0.4)), arr(0.5, c), arr(0.54, GUI.mix(c, "#000000", 0.05)), arr(1.0, GUI.mix(c, "#7a3000", 0.16))))
    }

    fun fs(c: Ctx, fill: Any?, lw: Double = 3.5, line: String = GUI.INK) {
        c.lineCap = "round"
        c.lineJoin = c.lineCap
        if (truthy(fill)) {
            c.fillStyle = fill
        }
        c.lineWidth = lw
        c.strokeStyle = line
        c.stroke()
        if (truthy(fill)) {
            c.fill()
        }
    }

    fun poly(c: Ctx, pts: Arr) {
        c.beginPath()
        pts.forEach { _t278, _i ->
            val _t279 = (_t278 as Arr)
            val x: Double = _t279.d(0)
            val y: Double = _t279.d(1)
            val i = num(_i)
            if (truthy(i)) {
                c.lineTo(x, y)
            } else {
                c.moveTo(x, y)
            }
        }
        c.closePath()
    }

    fun starPath(c: Ctx, R: Double = 18.0, r: Double = 8.6) {
        c.beginPath()
        for (_i in 0 until 10) {
            val i = _i.toDouble()
            val a: Double = (((-PI) / 2.0) + ((i * PI) / 5.0))
            val q: Double = (if (truthy((i % 2.0))) r else R)
            c.lineTo((q * cos(a)), ((q * sin(a)) + 1.0))
        }
        c.closePath()
    }

    fun line(c: Ctx, draw: (Ctx) -> Unit, w: Double = 6.0) {
        c.lineCap = "round"
        c.lineJoin = c.lineCap
        for (_t280 in arr(arr((w + 6.0), GUI.INK), arr(w, "#ffffff"))) {
            val _t281 = (_t280 as Arr)
            val lw: Double = _t281.d(0)
            val col: String = _t281.s(1)
            c.beginPath()
            draw(c)
            c.lineWidth = lw
            c.strokeStyle = col
            c.stroke()
        }
    }

    fun solid(c: Ctx, draw: (Ctx) -> Unit, fill: String = "#ffffff") {
        c.beginPath()
        draw(c)
        GUI.fs(c, fill, 6.0)
    }

    fun icon(ctx: Ctx, name: String?, x: Any?, y: Double?, r_: Double? = null, off: Boolean?) {
        val r: Double = r_ ?: 14.0
        ctx.save()
        ctx.translate(num(x), num(y))
        ctx.scale((r / 20.0), (r / 20.0))
        (GUI.ICONS[str(name)] as ((Ctx, Boolean?) -> Unit)?)!!(ctx, off)
        ctx.restore()
    }

    fun num2(n: Any?): String {
        var s: String = "${str(floor(num(n) + 0.5))}"
        var out: String = ""
        while ((s.len > 3.0)) {
            out = ",${s.cut(-3.0)}${out}"
            s = s.cut(0.0, -3.0)
        }
        return (s + out)
    }

    fun width(ctx: Ctx, s: Any?, size: Double, weight: Double = 900.0): Double {
        ctx.save()
        ctx.font = (if ((weight >= 700.0)) "${str(size)}px \"Lilita One\", \"Trebuchet MS\", sans-serif" else "600 ${str(size)}px \"Fredoka\", \"Trebuchet MS\", sans-serif")
        val bits: Arr = "${str(s)}".splitArr(CONFIG.CURRENCY)
        val w: Double = (ctx.measureText(bits.join("")).width + (((bits.len - 1.0) * size) * 1.2))
        ctx.restore()
        return w
    }

    fun fit(ctx: Ctx, s: Any?, x: Any?, y: Double, size: Double, max: Double, color: String, align: String = "center", glow: Double = 0.0, weight: Double = 900.0) {
        val w: Double = GUI.width(ctx, s, size, weight)
        Sprites.Art_text(ctx, s, x, y, (if ((w > max)) ((size * max) / w) else size), color, align, glow, weight)
    }

    fun wrap(ctx: Ctx, s: Any?, x: Any?, y: Double, size: Double, max: Double, lh: Double, color: String, align: String = "left") {
        val out: Arr = arr("")
        for (_w in str(s).splitArr(" ")) {
            val w = (_w as String)
            val n: String? = (out[(out.len - 1.0)] as String?)
            val q: String = (if (truthy(n)) ((n!! + " ") + w) else w)
            if ((truthy(n) && (GUI.width(ctx, q, size, 600.0) > max))) {
                out.push(w)
            } else {
                out[(out.len - 1.0)] = q
            }
        }
        out.forEach { _l, _i ->
            val l = (_l as String)
            val i = num(_i)
            Sprites.Art_text(ctx, l, x, (y + ((i - ((out.len - 1.0) / 2.0)) * lh)), size, color, align, 0.0, 600.0)
        }
    }

    fun shade(ctx: Ctx, blur: Double, dy: Double, f: () -> Unit) {
        ctx.save()
        ctx.shadowColor = "rgba(50,20,0,.45)"
        ctx.shadowBlur = blur
        ctx.shadowOffsetY = dy
        f()
        ctx.restore()
    }

    fun ribbon(ctx: Ctx, x: Double, y: Double, title: String, color_: Any? = null, size: Double = 32.0) {
        val color: Any? = color_ ?: "#f0423a"
        val w: Double = maxOf(200.0, (GUI.width(ctx, title, size) + 76.0))
        val h: Double = (size * 1.62)
        val dark: String = GUI.mix(color, "#4a1000", 0.4)
        for (_s in arr(-1.0, 1.0)) {
            val s = num(_s)
            ctx.save()
            ctx.translate((x + ((s * w) / 2.0)), y)
            ctx.scale(s, 1.0)
            GUI.poly(ctx, arr(arr(-22.0, (((-h) / 2.0) + 12.0)), arr(34.0, (((-h) / 2.0) + 12.0)), arr(20.0, 8.0), arr(34.0, ((h / 2.0) + 12.0)), arr(-22.0, ((h / 2.0) + 12.0))))
            GUI.fs(ctx, GUI.mix(color, "#7a1000", 0.22), 3.5)
            GUI.poly(ctx, arr(arr(-22.0, (h / 2.0)), arr(0.0, (h / 2.0)), arr(-22.0, ((h / 2.0) + 12.0))))
            GUI.fs(ctx, dark, 3.0)
            ctx.restore()
        }
        GUI.shade(ctx, 8.0, 4.0, { 
            Art.rr(ctx, (x - (w / 2.0)), (y - (h / 2.0)), w, h, 10.0)
            ctx.fillStyle = color
            ctx.fill()
        })
        Art.rr(ctx, (x - (w / 2.0)), (y - (h / 2.0)), w, h, 10.0)
        ctx.fillStyle = GUI.gloss(ctx, color, (y - (h / 2.0)), h)
        ctx.fill()
        ctx.lineWidth = 3.5
        ctx.strokeStyle = GUI.INK
        ctx.stroke()
        Art.rr(ctx, ((x - (w / 2.0)) + 8.0), ((y - (h / 2.0)) + 5.0), (w - 16.0), (h * 0.24), (h * 0.12))
        ctx.fillStyle = "rgba(255,255,255,.32)"
        ctx.fill()
        Sprites.Art_text(ctx, title, x, (y + 1.0), size, "#ffffff", "center", 8.0, 900.0)
    }

    fun box(ctx: Ctx, x: Double, y: Double, w: Double, h: Double, title: String, color: Any?) {
        GUI.shade(ctx, 22.0, 9.0, { 
            Art.rr(ctx, x, y, w, h, 28.0)
            ctx.fillStyle = "#c9661c"
            ctx.fill()
        })
        Art.rr(ctx, x, y, w, h, 28.0)
        ctx.fillStyle = SkinArt.lin(ctx, 0.0, y, 0.0, (y + h), arr(arr(0.0, "#ffc65c"), arr(0.35, "#ffa533"), arr(1.0, "#e67818")))
        ctx.fill()
        ctx.lineWidth = 4.0
        ctx.strokeStyle = GUI.INK
        ctx.stroke()
        Art.rr(ctx, (x + 5.0), (y + 5.0), (w - 10.0), (h - 10.0), 24.0)
        ctx.lineWidth = 2.5
        ctx.strokeStyle = "rgba(255,255,255,.5)"
        ctx.stroke()
        Art.rr(ctx, (x + 13.0), (y + 13.0), (w - 26.0), (h - 26.0), 18.0)
        ctx.fillStyle = SkinArt.lin(ctx, 0.0, y, 0.0, (y + h), arr(arr(0.0, "#fff8e8"), arr(1.0, "#ffe8c0")))
        ctx.fill()
        ctx.lineWidth = 3.0
        ctx.strokeStyle = "#c8701a"
        ctx.stroke()
        if (truthy(title)) {
            GUI.ribbon(ctx, (x + (w / 2.0)), (y + 6.0), title, color)
        }
    }

    fun card(ctx: Ctx, x: Double, y: Double, w: Double, h: Double, special: Boolean?) {
        GUI.shade(ctx, 5.0, 2.0, { 
            Art.rr(ctx, x, y, w, h, 14.0)
            ctx.fillStyle = (if ((special == true)) "#ffd45a" else "#ffffff")
            ctx.fill()
        })
        Art.rr(ctx, x, y, w, h, 14.0)
        if ((special == true)) {
            ctx.fillStyle = SkinArt.lin(ctx, 0.0, y, 0.0, (y + h), arr(arr(0.0, "#ffee9a"), arr(1.0, "#ffc936")))
            ctx.fill()
        }
        ctx.lineWidth = 3.0
        ctx.strokeStyle = (if ((special == true)) "#e07a10" else "#efc083")
        ctx.stroke()
    }

    fun bar(ctx: Ctx, x: Double, y: Double, w: Double, h: Double, k: Double, color: Any?) {
        Art.rr(ctx, x, y, w, h, (h / 2.0))
        ctx.fillStyle = SkinArt.lin(ctx, 0.0, y, 0.0, (y + h), arr(arr(0.0, "#4e2204"), arr(1.0, "#8a4614")))
        ctx.fill()
        val fw: Double = (maxOf(0.0, minOf(1.0, k)) * (w - 4.0))
        if ((fw > 1.0)) {
            ctx.save()
            Art.rr(ctx, (x + 2.0), (y + 2.0), (w - 4.0), (h - 4.0), ((h - 4.0) / 2.0))
            ctx.clip()
            ctx.fillStyle = (if ((typeOf(color) == "string")) GUI.gloss(ctx, (color as String), y, h) else (color as Grad))
            ctx.fillRect((x + 2.0), (y + 2.0), fw, (h - 4.0))
            ctx.fillStyle = "rgba(255,255,255,.35)"
            ctx.fillRect((x + 2.0), (y + 3.0), fw, (h * 0.26))
            ctx.restore()
        }
        Art.rr(ctx, x, y, w, h, (h / 2.0))
        ctx.lineWidth = 2.5
        ctx.strokeStyle = GUI.INK
        ctx.stroke()
    }

    fun chip(ctx: Ctx, x: Double, y: Double, w: Double, name: String, value: Any?, color: String = "#ffffff") {
        GUI.shade(ctx, 5.0, 2.0, { 
            Art.rr(ctx, x, y, w, 34.0, 17.0)
            ctx.fillStyle = GUI.TROUGH
            ctx.fill()
        })
        Art.rr(ctx, x, y, w, 34.0, 17.0)
        ctx.fillStyle = SkinArt.lin(ctx, 0.0, y, 0.0, (y + 34.0), arr(arr(0.0, "#5a2706"), arr(1.0, "#94501a")))
        ctx.fill()
        ctx.lineWidth = 3.0
        ctx.strokeStyle = "#ffb84a"
        ctx.stroke()
        GUI.icon(ctx, name, (x + 16.0), (y + 17.0), 21.0, null)
        GUI.fit(ctx, "${str(value)}", ((x + 20.0) + ((w - 20.0) / 2.0)), (y + 18.0), 21.0, (w - 52.0), color, "center", 4.0)
    }

    fun tint(ctx: Ctx, a: Double = 0.55) {
        ctx.fillStyle = SkinArt.rad(ctx, (CONFIG.W / 2.0), (CONFIG.H / 2.0), 620.0, arr(arr(0.0, "rgba(80,36,8,${str((a - 0.12))})"), arr(1.0, "rgba(40,14,0,${str((a + 0.25))})")))
        CONFIG.fill(ctx)
    }

    fun Art_button(ctx: Ctx, x: Any?, y: Double?, w: Any?, h: Double?, label: String?, size: Double, color: String?, off: Boolean?, o: Obj = obj()) {
        val c: String? = (if ((off == true)) "#b5a999" else (GUI.SHADES[str(color)] as String?).let { _t285 -> if (truthy(_t285)) _t285 else color })
        val r: Double = (if (((o["round"] as Boolean?) == true)) (num(h) / 2.0) else minOf(20.0, (num(h) * 0.42)))
        val e: Double = maxOf(3.0, (num(h) * 0.1))
        val pale: Boolean = (c == GUI.CREAM)
        GUI.shade(ctx, 8.0, 4.0, { 
            Art.rr(ctx, x, y, w, h, r)
            ctx.fillStyle = GUI.mix(c, "#5a2400", 0.45)
            ctx.fill()
        })
        Art.rr(ctx, x, y, w, (num(h) - e), r)
        ctx.fillStyle = GUI.gloss(ctx, c, y, h)
        ctx.fill()
        Art.rr(ctx, (num(x) + 4.0), (num(y) + 3.5), (num(w) - 8.0), ((num(h) - e) - 7.0), maxOf(2.0, (r - 4.0)))
        ctx.lineWidth = 2.0
        ctx.strokeStyle = "rgba(255,255,255,.45)"
        ctx.stroke()
        Art.rr(ctx, (num(x) + (r * 0.5)), (num(y) + (num(h) * 0.08)), (num(w) - r), (num(h) * 0.24), (num(h) * 0.12))
        ctx.fillStyle = "rgba(255,255,255,.36)"
        ctx.fill()
        Art.rr(ctx, x, y, w, h, r)
        ctx.lineWidth = maxOf(2.5, minOf(3.8, (num(h) * 0.065)))
        ctx.strokeStyle = GUI.INK
        ctx.stroke()
        val cy: Double = ((num(y) + ((num(h) - e) / 2.0)) + 1.0)
        val col: String = (if ((off == true)) "#fff8ee" else (if (pale) "#7a3c10" else "#ffffff"))
        val g: Double = (if (pale) 0.0 else 6.0)
        if (((o["tile"] as Boolean?) == true)) {
            GUI.icon(ctx, (o["icon"] as String?), (num(x) + (num(w) / 2.0)), (num(y) + (num(h) * 0.36)), (num(h) * 0.27), null)
            GUI.fit(ctx, label, (num(x) + (num(w) / 2.0)), (num(y) + (num(h) * 0.74)), size, (num(w) - 12.0), col, "center", g)
            return
        }
        if (!(truthy((o["icon"] as String?)))) {
            if (truthy(label)) {
                GUI.fit(ctx, label!!, (num(x) + (num(w) / 2.0)), cy, size, (num(w) - 16.0), col, "center", g)
            }
            return
        }
        if (!truthy(label)) {
            GUI.icon(ctx, (o["icon"] as String?)!!, (num(x) + (num(w) / 2.0)), cy, (num(h) * 0.33), null)
            return
        }
        val ir: Double = (o["iconSize"] as Double?).let { _t287 -> if (truthy(_t287)) num(_t287) else minOf((num(h) * 0.32), (size * 0.8)) }
        val tw: Double = minOf(GUI.width(ctx, label!!, size), ((num(w) - (ir * 2.0)) - 30.0))
        val x0: Double = (num(x) + ((((num(w) - tw) - (ir * 2.0)) - 9.0) / 2.0))
        ctx.save()
        if ((off == true)) {
            ctx.globalAlpha = 0.75
        }
        GUI.icon(ctx, (o["icon"] as String?)!!, (x0 + ir), cy, ir, null)
        ctx.restore()
        if (truthy((o["sub"] as String?))) {
            GUI.fit(ctx, label!!, (((x0 + (ir * 2.0)) + 9.0) + (tw / 2.0)), (cy - (num(h) * 0.13)), size, (tw + 2.0), col, "center", g)
            Sprites.Art_text(ctx, (o["sub"] as String?)!!, (((x0 + (ir * 2.0)) + 9.0) + (tw / 2.0)), (cy + (num(h) * 0.24)), (size * 0.46), "#f4ffd8", "center", 4.0, 900.0)
        } else {
            GUI.fit(ctx, label!!, (((x0 + (ir * 2.0)) + 9.0) + (tw / 2.0)), cy, size, (tw + 2.0), col, "center", g)
        }
    }

    fun alert(ctx: Ctx, x: Double, y: Double, t: Double, size: Double = 24.0) {
        val q: Double = ((size / 24.0) * (1.0 + (0.09 * sin((t * 6.0)))))
        ctx.save()
        ctx.translate(x, (y - (abs(sin((t * 3.0))) * 2.0)))
        ctx.scale(q, q)
        GUI.shade(ctx, 4.0, 2.0, { 
            Art.rr(ctx, -12.0, -12.0, 24.0, 24.0, 7.0)
            ctx.fillStyle = "#e8281e"
            ctx.fill()
        })
        Art.rr(ctx, -12.0, -12.0, 24.0, 24.0, 7.0)
        ctx.fillStyle = GUI.gloss(ctx, "#f0302a", -12.0, 24.0)
        ctx.fill()
        ctx.lineWidth = 2.5
        ctx.strokeStyle = "#ffffff"
        ctx.stroke()
        Art.rr(ctx, -13.5, -13.5, 27.0, 27.0, 8.0)
        ctx.lineWidth = 1.5
        ctx.strokeStyle = GUI.INK
        ctx.stroke()
        ctx.fillStyle = "#ffffff"
        ctx.beginPath()
        ctx.moveTo(-3.0, -8.0)
        ctx.lineTo(3.0, -8.0)
        ctx.lineTo(1.8, 2.5)
        ctx.lineTo(-1.8, 2.5)
        ctx.closePath()
        ctx.fill()
        ctx.beginPath()
        ctx.arc(0.0, 6.5, 2.5, 0.0, 7.0)
        ctx.fill()
        ctx.restore()
    }

    fun logo(ctx: Ctx, x: Double, y: Double, t: Double) {
        val im = Sprites.img("logo") ?: return                    // 480 x 300 units with the sign centred like the drawn one
        ctx.save(); ctx.translate(x, y); ctx.drawImage(im, -240.0, -100.0, 480.0, 300.0)
        val k = (t * 0.35) % 1.6
        if (k < 1.0) Sprites.img("logo_shine")?.let { ctx.sweep(it, -240.0, -100.0, 480.0, 300.0, -200.0 + k * 400.0) }
        ctx.restore()
    }
}
