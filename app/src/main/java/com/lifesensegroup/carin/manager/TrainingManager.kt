package com.lifesensegroup.carin.manager

import com.lifesensegroup.carin.enumeration.*
import com.lifesensegroup.carin.model.App
import com.lifesensegroup.carin.model.PersonalizedVideoExercise
import com.lifesensegroup.carin.model.StandardVideoExercise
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
        for (level in getTrainingWeek() downTo 1) {
            val cycle = level - 1
            when (didDetectLeaksFor(cycle)) {
                true -> {
                    ProfileManager.instance.get(ProfileInfo.ListStringIntType.PersonalizedVideos)?.run {
                        if (this.find { it.second == level } == null) {
                            calculatePersonalizedVideosFor(level)
                        }
                    } ?: calculatePersonalizedVideosFor(level)
                }
                false -> {
                    ProfileManager.instance.get(ProfileInfo.ListIntStringIntType.StandardVideos)?.run {
                        if (this.find { it.third == level } == null) {
                            calculateStandardVideosFor(level)
                        }
                    } ?: calculateStandardVideosFor(level)
                }
            }
        }
    }

    private fun calculateStandardVideosFor(level: Int){
        val standardVideosNumberList = mutableListOf<Triple<Int, String, Int>>()
        val cycle = level-1
        val fibers = (calculateTargetFibersFor(cycle))

        fun <T> Array<T>.filterStandardVideosForLevel(fiber: ProfileManager.TargetFibersValues){
            (this.filterIsInstance<VideoExerciseIntervals.WeekStandardVideo>()).filter {
                it.week <= level
            }.run {
                for (interval in this){
                    for (videoNumber in interval.videos){
                        standardVideosNumberList.add(Triple(videoNumber, fiber.name, interval.week))
                    }
                }
            }
        }

        VideoExerciseIntervals.StandardVideo.values().filterStandardVideosForLevel(fibers)
        ProfileManager.instance.set(ProfileInfo.ListIntStringIntType.StandardVideos, standardVideosNumberList)
    }

    private fun calculatePersonalizedVideosFor(level: Int){
        val personalizedVideoCodeNameList = mutableListOf<Pair<String, Int>>()
        val cycle = level-1
        val fibers = (calculateTargetFibersFor(cycle))

        fun <T> Array<T>.filterPersonalizedVideosForLevel(){
            (this.filterIsInstance<VideoExerciseIntervals.WeekPersonalizedVideo>()).filter {
                it.week <= getTrainingWeek()
            }.run {
                for (interval in this){
                    for (videoCode in interval.videos){
                        val video = Pair(videoCode, interval.week)
                        if (!personalizedVideoCodeNameList.contains(video)){
                            personalizedVideoCodeNameList.add(video)
                        }
                    }
                }
            }
        }

        when (fibers){
            ProfileManager.TargetFibersValues.Slow -> {
                VideoExerciseIntervals.PersonalizedVideo.Slow.values().filterPersonalizedVideosForLevel()
            }
            ProfileManager.TargetFibersValues.Fast -> {
                VideoExerciseIntervals.PersonalizedVideo.Fast.values().filterPersonalizedVideosForLevel()
            }
            ProfileManager.TargetFibersValues.Both -> {
                VideoExerciseIntervals.PersonalizedVideo.Slow.values().filterPersonalizedVideosForLevel()
                VideoExerciseIntervals.PersonalizedVideo.Fast.values().filterPersonalizedVideosForLevel()
            }
        }

        ProfileManager.instance.set(ProfileInfo.ListStringIntType.PersonalizedVideos, personalizedVideoCodeNameList)
    }

    fun getStandardVideoExercises(new: Boolean) : List<StandardVideoExercise> {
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

        val videosList = mutableListOf<StandardVideoExercise>()
        ProfileManager.instance.get(ProfileInfo.ListIntStringIntType.StandardVideos)?.let { savedVideos ->

            val filteredWeekIntervals = VideoExerciseIntervals.StandardVideo.values().filter {
                if (new)it.week == getTrainingWeek() else it.week < getTrainingWeek()
            }

            val filteredSavedVideos = savedVideos.filter {
                it.third in filteredWeekIntervals.map { interval -> interval.week }.toIntArray()
            }

            val videosString = App.context().assets.open(SettingsManager.instance.get(Setting.StringType.ExercisesStandardJsonUri)).bufferedReader(Charsets.UTF_8).use {
                it.readText()
            }
            val videosArray = try {
                JSONArray(videosString)
            } catch (e: JSONException){
                e.printStackTrace()
                return videosList
            }

            for (savedVideo in filteredSavedVideos){
                for (index in 0 until videosArray.length()){
                    val videoObject = videosArray[index] as JSONObject
                    if (videoObject.getInt("number") == savedVideo.first){
                        val video = StandardVideoExercise(
                                videoObject.getInt("number"),
                                videoObject.getString("title"),
                                videoObject.getString(getDescriptionKey(videoObject, calculateTargetFibersFor(getTrainingWeek()-1))),
                                videoObject.getString("link"),
                                videoObject.getString("thumb"),
                                savedVideo.third
                        )
                        videosList.add(video)
                    }
                }
            }
        }
        return videosList
    }

    fun getPersonalizedVideoExercises(new: Boolean) : List<PersonalizedVideoExercise> {
        val videosList = mutableListOf<PersonalizedVideoExercise>()
        ProfileManager.instance.get(ProfileInfo.ListStringIntType.PersonalizedVideos)?.let { savedVideos ->

            val filteredFastWeekIntervals = VideoExerciseIntervals.PersonalizedVideo.Fast.values().filter {
                if (new)it.week == getTrainingWeek() else it.week < getTrainingWeek()
            }
            val filteredSlowWeekIntervals = VideoExerciseIntervals.PersonalizedVideo.Slow.values().filter {
                if (new)it.week == getTrainingWeek() else it.week < getTrainingWeek()
            }

            val filteredSavedVideos = savedVideos.filter {

                it.second in filteredSlowWeekIntervals.map { interval -> interval.week }.toIntArray() ||
                        it.second in filteredFastWeekIntervals.map { interval -> interval.week }.toIntArray()
            }

            val videosString = App.context().assets.open(SettingsManager.instance.get(Setting.StringType.ExercisesPersonalizedJsonUri)).bufferedReader(Charsets.UTF_8).use {
                it.readText()
            }
            val videosArray = try {
                JSONArray(videosString)
            } catch (e: JSONException){
                e.printStackTrace()
                return videosList
            }

            for (savedVideo in filteredSavedVideos){
                for (index in 0 until videosArray.length()){
                    val videoObject = videosArray[index] as JSONObject
                    if (videoObject.getString("code_name") == savedVideo.first){
                        val video = PersonalizedVideoExercise(
                                videoObject.getInt("number"),
                                videoObject.getString("title"),
                                videoObject.getString("code_name"),
                                videoObject.getString("thumb"),
                                videoObject.getString("link"),
                                savedVideo.second
                        )
                        videosList.add(video)
                    }
                }
            }
        }
        return videosList
    }

    private fun JSONArray.filterStandardVideos(new: Boolean) : JSONArray {
        val filteredArray = JSONArray()
        for (index in 0 until this.length()){
            val videoObject = this[index] as JSONObject
            val level = videoObject.getInt("week")
            if (new){
                if (level == getTrainingWeek()){
                    filteredArray.put(videoObject)
                }
            } else {
                if (level < getTrainingWeek()){
                    filteredArray.put(videoObject)
                }
            }
        }
        return filteredArray
    }
}