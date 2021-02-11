package com.lifesensegroup.carin.model

import org.junit.Test

import org.junit.Assert.*

class DateComponentTest {

    var dateComponentTest : DateComponent = DateComponent(0, "sec")

    @Test
    fun testValueDType() {
        if (dateComponentTest.value is Int) {
            assert(true)
            return
        }
        assert(false)
    }

    @Test
    fun testTimeUnitDType() {
        if (dateComponentTest.timeUnit is String) {
            assert(true)
            return
        }
        assert(false)
    }
}