package com.lifesensegroup.carin.view.fragment

import android.graphics.Color
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import com.github.mikephil.charting.components.Description
import com.github.mikephil.charting.components.XAxis
import com.github.mikephil.charting.data.*
import com.lifesensegroup.carin.R
import com.lifesensegroup.carin.manager.DBManager
import com.lifesensegroup.carin.enumeration.DrinkType
import com.lifesensegroup.carin.enumeration.Setting
import com.lifesensegroup.carin.manager.SettingsManager
import com.lifesensegroup.carin.model.DrinkChartData
import com.lifesensegroup.carin.util.MyValueFormatter
import com.lifesensegroup.carin.util.Utils
import kotlinx.android.synthetic.main.fragment_measuring_day.view.*
import java.util.*
import kotlin.NoSuchElementException


class MeasuringDayFragment(val dayNumber: Int) : Fragment() {

    private var measuringDay = DBManager.instance.getCycle(dayNumber)!!
    private var drinks = measuringDay.getDrinks()
    //private var measuringDayChart = MeasuringDayChart()
    private lateinit var fragmentView: View
    private lateinit var drinkChartData : MutableList<DrinkChartData>
    private var measuringDayDate = Calendar.getInstance().also { it.time = measuringDay.startDate }

    private var chartXAxisOffset : Int = {
        measuringDay.startDate?.let {
            ((it.time - Calendar.getInstance().timeInMillis) / 1000 / 60).toInt()
        } ?: 0
    }()

    private val chartPrecision = 24 * 60 // precision to 1 minute

    //Define the values of the x axis, ranging from 0 to the number of quarters of hour in a day
    private var stringVals = {
        val numSteps = 24 * 4
        val xVals = IntArray(numSteps + 1)
        for (i in 0..numSteps) {
            xVals[i] = i
        }
        val stringVals = arrayOfNulls<String>(numSteps + 1)
        for (i in xVals) {
            stringVals[i] = i.toString()
        }
        stringVals
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        fragmentView = inflater.inflate(R.layout.fragment_measuring_day, container, false)

        fragmentView.tvDate.text = measuringDay.startDate?.let { Utils.getStringFromDate(it, Utils.dateFormatStandardDMY) } ?: ""

        setDrinkChartData()
        loadDrinksDetailedInfo()

        loadDrinksChart()
        loadLeaksChart()
        loadActivityChart()

        return fragmentView
    }

    private fun setDrinkChartData() {
        drinkChartData = mutableListOf(
                DrinkChartData(DrinkType.Alcohol, null, fragmentView.tvAlcoholNumber, fragmentView.tvAlcoholQuantity),
                DrinkChartData(DrinkType.Carbonated,null, fragmentView.tvCarbonatedNumber, fragmentView.tvCarbonatedQuantity),
                DrinkChartData(DrinkType.Coffee,null, fragmentView.tvCoffeeNumber, fragmentView.tvCoffeeQuantity),
                DrinkChartData(DrinkType.NonCarbonated,null, fragmentView.tvNonCarbonatedNumber, fragmentView.tvNonCarbonatedQuantity),
                DrinkChartData(DrinkType.Tea,null, fragmentView.tvTeaNumber, fragmentView.tvTeaQuantity),
                DrinkChartData(DrinkType.Water,null, fragmentView.tvWaterNumber, fragmentView.tvWaterQuantity)
        )
    }

    private fun loadDrinksChart() {
        configureDrinksChart()

        val dataSets = mutableListOf<BarDataSet>()

        if (drinks.isNotEmpty()) {
            val drinkDate = Calendar.getInstance()

            for (drink in drinks) {
                drinkDate.time = drink.date
                val hour = ((drinkDate.timeInMillis - measuringDayDate.timeInMillis) / 1000 / 60)

                val drinkType = try { DrinkType.from(drink.type!!)
                    } catch (e: NoSuchElementException) {
                    e.printStackTrace()
                    break
                }

                val quantity = drink.quantity ?: break

                drinkChartData.first {
                    it.drinkType == drinkType
                }.run {
                    val entry = BarEntry(hour.toFloat(), quantity.toFloat())
                    this.barDataSet?.let { barDataSet ->
                        val oldEntries = barDataSet.values.toMutableList()
                        val newEntries = oldEntries.also { it.add(entry) }
                        this.barDataSet = BarDataSet(newEntries, "")
                    } ?: run {
                        this.barDataSet = BarDataSet(listOf(entry), "")
                    }
                    /*this.barDataSet?.addEntry(entry) ?: run {
                        this.barDataSet = BarDataSet(listOf(entry), "")
                        this.barDataSet?.setDrawValues(false)
                    }*/
                }
            }

            for (set in drinkChartData) {
                set.barDataSet?.let { barDataSet ->
                    barDataSet.color = set.drinkType.getColor()
                    dataSets.add(barDataSet)
                }
            }

            val barData = BarData(dataSets.toList())
            barData.barWidth = 0.1f

            fragmentView.chartDrinks.data = barData
            fragmentView.chartDrinks.invalidate()
        }
    }

