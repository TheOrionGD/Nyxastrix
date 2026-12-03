package com.example.ui.screens.puzzle

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.domain.model.PuzzleType
import com.example.ui.components.*
import com.example.ui.theme.*
import com.example.ui.viewmodel.GameStateViewModel
import com.example.ui.viewmodel.PuzzleState
import com.example.ui.viewmodel.PuzzleViewModel
import kotlin.math.sin

@Composable
fun PuzzleScreen(
    viewModel: PuzzleViewModel,
    gameStateViewModel: GameStateViewModel = androidx.lifecycle.viewmodel.compose.viewModel(
        factory = GameStateViewModel.Factory(androidx.compose.ui.platform.LocalContext.current)
    ),
    onSuccess: (result: com.example.engine.ScoringEngine.ScoreBreakdown, xp: Int, credits: Int) -> Unit,
    onExit: () -> Unit
) {
    val puzzleState by viewModel.puzzleState.collectAsState()
    val puzzleType by viewModel.puzzleType.collectAsState()
    val timeRemaining by viewModel.timeRemaining.collectAsState()
    val mistakes by viewModel.mistakes.collectAsState()
    val hintsUsed by viewModel.hintsUsed.collectAsState()
    val hintText by viewModel.currentHintText.collectAsState()

    var showHintDialog by remember { mutableStateOf(false) }
    var showTutorialDialog by remember { mutableStateOf(false) }
    var previousMistakes by remember { mutableIntStateOf(mistakes) }
    var completedResult by remember { mutableStateOf<PuzzleState.Completed?>(null) }

    LaunchedEffect(mistakes) {
        if (mistakes > previousMistakes) {
            val delta = mistakes - previousMistakes
            gameStateViewModel.takeDamage(delta * 15, "Decryption Fault")
            previousMistakes = mistakes
        }
    }

    LaunchedEffect(puzzleState) {
        if (puzzleState is PuzzleState.Completed) {
            val state = puzzleState as PuzzleState.Completed
            // Mark tactical clue solved on puzzle success
            val unsolvedClue = gameStateViewModel.uiState.value.clues.firstOrNull { !it.isSolved }
            if (unsolvedClue != null) {
                gameStateViewModel.solveClue(unsolvedClue.id)
            }
            completedResult = state
        }
    }

    val tacticalUiState by gameStateViewModel.uiState.collectAsState()
    val isLowHealth = tacticalUiState.playerHealth <= 30 && tacticalUiState.isAlive

    Box(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Transparent)
                .statusBarsPadding()
                .navigationBarsPadding()
        ) {
            // TOP HUD: TIME, MISTAKES, HINTS, ABORT
        Surface(
            color = NyxSurface,
            modifier = Modifier.fillMaxWidth(),
            border = androidx.compose.foundation.BorderStroke(1.dp, NyxBorder)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                IconButton(
                    onClick = onExit,
                    modifier = Modifier.size(32.dp)
                ) {
                    Text(text = "✕", style = MaterialTheme.typography.titleMedium.copy(color = NyxTextSecondary))
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "TIME: ${timeRemaining}s",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontFamily = OrbitronFontFamily,
                            fontWeight = FontWeight.Bold,
                            color = if (timeRemaining <= 15) ColorCyberDanger else ColorWarningOrange
                        )
                    )
                    Spacer(modifier = Modifier.width(16.dp))
                    Text(
                        text = "FAULTS: $mistakes",
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontFamily = ShareTechMonoFontFamily,
                            fontWeight = FontWeight.Bold,
                            color = if (mistakes > 0) ColorCyberDanger else ColorTextSecondary
                        )
                    )
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = { showTutorialDialog = true },
                        modifier = Modifier.size(32.dp)
                    ) {
                        Text(
                            text = "?",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontFamily = OrbitronFontFamily,
                                fontWeight = FontWeight.Bold,
                                color = NyxPrimary
                            )
                        )
                    }
                    Spacer(modifier = Modifier.width(6.dp))
                    NyxButton(
                        text = "HINT ($hintsUsed/3)",
                        onClick = {
                            viewModel.requestHint()
                            showHintDialog = true
                        },
                        variant = NyxButtonVariant.GHOST,
                        enabled = hintsUsed < 3
                    )
                }
            }
        }

        // VIEW MODE SELECTOR (TERMINAL PUZZLE vs TACTICAL GRID vs CLUE LOG)
        var activeTab by remember { mutableIntStateOf(0) } // 0: Puzzle, 1: Tactical Grid, 2: Clue Log

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 3.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Surface(
                modifier = Modifier
                    .weight(1f)
                    .height(34.dp)
                    .clickable { activeTab = 0 },
                color = if (activeTab == 0) ColorDeepPurpleContainer else ColorDeepPurpleVoid,
                shape = RoundedCornerShape(6.dp),
                border = androidx.compose.foundation.BorderStroke(
                    1.dp,
                    if (activeTab == 0) ColorNeonCyan else ColorDeepPurpleBorder
                )
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(
                        text = "TERMINAL",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.Bold,
                            color = if (activeTab == 0) ColorNeonCyanBright else ColorTextSecondary
                        )
                    )
                }
            }

            Surface(
                modifier = Modifier
                    .weight(1.2f)
                    .height(34.dp)
                    .clickable { activeTab = 1 },
                color = if (activeTab == 1) ColorDeepPurpleContainer else ColorDeepPurpleVoid,
                shape = RoundedCornerShape(6.dp),
                border = androidx.compose.foundation.BorderStroke(
                    1.dp,
                    if (activeTab == 1) ColorNeonCyan else ColorDeepPurpleBorder
                )
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(
                        text = "TACTICAL GRID",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.Bold,
                            color = if (activeTab == 1) ColorNeonCyanBright else ColorTextSecondary
                        )
                    )
                }
            }

            Surface(
                modifier = Modifier
                    .weight(1.2f)
                    .height(34.dp)
                    .clickable { activeTab = 2 },
                color = if (activeTab == 2) ColorDeepPurpleContainer else ColorDeepPurpleVoid,
                shape = RoundedCornerShape(6.dp),
                border = androidx.compose.foundation.BorderStroke(
                    1.dp,
                    if (activeTab == 2) ColorNeonCyan else ColorDeepPurpleBorder
                )
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(
                        text = "CLUE LOG (${tacticalUiState.solvedCluesCount}/${tacticalUiState.totalCluesCount})",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.Bold,
                            color = if (activeTab == 2) ColorNeonCyanBright else ColorTextSecondary,
                            fontSize = 9.sp
                        )
                    )
                }
            }

            Surface(
                modifier = Modifier
                    .weight(1.1f)
                    .height(34.dp)
                    .clickable { activeTab = 3 },
                color = if (activeTab == 3) ColorDeepPurpleContainer else ColorDeepPurpleVoid,
                shape = RoundedCornerShape(6.dp),
                border = androidx.compose.foundation.BorderStroke(
                    1.dp,
                    if (activeTab == 3) ColorNeonCyan else ColorDeepPurpleBorder
                )
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(
                        text = "STREAM ALIGN",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.Bold,
                            color = if (activeTab == 3) ColorNeonCyanBright else ColorTextSecondary,
                            fontSize = 8.5.sp
                        )
                    )
                }
            }
        }

        // PUZZLE OR TACTICAL GRID OR CLUE LOG INTERACTION AREA
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            when (activeTab) {
                0 -> {
                    when (puzzleType) {
                        PuzzleType.SIGNAL_DECODE -> SignalDecodeView(viewModel)
                        PuzzleType.PACKET_ROUTE -> PacketRouteView(viewModel)
                        PuzzleType.MEMORY_BREACH -> MemoryBreachView(viewModel)
                        PuzzleType.CIPHER_LAB -> CipherLabView(viewModel)
                        PuzzleType.TERMINAL_CHALLENGE -> TerminalChallengeView(viewModel)
                        PuzzleType.HACKING_TERMINAL -> {
                            com.example.ui.components.HackingTerminal(
                                onDecryptionSuccess = { _, _, _ ->
                                    viewModel.handleSuccess()
                                }
                            )
                        }
                    }
                }
                1 -> {
                    Column(modifier = Modifier.fillMaxSize()) {
                        TacticalPuzzleHud(gameStateViewModel = gameStateViewModel)
                        Spacer(modifier = Modifier.height(8.dp))
                        TacticalGrid(
                            gameStateViewModel = gameStateViewModel,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
                2 -> {
                    ClueLog(
                        gameStateViewModel = gameStateViewModel,
                        modifier = Modifier.fillMaxSize()
                    )
                }
                3 -> {
                    com.example.ui.components.HackingTerminal(
                        onDecryptionSuccess = { _, _, _ ->
                            val unsolvedClue = tacticalUiState.clues.firstOrNull { !it.isSolved }
                            if (unsolvedClue != null) {
                                gameStateViewModel.solveClue(unsolvedClue.id)
                            }
                        }
                    )
                }
            }
        }

        // FAILURE ALERT DIALOG
        if (puzzleState is PuzzleState.Failed) {
            AlertDialog(
                onDismissRequest = {},
                containerColor = ColorDeepPurpleVoid,
                titleContentColor = ColorCyberDanger,
                textContentColor = ColorTextPrimary,
                title = { Text("OPERATION FAILED", fontFamily = OrbitronFontFamily, fontWeight = FontWeight.Bold) },
                text = { Text("Connection timed out or excessive fault corruption detected. Adversary security localized your position.", fontFamily = ShareTechMonoFontFamily, color = ColorTextSecondary) },
                confirmButton = {
                    NyxButton(
                        text = "RETRY OPERATION",
                        onClick = { viewModel.restartPuzzle() },
                        variant = NyxButtonVariant.PRIMARY
                    )
                },
                dismissButton = {
                    NyxButton(
                        text = "ABORT",
                        onClick = onExit,
                        variant = NyxButtonVariant.GHOST
                    )
                }
            )
        }

        // HINT MODAL
        if (showHintDialog && hintText != null) {
            AlertDialog(
                onDismissRequest = { showHintDialog = false },
                containerColor = ColorDeepPurpleVoid,
                titleContentColor = ColorNeonCyanBright,
                textContentColor = ColorTextPrimary,
                title = { Text("TACTICAL HINT #$hintsUsed", fontFamily = OrbitronFontFamily, fontWeight = FontWeight.Bold) },
                text = { Text(hintText ?: "", fontFamily = ShareTechMonoFontFamily, color = ColorTextPrimary) },
                confirmButton = {
                    NyxButton(
                        text = "ACKNOWLEDGED",
                        onClick = { showHintDialog = false },
                        variant = NyxButtonVariant.PRIMARY
                    )
                }
            )
        }

        // ANIMATED GAME TUTORIAL DIALOG
        if (showTutorialDialog) {
            val tutorialMode = when (activeTab) {
                1 -> com.example.ui.components.tutorial.TutorialGameMode.TACTICAL_GRID
                else -> when (puzzleType) {
                    PuzzleType.SIGNAL_DECODE -> com.example.ui.components.tutorial.TutorialGameMode.SIGNAL_DECODE
                    PuzzleType.PACKET_ROUTE -> com.example.ui.components.tutorial.TutorialGameMode.PACKET_ROUTE
                    PuzzleType.MEMORY_BREACH -> com.example.ui.components.tutorial.TutorialGameMode.MEMORY_BREACH
                    PuzzleType.CIPHER_LAB -> com.example.ui.components.tutorial.TutorialGameMode.CIPHER_LAB
                    PuzzleType.TERMINAL_CHALLENGE -> com.example.ui.components.tutorial.TutorialGameMode.TERMINAL_CHALLENGE
                    PuzzleType.HACKING_TERMINAL -> com.example.ui.components.tutorial.TutorialGameMode.HACKING_TERMINAL
                }
            }
            com.example.ui.components.tutorial.AnimatedGameTutorialDialog(
                initialMode = tutorialMode,
                onDismiss = { showTutorialDialog = false }
            )
        }
    }

    // SEMI-TRANSPARENT RANDOMIZED HORIZONTAL GLITCH SCANLINES ON LOW HEALTH
    GlitchOverlay(
        isLowHealth = isLowHealth,
        healthPercentage = tacticalUiState.healthPercentage
    )

    // PUZZLE VICTORY VIEW (NEON-FLICKER ANIMATION & MISSION ACCOMPLISHED MODAL)
    completedResult?.let { completed ->
        PuzzleVictoryView(
            result = completed.result,
            xpEarned = completed.xpEarned,
            creditsEarned = completed.creditsEarned,
            onContinue = {
                onSuccess(completed.result, completed.xpEarned, completed.creditsEarned)
            },
            onReplay = {
                completedResult = null
                viewModel.restartPuzzle()
            }
        )
    }
}
}

