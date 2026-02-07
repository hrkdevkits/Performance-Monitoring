package com.hrk.performancemonitoring.sdk.model

/**
 * Metrics for a frame drop (frame took longer than one vsync interval).
 */
data class FrameDropMetrics(
    /** Duration of the slow frame in milliseconds. */
    val frameDurationMs: Long,
    /** Expected frame duration (e.g. ~16.67ms for 60fps). */
    val expectedFrameMs: Long,
    /** Number of frames dropped in this event. */
    val droppedFrames: Int = 1,
    /** Timestamp when the drop was detected. */
    val timestampMs: Long = System.currentTimeMillis()
)
