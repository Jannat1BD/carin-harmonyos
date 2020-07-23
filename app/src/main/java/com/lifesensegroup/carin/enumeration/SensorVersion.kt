package com.lifesensegroup.carin.enumeration

import com.lifesensegroup.carin.R

enum class SensorVersion(val defaultIconRes: Int, val filledIconRes: Int) {
    MINI(R.drawable.ic_carin_sensor_mini, R.drawable.ic_app_carin_mini_selected),
    PRO(R.drawable.ic_carin_sensor_v2_1, R.drawable.ic_app_carin_pro_selected),
	TRAINING(R.drawable.ic_carin_sensor_v2_1, R.drawable.ic_app_carin_training_selected),
}