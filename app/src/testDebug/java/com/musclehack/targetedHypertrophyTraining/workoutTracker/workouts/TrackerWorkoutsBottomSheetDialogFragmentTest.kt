package com.musclehack.targetedHypertrophyTraining.workoutTracker.workouts

import androidx.fragment.app.testing.launchFragment
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.google.common.truth.Truth.assertThat
import com.musclehack.targetedHypertrophyTraining.R
import com.musclehack.targetedHypertrophyTraining.TestApp
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config

@RunWith(AndroidJUnit4::class)
@Config(application = TestApp::class)
class TrackerWorkoutsBottomSheetDialogFragmentTest {

    @Test
    fun `bottom sheet shows and binds the view model`() {
        val scenario =
            launchFragment<TrackerWorkoutsBottomSheetDialogFragment>(themeResId = R.style.AppTheme)

        scenario.onFragment { fragment ->
            assertThat(fragment.viewModel).isNotNull()
            assertThat(fragment.requireDialog().isShowing).isTrue()
        }
    }

    @Test
    fun `dismiss event from the view model dismisses the sheet`() {
        val scenario =
            launchFragment<TrackerWorkoutsBottomSheetDialogFragment>(themeResId = R.style.AppTheme)

        scenario.onFragment { fragment ->
            val dialog = fragment.requireDialog()
            fragment.viewModel.onDismissBottomSheet()
            assertThat(dialog.isShowing).isFalse()
        }
    }
}
