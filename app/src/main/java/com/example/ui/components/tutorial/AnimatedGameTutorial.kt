package com.example.ui.components.tutorial

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.domain.model.PuzzleType
import com.example.ui.components.LiquidGlassCard
import com.example.ui.components.NyxButton
import com.example.ui.components.NyxButtonVariant
import com.example.ui.theme.*
import kotlin.math.sin

/**
 * Game functionality tutorials metadata bundle.
 */
enum class TutorialGameMode(
    val title: String,
    val subtitle: String,
    val badge: String,
    val puzzleType: PuzzleType?
) {
    SIGNAL_DECODE(
        title = "Signal Decode",
        subtitle = "Harmonic Waveform Frequency Tuning",
        badge = "WAVE MATCH",
        puzzleType = PuzzleType.SIGNAL_DECODE
    ),
    PACKET_ROUTE(
        title = "Packet Route",
        subtitle = "Neural Mesh Safe-Hop Navigation",
        badge = "ROUTING",
        puzzleType = PuzzleType.PACKET_ROUTE
    ),
    MEMORY_BREACH(
        title = "Memory Breach",
        subtitle = "Volatile RAM Sequence Retention",
        badge = "RECALL",
        puzzleType = PuzzleType.MEMORY_BREACH
    ),
    CIPHER_LAB(
        title = "Cipher Lab",
        subtitle = "Cryptographic Intercept Decryption",
        badge = "DECRYPT",
        puzzleType = PuzzleType.CIPHER_LAB
    ),
    TERMINAL_CHALLENGE(
        title = "Terminal Challenge",
        subtitle = "Mainframe Command Override Execution",
        badge = "CLI CONSOLE",
        puzzleType = PuzzleType.TERMINAL_CHALLENGE
    ),
    HACKING_TERMINAL(
        title = "Hacking Terminal",
        subtitle = "Grid Data-Stream Matrix Alignment",
        badge = "MATRIX STREAM",
        puzzleType = PuzzleType.HACKING_TERMINAL
    ),
    TACTICAL_GRID(
        title = "Tactical Grid",
        subtitle = "Substation Hazard Recon & Clue Harvest",
        badge = "GRID RECON",
        puzzleType = null
    )
}

/**
 * Animated Interactive Tutorial Dialog displaying step-by-step game mechanics
 * with animated visual simulations.
 */
