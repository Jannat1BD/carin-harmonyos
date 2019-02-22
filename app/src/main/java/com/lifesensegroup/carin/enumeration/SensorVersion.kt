package com.lifesensegroup.carin.enumeration

import com.lifesensegroup.carin.R

enum class SensorVersion(val defaultIconRes: Int, val filledIconRes: Int) {
    V2_0(R.drawable.ic_carin_sensor_v2_0, R.drawable.ic_carin_sensor_v2_0_filled),
    V2_1(R.drawable.ic_carin_sensor_v2_1, R.drawable.ic_carin_sensor_v2_1_filled)
}