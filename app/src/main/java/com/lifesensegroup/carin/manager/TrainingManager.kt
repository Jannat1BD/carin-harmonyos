package com.lifesensegroup.carin.manager

import android.content.Context
import android.content.SharedPreferences
import android.util.Log
import com.lifesensegroup.carin.enumeration.*
import com.lifesensegroup.carin.model.VideoExercise
import com.lifesensegroup.carin.model.Appl
import org.json.JSONArray
import org.json.JSONObject
import java.util.*
import java.util.concurrent.TimeUnit

object TrainingManager {

    private const val MAX_WEEKS_NUMBER = 8
    private const val MIN_HOURS_BETWEEN_WEEKS = 48  // Minimum 48 hours between weeks

    private var cachedStandardVideoInfo: Map<String, VideoInfo> = emptyMap()
    private var cachedPersonalisedVideoInfo: Map<String, VideoInfo> = emptyMap()

    // ============ SHARED PREFERENCES FOR TRACKING ============
    private const val PREFS_NAME = "TrainingManagerPrefs"
    private const val KEY_START_DATE = "training_start_date"
    private const val KEY_CURRENT_WEEK = "current_week"
    private const val KEY_WEEK_UNLOCK_TIMES = "week_unlock_times" // JSON: {"1": timestamp, "2": timestamp, ...}

    data class VideoInfo(
        val code: String,
        val title: String,
        val description: String,
        val descriptionSlow: String? = null,
        val descriptionFast: String? = null,
        val descriptionGeneral: String? = null
    )

    // ============ SIMPLE LOGIC: Each week needs 48 hours from previous week ============
    fun getTrainingWeek(): Int {
        val prefs = Appl.context().getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

        // Check if training has started
        val startDateMillis = prefs.getLong(KEY_START_DATE, 0)

        if (startDateMillis == 0L) {
            // First time using the app
            val now = Calendar.getInstance().timeInMillis
            prefs.edit().apply {
                putLong(KEY_START_DATE, now)
                putInt(KEY_CURRENT_WEEK, 1)
                // Week 1 unlocked immediately
                val unlockTimes = JSONObject().apply {
                    put("1", now)
                }
                putString(KEY_WEEK_UNLOCK_TIMES, unlockTimes.toString())
                apply()
            }
            Log.d("TrainingManager", "🎯 Training started. Week 1 unlocked immediately.")
            return 1
        }

        // Get current stored week
        var currentWeek = prefs.getInt(KEY_CURRENT_WEEK, 1)

        // If already at max week, return it
        if (currentWeek >= MAX_WEEKS_NUMBER) {
            Log.d("TrainingManager", "🏁 Max week ($MAX_WEEKS_NUMBER) reached")
            return MAX_WEEKS_NUMBER
        }

        // Get unlock times
        val unlockTimesJson = prefs.getString(KEY_WEEK_UNLOCK_TIMES, "{}") ?: "{}"
        val unlockTimes = JSONObject(unlockTimesJson)

        val now = Calendar.getInstance().timeInMillis

        // ============ CHECK AND UNLOCK NEXT WEEKS IF 48+ HOURS HAVE PASSED ============
        // Start from current week and check if we can unlock next weeks
        var weekToCheck = currentWeek

        while (weekToCheck < MAX_WEEKS_NUMBER) {
            val nextWeek = weekToCheck + 1

            // Check if next week is already unlocked
            if (unlockTimes.has(nextWeek.toString())) {
                // Already unlocked, move to check next week
                weekToCheck = nextWeek
                continue
            }

            // Check if current week is unlocked (it should be)
            if (!unlockTimes.has(weekToCheck.toString())) {
                Log.e("TrainingManager", "❌ Week $weekToCheck not found in unlock times!")
                break
            }

            // Get when current week was unlocked
            val currentWeekUnlockTime = unlockTimes.getLong(weekToCheck.toString())
            val hoursSinceCurrentWeek = TimeUnit.MILLISECONDS.toHours(now - currentWeekUnlockTime).toInt()

            Log.d("TrainingManager", "⏰ Hours since Week $weekToCheck unlocked: $hoursSinceCurrentWeek/$MIN_HOURS_BETWEEN_WEEKS")

            // Check if 48+ hours have passed since current week was unlocked
            if (hoursSinceCurrentWeek >= MIN_HOURS_BETWEEN_WEEKS) {
                // Unlock next week!
                unlockTimes.put(nextWeek.toString(), now)
                prefs.edit().putString(KEY_WEEK_UNLOCK_TIMES, unlockTimes.toString()).apply()

                Log.d("TrainingManager", "🔓 Week $nextWeek unlocked! (after $hoursSinceCurrentWeek hours)")

                // Update current week to the newly unlocked week
                prefs.edit().putInt(KEY_CURRENT_WEEK, nextWeek).apply()
                currentWeek = nextWeek

                // Continue checking if we can unlock more weeks
                weekToCheck = nextWeek
            } else {
                // Not enough time yet, stop checking
                val hoursRemaining = MIN_HOURS_BETWEEN_WEEKS - hoursSinceCurrentWeek
                Log.d("TrainingManager", "⏳ Need $hoursRemaining more hours for Week $nextWeek")
                break
            }
        }

        Log.d("TrainingManager", "✅ FINAL WEEK: $currentWeek")
        return currentWeek
    }

