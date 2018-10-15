/*
 * Created by Francesco Narese on 03/07/18 08:13
 * Copyright (c) 2018 LifeSense Group. All rights reserved.
 *
 * Last modified on 03/07/18 08:13
 */

package com.lifesensegroup.carin.manager

import android.util.Log
import com.lifesensegroup.carin.BuildConfig
import com.lifesensegroup.carin.enumeration.ProfileInfo
import com.lifesensegroup.carin.model.App
import com.lifesensegroup.carin.util.Setting
import com.lifesensegroup.carin.util.Utils
import okhttp3.*
import org.jetbrains.anko.doAsync
import org.jetbrains.anko.uiThread
import org.json.JSONArray
import org.json.JSONException
import org.json.JSONObject
import java.security.SecureRandom
import java.security.cert.X509Certificate
import java.util.*
import javax.net.ssl.*

class DataManager {

    private val apiUrl = "https://dashboard.carinwear.com/api/v1/logs"

    companion object {
        lateinit var instance: DataManager
    }

    init {
        instance = this
    }

    fun shouldSendLogsToDB(){
        SettingsManager.instance.get(Setting.DateType.LastTimeDidSendLogs)?.let {
            // I try to send the log to DB every @minimumDays
            if (Utils.elapsedDaysBetweenDate(1, it, Date())){
                sendJson()
            }
        } ?: sendJson() // I've never sent the logs -> Send them without checking the date difference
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
            trustAllCertificates()
            callDatabase(apiUrl, jsonObject.toString())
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
<<<<<<< HEAD

                put("urine_loss_period", ProfileManager.instance.get(ProfileInfo.HashMapStringBooleanType.UrineLossPeriod)?.let {
                    ProfileManager.UrineLossPeriod(it).toString() })

=======
<<<<<<< HEAD
                put("urine_loss_period", ProfileManager.instance.getStringFor(ProfileManager.InfoType.UrineLossPeriod))
=======
                put("urine_loss_period", ProfileManager.instance.get(ProfileInfo.HashMapStringBooleanType.UrineLossPeriod)?.let {
                    ProfileManager.UrineLossPeriod(it).toString() })
>>>>>>> 6aa85bebee2eda9fe401e6851a7857d54b620465
>>>>>>> b84cb22786f6030e7d1c799f981c4af44f88789d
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
                put("app_version_name", BuildConfig.VERSION_NAME)
                put("sensor_fw_version", 0)
                put("sensor_mac_address", SettingsManager.instance.get(Setting.StringType.SensorAddress))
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

    private fun trustAllCertificates() {
        try {
            val trustAllCerts = arrayOf<TrustManager>(object : X509TrustManager {
                override fun getAcceptedIssuers(): Array<X509Certificate> {
                    return arrayOf()
                }
                override fun checkClientTrusted(certs: Array<X509Certificate>, authType: String) {}
                override fun checkServerTrusted(certs: Array<X509Certificate>, authType: String) {}
            })
            val sc = SSLContext.getInstance("SSL")
            sc.init(null, trustAllCerts, SecureRandom())
            HttpsURLConnection.setDefaultSSLSocketFactory(sc.socketFactory)
            HttpsURLConnection.setDefaultHostnameVerifier { _ , _ -> true }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
}