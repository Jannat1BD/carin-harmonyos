package com.lifesensegroup.carin.view

import android.app.TimePickerDialog
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.lifesensegroup.carin.R
import kotlinx.android.synthetic.main.activity_add_drink_new.*
import org.joda.time.DateTime

class AddDrinkActivityNew : AppCompatActivity() {

    data class Time(val hour: Int, val minutes: Int)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_add_drink_new)

        setButtonsListeners()

        tvPickedTime.text = "${getCurrentTime().hour}:${getCurrentTime().minutes}"
    }

    private fun setButtonsListeners() {
        btnClose.setOnClickListener { finish() }
        btnEnter.setOnClickListener { finish() }
        btnPickTime.setOnClickListener { showTimePickerDialog() }
    }

    private fun showTimePickerDialog() {
        val listener = TimePickerDialog.OnTimeSetListener { _, hour, minutes ->
            tvPickedTime.text = "$hour:$minutes"
        }
        val timePicker = TimePickerDialog(this, listener, getCurrentTime().hour, getCurrentTime().minutes, true)
        timePicker.show()
    }

    private fun getCurrentTime() : Time {
        val hourNow = DateTime().hourOfDay().get()
        val minutesNow = DateTime().minuteOfHour().get()
        return Time(hourNow, minutesNow)
    }

}