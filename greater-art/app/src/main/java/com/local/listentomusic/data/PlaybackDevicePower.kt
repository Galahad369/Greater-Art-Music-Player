package com.local.listentomusic.data

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.BatteryManager
import android.os.PowerManager
import androidx.core.content.ContextCompat
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.distinctUntilChanged

internal data class PlaybackDevicePower(val charging: Boolean = false, val interactive: Boolean = false)

/** No polling or manifest receiver: this observer lives only with its consumers. */
internal fun playbackDevicePower(context: Context) = callbackFlow {
    val power = context.getSystemService(PowerManager::class.java)
    var charging = false
    fun publish(battery: Intent?) {
        if (battery?.action == Intent.ACTION_BATTERY_CHANGED) {
            val status = battery.getIntExtra(BatteryManager.EXTRA_STATUS, -1)
            charging = battery.getIntExtra(BatteryManager.EXTRA_PLUGGED, 0) > 0 &&
                (status == BatteryManager.BATTERY_STATUS_CHARGING || status == BatteryManager.BATTERY_STATUS_FULL)
        }
        trySend(PlaybackDevicePower(charging, power?.isInteractive == true))
    }
    val receiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context, intent: Intent) = publish(intent)
    }
    val filter = IntentFilter(Intent.ACTION_BATTERY_CHANGED).apply {
        addAction(Intent.ACTION_SCREEN_ON)
        addAction(Intent.ACTION_SCREEN_OFF)
    }
    publish(ContextCompat.registerReceiver(context, receiver, filter, ContextCompat.RECEIVER_NOT_EXPORTED))
    awaitClose { context.unregisterReceiver(receiver) }
}.distinctUntilChanged()
