package com.humblecoders.trustandroid20

import android.content.Context
import android.content.Intent
import android.content.pm.PackageInfo
import android.content.pm.PackageManager
import android.graphics.pdf.PdfDocument
import android.net.Uri
import android.os.Environment
import android.text.format.DateFormat
import android.util.Log
import android.widget.Toast
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.core.content.FileProvider
import com.bumptech.glide.Glide
import com.google.firebase.firestore.CollectionReference
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.QuerySnapshot
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.io.IOException
import java.util.Date

suspend fun loadImage(context: Context, url: String): ImageBitmap? {
    return withContext(Dispatchers.IO) {
        try {
            if (url.isBlank()) {
                Log.w("ImageLoad", "Empty URL provided")
                return@withContext null
            }
            
            val bitmap = Glide.with(context)
                .asBitmap()
                .load(url)
                .submit()
                .get()
            
            if (bitmap == null) {
                Log.w("ImageLoad", "Failed to load bitmap from URL: $url")
                return@withContext null
            }
            
            bitmap.asImageBitmap()
        } catch (e: Exception) {
            Log.e("ImageLoad", "Error loading image from URL: $url", e)
            null
        }
    }
}

fun getAppIconUrl(packageName: String): String {
    return "https://logo.clearbit.com/$packageName.com" // Adjust the domain as necessary
}

// OLD FETCHING
//fun fetchAllBannedAppsFromFirestore(onComplete: (List<Pair<String, String>>) -> Unit) {
//    val firestore = FirebaseFirestore.getInstance()
//    val collectionRef = firestore.collection("bannedApps")
//
//    collectionRef.get().addOnSuccessListener { querySnapshot ->
//        val bannedApps = querySnapshot.documents.mapNotNull {
//            val packageName = it.getString("packageName")
//            val appName = it.getString("appName")
//            if (packageName != null && appName != null) {
//                packageName to appName
//            } else {
//                null
//            }
//        }
//        onComplete(bannedApps)
//    }.addOnFailureListener { exception ->
//        Log.e("Firestore", "Error fetching banned apps", exception)
//        onComplete(emptyList())
//    }
//}

// NEW FETCHING
fun fetchAllBannedAppsFromFirestore(onComplete: (List<Pair<String, String>>) -> Unit) {
    val firestore = FirebaseFirestore.getInstance()
    val documentRef = firestore.collection("bannedAppsList").document("Array")

    documentRef.get().addOnSuccessListener { documentSnapshot ->
        if (documentSnapshot.exists()) {
            Log.d("Firestore", "Document exists")
            val bannedAppsList = documentSnapshot.get("bannedAppsList") as? List<*>

            val bannedApps = bannedAppsList?.mapNotNull { item ->
                if (item is Map<*, *>) {
                    val packageName = item["packageName"] as? String
                    val appName = item["appName"] as? String
                    if (packageName != null && appName != null) {
                        packageName to appName
                    } else {
                        null
                    }
                } else {
                    null
                }
            } ?: emptyList()

            onComplete(bannedApps)
        } else {
            Log.e("Firestore", "Document does not exist")
            onComplete(emptyList())
        }
    }.addOnFailureListener { exception ->
        Log.e("Firestore", "Error fetching banned apps", exception)
        onComplete(emptyList())
    }
}




fun handleFeature3(context: Context, userName: String, name: String) {
    checkForBannedApps(context, userName) { bannedApps ->
            generateAndSharePdf(context, userName, name, bannedApps)
    }
}

fun generateAndSharePdf(context: Context, userName: String, name: String, bannedApps: List<PackageInfo>) {
    generatePdfReport(context, userName, name, bannedApps, shouldShare = true)
}
fun sharePdfIntent(context: Context, uri: Uri) {
    val shareIntent = Intent(Intent.ACTION_SEND).apply {
        type = "application/pdf"
        putExtra(Intent.EXTRA_STREAM, uri)
        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
    }
    context.startActivity(Intent.createChooser(shareIntent, "Share PDF via"))
}


fun handleFeature2(context: Context, name: String, userName: String) {
    checkForBannedApps(context, userName) { bannedApps ->
        generatePdf(context, name,userName, bannedApps)
    }
}

fun generatePdf(context: Context, name: String, userName: String, bannedApps: List<PackageInfo>) {
    generatePdfReport(context, userName, name, bannedApps, shouldShare = false)
}

/**
 * Consolidated PDF generation function that handles both sharing and saving to device
 */
