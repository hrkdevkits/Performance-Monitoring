package com.hrk.performancemonitoring.sdk.model

import org.junit.Assert.assertEquals
import org.junit.Test

class MetricsTest {

    @Test
    fun appStartMetrics() {
        val m = AppStartMetrics(coldStartTimeMs = 500L, isColdStart = true, timestampMs = 1000L)
        assertEquals(500L, m.coldStartTimeMs)
        assertEquals(true, m.isColdStart)
        assertEquals(1000L, m.timestampMs)
    }

    @Test
    fun frameDropMetrics() {
        val m = FrameDropMetrics(frameDurationMs = 50L, expectedFrameMs = 17L, droppedFrames = 2, timestampMs = 2000L)
        assertEquals(50L, m.frameDurationMs)
        assertEquals(17L, m.expectedFrameMs)
        assertEquals(2, m.droppedFrames)
        assertEquals(2000L, m.timestampMs)
    }

    @Test
    fun anrMetrics() {
        val m = ANRMetrics(blockDurationMs = 6000L, mainThreadStackTrace = "at foo.bar()", timestampMs = 3000L)
        assertEquals(6000L, m.blockDurationMs)
        assertEquals("at foo.bar()", m.mainThreadStackTrace)
        assertEquals(3000L, m.timestampMs)
    }

    @Test
    fun memoryMetrics() {
        val m = MemoryMetrics(
            usedMemoryBytes = 50_000_000L,
            maxMemoryBytes = 100_000_000L,
            freeMemoryBytes = 50_000_000L,
            usagePercent = 50f,
            timestampMs = 4000L
        )
        assertEquals(50_000_000L, m.usedMemoryBytes)
        assertEquals(100_000_000L, m.maxMemoryBytes)
        assertEquals(50f, m.usagePercent, 0.01f)
        assertEquals(4000L, m.timestampMs)
    }

    @Test
    fun networkMetrics() {
        val m = NetworkMetrics(
            url = "https://api.example.com",
            method = "POST",
            latencyMs = 150L,
            statusCode = 201,
            success = true,
            timestampMs = 5000L
        )
        assertEquals("https://api.example.com", m.url)
        assertEquals("POST", m.method)
        assertEquals(150L, m.latencyMs)
        assertEquals(201, m.statusCode)
        assertEquals(true, m.success)
        assertEquals(5000L, m.timestampMs)
    }
}
