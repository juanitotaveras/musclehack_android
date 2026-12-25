package com.musclehack.targetedHypertrophyTraining.workoutTracker.workouts

import androidx.recyclerview.widget.RecyclerView
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.google.common.truth.Truth.assertThat
import com.musclehack.targetedHypertrophyTraining.R
import com.musclehack.targetedHypertrophyTraining.TestApp
import com.musclehack.targetedHypertrophyTraining.launchFragmentInAppCompatActivity
import com.musclehack.targetedHypertrophyTraining.testFragment
import com.musclehack.targetedHypertrophyTraining.workoutTracker.entities.Cycle
import com.musclehack.targetedHypertrophyTraining.workoutTracker.entities.Workout
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import org.robolectric.fakes.RoboMenuItem

@RunWith(AndroidJUnit4::class)
@Config(application = TestApp::class)
class TrackerWorkoutsFragmentTest {

    private val cycle = Cycle.createDefault("Cycle", 8).copy(id = 1L)
    private val workoutA = Workout.createDefault("Day 1", 1, 0).copy(id = 10L, cycleId = 1L)
    private val workoutB = Workout.createDefault("Day 2", 1, 1).copy(id = 11L, cycleId = 1L)

    @Test
    fun `fragment loads workouts for the given cycle into the recycler view`() {
        val app = ApplicationProvider.getApplicationContext<TestApp>()
        app.testAppModule.fakeTrackerDataSource.cycles.add(cycle)
        app.testAppModule.fakeTrackerDataSource.workouts.add(workoutA)
        app.testAppModule.fakeTrackerDataSource.workouts.add(workoutB)

        val activity = launchFragmentInAppCompatActivity(
            fragmentArgs = TrackerWorkoutsFragmentArgs(cycleId = cycle.id).toBundle()
        ) { TrackerWorkoutsFragment() }
        shadowOf(android.os.Looper.getMainLooper()).idle()

        val fragment = activity.testFragment<TrackerWorkoutsFragment>()
        val recyclerView = fragment.requireView().findViewById<RecyclerView>(R.id.tracker_workouts_list)
        assertThat(recyclerView.adapter).isInstanceOf(WorkoutsAdapter2::class.java)
        assertThat(recyclerView.adapter!!.itemCount).isEqualTo(2)
    }

    @Test
    fun `sort menu items do not crash`() {
        val app = ApplicationProvider.getApplicationContext<TestApp>()
        app.testAppModule.fakeTrackerDataSource.cycles.add(cycle)
        app.testAppModule.fakeTrackerDataSource.workouts.add(workoutA)

        val activity = launchFragmentInAppCompatActivity(
            fragmentArgs = TrackerWorkoutsFragmentArgs(cycleId = cycle.id).toBundle()
        ) { TrackerWorkoutsFragment() }
        shadowOf(android.os.Looper.getMainLooper()).idle()

        val fragment = activity.testFragment<TrackerWorkoutsFragment>()
        fragment.onOptionsItemSelected(RoboMenuItem(R.id.sortWorkoutsIcon))
        fragment.onOptionsItemSelected(RoboMenuItem(R.id.confirmSort))
        // No crash is the behavior under test.
    }
}
