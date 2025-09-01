package com.lifesensegroup.carin.view

import android.app.Activity
import android.os.Bundle
import android.view.View
import androidx.appcompat.app.AlertDialog
import com.google.android.material.snackbar.Snackbar
import com.lifesensegroup.carin.R
import com.lifesensegroup.carin.databinding.AlertSensorFirmwareUpdateBinding
import com.lifesensegroup.carin.enumeration.SensorUpdateResult
import com.lifesensegroup.carin.interfaces.UpdateAlert

class SensorFirmwareUpdateAlert(
    private val originActivity: Activity,
    private val versions: Pair<Int, Int>
) : AlertDialog(originActivity), UpdateAlert {

    private lateinit var binding: AlertSensorFirmwareUpdateBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = AlertSensorFirmwareUpdateBinding.inflate(layoutInflater)
        setContentView(binding.root)
        setCancelable(false)

        binding.tvProgressDetail.text = context.getString(R.string.initialising_the_update)
        binding.progressBar.isIndeterminate = true
        binding.progressBar.animate()

        binding.tvVersionUpdateDetail.text =
            context.getString(R.string.sensor_update_version_detail, versions.first, versions.second)
    }

    override fun onProgressChanged(newValue: Int) {
        binding.tvProgressDetail.text = "$newValue%"
        binding.progressBar.isIndeterminate = false
        binding.progressBar.progress = newValue
    }

    override fun dismissWith(result: SensorUpdateResult?) {
        result?.let { res ->
            setOnDismissListener {
                val snackbarText = when (res) {
                    SensorUpdateResult.Completed -> context.getString(R.string.update_completed)
                    SensorUpdateResult.Aborted -> context.getString(R.string.update_interrupted)
                    SensorUpdateResult.Error -> context.getString(R.string.error_update_interrupted)
                }
                val view = originActivity.findViewById<View>(android.R.id.content)
                Snackbar.make(view, snackbarText, Snackbar.LENGTH_SHORT).show()
            }
        }
        dismiss()
    }
}
