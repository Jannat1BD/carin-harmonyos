package com.lifesensegroup.carin.manager

import com.lifesensegroup.carin.enumeration.*
import com.lifesensegroup.carin.model.*
import com.lifesensegroup.carin.util.addAllIfNotExist
import com.vicpin.krealmextensions.query
import com.vicpin.krealmextensions.save
import org.json.JSONArray
import org.json.JSONException
import org.json.JSONObject

object TrainingManager {

    fun getTrainingWeek() : Int {
        var week = 1
        DBManager.instance.getLastFinishedCycle()?.let { cycle ->
            if (SettingsManager.instance.get(Setting.StringType.SensorName).isNotBlank()){
                week = cycle.number!! + 1
            }
        }
        return week
    }

    private fun didDetectLeaksFor(cycle: Int) : Boolean {
        return DBManager.instance.getCycle(cycle)?.getLeaks()?.isNotEmpty() ?: false
    }

    fun calculateTargetFibersFor(cycle: Int) : ProfileManager.TargetFibersValues {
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
        for (week in 1..getTrainingWeek()){
            if (VideoExerciseReference().query { equalTo("week", week) }.isEmpty()){
                val cycle = week - 1
                when (didDetectLeaksFor(cycle)){
                    true -> calculatePersonalizedVideosFor(week)
                    false -> calculateStandardVideosFor(week)
                }
            }
        }
    }

