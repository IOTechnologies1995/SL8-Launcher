package com.example.ui.components

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioManager
import android.media.SoundPool
import com.example.model.KeyboardSoundProfile
import java.io.File
import java.io.FileOutputStream
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.Executors
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.min
import kotlin.math.sin

enum class Sl8KeySound {
    STANDARD,
    SPACE,
    DELETE,
    RETURN
}

/**
 * Low-latency polyphonic synthesizer that generates and caches short WAV soundscapes
 * across multiple selectable profiles (Crystal, Mech, Quantum, Soft Tick) for zero-lag playback.
 */
class Sl8CrystalSoundEngine private constructor(context: Context) {

    private val appContext = context.applicationContext
    private val audioManager = runCatching {
        appContext.getSystemService(Context.AUDIO_SERVICE) as? AudioManager
    }.getOrNull()

    private val soundPool: SoundPool? = runCatching {
        val attrs = AudioAttributes.Builder()
            .setUsage(AudioAttributes.USAGE_ASSISTANCE_SONIFICATION)
            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
            .build()
        SoundPool.Builder()
            .setMaxStreams(8)
            .setAudioAttributes(attrs)
            .build()
    }.getOrNull()

    private val soundIds = ConcurrentHashMap<Pair<KeyboardSoundProfile, Sl8KeySound>, Int>()
    private val loadedSoundIds = ConcurrentHashMap.newKeySet<Int>()

    @Volatile
    private var lastRingerCheckMs = 0L

    @Volatile
    private var isRingerSilent = false

    init {
        soundPool?.setOnLoadCompleteListener { _, sampleId, status ->
            if (status == 0) {
                loadedSoundIds.add(sampleId)
            }
        }
        executor.execute {
            prepareAllProfiles()
        }
    }

    fun play(
        sound: Sl8KeySound,
        profile: KeyboardSoundProfile = KeyboardSoundProfile.CRYSTAL
    ) {
        val pool = soundPool ?: return
        val id = soundIds[profile to sound]
            ?: soundIds[KeyboardSoundProfile.CRYSTAL to sound]
            ?: return
        if (!loadedSoundIds.contains(id)) return
        executor.execute {
            runCatching {
                val now = System.currentTimeMillis()
                if (now - lastRingerCheckMs > 1500L) {
                    isRingerSilent = audioManager?.ringerMode == AudioManager.RINGER_MODE_SILENT
                    lastRingerCheckMs = now
                }
                if (!isRingerSilent) {
                    pool.play(id, 0.72f, 0.72f, 1, 0, 1.0f)
                }
            }
        }
    }

    private fun prepareAllProfiles() {
        val pool = soundPool ?: return
        runCatching {
            val dir = File(appContext.cacheDir, "sl8_sound_fx_v2").apply { mkdirs() }
            // Crystal
            loadWave(pool, File(dir, "crystal_std.wav"), KeyboardSoundProfile.CRYSTAL, Sl8KeySound.STANDARD) {
                synthesizeCrystalTap()
            }
            loadWave(pool, File(dir, "crystal_space.wav"), KeyboardSoundProfile.CRYSTAL, Sl8KeySound.SPACE) {
                synthesizeCrystalSpace()
            }
            loadWave(pool, File(dir, "crystal_del.wav"), KeyboardSoundProfile.CRYSTAL, Sl8KeySound.DELETE) {
                synthesizeCrystalDelete()
            }
            loadWave(pool, File(dir, "crystal_ret.wav"), KeyboardSoundProfile.CRYSTAL, Sl8KeySound.RETURN) {
                synthesizeCrystalReturn()
            }
            // Mech
            loadWave(pool, File(dir, "mech_std.wav"), KeyboardSoundProfile.MECH, Sl8KeySound.STANDARD) {
                synthesizeMech(baseFreq = 210.0, clickFreq = 3100.0, decay = 0.0085)
            }
            loadWave(pool, File(dir, "mech_space.wav"), KeyboardSoundProfile.MECH, Sl8KeySound.SPACE) {
                synthesizeMech(baseFreq = 138.0, clickFreq = 2100.0, decay = 0.0115)
            }
            loadWave(pool, File(dir, "mech_del.wav"), KeyboardSoundProfile.MECH, Sl8KeySound.DELETE) {
                synthesizeMech(baseFreq = 175.0, clickFreq = 2650.0, decay = 0.009)
            }
            loadWave(pool, File(dir, "mech_ret.wav"), KeyboardSoundProfile.MECH, Sl8KeySound.RETURN) {
                synthesizeMech(baseFreq = 152.0, clickFreq = 3400.0, decay = 0.013)
            }
            // Quantum
            loadWave(pool, File(dir, "quantum_std.wav"), KeyboardSoundProfile.QUANTUM, Sl8KeySound.STANDARD) {
                synthesizeQuantum(startFreq = 780.0, endFreq = 1480.0, durationSec = 0.028)
            }
            loadWave(pool, File(dir, "quantum_space.wav"), KeyboardSoundProfile.QUANTUM, Sl8KeySound.SPACE) {
                synthesizeQuantum(startFreq = 360.0, endFreq = 580.0, durationSec = 0.036)
            }
            loadWave(pool, File(dir, "quantum_del.wav"), KeyboardSoundProfile.QUANTUM, Sl8KeySound.DELETE) {
                synthesizeQuantum(startFreq = 1280.0, endFreq = 520.0, durationSec = 0.030)
            }
            loadWave(pool, File(dir, "quantum_ret.wav"), KeyboardSoundProfile.QUANTUM, Sl8KeySound.RETURN) {
                synthesizeQuantum(startFreq = 640.0, endFreq = 1920.0, durationSec = 0.044)
            }
            // Soft Tick
            loadWave(pool, File(dir, "tick_std.wav"), KeyboardSoundProfile.SOFT_TICK, Sl8KeySound.STANDARD) {
                synthesizeSoftTick(freq = 1240.0, decay = 0.0028)
            }
            loadWave(pool, File(dir, "tick_space.wav"), KeyboardSoundProfile.SOFT_TICK, Sl8KeySound.SPACE) {
                synthesizeSoftTick(freq = 820.0, decay = 0.0038)
            }
            loadWave(pool, File(dir, "tick_del.wav"), KeyboardSoundProfile.SOFT_TICK, Sl8KeySound.DELETE) {
                synthesizeSoftTick(freq = 1020.0, decay = 0.0032)
            }
            loadWave(pool, File(dir, "tick_ret.wav"), KeyboardSoundProfile.SOFT_TICK, Sl8KeySound.RETURN) {
                synthesizeSoftTick(freq = 1480.0, decay = 0.0042)
            }
        }
    }

