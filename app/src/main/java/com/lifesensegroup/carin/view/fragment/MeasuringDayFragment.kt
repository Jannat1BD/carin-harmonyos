package com.lifesensegroup.carin.view.fragment

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import com.github.mikephil.charting.charts.BarChart
import com.github.mikephil.charting.components.Description
import com.github.mikephil.charting.components.XAxis
import com.github.mikephil.charting.data.BarData
import com.github.mikephil.charting.data.BarDataSet
import com.github.mikephil.charting.data.BarEntry
import com.lifesensegroup.carin.databinding.FragmentMeasuringDayBinding
import com.lifesensegroup.carin.model.DrinkChartData
import com.lifesensegroup.carin.model.MeasuringDayChart
import com.lifesensegroup.carin.util.Utils
import com.lifesensegroup.carin.util.MyValueFormatter
import org.joda.time.DateTime
import java.util.*
import com.lifesensegroup.carin.enumeration.DrinkType

class MeasuringDayFragment(
    val dayNumber: Int,
    private val measuringDay: MeasuringDayChart
) : Fragment() {

    private lateinit var binding: FragmentMeasuringDayBinding
    private val drinks = measuringDay.drinks
    private val numberOfLeaks = measuringDay.numberOfLeaks
    private lateinit var drinkChartData: MutableList<DrinkChartData>

    private val chartStartingHourDate = measuringDay.startDate?.let { Utils.getDateApproximatedToHourFrom(it) } ?: Date()
    private val chartStartingHourOffset = measuringDay.startDate?.let { DateTime(it).hourOfDay().get() * 60 } ?: 0
    private val chartPrecision = 25 * 60

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        binding = FragmentMeasuringDayBinding.inflate(inflater, container, false)

        setupDrinkChartData()
        setupUI()
        loadDrinksChart()

        return binding.root
    }

    private fun setupDrinkChartData() {
        drinkChartData = mutableListOf(
            DrinkChartData(DrinkType.Alcohol, null, binding.tvAlcoholNumber, binding.tvAlcoholQuantity),
            DrinkChartData(DrinkType.Carbonated, null, binding.tvCarbonatedNumber, binding.tvCarbonatedQuantity),
            DrinkChartData(DrinkType.Coffee, null, binding.tvCoffeeNumber, binding.tvCoffeeQuantity),
            DrinkChartData(DrinkType.NonCarbonated, null, binding.tvNonCarbonatedNumber, binding.tvNonCarbonatedQuantity),
            DrinkChartData(DrinkType.Tea, null, binding.tvTeaNumber, binding.tvTeaQuantity),
            DrinkChartData(DrinkType.Water, null, binding.tvWaterNumber, binding.tvWaterQuantity)
        )
    }

    private fun setupUI() {
        binding.tvDate.text = measuringDay.startDate?.let { Utils.getStringFromDate(it, Utils.dateFormatStandardDMY) } ?: ""
        binding.tvLeaksCount.text = numberOfLeaks.toString()

        val waterAmount = drinks.filter { it.drinkType == DrinkType.Water }.sumOf { it.quantity ?: 0 }
        binding.tvWaterNumber.text = drinks.filter { it.drinkType == DrinkType.Water }.size.toString()
        binding.tvWaterQuantity.text = waterAmount.toString()

        val coffeeAmount = drinks.filter { it.drinkType == DrinkType.Coffee }.sumOf { it.quantity ?: 0 }
        binding.tvCoffeeNumber.text = drinks.filter { it.drinkType == DrinkType.Coffee }.size.toString()
        binding.tvCoffeeQuantity.text = coffeeAmount.toString()

        val teaAmount = drinks.filter { it.drinkType == DrinkType.Tea }.sumOf { it.quantity ?: 0 }
        binding.tvTeaNumber.text = drinks.filter { it.drinkType == DrinkType.Tea }.size.toString()
        binding.tvTeaQuantity.text = teaAmount.toString()

        val carbonatedAmount = drinks.filter { it.drinkType == DrinkType.Carbonated }.sumOf { it.quantity ?: 0 }
        binding.tvCarbonatedNumber.text = drinks.filter { it.drinkType == DrinkType.Carbonated }.size.toString()
        binding.tvCarbonatedQuantity.text = carbonatedAmount.toString()

        val alcoholAmount = drinks.filter { it.drinkType == DrinkType.Alcohol }.sumOf { it.quantity ?: 0 }
        binding.tvAlcoholNumber.text = drinks.filter { it.drinkType == DrinkType.Alcohol }.size.toString()
        binding.tvAlcoholQuantity.text = alcoholAmount.toString()

        val nonCarbonatedAmount = drinks.filter { it.drinkType == DrinkType.NonCarbonated }.sumOf { it.quantity ?: 0 }
        binding.tvNonCarbonatedNumber.text = drinks.filter { it.drinkType == DrinkType.NonCarbonated }.size.toString()
        binding.tvNonCarbonatedQuantity.text = nonCarbonatedAmount.toString()

        // Configure chart
        configureDrinksChart()
    }

    private fun configureDrinksChart() {
        with(binding.chartDrinks) {
            setNoDataText("")
            axisLeft.isEnabled = false
            axisLeft.setDrawGridLines(false)
            axisLeft.setDrawLabels(false)
            xAxis.setDrawGridLines(false)
            xAxis.setDrawLabels(false)  // IMPORTANT: Hide labels on drinks chart
            axisRight.isEnabled = false
            xAxis.isEnabled = true
            xAxis.position = XAxis.XAxisPosition.BOTTOM
            isDoubleTapToZoomEnabled = false
            isHighlightPerDragEnabled = false
            isHighlightPerTapEnabled = false
            legend.isEnabled = false
            setPinchZoom(false)
            isScaleXEnabled = false
            isScaleYEnabled = false
            isDragEnabled = false
            description = Description().also { it.text = "" }
            xAxis.setDrawAxisLine(true)
            xAxis.axisMinimum = 0f
            xAxis.axisMaximum = chartPrecision.toFloat()
            axisLeft.axisMinimum = 0f
            axisLeft.axisMaximum = 500f

            // You can still keep the formatter but labels won't be drawn
            xAxis.valueFormatter = MyValueFormatter(chartStartingHourOffset)
            xAxis.granularity = 60f
            xAxis.labelCount = 25
        }
    }

    private fun loadDrinksChart() {
        // Group drinks by type
        val drinksByType = drinks.groupBy { it.drinkType }

        val dataSets = drinkChartData.mapNotNull { chartData ->
            val typeDrinks = drinksByType[chartData.drinkType] ?: return@mapNotNull null

            val entries = typeDrinks.mapNotNull { drink ->
                drink.date?.let { date ->
                    val hour = (date.time - chartStartingHourDate.time) / 1000 / 60
                    BarEntry(hour.toFloat(), drink.quantity.toFloat())
                }
            }

            if (entries.isNotEmpty()) {
                BarDataSet(entries, "").apply {
                    setDrawValues(false)
                    color = chartData.drinkType.getColor()
                    setDrawIcons(false)
                }
            } else {
                null
            }
        }

        if (dataSets.isNotEmpty()) {
            val barData = BarData(dataSets)
            barData.barWidth = 15f
            barData.setValueTextSize(10f)

            binding.chartDrinks.data = barData
            binding.chartDrinks.invalidate()
        } else {
            binding.chartDrinks.clear()
            binding.chartDrinks.invalidate()
        }
    }
}