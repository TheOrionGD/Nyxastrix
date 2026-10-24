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
                        ThreatLevel.EASY -> NyxSuccess
                        ThreatLevel.NORMAL -> NyxPrimaryBright
                        ThreatLevel.HARD -> NyxWarning
                        ThreatLevel.EXTREME -> NyxDanger
                    }
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(8.dp))
                            .background(if (isSelected) color.copy(alpha = 0.2f) else NyxElevatedSurface)
                            .border(
                                1.5.dp,
                                if (isSelected) color else NyxBorder,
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
                                color = if (isSelected) color else ColorTextSecondary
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
                    QuickOpCard(
                        type = type,
                        description = description,
                        difficulty = selectedDifficulty,
                        onLaunch = { onLaunchOp(type, selectedDifficulty) }
                    )
                }
            }
        }
    }
}

@Composable
fun QuickOpCard(
    type: PuzzleType,
    description: String,
    difficulty: ThreatLevel,
    onLaunch: () -> Unit
) {
    NyxElevatedCard(
        borderColor = ColorDeepPurpleHighlight,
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
                    color = ColorTextPrimary
                )
            )
            ThreatBadge(threatLevel = difficulty)
        }

        Spacer(modifier = Modifier.height(6.dp))

        Text(
            text = description,
            style = MaterialTheme.typography.bodyMedium.copy(fontFamily = ShareTechMonoFontFamily, color = ColorTextSecondary)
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
                    color = ColorNeonCyanDim
                ),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier
                    .weight(1f, fill = false)
                    .padding(end = 8.dp)
            )
            NyxButton(
                text = "LAUNCH OP",
                onClick = onLaunch,
                variant = NyxButtonVariant.PRIMARY
            )
        }
    }
}
