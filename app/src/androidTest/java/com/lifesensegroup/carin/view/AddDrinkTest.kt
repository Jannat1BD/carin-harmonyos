package com.lifesensegroup.carin.view

import android.Manifest
import android.support.test.InstrumentationRegistry
import android.support.test.runner.AndroidJUnit4
import android.util.Log
import android.view.View
import android.view.ViewGroup
import androidx.test.espresso.Espresso.onView
import androidx.test.espresso.UiController
import androidx.test.espresso.ViewAction
import androidx.test.espresso.action.ViewActions.*
import androidx.test.espresso.contrib.PickerActions
import androidx.test.espresso.matcher.ViewMatchers
import androidx.test.espresso.matcher.ViewMatchers.isRoot
import androidx.test.espresso.matcher.ViewMatchers.withId
import androidx.test.ext.junit.rules.ActivityScenarioRule
import androidx.test.rule.GrantPermissionRule
import com.lifesensegroup.carin.R
import com.lifesensegroup.carin.manager.DBManager
import com.lifesensegroup.carin.manager.SensorManager
import com.lifesensegroup.carin.model.Drink
import io.realm.Realm
import io.realm.RealmConfiguration
import org.hamcrest.Description
import org.hamcrest.Matcher
import org.hamcrest.Matchers
import org.hamcrest.TypeSafeMatcher
import org.junit.*

import java.util.*


class AddDrinkTest {
    private lateinit var realmTest: Realm

    @Rule @JvmField
    val grantPermissionRule: GrantPermissionRule = GrantPermissionRule.grant(android.Manifest.permission.ACCESS_FINE_LOCATION)
    @Before
    @Throws(Exception::class)
    fun setUp() {
        val config = RealmConfiguration.Builder().inMemory().name("test-realm").build()
        realmTest = Realm.getInstance(config)
//        realmTest.refresh()

        Log.e("DB", "DB Started")
        try {
            onView(withId(R.id.txtEmail)).perform(click(), typeText("test@test.nl"), closeSoftKeyboard())
            onView(withId(R.id.switchTerms)).perform(swipeRight())
            onView(withId(R.id.switchPrivacyPolicy)).perform(swipeRight())
            onView(withId(R.id.btnStart)).perform(click())
        }
        catch (e: java.lang.Exception)
        {
            Log.i("InitializedAlreadyException", "The app was already initialized")
        }

        try {
            onView(withId(R.id.imgBtnNeu)).perform(click())
            onView(withId(R.id.btnEnter)).perform(click())
        }
        catch (e: java.lang.Exception)
        {
            Log.i("InitializedAlreadyException", "The app was already initialized")
        }
        // SensorManager.getInstance().startMeasure() // TODO: This one was creating some of the issues

        try {
            onView(withId(R.id.btnClose)).perform(click())
        }
        catch (e: java.lang.Exception)
        {
            Log.i("InitializedAlreadyException", "The app was already initialized")
        }
    }

    fun print_get_drinks(drinks : List<Drink>) {
        val drink = drinks.last()
        Log.e("PrintOnlyLastDrink", drink.cycleNumber.toString())
        Log.e("PrintOnlyLastDrink", drink.id.toString())
        Log.e("PrintOnlyLastDrink", drink.type.toString())
        Log.e("PrintOnlyLastDrink", drink.quantity.toString())

    }
    @After
    @Throws(java.lang.Exception::class)
    fun tearDown() {
        realmTest.close()
        Log.e("DB", "DB Closed")


    }

    @Rule
    @JvmField
    var activityRule: ActivityScenarioRule<Home>
            = ActivityScenarioRule(Home::class.java)


    @Test
    fun trying_add_alcohol() {
        drink_add_screen_optioned(R.id.btnAlcohol, "Alcohol")
    }

    @Test
    fun trying_add_tea() {
        drink_add_screen_optioned(R.id.btnTea, "Tea")
    }

    @Test
    fun trying_add_water() {
        drink_add_screen_optioned(R.id.btnWater, "Water")
    }
    fun waitFor(delay: Long): ViewAction {
        return object : ViewAction {
            override fun perform(uiController: UiController?, view: View?) {
                uiController?.loopMainThreadForAtLeast(delay)
            }

            override fun getConstraints(): Matcher<View> {
                return isRoot()
            }

            override fun getDescription(): String {
                return "wait for " + delay + "milliseconds"
            }
        }
    }

