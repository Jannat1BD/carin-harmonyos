package com.lifesensegroup.carin.manager

import android.Manifest
import android.app.Activity
import android.content.pm.PackageManager
import android.net.Uri
import androidx.core.content.ContextCompat
import com.google.android.exoplayer2.source.MediaSource
import com.google.android.exoplayer2.source.ProgressiveMediaSource
import com.google.android.exoplayer2.trackselection.AdaptiveTrackSelection
import com.google.android.exoplayer2.trackselection.DefaultTrackSelector
import com.google.android.exoplayer2.upstream.DefaultDataSourceFactory
import com.google.android.exoplayer2.upstream.cache.Cache
import com.google.android.exoplayer2.MediaItem


//import com.google.android.exoplayer2.upstream.cache.CacheDataSourceFactory
import com.google.android.exoplayer2.upstream.cache.CacheDataSource
import com.google.android.exoplayer2.upstream.DataSource

import com.google.android.exoplayer2.upstream.cache.LeastRecentlyUsedCacheEvictor
import com.google.android.exoplayer2.upstream.cache.SimpleCache
import com.google.android.exoplayer2.util.Util
import com.lifesensegroup.carin.BuildConfig
import com.lifesensegroup.carin.model.Appl
import java.io.File

class VideoDownloadManager {

    private var userAgent: String
    private var downloadCache: Cache
    private var upstreamDataSourceFactory: DefaultDataSourceFactory
    private var cacheDirectory: File

    private val MAX_CACHE_SIZE: Long = 1024 * 1024 * 60 // 60 MB

    private val cacheDir = File(Appl.context().cacheDir, "/Android/data/" + BuildConfig.APPLICATION_ID + "/cache")

    companion object {
        @JvmStatic
        lateinit var instance: VideoDownloadManager
    }

    init {
        instance = this

        userAgent = Util.getUserAgent(Appl.context(), "@string/app_short_name")
        cacheDirectory = getCacheDirectory()
        downloadCache = SimpleCache(cacheDirectory, LeastRecentlyUsedCacheEvictor(MAX_CACHE_SIZE))
        upstreamDataSourceFactory = DefaultDataSourceFactory(Appl.context(), userAgent)
    }

    private fun getCacheDirectory(): File {
        if (!cacheDir.exists()) {
            cacheDir.mkdir()
        }
        return cacheDir
    }

   // private fun getCacheDataSourceFactory(): CacheDataSourceFactory {
      //  return CacheDataSourceFactory(downloadCache, upstreamDataSourceFactory)
   // }

    private fun getCacheDataSourceFactory(): DataSource.Factory {
        return CacheDataSource.Factory()
            .setCache(downloadCache)
            .setUpstreamDataSourceFactory(upstreamDataSourceFactory)
    }


    fun getMediaSource(videoUri: Uri, activity: Activity): MediaSource {
        val dataSourceFactory = if (ContextCompat.checkSelfPermission(
                activity,
                Manifest.permission.WRITE_EXTERNAL_STORAGE
            ) == PackageManager.PERMISSION_GRANTED
        ) {
            getCacheDataSourceFactory()  // ✅ Uses the updated function
        } else {
            DefaultDataSourceFactory(Appl.context(), userAgent)
        }


      ///  return ProgressiveMediaSource.Factory(dataSourceFactory)
         //   .createMediaSource(videoUri)

        val mediaItem = MediaItem.fromUri(videoUri) // ✅ Convert Uri to MediaItem
        return ProgressiveMediaSource.Factory(dataSourceFactory)
            .createMediaSource(mediaItem)

    }

    //fun getTrackSelector(): DefaultTrackSelector {
       // val videoTrackSelectionFactory = AdaptiveTrackSelection.Factory(1000, 1000, 1000, 0.5F)
       // return DefaultTrackSelector(videoTrackSelectionFactory)
   // }
    fun getTrackSelector(): DefaultTrackSelector {
        val videoTrackSelectionFactory = AdaptiveTrackSelection.Factory()
        return DefaultTrackSelector(Appl.context(), videoTrackSelectionFactory) // ✅ Pass Context
    }



    fun clearVideoCache() {
        if (cacheDir.exists()) {
            for (file in cacheDir.listFiles() ?: emptyArray()) {
                file.delete()
            }
        }
    }
}