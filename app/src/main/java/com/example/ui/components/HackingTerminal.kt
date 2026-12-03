package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.*
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.repository.HackingScoreRecord
import com.example.data.repository.HackingTerminalScoreTracker
import com.example.data.repository.HackingTerminalStats
import com.example.engine.HackingSoundEffectsManager
import com.example.engine.TacticalSoundManager
import com.example.ui.theme.*
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * ============================================================================
 * DATA MODELS: DATA STREAMS & CONDUIT NODES
 * ============================================================================
 */

enum class GridPort {
    NORTH, EAST, SOUTH, WEST;

    fun opposite(): GridPort = when (this) {
        NORTH -> SOUTH
        SOUTH -> NORTH
        EAST -> WEST
        WEST -> EAST
    }
}

enum class ConduitType(val displayName: String) {
    STRAIGHT("Straight"),
    CORNER("90° Bend"),
    CROSS("Cross Junction"),
    TEE("T-Splitter"),
    INVERTER("Phase Inverter"),
    BLOCKED("Corrupted Node")
}

data class ConduitCell(
    val x: Int,
    val y: Int,
    val type: ConduitType,
    val rotation: Int = 0, // 0, 90, 180, 270 degrees
    val activeStreams: Set<String> = emptySet(),
    val isGlitching: Boolean = false
) {
    /**
     * Returns the open ports of this cell based on its conduit type and rotation.
     */
    fun getConnectedPorts(): Set<GridPort> {
        val basePorts = when (type) {
            ConduitType.STRAIGHT -> setOf(GridPort.WEST, GridPort.EAST)
            ConduitType.CORNER -> setOf(GridPort.NORTH, GridPort.EAST)
            ConduitType.CROSS -> setOf(GridPort.NORTH, GridPort.SOUTH, GridPort.EAST, GridPort.WEST)
            ConduitType.TEE -> setOf(GridPort.NORTH, GridPort.EAST, GridPort.WEST)
            ConduitType.INVERTER -> setOf(GridPort.WEST, GridPort.EAST)
            ConduitType.BLOCKED -> emptySet()
        }

        val steps = (rotation / 90) % 4
        return basePorts.map { rotatePort(it, steps) }.toSet()
    }

    private fun rotatePort(port: GridPort, steps: Int): GridPort {
        var current = port
        repeat(steps) {
            current = when (current) {
                GridPort.NORTH -> GridPort.EAST
                GridPort.EAST -> GridPort.SOUTH
                GridPort.SOUTH -> GridPort.WEST
                GridPort.WEST -> GridPort.NORTH
            }
        }
        return current
    }

    fun canConnectTo(enteringFrom: GridPort): Boolean {
        return getConnectedPorts().contains(enteringFrom)
    }

    fun getExitPort(enteringFrom: GridPort): GridPort? {
        val ports = getConnectedPorts()
        if (!ports.contains(enteringFrom)) return null

        return when (type) {
            ConduitType.STRAIGHT, ConduitType.INVERTER -> enteringFrom.opposite()
            ConduitType.CORNER -> ports.firstOrNull { it != enteringFrom }
            ConduitType.CROSS -> enteringFrom.opposite()
            ConduitType.TEE -> ports.firstOrNull { it != enteringFrom }
            ConduitType.BLOCKED -> null
        }
    }
}

data class DataStream(
    val id: String,
    val name: String,
    val color: Color,
    val frequencyKhz: Float,
    val hexChecksum: String,
    val startX: Int,
    val startY: Int,
    val entryPort: GridPort,
    val targetX: Int,
    val targetY: Int,
    val targetPort: GridPort,
    val isAligned: Boolean = false,
    val currentPath: List<Pair<Int, Int>> = emptyList()
)

data class HackingProtocol(
    val protocolId: String,
    val codeName: String,
    val description: String,
    val gridSize: Int,
    val streams: List<DataStream>,
    val initialConduits: List<List<ConduitCell>>,
    val targetKey: String,
    val timeLimitSeconds: Int = 45
)

/**
 * ============================================================================
 * HACKING TERMINAL COMPONENT
 *
 * Implements a high-tech grid-based encryption terminal where users align
 * neon data streams through rotatable conduits to break neural firewalls.
 * ============================================================================
 */
