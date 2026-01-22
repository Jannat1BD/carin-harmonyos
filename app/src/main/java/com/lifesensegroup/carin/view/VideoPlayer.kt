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
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AlertDialog
import android.content.pm.ActivityInfo
import com.lifesensegroup.carin.R
import com.lifesensegroup.carin.enumeration.DBEntryType
import com.lifesensegroup.carin.manager.DBManager
import com.lifesensegroup.carin.manager.VideoDownloadManager
import java.io.File
import java.io.FileOutputStream
import java.util.*

class VideoPlayer : AppCompatActivity(), SurfaceHolder.Callback {

    private var mediaPlayer: MediaPlayer? = null
    private var videoCode: String? = null
    private var videoTitle: String? = null
    private var isExercise: Boolean = false

    // Tracking variables
    private val MINIMUM_SECS_FOR_DBENTRY = 1
    private lateinit var openedVideoDate: Date
    private var totalWatchedTime = 0
    private lateinit var partialWatchedStartDate: Date
    private lateinit var partialWatchedEndDate: Date

    // Views
    private lateinit var progressBar: ProgressBar
    private lateinit var videoTitleText: TextView
    private lateinit var btnClose: ImageButton

    // Handler for auto-hiding title
    private val handler = Handler(Looper.getMainLooper())

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_video_player)

        Log.d("VideoPlayer", "🎬 === VIDEO PLAYER STARTED ===")

        // 🔥 FORCE LANDSCAPE MODE IMMEDIATELY
        requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE

        // Fullscreen immersive mode
        setupFullscreen()

        // Keep screen on during video playback
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)

        // Get intent data
        videoCode = intent.getStringExtra("video_code")
        videoTitle = intent.getStringExtra("title")
        isExercise = intent.getBooleanExtra("exercise", false)

        Log.d("VideoPlayer", "Intent extras:")
        Log.d("VideoPlayer", "  video_code: $videoCode")
        Log.d("VideoPlayer", "  title: $videoTitle")
        Log.d("VideoPlayer", "  exercise: $isExercise")

        if (videoCode == null) {
            Log.e("VideoPlayer", "❌ Video code is null!")
            showErrorAndFinish("Video not specified")
            return
        }

        // Initialize VideoDownloadManager if needed
        initializeVideoDownloadManager()

        // Check if video exists
        Log.d("VideoPlayer", "Checking if video '$videoCode' exists...")
        val hasVideo = VideoDownloadManager.instance.hasVideo(videoCode!!)
        Log.d("VideoPlayer", "Video '$videoCode' exists: $hasVideo")

        if (!hasVideo) {
            Log.e("VideoPlayer", "❌ Video '$videoCode' not found in assets")
            showErrorAndFinish("Video '$videoCode' not found in assets")
            return
        }

        // Start tracking time
        openedVideoDate = Date()
        partialWatchedStartDate = Date()

        // Initialize views
        progressBar = findViewById(R.id.progressBar)
        videoTitleText = findViewById(R.id.videoTitle)
        btnClose = findViewById(R.id.btnClose)

        // Set video title
        videoTitle?.let {
            videoTitleText.text = it
        }

        // Close button - exit fullscreen and finish
        btnClose.setOnClickListener {
            Log.d("VideoPlayer", "Close button clicked")
            exitFullscreenAndFinish()
        }

        // Setup SurfaceView for video playback
        val playerView = findViewById<android.view.SurfaceView>(R.id.playerView)
        playerView.holder.addCallback(this)
    }

    private fun setupFullscreen() {
        // Hide action bar
        supportActionBar?.hide()

        // Fullscreen immersive mode for all API levels
        window.decorView.systemUiVisibility = (
                View.SYSTEM_UI_FLAG_FULLSCREEN
                        or View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
                        or View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY
                        or View.SYSTEM_UI_FLAG_LAYOUT_STABLE
                        or View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION
                        or View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN
                )
    }

    private fun exitFullscreenAndFinish() {
        // Restore portrait orientation if needed
        requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED

        // Show system UI before finishing
        window.decorView.systemUiVisibility = View.SYSTEM_UI_FLAG_VISIBLE

        finish()
    }

    private fun initializeVideoDownloadManager() {
        try {
            VideoDownloadManager.instance
            Log.d("VideoPlayer", "✅ VideoDownloadManager already initialized")
        } catch (e: UninitializedPropertyAccessException) {
            Log.d("VideoPlayer", "⚠️ VideoDownloadManager not initialized, initializing now...")
            VideoDownloadManager.initialize()
            Log.d("VideoPlayer", "✅ VideoDownloadManager initialized")
        }
    }

    override fun surfaceCreated(holder: SurfaceHolder) {
        Log.d("VideoPlayer", "✅ Surface created")
        loadVideo()
    }

    override fun surfaceChanged(holder: SurfaceHolder, format: Int, width: Int, height: Int) {
        Log.d("VideoPlayer", "Surface changed: $width x $height")
    }

    override fun surfaceDestroyed(holder: SurfaceHolder) {
        Log.d("VideoPlayer", "Surface destroyed")
        cleanup()
    }

    private fun loadVideo() {
        try {
            Log.d("VideoPlayer", "=== LOADING VIDEO ===")

            if (videoCode == null) {
                Log.e("VideoPlayer", "❌ Video code is null in loadVideo()")
                showErrorAndFinish("No video code provided")
                return
            }

            initializeVideoDownloadManager()

            val hasVideo = VideoDownloadManager.instance.hasVideo(videoCode!!)
            Log.d("VideoPlayer", "Video exists in assets: $hasVideo")

            if (!hasVideo) {
                Log.e("VideoPlayer", "❌ Video '$videoCode' not found in assets")
                showErrorAndFinish("Video '$videoCode' not found in assets")
                return
            }

            val filename = VideoDownloadManager.instance.getVideoFilename(videoCode!!)
            Log.d("VideoPlayer", "Got filename: $filename")

            if (filename == null) {
                Log.e("VideoPlayer", "❌ No filename for video code: $videoCode")
                showErrorAndFinish("No filename for video code: $videoCode")
                return
            }

            Log.d("VideoPlayer", "Copying video to cache: $filename")
            val videoFile = copyVideoToCache(filename)

            if (videoFile == null) {
                Log.e("VideoPlayer", "❌ Failed to copy video to cache")
                showErrorAndFinish("Failed to copy video to cache")
                return
            }

            Log.d("VideoPlayer", "✅ Video file copied to cache")
            Log.d("VideoPlayer", "Video file path: ${videoFile.absolutePath}")
            Log.d("VideoPlayer", "File size: ${videoFile.length()} bytes")

            setupMediaPlayer(videoFile)

        } catch (e: Exception) {
            Log.e("VideoPlayer", "❌ Error loading video: ${e.message}", e)
            showErrorAndFinish("Error loading video: ${e.message}")
        }
    }

    private fun copyVideoToCache(filename: String): File? {
        return try {
            val assetPath = "videos/$filename"
            Log.d("VideoPlayer", "Copying from assets: $assetPath")

            val inputStream = assets.open(assetPath)
            val fileSize = inputStream.available()
            Log.d("VideoPlayer", "Asset file size: $fileSize bytes")

            if (fileSize == 0) {
                Log.e("VideoPlayer", "❌ Asset file is empty!")
                inputStream.close()
                return null
            }

            val cacheDir = File(cacheDir, "videos")
            if (!cacheDir.exists()) {
                cacheDir.mkdirs()
                Log.d("VideoPlayer", "Created cache directory: ${cacheDir.absolutePath}")
            }

            val cacheFile = File(cacheDir, filename)
            Log.d("VideoPlayer", "Cache file path: ${cacheFile.absolutePath}")

            if (cacheFile.exists() && cacheFile.length() == fileSize.toLong()) {
                Log.d("VideoPlayer", "✅ Video already cached with correct size")
                inputStream.close()
                return cacheFile
            }

            val outputStream = FileOutputStream(cacheFile)
            inputStream.copyTo(outputStream)
            inputStream.close()
            outputStream.close()

            Log.d("VideoPlayer", "✅ Video copied successfully to cache")
            cacheFile

        } catch (e: java.io.FileNotFoundException) {
            Log.e("VideoPlayer", "❌ Asset file not found: videos/$filename")
            null
        } catch (e: Exception) {
            Log.e("VideoPlayer", "❌ Error copying video: ${e.message}", e)
            null
        }
    }

    private fun setupMediaPlayer(videoFile: File) {
        try {
            Log.d("VideoPlayer", "=== SETTING UP MEDIA PLAYER ===")

            mediaPlayer = MediaPlayer().apply {
                // Set data source
                Log.d("VideoPlayer", "Setting data source: ${videoFile.absolutePath}")
                try {
                    setDataSource(videoFile.absolutePath)
                    Log.d("VideoPlayer", "✅ Data source set")
                } catch (e: Exception) {
                    Log.e("VideoPlayer", "❌ Error setting data source: ${e.message}")
                    showErrorAndFinish("Error setting data source: ${e.message}")
                    return
                }

                // Set display to SurfaceView
                val surfaceView = findViewById<android.view.SurfaceView>(R.id.playerView)
                if (surfaceView.holder.surface.isValid) {
                    setDisplay(surfaceView.holder)
                    Log.d("VideoPlayer", "✅ Display set on surface")
                } else {
                    Log.e("VideoPlayer", "❌ Surface is not valid!")
                    showErrorAndFinish("Surface is not valid")
                    return
                }

                setOnPreparedListener {
                    Log.d("VideoPlayer", "✅ MediaPlayer prepared")
                    Log.d("VideoPlayer", "Video duration: $duration ms")
                    hideLoading()

                    // Start playback automatically
                    start()
                    Log.d("VideoPlayer", "✅ Video playback started")

                    // Auto-hide title after 3 seconds
                    handler.postDelayed({
                        runOnUiThread {
                            videoTitleText.visibility = View.GONE
                            btnClose.visibility = View.VISIBLE
                        }
                    }, 3000)
                }

                setOnCompletionListener {
                    Log.d("VideoPlayer", "✅ Video completed")

                    runOnUiThread {
                        Toast.makeText(this@VideoPlayer, "影片播放完成", Toast.LENGTH_SHORT).show()

                        // Auto-finish after delay
                        handler.postDelayed({
                            exitFullscreenAndFinish()
                        }, 2000)
                    }
                }

                setOnErrorListener { mp, what, extra ->
                    Log.e("VideoPlayer", "❌ MediaPlayer error: what=$what, extra=$extra")

                    val errorMessage = when (what) {
                        MediaPlayer.MEDIA_ERROR_UNKNOWN -> "未知媒體錯誤"
                        MediaPlayer.MEDIA_ERROR_SERVER_DIED -> "媒體服務器錯誤"
                        MediaPlayer.MEDIA_ERROR_NOT_VALID_FOR_PROGRESSIVE_PLAYBACK -> "影片格式不支援"
                        MediaPlayer.MEDIA_ERROR_IO -> "檔案讀取錯誤"
                        MediaPlayer.MEDIA_ERROR_MALFORMED -> "影片檔案損壞"
                        MediaPlayer.MEDIA_ERROR_UNSUPPORTED -> "影片格式不支援"
                        MediaPlayer.MEDIA_ERROR_TIMED_OUT -> "連線超時"
                        else -> "播放錯誤: what=$what, extra=$extra"
                    }

                    showErrorAndFinish(errorMessage)
                    true
                }

                // Prepare asynchronously
                Log.d("VideoPlayer", "Calling prepareAsync()...")
                try {
                    prepareAsync()
                    showLoading()
                } catch (e: Exception) {
                    Log.e("VideoPlayer", "❌ Error preparing media player: ${e.message}")
                    showErrorAndFinish("Error preparing media player: ${e.message}")
                }
            }

        } catch (e: Exception) {
            Log.e("VideoPlayer", "❌ Error setting up MediaPlayer: ${e.message}", e)
            showErrorAndFinish("Cannot set up video player: ${e.message}")
        }
    }

    private fun showLoading() {
        Log.d("VideoPlayer", "Showing loading indicator")
        runOnUiThread {
            progressBar.visibility = View.VISIBLE
            btnClose.visibility = View.GONE
        }
    }

    private fun hideLoading() {
        Log.d("VideoPlayer", "Hiding loading indicator")
        runOnUiThread {
            progressBar.visibility = View.INVISIBLE
        }
    }

    private fun showErrorAndFinish(message: String) {
        Log.e("VideoPlayer", "Showing error: $message")
        runOnUiThread {
            AlertDialog.Builder(this)
                .setTitle("錯誤")
                .setMessage(message)
                .setPositiveButton("確定") { _, _ -> exitFullscreenAndFinish() }
                .show()
        }
    }

    private fun cleanup() {
        Log.d("VideoPlayer", "Cleaning up resources")
        // Remove any pending callbacks
        handler.removeCallbacksAndMessages(null)

        mediaPlayer?.let {
            if (it.isPlaying) {
                it.stop()
            }
            it.release()
        }
        mediaPlayer = null
    }

    override fun onPause() {
        super.onPause()
        Log.d("VideoPlayer", "onPause()")

        // Track time watched
        partialWatchedEndDate = Date()
        val partialWatchedTime = ((partialWatchedEndDate.time - partialWatchedStartDate.time) / 1000).toInt()
        totalWatchedTime += partialWatchedTime

        // Pause video if playing
        mediaPlayer?.pause()
    }

    override fun onResume() {
        super.onResume()
        Log.d("VideoPlayer", "onResume()")
        partialWatchedStartDate = Date()

        // Resume video if it was playing
        mediaPlayer?.start()
    }

    override fun onDestroy() {
        super.onDestroy()
        Log.d("VideoPlayer", "onDestroy()")

        // Final time tracking
        partialWatchedEndDate = Date()
        val partialWatchedTime = ((partialWatchedEndDate.time - partialWatchedStartDate.time) / 1000).toInt()
        totalWatchedTime += partialWatchedTime

        Log.d("VideoPlayer", "Total watched time: $totalWatchedTime seconds")

        // Save to database for analytics
        if (isExercise && videoCode != null && videoTitle != null) {
            if (totalWatchedTime >= MINIMUM_SECS_FOR_DBENTRY) {
                Log.d("VideoPlayer", "Saving video to database for analytics...")
                try {
                    DBManager.instance.createDBEntry(
                        DBEntryType.Video,
                        totalWatchedTime,
                        openedVideoDate,
                        "$videoCode - $videoTitle"
                    )
                    Log.d("VideoPlayer", "✅ Video saved to database")
                } catch (e: Exception) {
                    Log.e("VideoPlayer", "❌ Error saving to database: ${e.message}")
                }
            }
        }

        cleanup()
        window.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
    }

    override fun onBackPressed() {
        Log.d("VideoPlayer", "Back button pressed")
        showExitConfirmation()
    }

    private fun showExitConfirmation() {
        AlertDialog.Builder(this)
            .setTitle("離開影片")
            .setMessage("確定要離開影片播放嗎？")
            .setPositiveButton("確定") { _, _ -> exitFullscreenAndFinish() }
            .setNegativeButton("取消", null)
            .show()
    }
}