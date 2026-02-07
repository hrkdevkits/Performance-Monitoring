package com.hrk.performancemonitoring.sdk

import com.hrk.performancemonitoring.sdk.model.ANRMetrics
import com.hrk.performancemonitoring.sdk.model.AppStartMetrics
import com.hrk.performancemonitoring.sdk.model.FrameDropMetrics
import com.hrk.performancemonitoring.sdk.model.MemoryMetrics
import com.hrk.performancemonitoring.sdk.model.NetworkMetrics

/**
 * Callback interface for performance events. Implement and pass to
 * [PerformanceSDK.startMonitoring] to receive metrics.
 */
interface PerformanceCallback {

    /** Called when app start time has been measured. */
    fun onAppStart(appStartMetrics: AppStartMetrics) {}

    /** Called when a frame drop is detected. */
    fun onFrameDrop(frameDropMetrics: FrameDropMetrics) {}

    /** Called when an ANR (Application Not Responding) is detected. */
    fun onANR(anrMetrics: ANRMetrics) {}

    /** Called periodically with current memory usage. */
    fun onMemorySample(memoryMetrics: MemoryMetrics) {}

    /** Called when a network request completes (when network tracking is enabled). */
    fun onNetworkRequest(networkMetrics: NetworkMetrics) {}
}
