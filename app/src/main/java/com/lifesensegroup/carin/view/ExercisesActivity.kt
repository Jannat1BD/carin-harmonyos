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
import com.lifesensegroup.carin.manager.VideoDownloadManager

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

    // In ExercisesActivity.kt - Update loadExercises() method
    private fun loadExercises() {
        showLoading(true)

        thread {
            try {
                // Get current training week
                val currentWeek = TrainingManager.getTrainingWeek()
                Log.d("ExercisesActivity", "Loading exercises for Week: $currentWeek")

                // Get exercises for current week
                val exercises = TrainingManager.getVideoExercisesForWeek(currentWeek)
                Log.d("ExercisesActivity", "Loaded ${exercises.size} exercises")

                // Debug: Check each exercise
                exercises.forEach { exercise ->
                    val hasVideo = VideoDownloadManager.instance.hasVideo(exercise.code)
                    Log.d("ExercisesActivity", "Exercise ${exercise.code}: '${
                        exercise.title}' - Video: ${if (hasVideo) "✓" else "✗"}")
                }

                runOnUiThread {
                    showLoading(false)

                    if (exercises.isEmpty()) {
                        Toast.makeText(
                            this@ExercisesActivity,
                            "No exercises found for Week $currentWeek",
                            Toast.LENGTH_LONG
                        ).show()
                    } else {
                        // Show with history button if week > 1
                        val shouldShowHistoryButton = currentWeek > 1
                        setupRecyclerView(currentWeek, exercises, shouldShowHistoryButton)
                    }
                }
            } catch (e: Exception) {
                Log.e("ExercisesActivity", "Error loading exercises: ${e.message}", e)
                runOnUiThread {
                    showLoading(false)
                    Toast.makeText(
                        this@ExercisesActivity,
                        "Error loading exercises",
                        Toast.LENGTH_LONG
                    ).show()
                }
            }
        }
    }
    // Add this test method
    private fun testVideoPlayback(video: VideoExercise) {
        try {
            // Test if video file exists
            val hasVideo = VideoDownloadManager.instance.hasVideo(video.code)
            Log.d("ExercisesActivity", "Test playback for ${video.code}: exists=$hasVideo")

            if (hasVideo) {
                // Try to get the video file
                val filename = VideoDownloadManager.instance.getVideoFilename(video.code)
                Log.d("ExercisesActivity", "Video filename: $filename")

                // Check if file is in assets
                val assetPath = "videos/$filename"
                try {
                    val inputStream = assets.open(assetPath)
                    val size = inputStream.available()
                    inputStream.close()
                    Log.d("ExercisesActivity", "Video file size: $size bytes")
                } catch (e: Exception) {
                    Log.e("ExercisesActivity", "Cannot open video file: ${e.message}")
                }
            }
        } catch (e: Exception) {
            Log.e("ExercisesActivity", "Video test failed: ${e.message}")
        }
    }

    private fun setupRecyclerView(
        week: Int,
        videos: List<VideoExercise>,
        shouldShowHistoryButton: Boolean = false
    ) {
        val entitiesList = mutableListOf<ListEntity>()


        entitiesList.add(HeaderEntity(week = week))


        entitiesList.addAll(videos)

        // Add history button if week > 1 - JUST LIKE OLD CODE
        if (shouldShowHistoryButton) {
            Log.d("ExercisesActivity", "Adding history button (week $week > 1)")
            entitiesList.add(ButtonEntity())
        }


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