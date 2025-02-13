package com.lifesensegroup.carin.view

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import android.view.View
import androidx.recyclerview.widget.RecyclerView
import com.lifesensegroup.carin.R
import com.lifesensegroup.carin.adapter.VideoExercisesAdapter
import com.lifesensegroup.carin.enumeration.VideosGettingOption
import com.lifesensegroup.carin.manager.TrainingManager
import com.lifesensegroup.carin.model.VideoExercise
import com.lifesensegroup.carin.model.ListEntity
import com.lifesensegroup.carin.model.HeaderEntity
import kotlinx.android.synthetic.main.activity_exercises_history.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.GlobalScope
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class ExercisesHistoryActivity : AppCompatActivity() {

    private var videos = listOf<VideoExercise>()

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

    private fun calculateExercises(didFinish: () -> Unit) {
        showLoading(true)
        GlobalScope.launch(Dispatchers.IO) {
            videos = TrainingManager.getVideoExercises(VideosGettingOption.Past)
            withContext(Dispatchers.Main) {
                showLoading(false)
                didFinish()
            }
        }
    }

    private fun populateVideosLists(){
        showLoading(true)
        GlobalScope.launch(Dispatchers.IO) {
            val entitiesList = createEntitiesListFrom(videos)
            withContext(Dispatchers.Main) {
                showLoading(false)
                rvVideos.layoutManager = LinearLayoutManager(this@ExercisesHistoryActivity, RecyclerView.VERTICAL, false)
                rvVideos.adapter = VideoExercisesAdapter(true,this@ExercisesHistoryActivity, entitiesList)
            }
        }
    }

    private fun showLoading(show: Boolean) {
        progressCircle.visibility = if (show) View.VISIBLE else View.GONE
    }

    private fun createEntitiesListFrom(videosList: List<VideoExercise>) : List<ListEntity> {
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