// --- 1. SIGNAL DECODE VIEW ---
@Composable
fun SignalDecodeView(viewModel: PuzzleViewModel) {
    val config by viewModel.signalConfig.collectAsState()
    val userFreq by viewModel.signalUserFreq.collectAsState()
    val userPhase by viewModel.signalUserPhase.collectAsState()
    val alignment by viewModel.signalAlignment.collectAsState()

    Row(
        modifier = Modifier.fillMaxSize(),
        horizontalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // LEFT PANE: WAVEFORM VISUALIZER CANVAS
        Column(
            modifier = Modifier
                .weight(1.2f)
                .fillMaxHeight(),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                NyxHeaderTag(tag = "HARMONIC SYNCHRONIZATION")
                NyxBadge(
                    text = "SYNC: ${alignment.toInt()}%",
                    color = if (alignment >= 90f) NyxSuccess else NyxPrimaryBright,
                    textColor = if (alignment >= 90f) NyxSuccess else NyxPrimaryBright
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .clip(RoundedCornerShape(12.dp))
                    .background(NyxElevatedSurface)
                    .border(1.dp, NyxBorder, RoundedCornerShape(12.dp))
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val width = size.width
                    val height = size.height
                    val midY = height / 2

                    // Grid lines
                    drawLine(NyxBorder, Offset(0f, midY), Offset(width, midY), 1f)

                    // Target Waveform (Orange)
                    val targetPath = Path()
                    val targetFreq = config.targetFrequency
                    val targetPhase = config.targetPhase
                    for (x in 0..width.toInt() step 4) {
                        val rad = (x / width) * 2 * Math.PI * (targetFreq * 0.5f) + targetPhase
                        val y = midY + (sin(rad) * (height * 0.35f)).toFloat()
                        if (x == 0) targetPath.moveTo(x.toFloat(), y) else targetPath.lineTo(x.toFloat(), y)
                    }
                    drawPath(targetPath, NyxWarning, style = Stroke(width = 2.dp.toPx()))

                    // User Waveform (Violet or Acid Green if aligned)
                    val userPath = Path()
                    val waveColor = if (alignment >= 90f) NyxSuccess else NyxPrimaryBright
                    for (x in 0..width.toInt() step 4) {
                        val rad = (x / width) * 2 * Math.PI * (userFreq * 0.5f) + userPhase
                        val y = midY + (sin(rad) * (height * 0.35f)).toFloat()
                        if (x == 0) userPath.moveTo(x.toFloat(), y) else userPath.lineTo(x.toFloat(), y)
                    }
                    drawPath(userPath, waveColor, style = Stroke(width = 2.5.dp.toPx()))
                }
            }
        }

        // RIGHT PANE: TUNING SLIDERS & LOCK BUTTON
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight(),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Column {
                Text(
                    text = "CARRIER FREQUENCY: ${String.format("%.1f", userFreq)} GHz",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontFamily = OrbitronFontFamily,
                        fontWeight = FontWeight.Bold,
                        color = ColorNeonCyanBright
                    )
                )
                Slider(
                    value = userFreq,
                    onValueChange = { viewModel.updateSignalFrequency(it) },
                    valueRange = 1.0f..25.0f,
                    colors = SliderDefaults.colors(
                        thumbColor = ColorNeonCyanBright,
                        activeTrackColor = ColorNeonCyan,
                        inactiveTrackColor = ColorDeepPurpleContainer
                    )
                )

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = "PHASE OFFSET: ${String.format("%.2f", userPhase)} rad",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontFamily = OrbitronFontFamily,
                        fontWeight = FontWeight.Bold,
                        color = ColorPurpleBright
                    )
                )
                Slider(
                    value = userPhase,
                    onValueChange = { viewModel.updateSignalPhase(it) },
                    valueRange = 0f..6.28f,
                    colors = SliderDefaults.colors(
                        thumbColor = ColorPurpleBright,
                        activeTrackColor = ColorPurplePrimary,
                        inactiveTrackColor = ColorDeepPurpleContainer
                    )
                )
            }

            NyxButton(
                text = if (alignment >= 90f) "LOCK FREQUENCY & DECODE" else "ALIGNMENT INSUFFICIENT",
                onClick = { viewModel.lockSignal() },
                variant = if (alignment >= 90f) NyxButtonVariant.SUCCESS else NyxButtonVariant.GHOST,
                enabled = alignment >= 85f,
                modifier = Modifier.fillMaxWidth(),
                testTag = "signal_lock_button"
            )
        }
    }
}

