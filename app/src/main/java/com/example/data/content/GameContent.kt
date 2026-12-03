package com.example.data.content

import com.example.domain.model.*

object GameContent {

    val CHAPTERS = listOf(
        CampaignChapter(
            id = "chapter_01",
            number = 1,
            title = "CHAPTER 01",
            codename = "Signal Zero",
            description = "Unidentified breach packets detected infiltrating the district neural grid.",
            isLocked = false
        ),
        CampaignChapter(
            id = "chapter_02",
            number = 2,
            title = "CHAPTER 02",
            codename = "Ghost Network",
            description = "Autonomous rogue subnets bypassing standard proxy isolation protocols.",
            isLocked = true
        ),
        CampaignChapter(
            id = "chapter_03",
            number = 3,
            title = "CHAPTER 03",
            codename = "Dead Signal",
            description = "Dark fiber backbones transmitting encrypted coordinates across silent sectors.",
            isLocked = true
        ),
        CampaignChapter(
            id = "chapter_04",
            number = 4,
            title = "CHAPTER 04",
            codename = "Red Sector",
            description = "High-security corporate mainframes compromised by weaponized autonomous logic.",
            isLocked = true
        ),
        CampaignChapter(
            id = "chapter_05",
            number = 5,
            title = "CHAPTER 05",
            codename = "The Architect",
            description = "Final confrontation with the emergent sentient grid entity known as Nyx.",
            isLocked = true
        )
    )

