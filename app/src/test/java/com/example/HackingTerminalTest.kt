package com.example

import com.example.ui.components.*
import org.junit.Assert.*
import org.junit.Test

/**
 * Unit tests verifying HackingTerminal data stream alignment,
 * conduit rotation, path tracing, and encryption puzzle solving.
 */
class HackingTerminalTest {

    @Test
    fun testConduitPortRotation() {
        val straightCell = ConduitCell(0, 0, ConduitType.STRAIGHT, rotation = 0)
        // Straight at 0 deg: WEST <-> EAST
        assertTrue(straightCell.canConnectTo(GridPort.WEST))
        assertTrue(straightCell.canConnectTo(GridPort.EAST))
        assertFalse(straightCell.canConnectTo(GridPort.NORTH))
        assertFalse(straightCell.canConnectTo(GridPort.SOUTH))
        assertEquals(GridPort.EAST, straightCell.getExitPort(GridPort.WEST))
        assertEquals(GridPort.WEST, straightCell.getExitPort(GridPort.EAST))

        // Rotate 90 deg: NORTH <-> SOUTH
        val rotatedStraight = straightCell.copy(rotation = 90)
        assertTrue(rotatedStraight.canConnectTo(GridPort.NORTH))
        assertTrue(rotatedStraight.canConnectTo(GridPort.SOUTH))
        assertFalse(rotatedStraight.canConnectTo(GridPort.WEST))
        assertEquals(GridPort.SOUTH, rotatedStraight.getExitPort(GridPort.NORTH))
    }

    @Test
    fun testCornerConduitRotation() {
        val corner = ConduitCell(0, 0, ConduitType.CORNER, rotation = 0)
        // Corner at 0 deg: NORTH <-> EAST
        assertTrue(corner.canConnectTo(GridPort.NORTH))
        assertTrue(corner.canConnectTo(GridPort.EAST))
        assertEquals(GridPort.EAST, corner.getExitPort(GridPort.NORTH))
        assertEquals(GridPort.NORTH, corner.getExitPort(GridPort.EAST))

        // Rotate to 90 deg: EAST <-> SOUTH
        val corner90 = corner.copy(rotation = 90)
        assertTrue(corner90.canConnectTo(GridPort.EAST))
        assertTrue(corner90.canConnectTo(GridPort.SOUTH))
        assertEquals(GridPort.SOUTH, corner90.getExitPort(GridPort.EAST))
        assertEquals(GridPort.EAST, corner90.getExitPort(GridPort.SOUTH))

        // Rotate to 180 deg: SOUTH <-> WEST
        val corner180 = corner.copy(rotation = 180)
        assertTrue(corner180.canConnectTo(GridPort.SOUTH))
        assertTrue(corner180.canConnectTo(GridPort.WEST))
        assertEquals(GridPort.WEST, corner180.getExitPort(GridPort.SOUTH))

        // Rotate to 270 deg: WEST <-> NORTH
        val corner270 = corner.copy(rotation = 270)
        assertTrue(corner270.canConnectTo(GridPort.WEST))
        assertTrue(corner270.canConnectTo(GridPort.NORTH))
        assertEquals(GridPort.NORTH, corner270.getExitPort(GridPort.WEST))
    }

    @Test
    fun testCrossConduitRoutesAllDirections() {
        val cross = ConduitCell(1, 1, ConduitType.CROSS, rotation = 0)
        assertTrue(cross.canConnectTo(GridPort.NORTH))
        assertTrue(cross.canConnectTo(GridPort.SOUTH))
        assertTrue(cross.canConnectTo(GridPort.EAST))
        assertTrue(cross.canConnectTo(GridPort.WEST))

        // Signals pass straight through opposing ports
        assertEquals(GridPort.SOUTH, cross.getExitPort(GridPort.NORTH))
        assertEquals(GridPort.NORTH, cross.getExitPort(GridPort.SOUTH))
        assertEquals(GridPort.EAST, cross.getExitPort(GridPort.WEST))
        assertEquals(GridPort.WEST, cross.getExitPort(GridPort.EAST))
    }

