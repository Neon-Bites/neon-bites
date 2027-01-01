@file:Suppress("UNCHECKED_CAST")

package com.neonbites.engine

import kotlin.math.*

/** Anything with named parts that can be looked up by name. */
abstract class Thing {
    open fun prop(name: String): Any? = null
    open fun put(name: String, v: Any?) { error("cannot set $name") }
    fun assign(o: Obj) { for ((k, v) in o.map) put(k, v) }
}

/** asked for a part that this kind of thing does not have; tests look at this list */
val notThere = HashSet<String>()
fun none(kind: String, name: String): Any? { if (notThere.size < 200) notThere.add("$kind.$name"); return null }

/** A small record of named values: a shop, an order, a button. Keeps the order things were added in. */
class Obj : Thing() {
    val map = LinkedHashMap<String, Any?>()
    operator fun get(k: String): Any? = map[k]
    operator fun set(k: String, v: Any?) { map[k] = v }
    fun d(k: String): Double = (map[k] as Double?) ?: Double.NaN
    fun s(k: String): String = map[k] as String
    fun b(k: String): Boolean = map[k] == true
    fun a(k: String): Arr = map[k] as Arr
    fun o(k: String): Obj = map[k] as Obj
    override fun prop(name: String) = map[name]
    override fun put(name: String, v: Any?) { map[name] = v }
    fun keys(): Arr = Arr().also { r -> for (k in map.keys) r.push(k) }
    fun values(): Arr = Arr().also { r -> for (v in map.values) r.push(v) }
    fun entries(): Arr = Arr().also { r -> for ((k, v) in map) r.push(arr(k, v)) }
}

/** A list. Reading past the end gives null, as the game code expects. */
class Arr(cap: Int = 8) : Iterable<Any?> {
    private var v = arrayOfNulls<Any?>(max(cap, 1))
    var count = 0; private set
    val len: Double get() = count.toDouble()
    operator fun get(i: Int): Any? = if (i in 0 until count) v[i] else null
    operator fun get(i: Double): Any? = get(i.toInt())
    operator fun set(i: Int, x: Any?) { while (count <= i) push(null); v[i] = x }
    operator fun set(i: Double, x: Any?) = set(i.toInt(), x)
    fun d(i: Int): Double = (get(i) as Double?) ?: Double.NaN
    fun d(i: Double): Double = d(i.toInt())
    fun s(i: Int): String = get(i) as String
    fun s(i: Double): String = get(i) as String
    fun b(i: Int): Boolean = get(i) == true
    fun b(i: Double): Boolean = get(i) == true
    fun a(i: Int): Arr = get(i) as Arr
    fun a(i: Double): Arr = get(i) as Arr
    fun o(i: Int): Obj = get(i) as Obj
    fun o(i: Double): Obj = get(i) as Obj
    fun push(x: Any?) { if (count == v.size) v = v.copyOf(count * 2); v[count++] = x }
    fun push(vararg xs: Any?) { for (x in xs) push(x) }
    fun addAll(o: Arr) { for (x in o.slice()) push(x) }
    fun pop(): Any? = if (count == 0) null else v[--count].also { v[count] = null }
    fun shift(): Any? { if (count == 0) return null; val x = v[0]; removeAt(0); return x }
    fun removeAt(i: Int) { for (j in i until count - 1) v[j] = v[j + 1]; v[--count] = null }
    /** can be changed while it is being walked through */
    override fun iterator() = object : Iterator<Any?> { var i = 0; override fun hasNext() = i < count; override fun next() = v[i++] }

