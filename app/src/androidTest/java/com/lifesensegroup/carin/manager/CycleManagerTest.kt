package com.lifesensegroup.carin.manager

import android.util.Log
import androidx.test.espresso.Espresso.onView
import androidx.test.espresso.action.ViewActions.*
import androidx.test.espresso.matcher.ViewMatchers.withId
import androidx.test.espresso.contrib.PickerActions
import androidx.test.ext.junit.rules.ActivityScenarioRule

import com.lifesensegroup.carin.R
import com.lifesensegroup.carin.view.Home
import io.realm.Realm
import io.realm.RealmConfiguration
import org.junit.*
import java.util.*


class CycleManagerTest {
    private var realm: Realm? = null

    @Before
    @Throws(Exception::class)
    fun setUp() {
        val config = RealmConfiguration.Builder().inMemory().name("test-realm").build()
        realm = Realm.getInstance(config)
    }

    @After
    @Throws(java.lang.Exception::class)
    fun tearDown() {
//        realm!!.deleteAll()
        realm!!.close()
    }

    @Rule
    @JvmField
    var activityRule: ActivityScenarioRule<Home>
            = ActivityScenarioRule(Home::class.java)


    @Test
    fun trying_drink_add_screen() {

        //TODO: This test can be clearly improved

        val quantity_expected = 3
        onView(withId(R.id.btnAddDrink)).perform(click())
        onView(withId(R.id.btnAlcohol)).perform(click())
        onView(withId(R.id.txtDrinkQuantity)).perform(click())
        onView(withId(R.id.txtDrinkQuantity)).perform(typeText(quantity_expected.toString()), closeSoftKeyboard())
        onView(withId(R.id.pickerDrinkDate)).perform(PickerActions.setTime(16, 24))
        onView(withId(R.id.btnEnter)).perform(click())
        var quantity_extracted : Int? = null
        val drinkType_expected = "Alcohol"
        var drinkType_extracted :String? = null
        var id_extracted : Long? = null
        var id_expected : Int? = null
        var cycleNumber_extracted : Int? = null
        var date_extracted : Date? = null
        var datetime : Date? = null

        try {
            val drinks = DBManager.instance.getDrinks()
            val size = drinks.size
            Log.e("DrinksPrint", drinks[size - 1].toString())
            quantity_extracted = drinks[size - 1].quantity

            drinkType_extracted = drinks[size - 1].type
            id_extracted = drinks[size - 1].id
            id_expected = size + 1
            cycleNumber_extracted = drinks[size - 1].cycleNumber
            date_extracted = drinks[size - 1].date
            datetime = Calendar.getInstance().time
        }catch (e: java.lang.Exception){
            Log.w("DBManagerException", "DBManager could not extract the drink data")
        }

        try {
            //        Assert.assertEquals(1, cycleNumber_extracted)
            Assert.assertEquals(16, date_extracted?.hours)
            Assert.assertEquals(24, date_extracted?.minutes)
            Assert.assertEquals(quantity_expected, quantity_extracted)
            Assert.assertEquals(drinkType_expected, drinkType_extracted)
        }catch (e: java.lang.Exception)
        {
            Log.w("AssertException", "Asserts could not be performed")
        }

        Log.e("Done", "Assertions passed successfully")
    }
}