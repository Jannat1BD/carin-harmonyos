package com.lifesensegroup.carin.model

import org.junit.Test

import org.junit.Assert.*
import java.util.*

class CycleTest {

    // LATER: see down

    var cycleTest : Cycle = Cycle()

    @Test
    fun `test data type of isFinished`() {
        if (cycleTest.isFinished is Boolean) {
            assert(true)
            return
        }
        assert(false)
    }

    @Test
    fun `test value of isFinished`() {
        if (!cycleTest.isFinished)
        {
            assert(true)
            return
        }
        assert(false)
    }

    @Test
    fun `test data type of number`() {
        if (cycleTest.number is Int?) {
            assert(true)
            return
        }
        assert(false)
    }

    @Test
    fun `test data type of startDate`() {
        if (cycleTest.startDate is Date?) {
            assert(true)
            return
        }
        assert(false)
    }

    @Test
    fun getDrinks() {
        //LATER: Integration Tests Phase
    }

    @Test
    fun getLeaks() {
        //LATER: Integration Tests Phase
    }

    @Test
    fun getWetTime() {
        //LATER: Integration Tests Phase
    }

    @Test
    fun getProgress() {
        //LATER: Integration Tests Phase
    }

    @Test
    fun getEndDate() {
    }
}
