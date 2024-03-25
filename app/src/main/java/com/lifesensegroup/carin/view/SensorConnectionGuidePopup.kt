package com.lifesensegroup.carin.view

import android.os.Bundle
import android.util.DisplayMetrics
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import com.lifesensegroup.carin.R
import com.lifesensegroup.carin.enumeration.ProfileInfo
import com.lifesensegroup.carin.enumeration.SensorVersion
import com.lifesensegroup.carin.manager.ProfileManager
import kotlinx.android.synthetic.main.activity_sensor_connection_guide_popup.*
import org.jetbrains.anko.sdk25.coroutines.onClick

class SensorConnectionGuidePopup : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_sensor_connection_guide_popup)

        btnClose.onClick { finish() }

        setGuideText()
        setWindowSize()
    }

    private fun setGuideText() {
        tvSensorConnectionGuide.text =
            when (ProfileManager.instance.get(ProfileInfo.StringType.SensorType)) {
                 SensorVersion.PRO.name -> resources.getText(R.string.sensor_pairing_guide_sensor_v2_1)
               // SensorVersion.MINI.name -> resources.getText(R.string.sensor_pairing_guide_sensor_v2_1)
                else -> ""
            }
    }

    private fun setWindowSize() {
        val dm = DisplayMetrics()
        windowManager.defaultDisplay.getMetrics(dm)
        val width = dm.widthPixels
        val height = dm.heightPixels
        window.setLayout((width*.9).toInt(), (height*.8).toInt())
    }
}