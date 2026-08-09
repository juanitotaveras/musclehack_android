package com.musclehack.targetedHypertrophyTraining

import android.os.ParcelFileDescriptor
import android.view.View
import android.widget.EditText
import androidx.test.espresso.Espresso.onView
import androidx.test.espresso.UiController
import androidx.test.espresso.ViewAction
import androidx.test.espresso.action.MotionEvents
import androidx.test.espresso.assertion.ViewAssertions.matches
import androidx.test.espresso.matcher.ViewMatchers.isDisplayed
import androidx.test.espresso.matcher.ViewMatchers.withId
import androidx.test.platform.app.InstrumentationRegistry
import org.hamcrest.Matcher

/** Taps a bottom navigation tab and waits for the resulting navigation to settle. */
fun navigateToTab(tabId: Int) {
    onView(withId(tabId)).perform(heldClick())
    InstrumentationRegistry.getInstrumentation().waitForIdleSync()
}

/**
 * Performs [View.performClick] on a descendant of the matched view.
 *
 * Useful for clicking a specific child (e.g. a button inside a RecyclerView row) reached via
 * [androidx.test.espresso.contrib.RecyclerViewActions.actionOnItemAtPosition], where the target
 * child view can't be addressed directly with [onView] because multiple rows share the same id.
 */
fun clickChildViewWithId(id: Int): ViewAction = object : ViewAction {
    override fun getConstraints(): Matcher<View> = isDisplayed()
    override fun getDescription() = "Click on a child view with id $id"
    override fun perform(uiController: UiController, view: View) {
        view.findViewById<View>(id).performClick()
        uiController.loopMainThreadUntilIdle()
    }
}

/**
 * Focuses and sets text on an [EditText] descendant of the matched view.
 *
 * Bypasses IME/touch injection (unreliable on some emulator images) while still exercising the
 * real focus + [android.text.TextWatcher] code path the app relies on to persist the value.
 */
fun typeIntoChildView(id: Int, text: String): ViewAction = object : ViewAction {
    override fun getConstraints(): Matcher<View> = isDisplayed()
    override fun getDescription() = "Type \"$text\" into child view with id $id"
    override fun perform(uiController: UiController, view: View) {
        val editText = view.findViewById<EditText>(id)
        editText.requestFocus()
        uiController.loopMainThreadUntilIdle()
        editText.setText(text)
        uiController.loopMainThreadUntilIdle()
    }
}

/**
 * Injects a real, held touch event (down, wait, up) at a descendant view's current on-screen
 * location, rather than calling [View.performClick] directly.
 *
 * Some RecyclerView item click listeners read state (e.g. `ViewHolder.adapterPosition`) that can
 * momentarily be stale immediately after an adapter update - performClick() invokes the listener
 * synchronously with no settle time, while a real touch event naturally takes a bit longer to
 * dispatch, giving any pending RecyclerView layout pass time to finish first.
 */
fun realTapChildView(id: Int): ViewAction = object : ViewAction {
    override fun getConstraints(): Matcher<View> = isDisplayed()
    override fun getDescription() = "Real-tap a child view with id $id"
    override fun perform(uiController: UiController, view: View) {
        val target = view.findViewById<View>(id)
        val screenPos = IntArray(2)
        target.getLocationOnScreen(screenPos)
        val coordinates = floatArrayOf(
            screenPos[0] + target.width / 2f,
            screenPos[1] + target.height / 2f
        )
        val precision = floatArrayOf(1f, 1f)
        val down = MotionEvents.sendDown(uiController, coordinates, precision)
        uiController.loopMainThreadForAtLeast(100)
        MotionEvents.sendUp(uiController, down.down, coordinates)
        uiController.loopMainThreadUntilIdle()
    }
}

/**
 * Runs [action] once against the matched view, exposing the [UiController] for synchronization
 * between steps.
 *
 * Prefer this over multiple separate [androidx.test.espresso.contrib.RecyclerViewActions] calls
 * when composing several interactions with the same RecyclerView item (e.g. filling in two
 * fields and clicking a button) - each separate `perform()` call re-resolves and can re-scroll
 * to the item, risking a rebind between steps that leaves a later step acting on a stale view.
 */
fun actOnChildViews(action: (view: View, uiController: UiController) -> Unit): ViewAction =
    object : ViewAction {
        override fun getConstraints(): Matcher<View> = isDisplayed()
        override fun getDescription() = "Perform a composite action on child views"
        override fun perform(uiController: UiController, view: View) {
            action(view, uiController)
            uiController.loopMainThreadUntilIdle()
        }
    }

/**
 * Polls until a view matching [id] is displayed, or fails with the last real assertion error
 * once [timeoutMs] elapses.
 *
 * Needed for UI updates driven by a ViewModel coroutine (e.g. a Room query result posted back
 * to a LiveData event) - work that isn't on the main thread's message queue, so
 * [android.app.Instrumentation.waitForIdleSync] can return before it finishes.
 */
fun waitUntilDisplayed(id: Int, timeoutMs: Long = 20_000) {
    val deadline = System.currentTimeMillis() + timeoutMs
    while (true) {
        try {
            onView(withId(id)).check(matches(isDisplayed()))
            return
        } catch (error: Throwable) {
            if (System.currentTimeMillis() >= deadline) throw error
            InstrumentationRegistry.getInstrumentation().waitForIdleSync()
            Thread.sleep(100)
        }
    }
}

/**
 * Polls `dumpsys activity services` until [serviceClassName] (a dot-qualified suffix, e.g.
 * ".workoutTracker.training.TimerService") is running for the target app, or times out.
 *
 * Confirmed (via logcat during manual investigation) that TrainingPagerFragment's rest-timer
 * click reliably starts TimerService and that it runs to completion, but the specific View
 * instance whose visibility the fragment flips isn't always the one still attached to the
 * window by the time Espresso checks it - a Fragment/RecyclerView-view-lifecycle detail
 * unrelated to whether the feature actually worked. Checking the service directly verifies the
 * real, user-facing outcome (the rest timer started) without depending on that view's pixel
 * geometry.
 */
fun waitUntilServiceRunning(serviceClassName: String, timeoutMs: Long = 20_000) {
    val packageName = InstrumentationRegistry.getInstrumentation().targetContext.packageName
    val automation = InstrumentationRegistry.getInstrumentation().uiAutomation
    val deadline = System.currentTimeMillis() + timeoutMs
    while (true) {
        val pfd = automation.executeShellCommand("dumpsys activity services $packageName")
        val output = ParcelFileDescriptor.AutoCloseInputStream(pfd).use {
            it.readBytes().toString(Charsets.UTF_8)
        }
        if (output.contains(serviceClassName)) return
        if (System.currentTimeMillis() >= deadline) {
            throw AssertionError(
                "$serviceClassName was not running for $packageName within ${timeoutMs}ms"
            )
        }
        Thread.sleep(200)
    }
}
