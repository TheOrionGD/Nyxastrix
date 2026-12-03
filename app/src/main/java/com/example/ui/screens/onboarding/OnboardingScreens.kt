package com.example.ui.screens.onboarding

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.engine.HapticManager
import com.example.engine.TacticalNotificationManager
import com.example.ui.components.*
import com.example.ui.theme.*

@Composable
fun OnboardingFlow(
    onComplete: (callsign: String, name: String, avatarIndex: Int) -> Unit
) {
    val context = LocalContext.current
    val hapticManager = remember { HapticManager.getInstance(context) }
    val notificationManager = remember { TacticalNotificationManager.getInstance(context) }

    var step by remember { mutableIntStateOf(0) }
    var agentCallsign by remember { mutableStateOf("SPECTRE-7") }
    var agentName by remember { mutableStateOf("Agent Nyx") }
    var selectedAvatar by remember { mutableIntStateOf(0) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Transparent)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        when (step) {
            0 -> WelcomeStep(onNext = {
                hapticManager.click()
                step = 1
            })
            1 -> GameConceptStep(
                onNext = {
                    hapticManager.click()
                    step = 2
                },
                onBack = {
                    hapticManager.selectionChange()
                    step = 0
                }
            )
            2 -> CreateAgentStep(
                callsign = agentCallsign,
                name = agentName,
                avatarIndex = selectedAvatar,
                onCallsignChange = { agentCallsign = it },
                onNameChange = { agentName = it },
                onAvatarSelect = {
                    hapticManager.selectionChange()
                    selectedAvatar = it
                },
                onNext = {
                    hapticManager.click()
                    step = 3
                },
                onBack = {
                    hapticManager.selectionChange()
                    step = 1
                }
            )
            3 -> TutorialStep(
                onFinish = {
                    hapticManager.success()
                    notificationManager.postAgentEnlisted(agentCallsign.ifBlank { "RECRUIT-1" })
                    onComplete(agentCallsign, agentName, selectedAvatar)
                },
                onBack = {
                    hapticManager.selectionChange()
                    step = 2
                }
            )
        }
    }
}

@Composable
fun WelcomeStep(onNext: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp)
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        NyxHeaderTag(tag = "TACTICAL DIRECTIVE 001")

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(vertical = 32.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(90.dp)
                    .background(ColorDarkSlateElevated, RoundedCornerShape(20.dp))
                    .border(2.dp, ColorCyberTeal, RoundedCornerShape(20.dp)),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "NX",
                    style = MaterialTheme.typography.displayLarge.copy(
                        fontFamily = OrbitronFontFamily,
                        color = ColorOffWhite
                    )
                )
            }

            Spacer(modifier = Modifier.height(28.dp))

            Text(
                text = "NYXASTRIX",
                style = MaterialTheme.typography.displayMedium.copy(
                    fontFamily = OrbitronFontFamily,
                    fontWeight = FontWeight.Black,
                    letterSpacing = 4.sp,
                    color = ColorOffWhite
                )
            )

            Text(
                text = "THINK. ADAPT. SURVIVE.",
                style = MaterialTheme.typography.labelMedium.copy(
                    fontFamily = OrbitronFontFamily,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 2.sp,
                    color = ColorNeonGreen
                )
            )

            Spacer(modifier = Modifier.height(24.dp))

            // Typewriter style for sentence in get started page
            TypewriterText(
                text = "A high-stakes tactical intelligence and cybernetic investigation game. Infiltrate rogue neural networks, decode intercepted transmissions, uncover classified evidence, and outmaneuver emergent artificial sentience.",
                style = MaterialTheme.typography.bodyMedium.copy(
                    fontFamily = ShareTechMonoFontFamily,
                    fontSize = 14.sp,
                    lineHeight = 22.sp
                ),
                color = ColorRedTextSecondary,
                cursorColor = ColorRedTextPrimary,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(horizontal = 8.dp)
            )
        }

        NyxButton(
            text = "INITIALIZE PROTOCOL // GET STARTED",
            onClick = onNext,
            variant = NyxButtonVariant.PRIMARY,
            modifier = Modifier.fillMaxWidth(),
            testTag = "welcome_start_button"
        )
    }
}

