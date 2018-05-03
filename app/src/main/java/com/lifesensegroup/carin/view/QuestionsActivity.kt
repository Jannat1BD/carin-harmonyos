package com.lifesensegroup.carin.view

import android.support.v4.view.ViewPager
import android.support.v7.app.AppCompatActivity
import android.os.Bundle
import android.support.design.widget.TabLayout

import com.lifesensegroup.carin.R

import com.lifesensegroup.carin.adapter.QuestionsPagerAdapter
import com.lifesensegroup.carin.view.fragment.Question1
import com.lifesensegroup.carin.view.fragment.Question2
import com.lifesensegroup.carin.view.fragment.Question3

class QuestionsActivity : AppCompatActivity() {

    private lateinit var viewPager: ViewPager
    private lateinit var dotsTabLayout: TabLayout

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_questions)

        viewPager = findViewById(R.id.viewPager)
        dotsTabLayout = findViewById(R.id.dotsTabLayout)

        val questionsArray = arrayListOf(Question1(), Question2(), Question3())

        val questionsPagerAdapter = QuestionsPagerAdapter(supportFragmentManager, questionsArray)
        viewPager.adapter = questionsPagerAdapter

        dotsTabLayout.setupWithViewPager(viewPager, true)

    }
}
