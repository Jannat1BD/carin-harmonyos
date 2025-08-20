package com.lifesensegroup.carin.manager

import android.Manifest
import android.app.Activity
import android.content.pm.PackageManager
import android.net.Uri
import androidx.core.content.ContextCompat
import com.google.android.exoplayer2.MediaItem
import com.google.android.exoplayer2.source.MediaSource
import com.google.android.exoplayer2.source.ProgressiveMediaSource
import com.google.android.exoplayer2.trackselection.AdaptiveTrackSelection
import com.google.android.exoplayer2.trackselection.DefaultTrackSelector
import com.google.android.exoplayer2.upstream.DefaultDataSourceFactory
import com.google.android.exoplayer2.upstream.DataSource
import com.google.android.exoplayer2.upstream.cache.Cache
import com.google.android.exoplayer2.upstream.cache.LeastRecentlyUsedCacheEvictor
import com.google.android.exoplayer2.upstream.cache.SimpleCache
import com.google.android.exoplayer2.upstream.cache.CacheDataSource
import com.google.android.exoplayer2.util.Util
import com.lifesensegroup.carin.model.Appl
import java.io.File

class VideoDownloadManager {

    private val userAgent: String
    private val downloadCache: Cache
    private val upstreamDataSourceFactory: DefaultDataSourceFactory
    private val cacheDirectory: File

    private val MAX_CACHE_SIZE: Long = 1024 * 1024 * 60 // 60 MB

    // Use packageName instead of BuildConfig.APPLICATION_ID
    private val cacheDir = File(Appl.context().cacheDir, "/Android/data/${Appl.context().packageName}/cache")

    companion object {
        @JvmStatic
        lateinit var instance: VideoDownloadManager
    }

    init {
        instance = this
        userAgent = Util.getUserAgent(Appl.context(), "Carin")
        cacheDirectory = getCacheDirectory()
        downloadCache = SimpleCache(cacheDirectory, LeastRecentlyUsedCacheEvictor(MAX_CACHE_SIZE))
        upstreamDataSourceFactory = DefaultDataSourceFactory(Appl.context(), userAgent)
    }

    private fun getCacheDirectory(): File {
        if (!cacheDir.exists()) {
            cacheDir.mkdirs()
        }
        return cacheDir
    }

    private fun getCacheDataSourceFactory(): DataSource.Factory {
        return CacheDataSource.Factory()
            .setCache(downloadCache)
            .setUpstreamDataSourceFactory(upstreamDataSourceFactory)
    }

    fun getMediaSource(videoUri: Uri, activity: Activity): MediaSource {
        val dataSourceFactory: DataSource.Factory = if (ContextCompat.checkSelfPermission(
                activity,
                Manifest.permission.WRITE_EXTERNAL_STORAGE
            ) == PackageManager.PERMISSION_GRANTED
        ) {
            getCacheDataSourceFactory()
        } else {
            DefaultDataSourceFactory(Appl.context(), userAgent)
        }

        val mediaItem = MediaItem.fromUri(videoUri)
        return ProgressiveMediaSource.Factory(dataSourceFactory)
            .createMediaSource(mediaItem)
    }

    fun getTrackSelector(): DefaultTrackSelector {
        val videoTrackSelectionFactory = AdaptiveTrackSelection.Factory()
        return DefaultTrackSelector(Appl.context(), videoTrackSelectionFactory)
    }

    fun clearVideoCache() {
        if (cacheDir.exists()) {
            cacheDir.listFiles()?.forEach { it.delete() }
        }
    }
}
