package com.musclehack.targetedHypertrophyTraining.exerciseBank

import androidx.fragment.app.testing.launchFragmentInContainer
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.google.common.truth.Truth.assertThat
import com.musclehack.targetedHypertrophyTraining.R
import com.musclehack.targetedHypertrophyTraining.TestApp
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config

@RunWith(AndroidJUnit4::class)
@Config(application = TestApp::class)
class ExerciseBankMainFragmentTest {

    @Test
    fun `fragment loads the default exercise list`() {
        val scenario = launchFragmentInContainer<ExerciseBankMainFragment>(themeResId = R.style.AppTheme)
        shadowOf(android.os.Looper.getMainLooper()).idle()

        scenario.onFragment { fragment ->
            val listView = fragment.requireView()
                .findViewById<android.widget.ExpandableListView>(R.id.expandableListView)
            assertThat(listView.expandableListAdapter).isInstanceOf(ExpandableListAdapter::class.java)
        }
    }

    @Test
    fun `typing in the search box filters the exercise list`() {
        val scenario = launchFragmentInContainer<ExerciseBankMainFragment>(themeResId = R.style.AppTheme)
        shadowOf(android.os.Looper.getMainLooper()).idle()

        scenario.onFragment { fragment ->
            val searchBox = fragment.requireView()
                .findViewById<android.widget.AutoCompleteTextView>(R.id.autoCompleteBox)
            searchBox.setText("Squat")
        }
        shadowOf(android.os.Looper.getMainLooper()).idle()

        scenario.onFragment { fragment ->
            val fullList = fragment.requireView()
                .findViewById<androidx.recyclerview.widget.RecyclerView>(R.id.exerciseBankFullList)
            assertThat(fullList.visibility).isEqualTo(android.view.View.VISIBLE)
        }
    }
}
