package com.lifesensegroup.carin.manager

import com.lifesensegroup.carin.R
import com.lifesensegroup.carin.enumeration.*
import com.lifesensegroup.carin.model.*
import com.lifesensegroup.carin.util.Utils
import org.json.JSONArray
import org.json.JSONException
import org.json.JSONObject
import java.util.*

object TrainingManager {

    private const val MAX_WEEKS_NUMBER = 8

    fun getTrainingWeek(): Int {
        var week = 1

        // Get last finished cycle from ObjectBox via DBManager
        val lastFinishedCycle = DBManager.instance.getLastFinishedCycle()

        lastFinishedCycle?.let { cycle ->
            // Check if sensor is unlocked (sensor name is not blank)
            val sensorName = SettingsManager.instance.get(Setting.StringType.SensorName)
            if (sensorName.isNotBlank()) {
                // Convert Long? to Int safely
                val cycleNumber = cycle.number?.toInt() ?: 0
                week = cycleNumber + 1
            }
        }

        return week.coerceAtMost(MAX_WEEKS_NUMBER)
    }

    private fun didDetectLeaksFor(cycleNumber: Int): Boolean {
        // Get cycle from DBManager and check for leaks
        val cycle = DBManager.instance.getCycle(cycleNumber.toLong())
        return cycle?.getLeaks()?.isNotEmpty() ?: false
    }

