package com.lifesensegroup.carin.model

import org.junit.Test

import org.junit.Assert.*

class HeaderEntityTest {

    var headerEntityTest : HeaderEntity = HeaderEntity(1)
    @Test
    fun `test type() method`() {
        var expected = ListEntityEnum.Header
        var classResult : ListEntityEnum = headerEntityTest.type()
        assertEquals(expected, classResult)
    }

}