@Composable
fun HackingTerminal(
    modifier: Modifier = Modifier,
    initialProtocolIndex: Int = 1,
    timeLimitSeconds: Int? = null,
    onDecryptionSuccess: ((protocolId: String, moves: Int, timeSeconds: Int) -> Unit)? = null,
    onClose: (() -> Unit)? = null
) {
    val context = LocalContext.current
    val scoreTracker = remember { HackingTerminalScoreTracker.getInstance(context) }
    val stats by scoreTracker.statsFlow.collectAsState()
    val hackingAudio = remember { HackingSoundEffectsManager.getInstance() }
    val particleEngine = remember { HackingParticleEngine() }

    var selectedProtocolIndex by remember { mutableIntStateOf(initialProtocolIndex) }
    val protocols = remember { defaultHackingProtocols() }
    val currentProtocol = protocols[selectedProtocolIndex.coerceIn(0, protocols.size - 1)]

    var gridState by remember(currentProtocol) {
        mutableStateOf(currentProtocol.initialConduits)
    }
    var streamsState by remember(currentProtocol) {
        mutableStateOf(currentProtocol.streams)
    }

    var movesCount by remember(currentProtocol) { mutableIntStateOf(0) }
    var elapsedTimeSeconds by remember(currentProtocol) { mutableIntStateOf(0) }
    var isSolved by remember(currentProtocol) { mutableStateOf(false) }
    var lastScoreRecord by remember(currentProtocol) { mutableStateOf<HackingScoreRecord?>(null) }
    var showBriefing by remember(currentProtocol) { mutableStateOf(false) }
    var currentLanguage by remember { mutableStateOf(CyberLanguageManager.currentLanguage) }

    // Timer & tension management
    val totalTimeLimit = timeLimitSeconds ?: currentProtocol.timeLimitSeconds
    var remainingTimeSeconds by remember(currentProtocol, totalTimeLimit) { mutableIntStateOf(totalTimeLimit) }
    var isTimeExpired by remember(currentProtocol) { mutableStateOf(false) }
    var isTimerPaused by remember(currentProtocol) { mutableStateOf(false) }

    // Stream alignment visual feedback state
    var previouslyAlignedStreamIds by remember(currentProtocol) {
        mutableStateOf(currentProtocol.streams.filter { it.isAligned }.map { it.id }.toSet())
    }
    var newlyAlignedStreamInfo by remember { mutableStateOf<DataStream?>(null) }
    var flashIntensity by remember { mutableFloatStateOf(0f) }
    var flashColor by remember { mutableStateOf(NeonGlitchColors.ElectricCyan) }
    var glitchJitterX by remember { mutableFloatStateOf(0f) }
    var isGlitchEffectActive by remember { mutableStateOf(false) }
    val coroutineScope = rememberCoroutineScope()

    // Real-time terminal log entries for clear text visualization & live telemetry
    var terminalLogs by remember(currentProtocol) {
        mutableStateOf(
            listOf(
                ">> PROTOCOL INITIALIZED: ${currentProtocol.codeName} [${currentProtocol.protocolId}]",
                ">> AWAITING CONDUIT MATRIX ROTATION & STREAM ALIGNMENT..."
            )
        )
    }
    var showTerminalLogs by remember { mutableStateOf(false) }

    // Countdown and tension audio loop
    LaunchedEffect(currentProtocol, isSolved, isTimeExpired, isTimerPaused, showBriefing) {
        while (!isSolved && !isTimeExpired && !isTimerPaused && !showBriefing) {
            delay(1000L)
            elapsedTimeSeconds += 1
            if (remainingTimeSeconds > 0) {
                remainingTimeSeconds -= 1
                if (remainingTimeSeconds in 1..5) {
                    // Audio tension pulse during the final 5 seconds
                    hackingAudio.playWarningTick(remainingTimeSeconds)
                } else if (remainingTimeSeconds == 0) {
                    isTimeExpired = true
                    hackingAudio.playLockoutAlert()
                }
            }
        }
    }

    // Victory fountain particle emitter loop
    LaunchedEffect(isSolved) {
        if (isSolved) {
            while (isSolved) {
                particleEngine.emitVictoryFountain()
                delay(120L)
            }
        }
    }

    // Re-evaluate stream paths whenever gridState changes
    LaunchedEffect(gridState) {
        val updatedStreams = evaluateStreamAlignment(gridState, streamsState, currentProtocol.gridSize)
        streamsState = updatedStreams

        // Trigger visual feedback animation when a stream successfully aligns
        val newlyAligned = updatedStreams.filter { it.isAligned && it.id !in previouslyAlignedStreamIds }
        if (newlyAligned.isNotEmpty()) {
            val stream = newlyAligned.first()
            newlyAlignedStreamInfo = stream
            flashColor = stream.color
            hackingAudio.playStreamAligned(stream.frequencyKhz)
            terminalLogs = (terminalLogs + ">> ⚡ STREAM ALIGNED: ${stream.name} [${stream.hexChecksum}] // LOCKED").takeLast(25)
            particleEngine.emitStreamAlignmentShockwave(
                centerX = 360f,
                centerY = 520f,
                streamColor = stream.color
            )

            coroutineScope.launch {
                isGlitchEffectActive = true
                flashIntensity = 0.85f

                // Screen jitter shockwave sequence
                glitchJitterX = 8f
                delay(35L)
                glitchJitterX = -7f
                flashIntensity = 0.65f
                delay(40L)
                glitchJitterX = 5f
                flashIntensity = 0.45f
                delay(45L)
                glitchJitterX = -3f
                flashIntensity = 0.25f
                delay(45L)
                glitchJitterX = 0f
                flashIntensity = 0f

                delay(1200L)
                isGlitchEffectActive = false
                newlyAlignedStreamInfo = null
            }
        }
        previouslyAlignedStreamIds = updatedStreams.filter { it.isAligned }.map { it.id }.toSet()

        val allAligned = updatedStreams.isNotEmpty() && updatedStreams.all { it.isAligned }
        if (allAligned && !isSolved && !isTimeExpired) {
            isSolved = true
            val record = scoreTracker.recordSolve(currentProtocol, movesCount, elapsedTimeSeconds)
            lastScoreRecord = record
            terminalLogs = (terminalLogs + ">> ✔ ALL DATA STREAMS LOCKED: KEY ${currentProtocol.targetKey} [SCORE: ${record.totalScore}]").takeLast(25)
            hackingAudio.playVictoryBreachChime()
            onDecryptionSuccess?.invoke(currentProtocol.protocolId, movesCount, elapsedTimeSeconds)
        }
    }

    val alignedCount = streamsState.count { it.isAligned }
    val totalStreams = streamsState.size
    val coherenceRatio = if (totalStreams > 0) alignedCount.toFloat() / totalStreams.toFloat() else 0f

    NeonGlitchScanlineBox(
        modifier = modifier
            .fillMaxSize()
            .padding(4.dp),
        borderColor = when {
            isGlitchEffectActive -> flashColor
            isSolved -> NeonGlitchColors.NeonAcidGreen
            isTimeExpired -> NeonGlitchColors.CyberDanger
            else -> NeonGlitchColors.ElectricCyan
        },
        showScanlines = false
    ) {
        if (showBriefing) {
            HackingMissionBriefing(
                protocol = currentProtocol,
                language = currentLanguage,
                soundManager = hackingAudio,
                onStartBreach = { showBriefing = false },
                modifier = Modifier.fillMaxSize()
            )
        } else {
            Box(modifier = Modifier.fillMaxSize()) {
                // Cybernetic ambient motes and particle burst overlay
                HackingParticleOverlay(
                    engine = particleEngine,
                    modifier = Modifier.fillMaxSize()
                )

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(14.dp)
                ) {
                    // TERMINAL HEADER TELEMETRY
                    TerminalHeaderBar(
                        protocol = currentProtocol,
                        elapsedSeconds = elapsedTimeSeconds,
                        movesCount = movesCount,
                        coherenceRatio = coherenceRatio,
                        highScore = stats.highScore,
                        language = currentLanguage,
                        onLanguageChange = { nextLang ->
                            currentLanguage = nextLang
                            CyberLanguageManager.setLanguage(context, nextLang)
                        },
                        onToggleBriefing = { showBriefing = true },
                        onClose = onClose
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    // HIGH-TENSION COUNTDOWN TIMER COMPONENT
                    HackingTerminalTimer(
                        remainingSeconds = remainingTimeSeconds,
                        totalSeconds = totalTimeLimit,
                        language = currentLanguage,
                        isCritical = remainingTimeSeconds <= 10 && remainingTimeSeconds > 0,
                        isPaused = isTimerPaused,
                        isExpired = isTimeExpired
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    // DYNAMIC OSCILLOSCOPE WAVEFORM
                    NeonGlitchWaveform(
                        coherence = coherenceRatio,
                        waveColor = when {
                            isSolved -> NeonGlitchColors.NeonAcidGreen
                            isTimeExpired -> NeonGlitchColors.CyberDanger
                            else -> NeonGlitchColors.ElectricCyan
                        }
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    // STREAM TARGET ALIGNMENT CARDS
                    StreamStatusRow(streams = streamsState, language = currentLanguage)

                    // HOLOGRAPHIC STREAM SYNCHRONIZATION ALERT BANNER
                    AnimatedVisibility(
                        visible = isGlitchEffectActive && newlyAlignedStreamInfo != null,
                        enter = fadeIn() + slideInVertically(initialOffsetY = { -it / 2 }),
                        exit = fadeOut() + slideOutVertically(targetOffsetY = { -it / 2 })
                    ) {
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp)
                                .testTag("stream_aligned_banner"),
                            color = flashColor.copy(alpha = 0.2f),
                            shape = RoundedCornerShape(6.dp),
                            border = BorderStroke(1.5.dp, flashColor)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center
                            ) {
                                Text(
                                    text = "⚡ ${CyberStrings.get("stream_synchronized", currentLanguage)}: ${newlyAlignedStreamInfo?.name} [${newlyAlignedStreamInfo?.hexChecksum}] // ${CyberStrings.get("conduit_locked", currentLanguage)} ⚡",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontFamily = OrbitronFontFamily,
                                        fontWeight = FontWeight.Bold,
                                        color = flashColor,
                                        letterSpacing = 1.sp,
                                        fontSize = 11.sp
                                    )
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    // INTERACTIVE CONDUIT MATRIX GRID WITH GLITCH SHOCKWAVE JITTER
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                            .offset(x = glitchJitterX.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        ConduitGridBoard(
                            gridSize = currentProtocol.gridSize,
                            grid = gridState,
                            streams = streamsState,
                            isLocked = isSolved || isTimeExpired,
                            onRotateCell = { x, y ->
                                if (!isSolved && !isTimeExpired) {
                                    hackingAudio.playConduitRotate(x, y)
                                    movesCount += 1
                                    terminalLogs = (terminalLogs + ">> ⤿ CONDUIT ROTATED ($x, $y) [TOTAL MOVES: $movesCount]").takeLast(25)
                                    particleEngine.emitConduitSparks(
                                        originX = 140f + x * 90f,
                                        originY = 280f + y * 90f,
                                        tintColor = currentProtocol.streams.firstOrNull()?.color ?: NeonGlitchColors.ElectricCyan
                                    )
                                    gridState = rotateConduitAt(gridState, x, y)
                                }
                            }
                        )

                        // VICTORY DECRYPTION OVERLAY WITH PERSISTENT SCORE BREAKDOWN
                        if (isSolved) {
                            DecryptionSuccessBanner(
                                protocol = currentProtocol,
                                record = lastScoreRecord,
                                moves = movesCount,
                                timeSeconds = elapsedTimeSeconds,
                                language = currentLanguage,
                                onNextProtocol = {
                                    if (selectedProtocolIndex < protocols.size - 1) {
                                        selectedProtocolIndex += 1
                                    } else {
                                        selectedProtocolIndex = 0
                                    }
                                }
                            )
                        }

                        // TIMEOUT LOCKOUT FAILURE MODAL
                        if (isTimeExpired && !isSolved) {
                            DecryptionTimeoutBanner(
                                protocol = currentProtocol,
                                moves = movesCount,
                                timeLimitSeconds = totalTimeLimit,
                                language = currentLanguage,
                                onRetry = {
                                    hackingAudio.playLockoutAlert()
                                    gridState = currentProtocol.initialConduits
                                    movesCount = 0
                                    elapsedTimeSeconds = 0
                                    remainingTimeSeconds = totalTimeLimit
                                    isTimeExpired = false
                                    isSolved = false
                                },
                                onOverride = {
                                    hackingAudio.playVictoryBreachChime()
                                    remainingTimeSeconds = 30
                                    isTimeExpired = false
                                },
                                onNextProtocol = {
                                    if (selectedProtocolIndex < protocols.size - 1) {
                                        selectedProtocolIndex += 1
                                    } else {
                                        selectedProtocolIndex = 0
                                    }
                                }
                            )
                        }
                    }

                    // CLEAR UI TEXT VISUALIZATION: LIVE STREAM & CIPHER LOG CONSOLE
                    AnimatedVisibility(
                        visible = showTerminalLogs,
                        enter = fadeIn() + expandVertically(),
                        exit = fadeOut() + shrinkVertically()
                    ) {
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(max = 110.dp)
                                .padding(vertical = 4.dp)
                                .testTag("terminal_text_visualization_console"),
                            color = NeonGlitchColors.VoidBlack,
                            shape = RoundedCornerShape(6.dp),
                            border = BorderStroke(1.dp, NeonGlitchColors.ElectricCyan.copy(alpha = 0.5f))
                        ) {
                            Column(modifier = Modifier.padding(8.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = ">> ${CyberStrings.get("telemetry_logs", currentLanguage)}",
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontFamily = ShareTechMonoFontFamily,
                                            fontWeight = FontWeight.Bold,
                                            color = NeonGlitchColors.ElectricCyanBright,
                                            fontSize = 11.sp
                                        )
                                    )
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        Text(
                                            text = "[${CyberStrings.get("clear_logs", currentLanguage)}]",
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                fontFamily = ShareTechMonoFontFamily,
                                                fontWeight = FontWeight.Bold,
                                                color = NeonGlitchColors.NeonAmber,
                                                fontSize = 11.sp
                                            ),
                                            modifier = Modifier
                                                .clickable {
                                                    terminalLogs = listOf(">> [BUFFER CLEARED: AWAITING EVENTS]")
                                                }
                                                .testTag("clear_terminal_logs_button")
                                        )
                                        Text(
                                            text = "[✕]",
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                fontFamily = ShareTechMonoFontFamily,
                                                fontWeight = FontWeight.Bold,
                                                color = NeonGlitchColors.TextSecondary,
                                                fontSize = 11.sp
                                            ),
                                            modifier = Modifier
                                                .clickable { showTerminalLogs = false }
                                                .testTag("close_terminal_logs_button")
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.height(4.dp))

                                LazyColumn(
                                    modifier = Modifier.fillMaxSize(),
                                    reverseLayout = true
                                ) {
                                    items(terminalLogs.reversed()) { logEntry ->
                                        Text(
                                            text = logEntry,
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                fontFamily = ShareTechMonoFontFamily,
                                                color = if (logEntry.contains("✔") || logEntry.contains("ALIGNED")) NeonGlitchColors.NeonAcidGreenBright
                                                else if (logEntry.contains("✖") || logEntry.contains("LOCKOUT")) NeonGlitchColors.CyberDanger
                                                else Color.White,
                                                fontSize = 11.sp,
                                                lineHeight = 15.sp
                                            )
                                        )
                                    }
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    // TERMINAL FOOTER ACTIONS & PROTOCOL SWITCHER
                    TerminalFooterBar(
                        protocols = protocols,
                        selectedIndex = selectedProtocolIndex,
                        language = currentLanguage,
                        showLogs = showTerminalLogs,
                        onToggleLogs = { showTerminalLogs = !showTerminalLogs },
                        onSelectProtocol = { selectedProtocolIndex = it },
                        onReset = {
                            hackingAudio.playLockoutAlert()
                            gridState = currentProtocol.initialConduits
                            movesCount = 0
                            elapsedTimeSeconds = 0
                            remainingTimeSeconds = totalTimeLimit
                            isTimeExpired = false
                            isSolved = false
                        }
                    )
                }

                // NEON SCREEN FLASH & RADIAL PARTICLE BURST OVERLAY (NON-INTRUSIVE BORDER GLOW)
                if (flashIntensity > 0.01f) {
                    Canvas(
                        modifier = Modifier
                            .fillMaxSize()
                            .testTag("neon_screen_flash_overlay")
                    ) {
                        // 1. Subtle perimeter border glow that never blocks or dims UI text
                        drawRoundRect(
                            color = flashColor.copy(alpha = flashIntensity * 0.45f),
                            size = size,
                            cornerRadius = CornerRadius(16f, 16f),
                            style = Stroke(width = 4.dp.toPx() * flashIntensity)
                        )

                        // 2. Dynamic radial particle sparks bursting on stream alignment
                        val centerX = size.width / 2f
                        val centerY = size.height / 2f
                        val sparkCount = 20
                        val sparkDistance = (1.0f - flashIntensity) * (size.width * 0.38f)
                        for (p in 0 until sparkCount) {
                            val angle = (p.toDouble() / sparkCount.toDouble()) * (2.0 * Math.PI) + (flashIntensity * 1.5)
                            val px = centerX + (Math.cos(angle) * sparkDistance).toFloat()
                            val py = centerY + (Math.sin(angle) * sparkDistance).toFloat()
                            val particleRadius = (2.5f + (p % 3) * 1.5f) * flashIntensity
                            drawCircle(
                                color = if (p % 2 == 0) flashColor else NeonGlitchColors.ElectricCyan,
                                radius = particleRadius,
                                center = Offset(px, py)
                            )
                            drawCircle(
                                color = flashColor.copy(alpha = flashIntensity * 0.35f),
                                radius = particleRadius * 2.2f,
                                center = Offset(px, py)
                            )
                        }
                    }
                }
            }
        }
    }
}

/**
 * ============================================================================
 * HEADER TELEMETRY BAR
 * ============================================================================
 */
@Composable
private fun TerminalHeaderBar(
    protocol: HackingProtocol,
    elapsedSeconds: Int,
    movesCount: Int,
    coherenceRatio: Float,
    highScore: Int = 0,
    language: CyberLanguage = CyberLanguage.EN,
    onLanguageChange: (CyberLanguage) -> Unit = {},
    onToggleBriefing: () -> Unit = {},
    onClose: (() -> Unit)? = null
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                NeonGlitchBadge(
                    text = "SYS.CIPHER.V4",
                    color = NeonGlitchColors.ElectricCyan
                )
                Text(
                    text = protocol.codeName,
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontFamily = OrbitronFontFamily,
                        fontWeight = FontWeight.Black,
                        color = NeonGlitchColors.ElectricCyanBright,
                        letterSpacing = 1.sp
                    )
                )
            }

            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                // Multi-Lingual Quick Switcher
                Surface(
                    modifier = Modifier
                        .clip(RoundedCornerShape(4.dp))
                        .clickable {
                            val allLangs = CyberLanguage.values()
                            val nextIdx = (allLangs.indexOf(language) + 1) % allLangs.size
                            onLanguageChange(allLangs[nextIdx])
                        }
                        .testTag("language_switcher_button"),
                    color = NeonGlitchColors.VoidContainer,
                    shape = RoundedCornerShape(4.dp),
                    border = androidx.compose.foundation.BorderStroke(1.dp, NeonGlitchColors.ElectricCyan.copy(alpha = 0.6f))
                ) {
                    Text(
                        text = "🌐 ${language.shortLabel}",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = ShareTechMonoFontFamily,
                            fontWeight = FontWeight.Bold,
                            color = NeonGlitchColors.ElectricCyanBright,
                            fontSize = 11.sp
                        ),
                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 5.dp)
                    )
                }

                // Mission Briefing Intel Opener
                Surface(
                    modifier = Modifier
                        .clip(RoundedCornerShape(4.dp))
                        .clickable { onToggleBriefing() }
                        .testTag("mission_briefing_toggle_button"),
                    color = NeonGlitchColors.VoidContainer,
                    shape = RoundedCornerShape(4.dp),
                    border = androidx.compose.foundation.BorderStroke(1.dp, NeonGlitchColors.NeonAmber.copy(alpha = 0.7f))
                ) {
                    Text(
                        text = "⚡ INTEL",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = ShareTechMonoFontFamily,
                            fontWeight = FontWeight.Bold,
                            color = NeonGlitchColors.NeonAmber,
                            fontSize = 11.sp
                        ),
                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 5.dp)
                    )
                }

                if (onClose != null) {
                    Surface(
                        modifier = Modifier
                            .size(28.dp)
                            .clickable { onClose() }
                            .testTag("terminal_close_button"),
                        color = NeonGlitchColors.VoidContainer,
                        shape = RoundedCornerShape(4.dp),
                        border = androidx.compose.foundation.BorderStroke(1.dp, NeonGlitchColors.BorderSubtle)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = "✕",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    color = NeonGlitchColors.TextSecondary,
                                    fontWeight = FontWeight.Bold
                                )
                            )
                        }
                    }
                }
            }
        }

        // Subtitle & Telemetry metrics row
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = protocol.description.uppercase(),
                style = MaterialTheme.typography.labelSmall.copy(
                    fontFamily = ShareTechMonoFontFamily,
                    fontWeight = FontWeight.SemiBold,
                    color = Color.White.copy(alpha = 0.85f),
                    fontSize = 11.sp
                ),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f, fill = false)
            )

            Spacer(modifier = Modifier.width(8.dp))

            // Real-time Metrics & High Score telemetry
            Surface(
                color = NeonGlitchColors.VoidContainer,
                shape = RoundedCornerShape(4.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, NeonGlitchColors.BorderGlow.copy(alpha = 0.6f))
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "⚡ ${(coherenceRatio * 100).toInt()}%",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = ShareTechMonoFontFamily,
                            fontWeight = FontWeight.Bold,
                            color = if (coherenceRatio >= 1f) NeonGlitchColors.NeonAcidGreenBright else NeonGlitchColors.NeonAmber,
                            fontSize = 11.sp
                        )
                    )
                    Text(
                        text = "•",
                        style = MaterialTheme.typography.labelSmall.copy(color = Color.White.copy(alpha = 0.4f), fontSize = 11.sp)
                    )
                    Text(
                        text = "⏱ ${elapsedSeconds}s",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = ShareTechMonoFontFamily,
                            fontWeight = FontWeight.Bold,
                            color = NeonGlitchColors.ElectricCyanBright,
                            fontSize = 11.sp
                        )
                    )
                    Text(
                        text = "•",
                        style = MaterialTheme.typography.labelSmall.copy(color = Color.White.copy(alpha = 0.4f), fontSize = 11.sp)
                    )
                    Text(
                        text = "⤿ $movesCount",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = ShareTechMonoFontFamily,
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                            fontSize = 11.sp
                        )
                    )
                    if (highScore > 0) {
                        Text(
                            text = "•",
                            style = MaterialTheme.typography.labelSmall.copy(color = Color.White.copy(alpha = 0.4f), fontSize = 11.sp)
                        )
                        Text(
                            text = "🏆 $highScore",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontFamily = ShareTechMonoFontFamily,
                                color = NeonGlitchColors.NeonAcidGreenBright,
                                fontWeight = FontWeight.Bold,
                                fontSize = 11.sp
                            )
                        )
                    }
                }
            }
        }
    }
}

