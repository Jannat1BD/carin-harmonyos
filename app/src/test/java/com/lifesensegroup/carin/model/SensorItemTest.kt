package com.lifesensegroup.carin.model

import android.bluetooth.BluetoothDevice
import com.lifesensegroup.carin.manager.ProfileManager
import org.junit.Test

import org.junit.Assert.*

class SensorItemTest {
    @Test
    fun assertTrue()
    {
        assert(true)
    }
    // Later: Integration Tests Phase. DO NOT DO THIS HERE!! DO IT IN "androidTest" section. Could be even considered Hardware Logic Test, somehow!!!!!
    // FIXME: No idea if this even makes sense. I am going to skip it for now
//    var mockBle : BluetoothDevice? = null
//
//    var bluetoothDeviceMock : BluetoothDevice? = mockBle
//    var sensorItemTest : SensorItem? = null
//
//    @Test
//    fun isSelectedInitFalse() {
//        if (sensorItemTest?.isSelected == false)
//            assert(true)
//        else
//            assert(false)
//    }
//
//    @Test
//    fun testSelectedDType() {
//        if (sensorItemTest?.isSelected is Boolean) {
//            assert(true)
//            return
//        }
//        assert(false)
//    }
//
//    @Test
//    fun testDeviceDType() {
//        if (sensorItemTest?.device is BluetoothDevice) {
//            assert(true)
//            return
//        }
//        assert(false)
//    }
}