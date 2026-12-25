package com.musclehack.targetedHypertrophyTraining.trainingCycleCreation

import android.app.Activity
import android.widget.EditText
import androidx.fragment.app.testing.launchFragmentInContainer
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.google.common.truth.Truth.assertThat
import com.musclehack.targetedHypertrophyTraining.MainActivity
import com.musclehack.targetedHypertrophyTraining.R
import com.musclehack.targetedHypertrophyTraining.TestApp
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import org.robolectric.fakes.RoboMenuItem

// Matches the private CREATE_REQUEST constant in CreateNewCycleNameFragment.kt.
private const val CREATE_REQUEST = 1337

@RunWith(AndroidJUnit4::class)
@Config(application = TestApp::class)
class CreateNewCycleNameFragmentTest {

    @Test
    fun `fragment loads the name input form`() {
        val scenario =
            launchFragmentInContainer<CreateNewCycleNameFragment>(themeResId = R.style.AppTheme)

        scenario.onFragment { fragment ->
            val nameBox = fragment.requireView().findViewById<EditText>(R.id.cycleNameTextBox)
            assertThat(nameBox).isNotNull()
        }
    }

    @Test
    fun `create button starts CreatingCycleActivity for result`() {
        val scenario =
            launchFragmentInContainer<CreateNewCycleNameFragment>(themeResId = R.style.AppTheme)

        scenario.onFragment { fragment ->
            fragment.requireView().findViewById<EditText>(R.id.cycleNameTextBox).setText("My Cycle")
            fragment.onOptionsItemSelected(RoboMenuItem(R.id.createCycleButton))

            val shadowActivity = shadowOf(fragment.requireActivity())
            val started = shadowActivity.nextStartedActivityForResult
            assertThat(started).isNotNull()
            assertThat(started.intent.component?.className)
                .isEqualTo(CreatingCycleActivity::class.java.name)
        }
    }

    @Test
    fun `successful result launches MainActivity`() {
        val scenario =
            launchFragmentInContainer<CreateNewCycleNameFragment>(themeResId = R.style.AppTheme)

        scenario.onFragment { fragment ->
            fragment.onActivityResult(CREATE_REQUEST, Activity.RESULT_OK, null)

            val shadowActivity = shadowOf(fragment.requireActivity())
            val started = shadowActivity.nextStartedActivity
            assertThat(started).isNotNull()
            assertThat(started.component?.className).isEqualTo(MainActivity::class.java.name)
        }
    }
}
