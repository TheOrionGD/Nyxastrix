package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.ai.TacticalAIAssistant
import com.example.data.repository.GameRepository
import com.example.domain.model.*
import com.example.engine.*
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlin.math.abs

sealed class PuzzleState {
    object Idle : PuzzleState()
    object Active : PuzzleState()
    data class Completed(val result: ScoringEngine.ScoreBreakdown, val xpEarned: Int, val creditsEarned: Int) : PuzzleState()
    object Failed : PuzzleState()
}

class PuzzleViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = GameRepository(application)
    private val haptic = HapticManager(application)
    private val audio = AudioFeedbackManager()

    private val _puzzleState = MutableStateFlow<PuzzleState>(PuzzleState.Idle)
    val puzzleState: StateFlow<PuzzleState> = _puzzleState.asStateFlow()

    private val _puzzleType = MutableStateFlow(PuzzleType.SIGNAL_DECODE)
    val puzzleType: StateFlow<PuzzleType> = _puzzleType.asStateFlow()

    private val _timeRemaining = MutableStateFlow(60)
    val timeRemaining: StateFlow<Int> = _timeRemaining.asStateFlow()

    private var timeLimit = 60
    private var timerJob: Job? = null
    private var missionId: String? = null
    private var isDailyOperation = false
    private var baseScore = 2000
    private var xpReward = 350
    private var creditReward = 120

    // Mistakes & Hints
    private val _mistakes = MutableStateFlow(0)
    val mistakes: StateFlow<Int> = _mistakes.asStateFlow()

    private val _hintsUsed = MutableStateFlow(0)
    val hintsUsed: StateFlow<Int> = _hintsUsed.asStateFlow()

    private val _currentHintText = MutableStateFlow<String?>(null)
    val currentHintText: StateFlow<String?> = _currentHintText.asStateFlow()

    // 1. SIGNAL DECODE STATE
    val signalConfig = MutableStateFlow(PuzzleEngine.generateSignalPuzzle(ThreatLevel.NORMAL))
    val signalUserFreq = MutableStateFlow(1.0f)
    val signalUserPhase = MutableStateFlow(0f)
    val signalAlignment = MutableStateFlow(0f) // 0 to 100%

    // 2. PACKET ROUTE STATE
    val packetConfig = MutableStateFlow(PuzzleEngine.generatePacketRoute(ThreatLevel.NORMAL))
    val packetPath = MutableStateFlow<List<String>>(listOf("src"))
    val packetWarning = MutableStateFlow<String?>(null)

    // 3. MEMORY BREACH STATE
    val memoryConfig = MutableStateFlow(PuzzleEngine.generateMemoryBreach(ThreatLevel.NORMAL))
    val isShowingMemorySequence = MutableStateFlow(true)
    val memoryEnteredDigits = MutableStateFlow<List<Int>>(emptyList())

    // 4. CIPHER LAB STATE
    val cipherConfig = MutableStateFlow(PuzzleEngine.generateCipherLab(ThreatLevel.NORMAL))
    val cipherInput = MutableStateFlow("")
    val cipherError = MutableStateFlow<String?>(null)

    // 5. TERMINAL CHALLENGE STATE
    val terminalConfig = MutableStateFlow(PuzzleEngine.generateTerminalChallenge("m01_05"))
    val terminalLines = MutableStateFlow<List<String>>(listOf("NYXASTRIX://TERMINAL/v1.0.1 [AUTHENTICATED]", "Type 'help' to inspect command directory."))
    val terminalCommandInput = MutableStateFlow("")
    val terminalStep = MutableStateFlow(0)

    fun startMissionPuzzle(mission: Mission) {
        missionId = mission.id
        isDailyOperation = false
        timeLimit = mission.timeLimitSeconds
        baseScore = mission.baseScore
        xpReward = mission.xpReward
        creditReward = mission.creditReward
        _puzzleType.value = mission.puzzleType
        _timeRemaining.value = timeLimit
        _mistakes.value = 0
        _hintsUsed.value = 0
        _currentHintText.value = null
        _puzzleState.value = PuzzleState.Active

        when (mission.puzzleType) {
            PuzzleType.SIGNAL_DECODE -> initSignal(mission.threatLevel)
            PuzzleType.PACKET_ROUTE -> initPacket(mission.threatLevel)
            PuzzleType.MEMORY_BREACH -> initMemory(mission.threatLevel)
            PuzzleType.CIPHER_LAB -> initCipher(mission.threatLevel)
            PuzzleType.TERMINAL_CHALLENGE -> initTerminal(mission.id)
            PuzzleType.HACKING_TERMINAL -> { /* Managed inside HackingTerminal component */ }
        }
        startTimer()
    }

    fun startQuickOp(type: PuzzleType, difficulty: ThreatLevel = ThreatLevel.NORMAL) {
        missionId = null
        isDailyOperation = false
        timeLimit = 60
        baseScore = 2000
        xpReward = 300
        creditReward = 100
        _puzzleType.value = type
        _timeRemaining.value = timeLimit
        _mistakes.value = 0
        _hintsUsed.value = 0
        _currentHintText.value = null
        _puzzleState.value = PuzzleState.Active

        when (type) {
            PuzzleType.SIGNAL_DECODE -> initSignal(difficulty)
            PuzzleType.PACKET_ROUTE -> initPacket(difficulty)
            PuzzleType.MEMORY_BREACH -> initMemory(difficulty)
            PuzzleType.CIPHER_LAB -> initCipher(difficulty)
            PuzzleType.TERMINAL_CHALLENGE -> initTerminal("quick_op")
            PuzzleType.HACKING_TERMINAL -> { /* Managed inside HackingTerminal component */ }
        }
        startTimer()
    }

    fun startDailyChallenge(challenge: DailyChallenge) {
        missionId = null
        isDailyOperation = true
        timeLimit = challenge.timeLimitSeconds
        baseScore = 3000
        xpReward = challenge.xpReward
        creditReward = challenge.creditsReward
        _puzzleType.value = challenge.puzzleType
        _timeRemaining.value = timeLimit
        _mistakes.value = 0
        _hintsUsed.value = 0
        _currentHintText.value = null
        _puzzleState.value = PuzzleState.Active

        when (challenge.puzzleType) {
            PuzzleType.SIGNAL_DECODE -> initSignal(challenge.difficulty)
            PuzzleType.PACKET_ROUTE -> initPacket(challenge.difficulty)
            PuzzleType.MEMORY_BREACH -> initMemory(challenge.difficulty)
            PuzzleType.CIPHER_LAB -> initCipher(challenge.difficulty)
            PuzzleType.TERMINAL_CHALLENGE -> initTerminal("daily")
            PuzzleType.HACKING_TERMINAL -> { /* Managed inside HackingTerminal component */ }
        }
        startTimer()
    }

    private fun startTimer() {
        timerJob?.cancel()
        timerJob = viewModelScope.launch {
            while (_timeRemaining.value > 0 && _puzzleState.value == PuzzleState.Active) {
                delay(1000)
                _timeRemaining.value -= 1
            }
            if (_timeRemaining.value <= 0 && _puzzleState.value == PuzzleState.Active) {
                handleFailure()
            }
        }
    }

    // --- SIGNAL ACTIONS ---
    private fun initSignal(difficulty: ThreatLevel) {
        val cfg = PuzzleEngine.generateSignalPuzzle(difficulty)
        signalConfig.value = cfg
        signalUserFreq.value = 1.0f
        signalUserPhase.value = 0.0f
        updateSignalAlignment()
    }

    fun updateSignalFrequency(freq: Float) {
        signalUserFreq.value = freq
        updateSignalAlignment()
    }

    fun updateSignalPhase(phase: Float) {
        signalUserPhase.value = phase
        updateSignalAlignment()
    }

    private fun updateSignalAlignment() {
        val cfg = signalConfig.value
        val fDiff = abs(cfg.targetFrequency - signalUserFreq.value)
        val pDiff = abs(cfg.targetPhase - signalUserPhase.value)
        val fScore = (1.0f - (fDiff / 20.0f)).coerceIn(0f, 1f)
        val pScore = (1.0f - (pDiff / 6.0f)).coerceIn(0f, 1f)
        val total = (fScore * 0.7f + pScore * 0.3f) * 100f
        signalAlignment.value = total
    }

    fun lockSignal() {
        val cfg = signalConfig.value
        if (PuzzleEngine.isSignalAligned(cfg, signalUserFreq.value, signalUserPhase.value)) {
            haptic.success()
            audio.playSuccess(0.9f)
            handleSuccess()
        } else {
            _mistakes.value += 1
            haptic.error()
            audio.playError(0.9f)
        }
    }

    // --- PACKET ACTIONS ---
    private fun initPacket(difficulty: ThreatLevel) {
        packetConfig.value = PuzzleEngine.generatePacketRoute(difficulty)
        packetPath.value = listOf("src")
        packetWarning.value = null
    }

    fun tapPacketNode(nodeId: String) {
        val current = packetPath.value
        if (current.contains(nodeId)) {
            // Unselect back to this node
            val index = current.indexOf(nodeId)
            packetPath.value = current.take(index + 1)
            haptic.tap()
            return
        }
        val lastNode = current.last()
        val cfg = packetConfig.value
        val hasEdge = cfg.validEdges.any { (a, b) -> (a == lastNode && b == nodeId) || (a == nodeId && b == lastNode) }
        if (!hasEdge) {
            packetWarning.value = "CONDUIT ERROR: No direct line between $lastNode and $nodeId"
            haptic.error()
            audio.playError(0.8f)
            return
        }
        val targetNode = cfg.nodes.find { it.id == nodeId }
        if (targetNode?.isCompromised == true) {
            _mistakes.value += 1
            packetWarning.value = "ALERT: Node $nodeId is COMPROMISED! Corrupting packet."
            haptic.error()
            audio.playError(0.9f)
            return
        }
        val newPath = current + nodeId
        packetPath.value = newPath
        packetWarning.value = null
        haptic.tap()
        audio.playClick(0.7f)

        if (nodeId == cfg.targetId) {
            val validation = PuzzleEngine.validatePacketRoute(cfg, newPath)
            if (validation is PuzzleEngine.RouteValidation.Valid) {
                haptic.success()
                audio.playSuccess(0.9f)
                handleSuccess()
            }
        }
    }

    // --- MEMORY BREACH ACTIONS ---
    private fun initMemory(difficulty: ThreatLevel) {
        val cfg = PuzzleEngine.generateMemoryBreach(difficulty)
        memoryConfig.value = cfg
        isShowingMemorySequence.value = true
        memoryEnteredDigits.value = emptyList()

        viewModelScope.launch {
            delay(cfg.displayDurationMs)
            isShowingMemorySequence.value = false
            haptic.tap()
        }
    }

    fun inputMemoryDigit(digit: Int) {
        if (isShowingMemorySequence.value) return
        val current = memoryEnteredDigits.value + digit
        memoryEnteredDigits.value = current
        haptic.tap()
        audio.playClick(0.7f)

        val target = memoryConfig.value.sequence
        val index = current.size - 1
        if (current[index] != target[index]) {
            _mistakes.value += 1
            haptic.error()
            audio.playError(0.9f)
            memoryEnteredDigits.value = emptyList()
            return
        }

        if (current.size == target.size) {
            haptic.success()
            audio.playSuccess(0.9f)
            handleSuccess()
        }
    }

    // --- CIPHER ACTIONS ---
    private fun initCipher(difficulty: ThreatLevel) {
        cipherConfig.value = PuzzleEngine.generateCipherLab(difficulty)
        cipherInput.value = ""
        cipherError.value = null
    }

    fun updateCipherInput(text: String) {
        cipherInput.value = text.uppercase()
        cipherError.value = null
    }

    fun submitCipherSolution() {
        val expected = cipherConfig.value.plainSolution.trim().uppercase()
        val actual = cipherInput.value.trim().uppercase()
        if (actual == expected) {
            haptic.success()
            audio.playSuccess(0.9f)
            handleSuccess()
        } else {
            _mistakes.value += 1
            cipherError.value = "DECRYPTION FAILED: Invalid solution key"
            haptic.error()
            audio.playError(0.9f)
        }
    }

    // --- TERMINAL ACTIONS ---
    private fun initTerminal(mId: String) {
        val cfg = PuzzleEngine.generateTerminalChallenge(mId)
        terminalConfig.value = cfg
        terminalLines.value = listOf(
            cfg.initialPrompt,
            cfg.terminalHeader
        )
        terminalCommandInput.value = ""
        terminalStep.value = 0
    }

    fun executeTerminalCommand(cmd: String) {
        val cleanCmd = cmd.trim().lowercase()
        if (cleanCmd.isBlank()) return
        terminalCommandInput.value = ""
        val cfg = terminalConfig.value
        val rule = cfg.commandRules[cleanCmd]

        val currentList = terminalLines.value.toMutableList()
        currentList.add("> $cleanCmd")

        if (cleanCmd == "clear") {
            terminalLines.value = listOf(cfg.initialPrompt)
            return
        }

        if (rule != null) {
            currentList.add(rule.responseOutput)
            audio.playTerminalKey(0.8f)
            haptic.tap()

            val req = cfg.requiredSequence
            val currentStep = terminalStep.value
            if (currentStep < req.size && req[currentStep] == cleanCmd) {
                terminalStep.value = currentStep + 1
                if (cleanCmd == "access gateway") {
                    terminalLines.value = currentList
                    haptic.success()
                    audio.playSuccess(1.0f)
                    handleSuccess()
                    return
                }
            }
        } else {
            _mistakes.value += 1
            currentList.add("SYNTAX ERROR: Command '$cleanCmd' not recognized. Type 'help'.")
            audio.playError(0.8f)
            haptic.error()
        }
        terminalLines.value = currentList
    }

    // --- HINTS ---
    fun requestHint() {
        if (_hintsUsed.value >= 3) return
        _hintsUsed.value += 1
        haptic.tap()
        audio.playClick(0.8f)

        viewModelScope.launch {
            val text = TacticalAIAssistant.getContextualHint(_puzzleType.value, _hintsUsed.value)
            _currentHintText.value = text
        }
    }

    // --- COMPLETION & SCORING ---
    fun handleSuccess() {
        timerJob?.cancel()
        val timeTaken = timeLimit - _timeRemaining.value
        val totalAttempts = 1 + _mistakes.value
        val accuracy = ((1.0f / totalAttempts.toFloat()) * 100f).coerceIn(40f, 100f)

        val breakdown = ScoringEngine.computeScore(
            baseScore = baseScore,
            accuracyPercentage = accuracy,
            timeTakenSeconds = timeTaken,
            timeLimitSeconds = timeLimit,
            evidenceFound = 2,
            totalEvidence = 3,
            optionalCompletedCount = 1,
            mistakes = _mistakes.value,
            hintsUsed = _hintsUsed.value
        )

        _puzzleState.value = PuzzleState.Completed(
            result = breakdown,
            xpEarned = xpReward,
            creditsEarned = creditReward
        )

        // Save to repository
        viewModelScope.launch {
            val currentMissionId = missionId
            if (currentMissionId != null) {
                repository.recordMissionResult(
                    missionId = currentMissionId,
                    score = breakdown.finalScore,
                    stars = breakdown.stars,
                    accuracy = accuracy,
                    timeSeconds = timeTaken,
                    evidenceFound = 2,
                    optionalCompleted = 1,
                    xpEarned = xpReward,
                    creditsEarned = creditReward,
                    isPerfect = breakdown.isPerfect
                )
            } else if (isDailyOperation) {
                repository.recordDailyChallengeComplete(breakdown.finalScore, xpReward, creditReward)
            }
        }
    }

    private fun handleFailure() {
        timerJob?.cancel()
        _puzzleState.value = PuzzleState.Failed
        haptic.error()
        audio.playError(1.0f)
    }

    fun restartPuzzle() {
        _puzzleState.value = PuzzleState.Idle
    }

    override fun onCleared() {
        super.onCleared()
        timerJob?.cancel()
        audio.release()
    }
}
