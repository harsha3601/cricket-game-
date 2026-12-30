package com.example.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import android.speech.tts.TextToSpeech
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.util.Locale
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin
import kotlin.random.Random

data class AudioSettings(
    val soundEnabled: Boolean = true,
    val commentaryEnabled: Boolean = true,
    val stadiumMusicEnabled: Boolean = false,
    val volume: Float = 0.8f
)

/**
 * Zero-asset procedural cricket audio synthesizer + Android TextToSpeech live commentary engine.
 */
class SoundEngine(context: Context) : TextToSpeech.OnInitListener {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private var tts: TextToSpeech? = null
    private var ttsReady = false
    private var musicJob: Job? = null

    @Volatile
    var settings: AudioSettings = AudioSettings()
        private set

    init {
        try {
            tts = TextToSpeech(context.applicationContext, this)
        } catch (_: Exception) {
            tts = null
        }
    }

    override fun onInit(status: Int) {
        if (status == TextToSpeech.SUCCESS) {
            tts?.language = Locale.ENGLISH
            tts?.setSpeechRate(1.06f)
            tts?.setPitch(1.02f)
            ttsReady = true
        }
    }

    fun applySettings(next: AudioSettings) {
        val wasMusic = settings.stadiumMusicEnabled && settings.soundEnabled
        settings = next.copy(volume = next.volume.coerceIn(0f, 1f))
        val shouldMusic = settings.stadiumMusicEnabled && settings.soundEnabled
        if (shouldMusic && !wasMusic) {
            startStadiumAmbience()
        } else if (!shouldMusic && wasMusic) {
            stopStadiumAmbience()
        }
        if (!settings.commentaryEnabled || !settings.soundEnabled) {
            try { tts?.stop() } catch (_: Exception) {}
        }
    }

    fun speakCommentary(line: String) {
        if (!settings.soundEnabled || !settings.commentaryEnabled || !ttsReady) return
        try {
            tts?.speak(line, TextToSpeech.QUEUE_FLUSH, null, "cc27_${System.currentTimeMillis()}")
        } catch (_: Exception) {
            // Keep game responsive if TTS unavailable
        }
    }

    fun playBatHit(isSweetSpot: Boolean = false) {
        if (!settings.soundEnabled) return
        val vol = settings.volume
        scope.launch {
            val sr = 22050
            val durSec = 0.16f
            val n = (sr * durSec).toInt()
            val buf = ShortArray(n)
            val baseFreq = if (isSweetSpot) 520.0 else 360.0
            for (i in 0 until n) {
                val t = i.toDouble() / sr
                val env = exp(-t * 32.0)
                val knock = sin(2.0 * PI * baseFreq * t) * 0.6 +
                    sin(2.0 * PI * (baseFreq * 2.1) * t) * 0.25 +
                    (Random.nextDouble(-1.0, 1.0) * exp(-t * 75.0) * 0.45)
                buf[i] = (knock * env * vol * Short.MAX_VALUE * 0.85).toInt().coerceIn(-32767, 32767).toShort()
            }
            playPcm(buf, sr)
        }
    }

    fun playCrowdCheer(durationSec: Float = 0.9f) {
        if (!settings.soundEnabled) return
        val vol = settings.volume
        scope.launch {
            val sr = 22050
            val n = (sr * durationSec).toInt()
            val buf = ShortArray(n)
            var lp = 0.0
            for (i in 0 until n) {
                val t = i.toDouble() / n
                val env = when {
                    t < 0.15 -> t / 0.15
                    t > 0.72 -> (1.0 - t) / 0.28
                    else -> 1.0
                }
                val white = Random.nextDouble(-1.0, 1.0)
                lp = lp * 0.82 + white * 0.18
                val swell = 0.65 + 0.35 * sin(2.0 * PI * 3.5 * i / sr)
                buf[i] = (lp * env * swell * vol * Short.MAX_VALUE * 0.55).toInt().coerceIn(-32767, 32767).toShort()
            }
            playPcm(buf, sr)
        }
    }

    fun playBoundaryCelebration(isSix: Boolean) {
        if (!settings.soundEnabled) return
        val vol = settings.volume
        scope.launch {
            val notes = if (isSix) listOf(523.25, 659.25, 783.99, 1046.5) else listOf(440.0, 554.37, 659.25)
            val sr = 22050
            val noteSamples = (sr * 0.12f).toInt()
            val total = notes.size * noteSamples
            val buf = ShortArray(total)
            notes.forEachIndexed { idx, freq ->
                for (j in 0 until noteSamples) {
                    val t = j.toDouble() / sr
                    val env = exp(-t * 9.0)
                    val s = sin(2.0 * PI * freq * t) * 0.6 + sin(2.0 * PI * freq * 1.5 * t) * 0.2
                    buf[idx * noteSamples + j] = (s * env * vol * Short.MAX_VALUE * 0.55)
                        .toInt().coerceIn(-32767, 32767).toShort()
                }
            }
            playPcm(buf, sr)
        }
        playCrowdCheer(if (isSix) 1.3f else 0.85f)
    }

    fun playWicketFall() {
        if (!settings.soundEnabled) return
        val vol = settings.volume
        scope.launch {
            val sr = 22050
            val n = (sr * 0.45f).toInt()
            val buf = ShortArray(n)
            for (i in 0 until n) {
                val t = i.toDouble() / sr
                // Wooden clatter + descending tone
                val clatter = if (t < 0.18) {
                    (Random.nextDouble(-1.0, 1.0) * 0.5 + sin(2.0 * PI * 760.0 * t) * 0.4) * exp(-t * 22.0)
                } else 0.0
                val dropFreq = 420.0 - t * 320.0
                val sigh = sin(2.0 * PI * dropFreq.coerceAtLeast(110.0) * t) * exp(-t * 4.5) * 0.45
                buf[i] = ((clatter + sigh) * vol * Short.MAX_VALUE * 0.72)
                    .toInt().coerceIn(-32767, 32767).toShort()
            }
            playPcm(buf, sr)
        }
    }

