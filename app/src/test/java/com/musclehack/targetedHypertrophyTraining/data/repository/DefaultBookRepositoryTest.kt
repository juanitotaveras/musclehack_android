package com.musclehack.targetedHypertrophyTraining.data.repository

import com.google.common.truth.Truth.assertThat
import com.musclehack.targetedHypertrophyTraining.data.Result
import com.musclehack.targetedHypertrophyTraining.fakes.FakeBookDataSource
import com.musclehack.targetedHypertrophyTraining.premium.PagerContents
import kotlinx.coroutines.test.runTest
import org.junit.Test

class DefaultBookRepositoryTest {

    @Test
    fun `getBookContents returns contents from data source`() = runTest {
        val contents = PagerContents()
        val repository = DefaultBookRepository(FakeBookDataSource(bookContents = Result.Success(contents)))

        val result = repository.getBookContents()

        assertThat(result).isEqualTo(Result.Success(contents))
    }

    @Test
    fun `getBookContents propagates error from data source`() = runTest {
        val error = Result.Error(Exception("boom"))
        val repository = DefaultBookRepository(FakeBookDataSource(bookContents = error))

        val result = repository.getBookContents()

        assertThat(result).isEqualTo(error)
    }
}