@Composable
fun AnimatedGameTutorialDialog(
    initialMode: TutorialGameMode = TutorialGameMode.SIGNAL_DECODE,
    onDismiss: () -> Unit,
    onLaunchGame: (() -> Unit)? = null
) {
    var selectedMode by remember { mutableStateOf(initialMode) }
    var currentStep by remember { mutableIntStateOf(1) } // 0: Overview, 1: Animated Demo, 2: Tactical Pro Tips
    val glass = LocalGlassColors.current

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            contentAlignment = Alignment.Center
        ) {
            LiquidGlassCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .wrapContentHeight()
                    .testTag("animated_game_tutorial_dialog"),
                shape = RoundedCornerShape(20.dp),
                backgroundColor = glass.surface.copy(alpha = if (glass.isDark) 0.96f else 0.99f),
                borderColor = glass.borderHighlight
            ) {
                // HEADER: Title, Mode Badge, and Close Button
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(4.dp))
                                    .background(glass.primaryAccent.copy(alpha = 0.15f))
                                    .border(1.dp, glass.primaryAccent.copy(alpha = 0.5f), RoundedCornerShape(4.dp))
                                    .padding(horizontal = 6.dp, vertical = 2.dp)
                            ) {
                                Text(
                                    text = selectedMode.badge,
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontFamily = ShareTechMonoFontFamily,
                                        fontWeight = FontWeight.Bold,
                                        color = glass.primaryAccent,
                                        fontSize = 10.sp
                                    )
                                )
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "TACTICAL MANUAL",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontFamily = ShareTechMonoFontFamily,
                                    color = glass.textSecondary,
                                    letterSpacing = 1.sp
                                )
                            )
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = selectedMode.title.uppercase(),
                            style = MaterialTheme.typography.titleLarge.copy(
                                fontFamily = OrbitronFontFamily,
                                fontWeight = FontWeight.Bold,
                                color = glass.textPrimary
                            )
                        )
                        Text(
                            text = selectedMode.subtitle,
                            style = MaterialTheme.typography.bodySmall.copy(
                                fontFamily = ShareTechMonoFontFamily,
                                color = glass.textSecondary
                            )
                        )
                    }

                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier.size(36.dp)
                    ) {
                        Text(
                            text = "✕",
                            style = MaterialTheme.typography.titleMedium.copy(
                                color = glass.textSecondary,
                                fontWeight = FontWeight.Bold
                            )
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // GAME MODE SELECTOR CHIPS
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    TutorialGameMode.values().take(4).forEach { mode ->
                        val isSelected = mode == selectedMode
                        Surface(
                            modifier = Modifier
                                .weight(1f)
                                .height(30.dp)
                                .clip(RoundedCornerShape(6.dp))
                                .clickable {
                                    selectedMode = mode
                                    currentStep = 1
                                },
                            color = if (isSelected) glass.primaryAccent.copy(alpha = 0.22f) else glass.surface,
                            border = BorderStroke(
                                1.dp,
                                if (isSelected) glass.primaryAccent else glass.border
                            )
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = mode.title.split(" ").first().uppercase(),
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontFamily = OrbitronFontFamily,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 9.sp,
                                        color = if (isSelected) glass.primaryAccent else glass.textSecondary
                                    )
                                )
                            }
                        }
                    }
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    TutorialGameMode.values().drop(4).forEach { mode ->
                        val isSelected = mode == selectedMode
                        Surface(
                            modifier = Modifier
                                .weight(1f)
                                .height(30.dp)
                                .clip(RoundedCornerShape(6.dp))
                                .clickable {
                                    selectedMode = mode
                                    currentStep = 1
                                },
                            color = if (isSelected) glass.primaryAccent.copy(alpha = 0.22f) else glass.surface,
                            border = BorderStroke(
                                1.dp,
                                if (isSelected) glass.primaryAccent else glass.border
                            )
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = mode.title.split(" ").first().uppercase(),
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontFamily = OrbitronFontFamily,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 9.sp,
                                        color = if (isSelected) glass.primaryAccent else glass.textSecondary
                                    )
                                )
                            }
                        }
                    }
                }

                // STEP TABS: 0: Objective | 1: Animated Demo | 2: Pro Tips
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(8.dp))
                        .background(glass.surface.copy(alpha = 0.5f))
                        .border(1.dp, glass.border, RoundedCornerShape(8.dp))
                        .padding(3.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    listOf("1. OBJECTIVE", "2. LIVE DEMO", "3. PRO TIPS").forEachIndexed { index, label ->
                        val isStepSelected = currentStep == index
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(32.dp)
                                .clip(RoundedCornerShape(6.dp))
                                .background(if (isStepSelected) glass.primaryAccent else Color.Transparent)
                                .clickable { currentStep = index }
                                .padding(horizontal = 4.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontFamily = OrbitronFontFamily,
                                    fontWeight = if (isStepSelected) FontWeight.Bold else FontWeight.Normal,
                                    fontSize = 9.sp,
                                    color = if (isStepSelected) glass.buttonText else glass.textSecondary
                                )
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // STEP CONTENT CONTAINER
                AnimatedContent(
                    targetState = Pair(selectedMode, currentStep),
                    transitionSpec = {
                        (fadeIn(animationSpec = tween(220)) + scaleIn(initialScale = 0.96f))
                            .togetherWith(fadeOut(animationSpec = tween(150)))
                    },
                    label = "tutorial_step_anim"
                ) { (mode, step) ->
                    when (step) {
                        0 -> TutorialObjectiveView(mode = mode)
                        1 -> TutorialAnimatedSimulationView(mode = mode)
                        2 -> TutorialProTipsView(mode = mode)
                        else -> TutorialAnimatedSimulationView(mode = mode)
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // FOOTER CONTROLS: Previous, Next / Launch
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (currentStep > 0) {
                        NyxButton(
                            text = "PREVIOUS",
                            onClick = { currentStep-- },
                            variant = NyxButtonVariant.GHOST
                        )
                    } else {
                        Spacer(modifier = Modifier.width(10.dp))
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        if (currentStep < 2) {
                            NyxButton(
                                text = "NEXT STEP",
                                onClick = { currentStep++ },
                                variant = NyxButtonVariant.PRIMARY
                            )
                        } else {
                            NyxButton(
                                text = if (onLaunchGame != null) "START OPERATION" else "GOT IT, CLOSE",
                                onClick = {
                                    if (onLaunchGame != null) onLaunchGame() else onDismiss()
                                },
                                variant = NyxButtonVariant.PRIMARY
                            )
                        }
                    }
                }
            }
        }
    }
}

// ============================================================================
// STEP 1: OBJECTIVE VIEW
// ============================================================================
@Composable
private fun TutorialObjectiveView(mode: TutorialGameMode) {
    val glass = LocalGlassColors.current

    val (missionGoal, failureCondition, rewardIntel) = when (mode) {
        TutorialGameMode.SIGNAL_DECODE -> Triple(
            "Harmonize your transceiver's frequency, phase, and amplitude sliders to merge with the target carrier transmission within 8% tolerance.",
            "Excessive time elapsed or desynchronization faults deplete trace detection firewall.",
            "Unlocks compromised audio telemetry and decrypts satellite relay coordinates."
        )
        TutorialGameMode.PACKET_ROUTE -> Triple(
            "Construct a contiguous neural packet trajectory starting from SOURCE and ending at TARGET through safe relay nodes.",
            "Routing through compromised malware nodes immediately adds fault corruptions and trips IDS alerts.",
            "Bypasses corporate subnet intrusion detection systems with zero trace signatures."
        )
        TutorialGameMode.MEMORY_BREACH -> Triple(
            "Retain the volatile cryptographic numerical sequence displayed during the memory exposure phase, then recreate it in exact order.",
            "A single misplaced digit corrupts the RAM buffer, triggering instant fault counters.",
            "Recovers high-entropy volatile master keys directly from compromised hardware RAM."
        )
        TutorialGameMode.CIPHER_LAB -> Triple(
            "Analyze encrypted adversary communications using classical substitution and transposition algorithms. Enter the decrypted plaintext keyword.",
            "Submitting invalid keywords counts as a failed decryption attempt.",
            "Exposes underlying syndicates, secret passwords, and classified evidence boards."
        )
        TutorialGameMode.TERMINAL_CHALLENGE -> Triple(
            "Interact with the simulated mainframe command line. Input protocol commands in sequence to bypass administrative access levels.",
            "Invalid command syntax triggers security daemon lockouts.",
            "Grants root privileges to weaponized autonomous mainframes."
        )
        TutorialGameMode.HACKING_TERMINAL -> Triple(
            "Rotate and link adjacent grid data-streams to align matching cryptographic protocols across rows and columns.",
            "Exceeding move budgets before alignment locks the target sector.",
            "Generates maximum tactical multiplier score and unlocks neural upgrades."
        )
        TutorialGameMode.TACTICAL_GRID -> Triple(
            "Expend Action Points (AP) to deploy tactical sensor probes, reveal unmapped grid cells, harvest clues, and avoid high-voltage hazards.",
            "Stepping directly into unprobed high-voltage hazards depletes your shields and health.",
            "Discovers vital mission investigation clues required to dismantle adversary firewalls."
        )
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
    ) {
        TutorialInfoBox(
            title = "PRIMARY OBJECTIVE",
            text = missionGoal,
            color = glass.primaryAccent
        )
        Spacer(modifier = Modifier.height(10.dp))
        TutorialInfoBox(
            title = "FAIL CONDITIONS & HAZARDS",
            text = failureCondition,
            color = Color(0xFFFF5964)
        )
        Spacer(modifier = Modifier.height(10.dp))
        TutorialInfoBox(
            title = "TACTICAL YIELD",
            text = rewardIntel,
            color = glass.secondaryAccent
        )
    }
}

