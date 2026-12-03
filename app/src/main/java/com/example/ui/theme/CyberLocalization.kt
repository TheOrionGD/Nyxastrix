package com.example.ui.theme

import android.content.Context
import androidx.compose.runtime.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

enum class CyberLanguage(val code: String, val displayName: String, val shortLabel: String) {
    EN("en", "English", "EN"),
    JA("ja", "日本語 (Japanese)", "JA"),
    ES("es", "Español (Spanish)", "ES"),
    DE("de", "Deutsch (German)", "DE")
}

/**
 * Localized string key mapping across all supported cyberpunk languages.
 */
object CyberStrings {
    private val translations = mapOf(
        CyberLanguage.EN to mapOf(
            "app_title" to "NYXASTRIX",
            "hacking_terminal" to "HACKING TERMINAL",
            "cipher_grid" to "CIPHER MATRIX",
            "sync" to "SYNC",
            "moves" to "MOVES",
            "time" to "TIME",
            "high_score" to "HIGH SCORE",
            "total_breached" to "BREACHED",
            "accuracy" to "ACCURACY",
            "speed_bonus" to "SPEED BONUS",
            "accuracy_bonus" to "ACCURACY BONUS",
            "perfect_bonus" to "PERFECT BONUS",
            "total_score" to "TOTAL SCORE",
            "locked" to "LOCKED",
            "routing" to "ROUTING",
            "stream_synchronized" to "STREAM SYNCHRONIZED",
            "conduit_locked" to "CONDUIT LOCKED",
            "jack_in" to "JACK IN // INITIATE BREACH ▶",
            "next_protocol" to "NEXT ENCRYPTION PROTOCOL ▶",
            "reset_matrix" to "RESET MATRIX",
            "retry_protocol" to "RETRY PROTOCOL ↺",
            "override_lockout" to "OVERRIDE (+30s)",
            "cipher_override_complete" to "CIPHER OVERRIDE COMPLETE",
            "all_streams_synchronized" to "ALL DATA STREAMS SYNCHRONIZED & LOCKED",
            "trace_lockout" to "FIREWALL TRACE LOCKOUT",
            "lockout_subtitle" to "COUNTERMEASURES ACTIVATED // ENCRYPTION BREACH PURGED",
            "language" to "LANGUAGE",
            "mission_briefing" to "MISSION BRIEFING",
            "threat_assessment" to "THREAT ASSESSMENT",
            "primary_objective" to "PRIMARY OBJECTIVE",
            "skip_briefing" to "SKIP TELEMETRY >>",
            "clearance" to "CLEARANCE: OMEGA-7",
            "dormant_trace" to "COUNTER-TRACE: DORMANT",
            "active_trace" to "TRACE SWEEPING // TIME SENSITIVE",
            "critical_trace" to "CRITICAL BREACH // TRACE IMMINENT",
            "paused" to "TRACE PAUSED // SYSTEM FROZEN",
            "telemetry_logs" to "TELEMETRY LOGS",
            "clear_logs" to "CLEAR LOGS",
            "stream_console" to "STREAM CONSOLE"
        ),
        CyberLanguage.JA to mapOf(
            "app_title" to "NYXASTRIX",
            "hacking_terminal" to "ハッキング端末",
            "cipher_grid" to "暗号マトリクス",
            "sync" to "同期率",
            "moves" to "操作数",
            "time" to "時間",
            "high_score" to "ハイスコア",
            "total_breached" to "突破完了",
            "accuracy" to "精度",
            "speed_bonus" to "速度ボーナス",
            "accuracy_bonus" to "精度ボーナス",
            "perfect_bonus" to "完全同期ボーナス",
            "total_score" to "総合スコア",
            "locked" to "固定済",
            "routing" to "伝送中",
            "stream_synchronized" to "データストリーム同期完了",
            "conduit_locked" to "回路ロック",
            "jack_in" to "ジャックイン // 侵入開始 ▶",
            "next_protocol" to "次の暗号プロトコル ▶",
            "reset_matrix" to "マトリクスリセット",
            "retry_protocol" to "プロトコル再試行 ↺",
            "override_lockout" to "強制突破 (+30秒)",
            "cipher_override_complete" to "暗号オーバーライド成功",
            "all_streams_synchronized" to "全データストリーム同期・ロック完了",
            "trace_lockout" to "ファイアウォール追跡遮断",
            "lockout_subtitle" to "防衛システム発動 // 暗号化侵入は消去されました",
            "language" to "言語",
            "mission_briefing" to "作戦任務ブリーフィング",
            "threat_assessment" to "脅威レベル評価",
            "primary_objective" to "主作戦目標",
            "skip_briefing" to "スキップ >>",
            "clearance" to "機密権限: オメガ-7",
            "dormant_trace" to "追跡検知: 潜伏中",
            "active_trace" to "追跡走査中 // 残り時間逼迫",
            "critical_trace" to "緊急事態 // 追跡遮断直前",
            "paused" to "追跡停止 // システム凍結中",
            "telemetry_logs" to "テレメトリ・ログ",
            "clear_logs" to "ログ消去",
            "stream_console" to "ストリーム・コンソール"
        ),
        CyberLanguage.ES to mapOf(
            "app_title" to "NYXASTRIX",
            "hacking_terminal" to "TERMINAL DE HACKEO",
            "cipher_grid" to "MATRIZ DE CIFRADO",
            "sync" to "SINC",
            "moves" to "MOVIM",
            "time" to "TIEMPO",
            "high_score" to "RÉCORD",
            "total_breached" to "VULNERADOS",
            "accuracy" to "PRECISIÓN",
            "speed_bonus" to "BONUS VELOCIDAD",
            "accuracy_bonus" to "BONUS PRECISIÓN",
            "perfect_bonus" to "BONUS PERFECTO",
            "total_score" to "PUNTUACIÓN TOTAL",
            "locked" to "BLOQUEADO",
            "routing" to "ENRUTANDO",
            "stream_synchronized" to "FLUJO SINCRONIZADO",
            "conduit_locked" to "CONDUCTO FIJADO",
            "jack_in" to "CONECTAR // INICIAR BRECHA ▶",
            "next_protocol" to "SIGUIENTE PROTOCOLO ▶",
            "reset_matrix" to "REINICIAR MATRIZ",
            "retry_protocol" to "REINTENTAR PROTOCOLO ↺",
            "override_lockout" to "SOBRESCRIBIR (+30s)",
            "cipher_override_complete" to "CIFRADO ANULADO CON ÉXITO",
            "all_streams_synchronized" to "FLUJOS DE DATOS SINCRONIZADOS Y FIJADOS",
            "trace_lockout" to "BLOQUEO POR RASTREO",
            "lockout_subtitle" to "CONTRAMEDIDAS ACTIVAS // INTRUSIÓN PURGADA",
            "language" to "IDIOMA",
            "mission_briefing" to "INFORME DE MISIÓN",
            "threat_assessment" to "NIVEL DE AMENAZA",
            "primary_objective" to "OBJETIVO PRINCIPAL",
            "skip_briefing" to "OMITIR >>",
            "clearance" to "AUTORIZACIÓN: OMEGA-7",
            "dormant_trace" to "RASTREO: LATENTE",
            "active_trace" to "RASTREO ACTIVO // TIEMPO CRÍTICO",
            "critical_trace" to "PELIGRO CRÍTICO // RASTREO INMINENTE",
            "paused" to "PAUSADO // SISTEMA CONGELADO",
            "telemetry_logs" to "REGISTROS DE TELEMETRÍA",
            "clear_logs" to "BORRAR REGISTROS",
            "stream_console" to "CONSOLA DE FLUJO"
        ),
        CyberLanguage.DE to mapOf(
            "app_title" to "NYXASTRIX",
            "hacking_terminal" to "HACKING-TERMINAL",
            "cipher_grid" to "VERSCHLÜSSELUNGSMATRIX",
            "sync" to "SYNC",
            "moves" to "ZÜGE",
            "time" to "ZEIT",
            "high_score" to "BESTWERT",
            "total_breached" to "GEKNACKT",
            "accuracy" to "PRÄZISION",
            "speed_bonus" to "TEMPO-BONUS",
            "accuracy_bonus" to "PRÄZISIONS-BONUS",
            "perfect_bonus" to "PERFEKTIONS-BONUS",
            "total_score" to "GESAMTPUNKTE",
            "locked" to "GESPERRT",
            "routing" to "LEITUNG AKTIV",
            "stream_synchronized" to "DATENSTROM SYNCHRONISIERT",
            "conduit_locked" to "KANAL VERRIEGELT",
            "jack_in" to "EINLOGGEN // ANGRIFF STARTEN ▶",
            "next_protocol" to "NÄCHSTES PROTOKOLL ▶",
            "reset_matrix" to "MATRIX ZURÜCKSETZEN",
            "retry_protocol" to "PROTOKOLL WIEDERHOLEN ↺",
            "override_lockout" to "SPERRE ÜBERBRÜCKEN (+30s)",
            "cipher_override_complete" to "VERSCHLÜSSELUNG DURCHBROCHEN",
            "all_streams_synchronized" to "ALLE DATENSTRÖME SYNCHRONISIERT",
            "trace_lockout" to "SICHERHEITS-SPERRE",
            "lockout_subtitle" to "GEGENMASSNAHMEN AKTIV // SYSTEM BEREINIGT",
            "language" to "SPRACHE",
            "mission_briefing" to "MISSIONS-BRIEFING",
            "threat_assessment" to "BEDROHUNGSSTUFE",
            "primary_objective" to "HAUPTZIEL",
            "skip_briefing" to "ÜBERSPRINGEN >>",
            "clearance" to "SICHERHEITSSTUFE: OMEGA-7",
            "dormant_trace" to "VERFOLGUNG: INAKTIV",
            "active_trace" to "VERFOLGUNG AKTIV // ZEIT BEGRENZT",
            "critical_trace" to "KRITISCHE VERFOLGUNG // SPERRE DROHT",
            "paused" to "PAUSIERT // SYSTEM EINGEFROREN",
            "telemetry_logs" to "TELEMETRIE-PROTOKOLLE",
            "clear_logs" to "PROTOKOLLE LÖSCHEN",
            "stream_console" to "STREAM-KONSOLE"
        )
    )

