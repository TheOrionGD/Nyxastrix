package com.example.ui.screens.campaign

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
import com.example.domain.model.EvidenceItem
import com.example.ui.components.*
import com.example.ui.theme.*

@Composable
fun EvidenceBoardScreen(
    missionId: String,
    evidenceList: List<EvidenceItem>,
    onDiscoverEvidence: (id: String) -> Unit,
    onToggleKeyEvidence: (id: String, isKey: Boolean) -> Unit,
    onLaunchIntrusion: () -> Unit,
    onBack: () -> Unit
) {
    var selectedEvidence by remember { mutableStateOf<EvidenceItem?>(evidenceList.firstOrNull()) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Transparent)
    ) {
        NyxTopBar(
            title = "EVIDENCE BOARD",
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
                NyxHeaderTag(tag = "FORENSIC LOGS")
                val discoveredCount = evidenceList.count { it.isDiscovered }
                NyxBadge(
                    text = "$discoveredCount / ${evidenceList.size} DISCOVERED",
                    color = NyxSuccess,
                    textColor = NyxSuccess
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            // EVIDENCE ITEMS LIST
            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(evidenceList) { item ->
                    val isSelected = selectedEvidence?.id == item.id
                    EvidenceItemCard(
                        item = item,
                        isSelected = isSelected,
                        onClick = {
                            selectedEvidence = item
                            if (!item.isDiscovered) {
                                onDiscoverEvidence(item.id)
                            }
                        }
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // INSPECTION PANE
            selectedEvidence?.let { item ->
                NyxElevatedCard(
                    borderColor = if (item.isMarkedKeyEvidence) NyxWarning else NyxPrimary.copy(alpha = 0.5f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (item.isDiscovered) item.title else "ENCRYPTED EVIDENCE LOG",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontFamily = OrbitronFontFamily,
                                fontWeight = FontWeight.Bold,
                                color = if (item.isDiscovered) ColorTextPrimary else ColorTextMuted
                            )
                        )
                        if (item.isMarkedKeyEvidence) {
                            NyxBadge(text = "KEY EVIDENCE", color = ColorWarningOrange, textColor = ColorWarningOrange)
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    if (item.isDiscovered) {
                        Text(
                            text = "SOURCE: ${item.source}  //  TIMESTAMP: ${item.timestampStr}",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontFamily = ShareTechMonoFontFamily,
                                color = ColorNeonCyanBright
                            )
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = item.description,
                            style = MaterialTheme.typography.bodyMedium.copy(fontFamily = ShareTechMonoFontFamily, color = ColorTextSecondary)
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "RELEVANCE: ${item.relevance}",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontFamily = ShareTechMonoFontFamily,
                                fontWeight = FontWeight.Bold,
                                color = ColorNeonAcidGreen
                            )
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Row {
                            NyxButton(
                                text = if (item.isMarkedKeyEvidence) "UNPIN KEY" else "MARK AS KEY EVIDENCE",
                                onClick = { onToggleKeyEvidence(item.id, !item.isMarkedKeyEvidence) },
                                variant = if (item.isMarkedKeyEvidence) NyxButtonVariant.GHOST else NyxButtonVariant.WARNING
                            )
                        }
                    } else {
                        Text(
                            text = "Tap this record to probe frequency and decrypt sensor log.",
                            style = MaterialTheme.typography.bodyMedium.copy(fontFamily = ShareTechMonoFontFamily, color = ColorTextSecondary)
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        NyxButton(
                            text = "DECRYPT LOG",
                            onClick = { onDiscoverEvidence(item.id) },
                            variant = NyxButtonVariant.PRIMARY
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            NyxButton(
                text = "COMMENCE BREACH OPERATION",
                onClick = onLaunchIntrusion,
                variant = NyxButtonVariant.SUCCESS,
                modifier = Modifier.fillMaxWidth(),
                testTag = "evidence_launch_intrusion"
            )
        }
    }
}

@Composable
fun EvidenceItemCard(
    item: EvidenceItem,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    val borderColor = when {
        isSelected -> ColorNeonAcidGreen
        item.isMarkedKeyEvidence -> ColorWarningOrange
        item.isDiscovered -> ColorDeepPurpleHighlight
        else -> ColorDeepPurpleBorder
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(8.dp))
            .background(if (isSelected) ColorDeepPurpleElevated else ColorDeepPurpleVoid)
            .border(1.dp, borderColor, RoundedCornerShape(8.dp))
            .clickable { onClick() }
            .padding(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = if (item.isDiscovered) item.title else "[REDACTED] TELEMETRY PACKET",
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontFamily = OrbitronFontFamily,
                        fontWeight = FontWeight.Bold,
                        color = if (item.isDiscovered) ColorTextPrimary else ColorTextMuted
                    )
                )
                Text(
                    text = if (item.isDiscovered) "Source: ${item.source}" else "Frequency locked // Probe required",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontFamily = ShareTechMonoFontFamily,
                        color = if (item.isDiscovered) ColorTextSecondary else ColorTextDisabled
                    )
                )
            }

            if (item.isMarkedKeyEvidence) {
                NyxBadge(text = "KEY", color = ColorWarningOrange, textColor = ColorWarningOrange)
            } else if (item.isDiscovered) {
                NyxBadge(text = "LOGGED", color = NyxSuccess, textColor = NyxSuccess)
            } else {
                NyxBadge(text = "LOCKED", color = NyxTextMuted, textColor = NyxTextMuted)
            }
        }
    }
}
