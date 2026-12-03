package com.example.ui.components

import androidx.compose.animation.*
import androidx.compose.animation.core.*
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
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.engine.*
import com.example.ui.theme.*
import com.example.ui.viewmodel.*

/**
 * ============================================================================
 * RESPONSIVE TACTICAL INVESTIGATION GRID
 *
 * Visualizes the responsive matrix board driven by TacticalGridPuzzleEngine:
 * - StateFlow-driven cell states (FOG, SCANNED, PROBED, SOLVED, HAZARD)
 * - Proximity signal radar tracking hidden investigation clues
 * - Player maneuver and investigative actions (Probe, Forensics, Sweep, Disarm)
 * - Earthy Green system palette: Charcoal Blue, Dark Slate, Deep Teal, Muted Teal, Ash Grey
 * ============================================================================
 */
@Composable
fun TacticalGrid(
    gameStateViewModel: GameStateViewModel,
    modifier: Modifier = Modifier,
    onCellClicked: ((GridPosition) -> Unit)? = null
) {
    val state by gameStateViewModel.uiState.collectAsState()
    val engineState by gameStateViewModel.gridEngineState.collectAsState()
    val isPlayerTurn = state.currentPhase == TurnPhase.PLAYER_TURN

    // Animated glow pulse for selected unit & active grid scanlines
    val infiniteTransition = rememberInfiniteTransition(label = "grid_pulse")
    val pulseAlpha by infiniteTransition.animateFloat(
        initialValue = 0.35f,
        targetValue = 0.95f,
        animationSpec = infiniteRepeatable(
            animation = tween(1200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse_alpha"
    )

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(ColorDeepPurpleDarkest)
            .border(1.dp, ColorDeepPurpleBorder, RoundedCornerShape(12.dp))
            .padding(12.dp)
            .testTag("tactical_grid"),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // --- GRID HEADER & TURN PHASE TELEMETRY ---
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // Status Pip
                Box(
                    modifier = Modifier
                        .size(10.dp)
                        .clip(CircleShape)
                        .background(if (isPlayerTurn) ColorNeonCyan else ColorCyberDanger)
                        .border(
                            1.dp,
                            if (isPlayerTurn) ColorNeonCyanBright.copy(alpha = pulseAlpha) else ColorCyberDanger,
                            CircleShape
                        )
                )

                Text(
                    text = if (isPlayerTurn) "PHASE: PLAYER TACTICAL" else "PHASE: ADVERSARY / ENVIRONMENT",
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontFamily = OrbitronFontFamily,
                        fontWeight = FontWeight.Bold,
                        color = if (isPlayerTurn) ColorNeonCyan else ColorCyberDanger,
                        letterSpacing = 0.8.sp
                    )
                )
            }

            // Turn Countdown Clock
            Surface(
                color = if (state.turnTimeRemainingSeconds <= 10) Color(0xFF4A0818) else ColorDeepPurpleElevated,
                shape = RoundedCornerShape(6.dp),
                border = androidx.compose.foundation.BorderStroke(
                    1.dp,
                    if (state.turnTimeRemainingSeconds <= 10) ColorCyberDanger.copy(alpha = pulseAlpha) else ColorNeonCyan.copy(alpha = 0.4f)
                )
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = "⏱",
                        fontSize = 11.sp,
                        color = if (state.turnTimeRemainingSeconds <= 10) ColorCyberDanger else ColorNeonCyan
                    )
                    Text(
                        text = "${state.turnTimeRemainingSeconds}s",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = ShareTechMonoFontFamily,
                            fontWeight = FontWeight.Bold,
                            color = if (state.turnTimeRemainingSeconds <= 10) ColorCyberDanger else ColorNeonCyanBright,
                            fontSize = 11.sp
                        )
                    )
                }
            }
        }

        // Active Environmental Warning Banner if active
        if (!isPlayerTurn || state.activeEnvironmentalChallenge.isNotEmpty()) {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 8.dp),
                color = if (!isPlayerTurn) Color(0xFF2A1028) else ColorDeepPurpleElevated,
                shape = RoundedCornerShape(6.dp),
                border = androidx.compose.foundation.BorderStroke(
                    1.dp,
                    if (!isPlayerTurn) ColorCyberDanger.copy(alpha = 0.6f) else ColorWarningOrange.copy(alpha = 0.4f)
                )
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 10.dp, vertical = 5.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = if (!isPlayerTurn) "⚠ ADVERSARY TURN ACTIVE" else "⚡ ENV: ${state.activeEnvironmentalChallenge}",
                        style = MaterialTheme.typography.bodySmall.copy(
                            color = if (!isPlayerTurn) ColorCyberDanger else ColorWarningOrange,
                            fontWeight = FontWeight.SemiBold,
                            fontFamily = ShareTechMonoFontFamily
                        )
                    )

                    if (!isPlayerTurn) {
                        Button(
                            onClick = { gameStateViewModel.switchTurn(TurnPhase.PLAYER_TURN) },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = ColorDeepPurpleContainer,
                                contentColor = ColorNeonCyan
                            ),
                            shape = RoundedCornerShape(4.dp),
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                            modifier = Modifier.height(24.dp)
                        ) {
                            Text(
                                "PASS TO PLAYER",
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp)
                            )
                        }
                    }
                }
            }
        }

        // --- 2D MATRIX BOARD ---
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(1f)
                .clip(RoundedCornerShape(8.dp))
                .background(ColorDeepPurpleVoid)
                .border(1.dp, ColorDeepPurpleBorder, RoundedCornerShape(8.dp))
                .padding(8.dp)
        ) {
            val gridWidth = state.gridWidth
            val gridHeight = state.gridHeight
            val cellSize = maxWidth / gridWidth

            Column(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.SpaceEvenly
            ) {
                for (y in 0 until gridHeight) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        for (x in 0 until gridWidth) {
                            val pos = GridPosition(x, y)
                            val isSelected = state.selectedCell == pos
                            val unitHere = state.playerUnits.firstOrNull { it.position == pos }
                            val puzzleElementHere = state.puzzleElements.firstOrNull { it.position == pos }
                            val hazardHere = state.activeHazards.firstOrNull { it.position == pos }

                            // Check if cell is an accessible move target for the currently selected unit
                            val selectedUnit = state.selectedUnit
                            val isMoveTarget = selectedUnit != null &&
                                    selectedUnit.position != pos &&
                                    (Math.abs(selectedUnit.position.x - x) + Math.abs(selectedUnit.position.y - y) == 1) &&
                                    puzzleElementHere?.type != PuzzleElementType.FIREWALL_BARRIER

                            val engineCell = engineState.getCell(pos)

                            TacticalGridCell(
                                position = pos,
                                unit = unitHere,
                                puzzleElement = puzzleElementHere,
                                hazard = hazardHere,
                                engineCell = engineCell,
                                isSelected = isSelected,
                                isMoveTarget = isMoveTarget,
                                pulseAlpha = pulseAlpha,
                                modifier = Modifier
                                    .size(cellSize - 4.dp)
                                    .testTag("tactical_cell_${x}_${y}"),
                                onClick = {
                                    gameStateViewModel.selectCell(pos)
                                    onCellClicked?.invoke(pos)

                                    if (unitHere != null) {
                                        gameStateViewModel.selectUnit(unitHere.id)
                                    } else if (isMoveTarget && selectedUnit != null) {
                                        gameStateViewModel.moveSelectedUnit(pos)
                                    } else if (puzzleElementHere != null) {
                                        // If adjacent to a unit or tapped, allow interaction
                                        gameStateViewModel.interactWithElement(puzzleElementHere.id)
                                    }
                                }
                            )
                        }
                    }
                }
            }

            // Low health ambient glitch scanlines across grid
            if (state.playerHealth <= 30 && state.isAlive) {
                GlitchOverlay(
                    isLowHealth = true,
                    healthPercentage = state.healthPercentage,
                    modifier = Modifier.fillMaxSize()
                )
            }
        }

        // --- SELECTED ENTITY INSPECTOR & COMMAND BAR ---
        Spacer(modifier = Modifier.height(10.dp))
        TacticalInspectorPanel(
            state = state,
            engineState = engineState,
            gameStateViewModel = gameStateViewModel
        )

        // --- PLAYER TACTICAL ABILITIES & XP PROGRESSION PANEL ---
        Spacer(modifier = Modifier.height(8.dp))
        TacticalSkillsPanel(
            state = state,
            gameStateViewModel = gameStateViewModel
        )
    }
}

