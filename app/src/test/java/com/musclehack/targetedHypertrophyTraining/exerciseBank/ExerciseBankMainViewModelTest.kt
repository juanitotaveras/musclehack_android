package com.musclehack.targetedHypertrophyTraining.exerciseBank

import androidx.arch.core.executor.testing.InstantTaskExecutorRule
import androidx.preference.PreferenceManager
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.google.common.truth.Truth.assertThat
import com.musclehack.targetedHypertrophyTraining.MainCoroutineRule
import com.musclehack.targetedHypertrophyTraining.data.repository.DefaultExerciseBankRepository
import com.musclehack.targetedHypertrophyTraining.exerciseBank.entities.UserExercise
import com.musclehack.targetedHypertrophyTraining.fakes.FakeTrackerDataSource
import com.musclehack.targetedHypertrophyTraining.getOrAwaitValue
import com.musclehack.targetedHypertrophyTraining.utilities.PREF_SHOW_DELETE_EXERCISE_BANK_ITEM_WARNING
import kotlinx.coroutines.ExperimentalCoroutinesApi
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@ExperimentalCoroutinesApi
@RunWith(AndroidJUnit4::class)
class ExerciseBankMainViewModelTest {

    @get:Rule
    val mainCoroutineRule = MainCoroutineRule()

    @get:Rule
    val instantExecutorRule = InstantTaskExecutorRule()

    private lateinit var sharedPreferences: android.content.SharedPreferences
    private lateinit var dataSource: FakeTrackerDataSource
    private lateinit var viewModel: ExerciseBankMainViewModel

    @Before
    fun setUp() {
        sharedPreferences =
            PreferenceManager.getDefaultSharedPreferences(ApplicationProvider.getApplicationContext())
        sharedPreferences.edit().clear().commit()
        dataSource = FakeTrackerDataSource(
            initialUserExercises = listOf(UserExercise(1L, "Custom Exercise"))
        )
        val repository = DefaultExerciseBankRepository(
            ApplicationProvider.getApplicationContext(),
            dataSource
        )
        viewModel = ExerciseBankMainViewModel(
            repository,
            ApplicationProvider.getApplicationContext(),
            sharedPreferences
        )
    }

    @Test
    fun `start populates default exercises and user exercises`() {
        viewModel.start()

        assertThat(viewModel.getDefaultExercises().getOrAwaitValue().categories).isNotEmpty()
        assertThat(viewModel.getUserExercises()).containsExactly(UserExercise(1L, "Custom Exercise"))
    }

    @Test
    fun `setBankSearchText filters matching exercises`() {
        viewModel.start()
        val allExercises = viewModel.getDefaultExercises().getOrAwaitValue().allExercises
        val searchTerm = allExercises.first().exerciseName.substring(0, 4)

        viewModel.setBankSearchText(searchTerm)

        assertThat(viewModel.getFilteredItems().getOrAwaitValue()).isNotEmpty()
        assertThat(viewModel.getBankSearchText().getOrAwaitValue()).isEqualTo(searchTerm)
    }

    @Test
    fun `onExerciseClicked on default category opens exercise link`() {
        viewModel.start()

        viewModel.onExerciseClicked(0, 0)

        assertThat(viewModel.openExerciseLinkEvent.getOrAwaitValue().peekContent()).isNotEmpty()
    }

    @Test
    fun `onExerciseClicked on user created category does not open a link`() {
        viewModel.start()
        val userCategoryIndex = viewModel.getDefaultExercises().getOrAwaitValue().categories.size

        viewModel.onExerciseClicked(userCategoryIndex, 0)

        assertThat(viewModel.openExerciseLinkEvent.value).isNull()
    }

    @Test
    fun `onUserExerciseDeleteClicked shows confirmation when warning enabled`() {
        viewModel.start()

        viewModel.onUserExerciseDeleteClicked(0)

        assertThat(viewModel.showConfirmDeleteExerciseEvent.getOrAwaitValue().peekContent())
            .isEqualTo("Custom Exercise")
    }

    @Test
    fun `onUserExerciseDeleteClicked deletes immediately when warning disabled`() {
        sharedPreferences.edit()
            .putBoolean(PREF_SHOW_DELETE_EXERCISE_BANK_ITEM_WARNING, false).commit()
        viewModel.start()

        viewModel.onUserExerciseDeleteClicked(0)

        assertThat(viewModel.getExerciseDeletedEvent().getOrAwaitValue()).isNotNull()
        assertThat(dataSource.userExercises).isEmpty()
        assertThat(viewModel.showConfirmDeleteExerciseEvent.value).isNull()
    }

    @Test
    fun `deleteCustomExercise removes exercise and refreshes list`() {
        viewModel.start()

        viewModel.deleteCustomExercise("Custom Exercise")

        assertThat(viewModel.getUserExercises()).isEmpty()
        assertThat(dataSource.userExercises).isEmpty()
    }

    @Test
    fun `onFilteredExerciseClicked opens link for matching exercise`() {
        viewModel.start()
        val allExercises = viewModel.getDefaultExercises().getOrAwaitValue().allExercises
        viewModel.setBankSearchText(allExercises.first().exerciseName)

        viewModel.onFilteredExerciseClicked(0)

        assertThat(viewModel.openExerciseLinkEvent.getOrAwaitValue().peekContent()).isNotEmpty()
    }

    @Test
    fun `isUserCreatedCategory is true only for the synthetic trailing category`() {
        viewModel.start()
        val categoryCount = viewModel.getDefaultExercises().getOrAwaitValue().categories.size

        assertThat(viewModel.isUserCreatedCategory(0)).isFalse()
        assertThat(viewModel.isUserCreatedCategory(categoryCount)).isTrue()
    }

    @Test
    fun `getAppContext returns injected context`() {
        assertThat(viewModel.getAppContext()).isNotNull()
    }

    @Test
    fun `isExerciseBankOverlayActivity is false`() {
        assertThat(viewModel.isExerciseBankOverlayActivity()).isFalse()
    }

    @Test
    fun `onExerciseCategoryClicked tracks open and closed categories`() {
        viewModel.onExerciseCategoryClicked(2, isExpanding = true)
        assertThat(viewModel.getOpenExerciseCategoryIndices()).contains(2)

        viewModel.onExerciseCategoryClicked(2, isExpanding = false)
        assertThat(viewModel.getOpenExerciseCategoryIndices()).doesNotContain(2)
    }
}
