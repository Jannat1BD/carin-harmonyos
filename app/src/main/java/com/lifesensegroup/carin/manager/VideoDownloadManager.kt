package com.lifesensegroup.carin.manager

import android.net.Uri
import android.os.Environment
import com.google.android.exoplayer2.source.ExtractorMediaSource
import com.google.android.exoplayer2.source.MediaSource
import com.google.android.exoplayer2.upstream.DefaultDataSourceFactory
import com.google.android.exoplayer2.upstream.DefaultHttpDataSourceFactory
import com.google.android.exoplayer2.upstream.HttpDataSource
import com.google.android.exoplayer2.upstream.cache.Cache
import com.google.android.exoplayer2.upstream.cache.CacheDataSourceFactory
import com.google.android.exoplayer2.upstream.cache.LeastRecentlyUsedCacheEvictor
import com.google.android.exoplayer2.upstream.cache.SimpleCache
import com.lifesensegroup.carin.BuildConfig
import com.lifesensegroup.carin.model.App
import java.io.File

class VideoDownloadManager {

    private var downloadCache: Cache
    private var upstreamDataSourceFactory: DefaultDataSourceFactory
    private var cacheDirectory: File

    companion object {
        lateinit var instance: VideoDownloadManager

        private const val MAX_CACHE_SIZE: Long = 1024 * 30
    }

    init {
        instance = this

        cacheDirectory = getCacheDirectory()
        downloadCache = SimpleCache(cacheDirectory, LeastRecentlyUsedCacheEvictor(MAX_CACHE_SIZE))
        upstreamDataSourceFactory = DefaultDataSourceFactory(App.context(), App.userAgent)
    }

    private fun getCacheDirectory() : File {
        val dir = File(Environment.getExternalStorageDirectory(), "/Android/data/" + BuildConfig.APPLICATION_ID + "/cache")
        if (!dir.exists()){
            dir.mkdir()
        }
        return dir
    }

    private fun getCacheDataSourceFactory() : CacheDataSourceFactory {
        return CacheDataSourceFactory(downloadCache, upstreamDataSourceFactory)
    }

    private fun getHttpDataSource() : HttpDataSource.Factory {
        return DefaultHttpDataSourceFactory(App.userAgent)
    }

    fun getMediaSourceFrom(videoUri: Uri) : MediaSource {
        val extractorMediaSource = ExtractorMediaSource.Factory(getCacheDataSourceFactory())
        extractorMediaSource.setCustomCacheKey("carin_cache")
        return extractorMediaSource.createMediaSource(videoUri)
    }
}