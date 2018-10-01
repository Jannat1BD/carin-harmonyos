package com.lifesensegroup.carin.view

import android.net.Uri
import android.os.Bundle
import android.support.v7.app.AppCompatActivity
import android.view.View
import android.widget.MediaController
import com.lifesensegroup.carin.R
import com.lifesensegroup.carin.enumeration.DBEntryType
import com.lifesensegroup.carin.manager.DBManager
import kotlinx.android.synthetic.main.activity_video_player.*
import java.util.*

class VideoPlayer : AppCompatActivity() {

    val MINIMUM_SECS_FOR_DBENTRY = 15

    private lateinit var openedVideoDate: Date
    private var videoNumber = 0
    private lateinit var videoTitle: String
    private var isVideoExercise = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_video_player)

        openedVideoDate = Date()
        videoNumber = intent.getIntExtra("number", 0)
        videoTitle = intent.getStringExtra("title")
        isVideoExercise = intent.getBooleanExtra("exercise", false)
        openVideo(intent.getStringExtra("uri"))
    }

    private fun openVideo(link: String) {
        showLoading(true)
        val controller = MediaController(this)
        controller.setAnchorView(videoView)
        controller.setMediaPlayer(videoView)
        with(videoView) {
            setMediaController(controller)
            setVideoURI(Uri.parse(link))
            start()
            setOnPreparedListener { showLoading(false) }
        }
    }

    private fun showLoading(show: Boolean) {
        progressBar.visibility = if (show) View.VISIBLE else View.INVISIBLE
    }

    override fun onDestroy() {
        super.onDestroy()
        
        if (isVideoExercise) {
            val watchedTime = (Date().time - openedVideoDate.time) / 1000
            if (watchedTime >= MINIMUM_SECS_FOR_DBENTRY) {
                DBManager.instance.createDBEntry(DBEntryType.Video, videoNumber, openedVideoDate, videoTitle)
            }
        }
    }
}