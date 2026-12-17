package com.gimankmode

import android.content.Context
import android.content.pm.PackageManager

/**
 * Read-only inventory of Oplus package/component names discovered in static
 * analysis. It does not bind services or invoke private Binder transactions.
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

    @Suppress("DEPRECATION")
    fun inspect(context: Context): String {
        val pm = context.packageManager
        return targets.joinToString("\n\n") { target ->
            val info = try {
                pm.getPackageInfo(
                    target.packageName,
                    PackageManager.GET_SERVICES or PackageManager.GET_ACTIVITIES
                )
            } catch (_: PackageManager.NameNotFoundException) {
                return@joinToString "${target.packageName}\nPACKAGE: NOT FOUND (or hidden by package visibility)"
            } catch (_: SecurityException) {
                return@joinToString "${target.packageName}\nPACKAGE: BLOCKED · package query denied"
            }

            if (info == null) {
                "${target.packageName}\nPACKAGE: UNKNOWN"
            } else {
                val services = info.services.orEmpty().map { it.name }.toSet()
                val activities = info.activities.orEmpty().map { it.name }.toSet()
                val serviceLines = target.expectedServices.map { simpleName ->
                    componentLine("SERVICE", simpleName, services.any { it == simpleName || it.endsWith(".$simpleName") })
                }
                val activityLines = target.expectedActivities.map { simpleName ->
                    componentLine("ACTIVITY", simpleName, activities.any { it == simpleName || it.endsWith(".$simpleName") })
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
            }
        } + "\n\nInventory only: declared components are not proof that Android permits launch/bind or that required Oplus framework/native dependencies exist."
    }

    private fun componentLine(kind: String, name: String, present: Boolean): String =
        "${if (present) "DECLARED" else "NOT DECLARED"}  $kind  $name"
}
