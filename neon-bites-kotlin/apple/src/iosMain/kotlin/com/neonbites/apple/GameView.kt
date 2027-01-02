@file:OptIn(ExperimentalForeignApi::class, BetaInteropApi::class)
package com.neonbites.apple

import com.neonbites.engine.Host
import com.neonbites.engine.Shell
import kotlinx.cinterop.*
import org.jetbrains.skia.*
import platform.CoreGraphics.CGRectMake
import platform.CoreGraphics.CGSizeMake
import platform.Foundation.*
import platform.Metal.*
import platform.QuartzCore.*
import platform.UIKit.*

/** Writes down how long things take, only when the test asks for it (NB_TIME). */
internal object Clock {
    private val on = NSProcessInfo.processInfo.environment["NB_TIME"] != null; private val zero = CACurrentMediaTime(); private var n = 0; private var sum = 0.0; private var worst = 0.0
    fun mark(what: String) { if (on) NSLog("NBTIME $what ${((CACurrentMediaTime() - zero) * 1000).toInt()} ms") }
    fun first(what: String) { if (on && n == 0) mark(what) }
    fun frame(seconds: Double) { if (!on) return; n++; sum += seconds; worst = maxOf(worst, seconds); if (n == 1) mark("first picture"); if (n % 120 == 0) { mark("sound engine running: ${(Host.os as ApplePlatform).sounds.works}, at"); mark("frames $n: average ${(sum / 1.2 * 1000).toInt() / 100.0} ms, worst ${(worst * 1000).toInt()} ms, at"); sum = 0.0; worst = 0.0 } }
}

/** Runs the game: one step and one drawing for every frame of the screen, and passes on every finger. The iPhone's graphics chip does the drawing. */
class GameView : UIView(CGRectMake(0.0, 0.0, 960.0, 540.0)) {
    companion object : UIViewMeta() { override fun layerClass() = CAMetalLayer }
    private val metal get() = layer as CAMetalLayer
    private val chip = MTLCreateSystemDefaultDevice()!!
    private val queue = chip.newCommandQueue()!!
    private val skia = DirectContext.makeMetal(chip.objcPtr(), queue.objcPtr()).apply { resourceCacheLimit = 400_000_000 }
    private val phone = ApplePlatform().also { Host.os = it; Clock.mark("platform") }
    private val game = Shell().also { Clock.mark("game") }
    private val ctx = SkiaCtx(phone.fonts)
    private var link: CADisplayLink? = null
    private var last = 0.0
    private var wide = 0; private var high = 0

    init {
        multipleTouchEnabled = true; opaque = true; backgroundColor = UIColor.blackColor
        metal.device = chip as objcnames.protocols.MTLDeviceProtocol?; metal.pixelFormat = MTLPixelFormatBGRA8Unorm; metal.framebufferOnly = false; metal.opaque = true
    }
    override fun layoutSubviews() {
        super.layoutSubviews(); val s = window?.screen?.nativeScale ?: UIScreen.mainScreen.nativeScale; contentScaleFactor = s
        val w = bounds.useContents { size.width * s }.toInt(); val h = bounds.useContents { size.height * s }.toInt(); if (w <= 0 || h <= 0 || (w == wide && h == high)) return
        wide = w; high = h; metal.drawableSize = CGSizeMake(w.toDouble(), h.toDouble()); game.resize(w.toDouble(), h.toDouble())
    }

    fun resume() {
        if (link != null) return; last = 0.0; phone.sounds.hold(false); UIApplication.sharedApplication.idleTimerDisabled = true
        link = CADisplayLink.displayLinkWithTarget(this, NSSelectorFromString("frame:")).also { it.addToRunLoop(NSRunLoop.mainRunLoop, NSRunLoopCommonModes) }
    }
    fun pause() { if (link == null) return; link?.invalidate(); link = null; fingers.clear(); game.pause(); phone.sounds.hold(true); UIApplication.sharedApplication.idleTimerDisabled = false }

    @ObjCAction fun frame(l: CADisplayLink) {
        val now = l.timestamp; val dt = if (last == 0.0) 0.016 else now - last; last = now
        val t = CACurrentMediaTime(); game.update(dt); if (wide > 0) autoreleasepool { paint() }; Clock.frame(CACurrentMediaTime() - t)
    }
    private fun paint() {
        Clock.first("updated"); val page = metal.nextDrawable() ?: return; Clock.first("page")
        val target = BackendRenderTarget.makeMetal(wide, high, page.texture.objcPtr())
        val surface = Surface.makeFromBackendRenderTarget(skia, target, SurfaceOrigin.TOP_LEFT, SurfaceColorFormat.BGRA_8888, ColorSpace.sRGB)
        if (surface != null) { surface.canvas.clear(-0x1000000); ctx.canvas = surface.canvas; game.draw(ctx); Clock.first("drawn"); surface.flushAndSubmit(); Clock.first("sent"); surface.close() }
        target.close()
        queue.commandBuffer()?.let { it.presentDrawable(page); it.commit() }
    }

    private val fingers = HashMap<UITouch, Int>()
    private fun each(touches: Set<*>, what: (UITouch, Double, Double) -> Unit) { val s = contentScaleFactor; for (t in touches) { t as UITouch; t.locationInView(this).useContents { what(t, x * s, y * s) } } }
    override fun touchesBegan(touches: Set<*>, withEvent: UIEvent?) = each(touches) { t, x, y -> var id = 0; while (id in fingers.values) id++; fingers[t] = id; game.press(id, x, y) }
    override fun touchesMoved(touches: Set<*>, withEvent: UIEvent?) = each(touches) { t, x, y -> fingers[t]?.let { game.move(it, x, y) } }
    override fun touchesEnded(touches: Set<*>, withEvent: UIEvent?) = each(touches) { t, x, y -> fingers.remove(t)?.let { game.lift(it, x, y) } }
    override fun touchesCancelled(touches: Set<*>, withEvent: UIEvent?) = each(touches) { t, x, y -> fingers.remove(t)?.let { game.lift(it, x, y, true) } }
}

/** What the Swift part of the app uses: Swift cannot see GameView itself. It stays while the app is alive, so coming back continues where you were. */
object NeonBites {
    private val game by lazy { GameView() }
    val view: UIView get() = game
    fun resume() = game.resume()
    fun pause() = game.pause()
}
