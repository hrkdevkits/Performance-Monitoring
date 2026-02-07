package com.hrk.performancemonitoring.sdk.model

/**
 * Memory usage metrics (Java heap).
 */
data class MemoryMetrics(
    /** Used memory in bytes. */
    val usedMemoryBytes: Long,
    /** Max heap size in bytes. */
    val maxMemoryBytes: Long,
    /** Free memory (available to allocate) in bytes. */
    val freeMemoryBytes: Long,
    /** Usage percentage (0–100). */
    val usagePercent: Float,
    /** Timestamp when sampled. */
    val timestampMs: Long = System.currentTimeMillis()
)
