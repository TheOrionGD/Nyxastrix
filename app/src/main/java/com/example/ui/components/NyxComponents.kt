package com.example.ui.components

import androidx.compose.animation.core.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.*
import com.example.domain.model.Rarity
import com.example.domain.model.ThreatLevel

enum class NyxButtonVariant {
    PRIMARY,
    SUCCESS,
    WARNING,
    DANGER,
    GHOST
}

@Composable
fun NyxButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    variant: NyxButtonVariant = NyxButtonVariant.PRIMARY,
    icon: ImageVector? = null,
    enabled: Boolean = true,
    isLoading: Boolean = false,
    testTag: String = "nyx_button"
) {
    val glass = LocalGlassColors.current
    val appearance = LocalAppearancePreferences.current
    val enableMotion = appearance.interfaceAnimationsEnabled && appearance.animationIntensity != AnimationIntensity.REDUCED

    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()

    val scale by animateFloatAsState(
        targetValue = if (isPressed && enabled && !isLoading && enableMotion) 0.96f else 1.0f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMediumLow
        ),
        label = "nyx_btn_scale"
    )

    val bgColor = when (variant) {
        NyxButtonVariant.PRIMARY,
        NyxButtonVariant.SUCCESS -> glass.primaryAccent
        NyxButtonVariant.WARNING -> glass.secondaryAccent
        NyxButtonVariant.DANGER -> glass.primaryAccent
        NyxButtonVariant.GHOST -> Color.Transparent
    }

    val contentColor = when (variant) {
        NyxButtonVariant.PRIMARY,
        NyxButtonVariant.SUCCESS,
        NyxButtonVariant.WARNING,
        NyxButtonVariant.DANGER -> glass.buttonText
        NyxButtonVariant.GHOST -> glass.primaryAccent
    }

    val borderStroke = when (variant) {
        NyxButtonVariant.GHOST -> BorderStroke(1.dp, glass.primaryAccent.copy(alpha = 0.6f))
        NyxButtonVariant.PRIMARY,
        NyxButtonVariant.SUCCESS -> BorderStroke(1.dp, glass.secondaryAccent.copy(alpha = 0.45f))
        else -> null
    }

    Button(
        onClick = onClick,
        interactionSource = interactionSource,
        modifier = modifier
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .defaultMinSize(minHeight = 48.dp)
            .testTag(testTag),
        enabled = enabled && !isLoading,
        shape = RoundedCornerShape(12.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = bgColor,
            contentColor = contentColor,
            disabledContainerColor = glass.surface.copy(alpha = 0.35f),
            disabledContentColor = glass.textDisabled
        ),
        border = borderStroke,
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp)
    ) {
        if (isLoading) {
            CircularProgressIndicator(
                modifier = Modifier.size(18.dp),
                color = contentColor,
                strokeWidth = 2.dp
            )
        } else {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                if (icon != null) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                        tint = contentColor
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                }
                Text(
                    text = text.uppercase(),
                    style = MaterialTheme.typography.labelLarge.copy(
                        fontFamily = OrbitronFontFamily,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.1.sp,
                        color = contentColor
                    ),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
fun NyxCard(
    modifier: Modifier = Modifier,
    borderColor: Color? = null,
    backgroundColor: Color? = null,
    shape: Shape = RoundedCornerShape(16.dp),
    content: @Composable ColumnScope.() -> Unit
) {
    val glass = LocalGlassColors.current
    val actualBg = backgroundColor ?: glass.glassCardBackground
    val actualBorder = borderColor ?: glass.border

    LiquidGlassCard(
        modifier = modifier,
        shape = shape,
        backgroundColor = actualBg,
        borderColor = actualBorder,
        content = content
    )
}

@Composable
fun NyxElevatedCard(
    modifier: Modifier = Modifier,
    borderColor: Color? = null,
    shape: Shape = RoundedCornerShape(16.dp),
    content: @Composable ColumnScope.() -> Unit
) {
    val glass = LocalGlassColors.current
    val actualBorder = borderColor ?: glass.borderHighlight.copy(alpha = 0.5f)

    LiquidGlassElevatedCard(
        modifier = modifier,
        shape = shape,
        borderColor = actualBorder,
        content = content
    )
}

@Composable
fun NyxBadge(
    text: String,
    modifier: Modifier = Modifier,
    color: Color? = null,
    textColor: Color? = null
) {
    val glass = LocalGlassColors.current
    val actualColor = color ?: glass.primaryAccent
    val actualTextColor = textColor ?: actualColor

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(6.dp))
            .background(actualColor.copy(alpha = if (glass.isDark) 0.18f else 0.12f))
            .border(BorderStroke(1.dp, actualColor.copy(alpha = 0.55f)), RoundedCornerShape(6.dp))
            .padding(horizontal = 8.dp, vertical = 3.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text.uppercase(),
            style = MaterialTheme.typography.labelSmall.copy(
                fontFamily = ShareTechMonoFontFamily,
                fontWeight = FontWeight.Bold,
                color = actualTextColor,
                letterSpacing = 0.8.sp
            )
        )
    }
}

