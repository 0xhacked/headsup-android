package com.headsup.data

/** Immutable snapshot of all user-tunable settings. */
data class PostureSettings(
    val upRightRunning: Boolean = true,
    val notificationEnabled: Boolean = true,
    val vibrationEnabled: Boolean = true,
    val soundEnabled: Boolean = true,
    val toastEnabled: Boolean = true,
    val autoUnpauseEnabled: Boolean = true,
)