    // ============ GET TIME UNTIL NEXT WEEK ============
    fun getTimeUntilNextWeek(): String {
        val prefs = Appl.context().getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val currentWeek = prefs.getInt(KEY_CURRENT_WEEK, 1)

        if (currentWeek >= MAX_WEEKS_NUMBER) {
            return "All weeks completed!"
        }

        val unlockTimesJson = prefs.getString(KEY_WEEK_UNLOCK_TIMES, "{}") ?: "{}"
        val unlockTimes = JSONObject(unlockTimesJson)

        if (!unlockTimes.has(currentWeek.toString())) {
            return "Week $currentWeek not found!"
        }

        val currentWeekUnlockTime = unlockTimes.getLong(currentWeek.toString())
        val now = Calendar.getInstance().timeInMillis
        val hoursSince = TimeUnit.MILLISECONDS.toHours(now - currentWeekUnlockTime).toInt()

        if (hoursSince >= MIN_HOURS_BETWEEN_WEEKS) {
            return "Week ${currentWeek + 1} is available!"
        }

        val hoursRemaining = MIN_HOURS_BETWEEN_WEEKS - hoursSince

        return when {
            hoursRemaining >= 48 -> "${hoursRemaining / 24} days"
            hoursRemaining >= 24 -> "1 day ${hoursRemaining % 24} hours"
            else -> "$hoursRemaining hours"
        }
    }

    // ============ CHECK IF SPECIFIC WEEK IS UNLOCKED ============
    fun isWeekUnlocked(week: Int): Boolean {
        if (week < 1 || week > MAX_WEEKS_NUMBER) return false

        val prefs = Appl.context().getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val unlockTimesJson = prefs.getString(KEY_WEEK_UNLOCK_TIMES, "{}") ?: "{}"
        val unlockTimes = JSONObject(unlockTimesJson)

        return unlockTimes.has(week.toString())
    }

    // ============ GET WHEN A WEEK WAS UNLOCKED ============
    fun getWeekUnlockTime(week: Int): Long {
        val prefs = Appl.context().getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val unlockTimesJson = prefs.getString(KEY_WEEK_UNLOCK_TIMES, "{}") ?: "{}"
        val unlockTimes = JSONObject(unlockTimesJson)

        return if (unlockTimes.has(week.toString())) {
            unlockTimes.getLong(week.toString())
        } else {
            0L
        }
    }

    // ============ BACKWARD COMPATIBILITY ============
    fun completeCurrentCycle() {
        // Just progresses to next week if 48 hours have passed
        getTrainingWeek() // This will auto-progress if conditions met
    }

