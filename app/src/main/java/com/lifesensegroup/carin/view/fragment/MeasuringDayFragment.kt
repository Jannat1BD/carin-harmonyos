package com.lifesensegroup.carin.view.fragment

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import com.github.mikephil.charting.components.Description
import com.github.mikephil.charting.components.XAxis
import com.github.mikephil.charting.data.BarData
import com.github.mikephil.charting.data.BarDataSet
import com.github.mikephil.charting.data.BarEntry
import com.github.mikephil.charting.data.Entry
import com.github.mikephil.charting.data.ScatterData
import com.github.mikephil.charting.data.ScatterDataSet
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

        // Configure ALL charts
        configureDrinksChart()
        configureLeaksChart()
        configureActivityChart()

        // Load ALL charts
        loadDrinksChart()
        loadLeaksAndActivityChart()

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
    }

    // ========== CHART CONFIGURATION METHODS ==========

    private fun configureDrinksChart() {
        with(binding.chartDrinks) {
            setNoDataText("")
            axisLeft.isEnabled = false
            axisLeft.setDrawGridLines(false)
            axisLeft.setDrawLabels(false)
            xAxis.setDrawGridLines(false)
            xAxis.setDrawLabels(false)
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
        }
    }

    private fun configureLeaksChart() {
        with(binding.chartLeaks) {
            setNoDataText("")
            axisLeft.isEnabled = false
            axisLeft.setDrawLabels(false)
            xAxis.position = XAxis.XAxisPosition.BOTTOM
            axisRight.isEnabled = false
            xAxis.isEnabled = true
            xAxis.setDrawGridLines(false)
            xAxis.setDrawLabels(false)
            isDoubleTapToZoomEnabled = false
            isHighlightPerDragEnabled = false
            isHighlightPerTapEnabled = false
            legend.isEnabled = false
            setPinchZoom(false)
            isScaleXEnabled = false
            isScaleYEnabled = false
            isDragEnabled = false
            description = Description().also { it.text = "" }
            xAxis.axisMinimum = 0f
            xAxis.axisMaximum = chartPrecision.toFloat()
            axisLeft.axisMinimum = 0f
            axisLeft.axisMaximum = 2f
        }
    }

    private fun configureActivityChart() {
        with(binding.chartActivity) {
            setNoDataText("")
            axisLeft.isEnabled = false
            axisLeft.setDrawLabels(false)
            axisRight.isEnabled = false
            xAxis.isEnabled = true
            xAxis.setDrawGridLines(false)
            xAxis.position = XAxis.XAxisPosition.BOTTOM
            isDoubleTapToZoomEnabled = false
            isHighlightPerDragEnabled = false
            isHighlightPerTapEnabled = false
            legend.isEnabled = false
            setPinchZoom(false)
            isScaleXEnabled = false
            isScaleYEnabled = false
            isDragEnabled = false
            xAxis.valueFormatter = MyValueFormatter(chartStartingHourOffset)
            description = Description().also { it.text = "" }
            xAxis.axisMinimum = 0f
            xAxis.axisMaximum = chartPrecision.toFloat()
            axisLeft.axisMinimum = 0f
            axisLeft.axisMaximum = 90f
        }
    }

    // ========== CHART LOADING METHODS ==========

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
            barData.barWidth = 26f
            barData.setValueTextSize(10f)

            binding.chartDrinks.data = barData
            binding.chartDrinks.invalidate()
        } else {
            // Create EMPTY transparent data to preserve X-axis visibility
            val emptyDataSet = BarDataSet(emptyList<BarEntry>(), "")
            emptyDataSet.color = ContextCompat.getColor(requireContext(), android.R.color.transparent)

            val emptyData = BarData(emptyDataSet)
            emptyData.barWidth = 26f

            binding.chartDrinks.data = emptyData
            binding.chartDrinks.invalidate()
        }
    }

    private fun loadLeaksAndActivityChart() {
        // 1. Load leaks chart data
        measuringDay.leaksData?.let { leaksData ->
            binding.chartLeaks.data = leaksData
            binding.chartLeaks.invalidate()
        } ?: run {
            // Create EMPTY transparent leaks data to preserve chart structure
            val emptyLeaksDataSet = ScatterDataSet(emptyList<Entry>(), "")
            emptyLeaksDataSet.color = ContextCompat.getColor(requireContext(), android.R.color.transparent)
            val emptyLeaksData = ScatterData(emptyLeaksDataSet)
            binding.chartLeaks.data = emptyLeaksData
            binding.chartLeaks.invalidate()
        }

        // 2. Load activity chart data - ALWAYS show X-axis with time labels
        measuringDay.activityData?.let { activityData ->
            binding.chartActivity.data = activityData
            binding.chartActivity.invalidate()
        } ?: run {
            // Create EMPTY transparent activity data to preserve X-axis with labels
            val emptyActivityDataSet = BarDataSet(emptyList<BarEntry>(), "")
            emptyActivityDataSet.color = ContextCompat.getColor(requireContext(), android.R.color.transparent)

            val emptyActivityData = BarData(emptyActivityDataSet)
            emptyActivityData.barWidth = 26f

            binding.chartActivity.data = emptyActivityData
            binding.chartActivity.invalidate()
        }
    }
}