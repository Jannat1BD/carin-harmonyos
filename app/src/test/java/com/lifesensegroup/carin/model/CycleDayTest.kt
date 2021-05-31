package com.lifesensegroup.carin.model

import com.lifesensegroup.carin.enumeration.DrinkType
import org.junit.Test

import org.junit.Assert.*

class CycleDayTest {

    var cycleDayTest : CycleDay = CycleDay(1)

    @Test
    fun `testing if all variables are initialised with 0`() {
        if (cycleDayTest.numCoffee == 0 &&
                cycleDayTest.numAlcohol == 0 &&
                cycleDayTest.numWater == 0 &&
                cycleDayTest.numTea == 0 &&
                cycleDayTest.numCarbonated == 0 &&
                cycleDayTest.numNonCarbonated == 0 &&
                cycleDayTest.coffeeQuantity == 0 &&
                cycleDayTest.teaQuantity == 0 &&
                cycleDayTest.carbonatedQuantity == 0 &&
                cycleDayTest.nonCarbonatedQuantity == 0 &&
                cycleDayTest.waterQuantity == 0 &&
                cycleDayTest.alcoholQuantity == 0 &&
                cycleDayTest.numLeaks == 0)
        {
            assert(true)
            return
        }
        assert(false)
    }


    @Test
    fun `testing add() method`() {
        var initialisedPlusOne = 1
        cycleDayTest.add(DrinkType.Water)
        cycleDayTest.add(DrinkType.NonCarbonated)
        cycleDayTest.add(DrinkType.Coffee)
        cycleDayTest.add(DrinkType.Carbonated)
        cycleDayTest.add(DrinkType.Alcohol)
        cycleDayTest.add(DrinkType.Tea)

        assertEquals(initialisedPlusOne, cycleDayTest.numWater)
        assertEquals(initialisedPlusOne, cycleDayTest.numNonCarbonated)
        assertEquals(initialisedPlusOne, cycleDayTest.numCoffee)
        assertEquals(initialisedPlusOne, cycleDayTest.numCarbonated)
        assertEquals(initialisedPlusOne, cycleDayTest.numAlcohol)
        assertEquals(initialisedPlusOne, cycleDayTest.numTea)

    }

    @Test
    fun `testing increaseQuantityOf() method`() {
        cycleDayTest.increaseQuantityOf(DrinkType.Water, -2)
        cycleDayTest.increaseQuantityOf(DrinkType.NonCarbonated, -1)
        cycleDayTest.increaseQuantityOf(DrinkType.Coffee, 0)
        cycleDayTest.increaseQuantityOf(DrinkType.Carbonated, 1)
        cycleDayTest.increaseQuantityOf(DrinkType.Alcohol, 2)
        cycleDayTest.increaseQuantityOf(DrinkType.Tea, 3)

        assertEquals(-2, cycleDayTest.waterQuantity)
        assertEquals(-1, cycleDayTest.nonCarbonatedQuantity)
        assertEquals(0, cycleDayTest.coffeeQuantity)
        assertEquals(1, cycleDayTest.carbonatedQuantity)
        assertEquals(2, cycleDayTest.alcoholQuantity)
        assertEquals(3, cycleDayTest.teaQuantity)
    }

    @Test
    fun `testing addLeak() method`() {
        cycleDayTest.addLeak()
        assertEquals(1, cycleDayTest.numLeaks)
    }

    @Test
    fun `test data type of number`() {
        if (cycleDayTest.number is Int) {
            assert(true)
            return
        }
        assert(false)
    }
}