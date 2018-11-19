package com.lifesensegroup.carin.manager

import android.content.SharedPreferences
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.lifesensegroup.carin.model.App
import com.lifesensegroup.carin.enumeration.ProfileInfo
import com.lifesensegroup.carin.enumeration.LeakDuring
import com.lifesensegroup.carin.enumeration.Question
import com.lifesensegroup.carin.model.PersonalizedVideoJsonInfo
import com.lifesensegroup.carin.model.StandardVideoJsonInfo
import org.json.JSONException
import org.json.JSONObject
import java.lang.Exception

class ProfileManager {

    private val USER_INFO_PREFS = "com.lifesensegroup.carin.userinfos"

    private lateinit var prefs: SharedPreferences
    private lateinit var editor: SharedPreferences.Editor

    companion object {
        @JvmStatic
        val instance = ProfileManager()
        val VERSION = 1
    }

    enum class TargetFibersValues {
        Slow,
        Fast,
        Both
    }

    fun initPrefs() {
        prefs = App.context().getSharedPreferences(USER_INFO_PREFS, 0)
        editor = prefs.edit()
        editor.apply()
    }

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
        editor.putString(type.value, value.toString())
        editor.apply()
    }

    fun set(type: ProfileInfo.StandardVideos, value: List<StandardVideoJsonInfo>){
        editor.putString(type.value, Gson().toJson(value))
        editor.apply()
    }

    fun set(type: ProfileInfo.PersonalizedVideos, value: List<PersonalizedVideoJsonInfo>) {
        editor.putString(type.value, Gson().toJson(value))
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
        return try { prefs.getString(profileInfo.value, profileInfo.default) ?: "" }
        catch (e: ClassCastException){
            e.printStackTrace()
            profileInfo.default
        }
    }

    fun get(profileInfo: ProfileInfo.HashMapStringBooleanType) : HashMap<LeakDuring, Boolean>? {
        val outputMap = HashMap<LeakDuring, Boolean>()
        try {
            prefs.getString(profileInfo.value, profileInfo.default)?.takeIf { it.isNotBlank() }?.let {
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

    fun get(profileInfo: ProfileInfo.StandardVideos) : List<StandardVideoJsonInfo> {
        var list = mutableListOf<StandardVideoJsonInfo>()
        try {
            prefs.getString(profileInfo.value, profileInfo.default)?.takeIf { it.isNotBlank() }?.let {
                val type = object : TypeToken<List<StandardVideoJsonInfo>>(){}.type
                list = Gson().fromJson(it, type)
            }
        } catch (e: Exception){
            e.printStackTrace()
        }
        return list
    }

    fun get(profileInfo: ProfileInfo.PersonalizedVideos) : List<PersonalizedVideoJsonInfo> {
        var list = mutableListOf<PersonalizedVideoJsonInfo>()
        try {
            prefs.getString(profileInfo.value, profileInfo.default)?.takeIf { it.isNotBlank() }?.let {
                val type = object : TypeToken<List<PersonalizedVideoJsonInfo>>(){}.type
                list = Gson().fromJson(it, type)
            }
        } catch (e: Exception){
            e.printStackTrace()
        }
        return list
    }

    // OTHER
    fun add(type: ProfileInfo.StandardVideos, value: List<StandardVideoJsonInfo>){
        val list = get(ProfileInfo.StandardVideos()).toMutableList()
        list.addAll(value)
        editor.putString(type.value, Gson().toJson(list))
        editor.apply()
    }

    fun add(type: ProfileInfo.PersonalizedVideos, value: List<PersonalizedVideoJsonInfo>) {
        val list = get(ProfileInfo.PersonalizedVideos()).toMutableList()
        list.addAll(value)
        editor.putString(type.value, Gson().toJson(list))
        editor.apply()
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