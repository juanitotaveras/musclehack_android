package com.musclehack.targetedHypertrophyTraining.workoutTracker.workouts

import androidx.arch.core.executor.testing.InstantTaskExecutorRule
import androidx.preference.PreferenceManager
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.google.common.truth.Truth.assertThat
import com.musclehack.targetedHypertrophyTraining.MainCoroutineRule
import com.musclehack.targetedHypertrophyTraining.data.repository.DefaultTrackerRepository
import com.musclehack.targetedHypertrophyTraining.fakes.FakeTrackerDataSource
import com.musclehack.targetedHypertrophyTraining.getOrAwaitValue
import com.musclehack.targetedHypertrophyTraining.utilities.PREF_WORKOUT_TRACKER_STATE
import com.musclehack.targetedHypertrophyTraining.workoutTracker.entities.Cycle
import com.musclehack.targetedHypertrophyTraining.workoutTracker.entities.Workout
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@ExperimentalCoroutinesApi
@RunWith(AndroidJUnit4::class)
class TrackerWorkoutsViewModelTest {

    @get:Rule
    val mainCoroutineRule = MainCoroutineRule()

    @get:Rule
    val instantExecutorRule = InstantTaskExecutorRule()

    private lateinit var dataSource: FakeTrackerDataSource
    private lateinit var sharedPreferences: android.content.SharedPreferences
    private lateinit var viewModel: TrackerWorkoutsViewModel

    private val cycle = Cycle.createDefault("Cycle", 8).copy(id = 1L)
    private val workoutA = Workout.createDefault("Day 1", 1, 0).copy(id = 10L, cycleId = 1L)
    private val workoutB = Workout.createDefault("Day 2", 1, 1).copy(id = 11L, cycleId = 1L)

    @Before
    fun setUp() {
        val context = ApplicationProvider.getApplicationContext<android.content.Context>()
        sharedPreferences = PreferenceManager.getDefaultSharedPreferences(context)
        sharedPreferences.edit().clear().commit()
        dataSource = FakeTrackerDataSource(
            initialCycles = listOf(cycle),
            initialWorkouts = listOf(workoutA, workoutB)
        )
        val repository = DefaultTrackerRepository(dataSource, Dispatchers.Unconfined, context)
        viewModel = TrackerWorkoutsViewModel(repository, context, sharedPreferences)
        // workouts/cycle form a MediatorLiveData -> switchMap chain that only fetches while
        // actively observed; keep one alive for the whole test.
        viewModel.workouts.observeForever {}
    }

    private fun start() {
        viewModel.start(cycle.id)
    }

    @Test
    fun `start loads cycle and its workouts`() {
        start()

        assertThat(viewModel.cycle.getOrAwaitValue()).isEqualTo(cycle)
        assertThat(viewModel.workouts.getOrAwaitValue()).containsExactly(workoutA, workoutB).inOrder()
    }

    @Test
    fun `turnOnSortMode clears moved position and enables sort mode`() {
        viewModel.justMovedPosition = 2

        viewModel.turnOnSortMode()

        assertThat(viewModel.justMovedPosition).isNull()
        assertThat(viewModel.trackerWorkoutsSortMode.getOrAwaitValue()).isTrue()
    }

    @Test
    fun `confirmNewOrder saves positions and disables sort mode`() {
        start()
        viewModel.positionPlusOneClicked(0)

        viewModel.confirmNewOrder()

        assertThat(viewModel.trackerWorkoutsSortMode.getOrAwaitValue()).isFalse()
        assertThat(dataSource.workouts.sortedBy { it.position }.map { it.id })
            .containsExactly(workoutB.id, workoutA.id).inOrder()
    }

    @Test
    fun `cancelSortMode disables sort mode`() {
        viewModel.turnOnSortMode()

        viewModel.cancelSortMode()

        assertThat(viewModel.trackerWorkoutsSortMode.getOrAwaitValue()).isFalse()
    }

    @Test
    fun `positionPlusOneClicked swaps with next workout`() {
        start()

        viewModel.positionPlusOneClicked(0)

        val result = viewModel.workouts.getOrAwaitValue()!!
        assertThat(result.map { it.id }).containsExactly(workoutB.id, workoutA.id).inOrder()
        assertThat(result[0].position).isEqualTo(0)
        assertThat(viewModel.positionPlusOneClickedEvent.getOrAwaitValue().peekContent()).isEqualTo(0)
    }

