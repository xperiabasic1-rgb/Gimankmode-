package com.gimankmode

import android.content.pm.ComponentInfo
import android.content.Context
import android.content.pm.PackageManager

/**
 * Read-only inventory of Oplus package/component declarations discovered in
 * static analysis. It does not bind services or invoke private Binder calls.
 */
object OplusRuntimeProbe {
    private data class Target(
        val packageName: String,
        val expectedServices: List<String>,
        val expectedActivities: List<String>
    )

    private val targets = listOf(
        Target(
            "com.oplus.games",
            listOf("GameDockService", "GameSpaceInterfaceService", "FloatWindowManagerService", "GameEventService"),
            listOf("JumpSpaceActivity", "StartActivity")
        ),
        Target(
            "com.oplus.cosa",
            listOf("COSAService", "GameDaemonService", "HyperBoostService"),
            emptyList()
        ),
        Target("com.oplus.colorx", emptyList(), emptyList())
    )

    fun inspect(context: Context): String {
        val pm = context.packageManager
        return targets.joinToString("\n\n") { target ->
            val info = try {
                pm.getPackageInfo(
                    target.packageName,
                    PackageManager.PackageInfoFlags.of(
                        (PackageManager.GET_SERVICES or PackageManager.GET_ACTIVITIES).toLong()
                    )
                )
            } catch (_: PackageManager.NameNotFoundException) {
                return@joinToString "${target.packageName}\nPACKAGE: NOT FOUND (or hidden by package visibility)"
            } catch (_: SecurityException) {
                return@joinToString "${target.packageName}\nPACKAGE: BLOCKED · package query denied"
            }

            val services = info.services.orEmpty().toList()
            val activities = info.activities.orEmpty().toList()
            val serviceLines = target.expectedServices.map { simpleName ->
                componentLines("SERVICE", simpleName, services)
            }
            val activityLines = target.expectedActivities.map { simpleName ->
                componentLines("ACTIVITY", simpleName, activities)
            }
            buildString {
                append(target.packageName)
                append("\nPACKAGE: INSTALLED · version ")
                append(info.versionName ?: "unknown")
                append(" · app enabled=")
                append(info.applicationInfo?.enabled ?: false)
                if (serviceLines.isNotEmpty() || activityLines.isNotEmpty()) {
                    append("\n")
                    append((serviceLines + activityLines).joinToString("\n"))
                }
            }
        } + "\n\nInventory only: declaration and enabled state do not prove launch/bind permission, service health, or Oplus framework/native dependency availability."
    }

    private fun componentLines(
        kind: String,
        expectedSimpleName: String,
        components: List<out ComponentInfo>
    ): String {
        val component = components.firstOrNull { info ->
            info.name == expectedSimpleName || info.name.endsWith(".$expectedSimpleName")
        } ?: return "NOT DECLARED  $kind  $expectedSimpleName"

        val enabled = component.enabled && (component.applicationInfo?.enabled ?: false)
        val permission = when (component) {
            is android.content.pm.ActivityInfo -> component.permission
            is android.content.pm.ServiceInfo -> component.permission
            else -> null
        }
        return buildString {
            append(if (enabled) "ENABLED" else "DISABLED")
            append("  ")
            append(kind)
            append("  ")
            append(component.name)
            append(" · exported=")
            append(component.exported)
            append(" · permission=")
            append(permission ?: "none")
            append(" · process=")
            append(component.processName ?: "default")
            if (kind == "ACTIVITY") {
                val activity = component as? android.content.pm.ActivityInfo
                activity?.targetActivity?.let {
                    append(" · target=")
                    append(it)
                }
            }
        }
    }
}