// ============================================================================
// STEP 2: ANIMATED SIMULATION VIEW
// ============================================================================
@Composable
private fun TutorialAnimatedSimulationView(mode: TutorialGameMode) {
    val glass = LocalGlassColors.current

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(glass.surface.copy(alpha = 0.5f))
            .border(1.dp, glass.border, RoundedCornerShape(12.dp))
            .padding(12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(170.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(Color(0xFF141414))
                .border(1.dp, glass.borderHighlight.copy(alpha = 0.35f), RoundedCornerShape(8.dp)),
            contentAlignment = Alignment.Center
        ) {
            when (mode) {
                TutorialGameMode.SIGNAL_DECODE -> AnimatedSignalDecodeCanvas()
                TutorialGameMode.PACKET_ROUTE -> AnimatedPacketRouteCanvas()
                TutorialGameMode.MEMORY_BREACH -> AnimatedMemoryBreachCanvas()
                TutorialGameMode.CIPHER_LAB -> AnimatedCipherLabCanvas()
                TutorialGameMode.TERMINAL_CHALLENGE -> AnimatedTerminalChallengeCanvas()
                TutorialGameMode.HACKING_TERMINAL -> AnimatedHackingTerminalCanvas()
                TutorialGameMode.TACTICAL_GRID -> AnimatedTacticalGridCanvas()
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Dynamic Interactive Legend
        val legendText = when (mode) {
            TutorialGameMode.SIGNAL_DECODE -> "Adjust tuning sliders until both waveforms merge into a single glowing harmonic."
            TutorialGameMode.PACKET_ROUTE -> "Tap adjacent nodes to chart safe green trajectory. Never path through red hazards."
            TutorialGameMode.MEMORY_BREACH -> "Watch the sequence during the countdown, then enter the numbers in exact order."
            TutorialGameMode.CIPHER_LAB -> "Inspect character offset (+3 shown). Decrypt letters sequentially to reveal keyword."
            TutorialGameMode.TERMINAL_CHALLENGE -> "Input listed protocol commands in terminal order to unlock mainframe bypass."
            TutorialGameMode.HACKING_TERMINAL -> "Tap grid nodes to align matching protocol streams and trigger chain combos."
            TutorialGameMode.TACTICAL_GRID -> "Deploy sensor probes to scan unexplored tiles and locate investigation clues."
        }

        Text(
            text = legendText,
            style = MaterialTheme.typography.bodySmall.copy(
                fontFamily = ShareTechMonoFontFamily,
                color = glass.textSecondary,
                textAlign = TextAlign.Center
            ),
            modifier = Modifier.padding(horizontal = 8.dp)
        )
    }
}

// ============================================================================
// STEP 3: PRO TIPS VIEW
// ============================================================================
@Composable
private fun TutorialProTipsView(mode: TutorialGameMode) {
    val glass = LocalGlassColors.current

    val tips = when (mode) {
        TutorialGameMode.SIGNAL_DECODE -> listOf(
            "TUNE FREQUENCY FIRST: Frequency matches wave width; amplitude matches height. Match frequency first for easiest alignment.",
            "USE HINTS WISELY: Tapping HINT instantly locks one of the three parameters into safe tolerance.",
            "SPEED MULTIPLIER: Completing the decode within the first 15 seconds grants maximum 3-star tactical speed bonus."
        )
        TutorialGameMode.PACKET_ROUTE -> listOf(
            "MINIMUM HOP RULE: The packet must traverse at least 3 nodes to evade intrusion trace algorithms.",
            "PATH BACKTRACKING: If you make a wrong move, tap the previous node to safely rewind your path.",
            "COMPROMISED NODES: Nodes pulsing red add instant faults and decrease operation final score."
        )
        TutorialGameMode.MEMORY_BREACH -> listOf(
            "CHUNK DIGITS: Group numbers into pairs (e.g., 47 - 19) to dramatically improve working memory retention.",
            "NO RUSH DURING RECALL: The recall phase is not strictly timed—focus entirely on 100% accuracy.",
            "NEURAL DECK BOOST: Equipping high-tier Cyber Decks in Inventory slows down sequence display speed."
        )
        TutorialGameMode.CIPHER_LAB -> listOf(
            "LOOK AT VOWELS: Focus on decrypting common 3-letter endings like 'ING', 'ION', or common vowels first.",
            "FREE HINT CLUES: Tactical question clues reveal the exact offset method (e.g. ROT-3 or Caesar cipher).",
            "UPPERCASE MATTERS: Type the plaintext in uppercase or lowercase—the engine automatically normalizes submissions."
        )
        TutorialGameMode.TERMINAL_CHALLENGE -> listOf(
            "AUTOCOMPLETE SUGGESTIONS: Tap suggested command chips below the console to paste commands instantly.",
            "CHECK SYNTAX: Commands like 'status', 'override --bypass', and 'inject' must follow the mission prompt.",
            "ERROR CLEAR: If an error is triggered, read the console feedback message to deduce the required override parameter."
        )
        TutorialGameMode.HACKING_TERMINAL -> listOf(
            "CHAIN ALIGNMENTS: Aligning 3 matching symbols in a single move generates massive XP and credit payouts.",
            "WATCH MOVE COUNTER: Keep moves under 10 for a guaranteed Perfect Victory accreditation.",
            "OVERCLOCK AP: Use the tactical overclock button when available to gain free alignment swaps."
        )
        TutorialGameMode.TACTICAL_GRID -> listOf(
            "PROBE BEFORE ENTERING: Never blind-step into unprobed fog; always expend 1 AP to scan ahead.",
            "SHIELD RECHARGE: Equipping defensive neural gear restores 20 shield points at the start of each operation.",
            "CLUE SYNERGY: Solving tactical clues weakens the main campaign boss's encryption resistance by 25%."
        )
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        tips.forEachIndexed { index, tip ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(8.dp))
                    .background(glass.surface.copy(alpha = 0.5f))
                    .border(1.dp, glass.border, RoundedCornerShape(8.dp))
                    .padding(10.dp),
                verticalAlignment = Alignment.Top
            ) {
                Box(
                    modifier = Modifier
                        .size(20.dp)
                        .clip(CircleShape)
                        .background(glass.primaryAccent.copy(alpha = 0.2f))
                        .border(1.dp, glass.primaryAccent, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "${index + 1}",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.Bold,
                            color = glass.primaryAccent,
                            fontSize = 11.sp
                        )
                    )
                }
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    text = tip,
                    style = MaterialTheme.typography.bodySmall.copy(
                        fontFamily = ShareTechMonoFontFamily,
                        color = glass.textPrimary,
                        lineHeight = 16.sp
                    ),
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun TutorialInfoBox(title: String, text: String, color: Color) {
    val glass = LocalGlassColors.current
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(8.dp))
            .background(glass.surface.copy(alpha = 0.45f))
            .border(1.dp, color.copy(alpha = 0.45f), RoundedCornerShape(8.dp))
            .padding(10.dp)
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.labelSmall.copy(
                fontFamily = OrbitronFontFamily,
                fontWeight = FontWeight.Bold,
                color = color,
                fontSize = 10.sp
            )
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = text,
            style = MaterialTheme.typography.bodySmall.copy(
                fontFamily = ShareTechMonoFontFamily,
                color = glass.textPrimary,
                lineHeight = 16.sp
            )
        )
    }
}

