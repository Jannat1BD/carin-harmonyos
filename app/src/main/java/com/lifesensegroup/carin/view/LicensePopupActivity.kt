package com.lifesensegroup.carin.view

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.lifesensegroup.carin.R
import com.lifesensegroup.carin.util.Utils
import kotlinx.android.synthetic.main.activity_license_popup.*

class LicensePopupActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_license_popup)

        tvLicenseTitle.text = intent.getStringExtra("title")
        tvLicenseText.text = intent.getStringExtra("text")

        Utils.setPopupDimensions(this)
    }
}