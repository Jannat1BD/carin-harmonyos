package com.lifesensegroup.carin.model

import org.junit.Test

import org.junit.Assert.*

class VideoTutorialTest {

    var videoTutorialTest : VideoTutorial = VideoTutorial(0, "Week 1", "www.lsg.com")

    @Test
    fun `test data type of number`() {
        if (videoTutorialTest.number is Int) {
            assert(true)
            return
        }
        assert(false)
    }

    @Test
    fun `test data type of title`() {
        if (videoTutorialTest.title is String) {
            assert(true)
            return
        }
        assert(false)
    }

    @Test
    fun `test data type of link`() {
        if (videoTutorialTest.link is String) {
            assert(true)
            return
        }
        assert(false)
    }
}