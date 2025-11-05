package com.lifesensegroup.carin.view

import android.os.Bundle
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import android.widget.ProgressBar
import com.lifesensegroup.carin.R
import com.lifesensegroup.carin.adapter.VideoExercisesAdapter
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

        // Build your list of videos grouped by weeks
        val items = mutableListOf<ListEntity>()

        // Week 1
        items.add(HeaderEntity(week = 1))
        items.add(VideoExercise("EX1", "Pelvic Floor Exercise 1", "Desc 1", "https://example.com/video1.mp4", "", 1))
        items.add(VideoExercise("EX2", "Pelvic Floor Exercise 2", "Desc 2", "https://example.com/video2.mp4", "", 1))
        items.add(VideoExercise("EX3", "Pelvic Floor Exercise 3", "Desc 3", "https://example.com/video3.mp4", "", 1))

        // Week 2
        items.add(HeaderEntity(week = 2))
        items.add(VideoExercise("EX4", "Pelvic Floor Exercise 4", "Desc 4", "https://example.com/video4.mp4", "", 2))
        items.add(VideoExercise("EX5", "Pelvic Floor Exercise 5", "Desc 5", "https://example.com/video5.mp4", "", 2))
        items.add(VideoExercise("EX6", "Pelvic Floor Exercise 6", "Desc 6", "https://example.com/video6.mp4", "", 2))
        items.add(VideoExercise("EX7", "Pelvic Floor Exercise 7", "Desc 7", "https://example.com/video7.mp4", "", 2))

        // Optional: add "See History" button at the end
        // items.add(ButtonEntity()) // if your adapter supports it

        // Setup RecyclerView
        adapter = VideoExercisesAdapter(isHistory = true, context = this, entitiesList = items)
        recyclerView.layoutManager = LinearLayoutManager(this)
        recyclerView.adapter = adapter

        // Hide progress circle
        progressCircle.visibility = View.GONE

        // Close button
        findViewById<View>(R.id.btnClose).setOnClickListener { finish() }
    }
}
