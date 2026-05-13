package com.headsup.posture

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test

@DisplayName("PostureDetector thresholds")
class PostureDetectorTest {

    @Nested
    @DisplayName("portrait orientation")
    inner class Portrait {

        @Test
        fun `phone vertical with face up — correct`() {
            // pitch in [-90,15], roll near ±180 → correct (reading position)
            val pos = PostureDetector.classifyPortrait(pitch = -10, roll = 175)
            assertEquals(Position.CORRECT, pos)
        }

        @Test
        fun `phone tilted forward heavily — correct via tiltedForward branch`() {
            val pos = PostureDetector.classifyPortrait(pitch = 80, roll = 0)
            assertEquals(Position.CORRECT, pos)
        }

        @Test
        fun `phone roughly flat on table — incorrect`() {
            val pos = PostureDetector.classifyPortrait(pitch = 0, roll = 0)
            assertEquals(Position.INCORRECT, pos)
        }

        @Test
        fun `phone slightly tilted down (slouching) — incorrect`() {
            val pos = PostureDetector.classifyPortrait(pitch = -30, roll = 30)
            assertEquals(Position.INCORRECT, pos)
        }

        @Test
        fun `boundary pitch=15 roll=91 — correct`() {
            val pos = PostureDetector.classifyPortrait(pitch = 15, roll = 91)
            assertEquals(Position.CORRECT, pos)
        }

        @Test
        fun `boundary pitch=16 roll=91 — incorrect (pitch out of range and not tiltedForward)`() {
            val pos = PostureDetector.classifyPortrait(pitch = 16, roll = 91)
            assertEquals(Position.INCORRECT, pos)
        }
    }

    @Nested
    @DisplayName("landscape orientation")
    inner class Landscape {

        @Test
        fun `roll above 75 — correct`() {
            assertEquals(Position.CORRECT, PostureDetector.classifyLandscape(roll = 80))
        }

        @Test
        fun `roll below 75 — incorrect`() {
            assertEquals(Position.INCORRECT, PostureDetector.classifyLandscape(roll = 60))
        }

        @Test
        fun `boundary roll=75 — correct`() {
            assertEquals(Position.CORRECT, PostureDetector.classifyLandscape(roll = 75))
        }

        @Test
        fun `negative roll within threshold — correct`() {
            assertEquals(Position.CORRECT, PostureDetector.classifyLandscape(roll = -90))
        }
    }
}
