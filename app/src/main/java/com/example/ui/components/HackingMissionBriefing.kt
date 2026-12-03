package com.example.ui.components

import androidx.compose.animation.core.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.engine.HackingSoundEffectsManager
import com.example.ui.theme.*
import kotlinx.coroutines.delay

/**
 * ============================================================================
 * NARRATIVE-DRIVEN MISSION BRIEFING SYSTEM
 *
 * Displays mission intelligence with an atmospheric retro-futuristic 'typewriter'
 * effect before operatives enter the HackingTerminal.
 * Features:
 * - Real-time streaming character cadence with tactile mechanical typewriter audio
 * - Blinking cursor animation and skip telemetry affordance
 * - Cyberpunk classification clearance, threat assessment, and objective telemetry
 * - Full multi-lingual translation support
 * ============================================================================
 */
@Composable
fun HackingMissionBriefing(
    protocol: HackingProtocol,
    language: CyberLanguage,
    onStartBreach: () -> Unit,
    modifier: Modifier = Modifier,
    soundManager: HackingSoundEffectsManager = remember { HackingSoundEffectsManager.getInstance() }
) {
    val fullBriefingText = remember(protocol, language) {
        when (protocol.protocolId) {
            "proto_01_mono" -> when (language) {
                CyberLanguage.JA -> "作戦指令 // 区画04回線侵入:\n変電所07において露出したサブキャリア中継器を検知。防衛ノードの追跡カウンターメジャーが発動する前に、ストリーム・アルファをマトリクス回路へ正確にバイパスせよ。"
                CyberLanguage.ES -> "INFORME DE MISIÓN // INTRUSIÓN SECTOR 04:\nDetectada derivación de subportadora expuesta en Subestación 7. Enrute el flujo ALPHA a través de la matriz de conductos antes de que las contramedidas de red inicien el bloqueo."
                CyberLanguage.DE -> "MISSIONS-BRIEFING // SEKTOR 04 KANAL-DURCHBRUCH:\nOffene Sub-Trägerfrequenz in Unterstation 7 identifiziert. Leiten Sie Stream ALPHA durch die Verbindungsmatrix, bevor die Gegenmaßnahmen der Verteidigungsknoten die Sperre einleiten."
                else -> "OPERATIVE BRIEFING // SECTOR 04 CONDUIT BREACH:\nAutomated subnet scan detected an exposed sub-carrier relay in Substation 7. Route Stream Alpha through the junction matrix before defense node countermeasures initiate trace lockout."
            }
            "proto_02_dual" -> when (language) {
                CyberLanguage.JA -> "戦術情報 // 二相高調波インターセプト:\nレッドセクターの軍用ブラックアイスが二重周波数の暗号化搬送波を送信中。交差ジャンクション配列を介してアルファおよびベータの両ストリームを同時に整列させ、マスター暗号トークンを合成せよ。"
                CyberLanguage.ES -> "INTELIGENCIA TÁCTICA // INTERCEPTACIÓN ARMÓNICA DUAL:\nEl ICE militar de Red Sector transmite portadoras cifradas de doble frecuencia. Alinee los flujos ALPHA y BETA simultáneamente para sintetizar el token criptográfico maestro."
                CyberLanguage.DE -> "TAKTIK-INTEL // DUAL-PHASEN-HARMONIK-ABFANG:\nMilitärisches ICE im Roten Sektor sendet doppelfrequente Trägerwellen. Richten Sie Alpha und Beta synchron durch die Kreuzung aus, um das kryptografische Master-Token zu generieren."
                else -> "TACTICAL INTEL // DUAL-PHASE HARMONIC INTERCEPT:\nRed Sector Blacksite military ICE is broadcasting dual-frequency encrypted carrier waves. Align both Alpha and Beta streams concurrently across the cross-junction array to synthesize the master cryptographic token."
            }
            else -> when (language) {
                CyberLanguage.JA -> "最高機密 // クォンタム・ルート突破:\n警戒せよ工作員。NYXASTRIXメインフレームの神経意識コアにアクセス中である。3つの非同期量子ストリームが位相極性反転ゲートを同時に通過しなければならない。時間制限は極めて厳格である。侵入を開始せよ。"
                CyberLanguage.ES -> "PROTOCOLO BLACK-ICE // RAÍZ CUÁNTICA RAÍZ:\nPrecaución Operativo. Accediendo al núcleo de conciencia neuronal de NYXASTRIX. Tres flujos cuánticos asíncronos deben atravesar compuertas inversoras simultáneamente. Conexión iniciada."
                CyberLanguage.DE -> "BLACK-ICE PROTOKOLL // QUANTEN-ROOT-DURCHBRUCH:\nVorsicht Agent. Sie greifen auf den neuronalen Bewusstseinskern von NYXASTRIX zu. Drei asynchrone Quantenströme müssen gleichzeitig Phasen-Inverter passieren. Starten Sie den Terminal-Durchbruch."
                else -> "BLACK-ICE PROTOCOL // TRIPLE CIPHER QUANTUM ROOT:\nCaution Operative. You are accessing the neural consciousness core of the NYXASTRIX mainframe. Three asynchronous quantum streams must traverse polarity phase inverters simultaneously. Time is strictly limited. Initiate terminal breach."
            }
        }
    }

    var displayedCharCount by remember(fullBriefingText) { mutableIntStateOf(0) }
    var isStreamingComplete by remember(fullBriefingText) { mutableStateOf(false) }

    // Typewriter effect coroutine loop
    LaunchedEffect(fullBriefingText) {
        displayedCharCount = 0
        isStreamingComplete = false
        val totalLength = fullBriefingText.length

        for (i in 1..totalLength) {
            displayedCharCount = i
            if (i % 3 == 0) {
                soundManager.playTypewriterClick()
            }
            delay(18L)
        }
        isStreamingComplete = true
    }

    // Blinking cursor infinite transition
    val cursorTransition = rememberInfiniteTransition(label = "briefing_cursor")
    val cursorAlpha by cursorTransition.animateFloat(
        initialValue = 1f,
        targetValue = 0f,
        animationSpec = infiniteRepeatable(
            animation = tween(400, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "cursor_blink"
    )

    Surface(
        modifier = modifier
            .fillMaxSize()
            .testTag("hacking_mission_briefing"),
        color = NeonGlitchColors.VoidBlack,
        shape = RoundedCornerShape(8.dp),
        border = BorderStroke(1.5.dp, NeonGlitchColors.ElectricCyan)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // HEADER BAR: Clearance & Threat Level
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    NeonGlitchBadge(
                        text = CyberStrings.get("clearance", language),
                        color = NeonGlitchColors.NeonAmber
                    )
                    Text(
                        text = protocol.codeName,
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontFamily = OrbitronFontFamily,
                            fontWeight = FontWeight.Black,
                            color = NeonGlitchColors.ElectricCyanBright,
                            letterSpacing = 1.sp
                        )
                    )
                }

                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    color = NeonGlitchColors.VoidSurface,
                    shape = RoundedCornerShape(4.dp),
                    border = BorderStroke(1.dp, NeonGlitchColors.BorderSubtle)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "${CyberStrings.get("threat_assessment", language)}: ${
                                when (protocol.gridSize) {
                                    3 -> "MODERATE [TIER-1]"
                                    4 -> if (protocol.streams.size >= 3) "EXTREME [BLACK-ICE]" else "HIGH [TIER-2]"
                                    else -> "MAXIMUM SEC-LOCK"
                                }
                            }",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontFamily = ShareTechMonoFontFamily,
                                fontWeight = FontWeight.Bold,
                                color = if (protocol.streams.size >= 3) NeonGlitchColors.CyberDanger else NeonGlitchColors.NeonAcidGreen,
                                fontSize = 12.sp
                            )
                        )

                        Text(
                            text = "LIMIT: ${protocol.timeLimitSeconds}s",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontFamily = OrbitronFontFamily,
                                fontWeight = FontWeight.Bold,
                                color = NeonGlitchColors.ElectricCyanBright,
                                fontSize = 12.sp
                            )
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // TYPEWRITER NARRATIVE TEXT BOX
            Surface(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                color = NeonGlitchColors.VoidDarkest,
                shape = RoundedCornerShape(6.dp),
                border = BorderStroke(1.dp, NeonGlitchColors.BorderGlow.copy(alpha = 0.5f))
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(14.dp),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = ">> ${CyberStrings.get("mission_briefing", language)}",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontFamily = ShareTechMonoFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White,
                                    letterSpacing = 1.sp,
                                    fontSize = 12.sp
                                )
                            )

                            if (!isStreamingComplete) {
                                Text(
                                    text = "⚡ " + CyberStrings.get("skip_briefing", language),
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontFamily = ShareTechMonoFontFamily,
                                        fontWeight = FontWeight.Bold,
                                        color = NeonGlitchColors.NeonAmber,
                                        fontSize = 11.sp
                                    ),
                                    modifier = Modifier
                                        .clickable {
                                            displayedCharCount = fullBriefingText.length
                                            isStreamingComplete = true
                                        }
                                        .padding(horizontal = 6.dp, vertical = 2.dp)
                                        .testTag("skip_briefing_button")
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        // Typewriter text content
                        val currentText = fullBriefingText.take(displayedCharCount)
                        Text(
                            text = currentText + if (!isStreamingComplete) "█" else "",
                            style = MaterialTheme.typography.bodyMedium.copy(
                                fontFamily = ShareTechMonoFontFamily,
                                color = Color.White,
                                fontSize = 15.sp,
                                lineHeight = 24.sp,
                                letterSpacing = 0.5.sp
                            ),
                            modifier = Modifier.testTag("typewriter_briefing_text")
                        )
                    }

                    // TACTICAL OBJECTIVE TELEMETRY
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        color = NeonGlitchColors.VoidContainer.copy(alpha = 0.5f),
                        shape = RoundedCornerShape(4.dp),
                        border = BorderStroke(1.dp, NeonGlitchColors.BorderSubtle)
                    ) {
                        Column(modifier = Modifier.padding(10.dp)) {
                            Text(
                                text = CyberStrings.get("primary_objective", language),
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontFamily = ShareTechMonoFontFamily,
                                    color = Color.White.copy(alpha = 0.75f),
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                            )
                            Text(
                                text = protocol.description.uppercase(),
                                style = MaterialTheme.typography.bodySmall.copy(
                                    fontFamily = ShareTechMonoFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    color = NeonGlitchColors.NeonAcidGreenBright,
                                    fontSize = 13.sp
                                )
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // BOTTOM ACTION BAR: Launch Jack-In Breach
            NeonGlitchButton(
                text = CyberStrings.get("jack_in", language),
                onClick = onStartBreach,
                color = NeonGlitchColors.NeonGreen,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp),
                testTag = "jack_in_button"
            )
        }
    }
}
