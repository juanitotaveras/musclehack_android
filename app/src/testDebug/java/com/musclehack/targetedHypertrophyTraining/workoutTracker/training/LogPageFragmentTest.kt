package com.musclehack.targetedHypertrophyTraining.workoutTracker.training

import androidx.fragment.app.testing.launchFragmentInContainer
import androidx.recyclerview.widget.RecyclerView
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
class LogPageFragmentTest {

    private val cycle = Cycle.createDefault("Cycle", 8).copy(id = 1L)
    private val workout = Workout.createDefault("Day 1", 1, 0).copy(id = 10L, cycleId = 1L)
    private val setA = ExerciseSet.createDefault("Squats", 8, 12, 90)
        .copy(id = 100L, cycleId = 1L, workoutId = 10L, position = 0)
    private val setB = ExerciseSet.createDefault("Bench", 8, 12, 90)
        .copy(id = 101L, cycleId = 1L, workoutId = 10L, position = 1)

    @Test
    fun `fragment loads log cards for the given day into the recycler view`() {
        val app = ApplicationProvider.getApplicationContext<TestApp>()
        app.testAppModule.fakeTrackerDataSource.cycles.add(cycle)
        app.testAppModule.fakeTrackerDataSource.workouts.add(workout)
        app.testAppModule.fakeTrackerDataSource.sets.add(setA)
        app.testAppModule.fakeTrackerDataSource.sets.add(setB)

        val scenario = launchFragmentInContainer(
            fragmentArgs = LogPageFragment.newInstance(0).arguments,
            themeResId = R.style.AppTheme
        ) { LogPageFragment() }
        val viewModel = scenario.getActivityViewModel<LogPageFragment, TrainingViewModel> {
            it.viewModelFactory
        }
        viewModel.logCardModels.observeForever {}
        viewModel.start(cycle.id, workout.id)
        shadowOf(android.os.Looper.getMainLooper()).idle()

        scenario.onFragment { fragment ->
            val recyclerView = fragment.requireView().findViewById<RecyclerView>(R.id.logsList)
            assertThat(recyclerView.adapter).isInstanceOf(LogsAdapter2::class.java)
            assertThat(recyclerView.adapter!!.itemCount).isEqualTo(2)
        }
    }
}
