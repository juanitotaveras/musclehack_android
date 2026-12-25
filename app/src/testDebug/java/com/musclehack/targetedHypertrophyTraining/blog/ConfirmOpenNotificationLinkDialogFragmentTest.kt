package com.musclehack.targetedHypertrophyTraining.blog

import android.app.AlertDialog
import androidx.fragment.app.testing.launchFragment
import androidx.preference.PreferenceManager
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.google.common.truth.Truth.assertThat
import com.musclehack.targetedHypertrophyTraining.R
import com.musclehack.targetedHypertrophyTraining.TestApp
import com.musclehack.targetedHypertrophyTraining.getActivityViewModel
import com.musclehack.targetedHypertrophyTraining.getOrAwaitValue
import com.musclehack.targetedHypertrophyTraining.utilities.EXTRA_BLOG_LINK
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config

@RunWith(AndroidJUnit4::class)
@Config(application = TestApp::class)
class ConfirmOpenNotificationLinkDialogFragmentTest {

    @Test
    fun `confirming with a pending link emits open link event`() {
        val context = ApplicationProvider.getApplicationContext<TestApp>()
        PreferenceManager.getDefaultSharedPreferences(context).edit()
            .putString(EXTRA_BLOG_LINK, "https://example.com").commit()

        val scenario = launchFragment<ConfirmOpenNotificationLinkDialogFragment>(
            themeResId = R.style.AppTheme
        )
        // Prime the ViewModel exactly as BlogFragment would before showing this dialog.
        val viewModel = scenario.getActivityViewModel<ConfirmOpenNotificationLinkDialogFragment, BlogViewModel> {
            it.viewModelFactory
        }
        viewModel.notificationDialogHasBeenShown()

        scenario.onFragment { fragment ->
            val dialog = fragment.requireDialog() as AlertDialog
            dialog.getButton(AlertDialog.BUTTON_POSITIVE).performClick()
        }
        shadowOf(android.os.Looper.getMainLooper()).idle()

        assertThat(viewModel.openNotificationLinkEvent.getOrAwaitValue().peekContent())
            .isEqualTo("https://example.com")
    }

    @Test
    fun `cancelling clears pending link without emitting open event`() {
        val scenario = launchFragment<ConfirmOpenNotificationLinkDialogFragment>(
            themeResId = R.style.AppTheme
        )
        val viewModel = scenario.getActivityViewModel<ConfirmOpenNotificationLinkDialogFragment, BlogViewModel> {
            it.viewModelFactory
        }

        scenario.onFragment { fragment ->
            val dialog = fragment.requireDialog() as AlertDialog
            dialog.getButton(AlertDialog.BUTTON_NEGATIVE).performClick()
        }
        shadowOf(android.os.Looper.getMainLooper()).idle()

        assertThat(viewModel.openNotificationLinkEvent.value).isNull()
    }
}
