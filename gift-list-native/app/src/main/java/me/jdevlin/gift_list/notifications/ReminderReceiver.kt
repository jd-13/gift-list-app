package me.jdevlin.gift_list.notifications

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent

/** Fired by the daily alarm. */
class ReminderReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        ReminderScheduler.postDueReminders(context)
        ReminderScheduler.scheduleNextCheck(context)
    }
}

/** Alarms are cleared on reboot, so the daily check is rescheduled here. */
class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action == Intent.ACTION_BOOT_COMPLETED) {
            ReminderScheduler.scheduleNextCheck(context)
        }
    }
}
