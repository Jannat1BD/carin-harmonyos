package com.lifesensegroup.carin.manager

import com.lifesensegroup.carin.enumeration.*
import com.lifesensegroup.carin.model.App
import com.lifesensegroup.carin.model.PersonalizedVideoJsonInfo
import com.lifesensegroup.carin.model.StandardVideoJsonInfo
import com.lifesensegroup.carin.model.VideoExercise
import org.json.JSONArray
import org.json.JSONException
import org.json.JSONObject

object TrainingManager {

    fun getTrainingWeek() : Int {
        return DBManager.instance.getLastFinishedCycle()?.let { cycle ->
            if (SettingsManager.instance.get(Setting.StringType.SensorName).isNotBlank()){
                cycle.number!! + 1
            } else {
                1
            }
        } ?: 1
    }

    private fun didDetectLeaksFor(cycle: Int) : Boolean {
        return DBManager.instance.getCycle(cycle)?.getLeaks()?.isNotEmpty() ?: false
    }

    private fun calculateTargetFibersFor(cycle: Int) : ProfileManager.TargetFibersValues {
        var lowActivityDuration: Long = 0
        var mediumHighActivityDuration: Long = 0
        DBManager.instance.getCycle(cycle)?.takeIf { it.isFinished && it.getLeaks().isNotEmpty() }?.run {
            for (leak in this.getLeaks()) {
                if (ActivityLevel.isLow(leak.activity!!)) {
                    lowActivityDuration += DBManager.instance.getWetTimeFor(leak)
                } else {
                    mediumHighActivityDuration += DBManager.instance.getWetTimeFor(leak)
                }
            }
            return if (mediumHighActivityDuration > lowActivityDuration) {
                ProfileManager.TargetFibersValues.Fast
            } else if (lowActivityDuration > mediumHighActivityDuration) {
                ProfileManager.TargetFibersValues.Slow
            } else {
                ProfileManager.TargetFibersValues.Both
            }
        } ?: run {
            return TrainingManager.calculateTargetFibersFromAnswers()
        }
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

    fun calculateVideosIfNecessary(){
        for (week in getTrainingWeek() downTo 1) {
            val cycle = week - 1
            when (didDetectLeaksFor(cycle)) {
                true -> {
                    ProfileManager.instance.get(ProfileInfo.PersonalizedVideos()).takeIf { it.isNotEmpty() }?.run {
                        if (this.find { it.week == week } == null) {
                            calculatePersonalizedVideosFor(week)
                        }
                    } ?: calculatePersonalizedVideosFor(week)
                }
                false -> {
                    ProfileManager.instance.get(ProfileInfo.PersonalizedVideos()).takeIf { it.isNotEmpty() }?.run {
                        if (this.find { it.week == week } == null) {
                            calculateStandardVideosFor(week)
                        }
                    } ?: calculateStandardVideosFor(week)
                }
            }
        }
    }

    private fun calculateStandardVideosFor(week: Int){
        val standardVideosCodesList = mutableListOf<StandardVideoJsonInfo>()
        val cycle = week-1
        val fibers = (calculateTargetFibersFor(cycle))

        fun <T> Array<T>.filterStandardVideos(fiber: ProfileManager.TargetFibersValues){
            (this.filterIsInstance<VideoExerciseIntervals.WeekVideo>()).filter {
                it.week <= week
            }.run {
                for (interval in this){
                    for (code in interval.videos){
                        val video = StandardVideoJsonInfo(code, interval.week, fiber.name)
                        if (!standardVideosCodesList.contains(video)) {
                            standardVideosCodesList.add(video)
                        }
                    }
                }
            }
        }

        VideoExerciseIntervals.StandardVideo.values().filterStandardVideos(fibers)
        ProfileManager.instance.set(ProfileInfo.StandardVideos(), standardVideosCodesList)
    }

    private fun calculatePersonalizedVideosFor(week: Int){
        val personalizedVideosCodesList = mutableListOf<PersonalizedVideoJsonInfo>()
        val cycle = week-1
        val fibers = (calculateTargetFibersFor(cycle))

        fun <T> Array<T>.filterPersonalizedVideos(){
            (this.filterIsInstance<VideoExerciseIntervals.WeekVideo>()).filter {
                it.week <= getTrainingWeek()
            }.run {
                for (interval in this){
                    for (code in interval.videos){
                        val video = PersonalizedVideoJsonInfo(code, interval.week)
                        if (!personalizedVideosCodesList.contains(video)){
                            personalizedVideosCodesList.add(video)
                        }
                    }
                }
            }
        }

        when (fibers){
            ProfileManager.TargetFibersValues.Slow -> {
                VideoExerciseIntervals.PersonalizedVideo.Slow.values().filterPersonalizedVideos()
            }
            ProfileManager.TargetFibersValues.Fast -> {
                VideoExerciseIntervals.PersonalizedVideo.Fast.values().filterPersonalizedVideos()
            }
            ProfileManager.TargetFibersValues.Both -> {
                VideoExerciseIntervals.PersonalizedVideo.Slow.values().filterPersonalizedVideos()
                VideoExerciseIntervals.PersonalizedVideo.Fast.values().filterPersonalizedVideos()
            }
        }

        ProfileManager.instance.set(ProfileInfo.PersonalizedVideos(), personalizedVideosCodesList)
    }

    fun getStandardVideoExercises(new: Boolean) : List<VideoExercise> {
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

        val videosList = mutableListOf<VideoExercise>()
        ProfileManager.instance.get(ProfileInfo.StandardVideos()).takeIf { it.isNotEmpty() }?.run {
            val videosString = App.context().assets.open(SettingsManager.instance.get(Setting.StringType.ExercisesStandardJsonUri)).bufferedReader(Charsets.UTF_8).use {
                it.readText()
            }
            val videosArray: JSONArray = try {
                JSONArray(videosString)
            } catch (e: JSONException){
                e.printStackTrace()
                return videosList
            }

            for (savedVideo in this){
                savedVideo.takeIf {
                    if (new) savedVideo.week == getTrainingWeek() else savedVideo.week < getTrainingWeek()
                }?.run {
                    for (index in 0 until videosArray.length()){
                        val videoObject = videosArray[index] as JSONObject
                        if (videoObject.getString("code") == savedVideo.code){
                            val video = VideoExercise(
                                    videoObject.getString("code"),
                                    videoObject.getString("title"),
                                    videoObject.getString(getDescriptionKey(videoObject, calculateTargetFibersFor(getTrainingWeek() - 1))),
                                    videoObject.getString("link"),
                                    videoObject.getString("thumb"),
                                    savedVideo.week
                            )
                            videosList.add(video)
                        }
                    }
                }
            }
        }
        return videosList
    }

    fun getPersonalizedVideoExercises(new: Boolean) : List<VideoExercise> {
        val videosList = mutableListOf<VideoExercise>()

        ProfileManager.instance.get(ProfileInfo.PersonalizedVideos()).takeIf { it.isNotEmpty() }?.run {
            val videosString = App.context().assets.open(SettingsManager.instance.get(Setting.StringType.ExercisesPersonalizedJsonUri)).bufferedReader(Charsets.UTF_8).use {
                it.readText()
            }
            val videosArray = try {
                JSONArray(videosString)
            } catch (e: JSONException){
                e.printStackTrace()
                return videosList
            }

            for (savedVideo in this){
                savedVideo.takeIf {
                    if (new) savedVideo.week == getTrainingWeek() else savedVideo.week < getTrainingWeek()
                }?.run {
                    for (index in 0 until videosArray.length()){
                        val videoObject = videosArray[index] as JSONObject
                        if (videoObject.getString("code") == savedVideo.code){
                            val video = VideoExercise(
                                    videoObject.getString("code"),
                                    videoObject.getString("title"),
                                    videoObject.getString("description"),
                                    videoObject.getString("link"),
                                    videoObject.getString("thumb"),
                                    savedVideo.week
                            )
                            videosList.add(video)
                        }
                    }
                }
            }
        }
        return videosList
    }
}