package com.lifesensegroup.carin.model

import com.github.mikephil.charting.data.BarData
import com.github.mikephil.charting.data.ScatterData
import org.junit.Test

import org.junit.Assert.*

class MeasureCellTest {

    var measureCellTest : MeasureCell = MeasureCell()

    @Test
    fun testCycleNumberDType() {
        if (measureCellTest.cycleNumber is Int?) {
            assert(true)
            return
        }
        assert(false)
    }

    @Test
    fun testDrinksDataDType() {
        if (measureCellTest.drinksData is BarData?) {
            assert(true)
            return
        }
        assert(false)
    }

    @Test
    fun testLeaksDataDType() {
        if (measureCellTest.leaksData is ScatterData?) {
            assert(true)
            return
        }
        assert(false)
    }

    @Test
    fun testActivityDataDType() {
        if (measureCellTest.activityData is ScatterData?) {
            assert(true)
            return
        }
        assert(false)
    }

    @Test
    fun testCycleDaysDType() {
        if (measureCellTest.cycleDays is ArrayList<CycleDay>?) {
            assert(true)
            return
        }
        assert(false)
    }

    @Test
    fun testAddLeak() {
        var expectedValue = 1
        measureCellTest.addLeak()
        assertEquals(expectedValue, measureCellTest.getLeaksNumber())
    }
}