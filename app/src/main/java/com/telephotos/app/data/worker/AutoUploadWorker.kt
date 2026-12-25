package com.telephotos.app.data.worker

import android.content.Context
import androidx.work.*
import com.telephotos.app.data.local.AppDatabase
import com.telephotos.app.data.local.MediaEntity
import com.telephotos.app.data.telegram.TelegramRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.util.concurrent.TimeUnit

class AutoUploadWorker(
    private val context: Context,
    workerParams: WorkerParameters
) : CoroutineWorker(context, workerParams) {

    override suspend fun doWork(): Result = withContext(Dispatchers.IO) {
        try {
            val token = inputData.getString(KEY_BOT_TOKEN) ?: return@withContext Result.failure()
            val channelId = inputData.getString(KEY_CHANNEL_ID) ?: return@withContext Result.failure()
            
            val repo = TelegramRepository(context)
            repo.initialize(token)
            
            // In a real app, query MediaStore for new files not yet uploaded
            // For MVP, this serves as the WorkManager scaffold
            
            Result.success()
        } catch (e: Exception) {
            Result.retry()
        }
    }

    companion object {
        const val WORK_NAME = "auto_upload_work"
        const val KEY_BOT_TOKEN = "bot_token"
        const val KEY_CHANNEL_ID = "channel_id"

        fun schedule(context: Context, token: String, channelId: String, wifiOnly: Boolean, chargingOnly: Boolean) {
            val constraints = Constraints.Builder()
                .setRequiredNetworkType(if (wifiOnly) NetworkType.UNMETERED else NetworkType.CONNECTED)
                .setRequiresCharging(chargingOnly)
                .build()

            val data = workDataOf(
                KEY_BOT_TOKEN to token,
                KEY_CHANNEL_ID to channelId
            )

            val request = PeriodicWorkRequestBuilder<AutoUploadWorker>(15, TimeUnit.MINUTES)
                .setConstraints(constraints)
                .setInputData(data)
                .build()

            WorkManager.getInstance(context).enqueueUniquePeriodicWork(
                WORK_NAME,
                ExistingPeriodicWorkPolicy.UPDATE,
                request
            )
        }
    }
}
