package com.example.ui.components

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioManager
import android.media.SoundPool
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
 * Low-latency polyphonic synthesizer that generates and caches short crystalline WAV chimes
 * and plays them via SoundPool for a futuristic keystroke feel without external audio assets.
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
            .setMaxStreams(6)
            .setAudioAttributes(attrs)
            .build()
    }.getOrNull()

    private val soundIds = ConcurrentHashMap<Sl8KeySound, Int>()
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
            prepareCrystalSounds()
        }
    }

    fun play(sound: Sl8KeySound) {
        val pool = soundPool ?: return
        val id = soundIds[sound] ?: return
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

    private fun prepareCrystalSounds() {
        val pool = soundPool ?: return
        runCatching {
            val dir = File(appContext.cacheDir, "sl8_crystal_fx").apply { mkdirs() }
            loadWave(pool, File(dir, "crystal_std_v1.wav"), Sl8KeySound.STANDARD) {
                synthesizeCrystalTap()
            }
            loadWave(pool, File(dir, "crystal_space_v1.wav"), Sl8KeySound.SPACE) {
                synthesizeCrystalSpace()
            }
            loadWave(pool, File(dir, "crystal_del_v1.wav"), Sl8KeySound.DELETE) {
                synthesizeCrystalDelete()
            }
            loadWave(pool, File(dir, "crystal_ret_v1.wav"), Sl8KeySound.RETURN) {
                synthesizeCrystalReturn()
            }
        }
    }

    private inline fun loadWave(
        pool: SoundPool,
        file: File,
        sound: Sl8KeySound,
        generator: () -> ShortArray
    ) {
        if (!file.exists() || file.length() <= 44L) {
            writeWav(file, generator())
        }
        val sampleId = pool.load(file.absolutePath, 1)
        if (sampleId > 0) {
            soundIds[sound] = sampleId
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

    private fun writeWav(file: File, pcmSamples: ShortArray) {
        val dataSize = pcmSamples.size * 2
        val header = ByteBuffer.allocate(44).order(ByteOrder.LITTLE_ENDIAN).apply {
            put("RIFF".toByteArray(Charsets.US_ASCII))
            putInt(36 + dataSize)
            put("WAVE".toByteArray(Charsets.US_ASCII))
            put("fmt ".toByteArray(Charsets.US_ASCII))
            putInt(16) // PCM chunk size
            putShort(1) // PCM format
            putShort(1) // Mono
            putInt(SAMPLE_RATE)
            putInt(SAMPLE_RATE * 2) // Byte rate
            putShort(2) // Block align
            putShort(16) // Bits per sample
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