// --- 2. PACKET ROUTE VIEW ---
@Composable
fun PacketRouteView(viewModel: PuzzleViewModel) {
    val config by viewModel.packetConfig.collectAsState()
    val path by viewModel.packetPath.collectAsState()
    val warning by viewModel.packetWarning.collectAsState()

    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Column {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                NyxHeaderTag(tag = "PACKET ROUTING TOPOLOGY")
                NyxBadge(text = "HOPS: ${path.size}", color = NyxPrimary)
            }

            Spacer(modifier = Modifier.height(8.dp))

            if (warning != null) {
                NyxBadge(text = warning ?: "", color = NyxDanger, textColor = NyxDanger, modifier = Modifier.fillMaxWidth())
                Spacer(modifier = Modifier.height(8.dp))
            }

            Text(
                text = "CURRENT CONDUIT: " + path.joinToString(" -> "),
                style = MaterialTheme.typography.labelSmall.copy(fontFamily = ShareTechMonoFontFamily, fontWeight = FontWeight.Bold, color = ColorNeonAcidGreen)
            )

            Spacer(modifier = Modifier.height(14.dp))

            // INTERACTIVE GRAPH CANVAS / GRID OF NODES
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .clip(RoundedCornerShape(12.dp))
                    .background(NyxElevatedSurface)
                    .border(1.dp, NyxBorder, RoundedCornerShape(12.dp))
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val w = size.width
                    val h = size.height

                    // Draw Valid Edges
                    val nodeMap = config.nodes.associateBy { it.id }
                    config.validEdges.forEach { (a, b) ->
                        val nodeA = nodeMap[a]
                        val nodeB = nodeMap[b]
                        if (nodeA != null && nodeB != null) {
                            val isPathEdge = (0 until path.size - 1).any { idx ->
                                (path[idx] == a && path[idx + 1] == b) || (path[idx] == b && path[idx + 1] == a)
                            }
                            drawLine(
                                color = if (isPathEdge) NyxSuccess else NyxBorder,
                                start = Offset(nodeA.xRatio * w, nodeA.yRatio * h),
                                end = Offset(nodeB.xRatio * w, nodeB.yRatio * h),
                                strokeWidth = if (isPathEdge) 3.dp.toPx() else 1.dp.toPx()
                            )
                        }
                    }
                }

                // Render Nodes over the Canvas
                BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                    val maxW = maxWidth
                    val maxH = maxHeight

                    config.nodes.forEach { node ->
                        val isSelected = path.contains(node.id)
                        val isCurrentHead = path.lastOrNull() == node.id
                        val nodeColor = when {
                            node.isSource -> NyxPrimaryBright
                            node.isTarget -> NyxSuccess
                            node.isCompromised && isSelected -> NyxDanger
                            isSelected -> NyxSuccess
                            else -> NyxBorderHighlight
                        }

                        Box(
                            modifier = Modifier
                                .offset(x = maxW * node.xRatio - 24.dp, y = maxH * node.yRatio - 24.dp)
                                .size(48.dp)
                                .clip(CircleShape)
                                .background(if (isSelected) NyxElevatedSurface else NyxSurface)
                                .border(2.dp, nodeColor, CircleShape)
                                .clickable { viewModel.tapPacketNode(node.id) },
                            contentAlignment = Alignment.Center
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    text = if (node.isSource) "SRC" else if (node.isTarget) "DST" else node.id.uppercase(),
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontFamily = OrbitronFontFamily,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 9.sp,
                                        color = if (isSelected) ColorTextPrimary else ColorTextSecondary
                                    )
                                )
                            }
                        }
                    }
                }
            }
        }

        Text(
            text = "Tap adjacent nodes to link conduit. Avoid honeypots.",
            style = MaterialTheme.typography.bodySmall.copy(color = NyxTextMuted, fontSize = 11.sp),
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth().padding(top = 2.dp)
        )
    }
}

