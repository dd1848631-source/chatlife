package com.example

import android.app.Application
import coil.ImageLoader
import coil.ImageLoaderFactory
import coil.disk.DiskCache
import coil.memory.MemoryCache
import coil.request.CachePolicy
import com.example.data.reels.ApiResponseCache
import com.example.data.reels.NetworkMonitor
import com.example.data.reels.ReelVideoCacheManager
import java.io.File

/**
 * Custom Application configuring aggressive Coil memory/disk caching and initializing
 * our lightweight network monitor, API cache & disk video cache so the app stays responsive
 * on slow networks and plays cached Reels offline.
 */
class ChatVibeApplication : Application(), ImageLoaderFactory {

    override fun onCreate() {
        super.onCreate()
        NetworkMonitor.init(this)
        ApiResponseCache.init(this)
        ReelVideoCacheManager.init(this)
    }

    override fun newImageLoader(): ImageLoader {
        return ImageLoader.Builder(this)
            .memoryCachePolicy(CachePolicy.ENABLED)
            .diskCachePolicy(CachePolicy.ENABLED)
            .networkCachePolicy(CachePolicy.ENABLED)
            .memoryCache {
                MemoryCache.Builder(this)
                    .maxSizePercent(0.25)
                    .build()
            }
            .diskCache {
                DiskCache.Builder()
                    .directory(File(cacheDir, "image_cache"))
                    .maxSizeBytes(100L * 1024L * 1024L) // 100 MB persistent cache
                    .build()
            }
            .respectCacheHeaders(false)
            .crossfade(true)
            .build()
    }
}
