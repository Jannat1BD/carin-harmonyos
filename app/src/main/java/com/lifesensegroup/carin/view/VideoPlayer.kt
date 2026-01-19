package com.lifesensegroup.carin.view

import android.media.MediaPlayer
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.util.Log
import android.view.SurfaceHolder
import android.view.View
import android.view.WindowManager
import android.widget.ImageButton
import android.widget.ProgressBar
import android.widget.SeekBar
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AlertDialog
import com.lifesensegroup.carin.R
import com.lifesensegroup.carin.enumeration.DBEntryType
import com.lifesensegroup.carin.enumeration.Setting
import com.lifesensegroup.carin.manager.DBManager
import com.lifesensegroup.carin.manager.SettingsManager
import com.lifesensegroup.carin.manager.VideoDownloadManager
import java.io.File
import java.io.FileOutputStream
import java.util.*
import java.util.concurrent.TimeUnit

class VideoPlayer : AppCompatActivity(), SurfaceHolder.Callback {

    private var mediaPlayer: MediaPlayer? = null
    private var videoCode: String? = null
    private var videoTitle: String? = null
    private var isExercise: Boolean = false

    // From old project
    private val MINIMUM_SECS_FOR_DBENTRY = 1
    private lateinit var openedVideoDate: Date
    private var totalWatchedTime = 0
    private lateinit var partialWatchedStartDate: Date
    private lateinit var partialWatchedEndDate: Date

    // Simple views
    private lateinit var progressBar: ProgressBar

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_video_player)

        Log.d("VideoPlayer", "🎬 === VIDEO PLAYER STARTED ===")
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)

        videoCode = intent.getStringExtra("video_code")
        videoTitle = intent.getStringExtra("title")
        isExercise = intent.getBooleanExtra("exercise", false)

        if (videoCode == null) {
            showErrorAndFinish("Video not specified")
            return
        }

        if (isExercise) {
            openedVideoDate = Date()
        }

        progressBar = findViewById(R.id.progressBar)

        val btnClose = findViewById<ImageButton>(R.id.btnClose)
        btnClose.setOnClickListener {
            finish()
        }

        val playerView = findViewById<android.view.SurfaceView>(R.id.playerView)
        playerView.holder.addCallback(this)

        // Start tracking time like old project
        partialWatchedStartDate = Date()
    }

    override fun surfaceCreated(holder: SurfaceHolder) {
        loadVideo()
    }

    override fun surfaceChanged(holder: SurfaceHolder, format: Int, width: Int, height: Int) {}

    override fun surfaceDestroyed(holder: SurfaceHolder) {
        cleanup()
    }

    private fun loadVideo() {
        try {
            if (videoCode == null) return

            val hasVideo = VideoDownloadManager.instance.hasVideo(videoCode!!)
            if (!hasVideo) {
                showErrorAndFinish("Video not found")
                return
            }

            val filename = VideoDownloadManager.instance.getVideoFilename(videoCode!!)
            if (filename == null) {
                showErrorAndFinish("Video file not found")
                return
            }

            val videoFile = copyVideoToCache(filename)
            if (videoFile == null) {
                showErrorAndFinish("Failed to load video")
                return
            }

            setupMediaPlayer(videoFile)

        } catch (e: Exception) {
            Log.e("VideoPlayer", "Error: ${e.message}")
            showErrorAndFinish("Error: ${e.message}")
        }
    }

    private fun copyVideoToCache(filename: String): File? {
        return try {
            val assetPath = "videos/$filename"
            val cacheDir = File(cacheDir, "videos")
            if (!cacheDir.exists()) cacheDir.mkdirs()

            val cacheFile = File(cacheDir, filename)
            val inputStream = assets.open(assetPath)
            val outputStream = FileOutputStream(cacheFile)
            inputStream.copyTo(outputStream)
            inputStream.close()
            outputStream.close()

            cacheFile
        } catch (e: Exception) {
            null
        }
    }

    private fun setupMediaPlayer(videoFile: File) {
        try {
            mediaPlayer = MediaPlayer().apply {
                setDataSource(videoFile.absolutePath)

                val surfaceView = findViewById<android.view.SurfaceView>(R.id.playerView)
                setDisplay(surfaceView.holder)

                setOnPreparedListener {
                    hideLoading()
                    start()
                }

                setOnCompletionListener {
                    Toast.makeText(this@VideoPlayer, "Video completed", Toast.LENGTH_SHORT).show()
                }

                setOnErrorListener { mp, what, extra ->
                    showErrorAndFinish("Playback error")
                    true
                }

                prepareAsync()
                showLoading()
            }
        } catch (e: Exception) {
            showErrorAndFinish("Cannot play video")
        }
    }

    private fun showLoading() {
        progressBar.visibility = View.VISIBLE
    }

    private fun hideLoading() {
        progressBar.visibility = View.INVISIBLE
    }

    private fun showErrorAndFinish(message: String) {
        AlertDialog.Builder(this)
            .setTitle("Error")
            .setMessage(message)
            .setPositiveButton("OK") { _, _ -> finish() }
            .show()
    }

    private fun cleanup() {
        mediaPlayer?.release()
        mediaPlayer = null
    }

    override fun onPause() {
        super.onPause()
        // Track time like old project
        partialWatchedEndDate = Date()
        val partialWatchedTime = ((partialWatchedEndDate.time - partialWatchedStartDate.time) / 1000).toInt()
        totalWatchedTime += partialWatchedTime

        mediaPlayer?.pause()
    }

    override fun onResume() {
        super.onResume()
        partialWatchedStartDate = Date()
    }

    override fun onDestroy() {
        super.onDestroy()

        // Final time tracking
        partialWatchedEndDate = Date()
        val partialWatchedTime = ((partialWatchedEndDate.time - partialWatchedStartDate.time) / 1000).toInt()
        totalWatchedTime += partialWatchedTime

        // Save to database exactly like old project
        if (isExercise && videoCode != null && videoTitle != null) {
            if (totalWatchedTime >= MINIMUM_SECS_FOR_DBENTRY) {
                DBManager.instance.createDBEntry(
                    DBEntryType.Video,
                    totalWatchedTime,
                    openedVideoDate,
                    "$videoCode - $videoTitle"
                )

                val watchedVideosString = SettingsManager.instance.get(Setting.StringType.VideosWatched)
                if (!watchedVideosString.contains(",$videoCode")) {
                    val updated = if (watchedVideosString.isBlank()) {
                        ",$videoCode"
                    } else {
                        "$watchedVideosString,$videoCode"
                    }
                    SettingsManager.instance.set(Setting.StringType.VideosWatched, updated)
                }
            }
        }

        cleanup()
        window.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)

        // Clear cache
        clearVideoCache()
    }

    private fun clearVideoCache() {
        try {
            val cacheDir = File(cacheDir, "videos")
            if (cacheDir.exists()) {
                cacheDir.listFiles()?.forEach { it.delete() }
            }
        } catch (e: Exception) {
            // Ignore
        }
    }
}