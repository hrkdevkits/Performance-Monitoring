package com.hrk.performancemonitoring.sdk.model

/**
 * Metrics for app cold/warm start time.
 */
data class AppStartMetrics(
    /** Time from process start to first frame drawn (ms). */
    val coldStartTimeMs: Long,
    /** Whether this was a cold start (process created) or warm start. */
    val isColdStart: Boolean,
    /** Timestamp when start was measured (SystemClock.elapsedRealtime()). */
    val timestampMs: Long = android.os.SystemClock.elapsedRealtime()
)
