package com.lifesensegroup.carin.model

import org.junit.Test

import org.junit.Assert.*

class VideoExerciseTest {

    var videoExerciseTest : VideoExercise = VideoExercise("A1B1", "Crunches", "This is an exercise", "www.lsg.com", "thumb.jpg", 1)

    @Test
    fun typeTest() {
        var expected = ListEntityEnum.Video
        var classResult : ListEntityEnum = videoExerciseTest.type()
        assertEquals(expected, classResult)
    }

    @Test
    fun testCodeDType() {
        if (videoExerciseTest.code is String) {
            assert(true)
            return
        }
        assert(false)
    }

    @Test
    fun testTitleDType() {
        if (videoExerciseTest.title is String) {
            assert(true)
            return
        }
        assert(false)
    }

    @Test
    fun testDescriptionDType() {
        if (videoExerciseTest.description is String) {
            assert(true)
            return
        }
        assert(false)
    }

    @Test
    fun testLinkDType() {
        if (videoExerciseTest.link is String) {
            assert(true)
            return
        }
        assert(false)
    }

    @Test
    fun testThumbDType() {
        if (videoExerciseTest.thumb is String) {
            assert(true)
            return
        }
        assert(false)
    }

    @Test
    fun testWeekDType() {
        if (videoExerciseTest.week is Int) {
            assert(true)
            return
        }
        assert(false)
    }
}