/**
 * Tactical Skills & Experience Progression Bar
 */
@Composable
private fun TacticalSkillsPanel(
    state: TacticalPuzzleUiState,
    gameStateViewModel: GameStateViewModel
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("tactical_skills_panel"),
        color = ColorDeepPurpleElevated,
        shape = RoundedCornerShape(8.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, ColorDeepPurpleBorder)
    ) {
        Column(modifier = Modifier.padding(10.dp)) {
            // Header: Level & Experience
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Surface(
                        color = ColorNeonCyan.copy(alpha = 0.2f),
                        shape = RoundedCornerShape(4.dp),
                        border = androidx.compose.foundation.BorderStroke(1.dp, ColorNeonCyan.copy(alpha = 0.6f))
                    ) {
                        Text(
                            text = "LVL ${state.tacticalLevel}",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontFamily = OrbitronFontFamily,
                                fontWeight = FontWeight.Bold,
                                color = ColorNeonCyanBright,
                                fontSize = 10.sp
                            ),
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }

                    Text(
                        text = "TACTICAL RIG ABILITIES",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = OrbitronFontFamily,
                            fontWeight = FontWeight.Bold,
                            color = ColorTextPrimary,
                            letterSpacing = 0.8.sp
                        )
                    )
                }

                Text(
                    text = "${state.tacticalXp} / ${state.xpForNextLevel} XP",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontFamily = ShareTechMonoFontFamily,
                        color = ColorNeonAcidGreen,
                        fontWeight = FontWeight.Bold
                    )
                )
            }

            Spacer(modifier = Modifier.height(6.dp))

            // XP Progress Bar
            LinearProgressIndicator(
                progress = { state.levelProgressRatio },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(4.dp)
                    .clip(RoundedCornerShape(2.dp)),
                color = ColorNeonAcidGreen,
                trackColor = ColorDeepPurpleContainer
            )

            Spacer(modifier = Modifier.height(8.dp))

            // Tactical Skill Ability Buttons
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                state.tacticalSkills.forEach { skill ->
                    val canAffordAp = state.actionPoints >= skill.apCost
                    val isPlayerTurn = state.currentPhase == TurnPhase.PLAYER_TURN
                    val isUsable = skill.isReady && canAffordAp && isPlayerTurn && !state.isGameOver
                    val canUnlock = !skill.isUnlocked && state.tacticalXp >= skill.requiredXp

                    Surface(
                        modifier = Modifier
                            .weight(1f)
                            .testTag("skill_btn_${skill.id}")
                            .clickable(enabled = isUsable || canUnlock) {
                                if (!skill.isUnlocked && canUnlock) {
                                    gameStateViewModel.unlockTacticalSkill(skill.id)
                                } else if (isUsable) {
                                    gameStateViewModel.activateTacticalSkill(skill.id)
                                }
                            },
                        color = when {
                            !skill.isUnlocked -> if (canUnlock) Color(0xFF281E40) else ColorDeepPurpleDarkest
                            skill.currentCooldown > 0 -> Color(0xFF1E1428)
                            isUsable -> ColorDeepPurpleContainer
                            else -> ColorDeepPurpleElevated
                        },
                        shape = RoundedCornerShape(6.dp),
                        border = androidx.compose.foundation.BorderStroke(
                            1.dp,
                            when {
                                !skill.isUnlocked -> if (canUnlock) ColorWarningOrange else ColorDeepPurpleBorder
                                skill.currentCooldown > 0 -> ColorTextMuted.copy(alpha = 0.3f)
                                isUsable -> ColorNeonCyan.copy(alpha = 0.8f)
                                else -> ColorDeepPurpleBorder
                            }
                        )
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 4.dp, vertical = 6.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Text(
                                text = skill.iconGlyph,
                                fontSize = 14.sp,
                                color = when {
                                    !skill.isUnlocked -> if (canUnlock) ColorWarningOrange else ColorTextMuted
                                    skill.currentCooldown > 0 -> ColorTextMuted
                                    else -> ColorNeonCyanBright
                                }
                            )

                            Spacer(modifier = Modifier.height(2.dp))

                            Text(
                                text = skill.name,
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 8.sp,
                                    color = when {
                                        !skill.isUnlocked -> if (canUnlock) ColorWarningOrange else ColorTextMuted
                                        skill.currentCooldown > 0 -> ColorTextMuted
                                        else -> ColorTextPrimary
                                    },
                                    textAlign = TextAlign.Center
                                ),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )

                            Text(
                                text = when {
                                    !skill.isUnlocked -> if (canUnlock) "UNLOCK" else "${skill.requiredXp} XP"
                                    skill.currentCooldown > 0 -> "CD: ${skill.currentCooldown}"
                                    else -> "${skill.apCost} AP"
                                },
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontSize = 7.sp,
                                    fontFamily = ShareTechMonoFontFamily,
                                    color = when {
                                        !skill.isUnlocked -> if (canUnlock) ColorWarningOrange else ColorTextMuted
                                        skill.currentCooldown > 0 -> ColorCyberDanger
                                        else -> ColorNeonAcidGreen
                                    }
                                )
                            )
                        }
                    }
                }
            }
        }
    }
}

