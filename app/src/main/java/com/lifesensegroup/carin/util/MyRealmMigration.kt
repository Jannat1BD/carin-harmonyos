/*
 * Created by Francesco Narese on 11/06/18 13:30
 * Copyright (c) 2018 LifeSense Group. All rights reserved.
 *
 * Last modified on 11/06/18 13:30
 */

package com.lifesensegroup.carin.util

import com.lifesensegroup.carin.model.Cycle
import io.realm.DynamicRealm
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
                            .addField("type", String::class.java)
                            .addField("value", Int::class.java)
                            .addField("date", String::class.java)
                            .addField("extraInfo", String::class.java)
                }
            }
            if (!schema.contains("VersionSystem")){
                schema.create("VersionSystem")
                        .addField("app_version_code", Int::class.java)
                        .addField("sensor_fw_version", Int::class.java)
                        .addField("app_version_name", String::class.java)
            }
        }

        if (newVersion >= 2){
            if (schema.contains("DataTransfer")){
                schema.remove("DataTransfer")
            }

            schema.get("VersionSystem")?.let {
                it.renameField("app_version_code", "appVersionCode")
                        .renameField("sensor_fw_version", "sensorFWVersion")
                        .renameField("app_version_name", "appVersionName")
            }

            schema.get("Drink")?.let {
                if (!it.hasPrimaryKey()) {
                    it.addPrimaryKey("id")
                }
                it.addField("date", Date::class.java)
                    .addField("cycleNumber", Int::class.java)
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
            }

            schema.get("Leak")?.let {
                if (!it.hasPrimaryKey()){
                    it.addPrimaryKey("id")
                }
                it.addField("cycleNumber", Int::class.java)
                        .transform { obj ->
                            (obj.get("cycle") as? Cycle)?.let {
                                obj.set("cycleNumber", it.number!!)
                            }
                        }
                it.addField("startDate", Date::class.java)
                    .addField("endDate", Date::class.java)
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
            }

            schema.get("Cycle")?.let {
                it.addField("startDate", Date::class.java)
                    .transform { obj ->
                        val startDate = Date(obj.getLong("dateLong"))
                        obj.set("startDate", startDate)
                    }
                    .addField("endDate", Date::class.java)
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
                if (!it.hasPrimaryKey()){
                    it.addPrimaryKey("id")
                }
                it.addField("newDate", Date::class.java)
                    .transform { obj ->
                        Utils.getDateFromString(obj.getString("date"), Utils.dateFormatYMDhmz)?.let {
                            obj.set("newDate", it)
                        }
                    }
                    .removeField("date")
                    .renameField("newDate", "date")
            }
        }
    }
}