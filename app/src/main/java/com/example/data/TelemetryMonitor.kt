package com.example.data

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import android.net.NetworkRequest
import android.os.BatteryManager
import android.os.Build
import android.telephony.PhoneStateListener
import android.telephony.SignalStrength
import android.telephony.TelephonyCallback
import android.telephony.TelephonyManager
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
        val signalLevel: Int,
        val isSimReady: Boolean
    )

    fun observeTelemetry(): Flow<DeviceTelemetry> {
        return combine(
            observeBattery(),
            observeNetworkTransports(),
            observeCellularSignal()
        ) { battery, net, cell ->
            val effectiveLevel = when {
                cell.signalLevel >= 0 -> cell.signalLevel
                net.isCellularConnected -> 3
                else -> -1
            }
            DeviceTelemetry(
                batteryPercent = battery.first,
                isCharging = battery.second,
                isWifiConnected = net.isWifiConnected,
                wifiLabel = if (net.isWifiConnected) "WIFI" else "OFF",
                isCellularConnected = net.isCellularConnected,
                cellularSignalLevel = effectiveLevel,
                isSimReady = cell.isSimReady || net.isCellularConnected
            )
        }
    }

    private fun observeBattery(): Flow<Pair<Int, Boolean>> = callbackFlow {
        fun extractBattery(intent: Intent?): Pair<Int, Boolean> {
            if (intent == null) return 100 to false
            val level = intent.getIntExtra(BatteryManager.EXTRA_LEVEL, -1)
            val scale = intent.getIntExtra(BatteryManager.EXTRA_SCALE, 100).coerceAtLeast(1)
            val status = intent.getIntExtra(BatteryManager.EXTRA_STATUS, -1)
            val pct = if (level >= 0) ((level * 100f) / scale).toInt().coerceIn(0, 100) else 100
            val charging = status == BatteryManager.BATTERY_STATUS_CHARGING ||
                status == BatteryManager.BATTERY_STATUS_FULL
            return pct to charging
        }

        val initialIntent = context.registerReceiver(null, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
        trySend(extractBattery(initialIntent))

        val receiver = object : BroadcastReceiver() {
            override fun onReceive(ctx: Context?, intent: Intent?) {
                trySend(extractBattery(intent))
            }
        }

        val filter = IntentFilter(Intent.ACTION_BATTERY_CHANGED)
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
                trySend(readTransports())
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

        fun readInitial(): CellularSnapshot {
            if (tm == null) return CellularSnapshot(signalLevel = -1, isSimReady = false)
            val simReady = tm.simState == TelephonyManager.SIM_STATE_READY
            val level = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                runCatching { tm.signalStrength?.level ?: -1 }.getOrDefault(-1)
            } else {
                -1
            }
            return CellularSnapshot(
                signalLevel = if (level >= 0) level.coerceIn(0, 4) else if (simReady) 2 else -1,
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
                        if (simReady) 2 else -1
                    }
                    trySend(CellularSnapshot(signalLevel = level, isSimReady = simReady))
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
