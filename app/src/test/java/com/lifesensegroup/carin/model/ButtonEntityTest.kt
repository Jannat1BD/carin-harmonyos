package com.lifesensegroup.carin.model

import org.junit.Test

import org.junit.Assert.*

class ButtonEntityTest {

    var buttonEntityTest : ButtonEntity = ButtonEntity()

    @Test
    fun `test type() method`() {
        var expected = ListEntityEnum.Button
        var classResult = buttonEntityTest.type()
        assertEquals(expected, classResult)
    }
}