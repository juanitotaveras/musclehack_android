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

/** Covers the book tab, which hosts the T.H.T. training manual as a paged, tabbed reader. */
@RunWith(AndroidJUnit4::class)
@LargeTest
class BookTabTest {

    @get:Rule
    val activityRule = ActivityScenarioRule(SplashActivity::class.java)

    @Test
    fun bookTabDisplaysTrainingManual() {
        InstrumentationRegistry.getInstrumentation().waitForIdleSync()
        navigateToTab(R.id.book_nav_graph)

        onView(withId(R.id.tabs)).check(matches(isDisplayed()))
        onView(withId(R.id.bookPager)).check(matches(isDisplayed()))
    }
}
