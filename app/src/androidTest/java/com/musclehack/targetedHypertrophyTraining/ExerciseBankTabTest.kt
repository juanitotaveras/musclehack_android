package com.musclehack.targetedHypertrophyTraining

import androidx.test.espresso.Espresso.onView
import androidx.test.espresso.assertion.ViewAssertions.matches
import androidx.test.espresso.matcher.ViewMatchers.isDisplayed
import androidx.test.espresso.matcher.ViewMatchers.withId
import androidx.test.espresso.matcher.ViewMatchers.withText
import androidx.test.ext.junit.rules.ActivityScenarioRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.filters.LargeTest
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/** Covers the exercise bank tab: a searchable, expandable list of exercises by muscle group. */
@RunWith(AndroidJUnit4::class)
@LargeTest
class ExerciseBankTabTest {

    @get:Rule
    val activityRule = ActivityScenarioRule(SplashActivity::class.java)

    private fun waitForIdle() = InstrumentationRegistry.getInstrumentation().waitForIdleSync()

    @Test
    fun exerciseBankTabDisplaysAndExpandsMuscleGroups() {
        waitForIdle()
        navigateToTab(R.id.exercise_bank_nav_graph)

        onView(withId(R.id.expandableListView)).check(matches(isDisplayed()))
        onView(withText("Legs (overall)")).check(matches(isDisplayed()))

        // Expanding a group should reveal its exercises.
        onView(withText("Legs (overall)")).perform(heldClick())
        waitForIdle()
        onView(withText("Barbell Squats")).check(matches(isDisplayed()))
    }
}
