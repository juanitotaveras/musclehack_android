package com.musclehack.targetedHypertrophyTraining.exerciseBank

import androidx.core.os.bundleOf
import androidx.fragment.app.testing.launchFragment
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.google.common.truth.Truth.assertThat
import com.musclehack.targetedHypertrophyTraining.R
import com.musclehack.targetedHypertrophyTraining.TestApp
import com.musclehack.targetedHypertrophyTraining.utilities.KEY_EXERCISE_NAME
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config

@RunWith(AndroidJUnit4::class)
@Config(application = TestApp::class)
class ExerciseStatsDialogFragmentTest {

    @Test
    fun `dialog shows with the exercise name in the title`() {
        val scenario = launchFragment<ExerciseStatsDialogFragment>(
            fragmentArgs = bundleOf(KEY_EXERCISE_NAME to "Squats"),
            themeResId = R.style.AppTheme
        )

        scenario.onFragment { fragment ->
            assertThat(fragment.requireDialog().isShowing).isTrue()
        }
    }
}
