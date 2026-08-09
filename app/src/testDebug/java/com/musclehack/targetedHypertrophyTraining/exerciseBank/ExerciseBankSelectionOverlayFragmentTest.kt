package com.musclehack.targetedHypertrophyTraining.exerciseBank

import android.widget.ExpandableListView
import androidx.core.os.bundleOf
import androidx.fragment.app.testing.launchFragmentInContainer
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.google.common.truth.Truth.assertThat
import com.musclehack.targetedHypertrophyTraining.R
import com.musclehack.targetedHypertrophyTraining.TestApp
import com.musclehack.targetedHypertrophyTraining.getActivityViewModel
import com.musclehack.targetedHypertrophyTraining.utilities.KEY_EXERCISE_NAME
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config

@RunWith(AndroidJUnit4::class)
@Config(application = TestApp::class)
class ExerciseBankSelectionOverlayFragmentTest {

    @Test
    fun `fragment loads the default exercise list`() {
        val scenario = launchFragmentInContainer(
            fragmentArgs = bundleOf(KEY_EXERCISE_NAME to "Squats"),
            themeResId = R.style.AppTheme
        ) { ExerciseBankSelectionOverlayFragment() }
        shadowOf(android.os.Looper.getMainLooper()).idle()

        scenario.onFragment { fragment ->
            val listView = fragment.requireView()
                .findViewById<ExpandableListView>(R.id.expandableListView)
            assertThat(listView.expandableListAdapter).isInstanceOf(ExpandableListAdapter::class.java)
        }
    }

    @Test
    fun `choosing an exercise finishes the host activity with a result`() {
        val scenario = launchFragmentInContainer(
            fragmentArgs = bundleOf(KEY_EXERCISE_NAME to "Squats"),
            themeResId = R.style.AppTheme
        ) { ExerciseBankSelectionOverlayFragment() }
        shadowOf(android.os.Looper.getMainLooper()).idle()

        val viewModel =
            scenario.getActivityViewModel<ExerciseBankSelectionOverlayFragment, ExerciseBankSelectionViewModel> {
                it.viewModelFactory
            }
        viewModel.onExerciseClicked(0, 0)
        shadowOf(android.os.Looper.getMainLooper()).idle()

        scenario.onFragment { fragment ->
            assertThat(fragment.requireActivity().isFinishing).isTrue()
        }
    }
}
