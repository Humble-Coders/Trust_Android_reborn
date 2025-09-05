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
import androidx.compose.foundation.layout.Row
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
import com.humblecoders.trustandroid20.ui.QRScannerScreen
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
            Toast.makeText(context, "Please enable auto-start in your phone settings.", Toast.LENGTH_LONG).show()
        }
    }

    private fun proceedToApp() {
        setContent {
            TrustAndroid20Theme {
                MainApp()
            }
        }
    }
}

@Composable
fun MainApp() {
    val navController = rememberNavController()
    var bannedAppsList by remember { mutableStateOf<List<PackageInfo>>(emptyList()) }
    var allBannedApps by remember { mutableStateOf<List<Pair<String, String>>>(emptyList()) }
    val context = LocalContext.current

    // Use Firebase Auth state for authentication
    var currentUser by remember { mutableStateOf<FirebaseUser?>(null) }
    var isAuthReady by remember { mutableStateOf(false) }

    // Set up Firebase Auth state listener
    LaunchedEffect(Unit) {
        val auth = FirebaseAuth.getInstance()

        // Check immediate auth state
        currentUser = auth.currentUser
        Log.d("Auth", "Initial user: ${currentUser?.email}")

        // Set up auth state listener
        val authStateListener = FirebaseAuth.AuthStateListener { firebaseAuth ->
            val user = firebaseAuth.currentUser
            Log.d("Auth", "Auth state changed. User: ${user?.email}")
            currentUser = user

            // Update SharedPreferences when auth state changes
            val prefs = MainActivity.getSharedPreferences()
            prefs?.edit()?.apply {
                putBoolean("is_logged_in", user != null)
                if (user != null) {
                    putString("username", user.email)
                } else {
                    remove("username")
                }
                apply()
            }
        }

        auth.addAuthStateListener(authStateListener)
        isAuthReady = true
    }

    if (!isAuthReady) {
        // Show loading while Firebase Auth initializes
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
        return
    }

    val isLoggedIn = currentUser != null
    val email = currentUser?.email ?: ""

    // Determine start destination based on auth state
    val startDestination = if (isLoggedIn) "firstScreen/$email" else "loginScreen"

    Log.d("Navigation", "Auth ready. IsLoggedIn: $isLoggedIn, Email: '$email', StartDestination: $startDestination")

    NavHost(navController = navController, startDestination = startDestination) {
        composable("loginScreen") {
            LoginScreen(authViewModel = AuthViewModel()) { authenticatedEmail ->
                Log.d("Navigation", "Login success callback - Email: '$authenticatedEmail'")
                // Navigation will be handled automatically by auth state listener
                // Just navigate to make sure we're in sync
                if (authenticatedEmail.isNotBlank()) {
                    navController.navigate("firstScreen/$authenticatedEmail") {
                        popUpTo("loginScreen") { inclusive = true }
                    }
                }
            }
        }

        composable(
            route = "firstScreen/{email}",
            arguments = listOf(navArgument("email") { type = NavType.StringType })
        ) { backStackEntry ->
            val emailArg = backStackEntry.arguments?.getString("email") ?: ""
            Log.d("Navigation", "firstScreen - Email from arguments: '$emailArg'")

            // Use the current user's email rather than the navigation argument
            val userEmail = currentUser?.email ?: emailArg

            if (userEmail.isBlank() || currentUser == null) {
                Log.e("Navigation", "No authenticated user, navigating to login")
                LaunchedEffect(Unit) {
                    navController.navigate("loginScreen") {
                        popUpTo("firstScreen") { inclusive = true }
                    }
                }
                return@composable
            }

            // Start background worker
            val workRequest = PeriodicWorkRequestBuilder<BackgroundScanWorker>(60, TimeUnit.MINUTES).build()
            WorkManager.getInstance(context).enqueueUniquePeriodicWork(
                "BackgroundScanWorker",
                ExistingPeriodicWorkPolicy.UPDATE,
                workRequest
            )

            LaunchedEffect(Unit) {
                scheduleDailyJob(context)
            }

            val sharedPreferences = MainActivity.getSharedPreferences()
            HomeScreenUI(
                sharedPreferences = sharedPreferences!!,
                email = userEmail,
                onFeatureClick = { feature ->
                    when (feature) {
                        "Scanning" -> navController.navigate("secondScreen/$userEmail")
                        "Feature3" -> navController.navigate("feature3Screen")
                        "Feature 4" -> {
                            fetchAllBannedAppsFromFirestore {
                                navController.navigate("showAllScreen")
                                allBannedApps = it
                            }
                        }
                        "ContactDevelopers" -> navController.navigate("contactDevelopersScreen")
                    }
                },
                bannedApps = bannedAppsList,
                onContactClick = { navController.navigate("contactDevelopersScreen") },
                onHowToUseClick = { navController.navigate("howToUseScreen") },
                onAdminClick = { navController.navigate("adminScreen") }
            )
        }

        composable(
            route = "secondScreen/{email}",
            arguments = listOf(navArgument("email") { type = NavType.StringType })
        ) { backStackEntry ->
            val emailArg = backStackEntry.arguments?.getString("email") ?: ""
            val userEmail = currentUser?.email ?: emailArg

            if (userEmail.isBlank() || currentUser == null) {
                LaunchedEffect(Unit) {
                    navController.navigate("loginScreen") {
                        popUpTo("secondScreen") { inclusive = true }
                    }
                }
                return@composable
            }

            var showBannedApps by remember { mutableStateOf(false) }
            val coroutineScope = rememberCoroutineScope()

            if (showBannedApps) {
                BannedAppsList(bannedAppsList) { packageName ->
                    deleteApp(context, packageName)
                }
            } else {
                HomeScreen(
                    userName = userEmail,
                    onUserNameChange = { /* No-op */ },
                    onScanButtonClick = {
                        coroutineScope.launch {
                            checkForBannedApps(context, userEmail) {
                                bannedAppsList = it
                                showBannedApps = true
                            }
                        }
                    }
                )
            }
        }

        // ... rest of your composable routes remain the same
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

@SuppressLint("HardwareIds")
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LoginScreen(
    authViewModel: AuthViewModel,
    onSignUpSuccess: (String) -> Unit
) {
    val prefs = MainActivity.getSharedPreferences()
    prefs?.edit()?.putBoolean("auto_start", true)?.apply()

    val signUpResult by authViewModel.authResult.observeAsState()
    val loginResult by authViewModel.authResult2.observeAsState()

    var isLoading by remember { mutableStateOf(false) }
    var showQRScanner by remember { mutableStateOf(true) } // Always show QR scanner
    var scannedEmail by remember { mutableStateOf("") } // Store scanned email for signup
    val context = LocalContext.current
    val androidId = Settings.Secure.getString(context.contentResolver, Settings.Secure.ANDROID_ID)
    Globalvariable.androidId = androidId

    // Ensure Android ID meets Firebase password requirements (min 6 characters)
    val password = if (androidId.length >= 6) androidId else androidId + "123456".substring(0, 6 - androidId.length)
    
    // Function to handle automatic sign in/sign up
    fun handleQRCodeScanned(email: String) {
        scannedEmail = email // Store email for potential signup
        if (isInternetAvailable(context)) {
            isLoading = true
            showQRScanner = false
            Log.d("Auth", "Attempting login with QR scanned email: $email")
            authViewModel.login(email, password)
        } else {
            Toast.makeText(context, "No internet connection. Please try again.", Toast.LENGTH_LONG).show()
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFF2E3B55),
                        Color(0xFF1C2833),
                        Color(0xFF0B1A30)
                    )
                )
            )
    ) {
        if (showQRScanner) {
            QRScannerScreen(
                onQRCodeScanned = { email ->
                    handleQRCodeScanned(email)
                },
                onBackPressed = {
                    // Don't allow going back from QR scanner
                }
            )
        } else {
            // Loading state
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                CircularProgressIndicator(
                    color = Color(0xFFFDFEFE),
                    modifier = Modifier.padding(bottom = 16.dp)
                )
                Text(
                    text = "Signing in...",
                    fontSize = 16.sp,
                    color = Color(0xFFFDFEFE)
                )
            }
        }
    }

    LaunchedEffect(loginResult) {
        val result = loginResult
        if (result != null) {
            when (result) {
                is Result.Success -> {
                    isLoading = false
                    showQRScanner = false
                    Log.d("Auth", "Login successful")
                    onSignUpSuccess("QR Login Success")
                }
                is Result.Error -> {
                    val errorMessage = result.exception.message
                    Log.d("Auth", "Login failed with error: $errorMessage")

                    if (errorMessage?.contains("There is no user record") == true ||
                        errorMessage?.contains("Invalid email") == true ||
                        errorMessage?.contains("Login failed") == true ||
                        errorMessage?.contains("auth credential is incorrect") == true) {
                        Log.d("Auth", "User not found, attempting signup with email: $scannedEmail")
                        authViewModel.signUp(scannedEmail, password, scannedEmail, password)
                    } else {
                        isLoading = false
                        showQRScanner = true
                        Toast.makeText(context, "Login failed: $errorMessage", Toast.LENGTH_LONG).show()
                    }
                }
            }
        }
    }

    LaunchedEffect(signUpResult) {
        val result = signUpResult
        if (result != null) {
            when (result) {
                is Result.Success -> {
                    isLoading = false
                    showQRScanner = false
                    Log.d("Auth", "Signup successful")
                    onSignUpSuccess("QR Signup Success")
                }
                is Result.Error -> {
                    isLoading = false
                    showQRScanner = true
                    val errorMessage = result.exception.message
                    Log.d("Auth", "Signup failed with error: $errorMessage")

                    when {
                        errorMessage?.contains("email address is already in use") == true ||
                                errorMessage?.contains("Email already exists") == true -> {
                            Toast.makeText(context, "Device ID is wrong, contact the admin", Toast.LENGTH_LONG).show()
                        }
                        errorMessage?.contains("password") == true && errorMessage.contains("weak") == true -> {
                            Toast.makeText(context, "Device ID is too short, contact the admin", Toast.LENGTH_LONG).show()
                        }
                        else -> {
                            Toast.makeText(context, "Registration failed: $errorMessage", Toast.LENGTH_LONG).show()
                        }
                    }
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



