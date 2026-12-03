package com.example.engine

import androidx.compose.runtime.*
import androidx.lifecycle.DefaultLifecycleObserver
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.ui.viewmodel.GameStateViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * ============================================================================
 * APPLICATION LIFECYCLE STATES FOR NYXASTRIX
 * ============================================================================
 */
enum class ApplicationLifecycleState {
    FOREGROUND,
    BACKGROUND,
    UNKNOWN
}

/**
 * ============================================================================
 * GameLifecycleObserver
 *
 * Tracks the application lifecycle (Foreground/Background) and triggers the
 * pause/resume logic for the [GameStateViewModel] to prevent state loss during
 * interruptions (phone calls, device lock, home screen navigation, multi-window).
 *
 * Implements both [DefaultLifecycleObserver] and [LifecycleEventObserver] for
 * maximum compatibility with Android Lifecycle owners (Activity, ProcessLifecycleOwner,
 * Composable lifecycle scopes).
 * ============================================================================
 */
class GameLifecycleObserver(
    private val gameStateViewModel: GameStateViewModel? = null,
    private val onBackground: (() -> Unit)? = null,
    private val onForeground: (() -> Unit)? = null,
    private val autoPersistState: Boolean = true
) : DefaultLifecycleObserver, LifecycleEventObserver {

    private val _appState = MutableStateFlow(ApplicationLifecycleState.UNKNOWN)
    val appState: StateFlow<ApplicationLifecycleState> = _appState.asStateFlow()

    private val _lastBackgroundTimestamp = MutableStateFlow(0L)
    val lastBackgroundTimestamp: StateFlow<Long> = _lastBackgroundTimestamp.asStateFlow()

    private val _lastForegroundTimestamp = MutableStateFlow(0L)
    val lastForegroundTimestamp: StateFlow<Long> = _lastForegroundTimestamp.asStateFlow()

    private val _totalInterruptionsCount = MutableStateFlow(0)
    val totalInterruptionsCount: StateFlow<Int> = _totalInterruptionsCount.asStateFlow()

    private val _isAttached = MutableStateFlow(false)
    val isAttached: StateFlow<Boolean> = _isAttached.asStateFlow()

    private var observedLifecycle: Lifecycle? = null

    /**
     * Attaches this observer to an Android [Lifecycle].
     */
    fun attach(lifecycle: Lifecycle) {
        if (observedLifecycle != lifecycle) {
            detach()
            observedLifecycle = lifecycle
            lifecycle.addObserver(this)
            _isAttached.value = true

            // Initialize state based on current lifecycle state
            if (lifecycle.currentState.isAtLeast(Lifecycle.State.STARTED)) {
                handleForegroundTransition(source = "attach_initial_check")
            } else {
                handleBackgroundTransition(source = "attach_initial_check")
            }
        }
    }

    /**
     * Detaches this observer from the currently observed [Lifecycle].
     */
    fun detach(lifecycle: Lifecycle? = null) {
        val target = lifecycle ?: observedLifecycle
        target?.removeObserver(this)
        if (lifecycle == null || lifecycle == observedLifecycle) {
            observedLifecycle = null
            _isAttached.value = false
        }
    }

    /**
     * DefaultLifecycleObserver: Called when the observed lifecycle enters ON_START (Foreground).
     */
    override fun onStart(owner: LifecycleOwner) {
        handleForegroundTransition(source = "onStart")
    }

    /**
     * DefaultLifecycleObserver: Called when the observed lifecycle enters ON_RESUME (Interactive).
     */
    override fun onResume(owner: LifecycleOwner) {
        if (_appState.value != ApplicationLifecycleState.FOREGROUND) {
            handleForegroundTransition(source = "onResume")
        }
    }

    /**
     * DefaultLifecycleObserver: Called when the observed lifecycle enters ON_PAUSE (Impending background).
     */
    override fun onPause(owner: LifecycleOwner) {
        // Prepare for potential interruption
    }

    /**
     * DefaultLifecycleObserver: Called when the observed lifecycle enters ON_STOP (Background).
     */
    override fun onStop(owner: LifecycleOwner) {
        handleBackgroundTransition(source = "onStop")
    }

    /**
     * DefaultLifecycleObserver: Called when the observed lifecycle is destroyed.
     */
    override fun onDestroy(owner: LifecycleOwner) {
        detach(owner.lifecycle)
    }

    /**
     * LifecycleEventObserver: Unified event handling.
     */
    override fun onStateChanged(source: LifecycleOwner, event: Lifecycle.Event) {
        when (event) {
            Lifecycle.Event.ON_START -> onStart(source)
            Lifecycle.Event.ON_RESUME -> onResume(source)
            Lifecycle.Event.ON_PAUSE -> onPause(source)
            Lifecycle.Event.ON_STOP -> onStop(source)
            Lifecycle.Event.ON_DESTROY -> onDestroy(source)
            else -> Unit
        }
    }

    /**
     * Handles transitioning from Background/Unknown into Foreground.
     */
    private fun handleForegroundTransition(source: String = "") {
        val wasBackground = _appState.value == ApplicationLifecycleState.BACKGROUND
        val now = System.currentTimeMillis()
        _appState.value = ApplicationLifecycleState.FOREGROUND
        _lastForegroundTimestamp.value = now

        if (wasBackground) {
            // Trigger ViewModel foreground resume logic
            gameStateViewModel?.onAppForegrounded()
            onForeground?.invoke()
        }
    }

    /**
     * Handles transitioning into Background (App minimized, home pressed, incoming call).
     */
    private fun handleBackgroundTransition(source: String = "") {
        val wasForeground = _appState.value == ApplicationLifecycleState.FOREGROUND
        val now = System.currentTimeMillis()
        _appState.value = ApplicationLifecycleState.BACKGROUND
        _lastBackgroundTimestamp.value = now

        if (wasForeground) {
            _totalInterruptionsCount.value += 1
            // Trigger ViewModel background pause and persistence logic
            gameStateViewModel?.onAppBackgrounded()
            if (autoPersistState) {
                gameStateViewModel?.saveCurrentProgressToDataStore()
            }
            onBackground?.invoke()
        }
    }

    /**
     * Manually triggers background state (useful for test simulations or mock interruptions).
     */
    fun triggerBackground(reason: String = "MANUAL_INTERRUPTION") {
        handleBackgroundTransition(source = reason)
    }

    /**
     * Manually triggers foreground state (useful for test simulations or manual resume).
     */
    fun triggerForeground(reason: String = "MANUAL_RESUME") {
        handleForegroundTransition(source = reason)
    }

    /**
     * Returns the milliseconds elapsed during the most recent background interruption.
     */
    fun getElapsedBackgroundDurationMs(): Long {
        val bgTime = _lastBackgroundTimestamp.value
        val fgTime = _lastForegroundTimestamp.value
        return if (bgTime > 0 && fgTime >= bgTime) {
            fgTime - bgTime
        } else if (bgTime > 0 && _appState.value == ApplicationLifecycleState.BACKGROUND) {
            System.currentTimeMillis() - bgTime
        } else {
            0L
        }
    }
}

