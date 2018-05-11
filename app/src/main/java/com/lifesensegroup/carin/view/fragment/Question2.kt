package com.lifesensegroup.carin.view.fragment

import android.os.Bundle
import android.support.v4.app.Fragment
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.Spinner
import com.lifesensegroup.carin.R
import com.lifesensegroup.carin.view.QuestionDelegate

class Question2 : Fragment(), QuestionDelegate {

    private lateinit var spinnerWeightUnit: Spinner

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {

        val view = inflater.inflate(R.layout.fragment_question2, container, false)

        spinnerWeightUnit = view.findViewById(R.id.spinnerWeightUnit)

        val arrayAdapter = ArrayAdapter.createFromResource(this.context,
                R.array.weight_units, android.R.layout.simple_spinner_item)
        arrayAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spinnerWeightUnit.adapter = arrayAdapter

        return view
    }

    override fun saveSetting() {
        Log.d("Question", "2")
    }
}