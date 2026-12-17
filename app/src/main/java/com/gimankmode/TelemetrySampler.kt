package com.gimankmode

import java.io.File

/**
 * Read-only CPU utilization sampler based on Linux aggregate /proc/stat counters.
 * The first sample establishes a baseline; subsequent samples report the delta.
 */
class TelemetrySampler {
    private var previousTotal: Long? = null
    private var previousIdle: Long? = null

    data class CpuSample(
        val utilizationPercent: Float?,
        val source: String = "/proc/stat",
        val status: String,
        val frequencySummary: String? = null
    )

    @Synchronized
    fun sampleCpu(): CpuSample {
        val frequency = readAverageFrequency()
        return try {
            val line = File("/proc/stat").useLines { lines ->
                lines.firstOrNull { it.startsWith("cpu ") }
            } ?: return CpuSample(null, status = "CPU counters unavailable", frequencySummary = frequency)

            val values = line.trim().split(Regex("\\s+")).drop(1).map { it.toLong() }
            if (values.size < 4) return CpuSample(null, status = "CPU counters incomplete", frequencySummary = frequency)

            val idle = values[3] + (values.getOrNull(4) ?: 0L)
            val total = values.sum()
            val oldTotal = previousTotal
            val oldIdle = previousIdle
            previousTotal = total
            previousIdle = idle

            if (oldTotal == null || oldIdle == null) {
                CpuSample(null, status = "Sampling baseline…", frequencySummary = frequency)
            } else {
                val totalDelta = total - oldTotal
                val idleDelta = idle - oldIdle
                if (totalDelta <= 0L || idleDelta < 0L) {
                    CpuSample(null, status = "Waiting for valid CPU counter delta", frequencySummary = frequency)
                } else {
                    val busy = (totalDelta - idleDelta).coerceIn(0L, totalDelta)
                    CpuSample((busy.toDouble() * 100.0 / totalDelta).toFloat(), status = "Live · read-only", frequencySummary = frequency)
                }
            }
        } catch (_: SecurityException) {
            CpuSample(null, status = "CPU counters blocked by system", frequencySummary = frequency)
        } catch (_: Exception) {
            CpuSample(null, status = "CPU counters unavailable", frequencySummary = frequency)
        }
    }
    private fun readAverageFrequency(): String? {
        return try {
            val cpuRoot = File("/sys/devices/system/cpu")
            val coreValues = cpuRoot.listFiles()
                ?.filter { it.name.matches(Regex("cpu[0-9]+")) }
                ?.mapNotNull { core ->
                    val file = File(core, "cpufreq/scaling_cur_freq")
                    val khz = if (file.canRead()) file.readText().trim().toLongOrNull() else null
                    khz?.takeIf { it > 0L }
                }.orEmpty()

            val values = if (coreValues.isNotEmpty()) coreValues else {
                File(cpuRoot, "cpufreq").listFiles()
                    ?.filter { it.name.startsWith("policy") }
                    ?.mapNotNull { policy ->
                        val file = File(policy, "scaling_cur_freq")
                        val khz = if (file.canRead()) file.readText().trim().toLongOrNull() else null
                        khz?.takeIf { it > 0L }
                    }.orEmpty()
            }
            if (values.isEmpty()) null
            else "avg " + String.format(java.util.Locale.US, "%.0f", values.average() / 1000.0) + " MHz"
        } catch (_: Exception) {
            null
        }
    }

}
