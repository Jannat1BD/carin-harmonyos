package com.lifesensegroup.carin.view

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import kotlinx.android.synthetic.main.activity_privacy_policy.*
import com.lifesensegroup.carin.R

class PrivacyPolicy : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_privacy_policy)

        btnClose.setOnClickListener { finish() }

        loadHtml()
    }

    private fun loadHtml() {
        val htmlString = assets.open(resources.getString(R.string.privacy_policy_uri)).bufferedReader().use{
            it.readText()
        }
        webView.loadData(htmlString, "text/html", "UTF-8")
    }
}