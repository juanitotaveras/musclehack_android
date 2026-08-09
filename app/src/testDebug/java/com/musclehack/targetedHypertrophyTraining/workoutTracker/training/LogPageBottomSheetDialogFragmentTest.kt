package com.musclehack.targetedHypertrophyTraining.workoutTracker.training

import androidx.fragment.app.testing.launchFragment
import androidx.lifecycle.Lifecycle
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.google.common.truth.Truth.assertThat
import com.musclehack.targetedHypertrophyTraining.R
import com.musclehack.targetedHypertrophyTraining.TestApp
import com.musclehack.targetedHypertrophyTraining.getActivityViewModel
import com.musclehack.targetedHypertrophyTraining.workoutTracker.entities.Cycle
import com.musclehack.targetedHypertrophyTraining.workoutTracker.entities.ExerciseSet
import com.musclehack.targetedHypertrophyTraining.workoutTracker.entities.Workout
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config

@RunWith(AndroidJUnit4::class)
@Config(application = TestApp::class)
class LogPageBottomSheetDialogFragmentTest {

    private val cycle = Cycle.createDefault("Cycle", 8).copy(id = 1L)
    private val workout = Workout.createDefault("Day 1", 1, 0).copy(id = 10L, cycleId = 1L)
    private val set = ExerciseSet.createDefault("Squats", 8, 12, 90)
        .copy(id = 100L, cycleId = 1L, workoutId = 10L)

    // Note: the underlying layout's data binding calls
    // `trainingviewmodel.getExerciseTutorialLink(logcardmodel.getExerciseName())` without a
    // null-safe guard on `logcardmodel`, and view attachment (which triggers that binding)
    // happens as part of reaching RESUMED. `getExerciseTutorialLink` takes a non-null String,
    // so this crashes with a NullPointerException unless a log card is already selected before
    // the fragment resumes. In production that can't happen, because this sheet is only ever
    // shown from onLogCardOptionsClicked, which selects a card first — so these tests launch
    // only to CREATED, select a card exactly as that call site would, then resume.
    private fun launchWithSelectedLogCard(): Pair<
        androidx.fragment.app.testing.FragmentScenario<LogPageBottomSheetDialogFragment>,
        TrainingViewModel
        > {
        val app = ApplicationProvider.getApplicationContext<TestApp>()
        app.testAppModule.fakeTrackerDataSource.cycles.add(cycle)
        app.testAppModule.fakeTrackerDataSource.workouts.add(workout)
        app.testAppModule.fakeTrackerDataSource.sets.add(set)

        val scenario = launchFragment<LogPageBottomSheetDialogFragment>(
            themeResId = R.style.AppTheme,
            initialState = Lifecycle.State.CREATED
        )
        val viewModel = scenario.getActivityViewModel<LogPageBottomSheetDialogFragment, TrainingViewModel> {
            it.viewModelFactory
        }
        viewModel.logCardModels.observeForever {}
        viewModel.start(cycle.id, workout.id)
        viewModel.onLogCardOptionsClicked(0)
        scenario.moveToState(Lifecycle.State.RESUMED)
        return scenario to viewModel
    }

    @Test
    fun `bottom sheet shows and binds the view model`() {
        val (scenario, _) = launchWithSelectedLogCard()

        scenario.onFragment { fragment ->
            assertThat(fragment.viewModel).isNotNull()
            assertThat(fragment.requireDialog().isShowing).isTrue()
        }
    }

    @Test
    fun `dismiss event from the view model dismisses the sheet`() {
        val (scenario, _) = launchWithSelectedLogCard()

        scenario.onFragment { fragment ->
            val dialog = fragment.requireDialog()
            fragment.viewModel.onDismissBottomSheet()
            assertThat(dialog.isShowing).isFalse()
        }
    }
}
