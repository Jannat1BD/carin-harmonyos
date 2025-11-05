package com.lifesensegroup.carin.view

import android.os.Bundle
import android.view.View
import android.webkit.WebViewClient
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.lifesensegroup.carin.adapter.VideoExercisesAdapter
import com.lifesensegroup.carin.databinding.ActivityExercisesBinding
import com.lifesensegroup.carin.model.HeaderEntity
import com.lifesensegroup.carin.model.ListEntity
import com.lifesensegroup.carin.model.VideoExercise

class ExercisesActivity : AppCompatActivity() {

    private lateinit var binding: ActivityExercisesBinding
    private val items = mutableListOf<ListEntity>()
    private lateinit var adapter: VideoExercisesAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityExercisesBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Close button
        binding.btnClose.setOnClickListener { finish() }

        // WebView setup
        binding.webView.webViewClient = WebViewClient()
        binding.webView.settings.javaScriptEnabled = true
        binding.webView.loadUrl("https://www.carinwear.com/video-tutorials")

        // Load sample exercises
        loadSampleExercises()

        // RecyclerView setup
        adapter = VideoExercisesAdapter(isHistory = false, context = this, entitiesList = items)
        binding.rvVideos.layoutManager = LinearLayoutManager(this)
        binding.rvVideos.adapter = adapter

        // Hide progress
        binding.progressCircle.visibility = View.GONE
    }

    private fun loadSampleExercises() {
        // Week header
        items.add(HeaderEntity(week = 1))

        // Sample video exercises
        items.add(
            VideoExercise(
                code = "EX1",
                title = "Pelvic Floor Exercise 1",
                description = "Do this exercise slowly.",
                link = "https://example.com/video1.mp4",
                thumb = "", // optional thumbnail
                week = 1
            )
        )
        items.add(
            VideoExercise(
                code = "EX2",
                title = "Pelvic Floor Exercise 2",
                description = "Focus on contraction.",
                link = "https://example.com/video2.mp4",
                thumb = "",
                week = 1
            )
        )
    }
}