    // ============ FIBER TYPE CALCULATION ============
    private fun calculateTargetFibersFor(week: Int): ProfileManager.TargetFibersValues {
        var lowActivityDuration: Long = 0
        var mediumHighActivityDuration: Long = 0
        val sensorStr = ProfileManager.instance.get(ProfileInfo.StringType.SensorType)

        if (sensorStr == "PRO") {
            DBManager.instance.getCycle(week.toLong())?.takeIf { it.isFinished && didDetectLeaksFor(it.number!!.toInt()) }?.run {
                for (leak in this.getLeaks()) {
                    leak.getDuration()?.let { wetTime ->
                        if (ActivityLevel.isLow(leak.activity!!)) {
                            lowActivityDuration += wetTime
                        } else {
                            mediumHighActivityDuration += wetTime
                        }
                    }
                }
                return when {
                    mediumHighActivityDuration > lowActivityDuration -> ProfileManager.TargetFibersValues.Fast
                    lowActivityDuration > mediumHighActivityDuration -> ProfileManager.TargetFibersValues.Slow
                    else -> ProfileManager.TargetFibersValues.Both
                }
            } ?: run {
                return calculateTargetFibersFromAnswers()
            }
        } else {
            return calculateTargetFibersFromAnswers() // only check the answer from customer
        }
    }

    private fun didDetectLeaksFor(cycle: Int): Boolean {
        return DBManager.instance.getCycle(cycle.toLong())?.getLeaks()?.isNotEmpty() ?: false
    }

    private fun calculateTargetFibersFromAnswers(): ProfileManager.TargetFibersValues {
        // Default to Slow (like old project)
        var targetFibers = ProfileManager.TargetFibersValues.Slow

        ProfileManager.instance.get(ProfileInfo.HashMapStringBooleanType.UrineLossPeriod)?.let { urineLossMap ->
            var slowFibersScore = 0
            var fastFibersScore = 0

            // Calculate scores based on user's answers
            if (urineLossMap[LeakDuring.Sleeping] == true) {
                slowFibersScore += 1
            }
            if (urineLossMap[LeakDuring.Sneezing] == true) {
                fastFibersScore += 1
            }
            if (urineLossMap[LeakDuring.Exercising] == true) {
                slowFibersScore += 1
                fastFibersScore += 1
            }
            if (urineLossMap[LeakDuring.StayingStill] == true) {
                slowFibersScore += 1
            }

            Log.d("TrainingManager", "📊 Fiber scores - Slow: $slowFibersScore, Fast: $fastFibersScore")

            val fibersScoreDifference = Math.abs(slowFibersScore - fastFibersScore)
            targetFibers = if (fibersScoreDifference <= 1 && (slowFibersScore != 0 && fastFibersScore != 0)) {
                ProfileManager.TargetFibersValues.Both
            } else {
                if (slowFibersScore > fastFibersScore) {
                    ProfileManager.TargetFibersValues.Slow
                } else {
                    ProfileManager.TargetFibersValues.Fast
                }
            }
        }

        return targetFibers
    }

    fun slowOrFastFibers(): String {
        val fiberType = calculateTargetFibersFromAnswers()
        return when (fiberType) {
            ProfileManager.TargetFibersValues.Slow -> "slow"
            ProfileManager.TargetFibersValues.Fast -> "fast"
            ProfileManager.TargetFibersValues.Both -> "both"
        }
    }

