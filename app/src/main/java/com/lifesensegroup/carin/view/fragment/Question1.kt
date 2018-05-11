package com.lifesensegroup.carin.view.fragment

import android.os.Bundle
import android.support.v4.app.Fragment
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.DatePicker
import com.lifesensegroup.carin.R
import com.lifesensegroup.carin.view.QuestionDelegate
import java.util.*

class Question1 : Fragment(), QuestionDelegate {

    private lateinit var datePicker: DatePicker

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {

        val view = inflater.inflate(R.layout.fragment_question1, container, false)

        datePicker = view.findViewById(R.id.datePicker)

        datePicker.maxDate = Date().time

        return view

    }

    override fun saveSetting(){
        Log.d("Question", "1")
    }
}

