/*
 * Created by Francesco Narese on 11/06/18 15:06
 * Copyright (c) 2018 LifeSense Group. All rights reserved.
 *
 * Last modified on 11/06/18 15:06
 */

package com.lifesensegroup.carin.model

import io.realm.RealmObject
import io.realm.annotations.RealmClass

@RealmClass
open class VersionSystem : RealmObject() {

    var appVersionCode: Int? = null
    var sensorFWVersion: Int? = null
    var appVersionName: String? = null
}