    // ============ VIDEO EXERCISES LOADING ============
    fun getVideoExercises(getOption: VideosGettingOption): List<VideoExercise> {
        Log.d("TrainingManager", "==========================================")
        Log.d("TrainingManager", "🎬 getVideoExercises() called with option: $getOption")

        // This will check and unlock weeks if 48+ hours have passed
        val currentWeek = getTrainingWeek()
        Log.d("TrainingManager", "🎯 CURRENT WEEK: $currentWeek")

        // Log all unlocked weeks
        for (week in 1..MAX_WEEKS_NUMBER) {
            if (isWeekUnlocked(week)) {
                val unlockTime = getWeekUnlockTime(week)
                val hoursAgo = TimeUnit.MILLISECONDS.toHours(
                    Calendar.getInstance().timeInMillis - unlockTime
                ).toInt()
                Log.d("TrainingManager", "   Week $week: Unlocked $hoursAgo hours ago")
            }
        }

        val weeks = when (getOption) {
            VideosGettingOption.All -> (1..currentWeek).toList()
            VideosGettingOption.Current -> listOf(currentWeek)
            VideosGettingOption.Past -> (1 until currentWeek).toList()
        }

        Log.d("TrainingManager", "📅 Weeks to load: $weeks")

        try {
            // Load video info from JSON if not cached
            if (cachedStandardVideoInfo.isEmpty()) {
                cachedStandardVideoInfo = loadStandardVideoInfoFromJson()
                Log.d("TrainingManager", "📊 Loaded ${cachedStandardVideoInfo.size} standard video entries")
            }

            if (cachedPersonalisedVideoInfo.isEmpty()) {
                cachedPersonalisedVideoInfo = loadPersonalisedVideoInfoFromJson()
                Log.d("TrainingManager", "📊 Loaded ${cachedPersonalisedVideoInfo.size} personalised video entries")
            }

            val videos = getVideoExercisesForWeeks(weeks)

            Log.d("TrainingManager", "✅ FINAL RESULT: Loaded ${videos.size} exercises")
            Log.d("TrainingManager", "📋 VIDEO BREAKDOWN:")
            videos.groupBy { it.week }.forEach { (week, weekVideos) ->
                Log.d("TrainingManager", "   Week $week: ${weekVideos.size} videos")
                weekVideos.forEach { video ->
                    Log.d("TrainingManager", "     ▶️ ${video.code}: ${video.title}")
                }
            }
            Log.d("TrainingManager", "==========================================")

            return videos

        } catch (e: Exception) {
            Log.e("TrainingManager", "❌ Error loading exercises: ${e.message}", e)
            return createTestExercises()
        }
    }

    private fun getVideoExercisesForWeeks(weeks: List<Int>): List<VideoExercise> {
        val videos = mutableListOf<VideoExercise>()

        // Get video codes for each week from WeeklyVideoExercises enum
        for (week in weeks) {
            Log.d("TrainingManager", "🔄 Processing Week $week")

            // Get fiber type for this week
            val fiberTypeForWeek = calculateTargetFibersFor(week)
            Log.d("TrainingManager", "🎯 Fiber type for Week $week: $fiberTypeForWeek")

            // ============ STANDARD VIDEOS ============
            WeeklyVideoExercises.StandardVideo.values().firstOrNull { it.week == week }?.let { weekVideo ->
                Log.d("TrainingManager", "📹 Week $week - Standard video codes: ${weekVideo.videos.joinToString()}")

                var foundCount = 0
                for (code in weekVideo.videos) {
                    val videoInfo = cachedStandardVideoInfo[code]
                    if (videoInfo != null) {
                        // Get the correct description based on fiber type
                        val description = getStandardDescription(videoInfo, fiberTypeForWeek)

                        // Get video filename from VideoDownloadManager
                        val videoFilename = VideoDownloadManager.instance.getVideoFilename(code)

                        if (videoFilename != null) {
                            val videoExercise = VideoExercise(
                                code = code,
                                title = videoInfo.title,
                                description = description,
                                videoPath = videoFilename,
                                week = week
                            )
                            videos.add(videoExercise)
                            foundCount++
                            Log.d("TrainingManager", "  ✅ Added standard: $code - ${videoInfo.title}")
                        } else {
                            Log.w("TrainingManager", "  ⚠️ Video filename not found for code: $code")
                        }
                    } else {
                        Log.w("TrainingManager", "  ⚠️ Video info not found for code: $code")
                    }
                }
                Log.d("TrainingManager", "📊 Week $week standard: Expected ${weekVideo.videos.size}, Found $foundCount")
            } ?: run {
                Log.w("TrainingManager", "⚠️ No standard videos found for week $week")
            }

            // ============ PERSONALISED VIDEOS ============
            val personalisedVideos = getPersonalisedVideosForWeek(week, fiberTypeForWeek)
            if (personalisedVideos.isNotEmpty()) {
                videos.addAll(personalisedVideos)
                Log.d("TrainingManager", "📊 Week $week personalised: Added ${personalisedVideos.size} videos")
            }
        }

        return videos
    }

