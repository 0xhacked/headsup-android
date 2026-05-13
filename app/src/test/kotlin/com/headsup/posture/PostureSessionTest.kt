package com.headsup.posture

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

class PostureSessionTest {

    @Test
    fun `correct posture immediately — no vibrate, no sound`() {
        val session = PostureSession(initialNow = 0L)
        val alert = session.onClassified(Position.CORRECT, now = 0L)
        assertFalse(alert.vibrate)
        assertFalse(alert.playSound)
    }

    @Test
    fun `incorrect for 2s — neither vibrate nor sound (grace period)`() {
        val session = PostureSession(initialNow = 0L)
        val alert = session.onClassified(Position.INCORRECT, now = 2_000L)
        assertFalse(alert.vibrate)
        assertFalse(alert.playSound)
    }

    @Test
    fun `incorrect for 3s — vibrate yes, sound no`() {
        val session = PostureSession(initialNow = 0L)
        val alert = session.onClassified(Position.INCORRECT, now = 3_000L)
        assertTrue(alert.vibrate)
        assertFalse(alert.playSound)
    }

    @Test
    fun `incorrect for 6s — both vibrate and sound`() {
        val session = PostureSession(initialNow = 0L)
        val alert = session.onClassified(Position.INCORRECT, now = 6_500L)
        assertTrue(alert.vibrate)
        assertTrue(alert.playSound)
    }

    @Test
    fun `correct after long incorrect — alerts cleared`() {
        val session = PostureSession(initialNow = 0L)
        session.onClassified(Position.INCORRECT, now = 10_000L)
        val recovered = session.onClassified(Position.CORRECT, now = 11_000L)
        assertFalse(recovered.vibrate)
        assertFalse(recovered.playSound)
    }

    @Test
    fun `transition flag flips on position change`() {
        val session = PostureSession(initialNow = 0L)
        val first = session.onClassified(Position.INCORRECT, now = 1_000L)
        val second = session.onClassified(Position.INCORRECT, now = 2_000L)
        val third = session.onClassified(Position.CORRECT, now = 3_000L)
        assertTrue(first.transitioned)
        assertFalse(second.transitioned)
        assertTrue(third.transitioned)
    }

    @Test
    fun `recovery after one tick of correct keeps lastPositive fresh`() {
        val session = PostureSession(initialNow = 0L)
        session.onClassified(Position.INCORRECT, now = 5_000L)
        session.onClassified(Position.CORRECT, now = 5_500L)
        val noAlert = session.onClassified(Position.INCORRECT, now = 6_000L)
        assertEquals(Position.INCORRECT, noAlert.position)
        assertFalse(noAlert.vibrate) // only 500ms of incorrect since last positive
    }
}
