package com.lifesensegroup.carin.manager

import com.lifesensegroup.carin.R
import com.lifesensegroup.carin.enumeration.*
import com.lifesensegroup.carin.model.*
import com.lifesensegroup.carin.util.Utils
import com.lifesensegroup.carin.util.addAllIfNotExist
import com.vicpin.krealmextensions.query
import com.vicpin.krealmextensions.save
import org.json.JSONArray
import org.json.JSONException
import org.json.JSONObject

object TrainingManager {

    private const val MAX_WEEKS_NUMBER = 8

    fun getTrainingWeek() : Int {
        var week = 1
        DBManager.instance.getLastFinishedCycle()?.let { cycle ->
               if (SettingsManager.instance.get(Setting.StringType.SensorName).isNotBlank()){
                    week = cycle.number!! + 1
                }
        }
        return week.takeIf {
            it <= MAX_WEEKS_NUMBER
        } ?: MAX_WEEKS_NUMBER
    }

    private fun didDetectLeaksFor(cycle: Int) : Boolean {
        return DBManager.instance.getCycle(cycle)?.getLeaks()?.isNotEmpty() ?: false
    }

    private fun calculateTargetFibersFor(cycle: Int) : ProfileManager.TargetFibersValues {
        var lowActivityDuration: Long = 0
        var mediumHighActivityDuration: Long = 0
        var sensorStr = ProfileManager.instance.get(ProfileInfo.StringType.SensorType);
        if (sensorStr == "PRO") {
            DBManager.instance.getCycle(cycle)?.takeIf { it.isFinished && didDetectLeaksFor(it.number!!) }?.run {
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
        }
        else
        {
            return calculateTargetFibersFromAnswers() // only check the answer from customer
        }
    }
    fun slowOrFastFibers() : String
    {

        if (calculateTargetFibersFromAnswers() == ProfileManager.TargetFibersValues.Slow)
            return "slow"
        else
            return "fast"

    }
    private fun calculateTargetFibersFromAnswers(): ProfileManager.TargetFibersValues {
        // FRA: I set "Slow" as default. Is it ok? Maybe ask Valer
        var targetFibers = ProfileManager.TargetFibersValues.Slow
        var slowFibersScore = 0
        var fastFibersScore = 0
        ProfileManager.instance.get(ProfileInfo.HashMapStringBooleanType.UrineLossPeriod)?.let {
            if (it[LeakDuring.Sleeping]!!) {
                slowFibersScore += 1
            }
            if (it[LeakDuring.Sneezing]!!) {
                fastFibersScore += 1
            }
            if (it[LeakDuring.Exercising]!!) {
                slowFibersScore += 1
                fastFibersScore += 1
            }
            if (it[LeakDuring.StayingStill]!!) {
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

    private fun getWeeksFrom(getOption: VideosGettingOption) : List<Int> {
        val trainingWeek = getTrainingWeek()
        return when (getOption) {
            VideosGettingOption.All -> Utils.intListFrom(1, trainingWeek)
            VideosGettingOption.Current -> listOf(trainingWeek)
            VideosGettingOption.Past -> Utils.intListFrom(1, trainingWeek-1)
        }
    }

    fun getVideoExercises(getOption: VideosGettingOption) : List<VideoExercise> {
        val weeks = getWeeksFrom(getOption)
        val list = getStandardVideoExercisesFor(weeks).toMutableList()
        list.addAll(getPersonalisedVideoExercisesFor(weeks))
        return list


    }

    private fun getStandardVideoExercisesFor(weeks: List<Int>) : List<VideoExercise> {
        fun getDescriptionKey(video: JSONObject, targetFibersValues: ProfileManager.TargetFibersValues) : String {
            return when(targetFibersValues){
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


        val videosString = App.context().assets.open(App.context().resources.getString(R.string.standard_exercises_json_uri)).bufferedReader(Charsets.UTF_8).use {
            it.readText()
        }
        val videosArray: JSONArray = try {
            JSONArray(videosString)
        } catch (e: JSONException){
            e.printStackTrace()
            return listOf()
        }

        for (weeklyVideoCodesSingle in weeklyVideoCodes){
            for (i in 0 until videosArray.length()){
                val videoObject = videosArray[i] as JSONObject
                if (weeklyVideoCodesSingle.codes.contains(videoObject.getString("code"))) {
                    val videoModel = VideoExercise(
                            videoObject.getString("code"),
                            videoObject.getString("title"),
                            videoObject.getString(getDescriptionKey(videoObject, weeklyVideoCodesSingle.fibers!!)),
                            videoObject.getString("link"),
                            videoObject.getString("thumb"),
                            weeklyVideoCodesSingle.week
                    )
                    videos.add(videoModel)
                }
            }
        }

        return videos
    }

    private fun getStandardWeeklyVideoCodesFor(weeks: List<Int>) : List<WeeklyVideoCodes> {
        val videos = mutableListOf<WeeklyVideoCodes>()

        for (week in weeks) {
            WeeklyVideoExercises.StandardVideo.values().firstOrNull { it.week == week }?.let {
                val weeklyVideoCodes = WeeklyVideoCodes(week, it.videos.toList(), calculateTargetFibersFor(week-1))
                videos.add(weeklyVideoCodes)
            }
        }
        return videos
    }

    private fun getPersonalisedWeeklyVideoCodesFor(weeks: List<Int>) : List<WeeklyVideoCodes> {
        val videos = mutableListOf<WeeklyVideoCodes>()

        for (week in weeks) {
            val videoCodes = mutableListOf<String>()

            when (calculateTargetFibersFor(week-1)) {
                ProfileManager.TargetFibersValues.Slow -> WeeklyVideoExercises.PersonalisedVideo.Slow.values().firstOrNull { it.week == week }?.let { videoCodes.addAll(it.videos) }
                ProfileManager.TargetFibersValues.Fast -> WeeklyVideoExercises.PersonalisedVideo.Fast.values().firstOrNull { it.week == week }?.let { videoCodes.addAll(it.videos) }
                ProfileManager.TargetFibersValues.Both -> {
                    val slowVideos = WeeklyVideoExercises.PersonalisedVideo.Slow.values().firstOrNull { it.week == week }?.let { it.videos }?.toList() ?: listOf()
                    val fastVideos = WeeklyVideoExercises.PersonalisedVideo.Fast.values().firstOrNull { it.week == week }?.let { it.videos }?.toList() ?: listOf()
                    val both = slowVideos.toMutableList().also { it.addAllIfNotExist(fastVideos) }
                    videoCodes.addAllIfNotExist(both)
                }
            }
            videos.add(WeeklyVideoCodes(week, videoCodes, null))
        }
        return videos
    }


    private fun getPersonalisedVideoExercisesFor(weeks: List<Int>) : List<VideoExercise> {
        val videos = mutableListOf<VideoExercise>()

        val weeklyVideoCodes = getPersonalisedWeeklyVideoCodesFor(weeks)

        val videosString = App.context().assets.open(App.context().resources.getString(R.string.personalised_exercises_json_uri)).bufferedReader(Charsets.UTF_8).use {
            it.readText()
        }
        val videosArray = try {
            JSONArray(videosString)
        } catch (e: JSONException){
            e.printStackTrace()
            return listOf()
        }


        for (weeklyVideoCodesSingle in weeklyVideoCodes){
            for (i in 0 until videosArray.length()){
                val videoObject = videosArray[i] as JSONObject

                if (weeklyVideoCodesSingle.codes.contains(videoObject.getString("code"))) {
                    val videoModel = VideoExercise(
                            videoObject.getString("code"),
                            videoObject.getString("title"),
                            videoObject.getString("description"),
                            videoObject.getString("link"),
                            videoObject.getString("thumb"),
                            weeklyVideoCodesSingle.week
                    )
                    videos.add(videoModel)
                }
            }
        }

        return videos
    }
}