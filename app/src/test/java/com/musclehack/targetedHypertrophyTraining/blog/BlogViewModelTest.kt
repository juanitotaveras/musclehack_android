package com.musclehack.targetedHypertrophyTraining.blog

import androidx.arch.core.executor.testing.InstantTaskExecutorRule
import androidx.preference.PreferenceManager
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.google.common.truth.Truth.assertThat
import com.musclehack.targetedHypertrophyTraining.MainCoroutineRule
import com.musclehack.targetedHypertrophyTraining.data.Result
import com.musclehack.targetedHypertrophyTraining.data.repository.BlogRepository
import com.musclehack.targetedHypertrophyTraining.getOrAwaitValue
import com.musclehack.targetedHypertrophyTraining.utilities.EXTRA_BLOG_LINK
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.runTest
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import java.util.Date

@ExperimentalCoroutinesApi
@RunWith(AndroidJUnit4::class)
class BlogViewModelTest {

    @get:Rule
    val mainCoroutineRule = MainCoroutineRule()

    @get:Rule
    val instantExecutorRule = InstantTaskExecutorRule()

    private lateinit var sharedPreferences: android.content.SharedPreferences
    private val onePost = listOf(Post("title", "link", Date(0), "description", "image"))

    @Before
    fun setUp() {
        sharedPreferences =
            PreferenceManager.getDefaultSharedPreferences(ApplicationProvider.getApplicationContext())
        sharedPreferences.edit().clear().commit()
    }

    private fun viewModelWith(result: Result<List<Post>> = Result.Success(onePost)): BlogViewModel {
        val repository = object : BlogRepository {
            override suspend fun getXmlPosts() = result
        }
        return BlogViewModel(
            repository,
            ApplicationProvider.getApplicationContext(),
            sharedPreferences
        )
    }

    @Test
    fun `start populates posts on success`() {
        val viewModel = viewModelWith(Result.Success(onePost))

        viewModel.start()

        assertThat(viewModel.posts.getOrAwaitValue()).isEqualTo(onePost)
    }

    @Test
    fun `start does not refetch once posts already loaded`() {
        var callCount = 0
        val repository = object : BlogRepository {
            override suspend fun getXmlPosts(): Result<List<Post>> {
                callCount++
                return Result.Success(onePost)
            }
        }
        val viewModel = BlogViewModel(
            repository,
            ApplicationProvider.getApplicationContext(),
            sharedPreferences
        )

        viewModel.start()
        viewModel.start()

        assertThat(callCount).isEqualTo(1)
    }

    @Test
    fun `start leaves posts unset on error`() {
        val viewModel = viewModelWith(Result.Error(Exception("boom")))

        viewModel.start()

        assertThat(viewModel.posts.value).isNull()
    }

    @Test
    fun `forceRefresh refetches even when posts already loaded`() = runTest {
        var callCount = 0
        val repository = object : BlogRepository {
            override suspend fun getXmlPosts(): Result<List<Post>> {
                callCount++
                return Result.Success(onePost)
            }
        }
        val viewModel = BlogViewModel(
            repository,
            ApplicationProvider.getApplicationContext(),
            sharedPreferences
        )
        viewModel.start()

        viewModel.forceRefresh()

        assertThat(callCount).isEqualTo(2)
    }

    @Test
    fun `onPostClicked emits post clicked event with link`() {
        val viewModel = viewModelWith()

        viewModel.onPostClicked("https://example.com")

        assertThat(viewModel.postClickedEvent.getOrAwaitValue().peekContent())
            .isEqualTo("https://example.com")
    }

    @Test
    fun `hasNotificationLinkReady is false when no link saved`() {
        val viewModel = viewModelWith()

        assertThat(viewModel.hasNotificationLinkReady()).isFalse()
    }

    @Test
    fun `hasNotificationLinkReady is true when link saved`() {
        sharedPreferences.edit().putString(EXTRA_BLOG_LINK, "https://example.com").commit()
        val viewModel = viewModelWith()

        assertThat(viewModel.hasNotificationLinkReady()).isTrue()
    }

    @Test
    fun `notificationDialogHasBeenShown clears preference`() {
        sharedPreferences.edit().putString(EXTRA_BLOG_LINK, "https://example.com").commit()
        val viewModel = viewModelWith()

        viewModel.notificationDialogHasBeenShown()

        assertThat(sharedPreferences.getString(EXTRA_BLOG_LINK, null)).isNull()
    }

    @Test
    fun `onConfirmOpenNotificationLinkClicked emits event when link present`() {
        sharedPreferences.edit().putString(EXTRA_BLOG_LINK, "https://example.com").commit()
        val viewModel = viewModelWith()
        viewModel.notificationDialogHasBeenShown()

        viewModel.onConfirmOpenNotificationLinkClicked()

        assertThat(viewModel.openNotificationLinkEvent.getOrAwaitValue().peekContent())
            .isEqualTo("https://example.com")
    }

    @Test
    fun `onConfirmOpenNotificationLinkClicked is no-op when no link pending`() {
        val viewModel = viewModelWith()

        viewModel.onConfirmOpenNotificationLinkClicked()

        assertThat(viewModel.openNotificationLinkEvent.value).isNull()
    }

    @Test
    fun `onCancelOpenNotificationLinkClicked clears pending link`() {
        sharedPreferences.edit().putString(EXTRA_BLOG_LINK, "https://example.com").commit()
        val viewModel = viewModelWith()
        viewModel.notificationDialogHasBeenShown()

        viewModel.onCancelOpenNotificationLinkClicked()
        viewModel.onConfirmOpenNotificationLinkClicked()

        assertThat(viewModel.openNotificationLinkEvent.value).isNull()
    }

    @Test
    fun `openNotificationLinkWithoutShowingDialog emits event and clears preference`() {
        sharedPreferences.edit().putString(EXTRA_BLOG_LINK, "https://example.com").commit()
        val viewModel = viewModelWith()

        viewModel.openNotificationLinkWithoutShowingDialog()

        assertThat(viewModel.openNotificationLinkEvent.getOrAwaitValue().peekContent())
            .isEqualTo("https://example.com")
        assertThat(sharedPreferences.getString(EXTRA_BLOG_LINK, null)).isNull()
    }

    @Test
    fun `openNotificationLinkWithoutShowingDialog is no-op when no link saved`() {
        val viewModel = viewModelWith()

        viewModel.openNotificationLinkWithoutShowingDialog()

        assertThat(viewModel.openNotificationLinkEvent.value).isNull()
    }
}
