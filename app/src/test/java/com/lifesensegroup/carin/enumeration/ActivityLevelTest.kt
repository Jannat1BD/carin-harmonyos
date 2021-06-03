package com.lifesensegroup.carin.enumeration

import junitparams.JUnitParamsRunner
import junitparams.Parameters
import org.junit.Test

import org.junit.Assert.*
import org.junit.runner.RunWith

@RunWith(JUnitParamsRunner::class)
class ActivityLevelTest {


    @Test
    @Parameters(value = [
        "2, true",
        "-11, true",
        "-9999, true",
        "10, true",
        "11, false",
        "9999, false"
    ])
    fun `testing boundaries of low`(inputNumber: Int, expectedResult : Boolean) {
        val activityLevelTest = ActivityLevel

        assertEquals(activityLevelTest.isLow(inputNumber), expectedResult)
    }

    @Test
    @Parameters(value = [
        "100, true",
        "55, true",
        "-9999, false",
        "11, true",
        "10, false",
        "101, false"
    ])
    fun `testing boundaries of medium`(inputNumber: Int, expectedResult : Boolean) {
        val activityLevelTest = ActivityLevel

        assertEquals(activityLevelTest.isMedium(inputNumber), expectedResult)
    }

    @Test
    @Parameters(value = [
        "101, true",
        "9999, true",
        "-9999, false",
        "100, false",
        "150, true",
        "200, true"
    ])
    fun `testing boundaries of high`(inputNumber: Int, expectedResult : Boolean) {
        val activityLevelTest = ActivityLevel

        assertEquals(activityLevelTest.isHigh(inputNumber), expectedResult)
    }


}