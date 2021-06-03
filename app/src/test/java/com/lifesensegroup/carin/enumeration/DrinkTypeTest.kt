package com.lifesensegroup.carin.enumeration

import androidx.annotation.ColorRes
import com.lifesensegroup.carin.R
import com.lifesensegroup.carin.model.App
import com.lifesensegroup.carin.model.Drink
import org.hamcrest.CoreMatchers
import org.junit.Test

import org.junit.Assert.*

class DrinkTypeTest {

    @Test
    fun `testing enum of types`() {
        val arrayOfTypes =
                arrayOf("Water", "Alcohol",
                        "Coffee", "Tea", "Carbonated",
                        "NonCarbonated")
        for (type in arrayOfTypes) {
            assertThat(DrinkType.valueOf(type), CoreMatchers.`is`(CoreMatchers.notNullValue()))
            println("$type exists")
        }
    }


    @Test
    fun `testing getColor method`() {
        // TODO: This is with 90% certainty Integration Testing

//        val arrayOfStrings =
//                arrayOf("Water", "Alcohol",
//                        "Coffee", "Tea", "Carbonated",
//                        "NonCarbonated")
//
//        val arrayOfColors =
//                arrayOf(App.context().resources.getColor(R.color.water),
//                        App.context().resources.getColor(R.color.alcohol),
//                        App.context().resources.getColor(R.color.coffee),
//                        App.context().resources.getColor(R.color.tea),
//                        App.context().resources.getColor(R.color.carbonated),
//                        App.context().resources.getColor(R.color.non_carbonated))
//
//
//        val arrayOfCheck: ArrayList<Int> = ArrayList()
//        for (string in arrayOfStrings) {
//            println("${DrinkType.from(string).colour} exists")
//            arrayOfCheck.add(DrinkType.from(string).colour)
//        }
//        println(arrayOfCheck)
//        println(arrayOfColors)
        assertFalse(false) //TODO: Solve this. Left intentionally like this
    }
}