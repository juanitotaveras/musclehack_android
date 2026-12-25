package com.musclehack.targetedHypertrophyTraining.exerciseBank

import androidx.arch.core.executor.testing.InstantTaskExecutorRule
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.google.common.truth.Truth.assertThat
import com.musclehack.targetedHypertrophyTraining.MainCoroutineRule
import com.musclehack.targetedHypertrophyTraining.data.repository.DefaultExerciseBankRepository
import com.musclehack.targetedHypertrophyTraining.exerciseBank.entities.UserExercise
import com.musclehack.targetedHypertrophyTraining.fakes.FakeTrackerDataSource
import com.musclehack.targetedHypertrophyTraining.getOrAwaitValue
import kotlinx.coroutines.ExperimentalCoroutinesApi
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric

@ExperimentalCoroutinesApi
@RunWith(AndroidJUnit4::class)
class ExerciseBankSelectionViewModelTest {

    @get:Rule
    val mainCoroutineRule = MainCoroutineRule()

    @get:Rule
    val instantExecutorRule = InstantTaskExecutorRule()

    private lateinit var dataSource: FakeTrackerDataSource
    private lateinit var viewModel: ExerciseBankSelectionViewModel

    @Before
    fun setUp() {
        dataSource = FakeTrackerDataSource(
            initialUserExercises = listOf(UserExercise(1L, "Custom Exercise"))
        )
        val repository = DefaultExerciseBankRepository(
            ApplicationProvider.getApplicationContext(),
            dataSource
        )
        viewModel = ExerciseBankSelectionViewModel(
            repository,
            ApplicationProvider.getApplicationContext()
        )
    }

    @Test
    fun `start with no host activity populates exercises and is not an overlay`() {
        viewModel.start(null)

        assertThat(viewModel.getDefaultExercises().getOrAwaitValue().categories).isNotEmpty()
        assertThat(viewModel.getUserExercises()).containsExactly(UserExercise(1L, "Custom Exercise"))
        assertThat(viewModel.isExerciseBankOverlayActivity()).isFalse()
    }

    @Test
    fun `start with overlay host activity marks itself as an overlay`() {
        val activity = Robolectric.buildActivity(ExerciseBankOverlayActivity::class.java)
            .create().get()

        viewModel.start(activity)

        assertThat(viewModel.isExerciseBankOverlayActivity()).isTrue()
    }

    @Test
    fun `onExerciseClicked on default category emits exercise chosen event`() {
        viewModel.start(null)

        viewModel.onExerciseClicked(0, 0)

        assertThat(viewModel.exerciseChosenEvent.getOrAwaitValue().peekContent()).isNotEmpty()
    }

    @Test
    fun `onExerciseClicked on user created category emits user exercise name`() {
        viewModel.start(null)
        val userCategoryIndex = viewModel.getDefaultExercises().getOrAwaitValue().categories.size

        viewModel.onExerciseClicked(userCategoryIndex, 0)

        assertThat(viewModel.exerciseChosenEvent.getOrAwaitValue().peekContent())
            .isEqualTo("Custom Exercise")
    }

    @Test
    fun `onExerciseClicked with out-of-range user exercise position is a no-op`() {
        viewModel.start(null)
        val userCategoryIndex = viewModel.getDefaultExercises().getOrAwaitValue().categories.size

        viewModel.onExerciseClicked(userCategoryIndex, 99)

        assertThat(viewModel.exerciseChosenEvent.value).isNull()
    }

    @Test
    fun `onFilteredExerciseClicked emits chosen event for matching item`() {
        viewModel.start(null)
        val firstExercise = viewModel.getDefaultExercises().getOrAwaitValue().allExercises.first()
        viewModel.setBankSearchText(firstExercise.exerciseName)

        viewModel.onFilteredExerciseClicked(0)

        assertThat(viewModel.exerciseChosenEvent.getOrAwaitValue().peekContent())
            .isEqualTo(firstExercise.exerciseName)
    }

    @Test
    fun `onExerciseCategoryClicked tracks indices only when not an overlay`() {
        viewModel.start(null)

        viewModel.onExerciseCategoryClicked(1, isExpanding = true)

        assertThat(viewModel.getOpenExerciseCategoryIndices()).contains(1)
    }

    @Test
    fun `onExerciseCategoryClicked ignores changes when acting as an overlay`() {
        val activity = Robolectric.buildActivity(ExerciseBankOverlayActivity::class.java)
            .create().get()
        viewModel.start(activity)

        viewModel.onExerciseCategoryClicked(1, isExpanding = true)

        assertThat(viewModel.getOpenExerciseCategoryIndices()).isEmpty()
    }

    @Test
    fun `getExerciseDeletedEvent returns an inactive live data`() {
        assertThat(viewModel.getExerciseDeletedEvent().value).isNull()
    }

    @Test
    fun `onUserExerciseDeleteClicked is a no-op`() {
        viewModel.start(null)

        viewModel.onUserExerciseDeleteClicked(0)
        // Should not throw; there is no delete functionality in this view model.
    }
}
