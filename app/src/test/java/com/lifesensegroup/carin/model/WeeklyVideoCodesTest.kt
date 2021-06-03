package com.lifesensegroup.carin.model

import com.lifesensegroup.carin.manager.ProfileManager
import org.junit.Test

import org.junit.Assert.*

class WeeklyVideoCodesTest {

    var weeklyVideoCodesTest : WeeklyVideoCodes = WeeklyVideoCodes(1, listOf("Aha", "Bhb"), null)

    @Test
    fun `test data type of week`() {
        if (weeklyVideoCodesTest.week is Int) {
            assert(true)
            return
        }
        assert(false)
    }

    @Test
    fun `test data type of codes`() {
        if (weeklyVideoCodesTest.codes is List<String>) {
            assert(true)
            return
        }
        assert(false)
    }

    @Test
    fun `test data type of fibers`() {
        if (weeklyVideoCodesTest.fibers is ProfileManager.TargetFibersValues?) {
            assert(true)
            return
        }
        assert(false)
    }
}