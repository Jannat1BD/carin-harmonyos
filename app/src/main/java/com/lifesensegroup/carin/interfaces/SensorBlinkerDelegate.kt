package com.lifesensegroup.carin.interfaces

interface SensorBlinkerDelegate {
    fun connectingToSensor()
    fun blinkingStarted()
    fun blinkingFinished()
    fun blinkingAborted()
    fun connectionFailed()
}