package com.lifesensegroup.carin.view

import android.app.TimePickerDialog
import android.os.Bundle
import android.util.Log
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.GridLayoutManager
import com.lifesensegroup.carin.R
import com.lifesensegroup.carin.adapter.DrinksAdapter
import com.lifesensegroup.carin.enumeration.DrinkType
import com.lifesensegroup.carin.manager.DBManager
import com.lifesensegroup.carin.model.DrinkUIComponent
import kotlinx.android.synthetic.main.activity_add_drink_new.*
import org.joda.time.LocalDateTime

class AddDrinkActivityNew : AppCompatActivity() {

    private val drinks = listOf(
            DrinkUIComponent(DrinkType.Water, R.drawable.ic_local_drink_black_24dp),
            DrinkUIComponent(DrinkType.Coffee, R.drawable.ic_local_drink_black_24dp),
            DrinkUIComponent(DrinkType.Carbonated, R.drawable.ic_local_drink_black_24dp),
            DrinkUIComponent(DrinkType.NonCarbonated, R.drawable.ic_local_drink_black_24dp),
            DrinkUIComponent(DrinkType.Tea, R.drawable.ic_local_drink_black_24dp),
            DrinkUIComponent(DrinkType.Alcohol, R.drawable.ic_local_drink_black_24dp)
    )

    data class Time(val hour: Int, val minutes: Int)

    private val currentCycle = DBManager.instance.getLastCycle()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_add_drink_new)

        setButtonsListeners()
        setDrinksGrid()

        tvPickedTime.text = "${getCurrentTime().hour}:${getCurrentTime().minutes}"
    }

    private fun setDrinksGrid() {
        rvDrinks.layoutManager = GridLayoutManager(this, 3)
        rvDrinks.adapter = DrinksAdapter(this, drinks)
    }

    fun set(drinkType: DrinkType) {
        Log.d("Drink", drinkType.name)
    }

    private fun setButtonsListeners() {
        btnClose.setOnClickListener { finish() }
        btnEnter.setOnClickListener { finish() }
        btnPickTime.setOnClickListener { showTimePickerDialog() }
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