package com.humblecoders.trustandroid20

import android.app.job.JobInfo
import android.app.job.JobScheduler
import android.annotation.SuppressLint
import android.app.admin.DevicePolicyManager
import android.content.ActivityNotFoundException
import android.content.ComponentName
import android.content.Intent
import android.content.pm.PackageInfo
import android.os.Build
import android.os.Bundle
import android.util.Log
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.EncryptedSharedPreferences.PrefKeyEncryptionScheme
import androidx.security.crypto.EncryptedSharedPreferences.PrefValueEncryptionScheme
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.*
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.humblecoders.trustandroid20.ui.BannedAppsList
import com.humblecoders.trustandroid20.ui.DeveloperDetailsScreen
import com.humblecoders.trustandroid20.ui.HomeScreen
import com.humblecoders.trustandroid20.ui.HomeScreenUI
import com.humblecoders.trustandroid20.ui.ShowAllBannedAppsScreen
import com.google.firebase.FirebaseApp
import kotlinx.coroutines.launch
import android.content.Context
import android.content.SharedPreferences
import android.content.pm.PackageManager
import android.net.ConnectivityManager
import android.net.Uri
import android.os.PowerManager
import android.provider.Settings
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatDelegate
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.core.content.ContextCompat
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import com.humblecoders.trustandroid20.ui.AdminScreen
import com.humblecoders.trustandroid20.ui.theme.TrustAndroid20Theme
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import kotlinx.coroutines.tasks.await
import java.util.concurrent.TimeUnit

@Suppress("OVERRIDE_DEPRECATION")
class MainActivity : ComponentActivity() {

    companion object {
        private var sharedPreferences: SharedPreferences? = null
        
        fun getSharedPreferences(): SharedPreferences? = sharedPreferences
        
        fun setSharedPreferences(prefs: SharedPreferences) {
            sharedPreferences = prefs
        }
    }

