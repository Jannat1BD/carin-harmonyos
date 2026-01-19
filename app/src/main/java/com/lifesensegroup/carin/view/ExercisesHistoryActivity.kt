package com.lifesensegroup.carin.view

import android.view.View
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.lifesensegroup.carin.R
import com.lifesensegroup.carin.adapter.VideoExercisesAdapter
import com.lifesensegroup.carin.enumeration.VideosGettingOption
import com.lifesensegroup.carin.manager.TrainingManager
import com.lifesensegroup.carin.model.VideoExercise
import com.lifesensegroup.carin.model.ListEntity
import com.lifesensegroup.carin.model.HeaderEntity
import com.lifesensegroup.carin.databinding.ActivityExercisesHistoryBinding
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.GlobalScope
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class ExercisesHistoryActivity : AppCompatActivity() {

    private lateinit var binding: ActivityExercisesHistoryBinding
    private var videos = listOf<VideoExercise>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityExercisesHistoryBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.btnBack.setOnClickListener {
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

    private fun populateVideosLists() {
        showLoading(true)
        GlobalScope.launch(Dispatchers.IO) {
            val entitiesList = createEntitiesListFrom(videos)
            withContext(Dispatchers.Main) {
                showLoading(false)
                binding.rvVideos.layoutManager =
                    LinearLayoutManager(this@ExercisesHistoryActivity, RecyclerView.VERTICAL, false)
                binding.rvVideos.adapter =
                    VideoExercisesAdapter(true, this@ExercisesHistoryActivity, entitiesList)
            }
        }
    }

    private fun showLoading(show: Boolean) {
        binding.progressCircle.visibility = if (show) View.VISIBLE else View.GONE
    }

    private fun createEntitiesListFrom(videosList: List<VideoExercise>): List<ListEntity> {
        val list = mutableListOf<ListEntity>()
        for (week in TrainingManager.getTrainingWeek() - 1 downTo 1) {
            videosList.filter { it.week == week }.takeIf { it.isNotEmpty() }?.run {
                list.add(HeaderEntity(week))
                for (video in this) {
                    list.add(video)
                }
            }
        }
        return list
    }
}