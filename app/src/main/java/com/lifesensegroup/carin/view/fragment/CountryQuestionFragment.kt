package com.lifesensegroup.carin.view.fragment

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.AdapterView
import android.widget.ArrayAdapter
import androidx.fragment.app.Fragment
import com.lifesensegroup.carin.databinding.FragmentCountryQuestionBinding
import com.lifesensegroup.carin.manager.ProfileManager
import com.lifesensegroup.carin.enumeration.ProfileInfo
import com.lifesensegroup.carin.view.NextButtonDelegate
import com.lifesensegroup.carin.view.QuestionDelegate
import java.util.*

data class Country(val code: String, val name: String)

class CountryQuestionFragment : Fragment(), QuestionDelegate {

    private var _binding: FragmentCountryQuestionBinding? = null
    private val binding get() = _binding!!

    override var nextButtonDelegate: NextButtonDelegate? = null
    private var countriesList = mutableListOf<Country>()
    private var countryIsSelected = false

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentCountryQuestionBinding.inflate(inflater, container, false)

        populateCountryList()
        setSpinnerContent()

        binding.spinnerCountry.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(
                parent: AdapterView<*>?, view: View?, position: Int, id: Long
            ) {
                countryIsSelected = binding.spinnerCountry.selectedItem.toString().isNotBlank()
                setNextButton()
            }

            override fun onNothingSelected(parent: AdapterView<*>?) {}
        }

        setNextButton()

        return binding.root
    }

    private fun populateCountryList() {
        countriesList.clear()
        for (countryCode in Locale.getISOCountries()) {
            countriesList.add(Country(countryCode, Locale("", countryCode).displayCountry))
        }
        countriesList.sortBy { it.name }
    }

    private fun setSpinnerContent() {
        context?.let { thisContext ->
            val countryNames = countriesList.map { it.name }
            val arrayAdapter = ArrayAdapter(thisContext, android.R.layout.simple_spinner_dropdown_item, countryNames)
            binding.spinnerCountry.adapter = arrayAdapter

            ProfileManager.instance.get(ProfileInfo.StringType.Country).takeIf { it.isNotBlank() }?.let { countryCode ->
                val countryName = countriesList.single { it.code == countryCode }.name
                binding.spinnerCountry.setSelection(countryNames.indexOf(countryName))
            } ?: binding.spinnerCountry.setSelection(arrayAdapter.getPosition(Locale.getDefault().displayCountry))

            countryIsSelected = binding.spinnerCountry.selectedItem.toString().isNotBlank()
        }
    }

    override fun saveSetting() {
        val index = binding.spinnerCountry.selectedItemPosition
        ProfileManager.instance.set(ProfileInfo.StringType.Country, countriesList[index].code)
    }

    override fun setNextButton() {
        nextButtonDelegate?.setNextButtonStatus(countryIsSelected)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
