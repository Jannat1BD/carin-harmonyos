package com.lifesensegroup.carin.view

import android.util.Log
import androidx.test.espresso.Espresso
import androidx.test.espresso.Espresso.onData
import androidx.test.espresso.Espresso.onView
import androidx.test.espresso.action.ViewActions
import androidx.test.espresso.action.ViewActions.*
import androidx.test.espresso.contrib.PickerActions
import androidx.test.espresso.matcher.ViewMatchers
import androidx.test.espresso.matcher.ViewMatchers.withId
import androidx.test.espresso.matcher.ViewMatchers.withText
import androidx.test.ext.junit.rules.ActivityScenarioRule
import com.lifesensegroup.carin.R
import com.lifesensegroup.carin.enumeration.ProfileInfo
import com.lifesensegroup.carin.manager.ProfileManager
import io.realm.Realm
import io.realm.RealmConfiguration
import org.hamcrest.CoreMatchers.`is`
import org.hamcrest.CoreMatchers.allOf
import org.hamcrest.core.IsInstanceOf.instanceOf
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Rule
import org.junit.Test


class QuestionsActivityTest
{
    private lateinit var realmTest: Realm

    @Before
    @Throws(Exception::class)
    fun setUp() {
        val config = RealmConfiguration.Builder().inMemory().name("test-realm").build()
        realmTest = Realm.getInstance(config)
//        realmTest.refresh()
        Log.e("DB", "DB Started")
        try {
            Espresso.onView(ViewMatchers.withId(R.id.txtEmail)).perform(
                ViewActions.click(),
                ViewActions.typeText("test@test.nl"),
                ViewActions.closeSoftKeyboard()
            )
            Espresso.onView(ViewMatchers.withId(R.id.switchTerms)).perform(ViewActions.swipeRight())
            Espresso.onView(ViewMatchers.withId(R.id.switchPrivacyPolicy))
                .perform(ViewActions.swipeRight())
            Espresso.onView(ViewMatchers.withId(R.id.btnStart)).perform(ViewActions.click())
        }
        catch (e: java.lang.Exception)
        {
            Log.i("InitializedAlreadyException", "The app was already initialized")
        }

        try {
            Espresso.onView(ViewMatchers.withId(R.id.imgBtnNeu)).perform(ViewActions.click())
            Espresso.onView(ViewMatchers.withId(R.id.btnEnter)).perform(ViewActions.click())
        }
        catch (e: java.lang.Exception)
        {
            Log.i("InitializedAlreadyException", "The app was already initialized")
        }
        // SensorManager.getInstance().startMeasure() // TODO: This one was creating some of the issues

        try {
            Espresso.onView(ViewMatchers.withId(R.id.btnClose)).perform(ViewActions.click())
        }
        catch (e: java.lang.Exception)
        {
            Log.i("InitializedAlreadyException", "The app was already initialized")
        }
    }

    @After
    @Throws(java.lang.Exception::class)
    fun tearDown() {
        realmTest.close()
        Log.e("DB", "DB Closed")


    }

    @Rule
    @JvmField
    var activityRule: ActivityScenarioRule<QuestionsActivity>
            = ActivityScenarioRule(QuestionsActivity::class.java)

    @Test
    fun testing_questions_part() {
        // TODO: Make the ProfileInfo data volatile somehow

        try {
            onView(withText("GOT IT")).perform(click())
        }
        catch (e: Exception) {
            Log.i("AlertDialogSkipped", "The GOT IT Alert Dialog was skipped")
        }
        //TODO: Separate in another function: sensor_type_fragment
        onView(withId(R.id.btnSensor_2_0)).perform(click())
        onView(withId(R.id.btnNext)).perform(click())
        var sensorTypeTest = ProfileManager.instance.get(ProfileInfo.StringType.SensorType)
        assertEquals(sensorTypeTest, "V2_0")
        Log.e("sensorTypeTest:", sensorTypeTest)

        //TODO: Separate in another function: date_picker_fragment
        onView(withId(R.id.datePicker)).perform(PickerActions.setDate(1998, 7, 9))
        onView(withId(R.id.btnNext)).perform(click())
        var pickedDate = ProfileManager.instance.get(ProfileInfo.StringType.Birthday)
        assertEquals(pickedDate, "1998-6-9")
        Log.e("pickedDate:", pickedDate)

        //TODO: Separate in another function: country_fragment
        onView(withId(R.id.spinnerCountry)).perform(click())
        onData(allOf(`is`(instanceOf(String::class.java)))).atPosition(0).perform(click())
        onView(withId(R.id.btnNext)).perform(click())
        var countrySpinned = ProfileManager.instance.get(ProfileInfo.StringType.Country)
        assertEquals(countrySpinned, "AF")
        Log.e("countrySpinned:", countrySpinned)

        //TODO: Separate in another function: weight_fragment
        onView(withId(R.id.txtWeight)).perform(click(), typeText("70"), closeSoftKeyboard())
        onView(withId(R.id.spinnerWeightUnit)).perform(click())
        onData(allOf(`is`(instanceOf(String::class.java)))).atPosition(1).perform(click())
        onView(withId(R.id.btnNext)).perform(click())
        val weigthEntered = ProfileManager.instance.get(ProfileInfo.IntType.Weight)
        Log.e("weigthEntered: ", weigthEntered.toString())
        assertEquals(weigthEntered.toString(), "32") // 70 lbs = 32 kg

        //TODO: Separate in another function: leak_during_period_fragment
        onView(withId(R.id.btnSneezing)).perform(click())
        onView(withId(R.id.btnNext)).perform(click())
        val leakPeriodTest =  ProfileManager.instance.get(ProfileInfo.HashMapStringBooleanType.UrineLossPeriod)
        Log.e("leakPeriodTest: ", leakPeriodTest.toString())
        assertEquals(leakPeriodTest.toString(), "{Exercising=false, Sleeping=false, Sneezing=true, StayingStill=false}")
        //TODO: This way of asserting can create itself bugs. Recommended to find a more proper way of asserting this last line
    }
}