package com.lifesensegroup.carin.model

import org.junit.Test

import org.junit.Assert.*
import java.util.*

class LeakTest {

    var leakTest : Leak = Leak()

    @Test
    fun testIdDType() {
        if (leakTest.id is Long?) {
            assert(true)
            return
        }
        assert(false)
    }

    @Test
    fun testActivityDType() {
        if (leakTest.activity is Int?) {
            assert(true)
            return
        }
        assert(false)
    }

    @Test
    fun testCycleNumberDType() {
        if (leakTest.cycleNumber is Int?) {
            assert(true)
            return
        }
        assert(false)
    }

    @Test
    fun testStartDateDType() {
        if (leakTest.startDate is Date?) {
            assert(true)
            return
        }
        assert(false)
    }

    @Test
    fun testEndDateDType() {
        if (leakTest.endDate is Date?) {
            assert(true)
            return
        }
        assert(false)
    }

    @Test
    fun testGetDuration() {
        // LATER: Integration Tests Phase

    }
}