// --- 3. MEMORY BREACH VIEW ---
@Composable
fun MemoryBreachView(viewModel: PuzzleViewModel) {
    val config by viewModel.memoryConfig.collectAsState()
    val isShowing by viewModel.isShowingMemorySequence.collectAsState()
    val enteredDigits by viewModel.memoryEnteredDigits.collectAsState()

    Row(
        modifier = Modifier.fillMaxSize(),
        horizontalArrangement = Arrangement.spacedBy(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // LEFT PANE: Header, Phase, Slots
        Column(
            modifier = Modifier
                .weight(1.1f)
                .fillMaxHeight(),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            NyxHeaderTag(tag = "VOLATILE RAM DECRYPTION")

            Spacer(modifier = Modifier.height(14.dp))

            if (isShowing) {
                Text(
                    text = "MEMORIZE REGISTER BUFFER",
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontFamily = OrbitronFontFamily,
                        fontWeight = FontWeight.Bold,
                        color = ColorWarningOrange
                    )
                )

                Spacer(modifier = Modifier.height(16.dp))

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    config.sequence.forEach { digit ->
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(ColorDeepPurpleElevated)
                                .border(2.dp, ColorWarningOrange, RoundedCornerShape(8.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = digit.toString(),
                                style = MaterialTheme.typography.titleLarge.copy(
                                    fontFamily = OrbitronFontFamily,
                                    fontWeight = FontWeight.Black,
                                    color = ColorTextPrimary
                                )
                            )
                        }
                    }
                }
            } else {
                Text(
                    text = "ENTER RECALLED REGISTER SEQUENCE",
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontFamily = OrbitronFontFamily,
                        fontWeight = FontWeight.Bold,
                        color = ColorNeonAcidGreen
                    )
                )

                Spacer(modifier = Modifier.height(16.dp))

                // Input slots
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    repeat(config.sequence.size) { idx ->
                        val digit = enteredDigits.getOrNull(idx)
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(ColorDeepPurpleElevated)
                                .border(
                                    1.5.dp,
                                    if (digit != null) ColorNeonAcidGreen else ColorDeepPurpleBorder,
                                    RoundedCornerShape(8.dp)
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = digit?.toString() ?: "•",
                                style = MaterialTheme.typography.titleLarge.copy(
                                    fontFamily = OrbitronFontFamily,
                                    fontWeight = FontWeight.Black,
                                    color = if (digit != null) ColorNeonAcidGreen else ColorTextMuted
                                )
                            )
                        }
                    }
                }
            }
        }

        // RIGHT PANE: KEYPAD (1-9)
        Column(
            modifier = Modifier
                .weight(0.9f)
                .fillMaxHeight(),
            verticalArrangement = Arrangement.Center
        ) {
            val rows = listOf(listOf(1, 2, 3), listOf(4, 5, 6), listOf(7, 8, 9))
            rows.forEach { row ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    row.forEach { digit ->
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(46.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(ColorDeepPurpleElevated)
                                .border(1.dp, ColorDeepPurpleBorder, RoundedCornerShape(8.dp))
                                .clickable(enabled = !isShowing) { viewModel.inputMemoryDigit(digit) },
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = digit.toString(),
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontFamily = OrbitronFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isShowing) ColorTextDisabled else ColorTextPrimary
                                )
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(6.dp))
            }
        }
    }
}

