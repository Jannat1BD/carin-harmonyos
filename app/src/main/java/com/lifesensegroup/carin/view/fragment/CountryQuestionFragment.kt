package com.lifesensegroup.carin.view.fragment

import android.os.Bundle
import android.support.v4.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.Spinner

import com.lifesensegroup.carin.R
import com.lifesensegroup.carin.manager.ProfileManager
import com.lifesensegroup.carin.util.ProfileInfo
import com.lifesensegroup.carin.view.NextButtonDelegate
import com.lifesensegroup.carin.view.QuestionDelegate
import kotlinx.android.synthetic.main.fragment_country_question.view.*
import java.util.*

class CountryQuestionFragment : Fragment(), QuestionDelegate {

    override var nextButtonDelegate: NextButtonDelegate? = null

    private lateinit var spinnerCountry: Spinner

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?,
                              savedInstanceState: Bundle?): View? {
        val view = inflater.inflate(R.layout.fragment_country_question, container, false)

        spinnerCountry = view.spinnerCountry
        setSpinnerContent()

        setNextButton()

        return view
    }

    private fun setSpinnerContent(){
        val countriesList = mutableListOf<String>()
        for (locale in Locale.getAvailableLocales()){
            val country = locale.displayCountry
            if (country.isNotBlank() && !countriesList.contains(country)) {
                countriesList.add(locale.displayCountry)
            }
        }
        countriesList.sort()
        val arrayAdapter = ArrayAdapter(context, android.R.layout.simple_spinner_dropdown_item, countriesList)
        spinnerCountry.adapter = arrayAdapter
        spinnerCountry.setSelection(arrayAdapter.getPosition(Locale.getDefault().displayCountry))
    }

    override fun saveSetting() {
        ProfileManager.instance.set(spinnerCountry.selectedItem.toString(), ProfileInfo.Country)
    }

    override fun setNextButton() {
        nextButtonDelegate?.setNextButtonStatus(spinnerCountry.selectedItem.toString().isNotBlank())
    }
}
