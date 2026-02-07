package com.hrk.performancemonitoring.sdk.tracker

import com.hrk.performancemonitoring.sdk.PerformanceCallback
import com.hrk.performancemonitoring.sdk.model.NetworkMetrics
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.atomic.AtomicBoolean
import java.util.concurrent.atomic.AtomicLong

private data class PendingRequest(val url: String, val method: String, val startTimeMs: Long)

/**
 * Tracks network request latency. Apps must register requests via [recordRequestStart]
 * and [recordRequestEnd], or use [PerformanceSDK.recordNetworkRequest] for manual tracking.
 */
internal class NetworkLatencyTracker(
    private val callback: PerformanceCallback
) {
    private val running = AtomicBoolean(false)
    private val pendingRequests = ConcurrentHashMap<String, PendingRequest>()
    private val idGenerator = AtomicLong(0)

    fun start() {
        running.set(true)
    }

    fun stop() {
        running.set(false)
        pendingRequests.clear()
    }

    /**
     * Call when a request starts. Returns a request id to pass to [recordRequestEnd].
     */
    fun recordRequestStart(url: String, method: String = "GET"): String {
        if (!running.get()) return ""
        val id = "req_${idGenerator.incrementAndGet()}_${System.nanoTime()}"
        pendingRequests[id] = PendingRequest(url, method, System.currentTimeMillis())
        return id
    }

    /**
     * Call when a request ends. Pass the id from [recordRequestStart].
     */
    fun recordRequestEnd(requestId: String, statusCode: Int = -1) {
        if (requestId.isEmpty()) return
        val pending = pendingRequests.remove(requestId) ?: return
        val latencyMs = System.currentTimeMillis() - pending.startTimeMs
        callback.onNetworkRequest(
            NetworkMetrics(
                url = pending.url,
                method = pending.method,
                latencyMs = latencyMs,
                statusCode = statusCode,
                success = statusCode in 200..299
            )
        )
    }

    fun recordRequest(url: String, method: String, startTimeMs: Long, statusCode: Int) {
        if (!running.get()) return
        val latencyMs = System.currentTimeMillis() - startTimeMs
        callback.onNetworkRequest(
            NetworkMetrics(
                url = url,
                method = method,
                latencyMs = latencyMs,
                statusCode = statusCode,
                success = statusCode in 200..299
            )
        )
    }
}
