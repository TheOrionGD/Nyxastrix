package com.example

import com.example.data.content.GameContent
import com.example.domain.model.ThreatLevel
import com.example.engine.ProgressionEngine
import com.example.engine.PuzzleEngine
import com.example.engine.ScoringEngine
import org.junit.Assert.*
import org.junit.Test

class ExampleUnitTest {

    @Test
    fun testLevelCalculation() {
        assertEquals(1, ProgressionEngine.calculateLevel(0))
        assertEquals(1, ProgressionEngine.calculateLevel(100))
        val lvl2 = ProgressionEngine.calculateLevel(600)
        assertTrue("Level should be at least 2 at 600 XP", lvl2 >= 2)
        val lvl5 = ProgressionEngine.calculateLevel(3200)
        assertTrue("Level should be 5+ at 3200 XP", lvl5 >= 5)
    }

    @Test
    fun testLevelProgressRatio() {
        val ratio0 = ProgressionEngine.levelProgressRatio(0)
        assertEquals(0f, ratio0, 0.01f)
        val ratioMid = ProgressionEngine.levelProgressRatio(75)
        assertTrue("Ratio should be between 0 and 1", ratioMid in 0.0f..1.0f)
    }

    @Test
    fun testDeterministicScoringEngine() {
        val breakdown = ScoringEngine.computeScore(
            baseScore = 2000,
            accuracyPercentage = 100f,
            timeTakenSeconds = 30,
            timeLimitSeconds = 60,
            evidenceFound = 3,
            totalEvidence = 3,
            optionalCompletedCount = 1,
            mistakes = 0,
            hintsUsed = 0
        )

        assertEquals(2000, breakdown.baseScore)
        assertTrue("Accuracy bonus should be positive", breakdown.accuracyBonus > 0)
        assertTrue("Time bonus should be positive", breakdown.timeBonus > 0)
        assertTrue("Evidence bonus should be positive", breakdown.evidenceBonus > 0)
        assertEquals(0, breakdown.mistakePenalty)
        assertEquals(0, breakdown.hintPenalty)
        assertTrue("Final score should exceed base score", breakdown.finalScore > 2000)
        assertEquals(3, breakdown.stars)
        assertTrue(breakdown.isPerfect)
    }

    @Test
    fun testScoreDeductionOnMistakesAndHints() {
        val clean = ScoringEngine.computeScore(
            baseScore = 2000,
            accuracyPercentage = 100f,
            timeTakenSeconds = 30,
            timeLimitSeconds = 60,
            evidenceFound = 3,
            totalEvidence = 3,
            optionalCompletedCount = 0,
            mistakes = 0,
            hintsUsed = 0
        )

        val penalized = ScoringEngine.computeScore(
            baseScore = 2000,
            accuracyPercentage = 80f,
            timeTakenSeconds = 30,
            timeLimitSeconds = 60,
            evidenceFound = 3,
            totalEvidence = 3,
            optionalCompletedCount = 0,
            mistakes = 2,
            hintsUsed = 1
        )

        assertTrue("Clean score should be higher than penalized score", clean.finalScore > penalized.finalScore)
        assertTrue("Penalized score should have mistake penalty", penalized.mistakePenalty > 0)
        assertTrue("Penalized score should have hint penalty", penalized.hintPenalty > 0)
    }

    @Test
    fun testSignalDecodeAlignment() {
        val config = PuzzleEngine.generateSignalPuzzle(ThreatLevel.NORMAL)
        val isAligned = PuzzleEngine.isSignalAligned(
            config,
            currentFreq = config.targetFrequency,
            currentPhase = config.targetPhase
        )
        assertTrue("Exact frequency and phase should be aligned", isAligned)

        val isMisaligned = PuzzleEngine.isSignalAligned(
            config,
            currentFreq = config.targetFrequency + 10.0f,
            currentPhase = config.targetPhase
        )
        assertFalse("Off-frequency should not align", isMisaligned)
    }

    @Test
    fun testPacketRouteValidation() {
        val config = PuzzleEngine.generatePacketRoute(ThreatLevel.NORMAL)
        // Valid path: src -> n1 -> n4 -> n5 -> dst
        val validPath = listOf("src", "n1", "n4", "n5", "dst")
        val result = PuzzleEngine.validatePacketRoute(config, validPath)
        assertTrue("Safe path should be valid", result is PuzzleEngine.RouteValidation.Valid)

        // Compromised path: src -> n1 -> n3 (Honeypot) -> n5 -> dst
        val compromisedPath = listOf("src", "n1", "n3", "n5", "dst")
        val compResult = PuzzleEngine.validatePacketRoute(config, compromisedPath)
        assertTrue("Compromised path should be caught", compResult is PuzzleEngine.RouteValidation.CompromisedNodeHit)

        // Disconnected step: src -> dst directly
        val jumpResult = PuzzleEngine.validatePacketRoute(config, listOf("src", "dst"))
        assertTrue("Invalid jump should trigger DisconnectedStep", jumpResult is PuzzleEngine.RouteValidation.DisconnectedStep)
    }

