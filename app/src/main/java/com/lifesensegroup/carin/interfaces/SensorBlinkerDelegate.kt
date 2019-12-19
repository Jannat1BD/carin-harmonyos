package com.lifesensegroup.carin.interfaces

interface SensorBlinkerDelegate {
    fun connectingToSensor()
    fun blinkingStarted()
    fun blinkingFinished()
}