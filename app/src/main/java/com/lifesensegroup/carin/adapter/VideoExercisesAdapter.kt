package com.lifesensegroup.carin.adapter

import android.content.Context
import android.support.v7.app.AlertDialog
import android.support.v7.widget.*
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import com.lifesensegroup.carin.R
import com.lifesensegroup.carin.manager.PersonalizedTrainingManager
import com.lifesensegroup.carin.model.PersonalizedVideoExercise
import com.lifesensegroup.carin.model.StandardVideoExercise
import com.lifesensegroup.carin.model.VideoExercise
import com.lifesensegroup.carin.util.*
import com.lifesensegroup.carin.view.ExercisesHistoryActivity
import com.lifesensegroup.carin.view.VideoPlayer
import com.squareup.picasso.Picasso
import kotlinx.android.synthetic.main.cell_level_header.view.*
import kotlinx.android.synthetic.main.cell_see_history_button.view.*
import kotlinx.android.synthetic.main.cell_standard_exercise_video.view.*
import org.jetbrains.anko.startActivity
import kotlinx.android.synthetic.main.cell_personalized_exercise_video.view.tvTitle as pTvTitle
import kotlinx.android.synthetic.main.cell_standard_exercise_video.view.tvTitle as sTvTitle
import kotlinx.android.synthetic.main.cell_personalized_exercise_video.view.imgThumb as pImgThumb
import kotlinx.android.synthetic.main.cell_standard_exercise_video.view.imgThumb as sImgThumb
import kotlinx.android.synthetic.main.cell_personalized_exercise_video.view.btnPlay as pBtnPlay
import kotlinx.android.synthetic.main.cell_standard_exercise_video.view.btnPlay as sBtnPlay

class VideoExercisesAdapter(private val context: Context, private val entitiesList: List<ListEntity>): RecyclerView.Adapter<RecyclerView.ViewHolder>() {

    private val STANDARD_VIDEO = 0
    private val PERSONALIZED_VIDEO = 1
    private val LEVEL_HEADER = 2
    private val SEE_HISTORY_BUTTON = 3

    private val level = PersonalizedTrainingManager.getTrainingLevel()
    private val levelSections = mutableListOf<Pair<Int, List<VideoExercise>>>()

    inner class StandardVideoExerciseViewHolder(view: View): RecyclerView.ViewHolder(view){
        val tvTitle: AppCompatTextView = view.sTvTitle
        val imgThumb: AppCompatImageView = view.sImgThumb
        val btnPlay: AppCompatButton = view.sBtnPlay
        val btnInfo: AppCompatImageButton = view.btnInfo
    }

    inner class PersonalizedVideoExerciseViewHolder(view: View): RecyclerView.ViewHolder(view){
        val tvTitle: AppCompatTextView = view.pTvTitle
        val imgThumb: AppCompatImageView = view.pImgThumb
        val btnPlay: AppCompatButton = view.pBtnPlay
    }

    inner class SeeHistoryButtonViewHolder(view: View): RecyclerView.ViewHolder(view){
        val btnSeeHistory: AppCompatButton = view.btnSeeHistory
    }

    inner class LevelHeaderViewHolder(view: View) : RecyclerView.ViewHolder(view){
        val tvLevel: AppCompatTextView = view.tvLevelHeader
    }

    override fun getItemViewType(position: Int): Int {
        val entity = entitiesList[position]
        return when (entity.type()){
            ListEntityEnum.Video -> when (entity::class.java) {
                StandardVideoExercise::class.java -> STANDARD_VIDEO
                PersonalizedVideoExercise::class.java -> PERSONALIZED_VIDEO
                else -> STANDARD_VIDEO
            }
            ListEntityEnum.Header -> LEVEL_HEADER
            ListEntityEnum.Button -> SEE_HISTORY_BUTTON
        }


        /*
        return if (newVideos && position == entitiesList.count()) {
            SEE_HISTORY_BUTTON
        } else if (!newVideos && getHeaderPositions().contains(position)) {
            LEVEL_HEADER
        } else when (entitiesList[position]::class.java) {
            StandardVideoExercise::class.java -> STANDARD_VIDEO
            PersonalizedVideoExercise::class.java -> PERSONALIZED_VIDEO
            else -> STANDARD_VIDEO
        }
        */
        /*else {
            var counter = 0
            for (level in levelSections) {
                counter++
                for (i in 0 until level.second.count()) {
                    if (counter == position) {
                        val video = level.second[i]
                        return when (video::class.java) {
                            StandardVideoExercise::class.java -> STANDARD_VIDEO
                            PersonalizedVideoExercise::class.java -> PERSONALIZED_VIDEO
                            else -> STANDARD_VIDEO
                        }
                    }
                    counter++
                }
            }
        }*/

        //return LEVEL_HEADER
    }

