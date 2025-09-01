package com.lifesensegroup.carin.view

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.lifesensegroup.carin.R
import com.lifesensegroup.carin.databinding.ActivityPrivacyPolicyBinding

class PrivacyPolicy : AppCompatActivity() {

    private lateinit var binding: ActivityPrivacyPolicyBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityPrivacyPolicyBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.btnClose.setOnClickListener { finish() }

        loadHtml()
    }

    private fun loadHtml() {
        val htmlString = assets.open(resources.getString(R.string.privacy_policy_uri)).bufferedReader().use {
            it.readText()
        }
        binding.webView.loadData(htmlString, "text/html", "UTF-8")
    }
}
