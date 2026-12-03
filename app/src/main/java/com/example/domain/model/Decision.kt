package com.example.domain.model

data class DecisionOption(
    val id: String,
    val title: String,
    val narrativeChoice: String,
    val consequenceSummary: String,
    val bonusXp: Int,
    val bonusCredits: Int
)

data class MissionDecision(
    val id: String,
    val missionId: String,
    val dilemmaTitle: String,
    val narrativeContext: String,
    val options: List<DecisionOption>,
    val selectedOptionId: String? = null
)