    fun playTournamentVictory() {
        if (!settings.soundEnabled) return
        val vol = settings.volume
        scope.launch {
            val notes = listOf(523.25, 659.25, 783.99, 1046.5, 783.99, 1046.5)
            val sr = 22050
            val noteSamples = (sr * 0.15f).toInt()
            val buf = ShortArray(notes.size * noteSamples)
            notes.forEachIndexed { idx, freq ->
                for (j in 0 until noteSamples) {
                    val t = j.toDouble() / sr
                    val env = exp(-t * 5.5)
                    val s = sin(2.0 * PI * freq * t) * 0.65 + sin(2.0 * PI * freq * 2.0 * t) * 0.2
                    buf[idx * noteSamples + j] = (s * env * vol * Short.MAX_VALUE * 0.6)
                        .toInt().coerceIn(-32767, 32767).toShort()
                }
            }
            playPcm(buf, sr)
        }
        playCrowdCheer(1.6f)
    }

    fun playCoinReward() {
        if (!settings.soundEnabled) return
        val vol = settings.volume
        scope.launch {
            val sr = 22050
            val notes = listOf(987.77, 1318.51)
            val len = (sr * 0.10f).toInt()
            val buf = ShortArray(len * 2)
            notes.forEachIndexed { idx, freq ->
                for (j in 0 until len) {
                    val t = j.toDouble() / sr
                    val env = exp(-t * 14.0)
                    buf[idx * len + j] = (sin(2.0 * PI * freq * t) * env * vol * Short.MAX_VALUE * 0.55)
                        .toInt().coerceIn(-32767, 32767).toShort()
                }
            }
            playPcm(buf, sr)
        }
    }

    private fun startStadiumAmbience() {
        musicJob?.cancel()
        musicJob = scope.launch {
            val sr = 22050
            val chunk = (sr * 1.5f).toInt()
            var lp = 0.0
            while (isActive && settings.stadiumMusicEnabled && settings.soundEnabled) {
                val buf = ShortArray(chunk)
                val vol = settings.volume * 0.16f
                for (i in 0 until chunk) {
                    lp = lp * 0.94 + Random.nextDouble(-1.0, 1.0) * 0.06
                    val pulse = 0.75 + 0.25 * sin(2.0 * PI * 0.5 * i / sr)
                    buf[i] = (lp * pulse * vol * Short.MAX_VALUE).toInt().coerceIn(-32767, 32767).toShort()
                }
                playPcm(buf, sr)
                delay(40L)
            }
        }
    }

    private fun stopStadiumAmbience() {
        musicJob?.cancel()
        musicJob = null
    }

    private fun playPcm(samples: ShortArray, sampleRate: Int) {
        var track: AudioTrack? = null
        try {
            track = AudioTrack.Builder()
                .setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_GAME)
                        .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                        .build()
                )
                .setAudioFormat(
                    AudioFormat.Builder()
                        .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                        .setSampleRate(sampleRate)
                        .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                        .build()
                )
                .setBufferSizeInBytes(samples.size * 2)
                .setTransferMode(AudioTrack.MODE_STATIC)
                .build()
            track.write(samples, 0, samples.size)
            track.play()
            Thread.sleep(((samples.size.toDouble() / sampleRate) * 1000).toLong() + 40L)
        } catch (_: Exception) {
            // Ignore audio device errors gracefully on headless/muted environments
        } finally {
            try {
                track?.stop()
                track?.release()
            } catch (_: Exception) {}
        }
    }

    fun release() {
        stopStadiumAmbience()
        try {
            tts?.stop()
            tts?.shutdown()
        } catch (_: Exception) {}
    }
}

object CricketCommentary {
    private val sixLines = listOf(
        "SIX! That's gone all the way!",
        "The crowd goes crazy! Massive maximum!",
        "What a fantastic shot! Out of the stadium!"
    )
    private val fourLines = listOf(
        "That's a magnificent FOUR!",
        "What a fantastic shot! Races to the boundary!",
        "Pure timing! Four runs to the total!"
    )
    private val wicketLines = listOf(
        "OUT! What a brilliant delivery!",
        "Timber! Stumps shattered!",
        "The crowd goes crazy! Huge wicket falls!"
    )
    private val singleLines = listOf(
        "Good rotation of strike.",
        "Worked cleanly into the gap.",
        "Smart cricket, runs keep ticking."
    )
    private val dotLines = listOf(
        "Tight bowling, dot ball.",
        "Beaten! Well bowled."
    )

    fun forShot(runs: Int, isWicket: Boolean, shotName: String): String = when {
        isWicket -> wicketLines.random()
        runs == 6 -> sixLines.random()
        runs == 4 -> fourLines.random()
        runs >= 1 -> if (shotName.contains("Drive") || shotName.contains("Pull")) {
            "What a fantastic shot! $runs ${if (runs == 1) "run" else "runs"}."
        } else singleLines.random()
        else -> dotLines.random()
    }

    fun matchFinish(won: Boolean, teamName: String): String = if (won) {
        "What a finish! The match is over! $teamName win!"
    } else {
        "What a finish! The match is over!"
    }

    fun tournamentWin(teamName: String): String =
        "The crowd goes crazy! $teamName are IPL Champions! You earned 20 reward coins!"
}
