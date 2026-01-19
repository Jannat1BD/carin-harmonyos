package com.lifesensegroup.carin.manager

import android.util.Log
import com.lifesensegroup.carin.enumeration.*
import com.lifesensegroup.carin.model.VideoExercise
import com.lifesensegroup.carin.model.Appl
import org.json.JSONArray
import org.json.JSONObject

object TrainingManager {

    private const val MAX_WEEKS_NUMBER = 8
    private var cachedStandardVideoInfo: Map<String, VideoInfo> = emptyMap()
    private var cachedPersonalisedVideoInfo: Map<String, VideoInfo> = emptyMap()

    data class VideoInfo(
        val code: String,
        val title: String,
        val description: String,
        val descriptionSlow: String? = null,
        val descriptionFast: String? = null,
        val descriptionGeneral: String? = null
    )

    fun getTrainingWeek(): Int {
        // TODO: Implement proper week calculation
        // For testing different weeks, change this value:
        return 1 // Start with week 1
    }

    fun getVideoExercises(getOption: VideosGettingOption): List<VideoExercise> {
        Log.d("TrainingManager", "getVideoExercises() called with option: $getOption")

        val currentWeek = getTrainingWeek()
        val weeks = when (getOption) {
            VideosGettingOption.All -> (1..currentWeek).toList()
            VideosGettingOption.Current -> listOf(currentWeek)
            VideosGettingOption.Past -> (1 until currentWeek).toList()
        }

        Log.d("TrainingManager", "Current week: $currentWeek, Weeks to load: $weeks")

        try {
            // Load video info from JSON if not cached
            if (cachedStandardVideoInfo.isEmpty()) {
                cachedStandardVideoInfo = loadStandardVideoInfoFromJson()
                Log.d("TrainingManager", "Loaded ${cachedStandardVideoInfo.size} standard video entries")
            }

            if (cachedPersonalisedVideoInfo.isEmpty()) {
                cachedPersonalisedVideoInfo = loadPersonalisedVideoInfoFromJson()
                Log.d("TrainingManager", "Loaded ${cachedPersonalisedVideoInfo.size} personalised video entries")
            }

            return getVideoExercisesForWeeks(weeks)

        } catch (e: Exception) {
            Log.e("TrainingManager", "❌ Error loading exercises: ${e.message}", e)
            return createTestExercises()
        }
    }

    private fun getVideoExercisesForWeeks(weeks: List<Int>): List<VideoExercise> {
        val videos = mutableListOf<VideoExercise>()

        // Get video codes for each week from WeeklyVideoExercises enum
        for (week in weeks) {
            // Get standard videos for this week
            WeeklyVideoExercises.StandardVideo.values().firstOrNull { it.week == week }?.let { weekVideo ->
                Log.d("TrainingManager", "Week $week - Standard videos: ${weekVideo.videos.joinToString()}")

                for (code in weekVideo.videos) {
                    val videoInfo = cachedStandardVideoInfo[code]
                    if (videoInfo != null) {
                        // Get the correct description based on fiber type
                        val description = getStandardDescription(videoInfo)

                        // Get video path from VideoDownloadManager
                        val videoPath = VideoDownloadManager.instance.getVideoFilename(code)

                        val videoExercise = VideoExercise(
                            code = code,
                            title = videoInfo.title,
                            description = description,
                            videoPath = videoPath ?: "", // Use filename from VideoDownloadManager
                            week = week
                        )
                        videos.add(videoExercise)
                        Log.d("TrainingManager", "  ✓ Added standard: $code - ${videoInfo.title}")
                    } else {
                        Log.w("TrainingManager", "  ⚠️ Standard video info not found for code: $code")
                    }
                }
            }

            // Get personalised videos for this week (if any)
            // Check if user needs personalised videos (you can add logic here)
            val needsPersonalised = shouldShowPersonalisedVideos()
            if (needsPersonalised) {
                val personalisedVideos = getPersonalisedVideosForWeek(week)
                videos.addAll(personalisedVideos)
            }
        }

        Log.d("TrainingManager", "✅ Total exercises loaded: ${videos.size}")
        return videos
    }

