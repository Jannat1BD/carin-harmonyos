package com.lifesensegroup.carin.model

import org.junit.Test

import org.junit.Assert.*
import java.util.*

class LeakTest {

    var leakTest : Leak = Leak()

    @Test
    fun `test data type of id`() {
        if (leakTest.id is Long?) {
            assert(true)
            return
        }
        assert(false)
    }

    @Test
    fun `test data type of activity`() {
        if (leakTest.activity is Int?) {
            assert(true)
            return
        }
        assert(false)
    }

    @Test
    fun `test data type of cycleNumber`() {
        if (leakTest.cycleNumber is Int?) {
            assert(true)
            return
        }
        assert(false)
    }

    @Test
    fun `test data type of startDate`() {
        if (leakTest.startDate is Date?) {
            assert(true)
            return
        }
        assert(false)
    }

    @Test
    fun `test data type of endDate`() {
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