// --- 4. CIPHER LAB VIEW ---
@Composable
fun CipherLabView(viewModel: PuzzleViewModel) {
    val config by viewModel.cipherConfig.collectAsState()
    val input by viewModel.cipherInput.collectAsState()
    val errorMsg by viewModel.cipherError.collectAsState()
    val focusManager = LocalFocusManager.current

    Row(
        modifier = Modifier.fillMaxSize(),
        horizontalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // LEFT PANE: Cipher text and hints
        Column(
            modifier = Modifier
                .weight(1.1f)
                .fillMaxHeight(),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                NyxHeaderTag(tag = "TACTICAL CIPHER DECRYPTION")
                NyxBadge(text = config.cipherMethod, color = NyxPrimaryBright)
            }

            NyxElevatedCard(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = "ENCRYPTED TRANSMISSION",
                    style = MaterialTheme.typography.labelSmall.copy(fontFamily = ShareTechMonoFontFamily, color = ColorTextMuted)
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = config.cipherText,
                    style = MaterialTheme.typography.headlineMedium.copy(
                        fontFamily = ShareTechMonoFontFamily,
                        fontWeight = FontWeight.Black,
                        color = ColorWarningOrange,
                        letterSpacing = 3.sp
                    )
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "CLUE: ${config.hintOne}",
                    style = MaterialTheme.typography.bodySmall.copy(fontFamily = ShareTechMonoFontFamily, color = ColorTextSecondary)
                )
            }

            Text(
                text = "Apply character shift offset to deduce original keyword.",
                style = MaterialTheme.typography.labelSmall.copy(fontFamily = ShareTechMonoFontFamily, color = NyxTextMuted)
            )
        }

        // RIGHT PANE: Plaintext input and submit
        Column(
            modifier = Modifier
                .weight(0.9f)
                .fillMaxHeight(),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Column {
                if (errorMsg != null) {
                    NyxBadge(text = errorMsg ?: "", color = ColorCyberDanger, textColor = ColorCyberDanger, modifier = Modifier.fillMaxWidth())
                    Spacer(modifier = Modifier.height(8.dp))
                }

                Text(
                    text = "ENTER DECRYPTED PLAINTEXT:",
                    style = MaterialTheme.typography.labelMedium.copy(fontFamily = OrbitronFontFamily, fontWeight = FontWeight.Bold, color = ColorNeonCyanBright)
                )
                Spacer(modifier = Modifier.height(6.dp))
                OutlinedTextField(
                    value = input,
                    onValueChange = { viewModel.updateCipherInput(it) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("cipher_solution_input"),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = NyxSuccess,
                        unfocusedBorderColor = NyxBorder,
                        focusedTextColor = NyxTextPrimary,
                        unfocusedTextColor = NyxTextPrimary,
                        focusedContainerColor = NyxSurface,
                        unfocusedContainerColor = NyxSurface
                    ),
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                    keyboardActions = KeyboardActions(onDone = {
                        focusManager.clearFocus()
                        viewModel.submitCipherSolution()
                    })
                )
            }

            NyxButton(
                text = "VERIFY DECRYPTION",
                onClick = {
                    focusManager.clearFocus()
                    viewModel.submitCipherSolution()
                },
                variant = NyxButtonVariant.SUCCESS,
                enabled = input.isNotBlank(),
                modifier = Modifier.fillMaxWidth(),
                testTag = "cipher_submit_button"
            )
        }
    }
}

