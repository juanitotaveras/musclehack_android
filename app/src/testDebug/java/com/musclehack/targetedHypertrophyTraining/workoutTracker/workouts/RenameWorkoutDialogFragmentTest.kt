package com.musclehack.targetedHypertrophyTraining.workoutTracker.workouts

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
import com.musclehack.targetedHypertrophyTraining.workoutTracker.entities.Workout
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config

@RunWith(AndroidJUnit4::class)
@Config(application = TestApp::class)
class RenameWorkoutDialogFragmentTest {

    private val cycle = Cycle.createDefault("Cycle", 8).copy(id = 1L)
    private val workout = Workout.createDefault("Day 1", 1, 0).copy(id = 10L, cycleId = 1L)

    @Test
    fun `confirming rename updates the currently selected workout`() {
        val app = ApplicationProvider.getApplicationContext<TestApp>()
        app.testAppModule.fakeTrackerDataSource.cycles.add(cycle)
        app.testAppModule.fakeTrackerDataSource.workouts.add(workout)

        val scenario = launchFragment<RenameWorkoutDialogFragment>(themeResId = R.style.AppTheme)
        val viewModel = scenario.getActivityViewModel<RenameWorkoutDialogFragment, TrackerWorkoutsViewModel> {
            it.viewModelFactory
        }
        viewModel.workouts.observeForever {}
        viewModel.start(cycle.id)
        viewModel.onWorkoutOptionsClicked(0)

        scenario.onFragment { fragment ->
            val dialog = fragment.requireDialog() as AlertDialog
            dialog.findViewById<EditText>(R.id.renameCycleEditText).setText("Renamed Day")
            dialog.getButton(AlertDialog.BUTTON_POSITIVE).performClick()
        }
        shadowOf(android.os.Looper.getMainLooper()).idle()

        assertThat(app.testAppModule.fakeTrackerDataSource.workouts.first { it.id == workout.id }.name)
            .isEqualTo("Renamed Day")
    }
}
