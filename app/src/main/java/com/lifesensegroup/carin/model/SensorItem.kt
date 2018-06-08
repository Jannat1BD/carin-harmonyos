/*
 * Created by Francesco Narese on 08/06/18 15:52
 * Copyright (c) 2018 LifeSense Group. All rights reserved.
 *
 * Last modified on 08/06/18 15:52
 */

package com.lifesensegroup.carin.model

data class SensorItem(val name: String, val macAddress: String) {

    var isSelected: Boolean = false

}