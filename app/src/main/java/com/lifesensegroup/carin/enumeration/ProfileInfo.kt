package com.lifesensegroup.carin.enumeration

object ProfileInfo {

    enum class IntType(val value: String, val default: Int){
        Age("age", 0), // YEARS
        Weight("weight", 0), // KG
        PROFILE_VERSION("profileVersion", 0),
        CURRENT_WEEK("currentWeek", 1) // last entry,
    }


    enum class StringType(val value: String, val default: String){
        Country("country", ""),
     //   SensorType("sensorType", ""),
        SensorType("sensorType", "PRO"),
        TargetFibers("targetFibers", ""),
        Birthday("birthday", "")
    }

    enum class HashMapStringBooleanType(val value: String, val default: String){
        UrineLossPeriod("urineLossPeriod", "")
    }
}