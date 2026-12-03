package com.example.ui.screens

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.components.NyxProgressBar
import com.example.ui.theme.*
import kotlinx.coroutines.delay

@Composable
fun SplashScreen(
    onSplashComplete: () -> Unit
) {
    val transition = rememberInfiniteTransition(label = "grid_pulse")
    val gridAlpha by transition.animateFloat(
        initialValue = 0.4f,
        targetValue = 0.8f,
        animationSpec = infiniteRepeatable(
            animation = tween(1200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "grid_pulse_alpha"
    )

    val scaleAnim = remember { Animatable(0.85f) }
    val alphaAnim = remember { Animatable(0f) }
    val progressAnim = remember { Animatable(0f) }

    LaunchedEffect(Unit) {
        scaleAnim.animateTo(1.0f, tween(600, easing = FastOutSlowInEasing))
        alphaAnim.animateTo(1.0f, tween(400, easing = LinearEasing))
        progressAnim.animateTo(1.0f, tween(1000, easing = LinearEasing))
        delay(200)
        onSplashComplete()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Transparent)
            .testTag("splash_screen"),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier
                .padding(32.dp)
                .scale(scaleAnim.value)
                .alpha(alphaAnim.value)
        ) {
            // Tactical Insignia Frame
            Box(
                modifier = Modifier
                    .size(80.dp)
                    .background(NyxElevatedSurface, RoundedCornerShape(16.dp))
                    .border(1.5.dp, NyxPrimary.copy(alpha = gridAlpha), RoundedCornerShape(16.dp)),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "NX",
                    style = MaterialTheme.typography.displayMedium.copy(
                        fontFamily = OrbitronFontFamily,
                        fontWeight = FontWeight.Black,
                        color = ColorNeonCyanBright,
                        letterSpacing = 2.sp
                    )
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            Text(
                text = "NYXASTRIX",
                style = MaterialTheme.typography.displayLarge.copy(
                    fontFamily = OrbitronFontFamily,
                    fontWeight = FontWeight.Black,
                    letterSpacing = 4.sp,
                    color = ColorNeonCyan
                )
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "THINK. ADAPT. SURVIVE.",
                style = MaterialTheme.typography.labelMedium.copy(
                    fontFamily = ShareTechMonoFontFamily,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 3.sp,
                    color = ColorNeonAcidGreen
                ),
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(36.dp))

            NyxProgressBar(
                progress = progressAnim.value,
                color = ColorNeonCyan,
                trackColor = ColorDeepPurpleContainer,
                height = 4.dp,
                modifier = Modifier.width(180.dp)
            )

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = "INITIALIZING TACTICAL KERNEL...",
                style = MaterialTheme.typography.labelSmall.copy(
                    fontFamily = ShareTechMonoFontFamily,
                    color = ColorNeonCyanDim,
                    letterSpacing = 1.sp
                )
            )
        }
    }
}
