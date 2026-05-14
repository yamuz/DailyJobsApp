package com.dailyjobs.app

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat

class NotificationReceiver : BroadcastReceiver() {

    companion object {
        const val CHANNEL_ID = "daily_jobs_channel"

        fun createNotificationChannel(context: Context) {
            val importance = NotificationManager.IMPORTANCE_HIGH
            val channel = NotificationChannel(
                CHANNEL_ID,
                context.getString(R.string.notification_channel_name),
                importance
            ).apply {
                description = context.getString(R.string.notification_channel_desc)
                enableVibration(true)
                enableLights(true)
            }
            val notificationManager =
                context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            notificationManager.createNotificationChannel(channel)
        }
    }

    override fun onReceive(context: Context, intent: Intent) {
        when (intent.action) {
            Intent.ACTION_BOOT_COMPLETED -> {
                // Reschedule all alarms after device reboot
                AlarmScheduler.rescheduleAllJobs(context)
            }
            "com.dailyjobs.app.NOTIFICATION_ACTION" -> {
                val jobId = intent.getIntExtra("job_id", -1)
                val jobName = intent.getStringExtra("job_name") ?: context.getString(R.string.job_name_label)

                if (jobId == -1) return

                // Show the notification
                showNotification(context, jobId, jobName)

                // Reschedule for the next day (since setExactAndAllowWhileIdle doesn't repeat)
                val repository = JobRepository(context)
                val job = repository.getAllJobs().find { it.id == jobId }
                job?.let { AlarmScheduler.scheduleJob(context, it) }
            }
        }
    }

    private fun showNotification(context: Context, jobId: Int, jobName: String) {
        // Ensure channel exists
        createNotificationChannel(context)

        // Tap notification → open app
        val openAppIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        }
        val pendingOpenApp = PendingIntent.getActivity(
            context,
            jobId,
            openAppIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_popup_reminder)
            .setContentTitle(context.getString(R.string.notification_title))
            .setContentText(context.getString(R.string.notification_text, jobName))
            .setStyle(
                NotificationCompat.BigTextStyle()
                    .bigText(context.getString(R.string.notification_big_text, context.getString(R.string.bell_emoji), jobName))
            )
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setCategory(NotificationCompat.CATEGORY_REMINDER)
            .setAutoCancel(true)
            .setContentIntent(pendingOpenApp)
            .setDefaults(NotificationCompat.DEFAULT_ALL)
            .build()

        try {
            NotificationManagerCompat.from(context).notify(jobId, notification)
        } catch (e: SecurityException) {
            // POST_NOTIFICATIONS permission not granted — no-op
        }
    }
}
