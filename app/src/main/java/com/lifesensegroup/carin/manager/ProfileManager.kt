package com.lifesensegroup.carin.manager

import android.content.SharedPreferences
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.lifesensegroup.carin.model.App
import com.lifesensegroup.carin.enumeration.ProfileInfo
import com.lifesensegroup.carin.enumeration.LeakDuring
import com.lifesensegroup.carin.enumeration.Question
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

    data class TargetFibers(val slow: Boolean, val fast: Boolean)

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

    fun set(type: ProfileInfo.ListStringBooleanType, value: List<Pair<String, Boolean>>){
        val json = Gson().toJson(value)
        editor.putString(type.value, json)
        editor.apply()
    }

    fun set(type: ProfileInfo.ListIntStringBooleanType, value: List<Triple<Int, String, Boolean>>){
        val json = Gson().toJson(value)
        editor.putString(type.value, json)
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

    fun get(profileInfo: ProfileInfo.ListStringBooleanType) : List<Pair<String, Boolean>>? {
        try {
            prefs.getString(profileInfo.value, profileInfo.default)?.takeIf { it.isNotBlank() }?.let {
                val type = object : TypeToken<List<Pair<String, Boolean>>>(){}.type
                return Gson().fromJson(it, type)
            } ?: return null
        } catch (e: Exception){
            e.printStackTrace()
            return null
        }
    }

    fun get(profileInfo: ProfileInfo.ListIntStringBooleanType) : List<Triple<Int, String, Boolean>>? {
        try {
            prefs.getString(profileInfo.value, profileInfo.default)?.takeIf { it.isNotBlank() }?.let {
                val type = object : TypeToken<List<Triple<Int, String, Boolean>>>(){}.type
                return Gson().fromJson(it, type)
            } ?: return null
        } catch (e: Exception){
            e.printStackTrace()
            return null
        }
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