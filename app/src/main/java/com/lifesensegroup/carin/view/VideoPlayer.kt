package com.lifesensegroup.carin.view

import android.media.MediaPlayer
import android.os.Bundle
import android.view.SurfaceHolder
import android.view.View
import android.view.WindowManager
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AlertDialog
import com.lifesensegroup.carin.R
import com.lifesensegroup.carin.manager.VideoDownloadManager
import java.io.File
import java.io.FileOutputStream
import java.io.InputStream
import java.io.OutputStream

class VideoPlayer : AppCompatActivity(), SurfaceHolder.Callback {

    private var mediaPlayer: MediaPlayer? = null
    private var videoCode: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_video_player)

        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)

        videoCode = intent.getStringExtra("video_code")
        if (videoCode == null) {
            showErrorAndFinish("Video not specified")
            return
        }

        val playerView = findViewById<android.view.SurfaceView>(R.id.playerView)
        playerView.holder.addCallback(this)
    }

    override fun surfaceCreated(holder: SurfaceHolder) {
        loadVideo()
    }

    override fun surfaceChanged(holder: SurfaceHolder, format: Int, width: Int, height: Int) {}

    override fun surfaceDestroyed(holder: SurfaceHolder) {
        releaseMediaPlayer()
    }

    private fun loadVideo() {
        try {
            val filename = VideoDownloadManager.instance.getVideoFilename(videoCode!!)
            if (filename == null) {
                showErrorAndFinish("Video not found")
                return
            }

            // Get the video file
            val videoFile = getVideoFile(filename)
            if (videoFile == null) {
                showErrorAndFinish("Cannot load video file")
                return
            }

            // Play the video
            playVideo(videoFile)

        } catch (e: Exception) {
            showErrorAndFinish("Error: ${e.message}")
        }
    }

    private fun getVideoFile(filename: String): File? {
        return try {
            val assetPath = "videos/$filename"

            // Create cache directory
            val cacheDir = File(cacheDir, "videos")
            if (!cacheDir.exists()) {
                cacheDir.mkdirs()
            }

            // Create cache file
            val cacheFile = File(cacheDir, filename)

            // Copy from assets to cache
            val inputStream: InputStream = assets.open(assetPath)
            val outputStream: OutputStream = FileOutputStream(cacheFile)

            inputStream.copyTo(outputStream)
            inputStream.close()
            outputStream.close()

            cacheFile
        } catch (e: Exception) {
            null
        }
    }

    private fun playVideo(videoFile: File) {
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
        val progressBar = findViewById<android.widget.ProgressBar>(R.id.progressBar)
        progressBar.visibility = View.VISIBLE
    }

    private fun hideLoading() {
        val progressBar = findViewById<android.widget.ProgressBar>(R.id.progressBar)
        progressBar.visibility = View.INVISIBLE
    }

    private fun showErrorAndFinish(message: String) {
        AlertDialog.Builder(this)
            .setTitle("Error")
            .setMessage(message)
            .setPositiveButton("OK") { _, _ -> finish() }
            .show()
    }

    private fun releaseMediaPlayer() {
        mediaPlayer?.release()
        mediaPlayer = null
    }

    override fun onPause() {
        super.onPause()
        mediaPlayer?.pause()
    }

    override fun onDestroy() {
        super.onDestroy()
        releaseMediaPlayer()
        window.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
    }
}