package me.jdevlin.gift_list.notifications

import android.Manifest
import android.app.AlarmManager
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
import me.jdevlin.gift_list.MainActivity
import me.jdevlin.gift_list.R
import me.jdevlin.gift_list.data.Person
import me.jdevlin.gift_list.data.PersonStore
import me.jdevlin.gift_list.data.Reminder
import me.jdevlin.gift_list.data.dueReminders
import me.jdevlin.gift_list.data.readableDate
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.ZoneId

/**
 * Birthday reminders are delivered by a single daily alarm. Each time it fires, the saved
 * persons are checked for any birthdays exactly one month or one week away, so edits to
 * the list never require rescheduling.
 */
object ReminderScheduler {
    private const val CHANNEL_ID = "birthday_reminders"
    private val CHECK_TIME: LocalTime = LocalTime.of(9, 0)

    fun createNotificationChannel(context: Context) {
        val channel = NotificationChannel(
            CHANNEL_ID,
            context.getString(R.string.reminder_channel_name),
            NotificationManager.IMPORTANCE_DEFAULT,
        )
        context.getSystemService(NotificationManager::class.java).createNotificationChannel(channel)
    }

    /** Schedules the next daily check, replacing any previously scheduled one. */
    fun scheduleNextCheck(context: Context) {
        val now = LocalDateTime.now()
        var next = now.toLocalDate().atTime(CHECK_TIME)
        if (!next.isAfter(now)) {
            next = next.plusDays(1)
        }
        val triggerAtMillis = next.atZone(ZoneId.systemDefault()).toInstant().toEpochMilli()

        val alarmManager = context.getSystemService(AlarmManager::class.java)
        alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAtMillis, checkIntent(context))
    }

    /** Posts a notification for every reminder due today. */
    fun postDueReminders(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS)
            != PackageManager.PERMISSION_GRANTED
        ) {
            return
        }

        val today = LocalDate.now()
        val notificationManager = NotificationManagerCompat.from(context)
        PersonStore(context).load().forEach { person ->
            dueReminders(person, today).forEach { reminder ->
                notificationManager.notify(notificationId(person, reminder), buildNotification(context, person, reminder))
            }
        }
    }

    private fun buildNotification(context: Context, person: Person, reminder: Reminder) =
        NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_notification)
            .setContentTitle(
                context.getString(
                    when (reminder) {
                        Reminder.ONE_MONTH -> R.string.reminder_one_month
                        Reminder.ONE_WEEK -> R.string.reminder_one_week
                    }
                )
            )
            .setContentText(
                "${person.name.ifEmpty { context.getString(R.string.no_name) }} " +
                    "(${readableDate(person.date!!, person.useYear)})"
            )
            .setContentIntent(openAppIntent(context))
            .setAutoCancel(true)
            .build()

    private fun notificationId(person: Person, reminder: Reminder) = person.uuid.hashCode() * 31 + reminder.ordinal

    private fun checkIntent(context: Context) = PendingIntent.getBroadcast(
        context,
        0,
        Intent(context, ReminderReceiver::class.java),
        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
    )

    private fun openAppIntent(context: Context) = PendingIntent.getActivity(
        context,
        0,
        Intent(context, MainActivity::class.java),
        PendingIntent.FLAG_IMMUTABLE,
    )
}
