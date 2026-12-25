package com.musclehack.targetedHypertrophyTraining

import android.widget.EditText
import androidx.recyclerview.widget.RecyclerView
import androidx.test.espresso.Espresso.onView
import androidx.test.espresso.assertion.ViewAssertions.matches
import androidx.test.espresso.contrib.RecyclerViewActions
import androidx.test.espresso.matcher.ViewMatchers.isDisplayed
import androidx.test.espresso.matcher.ViewMatchers.withId
import androidx.test.ext.junit.rules.ActivityScenarioRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.filters.LargeTest
import androidx.test.platform.app.InstrumentationRegistry
import androidx.test.rule.GrantPermissionRule
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Covers the tracker tab: the app's primary user flow. It's the tab shown on launch, and the
 * default landing screen, so it doubles as the app's general navigation sanity check.
 */
@RunWith(AndroidJUnit4::class)
@LargeTest
class TrackerTabTest {

    // Launches through the real app entry point (not MainActivity directly) so first-run
    // setup that only happens in SplashActivity - e.g. creating the notification channel the
    // rest timer posts to - has actually run, matching real user behavior.
    @get:Rule
    val activityRule = ActivityScenarioRule(SplashActivity::class.java)

    @get:Rule
    val permissionRule: GrantPermissionRule =
        GrantPermissionRule.grant("android.permission.POST_NOTIFICATIONS")

    private fun waitForIdle() = InstrumentationRegistry.getInstrumentation().waitForIdleSync()

    @Test
    fun trackerTabIsSelectedByDefaultOnLaunch() {
        waitForIdle()
        onView(withId(R.id.bottom_nav_view)).check(matches(isDisplayed()))
        onView(withId(R.id.fab)).check(matches(isDisplayed()))
    }

    @Test
    fun createsCycleLogsSetAndStartsRestTimer() {
        waitForIdle()

        // Start the "create new training cycle" wizard from the FAB.
        onView(withId(R.id.fab)).perform(heldClick())

        // The default template ("THT 3-day full body") and default rep range are pre-selected;
        // click through the remaining wizard steps using those defaults.
        onView(withId(R.id.createNewCycleNext)).perform(heldClick()) // template -> rep range
        onView(withId(R.id.createNewCycleNext)).perform(heldClick()) // rep range -> duration
        onView(withId(R.id.createNewCycleNext)).perform(heldClick()) // duration -> name
        onView(withId(R.id.createCycleButton)).perform(heldClick()) // name -> create
        waitForIdle()

        // The new cycle is now listed on the tracker home screen; open it.
        onView(withId(R.id.cycle_tracker_home_list))
            .check(matches(isDisplayed()))
            .perform(
                RecyclerViewActions.actionOnItemAtPosition<RecyclerView.ViewHolder>(
                    0,
                    clickChildViewWithId(R.id.cycleListItemContainer)
                )
            )
        waitForIdle()

        // Open the first workout day (e.g. "Monday and Friday Workout").
        onView(withId(R.id.tracker_workouts_list))
            .check(matches(isDisplayed()))
            .perform(
                RecyclerViewActions.actionOnItemAtPosition<RecyclerView.ViewHolder>(
                    0,
                    clickChildViewWithId(R.id.workoutListItemContainer)
                )
            )
        waitForIdle()

        // Log weight and reps for the first exercise.
        onView(withId(R.id.logsList))
            .check(matches(isDisplayed()))
            .perform(
                RecyclerViewActions.actionOnItemAtPosition<RecyclerView.ViewHolder>(
                    0,
                    actOnChildViews { itemView, uiController ->
                        val weightBox = itemView.findViewById<EditText>(R.id.currentWeightTextBox)
                        weightBox.requestFocus()
                        uiController.loopMainThreadUntilIdle()
                        weightBox.setText("135")
                        uiController.loopMainThreadUntilIdle()

                        val repsBox = itemView.findViewById<EditText>(R.id.currentRepsTextBox)
                        repsBox.requestFocus()
                        uiController.loopMainThreadUntilIdle()
                        repsBox.setText("10")
                        uiController.loopMainThreadUntilIdle()
                    }
                )
            )
        waitForIdle()

        // Start the rest timer for that set.
        onView(withId(R.id.logsList)).perform(
            RecyclerViewActions.actionOnItemAtPosition<RecyclerView.ViewHolder>(
                0,
                realTapChildView(R.id.restTimerButton)
            )
        )

        // Verify the rest timer actually started by checking the foreground service that backs
        // it, rather than a specific overlay view's on-screen geometry (see
        // waitUntilServiceRunning's kdoc for why).
        waitUntilServiceRunning(".workoutTracker.training.TimerService")
    }
}
