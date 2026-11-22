package com.ccx.islamic.kids.littledeenapp.util


import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent

class ReminderBroadcastReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        val isEarly = intent.getBooleanExtra(EXTRA_IS_EARLY, false)
        ReminderNotificationHelper.showRandomNotification(context, isEarly)
    }

    companion object {
        const val EXTRA_IS_EARLY = "extra_is_early"
    }
}