package com.musclehack.targetedHypertrophyTraining.premium

import androidx.arch.core.executor.testing.InstantTaskExecutorRule
import androidx.preference.PreferenceManager
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.google.common.truth.Truth.assertThat
import com.musclehack.targetedHypertrophyTraining.MainCoroutineRule
import com.musclehack.targetedHypertrophyTraining.data.Result
import com.musclehack.targetedHypertrophyTraining.data.repository.ProductsRepository
import com.musclehack.targetedHypertrophyTraining.getOrAwaitValue
import com.musclehack.targetedHypertrophyTraining.utilities.PREF_LAST_PRODUCT_VIEWED
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.runTest
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@ExperimentalCoroutinesApi
@RunWith(AndroidJUnit4::class)
class ProductsViewModelTest {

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

    private fun viewModelWith(result: Result<PagerContents>): ProductsViewModel {
        val repository = object : ProductsRepository {
            override suspend fun getProductsContents() = result
        }
        return ProductsViewModel(repository, sharedPreferences)
    }

    @Test
    fun `productItems is populated from repository on success`() = runTest {
        val contents = PagerContents()
        val viewModel = viewModelWith(Result.Success(contents))

        assertThat(viewModel.productItems.getOrAwaitValue()).isEqualTo(contents)
    }

    @Test
    fun `productItems stays null when repository returns error`() = runTest {
        val viewModel = viewModelWith(Result.Error(Exception("boom")))

        assertThat(viewModel.productItems.value).isNull()
    }

    @Test
    fun `onProductPageSelected persists position and dismisses swipe prompt`() {
        val viewModel = viewModelWith(Result.Success(PagerContents()))

        viewModel.onProductPageSelected(2)

        assertThat(sharedPreferences.getInt(PREF_LAST_PRODUCT_VIEWED, -1)).isEqualTo(2)
        assertThat(viewModel.shouldShowSwipePrompt()).isFalse()
    }

    @Test
    fun `shouldShowSwipePrompt defaults to true`() {
        val viewModel = viewModelWith(Result.Success(PagerContents()))

        assertThat(viewModel.shouldShowSwipePrompt()).isTrue()
    }

    @Test
    fun `getSavedProductPosition defaults to zero`() {
        val viewModel = viewModelWith(Result.Success(PagerContents()))

        assertThat(viewModel.getSavedProductPosition()).isEqualTo(0)
    }
}
