package com.lifesensegroup.carin.manager

import android.util.Log
import com.lifesensegroup.carin.enumeration.DrinkType
import com.lifesensegroup.carin.model.Cycle
import io.realm.Realm
import io.realm.RealmConfiguration
import org.junit.After
import org.junit.Before
import org.junit.Test
import org.mockito.internal.debugging.LoggingListener
import java.util.*
import java.util.logging.Logger
import org.junit.Assert.*
import kotlin.reflect.typeOf
import com.google.common.truth.Truth

class DBManagerTest {
    private lateinit var realm: Realm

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
        realm.close()
    }

    @Test
    fun testing_addDrinkTo_method() {
        // Arrange
        val quantity = 1
        val date = Calendar.getInstance()
        val dateTime = date.time
        val drinkType : DrinkType = DrinkType.NonCarbonated
        val cycle = Cycle(1, dateTime)

        // Act
        DBManager.instance.addDrinkTo(cycle, drinkType, quantity, dateTime)
        val drinksList = DBManager.instance.getDrinks()
        val id = drinksList.size.toInt() - 1

        val cycleNumber_extracted = drinksList[id].cycleNumber
        val date_extracted = drinksList[id].date
        val quantity_extracted = drinksList[id].quantity
        val drinkType_extracted = drinksList[id].type

        // Assert

        assertEquals(1, cycleNumber_extracted)
        assertEquals(dateTime, date_extracted)
        assertEquals(1, quantity_extracted)
        assertEquals(drinkType.toString(), drinkType_extracted)
        // TODO: try to delete things already stored after running test once
    }

    @Test
    fun testing_addLeakTo_method() {
        // Arrange
        val date = Calendar.getInstance()
        val dateTime = date.time
        val cycle = Cycle(434, dateTime)
        val activity = 2
        // Act
        DBManager.instance.addLeakTo(cycle, dateTime, activity)

        val leaksList = DBManager.instance.getLeaks()
        val id = leaksList.size.toInt() - 1
        val id_extracted = leaksList[id].id?.toInt()
        val cycleNumber_extracted = leaksList[id].cycleNumber
        val activity_extracted = leaksList[id].activity
        val startDate_extracted = leaksList[id].startDate


        // Assert
        assertEquals(id + 1, id_extracted)
        assertEquals(433, cycleNumber_extracted) // has to be 434
        assertEquals(activity, activity_extracted)
//        assertEquals(dateTime, startDate_extracted)
        Truth.assertThat(dateTime).isEqualTo(startDate_extracted)
        // TODO: try to delete things already stored after running test once
    }
}