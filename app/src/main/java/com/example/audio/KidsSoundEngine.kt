package com.example.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import android.media.MediaPlayer
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch
import java.util.concurrent.atomic.AtomicLong
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin

class KidsSoundEngine {
    private val sampleRate = 22050
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private var music: MediaPlayer? = null
    private val effectGeneration = AtomicLong(0L)
    @Volatile private var activeTrack: AudioTrack? = null
    /** Needed to read the music file from assets. */
    var appContext: Context? = null
    @Volatile var sfxEnabled: Boolean = true
    @Volatile var musicEnabled: Boolean = true

    fun playTap() {
        stopEffects()
        if (!sfxEnabled) return
        playSequence(listOf(ToneNote(587.3f, 55, 0.22f)))
    }

    fun playSuccess() {
        stopEffects()
        if (!sfxEnabled) return
        playSequence(
            listOf(
                ToneNote(523.25f, 85, 0.28f),
                ToneNote(659.25f, 85, 0.28f),
                ToneNote(783.99f, 110, 0.30f),
                ToneNote(1046.5f, 220, 0.32f)
            )
        )
    }

    fun playGentleTryAgain() {
        stopEffects()
        if (!sfxEnabled) return
        playSequence(
            listOf(
                ToneNote(392.0f, 110, 0.18f),
                ToneNote(329.6f, 140, 0.16f)
            )
        )
    }

    fun playFlip() {
        stopEffects()
        if (!sfxEnabled) return
        playSequence(listOf(ToneNote(700f, 45, 0.18f), ToneNote(880f, 45, 0.15f)))
    }

    fun playLetterChime(index: Int) {
        stopEffects()
        if (!sfxEnabled) return
        val scale = floatArrayOf(523.25f, 587.33f, 659.25f, 698.46f, 783.99f, 880f, 987.77f)
        val freq = scale[index.mod(scale.size)]
        playSequence(listOf(ToneNote(freq, 140, 0.26f)))
    }

    fun playUnlockFanfare() {
        stopEffects()
        if (!sfxEnabled) return
        playSequence(
            listOf(
                ToneNote(523.25f, 90, 0.30f),
                ToneNote(659.25f, 90, 0.30f),
                ToneNote(783.99f, 90, 0.30f),
                ToneNote(1046.5f, 120, 0.34f),
                ToneNote(783.99f, 80, 0.28f),
                ToneNote(1046.5f, 300, 0.35f)
            )
        )
    }

    fun playAnimalSound(kind: String) {
        stopEffects()
        if (!sfxEnabled) return
        val generation = effectGeneration.get()
        scope.launch {
            val pcm = when (kind) {
                "cat" -> buildGlide(680f, 980f, 180) + buildGlide(980f, 520f, 220)
                "dog" -> buildBark(280f, 180f, 110) + ShortArray(1200) + buildBark(310f, 190f, 120)
                "cow" -> buildGlide(145f, 175f, 240, 0.32f) + buildGlide(175f, 130f, 380, 0.28f)
                "sheep" -> buildVibrato(390f, 430, 18f, 0.26f)
                "lion" -> buildRoar(115f, 70f, 520)
                "elephant" -> buildGlide(260f, 640f, 260, 0.26f) + buildGlide(640f, 420f, 240, 0.24f)
                "duck" -> buildGlide(460f, 380f, 120, 0.26f) + ShortArray(1000) + buildGlide(490f, 360f, 130, 0.26f)
                "owl" -> buildGlide(340f, 310f, 220, 0.24f) + ShortArray(1800) + buildGlide(330f, 285f, 260, 0.24f)
                "rooster" -> buildGlide(520f, 880f, 140) + buildGlide(880f, 760f, 140) + buildGlide(760f, 1080f, 240)
                "bee" -> buildVibrato(215f, 450, 32f, 0.18f)
                "frog" -> buildBark(190f, 115f, 130) + ShortArray(900) + buildBark(200f, 110f, 130)
                else -> buildGlide(1150f, 1580f, 95, 0.2f) + ShortArray(800) + buildGlide(1320f, 1760f, 110, 0.2f)
            }
            writePcm(pcm, generation)
        }
    }

