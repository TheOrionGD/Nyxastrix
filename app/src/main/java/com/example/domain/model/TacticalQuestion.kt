package com.example.domain.model

/**
 * Tactical Forensic Question model for cyber investigation puzzles.
 * Holds the prompt, 4 mapped options, the zero-based correct answer index,
 * forensic explanation, category, difficulty, and cryptographic checksum.
 */
data class TacticalQuestion(
    val id: String,
    val question: String,
    val options: List<String>,
    val correctIndex: Int,
    val explanation: String,
    val category: String,
    val difficulty: ThreatLevel = ThreatLevel.NORMAL,
    val forensicChecksum: String = ""
) {
    val correctAnswer: String
        get() = options.getOrElse(correctIndex) { "" }

    fun isAnswerCorrect(index: Int): Boolean = index == correctIndex

    fun isAnswerCorrect(answer: String): Boolean =
        answer.trim().equals(correctAnswer.trim(), ignoreCase = true)
}
