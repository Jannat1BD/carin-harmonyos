package com.lifesensegroup.carin.view

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.lifesensegroup.carin.R
import com.lifesensegroup.carin.databinding.ActivityPrivacyPolicyBinding
import java.util.*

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
        val fileName = getPrivacyPolicyFileName()

        try {
            val htmlString = assets.open(fileName).bufferedReader().use {
                it.readText()
            }
            binding.webView.loadData(htmlString, "text/html", "UTF-8")
        } catch (e: Exception) {
            e.printStackTrace()
            // Fallback to English if language-specific file not found
            try {
                val fallbackHtml = assets.open("en_privacy_policy.html").bufferedReader().use {
                    it.readText()
                }
                binding.webView.loadData(fallbackHtml, "text/html", "UTF-8")
            } catch (e2: Exception) {
                e2.printStackTrace()
                // Show error message
                binding.webView.loadData(
                    "<h3>Error loading privacy policy</h3>",
                    "text/html",
                    "UTF-8"
                )
            }
        }
    }

    private fun getPrivacyPolicyFileName(): String {
        val locale = Locale.getDefault()

        // Check if language is Chinese (any variant: zh, zh-TW, zh-CN, zh-HK, etc.)
        return if (locale.language == "zh") {
            "zh-TW_privacy_policy.html"
        } else {
            "en_privacy_policy.html"
        }
    }
}