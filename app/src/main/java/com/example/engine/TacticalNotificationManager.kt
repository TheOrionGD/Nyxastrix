package com.example.engine

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.example.MainActivity
import com.example.R

/**
 * ============================================================================
 * TACTICAL NOTIFICATION MANAGER
 *
 * Implements real-time phone notifications based on user actions in the app:
 * - Mission completions & tactical victories
 * - Classified achievements unlocked
 * - Agent profile onboarding & activation
 * - Daily protocol alerts
 * - Direct test alert from Settings
 * ============================================================================
 */
class TacticalNotificationManager private constructor(context: Context) {

    private val appContext = context.applicationContext
    private val notificationManager = appContext.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

    companion object {
        const val CHANNEL_ID = "tactical_alerts_channel"
        private const val CHANNEL_NAME = "Tactical Alerts & Intel"
        private const val CHANNEL_DESC = "Operational updates, mission achievements, and cyber telemetry"

        @Volatile
        private var INSTANCE: TacticalNotificationManager? = null

        fun getInstance(context: Context): TacticalNotificationManager {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: TacticalNotificationManager(context).also { INSTANCE = it }
            }
        }
    }

    init {
        createNotificationChannel()
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val importance = NotificationManager.IMPORTANCE_DEFAULT
            val channel = NotificationChannel(CHANNEL_ID, CHANNEL_NAME, importance).apply {
                description = CHANNEL_DESC
                enableVibration(true)
                enableLights(true)
                lightColor = 0xFFFF3B45.toInt() // Red accent #FF3B45
            }
            notificationManager.createNotificationChannel(channel)
        }
    }

    fun hasNotificationPermission(): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ContextCompat.checkSelfPermission(
                appContext,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
        } else {
            NotificationManagerCompat.from(appContext).areNotificationsEnabled()
        }
    }

    private fun getPendingIntent(): PendingIntent {
        val intent = Intent(appContext, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val flags = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        } else {
            PendingIntent.FLAG_UPDATE_CURRENT
        }
        return PendingIntent.getActivity(appContext, 0, intent, flags)
    }

    fun postMissionSuccess(missionTitle: String, xpEarned: Int, creditsEarned: Int) {
        if (!hasNotificationPermission()) return

        val builder = NotificationCompat.Builder(appContext, CHANNEL_ID)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle("MISSION PROTOCOL CLEARED")
            .setContentText("[SUCCESS] $missionTitle completed! +$xpEarned XP, +$creditsEarned Credits.")
            .setStyle(NotificationCompat.BigTextStyle().bigText(
                "Tactical operation \"$missionTitle\" successfully executed.\n" +
                "Telemetry verified. Intelligence points: +$xpEarned XP. Operational credits: +$creditsEarned."
            ))
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setColor(0xFFFF3B45.toInt())
            .setContentIntent(getPendingIntent())
            .setAutoCancel(true)

        try {
            NotificationManagerCompat.from(appContext).notify(1001, builder.build())
        } catch (_: SecurityException) {}
    }

    fun postAchievementUnlocked(achievementTitle: String, description: String) {
        if (!hasNotificationPermission()) return

        val builder = NotificationCompat.Builder(appContext, CHANNEL_ID)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle("CLASSIFIED INTEL UNLOCKED")
            .setContentText("[ACHIEVEMENT] $achievementTitle: $description")
            .setStyle(NotificationCompat.BigTextStyle().bigText(
                "Decryption complete. New intelligence record stored in archives:\n" +
                "\"$achievementTitle\" — $description"
            ))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setColor(0xFFFF3B45.toInt())
            .setContentIntent(getPendingIntent())
            .setAutoCancel(true)

        try {
            NotificationManagerCompat.from(appContext).notify(1002, builder.build())
        } catch (_: SecurityException) {}
    }

    fun postAgentEnlisted(callsign: String) {
        if (!hasNotificationPermission()) return

        val builder = NotificationCompat.Builder(appContext, CHANNEL_ID)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle("AGENT CREDENTIALS ACTIVATED")
            .setContentText("Agent $callsign inducted into Cyber Defense Command.")
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setColor(0xFFFF3B45.toInt())
            .setContentIntent(getPendingIntent())
            .setAutoCancel(true)

        try {
            NotificationManagerCompat.from(appContext).notify(1003, builder.build())
        } catch (_: SecurityException) {}
    }

    fun postDailyProtocolAlert(challengeTitle: String) {
        if (!hasNotificationPermission()) return

        val builder = NotificationCompat.Builder(appContext, CHANNEL_ID)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle("DAILY TACTICAL DIRECTIVE")
            .setContentText("[ACTIVE] Directive: $challengeTitle is live for deployment.")
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setColor(0xFFFF3B45.toInt())
            .setContentIntent(getPendingIntent())
            .setAutoCancel(true)

        try {
            NotificationManagerCompat.from(appContext).notify(1004, builder.build())
        } catch (_: SecurityException) {}
    }

    fun postBreachCountermeasureAlert(systemName: String, threatLevel: String) {
        if (!hasNotificationPermission()) return

        val builder = NotificationCompat.Builder(appContext, CHANNEL_ID)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle("FIREWALL BREACH CONTAINED")
            .setContentText("Threat Level $threatLevel incident in $systemName neutralized.")
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setColor(0xFFFF3B45.toInt())
            .setContentIntent(getPendingIntent())
            .setAutoCancel(true)

        try {
            NotificationManagerCompat.from(appContext).notify(1005, builder.build())
        } catch (_: SecurityException) {}
    }

    fun postTestNotification() {
        if (!hasNotificationPermission()) return

        val builder = NotificationCompat.Builder(appContext, CHANNEL_ID)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle("TACTICAL TELEMETRY ACTIVE")
            .setContentText("Encrypted communication link verified. Liquid Glass interface operational.")
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setColor(0xFFFF3B45.toInt())
            .setContentIntent(getPendingIntent())
            .setAutoCancel(true)

        try {
            NotificationManagerCompat.from(appContext).notify(1099, builder.build())
        } catch (_: SecurityException) {}
    }
}
