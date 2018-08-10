package com.lifesensegroup.carin.enumeration

/**
 * Created by Francesco on 07/03/2018.
 */

enum class SensorAction {

    BLINK, // I blink the sensor
    SAVE, // I save the sensor infos in the SettingsManager
    CONNECT, // I create a connection with the sensor
    READ // I read the value of the characteristic from the sensor
}