/**
 * Individual Tactical Grid Cell
 * Supports real-time state flow tracking from TacticalGridPuzzleEngine.
 */
@Composable
private fun TacticalGridCell(
    position: GridPosition,
    unit: TacticalUnit?,
    puzzleElement: TacticalPuzzleElement?,
    hazard: GridHazard?,
    engineCell: TacticalCellState? = null,
    isSelected: Boolean,
    isMoveTarget: Boolean,
    pulseAlpha: Float,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val colLabel = ('A' + position.x).toString()
    val rowLabel = (position.y + 1).toString()
    val coordText = "$colLabel$rowLabel"

    val isSolved = engineCell?.isSolved == true || puzzleElement?.isSolved == true
    val hasHazard = engineCell?.hasActiveHazard == true || hazard != null
    val isScanned = engineCell?.status == CellDiscoveryStatus.SCANNED
    val isProbed = engineCell?.status == CellDiscoveryStatus.PROBED

    val cellBorderColor = when {
        isSelected -> ColorCyberTeal
        isMoveTarget -> ColorNeonGreen.copy(alpha = pulseAlpha)
        hasHazard -> ColorCrimsonRed.copy(alpha = 0.9f)
        isSolved -> ColorCyberTeal
        isScanned -> ColorDarkSlateBorderHighlight
        unit != null -> ColorCyberTeal
        else -> ColorDarkSlateBorder
    }

    val cellBackground = when {
        isSelected -> ColorDarkSlateElevated
        isMoveTarget -> ColorDarkSlateElevated
        hasHazard -> ColorCrimsonRedContainer
        isSolved -> ColorCyberTealContainer
        isScanned -> ColorDarkSlate
        unit != null -> ColorDarkSlateElevated
        else -> ColorVoidBlack
    }

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(6.dp))
            .background(cellBackground)
            .border(
                width = if (isSelected || isMoveTarget) 1.5.dp else 1.dp,
                color = cellBorderColor,
                shape = RoundedCornerShape(6.dp)
            )
            .clickable(onClick = onClick)
            .semantics {
                contentDescription = buildString {
                    append("Grid sector $coordText. ")
                    if (unit != null) append("Occupied by ${unit.name}. ")
                    if (isSolved) append("Clue authenticated and solved. ")
                    if (engineCell != null) append("Status: ${engineCell.status.name}. ")
                    if (hasHazard) append("Active hazard anomaly. ")
                }
            },
        contentAlignment = Alignment.Center
    ) {
        // Background Coordinate Label
        Text(
            text = coordText,
            style = MaterialTheme.typography.labelSmall.copy(
                fontSize = 8.sp,
                color = ColorAshGrey.copy(alpha = 0.5f),
                fontFamily = ShareTechMonoFontFamily
            ),
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(2.dp)
        )

        // Cell Center Content (Priority: Unit > Solved > Hazard > Probed > Scanned > Move Pip)
        when {
            unit != null -> {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = unit.unitType.iconGlyph,
                        fontSize = 17.sp,
                        color = if (unit.isSelected) ColorAshGrey else ColorMutedTeal
                    )
                    Text(
                        text = unit.name.take(4).uppercase(),
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontSize = 8.sp,
                            fontWeight = FontWeight.Bold,
                            color = ColorAshGrey
                        ),
                        maxLines = 1
                    )
                }
            }

            isSolved -> {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = "✓",
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Bold,
                        color = ColorAshGrey
                    )
                    Text(
                        text = "SOLVED",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontSize = 7.sp,
                            fontWeight = FontWeight.Bold,
                            color = ColorMutedTeal
                        ),
                        maxLines = 1
                    )
                }
            }

            hasHazard -> {
                val hGlyph = engineCell?.hazardType?.glyph ?: hazard?.hazardType?.glyph ?: "☣"
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = hGlyph,
                        fontSize = 16.sp,
                        color = ColorCyberDanger
                    )
                    Text(
                        text = "HAZARD",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontSize = 6.sp,
                            color = ColorCyberDanger
                        )
                    )
                }
            }

            isProbed && engineCell != null -> {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = engineCell.type.glyph,
                        fontSize = 16.sp,
                        color = ColorMutedTeal
                    )
                    Text(
                        text = engineCell.type.displayName.take(4).uppercase(),
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontSize = 7.sp,
                            color = ColorAshGrey
                        ),
                        maxLines = 1
                    )
                }
            }

            puzzleElement != null -> {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = puzzleElement.type.iconGlyph,
                        fontSize = 16.sp,
                        color = ColorMutedTeal
                    )
                    Text(
                        text = puzzleElement.name.take(4).uppercase(),
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontSize = 7.sp,
                            color = ColorAshGrey
                        ),
                        maxLines = 1
                    )
                }
            }

            isScanned && engineCell != null -> {
                // Proximity Radar Feedback
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = "⎔",
                        fontSize = 15.sp,
                        color = ColorMutedTeal.copy(alpha = pulseAlpha)
                    )
                    Text(
                        text = "${(engineCell.signalProximity * 100).toInt()}%",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontSize = 7.sp,
                            fontFamily = ShareTechMonoFontFamily,
                            color = ColorMutedTeal
                        )
                    )
                }
            }

            isMoveTarget -> {
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .clip(CircleShape)
                        .background(ColorMutedTeal.copy(alpha = pulseAlpha))
                )
            }
        }
    }
}

