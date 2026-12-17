package com.gimankmode

import java.io.File

/**
 * Best-effort, read-only GPU telemetry.
 *
 * Android does not expose a universal public API for per-device GPU load or clock.
 * This sampler checks a small set of common Linux/Android sysfs nodes and reports
 * unavailable when the current kernel does not expose a readable value.
 *
 * Values are diagnostic samples, not guaranteed vendor-calibrated measurements.
 */
class GpuTelemetrySampler {
    data class GpuSample(
        val loadPercent: Int?,
        val frequencyMhz: Long?,
        val source: String,
        val status: String
    )

    @Synchronized
    fun sample(): GpuSample {
        val loadCandidates = listOf(
            "/sys/class/kgsl/kgsl-3d0/gpu_busy_percentage",
            "/sys/class/kgsl/kgsl-3d0/devfreq/load",
            "/sys/class/devfreq/gpu/load",
            "/sys/class/devfreq/1c00000.gpu/load",
            "/sys/devices/platform/soc/1c00000.gpu/devfreq/1c00000.gpu/load"
        )
        val frequencyCandidates = listOf(
            "/sys/class/kgsl/kgsl-3d0/gpuclk",
            "/sys/class/kgsl/kgsl-3d0/devfreq/cur_freq",
            "/sys/class/devfreq/gpu/cur_freq",
            "/sys/class/devfreq/1c00000.gpu/cur_freq",
            "/sys/devices/platform/soc/1c00000.gpu/devfreq/1c00000.gpu/cur_freq"
        )

        val loadEntry = readFirst(loadCandidates) { raw ->
            raw.trim().removeSuffix("%").toIntOrNull()?.takeIf { it in 0..100 }
        }
        val frequencyEntry = readFirst(frequencyCandidates) { raw ->
            frequencyToMhz(raw)
        }

        val sources = listOfNotNull(loadEntry?.first, frequencyEntry?.first)
        val status = when {
            loadEntry != null && frequencyEntry != null -> "Read-only sysfs sample"
            loadEntry != null -> "GPU load available; clock unavailable"
            frequencyEntry != null -> "GPU clock available; load unavailable"
            else -> "No readable GPU telemetry node"
        }
        return GpuSample(
            loadPercent = loadEntry?.second,
            frequencyMhz = frequencyEntry?.second,
            source = if (sources.isEmpty()) "none" else sources.joinToString(),
            status = status
        )
    }

    internal fun frequencyToMhz(raw: String): Long? {
        val value = raw.trim().toLongOrNull()?.takeIf { it > 0L } ?: return null
        // Common Android drivers expose Hz, kHz, or already-normalized MHz.
        return when {
            value >= 100_000_000L -> value / 1_000_000L
            value >= 100_000L -> value / 1_000L
            else -> value
        }.takeIf { it > 0L }
    }

    private fun <T : Any> readFirst(paths: List<String>, parse: (String) -> T?): Pair<String, T>? {
        for (path in paths) {
            try {
                val file = File(path)
                if (!file.isFile || !file.canRead()) continue
                val parsed = parse(file.readText())
                if (parsed != null) return path to parsed
            } catch (_: SecurityException) {
                // Continue: access varies by ROM, SELinux policy, and kernel.
            } catch (_: Exception) {
                // A disappearing or malformed node is treated as unavailable.
            }
        }
        return null
    }
}
