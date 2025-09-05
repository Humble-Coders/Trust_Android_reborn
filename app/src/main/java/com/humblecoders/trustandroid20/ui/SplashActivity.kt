package com.humblecoders.trustandroid20.ui

import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.core.*
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.humblecoders.trustandroid20.ui.theme.TrustAndroid20Theme
import androidx.compose.ui.tooling.preview.Preview
import com.humblecoders.trustandroid20.MainActivity
import com.humblecoders.trustandroid20.R

class SplashActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            TrustAndroid20Theme {
                SplashScreen()
            }
        }

        // Check Firebase Auth state and navigate accordingly
        Handler(Looper.getMainLooper()).postDelayed({
            // Simply navigate to MainActivity - it will handle the auth state properly
            val intent = Intent(this, MainActivity::class.java)
            startActivity(intent)
            finish()
        }, 3000)
    }
}

@Composable
fun SplashScreen() {
    // Animation states
    val infiniteTransition = rememberInfiniteTransition(label = "splash_animation")

    // Animated alpha for the bottom text
    val alphaAnimation by infiniteTransition.animateFloat(
        initialValue = 0.3f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(1500, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "alpha_animation"
    )

    // Logo scale animation
    val logoScale by infiniteTransition.animateFloat(
        initialValue = 0.98f,
        targetValue = 1.02f,
        animationSpec = infiniteRepeatable(
            animation = tween(2000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "logo_scale"
    )

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color(0xFF0F1419), // Very dark blue-black
                            Color(0xFF1A1E26), // Dark blue-grey
                            Color(0xFF2D3748), // Medium blue-grey
                            Color(0xFF1A1E26), // Dark blue-grey
                            Color(0xFF0F1419)  // Very dark blue-black
                        ),
                        startY = 0f,
                        endY = Float.POSITIVE_INFINITY
                    )
                )
        ) {
            // Main content centered
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(32.dp),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Logo with subtle animation
                val image: Painter = painterResource(id = R.mipmap.ic_launcher_foreground)
                Image(
                    painter = image,
                    contentDescription = "App Logo",
                    modifier = Modifier
                        .size(120.dp)
                        .graphicsLayer(
                            scaleX = logoScale,
                            scaleY = logoScale
                        )
                )

                Spacer(modifier = Modifier.height(24.dp))

                // App title
                Text(
                    text = "TrustAndroid",
                    fontSize = 32.sp,
                    fontWeight = FontWeight.Light,
                    color = Color.White,
                    textAlign = TextAlign.Center,
                    letterSpacing = 2.sp
                )

                Spacer(modifier = Modifier.height(8.dp))

                // Tagline
                Text(
                    text = "Guarding Android, Securing Trust",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Normal,
                    color = Color(0xFF94A3B8), // Light grey-blue
                    textAlign = TextAlign.Center,
                    letterSpacing = 1.sp
                )
            }

            // Animated bottom text
            Column(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 48.dp)
                    .alpha(alphaAnimation),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Animated line above text
                Box(
                    modifier = Modifier
                        .width(60.dp)
                        .height(2.dp)
                        .background(
                            Brush.horizontalGradient(
                                colors = listOf(
                                    Color.Transparent,
                                    Color(0xFF3B82F6), // Blue
                                    Color.Transparent
                                )
                            )
                        )
                )

                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = "A Humble Solutions Product",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium,
                    color = Color(0xFF94A3B8), // Light grey-blue
                    textAlign = TextAlign.Center,
                    letterSpacing = 1.2.sp
                )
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