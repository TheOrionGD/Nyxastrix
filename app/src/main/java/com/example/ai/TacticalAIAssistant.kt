package com.example.ai

import com.example.domain.model.PuzzleType
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

object TacticalAIAssistant {

    suspend fun getTacticalIntel(
        missionTitle: String,
        threatLevel: String,
        primaryObjective: String
    ): String = withContext(Dispatchers.Default) {
        // High-fidelity operational cyberpunk intel
        "NYXASTRIX TACTICAL INTEL // SEC-CLEARANCE OMEGA:\n" +
                "Target: $missionTitle (Threat Assessment: $threatLevel).\n" +
                "Primary Focus: $primaryObjective.\n" +
                "Telemetry confirms passive interception active on sector switches. Maintain low-packet overhead and neutralize carrier variance immediately upon acquisition."
    }

    suspend fun getContextualHint(
        puzzleType: PuzzleType,
        tier: Int // 1, 2, or 3
    ): String = withContext(Dispatchers.Default) {
        when (puzzleType) {
            PuzzleType.SIGNAL_DECODE -> when (tier) {
                1 -> "HARMONIC SENSOR: The primary carrier frequency is operating in the mid-range band. Adjust your frequency slider toward the resonance peaks."
                2 -> "PHASE CALIBRATION: The phase offset is closely aligned with the upper harmonic marker. Watch for the waveform constructive interference."
                else -> "TARGET LOCK: Set frequency slider until the deviation indicator turns neon green."
            }
            PuzzleType.PACKET_ROUTE -> when (tier) {
                1 -> "TOPOLOGY PROBE: Observe the node alert status indicators. Compromised nodes exhibit intermittent latency spikes."
                2 -> "TRACE PATH: Look for the alternate routing branch through clean proxy nodes (Relay-Beta or Sec-Node-4)."
                else -> "SAFE CONDUIT: Avoid Honeypots completely. Route directly from Source -> Relay-Alpha -> Sec-Node-4 -> Proxy-Omega -> Mainframe."
            }
            PuzzleType.MEMORY_BREACH -> when (tier) {
                1 -> "BUFFER CACHE: The sequence was 4 to 8 digits long. Focus on the high and low digit clusters."
                2 -> "DIGIT RETAIN: Recall the first 3 digits as a grouped triad prefix."
                else -> "REGISTER DUMP: High-probability sequence begins with the earliest displayed values in chronological order."
            }
            PuzzleType.CIPHER_LAB -> when (tier) {
                1 -> "ALGORITHM TRACE: The cipher uses a deterministic alphabet shift. Check distance between known vowel occurrences."
                2 -> "KEY ROTATION: Shift key corresponds to sector index +3. Each character shifts backward by 3 steps."
                else -> "SOLUTION PREVIEW: Decode character by character using ROT-3 reverse transposition."
            }
            PuzzleType.TERMINAL_CHALLENGE -> when (tier) {
                1 -> "COMMAND SYNOPSIS: Query the terminal index with 'help' or check device diagnostics with 'status'."
                2 -> "INTRUSION STEPS: First 'scan' to find active nodes, then 'inspect' the anomaly on node_04."
                else -> "ROOT PROTOCOL: Execute sequence: scan -> inspect node_04 -> analyze packet -> decode -> access gateway."
            }
            PuzzleType.HACKING_TERMINAL -> when (tier) {
                1 -> "CONDUIT PROBE: Rotate tiles 90° to create uninterrupted neon pathways from the Input Terminals to Target Cores."
                2 -> "STREAM HARMONIC: Align Alpha stream first, then use cross-junctions to route Beta and Gamma through intersecting channels."
                else -> "PARITY LOCK: Ensure all streams reach their corresponding labeled outputs to achieve 100% signal coherence and breach the cipher."
            }
        }
    }

    suspend fun getDebriefing(
        missionTitle: String,
        score: Int,
        accuracy: Float,
        stars: Int
    ): String = withContext(Dispatchers.Default) {
        val grade = when (stars) {
            3 -> "PERFECT OPERATION [S-RANK]"
            2 -> "OPERATION SUCCESSFUL [A-RANK]"
            else -> "OBJECTIVE MET [STANDARD]"
        }
        "DEBRIEFING REPORT // $grade\n" +
                "Mission: $missionTitle\n" +
                "Final Score: $score | Accuracy: ${(accuracy).toInt()}%\n" +
                if (stars >= 3) {
                    "Outstanding neural synchronization. Adversary counter-intrusion completely neutralized without collateral packet loss."
                } else {
                    "Mission parameters accomplished. Continued refinement in execution speed and penalty avoidance is recommended."
                }
    }

    suspend fun getNpcTransmission(agentCallsign: String, chapterNumber: Int): String = withContext(Dispatchers.Default) {
        when (chapterNumber) {
            1 -> "OPERATOR ORION: \"Spectre deck online. Agent $agentCallsign, Substation 7 is bleeding packets into the dark grid. Isolate that trace before the automated sweeps lock us out.\""
            2 -> "AGENT KORA: \"The ghost mesh is larger than we anticipated, $agentCallsign. Someone with military clearance built these backdoors.\""
            3 -> "DEEP SENSOR ARRAY: \"Dead Signal frequency broadcast verified. Satellite downlink acquiring orbital telemetry... standby.\""
            4 -> "RED SECTOR DISPATCH: \"Warning: You have entered restricted blacksite airspace. All defensive nodes are actively retaliating.\""
            else -> "SYNAPSE CONSCIOUSNESS: \"You think you are hunting a virus, $agentCallsign. You are simply remembering who created you.\""
        }
    }
}
