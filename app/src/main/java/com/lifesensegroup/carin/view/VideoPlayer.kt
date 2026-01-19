package com.lifesensegroup.carin.view

import android.media.MediaPlayer
import android.os.Bundle
import android.util.Log
import android.view.SurfaceHolder
import android.view.View
import android.view.WindowManager
import android.widget.ImageButton
import android.widget.ProgressBar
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

        // Debug: List all assets first
        debugListAllAssets()

        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)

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

        // Debug: Check if video exists
        Log.d("VideoPlayer", "Checking if video '$videoCode' exists...")
        val hasVideo = VideoDownloadManager.instance.hasVideo(videoCode!!)
        Log.d("VideoPlayer", "Video '$videoCode' exists: $hasVideo")

        if (!hasVideo) {
            Log.e("VideoPlayer", "❌ Video '$videoCode' not found in assets")
            showErrorAndFinish("Video '$videoCode' not found in assets")
            return
        }

        if (isExercise) {
            openedVideoDate = Date()
        }

        progressBar = findViewById(R.id.progressBar)

        val btnClose = findViewById<ImageButton>(R.id.btnClose)
        btnClose.setOnClickListener {
            Log.d("VideoPlayer", "Close button clicked")
            finish()
        }

        val playerView = findViewById<android.view.SurfaceView>(R.id.playerView)
        playerView.holder.addCallback(this)

        // Start tracking time like old project
        partialWatchedStartDate = Date()
    }

    // Debug method to list all assets
    private fun debugListAllAssets() {
        try {
            Log.d("VideoPlayer", "=== ACTUAL FILES IN ASSETS/VIDEOS ===")
            val files = assets.list("videos")
            if (files != null && files.isNotEmpty()) {
                Log.d("VideoPlayer", "Found ${files.size} files:")
                files.forEachIndexed { index, file ->
                    try {
                        val input = assets.open("videos/$file")
                        val size = input.available()
                        input.close()
                        Log.d("VideoPlayer", "  $index: '$file' ($size bytes)")
                    } catch (e: Exception) {
                        Log.d("VideoPlayer", "  $index: '$file' (ERROR: ${e.message})")
                    }
                }
            } else {
                Log.d("VideoPlayer", "No files found in assets/videos/")
            }
            Log.d("VideoPlayer", "======================================")
        } catch (e: Exception) {
            Log.e("VideoPlayer", "Error listing assets: ${e.message}")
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
            Log.d("VideoPlayer", "File exists: ${videoFile.exists()}")
            Log.d("VideoPlayer", "File can read: ${videoFile.canRead()}")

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

            // Open asset to check size
            val inputStream = assets.open(assetPath)
            val fileSize = inputStream.available()
            Log.d("VideoPlayer", "Asset file size: $fileSize bytes")

            if (fileSize == 0) {
                Log.e("VideoPlayer", "❌ Asset file is empty!")
                inputStream.close()
                return null
            }

            // Create cache directory
            val cacheDir = File(cacheDir, "videos")
            if (!cacheDir.exists()) {
                cacheDir.mkdirs()
                Log.d("VideoPlayer", "Created cache directory: ${cacheDir.absolutePath}")
            }

            // Create cache file
            val cacheFile = File(cacheDir, filename)
            Log.d("VideoPlayer", "Cache file path: ${cacheFile.absolutePath}")

            // Copy file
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

                    // Start playback
                    start()
                    Log.d("VideoPlayer", "✅ Video playback started")

                    Toast.makeText(this@VideoPlayer, "Video started", Toast.LENGTH_SHORT).show()
                }

                setOnCompletionListener {
                    Log.d("VideoPlayer", "✅ Video completed")
                    Toast.makeText(this@VideoPlayer, "Video completed", Toast.LENGTH_SHORT).show()
                }

                setOnErrorListener { mp, what, extra ->
                    Log.e("VideoPlayer", "❌ MediaPlayer error: what=$what, extra=$extra")

                    // Common error codes
                    when (what) {
                        MediaPlayer.MEDIA_ERROR_UNKNOWN -> Log.e("VideoPlayer", "MEDIA_ERROR_UNKNOWN")
                        MediaPlayer.MEDIA_ERROR_SERVER_DIED -> Log.e("VideoPlayer", "MEDIA_ERROR_SERVER_DIED")
                        MediaPlayer.MEDIA_ERROR_NOT_VALID_FOR_PROGRESSIVE_PLAYBACK -> Log.e("VideoPlayer", "MEDIA_ERROR_NOT_VALID_FOR_PROGRESSIVE_PLAYBACK")
                        MediaPlayer.MEDIA_ERROR_IO -> Log.e("VideoPlayer", "MEDIA_ERROR_IO (File not found/read error)")
                        MediaPlayer.MEDIA_ERROR_MALFORMED -> Log.e("VideoPlayer", "MEDIA_ERROR_MALFORMED (Corrupt file)")
                        MediaPlayer.MEDIA_ERROR_UNSUPPORTED -> Log.e("VideoPlayer", "MEDIA_ERROR_UNSUPPORTED (Format not supported)")
                        MediaPlayer.MEDIA_ERROR_TIMED_OUT -> Log.e("VideoPlayer", "MEDIA_ERROR_TIMED_OUT")
                    }

                    showErrorAndFinish("Playback error: what=$what, extra=$extra")
                    true
                }

                setOnInfoListener { mp, what, extra ->
                    Log.d("VideoPlayer", "MediaPlayer info: what=$what, extra=$extra")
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
                .setTitle("Error")
                .setMessage(message)
                .setPositiveButton("OK") { _, _ -> finish() }
                .show()
        }
    }

    private fun cleanup() {
        Log.d("VideoPlayer", "Cleaning up resources")
        mediaPlayer?.release()
        mediaPlayer = null
    }

    override fun onPause() {
        super.onPause()
        Log.d("VideoPlayer", "onPause()")

        // Track time like old project
        partialWatchedEndDate = Date()
        val partialWatchedTime = ((partialWatchedEndDate.time - partialWatchedStartDate.time) / 1000).toInt()
        totalWatchedTime += partialWatchedTime

        mediaPlayer?.pause()
    }

    override fun onResume() {
        super.onResume()
        Log.d("VideoPlayer", "onResume()")
        partialWatchedStartDate = Date()
    }

    override fun onDestroy() {
        super.onDestroy()
        Log.d("VideoPlayer", "onDestroy()")

        // Final time tracking
        partialWatchedEndDate = Date()
        val partialWatchedTime = ((partialWatchedEndDate.time - partialWatchedStartDate.time) / 1000).toInt()
        totalWatchedTime += partialWatchedTime

        Log.d("VideoPlayer", "Total watched time: $totalWatchedTime seconds")

        // Save to database for analytics (but NO watched tracking)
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

                // ⬇️⬇️⬇️ REMOVED: No watched videos tracking ⬇️⬇️⬇️
                // All videos remain available immediately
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
                Log.d("VideoPlayer", "✅ Cleared video cache")
            }
        } catch (e: Exception) {
            Log.e("VideoPlayer", "Error clearing cache: ${e.message}")
        }
    }
}