package com.lifesensegroup.carin.view
import com.google.android.exoplayer2.PlaybackException

import android.net.Uri
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import android.view.WindowManager
import com.google.android.exoplayer2.C
import com.google.android.exoplayer2.ExoPlayer
import com.google.android.exoplayer2.Player
import com.google.android.exoplayer2.SimpleExoPlayer
import com.google.android.exoplayer2.source.MediaSource
import com.google.android.exoplayer2.trackselection.DefaultTrackSelector
import com.google.android.exoplayer2.trackselection.TrackSelectionParameters
import com.google.android.exoplayer2.util.Util
import com.lifesensegroup.carin.R
import com.lifesensegroup.carin.manager.VideoDownloadManager
import kotlinx.android.synthetic.main.activity_video_player.*
import kotlinx.android.synthetic.main.exo_playback_control_view.*
import java.util.*

class VideoPlayer : AppCompatActivity() {

    private val KEY_TRACK_SELECTOR_PARAMETERS = "track_selector_parameters"
    private val KEY_POSITION = "position"

    private lateinit var openedVideoDate: Date
    private var player: SimpleExoPlayer? = null
    private var videoSource: MediaSource? = null
    private lateinit var videoUri: Uri
    private var trackSelector: DefaultTrackSelector? = null
    private var trackSelectorParameters: TrackSelectionParameters? = null
    private var startPosition: Long = 0

    private var totalWatchedTime = 0
    private lateinit var partialWatchedStartDate: Date
    private lateinit var partialWatchedEndDate: Date

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_video_player)

        if (intent.getBooleanExtra("exercise", false)) {
            openedVideoDate = Date()
        }

        videoUri = Uri.parse(intent.getStringExtra("uri"))

        exo_close.setOnClickListener { finish() }

        savedInstanceState?.let {
            it.getBundle(KEY_TRACK_SELECTOR_PARAMETERS)?.let { bundle ->
                trackSelectorParameters = TrackSelectionParameters.fromBundle(bundle)
            }
            startPosition = it.getLong(KEY_POSITION)
        } ?: run {
            trackSelectorParameters = TrackSelectionParameters.Builder(this).build()
            clearStartPosition()
        }

        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        updateTrackSelectorParameters() // ✅ Fix: Added this function
        updateStartPosition() // ✅ Fix: Added this function
        outState.putBundle(KEY_TRACK_SELECTOR_PARAMETERS, trackSelectorParameters?.toBundle())
        outState.putLong(KEY_POSITION, startPosition)
    }

    override fun onStart() {
        super.onStart()
        if (Util.SDK_INT > 23) {
            initializePlayer()
            playerView.onResume()
            player?.seekTo(startPosition)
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
        val partialWatchedTime =
            ((partialWatchedEndDate.time - partialWatchedStartDate.time) / 1000).toInt()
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
        VideoDownloadManager.instance.clearVideoCache()
        window.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
    }

    private fun initializePlayer() {
        if (player == null) {
            videoSource = VideoDownloadManager.instance.getMediaSource(videoUri, this)
            trackSelector = VideoDownloadManager.instance.getTrackSelector().also {
                player = SimpleExoPlayer.Builder(this).setTrackSelector(it).build()
            }
            trackSelector?.setParameters(trackSelectorParameters!!) // ✅ Fix: Use `setParameters`
        }

        player?.apply {
            playWhenReady = true
            addListener(PlayerEventListener())
            playerView.player = this
            videoSource?.let { prepare(it) }
        }
    }

    private fun clearStartPosition() {
        startPosition = C.TIME_UNSET
    }

    private fun updateTrackSelectorParameters() {
        trackSelectorParameters = trackSelector?.parameters
    }

    private fun updateStartPosition() {
        startPosition = player?.currentPosition ?: C.TIME_UNSET
    }

    private fun releasePlayer() {
        player?.apply {
            removeListener(PlayerEventListener())
            release()
        }
        player = null
        videoSource = null
        trackSelector = null
    }


    private inner class PlayerEventListener : Player.Listener {
        override fun onPlaybackStateChanged(state: Int) {
            when (state) {
                Player.STATE_IDLE -> {
                    // Player is in idle state
                }
                Player.STATE_BUFFERING -> {
                    // Player is buffering
                }
                Player.STATE_READY -> {
                    // Player is ready to play
                }
                Player.STATE_ENDED -> {
                    // Playback has ended
                }
            }
        }

        override fun onPlayerError(error: PlaybackException) {
            // Handle ExoPlayer errors here
            error.printStackTrace()
        }
    }




}