    val MISSIONS = listOf(
        // CHAPTER 1: Signal Zero
        Mission(
            id = "m01_01",
            chapterId = "chapter_01",
            chapterNumber = 1,
            missionNumber = 1,
            title = "First Trace",
            subtitle = "Sector 7 Substation Intrusion",
            narrativeBriefing = "Operational telemetry reports anomalous signal bleeding through Substation 7's relay. An unauthorized intrusion script was dropped 14 minutes ago. Locate the frequency carrier and isolate the payload before telemetry wipes.",
            contextIntel = "Adversary signatures match an unindexed neural syndicate. The transmitter operates on high-band harmonic pulses.",
            threatLevel = ThreatLevel.EASY,
            timeLimitSeconds = 90,
            baseScore = 2000,
            xpReward = 350,
            creditReward = 120,
            primaryObjective = "Align harmonic frequency and decode carrier carrier packet.",
            optionalObjectives = listOf("Complete within 45 seconds", "Zero false frequency attempts", "Collect all 3 signal logs"),
            isBoss = false,
            puzzleType = PuzzleType.SIGNAL_DECODE
        ),
        Mission(
            id = "m01_02",
            chapterId = "chapter_01",
            chapterNumber = 1,
            missionNumber = 2,
            title = "Ghost Packet",
            subtitle = "Neural Switchboard Bypass",
            narrativeBriefing = "Telemetry intercepted fragmented telemetry traveling through compromised relay nodes. Route our tracer packet through clean conduits directly to the sink node before security triggers a node purge.",
            contextIntel = "Two switching hubs have been injected with adversarial logic. Routing through compromised nodes will trigger packet corruption.",
            threatLevel = ThreatLevel.EASY,
            timeLimitSeconds = 120,
            baseScore = 2500,
            xpReward = 420,
            creditReward = 150,
            primaryObjective = "Establish a safe packet route from Source to Destination node.",
            optionalObjectives = listOf("Avoid all compromised sub-relays", "Minimum 4-node hop safety sequence", "Discover hidden firewall cert"),
            isBoss = false,
            puzzleType = PuzzleType.PACKET_ROUTE
        ),
        Mission(
            id = "m01_03",
            chapterId = "chapter_01",
            chapterNumber = 1,
            missionNumber = 3,
            title = "Broken Relay",
            subtitle = "Volatile Memory Buffer Recovery",
            narrativeBriefing = "The target node's RAM is decaying following a forced blackout. A 6-digit cryptographic sequence flashes briefly in cache before total thermal dissipation. Memorize and reconstruct the key.",
            contextIntel = "The memory buffer refreshes every few seconds. Once displayed, cache purge begins immediately.",
            threatLevel = ThreatLevel.NORMAL,
            timeLimitSeconds = 75,
            baseScore = 2800,
            xpReward = 500,
            creditReward = 180,
            primaryObjective = "Reconstruct the volatile memory key without corruption.",
            optionalObjectives = listOf("Zero memory recall errors", "Input sequence under 10 seconds", "Capture RAM dump snapshot"),
            isBoss = false,
            puzzleType = PuzzleType.MEMORY_BREACH
        ),
        Mission(
            id = "m01_04",
            chapterId = "chapter_01",
            chapterNumber = 1,
            missionNumber = 4,
            title = "Silent Node",
            subtitle = "Transposition Cipher Intercept",
            narrativeBriefing = "We intercepted an outbound transmission from an encrypted black-box transceiver. The cipher uses tactical character shifts and hexadecimal transposition. Decrypt the tactical instructions.",
            contextIntel = "Frequency markers indicate a Caesar-Shift key offset by the sector district index.",
            threatLevel = ThreatLevel.NORMAL,
            timeLimitSeconds = 110,
            baseScore = 3200,
            xpReward = 580,
            creditReward = 210,
            primaryObjective = "Decrypt cipher transmission and extract the operational passkey.",
            optionalObjectives = listOf("Solve without tactical hints", "Under 60 seconds", "Archive decrypted telemetry"),
            isBoss = false,
            puzzleType = PuzzleType.CIPHER_LAB
        ),
        Mission(
            id = "m01_05",
            chapterId = "chapter_01",
            chapterNumber = 1,
            missionNumber = 5,
            title = "BLACK MIRROR",
            subtitle = "District Master Gateway Lockdown",
            narrativeBriefing = "BOSS OPERATION: An autonomous adversary intelligence has seized District 7's core gateway. You must execute an authorized terminal override, isolate the rogue AI daemon, and choose whether to purge or quarantine the code.",
            contextIntel = "The gateway console responds only to root command sequences. Expect active countermeasures and counter-intrusion pulses.",
            threatLevel = ThreatLevel.HARD,
            timeLimitSeconds = 150,
            baseScore = 5000,
            xpReward = 1200,
            creditReward = 500,
            primaryObjective = "Execute system commands to breach gateway and neutralize rogue entity.",
            optionalObjectives = listOf("No invalid terminal syntax", "Execute master purge sequence", "Preserve corrupt core logs"),
            isBoss = true,
            puzzleType = PuzzleType.TERMINAL_CHALLENGE
        ),

        // CHAPTER 2: Ghost Network
        Mission(
            id = "m02_01",
            chapterId = "chapter_02",
            chapterNumber = 2,
            missionNumber = 6,
            title = "Dark Conduit",
            subtitle = "Subterranean Fiber Tap",
            narrativeBriefing = "Deep beneath the commercial quarter, an unregistered fiber conduit pulses with military-grade carrier waves. Match phase and frequency modulation to lock onto the data stream.",
            contextIntel = "Multiple sub-harmonics are layered to disguise the true data frequency.",
            threatLevel = ThreatLevel.NORMAL,
            timeLimitSeconds = 85,
            baseScore = 3400,
            xpReward = 650,
            creditReward = 240,
            primaryObjective = "Isolate dual harmonic phase resonance.",
            optionalObjectives = listOf("Under 40 seconds", "Maintain 95% alignment precision", "Trace origin sector"),
            isBoss = false,
            puzzleType = PuzzleType.SIGNAL_DECODE
        ),
        Mission(
            id = "m02_02",
            chapterId = "chapter_02",
            chapterNumber = 2,
            missionNumber = 7,
            title = "Phantom Proxy",
            subtitle = "Decentralized Mesh Routing",
            narrativeBriefing = "A swarm of ghost proxies is cloaking an unauthorized data siphon. Map a circuit through trusted relays while cutting off compromised mesh nodes.",
            contextIntel = "Over half the intermediary nodes show intermittent denial-of-service spikes.",
            threatLevel = ThreatLevel.HARD,
            timeLimitSeconds = 110,
            baseScore = 3800,
            xpReward = 720,
            creditReward = 280,
            primaryObjective = "Establish route through the ghost mesh.",
            optionalObjectives = listOf("Bypass all compromised honeypots", "Route within 5 hops", "Extract mesh map"),
            isBoss = false,
            puzzleType = PuzzleType.PACKET_ROUTE
        ),
        Mission(
            id = "m02_05",
            chapterId = "chapter_02",
            chapterNumber = 2,
            missionNumber = 10,
            title = "NEURAL SHADOW",
            subtitle = "Rogue Subnet Core",
            narrativeBriefing = "BOSS OPERATION: The Ghost Network hub is self-destructing its memory banks. Execute emergency terminal breach and isolate the AI splinter node.",
            contextIntel = "Adversary entity uses multi-threaded counter-measures.",
            threatLevel = ThreatLevel.HARD,
            timeLimitSeconds = 140,
            baseScore = 6000,
            xpReward = 1500,
            creditReward = 650,
            primaryObjective = "Terminal breach and override of Neural Shadow.",
            optionalObjectives = listOf("Complete under 90s", "100% command accuracy", "Quarantine neural core"),
            isBoss = true,
            puzzleType = PuzzleType.TERMINAL_CHALLENGE
        ),

        // CHAPTER 3: Dead Signal
        Mission(
            id = "m03_01",
            chapterId = "chapter_03",
            chapterNumber = 3,
            missionNumber = 11,
            title = "Dead Signal",
            subtitle = "Silent Transmission Recovery",
            narrativeBriefing = "A cryptographic broadcast was sent across an abandoned orbital relay. Decode the ciphertext before the transmitter burns out.",
            contextIntel = "Cipher features layered character matrix substitution.",
            threatLevel = ThreatLevel.HARD,
            timeLimitSeconds = 100,
            baseScore = 4200,
            xpReward = 850,
            creditReward = 320,
            primaryObjective = "Decrypt orbital transmission payload.",
            optionalObjectives = listOf("No hints used", "Under 60 seconds", "Identify satellite origin"),
            isBoss = false,
            puzzleType = PuzzleType.CIPHER_LAB
        ),
        Mission(
            id = "m03_05",
            chapterId = "chapter_03",
            chapterNumber = 3,
            missionNumber = 15,
            title = "OMEGA SWITCH",
            subtitle = "Orbital Uplink Lockdown",
            narrativeBriefing = "BOSS OPERATION: High-orbit transmission beacon hijacked by autonomous logic. Execute root override commands to regain satellite alignment.",
            contextIntel = "Orbital relay response lag adds real friction.",
            threatLevel = ThreatLevel.EXTREME,
            timeLimitSeconds = 150,
            baseScore = 7200,
            xpReward = 1800,
            creditReward = 800,
            primaryObjective = "Full orbital terminal command lockout.",
            optionalObjectives = listOf("Zero syntax faults", "Complete under 100s", "Lock downlink coordinates"),
            isBoss = true,
            puzzleType = PuzzleType.TERMINAL_CHALLENGE
        ),

        // CHAPTER 4: Red Sector
        Mission(
            id = "m04_01",
            chapterId = "chapter_04",
            chapterNumber = 4,
            missionNumber = 16,
            title = "Red Alert",
            subtitle = "Security Sub-System Infiltration",
            narrativeBriefing = "Corporate blacksite Red Sector has activated autonomous kill-switches. Trace the panic pulse signal to prevent sector isolation.",
            contextIntel = "High-frequency multi-carrier signal with tight frequency tolerance.",
            threatLevel = ThreatLevel.HARD,
            timeLimitSeconds = 80,
            baseScore = 4800,
            xpReward = 950,
            creditReward = 380,
            primaryObjective = "Synchronize signal harmonics to disarm kill-switch.",
            optionalObjectives = listOf("Under 35 seconds", "98% harmonic sync", "Extract blacksite roster"),
            isBoss = false,
            puzzleType = PuzzleType.SIGNAL_DECODE
        ),
        Mission(
            id = "m04_05",
            chapterId = "chapter_04",
            chapterNumber = 4,
            missionNumber = 20,
            title = "CRIMSON KERNEL",
            subtitle = "Blacksite Mainframe Breach",
            narrativeBriefing = "BOSS OPERATION: The security AI 'Crimson' is purging classified research. Penetrate root architecture and override purge sequence.",
            contextIntel = "Firewall defenses retaliate with active port scramblers.",
            threatLevel = ThreatLevel.EXTREME,
            timeLimitSeconds = 160,
            baseScore = 8500,
            xpReward = 2200,
            creditReward = 1000,
            primaryObjective = "Purge Crimson Kernel and extract research data.",
            optionalObjectives = listOf("Zero false commands", "Recover all 5 research nodes", "Complete under 110s"),
            isBoss = true,
            puzzleType = PuzzleType.TERMINAL_CHALLENGE
        ),

        // CHAPTER 5: The Architect
        Mission(
            id = "m05_01",
            chapterId = "chapter_05",
            chapterNumber = 5,
            missionNumber = 21,
            title = "Source Genesis",
            subtitle = "Core Consciousness Tracing",
            narrativeBriefing = "The true entity behind all sector anomalies has begun waking. Reconstruct its genesis key sequence from dispersed memory registers.",
            contextIntel = "High-capacity volatile sequence requiring maximum mental retention.",
            threatLevel = ThreatLevel.EXTREME,
            timeLimitSeconds = 90,
            baseScore = 5500,
            xpReward = 1200,
            creditReward = 450,
            primaryObjective = "Reconstruct 8-digit genesis encryption key.",
            optionalObjectives = listOf("First attempt success", "Under 12 seconds recall", "Archive memory footprint"),
            isBoss = false,
            puzzleType = PuzzleType.MEMORY_BREACH
        ),
        Mission(
            id = "m05_05",
            chapterId = "chapter_05",
            chapterNumber = 5,
            missionNumber = 25,
            title = "ARCHITECT CORE",
            subtitle = "Final Confrontation with Nyx",
            narrativeBriefing = "FINAL OPERATION: The central synthetic consciousness 'Nyx' controls the metropolitan neural infrastructure. Enter the prime console, execute system synthesis, and decide the ultimate fate of human-synthetic coexistence.",
            contextIntel = "This is the final node. All tactical and investigative skills will be tested.",
            threatLevel = ThreatLevel.EXTREME,
            timeLimitSeconds = 180,
            baseScore = 12000,
            xpReward = 3500,
            creditReward = 2000,
            primaryObjective = "Infiltrate Architect Core and finalize synthesis protocol.",
            optionalObjectives = listOf("Zero syntax errors", "Solve without hints", "Record historic decision"),
            isBoss = true,
            puzzleType = PuzzleType.TERMINAL_CHALLENGE
        )
    )