// ============================================================================
// ANIMATED CANVAS SIMULATIONS FOR EVERY SINGLE GAME TYPE
// ============================================================================

/**
 * 1. SIGNAL DECODE ANIMATED SIMULATION
 */
@Composable
fun AnimatedSignalDecodeCanvas() {
    val infiniteTransition = rememberInfiniteTransition(label = "signal_anim")
    val phaseAnim by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 6.28318f,
        animationSpec = infiniteRepeatable(tween(2400, easing = LinearEasing), RepeatMode.Restart),
        label = "phase"
    )
    val syncPulse by infiniteTransition.animateFloat(
        initialValue = 0.2f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(tween(1800, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "syncPulse"
    )

    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val width = size.width
            val height = size.height
            val centerY = height / 2f

            // Background grid lines
            for (x in 0..width.toInt() step 40) {
                drawLine(Color(0x1AFFFFFF), Offset(x.toFloat(), 0f), Offset(x.toFloat(), height), 1f)
            }
            for (y in 0..height.toInt() step 30) {
                drawLine(Color(0x1AFFFFFF), Offset(0f, y.toFloat()), Offset(width, y.toFloat()), 1f)
            }

            // Target Sine Wave (Crimson)
            val targetPath = Path()
            val userPath = Path()

            val freqTarget = 0.035f
            val freqUser = 0.035f + (1f - syncPulse) * 0.02f
            val ampTarget = height * 0.28f
            val ampUser = height * 0.28f * (0.8f + syncPulse * 0.2f)

            for (x in 0..width.toInt()) {
                val targetY = centerY + sin(x * freqTarget + phaseAnim) * ampTarget
                val userY = centerY + sin(x * freqUser + phaseAnim * (0.9f + syncPulse * 0.1f)) * ampUser

                if (x == 0) {
                    targetPath.moveTo(0f, targetY)
                    userPath.moveTo(0f, userY)
                } else {
                    targetPath.lineTo(x.toFloat(), targetY)
                    userPath.lineTo(x.toFloat(), userY)
                }
            }

            // Draw target carrier wave
            drawPath(
                path = targetPath,
                color = Color(0xFFFF3B45),
                style = Stroke(width = 3.5f)
            )

            // Draw user tuning wave
            drawPath(
                path = userPath,
                color = Color(0xFF64D2FF).copy(alpha = 0.75f + syncPulse * 0.25f),
                style = Stroke(
                    width = 2.5f,
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 6f), phaseAnim * 10f)
                )
            )

            // Center harmonic lock circle
            if (syncPulse > 0.85f) {
                drawCircle(
                    color = Color(0xFFFF3B45).copy(alpha = (syncPulse - 0.85f) * 6f),
                    radius = 32f * syncPulse,
                    center = Offset(width / 2f, centerY),
                    style = Stroke(width = 3f)
                )
            }
        }

        // Animated Status Label
        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 8.dp)
                .clip(RoundedCornerShape(4.dp))
                .background(Color(0xD9000000))
                .border(1.dp, if (syncPulse > 0.8f) Color(0xFFFF3B45) else Color(0xFF64D2FF), RoundedCornerShape(4.dp))
                .padding(horizontal = 8.dp, vertical = 3.dp)
        ) {
            val syncPercent = (syncPulse * 100).toInt()
            Text(
                text = if (syncPulse > 0.85f) "HARMONIC LOCK: $syncPercent% [ALIGNED]" else "TUNING FREQUENCY... $syncPercent%",
                style = MaterialTheme.typography.labelSmall.copy(
                    fontFamily = OrbitronFontFamily,
                    fontWeight = FontWeight.Bold,
                    color = if (syncPulse > 0.85f) Color(0xFFFF3B45) else Color(0xFF64D2FF),
                    fontSize = 10.sp
                )
            )
        }
    }
}

