package com.example.domain.model

data class SignalDecodeConfig(
    val targetFrequency: Float,
    val targetPhase: Float,
    val targetAmplitude: Float,
    val initialFrequency: Float,
    val initialPhase: Float,
    val initialAmplitude: Float,
    val frequencyTolerance: Float = 0.08f,
    val phaseTolerance: Float = 0.12f,
    val timeLimitSec: Int = 45
)

data class PacketNode(
    val id: String,
    val label: String,
    val xRatio: Float,
    val yRatio: Float,
    val isSource: Boolean = false,
    val isTarget: Boolean = false,
    val isCompromised: Boolean = false,
    val latencyMs: Int = 12
)

data class PacketRouteConfig(
    val nodes: List<PacketNode>,
    val validEdges: List<Pair<String, String>>,
    val sourceId: String,
    val targetId: String,
    val minSafeHops: Int = 3
)

data class MemoryBreachConfig(
    val sequence: List<Int>,
    val displayDurationMs: Long = 3200L,
    val maxOptions: Int = 9
)

data class CipherLabConfig(
    val cipherMethod: String,
    val cipherText: String,
    val plainSolution: String,
    val hintOne: String,
    val hintTwo: String,
    val hintFinal: String,
    val characterKeyOffset: Int = 3
)

data class TerminalCommandRule(
    val command: String,
    val responseOutput: String,
    val unlocksNextStep: Boolean = false,
    val triggersError: Boolean = false
)

data class TerminalChallengeConfig(
    val initialPrompt: String,
    val terminalHeader: String,
    val requiredSequence: List<String>,
    val commandRules: Map<String, TerminalCommandRule>
)

data class PuzzleSessionResult(
    val isSuccess: Boolean,
    val score: Int,
    val accuracyPercentage: Float,
    val timeTakenSeconds: Int,
    val mistakes: Int,
    val hintsUsed: Int,
    val xpEarned: Int,
    val creditsEarned: Int
)
