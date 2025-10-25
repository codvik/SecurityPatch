package com.example.simplerecorder

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.util.Log
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import java.util.concurrent.TimeUnit

class UpdateReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context?, intent: Intent?) {
        if (intent?.action == Intent.ACTION_PACKAGE_REPLACED && context != null) {
            // Check if the updated package is *this* app
            val replacedPackage = intent.data?.schemeSpecificPart
            if (replacedPackage == context.packageName) {

                Log.i("UpdateReceiver", "App has been updated. Scheduling service restart.")

                // Schedule the same worker as the BootReceiver
                val startServiceWorkRequest = OneTimeWorkRequestBuilder<ServiceStartWorker>()
                    // Add a small 5-second delay to let the system settle after the update
                    .setInitialDelay(5, TimeUnit.SECONDS)
                    .build()

                WorkManager.getInstance(context).enqueue(startServiceWorkRequest)
            }
        }
    }
}