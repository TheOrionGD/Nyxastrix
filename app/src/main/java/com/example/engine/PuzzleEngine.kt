package com.example.engine

import com.example.domain.model.*
import kotlin.math.abs
import kotlin.random.Random

object PuzzleEngine {

    // --- 1. SIGNAL DECODE ---
    fun generateSignalPuzzle(difficulty: ThreatLevel): SignalDecodeConfig {
        val random = Random(System.currentTimeMillis())
        val targetFreq = when (difficulty) {
            ThreatLevel.EASY -> 4.0f + random.nextInt(4)
            ThreatLevel.NORMAL -> 7.0f + random.nextInt(5)
            ThreatLevel.HARD -> 12.0f + random.nextInt(6)
            ThreatLevel.EXTREME -> 18.0f + random.nextInt(8)
        }
        val targetPhase = (random.nextInt(6) * 0.5f)
        val tolerance = when (difficulty) {
            ThreatLevel.EASY -> 0.45f
            ThreatLevel.NORMAL -> 0.30f
            ThreatLevel.HARD -> 0.20f
            ThreatLevel.EXTREME -> 0.12f
        }
        val timeLimit = when (difficulty) {
            ThreatLevel.EASY -> 60
            ThreatLevel.NORMAL -> 50
            ThreatLevel.HARD -> 40
            ThreatLevel.EXTREME -> 30
        }
        return SignalDecodeConfig(
            targetFrequency = targetFreq,
            targetPhase = targetPhase,
            targetAmplitude = 1.0f,
            initialFrequency = 1.0f,
            initialPhase = 0f,
            initialAmplitude = 0.8f,
            frequencyTolerance = tolerance,
            phaseTolerance = tolerance * 1.5f,
            timeLimitSec = timeLimit
        )
    }

    fun isSignalAligned(config: SignalDecodeConfig, currentFreq: Float, currentPhase: Float): Boolean {
        val freqDiff = abs(config.targetFrequency - currentFreq)
        val phaseDiff = abs(config.targetPhase - currentPhase)
        return freqDiff <= config.frequencyTolerance && phaseDiff <= config.phaseTolerance
    }

    // --- 2. PACKET ROUTE ---
    fun generatePacketRoute(difficulty: ThreatLevel): PacketRouteConfig {
        val nodes = listOf(
            PacketNode("src", "GATEWAY-0", 0.10f, 0.50f, isSource = true),
            PacketNode("n1", "RELAY-ALPHA", 0.35f, 0.20f, isCompromised = false),
            PacketNode("n2", "RELAY-BETA", 0.35f, 0.80f, isCompromised = difficulty >= ThreatLevel.HARD),
            PacketNode("n3", "HONEYPOT-X", 0.55f, 0.35f, isCompromised = true),
            PacketNode("n4", "SEC-NODE-4", 0.55f, 0.65f, isCompromised = false),
            PacketNode("n5", "PROXY-OMEGA", 0.75f, 0.30f, isCompromised = false),
            PacketNode("n6", "TRAP-NODE-9", 0.75f, 0.80f, isCompromised = true),
            PacketNode("dst", "MAINFRAME", 0.92f, 0.50f, isTarget = true)
        )
        val edges = listOf(
            "src" to "n1",
            "src" to "n2",
            "n1" to "n3",
            "n1" to "n4",
            "n2" to "n4",
            "n2" to "n6",
            "n3" to "n5",
            "n4" to "n5",
            "n4" to "n6",
            "n5" to "dst",
            "n6" to "dst"
        )
        return PacketRouteConfig(
            nodes = nodes,
            validEdges = edges,
            sourceId = "src",
            targetId = "dst",
            minSafeHops = 3
        )
    }

    sealed class RouteValidation {
        object Valid : RouteValidation()
        data class CompromisedNodeHit(val nodeId: String) : RouteValidation()
        data class DisconnectedStep(val from: String, val to: String) : RouteValidation()
        object IncompleteRoute : RouteValidation()
    }

    fun validatePacketRoute(config: PacketRouteConfig, selectedPath: List<String>): RouteValidation {
        if (selectedPath.isEmpty() || selectedPath.first() != config.sourceId) {
            return RouteValidation.IncompleteRoute
        }
        for (i in 0 until selectedPath.size - 1) {
            val u = selectedPath[i]
            val v = selectedPath[i + 1]
            val hasEdge = config.validEdges.any { (a, b) -> (a == u && b == v) || (a == v && b == u) }
            if (!hasEdge) {
                return RouteValidation.DisconnectedStep(u, v)
            }
        }
        val nodeMap = config.nodes.associateBy { it.id }
        for (id in selectedPath) {
            if (nodeMap[id]?.isCompromised == true) {
                return RouteValidation.CompromisedNodeHit(id)
            }
        }
        if (selectedPath.last() != config.targetId) {
            return RouteValidation.IncompleteRoute
        }
        return RouteValidation.Valid
    }

