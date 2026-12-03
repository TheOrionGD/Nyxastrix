package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.repository.GameRepository
import com.example.domain.model.*
import com.example.engine.AudioFeedbackManager
import com.example.engine.HapticManager
import com.example.engine.ProgressionEngine
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class GameViewModel(application: Application) : AndroidViewModel(application) {

    val repository = GameRepository(application)
    val hapticManager = HapticManager(application)
    val audioManager = AudioFeedbackManager()

    val playerProfile: StateFlow<PlayerProfile> = repository.playerProfile
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), PlayerProfile())

    val missionProgressMap: StateFlow<Map<String, MissionProgress>> = repository.allMissionProgress
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyMap())

    val inventory: StateFlow<List<InventoryItem>> = repository.inventory
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val skills: StateFlow<List<Skill>> = repository.skills
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val achievements: StateFlow<List<Achievement>> = repository.achievements
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val settings: StateFlow<GameSettings> = repository.settings
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), GameSettings())

    val statistics: StateFlow<PlayerStatistics> = repository.statistics
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), PlayerStatistics())

    val dailyChallenge = repository.getDailyChallenge()
    val dailyRecord: StateFlow<com.example.data.local.DailyChallengeEntity?> = repository.dailyChallengeRecord
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    fun createAgent(callsign: String, name: String, avatarIndex: Int) {
        viewModelScope.launch {
            repository.updateAgentProfile(callsign, name, avatarIndex)
            hapticManager.tap(settings.value.hapticsEnabled)
            audioManager.playClick(settings.value.sfxVolume)
        }
    }

    fun completeTutorial() {
        viewModelScope.launch {
            repository.setTutorialCompleted(true)
            hapticManager.success(settings.value.hapticsEnabled)
            audioManager.playSuccess(settings.value.sfxVolume)
        }
    }

    fun toggleEquip(itemId: String, equip: Boolean) {
        viewModelScope.launch {
            repository.toggleEquipItem(itemId, equip)
            hapticManager.tap(settings.value.hapticsEnabled)
            audioManager.playClick(settings.value.sfxVolume)
        }
    }

    fun upgradeItem(itemId: String) {
        viewModelScope.launch {
            val success = repository.upgradeInventoryItem(itemId)
            if (success) {
                hapticManager.success(settings.value.hapticsEnabled)
                audioManager.playSuccess(settings.value.sfxVolume)
            } else {
                hapticManager.error(settings.value.hapticsEnabled)
                audioManager.playError(settings.value.sfxVolume)
            }
        }
    }

    fun unlockSkill(skillId: String) {
        viewModelScope.launch {
            val success = repository.unlockSkill(skillId)
            if (success) {
                hapticManager.success(settings.value.hapticsEnabled)
                audioManager.playLevelUp(settings.value.sfxVolume)
            } else {
                hapticManager.error(settings.value.hapticsEnabled)
                audioManager.playError(settings.value.sfxVolume)
            }
        }
    }

    fun updateSettings(newSettings: GameSettings) {
        viewModelScope.launch {
            repository.saveSettings(newSettings)
        }
    }

    fun resetAllProgress() {
        viewModelScope.launch {
            repository.resetAllProgress()
            hapticManager.heavyPulse(true)
            audioManager.playClick(1.0f)
        }
    }

    override fun onCleared() {
        super.onCleared()
        audioManager.release()
    }
}
