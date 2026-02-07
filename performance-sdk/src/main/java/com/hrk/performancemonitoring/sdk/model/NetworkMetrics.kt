package com.hrk.performancemonitoring.sdk.model

/**
 * Network request latency metrics.
 */
data class NetworkMetrics(
    /** Request URL (may be redacted for privacy). */
    val url: String,
    /** HTTP method (GET, POST, etc.). */
    val method: String,
    /** Latency in milliseconds. */
    val latencyMs: Long,
    /** HTTP status code, or -1 if request failed. */
    val statusCode: Int,
    /** Whether the request succeeded. */
    val success: Boolean,
    /** Timestamp when request completed. */
    val timestampMs: Long = System.currentTimeMillis()
)
