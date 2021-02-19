package com.lifesensegroup.carin.model

import org.junit.Test

import org.junit.Assert.*

class DateComponentTest {

    var dateComponentTest : DateComponent = DateComponent(0, "sec")

    @Test
    fun `test data type of value`() {
        if (dateComponentTest.value is Int) {
            assert(true)
            return
        }
        assert(false)
    }

    @Test
    fun `test data type of timeUnit`() {
        if (dateComponentTest.timeUnit is String) {
            assert(true)
            return
        }
        assert(false)
    }
}