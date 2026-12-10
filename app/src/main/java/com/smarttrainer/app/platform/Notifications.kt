package com.smarttrainer.app.platform

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.ExistingWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import androidx.work.workDataOf
import com.smarttrainer.app.MainActivity
import com.smarttrainer.app.R
import java.util.Calendar
import java.util.concurrent.TimeUnit

object Notifications {
    const val CH_TIMER = "rest_timer"
    const val CH_REMIND = "reminders"
    private const val WORK_REST = "rest_done"
    private const val WORK_REMIND = "daily_reminder"

    fun createChannels(context: Context) {
        if (Build.VERSION.SDK_INT < 26) return
        val nm = context.getSystemService(NotificationManager::class.java)
        nm.createNotificationChannel(NotificationChannel(CH_TIMER, context.getString(R.string.channel_timer), NotificationManager.IMPORTANCE_HIGH))
        nm.createNotificationChannel(NotificationChannel(CH_REMIND, context.getString(R.string.channel_reminders), NotificationManager.IMPORTANCE_DEFAULT))
    }

    fun canPost(context: Context) = Build.VERSION.SDK_INT < 33 ||
        ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED

    fun post(context: Context, channel: String, id: Int, title: String, text: String) {
        if (!canPost(context)) return
        val pi = PendingIntent.getActivity(
            context, id, Intent(context, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP),
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT,
        )
        val n = NotificationCompat.Builder(context, channel)
            .setSmallIcon(R.drawable.ic_stat_timer)
            .setContentTitle(title).setContentText(text)
            .setContentIntent(pi).setAutoCancel(true)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .build()
        if (Build.VERSION.SDK_INT >= 33 &&
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
        ) return
        try { NotificationManagerCompat.from(context).notify(id, n) } catch (_: SecurityException) { }
    }

    /** Schedules a "rest finished" notification for when the app is in background or the screen is off. */
    fun scheduleRestDone(context: Context, delayMs: Long, title: String, text: String) {
        val req = OneTimeWorkRequestBuilder<RestDoneWorker>()
            .setInitialDelay(delayMs.coerceAtLeast(0), TimeUnit.MILLISECONDS)
            .setInputData(workDataOf("t" to title, "x" to text))
            .build()
        WorkManager.getInstance(context).enqueueUniqueWork(WORK_REST, ExistingWorkPolicy.REPLACE, req)
    }

    fun cancelRestDone(context: Context) = WorkManager.getInstance(context).cancelUniqueWork(WORK_REST)

    fun scheduleReminder(context: Context, hour: Int) {
        val now = Calendar.getInstance()
        val next = (now.clone() as Calendar).apply {
            set(Calendar.HOUR_OF_DAY, hour); set(Calendar.MINUTE, 0); set(Calendar.SECOND, 0)
            if (before(now)) add(Calendar.DAY_OF_YEAR, 1)
        }
        val req = PeriodicWorkRequestBuilder<ReminderWorker>(1, TimeUnit.DAYS)
            .setInitialDelay(next.timeInMillis - now.timeInMillis, TimeUnit.MILLISECONDS)
            .build()
        WorkManager.getInstance(context).enqueueUniquePeriodicWork(WORK_REMIND, ExistingPeriodicWorkPolicy.UPDATE, req)
    }

    fun cancelReminder(context: Context) = WorkManager.getInstance(context).cancelUniqueWork(WORK_REMIND)
}

class RestDoneWorker(ctx: Context, params: WorkerParameters) : CoroutineWorker(ctx, params) {
    override suspend fun doWork(): Result {
        Notifications.post(applicationContext, Notifications.CH_TIMER, 1001,
            inputData.getString("t") ?: "", inputData.getString("x") ?: "")
        return Result.success()
    }
}

class ReminderWorker(ctx: Context, params: WorkerParameters) : CoroutineWorker(ctx, params) {
    override suspend fun doWork(): Result {
        val c = applicationContext
        Notifications.post(c, Notifications.CH_REMIND, 1002, c.getString(R.string.reminder_title), c.getString(R.string.reminder_text))
        return Result.success()
    }
}
