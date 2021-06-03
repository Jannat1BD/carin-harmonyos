package com.lifesensegroup.carin.model

import com.github.mikephil.charting.data.BarData
import com.github.mikephil.charting.data.ScatterData
import org.junit.Test

import org.junit.Assert.*

class MeasureCellTest {

    var measureCellTest : MeasureCell = MeasureCell()

    @Test
    fun `test data type of cycleNumber`() {
        if (measureCellTest.cycleNumber is Int?) {
            assert(true)
            return
        }
        assert(false)
    }

    @Test
    fun `test data type of drinksData`() {
        if (measureCellTest.drinksData is BarData?) {
            assert(true)
            return
        }
        assert(false)
    }

    @Test
    fun `test data type of leaksData`() {
        if (measureCellTest.leaksData is ScatterData?) {
            assert(true)
            return
        }
        assert(false)
    }

    @Test
    fun `test data type of activityData`() {
        if (measureCellTest.activityData is ScatterData?) {
            assert(true)
            return
        }
        assert(false)
    }

    @Test
    fun `test data type of cycleDays`() {
        if (measureCellTest.cycleDays is ArrayList<CycleDay>?) {
            assert(true)
            return
        }
        assert(false)
    }

    @Test
    fun `testing addLeak() method`() {
        var expectedValue = 1
        measureCellTest.addLeak()
        assertEquals(expectedValue, measureCellTest.getLeaksNumber())
    }
}