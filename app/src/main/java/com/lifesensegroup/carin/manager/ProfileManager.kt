package com.lifesensegroup.carin.manager

import android.annotation.SuppressLint
import android.content.Context
import android.content.SharedPreferences
import com.lifesensegroup.carin.model.App
import kotlin.math.abs

class ProfileManager {

    private val USER_INFO_PREFS = "com.lifesensegroup.carin.userinfos"

    private lateinit var prefs: SharedPreferences
    private lateinit var editor: SharedPreferences.Editor

    init {
        instance=this
    }
    companion object {
        @JvmStatic
        lateinit var instance: ProfileManager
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

    enum class InfoType(val value: String) {
        Age("age"),
        Weight("weight"),
        TargetFibers("targetFibers"),
        UrineLossPeriod("urineLossPeriod")
    }

    fun set(value: Int, type: InfoType){
        editor.putInt(type.value, value)
        editor.apply()
    }

    fun getIntFor(type: InfoType): Int {
        return prefs.getInt(type.value, 0)
    }

    fun set(value: String, type: InfoType){
        editor.putString(type.value, value)
        editor.apply()
    }

    fun getStringFor(type: InfoType): String {
        return prefs.getString(type.value, "")
    }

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