    private fun loadLeaksChart() {
        configureLeaksChart()

        val dataSets = mutableListOf<ScatterDataSet>()

        var leaksSet : ScatterDataSet? = null
        var activitySet : ScatterDataSet? = null

        val leaks = measuringDay.getLeaks()

        if (leaks.isNotEmpty()) {
            val leakDate = Calendar.getInstance()

            for (leak in leaks) {
                leakDate.time = leak.startDate
                val hour = ((leakDate.timeInMillis - measuringDayDate.timeInMillis) / 1000 / 60 / 15)
                val entry = Entry(hour.toFloat(), 1f)

                leaksSet?.addEntry(entry) ?: run {
                    leaksSet = ScatterDataSet(listOf(entry), "")
                    leaksSet?.setDrawValues(false)
                }
            }

            leaksSet?.let { scatterDataSet ->
                scatterDataSet.color = R.color.lifesense_dark_green
                dataSets.add(scatterDataSet)
            }

            fragmentView.chartLeaks.data = ScatterData(dataSets.toList())
            fragmentView.chartLeaks.invalidate()
        }
    }

    private fun loadActivityChart() {
        configureActivityChart()
    }

    private fun configureDrinksChart() {
        with(fragmentView.chartDrinks) {
            setNoDataText("")
            axisLeft.isEnabled = true
            axisLeft.setDrawGridLines(false)
            axisLeft.setDrawLabels(false)
            axisRight.isEnabled = false
            xAxis.isEnabled = true
            xAxis.position = XAxis.XAxisPosition.BOTTOM
            xAxis.setDrawGridLines(false)
            isDoubleTapToZoomEnabled = false
            isHighlightPerDragEnabled = false
            isHighlightPerTapEnabled = false
            legend.isEnabled = false
            setPinchZoom(false)
            isScaleXEnabled = false
            isScaleYEnabled = false
            isDragEnabled = false
            xAxis.valueFormatter = MyValueFormatter(chartXAxisOffset)
            xAxis.labelCount = chartPrecision
            description = Description().also { it.text = "" }
            xAxis.setDrawAxisLine(true)
            xAxis.axisMinimum = 0f
            xAxis.axisMaximum = (chartPrecision + 1).toFloat()
        }
    }

    private fun configureLeaksChart() {
        with(fragmentView.chartLeaks) {
            setNoDataText("")
            axisLeft.isEnabled = false
            axisLeft.setDrawLabels(false)
            axisRight.isEnabled = false
            xAxis.isEnabled = true
            xAxis.setDrawGridLines(false)
            isDoubleTapToZoomEnabled = false
            isHighlightPerDragEnabled = false
            isHighlightPerTapEnabled = false
            legend.isEnabled = false
            setPinchZoom(false)
            isScaleXEnabled = false
            isScaleYEnabled = false
            isDragEnabled = false
            //xAxis.valueFormatter = MyValueFormatter(chartXAxisOffset)
            xAxis.labelCount = chartPrecision
            description = Description().also { it.text = "" }
        }
    }

    private fun configureActivityChart() {
        with(fragmentView.chartActivity) {
            setNoDataText("")
            axisLeft.isEnabled = false
            axisLeft.setDrawLabels(false)
            axisRight.isEnabled = false
            xAxis.isEnabled = true
            xAxis.setDrawLabels(false)
            xAxis.position = XAxis.XAxisPosition.BOTTOM
            xAxis.setDrawGridLines(false)
            xAxis.setDrawAxisLine(true)
            xAxis.axisLineWidth = 2f
            xAxis.axisLineColor = Color.BLUE
            isDoubleTapToZoomEnabled = false
            isHighlightPerDragEnabled = false
            isHighlightPerTapEnabled = false
            legend.isEnabled = false
            setPinchZoom(false)
            isScaleXEnabled = false
            isScaleYEnabled = false
            isDragEnabled = false
            xAxis.valueFormatter = MyValueFormatter(chartXAxisOffset)
            xAxis.labelCount = chartPrecision
            description = Description().also { it.text = "" }
        }
    }

    private fun loadDrinksDetailedInfo() {
        for (drinkChartData in drinkChartData) {
            drinks.filter {
                it.type == drinkChartData.drinkType.name
            }.run {
                drinkChartData.tvDrinksNumber.text = this.count().toString()

                val volumeUnit = {
                    val favouriteVolumeUnitRawValue = SettingsManager.instance.get(Setting.IntType.FavouriteLiquidVolumeUnit)
                    resources.getStringArray(R.array.liquid_volume_units)[favouriteVolumeUnitRawValue]
                }()

                drinkChartData.tvDrinksQuantity.text = {
                    this.sumBy { it.quantity ?: 0 }.takeIf {
                        it != 0
                    }?.let {
                        "$it $volumeUnit"
                    } ?: ""
                }()
            }
        }
    }
}