/**
 * 2. PACKET ROUTE ANIMATED SIMULATION
 */
@Composable
fun AnimatedPacketRouteCanvas() {
    val infiniteTransition = rememberInfiniteTransition(label = "packet_anim")
    val packetProgress by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 3f,
        animationSpec = infiniteRepeatable(tween(3000, easing = LinearEasing), RepeatMode.Restart),
        label = "packetProgress"
    )
    val hazardPulse by infiniteTransition.animateFloat(
        initialValue = 0.3f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(tween(800, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "hazardPulse"
    )

    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height

            val nodeSrc = Offset(w * 0.15f, h * 0.5f)
            val nodeA = Offset(w * 0.38f, h * 0.25f)
            val nodeHazard = Offset(w * 0.50f, h * 0.70f)
            val nodeB = Offset(w * 0.65f, h * 0.30f)
            val nodeTgt = Offset(w * 0.85f, h * 0.5f)

            // Safe path edges (SRC -> A -> B -> TGT)
            drawLine(Color(0xFF00E5FF).copy(alpha = 0.5f), nodeSrc, nodeA, 2.5f)
            drawLine(Color(0xFF00E5FF).copy(alpha = 0.5f), nodeA, nodeB, 2.5f)
            drawLine(Color(0xFF00E5FF).copy(alpha = 0.5f), nodeB, nodeTgt, 2.5f)

            // Compromised danger edges (SRC -> HAZARD -> TGT)
            drawLine(
                Color(0xFFFF3B45).copy(alpha = 0.35f),
                nodeSrc,
                nodeHazard,
                2f,
                pathEffect = PathEffect.dashPathEffect(floatArrayOf(6f, 6f), 0f)
            )
            drawLine(
                Color(0xFFFF3B45).copy(alpha = 0.35f),
                nodeHazard,
                nodeTgt,
                2f,
                pathEffect = PathEffect.dashPathEffect(floatArrayOf(6f, 6f), 0f)
            )

            // Draw nodes
            fun drawNode(pos: Offset, color: Color, label: String, radius: Float = 16f) {
                drawCircle(color.copy(alpha = 0.25f), radius * 1.5f, pos)
                drawCircle(color, radius, pos)
                drawCircle(Color.White, radius * 0.4f, pos)
            }

            drawNode(nodeSrc, Color(0xFF00E5FF), "SRC", 14f)
            drawNode(nodeA, Color(0xFF00E5FF), "A", 12f)
            drawNode(nodeB, Color(0xFF00E5FF), "B", 12f)
            drawNode(nodeTgt, Color(0xFFFFD600), "TGT", 16f)

            // Hazard node (Flashing red skull/warning)
            drawCircle(Color(0xFFFF3B45).copy(alpha = hazardPulse * 0.4f), 24f * hazardPulse, nodeHazard)
            drawCircle(Color(0xFFFF3B45), 14f, nodeHazard)
            drawCircle(Color.Black, 6f, nodeHazard)

            // Animated Packet traveling along safe path
            val currentPos = when {
                packetProgress <= 1f -> Offset(
                    nodeSrc.x + (nodeA.x - nodeSrc.x) * packetProgress,
                    nodeSrc.y + (nodeA.y - nodeSrc.y) * packetProgress
                )
                packetProgress <= 2f -> {
                    val p = packetProgress - 1f
                    Offset(
                        nodeA.x + (nodeB.x - nodeA.x) * p,
                        nodeA.y + (nodeB.y - nodeA.y) * p
                    )
                }
                else -> {
                    val p = packetProgress - 2f
                    Offset(
                        nodeB.x + (nodeTgt.x - nodeB.x) * p,
                        nodeB.y + (nodeTgt.y - nodeB.y) * p
                    )
                }
            }

            // Draw glowing packet beacon
            drawCircle(Color(0xFF00E5FF).copy(alpha = 0.6f), 18f, currentPos)
            drawCircle(Color.White, 7f, currentPos)
        }

        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 8.dp)
                .clip(RoundedCornerShape(4.dp))
                .background(Color(0xD9000000))
                .border(1.dp, Color(0xFF00E5FF), RoundedCornerShape(4.dp))
                .padding(horizontal = 8.dp, vertical = 3.dp)
        ) {
            val hop = (packetProgress.toInt() + 1).coerceAtMost(3)
            Text(
                text = "PACKET IN TRANSIT: HOP $hop/3 [SAFE ROUTE - 0 FAULTS]",
                style = MaterialTheme.typography.labelSmall.copy(
                    fontFamily = OrbitronFontFamily,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF00E5FF),
                    fontSize = 10.sp
                )
            )
        }
    }
}