    private fun getPersonalisedVideosForWeek(week: Int, fiberType: ProfileManager.TargetFibersValues): List<VideoExercise> {
        val videos = mutableListOf<VideoExercise>()

        Log.d("TrainingManager", "🎯 Getting personalised videos for Week $week, Fiber: $fiberType")

        when (fiberType) {
            ProfileManager.TargetFibersValues.Slow -> {
                WeeklyVideoExercises.PersonalisedVideo.Slow.values()
                    .firstOrNull { it.week == week }?.let { weekVideo ->
                        Log.d("TrainingManager", "🐌 Week $week - SLOW personalised videos: ${weekVideo.videos.joinToString()}")

                        var foundCount = 0
                        for (code in weekVideo.videos) {
                            val videoInfo = cachedPersonalisedVideoInfo[code]
                            if (videoInfo != null) {
                                val videoFilename = VideoDownloadManager.instance.getVideoFilename(code)

                                if (videoFilename != null) {
                                    val videoExercise = VideoExercise(
                                        code = code,
                                        title = videoInfo.title,
                                        description = videoInfo.description,
                                        videoPath = videoFilename,
                                        week = week
                                    )
                                    videos.add(videoExercise)
                                    foundCount++
                                    Log.d("TrainingManager", "  ✅ Added SLOW personalised: $code - ${videoInfo.title}")
                                }
                            }
                        }
                        Log.d("TrainingManager", "📊 Week $week SLOW: Expected ${weekVideo.videos.size}, Found $foundCount")
                    } ?: run {
                    Log.d("TrainingManager", "ℹ️ No SLOW personalised videos for week $week")
                }
            }
            ProfileManager.TargetFibersValues.Fast -> {
                WeeklyVideoExercises.PersonalisedVideo.Fast.values()
                    .firstOrNull { it.week == week }?.let { weekVideo ->
                        Log.d("TrainingManager", "⚡ Week $week - FAST personalised videos: ${weekVideo.videos.joinToString()}")

                        var foundCount = 0
                        for (code in weekVideo.videos) {
                            val videoInfo = cachedPersonalisedVideoInfo[code]
                            if (videoInfo != null) {
                                val videoFilename = VideoDownloadManager.instance.getVideoFilename(code)

                                if (videoFilename != null) {
                                    val videoExercise = VideoExercise(
                                        code = code,
                                        title = videoInfo.title,
                                        description = videoInfo.description,
                                        videoPath = videoFilename,
                                        week = week
                                    )
                                    videos.add(videoExercise)
                                    foundCount++
                                    Log.d("TrainingManager", "  ✅ Added FAST personalised: $code - ${videoInfo.title}")
                                }
                            }
                        }
                        Log.d("TrainingManager", "📊 Week $week FAST: Expected ${weekVideo.videos.size}, Found $foundCount")
                    } ?: run {
                    Log.d("TrainingManager", "ℹ️ No FAST personalised videos for week $week")
                }
            }
            ProfileManager.TargetFibersValues.Both -> {
                Log.d("TrainingManager", "🔄 Week $week - BOTH personalised videos (SLOW + FAST)")

                // Get SLOW videos
                WeeklyVideoExercises.PersonalisedVideo.Slow.values()
                    .firstOrNull { it.week == week }?.let { slowWeekVideo ->
                        var slowFound = 0
                        for (code in slowWeekVideo.videos) {
                            val videoInfo = cachedPersonalisedVideoInfo[code]
                            if (videoInfo != null) {
                                val videoFilename = VideoDownloadManager.instance.getVideoFilename(code)

                                if (videoFilename != null) {
                                    val videoExercise = VideoExercise(
                                        code = code,
                                        title = videoInfo.title,
                                        description = videoInfo.description,
                                        videoPath = videoFilename,
                                        week = week
                                    )
                                    videos.add(videoExercise)
                                    slowFound++
                                    Log.d("TrainingManager", "  ✅ Added BOTH (from SLOW): $code - ${videoInfo.title}")
                                }
                            }
                        }
                        Log.d("TrainingManager", "📊 Week $week BOTH-SLOW: Expected ${slowWeekVideo.videos.size}, Found $slowFound")
                    }

                // Get FAST videos
                WeeklyVideoExercises.PersonalisedVideo.Fast.values()
                    .firstOrNull { it.week == week }?.let { fastWeekVideo ->
                        var fastFound = 0
                        for (code in fastWeekVideo.videos) {
                            // Check if already added from SLOW
                            if (!videos.any { it.code == code }) {
                                val videoInfo = cachedPersonalisedVideoInfo[code]
                                if (videoInfo != null) {
                                    val videoFilename = VideoDownloadManager.instance.getVideoFilename(code)

                                    if (videoFilename != null) {
                                        val videoExercise = VideoExercise(
                                            code = code,
                                            title = videoInfo.title,
                                            description = videoInfo.description,
                                            videoPath = videoFilename,
                                            week = week
                                        )
                                        videos.add(videoExercise)
                                        fastFound++
                                        Log.d("TrainingManager", "  ✅ Added BOTH (from FAST): $code - ${videoInfo.title}")
                                    }
                                }
                            }
                        }
                        Log.d("TrainingManager", "📊 Week $week BOTH-FAST: Expected ${fastWeekVideo.videos.size}, Found $fastFound")
                    }
            }
        }

        return videos
    }