/**
 * ============================================================================
 * STREAM STATUS INDICATOR ROW
 * ============================================================================
 */
@Composable
private fun StreamStatusRow(
    streams: List<DataStream>,
    language: CyberLanguage = CyberLanguage.EN
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("stream_status_row"),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        streams.forEach { stream ->
            Surface(
                modifier = Modifier
                    .weight(1f)
                    .testTag("stream_card_${stream.id}"),
                color = if (stream.isAligned) stream.color.copy(alpha = 0.14f) else NeonGlitchColors.VoidSurface,
                shape = RoundedCornerShape(6.dp),
                border = androidx.compose.foundation.BorderStroke(
                    1.5.dp,
                    if (stream.isAligned) stream.color else NeonGlitchColors.BorderSubtle
                )
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
                    verticalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier.weight(1f, fill = false)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(8.dp)
                                    .clip(CircleShape)
                                    .background(if (stream.isAligned) stream.color else stream.color.copy(alpha = 0.4f))
                            )
                            Text(
                                text = stream.name,
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontFamily = OrbitronFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    color = if (stream.isAligned) stream.color else Color.White,
                                    fontSize = 11.sp
                                ),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        Text(
                            text = if (stream.isAligned) "✔ ${CyberStrings.get("locked", language)}" else "⚡ ${CyberStrings.get("routing", language)}",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontFamily = ShareTechMonoFontFamily,
                                fontWeight = FontWeight.Bold,
                                color = if (stream.isAligned) NeonGlitchColors.NeonAcidGreenBright else NeonGlitchColors.NeonAmber,
                                fontSize = 10.sp
                            )
                        )
                    }

                    Text(
                        text = "[${stream.hexChecksum}] // ${stream.frequencyKhz}kHz",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = ShareTechMonoFontFamily,
                            fontWeight = FontWeight.SemiBold,
                            color = Color.White.copy(alpha = 0.75f),
                            fontSize = 10.sp
                        )
                    )
                }
            }
        }
    }
}

