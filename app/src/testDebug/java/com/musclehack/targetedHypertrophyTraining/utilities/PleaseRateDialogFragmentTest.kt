package com.musclehack.targetedHypertrophyTraining.utilities

import android.app.AlertDialog
import androidx.fragment.app.testing.launchFragment
import androidx.preference.PreferenceManager
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.google.common.truth.Truth.assertThat
import com.musclehack.targetedHypertrophyTraining.R
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Shadows.shadowOf

@RunWith(AndroidJUnit4::class)
class PleaseRateDialogFragmentTest {

    private lateinit var sharedPreferences: android.content.SharedPreferences

    @Before
    fun setUp() {
        sharedPreferences =
            PreferenceManager.getDefaultSharedPreferences(ApplicationProvider.getApplicationContext())
        sharedPreferences.edit().clear().commit()
    }

    @Test
    fun `tapping will-rate marks the user as rated`() {
        val scenario = launchFragment<PleaseRateDialogFragment>(themeResId = R.style.AppTheme)

        scenario.onFragment { fragment ->
            val dialog = fragment.requireDialog() as AlertDialog
            dialog.getButton(AlertDialog.BUTTON_POSITIVE).performClick()
        }
        shadowOf(android.os.Looper.getMainLooper()).idle()

        assertThat(sharedPreferences.getBoolean(PREF_USER_RATED, false)).isTrue()
    }

    @Test
    fun `tapping rate-later resets the ask counter`() {
        sharedPreferences.edit().putInt(PREF_STARTS_SINCE_ASK_RATE, 5).commit()
        val scenario = launchFragment<PleaseRateDialogFragment>(themeResId = R.style.AppTheme)

        scenario.onFragment { fragment ->
            val dialog = fragment.requireDialog() as AlertDialog
            dialog.getButton(AlertDialog.BUTTON_NEUTRAL).performClick()
        }
        shadowOf(android.os.Looper.getMainLooper()).idle()

        assertThat(sharedPreferences.getInt(PREF_STARTS_SINCE_ASK_RATE, -1)).isEqualTo(0)
    }

    @Test
    fun `tapping dont-ask-again marks the user as rated`() {
        val scenario = launchFragment<PleaseRateDialogFragment>(themeResId = R.style.AppTheme)

        scenario.onFragment { fragment ->
            val dialog = fragment.requireDialog() as AlertDialog
            dialog.getButton(AlertDialog.BUTTON_NEGATIVE).performClick()
        }
        shadowOf(android.os.Looper.getMainLooper()).idle()

        assertThat(sharedPreferences.getBoolean(PREF_USER_RATED, false)).isTrue()
    }
}
