package com.gimankmode.compat

/**
 * Capability states used by the AOSP adaptation layer.
 * A capability must remain unavailable until a real runtime test passes.
 */
enum class CapabilityState {
    NOT_ANALYZED,
    OEM_DEPENDENCY_REQUIRED,
    AOSP_ADAPTER_IN_PROGRESS,
    AVAILABLE,
    UNSUPPORTED
}

data class Capability(
    val id: String,
    val title: String,
    val state: CapabilityState,
    val evidence: String
)

/**
 * Initial map derived from static APK analysis notes.
 * This is a planning inventory, not a claim that the APIs are callable.
 */
object OplusCapabilityCatalog {
    val entries = listOf(
        Capability("game_library", "Game library", CapabilityState.NOT_ANALYZED,
            "Original entry path is JumpSpaceActivity; source resources still need reconstruction."),
        Capability("game_dock", "In-game dock", CapabilityState.OEM_DEPENDENCY_REQUIRED,
            "GameDockService and GameSpaceInterfaceService are OEM components."),
        Capability("floating_tools", "Floating tools", CapabilityState.OEM_DEPENDENCY_REQUIRED,
            "FloatWindowManagerService requires runtime permission and window-flow analysis."),
        Capability("fps_assistant", "FPS assistant", CapabilityState.OEM_DEPENDENCY_REQUIRED,
            "Original FPS assistant classes are identified; measured FPS source is not yet validated."),
        Capability("gpu_telemetry", "GPU telemetry", CapabilityState.AOSP_ADAPTER_IN_PROGRESS,
            "Read-only sysfs access is device and kernel dependent."),
        Capability("performance_controls", "Performance controls", CapabilityState.UNSUPPORTED,
            "No undocumented OEM tuning or thermal writes are enabled in the bootstrap.")
    )
}
