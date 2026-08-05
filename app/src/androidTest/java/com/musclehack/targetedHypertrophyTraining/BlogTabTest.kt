package com.musclehack.targetedHypertrophyTraining

import androidx.test.espresso.Espresso.onView
import androidx.test.espresso.assertion.ViewAssertions.matches
import androidx.test.espresso.matcher.ViewMatchers.isDisplayed
import androidx.test.espresso.matcher.ViewMatchers.withId
import androidx.test.ext.junit.rules.ActivityScenarioRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.filters.LargeTest
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Covers the blog tab. Only checks that the list container renders; post content comes from a
 * remote feed, so asserting on specific posts would make the test flaky/network-dependent.
 */
@RunWith(AndroidJUnit4::class)
@LargeTest
class BlogTabTest {

    @get:Rule
    val activityRule = ActivityScenarioRule(SplashActivity::class.java)

    @Test
    fun blogTabDisplaysPostsList() {
        InstrumentationRegistry.getInstrumentation().waitForIdleSync()
        navigateToTab(R.id.blog_nav_graph)

        onView(withId(R.id.postsList)).check(matches(isDisplayed()))
    }
}