    @Test
    fun `positionMinusOneClicked swaps with previous workout`() {
        start()

        viewModel.positionMinusOneClicked(1)

        val result = viewModel.workouts.getOrAwaitValue()!!
        assertThat(result.map { it.id }).containsExactly(workoutB.id, workoutA.id).inOrder()
        assertThat(viewModel.positionMinusOneClickedEvent.getOrAwaitValue().peekContent()).isEqualTo(1)
    }

    @Test
    fun `onCreateNewWorkout assigns cycle id and appends position then inserts`() {
        start()
        val newWorkout = Workout.createDefault("Day 3", 1, -1)

        viewModel.onCreateNewWorkout(newWorkout)

        val inserted = dataSource.workouts.first { it.name == "Day 3" }
        assertThat(inserted.cycleId).isEqualTo(cycle.id)
        assertThat(inserted.position).isEqualTo(2)
    }

    @Test
    fun `onWorkoutRenamed renames the currently selected workout`() {
        start()
        viewModel.onWorkoutOptionsClicked(0)

        viewModel.onWorkoutRenamed("Renamed Day")

        assertThat(dataSource.workouts.first { it.id == workoutA.id }.name).isEqualTo("Renamed Day")
    }

    @Test
    fun `onWorkoutDeleted removes the currently selected workout and clears selection`() {
        start()
        viewModel.onWorkoutOptionsClicked(0)

        viewModel.onWorkoutDeleted()

        assertThat(dataSource.workouts.map { it.id }).containsExactly(workoutB.id)
        assertThat(viewModel.currentlySelectedWorkout.getOrAwaitValue()).isNull()
    }

    @Test
    fun `bottom sheet option handlers emit matching option`() {
        viewModel.onRenameWorkoutOptionSelected()
        assertThat(viewModel.bottomSheetOptionSelectedEvent.getOrAwaitValue().peekContent())
            .isEqualTo(TrackerWorkoutsBottomSheetDialogFragment.TrackerWorkoutsBottomSheetOption.RENAME)

        viewModel.onDeleteWorkoutOptionSelected()
        assertThat(viewModel.bottomSheetOptionSelectedEvent.getOrAwaitValue().peekContent())
            .isEqualTo(TrackerWorkoutsBottomSheetDialogFragment.TrackerWorkoutsBottomSheetOption.DELETE)
    }

    @Test
    fun `onDismissBottomSheet emits dismiss event`() {
        viewModel.onDismissBottomSheet()

        assertThat(viewModel.dismissBottomSheetEvent.getOrAwaitValue()).isNotNull()
    }

    @Test
    fun `openWorkout persists tracker state and emits open event`() {
        start()

        viewModel.openWorkout(workoutA.id)

        assertThat(sharedPreferences.getString(PREF_WORKOUT_TRACKER_STATE, null))
            .isEqualTo("${cycle.id}-${workoutA.id}")
        assertThat(viewModel.openWorkoutEvent.getOrAwaitValue().peekContent()).isEqualTo(workoutA.id)
    }

    @Test
    fun `onWorkoutOptionsClicked selects workout and opens bottom sheet`() {
        start()

        viewModel.onWorkoutOptionsClicked(1)

        assertThat(viewModel.currentlySelectedWorkout.getOrAwaitValue()).isEqualTo(workoutB)
        assertThat(viewModel.openBottomSheetEvent.getOrAwaitValue().peekContent()).isEqualTo(1)
    }

    @Test
    fun `getColor resolves a real color resource`() {
        val color = viewModel.getColor(android.R.color.white)

        assertThat(color).isEqualTo(android.graphics.Color.WHITE)
    }

    @Test
    fun `workoutsCount reflects loaded workouts`() {
        start()

        assertThat(viewModel.workoutsCount()).isEqualTo(2)
    }

    @Test
    fun `workoutsCount is zero before loading`() {
        assertThat(viewModel.workoutsCount()).isEqualTo(0)
    }
}
