package com.musclehack.targetedHypertrophyTraining.workoutTracker.edit

import androidx.arch.core.executor.testing.InstantTaskExecutorRule
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.google.common.truth.Truth.assertThat
import com.musclehack.targetedHypertrophyTraining.MainCoroutineRule
import com.musclehack.targetedHypertrophyTraining.data.repository.DefaultExerciseBankRepository
import com.musclehack.targetedHypertrophyTraining.data.repository.DefaultTrackerRepository
import com.musclehack.targetedHypertrophyTraining.fakes.FakeTrackerDataSource
import com.musclehack.targetedHypertrophyTraining.getOrAwaitValue
import com.musclehack.targetedHypertrophyTraining.workoutTracker.entities.Cycle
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
class EditSetsViewModelTest {

    @get:Rule
    val mainCoroutineRule = MainCoroutineRule()

    @get:Rule
    val instantExecutorRule = InstantTaskExecutorRule()

    private lateinit var dataSource: FakeTrackerDataSource
    private lateinit var viewModel: EditSetsViewModel

    private val cycle = Cycle.createDefault("Cycle", 8).copy(id = 1L)
    private val workout = Workout.createDefault("Day 1", 1, 0).copy(id = 10L, cycleId = 1L)
    private val setA = ExerciseSet.createDefault("Squats", 8, 12, 90)
        .copy(id = 100L, cycleId = 1L, workoutId = 10L, position = 0)
    private val setB = ExerciseSet.createDefault("Bench", 8, 12, 90)
        .copy(id = 101L, cycleId = 1L, workoutId = 10L, position = 1)

    @Before
    fun setUp() {
        val context = ApplicationProvider.getApplicationContext<android.content.Context>()
        dataSource = FakeTrackerDataSource(
            initialCycles = listOf(cycle),
            initialWorkouts = listOf(workout),
            initialSets = listOf(setA, setB)
        )
        val trackerRepository = DefaultTrackerRepository(dataSource, Dispatchers.Unconfined, context)
        val exerciseBankRepository = DefaultExerciseBankRepository(context, dataSource)
        viewModel = EditSetsViewModel(trackerRepository, exerciseBankRepository, context)
        viewModel.appContext = context
        // exerciseSetsMediator is a MediatorLiveData chain that only fetches through its
        // upstream switchMap while it has an active observer; keep one alive for the whole
        // test so `.value` reads and start()'s synchronous update are both reliable.
        viewModel.exerciseSetsMediator.observeForever {}
    }

    private fun startAndAwait() {
        viewModel.start(cycle.id, workout.id)
        viewModel.args.getOrAwaitValue()
    }

    @Test
    fun `start loads training pager data and emits model loaded event`() {
        startAndAwait()

        assertThat(viewModel.args.value).isEqualTo(Pair(cycle, workout))
        assertThat(viewModel.modelLoadedEvent.getOrAwaitValue()).isNotNull()
    }

    @Test
    fun `getSetCount reflects loaded exercise sets`() {
        startAndAwait()

        assertThat(viewModel.getSetCount()).isEqualTo(2)
    }

    @Test
    fun `exerciseSetsMediator is populated after start`() {
        startAndAwait()

        assertThat(viewModel.exerciseSetsMediator.getOrAwaitValue()).containsExactly(setA, setB)
    }

    @Test
    fun `confirmNewOrder clears moved position and enables sort mode`() {
        viewModel.justMovedPosition = 3

        viewModel.confirmNewOrder()

        assertThat(viewModel.justMovedPosition).isNull()
        assertThat(viewModel.editSetsSortMode.getOrAwaitValue()).isTrue()
    }

    @Test
    fun `turnOffSortMode saves new positions and disables sort mode`() {
        startAndAwait()
        viewModel.exerciseSetsMediator.value = listOf(setB, setA)

        viewModel.turnOffSortMode()

        assertThat(viewModel.editSetsSortMode.getOrAwaitValue()).isFalse()
        assertThat(dataSource.sets.map { it.id }).isEqualTo(listOf(setA.id, setB.id))
    }

    @Test
    fun `cancelSortMode disables sort mode`() {
        viewModel.confirmNewOrder()

        viewModel.cancelSortMode()

        assertThat(viewModel.editSetsSortMode.getOrAwaitValue()).isFalse()
    }

    @Test
    fun `positionPlusOneClicked swaps with next set and recomputes positions`() {
        startAndAwait()

        viewModel.positionPlusOneClicked(0)

        val result = viewModel.exerciseSetsMediator.getOrAwaitValue()
        assertThat(result.map { it.id }).containsExactly(setB.id, setA.id).inOrder()
        assertThat(result[0].position).isEqualTo(0)
        assertThat(result[1].position).isEqualTo(1)
        assertThat(viewModel.positionPlusOneClickedEvent.getOrAwaitValue().peekContent()).isEqualTo(0)
    }

    @Test
    fun `positionMinusOneClicked swaps with previous set and recomputes positions`() {
        startAndAwait()

        viewModel.positionMinusOneClicked(1)

        val result = viewModel.exerciseSetsMediator.getOrAwaitValue()
        assertThat(result.map { it.id }).containsExactly(setB.id, setA.id).inOrder()
        assertThat(viewModel.positionMinusOneClickedEvent.getOrAwaitValue().peekContent()).isEqualTo(1)
    }

