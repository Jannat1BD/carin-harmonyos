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
import com.lifesensegroup.carin.enumeration.Setting
import com.lifesensegroup.carin.manager.DBManager
import com.lifesensegroup.carin.manager.SettingsManager
import com.lifesensegroup.carin.model.Cycle
import com.lifesensegroup.carin.model.Drink
import com.lifesensegroup.carin.util.ObjectBoxManager
import com.lifesensegroup.carin.util.Utils
import java.util.*

class AddDrink : AppCompatActivity() {

    private lateinit var binding: ActivityAddDrinkBinding
    private var drinkTapped: DrinkType? = null
    private var viewTapped: View? = null
    private lateinit var drinkComponents: List<DrinkComponent>

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAddDrinkBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Initialize ObjectBox
        ObjectBoxManager.init(this)

        // DBManager is already initialized via lazy property, no need to call initialize()
        // Remove this line: DBManager.initialize()

        // Set TimePicker to 24-hour format and block focus
        binding.pickerDrinkDate.setIs24HourView(true)
        binding.pickerDrinkDate.descendantFocusability = TimePicker.FOCUS_BLOCK_DESCENDANTS

        setupDrinkComponents()
        setupSpinnerVolumeUnit()

        binding.btnEnter.setOnClickListener { enterTapped() }
        binding.btnClose.setOnClickListener { finish() }

        // Hide keyboard when focus is lost
        binding.txtDrinkQuantity.setOnFocusChangeListener { view, hasFocus ->
            if (!hasFocus) {
                Utils.hideKeyboard(view)
            }
        }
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
        val input = binding.txtDrinkQuantity.text.toString().trim()
        var message = ""

        val quantity = try {
            input.toInt().takeIf { it > 0 } ?: run { message = getString(R.string.no_drink_quantity); null }
        } catch (e: Exception) {
            message = getString(R.string.no_drink_quantity); null
        }

        if (drinkTapped == null) message = getString(R.string.no_drink_type)
        if (message.isNotBlank()) {
            Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
            return
        }

        // Get the current active cycle from ObjectBox
        val activeCycle = ObjectBoxManager.getActiveCycle()

        var cycle: Cycle? = null
        var cycleNumber: Long = 0

        if (activeCycle != null) {
            cycle = activeCycle
            cycleNumber = activeCycle.number ?: 0L
        } else {
            // Try to get from DBManager as fallback
            cycle = DBManager.instance.getLastCycle()
            if (cycle != null) {
                cycleNumber = cycle.number ?: 0L
            } else {
                // Create a new cycle if none exists
                val newCycleNumber = (ObjectBoxManager.getAllCycles().maxOfOrNull { it.number ?: 0L } ?: 0L) + 1
                val newCycle = Cycle(
                    number = newCycleNumber,
                    startDate = Date(),
                    endDate = Date(Date().time + 24 * 60 * 60 * 1000),
                    isFinished = false
                )

                // Save to ObjectBox
                ObjectBoxManager.addCycle(newCycle)

                cycle = newCycle
                cycleNumber = newCycleNumber

                // Update cycle number in settings
                SettingsManager.instance.set(Setting.IntType.LastCycleNumber, newCycleNumber.toInt())
            }
        }

        quantity?.let { qty ->
            var finalQty = qty
            val selectedUnit = LiquidVolumeUnit.values()[binding.spinnerVolumeUnit.selectedItemPosition]
            if (selectedUnit != LiquidVolumeUnit.Ml) {
                finalQty = Utils.convert(qty, selectedUnit, LiquidVolumeUnit.Ml)
            }

            // FIXED: Create date based on CYCLE'S DATE, not today's date
            val selectedDateTime = if (cycle != null && cycle.startDate != null) {
                // Use cycle's start date as the base
                val calendar = Calendar.getInstance().apply {
                    time = cycle.startDate!!  // Start from cycle date
                    set(Calendar.HOUR_OF_DAY, binding.pickerDrinkDate.hour)
                    set(Calendar.MINUTE, binding.pickerDrinkDate.minute)
                    set(Calendar.SECOND, 0)
                    set(Calendar.MILLISECOND, 0)
                }
                calendar.time
            } else {
                // Fallback to today if no cycle date
                val date = Calendar.getInstance().apply {
                    set(Calendar.HOUR_OF_DAY, binding.pickerDrinkDate.hour)
                    set(Calendar.MINUTE, binding.pickerDrinkDate.minute)
                    set(Calendar.SECOND, 0)
                    set(Calendar.MILLISECOND, 0)
                }
                date.time
            }

            Log.d("AddDrink", "Cycle date base: ${cycle?.startDate}")
            Log.d("AddDrink", "Selected hour: ${binding.pickerDrinkDate.hour}")
            Log.d("AddDrink", "Selected minute: ${binding.pickerDrinkDate.minute}")
            Log.d("AddDrink", "Resulting dateTime: $selectedDateTime")
            Log.d("AddDrink", "Cycle start: ${cycle?.startDate}, Cycle end: ${cycle?.endDate}")

            // Check if the selected time is within the cycle's timeframe
            if (cycle != null && selectedDateTime.after(cycle.startDate) && selectedDateTime.before(cycle.endDate)) {
                // 1. Save to ObjectBox (PERSISTENT)
                val drinkForObjectBox = Drink().apply {
                    type = drinkTapped!!.name
                    this.quantity = finalQty.toLong()
                    this.date = selectedDateTime  // Now uses correct date with cycle date + selected time
                    this.cycleNumber = cycleNumber
                }

                val drinkId = ObjectBoxManager.addDrink(drinkForObjectBox)
                Log.d("AddDrink", "Drink saved to ObjectBox. ID: $drinkId, Type: ${drinkTapped!!.name}, Quantity: $finalQty ml, Time: $selectedDateTime, Cycle: $cycleNumber")

                // 2. Also save to DBManager for compatibility (if DBManager uses ObjectBox internally)
                DBManager.instance.addDrinkTo(cycle!!, drinkTapped!!, finalQty.toLong(), selectedDateTime)

                // 3. Verify the drink was saved
                val savedDrinks = ObjectBoxManager.getDrinksForCycle(cycleNumber)
                Log.d("AddDrink", "Verification: Total drinks for cycle $cycleNumber: ${savedDrinks.size}")

                // Save favourite volume unit setting
                SettingsManager.instance.set(Setting.IntType.FavouriteLiquidVolumeUnit, binding.spinnerVolumeUnit.selectedItemPosition)

                // Show confirmation
                Toast.makeText(this, "Added ${drinkTapped!!.name}: $finalQty ml at ${binding.pickerDrinkDate.hour}:${String.format("%02d", binding.pickerDrinkDate.minute)}", Toast.LENGTH_SHORT).show()

                setResult(RESULT_OK)
                finish()
            } else {
                // Time is outside the cycle's timeframe
                Toast.makeText(this, "Selected time is outside the current measurement cycle timeframe", Toast.LENGTH_LONG).show()
            }
        }
    }

    fun numberTapped(view: View) {
        try {
            val number = view.tag.toString().toInt()
            binding.txtDrinkQuantity.append(number.toString())
        } catch (e: Exception) {
            Log.e("AddDrink", "Button tag should be a digit", e)
        }
    }

    fun specialKeyTapped(view: View) {
        when (view.tag) {
            "delete" -> binding.txtDrinkQuantity.text?.let {
                if (it.isNotEmpty()) it.delete(it.length - 1, it.length)
            }
            "done" -> enterTapped()
        }
    }
}

private data class DrinkComponent(val type: DrinkType, val button: Button, val layout: View)