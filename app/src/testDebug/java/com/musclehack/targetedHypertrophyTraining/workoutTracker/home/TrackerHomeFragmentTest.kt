package com.musclehack.targetedHypertrophyTraining.workoutTracker.home

import androidx.fragment.app.testing.launchFragmentInContainer
import androidx.recyclerview.widget.RecyclerView
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.google.common.truth.Truth.assertThat
import com.musclehack.targetedHypertrophyTraining.R
import com.musclehack.targetedHypertrophyTraining.TestApp
import com.musclehack.targetedHypertrophyTraining.workoutTracker.entities.Cycle
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import org.robolectric.fakes.RoboMenuItem

@RunWith(AndroidJUnit4::class)
@Config(application = TestApp::class)
class TrackerHomeFragmentTest {

    @Test
    fun `fragment loads cycles into the recycler view`() {
        val app = ApplicationProvider.getApplicationContext<TestApp>()
        app.testAppModule.fakeTrackerDataSource.cycles.add(Cycle.createDefault("Cycle A", 8).copy(id = 1L))
        app.testAppModule.fakeTrackerDataSource.cycles.add(Cycle.createDefault("Cycle B", 10).copy(id = 2L))
        app.testAppModule.fakeTrackerDataSource.notifyCyclesChanged()

        val scenario = launchFragmentInContainer<TrackerHomeFragment>(themeResId = R.style.AppTheme)
        shadowOf(android.os.Looper.getMainLooper()).idle()

        scenario.onFragment { fragment ->
            val recyclerView = fragment.requireView()
                .findViewById<RecyclerView>(R.id.cycle_tracker_home_list)
            assertThat(recyclerView.adapter).isInstanceOf(CyclesAdapter2::class.java)
            assertThat(recyclerView.adapter!!.itemCount).isEqualTo(2)
        }
    }

    @Test
    fun `reorderCycles menu item does not crash without an AppCompatActivity host`() {
        val scenario = launchFragmentInContainer<TrackerHomeFragment>(themeResId = R.style.AppTheme)

        scenario.onFragment { fragment ->
            fragment.onOptionsItemSelected(RoboMenuItem(R.id.reorderCycles))
        }
        // No crash is the behavior under test.
    }
}