    private inline fun loadWave(
        pool: SoundPool,
        file: File,
        profile: KeyboardSoundProfile,
        sound: Sl8KeySound,
        generator: () -> ShortArray
    ) {
        if (!file.exists() || file.length() <= 44L) {
            writeWav(file, generator())
        }
        val sampleId = pool.load(file.absolutePath, 1)
        if (sampleId > 0) {
            soundIds[profile to sound] = sampleId
        }
    }

    private fun synthesizeCrystalTap(): ShortArray {
        val durationSec = 0.028
        val count = (SAMPLE_RATE * durationSec).toInt()
        val samples = ShortArray(count)
        for (i in 0 until count) {
            val t = i.toDouble() / SAMPLE_RATE
            val attack = min(1.0, t / 0.001)
            val env = attack * exp(-t / 0.0055)
            val transient = sin(2.0 * PI * 980.0 * t) * exp(-t / 0.0008) * 0.22
            val chime = (
                sin(2.0 * PI * 2349.32 * t) * 0.55 +
                    sin(2.0 * PI * 3520.0 * t) * 0.30 +
                    sin(2.0 * PI * 4698.64 * t) * 0.15
                ) * env
            samples[i] = ((chime + transient) * 0.52 * Short.MAX_VALUE).toInt()
                .coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt())
                .toShort()
        }
        return samples
    }

    private fun synthesizeCrystalSpace(): ShortArray {
        val durationSec = 0.034
        val count = (SAMPLE_RATE * durationSec).toInt()
        val samples = ShortArray(count)
        for (i in 0 until count) {
            val t = i.toDouble() / SAMPLE_RATE
            val attack = min(1.0, t / 0.0012)
            val env = attack * exp(-t / 0.0072)
            val body = (
                sin(2.0 * PI * 1174.66 * t) * 0.65 +
                    sin(2.0 * PI * 1760.0 * t) * 0.25 +
                    sin(2.0 * PI * 2349.32 * t) * 0.10
                ) * env
            samples[i] = (body * 0.55 * Short.MAX_VALUE).toInt()
                .coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt())
                .toShort()
        }
        return samples
    }

    private fun synthesizeCrystalDelete(): ShortArray {
        val durationSec = 0.026
        val count = (SAMPLE_RATE * durationSec).toInt()
        val samples = ShortArray(count)
        var phase = 0.0
        for (i in 0 until count) {
            val t = i.toDouble() / SAMPLE_RATE
            val progress = i.toDouble() / count
            val freq = 2250.0 - (1150.0 * progress)
            phase += 2.0 * PI * freq / SAMPLE_RATE
            val attack = min(1.0, t / 0.001)
            val env = attack * exp(-t / 0.0048)
            val tone = (sin(phase) * 0.72 + sin(phase * 1.5) * 0.28) * env
            samples[i] = (tone * 0.50 * Short.MAX_VALUE).toInt()
                .coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt())
                .toShort()
        }
        return samples
    }

    private fun synthesizeCrystalReturn(): ShortArray {
        val durationSec = 0.044
        val count = (SAMPLE_RATE * durationSec).toInt()
        val samples = ShortArray(count)
        val split = (SAMPLE_RATE * 0.016).toInt()
        for (i in 0 until count) {
            val t = i.toDouble() / SAMPLE_RATE
            val sample = if (i < split) {
                val env = min(1.0, t / 0.001) * exp(-t / 0.0065)
                (sin(2.0 * PI * 1760.0 * t) * 0.65 + sin(2.0 * PI * 2637.02 * t) * 0.35) * env
            } else {
                val t2 = (i - split).toDouble() / SAMPLE_RATE
                val env = min(1.0, t2 / 0.001) * exp(-t2 / 0.0075)
                (sin(2.0 * PI * 2349.32 * t2) * 0.60 + sin(2.0 * PI * 3520.0 * t2) * 0.40) * env
            }
            samples[i] = (sample * 0.54 * Short.MAX_VALUE).toInt()
                .coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt())
                .toShort()
        }
        return samples
    }

    private fun synthesizeMech(baseFreq: Double, clickFreq: Double, decay: Double): ShortArray {
        val durationSec = 0.036
        val count = (SAMPLE_RATE * durationSec).toInt()
        val samples = ShortArray(count)
        var seed = 0x534C38
        for (i in 0 until count) {
            val t = i.toDouble() / SAMPLE_RATE
            seed = seed * 1664525 + 1013904223
            val noise = ((seed shr 16) and 0xFFFF) / 32768.0 - 1.0
            val snapEnv = exp(-t / 0.0014)
            val thockEnv = min(1.0, t / 0.0008) * exp(-t / decay)
            val click = (sin(2.0 * PI * clickFreq * t) * 0.5 + noise * 0.5) * snapEnv * 0.65
            val housing = (sin(2.0 * PI * baseFreq * t) * 0.72 + sin(2.0 * PI * (baseFreq * 2.1) * t) * 0.28) * thockEnv * 0.7
            val mixed = (click + housing) * 0.58
            samples[i] = (mixed * Short.MAX_VALUE).toInt()
                .coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt())
                .toShort()
        }
        return samples
    }

    private fun synthesizeQuantum(startFreq: Double, endFreq: Double, durationSec: Double): ShortArray {
        val count = (SAMPLE_RATE * durationSec).toInt()
        val samples = ShortArray(count)
        var phase = 0.0
        for (i in 0 until count) {
            val t = i.toDouble() / SAMPLE_RATE
            val progress = i.toDouble() / count
            val freq = startFreq + (endFreq - startFreq) * progress
            phase += 2.0 * PI * freq / SAMPLE_RATE
            val env = min(1.0, t / 0.0012) * exp(-t / (durationSec * 0.34))
            val harmonic = (sin(phase) * 0.68 + sin(phase * 2.0) * 0.22 + sin(phase * 0.5) * 0.18) * env
            samples[i] = (harmonic * 0.52 * Short.MAX_VALUE).toInt()
                .coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt())
                .toShort()
        }
        return samples
    }

    private fun synthesizeSoftTick(freq: Double, decay: Double): ShortArray {
        val durationSec = 0.018
        val count = (SAMPLE_RATE * durationSec).toInt()
        val samples = ShortArray(count)
        for (i in 0 until count) {
            val t = i.toDouble() / SAMPLE_RATE
            val env = min(1.0, t / 0.0006) * exp(-t / decay)
            val body = (sin(2.0 * PI * freq * t) * 0.75 + sin(2.0 * PI * (freq * 1.45) * t) * 0.25) * env
            samples[i] = (body * 0.44 * Short.MAX_VALUE).toInt()
                .coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt())
                .toShort()
        }
        return samples
    }

    private fun writeWav(file: File, pcmSamples: ShortArray) {
        val dataSize = pcmSamples.size * 2
        val header = ByteBuffer.allocate(44).order(ByteOrder.LITTLE_ENDIAN).apply {
            put("RIFF".toByteArray(Charsets.US_ASCII))
            putInt(36 + dataSize)
            put("WAVE".toByteArray(Charsets.US_ASCII))
            put("fmt ".toByteArray(Charsets.US_ASCII))
            putInt(16)
            putShort(1)
            putShort(1)
            putInt(SAMPLE_RATE)
            putInt(SAMPLE_RATE * 2)
            putShort(2)
            putShort(16)
            put("data".toByteArray(Charsets.US_ASCII))
            putInt(dataSize)
        }.array()

        val pcmBytes = ByteBuffer.allocate(dataSize).order(ByteOrder.LITTLE_ENDIAN).apply {
            pcmSamples.forEach { putShort(it) }
        }.array()

        FileOutputStream(file).use { out ->
            out.write(header)
            out.write(pcmBytes)
        }
    }

    companion object {
        private const val SAMPLE_RATE = 44100
        private val executor = Executors.newSingleThreadExecutor()

        @Volatile
        private var instance: Sl8CrystalSoundEngine? = null

        fun getInstance(context: Context): Sl8CrystalSoundEngine {
            return instance ?: synchronized(this) {
                instance ?: Sl8CrystalSoundEngine(context).also { instance = it }
            }
        }
    }
}