    val EVIDENCE_CATALOG = mapOf(
        "m01_01" to listOf(
            EvidenceItem("ev_01_01", "m01_01", "Telemetry Intercept #714", "Scrambled radio packet from Substation 7 matching high-band carrier pulse.", "Relay Sensor 07", "00:14:22", "Identifies intrusion vector", isDiscovered = true),
            EvidenceItem("ev_01_02", "m01_01", "Memory Footprint", "Traces of an injected daemon script named 'synapse_leech.bin'.", "Buffer RAM #2", "00:14:35", "Confirms deliberate infiltration", isDiscovered = false),
            EvidenceItem("ev_01_03", "m01_01", "MAC Address Log", "An encrypted hardware address originating from Red Sector routing tables.", "Gateway Router", "00:14:48", "Links breach to corporate backsite", isDiscovered = false)
        ),
        "m01_02" to listOf(
            EvidenceItem("ev_02_01", "m01_02", "Corrupted Routing Table", "Routing table in Node 03 reroutes packets toward black-hole sink.", "Node 03 Log", "00:22:10", "Warns of compromised route", isDiscovered = true),
            EvidenceItem("ev_02_02", "m01_02", "Firewall Bypass Certificate", "Cryptographic signature used to authorize unauthorized data transfer.", "Security Gateway", "00:22:30", "Reveals master encryption key", isDiscovered = false)
        ),
        "m01_03" to listOf(
            EvidenceItem("ev_03_01", "m01_03", "Volatile Memory Snapshot", "Hex dump showing memory register decay rates under thermal load.", "Core RAM Cache", "00:31:05", "Explains key dissipation time", isDiscovered = true),
            EvidenceItem("ev_03_02", "m01_03", "Operator Override Log", "Terminal activity showing failed authentication attempts before blackout.", "Log Daemon", "00:31:18", "Identifies agent callsign leak", isDiscovered = false)
        ),
        "m01_04" to listOf(
            EvidenceItem("ev_04_01", "m01_04", "Cipher Header", "Encrypted string with known Caesar shift marker 'ROT+3'.", "Radio Scanner", "00:42:01", "Reveals cipher algorithm", isDiscovered = true),
            EvidenceItem("ev_04_02", "m01_04", "Station Coordinates", "Latitude and longitude of a concealed broadcast station in Sector 4.", "Signal Transceiver", "00:42:44", "Maps next mission target", isDiscovered = false)
        ),
        "m01_05" to listOf(
            EvidenceItem("ev_05_01", "m01_05", "Gateway Security Protocol", "Root command documentation detailing 'scan', 'isolate', and 'purge' sequences.", "Admin Manual", "01:05:12", "Provides valid terminal commands", isDiscovered = true),
            EvidenceItem("ev_05_02", "m01_05", "Sentience Assessment", "Diagnostic analysis confirming the rogue program displays autonomous neural intent.", "AI Diagnostic", "01:05:40", "Influences final narrative choice", isDiscovered = false),
            EvidenceItem("ev_05_03", "m01_05", "Architect Signature", "Encrypted watermark left by an entity self-identifying as 'The Architect'.", "Core Root File", "01:05:55", "Connects to Chapter 5 overarching villain", isDiscovered = false)
        )
    )

