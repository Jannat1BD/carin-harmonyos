package com.lifesensegroup.carin.manager

import android.util.Log  // ← ADD THIS IMPORT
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

    ///////////////////////////////////////////////////////////////////////////////////////////
    fun getWeek1TestExercises(): List<VideoExercise> {
        val exercises = mutableListOf<VideoExercise>()

        // Just test with 3 exercises from Week 1
        val testExercises = listOf(
            VideoExercise("1", "骨盆底肌群介紹",  "骨盆底肌肉控制膀胱，並為骨盆腔器官提供了支撐作用。骨盆底由稱為提肛門肌、尾骨肌和相關結締組織的肌肉組成。骨盆底肌肉跨越骨盆底下方的區域，像吊床一樣將其撐起來。\n\n在這項練習結束時，我們希望您能達成此目的：\n更徹底的瞭解您的骨盆底。", 1),
            VideoExercise("2", "感受一下您的骨盆底肌群", "這項練習將幫助您接觸到您的骨盆底肌群。我們建議您準備一個充氣健身球坐上去。如果沒有，可以用椅子代替健身球。但是我們建議健身使用球，因為它會使練習更具挑戰性。如果您有背部的問題，請略過此練習，並請迅速就醫。\n\n在這項練習結束時，我們希望您能達成此目的：\n您更能接觸到您的骨盆底肌群\n\n您知道嗎？ 這些健身球也適合在工作或家中全天候使用。請確保它們正確充氣，並維持在正確的高度，讓您的腿可以90度坐著。", 1),
            VideoExercise("3", "如何收縮骨盆底肌群 part 1", "在這段介紹影片中，您將學習如何收縮骨盆底。在這項練習中，您需要一條毛巾和一片空地，然後躺下。在開始練習之前，花一些時間練習感受骨盆底的位置。\n\n在這項練習結束時，我們希望您達成以下目標：\n您已經找到了骨盆底並開始能夠控制它。\n\n試試這個！吮吸拇指尖，這個訣竅可幫助您進一步找到骨盆底。這聽起來可能很奇怪，但它確實有助於收縮骨盆底肌肉。", 1)
        )

        println("DEBUG: Created ${testExercises.size} test exercises")
        return testExercises
    }
    ///////////////////////////////////

    // In TrainingManager.kt
    fun getVideoExercisesForWeek(week: Int): List<VideoExercise> {
        val exercises = mutableListOf<VideoExercise>()

        // Get all video codes from VideoDownloadManager
        val allCodes = VideoDownloadManager.instance.getAllVideoCodes()

        // Filter codes for this week (simple logic for testing)
        allCodes.forEach { code ->
            // Simple week assignment based on code
            val exerciseWeek = when {
                code.toIntOrNull() in 1..8 -> 1
                code.toIntOrNull() in 9..16 -> 2
                code.toIntOrNull() in 17..24 -> 3
                code.contains(".") -> {
                    // For codes like "1.1", "1.2" - get first part
                    code.split(".")[0].toIntOrNull() ?: 1
                }
                else -> 1
            }

            if (exerciseWeek == week) {
                exercises.add(
                    VideoExercise(
                        code = code,
                        title = "Exercise $code",
                        description = "Description for exercise $code",
                        week = week
                    )
                )
            }
        }

        Log.d("TrainingManager", "Found ${exercises.size} exercises for week $week")  // ← Now Log works
        return exercises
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