    /*
    override fun getItemCount(): Int {
        var items = entitiesList.count()
        if (newVideos){
            if (PersonalizedTrainingManager.getTrainingLevel() > 1) {
                items++
            }
        } else {
            items += level-1
        }
        return items
    }*/

    override fun getItemCount(): Int {
        return entitiesList.count()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        return when(viewType){
            STANDARD_VIDEO -> StandardVideoExerciseViewHolder(LayoutInflater.from(parent.context).inflate(R.layout.cell_standard_exercise_video, parent, false))
            PERSONALIZED_VIDEO -> PersonalizedVideoExerciseViewHolder(LayoutInflater.from(parent.context).inflate(R.layout.cell_personalized_exercise_video, parent, false))
            LEVEL_HEADER -> LevelHeaderViewHolder(LayoutInflater.from(parent.context).inflate(R.layout.cell_level_header, parent, false))
            SEE_HISTORY_BUTTON -> SeeHistoryButtonViewHolder(LayoutInflater.from(parent.context).inflate(R.layout.cell_see_history_button, parent, false))
            else -> return object: RecyclerView.ViewHolder(View(parent.context)){} // is it right to do like this?
        }
    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        val entity = entitiesList[position]
        if (holder is StandardVideoExerciseViewHolder) {
            val video = (entity as StandardVideoExercise)
            holder.tvTitle.text = video.title
            holder.btnPlay.setOnClickListener {
                if (Utils.isConnectedToInternet()){
                    context.startActivity<VideoPlayer>("uri" to video.link)
                } else {
                    Toast.makeText(context, R.string.internet_connection_required, Toast.LENGTH_LONG).show()
                }
            }
            holder.btnInfo.setOnClickListener {
                AlertDialog.Builder(context)
                        .setMessage(video.description)
                        .setPositiveButton(R.string.got_it){ dialog, _ ->
                            dialog.dismiss()
                        }.show()
                        .customized()
            }
            Picasso.get().load(video.thumb).into(holder.imgThumb)
        }
        if(holder is PersonalizedVideoExerciseViewHolder){
            val video = (entitiesList[position] as PersonalizedVideoExercise)
            holder.tvTitle.text = video.title
            holder.btnPlay.setOnClickListener {
                if (Utils.isConnectedToInternet()){
                    context.startActivity<VideoPlayer>("uri" to video.link)
                } else {
                    Toast.makeText(context, R.string.internet_connection_required, Toast.LENGTH_LONG).show()
                }
            }
            Picasso.get().load(video.thumb).into(holder.imgThumb)
        }
        if(holder is LevelHeaderViewHolder){
            holder.tvLevel.text = context.resources.getString(R.string.level, (entity as HeaderEntity).level)
        }
        if(holder is SeeHistoryButtonViewHolder){
            holder.btnSeeHistory.setOnClickListener {
                context.startActivity<ExercisesHistoryActivity>()
            }
        }
    }

    /*
    fun createSectionsPerLevel(){
        for (lev in level-1 downTo 1){
            val levelVideosList = entitiesList.filter {
                it.level == lev
            }
            levelSections.add(Pair(lev, levelVideosList))
        }
    }*/

    private fun getHeaderPositions() : List<Int> {
        val positions = mutableListOf<Int>()
        for (i in 0 until level-1){
            var pos = i
            if (i > 0){
                pos += levelSections[i].second.count()
            }
            positions.add(pos)
        }
        return positions
    }
}