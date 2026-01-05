package com.lifesensegroup.carin.manager

import android.util.Log
import com.lifesensegroup.carin.R
import com.lifesensegroup.carin.enumeration.*
import com.lifesensegroup.carin.model.Cycle
import com.lifesensegroup.carin.model.VideoExercise
import com.lifesensegroup.carin.model.WeeklyVideoCodes
import com.lifesensegroup.carin.util.Utils
import org.json.JSONArray
import org.json.JSONException
import org.json.JSONObject
import java.util.*
import com.lifesensegroup.carin.model.Appl
object TrainingManager {

    private const val MAX_WEEKS_NUMBER = 8
    private const val TAG = "TrainingManager"

    fun getTrainingWeek(): Int {
        return try {
            Log.d(TAG, "getTrainingWeek() called")

            // For new users: Check if there's any cycle at all
            val allCycles = DBManager.instance.getAllCycles()

            if (allCycles.isEmpty()) {
                Log.d(TAG, "No cycles found - new user, starting at week 1")
                return 1
            }

            // Find the current active cycle (not finished)
            val activeCycle = DBManager.instance.getLastCycle() ?: run {
                Log.d(TAG, "No active cycle found, using week 1")
                return 1
            }

            Log.d(TAG, "Active cycle found: number=${activeCycle.number}, finished=${activeCycle.isFinished}")

            // Get sensor status
            val sensorName = SettingsManager.instance.get(Setting.StringType.SensorName)
            Log.d(TAG, "Sensor name: '$sensorName' (isBlank: ${sensorName.isBlank()})")

            var week = 1

            if (sensorName.isNotBlank()) {
                // Sensor is connected
                if (activeCycle.isFinished) {
                    // Current cycle is finished, move to next week
                    val currentWeek = activeCycle.number?.toInt() ?: 0
                    val nextWeek = currentWeek + 1
                    week = nextWeek.coerceAtMost(MAX_WEEKS_NUMBER)
                    Log.d(TAG, "Cycle $currentWeek finished, moving to week $week")
                } else {
                    // Current cycle is still active
                    week = activeCycle.number?.toInt() ?: 1
                    Log.d(TAG, "Cycle $week active, staying at week $week")
                }
            } else {
                // No sensor connected - stay at current cycle week
                week = activeCycle.number?.toInt() ?: 1
                Log.d(TAG, "No sensor connected, using week $week")
            }

            Log.d(TAG, "Final training week: $week")
            week

        } catch (e: Exception) {
            Log.e(TAG, "Error in getTrainingWeek", e)
            1
        }
    }

    /**
     * Get the current active cycle (not finished)
     */
    private fun getActiveCycle(): Cycle? {
        return try {
            // Get all cycles and find the first unfinished one
            val cycles = DBManager.instance.getAllCycles()
            cycles.firstOrNull { !it.isFinished }
        } catch (e: Exception) {
            Log.e(TAG, "Error getting active cycle", e)
            null
        }
    }

    private fun didDetectLeaksFor(cycleNumber: Int): Boolean {
        return try {
            val cycle = DBManager.instance.getCycle(cycleNumber.toLong())
            cycle?.getLeaks()?.isNotEmpty() ?: false
        } catch (e: Exception) {
            Log.e(TAG, "Error checking leaks for cycle $cycleNumber", e)
            false
        }
    }

