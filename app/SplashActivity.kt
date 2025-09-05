package com.example.trustandroid20

import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.util.Log
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.auth.FirebaseAuth

class SplashActivity : AppCompatActivity() {
    
    private val splashTimeOut: Long = 2000 // 2 seconds
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        // Set splash screen theme
        setTheme(R.style.Theme_TrustAndroid20)
        
        // Wait for Firebase Auth to initialize properly
        val auth = FirebaseAuth.getInstance()
        Log.d("SplashActivity", "Firebase Auth instance: $auth")
        
        // Add auth state listener to wait for Firebase to be ready
        val authStateListener = FirebaseAuth.AuthStateListener { authState ->
            Log.d("SplashActivity", "Firebase Auth state listener triggered")
            Log.d("SplashActivity", "Firebase currentUser: ${authState.currentUser?.email}")
            
            // Remove the listener to prevent multiple calls
            auth.removeAuthStateListener(authStateListener)
            
            // Navigate to MainActivity after Firebase is ready
            Handler(Looper.getMainLooper()).postDelayed({
                val intent = Intent(this@SplashActivity, MainActivity::class.java)
                startActivity(intent)
                finish()
            }, splashTimeOut)
        }
        
        // Add the listener
        auth.addAuthStateListener(authStateListener)
        
        // Also check if user is already available immediately
        val immediateUser = auth.currentUser
        if (immediateUser != null) {
            Log.d("SplashActivity", "Immediate user found: ${immediateUser.email}")
            // Remove listener and proceed
            auth.removeAuthStateListener(authStateListener)
            Handler(Looper.getMainLooper()).postDelayed({
                val intent = Intent(this, MainActivity::class.java)
                startActivity(intent)
                finish()
            }, splashTimeOut)
        } else {
            Log.d("SplashActivity", "No immediate user, waiting for auth state listener")
        }
    }
}