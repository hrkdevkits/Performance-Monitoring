package com.hrk.performancemonitoring.sdk

import android.app.Application
import com.hrk.performancemonitoring.sdk.tracker.ANRDetector
import com.hrk.performancemonitoring.sdk.tracker.AppStartTracker
import com.hrk.performancemonitoring.sdk.tracker.FrameDropTracker
import com.hrk.performancemonitoring.sdk.tracker.MemoryMonitor
import com.hrk.performancemonitoring.sdk.tracker.NetworkLatencyTracker

/**
 * Performance Monitoring SDK.
 *
 * Tracks:
 * - App start time (cold/warm)
 * - Frame drops
 * - ANR detection
 * - Memory usage
 * - Network latency (when you call [recordNetworkRequest] or [recordNetworkRequestStart]/[recordNetworkRequestEnd])
 *
 * Usage:
 * ```
 * // In Application.onCreate():
 * PerformanceSDK.startMonitoring(application, object : PerformanceCallback {
 *     override fun onAppStart(metrics: AppStartMetrics) { ... }
 *     override fun onFrameDrop(metrics: FrameDropMetrics) { ... }
 *     override fun onANR(metrics: ANRMetrics) { ... }
 *     override fun onMemorySample(metrics: MemoryMetrics) { ... }
 *     override fun onNetworkRequest(metrics: NetworkMetrics) { ... }
 * })
 * ```
 */
object PerformanceSDK {

    @Volatile
    private var appStartTracker: AppStartTracker? = null
    @Volatile
    private var frameDropTracker: FrameDropTracker? = null
    @Volatile
    private var anrDetector: ANRDetector? = null
    @Volatile
    private var memoryMonitor: MemoryMonitor? = null
    @Volatile
    private var networkLatencyTracker: NetworkLatencyTracker? = null
    @Volatile
    private var callback: PerformanceCallback? = null
    @Volatile
    private var isMonitoring = false

    /**
     * Start performance monitoring. Call from [Application.onCreate].
     *
     * @param application Your Application instance.
     * @param performanceCallback Callback to receive metrics (all methods optional).
     * @param config Optional configuration; null uses defaults.
     */
    @JvmStatic
    fun startMonitoring(
        application: Application,
        performanceCallback: PerformanceCallback,
        config: Config = Config()
    ) {
        if (isMonitoring) {
            stopMonitoring()
        }
        callback = performanceCallback
        isMonitoring = true

        appStartTracker = AppStartTracker(application, performanceCallback)
        frameDropTracker = FrameDropTracker(performanceCallback, config.expectedFrameMs).apply { start() }
        anrDetector = ANRDetector(performanceCallback, config.anrThresholdMs).apply { start() }
        memoryMonitor = MemoryMonitor(performanceCallback, config.memorySampleIntervalMs).apply { start() }
        networkLatencyTracker = NetworkLatencyTracker(performanceCallback).apply { start() }
    }

    /**
     * Stop all monitoring and release resources.
     */
    @JvmStatic
    fun stopMonitoring() {
        isMonitoring = false
        frameDropTracker?.stop()
        frameDropTracker = null
        anrDetector?.stop()
        anrDetector = null
        memoryMonitor?.stop()
        memoryMonitor = null
        networkLatencyTracker?.stop()
        networkLatencyTracker = null
        appStartTracker = null
        callback = null
    }

    /**
     * Record a network request for latency tracking. Call when the request completes.
     */
    @JvmStatic
    fun recordNetworkRequest(url: String, method: String, startTimeMs: Long, statusCode: Int) {
        networkLatencyTracker?.recordRequest(url, method, startTimeMs, statusCode)
    }

    /**
     * Call when a network request starts. Returns an id to pass to [recordNetworkRequestEnd].
     */
    @JvmStatic
    fun recordNetworkRequestStart(url: String, method: String = "GET"): String {
        return networkLatencyTracker?.recordRequestStart(url, method) ?: ""
    }

    /**
     * Call when a network request ends. Pass the id from [recordNetworkRequestStart].
     */
    @JvmStatic
    fun recordNetworkRequestEnd(requestId: String, statusCode: Int = -1) {
        networkLatencyTracker?.recordRequestEnd(requestId, statusCode)
    }

    /**
     * Returns true if monitoring is active.
     */
    @JvmStatic
    fun isMonitoring(): Boolean = isMonitoring

    /**
     * Configuration for the Performance SDK.
     */
    data class Config(
        /** Expected frame duration in ms (default ~17ms for 60fps). Frames longer than this are reported as drops. */
        val expectedFrameMs: Long = 17L,
        /** Main thread block duration in ms to consider as ANR (default 5000). */
        val anrThresholdMs: Long = 5000L,
        /** Interval in ms between memory samples (default 30000). */
        val memorySampleIntervalMs: Long = 30_000L
    )
}
