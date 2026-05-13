package com.headsup.posture

/**
 * Stateful alert orchestrator: takes a stream of classifications + timestamps and emits
 * the alert actions the service should perform. Pure logic — no Android dependencies — so
 * it's unit-testable.
 *
 * Grace timing (matches original):
 * - Bad posture for 3s → start vibrating
 * - Bad posture for 6s → also play sound (sound stops 6s after recovery)
 */
class PostureSession(
    initialNow: Long,
    private val vibrateAfterMs: Long = 3_000L,
    private val soundAfterMs: Long = 6_000L,
) {
    private var lastPositiveTimestamp: Long = initialNow
    private var lastPosition: Position? = null

    fun onClassified(position: Position, now: Long): AlertState {
        val transitioned = position != lastPosition
        lastPosition = position

        return when (position) {
            Position.CORRECT, Position.UNKNOWN -> {
                lastPositiveTimestamp = now
                AlertState(
                    position = position,
                    vibrate = false,
                    playSound = false,
                    transitioned = transitioned,
                )
            }
            Position.INCORRECT -> {
                val badForMs = now - lastPositiveTimestamp
                AlertState(
                    position = Position.INCORRECT,
                    vibrate = badForMs >= vibrateAfterMs,
                    playSound = badForMs >= soundAfterMs,
                    transitioned = transitioned,
                )
            }
        }
    }
}

data class AlertState(
    val position: Position,
    val vibrate: Boolean,
    val playSound: Boolean,
    /** True on the tick where position differs from the previous classification. */
    val transitioned: Boolean,
)
