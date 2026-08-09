package com.musclehack.targetedHypertrophyTraining.data.repository

import com.google.common.truth.Truth.assertThat
import com.musclehack.targetedHypertrophyTraining.blog.Post
import com.musclehack.targetedHypertrophyTraining.data.Result
import com.musclehack.targetedHypertrophyTraining.fakes.FakeBlogDataSource
import kotlinx.coroutines.test.runTest
import org.junit.Test
import java.util.Date

class DefaultBlogRepositoryTest {

    @Test
    fun `getXmlPosts returns posts from data source`() = runTest {
        val posts = listOf(Post("title", "link", Date(0), "description", "imageUrl"))
        val repository = DefaultBlogRepository(FakeBlogDataSource(posts = Result.Success(posts)))

        val result = repository.getXmlPosts()

        assertThat(result).isEqualTo(Result.Success(posts))
    }

    @Test
    fun `getXmlPosts propagates error from data source`() = runTest {
        val error = Result.Error(Exception("boom"))
        val repository = DefaultBlogRepository(FakeBlogDataSource(posts = error))

        val result = repository.getXmlPosts()

        assertThat(result).isEqualTo(error)
    }
}
