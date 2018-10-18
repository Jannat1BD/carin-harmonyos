package com.lifesensegroup.carin.manager

import com.lifesensegroup.carin.enumeration.ActivityLevel
import com.lifesensegroup.carin.enumeration.LeakDuring
import com.lifesensegroup.carin.enumeration.ProfileInfo
import java.lang.Math.abs

class PersonalizedTrainingManager {

    companion object {
        fun calculateTargetFibersFromLeaks(): ProfileManager.TargetFibersValues {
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
                if (mediumHighActivityDuration > lowActivityDuration) {
                    return ProfileManager.TargetFibersValues.Fast
                } else if (lowActivityDuration > mediumHighActivityDuration) {
                    return ProfileManager.TargetFibersValues.Slow
                } else {
                    return ProfileManager.TargetFibersValues.Both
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
                if (fibersScoreDifference <= 1 && (slowFibersScore != 0 && fastFibersScore != 0)) {
                    targetFibers = ProfileManager.TargetFibersValues.Both
                } else {
                    if (slowFibersScore > fastFibersScore) {
                        targetFibers = ProfileManager.TargetFibersValues.Slow
                    } else {
                        targetFibers = ProfileManager.TargetFibersValues.Fast
                    }
                }
            }
            return targetFibers
        }
    }
}