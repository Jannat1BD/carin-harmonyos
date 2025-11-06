package com.lifesensegroup.carin.view

import android.os.Bundle
import android.view.View
import android.widget.ProgressBar
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.lifesensegroup.carin.R
import com.lifesensegroup.carin.adapter.VideoExercisesAdapter
import com.lifesensegroup.carin.manager.ProfileManager
import com.lifesensegroup.carin.model.HeaderEntity
import com.lifesensegroup.carin.model.ListEntity
import com.lifesensegroup.carin.model.VideoExercise
import com.lifesensegroup.carin.enumeration.ProfileInfo

class ExercisesActivity : AppCompatActivity() {

    private lateinit var recyclerView: RecyclerView
    private lateinit var progressCircle: ProgressBar
    private lateinit var adapter: VideoExercisesAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_exercises)

        recyclerView = findViewById(R.id.rvVideos)
        progressCircle = findViewById(R.id.progressCircle)

        progressCircle.visibility = View.VISIBLE

        // Close button
        findViewById<View>(R.id.btnClose).setOnClickListener { finish() }

        // Load exercises from JSON
        val items = buildVideoListFromJson()

        // Setup RecyclerView
        adapter = VideoExercisesAdapter(isHistory = true, context = this, entitiesList = items)
        recyclerView.layoutManager = LinearLayoutManager(this)
        recyclerView.adapter = adapter

        progressCircle.visibility = View.GONE
    }

    private fun buildVideoListFromJson(): List<ListEntity> {
        val list = mutableListOf<ListEntity>()

        // Get current week from ProfileManager
        val currentWeek = ProfileManager.instance.get(ProfileInfo.IntType.CURRENT_WEEK)
        list.add(HeaderEntity(week = currentWeek))

        try {
            // Load JSON from assets
            val jsonString = assets.open("en_personalised_exercises.json")
                .bufferedReader()
                .use { it.readText() }

            val gson = Gson()
            val typeToken = object : TypeToken<List<VideoExercise>>() {}.type
            val exercises: List<VideoExercise> = gson.fromJson(jsonString, typeToken)

            // Add exercises to list
            list.addAll(exercises)

        } catch (e: Exception) {
            e.printStackTrace()
            Toast.makeText(this, "Failed to load exercises", Toast.LENGTH_LONG).show()
        }

        return list
    }
}
