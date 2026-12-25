package com.musclehack.targetedHypertrophyTraining.workoutTracker.training

import androidx.arch.core.executor.testing.InstantTaskExecutorRule
import androidx.preference.PreferenceManager
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.google.common.truth.Truth.assertThat
import com.musclehack.targetedHypertrophyTraining.MainCoroutineRule
import com.musclehack.targetedHypertrophyTraining.data.repository.DefaultExerciseBankRepository
import com.musclehack.targetedHypertrophyTraining.data.repository.DefaultTrackerRepository
import com.musclehack.targetedHypertrophyTraining.fakes.FakeTrackerDataSource
import com.musclehack.targetedHypertrophyTraining.getOrAwaitValue
import com.musclehack.targetedHypertrophyTraining.utilities.PREF_SHOW_SKIP_DAY_WARNING
import com.musclehack.targetedHypertrophyTraining.workoutTracker.entities.Cycle
import com.musclehack.targetedHypertrophyTraining.workoutTracker.entities.ExerciseNote
import com.musclehack.targetedHypertrophyTraining.workoutTracker.entities.ExerciseSet
import com.musclehack.targetedHypertrophyTraining.workoutTracker.entities.Workout
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@ExperimentalCoroutinesApi
@RunWith(AndroidJUnit4::class)
class TrainingViewModelTest {

    @get:Rule
    val mainCoroutineRule = MainCoroutineRule()

    @get:Rule
    val instantExecutorRule = InstantTaskExecutorRule()

    private lateinit var dataSource: FakeTrackerDataSource
    private lateinit var sharedPreferences: android.content.SharedPreferences
    private lateinit var viewModel: TrainingViewModel

    private val cycle = Cycle.createDefault("Cycle", 8).copy(id = 1L)
    private val workout = Workout.createDefault("Day 1", 1, 0)
        .copy(id = 10L, cycleId = 1L, lastDayViewed = 2)
    private val setA = ExerciseSet.createDefault("Squats", 8, 12, 90)
        .copy(id = 100L, cycleId = 1L, workoutId = 10L, position = 0)
    private val setB = ExerciseSet.createDefault("Bench", 8, 12, 90)
        .copy(id = 101L, cycleId = 1L, workoutId = 10L, position = 1)

    @Before
    fun setUp() {
        val context = ApplicationProvider.getApplicationContext<android.content.Context>()
        sharedPreferences = PreferenceManager.getDefaultSharedPreferences(context)
        sharedPreferences.edit().clear().commit()
        dataSource = FakeTrackerDataSource(
            initialCycles = listOf(cycle),
            initialWorkouts = listOf(workout),
            initialSets = listOf(setA, setB)
        )
        val trackerRepository = DefaultTrackerRepository(dataSource, Dispatchers.Unconfined, context)
        val exerciseBankRepository = DefaultExerciseBankRepository(context, dataSource)
        viewModel = TrainingViewModel(trackerRepository, exerciseBankRepository, sharedPreferences)
        viewModel.appContext = context
        // logCardModels is a MediatorLiveData chain fed by a switchMap on `args`; it only
        // fetches while actively observed, so keep a permanent observer for the whole test.
        viewModel.logCardModels.observeForever {}
    }

    private fun start() {
        viewModel.start(cycle.id, workout.id)
    }

    @Test
    fun `start loads training data and sets current day from workout`() {
        start()

        assertThat(viewModel.getArgs()).isEqualTo(Pair(cycle, workout))
        assertThat(viewModel.currentDay.get()).isEqualTo(2)
        assertThat(viewModel.setupTrainingPagerEvent.getOrAwaitValue()).isNotNull()
        assertThat(viewModel.scrollToLastViewedPageEvent.getOrAwaitValue().peekContent()).isEqualTo(2)
        assertThat(viewModel.showLoadingAnimationForList.getOrAwaitValue()).isFalse()
    }

    @Test
    fun `start with same workout id skips reloading`() {
        start()

        viewModel.start(cycle.id, workout.id)

        assertThat(viewModel.showLoadingAnimationForList.getOrAwaitValue()).isFalse()
        assertThat(viewModel.setupTrainingPagerEvent.getOrAwaitValue()).isNotNull()
    }

