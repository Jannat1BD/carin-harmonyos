package com.lifesensegroup.carin.enumeration

import androidx.fragment.app.Fragment
import com.lifesensegroup.carin.view.fragment.*

enum class Question(val settingsValue: String) {
   // SensorType("sensorTypeQuestion"),
    Birthday("birthdayQuestion"),
    Country("countryQuestion"),
    Weight("weightQuestion"),
    LeakPeriod("leakPeriodQuestion"),
    SensorType("sensorTypeQuestion");

    fun getFragment() : Fragment {
        return when (this){
         //   SensorType -> SensorTypeQuestionFragment()
            Birthday -> BirthdayQuestionFragment()
            Country -> CountryQuestionFragment()
            Weight -> WeightQuestionFragment()
            LeakPeriod -> LeakPeriodQuestionFragment()
            SensorType -> SensorTypeQuestionFragment()
        }
    }
}