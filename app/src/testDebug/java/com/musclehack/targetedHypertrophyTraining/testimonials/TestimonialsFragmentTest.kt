package com.musclehack.targetedHypertrophyTraining.testimonials

import androidx.fragment.app.testing.launchFragmentInContainer
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.viewpager2.widget.ViewPager2
import com.google.common.truth.Truth.assertThat
import com.musclehack.targetedHypertrophyTraining.R
import com.musclehack.targetedHypertrophyTraining.TestApp
import com.musclehack.targetedHypertrophyTraining.premium.PagerContentsAdapter
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config

@RunWith(AndroidJUnit4::class)
@Config(application = TestApp::class)
class TestimonialsFragmentTest {

    @Test
    fun `fragment loads testimonial contents into the view pager and shows the swipe prompt`() {
        val scenario = launchFragmentInContainer<TestimonialsFragment>(themeResId = R.style.AppTheme)
        shadowOf(android.os.Looper.getMainLooper()).idle()

        scenario.onFragment { fragment ->
            val pager = fragment.requireView().findViewById<ViewPager2>(R.id.viewPager)
            assertThat(pager.adapter).isInstanceOf(PagerContentsAdapter::class.java)
            val swipePrompt = fragment.requireView().findViewById<android.view.View>(R.id.swipePrompt)
            assertThat(swipePrompt.visibility).isEqualTo(android.view.View.VISIBLE)
        }
    }
}
