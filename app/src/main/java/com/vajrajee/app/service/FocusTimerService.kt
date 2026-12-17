package com.vajrajee.app.service

import android.app.Notification
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.os.IBinder
import androidx.core.app.NotificationCompat
import com.vajrajee.app.MainActivity
import com.vajrajee.app.VajraApp
import com.vajrajee.app.data.repository.VajraRepository
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import javax.inject.Inject

@AndroidEntryPoint
class FocusTimerService : Service() {

    @Inject lateinit var stateHolder: FocusTimerStateHolder
    @Inject lateinit var repository: VajraRepository

    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private var tickerJob: Job? = null

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        when (intent?.action) {
            ACTION_START -> startTimer()
            ACTION_PAUSE -> pauseTimer()
            ACTION_RESUME -> resumeTimer()
            ACTION_STOP -> stopAndSaveTimer()
        }
        return START_STICKY
    }

    private fun startTimer() {
        val current = stateHolder.state.value
        if (current.isRunning && !current.isPaused) return

        val initialRemaining = if (current.selectedMode.isStopwatch) 0 else current.selectedMode.focusMinutes * 60
        stateHolder.updateState {
            it.copy(
                isRunning = true,
                isPaused = false,
                remainingSeconds = if (it.elapsedSeconds == 0) initialRemaining else it.remainingSeconds,
                blockerActive = true
            )
        }
        startForeground(NOTIFICATION_ID, buildNotification())
        launchTicker()
    }

    private fun pauseTimer() {
        if (stateHolder.state.value.strictMode) return
        tickerJob?.cancel()
        stateHolder.updateState { it.copy(isPaused = true, blockerActive = false) }
        updateNotification()
    }

    private fun resumeTimer() {
        stateHolder.updateState { it.copy(isPaused = false, blockerActive = true) }
        launchTicker()
        updateNotification()
    }

    private fun stopAndSaveTimer() {
        val current = stateHolder.state.value
        if (current.isRunning && current.strictMode && current.remainingSeconds > 0) {
            // Strict mode prevents early cancellation while countdown is active
            return
        }
        tickerJob?.cancel()
        val minutesCompleted = (current.elapsedSeconds / 60).coerceAtLeast(
            if (current.elapsedSeconds >= 30) 1 else 0
        )
        val subject = current.selectedSubject
        val modeTitle = current.selectedMode.title

        serviceScope.launch(Dispatchers.IO) {
            if (minutesCompleted > 0) {
                repository.logStudySession(subject, minutesCompleted, modeTitle)
            }
        }

        stateHolder.updateState {
            it.copy(
                isRunning = false,
                isPaused = false,
                remainingSeconds = it.selectedMode.focusMinutes * 60,
                elapsedSeconds = 0,
                blockerActive = false
            )
        }
        stopForeground(STOP_FOREGROUND_REMOVE)
        stopSelf()
    }

    private fun launchTicker() {
        tickerJob?.cancel()
        tickerJob = serviceScope.launch {
            while (true) {
                delay(1000L)
                val current = stateHolder.state.value
                if (!current.isRunning || current.isPaused) break

                if (current.selectedMode.isStopwatch) {
                    stateHolder.updateState { it.copy(elapsedSeconds = it.elapsedSeconds + 1) }
                } else {
                    val nextRemaining = (current.remainingSeconds - 1).coerceAtLeast(0)
                    stateHolder.updateState {
                        it.copy(
                            remainingSeconds = nextRemaining,
                            elapsedSeconds = it.elapsedSeconds + 1
                        )
                    }
                    if (nextRemaining == 0) {
                        // Session naturally finished
                        val minutes = current.selectedMode.focusMinutes
                        repository.logStudySession(current.selectedSubject, minutes, current.selectedMode.title)
                        stateHolder.updateState {
                            it.copy(
                                isRunning = false,
                                isPaused = false,
                                strictMode = false,
                                blockerActive = false,
                                remainingSeconds = it.selectedMode.focusMinutes * 60,
                                elapsedSeconds = 0
                            )
                        }
                        stopForeground(STOP_FOREGROUND_REMOVE)
                        stopSelf()
                        break
                    }
                }
                updateNotification()
            }
        }
    }

    private fun buildNotification(): Notification {
        val state = stateHolder.state.value
        val displaySeconds = if (state.selectedMode.isStopwatch) state.elapsedSeconds else state.remainingSeconds
        val hrs = displaySeconds / 3600
        val mins = (displaySeconds % 3600) / 60
        val secs = displaySeconds % 60
        val formatted = if (hrs > 0) {
            String.format("%02d:%02d:%02d", hrs, mins, secs)
        } else {
            String.format("%02d:%02d", mins, secs)
        }

        val intent = Intent(this, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_SINGLE_TOP
        }
        val pendingIntent = PendingIntent.getActivity(
            this,
            0,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val status = if (state.isPaused) "Paused" else if (state.strictMode) "Strict Shield ON" else "Locked In"

        return NotificationCompat.Builder(this, VajraApp.CHANNEL_FOCUS_TIMER)
            .setSmallIcon(android.R.drawable.ic_lock_idle_alarm)
            .setContentTitle("${state.selectedSubject.displayName} • $formatted")
            .setContentText("${state.selectedMode.title} ($status)")
            .setContentIntent(pendingIntent)
            .setOngoing(true)
            .setOnlyAlertOnce(true)
            .build()
    }

    private fun updateNotification() {
        val manager = getSystemService(Context.NOTIFICATION_SERVICE) as android.app.NotificationManager
        manager.notify(NOTIFICATION_ID, buildNotification())
    }

    override fun onDestroy() {
        tickerJob?.cancel()
        serviceScope.cancel()
        super.onDestroy()
    }

    companion object {
        const val NOTIFICATION_ID = 4041
        const val ACTION_START = "com.vajrajee.app.ACTION_START_TIMER"
        const val ACTION_PAUSE = "com.vajrajee.app.ACTION_PAUSE_TIMER"
        const val ACTION_RESUME = "com.vajrajee.app.ACTION_RESUME_TIMER"
        const val ACTION_STOP = "com.vajrajee.app.ACTION_STOP_TIMER"

        fun sendAction(context: Context, action: String) {
            val intent = Intent(context, FocusTimerService::class.java).apply {
                this.action = action
            }
            if (action == ACTION_START) {
                context.startForegroundService(intent)
            } else {
                context.startService(intent)
            }
        }
    }
}
