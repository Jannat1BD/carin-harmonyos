package com.lifesensegroup.carin.manager

import com.lifesensegroup.carin.enumeration.ActivityLevel
import com.lifesensegroup.carin.enumeration.LeakDuring
import com.lifesensegroup.carin.enumeration.ProfileInfo
import com.lifesensegroup.carin.enumeration.VideoExerciseIntervals
import org.json.JSONArray
import org.json.JSONObject
import java.lang.Math.abs

class PersonalizedTrainingManager {

    companion object {

        private fun getTrainingLevel() : Int {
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

        fun calculateVideoExercises(){
            val standardVideosNumberList = mutableListOf<Pair<Int, String>>()
            val personalizedVideoCodeNameList = mutableListOf<String>()
            val level = getTrainingLevel()
            when (calculateTargetFibers()){
                ProfileManager.TargetFibersValues.Slow -> {
                    when (didDetectLeaks()){
                        true -> {
                            VideoExerciseIntervals.PersonalizedVideo.Slow.values().find {
                                it.level == level
                            }?.let {
                                personalizedVideoCodeNameList.addAll(it.videos)
                            }
                        }
                        false -> {
                            VideoExerciseIntervals.StandardVideo.values().find {
                                it.level == level
                            }?.let {
                                it.videos.map { number ->
                                    standardVideosNumberList.add(Pair(number, ProfileManager.TargetFibersValues.Slow.name))
                                }
                            }
                        }
                    }

                }
                ProfileManager.TargetFibersValues.Fast -> {
                    when (didDetectLeaks()){
                        true -> {
                            VideoExerciseIntervals.PersonalizedVideo.Fast.values().find {
                                it.level == level
                            }?.let {
                                personalizedVideoCodeNameList.addAll(it.videos)
                            }
                        }
                        false -> {
                            VideoExerciseIntervals.StandardVideo.values().find {
                                it.level == level
                            }?.let {
                                it.videos.map { number ->
                                    standardVideosNumberList.add(Pair(number, ProfileManager.TargetFibersValues.Fast.name))
                                }
                            }
                        }
                    }
                }
                ProfileManager.TargetFibersValues.Both -> {
                    when (didDetectLeaks()){
                        true -> {
                            VideoExerciseIntervals.PersonalizedVideo.Fast.values().find {
                                it.level == level
                            }?.let {
                                personalizedVideoCodeNameList.addAll(it.videos)
                            }
                            VideoExerciseIntervals.PersonalizedVideo.Slow.values().find {
                                it.level == level
                            }?.let {
                                personalizedVideoCodeNameList.addAll(it.videos)
                            }
                        }
                        false -> {
                            VideoExerciseIntervals.StandardVideo.values().find {
                                it.level == level
                            }?.let {
                                it.videos.map { number ->
                                    standardVideosNumberList.add(Pair(number, ProfileManager.TargetFibersValues.Both.name))
                                }
                            }
                        }
                    }
                }
            }
            // todo save all this stuff somewhere, maybe

        }

        private fun createJsonFile(standardVideos: List<Pair<Int, String>>, personalizedVideos: List<String>){
            val json = JSONArray()
            for (level in 1..getTrainingLevel()){
                val levelObject = JSONObject()


            }
        }
    }
}