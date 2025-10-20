package com.example.simplerecorder

import android.content.Context
import android.net.Uri
import android.util.Log
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.google.firebase.ktx.Firebase
import com.google.firebase.storage.ktx.storage
import kotlinx.coroutines.tasks.await
import java.io.File

class AudioUploadWorker(appContext: Context, workerParams: WorkerParameters) :
    CoroutineWorker(appContext, workerParams) {

    companion object {
        const val KEY_FILE_URI = "FILE_URI"
        const val KEY_FILE_NAME = "FILE_NAME"
        const val KEY_MODEL_NAME = "MODEL_NAME" // Add new key
        private const val TAG = "AudioUploadWorker"
    }

    override suspend fun doWork(): Result {
        val fileUriString = inputData.getString(KEY_FILE_URI)
        val fileName = inputData.getString(KEY_FILE_NAME)
        // 1. Get the new model name
        val modelName = inputData.getString(KEY_MODEL_NAME) ?: "UnknownDevice"

        if (fileUriString.isNullOrEmpty() || fileName.isNullOrEmpty()) {
            Log.e(TAG, "Invalid input data: URI or Filename is null/empty")
            return Result.failure()
        }

        val fileUri = Uri.parse(fileUriString)
        Log.d(TAG, "Starting upload for $fileName from $modelName")

        try {
            // 2. Create the new, specific storage path
            val storageRef = Firebase.storage.reference.child("uploads/$modelName/$fileName")

            storageRef.putFile(fileUri).await()
            val downloadUrl = storageRef.downloadUrl.await()
            Log.d(TAG, "Upload success! Download URL: $downloadUrl")

            // 3. Delete local file after upload
            fileUri.path?.let { File(it).delete() }

            return Result.success()

        } catch (e: Exception) {
            Log.e(TAG, "Upload failed for $fileName", e)
            return Result.retry()
        }
    }
}