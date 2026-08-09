package com.musclehack.targetedHypertrophyTraining.workoutTracker.edit

import android.widget.EditText
import androidx.fragment.app.testing.launchFragmentInContainer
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
import org.robolectric.fakes.RoboMenuItem

@RunWith(AndroidJUnit4::class)
@Config(application = TestApp::class)
class CreateNewSetFragmentTest {

    private val cycle = Cycle.createDefault("Cycle", 8).copy(id = 1L)
    private val workout = Workout.createDefault("Day 1", 1, 0).copy(id = 10L, cycleId = 1L)

    @Test
    fun `selecting create menu item adds exercise sets with entered values`() {
        val app = ApplicationProvider.getApplicationContext<TestApp>()
        app.testAppModule.fakeTrackerDataSource.cycles.add(cycle)
        app.testAppModule.fakeTrackerDataSource.workouts.add(workout)

        val scenario = launchFragmentInContainer(
            fragmentArgs = CreateNewSetFragmentArgs(position = 0).toBundle(),
            themeResId = R.style.AppTheme
        ) { CreateNewSetFragment() }
        val viewModel = scenario.getActivityViewModel<CreateNewSetFragment, EditSetsViewModel> {
            it.viewModelFactory
        }
        viewModel.start(cycle.id, workout.id)

        scenario.onFragment { fragment ->
            fragment.requireView().findViewById<EditText>(R.id.exerciseNameText).setText("Curls")
            fragment.requireView().findViewById<EditText>(R.id.minRepsText).setText("8")
            fragment.requireView().findViewById<EditText>(R.id.maxRepsText).setText("12")
            fragment.requireView().findViewById<EditText>(R.id.restTimeText).setText("60")
            fragment.requireView().findViewById<EditText>(R.id.numberSetsText).setText("2")

            fragment.onOptionsItemSelected(RoboMenuItem(R.id.createSet))
        }
        shadowOf(android.os.Looper.getMainLooper()).idle()

        val addedSets = app.testAppModule.fakeTrackerDataSource.sets.filter { it.exerciseName == "Curls" }
        assertThat(addedSets).hasSize(2)
        assertThat(addedSets.all { it.lowerReps == 8 && it.higherReps == 12 && it.restTime == 60 }).isTrue()
    }

    @Test
    fun `invalid number of sets does not add any sets`() {
        val app = ApplicationProvider.getApplicationContext<TestApp>()

        val scenario = launchFragmentInContainer(
            fragmentArgs = CreateNewSetFragmentArgs(position = 0).toBundle(),
            themeResId = R.style.AppTheme
        ) { CreateNewSetFragment() }

        scenario.onFragment { fragment ->
            fragment.requireView().findViewById<EditText>(R.id.exerciseNameText).setText("Curls")
            fragment.requireView().findViewById<EditText>(R.id.numberSetsText).setText("99")

            fragment.onOptionsItemSelected(RoboMenuItem(R.id.createSet))
        }
        shadowOf(android.os.Looper.getMainLooper()).idle()

        assertThat(app.testAppModule.fakeTrackerDataSource.sets).isEmpty()
    }
}