    inline fun map(f: (Any?, Double) -> Any?): Arr { val r = Arr(count); var i = 0; while (i < count) { r.push(f(this[i], i.toDouble())); i++ }; return r }
    inline fun filter(f: (Any?, Double) -> Boolean): Arr { val r = Arr(count); var i = 0; while (i < count) { val x = this[i]; if (f(x, i.toDouble())) r.push(x); i++ }; return r }
    inline fun forEach(f: (Any?, Double) -> Unit) { var i = 0; while (i < count) { f(this[i], i.toDouble()); i++ } }
    inline fun find(f: (Any?, Double) -> Boolean): Any? { var i = 0; while (i < count) { val x = this[i]; if (f(x, i.toDouble())) return x; i++ }; return null }
    inline fun findIndex(f: (Any?, Double) -> Boolean): Double { var i = 0; while (i < count) { if (f(this[i], i.toDouble())) return i.toDouble(); i++ }; return -1.0 }
    inline fun some(f: (Any?, Double) -> Boolean): Boolean { var i = 0; while (i < count) { if (f(this[i], i.toDouble())) return true; i++ }; return false }
    inline fun every(f: (Any?, Double) -> Boolean): Boolean { var i = 0; while (i < count) { if (!f(this[i], i.toDouble())) return false; i++ }; return true }
    inline fun flatMap(f: (Any?, Double) -> Any?): Arr { val r = Arr(); var i = 0; while (i < count) { val x = f(this[i], i.toDouble()); if (x is Arr) r.addAll(x) else r.push(x); i++ }; return r }
    inline fun reduce(start: Any?, f: (Any?, Any?) -> Any?): Any? { var a = start; var i = 0; while (i < count) { a = f(a, this[i]); i++ }; return a }
    /** in place; equal items keep their order. The same steps as in a web browser, so that even a shuffle by sorting gives the same result. */
    inline fun sort(f: (Any?, Any?) -> Double): Arr {
        if (count < 2) return this
        var run = 2; val down = f(this[1], this[0]) < 0.0
        while (run < count) { val o = f(this[run], this[run - 1]); if (if (down) o >= 0.0 else o < 0.0) break; run++ }
        if (down) for (i in 0 until run / 2) { val x = this[i]; this[i] = this[run - 1 - i]; this[run - 1 - i] = x }
        for (i in run until count) {
            val x = this[i]; var left = 0; var right = i
            while (left < right) { val mid = left + (right - left) / 2; if (f(x, this[mid]) < 0.0) right = mid else left = mid + 1 }
            var k = i; while (k > left) { this[k] = this[k - 1]; k-- }; this[left] = x
        }
        return this
    }
    fun sort(): Arr = sort { a, b -> str(a).compareTo(str(b)).toDouble() }
    fun has(x: Any?): Boolean = indexOf(x) >= 0
    fun indexOf(x: Any?): Double { for (i in 0 until count) if (same(v[i], x)) return i.toDouble(); return -1.0 }
    fun at(i: Double): Any? = get(if (i < 0) count + i.toInt() else i.toInt())
    fun slice(from: Double = 0.0, to: Double = len): Arr { val a = if (from < 0) max(0, count + from.toInt()) else from.toInt(); val b = min(count, if (to < 0) count + to.toInt() else to.toInt()); val r = Arr(max(1, b - a)); for (i in a until b) r.push(v[i]); return r }
    fun splice(at: Double, del: Double) { repeat(del.toInt()) { if (at.toInt() < count) removeAt(at.toInt()) } }
    fun splice(at: Double, del: Double, x: Any?) { splice(at, del); push(null); for (j in count - 1 downTo at.toInt() + 1) v[j] = v[j - 1]; v[at.toInt()] = x }
    fun concat(o: Arr): Arr { val r = Arr(count + o.count); for (x in this) r.push(x); for (x in o) r.push(x); return r }
    fun join(by: String = ","): String = joinToString(by) { str(it) }
    fun reverse(): Arr { for (i in 0 until count / 2) { val x = v[i]; v[i] = v[count - 1 - i]; v[count - 1 - i] = x }; return this }
    fun entries(): Arr = map { x, i -> arr(i, x) }
    fun max(): Double = fold(Double.NEGATIVE_INFINITY) { a, x -> max(a, num(x)) }
    fun min(): Double = fold(Double.POSITIVE_INFINITY) { a, x -> min(a, num(x)) }
}