@Composable
fun GameConceptStep(onNext: () -> Unit, onBack: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Column {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                NyxHeaderTag(tag = "INTELLIGENCE BRIEFING")
                NyxBadge(text = "STEP 2/4", color = NyxPrimary)
            }

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = "CORE GAMEPLAY PILLARS",
                style = MaterialTheme.typography.headlineMedium.copy(
                    fontFamily = OrbitronFontFamily,
                    fontWeight = FontWeight.Bold,
                    color = ColorNeonCyanBright
                )
            )

            Spacer(modifier = Modifier.height(20.dp))

            ConceptCard(
                number = "01",
                title = "CAMPAIGN OPERATIONS",
                desc = "Multi-chapter storylines containing tactical investigation, evidence correlation, and boss gateway breaches.",
                accentColor = ColorNeonCyan
            )

            Spacer(modifier = Modifier.height(12.dp))

            ConceptCard(
                number = "02",
                title = "PUZZLE ENGINE",
                desc = "Real-time Signal Decode, Packet Route graphs, volatile Memory Breaches, Transposition Ciphers, and simulated Terminal intrusions.",
                accentColor = ColorNeonAcidGreen
            )

            Spacer(modifier = Modifier.height(12.dp))

            ConceptCard(
                number = "03",
                title = "TACTICAL DECISIONS",
                desc = "Every mission presents divergent operational dilemmas. Your choices permanently alter rewards and strategic outcomes.",
                accentColor = ColorWarningOrange
            )

            Spacer(modifier = Modifier.height(12.dp))

            ConceptCard(
                number = "04",
                title = "RPG PROGRESSION",
                desc = "Level up your Agent, allocate points into 4 Skill Trees (Analysis, Tactics, Speed, Defense), and equip high-tier neural chips.",
                accentColor = ColorNeonCyanBright
            )
        }

        Spacer(modifier = Modifier.height(24.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            NyxButton(
                text = "BACK",
                onClick = onBack,
                variant = NyxButtonVariant.GHOST,
                modifier = Modifier.weight(1f)
            )
            NyxButton(
                text = "PROCEED",
                onClick = onNext,
                variant = NyxButtonVariant.SUCCESS,
                modifier = Modifier.weight(2f)
            )
        }
    }
}

@Composable
fun ConceptCard(
    number: String,
    title: String,
    desc: String,
    accentColor: Color
) {
    NyxElevatedCard(borderColor = accentColor.copy(alpha = 0.5f)) {
        Row(verticalAlignment = Alignment.Top) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(accentColor.copy(alpha = 0.15f))
                    .border(1.dp, accentColor, RoundedCornerShape(8.dp)),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = number,
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontFamily = OrbitronFontFamily,
                        fontWeight = FontWeight.Bold,
                        color = accentColor
                    )
                )
            }
            Spacer(modifier = Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontFamily = OrbitronFontFamily,
                        fontWeight = FontWeight.Bold,
                        color = ColorTextPrimary
                    )
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = desc,
                    style = MaterialTheme.typography.bodyMedium.copy(fontFamily = ShareTechMonoFontFamily, color = ColorTextSecondary)
                )
            }
        }
    }
}

@Composable
fun CreateAgentStep(
    callsign: String,
    name: String,
    avatarIndex: Int,
    onCallsignChange: (String) -> Unit,
    onNameChange: (String) -> Unit,
    onAvatarSelect: (Int) -> Unit,
    onNext: () -> Unit,
    onBack: () -> Unit
) {
    val focusManager = LocalFocusManager.current
    val avatars = listOf("ALPHA", "SPECTRE", "PHANTOM", "VALKYRIE")

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Column {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                NyxHeaderTag(tag = "AGENT REGISTRATION")
                NyxBadge(text = "STEP 3/4", color = ColorNeonCyan)
            }

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = "CREATE AGENT IDENTITY",
                style = MaterialTheme.typography.headlineMedium.copy(
                    fontFamily = OrbitronFontFamily,
                    fontWeight = FontWeight.Bold,
                    color = ColorNeonCyanBright
                )
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "Define your operative credentials. This identification will be stamped on all network incursions and leaderboard broadcasts.",
                style = MaterialTheme.typography.bodyMedium.copy(fontFamily = ShareTechMonoFontFamily, color = ColorTextSecondary)
            )

            Spacer(modifier = Modifier.height(24.dp))

            Text(
                text = "AGENT CALLSIGN",
                style = MaterialTheme.typography.labelMedium.copy(
                    fontFamily = OrbitronFontFamily,
                    color = ColorNeonCyanBright
                )
            )
            Spacer(modifier = Modifier.height(6.dp))
            OutlinedTextField(
                value = callsign,
                onValueChange = { if (it.length <= 16) onCallsignChange(it.uppercase()) },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("input_agent_callsign"),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = ColorNeonCyan,
                    unfocusedBorderColor = ColorBorder,
                    focusedTextColor = ColorTextPrimary,
                    unfocusedTextColor = ColorTextPrimary,
                    focusedContainerColor = ColorDeepPurpleDarkest,
                    unfocusedContainerColor = ColorDeepPurpleDarkest
                ),
                textStyle = MaterialTheme.typography.bodyLarge.copy(fontFamily = ShareTechMonoFontFamily),
                singleLine = true,
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next)
            )

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = "OPERATIVE NAME",
                style = MaterialTheme.typography.labelMedium.copy(
                    fontFamily = OrbitronFontFamily,
                    color = ColorNeonCyanBright
                )
            )
            Spacer(modifier = Modifier.height(6.dp))
            OutlinedTextField(
                value = name,
                onValueChange = { if (it.length <= 24) onNameChange(it) },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("input_agent_name"),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = ColorNeonCyan,
                    unfocusedBorderColor = ColorBorder,
                    focusedTextColor = ColorTextPrimary,
                    unfocusedTextColor = ColorTextPrimary,
                    focusedContainerColor = ColorDeepPurpleDarkest,
                    unfocusedContainerColor = ColorDeepPurpleDarkest
                ),
                textStyle = MaterialTheme.typography.bodyLarge.copy(fontFamily = ShareTechMonoFontFamily),
                singleLine = true,
                keyboardActions = KeyboardActions(onDone = { focusManager.clearFocus() })
            )

            Spacer(modifier = Modifier.height(24.dp))

            Text(
                text = "SELECT NEURAL AVATAR",
                style = MaterialTheme.typography.labelMedium.copy(
                    fontFamily = OrbitronFontFamily,
                    color = ColorNeonCyanBright
                )
            )
            Spacer(modifier = Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                avatars.forEachIndexed { index, tag ->
                    val isSelected = index == avatarIndex
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(10.dp))
                            .background(if (isSelected) ColorNeonCyan.copy(alpha = 0.2f) else ColorElevatedSurface)
                            .border(
                                1.5.dp,
                                if (isSelected) ColorNeonCyan else ColorBorder,
                                RoundedCornerShape(10.dp)
                            )
                            .clickable { onAvatarSelect(index) }
                            .padding(vertical = 14.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = "N-${index + 1}",
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontFamily = OrbitronFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isSelected) ColorNeonAcidGreen else ColorTextPrimary
                                )
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = tag,
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontFamily = ShareTechMonoFontFamily,
                                    color = if (isSelected) ColorTextPrimary else ColorTextMuted
                                ),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            NyxButton(
                text = "BACK",
                onClick = onBack,
                variant = NyxButtonVariant.GHOST,
                modifier = Modifier.weight(1f)
            )
            NyxButton(
                text = "CONFIRM IDENTITY",
                onClick = onNext,
                variant = NyxButtonVariant.PRIMARY,
                modifier = Modifier.weight(2f),
                enabled = callsign.isNotBlank() && name.isNotBlank()
            )
        }
    }
}

