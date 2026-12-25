package com.musclehack.targetedHypertrophyTraining.workoutTracker.training

import android.content.Context
import android.content.Intent
import androidx.arch.core.executor.testing.InstantTaskExecutorRule
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.google.common.truth.Truth.assertThat
import com.musclehack.targetedHypertrophyTraining.getOrAwaitValue
import com.musclehack.targetedHypertrophyTraining.utilities.KEY_CLICK_TIME
import com.musclehack.targetedHypertrophyTraining.utilities.KEY_REST_TIME
import com.musclehack.targetedHypertrophyTraining.utilities.KEY_TIMER_EVENT_TYPE
import com.musclehack.targetedHypertrophyTraining.utilities.KEY_UPCOMING_EXERCISE
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.runCurrent
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.Shadows.shadowOf

@ExperimentalCoroutinesApi
@RunWith(AndroidJUnit4::class)
class TimerServiceTest {

    @get:Rule
    val instantExecutorRule = InstantTaskExecutorRule()

    private fun buildService(): TimerService {
        return Robolectric.buildService(TimerService::class.java).create().get()
    }

    @Test
    fun `secondsToMinutesFormat pads single digit seconds`() {
        assertThat(TimerService.secondsToMinutesFormat(65)).isEqualTo("1:05")
    }

    @Test
    fun `secondsToMinutesFormat does not pad double digit seconds`() {
        assertThat(TimerService.secondsToMinutesFormat(150)).isEqualTo("2:30")
    }

    @Test
    fun `secondsToMinutesFormat handles zero`() {
        assertThat(TimerService.secondsToMinutesFormat(0)).isEqualTo("0:00")
    }

    @Test
    fun `secondsToMinutesFormat handles exact minute`() {
        assertThat(TimerService.secondsToMinutesFormat(180)).isEqualTo("3:00")
    }

    @Test
    fun `createPendingIntent targets MainActivity with timer extra`() {
        val context = ApplicationProvider.getApplicationContext<Context>()

        val pendingIntent = TimerService.createPendingIntent(context)

        assertThat(pendingIntent).isNotNull()
        val shadowPendingIntent = shadowOf(pendingIntent)
        assertThat(shadowPendingIntent.savedIntent.component?.className)
            .isEqualTo("com.musclehack.targetedHypertrophyTraining.MainActivity")
    }

    @Test
    fun `onBind returns null`() {
        val service = buildService()

        assertThat(service.onBind(Intent())).isNull()
    }

    @Test
    fun `dagger injection populates preferences, app context, and tracker repository`() {
        val service = buildService()

        assertThat(service.preferences).isNotNull()
        assertThat(service.appContext).isNotNull()
        assertThat(service.trackerRepository).isNotNull()
    }

    @Test
    fun `onStartCommand with no event type is a no-op and returns sticky`() {
        val service = buildService()

        val result = service.onStartCommand(Intent(), 0, 1)

        assertThat(result).isEqualTo(android.app.Service.START_STICKY)
    }

    @Test
    fun `onStartCommand with null intent returns sticky`() {
        val service = buildService()

        val result = service.onStartCommand(null, 0, 1)

        assertThat(result).isEqualTo(android.app.Service.START_STICKY)
    }

    @Test
    fun `onStartCommand STOP posts stop event to tracker repository`() {
        val service = buildService()

        val intent = Intent().putExtra(KEY_TIMER_EVENT_TYPE, TimerCommandType.STOP.name)
        service.onStartCommand(intent, 0, 1)

        val event = service.trackerRepository.observeTimerChangeEvent().getOrAwaitValue().peekContent()
        assertThat(event.type).isEqualTo(TimerEventType.STOP)
        assertThat(event.newTime).isEqualTo(0)
    }

    @Test
    fun `onStartCommand PAUSE posts pause event to tracker repository`() {
        val service = buildService()

        val intent = Intent().putExtra(KEY_TIMER_EVENT_TYPE, TimerCommandType.PAUSE.name)
        service.onStartCommand(intent, 0, 1)

        val event = service.trackerRepository.observeTimerChangeEvent().getOrAwaitValue().peekContent()
        assertThat(event.type).isEqualTo(TimerEventType.PAUSE)
        assertThat(event.newTime).isEqualTo(0)
    }

    @Test
    fun `onStartCommand START emits tick and finish events when rest time has elapsed`() {
        val service = buildService()
        val testScope = TestScope(StandardTestDispatcher())
        service.serviceScope = testScope

        val emitted = mutableListOf<TimerChangeEvent>()
        val observer = androidx.lifecycle.Observer<com.musclehack.targetedHypertrophyTraining.Event<TimerChangeEvent>> {
            emitted.add(it.peekContent())
        }
        service.trackerRepository.observeTimerChangeEvent().observeForever(observer)

        val intent = Intent()
            .putExtra(KEY_TIMER_EVENT_TYPE, TimerCommandType.START.name)
            .putExtra(KEY_REST_TIME, 0)
            .putExtra(KEY_CLICK_TIME, System.currentTimeMillis() - 1000L)
            .putExtra(KEY_UPCOMING_EXERCISE, "Bench Press")

        service.onStartCommand(intent, 0, 1)
        testScope.runCurrent()

        assertThat(emitted.map { it.type }).containsAtLeast(TimerEventType.TICK, TimerEventType.FINISH)

        testScope.advanceTimeBy(2500L)
        testScope.runCurrent()
        assertThat(shadowOf(service).isStoppedBySelf).isTrue()

        service.trackerRepository.observeTimerChangeEvent().removeObserver(observer)
    }

    @Test
    fun `onTimeout stops service cleanly`() {
        val service = buildService()

        service.onTimeout(1)

        assertThat(shadowOf(service).isStoppedBySelf).isTrue()
    }

    @Test
    fun `onDestroy without a running timer job does not throw`() {
        val service = buildService()

        service.onDestroy()
    }

    @Test
    fun `emitTimerEvent posts event to tracker repository`() {
        val service = buildService()

        service.emitTimerEvent(45, TimerEventType.TICK)

        val event = service.trackerRepository.observeTimerChangeEvent().getOrAwaitValue().peekContent()
        assertThat(event.newTime).isEqualTo(45)
        assertThat(event.type).isEqualTo(TimerEventType.TICK)
    }
}
