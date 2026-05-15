package com.nammayantra.share

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay

@Composable
fun SplashScreen(onSplashFinished: () -> Unit) {

    // This controls the fade-in animation
    var startAnimation by remember { mutableStateOf(false) }

    // animateFloatAsState smoothly changes
    // alpha from 0.0 (invisible) to 1.0 (fully visible)
    val alphaValue by animateFloatAsState(
        targetValue = if (startAnimation) 1f else 0f,
        animationSpec = tween(durationMillis = 1200),
        label = "splash_alpha"
    )

    // LaunchedEffect runs code when screen first appears
    // Like onCreate but for Compose
    LaunchedEffect(key1 = true) {
        startAnimation = true      // start fade in
        delay(2500)                // wait 2.5 seconds
        onSplashFinished()         // go to login
    }

    // SPLASH SCREEN UI
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF1B6B2F)), // dark green background
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.alpha(alphaValue) // fade in effect
        ) {

            Text(
                text = "🚜",
                fontSize = 90.sp
            )

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = "Namma-Yantra Share",
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "Uber for Tractors",
                fontSize = 16.sp,
                color = Color(0xFFB9F6CA),
                fontWeight = FontWeight.Medium
            )

            Spacer(modifier = Modifier.height(60.dp))

            Text(
                text = "Empowering Rural Farmers 🌾",
                fontSize = 13.sp,
                color = Color(0xFF81C784),
                textAlign = TextAlign.Center
            )
        }

        // Version text at bottom
        Text(
            text = "v1.0",
            fontSize = 12.sp,
            color = Color(0xFF4CAF50),
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 32.dp)
                .alpha(alphaValue)
        )
    }
}