/**
 * ============================================================================
 * GRID BOARD CANVAS & INTERACTIVE TILES
 * ============================================================================
 */
@Composable
private fun ConduitGridBoard(
    gridSize: Int,
    grid: List<List<ConduitCell>>,
    streams: List<DataStream>,
    isLocked: Boolean,
    onRotateCell: (x: Int, y: Int) -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .aspectRatio(1f)
            .testTag("hacking_terminal_grid"),
        color = NeonGlitchColors.VoidDarkest,
        shape = RoundedCornerShape(10.dp),
        border = androidx.compose.foundation.BorderStroke(
            1.5.dp,
            if (isLocked) NeonGlitchColors.NeonAcidGreen.copy(alpha = 0.8f) else NeonGlitchColors.ElectricCyan.copy(alpha = 0.5f)
        )
    ) {
        Box(modifier = Modifier.fillMaxSize().padding(10.dp)) {
            Column(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                for (y in 0 until gridSize) {
                    Row(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        for (x in 0 until gridSize) {
                            val cell = grid.getOrNull(y)?.getOrNull(x)
                            if (cell != null) {
                                ConduitTile(
                                    cell = cell,
                                    streams = streams,
                                    isInteractive = !isLocked,
                                    modifier = Modifier.weight(1f).fillMaxHeight(),
                                    onClick = { onRotateCell(x, y) }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

/**
 * Individual conduit tile with hardware canvas vector rendering of tracks,
 * smooth 90 degree rotation, and stream neon lighting.
 */
@Composable
private fun ConduitTile(
    cell: ConduitCell,
    streams: List<DataStream>,
    isInteractive: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val animatedRotation by animateFloatAsState(
        targetValue = cell.rotation.toFloat(),
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessLow
        ),
        label = "cell_rot_${cell.x}_${cell.y}"
    )

    // Determine colors of active streams passing through this cell
    val activeStreamColors = cell.activeStreams.mapNotNull { streamId ->
        streams.find { it.id == streamId }?.color
    }

    val primaryStreamColor = activeStreamColors.firstOrNull()
    val isConduitActive = activeStreamColors.isNotEmpty()

    Surface(
        modifier = modifier
            .clip(RoundedCornerShape(6.dp))
            .clickable(enabled = isInteractive && cell.type != ConduitType.BLOCKED, onClick = onClick)
            .testTag("conduit_tile_${cell.x}_${cell.y}"),
        color = when {
            cell.type == ConduitType.BLOCKED -> if (com.example.ui.theme.LocalGlassColors.current.isDark) Color(0xFF1E0A14) else com.example.ui.theme.LocalGlassColors.current.secondaryBackground
            isConduitActive -> primaryStreamColor?.copy(alpha = 0.12f) ?: NeonGlitchColors.VoidElevated
            else -> NeonGlitchColors.VoidElevated
        },
        shape = RoundedCornerShape(6.dp),
        border = androidx.compose.foundation.BorderStroke(
            1.dp,
            when {
                cell.type == ConduitType.BLOCKED -> NeonGlitchColors.CyberDanger.copy(alpha = 0.5f)
                isConduitActive -> primaryStreamColor?.copy(alpha = 0.8f) ?: NeonGlitchColors.ElectricCyan
                else -> NeonGlitchColors.BorderSubtle
            }
        )
    ) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Canvas(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(6.dp)
                    .rotate(animatedRotation)
            ) {
                val w = size.width
                val h = size.height
                val midX = w / 2f
                val midY = h / 2f
                val trackWidth = 4.dp.toPx()

                val trackColor = if (isConduitActive) {
                    primaryStreamColor ?: NeonGlitchColors.ElectricCyan
                } else {
                    NeonGlitchColors.TextMuted.copy(alpha = 0.4f)
                }

                when (cell.type) {
                    ConduitType.STRAIGHT -> {
                        // Horizontal conduit W to E (rotates to N to S)
                        drawLine(trackColor, Offset(0f, midY), Offset(w, midY), trackWidth, StrokeCap.Round)
                        drawCircle(trackColor, radius = 3.dp.toPx(), center = Offset(midX, midY))
                    }
                    ConduitType.CORNER -> {
                        // Corner North to East (rotates through 4 quadrants)
                        val path = Path().apply {
                            moveTo(midX, 0f)
                            quadraticTo(midX, midY, w, midY)
                        }
                        drawPath(path, trackColor, style = Stroke(trackWidth, cap = StrokeCap.Round))
                        drawCircle(trackColor, radius = 3.dp.toPx(), center = Offset(midX, midY))
                    }
                    ConduitType.CROSS -> {
                        // Cross junction N-S and W-E
                        drawLine(trackColor, Offset(0f, midY), Offset(w, midY), trackWidth, StrokeCap.Round)
                        drawLine(trackColor, Offset(midX, 0f), Offset(midX, h), trackWidth, StrokeCap.Round)
                        drawCircle(trackColor, radius = 4.dp.toPx(), center = Offset(midX, midY))
                    }
                    ConduitType.TEE -> {
                        // T-junction: North, East, West
                        drawLine(trackColor, Offset(0f, midY), Offset(w, midY), trackWidth, StrokeCap.Round)
                        drawLine(trackColor, Offset(midX, 0f), Offset(midX, midY), trackWidth, StrokeCap.Round)
                        drawCircle(trackColor, radius = 3.5.dp.toPx(), center = Offset(midX, midY))
                    }
                    ConduitType.INVERTER -> {
                        // Inverter Straight with phase gate symbol
                        drawLine(trackColor, Offset(0f, midY), Offset(w, midY), trackWidth, StrokeCap.Round)
                        drawRect(
                            color = trackColor,
                            topLeft = Offset(midX - 5.dp.toPx(), midY - 5.dp.toPx()),
                            size = Size(10.dp.toPx(), 10.dp.toPx()),
                            style = Stroke(1.5.dp.toPx())
                        )
                    }
                    ConduitType.BLOCKED -> {
                        // Corrupted X node
                        drawLine(NeonGlitchColors.CyberDanger, Offset(6f, 6f), Offset(w - 6f, h - 6f), 2.dp.toPx())
                        drawLine(NeonGlitchColors.CyberDanger, Offset(w - 6f, 6f), Offset(6f, h - 6f), 2.dp.toPx())
                    }
                }
            }

            // Conduit type symbol indicator (top-left)
            val conduitSymbol = when (cell.type) {
                ConduitType.STRAIGHT -> "─"
                ConduitType.CORNER -> "└"
                ConduitType.CROSS -> "┼"
                ConduitType.TEE -> "┬"
                ConduitType.INVERTER -> "◆"
                ConduitType.BLOCKED -> "✖"
            }
            Text(
                text = conduitSymbol,
                style = MaterialTheme.typography.labelSmall.copy(
                    fontFamily = ShareTechMonoFontFamily,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Black,
                    color = if (isConduitActive) primaryStreamColor ?: NeonGlitchColors.ElectricCyan else Color.White.copy(alpha = 0.55f)
                ),
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(4.dp)
            )

            // Coordinate telemetry (bottom-right)
            Text(
                text = "${cell.x},${cell.y}",
                style = MaterialTheme.typography.labelSmall.copy(
                    fontFamily = ShareTechMonoFontFamily,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White.copy(alpha = 0.85f)
                ),
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(4.dp)
            )
        }
    }
}

/**
 * ============================================================================
 * SUCCESS MODAL: DECRYPTION UNLOCKED WITH PERSISTENT SCORE BREAKDOWN
 * ============================================================================
 */
@Composable
private fun DecryptionSuccessBanner(
    protocol: HackingProtocol,
    record: HackingScoreRecord? = null,
    moves: Int,
    timeSeconds: Int,
    language: CyberLanguage = CyberLanguage.EN,
    onNextProtocol: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth(0.92f)
            .padding(12.dp)
            .testTag("decryption_success_modal"),
        color = NeonGlitchColors.VoidDarkest.copy(alpha = 0.96f),
        shape = RoundedCornerShape(8.dp),
        border = androidx.compose.foundation.BorderStroke(2.dp, NeonGlitchColors.NeonAcidGreen)
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = CyberStrings.get("cipher_override_complete", language),
                style = MaterialTheme.typography.titleMedium.copy(
                    fontFamily = OrbitronFontFamily,
                    fontWeight = FontWeight.Black,
                    color = NeonGlitchColors.NeonAcidGreen,
                    letterSpacing = 1.sp,
                    textAlign = TextAlign.Center
                )
            )

            Text(
                text = CyberStrings.get("all_streams_synchronized", language),
                style = MaterialTheme.typography.labelSmall.copy(
                    fontFamily = ShareTechMonoFontFamily,
                    color = NeonGlitchColors.TextSecondary,
                    textAlign = TextAlign.Center
                )
            )

            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = NeonGlitchColors.VoidSurface,
                shape = RoundedCornerShape(4.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, NeonGlitchColors.BorderSubtle)
            ) {
                Column(
                    modifier = Modifier.padding(10.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = "DECRYPTED PAYLOAD KEY:",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = ShareTechMonoFontFamily,
                            fontWeight = FontWeight.SemiBold,
                            color = Color.White.copy(alpha = 0.75f),
                            fontSize = 11.sp
                        )
                    )
                    Text(
                        text = protocol.targetKey,
                        style = MaterialTheme.typography.bodyMedium.copy(
                            fontFamily = ShareTechMonoFontFamily,
                            fontWeight = FontWeight.Black,
                            color = NeonGlitchColors.ElectricCyanBright,
                            fontSize = 15.sp
                        )
                    )

                    Spacer(modifier = Modifier.height(2.dp))

                    // Persistent Score Calculation Breakdown
                    val totalScore = record?.totalScore ?: (moves * 120 + (protocol.timeLimitSeconds - timeSeconds) * 20)
                    Text(
                        text = "${CyberStrings.get("total_score", language)}: $totalScore PTS",
                        style = MaterialTheme.typography.bodyMedium.copy(
                            fontFamily = ShareTechMonoFontFamily,
                            fontWeight = FontWeight.Black,
                            color = NeonGlitchColors.NeonAcidGreenBright,
                            fontSize = 15.sp
                        )
                    )

                    if (record != null) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "${CyberStrings.get("speed_bonus", language)}: +${record.speedBonus} PTS (${timeSeconds}s)",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontFamily = ShareTechMonoFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    color = NeonGlitchColors.ElectricCyanBright,
                                    fontSize = 11.sp
                                )
                            )
                            Text(
                                text = "${CyberStrings.get("accuracy", language)}: ${record.accuracyPercent}% (+${record.accuracyBonus})",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontFamily = ShareTechMonoFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    color = NeonGlitchColors.NeonAmber,
                                    fontSize = 11.sp
                                )
                            )
                        }

                        if (record.perfectBonus > 0) {
                            Text(
                                text = "★ ${CyberStrings.get("perfect_bonus", language)}: +${record.perfectBonus} PTS",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontFamily = ShareTechMonoFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    color = NeonGlitchColors.NeonMagentaBright,
                                    fontSize = 11.sp
                                )
                            )
                        }
                    } else {
                        Text(
                            text = "EFFICIENCY: $moves MOVES IN ${timeSeconds}s",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontFamily = ShareTechMonoFontFamily,
                                fontWeight = FontWeight.Bold,
                                color = Color.White,
                                fontSize = 11.sp
                            )
                        )
                    }
                }
            }

            NeonGlitchButton(
                text = CyberStrings.get("next_protocol", language),
                onClick = onNextProtocol,
                color = NeonGlitchColors.NeonAcidGreen,
                modifier = Modifier.fillMaxWidth(),
                testTag = "next_protocol_button"
            )
        }
    }
}

