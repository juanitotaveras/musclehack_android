package com.musclehack.targetedHypertrophyTraining.blog

import androidx.fragment.app.testing.launchFragmentInContainer
import androidx.recyclerview.widget.RecyclerView
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.google.common.truth.Truth.assertThat
import com.musclehack.targetedHypertrophyTraining.R
import com.musclehack.targetedHypertrophyTraining.TestApp
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config

@RunWith(AndroidJUnit4::class)
@Config(application = TestApp::class)
class BlogFragmentTest {

    @Test
    fun `fragment loads posts into the recycler view`() {
        val scenario = launchFragmentInContainer<BlogFragment>(themeResId = R.style.AppTheme)
        shadowOf(android.os.Looper.getMainLooper()).idle()

        scenario.onFragment { fragment ->
            val recyclerView = fragment.requireView().findViewById<RecyclerView>(R.id.postsList)
            assertThat(recyclerView.adapter).isInstanceOf(PostsAdapter2::class.java)
        }
    }

    @Test
    fun `swipe refresh stops once posts have loaded`() {
        val scenario = launchFragmentInContainer<BlogFragment>(themeResId = R.style.AppTheme)
        shadowOf(android.os.Looper.getMainLooper()).idle()

        scenario.onFragment { fragment ->
            val swipeLayout =
                fragment.requireView().findViewById<SwipeRefreshLayout>(R.id.swipeRefreshLayout)
            assertThat(swipeLayout.isRefreshing).isFalse()
        }
    }
}
