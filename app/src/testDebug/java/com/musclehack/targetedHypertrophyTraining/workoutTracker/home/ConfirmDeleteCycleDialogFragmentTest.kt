package com.musclehack.targetedHypertrophyTraining.workoutTracker.home

import android.app.AlertDialog
import androidx.fragment.app.testing.launchFragment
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

@RunWith(AndroidJUnit4::class)
@Config(application = TestApp::class)
class ConfirmDeleteCycleDialogFragmentTest {

    private val cycle = Cycle.createDefault("Cycle A", 8).copy(id = 1L)

    @Test
    fun `confirming delete removes the selected cycle`() {
        val app = ApplicationProvider.getApplicationContext<TestApp>()
        app.testAppModule.fakeTrackerDataSource.cycles.add(cycle)
        app.testAppModule.fakeTrackerDataSource.notifyCyclesChanged()

        val scenario = launchFragment<ConfirmDeleteCycleDialogFragment>(themeResId = R.style.AppTheme)
        val viewModel = scenario.getActivityViewModel<ConfirmDeleteCycleDialogFragment, TrackerHomeViewModel> {
            it.viewModelFactory
        }
        viewModel.onCycleOptionsButtonClicked(0)

        scenario.onFragment { fragment ->
            val dialog = fragment.requireDialog() as AlertDialog
            dialog.getButton(AlertDialog.BUTTON_POSITIVE).performClick()
        }
        shadowOf(android.os.Looper.getMainLooper()).idle()

        assertThat(app.testAppModule.fakeTrackerDataSource.cycles).isEmpty()
    }
}
