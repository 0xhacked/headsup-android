package com.headsup.ui.home

import com.headsup.data.PostureSettings

/** Single screen UiState. */
data class HomeUiState(
    val settings: PostureSettings = PostureSettings(),
    val sensorAvailable: Boolean = true,
)

/** User intents emitted by the UI. */
sealed interface HomeIntent {
    data class SetRunning(val enabled: Boolean) : HomeIntent
    data object TogglePower : HomeIntent
    data class SetVibration(val enabled: Boolean) : HomeIntent
    data class SetSound(val enabled: Boolean) : HomeIntent
    data class SetToast(val enabled: Boolean) : HomeIntent
    data class SetAutoUnpause(val enabled: Boolean) : HomeIntent
    data object CloseApp : HomeIntent
}

/** One-shot effects (navigation, finish, etc.) outside the state machine. */
sealed interface HomeEffect {
    data object FinishActivity : HomeEffect
}
