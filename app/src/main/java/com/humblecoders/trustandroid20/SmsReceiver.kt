package com.humblecoders.trustandroid20

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.provider.Telephony
import android.util.Log
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import com.google.firebase.auth.FirebaseAuth
import java.util.concurrent.TimeUnit

class SmsReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action == Telephony.Sms.Intents.SMS_RECEIVED_ACTION) {
            Log.d("SmsReceiver", "Sms detected")
            handleWorkManager(context)
        }
    }

    private fun handleWorkManager(context: Context) {
        val currentUser = FirebaseAuth.getInstance().currentUser
        val isLoggedIn = currentUser != null
        Log.d("SmsReceiver", "Is logged in: $isLoggedIn")

        if (isLoggedIn) {
            val workRequest = PeriodicWorkRequestBuilder<BackgroundScanWorker>(60, TimeUnit.MINUTES).build()
            WorkManager.getInstance(context).enqueueUniquePeriodicWork(
                "BackgroundScanWorker",
                ExistingPeriodicWorkPolicy.REPLACE,
                workRequest
            )
            Log.d("SmsReceiver", "WorkManager task enqueued")
        } else {
            Log.d("SmsReceiver", "User is not logged in, WorkManager task not enqueued")
        }
    }
}