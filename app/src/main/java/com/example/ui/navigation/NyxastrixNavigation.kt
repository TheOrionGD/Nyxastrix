package com.example.ui.navigation

import androidx.activity.compose.BackHandler
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.domain.model.PuzzleType
import com.example.domain.model.ThreatLevel
import com.example.engine.ScoringEngine
import com.example.ui.components.space.SpaceParticleBackground
import com.example.ui.screens.*
import com.example.ui.screens.campaign.*
import com.example.ui.screens.onboarding.OnboardingFlow
import com.example.ui.screens.puzzle.PuzzleScreen
import com.example.ui.theme.AnimationIntensity
import com.example.ui.theme.LocalAppearancePreferences
import com.example.ui.theme.NyxBackground
import com.example.ui.viewmodel.CampaignViewModel
import com.example.ui.viewmodel.GameViewModel
import com.example.ui.viewmodel.PuzzleViewModel

enum class NyxScreen {
    SPLASH,
    ONBOARDING,
    MAIN_HUB,
    CAMPAIGN_MAP,
    MISSION_BRIEFING,
    EVIDENCE_BOARD,
    PUZZLE_ACTIVE,
    DECISION,
    MISSION_RESULT,
    QUICK_OPS,
    DAILY_CHALLENGE,
    HACKING_TERMINAL,
    AGENT,
    SKILLS,
    INVENTORY,
    ACHIEVEMENTS,
    LEADERBOARD,
    SETTINGS
}

