package com.lifesensegroup.carin.view.fragment

import android.content.Context
import android.os.Bundle
import android.view.View
import androidx.appcompat.app.AlertDialog
import com.lifesensegroup.carin.R
import com.lifesensegroup.carin.interfaces.ShowProgress
import kotlinx.android.synthetic.main.alert_sensor_firmware_update.*

class SensorFirmwareUpdateAlert(context: Context, private val versions: Pair<Int, Int>) : AlertDialog(context), ShowProgress {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.alert_sensor_firmware_update)
        setCancelable(false)

        tvPercentage.visibility = View.GONE
        progressBar.isIndeterminate = true
        progressBar.animate()
        tvVersionUpdateDetail.text = String.format(context.resources.getString(R.string.sensor_update_version_detail), versions.first, versions.second)
    }

    override fun onProgressChanged(newValue: Int) {
        tvPercentage.visibility = View.VISIBLE
        tvPercentage.text = "$newValue%"
        progressBar.isIndeterminate = false
        progressBar.progress = newValue
    }
}