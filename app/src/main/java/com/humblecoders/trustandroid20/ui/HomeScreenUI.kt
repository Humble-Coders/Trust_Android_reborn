package com.humblecoders.trustandroid20.ui

import android.annotation.SuppressLint
import android.content.Context
import android.content.SharedPreferences
import android.content.pm.PackageInfo
import android.graphics.pdf.PdfDocument
import android.os.Environment
import android.provider.Settings
import android.util.Log
import java.text.SimpleDateFormat
import java.util.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.vectorResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

import com.humblecoders.trustandroid20.R
import com.humblecoders.trustandroid20.handleFeature2
import com.humblecoders.trustandroid20.handleFeature3
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.launch
import java.io.File
import java.io.FileOutputStream

import java.io.IOException



@SuppressLint("HardwareIds")
@Composable
fun HomeScreenUI( sharedPreferences: SharedPreferences, email: String, onFeatureClick: (String) -> Unit, bannedApps: List<PackageInfo>, onAdminClick : ()-> Unit , onContactClick: () -> Unit, onHowToUseClick: () -> Unit) {
    val context = LocalContext.current
    val androidId = Settings.Secure.getString(context.contentResolver, Settings.Secure.ANDROID_ID)
    //val email = sharedPreferences.getString("username", "") ?: ""
    val name2 = sharedPreferences.getString("name", "") ?: ""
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
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        var showDialog by remember { mutableStateOf(false) }
        Row(
            horizontalArrangement = Arrangement.SpaceBetween,  // Ensures space between text and icon
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                text = "Welcome to TrustAndroid",
                style = MaterialTheme.typography.headlineLarge.copy(
                    fontWeight = FontWeight.Bold,
                    fontSize = 36.sp,
                    color = Color(0xFFD1E8E2) // Light Grey
                ),
                textAlign = TextAlign.Start,
                modifier = Modifier
                    .padding(bottom = 32.dp)
                    .padding(start = 16.dp)
                    .weight(1f)  // Take all available space so the icon moves to the right
            )

            IconButton(
                onClick = { showDialog = true },
                modifier = Modifier.padding(16.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.AccountCircle, // Use the desired icon here
                    contentDescription = "Info",
                    tint = Color(0xFFD1E8E2), // Light Grey
                    modifier = Modifier.size(64.dp)
                )
            }
        }
//        LaunchedEffect(showDialog) {
//            if (showDialog) {
//                fetchNameFromFirestore(email) { fetchedName ->
//                    myName = fetchedName.toString()
//                }
//            }
//        }





        var userName by remember { mutableStateOf("") }
        val scannerIcon = ImageVector.vectorResource(id = R.drawable.scanner_foreground)
        val downloadIcon = ImageVector.vectorResource(id = R.drawable.ic_download_foreground)
        val shareIcon = ImageVector.vectorResource(id = R.drawable.share_foreground)
        val showIcon = ImageVector.vectorResource(id = R.drawable.show_foreground)
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                FeatureBox(
                    featureName = "Scan Now", icon = scannerIcon,
                    onClick = { onFeatureClick("Scanning") },
                    modifier = Modifier.weight(1f).padding(8.dp)
                )
                FeatureBox(
                    featureName = "Export Now", icon =downloadIcon,
                    onClick = { handleFeature2(context, name2, email) },
                    modifier = Modifier.weight(1f).padding(8.dp)
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                FeatureBox(
                    featureName = "Share Now", icon = shareIcon,
                    onClick = { handleFeature3(context, email, name2) },
                    modifier = Modifier.weight(1f).padding(8.dp)
                )
                FeatureBox(
                    featureName = "Banned Apps", icon = showIcon,
                    onClick = { onFeatureClick("Feature 4") },
                    modifier = Modifier.weight(1f).padding(8.dp)
                )
            }

            ///////

