package com.neonbites.app

import android.window.OnBackInvokedCallback
import com.neonbites.game.App
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config

/** The Back button on Android 13 and newer: the system calls what the app registered, and the game must not close. */
@RunWith(RobolectricTestRunner::class) @Config(sdk = [34], application = android.app.Application::class)
class BackTest {
    @Test fun back() {
        // Robolectric does not read enableOnBackInvokedCallback from the manifest, so switch it on by hand
        RuntimeEnvironment.getApplication().applicationInfo.let { it.javaClass.getMethod("setEnableOnBackInvokedCallback", Boolean::class.java).invoke(it, true) }
        val a = Robolectric.buildActivity(MainActivity::class.java).create().get()
        val d = a.onBackInvokedDispatcher
        val waiting = d.javaClass.getDeclaredField("mCallbacks").apply { isAccessible = true }.get(d) as List<*>          // registered, for when the window opens
        val ours = waiting.map { (it as android.util.Pair<*, *>).first as OnBackInvokedCallback }.single { it.javaClass.name.contains("neonbites") }
        App.loading = null; App.startLevel(1.0); assertEquals("playing", App.screen)
        ours.onBackInvoked(); assertEquals("paused", App.screen)
        assertFalse("still open", a.isFinishing)
        println("back: 4 checks, 0 failed")
    }
}
