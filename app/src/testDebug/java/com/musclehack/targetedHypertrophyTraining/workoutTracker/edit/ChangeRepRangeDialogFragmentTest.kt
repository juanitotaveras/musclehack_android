package com.musclehack.targetedHypertrophyTraining.workoutTracker.edit

import android.app.AlertDialog
import android.widget.EditText
import androidx.fragment.app.testing.launchFragment
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.google.common.truth.Truth.assertThat
import com.musclehack.targetedHypertrophyTraining.R
import com.musclehack.targetedHypertrophyTraining.TestApp
import com.musclehack.targetedHypertrophyTraining.getActivityViewModel
import com.musclehack.targetedHypertrophyTraining.workoutTracker.entities.Cycle
import com.musclehack.targetedHypertrophyTraining.workoutTracker.entities.ExerciseSet
import com.musclehack.targetedHypertrophyTraining.workoutTracker.entities.Workout
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config

@RunWith(AndroidJUnit4::class)
@Config(application = TestApp::class)
class ChangeRepRangeDialogFragmentTest {

    private val cycle = Cycle.createDefault("Cycle", 8).copy(id = 1L)
    private val workout = Workout.createDefault("Day 1", 1, 0).copy(id = 10L, cycleId = 1L)
    private val set = ExerciseSet.createDefault("Squats", 8, 12, 90)
        .copy(id = 100L, cycleId = 1L, workoutId = 10L)

    @Test
    fun `confirming new rep range updates the selected set`() {
        val app = ApplicationProvider.getApplicationContext<TestApp>()
        app.testAppModule.fakeTrackerDataSource.cycles.add(cycle)
        app.testAppModule.fakeTrackerDataSource.workouts.add(workout)
        app.testAppModule.fakeTrackerDataSource.sets.add(set)

        val scenario = launchFragment<ChangeRepRangeDialogFragment>(themeResId = R.style.AppTheme)
        val viewModel = scenario.getActivityViewModel<ChangeRepRangeDialogFragment, EditSetsViewModel> {
            it.viewModelFactory
        }
        viewModel.exerciseSetsMediator.observeForever {}
        viewModel.start(cycle.id, workout.id)
        viewModel.onSetOptionsClicked(0)

        scenario.onFragment { fragment ->
            val dialog = fragment.requireDialog() as AlertDialog
            dialog.findViewById<EditText>(R.id.minRepsTextBox).setText("4")
            dialog.findViewById<EditText>(R.id.maxRepsTextBox).setText("6")
            dialog.getButton(AlertDialog.BUTTON_POSITIVE).performClick()
        }
        shadowOf(android.os.Looper.getMainLooper()).idle()

        val updated = app.testAppModule.fakeTrackerDataSource.sets.first { it.id == set.id }
        assertThat(updated.lowerReps).isEqualTo(4)
        assertThat(updated.higherReps).isEqualTo(6)
    }

    @Test
    fun `dialog does not crash when no set is selected`() {
        val scenario = launchFragment<ChangeRepRangeDialogFragment>(themeResId = R.style.AppTheme)

        scenario.onFragment { fragment ->
            assertThat(fragment.requireDialog().isShowing).isTrue()
        }
    }
}
