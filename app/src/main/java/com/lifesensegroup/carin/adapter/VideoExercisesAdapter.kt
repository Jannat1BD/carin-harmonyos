package com.lifesensegroup.carin.adapter

import android.content.Context
import android.content.Intent
import android.graphics.BitmapFactory
import android.util.Log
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
import java.io.FileNotFoundException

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

    // ADD THIS: Debug log when adapter is created
    init {
        Log.d("VideoAdapter", "ADAPTER CREATED with ${entitiesList.size} items")
        entitiesList.forEachIndexed { index, entity ->
            if (entity is VideoExercise) {
                Log.d("VideoAdapter", "  Item $index: Code='${entity.code}', Title='${entity.title}'")
            }
        }
    }

    inner class VideoExerciseViewHolder(val binding: CellExerciseVideoBinding) :
        RecyclerView.ViewHolder(binding.root) {

        init {
            // FIX: Set click listener PROPERLY
            binding.btnPlay.setOnClickListener {
                Log.d("VideoAdapter", "✅ PLAY BUTTON CLICKED at position $adapterPosition")
                handleVideoClick()
            }

            binding.btnInfo.setOnClickListener {
                Log.d("VideoAdapter", "✅ INFO BUTTON CLICKED at position $adapterPosition")
                handleInfoClick()
            }

            // Backup: Make thumbnail clickable too
            binding.imgThumb.setOnClickListener {
                Log.d("VideoAdapter", "✅ THUMBNAIL CLICKED at position $adapterPosition")
                handleVideoClick()
            }
        }

        private fun handleVideoClick() {
            val position = adapterPosition
            Log.d("VideoAdapter", "Processing click for position $position")

            if (position != RecyclerView.NO_POSITION && position < entitiesList.size) {
                val entity = entitiesList[position]
                if (entity is VideoExercise) {
                    Log.d("VideoAdapter", "🎬 Playing video: ${entity.code} - ${entity.title}")
                    playLocalVideo(entity)
                } else {
                    Log.e("VideoAdapter", "❌ Entity at $position is not a VideoExercise")
                }
            } else {
                Log.e("VideoAdapter", "❌ Invalid position: $position")
            }
        }

        private fun handleInfoClick() {
            val position = adapterPosition
            if (position != RecyclerView.NO_POSITION && position < entitiesList.size) {
                val entity = entitiesList[position]
                if (entity is VideoExercise) {
                    showVideoInfo(entity)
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
        Log.d("VideoAdapter", "Creating view holder type: $viewType")
        return when (viewType) {
            VIDEO -> {
                val binding = CellExerciseVideoBinding.inflate(
                    LayoutInflater.from(parent.context),
                    parent,
                    false
                )
                VideoExerciseViewHolder(binding)
            }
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

            Log.d("VideoAdapter", "📱 Binding position $position: ${video.code} - ${video.title}")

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

            // Load thumbnail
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
            // Try .jpg first
            val thumbnailName = "$videoCode.jpg"
            try {
                val inputStream = context.assets.open("images/$thumbnailName")
                val bitmap = BitmapFactory.decodeStream(inputStream)
                inputStream.close()

                if (bitmap != null) {
                    Log.d("VideoAdapter", "✅ Loaded thumbnail: $thumbnailName")
                    imageView.setImageBitmap(bitmap)
                    return
                }
            } catch (e: FileNotFoundException) {
                Log.d("VideoAdapter", "❌ Thumbnail not found: images/$thumbnailName")
            }

            // Try .png
            val pngName = "$videoCode.png"
            try {
                val inputStream = context.assets.open("images/$pngName")
                val bitmap = BitmapFactory.decodeStream(inputStream)
                inputStream.close()

                if (bitmap != null) {
                    Log.d("VideoAdapter", "✅ Loaded PNG: $pngName")
                    imageView.setImageBitmap(bitmap)
                    return
                }
            } catch (e: FileNotFoundException) {
                // Continue to default
            }

            // No thumbnail found
            Log.w("VideoAdapter", "⚠️ No thumbnail for: $videoCode")
            imageView.setBackgroundColor(0xFFCCCCCC.toInt())

        } catch (e: Exception) {
            Log.e("VideoAdapter", "❌ Error loading thumbnail: ${e.message}")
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
        Log.d("VideoAdapter", "🚀 === LAUNCHING VIDEO PLAYER ===")
        Log.d("VideoAdapter", "Video code: '${video.code}'")
        Log.d("VideoAdapter", "Video title: '${video.title}'")

        // Check if video exists in assets
        val hasVideo = VideoDownloadManager.instance.hasVideo(video.code)
        Log.d("VideoAdapter", "Video exists in assets: $hasVideo")

        if (!hasVideo) {
            Log.e("VideoAdapter", "❌ CRITICAL: Video '${video.code}' not found!")

            // List all available video codes
            val allCodes = VideoDownloadManager.instance.getAllVideoCodes()
            Log.e("VideoAdapter", "=== Available video codes (${allCodes.size}) ===")
            allCodes.forEach { code ->
                Log.e("VideoAdapter", "  - '$code'")
            }

            // List files in assets/videos
            try {
                val files = context.assets.list("videos")
                Log.e("VideoAdapter", "=== Files in assets/videos/ (${files?.size ?: 0}) ===")
                files?.forEach { file ->
                    Log.e("VideoAdapter", "  - $file")
                }
            } catch (e: Exception) {
                Log.e("VideoAdapter", "Cannot list assets: ${e.message}")
            }
            return
        }

        // Get filename for debugging
        val filename = VideoDownloadManager.instance.getVideoFilename(video.code)
        Log.d("VideoAdapter", "Video filename: $filename")

        // Launch VideoPlayer with local video info
        val intent = Intent(context, VideoPlayer::class.java)
        intent.putExtra("video_code", video.code)
        intent.putExtra("title", video.title)
        intent.putExtra("exercise", true)

        Log.d("VideoAdapter", "Starting VideoPlayer...")

        try {
            context.startActivity(intent)
            Log.d("VideoAdapter", "✅ VideoPlayer activity started")
        } catch (e: Exception) {
            Log.e("VideoAdapter", "❌ Failed to start VideoPlayer: ${e.message}", e)
        }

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