package com.humblecoders.trustandroid20

import android.content.Context
import android.util.Log
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.google.firebase.auth.FirebaseAuth

class BackgroundScanWorker(context: Context, workerParams: WorkerParameters) : CoroutineWorker(context, workerParams) {

    private var userName: String = "temp"
    private var isLoggedIn: Boolean = false

    override suspend fun doWork(): Result {
        // Check Firebase Auth state instead of SharedPreferences
        val currentUser = FirebaseAuth.getInstance().currentUser
        isLoggedIn = currentUser != null
        userName = currentUser?.email ?: "temp"
        
        Log.d("Worker", "Firebase currentUser: ${currentUser?.email}")
        Log.d("Worker", "isLoggedIn: $isLoggedIn")
        
        if (isLoggedIn && userName != "temp") {
            Log.d("Worker", "Background scan started for user: $userName")
            checkForBannedApps(applicationContext, userName) {
                Log.d("Worker", "Background scan completed")
            }
            return Result.success()
        } else {
            Log.d("Worker", "User not logged in, skipping background scan")
            return Result.success()
        }
    }

}
