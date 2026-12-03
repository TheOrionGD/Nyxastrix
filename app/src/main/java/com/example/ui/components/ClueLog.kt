package com.example.ui.components

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.domain.model.ThreatLevel
import com.example.ui.theme.*
import com.example.ui.viewmodel.ClueCategory
import com.example.ui.viewmodel.GameStateViewModel
import com.example.ui.viewmodel.InvestigationClue

/**
 * ============================================================================
 * CLUE LOG COMPOSABLE
 *
 * Tracks and displays investigation clues discovered during tactical puzzles.
 * Updates in real-time as players interact with grid tiles, maneuver units,
 * hack data terminals, or trigger the 'Grid Scanner' tactical ability.
 * ============================================================================
 */

enum class ClueFilter(val label: String) {
    ALL("ALL"),
    KEY_EVIDENCE("KEY INTEL"),
    DECRYPTED("DECRYPTED"),
    PENDING("PENDING"),
    CIPHER("CIPHER"),
    MEMORY("MEMORY"),
    NETWORK("NETWORK")
}

@Composable
fun ClueLog(
    gameStateViewModel: GameStateViewModel,
    modifier: Modifier = Modifier,
    onClose: (() -> Unit)? = null
) {
    val state by gameStateViewModel.uiState.collectAsState()
    var selectedFilter by remember { mutableStateOf(ClueFilter.ALL) }
    var searchQuery by remember { mutableStateOf("") }

    val infiniteTransition = rememberInfiniteTransition(label = "clue_pulse")
    val livePulseAlpha by infiniteTransition.animateFloat(
        initialValue = 0.35f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(900, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "live_pulse"
    )

    val filteredClues = remember(state.clues, selectedFilter, searchQuery) {
        state.clues.filter { clue ->
            val matchesFilter = when (selectedFilter) {
                ClueFilter.ALL -> true
                ClueFilter.KEY_EVIDENCE -> clue.isKeyEvidence
                ClueFilter.DECRYPTED -> clue.isSolved
                ClueFilter.PENDING -> !clue.isSolved
                ClueFilter.CIPHER -> clue.category == ClueCategory.CIPHER_FRAGMENT
                ClueFilter.MEMORY -> clue.category == ClueCategory.MEMORY_LOG
                ClueFilter.NETWORK -> clue.category == ClueCategory.NETWORK_TRACE || clue.category == ClueCategory.NEURAL_SCHEMATIC
            }
            val matchesQuery = searchQuery.isBlank() ||
                    clue.title.contains(searchQuery, ignoreCase = true) ||
                    clue.description.contains(searchQuery, ignoreCase = true) ||
                    clue.forensicChecksum.contains(searchQuery, ignoreCase = true) ||
                    clue.nodeAddress.contains(searchQuery, ignoreCase = true)

            matchesFilter && matchesQuery
        }
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(ColorDeepPurpleVoid)
            .border(1.dp, ColorDeepPurpleBorder, RoundedCornerShape(12.dp))
            .padding(14.dp)
            .testTag("clue_log_panel")
    ) {
        // --- HEADER WITH LIVE TELEMETRY BADGE ---
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // Live Pulse Dot
                Box(
                    modifier = Modifier
                        .size(10.dp)
                        .clip(CircleShape)
                        .background(ColorNeonCyanBright)
                        .border(
                            1.dp,
                            ColorNeonCyan.copy(alpha = livePulseAlpha),
                            CircleShape
                        )
                )

                Column {
                    Text(
                        text = "INVESTIGATION CLUE LOG",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontFamily = OrbitronFontFamily,
                            fontWeight = FontWeight.Bold,
                            color = ColorNeonCyanBright,
                            letterSpacing = 1.sp
                        )
                    )
                    Text(
                        text = "REAL-TIME MATRIX TELEMETRY // OP: ${state.operationCallsign}",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = ShareTechMonoFontFamily,
                            color = ColorTextSecondary,
                            fontSize = 10.sp
                        )
                    )
                }
            }

            if (onClose != null) {
                IconButton(
                    onClick = onClose,
                    modifier = Modifier.size(28.dp)
                ) {
                    Text(
                        text = "✕",
                        style = MaterialTheme.typography.titleSmall.copy(color = ColorTextSecondary)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // --- PROGRESS SUMMARY METRICS ---
        Surface(
            modifier = Modifier.fillMaxWidth(),
            color = ColorDeepPurpleElevated,
            shape = RoundedCornerShape(8.dp),
            border = androidx.compose.foundation.BorderStroke(1.dp, ColorDeepPurpleBorder)
        ) {
            Column(modifier = Modifier.padding(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "INTELLIGENCE DECRYPTION STATUS",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = ShareTechMonoFontFamily,
                            color = ColorNeonCyan,
                            fontWeight = FontWeight.Bold
                        )
                    )
                    Text(
                        text = "${state.solvedCluesCount}/${state.totalCluesCount} SOLVED",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = OrbitronFontFamily,
                            fontWeight = FontWeight.Bold,
                            color = if (state.solvedCluesCount == state.totalCluesCount) ColorNeonAcidGreen else ColorNeonCyanBright
                        )
                    )
                }

                Spacer(modifier = Modifier.height(6.dp))

                // Progress Bar
                LinearProgressIndicator(
                    progress = {
                        if (state.totalCluesCount > 0) state.solvedCluesCount.toFloat() / state.totalCluesCount.toFloat() else 0f
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                        .clip(RoundedCornerShape(3.dp)),
                    color = ColorNeonCyan,
                    trackColor = ColorDeepPurpleContainer
                )

                Spacer(modifier = Modifier.height(8.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "DISCOVERED: ${state.discoveredCluesCount}/${state.totalCluesCount}",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = ShareTechMonoFontFamily,
                            color = ColorTextSecondary,
                            fontSize = 10.sp
                        )
                    )
                    Text(
                        text = "KEY INTEL: ${state.clues.count { it.isKeyEvidence && it.isSolved }}/${state.clues.count { it.isKeyEvidence }}",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = ShareTechMonoFontFamily,
                            color = ColorWarningOrange,
                            fontSize = 10.sp
                        )
                    )
                    Text(
                        text = "ACTIVE AP: ${state.actionPoints}",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = ShareTechMonoFontFamily,
                            color = ColorNeonAcidGreen,
                            fontSize = 10.sp
                        )
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // --- FILTER PILLS ROW ---
        LazyRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            items(ClueFilter.values()) { filter ->
                val isSelected = selectedFilter == filter
                Surface(
                    modifier = Modifier
                        .height(28.dp)
                        .clickable { selectedFilter = filter },
                    color = if (isSelected) ColorDeepPurpleContainer else ColorDeepPurpleDarkest,
                    shape = RoundedCornerShape(14.dp),
                    border = androidx.compose.foundation.BorderStroke(
                        1.dp,
                        if (isSelected) ColorNeonCyan else ColorDeepPurpleBorder
                    )
                ) {
                    Box(
                        modifier = Modifier.padding(horizontal = 10.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = filter.label,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                color = if (isSelected) ColorNeonCyanBright else ColorTextSecondary,
                                fontSize = 10.sp
                            )
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // --- CLUES LIST ---
        if (filteredClues.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(120.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "NO CLUES FOUND MATCHING CURRENT FILTER",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontFamily = ShareTechMonoFontFamily,
                        color = ColorTextMuted
                    )
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f, fill = false),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(filteredClues, key = { it.id }) { clue ->
                    ClueCard(
                        clue = clue,
                        canDecrypt = state.actionPoints >= 1 && !clue.isSolved && state.currentPhase == com.example.ui.viewmodel.TurnPhase.PLAYER_TURN,
                        onDecrypt = { gameStateViewModel.solveClue(clue.id) },
                        onToggleKey = { gameStateViewModel.toggleKeyEvidence(clue.id, !clue.isKeyEvidence) }
                    )
                }
            }
        }
    }
}

/**
 * Individual Investigation Clue Item Card
 */
@Composable
fun ClueCard(
    clue: InvestigationClue,
    canDecrypt: Boolean,
    onDecrypt: () -> Unit,
    onToggleKey: () -> Unit,
    modifier: Modifier = Modifier
) {
    val categoryColor = when (clue.category) {
        ClueCategory.CIPHER_FRAGMENT -> ColorNeonCyan
        ClueCategory.MEMORY_LOG -> ColorPurpleBright
        ClueCategory.NETWORK_TRACE -> ColorWarningOrange
        ClueCategory.NEURAL_SCHEMATIC -> ColorNeonAcidGreen
        ClueCategory.ROOT_SIGNATURE -> ColorCyberDanger
    }

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .testTag("clue_card_${clue.id}"),
        color = if (clue.isSolved) Color(0xFF130D2A) else ColorDeepPurpleElevated,
        shape = RoundedCornerShape(8.dp),
        border = androidx.compose.foundation.BorderStroke(
            1.dp,
            if (clue.isSolved) ColorNeonCyan.copy(alpha = 0.5f) else ColorDeepPurpleBorder
        )
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            // Top Row: Category & Status Badges
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    // Category Badge
                    Surface(
                        color = categoryColor.copy(alpha = 0.15f),
                        shape = RoundedCornerShape(4.dp),
                        border = androidx.compose.foundation.BorderStroke(1.dp, categoryColor.copy(alpha = 0.5f))
                    ) {
                        Text(
                            text = clue.category.name.replace('_', ' '),
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = categoryColor,
                                fontWeight = FontWeight.Bold,
                                fontSize = 9.sp
                            ),
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }

                    // Sector / Node Address
                    Text(
                        text = "ADDR: ${clue.nodeAddress}" + (clue.discoveredSector?.let { " [${('A' + it.x)}${it.y + 1}]" } ?: ""),
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = ShareTechMonoFontFamily,
                            color = ColorTextSecondary,
                            fontSize = 9.sp
                        )
                    )
                }

                // Solved status or Key Evidence star
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    if (clue.isKeyEvidence) {
                        Surface(
                            color = ColorWarningOrange.copy(alpha = 0.15f),
                            shape = RoundedCornerShape(4.dp)
                        ) {
                            Text(
                                text = "★ KEY",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    color = ColorWarningOrange,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 9.sp
                                ),
                                modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp)
                            )
                        }
                    }

                    Surface(
                        color = if (clue.isSolved) ColorNeonAcidGreen.copy(alpha = 0.15f) else Color(0xFF352010),
                        shape = RoundedCornerShape(4.dp),
                        border = androidx.compose.foundation.BorderStroke(
                            1.dp,
                            if (clue.isSolved) ColorNeonAcidGreen.copy(alpha = 0.6f) else ColorWarningOrange.copy(alpha = 0.4f)
                        )
                    ) {
                        Text(
                            text = if (clue.isSolved) "DECRYPTED" else "ENCRYPTED",
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = if (clue.isSolved) ColorNeonAcidGreen else ColorWarningOrange,
                                fontWeight = FontWeight.Bold,
                                fontSize = 9.sp
                            ),
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            // Title
            Text(
                text = clue.title,
                style = MaterialTheme.typography.titleSmall.copy(
                    fontFamily = OrbitronFontFamily,
                    fontWeight = FontWeight.Bold,
                    color = if (clue.isSolved) ColorNeonCyanBright else ColorTextPrimary
                )
            )

            // Description
            Text(
                text = if (clue.isDiscovered) clue.description else "Intel locked. Perform grid tile maneuver or Grid Scanner to decrypt.",
                style = MaterialTheme.typography.bodySmall.copy(
                    color = ColorTextSecondary,
                    fontSize = 11.sp
                ),
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )

            // Forensic Checksum
            if (clue.forensicChecksum.isNotEmpty()) {
                Text(
                    text = "CHECKSUM: ${clue.forensicChecksum}",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontFamily = ShareTechMonoFontFamily,
                        color = ColorTextMuted,
                        fontSize = 9.sp
                    ),
                    modifier = Modifier.padding(top = 2.dp)
                )
            }

            // Unlocked Insight
            if (clue.isSolved && clue.unlockedInsight.isNotEmpty()) {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 6.dp),
                    color = ColorDeepPurpleContainer.copy(alpha = 0.5f),
                    shape = RoundedCornerShape(4.dp),
                    border = androidx.compose.foundation.BorderStroke(0.5.dp, ColorNeonCyan.copy(alpha = 0.3f))
                ) {
                    Text(
                        text = "INSIGHT: ${clue.unlockedInsight}",
                        style = MaterialTheme.typography.bodySmall.copy(
                            color = ColorNeonCyanBright,
                            fontFamily = ShareTechMonoFontFamily,
                            fontSize = 10.sp
                        ),
                        modifier = Modifier.padding(6.dp)
                    )
                }
            }

            // Action Buttons
            if (!clue.isSolved) {
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Button(
                        onClick = onDecrypt,
                        enabled = canDecrypt,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = ColorDeepPurpleContainer,
                            contentColor = ColorNeonCyan,
                            disabledContainerColor = ColorDeepPurpleDarkest,
                            disabledContentColor = ColorTextMuted
                        ),
                        shape = RoundedCornerShape(4.dp),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                        modifier = Modifier.height(28.dp)
                    ) {
                        Text(
                            text = "DECRYPT SUBROUTINE (1 AP)",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.Bold,
                                fontSize = 10.sp
                            )
                        )
                    }
                }
            }
        }
    }
}
