package com.example.data.datastore

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.stringPreferencesKey
import com.example.ui.theme.AnimationIntensity
import com.example.ui.theme.AppearanceSettings
import com.example.ui.theme.AppThemeMode
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import java.io.IOException

/**
 * ============================================================================
 * APPEARANCE PREFERENCES DATASTORE
 *
 * Persists user appearance preferences across application launches:
 * - Theme mode (System, Light, Dark)
 * - Animation intensity (Reduced, Balanced, Expressive)
 * - Interface animations toggle
 * - Screen transitions toggle
 * - Digital glitch overlay toggle
 * - Compact density toggle
 * - Haptic feedback toggle
 * ============================================================================
 */
class AppearancePreferencesDataStore(private val context: Context) {

    private val dataStore = context.applicationContext.nyxastrixDataStore

    companion object {
        val KEY_THEME_MODE = stringPreferencesKey("appearance_theme_mode")
        val KEY_ANIM_INTENSITY = stringPreferencesKey("appearance_anim_intensity")
        val KEY_INTERFACE_ANIMATIONS = booleanPreferencesKey("appearance_interface_animations")
        val KEY_SCREEN_TRANSITIONS = booleanPreferencesKey("appearance_screen_transitions")
        val KEY_GLITCH_OVERLAY = booleanPreferencesKey("appearance_glitch_overlay")
        val KEY_COMPACT_DENSITY = booleanPreferencesKey("appearance_compact_density")
        val KEY_HAPTICS = booleanPreferencesKey("appearance_haptics")

        @Volatile
        private var INSTANCE: AppearancePreferencesDataStore? = null

        fun getInstance(context: Context): AppearancePreferencesDataStore {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: AppearancePreferencesDataStore(context).also {
                    INSTANCE = it
                }
            }
        }
    }

    private val _settingsState = MutableStateFlow(AppearanceSettings())
    val settingsState: StateFlow<AppearanceSettings> = _settingsState.asStateFlow()

    val settingsFlow: Flow<AppearanceSettings> = dataStore.data
        .catch { exception ->
            if (exception is IOException) {
                emit(emptyPreferences())
            } else {
                throw exception
            }
        }
        .map { prefs ->
            val themeStr = prefs[KEY_THEME_MODE] ?: AppThemeMode.DARK.name
            val themeMode = try {
                AppThemeMode.valueOf(themeStr)
            } catch (_: Exception) {
                AppThemeMode.DARK
            }

            val animStr = prefs[KEY_ANIM_INTENSITY] ?: AnimationIntensity.BALANCED.name
            val animIntensity = try {
                AnimationIntensity.valueOf(animStr)
            } catch (_: Exception) {
                AnimationIntensity.BALANCED
            }

            val settings = AppearanceSettings(
                themeMode = themeMode,
                animationIntensity = animIntensity,
                interfaceAnimationsEnabled = prefs[KEY_INTERFACE_ANIMATIONS] ?: true,
                screenTransitionsEnabled = prefs[KEY_SCREEN_TRANSITIONS] ?: true,
                glitchOverlayEnabled = prefs[KEY_GLITCH_OVERLAY] ?: true,
                compactDensity = prefs[KEY_COMPACT_DENSITY] ?: false,
                hapticFeedbackEnabled = prefs[KEY_HAPTICS] ?: true
            )
            _settingsState.value = settings
            settings
        }

    suspend fun updateSettings(settings: AppearanceSettings) {
        _settingsState.value = settings
        dataStore.edit { prefs ->
            prefs[KEY_THEME_MODE] = settings.themeMode.name
            prefs[KEY_ANIM_INTENSITY] = settings.animationIntensity.name
            prefs[KEY_INTERFACE_ANIMATIONS] = settings.interfaceAnimationsEnabled
            prefs[KEY_SCREEN_TRANSITIONS] = settings.screenTransitionsEnabled
            prefs[KEY_GLITCH_OVERLAY] = settings.glitchOverlayEnabled
            prefs[KEY_COMPACT_DENSITY] = settings.compactDensity
            prefs[KEY_HAPTICS] = settings.hapticFeedbackEnabled
        }
    }
}