/**
 * ============================================================================
 * TIMEOUT MODAL: TRACE LOCKOUT DETECTED
 * ============================================================================
 */
@Composable
private fun DecryptionTimeoutBanner(
    protocol: HackingProtocol,
    moves: Int,
    timeLimitSeconds: Int,
    language: CyberLanguage = CyberLanguage.EN,
    onRetry: () -> Unit,
    onOverride: () -> Unit,
    onNextProtocol: () -> Unit = {}
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth(0.92f)
            .padding(12.dp)
            .testTag("decryption_timeout_modal"),
        color = NeonGlitchColors.VoidDarkest.copy(alpha = 0.96f),
        shape = RoundedCornerShape(8.dp),
        border = BorderStroke(2.dp, NeonGlitchColors.CyberDanger)
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = CyberStrings.get("trace_lockout", language),
                style = MaterialTheme.typography.titleMedium.copy(
                    fontFamily = OrbitronFontFamily,
                    fontWeight = FontWeight.Black,
                    color = NeonGlitchColors.CyberDanger,
                    letterSpacing = 1.sp,
                    textAlign = TextAlign.Center
                )
            )

            Text(
                text = CyberStrings.get("lockout_subtitle", language),
                style = MaterialTheme.typography.labelSmall.copy(
                    fontFamily = ShareTechMonoFontFamily,
                    color = Color.White.copy(alpha = 0.85f),
                    textAlign = TextAlign.Center,
                    fontSize = 11.sp
                )
            )

            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = if (com.example.ui.theme.LocalGlassColors.current.isDark) androidx.compose.ui.graphics.Color(0xFF240612) else com.example.ui.theme.LocalGlassColors.current.secondaryBackground,
                shape = RoundedCornerShape(4.dp),
                border = BorderStroke(1.dp, NeonGlitchColors.CyberDanger.copy(alpha = 0.5f))
            ) {
                Column(modifier = Modifier.padding(10.dp)) {
                    Text(
                        text = "INCIDENT TELEMETRY:",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = ShareTechMonoFontFamily,
                            fontWeight = FontWeight.SemiBold,
                            color = Color.White.copy(alpha = 0.7f),
                            fontSize = 11.sp
                        )
                    )
                    Text(
                        text = "CIPHER KEY WIPED: [CLASSIFIED PURGED]",
                        style = MaterialTheme.typography.bodyMedium.copy(
                            fontFamily = ShareTechMonoFontFamily,
                            fontWeight = FontWeight.Bold,
                            color = NeonGlitchColors.CyberDanger,
                            fontSize = 13.sp
                        )
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "TRACE DETECTED AT ${timeLimitSeconds}s (MOVES EXPENDED: $moves)",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = ShareTechMonoFontFamily,
                            fontWeight = FontWeight.Bold,
                            color = NeonGlitchColors.NeonAmber,
                            fontSize = 11.sp
                        )
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                NeonGlitchButton(
                    text = CyberStrings.get("retry_protocol", language),
                    onClick = onRetry,
                    color = NeonGlitchColors.CyberDanger,
                    modifier = Modifier.weight(1f),
                    testTag = "retry_protocol_button"
                )
                NeonGlitchButton(
                    text = CyberStrings.get("override_lockout", language),
                    onClick = onOverride,
                    color = NeonGlitchColors.NeonAmber,
                    modifier = Modifier.weight(1f),
                    testTag = "override_lockout_button"
                )
            }
        }
    }
}

