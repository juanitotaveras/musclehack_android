package com.musclehack.targetedHypertrophyTraining.databackup

import android.widget.Button
import androidx.fragment.app.testing.launchFragmentInContainer
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.google.common.truth.Truth.assertThat
import com.musclehack.targetedHypertrophyTraining.R
import com.musclehack.targetedHypertrophyTraining.TestApp
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config

@RunWith(AndroidJUnit4::class)
@Config(application = TestApp::class)
class BackupFragmentTest {

    @Test
    fun `fragment loads with backup and restore buttons wired`() {
        val scenario = launchFragmentInContainer<BackupFragment>(themeResId = R.style.AppTheme)

        scenario.onFragment { fragment ->
            val backupButton = fragment.requireView().findViewById<Button>(R.id.btn_backup)
            val restoreButton = fragment.requireView().findViewById<Button>(R.id.btn_restore)
            assertThat(backupButton.hasOnClickListeners()).isTrue()
            assertThat(restoreButton.hasOnClickListeners()).isTrue()

            // Exercise the click handlers; they launch system document pickers via
            // ActivityResultContracts, which Robolectric handles without a real picker UI.
            backupButton.performClick()
            restoreButton.performClick()
        }
    }
}
