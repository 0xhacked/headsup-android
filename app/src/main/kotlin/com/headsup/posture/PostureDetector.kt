package com.headsup.posture

import android.hardware.SensorManager
import kotlin.math.abs
import kotlin.math.roundToInt

enum class Position { CORRECT, INCORRECT, UNKNOWN }

enum class ScreenOrientation { PORTRAIT, LANDSCAPE }

/**
 * Pure posture-classification logic — unit-testable, no Android Service ties.
 * Mirrors the original Heads Up thresholds.
 *
 * Portrait: correct when pitch in [-90, 15] and |roll| > 90, OR |pitch| > 75
 * Landscape: correct when |roll| >= 75
 */
object PostureDetector {

    fun classify(
        rotationVector: FloatArray,
        orientation: ScreenOrientation
    ): Position {
        val rotationMatrix = FloatArray(9)
        SensorManager.getRotationMatrixFromVector(rotationMatrix, rotationVector)
        val angles = FloatArray(3)
        SensorManager.getOrientation(rotationMatrix, angles)
        val pitch = ((angles[1] * 180.0) / Math.PI).roundToInt()
        val roll = ((angles[2] * 180.0) / Math.PI).roundToInt()

        return when (orientation) {
            ScreenOrientation.PORTRAIT -> classifyPortrait(pitch, roll)
            ScreenOrientation.LANDSCAPE -> classifyLandscape(roll)
        }
    }

    internal fun classifyPortrait(pitch: Int, roll: Int): Position {
        val correctRange = pitch in -90..15 && abs(roll) > 90
        val tiltedForward = abs(pitch) > 75
        return if (correctRange || tiltedForward) Position.CORRECT else Position.INCORRECT
    }

    internal fun classifyLandscape(roll: Int): Position {
        return if (abs(roll) >= 75) Position.CORRECT else Position.INCORRECT
    }
}
