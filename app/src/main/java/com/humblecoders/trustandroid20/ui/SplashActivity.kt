package com.humblecoders.trustandroid20

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.humblecoders.trustandroid20.ui.theme.TrustAndroid20Theme
import androidx.compose.ui.tooling.preview.Preview

class SplashActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            TrustAndroid20Theme {
                SplashScreen()
            }
        }

        // Check login status and navigate accordingly
        Handler(Looper.getMainLooper()).postDelayed({
            val sharedPreferences = getSharedPreferences("user_prefs", Context.MODE_PRIVATE)
            val isSignedUp = sharedPreferences.getBoolean("is_signed_up", false)
            val email = sharedPreferences.getString("username", "") ?: ""

            val intent = if (isSignedUp && email.isNotEmpty()) {
                Intent(this, MainActivity::class.java).apply {
                    putExtra("destination", "checkScreen")
                    putExtra("email", email)
                }
            } else {
                Intent(this, MainActivity::class.java)
            }
            startActivity(intent)
            finish()
        }, 3000)
    }
}

@Composable
fun SplashScreen() {
    Surface(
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
            ), // Army Green Background
        color = MaterialTheme.colorScheme.background
    ) {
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
                ),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = " APP Scanner",
                fontSize = 20.sp,
                color = Color.White
            )
            Text(
                text = "Designed and Developed",
                fontSize = 20.sp,
                color = Color.White
            )
            Text(
                text = "By",
                fontSize = 20.sp,
                color = Color.White
            )
            Text(
                text = "2 Corps Zone Work Shop",
                fontSize = 20.sp,
                color = Color.White
            )
            Text(
                text = "Patiala",
                fontSize = 20.sp,
                color = Color.White
            )
//            Text(
//                text = " and ",
//                fontSize = 20.sp,
//                color = Color.White
//            )
//            Text(
//                text = "Thapar Institute of Engg. & Tech, Patiala",
//                fontSize = 20.sp,
//                color = Color.White
//            )
            Row {
                val image2: Painter = painterResource(id = R.mipmap.ic_launcher_foreground)
                Image(
                    painter = image2,
                    contentDescription = "Example Image",
                    modifier = Modifier
                        .size(200.dp)
                        .padding(16.dp)
                )
//                val image: Painter = painterResource(id = R.mipmap.ic_tiet_foreground)
//                Image(
//                    painter = image,
//                    contentDescription = "Example Image",
//                    modifier = Modifier
//                        .size(200.dp)
//                        .padding(16.dp)
//                )
            }
        }
    }
}



@Preview(showBackground = true)
@Composable
fun SplashScreenPreview() {
    TrustAndroid20Theme {
        SplashScreen()
    }
}