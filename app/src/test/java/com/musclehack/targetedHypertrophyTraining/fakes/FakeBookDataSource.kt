package com.musclehack.targetedHypertrophyTraining.fakes

import com.musclehack.targetedHypertrophyTraining.data.Result
import com.musclehack.targetedHypertrophyTraining.data.source.BookDataSource
import com.musclehack.targetedHypertrophyTraining.premium.PagerContents

/** In-memory fake of [BookDataSource] for unit tests. */
class FakeBookDataSource(
    private val bookContents: Result<PagerContents> = Result.Success(PagerContents()),
    private val productsContents: Result<PagerContents> = Result.Success(PagerContents()),
    private val aboutContents: Result<PagerContents> = Result.Success(PagerContents()),
    private val testimonialContents: Result<PagerContents> = Result.Success(PagerContents())
) : BookDataSource {
    override suspend fun getBookContents(): Result<PagerContents> = bookContents
    override suspend fun getProductsContents(): Result<PagerContents> = productsContents
    override suspend fun getAboutContents(): Result<PagerContents> = aboutContents
    override suspend fun getTestimonialContents(): Result<PagerContents> = testimonialContents
}
