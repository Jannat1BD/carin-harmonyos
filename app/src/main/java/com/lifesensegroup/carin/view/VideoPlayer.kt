package com.lifesensegroup.carin.view

import android.net.Uri
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import android.view.View
import android.view.WindowManager
import com.google.android.exoplayer2.C
import com.google.android.exoplayer2.ExoPlayerFactory
import com.google.android.exoplayer2.Player
import com.google.android.exoplayer2.SimpleExoPlayer
import com.google.android.exoplayer2.source.MediaSource
import com.google.android.exoplayer2.trackselection.DefaultTrackSelector
import com.google.android.exoplayer2.util.Util
import com.lifesensegroup.carin.R
import com.lifesensegroup.carin.enumeration.DBEntryType
import com.lifesensegroup.carin.enumeration.Setting
import com.lifesensegroup.carin.manager.DBManager
import com.lifesensegroup.carin.manager.SettingsManager
import com.lifesensegroup.carin.manager.VideoDownloadManager
import kotlinx.android.synthetic.main.activity_intro.*
import kotlinx.android.synthetic.main.activity_video_player.*
import kotlinx.android.synthetic.main.exo_playback_control_view.*
import org.jetbrains.anko.sdk25.coroutines.onClick
import java.util.*

class VideoPlayer : AppCompatActivity() {

    // Saved instance state keys.
    private val KEY_TRACK_SELECTOR_PARAMETERS = "track_selector_parameters"
    private val KEY_POSITION = "position"

    // FEEL FREE TO CHANGE the minimum watching time
    private val MINIMUM_SECS_FOR_DBENTRY = 15

    private lateinit var openedVideoDate: Date

    private var player: SimpleExoPlayer? = null
    private var videoSource : MediaSource? = null
    private lateinit var videoUri : Uri
    private var trackSelector : DefaultTrackSelector? = null
    private var trackSelectorParameters : DefaultTrackSelector.Parameters? = null
    private var startPosition : Long = 0

    private var totalWatchedTime = 0  // seconds
    private lateinit var partialWatchedStartDate : Date
    private lateinit var partialWatchedEndDate : Date

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_video_player)

        if (intent.getBooleanExtra("exercise", false)) {
            openedVideoDate = Date()
        }

        videoUri = Uri.parse(intent.getStringExtra("uri"))

        exo_close.onClick { finish() }

        savedInstanceState?.let {
            trackSelectorParameters = it.getParcelable(KEY_TRACK_SELECTOR_PARAMETERS)
            startPosition = savedInstanceState.getLong(KEY_POSITION)
        } ?: run {
            trackSelectorParameters = DefaultTrackSelector.ParametersBuilder().build()
            clearStartPosition()
        }

        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        updateTrackSelectorParameters()
        updateStartPosition()
        outState.putParcelable(KEY_TRACK_SELECTOR_PARAMETERS, trackSelectorParameters)
        outState.putLong(KEY_POSITION, startPosition)
    }

    override fun onStart() {
        super.onStart()
        if (Util.SDK_INT > 23) {
            initializePlayer()
            if (playerView != null) {
                playerView.onResume()
                player?.seekTo(startPosition)
            }
        }
    }

    override fun onResume() {
        super.onResume()
        partialWatchedStartDate = Date()

        if (Util.SDK_INT <= 23 || player == null) {
            initializePlayer()
            playerView.onResume()
            player?.seekTo(startPosition)
        }
    }

    override fun onPause() {
        super.onPause()
        partialWatchedEndDate = Date()
        val partialWatchedTime = ((partialWatchedEndDate.time - partialWatchedStartDate.time) / 1000 ).toInt()
        totalWatchedTime += partialWatchedTime

        if (Util.SDK_INT <= 23) {
            playerView.onPause()
            releasePlayer()
        }
    }

    override fun onStop() {
        super.onStop()
        if (Util.SDK_INT > 23) {
            playerView.onPause()
            releasePlayer()
        }
    }

    override fun onDestroy() {
        super.onDestroy()

        if (intent.getBooleanExtra("exercise", false)) {
            val videoCode = intent.getStringExtra("code")
            val videoTitle = intent.getStringExtra("title")
            if (totalWatchedTime >= MINIMUM_SECS_FOR_DBENTRY) {
                DBManager.instance.createDBEntry(DBEntryType.Video, totalWatchedTime, openedVideoDate, "$videoCode - $videoTitle")

                var watchedVideosStringNumbers = SettingsManager.instance.get(Setting.StringType.VideosWatched)
                watchedVideosStringNumbers += ",$videoCode"
                SettingsManager.instance.set(Setting.StringType.VideosWatched, watchedVideosStringNumbers) // checked how long a string max can be in REALM this can become large, is 16MB
             }
        }

        VideoDownloadManager.instance.clearVideoCache()

        window.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
    }

    private fun initializePlayer() {
        if (player == null) {
            videoSource = VideoDownloadManager.instance.getMediaSource(videoUri, this)
            trackSelector = VideoDownloadManager.instance.getTrackSelector().also {
                player = ExoPlayerFactory.newSimpleInstance(this, it)
            }
            trackSelectorParameters?.let { params ->
                trackSelector?.parameters = params
            }
        }

        with(player!!){
            playWhenReady = true
            addListener(PlayerEventListener())
            playerView.player = player
            videoSource?.let {
                prepare(it)
            }
        }
    }

    private fun releasePlayer() {
        if (player != null) {
            updateTrackSelectorParameters()
            updateStartPosition()
            player?.release()
            player = null
            videoSource = null
            trackSelector = null
        }
    }

    private fun showLoading(show: Boolean) {
        progressBar.visibility = if (show) View.VISIBLE else View.INVISIBLE
    }

    private fun updateTrackSelectorParameters() {
        trackSelector?.let {
            trackSelectorParameters = it.parameters
        }
    }

    private fun updateStartPosition() {
        player?.let {
            startPosition = Math.max(0, it.contentPosition)
        }
    }

    private fun clearStartPosition() {
        startPosition = C.TIME_UNSET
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