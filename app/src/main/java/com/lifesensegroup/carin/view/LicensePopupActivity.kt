package com.lifesensegroup.carin.view

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.lifesensegroup.carin.R
import com.lifesensegroup.carin.databinding.ActivityLicensePopupBinding
import com.lifesensegroup.carin.util.Utils

class LicensePopupActivity : AppCompatActivity() {

    private lateinit var binding: ActivityLicensePopupBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityLicensePopupBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.tvLicenseTitle.text = intent.getStringExtra("title")
        binding.tvLicenseText.text = intent.getStringExtra("text")

        Utils.setPopupDimensions(this)
    }
}
