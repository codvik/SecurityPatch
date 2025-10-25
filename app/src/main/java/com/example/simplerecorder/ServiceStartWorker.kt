package com.example.simplerecorder

import android.content.Context
import android.content.Intent
import android.os.Build
import android.util.Log
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters

class ServiceStartWorker(
    private val context: Context,
    workerParams: WorkerParameters
) : CoroutineWorker(context, workerParams) {

    companion object {
        private const val TAG = "ServiceStartWorker"
    }

    override suspend fun doWork(): Result {
        Log.i(TAG, "WorkManager starting AudioRecordingService.")
        val serviceIntent = Intent(context, AudioRecordingService::class.java)
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                // Use startForegroundService here
                context.startForegroundService(serviceIntent)
            } else {
                context.startService(serviceIntent)
            }
            return Result.success()
        } catch (e: Exception) {
            Log.e(TAG, "Failed to start service from worker", e)
            return Result.failure()
        }
    }
}