package com.hrk.performancemonitoring.sdk.tracker

import android.os.Handler
import android.os.Looper
import com.hrk.performancemonitoring.sdk.PerformanceCallback
import com.hrk.performancemonitoring.sdk.model.MemoryMetrics
import java.lang.Runtime
import java.util.concurrent.atomic.AtomicBoolean

/**
 * Samples memory usage (Java heap) at a fixed interval and reports via callback.
 */
internal class MemoryMonitor(
    private val callback: PerformanceCallback,
    private val intervalMs: Long = 30_000L
) {
    private val mainHandler = Handler(Looper.getMainLooper())
    private val running = AtomicBoolean(false)

    private val sampleRunnable = object : Runnable {
        override fun run() {
            if (!running.get()) return
            val runtime = Runtime.getRuntime()
            val usedMemoryBytes = runtime.totalMemory() - runtime.freeMemory()
            val maxMemoryBytes = runtime.maxMemory()
            val freeMemoryBytes = runtime.freeMemory()
            val usagePercent = if (maxMemoryBytes > 0) {
                100f * usedMemoryBytes / maxMemoryBytes
            } else 0f
            callback.onMemorySample(
                MemoryMetrics(
                    usedMemoryBytes = usedMemoryBytes,
                    maxMemoryBytes = maxMemoryBytes,
                    freeMemoryBytes = freeMemoryBytes,
                    usagePercent = usagePercent
                )
            )
            mainHandler.postDelayed(this, intervalMs)
        }
    }

    fun start() {
        if (running.compareAndSet(false, true)) {
            mainHandler.post(sampleRunnable)
        }
    }

    fun stop() {
        running.set(false)
        mainHandler.removeCallbacks(sampleRunnable)
    }
}
