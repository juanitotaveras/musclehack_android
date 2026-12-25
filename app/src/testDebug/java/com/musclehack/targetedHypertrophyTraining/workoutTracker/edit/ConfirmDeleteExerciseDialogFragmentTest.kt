package com.musclehack.targetedHypertrophyTraining.workoutTracker.edit

import android.app.AlertDialog
import androidx.core.os.bundleOf
import androidx.fragment.app.testing.launchFragment
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.google.common.truth.Truth.assertThat
import com.musclehack.targetedHypertrophyTraining.R
import com.musclehack.targetedHypertrophyTraining.TestApp
import com.musclehack.targetedHypertrophyTraining.exerciseBank.entities.UserExercise
import com.musclehack.targetedHypertrophyTraining.utilities.KEY_EXERCISE_NAME
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config

@RunWith(AndroidJUnit4::class)
@Config(application = TestApp::class)
class ConfirmDeleteExerciseDialogFragmentTest {

    @Test
    fun `confirming delete removes the exercise via the repository`() {
        val app = ApplicationProvider.getApplicationContext<TestApp>()
        app.testAppModule.fakeTrackerDataSource.userExercises.add(UserExercise(1L, "Custom Exercise"))

        val scenario = launchFragment<ConfirmDeleteExerciseDialogFragment>(
            fragmentArgs = bundleOf(KEY_EXERCISE_NAME to "Custom Exercise"),
            themeResId = R.style.AppTheme
        )

        scenario.onFragment { fragment ->
            val dialog = fragment.requireDialog() as AlertDialog
            dialog.getButton(AlertDialog.BUTTON_POSITIVE).performClick()
        }
        shadowOf(android.os.Looper.getMainLooper()).idle()

        assertThat(app.testAppModule.fakeTrackerDataSource.userExercises).isEmpty()
    }

    @Test
    fun `cancelling does not delete the exercise`() {
        val app = ApplicationProvider.getApplicationContext<TestApp>()
        app.testAppModule.fakeTrackerDataSource.userExercises.add(UserExercise(1L, "Custom Exercise"))

        val scenario = launchFragment<ConfirmDeleteExerciseDialogFragment>(
            fragmentArgs = bundleOf(KEY_EXERCISE_NAME to "Custom Exercise"),
            themeResId = R.style.AppTheme
        )

        scenario.onFragment { fragment ->
            val dialog = fragment.requireDialog() as AlertDialog
            dialog.getButton(AlertDialog.BUTTON_NEGATIVE).performClick()
        }
        shadowOf(android.os.Looper.getMainLooper()).idle()

        assertThat(app.testAppModule.fakeTrackerDataSource.userExercises).hasSize(1)
    }
}
