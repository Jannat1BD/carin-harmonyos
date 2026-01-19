package com.lifesensegroup.carin.manager

import android.util.Log
import com.lifesensegroup.carin.enumeration.VideosGettingOption
import com.lifesensegroup.carin.model.VideoExercise
import org.json.JSONArray
import java.util.*
import com.lifesensegroup.carin.model.Appl

object TrainingManager {

    private const val MAX_WEEKS_NUMBER = 8

    fun getTrainingWeek(): Int {
        // Always return week 1 for testing
        Log.d("TrainingManager", "getTrainingWeek() returning 1")
        return 1
    }

    fun getVideoExercises(getOption: VideosGettingOption): List<VideoExercise> {
        Log.d("TrainingManager", "getVideoExercises() called with option: $getOption")

        try {
            // Load Chinese exercises
            val exercises = mutableListOf<VideoExercise>()

            // Load standard exercises
            val standardExercises = loadExercisesFromJson("zh-TW_standard_exercises.json", 1)
            exercises.addAll(standardExercises)

            // Load personalised exercises
            val personalisedExercises = loadExercisesFromJson("zh-TW_personalised_exercises.json", 1)
            exercises.addAll(personalisedExercises)

            Log.d("TrainingManager", "✅ Total exercises loaded: ${exercises.size}")
            return exercises

        } catch (e: Exception) {
            Log.e("TrainingManager", "❌ Error loading exercises: ${e.message}", e)

            // Return test data if JSON fails
            return createTestExercises()
        }
    }

    private fun loadExercisesFromJson(filename: String, week: Int): List<VideoExercise> {
        val exercises = mutableListOf<VideoExercise>()

        try {
            Log.d("TrainingManager", "Loading JSON: $filename")

            val jsonString = Appl.context().assets.open(filename).bufferedReader().use { it.readText() }
            val jsonArray = JSONArray(jsonString)

            Log.d("TrainingManager", "Found ${jsonArray.length()} items in $filename")

            for (i in 0 until jsonArray.length()) {
                try {
                    val jsonObject = jsonArray.getJSONObject(i)

                    val code = jsonObject.optString("code", "")
                    val title = jsonObject.optString("title", "")
                    val description = jsonObject.optString("description", "")

                    if (code.isNotEmpty() && title.isNotEmpty()) {
                        val exercise = VideoExercise(
                            code = code,
                            title = title,
                            description = description,
                            week = week
                        )
                        exercises.add(exercise)
                        Log.d("TrainingManager", "  ✓ Added: $code - $title")
                    }
                } catch (e: Exception) {
                    Log.e("TrainingManager", "Error parsing item $i: ${e.message}")
                }
            }

        } catch (e: Exception) {
            Log.e("TrainingManager", "❌ Cannot load $filename: ${e.message}")
        }

        return exercises
    }

    fun slowOrFastFibers(): String {
        // Simple implementation - returns "bothActivity" for now
        // You can implement more complex logic based on user profile
        return "bothActivity"
    }
    private fun createTestExercises(): List<VideoExercise> {
        Log.d("TrainingManager", "Creating test exercises")
        return listOf(
            VideoExercise("1", "骨盆底肌群介紹", "測試描述 1", 1),
            VideoExercise("2", "感受骨盆底肌群", "測試描述 2", 1),
            VideoExercise("3", "如何收縮骨盆底", "測試描述 3", 1),
            VideoExercise("1.1", "腹部呼吸", "測試描述 1.1", 1),
            VideoExercise("1.2", "日常生活第一部分", "測試描述 1.2", 1)
        )
    }
}