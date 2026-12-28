package com.example.data

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.Data
import androidx.work.ExistingWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.File
import java.io.FileOutputStream
import java.util.concurrent.TimeUnit

/**
 * Downloads the mushaf in small batches on unmetered networks.
 * Each batch is a separate WorkManager job so work can resume after app/process restarts.
 */
class QuranPreloadWorker(
    appContext: Context,
    params: WorkerParameters
) : CoroutineWorker(appContext, params) {

    private val client = OkHttpClient.Builder()
        .callTimeout(90, TimeUnit.SECONDS)
        .build()

    override suspend fun doWork(): Result = withContext(Dispatchers.IO) {
        val start = inputData.getInt(KEY_START, 1).coerceIn(1, 604)
        val end = (start + BATCH_SIZE - 1).coerceAtMost(604)
        val directory = File(applicationContext.filesDir, "quran_pages")
        if (!directory.exists() && !directory.mkdirs()) return@withContext Result.retry()

        for (page in start..end) {
            val target = File(directory, "page_$page.png")
            if (target.exists() && target.length() > 0L) continue

            val temp = File(directory, "page_$page.tmp")
            val urls = listOf(
                QuranData.getPrimaryImageUrl(page),
                QuranData.getFallbackImageUrl(page)
            )
            var downloaded = false
            for (url in urls) {
                try {
                    val request = Request.Builder().url(url).build()
                    client.newCall(request).execute().use { response ->
                        if (response.isSuccessful) {
                            val body = response.body ?: return@use
                            temp.outputStream().use { output -> body.byteStream().copyTo(output) }
                            if (temp.length() > 0L) {
                                if (target.exists()) target.delete()
                                downloaded = temp.renameTo(target)
                            }
                        }
                    }
                } catch (_: Exception) {
                    // Try the independent mirror before retrying this batch.
                }
                if (downloaded) break
                temp.delete()
            }
            if (!downloaded) return@withContext Result.retry()
        }

        if (end < 604) {
            val nextStart = end + 1
            val next = OneTimeWorkRequestBuilder<QuranPreloadWorker>()
                .setInputData(Data.Builder().putInt(KEY_START, nextStart).build())
                .setConstraints(
                    androidx.work.Constraints.Builder()
                        .setRequiredNetworkType(androidx.work.NetworkType.UNMETERED)
                        .build()
                )
                .build()
            WorkManager.getInstance(applicationContext).enqueueUniqueWork(
                "quran-page-preload-$nextStart",
                ExistingWorkPolicy.KEEP,
                next
            )
        }
        Result.success()
    }

    companion object {
        const val KEY_START = "start_page"
        private const val BATCH_SIZE = 20
    }
}