    private fun getStandardDescription(videoInfo: VideoInfo, fiberType: ProfileManager.TargetFibersValues): String {
        val description = when (fiberType) {
            ProfileManager.TargetFibersValues.Slow -> videoInfo.descriptionSlow ?: videoInfo.description
            ProfileManager.TargetFibersValues.Fast -> videoInfo.descriptionFast ?: videoInfo.description
            ProfileManager.TargetFibersValues.Both -> videoInfo.descriptionGeneral ?: videoInfo.description
        }
        Log.d("TrainingManager", "📝 Using ${fiberType.name} description for video ${videoInfo.code}")
        return description
    }

    private fun loadStandardVideoInfoFromJson(): Map<String, VideoInfo> {
        return loadJsonFile("zh-TW_standard_exercises.json", true)
    }

    private fun loadPersonalisedVideoInfoFromJson(): Map<String, VideoInfo> {
        return loadJsonFile("zh-TW_personalised_exercises.json", false)
    }

    private fun loadJsonFile(filename: String, isStandard: Boolean): Map<String, VideoInfo> {
        val videoInfoMap = mutableMapOf<String, VideoInfo>()

        try {
            Log.d("TrainingManager", "📄 Loading JSON file: $filename")

            val jsonString = Appl.context().assets.open(filename).bufferedReader().use { it.readText() }
            val jsonArray = JSONArray(jsonString)

            for (i in 0 until jsonArray.length()) {
                try {
                    val jsonObject = jsonArray.getJSONObject(i)

                    val code = jsonObject.optString("code", "")
                    val title = jsonObject.optString("title", "")
                    val description = jsonObject.optString("description", "")

                    if (code.isNotEmpty() && title.isNotEmpty()) {
                        val videoInfo = if (isStandard) {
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

                            VideoInfo(
                                code = code,
                                title = title,
                                description = description,
                                descriptionSlow = descriptionSlow,
                                descriptionFast = descriptionFast,
                                descriptionGeneral = descriptionGeneral
                            )
                        } else {
                            // For personalised exercises, just basic info
                            VideoInfo(
                                code = code,
                                title = title,
                                description = description
                            )
                        }
                        videoInfoMap[code] = videoInfo
                    }
                } catch (e: Exception) {
                    Log.e("TrainingManager", "Error parsing item $i in $filename: ${e.message}")
                }
            }

            Log.d("TrainingManager", "✅ Loaded ${jsonArray.length()} items from $filename")

        } catch (e: Exception) {
            Log.e("TrainingManager", "❌ Cannot load $filename: ${e.message}")
        }

        return videoInfoMap
    }

