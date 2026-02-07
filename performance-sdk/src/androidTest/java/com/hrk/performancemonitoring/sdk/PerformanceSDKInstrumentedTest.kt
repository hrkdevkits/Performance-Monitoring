package com.hrk.performancemonitoring.sdk

import android.app.Application
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.hrk.performancemonitoring.sdk.model.ANRMetrics
import com.hrk.performancemonitoring.sdk.model.AppStartMetrics
import com.hrk.performancemonitoring.sdk.model.FrameDropMetrics
import com.hrk.performancemonitoring.sdk.model.MemoryMetrics
import com.hrk.performancemonitoring.sdk.model.NetworkMetrics
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class PerformanceSDKInstrumentedTest {

    @Test
    fun startMonitoring_and_stopMonitoring_completesSuccessfully() {
        PerformanceSDK.stopMonitoring()
        assertFalse(PerformanceSDK.isMonitoring())

        val context = ApplicationProvider.getApplicationContext<android.content.Context>()
        val application = context.applicationContext as Application
        val received = mutableListOf<String>()

        PerformanceSDK.startMonitoring(application, object : PerformanceCallback {
            override fun onAppStart(metrics: AppStartMetrics) { received.add("appStart") }
            override fun onFrameDrop(metrics: FrameDropMetrics) { received.add("frameDrop") }
            override fun onANR(metrics: ANRMetrics) { received.add("anr") }
            override fun onMemorySample(metrics: MemoryMetrics) { received.add("memory") }
            override fun onNetworkRequest(metrics: NetworkMetrics) { received.add("network") }
        })

        assertTrue(PerformanceSDK.isMonitoring())

        PerformanceSDK.stopMonitoring()
        assertFalse(PerformanceSDK.isMonitoring())
    }

    @Test
    fun recordNetworkRequest_whileMonitoring_invokesCallback() {
        PerformanceSDK.stopMonitoring()
        val context = ApplicationProvider.getApplicationContext<android.content.Context>()
        val application = context.applicationContext as Application
        var received: NetworkMetrics? = null

        PerformanceSDK.startMonitoring(application, object : PerformanceCallback {
            override fun onNetworkRequest(metrics: NetworkMetrics) {
                received = metrics
            }
        })

        val startMs = System.currentTimeMillis() - 100
        PerformanceSDK.recordNetworkRequest("https://example.com/test", "GET", startMs, 200)

        PerformanceSDK.stopMonitoring()

        assertTrue(received != null)
        assertTrue(received!!.url == "https://example.com/test")
        assertTrue(received!!.method == "GET")
        assertTrue(received!!.statusCode == 200)
        assertTrue(received!!.success)
    }
}
