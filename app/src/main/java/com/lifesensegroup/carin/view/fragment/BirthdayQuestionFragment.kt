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

        val dateChangedListener = DatePicker.OnDateChangedListener { _, year, monthOfYear, dayOfMonth ->
            val selectedDate = Calendar.getInstance(Locale.getDefault())
            selectedDate.set(year, monthOfYear, dayOfMonth)
            val selectedDateTime = selectedDate.time
            age = Utils.getYearsBetween(selectedDateTime, Date())
            setNextButton()
        }

        fun setCurrentDate(){
            val now = Calendar.getInstance(Locale.getDefault())
            view.datePicker.init(now.get(YEAR), now.get(MONTH), now.get(DAY_OF_MONTH), dateChangedListener)
        }

        ProfileManager.instance.get(ProfileInfo.StringType.Birthday).takeIf { it.isNotBlank() }?.let { birthdayString ->
            Utils.getCalendarFromString(birthdayString, Utils.dateFormatYMD)?.let { cal ->
                view.datePicker.init(cal.get(Calendar.YEAR), cal.get(Calendar.MONTH)+1, cal.get(Calendar.DAY_OF_MONTH), dateChangedListener)
                age = Utils.getYearsBetween(cal.time, Date())
            } ?: setCurrentDate()
        } ?: setCurrentDate()

        setNextButton()

        return view
    }

    override fun setNextButton() {
        nextButtonDelegate?.setNextButtonStatus(age >= 13)
    }

    override fun saveSetting(){
        view?.let {
            ProfileManager.instance.set(ProfileInfo.StringType.Birthday, "${it.datePicker.year}-${it.datePicker.month}-${it.datePicker.dayOfMonth}")
        }
        ProfileManager.instance.set(ProfileInfo.IntType.Age, age)
    }

}