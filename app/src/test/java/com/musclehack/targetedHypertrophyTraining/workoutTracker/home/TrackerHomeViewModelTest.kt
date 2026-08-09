package com.musclehack.targetedHypertrophyTraining.workoutTracker.home

import androidx.arch.core.executor.testing.InstantTaskExecutorRule
import androidx.preference.PreferenceManager
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.google.common.truth.Truth.assertThat
import com.musclehack.targetedHypertrophyTraining.MainCoroutineRule
import com.musclehack.targetedHypertrophyTraining.data.repository.DefaultTrackerRepository
import com.musclehack.targetedHypertrophyTraining.fakes.FakeTrackerDataSource
import com.musclehack.targetedHypertrophyTraining.getOrAwaitValue
import com.musclehack.targetedHypertrophyTraining.utilities.PREF_STARTS_SINCE_ASK_RATE
import com.musclehack.targetedHypertrophyTraining.utilities.PREF_USER_RATED
import com.musclehack.targetedHypertrophyTraining.utilities.PREF_WORKOUT_TRACKER_STATE
import com.musclehack.targetedHypertrophyTraining.workoutTracker.entities.Cycle
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@ExperimentalCoroutinesApi
@RunWith(AndroidJUnit4::class)
class TrackerHomeViewModelTest {

    @get:Rule
    val mainCoroutineRule = MainCoroutineRule()

    @get:Rule
    val instantExecutorRule = InstantTaskExecutorRule()

    private lateinit var dataSource: FakeTrackerDataSource
    private lateinit var sharedPreferences: android.content.SharedPreferences
    private lateinit var viewModel: TrackerHomeViewModel

    private val cycleA = Cycle.createDefault("Cycle A", 8).copy(id = 1L, position = 0)
    private val cycleB = Cycle.createDefault("Cycle B", 10).copy(id = 2L, position = 1)

    @Before
    fun setUp() {
        val context = ApplicationProvider.getApplicationContext<android.content.Context>()
        sharedPreferences = PreferenceManager.getDefaultSharedPreferences(context)
        sharedPreferences.edit().clear().commit()
        dataSource = FakeTrackerDataSource(initialCycles = listOf(cycleA, cycleB))
        val repository = DefaultTrackerRepository(dataSource, Dispatchers.Unconfined, context)
        viewModel = TrackerHomeViewModel(repository, sharedPreferences)
    }

    @Test
    fun `onCycleOptionsButtonClicked selects cycle and opens bottom sheet`() {
        viewModel.onCycleOptionsButtonClicked(1)

        assertThat(viewModel.getSelectedCycle()).isEqualTo(cycleB)
        assertThat(viewModel.openBottomSheetEvent.getOrAwaitValue()).isNotNull()
    }

    @Test
    fun `empty reflects whether cycles list is empty`() {
        assertThat(viewModel.empty().getOrAwaitValue()).isFalse()
    }

    @Test
    fun `empty is true when there are no cycles`() {
        val context = ApplicationProvider.getApplicationContext<android.content.Context>()
        val emptyDataSource = FakeTrackerDataSource()
        val emptyViewModel = TrackerHomeViewModel(
            DefaultTrackerRepository(emptyDataSource, Dispatchers.Unconfined, context),
            sharedPreferences
        )

        assertThat(emptyViewModel.empty().getOrAwaitValue()).isTrue()
    }

    @Test
    fun `getSelectedCycle is null before any selection`() {
        assertThat(viewModel.getSelectedCycle()).isNull()
    }

    @Test
    fun `onConfirmDeleteCycle deletes selected cycle`() {
        viewModel.onCycleOptionsButtonClicked(0)

        viewModel.onConfirmDeleteCycle()

        assertThat(dataSource.cycles.map { it.id }).containsExactly(cycleB.id)
    }

    @Test
    fun `onConfirmDeleteCycle is a no-op without a selected cycle`() {
        viewModel.onConfirmDeleteCycle()

        assertThat(dataSource.cycles).hasSize(2)
    }

    @Test
    fun `onConfirmChangeCycleDuration updates selected cycle duration`() {
        viewModel.onCycleOptionsButtonClicked(0)

        viewModel.onConfirmChangeCycleDuration(20)

        assertThat(dataSource.cycles.first { it.id == cycleA.id }.numWeeks).isEqualTo(20)
    }

