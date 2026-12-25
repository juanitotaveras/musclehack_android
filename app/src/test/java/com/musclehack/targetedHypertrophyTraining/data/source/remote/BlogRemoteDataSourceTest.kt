package com.musclehack.targetedHypertrophyTraining.data.source.remote

import androidx.test.ext.junit.runners.AndroidJUnit4
import com.google.common.truth.Truth.assertThat
import org.junit.Test
import org.junit.runner.RunWith
import java.io.ByteArrayInputStream

private val SAMPLE_FEED = """
    <?xml version="1.0" encoding="UTF-8"?>
    <rss version="2.0" xmlns:media="http://search.yahoo.com/mrss/">
    <channel>
    <title>MuscleHack</title>
    <link>https://musclehack.com</link>
    <description>Blog description</description>
    <item>
    <title>Post One</title>
    <link>https://musclehack.com/post-one</link>
    <pubDate>Mon, 01 Jan 2024 12:00:00 GMT</pubDate>
    <description>Post one description</description>
    <media:thumbnail url="https://musclehack.com/img1.jpg"/>
    </item>
    <item>
    <title>Post Two</title>
    <link>https://musclehack.com/post-two</link>
    <pubDate>Tue, 02 Jan 2024 12:00:00 GMT</pubDate>
    <description>Post two description</description>
    <media:thumbnail url="https://musclehack.com/img2.jpg"/>
    </item>
    </channel>
    </rss>
""".trimIndent()

private val EMPTY_FEED = """
    <?xml version="1.0" encoding="UTF-8"?>
    <rss version="2.0"><channel>
    <title>MuscleHack</title>
    <link>https://musclehack.com</link>
    <description>Blog description</description>
    </channel></rss>
""".trimIndent()

@RunWith(AndroidJUnit4::class)
class BlogRemoteDataSourceTest {

    private val dataSource = BlogRemoteDataSource()

    @Test
    fun `parseFeed extracts posts from a well-formed RSS feed`() {
        val posts = dataSource.parseFeed(ByteArrayInputStream(SAMPLE_FEED.toByteArray()))

        assertThat(posts).hasSize(2)
        assertThat(posts.map { it.title }).containsExactly("Post One", "Post Two").inOrder()
        assertThat(posts[0].link).isEqualTo("https://musclehack.com/post-one")
        assertThat(posts[0].description).isEqualTo("Post one description")
        assertThat(posts[0].imageURL).isEqualTo("https://musclehack.com/img1.jpg")
    }

    @Test
    fun `parseFeed returns an empty list when there are no items`() {
        val posts = dataSource.parseFeed(ByteArrayInputStream(EMPTY_FEED.toByteArray()))

        assertThat(posts).isEmpty()
    }

    @Test
    fun `parseFeed returns an empty list for malformed input instead of throwing`() {
        val posts = dataSource.parseFeed(ByteArrayInputStream("not xml at all".toByteArray()))

        assertThat(posts).isEmpty()
    }
}
