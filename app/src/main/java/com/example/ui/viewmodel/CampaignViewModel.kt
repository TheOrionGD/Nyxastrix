package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.ai.TacticalAIAssistant
import com.example.data.content.GameContent
import com.example.data.repository.GameRepository
import com.example.domain.model.*
import com.example.engine.AudioFeedbackManager
import com.example.engine.HapticManager
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class CampaignViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = GameRepository(application)
    private val haptic = HapticManager(application)
    private val audio = AudioFeedbackManager()

    val chapters = GameContent.CHAPTERS
    val missions = GameContent.MISSIONS

    private val _selectedChapterId = MutableStateFlow("chapter_01")
    val selectedChapterId: StateFlow<String> = _selectedChapterId.asStateFlow()

    private val _activeMissionId = MutableStateFlow<String?>("m01_01")
    val activeMissionId: StateFlow<String?> = _activeMissionId.asStateFlow()

    val activeMission: StateFlow<Mission?> = _activeMissionId.map { id ->
        missions.find { it.id == id }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), missions.firstOrNull())

    private val _tacticalIntel = MutableStateFlow<String>("")
    val tacticalIntel: StateFlow<String> = _tacticalIntel.asStateFlow()

    private val _activeDecision = MutableStateFlow<MissionDecision?>(null)
    val activeDecision: StateFlow<MissionDecision?> = _activeDecision.asStateFlow()

    private val _selectedDecisionOption = MutableStateFlow<DecisionOption?>(null)
    val selectedDecisionOption: StateFlow<DecisionOption?> = _selectedDecisionOption.asStateFlow()

    // Evidence for active mission
    @OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)
    val activeEvidence: StateFlow<List<EvidenceItem>> = _activeMissionId.flatMapLatest { id ->
        if (id != null) repository.getDiscoveredEvidenceForMission(id) else flowOf(emptyList())
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun selectChapter(chapterId: String) {
        _selectedChapterId.value = chapterId
    }

    fun selectMission(missionId: String) {
        _activeMissionId.value = missionId
        val mission = missions.find { it.id == missionId }
        _activeDecision.value = GameContent.DECISION_CATALOG[missionId]
        _selectedDecisionOption.value = null

        if (mission != null) {
            viewModelScope.launch {
                _tacticalIntel.value = TacticalAIAssistant.getTacticalIntel(
                    mission.title,
                    mission.threatLevel.label,
                    mission.primaryObjective
                )
            }
        }
    }

    fun discoverEvidence(evidenceId: String) {
        val missionId = _activeMissionId.value ?: return
        viewModelScope.launch {
            repository.discoverEvidence(evidenceId, missionId)
            haptic.tap()
            audio.playClick(0.8f)
        }
    }

    fun toggleKeyEvidence(evidenceId: String, isKey: Boolean) {
        val missionId = _activeMissionId.value ?: return
        viewModelScope.launch {
            repository.toggleKeyEvidence(evidenceId, missionId, isKey)
            haptic.tap()
        }
    }

    fun selectDecision(option: DecisionOption) {
        _selectedDecisionOption.value = option
        haptic.success()
        audio.playClick(0.9f)
    }

    override fun onCleared() {
        super.onCleared()
        audio.release()
    }
}
