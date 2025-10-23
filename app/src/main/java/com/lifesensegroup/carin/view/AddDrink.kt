package com.lifesensegroup.carin.view

import android.graphics.Color
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import com.lifesensegroup.carin.R
import com.lifesensegroup.carin.databinding.ActivityAddDrinkBinding
import com.lifesensegroup.carin.enumeration.DrinkType
import com.lifesensegroup.carin.enumeration.LiquidVolumeUnit
import com.lifesensegroup.carin.manager.DBManager
import com.lifesensegroup.carin.manager.SettingsManager
import com.lifesensegroup.carin.util.Utils
import java.util.*
import com.lifesensegroup.carin.enumeration.Setting


class AddDrink : AppCompatActivity() {

    private lateinit var binding: ActivityAddDrinkBinding
    private var drinkTapped: DrinkType? = null
    private var viewTapped: View? = null
    private lateinit var drinkComponents: List<DrinkComponent>
  //  val cycle = DBManager.instance.getLastCycle() ?: return
  //  DBManager.instance.addDrinkTo(cycle, drinkTapped!!, quantity, Date())

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAddDrinkBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupDrinkComponents()
        setupSpinnerVolumeUnit()

        binding.btnEnter.setOnClickListener { enterTapped() }
        binding.btnClose.setOnClickListener { finish() }
    }

    private fun setupDrinkComponents() {
        drinkComponents = listOf(
            DrinkComponent(DrinkType.Water, binding.btnWater, binding.waterLayout),
            DrinkComponent(DrinkType.Coffee, binding.btnCoffee, binding.coffeeLayout),
            DrinkComponent(DrinkType.Tea, binding.btnTea, binding.teaLayout),
            DrinkComponent(DrinkType.Carbonated, binding.btnCarbonated, binding.carbonatedLayout),
            DrinkComponent(DrinkType.Alcohol, binding.btnAlcohol, binding.alcoholLayout),
            DrinkComponent(DrinkType.NonCarbonated, binding.btnNonCarbonated, binding.nonCarbonatedLayout)
        )
    }

    private fun setupSpinnerVolumeUnit() {
        val adapter = ArrayAdapter.createFromResource(
            this,
            R.array.liquid_volume_units,
            R.layout.custom_spinner
        )
        binding.spinnerVolumeUnit.adapter = adapter
        binding.spinnerVolumeUnit.setSelection(
            SettingsManager.instance.get(Setting.IntType.FavouriteLiquidVolumeUnit)
        )
    }

    fun drinkPressed(view: View) {
        clearAllDrinks()
        drinkComponents.find { it.button == view }?.let {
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
        val input = binding.txtDrinkQuantity.text.toString()
        var message = ""
        val cycle = DBManager.instance.getLastCycle() ?: return

        val quantity = try {
            input.toInt().takeIf { it > 0 } ?: run {
                message = getString(R.string.no_drink_quantity)
                null
            }
        } catch (e: Exception) {
            message = getString(R.string.no_drink_quantity)
            null
        }

        if (drinkTapped == null) message = getString(R.string.no_drink_type)
        if (message.isNotBlank()) {
            Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
            return
        }

        quantity?.let { qty ->
            var finalQty = qty
            val selectedUnit = LiquidVolumeUnit.values()[binding.spinnerVolumeUnit.selectedItemPosition]
            if (selectedUnit != LiquidVolumeUnit.Ml) {
                finalQty = Utils.convert(qty, selectedUnit, LiquidVolumeUnit.Ml)
            }

            val cycle = DBManager.instance.getLastCycle() ?: return
            DBManager.instance.addDrinkTo(cycle, drinkTapped!!, finalQty, Date())
            SettingsManager.instance.set(
                Setting.IntType.FavouriteLiquidVolumeUnit,
                binding.spinnerVolumeUnit.selectedItemPosition
            )
        }

        finish()
    }

    fun numberTapped(view: View) {
        try {
            val number = view.tag.toString().toInt()
            binding.txtDrinkQuantity.append(number.toString())
        } catch (e: Exception) {
            Log.e("AddDrink", "Button tag should be a digit")
        }
    }

    fun specialKeyTapped(view: View) {
        when (view.tag) {
         //   "delete" -> binding.txtDrinkQuantity.text.clear()
            "delete" -> binding.txtDrinkQuantity.text?.clear()
            "done" -> enterTapped()
        }
    }
}

private data class DrinkComponent(val type: DrinkType, val button: Button, val layout: View)
