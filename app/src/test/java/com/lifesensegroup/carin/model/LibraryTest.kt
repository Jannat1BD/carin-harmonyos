package com.lifesensegroup.carin.model

import org.junit.Test

import org.junit.Assert.*

class LibraryTest {

    var libraryTest : Library = Library("A", "AB", "AB BV", "CC")
    @Test
    fun `test data type of name`() {
        if (libraryTest.name is String) {
            assert(true)
            return
        }
        assert(false)
    }

    @Test
    fun `test data type of link`() {
        if (libraryTest.link is String) {
            assert(true)
            return
        }
        assert(false)
    }

    @Test
    fun `test data type of copyright`() {
        if (libraryTest.copyright is String) {
            assert(true)
            return
        }
        assert(false)
    }

    @Test
    fun `test data type of license`() {
        if (libraryTest.license is String) {
            assert(true)
            return
        }
        assert(false)
    }
}