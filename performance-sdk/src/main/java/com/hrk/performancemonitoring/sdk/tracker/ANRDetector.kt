package com.hrk.performancemonitoring.sdk.tracker

import android.os.Handler
import android.os.Looper
import com.hrk.performancemonitoring.sdk.PerformanceCallback
import com.hrk.performancemonitoring.sdk.model.ANRMetrics
import java.util.concurrent.atomic.AtomicBoolean

/**
 * Detects ANR by posting a tick to the main thread and checking if it runs
 * within a threshold. If the main thread is blocked longer than [thresholdMs],
 * an ANR is reported.
 */
internal class ANRDetector(
    private val callback: PerformanceCallback,
    private val thresholdMs: Long = 5000L
) {
    private val mainHandler = Handler(Looper.getMainLooper())
    private val running = AtomicBoolean(false)
    private var lastTickTime: Long = 0
    private var checkRunnable: Runnable? = null

    private val tickRunnable = object : Runnable {
        override fun run() {
            if (!running.get()) return
            val now = System.currentTimeMillis()
            lastTickTime = now
            checkRunnable?.let { mainHandler.postDelayed(it, thresholdMs) }
        }
    }

    init {
        checkRunnable = Runnable {
            if (!running.get()) return@Runnable
            val now = System.currentTimeMillis()
            val elapsed = now - lastTickTime
            if (elapsed >= thresholdMs) {
                val mainThread = Looper.getMainLooper().thread
                val stackTrace = mainThread.stackTrace
                val stackTraceString = stackTrace.joinToString("\n") { it.toString() }
                callback.onANR(
                    ANRMetrics(
                        blockDurationMs = elapsed,
                        mainThreadStackTrace = stackTraceString
                    )
                )
            }
            mainHandler.post(tickRunnable)
        }
    }

    fun start() {
        if (running.compareAndSet(false, true)) {
            lastTickTime = System.currentTimeMillis()
            mainHandler.post(tickRunnable)
        }
    }

    fun stop() {
        running.set(false)
        checkRunnable?.let { mainHandler.removeCallbacks(it) }
        mainHandler.removeCallbacks(tickRunnable)
    }
}
