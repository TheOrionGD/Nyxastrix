package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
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
import com.example.domain.model.Achievement
import com.example.ui.components.*
import com.example.ui.theme.*

@Composable
fun AchievementsScreen(
    achievements: List<Achievement>,
    onBack: () -> Unit
) {
    var selectedFilter by remember { mutableIntStateOf(0) } // 0: All, 1: Unlocked, 2: Locked

    val unlockedCount = achievements.count { it.isUnlocked }
    val filteredList = when (selectedFilter) {
        1 -> achievements.filter { it.isUnlocked }
        2 -> achievements.filter { !it.isUnlocked }
        else -> achievements
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Transparent)
    ) {
        NyxTopBar(
            title = "ACHIEVEMENTS",
            onBackClick = onBack
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                NyxHeaderTag(tag = "FIELD ACCOMPLISHMENTS")
                NyxBadge(
                    text = "$unlockedCount / ${achievements.size} UNLOCKED",
                    color = NyxSuccess,
                    textColor = NyxSuccess
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            // FILTER TABS
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf("ALL (${achievements.size})", "UNLOCKED ($unlockedCount)", "LOCKED (${achievements.size - unlockedCount})")
                    .forEachIndexed { index, label ->
                        val isSelected = selectedFilter == index
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(8.dp))
                                .background(if (isSelected) NyxPrimary else NyxElevatedSurface)
                                .border(1.dp, if (isSelected) NyxPrimaryBright else NyxBorder, RoundedCornerShape(8.dp))
                                .clickable { selectedFilter = index }
                                .padding(vertical = 10.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontFamily = OrbitronFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isSelected) ColorDeepPurpleDarkest else ColorTextSecondary
                                )
                            )
                        }
                    }
            }

            Spacer(modifier = Modifier.height(14.dp))

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                contentPadding = PaddingValues(bottom = 24.dp)
            ) {
                items(filteredList) { ach ->
                    AchievementCard(achievement = ach)
                }
            }
        }
    }
}

@Composable
fun AchievementCard(achievement: Achievement) {
    val borderColor = if (achievement.isUnlocked) ColorNeonAcidGreen else ColorDeepPurpleBorder

    NyxElevatedCard(borderColor = borderColor) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = achievement.title,
                style = MaterialTheme.typography.titleMedium.copy(
                    fontFamily = OrbitronFontFamily,
                    fontWeight = FontWeight.Bold,
                    color = if (achievement.isUnlocked) ColorTextPrimary else ColorTextMuted
                )
            )
            if (achievement.isUnlocked) {
                NyxBadge(text = "UNLOCKED", color = ColorNeonAcidGreen, textColor = ColorNeonAcidGreen)
            } else {
                NyxBadge(text = "LOCKED", color = ColorTextMuted, textColor = ColorTextMuted)
            }
        }

        Spacer(modifier = Modifier.height(6.dp))

        Text(
            text = achievement.description,
            style = MaterialTheme.typography.bodyMedium.copy(
                fontFamily = ShareTechMonoFontFamily,
                color = if (achievement.isUnlocked) ColorTextSecondary else ColorTextDisabled
            )
        )

        Spacer(modifier = Modifier.height(10.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "REWARD: +${achievement.rewardXp} XP  /  +${achievement.rewardCredits} CR",
                style = MaterialTheme.typography.labelSmall.copy(
                    fontFamily = ShareTechMonoFontFamily,
                    fontWeight = FontWeight.Bold,
                    color = ColorWarningOrange
                )
            )
            Text(
                text = "[${achievement.iconCategory}]",
                style = MaterialTheme.typography.labelSmall.copy(
                    fontFamily = ShareTechMonoFontFamily,
                    color = ColorNeonCyanDim
                )
            )
        }
    }
}
