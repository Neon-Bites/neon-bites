package com.neonbites.app

import android.annotation.SuppressLint
import android.app.Activity
import android.graphics.Canvas
import android.graphics.Rect
import android.os.Build
import android.view.InputDevice
import android.view.KeyEvent
import android.view.MotionEvent
import android.view.View
import com.neonbites.engine.Host
import com.neonbites.engine.Shell

/** Runs the game: one step and one drawing for every frame of the screen, and passes on every finger. */
@SuppressLint("ViewConstructor")
class GameView(private val activity: Activity) : View(activity) {
    private val phone = (Host.running() as? AndroidPlatform) ?: AndroidPlatform(activity.applicationContext).also { Host.os = it; shell = Shell() }
    private val game = shell!!
    private val ctx = AndroidCtx(phone.fonts)
    private var on = false
    private var last = 0L

    init { phone.onQuit = { activity.moveTaskToBack(true) }; isFocusable = true; isFocusableInTouchMode = true; if (Build.VERSION.SDK_INT >= 26) defaultFocusHighlightEnabled = false; keepScreenOn = true }

    fun resume() { on = true; last = 0; phone.sounds.hold(false); postInvalidateOnAnimation() }
    fun pause() { on = false; held.clear(); game.pause(); phone.sounds.hold(true) }
    fun back() = game.back()

    override fun onSizeChanged(w: Int, h: Int, ow: Int, oh: Int) {
        if (w > 0 && h > 0) game.resize(w.toDouble(), h.toDouble())
        if (Build.VERSION.SDK_INT >= 29) systemGestureExclusionRects = listOf(Rect(0, 0, w, h))     // dragging food near the edge is not "back"
    }
    override fun onDraw(canvas: Canvas) {
        val now = System.nanoTime(); val dt = if (last == 0L) 0.016 else (now - last) / 1e9; last = now
        if (on) game.update(dt)
        ctx.canvas = canvas; game.draw(ctx)
        if (on) postInvalidateOnAnimation()
    }

    @SuppressLint("ClickableViewAccessibility")
    override fun onTouchEvent(e: MotionEvent): Boolean {
        val i = e.actionIndex
        when (e.actionMasked) {
            MotionEvent.ACTION_DOWN, MotionEvent.ACTION_POINTER_DOWN -> game.press(e.getPointerId(i), e.getX(i).toDouble(), e.getY(i).toDouble())
            MotionEvent.ACTION_MOVE -> for (k in 0 until e.pointerCount) game.move(e.getPointerId(k), e.getX(k).toDouble(), e.getY(k).toDouble())
            MotionEvent.ACTION_UP, MotionEvent.ACTION_POINTER_UP -> game.lift(e.getPointerId(i), e.getX(i).toDouble(), e.getY(i).toDouble())
            MotionEvent.ACTION_CANCEL -> for (k in 0 until e.pointerCount) game.lift(e.getPointerId(k), 0.0, 0.0, true)
        }
        return true
    }
    /* on a computer (BlueStacks, Chromebook) or with a mouse or keyboard on the phone */
    override fun onGenericMotionEvent(e: MotionEvent): Boolean {
        if (e.actionMasked != MotionEvent.ACTION_SCROLL || !e.isFromSource(InputDevice.SOURCE_CLASS_POINTER)) return super.onGenericMotionEvent(e)
        game.wheel(e.getAxisValue(MotionEvent.AXIS_VSCROLL).toDouble(), e.x.toDouble(), e.y.toDouble()); return true
    }
    private val held = LinkedHashSet<Int>()
    private fun arrow(code: Int, down: Boolean): Boolean {
        if (code !in ARROWS) return false
        if (down && code !in held) game.arrowKey(ARROWS[code]!!.first, ARROWS[code]!!.second)
        if (if (down) held.add(code) else held.remove(code)) game.arrows(held.sumOf { ARROWS[it]!!.first }, held.sumOf { ARROWS[it]!!.second })
        return true
    }
    override fun onKeyDown(code: Int, e: KeyEvent): Boolean = when (code) {
        KeyEvent.KEYCODE_PLUS, KeyEvent.KEYCODE_EQUALS, KeyEvent.KEYCODE_NUMPAD_ADD, KeyEvent.KEYCODE_ZOOM_IN -> { game.key(true); true }
        KeyEvent.KEYCODE_MINUS, KeyEvent.KEYCODE_NUMPAD_SUBTRACT, KeyEvent.KEYCODE_ZOOM_OUT -> { game.key(false); true }
        KeyEvent.KEYCODE_DEL -> game.type("Backspace") || super.onKeyDown(code, e)
        KeyEvent.KEYCODE_ENTER, KeyEvent.KEYCODE_NUMPAD_ENTER -> game.type("Enter") || super.onKeyDown(code, e)
        in KeyEvent.KEYCODE_A..KeyEvent.KEYCODE_Z -> game.type(('A' + (code - KeyEvent.KEYCODE_A)).toString()) || super.onKeyDown(code, e)
        else -> arrow(code, true) || super.onKeyDown(code, e)
    }
    override fun onKeyUp(code: Int, e: KeyEvent): Boolean = arrow(code, false) || super.onKeyUp(code, e)

    private companion object { var shell: Shell? = null; val ARROWS = mapOf(KeyEvent.KEYCODE_DPAD_LEFT to (-1 to 0), KeyEvent.KEYCODE_DPAD_RIGHT to (1 to 0), KeyEvent.KEYCODE_DPAD_UP to (0 to -1), KeyEvent.KEYCODE_DPAD_DOWN to (0 to 1)) }          // stays while the app is alive, so coming back continues where you were
}
