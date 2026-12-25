package com.musclehack.targetedHypertrophyTraining.testimonials

import androidx.arch.core.executor.testing.InstantTaskExecutorRule
import androidx.preference.PreferenceManager
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.google.common.truth.Truth.assertThat
import com.musclehack.targetedHypertrophyTraining.MainCoroutineRule
import com.musclehack.targetedHypertrophyTraining.data.Result
import com.musclehack.targetedHypertrophyTraining.data.repository.PagerContentsRepository
import com.musclehack.targetedHypertrophyTraining.getOrAwaitValue
import com.musclehack.targetedHypertrophyTraining.premium.PagerContents
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.runTest
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@ExperimentalCoroutinesApi
@RunWith(AndroidJUnit4::class)
class TestimonialsViewModelTest {

    @get:Rule
    val mainCoroutineRule = MainCoroutineRule()

    @get:Rule
    val instantExecutorRule = InstantTaskExecutorRule()

    private lateinit var sharedPreferences: android.content.SharedPreferences

    @Before
    fun setUp() {
        sharedPreferences =
            PreferenceManager.getDefaultSharedPreferences(ApplicationProvider.getApplicationContext())
        sharedPreferences.edit().clear().commit()
    }

    private fun viewModelWith(result: Result<PagerContents>): TestimonialsViewModel {
        val repository = object : PagerContentsRepository {
            override suspend fun getAboutContents() = Result.Success(PagerContents())
            override suspend fun getTestimonialContents() = result
        }
        return TestimonialsViewModel(repository, sharedPreferences)
    }

    @Test
    fun `bioItems is populated from repository on success`() = runTest {
        val contents = PagerContents()
        val viewModel = viewModelWith(Result.Success(contents))

        assertThat(viewModel.bioItems.getOrAwaitValue()).isEqualTo(contents)
    }

    @Test
    fun `shouldShowSwipePrompt defaults to true`() {
        val viewModel = viewModelWith(Result.Success(PagerContents()))

        assertThat(viewModel.shouldShowSwipePrompt()).isTrue()
    }

    @Test
    fun `onBioPageSelected disables swipe prompt when it was showing`() {
        val viewModel = viewModelWith(Result.Success(PagerContents()))

        viewModel.onBioPageSelected(1)

        assertThat(viewModel.shouldShowSwipePrompt()).isFalse()
    }

    @Test
    fun `onBioPageSelected is a no-op when prompt already dismissed`() {
        val viewModel = viewModelWith(Result.Success(PagerContents()))
        viewModel.onBioPageSelected(1)

        viewModel.onBioPageSelected(2)

        assertThat(viewModel.shouldShowSwipePrompt()).isFalse()
    }
}
