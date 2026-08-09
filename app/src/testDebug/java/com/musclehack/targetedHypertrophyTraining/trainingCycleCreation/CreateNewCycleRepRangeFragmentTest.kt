package com.musclehack.targetedHypertrophyTraining.trainingCycleCreation

import android.widget.RadioButton
import androidx.fragment.app.testing.launchFragmentInContainer
import androidx.navigation.Navigation
import androidx.navigation.testing.TestNavHostController
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.google.common.truth.Truth.assertThat
import com.musclehack.targetedHypertrophyTraining.R
import com.musclehack.targetedHypertrophyTraining.TestApp
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import org.robolectric.fakes.RoboMenuItem

@RunWith(AndroidJUnit4::class)
@Config(application = TestApp::class)
class CreateNewCycleRepRangeFragmentTest {

    @Test
    fun `fragment loads with the 8 to 12 rep range checked by default`() {
        val scenario =
            launchFragmentInContainer<CreateNewCycleRepRangeFragment>(themeResId = R.style.AppTheme)

        scenario.onFragment { fragment ->
            val radio8To12 = fragment.requireView().findViewById<RadioButton>(R.id.radio_8_to_12_reps)
            assertThat(radio8To12.isChecked).isTrue()
        }
    }

    @Test
    fun `next navigates to the duration screen`() {
        val scenario =
            launchFragmentInContainer<CreateNewCycleRepRangeFragment>(themeResId = R.style.AppTheme)
        val navController = TestNavHostController(ApplicationProvider.getApplicationContext())

        scenario.onFragment { fragment ->
            navController.setGraph(R.navigation.tracker_nav_graph)
            navController.setCurrentDestination(R.id.createNewCycleRepRangeFragment)
            Navigation.setViewNavController(fragment.requireView(), navController)
            fragment.onOptionsItemSelected(RoboMenuItem(R.id.createNewCycleNext))
        }
        shadowOf(android.os.Looper.getMainLooper()).idle()

        assertThat(navController.currentDestination?.id).isEqualTo(R.id.createNewCycleDurationFragment)
    }
}
