package com.example

import androidx.lifecycle.DefaultLifecycleObserver
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.LifecycleObserver
import androidx.lifecycle.LifecycleOwner
import com.example.engine.ApplicationLifecycleState
import com.example.engine.GameLifecycleObserver
import com.example.ui.viewmodel.GameStateViewModel
import com.example.ui.viewmodel.TurnPhase
import org.junit.After
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test

/**
 * Unit tests verifying GameLifecycleObserver tracks Application state (Foreground/Background)
 * and triggers pause/resume on GameStateViewModel to prevent state loss during interruptions.
 */
class GameLifecycleObserverTest {

    private lateinit var viewModel: GameStateViewModel
    private lateinit var observer: GameLifecycleObserver
    private lateinit var testLifecycleOwner: SimpleTestLifecycleOwner

    private class SimpleTestLifecycle(private val owner: LifecycleOwner) : Lifecycle() {
        private val observers = mutableListOf<LifecycleObserver>()
        var state: State = State.INITIALIZED

        override fun addObserver(observer: LifecycleObserver) {
            observers.add(observer)
        }

        override fun removeObserver(observer: LifecycleObserver) {
            observers.remove(observer)
        }

        override val currentState: State get() = state

        fun dispatch(event: Event) {
            state = event.targetState
            observers.toList().forEach { obs ->
                if (obs is DefaultLifecycleObserver) {
                    when (event) {
                        Event.ON_START -> obs.onStart(owner)
                        Event.ON_RESUME -> obs.onResume(owner)
                        Event.ON_PAUSE -> obs.onPause(owner)
                        Event.ON_STOP -> obs.onStop(owner)
                        Event.ON_DESTROY -> obs.onDestroy(owner)
                        else -> Unit
                    }
                }
                if (obs is LifecycleEventObserver) {
                    obs.onStateChanged(owner, event)
                }
            }
        }
    }

    private class SimpleTestLifecycleOwner : LifecycleOwner {
        val testLifecycle = SimpleTestLifecycle(this)
        override val lifecycle: Lifecycle get() = testLifecycle

        fun handleEvent(event: Lifecycle.Event) {
            testLifecycle.dispatch(event)
        }
    }

    @Before
    fun setUp() {
        viewModel = GameStateViewModel()
        testLifecycleOwner = SimpleTestLifecycleOwner()
        testLifecycleOwner.handleEvent(Lifecycle.Event.ON_CREATE)
    }

    @After
    fun tearDown() {
        viewModel.stopTurnTimer()
        if (::observer.isInitialized) {
            observer.detach()
        }
    }

    @Test
    fun testObserverInitialState() {
        observer = GameLifecycleObserver(gameStateViewModel = viewModel)
        assertEquals(ApplicationLifecycleState.UNKNOWN, observer.appState.value)
        assertFalse(observer.isAttached.value)
        assertEquals(0, observer.totalInterruptionsCount.value)
    }

    @Test
    fun testAttachAndForegroundTransition() {
        observer = GameLifecycleObserver(gameStateViewModel = viewModel)
        testLifecycleOwner.handleEvent(Lifecycle.Event.ON_START)
        observer.attach(testLifecycleOwner.lifecycle)

        assertTrue(observer.isAttached.value)
        assertEquals(ApplicationLifecycleState.FOREGROUND, observer.appState.value)
    }

    @Test
    fun testBackgroundTransitionPausesViewModelAndTimer() {
        observer = GameLifecycleObserver(gameStateViewModel = viewModel)
        testLifecycleOwner.handleEvent(Lifecycle.Event.ON_START)
        testLifecycleOwner.handleEvent(Lifecycle.Event.ON_RESUME)
        observer.attach(testLifecycleOwner.lifecycle)

        // Ensure timer is active
        viewModel.startTurnTimer(30)
        assertTrue("Timer should be running initially", viewModel.uiState.value.isTimerRunning)
        assertFalse("Game should not be paused initially", viewModel.uiState.value.isGamePaused)

        // App goes to background (user pressed home or incoming call)
        testLifecycleOwner.handleEvent(Lifecycle.Event.ON_PAUSE)
        testLifecycleOwner.handleEvent(Lifecycle.Event.ON_STOP)

        assertEquals("State should be BACKGROUND", ApplicationLifecycleState.BACKGROUND, observer.appState.value)
        assertEquals("Total interruptions count should be 1", 1, observer.totalInterruptionsCount.value)
        assertTrue("Game should be marked as paused", viewModel.uiState.value.isGamePaused)
        assertTrue("Should be marked as interrupted by background", viewModel.uiState.value.wasInterruptedByBackground)
        assertFalse("Timer should be paused to prevent unfair timeout", viewModel.uiState.value.isTimerRunning)

        // Check tactical log contains preservation message
        val logs = viewModel.uiState.value.combatLogs
        assertTrue(
            "Log should record background suspension",
            logs.any { it.message.contains("NEURAL STATE PRESERVED") || it.message.contains("BACKGROUND") }
        )
    }

