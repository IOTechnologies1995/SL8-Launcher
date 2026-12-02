package com.example.data

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.media.AudioAttributes
import android.media.AudioManager
import android.media.AudioPlaybackConfiguration
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import android.net.NetworkRequest
import android.os.BatteryManager
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.os.SystemClock
import android.telephony.PhoneStateListener
import android.telephony.SignalStrength
import android.telephony.TelephonyCallback
import android.telephony.TelephonyManager
import android.view.KeyEvent
import com.example.model.DeviceTelemetry
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.combine

class TelemetryMonitor(private val context: Context) {

    private data class NetworkSnapshot(
        val isWifiConnected: Boolean,
        val isCellularConnected: Boolean
    )

    private data class CellularSnapshot(
        val carrierName: String,
        val signalLevel: Int,
        val isSimReady: Boolean
    )

    private data class AudioPlaybackSnapshot(
        val isPlaying: Boolean,
        val streamLabel: String
    )

    private data class BatterySnapshot(
        val percent: Int,
        val isCharging: Boolean,
        val isPluggedIn: Boolean,
        val powerSourceLabel: String
    )

    fun observeTelemetry(): Flow<DeviceTelemetry> {
        return combine(
            observeBattery(),
            observeNetworkTransports(),
            observeCellularSignal(),
            observeAudioPlayback()
        ) { battery, net, cell, audio ->
            val effectiveLevel = when {
                cell.signalLevel >= 0 -> cell.signalLevel
                net.isCellularConnected -> -1
                else -> -1
            }
            val resolvedCarrier = cell.carrierName.ifBlank {
                if (cell.isSimReady || net.isCellularConnected) "CELLULAR" else "NO SIM"
            }
            DeviceTelemetry(
                carrierName = resolvedCarrier,
                batteryPercent = battery.percent,
                isCharging = battery.isCharging,
                isPluggedIn = battery.isPluggedIn,
                powerSourceLabel = battery.powerSourceLabel,
                isWifiConnected = net.isWifiConnected,
                wifiLabel = if (net.isWifiConnected) "WIFI" else "OFF",
                isCellularConnected = net.isCellularConnected,
                cellularSignalLevel = effectiveLevel,
                isSimReady = cell.isSimReady || net.isCellularConnected,
                isAudioPlaying = audio.isPlaying,
                audioStreamLabel = audio.streamLabel
            )
        }
    }

    /**
     * Dispatches standard Android hardware media key events (Play/Pause, Next, Previous)
     * without requiring privileged NotificationListener permissions.
     */
    fun dispatchMediaKey(keyCode: Int) {
        val am = context.getSystemService(Context.AUDIO_SERVICE) as? AudioManager ?: return
        val eventTime = SystemClock.uptimeMillis()
        runCatching {
            am.dispatchMediaKeyEvent(KeyEvent(eventTime, eventTime, KeyEvent.ACTION_DOWN, keyCode, 0))
            am.dispatchMediaKeyEvent(KeyEvent(eventTime, eventTime + 20L, KeyEvent.ACTION_UP, keyCode, 0))
        }
    }

    private fun observeAudioPlayback(): Flow<AudioPlaybackSnapshot> = callbackFlow {
        val am = context.getSystemService(Context.AUDIO_SERVICE) as? AudioManager

        fun snapshotFromAudioManager(): AudioPlaybackSnapshot {
            if (am == null) return AudioPlaybackSnapshot(isPlaying = false, streamLabel = "IDLE")
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                val activeConfigs = runCatching { am.activePlaybackConfigurations }.getOrDefault(emptyList())
                val mediaConfig = activeConfigs.firstOrNull { cfg ->
                    val usage = cfg.audioAttributes.usage
                    usage == AudioAttributes.USAGE_MEDIA || usage == AudioAttributes.USAGE_GAME
                }
                if (mediaConfig != null || am.isMusicActive) {
                    val label = when (mediaConfig?.audioAttributes?.usage) {
                        AudioAttributes.USAGE_GAME -> "GAME AUDIO"
                        else -> "AUDIO LIVE"
                    }
                    return AudioPlaybackSnapshot(isPlaying = true, streamLabel = label)
                }
            } else if (am.isMusicActive) {
                return AudioPlaybackSnapshot(isPlaying = true, streamLabel = "AUDIO LIVE")
            }
            return AudioPlaybackSnapshot(isPlaying = false, streamLabel = "STANDBY")
        }

