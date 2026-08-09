package com.musclehack.targetedHypertrophyTraining.book

import androidx.arch.core.executor.testing.InstantTaskExecutorRule
import androidx.preference.PreferenceManager
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.google.common.truth.Truth.assertThat
import com.musclehack.targetedHypertrophyTraining.MainCoroutineRule
import com.musclehack.targetedHypertrophyTraining.data.Result
import com.musclehack.targetedHypertrophyTraining.data.repository.BookRepository
import com.musclehack.targetedHypertrophyTraining.getOrAwaitValue
import com.musclehack.targetedHypertrophyTraining.premium.PagerContents
import com.musclehack.targetedHypertrophyTraining.utilities.PREF_LAST_READ_POSITION_Y
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.runTest
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@ExperimentalCoroutinesApi
@RunWith(AndroidJUnit4::class)
class BookViewModelTest {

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

    private fun viewModelWith(result: Result<PagerContents>): BookViewModel {
        val repository = object : BookRepository {
            override suspend fun getBookContents() = result
        }
        return BookViewModel(repository, sharedPreferences)
    }

    @Test
    fun `bookItems is populated from repository on success`() = runTest {
        val contents = PagerContents()
        val viewModel = viewModelWith(Result.Success(contents))

        assertThat(viewModel.bookItems.getOrAwaitValue()).isEqualTo(contents)
    }

    @Test
    fun `bookItems stays null when repository returns error`() = runTest {
        val viewModel = viewModelWith(Result.Error(Exception("boom")))

        assertThat(viewModel.bookItems.value).isNull()
    }

    @Test
    fun `onBookPageSelected persists position and getSavedPagePosition reads it back`() {
        val viewModel = viewModelWith(Result.Success(PagerContents()))

        viewModel.onBookPageSelected(3)

        assertThat(viewModel.getSavedPagePosition()).isEqualTo(3)
    }

    @Test
    fun `getSavedPagePosition defaults to zero when nothing saved`() {
        val viewModel = viewModelWith(Result.Success(PagerContents()))

        assertThat(viewModel.getSavedPagePosition()).isEqualTo(0)
    }

    @Test
    fun `onBookPageScrolled persists y position`() {
        val viewModel = viewModelWith(Result.Success(PagerContents()))

        viewModel.onBookPageScrolled(250)

        assertThat(sharedPreferences.getInt(PREF_LAST_READ_POSITION_Y, -1)).isEqualTo(250)
    }
}