/**
 * 3. MEMORY BREACH ANIMATED SIMULATION
 */
@Composable
fun AnimatedMemoryBreachCanvas() {
    val infiniteTransition = rememberInfiniteTransition(label = "memory_anim")
    val cycleProgress by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(3600, easing = LinearEasing), RepeatMode.Restart),
        label = "cycle"
    )

    val sequence = listOf("7", "2", "9", "4")
    val activeTappedIndex = when {
        cycleProgress < 0.40f -> -1 // Memorization phase
        cycleProgress < 0.55f -> 0  // Tap 7
        cycleProgress < 0.70f -> 1  // Tap 2
        cycleProgress < 0.85f -> 2  // Tap 9
        else -> 3                   // Tap 4
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(10.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceEvenly
    ) {
        // Phase Banner
        val isMemorizePhase = cycleProgress < 0.40f
        Text(
            text = if (isMemorizePhase) "PHASE 1: MEMORIZE SEQUENCE" else "PHASE 2: RECONSTRUCT KEYPAD",
            style = MaterialTheme.typography.labelSmall.copy(
                fontFamily = OrbitronFontFamily,
                fontWeight = FontWeight.Bold,
                color = if (isMemorizePhase) Color(0xFFFFD600) else Color(0xFF00E5FF),
                fontSize = 10.sp
            )
        )

        // Slots Display
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            sequence.forEachIndexed { index, digit ->
                val isRevealed = isMemorizePhase || index <= activeTappedIndex
                val isSuccess = !isMemorizePhase && index <= activeTappedIndex
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(RoundedCornerShape(6.dp))
                        .background(
                            when {
                                isSuccess -> Color(0xFF00E5FF).copy(alpha = 0.25f)
                                isMemorizePhase -> Color(0xFFFF3B45).copy(alpha = 0.25f)
                                else -> Color(0xFF222222)
                            }
                        )
                        .border(
                            1.5.dp,
                            when {
                                isSuccess -> Color(0xFF00E5FF)
                                isMemorizePhase -> Color(0xFFFF3B45)
                                else -> Color(0xFF444444)
                            },
                            RoundedCornerShape(6.dp)
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = if (isRevealed) digit else "•",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontFamily = OrbitronFontFamily,
                            fontWeight = FontWeight.Bold,
                            color = if (isSuccess) Color(0xFF00E5FF) else if (isRevealed) Color.White else Color.Gray
                        )
                    )
                }
            }
        }

        // Tap simulation keypad
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            listOf("2", "4", "7", "9").forEach { key ->
                val isCurrentlyPressed = !isMemorizePhase &&
                        ((activeTappedIndex >= 0 && sequence[activeTappedIndex] == key))

                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .clip(RoundedCornerShape(4.dp))
                        .background(if (isCurrentlyPressed) Color(0xFF00E5FF) else Color(0xFF1E1E1E))
                        .border(1.dp, if (isCurrentlyPressed) Color.White else Color(0xFF3B0A16), RoundedCornerShape(4.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = key,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = ShareTechMonoFontFamily,
                            fontWeight = FontWeight.Bold,
                            color = if (isCurrentlyPressed) Color.Black else Color.White
                        )
                    )
                }
            }
        }
    }
}

/**
 * 4. CIPHER LAB ANIMATED SIMULATION
 */
@Composable
fun AnimatedCipherLabCanvas() {
    val infiniteTransition = rememberInfiniteTransition(label = "cipher_anim")
    val shiftAnim by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 3f,
        animationSpec = infiniteRepeatable(tween(2800, easing = FastOutSlowInEasing), RepeatMode.Restart),
        label = "shift"
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceEvenly
    ) {
        Text(
            text = "ALGORITHM: CAESAR (+3 SHIFT DECODE)",
            style = MaterialTheme.typography.labelSmall.copy(
                fontFamily = OrbitronFontFamily,
                fontWeight = FontWeight.Bold,
                color = Color(0xFFFF3B45),
                fontSize = 10.sp
            )
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            val pairs = listOf(
                Pair("K", "H"),
                Pair("H", "E"),
                Pair("O", "L"),
                Pair("O", "L"),
                Pair("R", "O")
            )

            pairs.forEachIndexed { idx, (cipher, plain) ->
                val isDecoded = shiftAnim >= (idx * 0.6f)
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    // Cipher letter
                    Box(
                        modifier = Modifier
                            .size(28.dp)
                            .clip(RoundedCornerShape(4.dp))
                            .background(Color(0xFF2C2C2C))
                            .border(1.dp, Color(0xFFFF3B45), RoundedCornerShape(4.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = cipher,
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontFamily = OrbitronFontFamily,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFFFF6B74)
                            )
                        )
                    }

                    Text(
                        text = "↓ -3",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = ShareTechMonoFontFamily,
                            color = Color.Gray,
                            fontSize = 8.sp
                        )
                    )

                    // Decoded plain letter
                    Box(
                        modifier = Modifier
                            .size(28.dp)
                            .clip(RoundedCornerShape(4.dp))
                            .background(if (isDecoded) Color(0xFF00E5FF).copy(alpha = 0.25f) else Color(0xFF1E1E1E))
                            .border(1.dp, if (isDecoded) Color(0xFF00E5FF) else Color(0xFF333333), RoundedCornerShape(4.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = if (isDecoded) plain else "?",
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontFamily = OrbitronFontFamily,
                                fontWeight = FontWeight.Bold,
                                color = if (isDecoded) Color(0xFF00E5FF) else Color.DarkGray
                            )
                        )
                    }
                }
            }
        }

        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(4.dp))
                .background(Color(0xD9000000))
                .border(1.dp, Color(0xFF00E5FF), RoundedCornerShape(4.dp))
                .padding(horizontal = 8.dp, vertical = 3.dp)
        ) {
            Text(
                text = if (shiftAnim >= 2.5f) "CIPHER SOLVED: HELLO [VALIDATED]" else "DECRYPTING KEYSTREAM...",
                style = MaterialTheme.typography.labelSmall.copy(
                    fontFamily = OrbitronFontFamily,
                    fontWeight = FontWeight.Bold,
                    color = if (shiftAnim >= 2.5f) Color(0xFF00E5FF) else Color(0xFFFF6B74),
                    fontSize = 10.sp
                )
            )
        }
    }
}

