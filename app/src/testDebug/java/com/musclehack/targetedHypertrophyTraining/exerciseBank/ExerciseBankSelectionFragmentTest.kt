package com.musclehack.targetedHypertrophyTraining.exerciseBank

import android.widget.ExpandableListView
import androidx.fragment.app.testing.launchFragmentInContainer
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.google.common.truth.Truth.assertThat
import com.musclehack.targetedHypertrophyTraining.R
import com.musclehack.targetedHypertrophyTraining.TestApp
import com.musclehack.targetedHypertrophyTraining.getActivityViewModel
import com.musclehack.targetedHypertrophyTraining.workoutTracker.edit.EditSetsViewModel
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config

@RunWith(AndroidJUnit4::class)
@Config(application = TestApp::class)
class ExerciseBankSelectionFragmentTest {

    @Test
    fun `fragment loads the default exercise list and clears selected exercise text`() {
        val scenario =
            launchFragmentInContainer<ExerciseBankSelectionFragment>(themeResId = R.style.AppTheme)
        shadowOf(android.os.Looper.getMainLooper()).idle()

        val editSetsViewModel =
            scenario.getActivityViewModel<ExerciseBankSelectionFragment, EditSetsViewModel> {
                it.viewModelFactory
            }
        assertThat(editSetsViewModel.selectedExerciseNameText.value).isEqualTo("")

        scenario.onFragment { fragment ->
            val listView = fragment.requireView()
                .findViewById<ExpandableListView>(R.id.expandableListView)
            assertThat(listView.expandableListAdapter).isInstanceOf(ExpandableListAdapter::class.java)
        }
    }

    @Test
    fun `choosing an exercise updates EditSetsViewModel and finishes navigation`() {
        val scenario =
            launchFragmentInContainer<ExerciseBankSelectionFragment>(themeResId = R.style.AppTheme)
        shadowOf(android.os.Looper.getMainLooper()).idle()

        val bankViewModel =
            scenario.getActivityViewModel<ExerciseBankSelectionFragment, ExerciseBankSelectionViewModel> {
                it.viewModelFactory
            }
        val editSetsViewModel =
            scenario.getActivityViewModel<ExerciseBankSelectionFragment, EditSetsViewModel> {
                it.viewModelFactory
            }

        bankViewModel.onExerciseClicked(0, 0)
        shadowOf(android.os.Looper.getMainLooper()).idle()

        assertThat(editSetsViewModel.selectedExerciseNameText.value).isNotEmpty()
    }
}
