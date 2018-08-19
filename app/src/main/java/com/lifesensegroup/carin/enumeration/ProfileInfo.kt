package com.lifesensegroup.carin.enumeration

object ProfileInfo {

    enum class IntType(val value: String, val default: Int){
        Age("age", 0),
        Weight("weight", 0)
    }

    enum class StringType(val value: String, val default: String){
        Country("country", ""),
        SensorType("sensorType", ""),
        TargetFibers("targetFibers", ""),
        UrineLossPeriod("urineLossPeriod", ""),
        Birthday("birthday", "")
    }
}