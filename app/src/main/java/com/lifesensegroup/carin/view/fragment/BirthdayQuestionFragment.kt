package com.lifesensegroup.carin.view.fragment

import android.os.Bundle
import android.support.v4.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.DatePicker
import com.lifesensegroup.carin.R
import com.lifesensegroup.carin.manager.ProfileManager
import com.lifesensegroup.carin.enumeration.ProfileInfo
import com.lifesensegroup.carin.util.Utils
import com.lifesensegroup.carin.view.NextButtonDelegate
import com.lifesensegroup.carin.view.QuestionDelegate
import kotlinx.android.synthetic.main.fragment_birthday_question.view.*
import java.util.*
import java.util.Calendar.*

class BirthdayQuestionFragment : Fragment(), QuestionDelegate {

    override var nextButtonDelegate: NextButtonDelegate? = null
    private var age = 0

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        super.onCreateView(inflater, container, savedInstanceState)

        val view = inflater.inflate(R.layout.fragment_birthday_question, container, false)

        setNextButton()

        val dateChangedListener = DatePicker.OnDateChangedListener { _, year, monthOfYear, dayOfMonth ->
            val selectedDate = Calendar.getInstance(Locale.getDefault())
            selectedDate.set(year, monthOfYear, dayOfMonth)
            val selectedDateTime = selectedDate.time
            val now = Date()
            age = Utils.getYearsBetween(selectedDateTime, now)
            setNextButton()
        }

        val now = Calendar.getInstance(Locale.getDefault())
        view.datePicker.init(now.get(YEAR), now.get(MONTH), now.get(DAY_OF_MONTH), dateChangedListener)

        return view
    }

    override fun setNextButton() {
        nextButtonDelegate?.setNextButtonStatus(age >= 13)
    }

    override fun saveSetting(){
        ProfileManager.instance.set(ProfileInfo.IntType.Age, age)
    }

}