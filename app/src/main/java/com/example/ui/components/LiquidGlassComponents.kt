package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.ui.theme.*

/**
 * ============================================================================
 * LIQUID GLASS REUSABLE UI COMPONENTS
 *
 * Implements the Apple-inspired Liquid Glass / Frosted Glass visual design system:
 * - Content-aware sizing without fixed heights to prevent text overflow.
 * - Minimum 48dp touch targets on interactive controls.
 * - Spring-based button press micro-interactions.
 * - Pure Charcoal Crimson (#242424 / #FF3B45) & Porcelain Crimson (#FAF8F8 / #D92335).
 * - High-contrast text readability in both Light and Dark themes.
 * ============================================================================
 */

@Composable
fun LiquidGlassCard(
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(16.dp),
    backgroundColor: Color? = null,
    borderColor: Color? = null,
    borderWidth: Dp = 1.dp,
    contentPadding: PaddingValues = PaddingValues(16.dp),
    content: @Composable ColumnScope.() -> Unit
) {
    val glass = LocalGlassColors.current
    val actualBg = backgroundColor ?: glass.glassCardBackground
    val actualBorder = borderColor ?: glass.border

    val animatedBg by animateColorAsState(
        targetValue = actualBg,
        animationSpec = tween(240),
        label = "card_bg"
    )
    val animatedBorder by animateColorAsState(
        targetValue = actualBorder,
        animationSpec = tween(240),
        label = "card_border"
    )

    Box(
        modifier = modifier
            .liquidGlass(
                shape = shape,
                backgroundColor = animatedBg,
                borderColor = animatedBorder,
                borderWidth = borderWidth,
                showSpecularHighlight = true
            )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .wrapContentHeight()
                .padding(contentPadding),
            content = content
        )
    }
}

@Composable
fun LiquidGlassElevatedCard(
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(16.dp),
    borderColor: Color? = null,
    contentPadding: PaddingValues = PaddingValues(16.dp),
    content: @Composable ColumnScope.() -> Unit
) {
    val glass = LocalGlassColors.current
    val actualBorder = borderColor ?: glass.borderHighlight.copy(alpha = 0.5f)

    LiquidGlassCard(
        modifier = modifier,
        shape = shape,
        backgroundColor = glass.elevatedSurface.copy(alpha = if (glass.isDark) 0.88f else 0.98f),
        borderColor = actualBorder,
        borderWidth = 1.2.dp,
        contentPadding = contentPadding,
        content = content
    )
}

enum class LiquidGlassButtonVariant {
    PRIMARY,    // Red glass filled with high-contrast text
    SECONDARY,  // Frosted charcoal/pearl glass with subtle border
    MAROON,     // Deep maroon glass
    DANGER,     // Vibrant crimson glass
    GHOST       // Translucent outline
}