    fun get(key: String, language: CyberLanguage = CyberLanguageManager.currentLanguage): String {
        return translations[language]?.get(key)
            ?: translations[CyberLanguage.EN]?.get(key)
            ?: key
    }
}

/**
 * Centralized Language State Manager
 */
object CyberLanguageManager {
    private const val PREFS_NAME = "nyxastrix_language_prefs"
    private const val KEY_LANG = "key_selected_language"

    private val _currentLanguageFlow = MutableStateFlow(CyberLanguage.EN)
    val currentLanguageFlow: StateFlow<CyberLanguage> = _currentLanguageFlow.asStateFlow()

    var currentLanguage: CyberLanguage
        get() = _currentLanguageFlow.value
        set(value) {
            _currentLanguageFlow.value = value
        }

    fun init(context: Context) {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val savedCode = prefs.getString(KEY_LANG, CyberLanguage.EN.code) ?: CyberLanguage.EN.code
        val lang = CyberLanguage.values().firstOrNull { it.code == savedCode } ?: CyberLanguage.EN
        _currentLanguageFlow.value = lang
    }

    fun setLanguage(context: Context, language: CyberLanguage) {
        currentLanguage = language
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putString(KEY_LANG, language.code)
            .apply()
    }
}

val LocalCyberLanguage = compositionLocalOf { CyberLanguage.EN }
