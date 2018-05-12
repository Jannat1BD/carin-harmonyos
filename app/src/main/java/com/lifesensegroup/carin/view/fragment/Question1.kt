package com.lifesensegroup.carin.view.fragment

import android.content.SharedPreferences
import android.os.Bundle
import android.preference.PreferenceManager
import android.support.v4.app.Fragment
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.DatePicker
import com.lifesensegroup.carin.R
import com.lifesensegroup.carin.manager.ProfileManager
import com.lifesensegroup.carin.view.QuestionDelegate
import java.util.*
import java.util.Calendar.YEAR

class Question1 : Fragment(), QuestionDelegate {

    private lateinit var datePicker: DatePicker

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {

        val view = inflater.inflate(R.layout.fragment_question1, container, false)

        datePicker = view.findViewById(R.id.datePicker)

        datePicker.maxDate = Date().time

        return view
    }

    override fun saveSetting(){

        val now = Calendar.getInstance(Locale.getDefault())
        now.time = Date()

        val selectedYear = datePicker.year
        val selectedMonth = datePicker.month
        val selectedDay = datePicker.dayOfMonth

        val selectedDate = Calendar.getInstance(Locale.getDefault())
        selectedDate.set(selectedYear, selectedMonth, selectedDay)

        val age = now.get(YEAR) - selectedDate.get(YEAR)

        ProfileManager.instance.set(age, ProfileManager.InfoType.Age)
    }
}

