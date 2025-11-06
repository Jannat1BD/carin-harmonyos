

package com.lifesensegroup.carin.manager

import com.lifesensegroup.carin.enumeration.*
import com.lifesensegroup.carin.model.*
import com.lifesensegroup.carin.util.Utils
import org.json.JSONArray
import com.lifesensegroup.carin.R
import org.json.JSONObject

object TrainingManager {

    private const val MAX_WEEKS_NUMBER = 8

    private var lastFinishedCycle: Cycle? = null
    private var sensorName: String = "DefaultSensor"
    private val cycles: MutableList<Cycle> = mutableListOf()

    data class Cycle(
        val number: Int? = null,
        val leaks: List<Leak> = emptyList()
    )

    fun getTrainingWeek(): Int {
        var week = 1
        if (sensorName.isNotBlank()) {
            lastFinishedCycle?.let { cycle ->
                week = (cycle.number ?: 0) + 1
            }
        }
        return week.coerceAtMost(MAX_WEEKS_NUMBER)
    }

    private fun didDetectLeaksFor(cycle: Int): Boolean {
        return cycles.find { it.number == cycle }?.leaks?.isNotEmpty() ?: false
    }

    private fun calculateTargetFibersFor(cycle: Int): ProfileManager.TargetFibersValues {
        var lowActivityDuration: Long = 0
        var mediumHighActivityDuration: Long = 0

        val sensorStr: String? = ProfileManager.instance.get(ProfileInfo.StringType.SensorType)

        if (sensorStr == "PRO") {
            cycles.find { it.number == cycle }?.takeIf { didDetectLeaksFor(cycle) }?.let { cycle ->
                for (leak in cycle.leaks) {
                    leak.getDuration()?.let { wetTime ->
                        if (ActivityLevel.isLow(leak.activity!!)) lowActivityDuration += wetTime
                        else mediumHighActivityDuration += wetTime
                    }
                }
                return when {
                    mediumHighActivityDuration > lowActivityDuration -> ProfileManager.TargetFibersValues.Fast
                    lowActivityDuration > mediumHighActivityDuration -> ProfileManager.TargetFibersValues.Slow
                    else -> ProfileManager.TargetFibersValues.Both
                }
            } ?: return calculateTargetFibersFromAnswers()
        } else {
            return calculateTargetFibersFromAnswers()
        }
    }

    private fun calculateTargetFibersFromAnswers(): ProfileManager.TargetFibersValues {
        var targetFibers = ProfileManager.TargetFibersValues.Slow
        var slowFibersScore = 0
        var fastFibersScore = 0

        val urineLossPeriod: HashMap<LeakDuring, Boolean>? =
            ProfileManager.instance.get(ProfileInfo.HashMapStringBooleanType.UrineLossPeriod)

        urineLossPeriod?.let { map ->
            if (map[LeakDuring.Sleeping] == true) slowFibersScore++
            if (map[LeakDuring.Sneezing] == true) fastFibersScore++
            if (map[LeakDuring.Exercising] == true) {
                slowFibersScore++
                fastFibersScore++
            }
            if (map[LeakDuring.StayingStill] == true) slowFibersScore++

            val difference = kotlin.math.abs(slowFibersScore - fastFibersScore)
            targetFibers = when {
                difference <= 1 && slowFibersScore > 0 && fastFibersScore > 0 -> ProfileManager.TargetFibersValues.Both
                slowFibersScore > fastFibersScore -> ProfileManager.TargetFibersValues.Slow
                else -> ProfileManager.TargetFibersValues.Fast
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

    fun getVideoExercises(option: VideosGettingOption): List<VideoExercise> {
        val weeks = getWeeksFrom(option)
        val list = getStandardVideoExercisesFor(weeks).toMutableList()
        list.addAll(getPersonalisedVideoExercisesFor(weeks))
        return list
    }

    private fun getStandardVideoExercisesFor(weeks: List<Int>): List<VideoExercise> {
        val videos = mutableListOf<VideoExercise>()
        val weeklyCodes = getStandardWeeklyVideoCodesFor(weeks)

        val jsonString = Appl.context().assets
            .open(Appl.context().resources.getString(R.string.standard_exercises_json_uri))
            .bufferedReader(Charsets.UTF_8)
            .use { it.readText() }

        val jsonArray = JSONArray(jsonString)

        weeklyCodes.forEach { weekly ->
            for (i in 0 until jsonArray.length()) {
                val obj = jsonArray.getJSONObject(i)
                if (weekly.codes.contains(obj.getString("code"))) {
                    videos.add(
                        VideoExercise(
                            obj.getString("code"),
                            obj.getString("title"),
                            obj.getString("description"),
                            obj.getString("link"),
                            obj.getString("thumb"),
                            weekly.week
                        )
                    )
                }
            }
        }

        return videos
    }

    private fun getStandardWeeklyVideoCodesFor(weeks: List<Int>): List<WeeklyVideoCodes> {
        return weeks.mapNotNull { week ->
            WeeklyVideoExercises.StandardVideo.values().firstOrNull { it.week == week }?.let {
                WeeklyVideoCodes(week, it.videos.toList(), calculateTargetFibersFor(week - 1))
            }
        }
    }

    private fun getPersonalisedVideoExercisesFor(weeks: List<Int>): List<VideoExercise> {
        val videos = mutableListOf<VideoExercise>()
        val weeklyCodes = getPersonalisedWeeklyVideoCodesFor(weeks)

        // Read the old personalised JSON
        val jsonString = Appl.context().assets
            .open("en_personalised_exercises1.json")
            .bufferedReader(Charsets.UTF_8)
            .use { it.readText() }

        val jsonArray = JSONArray(jsonString)

        weeklyCodes.forEach { weekly ->
            for (i in 0 until jsonArray.length()) {
                val obj = jsonArray.getJSONObject(i)
                if (weekly.codes.contains(obj.getString("code"))) {
                    videos.add(
                        VideoExercise(
                            obj.getString("code"),
                            obj.getString("title"),
                            obj.getString("description"),
                            obj.getString("link"),
                            obj.getString("thumb"),
                            weekly.week
                        )
                    )
                }
            }
        }

        return videos
    }

    private fun getPersonalisedWeeklyVideoCodesFor(weeks: List<Int>): List<WeeklyVideoCodes> {
        return weeks.map { week ->
            val codes = mutableListOf<String>()
            when (calculateTargetFibersFor(week - 1)) {
                ProfileManager.TargetFibersValues.Slow ->
                    WeeklyVideoExercises.PersonalisedVideo.Slow.values()
                        .firstOrNull { it.week == week }
                        ?.videos
                        ?.toList()
                        ?.let { codes.addAll(it) }

                ProfileManager.TargetFibersValues.Fast ->
                    WeeklyVideoExercises.PersonalisedVideo.Fast.values()
                        .firstOrNull { it.week == week }
                        ?.videos
                        ?.toList()
                        ?.let { codes.addAll(it) }

                ProfileManager.TargetFibersValues.Both -> {
                    val slow = WeeklyVideoExercises.PersonalisedVideo.Slow.values()
                        .firstOrNull { it.week == week }
                        ?.videos
                        ?.toList() ?: emptyList()
                    val fast = WeeklyVideoExercises.PersonalisedVideo.Fast.values()
                        .firstOrNull { it.week == week }
                        ?.videos
                        ?.toList() ?: emptyList()
                    codes.addAll((slow + fast).distinct())
                }
            }
            WeeklyVideoCodes(week, codes, null)
        }
    }
}




