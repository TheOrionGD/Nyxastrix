package com.example

import android.annotation.SuppressLint
import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.datastore.AppearancePreferencesDataStore
import com.example.data.datastore.DataStoreManager
import com.example.ui.theme.GlassDeepMaroon
import com.example.ui.theme.GlassPrimaryBackgroundDark
import com.example.ui.theme.GlassPrimaryRed
import com.example.ui.theme.GlassSecondaryRed
import com.example.ui.theme.OrbitronFontFamily
import com.example.ui.theme.ShareTechMonoFontFamily
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext

/**
 * Lightweight Splash Screen Activity.
 *
 * Provides a minimal, ultra-fast initial entry point:
 * - Uses the strict Charcoal (#242424) window background from styles to prevent white/black flashes.
 * - Displays a simple, smooth fade-in and scale animation of the tactical insignia.
 * - Pre-warms DataStoreManager asynchronously on Dispatchers.IO to hide the initial app initialization period.
 * - Transitions seamlessly into MainActivity with a clean fade animation.
 */
@SuppressLint("CustomSplashScreen")
class SplashActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        requestedOrientation = android.content.pm.ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE
        enableEdgeToEdge()

        val charcoalColor = android.graphics.Color.parseColor("#242424")
        window.statusBarColor = charcoalColor
        window.navigationBarColor = charcoalColor
        window.decorView.setBackgroundColor(charcoalColor)

        setContent {
            SplashContent(
                onSplashFinished = {
                    val intent = Intent(this@SplashActivity, MainActivity::class.java).apply {
                        flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_NEW_TASK
                    }
                    startActivity(intent)
                    overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out)
                    finish()
                }
            )
        }
    }
}

@Composable
fun SplashContent(
    onSplashFinished: () -> Unit
) {
    val alphaAnim = remember { Animatable(0f) }
    val scaleAnim = remember { Animatable(0.92f) }
    val context = androidx.compose.ui.platform.LocalContext.current

    LaunchedEffect(Unit) {
        // Kick off comprehensive background Coroutine-based preloading
        val preloadDeferred = com.example.engine.PreLoadingManager.startPreload(context)

        // Simple, fluid fade-in and gentle scale animation
        scaleAnim.animateTo(
            targetValue = 1.0f,
            animationSpec = tween(durationMillis = 600, easing = FastOutSlowInEasing)
        )
        alphaAnim.animateTo(
            targetValue = 1.0f,
            animationSpec = tween(durationMillis = 400, easing = FastOutSlowInEasing)
        )

        // Await heavy resource and model pre-loading
        preloadDeferred.await()
        delay(200L)

        // Smooth subtle fade-out before transitioning to MainActivity
        alphaAnim.animateTo(
            targetValue = 0f,
            animationSpec = tween(durationMillis = 200, easing = FastOutSlowInEasing)
        )

        onSplashFinished()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(GlassPrimaryBackgroundDark)
            .testTag("lightweight_splash_screen"),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier
                .alpha(alphaAnim.value)
                .scale(scaleAnim.value)
        ) {
            // Tactical Insignia Frame with Dark Maroon Border and Red Accent
            Box(
                modifier = Modifier
                    .size(88.dp)
                    .background(Color(0xFF2C2C2C), RoundedCornerShape(18.dp))
                    .border(1.5.dp, GlassDeepMaroon, RoundedCornerShape(18.dp)),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "NX",
                    fontFamily = OrbitronFontFamily,
                    fontWeight = FontWeight.Black,
                    fontSize = 32.sp,
                    color = GlassPrimaryRed,
                    letterSpacing = 2.sp
                )
            }

            Spacer(modifier = Modifier.height(20.dp))

            Text(
                text = "NYXASTRIX",
                fontFamily = OrbitronFontFamily,
                fontWeight = FontWeight.Black,
                fontSize = 26.sp,
                letterSpacing = 4.sp,
                color = GlassPrimaryRed
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "SYSTEM INITIALIZATION",
                fontFamily = ShareTechMonoFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 11.sp,
                letterSpacing = 2.sp,
                color = GlassSecondaryRed
            )
        }
    }
}
