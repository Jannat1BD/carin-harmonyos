package com.lifesensegroup.carin.view.fragment

import android.os.Bundle
import android.support.v4.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.DatePicker
import com.lifesensegroup.carin.R
import java.util.*

class Question1 : Fragment() {

    private lateinit var datePicker: DatePicker

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {

        val view = inflater.inflate(R.layout.fragment_question1, container, false)

        datePicker = view.findViewById(R.id.datePicker)

        datePicker.maxDate = Date().time

        return view

    }
}