@Composable
fun ThreatBadge(threatLevel: ThreatLevel, modifier: Modifier = Modifier) {
    val glass = LocalGlassColors.current
    val (color, text) = when (threatLevel) {
        ThreatLevel.EASY -> glass.secondaryAccent to "THREAT: LOW"
        ThreatLevel.NORMAL -> glass.primaryAccent to "THREAT: MED"
        ThreatLevel.HARD -> glass.secondaryAccent to "THREAT: HIGH"
        ThreatLevel.EXTREME -> glass.primaryAccent to "THREAT: CRIT"
    }
    NyxBadge(text = text, modifier = modifier, color = color, textColor = color)
}

@Composable
fun RarityBadge(rarity: Rarity, modifier: Modifier = Modifier) {
    val glass = LocalGlassColors.current
    val color = when (rarity) {
        Rarity.COMMON -> glass.textSecondary
        Rarity.UNCOMMON -> glass.mutedAccent
        Rarity.RARE -> glass.secondaryAccent
        Rarity.EPIC -> glass.primaryAccent
        Rarity.LEGENDARY -> glass.primaryAccent
    }
    NyxBadge(text = rarity.label, modifier = modifier, color = color, textColor = color)
}

@Composable
fun NyxProgressBar(
    progress: Float,
    modifier: Modifier = Modifier,
    color: Color? = null,
    trackColor: Color? = null,
    height: Dp = 6.dp
) {
    val glass = LocalGlassColors.current
    val activeColor = color ?: glass.primaryAccent
    val inactiveTrackColor = trackColor ?: glass.surface.copy(alpha = if (glass.isDark) 0.6f else 0.85f)
    val clamped = progress.coerceIn(0f, 1f)

    Box(
        modifier = modifier
            .height(height)
            .fillMaxWidth()
            .clip(RoundedCornerShape(height / 2))
            .background(inactiveTrackColor)
    ) {
        Box(
            modifier = Modifier
                .fillMaxHeight()
                .fillMaxWidth(clamped)
                .clip(RoundedCornerShape(height / 2))
                .background(activeColor)
        )
    }
}

@Composable
fun NyxXpBar(
    currentXp: Int,
    level: Int,
    progress: Float,
    modifier: Modifier = Modifier
) {
    val glass = LocalGlassColors.current

    Column(modifier = modifier) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "LEVEL $level",
                style = MaterialTheme.typography.labelMedium.copy(
                    fontFamily = OrbitronFontFamily,
                    fontWeight = FontWeight.Bold,
                    color = glass.textPrimary
                )
            )
            Text(
                text = "$currentXp XP",
                style = MaterialTheme.typography.labelSmall.copy(
                    fontFamily = ShareTechMonoFontFamily,
                    color = glass.textSecondary
                )
            )
        }
        Spacer(modifier = Modifier.height(4.dp))
        NyxProgressBar(
            progress = progress,
            color = glass.primaryAccent,
            height = 8.dp
        )
    }
}

@Composable
fun NyxStatBar(
    label: String,
    value: Int,
    maxValue: Int = 50,
    color: Color? = null,
    modifier: Modifier = Modifier
) {
    val glass = LocalGlassColors.current
    val activeColor = color ?: glass.primaryAccent

    Column(modifier = modifier) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = label.uppercase(),
                style = MaterialTheme.typography.labelSmall.copy(
                    fontFamily = ShareTechMonoFontFamily,
                    color = glass.textSecondary
                )
            )
            Text(
                text = value.toString(),
                style = MaterialTheme.typography.labelSmall.copy(
                    fontFamily = ShareTechMonoFontFamily,
                    fontWeight = FontWeight.Bold,
                    color = activeColor
                )
            )
        }
        Spacer(modifier = Modifier.height(3.dp))
        NyxProgressBar(
            progress = (value.toFloat() / maxValue.toFloat()).coerceIn(0f, 1f),
            color = activeColor,
            height = 5.dp
        )
    }
}

