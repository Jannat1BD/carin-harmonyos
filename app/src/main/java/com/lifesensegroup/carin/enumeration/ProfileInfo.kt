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

    enum class ListStringBooleanType(val value: String, val default: String){
        PersonalizedVideosNew("personalizedVideosNew", ""),
        PersonalizedVideosOld("personalizedVideosOld", "")
    }

    enum class ListIntStringBooleanType(val value: String, val default: String){
        StandardVideosNew("standardVideosNew", ""),
        StandardVideosOld("standardVideosOld", "")
    }
}