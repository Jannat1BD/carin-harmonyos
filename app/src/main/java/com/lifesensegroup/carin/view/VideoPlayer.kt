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
import java.lang.NullPointerException
import java.util.*

class VideoPlayer : AppCompatActivity() {

    // FEEL FREE TO CHANGE the minimum watching time
    private val MINIMUM_SECS_FOR_DBENTRY = 15

    private lateinit var openedVideoDate: Date

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_video_player)

        if (intent.getBooleanExtra("exercise", false)) {
            openedVideoDate = Date()
        }

        openVideo(intent.getStringExtra("uri"))
    }

    private fun openVideo(link: String) {
        showLoading(true)
        val controller = MediaController(this)
        controller.setAnchorView(videoView)
        controller.setMediaPlayer(videoView)
        val videoUri = Uri.parse(link)
        with(videoView) {
            setMediaController(controller)
            setVideoURI(videoUri)
            start()
            setOnPreparedListener { showLoading(false) }
        }
    }

    private fun showLoading(show: Boolean) {
        progressBar.visibility = if (show) View.VISIBLE else View.INVISIBLE
    }

    override fun onDestroy() {
        super.onDestroy()

        if (intent.getBooleanExtra("exercise", false)) {
            val videoCode = intent.getStringExtra("code")
            val videoTitle = intent.getStringExtra("title")
            val watchedTime = ((Date().time - openedVideoDate.time) / 1000).toInt() // seconds watched
            if (watchedTime >= MINIMUM_SECS_FOR_DBENTRY) {
                DBManager.instance.createDBEntry(DBEntryType.Video, watchedTime, openedVideoDate, "$videoCode - $videoTitle")
            }
        }
    }
}