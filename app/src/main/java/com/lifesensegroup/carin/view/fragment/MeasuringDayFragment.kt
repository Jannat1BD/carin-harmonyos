package com.lifesensegroup.carin.view.fragment

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import com.lifesensegroup.carin.R
import com.lifesensegroup.carin.manager.DBManager
import com.github.mikephil.charting.data.BarData
import com.lifesensegroup.carin.enumeration.DrinkType
import com.github.mikephil.charting.data.BarDataSet
import com.github.mikephil.charting.data.BarEntry
import com.lifesensegroup.carin.model.DrinkChartData
import com.lifesensegroup.carin.model.MeasuringDayChart
import kotlinx.android.synthetic.main.fragment_measuring_day.view.*
import java.util.*


class MeasuringDayFragment(val dayNumber: Int) : Fragment() {

    private var measuringDay = DBManager.instance.getCycle(dayNumber)!!

    private var measuringDayChart = MeasuringDayChart()

    private lateinit var fragmentView: View

    private lateinit var chartData : MutableList<DrinkChartData>

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        fragmentView = inflater.inflate(R.layout.fragment_measuring_day, container, false)

        setChartData()
        loadDrinksChart()
        loadDrinksDetailedInfo()

        return fragmentView
    }

    private fun setChartData() {
        chartData = mutableListOf(
                DrinkChartData(DrinkType.Alcohol, null, fragmentView.tvAlcoholNumber, fragmentView.tvAlcoholQuantity),
                DrinkChartData(DrinkType.Carbonated, null, fragmentView.tvCarbonatedNumber, fragmentView.tvCarbonatedQuantity),
                DrinkChartData(DrinkType.Coffee, null, fragmentView.tvCoffeeNumber, fragmentView.tvCoffeeQuantity),
                DrinkChartData(DrinkType.NonCarbonated, null, fragmentView.tvNonCarbonatedNumber, fragmentView.tvNonCarbonatedQuantity),
                DrinkChartData(DrinkType.Tea, null, fragmentView.tvTeaNumber, fragmentView.tvTeaQuantity),
                DrinkChartData(DrinkType.Water, null, fragmentView.tvWaterNumber, fragmentView.tvWaterQuantity)
        )
    }

    private fun loadDrinksChart() {
        //Define the values of the x axis, ranging from 0 to the number of quarters of hour in a day
        val numSteps = 24 * 4
        val xVals = IntArray(numSteps + 1)
        for (i in 0..numSteps) {
            xVals[i] = i
        }
        val stringVals = arrayOfNulls<String>(numSteps + 1)
        for (i in xVals) {
            stringVals[i] = i.toString()
        }

        val dataSets = mutableListOf<BarDataSet>()

        val drinks = measuringDay.drinks

        if (drinks.isNotEmpty()) {
            val drinkDate = Calendar.getInstance()
            val cycleDate = Calendar.getInstance()
            cycleDate.time = measuringDay.startDate


            for (drink in drinks) {
                drinkDate.time = drink.date
                val hour = ((drinkDate.timeInMillis - cycleDate.timeInMillis) / 1000 / 60 / 15)

                val drinkType = try { DrinkType.from(drink.type!!)
                    } catch (e: NoSuchElementException) {
                    e.printStackTrace()
                    break
                }

                chartData.first {
                    it.drinkType == drinkType
                }.run {
                    val entry = BarEntry(drink.quantity!!.toFloat(), hour.toFloat())
                    this.barDataSet?.addEntry(entry) ?: run {
                        this.barDataSet = BarDataSet(listOf(entry), "")
                        this.barDataSet?.setDrawValues(false)
                    }
                }
            }

            for (set in chartData) {
                set.barDataSet?.let { barDataSet ->
                    dataSets.add(barDataSet)
                    barDataSet.color = set.drinkType.getColor()
                }
            }

            fragmentView.chartDrinks.data = BarData(dataSets.toList())
            fragmentView.chartDrinks.invalidate()
        }
    }

    private fun loadLeaksChart() {

    }

    private fun loadDrinksDetailedInfo() {
        for (drinkChartData in chartData) {
            measuringDay.drinks.filter {
                it.type == drinkChartData.drinkType.name
            }.run {
                drinkChartData.tvDrinksNumber.text = this.count().toString()
                drinkChartData.tvDrinksQuantity.text = this.sumBy {
                    it.quantity ?: 0
                }.toString()
            }
        }
    }
}