package com.lifesensegroup.carin.interfaces

import android.bluetooth.BluetoothDevice

interface SensorDiscovererDelegate {
    fun setFoundSensors(sensors: Set<BluetoothDevice>)
    fun discoveryStarted()
    fun discoveryFinished()
}