package com.humblecoders.trustandroid20

import android.app.job.JobParameters
import android.app.job.JobService
import android.util.Log
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import java.util.concurrent.TimeUnit

class DailyWorkSchedulerService : JobService() {
    override fun onStartJob(params: JobParameters?): Boolean {
        Log.d("DailyWorkScheduler", "Job started, scheduling BackgroundScanWorker task")

        // Schedule your BackgroundScanWorker to run every 60 mins
        val workRequest = PeriodicWorkRequestBuilder<BackgroundScanWorker>(60, TimeUnit.MINUTES).build()

        WorkManager.getInstance(applicationContext).enqueueUniquePeriodicWork(
            "BackgroundScanWorker",
            ExistingPeriodicWorkPolicy.REPLACE,  // Keep the existing work, if any
            workRequest
        )

        // Finish the job immediately after scheduling the WorkManager
        jobFinished(params, false)
        return true
    }

    override fun onStopJob(params: JobParameters?): Boolean {
        return true  // Reschedule if job is interrupted
    }
}
