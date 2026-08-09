package com.musclehack.targetedHypertrophyTraining.workoutTracker.training

import android.app.AlertDialog
import android.widget.TextView
import androidx.fragment.app.testing.launchFragment
import androidx.lifecycle.Lifecycle
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.google.common.truth.Truth.assertThat
import com.musclehack.targetedHypertrophyTraining.R
import com.musclehack.targetedHypertrophyTraining.TestApp
import com.musclehack.targetedHypertrophyTraining.getActivityViewModel
import com.musclehack.targetedHypertrophyTraining.workoutTracker.entities.Cycle
import com.musclehack.targetedHypertrophyTraining.workoutTracker.entities.ExerciseNote
import com.musclehack.targetedHypertrophyTraining.workoutTracker.entities.ExerciseSet
import com.musclehack.targetedHypertrophyTraining.workoutTracker.entities.Workout
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config

@RunWith(AndroidJUnit4::class)
@Config(application = TestApp::class)
class PreviousLogNoteDialogFragmentTest {

    private val cycle = Cycle.createDefault("Cycle", 8).copy(id = 1L)
    private val workout = Workout.createDefault("Day 1", 1, 0).copy(id = 10L, cycleId = 1L)
    private val set = ExerciseSet.createDefault("Squats", 8, 12, 90)
        .copy(id = 100L, cycleId = 1L, workoutId = 10L)

    @Test
    fun `dialog shows the previously recorded note and dismisses on confirm`() {
        val app = ApplicationProvider.getApplicationContext<TestApp>()
        app.testAppModule.fakeTrackerDataSource.cycles.add(cycle)
        app.testAppModule.fakeTrackerDataSource.workouts.add(workout)
        app.testAppModule.fakeTrackerDataSource.sets.add(set)
        app.testAppModule.fakeTrackerDataSource.notes.add(ExerciseNote(set.id, 0, "prev note", 0L))

        // onCreateDialog reads currentlyEditingNote at creation time, so the note must be
        // loaded before the dialog is built: launch only to CREATED, load it, then resume.
        val scenario = launchFragment<PreviousLogNoteDialogFragment>(
            themeResId = R.style.AppTheme,
            initialState = Lifecycle.State.CREATED
        )
        val viewModel = scenario.getActivityViewModel<PreviousLogNoteDialogFragment, TrainingViewModel> {
            it.viewModelFactory
        }
        viewModel.logCardModels.observeForever {}
        viewModel.start(cycle.id, workout.id)
        viewModel.onPrevNoteClicked(0, 0)
        scenario.moveToState(Lifecycle.State.RESUMED)

        scenario.onFragment { fragment ->
            val dialog = fragment.requireDialog() as AlertDialog
            assertThat(dialog.findViewById<TextView>(R.id.noteTextBox).text.toString())
                .isEqualTo("prev note")
            dialog.getButton(AlertDialog.BUTTON_POSITIVE).performClick()
            shadowOf(android.os.Looper.getMainLooper()).idle()
            assertThat(dialog.isShowing).isFalse()
        }
    }
}