    @Test
    fun testForegroundResumeRestoresTimerAndState() {
        observer = GameLifecycleObserver(gameStateViewModel = viewModel)
        testLifecycleOwner.handleEvent(Lifecycle.Event.ON_START)
        testLifecycleOwner.handleEvent(Lifecycle.Event.ON_RESUME)
        observer.attach(testLifecycleOwner.lifecycle)

        viewModel.startTurnTimer(25)

        // Trigger background
        testLifecycleOwner.handleEvent(Lifecycle.Event.ON_PAUSE)
        testLifecycleOwner.handleEvent(Lifecycle.Event.ON_STOP)
        assertTrue(viewModel.uiState.value.isGamePaused)

        // User returns to app (Foreground)
        testLifecycleOwner.handleEvent(Lifecycle.Event.ON_START)
        testLifecycleOwner.handleEvent(Lifecycle.Event.ON_RESUME)

        assertEquals("State should be FOREGROUND", ApplicationLifecycleState.FOREGROUND, observer.appState.value)
        assertFalse("Game should no longer be paused", viewModel.uiState.value.isGamePaused)
        assertFalse("wasInterruptedByBackground should be cleared", viewModel.uiState.value.wasInterruptedByBackground)
        assertTrue("Timer should resume running", viewModel.uiState.value.isTimerRunning)
        assertEquals("Timer seconds should be preserved at 25", 25, viewModel.uiState.value.turnTimeRemainingSeconds)

        // Check tactical log contains restored message
        val logs = viewModel.uiState.value.combatLogs
        assertTrue(
            "Log should record tactical link restored",
            logs.any { it.message.contains("TACTICAL LINK RESTORED") || it.message.contains("FOREGROUND") }
        )
    }

    @Test
    fun testManualBackgroundAndForegroundTriggers() {
        var bgCallbackTriggered = false
        var fgCallbackTriggered = false

        observer = GameLifecycleObserver(
            gameStateViewModel = viewModel,
            onBackground = { bgCallbackTriggered = true },
            onForeground = { fgCallbackTriggered = true }
        )

        // Simulate start in foreground
        observer.triggerForeground()
        assertEquals(ApplicationLifecycleState.FOREGROUND, observer.appState.value)

        // Simulate background interruption
        viewModel.startTurnTimer(30)
        observer.triggerBackground()
        assertEquals(ApplicationLifecycleState.BACKGROUND, observer.appState.value)
        assertTrue("Background callback must fire", bgCallbackTriggered)
        assertTrue("Game state should be paused", viewModel.uiState.value.isGamePaused)

        // Simulate foreground return
        observer.triggerForeground()
        assertEquals(ApplicationLifecycleState.FOREGROUND, observer.appState.value)
        assertTrue("Foreground callback must fire", fgCallbackTriggered)
        assertFalse("Game state should unpause", viewModel.uiState.value.isGamePaused)
    }

    @Test
    fun testExplicitPauseAndResumeGame() {
        viewModel.startTurnTimer(30)
        assertTrue(viewModel.uiState.value.isTimerRunning)

        viewModel.pauseGame()
        assertTrue("isGamePaused should be true", viewModel.uiState.value.isGamePaused)
        assertFalse("Timer should stop running", viewModel.uiState.value.isTimerRunning)

        viewModel.resumeGame()
        assertFalse("isGamePaused should be false", viewModel.uiState.value.isGamePaused)
        assertTrue("Timer should resume", viewModel.uiState.value.isTimerRunning)
    }

    @Test
    fun testElapsedBackgroundDurationCalculation() {
        observer = GameLifecycleObserver(gameStateViewModel = viewModel)
        observer.triggerForeground()
        observer.triggerBackground()

        val elapsed = observer.getElapsedBackgroundDurationMs()
        assertTrue("Elapsed background time should be >= 0", elapsed >= 0)
    }
}