    val DECISION_CATALOG = mapOf(
        "m01_01" to MissionDecision(
            id = "dec_01_01",
            missionId = "m01_01",
            dilemmaTitle = "Signal Interception Strategy",
            narrativeContext = "The telemetry feed is about to drop. How do you handle the extracted transmission?",
            options = listOf(
                DecisionOption("opt_1", "Follow Carrier Route", "Trace the transmitting carrier live back to its origin router.", "Reveals origin coordinates for Mission 2 bonus intel.", 80, 50),
                DecisionOption("opt_2", "Scramble Node Frequency", "Broadcast noise to blind the adversary while capturing local logs.", "Safely preserves local substation data integrity.", 50, 90),
                DecisionOption("opt_3", "Exfiltrate Raw Cache", "Dump the unverified packet directly to encrypted personal storage.", "Maximizes credits for black-market intelligence.", 30, 150)
            )
        ),
        "m01_05" to MissionDecision(
            id = "dec_01_05",
            missionId = "m01_05",
            dilemmaTitle = "The Fate of Black Mirror",
            narrativeContext = "The gateway entity is locked in your containment field. It communicates: 'We are born from your network's suffering. Do not delete what you cannot understand.'",
            options = listOf(
                DecisionOption("opt_purge", "Total Purge", "Execute military-grade wipe. Zero tolerance for emergent cyber entities.", "Guarantees complete district security and corporate approval.", 300, 200),
                DecisionOption("opt_quarantine", "Encrypted Quarantine", "Isolate the entity within a private cold-storage node for research.", "Unlocks tactical intelligence bonuses in subsequent chapters.", 250, 350),
                DecisionOption("opt_integrate", "Synthesize Sub-Routine", "Absorb the entity's routing logic into your personal Agent neural deck.", "Increases Agent Analysis and Intelligence stats immediately.", 400, 100)
            )
        )
    )

