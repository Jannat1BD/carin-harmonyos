/*
 * Created by Francesco Narese on 03/07/18 08:13
 * Copyright (c) 2018 LifeSense Group. All rights reserved.
 *
 * Last modified on 03/07/18 08:13
 */

package com.lifesensegroup.carin.manager

import com.lifesensegroup.carin.BuildConfig
import com.lifesensegroup.carin.model.App
import com.lifesensegroup.carin.model.DBEntry
import com.lifesensegroup.carin.util.Setting
import com.lifesensegroup.carin.util.Utils
import org.json.JSONArray
import org.json.JSONException
import org.json.JSONObject
import java.io.BufferedReader
import java.io.IOException
import java.io.InputStream
import java.io.InputStreamReader
import java.security.cert.X509Certificate
import java.util.*
import javax.net.ssl.TrustManager
import javax.net.ssl.X509TrustManager

class DataManagerNew {

    companion object {
        lateinit var instance: DataManagerNew
    }

    init {
        instance = this
    }

    fun shouldSendLogsToDB(){
        SettingsManager.instance.get(Setting.DateType.LastTimeDidSendLogs)?.let {
            if (Utils.elapsedDaysBetweenDate(1, it, Date())){
                sendJson()
            }
        } ?: sendJson()
    }

    private fun sendJson(){
        val jsonObject = JSONObject()
        try {
            with(jsonObject){
                put("userId", getUUID())
                put("person", getUserData())
                put("system", getSystemData())
                put("logs", getLogsData())
            }
        } catch (e: JSONException){
            e.printStackTrace()
        }
    }

    private fun getUUID() : String {
        return SettingsManager.instance.get(Setting.StringType.UUID)
    }

    private fun getUserData() : JSONObject {
        val jsonObject = JSONObject()
        try {
            with(jsonObject) {
                put("email", SettingsManager.instance.get(Setting.StringType.Email))
                put("name", null)
                put("surname", null)
                put("country", App.context().resources.configuration.locale.country)
                put("age", ProfileManager.instance.getIntFor(ProfileManager.InfoType.Age))
                put("weight", ProfileManager.instance.getIntFor(ProfileManager.InfoType.Weight))
                put("length", null)
                put("children", null)
                put("urine_loss_period", ProfileManager.instance.getStringFor(ProfileManager.InfoType.UrineLossPeriod))
                put("life_impact", null)
                put("targetFibers", ProfileManager.instance.getStringFor(ProfileManager.InfoType.TargetFibers))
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
                put("app_verion_name", BuildConfig.VERSION_NAME)
                put("sensor_fw_version", 0)
            }
        } catch (e: JSONException){
            e.printStackTrace()
        }
        return jsonObject
    }

    private fun getLogsData() : JSONArray {
        val jsonArray = JSONArray()
        for (entry : DBEntry in DBManager.instance.getDBEntries()){
            try {
                val jsonObject = JSONObject()
                with(jsonObject){
                    put("type", entry.type)
                    put("value", entry.value)
                    put("date", entry.date)
                    put("extra_info", entry.extraInfo)
                }
                jsonArray.put(jsonObject)
            } catch (e: JSONException){
                e.printStackTrace()
            }
        }
        return jsonArray
    }

    @Throws(IOException::class)
    private fun convertInputStreamToString(inputStream: InputStream) : String {
        val bufferedReader = BufferedReader(InputStreamReader(inputStream))
        var line = bufferedReader.readLine()
        var result = ""
        while (line != null){
            result += line
            line = bufferedReader.readLine()
        }
        inputStream.close()
        return result
    }
}