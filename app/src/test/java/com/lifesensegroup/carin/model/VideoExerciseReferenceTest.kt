package com.lifesensegroup.carin.model

import org.junit.Test

import org.junit.Assert.*

class VideoExerciseReferenceTest {

    var videoExerciseReferenceTest : VideoExerciseReference = VideoExerciseReference()

    @Test
    fun testCodeDType() {
        if (videoExerciseReferenceTest.code is String?) {
            assert(true)
            return
        }
        assert(false)
    }

    @Test
    fun testWeekDType() {
        if (videoExerciseReferenceTest.week is Int?) {
            assert(true)
            return
        }
        assert(false)
    }

    @Test
    fun testFibersDType() {
        if (videoExerciseReferenceTest.fibers is String?) {
            assert(true)
            return
        }
        assert(false)
    }
}