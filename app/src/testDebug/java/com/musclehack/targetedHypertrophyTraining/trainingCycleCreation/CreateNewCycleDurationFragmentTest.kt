package com.musclehack.targetedHypertrophyTraining.trainingCycleCreation

import android.widget.EditText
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
class CreateNewCycleDurationFragmentTest {

    @Test
    fun `fragment loads the duration input form`() {
        val scenario =
            launchFragmentInContainer<CreateNewCycleDurationFragment>(themeResId = R.style.AppTheme)

        scenario.onFragment { fragment ->
            val durationBox =
                fragment.requireView().findViewById<EditText>(R.id.cycleDurationTextBox)
            assertThat(durationBox).isNotNull()
        }
    }

    @Test
    fun `next with a duration entered navigates to the name screen`() {
        val scenario =
            launchFragmentInContainer<CreateNewCycleDurationFragment>(themeResId = R.style.AppTheme)
        val navController = TestNavHostController(ApplicationProvider.getApplicationContext())

        scenario.onFragment { fragment ->
            navController.setGraph(R.navigation.tracker_nav_graph)
            navController.setCurrentDestination(R.id.createNewCycleDurationFragment)
            Navigation.setViewNavController(fragment.requireView(), navController)
            fragment.requireView().findViewById<EditText>(R.id.cycleDurationTextBox).setText("10")
            fragment.onOptionsItemSelected(RoboMenuItem(R.id.createNewCycleNext))
        }
        shadowOf(android.os.Looper.getMainLooper()).idle()

        assertThat(navController.currentDestination?.id).isEqualTo(R.id.createNewCycleNameFragment)
    }
}
