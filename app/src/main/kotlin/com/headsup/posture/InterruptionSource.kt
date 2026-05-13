package com.headsup.posture

import android.app.KeyguardManager
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.hardware.camera2.CameraManager
import android.media.AudioManager
import android.os.Handler
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.MutableStateFlow

/** Reasons monitoring should pause without showing a "bad posture" alert. */
data class Interruption(
    val screenOff: Boolean,
    val deviceLocked: Boolean,
    val cameraActive: Boolean,
    val callActive: Boolean,
) {
    val isInterrupted: Boolean
        get() = screenOff || deviceLocked || cameraActive || callActive
}

class InterruptionSource(private val context: Context) {

    private val keyguard = context.getSystemService(Context.KEYGUARD_SERVICE) as KeyguardManager
    private val cameraManager = context.getSystemService(Context.CAMERA_SERVICE) as CameraManager
    private val audioManager = context.getSystemService(Context.AUDIO_SERVICE) as AudioManager

    fun stream(): Flow<Interruption> {
        return combine(
            screenState(),
            cameraActive(),
        ) { screenOff, cameraActive ->
            Interruption(
                screenOff = screenOff,
                deviceLocked = keyguard.isKeyguardLocked,
                cameraActive = cameraActive,
                callActive = isCallActive(),
            )
        }
    }

    private fun isCallActive(): Boolean {
        val mode = audioManager.mode
        return mode == AudioManager.MODE_IN_CALL ||
            mode == AudioManager.MODE_IN_COMMUNICATION ||
            mode == AudioManager.MODE_RINGTONE
    }

    private fun screenState(): Flow<Boolean> = callbackFlow {
        val initial = !context.isScreenInteractive()
        trySend(initial)
        val receiver = object : BroadcastReceiver() {
            override fun onReceive(c: Context?, intent: Intent?) {
                when (intent?.action) {
                    Intent.ACTION_SCREEN_ON, Intent.ACTION_USER_PRESENT -> trySend(false)
                    Intent.ACTION_SCREEN_OFF -> trySend(true)
                }
            }
        }
        val filter = IntentFilter().apply {
            addAction(Intent.ACTION_SCREEN_ON)
            addAction(Intent.ACTION_SCREEN_OFF)
            addAction(Intent.ACTION_USER_PRESENT)
        }
        context.registerReceiver(receiver, filter)
        awaitClose { context.unregisterReceiver(receiver) }
    }

    private fun cameraActive(): Flow<Boolean> = callbackFlow {
        val state = MutableStateFlow(false)
        trySend(false)
        val callback = object : CameraManager.AvailabilityCallback() {
            override fun onCameraAvailable(cameraId: String) {
                state.value = false
                trySend(false)
            }
            override fun onCameraUnavailable(cameraId: String) {
                state.value = true
                trySend(true)
            }
        }
        cameraManager.registerAvailabilityCallback(callback, null as Handler?)
        awaitClose { cameraManager.unregisterAvailabilityCallback(callback) }
    }
}

private fun Context.isScreenInteractive(): Boolean {
    val pm = getSystemService(Context.POWER_SERVICE) as android.os.PowerManager
    return pm.isInteractive
}
