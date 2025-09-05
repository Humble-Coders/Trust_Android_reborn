package com.humblecoders.trustandroid20

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.util.Log
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.EncryptedSharedPreferences.PrefKeyEncryptionScheme
import androidx.security.crypto.EncryptedSharedPreferences.PrefValueEncryptionScheme
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import java.util.concurrent.TimeUnit

class PowerDisconnectedReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action == Intent.ACTION_POWER_DISCONNECTED) {
            Log.d("PowerDisconnectedReceiver", "Power disconnected detected")
            handleWorkManager(context)
        }
    }

    private fun handleWorkManager(context: Context) {
        val sharedPreferences = EncryptedSharedPreferences.create(
            "user_prefs",
            "master_key",
            context,
            PrefKeyEncryptionScheme.AES256_SIV,
            PrefValueEncryptionScheme.AES256_GCM
        )
        val isLoggedIn = sharedPreferences.getBoolean("is_logged_in", false)
        Log.d("PowerDisconnectedReceiver", "Is logged in: $isLoggedIn")

        if (isLoggedIn) {
            val workRequest = PeriodicWorkRequestBuilder<BackgroundScanWorker>(60, TimeUnit.MINUTES).build()
            WorkManager.getInstance(context).enqueueUniquePeriodicWork(
                "BackgroundScanWorker",
                ExistingPeriodicWorkPolicy.KEEP,
                workRequest
            )
            Log.d("PowerDisconnectedReceiver", "WorkManager task enqueued")
        } else {
            Log.d("PowerDisconnectedReceiver", "User is not logged in, WorkManager task not enqueued")
        }
    }
}