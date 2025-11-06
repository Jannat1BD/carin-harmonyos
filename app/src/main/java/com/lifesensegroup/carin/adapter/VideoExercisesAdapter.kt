package com.lifesensegroup.carin.adapter

import android.content.Context
import android.content.Intent
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.recyclerview.widget.RecyclerView
import com.lifesensegroup.carin.R
import com.lifesensegroup.carin.databinding.CellExerciseVideoBinding
import com.lifesensegroup.carin.databinding.CellHistoryButtonBinding
import com.lifesensegroup.carin.databinding.CellWeekHeaderBinding
import com.lifesensegroup.carin.model.*
import com.lifesensegroup.carin.util.Utils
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

    inner class VideoExerciseViewHolder(val binding: CellExerciseVideoBinding) :
        RecyclerView.ViewHolder(binding.root)

    inner class WeekHeaderViewHolder(val binding: CellWeekHeaderBinding) :
        RecyclerView.ViewHolder(binding.root)

    inner class SeeHistoryButtonViewHolder(val binding: CellHistoryButtonBinding) :
        RecyclerView.ViewHolder(binding.root)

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
            else -> throw IllegalArgumentException("Invalid view type")
        }
    }


    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        val entity = entitiesList[position]

        if (holder is VideoExerciseViewHolder) {
            val video = entity as VideoExercise
            val b = holder.binding

            b.tvTitle.text = video.title

            // Play button
            b.btnPlay.setOnClickListener {
                if (Utils.isConnectedToInternet(context)) {
                    val intent = Intent(context, VideoPlayer::class.java)
                    intent.putExtra("uri", video.link)
                    intent.putExtra("exercise", true)
                    intent.putExtra("code", video.code)
                    intent.putExtra("title", video.title)
                    context.startActivity(intent)
                } else {
                    Toast.makeText(
                        context,
                        R.string.internet_connection_required,
                        Toast.LENGTH_LONG
                    ).show()
                }
            }

            // Info button
            if (video.description.isNullOrBlank()) {
                b.btnInfo.visibility = View.INVISIBLE
            } else {
                b.btnInfo.visibility = View.VISIBLE
                b.btnInfo.setOnClickListener {
                    AlertDialog.Builder(context)
                        .setMessage(video.description)
                        .setPositiveButton(R.string.got_it) { dialog, _ ->
                            dialog.dismiss()
                            notifyDataSetChanged()
                        }.show()
                }
            }

            // Handle watched videos
         //   val watchedVideos = getWatchedVideos() //implement this based on your old SettingsManager logic
            val watchedVideos = "" // no videos watched

            if (watchedVideos.contains("," + video.code)) {
                b.vinkThumb.visibility = View.VISIBLE
                b.btnPlay.alpha = 1f
                b.btnInfo.alpha = 1f
                b.imgThumb.alpha = 1f
                b.tvTitle.alpha = 1f
            } else {
                b.vinkThumb.visibility = View.INVISIBLE
                if (!isHistory) {
                    // disable other videos if not watched yet
                    b.btnPlay.alpha = 0.5f
                    b.btnInfo.alpha = 0.5f
                    b.imgThumb.alpha = 0.5f
                    b.tvTitle.alpha = 0.5f
                }
            }

            // Load thumbnail from assets
            val imgPath = "file:///android_asset/images/${video.code}.jpg"
            Picasso.get().load(imgPath).into(b.imgThumb)
        }

        if (holder is WeekHeaderViewHolder) {
            val header = entity as HeaderEntity
            holder.binding.tvWeekHeader.text = context.getString(R.string.week, header.week)
        }

        if (holder is SeeHistoryButtonViewHolder) {
            holder.binding.btnSeeHistory.setOnClickListener {
                context.startActivity(Intent(context, ExercisesHistoryActivity::class.java))
            }
        }
    }


}
