/*
package com.lifesensegroup.carin.manager

import com.lifesensegroup.carin.R
import com.lifesensegroup.carin.enumeration.*
import com.lifesensegroup.carin.model.*
import com.lifesensegroup.carin.util.Utils
import org.json.JSONArray
import org.json.JSONException
import org.json.JSONObject

object TrainingManager {

    private const val MAX_WEEKS_NUMBER = 8

    // In-memory data to replace database usage
    private var lastFinishedCycle: Cycle? = null
    private var sensorName: String = "DefaultSensor"
    private val cycles: MutableList<Cycle> = mutableListOf() // List to store cycles in memory

    data class Cycle(
        val number: Int? = null,
        val leaks: List<Leak> = emptyList() // List of leaks associated with this cycle
    )

    fun getTrainingWeek(): Int {
        var week = 1
        if (sensorName.isNotBlank()) {
            lastFinishedCycle?.let { cycle ->
                week = (cycle.number ?: 0) + 1
            }
        }
        return week.takeIf { it <= MAX_WEEKS_NUMBER } ?: MAX_WEEKS_NUMBER
    }

    private fun didDetectLeaksFor(cycle: Int): Boolean {
        // Check for leaks in the in-memory cycle list
        return cycles.find { it.number == cycle }?.leaks?.isNotEmpty() ?: false
    }

    private fun calculateTargetFibersFor(cycle: Int): ProfileManager.TargetFibersValues {
        var lowActivityDuration: Long = 0
        var mediumHighActivityDuration: Long = 0
        val sensorStr = ProfileManager.instance.get(ProfileInfo.StringType.SensorType)

        if (sensorStr == "PRO") {
            cycles.find { it.number == cycle }?.takeIf { didDetectLeaksFor(cycle) }?.let { cycle ->
                for (leak in cycle.leaks) {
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
            } ?: return calculateTargetFibersFromAnswers()
        } else {
            return calculateTargetFibersFromAnswers()
        }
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
            targetFibers = if (fibersScoreDifference <= 1 && slowFibersScore > 0 && fastFibersScore > 0) {
                ProfileManager.TargetFibersValues.Both
            } else if (slowFibersScore > fastFibersScore) {
                ProfileManager.TargetFibersValues.Slow
            } else {
                ProfileManager.TargetFibersValues.Fast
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

        val videosString = Appl.context().assets.open(Appl.context().resources.getString(R.string.standard_exercises_json_uri)).bufferedReader(Charsets.UTF_8).use {
            it.readText()
        }
        val videosArray = JSONArray(videosString)

        for (weeklyVideoCodesSingle in weeklyVideoCodes) {
            for (i in 0 until videosArray.length()) {
                val videoObject = videosArray[i] as JSONObject
                if (weeklyVideoCodesSingle.codes.contains(videoObject.getString("code"))) {
                    videos.add(
                        VideoExercise(
                            videoObject.getString("code"),
                            videoObject.getString("title"),
                            videoObject.getString("description"),
                            videoObject.getString("link"),
                            videoObject.getString("thumb"),
                            weeklyVideoCodesSingle.week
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
        val weeklyVideoCodes = getPersonalisedWeeklyVideoCodesFor(weeks)

        //val videosString = Appl.context().assets.open(Appl.context().resources.getString(R.string.personalised_exercises_json_uri)).bufferedReader(Charsets.UTF_8).use {
       //     it.readText()
      //  }

        val videosString = Appl.context().assets.open(Appl.context().resources.getString(R.string.standard_exercises_json_uri)).bufferedReader(Charsets.UTF_8).use {
            it.readText()
        }


        val videosArray = JSONArray(videosString)

        for (weeklyVideoCodesSingle in weeklyVideoCodes) {
            for (i in 0 until videosArray.length()) {
                val videoObject = videosArray[i] as JSONObject
                if (weeklyVideoCodesSingle.codes.contains(videoObject.getString("code"))) {
                    videos.add(
                        VideoExercise(
                            videoObject.getString("code"),
                            videoObject.getString("title"),
                            videoObject.getString("description"),
                            videoObject.getString("link"),
                            videoObject.getString("thumb"),
                            weeklyVideoCodesSingle.week
                        )
                    )
                }
            }
        }
        return videos
    }

    private fun getPersonalisedWeeklyVideoCodesFor(weeks: List<Int>): List<WeeklyVideoCodes> {
        return weeks.map { week ->
            val videoCodes = mutableListOf<String>()
            when (calculateTargetFibersFor(week - 1)) {
                ProfileManager.TargetFibersValues.Slow -> WeeklyVideoExercises.PersonalisedVideo.Slow.values().firstOrNull { it.week == week }?.videos?.let {
                    videoCodes.addAll(it)
                }
                ProfileManager.TargetFibersValues.Fast -> WeeklyVideoExercises.PersonalisedVideo.Fast.values().firstOrNull { it.week == week }?.videos?.let {
                    videoCodes.addAll(it)
                }
                ProfileManager.TargetFibersValues.Both -> {
                    val slowVideos = WeeklyVideoExercises.PersonalisedVideo.Slow.values().firstOrNull { it.week == week }?.videos ?: emptyList()
                    val fastVideos = WeeklyVideoExercises.PersonalisedVideo.Fast.values().firstOrNull { it.week == week }?.videos ?: emptyList()
                    videoCodes.addAll((slowVideos + fastVideos).distinct())
                }
            }
            WeeklyVideoCodes(week, videoCodes, null)
        }
    }
}
*/


