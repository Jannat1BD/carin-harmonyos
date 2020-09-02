/*
 * Created by Francesco Narese on 03/07/18 08:13
 * Copyright (c) 2018 LifeSense Group. All rights reserved.
 *
 * Last modified on 03/07/18 08:13
 */

package com.lifesensegroup.carin.manager

import android.app.Activity
import android.content.Intent
import android.util.Log
import com.lifesensegroup.carin.BuildConfig
import com.lifesensegroup.carin.enumeration.ProfileInfo
import com.lifesensegroup.carin.enumeration.Setting
import com.lifesensegroup.carin.util.Utils
import com.lifesensegroup.carin.util.mongoDBcalls
import okhttp3.*
import org.bson.Document
import org.jetbrains.anko.doAsync
import org.jetbrains.anko.uiThread
import org.json.JSONArray
import org.json.JSONException
import org.json.JSONObject
import java.util.*


class DataManager {

    private val apiUrl = "https://dashboard.carinwear.com/api/v1/logs"
    private val userBsonObject = Document()
    private val lisLogsBsonObjects: MutableList<Document> = ArrayList()





 //   val jsonArray = JSONArray()

    companion object {
        @JvmStatic
        lateinit var instance: DataManager
    }

    init {
        instance = this
    }

    fun shouldSendLogsToDB(activity: Activity){
        sendJson(activity);

        //SettingsManager.instance.get(Setting.DateType.LastTimeDidSendLogs)?.let {
        //    // I try to send the log to DB every @minimumDays
        //    if (Utils.elapsedDaysBetweenDate(1, it, Date())){
        //        sendJson(activity)
        //    }
       // } ?: sendJson(activity) // I've never sent the logs -> Send them without checking the date difference
    }

    private fun sendJson(activity: Activity){

        val jsonObject = JSONObject()
        try {
            with(jsonObject){
                put("userId", getUUID())
                userBsonObject.put("user_code", getUUID())
                put("person", getUserData())
                put("system", getSystemData())
                put("logs", getLogsData())
            }


            Log.d("user_code", getUUID())

            val mongo = mongoDBcalls();

            if (mongo.callfunction(userBsonObject, lisLogsBsonObjects))
            {
                println("Json sent successfully")
                SettingsManager.instance.set(Setting.DateType.LastTimeDidSendLogs, Date())
                DBManager.instance.deleteAllLogs()

            }


            // TODO: use userBsonObject.putall to put the complete JSON at once!
            callDatabase(apiUrl, jsonObject.toString())

        } catch (e: JSONException){
            e.printStackTrace()
        }
     //   userBsonObject.clear()               // delete mongodb data objects always they are filled again when method is called again
     //   lisLogsBsonObjects.clear()
    }

    private fun getUUID() : String {
        return SettingsManager.instance.get(Setting.StringType.UUID)
    }

    private fun getUserData() : JSONObject {
        val jsonObject = JSONObject()
        try {
            with(jsonObject) {
                put("email", SettingsManager.instance.get(Setting.StringType.Email))
                userBsonObject.put("email", SettingsManager.instance.get(Setting.StringType.Email))
               put("name", null)
                userBsonObject.put("name", null);
                put("surname", null)
                userBsonObject.put("surname", null);
                put("country", ProfileManager.instance.get(ProfileInfo.StringType.Country))
                userBsonObject.put("country", ProfileManager.instance.get(ProfileInfo.StringType.Country));
                put("age", ProfileManager.instance.get(ProfileInfo.IntType.Age))
                userBsonObject.put("age",ProfileManager.instance.get(ProfileInfo.IntType.Age))
                put("weight", ProfileManager.instance.get(ProfileInfo.IntType.Weight))
                userBsonObject.put("weight", ProfileManager.instance.get(ProfileInfo.IntType.Weight))
                put("length", null)
                userBsonObject.put("length", null)
                put("children", null)
                userBsonObject.put("children", null)
                put("urine_loss_period", ProfileManager.instance.get(ProfileInfo.HashMapStringBooleanType.UrineLossPeriod)?.let {
                    ProfileManager.UrineLossPeriod(it).toString() })
                userBsonObject.put("urine_loss_period", ProfileManager.instance.get(ProfileInfo.HashMapStringBooleanType.UrineLossPeriod)?.let {
                    ProfileManager.UrineLossPeriod(it).toString() })
                put("life_impact", null)
                userBsonObject.put("life_impact", null)
                put("targetFibers", ProfileManager.instance.get(ProfileInfo.StringType.TargetFibers))
                userBsonObject.put("targetFibers", ProfileManager.instance.get(ProfileInfo.StringType.TargetFibers))
            }
        } catch (e: JSONException){
            e.printStackTrace()
        }
        return jsonObject
    }

