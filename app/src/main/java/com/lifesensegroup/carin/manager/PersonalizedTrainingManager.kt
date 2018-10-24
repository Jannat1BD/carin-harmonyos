package com.lifesensegroup.carin.manager

import com.lifesensegroup.carin.enumeration.*
import com.lifesensegroup.carin.model.App
import com.lifesensegroup.carin.model.PersonalizedVideoExercise
import com.lifesensegroup.carin.model.StandardVideoExercise
import org.json.JSONArray
import org.json.JSONException
import org.json.JSONObject
import java.lang.Math.abs

class PersonalizedTrainingManager {

    companion object {

        fun getTrainingLevel() : Int {
            return DBManager.instance.getLastFinishedCycle()?.let { cycle ->
                cycle.number!! + 1
            } ?: 1
        }

        private fun didDetectLeaks() : Boolean {
            return DBManager.instance.getLastFinishedCycle()?.getLeaks()?.isNotEmpty() ?: false
        }

        fun calculateTargetFibers(): ProfileManager.TargetFibersValues {
            var lowActivityDuration: Long = 0
            var mediumHighActivityDuration: Long = 0
            DBManager.instance.getLastFinishedCycle()?.takeIf { it.isFinished && it.getLeaks().isNotEmpty() }?.run {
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
                return calculateTargetFibersFromAnswers()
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

                val fibersScoreDifference = abs(slowFibersScore - fastFibersScore)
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

        fun calculateVideoExercises(new: Boolean){
            val standardVideosNumberList = mutableListOf<Triple<Int, String, Boolean>>()
            val personalizedVideoCodeNameList = mutableListOf<Pair<String, Boolean>>()
            val level = getTrainingLevel()
            when (calculateTargetFibers()){
                ProfileManager.TargetFibersValues.Slow -> {
                    when (didDetectLeaks()){
                        true -> {
                            VideoExerciseIntervals.PersonalizedVideo.Slow.values().find {
                                if (new)it.level == level else it.level < level
                            }?.let {
                                for (videoCode in it.videos){
                                    personalizedVideoCodeNameList.add(Pair(videoCode, new))
                                }
                            }
                        }
                        false -> {
                            VideoExerciseIntervals.StandardVideo.values().find {
                                if (new)it.level == level else it.level < level
                            }?.let {
                                for (videoNumber in it.videos){
                                    standardVideosNumberList.add(Triple(videoNumber, ProfileManager.TargetFibersValues.Fast.name, new))
                                }
                            }
                        }
                    }
                }
                ProfileManager.TargetFibersValues.Fast -> {
                    when (didDetectLeaks()){
                        true -> {
                            VideoExerciseIntervals.PersonalizedVideo.Fast.values().find {
                                if (new)it.level == level else it.level < level
                            }?.let {
                                for (videoCode in it.videos){
                                    personalizedVideoCodeNameList.add(Pair(videoCode, new))
                                }
                            }
                        }
                        false -> {
                            VideoExerciseIntervals.StandardVideo.values().find {
                                if (new)it.level == level else it.level < level
                            }?.let {
                                for (videoNumber in it.videos){
                                    standardVideosNumberList.add(Triple(videoNumber, ProfileManager.TargetFibersValues.Fast.name, new))
                                }
                            }
                        }
                    }
                }
                ProfileManager.TargetFibersValues.Both -> {
                    when (didDetectLeaks()){
                        true -> {
                            VideoExerciseIntervals.PersonalizedVideo.Fast.values().find {
                                if (new)it.level == level else it.level < level
                            }?.let {
                                for (videoCode in it.videos){
                                    personalizedVideoCodeNameList.add(Pair(videoCode, new))
                                }
                            }
                            VideoExerciseIntervals.PersonalizedVideo.Slow.values().find {
                                if (new)it.level == level else it.level < level
                            }?.let {
                                for (videoCode in it.videos){
                                    personalizedVideoCodeNameList.add(Pair(videoCode, new))
                                }
                            }
                        }
                        false -> {
                            VideoExerciseIntervals.StandardVideo.values().find {
                                if (new)it.level == level else it.level < level
                            }?.let {
                                for (videoNumber in it.videos){
                                    standardVideosNumberList.add(Triple(videoNumber, ProfileManager.TargetFibersValues.Both.name, new))
                                }
                            }
                        }
                    }
                }
            }

            when (new){
                true -> {
                    ProfileManager.instance.set(ProfileInfo.ListIntStringBooleanType.StandardVideosNew, standardVideosNumberList)
                    ProfileManager.instance.set(ProfileInfo.ListStringBooleanType.PersonalizedVideosNew, personalizedVideoCodeNameList)
                }
                false -> {
                    ProfileManager.instance.set(ProfileInfo.ListIntStringBooleanType.StandardVideosOld, standardVideosNumberList)
                    ProfileManager.instance.set(ProfileInfo.ListStringBooleanType.PersonalizedVideosOld, personalizedVideoCodeNameList)
                }
            }
        }

        fun getStandardVideoExercises(new: Boolean) : List<StandardVideoExercise> {
            val videosList = mutableListOf<StandardVideoExercise>()
            val videosType = if (new) ProfileInfo.ListIntStringBooleanType.StandardVideosNew else ProfileInfo.ListIntStringBooleanType.StandardVideosOld
            ProfileManager.instance.get(videosType)?.let { videosInfo ->
                val videosString = App.context().assets.open(SettingsManager.instance.get(Setting.StringType.ExercisesStandardJsonUri)).bufferedReader(Charsets.UTF_8).use {
                    it.readText()
                }
                val videosArray = try {
                    JSONArray(videosString)
                } catch (e: JSONException){
                    e.printStackTrace()
                    return videosList
                }
                for (element in videosInfo){
                    for (index in 0 until videosArray.length()){
                        val videoObject = videosArray[index] as JSONObject
                        if (element.first == videoObject.getInt("number")){
                            val video = StandardVideoExercise(
                                    videoObject.getInt("number"),
                                    videoObject.getString("title"),
                                    videoObject.getString(getDescriptionKey(videoObject, calculateTargetFibers())),
                                    videoObject.getString("link"),
                                    videoObject.getString("thumb")
                            )
                            videosList.add(video)
                        }
                    }
                }
            }
            return videosList
        }

        private fun getDescriptionKey(video: JSONObject, targetFibersValues: ProfileManager.TargetFibersValues) : String {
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

        fun getPersonalizedVideoExercises(new: Boolean) : List<PersonalizedVideoExercise> {
            val videosList = mutableListOf<PersonalizedVideoExercise>()
            val videosType = if (new) ProfileInfo.ListStringBooleanType.PersonalizedVideosNew else ProfileInfo.ListStringBooleanType.PersonalizedVideosOld
            ProfileManager.instance.get(videosType)?.let { videosInfo ->
                val videosString = App.context().assets.open(SettingsManager.instance.get(Setting.StringType.ExercisesPersonalizedJsonUri)).bufferedReader(Charsets.UTF_8).use {
                    it.readText()
                }
                val videosArray = try {
                    JSONArray(videosString)
                } catch (e: JSONException){
                    e.printStackTrace()
                    return videosList
                }
                for (element in videosInfo){
                    for (index in 0 until videosArray.length()){
                        val videoObject = videosArray[index] as JSONObject
                        if (element.first == videoObject.getString("code_name")){
                            val video = PersonalizedVideoExercise(
                                    videoObject.getInt("number"),
                                    videoObject.getString("title"),
                                    videoObject.getString("code_name"),
                                    videoObject.getString("link"),
                                    videoObject.getString("thumb")
                            )
                            videosList.add(video)
                        }
                    }
                }
            }
            return videosList
        }
    }
}