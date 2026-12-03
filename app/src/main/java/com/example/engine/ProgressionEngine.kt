package com.example.engine

import kotlin.math.floor
import kotlin.math.max
import kotlin.math.sqrt

object ProgressionEngine {

    /**
     * Calculates the player level from total accumulated XP.
     * Level 1: 0 XP
     * Level 2: 500 XP
     * Level 3: 1,200 XP
     * Level 4: 2,100 XP
     * Level 5: 3,200 XP ...
     */
    fun calculateLevel(totalXp: Int): Int {
        if (totalXp <= 0) return 1
        val level = (1 + floor(sqrt(totalXp.toDouble() / 150.0))).toInt()
        return max(1, level)
    }

    /**
     * XP required to reach the start of this level.
     */
    fun xpRequiredForLevel(level: Int): Int {
        if (level <= 1) return 0
        val l = level - 1
        return (l * l * 150)
    }

    /**
     * XP required to reach the start of next level.
     */
    fun xpRequiredForNextLevel(currentLevel: Int): Int {
        return xpRequiredForLevel(currentLevel + 1)
    }

    /**
     * Progress percentage (0.0 to 1.0) inside current level.
     */
    fun levelProgressRatio(totalXp: Int): Float {
        val currentLevel = calculateLevel(totalXp)
        val currentLevelBaseXp = xpRequiredForLevel(currentLevel)
        val nextLevelBaseXp = xpRequiredForNextLevel(currentLevel)
        val span = nextLevelBaseXp - currentLevelBaseXp
        if (span <= 0) return 1.0f
        val xpInLevel = totalXp - currentLevelBaseXp
        return (xpInLevel.toFloat() / span.toFloat()).coerceIn(0f, 1f)
    }

    /**
     * Calculates active stat points by adding base stats + equipped items.
     */
    fun calculateEffectiveStats(
        baseStat: Int,
        boostFromItems: Int,
        skillMultiplier: Float
    ): Int {
        val total = (baseStat + boostFromItems) * (1.0f + skillMultiplier)
        return total.toInt()
    }
}
