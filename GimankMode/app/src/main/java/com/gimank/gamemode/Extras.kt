package com.gimank.gamemode

data class Stats(val fps: Int?, val cpu: Int?, val gpu: Int?)

class Monitor {
    private var total = 0L
    private var idle = 0L
    private var frames = 0L
    private var time = 0L
    init { Root.run("dumpsys SurfaceFlinger --timestats -enable") }
    fun read(): Stats {
        val out = Root.exec(
            "head -1 /proc/stat; echo GPU $(cat /sys/class/kgsl/kgsl-3d0/gpu_busy_percentage 2>/dev/null); dumpsys SurfaceFlinger --timestats -dump -maxlayers 1 | grep -m1 totalFrames"
        ).second
        var cpu: Int? = null; var gpu: Int? = null; var fps: Int? = null
        for (line in out.lines()) {
            val f = line.trim().split(Regex("\\s+"))
            if (f[0] == "cpu") {
                val n = f.drop(1).take(8).mapNotNull { it.toLongOrNull() }
                if (n.size < 8) continue
                val t = n.sum(); val i = n[3] + n[4]
                if (total > 0 && t > total) cpu = (100 - 100 * (i - idle) / (t - total)).toInt()
                total = t; idle = i
            } else if (f[0] == "GPU" && f.size > 1) gpu = f[1].removeSuffix("%").toIntOrNull()
            else if (line.contains("totalFrames")) {
                val count = line.substringAfter("=").trim().toLongOrNull() ?: continue
                val now = System.nanoTime()
                if (time > 0 && count >= frames) fps = ((count - frames) * 1_000_000_000L / (now - time)).toInt()
                frames = count; time = now
            }
        }
        return Stats(fps, cpu, gpu)
    }
}