    private fun calculateTargetFibersFor(cycle: Int): ProfileManager.TargetFibersValues {
        var lowActivityDuration: Long = 0
        var mediumHighActivityDuration: Long = 0

        val sensorStr = ProfileManager.instance.get(ProfileInfo.StringType.SensorType)

        if (sensorStr == "PRO") {
            // Get cycle from DBManager
            val dbCycle = DBManager.instance.getCycle(cycle.toLong())

            dbCycle?.takeIf { it.isFinished && didDetectLeaksFor(cycle) }?.run {
                for (leak in this.getLeaks()) {
                    leak.getDuration()?.let { wetTime ->
                        // Check if activity level is low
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
                return when {
                    mediumHighActivityDuration > lowActivityDuration -> ProfileManager.TargetFibersValues.Fast
                    lowActivityDuration > mediumHighActivityDuration -> ProfileManager.TargetFibersValues.Slow
                    else -> ProfileManager.TargetFibersValues.Both
                }
            } ?: run {
                return calculateTargetFibersFromAnswers()
            }
        } else {
            return calculateTargetFibersFromAnswers()
        }
    }

    private fun calculateTargetFibersFromAnswers(): ProfileManager.TargetFibersValues {
        var targetFibers = ProfileManager.TargetFibersValues.Slow
        var slowFibersScore = 0
        var fastFibersScore = 0

        ProfileManager.instance.get(ProfileInfo.HashMapStringBooleanType.UrineLossPeriod)?.let {
            if (it[LeakDuring.Sleeping] == true) {
                slowFibersScore += 1
            }
            if (it[LeakDuring.Sneezing] == true) {
                fastFibersScore += 1
            }
            if (it[LeakDuring.Exercising] == true) {
                slowFibersScore += 1
                fastFibersScore += 1
            }
            if (it[LeakDuring.StayingStill] == true) {
                slowFibersScore += 1
            }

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
        return if (calculateTargetFibersFromAnswers() == ProfileManager.TargetFibersValues.Slow) "slow" else "fast"
    }

    private fun getWeeksFrom(getOption: VideosGettingOption): List<Int> {
        val trainingWeek = getTrainingWeek()
        return when (getOption) {
            VideosGettingOption.All -> Utils.intListFrom(1, trainingWeek)
            VideosGettingOption.Current -> listOf(trainingWeek)
            VideosGettingOption.Past -> Utils.intListFrom(1, trainingWeek - 1)
        }
    }

    fun getVideoExercises(getOption: VideosGettingOption): List<VideoExercise> {
        val weeks = getWeeksFrom(getOption)
        val list = getStandardVideoExercisesFor(weeks).toMutableList()
        list.addAll(getPersonalisedVideoExercisesFor(weeks))
        return list
    }

    private fun getStandardVideoExercisesFor(weeks: List<Int>): List<VideoExercise> {
        fun getDescriptionKey(video: JSONObject, targetFibersValues: ProfileManager.TargetFibersValues): String {
            return when (targetFibersValues) {
                ProfileManager.TargetFibersValues.Slow -> {
                    if (video.has("description_slow")) "description_slow" else "description"
                }
                ProfileManager.TargetFibersValues.Fast -> {
                    if (video.has("description_fast")) "description_fast" else "description"
                }
                ProfileManager.TargetFibersValues.Both -> {
                    if (video.has("description_general")) "description_general" else "description"
                }
            }
        }

        val videos = mutableListOf<VideoExercise>()
        val weeklyVideoCodes = getStandardWeeklyVideoCodesFor(weeks)

        // Load JSON based on language
        val language = Locale.getDefault().language.lowercase(Locale.getDefault())
        val jsonFileName = when (language) {
            "ja" -> "ja_standard_exercises.json"
            "ko" -> "KR_standard_exercises.json"
            "it" -> "it_standard_exercises.json"
            "nl" -> "nl_standard_exercises.json"
            "pl" -> "pl_standard_exercises.json"
            "sv" -> "sv_standard_exercises.json"
            "zh", "zh-tw" -> "zh-TW_standard_exercises.json"
            else -> "en_standard_exercises.json"
        }

        val videosString = try {
            Appl.context().assets.open(jsonFileName).bufferedReader(Charsets.UTF_8).use {
                it.readText()
            }
        } catch (e: Exception) {
            e.printStackTrace()
            return emptyList()
        }

        val videosArray: JSONArray = try {
            JSONArray(videosString)
        } catch (e: JSONException) {
            e.printStackTrace()
            return emptyList()
        }

        for (weeklyVideoCodesSingle in weeklyVideoCodes) {
            for (i in 0 until videosArray.length()) {
                val videoObject = videosArray.getJSONObject(i)
                if (weeklyVideoCodesSingle.codes.contains(videoObject.getString("code"))) {
                    val videoModel = VideoExercise(
                        code = videoObject.getString("code"),
                        title = videoObject.getString("title"),
                        description = videoObject.getString(getDescriptionKey(videoObject, weeklyVideoCodesSingle.fibers!!)),
                        link = videoObject.getString("link"),
                        thumb = videoObject.getString("thumb"),
                        week = weeklyVideoCodesSingle.week
                    )
                    videos.add(videoModel)
                }
            }
        }

        return videos
    }

    private fun getStandardWeeklyVideoCodesFor(weeks: List<Int>): List<WeeklyVideoCodes> {
        val videos = mutableListOf<WeeklyVideoCodes>()

        for (week in weeks) {
            WeeklyVideoExercises.StandardVideo.values().firstOrNull { it.week == week }?.let {
                val weeklyVideoCodes = WeeklyVideoCodes(week, it.videos.toList(), calculateTargetFibersFor(week - 1))
                videos.add(weeklyVideoCodes)
            }
        }
        return videos
    }

    private fun getPersonalisedWeeklyVideoCodesFor(weeks: List<Int>): List<WeeklyVideoCodes> {
        val videos = mutableListOf<WeeklyVideoCodes>()

        for (week in weeks) {
            val videoCodes = mutableListOf<String>()

            when (calculateTargetFibersFor(week - 1)) {
                ProfileManager.TargetFibersValues.Slow -> WeeklyVideoExercises.PersonalisedVideo.Slow.values()
                    .firstOrNull { it.week == week }?.let { videoCodes.addAll(it.videos) }
                ProfileManager.TargetFibersValues.Fast -> WeeklyVideoExercises.PersonalisedVideo.Fast.values()
                    .firstOrNull { it.week == week }?.let { videoCodes.addAll(it.videos) }
                ProfileManager.TargetFibersValues.Both -> {
                    val slowVideos = WeeklyVideoExercises.PersonalisedVideo.Slow.values()
                        .firstOrNull { it.week == week }?.let { it.videos }?.toList() ?: emptyList()
                    val fastVideos = WeeklyVideoExercises.PersonalisedVideo.Fast.values()
                        .firstOrNull { it.week == week }?.let { it.videos }?.toList() ?: emptyList()
                    val both = (slowVideos + fastVideos).distinct()
                    videoCodes.addAll(both)
                }
            }
            videos.add(WeeklyVideoCodes(week, videoCodes, null))
        }
        return videos
    }

    private fun getPersonalisedVideoExercisesFor(weeks: List<Int>): List<VideoExercise> {
        val videos = mutableListOf<VideoExercise>()
        val weeklyVideoCodes = getPersonalisedWeeklyVideoCodesFor(weeks)

        // Load personalized JSON based on language
        val language = Locale.getDefault().language.lowercase(Locale.getDefault())
        val jsonFileName = when (language) {
            "ja" -> "ja_personalised_exercises.json"
            "ko" -> "KR_personalised_exercises.json"
            "it" -> "it_personalised_exercises.json"
            "nl" -> "nl_personalised_exercises.json"
            "pl" -> "pl_personalised_exercises.json"
            "sv" -> "sv_personalised_exercises.json"
            "zh", "zh-tw" -> "zh-TW_personalised_exercises.json"
            else -> "en_personalised_exercises.json"
        }

        // Try to load the file, if it doesn't exist return empty list
        val videosString = try {
            Appl.context().assets.open(jsonFileName).bufferedReader(Charsets.UTF_8).use {
                it.readText()
            }
        } catch (e: Exception) {
            // If personalised file doesn't exist, return empty list
            return emptyList()
        }

        val videosArray = try {
            JSONArray(videosString)
        } catch (e: JSONException) {
            e.printStackTrace()
            return emptyList()
        }

        for (weeklyVideoCodesSingle in weeklyVideoCodes) {
            for (i in 0 until videosArray.length()) {
                val videoObject = videosArray.getJSONObject(i)
                if (weeklyVideoCodesSingle.codes.contains(videoObject.getString("code"))) {
                    val videoModel = VideoExercise(
                        code = videoObject.getString("code"),
                        title = videoObject.getString("title"),
                        description = videoObject.getString("description"),
                        link = videoObject.getString("link"),
                        thumb = videoObject.getString("thumb"),
                        week = weeklyVideoCodesSingle.week
                    )
                    videos.add(videoModel)
                }
            }
        }

        return videos
    }
}