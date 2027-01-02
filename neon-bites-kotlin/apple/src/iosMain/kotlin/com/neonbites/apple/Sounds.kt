@file:OptIn(ExperimentalForeignApi::class, BetaInteropApi::class)

package com.neonbites.apple

import kotlinx.cinterop.*
import platform.AVFAudio.*
import platform.Foundation.*
import platform.darwin.DISPATCH_QUEUE_PRIORITY_DEFAULT
import platform.darwin.dispatch_async
import platform.darwin.dispatch_get_global_queue
import platform.darwin.dispatch_get_main_queue

private const val RATE = 44100
private const val PAGE = 4096

/** does work away from the game, and then hands it over on the main thread */
private fun <T> behind(work: () -> T, done: (T) -> Unit) =
    dispatch_async(dispatch_get_global_queue(DISPATCH_QUEUE_PRIORITY_DEFAULT.toLong(), 0u)) {
        val r = work()
        dispatch_async(dispatch_get_main_queue()) { done(r) }
    }

/**
 * Short sounds, and the ones that repeat (songs, the sea, frying). Repeating ones are unpacked
 * first, so there is no gap when they start again. record: play into a recording in place of the
 * loudspeaker, for the tests.
 */
class Sounds(private val record: Boolean = false) {
    private val engine = AVAudioEngine()
    private val mono = AVAudioFormat(standardFormatWithSampleRate = RATE.toDouble(), channels = 1u)

    private class Voice {
        val node = AVAudioPlayerNode()
        val speed = AVAudioUnitVarispeed()
    }

    private val voices = List(12) { Voice() }
    private var next = 0
    private val short = HashMap<String, AVAudioPCMBuffer>()
    private val loops = HashMap<String, Loop>()
    private var held = false
    internal var ready = false
        private set

    // getting the sound going takes a moment: the game does not wait for it
    private val early = LinkedHashMap<String, Float>()

    init {
        behind(::prepare) {
            ready = true
            if (held) engine.pause()
            listen()
            for ((n, v) in early) loop(n, v)
            early.clear()
            Clock.mark("sounds ready")
        }
    }

    private fun prepare() {
        val session = AVAudioSession.sharedInstance()
        // the silent switch works, and the player's own music keeps playing
        session.setCategory(AVAudioSessionCategoryAmbient, null)
        session.setActive(true, null)
        for (v in voices) {
            engine.attachNode(v.node)
            engine.attachNode(v.speed)
            engine.connect(v.node, v.speed, mono)
            engine.connect(v.speed, engine.mainMixerNode, mono)
        }
        for (f in list("snd").filter { it.endsWith(".wav") }) {
            unpack("$files/snd/$f")?.let { short[f.removeSuffix(".wav")] = it }
        }
        if (record)
            engine.enableManualRenderingMode(
                AVAudioEngineManualRenderingModeOffline,
                AVAudioFormat(standardFormatWithSampleRate = RATE.toDouble(), channels = 2u),
                PAGE.toUInt(),
                null,
            )
        engine.startAndReturnError(null)
    }

    internal fun loaded(name: String) = loops[name]?.loaded == true

    internal val works
        get() = engine.running

    /** the next bit of the recording: left and right in turns */
    internal fun listenFor(seconds: Double): FloatArray {
        val page =
            AVAudioPCMBuffer(
                pCMFormat = engine.manualRenderingFormat,
                frameCapacity = PAGE.toUInt(),
            )
        val want = (seconds * RATE).toInt()
        val out = FloatArray(want * 2)
        var at = 0
        while (at < want) {
            val n = minOf(PAGE, want - at)
            if (
                engine.renderOffline(n.toUInt(), page, null) !=
                    AVAudioEngineManualRenderingStatusSuccess
            )
                break
            val c = page.floatChannelData!!
            for (i in 0 until page.frameLength.toInt()) {
                out[(at + i) * 2] = c[0]!![i]
                out[(at + i) * 2 + 1] = c[1]!![i]
            }
            at += n
        }
        return out
    }

    private fun listen() {
        val main = NSOperationQueue.mainQueue
        val news = NSNotificationCenter.defaultCenter
        // headphones in or out
        news.addObserverForName(AVAudioEngineConfigurationChangeNotification, engine, main) { _ ->
            again()
        }
        // a phone call began or ended
        news.addObserverForName(AVAudioSessionInterruptionNotification, null, main) { _ -> again() }
        again()
    }

    private fun unpack(path: String): AVAudioPCMBuffer? {
        val f = AVAudioFile(forReading = NSURL.fileURLWithPath(path), error = null)
        val n = f.length
        if (n <= 0) return null
        val b = AVAudioPCMBuffer(pCMFormat = f.processingFormat, frameCapacity = n.toUInt())
        return if (f.readIntoBuffer(b, null)) b else null
    }

    /** true when the engine runs; asking it to play while it stands still would crash */
    private fun awake(): Boolean =
        ready && !held && (engine.running || engine.startAndReturnError(null))

    private fun again() {
        for (l in loops.values) l.silent()
        if (awake()) for (l in loops.values) l.apply()
    }

    fun play(name: String, volume: Float, rate: Float) {
        if (!ready) return
        val b = short[name] ?: return
        if (volume <= 0f || !awake()) return
        val v = voices[next]
        next = (next + 1) % voices.size
        v.node.stop()
        v.node.volume = volume
        v.speed.rate = rate.coerceIn(0.5f, 2f)
        v.node.scheduleBuffer(b, null)
        v.node.play()
    }

    fun stopEffects() {
        if (ready) for (v in voices) if (v.node.playing) v.node.stop()
    }

    private inner class Loop(name: String) {
        var volume = 0f
        private val node = AVAudioPlayerNode()
        private var sound: AVAudioPCMBuffer? = null
        private var on = false
        private var gone = false

        init {
            val path =
                if (name.startsWith("song_")) "$files/music/songs/${name.substring(5)}.m4a"
                else "$files/music/$name.m4a"
            behind({
                if (NSFileManager.defaultManager.fileExistsAtPath(path)) unpack(path) else null
            }) { b ->
                if (b != null && !gone) {
                    engine.attachNode(node)
                    engine.connect(node, engine.mainMixerNode, b.format)
                    sound = b
                    apply()
                }
            }
        }

        val loaded
            get() = sound != null

        fun apply() {
            val b = sound ?: return
            node.volume = volume
            if (volume <= 0f) silent()
            else if (!on && awake()) {
                node.scheduleBuffer(b, null, AVAudioPlayerNodeBufferLoops, null)
                node.play()
                on = true
            }
        }

        fun silent() {
            if (on) {
                node.stop()
                on = false
            }
        }

        fun end() {
            silent()
            gone = true
            if (sound != null) {
                engine.detachNode(node)
                sound = null
            }
        }
    }

    fun loop(name: String, volume: Float) {
        if (!ready) {
            early[name] = volume
            return
        }
        // one song at a time in memory
        if (volume > 0f && name !in loops && name.startsWith("song_")) {
            for (k in loops.keys.filter { it.startsWith("song_") }) loops.remove(k)!!.end()
        }
        val l = loops[name] ?: if (volume > 0f) Loop(name).also { loops[name] = it } else return
        l.volume = volume
        l.apply()
    }

    /** the app went to the background (true) or came back (false) */
    fun hold(on: Boolean) {
        if (on == held) return
        held = on
        if (!ready) return
        if (on) engine.pause() else if (!awake()) again()
    }
}
