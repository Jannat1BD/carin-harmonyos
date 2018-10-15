package com.lifesensegroup.carin.view.fragment

import android.os.Bundle
import android.support.v4.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import com.lifesensegroup.carin.R
import kotlinx.android.synthetic.main.fragment_intro_page.view.*

class FragmentIntroPage : Fragment() {

    var title = ""

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        val view = inflater.inflate(R.layout.fragment_intro_page, container, false)
        view.tvTitle.text = title
        return view
    }
}