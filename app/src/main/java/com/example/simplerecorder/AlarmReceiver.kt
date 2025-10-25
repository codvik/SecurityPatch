package com.example.simplerecorder

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.util.Log
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager

class AlarmReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context?, intent: Intent?) {
        Log.i("AlarmReceiver", "Alarm triggered. Scheduling service start.")
        if (context != null) {
            // We don't need to check if it's running. Just schedule the
            // worker. WorkManager is smart enough to handle queuing.
            val startServiceWorkRequest = OneTimeWorkRequestBuilder<ServiceStartWorker>()
                .build()
            WorkManager.getInstance(context).enqueue(startServiceWorkRequest)
        }
    }
}