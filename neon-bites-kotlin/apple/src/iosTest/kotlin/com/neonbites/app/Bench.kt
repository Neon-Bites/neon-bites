@file:OptIn(
    ExperimentalForeignApi::class,
    BetaInteropApi::class,
    kotlin.experimental.ExperimentalNativeApi::class,
)

package com.neonbites.app

import com.neonbites.apple.*
import com.neonbites.engine.*
import com.neonbites.game.*
import kotlinx.cinterop.*
import org.jetbrains.skia.*
import platform.Foundation.*
import platform.QuartzCore.CACurrentMediaTime

/* The Android tests (tools/apple_tests.py copies them) play here on an iPhone, with the iPhone's pictures, drawing and save file.
These are the few things from Java and Android that the tests use. */
object System {
    fun nanoTime() = (CACurrentMediaTime() * 1e9).toLong()

    fun getenv(n: String): String? = NSProcessInfo.processInfo.environment["NB_$n"] as String?

    fun getProperty(n: String): String? = if (n == "shots") getenv("SHOTS") else null
}

/** lets the phone do its background work in the meantime */
object Thread {
    fun sleep(ms: Int) {
        NSRunLoop.mainRunLoop.runUntilDate(NSDate.dateWithTimeIntervalSinceNow(ms / 1000.0))
    }
}

val Throwable.stackTrace: List<String>
    get() = getStackTrace().toList()

fun HashMap<String, Int>.merge(k: String, v: Int, f: (Int, Int) -> Int) {
    this[k] = this[k]?.let { f(it, v) } ?: v
}

fun <V> HashMap<String, V>.toSortedMap() =
    entries.sortedBy { it.key }.joinToString { "${it.key}=${it.value}" }

class File(val path: String) {
    constructor(dir: String, name: String) : this("$dir/$name")

    val name
        get() = path.substringAfterLast('/')

    fun exists() = NSFileManager.defaultManager.fileExistsAtPath(path)

    fun readText(): String = bytes(path)!!.decodeToString()

    fun writeText(t: String) {
        NSString.create(string = t).writeToFile(path, true, NSUTF8StringEncoding, null)
    }

    fun delete() {
        NSFileManager.defaultManager.removeItemAtPath(path, null)
    }

    fun listFiles(): List<File>? =
        NSFileManager.defaultManager.contentsOfDirectoryAtPath(path, null)?.map {
            File(path, it.toString())
        }
}

object RuntimeEnvironment {
    class App {
        val filesDir
            get() = Bench.phone.real.folder

        val assets = Assets()
    }

    /** the songs have another ending on an iPhone */
    class Assets {
        fun list(d: String): List<String>? =
            (File("$files/$d").listFiles().orEmpty() +
                    File(files + "/" + d.replace("snd", "music")).listFiles().orEmpty())
                .map { it.name.replace(".m4a", ".ogg") }
    }

    fun getApplication() = App()
}

/** An iPhone whose clock the tests set themselves. */
class AndroidPlatform(val real: ApplePlatform) : Platform by real {
    var clock = -1.0
    var date = -1.0
    var patient = false
    var onQuit = {}

    override fun millis() = if (clock >= 0) clock else real.millis()

    override fun unixSeconds() = if (date >= 0) date else real.unixSeconds()

    override fun quit() = onQuit()

    override fun picIfReady(name: String) = if (patient) real.picIfReady(name) else real.pic(name)

    override fun warm(names: List<String>) {
        if (patient) real.warm(names)
    }

    override fun warmed() = if (patient) real.warmed() else 1.0
}

/** The same as Android's Bench. */
object Bench {
    private val dir = System.getenv("SHOTS")!!

    init {
        files = System.getenv("FILES")!!
    }

    lateinit var phone: AndroidPlatform
    lateinit var game: Shell
    lateinit var ctx: SkiaCtx
    private val fonts by lazy { phone.real.fonts }
    private val apple by lazy { ApplePlatform().also { it.folder = System.getenv("FOLDER")!! } }
    lateinit var page: Surface
    var bad = 0
    var n = 0
    var W = 1920
    var H = 1080

    fun start(w: Int = 1920, h: Int = 1080, save: String? = null) {
        val f = File(apple.folder, "save.json")
        if (save == null) f.delete() else f.writeText(save)
        phone = AndroidPlatform(apple)
        phone.clock = 1000.0
        Host.os = phone
        game = Shell()
        ctx = SkiaCtx(fonts)
        size(w, h)
    }

    fun size(w: Int, h: Int) {
        W = w
        H = h
        page = Surface.makeRasterN32Premul(w, h)
        ctx.canvas = page.canvas
        game.resize(w.toDouble(), h.toDouble())
    }

    fun wait(t: Double, draw: Boolean = false) {
        var k = t
        while (k > 0) {
            step()
            if (draw) game.draw(ctx)
            k -= 1 / 60.0
        }
    }

    fun step() {
        phone.clock += 1000 / 60.0
        game.update(1 / 60.0)
    }

    fun booted() {
        var k = 0
        while (App.screen == "loading" && k++ < 600) step()
        ok("loads", App.screen != "loading")
    }

    fun alpha(x: Int, y: Int): Int {
        val b = Bitmap()
        b.allocPixels(ImageInfo.makeN32Premul(1, 1))
        page.readPixels(b, x, y)
        return b.getColor(0, 0) ushr 24
    }

    fun shot(name: String) {
        page.canvas.clear(0)
        game.draw(ctx)
        val d = page.makeImageSnapshot().encodeToData(EncodedImageFormat.JPEG, 80)!!.bytes
        d.usePinned {
            NSData.dataWithBytes(it.addressOf(0), d.size.toULong())
                .writeToFile("$dir/$name.jpg", true)
        }
    }

    fun ok(name: String, c: Boolean, x: Any? = "") {
        n++
        if (!c) {
            bad++
            println("FAIL $name ${str(x)}")
        }
    }

    private val s
        get() = minOf(W / 960.0, H / 540.0)

    fun sx(x: Double) = (W - 960 * s) / 2 + x * s

    fun sy(y: Double) = (H - 540 * s) / 2 + y * s

    fun press(x: Double, y: Double, id: Int = 0) = game.press(id, sx(x), sy(y))

    fun move(x: Double, y: Double, id: Int = 0) = game.move(id, sx(x), sy(y))

    fun lift(x: Double, y: Double, id: Int = 0) = game.lift(id, sx(x), sy(y))

    fun tap(x: Double, y: Double) {
        press(x, y)
        move(x + 1, y + 1)
        lift(x + 1, y + 1)
    }

    fun drag(a: Pair<Double, Double>, b: Pair<Double, Double>) {
        press(a.first, a.second)
        for (i in 1..4) move(
            a.first + (b.first - a.first) * i / 4,
            a.second + (b.second - a.second) * i / 4,
        )
        lift(b.first, b.second)
    }

    fun button(l: String): Boolean {
        for (q in UI.buttons) {
            val b = q as Obj
            if (str(b["label"]).startsWith(l) && b["disabled"] != true) {
                tap(b.d("x") + b.d("w") / 2, b.d("y") + b.d("h") / 2)
                return true
            }
        }
        ok("button $l", false, UI.buttons.map { b, _ -> (b as Obj)["label"] })
        return false
    }

    fun fresh() {
        Save.reset()
        Save.data["tut"] = true
    }

    fun end(name: String) {
        println(
            "$name: $n checks, $bad failed" +
                (if (notThere.isEmpty()) "" else "   not there: $notThere")
        )
        val b = bad
        n = 0
        bad = 0
        if (b > 0) throw AssertionError("$name: $b failed")
    }
}
