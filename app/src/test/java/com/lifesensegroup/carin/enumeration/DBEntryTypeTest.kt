package com.lifesensegroup.carin.enumeration

import junitparams.Parameters
import org.hamcrest.CoreMatchers.`is`
import org.hamcrest.CoreMatchers.notNullValue
import org.junit.Assert.assertThat
import org.junit.Test

class DBEntryTypeTest {

    @Test
    fun `testing enum of types`() {
        // approach is inspired from here: https://stackoverflow.com/q/1079700

        val arrayOfTypes =
                arrayOf("MeasuringDayStarted", "MeasuringDayFinished",
                        "MeasuringDayStopped", "Leak", "Drink", "Dry",
                        "Video", "AppInstalled", "AppUpdated", "Progress",
                        "SentimentStart", "SentimentEnd")
        for (type in arrayOfTypes) {
            assertThat(DBEntryType.valueOf(type), `is`(notNullValue()))
            println("$type exists")
        }
    }
}