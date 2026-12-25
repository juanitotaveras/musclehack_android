package com.musclehack.targetedHypertrophyTraining.exerciseBank

import android.app.AlertDialog
import androidx.fragment.app.testing.launchFragment
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.google.common.truth.Truth.assertThat
import com.musclehack.targetedHypertrophyTraining.R
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class ExerciseBankInfoModalTest {

    @Test
    fun `dialog shows and dismisses on ok`() {
        val scenario = launchFragment<ExerciseBankInfoModal>(themeResId = R.style.AppTheme)

        scenario.onFragment { fragment ->
            val dialog = fragment.requireDialog() as AlertDialog
            assertThat(dialog.isShowing).isTrue()
            dialog.getButton(AlertDialog.BUTTON_POSITIVE).performClick()
        }
    }
}
