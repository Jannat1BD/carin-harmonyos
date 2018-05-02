package com.lifesensegroup.carin.view

import android.support.v4.view.ViewPager
import android.support.v7.app.AppCompatActivity
import android.os.Bundle

import com.lifesensegroup.carin.R

import butterknife.BindView
import butterknife.ButterKnife

class QuestionsActivity : AppCompatActivity() {

    @BindView(R.id.viewPager) private lateinit var viewPager: ViewPager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_questions)
        ButterKnife.bind(this)




    }
}
