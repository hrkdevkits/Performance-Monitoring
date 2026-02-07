package com.hrk.performancemonitoring.sdk.tracker

import android.view.Choreographer
import com.hrk.performancemonitoring.sdk.PerformanceCallback
import com.hrk.performancemonitoring.sdk.model.FrameDropMetrics
import java.util.concurrent.atomic.AtomicBoolean

/**
 * Tracks frame drops using Choreographer. A frame drop is when a frame
 * takes longer than [expectedFrameMs] (default ~16.67ms for 60fps).
 */
internal class FrameDropTracker(
    private val callback: PerformanceCallback,
    private val expectedFrameMs: Long = 17L
) {
    private val running = AtomicBoolean(true)
    private var lastFrameTimeNanos: Long = 0

    private val frameCallback = object : Choreographer.FrameCallback {
        override fun doFrame(frameTimeNanos: Long) {
            if (!running.get()) return
            if (lastFrameTimeNanos > 0) {
                val frameDurationMs = (frameTimeNanos - lastFrameTimeNanos) / 1_000_000
                if (frameDurationMs > expectedFrameMs) {
                    val droppedFrames = (frameDurationMs / expectedFrameMs).toInt().coerceAtLeast(1)
                    callback.onFrameDrop(
                        FrameDropMetrics(
                            frameDurationMs = frameDurationMs,
                            expectedFrameMs = expectedFrameMs,
                            droppedFrames = droppedFrames
                        )
                    )
                }
            }
            lastFrameTimeNanos = frameTimeNanos
            Choreographer.getInstance().postFrameCallback(this)
        }
    }

    fun start() {
        lastFrameTimeNanos = 0
        running.set(true)
        Choreographer.getInstance().postFrameCallback(frameCallback)
    }

    fun stop() {
        running.set(false)
        Choreographer.getInstance().removeFrameCallback(frameCallback)
    }
}
