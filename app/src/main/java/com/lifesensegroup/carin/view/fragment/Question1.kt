package com.lifesensegroup.carin.view.fragment

import android.os.Bundle
import android.support.v4.app.Fragment
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.DatePicker
import com.lifesensegroup.carin.R
import com.lifesensegroup.carin.manager.ProfileManager
import com.lifesensegroup.carin.util.Utils
import com.lifesensegroup.carin.view.NextButtonDelegate
import com.lifesensegroup.carin.view.QuestionDelegate
import java.util.*
import java.util.Calendar.*

class Question1 : Fragment(), QuestionDelegate {

    private lateinit var datePicker: DatePicker

    override var nextButtonDelegate: NextButtonDelegate? = null
    private var age = 0


    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        super.onCreateView(inflater, container, savedInstanceState)

        val view = inflater.inflate(R.layout.fragment_question1, container, false)

        datePicker = view.findViewById(R.id.datePicker)

        setNextButton()

        val dateChangedListener = DatePicker.OnDateChangedListener { view, year, monthOfYear, dayOfMonth ->
            val selectedDate = Calendar.getInstance(Locale.getDefault())
            selectedDate.set(year, monthOfYear, dayOfMonth)
            val selectedDateTime = selectedDate.time
            val now = Date()
            age = Utils.getYearsBetween(selectedDateTime, now)
            setNextButton()
        }

        val now = Calendar.getInstance(Locale.getDefault())
        datePicker.init(now.get(YEAR), now.get(MONTH), now.get(DAY_OF_MONTH), dateChangedListener)

        return view
    }

    override fun onStart() {
        super.onStart()
        Log.d("OnStart", "yes")
    }

    override fun setNextButton() {
        nextButtonDelegate?.let{
            it.setNextButtonStatus(age >= 13)
        }
    }

    override fun saveSetting(){
        ProfileManager.instance.set(age, ProfileManager.InfoType.Age)
    }

}