@Composable
fun LiquidGlassButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    variant: LiquidGlassButtonVariant = LiquidGlassButtonVariant.PRIMARY,
    icon: ImageVector? = null,
    enabled: Boolean = true,
    isLoading: Boolean = false,
    testTag: String = "liquid_glass_button"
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
        label = "lg_btn_scale"
    )

    val containerColor = when (variant) {
        LiquidGlassButtonVariant.PRIMARY -> glass.primaryAccent
        LiquidGlassButtonVariant.SECONDARY -> glass.surface.copy(alpha = if (glass.isDark) 0.85f else 0.95f)
        LiquidGlassButtonVariant.MAROON -> if (glass.isDark) glass.border else glass.borderMaroon
        LiquidGlassButtonVariant.DANGER -> glass.primaryAccent
        LiquidGlassButtonVariant.GHOST -> Color.Transparent
    }

    val contentColor = when (variant) {
        LiquidGlassButtonVariant.PRIMARY -> glass.buttonText
        LiquidGlassButtonVariant.SECONDARY -> glass.textPrimary
        LiquidGlassButtonVariant.MAROON -> if (glass.isDark) glass.textPrimary else glass.primaryAccent
        LiquidGlassButtonVariant.DANGER -> glass.buttonText
        LiquidGlassButtonVariant.GHOST -> glass.primaryAccent
    }

    val borderStroke = when (variant) {
        LiquidGlassButtonVariant.PRIMARY -> BorderStroke(1.dp, glass.secondaryAccent.copy(alpha = 0.6f))
        LiquidGlassButtonVariant.SECONDARY -> BorderStroke(1.dp, glass.border)
        LiquidGlassButtonVariant.MAROON -> BorderStroke(1.dp, glass.borderHighlight)
        LiquidGlassButtonVariant.DANGER -> BorderStroke(1.dp, glass.secondaryAccent)
        LiquidGlassButtonVariant.GHOST -> BorderStroke(1.dp, glass.primaryAccent.copy(alpha = 0.6f))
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
            containerColor = containerColor,
            contentColor = contentColor,
            disabledContainerColor = glass.surface.copy(alpha = 0.35f),
            disabledContentColor = glass.textDisabled
        ),
        border = borderStroke,
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp)
    ) {
        if (isLoading) {
            CircularProgressIndicator(
                modifier = Modifier.size(20.dp),
                color = contentColor,
                strokeWidth = 2.dp
            )
        } else {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center,
                modifier = Modifier.wrapContentSize()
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
fun LiquidGlassTopBar(
    title: String,
    onBackClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier,
    actions: @Composable RowScope.() -> Unit = {}
) {
    val glass = LocalGlassColors.current

    Box(
        modifier = modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .background(glass.background.copy(alpha = if (glass.isDark) 0.85f else 0.95f))
            .border(
                BorderStroke(
                    1.dp,
                    Brush.verticalGradient(
                        listOf(Color.Transparent, glass.border)
                    )
                )
            )
            .padding(horizontal = 16.dp, vertical = 10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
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
                            .testTag("top_bar_back_button")
                    ) {
                        Text(
                            text = "◀",
                            style = MaterialTheme.typography.titleMedium.copy(
                                color = glass.primaryAccent,
                                fontWeight = FontWeight.Bold
                            )
                        )
                    }
                    Spacer(modifier = Modifier.width(6.dp))
                }
                Text(
                    text = title.uppercase(),
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontFamily = OrbitronFontFamily,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.2.sp,
                        color = glass.textPrimary
                    ),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.End,
                content = actions
            )
        }
    }
}

@Composable
fun LiquidGlassBadge(
    text: String,
    modifier: Modifier = Modifier,
    color: Color? = null,
    textColor: Color? = null
) {
    val glass = LocalGlassColors.current
    val accentColor = color ?: glass.primaryAccent
    val actualTextColor = textColor ?: accentColor

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(6.dp))
            .background(accentColor.copy(alpha = if (glass.isDark) 0.16f else 0.12f))
            .border(BorderStroke(1.dp, accentColor.copy(alpha = 0.50f)), RoundedCornerShape(6.dp))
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
            ),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

/**
 * Modern Segmented Control with spring-animated selected tab indicator.
 */
