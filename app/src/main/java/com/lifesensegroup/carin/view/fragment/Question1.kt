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
import kotlinx.android.synthetic.main.fragment_question1.view.*
import java.util.*
import java.util.Calendar.*

class Question1 : Fragment(), QuestionDelegate {

    override var nextButtonDelegate: NextButtonDelegate? = null
    private var age = 0


    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        super.onCreateView(inflater, container, savedInstanceState)

        val view = inflater.inflate(R.layout.fragment_question1, container, false)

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
        nextButtonDelegate?.let{
            it.setNextButtonStatus(age >= 13)
        }
    }

    override fun saveSetting(){
<<<<<<< HEAD:app/src/main/java/com/lifesensegroup/carin/view/fragment/Question1.kt
        ProfileManager.instance.set(age, ProfileManager.InfoType.Age)
=======
        view?.let {
            ProfileManager.instance.set(ProfileInfo.StringType.Birthday, "${it.datePicker.year}-${it.datePicker.month}-${it.datePicker.dayOfMonth}")
        }
        ProfileManager.instance.set(ProfileInfo.IntType.Age, age)
>>>>>>> 6aa85bebee2eda9fe401e6851a7857d54b620465:app/src/main/java/com/lifesensegroup/carin/view/fragment/BirthdayQuestionFragment.kt
    }

}

