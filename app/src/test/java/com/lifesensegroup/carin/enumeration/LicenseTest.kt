package com.lifesensegroup.carin.enumeration

import android.bluetooth.BluetoothDevice
import com.github.mikephil.charting.utils.Utils.init
import com.lifesensegroup.carin.model.SensorItem
//import java_cup.lexer.init
import org.hamcrest.CoreMatchers
import org.junit.Test

import org.junit.Assert.*
import org.junit.Before
import org.mockito.Mock
import org.mockito.Mockito
import org.mockito.MockitoAnnotations
import org.mockito.internal.MockitoCore
import java.lang.IllegalArgumentException

class LicenseTest {

    @Test
    fun `testing enum of types`() {
        // approach is inspired from here: https://stackoverflow.com/q/1079700

        val arrayOfTypes =
                arrayOf("Apache", "MIT")
        for (type in arrayOfTypes) {
            assertThat(License.valueOf(type), CoreMatchers.`is`(CoreMatchers.notNullValue()))
            println("$type exists")
        }
    }

//    @Before
//    fun setup() {
//        MockitoAnnotations.initMocks(this)
//    }
//    // TODO: Use the Mock Above and Below to mock other difficult objects like BluetoothDevice here
//    val mockito = MockitoCore()
//    var mockLicense = mockito.mock(License::class.java,
//            Mockito.withSettings().defaultAnswer(Mockito.RETURNS_SMART_NULLS).name("LicenseMock"))

    @Test
    fun getText() {
//        var apache : License = License("apache")
//        var text : String = apache.getText()
//        println(text)
    }
}