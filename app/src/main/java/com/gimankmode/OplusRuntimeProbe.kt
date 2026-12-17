package com.gimankmode

import android.content.Context
import android.content.pm.PackageManager

/**
 * Read-only inventory of the Oplus package/component contract discovered during
 * static analysis. It never binds services or invokes private Binder methods.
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
            listOf(
                "business.module.game.GameDockService",
                "business.module.game.GameSpaceInterfaceService",
                "business.module.game.FloatWindowManagerService",
                "business.module.game.GameEventService"
            ),
            listOf(
                "business.module.desktop.JumpSpaceActivity",
                "com.oplus.assistant.activity.StartActivity"
            )
        ),
        Target(
            "com.oplus.cosa",
            listOf(
                "com.oplus.cosa.service.COSAService",
                "com.oplus.cosa.service.GameDaemonService",
                "com.oplus.cosa.service.HyperBoostService"
            ),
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
                    PackageManager.GET_SERVICES or PackageManager.GET_ACTIVITIES or
                        PackageManager.GET_RECEIVERS or PackageManager.GET_PROVIDERS
                )
            } catch (_: PackageManager.NameNotFoundException) {
                null
            } catch (_: SecurityException) {
                null
            }

            if (info == null) {
                "${target.packageName}\nPACKAGE: NOT VISIBLE / NOT INSTALLED"
            } else {
                val services = info.services.orEmpty().map { it.name }.toSet()
                val activities = info.activities.orEmpty().map { it.name }.toSet()
                val serviceLines = target.expectedServices.map { name ->
                    componentLine("SERVICE", name, name in services)
                }
                val activityLines = target.expectedActivities.map { name ->
                    componentLine("ACTIVITY", name, name in activities)
                }
                val version = info.versionName ?: "unknown"
                val enabled = info.applicationInfo?.enabled ?: false
                buildString {
                    append(target.packageName)
                    append("\nPACKAGE: INSTALLED · version ")
                    append(version)
                    append(" · app enabled=")
                    append(enabled)
                    if (serviceLines.isNotEmpty() || activityLines.isNotEmpty()) {
                        append("\n")
                        append((serviceLines + activityLines).joinToString("\n"))
                    }
                }
            }
        } + "\n\nInventory only: declared components are not proof that Android permits launch/bind, nor that required Oplus framework/native dependencies exist."
    }

    private fun componentLine(kind: String, name: String, present: Boolean): String {
        val shortName = name.substringAfterLast('.')
        return "${if (present) "DECLARED" else "NOT DECLARED"}  $kind  $shortName"
    }
}
