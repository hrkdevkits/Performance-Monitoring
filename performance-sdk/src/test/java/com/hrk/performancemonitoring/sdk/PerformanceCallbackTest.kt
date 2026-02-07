package com.hrk.performancemonitoring.sdk

import com.hrk.performancemonitoring.sdk.model.ANRMetrics
import com.hrk.performancemonitoring.sdk.model.AppStartMetrics
import com.hrk.performancemonitoring.sdk.model.FrameDropMetrics
import com.hrk.performancemonitoring.sdk.model.MemoryMetrics
import com.hrk.performancemonitoring.sdk.model.NetworkMetrics
import org.junit.Test

class PerformanceCallbackTest {

    @Test
    fun defaultCallback_doesNotThrowOnAnyMethod() {
        val callback = object : PerformanceCallback {}
        callback.onAppStart(AppStartMetrics(100L, true, 0L))
        callback.onFrameDrop(FrameDropMetrics(50L, 17L, 2))
        callback.onANR(ANRMetrics(5000L, "stack"))
        callback.onMemorySample(MemoryMetrics(0L, 0L, 0L, 0f))
        callback.onNetworkRequest(NetworkMetrics("https://a.com", "GET", 100L, 200, true))
    }
}
