package com.lifesensegroup.carin.view

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import android.view.View
import androidx.recyclerview.widget.RecyclerView
import com.lifesensegroup.carin.R
import com.lifesensegroup.carin.adapter.VideoExercisesAdapter
import com.lifesensegroup.carin.manager.TrainingManager
import com.lifesensegroup.carin.model.VideoExercise
import com.lifesensegroup.carin.model.ListEntity
import com.lifesensegroup.carin.model.HeaderEntity
import kotlinx.android.synthetic.main.activity_exercises_history.*
import org.jetbrains.anko.doAsync
import org.jetbrains.anko.uiThread

class ExercisesHistoryActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_exercises_history)

        btnBack.setOnClickListener {
            finish()
        }
        populateVideosLists()
    }

    private fun populateVideosLists(){
        showLoading(true)
        doAsync {
            val entitiesList = createEntitiesList(TrainingManager.getVideoExercises(false))
            uiThread {
                showLoading(false)
                rvVideos.layoutManager = LinearLayoutManager(this@ExercisesHistoryActivity, RecyclerView.VERTICAL, false)
                rvVideos.adapter = VideoExercisesAdapter(this@ExercisesHistoryActivity, entitiesList)
            }
        }
    }

    private fun showLoading(show: Boolean) {
        progressCircle.visibility = if (show) View.VISIBLE else View.GONE
    }

    private fun createEntitiesList(videosList: List<VideoExercise>) : List<ListEntity> {
        val list = mutableListOf<ListEntity>()
        for (lev in TrainingManager.getTrainingWeek()-1 downTo 1){
            videosList.filter { it.week == lev }.takeIf { it.isNotEmpty() }?.run {
                list.add(HeaderEntity(lev))
                for (video in this){
                    list.add(video)
                }
            }
        }
        return list
    }
}