    @Test
    fun `logCardModels are populated after start`() {
        start()

        val models = viewModel.logCardModels.getOrAwaitValue()
        assertThat(models).hasSize(2)
        assertThat(viewModel.getSetCount()).isEqualTo(2)
    }

    @Test
    fun `onTrainingPageSelected is ignored before scrolling to start position`() {
        start()

        viewModel.onTrainingPageSelected(3)

        assertThat(viewModel.currentDay.get()).isEqualTo(2)
    }

    @Test
    fun `onTrainingPageSelected updates day and persists it after scrolling`() {
        start()
        viewModel.hasScrolledToStartPosition()

        viewModel.onTrainingPageSelected(3)

        assertThat(viewModel.currentDay.get()).isEqualTo(3)
        assertThat(dataSource.workouts.first { it.id == workout.id }.lastDayViewed).isEqualTo(3)
    }

    @Test
    fun `saveTrainingTime updates the cycle's last logged date`() {
        start()

        viewModel.saveTrainingTime()

        assertThat(dataSource.cycles.first { it.id == cycle.id }.dateLastLogged).isGreaterThan(0L)
    }

    @Test
    fun `getArgs is null before start`() {
        assertThat(viewModel.getArgs()).isNull()
    }

    @Test
    fun `onNoteSaved inserts note and clears editing state`() {
        start()
        viewModel.onAddNoteClicked(0)

        viewModel.onNoteSaved("a new note")

        assertThat(dataSource.notes).hasSize(1)
        assertThat(dataSource.notes.first().note).isEqualTo("a new note")
        assertThat(viewModel.notifySetNumChangedEvent.getOrAwaitValue().peekContent()).isEqualTo(0)
        assertThat(viewModel.currentlyEditingNote.getOrAwaitValue()).isNull()
    }

    @Test
    fun `getPageCount is zero before start`() {
        assertThat(viewModel.getPageCount()).isEqualTo(0)
    }

    @Test
    fun `getPageCount multiplies weeks by repeats when repeats greater than one`() {
        val repeatingWorkout = workout.copy(repeats = 3)
        dataSource.workouts[0] = repeatingWorkout
        start()

        assertThat(viewModel.getPageCount()).isEqualTo(cycle.numWeeks * 3)
    }

    @Test
    fun `getPageCount equals numWeeks when repeats is one`() {
        start()

        assertThat(viewModel.getPageCount()).isEqualTo(cycle.numWeeks)
    }

    @Test
    fun `onEditTextFocused toggles focus flag on the log card`() {
        start()

        viewModel.onEditTextFocused(true, 0)
        assertThat(viewModel.getLogCard(0)!!.isFocused).isTrue()

        viewModel.onEditTextFocused(false, 0)
        assertThat(viewModel.getLogCard(0)!!.isFocused).isFalse()
    }

    @Test
    fun `onAddNoteClicked loads existing note`() {
        start()
        dataSource.notes.add(ExerciseNote(setA.id, 2, "existing", 0L))

        viewModel.onAddNoteClicked(0)

        assertThat(viewModel.currentlyEditingNote.getOrAwaitValue()?.note).isEqualTo("existing")
        assertThat(viewModel.editNoteEvent.getOrAwaitValue().peekContent()).isEqualTo(0)
    }

    @Test
    fun `onAddNoteClicked with no existing note clears editing note`() {
        start()

        viewModel.onAddNoteClicked(0)

        assertThat(viewModel.currentlyEditingNote.getOrAwaitValue()).isNull()
        assertThat(viewModel.editNoteEvent.getOrAwaitValue().peekContent()).isEqualTo(0)
    }

    @Test
    fun `onPrevNoteClicked with null day is a no-op`() {
        start()

        viewModel.onPrevNoteClicked(0, null)

        assertThat(viewModel.openPrevNoteEvent.value).isNull()
    }

    @Test
    fun `onPrevNoteClicked loads note from the given day`() {
        start()
        dataSource.notes.add(ExerciseNote(setA.id, 0, "prev note", 0L))

        viewModel.onPrevNoteClicked(0, 0)

        assertThat(viewModel.currentlyEditingNote.getOrAwaitValue()?.note).isEqualTo("prev note")
        assertThat(viewModel.openPrevNoteEvent.getOrAwaitValue().peekContent()).isEqualTo(0)
    }