    private fun createTestExercises(): List<VideoExercise> {
        Log.d("TrainingManager", "Creating test exercises")
        return listOf(
            VideoExercise(
                "1",
                "骨盆底肌群介紹",
                "測試描述 1",
                VideoDownloadManager.instance.getVideoFilename("1") ?: "test.mp4",
                1
            )
        )
    }

    // ============ TESTING & DEBUGGING METHODS ============

    /**
     * Reset training progress (for testing)
     */
    fun resetTrainingProgress() {
        val prefs = Appl.context().getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs.edit().clear().apply()
        Log.d("TrainingManager", "🔄 Training progress reset")
    }

    /**
     * Manually set week (for testing)
     */
    fun setTestingWeek(week: Int) {
        val prefs = Appl.context().getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val now = Calendar.getInstance().timeInMillis

        // Create unlock times for all weeks up to specified week
        val unlockTimes = JSONObject()
        for (w in 1..week) {
            unlockTimes.put(w.toString(), now - TimeUnit.HOURS.toMillis(100)) // Set all to unlocked long ago
        }

        prefs.edit().apply {
            putInt(KEY_CURRENT_WEEK, week)
            putString(KEY_WEEK_UNLOCK_TIMES, unlockTimes.toString())
            apply()
        }
        Log.d("TrainingManager", "⚠️ TEST MODE: Week manually set to $week (all previous weeks unlocked)")
    }

    /**
     * Simulate time passing for testing
     */
    fun simulateTimePassing(hours: Int) {
        val prefs = Appl.context().getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val unlockTimesJson = prefs.getString(KEY_WEEK_UNLOCK_TIMES, "{}") ?: "{}"
        val unlockTimes = JSONObject(unlockTimesJson)

        // Move ALL unlock times back by X hours
        val keys = unlockTimes.keys()
        val newUnlockTimes = JSONObject()

        while (keys.hasNext()) {
            val week = keys.next()
            val unlockTime = unlockTimes.getLong(week)
            newUnlockTimes.put(week, unlockTime - TimeUnit.HOURS.toMillis(hours.toLong()))
        }

        prefs.edit().putString(KEY_WEEK_UNLOCK_TIMES, newUnlockTimes.toString()).apply()

        Log.d("TrainingManager", "⏰ Simulated $hours hours passing")
    }

    /**
     * Get debug information
     */
    fun getDebugInfo(): String {
        val prefs = Appl.context().getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val startDateMillis = prefs.getLong(KEY_START_DATE, 0)
        val currentWeek = prefs.getInt(KEY_CURRENT_WEEK, 1)
        val unlockTimesJson = prefs.getString(KEY_WEEK_UNLOCK_TIMES, "{}") ?: "{}"
        val unlockTimes = JSONObject(unlockTimesJson)

        val info = StringBuilder()
        info.append("=== TRAINING MANAGER DEBUG ===\n")
        info.append("Start Date: ${if (startDateMillis == 0L) "Not started" else Date(startDateMillis)}\n")
        info.append("Current Week: $currentWeek\n")
        info.append("Minimum hours between weeks: $MIN_HOURS_BETWEEN_WEEKS\n\n")

        info.append("WEEK STATUS:\n")
        for (week in 1..MAX_WEEKS_NUMBER) {
            if (unlockTimes.has(week.toString())) {
                val unlockTime = unlockTimes.getLong(week.toString())
                val hoursSince = TimeUnit.MILLISECONDS.toHours(
                    Calendar.getInstance().timeInMillis - unlockTime
                ).toInt()

                info.append("Week $week: ✅ UNLOCKED ($hoursSince hours ago)\n")
            } else {
                info.append("Week $week: ❌ LOCKED\n")
            }
        }

        // Time until next week
        if (currentWeek < MAX_WEEKS_NUMBER) {
            info.append("\n")
            info.append("Time until Week ${currentWeek + 1}: ${getTimeUntilNextWeek()}\n")
        }

        return info.toString()
    }
}