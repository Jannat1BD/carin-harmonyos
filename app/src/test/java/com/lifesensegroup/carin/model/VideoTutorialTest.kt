package com.lifesensegroup.carin.model

import org.junit.Test

import org.junit.Assert.*

class VideoTutorialTest {

    var videoTutorialTest : VideoTutorial = VideoTutorial(0, "Week 1", "www.lsg.com")

    @Test
    fun testNumberDType() {
        if (videoTutorialTest.number is Int) {
            assert(true)
            return
        }
        assert(false)
    }

    @Test
    fun testTitleDType() {
        if (videoTutorialTest.title is String) {
            assert(true)
            return
        }
        assert(false)
    }

    @Test
    fun testLinkDType() {
        if (videoTutorialTest.link is String) {
            assert(true)
            return
        }
        assert(false)
    }
}