    @Test
    fun `getExerciseTutorialLink returns null for unknown exercise`() {
        assertThat(viewModel.getExerciseTutorialLink("Not A Real Exercise")).isNull()
    }

    @Test
    fun `onWeightTextChanged updates weight for the current day`() {
        start()

        viewModel.onWeightTextChanged("135.5", 0, 2)

        assertThat(dataSource.logs.first { it.setId == setA.id && it.day == 2 }.weight)
            .isEqualTo(135.5)
    }

    @Test
    fun `onWeightTextChanged treats empty text as null weight`() {
        start()
        viewModel.onWeightTextChanged("135.5", 0, 2)

        viewModel.onWeightTextChanged("", 0, 2)

        assertThat(dataSource.logs.first { it.setId == setA.id && it.day == 2 }.weight).isNull()
    }

    @Test
    fun `onWeightTextChanged ignores updates for a different day`() {
        start()

        viewModel.onWeightTextChanged("135.5", 0, 5)

        assertThat(dataSource.logs.none { it.setId == setA.id && it.day == 5 }).isTrue()
    }

    @Test
    fun `onRepsTextChanged updates reps for the current day`() {
        start()

        viewModel.onRepsTextChanged("10", 0, 2)

        assertThat(dataSource.logs.first { it.setId == setA.id && it.day == 2 }.reps).isEqualTo(10)
    }

    @Test
    fun `onSkipDay is a no-op before start`() {
        viewModel.onSkipDay()

        assertThat(dataSource.logs).isEmpty()
    }

    @Test
    fun `onSkipDay skips every set for the current day`() {
        start()

        viewModel.onSkipDay()

        assertThat(dataSource.logs.filter { it.day == 2 }.all { it.skip }).isTrue()
    }

    @Test
    fun `onChangeLogExerciseName is a no-op without a selected log card`() {
        viewModel.onChangeLogExerciseName("New Name")

        assertThat(viewModel.snackbarText.value).isNull()
    }

    @Test
    fun `onChangeLogExerciseName substitutes and adds novel name to bank`() {
        start()
        viewModel.onLogCardOptionsClicked(0)

        viewModel.onChangeLogExerciseName("Totally Custom Exercise Name")

        assertThat(dataSource.exerciseBankNames).contains("Totally Custom Exercise Name")
        assertThat(viewModel.snackbarText.getOrAwaitValue()).isNotNull()
        assertThat(viewModel.notifySetNumChangedEvent.getOrAwaitValue()).isNotNull()
    }

    @Test
    fun `onChangeLogExerciseName shows failure snackbar when repository errors`() {
        start()
        viewModel.onLogCardOptionsClicked(0)
        dataSource.exceptionToThrow = Exception("boom")

        viewModel.onChangeLogExerciseName("Whatever")

        assertThat(viewModel.snackbarText.getOrAwaitValue()).isNotNull()
    }

    @Test
    fun `onExerciseSubTypeSelected emits selected type`() {
        viewModel.onExerciseSubTypeSelected(ExerciseSubstitutionType.ENTIRE_CYCLE)

        assertThat(viewModel.exerciseSubTypeSelectedEvent.getOrAwaitValue().peekContent())
            .isEqualTo(ExerciseSubstitutionType.ENTIRE_CYCLE)
    }

    @Test
    fun `scroll position only updates when day matches current day`() {
        start()

        viewModel.setScrollPosition(5, 2)
        assertThat(viewModel.getScrollPosition()).isEqualTo(5)

        viewModel.setScrollPosition(9, 3)
        assertThat(viewModel.getScrollPosition()).isEqualTo(5)
    }

    @Test
    fun `getScrollPosition defaults to zero`() {
        assertThat(viewModel.getScrollPosition()).isEqualTo(0)
    }

    @Test
    fun `onStartTimerClicked loads next exercise name`() {
        start()

        viewModel.onStartTimerClicked(0)

        assertThat(viewModel.currentlySelectedLogCard.getOrAwaitValue()).isNotNull()
        assertThat(viewModel.nextExerciseNameLoadedEvent.getOrAwaitValue().peekContent())
            .isEqualTo(setA.exerciseName)
    }

    @Test
    fun `onStartTimerClicked emits empty name when set no longer exists`() {
        start()
        dataSource.sets.removeAll { it.id == setA.id }

        viewModel.onStartTimerClicked(0)

        assertThat(viewModel.nextExerciseNameLoadedEvent.getOrAwaitValue().peekContent()).isEqualTo("")
    }