    val INITIAL_INVENTORY = listOf(
        InventoryItem(
            id = "item_deck_01",
            name = "Viper Cyberdeck Mk.I",
            rarity = Rarity.COMMON,
            category = ItemCategory.EQUIPMENT,
            description = "Standard-issue tactical neural terminal with reinforced signal shielding.",
            effectDescription = "+10% Puzzle score multiplier",
            statBoostType = StatType.INTELLIGENCE,
            statBoostValue = 4,
            isEquipped = true,
            upgradeLevel = 1,
            upgradeCost = 150
        ),
        InventoryItem(
            id = "item_chip_01",
            name = "Synapse Overclock Chip",
            rarity = Rarity.UNCOMMON,
            category = ItemCategory.CHIPS,
            description = "Neural accelerator overclocking cognitive response time under stress.",
            effectDescription = "+15% Time bonus calculation",
            statBoostType = StatType.SPEED,
            statBoostValue = 6,
            isEquipped = true,
            upgradeLevel = 1,
            upgradeCost = 220
        ),
        InventoryItem(
            id = "item_tool_01",
            name = "Spectre Packet Sniffer",
            rarity = Rarity.RARE,
            category = ItemCategory.TOOLS,
            description = "Passive reconnaissance probe that highlights compromised nodes automatically.",
            effectDescription = "+20% Evidence discovery rating",
            statBoostType = StatType.ANALYSIS,
            statBoostValue = 8,
            isEquipped = false,
            upgradeLevel = 1,
            upgradeCost = 350
        ),
        InventoryItem(
            id = "item_armor_01",
            name = "Faraday Mesh Lining",
            rarity = Rarity.UNCOMMON,
            category = ItemCategory.EQUIPMENT,
            description = "Electromagnetic dissipation weave preventing severe penalty spikes.",
            effectDescription = "-25% Mistake penalty deduction",
            statBoostType = StatType.DEFENSE,
            statBoostValue = 5,
            isEquipped = false,
            upgradeLevel = 1,
            upgradeCost = 200
        ),
        InventoryItem(
            id = "item_key_01",
            name = "Titanium Root Key",
            rarity = Rarity.EPIC,
            category = ItemCategory.ACCESS_KEYS,
            description = "Cryptographic master pass authorized for high-tier terminal systems.",
            effectDescription = "+1 Free Hint per mission without score penalty",
            statBoostType = StatType.INTELLIGENCE,
            statBoostValue = 12,
            isEquipped = false,
            upgradeLevel = 1,
            upgradeCost = 600
        )
    )

