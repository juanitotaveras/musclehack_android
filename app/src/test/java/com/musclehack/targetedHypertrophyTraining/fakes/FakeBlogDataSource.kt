package com.musclehack.targetedHypertrophyTraining.fakes

import com.musclehack.targetedHypertrophyTraining.blog.Post
import com.musclehack.targetedHypertrophyTraining.data.Result
import com.musclehack.targetedHypertrophyTraining.data.source.BlogDataSource

/** In-memory fake of [BlogDataSource] for unit tests. */
class FakeBlogDataSource(
    private val posts: Result<List<Post>> = Result.Success(emptyList())
) : BlogDataSource {
    override suspend fun getXmlForPosts(): Result<List<Post>> = posts
}