// --- 5. TERMINAL CHALLENGE VIEW ---
@Composable
fun TerminalChallengeView(viewModel: PuzzleViewModel) {
    val lines by viewModel.terminalLines.collectAsState()
    val commandInput by viewModel.terminalCommandInput.collectAsState()
    val listState = rememberLazyListState()

    LaunchedEffect(lines.size) {
        listState.animateScrollToItem((lines.size - 1).coerceAtLeast(0))
    }

    Row(
        modifier = Modifier.fillMaxSize(),
        horizontalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // LEFT PANE: TERMINAL BUFFER SCREEN
        Column(
            modifier = Modifier
                .weight(1.3f)
                .fillMaxHeight()
        ) {
            NyxHeaderTag(tag = "SIMULATED MAINFRAME CONSOLE")

            Spacer(modifier = Modifier.height(6.dp))

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .clip(RoundedCornerShape(8.dp))
                    .background(Color(0xFF060608))
                    .border(1.dp, NyxBorderHighlight, RoundedCornerShape(8.dp))
                    .padding(10.dp)
            ) {
                LazyColumn(state = listState) {
                    items(lines) { line ->
                        Text(
                            text = line,
                            style = MaterialTheme.typography.bodySmall.copy(
                                fontFamily = ShareTechMonoFontFamily,
                                color = if (line.startsWith(">")) ColorWarningOrange
                                    else if (line.contains("SUCCESS") || line.contains("GRANTED")) ColorNeonAcidGreen
                                    else if (line.contains("ERROR")) ColorCyberDanger
                                    else ColorNeonCyanBright,
                                fontSize = 11.sp,
                                lineHeight = 15.sp
                            )
                        )
                        Spacer(modifier = Modifier.height(3.dp))
                    }
                }
            }
        }

        // RIGHT PANE: INPUT & QUICK COMMANDS
        Column(
            modifier = Modifier
                .weight(0.9f)
                .fillMaxHeight(),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Column {
                Text(
                    text = "COMMAND INTRUSION:",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontFamily = OrbitronFontFamily,
                        color = ColorNeonCyanBright,
                        fontWeight = FontWeight.Bold
                    )
                )
                Spacer(modifier = Modifier.height(6.dp))

                OutlinedTextField(
                    value = commandInput,
                    onValueChange = { viewModel.terminalCommandInput.value = it },
                    placeholder = { Text("Command (e.g. override, bypass)", color = NyxTextMuted, fontSize = 11.sp) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("terminal_command_input"),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = NyxPrimary,
                        unfocusedBorderColor = NyxBorder,
                        focusedTextColor = NyxTextPrimary,
                        unfocusedTextColor = NyxTextPrimary,
                        focusedContainerColor = NyxSurface,
                        unfocusedContainerColor = NyxSurface
                    ),
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                    keyboardActions = KeyboardActions(onSend = {
                        viewModel.executeTerminalCommand(commandInput)
                    })
                )

                Spacer(modifier = Modifier.height(10.dp))

                Text(
                    text = "QUICK MACROS:",
                    style = MaterialTheme.typography.labelSmall.copy(fontFamily = ShareTechMonoFontFamily, color = NyxTextMuted, fontSize = 10.sp)
                )
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    listOf("status", "override", "decrypt").forEach { cmd ->
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(4.dp))
                                .background(NyxElevatedSurface)
                                .border(1.dp, NyxBorder, RoundedCornerShape(4.dp))
                                .clickable { viewModel.terminalCommandInput.value = cmd }
                                .padding(vertical = 6.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = cmd,
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontFamily = ShareTechMonoFontFamily,
                                    color = ColorNeonCyanBright,
                                    fontSize = 11.sp
                                )
                            )
                        }
                    }
                }
            }

            NyxButton(
                text = "EXECUTE COMMAND",
                onClick = { viewModel.executeTerminalCommand(commandInput) },
                variant = NyxButtonVariant.PRIMARY,
                modifier = Modifier.fillMaxWidth(),
                testTag = "terminal_exec_button"
            )
        }
    }
}
