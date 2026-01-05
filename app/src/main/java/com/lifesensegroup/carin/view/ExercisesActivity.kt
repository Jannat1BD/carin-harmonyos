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
import com.lifesensegroup.carin.manager.DBManager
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

        // REMOVED: DBManager.instance.createTestDataForExercises()
        // User will now start fresh with week 1

        initializeUI()
        loadExercises()
    }

    private fun initializeUI() {
        binding.btnClose.setOnClickListener { finish() }
    }

    private fun loadExercises() {
        showLoading(true)

        thread {
            try {
                // Debug: Check cycles in database
                val cycles = DBManager.instance.getCycles()
                Log.d("ExercisesActivity", "Found ${cycles.size} cycles in database")
                cycles.forEach { cycle ->
                    Log.d("ExercisesActivity", "Cycle ${cycle.number}: finished=${cycle.isFinished}, start=${cycle.startDate}")
                }

                // Get training week
                val currentWeek = TrainingManager.getTrainingWeek()
                Log.d("ExercisesActivity", "Training Week calculated: $currentWeek")

                // Get exercises
                val exercises = TrainingManager.getVideoExercises(VideosGettingOption.Current)
                Log.d("ExercisesActivity", "Loaded ${exercises.size} exercises for week $currentWeek")

                exercises.forEach { exercise ->
                    Log.d("ExercisesActivity", "Exercise: ${exercise.code} - ${exercise.title}")
                }

                // Check for past videos (for history button)
                val pastVideos = TrainingManager.getVideoExercises(VideosGettingOption.Past)
                Log.d("ExercisesActivity", "Past videos count: ${pastVideos.size}")

                // History button should ONLY show when week > 1
                val shouldShowHistoryButton = currentWeek > 1 && pastVideos.isNotEmpty()
                Log.d("ExercisesActivity", "Should show history button: $shouldShowHistoryButton")
                Log.d("ExercisesActivity", "Week $currentWeek > 1 = ${currentWeek > 1}")

                runOnUiThread {
                    showLoading(false)

                    if (exercises.isEmpty()) {
                        Toast.makeText(
                            this@ExercisesActivity,
                            "No exercises found for week $currentWeek. Check JSON files.",
                            Toast.LENGTH_LONG
                        ).show()
                        Log.e("ExercisesActivity", "ERROR: No exercises loaded!")
                    } else {
                        Toast.makeText(
                            this@ExercisesActivity,
                            "Week $currentWeek: ${exercises.size} exercises loaded",
                            Toast.LENGTH_SHORT
                        ).show()
                    }

                    setupRecyclerView(currentWeek, exercises, shouldShowHistoryButton)
                }
            } catch (e: Exception) {
                Log.e("ExercisesActivity", "ERROR loading exercises: ${e.message}", e)
                e.printStackTrace()

                runOnUiThread {
                    showLoading(false)
                    Toast.makeText(
                        this@ExercisesActivity,
                        "Error: ${e.message}",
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

        // Add header
        entitiesList.add(HeaderEntity(week = week))

        // Add videos
        entitiesList.addAll(videos)

        // Add history button ONLY if week > 1
        if (shouldShowHistoryButton) {
            Log.d("ExercisesActivity", "Adding history button (Week $week > 1)")
            entitiesList.add(ButtonEntity())
        } else {
            Log.d("ExercisesActivity", "No history button (Week $week)")
        }

        adapter = VideoExercisesAdapter(
            isHistory = false,
            context = this,
            entitiesList = entitiesList
        )

        binding.rvVideos.layoutManager = LinearLayoutManager(this)
        binding.rvVideos.adapter = adapter

        // Update title
        binding.tvExercisesTitle.text = getString(R.string.week, week)

        Log.d("ExercisesActivity", "Displaying ${videos.size} videos for week $week")
    }

    private fun showLoading(show: Boolean) {
        binding.progressCircle.visibility = if (show) View.VISIBLE else View.GONE
    }
}