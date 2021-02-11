package com.lifesensegroup.carin.model

import com.lifesensegroup.carin.enumeration.DrinkType
import org.junit.Test

import org.junit.Assert.*
import java.util.*

class DrinkChartComponentTest {

    var drinkChartComponentTest : DrinkChartComponent = DrinkChartComponent(DrinkType.Alcohol,  0, null)

    @Test
    fun testDrinkTypeDType() {
        if (drinkChartComponentTest.drinkType is DrinkType) {
            assert(true)
            return
        }
        assert(false)
    }

    @Test
    fun testQuantityDType() {
        if (drinkChartComponentTest.quantity is Int) {
            assert(true)
            return
        }
        assert(false)
    }

    @Test
    fun testDateDType() {
        if (drinkChartComponentTest.date is Date?) {
            assert(true)
            return
        }
        assert(false)
    }
}