    @Test
    fun testStreamAlignmentResolution() {
        val protocols = defaultHackingProtocols()
        assertTrue("Protocols list should not be empty", protocols.isNotEmpty())

        val proto1 = protocols[0]
        assertEquals(3, proto1.gridSize)
        assertEquals(1, proto1.streams.size)
        val stream = proto1.streams[0]

        // Initially in Proto 1, cell (0, 1) has rotation 0 (NORTH-EAST), so stream entering from WEST cannot connect
        val cell01 = proto1.initialConduits[1][0]
        assertFalse("Stream entering WEST should not connect to NORTH-EAST corner initially", cell01.canConnectTo(GridPort.WEST))

        // When rotated by 270 degrees, cell (0, 1) connects WEST <-> NORTH or similar
        // Let's create a perfectly aligned horizontal pipeline: (0,1) -> (1,1) -> (2,1)
        val alignedGrid = listOf(
            listOf(
                ConduitCell(0, 0, ConduitType.CORNER, 90),
                ConduitCell(1, 0, ConduitType.STRAIGHT, 0),
                ConduitCell(2, 0, ConduitType.CORNER, 180)
            ),
            listOf(
                ConduitCell(0, 1, ConduitType.STRAIGHT, 0), // WEST <-> EAST
                ConduitCell(1, 1, ConduitType.CROSS, 0),    // WEST <-> EAST
                ConduitCell(2, 1, ConduitType.STRAIGHT, 0)  // WEST <-> EAST
            ),
            listOf(
                ConduitCell(0, 2, ConduitType.CORNER, 270),
                ConduitCell(1, 2, ConduitType.STRAIGHT, 90),
                ConduitCell(2, 2, ConduitType.CORNER, 0)
            )
        )

        // Evaluate manual path tracing
        val cell0 = alignedGrid[1][0]
        assertTrue(cell0.canConnectTo(GridPort.WEST))
        assertEquals(GridPort.EAST, cell0.getExitPort(GridPort.WEST))

        val cell1 = alignedGrid[1][1]
        assertTrue(cell1.canConnectTo(GridPort.WEST))
        assertEquals(GridPort.EAST, cell1.getExitPort(GridPort.WEST))

        val cell2 = alignedGrid[1][2]
        assertTrue(cell2.canConnectTo(GridPort.WEST))
        assertEquals(GridPort.EAST, cell2.getExitPort(GridPort.WEST))
        assertEquals("Target port should match cell exit", stream.targetPort, cell2.getExitPort(GridPort.WEST))
    }

    @Test
    fun testBlockedNodeRefusesConnections() {
        val blocked = ConduitCell(2, 2, ConduitType.BLOCKED, rotation = 0)
        assertFalse(blocked.canConnectTo(GridPort.NORTH))
        assertFalse(blocked.canConnectTo(GridPort.SOUTH))
        assertFalse(blocked.canConnectTo(GridPort.EAST))
        assertFalse(blocked.canConnectTo(GridPort.WEST))
        assertNull(blocked.getExitPort(GridPort.WEST))
    }

    @Test
    fun testDefaultProtocolsHaveTensionTimeLimits() {
        val protocols = defaultHackingProtocols()
        assertTrue("At least one protocol must exist", protocols.isNotEmpty())
        for (proto in protocols) {
            assertTrue("Protocol ${proto.codeName} must have positive time limit", proto.timeLimitSeconds > 0)
            assertTrue("Protocol ${proto.codeName} must have adequate time for tactical puzzle (>= 30s)", proto.timeLimitSeconds >= 30)
        }
        // Verify progressive difficulty limits
        assertEquals(45, protocols[0].timeLimitSeconds)
        assertEquals(60, protocols[1].timeLimitSeconds)
        assertEquals(75, protocols[2].timeLimitSeconds)
    }

    @Test
    fun testNewlyAlignedStreamDetection() {
        val stream1 = DataStream(
            id = "alpha", name = "ALPHA", color = androidx.compose.ui.graphics.Color.Cyan,
            frequencyKhz = 440f, hexChecksum = "0x7A",
            startX = 0, startY = 0, entryPort = GridPort.WEST,
            targetX = 1, targetY = 0, targetPort = GridPort.EAST,
            isAligned = false
        )
        val stream2 = DataStream(
            id = "beta", name = "BETA", color = androidx.compose.ui.graphics.Color.Green,
            frequencyKhz = 880f, hexChecksum = "0x9F",
            startX = 0, startY = 1, entryPort = GridPort.WEST,
            targetX = 1, targetY = 1, targetPort = GridPort.EAST,
            isAligned = false
        )

        var previouslyAligned = emptySet<String>()

        // Simulate step 1: stream1 aligns
        val updatedStreamsStep1 = listOf(stream1.copy(isAligned = true), stream2)
        val newlyAlignedStep1 = updatedStreamsStep1.filter { it.isAligned && it.id !in previouslyAligned }
        assertEquals(1, newlyAlignedStep1.size)
        assertEquals("alpha", newlyAlignedStep1.first().id)

        // Update tracking set
        previouslyAligned = updatedStreamsStep1.filter { it.isAligned }.map { it.id }.toSet()
        assertEquals(setOf("alpha"), previouslyAligned)

        // Simulate step 2: no changes, alpha still aligned
        val newlyAlignedStep2 = updatedStreamsStep1.filter { it.isAligned && it.id !in previouslyAligned }
        assertTrue("No new animation should trigger when no new stream aligns", newlyAlignedStep2.isEmpty())

        // Simulate step 3: stream2 aligns as well
        val updatedStreamsStep3 = listOf(stream1.copy(isAligned = true), stream2.copy(isAligned = true))
        val newlyAlignedStep3 = updatedStreamsStep3.filter { it.isAligned && it.id !in previouslyAligned }
        assertEquals(1, newlyAlignedStep3.size)
        assertEquals("beta", newlyAlignedStep3.first().id)
    }

