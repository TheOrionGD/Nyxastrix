package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.domain.model.PuzzleType
import com.example.domain.model.ThreatLevel
import com.example.ui.components.*
import com.example.ui.theme.*

@Composable
fun QuickOpsScreen(
    onLaunchOp: (type: PuzzleType, difficulty: ThreatLevel) -> Unit,
    onBack: () -> Unit
) {
    var selectedDifficulty by remember { mutableStateOf(ThreatLevel.NORMAL) }
    var activeTutorialMode by remember { mutableStateOf<com.example.ui.components.tutorial.TutorialGameMode?>(null) }
    val glass = LocalGlassColors.current

    val opsList = listOf(
        PuzzleType.SIGNAL_DECODE to "Isolate synthetic carrier harmonics and lock frequency.",
        PuzzleType.PACKET_ROUTE to "Route data packet through neural mesh avoiding compromised nodes.",
        PuzzleType.MEMORY_BREACH to "Memorize and reconstruct high-entropy volatile RAM keys.",
        PuzzleType.CIPHER_LAB to "Decrypt tactical adversary cipher intercepts.",
        PuzzleType.TERMINAL_CHALLENGE to "Execute command sequences inside simulated mainframe terminal.",
        PuzzleType.HACKING_TERMINAL to "Align grid-based data streams to solve encryption puzzles."
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Transparent)
    ) {
        NyxTopBar(
            title = "QUICK OPS",
            onBackClick = onBack
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp)
        ) {
            NyxHeaderTag(tag = "SELECT OPERATIONAL DIFFICULTY")
            Spacer(modifier = Modifier.height(8.dp))

            // DIFFICULTY PICKER
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                ThreatLevel.values().forEach { threat ->
                    val isSelected = selectedDifficulty == threat
                    val color = when (threat) {
                        ThreatLevel.EASY -> glass.secondaryAccent
                        ThreatLevel.NORMAL -> glass.primaryAccent
                        ThreatLevel.HARD -> glass.secondaryAccent
                        ThreatLevel.EXTREME -> glass.primaryAccent
                    }
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(8.dp))
                            .background(if (isSelected) color.copy(alpha = if (glass.isDark) 0.25f else 0.15f) else glass.surface)
                            .border(
                                1.5.dp,
                                if (isSelected) color else glass.border,
                                RoundedCornerShape(8.dp)
                            )
                            .clickable { selectedDifficulty = threat }
                            .padding(vertical = 10.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = threat.label,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontFamily = OrbitronFontFamily,
                                fontWeight = FontWeight.Bold,
                                color = if (isSelected) color else glass.textSecondary
                            )
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))
            NyxHeaderTag(tag = "AVAILABLE TACTICAL CHALLENGES")
            Spacer(modifier = Modifier.height(10.dp))

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                contentPadding = PaddingValues(bottom = 24.dp)
            ) {
                items(opsList) { (type, description) ->
                    val tutorialMode = when (type) {
                        PuzzleType.SIGNAL_DECODE -> com.example.ui.components.tutorial.TutorialGameMode.SIGNAL_DECODE
                        PuzzleType.PACKET_ROUTE -> com.example.ui.components.tutorial.TutorialGameMode.PACKET_ROUTE
                        PuzzleType.MEMORY_BREACH -> com.example.ui.components.tutorial.TutorialGameMode.MEMORY_BREACH
                        PuzzleType.CIPHER_LAB -> com.example.ui.components.tutorial.TutorialGameMode.CIPHER_LAB
                        PuzzleType.TERMINAL_CHALLENGE -> com.example.ui.components.tutorial.TutorialGameMode.TERMINAL_CHALLENGE
                        PuzzleType.HACKING_TERMINAL -> com.example.ui.components.tutorial.TutorialGameMode.HACKING_TERMINAL
                    }
                    QuickOpCard(
                        type = type,
                        description = description,
                        difficulty = selectedDifficulty,
                        onShowTutorial = { activeTutorialMode = tutorialMode },
                        onLaunch = { onLaunchOp(type, selectedDifficulty) }
                    )
                }
            }
        }

        // ANIMATED GAME TUTORIAL DIALOG
        activeTutorialMode?.let { mode ->
            com.example.ui.components.tutorial.AnimatedGameTutorialDialog(
                initialMode = mode,
                onDismiss = { activeTutorialMode = null },
                onLaunchGame = {
                    val pType = mode.puzzleType
                    if (pType != null) {
                        onLaunchOp(pType, selectedDifficulty)
                    }
                    activeTutorialMode = null
                }
            )
        }
    }
}

@Composable
fun QuickOpCard(
    type: PuzzleType,
    description: String,
    difficulty: ThreatLevel,
    onShowTutorial: () -> Unit,
    onLaunch: () -> Unit
) {
    val glass = LocalGlassColors.current
    NyxElevatedCard(
        borderColor = glass.border,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("quick_op_${type.name}")
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = type.displayName.uppercase(),
                style = MaterialTheme.typography.titleMedium.copy(
                    fontFamily = OrbitronFontFamily,
                    fontWeight = FontWeight.Bold,
                    color = glass.textPrimary
                )
            )
            ThreatBadge(threatLevel = difficulty)
        }

        Spacer(modifier = Modifier.height(6.dp))

        Text(
            text = description,
            style = MaterialTheme.typography.bodyMedium.copy(fontFamily = ShareTechMonoFontFamily, color = glass.textSecondary)
        )

        Spacer(modifier = Modifier.height(14.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "EST. DURATION: 45-60s",
                style = MaterialTheme.typography.labelSmall.copy(
                    fontFamily = ShareTechMonoFontFamily,
                    color = glass.textMuted
                ),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier
                    .weight(1f, fill = false)
                    .padding(end = 8.dp)
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                NyxButton(
                    text = "TUTORIAL",
                    onClick = onShowTutorial,
                    variant = NyxButtonVariant.GHOST
                )
                NyxButton(
                    text = "LAUNCH OP",
                    onClick = onLaunch,
                    variant = NyxButtonVariant.PRIMARY
                )
            }
        }
    }
}
