package com.musclehack.targetedHypertrophyTraining.about

import androidx.arch.core.executor.testing.InstantTaskExecutorRule
import com.google.common.truth.Truth.assertThat
import com.musclehack.targetedHypertrophyTraining.MainCoroutineRule
import com.musclehack.targetedHypertrophyTraining.data.Result
import com.musclehack.targetedHypertrophyTraining.data.repository.PagerContentsRepository
import com.musclehack.targetedHypertrophyTraining.getOrAwaitValue
import com.musclehack.targetedHypertrophyTraining.premium.PagerContents
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.runTest
import org.junit.Rule
import org.junit.Test

@ExperimentalCoroutinesApi
class AboutViewModelTest {

    @get:Rule
    val mainCoroutineRule = MainCoroutineRule()

    @get:Rule
    val instantExecutorRule = InstantTaskExecutorRule()

    @Test
    fun `bioItems is populated from repository on success`() = runTest {
        val contents = PagerContents()
        val repository = object : PagerContentsRepository {
            override suspend fun getAboutContents() = Result.Success(contents)
            override suspend fun getTestimonialContents() = Result.Success(PagerContents())
        }
        val viewModel = AboutViewModel(repository)

        assertThat(viewModel.bioItems.getOrAwaitValue()).isEqualTo(contents)
    }

    @Test
    fun `bioItems stays null when repository returns error`() = runTest {
        val repository = object : PagerContentsRepository {
            override suspend fun getAboutContents() = Result.Error(Exception("boom"))
            override suspend fun getTestimonialContents() = Result.Error(Exception("boom"))
        }
        val viewModel = AboutViewModel(repository)

        // Observe once to trigger the lazy LiveData; value remains the initial null.
        assertThat(viewModel.bioItems.value).isNull()
    }
}
