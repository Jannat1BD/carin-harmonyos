package com.lifesensegroup.carin.view

import android.os.Bundle
import android.support.v7.app.AppCompatActivity
import com.lifesensegroup.carin.R
import com.lifesensegroup.carin.enumeration.ProfileInfo
import com.lifesensegroup.carin.enumeration.SensorType
import com.lifesensegroup.carin.manager.ProfileManager
import com.lifesensegroup.carin.util.Utils
import kotlinx.android.synthetic.main.activity_sensor_connection_guide_popup.*
import org.jetbrains.anko.sdk25.coroutines.onClick

class SensorConnectionGuidePopup : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_sensor_connection_guide_popup)

        tvSensorConnectionGuide.text =
            if (ProfileManager.instance.get(ProfileInfo.StringType.SensorType) == SensorType.V2_0.name)
                resources.getText(R.string.sensor_connection_guide_sensor_v2_0)
            else resources.getText(R.string.sensor_connection_guide_sensor_v2_1)

        Utils.setPopupDimensions(this)

        btnClose.onClick { finish() }
    }
}