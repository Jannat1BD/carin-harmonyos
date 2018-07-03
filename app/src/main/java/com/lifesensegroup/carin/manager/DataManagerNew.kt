/*
 * Created by Francesco Narese on 03/07/18 08:13
 * Copyright (c) 2018 LifeSense Group. All rights reserved.
 *
 * Last modified on 03/07/18 08:13
 */

package com.lifesensegroup.carin.manager

import android.util.Log
import com.lifesensegroup.carin.BuildConfig
import com.lifesensegroup.carin.model.App
import com.lifesensegroup.carin.model.DBEntry
import com.lifesensegroup.carin.util.Setting
import com.lifesensegroup.carin.util.Utils
import org.apache.http.client.methods.HttpPost
import org.apache.http.entity.StringEntity
import org.apache.http.impl.client.DefaultHttpClient
import org.apache.http.message.BasicHeader
import org.apache.http.protocol.HTTP
import org.jetbrains.anko.doAsync
import org.jetbrains.anko.uiThread
import org.json.JSONArray
import org.json.JSONException
import org.json.JSONObject
import java.io.BufferedReader
import java.io.IOException
import java.io.InputStream
import java.io.InputStreamReader
import java.security.SecureRandom
import java.security.cert.X509Certificate
import java.util.*
import javax.net.ssl.*

class DataManagerNew {

    companion object {
        lateinit var instance: DataManagerNew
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
            callDatabase("https://dashboard.carinwear.com/api/v1/logs", jsonObject.toString())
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
                put("app_version_name", BuildConfig.VERSION_NAME)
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
        var result = ""

        var line : String?
        do {
            line = bufferedReader.readLine()?.apply { result += this }
        } while (line != null)
        /*
        var line = bufferedReader.readLine()
        while (line != null){
            result += line
            line = bufferedReader.readLine()
        }*/
        inputStream.close()

        return result
    }

    private fun callDatabase(url: String, json: String) {
        doAsync {
            val result: String
            try {
                val httpClient = DefaultHttpClient()
                val httpPost = HttpPost(url)
                val stringEntity = StringEntity(json)
                stringEntity.contentType = BasicHeader(HTTP.CONTENT_TYPE, "application/json")
                with(httpPost){
                    setHeader("Accept", "application/json")
                    setHeader("Content-type", "application/json")
                    setHeader("Authorization", "Basic YXBpQGxpZmVzZW5zZS1ncm91cC5jb206Y0ByaW5Jc09uVGhlQ2xvdWQk")
                }
                val httpResponse = httpClient.execute(httpPost)
                result = httpResponse.entity.content?.let{convertInputStreamToString(it)}
                        ?: "{\"status\":\"error\",\"data \":\"Couldn't convert response to string\"}"
            } catch (e: Exception){
                e.printStackTrace()
                return@doAsync
            }
            uiThread {
                Log.d("Server response", result)
                try {
                    val jsonArray = JSONObject(result)
                    if (jsonArray.has("status") && jsonArray.getString("status") == "success"){
                        Log.d("Log", "Sent successfully")
                        SettingsManager.instance.set(Setting.DateType.LastTimeDidSendLogs, Date())
                        DBManager.instance.deleteAllLogs()
                    } else {
                        Log.e("Log", "Error sending logs")
                    }
                } catch (e: JSONException){
                    e.printStackTrace()
                }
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