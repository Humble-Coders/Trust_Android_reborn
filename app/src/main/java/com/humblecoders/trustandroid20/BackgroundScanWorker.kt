package com.humblecoders.trustandroid20

import android.content.Context
import android.util.Log
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.google.firebase.auth.FirebaseAuth

class BackgroundScanWorker(context: Context, workerParams: WorkerParameters) : CoroutineWorker(context, workerParams) {

    override suspend fun doWork(): Result {
        return try {
            // Check Firebase Auth state instead of SharedPreferences
            val currentUser = FirebaseAuth.getInstance().currentUser
            val isLoggedIn = currentUser != null
            val userName = currentUser?.email ?: "temp"

            Log.d("BackgroundScanWorker", "Firebase currentUser: ${currentUser?.email}")
            Log.d("BackgroundScanWorker", "isLoggedIn: $isLoggedIn")

            if (isLoggedIn && userName != "temp") {
                Log.d("BackgroundScanWorker", "Background scan started for user: $userName")
                checkForBannedApps(applicationContext, userName) {
                    Log.d("BackgroundScanWorker", "Background scan completed")
                }
                Result.success()
            } else {
                Log.d("BackgroundScanWorker", "User not logged in, skipping background scan")
                Result.success()
            }
        } catch (e: Exception) {
            Log.e("BackgroundScanWorker", "Error in background scan", e)
            Result.retry()
        }
    }
}