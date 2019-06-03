package com.lifesensegroup.carin.model

import com.github.mikephil.charting.data.BarData
import com.github.mikephil.charting.data.ScatterData
import com.lifesensegroup.carin.enumeration.DrinkType
import java.util.*

class MeasuringDayChart {

    //var cycleNumber: Int? = null
    var numberOfLeaks: Int = 0

    var drinksData: BarData? = null
    var leaksData: ScatterData? = null
    var activityData: ScatterData? = null

    fun increaseLeaksNumber(){
        numberOfLeaks++
    }

    var drinks = mutableListOf(
            DrinkChartComponent(DrinkType.Alcohol, 0, null),
            DrinkChartComponent(DrinkType.Carbonated, 0, null),
            DrinkChartComponent(DrinkType.Coffee, 0, null),
            DrinkChartComponent(DrinkType.NonCarbonated, 0, null),
            DrinkChartComponent(DrinkType.Tea, 0, null),
            DrinkChartComponent(DrinkType.Water, 0, null)
    )


}