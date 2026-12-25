package com.musclehack.targetedHypertrophyTraining.trainingCycleCreation

import android.widget.RadioGroup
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
class CreateNewCycleSelectTemplateFragmentTest {

    @Test
    fun `fragment loads the template selection form`() {
        val scenario =
            launchFragmentInContainer<CreateNewCycleSelectTemplateFragment>(themeResId = R.style.AppTheme)

        scenario.onFragment { fragment ->
            val radioGroup = fragment.requireView()
                .findViewById<RadioGroup>(R.id.templateSelectionRadioGroup)
            assertThat(radioGroup).isNotNull()
        }
    }

    @Test
    fun `next with a template selected navigates to rep range`() {
        val scenario =
            launchFragmentInContainer<CreateNewCycleSelectTemplateFragment>(themeResId = R.style.AppTheme)
        val navController = TestNavHostController(ApplicationProvider.getApplicationContext())

        scenario.onFragment { fragment ->
            navController.setGraph(R.navigation.tracker_nav_graph)
            navController.setCurrentDestination(R.id.createNewCycleSelectTemplateFragment)
            Navigation.setViewNavController(fragment.requireView(), navController)
            // threeDayFullBodyRadioButton is checked by default in the layout.
            fragment.onOptionsItemSelected(RoboMenuItem(R.id.createNewCycleNext))
        }
        shadowOf(android.os.Looper.getMainLooper()).idle()

        assertThat(navController.currentDestination?.id).isEqualTo(R.id.createNewCycleRepRangeFragment)
    }

    @Test
    fun `next with blank template selected navigates to duration`() {
        val scenario =
            launchFragmentInContainer<CreateNewCycleSelectTemplateFragment>(themeResId = R.style.AppTheme)
        val navController = TestNavHostController(ApplicationProvider.getApplicationContext())

        scenario.onFragment { fragment ->
            navController.setGraph(R.navigation.tracker_nav_graph)
            navController.setCurrentDestination(R.id.createNewCycleSelectTemplateFragment)
            Navigation.setViewNavController(fragment.requireView(), navController)
            fragment.requireView().findViewById<RadioGroup>(R.id.templateSelectionRadioGroup)
                .check(R.id.blankCycleRadioButton)
            fragment.onOptionsItemSelected(RoboMenuItem(R.id.createNewCycleNext))
        }
        shadowOf(android.os.Looper.getMainLooper()).idle()

        assertThat(navController.currentDestination?.id).isEqualTo(R.id.createNewCycleDurationFragment)
    }
}
