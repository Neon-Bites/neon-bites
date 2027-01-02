@file:OptIn(ExperimentalForeignApi::class, BetaInteropApi::class)
package com.neonbites.apple

import com.neonbites.engine.Pic
import com.neonbites.engine.Platform
import com.neonbites.engine.color as colorOf
import kotlinx.cinterop.*
import platform.Foundation.*
import platform.QuartzCore.CACurrentMediaTime
import platform.darwin.dispatch_async
import platform.darwin.dispatch_get_main_queue
import platform.posix.memcpy

/** Where the game's files are inside the app. */
internal var files: String = NSBundle.mainBundle.resourcePath!!          // the tests keep them somewhere else
internal fun bytes(path: String): ByteArray? { val d = NSData.dataWithContentsOfFile(path) ?: return null; val n = d.length.toInt(); val b = ByteArray(n); if (n > 0) b.usePinned { memcpy(it.addressOf(0), d.bytes, d.length) }; return b }

/** Pictures, sounds, the save file and the clock of an iPhone or iPad. */
class ApplePlatform : Platform {
    val fonts = Clock.mark("start").let { Fonts(bytes("$files/fonts/lilita.ttf")!!, bytes("$files/fonts/fredoka.ttf")!!) }
    val sounds = Sounds().also { Clock.mark("sounds") }
    private val crew = NSOperationQueue().apply { maxConcurrentOperationCount = 3; qualityOfService = NSQualityOfServiceUserInitiated }
    private val pics = Pictures(
        NSFileManager.defaultManager.contentsOfDirectoryAtPath("$files/img", null).orEmpty().map { it.toString() }.filter { it.endsWith(".webp") }.map { it.removeSuffix(".webp") },
        { bytes("$files/img/$it.webp") },
        { work, done -> crew.addOperationWithBlock { autoreleasepool { val p = work(); dispatch_async(dispatch_get_main_queue()) { done(p) } } } })
    override fun pic(name: String): Pic? = pics.now(name)
    override fun picIfReady(name: String): Pic? = pics.ifReady(name)
    override fun pictures() = pics.names
    override fun warm(names: List<String>) = pics.warm(names)
    override fun forget(names: List<String>) = pics.forget(names)
    override fun warmed() = pics.warmed()
    override fun tint(p: Pic, x: Double, y: Double, w: Double, h: Double, color: String): Pic = pics.tint(p, x, y, w, h, colorOf(color))
    override fun grey(p: Pic): Pic = pics.grey(p)

    internal var folder = NSSearchPathForDirectoriesInDomains(NSApplicationSupportDirectory, NSUserDomainMask, true).first() as String
    init { NSFileManager.defaultManager.createDirectoryAtPath(folder, true, null, null) }
    override fun readSave(): String? = NSString.stringWithContentsOfFile("$folder/save.json", NSUTF8StringEncoding, null)
    override fun writeSave(text: String) { if (!NSString.create(string = text).writeToFile("$folder/save.json", true, NSUTF8StringEncoding, null)) NSLog("Neon Bites: could not save") }

    override fun millis() = CACurrentMediaTime() * 1000
    override fun unixSeconds() = NSDate().timeIntervalSince1970
    override fun zoneMinutes() = NSTimeZone.localTimeZone.secondsFromGMT / 60.0
    override fun play(name: String, volume: Double, rate: Double) = sounds.play(name, volume.toFloat(), rate.toFloat())
    override fun stopEffects() = sounds.stopEffects()
    override fun loop(name: String, volume: Double) = sounds.loop(name, volume.toFloat())
    override fun quit() {}          // apps on an iPhone never close themselves
}