package com.lifesensegroup.carin.manager

import com.lifesensegroup.carin.R
import com.lifesensegroup.carin.enumeration.*
import com.lifesensegroup.carin.model.*
import com.lifesensegroup.carin.util.Utils
import org.json.JSONArray
import org.json.JSONObject

object TrainingManager {

    private const val MAX_WEEKS_NUMBER = 8

    // In-memory data to replace database usage
    private var lastFinishedCycle: Cycle? = null
    private var sensorName: String = "DefaultSensor"
    private val cycles: MutableList<Cycle> = mutableListOf() // List to store cycles in memory

    data class Cycle(
        val number: Int? = null,
        val leaks: List<Leak> = emptyList() // List of leaks associated with this cycle
    )

    fun getTrainingWeek(): Int {
        var week = 1
        if (sensorName.isNotBlank()) {
            lastFinishedCycle?.let { cycle ->
                week = (cycle.number ?: 0) + 1
            }
        }
        return week.takeIf { it <= MAX_WEEKS_NUMBER } ?: MAX_WEEKS_NUMBER
    }

    private fun didDetectLeaksFor(cycle: Int): Boolean {
        // Check for leaks in the in-memory cycle list
        return cycles.find { it.number == cycle }?.leaks?.isNotEmpty() ?: false
    }

    private fun calculateTargetFibersFor(cycle: Int): ProfileManager.TargetFibersValues {
        var lowActivityDuration: Long = 0
        var mediumHighActivityDuration: Long = 0
        val sensorStr = ProfileManager.instance.get(ProfileInfo.StringType.SensorType)

        if (sensorStr == "PRO") {
            cycles.find { it.number == cycle }?.takeIf { didDetectLeaksFor(cycle) }?.let { cycle ->
                for (leak in cycle.leaks) {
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
            } ?: return calculateTargetFibersFromAnswers()
        } else {
            return calculateTargetFibersFromAnswers()
        }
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
            targetFibers = if (fibersScoreDifference <= 1 && slowFibersScore > 0 && fastFibersScore > 0) {
                ProfileManager.TargetFibersValues.Both
            } else if (slowFibersScore > fastFibersScore) {
                ProfileManager.TargetFibersValues.Slow
            } else {
                ProfileManager.TargetFibersValues.Fast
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

        val videosString = Appl.context().assets.open(Appl.context().resources.getString(R.string.standard_exercises_json_uri)).bufferedReader(Charsets.UTF_8).use {
            it.readText()
        }
        val videosArray = JSONArray(videosString)

        for (weeklyVideoCodesSingle in weeklyVideoCodes) {
            for (i in 0 until videosArray.length()) {
                val videoObject = videosArray[i] as JSONObject
                if (weeklyVideoCodesSingle.codes.contains(videoObject.getString("code"))) {
                    videos.add(
                        VideoExercise(
                            videoObject.getString("code"),
                            videoObject.getString("title"),
                            videoObject.getString("description"),
                            videoObject.getString("link"),
                            videoObject.getString("thumb"),
                            weeklyVideoCodesSingle.week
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
        val weeklyVideoCodes = getPersonalisedWeeklyVideoCodesFor(weeks)

        val videosString = Appl.context().assets.open(Appl.context().resources.getString(R.string.standard_exercises_json_uri)).bufferedReader(Charsets.UTF_8).use {
            it.readText()
        }

        val videosArray = JSONArray(videosString)

        for (weeklyVideoCodesSingle in weeklyVideoCodes) {
            for (i in 0 until videosArray.length()) {
                val videoObject = videosArray[i] as JSONObject
                if (weeklyVideoCodesSingle.codes.contains(videoObject.getString("code"))) {
                    videos.add(
                        VideoExercise(
                            videoObject.getString("code"),
                            videoObject.getString("title"),
                            videoObject.getString("description"),
                            videoObject.getString("link"),
                            videoObject.getString("thumb"),
                            weeklyVideoCodesSingle.week
                        )
                    )
                }
            }
        }
        return videos
    }

    private fun getPersonalisedWeeklyVideoCodesFor(weeks: List<Int>): List<WeeklyVideoCodes> {
        return weeks.map { week ->
            val videoCodes = mutableListOf<String>()
            when (calculateTargetFibersFor(week - 1)) {
                ProfileManager.TargetFibersValues.Slow -> WeeklyVideoExercises.PersonalisedVideo.Slow.values().firstOrNull { it.week == week }?.videos?.let {
                    videoCodes.addAll(it)
                }
                ProfileManager.TargetFibersValues.Fast -> WeeklyVideoExercises.PersonalisedVideo.Fast.values().firstOrNull { it.week == week }?.videos?.let {
                    videoCodes.addAll(it)
                }
                ProfileManager.TargetFibersValues.Both -> {
                  //  val slowVideos = WeeklyVideoExercises.PersonalisedVideo.Slow.values().firstOrNull { it.week == week }?.videos ?: emptyList()
               //     val fastVideos = WeeklyVideoExercises.PersonalisedVideo.Fast.values().firstOrNull { it.week == week }?.videos ?: emptyList()
                //    videoCodes.addAll((slowVideos + fastVideos).distinct())
                }
            }
            WeeklyVideoCodes(week, videoCodes, null)
        }
    }
}