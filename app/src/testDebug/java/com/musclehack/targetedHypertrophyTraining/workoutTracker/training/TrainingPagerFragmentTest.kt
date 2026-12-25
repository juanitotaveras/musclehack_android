package com.musclehack.targetedHypertrophyTraining.workoutTracker.training

import androidx.fragment.app.testing.launchFragmentInContainer
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.viewpager2.widget.ViewPager2
import com.google.common.truth.Truth.assertThat
import com.musclehack.targetedHypertrophyTraining.R
import com.musclehack.targetedHypertrophyTraining.TestApp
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
class TrainingPagerFragmentTest {

    private val cycle = Cycle.createDefault("Cycle", 8).copy(id = 1L)
    private val workout = Workout.createDefault("Day 1", 1, 0).copy(id = 10L, cycleId = 1L)
    private val set = ExerciseSet.createDefault("Squats", 8, 12, 90)
        .copy(id = 100L, cycleId = 1L, workoutId = 10L)

    @Test
    fun `fragment loads training data and sets up the view pager`() {
        val app = ApplicationProvider.getApplicationContext<TestApp>()
        app.testAppModule.fakeTrackerDataSource.cycles.add(cycle)
        app.testAppModule.fakeTrackerDataSource.workouts.add(workout)
        app.testAppModule.fakeTrackerDataSource.sets.add(set)

        val scenario = launchFragmentInContainer(
            fragmentArgs = TrainingPagerFragmentArgs(cycleId = cycle.id, workoutId = workout.id).toBundle(),
            themeResId = R.style.AppTheme
        ) { TrainingPagerFragment() }
        shadowOf(android.os.Looper.getMainLooper()).idle()

        scenario.onFragment { fragment ->
            val pager = fragment.requireView().findViewById<ViewPager2>(R.id.trainingPager)
            assertThat(pager.adapter).isInstanceOf(TrainingPagerAdapter::class.java)
            assertThat(pager.adapter!!.itemCount).isEqualTo(cycle.numWeeks)
        }
    }

    @Test
    fun `skipDay menu item skips immediately when warning already dismissed`() {
        val app = ApplicationProvider.getApplicationContext<TestApp>()
        app.testAppModule.fakeTrackerDataSource.cycles.add(cycle)
        app.testAppModule.fakeTrackerDataSource.workouts.add(workout)
        app.testAppModule.fakeTrackerDataSource.sets.add(set)
        androidx.preference.PreferenceManager.getDefaultSharedPreferences(app).edit()
            .putBoolean(
                com.musclehack.targetedHypertrophyTraining.utilities.PREF_SHOW_SKIP_DAY_WARNING,
                false
            ).commit()

        val scenario = launchFragmentInContainer(
            fragmentArgs = TrainingPagerFragmentArgs(cycleId = cycle.id, workoutId = workout.id).toBundle(),
            themeResId = R.style.AppTheme
        ) { TrainingPagerFragment() }
        shadowOf(android.os.Looper.getMainLooper()).idle()

        scenario.onFragment { fragment ->
            fragment.onOptionsItemSelected(RoboMenuItem(R.id.skipDay))
        }
        shadowOf(android.os.Looper.getMainLooper()).idle()

        assertThat(app.testAppModule.fakeTrackerDataSource.logs.any { it.setId == set.id && it.skip })
            .isTrue()
    }
}
