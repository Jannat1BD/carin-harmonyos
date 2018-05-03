package com.lifesensegroup.carin.view.fragment

import android.annotation.TargetApi
import android.app.DatePickerDialog
import android.os.Build
import android.os.Bundle
import android.support.v4.app.Fragment
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.DatePicker
import android.widget.TextView
import com.lifesensegroup.carin.R
import java.text.DateFormat
import java.util.*

class Question1 : Fragment() {

    /*
    private lateinit var button: Button
    private lateinit var txtDate: TextView
    private var dateSetListener: DatePickerDialog.OnDateSetListener? = null

    private lateinit var dateToShow: Calendar
    private lateinit var dateFormat: DateFormat
    */
    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        /*
        dateToShow = GregorianCalendar()
        dateFormat = DateFormat.getDateInstance(DateFormat.LONG, Locale.getDefault())
        */
        val view = inflater.inflate(R.layout.fragment_question1, container, false)
        /*
        button = view.findViewById(R.id.button)
        txtDate = view.findViewById(R.id.textView)

        button.setOnClickListener {showDatePicker()}

        dateSetListener = DatePickerDialog.OnDateSetListener { datePicker: DatePicker, year: Int, month: Int, day: Int ->
            dateToShow = GregorianCalendar(year, month, day)
            txtDate.text = dateFormat.format(dateToShow.time)
        }
        */
        return view

    }

    /*
    fun showDatePicker(){

        @TargetApi(21)
        if(Build.VERSION.SDK_INT >= 21) {
            val dialog = DatePickerDialog(this.context, R.style.MySpinnerDatePickerStyle, dateSetListener, dateToShow.get(Calendar.YEAR), dateToShow.get(Calendar.MONTH), dateToShow.get(Calendar.DAY_OF_MONTH))
            dialog.show()
        }
    }
    */
}