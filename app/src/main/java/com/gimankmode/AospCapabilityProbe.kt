package com.gimankmode

import android.app.GameManager
import android.app.NotificationManager
import android.content.Context
import android.net.Uri
import android.os.Build
import android.os.PowerManager
import android.provider.Settings

/**
 * Read-only inventory of public Android capabilities.
 * This class deliberately does not change game modes, thermal policy, power policy,
 * refresh rate, or other device settings.
 */
object AospCapabilityProbe {
    data class Item(val name: String, val state: String, val detail: String)

    fun inspect(context: Context): List<Item> {
        val result = mutableListOf<Item>()

        result += Item(
            "Android GameManager",
            if (Build.VERSION.SDK_INT >= 31) "API_AVAILABLE" else "UNAVAILABLE",
            if (Build.VERSION.SDK_INT >= 31)
                "Public GameManager API exists; changing system game policy may require privileged permission."
            else "Requires Android 12 / API 31 or newer."
        )

        if (Build.VERSION.SDK_INT >= 31) {
            val manager = try {
                context.getSystemService(GameManager::class.java)
            } catch (_: Throwable) { null }
            result += Item(
                "GameManager service",
                if (manager != null) "PRESENT" else "MISSING",
                "Service visibility only; no game mode has been changed."
            )
        }

        val power = context.getSystemService(Context.POWER_SERVICE) as? PowerManager
        result += Item(
            "PowerManager",
            if (power != null) "PRESENT" else "MISSING",
            if (power?.isPowerSaveMode == true) "Battery saver is currently enabled."
            else if (power != null) "Android power service is available; no power policy changed."
            else "Android power service could not be queried."
        )

        if (Build.VERSION.SDK_INT >= 29 && power != null) {
            val thermal = try { power.currentThermalStatus } catch (_: Throwable) { -1 }
            result += Item(
                "Thermal status API",
                if (thermal >= 0) "PRESENT" else "UNKNOWN",
                if (thermal >= 0) "Current thermal status code: $thermal (read-only)."
                else "Thermal status is unavailable to this app or device."
            )
        } else {
            result += Item("Thermal status API", "UNAVAILABLE", "Requires Android 10 / API 29.")
        }

        val overlay = try { Settings.canDrawOverlays(context) } catch (_: Throwable) { false }
        result += Item(
            "Overlay permission",
            if (overlay) "GRANTED" else "NOT_GRANTED",
            "Controls whether the app may request display-over-other-apps UI; not equivalent to Oplus floating-window APIs."
        )

        val notification = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager
        val dnd = if (Build.VERSION.SDK_INT >= 23) {
            try { notification?.isNotificationPolicyAccessGranted == true } catch (_: Throwable) { false }
        } else false
        result += Item(
            "Do Not Disturb policy access",
            if (dnd) "GRANTED" else "NOT_GRANTED",
            "AOSP notification-policy access is separate from Oplus Game DND integration."
        )

        return result
    }
}
