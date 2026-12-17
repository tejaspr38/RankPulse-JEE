package com.vajrajee.app.worker

import android.Manifest
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import androidx.core.app.ActivityCompat
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.hilt.work.HiltWorker
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.vajrajee.app.MainActivity
import com.vajrajee.app.VajraApp
import com.vajrajee.app.data.local.dao.QuoteDao
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject
import java.time.LocalDate

@HiltWorker
class DailyMotivationWorker @AssistedInject constructor(
    @Assisted private val context: Context,
    @Assisted params: WorkerParameters,
    private val quoteDao: QuoteDao
) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result {
        val quotes = quoteDao.getAllQuotesOnce()
        if (quotes.isEmpty()) return Result.success()

        val dayIndex = (LocalDate.now().toEpochDay() % quotes.size).toInt()
        val quote = quotes[dayIndex]

        if (ActivityCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            return Result.success()
        }

        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val pendingIntent = PendingIntent.getActivity(
            context,
            0,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(context, VajraApp.CHANNEL_DAILY_QUOTE)
            .setSmallIcon(android.R.drawable.ic_lock_idle_alarm)
            .setContentTitle("7:00 AM • RankPulse JEE Discipline")
            .setContentText(quote.text)
            .setStyle(NotificationCompat.BigTextStyle().bigText("\"${quote.text}\"\n— ${quote.author}"))
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)
            .build()

        NotificationManagerCompat.from(context).notify(1007, notification)
        return Result.success()
    }
}
