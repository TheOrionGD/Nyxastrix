package com.example.domain.model

data class PlayerProfile(
    val id: String = "local_agent",
    val callsign: String = "SPECTRE-7",
    val agentName: String = "Agent Nyx",
    val avatarIndex: Int = 0,
    val level: Int = 1,
    val xp: Int = 0,
    val credits: Int = 250,
    val intelligence: Int = 10,
    val analysis: Int = 10,
    val speed: Int = 10,
    val defense: Int = 10,
    val streak: Int = 1,
    val longestStreak: Int = 1,
    val isTutorialCompleted: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)
