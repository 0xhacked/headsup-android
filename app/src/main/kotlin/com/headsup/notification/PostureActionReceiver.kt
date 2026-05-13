package com.headsup.notification

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.headsup.data.PostureSettingsRepository
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import javax.inject.Inject

@AndroidEntryPoint
class PostureActionReceiver : BroadcastReceiver() {

    @Inject lateinit var settings: PostureSettingsRepository

    override fun onReceive(context: Context, intent: Intent) {
        val pending = goAsync()
        val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
        scope.launch {
            try {
                when (intent.action) {
                    ACTION_PAUSE -> settings.setNotificationEnabled(false)
                    ACTION_RESUME -> settings.setNotificationEnabled(true)
                    ACTION_SOUND_OFF -> settings.setSoundEnabled(false)
                    ACTION_SOUND_ON -> settings.setSoundEnabled(true)
                    ACTION_VIBRATE_OFF -> settings.setVibrationEnabled(false)
                    ACTION_VIBRATE_ON -> settings.setVibrationEnabled(true)
                }
            } finally {
                pending.finish()
            }
        }
    }

    companion object {
        const val ACTION_PAUSE = "com.headsup.action.PAUSE"
        const val ACTION_RESUME = "com.headsup.action.RESUME"
        const val ACTION_SOUND_OFF = "com.headsup.action.SOUND_OFF"
        const val ACTION_SOUND_ON = "com.headsup.action.SOUND_ON"
        const val ACTION_VIBRATE_OFF = "com.headsup.action.VIBRATE_OFF"
        const val ACTION_VIBRATE_ON = "com.headsup.action.VIBRATE_ON"
    }
}