    @Test
    fun trying_add_carbonated() {
        drink_add_screen_optioned(R.id.btnCarbonated, "Carbonated")
    }

    @Test
    fun trying_add_noncarbonated() {
        drink_add_screen_optioned(R.id.btnNonCarbonated, "NonCarbonated")
    }
    @Test
    fun trying_add_coffee() {
        drink_add_screen_optioned(R.id.btnCoffee, "Coffee")
    }

    private fun drink_add_screen_optioned(button : Int, drinkTypeString : String) {

        //TODO: This test can be clearly improved
        val quantity_expected = 5


        try {
            if (!SensorManager.getInstance().isConnected) {
                val floatingActionButtonExpandable = onView(

                Matchers.allOf(
                    withId(R.id.fabStartMeasuring),
                    childAtPosition(
                        Matchers.allOf(
                            withId(R.id.fabLayout),
                            childAtPosition(
                                withId(R.id.content),
                                9
                            )
                        ),
                        0
                    ),
                    ViewMatchers.isDisplayed()
                )
            )
            floatingActionButtonExpandable.perform(click())

            val materialButton4 = onView(
                Matchers.allOf(
                    withId(android.R.id.button2), ViewMatchers.withText("Start without a sensor"),
                    childAtPosition(
                        childAtPosition(
                            withId(R.id.buttonPanel),
                            0
                        ),
                        1
                    )
                )
            )
            materialButton4.perform(scrollTo(), click())
            }
        }
        catch (e: java.lang.Exception)
        {
            Log.i("NoAlertForLogDrinksWhileMeasuringException", "Alert box did not pop up this time. Happy days!")
        }

//        onView(isRoot()).perform(waitFor(3000))

        onView(withId(R.id.btnAddDrink)).perform(click())

        onView(withId(button)).perform(click())


        // There is an issue with adding data on the same minutes
        // e.g. Adding data with time 16:50 is possible at 12:34, but only if there is no bridge between minutes during the test
        // so the time going from 12:34 to 12:35. This can create unexpected failures in the test
        val calendarInstance = Calendar.getInstance()
        val hourPicked = calendarInstance.get(Calendar.HOUR_OF_DAY)
        val minutePicked = calendarInstance.get(Calendar.MINUTE)
        Log.e("TimeNow", "HOUR: " + hourPicked.toString())
        Log.e("TimeNow", "MINUTE: " + minutePicked.toString())
        onView(withId(R.id.txtDrinkQuantity)).perform(click())
        onView(withId(R.id.txtDrinkQuantity)).perform(typeText(quantity_expected.toString()), closeSoftKeyboard())
        onView(withId(R.id.pickerDrinkDate)).perform(PickerActions.setTime(hourPicked, minutePicked + 1))

        onView(withId(R.id.btnEnter)).perform(click())

        val drinks = DBManager.instance.getDrinks()
        val quantity_extracted = drinks.last().quantity
        val date_extracted = drinks[drinks.size - 1].date
        print_get_drinks(drinks)
        Log.e("DrinksPrint", drinks.size.toString())
        Log.e("DrinksPrint", drinks.last().type)


//        Assert.assertEquals(minutePicked + 1, date_extracted?.minutes)
//        Assert.assertEquals(hourPicked, date_extracted?.hours)
        Assert.assertEquals(quantity_expected, quantity_extracted)
        Assert.assertEquals(drinkTypeString, drinks.last().type)
//        onView(isRoot()).perform(waitFor(1000))
    }

    private fun childAtPosition(
        parentMatcher: Matcher<View>, position: Int
    ): Matcher<View> {

        return object : TypeSafeMatcher<View>() {
            override fun describeTo(description: Description) {
                description.appendText("Child at position $position in parent ")
                parentMatcher.describeTo(description)
            }

            public override fun matchesSafely(view: View): Boolean {
                val parent = view.parent
                return parent is ViewGroup && parentMatcher.matches(parent)
                        && view == parent.getChildAt(position)
            }
        }
    }
}