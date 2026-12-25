package com.example.data.reels

import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import java.io.File
import java.util.concurrent.ConcurrentHashMap

/**
 * Lightweight network quality checker so the app adapts smoothly on weak 2G/3G or offline connections.
 */
object NetworkMonitor {
    @Volatile
    private var appContext: Context? = null

    fun init(context: Context) {
        appContext = context.applicationContext
    }

    fun isConnected(): Boolean {
        val ctx = appContext ?: return true
        val cm = ctx.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager ?: return true
        val net = cm.activeNetwork ?: return false
        val caps = cm.getNetworkCapabilities(net) ?: return false
        return caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
    }

    /**
     * Returns true when downstream bandwidth looks constrained (< 1.5 Mbps) or connection is metered cellular.
     */
    fun isSlowNetwork(): Boolean {
        val ctx = appContext ?: return false
        val cm = ctx.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager ?: return false
        val net = cm.activeNetwork ?: return true
        val caps = cm.getNetworkCapabilities(net) ?: return true
        val downKbps = caps.linkDownstreamBandwidthKbps
        if (downKbps in 1..1500) return true
        return !caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_NOT_METERED) &&
            caps.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR) &&
            downKbps in 1..3000
    }
}

/**
 * Memory + disk stale-while-revalidate JSON cache for Indian songs & reels API calls.
 * Prevents the app from stalling or showing blank screens when the network is slow or drops.
 */
object ApiResponseCache {
    private val memory = ConcurrentHashMap<String, Pair<Long, String>>()
    @Volatile
    private var cacheDir: File? = null

    private const val FRESH_TTL_MS = 6L * 60L * 60L * 1000L // 6 hours fresh

    fun init(context: Context) {
        cacheDir = File(context.applicationContext.cacheDir, "api_cache").apply { mkdirs() }
    }

    private fun safeFile(key: String): File? {
        val dir = cacheDir ?: return null
        val hash = key.hashCode().toUInt().toString(16) + "_" + key.length
        return File(dir, "c_$hash.json")
    }

    fun getFresh(key: String): String? {
        val now = System.currentTimeMillis()
        memory[key]?.let { (ts, data) ->
            if (now - ts <= FRESH_TTL_MS) return data
        }
        val file = safeFile(key) ?: return null
        if (file.exists() && now - file.lastModified() <= FRESH_TTL_MS) {
            val txt = runCatching { file.readText() }.getOrNull()
            if (!txt.isNullOrBlank()) {
                memory[key] = file.lastModified() to txt
                return txt
            }
        }
        return null
    }

    /** Returns cached payload regardless of age (used immediately as fallback on slow/offline networks). */
    fun getAny(key: String): String? {
        memory[key]?.let { (_, data) -> return data }
        val file = safeFile(key) ?: return null
        if (file.exists()) {
            val txt = runCatching { file.readText() }.getOrNull()
            if (!txt.isNullOrBlank()) {
                memory[key] = file.lastModified() to txt
                return txt
            }
        }
        return null
    }

    fun put(key: String, payload: String) {
        if (payload.isBlank()) return
        val now = System.currentTimeMillis()
        memory[key] = now to payload
        safeFile(key)?.let { f ->
            runCatching { f.writeText(payload) }
        }
    }
}
