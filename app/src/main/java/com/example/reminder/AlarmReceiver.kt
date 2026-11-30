package com.example.reminder

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.media.AudioAttributes
import android.media.RingtoneManager

class AlarmReceiver : BroadcastReceiver() {

    companion object {
        const val ACTION_FIRE = "com.example.reminder.FIRE"
        const val ACTION_DONE = "com.example.reminder.DONE"
        const val CHANNEL = "reminders_v1"
    }

    override fun onReceive(ctx: Context, intent: Intent) {
        val id = intent.getLongExtra("id", -1L)
        if (id < 0) return
        when (intent.action) {
            ACTION_FIRE -> fire(ctx, id)
            ACTION_DONE -> done(ctx, id)
        }
    }

    private fun fire(ctx: Context, id: Long) {
        val list = Store.load(ctx)
        val task = list.firstOrNull { it.id == id } ?: return

        if (task.daily) {
            task.done = false
            Store.save(ctx, list)
            Store.schedule(ctx, task)
        }

        val nm = ctx.getSystemService(NotificationManager::class.java)
        val channel = NotificationChannel(CHANNEL, "Reminders", NotificationManager.IMPORTANCE_HIGH)
        channel.setSound(
            RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM),
            AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_ALARM)
                .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                .build()
        )
        channel.enableVibration(true)
        nm.createNotificationChannel(channel)

        val open = PendingIntent.getActivity(
            ctx, 0, Intent(ctx, MainActivity::class.java),
            PendingIntent.FLAG_IMMUTABLE
        )
        val doneIntent = PendingIntent.getBroadcast(
            ctx, id.toInt(),
            Intent(ctx, AlarmReceiver::class.java).setAction(ACTION_DONE).putExtra("id", id),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val n = Notification.Builder(ctx, CHANNEL)
            .setSmallIcon(android.R.drawable.ic_lock_idle_alarm)
            .setContentTitle(task.title)
            .setContentText("Time ho gaya. Kaam khatam ho to Done dabao.")
            .setContentIntent(open)
            .setCategory(Notification.CATEGORY_ALARM)
            .addAction(Notification.Action.Builder(0, "Done", doneIntent).build())
            .build()
        n.flags = n.flags or Notification.FLAG_INSISTENT or Notification.FLAG_NO_CLEAR
        nm.notify(id.toInt(), n)
    }

    private fun done(ctx: Context, id: Long) {
        val list = Store.load(ctx)
        val task = list.firstOrNull { it.id == id } ?: return
        task.done = true
        Store.save(ctx, list)
        if (!task.daily) Store.cancel(ctx, id)
        ctx.getSystemService(NotificationManager::class.java).cancel(id.toInt())
    }
}

class BootReceiver : BroadcastReceiver() {
    override fun onReceive(ctx: Context, intent: Intent) {
        if (intent.action == Intent.ACTION_BOOT_COMPLETED) Store.rescheduleAll(ctx)
    }
}
