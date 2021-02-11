package com.lifesensegroup.carin.model

import org.junit.Test

import org.junit.Assert.*
import java.util.*

class DBEntryTest {

    var dbEntryTest : DBEntry = DBEntry();

    @Test
    fun testIdDType() {
        if (dbEntryTest.id is Long?) {
            assert(true)
            return
        }
        assert(false)
    }

    @Test
    fun testTypeDType() {
        if (dbEntryTest.type is String?) {
            assert(true)
            return
        }
        assert(false)
    }

    @Test
    fun testgetValueDType() {
        if (dbEntryTest.value is Int?) {
            assert(true)
            return
        }
        assert(false)
    }

    @Test
    fun testgetDateDType() {
        if (dbEntryTest.date is Date?) {
            assert(true)
            return
        }
        assert(false)
    }

    @Test
    fun testgetExtraInfoDType() {
        if (dbEntryTest.extraInfo is String?) {
            assert(true)
            return
        }
        assert(false)
    }
}