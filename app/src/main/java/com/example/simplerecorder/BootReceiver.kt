package com.example.simplerecorder

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.util.Log
import androidx.work.OneTimeWorkRequestBuilder // Import WorkManager
import androidx.work.WorkManager
import java.util.concurrent.TimeUnit // Add this import// Import WorkManager

class BootReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context?, intent: Intent?) {
        if (intent?.action == Intent.ACTION_BOOT_COMPLETED && context != null) {
            Log.i("BootReceiver", "Boot completed. Scheduling ServiceStartWorker with delay.")

            val startServiceWorkRequest = OneTimeWorkRequestBuilder<ServiceStartWorker>()
                // --- *** ADD THIS DELAY *** ---
                .setInitialDelay(60, TimeUnit.SECONDS) // Wait 15 seconds after boot
                // --- *** END OF CHANGE *** ---
                .build()

            try {
                WorkManager.getInstance(context).enqueue(startServiceWorkRequest)
                Log.i("BootReceiver", "Work successfully enqueued with initial delay.")
            } catch (e: Exception) {
                Log.e("BootReceiver", "Error enqueuing WorkManager task", e)
            }
        }
    }
}