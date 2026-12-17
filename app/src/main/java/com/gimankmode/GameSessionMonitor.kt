package com.gimankmode

import android.app.AppOpsManager
import android.app.usage.UsageEvents
import android.app.usage.UsageStatsManager
import android.content.Context
import android.os.Build
import android.os.Process

/**
 * Detects the foreground state of one user-selected game using Android Usage Access.
 * It does not launch, stop, or otherwise control the selected app.
 */
class GameSessionMonitor(private val context: Context) {
    data class State(val hasAccess: Boolean, val isGameForeground: Boolean, val detail: String)

    fun hasUsageAccess(): Boolean {
        val appOps = context.getSystemService(Context.APP_OPS_SERVICE) as? AppOpsManager
            ?: return false
        return try {
            @Suppress("DEPRECATION")
            appOps.checkOpNoThrow(
                AppOpsManager.OPSTR_GET_USAGE_STATS,
                Process.myUid(),
                context.packageName
            ) == AppOpsManager.MODE_ALLOWED
        } catch (_: Exception) {
            false
        }
    }

    fun inspect(selectedPackage: String?): State {
        if (!hasUsageAccess()) {
            return State(false, false, "Usage Access permission is required for foreground game detection.")
        }
        if (selectedPackage.isNullOrBlank()) {
            return State(true, false, "Choose a game to monitor.")
        }

        return try {
            val manager = context.getSystemService(Context.USAGE_STATS_SERVICE) as UsageStatsManager
            val end = System.currentTimeMillis()
            val events = manager.queryEvents(end - 60_000L, end)
            val event = UsageEvents.Event()
            var latestType: Int? = null
            var latestTime = 0L
            while (events.hasNextEvent()) {
                events.getNextEvent(event)
                if (event.packageName == selectedPackage && event.timeStamp >= latestTime) {
                    latestTime = event.timeStamp
                    latestType = event.eventType
                }
            }

            val age = end - latestTime
            val foreground = latestType == UsageEvents.Event.ACTIVITY_RESUMED && age <= 15_000L
            val detail = when {
                latestTime == 0L -> "No recent foreground event for the selected game."
                foreground -> "Selected game is foreground (Usage Access event)."
                else -> "Selected game is not currently confirmed in foreground."
            }
            State(true, foreground, detail)
        } catch (_: SecurityException) {
            State(false, false, "Android denied Usage Access event queries.")
        } catch (_: Exception) {
            State(true, false, "Foreground event data is unavailable on this ROM.")
        }
    }
}
