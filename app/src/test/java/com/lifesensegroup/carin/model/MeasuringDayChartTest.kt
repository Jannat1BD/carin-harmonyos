package com.lifesensegroup.carin.model

import com.github.mikephil.charting.data.BarData
import com.github.mikephil.charting.data.ScatterData
import com.lifesensegroup.carin.enumeration.DrinkType
import org.junit.Test

import org.junit.Assert.*

class MeasuringDayChartTest {

    var measuringDayChartTest : MeasuringDayChart = MeasuringDayChart()

    @Test
    fun `test data type of numberOfLeaks`() {
        if (measuringDayChartTest.numberOfLeaks is Int) {
            assert(true)
            return
        }
        assert(false)
    }

    @Test
    fun `test data type of drinksData`() {
        if (measuringDayChartTest.drinksData is BarData?) {
            assert(true)
            return
        }
        assert(false)
    }

    @Test
    fun `test data type of leaksData`() {
        if (measuringDayChartTest.leaksData is ScatterData?) {
            assert(true)
            return
        }
        assert(false)
    }

    @Test
    fun `test data type of activityData`() {
        if (measuringDayChartTest.activityData is ScatterData?) {
            assert(true)
            return
        }
        assert(false)
    }

    @Test
    fun `test data type of drinks`() {
        println(measuringDayChartTest.drinks)
        if (measuringDayChartTest.drinks is MutableList<*>) {
            for (drink in measuringDayChartTest.drinks)
            {
                if (drink.drinkType != DrinkType.Alcohol &&
                        drink.drinkType != DrinkType.Carbonated &&
                        drink.drinkType != DrinkType.Coffee &&
                        drink.drinkType != DrinkType.NonCarbonated &&
                        drink.drinkType != DrinkType.Tea &&
                        drink.drinkType != DrinkType.Water)
                {
                    assert(false)
                    return
                }
            }
            assert(true)
            return
        }
        assert(false)
    }

    @Test
    fun `testing increaseLeaksNumber() method`() {
        var expectedNumberOfLeaks : Int = 1
        measuringDayChartTest.increaseLeaksNumber()
        assertEquals(expectedNumberOfLeaks, measuringDayChartTest.numberOfLeaks)
    }
}