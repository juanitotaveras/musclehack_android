package com.musclehack.targetedHypertrophyTraining.workoutTracker.edit

import android.app.AlertDialog
import android.widget.EditText
import androidx.core.os.bundleOf
import androidx.fragment.app.testing.launchFragment
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.google.common.truth.Truth.assertThat
import com.musclehack.targetedHypertrophyTraining.R
import com.musclehack.targetedHypertrophyTraining.TestApp
import com.musclehack.targetedHypertrophyTraining.utilities.KEY_EXERCISE_NAME
import com.musclehack.targetedHypertrophyTraining.utilities.KEY_SET_ID
import com.musclehack.targetedHypertrophyTraining.workoutTracker.entities.ExerciseSet
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config

@RunWith(AndroidJUnit4::class)
@Config(application = TestApp::class)
class ChangeSetExerciseDialogFragmentTest {

    private val set = ExerciseSet.createDefault("Old Name", 8, 12, 90)
        .copy(id = 100L, cycleId = 1L, workoutId = 10L)

    @Test
    fun `confirming new exercise name updates the set`() {
        val app = ApplicationProvider.getApplicationContext<TestApp>()
        app.testAppModule.fakeTrackerDataSource.sets.add(set)

        val scenario = launchFragment<ChangeSetExerciseDialogFragment>(
            fragmentArgs = bundleOf(KEY_SET_ID to set.id, KEY_EXERCISE_NAME to "Old Name"),
            themeResId = R.style.AppTheme
        )

        scenario.onFragment { fragment ->
            val dialog = fragment.requireDialog() as AlertDialog
            dialog.findViewById<EditText>(R.id.exerciseNameTextBox).setText("New Name")
            dialog.getButton(AlertDialog.BUTTON_POSITIVE).performClick()
        }
        shadowOf(android.os.Looper.getMainLooper()).idle()

        assertThat(app.testAppModule.fakeTrackerDataSource.sets.first { it.id == set.id }.exerciseName)
            .isEqualTo("New Name")
    }
}
