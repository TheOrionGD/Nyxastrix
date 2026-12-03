package com.example.ui.components

import androidx.compose.animation.*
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.*
import com.example.ui.viewmodel.*

/**
 * TacticalPuzzleHud
 *
 * Renders the tactical HUD for puzzle operations:
 * - Player Health & Shield integrity gauges
 * - Turn count, max turns, and action points
 * - Currently solved investigation clues list and detailed inspection
 * - Tactical action triggers (Probe, Decrypt, Shield, Overclock)
 * - Styled with neon cyans, deep purples, and glitch-inspired fonts.
 */
@Composable
fun TacticalPuzzleHud(
    gameStateViewModel: GameStateViewModel,
    modifier: Modifier = Modifier,
    onAdvanceTurn: (() -> Unit)? = null
) {
    val state by gameStateViewModel.uiState.collectAsState()
    var showCluesDialog by remember { mutableStateOf(false) }

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .testTag("tactical_puzzle_hud"),
        color = ColorDeepPurpleVoid.copy(alpha = 0.95f),
        border = androidx.compose.foundation.BorderStroke(1.dp, ColorDeepPurpleBorder)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 8.dp)
        ) {
            // TOP BAR: Player Health, Shield, Turn Counter & Solved Clues Chip
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // HEALTH & SHIELD GAUGES
                Column(modifier = Modifier.weight(1f)) {
                    // Health Bar
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth(0.92f)
                    ) {
                        Text(
                            text = "HP ${state.playerHealth}/${state.maxHealth}",
                            style = MaterialTheme.typography.labelMedium.copy(
                                color = if (state.playerHealth <= 25) ColorCyberDanger else ColorNeonCyanBright,
                                fontWeight = FontWeight.Bold
                            )
                        )
                        Text(
                            text = "SHIELD ${state.shieldIntegrity}/${state.maxShield}",
                            style = MaterialTheme.typography.labelSmall.copy(color = ColorPurpleBright)
                        )
                    }

                    Spacer(modifier = Modifier.height(3.dp))

                    // Dual Bar (Health + Shield)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth(0.92f)
                            .height(6.dp)
                            .clip(RoundedCornerShape(3.dp))
                            .background(ColorDeepPurpleContainer)
                    ) {
                        // Health segment
                        Box(
                            modifier = Modifier
                                .weight(state.healthPercentage.coerceAtLeast(0.01f))
                                .fillMaxHeight()
                                .background(
                                    if (state.playerHealth <= 25) ColorCyberDanger else ColorNeonCyan
                                )
                        )
                        // Missing health space
                        if (state.healthPercentage < 1f) {
                            Box(
                                modifier = Modifier
                                    .weight((1f - state.healthPercentage).coerceAtLeast(0.01f))
                                    .fillMaxHeight()
                                    .background(ColorDeepPurpleDarkest)
                            )
                        }
                    }
                }

                // TURN COUNT, PHASE & ACTION POINTS
                Column(
                    horizontalAlignment = Alignment.End,
                    modifier = Modifier.padding(start = 8.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        // Turn Timer Badge with Pause/Resume toggle
                        Surface(
                            color = if (state.isGamePaused) ColorWarningOrange.copy(alpha = 0.2f) else if (state.turnTimeRemainingSeconds <= 10) Color(0xFF4A0818) else ColorDeepPurpleElevated,
                            shape = RoundedCornerShape(4.dp),
                            border = androidx.compose.foundation.BorderStroke(
                                1.dp,
                                if (state.isGamePaused) ColorWarningOrange else if (state.turnTimeRemainingSeconds <= 10) ColorCyberDanger else ColorNeonCyan.copy(alpha = 0.4f)
                            ),
                            modifier = Modifier
                                .clickable {
                                    if (state.isGamePaused) gameStateViewModel.resumeGame() else gameStateViewModel.pauseGame()
                                }
                                .testTag("timer_pause_toggle_button")
                        ) {
                            Text(
                                text = if (state.isGamePaused) "⏸ PAUSED" else "⏱ ${state.turnTimeRemainingSeconds}s",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontFamily = ShareTechMonoFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    color = if (state.isGamePaused) ColorWarningOrange else if (state.turnTimeRemainingSeconds <= 10) ColorCyberDanger else ColorNeonCyanBright,
                                    fontSize = 10.sp
                                ),
                                modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp)
                            )
                        }

                        // Tactical Level & XP Badge
                        Surface(
                            color = ColorDeepPurpleElevated,
                            shape = RoundedCornerShape(4.dp),
                            border = androidx.compose.foundation.BorderStroke(1.dp, ColorPurpleBright.copy(alpha = 0.5f))
                        ) {
                            Text(
                                text = "LVL ${state.tacticalLevel} • ${state.tacticalXp} XP",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontFamily = ShareTechMonoFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    color = ColorPurpleBright,
                                    fontSize = 10.sp
                                ),
                                modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp)
                            )
                        }

                        Text(
                            text = "TURN ",
                            style = MaterialTheme.typography.labelSmall.copy(color = ColorTextSecondary)
                        )
                        Text(
                            text = "${state.turnCount}/${state.maxTurns}",
                            style = MaterialTheme.typography.titleMedium.copy(
                                color = if (state.turnsRemaining <= 3) ColorCyberDanger else ColorNeonCyanBright,
                                fontFamily = OrbitronFontFamily,
                                fontWeight = FontWeight.Bold
                            )
                        )
                    }

                    // Phase & Action Points Pips
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(top = 2.dp)
                    ) {
                        Text(
                            text = if (state.currentPhase == TurnPhase.PLAYER_TURN) "PLAYER" else "ENV",
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = if (state.currentPhase == TurnPhase.PLAYER_TURN) ColorNeonCyan else ColorCyberDanger,
                                fontSize = 8.sp,
                                fontWeight = FontWeight.Bold
                            )
                        )
                        Spacer(modifier = Modifier.width(2.dp))
                        Text(
                            text = "AP:",
                            style = MaterialTheme.typography.labelSmall.copy(color = ColorTextMuted, fontSize = 9.sp)
                        )
                        repeat(state.maxActionPoints) { index ->
                            val isActive = index < state.actionPoints
                            Box(
                                modifier = Modifier
                                    .size(8.dp)
                                    .clip(CircleShape)
                                    .background(if (isActive) ColorNeonAcidGreen else ColorDeepPurpleBorder)
                                    .border(0.5.dp, if (isActive) ColorNeonAcidGreen else ColorDeepPurpleHighlight, CircleShape)
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // SECOND ROW: SOLVED CLUES BADGE & TACTICAL ACTIONS ROW
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Interactive Solved Clues Chip
                Surface(
                    color = ColorDeepPurpleElevated,
                    shape = RoundedCornerShape(6.dp),
                    border = androidx.compose.foundation.BorderStroke(1.dp, ColorNeonCyan.copy(alpha = 0.4f)),
                    modifier = Modifier
                        .clickable { showCluesDialog = true }
                        .testTag("solved_clues_button")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(6.dp)
                                .clip(CircleShape)
                                .background(if (state.solvedCluesCount > 0) ColorNeonAcidGreen else ColorTextMuted)
                        )
                        Text(
                            text = "CLUES: ${state.solvedCluesCount}/${state.totalCluesCount} SOLVED",
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = ColorNeonCyanBright,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 0.5.sp
                            )
                        )
                        Text(
                            text = "▼",
                            style = MaterialTheme.typography.labelSmall.copy(color = ColorTextMuted, fontSize = 8.sp)
                        )
                    }
                }

                // Firewall indicator & Advance Turn Button
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = "FW: ${state.firewallIntegrity}%",
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = if (state.firewallIntegrity <= 30) ColorNeonAcidGreen else ColorWarningOrange
                        )
                    )

                    Button(
                        onClick = {
                            gameStateViewModel.switchTurn()
                            onAdvanceTurn?.invoke()
                        },
                        enabled = !state.isGameOver,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (state.currentPhase == TurnPhase.PLAYER_TURN) ColorDeepPurpleContainer else Color(0xFF3B1020),
                            contentColor = if (state.currentPhase == TurnPhase.PLAYER_TURN) ColorNeonCyan else ColorCyberDanger
                        ),
                        border = androidx.compose.foundation.BorderStroke(
                            1.dp,
                            if (state.currentPhase == TurnPhase.PLAYER_TURN) ColorNeonCyan.copy(alpha = 0.5f) else ColorCyberDanger.copy(alpha = 0.6f)
                        ),
                        shape = RoundedCornerShape(4.dp),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                        modifier = Modifier
                            .height(28.dp)
                            .testTag("advance_turn_button")
                    ) {
                        Text(
                            text = if (state.currentPhase == TurnPhase.PLAYER_TURN) "END TURN" else "ENV PHASE",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold)
                        )
                    }
                }
            }

            // INTERRUPTION RECOVERY & PAUSE BANNER
            if (state.isGamePaused) {
                Spacer(modifier = Modifier.height(4.dp))
                Surface(
                    color = ColorWarningOrange.copy(alpha = 0.15f),
                    shape = RoundedCornerShape(4.dp),
                    border = androidx.compose.foundation.BorderStroke(1.dp, ColorWarningOrange.copy(alpha = 0.6f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { gameStateViewModel.resumeGame() }
                        .testTag("resume_game_interruption_banner")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (state.wasInterruptedByBackground) "⚠ BACKGROUND INTERRUPTION // STATE PRESERVED" else "⏸ TACTICAL SIMULATION PAUSED",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontFamily = OrbitronFontFamily,
                                color = ColorWarningOrange,
                                fontWeight = FontWeight.Bold,
                                fontSize = 9.sp
                            )
                        )
                        Text(
                            text = "RESUME ▶",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontFamily = OrbitronFontFamily,
                                color = ColorNeonCyanBright,
                                fontWeight = FontWeight.Black,
                                fontSize = 9.sp
                            )
                        )
                    }
                }
            }

            // QUICK TACTICAL ACTION BAR
            Spacer(modifier = Modifier.height(6.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                TacticalActionButton(
                    title = "PROBE [1 AP]",
                    color = ColorNeonCyan,
                    enabled = state.actionPoints >= 1 && !state.isGameOver,
                    modifier = Modifier.weight(1f),
                    onClick = { gameStateViewModel.executeTacticalAction(TacticalActionType.PROBE_NODE) }
                )
                TacticalActionButton(
                    title = "DECRYPT [1 AP]",
                    color = ColorPurpleBright,
                    enabled = state.actionPoints >= 1 && state.solvedCluesCount < state.totalCluesCount && !state.isGameOver,
                    modifier = Modifier.weight(1f),
                    onClick = { gameStateViewModel.executeTacticalAction(TacticalActionType.DECRYPT_SUBROUTINE) }
                )
                TacticalActionButton(
                    title = "SHIELD [1 AP]",
                    color = ColorNeonAcidGreen,
                    enabled = state.actionPoints >= 1 && !state.isGameOver,
                    modifier = Modifier.weight(1f),
                    onClick = { gameStateViewModel.executeTacticalAction(TacticalActionType.REBOOT_FIREWALL) }
                )
            }

            // PLAYER SKILL SYSTEM ABILITIES (GRID SCANNER, SIGNAL JAMMER, NEURAL SURGE, FIREWALL SIPHON)
            if (state.tacticalSkills.isNotEmpty()) {
                Spacer(modifier = Modifier.height(4.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    state.tacticalSkills.forEach { skill ->
                        val isUsable = skill.isReady && state.actionPoints >= skill.apCost && state.currentPhase == TurnPhase.PLAYER_TURN && !state.isGameOver
                        val statusText = when {
                            !skill.isUnlocked -> "REQ ${skill.requiredXp}XP"
                            skill.currentCooldown > 0 -> "${skill.currentCooldown}T"
                            else -> "${skill.apCost}AP"
                        }
                        val buttonColor = when (skill.id) {
                            "grid_scanner" -> ColorNeonCyan
                            "signal_jammer" -> ColorPurpleBright
                            "neural_surge" -> ColorNeonAcidGreen
                            else -> ColorWarningOrange
                        }
                        OutlinedButton(
                            onClick = { gameStateViewModel.activateTacticalSkill(skill.id) },
                            enabled = isUsable,
                            shape = RoundedCornerShape(4.dp),
                            colors = ButtonDefaults.outlinedButtonColors(
                                contentColor = buttonColor,
                                disabledContentColor = ColorTextDisabled
                            ),
                            border = androidx.compose.foundation.BorderStroke(
                                1.dp,
                                if (isUsable) buttonColor.copy(alpha = 0.8f)
                                else if (skill.isUnlocked) ColorDeepPurpleHighlight
                                else ColorDeepPurpleBorder
                            ),
                            contentPadding = PaddingValues(horizontal = 4.dp, vertical = 2.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(26.dp)
                                .testTag("tactical_ability_${skill.id}")
                        ) {
                            Text(
                                text = "${skill.iconGlyph} ${skill.name.split(" ").first()} [$statusText]",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontSize = 7.5.sp,
                                    fontWeight = if (isUsable) FontWeight.Bold else FontWeight.Normal,
                                    letterSpacing = 0.1.sp
                                ),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }
    }

    // INVESTIGATION CLUES DETAIL MODAL (CLUE LOG)
    if (showCluesDialog) {
        AlertDialog(
            onDismissRequest = { showCluesDialog = false },
            containerColor = ColorDeepPurpleVoid,
            tonalElevation = 16.dp,
            modifier = Modifier
                .fillMaxWidth(0.96f)
                .clip(RoundedCornerShape(12.dp))
                .border(1.dp, ColorNeonCyan.copy(alpha = 0.6f), RoundedCornerShape(12.dp)),
            confirmButton = {},
            text = {
                ClueLog(
                    gameStateViewModel = gameStateViewModel,
                    onClose = { showCluesDialog = false },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        )
    }
}

@Composable
private fun TacticalActionButton(
    title: String,
    color: Color,
    enabled: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    OutlinedButton(
        onClick = onClick,
        enabled = enabled,
        shape = RoundedCornerShape(4.dp),
        colors = ButtonDefaults.outlinedButtonColors(
            contentColor = color,
            disabledContentColor = ColorTextDisabled
        ),
        border = androidx.compose.foundation.BorderStroke(
            1.dp,
            if (enabled) color.copy(alpha = 0.6f) else ColorDeepPurpleBorder
        ),
        contentPadding = PaddingValues(horizontal = 4.dp, vertical = 2.dp),
        modifier = modifier.height(26.dp)
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.labelSmall.copy(
                fontSize = 9.sp,
                fontWeight = FontWeight.SemiBold,
                letterSpacing = 0.2.sp
            ),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

/**
 * Dialog displaying currently solved and unsolved investigation clues.
 */
@Composable
fun InvestigationCluesDialog(
    clues: List<InvestigationClue>,
    onDismiss: () -> Unit,
    onSolveClue: (String) -> Unit,
    onToggleKey: (String, Boolean) -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = ColorDeepPurpleVoid,
        titleContentColor = ColorNeonCyan,
        shape = RoundedCornerShape(12.dp),
        title = {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "INVESTIGATION INTEL",
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontFamily = OrbitronFontFamily,
                        color = ColorNeonCyan,
                        fontWeight = FontWeight.Bold
                    )
                )
                Text(
                    text = "${clues.count { it.isSolved }}/${clues.size} DECRYPTED",
                    style = MaterialTheme.typography.labelSmall.copy(color = ColorNeonAcidGreen)
                )
            }
        },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = "Decipher forensic subroutines to reveal key mission evidence.",
                    style = MaterialTheme.typography.bodySmall.copy(color = ColorTextSecondary)
                )

                Spacer(modifier = Modifier.height(4.dp))

                clues.forEach { clue ->
                    Surface(
                        color = if (clue.isSolved) ColorDeepPurpleElevated else ColorDeepPurpleDarkest,
                        shape = RoundedCornerShape(8.dp),
                        border = androidx.compose.foundation.BorderStroke(
                            1.dp,
                            if (clue.isSolved) ColorNeonAcidGreen.copy(alpha = 0.5f) else ColorDeepPurpleBorder
                        ),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(10.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Text(
                                        text = if (clue.isSolved) "✓ SOLVED" else "⚿ LOCKED",
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            color = if (clue.isSolved) ColorNeonAcidGreen else ColorCyberDanger,
                                            fontWeight = FontWeight.Bold
                                        )
                                    )
                                    if (clue.isKeyEvidence) {
                                        Text(
                                            text = "[KEY EVIDENCE]",
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                color = ColorWarningOrange,
                                                fontSize = 9.sp
                                            )
                                        )
                                    }
                                }

                                Text(
                                    text = clue.nodeAddress,
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        color = ColorTextMuted,
                                        fontSize = 9.sp
                                    )
                                )
                            }

                            Spacer(modifier = Modifier.height(4.dp))

                            Text(
                                text = clue.title,
                                style = MaterialTheme.typography.titleSmall.copy(
                                    color = if (clue.isSolved) ColorTextPrimary else ColorTextSecondary,
                                    fontWeight = FontWeight.Bold
                                )
                            )

                            Text(
                                text = clue.description,
                                style = MaterialTheme.typography.bodySmall.copy(color = ColorTextMuted),
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )

                            if (clue.isSolved) {
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = "⚡ INSIGHT: ${clue.unlockedInsight}",
                                    style = MaterialTheme.typography.bodySmall.copy(
                                        color = ColorNeonCyanBright,
                                        fontWeight = FontWeight.Medium
                                    )
                                )
                                Text(
                                    text = "CHECKSUM: ${clue.forensicChecksum} (Turn ${clue.solvedAtTurn})",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        color = ColorTextMuted,
                                        fontSize = 8.sp
                                    )
                                )
                            } else {
                                Spacer(modifier = Modifier.height(6.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.End
                                ) {
                                    OutlinedButton(
                                        onClick = { onSolveClue(clue.id) },
                                        shape = RoundedCornerShape(4.dp),
                                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                                        modifier = Modifier.height(26.dp),
                                        border = androidx.compose.foundation.BorderStroke(1.dp, ColorNeonCyan)
                                    ) {
                                        Text(
                                            text = "DECRYPT CLUE",
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                color = ColorNeonCyan,
                                                fontSize = 9.sp
                                            )
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = onDismiss,
                colors = ButtonDefaults.textButtonColors(contentColor = ColorNeonCyan)
            ) {
                Text("CLOSE HUD", style = MaterialTheme.typography.labelMedium)
            }
        }
    )
}
