package com.lifesensegroup.carin.enumeration

object ProfileInfo {

    enum class IntType(val value: String, val default: Int){
        Age("age", 0),
        Weight("weight", 0),
        /////
        PROFILE_VERSION("profileVersion", 0)
    }

    enum class StringType(val value: String, val default: String){
        Country("country", ""),
        SensorType("sensorType", ""),
        TargetFibers("targetFibers", ""),
        Birthday("birthday", "")
    }

    enum class HashMapStringBooleanType(val value: String, val default: String){
        UrineLossPeriod("urineLossPeriod", "")
    }

    data class StandardVideos(val value: String = "standardVideos", val default: String = "")

    data class PersonalizedVideos(val value: String = "personalizedVideos", val default: String = "")
}