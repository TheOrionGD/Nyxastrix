package com.example.ui.screens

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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.domain.model.Skill
import com.example.domain.model.SkillCategory
import com.example.ui.components.*
import com.example.ui.theme.*

@Composable
fun SkillsScreen(
    skills: List<Skill>,
    playerCredits: Int,
    onUnlockSkill: (skillId: String) -> Unit,
    onBack: () -> Unit
) {
    var selectedCategory by remember { mutableStateOf(SkillCategory.ANALYSIS) }
    var skillToUnlock by remember { mutableStateOf<Skill?>(null) }
    val glass = LocalGlassColors.current

    val filteredSkills = skills.filter { it.category == selectedCategory }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Transparent)
    ) {
        NyxTopBar(
            title = "NEURAL SKILL TREE",
            credits = playerCredits,
            onBackClick = onBack
        )

        // CATEGORY TABS
        LazyRow(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 12.dp, horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(SkillCategory.values()) { cat ->
                val isSelected = cat == selectedCategory
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(if (isSelected) glass.primaryAccent else glass.surface)
                        .border(
                            1.dp,
                            if (isSelected) glass.borderHighlight else glass.border,
                            RoundedCornerShape(8.dp)
                        )
                        .clickable { selectedCategory = cat }
                        .padding(horizontal = 14.dp, vertical = 8.dp)
                ) {
                    Text(
                        text = cat.label,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = OrbitronFontFamily,
                            fontWeight = FontWeight.Bold,
                            color = if (isSelected) glass.buttonText else glass.textSecondary
                        )
                    )
                }
            }
        }

        // SKILLS LIST FOR SELECTED CATEGORY
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            contentPadding = PaddingValues(bottom = 32.dp)
        ) {
            items(filteredSkills) { skill ->
                val canAfford = playerCredits >= skill.costCredits
                val hasPrereq = skill.prerequisiteId == null || skills.find { it.id == skill.prerequisiteId }?.isUnlocked == true
                val canUnlock = !skill.isUnlocked && canAfford && hasPrereq

                SkillCard(
                    skill = skill,
                    canUnlock = canUnlock,
                    hasPrereq = hasPrereq,
                    onUnlockClick = { skillToUnlock = skill }
                )
            }
        }

        // CONFIRMATION DIALOG
        skillToUnlock?.let { skill ->
            AlertDialog(
                onDismissRequest = { skillToUnlock = null },
                containerColor = glass.surface,
                titleContentColor = glass.primaryAccent,
                textContentColor = glass.textSecondary,
                title = { Text("UNLOCK ${skill.name.uppercase()}", fontFamily = OrbitronFontFamily, fontWeight = FontWeight.Bold, color = glass.primaryAccent) },
                text = {
                    Column {
                        Text(skill.description, fontFamily = ShareTechMonoFontFamily, color = glass.textSecondary)
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "Effect: ${skill.effectDescription}",
                            style = MaterialTheme.typography.labelSmall.copy(fontFamily = ShareTechMonoFontFamily, fontWeight = FontWeight.Bold, color = glass.secondaryAccent)
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "Cost: ${skill.costCredits} Credits (Current: $playerCredits)",
                            style = MaterialTheme.typography.labelSmall.copy(fontFamily = ShareTechMonoFontFamily, color = glass.primaryAccent)
                        )
                    }
                },
                confirmButton = {
                    NyxButton(
                        text = "CONFIRM UPGRADE",
                        onClick = {
                            onUnlockSkill(skill.id)
                            skillToUnlock = null
                        },
                        variant = NyxButtonVariant.SUCCESS
                    )
                },
                dismissButton = {
                    NyxButton(
                        text = "CANCEL",
                        onClick = { skillToUnlock = null },
                        variant = NyxButtonVariant.GHOST
                    )
                }
            )
        }
    }
}

@Composable
fun SkillCard(
    skill: Skill,
    canUnlock: Boolean,
    hasPrereq: Boolean,
    onUnlockClick: () -> Unit
) {
    val glass = LocalGlassColors.current
    val borderColor = when {
        skill.isUnlocked -> glass.primaryAccent.copy(alpha = 0.6f)
        canUnlock -> glass.borderHighlight
        else -> glass.border
    }

    NyxElevatedCard(borderColor = borderColor) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .weight(1f, fill = false)
                    .padding(end = 8.dp)
            ) {
                NyxBadge(
                    text = "TIER ${skill.tier}",
                    color = if (skill.isUnlocked) glass.primaryAccent else glass.borderHighlight
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = skill.name.uppercase(),
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontFamily = OrbitronFontFamily,
                        fontWeight = FontWeight.Bold,
                        color = glass.textPrimary
                    ),
                    maxLines = 1,
                    overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis
                )
            }

            if (skill.isUnlocked) {
                NyxBadge(text = "ACTIVE", color = glass.primaryAccent, textColor = glass.primaryAccent)
            } else {
                Text(
                    text = "${skill.costCredits} CR",
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontFamily = ShareTechMonoFontFamily,
                        fontWeight = FontWeight.Bold,
                        color = glass.secondaryAccent
                    )
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = skill.description,
            style = MaterialTheme.typography.bodyMedium.copy(color = glass.textSecondary)
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = "PASSIVE: ${skill.effectDescription}",
            style = MaterialTheme.typography.labelSmall.copy(
                fontFamily = ShareTechMonoFontFamily,
                fontWeight = FontWeight.Bold,
                color = if (skill.isUnlocked) glass.primaryAccent else glass.secondaryAccent
            )
        )

        if (!skill.isUnlocked) {
            Spacer(modifier = Modifier.height(12.dp))
            if (!hasPrereq) {
                Text(
                    text = "LOCKED: Requires previous tier skill unlocked.",
                    style = MaterialTheme.typography.labelSmall.copy(color = glass.textDisabled)
                )
            } else {
                NyxButton(
                    text = "UNLOCK FOR ${skill.costCredits} CR",
                    onClick = onUnlockClick,
                    variant = if (canUnlock) NyxButtonVariant.PRIMARY else NyxButtonVariant.GHOST,
                    enabled = canUnlock,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}
