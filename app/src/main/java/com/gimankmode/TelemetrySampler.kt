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
}
