// BootBroadcastReceiver.kt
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

class BootBroadcastReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        try {
            if (intent.action == Intent.ACTION_BOOT_COMPLETED) {
                Log.d("BootBroadcastReceiver", "Boot completed, checking user login status")
                val currentUser = FirebaseAuth.getInstance().currentUser
                val isLoggedIn = currentUser != null

                if (isLoggedIn) {
                    Log.d("BootBroadcastReceiver", "User logged in, scheduling background work")
                    // Enqueue the worker
                    val workRequest = PeriodicWorkRequestBuilder<BackgroundScanWorker>(60, TimeUnit.MINUTES).build()
                    WorkManager.getInstance(context).enqueueUniquePeriodicWork(
                        "BackgroundScanWorker",
                        ExistingPeriodicWorkPolicy.REPLACE,
                        workRequest
                    )
                    Log.d("BootBroadcastReceiver", "Background work scheduled successfully")
                } else {
                    Log.d("BootBroadcastReceiver", "User not logged in, skipping work scheduling")
                }
            }
        } catch (e: Exception) {
            Log.e("BootBroadcastReceiver", "Error in boot receiver", e)
        }
    }
}