/**
 * 5. TERMINAL CHALLENGE ANIMATED SIMULATION
 */
@Composable
fun AnimatedTerminalChallengeCanvas() {
    val infiniteTransition = rememberInfiniteTransition(label = "terminal_anim")
    val textIndex by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 20f,
        animationSpec = infiniteRepeatable(tween(3200, easing = LinearEasing), RepeatMode.Restart),
        label = "cursorTyping"
    )

    val fullCommand = "root.override(0xAF)"
    val typedLength = textIndex.toInt().coerceIn(0, fullCommand.length)
    val typedSub = fullCommand.substring(0, typedLength)
    val isComplete = typedLength == fullCommand.length

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(10.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "MAINFRAME TACTICAL TERMINAL // ROOT",
                style = MaterialTheme.typography.labelSmall.copy(
                    fontFamily = OrbitronFontFamily,
                    color = Color(0xFFFF3B45),
                    fontSize = 9.sp
                )
            )
            Text(
                text = "PORT: 8080",
                style = MaterialTheme.typography.labelSmall.copy(
                    fontFamily = ShareTechMonoFontFamily,
                    color = Color.Gray,
                    fontSize = 9.sp
                )
            )
        }

        Column(modifier = Modifier.fillMaxWidth()) {
            Text(
                text = "SYSTEM: CHALLENGE AUTH LEVEL 3 REQUIRED",
                style = MaterialTheme.typography.bodySmall.copy(
                    fontFamily = ShareTechMonoFontFamily,
                    color = Color.LightGray,
                    fontSize = 10.sp
                )
            )
            Spacer(modifier = Modifier.height(4.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = "nyx@substation:~$ ",
                    style = MaterialTheme.typography.bodySmall.copy(
                        fontFamily = ShareTechMonoFontFamily,
                        color = Color(0xFFFF6B74),
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.sp
                    )
                )
                Text(
                    text = typedSub,
                    style = MaterialTheme.typography.bodySmall.copy(
                        fontFamily = ShareTechMonoFontFamily,
                        color = Color(0xFF00E5FF),
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.sp
                    )
                )
                Text(
                    text = if ((textIndex.toInt() % 2 == 0)) "█" else " ",
                    style = MaterialTheme.typography.bodySmall.copy(
                        fontFamily = ShareTechMonoFontFamily,
                        color = Color(0xFF00E5FF),
                        fontSize = 11.sp
                    )
                )
            }
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(4.dp))
                .background(if (isComplete) Color(0xFF00E5FF).copy(alpha = 0.2f) else Color(0xFF1A1A1A))
                .border(1.dp, if (isComplete) Color(0xFF00E5FF) else Color(0xFF333333), RoundedCornerShape(4.dp))
                .padding(vertical = 4.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = if (isComplete) ">> ACCESS GRANTED // OVERRIDE ACTIVE <<" else "AWAITING INTRUSION COMMAND...",
                style = MaterialTheme.typography.labelSmall.copy(
                    fontFamily = OrbitronFontFamily,
                    fontWeight = FontWeight.Bold,
                    color = if (isComplete) Color(0xFF00E5FF) else Color.Gray,
                    fontSize = 10.sp
                )
            )
        }
    }
}

/**
 * 6. HACKING TERMINAL (MATRIX STREAM ALIGN) ANIMATED SIMULATION
 */
