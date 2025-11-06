


package com.lifesensegroup.carin.view

import android.os.Bundle
import android.view.View
import android.widget.ProgressBar
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.lifesensegroup.carin.R
import com.lifesensegroup.carin.adapter.VideoExercisesAdapter
import com.lifesensegroup.carin.enumeration.ProfileInfo
import com.lifesensegroup.carin.enumeration.WeeklyVideoExercises
import com.lifesensegroup.carin.manager.ProfileManager
import com.lifesensegroup.carin.model.HeaderEntity
import com.lifesensegroup.carin.model.ListEntity
import com.lifesensegroup.carin.model.VideoExercise

class ExercisesActivity : AppCompatActivity() {

    private lateinit var recyclerView: RecyclerView
    private lateinit var progressCircle: ProgressBar
    private lateinit var adapter: VideoExercisesAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_exercises)

        recyclerView = findViewById(R.id.rvVideos)
        progressCircle = findViewById(R.id.progressCircle)

        // Build dynamic list of videos
        val items = buildVideoList()

        // Setup RecyclerView
        adapter = VideoExercisesAdapter(isHistory = true, context = this, entitiesList = items)
        recyclerView.layoutManager = LinearLayoutManager(this)
        recyclerView.adapter = adapter

        progressCircle.visibility = View.GONE

        // Close button
        findViewById<View>(R.id.btnClose).setOnClickListener { finish() }
    }

    private fun buildVideoList(): List<ListEntity> {
        val list = mutableListOf<ListEntity>()

        // Get current week from ProfileManager
        val currentWeek = ProfileManager.instance.get(ProfileInfo.IntType.CURRENT_WEEK)

        // Add week header
        list.add(HeaderEntity(week = currentWeek))

        // Map of standard videos with real info
        val videoMap = mapOf(
            "1" to VideoExercise("EX1", "Introduction to your pelvic floor", "Do this exercise slowly.", "https://player.vimeo.com/external/148888205.hd.mp4?s=69cb11bca9cf203454826ef5e84aa8ff15e96b65&profile_id=119", "", 1),
            "2" to VideoExercise("EX2", "Pelvic Floor Exercise 2", "Focus on contraction.", "https://example.com/video2.mp4", "", 1),
            "3" to VideoExercise("EX3", "Pelvic Floor Exercise 3", "Hold for 5 seconds.", "https://example.com/video3.mp4", "", 1),
            "4" to VideoExercise("EX4", "Pelvic Floor Exercise 4", "Repeat 10 times.", "https://example.com/video4.mp4", "", 2),
            "5" to VideoExercise("EX5", "Pelvic Floor Exercise 5", "Do slowly and steadily.", "https://example.com/video5.mp4", "", 2),
            "6" to VideoExercise("EX6", "Pelvic Floor Exercise 6", "Focus on proper posture.", "https://example.com/video6.mp4", "", 2),
            "7" to VideoExercise("EX7", "Pelvic Floor Exercise 7", "Contract and relax.", "https://example.com/video7.mp4", "", 2)
            // Add more videos for other weeks if needed
        )

        // Load standard videos for current week
        val standardVideos = WeeklyVideoExercises.StandardVideo.values()
            .find { it.week == currentWeek }?.videos ?: emptyArray()

        // Get target fibers type from ProfileManager as String
        val fiberTypeString = ProfileManager.instance.get(ProfileInfo.StringType.TargetFibers)

        // Map string to TargetFibersValues enum
        val fiberType = when(fiberTypeString) {
            "Slow" -> ProfileManager.TargetFibersValues.Slow
            "Fast" -> ProfileManager.TargetFibersValues.Fast
            "Both" -> ProfileManager.TargetFibersValues.Both
            else -> ProfileManager.TargetFibersValues.Both // default
        }

        // Load personalized videos based on fiber type
        val personalizedVideos = when (fiberType) {
            ProfileManager.TargetFibersValues.Slow -> WeeklyVideoExercises.PersonalisedVideo.Slow.values()
                .find { it.week == currentWeek }?.videos ?: emptyArray()
            ProfileManager.TargetFibersValues.Fast -> WeeklyVideoExercises.PersonalisedVideo.Fast.values()
                .find { it.week == currentWeek }?.videos ?: emptyArray()
            ProfileManager.TargetFibersValues.Both -> {
                val slow = WeeklyVideoExercises.PersonalisedVideo.Slow.values()
                    .find { it.week == currentWeek }?.videos ?: emptyArray()
                val fast = WeeklyVideoExercises.PersonalisedVideo.Fast.values()
                    .find { it.week == currentWeek }?.videos ?: emptyArray()
                slow + fast
            }
        }

        // Merge all video codes
        val allVideos = standardVideos + personalizedVideos

        // Add actual VideoExercise objects to list
        allVideos.forEach { code ->
            videoMap[code]?.let { list.add(it) }
        }

        return list
    }
}

