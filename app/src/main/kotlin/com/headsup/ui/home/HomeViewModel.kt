package com.headsup.ui.home

import android.content.Context
import android.content.Intent
import android.hardware.Sensor
import android.hardware.SensorManager
import androidx.core.content.ContextCompat
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.headsup.data.PostureSettings
import com.headsup.data.PostureSettingsRepository
import com.headsup.posture.PostureMonitorService
import com.headsup.workers.PostureKeepaliveWorker
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class HomeViewModel @Inject constructor(
    @ApplicationContext private val context: Context,
    private val repo: PostureSettingsRepository,
) : ViewModel() {

    private val sensorAvailable: Boolean = run {
        val mgr = context.getSystemService(Context.SENSOR_SERVICE) as SensorManager
        mgr.getDefaultSensor(Sensor.TYPE_ROTATION_VECTOR) != null
    }

    val state: StateFlow<HomeUiState> = repo.settings
        .map { HomeUiState(settings = it, sensorAvailable = sensorAvailable) }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = HomeUiState(sensorAvailable = sensorAvailable),
        )

    private val _effects = Channel<HomeEffect>(Channel.BUFFERED)
    val effects = _effects.receiveAsFlow()

    fun onIntent(intent: HomeIntent) {
        viewModelScope.launch {
            when (intent) {
                is HomeIntent.SetRunning -> {
                    repo.setRunning(intent.enabled)
                    if (intent.enabled) startService() else stopService()
                }
                HomeIntent.TogglePower -> {
                    repo.setNotificationEnabled(!state.value.settings.notificationEnabled)
                }
                is HomeIntent.SetVibration -> repo.setVibrationEnabled(intent.enabled)
                is HomeIntent.SetSound -> repo.setSoundEnabled(intent.enabled)
                is HomeIntent.SetToast -> repo.setToastEnabled(intent.enabled)
                is HomeIntent.SetAutoUnpause -> repo.setAutoUnpauseEnabled(intent.enabled)
                HomeIntent.CloseApp -> {
                    repo.setRunning(false)
                    stopService()
                    _effects.send(HomeEffect.FinishActivity)
                }
            }
        }
    }

    private fun startService() {
        ContextCompat.startForegroundService(
            context, Intent(context, PostureMonitorService::class.java)
        )
        PostureKeepaliveWorker.enqueue(context)
    }

    private fun stopService() {
        context.stopService(Intent(context, PostureMonitorService::class.java))
        PostureKeepaliveWorker.cancel(context)
    }
}
