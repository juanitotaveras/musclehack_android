package com.musclehack.targetedHypertrophyTraining.data.repository

import com.google.common.truth.Truth.assertThat
import com.musclehack.targetedHypertrophyTraining.data.Result
import com.musclehack.targetedHypertrophyTraining.fakes.FakeBookDataSource
import com.musclehack.targetedHypertrophyTraining.premium.PagerContents
import kotlinx.coroutines.test.runTest
import org.junit.Test

class DefaultPagerContentsRepositoryTest {

    @Test
    fun `getAboutContents returns contents from data source`() = runTest {
        val contents = PagerContents()
        val repository =
            DefaultPagerContentsRepository(FakeBookDataSource(aboutContents = Result.Success(contents)))

        val result = repository.getAboutContents()

        assertThat(result).isEqualTo(Result.Success(contents))
    }

    @Test
    fun `getTestimonialContents returns contents from data source`() = runTest {
        val contents = PagerContents()
        val repository = DefaultPagerContentsRepository(
            FakeBookDataSource(testimonialContents = Result.Success(contents))
        )

        val result = repository.getTestimonialContents()

        assertThat(result).isEqualTo(Result.Success(contents))
    }

    @Test
    fun `getAboutContents propagates error from data source`() = runTest {
        val error = Result.Error(Exception("boom"))
        val repository = DefaultPagerContentsRepository(FakeBookDataSource(aboutContents = error))

        val result = repository.getAboutContents()

        assertThat(result).isEqualTo(error)
    }
}