    fun startBackgroundMusic() {
        if (music != null || !musicEnabled) return
        val context = appContext ?: return
        music = runCatching {
            MediaPlayer().apply {
                setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_GAME)
                        .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                        .build()
                )
                context.assets.openFd("audio/bg_music.ogg").use {
                    setDataSource(it.fileDescriptor, it.startOffset, it.length)
                }
                isLooping = true
                setVolume(MUSIC_VOLUME, MUSIC_VOLUME)
                prepare()
                start()
            }
        }.getOrNull()
    }

    fun stopBackgroundMusic() {
        music?.release()
        music = null
    }

    /** Keeps the music very quiet while a word is being spoken. */
    fun setMusicDucked(ducked: Boolean) {
        val volume = if (ducked) DUCKED_VOLUME else MUSIC_VOLUME
        runCatching { music?.setVolume(volume, volume) }
    }

    fun stopEffects() {
        effectGeneration.incrementAndGet()
        synchronized(this) {
            runCatching { activeTrack?.pause() }
            runCatching { activeTrack?.flush() }
            runCatching { activeTrack?.stop() }
            runCatching { activeTrack?.release() }
            activeTrack = null
        }
    }

    fun release() {
        stopEffects()
        stopBackgroundMusic()
        scope.cancel()
    }

    private fun playSequence(notes: List<ToneNote>) {
        stopEffects()
        val generation = effectGeneration.get()
        scope.launch {
            val total = mutableListOf<Short>()
            notes.forEach { note ->
                val samples = buildBellTone(note.freq, note.durationMs, note.volume)
                samples.forEach { total.add(it) }
            }
            writePcm(total.toShortArray(), generation)
        }
    }

    private fun buildBellTone(freq: Float, durationMs: Int, volume: Float): ShortArray {
        val count = (sampleRate * durationMs) / 1000
        val out = ShortArray(count)
        for (i in 0 until count) {
            val t = i.toDouble() / sampleRate
            val env = (1.0 - exp(-t * 80.0)) * exp(-t * 5.0)
            val s = sin(2.0 * PI * freq * t) * 0.75 + sin(4.0 * PI * freq * t) * 0.25
            out[i] = (s * env * volume * Short.MAX_VALUE).toInt().coerceIn(-32767, 32767).toShort()
        }
        return out
    }

    private fun buildGlide(f0: Float, f1: Float, durationMs: Int, volume: Float = 0.22f): ShortArray {
        val count = (sampleRate * durationMs) / 1000
        val out = ShortArray(count)
        var phase = 0.0
        for (i in 0 until count) {
            val frac = i.toFloat() / count.coerceAtLeast(1)
            val freq = f0 + (f1 - f0) * frac
            phase += 2.0 * PI * freq / sampleRate
            val env = sin(PI * frac)
            out[i] = (sin(phase) * env * volume * Short.MAX_VALUE).toInt().coerceIn(-32767, 32767).toShort()
        }
        return out
    }

    private fun buildBark(f0: Float, f1: Float, durationMs: Int): ShortArray {
        val count = (sampleRate * durationMs) / 1000
        val out = ShortArray(count)
        var phase = 0.0
        for (i in 0 until count) {
            val frac = i.toFloat() / count.coerceAtLeast(1)
            val freq = f0 + (f1 - f0) * frac
            phase += 2.0 * PI * freq / sampleRate
            val s = sin(phase) * 0.65 + sin(phase * 2.0) * 0.35
            val env = sin(PI * frac)
            out[i] = (s * env * 0.26f * Short.MAX_VALUE).toInt().coerceIn(-32767, 32767).toShort()
        }
        return out
    }

    private fun buildVibrato(baseFreq: Float, durationMs: Int, vibHz: Float, volume: Float): ShortArray {
        val count = (sampleRate * durationMs) / 1000
        val out = ShortArray(count)
        var phase = 0.0
        for (i in 0 until count) {
            val t = i.toDouble() / sampleRate
            val frac = i.toFloat() / count.coerceAtLeast(1)
            val freq = baseFreq + sin(2.0 * PI * vibHz * t) * 24.0
            phase += 2.0 * PI * freq / sampleRate
            val env = sin(PI * frac)
            out[i] = (sin(phase) * env * volume * Short.MAX_VALUE).toInt().coerceIn(-32767, 32767).toShort()
        }
        return out
    }

    private fun buildRoar(f0: Float, f1: Float, durationMs: Int): ShortArray {
        val count = (sampleRate * durationMs) / 1000
        val out = ShortArray(count)
        var phase = 0.0
        for (i in 0 until count) {
            val t = i.toDouble() / sampleRate
            val frac = i.toFloat() / count.coerceAtLeast(1)
            val freq = f0 + (f1 - f0) * frac + sin(2.0 * PI * 28.0 * t) * 14.0
            phase += 2.0 * PI * freq / sampleRate
            val s = sin(phase) * 0.55 + sin(phase * 1.5) * 0.25 + sin(phase * 2.3) * 0.2
            val env = sin(PI * frac)
            out[i] = (s * env * 0.28f * Short.MAX_VALUE).toInt().coerceIn(-32767, 32767).toShort()
        }
        return out
    }

    private fun writePcm(samples: ShortArray, generation: Long) {
        if (samples.isEmpty() || generation != effectGeneration.get()) return
        var track: AudioTrack? = null
        try {
            val bufferSize = maxOf(samples.size * 2, AudioTrack.getMinBufferSize(
                sampleRate, AudioFormat.CHANNEL_OUT_MONO, AudioFormat.ENCODING_PCM_16BIT
            ))
            val createdTrack = AudioTrack.Builder()
                .setAudioAttributes(AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_GAME)
                    .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION).build())
                .setAudioFormat(AudioFormat.Builder()
                    .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                    .setSampleRate(sampleRate)
                    .setChannelMask(AudioFormat.CHANNEL_OUT_MONO).build())
                .setBufferSizeInBytes(bufferSize)
                .setTransferMode(AudioTrack.MODE_STATIC)
                .build()
            track = createdTrack
            createdTrack.write(samples, 0, samples.size)
            synchronized(this) {
                if (generation != effectGeneration.get()) {
                    createdTrack.release()
                    return
                }
                runCatching { activeTrack?.stop() }
                runCatching { activeTrack?.release() }
                activeTrack = createdTrack
            }
            createdTrack.play()
            while (generation == effectGeneration.get() &&
                createdTrack.playState == AudioTrack.PLAYSTATE_PLAYING &&
                createdTrack.playbackHeadPosition < samples.size
            ) Thread.sleep(20L)
        } catch (_: InterruptedException) {
            Thread.currentThread().interrupt()
        } catch (_: Exception) {
            // Audio is optional; an audio-device issue must not crash the learning screen.
        } finally {
            val shouldRelease = synchronized(this) {
                if (activeTrack === track) {
                    activeTrack = null
                    true
                } else {
                    // stopEffects() may already have stopped and released this track.
                    track != null && track.state == AudioTrack.STATE_INITIALIZED
                }
            }
            if (shouldRelease) {
                runCatching {
                    track?.let {
                        if (it.state == AudioTrack.STATE_INITIALIZED &&
                            it.playState == AudioTrack.PLAYSTATE_PLAYING
                        ) it.stop()
                    }
                }
                runCatching { track?.release() }
            }
        }
    }

    private companion object {
        const val MUSIC_VOLUME = 0.10f
        const val DUCKED_VOLUME = 0.025f
    }

    private data class ToneNote(val freq: Float, val durationMs: Int, val volume: Float)
}
