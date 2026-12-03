package com.example.ui.components

import androidx.compose.animation.core.*
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import com.example.ui.theme.ColorCoolGray
import com.example.ui.theme.ColorNeonGreen
import com.example.ui.theme.ShareTechMonoFontFamily
import kotlinx.coroutines.delay

/**
 * High-tech cybernetic TypewriterText component.
 *
 * Types out sentences character-by-character with organic punctuation cadence,
 * an animated blinking block cursor (▌), and support for instant skip-on-tap.
 */
@Composable
fun TypewriterText(
    text: String,
    modifier: Modifier = Modifier,
    style: TextStyle = MaterialTheme.typography.bodyMedium.copy(
        fontFamily = ShareTechMonoFontFamily
    ),
    color: Color = ColorCoolGray,
    charDelayMillis: Long = 24L,
    startDelayMillis: Long = 180L,
    cursorColor: Color = ColorNeonGreen,
    cursorChar: String = "▌",
    showCursor: Boolean = true,
    textAlign: TextAlign = TextAlign.Start,
    onComplete: (() -> Unit)? = null
) {
    var displayedLength by remember(text) { mutableIntStateOf(0) }
    var isComplete by remember(text) { mutableStateOf(false) }

    // Flashing terminal block cursor animation
    val infiniteTransition = rememberInfiniteTransition(label = "typewriter_cursor")
    val cursorAlpha by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = 0f,
        animationSpec = infiniteRepeatable(
            animation = tween(420, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "cursor_alpha"
    )

    LaunchedEffect(text) {
        displayedLength = 0
        isComplete = false
        delay(startDelayMillis)
        for (i in 1..text.length) {
            displayedLength = i
            val c = text[i - 1]
            // Organic typing cadence with slight pauses on sentence breaks
            val delayDuration = when (c) {
                '.', '!', '?' -> charDelayMillis * 5
                ',', ';', ':' -> charDelayMillis * 2
                ' ' -> charDelayMillis + 6
                else -> charDelayMillis
            }
            delay(delayDuration)
        }
        isComplete = true
        onComplete?.invoke()
    }

    val interactionSource = remember { MutableInteractionSource() }

    val annotatedContent: AnnotatedString = buildAnnotatedString {
        withStyle(style.toSpanStyle().copy(color = color)) {
            append(text.take(displayedLength))
        }
        if (showCursor) {
            withStyle(
                SpanStyle(
                    color = if (cursorAlpha > 0.35f) cursorColor else Color.Transparent,
                    fontWeight = FontWeight.Bold
                )
            ) {
                append(" $cursorChar")
            }
        }
    }

    Box(
        modifier = modifier.clickable(
            interactionSource = interactionSource,
            indication = null
        ) {
            // Instant fast-forward on user tap
            if (!isComplete) {
                displayedLength = text.length
                isComplete = true
                onComplete?.invoke()
            }
        }
    ) {
        Text(
            text = annotatedContent,
            style = style,
            textAlign = textAlign
        )
    }
}