@Composable
fun AnimatedHackingTerminalCanvas() {
    val infiniteTransition = rememberInfiniteTransition(label = "matrix_anim")
    val sweepY by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(2500, easing = LinearEasing), RepeatMode.Restart),
        label = "matrixSweep"
    )

    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val cols = 6
            val rows = 4
            val cellW = size.width / cols
            val cellH = size.height / rows

            // Draw grid
            for (r in 0 until rows) {
                for (c in 0 until cols) {
                    val isMatchedStream = (r == 1 && c in 2..4)
                    val bgCol = if (isMatchedStream) Color(0xFFFF3B45).copy(alpha = 0.4f) else Color.Transparent
                    drawRect(
                        color = bgCol,
                        topLeft = Offset(c * cellW + 2f, r * cellH + 2f),
                        size = Size(cellW - 4f, cellH - 4f)
                    )
                    drawRect(
                        color = if (isMatchedStream) Color(0xFFFF3B45) else Color(0x22FFFFFF),
                        topLeft = Offset(c * cellW + 2f, r * cellH + 2f),
                        size = Size(cellW - 4f, cellH - 4f),
                        style = Stroke(width = 1f)
                    )
                }
            }

            // Laser scanline sweeping vertically
            val scanLineY = sweepY * size.height
            drawLine(
                brush = Brush.horizontalGradient(
                    colors = listOf(Color.Transparent, Color(0xFF00E5FF), Color.Transparent)
                ),
                start = Offset(0f, scanLineY),
                end = Offset(size.width, scanLineY),
                strokeWidth = 2f
            )
        }

        // Overlay text
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.SpaceAround
        ) {
            val hexRows = listOf(
                listOf("7A", "F2", "0E", "3C", "9B", "1D"),
                listOf("C4", "88", "AA", "AA", "AA", "E5"),
                listOf("12", "D0", "34", "F8", "71", "00"),
                listOf("8B", "4E", "99", "6A", "B2", "FF")
            )
            hexRows.forEachIndexed { rIdx, row ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceAround
                ) {
                    row.forEachIndexed { cIdx, hex ->
                        val isMatched = (rIdx == 1 && cIdx in 2..4)
                        Text(
                            text = hex,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontFamily = ShareTechMonoFontFamily,
                                fontWeight = if (isMatched) FontWeight.Bold else FontWeight.Normal,
                                color = if (isMatched) Color(0xFFFF3B45) else Color.LightGray,
                                fontSize = 11.sp
                            )
                        )
                    }
                }
            }
        }

        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 6.dp)
                .clip(RoundedCornerShape(4.dp))
                .background(Color(0xD9000000))
                .border(1.dp, Color(0xFFFF3B45), RoundedCornerShape(4.dp))
                .padding(horizontal = 8.dp, vertical = 2.dp)
        ) {
            Text(
                text = "STREAM ALIGNED: [AA · AA · AA] +350 PTS",
                style = MaterialTheme.typography.labelSmall.copy(
                    fontFamily = OrbitronFontFamily,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFFFF3B45),
                    fontSize = 9.sp
                )
            )
        }
    }
}

/**
 * 7. TACTICAL GRID (HAZARD RECON & CLUE EXTRACTION) ANIMATED SIMULATION
 */
@Composable
fun AnimatedTacticalGridCanvas() {
    val infiniteTransition = rememberInfiniteTransition(label = "grid_anim")
    val probeAnim by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(2600, easing = FastOutSlowInEasing), RepeatMode.Restart),
        label = "probeSweep"
    )

    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val gridCols = 5
            val gridRows = 3
            val cellW = size.width / gridCols
            val cellH = size.height / gridRows

            for (r in 0 until gridRows) {
                for (c in 0 until gridCols) {
                    val isClueCell = (r == 1 && c == 2)
                    val isHazardCell = (r == 1 && c == 4)

                    val cellColor = when {
                        isClueCell && probeAnim > 0.4f -> Color(0xFF00E5FF).copy(alpha = 0.25f)
                        isHazardCell -> Color(0xFFFF3B45).copy(alpha = 0.25f)
                        else -> Color(0xFF1E1E1E)
                    }

                    drawRoundRect(
                        color = cellColor,
                        topLeft = Offset(c * cellW + 4f, r * cellH + 4f),
                        size = Size(cellW - 8f, cellH - 8f),
                        cornerRadius = CornerRadius(6f, 6f)
                    )

                    drawRoundRect(
                        color = when {
                            isClueCell && probeAnim > 0.4f -> Color(0xFF00E5FF)
                            isHazardCell -> Color(0xFFFF3B45)
                            else -> Color(0xFF3B0A16)
                        },
                        topLeft = Offset(c * cellW + 4f, r * cellH + 4f),
                        size = Size(cellW - 8f, cellH - 8f),
                        cornerRadius = CornerRadius(6f, 6f),
                        style = Stroke(width = 1.2f)
                    )
                }
            }

            // Radar scanning circle from (0,0) towards (2,1)
            val radarCenter = Offset(
                size.width * (0.2f + probeAnim * 0.3f),
                size.height * 0.5f
            )
            drawCircle(
                color = Color(0xFF00E5FF).copy(alpha = (1f - probeAnim) * 0.8f),
                radius = 45f * probeAnim,
                center = radarCenter,
                style = Stroke(width = 2f)
            )
        }

        // Overlay status indicators
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "OPERATIVE [PROBE]",
                style = MaterialTheme.typography.labelSmall.copy(
                    fontFamily = OrbitronFontFamily,
                    color = Color(0xFF00E5FF),
                    fontSize = 9.sp
                )
            )

            Text(
                text = if (probeAnim > 0.4f) "★ CLUE FOUND" else "SCANNING...",
                style = MaterialTheme.typography.labelSmall.copy(
                    fontFamily = OrbitronFontFamily,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF00E5FF),
                    fontSize = 9.sp
                )
            )

            Text(
                text = "⚠ HAZARD",
                style = MaterialTheme.typography.labelSmall.copy(
                    fontFamily = OrbitronFontFamily,
                    color = Color(0xFFFF3B45),
                    fontSize = 9.sp
                )
            )
        }
    }
}
