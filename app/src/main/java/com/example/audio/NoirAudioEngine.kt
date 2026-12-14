package com.example.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin
import kotlin.random.Random

enum class NoirMusicTrack {
    NONE,
    CALM_OFFICE,
    TENSE_CASE,
    PAWN_SHOP
}

class NoirAudioEngine(private val context: Context) {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private var rainJob: Job? = null
    private var musicJob: Job? = null

    @Volatile var soundEnabled: Boolean = true
    @Volatile var ambientRainEnabled: Boolean = true
    @Volatile var thunderEnabled: Boolean = true
    @Volatile var musicVolume: Float = 0.65f
    @Volatile var sfxVolume: Float = 0.85f
    @Volatile var audioMuted: Boolean = false
    @Volatile var activeMusicTrack: NoirMusicTrack = NoirMusicTrack.NONE

    private val vibrator: Vibrator? by lazy {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val vm = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
            vm?.defaultVibrator
        } else {
            @Suppress("DEPRECATION")
            context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
        }
    }

    private fun effectiveSfxGain(): Double =
        if (!soundEnabled || audioMuted) 0.0 else sfxVolume.coerceIn(0f, 1f).toDouble()

    private fun effectiveMusicGain(): Double =
        if (!soundEnabled || audioMuted) 0.0 else musicVolume.coerceIn(0f, 1f).toDouble()

    fun updateSettings(
        sound: Boolean,
        rain: Boolean,
        isForeground: Boolean,
        thunder: Boolean = thunderEnabled,
        musicVol: Float = musicVolume,
        sfxVol: Float = sfxVolume,
        muted: Boolean = audioMuted
    ) {
        soundEnabled = sound
        ambientRainEnabled = rain
        thunderEnabled = thunder
        musicVolume = musicVol.coerceIn(0f, 1f)
        sfxVolume = sfxVol.coerceIn(0f, 1f)
        audioMuted = muted

        if (sound && !muted && rain && isForeground) {
            startAmbientRain()
        } else {
            stopAmbientRain()
        }

        if (sound && !muted && musicVolume > 0.01f && isForeground && activeMusicTrack != NoirMusicTrack.NONE) {
            startMusicLoop(activeMusicTrack)
        } else {
            stopMusicLoop()
        }
    }

    fun setMusicTrack(track: NoirMusicTrack, isForeground: Boolean) {
        if (activeMusicTrack == track && (track == NoirMusicTrack.NONE || musicJob?.isActive == true)) return
        activeMusicTrack = track
        stopMusicLoop()
        if (track != NoirMusicTrack.NONE && soundEnabled && !audioMuted && musicVolume > 0.01f && isForeground) {
            startMusicLoop(track)
        }
    }

    private fun startMusicLoop(trackType: NoirMusicTrack) {
        if (musicJob?.isActive == true) return
        musicJob = scope.launch {
            val sampleRate = 22050
            val bufferFrames = 2048
            val minBuf = AudioTrack.getMinBufferSize(
                sampleRate,
                AudioFormat.CHANNEL_OUT_MONO,
                AudioFormat.ENCODING_PCM_16BIT
            ).coerceAtLeast(bufferFrames * 2)

            val track = try {
                AudioTrack.Builder()
                    .setAudioAttributes(
                        AudioAttributes.Builder()
                            .setUsage(AudioAttributes.USAGE_GAME)
                            .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                            .build()
                    )
                    .setAudioFormat(
                        AudioFormat.Builder()
                            .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                            .setSampleRate(sampleRate)
                            .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                            .build()
                    )
                    .setBufferSizeInBytes(minBuf)
                    .setTransferMode(AudioTrack.MODE_STREAM)
                    .build()
            } catch (_: Throwable) {
                return@launch
            }

            try {
                track.play()
                val samples = ShortArray(bufferFrames)
                var sampleIndex = 0L

                // Minor 9th / Noir progressions
                val officeBass = doubleArrayOf(98.0, 98.0, 116.54, 103.83, 87.31, 87.31, 92.50, 98.0) // G2, Bb2, Ab2, F2...
                val officePad = doubleArrayOf(196.0, 233.08, 293.66, 349.23) // Gm7
                val tenseBass = doubleArrayOf(73.42, 77.78, 73.42, 87.31, 73.42, 69.30, 82.41, 73.42) // D2, Eb2...
                val shopChords = doubleArrayOf(220.0, 261.63, 329.63, 392.0) // Am7 warm lounge

                while (isActive && soundEnabled && !audioMuted && activeMusicTrack == trackType) {
                    val mGain = effectiveMusicGain()
                    if (mGain <= 0.005) break

                    for (i in samples.indices) {
                        val t = sampleIndex.toDouble() / sampleRate
                        sampleIndex++

                        val rawSample = when (trackType) {
                            NoirMusicTrack.NONE -> 0.0
                            NoirMusicTrack.CALM_OFFICE -> {
                                // Slow moody walking noir bass + warm electric piano chord pad (72 BPM = 0.833s/beat)
                                val beatTime = t % 0.833
                                val step = ((t / 0.833).toInt()) % officeBass.size
                                val bassFreq = officeBass[step]
                                val bassEnv = exp(-beatTime * 3.8)
                                val bass = (sin(2.0 * PI * bassFreq * t) + 0.35 * sin(4.0 * PI * bassFreq * t)) * bassEnv * 0.24

                                // Soft atmospheric chord shimmer every 2 beats
                                val chordT = t % 3.332
                                val chordEnv = (chordT / 0.35).coerceIn(0.0, 1.0) * exp(-chordT * 0.65)
                                val chordIdx = ((t / 3.332).toInt()) % officePad.size
                                val pad1 = sin(2.0 * PI * officePad[chordIdx] * t)
                                val pad2 = sin(2.0 * PI * (officePad[chordIdx] * 1.189) * t) // minor 3rd
                                val pad = (pad1 + pad2 * 0.7) * chordEnv * 0.11

                                (bass + pad) * 0.75
                            }
                            NoirMusicTrack.TENSE_CASE -> {
                                // Mystery clockwork tick + low ominous pulse (110 BPM = 0.545s/beat)
                                val beatDur = 0.545
                                val beatT = t % beatDur
                                val step = ((t / beatDur).toInt()) % tenseBass.size
                                val bassFreq = tenseBass[step]
                                val pulseEnv = exp(-beatT * 6.0)
                                val bass = sin(2.0 * PI * bassFreq * t) * pulseEnv * 0.26

                                // Soft woodblock-like clock tick on eighth-note grid
                                val tickT = t % (beatDur * 0.5)
                                val tick = sin(2.0 * PI * 680.0 * tickT) * exp(-tickT * 95.0) * 0.11

                                // High suspense drone
                                val drone = sin(2.0 * PI * 293.66 * t) * (0.04 + 0.02 * sin(2.0 * PI * 0.45 * t))
                                (bass + tick + drone) * 0.72
                            }
                            NoirMusicTrack.PAWN_SHOP -> {
                                // Warm midnight blues lounge vibe
                                val beatDur = 0.66
                                val beatT = t % beatDur
                                val chordIdx = ((t / (beatDur * 2)).toInt()) % shopChords.size
                                val note = shopChords[chordIdx]
                                val bellEnv = exp(-beatT * 4.2)
                                val chime = (sin(2.0 * PI * note * t) + 0.25 * sin(6.0 * PI * note * t)) * bellEnv * 0.16
                                val bass = sin(2.0 * PI * (note * 0.5) * t) * exp(-beatT * 2.5) * 0.18
                                (chime + bass) * 0.72
                            }
                        }

                        val scaled = (rawSample * mGain * 0.42).coerceIn(-0.85, 0.85)
                        samples[i] = (scaled * Short.MAX_VALUE).toInt().toShort()
                    }
                    track.write(samples, 0, samples.size)
                }
            } catch (_: Throwable) {
            } finally {
                runCatching {
                    track.pause()
                    track.flush()
                    track.release()
                }
            }
        }
    }

    private fun stopMusicLoop() {
        musicJob?.cancel()
        musicJob = null
    }

    fun startAmbientRain() {
        if (rainJob?.isActive == true) return
        rainJob = scope.launch {
            val sampleRate = 22050
            val bufferFrames = 2048
            val minBuf = AudioTrack.getMinBufferSize(
                sampleRate,
                AudioFormat.CHANNEL_OUT_MONO,
                AudioFormat.ENCODING_PCM_16BIT
            ).coerceAtLeast(bufferFrames * 2)

            val track = try {
                AudioTrack.Builder()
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
                    .setBufferSizeInBytes(minBuf)
                    .setTransferMode(AudioTrack.MODE_STREAM)
                    .build()
            } catch (_: Throwable) {
                return@launch
            }

            try {
                track.play()
                val samples = ShortArray(bufferFrames)
                var lp1 = 0.0
                var lp2 = 0.0
                var phase = 0.0
                val cityHumFreq = 58.0
                while (isActive && soundEnabled && !audioMuted && ambientRainEnabled) {
                    val gain = (musicVolume.coerceIn(0.2f, 1f) * 0.34).toDouble()
                    for (i in samples.indices) {
                        val white = Random.nextDouble(-1.0, 1.0)
                        lp1 = lp1 * 0.88 + white * 0.12
                        lp2 = lp2 * 0.985 + white * 0.015
                        val droplet = if (Random.nextFloat() < 0.0006f) Random.nextDouble(-0.22, 0.22) else 0.0
                        val cityHum = sin(2.0 * PI * phase) * 0.025
                        phase += cityHumFreq / sampleRate
                        if (phase >= 1.0) phase -= 1.0
                        val mix = ((lp1 * 0.16 + lp2 * 0.22 + droplet + cityHum) * gain).coerceIn(-0.9, 0.9)
                        samples[i] = (mix * Short.MAX_VALUE).toInt().toShort()
                    }
                    track.write(samples, 0, samples.size)
                }
            } catch (_: Throwable) {
            } finally {
                runCatching {
                    track.pause()
                    track.flush()
                    track.release()
                }
            }
        }
    }

    fun stopAmbientRain() {
        rainJob?.cancel()
        rainJob = null
    }

    fun playClick(withHaptic: Boolean = true) {
        if (withHaptic) vibrateShort(14L)
        val gain = effectiveSfxGain()
        if (gain <= 0.0) return
        playSynthesizedEffect(durationMs = 38) { t, _ ->
            val env = exp(-t * 115.0)
            sin(2.0 * PI * 940.0 * t) * env * 0.28 * gain
        }
    }

    fun playCoinFly() {
        val gain = effectiveSfxGain()
        if (gain <= 0.0) return
        playSynthesizedEffect(durationMs = 260) { t, _ ->
            val n1 = sin(2.0 * PI * 1046.5 * t) * exp(-t * 18.0) * 0.22
            val n2 = if (t > 0.07) sin(2.0 * PI * 1318.5 * (t - 0.07)) * exp(-(t - 0.07) * 14.0) * 0.26 else 0.0
            ((n1 + n2) * gain).coerceIn(-0.9, 0.9)
        }
    }

    fun playLevelUp() {
        vibrateShort(75L)
        val gain = effectiveSfxGain()
        if (gain <= 0.0) return
        val fanfare = doubleArrayOf(440.0, 554.37, 659.25, 880.0)
        playSynthesizedEffect(durationMs = 860) { t, _ ->
            var sum = 0.0
            fanfare.forEachIndexed { idx, freq ->
                val start = idx * 0.12
                if (t >= start) {
                    val dt = t - start
                    sum += sin(2.0 * PI * freq * dt) * exp(-dt * 4.0) * 0.24
                }
            }
            (sum * gain).coerceIn(-0.9, 0.9)
        }
    }

    fun playRankUp() {
        playLevelUp()
    }

    fun playError() {
        vibrateShort(55L)
        val gain = effectiveSfxGain()
        if (gain <= 0.0) return
        playSynthesizedEffect(durationMs = 240) { t, _ ->
            val env = exp(-t * 11.0)
            (sin(2.0 * PI * 170.0 * t) + 0.5 * sin(2.0 * PI * 210.0 * t)) * 0.22 * env * gain
        }
    }

    fun playStamp(withVibration: Boolean = true) {
        if (withVibration) vibrateShort(65L)
        val gain = effectiveSfxGain()
        if (gain <= 0.0) return
        playSynthesizedEffect(durationMs = 180) { t, _ ->
            val thudFreq = 95.0 * exp(-t * 14.0) + 34.0
            val thud = sin(2.0 * PI * thudFreq * t) * exp(-t * 18.0) * 0.7
            val snap = Random.nextDouble(-1.0, 1.0) * exp(-t * 65.0) * 0.35
            ((thud + snap) * gain).coerceIn(-0.95, 0.95)
        }
    }

    fun playCorrect() {
        vibrateShort(22L)
        val gain = effectiveSfxGain()
        if (gain <= 0.0) return
        playSynthesizedEffect(durationMs = 320) { t, _ ->
            val note1 = if (t < 0.12) sin(2.0 * PI * 523.25 * t) * exp(-t * 14.0) else 0.0
            val note2 = if (t >= 0.09) sin(2.0 * PI * 659.25 * (t - 0.09)) * exp(-(t - 0.09) * 9.0) else 0.0
            ((note1 + note2) * 0.45 * gain).coerceIn(-0.9, 0.9)
        }
    }

    fun playWrong() {
        vibrateShort(90L)
        val gain = effectiveSfxGain()
        if (gain <= 0.0) return
        playSynthesizedEffect(durationMs = 300) { t, _ ->
            val env = exp(-t * 9.5)
            val d1 = sin(2.0 * PI * 146.8 * t)
            val d2 = sin(2.0 * PI * 155.5 * t)
            ((d1 + d2) * 0.25 * env * gain).coerceIn(-0.9, 0.9)
        }
    }

    fun playVictory() {
        vibrateShort(50L)
        val gain = effectiveSfxGain()
        if (gain <= 0.0) return
        val notes = doubleArrayOf(392.0, 493.88, 587.33, 783.99)
        playSynthesizedEffect(durationMs = 760) { t, _ ->
            var sum = 0.0
            notes.forEachIndexed { idx, freq ->
                val start = idx * 0.11
                if (t >= start) {
                    val dt = t - start
                    sum += sin(2.0 * PI * freq * dt) * exp(-dt * 4.5) * 0.24
                }
            }
            (sum * gain).coerceIn(-0.9, 0.9)
        }
    }

    fun playThunder() {
        val gain = effectiveSfxGain()
        if (gain <= 0.0 || !thunderEnabled) return
        var lp = 0.0
        var subLp = 0.0
        playSynthesizedEffect(durationMs = 1350) { t, _ ->
            val white = Random.nextDouble(-1.0, 1.0)
            lp = lp * 0.955 + white * 0.045
            subLp = subLp * 0.992 + white * 0.008
            val attack = (t / 0.12).coerceIn(0.0, 1.0)
            val decay = exp(-t * 2.1)
            val subBass = sin(2.0 * PI * 44.0 * t) * 0.16 * decay
            ((lp * 0.55 + subLp * 0.95 + subBass) * attack * decay * 0.65 * gain).coerceIn(-0.9, 0.9)
        }
    }

    fun vibrateShort(durationMs: Long) {
        try {
            val vib = vibrator ?: return
            if (!vib.hasVibrator()) return
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                vib.vibrate(VibrationEffect.createOneShot(durationMs, VibrationEffect.DEFAULT_AMPLITUDE))
            } else {
                @Suppress("DEPRECATION")
                vib.vibrate(durationMs)
            }
        } catch (_: Throwable) {
        }
    }

    private fun playSynthesizedEffect(durationMs: Int, generator: (tSeconds: Double, index: Int) -> Double) {
        scope.launch {
            val sampleRate = 22050
            val count = (sampleRate * durationMs) / 1000
            val samples = ShortArray(count)
            for (i in 0 until count) {
                val t = i.toDouble() / sampleRate
                samples[i] = (generator(t, i) * Short.MAX_VALUE).toInt()
                    .coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
            }
            val track = try {
                AudioTrack.Builder()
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
            } catch (_: Throwable) {
                return@launch
            }
            try {
                track.write(samples, 0, samples.size)
                track.play()
                kotlinx.coroutines.delay(durationMs.toLong() + 60L)
            } catch (_: Throwable) {
            } finally {
                runCatching { track.release() }
            }
        }
    }

    fun release() {
        stopAmbientRain()
        stopMusicLoop()
    }
}
