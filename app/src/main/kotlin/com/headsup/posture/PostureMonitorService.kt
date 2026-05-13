package com.headsup.posture

import android.app.Notification
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.content.res.Configuration
import android.net.Uri
import android.os.Build
import android.os.IBinder
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import android.widget.Toast
import androidx.core.content.ContextCompat
import androidx.media3.common.MediaItem
import androidx.media3.common.Player
import androidx.media3.exoplayer.ExoPlayer
import com.headsup.R
import com.headsup.data.PostureSettings
import com.headsup.data.PostureSettingsRepository
import com.headsup.notification.PostureNotificationFactory
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@AndroidEntryPoint
class PostureMonitorService : Service() {

    @Inject lateinit var settingsRepo: PostureSettingsRepository
    @Inject lateinit var notificationFactory: PostureNotificationFactory

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    private lateinit var rotationSource: RotationSensorSource
    private lateinit var interruptionSource: InterruptionSource

    private val vibrator: Vibrator by lazy {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val vm = getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as VibratorManager
            vm.defaultVibrator
        } else {
            @Suppress("DEPRECATION")
            getSystemService(VIBRATOR_SERVICE) as Vibrator
        }
    }

    private var player: ExoPlayer? = null
    private val currentPosition = MutableStateFlow(Position.UNKNOWN)
    private var sensorLoop: Job? = null

    override fun onCreate() {
        super.onCreate()
        rotationSource = RotationSensorSource(this)
        interruptionSource = InterruptionSource(this)
        startInForeground(active = true, position = Position.UNKNOWN, settings = null)
        observeSettingsAndUpdateNotification()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (sensorLoop == null) {
            sensorLoop = scope.launch { runDetectionLoop() }
        }
        return START_STICKY
    }

    override fun onDestroy() {
        super.onDestroy()
        stopSiren()
        scope.cancel()
    }

    override fun onBind(intent: Intent?): IBinder? = null

    // ---- Core loop ----------------------------------------------------------

    private suspend fun runDetectionLoop() {
        if (!rotationSource.isSupported) {
            stopSelf()
            return
        }
        val session = PostureSession(initialNow = System.currentTimeMillis())

        val readings = rotationSource.readings().stateIn(
            scope = scope,
            started = SharingStarted.Eagerly,
            initialValue = FloatArray(0),
        )
        val interruptions = interruptionSource.stream().stateIn(
            scope = scope,
            started = SharingStarted.Eagerly,
            initialValue = Interruption(false, false, false, false),
        )
        val settingsState = settingsRepo.settings.stateIn(
            scope = scope,
            started = SharingStarted.Eagerly,
            initialValue = PostureSettings(),
        )

        combine(settingsState, interruptions) { s, i -> s to i }
            .onEach { (settings, interruption) ->
                if (interruption.isInterrupted || !settings.notificationEnabled) {
                    stopSiren()
                    stopVibrate()
                }
            }
            .launchIn(scope)

        while (true) {
            delay(1_500L)
            val settings = settingsState.value
            val interruption = interruptions.value
            if (!settings.notificationEnabled || interruption.isInterrupted) continue

            val sample = readings.value
            if (sample.isEmpty()) continue

            val orientation = if (resources.configuration.orientation == Configuration.ORIENTATION_LANDSCAPE) {
                ScreenOrientation.LANDSCAPE
            } else {
                ScreenOrientation.PORTRAIT
            }
            val position = PostureDetector.classify(sample, orientation)
            val alert = session.onClassified(position, System.currentTimeMillis())
            applyAlert(alert, settings)
            currentPosition.value = alert.position
        }
    }

    private fun applyAlert(alert: AlertState, settings: PostureSettings) {
        if (alert.transitioned && settings.toastEnabled) {
            val msg = when (alert.position) {
                Position.CORRECT -> R.string.toast_correct
                Position.INCORRECT -> R.string.toast_incorrect
                Position.UNKNOWN -> null
            }
            msg?.let {
                ContextCompat.getMainExecutor(this).execute {
                    Toast.makeText(this, getString(it), Toast.LENGTH_SHORT).show()
                }
            }
        }
        if (alert.vibrate && settings.vibrationEnabled) startVibrate() else stopVibrate()
        if (alert.playSound && settings.soundEnabled) startSiren() else stopSiren()
    }

    // ---- Notification -------------------------------------------------------

    private fun observeSettingsAndUpdateNotification() {
        combine(settingsRepo.settings, currentPosition) { s, p -> s to p }
            .onEach { (settings, position) ->
                val notification = notificationFactory.build(
                    active = settings.notificationEnabled,
                    position = position,
                    settings = settings,
                )
                postNotification(notification)
            }
            .launchIn(scope)
    }

    private fun startInForeground(active: Boolean, position: Position, settings: PostureSettings?) {
        val notification = notificationFactory.build(active, position, settings)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            startForeground(
                NOTIFICATION_ID,
                notification,
                ServiceInfo.FOREGROUND_SERVICE_TYPE_HEALTH,
            )
        } else {
            startForeground(NOTIFICATION_ID, notification)
        }
    }

    private fun postNotification(notification: Notification) {
        notificationFactory.notifyOngoing(NOTIFICATION_ID, notification)
    }

    // ---- Alert outputs ------------------------------------------------------

    private fun startVibrate() {
        val effect = VibrationEffect.createWaveform(longArrayOf(0L, 1_000L), 0)
        vibrator.vibrate(effect)
    }

    private fun stopVibrate() {
        vibrator.cancel()
    }

    private fun startSiren() {
        if (player?.isPlaying == true) return
        val exo = ExoPlayer.Builder(this).build().apply {
            repeatMode = Player.REPEAT_MODE_ONE
            val uri = Uri.parse("android.resource://$packageName/${R.raw.siren}")
            setMediaItem(MediaItem.fromUri(uri))
            prepare()
            playWhenReady = true
        }
        player = exo
    }

    private fun stopSiren() {
        player?.release()
        player = null
    }

    companion object {
        const val NOTIFICATION_ID = 8317
    }
}
