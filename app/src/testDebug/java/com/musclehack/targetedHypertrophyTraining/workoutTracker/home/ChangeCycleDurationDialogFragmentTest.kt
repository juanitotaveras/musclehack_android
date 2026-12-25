package com.musclehack.targetedHypertrophyTraining.workoutTracker.home

import android.app.AlertDialog
import android.widget.EditText
import androidx.fragment.app.testing.launchFragment
import androidx.lifecycle.Lifecycle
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
class ChangeCycleDurationDialogFragmentTest {

    private val cycle = Cycle.createDefault("Cycle A", 8).copy(id = 1L)

    @Test
    fun `confirming new duration updates the selected cycle`() {
        val app = ApplicationProvider.getApplicationContext<TestApp>()
        app.testAppModule.fakeTrackerDataSource.cycles.add(cycle)
        app.testAppModule.fakeTrackerDataSource.notifyCyclesChanged()

        val scenario = launchFragment<ChangeCycleDurationDialogFragment>(themeResId = R.style.AppTheme)
        val viewModel = scenario.getActivityViewModel<ChangeCycleDurationDialogFragment, TrackerHomeViewModel> {
            it.viewModelFactory
        }
        viewModel.onCycleOptionsButtonClicked(0)

        scenario.onFragment { fragment ->
            val dialog = fragment.requireDialog() as AlertDialog
            dialog.findViewById<EditText>(R.id.numWeeksTextBox).setText("16")
            dialog.getButton(AlertDialog.BUTTON_POSITIVE).performClick()
        }
        shadowOf(android.os.Looper.getMainLooper()).idle()

        assertThat(app.testAppModule.fakeTrackerDataSource.cycles.first { it.id == cycle.id }.numWeeks)
            .isEqualTo(16)
    }

    @Test
    fun `shortening duration shows a warning`() {
        val app = ApplicationProvider.getApplicationContext<TestApp>()
        app.testAppModule.fakeTrackerDataSource.cycles.add(cycle)
        app.testAppModule.fakeTrackerDataSource.notifyCyclesChanged()

        // The dialog reads the selected cycle at creation time (for the warning comparison),
        // so the selection must exist before onCreateDialog runs: launch only up to CREATED,
        // select, then resume to trigger dialog creation with that selection already in place.
        val scenario = launchFragment<ChangeCycleDurationDialogFragment>(
            themeResId = R.style.AppTheme,
            initialState = Lifecycle.State.CREATED
        )
        val viewModel = scenario.getActivityViewModel<ChangeCycleDurationDialogFragment, TrackerHomeViewModel> {
            it.viewModelFactory
        }
        viewModel.onCycleOptionsButtonClicked(0)
        scenario.moveToState(Lifecycle.State.RESUMED)

        scenario.onFragment { fragment ->
            val dialog = fragment.requireDialog() as AlertDialog
            dialog.findViewById<EditText>(R.id.numWeeksTextBox).setText("2")
            val warning = dialog.findViewById<android.widget.TextView>(R.id.enterNumWeeksWarningText)
            assertThat(warning.visibility).isEqualTo(android.view.View.VISIBLE)
        }
    }
}
