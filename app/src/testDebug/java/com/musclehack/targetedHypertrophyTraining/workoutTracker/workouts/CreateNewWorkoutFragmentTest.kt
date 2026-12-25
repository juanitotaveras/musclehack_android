package com.musclehack.targetedHypertrophyTraining.workoutTracker.workouts

import android.widget.EditText
import androidx.fragment.app.testing.launchFragmentInContainer
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.google.common.truth.Truth.assertThat
import com.musclehack.targetedHypertrophyTraining.R
import com.musclehack.targetedHypertrophyTraining.TestApp
import com.musclehack.targetedHypertrophyTraining.getActivityViewModel
import com.musclehack.targetedHypertrophyTraining.workoutTracker.entities.Cycle
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import org.robolectric.fakes.RoboMenuItem

@RunWith(AndroidJUnit4::class)
@Config(application = TestApp::class)
class CreateNewWorkoutFragmentTest {

    private val cycle = Cycle.createDefault("Cycle", 8).copy(id = 1L)

    @Test
    fun `selecting create menu item adds a new workout`() {
        val app = ApplicationProvider.getApplicationContext<TestApp>()
        app.testAppModule.fakeTrackerDataSource.cycles.add(cycle)

        val scenario = launchFragmentInContainer<CreateNewWorkoutFragment>(themeResId = R.style.AppTheme)
        val viewModel = scenario.getActivityViewModel<CreateNewWorkoutFragment, TrackerWorkoutsViewModel> {
            it.viewModelFactory
        }
        viewModel.workouts.observeForever {}
        viewModel.start(cycle.id)

        scenario.onFragment { fragment ->
            fragment.requireView().findViewById<EditText>(R.id.workout_name_txt).setText("New Day")
            fragment.requireView().findViewById<EditText>(R.id.workout_repeats_txt).setText("2")
            fragment.onOptionsItemSelected(RoboMenuItem(R.id.create_workout))
        }
        shadowOf(android.os.Looper.getMainLooper()).idle()

        val added = app.testAppModule.fakeTrackerDataSource.workouts.first { it.name == "New Day" }
        assertThat(added.cycleId).isEqualTo(cycle.id)
        assertThat(added.repeats).isEqualTo(2)
    }
}
