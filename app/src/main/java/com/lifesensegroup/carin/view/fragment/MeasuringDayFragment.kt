package com.lifesensegroup.carin.view.fragment

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import com.lifesensegroup.carin.R
import com.lifesensegroup.carin.manager.DBManager
import kotlinx.android.synthetic.main.fragment_measuring_day.view.*

class MeasuringDayFragment(val dayNumber: Int) : Fragment() {

    private var measuringDay = DBManager.instance.getCycle(dayNumber)

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        val view = inflater.inflate(R.layout.fragment_measuring_day, container, false)

        measuringDay?.let { day ->
            view.tvDrinks.text = "DRINKS: ${day.getDrinks().count()}"
            view.tvLeaks.text = "LEAKS: ${day.getLeaks().count()}"
        }

        return view
    }
}