    private fun calculateStandardVideosFor(week: Int){

        WeeklyVideoExercises.StandardVideo.values().find { it.week == week }?.run {
            for (code in this.videos) {
                val video = VideoExerciseReference(
                        code,
                        week,
                        calculateTargetFibersFor(week - 1).name
                )
                video.save()
            }
        }
/*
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

        WeeklyVideoExercises.StandardVideo.values().find { it.week == week }?.run {
            val videosString = App.context().assets.open(SettingsManager.instance.get(Setting.StringType.ExercisesStandardJsonUri)).bufferedReader(Charsets.UTF_8).use {
                it.readText()
            }
            val videosArray: JSONArray = try {
                JSONArray(videosString)
            } catch (e: JSONException){
                e.printStackTrace()
                return
            }

            for (i in 0 until videosArray.length()){
                val videoObject = videosArray[i] as JSONObject
                if (this.videos.contains(videoObject.getString("code"))){
                    /*val video = VideoExercise(
                            videoObject.getString("code"),
                            videoObject.getString("title"),
                            videoObject.getString(getDescriptionKey(videoObject, calculateTargetFibersFor(getTrainingWeek() - 1))),
                            videoObject.getString("link"),
                            videoObject.getString("thumb"),
                            week
                    )*/
                    val video = VideoExerciseReference(
                            videoObject.getString("code"),
                            week,
                            getDescriptionKey(videoObject, calculateTargetFibersFor(week - 1))
                    )
                    video.save()
                }
            }
        }*/
    }

    private fun calculatePersonalizedVideosFor(week: Int){

        fun getIntervalsFor(week: Int, fibers: ProfileManager.TargetFibersValues) : Array<String> {
            return when (fibers){
                ProfileManager.TargetFibersValues.Slow -> {
                    WeeklyVideoExercises.PersonalizedVideo.Slow.values().find { it.week == week }?.videos ?: arrayOf()
                }
                ProfileManager.TargetFibersValues.Fast -> {
                    WeeklyVideoExercises.PersonalizedVideo.Fast.values().find { it.week == week }?.videos ?: arrayOf()
                }
                ProfileManager.TargetFibersValues.Both -> {
                    val slowVideos = WeeklyVideoExercises.PersonalizedVideo.Slow.values().find { it.week == week }?.videos ?: arrayOf()
                    val fastVideos = WeeklyVideoExercises.PersonalizedVideo.Fast.values().find { it.week == week }?.videos ?: arrayOf()
                    val list = slowVideos.toMutableList()
                    list.addAllIfNotExist(fastVideos.toMutableList())
                    list.toTypedArray()
                }
            }
        }

        for (code in getIntervalsFor(week, calculateTargetFibersFor(week-1))){
            val video = VideoExerciseReference(
                    code,
                    week,
                    null
            )
            video.save()
        }

        /*
        val videosString = App.context().assets.open(SettingsManager.instance.get(Setting.StringType.ExercisesPersonalizedJsonUri)).bufferedReader(Charsets.UTF_8).use {
            it.readText()
        }
        val videosArray = try {
            JSONArray(videosString)
        } catch (e: JSONException){
            e.printStackTrace()
            return
        }

        for (i in 0 until videosArray.length()){
            val videoObject = videosArray[i] as JSONObject
            if (getIntervalsFor(week, calculateTargetFibersFor(week-1)).contains(videoObject.getString("code"))){
                /*val video = VideoExercise(
                        videoObject.getString("code"),
                        videoObject.getString("title"),
                        videoObject.getString("description"),
                        videoObject.getString("link"),
                        videoObject.getString("thumb"),
                        week
                )*/
                val video = VideoExerciseReference(
                        videoObject.getString("code"),
                        week,
                        null
                )
                video.save()
            }
        }*/
    }

    fun getVideoExercises(new: Boolean) : List<VideoExercise> {
        val list = getStandardVideos(new).toMutableList()
        list.addAll(getPersonalisedVideos(new))
        return list
    }

    private fun getStandardVideos(new: Boolean) : List<VideoExercise> {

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

        val videoReferences = VideoExerciseReference().query {
            when (new){
                true -> equalTo("week", getTrainingWeek()).isNotNull("fibers")
                false -> lessThan("week", getTrainingWeek()).isNotNull("fibers")
            }
        }

        val videosString = App.context().assets.open(SettingsManager.instance.get(Setting.StringType.ExercisesStandardJsonUri)).bufferedReader(Charsets.UTF_8).use {
            it.readText()
        }
        val videosArray: JSONArray = try {
            JSONArray(videosString)
        } catch (e: JSONException){
            e.printStackTrace()
            return listOf()
        }

        for (video in videoReferences){
            for (i in 0 until videosArray.length()){
                val videoObject = videosArray[i] as JSONObject
                if (videoObject.getString("code") == video.code){
                    val videoModel = VideoExercise(
                            videoObject.getString("title"),
                            videoObject.getString(getDescriptionKey(videoObject, ProfileManager.TargetFibersValues.valueOf(video.fibers!!))), // I have already checked that "fibers" is not null
                            videoObject.getString("link"),
                            videoObject.getString("thumb"),
                            video.week!!
                    )
                    videos.add(videoModel)
                }
            }
        }
        return videos
    }

    private fun getPersonalisedVideos(new: Boolean) : List<VideoExercise> {

        val videos = mutableListOf<VideoExercise>()

        val videosString = App.context().assets.open(SettingsManager.instance.get(Setting.StringType.ExercisesPersonalizedJsonUri)).bufferedReader(Charsets.UTF_8).use {
            it.readText()
        }
        val videosArray = try {
            JSONArray(videosString)
        } catch (e: JSONException){
            e.printStackTrace()
            return listOf()
        }

        val videoReferences = VideoExerciseReference().query {
            when (new){
                true -> equalTo("week", getTrainingWeek()).isNull("fibers")
                false -> lessThan("week", getTrainingWeek()).isNull("fibers")
            }
        }

        for (video in videoReferences){
            for (i in 0 until videosArray.length()){
                val videoObject = videosArray[i] as JSONObject
                if (videoObject.getString("code") == video.code){
                    val videoModel = VideoExercise(
                            videoObject.getString("title"),
                            videoObject.getString("description"),
                            videoObject.getString("link"),
                            videoObject.getString("thumb"),
                            video.week!!
                    )
                    videos.add(videoModel)
                }
            }
        }
        return videos
    }
}