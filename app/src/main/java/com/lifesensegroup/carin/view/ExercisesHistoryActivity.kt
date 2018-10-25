package com.lifesensegroup.carin.view

import android.os.Bundle
import android.support.v7.app.AppCompatActivity
import android.support.v7.widget.LinearLayoutManager
import android.view.View
import com.lifesensegroup.carin.R
import com.lifesensegroup.carin.adapter.VideoExercisesAdapter
import com.lifesensegroup.carin.manager.PersonalizedTrainingManager
import com.lifesensegroup.carin.model.VideoExercise
import com.lifesensegroup.carin.util.ListEntity
import com.lifesensegroup.carin.util.HeaderEntity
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
        calculateExercises {
            populateVideosLists()
        }
    }

    private fun calculateExercises(didFinish: () -> Unit){
        showLoading(true)
        doAsync {
            PersonalizedTrainingManager.calculateVideoExercises(false)
            uiThread {
                showLoading(false)
                didFinish()
            }
        }
    }

    private fun populateVideosLists(){
        val videosList = mutableListOf<VideoExercise>()
        videosList.addAll(PersonalizedTrainingManager.getStandardVideoExercises(false))
        videosList.addAll(PersonalizedTrainingManager.getPersonalizedVideoExercises(false))
        videosList.sortBy {
            it.level
        }
        rvVideos.layoutManager = LinearLayoutManager(this, LinearLayoutManager.VERTICAL, false)
        rvVideos.adapter = VideoExercisesAdapter(this, createEntitiesList(videosList))
    }

    private fun showLoading(show: Boolean) {
        progressCircle.visibility = if (show) View.VISIBLE else View.GONE
    }

    private fun createEntitiesList(videosList: List<VideoExercise>) : List<ListEntity> {
        val list = mutableListOf<ListEntity>()
        for (lev in PersonalizedTrainingManager.getTrainingLevel()-1 downTo 1){
            list.add(HeaderEntity(lev))
            for (video in videosList.filter { it.level == lev }){
                list.add(video)
            }
        }
        return list
    }
}