private fun generatePdfReport(
    context: Context, 
    userName: String, 
    name: String, 
    bannedApps: List<PackageInfo>,
    shouldShare: Boolean
) {
    val document = PdfDocument()
    val pageInfo = PdfDocument.PageInfo.Builder(595, 842, 1).create()
    val page = document.startPage(pageInfo)

    val canvas = page.canvas
    val paint = android.graphics.Paint()

    // Title
    paint.textSize = 18f
    paint.isFakeBoldText = true
    paint.textAlign = android.graphics.Paint.Align.CENTER
    canvas.drawText("Banned Apps Report of $userName", (pageInfo.pageWidth / 2).toFloat(), 20f, paint)
    canvas.drawText("Name $name", (pageInfo.pageWidth / 2).toFloat(), 40f, paint)

    // Content
    paint.textSize = 12f
    paint.isFakeBoldText = false
    paint.textAlign = android.graphics.Paint.Align.LEFT

    var yPosition = 70f
    val xStartPosition = 40f

    if (bannedApps.isEmpty()) {
        canvas.drawText("No Banned Apps Found", xStartPosition, yPosition, paint)
    } else {
        bannedApps.forEachIndexed { index, app ->
            val appName = app.applicationInfo.loadLabel(context.packageManager).toString()
            val appPackage = app.packageName
            val appVersion = app.versionName
            val appInstallDate = DateFormat.format("yyyy-MM-dd", app.firstInstallTime).toString()
            val lastUpdateDate = DateFormat.format("yyyy-MM-dd", app.lastUpdateTime).toString()

            canvas.drawText("${index + 1}. App Name: $appName", xStartPosition, yPosition, paint)
            yPosition += 20f
            canvas.drawText("Package: $appPackage", xStartPosition, yPosition, paint)
            yPosition += 20f
            canvas.drawText("Version: $appVersion", xStartPosition, yPosition, paint)
            yPosition += 20f
            canvas.drawText("Installed: $appInstallDate", xStartPosition, yPosition, paint)
            yPosition += 20f
            canvas.drawText("Updated on: $lastUpdateDate", xStartPosition, yPosition, paint)
            yPosition += 30f
        }
    }

    document.finishPage(page)

    try {
        if (shouldShare) {
            // Save PDF to a temp file for sharing
            val fileName = "banned_apps_report_$userName.pdf"
            val tempFile = File(context.cacheDir, fileName)
            document.writeTo(FileOutputStream(tempFile))
            val uri = FileProvider.getUriForFile(context, "${context.packageName}.provider", tempFile)
            sharePdfIntent(context, uri)
        } else {
            // Save PDF to external storage
            val directoryPath = context.getExternalFilesDir(Environment.DIRECTORY_DOCUMENTS)?.absolutePath
            val filePath = "$directoryPath/banned_apps_report_$userName.pdf"
            val file = File(filePath)
            document.writeTo(FileOutputStream(file))
            Toast.makeText(context, "PDF generated at $filePath", Toast.LENGTH_LONG).show()
        }
    } catch (e: IOException) {
        Log.e("PDF", "Error writing PDF file", e)
        Toast.makeText(context, "Failed to generate PDF", Toast.LENGTH_LONG).show()
    } finally {
        document.close()
    }
}





fun deleteApp(context: Context, packageName: String) {
    try {
        if (packageName.isBlank()) {
            Log.w("DeleteApp", "Empty package name provided")
            return
        }
        
        val intent = Intent(Intent.ACTION_DELETE).apply {
            data = Uri.parse("package:$packageName")
            flags = Intent.FLAG_ACTIVITY_NEW_TASK
        }
        context.startActivity(intent)
        Log.d("DeleteApp", "Started deletion process for package: $packageName")
    } catch (e: Exception) {
        Log.e("DeleteApp", "Error starting app deletion for package: $packageName", e)
    }
}

fun checkInstalledApps(context: Context, bannedPackages: List<String>): List<PackageInfo> {
    return try {
        if (bannedPackages.isEmpty()) {
            Log.d("CheckInstalledApps", "No banned packages to check")
            return emptyList()
        }
        
        val packageManager = context.packageManager
        val installedPackages = packageManager.getInstalledPackages(PackageManager.GET_META_DATA)
        
        val bannedApps = installedPackages.filter { packageInfo ->
            bannedPackages.contains(packageInfo.packageName)
        }
        
        Log.d("CheckInstalledApps", "Found ${bannedApps.size} banned apps out of ${installedPackages.size} total apps")
        bannedApps
    } catch (e: Exception) {
        Log.e("CheckInstalledApps", "Error checking installed apps", e)
        emptyList()
    }
}

