package com.example.engine

import android.content.Context
import com.example.data.content.GameContent
import com.example.data.content.TacticalQuestionBank
import com.example.data.datastore.AppearancePreferencesDataStore
import com.example.data.datastore.DataStoreManager
import com.example.data.local.NyxastrixDatabase
import com.example.data.repository.GameRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Deferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.async
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/**
 * Result bundle of the asynchronous pre-loading operation.
 */
data class PreloadResult(
    val dataStoreInitialized: Boolean = false,
    val databaseWarmed: Boolean = false,
    val contentCatalogWarmed: Boolean = false,
    val audioSynthesizerWarmed: Boolean = false,
    val durationMs: Long = 0L
)

/**
 * PreLoadingManager
 *
 * Executes a background Coroutine-based pre-loading task during the splash screen transition
 * to initialize heavy UI resources, database caches, and data models before the main screen
 * renders, drastically reducing initial interaction latency and eliminating main-thread jank.
 */
object PreLoadingManager {

    private val preloadScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    @Volatile
    private var preloadJob: Deferred<PreloadResult>? = null

    @Volatile
    var isPreloadComplete: Boolean = false
        private set

    /**
     * Starts the asynchronous background pre-loading task.
     * Safe to invoke multiple times; subsequent calls return the existing in-flight task.
     */
    fun startPreload(context: Context): Deferred<PreloadResult> {
        val existing = preloadJob
        if (existing != null) return existing

        val appContext = context.applicationContext
        val deferred = preloadScope.async {
            val startTime = System.currentTimeMillis()

            // 1. Pre-warm persistent DataStore preferences and appearance settings
            val dataStoreDeferred = async {
                try {
                    DataStoreManager.getInstance(appContext).loadInitialState()
                    AppearancePreferencesDataStore.getInstance(appContext)
                    true
                } catch (_: Throwable) {
                    false
                }
            }

            // 2. Pre-warm Room SQLite database and seed initial repository entities if needed
            val dbDeferred = async {
                try {
                    val db = NyxastrixDatabase.getInstance(appContext)
                    db.playerDao().getPlayerSync()
                    val repo = GameRepository(appContext)
                    repo.seedInitialDataIfNeeded()
                    true
                } catch (_: Throwable) {
                    false
                }
            }

            // 3. Pre-warm static content catalogs and question banks into memory
            val contentDeferred = async {
                try {
                    val chapterCount = GameContent.CHAPTERS.size
                    val missionCount = GameContent.MISSIONS.size
                    val evidenceCount = GameContent.EVIDENCE_CATALOG.size
                    val questionCount = TacticalQuestionBank.ALL_QUESTIONS.size
                    val skillsCount = GameContent.SKILL_TREE.size
                    (chapterCount + missionCount + evidenceCount + questionCount + skillsCount) > 0
                } catch (_: Throwable) {
                    false
                }
            }

            // 4. Pre-warm audio and haptic feedback synthesizers
            val audioDeferred = async {
                try {
                    TacticalSoundManager.getInstance()
                    HapticManager.getInstance(appContext)
                    DeviceLoadMonitor.getInstance(appContext)
                    true
                } catch (_: Throwable) {
                    false
                }
            }

            val dsOk = dataStoreDeferred.await()
            val dbOk = dbDeferred.await()
            val contentOk = contentDeferred.await()
            val audioOk = audioDeferred.await()

            isPreloadComplete = true
            val totalTime = System.currentTimeMillis() - startTime

            PreloadResult(
                dataStoreInitialized = dsOk,
                databaseWarmed = dbOk,
                contentCatalogWarmed = contentOk,
                audioSynthesizerWarmed = audioOk,
                durationMs = totalTime
            )
        }

        preloadJob = deferred
        return deferred
    }

    /**
     * Suspends until the background pre-loading finishes.
     */
    suspend fun awaitPreload(): PreloadResult {
        return preloadJob?.await() ?: PreloadResult(durationMs = 0L)
    }
}
