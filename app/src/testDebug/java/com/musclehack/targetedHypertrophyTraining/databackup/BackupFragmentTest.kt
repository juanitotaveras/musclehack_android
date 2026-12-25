package com.musclehack.targetedHypertrophyTraining.databackup

import android.net.Uri
import android.os.Looper
import android.widget.Button
import androidx.fragment.app.testing.launchFragmentInContainer
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.google.common.truth.Truth.assertThat
import com.musclehack.targetedHypertrophyTraining.R
import com.musclehack.targetedHypertrophyTraining.TestApp
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import org.robolectric.shadows.ShadowToast
import java.io.IOException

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

    @Test
    fun `exportDatabase shows success toast and re-enables buttons on success`() {
        val scenario = launchFragmentInContainer<BackupFragment>(themeResId = R.style.AppTheme)

        scenario.onFragment { fragment ->
            var exportedUri: Uri? = null
            fragment.exportAction = { _, uri -> exportedUri = uri }

            val targetUri = Uri.parse("content://test/backup.zip")
            fragment.exportDatabase(targetUri)
            shadowOf(Looper.getMainLooper()).idle()

            assertThat(exportedUri).isEqualTo(targetUri)
            assertThat(ShadowToast.getTextOfLatestToast()).isEqualTo("Database exported successfully")
            assertThat(fragment.requireView().findViewById<Button>(R.id.btn_backup).isEnabled).isTrue()
            assertThat(fragment.requireView().findViewById<Button>(R.id.btn_restore).isEnabled).isTrue()
        }
    }

    @Test
    fun `exportDatabase shows error toast and re-enables buttons on failure`() {
        val scenario = launchFragmentInContainer<BackupFragment>(themeResId = R.style.AppTheme)

        scenario.onFragment { fragment ->
            fragment.exportAction = { _, _ -> throw IOException("disk full") }

            fragment.exportDatabase(Uri.parse("content://invalid/backup.zip"))
            shadowOf(Looper.getMainLooper()).idle()

            assertThat(ShadowToast.getTextOfLatestToast()).isEqualTo("Failed to export database")
            assertThat(fragment.requireView().findViewById<Button>(R.id.btn_backup).isEnabled).isTrue()
            assertThat(fragment.requireView().findViewById<Button>(R.id.btn_restore).isEnabled).isTrue()
        }
    }

    @Test
    fun `importDatabase shows success toast and re-enables buttons on success`() {
        val scenario = launchFragmentInContainer<BackupFragment>(themeResId = R.style.AppTheme)

        scenario.onFragment { fragment ->
            var importedUri: Uri? = null
            fragment.importAction = { _, uri -> importedUri = uri }

            val targetUri = Uri.parse("content://test/backup.zip")
            fragment.importDatabase(targetUri)
            shadowOf(Looper.getMainLooper()).idle()

            assertThat(importedUri).isEqualTo(targetUri)
            assertThat(ShadowToast.getTextOfLatestToast()).isEqualTo("Database restored successfully")
            assertThat(fragment.requireView().findViewById<Button>(R.id.btn_backup).isEnabled).isTrue()
            assertThat(fragment.requireView().findViewById<Button>(R.id.btn_restore).isEnabled).isTrue()
        }
    }

    @Test
    fun `importDatabase shows error toast and re-enables buttons on failure`() {
        val scenario = launchFragmentInContainer<BackupFragment>(themeResId = R.style.AppTheme)

        scenario.onFragment { fragment ->
            fragment.importAction = { _, _ -> throw IOException("corrupt zip") }

            fragment.importDatabase(Uri.parse("content://invalid/backup.zip"))
            shadowOf(Looper.getMainLooper()).idle()

            assertThat(ShadowToast.getTextOfLatestToast()).isEqualTo("Failed to restore database")
            assertThat(fragment.requireView().findViewById<Button>(R.id.btn_backup).isEnabled).isTrue()
            assertThat(fragment.requireView().findViewById<Button>(R.id.btn_restore).isEnabled).isTrue()
        }
    }
}
