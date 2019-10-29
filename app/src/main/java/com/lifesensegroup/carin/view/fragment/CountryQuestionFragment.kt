package com.lifesensegroup.carin.view.fragment

import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.Spinner

import com.lifesensegroup.carin.R
import com.lifesensegroup.carin.manager.ProfileManager
import com.lifesensegroup.carin.enumeration.ProfileInfo
import com.lifesensegroup.carin.view.NextButtonDelegate
import com.lifesensegroup.carin.view.QuestionDelegate
import kotlinx.android.synthetic.main.fragment_country_question.view.*
import java.util.*

data class Country(val code: String, val name: String)

class CountryQuestionFragment : Fragment(), QuestionDelegate {

    override var nextButtonDelegate: NextButtonDelegate? = null

    private lateinit var spinnerCountry: Spinner
    private var countriesList = mutableListOf<Country>()
    private var countryIsSelected = false

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?,
                              savedInstanceState: Bundle?): View? {
        val view = inflater.inflate(R.layout.fragment_country_question, container, false)

        spinnerCountry = view.spinnerCountry
        populateCountryList()
        setSpinnerContent()

        spinnerCountry.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                countryIsSelected = spinnerCountry.selectedItem.toString().isNotBlank()
            }
            override fun onNothingSelected(parent: AdapterView<*>?) { }
        }

        setNextButton()

        return view
    }

    private fun populateCountryList(){
        countriesList.clear()
        for (countryCode in Locale.getISOCountries()){
            val country = Country(countryCode, Locale("", countryCode).displayCountry)
            countriesList.add(country)
        }
        countriesList.sortBy { country -> country.name }
    }

    private fun setSpinnerContent(){
        context?.let { thisContext ->
            val arrayAdapter = ArrayAdapter(thisContext, android.R.layout.simple_spinner_dropdown_item, countriesList.map { country -> country.name })
            spinnerCountry.adapter = arrayAdapter

            val countriesNameList = countriesList.map { it.name }
            ProfileManager.instance.get(ProfileInfo.StringType.Country).takeIf { it.isNotBlank() }?.let { countryCode ->
                val countryName = countriesList.single { it.code == countryCode }.name
                spinnerCountry.setSelection(countriesNameList.indexOf(countryName))
            } ?: (
                    spinnerCountry.setSelection(arrayAdapter.getPosition(Locale.getDefault().displayCountry))
                    )

            countryIsSelected = spinnerCountry.selectedItem.toString().isNotBlank()
        }
    }

    override fun saveSetting() {
        val index = spinnerCountry.selectedItemPosition
        ProfileManager.instance.set(ProfileInfo.StringType.Country, countriesList[index].code)
    }

    override fun setNextButton() {
        nextButtonDelegate?.setNextButtonStatus(countryIsSelected)
    }
}