    @Test
    fun testCipherLabGenerationAndSolution() {
        val easyCipher = PuzzleEngine.generateCipherLab(ThreatLevel.EASY)
        assertEquals("NYXASTRIX", easyCipher.plainSolution)
        assertNotNull(easyCipher.hintOne)
        assertNotNull(easyCipher.hintTwo)
    }

    @Test
    fun testGameContentCatalogIntegrity() {
        assertEquals(5, GameContent.CHAPTERS.size)
        assertTrue("Should have multiple campaign missions", GameContent.MISSIONS.size >= 10)
        val bossMissions = GameContent.MISSIONS.filter { it.isBoss }
        assertTrue("Should have boss missions in campaign", bossMissions.isNotEmpty())
        assertEquals("BLACK MIRROR", bossMissions.first().title)

        // Verify skill prerequisites exist
        val skillMap = GameContent.SKILL_TREE.associateBy { it.id }
        GameContent.SKILL_TREE.forEach { skill ->
            if (skill.prerequisiteId != null) {
                assertTrue("Prerequisite skill must exist", skillMap.containsKey(skill.prerequisiteId))
            }
        }
    }

    @Test
    fun testSpaceParticleEngineFourDepthLayersAndColors() {
        val engine = com.example.ui.components.space.SpaceParticleEngine(particleCount = 200)
        engine.updateDimensions(1080f, 1920f, 2.5f)

        // Verify all 4 depth layers exist
        val layersFound = engine.particles.map { it.layer }.toSet()
        assertTrue("Should contain DEEP_SPACE", layersFound.contains(com.example.ui.components.space.SpaceDepthLayer.DEEP_SPACE))
        assertTrue("Should contain MID_SPACE", layersFound.contains(com.example.ui.components.space.SpaceDepthLayer.MID_SPACE))
        assertTrue("Should contain NEAR_SPACE", layersFound.contains(com.example.ui.components.space.SpaceDepthLayer.NEAR_SPACE))
        assertTrue("Should contain FOREGROUND", layersFound.contains(com.example.ui.components.space.SpaceDepthLayer.FOREGROUND))

        // Verify particle colors strictly belong to the specified palette (#A78BFA, #8B5CF6, #B8F500, #70707A, #3A3A42)
        val validColors = setOf(
            com.example.ui.theme.ParticleSoftViolet,       // #A78BFA
            com.example.ui.theme.ParticleElectricViolet,   // #8B5CF6
            com.example.ui.theme.ParticleAcidGreen,        // #B8F500
            com.example.ui.theme.ParticleDistantGray,      // #70707A
            com.example.ui.theme.ParticleExtremelyDistant  // #3A3A42
        )
        engine.particles.forEach { p ->
            assertTrue("Particle color must be in specified palette", validColors.contains(p.baseColor))
        }
    }

    @Test
    fun testSpaceParticleEnginePerspectiveProjection() {
        val engine = com.example.ui.components.space.SpaceParticleEngine(particleCount = 10)
        engine.updateDimensions(1000f, 2000f, 1f)

        val p = engine.particles[0]
        p.x = 200f
        p.y = 300f
        p.z = 500f
        p.impulseX = 0f
        p.impulseY = 0f

        // Advance simulation with 0 delta time to test projection
        engine.update(0.001f, reducedMotion = true)

        // screenX = centerX + (x / z) * perspective
        // centerX = 500, perspective = 450, x = 200, z = 500 -> screenX = 500 + (200 / 500) * 450 = 500 + 180 = 680
        val expectedScreenX = engine.centerX + (p.x / p.z) * engine.perspective
        val expectedScreenY = engine.centerY + (p.y / p.z) * engine.perspective

        assertEquals(expectedScreenX, p.screenX, 1.0f)
        assertEquals(expectedScreenY, p.screenY, 1.0f)
    }

    @Test
    fun testSpaceParticleEngineReducedMotion() {
        val engine = com.example.ui.components.space.SpaceParticleEngine(particleCount = 50)
        engine.updateDimensions(1080f, 1920f, 2f)

        // Capture initial z positions
        val initialZ = engine.particles.map { it.z }

        // Update with reducedMotion = true
        engine.update(0.033f, reducedMotion = true)

        // In reduced motion, forward camera rush is disabled (z coordinates remain stable/unwarped)
        engine.particles.forEachIndexed { index, p ->
            assertEquals("Z coordinate should remain stable under reduced motion", initialZ[index], p.z, 0.001f)
            assertNotEquals("Streaks should not appear under reduced motion",
                com.example.ui.components.space.SpaceParticleType.STREAK_PARTICLE, p.type)
        }
        assertEquals("Camera shift should remain zero under reduced motion", 0f, engine.cameraShiftX, 0.001f)
        assertEquals("Camera shift should remain zero under reduced motion", 0f, engine.cameraShiftY, 0.001f)
    }
}

