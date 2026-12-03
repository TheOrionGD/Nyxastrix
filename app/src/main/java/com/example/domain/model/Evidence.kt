package com.example.domain.model

data class EvidenceItem(
    val id: String,
    val missionId: String,
    val title: String,
    val description: String,
    val source: String,
    val timestampStr: String,
    val relevance: String,
    val isDiscovered: Boolean = false,
    val relatedEvidenceIds: List<String> = emptyList(),
    val isMarkedKeyEvidence: Boolean = false
)

data class EvidenceConnection(
    val id: String,
    val missionId: String,
    val sourceId: String,
    val targetId: String,
    val connectionReason: String,
    val isValidConnection: Boolean
)
