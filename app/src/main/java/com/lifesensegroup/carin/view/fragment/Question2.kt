package com.lifesensegroup.carin.view.fragment

import android.os.Bundle
import android.support.v4.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.EditText
import android.widget.Spinner
import com.lifesensegroup.carin.R
import com.lifesensegroup.carin.manager.ProfileManager
import com.lifesensegroup.carin.util.Utils
import com.lifesensegroup.carin.view.QuestionDelegate

class Question2 : Fragment(), QuestionDelegate {

    private lateinit var spinnerWeightUnit: Spinner
    private lateinit var txtWeight: EditText

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {

        val view = inflater.inflate(R.layout.fragment_question2, container, false)

        txtWeight = view.findViewById(R.id.txtWeight)
        spinnerWeightUnit = view.findViewById(R.id.spinnerWeightUnit)

        val arrayAdapter = ArrayAdapter.createFromResource(this.context,
                R.array.weight_units, android.R.layout.simple_spinner_item)
        arrayAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spinnerWeightUnit.adapter = arrayAdapter

        return view
    }

    override fun saveSetting() {
        var weight = 0
        if (txtWeight.text.toString() != ""){
            weight = txtWeight.text.toString().toInt()
        }

        if(spinnerWeightUnit.selectedItemPosition == 1){
            weight = Utils.convert(weight, Utils.WeightUnit.Kg)
        }

        ProfileManager.instance.set(weight, ProfileManager.InfoType.Weight)
    }
}