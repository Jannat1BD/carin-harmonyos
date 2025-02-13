/*
package com.lifesensegroup.carin.adapter


import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.widget.*
import androidx.recyclerview.widget.RecyclerView
import com.lifesensegroup.carin.R
import com.lifesensegroup.carin.enumeration.Setting
import com.lifesensegroup.carin.manager.SettingsManager
import com.lifesensegroup.carin.model.*
import com.lifesensegroup.carin.util.*
import com.lifesensegroup.carin.view.ExercisesHistoryActivity
import com.lifesensegroup.carin.view.VideoPlayer
import com.squareup.picasso.Picasso
import kotlinx.android.synthetic.main.activity_exercises.view.*
import kotlinx.android.synthetic.main.cell_exercise_video.view.*
import kotlinx.android.synthetic.main.cell_exercise_video.view.btnPlay
import kotlinx.android.synthetic.main.cell_exercise_video.view.tvTitle
import kotlinx.android.synthetic.main.cell_history_button.view.*
import kotlinx.android.synthetic.main.cell_tutorial_video.view.*
import kotlinx.android.synthetic.main.cell_week_header.view.*
//import org.jetbrains.anko.startActivity


class VideoExercisesAdapter(private val isHistory: Boolean,private val context: Context, private val entitiesList: List<ListEntity>): RecyclerView.Adapter<RecyclerView.ViewHolder>() {

    private val VIDEO = 0
    private val WEEK_HEADER = 1
    private val SEE_HISTORY_BUTTON = 2
    private var current_element_nr = -1
    private var lastInfoClicked = ""

    inner class VideoExerciseViewHolder(view: View): RecyclerView.ViewHolder(view){
        val tvTitle: AppCompatTextView = view.tvTitle
        val imgThumb: AppCompatImageView = view.imgThumb
        val btnPlay: AppCompatButton = view.btnPlay
        val btnInfo: AppCompatImageButton = view.btnInfo
        val vinkThumb:  AppCompatImageView = view.vinkTumb

    }

    inner class SeeHistoryButtonViewHolder(view: View): RecyclerView.ViewHolder(view){
        val btnSeeHistory: AppCompatButton = view.btnSeeHistory
    }

    inner class WeekHeaderViewHolder(view: View) : RecyclerView.ViewHolder(view){
        val tvWeek: AppCompatTextView = view.tvWeekHeader
    }

    override fun getItemViewType(position: Int): Int {
        val entity = entitiesList[position]
        return when (entity.type()){
            ListEntityEnum.Video -> VIDEO
            ListEntityEnum.Header -> WEEK_HEADER
            ListEntityEnum.Button -> SEE_HISTORY_BUTTON
        }
    }

    override fun getItemCount(): Int {
        return entitiesList.count()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        return when(viewType){
            VIDEO -> VideoExerciseViewHolder(LayoutInflater.from(parent.context).inflate(R.layout.cell_exercise_video, parent, false))
            WEEK_HEADER -> WeekHeaderViewHolder(LayoutInflater.from(parent.context).inflate(R.layout.cell_week_header, parent, false))
            SEE_HISTORY_BUTTON -> SeeHistoryButtonViewHolder(LayoutInflater.from(parent.context).inflate(R.layout.cell_history_button, parent, false))
            else -> return object: RecyclerView.ViewHolder(View(parent.context)){} // is it right to do like this?
        }
    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        val entity = entitiesList[position]
        if (holder is VideoExerciseViewHolder){
            val video = entity as VideoExercise
            holder.tvTitle.text = video.title
            holder.btnPlay.setOnClickListener {
                if (Utils.isConnectedToInternet()){
                    context.startActivity<VideoPlayer>(
                            "uri" to video.link,
                            "exercise" to true,
                            "code" to video.code,
                            "title" to video.title
                    )
                } else {
                    Toast.makeText(context, R.string.internet_connection_required, Toast.LENGTH_LONG).show()
                }
            }
            if (video.description.isNullOrBlank()) {
                holder.btnInfo.visibility = View.INVISIBLE
            } else {
                holder.btnInfo.visibility = View.VISIBLE
                holder.btnInfo.setOnClickListener {
                    lastInfoClicked = video.code
                    AlertDialog.Builder(context)
                            .setMessage(video.description)
                            .setPositiveButton(R.string.got_it){ dialog, _ ->
                                dialog.dismiss(); this.notifyDataSetChanged();
                            }.show()
                            .customized()
                }
            }


            var watchedVideosStringNumbers:String = SettingsManager.instance.get(Setting.StringType.VideosWatched)

            var codeStr = "," + video.code
            if (codeStr in watchedVideosStringNumbers)
            {
                holder.vinkThumb.visibility = View.VISIBLE
                current_element_nr = position;
                holder.btnInfo.alpha = 1F
                holder.btnPlay.alpha = 1F
                holder.imgThumb.alpha = 1F
                holder.tvTitle.alpha = 1F
                holder.vinkThumb.alpha = 1F

            }
            else
            {
                holder.vinkThumb.visibility = View.INVISIBLE
                if (!isHistory) {
                    // disable the other videos focus on the current to watch
                    if ((position != 0) && (current_element_nr != (position - 1))) {
                        holder.btnInfo.alpha = 1F
                        holder.btnPlay.alpha = 1F
                        holder.imgThumb.alpha = 1F
                        holder.tvTitle.alpha = 1F
                        holder.vinkThumb.alpha = 1F
                    }
                    else
                    {
                        if (video.code != lastInfoClicked) {
                            if (!video.description.isNullOrBlank()) {
                                holder.imgThumb.alpha = 1F
                                holder.tvTitle.alpha = 1F
                            }
                            holder.btnInfo.alpha = 1F  // just to make sure alpha is restored
                        }
                        else {
                            holder.imgThumb.alpha = 1F
                            holder.tvTitle.alpha = 1F
                        }
                    }
                }
            }

            //val ims: InputStream = this.context.getAssets().open("1.jpg")
            var str = "file:///android_asset/images/" + video.code.toString() + ".jpg"
            Picasso.get().load(str).into(holder.imgThumb)
           // Picasso.get().load(video.thumb)
           //         .transform(BlurTransformation(25,3)).into(holder.imgThumb)
        }
        if(holder is WeekHeaderViewHolder){
            holder.tvWeek.text = context.resources.getString(R.string.week, (entity as HeaderEntity).week)
        }
        if(holder is SeeHistoryButtonViewHolder){
            holder.btnSeeHistory.setOnClickListener {
                context.startActivity<ExercisesHistoryActivity>()
            }
        }
    }
}    */