    private val requestPermissionLauncher =
        registerForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) { permissions ->
            if (permissions[android.Manifest.permission.POST_NOTIFICATIONS] == true) {
                // Permissions granted
            } else {
                Toast.makeText(this, "Permission not granted", Toast.LENGTH_SHORT).show()
            }
        }

    private val deviceAdminLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == RESULT_OK) {
            Toast.makeText(this, "Device Admin Enabled", Toast.LENGTH_SHORT).show()
            proceedToApp()
        } else {
            Toast.makeText(this, "Device Admin Enabling Failed", Toast.LENGTH_SHORT).show()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Enforce light theme
        AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO)

        // Initialize EncryptedSharedPreferences
        val prefs = EncryptedSharedPreferences.create(
            "user_prefs",
            "master_key",
            this,
            PrefKeyEncryptionScheme.AES256_SIV,
            PrefValueEncryptionScheme.AES256_GCM
        )
        setSharedPreferences(prefs)
        requestPermissions()
        openAutoStartSetting(this)
        //scheduleDailyJob(this)

        val pm = getSystemService(POWER_SERVICE) as PowerManager
        val packageName = packageName
        if (!pm.isIgnoringBatteryOptimizations(packageName)) {
            val intent = Intent(Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS)
            intent.data = Uri.parse("package:$packageName")
            startActivity(intent)
        }



        enableEdgeToEdge()

        try {
            FirebaseApp.initializeApp(this)
        } catch (e: Exception) {
            Log.e("FirebaseError", "Failed to initialize Firebase", e)
        }

        // Check if device admin is enabled
        val devicePolicyManager = getSystemService(DEVICE_POLICY_SERVICE) as DevicePolicyManager
        val componentName = ComponentName(this, MyDeviceAdminReceiver::class.java)
        if (!devicePolicyManager.isAdminActive(componentName)) {
            requestDeviceAdmin()
        } else {
            proceedToApp()
        }
    }

    private fun requestDeviceAdmin() {
        val deviceAdminComponent = ComponentName(this, MyDeviceAdminReceiver::class.java)
        val intent = Intent(DevicePolicyManager.ACTION_ADD_DEVICE_ADMIN).apply {
            putExtra(DevicePolicyManager.EXTRA_DEVICE_ADMIN, deviceAdminComponent)
            putExtra(DevicePolicyManager.EXTRA_ADD_EXPLANATION, "Your explanation here")
        }
        deviceAdminLauncher.launch(intent)
    }

    private fun requestPermissions() {
        val permissionsToRequest = mutableListOf<String>()

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            permissionsToRequest.add(android.Manifest.permission.POST_NOTIFICATIONS)
        }

        permissionsToRequest.add(android.Manifest.permission.RECEIVE_SMS)
        permissionsToRequest.add(android.Manifest.permission.READ_SMS)

        if (permissionsToRequest.any { ContextCompat.checkSelfPermission(this, it) != PackageManager.PERMISSION_GRANTED }) {
            requestPermissionLauncher.launch(permissionsToRequest.toTypedArray())
        }
    }



    fun openAutoStartSetting(context: Context) {
        val prefs = getSharedPreferences() ?: return
        val autoStart = prefs.getBoolean("auto_start", false)
        if (autoStart) {
            return
        }

        try {
            val intent = Intent()
            when (Build.MANUFACTURER.lowercase()) {
                "xiaomi" -> intent.component = ComponentName(
                    "com.miui.securitycenter",
                    "com.miui.permcenter.autostart.AutoStartManagementActivity"
                )
                "oppo" -> intent.component = ComponentName(
                    "com.coloros.safecenter",
                    "com.coloros.safecenter.permission.startup.StartupAppListActivity"
                )
                "vivo" -> intent.component = ComponentName(
                    "com.vivo.permissionmanager",
                    "com.vivo.permissionmanager.activity.BgStartUpManagerActivity"
                )
                "huawei" -> intent.component = ComponentName(
                    "com.huawei.systemmanager",
                    "com.huawei.systemmanager.startupmgr.ui.StartupNormalAppListActivity"
                )
                "realme" -> intent.component = ComponentName(
                    "com.coloros.safecenter",
                    "com.coloros.safecenter.permission.startup.StartupAppListActivity"
                )
                else -> return // Do nothing if the brand is none of the given
            }
            context.startActivity(intent)
        } catch (e: ActivityNotFoundException) {
            // If the specific activity is not found, show a message or guide
            Toast.makeText(context, "Please enable auto-start in your phone settings.", Toast.LENGTH_LONG).show()
        }
    }



    private fun proceedToApp() {
        val prefs = getSharedPreferences() ?: return
        val username = prefs.getString("username", "temp")
        Globalvariable.username = username ?: "temp"

        setContent {
            TrustAndroid20Theme {
                MainApp(prefs)
            }
        }
    }
}
fun scheduleDailyJob(context: Context) {
    val jobScheduler = context.getSystemService(Context.JOB_SCHEDULER_SERVICE) as JobScheduler
    val componentName = ComponentName(context, DailyWorkSchedulerService::class.java)

    val jobInfo = JobInfo.Builder(1, componentName)
        .setRequiredNetworkType(JobInfo.NETWORK_TYPE_ANY) // Require network if necessary
        .setPersisted(true) // Ensure job persists after reboot
        .setPeriodic(60 * 60 * 1000) // Schedule job every 20 minutes
        .build()

    jobScheduler.schedule(jobInfo)
}
@Composable
fun MainApp(sharedPreferences: SharedPreferences) {
    val navController = rememberNavController()
    var bannedAppsList by remember { mutableStateOf<List<PackageInfo>>(emptyList()) }
    var allBannedApps by remember { mutableStateOf<List<Pair<String, String>>>(emptyList()) }
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()

    // Use Firebase Auth state listener for proper async handling
    var currentUser by remember { mutableStateOf<FirebaseUser?>(null) }
    var isLoading by remember { mutableStateOf(true) }
    
    LaunchedEffect(Unit) {
        Log.d("MainActivity", "Setting up Firebase Auth state listener")
        val auth = FirebaseAuth.getInstance()
        Log.d("MainActivity", "Firebase Auth instance: $auth")
        
        // Check current user immediately first
        val immediateUser = auth.currentUser
        Log.d("MainActivity", "Immediate currentUser: ${immediateUser?.email}")
        
        if (immediateUser != null) {
            Log.d("MainActivity", "Immediate user found: ${immediateUser.email}")
            currentUser = immediateUser
            isLoading = false
        } else {
            Log.d("MainActivity", "No immediate user found, setting up listener")
        }
        
        val authStateListener = FirebaseAuth.AuthStateListener { authState ->
            Log.d("MainActivity", "Firebase Auth state listener triggered")
            Log.d("MainActivity", "Auth state currentUser: ${authState.currentUser?.email}")
            currentUser = authState.currentUser
            isLoading = false
            Log.d("MainActivity", "Updated currentUser: ${currentUser?.email}")
            Log.d("MainActivity", "Updated isLoading: $isLoading")
        }
        
        auth.addAuthStateListener(authStateListener)
    }
    
    val email = currentUser?.email ?: ""
    val isLoggedIn = currentUser != null
    
    Log.d("MainActivity", "Firebase currentUser: ${currentUser?.email}")
    Log.d("MainActivity", "isLoggedIn: $isLoggedIn")
    Log.d("MainActivity", "email: '$email'")
    Log.d("MainActivity", "isLoading: $isLoading")

    // Show loading screen while checking Firebase Auth
    if (isLoading) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xFF2E3B55)),
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                CircularProgressIndicator(color = Color.White)
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = "Loading...",
                    color = Color.White,
                    fontSize = 16.sp
                )
            }
        }
    } else {
        // Calculate start destination after loading is complete
    val startDestination = when {
            isLoggedIn && email.isNotBlank() -> "firstScreen/$email"
        else -> "loginScreen"
    }
        
        Log.d("MainActivity", "Final startDestination: $startDestination")
        Log.d("MainActivity", "Final isLoggedIn: $isLoggedIn")
        Log.d("MainActivity", "Final email: '$email'")
        
        // Handle navigation when auth state changes
        LaunchedEffect(isLoggedIn, email) {
            if (isLoggedIn && email.isNotBlank()) {
                Log.d("MainActivity", "Auth state changed - navigating to firstScreen/$email")
                navController.navigate("firstScreen/$email") {
                    popUpTo("loginScreen") { inclusive = true }
                }
            } else if (!isLoggedIn) {
                Log.d("MainActivity", "User not logged in, navigating to loginScreen")
                navController.navigate("loginScreen") {
                    popUpTo("firstScreen") { inclusive = true }
                }
            }
        }

    NavHost(navController = navController, startDestination = startDestination) {
        composable("loginScreen") {
            LoginScreen(authViewModel = AuthViewModel(), sharedPreferences = sharedPreferences) { email ->
                Log.d("Navigation", "LoginScreen callback - Email: '$email'")
                Log.d("Navigation", "LoginScreen callback - Email length: ${email.length}")
                Log.d("Navigation", "LoginScreen callback - Email is blank: ${email.isBlank()}")
                if (email.isNotBlank()) {
                    Log.d("Navigation", "Navigating to firstScreen with email: '$email'")
                    navController.navigate("firstScreen/$email") {
                        popUpTo("loginScreen") { inclusive = true }
                    }
                } else {
                    Log.e("Navigation", "ERROR: Email is blank in login callback!")
                }
            }
        }
        composable(
            route = "firstScreen/{email}",
            arguments = listOf(
                navArgument("email") { type = NavType.StringType }
            )
        ) { backStackEntry ->
            val email = backStackEntry.arguments?.getString("email") ?: ""
            Log.d("Navigation", "firstScreen - Email from arguments: '$email'")
            Log.d("Navigation", "firstScreen - Email length: ${email.length}")
            Log.d("Navigation", "firstScreen - Email is blank: ${email.isBlank()}")
            
            // Safety check: if email is empty, navigate back to login
            if (email.isBlank()) {
                Log.e("Navigation", "ERROR: Email is blank in firstScreen, navigating to login")
                LaunchedEffect(Unit) {
                    navController.navigate("loginScreen") {
                        popUpTo("firstScreen") { inclusive = true }
                    }
                }
                return@composable
            }

            val workRequest = PeriodicWorkRequestBuilder<BackgroundScanWorker>(60, TimeUnit.MINUTES).build()
            WorkManager.getInstance(context).enqueueUniquePeriodicWork(
                "BackgroundScanWorker",
                ExistingPeriodicWorkPolicy.KEEP,
                workRequest
            )

            LaunchedEffect(Unit) {
                scheduleDailyJob(context)
            }

            HomeScreenUI(sharedPreferences=sharedPreferences, email = email, onFeatureClick = { feature ->
                Log.d("Navigation", "onFeatureClick called with feature: '$feature'")
                Log.d("Navigation", "onFeatureClick - Current email: '$email'")
                Log.d("Navigation", "onFeatureClick - Email is blank: ${email.isBlank()}")
                
                when (feature) {
                    "Scanning" -> {
                        Log.d("Navigation", "Navigating to secondScreen with email: '$email'")
                        Log.d("Navigation", "Navigation string: 'secondScreen/$email'")
                        if (email.isBlank()) {
                            Log.e("Navigation", "ERROR: Email is blank, cannot navigate to secondScreen!")
                        } else {
                            navController.navigate("secondScreen/$email")
                        }
                    }
                    "Feature3" -> {
                        Log.d("Navigation", "Navigating to feature3Screen")
                        navController.navigate("feature3Screen")
                    }
                    "Feature 4" -> {
                        fetchAllBannedAppsFromFirestore {
                            navController.navigate("showAllScreen")
                            allBannedApps = it
                        }
                    }
                    "ContactDevelopers" -> navController.navigate("contactDevelopersScreen")
                }
            }, bannedApps = bannedAppsList, onContactClick = {
                navController.navigate("contactDevelopersScreen")
            }, onHowToUseClick = {
                navController.navigate("howToUseScreen")
            }, onAdminClick = {
                navController.navigate("adminScreen")
            })
        }
        composable(
            route = "secondScreen/{email}",
            arguments = listOf(
                navArgument("email") { type = NavType.StringType }
            )
        ) { backStackEntry ->
            val email = backStackEntry.arguments?.getString("email") ?: ""
            Log.d("Navigation", "secondScreen - Email from arguments: '$email'")
            Log.d("Navigation", "secondScreen - Email length: ${email.length}")
            Log.d("Navigation", "secondScreen - Email is blank: ${email.isBlank()}")
            
            // Safety check: if email is empty, navigate back to login
            if (email.isBlank()) {
                Log.e("Navigation", "ERROR: Email is blank in secondScreen, navigating to login")
                LaunchedEffect(Unit) {
                    navController.navigate("loginScreen") {
                        popUpTo("secondScreen") { inclusive = true }
                    }
                }
                return@composable
            }
            
            var showBannedApps by remember { mutableStateOf(false) }
            if (showBannedApps) {
                BannedAppsList(bannedAppsList) { packageName ->
                    deleteApp(context, packageName)
                }
            } else {
                HomeScreen(
                    userName = email,
                    onUserNameChange = { /* No-op, as email should not change */ },
                    onScanButtonClick = {
                        coroutineScope.launch {
                            checkForBannedApps(context, email) {
                                bannedAppsList = it
                                showBannedApps = true
                            }
                        }
                    }
                )
            }
        }
        composable("showAllScreen") {
            ShowAllBannedAppsScreen(allBannedApps)
        }
        composable("contactDevelopersScreen") {
            DeveloperDetailsScreen()
        }
        composable("howToUseScreen") {
            HowToUseScreen()
        }
        composable("adminScreen") {
            AdminScreen()
        }
        composable("feature3Screen") {
            // Placeholder for Feature3 screen - you can implement this later
            Text(
                text = "Feature 3 Screen",
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color(0xFF2E3B55))
                    .padding(16.dp),
                color = Color.White,
                fontSize = 24.sp
            )
        }
        }
    }
}