@Composable
fun NyxTopBar(
    title: String,
    callsign: String? = null,
    level: Int? = null,
    credits: Int? = null,
    onBackClick: (() -> Unit)? = null,
    actions: @Composable RowScope.() -> Unit = {}
) {
    val glass = LocalGlassColors.current

    Surface(
        color = glass.background.copy(alpha = if (glass.isDark) 0.85f else 0.95f),
        modifier = Modifier.fillMaxWidth(),
        border = BorderStroke(1.dp, glass.border)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f, fill = false)
            ) {
                if (onBackClick != null) {
                    IconButton(
                        onClick = onBackClick,
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("nav_back_button")
                    ) {
                        Text(
                            text = "◀",
                            style = MaterialTheme.typography.titleLarge.copy(color = glass.primaryAccent)
                        )
                    }
                    Spacer(modifier = Modifier.width(6.dp))
                }
                Column(modifier = Modifier.weight(1f, fill = false)) {
                    Text(
                        text = title.uppercase(),
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontFamily = OrbitronFontFamily,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.sp,
                            color = glass.textPrimary
                        ),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (callsign != null) {
                        Text(
                            text = "// AGENT: $callsign" + if (level != null) " [LVL $level]" else "",
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = glass.textSecondary,
                                fontFamily = ShareTechMonoFontFamily
                            )
                        )
                    }
                }
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                if (credits != null) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(glass.elevatedSurface)
                            .border(BorderStroke(1.dp, glass.border), RoundedCornerShape(6.dp))
                            .padding(horizontal = 10.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = "CR: $credits",
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontFamily = ShareTechMonoFontFamily,
                                fontWeight = FontWeight.Bold,
                                color = glass.secondaryAccent
                            )
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                }
                actions()
            }
        }
    }
}

@Composable
fun NyxHeaderTag(tag: String, modifier: Modifier = Modifier) {
    val glass = LocalGlassColors.current
    Text(
        text = "// ${tag.uppercase()} //",
        style = MaterialTheme.typography.labelSmall.copy(
            fontFamily = ShareTechMonoFontFamily,
            letterSpacing = 1.5.sp,
            color = glass.primaryAccent,
            fontWeight = FontWeight.Bold
        ),
        modifier = modifier
    )
}

@Composable
fun NyxLoadingIndicator(
    text: String = "SYNCHRONIZING NEURAL STREAM...",
    modifier: Modifier = Modifier
) {
    val glass = LocalGlassColors.current
    val infiniteTransition = rememberInfiniteTransition(label = "pulse")
    val alpha by infiniteTransition.animateFloat(
        initialValue = 0.35f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(800, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "alpha"
    )

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        CircularProgressIndicator(
            color = glass.primaryAccent,
            modifier = Modifier.size(44.dp),
            strokeWidth = 3.dp
        )
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = text,
            style = MaterialTheme.typography.labelMedium.copy(
                fontFamily = ShareTechMonoFontFamily,
                color = glass.textSecondary.copy(alpha = alpha)
            ),
            textAlign = TextAlign.Center
        )
    }
}

@Composable
fun NyxEmptyState(
    title: String,
    message: String,
    actionText: String? = null,
    onActionClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val glass = LocalGlassColors.current

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Box(
            modifier = Modifier
                .size(64.dp)
                .clip(CircleShape)
                .background(glass.elevatedSurface)
                .border(BorderStroke(1.dp, glass.border), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "ø",
                style = MaterialTheme.typography.headlineMedium.copy(
                    fontFamily = OrbitronFontFamily,
                    color = glass.primaryAccent
                )
            )
        }
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = title.uppercase(),
            style = MaterialTheme.typography.titleMedium.copy(
                fontFamily = OrbitronFontFamily,
                fontWeight = FontWeight.Bold,
                color = glass.textPrimary
            ),
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = message,
            style = MaterialTheme.typography.bodyMedium.copy(
                fontFamily = ShareTechMonoFontFamily,
                color = glass.textSecondary
            ),
            textAlign = TextAlign.Center
        )
        if (actionText != null && onActionClick != null) {
            Spacer(modifier = Modifier.height(20.dp))
            NyxButton(
                text = actionText,
                onClick = onActionClick,
                variant = NyxButtonVariant.PRIMARY
            )
        }
    }
}
