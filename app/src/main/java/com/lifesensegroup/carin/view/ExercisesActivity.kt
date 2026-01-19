package com.lifesensegroup.carin.view

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.Button
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.lifesensegroup.carin.R
import com.lifesensegroup.carin.adapter.VideoExercisesAdapter
import com.lifesensegroup.carin.databinding.ActivityExercisesBinding
import com.lifesensegroup.carin.enumeration.VideosGettingOption
import com.lifesensegroup.carin.manager.TrainingManager
import com.lifesensegroup.carin.manager.VideoDownloadManager
import com.lifesensegroup.carin.model.*
import kotlin.concurrent.thread
import java.io.File
import java.io.FileNotFoundException
import java.io.FileOutputStream

class ExercisesActivity : AppCompatActivity() {

    private lateinit var binding: ActivityExercisesBinding
    private lateinit var adapter: VideoExercisesAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityExercisesBinding.inflate(layoutInflater)
        setContentView(binding.root)

        Log.d("ExercisesActivity", "🚀 === ExercisesActivity STARTED ===")

        // Test video files immediately
        testVideoFiles()

        // Test JSON loading
        testJsonLoading()

        initializeUI()
        loadExercises()

        // Run debug
        debugVideoSetup()
    }

    private fun testVideoFiles() {
        thread {
            Log.d("ExercisesActivity", "📁 === TESTING VIDEO FILES ===")

            // Test first 3 videos
            val testCodes = listOf("1", "2", "3", "1.1", "1.2")

            testCodes.forEach { code ->
                val filename = VideoDownloadManager.instance.getVideoFilename(code)
                val exists = VideoDownloadManager.instance.hasVideo(code)

                if (filename != null && exists) {
                    try {
                        val inputStream = assets.open("videos/$filename")
                        val size = inputStream.available()
                        inputStream.close()
                        Log.d("ExercisesActivity", "✅ Video $code: '$filename' ($size bytes)")
                    } catch (e: Exception) {
                        Log.e("ExercisesActivity", "❌ Video $code error: ${e.message}")
                    }
                } else {
                    Log.e("ExercisesActivity", "❌ Video $code not found: filename='$filename', exists=$exists")
                }
            }
        }
    }

    private fun testJsonLoading() {
        thread {
            try {
                Log.d("ExercisesActivity", "📄 === TESTING JSON LOADING ===")

                // Test loading Chinese JSON
                val files = listOf("zh-TW_standard_exercises.json", "zh-TW_personalised_exercises.json")

                files.forEach { filename ->
                    try {
                        val inputStream = assets.open(filename)
                        val size = inputStream.available()
                        val content = inputStream.bufferedReader().readText()
                        inputStream.close()

                        Log.d("ExercisesActivity", "✅ $filename: $size bytes")
                        Log.d("ExercisesActivity", "   First 200 chars: ${content.take(200)}...")
                    } catch (e: Exception) {
                        Log.e("ExercisesActivity", "❌ Cannot load $filename: ${e.message}")
                    }
                }
            } catch (e: Exception) {
                Log.e("ExercisesActivity", "JSON test error: ${e.message}")
            }
        }
    }

    private fun initializeUI() {
        binding.btnClose.setOnClickListener { finish() }
        val currentWeek = TrainingManager.getTrainingWeek()
        binding.tvExercisesTitle.text = getString(R.string.week, currentWeek)
        Log.d("ExercisesActivity", "UI initialized - Week $currentWeek")

        // Add test button if it exists in layout
        val testButton = findViewById<Button?>(R.id.btnTestVideo)
        testButton?.setOnClickListener {
            testSpecificVideo("1")

            // Also try to launch VideoPlayer directly
            val intent = Intent(this, VideoPlayer::class.java)
            intent.putExtra("video_code", "1")
            intent.putExtra("title", "Test Video 1")
            intent.putExtra("exercise", true)
            startActivity(intent)
        }
    }

    private fun loadExercises() {
        showLoading(true)
        Log.d("ExercisesActivity", "🔄 Loading exercises...")

        thread {
            try {
                Log.d("ExercisesActivity", "=== LOADING EXERCISES ===")

                // Get current week
                val currentWeek = TrainingManager.getTrainingWeek()
                Log.d("ExercisesActivity", "Current week: $currentWeek")

                // Get exercises - USE THE ORIGINAL METHOD
                val exercises = TrainingManager.getVideoExercises(VideosGettingOption.Current)
                Log.d("ExercisesActivity", "📊 Loaded ${exercises.size} exercises")

                if (exercises.isEmpty()) {
                    Log.e("ExercisesActivity", "❌ ERROR: No exercises loaded from TrainingManager!")

                    // Create emergency test data
                    val testExercises = createEmergencyTestData()
                    Log.d("ExercisesActivity", "Created ${testExercises.size} test exercises")

                    runOnUiThread {
                        showLoading(false)
                        setupRecyclerView(currentWeek, testExercises, false)
                        Toast.makeText(this@ExercisesActivity,
                            "Using test data (${testExercises.size} items)",
                            Toast.LENGTH_SHORT).show()
                    }
                    return@thread
                }

                // Log each exercise
                exercises.forEachIndexed { index, exercise ->
                    val hasVideo = VideoDownloadManager.instance.hasVideo(exercise.code)
                    Log.d("ExercisesActivity",
                        "   [$index] ${exercise.code}: '${exercise.title}' - Video: ${if (hasVideo) "✅" else "❌"}")
                }

                runOnUiThread {
                    showLoading(false)
                    setupRecyclerView(currentWeek, exercises, false)
                    Log.d("ExercisesActivity", "✅ Exercises loaded successfully")
                }
            } catch (e: Exception) {
                Log.e("ExercisesActivity", "❌ ERROR loading exercises: ${e.message}", e)
                runOnUiThread {
                    showLoading(false)
                    Toast.makeText(this@ExercisesActivity,
                        "Error: ${e.message}",
                        Toast.LENGTH_LONG).show()

                    // Still setup with empty list to test UI
                    setupRecyclerView(1, emptyList(), false)
                }
            }
        }
    }

    private fun createEmergencyTestData(): List<VideoExercise> {
        return listOf(
            VideoExercise("1", "骨盆底肌群介紹", "測試描述 1", 1),
            VideoExercise("2", "感受骨盆底肌群", "測試描述 2", 1),
            VideoExercise("3", "如何收縮骨盆底", "測試描述 3", 1),
            VideoExercise("1.1", "腹部呼吸", "測試描述 1.1", 1),
            VideoExercise("1.2", "日常生活第一部分", "測試描述 1.2", 1)
        )
    }

    private fun setupRecyclerView(
        week: Int,
        videos: List<VideoExercise>,
        shouldShowHistoryButton: Boolean = false
    ) {
        Log.d("ExercisesActivity", "🔧 Setting up RecyclerView with ${videos.size} videos")

        val entitiesList = mutableListOf<ListEntity>()

        // Add header
        entitiesList.add(HeaderEntity(week = week))
        Log.d("ExercisesActivity", "Added header for week $week")

        // Add videos
        entitiesList.addAll(videos)
        Log.d("ExercisesActivity", "Added ${videos.size} videos")

        if (shouldShowHistoryButton) {
            entitiesList.add(ButtonEntity())
            Log.d("ExercisesActivity", "Added history button")
        }

        Log.d("ExercisesActivity", "Total entities: ${entitiesList.size}")

        // Log what we're passing to adapter
        entitiesList.forEachIndexed { index, entity ->
            when (entity) {
                is HeaderEntity -> Log.d("ExercisesActivity", "  [$index] Header - Week ${entity.week}")
                is VideoExercise -> Log.d("ExercisesActivity", "  [$index] Video - '${entity.code}': ${entity.title}")
                is ButtonEntity -> Log.d("ExercisesActivity", "  [$index] History Button")
            }
        }

        // Create adapter
        adapter = VideoExercisesAdapter(
            isHistory = false,
            context = this,
            entitiesList = entitiesList
        )
        Log.d("ExercisesActivity", "Adapter created")

        // Setup RecyclerView
        binding.rvVideos.layoutManager = LinearLayoutManager(this)
        binding.rvVideos.adapter = adapter
        Log.d("ExercisesActivity", "✅ RecyclerView setup complete - Adapter set")

        // Force redraw
        binding.rvVideos.invalidate()
        binding.rvVideos.requestLayout()
    }

    private fun showLoading(show: Boolean) {
        binding.progressCircle.visibility = if (show) View.VISIBLE else View.GONE
        Log.d("ExercisesActivity", "Loading ${if (show) "shown" else "hidden"}")
    }

    private fun debugVideoSetup() {
        Log.d("ExercisesDebug", "=== DEBUGGING VIDEO SETUP ===")

        // 1. Check TrainingManager
        Log.d("ExercisesDebug", "TrainingManager.getTrainingWeek(): ${TrainingManager.getTrainingWeek()}")

        // 2. Load exercises
        val exercises = TrainingManager.getVideoExercises(VideosGettingOption.Current)
        Log.d("ExercisesDebug", "Loaded ${exercises.size} exercises")

        // 3. Check each exercise
        exercises.forEachIndexed { index, exercise ->
            Log.d("ExercisesDebug", "Exercise $index:")
            Log.d("ExercisesDebug", "  Code: '${exercise.code}'")
            Log.d("ExercisesDebug", "  Title: '${exercise.title}'")
            Log.d("ExercisesDebug", "  Week: ${exercise.week}")

            // Check if video exists
            val hasVideo = VideoDownloadManager.instance.hasVideo(exercise.code)
            val filename = VideoDownloadManager.instance.getVideoFilename(exercise.code)
            Log.d("ExercisesDebug", "  Has video: $hasVideo")
            Log.d("ExercisesDebug", "  Filename: $filename")

            if (!hasVideo) {
                Log.e("ExercisesDebug", "  ❌ VIDEO NOT FOUND!")
            }
        }

        // 4. Test with a simple video code
        testSpecificVideo("1")
        testSpecificVideo("1.1")
    }

    private fun testSpecificVideo(videoCode: String) {
        Log.d("ExercisesDebug", "=== TESTING VIDEO CODE: '$videoCode' ===")

        val hasVideo = VideoDownloadManager.instance.hasVideo(videoCode)
        val filename = VideoDownloadManager.instance.getVideoFilename(videoCode)

        Log.d("ExercisesDebug", "hasVideo('$videoCode'): $hasVideo")
        Log.d("ExercisesDebug", "getVideoFilename('$videoCode'): $filename")

        if (filename != null) {
            try {
                // Try to open the file
                val inputStream = assets.open("videos/$filename")
                val size = inputStream.available()
                inputStream.close()
                Log.d("ExercisesDebug", "✅ File exists, size: $size bytes")

                // Check if file is playable
                val cacheDir = File(cacheDir, "videos")
                if (!cacheDir.exists()) cacheDir.mkdirs()
                val cacheFile = File(cacheDir, filename)

                val assetStream = assets.open("videos/$filename")
                val fileStream = FileOutputStream(cacheFile)
                assetStream.copyTo(fileStream)
                assetStream.close()
                fileStream.close()

                Log.d("ExercisesDebug", "✅ Copied to cache: ${cacheFile.absolutePath}")

            } catch (e: FileNotFoundException) {
                Log.e("ExercisesDebug", "❌ File not found: videos/$filename")

                // List what's in videos folder
                try {
                    val files = assets.list("videos")
                    Log.e("ExercisesDebug", "Files in assets/videos/: ${files?.joinToString(", ")}")
                } catch (e2: Exception) {
                    Log.e("ExercisesDebug", "Cannot list assets/videos: ${e2.message}")
                }

            } catch (e: Exception) {
                Log.e("ExercisesDebug", "❌ Error: ${e.message}")
            }
        }
    }
}