@Composable
fun NyxastrixApp(
    gameViewModel: GameViewModel = viewModel(),
    campaignViewModel: CampaignViewModel = viewModel(),
    puzzleViewModel: PuzzleViewModel = viewModel()
) {
    val playerProfile by gameViewModel.playerProfile.collectAsState()
    val missionProgress by gameViewModel.missionProgressMap.collectAsState()
    val inventory by gameViewModel.inventory.collectAsState()
    val skills by gameViewModel.skills.collectAsState()
    val achievements by gameViewModel.achievements.collectAsState()
    val settings by gameViewModel.settings.collectAsState()
    val statistics by gameViewModel.statistics.collectAsState()
    val dailyChallenge = gameViewModel.dailyChallenge
    val dailyRecord by gameViewModel.dailyRecord.collectAsState()

    val context = androidx.compose.ui.platform.LocalContext.current
    val gameStateViewModel: com.example.ui.viewmodel.GameStateViewModel = viewModel(
        factory = com.example.ui.viewmodel.GameStateViewModel.Factory(context)
    )

    // Tracks Application Lifecycle (Foreground/Background) and triggers pause/resume on GameStateViewModel
    val gameLifecycleObserver = com.example.engine.rememberGameLifecycleObserver(
        gameStateViewModel = gameStateViewModel
    )

    val activeMission by campaignViewModel.activeMission.collectAsState()
    val tacticalIntel by campaignViewModel.tacticalIntel.collectAsState()
    val activeEvidence by campaignViewModel.activeEvidence.collectAsState()
    val activeDecision by campaignViewModel.activeDecision.collectAsState()
    val selectedDecisionOption by campaignViewModel.selectedDecisionOption.collectAsState()

    var currentScreen by remember {
        mutableStateOf(if (playerProfile.isTutorialCompleted) NyxScreen.MAIN_HUB else NyxScreen.ONBOARDING)
    }
    var previousScreen by remember { mutableStateOf(NyxScreen.MAIN_HUB) }

    // Last completed puzzle result holders for result screen
    var lastScoreResult by remember { mutableStateOf<ScoringEngine.ScoreBreakdown?>(null) }
    var lastXpEarned by remember { mutableIntStateOf(0) }
    var lastCreditsEarned by remember { mutableIntStateOf(0) }

    var lastNavTimestamp by remember { mutableLongStateOf(0L) }

    fun navigateTo(screen: NyxScreen) {
        val now = System.currentTimeMillis()
        if (now - lastNavTimestamp < 220L && screen == currentScreen) {
            return
        }
        lastNavTimestamp = now
        previousScreen = currentScreen
        currentScreen = screen
    }

    val appearance = LocalAppearancePreferences.current
    val animationsEnabled = appearance.interfaceAnimationsEnabled &&
            appearance.screenTransitionsEnabled &&
            appearance.animationIntensity != AnimationIntensity.REDUCED

    val transitionDuration = when (appearance.animationIntensity) {
        AnimationIntensity.EXPRESSIVE -> 360
        AnimationIntensity.BALANCED -> 280
        AnimationIntensity.REDUCED -> 0
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(NyxBackground)
    ) {
        // Persistent 3D Space Particle Environment
        SpaceParticleBackground(
            modifier = Modifier.fillMaxSize(),
            particleCount = 180,
            enableSensors = true,
            enableTouchRipples = true
        )

        AnimatedContent(
            targetState = currentScreen,
            transitionSpec = {
                if (!animationsEnabled || transitionDuration <= 0) {
                    EnterTransition.None togetherWith ExitTransition.None
                } else if (initialState == NyxScreen.SPLASH || targetState == NyxScreen.SPLASH || initialState == NyxScreen.ONBOARDING) {
                    (fadeIn(animationSpec = tween(transitionDuration, easing = FastOutSlowInEasing)) +
                            scaleIn(initialScale = 0.94f, animationSpec = tween(transitionDuration, easing = FastOutSlowInEasing)))
                        .togetherWith(
                            fadeOut(animationSpec = tween(transitionDuration / 2, easing = LinearEasing))
                        )
                } else {
                    val isBack = targetState == NyxScreen.MAIN_HUB ||
                            (targetState == NyxScreen.CAMPAIGN_MAP && initialState == NyxScreen.MISSION_BRIEFING) ||
                            (targetState == NyxScreen.MISSION_BRIEFING && initialState == NyxScreen.EVIDENCE_BOARD)

                    if (isBack) {
                        (slideInHorizontally(
                            initialOffsetX = { fullWidth -> (-fullWidth * 0.25f).toInt() },
                            animationSpec = tween(transitionDuration, easing = FastOutSlowInEasing)
                        ) + scaleIn(
                            initialScale = 0.96f,
                            animationSpec = tween(transitionDuration, easing = FastOutSlowInEasing)
                        ) + fadeIn(
                            animationSpec = tween(transitionDuration, easing = FastOutSlowInEasing)
                        )).togetherWith(
                            slideOutHorizontally(
                                targetOffsetX = { fullWidth -> fullWidth },
                                animationSpec = tween(transitionDuration, easing = FastOutSlowInEasing)
                            ) + fadeOut(
                                animationSpec = tween((transitionDuration * 0.7f).toInt(), easing = LinearEasing)
                            )
                        )
                    } else {
                        (slideInHorizontally(
                            initialOffsetX = { fullWidth -> fullWidth },
                            animationSpec = tween(transitionDuration, easing = FastOutSlowInEasing)
                        ) + fadeIn(
                            animationSpec = tween(transitionDuration, easing = FastOutSlowInEasing)
                        )).togetherWith(
                            slideOutHorizontally(
                                targetOffsetX = { fullWidth -> (-fullWidth * 0.20f).toInt() },
                                animationSpec = tween(transitionDuration, easing = FastOutSlowInEasing)
                            ) + scaleOut(
                                targetScale = 0.96f,
                                animationSpec = tween(transitionDuration, easing = FastOutSlowInEasing)
                            ) + fadeOut(
                                animationSpec = tween((transitionDuration * 0.7f).toInt(), easing = LinearEasing)
                            )
                        )
                    }
                }
            },
            label = "NyxScreenAnimatedContent",
            modifier = Modifier.fillMaxSize()
        ) { targetScreen ->
            when (targetScreen) {
                NyxScreen.SPLASH -> {
                    SplashScreen(
                        onSplashComplete = {
                            if (playerProfile.isTutorialCompleted) {
                                navigateTo(NyxScreen.MAIN_HUB)
                            } else {
                                navigateTo(NyxScreen.ONBOARDING)
                            }
                        }
                    )
                }

            NyxScreen.ONBOARDING -> {
                OnboardingFlow(
                    onComplete = { callsign, name, avatarIndex ->
                        gameViewModel.createAgent(callsign, name, avatarIndex)
                        gameViewModel.completeTutorial()
                        navigateTo(NyxScreen.MAIN_HUB)
                    }
                )
            }

            NyxScreen.MAIN_HUB -> {
                MainHubScreen(
                    profile = playerProfile,
                    missionProgress = missionProgress,
                    onNavigateToCampaign = { navigateTo(NyxScreen.CAMPAIGN_MAP) },
                    onNavigateToMission = { mId ->
                        campaignViewModel.selectMission(mId)
                        navigateTo(NyxScreen.MISSION_BRIEFING)
                    },
                    onNavigateToQuickOps = { navigateTo(NyxScreen.QUICK_OPS) },
                    onNavigateToDaily = { navigateTo(NyxScreen.DAILY_CHALLENGE) },
                    onNavigateToAgent = { navigateTo(NyxScreen.AGENT) },
                    onNavigateToInventory = { navigateTo(NyxScreen.INVENTORY) },
                    onNavigateToSkills = { navigateTo(NyxScreen.SKILLS) },
                    onNavigateToAchievements = { navigateTo(NyxScreen.ACHIEVEMENTS) },
                    onNavigateToLeaderboard = { navigateTo(NyxScreen.LEADERBOARD) },
                    onNavigateToSettings = { navigateTo(NyxScreen.SETTINGS) },
                    onNavigateToHackingTerminal = { navigateTo(NyxScreen.HACKING_TERMINAL) }
                )
            }

            NyxScreen.CAMPAIGN_MAP -> {
                BackHandler { navigateTo(NyxScreen.MAIN_HUB) }
                ChapterMapScreen(
                    missionProgress = missionProgress,
                    onSelectMission = { mId ->
                        campaignViewModel.selectMission(mId)
                        navigateTo(NyxScreen.MISSION_BRIEFING)
                    },
                    onBack = { navigateTo(NyxScreen.MAIN_HUB) }
                )
            }

            NyxScreen.MISSION_BRIEFING -> {
                BackHandler { navigateTo(NyxScreen.CAMPAIGN_MAP) }
                activeMission?.let { mission ->
                    MissionBriefingScreen(
                        mission = mission,
                        tacticalIntel = tacticalIntel,
                        onStartInvestigation = { navigateTo(NyxScreen.EVIDENCE_BOARD) },
                        onDirectBreach = {
                            puzzleViewModel.startMissionPuzzle(mission)
                            navigateTo(NyxScreen.PUZZLE_ACTIVE)
                        },
                        onBack = { navigateTo(NyxScreen.CAMPAIGN_MAP) }
                    )
                }
            }

            NyxScreen.EVIDENCE_BOARD -> {
                BackHandler { navigateTo(NyxScreen.MISSION_BRIEFING) }
                activeMission?.let { mission ->
                    EvidenceBoardScreen(
                        missionId = mission.id,
                        evidenceList = activeEvidence,
                        onDiscoverEvidence = { campaignViewModel.discoverEvidence(it) },
                        onToggleKeyEvidence = { id, isKey -> campaignViewModel.toggleKeyEvidence(id, isKey) },
                        onLaunchIntrusion = {
                            puzzleViewModel.startMissionPuzzle(mission)
                            navigateTo(NyxScreen.PUZZLE_ACTIVE)
                        },
                        onBack = { navigateTo(NyxScreen.MISSION_BRIEFING) }
                    )
                }
            }

            NyxScreen.PUZZLE_ACTIVE -> {
                BackHandler { navigateTo(NyxScreen.MAIN_HUB) }
                PuzzleScreen(
                    viewModel = puzzleViewModel,
                    gameStateViewModel = gameStateViewModel,
                    onSuccess = { result, xp, credits ->
                        lastScoreResult = result
                        lastXpEarned = xp
                        lastCreditsEarned = credits

                        gameStateViewModel.recordOperationVictory(
                            score = result.finalScore,
                            xp = xp,
                            credits = credits,
                            isPerfect = result.stars >= 3
                        )

                        // Check if active mission has a pending decision
                        if (activeDecision != null && selectedDecisionOption == null) {
                            navigateTo(NyxScreen.DECISION)
                        } else {
                            navigateTo(NyxScreen.MISSION_RESULT)
                        }
                    },
                    onExit = { navigateTo(NyxScreen.MAIN_HUB) }
                )
            }

            NyxScreen.DECISION -> {
                BackHandler { navigateTo(NyxScreen.MISSION_RESULT) }
                activeDecision?.let { decision ->
                    DecisionScreen(
                        decision = decision,
                        selectedOption = selectedDecisionOption,
                        onSelectOption = { campaignViewModel.selectDecision(it) },
                        onConfirm = { navigateTo(NyxScreen.MISSION_RESULT) }
                    )
                }
            }

            NyxScreen.MISSION_RESULT -> {
                BackHandler { navigateTo(NyxScreen.MAIN_HUB) }
                activeMission?.let { mission ->
                    lastScoreResult?.let { result ->
                        MissionResultScreen(
                            mission = mission,
                            scoreResult = result,
                            xpEarned = lastXpEarned,
                            creditsEarned = lastCreditsEarned,
                            decisionOption = selectedDecisionOption,
                            onContinue = { navigateTo(NyxScreen.MAIN_HUB) }
                        )
                    }
                }
            }

            NyxScreen.QUICK_OPS -> {
                BackHandler { navigateTo(NyxScreen.MAIN_HUB) }
                QuickOpsScreen(
                    onLaunchOp = { type, difficulty ->
                        puzzleViewModel.startQuickOp(type, difficulty)
                        navigateTo(NyxScreen.PUZZLE_ACTIVE)
                    },
                    onBack = { navigateTo(NyxScreen.MAIN_HUB) }
                )
            }

            NyxScreen.DAILY_CHALLENGE -> {
                BackHandler { navigateTo(NyxScreen.MAIN_HUB) }
                DailyChallengeScreen(
                    challenge = dailyChallenge,
                    dailyRecord = dailyRecord,
                    streakDays = playerProfile.streak,
                    onLaunchChallenge = {
                        puzzleViewModel.startDailyChallenge(dailyChallenge)
                        navigateTo(NyxScreen.PUZZLE_ACTIVE)
                    },
                    onBack = { navigateTo(NyxScreen.MAIN_HUB) }
                )
            }

            NyxScreen.HACKING_TERMINAL -> {
                BackHandler { navigateTo(NyxScreen.MAIN_HUB) }
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(NyxBackground)
                        .statusBarsPadding()
                        .navigationBarsPadding()
                ) {
                    com.example.ui.components.HackingTerminal(
                        onDecryptionSuccess = { protocolId, moves, timeSeconds ->
                            val score = (3000 - moves * 20 - timeSeconds * 8).coerceAtLeast(1000)
                            gameStateViewModel.recordOperationVictory(
                                score = score,
                                xp = 450,
                                credits = 180,
                                isPerfect = moves <= 10
                            )
                        },
                        onClose = { navigateTo(NyxScreen.MAIN_HUB) }
                    )
                }
            }

            NyxScreen.AGENT -> {
                BackHandler { navigateTo(NyxScreen.MAIN_HUB) }
                AgentScreen(
                    profile = playerProfile,
                    inventory = inventory,
                    statistics = statistics,
                    onBack = { navigateTo(NyxScreen.MAIN_HUB) }
                )
            }

            NyxScreen.SKILLS -> {
                BackHandler { navigateTo(NyxScreen.MAIN_HUB) }
                SkillsScreen(
                    skills = skills,
                    playerCredits = playerProfile.credits,
                    onUnlockSkill = { gameViewModel.unlockSkill(it) },
                    onBack = { navigateTo(NyxScreen.MAIN_HUB) }
                )
            }

            NyxScreen.INVENTORY -> {
                BackHandler { navigateTo(NyxScreen.MAIN_HUB) }
                InventoryScreen(
                    items = inventory,
                    credits = playerProfile.credits,
                    onToggleEquip = { id, eq -> gameViewModel.toggleEquip(id, eq) },
                    onUpgradeItem = { id -> gameViewModel.upgradeItem(id) },
                    onBack = { navigateTo(NyxScreen.MAIN_HUB) }
                )
            }

            NyxScreen.ACHIEVEMENTS -> {
                BackHandler { navigateTo(NyxScreen.MAIN_HUB) }
                AchievementsScreen(
                    achievements = achievements,
                    onBack = { navigateTo(NyxScreen.MAIN_HUB) }
                )
            }

            NyxScreen.LEADERBOARD -> {
                BackHandler { navigateTo(NyxScreen.MAIN_HUB) }
                LeaderboardScreen(
                    profile = playerProfile,
                    statistics = statistics,
                    onBack = { navigateTo(NyxScreen.MAIN_HUB) }
                )
            }

            NyxScreen.SETTINGS -> {
                BackHandler { navigateTo(NyxScreen.MAIN_HUB) }
                SettingsScreen(
                    settings = settings,
                    onSaveSettings = { gameViewModel.updateSettings(it) },
                    onResetProgress = {
                        gameViewModel.resetAllProgress()
                        navigateTo(NyxScreen.SPLASH)
                    },
                    onBack = { navigateTo(NyxScreen.MAIN_HUB) }
                )
            }
        }
    }
}
}