    @Test
    fun `onChangeSetExercise adds a novel exercise name to the bank`() {
        viewModel.onChangeSetExercise(setA.id, "Totally Custom Exercise Name")

        assertThat(dataSource.sets.first { it.id == setA.id }.exerciseName)
            .isEqualTo("Totally Custom Exercise Name")
        assertThat(dataSource.exerciseBankNames).contains("Totally Custom Exercise Name")
        assertThat(viewModel.snackbarText.getOrAwaitValue()).isNotNull()
    }

    @Test
    fun `onChangeSetExercise does not re-add a name already in the bank`() {
        dataSource.exerciseBankNames.add("Totally Custom Exercise Name")

        viewModel.onChangeSetExercise(setA.id, "Totally Custom Exercise Name")

        assertThat(viewModel.snackbarText.value).isNull()
    }

    @Test
    fun `onChangeRepRange updates the currently selected set`() {
        startAndAwait()
        viewModel.onSetOptionsClicked(0)

        viewModel.onChangeRepRange(4, 6)

        assertThat(dataSource.sets.first { it.id == setA.id }.lowerReps).isEqualTo(4)
        assertThat(dataSource.sets.first { it.id == setA.id }.higherReps).isEqualTo(6)
    }

    @Test
    fun `onChangeRepRange is a no-op without a selected set`() {
        viewModel.onChangeRepRange(4, 6)

        assertThat(dataSource.sets.first { it.id == setA.id }.lowerReps).isEqualTo(setA.lowerReps)
    }

    @Test
    fun `onChangeRestTime updates the currently selected set`() {
        startAndAwait()
        viewModel.onSetOptionsClicked(0)

        viewModel.onChangeRestTime(45)

        assertThat(dataSource.sets.first { it.id == setA.id }.restTime).isEqualTo(45)
    }

    @Test
    fun `onDeleteSet removes the currently selected set`() {
        startAndAwait()
        viewModel.onSetOptionsClicked(0)

        viewModel.onDeleteSet()

        assertThat(dataSource.sets.map { it.id }).containsExactly(setB.id)
    }

    @Test
    fun `setSelectedExerciseNameText updates value`() {
        viewModel.setSelectedExerciseNameText("New Name")

        assertThat(viewModel.selectedExerciseNameText.getOrAwaitValue()).isEqualTo("New Name")
    }

    @Test
    fun `onAddExerciseSets adds sets when training data is loaded`() {
        startAndAwait()

        viewModel.onAddExerciseSets(0, "Curls", 8, 12, 60, 2)

        assertThat(dataSource.sets).hasSize(4)
    }

    @Test
    fun `onAddExerciseSets is a no-op before training data is loaded`() {
        viewModel.onAddExerciseSets(0, "Curls", 8, 12, 60, 2)

        assertThat(dataSource.sets).hasSize(2)
    }

    @Test
    fun `onSetOptionsClicked selects set and opens bottom sheet`() {
        startAndAwait()

        viewModel.onSetOptionsClicked(1)

        assertThat(viewModel.currentlySelectedExerciseSet.getOrAwaitValue()).isEqualTo(setB)
        assertThat(viewModel.openBottomSheetEvent.getOrAwaitValue().peekContent()).isEqualTo(1)
    }

    @Test
    fun `bottom sheet option click handlers emit the matching option`() {
        viewModel.onChangeExerciseClicked(0)
        assertThat(viewModel.bottomSheetOptionSelectedEvent.getOrAwaitValue().peekContent())
            .isEqualTo(EditSetsBottomSheetDialogFragment.EditSetsBottomSheetOption.CHANGE_EXERCISE)

        viewModel.onChangeRepClicked(0)
        assertThat(viewModel.bottomSheetOptionSelectedEvent.getOrAwaitValue().peekContent())
            .isEqualTo(EditSetsBottomSheetDialogFragment.EditSetsBottomSheetOption.CHANGE_REP_RANGE)

        viewModel.onChangeRestTimeClicked(0)
        assertThat(viewModel.bottomSheetOptionSelectedEvent.getOrAwaitValue().peekContent())
            .isEqualTo(EditSetsBottomSheetDialogFragment.EditSetsBottomSheetOption.CHANGE_REST_TIME)

        viewModel.onDeleteSetClicked(0)
        assertThat(viewModel.bottomSheetOptionSelectedEvent.getOrAwaitValue().peekContent())
            .isEqualTo(EditSetsBottomSheetDialogFragment.EditSetsBottomSheetOption.DELETE_SET)

        viewModel.onInsertSetBeforeClicked(0)
        assertThat(viewModel.bottomSheetOptionSelectedEvent.getOrAwaitValue().peekContent())
            .isEqualTo(EditSetsBottomSheetDialogFragment.EditSetsBottomSheetOption.INSERT_SET_BEFORE)

        viewModel.onInsertSetAfterClicked(0)
        assertThat(viewModel.bottomSheetOptionSelectedEvent.getOrAwaitValue().peekContent())
            .isEqualTo(EditSetsBottomSheetDialogFragment.EditSetsBottomSheetOption.INSERT_SET_AFTER)
    }

    @Test
    fun `onDismissBottomSheet emits dismiss event`() {
        viewModel.onDismissBottomSheet()

        assertThat(viewModel.dismissBottomSheetEvent.getOrAwaitValue()).isNotNull()
    }

    @Test
    fun `getColor resolves a real color resource`() {
        val color = viewModel.getColor(android.R.color.black)

        assertThat(color).isEqualTo(android.graphics.Color.BLACK)
    }
}