/**
 * ============================================================================
 * FOOTER ACTIONS & PROTOCOL SWITCHER
 * ============================================================================
 */
@Composable
private fun TerminalFooterBar(
    protocols: List<HackingProtocol>,
    selectedIndex: Int,
    language: CyberLanguage = CyberLanguage.EN,
    showLogs: Boolean = false,
    onToggleLogs: () -> Unit = {},
    onSelectProtocol: (Int) -> Unit,
    onReset: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Protocol Pills
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
            protocols.forEachIndexed { idx, p ->
                val isSelected = idx == selectedIndex
                Surface(
                    modifier = Modifier
                        .clickable { onSelectProtocol(idx) }
                        .testTag("protocol_tab_$idx"),
                    color = if (isSelected) NeonGlitchColors.ElectricCyan.copy(alpha = 0.25f) else NeonGlitchColors.VoidSurface,
                    shape = RoundedCornerShape(4.dp),
                    border = androidx.compose.foundation.BorderStroke(
                        1.dp,
                        if (isSelected) NeonGlitchColors.ElectricCyan else NeonGlitchColors.BorderSubtle
                    )
                ) {
                    Text(
                        text = "P-${idx + 1}",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = ShareTechMonoFontFamily,
                            fontWeight = FontWeight.Bold,
                            color = if (isSelected) NeonGlitchColors.ElectricCyanBright else Color.White.copy(alpha = 0.65f),
                            fontSize = 11.sp
                        ),
                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 6.dp)
                    )
                }
            }

            // Console Logs quick toggle
            Surface(
                modifier = Modifier
                    .clickable { onToggleLogs() }
                    .testTag("terminal_logs_toggle_button"),
                color = if (showLogs) NeonGlitchColors.NeonAmber.copy(alpha = 0.2f) else NeonGlitchColors.VoidSurface,
                shape = RoundedCornerShape(4.dp),
                border = androidx.compose.foundation.BorderStroke(
                    1.dp,
                    if (showLogs) NeonGlitchColors.NeonAmber else NeonGlitchColors.BorderSubtle
                )
            ) {
                Text(
                    text = "CONSOLE",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontFamily = ShareTechMonoFontFamily,
                        fontWeight = FontWeight.Bold,
                        color = if (showLogs) NeonGlitchColors.NeonAmber else Color.White.copy(alpha = 0.7f),
                        fontSize = 11.sp
                    ),
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp)
                )
            }
        }

        // Reset Button
        NeonGlitchButton(
            text = CyberStrings.get("reset_matrix", language),
            onClick = onReset,
            color = NeonGlitchColors.NeonAmber,
            modifier = Modifier.height(34.dp),
            testTag = "reset_matrix_button"
        )
    }
}

