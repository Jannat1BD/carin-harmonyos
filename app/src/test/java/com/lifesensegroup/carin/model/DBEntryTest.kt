package com.lifesensegroup.carin.model

import org.junit.Test

import org.junit.Assert.*
import java.util.*

class DBEntryTest {

    var dbEntryTest : DBEntry = DBEntry();

    @Test
    fun `test data type of id`() {
        if (dbEntryTest.id is Long?) {
            assert(true)
            return
        }
        assert(false)
    }

    @Test
    fun `test data type of type`() {
        if (dbEntryTest.type is String?) {
            assert(true)
            return
        }
        assert(false)
    }

    @Test
    fun `test data type of value`() {
        if (dbEntryTest.value is Int?) {
            assert(true)
            return
        }
        assert(false)
    }

    @Test
    fun `test data type of date`() {
        if (dbEntryTest.date is Date?) {
            assert(true)
            return
        }
        assert(false)
    }

    @Test
    fun `test data type of extraInfo`() {
        if (dbEntryTest.extraInfo is String?) {
            assert(true)
            return
        }
        assert(false)
    }
}