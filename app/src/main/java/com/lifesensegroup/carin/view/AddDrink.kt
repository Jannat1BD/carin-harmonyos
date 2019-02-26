package com.lifesensegroup.carin.view

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.graphics.Color
import android.os.Bundle
import androidx.localbroadcastmanager.content.LocalBroadcastManager
import androidx.appcompat.app.AppCompatActivity
import android.util.Log
import android.view.View
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.TimePicker
import android.widget.Toast
import com.lifesensegroup.carin.R
import com.lifesensegroup.carin.enumeration.Broadcast
import com.lifesensegroup.carin.enumeration.DBEntryType
import com.lifesensegroup.carin.enumeration.DrinkType
import com.lifesensegroup.carin.enumeration.Setting
import com.lifesensegroup.carin.manager.DBManager
import com.lifesensegroup.carin.manager.SensorManager
import com.lifesensegroup.carin.manager.SettingsManager
import com.lifesensegroup.carin.util.Utils
import kotlinx.android.synthetic.main.activity_add_drink.*
import org.jetbrains.anko.sdk25.coroutines.onClick
import org.jetbrains.anko.startActivity
import java.lang.Exception
import java.lang.NumberFormatException
import java.util.*

class AddDrink : AppCompatActivity() {

    private var drinkTapped: DrinkType? = null
    private var viewTapped: View? = null
    private lateinit var drinkComponents: List<DrinkComponent>
    private lateinit var broadcastReceiver: BroadcastReceiver
    private lateinit var intentFilter: IntentFilter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_add_drink)

        pickerDrinkDate.setIs24HourView(true)
        pickerDrinkDate.descendantFocusability = TimePicker.FOCUS_BLOCK_DESCENDANTS

        setDrinkComponents()
        setSpinnerVolumeUnit()

        txtDrinkQuantity.setOnFocusChangeListener { view, hasFocus ->
            if (!hasFocus) {
                Utils.hideKeyboard(view)
            }
        }

        btnClose.onClick { finish() }
        btnSettings.onClick { startActivity<Settings>() }
        btnEnter.onClick { enterTapped() }
    }

    override fun onResume() {
        super.onResume()
        setConnectionStatusBroadcastReceiver()
        checkSensorConnectivity()
    }

    override fun onPause() {
        super.onPause()
        LocalBroadcastManager.getInstance(this).unregisterReceiver(broadcastReceiver)
    }

    private fun setDrinkComponents() {
        drinkComponents = listOf(
                DrinkComponent(DrinkType.Alcohol, btnAlcohol, alcoholLayout),
                DrinkComponent(DrinkType.Carbonated, btnCarbonated, carbonatedLayout),
                DrinkComponent(DrinkType.Coffee, btnCoffee, coffeeLayout),
                DrinkComponent(DrinkType.NonCarbonated, btnNonCarbonated, nonCarbonatedLayout),
                DrinkComponent(DrinkType.Tea, btnTea, teaLayout),
                DrinkComponent(DrinkType.Water, btnWater, waterLayout)
        )
    }

    private fun setSpinnerVolumeUnit() {
        val arrayAdapter = ArrayAdapter.createFromResource(this, R.array.liquid_volume_units, R.layout.custom_spinner)
        spinnerVolumeUnit.adapter = arrayAdapter
        spinnerVolumeUnit.setSelection(SettingsManager.instance.get(Setting.IntType.FavouriteLiquidVolumeUnit))
    }

    fun drinkPressed(view: View) {
        clearAllDrinks()
        drinkComponents.find {
            it.button == view
        }?.let {
            drinkTapped = it.tag
            viewTapped = it.layout
            it.layout.setBackgroundColor(resources.getColor(R.color.grey_button_pressed))
        }
    }

    private fun clearAllDrinks() {
        drinkTapped = null
        viewTapped?.setBackgroundColor(Color.WHITE)
    }

    private fun enterTapped() {
        var message = ""
        val input = txtDrinkQuantity.text.toString()
        val cycle = DBManager.instance.getLastCycle()?.let {it} ?: return

        var quantity = try {
            input.toInt().takeIf { it > 0 }?.run {
                this
            } ?: run {
                message = getString(R.string.no_drink_quantity)
                null
            }
        } catch (e: NumberFormatException) {
            e.printStackTrace()
            message = getString(R.string.no_drink_quantity)
            null
        }

        if (drinkTapped == null) {
            message = getString(R.string.no_drink_type)
        }

        if (message.isNotBlank()) {
            Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
            return
        } else { // No warning message
            if (quantity == null) return
            // I convert the quantity to ML unit
            // IMPORTANT: Keep the same order in the array string for the spinner and in the LiquidVolumeUnit map
            quantity = Utils.convertLiquidVolumeToMlFrom(Utils.LiquidVolumeUnit.values()[spinnerVolumeUnit.selectedItemPosition], quantity)
            val now = Calendar.getInstance()
            now.set(Calendar.HOUR_OF_DAY, pickerDrinkDate.currentHour)
            now.set(Calendar.MINUTE, pickerDrinkDate.currentMinute)
            val dateNow = now.time
            // FRA: I check if I'm adding a drink in a hour after the start of the current cycle
            if (dateNow.after(cycle.startDate)) {
                DBManager.instance.addDrinkToLastCycle(drinkTapped!!.name, quantity, dateNow)
                DBManager.instance.createDBEntry(DBEntryType.Drink, quantity, dateNow, "Type: " + drinkTapped!!.name + " - Day: " + (SettingsManager.instance.get(Setting.IntType.LastCycleNumber)).toString())
            }
            SettingsManager.instance.set(Setting.IntType.FavouriteLiquidVolumeUnit, spinnerVolumeUnit.selectedItemPosition)

            finish()
        }
    }

    fun numberTapped(view: View) {
        try {
            val number = view.tag.toString().toInt()
            val textToDisplay = txtDrinkQuantity.text.toString() + number.toString()
            txtDrinkQuantity.setText(textToDisplay)
        } catch (e: Exception) {
            e.printStackTrace()
            Log.e("Button tag", "It should be a digit")
        }
    }

    private fun setConnectionStatusBroadcastReceiver() {
        broadcastReceiver = object : BroadcastReceiver() {
            override fun onReceive(context: Context?, intent: Intent?) {
                checkSensorConnectivity()
            }
        }
        intentFilter = IntentFilter(Broadcast.CONNECTION_STATUS_CHANGED.name)
        LocalBroadcastManager.getInstance(this).registerReceiver(broadcastReceiver, intentFilter)

    }

    private fun checkSensorConnectivity() {
        imgConnected.visibility = if (SensorManager.getInstance().isConnected) {
            View.VISIBLE
        } else {
            View.INVISIBLE
        }
    }
}

private data class DrinkComponent(val tag: DrinkType, val button: Button, val layout: View)