//            Row(
//                modifier = Modifier.fillMaxWidth(),
//                horizontalArrangement = Arrangement.SpaceEvenly
//            ) {
//                FeatureBox(
//                    featureName = "Migrate", icon = shareIcon,
//                    onClick = {fetchAndStoreBannedApps()},
//                    modifier = Modifier.weight(1f).padding(8.dp)
//                )
//            }


            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = "We together will fight, as we are Kharga Corps",
                style = MaterialTheme.typography.bodyLarge.copy(
                    color = Color(0xFFD1E8E2), // Light Grey
                    fontSize = 18.sp
                ),
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(top = 16.dp)
            )

            Spacer(modifier = Modifier.height(16.dp))
            Row {
                Text(
                    text = "Contact Admin",
                    style = MaterialTheme.typography.bodyLarge.copy(
                        color = Color(0xFF728C8D), // Army Green
                        fontSize = 18.sp,
                        textDecoration = TextDecoration.Underline
                    ),
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .clickable { onAdminClick() }
                        .padding(top = 16.dp)
                )
                Spacer(modifier = Modifier.width(16.dp))
                Text(
                    text = "Contact Developers",
                    style = MaterialTheme.typography.bodyLarge.copy(
                        color = Color(0xFF728C8D), // Army Green
                        fontSize = 18.sp,
                        textDecoration = TextDecoration.Underline
                    ),
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .clickable { onContactClick() }
                        .padding(top = 16.dp)
                )
            }
            Text(
                text = "How to use the app?",
                style = MaterialTheme.typography.bodyLarge.copy(
                    color = Color(0xFF728C8D), // Army Green
                    fontSize = 18.sp,
                    textDecoration = TextDecoration.Underline
                ),
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .clickable { onHowToUseClick()}
                    .padding(top = 16.dp)
            )
        }
    }
}


///checking attendance

fun fetchDocumentsNotUpdatedToday(callback: (List<Map<String, Any>>, Int) -> Unit) {
    val firestore = FirebaseFirestore.getInstance()
    val devicesCollection = firestore.collection("devices")

    val dateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
    val todayDate = dateFormat.format(Date())
    val yesterdayDate = dateFormat.format(Calendar.getInstance().apply {
        add(Calendar.DATE, -1)
    }.time)

    val resultList = mutableListOf<Map<String, Any>>()
    var emptyAttendanceCount = 0

    devicesCollection.get().addOnSuccessListener { querySnapshot ->
        for (document in querySnapshot) {
            val data = document.data
            val attendanceDate = data["attendance"] as? String
            if (attendanceDate.isNullOrEmpty()) {
                emptyAttendanceCount++
            } else if (attendanceDate != todayDate && attendanceDate != yesterdayDate) {
                val filteredData = data.filterKeys { key ->
                    key !in listOf("password", "verified", "userType", "wasVerifiedBefore")
                }
                resultList.add(filteredData)
            }
        }
        callback(resultList, emptyAttendanceCount)
    }.addOnFailureListener { exception ->
        Log.e("FirestoreError", "Error fetching documents: ${exception.message}")
    }
}

fun generatePdf2(context: Context, data: List<Map<String, Any>>, emptyAttendanceCount: Int, fileName: String) {
    if (data.isEmpty() && emptyAttendanceCount == 0) {
        Log.e("PDF Generation", "No data available to generate the report.")
        return
    }

    val pdfDocument = PdfDocument()
    val pageInfo = PdfDocument.PageInfo.Builder(595, 842, 1).create()

    // Start a page
    var page = pdfDocument.startPage(pageInfo)
    var canvas = page.canvas
    val paint = android.graphics.Paint()
    val titlePaint = android.graphics.Paint()
    titlePaint.textSize = 24f
    titlePaint.isFakeBoldText = true

    val margin = 20f
    var yPosition = margin

    // Draw the title
    canvas.drawText("Devices Attendance Report", margin, yPosition, titlePaint)
    yPosition += titlePaint.textSize + 10f

    paint.textSize = 12f

    // Add empty attendance count
    canvas.drawText("Number of devices with empty attendance: $emptyAttendanceCount", margin, yPosition, titlePaint)
    yPosition += titlePaint.textSize + 20f

    var documentNumber = 1

    // Draw the data
    for (item in data) {
        // Draw the document number
        canvas.drawText("Document #$documentNumber", margin, yPosition, titlePaint)
        yPosition += titlePaint.textSize + 10f

        for ((key, value) in item) {
            if (yPosition > pageInfo.pageHeight - margin) {
                pdfDocument.finishPage(page)
                page = pdfDocument.startPage(pageInfo)
                canvas = page.canvas
                canvas.drawText("Devices Attendance Report (contd.)", margin, margin, titlePaint)
                yPosition = margin + titlePaint.textSize + 10f
            }
            canvas.drawText("$key: ${value.toString()}", margin, yPosition, paint)
            yPosition += paint.textSize + 5f
        }
        yPosition += paint.textSize + 10f

        // Increment the document number after each document
        documentNumber++
    }

    // Finish the page
    pdfDocument.finishPage(page)

    // Write the document content
    val file = File(context.getExternalFilesDir(Environment.DIRECTORY_DOCUMENTS), fileName)
    try {
        pdfDocument.writeTo(FileOutputStream(file))
        Log.d("PDF Generation", "PDF file generated successfully: ${file.absolutePath}")
    } catch (e: IOException) {
        Log.e("PDF Generation", "Error generating PDF file: ${e.message}")
    }

    // Close the document
    pdfDocument.close()
}