    // --- 3. MEMORY BREACH ---
    fun generateMemoryBreach(difficulty: ThreatLevel, playerLevel: Int = 1): MemoryBreachConfig {
        val length = when (difficulty) {
            ThreatLevel.EASY -> 4
            ThreatLevel.NORMAL -> 6
            ThreatLevel.HARD -> 7
            ThreatLevel.EXTREME -> 8
        }
        val random = Random(System.currentTimeMillis())
        val sequence = (1..length).map { random.nextInt(1, 10) }
        val durationMs = when (difficulty) {
            ThreatLevel.EASY -> 3800L
            ThreatLevel.NORMAL -> 3000L
            ThreatLevel.HARD -> 2400L
            ThreatLevel.EXTREME -> 1800L
        }
        return MemoryBreachConfig(sequence = sequence, displayDurationMs = durationMs)
    }

    // --- 4. CIPHER LAB ---
    fun generateCipherLab(difficulty: ThreatLevel): CipherLabConfig {
        return when (difficulty) {
            ThreatLevel.EASY -> CipherLabConfig(
                cipherMethod = "ROT-3 Substitution",
                cipherText = "QBALMSB",
                plainSolution = "NYXASTRIX",
                hintOne = "The cipher shifts every character forward in the alphabet.",
                hintTwo = "Letter shift key is +3. Example: A becomes D.",
                hintFinal = "Decoded word starts with 'N' and ends with 'E'."
            )
            ThreatLevel.NORMAL -> CipherLabConfig(
                cipherMethod = "Sector Transposition",
                cipherText = "VRELETAI",
                plainSolution = "TELEMETRY",
                hintOne = "Scrambled transmission letters from the sensor network.",
                hintTwo = "Rearrange the characters into an operational sensor term.",
                hintFinal = "Telemetry packet monitoring real-time grid status."
            )
            ThreatLevel.HARD -> CipherLabConfig(
                cipherMethod = "Hexadecimal ASCII Shift",
                cipherText = "4E 59 58 4E 45 54",
                plainSolution = "NYXNET",
                hintOne = "Standard 8-bit ASCII encoded as base-16 hex values.",
                hintTwo = "4E = N, 59 = Y, 58 = X.",
                hintFinal = "Enter the 6-letter subnet codename."
            )
            ThreatLevel.EXTREME -> CipherLabConfig(
                cipherMethod = "Neural Block Inversion",
                cipherText = "SYNAPSE_CORE",
                plainSolution = "SYNAPSE_CORE",
                hintOne = "Reconstruct the corrupted system kernel identifier.",
                hintTwo = "Matches the primary neural intelligence entity name.",
                hintFinal = "Enter 'SYNAPSE_CORE'."
            )
        }
    }

    // --- 5. TERMINAL CHALLENGE ---
    fun generateTerminalChallenge(missionId: String): TerminalChallengeConfig {
        val rules = mapOf(
            "help" to TerminalCommandRule("help", "AVAILABLE COMMANDS:\n  scan           - Scan local subnet for listening ports\n  inspect <node> - Probe specific node parameters\n  analyze packet - Examine intercepted raw payload\n  decode         - Decrypt primary gateway cipher\n  access gateway - Authorize terminal root execution\n  status         - Report active subsystem health\n  clear          - Clear terminal display buffer"),
            "status" to TerminalCommandRule("status", "SYSTEM TELEMETRY:\n  FIREWALL: ENGAGED [ACTIVE]\n  PORT 8080: LISTENING\n  ROUTER DAEMON: UNSTABLE (PID 4410)\n  GATEWAY INTEGRITY: 78%"),
            "scan" to TerminalCommandRule("scan", "SCANNING NETWORK...\n[+] Discovered 3 active nodes:\n    - node_01 (Substation Gateway)\n    - node_04 (Compromised Switchboard) [!] ANOMALY\n    - node_09 (Core Uplink)\n[+] Threat vector identified on node_04.", unlocksNextStep = true),
            "inspect node_04" to TerminalCommandRule("inspect node_04", "PROBING NODE_04...\nBuffer trace contains unverified injection payload 'ad_synapse.bin'.\nRun 'analyze packet' to isolate adversarial sequence.", unlocksNextStep = true),
            "analyze packet" to TerminalCommandRule("analyze packet", "ANALYZING PAYLOAD...\nExtracted cipher key: '0xNYX_PASS_77'.\nExecute 'decode' to unlock gateway terminal bypass.", unlocksNextStep = true),
            "decode" to TerminalCommandRule("decode", "DECRYPTING GATEWAY PROTOCOL...\n[SUCCESS] Gateway authentication bypassed.\nMaster override unlocked. Run 'access gateway' to finalize breach.", unlocksNextStep = true),
            "access gateway" to TerminalCommandRule("access gateway", "ROOT PRIVILEGES GRANTED.\nTERMINAL SECURITY NEUTRALIZED.\nALL OBJECTIVES VERIFIED. OPERATION COMPLETE.", unlocksNextStep = true)
        )

        return TerminalChallengeConfig(
            initialPrompt = "NYXASTRIX://TERMINAL/v1.0.1",
            terminalHeader = "Tactical Mainframe Intrusion Terminal\nType 'help' for available command protocols.",
            requiredSequence = listOf("scan", "inspect node_04", "analyze packet", "decode", "access gateway"),
            commandRules = rules
        )
    }
}
