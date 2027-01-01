package com.neonbites.app

import android.content.Context
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.media.SoundPool

/** Short sounds, and the ones that repeat (songs, the sea, frying). */
class Sounds(private val app: Context) {
    private val how = AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_GAME).setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION).build()
    private val pool = SoundPool.Builder().setMaxStreams(12).setAudioAttributes(how).build()
    private val short = HashMap<String, Int>()
    private val playing = ArrayDeque<Int>()
    init { for (f in app.assets.list("snd") ?: emptyArray()) if (f.endsWith(".wav")) try { app.assets.openFd("snd/$f").use { short[f.removeSuffix(".wav")] = pool.load(it, 1) } } catch (e: Exception) { } }

    fun play(name: String, volume: Float, rate: Float) {
        val id = short[name] ?: return; val s = pool.play(id, volume, volume, 1, 0, rate.coerceIn(0.5f, 2f))
        if (s != 0) { playing.addLast(s); if (playing.size > 12) playing.removeFirst() }
    }
    fun stopEffects() { while (playing.isNotEmpty()) pool.stop(playing.removeFirst()) }

    private inner class Loop(name: String) {
        var volume = 0f; private var ready = false; private var broken = false
        val p = MediaPlayer()
        init {
            try {
                p.setAudioAttributes(how); app.assets.openFd(if (name.startsWith("song_")) "snd/songs/${name.substring(5)}.ogg" else "snd/$name.ogg").use { p.setDataSource(it.fileDescriptor, it.startOffset, it.length) }
                p.isLooping = true; p.setOnPreparedListener { ready = true; apply() }; p.setOnErrorListener { _, _, _ -> broken = true; true }; p.prepareAsync()
            } catch (e: Exception) { broken = true }
        }
        fun apply() { if (!ready || broken) return; try {
            p.setVolume(volume, volume)
            if (volume > 0f && !held) { if (!p.isPlaying) p.start() } else if (p.isPlaying) { p.pause(); if (volume == 0f) p.seekTo(0) }
        } catch (e: IllegalStateException) { broken = true } }
        fun end() { ready = false; try { p.release() } catch (e: Exception) { } }
    }
    private val loops = HashMap<String, Loop>()
    private var held = false
    fun loop(name: String, volume: Float) {
        if (volume > 0f && name !in loops && name.startsWith("song_")) for (k in loops.keys.filter { it.startsWith("song_") }) loops.remove(k)!!.end()      // one song at a time in memory
        val l = loops[name] ?: if (volume > 0f) Loop(name).also { loops[name] = it } else return
        l.volume = volume; l.apply()
    }
    /** the app went to the background (true) or came back (false) */
    fun hold(on: Boolean) { held = on; if (on) pool.autoPause() else pool.autoResume(); for (l in loops.values) l.apply() }
}
