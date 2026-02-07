package com.hrk.performancemonitoring.sdk

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class PerformanceSDKTest {

    @Test
    fun isMonitoring_initialState_returnsFalse() {
        PerformanceSDK.stopMonitoring()
        assertFalse(PerformanceSDK.isMonitoring())
    }

    @Test
    fun stopMonitoring_whenNotMonitoring_doesNotThrow() {
        PerformanceSDK.stopMonitoring()
        PerformanceSDK.stopMonitoring()
    }

    @Test
    fun recordNetworkRequest_whenNotMonitoring_doesNotThrow() {
        PerformanceSDK.stopMonitoring()
        PerformanceSDK.recordNetworkRequest("https://example.com", "GET", System.currentTimeMillis() - 100, 200)
    }

    @Test
    fun recordNetworkRequestStart_whenNotMonitoring_returnsEmpty() {
        PerformanceSDK.stopMonitoring()
        val id = PerformanceSDK.recordNetworkRequestStart("https://example.com", "GET")
        assertEquals("", id)
    }

    @Test
    fun recordNetworkRequestEnd_whenNotMonitoring_doesNotThrow() {
        PerformanceSDK.stopMonitoring()
        PerformanceSDK.recordNetworkRequestEnd("any-id", 200)
    }

    @Test
    fun config_defaultValues() {
        val config = PerformanceSDK.Config()
        assertEquals(17L, config.expectedFrameMs)
        assertEquals(5000L, config.anrThresholdMs)
        assertEquals(30_000L, config.memorySampleIntervalMs)
    }

    @Test
    fun config_customValues() {
        val config = PerformanceSDK.Config(
            expectedFrameMs = 33L,
            anrThresholdMs = 3000L,
            memorySampleIntervalMs = 60_000L
        )
        assertEquals(33L, config.expectedFrameMs)
        assertEquals(3000L, config.anrThresholdMs)
        assertEquals(60_000L, config.memorySampleIntervalMs)
    }
}
