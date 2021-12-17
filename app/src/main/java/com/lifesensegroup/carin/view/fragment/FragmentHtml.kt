package com.lifesensegroup.carin.view.fragment

import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import com.lifesensegroup.carin.R
import kotlinx.android.synthetic.main.fragment_html.view.*

class FragmentHtml : Fragment() {

    var htmlString: String? = null

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        val view = LayoutInflater.from(context).inflate(R.layout.fragment_html, container, false)

        htmlString?.let {
            view.webView.loadData(htmlString ?: "" , "text/html", "UTF-8")
        }

        return view
    }
}