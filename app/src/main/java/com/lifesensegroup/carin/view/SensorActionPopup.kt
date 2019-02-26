package com.lifesensegroup.carin.view

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.lifesensegroup.carin.R
import com.lifesensegroup.carin.util.Utils
import kotlinx.android.synthetic.main.activity_sensor_action_popup.*

class SensorActionPopup : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_sensor_action_popup)

        val actionName = intent.getStringExtra("actionName")
        tvActionName.text = actionName

        Utils.setCompactPopupDimensions(this)
    }
}