/**
 * ============================================================================
 * PATH TRACING & ALIGNMENT ALGORITHM
 * ============================================================================
 */

private fun rotateConduitAt(
    grid: List<List<ConduitCell>>,
    targetX: Int,
    targetY: Int
): List<List<ConduitCell>> {
    return grid.mapIndexed { y, row ->
        row.mapIndexed { x, cell ->
            if (x == targetX && y == targetY && cell.type != ConduitType.BLOCKED) {
                cell.copy(rotation = (cell.rotation + 90) % 360)
            } else {
                cell
            }
        }
    }
}

private fun evaluateStreamAlignment(
    grid: List<List<ConduitCell>>,
    streams: List<DataStream>,
    gridSize: Int
): List<DataStream> {
    // Clear active streams on grid
    val cellStreamsMap = mutableMapOf<Pair<Int, Int>, MutableSet<String>>()

    val updatedStreams = streams.map { stream ->
        var currentX = stream.startX
        var currentY = stream.startY
        var enterPort = stream.entryPort

        val path = mutableListOf<Pair<Int, Int>>()
        var aligned = false
        var steps = 0
        val maxSteps = gridSize * gridSize * 2

        while (steps < maxSteps) {
            steps++

            // Out of bounds check
            if (currentX !in 0 until gridSize || currentY !in 0 until gridSize) {
                break
            }

            val cell = grid.getOrNull(currentY)?.getOrNull(currentX) ?: break
            path.add(Pair(currentX, currentY))

            // Check if cell can accept this stream
            if (!cell.canConnectTo(enterPort)) {
                break
            }

            // Cell successfully routes stream
            cellStreamsMap.getOrPut(Pair(currentX, currentY)) { mutableSetOf() }.add(stream.id)

            // Check if cell matches target exit
            if (currentX == stream.targetX && currentY == stream.targetY) {
                val exitPort = cell.getExitPort(enterPort)
                if (exitPort == stream.targetPort) {
                    aligned = true
                    break
                }
            }

            // Compute next exit port
            val exitPort = cell.getExitPort(enterPort) ?: break

            // Advance to next neighbor
            when (exitPort) {
                GridPort.NORTH -> {
                    currentY -= 1
                    enterPort = GridPort.SOUTH
                }
                GridPort.SOUTH -> {
                    currentY += 1
                    enterPort = GridPort.NORTH
                }
                GridPort.EAST -> {
                    currentX += 1
                    enterPort = GridPort.WEST
                }
                GridPort.WEST -> {
                    currentX -= 1
                    enterPort = GridPort.EAST
                }
            }
        }

        stream.copy(isAligned = aligned, currentPath = path)
    }

    return updatedStreams
}

/**
 * ============================================================================
 * PRESET HACKING PROTOCOLS (NOVICE TO BLACK-ICE)
 * ============================================================================
 */
