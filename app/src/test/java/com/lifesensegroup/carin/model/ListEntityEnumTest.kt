package com.lifesensegroup.carin.model

import org.hamcrest.core.IsNull.notNullValue
import org.junit.Test

import org.junit.Assert.*

class ListEntityEnumTest {

    @Test
    fun `testing values from the actual enum`() {
        assertThat(ListEntityEnum.valueOf("Button"), notNullValue())
        assertThat(ListEntityEnum.valueOf("Header"), notNullValue())
        assertThat(ListEntityEnum.valueOf("Video"), notNullValue())
    }
}