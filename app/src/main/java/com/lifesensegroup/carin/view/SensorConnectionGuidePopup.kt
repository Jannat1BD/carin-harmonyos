package com.lifesensegroup.carin.view

import android.os.Bundle
import android.util.DisplayMetrics
import androidx.appcompat.app.AppCompatActivity
import com.lifesensegroup.carin.R
import com.lifesensegroup.carin.databinding.ActivitySensorConnectionGuidePopupBinding
import com.lifesensegroup.carin.enumeration.ProfileInfo
import com.lifesensegroup.carin.enumeration.SensorVersion
import com.lifesensegroup.carin.manager.ProfileManager

class SensorConnectionGuidePopup : AppCompatActivity() {

    private lateinit var binding: ActivitySensorConnectionGuidePopupBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitySensorConnectionGuidePopupBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Close button
        binding.btnClose.setOnClickListener { finish() }

        setGuideText()
        setWindowSize()
    }

    private fun setGuideText() {
        binding.tvSensorConnectionGuide.text =
            when (ProfileManager.instance.get(ProfileInfo.StringType.SensorType)) {
                SensorVersion.PRO.name -> getString(R.string.sensor_pairing_guide_sensor_v2_1)
                else -> ""
            }
    }

    private fun setWindowSize() {
        val dm = DisplayMetrics()
        windowManager.defaultDisplay.getMetrics(dm)
        val width = dm.widthPixels
        val height = dm.heightPixels
        window.setLayout((width * 0.9).toInt(), (height * 0.8).toInt())
    }
}
