package com.lifesensegroup.carin.manager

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
        val lastFinishedCycle = DBManager.instance.getLastFinishedCycle()

        lastFinishedCycle?.let { cycle ->
            val sensorName = SettingsManager.instance.get(Setting.StringType.SensorName)
            if (sensorName.isNotBlank()) {
                val cycleNumber = cycle.number?.toInt() ?: 0
                week = cycleNumber + 1
            }
        }

        return week.coerceAtMost(MAX_WEEKS_NUMBER)
    }

    private fun calculateTargetFibersFromAnswers(): ProfileManager.TargetFibersValues {
        var targetFibers = ProfileManager.TargetFibersValues.Slow
        var slowFibersScore = 0
        var fastFibersScore = 0

        ProfileManager.instance.get(ProfileInfo.HashMapStringBooleanType.UrineLossPeriod)?.let {
            if (it[LeakDuring.Sleeping] == true) slowFibersScore += 1
            if (it[LeakDuring.Sneezing] == true) fastFibersScore += 1
            if (it[LeakDuring.Exercising] == true) {
                slowFibersScore += 1
                fastFibersScore += 1
            }
            if (it[LeakDuring.StayingStill] == true) slowFibersScore += 1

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
        val videos = mutableListOf<VideoExercise>()
        val weeklyVideoCodes = getStandardWeeklyVideoCodesFor(weeks)

        // Load JSON based on language
        val jsonFileName = getJsonFileName("standard")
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
                    // ✅ Simplified: No more link/thumb fields
                    val videoModel = VideoExercise(
                        code = videoObject.getString("code"),
                        title = videoObject.getString("title"),
                        description = getVideoDescription(videoObject, weeklyVideoCodesSingle.fibers!!),
                        week = weeklyVideoCodesSingle.week
                    )
                    videos.add(videoModel)
                }
            }
        }

        return videos
    }

    private fun getVideoDescription(videoObject: JSONObject, fibers: ProfileManager.TargetFibersValues): String {
        return when (fibers) {
            ProfileManager.TargetFibersValues.Slow ->
                videoObject.optString("description_slow", videoObject.getString("description"))
            ProfileManager.TargetFibersValues.Fast ->
                videoObject.optString("description_fast", videoObject.getString("description"))
            ProfileManager.TargetFibersValues.Both ->
                videoObject.optString("description_general", videoObject.getString("description"))
        }
    }

    private fun getStandardWeeklyVideoCodesFor(weeks: List<Int>): List<WeeklyVideoCodes> {
        val videos = mutableListOf<WeeklyVideoCodes>()

        for (week in weeks) {
            WeeklyVideoExercises.StandardVideo.values().firstOrNull { it.week == week }?.let {
                val weeklyVideoCodes = WeeklyVideoCodes(week, it.videos.toList(), calculateTargetFibersFromAnswers())
                videos.add(weeklyVideoCodes)
            }
        }
        return videos
    }

    private fun getPersonalisedWeeklyVideoCodesFor(weeks: List<Int>): List<WeeklyVideoCodes> {
        val videos = mutableListOf<WeeklyVideoCodes>()

        for (week in weeks) {
            val videoCodes = mutableListOf<String>()

            when (calculateTargetFibersFromAnswers()) {
                ProfileManager.TargetFibersValues.Slow -> WeeklyVideoExercises.PersonalisedVideo.Slow.values()
                    .firstOrNull { it.week == week }?.let { videoCodes.addAll(it.videos) }
                ProfileManager.TargetFibersValues.Fast -> WeeklyVideoExercises.PersonalisedVideo.Fast.values()
                    .firstOrNull { it.week == week }?.let { videoCodes.addAll(it.videos) }
                ProfileManager.TargetFibersValues.Both -> {
                    val slowVideos = WeeklyVideoExercises.PersonalisedVideo.Slow.values()
                        .firstOrNull { it.week == week }?.let { it.videos }?.toList() ?: emptyList()
                    val fastVideos = WeeklyVideoExercises.PersonalisedVideo.Fast.values()
                        .firstOrNull { it.week == week }?.let { it.videos }?.toList() ?: emptyList()
                    videoCodes.addAll((slowVideos + fastVideos).distinct())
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
        val jsonFileName = getJsonFileName("personalised")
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
                    // ✅ Simplified: No more link/thumb fields
                    val videoModel = VideoExercise(
                        code = videoObject.getString("code"),
                        title = videoObject.getString("title"),
                        description = videoObject.getString("description"),
                        week = weeklyVideoCodesSingle.week
                    )
                    videos.add(videoModel)
                }
            }
        }

        return videos
    }

    private fun getJsonFileName(type: String): String {
        val language = Locale.getDefault().language.lowercase(Locale.getDefault())

        return when (type) {
            "standard" -> when (language) {
                "ja" -> "ja_standard_exercises.json"
                "ko" -> "KR_standard_exercises.json"
                "it" -> "it_standard_exercises.json"
                "nl" -> "nl_standard_exercises.json"
                "pl" -> "pl_standard_exercises.json"
                "sv" -> "sv_standard_exercises.json"
                "zh", "zh-tw" -> "zh-TW_standard_exercises.json"
                else -> "en_standard_exercises.json"
            }
            "personalised" -> when (language) {
                "ja" -> "ja_personalised_exercises.json"
                "ko" -> "KR_personalised_exercises.json"
                "it" -> "it_personalised_exercises.json"
                "nl" -> "nl_personalised_exercises.json"
                "pl" -> "pl_personalised_exercises.json"
                "sv" -> "sv_personalised_exercises.json"
                "zh", "zh-tw" -> "zh-TW_personalised_exercises.json"
                else -> "en_personalised_exercises.json"
            }
            else -> "en_${type}_exercises.json"
        }
    }
}