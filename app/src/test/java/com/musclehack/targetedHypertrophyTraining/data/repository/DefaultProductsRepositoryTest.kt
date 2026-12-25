package com.musclehack.targetedHypertrophyTraining.data.repository

import com.google.common.truth.Truth.assertThat
import com.musclehack.targetedHypertrophyTraining.data.Result
import com.musclehack.targetedHypertrophyTraining.fakes.FakeBookDataSource
import com.musclehack.targetedHypertrophyTraining.premium.PagerContents
import kotlinx.coroutines.test.runTest
import org.junit.Test

class DefaultProductsRepositoryTest {

    @Test
    fun `getProductsContents returns contents from data source`() = runTest {
        val contents = PagerContents()
        val repository =
            DefaultProductsRepository(FakeBookDataSource(productsContents = Result.Success(contents)))

        val result = repository.getProductsContents()

        assertThat(result).isEqualTo(Result.Success(contents))
    }

    @Test
    fun `getProductsContents propagates error from data source`() = runTest {
        val error = Result.Error(Exception("boom"))
        val repository = DefaultProductsRepository(FakeBookDataSource(productsContents = error))

        val result = repository.getProductsContents()

        assertThat(result).isEqualTo(error)
    }
}
