package com.lifesensegroup.carin.model

import org.junit.Test

import org.junit.Assert.*

class VideoExerciseTest {

    var videoExerciseTest : VideoExercise = VideoExercise("A1B1", "Crunches", "This is an exercise", "www.lsg.com", "thumb.jpg", 1)

    @Test
    fun `test of type() method`() {
        var expected = ListEntityEnum.Video
        var classResult : ListEntityEnum = videoExerciseTest.type()
        assertEquals(expected, classResult)
    }

    @Test
    fun `test data type of code`() {
        if (videoExerciseTest.code is String) {
            assert(true)
            return
        }
        assert(false)
    }

    @Test
    fun `test data type of title`() {
        if (videoExerciseTest.title is String) {
            assert(true)
            return
        }
        assert(false)
    }

    @Test
    fun `test data type of description`() {
        if (videoExerciseTest.description is String) {
            assert(true)
            return
        }
        assert(false)
    }

    @Test
    fun `test data type of link`() {
        if (videoExerciseTest.link is String) {
            assert(true)
            return
        }
        assert(false)
    }

    @Test
    fun `test data type of thumb`() {
        if (videoExerciseTest.thumb is String) {
            assert(true)
            return
        }
        assert(false)
    }

    @Test
    fun `test data type of week`() {
        if (videoExerciseTest.week is Int) {
            assert(true)
            return
        }
        assert(false)
    }
}