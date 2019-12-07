package com.lifesensegroup.carin.manager

import android.Manifest
import android.app.Activity
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Environment
import androidx.core.content.ContextCompat
import com.google.android.exoplayer2.source.ExtractorMediaSource
import com.google.android.exoplayer2.source.MediaSource
import com.google.android.exoplayer2.trackselection.*
import com.google.android.exoplayer2.upstream.DefaultDataSourceFactory
import com.google.android.exoplayer2.upstream.cache.Cache
import com.google.android.exoplayer2.upstream.cache.CacheDataSourceFactory
import com.google.android.exoplayer2.upstream.cache.LeastRecentlyUsedCacheEvictor
import com.google.android.exoplayer2.upstream.cache.SimpleCache
import com.google.android.exoplayer2.util.Util
import com.lifesensegroup.carin.BuildConfig
import com.lifesensegroup.carin.model.App
import java.io.File

class VideoDownloadManager {

    private var userAgent: String
    private var downloadCache: Cache
    private var upstreamDataSourceFactory: DefaultDataSourceFactory
    private var cacheDirectory: File

    private val MAX_CACHE_SIZE: Long = 1024 * 1024 * 60

    private val cacheDir = File(Environment.getExternalStorageDirectory(), "/Android/data/" + BuildConfig.APPLICATION_ID + "/cache")

    companion object {
        @JvmStatic
        lateinit var instance: VideoDownloadManager
    }

    init {
        instance = this

        userAgent = Util.getUserAgent(App.context(), "@string/app_short_name")
        cacheDirectory = getCacheDirectory()
        downloadCache = SimpleCache(cacheDirectory, LeastRecentlyUsedCacheEvictor(MAX_CACHE_SIZE))
        upstreamDataSourceFactory = DefaultDataSourceFactory(App.context(), userAgent)
    }

    private fun getCacheDirectory() : File {
        if (!cacheDir.exists()){
            cacheDir.mkdir()
        }
        return cacheDir
    }

    private fun getCacheDataSourceFactory() : CacheDataSourceFactory {
        return CacheDataSourceFactory(downloadCache, upstreamDataSourceFactory)
    }

    fun getMediaSource(videoUri: Uri, activity: Activity) : MediaSource {

        val extractorMediaSourceFactory: ExtractorMediaSource.Factory
        if (ContextCompat.checkSelfPermission(activity, Manifest.permission.WRITE_EXTERNAL_STORAGE) == PackageManager.PERMISSION_GRANTED) {
            extractorMediaSourceFactory = ExtractorMediaSource.Factory(getCacheDataSourceFactory())
        } else {
            val defaultDataSourceFactory = DefaultDataSourceFactory(App.context(), userAgent)
            extractorMediaSourceFactory = ExtractorMediaSource.Factory(defaultDataSourceFactory)
        }
        return extractorMediaSourceFactory.createMediaSource(videoUri)
    }

    fun getTrackSelector() : DefaultTrackSelector {
        val videoTrackSelectionFactory = AdaptiveTrackSelection.Factory(1000, 1000, 1000, 0.5F)
        return DefaultTrackSelector(videoTrackSelectionFactory)
    }

    fun clearVideoCache() {
        if (cacheDir.exists()){
            for (file in cacheDir.listFiles()) {
                file.delete()
            }
        }
    }
}