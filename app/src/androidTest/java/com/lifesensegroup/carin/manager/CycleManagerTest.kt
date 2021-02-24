package com.lifesensegroup.carin.manager


import android.widget.TimePicker
import androidx.test.espresso.Espresso.onView
import androidx.test.espresso.ViewAction
import androidx.test.espresso.action.ViewActions
import androidx.test.espresso.action.ViewActions.*
import androidx.test.espresso.matcher.ViewMatchers.isAssignableFrom
import androidx.test.espresso.matcher.ViewMatchers.withId
import androidx.test.filters.LargeTest

import org.junit.Rule
import org.junit.Test



import androidx.test.ext.junit.rules.ActivityScenarioRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.lifesensegroup.carin.R
import com.lifesensegroup.carin.view.Home
import kotlinx.coroutines.runBlocking
import org.junit.runner.RunWith






class CycleManagerTest {

    @Rule
    @JvmField
    var activityRule: ActivityScenarioRule<Home>
            = ActivityScenarioRule(Home::class.java)


    @Test
    fun trying_drink_add_screen() {
        onView(withId(R.id.btnAddDrink)).perform(click())
        onView(withId(R.id.btnAlcohol)).perform(click())
        onView(withId(R.id.txtDrinkQuantity)).perform(click())
        onView(withId(R.id.txtDrinkQuantity)).perform(typeText("3"), closeSoftKeyboard())
        // TODO: TimePicker is left to be tested
        assert(1==1)
    }
}