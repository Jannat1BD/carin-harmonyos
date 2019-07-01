package com.lifesensegroup.carin.view

import android.app.TimePickerDialog
import android.os.Bundle
import android.widget.Toast
import androidx.annotation.DrawableRes
import androidx.appcompat.app.AppCompatActivity
import androidx.databinding.DataBindingUtil
import com.lifesensegroup.carin.R
import com.lifesensegroup.carin.databinding.ActivityAddDrinkNewBinding
import com.lifesensegroup.carin.manager.DBManager
import kotlinx.android.synthetic.main.activity_add_drink_new.*
import org.jetbrains.anko.sdk25.coroutines.onClick
import org.joda.time.LocalDateTime

class AddDrinkActivityNew : AppCompatActivity() {

    data class DrinkUIComponent(@DrawableRes val imageRes: Int, val name: String)

    data class Time(val hour: Int, val minutes: Int)

    private val currentCycle = DBManager.instance.getLastCycle()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_add_drink_new)

        val binding = DataBindingUtil.setContentView<ActivityAddDrinkNewBinding>(this, R.layout.activity_add_drink_new)
        binding.drink1.drink = DrinkUIComponent(R.drawable.ic_carin_logo_black, "Water")
        setButtonsListeners()

        tvPickedTime.text = "${getCurrentTime().hour}:${getCurrentTime().minutes}"
    }

    private fun setButtonsListeners() {
        btnClose.onClick { finish() }
        btnEnter.onClick { finish() }
        btnPickTime.onClick { showTimePickerDialog() }
    }

    private fun showTimePickerDialog() {
        val listener = TimePickerDialog.OnTimeSetListener { _ , hour, minutes ->
            currentCycle?.let { cycle ->
                val now = LocalDateTime()
                val pickedTime = LocalDateTime(now.year, now.monthOfYear, now.dayOfMonth, hour, minutes)
                val pickedDate = pickedTime.toDate()
                if (pickedDate.after(cycle.startDate!!) && pickedDate.before(cycle.endDate!!)) {
                    tvPickedTime.text = "$hour:$minutes"
                } else {
                    Toast.makeText(this, "Time not valid. It must be inside the measuring day", Toast.LENGTH_LONG).show()
                }
            }
        }
        val timePicker = TimePickerDialog(this, listener, getCurrentTime().hour, getCurrentTime().minutes, true)
        timePicker.show()
    }

    private fun getCurrentTime() : Time {
        val hourNow = LocalDateTime().hourOfDay().get()
        val minutesNow = LocalDateTime().minuteOfHour().get()
        return Time(hourNow, minutesNow)
    }

}