    @Test
    fun `onConfirmRenameCycle renames selected cycle`() {
        viewModel.onCycleOptionsButtonClicked(0)

        viewModel.onConfirmRenameCycle("Renamed")

        assertThat(dataSource.cycles.first { it.id == cycleA.id }.name).isEqualTo("Renamed")
    }

    @Test
    fun `sortCyclesByDateUsed delegates to repository`() {
        viewModel.sortCyclesByDateUsed()

        assertThat(dataSource.cycles).hasSize(2)
    }

    @Test
    fun `sortCyclesByDateCreated delegates to repository`() {
        viewModel.sortCyclesByDateCreated()

        assertThat(dataSource.cycles).hasSize(2)
    }

    @Test
    fun `onDismissBottomSheet emits dismiss event`() {
        viewModel.onDismissBottomSheet()

        assertThat(viewModel.dismissBottomSheetEvent.getOrAwaitValue()).isNotNull()
    }

    @Test
    fun `cloneCycle clones the selected cycle`() {
        viewModel.onCycleOptionsButtonClicked(0)

        viewModel.cloneCycle()

        assertThat(dataSource.cycles).hasSize(3)
    }

    @Test
    fun `cloneCycle is a no-op without a selected cycle`() {
        viewModel.cloneCycle()

        assertThat(dataSource.cycles).hasSize(2)
    }

    @Test
    fun `shouldAskUserToRateApp is false when under the threshold`() {
        sharedPreferences.edit().putInt(PREF_STARTS_SINCE_ASK_RATE, 2).commit()

        assertThat(viewModel.shouldAskUserToRateApp()).isFalse()
    }

    @Test
    fun `shouldAskUserToRateApp is true and resets counter once threshold reached`() {
        sharedPreferences.edit().putInt(PREF_STARTS_SINCE_ASK_RATE, 5).commit()

        assertThat(viewModel.shouldAskUserToRateApp()).isTrue()
        assertThat(sharedPreferences.getInt(PREF_STARTS_SINCE_ASK_RATE, -1)).isEqualTo(0)
    }

    @Test
    fun `shouldAskUserToRateApp is false when user already rated`() {
        sharedPreferences.edit()
            .putInt(PREF_STARTS_SINCE_ASK_RATE, 10)
            .putBoolean(PREF_USER_RATED, true)
            .commit()

        assertThat(viewModel.shouldAskUserToRateApp()).isFalse()
    }

    @Test
    fun `openCycle persists last opened cycle and emits event`() {
        viewModel.openCycle(cycleA.id)

        assertThat(sharedPreferences.getString(PREF_WORKOUT_TRACKER_STATE, null))
            .isEqualTo(cycleA.id.toString())
        assertThat(viewModel.openCycleEvent.getOrAwaitValue().peekContent()).isEqualTo(cycleA.id)
    }

    @Test
    fun `bottom sheet click handlers emit matching menu option`() {
        viewModel.onRenameCycleClicked()
        assertThat(viewModel.bottomSheetItemSelectedEvent.getOrAwaitValue().peekContent())
            .isEqualTo(TrackerHomeViewModel.BottomSheetMenuOption.RENAME_CYCLE)

        viewModel.onChangeCycleDurationClicked()
        assertThat(viewModel.bottomSheetItemSelectedEvent.getOrAwaitValue().peekContent())
            .isEqualTo(TrackerHomeViewModel.BottomSheetMenuOption.CHANGE_CYCLE_DURATION)

        viewModel.onDeleteCycleClicked()
        assertThat(viewModel.bottomSheetItemSelectedEvent.getOrAwaitValue().peekContent())
            .isEqualTo(TrackerHomeViewModel.BottomSheetMenuOption.DELETE_CYCLE)

        viewModel.onCloneCycleClicked()
        assertThat(viewModel.bottomSheetItemSelectedEvent.getOrAwaitValue().peekContent())
            .isEqualTo(TrackerHomeViewModel.BottomSheetMenuOption.CLONE_CYCLE)
    }
}
