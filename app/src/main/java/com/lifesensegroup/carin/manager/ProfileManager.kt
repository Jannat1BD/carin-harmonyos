package com.lifesensegroup.carin.manager

import android.annotation.SuppressLint
import android.content.SharedPreferences
import android.util.Log
import com.lifesensegroup.carin.model.App
import com.lifesensegroup.carin.enumeration.ProfileInfo
import com.lifesensegroup.carin.enumeration.LeakDuring
import com.lifesensegroup.carin.enumeration.Question
import org.json.JSONException
import org.json.JSONObject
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

//        val instance = ProfileManager()
        val VERSION = 1

        lateinit var instance: ProfileManager
    }

//    companion object {
//        @JvmStatic
//        val instance = ProfileManager()
//        val VERSION = 1
//    }

//    enum class LeakDuring {
//        Sleeping,
//        Sneezing,
//        Exercising,
//        StayingStill
////        val instance = ProfileManager()
////        val VERSION = 1
//    }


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
//    enum class InfoType(val value: String) {
//        Age("age"),
//        Weight("weight"),
//        TargetFibers("targetFibers"),
//        UrineLossPeriod("urineLossPeriod")
//    }






    fun migrate(){
        if (get(ProfileInfo.IntType.PROFILE_VERSION) < 1){
            SettingsManager.instance.set(Question.Birthday, prefs.getInt("age", 0) != 0)
            SettingsManager.instance.set(Question.Weight, prefs.getInt("weight", 0) != 0)
            SettingsManager.instance.set(Question.LeakPeriod, prefs.getString("urineLossPeriod", "") != "")
        }

        set(ProfileInfo.IntType.PROFILE_VERSION, VERSION)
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

    fun set(type: ProfileInfo.HashMapStringBooleanType, value: HashMap<LeakDuring, Boolean>){
        Log.d("hashmap", value.toString())
        editor.putString(type.value, value.toString())
        editor.apply()
    }



    //// GET
    fun get(profileInfo: ProfileInfo.IntType) : Int {
        return try { prefs.getInt(profileInfo.value, profileInfo.default) }
        catch (e: ClassCastException){
            e.printStackTrace()
            profileInfo.default
        }
    }

    fun get(profileInfo: ProfileInfo.StringType) : String {
        return try { prefs.getString(profileInfo.value, profileInfo.default) }
        catch (e: ClassCastException){
            e.printStackTrace()
            profileInfo.default
        }
    }

    fun get(profileInfo: ProfileInfo.HashMapStringBooleanType) : HashMap<LeakDuring, Boolean>? {
        val outputMap = HashMap<LeakDuring, Boolean>()
        try {
            prefs.getString(profileInfo.value, "").takeIf { it.isNotBlank() }?.let {
                val jsonObject = JSONObject(it)
                for (key in jsonObject.keys()){
                    val value = jsonObject.getBoolean(key)
                    outputMap[LeakDuring.valueOf(key)] = value
                }
            } ?: return null
        } catch (e: JSONException){
            e.printStackTrace()
            return null
        }
        return outputMap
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

    data class UrineLossPeriod(private val leakDuring: HashMap<LeakDuring, Boolean>){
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