@SuppressLint("HardwareIds")
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LoginScreen(
    authViewModel: AuthViewModel,
    sharedPreferences: SharedPreferences,
    onSignUpSuccess: (String) -> Unit // Pass email on success
) {
    sharedPreferences.edit().putBoolean("auto_start",true).apply()
    val signUpResult by authViewModel.authResult.observeAsState()
    val loginResult by authViewModel.authResult2.observeAsState()

    var email by remember { mutableStateOf("") }
    val context = LocalContext.current
    val androidId = Settings.Secure.getString(context.contentResolver, Settings.Secure.ANDROID_ID)
    Globalvariable.androidId = androidId
    var isLoading by remember { mutableStateOf(false) }
    
    // Ensure Android ID meets Firebase password requirements (min 6 characters)
    val password = if (androidId.length >= 6) androidId else androidId + "123456".substring(0, 6 - androidId.length)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFF2E3B55),  // Dark Blue-Grey
                        Color(0xFF1C2833),  // Darker Blue-Grey
                        Color(0xFF0B1A30)   // Very Dark Blue-Grey
                    )
                )
            )
            .padding(16.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            text = "Login / Sign Up",
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold,
            color = Color(0xFFFDFEFE), // Light grey-white color
            modifier = Modifier.padding(bottom = 24.dp)
        )
        
        Text(
            text = "Enter your email to continue",
            fontSize = 14.sp,
            color = Color(0xFFBDC3C7), // Light grey color
            modifier = Modifier.padding(bottom = 32.dp)
        )
        TextField(
            enabled = !isLoading, // Disable input while loading
            value = email,
            onValueChange = { email = it },
            label = { Text("Email", color = Color(0xFF2C3E50)) }, // Light grey-white color
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 24.dp),
            colors = TextFieldDefaults.colors(
                focusedIndicatorColor = Color(0xFFFDFEFE), // Light grey-white color
                unfocusedIndicatorColor = Color(0xFFFDFEFE) // Light grey-white color
            ),
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Email,
                imeAction = ImeAction.Done
            ),
            singleLine = true
        )
        Button(
            onClick = {
                if (isInternetAvailable(context)) {
                    if (email.isNotBlank() && isValidEmail(email)) {
                        isLoading = true
                        // Try to login first with email and Android ID
                        Log.d("Auth", "Attempting login with email: $email, password length: ${password.length}")
                        authViewModel.login(email, password)
                    } else {
                        Toast.makeText(context, "Please enter a valid email address", Toast.LENGTH_LONG).show()
                    }
                } else {
                    Toast.makeText(context, "No internet connection. Please try again.", Toast.LENGTH_LONG).show()
                }
            },
            colors = ButtonDefaults.buttonColors(Color(0xFF28B463)), // Military green
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp)
                .height(50.dp),
            shape = RoundedCornerShape(12.dp),
            enabled = !isLoading // Disable button when isLoading is true
        ) {
            Text(
                text = "Continue",
                fontSize = 16.sp,
                color = Color(0xFFFDFEFE) // Light grey-white color
            )
        }
        if (isLoading) {
            // Show a loading indicator while buffering
            CircularProgressIndicator(
                color = Color(0xFFFDFEFE),
                modifier = Modifier.padding(top = 16.dp)
            )
        }

        LaunchedEffect(loginResult) { // Trigger on login state change
            val isLoginSuccess = (loginResult as? Result.Success)?.data == true
            val isLoginError = (loginResult as? Result.Error)?.exception != null
            
            if (isLoginSuccess) {
                // Login successful - Firebase handles session automatically
                Log.d("Navigation", "Login success - Email: '$email'")
                Log.d("Navigation", "Login success - Email length: ${email.length}")
                // No need to store login state - Firebase handles it
                onSignUpSuccess(email)
                Log.d("Auth", "Login successful for: $email")
            } else if (isLoginError) {
                // Login failed, try to sign up
                val errorMessage = (loginResult as? Result.Error)?.exception?.message
                Log.d("Auth", "Login failed with error: $errorMessage")
                
                // Check if it's a "user not found" error (new user)
                if (errorMessage?.contains("There is no user record corresponding to this identifier") == true ||
                    errorMessage?.contains("Invalid email or password") == true ||
                    errorMessage?.contains("Login failed") == true ||
                    errorMessage?.contains("auth credential is incorrect") == true) {
                    // User doesn't exist, try to sign up
                    Log.d("Auth", "User not found, attempting signup for: $email with password length: ${password.length}")
                    authViewModel.signUp(email, password, email, password) // Using email as name and password as mobile
                } else {
                    // Other login errors (like network issues)
                    isLoading = false
                    Toast.makeText(context, "Login failed: $errorMessage", Toast.LENGTH_LONG).show()
                }
            }
        }

        LaunchedEffect(signUpResult) { // Trigger on signup state change
            val isSuccess = (signUpResult as? Result.Success)?.data == true
            val isError = (signUpResult as? Result.Error)?.exception != null
            
            if (isSuccess) {
                // Signup successful - Firebase handles session automatically
                Log.d("Navigation", "Signup success - Email: '$email'")
                Log.d("Navigation", "Signup success - Email length: ${email.length}")
                // No need to store login state - Firebase handles it
                onSignUpSuccess(email)
                Log.d("Auth", "Signup successful for: $email")
            } else if (isError) {
                isLoading = false
                val errorMessage = (signUpResult as? Result.Error)?.exception?.message
                Log.d("Auth", "Signup failed with error: $errorMessage")
                
                if (errorMessage?.contains("email address is already in use") == true ||
                    errorMessage?.contains("Email already exists") == true) {
                    // Email exists but login failed, wrong device ID
                    Toast.makeText(context, "Device ID is wrong, contact the admin", Toast.LENGTH_LONG).show()
                } else if (errorMessage?.contains("password") == true && errorMessage?.contains("weak") == true) {
                    // Password too weak (Android ID might be too short)
                    Toast.makeText(context, "Device ID is too short, contact the admin", Toast.LENGTH_LONG).show()
                } else {
                    // Other signup errors
                    Toast.makeText(context, "Registration failed: $errorMessage", Toast.LENGTH_LONG).show()
                }
            }
        }
    }
}



fun isValidEmail(email: String): Boolean {
    return android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()
}

fun isInternetAvailable(context: Context): Boolean {
    val connectivityManager = context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
    val network = connectivityManager.activeNetwork
    val networkCapabilities = connectivityManager.getNetworkCapabilities(network)
    return networkCapabilities != null && (
        networkCapabilities.hasTransport(android.net.NetworkCapabilities.TRANSPORT_WIFI) ||
        networkCapabilities.hasTransport(android.net.NetworkCapabilities.TRANSPORT_CELLULAR) ||
        networkCapabilities.hasTransport(android.net.NetworkCapabilities.TRANSPORT_ETHERNET)
    )
}




