package com.lifesensegroup.carin.enumeration

object ProfileInfo {

    enum class IntType(val value: String, val default: Int){
        Age("age", 0), //YEARS
        Weight("weight", 0), // KG
        /////
        PROFILE_VERSION("profileVersion", 0)
    }

    enum class StringType(val value: String, val default: String){
        Country("country", ""),
       // SensorType("sensorType", " "),  //If we use sensor list, then there will be no specific default
       SensorType("sensorType", "PRO"), // Valer said, now we have to keep only 1 sensor (PRO)
        TargetFibers("targetFibers", ""),
        Birthday("birthday", "")
    }

    enum class HashMapStringBooleanType(val value: String, val default: String){
        UrineLossPeriod("urineLossPeriod", "")
    }
}