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
 * Covers the premium/products tab. Only verifies the screen loads and renders its product
 * pages; deliberately does not interact with any purchase button, since that would trigger a
 * real billing flow.
 */
@RunWith(AndroidJUnit4::class)
@LargeTest
class PremiumTabTest {

    @get:Rule
    val activityRule = ActivityScenarioRule(SplashActivity::class.java)

    @Test
    fun premiumTabDisplaysProducts() {
        InstrumentationRegistry.getInstrumentation().waitForIdleSync()
        navigateToTab(R.id.premium_nav_graph)

        onView(withId(R.id.tabs)).check(matches(isDisplayed()))
        onView(withId(R.id.productsPager)).check(matches(isDisplayed()))
    }
}
