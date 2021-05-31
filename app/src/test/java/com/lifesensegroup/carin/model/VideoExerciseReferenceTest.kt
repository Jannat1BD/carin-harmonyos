package com.lifesensegroup.carin.model

import org.junit.Test

import org.junit.Assert.*

class VideoExerciseReferenceTest {

    var videoExerciseReferenceTest : VideoExerciseReference = VideoExerciseReference()

    @Test
    fun `test data type of code`() {
        if (videoExerciseReferenceTest.code is String?) {
            assert(true)
            return
        }
        assert(false)
    }

    @Test
    fun `test data type of week`() {
        if (videoExerciseReferenceTest.week is Int?) {
            assert(true)
            return
        }
        assert(false)
    }

    @Test
    fun `test data type of fibers`() {
        if (videoExerciseReferenceTest.fibers is String?) {
            assert(true)
            return
        }
        assert(false)
    }
}