fun arr(vararg xs: Any?): Arr { val r = Arr(xs.size); for (x in xs) r.push(x); return r }
fun obj(vararg xs: Pair<String, Any?>): Obj { val r = Obj(); for ((k, x) in xs) r[k] = x; return r }
fun merged(vararg os: Obj?): Obj { val r = Obj(); for (o in os) if (o != null) r.map.putAll(o.map); return r }
fun Obj.assign(o: Obj): Obj { map.putAll(o.map); return this }
fun fromEntries(a: Arr): Obj { val r = Obj(); for (e in a) r[str((e as Arr)[0])] = e[1]; return r }
inline fun gen(n: Double, f: (Any?, Double) -> Any?): Arr { val r = Arr(); for (i in 0 until n.toInt()) r.push(f(null, i.toDouble())); return r }
fun filled(n: Double, x: Any?): Arr { val r = Arr(); repeat(n.toInt()) { r.push(x) }; return r }

/** a number, or "not a number" when nothing is there: then every comparison with it is false */
fun num(x: Any?): Double = when (x) { is Double -> x; null -> Double.NaN; is Boolean -> if (x) 1.0 else 0.0; is String -> x.toDoubleOrNull() ?: Double.NaN; else -> Double.NaN }
fun num(x: Double?): Double = x ?: Double.NaN
fun num(x: Double): Double = x
fun truthy(x: Double): Boolean = x != 0.0 && !x.isNaN()
fun truthy(x: Double?): Boolean = x != null && truthy(x as Double)
fun truthy(x: String?): Boolean = !x.isNullOrEmpty()
fun truthy(x: Any?): Boolean = when (x) { null, Unit -> false; is Boolean -> x; is Double -> x != 0.0 && !x.isNaN(); is String -> x.isNotEmpty(); else -> true }
fun same(a: Any?, b: Any?): Boolean = if (a is Double && b is Double) (a as Double) == (b as Double) else if (a is String || a is Boolean) a == b else a === b
fun typeOf(x: Any?): String = when (x) { null -> "undefined"; is String -> "string"; is Double -> "number"; is Boolean -> "boolean"; is Function<*> -> "function"; else -> "object" }
fun str(x: Double): String = if (x == floor(x) && abs(x) < 1e15) x.toLong().toString() else x.toString()
fun str(x: Any?): String = when (x) { is String -> x; is Double -> str(x as Double); is Arr -> x.join(); null -> "null"; else -> x.toString() }
fun plus(a: Any?, b: Any?): Any = if (a is String || b is String) str(a) + str(b) else num(a) + num(b)
fun len(x: Any?): Double = when (x) { is Arr -> x.len; is String -> x.length.toDouble(); else -> Double.NaN }
fun at(o: Any?, k: Any?): Any? = when (o) { is Arr -> if (k is Double) o[k] else null; is String -> o.getOrNull(num(k).toInt())?.toString(); is Thing -> o.prop(str(k)); else -> null }
fun prop(o: Any?, k: String): Any? = when (o) { is Thing -> o.prop(k); is Arr -> if (k == "length") o.len else null; else -> null }
fun putAny(o: Any?, k: Any?, v: Any?) { when (o) { is Thing -> o.put(str(k), v); is Arr -> o[num(k)] = v } }
/** something to do that was handed over by the engine */
fun callAny(f: Any?): Any? = (f as () -> Any?)()
fun upTo(x: Double): Int = if (x.isNaN()) 0 else ceil(x).toInt()
fun hex(s: String): Double = s.toLong(16).toDouble()
fun fixed(x: Double, k: Double): String { val n = k.toInt(); val p = 10.0.pow(n); val r = round(abs(x) * p).toLong(); val s = r.toString().padStart(n + 1, '0'); return (if (x < 0 && r != 0L) "-" else "") + s.dropLast(n) + (if (n > 0) "." + s.takeLast(n) else "") }
fun matches(re: String, s: String): Boolean = regs.getOrPut(re) { Regex(re) }.containsMatchIn(s)
private val regs = HashMap<String, Regex>()
fun pickOne(a: Arr): Any? = a[random() * a.count]
/** tests can load the dice */
var dice: (() -> Double)? = null
fun random(): Double = dice?.invoke() ?: kotlin.random.Random.nextDouble()
fun String.cut(from: Double = 0.0, to: Double = length.toDouble()): String { val a = (if (from < 0) length + from.toInt() else from.toInt()).coerceIn(0, length); val b = (if (to < 0) length + to.toInt() else to.toInt()).coerceIn(0, length); return if (b > a) substring(a, b) else "" }
/** for something that may be text or a list */
fun cutAny(x: Any?, from: Double = 0.0, to: Double? = null): Any? = if (x is Arr) x.slice(from, to ?: x.len) else str(x).let { it.cut(from, to ?: it.len) }
fun String.splitArr(by: String): Arr { val r = Arr(); if (by.isEmpty()) for (c in this) r.push(c.toString()) else for (p in split(by)) r.push(p); return r }
val String.len: Double get() = length.toDouble()

