package com.lifesensegroup.carin.view

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.lifesensegroup.carin.R
import com.lifesensegroup.carin.adapter.TermsAndConditionsAdapter
import com.lifesensegroup.carin.view.fragment.FragmentHtml
import com.lifesensegroup.carin.databinding.ActivityTermsAndConditionsBinding

class TermsAndConditions : AppCompatActivity() {

    private lateinit var binding: ActivityTermsAndConditionsBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityTermsAndConditionsBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.btnClose.setOnClickListener { finish() }

        binding.tabLayout.setupWithViewPager(binding.viewPager)

        setViewPager()
    }

    private fun setViewPager() {
        // Terms for Purchase
        val termsPurchase = FragmentHtml()
        val htmlStringTermsPurchase = assets.open("en_terms_and_conditions_purchase.html").bufferedReader().use {
            it.readText()
        }
        termsPurchase.htmlString = htmlStringTermsPurchase

        // Terms for Sale
        val termsSale = FragmentHtml()
        val htmlStringTermsSale = assets.open("en_terms_and_conditions_sale.html").bufferedReader().use {
            it.readText()
        }
        termsSale.htmlString = htmlStringTermsSale

        binding.viewPager.adapter = TermsAndConditionsAdapter(
            supportFragmentManager,
            arrayListOf(termsPurchase, termsSale),
            arrayListOf(
                resources.getString(R.string.purchase),
                resources.getString(R.string.sale)
            )
        )
    }
}
