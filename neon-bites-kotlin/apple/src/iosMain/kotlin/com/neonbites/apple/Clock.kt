package com.neonbites.apple

import com.neonbites.engine.Host
import platform.Foundation.*
import platform.QuartzCore.CACurrentMediaTime

/**
 * Writes down how long things take. Only the tests switch it on, with NB_TIME (see
 * .github/workflows/iphone.yml).
 */
internal object Clock {
    private val on = NSProcessInfo.processInfo.environment["NB_TIME"] != null
    private val zero = CACurrentMediaTime()
    private var n = 0
    private var sum = 0.0
    private var worst = 0.0

    fun mark(what: String) {
        if (on) NSLog("NBTIME $what ${((CACurrentMediaTime() - zero) * 1000).toInt()} ms")
    }

    /** only during the very first picture */
    fun first(what: String) {
        if (on && n == 0) mark(what)
    }

    fun frame(seconds: Double) {
        if (!on) return
        n++
        sum += seconds
        worst = maxOf(worst, seconds)
        if (n == 1) mark("first picture")
        if (n % 120 == 0) {
            mark("sound engine running: ${(Host.os as ApplePlatform).sounds.works}, at")
            mark(
                "frames $n: average ${(sum / 1.2 * 1000).toInt() / 100.0} ms, worst ${(worst * 1000).toInt()} ms, at"
            )
            sum = 0.0
            worst = 0.0
        }
    }
}
