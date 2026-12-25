package com.musclehack.targetedHypertrophyTraining.workoutTracker.training

import android.app.AlertDialog
import androidx.fragment.app.testing.launchFragment
import com.google.common.truth.Truth.assertThat
import com.musclehack.targetedHypertrophyTraining.R
import com.musclehack.targetedHypertrophyTraining.TestApp
import com.musclehack.targetedHypertrophyTraining.getActivityViewModel
import com.musclehack.targetedHypertrophyTraining.getOrAwaitValue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Shadows.shadowOf
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.robolectric.annotation.Config

@RunWith(AndroidJUnit4::class)
@Config(application = TestApp::class)
class ChooseSubstitutionTypeDialogFragmentTest {

    @Test
    fun `confirming with default selection emits single day substitution type`() {
        val scenario = launchFragment<ChooseSubstitutionTypeDialogFragment>(themeResId = R.style.AppTheme)
        val viewModel = scenario.getActivityViewModel<ChooseSubstitutionTypeDialogFragment, TrainingViewModel> {
            it.viewModelFactory
        }

        scenario.onFragment { fragment ->
            val dialog = fragment.requireDialog() as AlertDialog
            dialog.getButton(AlertDialog.BUTTON_POSITIVE).performClick()
        }
        shadowOf(android.os.Looper.getMainLooper()).idle()

        assertThat(viewModel.exerciseSubTypeSelectedEvent.getOrAwaitValue().peekContent())
            .isEqualTo(ExerciseSubstitutionType.SINGLE_DAY)
    }

    @Test
    fun `selecting entire cycle radio emits entire cycle substitution type`() {
        val scenario = launchFragment<ChooseSubstitutionTypeDialogFragment>(themeResId = R.style.AppTheme)
        val viewModel = scenario.getActivityViewModel<ChooseSubstitutionTypeDialogFragment, TrainingViewModel> {
            it.viewModelFactory
        }

        scenario.onFragment { fragment ->
            val dialog = fragment.requireDialog() as AlertDialog
            dialog.findViewById<android.widget.RadioButton>(R.id.radioChangeForEntireCycle)
                .isChecked = true
            dialog.getButton(AlertDialog.BUTTON_POSITIVE).performClick()
        }
        shadowOf(android.os.Looper.getMainLooper()).idle()

        assertThat(viewModel.exerciseSubTypeSelectedEvent.getOrAwaitValue().peekContent())
            .isEqualTo(ExerciseSubstitutionType.ENTIRE_CYCLE)
    }
}
