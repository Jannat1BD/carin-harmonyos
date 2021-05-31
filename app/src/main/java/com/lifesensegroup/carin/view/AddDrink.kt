package com.lifesensegroup.carin.view

import android.graphics.Color
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import android.util.Log
import android.view.View
import android.widget.*
import com.lifesensegroup.carin.R
import com.lifesensegroup.carin.enumeration.DBEntryType
import com.lifesensegroup.carin.enumeration.DrinkType
import com.lifesensegroup.carin.enumeration.LiquidVolumeUnit
import com.lifesensegroup.carin.enumeration.Setting
import com.lifesensegroup.carin.manager.DBManager
import com.lifesensegroup.carin.manager.SettingsManager
import com.lifesensegroup.carin.util.Utils
import kotlinx.android.synthetic.main.activity_add_drink.*
import org.jetbrains.anko.sdk25.coroutines.onClick
import java.lang.Exception
import java.lang.NumberFormatException
import java.util.*

class AddDrink : AppCompatActivity() {

    private var drinkTapped: DrinkType? = null
    private var viewTapped: View? = null
    private lateinit var drinkComponents: List<DrinkComponent>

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
        btnEnter.onClick { enterTapped() }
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
            drinkTapped = it.type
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

        val quantity = try {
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
            quantity?.let { quantityEntered ->
                drinkTapped?.let { drinkTypeEntered ->
                    var quantity = quantityEntered
                    var drinkType = drinkTypeEntered
                    if (spinnerVolumeUnit.selectedItemPosition != LiquidVolumeUnit.Ml.ordinal) {
                        LiquidVolumeUnit.values().find { it.ordinal == spinnerVolumeUnit.selectedItemPosition }?.let { liquidVolumeUnit ->
                            quantity = Utils.convert(quantity, liquidVolumeUnit, LiquidVolumeUnit.Ml)
                        }
                    }
                    val date = Calendar.getInstance()
                    date.set(Calendar.HOUR_OF_DAY, pickerDrinkDate.currentHour)
                    date.set(Calendar.MINUTE, pickerDrinkDate.currentMinute)
                    val dateTime = date.time
                    Log.e("CheckingDateStuff", "Date initialised")
                    if (dateTime.after(cycle.startDate) && dateTime.before(cycle.getEndDate())) {
                        DBManager.instance.addDrinkTo(cycle, drinkType, quantity, dateTime)
                        DBManager.instance.createDBEntry(DBEntryType.Drink, quantity, dateTime, "Type: ${drinkType.name} - Day: ${cycle.number}")
                    }
                    SettingsManager.instance.set(Setting.IntType.FavouriteLiquidVolumeUnit, spinnerVolumeUnit.selectedItemPosition)
                }
            }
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
}

private data class DrinkComponent(val type: DrinkType, val button: Button, val layout: View)