    private fun getPersonalisedVideosForWeek(week: Int): List<VideoExercise> {
        val videos = mutableListOf<VideoExercise>()

        // Determine which personalised videos to show based on fiber type
        val fiberType = slowOrFastFibers()

        when (fiberType) {
            "slow" -> {
                WeeklyVideoExercises.PersonalisedVideo.Slow.values()
                    .firstOrNull { it.week == week }?.let { weekVideo ->
                        Log.d("TrainingManager", "Week $week - Personalised Slow videos: ${weekVideo.videos.joinToString()}")

                        for (code in weekVideo.videos) {
                            val videoInfo = cachedPersonalisedVideoInfo[code]
                            if (videoInfo != null) {
                                val videoPath = VideoDownloadManager.instance.getVideoFilename(code)

                                val videoExercise = VideoExercise(
                                    code = code,
                                    title = videoInfo.title,
                                    description = videoInfo.description,
                                    videoPath = videoPath ?: "",
                                    week = week
                                )
                                videos.add(videoExercise)
                                Log.d("TrainingManager", "  ✓ Added personalised slow: $code - ${videoInfo.title}")
                            }
                        }
                    }
            }
            "fast" -> {
                WeeklyVideoExercises.PersonalisedVideo.Fast.values()
                    .firstOrNull { it.week == week }?.let { weekVideo ->
                        Log.d("TrainingManager", "Week $week - Personalised Fast videos: ${weekVideo.videos.joinToString()}")

                        for (code in weekVideo.videos) {
                            val videoInfo = cachedPersonalisedVideoInfo[code]
                            if (videoInfo != null) {
                                val videoPath = VideoDownloadManager.instance.getVideoFilename(code)

                                val videoExercise = VideoExercise(
                                    code = code,
                                    title = videoInfo.title,
                                    description = videoInfo.description,
                                    videoPath = videoPath ?: "",
                                    week = week
                                )
                                videos.add(videoExercise)
                                Log.d("TrainingManager", "  ✓ Added personalised fast: $code - ${videoInfo.title}")
                            }
                        }
                    }
            }
            else -> {
                // For "both" or default, show both slow and fast
                val slowVideos = WeeklyVideoExercises.PersonalisedVideo.Slow.values()
                    .firstOrNull { it.week == week }?.videos?.toList() ?: emptyList()
                val fastVideos = WeeklyVideoExercises.PersonalisedVideo.Fast.values()
                    .firstOrNull { it.week == week }?.videos?.toList() ?: emptyList()
                val allCodes = (slowVideos + fastVideos).distinct()

                Log.d("TrainingManager", "Week $week - Personalised Both videos: ${allCodes.joinToString()}")

                for (code in allCodes) {
                    val videoInfo = cachedPersonalisedVideoInfo[code]
                    if (videoInfo != null) {
                        val videoPath = VideoDownloadManager.instance.getVideoFilename(code)

                        val videoExercise = VideoExercise(
                            code = code,
                            title = videoInfo.title,
                            description = videoInfo.description,
                            videoPath = videoPath ?: "",
                            week = week
                        )
                        videos.add(videoExercise)
                        Log.d("TrainingManager", "  ✓ Added personalised both: $code - ${videoInfo.title}")
                    }
                }
            }
        }

        return videos
    }

    private fun getStandardDescription(videoInfo: VideoInfo): String {
        // Get fiber type to determine which description to use
        val fiberType = slowOrFastFibers()

        return when (fiberType) {
            "slow" -> videoInfo.descriptionSlow ?: videoInfo.description
            "fast" -> videoInfo.descriptionFast ?: videoInfo.description
            else -> videoInfo.descriptionGeneral ?: videoInfo.description
        }
    }

    private fun loadStandardVideoInfoFromJson(): Map<String, VideoInfo> {
        return loadJsonFile("zh-TW_standard_exercises.json")
    }

    private fun loadPersonalisedVideoInfoFromJson(): Map<String, VideoInfo> {
        return loadJsonFile("zh-TW_personalised_exercises.json")
    }

    private fun loadJsonFile(filename: String): Map<String, VideoInfo> {
        val videoInfoMap = mutableMapOf<String, VideoInfo>()

        try {
            Log.d("TrainingManager", "Loading JSON file: $filename")

            val jsonString = Appl.context().assets.open(filename).bufferedReader().use { it.readText() }
            val jsonArray = JSONArray(jsonString)

            for (i in 0 until jsonArray.length()) {
                try {
                    val jsonObject = jsonArray.getJSONObject(i)

                    val code = jsonObject.optString("code", "")
                    val title = jsonObject.optString("title", "")
                    val description = jsonObject.optString("description", "")

                    // For standard exercises, check for different description types
                    val descriptionSlow = if (jsonObject.has("description_slow")) {
                        jsonObject.optString("description_slow", description)
                    } else null

                    val descriptionFast = if (jsonObject.has("description_fast")) {
                        jsonObject.optString("description_fast", description)
                    } else null

                    val descriptionGeneral = if (jsonObject.has("description_general")) {
                        jsonObject.optString("description_general", description)
                    } else null

                    if (code.isNotEmpty() && title.isNotEmpty()) {
                        val videoInfo = VideoInfo(
                            code = code,
                            title = title,
                            description = description,
                            descriptionSlow = descriptionSlow,
                            descriptionFast = descriptionFast,
                            descriptionGeneral = descriptionGeneral
                        )
                        videoInfoMap[code] = videoInfo
                    }
                } catch (e: Exception) {
                    Log.e("TrainingManager", "Error parsing item $i in $filename: ${e.message}")
                }
            }

            Log.d("TrainingManager", "Loaded ${jsonArray.length()} items from $filename")

        } catch (e: Exception) {
            Log.e("TrainingManager", "Cannot load $filename: ${e.message}")
        }

        return videoInfoMap
    }

    private fun shouldShowPersonalisedVideos(): Boolean {
        // TODO: Implement logic to determine if user needs personalised videos
        // For now, return false to show only standard videos
        return false
    }

    fun slowOrFastFibers(): String {
        // For now, return "both" for standard descriptions
        // You can implement logic based on user settings
        return "both"
    }

    private fun createTestExercises(): List<VideoExercise> {
        Log.d("TrainingManager", "Creating test exercises")
        return listOf(
            VideoExercise(
                "1",
                "骨盆底肌群介紹",
                "測試描述 1",
                VideoDownloadManager.instance.getVideoFilename("1") ?: "",
                1
            )
        )
    }
}