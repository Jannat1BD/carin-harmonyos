package com.lifesensegroup.carin.view.fragment

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import com.github.mikephil.charting.charts.ScatterChart
import com.github.mikephil.charting.components.Description
import com.github.mikephil.charting.components.XAxis
import com.github.mikephil.charting.data.*
import com.lifesensegroup.carin.R
import com.lifesensegroup.carin.manager.DBManager
import com.lifesensegroup.carin.enumeration.DrinkType
import com.lifesensegroup.carin.enumeration.LiquidVolumeUnit
import com.lifesensegroup.carin.enumeration.Setting
import com.lifesensegroup.carin.manager.SettingsManager
import com.lifesensegroup.carin.model.DrinkChartData
import com.lifesensegroup.carin.util.MyValueFormatter
import com.lifesensegroup.carin.util.Utils
import com.lifesensegroup.carin.util.roundUpToNearestTen
import kotlinx.android.synthetic.main.fragment_measuring_day.view.*
import org.joda.time.DateTime
import java.util.*
import kotlin.NoSuchElementException


class MeasuringDayFragment(val dayNumber: Int) : Fragment() {

    private val measuringDay = DBManager.instance.getCycle(dayNumber)!!
    private val drinks = measuringDay.getDrinks()
    private val leaks = measuringDay.getLeaks()
    private lateinit var fragmentView: View
    private lateinit var drinkChartData : MutableList<DrinkChartData>

    private val chartStartingHourDate = Utils.getDateApproximatedToHourFrom(measuringDay.startDate!!)

    private val chartStartingHourOffset = DateTime(measuringDay.startDate!!).hourOfDay().get() * 60

    // precision to 1 minute
    // I set 25 hours to leave a bit of space around the start and end date and to set rounded hours
    // (ex. Cycle startDate: 8.10 - Cycle endDate: 8.10  -> Interval in the graph 8.00 - 9.00
    private val chartPrecision = 25 * 60

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        fragmentView = inflater.inflate(R.layout.fragment_measuring_day, container, false)

        fragmentView.tvDate.text = measuringDay.startDate?.let { Utils.getStringFromDate(it, Utils.dateFormatStandardDMY) } ?: ""

        fragmentView.tvLeaksCount.text = leaks.count().toString()

        setDrinkChartData()
        loadDrinksDetailedInfo()

        loadDrinksChart()
        loadLeaksAndActivityChart()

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

        val drinkDate = Date()

        for (drink in drinks) {
            drinkDate.time = drink.date!!.time
            val hour = (drinkDate.time - chartStartingHourDate.time) / 1000 / 60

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
            }
        }

        for (set in drinkChartData) {
            set.barDataSet?.let {
                with(it) {
                    setDrawValues(false)
                    color = set.drinkType.getColor()
                }
                dataSets.add(it)
            }
        }

        val barData = BarData(dataSets.toList())
        barData.barWidth = 26f

        fragmentView.chartDrinks.data = barData
        fragmentView.chartDrinks.invalidate()
    }

    private fun loadLeaksAndActivityChart() {
        configureLeaksChart()
        configureActivityChart()

        var leaksSet : ScatterDataSet? = null
        var activitySet : BarDataSet? = null

        val leaksDataSets = mutableListOf<ScatterDataSet>()
        val activityDataSets = mutableListOf<BarDataSet>()

        val leakDate = Date()

        for (leak in leaks) {
            leakDate.time = leak.startDate!!.time
            val hour = (leakDate.time - chartStartingHourDate.time) / 1000 / 60
            val leakEntry = Entry(hour.toFloat(), 1f)
            val activityEntry = BarEntry(hour.toFloat(), leak.activity?.roundUpToNearestTen()!!.toFloat())

            leaksSet?.let { dataSet ->
                val oldEntries = dataSet.values.toMutableList()
                val newEntries = oldEntries.also { it.add(leakEntry) }
                leaksSet = ScatterDataSet(newEntries, "")
            } ?: run {
                leaksSet = ScatterDataSet(listOf(leakEntry), "")
            }

            activitySet?.let { dataSet ->
                val oldEntries = dataSet.values.toMutableList()
                val newEntries = oldEntries.also { it.add(activityEntry) }
                activitySet = BarDataSet(newEntries, "")
            } ?: run {
                activitySet = BarDataSet(listOf(activityEntry), "")
            }
        }

        leaksSet?.let {
            with(it) {
                color = resources.getColor(R.color.lifesense_dark_green)
                scatterShapeSize = 24f
                setScatterShape(ScatterChart.ScatterShape.CIRCLE)
                setDrawValues(false)
                leaksDataSets.add(it)
            }
        }

        activitySet?.let {
            with(it) {
                color = resources.getColor(R.color.blue)
                setDrawValues(false)
                activityDataSets.add(it)
            }
        }

        fragmentView.chartLeaks.data = ScatterData(leaksDataSets.toList())
        fragmentView.chartLeaks.invalidate()

        val activityBarData = BarData(activityDataSets.toList())
        activityBarData.barWidth = 26f
        fragmentView.chartActivity.data = activityBarData
        fragmentView.chartActivity.invalidate()
    }

    private fun configureDrinksChart() {
        with(fragmentView.chartDrinks) {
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
        with(fragmentView.chartLeaks) {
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
        with(fragmentView.chartActivity) {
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

    private fun loadDrinksDetailedInfo() {
        for (drinkChartData in drinkChartData) {
            drinks.filter {
                it.type == drinkChartData.drinkType.name
            }.run {
                drinkChartData.tvDrinksNumber.text = this.count().toString()

                val volumeUnitIntValue = SettingsManager.instance.get(Setting.IntType.FavouriteLiquidVolumeUnit)
                val volumeUnit = LiquidVolumeUnit.from(volumeUnitIntValue)

                drinkChartData.tvDrinksQuantity.text = {
                    this.sumBy { it.quantity ?: 0 }.takeIf {
                        it != 0
                    }?.let {
                        val convertedQuantity = Utils.convert(it, LiquidVolumeUnit.Ml, volumeUnit ?: LiquidVolumeUnit.Ml)
                        val stringVolumeUnit = resources.getStringArray(R.array.liquid_volume_units)[volumeUnitIntValue]
                        "$convertedQuantity $stringVolumeUnit"
                    } ?: ""
                }()
            }
        }
    }
}