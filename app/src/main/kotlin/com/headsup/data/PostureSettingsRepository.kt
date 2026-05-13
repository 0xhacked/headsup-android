package com.headsup.data

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.preferencesDataStore
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

private val Context.dataStore by preferencesDataStore(name = "heads_up_settings")

@Singleton
class PostureSettingsRepository @Inject constructor(
    @ApplicationContext private val context: Context,
) {
    val settings: Flow<PostureSettings> = context.dataStore.data.map { prefs ->
        PostureSettings(
            upRightRunning = prefs[KEY_RUNNING] ?: true,
            notificationEnabled = prefs[KEY_NOTIFICATION] ?: true,
            vibrationEnabled = prefs[KEY_VIBRATION] ?: true,
            soundEnabled = prefs[KEY_SOUND] ?: true,
            toastEnabled = prefs[KEY_TOAST] ?: true,
            autoUnpauseEnabled = prefs[KEY_AUTO_UNPAUSE] ?: true,
        )
    }

    suspend fun setRunning(value: Boolean) = update(KEY_RUNNING, value)
    suspend fun setNotificationEnabled(value: Boolean) = update(KEY_NOTIFICATION, value)
    suspend fun setVibrationEnabled(value: Boolean) = update(KEY_VIBRATION, value)
    suspend fun setSoundEnabled(value: Boolean) = update(KEY_SOUND, value)
    suspend fun setToastEnabled(value: Boolean) = update(KEY_TOAST, value)
    suspend fun setAutoUnpauseEnabled(value: Boolean) = update(KEY_AUTO_UNPAUSE, value)

    private suspend fun update(key: androidx.datastore.preferences.core.Preferences.Key<Boolean>, value: Boolean) {
        context.dataStore.edit { it[key] = value }
    }

    private companion object {
        val KEY_RUNNING = booleanPreferencesKey("upright_running")
        val KEY_NOTIFICATION = booleanPreferencesKey("notification_enabled")
        val KEY_VIBRATION = booleanPreferencesKey("vibrations_enabled")
        val KEY_SOUND = booleanPreferencesKey("sounds_enabled")
        val KEY_TOAST = booleanPreferencesKey("toast_enabled")
        val KEY_AUTO_UNPAUSE = booleanPreferencesKey("auto_unpause")
    }
}
