package com.neonbites.app

import com.neonbites.engine.*
import com.neonbites.game.*
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.io.File
import kotlin.math.*

/** The web game played these games with fixed dice (tests/twin.js). With the same dice and the same touches this game must do exactly the same. */
@RunWith(RobolectricTestRunner::class) @Config(sdk = [34], application = android.app.Application::class)
class TwinTest {
    private fun v(x: Any?): String = when (x) { null, false -> "-"; is Double -> if (x.isNaN()) "-" else str(round(x * 1e5) / 1e5 + 0.0); is String -> if (x == "") "\"\"" else x; else -> x.toString() }
    private fun look(path: List<String>, from: Any?): Any? { var o = from; for (k in path) o = if (k == "length") len(o) else if (o is Arr) o[k.toInt()] else prop(o, k); return o }
    private fun close(a: Any?, b: Any?): Boolean = if (a is Double && b is Double) abs(a - b) <= 2e-5 * max(1.0, abs(a) / 1000) || (a.isNaN() && b.isNaN()) else if (a is Double && a.isNaN()) b == null || b == false else v(a) == v(b)
    private fun tree(a: Any?, b: Any?, at: String): String? = when {
        a is Obj && b is Obj -> (a.map.keys + b.map.keys).firstNotNullOfOrNull { tree(a[it], b[it], "$at.$it") }
        a is Arr && b is Arr -> if (a.count != b.count) "$at has ${b.count} not ${a.count}" else (0 until a.count).firstNotNullOfOrNull { tree(a[it], b[it], "$at.$it") }
        else -> if (close(a, b)) null else "$at: web ${v(a)}, kotlin ${v(b)}"
    }
    private val draw = System.getenv("DRAW") != null        // also draw while playing; drawing rolls dice too, so then nothing is compared
    private var rolls = 0; private var at = -1
    private fun differs(s: Obj): String? {
        if (s["screen"] != App.screen) return "screen: web ${s["screen"]}, kotlin ${App.screen}"
        if (s.d("dice").toInt() != rolls) return "dice rolled: web ${str(s["dice"])}, kotlin $rolls"
        tree(parseJson(s.s("save")), parseJson(toJson(Save.data)), "save")?.let { return it }
        for ((k, x) in s.map) if (k.startsWith("g.")) { val y = look(k.substring(2).split('.'), App.game); if (!close(x, y)) return "$k: web ${v(x)}, kotlin ${v(y)}" }
        val b = UI.buttons.map { q, _ -> val o = q as Obj; "${if ("label" in o.map) str(o["label"]) else "undefined"}|${v(o["x"])}|${v(o["y"])}|${o["disabled"] == true}" }.join(";"); if (b != s.s("buttons").replace("|undefined", "|-")) return "buttons:\n  web    ${s["buttons"]}\n  kotlin $b"
        val m = s.s("map").split(','); val n = listOf(UI.mapX, UI.mapY, UI.mapZ); for (i in 0..2) if (abs(m[i].toDouble() - num(n[i])) > 1e-3) return "map: web $m, kotlin $n"
        return null
    }
    private fun play(f: File) {
        val r = parseJson(f.readText())!!; val j = r.o("job"); val steps = r.a("steps"); Bench.start(960, 540); Bench.booted()
        val phone = Bench.phone; phone.clock = 1000.0; phone.date = j.d("date"); var s = j.d("seed").toLong(); rolls = 0; dice = { rolls++; s = (s * 48271) % 2147483647; (s / 2147483647.0).also { v -> if (System.getenv("DICE")?.toInt() == at) println("R $rolls " + Throwable().stackTrace.drop(3).take(3).joinToString("<") { it.className.substringAfterLast(".") + "." + it.methodName }) } }
        Save.data = parseJson(j.s("save"))!!; App.t = 0.0; Tips.last = null; App.wait = null; CONFIG.useShop(Save.data.s("shop")); App.game = null; App.go(j.s("go")); if (j["level"] != null) App.startLevel(j.d("level"), j["daily"] == true)
        var before = 0
        for (n in 0 until steps.count) {
            val q = steps.o(n); at = n
            try {
                phone.clock += 1000.0 / 30; Bench.game.update(1 / 30.0)
                for (e0 in q.a("ev")) { val e = e0 as Arr; when (e.s(0)) {
                    "t" -> App.tap(e.d(1), e.d(2), null, e.d(3)); "m" -> App.move(e.d(1), e.d(2), null, null, e.d(3)); "u" -> App.up(e.d(1), e.d(2), e.d(3)); "c" -> App.up(null, null, e.d(1)); "a" -> App.arrow(e.d(1), e.d(2))
                    "start" -> (App.zoom["start"] as () -> Boolean)(); "pinch" -> (App.zoom["pinch"] as (Double, Double, Double, Double, Double) -> Unit)(e.d(1), e.d(2), e.d(3), e.d(4), e.d(5)); "end" -> (App.zoom["end"] as (Double, Double) -> Unit)(e.d(1), e.d(2)) } }
            } catch (x: Throwable) { Bench.ok("${f.name} step $n on ${App.screen}", false, "$x\n" + x.stackTrace.take(5).joinToString("\n") { "      $it" }); return }
            if (!draw && q.d("d").toInt() != rolls) { Bench.bad++; println("FAIL ${f.name} step $n (after ${q.a("ev").map { e, _ -> (e as Arr).join(" ") }.join("; ")}): dice rolled ${q.d("d").toInt() - before} times in the web, ${rolls - before} here; customers ${App.game?.customers?.len}"); return }; before = rolls
            if (draw) { if (n % 12 == 3 || q.a("ev").count > 1 && n % 3 == 0) try { Bench.game.draw(Bench.ctx); Bench.n++ } catch (x: Throwable) { Bench.ok("${f.name} drawing step $n on ${App.screen}", false, "$x\n" + x.stackTrace.take(5).joinToString("\n") { "      $it" }); return }; before = rolls; continue }
            val want = q["s"] as Obj?; if (want != null) { Bench.n++; val d = differs(want); if (d != null) { Bench.bad++; println("FAIL ${f.name} step $n (after ${(max(0, n - 24)..n).flatMap { steps.o(it).a("ev").map { e, _ -> (e as Arr).join(" ") }.toList() }.takeLast(4)}): $d"); return } }
        }
    }
    @Test fun a() = part(0); @Test fun b() = part(1); @Test fun c() = part(2)
    private fun part(k: Int) {
        val only = System.getenv("TWIN"); val l = File(System.getProperty("shots")!!, "../twin").listFiles()!!.filter { it.name.endsWith(".json") && (only == null || only in it.name) }.sortedBy { it.name }; Bench.n = 0; Bench.bad = 0
        for ((i, f) in l.withIndex()) if (i % 3 == k) play(f); dice = null; Bench.end("twins $k")
    }
}