    private fun calculateTargetFibersFor(cycle: Int): ProfileManager.TargetFibersValues {
        return try {
            var lowActivityDuration: Long = 0
            var mediumHighActivityDuration: Long = 0

            val sensorStr = ProfileManager.instance.get(ProfileInfo.StringType.SensorType)
            Log.d(TAG, "Sensor type for target fibers: $sensorStr")

            if (sensorStr == "PRO") {
                val dbCycle = DBManager.instance.getCycle(cycle.toLong())

                dbCycle?.takeIf { it.isFinished && didDetectLeaksFor(cycle) }?.let { cycle ->
                    for (leak in cycle.getLeaks()) {
                        leak.getDuration()?.let { wetTime ->
                            val isLowActivity = leak.activity?.let { activityCode ->
                                ActivityLevel.isLow(activityCode)
                            } ?: false

                            if (isLowActivity) {
                                lowActivityDuration += wetTime
                            } else {
                                mediumHighActivityDuration += wetTime
                            }
                        }
                    }

                    Log.d(TAG, "Low activity duration: $lowActivityDuration, Medium/High: $mediumHighActivityDuration")

                    return when {
                        mediumHighActivityDuration > lowActivityDuration -> ProfileManager.TargetFibersValues.Fast
                        lowActivityDuration > mediumHighActivityDuration -> ProfileManager.TargetFibersValues.Slow
                        else -> ProfileManager.TargetFibersValues.Both
                    }
                } ?: return calculateTargetFibersFromAnswers()
            } else {
                calculateTargetFibersFromAnswers()
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error calculating target fibers for cycle $cycle", e)
            calculateTargetFibersFromAnswers() // Fallback on error
        }
    }

    private fun calculateTargetFibersFromAnswers(): ProfileManager.TargetFibersValues {
        return try {
            var targetFibers = ProfileManager.TargetFibersValues.Slow
            var slowFibersScore = 0
            var fastFibersScore = 0

            ProfileManager.instance.get(ProfileInfo.HashMapStringBooleanType.UrineLossPeriod)?.let {
                if (it[LeakDuring.Sleeping] == true) {
                    slowFibersScore++
                }
                if (it[LeakDuring.Sneezing] == true) {
                    fastFibersScore++
                }
                if (it[LeakDuring.Exercising] == true) {
                    slowFibersScore++
                    fastFibersScore++
                }
                if (it[LeakDuring.StayingStill] == true) {
                    slowFibersScore++
                }

                Log.d(TAG, "Slow fibers score: $slowFibersScore, Fast fibers score: $fastFibersScore")

                val fibersScoreDifference = Math.abs(slowFibersScore - fastFibersScore)
                targetFibers = when {
                    fibersScoreDifference <= 1 && (slowFibersScore != 0 && fastFibersScore != 0) ->
                        ProfileManager.TargetFibersValues.Both
                    slowFibersScore > fastFibersScore ->
                        ProfileManager.TargetFibersValues.Slow
                    else ->
                        ProfileManager.TargetFibersValues.Fast
                }
            }

            Log.d(TAG, "Target fibers from answers: $targetFibers")
            targetFibers
        } catch (e: Exception) {
            Log.e(TAG, "Error calculating target fibers from answers", e)
            ProfileManager.TargetFibersValues.Slow // Default on error
        }
    }

    fun slowOrFastFibers(): String {
        val fibers = calculateTargetFibersFromAnswers()
        val result = if (fibers == ProfileManager.TargetFibersValues.Slow) "slow" else "fast"
        Log.d(TAG, "slowOrFastFibers(): $result")
        return result
    }

    private fun getWeeksFrom(getOption: VideosGettingOption): List<Int> {
        val trainingWeek = getTrainingWeek()
        Log.d(TAG, "getWeeksFrom($getOption): trainingWeek=$trainingWeek")

        return when (getOption) {
            VideosGettingOption.All -> {
                val weeks = (1..trainingWeek).toList()
                Log.d(TAG, "Getting all weeks: $weeks")
                weeks
            }
            VideosGettingOption.Current -> {
                Log.d(TAG, "Getting current week: $trainingWeek")
                listOf(trainingWeek)
            }
            VideosGettingOption.Past -> {
                if (trainingWeek > 1) {
                    val weeks = (1 until trainingWeek).toList()
                    Log.d(TAG, "Getting past weeks: $weeks")
                    weeks
                } else {
                    Log.d(TAG, "No past weeks available (trainingWeek=$trainingWeek)")
                    emptyList()
                }
            }
        }
    }

    fun getVideoExercises(getOption: VideosGettingOption): List<VideoExercise> {
        Log.d(TAG, "getVideoExercises($getOption) called")

        return try {
            val weeks = getWeeksFrom(getOption)
            Log.d(TAG, "Weeks for $getOption: $weeks")

            if (weeks.isEmpty()) {
                Log.d(TAG, "No weeks to fetch videos for")
                return emptyList()
            }

            val standardVideos = getStandardVideoExercisesFor(weeks)
            val personalisedVideos = getPersonalisedVideoExercisesFor(weeks)

            Log.d(TAG, "Standard videos: ${standardVideos.size}, Personalised videos: ${personalisedVideos.size}")

            val allVideos = standardVideos + personalisedVideos
            Log.d(TAG, "Total videos for $getOption: ${allVideos.size}")

            allVideos
        } catch (e: Exception) {
            Log.e(TAG, "Error getting video exercises for $getOption", e)
            emptyList()
        }
    }

    private fun getStandardVideoExercisesFor(weeks: List<Int>): List<VideoExercise> {
        Log.d(TAG, "getStandardVideoExercisesFor weeks: $weeks")

        if (weeks.isEmpty()) {
            Log.d(TAG, "No weeks provided for standard videos")
            return emptyList()
        }

        return try {
            val weeklyVideoCodes = getStandardWeeklyVideoCodesFor(weeks)
            Log.d(TAG, "Standard weekly video codes count: ${weeklyVideoCodes.size}")

            if (weeklyVideoCodes.isEmpty()) {
                Log.d(TAG, "No standard weekly video codes found")
                return emptyList()
            }

            val jsonContent = loadJsonFile("standard_exercises")
            if (jsonContent.isNullOrEmpty()) {
                Log.e(TAG, "Standard exercises JSON content is empty or null")
                return emptyList()
            }

            val videosArray = JSONArray(jsonContent)
            Log.d(TAG, "Standard exercises JSON array length: ${videosArray.length()}")

            parseVideoExercises(videosArray, weeklyVideoCodes) { videoObject, fibers ->
                getDescriptionKey(videoObject, fibers)
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error getting standard video exercises", e)
            emptyList()
        }
    }

    private fun getPersonalisedVideoExercisesFor(weeks: List<Int>): List<VideoExercise> {
        Log.d(TAG, "getPersonalisedVideoExercisesFor weeks: $weeks")

        if (weeks.isEmpty()) {
            Log.d(TAG, "No weeks provided for personalised videos")
            return emptyList()
        }

        return try {
            val weeklyVideoCodes = getPersonalisedWeeklyVideoCodesFor(weeks)
            Log.d(TAG, "Personalised weekly video codes count: ${weeklyVideoCodes.size}")

            if (weeklyVideoCodes.isEmpty()) {
                Log.d(TAG, "No personalised weekly video codes found")
                return emptyList()
            }

            val jsonContent = loadJsonFile("personalised_exercises") ?: return emptyList()
            val videosArray = JSONArray(jsonContent)
            Log.d(TAG, "Personalised exercises JSON array length: ${videosArray.length()}")

            parseVideoExercises(videosArray, weeklyVideoCodes) { videoObject, _ ->
                "description" // Always use "description" for personalised videos
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error getting personalised video exercises", e)
            emptyList()
        }
    }

    private fun parseVideoExercises(
        videosArray: JSONArray,
        weeklyVideoCodes: List<WeeklyVideoCodes>,
        descriptionKeySelector: (JSONObject, ProfileManager.TargetFibersValues?) -> String
    ): List<VideoExercise> {
        val videos = mutableListOf<VideoExercise>()

        for (weeklyCode in weeklyVideoCodes) {
            for (i in 0 until videosArray.length()) {
                try {
                    val videoObject = videosArray.getJSONObject(i)
                    val videoCode = videoObject.getString("code")

                    if (weeklyCode.codes.contains(videoCode)) {
                        val descriptionKey = descriptionKeySelector(videoObject, weeklyCode.fibers)
                        val videoModel = VideoExercise(
                            code = videoCode,
                            title = videoObject.getString("title"),
                            description = videoObject.getString(descriptionKey),
                            link = videoObject.getString("link"),
                            thumb = videoObject.getString("thumb"),
                            week = weeklyCode.week
                        )
                        videos.add(videoModel)
                        Log.v(TAG, "Added standard video: ${videoCode} for week ${weeklyCode.week}")
                    }
                } catch (e: Exception) {
                    Log.e(TAG, "Error parsing video at index $i", e)
                }
            }
        }

        Log.d(TAG, "Total standard videos parsed: ${videos.size}")
        return videos
    }

    private fun getDescriptionKey(video: JSONObject, targetFibers: ProfileManager.TargetFibersValues?): String {
        if (targetFibers == null) {
            Log.v(TAG, "No target fibers specified, using default description")
            return "description"
        }

        val key = when (targetFibers) {
            ProfileManager.TargetFibersValues.Slow ->
                if (video.has("description_slow")) "description_slow" else "description"
            ProfileManager.TargetFibersValues.Fast ->
                if (video.has("description_fast")) "description_fast" else "description"
            ProfileManager.TargetFibersValues.Both ->
                if (video.has("description_general")) "description_general" else "description"
        }

        Log.v(TAG, "Using description key: $key for target fibers: $targetFibers")
        return key
    }

    private fun getStandardWeeklyVideoCodesFor(weeks: List<Int>): List<WeeklyVideoCodes> {
        val videos = mutableListOf<WeeklyVideoCodes>()

        for (week in weeks) {
            WeeklyVideoExercises.StandardVideo.values()
                .firstOrNull { it.week == week }
                ?.let { standardVideo ->
                    val targetFibers = calculateTargetFibersFor(week - 1)
                    Log.d(TAG, "Week $week standard target fibers: $targetFibers")

                    val weeklyVideoCodes = WeeklyVideoCodes(
                        week = week,
                        codes = standardVideo.videos.toList(),
                        fibers = targetFibers
                    )
                    videos.add(weeklyVideoCodes)
                    Log.d(TAG, "Added standard video codes for week $week: ${standardVideo.videos.size} videos")
                } ?: run {
                Log.w(TAG, "No standard video definition found for week $week")
            }
        }

        Log.d(TAG, "Total standard weekly video codes: ${videos.size}")
        return videos
    }

    private fun getPersonalisedWeeklyVideoCodesFor(weeks: List<Int>): List<WeeklyVideoCodes> {
        val videos = mutableListOf<WeeklyVideoCodes>()

        for (week in weeks) {
            val videoCodes = mutableListOf<String>()
            val targetFibers = calculateTargetFibersFor(week - 1)
            Log.d(TAG, "Week $week personalised target fibers: $targetFibers")

            when (targetFibers) {
                ProfileManager.TargetFibersValues.Slow ->
                    WeeklyVideoExercises.PersonalisedVideo.Slow.values()
                        .firstOrNull { it.week == week }
                        ?.let {
                            videoCodes.addAll(it.videos)
                            Log.d(TAG, "Added ${it.videos.size} slow videos for week $week")
                        }

                ProfileManager.TargetFibersValues.Fast ->
                    WeeklyVideoExercises.PersonalisedVideo.Fast.values()
                        .firstOrNull { it.week == week }
                        ?.let {
                            videoCodes.addAll(it.videos)
                            Log.d(TAG, "Added ${it.videos.size} fast videos for week $week")
                        }

                ProfileManager.TargetFibersValues.Both -> {
                    val slowVideos = WeeklyVideoExercises.PersonalisedVideo.Slow.values()
                        .firstOrNull { it.week == week }
                        ?.videos?.toList() ?: emptyList()

                    val fastVideos = WeeklyVideoExercises.PersonalisedVideo.Fast.values()
                        .firstOrNull { it.week == week }
                        ?.videos?.toList() ?: emptyList()

                    val combinedVideos = (slowVideos + fastVideos).distinct()
                    videoCodes.addAll(combinedVideos)
                    Log.d(TAG, "Added ${combinedVideos.size} combined videos for week $week (slow: ${slowVideos.size}, fast: ${fastVideos.size})")
                }
            }

            if (videoCodes.isNotEmpty()) {
                videos.add(WeeklyVideoCodes(week, videoCodes, null))
                Log.d(TAG, "Added personalised video codes for week $week: ${videoCodes.size} videos")
            } else {
                Log.w(TAG, "No personalised video codes found for week $week")
            }
        }

        Log.d(TAG, "Total personalised weekly video codes: ${videos.size}")
        return videos
    }

    private fun loadJsonFile(fileType: String): String? {
        return try {
            val language = Locale.getDefault().language.lowercase(Locale.getDefault())
            val fileName = when (language) {
                "ja" -> "ja_${fileType}.json"
                "ko" -> "KR_${fileType}.json"
                "it" -> "it_${fileType}.json"
                "nl" -> "nl_${fileType}.json"
                "pl" -> "pl_${fileType}.json"
                "sv" -> "sv_${fileType}.json"
                "zh", "zh-tw" -> "zh-TW_${fileType}.json"
                else -> "en_${fileType}.json"
            }

            Log.d(TAG, "Loading JSON file: $fileName for language: $language")

            val content = Appl.context().assets.open(fileName).bufferedReader(Charsets.UTF_8).use {
                it.readText()
            }

            Log.d(TAG, "Successfully loaded JSON file: $fileName (${content.length} chars)")
            content

        } catch (e: Exception) {
            Log.e(TAG, "Error loading language-specific JSON file", e)

            // Fallback to English if specific language file doesn't exist
            try {
                val fallbackFile = "en_${fileType}.json"
                Log.d(TAG, "Trying fallback file: $fallbackFile")

                val fallbackContent = Appl.context().assets.open(fallbackFile).bufferedReader(Charsets.UTF_8).use {
                    it.readText()
                }

                Log.d(TAG, "Successfully loaded fallback file: $fallbackFile")
                fallbackContent
            } catch (e2: Exception) {
                Log.e(TAG, "Error loading fallback JSON file: en_${fileType}.json", e2)
                null
            }
        }
    }

    /**
     * Helper method to check history button conditions
     */
    fun debugHistoryButtonConditions(): Map<String, Any> {
        val debugInfo = mutableMapOf<String, Any>()

        try {
            val currentWeek = getTrainingWeek()
            debugInfo["currentWeek"] = currentWeek

            val pastVideos = getVideoExercises(VideosGettingOption.Past)
            debugInfo["pastVideosCount"] = pastVideos.size

            val shouldShowHistory = currentWeek > 1 && pastVideos.isNotEmpty()
            debugInfo["shouldShowHistory"] = shouldShowHistory

            val allCycles = DBManager.instance.getAllCycles()
            debugInfo["totalCycles"] = allCycles.size

            val activeCycle = getActiveCycle()
            debugInfo["activeCycleNumber"] = activeCycle?.number ?: "null"
            debugInfo["activeCycleFinished"] = activeCycle?.isFinished ?: "null"

            val sensorName = SettingsManager.instance.get(Setting.StringType.SensorName)
            debugInfo["sensorName"] = sensorName
            debugInfo["sensorNameIsBlank"] = sensorName.isBlank()

            // Log to console
            Log.d(TAG, "=== History Button Debug ===")
            Log.d(TAG, "Current Week: $currentWeek")
            Log.d(TAG, "Past Videos Count: ${pastVideos.size}")
            Log.d(TAG, "Should Show History: $shouldShowHistory")
            Log.d(TAG, "Total Cycles: ${allCycles.size}")
            Log.d(TAG, "Active Cycle: ${activeCycle?.number} (finished: ${activeCycle?.isFinished})")
            Log.d(TAG, "Sensor Name: '$sensorName' (isBlank: ${sensorName.isBlank()})")
            Log.d(TAG, "==========================")

        } catch (e: Exception) {
            Log.e(TAG, "Error in debugHistoryButtonConditions", e)
        }

        return debugInfo
    }
}