        trySend(snapshotFromAudioManager())

        if (am != null && Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val callback = object : AudioManager.AudioPlaybackCallback() {
                override fun onPlaybackConfigChanged(configs: MutableList<AudioPlaybackConfiguration>?) {
                    trySend(snapshotFromAudioManager())
                }
            }
            val registered = runCatching {
                am.registerAudioPlaybackCallback(callback, Handler(Looper.getMainLooper()))
                true
            }.getOrDefault(false)

            awaitClose {
                if (registered) {
                    runCatching { am.unregisterAudioPlaybackCallback(callback) }
                }
            }
        } else {
            awaitClose { }
        }
    }

    private fun observeBattery(): Flow<BatterySnapshot> = callbackFlow {
        fun extractBattery(intent: Intent?, forcePlugged: Boolean? = null): BatterySnapshot {
            if (intent == null) {
                return BatterySnapshot(
                    percent = 100,
                    isCharging = forcePlugged == true,
                    isPluggedIn = forcePlugged == true,
                    powerSourceLabel = if (forcePlugged == true) "AC FAST" else "BATTERY"
                )
            }
            val level = intent.getIntExtra(BatteryManager.EXTRA_LEVEL, -1)
            val scale = intent.getIntExtra(BatteryManager.EXTRA_SCALE, 100).coerceAtLeast(1)
            val status = intent.getIntExtra(BatteryManager.EXTRA_STATUS, -1)
            val plugged = intent.getIntExtra(BatteryManager.EXTRA_PLUGGED, 0)
            val pct = if (level >= 0) ((level * 100f) / scale).toInt().coerceIn(0, 100) else 100
            val pluggedIn = forcePlugged ?: (plugged != 0 || status == BatteryManager.BATTERY_STATUS_CHARGING)
            val charging = pluggedIn || status == BatteryManager.BATTERY_STATUS_CHARGING ||
                status == BatteryManager.BATTERY_STATUS_FULL
            val sourceLabel = when {
                !pluggedIn -> "BATTERY"
                (plugged and BatteryManager.BATTERY_PLUGGED_WIRELESS) != 0 -> "WIRELESS"
                (plugged and BatteryManager.BATTERY_PLUGGED_AC) != 0 -> "AC FAST"
                (plugged and BatteryManager.BATTERY_PLUGGED_USB) != 0 -> "USB POWER"
                else -> "POWER LINK"
            }
            return BatterySnapshot(
                percent = pct,
                isCharging = charging,
                isPluggedIn = pluggedIn,
                powerSourceLabel = sourceLabel
            )
        }

        val initialIntent = context.registerReceiver(null, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
        trySend(extractBattery(initialIntent))

        val receiver = object : BroadcastReceiver() {
            override fun onReceive(ctx: Context?, intent: Intent?) {
                when (intent?.action) {
                    Intent.ACTION_POWER_CONNECTED -> {
                        val sticky = context.registerReceiver(null, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
                        trySend(extractBattery(sticky, forcePlugged = true))
                    }
                    Intent.ACTION_POWER_DISCONNECTED -> {
                        val sticky = context.registerReceiver(null, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
                        trySend(extractBattery(sticky, forcePlugged = false))
                    }
                    else -> trySend(extractBattery(intent))
                }
            }
        }

        val filter = IntentFilter().apply {
            addAction(Intent.ACTION_BATTERY_CHANGED)
            addAction(Intent.ACTION_POWER_CONNECTED)
            addAction(Intent.ACTION_POWER_DISCONNECTED)
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            context.registerReceiver(receiver, filter, Context.RECEIVER_NOT_EXPORTED)
        } else {
            @Suppress("DEPRECATION")
            context.registerReceiver(receiver, filter)
        }

        awaitClose {
            runCatching { context.unregisterReceiver(receiver) }
        }
    }

    private fun observeNetworkTransports(): Flow<NetworkSnapshot> = callbackFlow {
        val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager

        fun readTransports(): NetworkSnapshot {
            if (cm == null) return NetworkSnapshot(isWifiConnected = false, isCellularConnected = false)
            var wifi = false
            var cellular = false

            val active = cm.activeNetwork
            val activeCaps = if (active != null) cm.getNetworkCapabilities(active) else null
            if (activeCaps != null) {
                if (activeCaps.hasTransport(NetworkCapabilities.TRANSPORT_WIFI)) wifi = true
                if (activeCaps.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR)) cellular = true
            }

            @Suppress("DEPRECATION")
            runCatching {
                cm.allNetworks.forEach { network ->
                    val caps = cm.getNetworkCapabilities(network) ?: return@forEach
                    if (caps.hasTransport(NetworkCapabilities.TRANSPORT_WIFI)) wifi = true
                    if (caps.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR)) cellular = true
                }
            }
            return NetworkSnapshot(isWifiConnected = wifi, isCellularConnected = cellular)
        }

        trySend(readTransports())

        val callback = object : ConnectivityManager.NetworkCallback() {
            override fun onAvailable(network: Network) {
                trySend(readTransports())
            }

            override fun onLost(network: Network) {
                // Re-read after Android has removed the lost network from its snapshot.
                Handler(Looper.getMainLooper()).post { trySend(readTransports()) }
            }

            override fun onCapabilitiesChanged(network: Network, networkCapabilities: NetworkCapabilities) {
                trySend(readTransports())
            }
        }

        runCatching {
            val request = NetworkRequest.Builder()
                .addCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
                .build()
            cm?.registerNetworkCallback(request, callback)
        }.onFailure {
            runCatching { cm?.registerDefaultNetworkCallback(callback) }
        }

        awaitClose {
            runCatching { cm?.unregisterNetworkCallback(callback) }
        }
    }

    private fun observeCellularSignal(): Flow<CellularSnapshot> = callbackFlow {
        val tm = context.getSystemService(Context.TELEPHONY_SERVICE) as? TelephonyManager

        fun readCarrierName(): String {
            if (tm == null) return ""
            return runCatching {
                tm.networkOperatorName?.trim()?.takeIf { it.isNotBlank() }
                    ?: tm.simOperatorName?.trim()?.takeIf { it.isNotBlank() }
                    ?: ""
            }.getOrDefault("")
        }

        fun readInitial(): CellularSnapshot {
            if (tm == null) return CellularSnapshot(carrierName = "", signalLevel = -1, isSimReady = false)
            val simReady = tm.simState == TelephonyManager.SIM_STATE_READY
            val level = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                runCatching { tm.signalStrength?.level ?: -1 }.getOrDefault(-1)
            } else {
                -1
            }
            return CellularSnapshot(
                carrierName = readCarrierName(),
                signalLevel = if (level >= 0) level.coerceIn(0, 4) else -1,
                isSimReady = simReady
            )
        }

        trySend(readInitial())

        if (tm == null) {
            awaitClose { }
            return@callbackFlow
        }

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val callback = object : TelephonyCallback(), TelephonyCallback.SignalStrengthsListener {
                override fun onSignalStrengthsChanged(signalStrength: SignalStrength) {
                    val simReady = tm.simState == TelephonyManager.SIM_STATE_READY
                    trySend(
                        CellularSnapshot(
                            carrierName = readCarrierName(),
                            signalLevel = signalStrength.level.coerceIn(0, 4),
                            isSimReady = simReady
                        )
                    )
                }
            }
            val registered = runCatching {
                tm.registerTelephonyCallback(context.mainExecutor, callback)
                true
            }.getOrDefault(false)

            awaitClose {
                if (registered) {
                    runCatching { tm.unregisterTelephonyCallback(callback) }
                }
            }
        } else {
            @Suppress("DEPRECATION")
            val listener = object : PhoneStateListener() {
                @Deprecated("Deprecated in Java")
                override fun onSignalStrengthsChanged(signalStrength: SignalStrength?) {
                    val simReady = tm.simState == TelephonyManager.SIM_STATE_READY
                    val level = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M && signalStrength != null) {
                        signalStrength.level.coerceIn(0, 4)
                    } else {
                        -1
                    }
                    trySend(
                        CellularSnapshot(
                            carrierName = readCarrierName(),
                            signalLevel = level,
                            isSimReady = simReady
                        )
                    )
                }
            }
            @Suppress("DEPRECATION")
            val registered = runCatching {
                tm.listen(listener, PhoneStateListener.LISTEN_SIGNAL_STRENGTHS)
                true
            }.getOrDefault(false)

            awaitClose {
                if (registered) {
                    @Suppress("DEPRECATION")
                    runCatching { tm.listen(listener, PhoneStateListener.LISTEN_NONE) }
                }
            }
        }
    }
}
