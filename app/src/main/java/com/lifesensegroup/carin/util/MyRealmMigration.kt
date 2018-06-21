/*
 * Created by Francesco Narese on 11/06/18 13:30
 * Copyright (c) 2018 LifeSense Group. All rights reserved.
 *
 * Last modified on 11/06/18 13:30
 */

package com.lifesensegroup.carin.util

import android.util.Log
import com.lifesensegroup.carin.model.Cycle
import com.lifesensegroup.carin.model.DBEntry
import com.vicpin.krealmextensions.getRealmInstance
import com.vicpin.krealmextensions.initPk
import com.vicpin.krealmextensions.setPk
import io.realm.DynamicRealm
import io.realm.FieldAttribute
import io.realm.RealmMigration
import java.util.*
import javax.annotation.Nullable

/**
 * The modifications to the Realm DB are progressive
 */

class MyRealmMigration : RealmMigration {
    override fun migrate(realm: DynamicRealm?, oldVersion: Long, newVersion: Long) {

        if (realm == null){ return }
        val schema = realm.schema

        if (newVersion >= 1){
            if (schema.contains("Logs")){
                schema.rename("Logs", "DBLog")

                schema.get("DBLog")?.let {
                    it.renameField("extra_info", "extraInfo")
                }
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

        if (newVersion >= 2){
            if (schema.contains("DataTransfer")){
                schema.remove("DataTransfer")
            }

            if (schema.contains("VersionSystem")){
                schema.remove("VersionSystem")
            }
            /*
            schema.get("VersionSystem")?.let {
                it.renameField("app_version_code", "appVersionCode")
                        .renameField("sensor_fw_version", "sensorFWVersion")
                        .renameField("app_version_name", "appVersionName")
            }*/

            schema.get("Drink")?.let {
                if (!it.hasPrimaryKey() && !it.hasField("id")) {
                    it.addField("id", Long::class.javaObjectType)
                    it.addPrimaryKey("id")
                }
                it.addField("date", Date::class.javaObjectType)
                    .addField("cycleNumber", Int::class.javaObjectType)
                        .transform { obj ->
                            (obj.get("cycle") as? Cycle)?.let {
                                obj.set("cycleNumber", it.number!!)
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
                    // Change to optional
                    .transform { obj ->
                        val cycleDay = obj.getInt("cycleDay")
                        it.removeField("cycleDay")
                        .addField("cycleDay", Int::class.javaObjectType)
                        obj.set("cycleDay", cycleDay)
                    }
                    //
            }

            schema.get("Leak")?.let {
                if (!it.hasPrimaryKey() && !it.hasField("id")){
                    it.addField("id", Long::class.javaObjectType)
                    it.addPrimaryKey("id")
                }
                it.addField("cycleNumber", Int::class.javaObjectType)
                        .transform { obj ->
                            (obj.get("cycle") as? Cycle)?.let {
                                obj.set("cycleNumber", it.number!!)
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
                    // Change to optional
                    .transform { obj ->
                        val activity = obj.getInt("activity")
                        it.removeField("activity")
                        it.addField("activity", Int::class.javaObjectType)
                        obj.set("activity", activity)
                    }
                    .transform { obj ->
                        val cycleDay = obj.getInt("cycleDay")
                        it.removeField("cycleDay")
                        it.addField("cycleDay", Int::class.javaObjectType)
                        obj.set("cycleDay", cycleDay)
                    }
                    //
            }

            schema.get("Cycle")?.let {
                it.addField("startDate", Date::class.javaObjectType)
                    .transform { obj ->
                        val startDate = Date(obj.getLong("dateLong"))
                        obj.set("startDate", startDate)
                    }
                    .addField("endDate", Date::class.javaObjectType)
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
                        obj.set("id", Utils.getNextIdFor(DBEntry()))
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
                // Change to optional
                .transform { obj ->
                    val value = obj.getInt("value")
                    it.removeField("value")
                    it.addField("value", Int::class.javaObjectType)
                    obj.set("value", value)
                }
                //
            }
        }
    }
}