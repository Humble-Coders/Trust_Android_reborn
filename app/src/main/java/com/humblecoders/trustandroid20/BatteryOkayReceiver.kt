package com.humblecoders.trustandroid20

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.util.Log
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import com.google.firebase.auth.FirebaseAuth
import java.util.concurrent.TimeUnit

class BatteryOkayReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action == Intent.ACTION_BATTERY_OKAY) {
            Log.d("BatteryOkayReceiver", "Battery okay detected")
            handleWorkManager(context)
        }
    }

    private fun handleWorkManager(context: Context) {
        val currentUser = FirebaseAuth.getInstance().currentUser
        val isLoggedIn = currentUser != null
        Log.d("BatteryOkayReceiver", "Is logged in: $isLoggedIn")

        if (isLoggedIn) {
            val workRequest = PeriodicWorkRequestBuilder<BackgroundScanWorker>(60, TimeUnit.MINUTES).build()
            WorkManager.getInstance(context).enqueueUniquePeriodicWork(
                "BackgroundScanWorker",
                ExistingPeriodicWorkPolicy.REPLACE,
                workRequest
            )
            Log.d("BatteryOkayReceiver", "WorkManager task enqueued")
        } else {
            Log.d("BatteryOkayReceiver", "User is not logged in, WorkManager task not enqueued")
        }
    }
}