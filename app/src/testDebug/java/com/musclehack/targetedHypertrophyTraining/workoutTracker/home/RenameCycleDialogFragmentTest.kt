package com.musclehack.targetedHypertrophyTraining.workoutTracker.home

import android.app.AlertDialog
import android.widget.EditText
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
class RenameCycleDialogFragmentTest {

    private val cycle = Cycle.createDefault("Cycle A", 8).copy(id = 1L)

    @Test
    fun `confirming rename updates the selected cycle name`() {
        val app = ApplicationProvider.getApplicationContext<TestApp>()
        app.testAppModule.fakeTrackerDataSource.cycles.add(cycle)
        app.testAppModule.fakeTrackerDataSource.notifyCyclesChanged()

        val scenario = launchFragment<RenameCycleDialogFragment>(themeResId = R.style.AppTheme)
        val viewModel = scenario.getActivityViewModel<RenameCycleDialogFragment, TrackerHomeViewModel> {
            it.viewModelFactory
        }
        viewModel.onCycleOptionsButtonClicked(0)

        scenario.onFragment { fragment ->
            val dialog = fragment.requireDialog() as AlertDialog
            dialog.findViewById<EditText>(R.id.renameCycleEditText).setText("Renamed Cycle")
            dialog.getButton(AlertDialog.BUTTON_POSITIVE).performClick()
        }
        shadowOf(android.os.Looper.getMainLooper()).idle()

        assertThat(app.testAppModule.fakeTrackerDataSource.cycles.first { it.id == cycle.id }.name)
            .isEqualTo("Renamed Cycle")
    }
}
