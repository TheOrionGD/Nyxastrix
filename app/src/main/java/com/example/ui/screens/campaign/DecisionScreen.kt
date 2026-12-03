package com.example.ui.screens.campaign

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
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
import com.example.domain.model.DecisionOption
import com.example.domain.model.MissionDecision
import com.example.ui.components.*
import com.example.ui.theme.*

@Composable
fun DecisionScreen(
    decision: MissionDecision,
    selectedOption: DecisionOption?,
    onSelectOption: (DecisionOption) -> Unit,
    onConfirm: () -> Unit
) {
    val scrollState = rememberScrollState()
    val glass = LocalGlassColors.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Transparent)
    ) {
        NyxTopBar(title = "TACTICAL DILEMMA")

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp)
                .verticalScroll(scrollState),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Column {
                NyxHeaderTag(tag = "CRITICAL BRANCH POINT")

                Spacer(modifier = Modifier.height(10.dp))

                Text(
                    text = decision.dilemmaTitle.uppercase(),
                    style = MaterialTheme.typography.headlineMedium.copy(
                        fontFamily = OrbitronFontFamily,
                        fontWeight = FontWeight.Black,
                        color = glass.textPrimary
                    )
                )

                Spacer(modifier = Modifier.height(12.dp))

                NyxElevatedCard {
                    Text(
                        text = decision.narrativeContext,
                        style = MaterialTheme.typography.bodyMedium.copy(
                            fontFamily = ShareTechMonoFontFamily,
                            color = glass.textSecondary,
                            lineHeight = 22.sp
                        )
                    )
                }

                Spacer(modifier = Modifier.height(20.dp))

                Text(
                    text = "SELECT OPERATIONAL RESPONSE:",
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontFamily = OrbitronFontFamily,
                        fontWeight = FontWeight.Bold,
                        color = glass.secondaryAccent
                    )
                )

                Spacer(modifier = Modifier.height(10.dp))

                decision.options.forEach { option ->
                    val isSelected = selectedOption?.id == option.id
                    val borderColor = if (isSelected) glass.primaryAccent else glass.border

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 6.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(if (isSelected) glass.elevatedSurface else glass.surface)
                            .border(1.5.dp, borderColor, RoundedCornerShape(10.dp))
                            .clickable { onSelectOption(option) }
                            .padding(14.dp)
                            .testTag("decision_option_${option.id}")
                    ) {
                        Column {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = option.title.uppercase(),
                                    style = MaterialTheme.typography.titleMedium.copy(
                                        fontFamily = OrbitronFontFamily,
                                        fontWeight = FontWeight.Bold,
                                        color = if (isSelected) glass.primaryAccent else glass.textPrimary
                                    )
                                )
                                NyxBadge(
                                    text = "+${option.bonusXp} XP / +${option.bonusCredits} CR",
                                    color = if (isSelected) glass.primaryAccent else glass.secondaryAccent,
                                    textColor = if (isSelected) glass.primaryAccent else glass.secondaryAccent
                                )
                            }

                            Spacer(modifier = Modifier.height(6.dp))

                            Text(
                                text = option.narrativeChoice,
                                style = MaterialTheme.typography.bodyMedium.copy(fontFamily = ShareTechMonoFontFamily, color = glass.textPrimary)
                            )

                            Spacer(modifier = Modifier.height(4.dp))

                            Text(
                                text = "Outcome: ${option.consequenceSummary}",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontFamily = ShareTechMonoFontFamily,
                                    color = glass.textSecondary
                                )
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            NyxButton(
                text = "EXECUTE DECISION",
                onClick = onConfirm,
                variant = NyxButtonVariant.SUCCESS,
                enabled = selectedOption != null,
                modifier = Modifier.fillMaxWidth(),
                testTag = "confirm_decision_button"
            )
        }
    }
}
