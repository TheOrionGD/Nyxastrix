package com.example.ui.screens.campaign

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.content.GameContent
import com.example.domain.model.CampaignChapter
import com.example.domain.model.Mission
import com.example.domain.model.MissionProgress
import com.example.domain.model.MissionStatus
import com.example.ui.components.*
import com.example.ui.theme.*

@Composable
fun ChapterMapScreen(
    missionProgress: Map<String, MissionProgress>,
    onSelectMission: (missionId: String) -> Unit,
    onBack: () -> Unit
) {
    val chapters = GameContent.CHAPTERS
    val allMissions = GameContent.MISSIONS
    var selectedChapterId by remember { mutableStateOf(chapters.first().id) }
    val glass = LocalGlassColors.current

    val currentChapter = chapters.find { it.id == selectedChapterId } ?: chapters.first()
    val chapterMissions = allMissions.filter { it.chapterId == selectedChapterId }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Transparent)
    ) {
        NyxTopBar(
            title = "CAMPAIGN SECTORS",
            onBackClick = onBack
        )

        // CHAPTER TABS (Row)
        LazyRow(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 12.dp, horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(chapters) { chapter ->
                val isSelected = chapter.id == selectedChapterId
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(if (isSelected) glass.primaryAccent else glass.surface)
                        .border(
                            1.dp,
                            if (isSelected) glass.borderHighlight else glass.border,
                            RoundedCornerShape(8.dp)
                        )
                        .clickable { selectedChapterId = chapter.id }
                        .padding(horizontal = 14.dp, vertical = 8.dp)
                ) {
                    Text(
                        text = "CH. 0${chapter.number}",
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontFamily = OrbitronFontFamily,
                            fontWeight = FontWeight.Bold,
                            color = if (isSelected) glass.buttonText else glass.textSecondary
                        )
                    )
                }
            }
        }

        // CHAPTER HEADER INFO
        Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "${currentChapter.title} // ${currentChapter.codename.uppercase()}",
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontFamily = OrbitronFontFamily,
                        fontWeight = FontWeight.Bold,
                        color = glass.textPrimary
                    )
                )
                if (currentChapter.number > 1) {
                    NyxBadge(text = "RESTRICTED", color = glass.secondaryAccent, textColor = glass.secondaryAccent)
                } else {
                    NyxBadge(text = "UNLOCKED", color = glass.primaryAccent, textColor = glass.primaryAccent)
                }
            }
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = currentChapter.description,
                style = MaterialTheme.typography.bodyMedium.copy(fontFamily = ShareTechMonoFontFamily, color = glass.textSecondary)
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        // MISSIONS LIST
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            contentPadding = PaddingValues(bottom = 32.dp)
        ) {
            items(chapterMissions) { mission ->
                val progress = missionProgress[mission.id]
                val status = progress?.status ?: if (mission.id == "m01_01") MissionStatus.AVAILABLE else MissionStatus.LOCKED
                val isClickable = status != MissionStatus.LOCKED

                MissionCard(
                    mission = mission,
                    status = status,
                    stars = progress?.stars ?: 0,
                    score = progress?.score ?: 0,
                    onClick = { if (isClickable) onSelectMission(mission.id) }
                )
            }
        }
    }
}

@Composable
fun MissionCard(
    mission: Mission,
    status: MissionStatus,
    stars: Int,
    score: Int,
    onClick: () -> Unit
) {
    val glass = LocalGlassColors.current
    val isLocked = status == MissionStatus.LOCKED
    val isCompleted = status == MissionStatus.COMPLETED || status == MissionStatus.PERFECT

    val borderColor = when (status) {
        MissionStatus.PERFECT -> glass.primaryAccent
        MissionStatus.COMPLETED -> glass.secondaryAccent
        MissionStatus.AVAILABLE -> glass.primaryAccent
        MissionStatus.IN_PROGRESS -> glass.secondaryAccent
        MissionStatus.LOCKED -> glass.border
    }

    val bgColor = if (isLocked) glass.surface.copy(alpha = 0.5f) else glass.elevatedSurface

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .border(1.dp, borderColor, RoundedCornerShape(10.dp))
            .clickable(enabled = !isLocked) { onClick() }
            .testTag("mission_card_${mission.id}"),
        colors = CardDefaults.cardColors(containerColor = bgColor)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "OP 0${mission.missionNumber}",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = ShareTechMonoFontFamily,
                            fontWeight = FontWeight.Bold,
                            color = if (isLocked) glass.textMuted else glass.secondaryAccent
                        )
                    )
                    if (mission.isBoss) {
                        Spacer(modifier = Modifier.width(8.dp))
                        NyxBadge(text = "BOSS GATEWAY", color = glass.primaryAccent, textColor = glass.primaryAccent)
                    }
                }

                when (status) {
                    MissionStatus.PERFECT -> NyxBadge(text = "PERFECT ★★★", color = glass.primaryAccent, textColor = glass.primaryAccent)
                    MissionStatus.COMPLETED -> NyxBadge(text = "CLEARED ★".repeat(stars), color = glass.secondaryAccent, textColor = glass.secondaryAccent)
                    MissionStatus.AVAILABLE -> NyxBadge(text = "AVAILABLE", color = glass.primaryAccent, textColor = glass.primaryAccent)
                    MissionStatus.IN_PROGRESS -> NyxBadge(text = "ACTIVE", color = glass.secondaryAccent, textColor = glass.secondaryAccent)
                    MissionStatus.LOCKED -> NyxBadge(text = "LOCKED", color = glass.textMuted, textColor = glass.textMuted)
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = mission.title.uppercase(),
                style = MaterialTheme.typography.titleMedium.copy(
                    fontFamily = OrbitronFontFamily,
                    fontWeight = FontWeight.Bold,
                    color = if (isLocked) glass.textMuted else glass.textPrimary
                )
            )

            Text(
                text = mission.subtitle,
                style = MaterialTheme.typography.bodyMedium.copy(
                    fontFamily = ShareTechMonoFontFamily,
                    color = if (isLocked) glass.textDisabled else glass.textSecondary
                )
            )

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                ThreatBadge(threatLevel = mission.threatLevel)

                if (isCompleted && score > 0) {
                    Text(
                        text = "SCORE: $score",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = ShareTechMonoFontFamily,
                            fontWeight = FontWeight.Bold,
                            color = glass.primaryAccent
                        )
                    )
                } else if (!isLocked) {
                    Text(
                        text = "+${mission.xpReward} XP",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = ShareTechMonoFontFamily,
                            fontWeight = FontWeight.Bold,
                            color = glass.secondaryAccent
                        )
                    )
                }
            }
        }
    }
}
