package com.lifesensegroup.carin.view.fragment

import android.content.Context
import android.os.Bundle
import android.view.View
import androidx.appcompat.app.AlertDialog
import com.lifesensegroup.carin.R
import com.lifesensegroup.carin.interfaces.ShowProgress
import com.lifesensegroup.carin.manager.SensorFirmwareUpdateManager
import kotlinx.android.synthetic.main.dialog_fragment_sensor_firmware_update.*

class SensorFirmwareUpdateDialogFragment(context: Context) : AlertDialog(context), ShowProgress {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.dialog_fragment_sensor_firmware_update)
        setCancelable(false)

        tvPercentage.visibility = View.GONE
        progressBar.isIndeterminate = true
        progressBar.animate()

        btnAbort.setOnClickListener {
            SensorFirmwareUpdateManager.abortUpdate() // it doesn't really work like that
            dismiss()
        }
    }

    override fun onProgressChanged(newValue: Int) {
        tvPercentage.visibility = View.VISIBLE
        tvPercentage.text = "$newValue%"
        progressBar.isIndeterminate = false
        progressBar.progress = newValue
    }
}