/**
 * ============================================================================
 * COMPOSE INTEGRATION
 * ============================================================================
 */

/**
 * Creates and remembers a [GameLifecycleObserver] attached to the current [LifecycleOwner].
 * Automatically detaches when the Composable leaves the composition.
 *
 * @param gameStateViewModel The tactical puzzle game state manager to protect.
 * @param lifecycleOwner The lifecycle owner to observe (defaults to LocalLifecycleOwner.current).
 * @param enabled Whether observation is currently active.
 * @param onBackground Optional custom callback when backgrounded.
 * @param onForeground Optional custom callback when foregrounded.
 */
@Composable
fun rememberGameLifecycleObserver(
    gameStateViewModel: GameStateViewModel,
    lifecycleOwner: LifecycleOwner = LocalLifecycleOwner.current,
    enabled: Boolean = true,
    onBackground: (() -> Unit)? = null,
    onForeground: (() -> Unit)? = null
): GameLifecycleObserver {
    val observer = remember(gameStateViewModel) {
        GameLifecycleObserver(
            gameStateViewModel = gameStateViewModel,
            onBackground = onBackground,
            onForeground = onForeground
        )
    }

    DisposableEffect(lifecycleOwner, enabled) {
        if (enabled) {
            observer.attach(lifecycleOwner.lifecycle)
        }
        onDispose {
            observer.detach(lifecycleOwner.lifecycle)
        }
    }

    return observer
}
