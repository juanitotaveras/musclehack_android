package com.musclehack.targetedHypertrophyTraining

import androidx.test.espresso.UiController
import androidx.test.espresso.ViewAction
import androidx.test.espresso.action.GeneralClickAction
import androidx.test.espresso.action.GeneralLocation
import androidx.test.espresso.action.MotionEvents
import androidx.test.espresso.action.Press
import androidx.test.espresso.action.Tapper
import androidx.test.espresso.action.ViewActions.actionWithAssertions

/**
 * Some emulator system images drop Espresso's default zero-duration tap
 * (down and up injected back-to-back), causing clicks to silently fail after
 * 3 retries. Holding the tap for a short duration mirrors a real finger tap
 * and is reliably delivered.
 */
private object HeldTap : Tapper {
    private const val HOLD_DURATION_MS = 100L

    override fun sendTap(
        uiController: UiController,
        coordinates: FloatArray,
        precision: FloatArray
    ): Tapper.Status = sendTap(uiController, coordinates, precision, 0, 0)

    override fun sendTap(
        uiController: UiController,
        coordinates: FloatArray,
        precision: FloatArray,
        inputDevice: Int,
        buttonState: Int
    ): Tapper.Status {
        val downResultHolder =
            MotionEvents.sendDown(uiController, coordinates, precision, inputDevice, buttonState)
        try {
            uiController.loopMainThreadForAtLeast(HOLD_DURATION_MS)
            if (!MotionEvents.sendUp(uiController, downResultHolder.down)) {
                MotionEvents.sendCancel(uiController, downResultHolder.down)
                return Tapper.Status.FAILURE
            }
        } finally {
            downResultHolder.down.recycle()
        }
        return Tapper.Status.SUCCESS
    }
}

/** Drop-in replacement for [androidx.test.espresso.action.ViewActions.click] using [HeldTap]. */
fun heldClick(): ViewAction = actionWithAssertions(
    GeneralClickAction(HeldTap, GeneralLocation.VISIBLE_CENTER, Press.FINGER, 0, 1)
)
