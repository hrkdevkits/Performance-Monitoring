package com.hrk.performancemonitoring.sdk.model

/**
 * Metrics for an Application Not Responding (ANR) event.
 */
data class ANRMetrics(
    /** Duration the main thread was blocked (ms). */
    val blockDurationMs: Long,
    /** Stack trace of the main thread when ANR was detected. */
    val mainThreadStackTrace: String?,
    /** Timestamp when ANR was detected. */
    val timestampMs: Long = System.currentTimeMillis()
)