@Composable
fun TutorialStep(onFinish: () -> Unit, onBack: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Column {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                NyxHeaderTag(tag = "FIELD PROTOCOL TUTORIAL")
                NyxBadge(text = "STEP 4/4", color = ColorNeonAcidGreen)
            }

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = "SYSTEM TUTORIAL",
                style = MaterialTheme.typography.headlineMedium.copy(
                    fontFamily = OrbitronFontFamily,
                    fontWeight = FontWeight.Bold,
                    color = ColorNeonCyanBright
                )
            )

            Spacer(modifier = Modifier.height(18.dp))

            NyxElevatedCard {
                Text(
                    text = "INVESTIGATION & EVIDENCE",
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontFamily = OrbitronFontFamily,
                        fontWeight = FontWeight.Bold,
                        color = ColorNeonAcidGreen
                    )
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "Before cracking a node, inspect telemetry logs and sensor nodes on the Evidence Board. Discovering all logs awards massive bonus XP and reveals hidden puzzle shortcuts.",
                    style = MaterialTheme.typography.bodyMedium.copy(fontFamily = ShareTechMonoFontFamily, color = ColorTextSecondary)
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            NyxElevatedCard {
                Text(
                    text = "DETERMINISTIC SCORING",
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontFamily = OrbitronFontFamily,
                        fontWeight = FontWeight.Bold,
                        color = ColorWarningOrange
                    )
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "Scores are calculated deterministically from Base Score + Accuracy Bonus + Speed Bonus - Mistake Penalties - Hint Deductions. Achieving 3 Stars requires precision and zero false attempts.",
                    style = MaterialTheme.typography.bodyMedium.copy(fontFamily = ShareTechMonoFontFamily, color = ColorTextSecondary)
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            NyxElevatedCard {
                Text(
                    text = "CREDITS & SKILL TREE",
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontFamily = OrbitronFontFamily,
                        fontWeight = FontWeight.Bold,
                        color = ColorNeonCyanBright
                    )
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "Spend earned Credits in the Skill Tree to unlock operational perks like Pattern Recognition and Firewall Hardening, or upgrade your equipped Cyberdeck Mk.I in the Inventory.",
                    style = MaterialTheme.typography.bodyMedium.copy(fontFamily = ShareTechMonoFontFamily, color = ColorTextSecondary)
                )
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            NyxButton(
                text = "BACK",
                onClick = onBack,
                variant = NyxButtonVariant.GHOST,
                modifier = Modifier.weight(1f)
            )
            NyxButton(
                text = "ENTER COMMAND CENTER",
                onClick = onFinish,
                variant = NyxButtonVariant.SUCCESS,
                modifier = Modifier.weight(2f),
                testTag = "tutorial_finish_button"
            )
        }
    }
}
