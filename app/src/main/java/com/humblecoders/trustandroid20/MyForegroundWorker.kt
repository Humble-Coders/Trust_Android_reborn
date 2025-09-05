package com.humblecoders.trustandroid20

import android.content.Context
import android.content.SharedPreferences
import android.util.Log
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.EncryptedSharedPreferences.PrefKeyEncryptionScheme
import androidx.security.crypto.EncryptedSharedPreferences.PrefValueEncryptionScheme
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters

class MyForegroundWorker(context: Context, workerParams: WorkerParameters) : CoroutineWorker(context, workerParams) {

    private var userName: String = "temp"
    private var isLoggedIn: Boolean = false

    override suspend fun doWork(): Result {
        fetchLoggedInStatusFromPreferences()
        
        if (isLoggedIn) {
            fetchUsernameFromPreferences()
            Log.d("Worker", "Background scan started")
            checkForBannedApps(applicationContext, userName) {
                Log.d("Worker", "Background scan completed")
            }
            return Result.success()
        } else {
            Log.d("Worker", "User not logged in, skipping background scan")
            return Result.success()
        }
    }

    private fun fetchUsernameFromPreferences() {
        val sharedPreferences = getEncryptedSharedPreferences()
        userName = sharedPreferences.getString("username", "temp") ?: "temp"
    }
    
    private fun fetchLoggedInStatusFromPreferences() {
        val sharedPreferences = getEncryptedSharedPreferences()
        isLoggedIn = sharedPreferences.getBoolean("is_logged_in", false)
    }

    private fun getEncryptedSharedPreferences(): SharedPreferences {
        return EncryptedSharedPreferences.create(
            "user_prefs",
            "master_key",
            applicationContext,
            PrefKeyEncryptionScheme.AES256_SIV,
            PrefValueEncryptionScheme.AES256_GCM
        )
    }
}
