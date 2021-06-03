package com.lifesensegroup.carin.model

import android.bluetooth.BluetoothDevice
import com.lifesensegroup.carin.manager.ProfileManager
import org.junit.Test

import org.junit.Assert.*
import org.junit.Before
import org.mockito.Mock
import org.mockito.Mockito
import org.mockito.Mockito.RETURNS_SMART_NULLS
import org.mockito.Mockito.withSettings
import org.mockito.MockitoAnnotations
import org.mockito.internal.MockitoCore
import org.powermock.core.classloader.MockClassLoader
import org.powermock.core.classloader.MockClassLoaderBuilder

class SensorItemTest {

    @Before
    fun setup() {
        MockitoAnnotations.initMocks(this)
    }
    // TODO: Use the Mock Above and Below to mock other difficult objects like BluetoothDevice here
    val mockito = MockitoCore()
    var mockBluetoothDevice = mockito.mock(BluetoothDevice::class.java,
            withSettings().defaultAnswer(RETURNS_SMART_NULLS).name("BluetoothMock"))

    var sensorItemTest = SensorItem(mockBluetoothDevice)

    @Test
    fun `test data type of isSelected`() {
        if (sensorItemTest.isSelected is Boolean) {
            assert(true)
            return
        }
        assert(false)
    }

    @Test
    fun `checking if isSelected is initialised as False`() {
        assertFalse(sensorItemTest.isSelected)
    }

}