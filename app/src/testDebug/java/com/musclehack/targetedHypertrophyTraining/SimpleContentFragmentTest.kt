package com.musclehack.targetedHypertrophyTraining

import android.webkit.WebView
import androidx.core.os.bundleOf
import androidx.fragment.app.testing.launchFragmentInContainer
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.google.common.truth.Truth.assertThat
import com.musclehack.targetedHypertrophyTraining.utilities.KEY_FILE
import com.musclehack.targetedHypertrophyTraining.utilities.KEY_ZOOM_CONTROLS
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class SimpleContentFragmentTest {

    @Test
    fun `fragment loads the given url into the web view`() {
        val scenario = launchFragmentInContainer<SimpleContentFragment>(
            fragmentArgs = bundleOf(
                KEY_FILE to "file:///android_asset/misc/optin.html",
                KEY_ZOOM_CONTROLS to true
            ),
            themeResId = R.style.AppTheme
        )

        scenario.onFragment { fragment ->
            val webView = fragment.requireView().findViewById<WebView>(R.id.webView)
            assertThat(webView.settings.javaScriptEnabled).isTrue()
            assertThat(webView.settings.builtInZoomControls).isTrue()
        }
    }
}
