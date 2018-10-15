package com.lifesensegroup.carin.view

import android.os.Bundle
import android.support.v7.app.AppCompatActivity
import com.lifesensegroup.carin.R
import com.lifesensegroup.carin.adapter.TermsAndConditionsAdapter
import com.lifesensegroup.carin.view.fragment.FragmentHtml
import kotlinx.android.synthetic.main.activity_terms_and_conditions.*

class TermsAndConditions : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_terms_and_conditions)

        btnClose.setOnClickListener { finish() }

        tabLayout.setupWithViewPager(viewPager)

        setViewPager()
    }

    private fun setViewPager(){
        val termsPurchase = FragmentHtml()
        val htmlStringTermsPurchase = assets.open("en_terms_and_conditions_purchase.html").bufferedReader().use{
            it.readText()
        }
        termsPurchase.htmlString = htmlStringTermsPurchase

        val termsSale = FragmentHtml()
        val htmlStringTermsSale = assets.open("en_terms_and_conditions_sale.html").bufferedReader().use{
            it.readText()
        }
        termsSale.htmlString = htmlStringTermsSale
        
        viewPager.adapter = TermsAndConditionsAdapter(supportFragmentManager, arrayListOf(termsPurchase, termsSale), arrayListOf(resources.getString(R.string.purchase), resources.getString(R.string.sale)))
    }
}