fun defaultHackingProtocols(): List<HackingProtocol> {
    return listOf(
        // Protocol 1: Novice 3x3 Mono-Stream
        HackingProtocol(
            protocolId = "proto_01_mono",
            codeName = "PROTO-1: CONDUIT ROUTER",
            description = "Route Stream Alpha through 3x3 array",
            gridSize = 3,
            streams = listOf(
                DataStream(
                    id = "stream_alpha",
                    name = "ALPHA",
                    color = NeonGlitchColors.ElectricCyan,
                    frequencyKhz = 440f,
                    hexChecksum = "0x7A",
                    startX = 0,
                    startY = 1,
                    entryPort = GridPort.WEST,
                    targetX = 2,
                    targetY = 1,
                    targetPort = GridPort.EAST
                )
            ),
            initialConduits = listOf(
                listOf(
                    ConduitCell(0, 0, ConduitType.CORNER, 90),
                    ConduitCell(1, 0, ConduitType.STRAIGHT, 0),
                    ConduitCell(2, 0, ConduitType.CORNER, 180)
                ),
                listOf(
                    ConduitCell(0, 1, ConduitType.CORNER, 0),
                    ConduitCell(1, 1, ConduitType.CROSS, 0),
                    ConduitCell(2, 1, ConduitType.CORNER, 270)
                ),
                listOf(
                    ConduitCell(0, 2, ConduitType.CORNER, 270),
                    ConduitCell(1, 2, ConduitType.STRAIGHT, 90),
                    ConduitCell(2, 2, ConduitType.CORNER, 0)
                )
            ),
            targetKey = "0x44B1-ALPHA-779F",
            timeLimitSeconds = 45
        ),

        // Protocol 2: Tactical 4x4 Dual-Stream Intersection
        HackingProtocol(
            protocolId = "proto_02_dual",
            codeName = "PROTO-2: DUAL-PHASE HARMONIC",
            description = "Simultaneously align Alpha and Beta streams",
            gridSize = 4,
            streams = listOf(
                DataStream(
                    id = "stream_alpha",
                    name = "ALPHA",
                    color = NeonGlitchColors.ElectricCyan,
                    frequencyKhz = 440f,
                    hexChecksum = "0x7A",
                    startX = 0,
                    startY = 0,
                    entryPort = GridPort.WEST,
                    targetX = 3,
                    targetY = 3,
                    targetPort = GridPort.EAST
                ),
                DataStream(
                    id = "stream_beta",
                    name = "BETA",
                    color = NeonGlitchColors.NeonAcidGreen,
                    frequencyKhz = 880f,
                    hexChecksum = "0x9F",
                    startX = 1,
                    startY = 0,
                    entryPort = GridPort.NORTH,
                    targetX = 2,
                    targetY = 3,
                    targetPort = GridPort.SOUTH
                )
            ),
            initialConduits = listOf(
                listOf(
                    ConduitCell(0, 0, ConduitType.STRAIGHT, 90),
                    ConduitCell(1, 0, ConduitType.STRAIGHT, 0),
                    ConduitCell(2, 0, ConduitType.CORNER, 180),
                    ConduitCell(3, 0, ConduitType.CORNER, 90)
                ),
                listOf(
                    ConduitCell(0, 1, ConduitType.CORNER, 90),
                    ConduitCell(1, 1, ConduitType.CROSS, 0),
                    ConduitCell(2, 1, ConduitType.STRAIGHT, 90),
                    ConduitCell(3, 1, ConduitType.CORNER, 270)
                ),
                listOf(
                    ConduitCell(0, 2, ConduitType.STRAIGHT, 0),
                    ConduitCell(1, 2, ConduitType.TEE, 90),
                    ConduitCell(2, 2, ConduitType.CROSS, 0),
                    ConduitCell(3, 2, ConduitType.STRAIGHT, 90)
                ),
                listOf(
                    ConduitCell(0, 3, ConduitType.CORNER, 0),
                    ConduitCell(1, 3, ConduitType.CORNER, 180),
                    ConduitCell(2, 3, ConduitType.STRAIGHT, 90),
                    ConduitCell(3, 3, ConduitType.CORNER, 270)
                )
            ),
            targetKey = "0x89E1-HARMONIC-B920",
            timeLimitSeconds = 60
        ),

        // Protocol 3: Extreme 4x4 Triple-Stream Cipher Breach
        HackingProtocol(
            protocolId = "proto_03_triple",
            codeName = "PROTO-3: TRIPLE CIPHER BREACH",
            description = "Route 3 streams through quantum inverter gates",
            gridSize = 4,
            streams = listOf(
                DataStream(
                    id = "stream_alpha",
                    name = "ALPHA",
                    color = NeonGlitchColors.ElectricCyan,
                    frequencyKhz = 440f,
                    hexChecksum = "0x7A",
                    startX = 0,
                    startY = 1,
                    entryPort = GridPort.WEST,
                    targetX = 3,
                    targetY = 2,
                    targetPort = GridPort.EAST
                ),
                DataStream(
                    id = "stream_beta",
                    name = "BETA",
                    color = NeonGlitchColors.NeonAcidGreen,
                    frequencyKhz = 880f,
                    hexChecksum = "0x9F",
                    startX = 1,
                    startY = 0,
                    entryPort = GridPort.NORTH,
                    targetX = 1,
                    targetY = 3,
                    targetPort = GridPort.SOUTH
                ),
                DataStream(
                    id = "stream_gamma",
                    name = "GAMMA",
                    color = NeonGlitchColors.NeonMagenta,
                    frequencyKhz = 1320f,
                    hexChecksum = "0xC3",
                    startX = 2,
                    startY = 0,
                    entryPort = GridPort.NORTH,
                    targetX = 2,
                    targetY = 3,
                    targetPort = GridPort.SOUTH
                )
            ),
            initialConduits = listOf(
                listOf(
                    ConduitCell(0, 0, ConduitType.CORNER, 180),
                    ConduitCell(1, 0, ConduitType.STRAIGHT, 0),
                    ConduitCell(2, 0, ConduitType.STRAIGHT, 0),
                    ConduitCell(3, 0, ConduitType.CORNER, 90)
                ),
                listOf(
                    ConduitCell(0, 1, ConduitType.CORNER, 0),
                    ConduitCell(1, 1, ConduitType.CROSS, 0),
                    ConduitCell(2, 1, ConduitType.CROSS, 0),
                    ConduitCell(3, 1, ConduitType.STRAIGHT, 90)
                ),
                listOf(
                    ConduitCell(0, 2, ConduitType.STRAIGHT, 90),
                    ConduitCell(1, 2, ConduitType.CROSS, 0),
                    ConduitCell(2, 2, ConduitType.INVERTER, 0),
                    ConduitCell(3, 2, ConduitType.CORNER, 270)
                ),
                listOf(
                    ConduitCell(0, 3, ConduitType.CORNER, 270),
                    ConduitCell(1, 3, ConduitType.STRAIGHT, 90),
                    ConduitCell(2, 3, ConduitType.STRAIGHT, 90),
                    ConduitCell(3, 3, ConduitType.BLOCKED, 0)
                )
            ),
            targetKey = "0xCC31-QUANTUM-ROOT-9A",
            timeLimitSeconds = 75
        )
    )
}