// OLD
//fun fetchBannedAppsFromFirestore(onComplete: (List<String>) -> Unit) {
//    val firestore = FirebaseFirestore.getInstance()
//    val collectionRef = firestore.collection("bannedApps")
//
//    collectionRef.get().addOnSuccessListener { querySnapshot ->
//        val bannedPackages = querySnapshot.documents.mapNotNull { it.getString("packageName") }
//        onComplete(bannedPackages)
//    }.addOnFailureListener { exception ->
//        Log.e("Firestore", "Error fetching banned apps", exception)
//        onComplete(emptyList())
//    }
//}

// NEW
fun fetchBannedAppsFromFirestore(onComplete: (List<String>) -> Unit) {
    val firestore = FirebaseFirestore.getInstance()
    val documentRef = firestore.collection("bannedAppsList").document("Array")

    documentRef.get().addOnSuccessListener { documentSnapshot ->
        if (documentSnapshot.exists()) {
            Log.d("Firestore", "Document exists")

            // Get the bannedAppsList array, and ensure it's a List of Maps with expected keys.
            val bannedAppsList = documentSnapshot.get("bannedAppsList") as? List<*>

            if (bannedAppsList != null && bannedAppsList.isNotEmpty()) {
                // Extract package names from the array of maps
                val bannedPackages = bannedAppsList.mapNotNull {
                    if (it is Map<*, *>) {
                        val packageName = it["packageName"] as? String
                        if (packageName != null) {
                            val appName = it["appName"] as? String
                            Log.d("Firestore", "App: $appName, Package: $packageName")
                            packageName // Return only the package name
                        } else {
                            null
                        }
                    } else {
                        null
                    }
                }

                if (bannedPackages.isNotEmpty()) {
                    Log.d("Firestore", "Found ${bannedPackages.size} banned packages")
                    onComplete(bannedPackages)
                } else {
                    Log.e("Firestore", "No valid package names found")
                    onComplete(emptyList())
                }
            } else {
                Log.e("Firestore", "bannedAppsList field is null or empty")
                onComplete(emptyList())
            }
        } else {
            Log.e("Firestore", "Document does not exist")
            onComplete(emptyList())
        }
    }.addOnFailureListener { exception ->
        Log.e("Firestore", "Error fetching banned apps", exception)
        onComplete(emptyList())
    }
}



fun checkForBannedApps(context: Context, userName: String, onResult: (List<PackageInfo>) -> Unit) {
    fetchBannedAppsFromFirestore { bannedPackages ->
        val bannedApps = checkInstalledApps(context, bannedPackages)

        checkAndUpdateAttendance(context, userName) { isUpdated ->
            if (isUpdated) {
                Log.d("AttendanceCheck", "Attendance updated for user: $userName")
            } else {
                Log.d("AttendanceCheck", "Attendance already up-to-date for user: $userName")
            }

            Log.d("FunctionCall", "Calling uploadBannedAppsToFirestore from checkForBannedApps")
            uploadBannedAppsToFirestore(context, userName, bannedApps)
            onResult(bannedApps)
        }
    }
}

fun checkAndUpdateAttendance(context: Context, userName: String, onComplete: (Boolean) -> Unit) {
    val firestore = FirebaseFirestore.getInstance()
    val deviceDocument = firestore.collection("devices").document(userName)
    val currentDate = DateFormat.format("yyyy-MM-dd", Date()).toString()

    deviceDocument.get().addOnSuccessListener { document ->
        val attendanceDate = document.getString("attendance")

        if (attendanceDate == null || attendanceDate != currentDate) {
            deviceDocument.update("attendance", currentDate)
                .addOnSuccessListener {
                    Log.d("AttendanceUpdate", "Attendance date set to $currentDate for user: $userName")
                    onComplete(true)
                }
                .addOnFailureListener { e ->
                    Log.e("AttendanceUpdate", "Error updating attendance for user: $userName", e)
                    onComplete(false)
                }
        } else {
            onComplete(false)
        }
    }.addOnFailureListener { e ->
        Log.e("AttendanceCheck", "Error fetching attendance for user: $userName", e)
        onComplete(false)
    }
}

//fun getDeviceId(context: Context): String {
//    return Settings.Secure.getString(context.contentResolver, Settings.Secure.ANDROID_ID)
//}

//fun uploadBannedAppsToFirestore(context: Context, userName: String, bannedApps: List<PackageInfo>) {
//    val firestore = FirebaseFirestore.getInstance()
//    val deviceCollection = firestore.collection("devices").document(userName)
//    val bannedAppsCollection = deviceCollection.collection("bannedApps")
//
//    // Proceed to upload the new banned apps data
//    bannedApps.forEach { app ->
//        val appName = app.applicationInfo.loadLabel(context.packageManager).toString()
//        val appVersion = app.versionName
//        val appPackage = app.packageName
//        val appInstallDate = DateFormat.format("yyyy-MM-dd", app.firstInstallTime).toString()
//
//        val appData = mapOf(
//            "appName" to appName,
//            "appVersion" to appVersion,
//            "appPackage" to appPackage,
//            "appInstallDate" to appInstallDate
//        )
//        bannedAppsCollection.document(appPackage).set(appData)
//    }
//}

