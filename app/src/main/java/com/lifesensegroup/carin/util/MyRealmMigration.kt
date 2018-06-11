/*
 * Created by Francesco Narese on 11/06/18 13:30
 * Copyright (c) 2018 LifeSense Group. All rights reserved.
 *
 * Last modified on 11/06/18 13:30
 */

package com.lifesensegroup.carin.util

import io.realm.DynamicRealm
import io.realm.RealmMigration

class MyRealmMigration : RealmMigration {
    override fun migrate(realm: DynamicRealm?, oldVersion: Long, newVersion: Long) {

        if (realm == null){ return }
        val schema = realm.schema

        if (newVersion >= 1){
            if (schema.contains("Logs")){
                schema.rename("Logs", "DBLog")

                schema.get("DBLog").let {
                    it!!.renameField("extra_info", "extraInfo")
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
        }
    }
}