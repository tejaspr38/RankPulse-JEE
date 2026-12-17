package com.vajrajee.app

import android.app.Application
import android.app.NotificationChannel
import android.app.NotificationManager
import android.os.Build
import androidx.hilt.work.HiltWorkerFactory
import androidx.work.Configuration
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import com.vajrajee.app.data.repository.VajraRepository
import com.vajrajee.app.worker.DailyMotivationWorker
import dagger.hilt.android.HiltAndroidApp
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import java.time.Duration
import java.time.LocalDateTime
import java.util.concurrent.TimeUnit
import javax.inject.Inject

@HiltAndroidApp
class VajraApp : Application(), Configuration.Provider {

    @Inject lateinit var workerFactory: HiltWorkerFactory
    @Inject lateinit var repository: VajraRepository

    private val appScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    override val workManagerConfiguration: Configuration
        get() = Configuration.Builder()
            .setWorkerFactory(workerFactory)
            .build()

    override fun onCreate() {
        super.onCreate()
        createNotificationChannels()
        appScope.launch {
            repository.seedDatabaseIfNeeded()
        }
        scheduleDailyMotivation()
    }

    private fun createNotificationChannels() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val manager = getSystemService(NotificationManager::class.java)
            val timerChannel = NotificationChannel(
                CHANNEL_FOCUS_TIMER,
                "Focus Study Timer",
                NotificationManager.IMPORTANCE_LOW
            ).apply {
                description = "Persistent countdown for active JEE study sessions"
            }
            val quoteChannel = NotificationChannel(
                CHANNEL_DAILY_QUOTE,
                "7:00 AM Daily Discipline",
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description = "Daily morning motivation for JEE preparation"
            }
            manager.createNotificationChannel(timerChannel)
            manager.createNotificationChannel(quoteChannel)
        }
    }

    private fun scheduleDailyMotivation() {
        val now = LocalDateTime.now()
        var nextSevenAm = now.toLocalDate().atTime(7, 0)
        if (now.isAfter(nextSevenAm)) {
            nextSevenAm = nextSevenAm.plusDays(1)
        }
        val initialDelayMinutes = Duration.between(now, nextSevenAm).toMinutes()

        val request = PeriodicWorkRequestBuilder<DailyMotivationWorker>(24, TimeUnit.HOURS)
            .setInitialDelay(initialDelayMinutes, TimeUnit.MINUTES)
            .build()

        WorkManager.getInstance(this).enqueueUniquePeriodicWork(
            "daily_jee_motivation",
            ExistingPeriodicWorkPolicy.KEEP,
            request
        )
    }

    companion object {
        const val CHANNEL_FOCUS_TIMER = "vajra_focus_timer"
        const val CHANNEL_DAILY_QUOTE = "vajra_daily_quote"
    }
}
