package com.musclehack.targetedHypertrophyTraining.workoutTracker.training

import android.app.AlarmManager
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.SharedPreferences
import android.os.Build
import android.os.Build.VERSION
import android.os.IBinder
import android.os.SystemClock
import android.util.Log
import androidx.core.app.AlarmManagerCompat
import androidx.core.app.NotificationCompat
import androidx.core.app.ServiceCompat
import com.musclehack.targetedHypertrophyTraining.MainActivity
import com.musclehack.targetedHypertrophyTraining.R
import com.musclehack.targetedHypertrophyTraining.data.repository.TrackerRepository
import com.musclehack.targetedHypertrophyTraining.utilities.EXTRA_IS_TIMER_INTENT
import com.musclehack.targetedHypertrophyTraining.utilities.KEY_CLICK_TIME
import com.musclehack.targetedHypertrophyTraining.utilities.KEY_REST_TIME
import com.musclehack.targetedHypertrophyTraining.utilities.KEY_TIMER_EVENT_TYPE
import com.musclehack.targetedHypertrophyTraining.utilities.KEY_UPCOMING_EXERCISE
import com.musclehack.targetedHypertrophyTraining.utilities.PREF_REST_NOTIFICATIONS
import dagger.android.DaggerService
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import javax.inject.Inject

private const val NOTIFICATION_ID = 12
private const val TAG = "TimerService"
private const val TICK_INTERVAL_MS = 1000L
private const val FINISH_FOREGROUND_CLEAR_DELAY_MS = 2000L

class TimerService : DaggerService() {
    private var restTime: Int = 0
    private var clickTime: Long = 0
    private var exerciseName: String? = null
    private var remainingRestTime: Int = 0

    internal var serviceScope: CoroutineScope =
        CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private var timerJob: Job? = null
    private var stopForegroundJob: Job? = null

    @Inject
    lateinit var preferences: SharedPreferences

    @Inject
    lateinit var appContext: Context

    @Inject
    lateinit var trackerRepository: TrackerRepository

    companion object {
        // Converts total seconds to format M:SS
        fun secondsToMinutesFormat(seconds: Int): String {
            val formattedMinutes = "${seconds / 60}"
            var formattedSeconds = "${seconds % 60}"
            if (formattedSeconds.length < 2) {
                formattedSeconds = "0$formattedSeconds"
            }
            return "$formattedMinutes:$formattedSeconds"
        }

        /** Intent that is fired when user taps on notification. */
        fun createPendingIntent(appContext: Context): PendingIntent {
            val i = Intent(appContext, MainActivity::class.java)
            i.putExtra(EXTRA_IS_TIMER_INTENT, true)
            i.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            val pendingIntentFlags =
                if (VERSION.SDK_INT >= 23) PendingIntent.FLAG_CANCEL_CURRENT or PendingIntent.FLAG_IMMUTABLE else PendingIntent.FLAG_CANCEL_CURRENT
            return PendingIntent.getActivity(
                appContext, 87, i,
                pendingIntentFlags
            )
        }
    }

    private fun createAlarmPendingIntent(): PendingIntent {
        val i = Intent(this, TimerFinishedReceiver::class.java)
        val pendingIntentFlags =
            if (VERSION.SDK_INT >= 23) PendingIntent.FLAG_CANCEL_CURRENT or PendingIntent.FLAG_IMMUTABLE else PendingIntent.FLAG_CANCEL_CURRENT
        return PendingIntent.getBroadcast(
            this, 629, i,
            pendingIntentFlags
        )
    }

    /**
     * Schedules an exact alarm for rest timer completion.
     * Uses exact alarms when permission is available, falls back to regular alarms otherwise.
     */
    private fun scheduleRestTimerAlarm() {
        val mgr = getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val alarmPermissionHelper = AlarmPermissionHelper.create(this)
        val triggerTime = SystemClock.elapsedRealtime() + (restTime * 1000L) + 1000L

        if (alarmPermissionHelper.canScheduleExactAlarms()) {
            AlarmManagerCompat.setExactAndAllowWhileIdle(
                mgr,
                AlarmManager.ELAPSED_REALTIME_WAKEUP,
                triggerTime,
                createAlarmPendingIntent()
            )
            Log.i(TAG, "Exact alarm scheduled for rest timer completion")
        } else {
            // Fallback to regular alarm if exact alarm permission is not granted
            mgr.set(
                AlarmManager.ELAPSED_REALTIME_WAKEUP,
                triggerTime,
                createAlarmPendingIntent()
            )
            Log.w(TAG, "Using regular alarm - exact alarm permission not granted")
        }
    }

