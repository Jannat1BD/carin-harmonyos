package com.lifesensegroup.carin.view

import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.lifesensegroup.carin.R
import com.lifesensegroup.carin.adapter.VideoExercisesAdapter
import com.lifesensegroup.carin.databinding.ActivityExercisesBinding
import com.lifesensegroup.carin.enumeration.VideosGettingOption
import com.lifesensegroup.carin.manager.TrainingManager
import com.lifesensegroup.carin.model.ButtonEntity
import com.lifesensegroup.carin.model.HeaderEntity
import com.lifesensegroup.carin.model.ListEntity
import com.lifesensegroup.carin.model.VideoExercise
import kotlin.concurrent.thread

class ExercisesActivity : AppCompatActivity() {

    private lateinit var binding: ActivityExercisesBinding
    private lateinit var adapter: VideoExercisesAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityExercisesBinding.inflate(layoutInflater)
        setContentView(binding.root)

        Log.d("ExercisesActivity", "=== Starting ExercisesActivity ===")

        initializeUI()
        loadExercises()
    }

    private fun initializeUI() {
        binding.btnClose.setOnClickListener { finish() }

        // Set title initially
        val currentWeek = TrainingManager.getTrainingWeek()
        binding.tvExercisesTitle.text = getString(R.string.week, currentWeek)
    }

    private fun loadExercises() {
        showLoading(true)

        thread {
            try {
                // Get current training week (this is already capped at MAX_WEEKS_NUMBER)
                val currentWeek = TrainingManager.getTrainingWeek()
                Log.d("ExercisesActivity", "Training Week: $currentWeek")

                // Get exercises for current week ONLY
                // This follows the old logic - only show current week videos
                val exercises = TrainingManager.getVideoExercises(VideosGettingOption.Current)
                Log.d("ExercisesActivity", "Loaded ${exercises.size} exercises for week $currentWeek")

                // Check if we should show history button
                // OLD LOGIC: Show history button if currentWeek > 1
                val shouldShowHistoryButton = currentWeek > 1
                Log.d("ExercisesActivity", "Should show history button (week > 1): $shouldShowHistoryButton")

                runOnUiThread {
                    showLoading(false)

                    if (exercises.isEmpty()) {
                        // This should not happen if JSON files are correct
                        Toast.makeText(
                            this@ExercisesActivity,
                            "No exercises found for week $currentWeek",
                            Toast.LENGTH_LONG
                        ).show()
                        Log.e("ExercisesActivity", "ERROR: No exercises loaded for week $currentWeek")

                        // Still setup recycler view with empty list
                        setupRecyclerView(currentWeek, exercises, shouldShowHistoryButton)
                    } else {
                        setupRecyclerView(currentWeek, exercises, shouldShowHistoryButton)
                    }
                }
            } catch (e: Exception) {
                Log.e("ExercisesActivity", "ERROR loading exercises: ${e.message}", e)
                e.printStackTrace()

                runOnUiThread {
                    showLoading(false)
                    Toast.makeText(
                        this@ExercisesActivity,
                        "Error loading exercises: ${e.message}",
                        Toast.LENGTH_LONG
                    ).show()
                }
            }
        }
    }

    private fun setupRecyclerView(
        week: Int,
        videos: List<VideoExercise>,
        shouldShowHistoryButton: Boolean = false
    ) {
        val entitiesList = mutableListOf<ListEntity>()

        // Add header - JUST LIKE OLD CODE
        entitiesList.add(HeaderEntity(week = week))

        // Add videos - JUST LIKE OLD CODE
        entitiesList.addAll(videos)

        // Add history button if week > 1 - JUST LIKE OLD CODE
        if (shouldShowHistoryButton) {
            Log.d("ExercisesActivity", "Adding history button (week $week > 1)")
            entitiesList.add(ButtonEntity())
        }

        // Create adapter - JUST LIKE OLD CODE
        adapter = VideoExercisesAdapter(
            isHistory = false,
            context = this,
            entitiesList = entitiesList
        )

        binding.rvVideos.layoutManager = LinearLayoutManager(this)
        binding.rvVideos.adapter = adapter

        // Update title - JUST LIKE OLD CODE
        binding.tvExercisesTitle.text = getString(R.string.week, week)

        Log.d("ExercisesActivity", "Displaying ${videos.size} videos for week $week")
        Log.d("ExercisesActivity", "Entities list has ${entitiesList.size} items")
        Log.d("ExercisesActivity", "History button included: $shouldShowHistoryButton")
    }

    private fun showLoading(show: Boolean) {
        binding.progressCircle.visibility = if (show) View.VISIBLE else View.GONE
    }
}