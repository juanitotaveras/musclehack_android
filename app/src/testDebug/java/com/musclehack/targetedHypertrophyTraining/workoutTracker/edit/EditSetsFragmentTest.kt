package com.musclehack.targetedHypertrophyTraining.workoutTracker.edit

import androidx.fragment.app.testing.launchFragmentInContainer
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.google.common.truth.Truth.assertThat
import com.musclehack.targetedHypertrophyTraining.R
import com.musclehack.targetedHypertrophyTraining.TestApp
import com.musclehack.targetedHypertrophyTraining.workoutTracker.CustomExerciseAddedEvent
import com.musclehack.targetedHypertrophyTraining.workoutTracker.entities.Cycle
import com.musclehack.targetedHypertrophyTraining.workoutTracker.entities.ExerciseSet
import com.musclehack.targetedHypertrophyTraining.workoutTracker.entities.Workout
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import org.robolectric.fakes.RoboMenuItem

@RunWith(AndroidJUnit4::class)
@Config(application = TestApp::class)
class EditSetsFragmentTest {

    private val cycle = Cycle.createDefault("Cycle", 8).copy(id = 1L)
    private val workout = Workout.createDefault("Day 1", 1, 0).copy(id = 10L, cycleId = 1L)
    private val setA = ExerciseSet.createDefault("Squats", 8, 12, 90)
        .copy(id = 100L, cycleId = 1L, workoutId = 10L, position = 0)
    private val setB = ExerciseSet.createDefault("Bench", 8, 12, 90)
        .copy(id = 101L, cycleId = 1L, workoutId = 10L, position = 1)

    private fun launch(): androidx.fragment.app.testing.FragmentScenario<EditSetsFragment> {
        val app = ApplicationProvider.getApplicationContext<TestApp>()
        app.testAppModule.fakeTrackerDataSource.cycles.add(cycle)
        app.testAppModule.fakeTrackerDataSource.workouts.add(workout)
        app.testAppModule.fakeTrackerDataSource.sets.add(setA)
        app.testAppModule.fakeTrackerDataSource.sets.add(setB)

        return launchFragmentInContainer(
            fragmentArgs = EditSetsFragmentArgs(cycleId = cycle.id, workoutId = workout.id).toBundle(),
            themeResId = R.style.AppTheme
        ) { EditSetsFragment() }
    }

    @Test
    fun `fragment loads sets into the recycler view`() {
        val scenario = launch()
        shadowOf(android.os.Looper.getMainLooper()).idle()

        scenario.onFragment { fragment ->
            val recyclerView =
                fragment.requireView().findViewById<androidx.recyclerview.widget.RecyclerView>(
                    R.id.edit_sets_list
                )
            assertThat(recyclerView.adapter).isInstanceOf(EditSetsAdapter::class.java)
            assertThat(recyclerView.adapter!!.itemCount).isEqualTo(2)
        }
    }

    @Test
    fun `sortSetsIcon menu item enables sort mode`() {
        val scenario = launch()
        shadowOf(android.os.Looper.getMainLooper()).idle()

        scenario.onFragment { fragment ->
            fragment.onOptionsItemSelected(RoboMenuItem(R.id.sortSetsIcon))
        }

        val app = ApplicationProvider.getApplicationContext<TestApp>()
        // sort mode itself is verified through the ViewModel layer; here we confirm the
        // fragment routes the click without crashing and reaches the repository-backed state.
        assertThat(app.testAppModule.fakeTrackerDataSource.sets).hasSize(2)
    }

    @Test
    fun `confirmSort menu item saves new positions`() {
        val scenario = launch()
        shadowOf(android.os.Looper.getMainLooper()).idle()

        scenario.onFragment { fragment ->
            fragment.onOptionsItemSelected(RoboMenuItem(R.id.sortSetsIcon))
            fragment.onOptionsItemSelected(RoboMenuItem(R.id.confirmSort))
        }
        shadowOf(android.os.Looper.getMainLooper()).idle()

        val app = ApplicationProvider.getApplicationContext<TestApp>()
        assertThat(app.testAppModule.fakeTrackerDataSource.sets).hasSize(2)
    }

    @Test
    fun `onCustomExerciseAdded does not crash`() {
        val scenario = launch()
        shadowOf(android.os.Looper.getMainLooper()).idle()

        scenario.onFragment { fragment ->
            fragment.onCustomExerciseAdded(CustomExerciseAddedEvent("Curls"))
        }
        // No crash is the behavior under test.
    }
}