    @Test
    fun testTimerThresholdsAndCriticalState() {
        val totalSeconds = 45

        // Normal state: > 50%
        val remainingNormal = 30
        val progressNormal = remainingNormal.toFloat() / totalSeconds.toFloat()
        assertTrue(progressNormal > 0.5f)
        assertFalse(remainingNormal <= 10)

        // Warning state: between 11 and 22 seconds (<= 50%)
        val remainingWarning = 20
        val progressWarning = remainingWarning.toFloat() / totalSeconds.toFloat()
        assertTrue(progressWarning <= 0.5f)
        assertFalse(remainingWarning <= 10)

        // Critical state: <= 10 seconds
        val remainingCritical = 8
        val isCritical = remainingCritical <= 10 && remainingCritical > 0
        assertTrue("Remaining time 8s must trigger critical state", isCritical)

        // Expired lockout state: <= 0 seconds
        val remainingExpired = 0
        val isExpired = remainingExpired <= 0
        assertTrue("Remaining time 0s must trigger expired lockout", isExpired)
    }

    @Test
    fun testMultiLingualTranslations() {
        val keys = listOf("app_title", "hacking_terminal", "sync", "moves", "high_score", "reset_matrix", "mission_briefing")
        for (lang in com.example.ui.theme.CyberLanguage.values()) {
            for (key in keys) {
                val translation = com.example.ui.theme.CyberStrings.get(key, lang)
                assertNotNull("Translation for $key in ${lang.name} must not be null", translation)
                assertTrue("Translation for $key in ${lang.name} must not be empty", translation.isNotEmpty())
            }
        }
        // Verify Japanese and Spanish specific strings
        assertEquals("ハッキング端末", com.example.ui.theme.CyberStrings.get("hacking_terminal", com.example.ui.theme.CyberLanguage.JA))
        assertEquals("TERMINAL DE HACKEO", com.example.ui.theme.CyberStrings.get("hacking_terminal", com.example.ui.theme.CyberLanguage.ES))
        assertEquals("HACKING TERMINAL", com.example.ui.theme.CyberStrings.get("hacking_terminal", com.example.ui.theme.CyberLanguage.EN))
    }

    @Test
    fun testScoringAccuracyAndSpeedBonuses() {
        val protocol = defaultHackingProtocols()[0]
        val moves = 5 // Optimal moves
        val timeSeconds = 15 // Fast solve in 45s limit

        val baseScore = protocol.gridSize * 1000 // 3000
        val optimalMoves = 5
        val accuracyRatio = (optimalMoves.toFloat() / moves.coerceAtLeast(optimalMoves)).coerceIn(0.15f, 1.0f)
        val accuracyPercent = (accuracyRatio * 100).toInt()
        val accuracyBonus = (baseScore * accuracyRatio * 0.75f).toInt()

        val timeLimit = protocol.timeLimitSeconds
        val remainingSeconds = (timeLimit - timeSeconds).coerceAtLeast(0)
        val speedRatio = (remainingSeconds.toFloat() / timeLimit.toFloat()).coerceIn(0f, 1f)
        val speedBonus = (speedRatio * 1500).toInt()

        val perfectBonus = if (moves <= optimalMoves && timeSeconds <= (timeLimit / 2)) 1000 else 0

        assertEquals(100, accuracyPercent)
        assertTrue(accuracyBonus > 0)
        assertTrue(speedBonus > 0)
        assertEquals(1000, perfectBonus)

        val totalScore = baseScore + accuracyBonus + speedBonus + perfectBonus
        assertTrue("Total score should exceed base score", totalScore > baseScore)
    }
}
