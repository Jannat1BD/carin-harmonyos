package com.lifesensegroup.carin.model

import com.lifesensegroup.carin.manager.ProfileManager
import org.junit.Test

import org.junit.Assert.*

class WeeklyVideoCodesTest {

    var weeklyVideoCodesTest : WeeklyVideoCodes = WeeklyVideoCodes(1, listOf("Aha", "Bhb"), null)

    @Test
    fun testWeekDType() {
        if (weeklyVideoCodesTest.week is Int) {
            assert(true)
            return
        }
        assert(false)
    }

    @Test
    fun testCodesDType() {
        if (weeklyVideoCodesTest.codes is List<String>) {
            assert(true)
            return
        }
        assert(false)
    }

    @Test
    fun testFibersDType() {
        if (weeklyVideoCodesTest.fibers is ProfileManager.TargetFibersValues?) {
            assert(true)
            return
        }
        assert(false)
    }
}