package com.lifesensegroup.carin.model

import junit.framework.TestCase
import java.util.*

class DrinkTest : TestCase() {

    var drinkTest : Drink = Drink();

    fun testIdDType() {

        if (drinkTest.id is Long?) {
            assert(true)
            return
        }
        assert(false)
    }

    fun testTypeDType() {
        if (drinkTest.type is String?) {
            assert(true)
            return
        }
        assert(false)
    }

    fun testQuantityDType() {
        if (drinkTest.id is Long?) {
            assert(true)
            return
        }
        assert(false)
    }

    fun testDateDType() {
        if (drinkTest.date is Date?) {
            assert(true)
            return
        }
        assert(false)
    }

    fun testCycleNumberDType() {
        if (drinkTest.cycleNumber is Int?) {
            assert(true)
            return
        }
        assert(false)
    }
}