fun uploadBannedAppsToFirestore(context: Context, userName: String, bannedApps: List<PackageInfo>) {
    val firestore = FirebaseFirestore.getInstance()
    val deviceCollection = firestore.collection("devices").document(userName)
    val bannedAppsCollection = deviceCollection.collection("bannedApps")

    Log.d("FirestoreUpload", "Starting uploadBannedAppsToFirestore")

    try {
        // Create the list of banned app details
        val bannedAppDetailsList = bannedApps.map { app ->
            BannedAppDetails(
                appName = app.applicationInfo.loadLabel(context.packageManager).toString(),
                packageName = app.packageName,
                appVersion = app.versionName ?: "Unknown",
                installedDate = DateFormat.format("yyyy-MM-dd", app.firstInstallTime).toString(),
                lastUpdateDate = DateFormat.format("yyyy-MM-dd", app.lastUpdateTime).toString(),
                timestamp = DateFormat.format("yyyy-MM-dd HH:mm:ss", Date()).toString()
            )
        }

        // Get the current date as a string
        val currentDate = DateFormat.format("yyyy-MM-dd", Date()).toString()

        Log.d("FirestoreUpload", "Fetching existing document for date: $currentDate")
        // Retrieve the existing document to append new data
        bannedAppsCollection.document(currentDate).get().addOnSuccessListener { document ->
            Log.d("FirestoreUpload", "Successfully fetched existing document")
            val existingBannedAppsData = document?.toObject(BannedAppsData::class.java)
            val updatedBannedAppsList = existingBannedAppsData?.bannedApps?.toMutableList() ?: mutableListOf()
            updatedBannedAppsList.addAll(bannedAppDetailsList)

            // Save the updated list to Firestore
            val bannedAppsData = mapOf(
                "bannedApps" to updatedBannedAppsList
            )
            Log.d("FirestoreUpload", "Uploading updated data to Firestore: $bannedAppsData")
            bannedAppsCollection.document(currentDate).set(bannedAppsData)
                .addOnSuccessListener {
                    Log.d("FirestoreUpload", "Successfully uploaded updated banned apps to Firestore")
                }
                .addOnFailureListener { e ->
                    Log.e("FirestoreUpload", "Error uploading updated banned apps to Firestore", e)
                }
        }.addOnFailureListener { exception ->
            Log.e("FirestoreUpload", "Error fetching existing banned apps data", exception)

            // Handle the case where the document does not exist
            val bannedAppsData = mapOf(
                "bannedApps" to bannedAppDetailsList
            )
            Log.d("FirestoreUpload", "Uploading new data to Firestore: $bannedAppsData")
            bannedAppsCollection.document(currentDate).set(bannedAppsData)
                .addOnSuccessListener {
                    Log.d("FirestoreUpload", "Successfully uploaded new banned apps to Firestore")
                }
                .addOnFailureListener { e ->
                    Log.e("FirestoreUpload", "Error uploading new banned apps to Firestore", e)
                }
        }
    } catch (e: Exception) {
        Log.e("FirestoreUpload", "Exception in uploadBannedAppsToFirestore", e)
    }

    Log.d("FirestoreUpload", "Ending uploadBannedAppsToFirestore")
}

data class BannedAppsData(
    val bannedApps: List<BannedAppDetails> = listOf()
)
// Function to delete all documents in a collection
fun deleteCollection(collection: CollectionReference, onComplete: () -> Unit) {
    collection.get().addOnSuccessListener { snapshot ->
        deleteDocuments(snapshot) {
            onComplete()
        }
    }.addOnFailureListener { exception ->
        // Handle any errors that occurred during the deletion
        exception.printStackTrace()
        onComplete()  // Call onComplete even if there was an error
    }
}

// Recursive function to delete all documents in a snapshot
fun deleteDocuments(snapshot: QuerySnapshot, onComplete: () -> Unit) {
    val batch = FirebaseFirestore.getInstance().batch()
    snapshot.documents.forEach { document ->
        batch.delete(document.reference)
    }
    batch.commit().addOnSuccessListener {
        if (snapshot.size() >= 500) {
            // There might be more documents to delete, so fetch the next batch
            deleteCollection(snapshot.documentChanges.last().document.reference.parent, onComplete)
        } else {
            onComplete()
        }
    }.addOnFailureListener { exception ->
        // Handle any errors that occurred during the batch commit
        exception.printStackTrace()
        onComplete()  // Call onComplete even if there was an error
    }
}

//////////