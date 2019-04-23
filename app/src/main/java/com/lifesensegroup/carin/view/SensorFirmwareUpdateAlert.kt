package com.lifesensegroup.carin.view

import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import androidx.core.widget.TextViewCompat
import com.lifesensegroup.carin.R
import com.lifesensegroup.carin.interfaces.ShowProgress
import kotlinx.android.synthetic.main.activity_sensor_firmware_update_alert.*
import java.util.*
import kotlin.properties.Delegates

class SensorFirmwareUpdateAlert : AppCompatActivity(), ShowProgress {

    override var progressValue: Int by Delegates.observable(0) { _, _, new ->
        tvPercentage.text = new.toString()
        progressBarUpdate.progress = new
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_sensor_firmware_update_alert)

        tvPercentage.text = "0"
        progressBarUpdate.progress = 0
    }
}