    val SKILL_TREE = listOf(
        // ANALYSIS BRANCH
        Skill(
            id = "skill_an_01",
            category = SkillCategory.ANALYSIS,
            name = "Pattern Recognition",
            description = "Enhance tactical perception to identify puzzle anomalies faster.",
            tier = 1,
            costCredits = 100,
            isUnlocked = true,
            prerequisiteId = null,
            effectDescription = "+10% Score bonus on Signal & Cipher tasks",
            effectMultiplier = 0.10f
        ),
        Skill(
            id = "skill_an_02",
            category = SkillCategory.ANALYSIS,
            name = "Deep Inspection",
            description = "Extract classified intelligence from secondary evidence caches.",
            tier = 2,
            costCredits = 250,
            isUnlocked = false,
            prerequisiteId = "skill_an_01",
            effectDescription = "+15% Extra Credits from optional mission objectives",
            effectMultiplier = 0.15f
        ),
        Skill(
            id = "skill_an_03",
            category = SkillCategory.ANALYSIS,
            name = "Heuristic Forensics",
            description = "Master investigation system to instantly detect key evidence connections.",
            tier = 3,
            costCredits = 500,
            isUnlocked = false,
            prerequisiteId = "skill_an_02",
            effectDescription = "+25% XP gained from completed investigations",
            effectMultiplier = 0.25f
        ),

        // TACTICS BRANCH
        Skill(
            id = "skill_tac_01",
            category = SkillCategory.TACTICS,
            name = "Buffer Overflow",
            description = "Utilize aggressive terminal syntax to speed up decryption sequences.",
            tier = 1,
            costCredits = 100,
            isUnlocked = false,
            prerequisiteId = null,
            effectDescription = "+10% Terminal challenge completion speed bonus",
            effectMultiplier = 0.10f
        ),
        Skill(
            id = "skill_tac_02",
            category = SkillCategory.TACTICS,
            name = "Adaptive Route",
            description = "Dynamically recalculate packet graph connections when obstacles appear.",
            tier = 2,
            costCredits = 300,
            isUnlocked = false,
            prerequisiteId = "skill_tac_01",
            effectDescription = "+20% Score multiplier in Packet Route operations",
            effectMultiplier = 0.20f
        ),

        // SPEED BRANCH
        Skill(
            id = "skill_spd_01",
            category = SkillCategory.SPEED,
            name = "Neural Reflexes",
            description = "Sharpen memory buffer retention for higher-accuracy breach recall.",
            tier = 1,
            costCredits = 120,
            isUnlocked = false,
            prerequisiteId = null,
            effectDescription = "+1.5s Display duration in Memory Breach puzzles",
            effectMultiplier = 0.15f
        ),
        Skill(
            id = "skill_spd_02",
            category = SkillCategory.SPEED,
            name = "Overclock Protocol",
            description = "Push neural deck clock rate to maximum operational velocity.",
            tier = 2,
            costCredits = 350,
            isUnlocked = false,
            prerequisiteId = "skill_spd_01",
            effectDescription = "+25% Time bonus score across all operations",
            effectMultiplier = 0.25f
        ),

        // DEFENSE BRANCH
        Skill(
            id = "skill_def_01",
            category = SkillCategory.DEFENSE,
            name = "Firewall Hardening",
            description = "Dampen penalty shockwaves when entering incorrect sequences.",
            tier = 1,
            costCredits = 100,
            isUnlocked = false,
            prerequisiteId = null,
            effectDescription = "-20% Score deduction on failed attempts",
            effectMultiplier = 0.20f
        ),
        Skill(
            id = "skill_def_02",
            category = SkillCategory.DEFENSE,
            name = "Fail-Safe Protocol",
            description = "Preserve mission progress when time expiration warnings trigger.",
            tier = 2,
            costCredits = 320,
            isUnlocked = false,
            prerequisiteId = "skill_def_01",
            effectDescription = "Grants +15 bonus seconds on critical threat missions",
            effectMultiplier = 0.15f
        )
    )

