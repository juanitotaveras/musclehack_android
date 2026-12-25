package com.musclehack.targetedHypertrophyTraining.workoutTracker.training

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.Looper
import androidx.localbroadcastmanager.content.LocalBroadcastManager
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.google.common.truth.Truth.assertThat
import com.musclehack.targetedHypertrophyTraining.TimerReceiver
import com.musclehack.targetedHypertrophyTraining.utilities.KEY_TIMER_EVENT_TYPE
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.Shadows.shadowOf

@RunWith(AndroidJUnit4::class)
class TimerServiceTest {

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
    fun `dagger injection populates preferences and app context`() {
        val service = buildService()

        assertThat(service.preferences).isNotNull()
        assertThat(service.appContext).isNotNull()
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
    fun `onStartCommand STOP broadcasts stop event`() {
        val service = buildService()
        val received = mutableListOf<Intent>()
        val receiver = object : BroadcastReceiver() {
            override fun onReceive(context: Context?, intent: Intent?) {
                intent?.let { received.add(it) }
            }
        }
        LocalBroadcastManager.getInstance(ApplicationProvider.getApplicationContext())
            .registerReceiver(receiver, IntentFilter(TimerReceiver.TIMER_CHANGE_ACTION))

        val intent = Intent().putExtra(KEY_TIMER_EVENT_TYPE, TimerCommandType.STOP.name)
        service.onStartCommand(intent, 0, 1)
        shadowOf(Looper.getMainLooper()).idle()

        assertThat(received).hasSize(1)
        assertThat(received.first().getStringExtra(TimerReceiver.EVENT_TYPE_KEY))
            .isEqualTo(TimerEventType.STOP.toString())

        LocalBroadcastManager.getInstance(ApplicationProvider.getApplicationContext())
            .unregisterReceiver(receiver)
    }

    @Test
    fun `onStartCommand PAUSE broadcasts pause event`() {
        val service = buildService()
        val received = mutableListOf<Intent>()
        val receiver = object : BroadcastReceiver() {
            override fun onReceive(context: Context?, intent: Intent?) {
                intent?.let { received.add(it) }
            }
        }
        LocalBroadcastManager.getInstance(ApplicationProvider.getApplicationContext())
            .registerReceiver(receiver, IntentFilter(TimerReceiver.TIMER_CHANGE_ACTION))

        val intent = Intent().putExtra(KEY_TIMER_EVENT_TYPE, TimerCommandType.PAUSE.name)
        service.onStartCommand(intent, 0, 1)
        shadowOf(Looper.getMainLooper()).idle()

        assertThat(received).hasSize(1)
        assertThat(received.first().getStringExtra(TimerReceiver.EVENT_TYPE_KEY))
            .isEqualTo(TimerEventType.PAUSE.toString())

        LocalBroadcastManager.getInstance(ApplicationProvider.getApplicationContext())
            .unregisterReceiver(receiver)
    }

    @Test
    fun `onDestroy without a running timer task does not throw`() {
        val service = buildService()

        service.onDestroy()
        // No crash is the behavior under test.
    }

    @Test
    fun `broadcast delivers intent via LocalBroadcastManager`() {
        val service = buildService()
        var receivedAction: String? = null
        val receiver = object : BroadcastReceiver() {
            override fun onReceive(context: Context?, intent: Intent?) {
                receivedAction = intent?.action
            }
        }
        LocalBroadcastManager.getInstance(ApplicationProvider.getApplicationContext())
            .registerReceiver(receiver, IntentFilter("custom.test.action"))

        service.broadcast(Intent("custom.test.action"))
        shadowOf(Looper.getMainLooper()).idle()

        assertThat(receivedAction).isEqualTo("custom.test.action")

        LocalBroadcastManager.getInstance(ApplicationProvider.getApplicationContext())
            .unregisterReceiver(receiver)
    }
}
