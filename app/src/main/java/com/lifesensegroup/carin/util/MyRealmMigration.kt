/*
 * Created by Francesco Narese on 11/06/18 13:30
 * Copyright (c) 2018 LifeSense Group. All rights reserved.
 *
 * Last modified on 11/06/18 13:30
 */

package com.lifesensegroup.carin.util

import android.util.Log
import com.lifesensegroup.carin.manager.ProfileManager
import com.lifesensegroup.carin.manager.TrainingManager
import com.lifesensegroup.carin.model.VideoExerciseReference
import com.vicpin.krealmextensions.save
import io.realm.DynamicRealm
import io.realm.RealmMigration
import java.util.*

/**
 * The modifications to the Realm DB are progressive
 */

class MyRealmMigration : RealmMigration {
    override fun migrate(realm: DynamicRealm?, oldVersion: Long, newVersion: Long) {

        if (realm == null){ return }
        val schema = realm.schema

        if (oldVersion < 1){
            if (schema.contains("Logs")){
                schema.rename("Logs", "DBLog")
                schema.get("DBLog")?.renameField("extra_info", "extraInfo")
            } else {
                if (!schema.contains("DBLog")){
                    schema.create("DBLog")
                            .addField("type", String::class.javaObjectType)
                            .addField("value", Int::class.javaObjectType)
                            .addField("date", String::class.javaObjectType)
                            .addField("extraInfo", String::class.javaObjectType)
                }
            }
            if (!schema.contains("VersionSystem")){
                schema.create("VersionSystem")
                        .addField("app_version_code", Int::class.javaObjectType)
                        .addField("sensor_fw_version", Int::class.javaObjectType)
                        .addField("app_version_name", String::class.javaObjectType)
            }
        }

        if (oldVersion < 2){
            if (schema.contains("DataTransfer")){
                schema.remove("DataTransfer")
            }

            if (schema.contains("VersionSystem")){
                schema.remove("VersionSystem")
            }

            schema.get("Drink")?.let {
                if (!it.hasPrimaryKey() && !it.hasField("id")) {
                    it.addField("id", Long::class.javaObjectType)
                    .transform { obj ->
                        val id = Utils.getNextIdFor("Drink", realm)
                        obj.set("id", id)
                    }
                    it.addPrimaryKey("id")
                }
                it.addField("date", Date::class.javaObjectType)
                .addField("cycleNumber", Int::class.javaObjectType)
                .transform { obj ->
                    obj.getObject("cycle")?.let {
                        val cycleNumber = it.getInt("number")
                        obj.set("cycleNumber", cycleNumber)
                    }
                }
                .removeField("cycle")
                .transform { obj ->
                    val date = Calendar.getInstance()
                    date.set(obj.getInt("year"), obj.getInt("month"), obj.getInt("day"), obj.getInt("hour"), obj.getInt("minute"))
                    obj.set("date", date.time)
                }
                .removeField("year")
                .removeField("month")
                .removeField("day")
                .removeField("hour")
                .removeField("minute")
                // CHANGE TO OPTIONAL
                    // cycleDay
                .addField("newCycleDay", Int::class.javaObjectType)
                .transform { obj ->
                    val cycleDay = obj.getInt("cycleDay")
                    obj.set("newCycleDay", cycleDay)
                }
                it.removeField("cycleDay")
                .renameField("newCycleDay", "cycleDay")
                    // quantity
                .addField("newQuantity", Int::class.javaObjectType)
                .transform { obj ->
                    val quantity = obj.getInt("quantity")
                    obj.set("newQuantity", quantity)
                }
                it.removeField("quantity")
                    .renameField("newQuantity", "quantity")
                    // type
                .addField("newType", String::class.javaObjectType)
                .transform { obj ->
                    val type = obj.getString("type")
                    obj.set("newType", type)
                }
            it.removeField("type")
                    .renameField("newType", "type")
                //
            }

            schema.get("Leak")?.let {
                if (!it.hasPrimaryKey() && !it.hasField("id")){
                    it.addField("id", Long::class.javaObjectType)
                    .transform { obj ->
                        val id = Utils.getNextIdFor("Leak", realm)
                        obj.set("id", id)
                    }
                    it.addPrimaryKey("id")
                }
                it.addField("cycleNumber", Int::class.javaObjectType)
                    .transform { obj ->
                        obj.getObject("cycle")?.let {
                            val cycleNumber = it.getInt("number")
                            obj.set("cycleNumber", cycleNumber)
                        }
                    }
                .removeField("cycle")
                it.addField("startDate", Date::class.javaObjectType)
                    .addField("endDate", Date::class.javaObjectType)
                    .transform { obj ->
                        val startDate = Date(obj.getLong("millis"))
                        obj.set("startDate", startDate)
                        val endDate = Date(obj.getLong("millisEnd"))
                        obj.set("endDate", endDate)
                    }
                    .renameField("firstDrops", "isDroplet")
                    .removeField("hour")
                    .removeField("minute")
                    .removeField("day")
                    .removeField("month")
                    .removeField("year")
                    .removeField("millis")
                    .removeField("millisEnd")
                // CHANGE TO OPTIONAL
                // activity
                it.addField("newActivity", Int::class.javaObjectType)
                    .transform { obj ->
                        val activity = obj.getInt("activity")
                        obj.set("newActivity", activity)
                    }
                it.removeField("activity")
                    .renameField("newActivity", "activity")
                        // cycleDay
                it.addField("newCycleDay", Int::class.javaObjectType)
                    .transform { obj ->
                        val cycleDay = obj.getInt("cycleDay")
                        obj.set("newCycleDay", cycleDay)
                    }
            it.removeField("cycleDay")
                    .renameField("newCycleDay", "cycleDay")
                //
            }

            schema.get("Cycle")?.let {
                it.addField("startDate", Date::class.javaObjectType)
                    .transform { obj ->
                        val startDate = Date(obj.getLong("dateLong"))
                        obj.set("startDate", startDate)
                    }
                    .addField("endDate", Date::class.javaObjectType)
                    .transform { obj ->
                        val endDate = Utils.getCycleEndDate(obj.getDate("startDate"))
                        obj.set("endDate", endDate)
                    }
                    // CHANGE TO OPTIONAL
                        // number
                    .addField("newNumber", Int::class.javaObjectType)
                    .transform { obj ->
                        val number = obj.getInt("number")
                        obj.set("newNumber", number)
                    }
                it.removeField("number")
                        .renameField("newNumber", "number")
                    //
                    .addPrimaryKey("number")
                    .renameField("finished", "isFinished")
                    .removeField("dateLong")
                    .removeField("notifications")
                    .removeField("hour")
                    .removeField("minute")
                    .removeField("day")
                    .removeField("month")
                    .removeField("year")
                    .removeField("drinks")
                    .removeField("leaks")
            }

            schema.rename("DBLog", "DBEntry")

            schema.get("DBEntry")?.let {
                if (!it.hasPrimaryKey() && !it.hasField("id")){
                    it.addField("id", Long::class.javaObjectType)
                    it.transform { obj ->
                        val id = Utils.getNextIdFor("DBEntry", realm)
                        obj.set("id", id)
                    }
                    it.addPrimaryKey("id")
                }
            it.addField("newDate", Date::class.javaObjectType)
                .transform { obj ->
                    Utils.getDateFromString(obj.getString("date"), Utils.dateFormatYMDhmz)?.let {
                        obj.set("newDate", it)
                    }
                }
                .removeField("date")
                .renameField("newDate", "date")
                // CHANGE TO OPTIONAL
                    // value
                .addField("newValue", Int::class.javaObjectType)
                .transform { obj ->
                    val value = obj.getInt("value")
                    obj.set("newValue", value)
                }
                .removeField("value")
                .renameField("newValue", "value")
                    // type
                    .addField("newType", String::class.javaObjectType)
                .transform { obj ->
                    val type = obj.getString("type")
                    obj.set("newType", type)
                }
                    .removeField("type")
                    .renameField("newType", "type")
                    // extraInfo
                    .addField("newExtraInfo", String::class.javaObjectType)
                .transform { obj ->
                    val extraInfo = obj.getString("extraInfo")
                    obj.set("newExtraInfo", extraInfo)
                }
                it.removeField("extraInfo")
                        .renameField("newExtraInfo", "extraInfo")
                //
            }
        }

        if (oldVersion < 4) {
            if (!schema.contains("VideoExercise")) {
                schema.create("VideoExercise")
                        .addField("code", String::class.javaObjectType)
                        .addField("title", String::class.javaObjectType)
                        .addField("description", String::class.javaObjectType)
                        .addField("link", String::class.javaObjectType)
                        .addField("thumb", String::class.javaObjectType)
                        .addField("week", Int::class.javaObjectType)
                schema.get("VideoExercise")!!.addPrimaryKey("code")
            }
        }

        if (oldVersion < 5) {
            schema.get("Cycle")?.let {
                it.addField("wetTime", Int::class.java)
                it.transform { obj ->
                    val dropletWetTime = obj.getInt("dropletWetTime")
                    val trickleWetTime = obj.getInt("trickleWetTime")
                    obj.set("wetTime", dropletWetTime+trickleWetTime)
                }
                it.removeField("dropletWetTime")
                it.removeField("trickleWetTime")
            }
            schema.get("Leak")?.let {
                it.removeField("isDroplet")
            }
        }

        if (oldVersion < 6) {

            schema.create("VideoExerciseReference")
                    .addField("code", String::class.javaObjectType)
                    .addField("week", Int::class.javaObjectType)
                    .addField("fibers", String::class.javaObjectType)
                    .addPrimaryKey("code")

            schema.get("VideoExercise")?.transform {
                val week = it.getInt("week")
                val videoExerciseReference = VideoExerciseReference(
                        it.getString("code"),
                        it.getInt("week"),
                        TrainingManager.calculateTargetFibersFor(week-1).name
                )
                videoExerciseReference.save()
            }

            schema.remove("VideoExercise")
/*
            schema.get("VideoExercise")?.let {
                schema.create("VideoExerciseReference")

            }

            schema.get("VideoExercise")?.let { videoObj ->
                with(videoObj){
                    addField("fibers", String::class.javaObjectType)
                    removeField("title")
                    removeField("description")
                    removeField("link")
                    removeField("thumb")
                }
                /*
                videoObj.addField("fibers", String::class.javaObjectType)
                        .transform {
                            val week = it.getInt("week")
                            it.set("fibers", TrainingManager.calculateTargetFibersFor(week-1).name)
                        }
                        .removeField("title")
                        .removeField("description")
                        .removeField("link")
                        .removeField("thumb")
*/

            }

            schema.rename("VideoExercise", "VideoExerciseReference")
            schema.get("VideoExerciseReference")?.let { obj ->
                    obj.transform {
                    val week = it.getInt("week")
                    it.set("fibers", TrainingManager.calculateTargetFibersFor(week-1).name)
                }
            }*/
        }
    }
}