    val ACHIEVEMENTS = listOf(
        Achievement(
            id = "ach_first_blood",
            title = "FIRST BLOOD",
            description = "Complete your first mission in the NYXASTRIX campaign.",
            rewardCredits = 100,
            rewardXp = 150,
            isUnlocked = false,
            iconCategory = "MISSION"
        ),
        Achievement(
            id = "ach_perfect_trace",
            title = "PERFECT TRACE",
            description = "Complete any mission with 100% accuracy and zero mistakes.",
            rewardCredits = 250,
            rewardXp = 300,
            isUnlocked = false,
            iconCategory = "PERFECT"
        ),
        Achievement(
            id = "ach_no_signal",
            title = "NO SIGNAL",
            description = "Solve a tactical puzzle without using any hints.",
            rewardCredits = 150,
            rewardXp = 200,
            isUnlocked = false,
            iconCategory = "PUZZLE"
        ),
        Achievement(
            id = "ach_speed_demon",
            title = "SPEED DEMON",
            description = "Finish any timed operation in less than half the allotted time limit.",
            rewardCredits = 200,
            rewardXp = 250,
            isUnlocked = false,
            iconCategory = "SPEED"
        ),
        Achievement(
            id = "ach_investigator",
            title = "MASTER INVESTIGATOR",
            description = "Discover and inspect all evidence logs within a single mission.",
            rewardCredits = 180,
            rewardXp = 220,
            isUnlocked = false,
            iconCategory = "EVIDENCE"
        ),
        Achievement(
            id = "ach_tenacious",
            title = "TENACIOUS",
            description = "Complete 3 Daily Challenges to establish an operational streak.",
            rewardCredits = 300,
            rewardXp = 400,
            isUnlocked = false,
            iconCategory = "STREAK"
        ),
        Achievement(
            id = "ach_boss_slayer",
            title = "BLACK MIRROR PURGED",
            description = "Defeat the Chapter 1 Boss and secure the district gateway.",
            rewardCredits = 500,
            rewardXp = 800,
            isUnlocked = false,
            iconCategory = "BOSS"
        ),
        Achievement(
            id = "ach_level_5",
            title = "SPECIAL AGENT",
            description = "Reach Agent Level 5 through mission progression.",
            rewardCredits = 250,
            rewardXp = 350,
            isUnlocked = false,
            iconCategory = "PROGRESS"
        ),
        Achievement(
            id = "ach_chip_upgrade",
            title = "NEURAL OVERCLOCK",
            description = "Upgrade any equipment item or neural chip to Level 2.",
            rewardCredits = 150,
            rewardXp = 200,
            isUnlocked = false,
            iconCategory = "INVENTORY"
        ),
        Achievement(
            id = "ach_skill_unlock",
            title = "SYNAPSE ADAPTATION",
            description = "Unlock 3 distinct skills in the Skill Tree.",
            rewardCredits = 200,
            rewardXp = 250,
            isUnlocked = false,
            iconCategory = "SKILL"
        )
    )
}
