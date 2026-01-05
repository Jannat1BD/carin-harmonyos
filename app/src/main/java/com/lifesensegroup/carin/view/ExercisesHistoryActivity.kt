package com.lifesensegroup.carin.view

import android.os.Bundle
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.lifesensegroup.carin.R
import com.lifesensegroup.carin.adapter.VideoExercisesAdapter
import com.lifesensegroup.carin.databinding.ActivityExercisesHistoryBinding
import com.lifesensegroup.carin.enumeration.VideosGettingOption
import com.lifesensegroup.carin.manager.TrainingManager
import com.lifesensegroup.carin.model.HeaderEntity
import com.lifesensegroup.carin.model.ListEntity
import com.lifesensegroup.carin.model.VideoExercise
import kotlinx.coroutines.Dispatchers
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

        calculateExercises()
    }

    private fun calculateExercises() {
        showLoading(true)
        lifecycleScope.launch {
            try {
                // Load videos on background thread
                videos = withContext(Dispatchers.IO) {
                    TrainingManager.getVideoExercises(VideosGettingOption.Past)
                }
                populateVideosLists()
            } catch (e: Exception) {
                e.printStackTrace()
                // Handle error appropriately
                showLoading(false)
            }
        }
    }

    private fun populateVideosLists() {
        showLoading(true)
        lifecycleScope.launch {
            try {
                val entitiesList = withContext(Dispatchers.Default) {
                    createEntitiesListFrom(videos)
                }

                withContext(Dispatchers.Main) {
                    showLoading(false)
                    setupRecyclerView(entitiesList)
                }
            } catch (e: Exception) {
                e.printStackTrace()
                showLoading(false)
            }
        }
    }

    private fun setupRecyclerView(entitiesList: List<ListEntity>) {
        binding.rvVideos.layoutManager = LinearLayoutManager(
            this@ExercisesHistoryActivity,
            RecyclerView.VERTICAL,
            false
        )
        binding.rvVideos.adapter = VideoExercisesAdapter(
            true,
            this@ExercisesHistoryActivity,
            entitiesList
        )

        // Show empty state if no videos
        if (entitiesList.isEmpty()) {
            showEmptyState()
        }
    }

    private fun showEmptyState() {
        // You can add an empty state view here if needed
        // For example: binding.emptyState.visibility = View.VISIBLE
    }

    private fun showLoading(show: Boolean) {
        binding.progressCircle.visibility = if (show) View.VISIBLE else View.GONE
    }

    private fun createEntitiesListFrom(videosList: List<VideoExercise>): List<ListEntity> {
        val list = mutableListOf<ListEntity>()

        // Get current training week
        val currentWeek = TrainingManager.getTrainingWeek()

        // Show previous weeks in descending order (currentWeek-1 down to 1)
        for (weekNumber in currentWeek - 1 downTo 1) {
            val weekVideos = videosList.filter { it.week == weekNumber }

            if (weekVideos.isNotEmpty()) {
                // Add week header
                list.add(HeaderEntity(weekNumber))

                // Add all videos for this week
                list.addAll(weekVideos)
            }
        }

        return list
    }
}