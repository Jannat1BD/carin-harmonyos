package com.lifesensegroup.carin.adapter

import android.content.Context
import android.content.Intent
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.appcompat.app.AlertDialog
import androidx.recyclerview.widget.RecyclerView
import com.lifesensegroup.carin.R
import com.lifesensegroup.carin.databinding.CellExerciseVideoBinding
import com.lifesensegroup.carin.databinding.CellHistoryButtonBinding
import com.lifesensegroup.carin.databinding.CellWeekHeaderBinding
import com.lifesensegroup.carin.enumeration.Setting
import com.lifesensegroup.carin.manager.SettingsManager
import com.lifesensegroup.carin.manager.VideoDownloadManager
import com.lifesensegroup.carin.model.*
import com.lifesensegroup.carin.view.ExercisesHistoryActivity
import com.lifesensegroup.carin.view.VideoPlayer
import com.squareup.picasso.Picasso

class VideoExercisesAdapter(
    private val isHistory: Boolean,
    private val context: Context,
    private val entitiesList: List<ListEntity>
) : RecyclerView.Adapter<RecyclerView.ViewHolder>() {

    private val VIDEO = 0
    private val WEEK_HEADER = 1
    private val SEE_HISTORY_BUTTON = 2

    private var currentElementIndex = -1
    private var lastInfoClicked = ""

    private val videoManager get() = VideoDownloadManager.instance

    inner class VideoExerciseViewHolder(val binding: CellExerciseVideoBinding) :
        RecyclerView.ViewHolder(binding.root) {

        init {
            binding.btnPlay.setOnClickListener {
                val position = adapterPosition
                if (position != RecyclerView.NO_POSITION) {
                    val entity = entitiesList[position]
                    if (entity is VideoExercise) {
                        playLocalVideo(entity)
                    }
                }
            }

            binding.btnInfo.setOnClickListener {
                val position = adapterPosition
                if (position != RecyclerView.NO_POSITION) {
                    val entity = entitiesList[position]
                    if (entity is VideoExercise) {
                        showVideoInfo(entity)
                    }
                }
            }
        }
    }

    inner class WeekHeaderViewHolder(val binding: CellWeekHeaderBinding) :
        RecyclerView.ViewHolder(binding.root)

    inner class SeeHistoryButtonViewHolder(val binding: CellHistoryButtonBinding) :
        RecyclerView.ViewHolder(binding.root) {

        init {
            binding.btnSeeHistory.setOnClickListener {
                context.startActivity(Intent(context, ExercisesHistoryActivity::class.java))
            }
        }
    }

    override fun getItemViewType(position: Int): Int {
        return when (entitiesList[position].type()) {
            ListEntityEnum.Video -> VIDEO
            ListEntityEnum.Header -> WEEK_HEADER
            ListEntityEnum.Button -> SEE_HISTORY_BUTTON
        }
    }

    override fun getItemCount(): Int = entitiesList.size

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        return when (viewType) {
            VIDEO -> VideoExerciseViewHolder(
                CellExerciseVideoBinding.inflate(
                    LayoutInflater.from(parent.context),
                    parent,
                    false
                )
            )
            WEEK_HEADER -> WeekHeaderViewHolder(
                CellWeekHeaderBinding.inflate(
                    LayoutInflater.from(parent.context),
                    parent,
                    false
                )
            )
            SEE_HISTORY_BUTTON -> SeeHistoryButtonViewHolder(
                CellHistoryButtonBinding.inflate(
                    LayoutInflater.from(parent.context),
                    parent,
                    false
                )
            )
            else -> object : RecyclerView.ViewHolder(View(parent.context)) {}
        }
    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        val entity = entitiesList[position]

        if (holder is VideoExerciseViewHolder) {
            val video = entity as VideoExercise
            val b = holder.binding

            b.tvTitle.text = video.title

            // Info button visibility
            b.btnInfo.visibility = if (video.description.isNullOrBlank()) View.INVISIBLE else View.VISIBLE

            // Handle watched videos
            val watchedVideos = SettingsManager.instance.get(Setting.StringType.VideosWatched)
            val isWatched = watchedVideos.contains(",${video.code}")

            if (isWatched) {
                b.vinkThumb.visibility = View.VISIBLE
                currentElementIndex = position
                enableAllViews(b)
            } else {
                b.vinkThumb.visibility = View.INVISIBLE
                if (!isHistory) {
                    handleUnwatchedVideo(position, video, b)
                } else {
                    enableAllViews(b)
                }
            }

            // ✅ Load thumbnail from assets/images/ folder
            loadThumbnail(video.code, b.imgThumb)
        }

        if (holder is WeekHeaderViewHolder) {
            val header = entity as HeaderEntity
            holder.binding.tvWeekHeader.text = context.getString(R.string.week, header.week)
        }
    }

    private fun enableAllViews(b: CellExerciseVideoBinding) {
        b.btnPlay.alpha = 1f
        b.btnInfo.alpha = 1f
        b.imgThumb.alpha = 1f
        b.tvTitle.alpha = 1f
        b.vinkThumb.alpha = 1f
        b.btnPlay.isEnabled = true
        b.btnInfo.isEnabled = true
    }

    private fun handleUnwatchedVideo(position: Int, video: VideoExercise, b: CellExerciseVideoBinding) {
        if (position != 0 && currentElementIndex != (position - 1)) {
            // Disable video if previous one not watched
            b.btnPlay.alpha = 0.5f
            b.btnInfo.alpha = 0.5f
            b.imgThumb.alpha = 0.5f
            b.tvTitle.alpha = 0.5f
            b.btnPlay.isEnabled = false
            b.btnInfo.isEnabled = false
        } else {
            // Enable video
            enableAllViews(b)
        }
    }

    private fun loadThumbnail(videoCode: String, imageView: android.widget.ImageView) {
        try {
            // ✅ Your thumbnails are in assets/images/
            val imgPath = "file:///android_asset/images/$videoCode.jpg"

            Picasso.get()
                .load(imgPath)
                .into(imageView)

        } catch (e: Exception) {
            // If loading fails, show a simple gray background
            imageView.setBackgroundColor(0xFFCCCCCC.toInt())
        }
    }

    private fun showVideoInfo(video: VideoExercise) {
        lastInfoClicked = video.code
        AlertDialog.Builder(context)
            .setTitle(video.title)
            .setMessage(video.description)
            .setPositiveButton(R.string.got_it) { dialog, _ ->
                dialog.dismiss()
                notifyDataSetChanged()
            }
            .show()
    }

    private fun playLocalVideo(video: VideoExercise) {
        // Check if video exists before playing
        if (!videoManager.hasVideo(video.code)) {
            AlertDialog.Builder(context)
                .setTitle("Video Not Available")
                .setMessage("Video '${video.title}' is not available in the app.")
                .setPositiveButton("OK", null)
                .show()
            return
        }

        val intent = Intent(context, VideoPlayer::class.java)
        intent.putExtra("video_code", video.code)
        intent.putExtra("exercise", true)
        intent.putExtra("title", video.title)
        context.startActivity(intent)

        markVideoAsWatched(video.code)
    }

    private fun markVideoAsWatched(videoCode: String) {
        val watchedVideos = SettingsManager.instance.get(Setting.StringType.VideosWatched)
        if (!watchedVideos.contains(",$videoCode")) {
            val updated = if (watchedVideos.isBlank()) {
                ",$videoCode"
            } else {
                "$watchedVideos,$videoCode"
            }
            SettingsManager.instance.set(Setting.StringType.VideosWatched, updated)
        }
    }




}