package com.lifesensegroup.carin.view

import android.os.Bundle
import android.support.v7.app.AppCompatActivity
import kotlinx.android.synthetic.main.activity_privacy_policy.*
import com.lifesensegroup.carin.R

class PrivacyPolicy : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_privacy_policy)

        btnClose.setOnClickListener { finish() }

        loadHtml()
    }

    private fun loadHtml(){

        val privacyPolicyTextFile = assets.open("EN_privacy_policy.html").bufferedReader().use{
            it.readText()
        }

        webView.loadData(privacyPolicyTextFile, "text/html", "UTF-8")

    }
}