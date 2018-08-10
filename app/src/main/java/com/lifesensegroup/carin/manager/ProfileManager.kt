package com.lifesensegroup.carin.manager

import android.annotation.SuppressLint
import android.content.SharedPreferences
import com.lifesensegroup.carin.model.App
import com.lifesensegroup.carin.enumeration.ProfileInfo
import kotlin.math.abs

class ProfileManager {

    private val USER_INFO_PREFS = "com.lifesensegroup.carin.userinfos"

    private lateinit var prefs: SharedPreferences
    private lateinit var editor: SharedPreferences.Editor

    companion object {
        @JvmStatic
        val instance = ProfileManager()
    }

    enum class LeakDuring {
        Sleeping,
        Sneezing,
        Exercising,
        StayingStill
    }

    enum class TargetFibersValues {
        Slow,
        Fast,
        Both
    }

    data class TargetFibers(val slow: Boolean, val fast: Boolean)

    @SuppressLint("CommitPrefEdits")
    fun initPrefs() {
        prefs = App.context().getSharedPreferences(USER_INFO_PREFS, 0)
        editor = prefs.edit()
        editor.apply()
    }

    //// SET
    fun set(type: ProfileInfo.IntType, value: Int){
        editor.putInt(type.value, value)
        editor.apply()
    }

    fun set(type: ProfileInfo.StringType, value: String){
        editor.putString(type.value, value)
        editor.apply()
    }

    //// GET
    fun get(profileInfo: ProfileInfo.IntType) : Int {
        return prefs.getInt(profileInfo.value, profileInfo.default)
    }

    fun get(profileInfo: ProfileInfo.StringType) : String {
        return prefs.getString(profileInfo.value, profileInfo.default)
    }

    ///////
    fun calculateFibersType(answers: HashMap<LeakDuring, Boolean>) : TargetFibers {

        val targetFibers: TargetFibers

        var slowFibersScore = 0
        var fastFibersScore = 0

        if (answers[LeakDuring.Sleeping]!!){
            slowFibersScore += 1
        }
        if (answers[LeakDuring.Sneezing]!!){
            fastFibersScore += 1
        }
        if (answers[LeakDuring.Exercising]!!){
            slowFibersScore += 1
            fastFibersScore += 1
        }
        if (answers[LeakDuring.StayingStill]!!){
            slowFibersScore += 1
        }

        val fibersScoreDifference = abs(slowFibersScore - fastFibersScore)
        if (fibersScoreDifference <= 1 && (slowFibersScore != 0 && fastFibersScore != 0)){
            targetFibers = TargetFibers(true, true)
        } else {
            if (slowFibersScore > fastFibersScore){
                targetFibers = TargetFibers(true, false)
            } else {
                targetFibers = TargetFibers(false, true)
            }
        }

        return targetFibers
    }

    data class UrineLossPeriod(private val leakDuring: HashMap<ProfileManager.LeakDuring, Boolean>){
        override fun toString(): String {
            val stringBuilder = StringBuilder()
            var firstItem = true

            for (item in leakDuring){
                if (item.value){
                    if (!firstItem){
                        stringBuilder.append(", ")
                    }
                    stringBuilder.append(item.key.name)
                    firstItem = false
                }
            }
            return stringBuilder.toString()
        }
    }
}