package com.lifesensegroup.carin.adapter

import android.content.Context
import android.content.Intent
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.widget.AppCompatButton
import androidx.appcompat.widget.AppCompatImageButton
import androidx.appcompat.widget.AppCompatImageView
import androidx.appcompat.widget.AppCompatTextView
import androidx.recyclerview.widget.RecyclerView
import com.lifesensegroup.carin.R
import com.lifesensegroup.carin.enumeration.Setting
import com.lifesensegroup.carin.manager.SettingsManager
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
    private var currentElementNr = -1
    private var lastInfoClicked = ""

    inner class VideoExerciseViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val tvTitle: AppCompatTextView = view.findViewById(R.id.tvTitle)
        val imgThumb: AppCompatImageView = view.findViewById(R.id.imgThumb)
        val btnPlay: AppCompatButton = view.findViewById(R.id.btnPlay)
        val btnInfo: AppCompatImageButton = view.findViewById(R.id.btnInfo)
        val vinkThumb: AppCompatImageView = view.findViewById(R.id.vinkTumb)
    }

    inner class SeeHistoryButtonViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val btnSeeHistory: AppCompatButton = view.findViewById(R.id.btnSeeHistory)
    }

    inner class WeekHeaderViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val tvWeek: AppCompatTextView = view.findViewById(R.id.tvWeekHeader)
    }

    override fun getItemViewType(position: Int): Int {
        val entity = entitiesList[position]
        return when (entity.type()) {
            ListEntityEnum.Video -> VIDEO
            ListEntityEnum.Header -> WEEK_HEADER
            ListEntityEnum.Button -> SEE_HISTORY_BUTTON
        }
    }

    override fun getItemCount(): Int {
        return entitiesList.size
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        return when (viewType) {
            VIDEO -> VideoExerciseViewHolder(
                LayoutInflater.from(parent.context).inflate(R.layout.cell_exercise_video, parent, false)
            )
            WEEK_HEADER -> WeekHeaderViewHolder(
                LayoutInflater.from(parent.context).inflate(R.layout.cell_week_header, parent, false)
            )
            SEE_HISTORY_BUTTON -> SeeHistoryButtonViewHolder(
                LayoutInflater.from(parent.context).inflate(R.layout.cell_history_button, parent, false)
            )
            else -> object : RecyclerView.ViewHolder(View(parent.context)) {}
        }
    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        val entity = entitiesList[position]
        if (holder is VideoExerciseViewHolder) {
            val video = entity as VideoExercise
            holder.tvTitle.text = video.title
            holder.btnPlay.setOnClickListener {
                if (Utils.isConnectedToInternet()) {
                    val intent = Intent(context, VideoPlayer::class.java)
                    intent.putExtra("uri", video.link)
                    intent.putExtra("exercise", true)
                    intent.putExtra("code", video.code)
                    intent.putExtra("title", video.title)
                    context.startActivity(intent)
                } else {
                    Toast.makeText(context, R.string.internet_connection_required, Toast.LENGTH_LONG).show()
                }
            }
            if (video.description.isNullOrBlank()) {
                holder.btnInfo.visibility = View.INVISIBLE
            } else {
                holder.btnInfo.visibility = View.VISIBLE
                holder.btnInfo.setOnClickListener {
                    lastInfoClicked = video.code
                    AlertDialog.Builder(context)
                        .setMessage(video.description)
                        .setPositiveButton(R.string.got_it) { dialog, _ ->
                            dialog.dismiss()
                            this.notifyDataSetChanged()
                        }.show()
                }
            }

            val watchedVideosStringNumbers: String = SettingsManager.instance.get(Setting.StringType.VideosWatched)
            val codeStr = ",${video.code}"
            if (codeStr in watchedVideosStringNumbers) {
                holder.vinkThumb.visibility = View.VISIBLE
                currentElementNr = position
            } else {
                holder.vinkThumb.visibility = View.INVISIBLE
            }

            val imageUrl = "file:///android_asset/images/${video.code}.jpg"
            Picasso.get().load(imageUrl).into(holder.imgThumb)
        }
        if (holder is WeekHeaderViewHolder) {
            holder.tvWeek.text = context.resources.getString(R.string.week, (entity as HeaderEntity).week)
        }
        if (holder is SeeHistoryButtonViewHolder) {
            holder.btnSeeHistory.setOnClickListener {
                context.startActivity(Intent(context, ExercisesHistoryActivity::class.java))
            }
        }
    }
}
