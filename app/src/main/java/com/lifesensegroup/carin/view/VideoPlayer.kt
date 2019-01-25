package com.lifesensegroup.carin.view

import android.net.Uri
import android.os.Bundle
import android.support.v7.app.AppCompatActivity
import android.view.View
import com.google.android.exoplayer2.ExoPlayerFactory
import com.google.android.exoplayer2.Player
import com.google.android.exoplayer2.SimpleExoPlayer
import com.google.android.exoplayer2.source.ExtractorMediaSource
import com.google.android.exoplayer2.upstream.DefaultDataSourceFactory
import com.google.android.exoplayer2.util.Util
import com.lifesensegroup.carin.R
import com.lifesensegroup.carin.enumeration.DBEntryType
import com.lifesensegroup.carin.manager.DBManager
import kotlinx.android.synthetic.main.activity_video_player.*
import java.util.*

class VideoPlayer : AppCompatActivity() {

    // FEEL FREE TO CHANGE the minimum watching time
    private val MINIMUM_SECS_FOR_DBENTRY = 15

    private lateinit var openedVideoDate: Date

    private lateinit var player: SimpleExoPlayer

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_video_player)

        if (intent.getBooleanExtra("exercise", false)) {
            openedVideoDate = Date()
        }

        openVideo(intent.getStringExtra("uri"))
    }

    private fun openVideo(link: String) {
        player = ExoPlayerFactory.newSimpleInstance(this)
        playerView.player = player

        val dataSourceFactory = DefaultDataSourceFactory(this, Util.getUserAgent(this, "@string/app_short_name"))

        val videoUri = Uri.parse(link)
        val videoSource = ExtractorMediaSource.Factory(dataSourceFactory).createMediaSource(videoUri)
        player.prepare(videoSource)
        player.playWhenReady = true
        player.addListener(PlayerEventListener())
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

        player.release()
    }

    inner class PlayerEventListener : Player.EventListener {
        override fun onPlayerStateChanged(playWhenReady: Boolean, playbackState: Int) {
            super.onPlayerStateChanged(playWhenReady, playbackState)

            when (playbackState) {
                Player.STATE_BUFFERING -> showLoading(true)
                Player.STATE_READY -> showLoading(false)
                else -> showLoading(false)
            }
        }
    }
}