/**
 * Inspector Panel showing details of selected cell, units, puzzle elements,
 * and StateFlow-driven investigation actions.
 */
@Composable
private fun TacticalInspectorPanel(
    state: TacticalPuzzleUiState,
    engineState: TacticalGridEngineState,
    gameStateViewModel: GameStateViewModel
) {
    val selectedPos = state.selectedCell
    val selectedUnit = state.selectedUnit
    val selectedPuzzle = state.puzzleElements.firstOrNull { it.position == selectedPos }
    val selectedHazard = state.activeHazards.firstOrNull { it.position == selectedPos }
    val engineCell = selectedPos?.let { engineState.getCell(it) }

    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = ColorDarkSlateGrey,
        shape = RoundedCornerShape(8.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, ColorDeepTeal)
    ) {
        Column(modifier = Modifier.padding(10.dp)) {
            if (selectedPos == null) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "SELECT SECTOR OR UNIT TO DEPLOY ORDERS",
                        style = MaterialTheme.typography.bodySmall.copy(
                            color = ColorAshGrey.copy(alpha = 0.8f),
                            fontFamily = ShareTechMonoFontFamily
                        )
                    )
                    Text(
                        text = "MATRIX: ${engineState.gridWidth}x${engineState.gridHeight}",
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = ColorMutedTeal,
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold
                        )
                    )
                }
            } else {
                val colLabel = ('A' + selectedPos.x).toString()
                val rowLabel = (selectedPos.y + 1).toString()

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "SECTOR [$colLabel$rowLabel]",
                            style = MaterialTheme.typography.titleSmall.copy(
                                fontFamily = OrbitronFontFamily,
                                fontWeight = FontWeight.Bold,
                                color = ColorAshGrey
                            )
                        )
                        Surface(
                            color = ColorDeepTeal,
                            shape = RoundedCornerShape(4.dp)
                        ) {
                            Text(
                                text = engineCell?.status?.name ?: "ANALYZING",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontSize = 8.sp,
                                    fontFamily = ShareTechMonoFontFamily,
                                    color = ColorAshGrey,
                                    fontWeight = FontWeight.Bold
                                ),
                                modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp)
                            )
                        }
                    }

                    // Deselect button
                    Text(
                        text = "[CLEAR]",
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = ColorAshGrey.copy(alpha = 0.7f),
                            fontSize = 9.sp
                        ),
                        modifier = Modifier.clickable {
                            gameStateViewModel.selectCell(null)
                            gameStateViewModel.selectUnit(null)
                        }
                    )
                }

                Spacer(modifier = Modifier.height(6.dp))

                // Real-time Proximity Radar Telemetry
                if (engineCell != null && engineCell.signalProximity > 0f) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "RADAR SIGNAL: ${(engineCell.signalProximity * 100).toInt()}%",
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = ColorMutedTeal,
                                fontFamily = ShareTechMonoFontFamily,
                                fontWeight = FontWeight.Bold
                            )
                        )
                        LinearProgressIndicator(
                            progress = { engineCell.signalProximity },
                            modifier = Modifier
                                .weight(1f)
                                .height(4.dp)
                                .clip(RoundedCornerShape(2.dp)),
                            color = ColorMutedTeal,
                            trackColor = ColorCharcoalBlue
                        )
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                }

                // Sector Investigation & Unit Details
                when {
                    selectedUnit != null && selectedUnit.position == selectedPos -> {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = "UNIT: ${selectedUnit.name} (${selectedUnit.unitType.displayName})",
                                    style = MaterialTheme.typography.bodySmall.copy(
                                        color = ColorAshGrey,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                )
                                Text(
                                    text = "HP: ${selectedUnit.health}/${selectedUnit.maxHealth} • Cost: ${selectedUnit.apCostToMove} AP",
                                    style = MaterialTheme.typography.labelSmall.copy(color = ColorAshGrey.copy(alpha = 0.7f))
                                )
                            }
                            Text(
                                text = "TAP ADJACENT CELL TO MOVE",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    color = ColorMutedTeal,
                                    fontSize = 9.sp
                                )
                            )
                        }
                    }

                    engineCell?.isSolved == true -> {
                        Surface(
                            color = ColorDeepTeal.copy(alpha = 0.6f),
                            shape = RoundedCornerShape(4.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(6.dp)) {
                                Text(
                                    text = "✓ INTEL SECURED: ${engineCell.clueTitle ?: "Evidence Authenticated"}",
                                    style = MaterialTheme.typography.bodySmall.copy(
                                        color = ColorAshGrey,
                                        fontWeight = FontWeight.Bold
                                    )
                                )
                                if (!engineCell.unlockedInsight.isNullOrEmpty()) {
                                    Text(
                                        text = engineCell.unlockedInsight,
                                        style = MaterialTheme.typography.labelSmall.copy(color = ColorAshGreyLight)
                                    )
                                }
                                Text(
                                    text = "CHECKSUM: ${engineCell.forensicChecksum ?: "0xVERIFIED"}",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontFamily = ShareTechMonoFontFamily,
                                        color = ColorMutedTeal,
                                        fontSize = 8.sp
                                    )
                                )
                            }
                        }
                    }

                    engineCell != null && engineCell.hasActiveHazard -> {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "⚠ ACTIVE HAZARD: ${engineCell.hazardType?.displayName} (-${engineCell.hazardDamage} HP)",
                                style = MaterialTheme.typography.bodySmall.copy(color = ColorCrimsonRed, fontWeight = FontWeight.Bold)
                            )
                            Button(
                                onClick = { gameStateViewModel.disarmGridHazard(selectedPos) },
                                enabled = state.actionPoints >= 1 && state.currentPhase == TurnPhase.PLAYER_TURN,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = ColorCrimsonRed,
                                    contentColor = Color.White
                                ),
                                shape = RoundedCornerShape(4.dp),
                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                                modifier = Modifier.height(26.dp)
                            ) {
                                Text("DISARM [1 AP]", style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp, fontWeight = FontWeight.Bold))
                            }
                        }
                    }

                    engineCell != null && engineCell.isClueCell && engineCell.status == CellDiscoveryStatus.PROBED -> {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "CLUE NODE: ${engineCell.clueTitle}",
                                    style = MaterialTheme.typography.bodySmall.copy(
                                        color = ColorOffWhite,
                                        fontWeight = FontWeight.Bold
                                    )
                                )
                                Text(
                                    text = "CATEGORY: ${engineCell.clueCategory?.name ?: "INTEL"}",
                                    style = MaterialTheme.typography.labelSmall.copy(color = ColorCyberTeal)
                                )
                            }
                            Button(
                                onClick = { gameStateViewModel.openForensicQuestion(selectedPos) },
                                enabled = state.actionPoints >= 1 && state.currentPhase == TurnPhase.PLAYER_TURN,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = ColorNeonGreen,
                                    contentColor = ColorVoidBlack
                                ),
                                shape = RoundedCornerShape(4.dp),
                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                                modifier = Modifier.height(26.dp)
                            ) {
                                Text("DECRYPT [1 AP]", style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp, fontWeight = FontWeight.Bold))
                            }
                        }
                    }

                    engineCell?.status == CellDiscoveryStatus.FOG_COVERED || engineCell?.status == CellDiscoveryStatus.SCANNED -> {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "UNPROBED SECTOR: Proximity telemetry active.",
                                style = MaterialTheme.typography.bodySmall.copy(color = ColorCoolGray)
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                Button(
                                    onClick = { gameStateViewModel.probeGridSector(selectedPos) },
                                    enabled = state.actionPoints >= 1 && state.currentPhase == TurnPhase.PLAYER_TURN,
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = ColorNeonGreen,
                                        contentColor = ColorVoidBlack
                                    ),
                                    shape = RoundedCornerShape(4.dp),
                                    contentPadding = PaddingValues(horizontal = 6.dp, vertical = 2.dp),
                                    modifier = Modifier.height(26.dp)
                                ) {
                                    Text("PROBE [1 AP]", style = MaterialTheme.typography.labelSmall.copy(fontSize = 8.5.sp, fontWeight = FontWeight.Bold))
                                }
                                Button(
                                    onClick = { gameStateViewModel.sweepGridRadar(selectedPos) },
                                    enabled = state.actionPoints >= 1 && state.currentPhase == TurnPhase.PLAYER_TURN,
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = ColorDarkSlateElevated,
                                        contentColor = ColorCyberTeal
                                    ),
                                    border = androidx.compose.foundation.BorderStroke(1.dp, ColorDarkSlateBorder),
                                    shape = RoundedCornerShape(4.dp),
                                    contentPadding = PaddingValues(horizontal = 6.dp, vertical = 2.dp),
                                    modifier = Modifier.height(26.dp)
                                ) {
                                    Text("SWEEP [1 AP]", style = MaterialTheme.typography.labelSmall.copy(fontSize = 8.5.sp))
                                }
                            }
                        }
                    }

                    selectedPuzzle != null -> {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "${selectedPuzzle.type.displayName}: ${selectedPuzzle.name}",
                                    style = MaterialTheme.typography.bodySmall.copy(
                                        color = ColorOffWhite,
                                        fontWeight = FontWeight.Bold
                                    )
                                )
                                Text(
                                    text = if (selectedPuzzle.isSolved) "STATUS: DECRYPTED" else selectedPuzzle.description,
                                    style = MaterialTheme.typography.labelSmall.copy(color = ColorCoolGray),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            if (!selectedPuzzle.isSolved) {
                                Button(
                                    onClick = { gameStateViewModel.interactWithElement(selectedPuzzle.id) },
                                    enabled = state.actionPoints >= 1 && state.currentPhase == TurnPhase.PLAYER_TURN,
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = ColorNeonGreen,
                                        contentColor = ColorVoidBlack
                                    ),
                                    shape = RoundedCornerShape(4.dp),
                                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                                    modifier = Modifier.height(26.dp)
                                ) {
                                    Text("HACK [1 AP]", style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp, fontWeight = FontWeight.Bold))
                                }
                            }
                        }
                    }

                    else -> {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "CLEAR SECTOR: No hostile ICE or anomalies.",
                                style = MaterialTheme.typography.bodySmall.copy(color = ColorCoolGray)
                            )
                            Button(
                                onClick = { gameStateViewModel.sweepGridRadar(selectedPos) },
                                enabled = state.actionPoints >= 1 && state.currentPhase == TurnPhase.PLAYER_TURN,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = ColorDarkSlateElevated,
                                    contentColor = ColorCyberTeal
                                ),
                                border = androidx.compose.foundation.BorderStroke(1.dp, ColorDarkSlateBorder),
                                shape = RoundedCornerShape(4.dp),
                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                                modifier = Modifier.height(26.dp)
                            ) {
                                Text("SWEEP [1 AP]", style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp))
                            }
                        }
                    }
                }
            }
        }

        // ====================================================================
        // FORENSIC INVESTIGATION QUESTION MODAL (Mapped from 100-Question Bank)
        // ====================================================================
        if (engineState.activeQuestion != null) {
            val activeQ = engineState.activeQuestion!!
            AlertDialog(
                onDismissRequest = { gameStateViewModel.dismissForensicQuestion() },
                containerColor = ColorDarkSlate,
                shape = RoundedCornerShape(12.dp),
                tonalElevation = 6.dp,
                modifier = Modifier.border(1.5.dp, ColorCyberTeal, RoundedCornerShape(12.dp)),
                title = {
                    Column {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "FORENSIC INTERROGATION",
                                style = MaterialTheme.typography.titleMedium.copy(
                                    color = ColorOffWhite,
                                    fontFamily = OrbitronFontFamily,
                                    fontWeight = FontWeight.Bold
                                )
                            )
                            Text(
                                text = activeQ.category,
                                style = MaterialTheme.typography.labelSmall.copy(
                                    color = ColorCyberTeal,
                                    fontFamily = ShareTechMonoFontFamily,
                                    fontWeight = FontWeight.Bold
                                )
                            )
                        }
                        Text(
                            text = activeQ.forensicChecksum,
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = ColorCoolGrayMuted,
                                fontSize = 9.sp,
                                fontFamily = ShareTechMonoFontFamily
                            )
                        )
                    }
                },
                text = {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = activeQ.question,
                            style = MaterialTheme.typography.bodyMedium.copy(
                                color = ColorOffWhite,
                                lineHeight = 18.sp
                            )
                        )

                        Text(
                            text = "SELECT MAPPED SOLUTION TO AUTHENTICATE CLUE [1 AP]:",
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = ColorCoolGray,
                                fontSize = 9.sp,
                                fontFamily = ShareTechMonoFontFamily
                            )
                        )

                        activeQ.options.forEachIndexed { optIndex, optionText ->
                            Button(
                                onClick = {
                                    gameStateViewModel.submitForensicAnswer(optIndex)
                                },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = ColorDarkSlateElevated,
                                    contentColor = ColorCoolGray
                                ),
                                border = androidx.compose.foundation.BorderStroke(1.dp, ColorDarkSlateBorder),
                                shape = RoundedCornerShape(6.dp),
                                modifier = Modifier.fillMaxWidth(),
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "${('A' + optIndex)}. ",
                                        style = MaterialTheme.typography.labelMedium.copy(
                                            color = ColorNeonGreen,
                                            fontFamily = ShareTechMonoFontFamily,
                                            fontWeight = FontWeight.Bold
                                        )
                                    )
                                    Text(
                                        text = optionText,
                                        style = MaterialTheme.typography.bodySmall.copy(
                                            color = ColorOffWhite
                                        ),
                                        maxLines = 2
                                    )
                                }
                            }
                        }
                    }
                },
                confirmButton = {
                    Button(
                        onClick = {
                            selectedPos?.let { pos -> gameStateViewModel.analyzeGridForensics(pos) }
                            gameStateViewModel.dismissForensicQuestion()
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = ColorNeonGreen,
                            contentColor = ColorVoidBlack
                        ),
                        shape = RoundedCornerShape(6.dp)
                    ) {
                        Text(
                            text = "DIRECT OVERRIDE [1 AP]",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold)
                        )
                    }
                },
                dismissButton = {
                    TextButton(
                        onClick = { gameStateViewModel.dismissForensicQuestion() }
                    ) {
                        Text(
                            text = "DISMISS",
                            style = MaterialTheme.typography.labelSmall.copy(color = ColorCoolGray)
                        )
                    }
                }
            )
        }
    }
}
