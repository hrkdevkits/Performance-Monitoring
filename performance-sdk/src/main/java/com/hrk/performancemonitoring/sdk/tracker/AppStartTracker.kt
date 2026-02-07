package com.hrk.performancemonitoring.sdk.tracker

import android.app.Application
import android.view.Choreographer
import com.hrk.performancemonitoring.sdk.PerformanceCallback
import com.hrk.performancemonitoring.sdk.model.AppStartMetrics
import java.util.concurrent.atomic.AtomicBoolean

/**
 * Tracks app cold/warm start time by measuring from process start to first frame.
 */
internal class AppStartTracker(
    private val application: Application,
    private val callback: PerformanceCallback
) {
    private val reported = AtomicBoolean(false)
    private val startTimeMs: Long = android.os.SystemClock.elapsedRealtime()
    private val isColdStart: Boolean = !wasWarmStart()

    init {
        reportOnFirstFrame()
    }

    private fun wasWarmStart(): Boolean {
        return try {
            if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.N) {
                val elapsedSinceProcessStart = android.os.SystemClock.elapsedRealtime() - android.os.Process.getStartElapsedRealtime()
                elapsedSinceProcessStart > 2000
            } else {
                val activityThread = Class.forName("android.app.ActivityThread")
                val currentActivityThread = activityThread.getMethod("currentActivityThread").invoke(null)
                val mActivities = activityThread.getDeclaredField("mActivities")
                mActivities.isAccessible = true
                @Suppress("UNCHECKED_CAST")
                val activities = mActivities.get(currentActivityThread) as? java.util.Map<*, *>
                activities != null && !activities.isEmpty
            }
        } catch (_: Throwable) {
            false
        }
    }

    private fun reportOnFirstFrame() {
        Choreographer.getInstance().postFrameCallback(object : Choreographer.FrameCallback {
            override fun doFrame(frameTimeNanos: Long) {
                if (reported.compareAndSet(false, true)) {
                    val coldStartTimeMs = android.os.SystemClock.elapsedRealtime() - startTimeMs
                    callback.onAppStart(
                        AppStartMetrics(
                            coldStartTimeMs = coldStartTimeMs,
                            isColdStart = isColdStart
                        )
                    )
                }
            }
        })
    }

    companion object {
        /**
         * Call from [Application.onCreate] to record start time.
         * Returns start timestamp for use by [AppStartTracker].
         */
        fun recordStartTime(application: Application): Long {
            return android.os.SystemClock.elapsedRealtime()
        }
    }
}
