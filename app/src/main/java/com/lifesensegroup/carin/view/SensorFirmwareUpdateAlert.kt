package com.lifesensegroup.carin.view

import android.app.Activity
import android.os.Bundle
import android.view.View
import androidx.appcompat.app.AlertDialog
import com.google.android.material.snackbar.Snackbar
import com.lifesensegroup.carin.R
import com.lifesensegroup.carin.enumeration.SensorUpdateResult
import com.lifesensegroup.carin.interfaces.UpdateAlert
import kotlinx.android.synthetic.main.alert_sensor_firmware_update.*

class SensorFirmwareUpdateAlert(private val originActivity: Activity, private val versions: Pair<Int, Int>) : AlertDialog(originActivity), UpdateAlert {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.alert_sensor_firmware_update)
        setCancelable(false)

        tvProgressDetail.text = context.resources.getString(R.string.initialising_the_update)
        progressBar.isIndeterminate = true
        progressBar.animate()
        tvVersionUpdateDetail.text = String.format(context.resources.getString(R.string.sensor_update_version_detail), versions.first, versions.second)
    }

    override fun onProgressChanged(newValue: Int) {
        tvProgressDetail.text = "$newValue%"
        progressBar.isIndeterminate = false
        progressBar.progress = newValue
    }

    override fun dismissWith(result: SensorUpdateResult?) {
        result?.let { res ->

            setOnDismissListener {
                val snackbarText: String = {
                    when (res) {
                        SensorUpdateResult.Completed -> context.resources.getString(R.string.update_completed)
                        SensorUpdateResult.Aborted -> context.resources.getString(R.string.update_interrupted)
                        SensorUpdateResult.Error -> context.resources.getString(R.string.error_update_interrupted)
                    }
                }()
                val view = originActivity.findViewById<View>(android.R.id.content)
                Snackbar.make(view, snackbarText, Snackbar.LENGTH_SHORT).show()
            }
        }
        dismiss()
    }
}