@Composable
fun <T> LiquidGlassSegmentedControl(
    options: List<Pair<T, String>>,
    selectedOption: T,
    onOptionSelected: (T) -> Unit,
    modifier: Modifier = Modifier
) {
    val glass = LocalGlassColors.current

    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(glass.surface.copy(alpha = if (glass.isDark) 0.65f else 0.90f))
            .border(BorderStroke(1.dp, glass.border), RoundedCornerShape(12.dp))
            .padding(4.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        options.forEach { (option, label) ->
            val isSelected = option == selectedOption
            val itemInteractionSource = remember { MutableInteractionSource() }
            val isItemPressed by itemInteractionSource.collectIsPressedAsState()
            val itemScale by animateFloatAsState(
                targetValue = if (isItemPressed) 0.94f else 1.0f,
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioMediumBouncy,
                    stiffness = Spring.StiffnessMediumLow
                ),
                label = "segItemScale"
            )

            val bg by animateColorAsState(
                targetValue = if (isSelected) glass.primaryAccent else Color.Transparent,
                animationSpec = tween(220),
                label = "segBg"
            )
            val textColor by animateColorAsState(
                targetValue = if (isSelected) glass.buttonText else glass.textSecondary,
                animationSpec = tween(220),
                label = "segText"
            )

            Box(
                modifier = Modifier
                    .weight(1f)
                    .defaultMinSize(minHeight = 44.dp)
                    .graphicsLayer {
                        scaleX = itemScale
                        scaleY = itemScale
                    }
                    .clip(RoundedCornerShape(9.dp))
                    .background(bg)
                    .clickable(
                        interactionSource = itemInteractionSource,
                        indication = null
                    ) { onOptionSelected(option) }
                    .padding(vertical = 10.dp, horizontal = 6.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = label.uppercase(),
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontFamily = OrbitronFontFamily,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                        letterSpacing = 0.8.sp,
                        color = textColor
                    ),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}

/**
 * Premium Frosted Liquid Glass Text Field
 */
@Composable
fun LiquidGlassTextField(
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    placeholder: String = "",
    label: String? = null,
    singleLine: Boolean = true,
    enabled: Boolean = true,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    keyboardActions: KeyboardActions = KeyboardActions.Default,
    testTag: String = "liquid_glass_input"
) {
    val glass = LocalGlassColors.current

    Column(modifier = modifier) {
        if (label != null) {
            Text(
                text = label.uppercase(),
                style = MaterialTheme.typography.labelMedium.copy(
                    fontFamily = OrbitronFontFamily,
                    fontWeight = FontWeight.Bold,
                    color = glass.textPrimary
                ),
                modifier = Modifier.padding(bottom = 6.dp)
            )
        }

        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            modifier = Modifier
                .fillMaxWidth()
                .testTag(testTag),
            enabled = enabled,
            singleLine = singleLine,
            shape = RoundedCornerShape(12.dp),
            placeholder = {
                Text(
                    text = placeholder,
                    style = MaterialTheme.typography.bodyMedium.copy(
                        fontFamily = ShareTechMonoFontFamily,
                        color = glass.textMuted
                    )
                )
            },
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = glass.primaryAccent,
                unfocusedBorderColor = glass.border,
                focusedTextColor = glass.textPrimary,
                unfocusedTextColor = glass.textPrimary,
                focusedContainerColor = glass.inputBackground,
                unfocusedContainerColor = glass.inputBackground,
                cursorColor = glass.primaryAccent
            ),
            textStyle = MaterialTheme.typography.bodyMedium.copy(
                fontFamily = ShareTechMonoFontFamily,
                color = glass.textPrimary
            ),
            keyboardOptions = keyboardOptions,
            keyboardActions = keyboardActions
        )
    }
}

/**
 * Premium Liquid Glass Modal Dialog with realistic frosted backdrop blur and specular border
 */
@Composable
fun LiquidGlassDialog(
    onDismissRequest: () -> Unit,
    title: String,
    content: @Composable () -> Unit,
    confirmButton: @Composable () -> Unit,
    dismissButton: (@Composable () -> Unit)? = null
) {
    val glass = LocalGlassColors.current

    Dialog(
        onDismissRequest = onDismissRequest,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            contentAlignment = Alignment.Center
        ) {
            LiquidGlassCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .wrapContentHeight(),
                shape = RoundedCornerShape(20.dp),
                backgroundColor = glass.surface.copy(alpha = if (glass.isDark) 0.95f else 0.98f),
                borderColor = glass.borderHighlight
            ) {
                Text(
                    text = title.uppercase(),
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontFamily = OrbitronFontFamily,
                        fontWeight = FontWeight.Bold,
                        color = glass.textPrimary
                    )
                )

                Spacer(modifier = Modifier.height(14.dp))

                content()

                Spacer(modifier = Modifier.height(20.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (dismissButton != null) {
                        dismissButton()
                        Spacer(modifier = Modifier.width(10.dp))
                    }
                    confirmButton()
                }
            }
        }
    }
}
