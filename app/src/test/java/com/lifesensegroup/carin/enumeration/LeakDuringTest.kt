package com.lifesensegroup.carin.enumeration

import org.hamcrest.CoreMatchers
import org.junit.Test

import org.junit.Assert.*

class LeakDuringTest {

    @Test
    fun `testing enum of types`() {
        // approach is inspired from here: https://stackoverflow.com/q/1079700

        val arrayOfTypes =
                arrayOf("Sleeping", "Sneezing",
                        "Exercising", "StayingStill")
        for (type in arrayOfTypes) {
            assertThat(LeakDuring.valueOf(type), CoreMatchers.`is`(CoreMatchers.notNullValue()))
            println("$type exists")
        }
    }
}