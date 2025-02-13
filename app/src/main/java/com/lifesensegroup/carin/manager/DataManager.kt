/*
 * Created by Francesco Narese on 03/07/18 08:13
 * Copyright (c) 2018 LifeSense Group. All rights reserved.
 *
 * Last modified on 03/07/18 08:13
 */

package com.lifesensegroup.carin.manager

import android.app.Activity
import android.util.Log
import com.lifesensegroup.carin.BuildConfig
import com.lifesensegroup.carin.enumeration.ProfileInfo
import com.lifesensegroup.carin.enumeration.Setting
//import com.mongodb.stitch.android.core.Stitch
//import com.mongodb.stitch.android.core.StitchAppClient
//import com.mongodb.stitch.core.auth.providers.anonymous.AnonymousCredential

// jannat 15/1/2025 4pm
//import io.realm.mongodb.App
//import io.realm.mongodb.AppConfiguration
//import io.realm.mongodb.User
//import io.realm.mongodb.Credentials
//

//import org.bson.BsonValue
//import org.bson.Document
/* import org.json.JSONArray
import org.json.JSONException
import org.json.JSONObject
import java.util.*


class DataManager {

    private val userBsonObject = Document()
    private val lisLogsBsonObjects: MutableList<Document> = ArrayList()

    companion object {
        @JvmStatic
        lateinit var instance: DataManager
    }

    init {
        instance = this
    }

    fun shouldSendLogsToDB(activity: Activity){

        sendJson(activity);

       }

    private fun sendJson(activity: Activity){

        userBsonObject.clear()               // delete mongodb data objects always they are filled again in the get... methods
        lisLogsBsonObjects.clear()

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

           // TODO: use userBsonObject.putall to put the complete JSON at once!
           callDatabase()
        } catch (e: JSONException){
            e.printStackTrace()
        }
    }

    private fun getUUID() : String {
        return SettingsManager.instance.get(Setting.StringType.UUID)
    }

    private fun getUserData()   {

                userBsonObject.put("email", SettingsManager.instance.get(Setting.StringType.Email))
                userBsonObject.put("name", null);
                userBsonObject.put("surname", null);
                userBsonObject.put("country", ProfileManager.instance.get(ProfileInfo.StringType.Country));
                userBsonObject.put("age",ProfileManager.instance.get(ProfileInfo.IntType.Age))
                userBsonObject.put("weight", ProfileManager.instance.get(ProfileInfo.IntType.Weight))
                userBsonObject.put("length", null)
                userBsonObject.put("children", null)
                userBsonObject.put("urine_loss_period", ProfileManager.instance.get(ProfileInfo.HashMapStringBooleanType.UrineLossPeriod)?.let {
                    ProfileManager.UrineLossPeriod(it).toString() })
                userBsonObject.put("life_impact", null)
                userBsonObject.put("targetFibers", ProfileManager.instance.get(ProfileInfo.StringType.TargetFibers))
    }

    private fun getSystemData() {
                userBsonObject.put("app_version_code", BuildConfig.VERSION_CODE)
                userBsonObject.put("app_version_name", BuildConfig.VERSION_NAME)
                userBsonObject.put("sensor_fw_version", 0)
                userBsonObject.put("sensor_mac_address", SettingsManager.instance.get(Setting.StringType.SensorAddress))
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

    private fun callDatabase(){


        val stitchAppClient:StitchAppClient = Stitch.getDefaultAppClient()
        stitchAppClient.auth.loginWithCredential(AnonymousCredential())
            .addOnSuccessListener {
                // More code here

                val a = stitchAppClient.callFunction("AddData", Arrays.asList( lisLogsBsonObjects, userBsonObject), BsonValue::class.java)
                // TODO: add check if value was 1 and successfull
                DBManager.instance.deleteAllLogs()
            }

    }
}  */