    private fun getSystemData() : JSONObject{
        val jsonObject = JSONObject()
        try {
            with(jsonObject){
                put("app_version_code", BuildConfig.VERSION_CODE)
                userBsonObject.put("app_version_code", BuildConfig.VERSION_CODE)
                put("app_version_name", BuildConfig.VERSION_NAME)
                userBsonObject.put("app_version_name", BuildConfig.VERSION_NAME)
                put("sensor_fw_version", 0)
                userBsonObject.put("sensor_fw_version", 0)
                put("sensor_mac_address", SettingsManager.instance.get(Setting.StringType.SensorAddress))
                userBsonObject.put("sensor_mac_address", SettingsManager.instance.get(Setting.StringType.SensorAddress))
            }
        } catch (e: JSONException){
            e.printStackTrace()
        }
        return jsonObject
    }

    private fun getLogsData() : JSONArray {
        val jsonArray = JSONArray()
        for (entry in DBManager.instance.getDBEntries()){
            try {
                val jsonObject = JSONObject()
                with(jsonObject){
                    put("type", entry.type)
                  //  logsBsonObject.put("type", entry.type)
                    put("value", entry.value)
                  //  logsBsonObject.put("value", entry.value)
                    put("date", entry.date)
                  //  logsBsonObject.put("date", entry.date)
                    put("extra_info", entry.extraInfo)
                  //  logsBsonObject.put("extra_info", entry.extraInfo)
                }
                jsonArray.put(jsonObject)
                val logsBsonObject = Document()
                logsBsonObject.putAll( Document.parse(jsonObject.toString()));
                logsBsonObject.put("user_id","") // create this field here, but will be filled in the realm/stitch remote function
                lisLogsBsonObjects.add(logsBsonObject);

            } catch (e: JSONException){
                e.printStackTrace()
            }
        }
        return jsonArray
    }

    private fun callDatabase(url: String, json: String){
        var response: Response
        var result: String
        val client = OkHttpClient()
        val mediaType = MediaType.parse("application/json; charset=utf-8")
        val requestBody = RequestBody.create(mediaType, json)
        doAsync {
            try {
                val request = Request.Builder()
                    .url(url)
                    .addHeader("Accept", "application/json")
                    .addHeader("Content-type", "application/json")
                    .addHeader("Authorization", "Basic YXBpQGxpZmVzZW5zZS1ncm91cC5jb206Y0ByaW5Jc09uVGhlQ2xvdWQk")
                    .post(requestBody)
                    .build()
                response = client.newCall(request).execute()
                result = response.body().toString()

                if (response.message() != "OK"){
                    Log.d("Server response", result)
                    println("Error sending json")
                    return@doAsync
                }
            } catch (e: Exception){
                e.printStackTrace()
                return@doAsync
            }
            uiThread {
                Log.d("Server response", result)
                println("Json sent successfully")
                SettingsManager.instance.set(Setting.DateType.LastTimeDidSendLogs, Date())
                DBManager.instance.deleteAllLogs()
            }
        }
    }
}