/* ---------- things to do a moment later ---------- */
internal class Timer(var ms: Double, val f: () -> Unit)
internal val timers = ArrayList<Timer>()
fun later(ms: Double, f: () -> Unit) { timers.add(Timer(ms, f)) }
internal fun runTimers(dt: Double) { for (t in timers.toList()) { t.ms -= dt * 1000; if (t.ms <= 0) { timers.remove(t); t.f() } } }
fun now(): Double = Host.os.millis()

/* ---------- saves ---------- */
fun toJson(x: Any?): String = StringBuilder().also { write(it, x) }.toString()
private fun write(o: StringBuilder, x: Any?) { when (x) {
    null -> o.append("null"); is Boolean -> o.append(x); is Double -> o.append(if (x.isNaN() || x.isInfinite()) "null" else str(x as Double))
    is Obj -> { o.append('{'); var first = true; for ((k, v) in x.map) { if (!first) o.append(','); first = false; write(o, k); o.append(':'); write(o, v) }; o.append('}') }
    is Arr -> { o.append('['); x.forEach { v, i -> if (i > 0) o.append(','); write(o, v) }; o.append(']') }
    else -> { o.append('"'); for (c in x.toString()) when { c == '"' || c == '\\' -> o.append('\\').append(c); c < ' ' -> o.append("\\u").append(c.code.toString(16).padStart(4, '0')); else -> o.append(c) }; o.append('"') }
} }
/** null when there is no (whole) save */
fun parseJson(s: String?): Obj? = if (s.isNullOrBlank()) null else try { Reader(s).value() as? Obj } catch (e: Exception) { null }
private class Reader(val s: String) { var i = 0
    fun ws() { while (i < s.length && s[i] <= ' ') i++ }
    fun value(): Any? { ws(); return when (val c = s[i]) {
        '{' -> { i++; val o = Obj(); ws(); if (s[i] == '}') { i++; return o }; while (true) { ws(); val k = text(); ws(); require(s[i++] == ':'); o[k] = value(); ws(); if (s[i++] == '}') return o }; @Suppress("UNREACHABLE_CODE") o }
        '[' -> { i++; val a = Arr(); ws(); if (s[i] == ']') { i++; return a }; while (true) { a.push(value()); ws(); if (s[i++] == ']') return a }; @Suppress("UNREACHABLE_CODE") a }
        '"' -> text()
        't' -> { i += 4; true } 'f' -> { i += 5; false } 'n' -> { i += 4; null }
        else -> { val a = i; while (i < s.length && s[i] in "+-0123456789.eE") i++; require(i > a) { "unexpected $c" }; s.substring(a, i).toDouble() } } }
    fun text(): String { require(s[i++] == '"'); val o = StringBuilder(); while (true) { val c = s[i++]; if (c == '"') return o.toString(); if (c != '\\') { o.append(c); continue }
        when (val e = s[i++]) { 'n' -> o.append('\n'); 't' -> o.append('\t'); 'r' -> o.append('\r'); 'b' -> o.append('\b'); 'f' -> o.append('\u000c'); 'u' -> { o.append(s.substring(i, i + 4).toInt(16).toChar()); i += 4 }; else -> o.append(e) } } }
}