    private fun cancelRestTimerAlarm() {
        val mgr = getSystemService(Context.ALARM_SERVICE) as AlarmManager
        mgr.cancel(createAlarmPendingIntent())
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        val eventType = intent?.getStringExtra(KEY_TIMER_EVENT_TYPE)
        if (eventType != null) {
            when (TimerCommandType.valueOf(eventType)) {
                TimerCommandType.START -> {
                    if (Build.MANUFACTURER.equals("sony") && android.provider.Settings.Secure.getInt(
                            contentResolver,
                            "somc.stamina_mode",
                            0
                        ) > 0
                    ) {
                        Log.w(TAG, "Stamina Mode is ON. Beware.")
                    }
                    restTime = intent.getIntExtra(KEY_REST_TIME, -1)
                    clickTime = intent.getLongExtra(KEY_CLICK_TIME, -1)
                    exerciseName = intent.getStringExtra(KEY_UPCOMING_EXERCISE)
                    startForeground(NOTIFICATION_ID, createStartTimerNotification())
                    Log.i(TAG, "startForeground was just called in our service.")
                    startCountdown()
                    scheduleRestTimerAlarm()
                }

                TimerCommandType.STOP -> {
                    cancelActiveJobs()
                    ServiceCompat.stopForeground(this, ServiceCompat.STOP_FOREGROUND_REMOVE)
                    emitTimerEvent(0, TimerEventType.STOP)
                    cancelRestTimerAlarm()
                    stopSelf()
                }

                TimerCommandType.PAUSE -> {
                    cancelActiveJobs()
                    emitTimerEvent(0, TimerEventType.PAUSE)
                    cancelRestTimerAlarm()
                }

                TimerCommandType.RESUME -> {
                    restTime = remainingRestTime
                    clickTime = intent.getLongExtra(KEY_CLICK_TIME, -1)
                    startForeground(NOTIFICATION_ID, createStartTimerNotification())
                    startCountdown()
                    scheduleRestTimerAlarm()
                }
            }
        }
        return Service.START_STICKY
    }

    private fun cancelActiveJobs() {
        timerJob?.cancel()
        timerJob = null
        stopForegroundJob?.cancel()
        stopForegroundJob = null
    }

    private fun startCountdown() {
        cancelActiveJobs()
        timerJob = serviceScope.launch {
            while (true) {
                val timeDiff = ((System.currentTimeMillis() - clickTime) / 1000L).toInt()
                remainingRestTime = restTime - timeDiff
                Log.i(TAG, "remainingRestTime: $remainingRestTime")
                emitTimerEvent(remainingRestTime, TimerEventType.TICK)
                if (preferences.getBoolean(PREF_REST_NOTIFICATIONS, true)) {
                    val notificationHelper =
                        NotificationHelper(this@TimerService, exerciseName, preferences)
                    notificationHelper.showRestTimeRemainingNotification(remainingRestTime)
                }
                if (timeDiff >= restTime) {
                    break
                }
                delay(TICK_INTERVAL_MS)
            }
            onTimerFinished()
        }
    }

    private fun onTimerFinished() {
        val notificationHelper = NotificationHelper(this, exerciseName, preferences)
        notificationHelper.showRestTimeCompletedNotification(exerciseName)
        timerJob = null
        emitTimerEvent(0, TimerEventType.FINISH)
        stopForegroundJob = serviceScope.launch {
            delay(FINISH_FOREGROUND_CLEAR_DELAY_MS)
            ServiceCompat.stopForeground(this@TimerService, ServiceCompat.STOP_FOREGROUND_REMOVE)
            stopSelf()
        }
    }

    /**
     * Handles the Android 14+ shortService 3-minute foreground service timeout so the system does
     * not throw ForegroundServiceDidNotStopInTimeException for long rest intervals. The scheduled
     * AlarmManager alarm still triggers TimerFinishedReceiver when rest completes.
     */
    override fun onTimeout(startId: Int) {
        Log.w(TAG, "shortService timeout reached; stopping foreground service (alarm remains scheduled)")
        cancelActiveJobs()
        ServiceCompat.stopForeground(this, ServiceCompat.STOP_FOREGROUND_REMOVE)
        stopSelf(startId)
    }

    /**
     * Starting a foreground service with a notification on a channel that doesn't exist yet
     * throws CannotPostForegroundServiceNotificationException on Android 15+. The channel is
     * normally created in SplashActivity on every app launch, but this guards TimerService
     * against any entry path that could reach it first (e.g. a restored process handling an
     * AlarmManager callback).
     */
    private fun ensureNotificationChannelExists() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channelID = getString(R.string.default_notification_channel_id)
            val channelName = getString(R.string.default_notification_channel_name)
            val mgr = getSystemService(NotificationManager::class.java)
            mgr.createNotificationChannel(
                NotificationChannel(channelID, channelName, NotificationManager.IMPORTANCE_LOW)
            )
        }
    }

    private fun createStartTimerNotification(): Notification {
        ensureNotificationChannelExists()
        val channelID = getString(R.string.default_notification_channel_id)
        val pendingIntent = createPendingIntent(this)
        val notificationTitle = "Coming up: $exerciseName"
        val mBuilder = NotificationCompat.Builder(this, channelID)
            .setContentTitle(notificationTitle)
            .setContentText("You still need to rest ${secondsToMinutesFormat(restTime)}")
            .setAutoCancel(true)
            .setSmallIcon(R.drawable.ic_mh_icon_foreground)
            .setContentIntent(pendingIntent)
            .setSound(null)
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .setOngoing(false)
        return mBuilder.build()
    }

    override fun onDestroy() {
        Log.i(TAG, "onDestroy() called")
        cancelActiveJobs()
        serviceScope.cancel()
        super.onDestroy()
    }

    override fun onBind(intent: Intent): IBinder? {
        return null
    }

    internal fun emitTimerEvent(remainingTime: Int, type: TimerEventType) {
        trackerRepository.postTimerChangeEvent(
            TimerChangeEvent(newTime = remainingTime, type = type)
        )
    }
}
