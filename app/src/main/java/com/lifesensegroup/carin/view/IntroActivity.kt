package com.lifesensegroup.carin.view

import android.content.Intent
import android.os.Bundle
import android.support.v4.view.ViewPager
import android.support.v7.app.AppCompatActivity
import android.support.v7.widget.AppCompatEditText
import android.view.View

import butterknife.BindView
import butterknife.ButterKnife

import com.lifesensegroup.carin.R
import com.lifesensegroup.carin.adapter.IntroSwipeAdapterNew
import com.lifesensegroup.carin.manager.SettingsManager

import java.util.Timer
import java.util.TimerTask

class IntroActivity : AppCompatActivity() {

    @BindView(R.id.introViewPager) private lateinit var introViewPager: ViewPager
    @BindView(R.id.txtEmail) private lateinit var txtEmail: AppCompatEditText

    internal var introSwipeAdapter: IntroSwipeAdapterNew? = null
    private var counter = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_intro_new)
        ButterKnife.bind(this)
        introSwipeAdapter = IntroSwipeAdapterNew(supportFragmentManager, this)
        introViewPager.adapter = introSwipeAdapter

        val timer = Timer()
        timer.scheduleAtFixedRate(ScrollTimerTask(), 2200, 2200)
    }

    fun startTapped(view: View) {
        SettingsManager.getInstance().email = txtEmail.toString()
        val i = Intent(this, QuestionsActivity::class.java)
        startActivity(i)
    }

    private inner class ScrollTimerTask : TimerTask() {

        override fun run() {
            this@IntroActivity.runOnUiThread {
                if (introSwipeAdapter != null) {
                    val pageToShow = ++counter % introSwipeAdapter!!.count
                    introViewPager!!.currentItem = pageToShow
                }
            }
        }
    }
}
