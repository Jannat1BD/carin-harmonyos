package com.lifesensegroup.carin.model

import org.junit.Test

import org.junit.Assert.*

class LibraryTest {

    var libraryTest : Library = Library("A", "AB", "AB BV", "CC")
    @Test
    fun testNameDType() {
        if (libraryTest.name is String) {
            assert(true)
            return
        }
        assert(false)
    }

    @Test
    fun testLinkDType() {
        if (libraryTest.link is String) {
            assert(true)
            return
        }
        assert(false)
    }

    @Test
    fun testCopyrightDType() {
        if (libraryTest.copyright is String) {
            assert(true)
            return
        }
        assert(false)
    }

    @Test
    fun testLicenseDType() {
        if (libraryTest.license is String) {
            assert(true)
            return
        }
        assert(false)
    }
}