    @Test
    fun `notifyCycleCompleted emits event`() {
        viewModel.notifyCycleCompleted()

        assertThat(viewModel.notifyCycleCompletedEvent.getOrAwaitValue().peekContent()).isTrue()
    }

    @Test
    fun `onLogCardOptionsClicked selects card and opens bottom sheet`() {
        start()

        viewModel.onLogCardOptionsClicked(1)

        assertThat(viewModel.currentlySelectedLogCard.getOrAwaitValue()?.exerciseSet).isEqualTo(setB)
        assertThat(viewModel.openBottomSheetEvent.getOrAwaitValue().peekContent()).isEqualTo(1)
    }

    @Test
    fun `shouldShowSkipDayDialog defaults to true and can be disabled`() {
        assertThat(viewModel.shouldShowSkipDayDialog()).isTrue()

        viewModel.setShouldNotShowSkipDayDialog()

        assertThat(viewModel.shouldShowSkipDayDialog()).isFalse()
        assertThat(sharedPreferences.getBoolean(PREF_SHOW_SKIP_DAY_WARNING, true)).isFalse()
    }

    @Test
    fun `onSkipExercise is a no-op without a selected log card`() {
        viewModel.onSkipExercise()

        assertThat(dataSource.logs).isEmpty()
    }

    @Test
    fun `onSkipExercise marks the selected log as skipped`() {
        start()
        viewModel.onLogCardOptionsClicked(0)

        viewModel.onSkipExercise()

        assertThat(dataSource.logs.first { it.setId == setA.id }.skip).isTrue()
        assertThat(viewModel.notifySetNumChangedEvent.getOrAwaitValue()).isNotNull()
    }

    @Test
    fun `onUndoSkipExercise unmarks the selected log as skipped`() {
        start()
        viewModel.onLogCardOptionsClicked(0)
        viewModel.onSkipExercise()

        viewModel.onUndoSkipExercise()

        assertThat(dataSource.logs.first { it.setId == setA.id }.skip).isFalse()
    }

    @Test
    fun `getTimerChangeEvent delegates to repository`() {
        assertThat(viewModel.getTimerChangeEvent()).isNotNull()
    }

    @Test
    fun `onRequestDefocus is a no-op without a focused field`() {
        viewModel.onRequestDefocus()

        assertThat(viewModel.requestDefocusEvent.value).isNull()
    }

    @Test
    fun `onRequestDefocus emits event for the focused field`() {
        start()
        viewModel.onEditTextFocused(true, 1)

        viewModel.onRequestDefocus()

        assertThat(viewModel.requestDefocusEvent.getOrAwaitValue().peekContent()).isEqualTo(1)
    }

    @Test
    fun `bottom sheet click handlers emit matching option`() {
        viewModel.onSeeExerciseTutorialSelected()
        assertThat(viewModel.bottomSheetOptionSelectedEvent.getOrAwaitValue().peekContent())
            .isEqualTo(LogPageBottomSheetDialogFragment.LogPageBottomSheetOption.SEE_EXERCISE_TUTORIAL)

        viewModel.onSubstituteExerciseSelected()
        assertThat(viewModel.bottomSheetOptionSelectedEvent.getOrAwaitValue().peekContent())
            .isEqualTo(LogPageBottomSheetDialogFragment.LogPageBottomSheetOption.SUBSTITUTE_EXERCISE)

        viewModel.onSkipExerciseSelected()
        assertThat(viewModel.bottomSheetOptionSelectedEvent.getOrAwaitValue().peekContent())
            .isEqualTo(LogPageBottomSheetDialogFragment.LogPageBottomSheetOption.SKIP_EXERCISE)

        viewModel.onUndoSkipExerciseSelected()
        assertThat(viewModel.bottomSheetOptionSelectedEvent.getOrAwaitValue().peekContent())
            .isEqualTo(LogPageBottomSheetDialogFragment.LogPageBottomSheetOption.UNDO_SKIP_EXERCISE)
    }

    @Test
    fun `onDismissBottomSheet emits dismiss event`() {
        viewModel.onDismissBottomSheet()

        assertThat(viewModel.dismissBottomSheetEvent.getOrAwaitValue()).isNotNull()
    }
}
