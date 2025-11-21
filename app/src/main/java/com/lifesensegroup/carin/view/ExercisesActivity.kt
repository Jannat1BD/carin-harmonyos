package com.lifesensegroup.carin.view

import android.os.Bundle
import android.view.View
import android.widget.ProgressBar
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.lifesensegroup.carin.R
import com.lifesensegroup.carin.adapter.VideoExercisesAdapter
import com.lifesensegroup.carin.databinding.ActivityExercisesBinding
import com.lifesensegroup.carin.manager.ProfileManager
import com.lifesensegroup.carin.model.HeaderEntity
import com.lifesensegroup.carin.model.ListEntity
import com.lifesensegroup.carin.model.VideoExercise
import com.lifesensegroup.carin.enumeration.ProfileInfo
import java.util.*

class ExercisesActivity : AppCompatActivity() {

    private lateinit var binding: ActivityExercisesBinding
    private lateinit var adapter: VideoExercisesAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityExercisesBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Show loading
        binding.progressCircle.visibility = View.VISIBLE

        // Close button
        binding.btnClose.setOnClickListener { finish() }

        // Load exercises based on app language
        val exercisesList = buildVideoListFromJson()

        // Setup RecyclerView
        adapter = VideoExercisesAdapter(isHistory = true, context = this, entitiesList = exercisesList)
        binding.rvVideos.layoutManager = LinearLayoutManager(this)
        binding.rvVideos.adapter = adapter

        // Hide loading
        binding.progressCircle.visibility = View.GONE
    }

    private fun buildVideoListFromJson(): List<ListEntity> {
        val list = mutableListOf<ListEntity>()

        // Add header with current week
        val currentWeek = ProfileManager.instance.get(ProfileInfo.IntType.CURRENT_WEEK)
        list.add(HeaderEntity(week = currentWeek))

        try {
            // Determine app language
            val language = Locale.getDefault().language.lowercase(Locale.getDefault())
            val jsonFileName = when (language) {
                "ja" -> "ja_standard_exercises.json"
                "ko" -> "KR_standard_exercises.json"
                "it" -> "it_standard_exercises.json"
                "nl" -> "nl_standard_exercises.json"
                "pl" -> "pl_standard_exercises.json"
                "sv" -> "sv_standard_exercises.json"
                "zh", "zh-tw" -> "zh-TW_standard_exercises.json"
                else -> "en_standard_exercises1.json"
            }

            // Load JSON from assets
            val jsonString = assets.open(jsonFileName)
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
