package com.lifesensegroup.carin.model

import junit.framework.TestCase
import java.util.*

class DrinkTest : TestCase() {

    var drinkTest : Drink = Drink();

    fun `test data type of id`() {

        if (drinkTest.id is Long?) {
            assert(true)
            return
        }
        assert(false)
    }

    fun `test data type of type`() {
        if (drinkTest.type is String?) {
            assert(true)
            return
        }
        assert(false)
    }

    fun `test data type of quantity`() {
        if (drinkTest.quantity is Int?) {
            assert(true)
            return
        }
        assert(false)
    }

    fun `test data type of date`() {
        if (drinkTest.date is Date?) {
            assert(true)
            return
        }
        assert(false)
    }

    fun `test data type of cycleNumber`() {
        if (drinkTest.cycleNumber is Int?) {
            assert(true)
            return
        }
        assert(false)
    }
}